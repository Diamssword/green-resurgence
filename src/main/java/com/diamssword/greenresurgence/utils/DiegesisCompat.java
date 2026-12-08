package com.diamssword.greenresurgence.utils;

import com.diamssword.greenresurgence.GreenResurgence;
import com.pockyl.diegesis.api.Diegesis;

/**
 * Optional Diegesis integration.
 * <p>
 * This class references Diegesis API types, so it must only be loaded from a
 * {@link net.fabricmc.loader.api.FabricLoader#isModLoaded(String)} guard. The
 * JVM loads it lazily when {@link #init()} is called, which never happens when
 * Diegesis is absent.
 * <p>
 * Setup documentation:
 * <a href="https://github.com/Pocky-l/diegesis/blob/main/docs/getting-started.md">Diegesis getting started</a>.
 */
public final class DiegesisCompat {
	private static boolean initialized;

	private DiegesisCompat() {
	}

	public static void init() {
		if(initialized)
			return;
		initialized = true;

		GreenResurgence.LOGGER.info("Diegesis ({}) detected; station integration initialized.", Diegesis.MOD_ID);

		// Register station types, listeners, or client behaviors here.
	}
}
