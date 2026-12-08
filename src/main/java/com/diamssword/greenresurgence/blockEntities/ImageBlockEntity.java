package com.diamssword.greenresurgence.blockEntities;

import com.diamssword.greenresurgence.network.GuiPackets;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.Nullable;

public class ImageBlockEntity extends BlockEntity implements IGuiPacketReceiver {
	private float rotation = 0;
	private Vec2 size = new Vec2(1, 1);
	private String content = "";
	private boolean stretch = false;
	private boolean offsetX = false;
	private boolean offsetY = false;

	public ImageBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public void saveAdditional(CompoundTag nbt) {
		// Save the current value of the number to the nbt
		nbt.putFloat("sizeX", size.x);
		nbt.putFloat("sizeY", size.y);
		nbt.putFloat("rotation", rotation);
		nbt.putString("content", content);
		nbt.putBoolean("stretch", stretch);
		nbt.putBoolean("offsetX", offsetX);
		nbt.putBoolean("offsetY", offsetY);
		super.saveAdditional(nbt);
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
		size = new Vec2(Math.max(1, nbt.getFloat("sizeX")), Math.max(1, nbt.getFloat("sizeY")));
		rotation = nbt.getFloat("rotation");
		content = nbt.getString("content");
		stretch = nbt.getBoolean("stretch");
		offsetX = nbt.getBoolean("offsetX");
		offsetY = nbt.getBoolean("offsetY");

	}

	public float getRotation() {
		return rotation;
	}

	public void setRotation(float rotation) {
		this.rotation = rotation;
		saveAndUpdate();
	}


	public Vec2 getSize() {
		return size;
	}

	public void setSizeY(float size) {
		this.size = new Vec2(this.size.x, size);
		saveAndUpdate();
	}

	public void setSizeX(float size) {
		this.size = new Vec2(size, this.size.y);
		saveAndUpdate();
	}

	public void setSize(Vec2 size) {
		this.size = size;
		saveAndUpdate();
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
		saveAndUpdate();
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

	private void saveAndUpdate() {
		this.setChanged();
		if(this.level instanceof ServerLevel sw)
			sw.getChunkSource().blockChanged(worldPosition);
	}

	public void setStretch(boolean b) {
		this.stretch = b;
		saveAndUpdate();
	}

	public boolean isStretch() {
		return stretch;
	}

	public void setOffsetX(boolean b) {
		this.offsetX = b;
		saveAndUpdate();
	}

	public boolean isOffsetX() {
		return offsetX;
	}

	public void setOffsetY(boolean b) {
		this.offsetY = b;
		saveAndUpdate();
	}

	public boolean isOffsetY() {
		return offsetY;
	}

	public void receiveGuiPacket(Player player, GuiPackets.GuiTileValue msg) {
		if(!player.isCreative())
			return;
		switch(msg.key()) {
			case "sizeX" -> this.setSizeX(msg.asFloat());
			case "sizeY" -> this.setSizeY(msg.asFloat());
			case "rotation" -> this.setRotation(msg.asFloat());
			case "stretch" -> this.setStretch(msg.asInt() == 1);
			case "offsetX" -> this.setOffsetX(msg.asInt() == 1);
			case "offsetY" -> this.setOffsetY(msg.asInt() == 1);
			case "url" -> this.setContent(msg.value());
		}
	}
}
