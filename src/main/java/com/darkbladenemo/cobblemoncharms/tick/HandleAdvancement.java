package com.darkbladenemo.cobblemoncharms.tick;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.stats.CobblemonStats;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.darkbladenemo.cobblemoncharms.advancement.ModAdvancement;
import com.darkbladenemo.cobblemoncharms.common.config.Config;
import com.darkbladenemo.cobblemoncharms.common.event.TypeCharmAdvancementEvents;
import com.darkbladenemo.cobblemoncharms.common.util.CompatUtils;
import com.darkbladenemo.cobblemoncharms.compat.cobbreeding.CobbreedingCompat;
import com.darkbladenemo.cobblemoncharms.init.ModItems;
import com.darkbladenemo.cobblemoncharms.utils.AdvancementUtils;
import com.darkbladenemo.cobblemoncharms.utils.ItemGiveUtils;
import com.darkbladenemo.cobblemoncharms.utils.PokedexRegionUtils;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.ItemStack;

public class HandleAdvancement {

    private static ResourceLocation capturedStatId = null;
    private static boolean capturedStatUnavailable = false;

    public static void checkAdvancements(MinecraftServer server) {
        if (CompatUtils.isCobbreedingLoaded()) {
            CobbreedingCompat.tick(server);
        }
        server.getPlayerList().getPlayers().forEach(player -> {
            grantRootAdvancement(player);
            checkShinyCharmThreshold(player);
            checkCatchCharmThreshold(player);
            checkExpCharmThreshold(player);
            checkOvalCharmThreshold(player);
            checkRegionCompletions(player);
            TypeCharmAdvancementEvents.checkAllTypeCharmsForPlayer(player);
        });
    }

    private static void checkRegionCompletions(ServerPlayer player) {
        for (ModAdvancement adv : ModAdvancement.values()) {
            String region = adv.getRegionKey();
            if (region == null || region.equals("national")) continue;
            if (!PokedexRegionUtils.isRegionCompleted(player, region)) continue;
            AdvancementUtils.grantAdvancement(player, adv.getAdvancement(player.serverLevel()));
        }
    }

    private static void grantRootAdvancement(ServerPlayer player) {
        AdvancementHolder root = ModAdvancement.ROOT.getAdvancement(player.serverLevel());
        AdvancementUtils.grantAdvancement(player, root);
    }

    private static void checkShinyCharmThreshold(ServerPlayer player) {
        if (!Config.ENABLE_SHINY_CHARM.get()) return;

        AdvancementHolder advancement = ModAdvancement.SHINY_CHARM.getAdvancement(player.serverLevel());
        if (advancement == null) return;
        if (player.getAdvancements().getOrStartProgress(advancement).isDone()) return;

        double threshold = Config.SHINY_CHARM_DEX_THRESHOLD.get();
        String completedRegion = null;
        boolean qualifies = PokedexRegionUtils.hasReachedThreshold(player, "national", threshold);
        if (!qualifies && Config.SHINY_CHARM_REGIONAL_DEX.get()) {
            completedRegion = findCompletedRegion(player);
            qualifies = completedRegion != null;
        }
        if (!qualifies) return;

        boolean newlyGranted = AdvancementUtils.grantAdvancement(player, advancement);
        if (newlyGranted && Config.GRANT_CHARM_ON_ADVANCEMENT.get() && Config.GRANT_SHINY_CHARM_ON_ADVANCEMENT.get()) {
            giveShinyCharm(player, threshold, completedRegion);
        }
    }

    private static String findCompletedRegion(ServerPlayer player) {
        for (ModAdvancement adv : ModAdvancement.values()) {
            String region = adv.getRegionKey();
            if (region == null || region.equals("national")) continue;
            if (PokedexRegionUtils.isRegionCompleted(player, region)) return region;
        }
        return null;
    }

    private static void checkCatchCharmThreshold(ServerPlayer player) {
        if (!Config.ENABLE_CATCH_CHARM.get()) return;
        if (capturedStatUnavailable) return;

        if (capturedStatId == null) {
            try {
                capturedStatId = CobblemonStats.getStat(CobblemonStats.CAPTURED);
            } catch (NullPointerException e) {
                capturedStatUnavailable = true;
                return;
            }
        }

        int captured = player.getStats().getValue(Stats.CUSTOM.get(capturedStatId));
        if (captured < Config.CATCH_CHARM_REQUIRED_CAPTURES.get()) return;

        AdvancementHolder catchCharmAdvancement =
                ModAdvancement.CATCH_CHARM.getAdvancement(player.serverLevel());

        AdvancementUtils.grantAdvancement(player, catchCharmAdvancement);
    }

    private static void checkExpCharmThreshold(ServerPlayer player) {
        if (!Config.ENABLE_EXP_CHARM.get()) return;

        AdvancementHolder advancement = ModAdvancement.EXP_CHARM.getAdvancement(player.serverLevel());
        if (advancement == null) return;
        if (player.getAdvancements().getOrStartProgress(advancement).isDone()) return;

        int required = Math.min(
                Config.EXP_CHARM_REQUIRED_LEVEL.get(),
                Cobblemon.INSTANCE.getConfig().getMaxPokemonLevel());

        for (Pokemon pokemon : Cobblemon.INSTANCE.getStorage().getParty(player)) {
            if (pokemon.getLevel() >= required) {
                AdvancementUtils.grantAdvancement(player, advancement);
                return;
            }
        }
    }

    private static void checkOvalCharmThreshold(ServerPlayer player) {
        if (!Config.ENABLE_OVAL_CHARM.get() || !CompatUtils.isCobbreedingLoaded()) return;
        AdvancementHolder adv = ModAdvancement.OVAL_CHARM.getAdvancement(player.serverLevel());
        if (adv == null || player.getAdvancements().getOrStartProgress(adv).isDone()) return;

        int hatched = Cobblemon.INSTANCE.getPlayerDataManager()
                .getGenericData(player).getAdvancementData().getTotalEggsHatched();
        if (hatched < Config.OVAL_CHARM_REQUIRED_HATCHES.get()) return;
        AdvancementUtils.grantAdvancement(player, adv);
    }

    private static void giveShinyCharm(ServerPlayer player, double threshold, String region) {
        ItemStack charm = new ItemStack(ModItems.SHINY_CHARM.get()); // Fabric: ModItems.SHINY_CHARM

        if (region != null) {
            ItemGiveUtils.giveOrDrop(player, charm, "message.cobblemoncharms.shiny_charm_awarded_region",
                    Component.translatable("cobblemon.ui.pokedex.region." + region));
        } else if (threshold >= 100.0) {
            ItemGiveUtils.giveOrDrop(player, charm, "message.cobblemoncharms.shiny_charm_awarded_full");
        } else {
            ItemGiveUtils.giveOrDrop(player, charm, "message.cobblemoncharms.shiny_charm_awarded_threshold",
                    String.format("%.0f", threshold));
        }
    }
}