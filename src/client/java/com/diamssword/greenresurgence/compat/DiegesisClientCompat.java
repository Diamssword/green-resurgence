package com.diamssword.greenresurgence.compat;

import com.pockyl.diegesis.api.client.DiegesisClient;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

/**
 * Optional Diegesis client integration.
 * <p>
 * Only loaded from a guarded FabricLoader check; this class references the
 * Diegesis API and must not be loaded when the mod is absent.
 */
public final class DiegesisClientCompat {
	private static boolean initialized;

	private DiegesisClientCompat() {
	}

	public static void init() {
		if(initialized)
			return;
		initialized = true;

		ClientTickEvents.START_CLIENT_TICK.register(client ->
				DiegesisState.setInStation(
						DiegesisClient.isFocused()
								|| DiegesisClient.isStationScreen(client.screen)
				)
		);
	}
}
