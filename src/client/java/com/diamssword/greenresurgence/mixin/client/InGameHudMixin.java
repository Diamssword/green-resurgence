package com.diamssword.greenresurgence.mixin.client;

import com.diamssword.greenresurgence.render.environment.EnvironementAreas;
import com.diamssword.greenresurgence.render.environment.vignettes.VignetteItemsRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.PlayerRideableJumping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class InGameHudMixin {
	@Inject(method = "render", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/player/LocalPlayer;getTicksFrozen()I",
			shift = At.Shift.BEFORE
	))
	private void renderCustomVignette(GuiGraphics context, float tickDelta, CallbackInfo ci) {
		EnvironementAreas.getCurrentFogModifier().ifPresent(f -> f.vignetteRender(context, Minecraft.getInstance().cameraEntity));
		if(VignetteItemsRegistry.equipped != null)
			VignetteItemsRegistry.equipped.render(context, Minecraft.getInstance().cameraEntity);
	}

	@Inject(method = "renderEffects", at = @At("HEAD"), cancellable = true)
	private void cancelEffects(GuiGraphics context, CallbackInfo ci) {
		//	if(Minecraft.getInstance().currentScreen instanceof PlayerInventoryGui)
		ci.cancel();

	}

	@Inject(method = "renderExperienceBar", at = @At("HEAD"), cancellable = true)
	private void cancelXp(GuiGraphics context, int x, CallbackInfo ci) {
		ci.cancel();

	}

	@Inject(method = "renderJumpMeter", at = @At("HEAD"), cancellable = true)
	private void cancelMountJump(PlayerRideableJumping mount, GuiGraphics context, int x, CallbackInfo ci) {
		ci.cancel();

	}

	@Inject(method = "renderVehicleHealth", at = @At("HEAD"), cancellable = true)
	private void cancelMountHealth(GuiGraphics context, CallbackInfo ci) {
		ci.cancel();
	}

	@Inject(method = "renderSelectedItemName", at = @At("HEAD"), cancellable = true)
	private void cancelHeldTooltip(GuiGraphics context, CallbackInfo ci) {
		ci.cancel();

	}

	@Inject(method = "renderPlayerHealth", at = @At("HEAD"), cancellable = true)
	private void cancelHealth(GuiGraphics context, CallbackInfo ci) {
		ci.cancel();

	}

	@Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true)
	private void cancelHotbar(float tickDelta, GuiGraphics context, CallbackInfo ci) {
		ci.cancel();
	}
}