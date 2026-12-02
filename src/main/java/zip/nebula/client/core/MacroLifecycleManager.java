package zip.nebula.client.core;

import androidx.compose.runtime.MutableState;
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
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import zip.nebula.client.event.ClientEvent;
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
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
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
            String str = text;
            NebulaChatLogger.processTextSecondary(macroBase.getMacroName(), str);
            return false;
         }
      }

      return macroBase.onEnable();
   }


   public static void invokeWithDefaults(MacroLifecycleManager macroLifecycleManager, MacroBase macroBase, RestartTriggerSource restartTriggerSource, int idx, Object obj) {
      if ((idx & 1) != 0) {
         macroBase = primaryActiveMacro;
      }

      if ((idx & 2) != 0) {
         RestartTriggerSource restartTriggerSource2 = mANUAL;
         if (mANUAL == null) {
            restartTriggerSource2 = RestartTriggerSource.MANUAL;
         }

         restartTriggerSource = restartTriggerSource2;
      }

      macroLifecycleManager.stopActiveMacro(macroBase, restartTriggerSource);
   }

   // $VF: Extended synchronized range to monitorexit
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
      } else {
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

   private void processActiveMacro(MacroBase macroBase, boolean flag) {
      macroBase.setPauseReason(flag ? MacroInterruptType.TRAVEL : null);
      if (!flag) {
         ClientEventBus.processPayloadPrimary(macroBase);
      }

      Iterable eventSubscribers = macroBase.getEventSubscribers();

      for (Object item : eventSubscribers) {
         ClientEventBus.processPayloadPrimary(item);
      }

      activeMacro = macroBase;
      pendingQueue.remove(macroBase);
      pendingQueue.addFirst(macroBase);

      while (pendingQueue.size() > 3) {
         pendingQueue.removeLast();
      }

      Instant instant = System.INSTANCE.now();
      if (lastUpdateInstant.compareTo(Instant.Companion.getDISTANT_PAST()) > 0
         && !enabled
         && Objects.equals(primaryActiveMacro, macroBase)
         && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, primaryLastUpdateInstant), macroBase.getStatsInterval()) <= 0) {
         lastUpdateInstant = KotlinStdlib.instantPlus(lastUpdateInstant, KotlinStdlib.instantMinus(instant, primaryLastUpdateInstant));
      } else {
         lastUpdateInstant = instant;
         enabled = false;
         macroBase.getSessionStats().processTargetSecondary();
         new MacroLifecycleEvent.Started(macroBase).postEvent();
      }

      primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      if (!flag) {
         macroBase.getSessionStats().applyEnabled(false);
      }

      primaryActiveMacro = macroBase;
      if (macroBase.getParentModule().getRequiredRole().compareTo(Role.Premium) <= 0) {
         BackendConnectionManager.INSTANCE.dispatchIncomingPacket(new MacroStartPacket(macroBase.getMacroName()));
         BackendConnectionManager.INSTANCE.dispatchIncomingPacket(RequestMacroTimeWarningPacket.INSTANCE);
         secondaryLastUpdateInstant = instant;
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
      } else {
         Instant instant = this.hasState() ? System.INSTANCE.now() : primaryLastUpdateInstant;
         return KotlinStdlib.instantMinus(instant, lastUpdateInstant);
      }
   }

   public final Pair getPair() {
      androidx.compose.runtime.State state = uiState;
      return (Pair)state.getValue();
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
      RestartTriggerSource restartTriggerSource2 = mANUAL;
      mANUAL = restartTriggerSource;

      Object obj;
      try {
         obj = action.invoke();
      } finally {
         mANUAL = restartTriggerSource2;
      }

      return obj;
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
      } catch (Throwable ignored) {
      }

      for (Object item : macroBase.getEventSubscribers()) {
         try {
            ClientEventBus.processPayload(item);
         } catch (Throwable ignored) {
         }
      }

      try {
         macroBase.onDisable();
      } catch (Throwable t) {
         zip.nebula.client.NebulaClient.LOGGER.warn("Error disabling macro {}", macroBase.getMacroName(), t);
      }

      activeMacro = null;
      primaryLastUpdateInstant = System.INSTANCE.now();
      macroBase.setPauseReason(null);
      if (mode != MacroLifecycleManager.Mode.START_FAILED) {
         NebulaChatLogger.processTextSecondary(macroBase.getMacroName(), "Disabled");
      }

      new MacroLifecycleEvent.Stopped(macroBase, mode != null ? mode : MacroLifecycleManager.Mode.USER).postEvent();
   }

   public final void applyTarget(MacroTimeWarningPacket macroTimeWarningPacket) {
      Iterable iterable = MapsKt.toList(macroTimeWarningPacket.getMacroedMs());
      Iterator it = iterable.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            Pair pair2 = (Pair)item;
            int idx = ((Number)pair2.component1()).intValue();
            long val = ((Number)pair2.component2()).longValue();
            double value = (double)val / (double)KotlinStdlib.durationInWholeMillis(DurationKt.toDuration(idx, DurationUnit.HOURS));

            do {
               Object item2 = it.next();
               Pair pair3 = (Pair)item2;
               int index = ((Number)pair3.component1()).intValue();
               long val2 = ((Number)pair3.component2()).longValue();
               double value2 = (double)val2 / (double)KotlinStdlib.durationInWholeMillis(DurationKt.toDuration(index, DurationUnit.HOURS));
               if (Double.compare(value, value2) < 0) {
                  item = item2;
                  value = value2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      this.updatePair((Pair)obj);
   }

   public static void valueWithDefaults(HardRestartRequest hardRestartRequest, MacroBase macroBase, String str, String str2, int idx, Object obj) {
      if ((idx & 8) != 0) {
         str2 = str;
      }

      logTarget(hardRestartRequest, macroBase, str, str2);
   }

   private void updatePair(Pair pair2) {
      MutableState state = uiState;
      state.setValue(pair2);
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


   public static enum Mode {
      USER,
      ERROR,
      AUTOMATION,
      HARD_RESTART,
      START_FAILED;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
