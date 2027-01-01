package com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.abilities;

import com.somnathgiri.lifeseriesmod.seasons.season.finallife.FinalLifeConfig;
import com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.Abilities;
import com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.Ability;
import com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.AbilityManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

public class MoreDropsAbility extends Ability {
	@Nullable
	public static Entity capturedEntity;

	public MoreDropsAbility() {
		super(Abilities.MORE_DROPS);
	}

	public static boolean hasMoreDrops(@Nullable Entity entity) {
		return entity instanceof ServerPlayer player && AbilityManager.hasAbility(player, Abilities.MORE_DROPS);
	}

	public static int getLootingLevelAdd() {
		return FinalLifeConfig.get().ABILITY_MORE_DROPS_LOOTING_LEVEL_ADD.get();
	}

	public static int getFortuneLevelAdd() {
		return FinalLifeConfig.get().ABILITY_MORE_DROPS_FORTUNE_LEVEL_ADD.get();
	}
}
