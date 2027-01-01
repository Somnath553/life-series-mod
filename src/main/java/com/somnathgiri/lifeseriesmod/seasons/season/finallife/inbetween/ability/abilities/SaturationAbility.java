package com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.abilities;

import com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.Abilities;
import com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.Ability;
import com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.AbilityManager;
import net.minecraft.server.level.ServerPlayer;

public class SaturationAbility extends Ability {
	public SaturationAbility() {
		super(Abilities.SATURATION);
	}

	public static int modifyTickTimer(ServerPlayer player, int foodLevel, int tickTimer) {
		if (tickTimer <= 0 || foodLevel < 18) return tickTimer;
		if (!AbilityManager.hasAbility(player, Abilities.SATURATION)) return tickTimer;
		return tickTimer + 1;
	}
}
