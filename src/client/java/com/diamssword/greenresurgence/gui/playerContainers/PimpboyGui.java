package com.diamssword.greenresurgence.gui.playerContainers;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.containers.player.HoloStyle;
import com.diamssword.greenresurgence.datagen.LangGenerator;
import com.diamssword.greenresurgence.gui.components.AdaptiveLabelComponent;
import com.diamssword.greenresurgence.gui.components.InventoryComponent;
import com.diamssword.greenresurgence.gui.components.panels.HoloPanels;
import com.diamssword.greenresurgence.gui.hud.CustomHud;
import com.diamssword.greenresurgence.items.cosmetics.HoloStyleEditableFloppy;
import com.diamssword.greenresurgence.items.cosmetics.HoloStyleFloppy;
import com.diamssword.greenresurgence.items.cosmetics.HoloStyles;
import com.diamssword.greenresurgence.items.cosmetics.PimpboyItem;
import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.GuiPackets;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.character.PlayerInventoryData;
import io.wispforest.owo.ui.component.ButtonComponent;
import io.wispforest.owo.ui.component.DiscreteSliderComponent;
import io.wispforest.owo.ui.container.Containers;
import io.wispforest.owo.ui.container.FlowLayout;
import io.wispforest.owo.ui.core.Insets;
import io.wispforest.owo.ui.core.Sizing;
import io.wispforest.owo.ui.core.Surface;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class PimpboyGui extends PlayerBasedGui<PimpboyItem.ScreenHandler> {
	private List<Consumer<HoloStyle>> onChange = new ArrayList<>();
	private HoloStyle savedStyle;
	private HoloStyle currentStyle;
	private int mainAlpha = 0;
	private int secondaryAlpha = 0;
	private PlayerInventoryData playerData;
	private String styleId = "";
	private AdaptiveLabelComponent label;
	private int HudNeedReload = -1;

	public PimpboyGui(PimpboyItem.ScreenHandler handler, Inventory inv, Component title) {
		super(handler, "survival/pimpboy");
		this.subScreenSize = 50;
	}


	@Override
	protected void build(FlowLayout rootComponent) {
		super.build(rootComponent);
		rootComponent.surface(Surface.BLANK);
		this.playerData = Components.PLAYER_INVENTORY.get(Minecraft.getInstance().player);
		this.styleId = playerData.getHoloStyleId();
		label = rootComponent.childById(AdaptiveLabelComponent.class, "currentL");
		if(label != null)
			label.text(Component.translatable("gui.green_resurgence.pimpboy.current", LangGenerator.autoLocalizeString(this.styleId)));

		var pane = rootComponent.childById(FlowLayout.class, "exemplePanel");
		var button = rootComponent.childById(ButtonComponent.class, "styleButton");
		rootComponent.childById(ButtonComponent.class, "alphaBt").onPress(this::validateAlphas);
		if(pane != null)
			makeExemplePanel(pane);
		savedStyle = this.playerData.getHoloStyle();
		currentStyle = savedStyle.copyWith("", 0);
		mainAlpha = currentStyle.getBaseAlphaAlpha();
		secondaryAlpha = currentStyle.getBackgroundAlpha();
		var slidA1 = rootComponent.childById(DiscreteSliderComponent.class, "alphaSlM");
		slidA1.scrollStep(1).value(mainAlpha);
		var slidA2 = rootComponent.childById(DiscreteSliderComponent.class, "alphaSlS");
		slidA2.scrollStep(1).value(secondaryAlpha);
		slidA1.setFromDiscreteValue(mainAlpha).message(s -> Component.literal("Base Alpha:" + s)).onChanged().subscribe(c -> {
			this.mainAlpha = (int) slidA1.discreteValue();
			this.changeAlphas();
		});
		slidA2.setFromDiscreteValue(secondaryAlpha).message(s -> Component.literal("Bg Alpha:" + s)).onChanged().subscribe(c -> {
			this.secondaryAlpha = (int) slidA2.discreteValue();
			this.changeAlphas();
		});
		changeStyle(currentStyle);
		var slotComp = rootComponent.childById(InventoryComponent.class, "pimpboy");
		if(slotComp != null) {
			slotComp.setIcon(0, GreenResurgence.asRessource("textures/gui/slots/indicators/holo_style_floppy.png"));
		}
		button.onPress(this::validateStyle);
		this.handler.onReady(c -> {
			if(c.getInventory("pimpboy").getInventory() instanceof SimpleContainer si) {
				si.addListener(_1 -> {
					button.active(true);
					if(si.getItem(0).getItem() instanceof HoloStyleFloppy fl) {
						var style = fl.getHoloStyle(si.getItem(0));
						changeStyle(style);
						button.setMessage(Component.translatable("gui." + GreenResurgence.ID + ".generic.apply"));
					} else {
						changeStyle(savedStyle);
						button.setMessage(Component.translatable("gui." + GreenResurgence.ID + ".pimpboy.factory"));
					}
				});
			}
		});
	}

	@Override
	protected void handledScreenTick() {
		super.handledScreenTick();
		if(this.HudNeedReload > 0)
			this.HudNeedReload--;
		else if(this.HudNeedReload == 0) {
			CustomHud.reload();
			this.HudNeedReload = -1;
		}
	}

	@Override
	public void onClose() {
		super.onClose();
		if(this.playerData != null)
			this.playerData.setHoloStyle(savedStyle);
		CustomHud.reload();
	}

	private void validateAlphas(ButtonComponent b) {
		var nbt1 = new CompoundTag();
		nbt1.putBoolean("alphas", true);
		nbt1.putInt("main", mainAlpha);
		nbt1.putInt("bg", secondaryAlpha);
		this.savedStyle = this.savedStyle.copyWithAlphas(mainAlpha, secondaryAlpha);
		Channels.MAIN.clientHandle().send(new GuiPackets.ItemStackValue(nbt1));
	}

	private void validateStyle(ButtonComponent b) {
		var st = this.handler.getInventory("pimpboy").getInventory().getItem(0);
		var nbt = st.getTag();
		if(st.getItem() instanceof HoloStyleEditableFloppy edf) {
			savedStyle = edf.getHoloStyle(st);
			this.styleId = "Custom";
		} else if(nbt != null && nbt.contains("style")) {
			this.styleId = nbt.getString("style");
			savedStyle = HoloStyles.get(this.styleId);

		} else {
			savedStyle = HoloStyles.DEFAULT;
			changeStyle(savedStyle.copy());
			this.styleId = "default";
		}
		if(label != null)
			label.text(Component.translatable("gui.green_resurgence.pimpboy.current", LangGenerator.autoLocalizeString(this.styleId)));
		var nbt1 = new CompoundTag();
		nbt1.putBoolean("apply", true);
		Channels.MAIN.clientHandle().send(new GuiPackets.ItemStackValue(nbt1));
		b.setMessage(Component.translatable("gui." + GreenResurgence.ID + ".generic.applied"));
		b.active(false);
	}

	private void changeStyle(HoloStyle style) {
		this.currentStyle = style;
		this.playerData.setHoloStyle(style);
		onChange.forEach(ca -> ca.accept(style));
		CustomHud.reload();
	}

	private void changeAlphas() {
		currentStyle = currentStyle.copyWithAlphas(this.mainAlpha, this.secondaryAlpha);
		this.playerData.setHoloStyle(currentStyle);
		onChange.forEach(c -> c.accept(currentStyle));
		HudNeedReload = 20;
	}

	private void makeExemplePanel(FlowLayout parent) {
		var a = Containers.verticalFlow(Sizing.fill(100), Sizing.fill(100));
		var b = Containers.verticalFlow(Sizing.fill(100), Sizing.fill(50));
		var c = Containers.horizontalFlow(Sizing.fill(100), Sizing.fill(25));
		var d = Containers.horizontalFlow(Sizing.fill(100), Sizing.fill(25));
		var e = Containers.horizontalFlow(Sizing.fill(20), Sizing.fill(100));
		var f = Containers.horizontalFlow(Sizing.fill(20), Sizing.fill(100));
		var bt = HoloPanels.button(io.wispforest.owo.ui.component.Components.button(Component.literal("Another One"), (b1) -> {}));
		var bt1 = HoloPanels.button(io.wispforest.owo.ui.component.Components.button(Component.literal("A Button"), (b1) -> {}));
		parent.child(a.padding(Insets.of(4)));
		var t = io.wispforest.owo.ui.component.Components.label(Component.literal("Exemple Title"));
		var t1 = io.wispforest.owo.ui.component.Components.label(Component.literal("Title 2"));
		b.gap(5).padding(Insets.of(4));
		b.child(t).child(bt1);
		a.child(b).child(c).child(d);
		c.child(e).child(bt.margins(Insets.of(2)));
		d.child(f).child(t1.margins(Insets.of(3)));
		onChange.add((style) -> {
			a.surface(HoloPanels.outline());
			b.surface(HoloPanels.outline().and(HoloPanels.crtLinesPanel(1, HoloPanels.getCurrentStyle().getBackgroundAlpha())));
			c.surface(HoloPanels.panel(true, false));
			d.surface(HoloPanels.panel(false, false));
			e.surface(HoloPanels.panel(true, true));
			f.surface(HoloPanels.panel(false, true));
			t.text(Component.literal("Exemple Title").withStyle(s -> s.withColor(style.getTextColor().solid())));
			t1.text(Component.literal("Highlight Title").withStyle(s -> s.withColor(style.getHightlightColor().solid())));
			HoloPanels.button(bt);
			HoloPanels.button(bt1);
		});
	}

	@Override
	protected void drawBackground(GuiGraphics var1, float var2, int var3, int var4) {

	}
}
