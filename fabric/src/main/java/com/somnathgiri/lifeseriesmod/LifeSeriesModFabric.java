package com.somnathgiri.lifeseriesmod;

import com.mojang.logging.LogUtils;
import com.somnathgiri.lifeseriesmod.commands.PowerUpCommands;
import com.somnathgiri.lifeseriesmod.entity.ThrownCrystalEntity;
import com.somnathgiri.lifeseriesmod.network.ModNetwork;
import com.somnathgiri.lifeseriesmod.powerup.CrystalThrowHandler;
import com.somnathgiri.lifeseriesmod.powerup.InvisibilityHandler;
import com.somnathgiri.lifeseriesmod.powerup.PlayerPowerUpData;
import com.somnathgiri.lifeseriesmod.powerup.PowerUp;
import com.somnathgiri.lifeseriesmod.powerup.PowerUpConfig;
import com.somnathgiri.lifeseriesmod.registry.ModEntities;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import org.slf4j.Logger;

public class LifeSeriesModFabric implements ModInitializer {
    public static final String MODID = "life_series_mod";
    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        PowerUpConfig.load();
        ModEntities.register();
        ModNetwork.registerServerReceivers();
        PowerUpCommands.register();
        registerEvents();
        LOGGER.info("Life Series Mod (Fabric) loaded");
    }

    private static void registerEvents() {
        // Player join
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            PowerUpConfig.syncToPlayer(player);
            PowerUp current = PlayerPowerUpData.getPowerUp(player);
            if (current == null) {
                assignRandomPowerUp(player, "You received power-up: ");
            } else {
                PlayerPowerUpData.sync(player);
                PlayerPowerUpData.broadcastPublicState(player);
            }
            PlayerPowerUpData.sendAllPublicStatesTo(player);
        });

        // Player disconnect
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerPlayer player = handler.getPlayer();
            CrystalThrowHandler.discardHeldCrystal(player);
            if (PlayerPowerUpData.getInvisTicks(player) > 0) {
                PlayerPowerUpData.setInvisTicks(player, 0);
            }
        });

        // Respawn (death -> random new power-up)
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            PowerUpConfig.syncToPlayer(newPlayer);
            if (!alive) {
                assignRandomPowerUp(newPlayer, "Respawn power-up: ");
            } else {
                PlayerPowerUpData.sync(newPlayer);
                PlayerPowerUpData.broadcastPublicState(newPlayer);
            }
            PlayerPowerUpData.sendAllPublicStatesTo(newPlayer);
        });

        // Damage cap for crystal blasts + invisibility ambush check
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (source.getDirectEntity() instanceof ThrownCrystalEntity) {
                float maxHpDamage = PowerUpConfig.getCrystalMaxDamageHearts() * 2.0F;
                if (maxHpDamage <= 0.0F) {
                    return false;
                }
                if (amount > maxHpDamage) {
                    // Re-apply capped damage safely? For Fabric ALLOW_DAMAGE we let vanilla proceed
                    // and handle capping cleanly in Player/Entity hurt or note limit.
                    entity.setHealth(Math.max(0.0F, entity.getHealth() - Math.min(amount, maxHpDamage)));
                    entity.hurtTime = 10;
                    return false;
                }
            }

            if (source.getEntity() instanceof ServerPlayer attacker
                    && PlayerPowerUpData.isFullyInvisible(attacker)
                    && !entity.getUUID().equals(attacker.getUUID())) {
                InvisibilityHandler.applyAmbushEffect(attacker, entity);
            }
            return true;
        });

        // Right-click block/item to throw held crystal
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!world.isClientSide && player instanceof ServerPlayer sp && PlayerPowerUpData.isHoldingCrystal(sp)) {
                CrystalThrowHandler.handleThrow(sp);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (!world.isClientSide && player instanceof ServerPlayer sp && PlayerPowerUpData.isHoldingCrystal(sp)) {
                CrystalThrowHandler.handleThrow(sp);
                return InteractionResultHolder.success(player.getItemInHand(hand));
            }
            return InteractionResultHolder.pass(player.getItemInHand(hand));
        });

        // Per-tick invisibility & cooldown timers
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                int invisTicks = PlayerPowerUpData.getInvisTicks(player);
                if (invisTicks > 0) {
                    int nextInvis = invisTicks - 1;
                    if (nextInvis == 0) {
                        InvisibilityHandler.endInvisibility(player, false);
                    } else {
                        PlayerPowerUpData.setInvisTicks(player, nextInvis);
                        if (nextInvis % 20 == 0) {
                            PlayerPowerUpData.sync(player);
                        }
                    }
                    continue;
                }

                int cooldown = PlayerPowerUpData.getCooldownTicks(player);
                if (cooldown > 0) {
                    int next = cooldown - 1;
                    PlayerPowerUpData.setCooldownTicks(player, next);
                    if (next == 0 || next % 20 == 0) {
                        PlayerPowerUpData.sync(player);
                    }
                }
            }
        });
    }

    public static void assignRandomPowerUp(ServerPlayer player, String prefix) {
        PowerUp chosen = PowerUp.random();
        PlayerPowerUpData.setPowerUp(player, chosen);
        String hint = switch (chosen) {
            case CRYSTAL_THROW -> " (C to summon/toggle, Right-Click to throw)";
            case HEALTH_VISION -> " (Always ON)";
            case SWORD_THROW, AXE_THROW -> " (Press C to throw)";
            case INVISIBILITY -> " (Press C to vanish)";
        };
        player.sendSystemMessage(
                Component.literal(prefix)
                        .withStyle(ChatFormatting.GRAY)
                        .append(Component.literal(chosen.getDisplayName()).withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD))
                        .append(Component.literal(hint).withStyle(ChatFormatting.YELLOW))
        );
    }
}
