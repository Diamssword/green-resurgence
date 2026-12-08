package com.diamssword.greenresurgence.blockEntities;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.containers.Containers;
import com.diamssword.greenresurgence.containers.MultiInvScreenHandler;
import com.diamssword.greenresurgence.containers.grids.ExtractOnlyGrid;
import com.diamssword.greenresurgence.containers.grids.IGridContainer;
import com.diamssword.greenresurgence.systems.faction.worldSnapshot.ChunkSnapshot;
import com.diamssword.greenresurgence.systems.lootables.LootableLogic;
import com.diamssword.greenresurgence.systems.lootables.Lootables;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;

public class LootedBlockEntity extends BlockEntity {
	public static final int MAX = 5;
	public int durability = MAX;
	public long lastBreak = 0;
	public SimpleContainer inventory;
	public BlockState block;
	public BlockState emptyBlock;

	public LootedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public BlockState getRealBlock() {
		return this.block != null ? this.block : Blocks.AIR.defaultBlockState();
	}

	public BlockState getDisplayBlock() {
		if(emptyBlock == null && this.block != null) {emptyBlock = LootableLogic.copyStateProperties(block, Lootables.getEmptyBlock(block.getBlock()));}
		if(durability <= 0) {return emptyBlock;} else {return getRealBlock();}

	}

	public void setRealBlock(BlockState state) {
		this.block = state;
		this.emptyBlock = LootableLogic.copyStateProperties(state, Lootables.getEmptyBlock(block.getBlock()));
		boolean w = false;
		var db = getDisplayBlock();
		if(db.getProperties().contains(BlockStateProperties.WATERLOGGED)) {
			w = db.getValue(BlockStateProperties.WATERLOGGED);
		}
		this.level.setBlockAndUpdate(this.worldPosition, this.getLevel().getBlockState(this.worldPosition).setValue(BlockStateProperties.WATERLOGGED, w));
		this.setChanged();
		this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
	}

	public void restoreDurability() {
		ChunkSnapshot.getSnapshotFor(level, worldPosition).putBlock(worldPosition, this.getRealBlock(), false);
		this.level.setBlockAndUpdate(worldPosition, this.getRealBlock());

	}

	public void attackBlock(ServerPlayer player) {

		if(this.durability > 0) {
			var b = getRealBlock();
			LootableLogic.giveLoot(player, worldPosition, b);
			getLevel().playSound(null, this.worldPosition, b.getSoundType().getBreakSound(), SoundSource.BLOCKS, 0.5f, 1f + (float) Math.random());
			getLevel().levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, worldPosition, Block.getId(getRealBlock()));
			this.durability--;
			if(this.durability == 0) {this.inventory = null;}
			this.lastBreak = System.currentTimeMillis();
			this.setChanged();
			ChunkSnapshot.getSnapshotFor(level, worldPosition).putBlock(worldPosition, getBlockState(), false);
			this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);

		}
	}

	public void openInventory(ServerPlayer player) {
		if(inventory == null)
			createInventory(player);
		Containers.createHandler(player, worldPosition, (sync, inv, p1) -> new Container(sync, player, new ExtractOnlyGrid("loot", inventory, 3, 3)));

	}

	private void createInventory(ServerPlayer player) {
		this.lastBreak = System.currentTimeMillis();

		inventory = new SimpleContainer(9);
		inventory.addListener(ls -> this.setChanged());
		LootableLogic.createLootInventory(player, worldPosition, getRealBlock(), inventory);
		this.setChanged();
	}

	@Override
	public void saveAdditional(CompoundTag nbt) {
		// Save the current value of the number to the nbt
		nbt.putInt("durability", durability);
		nbt.putLong("lastBreak", lastBreak);
		if(block == null) {block = Blocks.AIR.defaultBlockState();}
		nbt.put("block", NbtUtils.writeBlockState(block));
		if(inventory != null) {
			nbt.put("inventory", inventory.createTag());
		}
		super.saveAdditional(nbt);
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
		durability = nbt.getInt("durability");
		lastBreak = nbt.getLong("lastBreak");
		block = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), nbt.getCompound("block"));
		emptyBlock = LootableLogic.copyStateProperties(block, Lootables.getEmptyBlock(block.getBlock()));
		if(nbt.contains("inventory")) {
			inventory = new SimpleContainer(9);
			inventory.fromTag(nbt.getList("inventory", Tag.TAG_COMPOUND));
			inventory.addListener(ls -> this.setChanged());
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

	public static <T extends BlockEntity> void tick(Level world, BlockPos pos, BlockState blockState, LootedBlockEntity t) {
		if(world.getGameTime() % 100 == 0) {
			if(System.currentTimeMillis() > t.lastBreak + GreenResurgence.CONFIG.serverOptions.cooldowns.respawnLootedBlockInSec() * 1000L) {
				t.restoreDurability();
			}

		}
	}

	public static class Container extends MultiInvScreenHandler {

		public Container(int syncId, Inventory playerInventory) {
			super(syncId, playerInventory);
		}

		public Container(int syncId, Player player, IGridContainer... inventories) {
			super(syncId, player, inventories);
		}

		public Container(int syncId, Player player, boolean empty) {
			super(syncId, player, empty);
		}

		@Override
		public MenuType<Container> type() {
			return Containers.LOOTABLE_INV;
		}
	}

}
