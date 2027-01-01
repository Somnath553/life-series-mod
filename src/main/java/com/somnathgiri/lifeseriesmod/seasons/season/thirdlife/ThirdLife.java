package com.somnathgiri.lifeseriesmod.seasons.season.thirdlife;

import com.somnathgiri.lifeseriesmod.config.SeasonConfig;
import com.somnathgiri.lifeseriesmod.seasons.season.Season;
import com.somnathgiri.lifeseriesmod.seasons.season.Seasons;

public class ThirdLife extends Season {
    @Override
    public Seasons getSeason() {
        return Seasons.THIRD_LIFE;
    }

    @Override
    public SeasonConfig createConfig() {
        return new ThirdLifeConfig();
    }
}
