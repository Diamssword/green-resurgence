package com.diamssword.greenresurgence.gui.components;

import com.diamssword.greenresurgence.gui.components.panels.HoloPanels;
import com.mojang.blaze3d.systems.RenderSystem;
import io.wispforest.owo.ui.base.BaseComponent;
import io.wispforest.owo.ui.core.OwoUIDrawContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.StatusEffectSpriteManager;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

import java.util.Arrays;

public class EffectComponentHolo extends BaseComponent {
	public StatusEffectInstance effect;
//	public HoloRenders.RenderSurface surface = HoloRenders.crtLines(1, HoloPanels.getCurrentStyle().getBackgroundAlpha()).and(HoloRenders.outline());

	public EffectComponentHolo(StatusEffectInstance effect) {
		super();
		refreshEffect(effect);
	}

	public void refreshEffect(StatusEffectInstance effect) {
		this.effect = effect;
		this.tooltip = Arrays.asList(TooltipComponent.of(getStatusEffectDescription(effect).asOrderedText()), TooltipComponent.of(StatusEffectUtil.getDurationText(effect, 1).asOrderedText()));
	}

	@Override
	public void draw(OwoUIDrawContext context, int mouseX, int mouseY, float partialTicks, float delta) {
		RenderSystem.enableDepthTest();

		var matrices = context.getMatrices();
		matrices.push();
		var fading = effect.isDurationBelow(120);
		float alpha = 1f;
		if(fading) {
			RenderSystem.enableBlend();

			float time = MinecraftClient.getInstance().world.getTime() % 40;
			alpha = 0.7f + (float) Math.sin(time / 40f * Math.PI * 2) * 0.3f;

			RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, alpha);
		}
		//surface.draw(context, this.x(), this.y(), this.width(), this.height());
		var style = HoloPanels.getCurrentStyle();
		context.drawRectOutline(this.x(), this.y(), this.width(), this.height(), effect.isAmbient() ? style.getHightlightColor().border() : style.getMainColor().border());
		context.fill(this.x() + 1, this.y() + 1, this.x() + this.width() - 1, this.y() + this.height() - 1, style.getSecondaryColor().background());

		matrices.translate(x, y, 0);
		//matrices.scale(this.width / (float) this.regionWidth, this.height / (float) this.regionHeight, 0);

		var client = MinecraftClient.getInstance();
		StatusEffectSpriteManager statusEffectSpriteManager = client.getStatusEffectSpriteManager();
		StatusEffect statusEffect = effect.getEffectType();
		Sprite sprite = statusEffectSpriteManager.getSprite(statusEffect);
		int margin = (int) Math.ceil(width() * 0.1f);

		context.drawSprite(margin, margin, 0, width() - (margin * 2), width() - (margin * 2), sprite, 1, 1, 1, alpha);

		matrices.pop();
		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1f);
		RenderSystem.disableBlend();


	}

	private Text getStatusEffectDescription(StatusEffectInstance statusEffect) {
		MutableText mutableText = statusEffect.getEffectType().getName().copy();
		if(statusEffect.getAmplifier() >= 1 && statusEffect.getAmplifier() <= 9) {
			mutableText.append(ScreenTexts.SPACE).append(Text.translatable("enchantment.level." + (statusEffect.getAmplifier() + 1)));
		}

		return mutableText;
	}

}
