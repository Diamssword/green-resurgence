package com.diamssword.greenresurgence.systems.multiblock;

import com.diamssword.greenresurgence.MBlocks;
import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.blockEntities.DeployableMachineBlockEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class DeployingMachines {
	private static final Map<String, DeployingMachineDefinition> machines = new HashMap<>();


	public static String register(DeployingMachineDefinition def) {
		machines.put(def.id, def);
		return def.id;
	}

	public static Optional<DeployingMachineDefinition> get(String id) {
		return Optional.ofNullable(machines.get(id));
	}

	public static Optional<DeployingMachineInstance> instantiate(String id, BlockPos pos, Direction dir) {
		return get(id).map(d -> new DeployingMachineInstance(d, dir, pos));
	}

	public static DeployableMachineBlockEntity placeMachine(Level world, BlockPos pos, DeployingMachineInstance machineInstance) {
		world.setBlockAndUpdate(pos, MBlocks.DEPLOYABLE_MACHINE_BLOCK.defaultBlockState());
		var te = MBlocks.DEPLOYABLE_MACHINE_BLOCK.getBlockEntity(pos, world);
		te.setMachine(machineInstance);
		return te;
	}

	public static final String GENERATOR_T1 = DeployingMachines.register(new DeployingMachineDefinition("generator_t1") {
		@Override
		public void onBlockDeployed(Level world, BlockPos pos, BlockState state, CompoundTag extrasData) {
			if(state.getBlock() == MBlocks.NANOTEK_GENERATOR_RELAY && !world.isClientSide) {
				try {
					if(extrasData.contains("faction"))
						MBlocks.NANOTEK_GENERATOR_RELAY.getBlockEntity(pos, world).setFaction(extrasData.getUUID("faction"));
				} catch(IllegalArgumentException e) {
					e.printStackTrace();
				}

			}
		}

		@Override
		public void onMachineDeconstructed(Level world, BlockPos worldPos, CompoundTag extraDatas) {
			if(!extraDatas.getBoolean("isUpgrading"))
				world.addFreshEntity(new ItemEntity(world, worldPos.getX() + 0.5d, worldPos.getY() + 0.5d, worldPos.getZ() + 0.5d, MItems.CLAIM_PLACER.getDefaultInstance().copy()));
		}
	}.add(0, MBlocks.NANOTEK_GENERATOR_RELAY, new BlockPos(0, 0, 0), new BlockPos(0, 0, 0), 0)
			.add(1, MBlocks.NANOTEK_GENERATOR_BIG_ANTENNA, new BlockPos(0, 0, 0), new BlockPos(0, 1, 0), 20));
	public static final String GENERATOR_T3 = DeployingMachines.register(new DeployingMachineDefinition("generator_t3") {
		@Override
		public void onBlockDeployed(Level world, BlockPos pos, BlockState state, CompoundTag extrasData) {
			if(state.getBlock() == MBlocks.NANOTEK_GENERATOR_RELAY && !world.isClientSide) {
				try {
					var te = MBlocks.NANOTEK_GENERATOR_RELAY.getBlockEntity(pos, world);
					if(extrasData.contains("faction"))
						te.setFaction(extrasData.getUUID("faction"));
					te.setTier(extrasData.getInt("level"));
				} catch(IllegalArgumentException e) {
					e.printStackTrace();
				}

			}
		}

		@Override
		public void onMachineDeconstructed(Level world, BlockPos worldPos, CompoundTag extraDatas) {
			if(!extraDatas.getBoolean("isUpgrading")) {
				world.addFreshEntity(new ItemEntity(world, worldPos.getX() + 0.5d, worldPos.getY() + 0.5d, worldPos.getZ() + 0.5d, new ItemStack(Items.DIAMOND, 2)));
				world.addFreshEntity(new ItemEntity(world, worldPos.getX() + 0.5d, worldPos.getY() + 0.5d, worldPos.getZ() + 0.5d, MItems.CLAIM_PLACER.getDefaultInstance().copy()));
			}
		}
	}.add(0, MBlocks.NANOTEK_GENERATOR_COMPUTER, new BlockPos(0, 0, 0), new BlockPos(0, 0, 0), 0)
			.add(1, MBlocks.NANOTEK_GENERATOR_CANISTER, new BlockPos(0, 0, 0), new BlockPos(1, 0, 0), 25)
			.add(1, MBlocks.NANOTEK_GENERATOR_SERVER, new BlockPos(0, 0, 0), new BlockPos(-1, 0, 0), 30)
			.add(1, MBlocks.NANOTEK_GENERATOR_RELAY, new BlockPos(0, 0, 0), new BlockPos(0, 1, 0), 35)
			.add(2, MBlocks.NANOTEK_GENERATOR_SMALL_ANTENNA, new BlockPos(-1, 0, 0), new BlockPos(-1, 1, 0), 30)
			.add(2, MBlocks.NANOTEK_GENERATOR_PILLAR, new BlockPos(0, 0, 0), new BlockPos(0, 2, 0), 60)
			.add(2, MBlocks.NANOTEK_GENERATOR_BIG_ANTENNA, new BlockPos(0, 1, 0), new BlockPos(0, 3, 0), 60));
	public static final String GENERATOR_T2 = DeployingMachines.register(new DeployingMachineDefinition("generator_t2") {
		@Override
		public void onBlockDeployed(Level world, BlockPos pos, BlockState state, CompoundTag extrasData) {
			if(state.getBlock() == MBlocks.NANOTEK_GENERATOR_RELAY && !world.isClientSide) {
				try {
					var te = MBlocks.NANOTEK_GENERATOR_RELAY.getBlockEntity(pos, world);
					if(extrasData.contains("faction"))
						te.setFaction(extrasData.getUUID("faction"));
					te.setTier(extrasData.getInt("level"));
				} catch(IllegalArgumentException e) {
					e.printStackTrace();
				}

			}
		}

		@Override
		public void onMachineDeconstructed(Level world, BlockPos worldPos, CompoundTag extraDatas) {
			if(!extraDatas.getBoolean("isUpgrading")) {
				world.addFreshEntity(new ItemEntity(world, worldPos.getX() + 0.5d, worldPos.getY() + 0.5d, worldPos.getZ() + 0.5d, new ItemStack(Items.DIAMOND, 1)));
				world.addFreshEntity(new ItemEntity(world, worldPos.getX() + 0.5d, worldPos.getY() + 0.5d, worldPos.getZ() + 0.5d, MItems.CLAIM_PLACER.getDefaultInstance().copy()));
			}
		}
	}.add(0, MBlocks.NANOTEK_GENERATOR_RELAY, new BlockPos(0, 0, 0), new BlockPos(0, 0, 0), 0)
			.add(2, MBlocks.NANOTEK_GENERATOR_PILLAR, new BlockPos(0, -1, 0), new BlockPos(0, 1, 0), 40)
			.add(2, MBlocks.NANOTEK_GENERATOR_BIG_ANTENNA, new BlockPos(0, 0, 0), new BlockPos(0, 2, 0), 40));

}
