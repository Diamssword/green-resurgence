package com.diamssword.greenresurgence.render.entities;

import com.diamssword.greenresurgence.entities.BackpackEntity;
import com.diamssword.greenresurgence.items.BackPackItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import software.bernie.geckolib.animatable.client.RenderProvider;

public class BackpackEntityRenderer extends EntityRenderer<BackpackEntity> {

	public BackpackEntityRenderer(EntityRendererProvider.Context ctx) {
		super(ctx);
	}

	@Override
	public void render(BackpackEntity itemEntity, float f, float g, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int i) {
		matrixStack.pushPose();
		var stack = itemEntity.getStack();
		if(!stack.isEmpty() && stack.getItem() instanceof BackPackItem) {
			var model1 = RenderProvider.of(stack).getCustomRenderer();
			if(model1 != null) {
				matrixStack.mulPose(Axis.YP.rotationDegrees(itemEntity.getYRot()));
				matrixStack.mulPose(Axis.XP.rotationDegrees(-75f));
				matrixStack.translate(-0.5f, -1.6f, -0.5f);
				model1.renderByItem(stack, ItemDisplayContext.FIXED, matrixStack, vertexConsumerProvider, i, OverlayTexture.NO_OVERLAY);
			}
		} else {
			matrixStack.mulPose(Axis.YP.rotationDegrees(itemEntity.getYRot()));
			matrixStack.mulPose(Axis.XP.rotationDegrees(75f));
			matrixStack.translate(0, 0f, -0.05);
			Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, i, OverlayTexture.NO_OVERLAY, matrixStack, vertexConsumerProvider, itemEntity.level(), 0);

		}
		matrixStack.popPose();
		super.render(itemEntity, f, g, matrixStack, vertexConsumerProvider, i);
	}

	@Override
	public ResourceLocation getTextureLocation(BackpackEntity entity) {
		return TextureAtlas.LOCATION_BLOCKS;
	}
}
