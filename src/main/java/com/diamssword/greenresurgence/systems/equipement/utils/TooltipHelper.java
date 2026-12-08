package com.diamssword.greenresurgence.systems.equipement.utils;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.items.equipment.ICustomPoseWeapon;
import com.diamssword.greenresurgence.systems.equipement.AdvEquipmentSlot;
import com.diamssword.greenresurgence.systems.equipement.UpgradeActionContext;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;

public class TooltipHelper {
	public static void appendUpgradeHeader(Item item, AdvEquipmentSlot slot, UpgradeActionContext.ItemContext context, List<Component> tooltip) {

		if(context == UpgradeActionContext.ItemContext.UPGRADE) {
			tooltip.add(CommonComponents.EMPTY);
			tooltip.add(Component.translatable("equipment." + GreenResurgence.ID + ".tooltip.title.upgrade").withStyle(ChatFormatting.GRAY));
		} else if(slot == AdvEquipmentSlot.MAINHAND || slot == AdvEquipmentSlot.DISPLAY) {
			tooltip.add(Component.translatable("equipment." + GreenResurgence.ID + ".tooltip.equipment_type." + (item instanceof ICustomPoseWeapon cw && cw.shouldRemoveOffHand() ? "two_hand" : "dual_wield")).withStyle(ChatFormatting.GRAY));
			tooltip.add(CommonComponents.EMPTY);
		}
		if(context == UpgradeActionContext.ItemContext.BLUEPRINT) {
			tooltip.add(Component.translatable("equipment." + GreenResurgence.ID + ".tooltip.title.base_stats").withStyle(ChatFormatting.GRAY));
		}

	}

	public static List<Component> formatUpgradesList(List<Component> ls) {
		var res = new ArrayList<Component>();
		ls.forEach(l -> {
			res.add(Component.literal("  | ").append(l));
		});
		return res;
	}

	public static MutableComponent tooltipEffectWithExtra(String translate_base, boolean needExtra, Object basicExtra, Object... extraArgs) {
		var txt = Component.translatable("equipment." + GreenResurgence.ID + ".upgrade.tooltip." + translate_base, basicExtra);
		if(needExtra)
			txt = txt.append(Component.literal(": ").append(Component.translatable("equipment." + GreenResurgence.ID + ".upgrade.tooltip.extra." + translate_base, extraArgs)));
		return txt;
	}

	public static MutableComponent plusIfUpgrade(MutableComponent text, UpgradeActionContext.ItemContext ctx) {
		if(ctx == UpgradeActionContext.ItemContext.UPGRADE)
			return Component.literal("+").append(text);
		return text;
	}

	public static MutableComponent tooltipEffectWithExtra(MutableComponent text, Component extra, boolean needExtra) {
		if(needExtra)
			text = text.append(Component.literal(": ").append(extra));
		return text;
	}

	public static String formatlevel(float level) {
		BigDecimal bd = BigDecimal.valueOf(level)
				.setScale(2, RoundingMode.DOWN) // truncate to 2 decimals
				.stripTrailingZeros();          // remove .0 or .00
		return bd.toPlainString();
	}
}
