package com.diamssword.greenresurgence.blocks;

import com.diamssword.greenresurgence.blockEntities.DeployableMachineBlockEntity;
import com.diamssword.greenresurgence.blockEntities.ModBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DeployableMachineBlock extends ModBlockEntity<DeployableMachineBlockEntity> {

	public DeployableMachineBlock(Properties settings) {
		super(settings);
		this.setTickerFactory((w, s) -> w.isClientSide ? DeployableMachineBlockEntity::tickClient : DeployableMachineBlockEntity::tick);
	}

	@Override
	public Class<DeployableMachineBlockEntity> getBlockEntityClass() {
		return DeployableMachineBlockEntity.class;
	}

	@Override
	public boolean propagatesSkylightDown(BlockState state, BlockGetter world, BlockPos pos) {
		return true;
	}

	@Override
	public boolean useShapeForLightOcclusion(BlockState state) {
		return true;
	}

	@Override
	public float getShadeBrightness(BlockState state, BlockGetter world, BlockPos pos) {
		return 0f;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {

		DeployableMachineBlockEntity et = getBlockEntity(pos, world);
		if(et != null && et.getDisplayBlock() != null) {
			return et.getDisplayBlock().getShape(world, pos, context);
		}

		return Shapes.block();
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		DeployableMachineBlockEntity et = getBlockEntity(pos, world);
		if(et != null && et.getDisplayBlock() != null) {
			return getBlockEntity(pos, world).getDisplayBlock().getCollisionShape(world, pos, context).move(0, -0.01, 0);
		}
		return Shapes.block();
	}

	@Override
	public VoxelShape getBlockSupportShape(BlockState state, BlockGetter world, BlockPos pos) {
		DeployableMachineBlockEntity et = getBlockEntity(pos, world);
		if(et != null && et.getDisplayBlock() != null) {
			return getBlockEntity(pos, world).getDisplayBlock().getBlockSupportShape(world, pos);
		}
		return Shapes.block();
	}

	@Override
	public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		DeployableMachineBlockEntity et = getBlockEntity(pos, world);
		if(et != null) {
			return et.getDisplayBlock().getVisualShape(world, pos, context);
		}
		return Shapes.block();
	}

}
