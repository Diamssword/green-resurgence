package com.diamssword.greenresurgence.items;

import com.diamssword.greenresurgence.MBlocks;
import com.diamssword.greenresurgence.blocks.DeployableLadderBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.shapes.CollisionContext;

public class DeployableLadder extends Item {
	public DeployableLadder(Properties settings) {
		super(settings);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if(context.getLevel().getBlockState(context.getClickedPos()).getBlock() == MBlocks.DEPLOYABLE_LADDER)
			return InteractionResult.FAIL;
		var pos = context.getClickedPos();
		var dir = context.getHorizontalDirection().getOpposite();
		if(context.getClickedFace() == Direction.DOWN) {
			dir = Direction.DOWN;
			pos = pos.below();
		} else if(context.getClickedFace() == Direction.UP) {

			pos = pos.relative(context.getHorizontalDirection());
		} else {
			pos = pos.relative(context.getClickedFace());
			dir = context.getClickedFace().getOpposite();
		}
		if(Deploy(context.getLevel(), pos, dir)) {
			if(context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild)
				context.getItemInHand().shrink(1);
			SoundType blockSoundGroup = MBlocks.DEPLOYABLE_LADDER.defaultBlockState().getSoundType();
			context.getLevel().playSound(context.getPlayer(), pos, blockSoundGroup.getPlaceSound(), SoundSource.BLOCKS, (blockSoundGroup.getVolume() + 1.0F) / 2.0F, blockSoundGroup.getPitch() * 0.8F);
			context.getLevel().gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(context.getPlayer(), MBlocks.DEPLOYABLE_LADDER.defaultBlockState()));
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.FAIL;
	}

	public static boolean canBeReplaced(Level world, BlockPos pos, BlockState state) {
		if(state.isCollisionShapeFullBlock(world, pos))
			return false;
		if(!state.is(BlockTags.DOORS))
			return !Block.isFaceFull(state.getCollisionShape(world, pos, CollisionContext.empty()), Direction.UP) && !Block.isFaceFull(state.getCollisionShape(world, pos, CollisionContext.empty()), Direction.DOWN);
		return false;
	}

	private boolean Deploy(Level world, BlockPos pos, Direction orientation) {
		var state = world.getBlockState(pos);
		if(!canBeReplaced(world, pos, state) || pos.getY() < -63 || state.getBlock() == MBlocks.DEPLOYABLE_LADDER || state.hasBlockEntity())
			return false;
		world.setBlockAndUpdate(pos, MBlocks.DEPLOYABLE_LADDER.defaultBlockState().setValue(DeployableLadderBlock.FACING, orientation).setValue(DeployableLadderBlock.MASTER, true));
		MBlocks.DEPLOYABLE_LADDER.getBlockEntity(pos, world).setOriginalState(state);
		return true;
	}
}
