package com.diamssword.greenresurgence.blocks.natural;

import com.diamssword.greenresurgence.particles.SporeParticleEffect;
import net.minecraft.block.*;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.joml.Vector4f;

public class EgideLeaves extends LeavesBlock {

	public EgideLeaves() {
		super(AbstractBlock.Settings.create().mapColor(MapColor.WHITE).strength(0.2f).ticksRandomly().sounds(BlockSoundGroup.CHERRY_LEAVES).nonOpaque().allowsSpawning(Blocks::canSpawnOnLeaves).suffocates(Blocks::never).blockVision(Blocks::never).burnable().pistonBehavior(PistonBehavior.DESTROY).solidBlock(Blocks::never));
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

			world.addParticle(new SporeParticleEffect(new Vector4f(1, 1, 0.6f, 0.8f), 0.1f), d, e, f, 0.0, -(random.nextDouble() * 0.1f), 0.0);
		}
		BlockPos.Mutable mutable = new BlockPos.Mutable();
		for(int l = 0; l < 2; ++l) {
			mutable.set(i + MathHelper.nextInt(random, -10, 10), j - random.nextInt(10), k + MathHelper.nextInt(random, -10, 10));
			BlockState blockState = world.getBlockState(mutable);
			if(blockState.isFullCube(world, mutable)) continue;
			world.addParticle(new SporeParticleEffect(new Vector4f(1, 1, 0.6f, 0.8f), 0.1f), (double) mutable.getX() + random.nextDouble(), (double) mutable.getY() + random.nextDouble(), (double) mutable.getZ() + random.nextDouble(), 0.0, 0.0, 0.0);
		}
	}
}
