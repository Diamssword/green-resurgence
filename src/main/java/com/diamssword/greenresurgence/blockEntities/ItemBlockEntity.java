package com.diamssword.greenresurgence.blockEntities;

import com.diamssword.greenresurgence.blocks.ItemBlock;
import com.diamssword.greenresurgence.containers.grids.GridContainer;
import com.diamssword.greenresurgence.network.GuiPackets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class ItemBlockEntity extends BlockEntity implements IGuiPacketReceiver {
	protected Vec3 rotation = Vec3.ZERO;
	protected Vec3 position = Vec3.ZERO;
	private boolean lightOffset = false;
	protected double size = 10;
	private ItemStack item = new ItemStack(Items.APPLE);
	public Direction baseDir;

	public ItemBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public void saveAdditional(CompoundTag nbt) {
		// Save the current value of the number to the nbt
		nbt.putDouble("positionX", position.x);
		nbt.putDouble("positionY", position.y);
		nbt.putDouble("positionZ", position.z);
		nbt.putDouble("rotationX", rotation.x);
		nbt.putDouble("rotationY", rotation.y);
		nbt.putDouble("rotationZ", rotation.z);
		nbt.putBoolean("lightOffset", lightOffset);
		nbt.put("item", item.save(new CompoundTag()));
		nbt.putDouble("size", size);
		if(this.baseDir == null) {
			if(this.getBlockState().getProperties().contains(BlockStateProperties.HORIZONTAL_FACING)) {
				this.baseDir = this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
			}
		}
		if(this.baseDir != null) {nbt.putInt("baseDir", this.baseDir.get3DDataValue());}
		super.saveAdditional(nbt);
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);

		if(nbt.contains("baseDir")) {this.baseDir = Direction.from3DDataValue(nbt.getInt("baseDir"));} else {
			if(this.getBlockState().getProperties().contains(BlockStateProperties.HORIZONTAL_FACING)) {
				this.baseDir = this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
				this.setChanged();
			}
		}
		position = new Vec3(nbt.getDouble("positionX"), nbt.getDouble("positionY"), nbt.getDouble("positionZ"));
		rotation = new Vec3(nbt.getDouble("rotationX"), nbt.getDouble("rotationY"), nbt.getDouble("rotationZ"));
		lightOffset = nbt.getBoolean("lightOffset");
		size = Math.max(1, nbt.getDouble("size"));
		if(nbt.contains("item")) {
			item = ItemStack.of(nbt.getCompound("item"));

		}
		if(this.level != null && !this.level.isClientSide) {
			rotateStates();
		}
	}

	public void receiveGuiPacket(Player player, GuiPackets.GuiTileValue msg) {
		if(!player.isCreative())
			return;
		var pos = this.getPosition();
		var rot = this.getRotation();
		switch(msg.key()) {
			case "posX" -> this.setPosition(new Vec3(msg.asDouble(), pos.y, pos.z));
			case "posY" -> this.setPosition(new Vec3(pos.x, msg.asDouble(), pos.z));
			case "posZ" -> this.setPosition(new Vec3(pos.x, pos.y, msg.asDouble()));
			case "rotX" -> this.setRotation(new Vec3(msg.asDouble(), rot.y, rot.z));
			case "rotY" -> this.setRotation(new Vec3(rot.x, msg.asDouble(), rot.z));
			case "rotZ" -> this.setRotation(new Vec3(rot.x, rot.y, msg.asDouble()));
			case "size" -> this.setSize(msg.asDouble());
			case "light" -> this.setLightOffset(msg.asInt() == 1);
			case "collision" -> {
				BlockState st = getLevel().getBlockState(msg.pos());
				getLevel().setBlockAndUpdate(msg.pos(), st.setValue(ItemBlock.COLLISION, msg.asInt() == 1));
			}
		}
	}

	public Vec3 getRotation() {
		return rotation;
	}

	public void setRotation(Vec3 rotation) {
		this.rotation = rotation;
		saveAndUpdate();
	}

	public Vec3 getPosition() {
		return position;
	}

	public void setPosition(Vec3 position) {
		this.position = position;
		saveAndUpdate();
	}

	public double getSize() {
		return size;
	}

	public void setSize(double size) {
		this.size = Math.max(1, size);
		saveAndUpdate();
	}

	public ItemStack getItem() {
		return item;
	}

	public void setItem(ItemStack item) {
		this.item = item;
		saveAndUpdate();
	}

	public GridContainer getContainer() {
		SimpleContainer inv = new SimpleContainer(this.getItem());
		inv.addListener((c) -> {
			this.setItem(c.getItem(0));
		});
		return new GridContainer("container", inv, 1, 1);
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

	protected void saveAndUpdate() {
		this.setChanged();
		if(this.level instanceof ServerLevel sw) {sw.getChunkSource().blockChanged(worldPosition);}
	}

	private void rotateStates() {

		if(this.getBlockState().getProperties().contains(BlockStateProperties.HORIZONTAL_FACING)) {
			Direction newDir = this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
			var p = this.getPosition();
			var p1 = this.getRotation();
			if(this.baseDir.getOpposite() == newDir) {
				this.setPosition(new Vec3(-p.x(), p.y(), -p.z()));
				this.setRotation(new Vec3(p1.x, p1.y + 180, p1.z));
				this.baseDir = newDir;
				saveAndUpdate();
			} else if(this.baseDir.getClockWise() == newDir) {
				this.setPosition(new Vec3(-p.z(), p.y(), p.x()));
				this.setRotation(new Vec3(p1.x, p1.y - 90, p1.z));
				this.baseDir = newDir;
				saveAndUpdate();
			} else if(this.baseDir.getCounterClockWise() == newDir) {
				this.setPosition(new Vec3(p.z(), p.y(), -p.x()));
				this.setRotation(new Vec3(p1.x, p1.y + 90, p1.z));
				this.baseDir = newDir;
				saveAndUpdate();
			}
		}
	}

	public void setLightOffset(boolean offset) {
		this.lightOffset = offset;
		saveAndUpdate();
	}

	public boolean isLightOffset() {
		return this.lightOffset;
	}
}
