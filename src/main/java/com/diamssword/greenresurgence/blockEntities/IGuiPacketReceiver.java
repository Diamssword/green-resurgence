package com.diamssword.greenresurgence.blockEntities;

import com.diamssword.greenresurgence.network.GuiPackets;
import net.minecraft.world.entity.player.Player;

public interface IGuiPacketReceiver {
	public void receiveGuiPacket(Player player, GuiPackets.GuiTileValue msg);
}
