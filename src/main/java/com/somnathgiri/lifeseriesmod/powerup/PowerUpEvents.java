package com.somnathgiri.lifeseriesmod.powerup;

import com.somnathgiri.lifeseriesmod.entity.ThrownCrystalEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Handles power-up assignment on join/respawn, cooldown & invisibility ticking,
 * crystal damage capping, invisibility ambush hits, and cleanup.
 */
public class PowerUpEvents {

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        PowerUpConfig.syncToPlayer(player);

        PowerUp current = PlayerPowerUpData.getPowerUp(player);
        if (current == null) {
            assignRandomPowerUp(player, "You received power-up: ");
        } else {
            PlayerPowerUpData.sync(player);
            PlayerPowerUpData.broadcastPublicState(player);
        }
        PlayerPowerUpData.sendAllPublicStatesTo(player);
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        PlayerPowerUpData.copyFrom(event.getOriginal(), event.getEntity());
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        PowerUpConfig.syncToPlayer(player);
        if (!event.isEndConquered()) {
            assignRandomPowerUp(player, "Respawn power-up: ");
        } else {
            PlayerPowerUpData.sync(player);
            PlayerPowerUpData.broadcastPublicState(player);
        }
        PlayerPowerUpData.sendAllPublicStatesTo(player);
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PowerUpConfig.syncToPlayer(player);
            PlayerPowerUpData.sync(player);
            PlayerPowerUpData.broadcastPublicState(player);
            PlayerPowerUpData.sendAllPublicStatesTo(player);
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CrystalThrowHandler.discardHeldCrystal(player);
            if (PlayerPowerUpData.getInvisTicks(player) > 0) {
                PlayerPowerUpData.setInvisTicks(player, 0);
            }
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CrystalThrowHandler.discardHeldCrystal(player);
            if (PlayerPowerUpData.getInvisTicks(player) > 0) {
                PlayerPowerUpData.setInvisTicks(player, 0);
            }
        }
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        // Hard-cap entity damage from thrown crystal blasts based on configured max hearts
        if (event.getSource().getDirectEntity() instanceof ThrownCrystalEntity) {
            float maxHpDamage = PowerUpConfig.getCrystalMaxDamageHearts() * 2.0F;
            if (maxHpDamage <= 0.0F) {
                event.setCanceled(true);
            } else if (event.getAmount() > maxHpDamage) {
                event.setAmount(maxHpDamage);
            }
        }

        // Invisibility ambush: hitting any entity ends invisibility, applies poison, and deals bonus damage
        if (event.getSource().getEntity() instanceof ServerPlayer attacker
                && PlayerPowerUpData.isFullyInvisible(attacker)
                && !event.getEntity().getUUID().equals(attacker.getUUID())) {
            InvisibilityHandler.applyAmbushEffect(attacker, event.getEntity());
        }
    }

    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (PlayerPowerUpData.isHoldingCrystal(player)) {
            event.setCanceled(true);
            CrystalThrowHandler.handleThrow(player);
        }
    }

    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (PlayerPowerUpData.isHoldingCrystal(player)) {
            event.setCanceled(true);
            CrystalThrowHandler.handleThrow(player);
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.player instanceof ServerPlayer player)) {
            return;
        }

        // Active invisibility timer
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
            return;
        }

        // Cooldown timer
        int cooldown = PlayerPowerUpData.getCooldownTicks(player);
        if (cooldown > 0) {
            int next = cooldown - 1;
            PlayerPowerUpData.setCooldownTicks(player, next);
            if (next == 0 || next % 20 == 0) {
                PlayerPowerUpData.sync(player);
            }
        }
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
