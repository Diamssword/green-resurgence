package com.diamssword.greenresurgence.gui.character_sheet;

import com.diamssword.characters.api.CharactersApi;
import com.diamssword.characters.api.ComponentManager;
import com.diamssword.characters.api.http.SkinLayerValue;
import com.diamssword.characters.api.skin.BodyLayerInfo;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;

public class LayeredPlayer extends LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
	public final static ResourceLocation CLEAR_TEXTURE = new ResourceLocation("character_sheet:textures/clear.png");
	int counter = 0;
	Map<Integer, Tuple<BodyPartLayer, BodyPartLayer>> indexToLayer = new HashMap<>();
	Map<Integer, Tuple<BodyPartLayer, BodyPartLayer>> indexToLayerAlt = new HashMap<>();
	Tuple<BodyPartLayer, BodyPartLayer> underwear;
	final boolean slim;

	public LayeredPlayer(EntityRendererProvider.Context ctx, boolean slim) {
		super(ctx, new PlayerModel<>(ctx.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim), 0.5f);
		this.slim = slim;
		CharactersApi.clothing().getLayer("underwear").ifPresent(l -> {
			underwear = new Tuple<>(new BodyPartLayer(this, new BodyLayerInfo("underwear", "Underwear", l.getLayer1() / 1000f, false, false, false, true), false, slim, 0), new BodyPartLayer(this, new BodyLayerInfo("underwear", "Underwear", l.getLayer2() / 1000f, false, false, false, true), true, slim, 0));

			var plp = ComponentManager.getPlayerDatas(Minecraft.getInstance().player);
			plp.getAppearence().getEquippedCloth(l).ifPresent(c -> {

				underwear.getA().texture = underwear.getB().texture = new ResourceLocation(c.id().getNamespace(), "textures/cloth/" + c.id().getPath() + ".png");
				if(l.getLayer2() <= -1)
					underwear.setB(null);
			});

		});

	}

	public void init(List<Tuple<SkinLayerValue, SkinLayerValue>> layers, BiConsumer<Tuple<SkinLayerValue, SkinLayerValue>, Integer> indexBinder) {
		layers.clear();
		addLayer(underwear.getA());
		if(underwear.getB() != null)
			addLayer(underwear.getB());
		counter = 0;
		this.indexToLayer.clear();
		this.indexToLayerAlt.clear();
		for(Tuple<SkinLayerValue, SkinLayerValue> layer : layers) {
			CharactersApi.bodyParts().getBodyLayer(layer.getA().layer).ifPresent(l -> {
				var ind = addLayer(l);
				setPart(layer.getA(), ind);
				indexBinder.accept(layer, ind);
				if(l.splited() && layer.getB() != null) {
					setPart(layer.getB(), ind);
				}
			});
		}
	}

	public ResourceLocation getTextureLocation(AbstractClientPlayer abstractClientPlayerEntity) {
		return CLEAR_TEXTURE;
	}

	public void removeLayer(int layerIndex) {
		var pair = indexToLayer.get(layerIndex);
		if(pair != null) {
			layers.remove(pair.getB());
			layers.remove(pair.getA());
			indexToLayer.remove(layerIndex);
		}
		pair = indexToLayerAlt.get(layerIndex);
		if(pair != null) {
			layers.remove(pair.getB());
			layers.remove(pair.getA());
			indexToLayerAlt.remove(layerIndex);
		}
	}

	public int addLayer(BodyLayerInfo layer) {
		var c = counter;
		if(indexToLayer.containsKey(c)) {
			layers.remove(indexToLayer.get(c).getA());
			layers.remove(indexToLayer.get(c).getB());

		}
		if(indexToLayerAlt.containsKey(c)) {
			layers.remove(indexToLayerAlt.get(c).getA());
			layers.remove(indexToLayerAlt.get(c).getB());

		}
		counter++;
		var pair = new Tuple<>(new BodyPartLayer(this, layer, false, slim, (int) (layer.size() * 10000) + c), new BodyPartLayer(this, layer, true, slim, (int) (layer.size() * 10000) + c));
		layers.add(pair.getA());
		layers.add(pair.getB());
		indexToLayer.put(c, pair);
		if(layer.splited()) {
			var pair1 = new Tuple<>(new BodyPartLayer(this, layer, false, slim, (int) (layer.size() * 10000) + c), new BodyPartLayer(this, layer, true, slim, (int) (layer.size() * 10000) + c));
			layers.add(pair1.getA());
			layers.add(pair1.getB());
			indexToLayerAlt.put(c, pair1);
		}
		return c;
	}

	public boolean setPart(SkinLayerValue layer, int index) {
		var l = indexToLayer.get(index);
		if(l != null && layer != null) {
			return CharactersApi.bodyParts().getBodyLayer(layer.layer).map(inf -> {
				if(inf.splited()) {
					if(!"right".equals(layer.side)) {
						l.getB().setPart(layer);
						l.getA().setPart(layer);
					}
					if(!"left".equals(layer.side)) {
						var l1 = indexToLayerAlt.get(index);
						if(l1 != null) {
							l1.getA().setPart(layer);
							l1.getB().setPart(layer);
						} else
							return false;
					}
					return true;
				}
				l.getB().setPart(layer);
				l.getA().setPart(layer);
				return true;
			}).orElse(false);
		}

		return false;
	}

	@Override
	protected boolean shouldShowName(AbstractClientPlayer livingEntity) {
		return false;
	}

}
