package com.somnathgiri.lifeseriesmod.network;

import com.somnathgiri.lifeseriesmod.LifeSeriesMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class ModNetwork {
    private static final String PROTOCOL_VERSION = "3";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(LifeSeriesMod.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int nextId = 0;

    private ModNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(
                nextId++,
                SyncPowerUpPacket.class,
                SyncPowerUpPacket::encode,
                SyncPowerUpPacket::decode,
                SyncPowerUpPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );

        CHANNEL.registerMessage(
                nextId++,
                UsePowerUpPacket.class,
                UsePowerUpPacket::encode,
                UsePowerUpPacket::decode,
                UsePowerUpPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );

        CHANNEL.registerMessage(
                nextId++,
                SyncPowerUpConfigPacket.class,
                SyncPowerUpConfigPacket::encode,
                SyncPowerUpConfigPacket::decode,
                SyncPowerUpConfigPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );

        CHANNEL.registerMessage(
                nextId++,
                UpdatePowerUpConfigPacket.class,
                UpdatePowerUpConfigPacket::encode,
                UpdatePowerUpConfigPacket::decode,
                UpdatePowerUpConfigPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );

        CHANNEL.registerMessage(
                nextId++,
                SyncPlayerStatePacket.class,
                SyncPlayerStatePacket::encode,
                SyncPlayerStatePacket::decode,
                SyncPlayerStatePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );
    }
}
