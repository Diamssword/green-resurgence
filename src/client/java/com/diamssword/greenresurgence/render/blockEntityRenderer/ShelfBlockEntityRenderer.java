package com.diamssword.greenresurgence.render.blockEntityRenderer;

import com.diamssword.greenresurgence.blockEntities.ItemBlockEntity;
import com.diamssword.greenresurgence.blockEntities.LootableShelfEntity;
import com.diamssword.greenresurgence.blocks.ShelfBlock;
import com.diamssword.greenresurgence.genericBlocks.DoorLongBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.spongepowered.asm.mixin.Debug;

import java.util.Random;

@Environment(EnvType.CLIENT)
public class ShelfBlockEntityRenderer implements BlockEntityRenderer<LootableShelfEntity> {

    private final BlockRenderDispatcher blockRenderManager;

    public ShelfBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {

        this.blockRenderManager = ctx.getBlockRenderDispatcher();
    }
    @Override
    public void render(LootableShelfEntity blockEntity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {


        ItemStack st=blockEntity.getItem();
    //    st=new ItemStack(Blocks.STONE);
        Level world = blockEntity.getLevel();
        if(st.getItem() instanceof BlockItem)
        {
            var block=((BlockItem)st.getItem()).getBlock();

        matrices.pushPose();
        var scale=0.8f;
        matrices.scale(scale,scale,scale);
        var off=(1f-scale)/2f;
        matrices.translate(off,off*2,off);
        Minecraft.getInstance().getBlockRenderer().renderBatched(getBlockState(block,st,blockEntity.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING)),blockEntity.getBlockPos(),world,matrices,vertexConsumers.getBuffer(RenderType.translucent()),false,world.random);



        matrices.popPose();
        }
        else
        {
            matrices.pushPose();
            int seed=blockEntity.getBlockPos().getX()+blockEntity.getBlockPos().getY()+blockEntity.getBlockPos().getZ();
            var scale=0.5f;
            matrices.translate(0.5f,0.45f,0.5f);
            matrices.mulPose(Axis.YP.rotationDegrees(blockEntity.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot()));
            matrices.scale(scale,scale,scale);
            Minecraft.getInstance().getItemRenderer().renderStatic(st, ItemDisplayContext.FIXED,light, OverlayTexture.NO_OVERLAY, matrices, vertexConsumers, world,seed);
            if(st.getCount()>1)
            {
                for (int i = 0; i < Math.min(st.getCount(),6); i++) {
                    matrices.translate(-0.2f+(i*0.1f),0,0.001f+(i*0.001f));
                    Minecraft.getInstance().getItemRenderer().renderStatic(st, ItemDisplayContext.FIXED,light, OverlayTexture.NO_OVERLAY, matrices, vertexConsumers, world,seed);
                }
            }
            matrices.popPose();
        }
    }
    private BlockState getBlockState(Block block, ItemStack stackinfos, Direction facing)
    {
        var st=block.defaultBlockState();
        if(st.getProperties().contains(BlockStateProperties.FACING))
        {
            st=st.setValue(BlockStateProperties.FACING,facing);
        }
        else if(st.getProperties().contains(BlockStateProperties.AXIS))
        {
            st=st.setValue(BlockStateProperties.AXIS,facing.getAxis());
        }
        else if(st.getProperties().contains(BlockStateProperties.HORIZONTAL_FACING))
        {
            st=st.setValue(BlockStateProperties.HORIZONTAL_FACING,facing);
        }
        if(stackinfos.getCount() >1)
        {
            for (var p:st.getProperties()) {
               if(p instanceof IntegerProperty)
               {
                   IntegerProperty p1= (IntegerProperty) p;
                   var l=p1.getPossibleValues().size();
                   var min=p1.getPossibleValues().stream().findFirst();
                   if(stackinfos.getCount()>=min.get())
                   {
                       var c=Math.min(stackinfos.getCount(),min.get()+l-1);
                       st=st.setValue(p1,c);
                   }
                   break;
               }
            }
        }
       return st;
    }


}