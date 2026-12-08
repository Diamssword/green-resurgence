package com.diamssword.greenresurgence.mixin.client;

import com.diamssword.greenresurgence.systems.Components;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class ClientPlayerMixin extends LivingEntity {

	protected ClientPlayerMixin(EntityType<? extends LivingEntity> entityType, Level world) {
		super(entityType, world);
	}

	@Inject(method = "aiStep", at = @At(value = "TAIL", target = "Lnet/minecraft/world/entity/Entity;isInWater()Z", ordinal = 0))
	public void tickMovement(CallbackInfo ci) {
		var comp = this.getComponent(Components.PLAYER_DATA);
		if (comp.healthManager.isEnergyBurnout())
			this.setSprinting(false);
	}
}
