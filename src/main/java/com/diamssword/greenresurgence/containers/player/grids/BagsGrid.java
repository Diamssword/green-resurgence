package com.diamssword.greenresurgence.containers.player.grids;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.containers.player.CustomPlayerInventory;
import com.diamssword.greenresurgence.items.helpers.AbstractBackpackItem;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public class BagsGrid extends PlayerGrid {
	static final ResourceLocation[] SLOT_TEXTURES = new ResourceLocation[]{GreenResurgence.asRessource("item/bag_slot_indicator"), GreenResurgence.asRessource("item/satchel_l_slot_indicator"), GreenResurgence.asRessource("item/satchel_r_slot_indicator")};

	public final CustomPlayerInventory parent;

	public BagsGrid(String name, int width, int height) {
		super(name, width, height);
		parent = null;


	}

	public BagsGrid(CustomPlayerInventory parent, String name, Container inv, int width, int height) {
		super(name, inv, width, height, 0);
		this.parent = parent;
	}

	@Override
	public Slot createSlotFor(int slotIndex, int x, int y) {

		return new Slot(this.getInventory(), slotIndex, x, y) {
			@Override
			public void setByPlayer(ItemStack stack) {
				if(container instanceof CustomPlayerInventory.PlayerLinkedInventory pl) {
					if(!pl.player.level().isClientSide() && !pl.player.isSilent()) {
						pl.player.level().playSound(null, pl.player.getX(), pl.player.getY(), pl.player.getZ(), SoundEvents.ARMOR_EQUIP_GENERIC, pl.player.getSoundSource(), 1.0F, 1.0F);
					}
					super.setByPlayer(stack);
					if(parent != null) {
						parent.clearCache();
						if(!parent.getPlayer().level().isClientSide) {
							parent.InventoryScreenNeedRefresh = true;
						}
					}

				} else
					super.setByPlayer(stack);
			}

			@Override
			public int getMaxStackSize() {
				return 1;
			}

			@Override
			public boolean mayPlace(ItemStack stack) {
				if(stack.getItem() instanceof AbstractBackpackItem ab) {
					return (ab.slot == AbstractBackpackItem.PackSlot.Backpack && slotIndex == 0) || (ab.slot == AbstractBackpackItem.PackSlot.Satchel && slotIndex > 0);
				}
				return false;
			}

			@Override
			public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
				return Pair.of(InventoryMenu.BLOCK_ATLAS, SLOT_TEXTURES[slotIndex]);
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
		return item.getItem() instanceof AbstractBackpackItem ? 1000 : -10000;
	}
}