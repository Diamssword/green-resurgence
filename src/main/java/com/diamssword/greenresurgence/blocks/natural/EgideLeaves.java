package com.diamssword.greenresurgence.blocks.natural;

import com.diamssword.greenresurgence.particles.SporeParticleEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CherryLeavesBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import org.joml.Vector4f;

public class EgideLeaves extends LeavesBlock {

	public EgideLeaves() {
		super(BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.2f).randomTicks().sound(SoundType.CHERRY_LEAVES).noOcclusion().isValidSpawn(Blocks::ocelotOrParrot).isSuffocating(Blocks::never).isViewBlocking(Blocks::never).ignitedByLava().pushReaction(PushReaction.DESTROY).isRedstoneConductor(Blocks::never));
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

			world.addParticle(new SporeParticleEffect(new Vector4f(1, 1, 0.6f, 0.8f), 0.1f), d, e, f, 0.0, -(random.nextDouble() * 0.1f), 0.0);
		}
		BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
		for(int l = 0; l < 2; ++l) {
			mutable.set(i + Mth.nextInt(random, -10, 10), j - random.nextInt(10), k + Mth.nextInt(random, -10, 10));
			BlockState blockState = world.getBlockState(mutable);
			if(blockState.isCollisionShapeFullBlock(world, mutable)) continue;
			world.addParticle(new SporeParticleEffect(new Vector4f(1, 1, 0.6f, 0.8f), 0.1f), (double) mutable.getX() + random.nextDouble(), (double) mutable.getY() + random.nextDouble(), (double) mutable.getZ() + random.nextDouble(), 0.0, 0.0, 0.0);
		}
	}
}
