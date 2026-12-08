package com.diamssword.greenresurgence.items;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.containers.Containers;
import com.diamssword.greenresurgence.containers.FilteredInventory;
import com.diamssword.greenresurgence.containers.MultiInvScreenHandler;
import com.diamssword.greenresurgence.containers.grids.GridContainer;
import com.diamssword.greenresurgence.containers.grids.IGridContainer;
import com.diamssword.greenresurgence.entities.vehicles.VehicleWithInventory;
import io.wispforest.owo.itemgroup.OwoItemSettings;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class VehicleToolKit extends Item {
	public VehicleToolKit() {
		super(new OwoItemSettings().group(MItems.GROUP).tab(1));
	}

	private IGridContainer[] createContainers(ServerPlayer player, VehicleWithInventory ve) {
		List<IGridContainer> grids = new ArrayList<IGridContainer>();
		var chest = new FilteredInventory(1, (t, s) -> s.isEmpty() || s.getItem() == Items.CHEST).setSingleItem(true);
		var dye = new FilteredInventory(1, (t, s) -> s.isEmpty() || s.getItem() instanceof DyeItem).setSingleItem(true);
		if(ve.canBeDyed()) {
			grids.add(new GridContainer("dye", dye, 1, 1));
		}
		if(ve.canHaveChest()) {
			if(ve.hasChest()) {
				chest.setItem(0, new ItemStack(Items.CHEST));
			}
			grids.add(new GridContainer("chest", chest, 1, 1));
		}
		return grids.toArray(new IGridContainer[0]);
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		super.appendHoverText(stack, world, tooltip, context);
		tooltip.add(Component.translatable("item." + GreenResurgence.ID + ".vehicle_toolkit.desc"));
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player user, LivingEntity entity, InteractionHand hand) {
		if(entity instanceof VehicleWithInventory ve) {

			if(!user.level().isClientSide) {
				Containers.createHandler(user, user.blockPosition(), (sync, inv, p1) -> new VehicleToolKit.ScreenHandler(sync, ve, user, createContainers((ServerPlayer) p1, ve)));
				return InteractionResult.CONSUME;
			}
		}
		return super.interactLivingEntity(stack, user, entity, hand);
	}

	public static void onGuiClosed(ScreenHandler handler, Player player, VehicleWithInventory vehicle) {
		var invC = handler.getInventory("chest");
		var invD = handler.getInventory("dye");
		if(vehicle.isDeadOrDying() || vehicle.isRemoved()) {
			if(invC != null)
				player.drop(invC.getInventory().getItem(0), true);
			if(invD != null)
				player.drop(invD.getInventory().getItem(0), true);
			return;
		}
		if(invC != null) {
			if(invC.getInventory().getItem(0).getItem() == Items.CHEST)
				vehicle.setHasChest(true);
			else
				vehicle.removeChest();
		}
		if(invD != null) {
			if(invD.getInventory().getItem(0).getItem() instanceof DyeItem d) {
				vehicle.setColor(d.getDyeColor());
			}
		}
	}

	public static class ScreenHandler extends MultiInvScreenHandler {
		private final VehicleWithInventory vehicle;

		public ScreenHandler(int syncId, Inventory playerInventory) {
			super(syncId, playerInventory);
			this.vehicle = null;
		}

		public ScreenHandler(int syncId, VehicleWithInventory vehicle, Player player, IGridContainer... inventories) {
			super(syncId, player, inventories);
			this.vehicle = vehicle;
		}

		@Override
		public void removed(Player player) {
			super.removed(player);
			if(vehicle != null)
				onGuiClosed(this, player, vehicle);

		}

		@Override
		public MenuType<VehicleToolKit.ScreenHandler> type() {
			return Containers.VEHICLE_TOOLKIT;
		}
	}
}
