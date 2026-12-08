package com.diamssword.greenresurgence.datagen;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.blocks.SideShelfBlock;
import com.diamssword.greenresurgence.genericBlocks.GenericBlockSet;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.minecraft.core.Direction;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.blockstates.*;
import net.minecraft.data.models.model.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class ModelHelper {

	public final String subdomain;

	public ModelHelper(String subdomain) {
		this.subdomain = subdomain;
	}

	public BlockStateGenerator createVariantsStates(BlockStateGenerator base, int count) {
		if(count > 0)
			return new MyVariantsBlockStateSupplier(base, count);
		else
			return base;
	}

	public ResourceLocation transformVariantModelId(ResourceLocation parent, int variants) {
		if(variants > 0) {
			return parent.withSuffix("/0");
		} else
			return parent;
	}

	public void registerModel(TexturedModel.Provider factory, Block block, String name, BlockModelGenerators generator, int variants, TextureSlot... keys) {
		var tm = factory.get(block);
		var mod = tm.getTemplate();
		//  var map=createTextureMap(Stream.of(getTextureKeysFor(model,name)),factory.get(block).getTextures());
		if(variants <= 0) {
			mod.create(getBlockModelId(name), factory.get(block).getMapping(), generator.modelOutput);
		} else {
			for(int i = 0; i < variants; i++) {
				var map = new TextureMapping();
				for(TextureSlot textureKey : keys) {
					var path = tm.getMapping().get(textureKey);
					var st = path.getPath().substring(0, path.getPath().lastIndexOf("/"));
					var st1 = path.getPath().substring(path.getPath().lastIndexOf("/"));
					map.put(textureKey, new ResourceLocation(path.getNamespace(), st + st1 + st1 + i));
				}
				mod.create(getBlockModelId(name + "/" + i), map, generator.modelOutput);
			}
		}

	}

	private void registerModel(ModelTemplate model, String name, String suffix, BlockModelGenerators generator, int variants, TextureMapping map, TextureSlot... keys) {

		if(variants <= 0) {
			model.create(getBlockModelId(name + suffix), map, generator.modelOutput);
		} else {
			for(int i = 0; i < variants; i++) {
				var map1 = new TextureMapping();
				for(TextureSlot textureKey : keys) {
					var path = map.get(textureKey);
					var st = path.getPath().substring(0, path.getPath().lastIndexOf("/"));
					var st1 = path.getPath().substring(path.getPath().lastIndexOf("/"));
					map1.put(textureKey, new ResourceLocation(path.getNamespace(), st + st1 + st1 + i));
				}
				model.create(getBlockModelId(name + suffix + "/" + i), map1, generator.modelOutput);
			}
		}
	}

	public void registerModel(TexturedModel.Provider factory, GenericBlockSet.ModelType model, Block block, String name, BlockModelGenerators generator, int variants) {
		registerModel(factory, block, name, generator, variants, getTextureKeysFor(model));
	}

	public TextureSlot[] getTextureKeysFor(GenericBlockSet.ModelType type) {
		switch(type) {
			case SIMPLE:
				return new TextureSlot[]{TextureSlot.ALL};

			case PILLAR, INVERSED_PILLAR:
				return new TextureSlot[]{TextureSlot.END, TextureSlot.SIDE};

			case COMPOSTER:
				return new TextureSlot[]{TextureSlot.PARTICLE, TextureSlot.SIDE, TextureSlot.TOP, TextureSlot.BOTTOM, TextureSlot.INSIDE};

			case MACHINE:
				return new TextureSlot[]{TextureSlot.TOP, TextureSlot.SIDE, TextureSlot.FRONT, TextureSlot.BOTTOM};
			case BOTOMLESS_MACHINE:
				return new TextureSlot[]{TextureSlot.TOP, TextureSlot.SIDE, TextureSlot.FRONT};
			case TWO_TEXTURED_MACHINE:
				return new TextureSlot[]{TextureSlot.SIDE, TextureSlot.FRONT};
			case SLAB, SLAB_3TEX:
				return new TextureSlot[]{TextureSlot.FRONT, TextureSlot.SIDE, TextureSlot.BACK};
			case CARPET, LADDER:
				return new TextureSlot[]{TextureSlot.PARTICLE};
		}
		return new TextureSlot[]{TextureSlot.ALL};
	}

	public TexturedModel.Provider getModeleFactoryFor(GenericBlockSet.ModelType type, String name) {
		switch(type) {

			case SIMPLE -> {
				return TexturedModel.createDefault(b1 -> TextureMapping.cube(this.getBlockModelId(name)), new ModelTemplate(Optional.of(new ResourceLocation("minecraft", "block/cube_all")), Optional.empty(), getTextureKeysFor(type)));
			}
			case PILLAR -> {
				return TexturedModel.createDefault(b1 -> this.textureMapPillar(name), new ModelTemplate(Optional.of(new ResourceLocation("minecraft", "block/cube_column_horizontal")), Optional.empty(), getTextureKeysFor(type)));
			}
			case COMPOSTER -> {
				return TexturedModel.createDefault(b1 -> this.textureMapComposter(name), new ModelTemplate(Optional.of(new ResourceLocation("block/composter")), Optional.empty(), getTextureKeysFor(type)));
			}
			case INVERSED_PILLAR -> {
				return TexturedModel.createDefault(b1 -> this.textureMapPillar(name), new ModelTemplate(Optional.of(new ResourceLocation(GreenResurgence.ID, "block/generic/cube_column_vertical")), Optional.empty(), getTextureKeysFor(type)));
			}
			case MACHINE -> {
				return TexturedModel.createDefault(b1 -> this.textureMapMachine(name, false, false), new ModelTemplate(Optional.of(new ResourceLocation("minecraft", "block/orientable_with_bottom")), Optional.empty(), getTextureKeysFor(type)));
			}
			case BOTOMLESS_MACHINE -> {
				return TexturedModel.createDefault(b1 -> this.textureMapMachine(name, true, false), new ModelTemplate(Optional.of(new ResourceLocation("minecraft", "block/orientable")), Optional.empty(), getTextureKeysFor(type)));
			}
			case TWO_TEXTURED_MACHINE -> {
				return TexturedModel.createDefault(b1 -> this.textureMapMachine(name, true, true), new ModelTemplate(Optional.of(new ResourceLocation(GreenResurgence.ID, "block/generic/simple_orientable")), Optional.empty(), getTextureKeysFor(type)));
			}
			case WALL -> {

			}
			case SLAB_3TEX -> {
				return TexturedModel.createDefault(b1 -> textureOmniSlab(name, GenericBlockSet.ModelType.MACHINE),
						new ModelTemplate(Optional.of(new ResourceLocation(GreenResurgence.ID, "block/generic/omni_slab")), Optional.empty(), getTextureKeysFor(type)));
			}
			case SLAB -> {
				return TexturedModel.createDefault(b1 -> textureOmniSlab(name, GenericBlockSet.ModelType.SIMPLE),
						new ModelTemplate(Optional.of(new ResourceLocation(GreenResurgence.ID, "block/generic/omni_slab")), Optional.empty(), getTextureKeysFor(type)));

			}
			case LADDER -> {
				TextureMapping map = new TextureMapping();
				map.put(TextureSlot.PARTICLE, getBlockModelId(name));
				return TexturedModel.createDefault(b1 -> map, new ModelTemplate(Optional.of(new ResourceLocation(GreenResurgence.ID, "block/generic/ladder")), Optional.empty(), getTextureKeysFor(type)));
			}
			case CARPET -> {
				return TexturedModel.createDefault(b1 -> new TextureMapping().put(TextureSlot.PARTICLE, getBlockModelId(name)),
						new ModelTemplate(Optional.of(new ResourceLocation(GreenResurgence.ID, "block/generic/omni_carpet")), Optional.empty(), getTextureKeysFor(type)));
			}
		}
		return TexturedModel.createDefault(b1 -> TextureMapping.cube(this.getBlockModelId(name)), new ModelTemplate(Optional.of(new ResourceLocation("minecraft", "block/cube_all")), Optional.empty(), getTextureKeysFor(type)));
	}

	public TexturedModel.Provider[] getModelForStairs(String name, GenericBlockSet.ModelType model) {
		return new TexturedModel.Provider[]{
				TexturedModel.createDefault(b1 -> textureMapStairs(name, model), new ModelTemplate(Optional.of(new ResourceLocation("minecraft", "block/stairs")), Optional.empty(), TextureSlot.BOTTOM, TextureSlot.TOP, TextureSlot.SIDE)),
				TexturedModel.createDefault(b1 -> textureMapStairs(name, model), new ModelTemplate(Optional.of(new ResourceLocation("minecraft", "block/inner_stairs")), Optional.empty(), TextureSlot.BOTTOM, TextureSlot.TOP, TextureSlot.SIDE)),
				TexturedModel.createDefault(b1 -> textureMapStairs(name, model), new ModelTemplate(Optional.of(new ResourceLocation("minecraft", "block/outer_stairs")), Optional.empty(), TextureSlot.BOTTOM, TextureSlot.TOP, TextureSlot.SIDE))
		};
	}

	public TextureMapping textureMapPillar(String name) {
		TextureMapping map = new TextureMapping();
		map.put(TextureSlot.SIDE, getBlockModelId(name).withSuffix("_side"));
		map.put(TextureSlot.END, getBlockModelId(name).withSuffix("_top"));
		return map;
	}

	public TextureMapping textureMapComposter(String name) {
		TextureMapping map = new TextureMapping();
		map.put(TextureSlot.SIDE, getBlockModelId(name).withSuffix("_side"));
		map.put(TextureSlot.TOP, getBlockModelId(name).withSuffix("_top"));
		map.put(TextureSlot.PARTICLE, getBlockModelId(name).withSuffix("_side"));
		map.put(TextureSlot.BOTTOM, getBlockModelId(name).withSuffix("_bottom"));
		map.put(TextureSlot.INSIDE, getBlockModelId(name).withSuffix("_bottom"));
		return map;
	}

	public TextureMapping textureMapMachine(String name, boolean noBottom, boolean noTop) {
		TextureMapping map = new TextureMapping();
		map.put(TextureSlot.SIDE, getBlockModelId(name).withSuffix("_side"));
		if(!noTop)
			map.put(TextureSlot.TOP, getBlockModelId(name).withSuffix("_top"));
		map.put(TextureSlot.FRONT, getBlockModelId(name).withSuffix("_front"));
		if(!noBottom)
			map.put(TextureSlot.BOTTOM, getBlockModelId(name).withSuffix("_bottom"));
		return map;
	}

	public TextureMapping textureOmniSlab(String name, GenericBlockSet.ModelType type) {
		TextureMapping map = new TextureMapping();
		if(type == GenericBlockSet.ModelType.SIMPLE) {
			map.put(TextureSlot.SIDE, getBlockModelId(name));
			map.put(TextureSlot.FRONT, getBlockModelId(name));
			map.put(TextureSlot.BACK, getBlockModelId(name));
		} else {

			map.put(TextureSlot.SIDE, getBlockModelId(name).withSuffix("_side"));
			map.put(TextureSlot.FRONT, getBlockModelId(name).withSuffix("_front"));
			map.put(TextureSlot.BACK, getBlockModelId(name).withSuffix("_back"));
		}

		return map;
	}

	public TextureMapping textureMapStairs(String name, GenericBlockSet.ModelType type) {
		TextureMapping map = new TextureMapping();
		if(type == GenericBlockSet.ModelType.SIMPLE) {
			map.put(TextureSlot.SIDE, getBlockModelId(name));
			map.put(TextureSlot.BOTTOM, getBlockModelId(name));
			map.put(TextureSlot.TOP, getBlockModelId(name));
		} else {
			map.put(TextureSlot.SIDE, getBlockModelId(name).withSuffix("_side"));
			map.put(TextureSlot.BOTTOM, getBlockModelId(name).withSuffix("_back"));
			map.put(TextureSlot.TOP, getBlockModelId(name).withSuffix("_front"));
		}

		return map;
	}

	public void registerTrapdoor(BlockModelGenerators generator, String name, Block trapdoorBlock) {
		TextureMapping textureMap = TextureMapping.defaultTexture(getBlockModelId(name));
		ResourceLocation identifier = ModelTemplates.TRAPDOOR_TOP.create(getBlockModelId(name).withSuffix("_top"), textureMap, generator.modelOutput);
		ResourceLocation identifier2 = ModelTemplates.TRAPDOOR_BOTTOM.create(getBlockModelId(name), textureMap, generator.modelOutput);
		ResourceLocation identifier3 = ModelTemplates.TRAPDOOR_OPEN.create(getBlockModelId(name).withSuffix("_open"), textureMap, generator.modelOutput);
		generator.blockStateOutput.accept(BlockModelGenerators.createTrapdoor(trapdoorBlock, identifier, identifier2, identifier3));
	}

	public final void registerLantern(BlockModelGenerators generator, String name, Block lantern) {

		TextureMapping textureMap = new TextureMapping().put(TextureSlot.LANTERN, getBlockModelId(name));
		TextureMapping textureMap_off = new TextureMapping().put(TextureSlot.LANTERN, getBlockModelId(name).withSuffix("_off"));
		ResourceLocation identifier1 = new ModelTemplate(Optional.of(new ResourceLocation("minecraft", "block/template_lantern")), Optional.empty(), TextureSlot.LANTERN).create(getBlockModelId(name), textureMap, generator.modelOutput);
		ResourceLocation identifier2 = new ModelTemplate(Optional.of(new ResourceLocation("minecraft", "block/template_hanging_lantern")), Optional.empty(), TextureSlot.LANTERN).create(getBlockModelId(name).withSuffix("_top"), textureMap, generator.modelOutput);
		ResourceLocation identifier3 = new ModelTemplate(Optional.of(new ResourceLocation(GreenResurgence.ID, "block/generic/side_lantern")), Optional.empty(), TextureSlot.LANTERN).create(getBlockModelId(name).withSuffix("_side"), textureMap, generator.modelOutput);

		ResourceLocation identifier4 = new ModelTemplate(Optional.of(new ResourceLocation("minecraft", "block/template_lantern")), Optional.empty(), TextureSlot.LANTERN).create(getBlockModelId(name).withSuffix("_off"), textureMap_off, generator.modelOutput);
		ResourceLocation identifier5 = new ModelTemplate(Optional.of(new ResourceLocation("minecraft", "block/template_hanging_lantern")), Optional.empty(), TextureSlot.LANTERN).create(getBlockModelId(name).withSuffix("_top_off"), textureMap_off, generator.modelOutput);
		ResourceLocation identifier6 = new ModelTemplate(Optional.of(new ResourceLocation(GreenResurgence.ID, "block/generic/side_lantern")), Optional.empty(), TextureSlot.LANTERN).create(getBlockModelId(name).withSuffix("_side_off"), textureMap_off, generator.modelOutput);

		generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(lantern).with(fillLanternVariantMap(PropertyDispatch.properties(BlockStateProperties.FACING, BlockStateProperties.LIT), identifier1, identifier2, identifier3, identifier4, identifier5, identifier6)));

	}

	public final void registerBed(BlockModelGenerators generator, String name, Block lantern) {

		TextureSlot key = TextureSlot.create("bed");
		TextureMapping textureMap = new TextureMapping().put(key, getBlockModelId(name));

		ResourceLocation identifier1 = new ModelTemplate(Optional.of(new ResourceLocation(GreenResurgence.ID, "block/generic/bed")), Optional.empty(), key).create(getBlockModelId(name), textureMap, generator.modelOutput);
		generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(lantern).with(PropertyDispatch.property(BlockStateProperties.HORIZONTAL_FACING)
				.select(Direction.SOUTH, Variant.variant().with(VariantProperties.MODEL, identifier1))
				.select(Direction.WEST, Variant.variant().with(VariantProperties.MODEL, identifier1).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90))
				.select(Direction.EAST, Variant.variant().with(VariantProperties.MODEL, identifier1).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270))
				.select(Direction.NORTH, Variant.variant().with(VariantProperties.MODEL, identifier1).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180))
		));

	}

	public final void registerGlassPane(BlockModelGenerators generator, String name, Block glassPane, boolean isIron) {

		TextureMapping textureMap = new TextureMapping().put(TextureSlot.PANE, getBlockModelId(name)).put(TextureSlot.EDGE, isIron ? getBlockModelId(name) : getBlockModelId(name).withSuffix("_pane_top"));
		ResourceLocation identifier = ModelTemplates.STAINED_GLASS_PANE_POST.create(getBlockModelId(name).withSuffix("_post"), textureMap, generator.modelOutput);
		ResourceLocation identifier2 = ModelTemplates.STAINED_GLASS_PANE_SIDE.create(getBlockModelId(name).withSuffix("_side"), textureMap, generator.modelOutput);
		ResourceLocation identifier3 = ModelTemplates.STAINED_GLASS_PANE_SIDE_ALT.create(getBlockModelId(name).withSuffix("_side_alt"), textureMap, generator.modelOutput);
		ResourceLocation identifier4 = ModelTemplates.STAINED_GLASS_PANE_NOSIDE.create(getBlockModelId(name).withSuffix("_noside"), textureMap, generator.modelOutput);
		ResourceLocation identifier5 = ModelTemplates.STAINED_GLASS_PANE_NOSIDE_ALT.create(getBlockModelId(name).withSuffix("_noside_alt"), textureMap, generator.modelOutput);
		// Models.GENERATED.upload(getBlockModelId(name).withSuffixedPath("_pane"), TextureMap.layer0(glassPane), generator.modelCollector);
		generator.blockStateOutput.accept(MultiPartGenerator.multiPart(glassPane).with(Variant.variant().with(VariantProperties.MODEL, identifier)).with(Condition.condition().term(BlockStateProperties.NORTH, true), Variant.variant().with(VariantProperties.MODEL, identifier2)).with(Condition.condition().term(BlockStateProperties.EAST, true), Variant.variant().with(VariantProperties.MODEL, identifier2).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90)).with(Condition.condition().term(BlockStateProperties.SOUTH, true), Variant.variant().with(VariantProperties.MODEL, identifier3)).with(Condition.condition().term(BlockStateProperties.WEST, true), Variant.variant().with(VariantProperties.MODEL, identifier3).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90)).with(Condition.condition().term(BlockStateProperties.NORTH, false), Variant.variant().with(VariantProperties.MODEL, identifier4)).with(Condition.condition().term(BlockStateProperties.EAST, false), Variant.variant().with(VariantProperties.MODEL, identifier5)).with(Condition.condition().term(BlockStateProperties.SOUTH, false), Variant.variant().with(VariantProperties.MODEL, identifier5).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90)).with(Condition.condition().term(BlockStateProperties.WEST, false), Variant.variant().with(VariantProperties.MODEL, identifier4).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270)));
	}

	public final void registerFence(BlockModelGenerators generator, String name, Block fence, int variants, boolean isWall) {
		var key = isWall ? TextureSlot.WALL : TextureSlot.TEXTURE;
		TextureMapping textureMap = new TextureMapping().put(key, getBlockModelId(name.replace("_fence", "")));
		registerModel(isWall ? ModelTemplates.WALL_POST : ModelTemplates.FENCE_POST, name, "_post", generator, variants, textureMap, key);
		registerModel(isWall ? ModelTemplates.WALL_LOW_SIDE : ModelTemplates.FENCE_SIDE, name, "_side", generator, variants, textureMap, key);
		ResourceLocation identifier = getBlockModelId(name).withSuffix("_post");// Models.FENCE_POST.upload(getBlockModelId(name).withSuffixedPath("_post"), textureMap, generator.modelCollector);
		ResourceLocation identifier2 = getBlockModelId(name).withSuffix("_side");//Models.FENCE_SIDE.upload(getBlockModelId(name).withSuffixedPath("_side"), textureMap, generator.modelCollector);
		var bs = MultiPartGenerator.multiPart(fence)
				.with(Variant.variant().with(VariantProperties.MODEL, identifier))
				.with(Condition.condition().term(BlockStateProperties.NORTH, true), Variant.variant().with(VariantProperties.MODEL, identifier2).with(VariantProperties.UV_LOCK, true))
				.with(Condition.condition().term(BlockStateProperties.EAST, true), Variant.variant().with(VariantProperties.MODEL, identifier2).with(VariantProperties.UV_LOCK, true).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90))
				.with(Condition.condition().term(BlockStateProperties.SOUTH, true), Variant.variant().with(VariantProperties.MODEL, identifier2).with(VariantProperties.UV_LOCK, true).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180))
				.with(Condition.condition().term(BlockStateProperties.WEST, true), Variant.variant().with(VariantProperties.MODEL, identifier2).with(VariantProperties.UV_LOCK, true).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270));
		generator.blockStateOutput.accept(createVariantsStates(bs, variants));
	}


	public void registerDoor(BlockModelGenerators generator, String name, Block doorBlock) {
		TextureMapping textureMap = TextureMapping.defaultTexture(getBlockModelId(name));
		ResourceLocation identifier = new ModelTemplate(Optional.of(new ResourceLocation(GreenResurgence.ID, "block/generic/door_left")), Optional.empty(), TextureSlot.PARTICLE).create(getBlockModelId(name).withSuffix("_left"), textureMap, generator.modelOutput);
		ResourceLocation identifier2 = new ModelTemplate(Optional.of(new ResourceLocation(GreenResurgence.ID, "block/generic/door_left_open")), Optional.empty(), TextureSlot.PARTICLE).create(getBlockModelId(name).withSuffix("_left_open"), textureMap, generator.modelOutput);
		ResourceLocation identifier3 = new ModelTemplate(Optional.of(new ResourceLocation(GreenResurgence.ID, "block/generic/door_right")), Optional.empty(), TextureSlot.PARTICLE).create(getBlockModelId(name).withSuffix("_right"), textureMap, generator.modelOutput);
		ResourceLocation identifier4 = new ModelTemplate(Optional.of(new ResourceLocation(GreenResurgence.ID, "block/generic/door_right_open")), Optional.empty(), TextureSlot.PARTICLE).create(getBlockModelId(name).withSuffix("_right_open"), textureMap, generator.modelOutput);
		generator.blockStateOutput.accept(createDoorBlockState(doorBlock, identifier, identifier2, identifier3, identifier4));
	}

	public static BlockStateGenerator createDoorBlockState(Block doorBlock, ResourceLocation LeftHingeClosedModelId, ResourceLocation LeftHingeOpenModelId, ResourceLocation RightHingeClosedModelId, ResourceLocation RightHingeOpenModelId) {
		return MultiVariantGenerator.multiVariant(doorBlock).with(fillDoorVariantMap(PropertyDispatch.properties(BlockStateProperties.HORIZONTAL_FACING, BlockStateProperties.DOOR_HINGE, BlockStateProperties.OPEN), LeftHingeClosedModelId, LeftHingeOpenModelId, RightHingeClosedModelId, RightHingeOpenModelId));
	}

	public static PropertyDispatch.C3<Direction, DoorHingeSide, Boolean> fillDoorVariantMap(PropertyDispatch.C3<Direction, DoorHingeSide, Boolean> variantMap, ResourceLocation leftHingeClosedModelId, ResourceLocation leftHingeOpenModelId, ResourceLocation rightHingeClosedModelId, ResourceLocation rightHingeOpenModelId) {
		return variantMap
				.select(Direction.WEST, DoorHingeSide.LEFT, false, Variant.variant().with(VariantProperties.MODEL, leftHingeClosedModelId).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180))
				.select(Direction.WEST, DoorHingeSide.LEFT, true, Variant.variant().with(VariantProperties.MODEL, leftHingeOpenModelId).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180))
				.select(Direction.NORTH, DoorHingeSide.LEFT, false, Variant.variant().with(VariantProperties.MODEL, leftHingeClosedModelId).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270))
				.select(Direction.NORTH, DoorHingeSide.LEFT, true, Variant.variant().with(VariantProperties.MODEL, leftHingeOpenModelId).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270))
				.select(Direction.EAST, DoorHingeSide.RIGHT, false, Variant.variant().with(VariantProperties.MODEL, rightHingeClosedModelId))
				.select(Direction.EAST, DoorHingeSide.RIGHT, true, Variant.variant().with(VariantProperties.MODEL, rightHingeOpenModelId))
				.select(Direction.SOUTH, DoorHingeSide.RIGHT, false, Variant.variant().with(VariantProperties.MODEL, rightHingeClosedModelId).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90))
				.select(Direction.SOUTH, DoorHingeSide.RIGHT, true, Variant.variant().with(VariantProperties.MODEL, rightHingeOpenModelId).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90))
				.select(Direction.WEST, DoorHingeSide.RIGHT, false, Variant.variant().with(VariantProperties.MODEL, rightHingeClosedModelId).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180))
				.select(Direction.WEST, DoorHingeSide.RIGHT, true, Variant.variant().with(VariantProperties.MODEL, rightHingeOpenModelId).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180))
				.select(Direction.NORTH, DoorHingeSide.RIGHT, false, Variant.variant().with(VariantProperties.MODEL, rightHingeClosedModelId).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270))
				.select(Direction.NORTH, DoorHingeSide.RIGHT, true, Variant.variant().with(VariantProperties.MODEL, rightHingeOpenModelId).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270))
				.select(Direction.EAST, DoorHingeSide.LEFT, false, Variant.variant().with(VariantProperties.MODEL, leftHingeClosedModelId))
				.select(Direction.EAST, DoorHingeSide.LEFT, true, Variant.variant().with(VariantProperties.MODEL, leftHingeOpenModelId))
				.select(Direction.SOUTH, DoorHingeSide.LEFT, false, Variant.variant().with(VariantProperties.MODEL, leftHingeClosedModelId).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90))
				.select(Direction.SOUTH, DoorHingeSide.LEFT, true, Variant.variant().with(VariantProperties.MODEL, leftHingeOpenModelId).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90));
	}

	public static PropertyDispatch.C2<Direction, Boolean> fillConnectedPillarVariantMap(PropertyDispatch.C2<Direction, Boolean> variantMap, ResourceLocation down, ResourceLocation up) {
		return variantMap
				.select(Direction.WEST, true, Variant.variant().with(VariantProperties.MODEL, up).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270))
				.select(Direction.NORTH, true, Variant.variant().with(VariantProperties.MODEL, up).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R0))
				.select(Direction.SOUTH, true, Variant.variant().with(VariantProperties.MODEL, up).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180))
				.select(Direction.EAST, true, Variant.variant().with(VariantProperties.MODEL, up).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90))

				.select(Direction.WEST, false, Variant.variant().with(VariantProperties.MODEL, down).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270))
				.select(Direction.NORTH, false, Variant.variant().with(VariantProperties.MODEL, down).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R0))
				.select(Direction.SOUTH, false, Variant.variant().with(VariantProperties.MODEL, down).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180))
				.select(Direction.EAST, false, Variant.variant().with(VariantProperties.MODEL, down).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90));
	}

	public static PropertyDispatch.C2<Direction, Boolean> fillLanternVariantMap(PropertyDispatch.C2<Direction, Boolean> variantMap, ResourceLocation down, ResourceLocation up, ResourceLocation side, ResourceLocation down_off, ResourceLocation up_off, ResourceLocation side_off) {
		return variantMap
				.select(Direction.UP, true, Variant.variant().with(VariantProperties.MODEL, up))
				.select(Direction.DOWN, true, Variant.variant().with(VariantProperties.MODEL, down))
				.select(Direction.WEST, true, Variant.variant().with(VariantProperties.MODEL, side).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270))
				.select(Direction.NORTH, true, Variant.variant().with(VariantProperties.MODEL, side).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R0))
				.select(Direction.SOUTH, true, Variant.variant().with(VariantProperties.MODEL, side).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180))
				.select(Direction.EAST, true, Variant.variant().with(VariantProperties.MODEL, side).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90))

				.select(Direction.UP, false, Variant.variant().with(VariantProperties.MODEL, up_off))
				.select(Direction.DOWN, false, Variant.variant().with(VariantProperties.MODEL, down_off))
				.select(Direction.WEST, false, Variant.variant().with(VariantProperties.MODEL, side_off).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270))
				.select(Direction.NORTH, false, Variant.variant().with(VariantProperties.MODEL, side_off).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R0))
				.select(Direction.SOUTH, false, Variant.variant().with(VariantProperties.MODEL, side_off).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180))
				.select(Direction.EAST, false, Variant.variant().with(VariantProperties.MODEL, side_off).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90));
	}

	public static PropertyDispatch.C2<Direction, SideShelfBlock.Model> fillConnectedBlockVariantMap(PropertyDispatch.C2<Direction, SideShelfBlock.Model> variantMap, ResourceLocation single, ResourceLocation center, ResourceLocation left, ResourceLocation right) {
		var res = variantMap
				.select(Direction.WEST, SideShelfBlock.Model.SINGLE, Variant.variant().with(VariantProperties.MODEL, single).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270))
				.select(Direction.NORTH, SideShelfBlock.Model.SINGLE, Variant.variant().with(VariantProperties.MODEL, single).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R0))
				.select(Direction.SOUTH, SideShelfBlock.Model.SINGLE, Variant.variant().with(VariantProperties.MODEL, single).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180))
				.select(Direction.EAST, SideShelfBlock.Model.SINGLE, Variant.variant().with(VariantProperties.MODEL, single).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90))

				.select(Direction.WEST, SideShelfBlock.Model.CENTER, Variant.variant().with(VariantProperties.MODEL, center).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270))
				.select(Direction.NORTH, SideShelfBlock.Model.CENTER, Variant.variant().with(VariantProperties.MODEL, center).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R0))
				.select(Direction.SOUTH, SideShelfBlock.Model.CENTER, Variant.variant().with(VariantProperties.MODEL, center).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180))
				.select(Direction.EAST, SideShelfBlock.Model.CENTER, Variant.variant().with(VariantProperties.MODEL, center).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90))

				.select(Direction.WEST, SideShelfBlock.Model.LEFT, Variant.variant().with(VariantProperties.MODEL, left).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270))
				.select(Direction.NORTH, SideShelfBlock.Model.LEFT, Variant.variant().with(VariantProperties.MODEL, left).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R0))
				.select(Direction.SOUTH, SideShelfBlock.Model.LEFT, Variant.variant().with(VariantProperties.MODEL, left).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180))
				.select(Direction.EAST, SideShelfBlock.Model.LEFT, Variant.variant().with(VariantProperties.MODEL, left).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90))

				.select(Direction.WEST, SideShelfBlock.Model.RIGHT, Variant.variant().with(VariantProperties.MODEL, right).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270))
				.select(Direction.NORTH, SideShelfBlock.Model.RIGHT, Variant.variant().with(VariantProperties.MODEL, right).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R0))
				.select(Direction.SOUTH, SideShelfBlock.Model.RIGHT, Variant.variant().with(VariantProperties.MODEL, right).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180))
				.select(Direction.EAST, SideShelfBlock.Model.RIGHT, Variant.variant().with(VariantProperties.MODEL, right).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90));

		return res;
	}

	public static PropertyDispatch.C2<Direction, Boolean> fillToggleableVariantMap(PropertyDispatch.C2<Direction, Boolean> variantMap, ResourceLocation normal, ResourceLocation toggled, boolean allrotation) {
		var res = variantMap
				.select(Direction.WEST, true, Variant.variant().with(VariantProperties.MODEL, toggled).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270))
				.select(Direction.NORTH, true, Variant.variant().with(VariantProperties.MODEL, toggled).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R0))
				.select(Direction.SOUTH, true, Variant.variant().with(VariantProperties.MODEL, toggled).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180))
				.select(Direction.EAST, true, Variant.variant().with(VariantProperties.MODEL, toggled).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90))

				.select(Direction.WEST, false, Variant.variant().with(VariantProperties.MODEL, normal).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270))
				.select(Direction.NORTH, false, Variant.variant().with(VariantProperties.MODEL, normal).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R0))
				.select(Direction.SOUTH, false, Variant.variant().with(VariantProperties.MODEL, normal).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180))
				.select(Direction.EAST, false, Variant.variant().with(VariantProperties.MODEL, normal).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90));
		if(allrotation) {
			res.select(Direction.UP, true, Variant.variant().with(VariantProperties.MODEL, toggled).with(VariantProperties.X_ROT, VariantProperties.Rotation.R270));
			res.select(Direction.DOWN, true, Variant.variant().with(VariantProperties.MODEL, toggled).with(VariantProperties.X_ROT, VariantProperties.Rotation.R90));
			res.select(Direction.UP, false, Variant.variant().with(VariantProperties.MODEL, normal).with(VariantProperties.X_ROT, VariantProperties.Rotation.R270));
			res.select(Direction.DOWN, false, Variant.variant().with(VariantProperties.MODEL, normal).with(VariantProperties.X_ROT, VariantProperties.Rotation.R90));
		}
		return res;
	}

	public static PropertyDispatch.C2<Direction, Integer> fillMultistateVariantMap(PropertyDispatch.C2<Direction, Integer> variantMap, ResourceLocation base, int max) {
		for(int i = 1; i <= max; i++) {
			variantMap
					.select(Direction.WEST, i, Variant.variant().with(VariantProperties.MODEL, base.withSuffix("_" + i)).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270))
					.select(Direction.NORTH, i, Variant.variant().with(VariantProperties.MODEL, base.withSuffix("_" + i)).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R0))
					.select(Direction.SOUTH, i, Variant.variant().with(VariantProperties.MODEL, base.withSuffix("_" + i)).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180))
					.select(Direction.EAST, i, Variant.variant().with(VariantProperties.MODEL, base.withSuffix("_" + i)).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90));
		}
		return variantMap;
	}

	public ResourceLocation getBlockModelId(String baseID) {
		return new ResourceLocation(GreenResurgence.ID, "block/" + this.subdomain + "/" + baseID);

	}

	public ResourceLocation getBlockModelId(String baseID, String prefixPath) {
		return new ResourceLocation(GreenResurgence.ID, "block/" + this.subdomain + "/" + prefixPath + baseID);

	}

	public SchematicBlockStateSupplier alterSchematic(Block b, String schemName, String key, String replace) {
		var m = new HashMap<String, String>();
		m.put(key, replace);
		return new SchematicBlockStateSupplier(b, schemName, m);
	}

	public static PropertyDispatch createBottomDefaultRotationStates() {
		return PropertyDispatch.property(BlockStateProperties.FACING)
				.select(Direction.DOWN, Variant.variant())
				.select(Direction.UP, Variant.variant().with(VariantProperties.X_ROT, VariantProperties.Rotation.R180))
				.select(Direction.NORTH, Variant.variant().with(VariantProperties.X_ROT, VariantProperties.Rotation.R270))
				.select(Direction.SOUTH, Variant.variant().with(VariantProperties.X_ROT, VariantProperties.Rotation.R90))
				.select(Direction.WEST, Variant.variant().with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90).with(VariantProperties.X_ROT, VariantProperties.Rotation.R90))
				.select(Direction.EAST, Variant.variant().with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90).with(VariantProperties.X_ROT, VariantProperties.Rotation.R270));
	}

	public SchematicBlockStateSupplier alterSchematic(Block b, String schemName, Map<String, String> keys) {
		return new SchematicBlockStateSupplier(b, schemName, keys);
	}

	public static JsonObject readDevModel(String name) {
		Gson gson = new Gson();
		Path path = LangGenerator.getDevPath(name);
		try(Reader reader = Files.newBufferedReader(path)) {
			return gson.fromJson(reader, JsonObject.class);
		} catch(IOException e) {
			e.printStackTrace();
		}
		return null;
	}
}
