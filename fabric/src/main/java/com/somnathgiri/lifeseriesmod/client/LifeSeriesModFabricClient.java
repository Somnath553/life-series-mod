package com.somnathgiri.lifeseriesmod.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.somnathgiri.lifeseriesmod.network.ModNetwork;
import com.somnathgiri.lifeseriesmod.powerup.HeldCrystalTracker;
import com.somnathgiri.lifeseriesmod.powerup.PlayerPowerUpData;
import com.somnathgiri.lifeseriesmod.powerup.PlayerPublicStateTracker;
import com.somnathgiri.lifeseriesmod.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import org.lwjgl.glfw.GLFW;

public class LifeSeriesModFabricClient implements ClientModInitializer {
    public static KeyMapping usePowerUpKey;
    public static KeyMapping openConfigKey;
    private boolean wasUseRightDown = false;

    @Override
    public void onInitializeClient() {
        ModNetwork.registerClientReceivers();

        usePowerUpKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.life_series_mod.use_powerup",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "key.categories.life_series_mod"
        ));

        openConfigKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.life_series_mod.open_config",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                "key.categories.life_series_mod"
        ));

        EntityRendererRegistry.register(ModEntities.THROWN_CRYSTAL.get(), EndCrystalRenderer::new);
        EntityRendererRegistry.register(ModEntities.THROWN_WEAPON.get(), ThrownWeaponRenderer::new);
        HudRenderCallback.EVENT.register(new PowerUpHudOverlay());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            if (!client.isPaused()) {
                PlayerPowerUpData.tickClientTimers();
            }

            while (usePowerUpKey.consumeClick()) {
                if (PlayerPowerUpData.getClientPowerUp() != null) {
                    ModNetwork.sendUsePowerUp(ModNetwork.Action.SUMMON);
                }
            }

            while (openConfigKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new PowerUpConfigScreen());
                }
            }

            // Detect empty-hand right-click to throw held crystal
            boolean rightDown = client.options.keyUse.isDown();
            if (rightDown && !wasUseRightDown && client.screen == null && PlayerPowerUpData.isClientHoldingCrystal()) {
                ModNetwork.sendUsePowerUp(ModNetwork.Action.THROW);
            }
            wasUseRightDown = rightDown;
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            PlayerPowerUpData.clearClientState();
            PlayerPublicStateTracker.clear();
            HeldCrystalTracker.clear();
        });
    }
}
