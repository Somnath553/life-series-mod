package com.somnathgiri.lifeseriesmod.client.registries;

import com.somnathgiri.lifeseriesmod.LifeSeries;
import com.somnathgiri.lifeseriesmod.client.entity.angrysnowman.AngrySnowmanRenderer;
import com.somnathgiri.lifeseriesmod.client.entity.grapplinghook.GrapplingHookRenderer;
import com.somnathgiri.lifeseriesmod.client.entity.snail.SnailModel;
import com.somnathgiri.lifeseriesmod.client.entity.snail.SnailRenderer;
import com.somnathgiri.lifeseriesmod.client.entity.triviabot.TriviaBotModel;
import com.somnathgiri.lifeseriesmod.client.entity.triviabot.TriviaBotRenderer;
import com.somnathgiri.lifeseriesmod.client.events.ClientEvents;
import com.somnathgiri.lifeseriesmod.client.events.ClientKeybinds;
import com.somnathgiri.lifeseriesmod.client.features.EntityRenderModifier;
import com.somnathgiri.lifeseriesmod.client.features.LifeSkinsClient;
import com.somnathgiri.lifeseriesmod.client.network.LifeSeriesNetworkHandlerClient;
import com.somnathgiri.lifeseriesmod.client.particle.InBetweenRingAccentParticle;
import com.somnathgiri.lifeseriesmod.client.particle.InBetweenBackgroundParticle;
import com.somnathgiri.lifeseriesmod.client.particle.InBetweenSquareParticle;
import com.somnathgiri.lifeseriesmod.client.particle.PoisonCritProvider;
import com.somnathgiri.lifeseriesmod.client.particle.SecondWindSteamParticle;
import com.somnathgiri.lifeseriesmod.client.particle.TriviaSpiritParticle;
import com.somnathgiri.lifeseriesmod.client.render.ClientRenderer;
import com.somnathgiri.lifeseriesmod.client.utils.ClientSounds;
import com.somnathgiri.lifeseriesmod.client.utils.ClientUtils;
import com.somnathgiri.lifeseriesmod.registries.MobRegistry;
import com.somnathgiri.lifeseriesmod.registries.ParticleRegistry;
import com.somnathgiri.lifeseriesmod.seasons.season.Seasons;
import net.mat0u5.matlib.client.events.*;
import net.mat0u5.matlib.client.registries.util.LayerDefinitionModel;
import net.mat0u5.matlib.client.registries.util.ProvidedParticle;
import net.mat0u5.matlib.client.registries.util.RenderableEntity;
import net.mat0u5.matlib.client.utils.TickRateSoundScaling;
import net.mat0u5.matlib.events.EventResult;
import net.mat0u5.matlib.events.common.CommonEntityEvents;
import net.mat0u5.matlib.events.server.ServerLifecycleEvents;
import net.minecraft.client.renderer.entity.RavagerRenderer;

import java.util.List;

public class ClientRegistries {
	public static void register() {
		registerEvents();
		ClientKeybinds.register();
		registerRenderers();
	}

	public static void registerEvents() {
		EntityRenderModifier.registerRenderEntityEvents();
		ClientPackSourceEvents.SERVER_PACK_DOWNLOAD.register(url -> url.contains("github.com/Mat0u5/LifeSeries-Resources") ? EventResult.DENY : EventResult.PASS);
		ClientLocalPlayerEvents.JOIN.register(packet -> ClientEvents.onClientJoin());
		ClientLocalPlayerEvents.LEAVE.register(ClientEvents::onClientDisconnect);
		ClientRenderEvents.RENDER_GUI.register((guiGraphics, deltaTracker) -> ClientRenderer.render(guiGraphics));
		ClientRenderEvents.RENDER_GUI_POST.register((guiGraphics, deltaTracker) -> ClientRenderer.postRender(guiGraphics));
		ClientLifecycleEvents.CLIENT_STARTED.register(ClientEvents::onClientStart);
		ClientLifecycleEvents.CLIENT_STOPPING.register(ClientEvents::onClientStopping);
		ClientLocalPlayerEvents.START_TICK.register(ClientEvents::onClientTickStart);
		ClientLocalPlayerEvents.END_TICK.register(ClientEvents::onClientTickEnd);
		ServerLifecycleEvents.SERVER_STARTING.register(ClientEvents::onServerStarting);
		ServerLifecycleEvents.SERVER_STARTED.register(ClientEvents::onServerStart);
		ClientScreenEvents.OPEN_SCREEN.register(ClientEvents::onScreenOpen);
		ClientSoundEvents.PLAY_SOUND.register(ClientSounds::onSoundPlay);
		CommonEntityEvents.JUMP.register(ClientEvents::onClientJump);
		ClientPlayerEvents.GET_SKIN.register(LifeSkinsClient::onGetSkin);
		ClientEntityEvents.RENDER_ENTITY_NAMETAG.register(ClientUtils::getEntityName);
		ClientNetworkEvents.RECEIVE_HANDSHAKE.register(LifeSeriesNetworkHandlerClient::sendUpdatePackets);
		//? if >= 1.20.3 {
		ClientTickRateEvents.MODIFY_TARGET_MSPT.register(ClientRenderer::modifyTargetMspt);
		//?}
		TickRateSoundScaling.addEnableCondition(() -> (!LifeSeries.modFullyDisabled() && LifeSeries.isSeason(Seasons.WILD_LIFE)));
		TickRateSoundScaling.excludeSound("block.beacon.deactivate", "wildlife_time_slow_down", "wildlife_time_speed_up");
	}
	public static void registerRenderers() {
		ClientRegistryEvents.ENTITY_RENDERER.register(() -> List.of(
				new RenderableEntity<>(MobRegistry.SNAIL, SnailRenderer::new),
				new RenderableEntity<>(MobRegistry.TRIVIA_BOT, TriviaBotRenderer::new),
				new RenderableEntity<>(MobRegistry.ANGRY_SNOWMAN, AngrySnowmanRenderer::new),
				new RenderableEntity<>(MobRegistry.GRAPPLING_HOOK, GrapplingHookRenderer::new),
				new RenderableEntity<>(MobRegistry.RIDE_RAVAGER, RavagerRenderer::new),
				new RenderableEntity<>(MobRegistry.SNAIL_PROTECT, SnailRenderer::new)
		));
		ClientRegistryEvents.PARTICLE_PROVIDER.register(() -> List.of(
				new ProvidedParticle<>(ParticleRegistry.TRIVIA_SPIRIT, new TriviaSpiritParticle.Provider()),
				new ProvidedParticle<>(ParticleRegistry.IN_BETWEEN_BACKGROUND, new InBetweenBackgroundParticle.Provider("in_between_background")),
				new ProvidedParticle<>(ParticleRegistry.IN_BETWEEN_BACKGROUND_TRIVIA, new InBetweenBackgroundParticle.Provider("in_between_background_trivia")),
				new ProvidedParticle<>(ParticleRegistry.IN_BETWEEN_RING_ACCENT, new InBetweenRingAccentParticle.Provider()),
				new ProvidedParticle<>(ParticleRegistry.IN_BETWEEN_PATH, new InBetweenSquareParticle.Provider(InBetweenSquareParticle.NORMAL_SIZE)),
				new ProvidedParticle<>(ParticleRegistry.IN_BETWEEN_PATH_SMALL, new InBetweenSquareParticle.Provider(InBetweenSquareParticle.SMALL_SIZE)),
				new ProvidedParticle<>(ParticleRegistry.POISON_CRIT, new PoisonCritProvider()),
				new ProvidedParticle<>(ParticleRegistry.SECOND_WIND_STEAM, new SecondWindSteamParticle.Provider())
		));
		ClientRegistryEvents.ENTITY_MODEL_LAYER_DEFINITION.register(() -> List.of(
				new LayerDefinitionModel(SnailModel.SNAIL, SnailModel.getTexturedModelData()),
				new LayerDefinitionModel(TriviaBotModel.TRIVIA_BOT, TriviaBotModel.getTexturedModelData())
		));
	}
}