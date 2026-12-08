package com.diamssword.greenresurgence.render.blockEntityRenderer;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.blockEntities.ImageBlockEntity;
import com.diamssword.greenresurgence.blocks.ImageBlock;
import com.diamssword.greenresurgence.render.images.TextureCache;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class ImageBlockEntityRenderer implements BlockEntityRenderer<ImageBlockEntity> {
	private static final ResourceLocation EMPTY_IMAGE = GreenResurgence.asRessource("textures/block/empty_image.png");
	private static final float THICKNESS = 1F / 16F;
	private final BlockRenderDispatcher blockRenderManager;

	public ImageBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {

		this.blockRenderManager = ctx.getBlockRenderDispatcher();
	}

	@Override
	public void render(ImageBlockEntity blockEntity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {

		ResourceLocation id = TextureCache.instance().getImage(blockEntity.getContent());

		renderImage(id, blockEntity, blockEntity.getBlockState().getValue(ImageBlock.FACING), matrices, vertexConsumers, light);

	}

	public static void renderImage(ResourceLocation image, ImageBlockEntity te, Direction facing, PoseStack matrixStack, MultiBufferSource buffer1, int light) {
		matrixStack.pushPose();
		var width = te.getSize().x;
		var height = te.getSize().y;
		float imageRatio = 1F;
		ResourceLocation resourceLocation = EMPTY_IMAGE;
		if (image != null) {
			resourceLocation = image;
			var size = TextureCache.instance().getSize(image);
			if (size != null)
				imageRatio = (float) size.getA() / (float) size.getB();
		}

		//   matrixStack.translate(-0.5D, 0D, -0.5D);
		if (!te.isStretch())
			height = width;
		rotate(facing, matrixStack);

		float frameRatio = width / height;

		float ratio = imageRatio / frameRatio;

		float ratioX;
		float ratioY;

		if (te.isStretch()) {
			ratioX = 0F;
			ratioY = 0F;
		} else {
			if (ratio >= 1F) {
				ratioY = (1F - 1F / ratio) / 2F;
				ratioX = 0F;
			} else {
				ratioX = (1F - ratio) / 2F;
				ratioY = 0F;
			}

			ratioX *= width;
			ratioY *= height;
		}
		matrixStack.translate(te.isOffsetX() ? 0 : 0.5, te.isOffsetY() ? 0 : 0.5, -0.05);
		matrixStack.mulPose(Axis.ZP.rotationDegrees(te.getRotation()));
		matrixStack.translate(-width / 2f, -height / 2f, 0D);
		VertexConsumer builderFront = buffer1.getBuffer(RenderType.entityCutout(resourceLocation));

		// Front
		vertex(builderFront, matrixStack, 0F + ratioX, ratioY, THICKNESS, 0F, 1F, light);
		vertex(builderFront, matrixStack, width - ratioX, ratioY, THICKNESS, 1F, 1F, light);
		vertex(builderFront, matrixStack, width - ratioX, height - ratioY, THICKNESS, 1F, 0F, light);
		vertex(builderFront, matrixStack, ratioX, height - ratioY, THICKNESS, 0F, 0F, light);
		matrixStack.popPose();
	}

	public static void rotate(Direction facing, PoseStack matrixStack) {
		switch (facing) {
			case NORTH:
				matrixStack.translate(1D, 0D, 1D);
				matrixStack.mulPose(Axis.YP.rotationDegrees(180F));
				break;
			case SOUTH:
				break;
			case EAST:
				matrixStack.translate(0D, 0D, 1D);
				matrixStack.mulPose(Axis.YP.rotationDegrees(90F));
				break;
			case WEST:
				matrixStack.translate(1D, 0D, 0D);
				matrixStack.mulPose(Axis.YP.rotationDegrees(270F));
				break;
			case UP:

				matrixStack.translate(0D, 0, 1D);
				matrixStack.mulPose(Axis.XN.rotationDegrees(90F));
				break;
			case DOWN:
				matrixStack.translate(0D, 1, 0D);
				matrixStack.mulPose(Axis.XP.rotationDegrees(90F));
				break;
		}
	}

	private static void vertex(VertexConsumer builder, PoseStack matrixStack, float x, float y, float z, float u, float v, int light) {
		var entry = matrixStack.last();
		Matrix4f matrix4f = entry.pose();
		builder.vertex(matrix4f, x, y, z)
				.color(255, 255, 255, 255)
				.uv(u, v)
				.overlayCoords(OverlayTexture.NO_OVERLAY)
				.uv2(light)
				.normal(entry.normal(), 0F, 0F, -1F)
				.endVertex();

	}


}