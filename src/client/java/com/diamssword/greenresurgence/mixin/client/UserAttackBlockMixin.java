package com.diamssword.greenresurgence.mixin.client;

import com.diamssword.greenresurgence.event.AttackBlockCallback;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public class UserAttackBlockMixin {
	@Inject(at = @At("HEAD"), method = "startDestroyBlock", cancellable = true)
	private void attackBlock(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(AttackBlockCallback.EVENT.invoker().interact(pos, direction).consumesAction());
	}
}