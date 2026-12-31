package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.moonsworth.lunar.bridge.Bridge;
import com.moonsworth.lunar.client.external.replaymod.LunarSettingKeys;
import com.moonsworth.lunar.ichor.annotation.On;
import com.replaymod.core.SettingsRegistry;
import com.replaymod.core.events.SettingsChangedCallback;
import com.replaymod.lib.de.johni0702.minecraft.gui.versions.callbacks.InitScreenCallback;
import net.minecraft.client.gui.components.AbstractButton_v1_16_1;
import net.minecraft.client.gui.components.AbstractButton_v1_21_11;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

import static com.moonsworth.lunar.on.MC.*;

@Mixin(SettingsRegistry.class)
public class SettingsRegistryMixin_Replay_ReplayMod {

    @Shadow
    public Map<SettingsRegistry.SettingKey<?>, Object> settings;

    // ReplayMod saves its settings when they change; Lunar stores them in its own options, so this only has to
    // re-run the button injection ReplayMod's own settings screen close would have triggered.
    @Inject(method = "save", at = @At("HEAD"), cancellable = true)
    private void lunar$replaymod$save(CallbackInfo ci) {
        Screen screen = (Screen) (Object) Bridge.mc().bridge$getCurrentScreen();
        if (screen instanceof SelectWorldScreen || screen instanceof JoinMultiplayerScreen) {
            ((InitScreenCallback) InitScreenCallback.EVENT.invoker()).initScreen(
                    screen,
                    CURRENT >= v1_21_11 ? lunar$replaymod$buttons$v1_21_11(screen) : lunar$replaymod$buttons$v1_16_5(screen)
            );
        }
        ci.cancel();
    }

    @On(max = v1_21_10)
    @Unique
    private static Collection<?> lunar$replaymod$buttons$v1_16_5(Screen screen) {
        return screen.children().stream()
                .filter(child -> child instanceof AbstractButton_v1_16_1)
                .collect(Collectors.toList());
    }

    @On(min = v1_21_11)
    @Unique
    private static Collection<?> lunar$replaymod$buttons$v1_21_11(Screen screen) {
        return screen.children().stream()
                .filter(child -> child instanceof AbstractButton_v1_21_11)
                .collect(Collectors.toList());
    }

    @Inject(method = "register()V", at = @At("HEAD"), cancellable = true)
    private void lunar$replaymod$register(CallbackInfo ci) {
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
     * @reason Lunar's options hold ReplayMod's settings.
     */
    @Overwrite
    @SuppressWarnings("unchecked")
    public <T> T get(SettingsRegistry.SettingKey<T> key) {
        if (!(key instanceof LunarSettingKeys)) {
            throw new IllegalArgumentException("Lunar Setting " + key + " unknown.");
        }
        settings.put(key, ((LunarSettingKeys) key).getOption().get());
        if (!settings.containsKey(key)) {
            throw new IllegalArgumentException("Setting " + key + " unknown.");
        }
        return (T) settings.get(key);
    }

    /**
     * @author Tre
     * @reason Lunar's options hold ReplayMod's settings.
     */
    @Overwrite
    @SuppressWarnings("unchecked")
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
        ((SettingsChangedCallback) SettingsChangedCallback.EVENT.invoker())
                .onSettingsChanged((SettingsRegistry) (Object) this, key);
    }
}
