package com.somnathgiri.lifeseriesmod;

import com.mojang.logging.LogUtils;
import com.somnathgiri.lifeseriesmod.client.ModClientEvents;
import com.somnathgiri.lifeseriesmod.commands.PowerUpCommands;
import com.somnathgiri.lifeseriesmod.network.ModNetwork;
import com.somnathgiri.lifeseriesmod.powerup.PowerUpConfig;
import com.somnathgiri.lifeseriesmod.powerup.PowerUpEvents;
import com.somnathgiri.lifeseriesmod.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(LifeSeriesMod.MODID)
public class LifeSeriesMod {
    public static final String MODID = "life_series_mod";
    private static final Logger LOGGER = LogUtils.getLogger();

    public LifeSeriesMod(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        ModEntities.register(modEventBus);
        modEventBus.addListener(this::commonSetup);

        MinecraftForge.EVENT_BUS.register(new PowerUpEvents());
        MinecraftForge.EVENT_BUS.register(new PowerUpCommands());

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ModClientEvents.init(modEventBus);
        }
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        PowerUpConfig.load();
        ModNetwork.register();
        LOGGER.info("Life series mod loaded");
    }
}
