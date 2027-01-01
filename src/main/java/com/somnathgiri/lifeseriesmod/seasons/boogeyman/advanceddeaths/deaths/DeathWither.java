package com.somnathgiri.lifeseriesmod.seasons.boogeyman.advanceddeaths.deaths;

import com.somnathgiri.lifeseriesmod.config.modifiable.ModifiableSound;
import com.somnathgiri.lifeseriesmod.seasons.boogeyman.advanceddeaths.AdvancedDeath;
import com.somnathgiri.lifeseriesmod.seasons.boogeyman.advanceddeaths.AdvancedDeaths;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class DeathWither extends AdvancedDeath {
    public DeathWither(ServerPlayer player) {
        super(player);
    }

    @Override
    public AdvancedDeaths getDeathType() {
        return AdvancedDeaths.WITHER;
    }

    @Override
    protected int maxTime() {
        return 400;
    }

    @Override
    protected DamageSource damageSource(ServerPlayer player) {
        return player.damageSources().wither();
    }

    @Override
    protected void tick(ServerPlayer player) {
        MobEffectInstance witherEffect = new MobEffectInstance(MobEffects.WITHER, -1, 2, false, false, false);
        player.addEffect(witherEffect);
        if (player.hurtTime == 10 && ticks < 80) {
            ModifiableSound.ADVANCEDDEATH_WITHER.play(player);
        }
    }

    @Override
    protected void begin(ServerPlayer player) {
    }

    @Override
    protected void end() {
        if (playerNotFound()) return;
        ServerPlayer player = getPlayer();
        player.removeEffect(MobEffects.WITHER);
    }
}
