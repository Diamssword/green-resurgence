package com.diamssword.greenresurgence.render.environment;

import com.diamssword.greenresurgence.utils.Utils;
import net.minecraft.nbt.CompoundTag;

public class NoEffectArea extends BaseEnvironmentArea {

	public NoEffectArea(String type, CompoundTag tag) {
		super(Utils.boxFromNBT(tag.getCompound("box")), type);
	}

	@Override
	public void insideZoneUpdate(long time, boolean isActiveZone) {

	}

	@Override
	public void outsideZoneUpdate(long time) {

	}

	@Override
	public void onDestroy() {

	}
}
