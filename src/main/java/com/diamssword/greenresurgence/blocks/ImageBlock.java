package com.diamssword.greenresurgence.blocks;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.blockEntities.ImageBlockEntity;
import com.diamssword.greenresurgence.blockEntities.ModBlockEntity;
import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.GuiPackets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ImageBlock extends ModBlockEntity<ImageBlockEntity> implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final DirectionProperty FACING=BlockStateProperties.FACING;
    public static final VoxelShape SHAPE_D= Block.box(0,0,0,16,1,16);
    public static final VoxelShape SHAPE_U=Block.box(0,15,0,16,16,16);
    public static final VoxelShape SHAPE_N=Block.box(0,0,15,16,16,16);
    public static final VoxelShape SHAPE_S=Block.box(0,0,0,16,16,1);
    public static final VoxelShape SHAPE_E= Block.box(0,0,0,1,16,16);
    public static final VoxelShape SHAPE_W= Block.box(15,0,0,16,16,16);
    public ImageBlock(Properties settings) {
        super(settings);
        this.defaultBlockState().setValue(FACING,Direction.NORTH).setValue(WATERLOGGED,false);

    }
    @Override
    public ResourceLocation getCustomBlockEntityName()
    {
        return GreenResurgence.asRessource("image_block");
    }
    @Override
    public Class<ImageBlockEntity> getBlockEntityClass() {
        return ImageBlockEntity.class;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter world, List<Component> tooltip, TooltipFlag options) {
        CompoundTag nbtCompound = BlockItem.getBlockEntityData(stack);
        if(nbtCompound !=null) {
            if (nbtCompound.contains("rotation")) {
                tooltip.add(Component.literal("Rotation: "+nbtCompound.getFloat("rotation")));
            }
            if (nbtCompound.contains("sizeX")) {
                tooltip.add(Component.literal("Taille: "+nbtCompound.getFloat("sizeX")+"x"+nbtCompound.getFloat("sizeY")));
            }
            if (nbtCompound.contains("content")) {
                String str=nbtCompound.getString("content");
                if(str.length()>50)
                    str=str.substring(0,47)+"...";
                tooltip.add(Component.literal("URL: "+str));
            }
        }

    }
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());

        return this.defaultBlockState().setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER).setValue(FACING, ctx.getClickedFace());
    }
    @Deprecated
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        switch (state.getValue(FACING))
        {
            case DOWN -> {
                return  SHAPE_U;
            }
            case UP -> {
                return SHAPE_D;
            }
            case NORTH -> {
                return SHAPE_N;
            }
            case SOUTH -> {
                return SHAPE_S;
            }
            case WEST -> {
                return SHAPE_W;

            }
            case EAST -> {
                return SHAPE_E;
            }
        }
        return Shapes.block();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
    }
    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
        }
        return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        if (state.getValue(WATERLOGGED)) {
            return Fluids.WATER.getSource(false);
        }
        return super.getFluidState(state);
    }

    public BlockState rotate(BlockState state, Rotation rotation) {
        return (BlockState)state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
    @Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if(!world.isClientSide && player.isCreative())
        {
            Channels.MAIN.serverHandle(player).send(new GuiPackets.GuiPacket(GuiPackets.GUI.ImageBlock,pos));
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

}
