package com.diamssword.greenresurgence.gui.hud;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.containers.player.CustomPlayerInventory;
import com.diamssword.greenresurgence.gui.components.SubScreenLayout;
import com.diamssword.greenresurgence.gui.components.hud.*;
import com.diamssword.greenresurgence.gui.components.panels.HoloPanels;
import com.diamssword.greenresurgence.gui.playerContainers.survivalInventory.PlayerInventoryGui;
import com.diamssword.greenresurgence.gui.playerContainers.survivalInventory.inventoryPanel.PotionEffectPanel;
import com.diamssword.greenresurgence.systems.Components;
import io.wispforest.owo.ui.base.BaseUIModelScreen;
import io.wispforest.owo.ui.component.LabelComponent;
import io.wispforest.owo.ui.container.FlowLayout;
import io.wispforest.owo.ui.core.Color;
import io.wispforest.owo.ui.core.Component;
import io.wispforest.owo.ui.core.Sizing;
import io.wispforest.owo.ui.core.Surface;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Arm;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.GameMode;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class HudGui extends BaseUIModelScreen<FlowLayout> {
	private FlowLayout root;
	private final List<Runnable> tickers = new ArrayList<>();
	private Surface savedMountSurface;
	private PotionEffectPanel.Instance effectInstance = ((PotionEffectPanel.Instance) new PotionEffectPanel().instantiate()).displayOnly();

	protected HudGui() {
		super(FlowLayout.class, DataSource.asset(GreenResurgence.asRessource("hud")));
	}

	private boolean hideBars() {
		return !this.client.interactionManager.hasStatusBars();
	}

	private PlayerEntity getCameraPlayer() {
		return !(this.client.getCameraEntity() instanceof PlayerEntity) ? null : (PlayerEntity) this.client.getCameraEntity();
	}

	private LivingEntity getRiddenEntity() {
		PlayerEntity playerEntity = this.getCameraPlayer();
		if(playerEntity != null) {
			Entity entity = playerEntity.getVehicle();
			if(entity == null) {
				return null;
			}

			if(entity instanceof LivingEntity) {
				return (LivingEntity) entity;
			}
		}

		return null;
	}

	@Override
	protected void build(FlowLayout rootComponent) {
		this.root = rootComponent;
		tickers.clear();
		var m = rootComponent.childById(HoloBarComponent.class, "mountJump");
		if(m != null)
			m.barDrawer(HoloBarComponent.getHorseBarDrawer(0xE023458A, 0xE0C78C46));
		var effSub = rootComponent.childById(SubScreenLayout.class, "effects");
		if(effSub != null) {
			effectInstance.build(effSub.getRoot());
			tickers.add(() -> {
				if(MinecraftClient.getInstance().currentScreen instanceof PlayerInventoryGui) {
					effSub.hidden(true);
				} else {
					effSub.hidden(false);
					effectInstance.panelTick();
				}
			});
		}
		attachWithTicker(IconComponent.class, "infectionIcon", (c) -> {
			c.color(HoloPanels.getCurrentStyle().getHightlightColor().solid());
			var man = this.client.player.getComponent(Components.PLAYER_DATA).healthManager;
			c.hidden(man.getContaminationAmount() <= 0);

		});
		attachWithTicker(LabelComponent.class, "infectionText", (l) -> {
			if(this.client.player != null) {
				var man = this.client.player.getComponent(Components.PLAYER_DATA).healthManager;
				l.color(Color.ofArgb(HoloPanels.getCurrentStyle().getHightlightColor().solid()));
				if(man.getContaminationAmount() <= 0)
					l.text(Text.literal(""));
				else {
					int scale = (int) ((man.getContaminationAmount() / man.getMaxContaminationAmount()) * 100);
					l.text(Text.literal(scale + "%"));
				}
			}
		});
		attachWithTicker(HealthIconComponent.class, "health", (h) -> {
			if(this.client.player != null) {
				h.animateForHealth(this.client.player);
				h.animateForShield(this.client.player);
			}
			h.hidden(hideBars());
		});
		attachWithTicker(IconComponent.class, "mountIcon", (c) -> {
			c.color(HoloPanels.getCurrentStyle().getHightlightColor().solid());
			var rid = getRiddenEntity();
			c.hidden(rid == null);

		});
		attachWithTicker(LabelComponent.class, "mountText", (l) -> {
			var rid = getRiddenEntity();
			l.color(Color.ofArgb(HoloPanels.getCurrentStyle().getHightlightColor().solid()));
			if(l.hasParent()) {
				if(rid != null) {
					l.parent().sizing(Sizing.content());
					l.text(Text.literal("x" + (int) Math.floor(rid.getHealth())));
					if(savedMountSurface != null)
						l.parent().surface(savedMountSurface);
				} else {
					if(savedMountSurface == null)
						savedMountSurface = l.parent().surface();
					l.parent().surface(Surface.BLANK);
					l.parent().sizing(Sizing.fixed(0));
				}
			}

		});
		attachWithTicker(HoloBarComponent.class, "mountJump", h -> {
			h.setFillPercent(this.client.player.getMountJumpStrength());
			h.hidden(this.client.player.getJumpingMount() == null);
		});
		attachWithTicker(HoloBarComponent.class, "air", (h) -> {
			var p = this.client.player.getAir() / (float) this.client.player.getMaxAir();
			h.setFillPercent(p);
			h.hidden(hideBars() || p >= 1);
		});
		attachWithTicker(HoloBarComponent.class, "stamina", (h) -> {
			var dt = this.client.player.getComponent(Components.PLAYER_DATA);
			var p = dt.healthManager.getEnergyAmount() / dt.healthManager.getMaxEnergyAmount();
			//System.out.println(p);
			h.animateFillPercent((float) p);
			h.tick();
			h.hidden(hideBars() || p >= 1);
		});
		attachWithTicker(ItemTooltipComponent.class, "heldtooltip", h -> {
			h.tick();
			h.hidden(this.client.interactionManager.getCurrentGameMode() == GameMode.SPECTATOR);
		});
		attachWithTicker(HotbarComponent.class, "hotbar", (h) -> {
			h.hidden(this.client.interactionManager.getCurrentGameMode() == GameMode.SPECTATOR);
			var max = CustomPlayerInventory.getHotbarSlotCount(this.client.player);
			var ls = DefaultedList.ofSize(max, ItemStack.EMPTY);
			var inv = CustomPlayerInventory.getSurvivalInventory(this.client.player);
			for(int i = 0; i < max; i++) {
				ls.set(i, inv.getHotBar().getStack(i));
			}
			var b = max != h.getSize();
			h.setStacks(ls);


			h.setSelected(client.player.getInventory().selectedSlot);
			if(b) {
				root.onChildMutated(h);
				this.resize(client, 0, 0);
				this.resize(client, client.getWindow().getScaledWidth(), client.getWindow().getScaledHeight());
			}
		});
		attachWithTicker(SingleSlotComponent.class, "offhandleft", h -> {
			h.hidden(this.client.interactionManager.getCurrentGameMode() == GameMode.SPECTATOR);
			var ind = client.player.getMainArm().getOpposite() != Arm.LEFT;
			h.setIndicatorMode(ind);
			var st = client.player.getOffHandStack();

			if(!ind)
				h.hidden(st.isEmpty());
			h.setStacks(st);
		});
		attachWithTicker(SingleSlotComponent.class, "offhandright", h -> {
			h.hidden(this.client.interactionManager.getCurrentGameMode() == GameMode.SPECTATOR);
			var ind = client.player.getMainArm().getOpposite() != Arm.RIGHT;
			h.setIndicatorMode(ind);
			var st = client.player.getOffHandStack();

			if(!ind)
				h.hidden(st.isEmpty());
			h.setStacks(st);
		});
		attachWithTicker(IconComponent.class, "armorIcon", (h) -> {
			var arm = client.player.getArmor();
			h.color(HoloPanels.getCurrentStyle().getHightlightColor().solid());
			h.hidden(hideBars() || arm <= 0);
		});
		attachWithTicker(LabelComponent.class, "armorText", (h) -> {
			var arm = client.player.getArmor();
			h.color(Color.ofArgb(HoloPanels.getCurrentStyle().getHightlightColor().solid()));
			if(!hideBars() && arm > 0) {
				h.text(Text.literal(arm + ""));
			} else
				h.text(Text.literal(""));
		});

	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta); // Draw chat and base GUI
	}

	private <T extends Component> void attachWithTicker(@NotNull Class<T> expectedClass, @NotNull String id, Consumer<T> ticker) {
		var comp = this.root.childById(expectedClass, id);
		if(comp != null)
			tickers.add(() -> {
				ticker.accept(comp);
			});
	}

	@Override
	public void tick() {
		super.tick();
		tickers.forEach(Runnable::run);

	}

	public void debug(boolean enable) {
		if(uiAdapter != null) {
			uiAdapter.enableInspector = enable;
			uiAdapter.globalInspector = enable;
		}
	}
}
