package com.diamssword.greenresurgence.systems.character.classes;

import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.systems.attributs.Attributes;
import com.diamssword.greenresurgence.utils.ColorUtils;
import com.google.gson.JsonObject;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ClasseSurvivant extends com.diamssword.characters.api.stats.StatsRole implements IClasseAdditionalTooltips {

	public ClasseSurvivant(String id, JsonObject data) {
		super(id, data);
	}


	@Override
	public void init() {
		addGlobalModifier(Attributes.MAX_SHIELD, (l) -> Attributes.modifier(Attributes.MAX_SHIELD, l * 0.005f, AttributeModifier.Operation.MULTIPLY_BASE, "fc982ba9-635a-46a2-9e54-5b919a280ea1"));
		addGlobalModifier(Attributes.ENERGY_RATE, (l) -> Attributes.modifier(Attributes.ENERGY_RATE, l * 0.005f, AttributeModifier.Operation.MULTIPLY_BASE, "8b00b183-ca21-4988-822b-6b0ee7d20607"));
		eventsRegister();
	}

	@Override
	public void onLevelChange(Player pl, int level) {
		super.onLevelChange(pl, level);
		if(level == 20)
			if(!pl.addItem(new ItemStack(MItems.REMOVABLE_LADDER)))
				pl.spawnAtLocation(MItems.REMOVABLE_LADDER);
	}

	@Override
	public void getTextForLevel(Player player, int palier, List<Component> lines) {
		if(palier == 0)
			lines.add(ColorUtils.whiteText("Allow you to crawl"));
	}

	private void eventsRegister() {
	}
}
