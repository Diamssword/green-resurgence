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

public class ClasseAvantGarde extends com.diamssword.characters.api.stats.StatsRole implements IClasseAdditionalTooltips {

	public ClasseAvantGarde(String id, JsonObject data) {
		super(id, data);
	}


	@Override
	public void init() {
		addGlobalModifier(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, (l) -> Attributes.modifier(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, l * 0.005f, AttributeModifier.Operation.MULTIPLY_BASE, "e5fc7be2-963f-4f52-afc9-35b5c851c6d1"));
		eventsRegister();
	}

	@Override
	public void onLevelChange(Player pl, int level) {
		super.onLevelChange(pl, level);
		if(level == 20) {
			if(!pl.addItem(new ItemStack(MItems.REMOVABLE_LADDER)))
				pl.spawnAtLocation(MItems.REMOVABLE_LADDER);

		}
	}

	@Override
	public void getTextForLevel(Player player, int palier, List<Component> lines) {
		if(palier == 2)
			lines.add(ColorUtils.whiteText("Get a deployable rope"));
	}

	private void eventsRegister() {
	}
}
