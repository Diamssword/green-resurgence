package com.diamssword.greenresurgence.gui;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.items.ClothBagItem;
import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.GuiPackets;
import io.wispforest.owo.ui.base.BaseUIModelScreen;
import io.wispforest.owo.ui.component.TextBoxComponent;
import io.wispforest.owo.ui.container.FlowLayout;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;

public class ClothBagEditGui extends BaseUIModelScreen<FlowLayout> {

	public CompoundTag itemData = new CompoundTag();
	public CompoundTag changedData = new CompoundTag();

	public ClothBagEditGui() {
		super(FlowLayout.class, BaseUIModelScreen.DataSource.asset(GreenResurgence.asRessource("edit_cloth_bag_gui")));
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
		if(st.getItem() instanceof ClothBagItem)
			ne = st.getOrCreateTagElement("cloth");

		itemData = ne;
		if(this.minecraft.level.getGameTime() % 20 == 0) {
			if(!changedData.isEmpty()) {
				Channels.MAIN.clientHandle().send(new GuiPackets.ItemStackValue(changedData));
				changedData = new CompoundTag();
			}
		}
	}


	@Override
	public void tick() {
		super.tick();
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
		var nameB = root.childById(TextBoxComponent.class, "in_coll");
		nameB.setValue(itemData.getString("collections"));
		nameB.moveCursorToStart();
		nameB.onChanged().subscribe(e -> {
			changedData.putString("collections", e);
		});
		var potionB = root.childById(TextBoxComponent.class, "in_niv");
		potionB.setValue(itemData.getString("levels"));
		potionB.moveCursorToStart();
		potionB.onChanged().subscribe(e -> {
			changedData.putString("levels", e);
		});
		var typeF = root.childById(TextBoxComponent.class, "in_type");
		typeF.setValue(itemData.getString("layers"));
		typeF.moveCursorToStart();
		typeF.onChanged().subscribe(e -> {
			changedData.putString("layers", e);
		});
	}
}
