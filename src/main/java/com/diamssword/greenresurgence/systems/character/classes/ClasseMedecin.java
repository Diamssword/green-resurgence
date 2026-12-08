package com.diamssword.greenresurgence.systems.character.classes;

import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.items.materials.Materials;
import com.diamssword.greenresurgence.utils.ColorUtils;
import com.google.gson.JsonObject;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ClasseMedecin extends com.diamssword.characters.api.stats.StatsRole implements IClasseAdditionalTooltips {

	public ClasseMedecin(String id, JsonObject data) {
		super(id, data);
	}


	@Override
	public void init() {
	}

	@Override
	public void onLevelChange(Player pl, int level) {
		super.onLevelChange(pl, level);
		if(level == 10)
			giveItems(pl, new ItemStack(MItems.SATCHEL), new ItemStack(Materials.medicine.get("paracetamol").asItem(), 5));
		if(level == 20)
			giveItems(pl, new ItemStack(MItems.SATCHEL), new ItemStack(Materials.medicine.get("paracetamol").asItem(), 10));
	}

	private void giveItems(Player playerEntity, ItemStack... stacks) {
		for(ItemStack stack : stacks) {
			if(!playerEntity.addItem(stack))
				playerEntity.drop(stack, true);
		}
	}

	@Override
	public void getTextForLevel(Player player, int palier, List<Component> lines) {
		if(palier == 0)
			lines.add(ColorUtils.whiteText("Get a satchel and 5 Dollypranes"));
		if(palier == 2)
			lines.add(ColorUtils.whiteText("Get a satchel and 10 Dollypranes"));
	}
}
