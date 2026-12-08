package com.diamssword.greenresurgence.render.customPose.animated;

import net.minecraft.client.model.geom.ModelPart;
import software.bernie.geckolib.cache.object.GeoBone;

public class ModelPartBackedGeoBone extends GeoBone {

	private final ModelPart part;
	private final boolean acceptZero;

	public ModelPartBackedGeoBone(String name, ModelPart part, boolean acceptZeroValues) {
		super(null, name, false, null, null, null);
		this.part = part;
		this.acceptZero = acceptZeroValues;
		this.setPivotX(this.part.x);
		this.setPivotY(this.part.y);
		this.setPivotZ(this.part.z);
	}

	@Override
	public void updatePivot(float pivotX, float pivotY, float pivotZ) {
		super.updatePivot(pivotX, pivotY, pivotZ);

	}

	@Override
	public void markPositionAsChanged() {
		super.markPositionAsChanged();
		//if(acceptZero || getPositionVector().length() != 0) {
		part.x = this.getPivotX() + this.getPosX();
		part.z = this.getPivotZ() + this.getPosZ();
		part.y = this.getPivotY() + this.getPosY();
		//	System.out.println(getPositionVector());
		//}
	}

	@Override
	public void markRotationAsChanged() {
		super.markRotationAsChanged();
		if(acceptZero || !(this.getRotX() == 0 && this.getRotY() == 0 && this.getRotZ() == 0)) {
			this.part.xRot = -this.getRotX();
			this.part.yRot = -this.getRotY();
			this.part.zRot = this.getRotZ();
		}

	}

	@Override
	public void markScaleAsChanged() {
		super.markScaleAsChanged();
		this.part.xScale = this.getScaleX();
		this.part.yScale = this.getScaleY();
		this.part.zScale = this.getScaleZ();
		//this.part.scale(new Vector3f(this.getScaleX(), this.getScaleY(), this.getScaleZ()));
	}
}
