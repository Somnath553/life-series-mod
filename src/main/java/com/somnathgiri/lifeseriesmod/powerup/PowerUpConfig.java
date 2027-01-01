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
 * Server-authoritative configuration for all power-ups, persisted to
 * config/life-series-mod-powerups.json and synced to connected clients.
 */
public final class PowerUpConfig {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FMLPaths.CONFIGDIR.get().resolve("life-series-mod-powerups.json");

    public static final float MIN_DAMAGE_HEARTS = 0.0F;
    public static final float MAX_CRYSTAL_DAMAGE_HEARTS = 40.0F;
    public static final float MAX_WEAPON_DAMAGE_HEARTS = 20.0F;
    public static final float MAX_INVIS_BONUS_DAMAGE_HEARTS = 10.0F;
    public static final int MIN_COOLDOWN_SECONDS = 1;
    public static final int MAX_COOLDOWN_SECONDS = 60;
    public static final int MIN_DURATION_SECONDS = 1;
    public static final int MAX_INVIS_DURATION_SECONDS = 30;
    public static final int MAX_POISON_DURATION_SECONDS = 15;

    // Server values
    private static ConfigData server = new ConfigData();
    // Client synced copy
    private static ConfigData client = new ConfigData();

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
                sanitize(data);
                server = data;
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to read {}, using defaults", CONFIG_PATH, e);
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(server, writer);
            }
        } catch (IOException e) {
            LOGGER.warn("Failed to save {}", CONFIG_PATH, e);
        }
    }

    public static void updateServer(ConfigData updated) {
        sanitize(updated);
        server = updated;
        save();
        syncToAll();
    }

    public static void syncToPlayer(ServerPlayer player) {
        ModNetwork.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new SyncPowerUpConfigPacket(server.copy())
        );
    }

    public static void syncToAll() {
        ModNetwork.CHANNEL.send(
                PacketDistributor.ALL.noArg(),
                new SyncPowerUpConfigPacket(server.copy())
        );
    }

    public static void applyClientSync(ConfigData data) {
        sanitize(data);
        client = data;
    }

    public static ConfigData getServerSnapshot() {
        return server.copy();
    }

    public static ConfigData getClientSnapshot() {
        return client.copy();
    }

    // ---- Server getters ----
    public static float getCrystalMaxDamageHearts() { return server.crystalMaxDamageHearts; }
    public static boolean isCrystalTerrainDamage() { return server.crystalTerrainDamage; }
    public static int getCrystalCooldownTicks() { return server.crystalCooldownSeconds * 20; }

    public static float getSwordDamageHearts() { return server.swordDamageHearts; }
    public static int getSwordCooldownTicks() { return server.swordCooldownSeconds * 20; }

    public static float getAxeDamageHearts() { return server.axeDamageHearts; }
    public static int getAxeCooldownTicks() { return server.axeCooldownSeconds * 20; }

    public static int getInvisDurationTicks() { return server.invisDurationSeconds * 20; }
    public static int getInvisCooldownTicks() { return server.invisCooldownSeconds * 20; }
    public static float getInvisBonusDamageHearts() { return server.invisBonusDamageHearts; }
    public static int getInvisPoisonDurationTicks() { return server.invisPoisonDurationSeconds * 20; }

    private static void sanitize(ConfigData d) {
        d.crystalMaxDamageHearts = clampHalf(d.crystalMaxDamageHearts, MIN_DAMAGE_HEARTS, MAX_CRYSTAL_DAMAGE_HEARTS);
        d.crystalCooldownSeconds = clampInt(d.crystalCooldownSeconds, MIN_COOLDOWN_SECONDS, MAX_COOLDOWN_SECONDS);

        d.swordDamageHearts = clampHalf(d.swordDamageHearts, MIN_DAMAGE_HEARTS, MAX_WEAPON_DAMAGE_HEARTS);
        d.swordCooldownSeconds = clampInt(d.swordCooldownSeconds, MIN_COOLDOWN_SECONDS, MAX_COOLDOWN_SECONDS);

        d.axeDamageHearts = clampHalf(d.axeDamageHearts, MIN_DAMAGE_HEARTS, MAX_WEAPON_DAMAGE_HEARTS);
        d.axeCooldownSeconds = clampInt(d.axeCooldownSeconds, MIN_COOLDOWN_SECONDS, MAX_COOLDOWN_SECONDS);

        d.invisDurationSeconds = clampInt(d.invisDurationSeconds, MIN_DURATION_SECONDS, MAX_INVIS_DURATION_SECONDS);
        d.invisCooldownSeconds = clampInt(d.invisCooldownSeconds, MIN_COOLDOWN_SECONDS, MAX_COOLDOWN_SECONDS);
        d.invisBonusDamageHearts = clampHalf(d.invisBonusDamageHearts, MIN_DAMAGE_HEARTS, MAX_INVIS_BONUS_DAMAGE_HEARTS);
        d.invisPoisonDurationSeconds = clampInt(d.invisPoisonDurationSeconds, 0, MAX_POISON_DURATION_SECONDS);
    }

    public static float clampHalf(float value, float min, float max) {
        float clamped = Math.max(min, Math.min(max, value));
        return Math.round(clamped * 2.0F) / 2.0F;
    }

    public static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static class ConfigData {
        public float crystalMaxDamageHearts = 6.0F;
        public boolean crystalTerrainDamage = false;
        public int crystalCooldownSeconds = 15;

        public float swordDamageHearts = 4.0F;
        public int swordCooldownSeconds = 10;

        public float axeDamageHearts = 5.0F;
        public int axeCooldownSeconds = 12;

        public int invisDurationSeconds = 5;
        public int invisCooldownSeconds = 15;
        public float invisBonusDamageHearts = 1.0F;
        public int invisPoisonDurationSeconds = 2;

        public ConfigData copy() {
            ConfigData c = new ConfigData();
            c.crystalMaxDamageHearts = this.crystalMaxDamageHearts;
            c.crystalTerrainDamage = this.crystalTerrainDamage;
            c.crystalCooldownSeconds = this.crystalCooldownSeconds;
            c.swordDamageHearts = this.swordDamageHearts;
            c.swordCooldownSeconds = this.swordCooldownSeconds;
            c.axeDamageHearts = this.axeDamageHearts;
            c.axeCooldownSeconds = this.axeCooldownSeconds;
            c.invisDurationSeconds = this.invisDurationSeconds;
            c.invisCooldownSeconds = this.invisCooldownSeconds;
            c.invisBonusDamageHearts = this.invisBonusDamageHearts;
            c.invisPoisonDurationSeconds = this.invisPoisonDurationSeconds;
            return c;
        }
    }
}
