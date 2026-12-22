package com.moonsworth.lunar.replay.modern.replaymod;

import com.moonsworth.lunar.client.external.replaymod.CosmeticInstance;
import com.moonsworth.lunar.client.feature.mod.replaymod.ReplayMod;
import com.moonsworth.lunar.client.management.managers.ModManager;
import com.moonsworth.lunar.client.options.Option;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/** What the ReplayMod mixins and the link tell each other. Public because mixin bodies run inside ReplayMod's classes. */
public final class ReplayModRuntimeState {

    public static boolean recordingStopped;
    public static boolean recordingPaused;
    public static boolean recordedThisSession;
    public static boolean hasInputOverlayOpen;
    // Not a boolean because I think you can have multiple of these open.
    public static int savingReplayOpen;
    /** Ticks since the game started, for the panorama behind ReplayMod's screens. */
    public static int panoramaTimer;
    public static final Map<String, Option> optionsToRegister = new HashMap<>();
    public static @Nullable CosmeticInstance cosmeticInstance;

    private ReplayModRuntimeState() {}

    /** @return whether Lunar's ReplayMod feature exists and is on */
    public static boolean isFeatureEnabled() {
        return ModManager.getOptMod(ReplayMod.class).map(ReplayMod::isEnabled).orElse(false);
    }
}
