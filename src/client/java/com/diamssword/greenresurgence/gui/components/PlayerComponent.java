package com.diamssword.greenresurgence.gui.components;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.wispforest.owo.ui.base.BaseComponent;
import io.wispforest.owo.ui.core.OwoUIDrawContext;
import io.wispforest.owo.ui.core.Sizing;
import io.wispforest.owo.ui.parsing.UIModel;
import io.wispforest.owo.ui.parsing.UIParsing;
import io.wispforest.owo.util.pond.OwoEntityRenderDispatcherExtension;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;
import org.w3c.dom.Element;

import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.player.Player;

public class PlayerComponent extends BaseComponent {

	protected final EntityRenderDispatcher dispatcher;
	protected final MultiBufferSource.BufferSource entityBuffers;
	protected final Player entity;

	protected double zoom = 0;
	protected float xOffsetFactor;
	protected float mouseRotation = 0;
	protected float scale = 1;
	protected boolean lookAtCursor = false;
	protected boolean allowMouseRotation = false;
	protected boolean scaleToFit = false;
	protected int rotation = 0;
	protected boolean showNametag = false;
	protected Consumer<PoseStack> transform = matrixStack -> {
	};

	protected PlayerComponent(Sizing sizing, Player entity) {
		final var client = Minecraft.getInstance();
		this.dispatcher = client.getEntityRenderDispatcher();
		this.entityBuffers = client.renderBuffers().bufferSource();

		this.entity = entity;

		this.sizing(sizing);
	}

	protected PlayerComponent(Sizing sizing) {
		this(sizing, new RemotePlayer(Minecraft.getInstance().level, Minecraft.getInstance().player.getGameProfile()) {
			@Override
			public boolean isSpectator() {
				return false;
			}

			@Override
			public boolean isCreative() {
				return false;
			}
		});

	}

	@Override
	public boolean onMouseScroll(double mouseX, double mouseY, double amount) {
		this.zoom += amount * 5;
		this.zoom = Math.min(100, Math.max(0, this.zoom));
		return true;
	}

	public float xOffsetFactor() {
		return xOffsetFactor;
	}

	public PlayerComponent xOffsetFactor(float factor) {
		this.xOffsetFactor = factor;
		return this;
	}

	@Override
	protected int determineHorizontalContentSize(Sizing sizing) {
		return this.height;
	}

	@Override
	protected void applySizing() {
		final var horizontalSizing = this.horizontalSizing.get();
		final var verticalSizing = this.verticalSizing.get();

		final var margins = this.margins.get();
		this.height = verticalSizing.inflate(this.space.height() - margins.vertical(), this::determineVerticalContentSize);
		this.width = horizontalSizing.inflate(this.space.width() - margins.horizontal(), this::determineHorizontalContentSize);
	}

	@Override
	public void draw(OwoUIDrawContext context, int mouseX, int mouseY, float partialTicks, float delta) {
		var matrices = context.pose();
		matrices.pushPose();

		matrices.translate(x + this.width / 2f, y + this.height * 0.6f, 100);
		var val = 75 * this.scale * Math.max(this.width, this.height) / 64f;
		val = val + (float) zoom;
		matrices.scale(val, -val, 75 * this.scale);

		matrices.translate(0, (entity.getBbHeight() / -2f) + xOffsetFactor, 0);

		this.transform.accept(matrices);

		if(this.lookAtCursor) {
			float xRotation = (float) Math.toDegrees(Math.atan((mouseY - this.y - this.height / 2f) / 40f));
			float yRotation = (float) Math.toDegrees(Math.atan((mouseX - this.x - this.width / 2f) / 40f));
			this.entity.yHeadRotO = -yRotation;
			this.entity.yRotO = -yRotation;
			this.entity.xRotO = xRotation * .65f;

			// We make sure the xRotation never becomes 0, as the lighting otherwise becomes very unhappy
			if(xRotation == 0) xRotation = .1f;
			matrices.mulPose(Axis.XP.rotationDegrees(xRotation * .15f));
			matrices.mulPose(Axis.YP.rotationDegrees(yRotation * .15f));
		} else {
			matrices.mulPose(Axis.XP.rotationDegrees(35));
			matrices.mulPose(Axis.YP.rotationDegrees(-45 + this.mouseRotation));
		}
		matrices.mulPose(Axis.YP.rotationDegrees(rotation));
		var dispatcher = (OwoEntityRenderDispatcherExtension) this.dispatcher;
		dispatcher.owo$setCounterRotate(true);
		dispatcher.owo$setShowNametag(this.showNametag);

		RenderSystem.setShaderLights(new Vector3f(.15f, 1, 0), new Vector3f(.15f, -1, 0));
		this.dispatcher.setRenderShadow(false);
		this.dispatcher.render(this.entity, 0, 0, 0, 0, 0, matrices, this.entityBuffers, LightTexture.FULL_BRIGHT);
		this.dispatcher.setRenderShadow(true);
		this.entityBuffers.endBatch();
		Lighting.setupFor3DItems();

		matrices.popPose();

		dispatcher.owo$setCounterRotate(false);
		dispatcher.owo$setShowNametag(true);
	}

	@Override
	public boolean onMouseDrag(double mouseX, double mouseY, double deltaX, double deltaY, int button) {
		if(this.allowMouseRotation && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
			this.mouseRotation += deltaX;

			super.onMouseDrag(mouseX, mouseY, deltaX, deltaY, button);
			return true;
		} else {
			return super.onMouseDrag(mouseX, mouseY, deltaX, deltaY, button);
		}
	}

	public Player entity() {
		return this.entity;
	}

	public PlayerComponent allowMouseRotation(boolean allowMouseRotation) {
		this.allowMouseRotation = allowMouseRotation;
		return this;
	}

	public PlayerComponent rotation(int rotation) {
		this.rotation = rotation;
		return this;
	}

	public boolean allowMouseRotation() {
		return this.allowMouseRotation;
	}

	public PlayerComponent lookAtCursor(boolean lookAtCursor) {
		this.lookAtCursor = lookAtCursor;
		return this;
	}

	public boolean lookAtCursor() {
		return this.lookAtCursor;
	}

	public PlayerComponent scale(float scale) {
		this.scale = scale;
		return this;
	}

	public float scale() {
		return this.scale;
	}

	public PlayerComponent scaleToFit(boolean scaleToFit) {
		this.scaleToFit = scaleToFit;

		if(scaleToFit) {
			float xScale = .6f / entity.getBbWidth();
			float yScale = .6f / entity.getBbHeight();

			this.scale(Math.min(xScale, yScale));
		}

		return this;
	}

	public boolean scaleToFit() {
		return this.scaleToFit;
	}

	public PlayerComponent transform(Consumer<PoseStack> transform) {
		this.transform = transform;
		return this;
	}

	public Consumer<PoseStack> transform() {
		return transform;
	}

	public PlayerComponent showNametag(boolean showNametag) {
		this.showNametag = showNametag;
		return this;
	}

	public boolean showNametag() {
		return showNametag;
	}

	@Override
	public boolean canFocus(FocusSource source) {
		return source == FocusSource.MOUSE_CLICK;
	}

	@Override
	public void parseProperties(UIModel model, Element element, Map<String, Element> children) {
		super.parseProperties(model, element, children);

		UIParsing.apply(children, "scale", UIParsing::parseFloat, this::scale);
		UIParsing.apply(children, "look-at-cursor", UIParsing::parseBool, this::lookAtCursor);
		UIParsing.apply(children, "mouse-rotation", UIParsing::parseBool, this::allowMouseRotation);
		UIParsing.apply(children, "scale-to-fit", UIParsing::parseBool, this::scaleToFit);
	}

	public static PlayerComponent parse(Element element) {
		return new PlayerComponent(Sizing.content());
	}
}
