package com.somnathgiri.lifeseriesmod.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;

@Mixin(value = AbstractArrow.class, priority = 1)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public interface AbstractArrowAccessor {
    @Accessor("inGroundTime")
    int ls$getInGroundTime();
}
