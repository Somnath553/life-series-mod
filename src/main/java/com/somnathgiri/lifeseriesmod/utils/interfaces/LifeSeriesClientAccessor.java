package com.somnathgiri.lifeseriesmod.utils.interfaces;

import com.somnathgiri.lifeseriesmod.seasons.season.Seasons;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards.Wildcards;

import java.util.List;

public interface LifeSeriesClientAccessor {
    boolean isReplay();
    boolean isDisabledServerSide();
    Seasons getCurrentSeason();
    List<Wildcards> getActiveWildcards();
}
