package com.diamssword.greenresurgence.structure;

import com.diamssword.greenresurgence.GreenResurgence;
import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import org.apache.commons.lang3.mutable.MutableObject;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pools.EmptyPoolElement;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class JigsawHelper {
	public static Optional<Structure.GenerationStub> generate(Structure.GenerationContext context, Holder<StructureTemplatePool> structurePool, Optional<ResourceLocation> id, int size, BlockPos pos, boolean useExpansionHack, Optional<Heightmap.Types> projectStartToHeightmap, int maxDistanceFromCenter, Rotation rotation) {
		BlockPos blockPos;
		RegistryAccess dynamicRegistryManager = context.registryAccess();
		ChunkGenerator chunkGenerator = context.chunkGenerator();
		StructureTemplateManager structureTemplateManager = context.structureTemplateManager();
		LevelHeightAccessor heightLimitView = context.heightAccessor();
		RandomSource chunkRandom = RandomSource.create();
		Registry<StructureTemplatePool> registry = dynamicRegistryManager.registryOrThrow(Registries.TEMPLATE_POOL);
		StructureTemplatePool structurePool2 = structurePool.value();
		StructurePoolElement structurePoolElement = structurePool2.getRandomTemplate(chunkRandom);
		if(structurePoolElement == EmptyPoolElement.INSTANCE) {
			return Optional.empty();
		}
		if(id.isPresent()) {
			ResourceLocation identifier = id.get();
			Optional<BlockPos> optional = findStartingJigsawPos(structurePoolElement, identifier, pos, rotation, structureTemplateManager, chunkRandom);
			if(optional.isEmpty()) {
				GreenResurgence.LOGGER.error("No starting jigsaw {} found in start pool {}", (Object) identifier, (Object) structurePool.unwrapKey().map(key -> key.location().toString()).orElse("<unregistered>"));
				return Optional.empty();
			}
			blockPos = optional.get();
		} else {
			blockPos = pos;
		}
		BlockPos vec3i = blockPos.subtract(pos);
		BlockPos blockPos2 = pos.subtract(vec3i);
		PoolElementStructurePiece poolStructurePiece = new PoolElementStructurePiece(structureTemplateManager, structurePoolElement, blockPos2, structurePoolElement.getGroundLevelDelta(), rotation, structurePoolElement.getBoundingBox(structureTemplateManager, blockPos2, rotation));
		BoundingBox blockBox = poolStructurePiece.getBoundingBox();
		int i = (blockBox.maxX() + blockBox.minX()) / 2;
		int j = (blockBox.maxZ() + blockBox.minZ()) / 2;
		int k = projectStartToHeightmap.isPresent() ? pos.getY() + chunkGenerator.getFirstFreeHeight(i, j, projectStartToHeightmap.get(), heightLimitView, context.randomState()) : blockPos2.getY();
		int l = blockBox.minY() + poolStructurePiece.getGroundLevelDelta();
		poolStructurePiece.move(0, k - l, 0);
		int m = k + vec3i.getY();
		return Optional.of(new Structure.GenerationStub(new BlockPos(i, m, j), collector -> {
			ArrayList<PoolElementStructurePiece> list = Lists.newArrayList();
			list.add(poolStructurePiece);
			if(size <= 0) {
				return;
			}
			AABB box = new AABB(i - maxDistanceFromCenter, m - maxDistanceFromCenter, j - maxDistanceFromCenter, i + maxDistanceFromCenter + 1, m + maxDistanceFromCenter + 1, j + maxDistanceFromCenter + 1);
			VoxelShape voxelShape = Shapes.join(Shapes.create(box), Shapes.create(AABB.of(blockBox)), BooleanOp.ONLY_FIRST);
			generate(context.randomState(), size, useExpansionHack, chunkGenerator, structureTemplateManager, heightLimitView, chunkRandom, registry, poolStructurePiece, list, voxelShape);

			list.forEach(collector::addPiece);
		}));
	}

	private static Optional<BlockPos> findStartingJigsawPos(StructurePoolElement pool, ResourceLocation id, BlockPos pos, Rotation rotation, StructureTemplateManager structureManager, RandomSource random) {
		List<StructureTemplate.StructureBlockInfo> list = pool.getShuffledJigsawBlocks(structureManager, pos, rotation, random);
		Optional<BlockPos> optional = Optional.empty();
		for(StructureTemplate.StructureBlockInfo structureBlockInfo : list) {
			ResourceLocation identifier = ResourceLocation.tryParse(structureBlockInfo.nbt().getString("name"));
			if(!id.equals(identifier)) continue;
			optional = Optional.of(structureBlockInfo.pos());
			break;
		}
		return optional;
	}

	private static void generate(RandomState noiseConfig, int maxSize, boolean modifyBoundingBox, ChunkGenerator chunkGenerator, StructureTemplateManager structureTemplateManager, LevelHeightAccessor heightLimitView, RandomSource random, Registry<StructureTemplatePool> structurePoolRegistry, PoolElementStructurePiece firstPiece, List<PoolElementStructurePiece> pieces, VoxelShape pieceShape) {
		StructurePoolGenerator structurePoolGenerator = new StructurePoolGenerator(structurePoolRegistry, maxSize, chunkGenerator, structureTemplateManager, pieces, random);
		structurePoolGenerator.structurePieces.addLast(new ShapedPoolStructurePiece(firstPiece, new MutableObject<VoxelShape>(pieceShape), 0));
		while(!structurePoolGenerator.structurePieces.isEmpty()) {
			ShapedPoolStructurePiece shapedPoolStructurePiece = structurePoolGenerator.structurePieces.removeFirst();
			structurePoolGenerator.generatePiece(shapedPoolStructurePiece.piece, shapedPoolStructurePiece.pieceShape, shapedPoolStructurePiece.currentSize, modifyBoundingBox, heightLimitView, noiseConfig);
		}
	}

	static final class StructurePoolGenerator {
		private final Registry<StructureTemplatePool> registry;
		private final int maxSize;
		private final ChunkGenerator chunkGenerator;
		private final StructureTemplateManager structureTemplateManager;
		private final List<? super PoolElementStructurePiece> children;
		private final RandomSource random;
		final Deque<ShapedPoolStructurePiece> structurePieces = Queues.newArrayDeque();

		StructurePoolGenerator(Registry<StructureTemplatePool> registry, int maxSize, ChunkGenerator chunkGenerator, StructureTemplateManager structureTemplateManager, List<? super PoolElementStructurePiece> children, RandomSource random) {
			this.registry = registry;
			this.maxSize = maxSize;
			this.chunkGenerator = chunkGenerator;
			this.structureTemplateManager = structureTemplateManager;
			this.children = children;
			this.random = random;
		}

		void generatePiece(PoolElementStructurePiece piece, MutableObject<VoxelShape> pieceShape, int minY, boolean modifyBoundingBox, LevelHeightAccessor world, RandomState noiseConfig) {
			StructurePoolElement structurePoolElement = piece.getElement();
			BlockPos blockPos = piece.getPosition();
			Rotation blockRotation = piece.getRotation();
			StructureTemplatePool.Projection projection = structurePoolElement.getProjection();
			boolean bl = projection == StructureTemplatePool.Projection.RIGID;
			MutableObject<VoxelShape> mutableObject = new MutableObject<VoxelShape>();
			BoundingBox blockBox = piece.getBoundingBox();
			int i = blockBox.minY();

			block0:
			for(StructureTemplate.StructureBlockInfo structureBlockInfo : structurePoolElement.getShuffledJigsawBlocks(this.structureTemplateManager, blockPos, blockRotation, this.random)) {
				StructurePoolElement structurePoolElement2;
				MutableObject<VoxelShape> mutableObject2;
				Direction direction = JigsawBlock.getFrontFacing(structureBlockInfo.state());
				BlockPos blockPos2 = structureBlockInfo.pos();
				BlockPos blockPos3 = blockPos2.relative(direction);
				int j = blockPos2.getY() - i;
				int k = -1;
				ResourceKey<StructureTemplatePool> registryKey = StructurePoolGenerator.getPoolKey(structureBlockInfo);
				Optional<Holder.Reference<StructureTemplatePool>> optional = this.registry.getHolder(registryKey);
				if(optional.isEmpty()) {
					GreenResurgence.LOGGER.warn("Empty or non-existent pool: {}", (Object) registryKey.location());
					continue;
				}
				Holder registryEntry = optional.get();
				if(((StructureTemplatePool) registryEntry.value()).size() == 0 && !registryEntry.is(Pools.EMPTY)) {
					GreenResurgence.LOGGER.warn("Empty or non-existent pool: {}", (Object) registryKey.location());
					continue;
				}
				Holder<StructureTemplatePool> registryEntry2 = ((StructureTemplatePool) registryEntry.value()).getFallback();
				if(registryEntry2.value().size() == 0 && !registryEntry2.is(Pools.EMPTY)) {
					GreenResurgence.LOGGER.warn("Empty or non-existent fallback pool: {}", (Object) registryEntry2.unwrapKey().map(key -> key.location().toString()).orElse("<unregistered>"));
					continue;
				}
				boolean bl2 = blockBox.isInside(blockPos3);
				if(bl2) {
					mutableObject2 = mutableObject;
					if(mutableObject.getValue() == null) {
						mutableObject.setValue(Shapes.create(AABB.of(blockBox)));
					}
				} else {
					mutableObject2 = pieceShape;
				}
				ArrayList<StructurePoolElement> list = Lists.newArrayList();
				if(minY != this.maxSize) {
					list.addAll(((StructureTemplatePool) registryEntry.value()).getShuffledTemplates(this.random));
				}
				list.addAll(registryEntry2.value().getShuffledTemplates(this.random));
				Iterator iterator = list.iterator();
				while(iterator.hasNext() && (structurePoolElement2 = (StructurePoolElement) iterator.next()) != EmptyPoolElement.INSTANCE) {

					for(Rotation blockRotation2 : Rotation.getShuffled(this.random)) {
						List<StructureTemplate.StructureBlockInfo> list2 = structurePoolElement2.getShuffledJigsawBlocks(this.structureTemplateManager, BlockPos.ZERO, blockRotation2, this.random);
						BoundingBox blockBox2 = structurePoolElement2.getBoundingBox(this.structureTemplateManager, BlockPos.ZERO, blockRotation2);
						int l = !modifyBoundingBox || blockBox2.getYSpan() > 16 ? 0 : list2.stream().mapToInt(blockInfo -> {
							if(!blockBox2.isInside(blockInfo.pos().relative(JigsawBlock.getFrontFacing(blockInfo.state())))) {
								return 0;
							}
							ResourceKey<StructureTemplatePool> registryKey1 = StructurePoolGenerator.getPoolKey(blockInfo);
							Optional<Holder.Reference<StructureTemplatePool>> optional1 = this.registry.getHolder(registryKey1);
							Optional<Holder> optional2 = optional1.map(entry -> ((StructureTemplatePool) entry.value()).getFallback());
							int i1 = optional1.map(entry -> ((StructureTemplatePool) entry.value()).getMaxSize(this.structureTemplateManager)).orElse(0);
							int j1 = optional2.map(entry -> ((StructureTemplatePool) entry.value()).getMaxSize(this.structureTemplateManager)).orElse(0);
							return Math.max(i1, j1);
						}).max().orElse(0);
						for(StructureTemplate.StructureBlockInfo structureBlockInfo2 : list2) {
							int t;
							int r;
							int p;
							if(!JigsawBlock.canAttach(structureBlockInfo, structureBlockInfo2)) continue;
							BlockPos blockPos4 = structureBlockInfo2.pos();
							BlockPos blockPos5 = blockPos3.subtract(blockPos4);
							BoundingBox blockBox3 = structurePoolElement2.getBoundingBox(this.structureTemplateManager, blockPos5, blockRotation2);
							int m = blockBox3.minY();
							StructureTemplatePool.Projection projection2 = structurePoolElement2.getProjection();
							boolean bl3 = projection2 == StructureTemplatePool.Projection.RIGID;
							int n = blockPos4.getY();
							int o = j - n + JigsawBlock.getFrontFacing(structureBlockInfo.state()).getStepY();
							if(bl && bl3) {
								p = i + o;
							} else {
								if(k == -1) {
									k = this.chunkGenerator.getFirstFreeHeight(blockPos2.getX(), blockPos2.getZ(), Heightmap.Types.WORLD_SURFACE_WG, world, noiseConfig);
								}
								p = k - n;
							}
							int q = p - m;
							BoundingBox blockBox4 = blockBox3.moved(0, q, 0);
							BlockPos blockPos6 = blockPos5.offset(0, q, 0);
							if(l > 0) {
								r = Math.max(l + 1, blockBox4.maxY() - blockBox4.minY());
								blockBox4.encapsulate(new BlockPos(blockBox4.minX(), blockBox4.minY() + r, blockBox4.minZ()));
							}
							//REMOVED FAILSAFE
							//  if (VoxelShapes.matchesAnywhere((VoxelShape)mutableObject2.getValue(), VoxelShapes.cuboid(Box.from(blockBox4).contract(0.25)), BooleanBiFunction.ONLY_SECOND)) continue;
							mutableObject2.setValue(Shapes.joinUnoptimized((VoxelShape) mutableObject2.getValue(), Shapes.create(AABB.of(blockBox4)), BooleanOp.ONLY_FIRST));
							r = piece.getGroundLevelDelta();
							int s = bl3 ? r - o : structurePoolElement2.getGroundLevelDelta();
							PoolElementStructurePiece poolStructurePiece = new PoolElementStructurePiece(this.structureTemplateManager, structurePoolElement2, blockPos6, s, blockRotation2, blockBox4);
							if(bl) {
								t = i + j;
							} else if(bl3) {
								t = p + n;
							} else {
								if(k == -1) {
									k = this.chunkGenerator.getFirstFreeHeight(blockPos2.getX(), blockPos2.getZ(), Heightmap.Types.WORLD_SURFACE_WG, world, noiseConfig);
								}
								t = k + o / 2;
							}
							piece.addJunction(new JigsawJunction(blockPos3.getX(), t - j + r, blockPos3.getZ(), o, projection2));
							poolStructurePiece.addJunction(new JigsawJunction(blockPos2.getX(), t - n + s, blockPos2.getZ(), -o, projection));
							this.children.add(poolStructurePiece);
							if(minY + 1 > this.maxSize) continue block0;
							this.structurePieces.addLast(new ShapedPoolStructurePiece(poolStructurePiece, mutableObject2, minY + 1));
							continue block0;
						}
					}
				}
			}
		}

		private static ResourceKey<StructureTemplatePool> getPoolKey(StructureTemplate.StructureBlockInfo blockInfo) {
			return ResourceKey.create(Registries.TEMPLATE_POOL, new ResourceLocation(blockInfo.nbt().getString("pool")));
		}
	}

	static final class ShapedPoolStructurePiece {
		final PoolElementStructurePiece piece;
		final MutableObject<VoxelShape> pieceShape;
		final int currentSize;

		ShapedPoolStructurePiece(PoolElementStructurePiece piece, MutableObject<VoxelShape> pieceShape, int currentSize) {
			this.piece = piece;
			this.pieceShape = pieceShape;
			this.currentSize = currentSize;
		}
	}
}
