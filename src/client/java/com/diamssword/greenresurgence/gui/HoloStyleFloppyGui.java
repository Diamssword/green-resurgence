package com.diamssword.greenresurgence.gui;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.containers.player.HoloStyle;
import com.diamssword.greenresurgence.gui.components.panels.HoloPanels;
import com.diamssword.greenresurgence.gui.components.utilities.ColorPicker;
import com.diamssword.greenresurgence.gui.hud.CustomHud;
import com.diamssword.greenresurgence.items.cosmetics.HoloStyleEditableFloppy;
import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.GuiPackets;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.character.PlayerInventoryData;
import io.wispforest.owo.ui.base.BaseUIModelScreen;
import io.wispforest.owo.ui.container.Containers;
import io.wispforest.owo.ui.container.FlowLayout;
import io.wispforest.owo.ui.core.Color;
import io.wispforest.owo.ui.core.Insets;
import io.wispforest.owo.ui.core.Sizing;
import io.wispforest.owo.ui.core.Surface;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class HoloStyleFloppyGui extends BaseUIModelScreen<FlowLayout> {
	private List<Consumer<HoloStyle>> onChange = new ArrayList<>();
	private HoloStyle savedStyle;
	private HoloStyle currentStyle;
	private int mainAlpha = 0;
	private int secondaryAlpha = 0;
	private PlayerInventoryData playerData;

	public HoloStyleFloppyGui() {
		super(FlowLayout.class, DataSource.asset(GreenResurgence.asRessource("character/holostyle_floppy")));
	}

	@Override
	protected void build(FlowLayout rootComponent) {
		onChange.clear();
		var player = Minecraft.getInstance().player;
		var stack = player.getItemInHand(InteractionHand.OFF_HAND);
		if(!(stack.getItem() instanceof HoloStyleEditableFloppy)) {
			stack = player.getItemInHand(InteractionHand.MAIN_HAND);
		}

		//var btP = rootComponent.childById(ButtonComponent.class, "pickerPrimary");
		this.playerData = Components.PLAYER_INVENTORY.get(player);
		var panel = rootComponent.childById(FlowLayout.class, "pimpboyPanel");
		panel.child(makeLine(Component.literal("Primary"), panel, HoloStyle.KEY_MAIN));
		panel.child(makeLine(Component.literal("Secondary"), panel, HoloStyle.KEY_SECONDARY));
		panel.child(makeLine(Component.literal("Highlight"), panel, HoloStyle.KEY_HIGHTLIGHT));
		panel.child(makeLine(Component.literal("Text"), panel, HoloStyle.KEY_TEXT));
		makeExemplePanel(rootComponent.childById(FlowLayout.class, "exemple"));
		savedStyle = this.playerData.getHoloStyle();
		currentStyle = savedStyle.copyWith("", 0);
		if(stack.getItem() instanceof HoloStyleEditableFloppy fl) {
			currentStyle = fl.getHoloStyle(stack);//.copyWith("", 0);
		}

		mainAlpha = currentStyle.getBaseAlphaAlpha();
		secondaryAlpha = currentStyle.getBackgroundAlpha();
		var slid1 = io.wispforest.owo.ui.component.Components.discreteSlider(Sizing.fill(100), 0, 255);
		var slid2 = io.wispforest.owo.ui.component.Components.discreteSlider(Sizing.fill(100), 0, 255);
		slid1.setFromDiscreteValue(mainAlpha).message(s -> Component.literal("Base Alpha:" + s)).onChanged().subscribe(c -> {
			this.mainAlpha = (int) slid1.discreteValue();
			this.changeAlphas();
		});
		slid2.setFromDiscreteValue(secondaryAlpha).message(s -> Component.literal("Bg Alpha:" + s)).onChanged().subscribe(c -> {
			this.secondaryAlpha = (int) slid2.discreteValue();
			this.changeAlphas();
		});
		var bt = io.wispforest.owo.ui.component.Components.button(Component.literal("export"), (b) -> Minecraft.getInstance().keyboardHandler.setClipboard(currentStyle.toString())).tooltip(Component.literal("Put this style in your clipboard"));
		var txt = io.wispforest.owo.ui.component.Components.textArea(Sizing.fill(85), Sizing.fixed(18));
		var bt1 = io.wispforest.owo.ui.component.Components.button(Component.literal(">"), b -> {
			this.currentStyle = HoloStyle.fromString(txt.getValue());
			txt.setValue("");
			this.changeAlphas();
		});
		var flow1 = Containers.horizontalFlow(Sizing.fill(100), Sizing.fixed(20));
		flow1.child(txt).child(bt1.sizing(Sizing.fixed(18)));
		panel.child(slid1).child(slid2).child(bt).child(flow1);
		changeColor(HoloStyle.KEY_MAIN, Color.ofArgb(currentStyle.getMainColor().solid()));
		changeColor(HoloStyle.KEY_HIGHTLIGHT, Color.ofArgb(currentStyle.getHightlightColor().solid()));
		changeColor(HoloStyle.KEY_SECONDARY, Color.ofArgb(currentStyle.getSecondaryColor().solid()));
		changeColor(HoloStyle.KEY_TEXT, Color.ofArgb(currentStyle.getTextColor().solid()));
	}

	private void makeExemplePanel(FlowLayout parent) {
		var a = Containers.verticalFlow(Sizing.fill(100), Sizing.fill(100));
		var b = Containers.verticalFlow(Sizing.fill(100), Sizing.fill(50));
		var c = Containers.horizontalFlow(Sizing.fill(100), Sizing.fill(25));
		var d = Containers.horizontalFlow(Sizing.fill(100), Sizing.fill(25));
		var e = Containers.horizontalFlow(Sizing.fill(20), Sizing.fill(100));
		var f = Containers.horizontalFlow(Sizing.fill(20), Sizing.fill(100));
		var bt = HoloPanels.button(io.wispforest.owo.ui.component.Components.button(Component.literal("Click"), (b1) -> {}));
		var bt1 = HoloPanels.button(io.wispforest.owo.ui.component.Components.button(Component.literal("Click"), (b1) -> {}));
		parent.child(a.padding(Insets.of(4)));
		var t = io.wispforest.owo.ui.component.Components.label(Component.literal("Title 1"));
		var t1 = io.wispforest.owo.ui.component.Components.label(Component.literal("Title 2"));
		b.gap(5).padding(Insets.of(4));
		b.child(t).child(bt1);
		a.child(b).child(c).child(d);
		c.child(e).child(bt.margins(Insets.of(5)));
		d.child(f).child(t1.margins(Insets.of(3)));
		onChange.add((style) -> {
			a.surface(HoloPanels.outline());
			b.surface(HoloPanels.outline().and(HoloPanels.crtLinesPanel(1, HoloPanels.getCurrentStyle().getBackgroundAlpha())));
			c.surface(HoloPanels.panel(true, false));
			d.surface(HoloPanels.panel(false, false));
			e.surface(HoloPanels.panel(true, true));
			f.surface(HoloPanels.panel(false, true));
			t.text(Component.literal("Title 1").withStyle(s -> s.withColor(style.getTextColor().solid())));
			t1.text(Component.literal("Title 1").withStyle(s -> s.withColor(style.getHightlightColor().solid())));
			HoloPanels.button(bt);
			HoloPanels.button(bt1);
		});
	}

	@Override
	public void onClose() {
		super.onClose();
		Channels.MAIN.clientHandle().send(new GuiPackets.ItemStackValue(this.currentStyle.toNBT()));
		if(this.playerData != null)
			this.playerData.setHoloStyle(savedStyle);

		CustomHud.reload();
	}

	private FlowLayout makeLine(Component text, FlowLayout parent, String key) {
		var picker = new ColorPicker(parent, false);
		var flow = Containers.horizontalFlow(Sizing.fill(100), Sizing.fixed(20));
		var bt = io.wispforest.owo.ui.component.Components.button(text, b -> {
			picker.open(text, 0, 0);
		});
		flow.child(bt);
		var c1 = Containers.horizontalFlow(Sizing.fixed(20), Sizing.fixed(20));
		var c2 = Containers.horizontalFlow(Sizing.fixed(20), Sizing.fixed(20));
		var c3 = Containers.horizontalFlow(Sizing.fixed(20), Sizing.fixed(20));
		flow.child(c1).child(c2).child(c3);
		onChange.add((style) -> {
			var col = style.getFromKey(key);
			c1.surface(Surface.flat(col.solid()));
			c2.surface(Surface.flat(col.border()));
			c3.surface(Surface.flat(col.background()));
			picker.setColor(col.solid());
		});

		picker.setColor(this.playerData.getHoloStyle().getFromKey(key).solid());
		picker.onChange((color) -> {
			this.changeColor(key, color);
		});

		return flow;
	}

	private void changeColor(String key, Color color) {
		currentStyle = currentStyle.copyWith(key, color.argb());

		this.playerData.setHoloStyle(currentStyle);
		onChange.forEach(c -> c.accept(currentStyle));

		CustomHud.reload();
	}

	private void changeAlphas() {
		currentStyle = currentStyle.copyWithAlphas(this.mainAlpha, this.secondaryAlpha);
		this.playerData.setHoloStyle(currentStyle);
		onChange.forEach(c -> c.accept(currentStyle));

		CustomHud.reload();
	}

	public boolean isPauseScreen() {
		return false;
	}
}