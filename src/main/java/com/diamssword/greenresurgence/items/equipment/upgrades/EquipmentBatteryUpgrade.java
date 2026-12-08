package com.diamssword.greenresurgence.items.equipment.upgrades;

import com.diamssword.greenresurgence.items.helpers.BatteryStorageHelper;
import com.diamssword.greenresurgence.items.helpers.ISimpleBatteryHolder;
import com.diamssword.greenresurgence.items.materials.BatteryTiers;
import com.diamssword.greenresurgence.systems.equipement.Equipments;
import java.util.Optional;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

public class EquipmentBatteryUpgrade extends EquipmentUpgradeItem implements ISimpleBatteryHolder {
	private final BatteryStorageHelper battery;

	public EquipmentBatteryUpgrade(String allowed, BatteryTiers min, BatteryTiers max, int slots) {
		super(allowed, Equipments.P_BATTERY, -1);

		this.battery = new BatteryStorageHelper(slots, min, max);
	}


	@Override
	public BatteryStorageHelper getBatteryStorage() {
		return battery;
	}

	public boolean isBarVisible(ItemStack stack) {
		return true;
	}

	@Override
	public int getBarWidth(ItemStack stack) {

		return (int) ((this.getStoredEnergy(stack) / (float) this.getEnergyCapacity(stack)) * 13);
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return 0xff53ccea;
	}

	@Override
	public ItemStack getDefaultInstance() {
		ItemStack stack = new ItemStack(this);
		setStoredEnergy(stack, this.getEnergyCapacity(stack));
		return stack;
	}

	@Override
	public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction clickType, Player player) {
		if(this.getBatteryStorage().onStackClicked(stack, slot, clickType, player))
			return true;
		return super.overrideStackedOnOther(stack, slot, clickType, player);
	}

	@Override
	public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
		return Optional.of(this.getBatteryStorage().getTooltipData(stack));
	}

}
