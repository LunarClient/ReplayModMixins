package com.moonsworth.lunar.replay.modern.replaymod.mixin;

import com.replaymod.pathing.player.RealtimeTimelinePlayer;
import com.replaymod.simplepathing.gui.GuiPathing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiPathing.class)
public interface GuiPathingAccessor_Replay_ReplayMod {

    @Accessor("player")
    RealtimeTimelinePlayer lunar$replaymod$getPlayer();
}
