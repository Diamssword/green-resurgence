package com.diamssword.greenresurgence.blockEntities;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.containers.grids.GridContainer;
import com.diamssword.greenresurgence.systems.lootables.IAdvancedLootableBlock;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class LootableShelfEntity extends BlockEntity implements IAdvancedLootableBlock {
	private final NonNullList<ItemStack> items = NonNullList.withSize(9, ItemStack.EMPTY);
	private int selectedIndex = -1;
	private int selectedCount = 0;
	private boolean isOff = false;
	private long lastBreak = 0;

	public LootableShelfEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public void saveAdditional(CompoundTag nbt) {
		super.saveAdditional(nbt);
		nbt.remove("item");
		nbt.putInt("selected", selectedIndex);
		nbt.putInt("selectedCount", selectedCount);
		nbt.putBoolean("isOff", isOff);
		ContainerHelper.saveAllItems(nbt, items);
	}

	@Override
	public boolean canBeInteracted() {
		return !isOff && !getItem().isEmpty();
	}

	public void lootBlock(Player pl) {
		if(!isOff) {
			var st = getItem().copy();
			if(selectedCount == 0) {selectedCount = (int) (1 + (Math.random() * st.getCount()));}
			st.setCount(selectedCount);
			this.isOff = true;
			this.lastBreak = System.currentTimeMillis();

			if(!pl.addItem(st)) {pl.spawnAtLocation(st);}
			getLevel().playSound(null, this.worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.3f, 0.5f + (float) Math.random());
			this.saveAndUpdate();
		}

	}

	@Nullable
	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	public CompoundTag getUpdateTag() {
		return saveWithoutMetadata();
	}

	protected void saveAndUpdate() {
		this.setChanged();
		if(this.level instanceof ServerLevel sw) {sw.getChunkSource().blockChanged(worldPosition);}
	}

	public static <T extends BlockEntity> void tick(Level world, BlockPos pos, BlockState blockState, LootableShelfEntity t) {
		if(world.getGameTime() % 100 == 0 && t.isOff && !world.isClientSide) {
			if(System.currentTimeMillis() > t.lastBreak + GreenResurgence.CONFIG.serverOptions.cooldowns.respawnShelvesLootInSec() * 1000L) {

				t.isOff = false;
				for(int i = 0; i < 100; i++) {
					t.selectedIndex = t.selectASlot();
					t.selectedCount = (int) (1 + (Math.random() * t.items.get(t.selectedIndex).getCount()));
					if(!t.getItem().isEmpty()) {break;}
				}
				t.saveAndUpdate();
			}

		}
	}

	private int selectASlot() {
		var ls = new ArrayList<Integer>();
		for(int i = 0; i < items.size(); i++) {
			if(!items.get(i).isEmpty()) {ls.add(i);}
		}
		if(ls.isEmpty()) {return -1;}
		return ls.get((int) (Math.random() * ls.size()));
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
		ContainerHelper.loadAllItems(nbt, items);
		selectedIndex = Math.min(nbt.getInt("selected"), items.size());
		selectedCount = nbt.getInt("selectedCount");
		isOff = nbt.getBoolean("isOff");
		if(selectedIndex < 0 || getItem().isEmpty()) {selectedIndex = selectASlot();}
	}

	public ItemStack getItem() {
		if(this.isOff || selectedIndex < 0 || selectedIndex >= this.items.size()) {return ItemStack.EMPTY;}
		return this.items.get(selectedIndex).copyWithCount(selectedCount);
	}

	public GridContainer getContainer() {
		SimpleContainer inv = new SimpleContainer(this.items.toArray(new ItemStack[0]));
		inv.addListener((c) -> {
			for(int i = 0; i < c.getContainerSize(); i++) {
				this.items.set(i, c.getItem(i));
				this.selectedCount = (int) (1 + (Math.random() * getItem().getCount()));
			}
			this.saveAndUpdate();
		});
		return new GridContainer("container", inv, 9, 1);
	}
}