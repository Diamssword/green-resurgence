package com.diamssword.greenresurgence.items.equipment.upgrades;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.systems.equipement.*;
import com.diamssword.greenresurgence.systems.equipement.utils.MapEffectMaker;
import com.diamssword.greenresurgence.systems.equipement.utils.TooltipHelper;
import io.wispforest.owo.itemgroup.OwoItemSettings;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class EquipmentUpgradeItem extends Item implements IEquipmentUpgrade {
	protected final String[] allowed;
	protected final String slot;
	private final int durability;
	private final float weight;
	private Map<String, EffectLevel> effects = new HashMap<>();

	public EquipmentUpgradeItem(String allowed, String slot, float wheight) {
		this(new OwoItemSettings().maxCount(8).group(MItems.GROUP).tab(2), allowed, slot, -1, wheight);
	}

	public EquipmentUpgradeItem(String allowed, String slot, int durability, float wheight) {
		this(new OwoItemSettings().maxCount(8).group(MItems.GROUP).tab(2), allowed, slot, durability, wheight);
	}


	public EquipmentUpgradeItem(String allowed, String slot) {
		this(new OwoItemSettings().maxCount(8).group(MItems.GROUP).tab(2), allowed, slot, -1, 1);
	}


	public EquipmentUpgradeItem(OwoItemSettings settings, String allowed, String slot, int durability, float weight) {
		super(settings);
		this.allowed = allowed.split(",");
		this.slot = slot;
		this.durability = durability;
		this.weight = weight;
	}

	public EquipmentUpgradeItem setEffect(MapEffectMaker map) {
		this.effects = map.get();
		return this;
	}

	public EquipmentUpgradeItem setEffectMap(Map<String, EffectLevel> effects) {
		this.effects = effects;
		return this;
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		var lvls = getEffectsLevels();
		var ctx = new UpgradeActionContext(null, null, UpgradeActionContext.ItemContext.UPGRADE, false).setLevels(lvls);
		if(GreenResurgence.clientHelper.isShiftPressed())
			ctx.setShowExtra();
		tooltip.add(Component.translatable("equipment." + GreenResurgence.ID + ".upgrade.slot").withStyle(ChatFormatting.GRAY).append(Component.translatable("equipment.green_resurgence.gui." + slot).withStyle(ChatFormatting.LIGHT_PURPLE)));
		List<MutableComponent> tools = new ArrayList<>();
		for(String s : allowed) {
			var sp = s.split("/");
			if(sp[0].equals("*")) {
				tools.add(Component.translatable("item." + GreenResurgence.ID + ".equipments.tool_any"));
				break;
			} else if(sp.length > 1 && sp[1].equals("*")) {
				tools.add(Component.translatable("item." + GreenResurgence.ID + ".equipments." + sp[0] + "_any"));
			} else if(sp.length > 1)
				tools.add(Component.translatable("item." + GreenResurgence.ID + ".equipments." + sp[0] + "_" + sp[1]));
		}
		if(!tools.isEmpty()) {
			var t = Component.empty().withStyle(ChatFormatting.LIGHT_PURPLE);
			for(int i = 0; i < tools.size(); i++) {
				t = t.append(tools.get(i));
				if(i < tools.size() - 1)
					t = t.withStyle(ChatFormatting.LIGHT_PURPLE).append(Component.literal(", ").withStyle(ChatFormatting.GRAY));
			}

			tooltip.add(Component.translatable("equipment." + GreenResurgence.ID + ".upgrade.applied.to").withStyle(ChatFormatting.GRAY).append(t));
		}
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
		if(this.maxDurability() > 0) {
			tooltip.add(Component.translatable("equipment." + GreenResurgence.ID + ".tooltip.max_durability", this.maxDurability()).withStyle(ChatFormatting.GRAY));
			tooltip.add(Component.translatable("equipment." + GreenResurgence.ID + ".tooltip.damage_weight", this.damageWeight()).withStyle(ChatFormatting.GRAY));
		}
		if(!GreenResurgence.clientHelper.isShiftPressed()) {
			tooltip.add(Component.translatable("equipment." + GreenResurgence.ID + ".tooltip.press_shift").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
		}
	}

	@Override
	public boolean canBeDepleted() {
		return durability > -1;
	}

	public int maxDurability() {
		return durability;
	}

	@Override
	public Map<String, EffectLevel> getEffectsLevels() {
		return effects;
	}

	@Override
	public boolean canBeApplied(IEquipmentDef equipment, ItemStack stack) {
		for(String s : allowed) {
			var sp = s.split("/");
			if(sp[0].equals("*") || sp[0].equals(equipment.getEquipmentType())) {
				if(sp[1].equals("*") || sp[1].equals(equipment.getEquipmentSubtype())) return true;
			}
		}
		return false;
	}

	@Override
	public float damageWeight() {
		return this.weight;
	}

	@Override
	public String[] slots(IEquipmentDef equipment) {
		return new String[]{slot};
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return stack.getDamageValue() > 0;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return Math.round(13.0F - (float) stack.getDamageValue() * 13.0F / (float) this.durability);
	}

	@Override
	public int getBarColor(ItemStack stack) {
		float f = Math.max(0.0F, ((float) this.durability - (float) stack.getDamageValue()) / (float) this.durability);
		return Mth.hsvToRgb(f / 3.0F, 1.0F, 1.0F);
	}

}
