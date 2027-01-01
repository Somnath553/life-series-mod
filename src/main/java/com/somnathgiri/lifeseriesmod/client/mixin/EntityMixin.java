package com.somnathgiri.lifeseriesmod.client.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import com.somnathgiri.lifeseriesmod.LifeSeries;
import com.somnathgiri.lifeseriesmod.client.LifeSeriesClient;
import com.somnathgiri.lifeseriesmod.client.features.abilities.InvisibilityClient;
import com.somnathgiri.lifeseriesmod.client.features.abilities.SmokeScreenClient;
import com.somnathgiri.lifeseriesmod.client.features.abilities.SummonClient;
import com.somnathgiri.lifeseriesmod.client.features.inbetween.InBetweenCreditsClient;
import com.somnathgiri.lifeseriesmod.client.utils.interfaces.IClientEntity;
import com.somnathgiri.lifeseriesmod.seasons.season.Seasons;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Entity.class, priority = 2)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class EntityMixin implements IClientEntity {
    @Shadow
    private EntityDimensions dimensions;

    @Inject(method = "getAirSupply", at = @At("RETURN"), cancellable = true)
    public void getAir(CallbackInfoReturnable<Integer> cir) {
        if (LifeSeries.isLogicalSide() || LifeSeries.modDisabled()) return;
        if (System.currentTimeMillis() - LifeSeriesClient.snailAirTimestamp > 5000) return;
        if (LifeSeriesClient.snailAir >= 300) return;

        Entity entity = (Entity) (Object) this;
        if (entity instanceof Player player && !player.hasEffect(MobEffects.WATER_BREATHING)) {
            int initialAir = cir.getReturnValue();
            if (LifeSeriesClient.snailAir < initialAir) {
                cir.setReturnValue(LifeSeriesClient.snailAir);
            }
        }
    }

    @Inject(method = "canSpawnSprintParticle", at = @At("HEAD"), cancellable = true)
    private void noParticles(CallbackInfoReturnable<Boolean> cir) {
        if (LifeSeries.isLogicalSide() || LifeSeries.modDisabled() || !LifeSeries.isSeason(Seasons.FINAL_LIFE)) return;
        if ((Object) this instanceof Player player && LifeSeriesClient.isInvisible(player.getUUID())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "isInvisible", at = @At("HEAD"), cancellable = true)
    private void overwriteInvis(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof AbstractClientPlayer player && InvisibilityClient.isTranslucent(player)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
    private void forceTeamColor(CallbackInfoReturnable<Integer> cir) {
        if (SmokeScreenClient.isAffected((Entity) (Object) this)) {
            cir.setReturnValue(0);
        }
    }

    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void freezeCamera(CallbackInfo ci) {
        if ((Object) this instanceof LocalPlayer && (SummonClient.isWatchingFall() || InBetweenCreditsClient.isActive())) {
            ci.cancel();
        }
    }

    @Override
    public EntityDimensions ls$getEntityDimensions() {
        return dimensions;
    }
}
