package com.diamssword.greenresurgence.mixin;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
	@Inject(at = @At("HEAD"), method = "positionRider(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity$MoveFunction;)V", cancellable = true)
	public void updatePassengerPos(Entity passenger, Entity.MoveFunction positionUpdater, CallbackInfo ci) {
		var ent = (Entity) (Object) this;
		if (ent instanceof Player pl && passenger instanceof Player) {
			if (pl.hasPassenger(passenger)) {
				double d = ent.getY() + ent.getPassengersRidingOffset() + passenger.getMyRidingOffset();
				double yawRadians = Math.toRadians(Mth.rotLerp(0, pl.yBodyRotO, pl.yBodyRot));

				double forwardX = -Math.sin(yawRadians) * 0.2;
				double forwardZ = Math.cos(yawRadians) * 0.2;

				// Calculate side offset (perpendicular to yaw)
				double sideX = Math.cos(yawRadians) * 0.5f;
				double sideZ = Math.sin(yawRadians) * 0.5f;

				// Combine forward and side offsets
				double offsetX = forwardX + sideX;
				double offsetZ = forwardZ + sideZ;
				positionUpdater.accept(passenger, ent.getX() + offsetX, d, ent.getZ() + offsetZ);
				ci.cancel();
			}
		}
	}
}