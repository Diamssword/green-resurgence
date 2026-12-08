package com.diamssword.greenresurgence.gui.playerContainers;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.containers.EquipmentScreenHandler;
import com.diamssword.greenresurgence.gui.components.BetterEntityComponent;
import com.diamssword.greenresurgence.gui.components.InventoryComponent;
import com.diamssword.greenresurgence.items.equipment.upgrades.EquipmentSkinItem;
import com.diamssword.greenresurgence.systems.equipement.*;
import com.diamssword.greenresurgence.utils.Utils;
import io.wispforest.owo.ui.component.LabelComponent;
import io.wispforest.owo.ui.container.Containers;
import io.wispforest.owo.ui.container.FlowLayout;
import io.wispforest.owo.ui.container.GridLayout;
import io.wispforest.owo.ui.container.ScrollContainer;
import io.wispforest.owo.ui.core.Insets;
import io.wispforest.owo.ui.core.Sizing;
import io.wispforest.owo.ui.core.Surface;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class EquipmentTinkererContainerGui extends PlayerBasedGui<EquipmentScreenHandler> {

	public ItemStack stack;
	private GridLayout gridLayout;

	private @Nullable BetterEntityComponent<ItemEntity> stackDp;
	private LabelComponent tooltipDp;

	public EquipmentTinkererContainerGui(EquipmentScreenHandler handler, Inventory inv, Component title) {
		super(handler, "survival/equipment_editor");
		this.setSubScreenSize(50);
	}


	@Override
	protected void handledScreenTick() {
		super.handledScreenTick();

		if(handler.isReady() && stackDp != null) {
			var s = handler.getInventory("tool_slot").getInventory().getItem(0);
			if(s.getItem() instanceof IEquipmentBlueprint bp) {
				s = new ItemStack(bp.getEquipment().getEquipmentItem(), 1);
				var inv = handler.getInventory("0_equipment_" + Equipments.P_SKIN);
				if(inv != null) {
					var d = inv.getInventory().getItem(0);
					if(d.getItem() instanceof EquipmentSkinItem) {
						var sk = EquipmentSkinItem.getSkin(d);
						if(!sk.isEmpty())
							s.getOrCreateTag().putString("skin", EquipmentSkinItem.getSkin(d));
						else
							s.getOrCreateTag().putString("skin", EquipmentSkins.getDefault(bp.getEquipment().getEquipmentItem()).orElse(""));
					} else
						s.getOrCreateTag().putString("skin", EquipmentSkins.getDefault(bp.getEquipment().getEquipmentItem()).orElse(""));

				}

			}
			stackDp.entity().setItem(s);
			if(tooltipDp != null && gridLayout != null) {
				if(!s.isEmpty()) {
					var ls = new ArrayList<Component>();
					s.getItem().appendHoverText(s, minecraft.level, ls, TooltipFlag.Default.NORMAL);
					var text = Component.empty();
					ls.forEach(t -> {
						text.append(t).append("\n");
					});
					tooltipDp.text(text);
					var main = gridLayout.parent().parent();
					var l = gridLayout.x() + gridLayout.width();
					var m = main.x() + main.width();
					tooltipDp.horizontalSizing(Sizing.fixed((m - l) - 25));
					((ScrollContainer<?>) tooltipDp.parent()).surface(Surface.TOOLTIP);
				} else
					((ScrollContainer<?>) tooltipDp.parent()).surface(Surface.BLANK);
			}

		}
	}

	@Override
	protected void build(FlowLayout rootComponent) {
		super.build(rootComponent);
		var panel = rootComponent.childById(FlowLayout.class, "upgrades_panel");
		stackDp = rootComponent.childById(BetterEntityComponent.class, "stack_display");
		tooltipDp = rootComponent.childById(LabelComponent.class, "tooltip");

		var contL = Containers.verticalFlow(Sizing.content(), Sizing.content());
		contL.margins(Insets.vertical(5));
		contL.gap(10);
		this.handler.onEquipmentReady(v -> {
			if(v[0] != null) {
				gridLayout = simpleGridSlotSetup(handler.getEquipments()[0], v[0].getSlots());
				panel.child(contL);
				if(gridLayout != null)
					panel.child(gridLayout);
				findInvComps(rootComponent);
			}
		});

	}

	@Override
	protected void drawSlotExtra(GuiGraphics ctx, int x, int y, Slot slot, String inventory) {
		var st = this.handler.getCarried();
		if(!st.isEmpty()) {
			if(st.getItem() instanceof IEquipmentUpgrade eq) {
				var name = this.handler.getInventoryForSlot(slot);
				if(name.contains("equipment_")) {
					if(Utils.arrayContains(eq.slots(handler.getEquipments()[0]), name.substring("0_equipment_".length())))
						ctx.fill(x, y, x + 16, y + 16, 0x603A6218);
				}

			}
		}

	}

	@Override
	protected void drawMouseoverTooltip(GuiGraphics context, int x, int y) {
		if(this.handler.getCarried().isEmpty() && this.focusedSlot != null) {
			if(this.focusedSlot.hasItem()) {
				ItemStack itemStack = this.focusedSlot.getItem();
				context.renderTooltip(this.font, this.getTooltipFromItem(itemStack), itemStack.getTooltipImage(), x, y);
			} else {
				var name = this.handler.getInventoryForSlot(this.focusedSlot);
				if(name.contains("equipment_"))
					context.renderTooltip(this.font, Component.translatable("equipment." + GreenResurgence.ID + ".gui." + name.replace("0_equipment_", "")).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), x, y);
			}
		}
	}

	private static GridLayout simpleGridSlotSetup(IEquipmentDef equipment, String[] slots) {
		if(equipment.getEquipmentType().equals("blade") && equipment.getEquipmentSubtype().equals("induction")) {
			var grid = Containers.grid(Sizing.content(), Sizing.content(), 4, 3);
			grid.padding(Insets.of(2));
			int x, y = 0;
			for(int i = 0; i < slots.length; i++) {
				var slot = slots[i];
				if(slot.equals("skin")) {
					x = 1;
					y = 2;
				} else if(slot.startsWith("extra2"))
					x = 2;
				else if(slot.startsWith("extra"))
					x = 1;
				else
					x = 0;
				if(slot.contains("binding"))
					y = 1;
				else if(slot.contains("battery"))
					y = 2;
				else if(slot.contains("handle"))
					y = 3;
				else if(slot.contains("head"))
					y = 0;
				InventoryComponent comp = new InventoryComponent("0_equipment_" + slot, 1, 1, "disabled");
				comp.margins(Insets.of(1));

				var texture = slot;
				if(slot.startsWith("extra"))
					texture = "extra";
				comp.setIcon(0, GreenResurgence.asRessource("textures/gui/slots/indicators/equipment_" + texture + ".png"));

				grid.child(comp, y, x);
			}
			return grid;
		} else if(slots.length == 7 || slots.length == 8) {
			var b = slots.length == 7;
			var grid = Containers.grid(Sizing.content(), Sizing.content(), 4, b ? 2 : 3);
			grid.padding(Insets.of(2));
			for(int i = 0; i < slots.length; i++) {
				var slot = slots[i];

				var x = i < 4 ? 0 : (i > 6 ? 2 : 1);
				var y = 0;
				if(slot.equals("skin"))
					x = y = 0;
				else if(slot.endsWith("head"))
					y = 1;
				else if(slot.endsWith("binding"))
					y = 2;
				else
					y = 3;
				InventoryComponent comp = new InventoryComponent("0_equipment_" + slot, 1, 1, "disabled");
				comp.margins(Insets.of(1));

				var texture = slot;
				if(slot.startsWith("extra"))
					texture = "extra";
				comp.setIcon(0, GreenResurgence.asRessource("textures/gui/slots/indicators/equipment_" + texture + ".png"));

				grid.child(comp, y, x);
			}
			return grid;
		} else {
			var grid = Containers.grid(Sizing.content(), Sizing.content(), 5, 1);
			grid.padding(Insets.of(2));
			for(int i = 0; i < slots.length; i++) {
				var slot = slots[i];

				InventoryComponent comp = new InventoryComponent("0_equipment_" + slot, 1, 1, "disabled");
				comp.margins(Insets.of(1));

				var texture = slot;
				if(slot.startsWith("extra"))
					texture = "extra";
				comp.setIcon(0, GreenResurgence.asRessource("textures/gui/slots/indicators/equipment_" + texture + ".png"));

				grid.child(comp, i, 0);
			}
			return grid;
		}
	}
}

