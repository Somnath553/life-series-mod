package com.somnathgiri.lifeseriesmod.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import com.somnathgiri.lifeseriesmod.LifeSeries;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.WildLife;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards.WildcardManager;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards.Wildcards;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards.wildcard.MobSwap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static com.somnathgiri.lifeseriesmod.LifeSeries.currentSeason;

@Mixin(value = NaturalSpawner.class, priority = 1)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public class NaturalSpawnerMixin {
    @Inject(method = "isRightDistanceToPlayerAndSpawnPoint", at = @At("HEAD"), cancellable = true)
    private static void isAcceptableSpawnPosition(ServerLevel level, ChunkAccess chunk, BlockPos.MutableBlockPos pos, double squaredDistance, CallbackInfoReturnable<Boolean> cir) {
        if (LifeSeries.isClientOrDisabled()) return;
        if (currentSeason instanceof WildLife) {
            if (WildcardManager.isActiveWildcard(Wildcards.MOB_SWAP)) {
                MobSwap.isAcceptableSpawnPosition(level, chunk, pos, squaredDistance, cir);
            }
        }
    }
}
