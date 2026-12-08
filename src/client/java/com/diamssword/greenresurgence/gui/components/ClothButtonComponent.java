package com.diamssword.greenresurgence.gui.components;

import com.diamssword.characters.api.appearence.Cloth;
import com.diamssword.greenresurgence.gui.components.panels.Panels;
import com.diamssword.greenresurgence.render.cosmetics.ClothingModel;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.wispforest.owo.mixin.ui.access.ClickableWidgetAccessor;
import io.wispforest.owo.ui.component.ButtonComponent;
import io.wispforest.owo.ui.core.OwoUIDrawContext;
import io.wispforest.owo.util.EventSource;
import io.wispforest.owo.util.EventStream;
import io.wispforest.owo.util.pond.OwoEntityRenderDispatcherExtension;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

public class ClothButtonComponent extends ButtonComponent {
	private static final String CLOTH_MOD_ID = "character_sheet";
	private Cloth cloth;
	private static final ClothingModel<AbstractClientPlayer> model = new ClothingModel<>(false, 0, false);
	private static final ClothingModel<AbstractClientPlayer> model1 = new ClothingModel<>(false, 1, true);
	protected final EntityRenderDispatcher dispatcher;
	protected final MultiBufferSource.BufferSource entityBuffers;
	private boolean hoveredSent = false;
	private boolean selected = false;
	private final EventStream<ClothPicked> onHovered = ClothPicked.newPickStream();

	public ClothButtonComponent(Cloth cloth) {
		super(Component.literal(""), a -> {
		});
		setCloth(cloth);
		final var client = Minecraft.getInstance();
		this.dispatcher = client.getEntityRenderDispatcher();
		this.entityBuffers = client.renderBuffers().bufferSource();
	}

	public void setCloth(Cloth cloth) {
		this.cloth = cloth;
		var tool = Component.literal((cloth.name().replaceAll("/", " ").replaceAll("_", " ")));
		if(!cloth.collection().equals("default"))
			tool.append(Component.literal("\n" + cloth.collection()).withStyle(ChatFormatting.BLUE, ChatFormatting.ITALIC));
		this.tooltip(tool);
	}

	public Cloth getCloth() {
		return cloth;
	}

	public boolean selected() {
		return selected;
	}

	public void setSelected(boolean selected) {
		this.selected = selected;
	}

	public EventSource<ClothPicked> onClothHovered() {
		return this.onHovered.source();
	}

	@Override
	public void draw(OwoUIDrawContext context, int mouseX, int mouseY, float partialTicks, float delta) {

		if(selected)
			context.setColor(0.8f, 1f, 0.8f, 1);
		Panels.drawOverlay(context, this.x(), this.y(), this.width, this.height);
		context.setColor(1, 1, 1, 1);
		drawClothing(context, mouseX);
		this.isHovered = mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;
		if(this.isHovered) {
			if(!this.hoveredSent)
				this.onHovered.sink().onPicked(cloth);
			this.hoveredSent = true;
			Tooltip tooltip = ((ClickableWidgetAccessor) this).owo$getTooltip();
			if(tooltip != null) {
				Font textRenderer = Minecraft.getInstance().font;
				context.renderTooltip(textRenderer, tooltip.toCharSequence(Minecraft.getInstance()), DefaultTooltipPositioner.INSTANCE, mouseX, mouseY);
			}
		} else if(this.hoveredSent) {
			this.onHovered.sink().onPicked(null);
			this.hoveredSent = false;
		}

	}

	private void drawClothing(OwoUIDrawContext context, int mouseX) {
		float off = cloth.layer().getDisplayMode() != 0 ? (cloth.layer().getDisplayMode() == 2 ? -(this.height * 0.8f) : this.height / 3f) : 0;

		float scale = cloth.layer().getDisplayMode() != 0 ? (cloth.layer().getDisplayMode() == 2 ? 40 : 30) : 20;
		float yRotation = (float) Math.toDegrees(Math.atan((mouseX - this.getX() - this.width / 2f) / 40f));
		drawClothing(context, x(), y(), width, height, scale, off, cloth, yRotation * .6f);

	}

	public static void drawClothing(GuiGraphics context, int x, int y, int width, int height, float scale, float offest, Cloth cloth, float rotation) {
		final var client = Minecraft.getInstance();
		var matrices = context.pose();
		matrices.pushPose();
		matrices.translate(x + (width / 2f), y + (height / 2f) - 8, 100);
		matrices.translate(0, offest, 0);
		if(cloth.layer().getDisplayMode() != 0) {
			matrices.mulPose(Axis.XP.rotationDegrees(-15f));
		}
		matrices.scale(scale, scale, scale);
		matrices.mulPose(Axis.YP.rotationDegrees(180 + rotation));
		var dispatcher = client.getEntityRenderDispatcher();
		var owodispatcher = (OwoEntityRenderDispatcherExtension) client.getEntityRenderDispatcher();
		owodispatcher.owo$setCounterRotate(true);
		owodispatcher.owo$setShowNametag(false);
		RenderSystem.setShaderLights(new Vector3f(.15f, 1, 0), new Vector3f(.15f, -1, 0));
		dispatcher.setRenderShadow(false);
		var entityBuffers = client.renderBuffers().bufferSource();
		renderLayer(cloth, matrices, entityBuffers, LightTexture.FULL_BRIGHT);
		dispatcher.setRenderShadow(true);
		entityBuffers.endBatch();
		Lighting.setupFor3DItems();

		matrices.popPose();

		owodispatcher.owo$setCounterRotate(false);
		owodispatcher.owo$setShowNametag(true);
	}

	public static void renderLayer(Cloth cloth, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
		model.young = false;
		model1.young = false;
		var pack = OverlayTexture.pack(OverlayTexture.u(0), OverlayTexture.v(false));
		model.renderToBuffer(matrices, vertexConsumers.getBuffer(model.renderType(new ResourceLocation(cloth.id().getNamespace(), "textures/cloth/" + cloth.id().getPath() + ".png"))), light, pack, 1, 1, 1, 1);
		model1.renderToBuffer(matrices, vertexConsumers.getBuffer(model1.renderType(new ResourceLocation(cloth.id().getNamespace(), "textures/cloth/" + cloth.id().getPath() + ".png"))), light, pack, 1, 1, 1, 1);

	}

	public interface ClothPicked {
		void onPicked(Cloth cloth);

		static EventStream<ClothPicked> newPickStream() {
			return new EventStream<>(subscribers -> (Cloth cloth) -> {
				for(var subscriber : subscribers) {
					subscriber.onPicked(cloth);
				}
			});
		}
	}
}
