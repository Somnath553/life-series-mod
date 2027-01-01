package com.somnathgiri.lifeseriesmod.network;

import com.somnathgiri.lifeseriesmod.powerup.PowerUpConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class UpdatePowerUpConfigPacket {
    private final PowerUpConfig.ConfigData data;

    public UpdatePowerUpConfigPacket(PowerUpConfig.ConfigData data) {
        this.data = data;
    }

    public static void encode(UpdatePowerUpConfigPacket msg, FriendlyByteBuf buf) {
        SyncPowerUpConfigPacket.encodeConfig(msg.data, buf);
    }

    public static UpdatePowerUpConfigPacket decode(FriendlyByteBuf buf) {
        return new UpdatePowerUpConfigPacket(SyncPowerUpConfigPacket.decodeConfig(buf));
    }

    public static void handle(UpdatePowerUpConfigPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) {
                return;
            }
            boolean isSingleplayerHost = player.server.isSingleplayer() && player.server.isSingleplayerOwner(player.getGameProfile());
            if (!isSingleplayerHost && !player.hasPermissions(2)) {
                player.displayClientMessage(
                        Component.literal("You need operator permission to change power-up settings.")
                                .withStyle(ChatFormatting.RED),
                        true
                );
                PowerUpConfig.syncToPlayer(player);
                return;
            }

            PowerUpConfig.updateServer(msg.data);
            player.displayClientMessage(
                    Component.literal("Power-up settings saved!").withStyle(ChatFormatting.GREEN),
                    true
            );
        });
        ctx.setPacketHandled(true);
    }
}
