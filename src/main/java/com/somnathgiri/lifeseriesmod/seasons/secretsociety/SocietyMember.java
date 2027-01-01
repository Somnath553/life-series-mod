package com.somnathgiri.lifeseriesmod.seasons.secretsociety;

import com.somnathgiri.lifeseriesmod.utils.player.PlayerUtils;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public class SocietyMember {
    public final UUID uuid;
    public boolean initiated = false;
    public SocietyMember(ServerPlayer player) {
        this.uuid = player.getUUID();
    }
    public ServerPlayer getPlayer() {
        return PlayerUtils.getPlayer(uuid);
    }
}
