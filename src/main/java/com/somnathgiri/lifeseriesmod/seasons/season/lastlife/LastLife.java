package com.somnathgiri.lifeseriesmod.seasons.season.lastlife;

import com.somnathgiri.lifeseriesmod.config.SeasonConfig;
import com.somnathgiri.lifeseriesmod.seasons.season.Season;
import com.somnathgiri.lifeseriesmod.seasons.season.Seasons;

public class LastLife extends Season {

    @Override
    public Seasons getSeason() {
        return Seasons.LAST_LIFE;
    }

    @Override
    public SeasonConfig createConfig() {
        return new LastLifeConfig();
    }
}
