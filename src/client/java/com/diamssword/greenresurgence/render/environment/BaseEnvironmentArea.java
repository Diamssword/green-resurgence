package com.diamssword.greenresurgence.render.environment;

import net.minecraft.world.phys.AABB;

public abstract class BaseEnvironmentArea {
	private final AABB box;
	private final String type;

	public BaseEnvironmentArea(AABB box, String type) {
		this.box = box;
		this.type = type;
	}

	public AABB getBox() {
		return box;
	}

	public String getType() {
		return type;
	}


	public abstract void insideZoneUpdate(long time, boolean isActiveZone);

	public abstract void outsideZoneUpdate(long time);

	public abstract void onDestroy();
}
