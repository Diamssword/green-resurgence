package com.diamssword.greenresurgence.blockEntities;

import com.diamssword.greenresurgence.containers.Containers;
import com.diamssword.greenresurgence.containers.MultiInvScreenHandler;
import com.diamssword.greenresurgence.containers.grids.GridContainer;
import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.CraftPackets;
import com.diamssword.greenresurgence.systems.crafting.*;
import com.diamssword.greenresurgence.systems.crafting.stonecutters.IStoneCutterTypeRecipe;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class StoneCutterBlockEntity extends BlockEntity implements ICraftingTile<IStoneCutterTypeRecipe> {


	private ResourceLocation collection;
	private SimpleContainer slot = new SimpleContainer(1);

	public StoneCutterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		this.slot.addListener(c -> {

		});
	}

	public StoneCutterBlockEntity setCollection(ResourceLocation collectionID) {
		this.collection = collectionID;
		return this;
	}

	public SimpleContainer getSlot() {
		return slot;
	}

	@Nullable
	public ResourceLocation getCollection() {
		return this.collection;
	}

	@Override
	public void saveAdditional(CompoundTag nbt) {
		super.saveAdditional(nbt);
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
	}

	@Nullable
	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag() {
		return saveWithoutMetadata();
	}

	@Override
	public boolean isCraftAllowed(ComposedIdentifier recipeID, @Nullable Player player) {
		return collection != null && collection.equals(recipeID.getCollection());
	}


	@Override
	public boolean tryCraft(ComposedIdentifier recipeID, @Nullable CraftExtraControl control, @Nullable Player player) {
		if(player != null && !player.level().isClientSide() && isCraftAllowed(recipeID, player)) {

			return Recipes.getStoneCutter(this.collection).map(c -> {
				var item = new ResourceLocation(recipeID.getId());
				var input = UniversalResource.fromItem(getSlot().getItem(0));
				var ls = c.getResultForInput(input, player).stream().filter(p -> p.getID().equals(item)).findFirst();
				if(ls.isPresent()) {
					var res = ls.get().asItem();
					if(!res.isEmpty()) {
						int cnt = 1;
						var st = getSlot().getItem(0);
						if(control != null)
							cnt = control.getOperationCount(ls.get());
						cnt = Math.min(st.getCount(), cnt);
						st.shrink(cnt);
						var coll = CraftExtraControl.applyMultiplierToItemStack(res, cnt);
						coll.forEach(i -> {
							if(!player.addItem(i))
								net.minecraft.world.Containers.dropContents(player.level(), player.blockPosition(), NonNullList.withSize(1, i));
						});
						return true;
					}
				}
				return false;
			}).orElse(false);
		}
		Channels.MAIN.clientHandle().send(new CraftPackets.RequestCraft(worldPosition, recipeID, control == null ? new CraftExtraControl(false, false) : control));
		return true;
	}

	@Override
	public CraftingProvider getCraftingProvider(@Nullable Player player) {
		return new CraftingProvider();
	}

	@Override
	public Optional<IStoneCutterTypeRecipe> recipeFromId(ComposedIdentifier id) {
		return Recipes.getStoneCutter(id.getCollection());
	}

	@Override
	public void handleStatusRequest(int requestIndex, ComposedIdentifier recipeID, ServerPlayer playerEntity) {

	}

	@Override
	public void receiveStatus(int requestIndex, CraftingResult result) {

	}

	@Override
	public void setRemoved() {
		super.setRemoved();
	}

	@Override
	public void requestStatus(ComposedIdentifier recipeID, Player player, Consumer<CraftingResult> result) {

	}

	public static class ScreenHandler extends MultiInvScreenHandler {
		private StoneCutterBlockEntity be;

		public ScreenHandler(int syncId, Inventory playerInventory) {
			super(syncId, playerInventory);
		}

		public ScreenHandler(int syncId, Player player, StoneCutterBlockEntity te) {
			super(syncId, player, new GridContainer("slot", te.getSlot(), 1, 1));
			be = te;
		}

		@Override
		public void removed(Player player) {

			super.removed(player);
			if(!player.level().isClientSide) {
				ItemStack stack = be.getSlot().removeItemNoUpdate(0);
				if(!player.getInventory().add(stack)) {
					net.minecraft.world.Containers.dropContents(player.level(), player.blockPosition(), NonNullList.withSize(1, stack));
				}
			}
		}

		@Override
		public MenuType<StoneCutterBlockEntity.ScreenHandler> type() {
			return Containers.STONE_CUTTER;
		}

	}
}
