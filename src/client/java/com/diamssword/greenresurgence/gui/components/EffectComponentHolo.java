package com.diamssword.greenresurgence.gui.components;

import com.diamssword.greenresurgence.gui.components.panels.HoloPanels;
import com.mojang.blaze3d.systems.RenderSystem;
import io.wispforest.owo.ui.base.BaseComponent;
import io.wispforest.owo.ui.core.OwoUIDrawContext;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MobEffectTextureManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;

public class EffectComponentHolo extends BaseComponent {
	public MobEffectInstance effect;
//	public HoloRenders.RenderSurface surface = HoloRenders.crtLines(1, HoloPanels.getCurrentStyle().getBackgroundAlpha()).and(HoloRenders.outline());

	public EffectComponentHolo(MobEffectInstance effect) {
		super();
		refreshEffect(effect);
	}

	public void refreshEffect(MobEffectInstance effect) {
		this.effect = effect;
		this.tooltip = Arrays.asList(ClientTooltipComponent.create(getStatusEffectDescription(effect).getVisualOrderText()), ClientTooltipComponent.create(MobEffectUtil.formatDuration(effect, 1).getVisualOrderText()));
	}

	@Override
	public void draw(OwoUIDrawContext context, int mouseX, int mouseY, float partialTicks, float delta) {
		RenderSystem.enableDepthTest();

		var matrices = context.pose();
		matrices.pushPose();
		var fading = effect.endsWithin(120);
		float alpha = 1f;
		if(fading) {
			RenderSystem.enableBlend();

			float time = Minecraft.getInstance().level.getGameTime() % 40;
			alpha = 0.7f + (float) Math.sin(time / 40f * Math.PI * 2) * 0.3f;

			RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, alpha);
		}
		//surface.draw(context, this.x(), this.y(), this.width(), this.height());
		var style = HoloPanels.getCurrentStyle();
		context.drawRectOutline(this.x(), this.y(), this.width(), this.height(), effect.isAmbient() ? style.getHightlightColor().border() : style.getMainColor().border());
		context.fill(this.x() + 1, this.y() + 1, this.x() + this.width() - 1, this.y() + this.height() - 1, style.getSecondaryColor().background());

		matrices.translate(x, y, 0);
		//matrices.scale(this.width / (float) this.regionWidth, this.height / (float) this.regionHeight, 0);

		var client = Minecraft.getInstance();
		MobEffectTextureManager statusEffectSpriteManager = client.getMobEffectTextures();
		MobEffect statusEffect = effect.getEffect();
		TextureAtlasSprite sprite = statusEffectSpriteManager.get(statusEffect);
		int margin = (int) Math.ceil(width() * 0.1f);

		context.blit(margin, margin, 0, width() - (margin * 2), width() - (margin * 2), sprite, 1, 1, 1, alpha);

		matrices.popPose();
		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1f);
		RenderSystem.disableBlend();


	}

	private Component getStatusEffectDescription(MobEffectInstance statusEffect) {
		MutableComponent mutableText = statusEffect.getEffect().getDisplayName().copy();
		if(statusEffect.getAmplifier() >= 1 && statusEffect.getAmplifier() <= 9) {
			mutableText.append(CommonComponents.SPACE).append(Component.translatable("enchantment.level." + (statusEffect.getAmplifier() + 1)));
		}

		return mutableText;
	}

}
