package com.somnathgiri.lifeseriesmod.mixin;

//? if < 1.21 {
/*import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;

@Mixin(value = MinecraftServer.class)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public interface SimpleExplosionDamageCalculatorMixin {
    //Empty class to avoid mixin errors
}
*///?} else {
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import com.somnathgiri.lifeseriesmod.LifeSeries;
import com.somnathgiri.lifeseriesmod.seasons.season.Seasons;
import com.somnathgiri.lifeseriesmod.seasons.season.secretlife.SecretKeeper;
import com.somnathgiri.lifeseriesmod.seasons.season.secretlife.SecretLife;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards.wildcard.superpowers.Superpowers;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards.wildcard.superpowers.SuperpowersWildcard;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards.wildcard.superpowers.superpower.WindCharge;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.SimpleExplosionDamageCalculator;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static com.somnathgiri.lifeseriesmod.LifeSeries.currentSeason;
@Mixin(value = SimpleExplosionDamageCalculator.class, priority = 1)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public class SimpleExplosionDamageCalculatorMixin {
    @Inject(method = "getKnockbackMultiplier", at = @At("RETURN"), cancellable = true)
    public void getKnockbackModifier(Entity entity, CallbackInfoReturnable<Float> cir) {
        if (LifeSeries.isClientOrDisabled()) return;
        if (entity instanceof ServerPlayer player) {
            if (!LifeSeries.isSeason(Seasons.WILD_LIFE)) return;
            if (player.getAbilities().flying) return;
            if (SuperpowersWildcard.hasActivatedPower(player, Superpowers.WIND_CHARGE)) {
                cir.setReturnValue((float) (double) WindCharge.EXPLOSION_POWER.get()); // Default is 1.22f
            }
        }
    }

    @Inject(method = "shouldBlockExplode", at = @At("HEAD"), cancellable = true)
    private void protectSecretKeeperButtons(Explosion explosion, BlockGetter level, BlockPos pos, BlockState state, float power, CallbackInfoReturnable<Boolean> cir) {
        if (LifeSeries.isClientOrDisabled()) return;
        if (!(currentSeason instanceof SecretLife)) return;
        if (SecretKeeper.isProtectedPos(pos)) {
            cir.setReturnValue(false);
        }
    }
}
//?}
