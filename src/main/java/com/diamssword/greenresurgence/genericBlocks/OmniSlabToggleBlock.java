package com.diamssword.greenresurgence.genericBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

public class OmniSlabToggleBlock extends OmniSlabBlock {
	public static final EnumProperty<Direction> TYPE = BlockStateProperties.FACING;
	public static final BooleanProperty TOGGLE = BlockStateProperties.OPEN;

	public OmniSlabToggleBlock(Properties settings, boolean carpet, boolean passthrough) {
		super(settings, carpet, passthrough);
		this.registerDefaultState(this.defaultBlockState().setValue(TOGGLE, false).setValue(WATERLOGGED, false));
	}

	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(TOGGLE, TYPE, WATERLOGGED);
	}

	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		world.setBlockAndUpdate(pos, state.setValue(TOGGLE, !state.getValue(TOGGLE)));
		boolean b = state.getValue(TOGGLE);
		world.playSound(player, pos, b ? SoundEvents.WOODEN_TRAPDOOR_CLOSE : SoundEvents.WOODEN_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.0F, world.getRandom().nextFloat() * 0.1F + 0.9F);
		world.gameEvent(player, b ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
		return InteractionResult.SUCCESS;
	}

}

