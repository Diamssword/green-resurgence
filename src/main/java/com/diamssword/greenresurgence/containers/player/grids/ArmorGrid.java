package com.diamssword.greenresurgence.containers.player.grids;

import com.diamssword.greenresurgence.containers.OffsetInventory;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public class ArmorGrid extends PlayerGrid {
	static final ResourceLocation[] EMPTY_ARMOR_SLOT_TEXTURES = new ResourceLocation[]{
			InventoryMenu.EMPTY_ARMOR_SLOT_HELMET, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE, InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS
	};
	private static final EquipmentSlot[] EQUIPMENT_SLOT_ORDER = new EquipmentSlot[]{
			EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD,
	};


	public ArmorGrid(String name, int width, int height) {
		super(name, width, height);
	}

	public ArmorGrid(String name, Container inv, int width, int height) {
		super(name, inv, width, height, 0);
	}

	@Override
	public boolean revert() {
		return !(this.getInventory() instanceof SimpleContainer);
	}

	@Override
	public Slot createSlotFor(int slotIndex, int x, int y) {

		return new Slot(this.getInventory(), slotIndex, x, y) {
			@Override
			public void setByPlayer(ItemStack stack) {
				Equipable equipment = Equipable.get(stack);
				if(container instanceof OffsetInventory pl1) {
					if(pl1.parent instanceof Inventory pl) {
						if(equipment != null) {
							pl.player.onEquipItem(EQUIPMENT_SLOT_ORDER[slotIndex], this.getItem(), stack);
						}
						super.setByPlayer(stack);
						pl.player.inventoryMenu.broadcastFullState();
					} else {super.setByPlayer(stack);}
				} else {super.setByPlayer(stack);}
			}

			@Override
			public int getMaxStackSize() {
				return 1;
			}

			@Override
			public boolean mayPlace(ItemStack stack) {
				var s = slotIndex;
				if(!revert()) {
					if(s == 1)
						s = 2;
					else if(s == 2)
						s = 1;
				}
				return EQUIPMENT_SLOT_ORDER[s] == Mob.getEquipmentSlotForItem(stack);
			}

			@Override
			public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
				return Pair.of(InventoryMenu.BLOCK_ATLAS, EMPTY_ARMOR_SLOT_TEXTURES[slotIndex]);
			}

			@Override
			public boolean mayPickup(Player playerEntity) {
				ItemStack itemStack = this.getItem();
				return (itemStack.isEmpty() || playerEntity.isCreative() || !EnchantmentHelper.hasBindingCurse(itemStack)) && super.mayPickup(playerEntity);
			}
		};
	}

	@Override
	public int getQuickSlotPriority(ItemStack item) {
		var a = Mob.getEquipmentSlotForItem(item);
		if(a == null) {return -1000;}
		return a.isArmor() ? 1000 : -1000;
	}
}