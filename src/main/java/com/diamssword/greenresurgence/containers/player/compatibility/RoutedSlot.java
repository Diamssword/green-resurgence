package com.diamssword.greenresurgence.containers.player.compatibility;

import com.diamssword.greenresurgence.containers.player.CustomPlayerInventory;
import net.minecraft.util.Tuple;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class RoutedSlot extends Slot {
	private final boolean isDisplay;
	private static final ItemStack DISPLAY = Items.RED_STAINED_GLASS_PANE.getDefaultInstance();

	public RoutedSlot(Container inventory, int index, int x, int y, boolean isDisplay) {
		super(inventory, index, x, y);
		this.isDisplay = isDisplay;
	}

	public static RoutedSlot createSlot(CustomPlayerInventory customInv, Container playerInv, Container overflow, int index, int x, int y) {
		var m = indexToInventoryIndex(customInv, overflow, index, playerInv.getContainerSize());
		return new RoutedSlot(m.getA(), m.getB(), x, y, m.getA() == overflow);
	}

	/**
	 * Map vanilla player slot to the different available inventories.
	 */
	public static Tuple<Container, Integer> indexToInventoryIndex(CustomPlayerInventory router, Container overflow, int index, int vanillaSize) {
		if(index < 9) {
			if(index < CustomPlayerInventory.getHotbarSlotCount(router.getPlayer()))
				return new Tuple<>(router.getHotBar(), index);
			return new Tuple<>(overflow, index);
		}
		if(router.getMain().getContainerSize() < vanillaSize - 9) {
			if(index - 9 < router.getMain().getContainerSize()) {
				return new Tuple<>(router.getMain(), index - 9);
			} else {
				var i = router.getMain().getContainerSize() + 9;
				var bp = router.getBackPack();
				if(bp != null && index - i < bp.getContainerSize()) {
					return new Tuple<>(bp, index - i);
				} else {
					if(bp != null)
						i += bp.getContainerSize();
					var st = router.getSatchelLeft();
					if(st != null && index - i < st.getContainerSize()) {
						return new Tuple<>(st, index - i);
					} else {
						if(st != null)
							i += st.getContainerSize();
						var st1 = router.getSatchelRight();
						if(st1 != null && index - i < st1.getContainerSize()) {
							return new Tuple<>(st1, index - i);
						} else {
							return new Tuple<>(overflow, index);
						}
					}
				}
			}
		} else
			return new Tuple<>(router.getMain(), index - 9);
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		return !isDisplay && super.mayPlace(stack);
	}

	@Override
	public void set(ItemStack stack) {
		if(!isDisplay)
			super.set(stack);
	}

	@Override
	public boolean mayPickup(Player playerEntity) {
		return !isDisplay && super.mayPickup(playerEntity);
	}


	public ItemStack getItem() {
		if(isDisplay)
			return DISPLAY;
		return super.getItem();
	}
}
