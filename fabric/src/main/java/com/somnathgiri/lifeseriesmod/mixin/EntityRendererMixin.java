package com.somnathgiri.lifeseriesmod.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.somnathgiri.lifeseriesmod.powerup.PlayerPublicStateTracker;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hides nametags of fully invisible players.
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity> {
    @Inject(method = "renderNameTag", at = @At("HEAD"), cancellable = true)
    private void life_series_mod$hideInvisibleNameTag(
            T entity, Component displayName, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci
    ) {
        if (entity instanceof Player player && PlayerPublicStateTracker.isFullyInvisible(player.getUUID())) {
            ci.cancel();
        }
    }
}
