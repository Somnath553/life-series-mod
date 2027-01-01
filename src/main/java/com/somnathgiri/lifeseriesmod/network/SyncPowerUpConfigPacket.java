package com.somnathgiri.lifeseriesmod.network;

import com.somnathgiri.lifeseriesmod.powerup.PowerUpConfig;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncPowerUpConfigPacket {
    private final float crystalMaxDamageHearts;
    private final boolean crystalTerrainDamage;
    private final int crystalCooldownSeconds;

    public SyncPowerUpConfigPacket(float crystalMaxDamageHearts, boolean crystalTerrainDamage, int crystalCooldownSeconds) {
        this.crystalMaxDamageHearts = crystalMaxDamageHearts;
        this.crystalTerrainDamage = crystalTerrainDamage;
        this.crystalCooldownSeconds = crystalCooldownSeconds;
    }

    public static void encode(SyncPowerUpConfigPacket msg, FriendlyByteBuf buf) {
        buf.writeFloat(msg.crystalMaxDamageHearts);
        buf.writeBoolean(msg.crystalTerrainDamage);
        buf.writeInt(msg.crystalCooldownSeconds);
    }

    public static SyncPowerUpConfigPacket decode(FriendlyByteBuf buf) {
        return new SyncPowerUpConfigPacket(buf.readFloat(), buf.readBoolean(), buf.readInt());
    }

    public static void handle(SyncPowerUpConfigPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> PowerUpConfig.applyClientSync(
                msg.crystalMaxDamageHearts,
                msg.crystalTerrainDamage,
                msg.crystalCooldownSeconds
        ));
        ctx.setPacketHandled(true);
    }
}
