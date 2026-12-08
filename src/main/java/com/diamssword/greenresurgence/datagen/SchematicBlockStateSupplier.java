package com.diamssword.greenresurgence.datagen;

import com.google.gson.*;
import java.util.Map;
import net.minecraft.data.models.blockstates.BlockStateGenerator;
import net.minecraft.world.level.block.Block;

public record SchematicBlockStateSupplier(Block block, String baseModel, Map<String, String> searchAndReplace) implements BlockStateGenerator {

	@Override
	public Block getBlock() {
		return block;
	}

	@Override
	public JsonElement get() {
		return deepCopyWithStringReplace(getModel(), searchAndReplace);
	}

	public static JsonElement deepCopyWithStringReplace(JsonElement input, Map<String, String> replacement) {
		if(input == null || input.isJsonNull()) {
			return JsonNull.INSTANCE;
		}

		if(input.isJsonObject()) {
			JsonObject obj = input.getAsJsonObject();
			JsonObject newObj = new JsonObject();
			for(Map.Entry<String, JsonElement> entry : obj.entrySet()) {
				newObj.add(entry.getKey(), deepCopyWithStringReplace(entry.getValue(), replacement));
			}
			return newObj;

		} else if(input.isJsonArray()) {
			JsonArray arr = input.getAsJsonArray();
			JsonArray newArr = new JsonArray();
			for(JsonElement item : arr) {
				newArr.add(deepCopyWithStringReplace(item, replacement));
			}
			return newArr;

		} else if(input.isJsonPrimitive()) {
			JsonPrimitive prim = input.getAsJsonPrimitive();
			if(prim.isString()) {
				var str = prim.getAsString();
				for(var d : replacement.entrySet()) {
					str = str.replace("$" + d.getKey(), d.getValue());
				}
				return new JsonPrimitive(str);
			}
			return prim.deepCopy();
		}

		return input.deepCopy(); // fallback
	}

	private JsonObject getModel() {
		return ModelHelper.readDevModel("models/blockstates/" + baseModel + ".json");
	}

}
