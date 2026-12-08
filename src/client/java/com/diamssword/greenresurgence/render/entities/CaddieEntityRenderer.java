package com.diamssword.greenresurgence.render.entities;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.entities.vehicles.CaddieEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.molang.MolangParser;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class CaddieEntityRenderer extends GeoEntityRenderer<CaddieEntity> {

	public CaddieEntityRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new CaddieModele());
	}

	public static class CaddieModele extends DefaultedEntityGeoModel<CaddieEntity> {
		public CaddieModele() {
			super(GreenResurgence.asRessource("shopping_cart"));
		}

		@Override
		public RenderType getRenderType(CaddieEntity animatable, ResourceLocation texture) {
			return RenderType.entityCutoutNoCull(getTextureResource(animatable));
		}

		@Override
		public void setCustomAnimations(CaddieEntity animatable, long instanceId, AnimationState<CaddieEntity> animationState) {
			super.setCustomAnimations(animatable, instanceId, animationState);
			CoreGeoBone sac = getAnimationProcessor().getBone("Chest");
			if(sac != null) {
				sac.setHidden(!animatable.hasChest());
			}
		}

		@Override
		public void applyMolangQueries(CaddieEntity animatable, double animTime) {
			super.applyMolangQueries(animatable, animTime);
			MolangParser parser = MolangParser.INSTANCE;
			parser.setMemoizedValue("query.wobble", () -> animatable.hurtTime < 5 ? animatable.hurtTime : -animatable.hurtTime + 5);
			parser.setMemoizedValue("query.yaw", () -> 0);
		}
	}

}
