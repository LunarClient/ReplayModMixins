package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moonsworth.lunar.bridge.client.gui.ScreenInjectorBridge;
import com.moonsworth.lunar.client.gui.framework.mainmenu.MainMenuBaseLCUI;
import com.moonsworth.lunar.ichor.annotation.On;
import com.replaymod.replay.handler.GuiHandler;
import net.minecraft.client.gui.components.AbstractWidget_v1_16_1;
import net.minecraft.client.gui.components.AbstractWidget_v1_20_0;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Iterator;

import static com.moonsworth.lunar.on.MC.*;

@Mixin(GuiHandler.class)
public class GuiHandlerReplayMixin_Replay_ReplayMod {

    // The pause menu's options button gets half the row, so ReplayMod's exit button fits beside it
    @On(max = v1_18_2)
    @ModifyConstant(method = "injectIntoIngameMenu", constant = @Constant(intValue = 204))
    public int lunar$replaymod$optionsWidth$v1_16_5(int constant) {
        return 98;
    }

    @On(min = v1_19_4, max = v1_19_4)
    @WrapOperation(
            method = "injectIntoIngameMenu",
            at = @At(value = "INVOKE", target = "Ljava/util/Iterator;next()Ljava/lang/Object;")
    )
    public Object lunar$replaymod$optionsWidth$v1_19_4(Iterator<?> instance, Operation original) {
        Object next = original.call(instance);
        if (next instanceof AbstractWidget_v1_16_1 widget
                && widget.getMessage().equals(Component.translatable$v1_19_pre("menu.options"))) {
            widget.setWidth(98);
        }
        return next;
    }

    @On(min = v1_20_1)
    @WrapOperation(
            method = "injectIntoIngameMenu",
            at = @At(value = "INVOKE", target = "Ljava/util/Iterator;next()Ljava/lang/Object;")
    )
    public Object lunar$replaymod$optionsWidth$v1_20_1(Iterator<?> instance, Operation original) {
        Object next = original.call(instance);
        if (next instanceof AbstractWidget_v1_20_0 widget
                && widget.getMessage().equals(Component.translatable$v1_19_pre("menu.options"))) {
            widget.setWidth(98);
        }
        return next;
    }

    @ModifyConstant(method = "injectIntoIngameMenu", constant = @Constant(stringValue = "replaymod.gui.exit"))
    public String lunar$replaymod$exitTranslation(String constant) {
        return I18n.get(constant);
    }

    // Lunar's main menu and the multiplayer screen are the only screens that leave a replay's connection alone
    @Inject(method = "ensureReplayStopped", at = @At("HEAD"), cancellable = true)
    public void lunar$replaymod$ensureReplayStopped(Screen screen, CallbackInfo ci) {
        boolean lunarMainMenu = screen instanceof ScreenInjectorBridge injector
                && injector.getCustomScreen() instanceof MainMenuBaseLCUI;
        if (!lunarMainMenu && !(screen instanceof JoinMultiplayerScreen)) {
            ci.cancel();
        }
    }
}
