package com.diamssword.greenresurgence.items.helpers;

import com.diamssword.greenresurgence.containers.SlotedSimpleInventory;
import com.diamssword.greenresurgence.entities.BackpackEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public abstract class AbstractBackpackItem extends Item {
	public final PackSlot slot;

	public AbstractBackpackItem(PackSlot slot, Properties settings) {
		super(settings.stacksTo(1));
		this.slot = slot;
	}

	public enum PackSlot {
		Backpack,
		Satchel
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		var inv = getInventory(stack);
		if(!inv.isEmpty()) {
			tooltip.add(Component.translatable("gui.green_resurgence.generic.content").withStyle(ChatFormatting.LIGHT_PURPLE));
			for(int i = 0; i < 4; i++) {
				var st = inv.getItem(i);
				if(!st.isEmpty())
					tooltip.add(st.getHoverName());
			}
			tooltip.add(Component.literal("..."));

		} else
			tooltip.add(Component.translatable("gui.green_resurgence.generic.empty").withStyle(ChatFormatting.LIGHT_PURPLE));
	}

	public abstract String getGuiTexture();

	public abstract int inventoryWidth(ItemStack stack);

	public abstract int inventoryHeight(ItemStack stack);

	public int inventorySize(ItemStack stack) {
		return this.inventoryWidth(stack) * this.inventoryHeight(stack);
	}

	public IGridContainerRule getContainerRules() {
		return IGridContainerRule.DEFAULT;
	}

	public Container getInventory(ItemStack stack) {
		var inv = new SlotedSimpleInventory(inventorySize(stack));
		var tag = stack.getTag();
		if(tag != null && tag.contains("inventory"))
			inv.fromTag(tag.getList("inventory", Tag.TAG_COMPOUND));
		inv.addListener(in -> {
			var tag1 = stack.getOrCreateTag();
			tag1.put("inventory", inv.createTag());
		});
		return inv;
	}

	public boolean isInventoryEmpty(ItemStack stack) {
		if(stack.hasTag()) {
			var tag = stack.getTag();
			if(tag.contains("inventory")) {
				return getInventory(stack).isEmpty();
			}
		}
		return true;
	}

	public void bagSlotTick(ItemStack stack, Player entity, int slot) {

	}

	public boolean bagInventoryTick(ItemStack stack, Player player, int slot) {
		if(!player.level().isClientSide) {
			if(!player.isCreative() && !player.isSpectator() && !isInventoryEmpty(stack)) {
				BackpackEntity.dropItemBackpack(player, stack.copyAndClear());
				return false;
			}
		}
		return true;
	}

	public static interface IGridContainerRule {
		public static IGridContainerRule DEFAULT = new IGridContainerRule() {

			@Override
			public Slot createSlotFor(Container inventory, int index, int x, int y) {
				return new Slot(inventory, index, x, y);
			}

			@Override
			public int getQuickSlotPriority(ItemStack item) {
				return 1;
			}
		};

		public Slot createSlotFor(Container inventory, int index, int x, int y);

		public int getQuickSlotPriority(ItemStack item);
	}
}
