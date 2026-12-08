package com.diamssword.greenresurgence.genericBlocks;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.blocks.SideShelfBlock;
import com.diamssword.greenresurgence.datagen.LangGenerator;
import com.diamssword.greenresurgence.datagen.ModelHelper;
import com.diamssword.greenresurgence.datagen.SchematicBlockStateSupplier;
import com.diamssword.greenresurgence.items.BlockVariantItem;
import com.diamssword.greenresurgence.utils.Utils;
import io.wispforest.owo.itemgroup.OwoItemSettings;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider.FabricTagBuilder;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.models.blockstates.PropertyDispatch;
import net.minecraft.data.models.blockstates.Variant;
import net.minecraft.data.models.blockstates.VariantProperties;
import net.minecraft.data.models.model.ModelLocationUtils;
import net.minecraft.data.models.model.ModelTemplate;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.data.models.model.TexturedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;


public class GenericBlockSet {
	public final String subdomain;
	private final ModelHelper helper;
	private final List<GenericBlockRegisterInstance> blocks = new ArrayList<>();
	private final List<GeneratedBlockInstance> generatedBlocks = new ArrayList<>();
	private final List<GeneratedItemInstance> generatedItems = new ArrayList<>();
	private final Map<String, BlockVariantItem> itemGroups = new HashMap<>();
	private int tabIndex;

	public GenericBlockSet(String subdomain) {
		this.subdomain = subdomain;
		helper = new ModelHelper(this.subdomain);
	}

	public void setTabIndex(int ind) {
		this.tabIndex = ind;
	}

	public ItemStack displayStack() {
		return generatedBlocks.isEmpty() ? new ItemStack(Items.STICK) : new ItemStack(generatedBlocks.get(0).block);
	}

	public GenericBlockRegisterInstance create(String... names) {
		var d = new GenericBlockRegisterInstance(names);
		this.blocks.add(d);
		return d;
	}

	public GenericBlockRegisterInstance add(String name, Transparency render, BlockType... blocks) {
		var d = new GenericBlockRegisterInstance(name);
		for(BlockType block : blocks) {
			d.addSub(block);
		}
		d.setTransparency(render);
		this.blocks.add(d);
		return d;
	}

	private void genericRegisterHelper(String name, GenericBlockProp entry, Block b) {
		Item i;
		Registry.register(BuiltInRegistries.BLOCK, getBlockId(name, entry), b);
		Registry.register(BuiltInRegistries.ITEM, getBlockId(name, entry), i = new BlockItem(b, addItemGroup(entry)));
		generatedBlocks.add(new GeneratedBlockInstance(name + entry.subname, b, entry));
		generatedItems.add(new GeneratedItemInstance(name + entry.subname, i, entry));
	}

	public void register() {
		this.blocks.forEach(entry -> {
			entry.blocks.values().forEach(v -> {
				if(v.itemGroup != null && !itemGroups.containsKey(v.itemGroup)) {
					itemGroups.put(v.itemGroup, new BlockVariantItem(new OwoItemSettings().group(GenericBlocks.GENERIC_GROUP).tab(this.tabIndex).maxCount(1)));
				}
				for(String name : entry.names) {
					if(v.itemGroup != null)
						itemGroups.get(v.itemGroup).addVariant(getBlockId(name, v));
					var settings = processSettings(name, v);
					if(v.multistate > 1 && v.type == BlockType.PILLAR) {
						genericRegisterHelper(name, v, new GenericPillarMultiState(settings, v) {
							@Override
							public int getPropCount() {
								return v.multistate;
							}
						});
					} else {
						switch(v.type) {
							case SIMPLE -> genericRegisterHelper(name, v, v.toggleable ? new GenericBlockToggleable(settings, v) : new GenericBlock(settings, v));
							case ALL_SIDE_PANEL -> genericRegisterHelper(name, v, new AllDirectionVine(settings, v));
							case PILLAR -> genericRegisterHelper(name, v, v.toggleable ? new GenericPillarToggleable(settings, v) : new GenericPillar(settings, v));
							case CONNECTED_PILLAR -> genericRegisterHelper(name, v, new GenericConnectedPillar(settings, v));
							case OMNI_BLOCK -> genericRegisterHelper(name, v, v.toggleable ? new OmniBlockToggleable(settings, v) : new OmniBlock(settings, v));
							case ROTATABLE_SLAB -> genericRegisterHelper(name, v, new RotatableSlabBlock(settings));
							case PANE -> genericRegisterHelper(name, v, new IronBarsBlock(settings));
							case STAIRS -> genericRegisterHelper(name, v, new StairBlock(Blocks.STONE.defaultBlockState(), settings));
							case LECTERN ->
									genericRegisterHelper(name, v, new LecternShapedBlock(processSettings(name, v, BlockBehaviour.Properties.of().mapColor(Blocks.OAK_PLANKS.defaultMapColor()).noOcclusion().pushReaction(PushReaction.DESTROY))));
							case FENCE -> genericRegisterHelper(name, v, new FenceBlock(processSettings(name, v, settings)));
							case DOOR -> {
								Item i;
								Block b = new DoorLongBlock(processSettings(name, v, BlockBehaviour.Properties.of().mapColor(Blocks.OAK_PLANKS.defaultMapColor()).noOcclusion().pushReaction(PushReaction.DESTROY).isRedstoneConductor(Blocks::never).isSuffocating(Blocks::never).isViewBlocking(Blocks::never)), BlockSetType.OAK);
								Registry.register(BuiltInRegistries.BLOCK, getBlockId(name, v), b);
								Registry.register(BuiltInRegistries.ITEM, getBlockId(name, v), i = new DoubleHighBlockItem(b, addItemGroup(v)));
								generatedBlocks.add(new GeneratedBlockInstance(name, b, v));
								generatedItems.add(new GeneratedItemInstance(name, i, v));
							}
							case DOOR_TWO -> {
								Item i;
								Block b = new DoorDoubleBlock(processSettings(name, v, BlockBehaviour.Properties.of().mapColor(Blocks.OAK_PLANKS.defaultMapColor()).noOcclusion().pushReaction(PushReaction.DESTROY).isRedstoneConductor(Blocks::never).isSuffocating(Blocks::never).isViewBlocking(Blocks::never)), BlockSetType.OAK);
								Registry.register(BuiltInRegistries.BLOCK, getBlockId(name, v), b);
								Registry.register(BuiltInRegistries.ITEM, getBlockId(name, v), i = new DoubleHighBlockItem(b, addItemGroup(v)));
								generatedBlocks.add(new GeneratedBlockInstance(name, b, v));
								generatedItems.add(new GeneratedItemInstance(name, i, v));
							}
							case LANTERN ->
									genericRegisterHelper(name, v, new LanternGeneric(processSettings(name, v, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).forceSolidOn().strength(3.5f).sound(SoundType.LANTERN).lightLevel(LanternGeneric::produceLight).noOcclusion().pushReaction(PushReaction.DESTROY))));
							case BED ->
									genericRegisterHelper(name, v, new BedGeneric(processSettings(name, v, BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).sound(SoundType.WOOD).strength(0.2f).noOcclusion().ignitedByLava().pushReaction(PushReaction.DESTROY))));
							case TRAPDOOR ->
									genericRegisterHelper(name, v, new TrapDoorBlock(processSettings(name, v, BlockBehaviour.Properties.of().mapColor(Blocks.OAK_PLANKS.defaultMapColor()).noOcclusion().isValidSpawn(Blocks::never).isRedstoneConductor(Blocks::never).isSuffocating(Blocks::never).isViewBlocking(Blocks::never)), BlockSetType.OAK) {
										@Override
										public boolean skipRendering(BlockState state, BlockState stateFrom, Direction direction) {
											return super.skipRendering(state, stateFrom, direction);
										}
									});
							case TABLE -> genericRegisterHelper(name, v, new GenericTable(settings, v));
						}
					}
				}
			});

		});
		itemGroups.keySet().forEach(v -> Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(GreenResurgence.ID, this.subdomain + "_" + v), itemGroups.get(v)));

	}

	private ResourceLocation getBlockId(String base, BlockType type, SubBlock sub) {
		return new ResourceLocation(GreenResurgence.ID, this.subdomain + "_" + base + getSuffix(type, sub));
	}

	private ResourceLocation getBlockId(String base, GenericBlockProp reg) {
		return new ResourceLocation(GreenResurgence.ID, this.subdomain + "_" + base + reg.subname);
	}

	private OwoItemSettings addItemGroup(GenericBlockProp prop) {
		if(prop.itemGroup != null)
			return new OwoItemSettings();
		return new OwoItemSettings().group(GenericBlocks.GENERIC_GROUP).tab(this.tabIndex);
	}

	private BlockBehaviour.Properties processSettings(String id, GenericBlockProp entry) {
		return processSettings(id, entry, BlockBehaviour.Properties.of());
	}

	private BlockBehaviour.Properties processSettings(String id, GenericBlockProp entry, BlockBehaviour.Properties settings) {
		settings = settings.sound(entry.sound);
		if(entry.transparency != Transparency.OPAQUE)
			settings = settings.noOcclusion().isRedstoneConductor(Blocks::never);
		if(entry.transparency == Transparency.NOTFULL)
			settings = settings.forceSolidOff().noOcclusion();
		var l = entry.light;
		if(l > 0) {
			if(entry.toggleable)
				settings = settings.lightLevel(st -> st.getProperties().contains(BlockStateProperties.OPEN) && st.getValue(BlockStateProperties.OPEN) ? l : 0);
			else if(entry.multistate > 1)
				settings = settings.lightLevel(st -> {
					if(st.getBlock() instanceof GenericPillarMultiState mb) {
						var v = st.getValue(mb.getToggleProp());
						if(v <= 1)
							return 0;
						return (int) ((v / (float) mb.getPropCount()) * l);
					}
					return 0;
				});
			else
				settings = settings.lightLevel(st -> l);

		}
		var f = Utils.StringToFloat(id);
		settings = settings.strength(1f + f, 4.0f + (f * 2));
		return settings;
	}

	public Map<Block, Transparency> getGlasses() {
		var res = new HashMap<Block, Transparency>();
		generatedBlocks.forEach(v -> {
			if(v.props.transparency == Transparency.CUTOUT || v.props.transparency == Transparency.TRANSPARENT)
				res.put(v.block, v.props.transparency);
		});
		return res;
	}

	public void blockDropGenerator(FabricBlockLootTableProvider generator) {
		for(GeneratedBlockInstance b : generatedBlocks) {
			if(!b.props.noLoot) {
				generator.dropSelf(b.block);
			}
		}
	}

	public void tagGenerator(Function<TagKey<Block>, FabricTagBuilder> factory) {
		for(GeneratedBlockInstance b : generatedBlocks) {
			if(b.props.type == BlockType.FENCE)
				factory.apply(BlockTags.FENCES).add(b.block);
			if(b.props.type == BlockType.DOOR || b.props.type == BlockType.DOOR_TWO) {
				factory.apply(BlockTags.DOORS).add(b.block);
				factory.apply(BlockTags.WOODEN_DOORS).add(b.block);
			}
			if(b.props.type == BlockType.BED)
				factory.apply(BlockTags.BEDS).add(b.block);
			if(b.props.type == BlockType.STAIRS)
				factory.apply(BlockTags.STAIRS).add(b.block);
			if(b.props.subtype == SubBlock.SLAB)
				factory.apply(BlockTags.SLABS).add(b.block);
			if(b.props.type == BlockType.TRAPDOOR)
				factory.apply(BlockTags.TRAPDOORS).add(b.block);
			for(TagKey<Block> tag : b.props.tags) {
				factory.apply(tag).add(b.block);
			}
			factory.apply(BlockTags.MINEABLE_WITH_PICKAXE).add(b.block);

		}
	}

	public void langGenerator(FabricLanguageProvider.TranslationBuilder builder) {
		for(GeneratedBlockInstance b : generatedBlocks) {
			LangGenerator.addAutoName("build_blocks", b.block.getDescriptionId(), b.name);
			//builder.add(b.block, LangGenerator.autoLocalizeString(b.name));
		}
		itemGroups.forEach((k, v) -> {
			var f = generatedBlocks.stream().filter(v1 -> k.equals(v1.props.itemGroup)).findFirst();
			f.ifPresent(generatedBlockInstance -> LangGenerator.addAutoName("build_blocks", "item." + GreenResurgence.ID + "." + this.subdomain + "_" + k, "[" + generatedBlockInstance.props.itemGroup + "]"));
		});
	}

	public void modelGenerator(ItemModelGenerators generator) {
		for(GeneratedItemInstance b : generatedItems) {

			if(b.type.genItem) {

				if(b.type.itemModelPath != null)
					generator.generateFlatItem(b.item, new ModelTemplate(Optional.of(helper.transformVariantModelId(b.type.itemModelPath.apply(b.name), b.type.variants)), Optional.empty()));
				else if(b.type.type == BlockType.PANE)
					new ModelTemplate(Optional.of(new ResourceLocation("item/generated")), Optional.empty(), TextureSlot.LAYER0).create(ModelLocationUtils.getModelLocation(b.item), TextureMapping.layer0(new ResourceLocation(GreenResurgence.ID, "block/" + this.subdomain + "/" + b.name.replace("_pane", ""))), generator.output);
				else if(b.type.type == BlockType.FENCE)
					new ModelTemplate(Optional.of(new ResourceLocation("block/fence_inventory")), Optional.empty(), TextureSlot.TEXTURE).create(ModelLocationUtils.getModelLocation(b.item), TextureMapping.defaultTexture(new ResourceLocation(GreenResurgence.ID, "block/" + this.subdomain + "/" + b.name.replace("_fence", b.type.variants > 0 ? "/" + b.name.replace("_fence", "") + "0" : ""))), generator.output);
				else if(b.type.type == BlockType.DOOR)
					generator.generateFlatItem(b.item, new ModelTemplate(Optional.of(helper.getBlockModelId(b.name, b.type.modelPath).withSuffix("_left")), Optional.empty()));
				else if(b.type.type == BlockType.DOOR_TWO)
					generator.generateFlatItem(b.item, new ModelTemplate(Optional.of(helper.getBlockModelId(b.name, b.type.modelPath).withSuffix("_left_closed")), Optional.empty()));
				else if(b.type.type == BlockType.TABLE)
					generator.generateFlatItem(b.item, new ModelTemplate(Optional.of(helper.transformVariantModelId(helper.getBlockModelId(b.name, b.type.modelPath).withSuffix("/full"), b.type.variants)), Optional.empty()));
				else if(b.type.multistate > 1)
					generator.generateFlatItem(b.item, new ModelTemplate(Optional.of(helper.getBlockModelId(b.name, b.type.modelPath).withSuffix("_1")), Optional.empty()));
				else
					generator.generateFlatItem(b.item, new ModelTemplate(Optional.of(helper.transformVariantModelId(helper.getBlockModelId(b.name, b.type.modelPath), b.type.variants)), Optional.empty()));

			}
		}
		itemGroups.forEach((k, v) -> {
			var f = generatedBlocks.stream().filter(v1 -> k.equals(v1.props.itemGroup)).findFirst();
			f.ifPresent(generatedBlockInstance -> generator.generateFlatItem(BuiltInRegistries.ITEM.get(new ResourceLocation(GreenResurgence.ID, this.subdomain + "_" + k)), new ModelTemplate(Optional.of(new ResourceLocation(GreenResurgence.ID, "item/" + this.subdomain + "_" + generatedBlockInstance.name)), Optional.empty())));
		});
	}

	public void modelGenerator(BlockModelGenerators generator) {
		generatedBlocks.forEach(b -> {
			if(b.props.genBlockState) {
				boolean noModel = !b.props.genModel;
				int variants = b.props.variants;
				var model = b.props.model;
				var Tname = b.name;
				if(b.props.subtype == SubBlock.CARPET)
					Tname = b.name.replace("_carpet", "");
				else if(b.props.subtype == SubBlock.SLAB)
					Tname = b.name.replace("_slab", "");
				else if(b.props.subtype == SubBlock.WALL)
					Tname = b.name.replace("_wall", "");
				if(b.props.blockstateSupplier != null) {
					generator.blockStateOutput.accept(b.props.blockstateSupplier.apply(b.block, b.name));
					return;
				}
				switch(b.props.type) {

					case SIMPLE -> {
						if(b.props.toggleable) {
							var map = PropertyDispatch.property(BlockStateProperties.OPEN)
									.select(true, Variant.variant().with(VariantProperties.MODEL, helper.getBlockModelId(b.name, b.props.modelPath).withSuffix("_open")))
									.select(false, Variant.variant().with(VariantProperties.MODEL, helper.getBlockModelId(b.name, b.props.modelPath)));
							generator.blockStateOutput.accept(helper.createVariantsStates(MultiVariantGenerator.multiVariant(b.block).with(map), variants));
						} else
							generator.blockStateOutput.accept(helper.createVariantsStates(BlockModelGenerators.createSimpleBlock(b.block, helper.getBlockModelId(b.name, b.props.modelPath)), variants));
						if(noModel || b.props.toggleable) return;
						TexturedModel.Provider factory = helper.getModeleFactoryFor(model, Tname);
						helper.registerModel(factory, model, b.block, b.name, generator, variants);

					}
					case PILLAR -> {
						if(b.props.toggleable) {
							generator.blockStateOutput.accept(helper.createVariantsStates(MultiVariantGenerator.multiVariant(b.block,
									Variant.variant().with(VariantProperties.MODEL, helper.getBlockModelId(b.name, b.props.modelPath))).with(
									ModelHelper.fillToggleableVariantMap(PropertyDispatch.properties(BlockStateProperties.HORIZONTAL_FACING, BlockStateProperties.OPEN),
											helper.getBlockModelId(b.name, b.props.modelPath), helper.getBlockModelId(b.name, b.props.modelPath).withSuffix("_open"), false)), variants));
						} else if(b.props.multistate > 1) {
							var b1 = ((GenericPillarMultiState) b.block);
							generator.blockStateOutput.accept(helper.createVariantsStates(MultiVariantGenerator.multiVariant(b1,
									Variant.variant().with(VariantProperties.MODEL, helper.getBlockModelId(b.name, b.props.modelPath))).with(
									ModelHelper.fillMultistateVariantMap(PropertyDispatch.properties(BlockStateProperties.HORIZONTAL_FACING, b1.getToggleProp()),
											helper.getBlockModelId(b.name, b.props.modelPath), b1.getPropCount())), variants));
						} else
							generator.blockStateOutput.accept(MultiVariantGenerator.multiVariant(b.block, Variant.variant().with(VariantProperties.MODEL, helper.getBlockModelId(b.name, b.props.modelPath))).with(BlockModelGenerators.createHorizontalFacingDispatch()));
						if(noModel || b.props.toggleable) return;
						TexturedModel.Provider factory = helper.getModeleFactoryFor(model, Tname);
						factory.get(b.block).getTemplate().create(helper.getBlockModelId(b.name), factory.get(b.block).getMapping(), generator.modelOutput);

					}
					case CONNECTED_PILLAR -> {

						generator.blockStateOutput.accept(helper.createVariantsStates(MultiVariantGenerator.multiVariant(b.block,
										Variant.variant().with(VariantProperties.MODEL, helper.getBlockModelId(b.name, b.props.modelPath))).with(
										ModelHelper.fillConnectedBlockVariantMap(PropertyDispatch.properties(BlockStateProperties.HORIZONTAL_FACING, SideShelfBlock.MODEL),
												helper.getBlockModelId(b.name, b.props.modelPath), helper.getBlockModelId(b.name, b.props.modelPath).withSuffix("_middle"), helper.getBlockModelId(b.name, b.props.modelPath).withSuffix("_left"), helper.getBlockModelId(b.name, b.props.modelPath).withSuffix("_right")))
								, variants));

					}
					case OMNI_BLOCK -> {
						if(b.props.toggleable) {
							generator.blockStateOutput.accept(helper.createVariantsStates(MultiVariantGenerator.multiVariant(b.block,
									Variant.variant().with(VariantProperties.MODEL, helper.getBlockModelId(b.name, b.props.modelPath))).with(
									ModelHelper.fillToggleableVariantMap(PropertyDispatch.properties(BlockStateProperties.FACING, BlockStateProperties.OPEN),
											helper.getBlockModelId(b.name, b.props.modelPath), helper.getBlockModelId(b.name, b.props.modelPath).withSuffix("_open"), true)), variants));
						} else
							generator.blockStateOutput.accept(helper.createVariantsStates(MultiVariantGenerator.multiVariant(b.block, Variant.variant().with(VariantProperties.MODEL, helper.getBlockModelId(b.name, b.props.modelPath))).with(model == ModelType.CARPET_BOT_MODEL ? ModelHelper.createBottomDefaultRotationStates() : BlockModelGenerators.createFacingDispatch()), variants));
						if(noModel || b.props.toggleable) return;
						TexturedModel.Provider factory = helper.getModeleFactoryFor(model, Tname);
						helper.registerModel(factory, model, b.block, b.name, generator, variants);
					}
					case ALL_SIDE_PANEL -> {
						var m = new HashMap<String, String>();
						m.put("id", b.name);
						m.put("sub", this.subdomain);
						generator.blockStateOutput.accept(helper.createVariantsStates(helper.alterSchematic(b.block, "all_side_panel", m), variants));
						if(noModel) return;
						TexturedModel.Provider factory = helper.getModeleFactoryFor(model, Tname);
						helper.registerModel(factory, model, b.block, b.name, generator, variants);
					}
					case TABLE -> {
						generator.blockStateOutput.accept(helper.alterSchematic(b.block, b.props.model == ModelType.TABLE_DECORLESS ? "table_decorless" : "table", "id", b.name));
					}
					case PANE -> {
						helper.registerGlassPane(generator, b.name.replace("_pane", ""), b.block, false);
					}
					case DOOR -> {
						helper.registerDoor(generator, b.name, b.block);
					}
					case DOOR_TWO -> {
						var m = new HashMap<String, String>();
						m.put("id", b.name);
						m.put("sub", this.subdomain);
						generator.blockStateOutput.accept(helper.createVariantsStates(helper.alterSchematic(b.block, "door_double", m), variants));
						if(noModel) return;
						TexturedModel.Provider factory = helper.getModeleFactoryFor(model, Tname);
						helper.registerModel(factory, model, b.block, b.name, generator, variants);
					}
					case LANTERN -> {
						helper.registerLantern(generator, b.name, b.block);
					}
					case FENCE -> {
						helper.registerFence(generator, b.name, b.block, variants, model == ModelType.WALL);
					}
					case STAIRS -> {
						generator.blockStateOutput.accept(helper.createVariantsStates(BlockModelGenerators.createStairs(b.block, helper.getBlockModelId(b.name, b.props.modelPath).withSuffix("_inner"), helper.getBlockModelId(b.name, b.props.modelPath), helper.getBlockModelId(b.name, b.props.modelPath).withSuffix("_outer")), variants));
						if(noModel) return;
						var facts = helper.getModelForStairs(b.name.replace("_stair", ""), model);
						helper.registerModel(facts[0], b.block, b.name, generator, variants, TextureSlot.BOTTOM, TextureSlot.TOP, TextureSlot.SIDE);
						helper.registerModel(facts[1], b.block, b.name + "_inner", generator, variants, TextureSlot.BOTTOM, TextureSlot.TOP, TextureSlot.SIDE);
						helper.registerModel(facts[2], b.block, b.name + "_outer", generator, variants, TextureSlot.BOTTOM, TextureSlot.TOP, TextureSlot.SIDE);
					}
					case BED -> {
						helper.registerBed(generator, b.name, b.block);
					}
					case TRAPDOOR -> {
						if(noModel) return;
						helper.registerTrapdoor(generator, b.name, b.block);
					}
				}
			}
		});

	}

	public record GeneratedBlockInstance(String name, Block block, GenericBlockProp props) {
	}

	private record GeneratedItemInstance(String name, Item item, GenericBlockProp type) {
	}

	protected static class GenericBlockRegisterInstance {
		private final String[] names;
		private final Map<String, GenericBlockProp> blocks = new HashMap<>();

		private GenericBlockRegisterInstance(String... names) {
			this.names = names;
		}

		private static HitBox DefaultHitbox(SubBlock sub) {
			switch(sub) {
				case SLAB:
					return HitBox.SLAB;
				case CARPET:
					return HitBox.CARPET;
			}
			return HitBox.FULL;
		}

		public GenericBlockRegisterInstance addSub(BlockType type, ModelType model, HitBox hitbox, SubBlock sub) {
			var prop = new GenericBlockProp();
			prop.type = type;
			prop.solid = true;
			prop.sound = SoundType.METAL;
			prop.model = model;
			prop.hitbox = hitbox;
			prop.subtype = sub;
			prop.subname = getSuffix(type, sub);
			prop.genModel = true;
			prop.genBlockState = true;
			prop.genItem = true;
			prop.transparency = Transparency.UNDEFINED;
			prop.noLoot = false;
			prop.modelPath = "";
			blocks.put(getSuffix(type, sub), prop);
			return this;
		}

		public GenericBlockRegisterInstance addSub(BlockType type, ModelType model, HitBox hitbox) {
			return addSub(type, model, hitbox, SubBlock.NONE);
		}

		public GenericBlockRegisterInstance addSub(BlockType type, ModelType model) {
			return addSub(type, model, HitBox.FULL, SubBlock.NONE);
		}

		public GenericBlockRegisterInstance addSub(BlockType type, ModelType model, SubBlock sub) {
			return addSub(type, model, DefaultHitbox(sub), sub);
		}

		public GenericBlockRegisterInstance addSub(BlockType type) {
			return addSub(type, type == BlockType.PILLAR ? ModelType.PILLAR : ModelType.SIMPLE, HitBox.FULL, SubBlock.NONE);
		}

		public GenericBlockRegisterInstance addModelPath(String path) {
			blocks.values().forEach(v -> {
				v.modelPath = path;
			});
			return this;
		}

		public GenericBlockRegisterInstance addTags(TagKey<Block>... tags) {
			blocks.values().forEach(v -> {
				Collections.addAll(v.tags, tags);
			});
			return this;
		}

		public GenericBlockRegisterInstance addGroup(String id) {
			blocks.values().forEach(v -> {
				v.itemGroup = id;
			});
			return this;
		}

		public GenericBlockRegisterInstance setTransparency(Transparency trans) {
			blocks.values().forEach(v -> {
				v.transparency = trans;
			});
			return this;
		}

		public GenericBlockRegisterInstance setDamage(float damage) {
			blocks.values().forEach(v -> {
				v.damage = damage;
			});
			return this;
		}

		public GenericBlockRegisterInstance variant(int variants) {
			blocks.values().forEach(v -> {
				v.variants = variants;
			});
			return this;
		}

		public GenericBlockRegisterInstance light(int value) {
			blocks.values().forEach(v -> {
				v.light = value;
			});
			return this;
		}

		public GenericBlockRegisterInstance sound(SoundType sound) {
			blocks.values().forEach(v -> {
				v.sound = sound;
			});
			return this;
		}

		public GenericBlockRegisterInstance notSolid() {
			blocks.values().forEach(v -> {
				v.solid = false;
			});
			return this;
		}

		public GenericBlockRegisterInstance notSolid(SubBlock sub) {
			blocks.values().forEach(v -> {
				if(v.subtype == sub)
					v.solid = false;
			});
			return this;
		}

		public GenericBlockRegisterInstance noLoot() {
			blocks.values().forEach(v -> v.noLoot = true);
			return this;
		}

		public GenericBlockRegisterInstance noLoot(SubBlock sub) {
			blocks.values().forEach(v -> {
				if(v.subtype == sub)
					v.noLoot = true;
			});
			return this;
		}

		public GenericBlockRegisterInstance seat(float level) {
			blocks.values().forEach(v -> {
				v.seatLevel = level;
				v.isSeat = true;
			});
			return this;
		}

		public GenericBlockRegisterInstance disableGen(boolean genBlockStateAndItem, SubBlock subtype) {

			blocks.values().forEach(v -> {
				if(v.subtype == subtype) {
					v.genModel = false;
					v.genBlockState = genBlockStateAndItem;
					v.genItem = genBlockStateAndItem;
				}
			});
			return this;
		}

		public GenericBlockRegisterInstance disableGen(boolean genBlockStateAndItem) {
			blocks.values().forEach(v -> {
				v.genModel = false;
				v.genBlockState = genBlockStateAndItem;
				v.genItem = genBlockStateAndItem;
			});
			return this;
		}

		public GenericBlockRegisterInstance disableGen(boolean genBlockState, boolean genItem) {
			blocks.values().forEach(v -> {
				v.genModel = false;
				v.genBlockState = genBlockState;
				v.genItem = genItem;
			});
			return this;
		}

		public GenericBlockRegisterInstance customItemModelPath(Function<String, ResourceLocation> factory) {
			blocks.values().forEach(v -> {
				v.itemModelPath = factory;
			});
			return this;
		}

		public GenericBlockRegisterInstance schematicBlockStateSupplier(BiFunction<Block, String, SchematicBlockStateSupplier> factory) {
			blocks.values().forEach(v -> {
				v.blockstateSupplier = factory;
			});
			return this;
		}

		public GenericBlockRegisterInstance togglable() {
			blocks.values().forEach(v -> {
				v.toggleable = true;
			});
			return this;
		}

		public GenericBlockRegisterInstance multistate(int max) {
			blocks.values().forEach(v -> {
				v.multistate = max;
			});
			return this;
		}
	}

	public static class GenericBlockProp {
		public boolean genItem;
		protected int multistate;
		protected Function<String, ResourceLocation> itemModelPath;
		protected BiFunction<Block, String, SchematicBlockStateSupplier> blockstateSupplier;
		protected boolean solid;
		protected boolean noLoot;
		protected SoundType sound;
		protected SubBlock subtype;
		protected Transparency transparency;
		protected String subname;
		protected String modelPath;
		protected ModelType model;
		protected BlockType type;
		protected int light;
		protected HitBox hitbox;
		protected boolean genModel;
		protected boolean genBlockState;
		protected boolean toggleable;
		protected float damage;
		protected float seatLevel;
		protected boolean isSeat;
		protected String itemGroup;
		protected int variants;
		protected List<TagKey<Block>> tags = new ArrayList<>();
	}

	private static String getSuffix(BlockType type, SubBlock sub) {
		switch(type) {
			case FENCE:
				return "_fence";
			case STAIRS:
				return "_stair";
			case PANE:
				return "_pane";
			default:
				switch(sub) {

					case NONE:
						return "";
					case PANE:
						return "_pane";
					case SLAB:
						return "_slab";
					case CARPET:
						return "_carpet";
					case WALL:
						return "_wall";
				}
		}
		return "";
	}

	public enum Transparency {
		TRANSPARENT,
		CUTOUT,
		OPAQUE,
		NOTFULL,
		UNDEFINED
	}

	public enum HitBox {
		FULL(Block.box(0, 0, 0, 16, 16, 16)),
		SLAB(Block.box(0, 0, 0, 16, 8, 16)),
		FIXED_SLAB(Block.box(0, 0, 0, 16, 8, 16), false),
		FIXED_SLAB_TOP(Block.box(0, 8, 0, 16, 16, 16), false),
		TABLE(Block.box(0, 12, 0, 16, 16, 16), false),

		CARPET(Block.box(0, 0, 0, 16, 1, 16)),
		SMALL_SIDE_CARPET(Block.box(0, 0, 0, 16, 2, 2), true, true),
		CORNER(Block.box(0, 0, 8, 16, 8, 16), true, true),
		CORNER_UP(Block.box(0, 8, 8, 16, 16, 16), true, true),
		LARGE_CARPET(Block.box(0, 0, -16, 32, 1, 32)),
		CARPET_FIXED(Block.box(0, 0, 0, 16, 1, 16), false),
		CENTER(Block.box(7, 0, 7, 9, 16, 9), false),
		SMALL_BOTTOM(Block.box(6, 0, 6, 10, 8, 10), false),
		MEDIUM(Block.box(3, 0, 3, 13, 13, 13), false),
		SMALL_TOP(Block.box(6, 8, 6, 10, 16, 10), false),
		STAIR(Shapes.or(Block.box(0, 0, 0, 16, 8, 16), Block.box(0, 8, 0, 16, 16, 8)), true, true),
		SMALL_WALL(Block.box(0, 0, 6, 16, 10, 10), true, true),
		WALL(Block.box(0, 0, 6, 16, 14, 10), true, true),
		SMALL_WALL_NEGATIVE(Block.box(0, -6, 6, 16, 10, 10), true, true);
		public final VoxelShape shape;
		public final boolean needRotate;
		public final boolean horizontal;

		HitBox(VoxelShape shape) {
			this.shape = shape;
			this.needRotate = true;
			this.horizontal = false;
		}

		HitBox(VoxelShape shape, boolean needRotate) {
			this.shape = shape;
			this.needRotate = needRotate;
			this.horizontal = false;
		}

		HitBox(VoxelShape shape, boolean needRotate, boolean horizontal) {
			this.shape = shape;
			this.needRotate = needRotate;
			this.horizontal = horizontal;
		}
	}

	public enum ModelType {
		SIMPLE,
		PILLAR,
		SLAB,
		SLAB_3TEX,
		INVERSED_PILLAR,
		COMPOSTER,
		MACHINE,
		BOTOMLESS_MACHINE,
		TWO_TEXTURED_MACHINE,
		WALL,
		LADDER,
		CARPET,
		CARPET_BOT_MODEL,
		TABLE_DECORLESS

	}

	public enum SubBlock {
		NONE,
		PANE,
		SLAB,
		CARPET,
		WALL,
	}

	public enum BlockType {
		SIMPLE,
		PILLAR,
		CONNECTED_PILLAR,
		STAIRS,
		PANE,
		LECTERN,
		DOOR,
		FENCE,
		ROTATABLE_SLAB,
		WALL,
		OMNI_BLOCK,
		LANTERN,
		BED,
		TRAPDOOR,
		TABLE,
		ALL_SIDE_PANEL,
		DOOR_TWO
	}
}
