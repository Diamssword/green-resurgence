package com.diamssword.greenresurgence.blockEntities;

import com.diamssword.greenresurgence.containers.Containers;
import com.diamssword.greenresurgence.containers.EquipmentScreenHandler;
import com.diamssword.greenresurgence.containers.grids.GridContainer;
import com.diamssword.greenresurgence.systems.equipement.IEquipementItem;
import com.diamssword.greenresurgence.systems.equipement.IEquipmentBlueprint;
import com.diamssword.greenresurgence.systems.equipement.IEquipmentDef;
import com.diamssword.greenresurgence.systems.equipement.StackBasedEquipment;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerListener;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class EquipmentTinkererBlockEntity extends BlockEntity {

	protected SimpleContainer inventory = new SimpleContainer(1);
	protected SimpleContainer upgrades;
	protected Item currentTool = null;
	private final Set<ServerPlayer> trackedPlayers = new HashSet<>();
	private StackBasedEquipment currentEquipment;
	private ContainerListener currentListener;

	public EquipmentTinkererBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		inventory.addListener(this::onToolChange);
	}

	protected void onToolChange(Container unused) {
		if(level != null && !level.isClientSide) {
			var stack = inventory.getItem(0);
			IEquipmentDef oldEquipment = null;
			if(currentEquipment != null)
				oldEquipment = currentEquipment.getEquipment();
			if(stack.getItem() instanceof IEquipmentBlueprint bp) {
				currentEquipment = new StackBasedEquipment(bp.getEquipment(), stack);
			} else if(stack.getItem() instanceof IEquipementItem bp) {
				currentEquipment = new StackBasedEquipment(bp.getEquipment(stack).getEquipment(), stack);
			} else
				currentEquipment = null;
			if(stack.getItem() != currentTool && (currentEquipment == null || oldEquipment != currentEquipment.getEquipment())) {
				recreateUpgradeInv();
			} else {
				updateContent();
			}
		}
		markUpdate();
	}

	protected void updateContent() {
		currentTool = inventory.getItem(0).getItem();
		if(upgrades != null && currentEquipment != null) {

			upgrades.removeListener(currentListener);
			var slots = currentEquipment.getEquipment().getSlots();
			for(int i = 0; i < slots.length; i++) {
				upgrades.setItem(i, currentEquipment.getUpgradeItem(slots[i]));
			}
			currentListener = this::upgradeListener;
			upgrades.addListener(currentListener);
		}
	}

	protected void upgradeListener(Container inv) {
		if(currentEquipment != null) {
			var slots = currentEquipment.getEquipment().getSlots();
			for(int i = 0; i < slots.length; i++) {
				currentEquipment.setUpgrade(inv.getItem(i), slots[i]);
			}
			currentEquipment.save();
			if(currentEquipment.isMinimalUpgradesSet() && currentTool instanceof IEquipmentBlueprint bp) {
				var nbts = currentEquipment.stack.getTag();
				var st = bp.getEquipment().getEquipmentItem().getDefaultInstance();
				st.setTag(nbts);
				st.hideTooltipPart(ItemStack.TooltipPart.MODIFIERS);
				inventory.setItem(0, st);
			} else if(!currentEquipment.isMinimalUpgradesSet() && currentTool instanceof IEquipementItem bp) {
				var nbts = currentEquipment.stack.getTag();
				var st = new ItemStack(currentEquipment.getEquipment().getBlueprintItem(), 1);
				st.setTag(nbts);
				inventory.setItem(0, st);
			}

		}
	}

	protected void recreateUpgradeInv() {
		currentTool = inventory.getItem(0).getItem();
		IEquipmentDef edef = null;
		if(currentTool instanceof IEquipementItem eqi) {
			edef = eqi.getEquipment(inventory.getItem(0)).getEquipment();
		} else if(currentTool instanceof IEquipmentBlueprint bp) {
			edef = bp.getEquipment();
		}
		if(edef != null) {
			upgrades = new SimpleContainer(edef.getSlots().length);
		} else
			upgrades = null;
		updateContent();
		level.getServer().execute(() -> new HashSet<>(trackedPlayers).forEach((p) -> {
			p.closeContainer();
			openInventory(p);
		}));

	}

	public void openInventory(ServerPlayer player) {
		if(currentTool == null) {
			onToolChange(null);
		}
		trackedPlayers.add(player);
		Containers.createHandler(player, worldPosition, (sync, inv, p1) -> {
			var handler = new EquipmentScreenHandler(sync, player, new EquipmentGrid(inventory), upgrades);
			handler.onClosed = () -> trackedPlayers.remove(player);
			return handler;
		});

	}

	public SimpleContainer getInventory() {
		return inventory;
	}

	protected void markUpdate() {
		this.setChanged();
		if(this.level instanceof ServerLevel sw) {sw.getChunkSource().blockChanged(worldPosition);}
	}

	@Override
	public void saveAdditional(CompoundTag nbt) {
		nbt.put("inventory", inventory.createTag());
		super.saveAdditional(nbt);
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
		if(nbt.contains("inventory")) {
			inventory.fromTag(nbt.getList("inventory", Tag.TAG_COMPOUND));
		}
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

	public static class EquipmentGrid extends GridContainer {

		public EquipmentGrid(Container inv) {
			super("tool_slot", inv, 1, inv.getContainerSize());
		}

		@Override
		public Slot createSlotFor(int index, int x, int y) {
			return new EquipmentScreenHandler.EquipmentSlot(this.getInventory(), index, x, y);
		}
	}
}
