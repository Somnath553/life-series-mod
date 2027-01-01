package com.somnathgiri.lifeseriesmod.powerup;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.logging.LogUtils;
import com.somnathgiri.lifeseriesmod.network.ModNetwork;
import com.somnathgiri.lifeseriesmod.network.SyncPowerUpConfigPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.PacketDistributor;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Server-authoritative configuration for all power-ups, persisted to config/life-series-mod-powerups.json
 * and synced to connected clients so the H config GUI stays up to date.
 */
public final class PowerUpConfig {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FMLPaths.CONFIGDIR.get().resolve("life-series-mod-powerups.json");

    public static final float MIN_DAMAGE_HEARTS = 0.0F;
    public static final float MAX_DAMAGE_HEARTS = 40.0F;
    public static final int MIN_COOLDOWN_SECONDS = 1;
    public static final int MAX_COOLDOWN_SECONDS = 60;

    // Server values
    private static float crystalMaxDamageHearts = 6.0F;
    private static boolean crystalTerrainDamage = false;
    private static int crystalCooldownSeconds = 15;

    // Client-side synced copy
    private static float clientCrystalMaxDamageHearts = 6.0F;
    private static boolean clientCrystalTerrainDamage = false;
    private static int clientCrystalCooldownSeconds = 15;

    private PowerUpConfig() {
    }

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }
        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            ConfigData data = GSON.fromJson(reader, ConfigData.class);
            if (data != null) {
                crystalMaxDamageHearts = clampDamage(data.crystalMaxDamageHearts);
                crystalTerrainDamage = data.crystalTerrainDamage;
                crystalCooldownSeconds = clampCooldown(data.crystalCooldownSeconds);
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to read {}, using defaults", CONFIG_PATH, e);
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            ConfigData data = new ConfigData();
            data.crystalMaxDamageHearts = crystalMaxDamageHearts;
            data.crystalTerrainDamage = crystalTerrainDamage;
            data.crystalCooldownSeconds = crystalCooldownSeconds;
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(data, writer);
            }
        } catch (IOException e) {
            LOGGER.warn("Failed to save {}", CONFIG_PATH, e);
        }
    }

    public static void updateServer(float maxDamageHearts, boolean terrainDamage, int cooldownSeconds) {
        crystalMaxDamageHearts = clampDamage(maxDamageHearts);
        crystalTerrainDamage = terrainDamage;
        crystalCooldownSeconds = clampCooldown(cooldownSeconds);
        save();
        syncToAll();
    }

    public static void syncToPlayer(ServerPlayer player) {
        ModNetwork.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new SyncPowerUpConfigPacket(crystalMaxDamageHearts, crystalTerrainDamage, crystalCooldownSeconds)
        );
    }

    public static void syncToAll() {
        ModNetwork.CHANNEL.send(
                PacketDistributor.ALL.noArg(),
                new SyncPowerUpConfigPacket(crystalMaxDamageHearts, crystalTerrainDamage, crystalCooldownSeconds)
        );
    }

    public static void applyClientSync(float maxDamageHearts, boolean terrainDamage, int cooldownSeconds) {
        clientCrystalMaxDamageHearts = clampDamage(maxDamageHearts);
        clientCrystalTerrainDamage = terrainDamage;
        clientCrystalCooldownSeconds = clampCooldown(cooldownSeconds);
    }

    // Server getters
    public static float getCrystalMaxDamageHearts() {
        return crystalMaxDamageHearts;
    }

    public static boolean isCrystalTerrainDamage() {
        return crystalTerrainDamage;
    }

    public static int getCrystalCooldownSeconds() {
        return crystalCooldownSeconds;
    }

    public static int getCrystalCooldownTicks() {
        return crystalCooldownSeconds * 20;
    }

    // Client getters (used by PowerUpConfigScreen)
    public static float getClientCrystalMaxDamageHearts() {
        return clientCrystalMaxDamageHearts;
    }

    public static boolean isClientCrystalTerrainDamage() {
        return clientCrystalTerrainDamage;
    }

    public static int getClientCrystalCooldownSeconds() {
        return clientCrystalCooldownSeconds;
    }

    public static float clampDamage(float hearts) {
        float clamped = Math.max(MIN_DAMAGE_HEARTS, Math.min(MAX_DAMAGE_HEARTS, hearts));
        // Round to nearest 0.5 heart for clean numbers
        return Math.round(clamped * 2.0F) / 2.0F;
    }

    public static int clampCooldown(int seconds) {
        return Math.max(MIN_COOLDOWN_SECONDS, Math.min(MAX_COOLDOWN_SECONDS, seconds));
    }

    private static class ConfigData {
        float crystalMaxDamageHearts = 6.0F;
        boolean crystalTerrainDamage = false;
        int crystalCooldownSeconds = 15;
    }
}
