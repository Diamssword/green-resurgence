package com.diamssword.greenresurgence.containers.player.grids;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.containers.grids.GridContainer;
import com.diamssword.greenresurgence.items.helpers.AbstractBackpackItem;
import com.diamssword.greenresurgence.systems.Components;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;

public class PlayerGrid extends GridContainer {
	AbstractBackpackItem.IGridContainerRule rules;

	public PlayerGrid(String name, Container inv, int width, int height) {
		super(name, inv, width, height);
	}

	public PlayerGrid setRules(AbstractBackpackItem.IGridContainerRule rules) {
		this.rules = rules;
		return this;
	}

	public PlayerGrid(String name, int width, int height) {
		super(name, width, height);
	}

	public static PlayerGrid unserializeWithRules(String name, int width, int height) {
		var grid = new PlayerGrid(name, width, height);
		if(GreenResurgence.clientHelper.isClient()) {
			int slot = switch(name) {
				case "backpack" -> 0;
				case "satchelLeft" -> 1;
				case "satchelRight" -> 2;
				default -> -1;
			};
			if(slot > -1) {
				var g1 = Components.PLAYER_INVENTORY.get(GreenResurgence.clientHelper.getPlayer());
				if(g1.getBag(slot).getItem() instanceof AbstractBackpackItem bi) {
					grid.setRules(bi.getContainerRules());
				}
			}
		}
		return grid;
	}

	@Override
	public Slot createSlotFor(int index, int x, int y) {
		if(rules != null)
			return rules.createSlotFor(getInventory(), index, x, y);
		return new Slot(getInventory(), index, x, y) {
			@Override
			public void setByPlayer(ItemStack stack) {
				this.set(stack);
				if(container instanceof Inventory pl) {pl.player.inventoryMenu.broadcastFullState();}
			}
		};
	}

	public PlayerGrid(String name, Container inv, int width, int height, int index) {
		super(name, inv, width, height, index);
	}

	@Override
	public boolean isPlayerContainer() {
		return true;
	}

	@Override
	public int getQuickSlotPriority(ItemStack item) {
		if(rules != null)
			return rules.getQuickSlotPriority(item);
		if(this.getName().equals("hotbar")) {
			var eq = Equipable.get(item);
			if((eq != null && (eq.getEquipmentSlot() == EquipmentSlot.MAINHAND || eq.getEquipmentSlot() == EquipmentSlot.OFFHAND)) || item.getItem() instanceof TieredItem) {return 10;} else {return 3;}
		} else if(this.getName().equals("player")) {return 2;}
		return 1;
		//return super.getQuickSlotPriority(item);
	}
}