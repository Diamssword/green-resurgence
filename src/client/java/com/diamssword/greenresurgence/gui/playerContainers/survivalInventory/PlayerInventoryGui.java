package com.diamssword.greenresurgence.gui.playerContainers.survivalInventory;

import com.diamssword.greenresurgence.containers.player.CustomPlayerInventory;
import com.diamssword.greenresurgence.gui.playerContainers.PlayerBasedGui;
import io.wispforest.owo.ui.container.FlowLayout;
import io.wispforest.owo.ui.core.Insets;
import io.wispforest.owo.ui.core.Positioning;
import io.wispforest.owo.ui.core.Sizing;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class PlayerInventoryGui extends PlayerBasedGui<CustomPlayerInventory.VanillaPlayerInvMokup> {

	private final DynamicPanels panels = new DynamicPanels();

	public PlayerInventoryGui(CustomPlayerInventory.VanillaPlayerInvMokup handler, Inventory inv, Component title) {
		super(handler, "survival/player_stats", true);
		openSubPanelOnLoad = true;
	}

	@Override
	protected void build(FlowLayout rootComponent) {
		super.build(rootComponent);
		panels.init(rootComponent, this);
		rootComponent.child(panels.getControlPanel().positioning(Positioning.relative(0, 100)));

		var offHandFlow = rootComponent.childById(FlowLayout.class, "flowOffhand");
		var extraSLay = rootComponent.childById(FlowLayout.class, "extraSlotsLayout");
		if(extraSLay != null)
			extraSLay.padding().set(Insets.of(18, 0, 0, 2));

		if(offHandFlow != null) {
			offHandFlow.horizontalSizing(Sizing.fixed(48));
		}
	}

	@Override
	protected void updateLayout(FlowLayout rootComponent) {
		super.updateLayout(rootComponent);


	}

	@Override
	protected void handledScreenTick() {
		super.handledScreenTick();
		panels.tick();

	}

	@Override
	public void onClose() {
		super.onClose();
		this.panels.onClose();
	}

	@Override
	protected void drawBackground(GuiGraphics var1, float var2, int var3, int var4) {
	}
}
