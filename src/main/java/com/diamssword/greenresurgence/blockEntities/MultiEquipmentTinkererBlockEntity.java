package com.diamssword.greenresurgence.blockEntities;

import com.diamssword.greenresurgence.containers.Containers;
import com.diamssword.greenresurgence.containers.EquipmentScreenHandler;
import com.diamssword.greenresurgence.containers.SlotedSimpleInventory;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class MultiEquipmentTinkererBlockEntity extends BlockEntity {

	protected SlotedSimpleInventory inventory = new SlotedSimpleInventory(equipmentsSlots());
	protected SimpleContainer[] upgrades = new SimpleContainer[equipmentsSlots()];
	protected Item[] currentTools = new Item[equipmentsSlots()];
	protected final Set<ServerPlayer> trackedPlayers = new HashSet<>();
	private final StackBasedEquipment[] currentEquipments = new StackBasedEquipment[equipmentsSlots()];
	private ContainerListener[] currentListener = new ContainerListener[equipmentsSlots()];

	public int equipmentsSlots() {
		return 4;
	}

	public MultiEquipmentTinkererBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		inventory.addListener(this::onToolChange);
	}

	protected void onToolChange(Container unused) {
		if(level != null && !level.isClientSide) {
			boolean flag = false;
			for(int i = 0; i < inventory.getContainerSize(); i++) {
				var stack = inventory.getItem(i);
				IEquipmentDef oldEquipment = null;
				if(currentEquipments[i] != null)
					oldEquipment = currentEquipments[i].getEquipment();
				if(stack.getItem() instanceof IEquipmentBlueprint bp) {
					currentEquipments[i] = new StackBasedEquipment(bp.getEquipment(), stack);
				} else if(stack.getItem() instanceof IEquipementItem bp) {
					currentEquipments[i] = new StackBasedEquipment(bp.getEquipment(stack).getEquipment(), stack);
				} else
					currentEquipments[i] = null;
				if(stack.getItem() != currentTools[i] && (currentEquipments[i] == null || oldEquipment != currentEquipments[i].getEquipment())) {
					flag = true;
				} else
					updateContent(i);
			}
			if(flag)
				recreateUpgradeInv();
		}

		markUpdate();
	}

	protected void updateContent(int index) {
		if(upgrades[index] != null) {
			upgrades[index].removeListener(currentListener[index]);

			currentTools[index] = inventory.getItem(index).getItem();
			if(currentEquipments[index] != null) {
				var slots = currentEquipments[index].getEquipment().getSlots();
				for(int i = 0; i < slots.length; i++) {
					upgrades[index].setItem(i, currentEquipments[index].getUpgradeItem(slots[i]));
				}
			}
			currentListener[index] = this::upgradeListener;
			upgrades[index].addListener(currentListener[index]);
		}

	}

	protected void upgradeListener(Container inv) {
		int slot = 0;
		int i = 0;
		for(int j = 0; j < upgrades.length; j++) {
			if(upgrades[j] == inv) {
				i = j;
				break;
			}
		}

		if(currentEquipments[i] != null) {
			var slots = currentEquipments[i].getEquipment().getSlots();
			for(String s : slots) {
				currentEquipments[i].setUpgrade(inv.getItem(slot), s);
				slot++;
			}
			currentEquipments[i].save();
			if(currentEquipments[i].isMinimalUpgradesSet() && currentTools[i] instanceof IEquipmentBlueprint bp) {
				var nbts = currentEquipments[i].stack.getTag();
				var st = bp.getEquipment().getEquipmentItem().getDefaultInstance();
				st.setTag(nbts);
				st.hideTooltipPart(ItemStack.TooltipPart.MODIFIERS);
				inventory.setItem(i, st);
			} else if(!currentEquipments[i].isMinimalUpgradesSet() && currentTools[i] instanceof IEquipementItem bp) {
				var nbts = currentEquipments[i].stack.getTag();
				var st = new ItemStack(currentEquipments[i].getEquipment().getBlueprintItem(), 1);
				st.setTag(nbts);
				inventory.setItem(i, st);
			}
		}

	}

	protected void recreateUpgradeInv() {
		for(int index = 0; index < currentTools.length; index++) {
			currentTools[index] = inventory.getItem(index).getItem();
			IEquipmentDef edef = null;
			if(currentTools[index] instanceof IEquipementItem eqi) {
				edef = eqi.getEquipment(inventory.getItem(index)).getEquipment();
			} else if(currentTools[index] instanceof IEquipmentBlueprint bp) {
				edef = bp.getEquipment();
			}

			if(edef != null) {
				upgrades[index] = new SimpleContainer(edef.getSlots().length);
			} else
				upgrades[index] = null;
			updateContent(index);
		}
		level.getServer().execute(() -> new HashSet<>(trackedPlayers).forEach((p) -> {
			p.closeContainer();
			openInventory(p);
		}));

	}

	public void openInventory(ServerPlayer player) {
		if(currentTools[0] == null) {
			onToolChange(null);
		}
		trackedPlayers.add(player);
		Containers.createHandler(player, worldPosition, (sync, inv, p1) -> {
			var handler = new EquipmentScreenHandler(sync, player, new EquipmentTinkererBlockEntity.EquipmentGrid(inventory), upgrades);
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


}
