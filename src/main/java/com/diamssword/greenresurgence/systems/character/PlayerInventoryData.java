package com.diamssword.greenresurgence.systems.character;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.containers.player.CustomPlayerInventory;
import com.diamssword.greenresurgence.containers.player.HoloPanelConfig;
import com.diamssword.greenresurgence.containers.player.HoloStyle;
import com.diamssword.greenresurgence.items.cosmetics.HoloStyles;
import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.InventoryPackets;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.crafting.ComposedIdentifier;
import com.diamssword.greenresurgence.systems.crafting.PendingCraft;
import com.diamssword.greenresurgence.systems.crafting.Recipes;
import com.diamssword.greenresurgence.systems.crafting.TimedCraftingProvider;
import dev.onyxstudios.cca.api.v3.component.ComponentV3;
import dev.onyxstudios.cca.api.v3.component.sync.AutoSyncedComponent;
import dev.onyxstudios.cca.api.v3.component.tick.ClientTickingComponent;
import dev.onyxstudios.cca.api.v3.component.tick.ServerTickingComponent;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public class PlayerInventoryData implements ComponentV3, ServerTickingComponent, ClientTickingComponent, AutoSyncedComponent {

	private TimedCraftingProvider crafterProvider = new TimedCraftingProvider();
	private final CustomPlayerInventory inventory = new CustomPlayerInventory();
	public final Player player;
	private String holoStyleId = "default";
	private HoloStyle holoStyle = HoloStyles.DEFAULT;
	private HoloPanelConfig[] panels = new HoloPanelConfig[0];
	private NonNullList<ItemStack> bags = NonNullList.withSize(3, ItemStack.EMPTY);

	public PlayerInventoryData(Player e) {
		this.player = e;
		inventory.fromNBT(new CompoundTag(), player);
		if(!e.level().isClientSide) {
			crafterProvider.onNewRecipeQueued(() -> player.syncComponent(Components.PLAYER_INVENTORY));
		}
	}

	public void setHoloStyle(HoloStyle style) {
		this.holoStyle = style;
		if(!player.level().isClientSide) {
			this.holoStyleId = "Custom";
			Components.PLAYER_INVENTORY.sync(player);
		}
	}

	public void setHoloStyleAlphas(int main, int secondary) {
		this.holoStyle = this.holoStyle.copyWithAlphas(main, secondary);
		if(!player.level().isClientSide) {
			Components.PLAYER_INVENTORY.sync(player);
		}
	}

	@Override
	public boolean shouldSyncWith(ServerPlayer player) {
		return true;
	}

	public TimedCraftingProvider getCrafterProvider() {
		crafterProvider.setForPlayer(player);
		return crafterProvider;
	}

	public CustomPlayerInventory getInventory() {
		return inventory;
	}

	public ItemStack getBackpackStack() {
		return bags.get(0);
	}

	public ItemStack getLeftSatchel() {
		return bags.get(1);
	}

	public ItemStack getRightSatchel() {
		return bags.get(2);
	}

	public ItemStack getBag(int index) {
		if(index > -1 && index < bags.size())
			return bags.get(index);
		return ItemStack.EMPTY;
	}

	public void setBackpackStack(ItemStack stack) {
		bags.set(0, stack);
	}

	public void syncHoloPanels(HoloPanelConfig[] panels) {
		this.panels = panels;
		if(GreenResurgence.clientHelper.isClient()) {
			var ls = new ListTag();
			for(HoloPanelConfig panel : this.panels) {
				ls.add(panel.toNBT());
			}
			var c = new CompoundTag();
			c.put("ls", ls);
			Channels.MAIN.clientHandle().send(new InventoryPackets.SyncHoloPanels(c));
		}
	}

	@Override
	public void clientTick() {
		crafterProvider.tickClient(player);
		inventory.updateItems();
	}

	@Override
	public void serverTick() {
		crafterProvider.tick(player);
		inventory.updateItems();
		var bl = false;
		for(int i = 0; i < 3; i++) {
			var i1 = inventory.getBags().getItem(i);
			if(bags.get(i).getItem() != i1.getItem()) {
				bags.set(i, i1.copy());
				bl = true;
			}
		}
		if(bl)
			player.syncComponent(Components.PLAYER_INVENTORY);
		if(inventory.InventoryScreenNeedRefresh) {
			CustomPlayerInventory.openInventoryScreen(player);
			inventory.InventoryScreenNeedRefresh = false;
		}
	}

	public String getHoloStyleId() {
		return holoStyleId;
	}

	public HoloStyle getHoloStyle() {
		return holoStyle;
	}

	@Contract(mutates = "param1")
	@Override
	public void writeSyncPacket(FriendlyByteBuf buf, ServerPlayer recipient) {
		CompoundTag tag = new CompoundTag();

		if(recipient == player) {
			ListTag pendingCrafts = new ListTag();
			this.crafterProvider.getPendingCrafts().forEach(c -> {
				pendingCrafts.add(StringTag.valueOf(c.recipe.getId().toString()));
			});
			tag.put("pendingcrafts", pendingCrafts);
			tag.put("holoStyle", holoStyle.toNBT());
			tag.putString("holoStyleId", holoStyleId);
			var ls = new ListTag();
			for(HoloPanelConfig panel : this.panels) {
				ls.add(panel.toNBT());
			}
			tag.put("holoPanels", ls);
		}
		var ls = new ListTag();
		this.bags.forEach(i -> {
			ls.add(i.save(new CompoundTag()));
		});
		tag.put("bags", ls);
		buf.writeNbt(tag);
	}

	@Override
	public void applySyncPacket(FriendlyByteBuf buf) {
		CompoundTag tag = buf.readNbt();
		if(tag != null) {
			if(tag.contains("pendingcrafts")) {
				var ls = tag.getList("pendingcrafts", Tag.TAG_STRING);
				crafterProvider.clearPendings();
				ls.forEach(l1 -> {
					var r = Recipes.getRecipe(new ComposedIdentifier(l1.getAsString()));
					r.ifPresent(recipe -> crafterProvider.addPending(new PendingCraft(recipe)));
				});
			}
			if(tag.contains("holoStyle")) {
				this.holoStyle = HoloStyle.fromNBT(tag.getCompound("holoStyle"));
			}
			if(tag.contains("holoStyleId"))
				this.holoStyleId = tag.getString("holoStyleId");
			else
				this.holoStyleId = "default";
			if(tag.contains("holoPanels")) {
				var ls = tag.getList("holoPanels", Tag.TAG_COMPOUND);
				this.panels = new HoloPanelConfig[ls.size()];
				for(int i = 0; i < ls.size(); i++) {
					this.panels[i] = HoloPanelConfig.fromNBT(ls.getCompound(i));
				}
			}
			if(tag.contains("bags")) {
				var ls = tag.getList("bags", Tag.TAG_COMPOUND);
				for(int i = 0; i < ls.size(); i++) {
					if(i < bags.size())
						bags.set(i, ItemStack.of(ls.getCompound(i)));
				}
			}
		}
	}

	@Override
	public void readFromNbt(@NotNull CompoundTag tag) {
		inventory.fromNBT(tag, player);
		if(tag.contains("crafter")) {
			crafterProvider = new TimedCraftingProvider(tag.getCompound("crafter"));
			if(!player.level().isClientSide)
				crafterProvider.onNewRecipeQueued(() -> player.syncComponent(Components.PLAYER_INVENTORY));
		}
		if(tag.contains("holoStyle"))
			holoStyle = HoloStyle.fromNBT(tag.getCompound("holoStyle"));
		if(tag.contains("holoStyleId"))
			this.holoStyleId = tag.getString("holoStyleId");
		else
			this.holoStyleId = "default";
		if(tag.contains("holoPanels")) {
			var ls = tag.getList("holoPanels", Tag.TAG_COMPOUND);
			this.panels = new HoloPanelConfig[ls.size()];
			for(int i = 0; i < ls.size(); i++) {
				this.panels[i] = HoloPanelConfig.fromNBT(ls.getCompound(i));
			}
		}
	}

	@Override
	public void writeToNbt(CompoundTag tag) {
		tag.put("crafter", crafterProvider.toNBT());
		tag.put("holoStyle", holoStyle.toNBT());
		tag.putString("holoStyleId", holoStyleId);
		var ls = new ListTag();
		for(HoloPanelConfig panel : this.panels) {
			ls.add(panel.toNBT());
		}
		tag.put("holoPanels", ls);
		inventory.toNBT(tag);

	}

	public void setHoloStyle(String styleId) {
		if(styleId.equals("default")) {
			this.holoStyle = HoloStyles.DEFAULT;
			this.holoStyleId = "default";
		} else {
			if(HoloStyles.getKeys().contains(styleId)) {
				this.holoStyle = HoloStyles.get(styleId);
				this.holoStyleId = styleId;
			}
		}
		Components.PLAYER_INVENTORY.sync(player);
	}

	public void setHoloPanels(HoloPanelConfig[] cfg) {
		this.panels = cfg;
	}

	public HoloPanelConfig[] getHoloPanels() {
		return panels;
	}
}
