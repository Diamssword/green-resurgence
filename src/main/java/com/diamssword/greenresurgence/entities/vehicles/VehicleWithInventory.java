package com.diamssword.greenresurgence.entities.vehicles;

import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.containers.GenericContainer;
import com.diamssword.greenresurgence.containers.IOptionalInventory;
import com.diamssword.greenresurgence.containers.grids.IGridContainer;
import com.diamssword.greenresurgence.entities.ISPawnableVehicle;
import com.jamieswhiteshirt.reachentityattributes.ReachEntityAttributes;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.*;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.Nullable;

public abstract class VehicleWithInventory extends Animal implements Container, MenuProvider, IOptionalInventory, ISPawnableVehicle {

	@org.jetbrains.annotations.Nullable
	private ResourceLocation lootTableId;
	private long lootTableSeed;

	protected VehicleWithInventory(EntityType<? extends Animal> entityType, Level world) {
		super(entityType, world);
	}

	public abstract NonNullList<ItemStack> getInventory();

	public abstract void resetInventory();

	public abstract boolean canBeDyed();

	public abstract boolean canHaveChest();

	public abstract int getColor();

	public abstract void setColor(int color);

	public void setColor(DyeColor color) {
		setColor(color.getId());
	}

	public abstract void setHasChest(boolean hasChest);

	public void setInventoryLootTableId(@Nullable ResourceLocation lootTableId) {
		this.lootTableId = lootTableId;
	}

	private long getInventoryLootTableSeed() {
		return this.lootTableSeed;
	}

	public void removeChest() {
		Containers.dropContents(this.level(), this, this);
		this.clearInventory();
		this.setHasChest(false);

	}

	public InteractionResult interactWithItem(Player player, ItemStack stack, InteractionHand hand) {
		if(stack.getItem() == MItems.VEHICLE_TOOLKIT) {
			stack.interactLivingEntity(player, this, hand);
			return InteractionResult.SUCCESS;
		}

		return InteractionResult.PASS;
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		var res = interactWithItem(player, player.getItemInHand(hand), hand);
		if(res != InteractionResult.PASS)
			return res;
		else if(this.canAddPassenger(player) && !player.isSecondaryUseActive()) {
			player.startRiding(this);
			player.swing(hand);
			return InteractionResult.CONSUME;
		} else if(hasChest()) {
			player.openMenu(this);
			this.gameEvent(GameEvent.CONTAINER_OPEN, player);
			player.swing(hand);
			return !player.level().isClientSide ? InteractionResult.CONSUME : InteractionResult.SUCCESS;

		}

		return InteractionResult.PASS;
	}

	@Override
	protected @org.jetbrains.annotations.Nullable SoundEvent getDeathSound() {
		return null;
	}

	@Override
	public ItemStack getPickResult() {
		return this.getVehicleItemStack();
	}

	@Override
	protected void dropFromLootTable(DamageSource damageSource, boolean causedByPlayer) {
		this.spawnAtLocation(this.getVehicleItemStack());
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.PLAYER_ATTACK_CRIT;
	}

	@Nullable
	ResourceLocation getInventoryLootTableId() {
		return this.lootTableId;
	}

	@Override
	public void stopOpen(Player player) {
		this.level().gameEvent(GameEvent.CONTAINER_CLOSE, this.position(), GameEvent.Context.of(player));
	}

	@Override
	public boolean hasInventory(Player player) {
		return this.hasChest();
	}

	abstract public boolean hasChest();

	public void setLootTableSeed(long lootTableSeed) {
		this.lootTableSeed = lootTableSeed;
	}

	public boolean isEmpty() {
		return this.isInventoryEmpty();
	}

	@org.jetbrains.annotations.Nullable
	@Override
	public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
		if(!this.hasChest())
			return null;
		if(this.getInventoryLootTableId() != null && player.isSpectator()) {
			return null;
		} else {
			this.generateInventoryLoot(playerInventory.player);
			return getScreenHandler(syncId, playerInventory, player);
		}
	}

	protected AbstractContainerMenu getScreenHandler(int syncId, Inventory playerInventory, Player player) {
		if(player.isCreative()) {
			var cont = MenuType.GENERIC_9x1;
			int rows = (int) Math.max(1, Math.floor((double) this.getContainerSize() / 9));
			if(rows == 2)
				cont = MenuType.GENERIC_9x2;
			else if(rows == 3)
				cont = MenuType.GENERIC_9x3;
			else if(rows == 4)
				cont = MenuType.GENERIC_9x4;
			else if(rows == 5)
				cont = MenuType.GENERIC_9x5;
			else if(rows > 6) {
				cont = MenuType.GENERIC_9x6;
				rows = 6;
			}
			return new ChestMenu(cont, syncId, playerInventory, this, rows);
		}
		return new GenericContainer(syncId, player, getInventoryGrid("container"));
	}

	public abstract IGridContainer getInventoryGrid(String name);

	public void writeInventoryToNbt(CompoundTag nbt) {

		if(this.getInventoryLootTableId() != null) {
			nbt.putString("LootTable", this.getInventoryLootTableId().toString());
			if(this.getInventoryLootTableSeed() != 0L) {
				nbt.putLong("LootTableSeed", this.getInventoryLootTableSeed());
			}
		} else {
			ContainerHelper.saveAllItems(nbt, this.getInventory());
		}

	}

	public void readInventoryFromNbt(CompoundTag nbt) {
		this.resetInventory();
		if(nbt.contains("LootTable", 8)) {
			this.setInventoryLootTableId(new ResourceLocation(nbt.getString("LootTable")));
			this.setLootTableSeed(nbt.getLong("LootTableSeed"));
		} else {
			ContainerHelper.loadAllItems(nbt, this.getInventory());
		}

	}


	public void generateInventoryLoot(@Nullable Player player) {
		MinecraftServer minecraftServer = this.level().getServer();
		if(this.getInventoryLootTableId() != null && minecraftServer != null) {
			LootTable lootTable = minecraftServer.getLootData().getLootTable(this.getInventoryLootTableId());
			if(player != null) {
				CriteriaTriggers.GENERATE_LOOT.trigger((ServerPlayer) player, this.getInventoryLootTableId());
			}

			this.setInventoryLootTableId((ResourceLocation) null);
			LootParams.Builder builder = (new LootParams.Builder((ServerLevel) this.level())).withParameter(LootContextParams.ORIGIN, this.position());
			if(player != null) {
				builder.withLuck(player.getLuck()).withParameter(LootContextParams.THIS_ENTITY, player);
			}

			lootTable.fill(this, builder.create(LootContextParamSets.CHEST), this.getInventoryLootTableSeed());
		}

	}

	public void clearInventory() {
		this.generateInventoryLoot((Player) null);
		this.getInventory().clear();
	}

	public boolean isInventoryEmpty() {
		for(ItemStack itemStack : this.getInventory()) {
			if(!itemStack.isEmpty()) {
				return false;
			}
		}

		return true;
	}

	public ItemStack removeInventoryStack(int slot) {
		this.generateInventoryLoot((Player) null);
		ItemStack itemStack = (ItemStack) this.getInventory().get(slot);
		if(itemStack.isEmpty()) {
			return ItemStack.EMPTY;
		} else {
			this.getInventory().set(slot, ItemStack.EMPTY);
			return itemStack;
		}
	}

	public ItemStack getInventoryStack(int slot) {
		this.generateInventoryLoot((Player) null);
		return (ItemStack) this.getInventory().get(slot);
	}

	public ItemStack removeInventoryStack(int slot, int amount) {
		this.generateInventoryLoot((Player) null);
		return ContainerHelper.removeItem(this.getInventory(), slot, amount);
	}

	public void setInventoryStack(int slot, ItemStack stack) {
		this.generateInventoryLoot((Player) null);
		this.getInventory().set(slot, stack);
		if(!stack.isEmpty() && stack.getCount() > this.getMaxStackSize()) {
			stack.setCount(this.getMaxStackSize());
		}

	}

	public SlotAccess getInventoryStackReference(final int slot) {
		return slot >= 0 && slot < this.getContainerSize() ? new SlotAccess() {
			public ItemStack get() {
				return VehicleWithInventory.this.getInventoryStack(slot);
			}

			public boolean set(ItemStack stack) {
				VehicleWithInventory.this.setInventoryStack(slot, stack);
				return true;
			}
		} : SlotAccess.NULL;
	}

	@Override
	public boolean stillValid(Player player) {
		return this.canPlayerAccess(player);
	}

	@Override
	public void clearContent() {
		this.clearInventory();
	}

	@Override
	public int getContainerSize() {
		return this.hasChest() ? getInventory().size() : 0;
	}

	@Override
	public void remove(Entity.RemovalReason reason) {
		if(!this.level().isClientSide && reason.shouldDestroy()) {
			Containers.dropContents(this.level(), this, this);
		}
		super.remove(reason);
	}

	@Override
	public void openCustomInventoryScreen(Player player) {
		player.openMenu(this);

	}

	public boolean canPlayerAccess(Player player) {

		return !this.isRemoved() && this.position().closerThan(player.position(), ReachEntityAttributes.getReachDistance(player, 8.0));
	}


	@Override
	public int getExperienceReward() {
		return 0;
	}

	@Override
	public boolean isInvulnerableTo(DamageSource damageSource) {

		return this.isRemoved() || this.isInvulnerable() && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !damageSource.isCreativePlayer() || damageSource.is(DamageTypeTags.IS_FIRE) || damageSource.is(DamageTypeTags.IS_DROWNING) || damageSource.is(DamageTypeTags.IS_FREEZING) || damageSource.is(DamageTypes.WITHER) || damageSource.is(DamageTypes.MAGIC) || damageSource.is(DamageTypes.CACTUS);
	}

	@Override
	public AgeableMob getBreedOffspring(ServerLevel world, AgeableMob entity) {
		return null;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		writeStackData(nbt);
		if(this.hasChest()) {
			this.writeInventoryToNbt(nbt);
		}
	}

	@Override
	public void writeStackData(CompoundTag nbt) {
		if(this.canHaveChest())
			nbt.putBoolean("Chested", this.hasChest());
		if(this.canBeDyed())
			nbt.putInt("Color", this.getColor());

	}

	@Override
	public void readStackData(CompoundTag nbt) {
		if(this.canHaveChest())
			this.setHasChest(nbt.getBoolean("Chested"));
		if(this.canBeDyed())
			this.setColor(nbt.getInt("Color"));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		this.readStackData(nbt);
		if(this.hasChest()) {
			this.readInventoryFromNbt(nbt);
		}
	}

	@Override
	public ItemStack getItem(int slot) {
		return this.getInventoryStack(slot);
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		return this.removeInventoryStack(slot, amount);
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		return this.removeInventoryStack(slot);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		this.setInventoryStack(slot, stack);
	}

	@Override
	public SlotAccess getSlot(int mappedIndex) {
		return this.getInventoryStackReference(mappedIndex);
	}

}

