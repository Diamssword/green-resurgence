package com.diamssword.greenresurgence.mixin;

import com.diamssword.greenresurgence.structure.StructureProcessor;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SinglePoolElement.class)
public abstract class SinglePoolElementMixin {
	@Inject(
			method = "getSettings(Lnet/minecraft/world/level/block/Rotation;Lnet/minecraft/world/level/levelgen/structure/BoundingBox;Z)Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructurePlaceSettings;",
			at = @At("RETURN"),
			cancellable = true
	)
	private void addCustomProcessor(Rotation rotation, BoundingBox box, boolean keepJigsaws, CallbackInfoReturnable<StructurePlaceSettings> cir) {
		StructurePlaceSettings data = cir.getReturnValue();
		data.addProcessor(StructureProcessor.INSTANCE);
		cir.setReturnValue(data);
	}
}