package com.diamssword.greenresurgence.containers.player;

import com.diamssword.characters.api.ICharacterStored;
import com.diamssword.characters.api.http.ApiCharacterValues;
import com.diamssword.greenresurgence.containers.*;
import com.diamssword.greenresurgence.containers.grids.IGridContainer;
import com.diamssword.greenresurgence.containers.player.grids.*;
import com.diamssword.greenresurgence.items.helpers.AbstractBackpackItem;
import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.InventoryPackets;
import com.diamssword.greenresurgence.systems.Components;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Tuple;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class CustomPlayerInventory implements ICharacterStored {

	private Player parent;
	private SlotedSimpleInventory bags;
	private ItemStack cursorStack = ItemStack.EMPTY;
	private final Map<String, Container> cachedInventories = new HashMap<>();

	public Player getPlayer() {
		return parent;
	}

	private int lastHotbarSize = 0;

	public List<Tuple<Container, Integer>> findAllItemsOf(ItemStack stack) {
		List<Tuple<Container, Integer>> ls = new ArrayList<>();
		getAllInventories().forEach(i -> {
			for(int j = 0; j < i.getContainerSize(); j++) {
				var st = i.getItem(j);
				if(ItemStack.isSameItemSameTags(st, stack)) {
					ls.add(new Tuple<>(i, j));
				}
			}
		});
		return ls;
	}

	public boolean consumeItems(ItemStack stack) {
		var left = stack.getCount();
		var remL = new ArrayList<Tuple<Container, Integer>>();
		var ls = findAllItemsOf(stack);
		for(var r : ls) {
			var st = r.getA().getItem(r.getB());
			if(st.getCount() < left) {
				left -= st.getCount();
				remL.add(r);
			} else {
				remL.forEach(v -> {
					v.getA().removeItemNoUpdate(v.getB());
				});
				r.getA().removeItem(r.getB(), left);
				return true;
			}
		}
		return false;
	}

	public List<IGridContainer> getNonVanillaContainers() {
		List<IGridContainer> res = new ArrayList<>();

		var hot = getHotBar();
		var b = getBackPack();
		if(b != null) {
			var dim = invDimsFor(0);
			var rules = getBags().getItem(0).getItem() instanceof AbstractBackpackItem be ? be.getContainerRules() : null;
			res.add(new PlayerGrid("backpack", b, dim.getA(), dim.getB()).setRules(rules));
		}
		b = getSatchelLeft();
		if(b != null) {
			var dim = invDimsFor(1);
			var rules = getBags().getItem(1).getItem() instanceof AbstractBackpackItem be ? be.getContainerRules() : null;
			res.add(new PlayerGrid("satchelLeft", b, dim.getA(), dim.getB()).setRules(rules));
		}
		b = getSatchelRight();
		if(b != null) {
			var dim = invDimsFor(2);
			var rules = getBags().getItem(2).getItem() instanceof AbstractBackpackItem be ? be.getContainerRules() : null;
			res.add(new PlayerGrid("satchelRight", b, dim.getA(), dim.getB()).setRules(rules));
		}
		return res;
	}

	public List<IGridContainer> getAsContainers(boolean pickingOnly) {
		List<IGridContainer> res = new ArrayList<>();

		var hot = getHotBar();
		res.add(new HotbarGrid("hotbar", hot, hot.getContainerSize(), 1));
		if(!pickingOnly)
			res.add(new OffHandGrid("offhand", getOffhand(), 1, 1));
		res.add(new PlayerGrid("player", getMain(), 3, 3));
		var b = getBackPack();
		if(b != null) {
			var dim = invDimsFor(0);
			var rules = getBags().getItem(0).getItem() instanceof AbstractBackpackItem be ? be.getContainerRules() : null;
			res.add(new PlayerGrid("backpack", b, dim.getA(), dim.getB()).setRules(rules));
		}
		b = getSatchelLeft();
		if(b != null) {
			var dim = invDimsFor(1);
			var rules = getBags().getItem(1).getItem() instanceof AbstractBackpackItem be ? be.getContainerRules() : null;
			res.add(new PlayerGrid("satchelLeft", b, dim.getA(), dim.getB()).setRules(rules));
		}
		b = getSatchelRight();
		if(b != null) {
			var dim = invDimsFor(2);
			var rules = getBags().getItem(2).getItem() instanceof AbstractBackpackItem be ? be.getContainerRules() : null;
			res.add(new PlayerGrid("satchelRight", b, dim.getA(), dim.getB()).setRules(rules));
		}
		if(!pickingOnly)
			res.add(new ArmorGrid("armor", getArmor(), 1, 4));
		return res;
	}

	private Tuple<Integer, Integer> invDimsFor(int bagslotid) {
		if(getBags().getItem(bagslotid).getItem() instanceof AbstractBackpackItem be) {
			return new Tuple<>(be.inventoryWidth(getBags().getItem(bagslotid)), be.inventoryHeight(getBags().getItem(bagslotid)));
		}
		return new Tuple<>(0, 0);
	}

	public void updateItems() {
		this.getNonVanillaContainers().forEach(c -> {
			for(int j = 0; j < c.getInventory().getContainerSize(); j++) {
				var s = c.getInventory().getItem(j);
				if(s != null && !s.isEmpty()) {
					if(s.getItem() instanceof AbstractBackpackItem bi) {

						if(!bi.bagInventoryTick(s, parent, j)) {c.getInventory().setItem(j, ItemStack.EMPTY);}
					} else {s.inventoryTick(parent.level(), parent, 41 + j, false);}
				}
			}
		});
		for(int i = 0; i < getPlayer().getInventory().getContainerSize(); i++) {
			var st = getPlayer().getInventory().getItem(i);
			if(st.getItem() instanceof AbstractBackpackItem bi) {
				if(!bi.bagInventoryTick(st, getPlayer(), i)) {getPlayer().getInventory().setItem(i, ItemStack.EMPTY);}
			}
		}
		for(int j = 0; j < bags.getContainerSize(); j++) {
			var s = bags.getItem(j);
			if(s != null && !s.isEmpty()) {
				if(s.getItem() instanceof AbstractBackpackItem bi) {
					bi.bagSlotTick(s, parent, j);
				}
			}
		}

	}

	public void fromNBT(CompoundTag tag, Player player) {
		this.parent = player;
		cachedInventories.clear();
		bags = new PlayerLinkedInventory(parent, 3);
		if(tag.contains("accessories")) {bags.fromTag(tag.getList("accessories", Tag.TAG_COMPOUND));}
		if(tag.contains("cursorStack")) {cursorStack = ItemStack.of(tag.getCompound("cursorStack"));}

	}

	public CompoundTag toNBT(CompoundTag tag) {
		tag.put("accessories", bags.createTag());
		tag.put("cursorStack", cursorStack.save(new CompoundTag()));
		return tag;
	}

	public CompoundTag toNBTComplete() {
		var tag = new CompoundTag();
		toNBT(tag);
		tag.put("main", this.getPlayer().getInventory().save(new ListTag()));
		return tag;
	}

	public void fromNBTComplete(CompoundTag tag, Player player) {

		fromNBT(tag, player);
		if(tag.contains("main")) {
			player.getInventory().load(tag.getList("main", Tag.TAG_COMPOUND));
		}
	}

	private <T extends Container> T cachedInventory(String name, Supplier<T> builder) {
		if(!cachedInventories.containsKey(name)) {cachedInventories.put(name, builder.get());}
		return (T) cachedInventories.get(name);
	}

	public void clearCache() {
		cachedInventories.clear();
	}


	public Container getBackPack() {
		return cachedInventory("backpack", () -> {
			if(getBags().getItem(0).getItem() instanceof AbstractBackpackItem ba) {
				return ba.getInventory(getBags().getItem(0));
			}
			return null;
		});
	}

	public Container getSatchelLeft() {
		return cachedInventory("satchelLeft", () -> {
			if(getBags().getItem(1).getItem() instanceof AbstractBackpackItem ba) {
				return ba.getInventory(getBags().getItem(1));
			}
			return null;
		});
	}

	public SimpleContainer getBags() {
		//return bags;
		return cachedInventory("bags", () -> bags);
	}

	public Container getSatchelRight() {
		return cachedInventory("satchelRight", () -> {
			if(getBags().getItem(2).getItem() instanceof AbstractBackpackItem ba) {
				return ba.getInventory(getBags().getItem(2));
			}
			return null;
		});
	}

	public OffsetInventory getHotBar() {
		var c = getHotbarSlotCount(parent);
		if(lastHotbarSize != c) {
			clearCache();
			lastHotbarSize = c;
		}
		return cachedInventory("hotbar", () -> new OffsetInventory(parent.getInventory(), 0, c));
	}

	public OffsetInventory getArmor() {
		return cachedInventory("armor", () -> new OffsetInventory(parent.getInventory(), 36, 4));
	}

	public OffsetInventory getMain() {
		return cachedInventory("main", () -> new OffsetInventory(parent.getInventory(), 9, 9));
	}

	public OffsetInventory getOffhand() {
		return cachedInventory("offhand", () -> new OffsetInventory(parent.getInventory(), 40, 1));
	}

	public List<Container> getAllInventories() {
		List<Container> res = new ArrayList<>();
		res.add(getHotBar());
		res.add(getMain());
		res.add(getArmor());
		res.add(getOffhand());
		var d = getBackPack();
		if(d != null) {res.add(d);}
		d = getSatchelLeft();
		if(d != null) {res.add(d);}
		d = getSatchelRight();
		if(d != null) {res.add(d);}
		res.add(getBags());
		return res;
	}

	public static int getHotbarSlotCount(Player player) {
		if(player.isCreative()) {return 9;} else {return 6;}
	}

	public ItemStack getAndClearCursorStack() {
		return cursorStack.copyAndClear();
	}

	public void setCursorStack(ItemStack cursorStack) {
		this.cursorStack = cursorStack;
	}

	public List<Container> getSortedPickingInventories(ItemStack sortFor) {
		List<IGridContainer> res = getAsContainers(true);

		res.sort((a, b) -> b.getQuickSlotPriority(sortFor) - a.getQuickSlotPriority(sortFor));

		return res.stream().map(IGridContainer::getInventory).toList();
	}

	public Optional<Tuple<Container, Integer>> getEmptySlotInInventory(ItemStack destinedStack) {
		for(var inv : getSortedPickingInventories(destinedStack)) {
			var v = getEmptySlot(inv);
			if(v > -1) {return Optional.of(new Tuple<>(inv, v));}
		}
		return Optional.empty();

	}

	public boolean insterStack(ItemStack stack) {
		if(stack.isDamaged()) {
			var p = getEmptySlotInInventory(stack);
			if(p.isPresent()) {
				p.get().getA().setItem(p.get().getB(), stack.copyAndClear());
				p.get().getA().getItem(p.get().getB()).setPopTime(5);
				return true;
			}
		} else {
			int i;
			do {
				i = stack.getCount();
				stack.setCount(this.addStack(stack));
			} while(!stack.isEmpty() && stack.getCount() < i);
			return stack.getCount() < i;
		}
		return false;
	}

	private int addStack(ItemStack stack) {
		var i = this.getOccupiedSlotWithRoomForStack(stack);
		if(i.isEmpty()) {
			i = this.getEmptySlotInInventory(stack);
		}

		return i.isEmpty() ? stack.getCount() : this.addStack(i.get(), stack);
	}

	public int remove(Predicate<ItemStack> shouldRemove, int maxCount) {
		int i = 0;
		boolean bl = maxCount == 0;
		for(Container inventory : getAllInventories()) {
			i += ContainerHelper.clearOrCountMatchingItems(inventory, shouldRemove, maxCount - i, bl);
		}
		i += ContainerHelper.clearOrCountMatchingItems(cursorStack, shouldRemove, maxCount - i, bl);
		if(cursorStack.isEmpty()) {
			this.getPlayer().containerMenu.setCarried(ItemStack.EMPTY);
		}
		syncHotbarToServer();
		return i;
	}

	public int addStack(Tuple<Container, Integer> pair, ItemStack stack) {
		return addStack(pair.getA(), pair.getB(), stack);
	}

	public int addStack(Container inv, int slot, ItemStack stack) {
		Item item = stack.getItem();
		int i = stack.getCount();
		ItemStack itemStack = inv.getItem(slot);
		if(itemStack.isEmpty()) {
			itemStack = new ItemStack(item, 0);
			if(stack.hasTag()) {
				itemStack.setTag(stack.getTag().copy());
			}

			inv.setItem(slot, itemStack);
		}

		int j = i;
		if(i > itemStack.getMaxStackSize() - itemStack.getCount()) {
			j = itemStack.getMaxStackSize() - itemStack.getCount();
		}

		if(j > inv.getMaxStackSize() - itemStack.getCount()) {
			j = inv.getMaxStackSize() - itemStack.getCount();
		}

		if(j == 0) {
			return i;
		} else {
			i -= j;
			itemStack.grow(j);
			itemStack.setPopTime(5);
			return i;
		}
	}

	public Optional<Tuple<Container, Integer>> getOccupiedSlotWithRoomForStack(ItemStack stack) {
		if(this.canStackAddMore(this.getHotBar().getItem(this.parent.getInventory().selected), stack)) {
			return Optional.of(new Tuple<>(this.getHotBar(), this.parent.getInventory().selected));
		} else if(this.canStackAddMore(this.getOffhand().getItem(0), stack)) {
			return Optional.of(new Tuple<>(this.getOffhand(), 0));
		} else {
			for(var inv : getSortedPickingInventories(stack)) {
				for(int i = 0; i < inv.getContainerSize(); i++) {
					if(this.canStackAddMore(inv.getItem(i), stack)) {
						return Optional.of(new Tuple<>(inv, i));
					}
				}
			}
			return Optional.empty();
		}
	}

	private boolean canStackAddMore(ItemStack existingStack, ItemStack stack) {
		return !existingStack.isEmpty()
				&& ItemStack.isSameItemSameTags(existingStack, stack)
				&& existingStack.isStackable()
				&& existingStack.getCount() < existingStack.getMaxStackSize()
				&& existingStack.getCount() < 64;
	}

	public int getEmptySlot(Container inventory) {
		for(int i = 0; i < inventory.getContainerSize(); i++) {
			if(inventory.getItem(i).isEmpty()) {
				return i;
			}
		}
		return -1;
	}

	public CombinedInventory getCombinedInventory() {
		return new CombinedInventory(this.getAllInventories());
	}

	/**
	 * return the classic player inventory if player is in creative, or a CombinedInventory of all the survival bags, hotbar etc... (except backpack/satchel inventory)
	 */
	public static Container getPlayerCombinedInventory(Player playerEntity) {
		if(playerEntity.isCreative())
			return playerEntity.getInventory();
		return Components.PLAYER_INVENTORY.get(playerEntity).getInventory().getCombinedInventory();
	}

	public static CustomPlayerInventory getSurvivalInventory(Player playerEntity) {
		return Components.PLAYER_INVENTORY.get(playerEntity).getInventory();
	}

	@Override
	public void onCharacterLoad(Player playerEntity, String s, ApiCharacterValues apiCharacterValues, @Nullable String s1) {
		this.clearCache();
	}

	public static CompoundTag serializer(CustomPlayerInventory inst) {
		return inst.toNBTComplete();
	}

	public static void unserializer(CustomPlayerInventory inst, CompoundTag nbt) {
		inst.fromNBTComplete(nbt, inst.getPlayer());
	}

	public static class PlayerLinkedInventory extends SlotedSimpleInventory {
		public final Player player;

		public PlayerLinkedInventory(Player player, int size) {
			super(size);
			this.player = player;
		}
	}


	public void syncHotbarToServer() {
		if(getPlayer().isCreative()) {
			var hot = this.getHotBar();
			var cont = new ItemStack[hot.getContainerSize()];
			for(int i = 0; i < hot.getContainerSize(); i++) {
				cont[i] = hot.getItem(i);
			}
			Channels.MAIN.clientHandle().send(new InventoryPackets.SyncCreativeHotbar(cont));
		}

	}

	public boolean InventoryScreenNeedRefresh = false;

	public static void openInventoryScreen(Player player) {
		MenuProvider screen = new MenuProvider() {
			@Nullable
			@Override
			public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {

				var inv = player.getComponent(Components.PLAYER_INVENTORY).getInventory();
				return new VanillaPlayerInvMokup(syncId, player, new BagsGrid(inv, "bags", inv.getBags(), 1, 3));
			}

			@Override
			public Component getDisplayName() {
				return Component.literal("Inventory");
			}
		};
		player.openMenu(screen);
	}

	public static class VanillaPlayerInvMokup extends MultiInvScreenHandler {
		public VanillaPlayerInvMokup(int syncId, Inventory playerInventory) {
			super(syncId, playerInventory);
		}

		public VanillaPlayerInvMokup(int syncId, Player player, IGridContainer... inventories) {
			super(syncId, player, inventories);
		}

		public VanillaPlayerInvMokup(int syncId, Player player, boolean empty) {
			super(syncId, player, empty);

		}

		@Override
		public MenuType<? extends MultiInvScreenHandler> type() {
			return Containers.PLAYER;
		}
	}
}
