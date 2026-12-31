package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.lunarclient.gameipc.browser.v1.OpenUrlRequest;
import com.moonsworth.lunar.bridge.BridgeManager;
import com.moonsworth.lunar.client.util.BrowserUtil;
import com.replaymod.core.versions.MCVer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import java.net.URI;

@Mixin(MCVer.class)
public class MCVerMixin_Replay_ReplayMod {

    /**
     * Use bridge check.
     *
     * @author Tre
     * @reason ReplayMod looks for OptiFine by reflection, which Lunar's bridge answers.
     */
    @Overwrite
    public static boolean hasOptifine() {
        return BridgeManager.getOptiFine().isPresent();
    }

    /**
     * Use our own url open'er
     *
     * @author Tre
     * @reason Links open in Lunar's browser handling.
     */
    @Overwrite
    public static void openURL(URI url) {
        BrowserUtil.openURL(url, OpenUrlRequest.Initiator.INITIATOR_UNSPECIFIED);
    }
}
