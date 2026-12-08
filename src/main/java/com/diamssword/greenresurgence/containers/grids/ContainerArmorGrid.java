package com.diamssword.greenresurgence.containers.grids;

import com.diamssword.greenresurgence.containers.player.grids.PlayerGrid;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerArmorGrid extends PlayerGrid {
	public static final ResourceLocation[] EMPTY_ARMOR_SLOT_TEXTURES = new ResourceLocation[]{
			InventoryMenu.EMPTY_ARMOR_SLOT_HELMET, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE, InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS
	};
	protected static final EquipmentSlot[] EQUIPMENT_SLOT_ORDER = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};


	public ContainerArmorGrid(String name, int width, int height) {
		super(name, width, height);
	}

	public ContainerArmorGrid(String name, Container inv, int width, int height) {
		super(name, inv, width, height, 0);
	}

	@Override
	public boolean isPlayerContainer() {
		return false;
	}

	@Override
	public boolean revert() {
		return false;
	}

	@Override
	public Slot createSlotFor(int slotIndex, int x, int y) {

		return new Slot(this.getInventory(), slotIndex, x, y) {
			@Override
			public int getMaxStackSize() {
				return 1;
			}

			@Override
			public boolean mayPlace(ItemStack stack) {
				return EQUIPMENT_SLOT_ORDER[slotIndex] == Mob.getEquipmentSlotForItem(stack);
			}

			@Override
			public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
				return Pair.of(InventoryMenu.BLOCK_ATLAS, EMPTY_ARMOR_SLOT_TEXTURES[slotIndex]);
			}
		};
	}
}