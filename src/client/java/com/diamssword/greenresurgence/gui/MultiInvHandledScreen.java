/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 */
package com.diamssword.greenresurgence.gui;

import com.diamssword.greenresurgence.containers.AbstractMultiInvScreenHandler;
import com.diamssword.greenresurgence.gui.components.InventoryComponent;
import com.diamssword.greenresurgence.systems.crafting.UniversalResource;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import io.wispforest.owo.Owo;
import io.wispforest.owo.renderdoc.RenderDoc;
import io.wispforest.owo.ui.base.BaseOwoScreen;
import io.wispforest.owo.ui.base.BaseParentComponent;
import io.wispforest.owo.ui.base.BaseUIModelScreen;
import io.wispforest.owo.ui.component.TextBoxComponent;
import io.wispforest.owo.ui.core.Component;
import io.wispforest.owo.ui.core.OwoUIAdapter;
import io.wispforest.owo.ui.core.OwoUIDrawContext;
import io.wispforest.owo.ui.core.ParentComponent;
import io.wispforest.owo.ui.parsing.ConfigureHotReloadScreen;
import io.wispforest.owo.ui.parsing.UIModel;
import io.wispforest.owo.ui.util.UIErrorToast;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Environment(value = EnvType.CLIENT)
public abstract class MultiInvHandledScreen<T extends AbstractMultiInvScreenHandler<?>, R extends ParentComponent> extends Screen implements MenuAccess<T> {
	protected int backgroundWidth = 176;
	protected int backgroundHeight = 166;
	protected final T handler;
	@Nullable
	protected Slot focusedSlot;
	@Nullable
	protected Slot touchDragSlotStart;
	@Nullable
	private Slot touchDropOriginSlot;
	@Nullable
	private Slot touchHoveredSlot;
	@Nullable
	private Slot lastClickedSlot;
	protected int x;
	protected int y;
	protected boolean touchIsRightClickDrag;
	protected ItemStack touchDragStack = ItemStack.EMPTY;
	private int touchDropX;
	private int touchDropY;
	private long touchDropTime;
	private ItemStack touchDropReturningStack = ItemStack.EMPTY;
	private long touchDropTimer;
	protected final Set<Slot> cursorDragSlots = Sets.newHashSet();
	protected boolean cursorDragging;
	protected int heldButtonType;
	private int heldButtonCode;
	private boolean cancelNextRelease;
	private int draggedStackRemainder;
	private long lastButtonClickTime;
	private int lastClickedButton;
	private boolean doubleClicking;
	private ItemStack quickMovingStack = ItemStack.EMPTY;
	/**
	 * The UI model this screen is built upon, parsed from XML.
	 * This is usually not relevant to subclasses, the UI adapter
	 * inherited from {@link BaseOwoScreen} is more interesting
	 */
	protected final UIModel model;
	protected final Class<R> rootComponentClass;

	protected final @Nullable ResourceLocation modelId;
	/**
	 * The UI adapter of this screen. This handles
	 * all user input as well as setting up GL state for rendering
	 * and managing component focus
	 */
	protected OwoUIAdapter<R> uiAdapter = null;
	protected Map<String, InventoryComponent> invsComps = new HashMap<>();
	/**
	 * Whether this screen has encountered an unrecoverable
	 * error during its lifecycle and should thus close
	 * itself on the next frame
	 */
	protected boolean invalid = false;
	private boolean globalInspector;
	private boolean enableInspector;

	public MultiInvHandledScreen(T handler, Class<R> rootComponentClass, BaseUIModelScreen.DataSource source) {
		super(net.minecraft.network.chat.Component.literal(""));
		this.handler = handler;
		this.cancelNextRelease = true;
		var providedModel = source.get();
		if(providedModel == null) {
			source.reportError();
			this.invalid = true;
		}

		this.rootComponentClass = rootComponentClass;
		this.model = providedModel;
		this.modelId = source instanceof BaseUIModelScreen.DataSource.AssetDataSource assetSource
				? assetSource.assetPath()
				: null;
		this.handler.onReady(v -> {
			if(this.uiAdapter != null && this.uiAdapter.rootComponent instanceof BaseParentComponent r)
				findInvComps(r);
		});
	}

	protected MultiInvHandledScreen(T handler, Class<R> rootComponentClass, ResourceLocation modelId) {
		this(handler, rootComponentClass, BaseUIModelScreen.DataSource.asset(modelId));
	}

	@Override
	protected void init() {
		invsComps.clear();
		this.x = (this.width - this.backgroundWidth) / 2;
		this.y = (this.height - this.backgroundHeight) / 2;

		if(this.invalid) return;

		// Check whether this screen was already initialized
		if(this.uiAdapter != null) {
			// If it was, only resize the adapter instead of recreating it - this preserves UI state
			// Re-add it as a child to circumvent vanilla clearing them
			this.addRenderableWidget(this.uiAdapter);
			if(this.uiAdapter.rootComponent instanceof BaseParentComponent r && this.handler.isReady())
				findInvComps(r);
			this.uiAdapter.moveAndResize(0, 0, this.width, this.height);
			this.onBuilt(this.uiAdapter.rootComponent);
		} else {
			try {
				this.uiAdapter = this.createAdapter();
				this.build(this.uiAdapter.rootComponent);
				if(this.uiAdapter.rootComponent instanceof BaseParentComponent r && this.handler.isReady())
					findInvComps(r);
				this.uiAdapter.inflateAndMount();
				this.onBuilt(this.uiAdapter.rootComponent);
			} catch(Exception error) {
				Owo.LOGGER.warn("Could not initialize owo screen", error);
				UIErrorToast.report(error);
				this.invalid = true;
			}
		}

	}

	protected void onBuilt(R rootComponent) {

	}

	protected void findInvComps(BaseParentComponent root) {
		root.children().forEach(c -> {
			if(c instanceof InventoryComponent par) {
				invsComps.put(par.inventoryId, par);
				var inv = this.handler.getInventory(par.inventoryId);
				if(inv != null)
					par.setSize(inv.getWidth(), inv.getHeight());
				else
					par.hidden(true);
			} else if(c instanceof BaseParentComponent c1)
				findInvComps(c1);
		});

	}

	protected <C extends Component> @Nullable C component(Class<C> expectedClass, String id) {
		return this.uiAdapter.rootComponent.childById(expectedClass, id);
	}

	protected @NotNull OwoUIAdapter<R> createAdapter() {
		return new MyAdapter<>(this.model.createAdapter(rootComponentClass, this));
	}

	/**
	 * Build the component hierarchy of this screen,
	 * called after the adapter and root component have been
	 * initialized by {@link #createAdapter()}
	 *
	 * @param rootComponent The root component created
	 *                      in the previous initialization step
	 */
	protected abstract void build(R rootComponent);

	public Pair<Integer, Integer> getSlotPosition(Slot s, String inventory) {
		var comp = invsComps.get(inventory);
		if(comp != null) {
			var b = comp.getInventoryName() != null;
			return new Pair<>(s.x + comp.x() - this.x + 1, s.y + comp.y() - this.y + (b ? 10 : 1));
		}
		return new Pair<>(0, 0);

	}

	protected void drawSlots(GuiGraphics context, int mouseX, int mouseY, float delta) {
		for(String id : invsComps.keySet()) {
			List<Slot> slots = this.handler.getSlotForInventory(id);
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
	}

	@Override
	public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
		if(this.invalid) {
			this.onClose();
			return;
		}
		var context1 = OwoUIDrawContext.of(context);
		if(this.uiAdapter.enableInspector) {
			context1.pose().translate(0, 0, 500);
			int i = 0;
			for(String id : invsComps.keySet()) {
				List<Slot> slots = this.handler.getSlotForInventory(id);
				for(Slot slot : slots) {
					if(slot.isActive()) {
						var pos = getSlotPosition(slot, id);
						context1.drawText(net.minecraft.network.chat.Component.literal("H:" + i),
								this.x + pos.getFirst() + 15, this.y + pos.getSecond() + 9, .5f, 0x0096FF,
								OwoUIDrawContext.TextAnchor.BOTTOM_RIGHT
						);
						context1.drawText(net.minecraft.network.chat.Component.literal("I:" + slot.getContainerSlot()),
								this.x + pos.getFirst() + 15, this.y + pos.getSecond() + 15, .5f, 0x5800FF,
								OwoUIDrawContext.TextAnchor.BOTTOM_RIGHT
						);
						i++;
					}
				}

			}
			context.pose().translate(0, 0, -500);
		}
		ItemStack itemStack;
		int l;
		int i = this.x;
		int j = this.y;
		this.drawBackground(context, delta, mouseX, mouseY);
		RenderSystem.disableDepthTest();
		context.flush();
		uiAdapter.render(context, mouseX, mouseY, delta);
		//super.render(context, mouseX, mouseY, delta);
		context.flush();
		context.pose().pushPose();
		context.pose().translate(i, j, 0.0f);
		this.focusedSlot = null;
		drawSlots(context, mouseX, mouseY, delta);
		this.drawForeground(context, mouseX, mouseY);
		itemStack = this.touchDragStack.isEmpty() ? this.handler.getCarried() : this.touchDragStack;
		if(!itemStack.isEmpty()) {
			l = this.touchDragStack.isEmpty() ? 8 : 16;
			String string = null;
			if(!this.touchDragStack.isEmpty() && this.touchIsRightClickDrag) {
				itemStack = itemStack.copyWithCount(Mth.ceil((float) itemStack.getCount() / 2.0f));
			} else if(this.cursorDragging && this.cursorDragSlots.size() > 1 && (itemStack = itemStack.copyWithCount(this.draggedStackRemainder)).isEmpty()) {
				string = ChatFormatting.YELLOW + "0";
			}
			this.drawItem(context, itemStack, mouseX - i - 8, mouseY - j - l, string);
		}
		if(!this.touchDropReturningStack.isEmpty()) {
			float f = (float) (Util.getMillis() - this.touchDropTime) / 100.0f;
			if(f >= 1.0f) {
				f = 1.0f;
				this.touchDropReturningStack = ItemStack.EMPTY;
			}
			l = this.touchDropOriginSlot.x - this.touchDropX;
			int m = this.touchDropOriginSlot.y - this.touchDropY;
			int o = this.touchDropX + (int) ((float) l * f);
			int p = this.touchDropY + (int) ((float) m * f);
			this.drawItem(context, this.touchDropReturningStack, o, p, null);
		}
		context.pose().popPose();
		RenderSystem.enableDepthTest();
		if(this.enableInspector) {
			context.pose().translate(0, 0, 1000);
			context1.drawInspector(this.uiAdapter.rootComponent, mouseX, mouseY, !this.globalInspector);
			context.pose().translate(0, 0, -1000);
		}
		this.drawMouseoverTooltip(context, mouseX, mouseY);
		if(this.uiAdapter != null && this.uiAdapter.rootComponent != null) {
			this.uiAdapter.rootComponent.drawTooltip(context1, mouseX, mouseY, Minecraft.getInstance().getDeltaFrameTime(), delta);
		}
	}

	private static class MyAdapter<R extends ParentComponent> extends OwoUIAdapter<R> {


		protected MyAdapter(OwoUIAdapter<R> parent) {
			super(parent.x(), parent.y(), parent.width(), parent.height(), parent.rootComponent);
		}

		@Override
		public void render(GuiGraphics context, int mouseX, int mouseY, float partialTicks) {
			if(!(context instanceof OwoUIDrawContext)) context = OwoUIDrawContext.of(context);
			var owoContext = (OwoUIDrawContext) context;
			try {

				if(this.captureFrame) RenderDoc.startFrameCapture();

				final var delta = Minecraft.getInstance().getDeltaFrameTime();
				final var window = Minecraft.getInstance().getWindow();

				this.rootComponent.update(delta, mouseX, mouseY);

				RenderSystem.enableDepthTest();
				GlStateManager._enableScissorTest();

				GlStateManager._scissorBox(0, 0, window.getWidth(), window.getHeight());
				this.rootComponent.draw(owoContext, mouseX, mouseY, partialTicks, delta);

				GlStateManager._disableScissorTest();
				RenderSystem.disableDepthTest();

				//this.rootComponent.drawTooltip(owoContext, mouseX, mouseY, partialTicks, delta);

				final var hovered = this.rootComponent.childAt(mouseX, mouseY);
				if(!disposed && hovered != null) {
					this.cursorAdapter.applyStyle(hovered.cursorStyle());
				}

				if(this.enableInspector) {
					context.pose().translate(0, 0, this.inspectorZOffset);
					owoContext.drawInspector(this.rootComponent, mouseX, mouseY, !this.globalInspector);
					context.pose().translate(0, 0, -this.inspectorZOffset);
				}

				if(this.captureFrame) RenderDoc.endFrameCapture();
			} finally {
				this.captureFrame = false;
			}
		}
	}

	public static void drawSlotHighlight(GuiGraphics context, int x, int y, int z) {
		context.fillGradient(RenderType.guiOverlay(), x, y, x + 16, y + 16, -2130706433, -2130706433, z);
	}

	protected void drawMouseoverTooltip(GuiGraphics context, int x, int y) {
		if(this.handler.getCarried().isEmpty() && this.focusedSlot != null && this.focusedSlot.hasItem()) {
			ItemStack itemStack = this.focusedSlot.getItem();
			context.renderTooltip(this.font, this.getTooltipFromItem(itemStack), itemStack.getTooltipImage(), x, y);
		}
	}

	protected List<net.minecraft.network.chat.Component> getTooltipFromItem(ItemStack stack) {
		return MultiInvHandledScreen.getTooltipFromItem(this.minecraft, stack);
	}

	private void drawItem(GuiGraphics context, ItemStack stack, int x, int y, String amountText) {
		context.pose().pushPose();
		context.pose().translate(0.0f, 0.0f, 232.0f);
		context.renderItem(stack, x, y);
		if(amountText != null)
			context.renderItemDecorations(this.font, stack, x, y - (this.touchDragStack.isEmpty() ? 0 : 8), amountText);
		else if(!stack.isEmpty() && stack.getCount() > 1)
			RessourceGuiHelper.drawRessourceExtra(context, UniversalResource.fromItemOpti(stack), x, y, 0, 16777215);
		context.pose().popPose();
	}

	protected void drawForeground(GuiGraphics context, int mouseX, int mouseY) {

	}

	protected abstract void drawBackground(GuiGraphics ctx, float delta, int mouseX, int mouseY);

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
		drawSlotExtra(context, pos.getFirst(), pos.getSecond(), slot, inventory);
		if(!bl2) {
			if(bl) {
				context.fill(pos.getFirst(), pos.getSecond(), pos.getFirst() + 16, pos.getSecond() + 16, -2130706433);
			}
			context.renderItem(itemStack, pos.getFirst(), pos.getSecond(), pos.getFirst() + pos.getSecond() * this.backgroundWidth);
			context.pose().pushPose();
			if(string != null || itemStack.isBarVisible())
				context.renderItemDecorations(this.font, itemStack, pos.getFirst(), pos.getSecond(), string);
			else if(!itemStack.isEmpty() && itemStack.getCount() > 1)
				RessourceGuiHelper.drawRessourceExtra(context, UniversalResource.fromItemOpti(itemStack), pos.getFirst(), pos.getSecond(), 0, 16777215);
			context.pop();
		}
		context.pose().popPose();
	}


	protected void drawSlotExtra(GuiGraphics ctx, int x, int y, Slot slot, String inventory) {

	}

	protected void calculateOffset() {
		ItemStack itemStack = this.handler.getCarried();
		if(itemStack.isEmpty() || !this.cursorDragging) {
			return;
		}
		if(this.heldButtonType == 2) {
			this.draggedStackRemainder = itemStack.getMaxStackSize();
			return;
		}
		this.draggedStackRemainder = itemStack.getCount();
		for(Slot slot : this.cursorDragSlots) {
			ItemStack itemStack2 = slot.getItem();
			int i = itemStack2.isEmpty() ? 0 : itemStack2.getCount();
			int j = Math.min(itemStack.getMaxStackSize(), slot.getMaxStackSize(itemStack));
			int k = Math.min(AbstractContainerMenu.getQuickCraftPlaceCount(this.cursorDragSlots, this.heldButtonType, itemStack) + i, j);
			this.draggedStackRemainder -= k - i;
		}
	}

	@Nullable
	protected Slot getSlotAt(double x, double y) {
		for(int i = 0; i < this.handler.slots.size(); ++i) {
			Slot slot = this.handler.slots.get(i);
			if(!this.isPointOverSlot(slot, x, y) || !slot.isActive()) continue;
			return slot;
		}
		return null;
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if(super.mouseClicked(mouseX, mouseY, button)) {
			return true;
		}
		boolean bl = this.minecraft.options.keyPickItem.matchesMouse(button) && this.minecraft.gameMode.hasInfiniteItems();
		Slot slot = this.getSlotAt(mouseX, mouseY);
		long l = Util.getMillis();
		this.doubleClicking = this.lastClickedSlot == slot && l - this.lastButtonClickTime < 250L && this.lastClickedButton == button;
		this.cancelNextRelease = false;
		if(button == 0 || button == GLFW.GLFW_MOUSE_BUTTON_RIGHT || bl) {
			int i = this.x;
			int j = this.y;
			boolean bl2 = this.isClickOutsideBounds(mouseX, mouseY, i, j, button);
			int k = -1;
			if(slot != null) {
				k = slot.index;
			}
			if(bl2) {
				k = -999;
			}
			if(this.minecraft.options.touchscreen().get().booleanValue() && bl2 && this.handler.getCarried().isEmpty()) {
				this.onClose();
				return true;
			}
			if(k != -1) {
				if(this.minecraft.options.touchscreen().get().booleanValue()) {
					if(slot != null && slot.hasItem()) {
						this.touchDragSlotStart = slot;
						this.touchDragStack = ItemStack.EMPTY;
						this.touchIsRightClickDrag = button == GLFW.GLFW_MOUSE_BUTTON_RIGHT;
					} else {
						this.touchDragSlotStart = null;
					}
				} else if(!this.cursorDragging) {
					if(this.handler.getCarried().isEmpty()) {
						if(bl) {
							this.onMouseClick(slot, k, button, ClickType.CLONE);
						} else {
							boolean bl3 = k != -999 && (InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT) || InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT));
							ClickType slotActionType = ClickType.PICKUP;
							if(bl3) {
								this.quickMovingStack = slot != null && slot.hasItem() ? slot.getItem().copy() : ItemStack.EMPTY;
								slotActionType = ClickType.QUICK_MOVE;
							} else if(k == -999) {
								slotActionType = ClickType.THROW;
							}
							this.onMouseClick(slot, k, button, slotActionType);
						}
						this.cancelNextRelease = true;
					} else {
						this.cursorDragging = true;
						this.heldButtonCode = button;
						this.cursorDragSlots.clear();
						if(button == 0) {
							this.heldButtonType = 0;
						} else if(button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
							this.heldButtonType = 1;
						} else if(bl) {
							this.heldButtonType = 2;
						}
					}
				}
			}
		} else {
			this.onMouseClick(button);
		}
		this.lastClickedSlot = slot;
		this.lastButtonClickTime = l;
		this.lastClickedButton = button;
		return true;
	}

	private void onMouseClick(int button) {
		if(this.focusedSlot != null && this.handler.getCarried().isEmpty()) {
			if(this.minecraft.options.keySwapOffhand.matchesMouse(button)) {
				this.onMouseClick(this.focusedSlot, this.focusedSlot.index, 40, ClickType.SWAP);
				return;
			}
			for(int i = 0; i < 9; ++i) {
				if(!this.minecraft.options.keyHotbarSlots[i].matchesMouse(button)) continue;
				this.onMouseClick(this.focusedSlot, this.focusedSlot.index, i, ClickType.SWAP);
			}
		}
	}

	protected boolean isClickOutsideBounds(double mouseX, double mouseY, int left, int top, int button) {
		for(InventoryComponent value : this.invsComps.values()) {
			if(value.isInBoundingBox(mouseX, mouseY))
				return false;
		}

		return true;
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
		if(this.uiAdapter.mouseDragged(mouseX, mouseY, button, deltaX, deltaY))
			return true;
		Slot slot = this.getSlotAt(mouseX, mouseY);
		ItemStack itemStack = this.handler.getCarried();
		if(this.touchDragSlotStart != null && this.minecraft.options.touchscreen().get().booleanValue()) {
			if(button == 0 || button == 1) {
				if(this.touchDragStack.isEmpty()) {
					if(slot != this.touchDragSlotStart && !this.touchDragSlotStart.getItem().isEmpty()) {
						this.touchDragStack = this.touchDragSlotStart.getItem().copy();
					}
				} else if(this.touchDragStack.getCount() > 1 && slot != null && AbstractContainerMenu.canItemQuickReplace(slot, this.touchDragStack, false)) {
					long l = Util.getMillis();
					if(this.touchHoveredSlot == slot) {
						if(l - this.touchDropTimer > 500L) {
							this.onMouseClick(this.touchDragSlotStart, this.touchDragSlotStart.index, 0, ClickType.PICKUP);
							this.onMouseClick(slot, slot.index, 1, ClickType.PICKUP);
							this.onMouseClick(this.touchDragSlotStart, this.touchDragSlotStart.index, 0, ClickType.PICKUP);
							this.touchDropTimer = l + 750L;
							this.touchDragStack.shrink(1);
						}
					} else {
						this.touchHoveredSlot = slot;
						this.touchDropTimer = l;
					}
				}
			}
		} else if(this.cursorDragging && slot != null && !itemStack.isEmpty() && (itemStack.getCount() > this.cursorDragSlots.size() || this.heldButtonType == 2) && AbstractContainerMenu.canItemQuickReplace(slot, itemStack, true) && slot.mayPlace(itemStack) && this.handler.canTakeItemForPickAll(itemStack, slot)) {
			this.cursorDragSlots.add(slot);
			this.calculateOffset();
		}
		return true;
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		Slot slot = this.getSlotAt(mouseX, mouseY);
		int i = this.x;
		int j = this.y;
		boolean bl = this.isClickOutsideBounds(mouseX, mouseY, i, j, button);
		int k = GLFW.GLFW_KEY_UNKNOWN;
		if(slot != null) {
			k = slot.index;
		}
		if(bl) {
			k = -999;
		}
		if(this.doubleClicking && slot != null && button == 0 && this.handler.canTakeItemForPickAll(ItemStack.EMPTY, slot)) {
			if(MultiInvHandledScreen.hasShiftDown()) {
				if(!this.quickMovingStack.isEmpty()) {
					for(Slot slot2 : this.handler.slots) {
						if(slot2 == null || !slot2.mayPickup(this.minecraft.player) || !slot2.hasItem() || slot2.container != slot.container || !AbstractContainerMenu.canItemQuickReplace(slot2, this.quickMovingStack, true))
							continue;
						this.onMouseClick(slot2, slot2.index, button, ClickType.QUICK_MOVE);
					}
				}
			} else {
				this.onMouseClick(slot, k, button, ClickType.PICKUP_ALL);
			}
			this.doubleClicking = false;
			this.lastButtonClickTime = 0L;
		} else {
			if(this.cursorDragging && this.heldButtonCode != button) {
				this.cursorDragging = false;
				this.cursorDragSlots.clear();
				this.cancelNextRelease = true;
				return true;
			}
			if(this.cancelNextRelease) {
				this.cancelNextRelease = false;
				return true;
			}
			if(this.touchDragSlotStart != null && this.minecraft.options.touchscreen().get().booleanValue()) {
				if(button == 0 || button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
					if(this.touchDragStack.isEmpty() && slot != this.touchDragSlotStart) {
						this.touchDragStack = this.touchDragSlotStart.getItem();
					}
					boolean bl2 = AbstractContainerMenu.canItemQuickReplace(slot, this.touchDragStack, false);
					if(k != GLFW.GLFW_KEY_UNKNOWN && !this.touchDragStack.isEmpty() && bl2) {
						this.onMouseClick(this.touchDragSlotStart, this.touchDragSlotStart.index, button, ClickType.PICKUP);
						this.onMouseClick(slot, k, 0, ClickType.PICKUP);
						if(this.handler.getCarried().isEmpty()) {
							this.touchDropReturningStack = ItemStack.EMPTY;
						} else {
							this.onMouseClick(this.touchDragSlotStart, this.touchDragSlotStart.index, button, ClickType.PICKUP);
							this.touchDropX = Mth.floor(mouseX - (double) i);
							this.touchDropY = Mth.floor(mouseY - (double) j);
							this.touchDropOriginSlot = this.touchDragSlotStart;
							this.touchDropReturningStack = this.touchDragStack;
							this.touchDropTime = Util.getMillis();
						}
					} else if(!this.touchDragStack.isEmpty()) {
						this.touchDropX = Mth.floor(mouseX - (double) i);
						this.touchDropY = Mth.floor(mouseY - (double) j);
						this.touchDropOriginSlot = this.touchDragSlotStart;
						this.touchDropReturningStack = this.touchDragStack;
						this.touchDropTime = Util.getMillis();
					}
					this.endTouchDrag();
				}
			} else if(this.cursorDragging && !this.cursorDragSlots.isEmpty()) {
				this.onMouseClick(null, -999, AbstractContainerMenu.getQuickcraftMask(0, this.heldButtonType), ClickType.QUICK_CRAFT);
				for(Slot slot2 : this.cursorDragSlots) {
					this.onMouseClick(slot2, slot2.index, AbstractContainerMenu.getQuickcraftMask(1, this.heldButtonType), ClickType.QUICK_CRAFT);
				}
				this.onMouseClick(null, -999, AbstractContainerMenu.getQuickcraftMask(2, this.heldButtonType), ClickType.QUICK_CRAFT);
			} else if(!this.handler.getCarried().isEmpty()) {
				if(this.minecraft.options.keyPickItem.matchesMouse(button)) {
					this.onMouseClick(slot, k, button, ClickType.CLONE);
				} else {
					this.onMouseClick(slot, k, button, ClickType.PICKUP);
				}
			}
		}
		if(this.handler.getCarried().isEmpty()) {
			this.lastButtonClickTime = 0L;
		}
		this.cursorDragging = false;
		return true;
	}

	public void endTouchDrag() {
		this.touchDragStack = ItemStack.EMPTY;
		this.touchDragSlotStart = null;
	}

	protected boolean isPointOverSlot(Slot slot, double pointX, double pointY) {
		String id = this.handler.getInventoryForSlot(slot);
		if(id != null && invsComps.containsKey(id)) {
			var pos = getSlotPosition(slot, id);
			return this.isPointWithinBounds(pos.getFirst(), pos.getSecond(), 16, 16, pointX, pointY);
		}
		return false;

	}

	protected boolean isPointWithinBounds(int x, int y, int width, int height, double pointX, double pointY) {
		int i = this.x;
		int j = this.y;
		return (pointX -= i) >= (double) (x - 1) && pointX < (double) (x + width + 1) && (pointY -= j) >= (double) (y - 1) && pointY < (double) (y + height + 1);
	}

	/**
	 * @see net.minecraft.world.inventory.AbstractContainerMenu#clicked(int, int, net.minecraft.world.inventory.ClickType, net.minecraft.world.entity.player.Player)
	 */
	protected void onMouseClick(Slot slot, int slotId, int button, ClickType actionType) {
		if(slot != null) {
			slotId = slot.index;
		}
		this.minecraft.gameMode.handleInventoryMouseClick(this.handler.containerId, slotId, button, actionType, this.minecraft.player);
	}

	public boolean toggleInspector() {
		return this.enableInspector = !this.enableInspector;
	}

	/**
	 * @return Toggle the inspector between
	 * hovered and global mode
	 */
	public boolean toggleGlobalInspector() {
		return this.globalInspector = !this.globalInspector;
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if(Owo.DEBUG && this.modelId != null && keyCode == GLFW.GLFW_KEY_F5 && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
			this.minecraft.setScreen(new ConfigureHotReloadScreen(this.modelId, this));
			return true;
		}
		if(Owo.DEBUG && keyCode == GLFW.GLFW_KEY_LEFT_SHIFT) {
			if((modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
				this.toggleInspector();
			} else if((modifiers & GLFW.GLFW_MOD_ALT) != 0) {
				this.toggleGlobalInspector();
			}
		}
		if(super.keyPressed(keyCode, scanCode, modifiers)) {
			return true;
		}

		if(this.minecraft.options.keyInventory.matches(keyCode, scanCode)) {

			var el = this.uiAdapter.rootComponent.focusHandler().focused();
			if(el == null || !shouldFocusedComponentBlockEscape(el)) {
				this.onClose();
			}
			return true;
		}
		this.handleHotbarKeyPressed(keyCode, scanCode);
		if(this.focusedSlot != null && this.focusedSlot.hasItem()) {
			if(this.minecraft.options.keyPickItem.matches(keyCode, scanCode)) {
				this.onMouseClick(this.focusedSlot, this.focusedSlot.index, 0, ClickType.CLONE);
			} else if(this.minecraft.options.keyDrop.matches(keyCode, scanCode)) {
				this.onMouseClick(this.focusedSlot, this.focusedSlot.index, MultiInvHandledScreen.hasControlDown() ? 1 : 0, ClickType.THROW);
			}
		}
		return true;
	}

	/**
	 * Override this to prevent gui closing with 'e' if the passed component is focused
	 */
	public boolean shouldFocusedComponentBlockEscape(Component component) {
		return component instanceof TextBoxComponent;
	}

	protected boolean handleHotbarKeyPressed(int keyCode, int scanCode) {
		if(this.handler.getCarried().isEmpty() && this.focusedSlot != null) {
			if(this.minecraft.options.keySwapOffhand.matches(keyCode, scanCode)) {
				this.onMouseClick(this.focusedSlot, this.focusedSlot.index, 40, ClickType.SWAP);
				return true;
			}
			for(int i = 0; i < 9; ++i) {
				if(!this.minecraft.options.keyHotbarSlots[i].matches(keyCode, scanCode)) continue;
				this.onMouseClick(this.focusedSlot, this.focusedSlot.index, i, ClickType.SWAP);
				return true;
			}
		}
		return false;
	}

	@Override
	public void removed() {
		if(this.minecraft.player == null) {
			return;
		}
		this.handler.removed(this.minecraft.player);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public final void tick() {
		super.tick();
		if(!this.minecraft.player.isAlive() || this.minecraft.player.isRemoved()) {
			this.minecraft.player.closeContainer();
		} else {
			this.handledScreenTick();
		}
	}

	protected void handledScreenTick() {
	}

	@Override
	public T getMenu() {
		return this.handler;
	}

	@Override
	public void onClose() {
		this.minecraft.player.closeContainer();
		super.onClose();
	}
}

