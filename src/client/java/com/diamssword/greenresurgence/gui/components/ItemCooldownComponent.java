package com.diamssword.greenresurgence.gui.components;

import io.wispforest.owo.ui.component.ItemComponent;
import io.wispforest.owo.ui.core.OwoUIDrawContext;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class ItemCooldownComponent extends ItemComponent {

    private float cooldown =0f;
    public ItemCooldownComponent(ItemStack stack) {
        super(stack);
    }

    public float getCooldown() {
        return cooldown;
    }

    public void setCooldown(float cooldown) {
        this.cooldown = cooldown;
    }

    @Override
    public void draw(OwoUIDrawContext context, int mouseX, int mouseY, float partialTicks, float delta) {
        super.draw(context, mouseX, mouseY, partialTicks, delta);
        if (cooldown > 0.0F) {
            int k = y + Mth.floor(16.0F * (1.0F - cooldown));
            int l = k + Mth.ceil(16.0F * cooldown);
            context.fill(RenderType.guiOverlay(), x, k, x + 16, l, Integer.MAX_VALUE);
        }
    }



}
