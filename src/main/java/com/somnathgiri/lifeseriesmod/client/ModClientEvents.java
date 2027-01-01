package com.somnathgiri.lifeseriesmod.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.somnathgiri.lifeseriesmod.network.ModNetwork;
import com.somnathgiri.lifeseriesmod.network.UsePowerUpPacket;
import com.somnathgiri.lifeseriesmod.powerup.HeldCrystalTracker;
import com.somnathgiri.lifeseriesmod.powerup.PlayerPowerUpData;
import com.somnathgiri.lifeseriesmod.powerup.PlayerPublicStateTracker;
import com.somnathgiri.lifeseriesmod.powerup.PowerUp;
import com.somnathgiri.lifeseriesmod.registry.ModEntities;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

/**
 * Client-only registration for keybinds, config GUI, entity renderers, HUD overlay,
 * full invisibility rendering, and Health Vision overlays.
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
        event.registerEntityRenderer(ModEntities.THROWN_WEAPON.get(), ThrownWeaponRenderer::new);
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
                PlayerPowerUpData.tickClientTimers();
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
        public void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
            // Completely hide player model, armor, held items, cape, and stuck arrows when invisible
            if (PlayerPublicStateTracker.isFullyInvisible(event.getEntity().getUUID())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public void onRenderNameTag(RenderNameTagEvent event) {
            if (event.getEntity() instanceof Player player
                    && PlayerPublicStateTracker.isFullyInvisible(player.getUUID())) {
                event.setResult(Event.Result.DENY);
            }
        }

        @SubscribeEvent
        public void onRenderLivingPost(RenderLivingEvent.Post<?, ?> event) {
            // Health Vision: always-on display of other players' health and power-up above their heads
            if (PlayerPowerUpData.getClientPowerUp() != PowerUp.HEALTH_VISION) {
                return;
            }
            if (!(event.getEntity() instanceof Player target)) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || target.getUUID().equals(mc.player.getUUID())) {
                return;
            }
            if (PlayerPublicStateTracker.isFullyInvisible(target.getUUID())) {
                return;
            }
            if (target.distanceToSqr(mc.player) > 64.0 * 64.0) {
                return;
            }

            double hearts = Math.ceil(target.getHealth()) / 2.0;
            double maxHearts = Math.ceil(target.getMaxHealth()) / 2.0;
            String hpText = "§c❤ " + formatNumber(hearts) + "/" + formatNumber(maxHearts);

            PowerUp targetPower = PlayerPublicStateTracker.getPowerUp(target.getUUID());
            String powerText = targetPower != null
                    ? "§d[" + targetPower.getDisplayName() + "]"
                    : "§7[No Power]";

            renderWorldLabel(
                    event.getPoseStack(),
                    event.getMultiBufferSource(),
                    event.getPackedLight(),
                    target.getBbHeight() + 0.85F,
                    hpText,
                    powerText,
                    mc
            );
        }

        private static void renderWorldLabel(
                PoseStack poseStack,
                MultiBufferSource buffer,
                int packedLight,
                float heightOffset,
                String line1,
                String line2,
                Minecraft mc
        ) {
            Font font = mc.font;
            poseStack.pushPose();
            poseStack.translate(0.0F, heightOffset, 0.0F);
            poseStack.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
            poseStack.scale(-0.025F, -0.025F, 0.025F);

            Matrix4f matrix = poseStack.last().pose();
            int bgColor = 0x66000000;

            float x1 = -font.width(line1) / 2.0F;
            font.drawInBatch(line1, x1, -10.0F, 0xFFFFFF, false, matrix, buffer, Font.DisplayMode.NORMAL, bgColor, packedLight);

            float x2 = -font.width(line2) / 2.0F;
            font.drawInBatch(line2, x2, 0.0F, 0xFFFFFF, false, matrix, buffer, Font.DisplayMode.NORMAL, bgColor, packedLight);

            poseStack.popPose();
        }

        private static String formatNumber(double value) {
            if (value == Math.floor(value)) {
                return String.valueOf((int) value);
            }
            return String.valueOf(value);
        }

        @SubscribeEvent
        public void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
            PlayerPowerUpData.clearClientState();
            PlayerPublicStateTracker.clear();
            HeldCrystalTracker.clear();
        }
    }
}
