package com.diamssword.greenresurgence.blocks;

import com.diamssword.greenresurgence.blockEntities.ModBlockEntity;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.faction.perimeter.FactionArea;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.IGridDependant;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.TerrainEnergyStorage;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public abstract class ElecGridBlock<T extends BlockEntity & IGridDependant> extends ModBlockEntity<T> {

	public ElecGridBlock(Properties settings) {
		super(settings);
	}

	public int getIO(Level world, BlockPos pos) {
		return getBlockEntity(pos, world).getIO();
	}

	public long getCapacity(Level world, BlockPos pos) {
		return getBlockEntity(pos, world).getCapacity();
	}

	public void updateGridStatus(Level world, BlockPos pos) {
		getEStorage(world, pos).ifPresent(s -> {
			s.editCapacity(pos, getCapacity(world, pos));
			s.editIOPerSecond(pos, getIO(world, pos));
		});
	}

	@Override
	public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
		super.setPlacedBy(world, pos, state, placer, itemStack);
		updateGridStatus(world, pos);
	}

	@Override
	public void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
		super.randomTick(state, world, pos, random);
		getEStorage(world, pos).ifPresent(s -> {
			var c = getCapacity(world, pos);
			var i = getIO(world, pos);
			if(c > 0)
				s.editCapacity(pos, c);
			if(i != 0)
				s.editIOPerSecond(pos, i);
		});
	}

	@Override
	public boolean isRandomlyTicking(BlockState state) {
		return true;
	}

	public Optional<TerrainEnergyStorage> getEStorage(Level world, BlockPos pos) {
		return Components.BASE_LIST.get(world).getAreaAt(pos).map(FactionArea::getEnergyStorage);
	}

	@Override
	public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
		if(state.getBlock() != newState.getBlock()) {
			getEStorage(world, pos).ifPresent(s -> {
				s.editCapacity(pos, 0);
				s.editIOPerSecond(pos, 0);
			});
		}
		super.onRemove(state, world, pos, newState, moved);
	}

}
