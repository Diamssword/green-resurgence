package com.diamssword.greenresurgence.gui.components;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.math.Axis;
import io.wispforest.owo.ui.component.EntityComponent;
import io.wispforest.owo.ui.core.OwoUIDrawContext;
import io.wispforest.owo.ui.core.Sizing;
import io.wispforest.owo.ui.parsing.UIModelParsingException;
import io.wispforest.owo.ui.parsing.UIParsing;
import io.wispforest.owo.util.pond.OwoEntityRenderDispatcherExtension;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;
import org.w3c.dom.Element;

public class BetterEntityComponent<E extends Entity> extends EntityComponent<E> {

	protected float mouseRotationY = 0;

	protected BetterEntityComponent(Sizing sizing, E entity) {
		super(sizing, entity);
	}

	protected BetterEntityComponent(Sizing sizing, EntityType<E> type, @Nullable CompoundTag nbt) {
		super(sizing, type, nbt);
	}

	@Override
	public void draw(OwoUIDrawContext context, int mouseX, int mouseY, float partialTicks, float delta) {
		var matrices = context.pose();
		matrices.pushPose();

		matrices.translate(x + this.width / 2f, y + this.height / 2f, 100);
		matrices.scale(75 * this.scale * this.width / 64f, -75 * this.scale * this.height / 64f, 75 * this.scale);

		matrices.translate(0, entity.getBbHeight() / -2f, 0);

		this.transform.accept(matrices);

		if(this.lookAtCursor) {
			float xRotation = (float) Math.toDegrees(Math.atan((mouseY - this.y - this.height / 2f) / 40f));
			float yRotation = (float) Math.toDegrees(Math.atan((mouseX - this.x - this.width / 2f) / 40f));

			if(this.entity instanceof LivingEntity living) {
				living.yHeadRotO = -yRotation;
			}

			this.entity.yRotO = -yRotation;
			this.entity.xRotO = xRotation * .65f;

			// We make sure the xRotation never becomes 0, as the lighting otherwise becomes very unhappy
			if(xRotation == 0) xRotation = .1f;
			matrices.mulPose(Axis.XP.rotationDegrees(xRotation * .15f));
			matrices.mulPose(Axis.YP.rotationDegrees(yRotation * .15f));
		} else {
			matrices.mulPose(Axis.XP.rotationDegrees(35 + this.mouseRotationY));
			matrices.mulPose(Axis.YP.rotationDegrees(-45 + this.mouseRotation));
		}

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
			this.mouseRotationY += deltaY;
			super.onMouseDrag(mouseX, mouseY, deltaX, deltaY, button);
			return true;
		} else {
			return super.onMouseDrag(mouseX, mouseY, deltaX, deltaY, button);
		}
	}

	public static EntityComponent<?> parse(Element element) {
		UIParsing.expectAttributes(element, "type");
		var entityId = UIParsing.parseIdentifier(element.getAttributeNode("type"));
		var entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(entityId).orElseThrow(() -> new UIModelParsingException("Unknown entity type " + entityId));

		CompoundTag nbt = null;
		if(element.hasAttribute("nbt")) {
			try {
				nbt = TagParser.parseTag(element.getAttribute("nbt"));
			} catch(CommandSyntaxException cse) {
				throw new UIModelParsingException("Invalid NBT compound", cse);
			}
		}

		return new BetterEntityComponent<>(Sizing.content(), entityType, nbt);
	}

}
