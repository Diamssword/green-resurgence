package com.diamssword.greenresurgence.gui;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.items.CustomSpawnEgg;
import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.GuiPackets;
import io.wispforest.owo.ui.base.BaseUIModelScreen;
import io.wispforest.owo.ui.component.TextBoxComponent;
import io.wispforest.owo.ui.container.FlowLayout;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class SpawnEggGui extends MultiInvHandledScreen<CustomSpawnEgg.ScreenHandler, FlowLayout> {

	public CompoundTag itemData = new CompoundTag();
	public CompoundTag changedData = new CompoundTag();

	public SpawnEggGui(CustomSpawnEgg.ScreenHandler handler, Inventory inv, Component title) {
		super(handler, FlowLayout.class, BaseUIModelScreen.DataSource.asset(GreenResurgence.asRessource("spawn_egg_gui")));
		this.minecraft = Minecraft.getInstance();
		updateStack();


	}

	@Override
	public void onClose() {
		if(!changedData.isEmpty())
			Channels.MAIN.clientHandle().send(new GuiPackets.ItemStackValue(changedData));
		super.onClose();
	}

	private void updateStack() {
		var ne = new CompoundTag();
		var st = this.minecraft.player.getMainHandItem();
		if(st.getItem() instanceof CustomSpawnEgg)
			ne = st.getOrCreateTagElement("EntityTag");
		else {
			st = this.minecraft.player.getOffhandItem();
			if(st.getItem() instanceof CustomSpawnEgg)
				ne = st.getOrCreateTagElement("EntityTag");
		}
		if(!itemData.equals(ne) && this.uiAdapter != null) {
			itemData = ne;
			onChange(this.uiAdapter.rootComponent);
		}
		itemData = ne;
		if(this.minecraft.level.getGameTime() % 20 == 0) {
			if(!changedData.isEmpty()) {
				Channels.MAIN.clientHandle().send(new GuiPackets.ItemStackValue(changedData));
				changedData = new CompoundTag();
			}
		}
	}

	private void onChange(FlowLayout root) {
		var c = root.childById(TextBoxComponent.class, "in_entity");
		var i = c.getCursorPosition();
		c.setValue(itemData.getString("id"));
		c.moveCursorTo(i);

	}

	@Override
	protected void handledScreenTick() {
		super.handledScreenTick();
		updateStack();

	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if(this.minecraft.options.keyInventory.matches(keyCode, scanCode)) {
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	@Override
	protected void build(FlowLayout root) {
		onChange(root);
		var c = root.childById(TextBoxComponent.class, "in_entity");
		c.moveCursorToStart();
		c.onChanged().subscribe(e -> {
			changedData.putString("id", e);
		});
		var nameB = root.childById(TextBoxComponent.class, "in_name");
		nameB.setValue(itemData.getString("customName"));
		nameB.moveCursorToStart();
		nameB.onChanged().subscribe(e -> {
			changedData.putString("name", e);
		});
		var potionB = root.childById(TextBoxComponent.class, "in_potions");
		potionB.setValue(itemData.getString("customPotions"));
		potionB.moveCursorToStart();
		potionB.onChanged().subscribe(e -> {
			changedData.putString("potions", e);
		});
		var v = itemData.getInt("customHealth");
		this.bindNumber("vie", v > 0 ? v + "" : "", 2000);
	/*	BlockState st = tile.getLevel().getBlockState(tile.getPos());
		this.bindNumber("max_entity", tile.getLogic().getMaxNearbyEntities(), 200);
		this.bindNumber("player_range", tile.getLogic().getRequiredPlayerRange(), 512);
		this.bindNumber("spawncount", tile.getLogic().getSpawnCount(), 100);
		this.bindNumber("cooldown", tile.getLogic().getCooldown() / 1000, 99999);
		this.bindNumber("radius", tile.getLogic().getSpawnRange(), 512);
		this.bindNumber("height", tile.getLogic().getSpawnHeight(), 256);

	 */

	}

	@Override
	protected void drawBackground(GuiGraphics var1, float var2, int var3, int var4) {

	}

	private void bindNumber(String name, String base, int max) {
		var t = this.component(TextBoxComponent.class, "in_" + name);
		t.setFilter(s -> {
			if(s.isEmpty())
				return true;
			try {
				var value = Integer.parseInt(s);
				return value >= 0 && value <= max;
			} catch(NumberFormatException nfe) {
				return false;
			}
		});
		t.text(base).onChanged().subscribe(v -> {
			var p = 0;
			try {
				p = Integer.parseInt(v);
			} catch(NumberFormatException e) {}
			changedData.putInt(name, p);
		});
	}
}
