package com.somnathgiri.lifeseriesmod.network;

import com.somnathgiri.lifeseriesmod.powerup.PlayerPowerUpData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncPowerUpPacket {
    private final String powerUpId;
    private final int cooldownTicks;
    private final int maxCooldownTicks;
    private final boolean holdingCrystal;
    private final int invisTicks;

    public SyncPowerUpPacket(String powerUpId, int cooldownTicks, int maxCooldownTicks, boolean holdingCrystal, int invisTicks) {
        this.powerUpId = powerUpId != null ? powerUpId : "";
        this.cooldownTicks = cooldownTicks;
        this.maxCooldownTicks = maxCooldownTicks;
        this.holdingCrystal = holdingCrystal;
        this.invisTicks = invisTicks;
    }

    public static void encode(SyncPowerUpPacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.powerUpId);
        buf.writeInt(msg.cooldownTicks);
        buf.writeInt(msg.maxCooldownTicks);
        buf.writeBoolean(msg.holdingCrystal);
        buf.writeInt(msg.invisTicks);
    }

    public static SyncPowerUpPacket decode(FriendlyByteBuf buf) {
        return new SyncPowerUpPacket(
                buf.readUtf(),
                buf.readInt(),
                buf.readInt(),
                buf.readBoolean(),
                buf.readInt()
        );
    }

    public static void handle(SyncPowerUpPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> PlayerPowerUpData.applyClientSync(
                msg.powerUpId,
                msg.cooldownTicks,
                msg.maxCooldownTicks,
                msg.holdingCrystal,
                msg.invisTicks
        ));
        ctx.setPacketHandled(true);
    }
}
