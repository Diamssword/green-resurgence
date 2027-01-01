package com.diamssword.greenresurgence.items.cosmetics;

import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.containers.Containers;
import com.diamssword.greenresurgence.containers.MultiInvScreenHandler;
import com.diamssword.greenresurgence.containers.grids.GridContainer;
import com.diamssword.greenresurgence.containers.grids.IGridContainer;
import com.diamssword.greenresurgence.items.helpers.IGuiStackPacketReceiver;
import com.diamssword.greenresurgence.systems.Components;
import io.wispforest.owo.itemgroup.OwoItemSettings;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class PimpboyItem extends Item implements IGuiStackPacketReceiver {


	public PimpboyItem() {
		super(new OwoItemSettings().group(MItems.GROUP).tab(1).maxCount(1));
	}


	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		if(!user.level().isClientSide)
			Containers.createHandler(user, user.blockPosition(), (sync, inv, p1) -> new ScreenHandler(sync, user));
		return InteractionResultHolder.success(user.getItemInHand(hand));
	}

	@Override
	public void receiveGuiPacket(ServerPlayer player, ItemStack handStack, CompoundTag received) {
		if(received.contains("apply")) {
			if(player.containerMenu instanceof ScreenHandler sc) {
				var pd = Components.PLAYER_INVENTORY.get(player);
				var st = sc.getInventory("pimpboy").getInventory().getItem(0);
				if(st.getItem() instanceof HoloStyleFloppy sf) {
					if(sf instanceof HoloStyleEditableFloppy edf) {
						pd.setHoloStyle(edf.getHoloStyle(st));
					} else {
						var nb = st.getTag();
						if(nb != null && nb.contains("style"))
							pd.setHoloStyle(nb.getString("style"));
					}
				} else
					pd.setHoloStyle("default");
			}
		} else if(received.contains("alphas")) {
			if(player.containerMenu instanceof ScreenHandler sc) {
				var pd = Components.PLAYER_INVENTORY.get(player);
				pd.setHoloStyleAlphas(Mth.clamp(received.getInt("main"), 0, 255), Mth.clamp(received.getInt("bg"), 0, 255));
			}
		}
	}

	public static class ScreenHandler extends MultiInvScreenHandler {

		public ScreenHandler(int syncId, Inventory playerInventory) {
			super(syncId, playerInventory);
		}

		@Override
		protected Slot createSlot(IGridContainer container, int index, int x, int y) {
			if(container.getName().equals("pimpboy")) {
				return new Slot(container.getInventory(), index, x, y) {
					@Override
					public boolean mayPlace(ItemStack stack) {return stack.getItem() instanceof HoloStyleFloppy;}
				};
			}

			return super.createSlot(container, index, x, y);
		}

		public ScreenHandler(int syncId, Player player) {
			super(syncId, player, new GridContainer("pimpboy", 1, 1));
		}

		@Override
		public void removed(Player player) {
			super.removed(player);
			if(!player.level().isClientSide) {
				var st = this.getInventory("pimpboy").getInventory().getItem(0);
				if(!player.addItem(st))
					player.drop(st, true);
			}
		}

		@Override
		public MenuType<PimpboyItem.ScreenHandler> type() {
			return Containers.PIMPBOY_ITEM;
		}
	}
}
