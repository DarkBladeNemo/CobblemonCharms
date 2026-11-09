package com.darkbladenemo.cobblemoncharms.compat.cobbreeding;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.darkbladenemo.cobblemoncharms.common.config.Config;
import com.darkbladenemo.cobblemoncharms.common.util.CharmMultiplierUtils;
import com.mojang.logging.LogUtils;
import kotlin.Pair;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;

public final class EggShinyHook {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ThreadLocal<Pair<?, ?>> PARENTS = new ThreadLocal<>();

    private EggShinyHook() {}

    public static void setParents(Pair<?, ?> parents) { PARENTS.set(parents); }

    public static void clearParents() { PARENTS.remove(); }

    /** Called by the mixin in place of Cobblemon's getShinyRate() inside calcShiny. */
    public static float adjustCurrent(float baseRate) {
        float adjusted = adjust(baseRate, PARENTS.get());
        if (adjusted != baseRate) {
            LOGGER.debug("Egg shiny rate {} -> {}", baseRate, adjusted);
        }
        return adjusted;
    }

    private static float adjust(float baseRate, Pair<?, ?> parents) {
        if (parents == null || !Config.SHINY_CHARM_AFFECTS_EGGS.get()) return baseRate;

        ServerPlayer player = ownerOf(parents.getFirst());
        if (player == null) player = ownerOf(parents.getSecond());
        if (player == null) return baseRate;

        float multiplier = CharmMultiplierUtils.getShinyMultiplier(player);
        return multiplier > 1.0f ? baseRate / multiplier : baseRate;
    }

    private static ServerPlayer ownerOf(Object parent) {
        return parent instanceof Pokemon p ? p.getOwnerPlayer() : null;
    }
}