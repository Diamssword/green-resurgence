package com.diamssword.greenresurgence.items.cosmetics;

import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.containers.Containers;
import com.diamssword.greenresurgence.containers.MultiInvScreenHandler;
import com.diamssword.greenresurgence.containers.grids.GridContainer;
import com.diamssword.greenresurgence.containers.grids.IGridContainer;
import com.diamssword.greenresurgence.items.helpers.IGuiStackPacketReceiver;
import com.diamssword.greenresurgence.systems.Components;
import io.wispforest.owo.itemgroup.OwoItemSettings;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class PimpboyItem extends Item implements IGuiStackPacketReceiver {


	public PimpboyItem() {
		super(new OwoItemSettings().group(MItems.GROUP).tab(1).maxCount(1));
	}


	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		if(!user.getWorld().isClient)
			Containers.createHandler(user, user.getBlockPos(), (sync, inv, p1) -> new ScreenHandler(sync, user));
		return TypedActionResult.success(user.getStackInHand(hand));
	}

	@Override
	public void receiveGuiPacket(ServerPlayerEntity player, ItemStack handStack, NbtCompound received) {
		if(received.contains("apply")) {
			if(player.currentScreenHandler instanceof ScreenHandler sc) {
				var pd = Components.PLAYER_INVENTORY.get(player);
				var st = sc.getInventory("pimpboy").getInventory().getStack(0);
				if(st.getItem() instanceof HoloStyleFloppy sf) {
					if(sf instanceof HoloStyleEditableFloppy edf) {
						pd.setHoloStyle(edf.getHoloStyle(st));
					} else {
						var nb = st.getNbt();
						if(nb != null && nb.contains("style"))
							pd.setHoloStyle(nb.getString("style"));
					}
				} else
					pd.setHoloStyle("default");
			}
		}
	}

	public static class ScreenHandler extends MultiInvScreenHandler {

		public ScreenHandler(int syncId, PlayerInventory playerInventory) {
			super(syncId, playerInventory);
		}

		@Override
		protected Slot createSlot(IGridContainer container, int index, int x, int y) {
			if(container.getName().equals("pimpboy")) {
				return new Slot(container.getInventory(), index, x, y) {
					@Override
					public boolean canInsert(ItemStack stack) {return stack.getItem() instanceof HoloStyleFloppy;}
				};
			}

			return super.createSlot(container, index, x, y);
		}

		public ScreenHandler(int syncId, PlayerEntity player) {
			super(syncId, player, new GridContainer("pimpboy", 1, 1));
		}

		@Override
		public void onClosed(PlayerEntity player) {
			super.onClosed(player);
			if(!player.getWorld().isClient) {
				var st = this.getInventory("pimpboy").getInventory().getStack(0);
				if(!player.giveItemStack(st))
					player.dropItem(st, true);
			}
		}

		@Override
		public ScreenHandlerType<PimpboyItem.ScreenHandler> type() {
			return Containers.PIMPBOY_ITEM;
		}
	}
}
