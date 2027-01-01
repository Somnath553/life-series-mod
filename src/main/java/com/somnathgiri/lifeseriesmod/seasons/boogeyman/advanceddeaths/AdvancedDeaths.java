package com.somnathgiri.lifeseriesmod.seasons.boogeyman.advanceddeaths;

import com.somnathgiri.lifeseriesmod.seasons.boogeyman.advanceddeaths.deaths.DeathAnvil;
import com.somnathgiri.lifeseriesmod.seasons.boogeyman.advanceddeaths.deaths.DeathLightning;
import com.somnathgiri.lifeseriesmod.seasons.boogeyman.advanceddeaths.deaths.DeathWither;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public enum AdvancedDeaths {
    NULL,
    LIGHTNING,
    WITHER,
    ANVIL;

    @Nullable
    public AdvancedDeath getInstance(ServerPlayer player) {
        if (this == WITHER) return new DeathWither(player);
        if (this == ANVIL) return new DeathAnvil(player);
        if (this == LIGHTNING) return new DeathLightning(player);
        return null;
    }

    public static List<AdvancedDeaths> getAllDeaths() {
        List<AdvancedDeaths> result = new ArrayList<>(List.of(AdvancedDeaths.values()));
        result.remove(NULL);
        return result;
    }
}
