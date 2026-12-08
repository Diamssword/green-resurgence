package com.diamssword.greenresurgence.mixin.client;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LocalPlayer.class)
public interface ClientPlayerAccessor {

	@Mutable
	@Accessor("handsBusy")
		// Name must match the private field in LivingEntity
	void setRiding(boolean riding);

}
