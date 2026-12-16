package net.p3pp3rf1y.sophisticatedstorage.init;

import net.p3pp3rf1y.sophisticatedcore.compat.CompatInfo;
import net.p3pp3rf1y.sophisticatedcore.compat.CompatRegistry;
import net.p3pp3rf1y.sophisticatedstorage.compat.sb.SBCompat;

public class ModCompat {
	private static final String SB_MOD_ID = "sophisticatedbackpacks";
	public static final String SAWMILL_MOD_ID = "sawmill";
	public static final String CREATE_MOD_ID = "create";
	public static final String TOMS_STORAGE = "toms_storage";

	private ModCompat() {
	}

	public static void register() {
		// 26.4 port: Quark, Sawmill, Trash Slot, Chipped, Tom's Simple Storage, Jade, REI and EMI compat are disabled
		// (no 26.4 builds of those mods exist). Only Sophisticated Backpacks and JEI integrations remain.
		CompatRegistry.registerCompat(new CompatInfo(SB_MOD_ID, null), () -> modBus -> new SBCompat());
	}
}
