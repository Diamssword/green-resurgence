package com.diamssword.greenresurgence.blocks.natural;

import com.diamssword.greenresurgence.particles.SporeParticleEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CherryLeavesBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector4f;

public class EgideVines extends LeavesBlock {
	public static final IntegerProperty TOGGLE_STATE = IntegerProperty.create("toggle", 1, 2);

	public EgideVines() {
		super(Properties.of().mapColor(MapColor.SNOW).strength(0.2f).randomTicks().sound(SoundType.CHERRY_LEAVES).noOcclusion().isValidSpawn(Blocks::never).isSuffocating(Blocks::never).isRedstoneConductor(Blocks::never).isViewBlocking(Blocks::never).ignitedByLava().pushReaction(PushReaction.DESTROY).isRedstoneConductor(Blocks::never));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(TOGGLE_STATE);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {

		return super.getStateForPlacement(ctx).setValue(TOGGLE_STATE, ctx.getLevel().getBlockState(ctx.getClickedPos().above()).getBlock() == this ? 2 : 1);
	}

	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if(!world.isClientSide && player.isCreative()) {
			world.setBlock(pos, state.setValue(TOGGLE_STATE, state.getValue(TOGGLE_STATE) == 1 ? 2 : 1), 11);
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
		int i = pos.getX();
		int j = pos.getY();
		int k = pos.getZ();
		BlockPos blockPos = pos.below();
		BlockState blockState1 = world.getBlockState(blockPos);
		if(!CherryLeavesBlock.isFaceFull(blockState1.getCollisionShape(world, blockPos), Direction.UP)) {

			double d = (double) i + random.nextDouble();
			double e = (double) j + 0.7;
			double f = (double) k + random.nextDouble();

			world.addParticle(new SporeParticleEffect(new Vector4f(1, 1, 0.6f, 1), 0.1f), d, e, f, 0.0, -(random.nextDouble() * 0.2f), 0.0);
		}
	/*	BlockPos.Mutable mutable = new BlockPos.Mutable();
		for(int l = 0; l < 2; ++l) {
			mutable.set(i + MathHelper.nextInt(random, -10, 10), j - random.nextInt(10), k + MathHelper.nextInt(random, -10, 10));
			BlockState blockState = world.getBlockState(mutable);
			if(blockState.isFullCube(world, mutable)) continue;
			world.addParticle(new SporeParticleEffect(new Vector4f(1, 1, 1, 0.6f), 0.1f), (double) mutable.getX() + random.nextDouble(), (double) mutable.getY() + random.nextDouble(), (double) mutable.getZ() + random.nextDouble(), 0.0, 0.0, 0.0);
		}
		*/
	}
}
