package com.diamssword.greenresurgence.systems.character.classes;

import com.diamssword.greenresurgence.systems.attributs.Attributes;
import com.google.gson.JsonObject;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class ClasseBrikoleur extends com.diamssword.characters.api.stats.StatsRole {

	public ClasseBrikoleur(String id, JsonObject data) {
		super(id, data);
	}


	@Override
	public void init() {

		addGlobalModifier(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, (l) -> Attributes.modifier(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, l * 0.0025f, AttributeModifier.Operation.MULTIPLY_BASE, "77d3223a-fc51-4e58-be07-a43778a856ba"));

	}

}
