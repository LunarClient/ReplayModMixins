package com.moonsworth.lunar.replaymod.forge.v1_12.mixin;

import com.moonsworth.lunar.client.external.replaymod.LunarSettingKeys;
import com.moonsworth.lunar.client.feature.FeatureOptions;
import com.moonsworth.lunar.client.feature.mod.replaymod.ReplayMod;
import com.moonsworth.lunar.client.management.Managers;
import com.moonsworth.lunar.client.management.managers.ModManager;
import com.moonsworth.lunar.client.options.Option;
import com.moonsworth.lunar.client.feature.FeatureTraits;
import com.moonsworth.lunar.replaymod.forge.v1_12.link.ReplayModGuiLink_v1_12;
import com.replaymod.core.SettingsRegistry;
import org.intellij.lang.annotations.Subst;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(SettingsRegistry.SettingKeys.class)
public class SettingKeysMixin_v1_12<T> implements LunarSettingKeys {

    @Final
    @Shadow private T defaultValue;
    @Subst("optionId")
    @Final
    @Shadow private String key;
    private Option lunar$option;
    private boolean lunar$wasPreInit = false;

    @Override
    public Option getOption() {
        if (lunar$option == null) {
            if (ModManager.getMod(ReplayMod.class) == null) {
                lunar$option = lunar$createOption(true);
            } else {
                FeatureOptions featureOptions = ModManager.getModOrThrow(ReplayMod.class).getOrThrow(FeatureTraits.OPTIONS);
                lunar$option = featureOptions.getOptions().stream().filter(option1 -> option1.getId().startsWith(key)).findFirst().orElseGet(() -> {
                    Option option1 = lunar$createOption(false);
                    featureOptions.getTopOptions().add(option1);
                    return option1;
                });
            }
        } else if (lunar$wasPreInit) {
            if (Managers.hasManager(ModManager.class)) {
                lunar$option = ReplayModGuiLink_v1_12.getOptionsToRegister()
                        .getOrDefault(lunar$option.getId(), lunar$option);
                lunar$wasPreInit = false;
            }
        }
        return lunar$option;
    }

    private Option lunar$createOption(boolean preInit) {
        Option option = createUnitializedOption(defaultValue, key);
        if (preInit) {
            lunar$wasPreInit = true;
            ReplayModGuiLink_v1_12.getOptionsToRegister().put(option.getId(), option);
        }
        return option;
    }
}
