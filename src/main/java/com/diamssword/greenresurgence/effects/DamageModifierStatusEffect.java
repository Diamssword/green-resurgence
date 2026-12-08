package com.diamssword.greenresurgence.effects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class DamageModifierStatusEffect extends MobEffect {
	protected final double modifier;

	public DamageModifierStatusEffect(MobEffectCategory category, int color, double modifier) {
		super(category, color);
		this.modifier = modifier;
	}

	@Override
	public double getAttributeModifierValue(int amplifier, AttributeModifier modifier) {
		return this.modifier * (amplifier + 1);
	}
}
