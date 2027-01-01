package com.somnathgiri.lifeseriesmod.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Spinning boomerang weapon projectile used by Sword Throw and Axe Throw.
 * Travels in a circular arc away from and back to the player, damaging and
 * knocking back any living entity it passes through.
 */
public class ThrownWeaponEntity extends Entity {
    private static final int MAX_FLIGHT_TICKS = 40;
    private static final double ORBIT_FORWARD_RANGE = 8.5;
    private static final double ORBIT_SIDE_WIDTH = 4.2;

    private static final EntityDataAccessor<ItemStack> DATA_STACK =
            SynchedEntityData.defineId(ThrownWeaponEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER_UUID =
            SynchedEntityData.defineId(ThrownWeaponEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    private Vec3 forwardDir = new Vec3(0, 0, 1);
    private Vec3 rightDir = new Vec3(1, 0, 0);
    private Vec3 startOrigin = Vec3.ZERO;
    private float damage = 8.0F;
    private double knockback = 0.65;
    private int flightTick = 0;
    private final Set<Integer> hitEntityIds = new HashSet<>();

    public ThrownWeaponEntity(EntityType<? extends ThrownWeaponEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    public void configure(Player owner, ItemStack stack, Vec3 lookDir, float damage, double knockback) {
        this.setOwnerUuid(owner.getUUID());
        this.setWeaponStack(stack.copy());
        this.damage = damage;
        this.knockback = knockback;

        // Build clean horizontal-friendly forward and right vectors for the circular sweep
        Vec3 normalized = lookDir.normalize();
        this.forwardDir = normalized;
        Vec3 right = normalized.cross(new Vec3(0, 1, 0));
        if (right.lengthSqr() < 0.001) {
            right = new Vec3(1, 0, 0);
        }
        this.rightDir = right.normalize();
        this.startOrigin = owner.getEyePosition().add(0, -0.25, 0);
        this.setPos(startOrigin.x, startOrigin.y, startOrigin.z);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_STACK, new ItemStack(Items.DIAMOND_SWORD));
        this.entityData.define(DATA_OWNER_UUID, Optional.empty());
    }

    public ItemStack getWeaponStack() {
        return this.entityData.get(DATA_STACK);
    }

    public void setWeaponStack(ItemStack stack) {
        this.entityData.set(DATA_STACK, stack);
    }

    public Optional<UUID> getOwnerUuid() {
        return this.entityData.get(DATA_OWNER_UUID);
    }

    public void setOwnerUuid(@Nullable UUID uuid) {
        this.entityData.set(DATA_OWNER_UUID, Optional.ofNullable(uuid));
    }

    @Override
    public void tick() {
        super.tick();
        flightTick++;

        if (this.level().isClientSide) {
            return;
        }

        if (flightTick >= MAX_FLIGHT_TICKS) {
            this.discard();
            return;
        }

        // Parametric circular loop: starts at player, sweeps forward and sideways, returns to player
        double progress = (double) flightTick / (double) MAX_FLIGHT_TICKS; // 0 -> 1
        double theta = progress * Math.PI * 2.0; // 0 -> 2π

        double forwardDist = ((1.0 - Math.cos(theta)) * 0.5) * ORBIT_FORWARD_RANGE;
        double sideDist = Math.sin(theta) * ORBIT_SIDE_WIDTH;

        // Anchor the return smoothly to the moving owner so it always comes back to them
        Vec3 anchor = startOrigin;
        Optional<UUID> ownerOpt = getOwnerUuid();
        Player owner = ownerOpt.map(uuid -> this.level().getPlayerByUUID(uuid)).orElse(null);
        if (owner != null && owner.isAlive()) {
            double blendToOwner = progress * progress; // gradually tracks owner on the return arc
            Vec3 ownerEye = owner.getEyePosition().add(0, -0.25, 0);
            anchor = startOrigin.lerp(ownerEye, blendToOwner);
        }

        Vec3 targetPos = anchor
                .add(forwardDir.scale(forwardDist))
                .add(rightDir.scale(sideDist));

        Vec3 vel = targetPos.subtract(this.position());
        this.setDeltaMovement(vel);
        this.setPos(targetPos.x, targetPos.y, targetPos.z);

        // Hit nearby living entities along the path
        AABB hitBox = this.getBoundingBox().inflate(0.55);
        List<LivingEntity> targets = this.level().getEntitiesOfClass(
                LivingEntity.class,
                hitBox,
                e -> e.isAlive()
                        && (owner == null || !e.getUUID().equals(owner.getUUID()))
                        && !hitEntityIds.contains(e.getId())
        );

        for (LivingEntity target : targets) {
            hitEntityIds.add(target.getId());
            if (damage > 0.0F) {
                if (owner != null) {
                    target.hurt(this.damageSources().playerAttack(owner), damage);
                } else {
                    target.hurt(this.damageSources().generic(), damage);
                }
            }
            // Small knockback outward from throw direction
            Vec3 kbDir = target.position().subtract(anchor);
            if (kbDir.lengthSqr() < 0.001) {
                kbDir = forwardDir;
            }
            kbDir = new Vec3(kbDir.x, 0.0, kbDir.z).normalize();
            target.push(kbDir.x * knockback, 0.22, kbDir.z * knockback);
            target.hurtMarked = true;

            this.level().playSound(
                    null,
                    target.getX(), target.getY(), target.getZ(),
                    SoundEvents.PLAYER_ATTACK_SWEEP,
                    SoundSource.PLAYERS,
                    0.9F,
                    1.15F
            );
        }
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("WeaponStack", CompoundTag.TAG_COMPOUND)) {
            setWeaponStack(ItemStack.of(tag.getCompound("WeaponStack")));
        }
        if (tag.hasUUID("OwnerUUID")) {
            setOwnerUuid(tag.getUUID("OwnerUUID"));
        }
        this.flightTick = tag.getInt("FlightTick");
        this.damage = tag.getFloat("Damage");
        this.knockback = tag.getDouble("Knockback");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.put("WeaponStack", getWeaponStack().save(new CompoundTag()));
        getOwnerUuid().ifPresent(uuid -> tag.putUUID("OwnerUUID", uuid));
        tag.putInt("FlightTick", this.flightTick);
        tag.putFloat("Damage", this.damage);
        tag.putDouble("Knockback", this.knockback);
    }
}
