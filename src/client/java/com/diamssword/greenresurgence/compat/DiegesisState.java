package com.diamssword.greenresurgence.compat;

public final class DiegesisState {
	private static volatile boolean inStation;

	private DiegesisState() {
	}

	public static boolean isInStation() {
		return inStation;
	}

	public static void setInStation(boolean value) {
		inStation = value;
	}
}
