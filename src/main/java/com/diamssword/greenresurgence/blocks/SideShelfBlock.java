package com.diamssword.greenresurgence.blocks;

import com.diamssword.greenresurgence.containers.Containers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SideShelfBlock extends ShelfBlock {

	public enum Model implements StringRepresentable {
		SINGLE("single"),
		LEFT("left"),
		RIGHT("right"),
		CENTER("center");
		private final String name;

		Model(String name) {
			this.name = name;
		}

		public String toString() {
			return this.name;
		}

		public String getSerializedName() {
			return this.name;
		}
	}

	public static final EnumProperty<Model> MODEL = EnumProperty.create("model", Model.class);

	public SideShelfBlock(Properties settings) {
		super(settings, false);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, MODEL, WATERLOGGED);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
		return this.defaultBlockState().setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER).setValue(MODEL, getModelFor(ctx.getClickedPos(), ctx.getLevel(), ctx.getHorizontalDirection().getOpposite())).setValue(FACING, ctx.getHorizontalDirection().getOpposite());
	}

	private Model getModelFor(BlockPos pos, LevelAccessor world, Direction facing) {
		var axis = facing.getAxis() == Direction.Axis.Z ? Direction.Axis.X : Direction.Axis.Z;
		var left = pos;
		var right = pos;
		if (facing == Direction.SOUTH) {
			left = pos.east();
			right = pos.west();
		} else if (facing == Direction.NORTH) {
			left = pos.west();
			right = pos.east();
		} else if (facing == Direction.EAST) {
			left = pos.north();
			right = pos.south();
		} else {
			left = pos.south();
			right = pos.north();
		}

		var st1 = world.getBlockState(left);
		var bleft = st1.getBlock() == this && st1.getValue(FACING) == facing;
		st1 = world.getBlockState(right);
		var bright = st1.getBlock() == this && st1.getValue(FACING) == facing;
		return bleft && bright ? Model.CENTER : (bleft ? Model.LEFT : (bright ? Model.RIGHT : Model.SINGLE));
	}

	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!world.isClientSide && player.isCreative()) {
			Containers.createHandler(player, pos, (sync, inv, p1) -> new ShelfBlock.ScreenHandler(sync, p1, SideShelfBlock.this.getBlockEntity(pos, world).getContainer()));
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	@Override
	@Deprecated
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return Shapes.block();
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
		if (state.getValue(WATERLOGGED)) {
			world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
		}
		if (direction.get2DDataValue() > -1) {
			return super.updateShape(state, direction, neighborState, world, pos, neighborPos).setValue(MODEL, getModelFor(pos, world, state.getValue(FACING)));
		}
		return state;
	}
}
