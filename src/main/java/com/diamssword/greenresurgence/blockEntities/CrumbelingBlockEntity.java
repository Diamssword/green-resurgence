package com.diamssword.greenresurgence.blockEntities;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.MBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;

public class CrumbelingBlockEntity extends BlockEntity {
	public boolean broken = false;
	public BlockState block = Blocks.AMETHYST_BLOCK.defaultBlockState();
	public long restoreAt = 0;

	public CrumbelingBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public BlockState getRealBlock() {
		return this.block != null ? this.block : Blocks.AIR.defaultBlockState();
	}

	public BlockState getDisplayBlock() {


		if (block != null && block.getBlock() == MBlocks.CRUMBELING_BLOCK)
			block = Blocks.AMETHYST_BLOCK.defaultBlockState();
		if (broken)
			return Blocks.AIR.defaultBlockState();
		else
			return getRealBlock();

	}

	public void setRealBlock(BlockState state) {
		this.block = state;
		markChange();
	}

	private void markChange() {
		this.setChanged();
		this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
	}

	public void restoreDurability() {
		this.broken = false;
		markChange();
	}

	public void triggerBlock() {
		if (!this.broken) {
			getLevel().playSound(null, this.worldPosition, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.BLOCKS, 0.5f, 1f + (float) Math.random());
			getLevel().gameEvent(null, GameEvent.BLOCK_CHANGE, worldPosition);
			this.broken = true;
			this.restoreAt = System.currentTimeMillis() + (GreenResurgence.CONFIG.serverOptions.cooldowns.respawnCrumbelingBlockInSec() * 1000L);
			markChange();
		}
	}

	@Override
	public void saveAdditional(CompoundTag nbt) {
		// Save the current value of the number to the nbt
		nbt.putBoolean("broken", broken);
		nbt.putLong("restore", restoreAt);
		if (block == null)
			block = Blocks.AIR.defaultBlockState();
		nbt.put("block", NbtUtils.writeBlockState(block));
		super.saveAdditional(nbt);
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
		broken = nbt.getBoolean("broken");
		restoreAt = nbt.getLong("restore");
		block = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), nbt.getCompound("block"));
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

	public static <T extends BlockEntity> void tick(Level world, BlockPos pos, BlockState blockState, CrumbelingBlockEntity t) {
		if (world.getGameTime() % 200 == 0) {
			if (System.currentTimeMillis() > t.restoreAt) {
				if (t.broken)
					t.restoreDurability();
			}
		}
	}


}
