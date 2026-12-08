package com.diamssword.greenresurgence.utils;

import com.diamssword.greenresurgence.GreenResurgence;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class ClientSideHelper {
	private Boolean isDatagen = null;
	private Level mainWorld;

	public boolean isShiftPressed() {
		return false;
	}

	public boolean isClient() {
		return false;
	}

	@Nullable
	public Player getPlayer() {
		return null;
	}

	public boolean isDatagen() {
		if(isDatagen == null)
			isDatagen = GreenResurgence.ID.equals(System.getProperty("fabric-api.datagen.modid"));
		return isDatagen;
	}

	public void setMainWorld(Level world) {
		this.mainWorld = world;
	}

	@Nullable
	public Level getMainWorld() {
		return mainWorld;
	}

	public void clearCaches() {

	}
}
