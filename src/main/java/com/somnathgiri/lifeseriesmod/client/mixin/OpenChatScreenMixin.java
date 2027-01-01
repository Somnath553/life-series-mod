package com.somnathgiri.lifeseriesmod.client.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import com.somnathgiri.lifeseriesmod.LifeSeries;
import com.somnathgiri.lifeseriesmod.client.LifeSeriesClient;
import com.somnathgiri.lifeseriesmod.client.features.inbetween.InBetweenCreditsClient;
import com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.InBetweenManager;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if <= 26.1 {
/*@Mixin(value = Minecraft.class)
*///?} else {
import net.minecraft.client.gui.Gui;
@Mixin(value = Gui.class)
//?}
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class OpenChatScreenMixin {
    @Inject(method = "openChatScreen", at = @At("HEAD"), cancellable = true)
    private void cancelOpenChat(CallbackInfo ci) {
        if (LifeSeries.modDisabled()) return;
        if (InBetweenCreditsClient.isActive() || (!LifeSeriesClient.isAdmin && InBetweenManager.shouldIsolateChat(Minecraft.getInstance().player))) {
            ci.cancel();
        }
    }
}
