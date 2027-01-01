package com.somnathgiri.lifeseriesmod.network;

import com.somnathgiri.lifeseriesmod.powerup.PowerUpConfig;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncPowerUpConfigPacket {
    private final PowerUpConfig.ConfigData data;

    public SyncPowerUpConfigPacket(PowerUpConfig.ConfigData data) {
        this.data = data;
    }

    public static void encode(SyncPowerUpConfigPacket msg, FriendlyByteBuf buf) {
        encodeConfig(msg.data, buf);
    }

    public static SyncPowerUpConfigPacket decode(FriendlyByteBuf buf) {
        return new SyncPowerUpConfigPacket(decodeConfig(buf));
    }

    public static void handle(SyncPowerUpConfigPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> PowerUpConfig.applyClientSync(msg.data));
        ctx.setPacketHandled(true);
    }

    static void encodeConfig(PowerUpConfig.ConfigData d, FriendlyByteBuf buf) {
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

    static PowerUpConfig.ConfigData decodeConfig(FriendlyByteBuf buf) {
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
