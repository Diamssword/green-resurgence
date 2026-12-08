package com.diamssword.greenresurgence.items.helpers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface IStructureProvider {
	public BlockPos getPosition(ItemStack stack, Level w);

	public Direction getDirection(ItemStack stack, Level w);

	public ResourceLocation getStructureName(ItemStack stack, Level w);

	public StructureType strutctureType(ItemStack stack, Level w);

	public static enum StructureType implements StringRepresentable {
		normal(0),
		centered(1),
		jigsaw(2);

		public final int id;

		private StructureType(int id) {
			this.id = id;
		}

		public static StructureType getById(int id) {
			for(StructureType t : StructureType.values()) {
				if(t.id == id)
					return t;
			}
			return StructureType.values()[0];
		}

		@Override
		public String getSerializedName() {
			return this.toString();
		}
	}
}
