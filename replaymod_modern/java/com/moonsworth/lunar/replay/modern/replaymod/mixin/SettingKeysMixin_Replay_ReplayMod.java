package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.moonsworth.lunar.client.external.replaymod.LunarSettingKeys;
import com.moonsworth.lunar.client.feature.FeatureOptions;
import com.moonsworth.lunar.client.feature.FeatureTraits;
import com.moonsworth.lunar.client.feature.mod.replaymod.ReplayMod;
import com.moonsworth.lunar.client.management.Managers;
import com.moonsworth.lunar.client.management.managers.ModManager;
import com.moonsworth.lunar.client.options.Option;
import com.moonsworth.lunar.replay.modern.replaymod.ReplayModRuntimeState;
import com.replaymod.core.SettingsRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(SettingsRegistry.SettingKeys.class)
public class SettingKeysMixin_Replay_ReplayMod<T> implements LunarSettingKeys {

    @Shadow
    public T defaultValue;

    @Shadow
    public String key;

    @Unique
    private Option lunar$replaymod$option;

    @Unique
    private boolean lunar$replaymod$wasPreInit;

    @Override
    public Option getOption() {
        if (lunar$replaymod$option == null) {
            ReplayMod replayMod = ModManager.getMod(ReplayMod.class);
            if (replayMod == null) {
                lunar$replaymod$option = lunar$replaymod$createOption(true);
            } else {
                FeatureOptions featureOptions = replayMod.getOrThrow(FeatureTraits.OPTIONS);
                lunar$replaymod$option = featureOptions.getOptions().stream()
                        .filter(candidate -> candidate.getId().startsWith(key))
                        .findFirst()
                        .orElseGet(() -> {
                            Option created = lunar$replaymod$createOption(false);
                            // getOptions() is a copy, only the top options keep what is added
                            featureOptions.getTopOptions().add(created);
                            return created;
                        });
            }
        } else if (lunar$replaymod$wasPreInit && Managers.hasManager(ModManager.class)) {
            lunar$replaymod$option = ReplayModRuntimeState.optionsToRegister
                    .getOrDefault(lunar$replaymod$option.getId(), lunar$replaymod$option);
            lunar$replaymod$wasPreInit = false;
        }
        return lunar$replaymod$option;
    }

    @Unique
    private Option lunar$replaymod$createOption(boolean preInit) {
        Option option = createUnitializedOption(defaultValue, key);
        if (preInit) {
            lunar$replaymod$wasPreInit = true;
            ReplayModRuntimeState.optionsToRegister.put(option.getId(), option);
        }
        return option;
    }
}
