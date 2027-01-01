package com.somnathgiri.lifeseriesmod.network;

import com.somnathgiri.lifeseriesmod.powerup.CrystalThrowHandler;
import com.somnathgiri.lifeseriesmod.powerup.InvisibilityHandler;
import com.somnathgiri.lifeseriesmod.powerup.PlayerPowerUpData;
import com.somnathgiri.lifeseriesmod.powerup.PowerUp;
import com.somnathgiri.lifeseriesmod.powerup.WeaponThrowHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class UsePowerUpPacket {
    public enum Action {
        SUMMON,
        THROW
    }

    private final Action action;

    public UsePowerUpPacket(Action action) {
        this.action = action;
    }

    public static void encode(UsePowerUpPacket msg, FriendlyByteBuf buf) {
        buf.writeEnum(msg.action);
    }

    public static UsePowerUpPacket decode(FriendlyByteBuf buf) {
        return new UsePowerUpPacket(buf.readEnum(Action.class));
    }

    public static void handle(UsePowerUpPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null || !player.isAlive()) {
                return;
            }
            PowerUp powerUp = PlayerPowerUpData.getPowerUp(player);
            if (powerUp == null) {
                return;
            }
            switch (powerUp) {
                case CRYSTAL_THROW -> {
                    if (msg.action == Action.THROW) {
                        CrystalThrowHandler.handleThrow(player);
                    } else {
                        CrystalThrowHandler.handleSummon(player);
                    }
                }
                case SWORD_THROW -> {
                    if (msg.action == Action.SUMMON) {
                        WeaponThrowHandler.handleThrow(player, false);
                    }
                }
                case AXE_THROW -> {
                    if (msg.action == Action.SUMMON) {
                        WeaponThrowHandler.handleThrow(player, true);
                    }
                }
                case INVISIBILITY -> {
                    if (msg.action == Action.SUMMON) {
                        InvisibilityHandler.handleActivate(player);
                    }
                }
                case HEALTH_VISION -> {
                    // Always-on passive power-up
                }
            }
        });
        ctx.setPacketHandled(true);
    }
}
