package com.somnathgiri.lifeseriesmod.seasons.util;

import com.somnathgiri.lifeseriesmod.LifeSeries;
import com.somnathgiri.lifeseriesmod.config.SeasonConfig;
import com.somnathgiri.lifeseriesmod.network.LifeSeriesNetworkHandlerServer;
import com.somnathgiri.lifeseriesmod.network.packets.simple.SimplePackets;
import com.somnathgiri.lifeseriesmod.seasons.season.Seasons;
import com.somnathgiri.lifeseriesmod.seasons.season.finallife.inbetween.ability.AbilityManager;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards.wildcard.snails.SnailSkins;
import com.somnathgiri.lifeseriesmod.seasons.season.wildlife.wildcards.wildcard.trivia.TriviaSkins;
import com.somnathgiri.lifeseriesmod.seasons.session.Session;
import com.somnathgiri.lifeseriesmod.seasons.session.SessionTranscript;
import com.somnathgiri.lifeseriesmod.utils.enums.SessionTimerStates;
import com.somnathgiri.lifeseriesmod.utils.interfaces.IPlayer;
import com.somnathgiri.lifeseriesmod.utils.other.OtherUtils;
import com.somnathgiri.lifeseriesmod.utils.other.TaskScheduler;
import com.somnathgiri.lifeseriesmod.utils.player.PlayerUtils;
import com.somnathgiri.lifeseriesmod.utils.world.DatapackIntegration;
import net.mat0u5.matlib.config.ConfigManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.List;

import static com.somnathgiri.lifeseriesmod.LifeSeries.*;

public class SeasonChanger {
	public record ChangeSeasonArgs(boolean openGui, boolean showChatMessage, boolean changeLives, boolean changeSession) {}
	public static ChangeSeasonArgs DEFAULT_SEASON_ARGS = new ChangeSeasonArgs(true, true, true, true);
	public static List<String> AVAILABLE_SEASON_ARGS = List.of("-noGui", "-noChatFeedback", "-keepLives", "-keepSession");

	public static ChangeSeasonArgs parseChangeSeasonArgs(String argsStr) {
		boolean openGui = !argsStr.contains("-noGui");
		boolean showChatMessage = !argsStr.contains("-noChatFeedback");
		boolean changeLives = !argsStr.contains("-keepLives");
		boolean changeSession = !argsStr.contains("-keepSession");
		return new ChangeSeasonArgs(openGui, showChatMessage, changeLives, changeSession);
	}

	public static void resetSeason() {
		String seasonStr = LifeSeries.getMainConfig().getOrCreateProperty("currentSeries", DEFAULT_SEASON.getId());
		Seasons season = Seasons.getSeasonFromStringName(seasonStr);
		changeSeasonTo(season);
	}

	public static void initializeSeason(Seasons season) {
		initializeSeason(season, DEFAULT_SEASON_ARGS);
	}
	public static void initializeSeason(Seasons season, ChangeSeasonArgs args) {
		currentSeason = season.getSeasonInstance();

		if (args.changeSession()) {
			currentSession = new Session();
			currentSession.loadSessionLength();
		}

		livesManager = currentSeason.livesManager;
		recreateConfig();
		blacklist = currentSeason.createBlacklist();
	}

	public static void recreateConfig() {
		seasonConfig = currentSeason.createConfig();
		ConfigManager.unregisterConfig(SeasonConfig.CONFIG_ID);
		ConfigManager.registerConfig(seasonConfig);
	}

	public static void reloadConfig() {
		currentSeason.reloadStart();
		seasonConfig.reload();
		LifeSeries.getMainConfig().loadProperties();
		blacklist.reloadBlacklist();
		currentSeason.reload();
		LifeSeriesNetworkHandlerServer.sendUpdatePackets();
		PlayerUtils.resendCommandTrees();
		SnailSkins.sendTextures();
		TriviaSkins.sendTextures();
	}

	public static boolean changeSeasonTo(Seasons season) {
		return changeSeasonTo(season, DEFAULT_SEASON_ARGS);
	}

	public static boolean changeSeasonTo(Seasons season, ChangeSeasonArgs args) {
		TaskScheduler.clearTasks();
		LifeSeries.getMainConfig().setProperty("currentSeries", season.getId());
		if (args.changeLives()) livesManager.resetAllPlayerLivesInner();
		currentSeason.seasonSwitched(season);
		AbilityManager.resetAllAbilities();
		currentSeason.boogeymanManager.resetBoogeymen();
		currentSeason.secretSociety.forceEndSociety();
		if (args.changeSession()) currentSession.sessionEnd();

		initializeSeason(season, args);
		currentSeason.initialize();
		movePlayersInsideBorder();
		LifeSeriesNetworkHandlerServer.sendUpdatePackets();
		OtherUtils.reloadServer();
		for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
			currentSeason.onPlayerJoin(player);
			currentSeason.onPlayerFinishJoining(player, args.showChatMessage());
			LifeSeriesNetworkHandlerServer.tryKickFailedHandshake(player);
			if (!modDisabled()) {
				if (args.openGui()) currentSeason.sendSetSeasonPacket(player);
				if (args.changeSession()) SimplePackets.SESSION_TIMER.sendToClient((long) SessionTimerStates.NOT_STARTED.getValue(), player);
			}
		}
		SessionTranscript.resetStats();
		PlayerUtils.resendVisibleEquipment();
		return true;
	}

	private static void movePlayersInsideBorder() {
		if (modDisabled()) return;
		for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
			if (player.isSpectator() || !currentSession.checkPlayerPosition(player)) continue;

			ServerLevel level = ((IPlayer) player).ls$getServerLevel();
			AABB box = player.getBoundingBox().deflate(1.0E-5);
			level.getChunk(BlockPos.containing(box.minX, 0, box.minZ));
			level.getChunk(BlockPos.containing(box.minX, 0, box.maxZ));
			level.getChunk(BlockPos.containing(box.maxX, 0, box.minZ));
			level.getChunk(BlockPos.containing(box.maxX, 0, box.maxZ));
			if (level.noCollision(box)) continue;
			// Only players inside of blocks
			PlayerUtils.teleport(player, level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, player.blockPosition()));
		}
	}

	public static void preChangeEvent(Seasons preSeason, Seasons postSeason) {
		DatapackIntegration.EVENT_SEASON_CHANGE_PRE.trigger(List.of(
				new DatapackIntegration.Events.MacroEntry("PreviousSeasonIndex", String.valueOf(preSeason.getIndex())),
				new DatapackIntegration.Events.MacroEntry("NextSeasonIndex", String.valueOf(postSeason.getIndex()))
		));
	}

	public static void postChangeEvent(Seasons preSeason, Seasons postSeason) {
		DatapackIntegration.EVENT_SEASON_CHANGE_POST.trigger(List.of(
				new DatapackIntegration.Events.MacroEntry("PreviousSeasonIndex", String.valueOf(preSeason.getIndex())),
				new DatapackIntegration.Events.MacroEntry("NextSeasonIndex", String.valueOf(postSeason.getIndex()))
		));
	}
}
