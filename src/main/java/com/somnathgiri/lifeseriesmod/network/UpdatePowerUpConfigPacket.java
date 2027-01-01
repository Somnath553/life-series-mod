package com.somnathgiri.lifeseriesmod.network;

import com.somnathgiri.lifeseriesmod.powerup.PowerUpConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class UpdatePowerUpConfigPacket {
    private final float crystalMaxDamageHearts;
    private final boolean crystalTerrainDamage;
    private final int crystalCooldownSeconds;

    public UpdatePowerUpConfigPacket(float crystalMaxDamageHearts, boolean crystalTerrainDamage, int crystalCooldownSeconds) {
        this.crystalMaxDamageHearts = crystalMaxDamageHearts;
        this.crystalTerrainDamage = crystalTerrainDamage;
        this.crystalCooldownSeconds = crystalCooldownSeconds;
    }

    public static void encode(UpdatePowerUpConfigPacket msg, FriendlyByteBuf buf) {
        buf.writeFloat(msg.crystalMaxDamageHearts);
        buf.writeBoolean(msg.crystalTerrainDamage);
        buf.writeInt(msg.crystalCooldownSeconds);
    }

    public static UpdatePowerUpConfigPacket decode(FriendlyByteBuf buf) {
        return new UpdatePowerUpConfigPacket(buf.readFloat(), buf.readBoolean(), buf.readInt());
    }

    public static void handle(UpdatePowerUpConfigPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) {
                return;
            }
            // Require OP on multiplayer dedicated servers; always allow singleplayer host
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

            PowerUpConfig.updateServer(msg.crystalMaxDamageHearts, msg.crystalTerrainDamage, msg.crystalCooldownSeconds);
            player.displayClientMessage(
                    Component.literal("Power-up settings saved!").withStyle(ChatFormatting.GREEN),
                    true
            );
        });
        ctx.setPacketHandled(true);
    }
}
