package com.diamssword.greenresurgence.mixin.client;

import com.diamssword.greenresurgence.render.cosmetics.BackpackLayerRenderer;
import com.diamssword.greenresurgence.render.customPose.CustomPoseRenderManager;
import com.diamssword.greenresurgence.systems.Components;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRenderMixin extends LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

	public PlayerRenderMixin(EntityRendererProvider.Context ctx, PlayerModel<AbstractClientPlayer> model, float shadowRadius) {
		super(ctx, model, shadowRadius);
	}

	@Inject(at = @At("HEAD"), method = "getRenderOffset(Lnet/minecraft/client/player/AbstractClientPlayer;F)Lnet/minecraft/world/phys/Vec3;", cancellable = true)
	public void getPositionOffset(AbstractClientPlayer abstractClientPlayerEntity, float f, CallbackInfoReturnable<Vec3> cir) {
		var comp = abstractClientPlayerEntity.getComponent(Components.PLAYER_DATA);
		comp.getCustomPosesMap().forEach((k, v) -> {
			var rend = CustomPoseRenderManager.get(k, v);
			if(rend != null) {
				var off = rend.Offset(abstractClientPlayerEntity, v);
				if(off.length() != 0)
					cir.setReturnValue(off);
			}
		});


	}

	@Inject(at = @At("TAIL"), method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFF)V")
	public void setupTransforms(AbstractClientPlayer abstractClientPlayerEntity, PoseStack matrixStack, float f, float g, float h, CallbackInfo ci) {
		var comp = abstractClientPlayerEntity.getComponent(Components.PLAYER_DATA);
		comp.getCustomPosesMap().forEach((k, v) -> {
			var rend = CustomPoseRenderManager.get(k, v);
			if(rend != null) {
				rend.transforms(abstractClientPlayerEntity, matrixStack, this.model, v);
			}
		});
	}

	@Inject(at = @At("TAIL"), method = "setModelProperties")
	public void setModelPose(AbstractClientPlayer player, CallbackInfo ci) {
		var comp = player.getComponent(Components.PLAYER_DATA);
		PlayerModel<AbstractClientPlayer> playerEntityModel = this.getModel();
		comp.getCustomPosesMap().forEach((k, v) -> {
			var rend = CustomPoseRenderManager.get(k, v);
			if(rend != null) {
				rend.beforeRender(player, playerEntityModel, v);
			}
		});

	}

	@Inject(at = @At("TAIL"), method = "<init>")
	private void init(EntityRendererProvider.Context ctx, boolean slim, CallbackInfo info) {
		var th = ((PlayerRenderer) (Object) this);
		this.addLayer(new BackpackLayerRenderer<>(th));
	}

}
