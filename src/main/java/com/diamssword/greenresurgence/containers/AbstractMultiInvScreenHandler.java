package com.diamssword.greenresurgence.containers;

import com.diamssword.greenresurgence.containers.grids.GridContainerSyncer;
import com.diamssword.greenresurgence.containers.grids.IGridContainer;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

public abstract class AbstractMultiInvScreenHandler<T extends AbstractMultiInvScreenHandler<T>> extends AbstractContainerMenu {

	protected AbstractMultiInvScreenHandler(@Nullable MenuType<?> type, int syncId) {
		super(type, syncId);
	}

	public abstract List<String> getInventoriesNames();

	public abstract IGridContainer[] containersFromProps(GridContainerSyncer prop);


	public abstract T setPos(BlockPos pos);

	public abstract BlockPos getPos();

	public abstract MenuType<? extends AbstractMultiInvScreenHandler<T>> type();

	/**
	 * @return if the containers have been received and are ready to display
	 */
	abstract public boolean isReady();

	/**
	 *
	 * Called when the containers have been received and are ready to display
	 * You should check  isReady() before using the callback
	 *
	 * @param consumer a callback
	 */
	abstract public void onReady(Consumer<T> consumer);

	abstract public List<Slot> getSlotForInventory(String name);

	abstract public String getInventoryForSlot(Slot s);

	abstract public String getInventoryForSlot(int slotID);

	abstract public IGridContainer getInventory(String name);

	abstract public IGridContainer getContainerFor(int slot);

	/**
	 * A version that can handle the multiple inventories
	 *
	 * @param player
	 * @param containerID
	 */
	abstract boolean canUse(Player player, String containerID);

	abstract public int totalSize();

}