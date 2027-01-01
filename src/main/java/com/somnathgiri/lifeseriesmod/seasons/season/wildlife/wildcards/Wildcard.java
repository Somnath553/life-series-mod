package com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards;

import com.somnathgiri.lifeseriesmod.LifeSeries;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.WildLife;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards.wildcard.Callback;
import com.somnathgiri.lifeseriesmod.seasons.session.SessionTranscript;
import com.somnathgiri.lifeseriesmod.utils.world.DatapackIntegration;

import static com.somnathgiri.lifeseriesmod.LifeSeries.currentSession;
import static com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards.WildcardManager.getSeason;

public abstract class Wildcard {

    public boolean active = false;

    public abstract Wildcards getType();

    public void activate() {
        WildLife season = getSeason();
        if (season == null) return;
        active = true;
        LifeSeries.LOGGER.info("[WildLife] Activated Wildcard: {}", getType());
        SessionTranscript.activateWildcard(getType());
        DatapackIntegration.activateWildcard(getType());
    }

    public void deactivate() {
        WildLife season = getSeason();
        if (season == null) return;
        active = false;
        LifeSeries.LOGGER.info("[WildLife] Dectivated Wildcard: {}", getType());
        SessionTranscript.deactivateWildcard(getType());
        DatapackIntegration.deactivateWildcard(getType());
    }

    public void tickSessionOn() {}
    public void tick() {}
    public void softTick() {}

    public boolean isActive() {
        return active;
    }

    public static boolean isFinale() {
        return currentSession.isFinale() || (WildcardManager.isActiveWildcard(Wildcards.CALLBACK) && Callback.NERFED_WILDCARDS.get());
    }
}
