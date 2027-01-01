package com.somnathgiri.lifeseriesmod.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import com.somnathgiri.lifeseriesmod.LifeSeries;
import com.somnathgiri.lifeseriesmod.utils.other.OtherUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if <= 1.21.11 {
/*import net.minecraft.client.renderer.GameRenderer;
@Mixin(value = GameRenderer.class, priority = 1)
*///?} else {
import net.minecraft.client.Camera;
@Mixin(value = Camera.class, priority = 2)
//?}
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class FovModifyMixin {
    @ModifyReturnValue(method = "getFov", at = @At("RETURN"))
    //? if <= 1.21 {
    /*public double clampFov(double original) {
    *///?} else {
    public float clampFov(float original) {
    //?}
        if (LifeSeries.modFullyDisabled()) return original;
        return OtherUtils.clamp(original, 0f, 150f);
    }
}
