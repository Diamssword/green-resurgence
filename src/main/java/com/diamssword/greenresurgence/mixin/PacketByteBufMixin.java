package com.diamssword.greenresurgence.mixin;

import com.diamssword.greenresurgence.systems.Components;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FriendlyByteBuf.class)
public abstract class PacketByteBufMixin {


	/**
	 * Allow for more than 64 stack size
	 */
	@Inject(method = "writeItem", at = @At("HEAD"), cancellable = true)
	public void writeItem(ItemStack stack, CallbackInfoReturnable<FriendlyByteBuf> cir) {
		FriendlyByteBuf thisObject = (FriendlyByteBuf)(Object)this;
		if (stack.isEmpty()) {
			thisObject.writeBoolean(false);
		} else {
			thisObject.writeBoolean(true);
			Item item = stack.getItem();
			thisObject.writeId(BuiltInRegistries.ITEM, item);
			thisObject.writeInt(stack.getCount());
			CompoundTag nbtCompound = null;
			if (item.canBeDepleted() || item.shouldOverrideMultiplayerNbt()) {
				nbtCompound = stack.getTag();
			}
			thisObject.writeNbt(nbtCompound);
		}
		cir.setReturnValue(thisObject);
	}

	/**
	 * Allow for more than 64 stack size
	 */
	@Inject(method = "readItem", at = @At("HEAD"), cancellable = true)
	public void readItemStack(CallbackInfoReturnable<ItemStack> cir) {
		FriendlyByteBuf thisObject = (FriendlyByteBuf)(Object)this;
		if (!thisObject.readBoolean()) {
			cir.setReturnValue(ItemStack.EMPTY);
		} else {
			Item item = (Item)thisObject.readById(BuiltInRegistries.ITEM);
			int i = thisObject.readInt();
			ItemStack itemStack = new ItemStack(item, i);
			itemStack.setTag(thisObject.readNbt());
			cir.setReturnValue(itemStack);
		}
	}
}