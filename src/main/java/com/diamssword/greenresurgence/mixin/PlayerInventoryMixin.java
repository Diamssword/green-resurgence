package com.diamssword.greenresurgence.mixin;

import com.diamssword.greenresurgence.containers.player.CustomPlayerInventory;
import com.diamssword.greenresurgence.items.ModularArmorItem;
import com.diamssword.greenresurgence.systems.Components;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.NonNullList;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.Container;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

@Mixin(Inventory.class)
public abstract class PlayerInventoryMixin {
	@Shadow
	@Final
	public Player player;
	@Shadow
	@Final
	public NonNullList<ItemStack> armor;
	@Shadow
	public int selected;
	@Shadow
	@Final
	public NonNullList<ItemStack> items;

	@Inject(at = @At("HEAD"), method = "getSuitableHotbarSlot", cancellable = true)
	private void getSwappableHotbarSlot(CallbackInfoReturnable<Integer> cir) {
		var max = CustomPlayerInventory.getHotbarSlotCount(player);
		for(int i = 0; i < max; i++) {
			int j = (this.selected + i) % max;
			if(this.items.get(j).isEmpty()) {
				cir.setReturnValue(j);
				return;
			}
		}

		for(int ix = 0; ix < max; ix++) {
			int j = (this.selected + ix) % max;
			if(!this.items.get(j).isEnchanted()) {
				cir.setReturnValue(j);
				return;
			}
		}
		cir.setReturnValue(this.selected);
	}

	@Inject(at = @At("RETURN"), method = "setPickedItem")
	private void addPickBlock(ItemStack stack, CallbackInfo ci) {
		if(this.player.level().isClientSide) {
			var pinv = player.getComponent(Components.PLAYER_INVENTORY);
			pinv.getInventory().syncHotbarToServer();
		}

	}

	@Inject(at = @At("TAIL"), method = "hurtArmor")
	protected void damageArmor(DamageSource damageSource, float amount, int[] slots, CallbackInfo ci) {
		if(!(amount <= 0.0F)) {
			amount /= 4.0F;
			if(amount < 1.0F) {
				amount = 1.0F;
			}

			for(int i : slots) {
				ItemStack itemStack = this.armor.get(i);
				if((!damageSource.is(DamageTypeTags.IS_FIRE) || !itemStack.getItem().isFireResistant()) && itemStack.getItem() instanceof ModularArmorItem mod) {
					mod.onWearerDamaged(itemStack, this.player, damageSource, amount);
				}
			}
		}
	}

	@Inject(at = @At("HEAD"), method = "swapPaint", cancellable = true)
	protected void scrollInHotbar(double scroll, CallbackInfo ci) {
		var max = CustomPlayerInventory.getHotbarSlotCount(player);
		int i = (int) Math.signum(scroll);
		this.selected -= i;

		while(this.selected < 0) {
			this.selected += max;
		}

		while(this.selected >= max) {
			this.selected -= max;
		}
		ci.cancel();
	}

	@Inject(at = @At("HEAD"), method = "clearOrCountMatchingItems", cancellable = true)
	public void remove(Predicate<ItemStack> shouldRemove, int maxCount, Container craftingInventory, CallbackInfoReturnable<Integer> cir) {
		if(!player.isCreative()) {
			var pinv = player.getComponent(Components.PLAYER_INVENTORY);
			cir.setReturnValue(pinv.getInventory().remove(shouldRemove, maxCount));
		}

	}

	@Inject(at = @At("HEAD"), method = "add(ILnet/minecraft/world/item/ItemStack;)Z", cancellable = true)
	protected void insertStack(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		if(!player.isCreative()) {
			if(stack.isEmpty()) {
				cir.setReturnValue(false);
			} else {
				var pinv = player.getComponent(Components.PLAYER_INVENTORY);

				try {
					cir.setReturnValue(pinv.getInventory().insterStack(stack));
				} catch(Throwable var6) {
					CrashReport crashReport = CrashReport.forThrowable(var6, "Adding item to inventory");
					CrashReportCategory crashReportSection = crashReport.addCategory("Item being added");
					crashReportSection.setDetail("Item ID", Item.getId(stack.getItem()));
					crashReportSection.setDetail("Item data", stack.getDamageValue());
					crashReportSection.setDetail("Item name", () -> stack.getHoverName().getString());
					throw new ReportedException(crashReport);
				}
			}
		}
	}


}