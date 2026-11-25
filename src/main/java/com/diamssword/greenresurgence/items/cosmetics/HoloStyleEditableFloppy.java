package com.diamssword.greenresurgence.items.cosmetics;

import com.diamssword.greenresurgence.containers.player.HoloStyle;
import com.diamssword.greenresurgence.items.helpers.IGuiStackPacketReceiver;
import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.GuiPackets;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class HoloStyleEditableFloppy extends HoloStyleFloppy implements IGuiStackPacketReceiver {

	@Override
	public HoloStyle getHoloStyle(ItemStack stack) {
		var nbt = stack.getNbt();
		if(nbt != null && nbt.contains("style")) {
			return HoloStyle.fromNBT(nbt.getCompound("style"));
		}
		return HoloStyles.DEFAULT;
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		if(!world.isClient && user.isCreative())
			Channels.MAIN.serverHandle(user).send(new GuiPackets.GuiPacket(GuiPackets.GUI.HoloStyleFloppy, user.getBlockPos()));
		return TypedActionResult.consume(user.getStackInHand(hand));
	}

	@Override
	public ItemStack getDefaultStack() {
		return new ItemStack(this);
	}

	@Override
	public void receiveGuiPacket(ServerPlayerEntity player, ItemStack handStack, NbtCompound received) {
		if(player.isCreative()) {
			handStack.getOrCreateNbt().put("style", HoloStyle.fromNBT(received).toNBT());
		}
	}
}
