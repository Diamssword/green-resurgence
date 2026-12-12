package com.diamssword.greenresurgence.gui.components.hud;

import io.wispforest.owo.ui.base.BaseComponent;
import io.wispforest.owo.ui.core.Color;
import io.wispforest.owo.ui.core.OwoUIDrawContext;
import io.wispforest.owo.ui.core.Sizing;
import io.wispforest.owo.ui.parsing.UIParsing;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.w3c.dom.Element;

/**
 * Small scrolling feed of collected items. Each row is an item icon followed by {@code count x name}.
 *
 * <p>The feed fills upward from the bottom of the component. New rows are inserted above the
 * existing ones and pop in. Once full, newer rows push older rows down and out. A timed auto-scroll
 * also slides the bottom row out of view even when no new items arrive; rows leaving the bottom are
 * clipped and faded.
 *
 * <p>Rows only ever move toward their slot over a shared duration, so the feed keeps its spacing
 * and rows never cross each other while sliding (which used to draw rows on top of one another when
 * several items were picked up at once). Merging an item refreshes its row in place instead of
 * moving it to the top.
 */
public class CollectedItemsComponent extends BaseComponent implements IHideableComponent {
	private static final int ROW_HEIGHT = 9;
	private static final int ICON_SIZE = 8;
	private static final int ICON_RENDER_SIZE = 16;
	private static final int TEXT_X = ICON_SIZE + 2;
	private static final int TEXT_Y = 2;
	private static final float RENDER_SCALE = 0.5f;
	private static final int DEFAULT_ROWS = 5;
	private static final int MAX_ENTRIES = 64;
	private static final float BASE_SCROLL_SPEED = 60f;
	private static final float POP_SPEED = 7f;
	private static final float MIN_SLIDE_TIME = 0.06f;
	private static final float MAX_SLIDE_TIME = 0.35f;
	private static final float DEFAULT_AUTO_SCROLL_INTERVAL = 6f;

	private final List<Entry> entries = new ArrayList<>();
	private boolean hidden;
	private boolean mergeSameItems = true;
	private boolean rightOriented;
	private float scrollSpeed = BASE_SCROLL_SPEED;
	private float autoScrollInterval = DEFAULT_AUTO_SCROLL_INTERVAL;
	private float timeSinceAutoScroll;
	private int lastHeight = -1;
	private boolean laidOut;
	private int textColor = 0xFFFFFFFF;

	public CollectedItemsComponent() {
	}

	public CollectedItemsComponent addItem(ItemStack stack) {
		return addItem(stack, Math.max(1, stack.getCount()));
	}

	public CollectedItemsComponent addItem(ItemStack stack, int count) {
		if(stack.isEmpty() || count <= 0)
			return this;

		if(mergeSameItems) {
			for(Entry entry : entries) {
				// Rows already sliding out are left alone: merging into one would yank it back
				// up through the rest of the feed.
				if(entry.exiting || !ItemStack.isSameItemSameTags(entry.icon, stack))
					continue;
				entry.count = (int) Math.min(Integer.MAX_VALUE, (long) entry.count + count);
				entry.updateLabel();
				entry.pop = 0f;
				return this;
			}
		}

		Entry entry = new Entry(stack.copy(), count);
		entries.add(0, entry);
		layoutTargets();
		// New rows appear in their slot and pop in; only the existing rows slide.
		entry.y = entry.targetY;
		entry.t = 1f;

		if(entries.size() > MAX_ENTRIES) {
			entries.remove(entries.size() - 1);
			layoutTargets();
		}
		return this;
	}

	public CollectedItemsComponent mergeSameItems(boolean mergeSameItems) {
		this.mergeSameItems = mergeSameItems;
		return this;
	}

	public boolean mergeSameItems() {
		return mergeSameItems;
	}

	public CollectedItemsComponent scrollSpeed(float pixelsPerSecond) {
		this.scrollSpeed = Math.max(1f, pixelsPerSecond);
		return this;
	}

	public float scrollSpeed() {
		return scrollSpeed;
	}

	public CollectedItemsComponent textColor(int argb) {
		this.textColor = argb;
		return this;
	}

	public int textColor() {
		return textColor;
	}

	public CollectedItemsComponent autoScrollInterval(float seconds) {
		this.autoScrollInterval = Math.max(0f, seconds);
		return this;
	}

	public float autoScrollInterval() {
		return autoScrollInterval;
	}

	public CollectedItemsComponent rightOriented(boolean rightOriented) {
		this.rightOriented = rightOriented;
		return this;
	}

	public boolean rightOriented() {
		return rightOriented;
	}

	/**
	 * Center of the icon slot the next row would occupy, in GUI-scaled screen coordinates.
	 */
	public float iconAnchorX() {
		return rightOriented ? this.x + this.width - ICON_SIZE / 2f : this.x + ICON_SIZE / 2f;
	}

	public float iconAnchorY() {
		int rows = Math.min(entries.size() + 1, Math.max(1, this.height / ROW_HEIGHT));
		return this.y + this.height - (rows - 0.5f) * ROW_HEIGHT;
	}

	public void clearItems() {
		entries.clear();
		timeSinceAutoScroll = 0f;
		laidOut = false;
	}

	@Override
	protected int determineHorizontalContentSize(Sizing sizing) {
		int width = 40;
		var font = Minecraft.getInstance().font;
		for(Entry entry : entries)
			width = Math.max(width, TEXT_X + (font.width(entry.label) + 1) / 2 + 2);
		return width;
	}

	@Override
	protected int determineVerticalContentSize(Sizing sizing) {
		return Math.min(Math.max(entries.size(), 1), DEFAULT_ROWS) * ROW_HEIGHT;
	}

	@Override
	public void update(float delta, int mouseX, int mouseY) {
		super.update(delta, mouseX, mouseY);
		if(hidden)
			return;
		if(entries.isEmpty()) {
			timeSinceAutoScroll = 0f;
			return;
		}

		if(height != lastHeight) {
			lastHeight = height;
			layoutTargets();
		}

		float frameTime = Mth.clamp(Minecraft.getInstance().getFrameTimeNs() / 1_000_000_000f, 0f, 0.05f);

		for(Entry entry : entries) {
			entry.pop = Math.min(1f, entry.pop + frameTime * POP_SPEED);
			if(entry.t >= 1f)
				continue;
			entry.t = Math.min(1f, entry.t + frameTime / entry.duration);
			float k = 1f - (1f - entry.t) * (1f - entry.t) * (1f - entry.t);
			entry.y = entry.fromY + (entry.targetY - entry.fromY) * k;
		}

		if(autoScrollInterval > 0f && height > 0) {
			timeSinceAutoScroll += frameTime;
			if(timeSinceAutoScroll >= autoScrollInterval) {
				timeSinceAutoScroll = 0f;
				autoScrollDown();
			}
		}

		// Only drop rows that are out of view *and* heading out; rows sliding back up cross
		// the bottom edge temporarily.
		if(height > 0 && entries.removeIf(entry -> entry.targetY >= height && entry.y >= height))
			layoutTargets();
	}

	@Override
	public void draw(OwoUIDrawContext context, int mouseX, int mouseY, float partialTicks, float delta) {
		if(hidden || entries.isEmpty())
			return;

		var font = Minecraft.getInstance().font;
		context.enableScissor(this.x, this.y, this.x + this.width, this.y + this.height);
		var pose = context.pose();

		for(int index = entries.size() - 1; index >= 0; index--) {
			Entry entry = entries.get(index);
			if(entry.y > this.height || entry.y < -ROW_HEIGHT)
				continue;

			float t = Mth.clamp(entry.pop, 0f, 1f);
			float ease = 1f - (1f - t) * (1f - t) * (1f - t);
			float overshoot = (float) Math.sin(t * Math.PI) * 0.1f;
			float scale = 0.65f + 0.35f * ease + overshoot;
			float bottomFade = Mth.clamp((this.height - entry.y) / ROW_HEIGHT, 0f, 1f);
			int color = withAlpha(textColor, Math.min(ease, bottomFade));
			float rowY = this.y + entry.y;
			int iconX = rightOriented ? this.x + this.width - ICON_SIZE : this.x;
			int textLocalWidth = font.width(entry.label);
			float renderScale = scale * RENDER_SCALE;
			int textX;
			if(rightOriented) {
				int textVisualWidth = Math.max(1, Math.round(textLocalWidth * renderScale));
				textX = Math.max(this.x, iconX - 2 - textVisualWidth);
			} else {
				textX = this.x + TEXT_X;
			}

			pose.pushPose();
			pose.translate(iconX + ICON_SIZE / 2f, rowY + ROW_HEIGHT / 2f, 0f);
			pose.scale(renderScale, renderScale, 1f);
			pose.translate(-ICON_RENDER_SIZE / 2f, -ICON_RENDER_SIZE / 2f, 0f);
			context.renderItem(entry.icon, 0, 0);
			pose.popPose();

			pose.pushPose();
			pose.translate(textX, rowY + TEXT_Y, 0f);
			pose.scale(renderScale, renderScale, 1f);
			context.drawString(font, entry.label, 0, 0, color, true);
			pose.popPose();
		}

		context.disableScissor();
	}

	private void layoutTargets() {
		if(height <= 0)
			return;

		int maxRows = Math.max(1, height / ROW_HEIGHT);
		int visibleCount = 0;
		for(Entry entry : entries) {
			if(!entry.exiting)
				visibleCount++;
		}

		int placed = 0;
		for(Entry entry : entries) {
			float targetY;
			if(entry.exiting) {
				targetY = height + ROW_HEIGHT;
			} else {
				if(visibleCount <= maxRows) {
					// Fill upward from the bottom of the component.
					targetY = height - (visibleCount - placed) * ROW_HEIGHT;
				} else {
					// The feed is full: newest at the top, oldest rows below (and out).
					targetY = placed * ROW_HEIGHT;
				}
				placed++;
			}

			if(laidOut) {
				slideTo(entry, targetY);
			} else {
				// First layout (or after a clear): place rows without animating them in.
				entry.y = targetY;
				entry.targetY = targetY;
				entry.t = 1f;
			}
		}
		laidOut = true;
	}

	/**
	 * Retargets a row. Every row that shifts by the same amount animates over the same duration,
	 * so the feed keeps its row spacing instead of rows overtaking (and drawing over) each other.
	 * A row that is already heading for the same slot keeps its in-flight animation.
	 */
	private void slideTo(Entry entry, float targetY) {
		if(entry.targetY == targetY)
			return;

		entry.fromY = entry.y;
		entry.targetY = targetY;
		float distance = Math.abs(targetY - entry.fromY);
		entry.duration = Mth.clamp(distance / scrollSpeed, MIN_SLIDE_TIME, MAX_SLIDE_TIME);
		entry.t = 0f;
	}

	private void autoScrollDown() {
		if(entries.isEmpty() || height <= 0)
			return;

		for(Entry entry : entries) {
			if(entry.exiting)
				return;
		}

		int visibleRows = Math.max(1, height / ROW_HEIGHT);
		int removeFrom = Math.min(entries.size(), visibleRows) - 1;
		if(removeFrom < 0)
			return;

		// Drop already-hidden older rows, then animate the bottom visible row out.
		if(entries.size() > removeFrom + 1)
			entries.subList(removeFrom + 1, entries.size()).clear();

		entries.get(removeFrom).exiting = true;
		layoutTargets();
	}

	private static int withAlpha(int argb, float alpha) {
		int baseAlpha = (argb >>> 24) & 0xFF;
		int a = Math.round(baseAlpha * Mth.clamp(alpha, 0f, 1f));
		return (a << 24) | (argb & 0xFFFFFF);
	}

	@Override
	public void hidden(boolean hidden) {
		this.hidden = hidden;
	}

	@Override
	public boolean isHidden() {
		return hidden;
	}

	public static CollectedItemsComponent parse(Element element) {
		CollectedItemsComponent component = new CollectedItemsComponent();
		if(element.hasAttribute("merge-same"))
			component.mergeSameItems(UIParsing.parseBool(element.getAttributeNode("merge-same")));
		if(element.hasAttribute("scroll-speed"))
			component.scrollSpeed(UIParsing.parseFloat(element.getAttributeNode("scroll-speed")));
		if(element.hasAttribute("text-color"))
			component.textColor(Color.parse(element.getAttributeNode("text-color")).argb());
		if(element.hasAttribute("right-oriented"))
			component.rightOriented(UIParsing.parseBool(element.getAttributeNode("right-oriented")));
		if(element.hasAttribute("auto-scroll-interval"))
			component.autoScrollInterval(UIParsing.parseFloat(element.getAttributeNode("auto-scroll-interval")));
		return component;
	}

	private static final class Entry {
		private final ItemStack icon;
		private int count;
		private Component label;
		private float y;
		private float fromY;
		private float targetY;
		private float duration = 1f;
		private float t = 1f;
		private float pop;
		private boolean exiting;

		private Entry(ItemStack stack, int count) {
			this.icon = stack;
			this.icon.setCount(1);
			this.count = count;
			updateLabel();
		}

		private void updateLabel() {
			this.label = Component.literal(count + " x ").append(icon.getHoverName());
		}
	}
}
