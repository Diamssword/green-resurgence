package com.diamssword.greenresurgence.items.cosmetics;

import com.diamssword.greenresurgence.containers.player.HoloStyle;
import com.diamssword.greenresurgence.items.helpers.IGuiStackPacketReceiver;
import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.GuiPackets;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class HoloStyleEditableFloppy extends HoloStyleFloppy implements IGuiStackPacketReceiver {

	@Override
	public HoloStyle getHoloStyle(ItemStack stack) {
		var nbt = stack.getTag();
		if(nbt != null && nbt.contains("style")) {
			return HoloStyle.fromNBT(nbt.getCompound("style"));
		}
		return HoloStyles.DEFAULT;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		if(!world.isClientSide && user.isCreative())
			Channels.MAIN.serverHandle(user).send(new GuiPackets.GuiPacket(GuiPackets.GUI.HoloStyleFloppy, user.blockPosition()));
		return InteractionResultHolder.consume(user.getItemInHand(hand));
	}

	@Override
	public ItemStack getDefaultInstance() {
		return new ItemStack(this);
	}

	@Override
	public void receiveGuiPacket(ServerPlayer player, ItemStack handStack, CompoundTag received) {
		if(player.isCreative()) {
			handStack.getOrCreateTag().put("style", HoloStyle.fromNBT(received).toNBT());
		}
	}
}
