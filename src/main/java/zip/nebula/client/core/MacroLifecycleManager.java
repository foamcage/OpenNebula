package zip.nebula.client.core;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.feature.misc.general.HardRestartRequest;
import zip.nebula.client.feature.misc.general.RestartTriggerSource;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.network.packet.MacroControlPackets.MacroStartPacket;
import zip.nebula.client.network.packet.MacroControlPackets.MacroTimeWarningPacket;
import zip.nebula.client.network.packet.MacroControlPackets.RequestMacroTimeWarningPacket;
import zip.nebula.client.network.ws.BackendConnectionManager;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class MacroLifecycleManager {
    public static final MacroLifecycleManager INSTANCE = new MacroLifecycleManager();
    public static MacroBase activeMacro;
    public static MacroBase primaryActiveMacro;
    public static final ArrayDeque pendingQueue = new ArrayDeque(3);
    public static Instant lastUpdateInstant = Instant.Companion.getDISTANT_PAST();
    public static Instant primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
    public static boolean enabled;
    public static Instant secondaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
    public static final MutableState uiState = ComposeStateUtils.mutableStateOf(null);
    public static final long TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);
    public static Pair pair;
    public static RestartTriggerSource mANUAL;
    public static HardRestartRequest clientClass;

    private boolean hasActiveMacro(MacroBase macroBase) {
        MacroTravelSettings travelConfig = macroBase.getTravelConfig();
        if (travelConfig != null) {
            String text = travelConfig.getText();
            if (text != null) {
                NebulaChatLogger.processTextSecondary(macroBase.getMacroName(), text);
                return false;
            }
        }
        return macroBase.onEnable();
    }

    public static void invokeWithDefaults(
        MacroLifecycleManager macroLifecycleManager,
        MacroBase macroBase,
        RestartTriggerSource restartTriggerSource,
        int idx,
        Object obj
    ) {
        if ((idx & 1) != 0) {
            macroBase = primaryActiveMacro;
        }
        if ((idx & 2) != 0) {
            restartTriggerSource = mANUAL != null ? mANUAL : RestartTriggerSource.MANUAL;
        }
        macroLifecycleManager.stopActiveMacro(macroBase, restartTriggerSource);
    }

    public final List getItems() {
        synchronized (INSTANCE) {
            return CollectionsKt.toList(pendingQueue);
        }
    }

    public final void processTarget() {
        enabled = true;
    }

    public final MacroBase getPrimaryActiveMacro() {
        return primaryActiveMacro;
    }

    private static final Unit resolveActiveMacro(MacroBase macroBase, HardRestartRequest hardRestartRequest) {
        clientClass = null;
        if (!INSTANCE.hasActiveMacro(macroBase)) {
            INSTANCE.scheduleMacroTransition(macroBase, MacroLifecycleManager.Mode.START_FAILED);
            Function1 handlerCallback = hardRestartRequest.getHandlerCallback();
            if (handlerCallback != null) {
                handlerCallback.invoke("Macro failed to enable after travelling");
            }
            return Unit.INSTANCE;
        }

        macroBase.setPauseReason(null);
        ClientEventBus.processPayloadPrimary(macroBase);
        macroBase.getSessionStats().applyEnabled(false);
        NebulaChatLogger.processTextAlternate(macroBase.getMacroName(), "Enabled");
        Function0 actionCallback = hardRestartRequest.getActionCallback();
        if (actionCallback != null) {
            actionCallback.invoke();
        }
        return Unit.INSTANCE;
    }

    private static final Unit resolveFailedTo(MacroBase macroBase, HardRestartRequest hardRestartRequest, String str) {
        clientClass = null;
        NebulaChatLogger.processTextSecondary(macroBase.getMacroName(), "Failed to travel: " + str);
        INSTANCE.scheduleMacroTransition(macroBase, MacroLifecycleManager.Mode.START_FAILED);
        Function1 handlerCallback = hardRestartRequest.getHandlerCallback();
        if (handlerCallback != null) {
            handlerCallback.invoke(str);
        }
        return Unit.INSTANCE;
    }

    private void processActiveMacro(MacroBase macroBase, boolean travelPaused) {
        macroBase.setPauseReason(travelPaused ? MacroInterruptType.TRAVEL : null);
        if (!travelPaused) {
            ClientEventBus.processPayloadPrimary(macroBase);
        }
        for (Object subscriber : macroBase.getEventSubscribers()) {
            ClientEventBus.processPayloadPrimary(subscriber);
        }

        activeMacro = macroBase;
        pendingQueue.remove(macroBase);
        pendingQueue.addFirst(macroBase);
        while (pendingQueue.size() > 3) {
            pendingQueue.removeLast();
        }

        this.recordMacroActivationAndNotify(macroBase, travelPaused);
    }

    private void recordMacroActivationAndNotify(MacroBase macroBase, boolean travelPaused) {
        Instant now = System.INSTANCE.now();
        boolean withinResumeWindow = lastUpdateInstant.compareTo(Instant.Companion.getDISTANT_PAST()) > 0
            && !enabled
            && Objects.equals(primaryActiveMacro, macroBase)
            && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(now, primaryLastUpdateInstant), macroBase.getStatsInterval()) <= 0;

        if (withinResumeWindow) {
            lastUpdateInstant = KotlinStdlib.instantPlus(lastUpdateInstant, KotlinStdlib.instantMinus(now, primaryLastUpdateInstant));
        } else {
            lastUpdateInstant = now;
            enabled = false;
            macroBase.getSessionStats().processTargetSecondary();
            new MacroLifecycleEvent.Started(macroBase).postEvent();
        }

        primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
        if (!travelPaused) {
            macroBase.getSessionStats().applyEnabled(false);
        }

        primaryActiveMacro = macroBase;
        if (macroBase.getParentModule().getRequiredRole().compareTo(Role.Premium) <= 0) {
            BackendConnectionManager.INSTANCE.dispatchIncomingPacket(new MacroStartPacket(macroBase.getMacroName()));
            BackendConnectionManager.INSTANCE.dispatchIncomingPacket(RequestMacroTimeWarningPacket.INSTANCE);
            secondaryLastUpdateInstant = now;
        }

        new MacroLifecycleEvent.Resumed(macroBase).postEvent();
    }

    private static final void logTarget(HardRestartRequest hardRestartRequest, MacroBase macroBase, String str, String str2) {
        if (str2 != null) {
            NebulaChatLogger.processTextSecondary(macroBase.getMacroName(), str2);
        }
        Function1 handlerCallback = hardRestartRequest.getHandlerCallback();
        if (handlerCallback != null) {
            handlerCallback.invoke(str);
        }
    }

    public final Instant getPrimaryLastUpdateInstant() {
        return primaryLastUpdateInstant;
    }

    public final long getTimestamp() {
        if (lastUpdateInstant.compareTo(Instant.Companion.getDISTANT_PAST()) <= 0) {
            return KotlinStdlib.durationZero();
        }
        Instant endInstant = this.hasState() ? System.INSTANCE.now() : primaryLastUpdateInstant;
        return KotlinStdlib.instantMinus(endInstant, lastUpdateInstant);
    }

    public final Pair getPair() {
        State state = uiState;
        return (Pair) state.getValue();
    }

    public final boolean hasState() {
        return activeMacro != null;
    }

    public final void setSecondaryLastUpdateInstant(Instant instant) {
        secondaryLastUpdateInstant = instant;
    }

    public final Instant getLastUpdateInstant() {
        return lastUpdateInstant;
    }

    public final Instant getSecondaryLastUpdateInstant() {
        return secondaryLastUpdateInstant;
    }

    public final Object resolveMANUALEnum(RestartTriggerSource restartTriggerSource, Function0 action) {
        RestartTriggerSource previous = mANUAL;
        mANUAL = restartTriggerSource;
        try {
            return action.invoke();
        } finally {
            mANUAL = previous;
        }
    }

    public final void stopActiveMacro(MacroBase macroBase, RestartTriggerSource restartTriggerSource) {
        if (macroBase == null) {
            return;
        }
        if (Objects.equals(activeMacro, macroBase)) {
            this.scheduleMacroTransition(macroBase, MacroLifecycleManager.Mode.USER);
            return;
        }
        if (activeMacro != null) {
            this.scheduleMacroTransition(activeMacro, MacroLifecycleManager.Mode.USER);
        }
        this.startMacroWithContext(macroBase, new HardRestartRequest(restartTriggerSource, false, null, null));
    }

    public final MacroBase getActiveMacro() {
        return activeMacro;
    }

    public final void scheduleMacroTransition(MacroBase macroBase, MacroLifecycleManager.Mode mode) {
        if (macroBase == null || !Objects.equals(activeMacro, macroBase)) {
            return;
        }

        try {
            ClientEventBus.processPayload(macroBase);
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to unregister macro {} from event bus", macroBase.getMacroName(), ex);
        }

        for (Object subscriber : macroBase.getEventSubscribers()) {
            try {
                ClientEventBus.processPayload(subscriber);
            } catch (RuntimeException ex) {
                NebulaClient.INSTANCE.getLOGGER().debug("Failed to unregister subscriber for macro {}", macroBase.getMacroName(), ex);
            }
        }

        try {
            macroBase.onDisable();
        } catch (Throwable t) {
            NebulaClient.LOGGER.warn("Error disabling macro {}", macroBase.getMacroName(), t);
        }

        activeMacro = null;
        primaryLastUpdateInstant = System.INSTANCE.now();
        macroBase.setPauseReason(null);
        if (mode != MacroLifecycleManager.Mode.START_FAILED) {
            NebulaChatLogger.processTextSecondary(macroBase.getMacroName(), "Disabled");
        }

        MacroLifecycleManager.Mode resolvedMode = mode != null ? mode : MacroLifecycleManager.Mode.USER;
        new MacroLifecycleEvent.Stopped(macroBase, resolvedMode).postEvent();
    }

    public final void applyTarget(MacroTimeWarningPacket macroTimeWarningPacket) {
        Iterator it = MapsKt.toList(macroTimeWarningPacket.getMacroedMs()).iterator();
        if (!it.hasNext()) {
            this.updatePair(null);
            return;
        }

        Pair bestEntry = (Pair) it.next();
        double bestRatio = computeWarningRatio(bestEntry);
        while (it.hasNext()) {
            Pair candidate = (Pair) it.next();
            double candidateRatio = computeWarningRatio(candidate);
            if (Double.compare(bestRatio, candidateRatio) < 0) {
                bestEntry = candidate;
                bestRatio = candidateRatio;
            }
        }
        this.updatePair(bestEntry);
    }

    private static double computeWarningRatio(Pair entry) {
        int hours = ((Number) entry.component1()).intValue();
        long macroedMillis = ((Number) entry.component2()).longValue();
        long windowMillis = KotlinStdlib.durationInWholeMillis(DurationKt.toDuration(hours, DurationUnit.HOURS));
        return (double) macroedMillis / (double) windowMillis;
    }

    public static void valueWithDefaults(
        HardRestartRequest hardRestartRequest,
        MacroBase macroBase,
        String str,
        String str2,
        int idx,
        Object obj
    ) {
        if ((idx & 8) != 0) {
            str2 = str;
        }
        logTarget(hardRestartRequest, macroBase, str, str2);
    }

    private void updatePair(Pair pair2) {
        uiState.setValue(pair2);
    }

    public final void startMacroWithContext(MacroBase macroBase, HardRestartRequest hardRestartRequest) {
        if (macroBase == null) {
            return;
        }
        if (activeMacro != null && !Objects.equals(activeMacro, macroBase)) {
            this.scheduleMacroTransition(activeMacro, MacroLifecycleManager.Mode.USER);
        }
        if (!this.hasActiveMacro(macroBase)) {
            if (hardRestartRequest != null && hardRestartRequest.getHandlerCallback() != null) {
                hardRestartRequest.getHandlerCallback().invoke("Failed to enable macro");
            }
            return;
        }

        this.processActiveMacro(macroBase, false);
        NebulaChatLogger.processTextAlternate(macroBase.getMacroName(), "Enabled");
        if (hardRestartRequest != null && hardRestartRequest.getActionCallback() != null) {
            hardRestartRequest.getActionCallback().invoke();
        }
    }

    public enum Mode {
        USER,
        ERROR,
        AUTOMATION,
        HARD_RESTART,
        START_FAILED;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
