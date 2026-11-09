package com.darkbladenemo.cobblemoncharms.common.util;

import net.fabricmc.loader.api.FabricLoader;

public final class CompatUtils {
    private CompatUtils() {}
    private static Boolean cobbreeding;

    public static boolean isLoaded(String modId) { return FabricLoader.getInstance().isModLoaded(modId); }

    public static boolean isCobbreedingLoaded() {
        if (cobbreeding == null) cobbreeding = isLoaded("cobbreeding");
        return cobbreeding;
    }
}