package com.darkbladenemo.cobblemoncharms.common.util;

import net.neoforged.fml.ModList;

public final class CompatUtils {
    private CompatUtils() {}
    private static Boolean cobbreeding;

    public static boolean isLoaded(String modId) { return ModList.get().isLoaded(modId); }

    public static boolean isCobbreedingLoaded() {
        if (cobbreeding == null) cobbreeding = isLoaded("cobbreeding");
        return cobbreeding;
    }
}
