package com.diamssword.greenresurgence.render.entities;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.entities.vehicles.BikeEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.molang.MolangParser;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class BikeEntityRenderer extends GeoEntityRenderer<BikeEntity> {

	public BikeEntityRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new BikeModele());
	}

	@Override
	public int getPackedOverlay(BikeEntity animatable, float u, float partialTick) {
		return OverlayTexture.NO_OVERLAY;
	}

	public static class BikeModele extends DefaultedEntityGeoModel<BikeEntity> {

		private final ResourceLocation[] texturesPath = new ResourceLocation[16];

		public BikeModele() {
			super(GreenResurgence.asRessource("bike"));
			for(var col : DyeColor.values()) {
				texturesPath[col.getId()] = buildFormattedTexturePath(GreenResurgence.asRessource("bike/bike_" + col.getName()));
			}
		}

		@Override
		public ResourceLocation getTextureResource(BikeEntity animatable) {
			return this.getTexture(animatable);
		}

		@Override
		public ResourceLocation getTexture(BikeEntity animatable) {
			if(animatable != null) {
				return texturesPath[Math.max(0, Math.min(animatable.getColor(), 15))];
			}
			return super.getTexture(null);
		}

		@Override
		public void setCustomAnimations(BikeEntity animatable, long instanceId, AnimationState<BikeEntity> animationState) {
			super.setCustomAnimations(animatable, instanceId, animationState);
			CoreGeoBone sac = getAnimationProcessor().getBone("Backpack");

			if(sac != null) {
				sac.setHidden(!animatable.hasChest());
			}
		}

		@Override
		public RenderType getRenderType(BikeEntity animatable, ResourceLocation texture) {
			return RenderType.entityCutoutNoCull(getTextureResource(animatable));
		}

		@Override
		public void applyMolangQueries(BikeEntity animatable, double animTime) {
			super.applyMolangQueries(animatable, animTime);
			MolangParser parser = MolangParser.INSTANCE;
			parser.setMemoizedValue("query.wobble", () -> animatable.hurtTime < 5 ? animatable.hurtTime : -animatable.hurtTime + 5);
			parser.setMemoizedValue("query.yaw_change", animatable::bikeRodDir);
			//parser.setMemoizedValue("query.yaw", () -> animatable.prevYaw);
		}

	}
}
