package com.diamssword.greenresurgence.mixin;

import com.diamssword.greenresurgence.containers.AbstractMultiInvScreenHandler;
import com.diamssword.greenresurgence.containers.player.CustomPlayerInventory;
import com.diamssword.greenresurgence.containers.player.compatibility.RoutedSlot;
import com.diamssword.greenresurgence.systems.Components;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerMenu.class)
public class ScreenHandlerMixin {
	@Unique
	private boolean markForRouting = false;
	@Shadow
	@Final
	public NonNullList<Slot> slots;

	@Inject(
			method = "doClick",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/entity/player/Inventory;getItem(I)Lnet/minecraft/world/item/ItemStack;"
			),
			cancellable = true
	)
	private void preventHiddenSlotSwap(int slotIndex, int button, ClickType actionType, Player player, CallbackInfo ci) {
		if(CustomPlayerInventory.getHotbarSlotCount(player) <= button) {
			ci.cancel();
		}
	}

	@Inject(method = "addSlot", at = @At("HEAD"))
	private void replacePlayerSlot(Slot slot, CallbackInfoReturnable<Slot> cir) {
		if(!markForRouting && slot.container instanceof Inventory pl && pl.player instanceof ServerPlayer) {
			markForRouting = (Object) this != pl.player.inventoryMenu && !((Object) this instanceof InventoryMenu) && !((Object) this instanceof AbstractMultiInvScreenHandler<?>);
		}
	}

	@Unique
	private void replaceSlots() {
		markForRouting = false;
		SimpleContainer overflow = null;
		NonNullList<Slot> l = NonNullList.create();
		for(Slot s : slots) {
			if(s.container instanceof Inventory pl) {
				if(pl.player.isCreative())
					return;
				if(overflow == null) {
					overflow = new SimpleContainer(pl.getContainerSize());
					overflow.addListener(in -> {
						for(int i = 0; i < in.getContainerSize(); i++) {
							pl.player.drop(in.removeItemNoUpdate(i), true);
						}
					});
				}
				var pinv = pl.player.getComponent(Components.PLAYER_INVENTORY);
				l.add(RoutedSlot.createSlot(pinv.getInventory(), s.container, overflow, s.getContainerSlot(), s.x, s.y));
			} else
				l.add(s);
		}
		slots.clear();
		slots.addAll(l);
	}

	@Inject(at = @At("HEAD"), method = "broadcastChanges")
	private void sendContentUpdates(CallbackInfo ci) {
		if(markForRouting)
			replaceSlots();
	}

	@Inject(at = @At("HEAD"), method = "broadcastFullState")
	private void updateToClient(CallbackInfo ci) {
		if(markForRouting)
			replaceSlots();
	}
}
