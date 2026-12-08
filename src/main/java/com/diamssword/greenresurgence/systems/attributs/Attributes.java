package com.diamssword.greenresurgence.systems.attributs;

import com.diamssword.greenresurgence.GreenResurgence;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

public class Attributes {

	public static final Map<ResourceLocation, Attribute> plAttributes = new HashMap<>();
	public static final Attribute MAX_SHIELD = register("max_shield", new RangedAttribute("attribute.name.green_resurgence.max_shield", 20, 0.0D, 1024.0D).setSyncable(true));
	public static final Attribute MAX_CONTAMINATION = register("max_contamination", new RangedAttribute("attribute.name.green_resurgence.max_contamination", 100, 1D, 1024.0D).setSyncable(true));
	public static final Attribute MAX_ENERGY = register("max_energy", new RangedAttribute("attribute.name.green_resurgence.max_energy", 300.0D, 0.0D, 1024.0D).setSyncable(true));
	public static final Attribute ENERGY_RATE = register("energy_rate", new RangedAttribute("attribute.name.green_resurgence.energy_rate", 0.5D, 0.0D, 100.0D).setSyncable(true));
	public static final Attribute CRAFT_SPEED = register("craft_speed", new RangedAttribute("attribute.name.green_resurgence.craft_speed", 1D, 0.1D, 1024.0D).setSyncable(true));
	public static final Attribute ALCOOL_RESISTANCE = register("alcool_resistance", new RangedAttribute("attribute.name.green_resurgence.alcool_resistance", 0D, -10D, 10.0D).setSyncable(true));
	public static final Attribute PLAYER_KNOCKBACK = register("player_knockback", new RangedAttribute("attribute.name.green_resurgence.player_knockback", 0D, 0D, 100.0D).setSyncable(true));
	public static final Attribute CONTAMINATION_REDUCTION = register("contamination_reduction", new RangedAttribute("attribute.name.green_resurgence.contamination_reduction", 0D, 0D, 100.0D).setSyncable(true));
	public static final Attribute FALL_DAMAGE_REDUCTION = register("fall_damage_reduction", new RangedAttribute("attribute.name.green_resurgence.fall_damage_reduction", 0D, 0D, 100.0D).setSyncable(true));
	public static final Attribute THREAT_MULTIPLIER = register("threat_multiplier", new RangedAttribute("attribute.name.green_resurgence.threat_multiplier", 0D, -10000D, 10000.0D).setSyncable(true));

	private static Attribute register(String id, Attribute attr) {
		plAttributes.put(GreenResurgence.asRessource(id), attr);
		return attr;
	}

	public static void init() {
		plAttributes.forEach((a, b) -> Registry.register(BuiltInRegistries.ATTRIBUTE, a, b));
	}

	public static AttributeModifier modifier(Attribute attribute, UUID id, float value, AttributeModifier.Operation operation) {

		return new AttributeModifier(id, GreenResurgence.ID + ".role_modifier." + attribute.getDescriptionId(), value, operation);
	}

	public static AttributeModifier modifier(Attribute attribute, float value, AttributeModifier.Operation operation, String uuid) {
		var r = UUID.fromString(uuid);

		return new AttributeModifier(r, GreenResurgence.ID + ".role_modifier." + attribute.getDescriptionId(), value, operation);
	}
}
