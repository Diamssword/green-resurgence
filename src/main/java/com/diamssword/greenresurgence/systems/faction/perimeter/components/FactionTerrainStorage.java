package com.diamssword.greenresurgence.systems.faction.perimeter.components;

import com.diamssword.greenresurgence.blockEntities.GenericStorageBlockEntity;
import com.diamssword.greenresurgence.containers.Containers;
import com.diamssword.greenresurgence.containers.MultiInvScreenHandler;
import com.diamssword.greenresurgence.containers.grids.GridContainer;
import com.diamssword.greenresurgence.containers.grids.GridContainerSyncer;
import com.diamssword.greenresurgence.containers.grids.IGridContainer;
import com.diamssword.greenresurgence.systems.faction.perimeter.FactionArea;
import com.diamssword.greenresurgence.utils.Triple;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class FactionTerrainStorage implements MenuProvider, Container {
	private final List<BlockPos> inventoriesPos = new ArrayList<>();
	private final Map<BlockPos, Container> inventoriesCache = new HashMap<>();
	private final FormattedInventory formated = new FormattedInventory(this);
	private final Level world;

	public FactionTerrainStorage(Level world) {
		this.world = world;
	}

	public void toNBT(CompoundTag tag) {
		List<Long> ls = new ArrayList<>();
		inventoriesPos.forEach(v -> ls.add(v.asLong()));
		tag.putLongArray("inventories", ls);
	}

	public void fromNBT(CompoundTag tag) {
		inventoriesPos.clear();
		inventoriesCache.clear();
		var ls = tag.getLongArray("inventories");
		for(long l : ls) {
			inventoriesPos.add(BlockPos.of(l));
		}
		for(BlockPos p1 : inventoriesPos) {
			var te = world.getBlockEntity(p1);
			if(te instanceof Container in) {
				inventoriesCache.put(p1, in);
				if(in instanceof GenericStorageBlockEntity in1) {in1.addListener(l -> formated.refresh());}
			}
		}
		formated.refresh();
	}

	public Map<BlockPos, Container> getInventories() {
		return inventoriesCache;
	}

	public void addIfMissing(BlockPos pos, Container inventory) {
		if(!inventoriesPos.contains(pos)) {
			inventoriesPos.add(pos);
			inventoriesCache.put(pos, inventory);
			if(inventory instanceof GenericStorageBlockEntity in1) {in1.addListener(l -> formated.refresh());}
		}
	}

	public void removeInventory(BlockPos pos) {
		if(inventoriesPos.contains(pos)) {
			markDirty(pos);
			inventoriesPos.remove(pos);
			inventoriesCache.remove(pos);
		}
	}

	public void refreshContainers(FactionArea area) {
		List<BlockPos> toRemove = new ArrayList<>();
		this.inventoriesPos.forEach(p -> {
			if(!area.isIn(p)) {
				toRemove.add(p);
			}
		});
		toRemove.forEach(this::removeInventory);
	}

	@Override
	public Component getDisplayName() {
		return Component.translatable("gui.green_resurgence.faction_storage");
	}

	@Nullable
	@Override
	public ScreenHandler createMenu(int syncId, Inventory playerInventory, Player player) {
		return new ScreenHandler(syncId, player, new GridContainer("storage", formated, formated.getContainerSize(), 1));
	}

	@Override
	public int getContainerSize() {
		int size = 0;
		for(Container value : inventoriesCache.values()) {
			size += value.getContainerSize();
		}
		return size;
	}

	@Override
	public boolean isEmpty() {
		for(Container value : inventoriesCache.values()) {
			if(!value.isEmpty()) {return false;}
		}
		return true;
	}

	@Override
	public ItemStack getItem(int slot) {
		var p = findInventory(slot);
		if(p != null) {
			return p.getRight().getItem(p.getLeft());
		}
		return ItemStack.EMPTY;
	}

	private Triple<Integer, BlockPos, Container> findInventory(int slot) {
		for(Map.Entry<BlockPos, Container> value : inventoriesCache.entrySet()) {
			if(slot < value.getValue().getContainerSize()) {
				return new Triple<>(slot, value.getKey(), value.getValue());
			}
			slot -= value.getValue().getContainerSize();
		}
		return null;
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		var p = findInventory(slot);
		if(p != null) {

			var r = p.getRight().removeItem(p.getLeft(), amount);
			markDirty(p.getMiddle());
			return r;
		}
		return ItemStack.EMPTY;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		var p = findInventory(slot);
		if(p != null) {
			var r = p.getRight().removeItemNoUpdate(p.getLeft());
			markDirty(p.getMiddle());
			return r;
		}
		return ItemStack.EMPTY;
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		var p = findInventory(slot);
		if(p != null) {
			p.getRight().setItem(p.getLeft(), stack);
			markDirty(p.getMiddle());
		}
	}

	public void markDirty(BlockPos pos) {
		var v = inventoriesCache.get(pos);
		if(v != null) {
			v.setChanged();
			if(this.world != null)
				world.getChunkAt(pos).setUnsaved(true);
		}
	}

	@Override
	public void setChanged() {
		inventoriesCache.forEach((k, v) -> {
			v.setChanged();
			if(this.world != null)
				world.getChunkAt(k).setUnsaved(true);
		});
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	@Override
	public void clearContent() {

	}

	public static class ScreenHandler extends MultiInvScreenHandler {
		public ScreenHandler(int syncId, Inventory playerInventory) {
			super(syncId, playerInventory);
		}

		public ScreenHandler(int syncId, Player player, IGridContainer... containers) {
			super(syncId, player, containers);
			((FormattedInventory) containers[0].getInventory()).addListener(l -> {

				if(l.getContainerSize() > this.getSlotForInventory("storage").size()) {
					var c = createSlot(this.getInventory("storage"), l.getContainerSize() - 1, 0, 0);
					this.inventoriesMap.get("storage").add(c);

					this.addSlot(c);
					for(Slot storage : this.inventoriesMap.get("storage")) {
						storage.set(l.getItem(storage.getContainerSlot()));
					}
					if(player instanceof ServerPlayer sp) {
						sp.connection.send(new ClientboundContainerSetContentPacket(this.containerId, ScreenHandler.this.incrementStateId(), ScreenHandler.this.getItems(), ItemStack.EMPTY));

					}
				}
			});

		}

		@Override
		public void initializeContents(int revision, List<ItemStack> stacks, ItemStack cursorStack) {
			var bl = false;
			if(stacks.size() > this.slots.size()) {
				for(int i = this.slots.size(); i < stacks.size(); i++) {
					var c = createSlot(this.getInventory("storage"), this.inventoriesMap.get("storage").size(), i, i);
					this.addSlot(c);
					this.inventoriesMap.get("storage").add(c);
					bl = true;

				}
			}
			super.initializeContents(revision, stacks, cursorStack);

			if(bl && handler != null) {handler.run();}
		}

		@Override
		public IGridContainer[] containersFromProps(GridContainerSyncer prop) {
			var conts = super.containersFromProps(prop);
			for(int i = 0; i < conts.length; i++) {
				if(conts[i].getName().equals("storage")) {

					var d = new FormattedInventory(new SimpleContainer(prop.sizes[0] * prop.sizes[1]));
					conts[i] = new GridContainer("storage", d, prop.sizes[0], prop.sizes[1]);
					break;
				}
			}
			return conts;
		}

		private Runnable handler;

		public void onSlotAdded(Runnable handler) {
			this.handler = handler;
		}

		@Override
		public MenuType<ScreenHandler> type() {
			return Containers.FAC_STORAGE;
		}

		@Override
		public void setItem(int slot, int revision, ItemStack stack) {
			super.setItem(slot, revision, stack);
		}

		@Override
		protected Slot createSlot(IGridContainer container, int index, int x, int y) {
			if(container.getInventory() instanceof FormattedInventory) {return new FormattedInventory.MySlot((FormattedInventory) container.getInventory(), index, x, y);} else {
				return super.createSlot(container, index, x, y);
			}
		}

		@Override
		public ItemStack quickMoveStack(Player player, int invSlot) {
			Slot slot = this.slots.get(invSlot);
			if(slot != null && slot.hasItem()) {
				ItemStack originalStack = slot.remove(slot.getItem().getMaxStackSize());
				var cont = getContainerFor(invSlot);
				if(cont != null) {
					this.insertItem(cont, originalStack, !cont.isPlayerContainer());
					if(!originalStack.isEmpty()) {slot.safeInsert(originalStack);}
				}
			}
			return ItemStack.EMPTY;
		}

		@Override
		protected boolean insertItem(IGridContainer oriign, ItemStack stack, boolean fromContainer) {
			if(fromContainer) {return super.insertItem(oriign, stack, true);}
			var inv = this.getInventory("storage");
			if(inv.getInventory() instanceof FormattedInventory fi) {
				if(fi.canInsert(stack)) {
					var i = fi.inserStack(stack);
					stack.setCount(i);
					return true;
				}

			}
			return false;
		}

		private boolean tryItemClickBehaviourOverride(Player player, ClickAction clickType, Slot slot, ItemStack stack, ItemStack cursorStack) {
			FeatureFlagSet featureSet = player.level().enabledFeatures();
			if(cursorStack.isItemEnabled(featureSet) && cursorStack.overrideStackedOnOther(slot, clickType, player)) {
				return true;
			} else {
				return stack.isItemEnabled(featureSet) && stack.overrideOtherStackedOnMe(cursorStack, slot, clickType, player, this.createCarriedSlotAccess());
			}
		}

		private SlotAccess createCarriedSlotAccess() {
			return new SlotAccess() {
				public ItemStack get() {
					return ScreenHandler.this.getCarried();
				}

				public boolean set(ItemStack stack) {
					ScreenHandler.this.setCarried(stack);
					return true;
				}
			};
		}

		public boolean customSlotCLick(int slotIndex, int button, ClickType actionType, Player player) {
			if(actionType == ClickType.QUICK_CRAFT) {
				return false;
			}
			if(actionType == ClickType.PICKUP) {
				if(slotIndex < 0) {
					return false;
				}
				ClickAction clickType = button == 0 ? ClickAction.PRIMARY : ClickAction.SECONDARY;
				var slot = this.slots.get(slotIndex);
				var itemStack = slot.getItem();
				itemStack.setCount(Math.min(itemStack.getCount(), itemStack.getMaxStackSize()));
				ItemStack itemStack4 = this.getCarried();
				player.updateTutorialInventoryAction(itemStack4, slot.getItem(), clickType);
				if(!this.tryItemClickBehaviourOverride(player, clickType, slot, itemStack, itemStack4)) {
					if(itemStack.isEmpty()) {
						if(!itemStack4.isEmpty()) {
							var o = clickType == ClickAction.PRIMARY ? itemStack4.getCount() : 1;
							this.setCarried(slot.safeInsert(itemStack4, o));
						}
					} else if(slot.mayPickup(player)) {
						if(itemStack4.isEmpty()) {
							var o = clickType == ClickAction.PRIMARY ? itemStack.getCount() : (itemStack.getCount() + 1) / 2;
							Optional<ItemStack> optional = slot.tryRemove(o, Integer.MAX_VALUE, player);
							optional.ifPresent((stack) -> {
								this.setCarried(stack);
								slot.onTake(player, stack);
							});
						} else if(slot.mayPlace(itemStack4)) {
							var o = clickType == ClickAction.PRIMARY ? itemStack4.getCount() : 1;
							this.setCarried(slot.safeInsert(itemStack4, o));
                             /*   if (ItemStack.canCombine(itemStack, itemStack4)) {
                                   var o = clickType == ClickType.LEFT ? itemStack4.getCount() : 1;
                                    this.setCursorStack(slot.insertStack(itemStack4, o));
                                } else if (itemStack4.getCount() <= slot.getMaxItemCount(itemStack4)) {
                                    var st1=slot.takeStack(itemStack.getCount());
                                    this.setCursorStack(st1);
                                    slot.insertStack(itemStack4);
                                }
                                */
						} else if(ItemStack.isSameItemSameTags(itemStack, itemStack4)) {
							Optional<ItemStack> optional2 = slot.tryRemove(itemStack.getCount(), itemStack4.getMaxStackSize() - itemStack4.getCount(), player);
							optional2.ifPresent((stack) -> {
								itemStack4.grow(stack.getCount());
								slot.onTake(player, stack);
							});
						}
					}
				}
				slot.setChanged();
				return true;
			} else if(actionType == ClickType.SWAP) {
				var slot3 = this.slots.get(slotIndex);
				var itemStack2 = getPlayerInventory().getItem(button);
				var itemStack = slot3.getItem();
				itemStack.setCount(Math.min(itemStack.getCount(), itemStack.getMaxStackSize()));
				if(!itemStack2.isEmpty() || !itemStack.isEmpty()) {
					if(itemStack2.isEmpty()) {
						if(slot3.mayPickup(player)) {
							var st1 = slot3.remove(itemStack.getCount());
							this.getPlayerInventory().setItem(button, st1);
							slot3.onTake(player, st1);
						}
					} else if(itemStack.isEmpty()) {
						if(slot3.mayPlace(itemStack2)) {
							var p = slot3.getMaxStackSize(itemStack2);
							if(itemStack2.getCount() > p) {
								slot3.safeInsert(itemStack2.split(p));
							} else {
								this.getPlayerInventory().setItem(button, ItemStack.EMPTY);
								slot3.safeInsert(itemStack2);
							}
						}
					} else if(slot3.mayPickup(player) && slot3.mayPlace(itemStack2)) {
						var p = slot3.getMaxStackSize(itemStack2);
						if(itemStack2.getCount() > p) {
							slot3.safeInsert(itemStack2.split(p));
							var i1 = slot3.remove(itemStack.getCount());
							slot3.onTake(player, i1);
							if(!this.getPlayerInventory().add(i1)) {
								player.drop(itemStack, true);
							}
						} else {
							var i1 = slot3.remove(itemStack.getCount());
							slot3.onTake(player, i1);
							getPlayerInventory().setItem(button, i1);
							slot3.safeInsert(itemStack2);
						}
					}
				}
				return true;
			}
			return false;
		}

		public void clicked(int slotIndex, int button, ClickType actionType, Player player) {

			try {
				if(!customSlotCLick(slotIndex, button, actionType, player)) {super.clicked(slotIndex, button, actionType, player);}

			} catch(Exception var8) {
				CrashReport crashReport = CrashReport.forThrowable(var8, "Container click");
				CrashReportCategory crashReportSection = crashReport.addCategory("Click info");
				crashReportSection.setDetail("Menu Type", () -> {
					return this.type() != null ? BuiltInRegistries.MENU.getKey(this.type()).toString() : "<no type>";
				});
				crashReportSection.setDetail("Menu Class", () -> this.getClass().getCanonicalName());
				crashReportSection.setDetail("Slot Count", this.slots.size());
				crashReportSection.setDetail("Slot", slotIndex);
				crashReportSection.setDetail("Button", button);
				crashReportSection.setDetail("Type", actionType);
				throw new ReportedException(crashReport);
			}
		}

	}
}