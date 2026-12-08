package com.diamssword.greenresurgence.containers.grids;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public class NbtScreenProperty {

	private CompoundTag nbt;

	public NbtScreenProperty(CompoundTag nbt) {
		this.nbt = nbt;
	}

	public NbtScreenProperty() {
		this.nbt = new CompoundTag();
	}

	public CompoundTag get() {
		return nbt;
	}

	public void set(CompoundTag nbt) {
		this.nbt = nbt;
	}


	public static void serializer(FriendlyByteBuf write, NbtScreenProperty val) {
		write.writeNbt(val.nbt);
	}

	public static NbtScreenProperty unserializer(FriendlyByteBuf read) {
		return new NbtScreenProperty(read.readNbt());
	}

}
