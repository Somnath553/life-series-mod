package com.somnathgiri.lifeseriesmod.seasons.season.pastlife;

import com.somnathgiri.lifeseriesmod.config.SeasonConfig;
import com.somnathgiri.lifeseriesmod.config.modifiable.ModifiableText;
import com.somnathgiri.lifeseriesmod.network.LifeSeriesNetworkHandlerServer;
import com.somnathgiri.lifeseriesmod.network.packets.simple.SimplePackets;
import com.somnathgiri.lifeseriesmod.seasons.boogeyman.BoogeymanManager;
import com.somnathgiri.lifeseriesmod.seasons.season.Season;
import com.somnathgiri.lifeseriesmod.seasons.season.Seasons;
import com.somnathgiri.lifeseriesmod.utils.interfaces.IPlayer;
import com.somnathgiri.lifeseriesmod.utils.other.TaskScheduler;
import com.somnathgiri.lifeseriesmod.utils.player.PlayerUtils;
import net.mat0u5.matlib.utils.other.Time;
import net.minecraft.server.level.ServerPlayer;

public class PastLife extends Season {
    @Override
    public Seasons getSeason() {
        return Seasons.PAST_LIFE;
    }

    @Override
    public SeasonConfig createConfig() {
        return new PastLifeConfig();
    }

    @Override
    public BoogeymanManager createBoogeymanManager() {
        return new PastLifeBoogeymanManager();
    }

    @Override
    public void addSessionActions() {
        if (boogeymanManager.BOOGEYMAN_ENABLED.get() && secretSociety.SOCIETY_ENABLED.get()) {
            TaskScheduler.scheduleTask(Time.seconds(1), this::requestSessionAction);
            return;
        }
        super.addSessionActions();
    }

    public void requestSessionAction() {
        for (ServerPlayer player : PlayerUtils.getAdminPlayers()) {
            if (LifeSeriesNetworkHandlerServer.wasHandshakeSuccessful(player)) {
                SimplePackets.PAST_LIFE_CHOOSE_TWIST.sendToClient(player);
            }
            else {
                ((IPlayer) player).ls$message(ModifiableText.PASTLIFE_SESSION_START.get());
            }
        }
    }
}
