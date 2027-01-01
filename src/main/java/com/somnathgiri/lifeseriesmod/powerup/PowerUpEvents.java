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
 * Handles power-up assignment on join/respawn, cooldown ticking, damage caps, and cleanup.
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
        }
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
        }
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PowerUpConfig.syncToPlayer(player);
            PlayerPowerUpData.sync(player);
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CrystalThrowHandler.discardHeldCrystal(player);
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CrystalThrowHandler.discardHeldCrystal(player);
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
        player.sendSystemMessage(
                Component.literal(prefix)
                        .withStyle(ChatFormatting.GRAY)
                        .append(Component.literal(chosen.getDisplayName()).withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD))
                        .append(Component.literal(" (C to summon, Right-Click to throw)").withStyle(ChatFormatting.YELLOW))
        );
    }
}
