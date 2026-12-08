package com.diamssword.greenresurgence.blockEntities;

import com.diamssword.greenresurgence.blocks.ConnectorBlock;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class ConnectorBlockEntity extends BlockEntity {
	public static List<Tuple<BlockPos, BlockPos>> clientCables = new ArrayList<>();

	public List<BlockPos> connections = new ArrayList<>();
	public BlockPos basePos;
	public Direction baseDir;

	public ConnectorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}


	public void addConnection(BlockPos from) {
		this.connections.add(from);
		markUpdate();
	}

	private void markUpdate() {
		this.setChanged();
		if(this.level instanceof ServerLevel sw)
			sw.getChunkSource().blockChanged(worldPosition);
	}

	public void clearConnection(BlockPos from) {
		this.connections.remove(from);
		markUpdate();
	}

	public void clearConnections() {
		this.connections.clear();
		markUpdate();
	}

	public void setRemoved() {
		super.setRemoved();
	}

	public void onBreak() {
		if(this.level != null && !this.level.isClientSide)
			this.connections.forEach(c -> {
				BlockState st = this.level.getBlockState(c);
				if(st.getBlock() instanceof ConnectorBlock) {
					ConnectorBlockEntity te = ((ConnectorBlock) st.getBlock()).getBlockEntity(c, this.level);
					if(te != null && !te.isRemoved())
						te.clearConnection(this.worldPosition);
				}
			});
	}

	@Override
	public void saveAdditional(CompoundTag nbt) {
		nbt.putLongArray("connections", this.connections.stream().map(BlockPos::asLong).toList());
		if(this.basePos == null)
			this.basePos = this.worldPosition.offset(0, 0, 0);
		if(this.baseDir == null) {
			if(this.getBlockState().getProperties().contains(BlockStateProperties.HORIZONTAL_FACING)) {
				this.baseDir = this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
			}

		}
		nbt.putLong("base", this.basePos.asLong());
		if(this.baseDir != null)
			nbt.putInt("baseDir", this.baseDir.get3DDataValue());
		super.saveAdditional(nbt);
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
		if(nbt.contains("base"))
			this.basePos = BlockPos.of(nbt.getLong("base"));
		else {
			this.basePos = this.worldPosition.offset(0, 0, 0);
			this.setChanged();
		}
		if(nbt.contains("baseDir"))
			this.baseDir = Direction.from3DDataValue(nbt.getInt("baseDir"));
		else if(this.getBlockState().getProperties().contains(BlockStateProperties.HORIZONTAL_FACING)) {
			this.baseDir = this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
			this.setChanged();
		}

		this.connections = new ArrayList<>(Arrays.stream(nbt.getLongArray("connections")).mapToObj(BlockPos::of).toList());
		if(this.level != null)
			calculateNewConnections();
		if(level != null) {
			if(level.isClientSide)
				loadClientCables();
			else
				markUpdate();
		}

	}

	public void loadClientCables() {
		this.connections.forEach(c -> {

			if(clientCables.stream().noneMatch(p -> (p.getA().equals(this.worldPosition) && p.getB().equals(c)) || (p.getA().equals(c) && p.getB().equals(this.worldPosition))))
				clientCables.add(new Tuple<>(this.worldPosition, c));
		});
	}

	public void unloadClientCables() {
		this.connections.forEach(c -> {
			clientCables.removeAll(clientCables.stream().filter(p -> (p.getA().equals(this.worldPosition) || p.getB().equals(this.worldPosition))).toList());

		});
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

	private void calculateNewConnections() {
		if(!this.worldPosition.equals(this.basePos)) {
			BlockPos off = this.worldPosition.subtract(this.basePos);
			this.connections = new ArrayList<>(this.connections.stream().map(v -> this.worldPosition.offset(rotateConnections(v.offset(off)))).toList());
			this.basePos = worldPosition.offset(0, 0, 0);

			if(this.getBlockState().getProperties().contains(BlockStateProperties.HORIZONTAL_FACING)) {
				this.baseDir = this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
			}
			markUpdate();
		}
	}

	private BlockPos rotateConnections(BlockPos pos) {
		BlockPos v = pos.subtract(this.worldPosition);
		if(this.getBlockState().getProperties().contains(BlockStateProperties.HORIZONTAL_FACING)) {
			Direction newDir = this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
			if(this.baseDir.getOpposite() == newDir) {
				return new BlockPos(-v.getX(), v.getY(), -v.getZ());
			} else if(this.baseDir.getClockWise() == newDir) {
				return new BlockPos(-v.getZ(), v.getY(), v.getX());
			} else if(this.baseDir.getCounterClockWise() == newDir) {
				return new BlockPos(v.getZ(), v.getY(), -v.getX());
			}
		}
		return v;
	}
}
