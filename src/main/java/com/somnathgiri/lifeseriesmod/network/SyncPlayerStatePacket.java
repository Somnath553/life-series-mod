package com.somnathgiri.lifeseriesmod.network;

import com.somnathgiri.lifeseriesmod.powerup.PlayerPublicStateTracker;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class SyncPlayerStatePacket {
    private final UUID playerUuid;
    private final String powerUpId;
    private final boolean fullyInvisible;

    public SyncPlayerStatePacket(UUID playerUuid, String powerUpId, boolean fullyInvisible) {
        this.playerUuid = playerUuid;
        this.powerUpId = powerUpId != null ? powerUpId : "";
        this.fullyInvisible = fullyInvisible;
    }

    public static void encode(SyncPlayerStatePacket msg, FriendlyByteBuf buf) {
        buf.writeUUID(msg.playerUuid);
        buf.writeUtf(msg.powerUpId);
        buf.writeBoolean(msg.fullyInvisible);
    }

    public static SyncPlayerStatePacket decode(FriendlyByteBuf buf) {
        return new SyncPlayerStatePacket(buf.readUUID(), buf.readUtf(), buf.readBoolean());
    }

    public static void handle(SyncPlayerStatePacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> PlayerPublicStateTracker.update(msg.playerUuid, msg.powerUpId, msg.fullyInvisible));
        ctx.setPacketHandled(true);
    }
}
