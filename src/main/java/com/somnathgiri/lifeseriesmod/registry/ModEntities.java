package com.somnathgiri.lifeseriesmod.registry;

import com.somnathgiri.lifeseriesmod.LifeSeriesMod;
import com.somnathgiri.lifeseriesmod.entity.ThrownCrystalEntity;
import com.somnathgiri.lifeseriesmod.entity.ThrownWeaponEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, LifeSeriesMod.MODID);

    public static final RegistryObject<EntityType<ThrownCrystalEntity>> THROWN_CRYSTAL =
            ENTITIES.register("thrown_crystal", () ->
                    EntityType.Builder.<ThrownCrystalEntity>of(ThrownCrystalEntity::new, MobCategory.MISC)
                            .sized(2.0F, 2.0F)
                            .clientTrackingRange(16)
                            .updateInterval(1)
                            .build("thrown_crystal")
            );

    public static final RegistryObject<EntityType<ThrownWeaponEntity>> THROWN_WEAPON =
            ENTITIES.register("thrown_weapon", () ->
                    EntityType.Builder.<ThrownWeaponEntity>of(ThrownWeaponEntity::new, MobCategory.MISC)
                            .sized(0.85F, 0.85F)
                            .clientTrackingRange(16)
                            .updateInterval(1)
                            .build("thrown_weapon")
            );

    private ModEntities() {
    }

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
    }
}
