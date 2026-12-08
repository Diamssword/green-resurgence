package com.diamssword.greenresurgence.blocks;

import com.diamssword.greenresurgence.blockEntities.GeneratorBlockEntity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

public class GeneratorBlock extends ElecGridBlock<GeneratorBlockEntity> {
	public GeneratorBlock(Properties settings) {
		super(settings);
		this.setTickerFactory((p, w) -> GeneratorBlockEntity::tick);
	}

	@Override
	public Class<GeneratorBlockEntity> getBlockEntityClass() {
		return GeneratorBlockEntity.class;
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

}
