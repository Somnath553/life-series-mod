package com.somnathgiri.lifeseriesmod.powerup;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/**
 * Handles the Invisibility power-up:
 * - Full invisibility (hiding model, armor, held items, and nametag) for configurable duration (default 5s).
 * - Ends immediately if the player hits any entity or mob.
 * - Ambush hit applies Poison (default 2s) and bonus damage (default 1 heart).
 */
public final class InvisibilityHandler {
    private InvisibilityHandler() {
    }

    public static void handleActivate(ServerPlayer player) {
        if (PlayerPowerUpData.getPowerUp(player) != PowerUp.INVISIBILITY) {
            return;
        }

        // Ignore if already invisible
        if (PlayerPowerUpData.getInvisTicks(player) > 0) {
            return;
        }

        int cooldown = PlayerPowerUpData.getCooldownTicks(player);
        if (cooldown > 0) {
            int seconds = (int) Math.ceil(cooldown / 20.0);
            player.displayClientMessage(
                    Component.literal("Invisibility on cooldown (" + seconds + "s)").withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        int durationTicks = PowerUpConfig.getInvisDurationTicks();
        PlayerPowerUpData.setInvisTicks(player, durationTicks);
        PlayerPowerUpData.sync(player);

        player.level().playSound(
                null,
                player.getX(), player.getY(), player.getZ(),
                SoundEvents.ILLUSIONER_MIRROR_MOVE,
                SoundSource.PLAYERS,
                0.85F,
                1.2F
        );
        player.displayClientMessage(
                Component.literal("You vanished for " + (durationTicks / 20) + "s!").withStyle(ChatFormatting.AQUA),
                true
        );
    }

    public static void endInvisibility(ServerPlayer player, boolean fromAmbush) {
        if (PlayerPowerUpData.getInvisTicks(player) <= 0) {
            return;
        }
        PlayerPowerUpData.setInvisTicks(player, 0);
        PlayerPowerUpData.startCooldown(player, PowerUpConfig.getInvisCooldownTicks());

        player.level().playSound(
                null,
                player.getX(), player.getY(), player.getZ(),
                fromAmbush ? SoundEvents.EVOKER_CAST_SPELL : SoundEvents.ILLUSIONER_MIRROR_MOVE,
                SoundSource.PLAYERS,
                0.85F,
                fromAmbush ? 1.35F : 0.85F
        );
    }

    public static void applyAmbushEffect(ServerPlayer attacker, LivingEntity target) {
        // End invisibility first to prevent recursive LivingHurtEvent calls
        endInvisibility(attacker, true);

        int poisonTicks = PowerUpConfig.getInvisPoisonDurationTicks();
        if (poisonTicks > 0) {
            target.addEffect(new MobEffectInstance(MobEffects.POISON, poisonTicks, 0));
        }

        float bonusHp = PowerUpConfig.getInvisBonusDamageHearts() * 2.0F;
        if (bonusHp > 0.0F) {
            target.hurt(attacker.damageSources().magic(), bonusHp);
        }

        attacker.displayClientMessage(
                Component.literal("Ambush! Invisibility ended.").withStyle(ChatFormatting.GREEN),
                true
        );
    }
}
