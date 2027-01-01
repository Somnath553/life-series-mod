package com.somnathgiri.lifeseriesmod.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import com.somnathgiri.lifeseriesmod.LifeSeries;
import com.somnathgiri.lifeseriesmod.seasons.season.Seasons;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards.wildcard.superpowers.Superpowers;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards.wildcard.superpowers.SuperpowersWildcard;
import com.somnathgiri.lifeseriesmod.utils.player.PlayerUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.SleepStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = SleepStatus.class, priority = 1)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public abstract class SleepStatusMixin {
    @Inject(method = "areEnoughDeepSleeping", at = @At("RETURN"), cancellable = true)
    public void canResetTime(int percentage, List<ServerPlayer> players, CallbackInfoReturnable<Boolean> cir) {
        if (LifeSeries.isClientOrDisabled()) return;
        if (LifeSeries.isSeason(Seasons.WILD_LIFE)) {
            for (ServerPlayer player : players) {
                if (!player.isSleepingLongEnough()) return;
                if (SuperpowersWildcard.hasActivePower(player, Superpowers.TIME_CONTROL)) {
                    cir.setReturnValue(true);
                }
            }
        }
        if (LifeSeries.isSeason(Seasons.NICE_LIFE)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "areEnoughSleeping", at = @At("RETURN"), cancellable = true)
    public void canSkipNight(int percentage, CallbackInfoReturnable<Boolean> cir) {
        if (LifeSeries.isClientOrDisabled()) return;
        if (!LifeSeries.isSeason(Seasons.WILD_LIFE)) return;
        for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
            if (!player.isSleeping()) return;
            if (SuperpowersWildcard.hasActivePower(player, Superpowers.TIME_CONTROL)) {
                cir.setReturnValue(true);
            }
        }
    }
}
