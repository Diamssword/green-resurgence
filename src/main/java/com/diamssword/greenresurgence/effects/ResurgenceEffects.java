package com.diamssword.greenresurgence.effects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class ResurgenceEffects implements EffectRegistryContainer {

	public static OpeningStatutEffect HAMMER_OPENING = new OpeningStatutEffect(MobEffectCategory.HARMFUL, 0);
	public static final MobEffect PERCENT_STRENGTH = new DamageModifierStatusEffect(MobEffectCategory.BENEFICIAL, 16762624, 0.1).addAttributeModifier(Attributes.ATTACK_DAMAGE, "648D7064-6A60-4F59-8ABE-C2C23A6DD7A9", 0.0, AttributeModifier.Operation.MULTIPLY_BASE);
	public static BleedingStatutEffect BLEEDING = new BleedingStatutEffect(MobEffectCategory.HARMFUL, 0);
}
