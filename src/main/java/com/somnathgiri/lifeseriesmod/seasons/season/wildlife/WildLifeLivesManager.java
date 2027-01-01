package com.somnathgiri.lifeseriesmod.seasons.season.wildlife;

import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards.wildcard.superpowers.Superpower;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards.wildcard.superpowers.Superpowers;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards.wildcard.superpowers.SuperpowersWildcard;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards.wildcard.superpowers.superpower.AstralProjection;
import com.somnathgiri.lifeseriesmod.seasons.util.LivesManager;
import net.minecraft.server.level.ServerPlayer;

public class WildLifeLivesManager extends LivesManager {
    @Override
    public void onPlayerLivesChanged(ServerPlayer player) {
        super.onPlayerLivesChanged(player);
        Superpower power = SuperpowersWildcard.getSuperpowerInstance(player);
        if (power instanceof AstralProjection astralPower && SuperpowersWildcard.hasActivatedPower(player, Superpowers.ASTRAL_PROJECTION)) {
            astralPower.onChangeLives();
        }
    }
}
