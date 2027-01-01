package com.somnathgiri.lifeseriesmod.entity;

import com.somnathgiri.lifeseriesmod.powerup.HeldCrystalTracker;
import com.somnathgiri.lifeseriesmod.powerup.PlayerPowerUpData;
import com.somnathgiri.lifeseriesmod.powerup.PowerUp;
import com.somnathgiri.lifeseriesmod.powerup.PowerUpConfig;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;
import java.util.Optional;
import java.util.UUID;

/**
 * Custom End Crystal used by the Crystal Throw power-up.
 * Lifecycle:
 *   HELD   -> floats smoothly above the owner's head while their arms are raised (protected from hits).
 *   FLYING -> flies forward in an arc with gravity after being thrown (can be hit/shot to explode!).
 *   LANDED -> rests in place like a normal End Crystal; punching, shooting arrows, or nearby blasts detonate it.
 */
public class ThrownCrystalEntity extends EndCrystal {
    public static final int STATE_HELD = 0;
    public static final int STATE_FLYING = 1;
    public static final int STATE_LANDED = 2;

    private static final double GRAVITY = 0.045;
    private static final double AIR_DRAG = 0.99;
    private static final float BLAST_RADIUS = 6.0F;

    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(ThrownCrystalEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER_UUID =
            SynchedEntityData.defineId(ThrownCrystalEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    public ThrownCrystalEntity(EntityType<? extends ThrownCrystalEntity> entityType, Level level) {
        super(entityType, level);
        this.setShowBottom(false);
        this.setNoGravity(true);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STATE, STATE_HELD);
        this.entityData.define(DATA_OWNER_UUID, Optional.empty());
    }

    public int getCrystalState() {
        return this.entityData.get(DATA_STATE);
    }

    public void setCrystalState(int state) {
        int previous = getCrystalState();
        this.entityData.set(DATA_STATE, state);
        if (this.level().isClientSide && previous == STATE_HELD && state != STATE_HELD) {
            getOwnerUuid().ifPresent(uuid -> HeldCrystalTracker.unmarkEntity(uuid, this.getId()));
        }
    }

    public Optional<UUID> getOwnerUuid() {
        return this.entityData.get(DATA_OWNER_UUID);
    }

    public void setOwnerUuid(@Nullable UUID uuid) {
        this.entityData.set(DATA_OWNER_UUID, Optional.ofNullable(uuid));
    }

    public void throwForward(Vec3 velocity) {
        this.setCrystalState(STATE_FLYING);
        this.setDeltaMovement(velocity);
        this.hasImpulse = true;
    }

    @Override
    public void tick() {
        this.time++;

        int state = getCrystalState();

        if (this.level().isClientSide) {
            if (state == STATE_HELD) {
                getOwnerUuid().ifPresent(uuid -> {
                    HeldCrystalTracker.markHolding(uuid, this.getId());
                    Player owner = this.level().getPlayerByUUID(uuid);
                    if (owner != null) {
                        double targetY = owner.getY() + owner.getBbHeight() + 0.45;
                        this.setPos(owner.getX(), targetY, owner.getZ());
                    }
                });
            } else {
                getOwnerUuid().ifPresent(uuid -> HeldCrystalTracker.unmarkEntity(uuid, this.getId()));
            }
            return;
        }

        // Server-side state machine
        if (state == STATE_HELD) {
            Optional<UUID> ownerOpt = getOwnerUuid();
            if (ownerOpt.isEmpty()) {
                this.discard();
                return;
            }
            Player owner = this.level().getPlayerByUUID(ownerOpt.get());
            if (!(owner instanceof ServerPlayer serverPlayer)
                    || !serverPlayer.isAlive()
                    || PlayerPowerUpData.getPowerUp(serverPlayer) != PowerUp.CRYSTAL_THROW) {
                this.discard();
                return;
            }
            double targetY = serverPlayer.getY() + serverPlayer.getBbHeight() + 0.45;
            this.setPos(serverPlayer.getX(), targetY, serverPlayer.getZ());
            this.setDeltaMovement(Vec3.ZERO);
        } else if (state == STATE_FLYING) {
            Vec3 currentPos = this.position();
            Vec3 vel = this.getDeltaMovement().add(0.0, -GRAVITY, 0.0).scale(AIR_DRAG);
            Vec3 nextPos = currentPos.add(vel);

            BlockHitResult hitResult = this.level().clip(new ClipContext(
                    currentPos.add(0.0, 0.5, 0.0),
                    nextPos.add(0.0, 0.5, 0.0),
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE,
                    this
            ));

            if (hitResult.getType() == HitResult.Type.BLOCK) {
                Vec3 hitLoc = hitResult.getLocation();
                Direction face = hitResult.getDirection();
                double landX = hitLoc.x + face.getStepX() * 0.45;
                double landY = face == Direction.UP ? hitLoc.y : hitLoc.y - 0.5 + face.getStepY() * 0.45;
                double landZ = hitLoc.z + face.getStepZ() * 0.45;

                this.setPos(landX, landY, landZ);
                this.setDeltaMovement(Vec3.ZERO);
                this.setCrystalState(STATE_LANDED);
                this.level().playSound(
                        null,
                        landX, landY, landZ,
                        SoundEvents.AMETHYST_BLOCK_CHIME,
                        SoundSource.PLAYERS,
                        1.0F,
                        1.0F
                );
            } else {
                this.setDeltaMovement(vel);
                this.setPos(nextPos.x, nextPos.y, nextPos.z);

                if (this.getY() < this.level().getMinBuildHeight() - 16) {
                    this.discard();
                }
            }
        }
        // STATE_LANDED: sits in place and rotates like a normal End Crystal until hit/shot
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) {
            return false;
        }
        if (source.is(DamageTypes.GENERIC_KILL)) {
            this.discard();
            return true;
        }
        if (!this.isRemoved() && !this.level().isClientSide) {
            this.remove(RemovalReason.KILLED);
            DamageSource blastSource = this.damageSources().explosion(this, source.getEntity());
            Level.ExplosionInteraction interaction = PowerUpConfig.isCrystalTerrainDamage()
                    ? Level.ExplosionInteraction.BLOCK
                    : Level.ExplosionInteraction.NONE;
            this.level().explode(
                    this,
                    blastSource,
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    BLAST_RADIUS,
                    false,
                    interaction
            );
        }
        return true;
    }

    @Override
    public boolean isPickable() {
        // Not targetable while held overhead; fully interactive (arrows, punch, etc.) once thrown
        return getCrystalState() != STATE_HELD && !this.isRemoved();
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (source.is(DamageTypes.GENERIC_KILL)) {
            return false;
        }
        return getCrystalState() == STATE_HELD;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (this.level().isClientSide) {
            getOwnerUuid().ifPresent(uuid -> HeldCrystalTracker.unmarkEntity(uuid, this.getId()));
        }
        super.remove(reason);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("CrystalState", getCrystalState());
        getOwnerUuid().ifPresent(uuid -> tag.putUUID("OwnerUUID", uuid));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setShowBottom(false);
        if (tag.contains("CrystalState")) {
            setCrystalState(tag.getInt("CrystalState"));
        }
        if (tag.hasUUID("OwnerUUID")) {
            setOwnerUuid(tag.getUUID("OwnerUUID"));
        }
    }
}
