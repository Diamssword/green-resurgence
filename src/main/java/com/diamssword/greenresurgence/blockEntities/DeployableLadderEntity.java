package com.diamssword.greenresurgence.blockEntities;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.MBlocks;
import com.diamssword.greenresurgence.blocks.DeployableLadderBlock;
import com.diamssword.greenresurgence.items.DeployableLadder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;

public class DeployableLadderEntity extends BlockEntity {
	public static final long DEPLOYABLE_EXPIRE = GreenResurgence.CONFIG.serverOptions.cooldowns.deployableExpireInSec() * 1000L;
	private BlockState originalState;
	private long placedAt;
	private boolean shouldRemove = false;

	public DeployableLadderEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		placedAt = System.currentTimeMillis();
	}


	@Override
	public void saveAdditional(CompoundTag nbt) {
		if(originalState != null) {
			nbt.put("original", NbtUtils.writeBlockState(originalState));
		}
		nbt.putLong("placedAt", placedAt);
		super.saveAdditional(nbt);
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
		if(nbt.contains("original"))
			this.originalState = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), nbt.getCompound("original"));
		if(nbt.contains("placedAt"))
			placedAt = nbt.getLong("placedAt");

	}

	public BlockState getOriginalState() {
		return originalState;
	}

	public void setOriginalState(BlockState originalState) {
		this.originalState = originalState;
		this.setChanged();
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

	public static void tick(Level world, BlockPos pos, BlockState state, DeployableLadderEntity deployableLadderEntity) {
		if(!world.isClientSide && world.getGameTime() % 4 == 0) {
			var p1 = pos.below();
			var state1 = world.getBlockState(p1);
			var state2 = world.getBlockState(pos.above());
			if(!state.getValue(DeployableLadderBlock.MASTER) && state2.getBlock() != MBlocks.DEPLOYABLE_LADDER) {
				if(!deployableLadderEntity.shouldRemove)
					deployableLadderEntity.shouldRemove = true;
				else {
					var st = deployableLadderEntity.originalState;
					if(st == null)
						st = Blocks.AIR.defaultBlockState();
					world.setBlockAndUpdate(pos, st);
					SoundType blockSoundGroup = MBlocks.DEPLOYABLE_LADDER.defaultBlockState().getSoundType();
					world.playSound(null, pos, blockSoundGroup.getBreakSound(), SoundSource.BLOCKS, (blockSoundGroup.getVolume() + 1.0F) / 4.0F, blockSoundGroup.getPitch() * 0.8F);
					world.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(MBlocks.DEPLOYABLE_LADDER.defaultBlockState()));
				}
			} else if(state1.getBlock() != MBlocks.DEPLOYABLE_LADDER && DeployableLadder.canBeReplaced(world, p1, state1) && !world.isWaterAt(p1) && p1.getY() > -63 && !state1.hasBlockEntity()) {
				world.setBlockAndUpdate(p1, MBlocks.DEPLOYABLE_LADDER.defaultBlockState().setValue(DeployableLadderBlock.FACING, state.getValue(DeployableLadderBlock.FACING)).setValue(DeployableLadderBlock.MASTER, false));
				MBlocks.DEPLOYABLE_LADDER.getBlockEntity(p1, world).setOriginalState(state1);
				SoundType blockSoundGroup = MBlocks.DEPLOYABLE_LADDER.defaultBlockState().getSoundType();
				world.playSound(null, pos, blockSoundGroup.getPlaceSound(), SoundSource.BLOCKS, (blockSoundGroup.getVolume() + 1.0F) / 4.0F, blockSoundGroup.getPitch() * 0.8F);
				world.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(MBlocks.DEPLOYABLE_LADDER.defaultBlockState()));
			}
			if(state.getValue(DeployableLadderBlock.MASTER) && System.currentTimeMillis() > deployableLadderEntity.placedAt + DeployableLadderEntity.DEPLOYABLE_EXPIRE) {
				world.setBlockAndUpdate(pos, state.setValue(DeployableLadderBlock.MASTER, false));
			}
		}
	}
}
