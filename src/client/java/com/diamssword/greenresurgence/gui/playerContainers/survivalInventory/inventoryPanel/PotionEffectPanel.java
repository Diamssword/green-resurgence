package com.diamssword.greenresurgence.gui.playerContainers.survivalInventory.inventoryPanel;

import com.diamssword.greenresurgence.containers.player.HoloPanelConfig;
import com.diamssword.greenresurgence.gui.components.EffectComponentHolo;
import com.diamssword.greenresurgence.gui.components.FreeRowGridLayout;
import com.diamssword.greenresurgence.gui.components.SubScreenLayout;
import com.diamssword.greenresurgence.gui.components.panels.HoloPanels;
import com.diamssword.greenresurgence.gui.playerContainers.PlayerBasedGui;
import io.wispforest.owo.ui.component.Components;
import io.wispforest.owo.ui.container.FlowLayout;
import io.wispforest.owo.ui.core.HorizontalAlignment;
import io.wispforest.owo.ui.core.Insets;
import io.wispforest.owo.ui.core.Sizing;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

public class PotionEffectPanel extends InstancedSubPanel {


	public PotionEffectPanel() {
		super("effects", "gui/subpanel/effects", "survival/subpanel/effects_panel", Instance::new);
	}

	@Override
	public int preferredWidth() {
		return 100;
	}

	@Override
	public int preferredHeight() {
		return 50;
	}

	private static class Settings implements SubPanelSettings {
		private boolean leftSided = false;
		private boolean small = false;
		private int mode = 0;
		HoloPanelConfig config;

		public void save() {
			encode(config.getOrCreateSettings());
			config.markDirty();
		}

		@Override
		public void decode(HoloPanelConfig config) {
			this.config = config;
			var setings = config.getSettings();
			if(setings != null) {
				this.leftSided = setings.getBoolean("left");
				this.small = setings.getBoolean("small");
				this.mode = setings.getInt("mode");
			}
		}

		@Override
		public void mount(double mouseX, double mouseY, SubScreenLayout scr, BiConsumer<SubScreenLayout, HoloPanelConfig> recreateFn, HoloPanelConfig config, boolean hasParent) {
			var g = SubPanelSettings.basePanel(scr, recreateFn, config, hasParent);
			g.setColumns(3);
			var b = Components.button(Text.translatable("gui.green_resurgence.subpanels.potionEffects.left." + leftSided), (d -> {
				leftSided = !leftSided;
				save();
				d.setMessage(Text.translatable("gui.green_resurgence.subpanels.potionEffects.left." + leftSided));
			})).renderer(HoloPanels.button());
			g.child(b);
			var b2 = Components.button(Text.translatable("gui.green_resurgence.subpanels.potionEffects.small." + small), (d -> {
				small = !small;
				save();
				d.setMessage(Text.translatable("gui.green_resurgence.subpanels.potionEffects.small." + small));
			})).renderer(HoloPanels.button());
			g.child(b2);
			var b1 = Components.button(Text.translatable("gui.green_resurgence.subpanels.potionEffects.mode." + mode), (d -> {
				mode++;
				if(mode > 2)
					mode = 0;
				save();
				d.setMessage(Text.translatable("gui.green_resurgence.subpanels.potionEffects.mode." + mode));
			})).renderer(HoloPanels.button());
			g.child(b1);
		}

		@Override
		public NbtCompound encode(NbtCompound encode) {
			encode.putInt("mode", mode);
			encode.putBoolean("left", leftSided);
			encode.putBoolean("small", small);
			return encode;
		}
	}

	public static class Instance implements SubPanelInstance {
		Settings settings = new Settings();
		private FreeRowGridLayout gridBonus;
		private FreeRowGridLayout gridMalus;
		private final Map<StatusEffect, EffectComponentHolo> activeBonus = new HashMap<>();
		private final Map<StatusEffect, EffectComponentHolo> activeMalus = new HashMap<>();

		private boolean displayOnly = false;

		public Instance displayOnly() {
			this.displayOnly = true;
			return this;
		}

		@Override
		public int minWidth() {
			return settings.small ? 12 : 24;
		}

		@Override
		public int minHeight() {
			var d = settings.small ? 12 : 24;
			return d * (settings.mode == 0 ? 2 : 1);
		}

		@Override
		public void onResize(FlowLayout root, PlayerBasedGui<?> gui) {
			var w = root.width();
			var cols = Math.floor(w / (settings.small ? 12f : 24f));
			if(gridMalus != null)
				gridMalus.setColumns((int) cols);
			if(gridBonus != null)
				gridBonus.setColumns((int) cols);
			drawStatusEffect();
		}

		@Override
		public @Nullable SubPanelSettings getSettings() {
			return settings;
		}

		public void build(FlowLayout root) {
			this.build(root, null);
		}

		@Override
		public void build(FlowLayout rootComponent, PlayerBasedGui<?> gui) {

			gridBonus = rootComponent.childById(FreeRowGridLayout.class, "bonusLayout");
			gridMalus = rootComponent.childById(FreeRowGridLayout.class, "malusLayout");
			var effectsPanel = rootComponent.childById(FlowLayout.class, "effectsPanel");
			if(effectsPanel != null)
				effectsPanel.horizontalAlignment(settings.leftSided ? HorizontalAlignment.LEFT : HorizontalAlignment.RIGHT);
			//gridMalus.parent().horizontalAlignment(settings.leftSided? HorizontalAlignment.LEFT:HorizontalAlignment.RIGHT)
		}

		@Override
		public void panelTick() {
			drawStatusEffect();
		}

		private void drawStatusEffect() {
			var player = MinecraftClient.getInstance().player;
			if(gridBonus != null && gridMalus != null && player != null) {
				Collection<StatusEffectInstance> collection = player.getStatusEffects();
				if(settings.mode < 2)
					drawEffects(collection.stream().filter(v -> v.getEffectType().isBeneficial()).collect(Collectors.toList()), gridBonus, activeBonus);
				if(settings.mode != 1)
					drawEffects(collection.stream().filter(v -> !v.getEffectType().isBeneficial()).collect(Collectors.toList()), gridMalus, activeMalus);
			}
		}

		private void drawEffects(Collection<StatusEffectInstance> effects, FreeRowGridLayout grid, Map<StatusEffect, EffectComponentHolo> tracker) {
			var d1 = effects.stream().map(StatusEffectInstance::getEffectType).toList();
			var it = tracker.entrySet().iterator();
			while(it.hasNext()) {
				var a = it.next();
				if(!d1.contains(a.getKey())) {
					a.getValue().remove();
					it.remove();
				}
			}
			for(var eff : effects) {
				var t = tracker.get(eff.getEffectType());
				if(!displayOnly || eff.shouldShowIcon()) {
					if(t == null) {
						var d = new EffectComponentHolo(eff);
						d.sizing(Sizing.fixed(settings.small ? 10 : 22));
						d.margins(Insets.of(1));
						tracker.put(eff.getEffectType(), d);
						grid.child(d);
					} else if(!displayOnly) {
						t.refreshEffect(eff);
					}
				}
				//	grid.removeChild();
			}
			if(grid.children().isEmpty())
				grid.verticalSizing(Sizing.fixed(24));
			else
				grid.verticalSizing(Sizing.content());
		}
	}

}