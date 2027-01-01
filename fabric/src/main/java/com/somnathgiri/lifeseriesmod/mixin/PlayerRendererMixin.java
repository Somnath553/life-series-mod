package com.somnathgiri.lifeseriesmod.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.somnathgiri.lifeseriesmod.powerup.PlayerPowerUpData;
import com.somnathgiri.lifeseriesmod.powerup.PlayerPublicStateTracker;
import com.somnathgiri.lifeseriesmod.powerup.PowerUp;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Handles full invisibility (cancels rendering model, armor, held items, cape)
 * and renders Health Vision labels above other players' heads.
 */
@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {

    @Inject(method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"), cancellable = true)
    private void life_series_mod$hideInvisiblePlayer(
            AbstractClientPlayer player,
            float entityYaw,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            CallbackInfo ci
    ) {
        if (PlayerPublicStateTracker.isFullyInvisible(player.getUUID())) {
            ci.cancel();
        }
    }

    @Inject(method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("TAIL"))
    private void life_series_mod$renderHealthVision(
            AbstractClientPlayer target,
            float entityYaw,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            CallbackInfo ci
    ) {
        if (PlayerPowerUpData.getClientPowerUp() != PowerUp.HEALTH_VISION) {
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

        Font font = mc.font;
        poseStack.pushPose();
        poseStack.translate(0.0F, target.getBbHeight() + 0.85F, 0.0F);
        poseStack.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        poseStack.scale(-0.025F, -0.025F, 0.025F);

        Matrix4f matrix = poseStack.last().pose();
        int bgColor = 0x66000000;

        float x1 = -font.width(hpText) / 2.0F;
        font.drawInBatch(hpText, x1, -10.0F, 0xFFFFFF, false, matrix, buffer, Font.DisplayMode.NORMAL, bgColor, packedLight);

        float x2 = -font.width(powerText) / 2.0F;
        font.drawInBatch(powerText, x2, 0.0F, 0xFFFFFF, false, matrix, buffer, Font.DisplayMode.NORMAL, bgColor, packedLight);

        poseStack.popPose();
    }

    private static String formatNumber(double value) {
        return value == Math.floor(value) ? String.valueOf((int) value) : String.valueOf(value);
    }
}
