package com.diamssword.greenresurgence.items;

import com.diamssword.greenresurgence.items.helpers.SimpleGasItem;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class GasTankItem extends Item implements SimpleGasItem {
	private final int capacity;

	public GasTankItem(Properties settings, int capacity) {
		super(settings);
		this.capacity = capacity;
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		super.appendHoverText(stack, world, tooltip, context);
		tooltip.add(Component.literal("").append(getStoredGas(stack).getTranslation()).append(": " + getStoredGasAmount(stack) + "/" + getGasCapacity(stack)));
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return true;
	}

	@Override
	public int getBarWidth(ItemStack stack) {

		return (int) ((this.getStoredGasAmount(stack) / (float) this.getGasCapacity(stack)) * 13);
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return getStoredGas(stack).color();
	}

	@Override
	public long getGasCapacity(ItemStack stack) {
		return capacity;
	}
}
