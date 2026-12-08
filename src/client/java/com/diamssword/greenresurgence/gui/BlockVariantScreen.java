package com.diamssword.greenresurgence.gui;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.gui.components.ButtonInventoryComponent;
import com.diamssword.greenresurgence.items.BlockVariantItem;
import com.diamssword.greenresurgence.systems.crafting.UniversalResource;
import com.mojang.blaze3d.platform.InputConstants;
import io.wispforest.owo.ui.base.BaseUIModelScreen;
import io.wispforest.owo.ui.component.TextBoxComponent;
import io.wispforest.owo.ui.container.FlowLayout;
import org.lwjgl.glfw.GLFW;

import java.util.Comparator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class BlockVariantScreen extends MultiInvHandledScreen<BlockVariantItem.Container, FlowLayout> {
	private boolean onWindow = false;
	private BlockVariantItem parent;

	public BlockVariantScreen(BlockVariantItem.Container handler, Inventory inv, Component title) {
		super(handler, FlowLayout.class, BaseUIModelScreen.DataSource.asset(GreenResurgence.asRessource("block_variant")));
		for(ItemStack handItem : Minecraft.getInstance().player.getHandSlots()) {
			if(handItem.getItem() instanceof BlockVariantItem it) {
				this.parent = it;
				break;
			}
		}
	}


	@Override
	protected void build(FlowLayout rootComponent) {
		if(this.parent != null) {
			ButtonInventoryComponent<?> comp = rootComponent.childById(ButtonInventoryComponent.class, "main");
			if(comp instanceof ButtonInventoryComponent.SimpleResourceListComponent sr) {
				sr.setSupplier(() -> parent.getVariants().stream().map(UniversalResource::fromItem).toList());
				sr.onRecipePicked().subscribe((v, v1) -> onPick(v));
				sr.setSorter(sorter());
			}
			var search = rootComponent.childById(TextBoxComponent.class, "search");
			search.setHint(Component.translatable("gui." + GreenResurgence.ID + ".generic.search"));
			this.setFocused(search);
			comp.bindSearchField(search);
			comp.focusGained().subscribe(v -> {
				this.setFocused(search);
			});

		}
	}

	@Override
	protected void drawBackground(GuiGraphics ctx, float delta, int mouseY, int mouseX) {

	}

	private Comparator<UniversalResource> sorter() {

		return (o1, o2) -> {
			String[] wordsA = o1.getID().getPath().split("_");
			String[] wordsB = o2.getID().getPath().split("_");

			int maxLength = Math.max(wordsA.length, wordsB.length);
			for(int i = 0; i < maxLength; i++) {
				String wordA = i < wordsA.length ? wordsA[i] : "";
				String wordB = i < wordsB.length ? wordsB[i] : "";

				int cmp = wordA.compareTo(wordB);
				if(cmp != 0) return cmp;
			}
			return 0;
		};
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if(keyCode == 69) //desactive le 'e' qui ferme le gui
			return false;
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	private boolean onPick(UniversalResource re) {
		if((InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT) || InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT))) {
			int i = this.handler.getPlayerInventory().getFreeSlot();
			if(i > -1) {
				this.handler.getPlayerInventory().setItem(i, re.asItem().copyWithCount(64));
				this.minecraft.gameMode.handleCreativeModeItemAdd(re.asItem().copyWithCount(64), i);
			}

		} else {
			this.handler.setCarried(re.asItem());
		}
		onWindow = true;
		return true;
	}

	@Override
	protected void onMouseClick(Slot slot, int slotId, int button, ClickType actionType) {
		if(slot != null) {
			slotId = slot.index;
		}
		if(slotId > -1 && !this.handler.getCarried().isEmpty()) {
			var d = this.handler.getCarried();
			this.handler.setCarried(slot.getItem());
			this.minecraft.gameMode.handleCreativeModeItemAdd(d, slotId + 9);

		} else if(slotId > -1) {
			var d = slot.getItem();
			slot.setByPlayer(this.handler.getCarried());
			this.handler.setCarried(d);

		} else if(!onWindow) {
			super.onMouseClick(slot, slotId, button, actionType);
		}
		onWindow = false;
		//   this.client.interactionManager.clickSlot(((net.minecraft.screen.ScreenHandler)this.handler).syncId, slotId, button, actionType, this.client.player);
	}
}