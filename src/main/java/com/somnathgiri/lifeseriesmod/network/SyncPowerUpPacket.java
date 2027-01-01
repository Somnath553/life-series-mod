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

    public SyncPowerUpPacket(String powerUpId, int cooldownTicks, int maxCooldownTicks, boolean holdingCrystal) {
        this.powerUpId = powerUpId != null ? powerUpId : "";
        this.cooldownTicks = cooldownTicks;
        this.maxCooldownTicks = maxCooldownTicks;
        this.holdingCrystal = holdingCrystal;
    }

    public static void encode(SyncPowerUpPacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.powerUpId);
        buf.writeInt(msg.cooldownTicks);
        buf.writeInt(msg.maxCooldownTicks);
        buf.writeBoolean(msg.holdingCrystal);
    }

    public static SyncPowerUpPacket decode(FriendlyByteBuf buf) {
        String id = buf.readUtf();
        int cooldown = buf.readInt();
        int maxCooldown = buf.readInt();
        boolean holding = buf.readBoolean();
        return new SyncPowerUpPacket(id, cooldown, maxCooldown, holding);
    }

    public static void handle(SyncPowerUpPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> PlayerPowerUpData.applyClientSync(
                msg.powerUpId,
                msg.cooldownTicks,
                msg.maxCooldownTicks,
                msg.holdingCrystal
        ));
        ctx.setPacketHandled(true);
    }
}
