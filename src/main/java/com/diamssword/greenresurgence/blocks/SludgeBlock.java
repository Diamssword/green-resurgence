package com.diamssword.greenresurgence.blocks;

import com.google.common.collect.ImmutableList;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SludgeBlock extends Block {
	public static final IntegerProperty LEVEL = BlockStateProperties.LEVEL_FLOWING;
	public static final BooleanProperty BOTTOM = BlockStateProperties.BOTTOM;
	public static final ImmutableList<Direction> FLOW_DIRECTIONS = ImmutableList.of(Direction.DOWN, Direction.SOUTH, Direction.NORTH, Direction.EAST, Direction.WEST);

	public SludgeBlock(Properties settings) {
		super(settings);

		this.registerDefaultState((BlockState) ((BlockState) this.stateDefinition.any()).setValue(LEVEL, 8).setValue(BOTTOM, false));
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return super.getStateForPlacement(ctx);
	}

	public boolean shouldBeBottom(LevelAccessor world, BlockPos pos, BlockState state) {
		if(!state.isAir() && state.canBeReplaced()) {
			return true;
		}
		if(Block.isFaceFull(state.getCollisionShape(world, pos), Direction.UP)) {
			return false;
		}
		return true;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LEVEL, BOTTOM);
	}

	@Override
	public boolean isPathfindable(BlockState state, BlockGetter world, BlockPos pos, PathComputationType type) {
		return true;
	}


	@Override
	public boolean skipRendering(BlockState state, BlockState stateFrom, Direction direction) {
		if(state.getBlock() == stateFrom.getBlock())
			return state.getValue(LEVEL) <= stateFrom.getValue(LEVEL);
		return super.skipRendering(state, stateFrom, direction);
	}

	@Override
	public boolean isRandomlyTicking(BlockState state) {
		return true;
	}

	@Override
	public void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
		boolean b = false;
		var level = state.getValue(LEVEL);
		var isBot = state.getValue(BOTTOM);
		if(level > 1) {
			for(Direction direction : Direction.Plane.HORIZONTAL) {
				var accept = getClosestHeightBlock(world, isBot ? pos.below() : pos, direction);
				if(accept != null) {
					if(accept.getB().getBlock() == this) {
						var l = accept.getB().getValue(LEVEL);
						if(l < level - 1) {
							world.setBlockAndUpdate(accept.getA(), accept.getB().setValue(LEVEL, Math.max(level - 2, 1)).setValue(BOTTOM, shouldBeBottom(world, accept.getA().below(), world.getBlockState(accept.getA().below()))));
						}
					} else {
						var bt = shouldBeBottom(world, accept.getA().below(), accept.getB());
						if(world.getBlockState(accept.getA()).isAir() && (bt || accept.getA().getY() <= pos.getY()))
							world.setBlockAndUpdate(accept.getA(), this.defaultBlockState().setValue(LEVEL, Math.max(level - 2, 1)).setValue(BOTTOM, bt));
					}
					b = true;
				}
			}
		}
		if(b || random.nextFloat() > 0.9f) {
			if(level - 1 < 1)
				world.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
			else
				world.setBlockAndUpdate(pos, state.setValue(LEVEL, level - 1).setValue(BOTTOM, shouldBeBottom(world, pos.below(), world.getBlockState(pos.below()))));
			if(!world.isClientSide)
				world.playSound(null, pos, SoundEvents.STRIDER_STEP_LAVA, SoundSource.BLOCKS);
		}
		world.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), pos.getX() + 0.5, pos.getY() + 0.5f - (isBot ? 1 : 0), pos.getZ() + 0.5f, 10, 0, 0, 0, 1);
	}

	private Tuple<BlockPos, BlockState> getClosestHeightBlock(ServerLevel world, BlockPos origin, Direction direction) {
		var f = origin.relative(direction);
		for(int i = 0; i < 32; i++) {
			var v = f.offset(0, -i, 0);
			var st = world.getBlockState(v);
			if(st.getBlock() == this) {
				return new Tuple<>(v, st);
			} else if(!st.isAir()) {
				return new Tuple<>(v.above(), st);
			}
		}


		return null;
	}

	@Override
	public void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
		var lev = state.getValue(LEVEL);
		var b = state.getValue(BOTTOM);
		var l = pos.getY() + ((float) lev / 16f) + 0.2;
		if(b)
			l -= 0.5;
		if(entity.getY() <= l) {
			var d = entity.fallDistance;
			entity.makeStuckInBlock(state, new Vec3(0.8, 0.5f, 0.8));
			if(lev < 7)
				entity.fallDistance = d;
		}
	}


	@Override
	public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
		return Collections.emptyList();
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}
}
