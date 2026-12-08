package com.diamssword.greenresurgence.items.equipment;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.systems.equipement.*;
import com.diamssword.greenresurgence.systems.equipement.utils.TooltipHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class EquipmentBlueprintItem extends Item implements IEquipmentBlueprint {
	private final String subtype;
	private final String type;

	public EquipmentBlueprintItem(String bpType, String bpSubtype, Properties settings) {
		super(settings);
		this.type = bpType;
		this.subtype = bpSubtype;
	}

	@Override
	public String getEquipmentType() {
		return type;
	}

	@Override
	public String getEquipmentSubtype() {
		return subtype;
	}

	@Override
	public Component getName(ItemStack stack) {
		return Component.translatable("item." + GreenResurgence.ID + ".equipments.blueprint").append(Component.literal(" (")).append(Component.translatable("item." + GreenResurgence.ID + ".equipments." + type + "_" + subtype)).append(Component.literal(")"));
	}

	protected void tooltip(ItemStack stack, @Nullable Level world, List<Component> tooltip, EquipmentTool equipment) {

		var lvls = equipment.getBaseUpgrades();
		var ctx = new UpgradeActionContext(null, null, UpgradeActionContext.ItemContext.BLUEPRINT, false).setLevels(lvls);
		if(GreenResurgence.clientHelper.isShiftPressed())
			ctx.setShowExtra();
		//for(AdvEquipmentSlot value : AdvEquipmentSlot.values()) {
		List<Component> subList = new ArrayList<>();
		lvls.forEach((k, v) -> {
			var eff = EquipmentEffects.get(k);

			eff.ifPresent(p -> {
				p.addTooltips(ctx, AdvEquipmentSlot.DISPLAY, subList);
			});
		});
		if(!subList.isEmpty()) {
			TooltipHelper.appendUpgradeHeader(this, AdvEquipmentSlot.DISPLAY, ctx.context, tooltip);
			tooltip.addAll(TooltipHelper.formatUpgradesList(subList));
		}
		//}
		if(!GreenResurgence.clientHelper.isShiftPressed()) {
			tooltip.add(Component.translatable("equipment." + GreenResurgence.ID + ".tooltip.press_shift").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
		}

	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		Equipments.getEquipment(getEquipmentType(), getEquipmentSubtype()).ifPresent(c -> {
			if(c.getEquipmentItem() instanceof EquipmentTool eq)
				tooltip(stack, world, tooltip, eq);
		});

	}

}
