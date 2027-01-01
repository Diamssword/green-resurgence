package com.diamssword.greenresurgence.blocks.natural;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WitherRoseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class RedSmokeFlower extends WitherRoseBlock {
	public RedSmokeFlower() {

		super(MobEffects.WITHER, Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.GRASS).offsetType(OffsetType.XZ).pushReaction(PushReaction.DESTROY));
	}

	public boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
		return true;
	}
}
