package com.diamssword.greenresurgence.items;

import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.items.helpers.DurabilityStorageHelper;
import com.diamssword.greenresurgence.systems.attributs.Attributes;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.fabricmc.fabric.api.item.v1.FabricItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import java.util.Optional;
import java.util.UUID;

public class GasMaskItem extends Item implements Equipable, FabricItem {

	public final DurabilityStorageHelper tank = new DurabilityStorageHelper(2, MItems.AIR_FILTER);
	private static final UUID uuid = UUID.fromString("6f96635f-d58c-4383-a06e-752821523c0b");
	private Multimap<Attribute, AttributeModifier> map;

	public GasMaskItem(Properties settings) {
		super(settings);
		ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
		builder.put(Attributes.CONTAMINATION_REDUCTION, new AttributeModifier(uuid, "Contamination modifier", 30f, AttributeModifier.Operation.ADDITION));
		map = builder.build();
	}

	@Override
	public EquipmentSlot getEquipmentSlot() {
		return EquipmentSlot.HEAD;
	}

	@Override
	public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction clickType, Player player) {
		if(tank.onStackClicked(stack, slot, clickType, player))
			return true;
		return super.overrideStackedOnOther(stack, slot, clickType, player);
	}

	@Override
	public Multimap<Attribute, AttributeModifier> getAttributeModifiers(ItemStack stack, EquipmentSlot slot) {
		return slot == EquipmentSlot.HEAD && isFiltering(stack) ? map : ImmutableMultimap.of();
	}

	public boolean isFiltering(ItemStack stack) {
		return tank.getDurabilityPercent(stack) > 0f;
	}

	@Override
	public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
		super.inventoryTick(stack, world, entity, slot, selected);
		if(slot == 3 && world instanceof ServerLevel sw) {
			if(world.getGameTime() % 80 == 0) {
				boolean flg = false;
				int i = 0;
				for(ItemStack st : entity.getArmorSlots()) {
					if(i == 3 && st == stack) {
						flg = true;
						break;
					}
					i++;
				}
				if(flg) {
					this.tank.tryConsumeDurability(stack, 2);
				}

			}
		}

	}

	@Override
	public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
		return Optional.of(this.tank.getTooltipData(stack));
	}

	@Override
	public boolean allowNbtUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
		return false;
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return true;
	}

	@Override
	public int getBarWidth(ItemStack stack) {

		return (int) (this.tank.getDurabilityPercent(stack) * 13);
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return 0x8f009da5;
	}

}
