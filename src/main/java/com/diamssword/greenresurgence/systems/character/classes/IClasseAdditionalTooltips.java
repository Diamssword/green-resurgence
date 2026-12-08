package com.diamssword.greenresurgence.systems.character.classes;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public interface IClasseAdditionalTooltips {
	public void getTextForLevel(Player player, int palier, List<Component> lines);
}
