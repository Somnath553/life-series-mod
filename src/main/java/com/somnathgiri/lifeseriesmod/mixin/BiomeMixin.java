package com.somnathgiri.lifeseriesmod.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import com.somnathgiri.lifeseriesmod.LifeSeries;
import com.somnathgiri.lifeseriesmod.seasons.season.Seasons;
import com.somnathgiri.lifeseriesmod.seasons.season.nicelife.NiceLife;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Biome.class, priority = 1)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public class BiomeMixin {
    //? if <= 1.21 {
    /*@Inject(method = "getTemperature", at = @At(value = "HEAD"), cancellable = true)
    public void render(BlockPos blockPos, CallbackInfoReturnable<Float> cir) {
    *///?} else {
    @Inject(method = "getTemperature", at = @At(value = "HEAD"), cancellable = true)
    public void render(BlockPos blockPos, int i, CallbackInfoReturnable<Float> cir) {
    //?}
        if (!LifeSeries.modDisabled() && LifeSeries.isSeason(Seasons.NICE_LIFE) && !NiceLife.DISABLE_SNOW) {
            cir.setReturnValue(0.0f);
        }
    }
}
