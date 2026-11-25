package com.diamssword.greenresurgence.containers.grids;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;

public class NbtScreenProperty {

	private NbtCompound nbt;

	public NbtScreenProperty(NbtCompound nbt) {
		this.nbt = nbt;
	}

	public NbtScreenProperty() {
		this.nbt = new NbtCompound();
	}

	public NbtCompound get() {
		return nbt;
	}

	public void set(NbtCompound nbt) {
		this.nbt = nbt;
	}


	public static void serializer(PacketByteBuf write, NbtScreenProperty val) {
		write.writeNbt(val.nbt);
	}

	public static NbtScreenProperty unserializer(PacketByteBuf read) {
		return new NbtScreenProperty(read.readNbt());
	}

}
