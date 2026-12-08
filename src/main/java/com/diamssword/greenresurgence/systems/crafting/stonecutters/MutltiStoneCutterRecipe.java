package com.diamssword.greenresurgence.systems.crafting.stonecutters;

import com.diamssword.greenresurgence.systems.crafting.UniversalResource;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Player;

public class MutltiStoneCutterRecipe implements IStoneCutterTypeRecipe {
	private final IStoneCutterTypeRecipe[] subs;

	public MutltiStoneCutterRecipe(IStoneCutterTypeRecipe... subCutters) {
		this.subs = subCutters;
	}

	@Override
	public List<UniversalResource> getResultForInput(UniversalResource input, @Nullable Player player) {
		var res = new ArrayList<UniversalResource>();
		for(IStoneCutterTypeRecipe sub : subs) {
			res.addAll(sub.getResultForInput(input, player));
		}
		return res;
	}
}
