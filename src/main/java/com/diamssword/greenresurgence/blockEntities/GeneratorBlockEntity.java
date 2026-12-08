package com.diamssword.greenresurgence.blockEntities;

import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class GeneratorBlockEntity extends AreaAwareBlockEntity {

	private int burntime = 0;
	public int rfGen;

	public GeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int rfPerTick) {
		super(type, pos, state);
		rfGen = rfPerTick;
	}

	public GeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		this(type, pos, state, 64);
	}

	public static void tick(Level world, BlockPos pos, BlockState state, GeneratorBlockEntity blockEntity) {
		blockEntity.checkForArea(false);
		if(blockEntity.burntime <= 0) {
			blockEntity.getArea().ifPresent(ar -> {
				var inv = InventoryStorage.of(ar.getStorage(), null);
				try(Transaction t1 = Transaction.openOuter()) {
					var ext = inv.extract(ItemVariant.of(Items.COAL), 1, t1);
					if(ext > 0) {
						blockEntity.burntime = 200;
						blockEntity.updateGrid();
						t1.commit();
						blockEntity.setChanged();
					}
				}
			});


		}
		if(blockEntity.burntime > 0) {
			blockEntity.burntime--;
			blockEntity.setChanged();
		} else
			blockEntity.updateGrid();

	}

	@Override
	public void saveAdditional(CompoundTag nbt) {
		nbt.putInt("fuel", burntime);
		nbt.putInt("gen", rfGen);
		super.saveAdditional(nbt);
	}

	@Override
	public void load(CompoundTag nbt) {
		burntime = nbt.getInt("fuel");
		if(nbt.contains("gen"))
			rfGen = nbt.getInt("gen");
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
	public int getIO() {
		return burntime > 0 ? rfGen : 0;
	}

	@Override
	public long getCapacity() {
		return rfGen * 2L;
	}
}
