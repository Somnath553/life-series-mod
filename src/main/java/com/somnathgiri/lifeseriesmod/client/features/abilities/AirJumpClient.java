package com.somnathgiri.lifeseriesmod.client.features.abilities;

import com.somnathgiri.lifeseriesmod.network.packets.simple.SimplePackets;
import com.somnathgiri.lifeseriesmod.registries.EffectRegistry;
import com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.Abilities;
import net.minecraft.client.player.LocalPlayer;

public class AirJumpClient {
	private static boolean wasJumping = true;
	private static boolean wasOnGround = true;
	private static boolean airJumped = false;

	public static void tick(LocalPlayer player) {
		//? if <= 1.21 {
		/*boolean jumping = player.input.jumping;
		*///?} else {
		boolean jumping = player.input.keyPresses.jump();
		//?}
		boolean pressed = jumping && !wasJumping;
		wasJumping = jumping;
		boolean leftGround = wasOnGround;
		wasOnGround = player.onGround();
		if (player.onGround() || player.isInWater() || player.isInLava() || player.onClimbable()) airJumped = false;
		if (!pressed || leftGround || airJumped || !canAirJump(player) || !AbilityChargesClient.hasCharge(Abilities.AIR_JUMP)) return;
		SimplePackets.AIR_JUMP.sendToServer();
		if (!AbilityChargesClient.tryUse(Abilities.AIR_JUMP, player)) return;
		player.jumpFromGround();
		airJumped = true;
	}

	private static boolean canAirJump(LocalPlayer player) {
		if (player.onGround() || player.isInWater() || player.isInLava() || player.onClimbable()) return false;
		if (player.isPassenger() || player.isFallFlying() || player.isSpectator() || player.getAbilities().mayfly) return false;
		if (EffectRegistry.hasStickyFeet(player)) return false;
		return true;
	}

	public static void reset() {
		wasJumping = true;
		wasOnGround = true;
		airJumped = false;
	}
}
