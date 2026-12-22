package com.darkbladenemo.cobblemoncharms.common.event;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.pokemon.FossilRevivedEvent;
import com.darkbladenemo.cobblemoncharms.common.config.Config;
import com.darkbladenemo.cobblemoncharms.common.util.CharmMultiplierUtils;
import kotlin.Unit;
import net.minecraft.server.level.ServerPlayer;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Boosts the Fossil Machine's own shiny roll (fossilMachineShinyChance),
 * which does not go through ShinyChanceCalculationEvent.
 */
public class FossilCharmEvents {

    public static void register() {
        CobblemonEvents.FOSSIL_REVIVED.subscribe(Priority.NORMAL, event -> {
            handleFossilRevived(event);
            return Unit.INSTANCE;
        });
    }

    private static void handleFossilRevived(FossilRevivedEvent event) {
        if (!Config.SHINY_CHARM_AFFECTS_FOSSILS.get()) return;

        ServerPlayer player = event.getPlayer();
        if (player == null || event.getPokemon().getShiny()) return;

        float extra = CharmMultiplierUtils.getShinyMultiplier(player) - 1.0f;
        if (extra <= 0.0f) return;

        int baseChance = Cobblemon.INSTANCE.getConfig().getFossilMachineShinyChance();
        if (baseChance <= 0) return;

        int extraChance = Math.max(1, Math.round(baseChance / extra));
        if (ThreadLocalRandom.current().nextInt(extraChance) == 0) {
            event.getPokemon().setShiny(true);
        }
    }
}