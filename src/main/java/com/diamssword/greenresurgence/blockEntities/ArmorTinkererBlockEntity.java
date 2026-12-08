package com.diamssword.greenresurgence.blockEntities;

import com.diamssword.greenresurgence.blocks.ArmorTinkererBlock;
import com.diamssword.greenresurgence.containers.Containers;
import com.diamssword.greenresurgence.containers.EquipmentScreenHandler;
import com.diamssword.greenresurgence.containers.grids.ContainerArmorGrid;
import com.diamssword.greenresurgence.containers.grids.IGridContainer;
import com.diamssword.greenresurgence.systems.equipement.Equipments;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class ArmorTinkererBlockEntity extends MultiEquipmentTinkererBlockEntity {
	public ArmorTinkererBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		inventory.addListener((l) -> markUpdate());
	}


	public ItemStack getArmorStack(EquipmentSlot slot) {
		if(inventory != null) {
			return inventory.getItem(revertedArmorIndex(slot));
		}
		return ItemStack.EMPTY;
	}

	public static int revertedArmorIndex(EquipmentSlot slot) {
		switch(slot) {
			case FEET -> {
				return 3;
			}
			case LEGS -> {
				return 2;
			}
			case CHEST -> {
				return 1;
			}
			default -> {
				return 0;
			}
		}
	}

	@Override
	public void openInventory(ServerPlayer player) {
		if(currentTools[0] == null) {
			onToolChange(null);
		}
		trackedPlayers.add(player);
		Containers.createHandler(player, worldPosition, (sync, inv, p1) -> {
			var handler = new Container(sync, player, new Grid(inventory, 1, 4), upgrades);
			handler.onClosed = () -> trackedPlayers.remove(player);
			return handler;
		});

	}

	@Override
	public void saveAdditional(CompoundTag nbt) {
		if(!this.getBlockState().getValue(ArmorTinkererBlock.BOTTOM)) {
			return;
		}
		super.saveAdditional(nbt);
	}

	@Override
	public void load(CompoundTag nbt) {
		if(!this.getBlockState().getValue(ArmorTinkererBlock.BOTTOM)) {return;}
		super.load(nbt);
	}

	public static class Container extends EquipmentScreenHandler {
		public Container(int syncId, Inventory playerInventory) {
			super(syncId, playerInventory);
		}

		public Container(int syncId, Player player, IGridContainer inventory, SimpleContainer... upgrades) {
			super(syncId, player, inventory, upgrades);
		}

		@Override
		public MenuType<Container> type() {
			return Containers.ARMOR_TINKERER;
		}
	}

	public static class Grid extends ContainerArmorGrid {
		protected static final ArmorItem.Type[] EQUIPMENT_SLOT_ORDER = new ArmorItem.Type[]{ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS};

		public Grid(net.minecraft.world.Container inv, int width, int height) {
			super("tool_slot", inv, width, height);
		}

		public Grid(String s, int width, int height) {
			super(s, width, height);
		}

		@Override
		public int getQuickSlotPriority(ItemStack item) {
			return 2000;
		}

		@Override
		public Slot createSlotFor(int slotIndex, int x, int y) {

			return new Slot(this.getInventory(), slotIndex, x, y) {
				@Override
				public int getMaxStackSize() {
					return 1;
				}

				@Override
				public boolean mayPlace(ItemStack stack) {
					var eq = Equipments.getEquipment("armor", EQUIPMENT_SLOT_ORDER[slotIndex].getName());
					return eq.filter(iEquipmentDef -> stack.getItem() == iEquipmentDef.getBlueprintItem() || stack.getItem() == iEquipmentDef.getEquipmentItem()).isPresent();

				}

				@Override
				public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
					return Pair.of(InventoryMenu.BLOCK_ATLAS, EMPTY_ARMOR_SLOT_TEXTURES[slotIndex]);
				}
			};
		}
	}
}
