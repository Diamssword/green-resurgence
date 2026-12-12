package com.diamssword.greenresurgence.gui.hud;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.gui.animation.ItemAnimator;
import com.mojang.blaze3d.platform.InputConstants;
import io.wispforest.owo.ui.event.WindowResizeCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

public class CustomHud {
	private static HudGui instance;

	public static void init() {
		HudRenderCallback.EVENT.register(CustomHud::renderCustomHud);
		HudRenderCallback.EVENT.register(ContainerIconHud::render);
		// Registered last so item animations draw on top of every HUD component.
		HudRenderCallback.EVENT.register(ItemAnimator::render);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ItemAnimator.clear());

		final boolean[] deb = {false};
		if(FabricLoader.getInstance().isDevelopmentEnvironment()) {
			var debug = KeyBindingHelper.registerKeyBinding(new KeyMapping("key." + GreenResurgence.ID + ".debug_hud", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_I, "category." + GreenResurgence.ID + ".debug"));
			var reload = KeyBindingHelper.registerKeyBinding(new KeyMapping("key." + GreenResurgence.ID + ".reload_hud", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "category." + GreenResurgence.ID + ".debug"));
			ClientTickEvents.END_CLIENT_TICK.register(client -> {
				if(instance != null) {
					if(debug.isDown()) {
						deb[0] = !deb[0];
						instance.debug(deb[0]);
					}
					if(reload.isDown()) {
						instance = new HudGui();
						instance.added();
						var mc = Minecraft.getInstance();
						instance.init(mc, mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
					}
				}
			});
		}
		WindowResizeCallback.EVENT.register((l, d) -> {
			onResize(l, d.getGuiScaledWidth(), d.getGuiScaledHeight());
		});
		ClientTickEvents.START_CLIENT_TICK.register(client -> {
			if(instance != null && client.level != null) {
				Screen.wrapScreenError(() -> instance.tick(), "Ticking screen", instance.getClass().getCanonicalName());
			}
		});
	}

	public static void reload() {
		instance = new HudGui();
		instance.added();
		var mc = Minecraft.getInstance();
		instance.init(mc, mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
	}

	public static void onResize(Minecraft cl, int w, int h) {
		if(instance != null)
			instance.resize(cl, w, h);

	}

	public static void addItemToList(ItemStack stack) {
		if(instance != null && instance.itemList != null)
			instance.itemList.addItem(stack);

	}

	/**
	 * Center of the slot the next collected-item row will use, in GUI-scaled screen coordinates.
	 * Handy as the destination of an animation that flies an item into the collected list.
	 */
	public static @Nullable Vec2 collectedItemsAnchor() {
		if(instance == null || instance.itemList == null)
			return null;
		return new Vec2(instance.itemList.iconAnchorX(), instance.itemList.iconAnchorY());
	}

	private static void renderCustomHud(GuiGraphics context, float tickDelta) {

		if(instance == null) {
			instance = new HudGui();
			instance.added();
			var mc = Minecraft.getInstance();
			context.push().translate(0, 0, 100);
			instance.init(mc, mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
			context.pop();
		}
		context.push();
		context.pose().translate(0.0F, 0.0F, 100.0F); //prevent chat form hiding components
		instance.renderWithTooltip(context, 0, 0, tickDelta);
		context.pop();
	}
}
