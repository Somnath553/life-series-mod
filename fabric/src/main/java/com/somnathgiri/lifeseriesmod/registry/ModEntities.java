package com.somnathgiri.lifeseriesmod.registry;

import com.somnathgiri.lifeseriesmod.LifeSeriesModFabric;
import com.somnathgiri.lifeseriesmod.entity.ThrownCrystalEntity;
import com.somnathgiri.lifeseriesmod.entity.ThrownWeaponEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import java.util.function.Supplier;

public final class ModEntities {
    private static final EntityType<ThrownCrystalEntity> THROWN_CRYSTAL_TYPE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            new ResourceLocation(LifeSeriesModFabric.MODID, "thrown_crystal"),
            FabricEntityTypeBuilder.create(MobCategory.MISC, ThrownCrystalEntity::new)
                    .dimensions(EntityDimensions.fixed(2.0F, 2.0F))
                    .trackRangeChunks(16)
                    .trackedUpdateRate(1)
                    .build()
    );

    private static final EntityType<ThrownWeaponEntity> THROWN_WEAPON_TYPE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            new ResourceLocation(LifeSeriesModFabric.MODID, "thrown_weapon"),
            FabricEntityTypeBuilder.create(MobCategory.MISC, ThrownWeaponEntity::new)
                    .dimensions(EntityDimensions.fixed(0.85F, 0.85F))
                    .trackRangeChunks(16)
                    .trackedUpdateRate(1)
                    .build()
    );

    public static final Supplier<EntityType<ThrownCrystalEntity>> THROWN_CRYSTAL = () -> THROWN_CRYSTAL_TYPE;
    public static final Supplier<EntityType<ThrownWeaponEntity>> THROWN_WEAPON = () -> THROWN_WEAPON_TYPE;

    private ModEntities() {
    }

    public static void register() {
        // Static initialization registers both entities
    }
}
