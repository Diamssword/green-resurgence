package com.diamssword.greenresurgence.blocks;

import com.diamssword.greenresurgence.MBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class NanoGeneratorBlock extends Block {
	public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final VoxelShape POLE = Block.box(6, 0, 6, 10, 16, 10);
	public static final VoxelShape SMALL = Block.box(3, 0, 3, 13, 10, 13);

	public static final VoxelShape SIDE_E = Block.box(0, 0, 0, 16, 16, 8);
	public static final VoxelShape SIDE_W = Block.box(0, 0, 8, 16, 16, 16);
	public static final VoxelShape SIDE_N = Block.box(0, 0, 0, 8, 16, 16);
	public static final VoxelShape SIDE_S = Block.box(8, 0, 0, 16, 16, 16);

	public enum HITBOX {
		big,
		small,
		pole,
		side,
		side_revert
	}

	public final HITBOX hitbox;

	public NanoGeneratorBlock(Properties settings, HITBOX hitbox) {
		super(settings.strength(-1.0f, 3600000.0f).noLootTable().isValidSpawn(Blocks::never));
		this.hitbox = hitbox;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Deprecated
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		switch(hitbox) {
			case big -> {
				return Shapes.block();
			}
			case pole -> {
				return POLE;
			}
			case small -> {
				return SMALL;
			}
			case side -> {
				return switch(state.getValue(FACING)) {
					case EAST -> SIDE_E;
					case WEST -> SIDE_W;
					case NORTH -> SIDE_N;
					default -> SIDE_S;
				};
			}
			case side_revert -> {
				return switch(state.getValue(FACING)) {
					case EAST -> SIDE_W;
					case WEST -> SIDE_E;
					case NORTH -> SIDE_S;
					default -> SIDE_N;
				};
			}
		}
		return Shapes.block();
	}

	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if(this == MBlocks.NANOTEK_GENERATOR_COMPUTER)
			world.getBlockState(pos.above()).use(world, player, hand, hit.withPosition(pos.above()));
		return super.use(state, world, pos, player, hand, hit);
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	public boolean propagatesSkylightDown(BlockState state, BlockGetter world, BlockPos pos) {
		return true;
	}

	@Override
	public boolean useShapeForLightOcclusion(BlockState state) {
		return true;
	}

	@Override
	public float getShadeBrightness(BlockState state, BlockGetter world, BlockPos pos) {
		return 1f;
	}
}
