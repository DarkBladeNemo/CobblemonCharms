package com.darkbladenemo.cobblemoncharms.compat.cobbreeding;

import com.cobblemon.mod.common.block.entity.PokemonPastureBlockEntity;
import com.darkbladenemo.cobblemoncharms.common.util.CharmMultiplierUtils;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

public final class CobbreedingCompat {
    private record Applied(int base, int applied) {}
    private static final Map<Object, Applied> TRACKED = new WeakHashMap<>();
    private static Field registryField;
    private static Method getTicks, setTicks;
    private static boolean ready, disabled;
    private static final Logger LOGGER = LogUtils.getLogger();

    /** Call about once per second (e.g. from HandleAdvancement's loop), only if Cobbreeding is loaded. */
    public static void tick(MinecraftServer server) {
        if (disabled) return;
        if (TRACKED.isEmpty() && server.getPlayerList().getPlayers().stream()
                .noneMatch(p -> CharmMultiplierUtils.getOvalMultiplier(p) > 1.0f)) return;
        try {
            init();
            Map<?, ?> registry = (Map<?, ?>) registryField.get(null);
            for (Map.Entry<?, ?> e : new ArrayList<>(registry.entrySet())) {
                if (!(e.getKey() instanceof BlockPos pos)) continue;
                float speed = 1.0f;
                PokemonPastureBlockEntity pasture = findPasture(server, pos);
                if (pasture != null && pasture.getOwnerId() != null) {
                    ServerPlayer owner = server.getPlayerList().getPlayer(pasture.getOwnerId());
                    if (owner != null) {
                        speed = CharmMultiplierUtils.getOvalMultiplier(owner);
                    }
                }
                apply(e.getValue(), speed);
            }
        } catch (ReflectiveOperationException | LinkageError ex) {
            disabled = true;
            LOGGER.error("Disabling Cobbreeding integration; its API changed or is missing.", ex);
        } catch (RuntimeException ex) {
            LOGGER.warn("Cobbreeding integration pass failed; will retry.", ex);
        }
    }

    private static void apply(Object data, float speed) throws ReflectiveOperationException {
        int current = (Integer) getTicks.invoke(data);
        Applied prev = TRACKED.get(data);
        int base = (prev != null && prev.applied() == current) ? prev.base() : current;
        int floor = Math.min(base, 20);
        int target = speed > 1.0f ? Math.max(floor, (int) Math.ceil(base / (double) speed)) : base;

        if (target != current) {
            setTicks.invoke(data, target);
            LOGGER.debug("Oval Charm: pasture breeding timer {} -> {} ticks", current, target);
        }
        if (target == base) TRACKED.remove(data); else TRACKED.put(data, new Applied(base, target));
    }

    private static PokemonPastureBlockEntity findPasture(MinecraftServer server, BlockPos pos) {
        int cx = pos.getX() >> 4, cz = pos.getZ() >> 4;
        for (ServerLevel level : server.getAllLevels()) {
            LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
            if (chunk == null) continue;
            if (chunk.getBlockEntity(pos) instanceof PokemonPastureBlockEntity p) return p;
        }
        return null;
    }

    private static void init() throws ReflectiveOperationException {
        if (ready) return;
        Class<?> c = Class.forName("ludichat.cobbreeding.PastureBreedingData");
        registryField = c.getField("registry");
        getTicks = c.getMethod("getRequiredTicks");
        setTicks = c.getMethod("setRequiredTicks", int.class);
        ready = true;
    }
}
