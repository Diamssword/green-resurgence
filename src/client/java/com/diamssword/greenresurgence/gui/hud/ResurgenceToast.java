package com.diamssword.greenresurgence.gui.hud;

import com.diamssword.characters.api.CharactersApi;
import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.gui.components.ClothButtonComponent;
import com.diamssword.greenresurgence.network.NotificationPackets;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class ResurgenceToast implements Toast {

	ResourceLocation TEXTURE = GreenResurgence.asRessource("textures/gui/toasts.png");
	public final NotificationPackets.Size size;
	public final int duration;
	public final Component title;
	public final Component desc;
	public final NotificationPackets.Renderer renderer;
	public final String renderID;
	public final @Nullable CompoundTag renderExtra;

	public ResurgenceToast(NotificationPackets.Size size, float durationInSec, Component title, Component desc, NotificationPackets.Renderer renderer, String renderID, @Nullable CompoundTag renderExtra) {
		this.size = size;
		this.duration = (int) (durationInSec * 1000);
		this.title = title;
		this.desc = desc;
		this.renderer = renderer;
		this.renderID = renderID;
		this.renderExtra = renderExtra;
	}

	@Override
	public Visibility render(GuiGraphics context, ToastComponent manager, long startTime) {
		int i = this.width();
		int j = this.height();
		this.drawPart(context, i, 0, 0, 28);
		if(j > 32) {
			for(int m = 28; m < j - 4; m += 16) {
				this.drawPart(context, i, 4, m, 16);
			}
		}
		this.drawPart(context, i, 32 - 4, j - 4, 4);
		switch(renderer) {
			case Item -> {
				var it = new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(renderID)));
				if(renderExtra != null)
					it.setTag(renderExtra);
				context.renderFakeItem(it, 8, 8);
			}
			case Cloth -> {
				var cloth = CharactersApi.clothing().getCloth(new ResourceLocation(renderID));

				cloth.ifPresent(value -> {
					float scale = value.layer().getDisplayMode() != 0 ? (value.layer().getDisplayMode() == 2 ? 30 : 28) : 12;
					float off = value.layer().getDisplayMode() != 0 ? (value.layer().getDisplayMode() == 2 ? -30 : 12) : 0;
					ClothButtonComponent.drawClothing(context, 8, 2, 16, height(), scale, off, value, startTime * 0.1f);
				});
			}
			case None -> {}
		}
		drawText(context, manager, startTime);

		return startTime >= duration * manager.getNotificationDisplayTimeMultiplier() ? Toast.Visibility.HIDE : Toast.Visibility.SHOW;
	}

	public void renderItem(GuiGraphics context) {


	}

	public void drawText(GuiGraphics context, ToastComponent manager, long startTime) {
		boolean small = manager.getMinecraft().font.width(desc) >= 125;
		if(small)
			context.scale(0.65f, 0.65f, 0.65f);
		int i1 = 16776960;
		if(!small) {
			context.drawString(manager.getMinecraft().font, title, 30, 7, i1 | 0xFF000000, false);
			context.drawString(manager.getMinecraft().font, desc, 30, (height() / 2) + 2, -1, false);
		} else {
			float fH = (manager.getMinecraft().font.lineHeight * 0.65f);
			List<FormattedCharSequence> list = manager.getMinecraft().font.split(desc, 190);
			var max = (height() - (7 + fH)) / fH;
			if(list.size() <= max) {
				context.drawString(manager.getMinecraft().font, title, 46, 7, i1 | 0xFF000000, false);
				int start = (int) (12 + fH);
				for(FormattedCharSequence orderedText : list) {
					context.drawString(manager.getMinecraft().font, orderedText, 46, start, -1, false);
					start += (int) (fH + 4);
				}

			} else {
				int start = 6;
				if(startTime < 1000L) {
					start = (int) (12 + fH);
					int k = Mth.floor(Mth.clamp((float) (1000L - startTime) / 300.0F, 0.0F, 1.0F) * 255.0F) << 24 | 67108864;
					context.drawString(manager.getMinecraft().font, title, 46, 7, i1 | k, false);
				}
				for(FormattedCharSequence orderedText : list) {
					if(start >= (height() / 0.65f) - fH - 4) {
						context.drawString(manager.getMinecraft().font, "...", (int) ((width() - 8) / 0.65f), start - (int) (fH + 4), -1, false);
						break;
					}
					context.drawString(manager.getMinecraft().font, orderedText, 46, start, -1, false);
					start += (int) (fH + 4);

				}

			}
		}
	}

	private void drawPart(GuiGraphics context, int width, int textureV, int y, int height) {
		int i = textureV == 0 ? 20 : 5;
		int j = Math.min(60, width - i);
		context.blit(TEXTURE, 0, y, 0, textureV, i, height);

		for(int k = i; k < width - j; k += 64) {
			context.blit(TEXTURE, k, y, 32, textureV, Math.min(64, width - k - j), height);
		}

		context.blit(TEXTURE, width - j, y, 160 - j, textureV, j, height);
	}

	@Override
	public Object getToken() {
		return Toast.super.getToken();
	}

	@Override
	public int height() {
		return switch(size) {
			case Normal -> 32;
			case Double -> 64;
		};
	}

}
