package com.diamssword.greenresurgence.mixin;

import com.diamssword.greenresurgence.events.PlayerJumpEvent;
import com.diamssword.greenresurgence.systems.attributs.Attributes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {


	@Inject(method = "getDamageAfterMagicAbsorb", at = @At(value = "RETURN"), cancellable = true)
	private void modifyDamage(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
		if(source.is(DamageTypeTags.IS_FALL) && (Object) this instanceof Player) {
			var val = ((LivingEntity) (Object) this).getAttributeValue(Attributes.FALL_DAMAGE_REDUCTION) / 100d;
			cir.setReturnValue(cir.getReturnValueF() * (1f - (float) val));
		}


	}

	@Inject(method = "jumpFromGround", at = @At("HEAD"))
	private void onJump(CallbackInfo ci) {
		LivingEntity entity = (LivingEntity) (Object) this;

		if(entity instanceof ServerPlayer player) {
			PlayerJumpEvent.onJump.invoker().onJump(player);
		}
	}

}