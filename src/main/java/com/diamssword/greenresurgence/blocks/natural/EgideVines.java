package com.diamssword.greenresurgence.blocks.natural;

import com.diamssword.greenresurgence.particles.SporeParticleEffect;
import net.minecraft.block.*;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.joml.Vector4f;

public class EgideVines extends LeavesBlock {
	public static final IntProperty TOGGLE_STATE = IntProperty.of("toggle", 1, 2);

	public EgideVines() {
		super(Settings.create().mapColor(MapColor.WHITE).strength(0.2f).ticksRandomly().sounds(BlockSoundGroup.CHERRY_LEAVES).nonOpaque().allowsSpawning(Blocks::never).suffocates(Blocks::never).solidBlock(Blocks::never).blockVision(Blocks::never).burnable().pistonBehavior(PistonBehavior.DESTROY).solidBlock(Blocks::never));
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		super.appendProperties(builder);
		builder.add(TOGGLE_STATE);
	}

	@Override
	public BlockState getPlacementState(ItemPlacementContext ctx) {

		return super.getPlacementState(ctx).with(TOGGLE_STATE, ctx.getWorld().getBlockState(ctx.getBlockPos().up()).getBlock() == this ? 2 : 1);
	}

	@Override
	public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
		if(!world.isClient && player.isCreative()) {
			world.setBlockState(pos, state.with(TOGGLE_STATE, state.get(TOGGLE_STATE) == 1 ? 2 : 1), 11);
			return ActionResult.SUCCESS;
		}
		return ActionResult.SUCCESS;
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return VoxelShapes.empty();
	}

	@Override
	public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
		int i = pos.getX();
		int j = pos.getY();
		int k = pos.getZ();
		BlockPos blockPos = pos.down();
		BlockState blockState1 = world.getBlockState(blockPos);
		if(!CherryLeavesBlock.isFaceFullSquare(blockState1.getCollisionShape(world, blockPos), Direction.UP)) {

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
