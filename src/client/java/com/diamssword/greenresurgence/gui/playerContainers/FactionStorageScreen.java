package com.diamssword.greenresurgence.gui.playerContainers;

import com.diamssword.greenresurgence.gui.MultiInvHandledScreen;
import com.diamssword.greenresurgence.gui.RessourceGuiHelper;
import com.diamssword.greenresurgence.gui.components.InventoryComponent;
import com.diamssword.greenresurgence.gui.components.InventorySearchableComponent;
import com.diamssword.greenresurgence.systems.crafting.UniversalResource;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.FactionTerrainStorage;
import com.mojang.datafixers.util.Pair;
import io.wispforest.owo.ui.base.BaseParentComponent;
import io.wispforest.owo.ui.container.FlowLayout;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class FactionStorageScreen extends PlayerBasedGui<FactionTerrainStorage.ScreenHandler> {

	public FactionStorageScreen(FactionTerrainStorage.ScreenHandler handler, Inventory inv, Component title) {
		super(handler, "survival/faction_global_storage");

	}

	private static InventorySearchableComponent storage;

	@Override
	protected void findInvComps(BaseParentComponent root) {
		root.children().forEach(c -> {
			if(c instanceof InventoryComponent par) {
				invsComps.put(par.inventoryId, par);
				var inv = this.handler.getInventory(par.inventoryId);
				if(inv != null)
					par.setSize(inv.getWidth(), inv.getHeight());
				else
					par.hidden(true);
			} else if(c instanceof InventorySearchableComponent par) {
				storage = par;
				var inv = this.handler.getInventory(par.inventoryId);
				if(inv != null) {
					par.setSize(6, 6);
					par.setInventory(this.handler.getSlotForInventory(par.inventoryId));
					this.handler.onSlotAdded(() -> {
						par.setInventory(this.handler.getSlotForInventory(par.inventoryId));
					});

				}
			} else if(c instanceof BaseParentComponent c1)
				findInvComps(c1);
		});
	}

	@Override
	protected void updateLayout(FlowLayout rootComponent) {
		super.updateLayout(rootComponent);
		var lay = rootComponent.childById(FlowLayout.class, "storage_parent");
		if(lay != null) {
			var row = (lay.width() / 20) - 2;
			storage.setSize(row, 6);
		}
	}

	@Override
	protected void onBuilt(FlowLayout rootComponent) {
		super.onBuilt(rootComponent);

	}

	protected void drawSlotList(List<Slot> slots, String id, GuiGraphics context, int mouseX, int mouseY) {
		for(Slot slot : slots) {

			if(slot.isActive()) {

				this.drawSlot(context, slot, id);
			}
			if(!this.isPointOverSlot(slot, mouseX, mouseY) || !slot.isActive()) continue;
			this.focusedSlot = slot;
			var pos = getSlotPosition(slot, id);
			if(!this.focusedSlot.isHighlightable()) continue;
			MultiInvHandledScreen.drawSlotHighlight(context, pos.getFirst(), pos.getSecond(), 0);
		}
	}

	@Override
	protected void drawSlots(GuiGraphics context, int mouseX, int mouseY, float delta) {
		for(String id : invsComps.keySet()) {
			drawSlotList(this.handler.getSlotForInventory(id), id, context, mouseX, mouseY);
		}
		drawSlotList(storage.getDisplayedSlots(), "storage", context, mouseX, mouseY);
	}

	@Override
	public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);

	}

	@Override
	protected boolean isClickOutsideBounds(double mouseX, double mouseY, int left, int top, int button) {
		if(storage != null) {
			if(storage.isInBoundingBox(mouseX, mouseY))
				return false;
		}
		return super.isClickOutsideBounds(mouseX, mouseY, left, top, button);
	}

	@Override
	protected Slot getSlotAt(double x, double y) {
		if(storage != null) {

			for(Slot slot : storage.getDisplayedSlots()) {
				if(this.isPointOverSlot(slot, x, y)) {
					return slot;
				}


			}

		}
		for(int i = 0; i < this.handler.slots.size(); ++i) {
			Slot slot = this.handler.slots.get(i);
			if(!this.isPointOverSlot(slot, x, y) || !slot.isActive()) continue;
			return slot;
		}

		return null;
	}

	@Override
	protected void onMouseClick(Slot slot, int slotId, int button, ClickType actionType) {

		if(slot != null) {
			slotId = slot.index;
		}
		if(slot instanceof InventorySearchableComponent.FalseSlot) {
			if(this.handler.getCarried().isEmpty())
				return;
			slotId = this.handler.getSlotForInventory("storage").get(0).index;
		}
		this.minecraft.gameMode.handleInventoryMouseClick(this.handler.containerId, slotId, button, actionType, this.minecraft.player);
	}

	@Override
	protected boolean isPointOverSlot(Slot slot, double pointX, double pointY) {
		String id = this.handler.getInventoryForSlot(slot);
		if(id == null)
			id = "storage";
		var pos = getSlotPosition(slot, id);
		return this.isPointWithinBounds(pos.getFirst(), pos.getSecond(), 16, 16, pointX, pointY);

	}

	@Override
	public Pair<Integer, Integer> getSlotPosition(Slot s, String inventory) {
		if("storage".equals(inventory) && storage != null) {
			List<Slot> slots = storage.getDisplayedSlots();
			var i = slots.indexOf(s);
			if(i >= 0)
				return new Pair<>(((i % storage.getSlotsSize().getA()) * 18) + storage.x() - this.x, ((i / storage.getSlotsSize().getA()) * 18) + storage.y() - this.y + 20);
			return new Pair<>(0, 0);
		} else
			return super.getSlotPosition(s, inventory);
	}

	@Override
	protected void build(FlowLayout rootComponent) {
		super.build(rootComponent);
	}

	@Override
	protected void drawBackground(GuiGraphics ctx, float delta, int mouseY, int mouseX) {
		//if(window!=null)
		//   onWindow= this.window.isInBoundingBox(mouseX,mouseY);
	}

	@Override
	protected void drawSlot(GuiGraphics context, Slot slot, String inventory) {
		Pair pair;
		var pos = getSlotPosition(slot, inventory);
		ItemStack itemStack = slot.getItem();
		boolean bl = false;
		boolean bl2 = slot == this.touchDragSlotStart && !this.touchDragStack.isEmpty() && !this.touchIsRightClickDrag;
		ItemStack itemStack2 = this.handler.getCarried();
		String string = null;
		if(slot == this.touchDragSlotStart && !this.touchDragStack.isEmpty() && this.touchIsRightClickDrag && !itemStack.isEmpty()) {
			itemStack = itemStack.copyWithCount(itemStack.getCount() / 2);
		} else if(this.cursorDragging && this.cursorDragSlots.contains(slot) && !itemStack2.isEmpty()) {
			if(this.cursorDragSlots.size() == 1) {
				return;
			}
			if(AbstractContainerMenu.canItemQuickReplace(slot, itemStack2, true) && this.handler.canTakeItemForPickAll(itemStack2, slot)) {
				bl = true;
				int k = Math.min(itemStack2.getMaxStackSize(), slot.getMaxStackSize(itemStack2));
				int l = slot.getItem().isEmpty() ? 0 : slot.getItem().getCount();
				int m = AbstractContainerMenu.getQuickCraftPlaceCount(this.cursorDragSlots, this.heldButtonType, itemStack2) + l;
				if(m > k) {
					m = k;
					string = ChatFormatting.YELLOW.toString() + k;
				}
				itemStack = itemStack2.copyWithCount(m);
			} else {
				this.cursorDragSlots.remove(slot);
				this.calculateOffset();
			}
		}
		context.pose().pushPose();
		context.pose().translate(0.0f, 0.0f, 100.0f);
		if(itemStack.isEmpty() && slot.isActive() && (pair = slot.getNoItemIcon()) != null) {
			TextureAtlasSprite sprite = this.minecraft.getTextureAtlas((ResourceLocation) pair.getFirst()).apply((ResourceLocation) pair.getSecond());
			context.blit(pos.getFirst(), pos.getSecond(), 0, 16, 16, sprite);
			bl2 = true;
		}
		if(!bl2) {
			if(bl) {
				context.fill(pos.getFirst(), pos.getSecond(), pos.getFirst() + 16, pos.getSecond() + 16, -2130706433);
			}
			context.renderItem(itemStack, pos.getFirst(), pos.getSecond(), pos.getFirst() + pos.getSecond() * this.backgroundWidth);
			if(string != null)
				context.renderItemDecorations(this.font, itemStack, pos.getFirst(), pos.getSecond(), string);
			else if(!itemStack.isEmpty() && itemStack.getCount() > 1)
				RessourceGuiHelper.drawRessourceExtra(context, UniversalResource.fromItemOpti(itemStack), pos.getFirst(), pos.getSecond(), 0, 16777215);
		}
		context.pose().popPose();
	}

	public void drawItemInSlot(GuiGraphics ctx, ItemStack stack, int x, int y, @Nullable String countOverride) {
		if(!stack.isEmpty()) {
			ctx.pose().pushPose();
			if(stack.getCount() != 1 || countOverride != null) {
				String string = countOverride == null ? RessourceGuiHelper.getCountDisplay(stack.getCount(), false) : countOverride;
				ctx.pose().translate(0.0F, 0.0F, 200.0F);
				ctx.drawString(font, string, x + 19 - 2 - font.width(string), y + 6 + 3, 16777215, true);
			}

			int k;
			int l;
			if(stack.isBarVisible()) {
				int i = stack.getBarWidth();
				int j = stack.getBarColor();
				k = x + 2;
				l = y + 13;
				ctx.fill(RenderType.guiOverlay(), k, l, k + 13, l + 2, -16777216);
				ctx.fill(RenderType.guiOverlay(), k, l, k + i, l + 1, j | -16777216);
			}

			LocalPlayer clientPlayerEntity = this.minecraft.player;
			float f = clientPlayerEntity == null ? 0.0F : clientPlayerEntity.getCooldowns().getCooldownPercent(stack.getItem(), this.minecraft.getFrameTime());
			if(f > 0.0F) {
				k = y + Mth.floor(16.0F * (1.0F - f));
				l = k + Mth.ceil(16.0F * f);
				ctx.fill(RenderType.guiOverlay(), x, k, x + 16, l, Integer.MAX_VALUE);
			}
			ctx.pose().popPose();
		}
	}
}