package com.moonsworth.lunar.replaymod.forge.v1_12.mixin;

import com.moonsworth.lunar.client.gui.notification.Anchor;
import com.moonsworth.lunar.client.gui.notification.PopupManager;
import com.moonsworth.lunar.client.gui.notification.PopupType;
import com.moonsworth.lunar.client.lang.SelfTranslatable;
import com.moonsworth.lunar.client.management.Singletons;
import com.replaymod.core.ReplayMod;
import com.replaymod.core.Setting;
import com.replaymod.core.SettingsRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ReplayMod.class)
public abstract class ReplayModMixin_v1_12 implements SelfTranslatable {

    @Shadow
    public abstract SettingsRegistry getSettingsRegistry();

    @Inject(
            method = "printToChat",
            at = @At("HEAD"),
            cancellable = true
    )
    private void ichor$printToChat(boolean warning, String alert, Object[] text, CallbackInfo ci) {
        if (this.getSettingsRegistry().get(Setting.NOTIFICATIONS)) {
            Singletons.ifPresent(PopupManager.INSTANCE, m -> m.create(b -> b
                    .type(warning ? PopupType.WARNING : PopupType.INFO)
                    .title(get("replaymod.title"))
                    .message(get(alert, text))
                    .anchor(Anchor.BOTTOM_RIGHT)));
            ci.cancel();
        }
    }

    @Override
    public String getLanguagePath() {
        return "replaymod";
    }
}
