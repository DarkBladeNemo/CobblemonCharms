package com.darkbladenemo.cobblemoncharms.mixin;

import com.cobblemon.mod.common.config.CobblemonConfig;
import com.darkbladenemo.cobblemoncharms.compat.cobbreeding.EggShinyHook;
import kotlin.Pair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "ludichat.cobbreeding.BreedingUtilities", remap = false)
public abstract class BreedingUtilitiesMixin {

    @Inject(method = "calcShiny(Lkotlin/Pair;)Ljava/lang/Boolean;",
            at = @At("HEAD"), remap = false, require = 0)
    private void cobblemoncharms$captureParents(Pair<?, ?> parents, CallbackInfoReturnable<Boolean> cir) {
        EggShinyHook.setParents(parents);
    }

    @Redirect(method = "calcShiny(Lkotlin/Pair;)Ljava/lang/Boolean;",
            at = @At(value = "INVOKE",
                    target = "Lcom/cobblemon/mod/common/config/CobblemonConfig;getShinyRate()F",
                    remap = false),
            remap = false, require = 0)
    private float cobblemoncharms$boostEggShinyRate(CobblemonConfig config) {
        return EggShinyHook.adjustCurrent(config.getShinyRate());
    }

    @Inject(method = "calcShiny(Lkotlin/Pair;)Ljava/lang/Boolean;",
            at = @At("RETURN"), remap = false, require = 0)
    private void cobblemoncharms$clearParents(Pair<?, ?> parents, CallbackInfoReturnable<Boolean> cir) {
        EggShinyHook.clearParents();
    }
}