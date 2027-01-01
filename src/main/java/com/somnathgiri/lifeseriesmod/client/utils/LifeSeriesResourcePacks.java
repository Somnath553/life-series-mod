package com.somnathgiri.lifeseriesmod.client.utils;

import com.somnathgiri.lifeseriesmod.LifeSeries;
import com.somnathgiri.lifeseriesmod.client.LifeSeriesClient;
import com.somnathgiri.lifeseriesmod.client.utils.enums.MinimalArmorBehavior;
import com.somnathgiri.lifeseriesmod.seasons.season.Seasons;
import net.mat0u5.matlib.client.utils.ClientResourcePacks;

import static com.somnathgiri.lifeseriesmod.client.LifeSeriesClient.clientConfig;

public class LifeSeriesResourcePacks {
	private static final String MINIMAL_ARMOR_RESOURCEPACK = "life_series_mod:minimal_armor";
	private static final String NICELIFE_NETHER_RESOURCEPACK = "life_series_mod:nicelife";

	public static void checkClientPacks() {
		boolean enableMinimalArmorPack = true;
		MinimalArmorBehavior armorbehavior = clientConfig.MINIMAL_ARMOR.get();
		if (armorbehavior == MinimalArmorBehavior.FALSE) enableMinimalArmorPack = false;
		if (armorbehavior == MinimalArmorBehavior.MATCH_SERVER) enableMinimalArmorPack = LifeSeriesClient.SERVER_MINIMAL_ARMOR;

		if (armorbehavior != MinimalArmorBehavior.MATCH_SERVER || LifeSeriesClient.RECEIVED_SERVER_MINIMAL_ARMOR) {
			ClientResourcePacks.setClientResourcepack(MINIMAL_ARMOR_RESOURCEPACK, enableMinimalArmorPack);
		}
		boolean niceLife = LifeSeries.isSeason(Seasons.NICE_LIFE);
		if (!niceLife || LifeSeriesClient.RECEIVED_SNOWY_NETHER) {
			ClientResourcePacks.setClientResourcepack(NICELIFE_NETHER_RESOURCEPACK, niceLife && LifeSeriesClient.NICELIFE_SNOWY_NETHER);
		}
	}
}
