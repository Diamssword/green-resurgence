package com.diamssword.greenresurgence.gui.playerContainers.survivalInventory;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.containers.player.HoloPanelConfig;
import com.diamssword.greenresurgence.gui.components.AdaptiveLabelComponent;
import com.diamssword.greenresurgence.gui.components.FreeRowGridLayout;
import com.diamssword.greenresurgence.gui.components.RButtonComponent;
import com.diamssword.greenresurgence.gui.components.SubScreenLayout;
import com.diamssword.greenresurgence.gui.components.panels.HoloPanels;
import com.diamssword.greenresurgence.gui.playerContainers.PlayerBasedGui;
import com.diamssword.greenresurgence.gui.playerContainers.survivalInventory.inventoryPanel.*;
import com.google.gson.JsonSyntaxException;
import io.wispforest.owo.ui.component.Components;
import io.wispforest.owo.ui.container.Containers;
import io.wispforest.owo.ui.container.FlowLayout;
import io.wispforest.owo.ui.core.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Pair;
import org.joml.Vector2i;

import java.util.*;
import java.util.function.Consumer;

public class DynamicPanels {
	public static String DEFAULT_PANEL = "stats";
	public static Map<String, SubPanel> subpanels = new HashMap<>();

	static {
		subpanels.put(DEFAULT_PANEL, new CharacterStatsPanel());
		subpanels.put("craft", new PlayerCraftPanel());
		subpanels.put("survival_stats", new SurvivalStatsPanel());
		subpanels.put("emotes", new EmotesPanel());
		subpanels.put("quickaccess", new QuickAccessSubPanel());
		subpanels.put("effects", new PotionEffectPanel());
	}

	PlayerInventoryGui gui;
	private FlowLayout root;
	private int saveIn = -1;
	private boolean editMode = false;
	private int tickCounts = 0;
	private final List<HoloPanelConfig> config = new ArrayList<>();
	private Vector2i lastParentSize;
	private final Map<DraggableResizable<SubScreenLayout>, SubPanel.SubPanelInstance> panels = new HashMap<>();

	public DynamicPanels() {
		try {
			config.addAll(Arrays.asList(com.diamssword.greenresurgence.systems.Components.PLAYER_INVENTORY.get(MinecraftClient.getInstance().player).getHoloPanels()));
			var settings = GreenResurgence.CONFIG.clientOptions.holoSettings;
			lastParentSize = new Vector2i(Math.max(0, settings.lastGuiSizeW()), Math.max(0, settings.lastGuiSizeH()));
		} catch(JsonSyntaxException e) {
			e.printStackTrace();
		}
	}

	private void checkScaling() {
		var odlS = lastParentSize;
		lastParentSize = new Vector2i(root.width(), root.height());
		var settings = GreenResurgence.CONFIG.clientOptions.holoSettings;
		if(odlS != null && odlS.length() > 0 && (odlS.x != lastParentSize.x || odlS.y != lastParentSize.y)) {
			var ls = new ArrayList<HoloPanelConfig>();
			config.forEach(s -> ls.add(s.scaledForNewRatio(odlS, lastParentSize)));
			config.clear();
			config.addAll(ls);
			panels.keySet().forEach(p -> root.removeChild(p));
			init(root, gui);
			settings.lastGuiSizeW(lastParentSize.x);
			settings.lastGuiSizeH(lastParentSize.y);
			GreenResurgence.CONFIG.save();
		} else if(odlS == null || odlS.length() == 0) {
			settings.lastGuiSizeW(lastParentSize.x);
			settings.lastGuiSizeH(lastParentSize.y);
			GreenResurgence.CONFIG.save();
		}
	}

	public void init(FlowLayout rootComponent, PlayerInventoryGui gui) {
		tickCounts = 1;

		activePopup = null;
		this.gui = gui;
		this.root = rootComponent;
		panels.clear();
		config.forEach(cfg -> {
			var created = createComponent(cfg);
			panels.put(created.getLeft(), created.getRight());
			root.child(created.getLeft());
			created.getLeft().editMode(editMode);
			root.onChildMutated(created.getLeft());
		});

	}

	private void save(boolean checkDirty) {
		boolean flg = false;
		if(checkDirty) {
			for(var c : config) {
				if(c.isDirty()) {
					flg = true;
					break;
				}
			}
		} else flg = true;
		if(flg) {
			var pl = com.diamssword.greenresurgence.systems.Components.PLAYER_INVENTORY.get(MinecraftClient.getInstance().player);
			pl.syncHoloPanels(config.toArray(new HoloPanelConfig[0]));

		}
	}

	public void tick() {
		if(tickCounts == 1) {

			checkScaling();
			tickCounts = 2;
		} else if(tickCounts == 2 && config.isEmpty()) {
			setupDefaultPanels();
		}
		panels.values().forEach(SubPanel.SubPanelInstance::panelTick);
		config.forEach(c -> {
			if(c.isDirty()) {
				saveIn = 5;
			}
		});

		if(saveIn > 0)
			saveIn--;
		if(saveIn == 0) {
			saveIn = -1;
			save(false);
		}
	}

	public void onClose() {
		save(true);
	}

	public FlowLayout getControlPanel() {
		var c = Containers.horizontalFlow(Sizing.content(), Sizing.fixed(22));
		c.allowOverflow(true);
		var btPlus = HoloPanels.button(Components.button(Text.literal("+"), b -> {
			newWindowPopup(c);
		})).sizing(Sizing.fixed(22)).tooltip(Text.translatable("gui.green_resurgence.dynamic_panels.add_panel.button"));
		var txtA = Text.translatable("gui.green_resurgence.dynamic_panels.add_panel.edit");
		var txtB = Text.translatable("gui.green_resurgence.dynamic_panels.add_panel.tooltip");

		c.child(HoloPanels.button(Components.button(Text.literal("E"), (b) -> {
			editMode = !editMode;
			editMode(editMode);
			b.tooltip(editMode ? txtB : txtA);
			if(editMode)
				c.child(btPlus);
			else
				c.clearChildren().child(b);

		})).tooltip(editMode ? txtB : txtA).sizing(Sizing.fixed(22)));
		if(editMode)
			c.child(btPlus);
		return c;
	}

	private FlowLayout activePopup;

	public static RButtonComponent makPanelButton(SubPanel panel, Consumer<RButtonComponent> onPress) {
		var b = HoloPanels.button(new RButtonComponent(Text.literal(""), onPress).icon(panel.guiIcon()));
		b.tooltip(panel.guiName()).sizing(Sizing.fixed(20));
		return b;
	}

	private void newWindowPopup(ParentComponent parent) {
		if(activePopup != null) {
			root.removeChild(activePopup);
			activePopup = null;
		} else {
			var h = 24 * Math.max(2, (subpanels.size() / 8) + 1);
			var c = Containers.verticalFlow(Sizing.fixed(24 * Math.min(8, subpanels.size())), Sizing.fixed(h));
			activePopup = c;
			c.padding(Insets.of(2));
			c.zIndex(1000);
			c.child(new AdaptiveLabelComponent(Text.translatable("gui.green_resurgence.dynamic_panels.add_panel")).horizontalSizing(Sizing.fill(100)).margins(Insets.of(2)));
			var grid = new FreeRowGridLayout(Sizing.fill(100), Sizing.fill(100), Math.min(8, subpanels.size()));
			subpanels.forEach((k, v) -> {
				grid.child(makPanelButton(v, (b) -> {
					root.removeChild(c);
					activePopup = null;
					createWindow(parent.x(), parent.y() - v.preferredHeight(), v.preferredWidth(), v.preferredHeight(), k);
				}));
			});
			c.positioning(Positioning.absolute(parent.width(), parent.y() - root.y() - h));
			c.child(grid).surface(HoloPanels.panel(true, true).and(HoloPanels.outline()));
			root.child(c);
		}
	}

	/**
	 * instantiate window from an existing config.
	 * the config object is not added to the config list
	 *
	 */
	public void instantiateWindow(HoloPanelConfig config) {
		if(this.root != null) {
			var c = createComponent(config);
			c.getLeft().editMode(editMode);
			root.child(c.getLeft());
			root.onChildMutated(c.getLeft());
			panels.put(c.getLeft(), c.getRight());
		}
	}

	/**
	 * Create a new window and config and add it to the list
	 *
	 * @param x      initial position x of the window
	 * @param y      initial position x of the window
	 * @param width  initial width of the window
	 * @param height initial height of the window
	 * @param panel  initial panel id of the window
	 */
	public Pair<DraggableResizable<SubScreenLayout>, SubPanel.SubPanelInstance> createWindow(int x, int y, int width, int height, String panel) {
		if(this.root != null) {
			var cfg = new HoloPanelConfig(x, y, width, height, panel);
			config.add(cfg);
			saveIn = 10;
			var c = createComponent(cfg);
			c.getLeft().editMode(editMode);
			root.child(c.getLeft());
			root.onChildMutated(c.getLeft());
			panels.put(c.getLeft(), c.getRight());
			return c;
		}
		return null;
	}

	public void editMode(boolean edit) {
		panels.keySet().forEach(p -> p.editMode(edit));

	}

	protected Pair<DraggableResizable<SubScreenLayout>, SubPanel.SubPanelInstance> createComponent(HoloPanelConfig config) {
		var subscreen = buildPanel(Optional.empty(), config, gui);

		var d = new DraggableResizable<>(Sizing.fixed(config.getWidth()), Sizing.fixed(config.getHeight()), subscreen.getLeft());
		d.minSize(Math.max(24, subscreen.getRight().minWidth()), Math.max(24, subscreen.getRight().minHeight()));
		d.positioning(Positioning.absolute(config.getX(), config.getY()));

		d.addListener((c, a, x, y) -> {
			if(a == DraggableResizable.Action.RIGHT_CLICK) {
				panels.get(c).handleEditRightClick(x, y, c.child(), this::recreateWindow, config, false);

			} else if(a == DraggableResizable.Action.DELETE) {
				panels.remove(c);
				this.config.remove(config);
				saveIn = 5;
				root.removeChild(c);
			}
		});
		d.dragObservable.observe(c -> {
			config.onChange(c.x, c.y, c.z, c.w);
		});
		return new Pair<>(d, subscreen.getRight());

	}

	/**
	 * remove a panel form the root and the panel list then re-instentiate a window with the config
	 * does not remove the config from the list
	 */
	public void recreateWindow(SubScreenLayout subscreen, HoloPanelConfig config) {
		if(subscreen.hasParent()) {
			panels.remove(subscreen.parent());
			root.removeChild(subscreen.parent());
			instantiateWindow(config);
		}
	}

	public static Pair<SubScreenLayout, SubPanel.SubPanelInstance> buildPanel(Optional<SubScreenLayout> layout, HoloPanelConfig config, PlayerBasedGui<?> gui) {
		var pn = subpanels.get(config.getPanel() == null ? DEFAULT_PANEL : config.getPanel());
		if(pn == null)
			pn = subpanels.get(DEFAULT_PANEL);
		var inst = pn.instantiate();
		var sets = inst.getSettings();
		if(sets != null) {
			sets.decode(config);
		}
		SubPanel finalPn = pn;


		SubScreenLayout s = new SubScreenLayout(Sizing.fill(100), Sizing.fill(100), FlowLayout.Algorithm.VERTICAL, finalPn.guiLocation()) {
			@Override
			public void inflate(Size space) {
				super.inflate(space);
				if(this.getRoot() != null)
					inst.onResize(this.getRoot(), gui);
			}
		};
		if(layout.isPresent()) {
			s = layout.get();
			s.setLayout(finalPn.guiLocation());
		}
		//s.zIndex(300);
		if(s.getRoot() != null)
			inst.build(s.getRoot(), gui);

		return new Pair<>(s, inst);

	}

	private void setupDefaultPanels() {
		var mg = root.childById(FlowLayout.class, "maingrid");
		if(mg != null) {
			var y = 20;
			var h = root.height() - 50;
			if(root.height() - 80 > 250) {
				y = (root.height() / 2) - 125;
				h = 250;
			}
			var c = createWindow(5, y, Math.min(150, mg.x() - 40), h, "quickaccess");
			var tag = new NbtCompound();
			tag.putString("p", "stats");
			c.getRight().getSettings().encode(tag);


		}


		var sub = root.childById(SubScreenLayout.class, "subcontainer");
		if(sub != null) {
			createWindow(sub.x(), Math.max(5, (sub.height() / 2) - 70), 100, 45, "survival_stats");
			createWindow(sub.x(), Math.max(5, (sub.height() / 2) - 20), 100, 100, "emotes");
		}
		int c = root.width() / 3;
		createWindow(root.width() - (c + 5), 5, c, 50, "effects");
		this.save(false);
	}
}
