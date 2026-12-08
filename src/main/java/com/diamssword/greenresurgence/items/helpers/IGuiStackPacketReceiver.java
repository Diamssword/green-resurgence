package com.diamssword.greenresurgence.items.helpers;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public interface IGuiStackPacketReceiver {
	public void receiveGuiPacket(ServerPlayer player, ItemStack handStack, CompoundTag received);
}