package com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.abilities;

import com.somnathgiri.lifeseriesmod.config.modifiable.ModifiableSound;
import com.somnathgiri.lifeseriesmod.network.packets.simple.SimplePackets;
import com.somnathgiri.lifeseriesmod.seasons.season.finallife.FinalLifeConfig;
import com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.Abilities;
import com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.abilities.template.ChargeAbility;
import com.somnathgiri.lifeseriesmod.utils.player.PlayerUtils;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.minecraft.server.level.ServerPlayer;

public class DashAbility extends ChargeAbility {
	public static final ConfigRef<Integer> RECHARGE_TICKS = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_DASH_RECHARGE_TICKS);
	private static final double GHOST_VIEW_DISTANCE = 128;

	public DashAbility() {
		super(Abilities.DASH, RECHARGE_TICKS);
	}

	// Triggered via packet sent from client, the client itself moves the player
	public void dash(ServerPlayer player) {
		if (!useCharge(player)) return;
		playSound(player, ModifiableSound.FINALLIFE_DASH, 0.25f, 1);
		for (ServerPlayer other : PlayerUtils.getAllPlayers()) {
			if (other == player || other.level() != player.level() || other.distanceToSqr(player) > GHOST_VIEW_DISTANCE * GHOST_VIEW_DISTANCE) continue;
			SimplePackets.DASH_GHOSTS.sendToClient(player.getId(), other);
		}
	}
}
