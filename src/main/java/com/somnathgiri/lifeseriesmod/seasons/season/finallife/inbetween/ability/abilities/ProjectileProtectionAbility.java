package com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.abilities;

import com.somnathgiri.lifeseriesmod.seasons.season.finallife.FinalLifeConfig;
import com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.Abilities;
import com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.abilities.template.DamageReductionAbility;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.minecraft.tags.DamageTypeTags;

public class ProjectileProtectionAbility extends DamageReductionAbility {
	public static final ConfigRef<Double> PERCENTAGE = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_PROJECTILE_PROTECTION_PERCENTAGE);

	public ProjectileProtectionAbility() {
		super(Abilities.PROJECTILE_PROTECTION, DamageTypeTags.IS_PROJECTILE, PERCENTAGE);
	}
}
