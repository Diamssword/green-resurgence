package com.diamssword.greenresurgence.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.resources.ResourceLocation;

@Mixin(FontManager.class)
public interface FontManagerAccessor {

	@Accessor("fontSets")
	Map<ResourceLocation, FontSet> getFontStorages();

	@Accessor("missingFontSet")
	FontSet getMissingStorage();

}