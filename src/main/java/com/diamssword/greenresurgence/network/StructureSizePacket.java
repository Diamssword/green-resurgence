package com.diamssword.greenresurgence.network;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.items.helpers.IStructureProvider;
import com.diamssword.greenresurgence.structure.JigsawHelper;
import com.diamssword.greenresurgence.structure.StructureInfos;
import com.diamssword.greenresurgence.utils.CompatibilityWarper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static com.diamssword.greenresurgence.structure.StructureInfos.PLACER_ENTRY;

public class StructureSizePacket {
	public static Map<ResourceLocation, Map<Direction, StructureResponse>> cache = new HashMap<>();

	public record StructureRequest(ResourceLocation name, Direction dir, IStructureProvider.StructureType type) {}


	public record StructureResponse(ResourceLocation name, BlockPos offset, Vec3i size, Direction dir, Map<BlockPos, BlockState> blocks) {}

	;

	public static void init() {
		Channels.MAIN.registerClientbound(StructureResponse.class, (msg, ctx) -> {
			StructureInfos.setStructureInfos(msg);

		});
		Channels.MAIN.registerServerbound(StructureRequest.class, (msg, ctx) -> {

			if(ctx.player().gameMode.getGameModeForPlayer() == GameType.CREATIVE) {
				if(msg.type == IStructureProvider.StructureType.jigsaw) {
					StructureResponse rep = null;
					var map = cache.get(msg.name);
					if(map != null) {
						var m = map.get(msg.dir);
						if(m != null) {
							rep = m;
						}
					}
					if(rep == null) {
						rep = loadJigSaw((ServerLevel) ctx.player().level(), ctx.player().blockPosition(), msg.dir, msg.name);
						var m1 = cache.computeIfAbsent(msg.name, (v) -> new HashMap<>());
						m1.put(msg.dir, rep);
					}
					if(rep != null) {
						Channels.MAIN.serverHandle(ctx.player()).send(rep);
					}
				} else {
					StructureTemplateManager structureManager = ((ServerLevel) ctx.player().level()).getStructureManager();

					Optional<StructureTemplate> structure2 = structureManager.get(msg.name);
					if(structure2.isPresent()) {
						StructureTemplate temp = structure2.get();
						BlockPos p = BlockPos.ZERO;
						int[] off = StructureInfos.getOffsetSide(msg.dir, msg.type == IStructureProvider.StructureType.centered);
						p = p.offset(off[0] * (temp.getSize().getX() / 2), 0, off[1] * (temp.getSize().getZ() / 2));
						Channels.MAIN.serverHandle(ctx.player()).send(new StructureResponse(msg.name, p, temp.getSize(), msg.dir, new HashMap<>()));

					}
				}
			}
		});
	}

	public static StructureResponse loadJigSaw(ServerLevel world, BlockPos pos, Direction dir, ResourceLocation structureName) {

		BlockPos blockPos = pos.relative(Direction.UP);
		Registry<StructureTemplatePool> registry = world.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
		ResourceKey<StructureTemplatePool> ent = ResourceKey.create(Registries.TEMPLATE_POOL, structureName);
		Holder.Reference<StructureTemplatePool> registryEntry = registry.getHolderOrThrow(ent);
		ChunkGenerator chunkGenerator = world.getChunkSource().getGenerator();
		StructureManager structureAccessor = world.structureManager();
		StructureTemplateManager structureTemplateManager = world.getStructureManager();
		RandomSource random = world.getRandom();
		Structure.GenerationContext context = new Structure.GenerationContext(world.registryAccess(), chunkGenerator, chunkGenerator.getBiomeSource(), world.getChunkSource().randomState(), structureTemplateManager, world.getSeed(), new ChunkPos(pos), world, biome -> true);

		Optional<Structure.GenerationStub> optional = JigsawHelper.generate(context, registryEntry, Optional.of(PLACER_ENTRY), 32, blockPos, false, Optional.empty(), 128, StructureInfos.getRotation(dir));
		if(!optional.isPresent())
			optional = JigsawHelper.generate(context, registryEntry, Optional.empty(), 32, blockPos, true, Optional.empty(), 128, StructureInfos.getRotation(dir));
		if(optional.isPresent()) {

			StructurePiecesBuilder structurePiecesCollector = optional.get().getPiecesBuilder();
			BlockPos off = null;
			BoundingBox box = null;
			Optional<Tuple<HashMap<BlockPos, BlockState>, ServerLevel>> fakeWorld = Optional.empty();
			if(GreenResurgence.CONFIG.serverOptions.enableAdvancedStructurePreview())
				fakeWorld = CompatibilityWarper.getCreateSimulatedWorld.apply(world);
			for(StructurePiece structurePiece : structurePiecesCollector.build().pieces()) {
				if((structurePiece instanceof PoolElementStructurePiece poolStructurePiece)) {
					BoundingBox box1 = poolStructurePiece.getBoundingBox();
					try {
						fakeWorld.ifPresent(hashMapServerWorldPair -> poolStructurePiece.place(hashMapServerWorldPair.getB(), structureAccessor, chunkGenerator, random, BoundingBox.infinite(), pos, false));
					} catch(Exception e) {
						e.printStackTrace();
					}

					var list = poolStructurePiece.getElement().getShuffledJigsawBlocks(structureTemplateManager, pos, StructureInfos.getRotation(dir), random);
					if(box == null || (box1.getYSpan() + box1.getZSpan() + box1.getXSpan() > box.getYSpan() + box.getZSpan() + box.getXSpan())) {
						box = box1;
						Optional<StructureTemplate.StructureBlockInfo> start = list.stream().filter(i -> i.nbt().getString("name").equals(PLACER_ENTRY.toString())).findFirst();

						off = pos;
						if(start.isPresent()) {
							off = start.get().pos();
						}
					}

				}
			}
			var map = new HashMap<BlockPos, BlockState>();
			fakeWorld.ifPresent(l -> {
				l.getA().forEach((a, b) -> {
					map.put(a.subtract(pos), b);
				});
			});

			return new StructureResponse(structureName, off.subtract(pos), box.getLength(), dir, keepBoundingBoxBorder(map, box.moved(-pos.getX(), -pos.getY(), -pos.getZ()), 3));
		}
		return null;
	}

	public static Map<BlockPos, BlockState> removeHiddenBlocks(Map<BlockPos, BlockState> blocks) {
		Map<BlockPos, BlockState> result = new HashMap<>();

		for(Map.Entry<BlockPos, BlockState> entry : blocks.entrySet()) {
			BlockPos pos = entry.getKey();

			boolean exposed = false;

			for(Direction direction : Direction.values()) {
				if(!blocks.containsKey(pos.relative(direction))) {
					exposed = true;
					break;
				}
			}

			if(exposed) {
				result.put(pos, entry.getValue());
			}
		}

		return result;
	}

	public static Map<BlockPos, BlockState> keepBoundingBoxBorder(
			Map<BlockPos, BlockState> blocks,
			BoundingBox box,
			int thickness) {

		Map<BlockPos, BlockState> result = new HashMap<>();

		int minX = box.minX();
		int minY = box.minY();
		int minZ = box.minZ();

		int maxX = box.maxX();
		int maxY = box.maxY();
		int maxZ = box.maxZ();

		for(var entry : blocks.entrySet()) {
			BlockPos pos = entry.getKey();

			int x = pos.getX();
			int y = pos.getY();
			int z = pos.getZ();

			boolean keep = false;

			boolean keepZ = z - minZ < thickness || maxZ - z < thickness;
			boolean keepY = y - minY < thickness || maxY - y < thickness;
			if(x == minX || x == maxX) {
				keep |= keepY;
				keep |= keepZ;
			}

			// Y faces
			boolean keepX = x - minX < thickness || maxX - x < thickness;
			if(y < minY + thickness || y == maxY) {
				keep |= keepX;
				keep |= keepZ;
			}

			// Z faces
			if(z == minZ || z == maxZ) {
				keep |= keepX;
				keep |= keepY;
			}

			if(keep) {
				result.put(pos, entry.getValue());
			}
		}
		return removeHiddenBlocks(result);
	}

	public static void serializer(FriendlyByteBuf write, BlockState val) {
		write.writeNbt(NbtUtils.writeBlockState(val));

	}

	public static BlockState unserializer(FriendlyByteBuf read) {
		var nb = read.readNbt();
		if(nb != null)
			return NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), nb);
		return Blocks.AIR.defaultBlockState();
	}
}
