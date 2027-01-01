package com.somnathgiri.lifeseriesmod.seasons.season.aprilfools.reallife;

import com.somnathgiri.lifeseriesmod.config.SeasonConfig;
import com.somnathgiri.lifeseriesmod.seasons.season.Seasons;
import com.somnathgiri.lifeseriesmod.seasons.season.thirdlife.ThirdLife;

public class RealLife extends ThirdLife {
    @Override
    public Seasons getSeason() {
        return Seasons.REAL_LIFE;
    }

    @Override
    public SeasonConfig createConfig() {
        return new RealLifeConfig();
    }
}
