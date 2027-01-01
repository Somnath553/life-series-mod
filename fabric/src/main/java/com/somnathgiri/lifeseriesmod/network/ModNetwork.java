package com.somnathgiri.lifeseriesmod.network;

import com.somnathgiri.lifeseriesmod.LifeSeriesModFabric;
import com.somnathgiri.lifeseriesmod.powerup.CrystalThrowHandler;
import com.somnathgiri.lifeseriesmod.powerup.InvisibilityHandler;
import com.somnathgiri.lifeseriesmod.powerup.PlayerPowerUpData;
import com.somnathgiri.lifeseriesmod.powerup.PlayerPublicStateTracker;
import com.somnathgiri.lifeseriesmod.powerup.PowerUp;
import com.somnathgiri.lifeseriesmod.powerup.PowerUpConfig;
import com.somnathgiri.lifeseriesmod.powerup.WeaponThrowHandler;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public final class ModNetwork {
    public static final ResourceLocation SYNC_POWERUP = new ResourceLocation(LifeSeriesModFabric.MODID, "sync_powerup");
    public static final ResourceLocation SYNC_CONFIG = new ResourceLocation(LifeSeriesModFabric.MODID, "sync_config");
    public static final ResourceLocation SYNC_PLAYER_STATE = new ResourceLocation(LifeSeriesModFabric.MODID, "sync_player_state");
    public static final ResourceLocation USE_POWERUP = new ResourceLocation(LifeSeriesModFabric.MODID, "use_powerup");
    public static final ResourceLocation UPDATE_CONFIG = new ResourceLocation(LifeSeriesModFabric.MODID, "update_config");

    public enum Action {
        SUMMON,
        THROW
    }

    private ModNetwork() {
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(USE_POWERUP, (server, player, handler, buf, responseSender) -> {
            Action action = buf.readEnum(Action.class);
            server.execute(() -> {
                if (!player.isAlive()) return;
                PowerUp powerUp = PlayerPowerUpData.getPowerUp(player);
                if (powerUp == null) return;
                switch (powerUp) {
                    case CRYSTAL_THROW -> {
                        if (action == Action.THROW) CrystalThrowHandler.handleThrow(player);
                        else CrystalThrowHandler.handleSummon(player);
                    }
                    case SWORD_THROW -> {
                        if (action == Action.SUMMON) WeaponThrowHandler.handleThrow(player, false);
                    }
                    case AXE_THROW -> {
                        if (action == Action.SUMMON) WeaponThrowHandler.handleThrow(player, true);
                    }
                    case INVISIBILITY -> {
                        if (action == Action.SUMMON) InvisibilityHandler.handleActivate(player);
                    }
                    case HEALTH_VISION -> {}
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(UPDATE_CONFIG, (server, player, handler, buf, responseSender) -> {
            PowerUpConfig.ConfigData data = readConfig(buf);
            server.execute(() -> {
                boolean isSingleplayerHost = server.isSingleplayer() && server.isSingleplayerOwner(player.getGameProfile());
                if (!isSingleplayerHost && !player.hasPermissions(2)) {
                    player.displayClientMessage(
                            Component.literal("You need operator permission to change power-up settings.")
                                    .withStyle(ChatFormatting.RED),
                            true
                    );
                    PowerUpConfig.syncToPlayer(player);
                    return;
                }
                PowerUpConfig.updateServer(server, data);
                player.displayClientMessage(
                        Component.literal("Power-up settings saved!").withStyle(ChatFormatting.GREEN),
                        true
                );
            });
        });
    }

    public static void registerClientReceivers() {
        ClientPlayNetworking.registerGlobalReceiver(SYNC_POWERUP, (client, handler, buf, responseSender) -> {
            String id = buf.readUtf();
            int cooldown = buf.readInt();
            int maxCooldown = buf.readInt();
            boolean holding = buf.readBoolean();
            int invisTicks = buf.readInt();
            client.execute(() -> PlayerPowerUpData.applyClientSync(id, cooldown, maxCooldown, holding, invisTicks));
        });

        ClientPlayNetworking.registerGlobalReceiver(SYNC_CONFIG, (client, handler, buf, responseSender) -> {
            PowerUpConfig.ConfigData data = readConfig(buf);
            client.execute(() -> PowerUpConfig.applyClientSync(data));
        });

        ClientPlayNetworking.registerGlobalReceiver(SYNC_PLAYER_STATE, (client, handler, buf, responseSender) -> {
            UUID uuid = buf.readUUID();
            String id = buf.readUtf();
            boolean invis = buf.readBoolean();
            client.execute(() -> PlayerPublicStateTracker.update(uuid, id, invis));
        });
    }

    public static void sendPowerUpSync(ServerPlayer player, String powerUpId, int cooldown, int maxCooldown, boolean holding, int invisTicks) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeUtf(powerUpId != null ? powerUpId : "");
        buf.writeInt(cooldown);
        buf.writeInt(maxCooldown);
        buf.writeBoolean(holding);
        buf.writeInt(invisTicks);
        ServerPlayNetworking.send(player, SYNC_POWERUP, buf);
    }

    public static void sendConfigSync(ServerPlayer player, PowerUpConfig.ConfigData data) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        writeConfig(data, buf);
        ServerPlayNetworking.send(player, SYNC_CONFIG, buf);
    }

    public static void sendPlayerStateSync(ServerPlayer player, UUID targetUuid, String powerUpId, boolean invis) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeUUID(targetUuid);
        buf.writeUtf(powerUpId != null ? powerUpId : "");
        buf.writeBoolean(invis);
        ServerPlayNetworking.send(player, SYNC_PLAYER_STATE, buf);
    }

    public static void sendUsePowerUp(Action action) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeEnum(action);
        ClientPlayNetworking.send(USE_POWERUP, buf);
    }

    public static void sendUpdateConfig(PowerUpConfig.ConfigData data) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        writeConfig(data, buf);
        ClientPlayNetworking.send(UPDATE_CONFIG, buf);
    }

    private static void writeConfig(PowerUpConfig.ConfigData d, FriendlyByteBuf buf) {
        buf.writeFloat(d.crystalMaxDamageHearts);
        buf.writeBoolean(d.crystalTerrainDamage);
        buf.writeInt(d.crystalCooldownSeconds);
        buf.writeFloat(d.swordDamageHearts);
        buf.writeInt(d.swordCooldownSeconds);
        buf.writeFloat(d.axeDamageHearts);
        buf.writeInt(d.axeCooldownSeconds);
        buf.writeInt(d.invisDurationSeconds);
        buf.writeInt(d.invisCooldownSeconds);
        buf.writeFloat(d.invisBonusDamageHearts);
        buf.writeInt(d.invisPoisonDurationSeconds);
    }

    private static PowerUpConfig.ConfigData readConfig(FriendlyByteBuf buf) {
        PowerUpConfig.ConfigData d = new PowerUpConfig.ConfigData();
        d.crystalMaxDamageHearts = buf.readFloat();
        d.crystalTerrainDamage = buf.readBoolean();
        d.crystalCooldownSeconds = buf.readInt();
        d.swordDamageHearts = buf.readFloat();
        d.swordCooldownSeconds = buf.readInt();
        d.axeDamageHearts = buf.readFloat();
        d.axeCooldownSeconds = buf.readInt();
        d.invisDurationSeconds = buf.readInt();
        d.invisCooldownSeconds = buf.readInt();
        d.invisBonusDamageHearts = buf.readFloat();
        d.invisPoisonDurationSeconds = buf.readInt();
        return d;
    }
}
