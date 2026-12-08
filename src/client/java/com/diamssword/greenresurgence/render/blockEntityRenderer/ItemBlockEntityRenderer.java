package com.diamssword.greenresurgence.render.blockEntityRenderer;

import com.diamssword.greenresurgence.blockEntities.ItemBlockEntity;
import com.diamssword.greenresurgence.blockEntities.LootedBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import org.joml.Quaternionf;

@Environment(EnvType.CLIENT)
public class ItemBlockEntityRenderer implements BlockEntityRenderer<ItemBlockEntity> {

    private final BlockRenderDispatcher blockRenderManager;

    public ItemBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {

        this.blockRenderManager = ctx.getBlockRenderDispatcher();
    }
 
    @Override
    public void render(ItemBlockEntity blockEntity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {


        ItemStack st=blockEntity.getItem();

        Level world = blockEntity.getLevel();

        matrices.pushPose();
        matrices.translate(0.5,0.5,0.5);
        matrices.translate(blockEntity.getPosition().x/20,blockEntity.getPosition().y/20,blockEntity.getPosition().z/20);
        matrices.mulPose(Axis.YP.rotationDegrees((float)blockEntity.getRotation().y));
        matrices.mulPose(Axis.XP.rotationDegrees((float)blockEntity.getRotation().x));
        matrices.mulPose(Axis.ZP.rotationDegrees((float)blockEntity.getRotation().z));
        matrices.scale((float) (0.2*blockEntity.getSize()), (float) (0.2*blockEntity.getSize()), (float) (0.2*blockEntity.getSize()));
        int seed=blockEntity.getBlockPos().getX()+blockEntity.getBlockPos().getY()+blockEntity.getBlockPos().getZ();


        Minecraft.getInstance().getItemRenderer().renderStatic(st, ItemDisplayContext.FIXED,blockEntity.isLightOffset()? getLight(blockEntity):light, OverlayTexture.NO_OVERLAY, matrices, vertexConsumers, world,seed);

        matrices.popPose();
    }

    public final int getLight(ItemBlockEntity te) {
        net.minecraft.world.phys.Vec3 offset = te.getPosition().scale(0.05).add(te.getBlockPos().getX(), te.getBlockPos().getY(), te.getBlockPos().getZ());
        BlockPos blockPos = BlockPos.containing(offset);
        return LightTexture.pack(te.getLevel().getBrightness(LightLayer.BLOCK, blockPos), te.getLevel().getBrightness(LightLayer.SKY, blockPos));
    }


}