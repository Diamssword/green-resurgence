package com.diamssword.greenresurgence.gui.playerContainers;

import net.minecraft.world.SimpleContainer;
import net.minecraft.client.gui.screens.Screen;

import net.minecraft.client.Minecraft;

import com.diamssword.greenresurgence.blockEntities.StoneCutterBlockEntity;
import com.diamssword.greenresurgence.gui.components.ButtonInventoryComponent;
import com.diamssword.greenresurgence.network.ClientGuiPacket;
import com.diamssword.greenresurgence.systems.crafting.ComposedIdentifier;
import com.diamssword.greenresurgence.systems.crafting.CraftExtraControl;
import com.diamssword.greenresurgence.systems.crafting.UniversalResource;
import com.diamssword.greenresurgence.systems.crafting.stonecutters.IStoneCutterTypeRecipe;
import io.wispforest.owo.ui.component.TextBoxComponent;
import io.wispforest.owo.ui.container.FlowLayout;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;

public class StoneCutterScreen extends PlayerBasedGui<StoneCutterBlockEntity.ScreenHandler> {
	private StoneCutterBlockEntity tile = null;
	private IStoneCutterTypeRecipe cutter;
	private ButtonInventoryComponent.StoneCutterListComponent display;

	public StoneCutterScreen(StoneCutterBlockEntity.ScreenHandler handler, Inventory inv, Component title) {
		super(handler, "survival/stonecutter");
	}

	@Override
	protected void build(FlowLayout rootComponent) {
		super.build(rootComponent);
		display = rootComponent.childById(ButtonInventoryComponent.StoneCutterListComponent.class, "list");
		var searchB = rootComponent.childById(TextBoxComponent.class, "craftlist_search");
		if(searchB != null && display != null) {
			searchB.setHint(Component.translatable("gui.green_resurgence.generic.search").withStyle(ChatFormatting.GRAY));
			display.bindSearchField(searchB);
		}

		if(display != null)
			display.onRecipePicked().subscribe((v, a) -> {
				if(tile != null)
					tile.tryCraft(new ComposedIdentifier(tile.getCollection(), v.getID().toString()), new CraftExtraControl(Screen.hasShiftDown(), Screen.hasControlDown()), Minecraft.getInstance().player);
				return true;
			});
		this.handler.onReady(un -> {
			tile = ClientGuiPacket.getTile(StoneCutterBlockEntity.class, handler.getPos());
			if(tile != null && display != null) {
				display.setCollection(tile.getCollection());
				if(handler.getInventory("slot").getInventory() instanceof SimpleContainer inv) {
					this.inputListener(inv);
					inv.addListener(this::inputListener);
				}


			}
		});
	}

	private void inputListener(Container inv) {
		display.setInput(UniversalResource.fromItem(inv.getItem(0)));
	}

	@Override
	public void onClose() {
		super.onClose();
		if(tile != null)
			tile.getSlot().removeListener(this::inputListener);
	}

	@Override
	protected void drawBackground(GuiGraphics ctx, float delta, int mouseY, int mouseX) {

	}

}