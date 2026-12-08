package com.diamssword.greenresurgence.systems.character.classes;

import com.diamssword.greenresurgence.systems.attributs.Attributes;
import com.diamssword.greenresurgence.utils.ColorUtils;
import com.google.gson.JsonObject;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;

public class ClasseFermier extends com.diamssword.characters.api.stats.StatsRole implements IClasseAdditionalTooltips {

	public ClasseFermier(String id, JsonObject data) {
		super(id, data);
	}


	@Override
	public void init() {
		addGlobalModifier(Attributes.MAX_ENERGY, (l) -> Attributes.modifier(Attributes.MAX_ENERGY, l * 0.005f, AttributeModifier.Operation.MULTIPLY_TOTAL, "3953a788-8ca2-4f88-a40a-8114a875fd07"));
		eventsRegister();
	}

	private void eventsRegister() {
	}

	@Override
	public void getTextForLevel(Player player, int palier, List<Component> lines) {
		if(palier == 2)
			lines.add(ColorUtils.whiteText("No bad effects below 40% infection"));
	}
}
