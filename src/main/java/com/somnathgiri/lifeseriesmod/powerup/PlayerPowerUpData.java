package com.somnathgiri.lifeseriesmod.powerup;

import com.somnathgiri.lifeseriesmod.network.ModNetwork;
import com.somnathgiri.lifeseriesmod.network.SyncPowerUpPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.PacketDistributor;

import javax.annotation.Nullable;

/**
 * Manages persisted per-player power-up state on the server and holds
 * a lightweight synced copy for the local client HUD and input handling.
 */
public final class PlayerPowerUpData {
    private static final String ROOT_TAG = "life_series_mod_powerup_data";
    private static final String KEY_POWERUP = "powerup";
    private static final String KEY_COOLDOWN = "cooldown_ticks";
    private static final String KEY_MAX_COOLDOWN = "max_cooldown_ticks";
    private static final String KEY_HOLDING_CRYSTAL = "holding_crystal_id";

    // Client-side cached state for the local player
    @Nullable
    private static PowerUp clientPowerUp = null;
    private static int clientCooldownTicks = 0;
    private static int clientMaxCooldownTicks = 0;
    private static boolean clientHoldingCrystal = false;

    private PlayerPowerUpData() {
    }

    private static CompoundTag getOrCreateTag(Player player) {
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(ROOT_TAG, CompoundTag.TAG_COMPOUND)) {
            persistent.put(ROOT_TAG, new CompoundTag());
        }
        return persistent.getCompound(ROOT_TAG);
    }

    @Nullable
    public static PowerUp getPowerUp(Player player) {
        CompoundTag tag = getOrCreateTag(player);
        return PowerUp.byId(tag.getString(KEY_POWERUP));
    }

    public static void setPowerUp(ServerPlayer player, @Nullable PowerUp powerUp) {
        // Clean up any active crystal before changing power-up
        CrystalThrowHandler.discardHeldCrystal(player);

        CompoundTag tag = getOrCreateTag(player);
        if (powerUp == null) {
            tag.remove(KEY_POWERUP);
            tag.putInt(KEY_COOLDOWN, 0);
            tag.putInt(KEY_MAX_COOLDOWN, 0);
        } else {
            tag.putString(KEY_POWERUP, powerUp.getId());
            tag.putInt(KEY_COOLDOWN, 0);
            tag.putInt(KEY_MAX_COOLDOWN, powerUp.getCooldownTicks());
        }
        tag.putInt(KEY_HOLDING_CRYSTAL, -1);
        sync(player);
    }

    public static int getCooldownTicks(Player player) {
        return getOrCreateTag(player).getInt(KEY_COOLDOWN);
    }

    public static int getMaxCooldownTicks(Player player) {
        CompoundTag tag = getOrCreateTag(player);
        int stored = tag.getInt(KEY_MAX_COOLDOWN);
        if (stored > 0) {
            return stored;
        }
        PowerUp powerUp = getPowerUp(player);
        return powerUp != null ? powerUp.getCooldownTicks() : 0;
    }

    public static void setCooldownTicks(ServerPlayer player, int ticks) {
        CompoundTag tag = getOrCreateTag(player);
        int clamped = Math.max(0, ticks);
        tag.putInt(KEY_COOLDOWN, clamped);
        if (clamped > tag.getInt(KEY_MAX_COOLDOWN)) {
            tag.putInt(KEY_MAX_COOLDOWN, clamped);
        }
    }

    public static void startCooldown(ServerPlayer player, int ticks) {
        CompoundTag tag = getOrCreateTag(player);
        int clamped = Math.max(0, ticks);
        tag.putInt(KEY_COOLDOWN, clamped);
        tag.putInt(KEY_MAX_COOLDOWN, clamped);
        sync(player);
    }

    public static void resetCooldown(ServerPlayer player) {
        CompoundTag tag = getOrCreateTag(player);
        tag.putInt(KEY_COOLDOWN, 0);
        PowerUp powerUp = getPowerUp(player);
        tag.putInt(KEY_MAX_COOLDOWN, powerUp != null ? powerUp.getCooldownTicks() : 0);
        sync(player);
    }

    public static int getHeldCrystalEntityId(Player player) {
        CompoundTag tag = getOrCreateTag(player);
        return tag.contains(KEY_HOLDING_CRYSTAL) ? tag.getInt(KEY_HOLDING_CRYSTAL) : -1;
    }

    public static boolean isHoldingCrystal(Player player) {
        return getHeldCrystalEntityId(player) != -1;
    }

    public static void setHeldCrystalEntityId(ServerPlayer player, int entityId) {
        getOrCreateTag(player).putInt(KEY_HOLDING_CRYSTAL, entityId);
        sync(player);
    }

    public static void copyFrom(Player original, Player clone) {
        CompoundTag origPersistent = original.getPersistentData();
        if (origPersistent.contains(ROOT_TAG, CompoundTag.TAG_COMPOUND)) {
            CompoundTag copied = origPersistent.getCompound(ROOT_TAG).copy();
            copied.putInt(KEY_HOLDING_CRYSTAL, -1);
            clone.getPersistentData().put(ROOT_TAG, copied);
        }
    }

    public static void sync(ServerPlayer player) {
        PowerUp powerUp = getPowerUp(player);
        String id = powerUp != null ? powerUp.getId() : "";
        int cooldown = getCooldownTicks(player);
        int maxCooldown = getMaxCooldownTicks(player);
        boolean holding = isHoldingCrystal(player);

        ModNetwork.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new SyncPowerUpPacket(id, cooldown, maxCooldown, holding)
        );
    }

    // ---- Client-side cache accessors ----

    public static void applyClientSync(String powerUpId, int cooldownTicks, int maxCooldownTicks, boolean holdingCrystal) {
        clientPowerUp = PowerUp.byId(powerUpId);
        clientCooldownTicks = Math.max(0, cooldownTicks);
        clientMaxCooldownTicks = Math.max(0, maxCooldownTicks);
        clientHoldingCrystal = holdingCrystal;
    }

    public static void tickClientCooldown() {
        if (clientCooldownTicks > 0) {
            clientCooldownTicks--;
        }
    }

    public static void clearClientState() {
        clientPowerUp = null;
        clientCooldownTicks = 0;
        clientMaxCooldownTicks = 0;
        clientHoldingCrystal = false;
    }

    @Nullable
    public static PowerUp getClientPowerUp() {
        return clientPowerUp;
    }

    public static int getClientCooldownTicks() {
        return clientCooldownTicks;
    }

    public static int getClientMaxCooldownTicks() {
        return clientMaxCooldownTicks;
    }

    public static boolean isClientHoldingCrystal() {
        return clientHoldingCrystal;
    }
}
