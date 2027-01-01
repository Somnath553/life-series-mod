package com.somnathgiri.lifeseriesmod.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import com.somnathgiri.lifeseriesmod.LifeSeries;
import com.somnathgiri.lifeseriesmod.client.features.inbetween.sound.EchoAudioStream;
import com.somnathgiri.lifeseriesmod.client.features.inbetween.InBetweenMemoryCache;
import com.somnathgiri.lifeseriesmod.client.features.inbetween.sound.InBetweenMemorySound;
import com.somnathgiri.lifeseriesmod.client.features.inbetween.sound.SilentAudioStream;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.CompletableFuture;

//? if <= 1.20.3 {
/*import com.mojang.blaze3d.audio.OggAudioStream;
*///?} else {
import net.minecraft.client.sounds.JOrbisAudioStream;
//?}

@Mixin(value = SoundBufferLibrary.class, priority = 1)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class SoundBufferLibraryMixin {
	@Inject(method = "getStream", at = @At("HEAD"), cancellable = true)
	private void memoryStream(Identifier location, boolean looping, CallbackInfoReturnable<CompletableFuture<AudioStream>> cir) {
		String hash = InBetweenMemorySound.getHash(location);
		if (hash == null) return;
		cir.setReturnValue(CompletableFuture.supplyAsync(() -> {
			InputStream data = InBetweenMemoryCache.openFileStream(hash);
			if (data == null) {
				LifeSeries.LOGGER.warn("[In-Between] Memory sound {} is not downloaded.", hash);
				return new SilentAudioStream();
			}
			try {
				//? if <= 1.20.3 {
				/*return new EchoAudioStream(new OggAudioStream(data));
				*///?} else {
				return new EchoAudioStream(new JOrbisAudioStream(data));
				//?}
			} catch (Exception e) {
				try {
					data.close();
				} catch (IOException ignored) {}
				LifeSeries.LOGGER.error("[In-Between] Memory sound {} could not be decoded, it must be an OGG Vorbis file.", hash, e);
				return new SilentAudioStream();
			}
		}));
	}

	@WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/packs/resources/ResourceProvider;open(Lnet/minecraft/resources/Identifier;)Ljava/io/InputStream;"))
	private InputStream loadIntoMemory(ResourceProvider instance, Identifier location, Operation<InputStream> original) throws IOException {
		InputStream stream = original.call(instance, location);
		if (!location.getNamespace().equals(LifeSeries.MOD_ID)) return stream;
		return stream instanceof BufferedInputStream ? stream : new BufferedInputStream(stream, 8192);
	}
}
