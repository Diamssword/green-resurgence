package com.diamssword.greenresurgence.containers.player.grids;

import com.diamssword.greenresurgence.containers.player.CustomPlayerInventory;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;

public class OffHandGrid extends PlayerGrid {
	public OffHandGrid(String name, Container inv, int width, int height) {
		super(name, inv, width, height);
	}

	public OffHandGrid(String name, int width, int height) {
		super(name, width, height);
	}

	public OffHandGrid(String name, Player playerEntity) {
		super(name, CustomPlayerInventory.getSurvivalInventory(playerEntity).getOffhand(), 1, 1);
	}

	public OffHandGrid(String name, Container inv, int width, int height, int index) {
		super(name, inv, width, height, index);
	}

	@Override
	public Slot createSlotFor(int index, int x, int y) {
		var i = index < 36 ? index : index - 36;
		return new Slot(this.getInventory(), index, x, y) {
			@Override
			public void setByPlayer(ItemStack stack) {
				Equipable equipment = Equipable.get(stack);
				if(container instanceof Inventory pl) {
					if(equipment != null) {
						pl.player.onEquipItem(EquipmentSlot.OFFHAND, this.getItem(), stack);
					}
					super.setByPlayer(stack);
					pl.player.inventoryMenu.broadcastFullState();

				} else
					super.setByPlayer(stack);
			}

			@Override
			public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
				return Pair.of(InventoryMenu.BLOCK_ATLAS, InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD);
			}
		};
	}

	@Override
	public int getQuickSlotPriority(ItemStack item) {
		return Mob.getEquipmentSlotForItem(item) == EquipmentSlot.OFFHAND ? 1000 : -100;
	}
}
