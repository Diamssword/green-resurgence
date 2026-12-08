package com.diamssword.greenresurgence.blocks;

import com.diamssword.greenresurgence.blockEntities.CrumbelingBlockEntity;
import com.diamssword.greenresurgence.blockEntities.ModBlockEntity;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class CrumbelingBlock extends ModBlockEntity<CrumbelingBlockEntity> {

	public CrumbelingBlock(Properties settings) {
		super(settings);
		this.setTickerFactory((w, s) -> w.isClientSide ? null : CrumbelingBlockEntity::tick);
	}

	@Override
	public Class<CrumbelingBlockEntity> getBlockEntityClass() {
		return CrumbelingBlockEntity.class;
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
		return 1f;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {

		CrumbelingBlockEntity et = getBlockEntity(pos, world);
		if (et != null && et.getDisplayBlock() != null) {
			return et.getDisplayBlock().getShape(world, pos, context);
		}

		return Shapes.block();
	}

	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (player.isCreative() && !world.isClientSide) {
			var item = player.getMainHandItem();
			if (item.getItem() instanceof BlockItem be) {
				var block = be.getBlock();
				if (block == this)
					return InteractionResult.FAIL;
				var te = getBlockEntity(pos, world);
				if (te.getRealBlock().getBlock() == block) {
					var data = block.getStateDefinition().getProperties().stream().filter(v -> v.getPossibleValues().stream().findAny().get() instanceof Direction).findAny();
					if (data.isPresent()) {
						var curr = te.getRealBlock();
						BlockState blockState = cycle(curr, data.get(), false);
						te.setRealBlock(blockState);
					}
				} else {
					var ctx = new BlockPlaceContext(player, hand, item, hit);
					getBlockEntity(pos, world).setRealBlock(block.getStateForPlacement(ctx));
				}

				return InteractionResult.CONSUME;
			}
		}
		return super.use(state, world, pos, player, hand, hit);
	}

	private static <T extends Comparable<T>> BlockState cycle(BlockState state, Property<T> property, boolean inverse) {
		return state.setValue(property, cycle(property.getPossibleValues(), state.getValue(property), inverse));
	}

	private static <T> T cycle(Iterable<T> elements, @Nullable T current, boolean inverse) {
		return inverse ? Util.findPreviousInIterable(elements, current) : Util.findNextInIterable(elements, current);
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		CrumbelingBlockEntity et = getBlockEntity(pos, world);
		if (et != null && et.getDisplayBlock() != null) {
			return getBlockEntity(pos, world).getDisplayBlock().getCollisionShape(world, pos, context).move(0, -0.01, 0);
		}
		return Shapes.block();
	}

	@Override
	public VoxelShape getBlockSupportShape(BlockState state, BlockGetter world, BlockPos pos) {
		CrumbelingBlockEntity et = getBlockEntity(pos, world);
		if (et != null && et.getDisplayBlock() != null) {
			return getBlockEntity(pos, world).getDisplayBlock().getBlockSupportShape(world, pos);
		}
		return Shapes.block();
	}

	@Override
	public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		CrumbelingBlockEntity et = getBlockEntity(pos, world);
		if (et != null) {
			return et.getRealBlock().getVisualShape(world, pos, context);
		}
		return Shapes.block();
	}

	@Override
	public void onProjectileHit(Level world, BlockState state, BlockHitResult hit, Projectile projectile) {
		this.changeTilt(world, hit.getBlockPos());
	}

	@Override
	public void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
		if (!world.isClientSide) {
			if (isEntityAbove(state, world, pos, entity)) {
				this.changeTilt(world, pos);
			}
		}
	}

	private static boolean isEntityAbove(BlockState state, Level world, BlockPos pos, Entity entity) {
		var shape = state.getCollisionShape(world, pos);
		return entity.onGround() && entity.position().y > shape.max(Direction.Axis.Y);
	}

	private void changeTilt(Level world, BlockPos pos) {
		getBlockEntity(pos, world).triggerBlock();
	}

}
