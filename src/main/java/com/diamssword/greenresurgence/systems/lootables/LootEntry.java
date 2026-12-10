package com.diamssword.greenresurgence.systems.lootables;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * One looted position inside a chunk. The world keeps the real block while it is intact;
 * when fully broken it becomes {@link #empty()} until the timer restores {@link #original()}.
 */
public final class LootEntry {
	public static final int MAX = 5;

	private final BlockState original;
	private final BlockState empty;
	private int durability;
	private final long respawnAt;
	private SimpleContainer inventory;

	public LootEntry(BlockState original, BlockState empty, int durability, long respawnAt) {
		this.original = original == null ? Blocks.AIR.defaultBlockState() : original;
		this.empty = empty == null ? Blocks.AIR.defaultBlockState() : empty;
		this.durability = Mth.clamp(durability, 0, MAX);
		this.respawnAt = respawnAt;
	}

	public static LootEntry create(BlockState original, long respawnAt) {
		BlockState empty = LootableLogic.copyStateProperties(original, Lootables.getEmptyBlock(original.getBlock()));
		return new LootEntry(original, empty, MAX, respawnAt);
	}

	public BlockState original() {
		return original;
	}

	public BlockState empty() {
		return empty;
	}

	public int durability() {
		return durability;
	}

	public long respawnAt() {
		return respawnAt;
	}

	public SimpleContainer inventory() {
		return inventory;
	}

	/**
	 * An intact entry must still be the original block. A fully looted entry may be the empty
	 * visual, or the original block if something restored it externally.
	 */
	public boolean isValidFor(BlockState state) {
		if(durability > 0)
			return state == original;
		return state == empty || state == original;
	}

	public boolean isBroken() {
		return durability <= 0;
	}

	/**
	 * Damaged but not fully broken: the only state the client needs progress for.
	 */
	public boolean hasProgress() {
		return durability > 0 && durability < MAX;
	}

	public boolean decrement() {
		if(durability <= 0)
			return false;
		durability--;
		return true;
	}

	public SimpleContainer getOrCreateInventory(ServerPlayer player, BlockPos pos, LootedChunkData data) {
		if(inventory == null) {
			inventory = new SimpleContainer(9);
			inventory.addListener(container -> data.setDirty());
			LootableLogic.createLootInventory(player, pos, original, inventory);
			data.setDirty();
		}
		return inventory;
	}

	public void attachInventoryListener(LootedChunkData data) {
		if(inventory != null)
			inventory.addListener(container -> data.setDirty());
	}

	public CompoundTag save() {
		CompoundTag tag = new CompoundTag();
		tag.put("block", NbtUtils.writeBlockState(original));
		tag.put("empty", NbtUtils.writeBlockState(empty));
		tag.putInt("durability", durability);
		tag.putLong("respawnAt", respawnAt);
		if(inventory != null)
			tag.put("inventory", inventory.createTag());
		return tag;
	}

	public static LootEntry load(CompoundTag tag) {
		BlockState original = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag.getCompound("block"));
		BlockState empty;
		if(tag.contains("empty", Tag.TAG_COMPOUND)) {
			empty = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag.getCompound("empty"));
		} else {
			empty = LootableLogic.copyStateProperties(original, Lootables.getEmptyBlock(original.getBlock()));
		}
		int durability = Mth.clamp(tag.getInt("durability"), 0, MAX);
		long respawnAt = tag.getLong("respawnAt");
		LootEntry entry = new LootEntry(original, empty, durability, respawnAt);
		if(tag.contains("inventory", Tag.TAG_LIST)) {
			SimpleContainer inventory = new SimpleContainer(9);
			inventory.fromTag(tag.getList("inventory", Tag.TAG_COMPOUND));
			entry.inventory = inventory;
		}
		return entry;
	}
}
