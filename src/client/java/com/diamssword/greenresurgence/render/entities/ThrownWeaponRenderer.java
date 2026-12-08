package com.diamssword.greenresurgence.render.entities;

import com.diamssword.greenresurgence.entities.ThrownWeaponEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;

public class ThrownWeaponRenderer extends EntityRenderer<ThrownWeaponEntity> {

	public ThrownWeaponRenderer(EntityRendererProvider.Context ctx) {
		super(ctx);
	}

	@Override
	public void render(ThrownWeaponEntity itemEntity, float f, float g, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int i) {

		matrixStack.pushPose();
		var stack = itemEntity.getPickupItem();
		matrixStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(g, itemEntity.yRotO, itemEntity.getYRot()) - 90.0F));
		matrixStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(g, itemEntity.xRotO, itemEntity.getXRot()) + 90.0F));
		//matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(itemEntity.getBodyYaw()));
		//matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(75f));
		matrixStack.translate(0, 0f, -0.05);
		Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, i, OverlayTexture.NO_OVERLAY, matrixStack, vertexConsumerProvider, itemEntity.level(), 0);

		matrixStack.popPose();
		super.render(itemEntity, f, g, matrixStack, vertexConsumerProvider, i);
	}

	@Override
	public ResourceLocation getTextureLocation(ThrownWeaponEntity entity) {
		return TextureAtlas.LOCATION_BLOCKS;
	}
}
