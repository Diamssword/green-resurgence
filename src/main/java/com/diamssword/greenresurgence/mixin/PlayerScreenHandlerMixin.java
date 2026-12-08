package com.diamssword.greenresurgence.mixin;

import com.diamssword.greenresurgence.systems.Components;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InventoryMenu.class)
public abstract class PlayerScreenHandlerMixin {
	@Final
	@Shadow
	Player owner;
	@Inject(at=@At("HEAD"),method = "slotsChanged")
	public void onContentChanged(Container inventory, CallbackInfo ci)
	{
		owner.inventoryMenu.broadcastFullState();
	}
}