package com.somnathgiri.lifeseriesmod.seasons.season.doublelife;

import com.somnathgiri.lifeseriesmod.seasons.secretsociety.SecretSociety;
import com.somnathgiri.lifeseriesmod.utils.interfaces.IPlayer;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

import static com.somnathgiri.lifeseriesmod.LifeSeries.currentSeason;

public class DoubleLifeSecretSociety extends SecretSociety {

	@Override
	public int addMember(List<ServerPlayer> memberPlayers, ServerPlayer player) {
		if (!DoubleLife.SOULBOUND_SECRET_SOCIETY.get()) {
			return super.addMember(memberPlayers, player);
		}
		memberPlayers.add(player);
		if (currentSeason instanceof DoubleLife doubleLife) {
			ServerPlayer soulmate = doubleLife.getSoulmate(player);
			if (soulmate != null && ((IPlayer) soulmate).ls$isAlive()) {
				memberPlayers.add(soulmate);
				return 2;
			}
		}
		return 1;
	}
}
