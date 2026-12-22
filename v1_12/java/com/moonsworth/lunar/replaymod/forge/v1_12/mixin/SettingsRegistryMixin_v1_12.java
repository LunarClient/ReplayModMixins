package com.moonsworth.lunar.replaymod.forge.v1_12.mixin;

import com.moonsworth.lunar.client.external.replaymod.LunarSettingKeys;
import com.replaymod.core.SettingsRegistry;
import com.replaymod.core.events.SettingsChangedCallback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(SettingsRegistry.class)
public class SettingsRegistryMixin_v1_12 {

    @Shadow public Map<SettingsRegistry.SettingKey<?>, Object> settings;

    @Inject(
            method = "save",
            at = @At("HEAD"),
            cancellable = true
    )
    public void ichor$save(CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(
            method = "register()V",
            at = @At("HEAD"),
            cancellable = true
    )
    public void ichor$register(CallbackInfo ci) {
        ci.cancel();
    }

    /**
     * ReplayMod.<init> calls {@code SettingsRegistry.register(Setting.class)}
     * (the {@code (Ljava/lang/Class;)V} overload), which reflects over the
     * passed class's static SettingKey fields and forwards each to the
     * single-arg {@code register(SettingKey)} — that overload is
     * {@code @Overwrite}n below to throw on any non-{@code LunarSettingKeys}
     * key, so without this cancel the very first vanilla Setting.class
     * blows up ReplayMod init under v1_12 forge+replaymod. Cancel here so
     * we never enter the reflective walk.
     */
    @Inject(
            method = "register(Ljava/lang/Class;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    public void ichor$registerClass(Class<?> clazz, CallbackInfo ci) {
        ci.cancel();
    }

    /**
     * @author Tre
     * @reason We don't wanna use their settings.
     */
    @Overwrite
    public void register(SettingsRegistry.SettingKey<?> key) {
        if (!(key instanceof LunarSettingKeys)) {
            throw new IllegalArgumentException("Lunar Setting " + key + " unknown.");
        }
        Object value = ((LunarSettingKeys) key).getOption().get();
        settings.put(key, value);
    }

    /**
     * @author Tre
     */
    @Overwrite
    public <T> T get(SettingsRegistry.SettingKey<T> key) {
        if (!(key instanceof LunarSettingKeys)) {
            // ReplayMod sibling modules (e.g. SimplePathing) read their own
            // settings via get(SettingKey) after init.
            return (T) key.getDefault();
        }
        settings.put(key, ((LunarSettingKeys) key).getOption().get());
        if (!settings.containsKey(key)) {
            throw new IllegalArgumentException("Setting " + key + " unknown.");
        }
        return (T) settings.get(key);
    }

    /**
     * @author Tre
     */
    @Overwrite
    public <T> void set(SettingsRegistry.SettingKey<T> key, T value) {
        if (!(key instanceof LunarSettingKeys)) {
            throw new IllegalArgumentException("Lunar Setting " + key + " unknown.");
        }
        Object defaultValue = key.getDefault();
        if (!(defaultValue instanceof Boolean || defaultValue instanceof Integer
                || defaultValue instanceof Double || defaultValue instanceof String)) {
            throw new IllegalArgumentException("Default type " + defaultValue.getClass() + " not supported.");
        }
        ((LunarSettingKeys) key).getOption().update(value);
        settings.put(key, value);
        SettingsChangedCallback.EVENT.invoker().onSettingsChanged((SettingsRegistry) (Object) this, key);
    }
}
