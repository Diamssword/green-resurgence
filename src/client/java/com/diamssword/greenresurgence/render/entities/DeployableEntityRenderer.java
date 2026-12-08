package com.diamssword.greenresurgence.render.entities;

import com.diamssword.greenresurgence.entities.deployable.DeployableEntity;
import com.diamssword.greenresurgence.render.deployables.DeployableRenders;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

public class DeployableEntityRenderer extends EntityRenderer<DeployableEntity> {

	public DeployableEntityRenderer(EntityRendererProvider.Context ctx) {
		super(ctx);
	}

	@Override
	public void render(DeployableEntity entity, float f, float g, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int i) {
		var dep = entity.getDeployable();
		if(dep != null) {
			matrixStack.pushPose();
			DeployableRenders.getRenderer(dep.id).render(dep, f, g, matrixStack, vertexConsumerProvider, i);
			matrixStack.popPose();
		}

		super.render(entity, f, g, matrixStack, vertexConsumerProvider, i);
	}

	@Override
	public ResourceLocation getTextureLocation(DeployableEntity entity) {
		return TextureAtlas.LOCATION_BLOCKS;
	}
}
