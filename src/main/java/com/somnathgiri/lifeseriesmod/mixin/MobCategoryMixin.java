package com.somnathgiri.lifeseriesmod.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import com.somnathgiri.lifeseriesmod.LifeSeries;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.WildLife;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards.WildcardManager;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards.Wildcards;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards.wildcard.MobSwap;
import net.minecraft.world.entity.MobCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static com.somnathgiri.lifeseriesmod.LifeSeries.currentSeason;

@Mixin(value = MobCategory.class, priority = 1)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public class MobCategoryMixin {

    @Inject(method = "getMaxInstancesPerChunk", at = @At("HEAD"), cancellable = true)
    private void getCapacity(CallbackInfoReturnable<Integer> cir) {
        if (LifeSeries.isClientOrDisabled()) return;
        MobCategory group = (MobCategory)(Object)this;
        if (!group.getName().equalsIgnoreCase("monster") && !group.getName().equalsIgnoreCase("creature")) {
            return;
        }
        if (currentSeason instanceof WildLife) {
            if (WildcardManager.isActiveWildcard(Wildcards.MOB_SWAP)) {
                MobSwap.getSpawnCapacity(group, cir);
            }
        }
    }


    @Inject(method = "isPersistent", at = @At("HEAD"), cancellable = true)
    private void isRare(CallbackInfoReturnable<Boolean> cir) {
        if (LifeSeries.isClientOrDisabled()) return;
        MobCategory group = (MobCategory)(Object)this;
        if (!group.getName().equalsIgnoreCase("creature")) return;

        if (currentSeason instanceof WildLife) {
            if (WildcardManager.isActiveWildcard(Wildcards.MOB_SWAP)) {
                MobSwap.isRare(group, cir);
            }
        }
    }
}