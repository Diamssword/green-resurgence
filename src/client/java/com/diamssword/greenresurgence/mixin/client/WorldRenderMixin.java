package com.diamssword.greenresurgence.mixin.client;

import com.diamssword.greenresurgence.render.customPose.CustomPoseRenderManager;
import com.diamssword.greenresurgence.systems.Components;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class WorldRenderMixin {
	@Inject(method = "renderLevel", at = @At("TAIL"))
	private void injectCustomRender(PoseStack matrices, float tickDelta, long limitTime, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightTexture lightmapTextureManager, Matrix4f projectionMatrix, CallbackInfo ci) {
		Minecraft client = Minecraft.getInstance();
		ClientLevel world = client.level;
		Player player = client.player;

		if(world == null || player == null) return;
		var comp = client.player.getComponent(Components.PLAYER_DATA);
		comp.getCustomPosesMap().forEach((k, v) -> {
			var rend = CustomPoseRenderManager.get(k, v);
			if(rend != null) {
				rend.firstPersonRender(client.player, matrices, v);
			}
		});

	}
}