package com.diamssword.greenresurgence.systems.character.classes;

import com.diamssword.greenresurgence.systems.attributs.Attributes;
import com.diamssword.greenresurgence.utils.ColorUtils;
import com.google.gson.JsonObject;
import com.jamieswhiteshirt.reachentityattributes.ReachEntityAttributes;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ClasseChasseur extends com.diamssword.characters.api.stats.StatsRole implements IClasseAdditionalTooltips {

	public ClasseChasseur(String id, JsonObject data) {
		super(id, data);
	}


	@Override
	public void init() {
		this.create(2, p -> {
			p.addModifier(ReachEntityAttributes.ATTACK_RANGE, Attributes.modifier(ReachEntityAttributes.ATTACK_RANGE, 1, AttributeModifier.Operation.ADDITION, "6dc3cf63-2bb9-4574-ae75-1d2272970ab6"));
			p.addModifier(ReachEntityAttributes.REACH, Attributes.modifier(ReachEntityAttributes.REACH, 1, AttributeModifier.Operation.ADDITION, "915ca5b0-ef94-4eef-bada-ecb381a390e5"));
		});
		eventsRegister();
	}

	@Override
	public void onLevelChange(Player pl, int level) {
		super.onLevelChange(pl, level);
		if(level == 10) {
			if(!pl.addItem(new ItemStack(Items.BOW)))
				pl.spawnAtLocation(Items.BOW);
			if(!pl.addItem(new ItemStack(Items.ARROW, 64)))
				pl.spawnAtLocation(Items.ARROW, 64);
		}
	}

	@Override
	public void getTextForLevel(Player player, int palier, List<Component> lines) {
		if(palier == 0)
			lines.add(ColorUtils.whiteText("Get a bow"));
	}

	private void eventsRegister() {
	}
}
