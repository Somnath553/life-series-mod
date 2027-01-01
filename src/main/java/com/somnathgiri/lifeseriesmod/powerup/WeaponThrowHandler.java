package com.somnathgiri.lifeseriesmod.powerup;

import com.somnathgiri.lifeseriesmod.entity.ThrownWeaponEntity;
import com.somnathgiri.lifeseriesmod.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;

/**
 * Handles throwing spinning boomerang swords and axes when pressing C.
 */
public final class WeaponThrowHandler {
    private static final double SWORD_KNOCKBACK = 0.65;
    private static final double AXE_KNOCKBACK = 0.90;

    private WeaponThrowHandler() {
    }

    public static void handleThrow(ServerPlayer player, boolean isAxe) {
        int cooldown = PlayerPowerUpData.getCooldownTicks(player);
        if (cooldown > 0) {
            int seconds = (int) Math.ceil(cooldown / 20.0);
            String name = isAxe ? "Axe Throw" : "Sword Throw";
            player.displayClientMessage(
                    Component.literal(name + " on cooldown (" + seconds + "s)").withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        ServerLevel level = player.serverLevel();
        ThrownWeaponEntity weapon = ModEntities.THROWN_WEAPON.get().create(level);
        if (weapon == null) {
            return;
        }

        ItemStack held = player.getMainHandItem();
        ItemStack displayStack;
        if (isAxe) {
            displayStack = held.getItem() instanceof AxeItem ? held.copy() : new ItemStack(Items.DIAMOND_AXE);
        } else {
            displayStack = held.getItem() instanceof SwordItem ? held.copy() : new ItemStack(Items.DIAMOND_SWORD);
        }

        float damageHp = (isAxe ? PowerUpConfig.getAxeDamageHearts() : PowerUpConfig.getSwordDamageHearts()) * 2.0F;
        double knockback = isAxe ? AXE_KNOCKBACK : SWORD_KNOCKBACK;

        weapon.configure(player, displayStack, player.getLookAngle(), damageHp, knockback);
        level.addFreshEntity(weapon);

        int cooldownTicks = isAxe ? PowerUpConfig.getAxeCooldownTicks() : PowerUpConfig.getSwordCooldownTicks();
        PlayerPowerUpData.startCooldown(player, cooldownTicks);

        level.playSound(
                null,
                player.getX(), player.getY(), player.getZ(),
                SoundEvents.TRIDENT_THROW,
                SoundSource.PLAYERS,
                0.9F,
                isAxe ? 0.8F : 1.2F
        );
    }
}
