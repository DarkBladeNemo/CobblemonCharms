package com.darkbladenemo.cobblemoncharms.mixin;

import com.mojang.logging.LogUtils;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class CobbreedingMixinPlugin implements IMixinConfigPlugin {
    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onLoad(String mixinPackage) {
        LOGGER.info("Cobbreeding Mixin Plugin loaded!");
    }
    public String getRefMapperConfig() { return null; }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String path = targetClassName.replace('.', '/') + ".class";
        return getClass().getClassLoader().getResource(path) != null;
    }
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    public List<String> getMixins() { return null; }
    public void preApply(String t, ClassNode c, String m, IMixinInfo i) {}
    public void postApply(String t, ClassNode c, String m, IMixinInfo i) {}
}