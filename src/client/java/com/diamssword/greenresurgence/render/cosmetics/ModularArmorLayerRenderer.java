package com.diamssword.greenresurgence.render.cosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.GeckoLibException;
import software.bernie.geckolib.animatable.client.RenderProvider;

public class ModularArmorLayerRenderer implements ArmorRenderer {
	private final ResourceLocation texture;

	public ModularArmorLayerRenderer(ResourceLocation texture) {
		this.texture = texture;
	}

	@Override
	public void render(PoseStack matrices, MultiBufferSource vertexConsumers, ItemStack stack, LivingEntity entity, EquipmentSlot slot, int light, HumanoidModel<LivingEntity> model) {

		var model1 = RenderProvider.of(stack).getGenericArmorModel(entity, stack, slot, model);
		try {
			if(model1 != null) {
				ArmorRenderer.renderPart(matrices, vertexConsumers, light, stack, model1, texture);
			}

		} catch(GeckoLibException ex) {
			ex.printStackTrace();

		}
	}
}