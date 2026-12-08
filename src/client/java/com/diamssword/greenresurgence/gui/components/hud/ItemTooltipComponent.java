package com.diamssword.greenresurgence.gui.components.hud;

import io.wispforest.owo.ui.base.BaseComponent;
import io.wispforest.owo.ui.core.OwoUIDrawContext;
import io.wispforest.owo.ui.core.Sizing;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

public class ItemTooltipComponent extends BaseComponent implements IHideableComponent {

    private int heldItemTooltipFade;
    private ItemStack currentStack= ItemStack.EMPTY;
    private boolean hidden;

    @Override
    public void draw(OwoUIDrawContext context, int mouseX, int mouseY, float partialTicks, float delta) {
        if(hidden)
            return;
        renderHeldItemTooltip(context);
    }
    @Override
    public void hidden(boolean hidden) {
        this.hidden=hidden;
    }

    @Override
    public boolean isHidden() {
        return this.hidden;
    }
    @Override
    protected int determineHorizontalContentSize(Sizing sizing) {
        return super.determineHorizontalContentSize(sizing);
    }

    @Override
    protected int determineVerticalContentSize(Sizing sizing) {
        return Minecraft.getInstance().font.lineHeight+4;
    }

    public void renderHeldItemTooltip(OwoUIDrawContext context) {
        Minecraft client=Minecraft.getInstance();
        client.getProfiler().push("selectedItemName");
        if (this.heldItemTooltipFade > 0 && !this.currentStack.isEmpty()) {
            MutableComponent mutableText = Component.empty().append(this.currentStack.getHoverName()).withStyle(this.currentStack.getRarity().color);
            if (this.currentStack.hasCustomHoverName()) {
                mutableText.withStyle(ChatFormatting.ITALIC);
            }

            int i = client.font.width(mutableText);
            int l = (int)((float)this.heldItemTooltipFade * 256.0F / 10.0F);
            if (l > 255) {
                l = 255;
            }
            var center=this.x+(this.width/2);
            if (l > 0) {
                context.fill(center-(i/2)-2, this.y, center + (i/2) + 2, this.y + client.font.lineHeight + 2, client.options.getBackgroundColor(0));
                context.drawCenteredString(client.font, mutableText, center, this.y+2, 16777215 + (l << 24));
            }
        }

        client.getProfiler().pop();
    }

    public void tick()
    {
        Minecraft client=Minecraft.getInstance();
        if (client.player != null) {
            ItemStack itemStack = client.player.getInventory().getSelected();
            if (itemStack.isEmpty()) {
                heldItemTooltipFade = 0;
            } else if (this.currentStack.isEmpty() || !itemStack.is(this.currentStack.getItem()) || !itemStack.getHoverName().equals(this.currentStack.getHoverName())) {
                this.heldItemTooltipFade = (int)(40.0 * client.options.notificationDisplayTime().get());
            } else if (this.heldItemTooltipFade > 0) {
                this.heldItemTooltipFade--;
            }

            this.currentStack = itemStack;
        }
    }
}
