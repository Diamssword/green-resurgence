package com.diamssword.greenresurgence.structure;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.MBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class StructureProcessor {
	public static final Processor INSTANCE = new Processor();
	public static final Codec<StructureProcessor.Processor> PROCESSOR_CODEC = Codec.unit(
			() -> StructureProcessor.INSTANCE
	);

	public static final StructureProcessorType<StructureProcessor.Processor> PROCESSOR_TYPE = Registry.register(
			BuiltInRegistries.STRUCTURE_PROCESSOR,
			GreenResurgence.asRessource("structure_processor"),
			() -> PROCESSOR_CODEC
	);
	private static final ThreadLocal<ServerPlayer> PLACEMENT_DATA_PLAYER = new ThreadLocal<>();

	public static void setPlayerPlacement(ServerPlayer player) {
		PLACEMENT_DATA_PLAYER.set(player);
	}

	public static ServerPlayer getPlayerPlacement() {
		return PLACEMENT_DATA_PLAYER.get();
	}

	public static void clearPlayerPlacement() {
		PLACEMENT_DATA_PLAYER.remove();
	}

	public static void init() {
	}


	public static class Processor extends net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor {
		@Nullable
		@Override
		public StructureTemplate.StructureBlockInfo processBlock(
				@NotNull LevelReader level, @NotNull BlockPos pos, @NotNull BlockPos pivot,
				@NotNull StructureTemplate.StructureBlockInfo blockInfo, @NotNull StructureTemplate.StructureBlockInfo relativeBlockInfo,
				@NotNull StructurePlaceSettings settings) {
			if(PLACEMENT_DATA_PLAYER.get() != null) {
				if(PLACEMENT_DATA_PLAYER.get().isShiftKeyDown()) {
					if(!level.isEmptyBlock(relativeBlockInfo.pos()) && !level.isWaterAt(relativeBlockInfo.pos())) {

						return null;
					}
				}
			}
			if(MBlocks.SPAWNER == relativeBlockInfo.state().getBlock()) {
				relativeBlockInfo.nbt().remove("locked");
			}
			if(MBlocks.CRUMBELING_BLOCK == relativeBlockInfo.state().getBlock()) {
				if(relativeBlockInfo.nbt().contains("block")) {
					var state = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), relativeBlockInfo.nbt().getCompound("block"));
					state.getProperties().forEach(p -> {
						if(p.getValueClass() == Direction.class) {
							Direction dir = (Direction) state.getValue(p);
							var state1 = state.setValue((Property<Direction>) p, settings.getRotation().rotate(dir));
							relativeBlockInfo.nbt().put("block", NbtUtils.writeBlockState(state1));
						} else if(p.getValueClass() == Direction.Axis.class) {
							Direction.Axis dir = (Direction.Axis) (Object) state.getValue(p);
							if(dir.isHorizontal() && settings.getRotation() == Rotation.CLOCKWISE_90 || settings.getRotation() == Rotation.COUNTERCLOCKWISE_90) {
								dir = dir == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
								var state1 = state.setValue((Property<Direction.Axis>) p, dir);
								relativeBlockInfo.nbt().put("block", NbtUtils.writeBlockState(state1));
							}
						}
					});
				}
			}

			/*if(predicate == null) // do nothing
				return relativeBlockInfo;

			NbtCompound nbt = relativeBlockInfo.nbt();
			if(nbt == null)
				return relativeBlockInfo;

			if(!predicate.shouldApplyProcess(structureId, FabricStructureProcessing.Process.FLUID_AMOUNTS))
				return relativeBlockInfo;

			if(AllBlocks.FLUID_TANK.has(relativeBlockInfo.state()) && nbt.contains("TankContent", NbtElement.COMPOUND_TYPE)) {
				NbtCompound copy = nbt.copy();
				fixTankContent(copy.getCompound("TankContent"));
				return new StructureTemplate.StructureBlockInfo(relativeBlockInfo.pos(), relativeBlockInfo.state(), copy);
			} else if(AllBlocks.BASIN.has(relativeBlockInfo.state())) {
				NbtCompound copy = nbt.copy();
				NbtList inputTanks = copy.getList("InputTanks", NbtElement.COMPOUND_TYPE);
				if(!inputTanks.isEmpty()) {
					for(int i = 0; i < inputTanks.size(); i++) {
						NbtCompound compound = inputTanks.getCompound(i);
						NbtCompound content = compound.getCompound("TankContent");
						fixTankContent(content);
					}
				}
				NbtList outputTanks = copy.getList("OutputTanks", NbtElement.COMPOUND_TYPE);
				if(!outputTanks.isEmpty()) {
					for(int i = 0; i < outputTanks.size(); i++) {
						NbtCompound compound = outputTanks.getCompound(i);
						NbtCompound content = compound.getCompound("TankContent");
						fixTankContent(content);
					}
				}

				return new StructureTemplate.StructureBlockInfo(relativeBlockInfo.pos(), relativeBlockInfo.state(), copy);
			}

			*/
			// no processes were applied
			return relativeBlockInfo;
		}

		@Override
		@NotNull
		protected StructureProcessorType<?> getType() {
			return PROCESSOR_TYPE;
		}
	}

}
