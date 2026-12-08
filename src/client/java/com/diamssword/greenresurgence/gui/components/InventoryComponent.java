package com.diamssword.greenresurgence.gui.components;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.gui.components.hud.IHideableComponent;
import com.mojang.blaze3d.systems.RenderSystem;
import io.wispforest.owo.ui.base.BaseComponent;
import io.wispforest.owo.ui.core.AnimatableProperty;
import io.wispforest.owo.ui.core.OwoUIDrawContext;
import io.wispforest.owo.ui.core.PositionedRectangle;
import io.wispforest.owo.ui.core.Sizing;
import io.wispforest.owo.ui.parsing.UIModel;
import io.wispforest.owo.ui.parsing.UIParsing;
import org.jetbrains.annotations.Nullable;
import org.w3c.dom.Element;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class InventoryComponent extends BaseComponent implements IHideableComponent {
	protected ResourceLocation SLOT_TEXTURE;
	public final String inventoryId;
	protected Map<Integer, ResourceLocation> icons = new HashMap<>();
	public final String name;
	public Component customName;
	protected AnimatableProperty<PositionedRectangle> visibleArea;
	private int regionWidth = 18;
	private int regionHeight = 18;
	protected boolean blend = false;
	private boolean hidden;
	private int slotWidth;
	private boolean noTextCut = false;
	private InventoryBackground surface;

	public InventoryComponent(String inventoryId, int width, int height, String name) {
		this.inventoryId = inventoryId;
		this.name = name;
		SLOT_TEXTURE = GreenResurgence.asRessource("textures/gui/slots/slot.png");
		this.setSize(width, height);

	}

	public InventoryComponent(String inventoryId, int width, int height, String name, String texture) {
		this.inventoryId = inventoryId;
		this.name = name;
		SLOT_TEXTURE = GreenResurgence.asRessource("textures/gui/slots/" + texture);
		this.setSize(width, height);

	}

	public InventoryComponent setIcon(int index, @Nullable ResourceLocation texture) {
		if(texture == null)
			icons.remove(index);
		else
			icons.put(index, texture);
		return this;
	}

	public InventoryComponent setBackground(ResourceLocation texture) {
		SLOT_TEXTURE = texture;
		return this;
	}

	public void setSize(int width, int height) {
		this.regionWidth = width * 18;
		this.slotWidth = width;
		this.regionHeight = (getInventoryName() != null ? 10 : 0) + height * 18;
		this.visibleArea = AnimatableProperty.of(PositionedRectangle.of(0, 0, this.regionWidth, this.regionHeight));
		this.applySizing();
		if(this.parent != null)
			this.parent.onChildMutated(this);
	}

	public InventoryComponent(String inventoryId, int width, int height) {
		this(inventoryId, width, height, inventoryId);
	}

	@Override
	protected int determineHorizontalContentSize(Sizing sizing) {
		return this.regionWidth;
	}

	@Override
	protected int determineVerticalContentSize(Sizing sizing) {
		return this.regionHeight;
	}

	@Override
	public void update(float delta, int mouseX, int mouseY) {
		super.update(delta, mouseX, mouseY);

		this.visibleArea.update(delta);

	}

	public Component getInventoryName() {
		if(this.customName != null)
			return this.customName;
		if(this.name.equals("disabled"))
			return null;
		if(this.inventoryId.equals("player"))
			return Component.translatable("container.inventory");
		else if(this.inventoryId.equals("hotbar") || this.name.isEmpty())
			return null;
		if(this.name.startsWith("!!"))
			return Component.literal(this.name.substring(2));
		return Component.translatable(GreenResurgence.ID + ".container." + this.name);
	}

	@Override
	public void draw(OwoUIDrawContext context, int mouseX, int mouseY, float partialTicks, float delta) {
		if(hidden)
			return;
		if(surface != null)
			surface.draw(context, this);
		RenderSystem.enableDepthTest();
		if(this.blend) {
			RenderSystem.enableBlend();
			RenderSystem.defaultBlendFunc();
		}

		var matrices = context.pose();
		matrices.pushPose();
		matrices.translate(x, y, 0);
		matrices.scale(this.width / (float) this.regionWidth, this.height / (float) this.regionHeight, 0);

		var visibleArea = this.visibleArea.get();

		int bottomEdge = Math.min(visibleArea.y() + visibleArea.height(), regionHeight);
		int rightEdge = Math.min(visibleArea.x() + visibleArea.width(), regionWidth);
		Component name = getInventoryName();

		if(name != null) {
			var d = Minecraft.getInstance().font.width(name.getString());
			if(width() >= d || noTextCut)
				context.drawText(name, visibleArea.x(), visibleArea.y(), 0.9f, 0xffffff);
			else {
				var t = Minecraft.getInstance().font.substrByWidth(name, width());
				context.drawText(Component.literal(t.getString()), visibleArea.x(), visibleArea.y(), 0.9f, 0xffffff);
			}
		}

		context.blit(SLOT_TEXTURE,
				visibleArea.x(),
				visibleArea.y() + (name != null ? 9 : 0),
				rightEdge - visibleArea.x(),
				bottomEdge - visibleArea.y() - (name != null ? 10 : 0),
				visibleArea.x(),
				visibleArea.y(),
				rightEdge - visibleArea.x(),
				bottomEdge - visibleArea.y() - (name != null ? 10 : 0),
				18, 18
		);
		icons.forEach((k, v) -> {
			var x1 = k % slotWidth;
			var y1 = k / slotWidth;
			context.blit(v, visibleArea.x() + 1 + (x1 * 18), visibleArea.y() + 1 + (name != null ? 9 : 0) + (y1 * 18), 0, 0, 16, 16, 16, 16);
		});

		if(this.blend) {
			RenderSystem.disableBlend();
		}

		matrices.popPose();
	}

	public InventoryComponent visibleArea(PositionedRectangle visibleArea) {
		this.visibleArea.set(visibleArea);
		return this;
	}


	public InventoryComponent blend(boolean blend) {
		this.blend = blend;
		return this;
	}

	public boolean blend() {
		return this.blend;
	}

	@Override
	public void parseProperties(UIModel model, Element element, Map<String, Element> children) {
		super.parseProperties(model, element, children);

		UIParsing.apply(children, "blend", UIParsing::parseBool, this::blend);
		if(children.containsKey("visible-area")) {
			var areaChildren = UIParsing.childElements(children.get("visible-area"));

			int x = 0, y = 0, width = this.regionWidth, height = this.regionHeight;
			if(areaChildren.containsKey("x")) {
				x = UIParsing.parseSignedInt(areaChildren.get("x"));
			}

			if(areaChildren.containsKey("y")) {
				y = UIParsing.parseSignedInt(areaChildren.get("y"));
			}

			if(areaChildren.containsKey("width")) {
				width = UIParsing.parseSignedInt(areaChildren.get("width"));
			}

			if(areaChildren.containsKey("height")) {
				height = UIParsing.parseSignedInt(areaChildren.get("height"));
			}

			this.visibleArea(PositionedRectangle.of(x, y, width, height));
		}
	}

	public static InventoryComponent parse(Element element) {
		UIParsing.expectAttributes(element, "id");
		UIParsing.expectAttributes(element, "width");
		UIParsing.expectAttributes(element, "height");
		var text = "slot.png";
		if(element.hasAttribute("texture"))
			text = element.getAttributeNode("texture").getValue();
		var invId = element.getAttributeNode("id").getValue();
		var w = UIParsing.parseUnsignedInt(element.getAttributeNode("width"));
		var h = UIParsing.parseUnsignedInt(element.getAttributeNode("height"));
		var b = element.hasAttribute("textOverFlow");

		if(element.hasAttribute("name")) {
			return new InventoryComponent(invId, w, h, element.getAttributeNode("name").getValue(), text).setNoTextCut(b);
		}
		return new InventoryComponent(invId, w, h, invId, text).setNoTextCut(b);
	}

	@Override
	public void hidden(boolean hidden) {
		this.hidden = hidden;
		this.regionWidth = 1;
		this.regionHeight = 1;
		this.visibleArea = AnimatableProperty.of(PositionedRectangle.of(0, 0, this.regionWidth, this.regionHeight));
		this.applySizing();
		if(this.parent != null)
			this.parent.onChildMutated(this);
	}

	@Override
	public boolean isHidden() {
		return hidden;
	}

	public boolean isNoTextCut() {
		return noTextCut;
	}

	public InventoryComponent setNoTextCut(boolean noTextCut) {
		this.noTextCut = noTextCut;
		return this;
	}

	public InventoryBackground surface() {
		return surface;
	}

	public InventoryComponent surface(InventoryBackground surface) {
		this.surface = surface;
		return this;
	}

	public interface InventoryBackground {
		void draw(OwoUIDrawContext context, InventoryComponent component);

		default InventoryBackground and(InventoryBackground surface) {
			return (context, component) -> {
				this.draw(context, component);
				surface.draw(context, component);
			};
		}
	}
}
