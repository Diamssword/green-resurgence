package com.diamssword.greenresurgence.gui.playerContainers;

import com.diamssword.greenresurgence.containers.GenericContainer;
import com.diamssword.greenresurgence.gui.components.InventoryComponent;
import io.wispforest.owo.ui.container.FlowLayout;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GenericContainerGui extends PlayerBasedGui<GenericContainer> {
	private final Component title;

	public GenericContainerGui(GenericContainer handler, Inventory inv, Component title) {
		super(handler, "survival/generic_container");
		this.title = title;

	}

	@Override
	protected void build(FlowLayout rootComponent) {
		super.build(rootComponent);
		var cont = rootComponent.childById(InventoryComponent.class, "container");
		if(cont != null) {
			cont.customName = title;
		}
	}

	@Override
	protected void drawBackground(GuiGraphics var1, float var2, int var3, int var4) {

	}
}
