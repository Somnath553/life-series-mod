package com.somnathgiri.lifeseriesmod.client.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;

//? if <= 1.21
//import net.minecraft.world.phys.Vec3;
//? if <= 1.21.9 {
/*import com.somnathgiri.lifeseriesmod.client.render.ClientRenderer;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.somnathgiri.lifeseriesmod.client.LifeSeriesClient;
import org.spongepowered.asm.mixin.injection.At;
*///?}

@Mixin(value = ClientLevel.class, priority = 1)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class ClientLevelMixin {
    //? if <= 1.21.9 {

    /*@ModifyReturnValue(method = "getSkyColor", at = @At("RETURN"))
    //? if <= 1.21 {
    /^private Vec3 customSkyColor(Vec3 original) {
    ^///?} else {
    private int customSkyColor(int original) {
    //?}
        return ClientRenderer.modifyColor(original, LifeSeriesClient.skyColor, LifeSeriesClient.skyColorSetMode, null);
    }


    @ModifyReturnValue(method = "getCloudColor", at = @At("RETURN"))
    //? if <= 1.21 {
    /^private Vec3 customCloudColor(Vec3 original) {
     ^///?} else {
    private int customCloudColor(int original) {
    //?}
    return ClientRenderer.modifyColor(original, LifeSeriesClient.cloudColor, LifeSeriesClient.cloudColorSetMode, LifeSeriesClient.cachedFogRenderColor);
    }

    *///?}
}
