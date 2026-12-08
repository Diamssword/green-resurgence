package com.diamssword.greenresurgence.systems.crafting.stonecutters;

import com.diamssword.greenresurgence.systems.crafting.UniversalResource;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.minecraft.world.entity.player.Player;

public interface IStoneCutterTypeRecipe {


	public List<UniversalResource> getResultForInput(UniversalResource input, @Nullable Player player);

	public default List<UniversalResource> getResultForInput(UniversalResource input) {
		return getResultForInput(input, null);
	}

}
