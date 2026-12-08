package com.diamssword.greenresurgence.systems.crafting;

import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

public interface IRessourceDisplay {
	public UniversalResource getDisplay(@Nullable Player player);
}
