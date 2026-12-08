package com.diamssword.greenresurgence.blocks;

import com.diamssword.greenresurgence.MBlocks;
import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.blockEntities.DeployableLadderEntity;
import com.diamssword.greenresurgence.blockEntities.ModBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DeployableLadderBlock extends ModBlockEntity<DeployableLadderEntity> {
    public static final DirectionProperty FACING=BlockStateProperties.FACING;
    public static final BooleanProperty MASTER=BooleanProperty.create("master");
    public static final VoxelShape SHAPE_N= Block.box(0,0,5,5,16,11);
    public static final VoxelShape SHAPE_S= Block.box(11,0,5,16,16,11);
    public static final VoxelShape SHAPE_E= Block.box(5,0,0,11,16,5);
    public static final VoxelShape SHAPE_W= Block.box(5,0,11,11,16,16);
    public static final VoxelShape SHAPE_D= Block.box(5,0,5,11,16,11);
    public DeployableLadderBlock(Properties settings) {
        super(settings);
        this.defaultBlockState().setValue(FACING,Direction.NORTH).setValue(MASTER,false);
        this.setTickerFactory((p,w)-> DeployableLadderEntity::tick);
    }

    @Override
    public Class<DeployableLadderEntity> getBlockEntityClass() {
        return DeployableLadderEntity.class;
    }

    @Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if(player.isShiftKeyDown() && state.getValue(MASTER))
        {

            if(!world.isClientSide)
            {
                var st1=getBlockEntity(pos,world).getOriginalState();
                world.setBlockAndUpdate(pos,st1);

                if(!player.addItem(new ItemStack(MItems.REMOVABLE_LADDER)))
                    player.spawnAtLocation(new ItemStack(MItems.REMOVABLE_LADDER));
            }
            SoundType blockSoundGroup = MBlocks.DEPLOYABLE_LADDER.defaultBlockState().getSoundType();
            world.playSound(player, pos, blockSoundGroup.getPlaceSound(), SoundSource.BLOCKS, (blockSoundGroup.getVolume() + 1.0F) / 2.0F, blockSoundGroup.getPitch() * 0.8F);
            world.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player,MBlocks.DEPLOYABLE_LADDER.defaultBlockState()));

            return InteractionResult.CONSUME;
        }
        return super.use(state, world, pos, player, hand, hit);
    }

    @Override
    @Deprecated
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        switch (state.getValue(FACING)) {
            case SOUTH -> {
                return SHAPE_W;
            }
            case WEST -> {
                return SHAPE_N;
            }
            case EAST -> {
                return SHAPE_S;
            }
            case DOWN -> {
                return SHAPE_D;
            }
            default -> {
                return SHAPE_E;
            }
        }
    }
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(MASTER,false).setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, MASTER);
    }

    public BlockState rotate(BlockState state, Rotation rotation) {
        return (BlockState)state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
    @Deprecated
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
}
