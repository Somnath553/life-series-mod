package com.somnathgiri.lifeseriesmod.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.somnathgiri.lifeseriesmod.network.ModNetwork;
import com.somnathgiri.lifeseriesmod.network.UsePowerUpPacket;
import com.somnathgiri.lifeseriesmod.powerup.HeldCrystalTracker;
import com.somnathgiri.lifeseriesmod.powerup.PlayerPowerUpData;
import com.somnathgiri.lifeseriesmod.registry.ModEntities;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.glfw.GLFW;

/**
 * Client-only registration for keybinds, config GUI, entity renderers, HUD overlay, and tick handling.
 */
public final class ModClientEvents {
    public static final KeyMapping USE_POWERUP_KEY = new KeyMapping(
            "key.life_series_mod.use_powerup",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            "key.categories.life_series_mod"
    );

    public static final KeyMapping OPEN_CONFIG_KEY = new KeyMapping(
            "key.life_series_mod.open_config",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            "key.categories.life_series_mod"
    );

    private ModClientEvents() {
    }

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ModClientEvents::onRegisterKeyMappings);
        modEventBus.addListener(ModClientEvents::onRegisterRenderers);
        modEventBus.addListener(ModClientEvents::onRegisterGuiOverlays);
        MinecraftForge.EVENT_BUS.register(new ForgeClientHooks());
    }

    private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(USE_POWERUP_KEY);
        event.register(OPEN_CONFIG_KEY);
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.THROWN_CRYSTAL.get(), EndCrystalRenderer::new);
    }

    private static void onRegisterGuiOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.FOOD_LEVEL.id(), "powerup_icon", new PowerUpHudOverlay());
    }

    public static class ForgeClientHooks {
        @SubscribeEvent
        public void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) {
                return;
            }

            if (!mc.isPaused()) {
                PlayerPowerUpData.tickClientCooldown();
            }

            while (USE_POWERUP_KEY.consumeClick()) {
                if (PlayerPowerUpData.getClientPowerUp() != null) {
                    ModNetwork.CHANNEL.sendToServer(new UsePowerUpPacket(UsePowerUpPacket.Action.SUMMON));
                }
            }

            while (OPEN_CONFIG_KEY.consumeClick()) {
                if (mc.screen == null) {
                    mc.setScreen(new PowerUpConfigScreen());
                }
            }
        }

        @SubscribeEvent
        public void onRightClickEmpty(PlayerInteractEvent.RightClickEmpty event) {
            if (PlayerPowerUpData.isClientHoldingCrystal()) {
                ModNetwork.CHANNEL.sendToServer(new UsePowerUpPacket(UsePowerUpPacket.Action.THROW));
            }
        }

        @SubscribeEvent
        public void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
            PlayerPowerUpData.clearClientState();
            HeldCrystalTracker.clear();
        }
    }
}
