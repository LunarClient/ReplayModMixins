package com.moonsworth.lunar.fabric.replaymod.metamixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import java.util.List;

// By name, so one copy covers every ReplayMod build: the method it replaces is the same in all of them
@Mixin(targets = "com.replaymod.core.ReplayModNonMMLauncher")
public class ReplayModNonMMLauncherMixin {

    /**
     * @reason Nuke the original method's usage of Log4J loggers.
     * @author jado
     * @see com.moonsworth.fabric.ichor.ReplayModMixinConfigPluginIchor
     */
    @Overwrite
    public List<String> getMixins() {
        try {
            if (!lunar$hasClass("com.chocohead.mm.Plugin")) {
                ((Runnable) Class.forName("com.replaymod.core.ReplayModMMLauncher").getConstructor().newInstance())
                        .run();
            }
            return null;
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static boolean lunar$hasClass(String name) {
        return Thread.currentThread().getContextClassLoader().getResource(name.replace('.', '/') + ".class") != null;
    }
}
