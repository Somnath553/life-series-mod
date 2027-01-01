package com.somnathgiri.lifeseriesmod.powerup;

import com.somnathgiri.lifeseriesmod.network.ModNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;

import org.jetbrains.annotations.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Manages persisted per-player power-up state on Fabric via Minecraft SavedData
 * and holds a lightweight synced copy for the local client HUD and input handling.
 */
public final class PlayerPowerUpData {
    private static final String SAVED_DATA_NAME = "life_series_mod_powerups";

    // Client-side cached state for the local player
    @Nullable
    private static PowerUp clientPowerUp = null;
    private static int clientCooldownTicks = 0;
    private static int clientMaxCooldownTicks = 0;
    private static boolean clientHoldingCrystal = false;
    private static int clientInvisTicks = 0;

    private PlayerPowerUpData() {
    }

    private static PowerUpSavedData getData(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                PowerUpSavedData::load,
                PowerUpSavedData::new,
                SAVED_DATA_NAME
        );
    }

    private static PlayerEntry getOrCreate(ServerPlayer player) {
        PowerUpSavedData data = getData(player.server);
        return data.entries.computeIfAbsent(player.getUUID(), id -> new PlayerEntry());
    }

    @Nullable
    public static PowerUp getPowerUp(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            return PowerUp.byId(getOrCreate(serverPlayer).powerUpId);
        }
        return PlayerPublicStateTracker.getPowerUp(player.getUUID());
    }

    public static void setPowerUp(ServerPlayer player, @Nullable PowerUp powerUp) {
        CrystalThrowHandler.discardHeldCrystal(player);
        if (getInvisTicks(player) > 0) {
            setInvisTicks(player, 0);
        }

        PowerUpSavedData data = getData(player.server);
        PlayerEntry entry = getOrCreate(player);
        if (powerUp == null) {
            entry.powerUpId = "";
            entry.cooldownTicks = 0;
            entry.maxCooldownTicks = 0;
        } else {
            entry.powerUpId = powerUp.getId();
            entry.cooldownTicks = 0;
            entry.maxCooldownTicks = powerUp.getCooldownTicks();
        }
        entry.heldCrystalId = -1;
        data.setDirty();

        sync(player);
        broadcastPublicState(player);
    }

    public static int getCooldownTicks(ServerPlayer player) {
        return getOrCreate(player).cooldownTicks;
    }

    public static int getMaxCooldownTicks(ServerPlayer player) {
        PlayerEntry entry = getOrCreate(player);
        if (entry.maxCooldownTicks > 0) {
            return entry.maxCooldownTicks;
        }
        PowerUp powerUp = PowerUp.byId(entry.powerUpId);
        return powerUp != null ? powerUp.getCooldownTicks() : 0;
    }

    public static void setCooldownTicks(ServerPlayer player, int ticks) {
        PowerUpSavedData data = getData(player.server);
        PlayerEntry entry = getOrCreate(player);
        int clamped = Math.max(0, ticks);
        entry.cooldownTicks = clamped;
        if (clamped > entry.maxCooldownTicks) {
            entry.maxCooldownTicks = clamped;
        }
        data.setDirty();
    }

    public static void startCooldown(ServerPlayer player, int ticks) {
        PowerUpSavedData data = getData(player.server);
        PlayerEntry entry = getOrCreate(player);
        int clamped = Math.max(0, ticks);
        entry.cooldownTicks = clamped;
        entry.maxCooldownTicks = clamped;
        data.setDirty();
        sync(player);
    }

    public static void resetCooldown(ServerPlayer player) {
        PowerUpSavedData data = getData(player.server);
        PlayerEntry entry = getOrCreate(player);
        entry.cooldownTicks = 0;
        PowerUp powerUp = PowerUp.byId(entry.powerUpId);
        entry.maxCooldownTicks = powerUp != null ? powerUp.getCooldownTicks() : 0;
        data.setDirty();
        sync(player);
    }

    public static int getHeldCrystalEntityId(ServerPlayer player) {
        return getOrCreate(player).heldCrystalId;
    }

    public static boolean isHoldingCrystal(ServerPlayer player) {
        return getHeldCrystalEntityId(player) != -1;
    }

    public static void setHeldCrystalEntityId(ServerPlayer player, int entityId) {
        getOrCreate(player).heldCrystalId = entityId;
        sync(player);
    }

    public static int getInvisTicks(ServerPlayer player) {
        return getOrCreate(player).invisTicks;
    }

    public static boolean isFullyInvisible(ServerPlayer player) {
        return getInvisTicks(player) > 0;
    }

    public static void setInvisTicks(ServerPlayer player, int ticks) {
        PlayerEntry entry = getOrCreate(player);
        boolean wasInvis = entry.invisTicks > 0;
        entry.invisTicks = Math.max(0, ticks);
        boolean isNowInvis = entry.invisTicks > 0;
        if (wasInvis != isNowInvis) {
            broadcastPublicState(player);
        }
    }

    public static void sync(ServerPlayer player) {
        PlayerEntry entry = getOrCreate(player);
        ModNetwork.sendPowerUpSync(
                player,
                entry.powerUpId,
                entry.cooldownTicks,
                getMaxCooldownTicks(player),
                entry.heldCrystalId != -1,
                entry.invisTicks
        );
    }

    public static void broadcastPublicState(ServerPlayer player) {
        PlayerEntry entry = getOrCreate(player);
        boolean invis = entry.invisTicks > 0;
        for (ServerPlayer other : player.server.getPlayerList().getPlayers()) {
            ModNetwork.sendPlayerStateSync(other, player.getUUID(), entry.powerUpId, invis);
        }
    }

    public static void sendAllPublicStatesTo(ServerPlayer viewer) {
        for (ServerPlayer other : viewer.server.getPlayerList().getPlayers()) {
            PlayerEntry entry = getOrCreate(other);
            ModNetwork.sendPlayerStateSync(viewer, other.getUUID(), entry.powerUpId, entry.invisTicks > 0);
        }
    }

    // ---- Client-side cache ----
    public static void applyClientSync(String powerUpId, int cooldownTicks, int maxCooldownTicks, boolean holdingCrystal, int invisTicks) {
        clientPowerUp = PowerUp.byId(powerUpId);
        clientCooldownTicks = Math.max(0, cooldownTicks);
        clientMaxCooldownTicks = Math.max(0, maxCooldownTicks);
        clientHoldingCrystal = holdingCrystal;
        clientInvisTicks = Math.max(0, invisTicks);
    }

    public static void tickClientTimers() {
        if (clientCooldownTicks > 0) clientCooldownTicks--;
        if (clientInvisTicks > 0) clientInvisTicks--;
    }

    public static void clearClientState() {
        clientPowerUp = null;
        clientCooldownTicks = 0;
        clientMaxCooldownTicks = 0;
        clientHoldingCrystal = false;
        clientInvisTicks = 0;
    }

    @Nullable
    public static PowerUp getClientPowerUp() { return clientPowerUp; }
    public static int getClientCooldownTicks() { return clientCooldownTicks; }
    public static int getClientMaxCooldownTicks() { return clientMaxCooldownTicks; }
    public static boolean isClientHoldingCrystal() { return clientHoldingCrystal; }
    public static int getClientInvisTicks() { return clientInvisTicks; }

    private static class PlayerEntry {
        String powerUpId = "";
        int cooldownTicks = 0;
        int maxCooldownTicks = 0;
        int heldCrystalId = -1;
        int invisTicks = 0;
    }

    private static class PowerUpSavedData extends SavedData {
        final Map<UUID, PlayerEntry> entries = new HashMap<>();

        static PowerUpSavedData load(CompoundTag root) {
            PowerUpSavedData data = new PowerUpSavedData();
            CompoundTag playersTag = root.getCompound("players");
            for (String key : playersTag.getAllKeys()) {
                try {
                    UUID uuid = UUID.fromString(key);
                    CompoundTag p = playersTag.getCompound(key);
                    PlayerEntry entry = new PlayerEntry();
                    entry.powerUpId = p.getString("powerup");
                    entry.cooldownTicks = p.getInt("cooldown");
                    entry.maxCooldownTicks = p.getInt("max_cooldown");
                    data.entries.put(uuid, entry);
                } catch (IllegalArgumentException ignored) {
                }
            }
            return data;
        }

        @Override
        public CompoundTag save(CompoundTag root) {
            CompoundTag playersTag = new CompoundTag();
            for (Map.Entry<UUID, PlayerEntry> e : entries.entrySet()) {
                CompoundTag p = new CompoundTag();
                p.putString("powerup", e.getValue().powerUpId);
                p.putInt("cooldown", e.getValue().cooldownTicks);
                p.putInt("max_cooldown", e.getValue().maxCooldownTicks);
                playersTag.put(e.getKey().toString(), p);
            }
            root.put("players", playersTag);
            return root;
        }
    }
}
