package com.diamssword.greenresurgence.network;

import com.diamssword.greenresurgence.render.environment.BaseEnvironmentArea;
import com.diamssword.greenresurgence.render.environment.EnvironementAreas;
import com.diamssword.greenresurgence.render.environment.FixedColorFogModifier;
import com.diamssword.greenresurgence.render.environment.NoEffectArea;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

public class EnvironmentPacketClient {

	private static final Map<String, BiFunction<String, CompoundTag, BaseEnvironmentArea>> builders = new HashMap<>();

	static {
		builders.put("fog", FixedColorFogModifier::new);
		builders.put("zone", NoEffectArea::new);
	}

	public static void init() {
		Channels.MAIN.registerClientbound(EnvironmentPacket.AreaList.class, (msg, handler) -> {
			EnvironementAreas.fogAreas.forEach(BaseEnvironmentArea::onDestroy);
			EnvironementAreas.fogAreas.clear();
			msg.areas().getList("list", Tag.TAG_COMPOUND).forEach(nbt -> {
				var key = ((CompoundTag) nbt).getString("key");
				var acc = builders.get(key);
				if(acc != null)
					EnvironementAreas.fogAreas.add(acc.apply(key, (CompoundTag) nbt));
			});

		});
	}
}
