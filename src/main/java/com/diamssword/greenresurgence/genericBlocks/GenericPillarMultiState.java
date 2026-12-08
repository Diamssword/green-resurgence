package com.diamssword.greenresurgence.genericBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

public abstract class GenericPillarMultiState extends GenericPillar {
	private IntegerProperty toggled;

	public GenericPillarMultiState(Properties settings, GenericBlockSet.GenericBlockProp props) {
		super(settings, props);
		this.registerDefaultState(this.defaultBlockState().setValue(getToggleProp(), 1));
	}

	public abstract int getPropCount();

	public IntegerProperty getToggleProp() {
		if (toggled == null)
			toggled = IntegerProperty.create("state", 1, getPropCount());
		return toggled;
	}

	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(getToggleProp(), FACING, WATERLOGGED);
	}

	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		super.use(state, world, pos, player, hand, hit);
		var v = state.getValue(getToggleProp());
		v++;
		if (v > getPropCount())
			v = 1;
		world.setBlockAndUpdate(pos, state.setValue(getToggleProp(), v));
		world.playSound(player, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 1.0F, world.getRandom().nextFloat() * 0.1F + (v * 0.1f));
		world.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
		return InteractionResult.SUCCESS;
	}
}
