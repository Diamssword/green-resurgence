package com.diamssword.greenresurgence.items;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.items.equipment.upgrades.EquipmentSkinItem;
import com.diamssword.greenresurgence.systems.equipement.EquipmentSkins;
import com.diamssword.greenresurgence.systems.equipement.IEquipementItem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.GeckoLibException;
import software.bernie.geckolib.animatable.client.RenderProvider;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.texture.AutoGlowingTexture;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.model.DefaultedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class GeckoToolEquipmentRenderer<T extends Item & GeoAnimatable> extends GeoItemRenderer<T> {
	private static final ItemGeoModel<GeoAnimatable> FALLBACKMODEL = new ItemGeoModel<>(GreenResurgence.asRessource("default"), true);
	public static ResourceLocation BP_BG = GreenResurgence.asRessource("equipments/blueprint_background");

	public GeckoToolEquipmentRenderer(boolean emissive) {
		super(new ItemGeoModel<>(GreenResurgence.asRessource("default")));
		if(emissive)
			addRenderLayer(new AutoGlowingGeoLayer<>(this) { //GECKO RenderLayer for glowing layers is utterly broken. This one work. Only god might know why. Not me tho.
				@Override
				protected RenderType getRenderType(T animatable) {
					ResourceLocation path = AutoGlowingTexture.appendToPath(getTextureResource(animatable), "_glowmask");
					return RenderType.create("eyes",
							DefaultVertexFormat.NEW_ENTITY,
							VertexFormat.Mode.QUADS,
							256,
							false,
							true,
							RenderType.CompositeState.builder()
									.setShaderState(RenderType.RENDERTYPE_EYES_SHADER)
									.setTextureState(new RenderStateShard.TextureStateShard(path, false, false))
									.setTransparencyState(RenderType.TRANSLUCENT_TRANSPARENCY)
									.setWriteMaskState(RenderType.COLOR_WRITE)
									.createCompositeState(false)
					);
				}
			});

	}

	public static RenderProvider RendererProvider(boolean emissive) {
		return new RenderProvider() {
			private GeckoToolEquipmentRenderer<?> renderer;

			@Override
			public BlockEntityWithoutLevelRenderer getCustomRenderer() {
				if(this.renderer == null)
					this.renderer = new GeckoToolEquipmentRenderer<>(emissive);
				return this.renderer;
			}
		};
	}

	private void renderVanillaModel(PoseStack poseStack, ResourceLocation model, ItemStack stack, ItemDisplayContext transformType, MultiBufferSource bufferSource, int packedLight, int packedOverlay, float scale) {

		poseStack.pushPose();
		poseStack.translate(0.5f, 0.51f, 0.5f);
		poseStack.scale(scale, scale, 1);

		Minecraft client = Minecraft.getInstance();
		ItemRenderer itemRenderer = client.getItemRenderer();
		ModelManager modelManager = client.getModelManager();
		BakedModel bk = modelManager.getModel(new ModelResourceLocation(model, "inventory"));
		var l = false;
		if(Minecraft.getInstance().player != null)
			l = Minecraft.getInstance().player.getMainArm() == HumanoidArm.LEFT;
		itemRenderer.render(
				stack,
				transformType,
				l, // left-handed
				poseStack,
				bufferSource,
				packedLight,
				packedOverlay,
				bk
		);
		poseStack.popPose();

	}

	@Override
	public void actuallyRender(PoseStack poseStack, T animatable, BakedGeoModel model, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		super.actuallyRender(poseStack, animatable, model, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);

	}

	@Override
	public void renderByItem(ItemStack stack, ItemDisplayContext transformType, PoseStack poseStack,
	                   MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
		Optional<EquipmentSkins.ItemSkinModelDef> model;
		if(stack.getItem() instanceof IEquipementItem tool) {
			var skin = tool.getEquipment(stack).getSkin();
			model = EquipmentSkins.get(skin, stack.getItem());

			model.ifPresent(m -> isArmor = m.isArmor);
			model.ifPresentOrElse(itemSkinModelDef -> renderSkin(poseStack, itemSkinModelDef, stack, transformType, bufferSource, packedLight, packedOverlay, 1),
					() -> renderVanillaModel(poseStack, new ResourceLocation("minecraft:barrier"), stack, transformType, bufferSource, packedLight, packedOverlay, 1));
		} else if(stack.getItem() instanceof EquipmentSkinItem sk) {
			poseStack.pushPose();
			if(transformType == ItemDisplayContext.GROUND) {
				poseStack.mulPose(Axis.XP.rotationDegrees(-90));
				poseStack.translate(-0, -1, 0);
			}
			renderVanillaModel(poseStack, BP_BG, stack, transformType, bufferSource, packedLight, packedOverlay, 1f);
			if(!transformType.firstPerson()) {
				var skname = sk.getSkin(stack);
				if(!skname.isEmpty()) {
					var pair = EquipmentSkins.getPair(skname, Minecraft.getInstance().level.getGameTime());
					pair.ifPresent(p -> bpArmorItem = p.getA());
					model = pair.map(Tuple::getB);
					model.ifPresent(m -> isArmor = m.isArmor);
					if(model.isPresent() && !model.get().isGecko) {
						poseStack.pushPose();
						poseStack.translate(0f, 0f, 0.1f);
						if(transformType != ItemDisplayContext.GUI) {
							poseStack.mulPose(Axis.XP.rotationDegrees(-90));
							poseStack.scale(0.5f, 0.5f, 0.5f);
							poseStack.translate(0.5f, -2f, 0.9f);
						}
						renderSkin(poseStack, model.get(), stack, transformType == ItemDisplayContext.GUI ? ItemDisplayContext.GUI : ItemDisplayContext.FIXED, bufferSource, packedLight, packedOverlay, 0.7f);
						poseStack.popPose();
					} else {
						isBP = true;
						model.ifPresent(itemSkinModelDef -> renderSkin(poseStack, itemSkinModelDef, stack, transformType, bufferSource, packedLight, packedOverlay, 0.7f));
					}

				}
			}
			poseStack.popPose();
		}


	}

	private DefaultedGeoModel<T> model;
	private BakedModel vanillaBaked;
	private Item bpArmorItem;
	private boolean isBP = false;
	private boolean isArmor = false;
	private static Map<EquipmentSkins.ItemSkinModelDef, DefaultedGeoModel<?>> maps = new HashMap<>();

	@Override
	public GeoModel<T> getGeoModel() {
		if(model != null)
			return model;
		return super.getGeoModel();
	}

	@Override
	public void doPostRenderCleanup() {
		super.doPostRenderCleanup();
		vanillaBaked = null;
		setVisible(true);
		isBP = false;
		bpArmorItem = null;
		isArmor = false;
	}

	@Override
	public void reRender(BakedGeoModel model, PoseStack poseStack, MultiBufferSource bufferSource, T animatable, RenderType renderType, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		super.reRender(model, poseStack, bufferSource, animatable, renderType, buffer, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
	}

	private void renderSkin(PoseStack poseStack, EquipmentSkins.ItemSkinModelDef model, ItemStack stack, ItemDisplayContext transformType, MultiBufferSource bufferSource, int packedLight, int packedOverlay, float scale) {
		if(model.isGecko) {
			this.model = (DefaultedGeoModel<T>) maps.get(model);
			if(this.model == null) {
				if(model.isArmor)
					this.model = new ModularArmorRenderer.ModularArmorGeoModel<>(model.model);
				else
					this.model = new ItemGeoModel<>(model.model);
				maps.put(model, this.model);
			}
			if(model.texture != null)
				this.model.withAltTexture(model.texture);
			Minecraft client = Minecraft.getInstance();
			ModelManager modelManager = client.getModelManager();
			vanillaBaked = modelManager.getModel(new ModelResourceLocation(model.getVanillaPath(), "inventory"));

			super.renderByItem(stack, transformType, poseStack, bufferSource, packedLight, packedOverlay);

		} else {
			renderVanillaModel(poseStack, model.model, stack, transformType, bufferSource, packedLight, packedOverlay, scale);
		}
	}

	@Override
	public void preRender(PoseStack poseStack, T animatable, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
		if(isReRender)
			return;
		if(vanillaBaked != null) {
			var l = false;
			if(Minecraft.getInstance().player != null)
				l = Minecraft.getInstance().player.getMainArm() == HumanoidArm.LEFT;
			vanillaBaked.getTransforms().getTransform(this.renderPerspective).apply(l, poseStack);
		}
		if(isArmor) {
			Equipable mod = null;
			if(isBP && bpArmorItem instanceof Equipable m) {
				mod = m;
			} else if(animatable instanceof Equipable m) {
				mod = m;
			}
			poseStack.translate(0, 0, 1);
			if(this.renderPerspective == ItemDisplayContext.HEAD)
				applyBoneVisibilityBySlot(EquipmentSlot.OFFHAND);
			else if(mod != null) {
				poseStack.translate(0, 0, -1);
				if(mod.getEquipmentSlot() == EquipmentSlot.CHEST) {
					poseStack.scale(0.7f, 0.7f, 0.7f);
					poseStack.translate(0, -1, 0);
				} else if(mod.getEquipmentSlot() == EquipmentSlot.HEAD) {
					poseStack.scale(0.8f, 0.8f, 0.8f);
					poseStack.mulPose(Axis.YP.rotationDegrees(140));
					poseStack.translate(0, -1.85, 0);
				} else if(mod.getEquipmentSlot() == EquipmentSlot.FEET)
					poseStack.translate(0, -0.3, 0);
				else if(mod.getEquipmentSlot() == EquipmentSlot.LEGS) {
					poseStack.scale(0.7f, 0.7f, 0.7f);
					poseStack.translate(0, -0.15, 0);
				}

				applyBoneVisibilityBySlot(mod.getEquipmentSlot());
			}

		}
		if(isBP) {
			if(this.renderPerspective == ItemDisplayContext.GUI)
				poseStack.translate(0, 0, 0.1f);
			else {
				poseStack.mulPose(Axis.YP.rotationDegrees(-90));
				poseStack.scale(0.5f, 0.5f, 0.5f);
			}
		}
	}

	@Nullable
	public GeoBone getHeadBone() {
		return this.getGeoModel().getBone("armorHead").orElse(null);
	}

	@Nullable
	public GeoBone getBodyBone() {
		return this.getGeoModel().getBone("armorBody").orElse(null);
	}

	@Nullable
	public GeoBone getRightArmBone() {
		return this.getGeoModel().getBone("armorRightArm").orElse(null);
	}

	@Nullable
	public GeoBone getLeftArmBone() {
		return this.getGeoModel().getBone("armorLeftArm").orElse(null);
	}

	@Nullable
	public GeoBone getRightLegBone() {
		return this.getGeoModel().getBone("armorRightLeg").orElse(null);
	}

	@Nullable
	public GeoBone getLeftLegBone() {
		return this.getGeoModel().getBone("armorLeftLeg").orElse(null);
	}

	@Nullable
	public GeoBone getRightBootBone() {
		return this.getGeoModel().getBone("armorRightBoot").orElse(null);
	}

	@Nullable
	public GeoBone getLeftBootBone() {
		return this.getGeoModel().getBone("armorLeftBoot").orElse(null);
	}

	public void setVisible(boolean pVisible) {
		setBoneVisible(this.getHeadBone(), pVisible);
		setBoneVisible(this.getBodyBone(), pVisible);
		setBoneVisible(this.getRightArmBone(), pVisible);
		setBoneVisible(this.getLeftArmBone(), pVisible);
		setBoneVisible(this.getRightLegBone(), pVisible);
		setBoneVisible(this.getLeftLegBone(), pVisible);
		setBoneVisible(this.getRightBootBone(), pVisible);
		setBoneVisible(this.getLeftBootBone(), pVisible);
	}

	private void setBoneVisible(@Nullable GeoBone bone, boolean visible) {
		if(bone == null)
			return;
		bone.setHidden(!visible);
	}

	private void applyBoneVisibilityBySlot(EquipmentSlot currentSlot) {
		setVisible(false);
		switch(currentSlot) {
			case HEAD -> setBoneVisible(this.getHeadBone(), true);
			case CHEST -> {
				setBoneVisible(this.getBodyBone(), true);
				setBoneVisible(this.getRightArmBone(), true);
				setBoneVisible(this.getLeftArmBone(), true);
			}
			case LEGS -> {
				setBoneVisible(this.getRightLegBone(), true);
				setBoneVisible(this.getLeftLegBone(), true);
			}
			case FEET -> {
				setBoneVisible(this.getRightBootBone(), true);
				setBoneVisible(this.getLeftBootBone(), true);
			}
			default -> {
			}
		}
	}

	public static class ItemGeoModel<T extends GeoAnimatable> extends DefaultedGeoModel<T> {

		public ItemGeoModel(ResourceLocation assetSubpath) {this(assetSubpath, false);}

		private final boolean defaut;

		protected ItemGeoModel(ResourceLocation assetSubpath, boolean defaut) {
			super(assetSubpath);
			this.defaut = defaut;
		}

		@Override
		public BakedGeoModel getBakedModel(ResourceLocation location) {
			try {
				return super.getBakedModel(location);
			} catch(GeckoLibException ex) {
				if(defaut)
					throw ex;
				else
					return FALLBACKMODEL.getBakedModel(FALLBACKMODEL.getModelResource(null));
			}
		}

		@Override
		public Animation getAnimation(T animatable, String name) {
			try {
				return super.getAnimation(animatable, name);
			} catch(GeckoLibException ex) {
				if(defaut)
					throw ex;
				else
					return FALLBACKMODEL.getAnimation(animatable, name);
			}
		}

		@Override
		protected String subtype() {
			return "equipments/skins";
		}
	}
}