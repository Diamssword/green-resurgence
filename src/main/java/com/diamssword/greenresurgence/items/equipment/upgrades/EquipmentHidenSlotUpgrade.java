package com.diamssword.greenresurgence.items.equipment.upgrades;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.items.helpers.HiddenStorageHelper;
import com.diamssword.greenresurgence.systems.equipement.utils.IOnUpgradeBreak;
import com.diamssword.greenresurgence.systems.equipement.utils.TooltipHelper;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class EquipmentHidenSlotUpgrade extends EquipmentUpgradeItem implements IOnUpgradeBreak {
	private final HiddenStorageHelper storage;

	public EquipmentHidenSlotUpgrade(String allowed, String slot, int durability, float wheight, int slots) {
		super(allowed, slot, durability, wheight);

		this.storage = new HiddenStorageHelper(slots);
	}

	@Override
	public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction clickType, Player player) {
		if(this.storage.onStackClicked(stack, slot, clickType, player))
			return true;
		return super.overrideStackedOnOther(stack, slot, clickType, player);
	}

	@Override
	public void onUpgradeBreak(LivingEntity player, ItemStack toolStack, ItemStack upgradeStack) {
		var st = this.storage.getAsInventory(upgradeStack);
		for(int i = 0; i < st.getContainerSize(); i++) {
			var st1 = st.getItem(i);
			if(!st1.isEmpty())
				player.spawnAtLocation(st1);
		}

	}

	/*
		@Override
		public Optional<TooltipData> getTooltipData(ItemStack stack) {
			return Optional.of(this.storage.getTooltipData(stack));
		}
	*/
	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		super.appendHoverText(stack, world, tooltip, context);
		tooltip.add(TooltipHelper.tooltipEffectWithExtra("hidden_compartment", GreenResurgence.clientHelper.isShiftPressed(), null, this.storage.maxItems).withStyle(ChatFormatting.AQUA));
	}
}
