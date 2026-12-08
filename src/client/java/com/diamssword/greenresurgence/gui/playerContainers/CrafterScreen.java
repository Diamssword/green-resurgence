package com.diamssword.greenresurgence.gui.playerContainers;

import com.diamssword.greenresurgence.blockEntities.CrafterBlockEntity;
import com.diamssword.greenresurgence.blocks.CrafterBlock;
import com.diamssword.greenresurgence.gui.components.ButtonInventoryComponent;
import com.diamssword.greenresurgence.gui.components.RecipDisplayComponent;
import com.diamssword.greenresurgence.network.ClientGuiPacket;
import com.diamssword.greenresurgence.systems.crafting.CraftExtraControl;
import com.diamssword.greenresurgence.systems.crafting.Recipes;
import com.diamssword.greenresurgence.systems.crafting.SimpleRecipe;
import io.wispforest.owo.ui.component.ButtonComponent;
import io.wispforest.owo.ui.component.TextBoxComponent;
import io.wispforest.owo.ui.container.FlowLayout;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class CrafterScreen extends PlayerBasedGui<CrafterBlock.ScreenHandler> {
	private CrafterBlockEntity tile = null;

	public CrafterScreen(CrafterBlock.ScreenHandler handler, Inventory inv, Component title) {
		super(handler, "survival/crafter");
	}

	@Override
	protected void build(FlowLayout rootComponent) {
		super.build(rootComponent);
		ButtonInventoryComponent<?> ls = rootComponent.childById(ButtonInventoryComponent.class, "list");
		var disp = rootComponent.childById(RecipDisplayComponent.class, "display");
		var searchB = rootComponent.childById(TextBoxComponent.class, "craftlist_search");
		if(searchB != null && ls != null) {
			searchB.setHint(Component.translatable("gui.green_resurgence.generic.search").withStyle(ChatFormatting.GRAY));
			ls.bindSearchField(searchB);
		}
		rootComponent.childById(ButtonComponent.class, "craft").onPress(v -> {
			var r = disp.getRecipe();
			if(r != null) {
				if(tile != null && (disp.getStatus() == null || disp.getStatus().canCraft))
					tile.tryCraft(r.getId(), new CraftExtraControl(Screen.hasShiftDown(), Screen.hasControlDown()), this.minecraft.player);
			}
		});
		if(ls != null)
			ls.onRecipePicked().subscribe((v, a) -> {
				if(v instanceof SimpleRecipe r) {
					if(disp != null) {
						disp.setRecipe(r);
						if(tile != null)
							tile.requestStatus(r.getId(), this.minecraft.player, disp::setCraftingStatus);
					}
				}
				return true;
			});
		this.handler.onReady(un -> {
			tile = ClientGuiPacket.getTile(CrafterBlockEntity.class, handler.getPos());
			if(tile != null && ls != null) {
				ls.setCollection(tile.getCollection());
				Recipes.get(ls.collectionID).ifPresent(v -> {
					var ls1 = v.getRecipes(this.minecraft.player);
					if(!ls1.isEmpty()) {
						var r = ls1.get(0);
						disp.setRecipe(r);
						if(tile != null)
							tile.requestStatus(r.getId(), this.minecraft.player, disp::setCraftingStatus);
					}
				});
			}
		});
	}


	@Override
	protected void drawBackground(GuiGraphics ctx, float delta, int mouseY, int mouseX) {

	}

}