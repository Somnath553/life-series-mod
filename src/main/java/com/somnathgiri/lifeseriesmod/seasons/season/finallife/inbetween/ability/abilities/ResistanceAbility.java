package com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.abilities;

import com.somnathgiri.lifeseriesmod.seasons.season.finallife.FinalLifeConfig;
import com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.Abilities;
import com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.abilities.template.EffectAbility;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.minecraft.world.effect.MobEffects;

public class ResistanceAbility extends EffectAbility {
	public static final ConfigRef<Integer> AMPLIFIER = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_RESISTANCE_AMPLIFIER);

	public ResistanceAbility() {
		super(Abilities.RESISTANCE, MobEffects.RESISTANCE, AMPLIFIER);
	}
}
