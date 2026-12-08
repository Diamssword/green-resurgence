package com.diamssword.greenresurgence.render.environment.vignettes;

import com.diamssword.greenresurgence.MSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;

public class GasMaskVignette implements ItemVignetteRenderer {
	public final ResourceLocation[] textures;

	public GasMaskVignette(ResourceLocation... textures) {
		this.textures = textures;
	}

	@Override
	public float getAlpha(Minecraft client, int layer) {
		if(layer == 0)
			return 1;
		float time = (client.level.getGameTime() % 200) / 200.0f;
		return (float) (0.5f * Math.sin(time * 2 * Math.PI));
	}

	@Override
	public ResourceLocation[] getTextures() {
		return textures;
	}

	@Override
	public void tick(Minecraft client) {
		if(client.level.getGameTime() % 200 == 0)
			client.player.playNotifySound(MSounds.BREATH, SoundSource.AMBIENT, 0.6f, (float) (0.4f + (Math.random() * 0.2f)));
	}
}
