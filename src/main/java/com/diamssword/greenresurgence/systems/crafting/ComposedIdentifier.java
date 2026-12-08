package com.diamssword.greenresurgence.systems.crafting;

import net.minecraft.resources.ResourceLocation;

public class ComposedIdentifier {
	private final ResourceLocation collection;
	private final String id;

	public ComposedIdentifier(ResourceLocation collection, String id) {
		this.collection = collection;
		this.id = id;

	}

	public ComposedIdentifier(String composedString) {
		var comp = composedString.split(";");
		this.collection = new ResourceLocation(comp[0]);
		this.id = comp.length > 1 ? comp[1] : "empty";

	}

	@Override
	public String toString() {
		return collection.getNamespace() + ":" + collection.getPath() + ";" + id;
	}

	public ResourceLocation getCollection() {
		return collection;
	}

	public String getId() {
		return id;
	}
}
