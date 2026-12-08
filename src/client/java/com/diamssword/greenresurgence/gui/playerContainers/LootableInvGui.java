package com.diamssword.greenresurgence.gui.playerContainers;

import com.diamssword.greenresurgence.blockEntities.LootedBlockEntity;
import com.diamssword.greenresurgence.network.ClientGuiPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class LootableInvGui extends PlayerBasedGui<LootedBlockEntity.Container> {
	private LootedBlockEntity tile;

	public LootableInvGui(LootedBlockEntity.Container handler, Inventory inv, Component title) {
		super(handler, "survival/lootablegui");
		handler.onReady(v -> {
			tile = ClientGuiPacket.getTile(LootedBlockEntity.class, v.getPos());
			onReady();
		});
	}


	@Override
	protected void drawBackground(GuiGraphics var1, float var2, int var3, int var4) {

	}

	private void onReady() {

	}
}
