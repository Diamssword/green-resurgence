package com.diamssword.greenresurgence.gui.character_sheet;

import com.diamssword.characters.api.CharactersApi;
import com.diamssword.characters.api.http.SkinLayerValue;
import com.diamssword.characters.api.skin.BodyLayerInfo;
import com.diamssword.greenresurgence.render.cosmetics.ClothingModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

public class BodyPartLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
	private final RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> ctx;
	private final BodyLayerInfo layer;
	public final boolean altTexture;
	private final int index;
	public ResourceLocation texture;
	private final ClothingModel<AbstractClientPlayer> model;

	public BodyPartLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> context, BodyLayerInfo layer, boolean altTexture, boolean thinArm, int index) {
		super(context);
		this.ctx = context;
		this.altTexture = altTexture;
		this.layer = layer;
		this.index = index;
		int scale = (int) (layer.size() * 1000f);
		model = new ClothingModel<>(thinArm, altTexture ? scale + 1 : scale, altTexture);
	}

	public void setPart(SkinLayerValue part) {
		texture = CharactersApi.bodyParts().loadSkinLayerAsTexture(part, this.index);
	}

	@Override
	public void render(PoseStack matrices, MultiBufferSource vertexConsumers, int light, AbstractClientPlayer entity, float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
		if(texture != null) {
			ctx.getModel().copyPropertiesTo(model);
			model.prepareMobModel(entity, limbAngle, limbDistance, tickDelta);
			model.renderToBuffer(matrices, vertexConsumers.getBuffer(model.renderType(texture)), light, LivingEntityRenderer.getOverlayCoords(entity, 0), 1, 1, 1, 1);
		}
	}

}