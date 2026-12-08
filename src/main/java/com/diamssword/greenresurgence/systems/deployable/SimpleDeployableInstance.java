package com.diamssword.greenresurgence.systems.deployable;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SimpleDeployableInstance extends AbstractDeployableInstance {
	private final DeployableSubpart mainBox;

	public SimpleDeployableInstance(String id, AABB box, Vec3 offset) {
		super(id);
		this.mainBox = new DeployableSubpart(this, box, offset);
	}

	public SimpleDeployableInstance(String id, AABB box) {
		this(id, box, Vec3.ZERO);
	}

	@Override
	public AABB getMainBox() {
		return mainBox.getOrientedAndOffsetedBox();
	}

	@Override
	public boolean isSinglePart() {
		return true;
	}

	@Override
	public boolean isCollidable() {
		return true;
	}
}
