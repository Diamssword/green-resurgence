package com.diamssword.greenresurgence.mixin.client;

import com.diamssword.greenresurgence.render.customPose.CustomPoseRenderManager;
import com.diamssword.greenresurgence.systems.Components;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {


	@Inject(at = @At("TAIL"), method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V")
	public void setAngles(LivingEntity livingEntity, float f, float g, float h, float i, float j, CallbackInfo ci) {
		if(livingEntity instanceof AbstractClientPlayer player) {
			var comp = player.getComponent(Components.PLAYER_DATA);
			PlayerModel<AbstractClientPlayer> playerEntityModel = (PlayerModel<AbstractClientPlayer>) (Object) this;
			comp.getCustomPosesMap().forEach((k, v) -> {
				var rend = CustomPoseRenderManager.get(k, v);
				if(rend != null) {
					rend.angles(player, playerEntityModel, v);
				}
			});
		}
	}

}
