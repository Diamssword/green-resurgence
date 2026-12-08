package com.diamssword.greenresurgence.systems.equipement.effects;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.systems.equipement.*;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;

import static net.minecraft.world.item.ItemStack.ATTRIBUTE_MODIFIER_FORMAT;

public class ArmorEffectUpgrade implements IEquipmentEffect {

	public static final String ARMOR_TOUGHNESS = "armor_toughness";
	private static final EnumMap<AdvEquipmentSlot, UUID> MODIFIERS = Util.make(new EnumMap<>(AdvEquipmentSlot.class), uuidMap -> {
		uuidMap.put(AdvEquipmentSlot.FEET, UUID.fromString("845DB27C-C624-495F-8C9F-6020A9A58B6B"));
		uuidMap.put(AdvEquipmentSlot.LEGS, UUID.fromString("D8499B04-0E66-4726-AB29-64469D734E0D"));
		uuidMap.put(AdvEquipmentSlot.CHEST, UUID.fromString("9F3D476D-C118-4544-8365-64846904B48E"));
		uuidMap.put(AdvEquipmentSlot.HEAD, UUID.fromString("2AD3F246-FEE1-4E67-B886-69FD380BB150"));
	});

	@Override
	public void getAttributeModifiers(Multimap<Attribute, AttributeModifier> map, AdvEquipmentSlot slot, UpgradeActionContext ctx) {

		if(ctx.getWeapon().getItem() instanceof Equipable eq) {
			if(slot == AdvEquipmentSlot.fromVanilla(eq.getEquipmentSlot())) {
				var uuid = MODIFIERS.get(slot);
				var eff = ctx.getLevel(EquipmentEffects.ARMOR);
				if(eff.getLevel() != 0)
					map.put(Attributes.ARMOR, new AttributeModifier(uuid, "Armor modifier", eff.getLevel() * getArmorPieceModifier(slot), AttributeModifier.Operation.ADDITION));
				if(eff.getLevel(ARMOR_TOUGHNESS) != 0)
					map.put(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(uuid, "Armor Toughness modifier", eff.getLevel(ARMOR_TOUGHNESS), AttributeModifier.Operation.ADDITION));
			}
		} else if(ctx.context == UpgradeActionContext.ItemContext.UPGRADE && slot == AdvEquipmentSlot.DISPLAY) {
			var uuid = MODIFIERS.get(AdvEquipmentSlot.FEET);
			var eff = ctx.getLevel(EquipmentEffects.ARMOR);
			if(eff.getLevel() != 0)
				map.put(Attributes.ARMOR, new AttributeModifier(uuid, "Armor modifier", eff.getLevel() * getArmorPieceModifier(AdvEquipmentSlot.FEET), AttributeModifier.Operation.ADDITION));
			if(eff.getLevel(ARMOR_TOUGHNESS) != 0)
				map.put(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(uuid, "Armor Toughness modifier", eff.getLevel(ARMOR_TOUGHNESS), AttributeModifier.Operation.ADDITION));
		}

	}

	public float getArmorPieceModifier(AdvEquipmentSlot slot) {
		return switch(slot) {
			case FEET, LEGS -> 1f;
			case HEAD -> 2f;
			case CHEST -> 3;
			default -> 0f;
		};
	}

	@Override
	public void onInteraction(UpgradeActionContext ctx, AdvEquipmentSlot slot, IEquipmentUpgrade.InteractType interaction) {

	}

	@Override
	public void addTooltips(UpgradeActionContext ctx, AdvEquipmentSlot slot, List<Component> tooltip) {
		if(ctx.getWeapon().getItem() instanceof Equipable eq) {
			if(slot == AdvEquipmentSlot.fromVanilla(eq.getEquipmentSlot())) {
				makeTooltip(ctx, slot, tooltip);
			}
		} else if(ctx.context == UpgradeActionContext.ItemContext.UPGRADE) {

			makeTooltip(ctx, slot, tooltip);
		}
	}

	private void makeTooltip(UpgradeActionContext ctx, AdvEquipmentSlot slot, List<Component> tooltip) {

		Multimap<Attribute, AttributeModifier> map = ArrayListMultimap.create();
		getAttributeModifiers(map, slot, ctx);
		if(!map.isEmpty()) {

			for(Map.Entry<Attribute, AttributeModifier> entry : map.entries()) {
				AttributeModifier entityAttributeModifier = (AttributeModifier) entry.getValue();
				double d = entityAttributeModifier.getAmount();
				double e;
				Player player = GreenResurgence.clientHelper.getPlayer();
				var bl = false;
				if(player != null && ctx.context != UpgradeActionContext.ItemContext.UPGRADE) {
					if(entry.getKey() == Attributes.ATTACK_DAMAGE) {
						d += player.getAttributeBaseValue(Attributes.ATTACK_DAMAGE);
						bl = true;
					} else if(entry.getKey() == Attributes.ATTACK_SPEED) {
						d += player.getAttributeBaseValue(Attributes.ATTACK_SPEED);
						bl = true;
					}
					if(bl)
						tooltip.add(Component.translatable("attribute.modifier.equals." + entityAttributeModifier.getOperation().toValue(), ATTRIBUTE_MODIFIER_FORMAT.format(d), Component.translatable((entry.getKey()).getDescriptionId())).withStyle(ChatFormatting.DARK_GREEN));
				}
				if(!bl) {
					if(entityAttributeModifier.getOperation() == AttributeModifier.Operation.MULTIPLY_BASE
							|| entityAttributeModifier.getOperation() == AttributeModifier.Operation.MULTIPLY_TOTAL) {
						e = d * 100.0;
					} else if(entry.getKey().equals(Attributes.KNOCKBACK_RESISTANCE)) {
						e = d * 10.0;
					} else {
						e = d;
					}
					if(d > 0.0) {
						tooltip.add(
								Component.translatable(
												"attribute.modifier.plus." + entityAttributeModifier.getOperation().toValue(),
												ATTRIBUTE_MODIFIER_FORMAT.format(e),
												Component.translatable(((Attribute) entry.getKey()).getDescriptionId())
										)
										.withStyle(ChatFormatting.BLUE)
						);
					} else if(d < 0.0) {
						e *= -1.0;
						tooltip.add(
								Component.translatable(
												"attribute.modifier.take." + entityAttributeModifier.getOperation().toValue(),
												ATTRIBUTE_MODIFIER_FORMAT.format(e),
												Component.translatable(((Attribute) entry.getKey()).getDescriptionId())
										)
										.withStyle(ChatFormatting.RED)
						);
					}
				}
			}
		}
	}
}
