package com.diamssword.greenresurgence.blockEntities;

import com.diamssword.greenresurgence.systems.multiblock.DeployingMachineInstance;
import com.diamssword.greenresurgence.systems.multiblock.DeployingMachines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class DeployableMachineBlockEntity extends BlockEntity {
	private DeployingMachineInstance machine;
	private DeployingMachineInstance nextMachine;


	public DeployableMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public DeployingMachineInstance getMachine() {
		return machine;
	}

	public void setMachine(DeployingMachineInstance machine) {
		this.machine = machine;
		markChange();
	}

	/**
	 * if 'machine' is a deconstructing instance, this machine will be placed next
	 */
	public void setNextMachine(DeployingMachineInstance machine) {
		this.nextMachine = machine;
		markChange();
	}

	public BlockState getDisplayBlock() {
		return this.machine != null ? this.machine.getMainBlock() : Blocks.AIR.defaultBlockState();
	}


	private void markChange() {
		this.setChanged();
		this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
	}


	@Override
	public void saveAdditional(CompoundTag nbt) {
		if(machine != null) {
			nbt.putString("machine", machine.getParent().id);
			nbt.putInt("direction", machine.direction.get3DDataValue());
			nbt.put("machineExtra", machine.getExtraDatas());
			nbt.putBoolean("deconstructing", machine.isDeconstructing());
		}
		if(nextMachine != null) {

			nbt.putString("nextMachine", nextMachine.getParent().id);
			nbt.put("newMachineExtra", nextMachine.getExtraDatas());
		}
		super.saveAdditional(nbt);
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
		if(nbt.contains("machine") && nbt.contains("direction")) {
			DeployingMachines.instantiate(nbt.getString("machine"), worldPosition, Direction.from3DDataValue(nbt.getInt("direction"))).ifPresent(m -> {
				this.machine = m;
				this.machine.setExtraDatas(nbt.getCompound("machineExtra"));
				this.machine.setDeconstructing(nbt.getBoolean("deconstructing"));
			});
		}
		if(nbt.contains("nextMachine") && nbt.contains("direction")) {
			DeployingMachines.instantiate(nbt.getString("nextMachine"), worldPosition, Direction.from3DDataValue(nbt.getInt("direction"))).ifPresent(m -> {
				this.nextMachine = m;
				this.nextMachine.setExtraDatas(nbt.getCompound("newMachineExtra"));
			});
		}
	}

	@Nullable
	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag() {
		return saveWithoutMetadata();
	}

	public static <T extends BlockEntity> void tick(Level world, BlockPos pos, BlockState blockState, DeployableMachineBlockEntity t) {
		if(t.machine != null) {
			t.machine.tick(world);
			if(t.machine.isFinished()) {
				t.machine.complete(world, t.machine.isDeconstructing() && t.nextMachine != null);
				if(t.nextMachine != null) {
					t.setMachine(t.nextMachine);
					t.setNextMachine(null);
				}
			}
		}
	}

	public static <T extends BlockEntity> void tickClient(Level world, BlockPos pos, BlockState blockState, DeployableMachineBlockEntity t) {
		if(t.machine != null)
			t.machine.tick(world);

	}

}
