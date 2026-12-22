package com.moonsworth.lunar.replay.modern.replaymod;

import com.google.auto.service.AutoService;
import com.google.protobuf.Any;
import com.moonsworth.ichor.merge.replaymod.Replaymod;
import com.moonsworth.lunar.bridge.Bridge;
import com.moonsworth.lunar.bridge.client.gui.GuiScreenBridge;
import com.moonsworth.lunar.bridge.client.settings.KeyBindingBridge;
import com.moonsworth.lunar.bridge.util.ResourceLocationBridge;
import com.moonsworth.lunar.client.event.EventBus;
import com.moonsworth.lunar.client.event.impl.input.EventScrollSwapItem;
import com.moonsworth.lunar.client.event.impl.internal.EventModUpdate;
import com.moonsworth.lunar.client.event.impl.world.EventTick;
import com.moonsworth.lunar.client.external.replay.ReplayModLink;
import com.moonsworth.lunar.client.external.replaymod.CosmeticInstance;
import com.moonsworth.lunar.client.logger.Logger;
import com.moonsworth.lunar.client.management.Managers;
import com.moonsworth.lunar.client.management.managers.CosmeticManager;
import com.moonsworth.lunar.ichor.annotation.On;
import com.moonsworth.lunar.replay.modern.replaymod.mixin.ConnectionEventHandlerAccessor_Replay_ReplayMod;
import com.moonsworth.lunar.replay.modern.replaymod.mixin.GuiRecordingControlsAccessor_Replay_ReplayMod;
import com.moonsworth.lunar.replay.modern.replaymod.mixin.PacketListenerAccessor_Replay_ReplayMod;
import com.replaymod.core.ReplayMod;
import com.replaymod.core.versions.MCVer;
import com.replaymod.editor.gui.MarkerProcessor;
import com.replaymod.lib.de.johni0702.minecraft.gui.utils.EventRegistrations;
import com.replaymod.recording.ReplayModRecording;
import com.replaymod.recording.ServerInfoExt;
import com.replaymod.recording.Setting;
import com.replaymod.recording.gui.GuiRecordingControls;
import com.replaymod.recording.handler.ConnectionEventHandler;
import com.replaymod.recording.packet.PacketListener;
import com.replaymod.render.hooks.EntityRendererHandler;
import com.replaymod.replay.InputReplayTimer_v2_6_14_v1_16_5;
import com.replaymod.replay.InputReplayTimer_v2_6_17_v1_20_6;
import com.replaymod.replay.ReplayHandler;
import com.replaymod.replay.ReplayModReplay;
import com.replaymod.replay.events.ReplayClosedCallback;
import com.replaymod.replay.events.ReplayOpenedCallback;
import com.replaymod.replay.gui.overlay.GuiReplayOverlay;
import com.replaymod.replay.gui.screen.GuiReplayViewer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.moonsworth.lunar.on.MC.*;

/**
 * Lunar's side of ReplayMod: what the recording indicator, the main menu, the keybinds and the ReplayMod feature ask
 * ReplayMod. Built once by {@link ReplayModLink#get()}, and it registers the listeners that keep that state.
 */
@AutoService(ReplayModLink.class)
public class ReplayModLinkImpl extends EventRegistrations implements ReplayModLink {

    private static final Set<Class<?>> HIDE_BRAND_ON = Set.of(GuiReplayViewer.class, GuiReplayOverlay.class);

    public ReplayModLinkImpl() {
        EventBus.getBus().register(EventTick.class, e -> ReplayModRuntimeState.panoramaTimer++);
        EventBus.getBus().register(EventModUpdate.class, e -> {
            if (!(e.getMod() instanceof com.moonsworth.lunar.client.feature.mod.replaymod.ReplayMod)) {
                return;
            }
            if (e.isNewState()) {
                startRecordingForFeature();
            } else {
                stopRecordingForFeature();
            }
        });
        EventBus.getBus().register(EventScrollSwapItem.class, e -> {
            if (this.isViewingReplay()) {
                int scroll = (int) (e.getDirection() * 120);
                if (CURRENT >= v1_20_2) {
                    handleScroll$v1_20_2(scroll);
                } else if (Replaymod.CURRENT >= Replaymod.v2_6_20) {
                    handleScrollInstance$v1_16_5(scroll);
                } else {
                    handleScroll$v1_16_5(scroll);
                }
                e.setCancelled(true);
            }
        });
        on(ReplayOpenedCallback.EVENT, (ReplayOpenedCallback) replayHandler -> {
            UUID uuid = Bridge.mc().bridge$getSession().bridge$getId();
            CosmeticManager manager = Managers.getManager(CosmeticManager.class);
            if (manager != null) {
                ReplayModRuntimeState.cosmeticInstance = new CosmeticInstance(
                        new HashSet<>(manager.getItems()),
                        new HashMap<>(manager.getCosmeticEntryMap())
                );
                manager.copyCosmeticData(uuid, HOLDER_UUID);
            }
        });
        on(ReplayClosedCallback.EVENT, (ReplayClosedCallback) replayHandler -> {
            CosmeticInstance cosmeticInstance = ReplayModRuntimeState.cosmeticInstance;
            if (cosmeticInstance == null) {
                return;
            }
            UUID uuid = Bridge.mc().bridge$getSession().bridge$getId();
            CosmeticManager manager = Managers.getManager(CosmeticManager.class);
            if (manager != null) {
                manager.getItems().clear();
                manager.getItems().addAll(cosmeticInstance.items());
                manager.getCosmeticEntryMap().clear();
                manager.getCosmeticEntryMap().putAll(cosmeticInstance.entryMap());
                manager.copyCosmeticData(HOLDER_UUID, uuid);
                manager.sync();
            }
        });
        register();
    }

    @Override
    public void handleMainMenuButton() {
        new GuiReplayViewer(ReplayModReplay.instance).display();
    }

    @Override
    public boolean isViewingReplay() {
        return ReplayModReplay.instance.getReplayHandler() != null;
    }

    @Override
    public boolean isRecordingStopped() {
        return ReplayModRuntimeState.recordingStopped;
    }

    @Override
    public boolean isRecordingPaused() {
        return ReplayModRuntimeState.recordingPaused;
    }

    @Override
    public boolean isReplayPaused() {
        return ReplayModReplay.instance.getReplayHandler().getReplaySender().paused();
    }

    @Override
    public boolean isRecording() {
        return packetListener() != null && !isRecordingStopped();
    }

    @Override
    public boolean showRecordingIndicator() {
        return ReplayMod.instance.getSettingsRegistry().get(Setting.INDICATOR);
    }

    @Override
    public ResourceLocationBridge getReplayModTexture() {
        return (ResourceLocationBridge) (Object) ReplayMod.TEXTURE;
    }

    @Override
    public int getTextureSize() {
        return ReplayMod.TEXTURE_SIZE;
    }

    @Override
    public void handleAssetPacket(Any packet) {
        PacketListener packetListener = packetListener();
        if (packetListener == null) {
            return;
        }

        packetListener.save(new ReplayModPacket(packet));
    }

    @Override
    public boolean shouldRenderBrand(GuiScreenBridge guiScreenBridge) {
        if (ReplayModRuntimeState.hasInputOverlayOpen) {
            return false;
        }
        return !HIDE_BRAND_ON.contains(guiScreenBridge.getClass());
    }

    @Override
    public Set<KeyBindingBridge> getKeyBindings() {
        return ReplayMod.instance.getKeyBindingRegistry()
                .getBindings()
                .values()
                .stream()
                .map(binding -> (KeyBindingBridge) (Object) binding.keyBinding)
                .collect(Collectors.toSet());
    }

    /** Resumes a previously paused recording. Does nothing without a paused recording. */
    @Override
    public void resumeRecording() {
        PacketListener packetListener = packetListener();
        if (packetListener == null) {
            return;
        }
        packetListener.addMarker(MarkerProcessor.MARKER_NAME_END_CUT);
        GuiRecordingControlsAccessor_Replay_ReplayMod controls = controls();
        controls.lunar$replaymod$setPaused(false);
        controls.lunar$replaymod$updateState();
        Managers.ifPresent(CosmeticManager.class, CosmeticManager::sync);
    }

    /** Starts a new recording. */
    @Override
    public void startRecording() {
        PacketListener packetListener = packetListener();
        if (packetListener == null) {
            return;
        }
        GuiRecordingControlsAccessor_Replay_ReplayMod controls = controls();
        controls.lunar$replaymod$setPaused(false);
        packetListener.addMarker(MarkerProcessor.MARKER_NAME_END_CUT);
        ReplayMod.instance.printInfoToChat("replaymod.chat.recordingstarted");
        controls.lunar$replaymod$setStopped(false);
        controls.lunar$replaymod$updateState();
        Managers.ifPresent(CosmeticManager.class, CosmeticManager::sync);
    }

    /** Stops an ongoing recording. Does nothing without a recording. */
    @Override
    public void stopRecording() {
        PacketListener packetListener = packetListener();
        if (packetListener == null) {
            return;
        }
        int timestamp = (int) packetListener.getCurrentDuration();
        GuiRecordingControls guiControls = guiControls();
        if (!guiControls.isPaused()) {
            packetListener.addMarker(MarkerProcessor.MARKER_NAME_START_CUT, timestamp);
        }
        packetListener.addMarker(MarkerProcessor.MARKER_NAME_SPLIT, timestamp + 1);
        GuiRecordingControlsAccessor_Replay_ReplayMod controls = controls();
        controls.lunar$replaymod$setStopped(true);
        controls.lunar$replaymod$updateState();
    }

    /** Pauses a recording if one is occurring. Does nothing without a recording. */
    @Override
    public void pauseRecording() {
        PacketListener packetListener = packetListener();
        if (packetListener == null) {
            return;
        }
        packetListener.addMarker(MarkerProcessor.MARKER_NAME_START_CUT);
        GuiRecordingControlsAccessor_Replay_ReplayMod controls = controls();
        controls.lunar$replaymod$setPaused(true);
        controls.lunar$replaymod$updateState();
    }

    @Override
    public void noRecover() {
        PacketListener packetListener = packetListener();
        if (packetListener == null) {
            return;
        }
        Path outputPath = ((PacketListenerAccessor_Replay_ReplayMod) packetListener).lunar$replaymod$getOutputPath();
        if (outputPath == null || ReplayModRuntimeState.recordedThisSession) {
            return;
        }
        try {
            Files.createFile(outputPath.resolveSibling(outputPath.getFileName() + ".no_recover"));
        } catch (IOException exception) {
            Logger.error("ReplayModLinkImpl#noRecover failed", exception);
        }
    }

    @Override
    public Map<String, Object> getOptions() {
        return (Map<String, Object>) (Object) ReplayModRuntimeState.optionsToRegister;
    }

    @Override
    public boolean shouldHideNameTags() {
        EntityRendererHandler handler = ((EntityRendererHandler.IEntityRenderer) MCVer.getMinecraft().gameRenderer)
                .replayModRender_getHandler();
        return handler != null && !handler.getSettings().isRenderNameTags();
    }

    // ReplayMod's 1.20.2 build moved its replay timer to a new class, as 2.6.16 and later do on the older lines
    @On(max = v1_20_1)
    @On(max = Replaymod.v2_6_14)
    private static void handleScroll$v1_16_5(int scroll) {
        InputReplayTimer_v2_6_14_v1_16_5.handleScroll(scroll);
    }

    @On(max = v1_20_1)
    @On(min = Replaymod.v2_6_20)
    private static void handleScrollInstance$v1_16_5(int scroll) {
        InputReplayTimer_v2_6_17_v1_20_6.handleScroll(scroll);
    }

    @On(min = v1_20_2)
    private static void handleScroll$v1_20_2(int scroll) {
        InputReplayTimer_v2_6_17_v1_20_6.handleScroll(scroll);
    }

    private void startRecordingForFeature() {
        PacketListener packetListener = packetListener();
        if (packetListener == null) {
            return;
        }
        boolean autoStart = ReplayMod.instance.getSettingsRegistry().get(Setting.AUTO_START_RECORDING);
        ServerData server = Minecraft.getInstance().getCurrentServer();
        if (server != null) {
            Boolean autoStartServer = ServerInfoExt.from(server).getAutoRecording();
            if (autoStartServer != null) {
                autoStart = autoStartServer;
            }
        } else if (isViewingReplay()) {
            Logger.info("Recording not started as the world is neither local nor remote (probably a replay).");
            return;
        }
        if (!autoStart) {
            return;
        }
        packetListener.addMarker(MarkerProcessor.MARKER_NAME_END_CUT);
        ReplayMod.instance.printInfoToChat("replaymod.chat.recordingstarted");
        GuiRecordingControlsAccessor_Replay_ReplayMod controls = controls();
        controls.lunar$replaymod$setStopped(false);
        controls.lunar$replaymod$setPaused(false);
        controls.lunar$replaymod$updateState();
    }

    private void stopRecordingForFeature() {
        PacketListener packetListener = packetListener();
        if (packetListener == null) {
            return;
        }
        int timestamp = (int) packetListener.getCurrentDuration();
        if (!guiControls().isPaused()) {
            packetListener.addMarker(MarkerProcessor.MARKER_NAME_START_CUT, timestamp);
        }
        packetListener.addMarker(MarkerProcessor.MARKER_NAME_SPLIT, timestamp + 1);
        controls().lunar$replaymod$setStopped(true);
    }

    private static @Nullable PacketListener packetListener() {
        ConnectionEventHandler handler = ReplayModRecording.instance.getConnectionEventHandler();
        return handler == null ? null : handler.getPacketListener();
    }

    private static GuiRecordingControls guiControls() {
        return ((ConnectionEventHandlerAccessor_Replay_ReplayMod) ReplayModRecording.instance
                .getConnectionEventHandler()).lunar$replaymod$getGuiControls();
    }

    private static GuiRecordingControlsAccessor_Replay_ReplayMod controls() {
        return (GuiRecordingControlsAccessor_Replay_ReplayMod) guiControls();
    }
}
