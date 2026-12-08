package com.diamssword.greenresurgence.render.entities;

import com.diamssword.characters.api.CharactersApi;
import com.diamssword.characters.api.http.ApiSkinValues;
import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.entities.NPCEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;

public class NPCEntityRenderer extends LivingEntityRenderer<NPCEntity, PlayerModel<NPCEntity>> {
	public final static ResourceLocation DEFAULT_SKIN = GreenResurgence.asRessource("textures/entity/npc.png");
	private final PlayerModel<NPCEntity> slimModel;
	private final PlayerModel<NPCEntity> normalModel;

	public NPCEntityRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new PlayerModel<>(ctx.bakeLayer(new ModelLayerLocation(new ResourceLocation("character_sheet:player"), "main")), false), 0.4f);
		slimModel = new PlayerModel<>(ctx.bakeLayer(new ModelLayerLocation(new ResourceLocation("character_sheet:player_slim"), "main")), true);
		normalModel = model;
		initClothLayers();
	}

	public void initClothLayers() {
		this.layers.clear();
		CharactersApi.skin().getClothLayersForEntity(this).forEach(this::addLayer);
	}

	@Override
	protected void scale(NPCEntity entity, PoseStack matrices, float amount) {
		var sc = ApiSkinValues.HeightMToMCScale(1, entity.getSkinDatas().size);
		matrices.scale(sc, sc, sc);
	}

	@Override
	public void render(NPCEntity livingEntity, float f, float g, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int i) {
		if(livingEntity.getSkinDatas().slim)
			this.model = slimModel;
		else
			this.model = normalModel;
		super.render(livingEntity, f, g, matrixStack, vertexConsumerProvider, i);
	}

	@Override
	protected boolean shouldShowName(NPCEntity livingEntity) {
		return false;
	}

	@Override
	public ResourceLocation getTextureLocation(NPCEntity entity) {
		var t = entity.getCachedSkin();
		if(t == null) {
			if(entity.getSkinDatas().layers.length > 0) {
				CharactersApi.skin().getEntityTexture(entity, entity::setCachedSkin);
			}
			return DEFAULT_SKIN;
		}
		return t;
	}
}
