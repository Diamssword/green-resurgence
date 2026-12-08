package com.diamssword.greenresurgence.items.equipment.upgrades;

import com.diamssword.greenresurgence.items.helpers.GasStorageHelper;
import com.diamssword.greenresurgence.items.helpers.ISimpleGasCanisterHolder;
import com.diamssword.greenresurgence.systems.equipement.Equipments;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

public class EquipmentGasSlotUpgrade extends EquipmentUpgradeItem implements ISimpleGasCanisterHolder {
	private final GasStorageHelper battery;

	public EquipmentGasSlotUpgrade(String allowed, int slots, ResourceLocation... allowedGas) {
		super(allowed, Equipments.P_GAS, -1);

		this.battery = new GasStorageHelper(slots, allowedGas);
	}


	@Override
	public GasStorageHelper getGasStorage() {
		return battery;
	}

	public boolean isBarVisible(ItemStack stack) {
		return true;
	}

	@Override
	public int getBarWidth(ItemStack stack) {

		return (int) ((this.getStoredGasAmount(stack) / (float) this.getGasCapacity(stack)) * 13);
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return getGasStorage().getMainGas(stack).color();
	}

	@Override
	public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction clickType, Player player) {
		if(this.getGasStorage().onStackClicked(stack, slot, clickType, player))
			return true;
		return super.overrideStackedOnOther(stack, slot, clickType, player);
	}

	@Override
	public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
		return Optional.of(this.getGasStorage().getTooltipData(stack));
	}

}
