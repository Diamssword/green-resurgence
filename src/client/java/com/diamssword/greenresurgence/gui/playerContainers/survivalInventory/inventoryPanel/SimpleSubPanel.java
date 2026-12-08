package com.diamssword.greenresurgence.gui.playerContainers.survivalInventory.inventoryPanel;

import com.diamssword.greenresurgence.GreenResurgence;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public abstract class SimpleSubPanel implements SubPanel {
	private final String name;
	private final String icon;
	private final String path;

	public SimpleSubPanel(String name, String icon, String path) {
		this.name = name;
		this.icon = icon;
		this.path = path;
	}

	@Override
	public String guiLocation() {
		return path;
	}

	@Override
	public MutableComponent guiName() {
		return Component.translatable(GreenResurgence.ID + ".gui.survival_inventory.panels.name." + name);
	}

	@Override
	public String guiIcon() {
		return icon;
	}

}
