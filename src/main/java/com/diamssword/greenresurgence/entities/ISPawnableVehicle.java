package com.diamssword.greenresurgence.entities;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public interface ISPawnableVehicle {
	public void writeStackData(CompoundTag nbt);

	public void readStackData(CompoundTag nbt);

	public Item asItem();

	public default ItemStack getVehicleItemStack() {
		var nbt = new CompoundTag();
		this.writeStackData(nbt);
		var st = new ItemStack(this.asItem());
		st.setTag(nbt);
		return st;
	}
}
