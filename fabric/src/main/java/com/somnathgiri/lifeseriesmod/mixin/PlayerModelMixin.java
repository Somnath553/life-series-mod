package com.somnathgiri.lifeseriesmod.mixin;

import com.somnathgiri.lifeseriesmod.powerup.HeldCrystalTracker;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Raises both of the player's arms straight up overhead while holding an End Crystal.
 */
@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin<T extends LivingEntity> extends HumanoidModel<T> {
    @Shadow
    @Final
    public ModelPart leftSleeve;

    @Shadow
    @Final
    public ModelPart rightSleeve;

    public PlayerModelMixin(ModelPart root) {
        super(root);
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void life_series_mod$raiseArmsWhenHoldingCrystal(
            T entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            CallbackInfo ci
    ) {
        if (entity instanceof Player player && HeldCrystalTracker.isHolding(player.getUUID())) {
            // Raise both arms straight up overhead to hold the floating End Crystal
            this.rightArm.xRot = (float) -Math.PI + 0.15F;
            this.leftArm.xRot = (float) -Math.PI + 0.15F;
            this.rightArm.yRot = -0.15F;
            this.leftArm.yRot = 0.15F;
            this.rightArm.zRot = 0.08F;
            this.leftArm.zRot = -0.08F;

            this.rightSleeve.copyFrom(this.rightArm);
            this.leftSleeve.copyFrom(this.leftArm);
        }
    }
}
