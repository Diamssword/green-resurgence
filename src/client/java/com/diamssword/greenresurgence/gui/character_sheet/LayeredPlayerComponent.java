package com.diamssword.greenresurgence.gui.character_sheet;

import com.diamssword.greenresurgence.gui.components.PlayerComponent;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.wispforest.owo.ui.core.OwoUIDrawContext;
import io.wispforest.owo.ui.core.Sizing;
import io.wispforest.owo.util.pond.OwoEntityRenderDispatcherExtension;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class LayeredPlayerComponent extends PlayerComponent {
	protected final LayeredPlayer renderer;

	protected LayeredPlayerComponent(Sizing sizing, AbstractClientPlayer entity) {
		super(sizing, entity);
		var mc = Minecraft.getInstance();
		EntityRendererProvider.Context context = new EntityRendererProvider.Context(mc.getEntityRenderDispatcher(), mc.getItemRenderer(), mc.getBlockRenderer(), mc.getEntityRenderDispatcher().getItemInHandRenderer(), mc.getResourceManager(), mc.getEntityModels(), mc.font);
		renderer = new LayeredPlayer(context, true);
	}

	protected LayeredPlayerComponent(Sizing sizing) {
		this(sizing, new RemotePlayer(Minecraft.getInstance().level, new GameProfile(Minecraft.getInstance().player.getGameProfile().getId(), "")) {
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
		this.render(0, 0, 0, 0, 0, matrices, this.entityBuffers, LightTexture.FULL_BRIGHT);
		this.dispatcher.setRenderShadow(true);
		this.entityBuffers.endBatch();
		Lighting.setupFor3DItems();

		matrices.popPose();

		dispatcher.owo$setCounterRotate(false);
		dispatcher.owo$setShowNametag(true);
	}

	public void render(double x, double y, double z, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {


		try {
			Vec3 vec3d = renderer.getRenderOffset((AbstractClientPlayer) entity, tickDelta);
			double d = x + vec3d.x();
			double e = y + vec3d.y();
			double f = z + vec3d.z();
			matrices.pushPose();
			matrices.translate(d, e, f);
			renderer.render((AbstractClientPlayer) entity, yaw, tickDelta, matrices, vertexConsumers, light);


			matrices.translate(-vec3d.x(), -vec3d.y(), -vec3d.z());


			matrices.popPose();
		} catch(Throwable var24) {
			CrashReport crashReport = CrashReport.forThrowable(var24, "Rendering entity in gui");
			CrashReportCategory crashReportSection = crashReport.addCategory("Entity being rendered");
			entity.fillCrashReportCategory(crashReportSection);
			CrashReportCategory crashReportSection2 = crashReport.addCategory("Renderer details");
			crashReportSection2.setDetail("Assigned renderer", renderer);
			crashReportSection2.setDetail("Rotation", yaw);
			crashReportSection2.setDetail("Delta", tickDelta);
			throw new ReportedException(crashReport);
		}
	}

	public LayeredPlayer getRenderer() {
		return renderer;
	}
}
