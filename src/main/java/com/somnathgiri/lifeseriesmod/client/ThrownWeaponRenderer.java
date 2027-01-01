package com.somnathgiri.lifeseriesmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.somnathgiri.lifeseriesmod.entity.ThrownWeaponEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * Renders ThrownWeaponEntity (Sword Throw / Axe Throw) lying flat and spinning
 * rapidly like a boomerang blade in mid-air.
 */
public class ThrownWeaponRenderer extends EntityRenderer<ThrownWeaponEntity> {
    private final ItemRenderer itemRenderer;

    public ThrownWeaponRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(
            ThrownWeaponEntity entity,
            float entityYaw,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight
    ) {
        poseStack.pushPose();
        // Spin flat horizontally like a flying blade
        float spinAngle = (entity.tickCount + partialTick) * 42.0F;
        poseStack.scale(1.35F, 1.35F, 1.35F);
        poseStack.mulPose(Axis.YP.rotationDegrees(spinAngle));
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));

        this.itemRenderer.renderStatic(
                entity.getWeaponStack(),
                ItemDisplayContext.FIXED,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                buffer,
                entity.level(),
                entity.getId()
        );
        poseStack.popPose();

        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(ThrownWeaponEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
