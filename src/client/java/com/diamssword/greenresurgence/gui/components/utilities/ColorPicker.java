package com.diamssword.greenresurgence.gui.components.utilities;

import com.diamssword.greenresurgence.utils.ColorUtils;
import io.wispforest.owo.ui.component.ColorPickerComponent;
import io.wispforest.owo.ui.component.Components;
import io.wispforest.owo.ui.component.SlimSliderComponent;
import io.wispforest.owo.ui.component.TextBoxComponent;
import io.wispforest.owo.ui.container.Containers;
import io.wispforest.owo.ui.container.FlowLayout;
import io.wispforest.owo.ui.core.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;

public class ColorPicker {
	private final FlowLayout parent;
	private List<Consumer<Color>> changeListener = new ArrayList<>();
	private List<Consumer<Color>> closeListener = new ArrayList<>();
	private boolean isOpen = false;
	private Color color = new Color(1, 1, 1, 1);
	private final boolean alpha;

	public ColorPicker(FlowLayout panel, boolean alpha) {
		this.parent = panel;
		this.alpha = alpha;
	}

	public ColorPicker onChange(Consumer<Color> onColorChange) {
		this.changeListener.add(onColorChange);
		return this;
	}

	public ColorPicker onClose(Consumer<Color> onClose) {
		this.closeListener.add(onClose);
		return this;
	}

	public void setColor(int color) {
		this.color = Color.ofArgb(color);

	}

	public void open(Component title, int x, int y) {
		if(!isOpen) {
			var inset = 2;
			isOpen = true;
			var w = parent.width() - (parent.padding().get().horizontal() + (inset * 2));
			var h = parent.height() - (parent.padding().get().horizontal() + (inset * 2));
			var sqS = Math.min(w - 10, h + 14 - 23);
			var w1 = Math.max(76 + (inset * 2), sqS + (alpha ? 10 : 0) + (inset * 2));
			var main = Containers.verticalFlow(Sizing.fixed(w1), Sizing.fixed(sqS - 14 + 23 + (inset * 2)));
			var mid = Containers.horizontalFlow(Sizing.content(), Sizing.content());
			var bot = Containers.horizontalFlow(Sizing.content(), Sizing.content());
			main.child(Components.label(title).horizontalSizing(Sizing.fill(200)));
			main.child(mid).child(bot).surface(Surface.DARK_PANEL).padding(Insets.of(inset));

			var picker = new ColorPickerComponent();
			picker.selectedColor(this.color);
			var slider = Components.slimSlider(SlimSliderComponent.Axis.VERTICAL);
			mid.child(picker.selectorPadding(4).selectorWidth(10).sizing(Sizing.fixed(sqS), Sizing.fixed(sqS - 14)));
			if(alpha)
				mid.child(slider.verticalSizing(Sizing.fixed(sqS - 14)));
			if(alpha)
				slider.value(1 - this.color.alpha());
			else
				slider.value(0);
			slider.tooltipSupplier((v) -> {
				var alpha = (int) ((1f - v) * 255f);
				return Component.literal("Alpha:" + alpha);
			});
			main.child(Components.button(Component.literal("x"), (b) -> {
				parent.removeChild(main);
				isOpen = false;
				this.closeListener.forEach(c -> c.accept(this.color));
			}).positioning(Positioning.relative(100, 0)).sizing(Sizing.fixed(10)));
			var colorfield = makeColorField();
			bot.child(colorfield);
			main.positioning(Positioning.absolute(x, y)).zIndex(100);
			var colorP = Containers.verticalFlow(Sizing.fixed(w1 - (64 + (inset * 2))), Sizing.fixed(14));
			bot.child(colorP.surface(Surface.flat(picker.selectedColor().argb())));
			parent.child(main);
			slider.onChanged().subscribe(s -> {
				var alpha = (int) ((1f - s) * 255f);
				var c = ColorUtils.whithAlpha(this.color.argb(), alpha);
				this.color = Color.ofArgb(c);
				colorP.surface(Surface.flat(c));
				var cP = colorfield.getCursorPosition();
				colorfield.text("#" + String.format("%08X", c));
				colorfield.moveCursor(cP);
				this.changeListener.forEach(c1 -> c1.accept(this.color));
			});
			picker.onChanged().subscribe(c -> {
				colorP.surface(Surface.flat(c.argb()));
				this.color = Color.ofArgb(ColorUtils.whithAlpha(c.argb(), (int) (this.color.alpha() * 255f)));
				var c1 = this.color.argb();
				colorP.surface(Surface.flat(c1));
				var cP = colorfield.getCursorPosition();
				colorfield.text("#" + String.format("%08X", c1));
				colorfield.moveCursor(cP);
				this.changeListener.forEach(co -> co.accept(this.color));
			});
			colorfield.text("#" + String.format("%08X", this.color.argb()));
			colorfield.onChanged().subscribe(t -> {
				t = t.replaceFirst("#", "");
				try {
					if(t.length() >= 8) {

						var c = Color.ofArgb((int) Long.parseLong(t, 16));
						if(c.argb() != this.color.argb()) {
							this.color = c;
							picker.selectedColor(c);
							if(alpha)
								slider.value(1 - c.alpha());
						}
					}

				} catch(NumberFormatException e) {}
			});
		}
	}

	private TextBoxComponent makeColorField() {
		var field = Components.textBox(Sizing.fixed(62));
		field.setFilter(p -> p.matches("^#?[0-9a-fA-F]{0,8}$"));
		field.verticalSizing(Sizing.fixed(12));
		return field;
	}
}
