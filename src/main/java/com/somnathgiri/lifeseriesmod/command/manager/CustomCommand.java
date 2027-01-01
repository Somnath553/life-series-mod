package com.somnathgiri.lifeseriesmod.command.manager;

import com.somnathgiri.lifeseriesmod.LifeSeries;
import com.somnathgiri.lifeseriesmod.command.*;
import com.somnathgiri.lifeseriesmod.config.modifiable.ModifiableText;
import com.somnathgiri.lifeseriesmod.seasons.boogeyman.BoogeymanCommand;
import com.somnathgiri.lifeseriesmod.seasons.season.doublelife.DoubleLifeCommands;
import com.somnathgiri.lifeseriesmod.seasons.season.finallife.FinalLifeCommands;
import com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.trivia.InBetweenTriviaCommand;
import com.somnathgiri.lifeseriesmod.seasons.season.nicelife.NiceLifeCommands;
import com.somnathgiri.lifeseriesmod.seasons.season.nicelife.NiceLifeTriviaCommand;
import com.somnathgiri.lifeseriesmod.seasons.season.pastlife.PastLifeCommands;
import com.somnathgiri.lifeseriesmod.seasons.season.secretlife.SecretLifeCommands;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.WildLifeCommands;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.WildLifeTriviaCommand;
import com.somnathgiri.lifeseriesmod.seasons.secretsociety.SocietyCommands;
import com.somnathgiri.lifeseriesmod.seasons.subin.SubInCommands;
import com.somnathgiri.lifeseriesmod.seasons.util.WatcherManager;
import com.somnathgiri.lifeseriesmod.utils.interfaces.IPlayer;
import net.mat0u5.matlib.command.Command;
import net.mat0u5.matlib.utils.player.PermissionManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
//? if > 26.3 {
import com.mojang.serialization.MapCodec;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.Permissions;
//?}

public abstract class CustomCommand extends Command {
	public List<String> getAdminCommands() {
		return List.of();
	}
	public List<String> getNonAdminCommands() {
		return List.of();
	}

	public boolean checkBanned(CommandSourceStack source) {
		if (LifeSeries.modDisabled()) {
			sendCommandFailure(source, ModifiableText.MOD_DISABLED_ERROR.get());
			return true;
		}
		return super.checkBanned(source);
	}

	public static boolean isAdminOrWatcher(CommandSourceStack source) {
		if (PermissionManager.isAdmin(source)) return true;
		ServerPlayer self = source.getPlayer();
		return self != null && WatcherManager.WATCHERS_SEE_BOOGEY_AND_SOCIETY.get() && ((IPlayer) self).ls$isWatcher();
	}

	public boolean checkAdminOrWatcher(CommandSourceStack source) {
		if (isAdminOrWatcher(source)) return false;
		sendCommandFailure(source, Component.nullToEmpty("You do not have permission to use this command."));
		return true;
	}

	//? if <= 26.3 {
	/*public static Predicate<CommandSourceStack> requireAdminIf(BooleanSupplier condition) {
		return source -> condition.getAsBoolean() && PermissionManager.isAdmin(source);
	}
	*///?} else {
	public static Predicate<CommandSourceStack> requireAdminIf(BooleanSupplier condition) {
		return Commands.hasPermission(new AdminIfCheck(condition));
	}

	private record AdminIfCheck(BooleanSupplier condition) implements PermissionCheck {
		@Override
		public boolean check(PermissionSet permissions) {
			return condition.getAsBoolean() && permissions.hasPermission(Permissions.COMMANDS_ADMIN);
		}

		@Override
		public MapCodec<AdminIfCheck> codec() {
			return MapCodec.unit(this);
		}
	}
	//?}

	private static List<Command> cache = null;
	public static List<Command> getAllCommands() {
		if (cache != null) return cache;

		cache = List.of(
				new LifeSeriesCommand()
				,new SessionCommand()
				,new LivesCommand()
				,new ClaimKillCommand()
				,new BoogeymanCommand()
				,new GivelifeCommand()
				,new WatcherCommand()
				,new SocietyCommands()
				,new SubInCommands()
				,new DoubleLifeCommands()
				,new SecretLifeCommands()
				,new WildLifeCommands()
				,new PastLifeCommands()
				,new NiceLifeCommands()
				,new FinalLifeCommands()
				,new WildLifeTriviaCommand()
				,new NiceLifeTriviaCommand()
				,new InBetweenTriviaCommand()
				,new SelfMessageCommand()
				,new SideTitleCommand()
				,new TestingCommands()
				,new OtherCommands()
				,new LifeSkinsCommand()
		);
		return cache;
	}
}
