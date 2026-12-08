package com.diamssword.greenresurgence.systems.multiblock;

import com.diamssword.greenresurgence.utils.TriConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

public class DeployingMachineInstance {

	public final boolean forceSpace;
	public final int maxStep;
	public final Direction direction;
	private boolean deconstructing = false;
	public final BlockPos worldPos;
	private int step = 0;
	private int tickTime;
	private int goalTime;
	private final Map<Integer, List<AnimatedBlockState>> steps = new HashMap<>();
	private final DeployingMachineDefinition parent;
	private BlockState mainBlock;
	private CompoundTag extraDatas = new CompoundTag();
	private TriConsumer<Level, BlockPos, CompoundTag> deconstructedListener;

	public DeployingMachineInstance(DeployingMachineDefinition def, Direction dir, BlockPos worldPos) {
		maxStep = def.getMaxStep();
		forceSpace = def.isForceSpace();
		direction = dir;
		this.worldPos = worldPos;
		parent = def;
		def.getSteps().forEach((k, v) -> {
			var l = steps.computeIfAbsent(k, a -> new ArrayList<>());

			v.forEach(v1 -> {
				var st = v1.blockStateGetter().apply(this, dir);
				if(v1.animation().to().equals(BlockPos.ZERO))
					mainBlock = st;
				l.add(new AnimatedBlockState(st, v1.animation()));
			});

		});
		if(mainBlock == null)
			mainBlock = Blocks.AIR.defaultBlockState();
	}

	public void setDeconstructedListener(TriConsumer<Level, BlockPos, CompoundTag> deconstructedListener) {
		this.deconstructedListener = deconstructedListener;
	}

	public boolean isDeconstructing() {
		return deconstructing;
	}

	public void setDeconstructing(boolean deconstructing) {
		this.deconstructing = deconstructing;
		if(deconstructing)
			this.step = maxStep + 1;
		else
			this.step = 0;
	}

	public DeployingMachineDefinition getParent() {
		return parent;
	}


	public BlockState getMainBlock() {
		return mainBlock;
	}

	public boolean canPlace(Level world) {
		if(forceSpace)
			return true;
		for(List<AnimatedBlockState> value : steps.values()) {
			for(AnimatedBlockState an : value) {
				if(!isBlockReplacable(world, rotatedCoordinate(an.animation.to()).offset(worldPos)))
					return false;
			}
		}
		return true;
	}

	private boolean isBlockReplacable(LevelAccessor world, BlockPos pos) {
		var st = world.getBlockState(pos);
		if(st.canBeReplaced())
			return true;
		for(List<AnimatedBlockState> value : steps.values()) {
			for(AnimatedBlockState an : value) {
				if(st.getBlock() == an.blockState.getBlock())
					return true;
			}
		}
		return false;
	}

	public BlockPos rotatedCoordinate(BlockPos baseCoord) {
		return switch(direction) {
			case DOWN, UP, NORTH -> baseCoord;
			case EAST -> baseCoord.rotate(Rotation.CLOCKWISE_90);
			case WEST -> baseCoord.rotate(Rotation.COUNTERCLOCKWISE_90);
			case SOUTH -> baseCoord.rotate(Rotation.CLOCKWISE_180);
		};
	}

	public boolean isFinished() {
		if(isDeconstructing())
			return step < 0;
		return step > maxStep;
	}

	public List<AnimatedBlockState> getCurrentAnimated() {
		return steps.get(Math.max(0, step));

	}

	public int getCurrentTick() {
		return tickTime;
	}

	private void deconstructTick(Level world) {
		if(goalTime <= 0) {
			step--;
			tickTime = 0;
			var ls = steps.get(step);
			if(ls != null) {
				for(AnimatedBlockState l : ls) {
					var t = l.animation.tickLength();
					if(t > goalTime)
						goalTime = t;
				}
			}
		} else {
			tickTime++;
			var ls = steps.get(step);
			if(ls != null) {
				for(AnimatedBlockState l : ls) {
					if(!l.animation.to().equals(BlockPos.ZERO)) {
						if(tickTime == 1)
							world.setBlockAndUpdate(rotatedCoordinate(l.animation.to()).offset(worldPos), Blocks.AIR.defaultBlockState());
						else if(tickTime == l.animation.tickLength()) {
							var p = rotatedCoordinate(l.animation.to()).offset(worldPos);
							world.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.2f, 0.8f + world.random.nextFloat() * 0.6f);
						}
					}
				}
			}
			if(tickTime == goalTime)
				goalTime = 0;
		}
	}

	public void tick(Level world) {
		if(isDeconstructing()) {
			deconstructTick(world);
			return;
		}
		if(goalTime <= 0) {
			step++;
			tickTime = 0;
			var ls = steps.get(step);
			if(ls != null) {
				for(AnimatedBlockState l : ls) {
					var t = l.animation.tickLength();
					if(t > goalTime)
						goalTime = t;
				}
			}
		} else {
			tickTime++;
			var ls = steps.get(step);
			if(ls != null) {
				for(AnimatedBlockState l : ls) {
					if(l.animation.tickLength() == tickTime && !l.animation.to().equals(BlockPos.ZERO)) {
						placeBlock(world, l);
					}
				}
			}
			if(tickTime == goalTime)
				goalTime = 0;
		}
	}

	public void placeBlock(Level world, AnimatedBlockState block) {

		var p = rotatedCoordinate(block.animation.to()).offset(worldPos);
		if(world.getBlockState(p).getBlock() != block.blockState.getBlock()) {
			world.destroyBlock(p, true);
		}
		world.setBlockAndUpdate(p, block.blockState);
		parent.onBlockDeployed(world, p, block.blockState, extraDatas);
		world.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.2f, 0.8f + world.random.nextFloat() * 0.6f);
	}

	public CompoundTag getExtraDatas() {
		return extraDatas;
	}

	public void setExtraDatas(CompoundTag extraDatas) {
		this.extraDatas = extraDatas;
	}

	public void complete(Level world, boolean upgradingNext) {
		if(isDeconstructing()) {
			if(upgradingNext) {
				this.getExtraDatas().putBoolean("isUpgrading", true);
			} else {
				world.setBlockAndUpdate(worldPos, Blocks.AIR.defaultBlockState());
			}
			parent.onMachineDeconstructed(world, worldPos, extraDatas);
			if(deconstructedListener != null)
				deconstructedListener.accept(world, worldPos, extraDatas);
		} else {
			world.setBlockAndUpdate(worldPos, getMainBlock());
			parent.onBlockDeployed(world, worldPos, getMainBlock(), extraDatas);
		}
	}

	public record AnimatedBlockState(BlockState blockState, DeployingMachineDefinition.BlockAnimation animation) {}

	public void writeNbt(CompoundTag nbt) {
		nbt.putInt("step", step);
		nbt.putInt("direction", direction.get3DDataValue());
		CompoundTag stepsN = new CompoundTag();
		this.steps.forEach((k, v) -> {
			var lsN = new ListTag();
			v.forEach(v1 -> {
				var t1 = new CompoundTag();
				lsN.add(t1);
				t1.put("state", NbtUtils.writeBlockState(v1.blockState));
				t1.putLong("from", v1.animation.from().asLong());
				t1.putLong("to", v1.animation.to().asLong());
				t1.putInt("ticks", v1.animation.tickLength());
			});
			stepsN.put(k + "", lsN);
		});
		nbt.put("steps", stepsN);
	}


	private int stepsFromNBT(CompoundTag nbt) {
		var max = 0;
		steps.clear();
		for(String key : nbt.getAllKeys()) {
			var ls = nbt.getList(key, Tag.TAG_COMPOUND);
			var lsR = new ArrayList<AnimatedBlockState>();
			ls.forEach(t -> {
				CompoundTag tag = (CompoundTag) t;
				lsR.add(new AnimatedBlockState(NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag.getCompound("state")),
						new DeployingMachineDefinition.BlockAnimation(BlockPos.of(tag.getLong("from")), BlockPos.of(tag.getLong("to")), nbt.getInt("ticks"))));
			});
			var k1 = Integer.parseInt(key);
			if(k1 > max)
				max = k1;
			steps.put(k1, lsR);
		}
		return max;
	}
}
