package com.diamssword.greenresurgence.gui.playerContainers;

import com.diamssword.greenresurgence.blockEntities.GenericStorageBlockEntity;
import com.diamssword.greenresurgence.blocks.BaseStorageBlock;
import com.diamssword.greenresurgence.gui.components.InventoryComponent;
import com.diamssword.greenresurgence.network.ClientGuiPacket;
import io.wispforest.owo.ui.container.FlowLayout;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class FactionChestGui extends PlayerBasedGui<BaseStorageBlock.ScreenHandler> {
	private GenericStorageBlockEntity tile;

	public FactionChestGui(BaseStorageBlock.ScreenHandler handler, Inventory inv, Component title) {
		super(handler, "survival/faction_chest");
		handler.onReady(v -> {
			tile = ClientGuiPacket.getTile(GenericStorageBlockEntity.class, v.getPos());
		});
	}


	@Override
	protected void build(FlowLayout rootComponent) {
		super.build(rootComponent);
		var inv = rootComponent.childById(InventoryComponent.class, "storage");
		//inv.setSize(this.handler.getInventory("storage").getWidth(),this.handler.getInventory("storage").getHeight());
	}

	@Override
	protected void drawBackground(GuiGraphics var1, float var2, int var3, int var4) {

	}
}
