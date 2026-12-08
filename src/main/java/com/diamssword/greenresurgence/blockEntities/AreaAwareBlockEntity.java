package com.diamssword.greenresurgence.blockEntities;

import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.faction.perimeter.FactionArea;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.IGridDependant;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class AreaAwareBlockEntity extends BlockEntity implements IGridDependant {
	private FactionArea cachedArea;

	public AreaAwareBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public Optional<FactionArea> getArea() {
		return Optional.ofNullable(cachedArea);
	}

	public void setCachedArea(FactionArea area) {
		this.cachedArea = area;
	}

	protected void checkForArea(boolean force) {
		if(level != null && !level.isClientSide && (force || level.getGameTime() % 40 == 0)) {
			cachedArea = Components.BASE_LIST.get(level).getAreaAt(worldPosition).orElse(null);
		}
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
		checkForArea(true);
	}

	@Override
	public void updateGrid() {

		getArea().ifPresent(s -> {
			s.getEnergyStorage().editCapacity(worldPosition, getCapacity());
			s.getEnergyStorage().editIOPerSecond(worldPosition, getIO());
		});
	}
}
