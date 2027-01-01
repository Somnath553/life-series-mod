package com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.abilities;

import com.somnathgiri.lifeseriesmod.seasons.season.finallife.FinalLifeConfig;
import com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.Abilities;
import com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.abilities.template.DamageReductionAbility;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.minecraft.tags.DamageTypeTags;

public class FeatherFallingAbility extends DamageReductionAbility {
	public static final double PERCENTAGE_PER_LEVEL = 0.12; // Feather Falling IV = 48%
	public static final ConfigRef<Integer> LEVEL = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_FEATHER_FALLING_LEVEL);

	public FeatherFallingAbility() {
		super(Abilities.FEATHER_FALLING, DamageTypeTags.IS_FALL, () -> Math.min(LEVEL.get() * PERCENTAGE_PER_LEVEL, 1));
	}
}
