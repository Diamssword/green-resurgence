package com.diamssword.greenresurgence.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {
	@Inject(at = @At("HEAD"), method = "setGameMode")
	public void onContentChanged(GameType gameMode, CallbackInfoReturnable<Boolean> cir) {
		((ServerPlayer) (Object) this).inventoryMenu.broadcastFullState();
	}
}
