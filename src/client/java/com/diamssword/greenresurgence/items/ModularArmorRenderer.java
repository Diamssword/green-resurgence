package com.diamssword.greenresurgence.items;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.systems.equipement.EquipmentSkins;
import com.diamssword.greenresurgence.systems.equipement.IEquipementItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.GeckoLibException;
import software.bernie.geckolib.animatable.client.RenderProvider;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.model.DefaultedGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public final class ModularArmorRenderer extends GeoArmorRenderer<ModularArmorItem> {
	private static final ModularArmorGeoModel<ModularArmorItem> FALLBACKMODEL = new ModularArmorGeoModel<>(GreenResurgence.asRessource("default"), true);
	private static final ModularArmorRenderer FALLBACKRENDERER = new ModularArmorRenderer(GreenResurgence.asRessource("default"), GreenResurgence.asRessource("default"));

	public ModularArmorRenderer(ResourceLocation model, ResourceLocation texture) {
		super((ModularArmorGeoModel) new ModularArmorGeoModel<>(model).withAltTexture(texture));
	}


	public static RenderProvider RendererProvider() {
		return new RenderProvider() {
			private GeckoToolEquipmentRenderer<?> itemRendered;

			@Override
			public HumanoidModel<LivingEntity> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack, EquipmentSlot equipmentSlot, HumanoidModel<LivingEntity> original) {
				ModularArmorRenderer rend;
				if(itemStack.getItem() instanceof IEquipementItem tool) {
					var skin = tool.getEquipment(itemStack).getSkin();
					var model = EquipmentSkins.get(skin, itemStack.getItem());
					rend = model.map(m -> new ModularArmorRenderer(m.model, m.texture == null ? m.model : m.texture)).orElse(FALLBACKRENDERER);
				} else {
					rend = FALLBACKRENDERER;
				}
				rend.prepForRender(livingEntity, itemStack, equipmentSlot, original);
				return rend;
			}

			@Override
			public BlockEntityWithoutLevelRenderer getCustomRenderer() {
				if(this.itemRendered == null)
					this.itemRendered = new GeckoToolEquipmentRenderer<>(false);// new ExampleItemRenderer("makeshift_light");
				return itemRendered;
			}
		};
	}


	@Override
	public void actuallyRender(PoseStack poseStack, ModularArmorItem animatable, BakedGeoModel model, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {

		if(leftArm != null && rightArm != null && this.currentEntity instanceof LocalPlayer pl) {
			if(pl.getModelName().equals("slim")) {
				this.leftArm.setScaleX(0.8f);
				this.rightArm.setScaleX(0.8f);
				this.leftArm.setPosX(this.leftArm.getPosX() - 0.1f);
			} else
				this.leftArm.setPosX(this.leftArm.getPosX() - 0.25f);
			this.rightArm.setPosX(this.rightArm.getPosX() + 0.1f);
		}
		//allow for translucent textures
		var buffer1 = bufferSource.getBuffer(RenderType.entityTranslucent(this.getTextureLocation(animatable)));
		super.actuallyRender(poseStack, animatable, model, renderType, bufferSource, buffer1, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
	}


	public static class ModularArmorGeoModel<T extends GeoAnimatable> extends DefaultedGeoModel<T> {
		public ModularArmorGeoModel(ResourceLocation assetSubpath) {
			this(assetSubpath, false);
		}

		private final boolean defaut;

		protected ModularArmorGeoModel(ResourceLocation assetSubpath, boolean defaut) {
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
					return FALLBACKMODEL.getAnimation((ModularArmorItem) animatable, name);
			}
		}

		@Override
		protected String subtype() {
			return "equipments/skins/armors";
		}
	}
}