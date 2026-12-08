package com.diamssword.greenresurgence.datagen;

import com.google.gson.JsonObject;
import java.util.Map;
import java.util.Optional;
import net.minecraft.data.models.model.ModelTemplate;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.resources.ResourceLocation;

public class DevModelCopy extends ModelTemplate {
	private String path;
	private Map<String, String> searchAndReplace;

	public DevModelCopy(String baseModel, Map<String, String> searchAndReplace) {
		super(Optional.empty(), Optional.empty());
		this.path = baseModel;
		this.searchAndReplace = searchAndReplace;
	}

	@Override
	public JsonObject createBaseTemplate(ResourceLocation id, Map<TextureSlot, ResourceLocation> textures) {
		return SchematicBlockStateSupplier.deepCopyWithStringReplace(ModelHelper.readDevModel("models/" + path + ".json"), searchAndReplace).getAsJsonObject();
	}
}
