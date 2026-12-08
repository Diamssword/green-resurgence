package com.diamssword.greenresurgence.items;

import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.Shields;
import net.fabricmc.fabric.impl.client.rendering.ColorProviderRegistryImpl;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;

public class ItemModelOverrideProvider {
	private static final ClampedItemPropertyFunction shield_predicate = (stack, world, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F;
	private static final ClampedItemPropertyFunction activated_predicate = (stack, world, entity, seed) -> stack != null && stack.getOrCreateTag().getBoolean("activated") ? 1.0F : 0.0F;

	public static void init() {
		Shields.specialRenderRegister.forEach(v -> ItemProperties.register(v, new ResourceLocation("blocking"), shield_predicate));
		ItemProperties.register(MItems.FLASHLIGHT, new ResourceLocation("activated"), activated_predicate);
		Shields.specialRenderRegister.clear();
		ColorProviderRegistryImpl.ITEM.register(MItems.CUSTOM_SPAWN_EGG::getColor, MItems.CUSTOM_SPAWN_EGG);
		ColorProviderRegistryImpl.ITEM.register(MItems.HOLO_STYLE_FLOPPY::getColor, MItems.HOLO_STYLE_FLOPPY);

	}
}
