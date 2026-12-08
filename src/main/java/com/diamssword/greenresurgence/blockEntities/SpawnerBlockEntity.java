package com.diamssword.greenresurgence.blockEntities;

import com.diamssword.greenresurgence.containers.FilteredInventory;
import com.diamssword.greenresurgence.containers.grids.GridContainer;
import com.diamssword.greenresurgence.items.CustomSpawnEgg;
import com.diamssword.greenresurgence.network.GuiPackets;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class SpawnerBlockEntity extends BlockEntity implements IGuiPacketReceiver {
	private FilteredInventory eggs = new FilteredInventory(27, (t, s) -> s.getItem() instanceof SpawnEggItem || s.getItem() instanceof CustomSpawnEgg).setSingleItem(true);
	private BlockState camo = Blocks.COPPER_BLOCK.defaultBlockState();
	private boolean locked = true;
	private final MyMobSpawnerLogic logic = new MyMobSpawnerLogic() {
		@Override
		public void sendStatus(Level world, BlockPos pos, int status) {
			world.blockEvent(pos, Blocks.SPAWNER, status, 0);
		}


		@Override
		public void serverTick(ServerLevel world, BlockPos pos) {
			super.serverTick(world, pos);
		}
	};

	public SpawnerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		eggs.addListener(c -> {
			if(level != null && !level.isClientSide) {
				eggsToSpawnList(eggs.items);
				this.setChanged();
			}
		});
	}

	public BlockState getCamo() {
		return camo;
	}

	public void setCamo(BlockState camo) {
		this.camo = camo;
		this.setChanged();
		if(this.level instanceof ServerLevel sw) {sw.getChunkSource().blockChanged(worldPosition);}
	}

	public void receiveGuiPacket(Player player, GuiPackets.GuiTileValue msg) {
		if(!player.isCreative())
			return;
		switch(msg.key()) {
			case "max_entity" -> this.logic.setMaxNearbyEntities(msg.asInt());
			case "check_radius" -> this.logic.setNearbyEntitiesRadius(msg.asInt());
			case "player_range" -> this.logic.setRequiredPlayerRange(msg.asInt());
			case "spawncount" -> this.logic.setSpawnCount(msg.asInt());
			case "cooldown" -> this.logic.setCooldown(msg.asInt() * 1000);
			case "radius" -> this.logic.setSpawnRange(msg.asInt());
			case "height" -> this.logic.setSpawnHeight(msg.asInt());
			case "floor" -> this.logic.setFloorCheck(msg.asBool());
			case "lock" -> this.setLocked(msg.asBool());
		}
		this.setChanged();
		if(this.level instanceof ServerLevel sw) {sw.getChunkSource().blockChanged(worldPosition);}
	}

	public GridContainer getCamoContainer() {
		SimpleContainer inv = new FilteredInventory(1, (t, s) -> s.isEmpty() || s.getItem() instanceof BlockItem).setSingleItem(true);

		var bi = BlockItem.BY_BLOCK.get(this.getCamo().getBlock());
		if(bi != null)
			inv.setItem(0, bi.getDefaultInstance().copyWithCount(1));
		inv.addListener(l -> {
			if(l.getItem(0).getItem() instanceof BlockItem b) {
				this.setCamo(b.getBlock().defaultBlockState());
			}
		});
		return new GridContainer("camo", inv, 1, 1);
	}

	public GridContainer getContainer() {
		return new GridContainer("container", eggs, 9, 3);
	}

	protected void eggsToSpawnList(List<ItemStack> eggs) {
		var builder = SimpleWeightedRandomList.<SpawnData>builder();
		for(ItemStack egg : eggs) {
			if(egg.getItem() instanceof SpawnEggItem eg) {
				var type = eg.getType(egg.getTag());
				var id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
				var nbt = egg.hasTag() ? egg.getTag().copy() : new CompoundTag();
				nbt.putString("id", id.toString());
				builder.add(new SpawnData(nbt, Optional.empty()), 1);
			} else if(egg.getItem() instanceof CustomSpawnEgg eg) {
				var type = eg.getEntityType(egg.getTag());
				type.ifPresent(v -> {
					var id = BuiltInRegistries.ENTITY_TYPE.getKey(v);
					var nbt = egg.hasTag() ? egg.getTag().copy() : new CompoundTag();
					nbt.putString("id", id.toString());
					nbt.getCompound("EntityTag").putBoolean("customEgg", true);
					builder.add(new SpawnData(nbt, Optional.empty()), 1);
				});

			}
		}
		this.logic.setEntries(builder.build());
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
		this.logic.readNbt(this.level, this.worldPosition, nbt);
		camo = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), nbt.getCompound("block"));
		eggs.fromTag(nbt.getList("eggs", Tag.TAG_COMPOUND));
		locked = nbt.getBoolean("locked");
		if(level != null && !level.isClientSide)
			eggsToSpawnList(eggs.items);
	}

	@Override
	protected void saveAdditional(CompoundTag nbt) {
		super.saveAdditional(nbt);
		this.logic.writeNbt(nbt);
		nbt.put("eggs", eggs.createTag());
		nbt.put("block", NbtUtils.writeBlockState(camo));
		nbt.putBoolean("locked", locked);
	}

	public boolean isLocked() {
		return locked;
	}

	public void setLocked(boolean locked) {
		this.locked = locked;
		this.setChanged();
	}

	public static void serverTick(Level world, BlockPos pos, BlockState state, SpawnerBlockEntity blockEntity) {
		if(!blockEntity.locked)
			blockEntity.logic.serverTick((ServerLevel) world, pos);
	}

	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag() {
		CompoundTag nbtCompound = this.saveWithoutMetadata();
		nbtCompound.remove("SpawnPotentials");
		return nbtCompound;
	}

	@Override
	public boolean triggerEvent(int type, int data) {
		return this.logic.handleStatus(this.level, type) || super.triggerEvent(type, data);
	}

	@Override
	public boolean onlyOpCanSetNbt() {
		return true;
	}

	public MyMobSpawnerLogic getLogic() {
		return this.logic;
	}
}
