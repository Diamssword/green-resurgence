package com.diamssword.greenresurgence.containers;

import com.diamssword.greenresurgence.containers.grids.GridContainerSyncer;
import com.diamssword.greenresurgence.containers.grids.IGridContainer;
import com.diamssword.greenresurgence.containers.player.CustomPlayerInventory;
import com.diamssword.greenresurgence.entities.BackpackEntity;
import com.diamssword.greenresurgence.items.helpers.AbstractBackpackItem;
import com.diamssword.greenresurgence.systems.Components;
import io.wispforest.owo.client.screens.SyncedProperty;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Consumer;

public abstract class MultiInvScreenHandler extends AbstractMultiInvScreenHandler<MultiInvScreenHandler> {
	protected final SyncedProperty<GridContainerSyncer> props;
	private CustomPlayerInventory playerInventory;
	protected IGridContainer[] inventories;
	protected final Map<String, List<Slot>> inventoriesMap = new HashMap<>();
	protected final Map<String, Integer[]> sizeMap = new HashMap<>();

	@Nullable
	protected BlockPos inventoryPos;

	/**
	 * This constructor gets called on the client when the server wants it to open the screenHandler,
	 * The client will call the other constructor with an empty Inventory and the screenHandler will automatically sync this empty inventory with the inventory on the server.
	 */
	@Environment(EnvType.CLIENT)
	public MultiInvScreenHandler(int syncId, Inventory playerInventory) {
		super(null, syncId);
		props = this.createProperty(GridContainerSyncer.class, new GridContainerSyncer());
		props.observe(c -> {
			onReceiveClientInventories(c);
			for(IGridContainer inventory : inventories) {
				addSlotsFor(inventory);
			}
			ready = true;
			listeners.forEach(v -> v.accept(this));
		});
	}

	protected void onReceiveClientInventories(GridContainerSyncer syncer) {
		this.inventoryPos = props.get().inventoryPos;
		this.inventories = containersFromProps(syncer);

	}

	public Inventory getPlayerInventory() {
		var pl = this.getInventory("player");
		if(pl instanceof Inventory) {return (Inventory) pl;}
		return null;
	}

	public List<String> getInventoriesNames() {
		return inventoriesMap.keySet().stream().toList();
	}

	public IGridContainer[] containersFromProps(GridContainerSyncer prop) {
		return prop.getContainers();
	}

	@Override
	public void removed(Player player) {
		if(player instanceof ServerPlayer) {
			ItemStack itemStack = this.getCarried();
			if(!itemStack.isEmpty()) {
				if(player.isAlive() && !((ServerPlayer) player).hasDisconnected()) {
					if(!playerInventory.InventoryScreenNeedRefresh && itemStack.getItem() instanceof AbstractBackpackItem) {
						BackpackEntity.dropItemBackpack(player, itemStack);
					} else {playerInventory.setCursorStack(itemStack);}
				} else {
					player.drop(itemStack, false);
				}
				this.setCarried(ItemStack.EMPTY);
			}
		}
	}

	public MultiInvScreenHandler(int syncId, Player player, IGridContainer... inventories) {
		super(null, syncId);
		for(IGridContainer iGridContainer : inventories) {
			checkContainerSize(iGridContainer.getInventory(), iGridContainer.getSize());
			iGridContainer.getInventory().startOpen(player);
		}
		ready = true;
		playerInventory = player.getComponent(Components.PLAYER_INVENTORY).getInventory();
		this.setCarried(playerInventory.getAndClearCursorStack());
		var ls = playerInventory.getAsContainers(false);
		ls.addAll(Arrays.asList(inventories));
		this.inventories = ls.toArray(new IGridContainer[0]);
		//used to send the GridContainer information to the client
		this.props = this.createProperty(GridContainerSyncer.class, new GridContainerSyncer(inventoryPos, this.inventories));
		props.markDirty();
		for(IGridContainer inventory : this.inventories) {
			addSlotsFor(inventory);
		}
	}

	public MultiInvScreenHandler(int syncId, Player player, boolean empty) {
		super(null, syncId);
		ready = true;
		playerInventory = player.getComponent(Components.PLAYER_INVENTORY).getInventory();
		this.setCarried(playerInventory.getAndClearCursorStack());
		inventories = playerInventory.getAsContainers(false).toArray(new IGridContainer[0]);
		this.props = this.createProperty(GridContainerSyncer.class, new GridContainerSyncer(inventoryPos, inventories));
		props.markDirty();
		for(IGridContainer inventory : this.inventories) {
			addSlotsFor(inventory);
		}
	}

	public MultiInvScreenHandler setPos(BlockPos pos) {
		this.inventoryPos = pos;
		this.props.get().inventoryPos = pos;
		this.props.markDirty();
		return this;
	}

	public BlockPos getPos() {
		return this.inventoryPos;
	}

	public abstract MenuType<? extends MultiInvScreenHandler> type();

	@Override
	public MenuType<?> getType() {
		return type();
	}

	private boolean ready = false;
	private final List<Consumer<MultiInvScreenHandler>> listeners = new ArrayList<>();

	/**
	 * @return if the containers have been received and are ready to display
	 */
	public boolean isReady() {
		return ready;
	}

	@Override
	public void onReady(Consumer<MultiInvScreenHandler> consumer) {
		if(isReady()) {consumer.accept(this);} else {listeners.add(consumer);}
	}

	protected void addSlotsFor(IGridContainer container) {

		if(container.revert()) {

			for(int m = container.getHeight() - 1; m >= 0; --m) {
				for(int l = container.getWidth() - 1; l >= 0; --l) {
					Slot s = createSlot(container, container.getStartIndex() + l + m * container.getWidth(), l * 18, m * 18);
					this.addSlot(s);
					inventoriesMap.putIfAbsent(container.getName(), new ArrayList<>());
					inventoriesMap.get(container.getName()).add(s);
				}
			}
		} else {
			for(int m = 0; m < container.getHeight(); ++m) {
				for(int l = 0; l < container.getWidth(); ++l) {
					Slot s = createSlot(container, container.getStartIndex() + l + m * container.getWidth(), l * 18, m * 18);
					this.addSlot(s);
					inventoriesMap.putIfAbsent(container.getName(), new ArrayList<>());
					inventoriesMap.get(container.getName()).add(s);
				}
			}
		}

		sizeMap.put(container.getName(), new Integer[]{container.getWidth(), container.getHeight()});
	}

	@Override
	public void initializeContents(int revision, List<ItemStack> stacks, ItemStack cursorStack) {
		super.initializeContents(revision, stacks, cursorStack);
		this.broadcastChanges();
	}

	protected Slot createSlot(IGridContainer container, int index, int x, int y) {
		return container.createSlotFor(index, x, y);
	}

	public List<Slot> getSlotForInventory(String name) {
		return inventoriesMap.getOrDefault(name, new ArrayList<>());
	}

	public String getInventoryForSlot(Slot s) {
		for(String id : this.inventoriesMap.keySet()) {
			if(this.inventoriesMap.get(id).contains(s)) {return id;}
		}
		return null;
	}

	public String getInventoryForSlot(int slotID) {
		for(String id : this.inventoriesMap.keySet()) {
			if(this.inventoriesMap.get(id).stream().anyMatch(s -> s.getContainerSlot() == slotID)) {return id;}
		}
		return null;
	}

	public IGridContainer getInventory(String name) {
		for(IGridContainer inventory : this.inventories) {
			if(inventory.getName().equals(name)) {return inventory;}
		}
		return null;

	}

	public IGridContainer getContainerFor(int slot) {
		Slot s = this.slots.get(slot);
		for(String string : this.inventoriesMap.keySet()) {
			var b = this.inventoriesMap.get(string);
			if(b.contains(s)) {
				return getInventory(string);
			}
		}
		return null;
	}

	@Override
	public boolean stillValid(Player player) { //TODO might want to change the logic later
		for(IGridContainer inventory : this.inventories) {
			if(!inventory.getInventory().stillValid(player)) {return false;}
		}
		return true;
	}

	/**
	 * A version that can handle the multiple inventories
	 *
	 * @param player
	 * @param containerID
	 */
	public boolean canUse(Player player, String containerID) {
		var inv = getInventory(containerID);
		if(inv != null) {return inv.getInventory().stillValid(player);}
		return false;
	}

	public int totalSize() {
		int s = 0;
		for(IGridContainer inventory : inventories) {
			s = s + inventory.getInventory().getContainerSize();
		}
		return s;
	}

	// Shift + Player Inv Slot
	@Override
	public ItemStack quickMoveStack(Player player, int invSlot) {
		ItemStack newStack = ItemStack.EMPTY;
		Slot slot = this.slots.get(invSlot);
		if(slot != null && slot.hasItem()) {
			ItemStack originalStack = slot.getItem();
			newStack = originalStack.copy();
			var cont = getContainerFor(invSlot);
			if(cont != null) {
				if(!this.insertItem(cont, originalStack, !cont.isPlayerContainer())) {
					return ItemStack.EMPTY;
				}
			}
			if(originalStack.isEmpty()) {
				slot.setByPlayer(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
		}
		return newStack;
	}

	protected boolean insertItem(IGridContainer origin, ItemStack stack, boolean fromContainer) {

		boolean bl = false;
		List<IGridContainer> invs = Arrays.stream(this.inventories).filter(v -> v.isPlayerContainer() == fromContainer).toList();
		if(invs.isEmpty() && !fromContainer) {
			invs = Arrays.stream(this.inventories).filter(v -> v != origin).toList();
		}
		invs = invs.stream().sorted((a, b) -> b.getQuickSlotPriority(stack) - a.getQuickSlotPriority(stack)).toList();
		if(stack.isStackable()) {
			for(var inv : invs) {
				for(var slot : this.getSlotForInventory(inv.getName())) {
					var itemstack = slot.getItem();
					if(!itemstack.isEmpty() && ItemStack.isSameItemSameTags(stack, itemstack)) {
						int j = itemstack.getCount() + stack.getCount();
						int max = Math.min(stack.getMaxStackSize(), slot.getMaxStackSize(stack));
						if(j <= max) {
							stack.setCount(0);
							itemstack.setCount(j);
							slot.setChanged();
							bl = true;
						} else if(itemstack.getCount() < max) {
							stack.shrink(stack.getMaxStackSize() - itemstack.getCount());
							itemstack.setCount(max);
							slot.setChanged();
							bl = true;
						}
					}
					if(itemstack.isEmpty() && slot.mayPlace(stack)) {

						int max = Math.min(stack.getMaxStackSize(), slot.getMaxStackSize(stack));
						if(stack.getCount() > max) {
							slot.setByPlayer(stack.split(max));
						} else {
							slot.setByPlayer(stack.split(stack.getCount()));
							return true;
						}
						slot.setChanged();
						bl = true;
					}
					if(stack.isEmpty()) {break;}
				}
				if(stack.isEmpty()) {break;}
			}
		} else if(!stack.isEmpty()) {
			for(var inv : invs) {
				for(var slot : this.getSlotForInventory(inv.getName())) {
					var itemstack = slot.getItem();
					if(itemstack.isEmpty() && slot.mayPlace(stack)) {
						if(stack.getCount() > slot.getMaxStackSize()) {
							slot.setByPlayer(stack.split(slot.getMaxStackSize()));
						} else {
							slot.setByPlayer(stack.split(stack.getCount()));
						}
						slot.setChanged();
						return true;
					}
				}
			}
		}
		return bl;
	}

}