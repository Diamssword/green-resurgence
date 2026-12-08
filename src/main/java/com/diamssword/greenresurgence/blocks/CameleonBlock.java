package com.diamssword.greenresurgence.blocks;

import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CameleonBlock extends Block {
	private final boolean vertical;

	public CameleonBlock(boolean vertical) {
		super(FabricBlockSettings.of());
		this.vertical = vertical;
	}

	@Override
	public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean notify) {
		world.scheduleTick(pos, this, 2);
	}

	@Override
	public BlockState updateShape(
			BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos
	) {
		world.scheduleTick(pos, this, 2);
		return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
	}

	@Override
	public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
		List<Direction> dirs = Arrays.stream(Direction.values()).filter(v -> (vertical && v.getAxis().isVertical()) || (!vertical && v.getAxis().isHorizontal())).toList();
		var lsh = new ArrayList<>(dirs);
		Collections.shuffle(lsh);
		for(var l : lsh) {
			var b = world.getBlockState(pos.relative(l));
			if(!b.isAir()) {
				world.setBlockAndUpdate(pos, b);
				return;
			}
		}
		world.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
	}
}
