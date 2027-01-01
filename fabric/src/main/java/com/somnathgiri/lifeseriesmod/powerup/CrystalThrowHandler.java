package com.somnathgiri.lifeseriesmod.powerup;

import com.somnathgiri.lifeseriesmod.entity.ThrownCrystalEntity;
import com.somnathgiri.lifeseriesmod.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Handles summoning (C key) and throwing (Right-Click) logic for the Crystal Throw power-up.
 */
public final class CrystalThrowHandler {
    private static final double THROW_SPEED = 1.25;
    private static final double THROW_UPWARD_BOOST = 0.28;

    private CrystalThrowHandler() {
    }

    public static void handleSummon(ServerPlayer player) {
        if (PlayerPowerUpData.getPowerUp(player) != PowerUp.CRYSTAL_THROW) {
            return;
        }

        // If already holding a valid crystal, toggle it off (put it away without cooldown)
        int heldId = PlayerPowerUpData.getHeldCrystalEntityId(player);
        if (heldId != -1) {
            Entity existing = player.level().getEntity(heldId);
            if (existing instanceof ThrownCrystalEntity crystal
                    && crystal.isAlive()
                    && crystal.getCrystalState() == ThrownCrystalEntity.STATE_HELD) {
                crystal.discard();
                PlayerPowerUpData.setHeldCrystalEntityId(player, -1);
                player.level().playSound(
                        null,
                        player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ENDERMAN_TELEPORT,
                        SoundSource.PLAYERS,
                        0.45F,
                        1.4F
                );
                return;
            }
            PlayerPowerUpData.setHeldCrystalEntityId(player, -1);
        }

        int cooldown = PlayerPowerUpData.getCooldownTicks(player);
        if (cooldown > 0) {
            int seconds = (int) Math.ceil(cooldown / 20.0);
            player.displayClientMessage(
                    Component.literal("Crystal Throw on cooldown (" + seconds + "s)")
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        summonCrystal(player);
    }

    public static void handleThrow(ServerPlayer player) {
        if (PlayerPowerUpData.getPowerUp(player) != PowerUp.CRYSTAL_THROW) {
            return;
        }

        int heldId = PlayerPowerUpData.getHeldCrystalEntityId(player);
        if (heldId == -1) {
            return;
        }

        Entity existing = player.level().getEntity(heldId);
        if (existing instanceof ThrownCrystalEntity crystal
                && crystal.isAlive()
                && crystal.getCrystalState() == ThrownCrystalEntity.STATE_HELD) {
            throwCrystal(player, crystal);
        } else {
            PlayerPowerUpData.setHeldCrystalEntityId(player, -1);
        }
    }

    private static void summonCrystal(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        ThrownCrystalEntity crystal = ModEntities.THROWN_CRYSTAL.get().create(level);
        if (crystal == null) {
            return;
        }

        double y = player.getY() + player.getBbHeight() + 0.45;
        crystal.setPos(player.getX(), y, player.getZ());
        crystal.setOwnerUuid(player.getUUID());
        crystal.setCrystalState(ThrownCrystalEntity.STATE_HELD);
        level.addFreshEntity(crystal);

        PlayerPowerUpData.setHeldCrystalEntityId(player, crystal.getId());

        level.playSound(
                null,
                player.getX(), player.getY(), player.getZ(),
                SoundEvents.END_PORTAL_FRAME_FILL,
                SoundSource.PLAYERS,
                0.85F,
                1.2F
        );
    }

    private static void throwCrystal(ServerPlayer player, ThrownCrystalEntity crystal) {
        Vec3 look = player.getLookAngle().normalize();
        Vec3 startPos = player.getEyePosition().add(look.scale(0.8));
        crystal.setPos(startPos.x, startPos.y - 0.5, startPos.z);

        Vec3 velocity = look.scale(THROW_SPEED).add(0.0, THROW_UPWARD_BOOST, 0.0);
        crystal.throwForward(velocity);

        PlayerPowerUpData.setHeldCrystalEntityId(player, -1);
        PlayerPowerUpData.startCooldown(player, PowerUpConfig.getCrystalCooldownTicks());

        player.level().playSound(
                null,
                player.getX(), player.getY(), player.getZ(),
                SoundEvents.TRIDENT_THROW,
                SoundSource.PLAYERS,
                1.0F,
                0.9F
        );
    }

    public static void discardHeldCrystal(ServerPlayer player) {
        int heldId = PlayerPowerUpData.getHeldCrystalEntityId(player);
        if (heldId != -1) {
            Entity existing = player.level().getEntity(heldId);
            if (existing instanceof ThrownCrystalEntity crystal
                    && crystal.getCrystalState() == ThrownCrystalEntity.STATE_HELD) {
                crystal.discard();
            }
            PlayerPowerUpData.setHeldCrystalEntityId(player, -1);
        }
    }
}
