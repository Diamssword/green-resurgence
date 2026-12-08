package com.diamssword.greenresurgence.mixin.client;

import com.diamssword.greenresurgence.render.environment.EnvironementAreas;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class BackgroundRendererMixin {

	@Accessor("fogRed")
	static float getRed() {
		throw new AssertionError();
	}

	@Accessor("fogGreen")
	static float getGreen() {
		throw new AssertionError();
	}

	@Accessor("fogBlue")
	static float getBlue() {
		throw new AssertionError();
	}

	@Inject(at = @At("TAIL"), method = "setupColor")
	private static void render(Camera camera, float tickDelta, ClientLevel world, int viewDistance, float skyDarkness, CallbackInfo ci) {
		EnvironementAreas.getCurrentFogModifier().ifPresent(f -> f.effectRender(camera, tickDelta, world, viewDistance, skyDarkness, getRed(), getGreen(), getBlue()));
	}

	@Inject(at = @At("TAIL"), method = "setupFog")
	private static void fogRenderer(Camera camera, FogRenderer.FogMode fogType, float viewDistance, boolean thickFog, float tickDelta, CallbackInfo ci) {
		EnvironementAreas.getCurrentFogModifier().ifPresent(f -> f.fogRender(camera, fogType, viewDistance, thickFog, tickDelta, getRed(), getGreen(), getBlue()));
	}
}
