package zip.nebula.client.core;

import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ServerData;
import zip.nebula.client.event.CancellableEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeDisconnectEvent;
import zip.nebula.client.event.FailsafeEvents.PlayerDeathFailsafeEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.SchedulerBreakEvent;
import zip.nebula.client.event.FailsafeEvents.WarpOutFailsafeEvent;
import zip.nebula.client.feature.misc.general.SchedulerFeature;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.skyblock.area.HypixelServerDetector;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public abstract class SkyblockMacroBase extends MacroBase {
   public final List recoverySubscribers = CollectionsKt.plus(super.getEventSubscribers(), new SkyblockMacroBase.RecoveryEventListener(this));

   public static final Unit onLobbySwapFailed(SkyblockMacroBase skyblockMacroBase, Function0 action) {
      NebulaChatLogger.processTextSecondary(skyblockMacroBase.getMacroName(), "Failed to swap lobby!");
      action.invoke();
      return Unit.INSTANCE;
   }

   public static final boolean pollLobbyWarpReached(CooldownTimer cooldownTimer, SkyBlockProfileTracker.Stage stage) {
      if (cooldownTimer.hasElapsed(true)) {
         NebulaChatLogger.valueWithDefaults("/warp " + stage.getAltText(), false, 2, null);
      }

      return SkyBlockProfileTracker.INSTANCE.getEntry() == stage;
   }

   public static void continueAfterBreakWithDefaults(SkyblockMacroBase skyblockMacroBase, String str, boolean flag, ServerData serverData, int idx, Object obj) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: continueAfterBreak");
      } else {
         if ((idx & 4) != 0) {
            serverData = null;
         }

         skyblockMacroBase.continueAfterBreak(str, flag, serverData);
      }
   }

   @Override
   public List getEventSubscribers() {
      return this.recoverySubscribers;
   }

   @Override
   public List getBaseEventSubscribers() {
      return this.recoverySubscribers;
   }

   public static final Unit stopMacroOnError(SkyblockMacroBase skyblockMacroBase) {
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(skyblockMacroBase, MacroLifecycleManager.Mode.ERROR);
      return Unit.INSTANCE;
   }

   public static final Unit retryReconnect(SkyblockMacroBase skyblockMacroBase, ServerData serverData) {
      NebulaChatLogger.processTextPrimary(skyblockMacroBase.getMacroName(), "Cannot reconnect, retrying again...");
      skyblockMacroBase.reconnectAndContinue(serverData);
      return Unit.INSTANCE;
   }

   public static void swapLobbyWithDefaults(SkyblockMacroBase skyblockMacroBase, SkyBlockProfileTracker.Stage stage, Function0 action, Function0 action2, int idx, Object obj) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: swapLobby");
      } else {
         if ((idx & 1) != 0) {
            stage = SkyBlockProfileTracker.Stage.PRIVATE_ISLAND;
         }

         if ((idx & 2) != 0) {
            action = ((kotlin.jvm.functions.Function0) () -> SkyblockMacroBase.stopMacroOnError(skyblockMacroBase));
         }

         if ((idx & 4) != 0) {
            action2 = ((kotlin.jvm.functions.Function0) SkyblockMacroBase::defaultSwapNoOp);
         }

         skyblockMacroBase.swapLobby(stage, action, action2);
      }
   }

   public final void continueAfterBreak(String str, boolean flag, ServerData serverData) {
      String effectiveNoReturnReason = this.getEffectiveNoReturnReason();
      if (effectiveNoReturnReason != null) {
         NebulaChatLogger.processTextSecondary(this.getMacroName(), "Can't return after the " + str + ". " + effectiveNoReturnReason);
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.AUTOMATION);
      } else {
         if (flag) {
            this.reconnectAndContinue(serverData);
         } else {
            MacroBase.returnBackAndContinueWithDefaults(this, null, null, null, 7, null);
         }
      }
   }

   public boolean onWarp() {
      return true;
   }

   public static void reconnectAndContinueWithDefaults(SkyblockMacroBase skyblockMacroBase, ServerData serverData, int idx, Object obj) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: reconnectAndContinue");
      } else {
         if ((idx & 1) != 0) {
            serverData = null;
         }

         skyblockMacroBase.reconnectAndContinue(serverData);
      }
   }

   public static final Unit defaultSwapNoOp() {
      return Unit.INSTANCE;
   }

   private void reconnectAndContinue(ServerData serverData) {
      this.pause(MacroInterruptType.RECONNECT);
      ServerData serverData2 = serverData;
      if (serverData == null) {
         serverData2 = MinecraftAccessor.getInstance().getCurrentServer();
         if (serverData2 == null) {
            serverData2 = HypixelServerDetector.INSTANCE.getHypixel();
         }
      }

      ServerData serverData3 = serverData2;
      HypixelServerDetector.invokeWithDefaults(
         HypixelServerDetector.INSTANCE,
         TickScheduler.COMPANION.getPreTickScheduler(),
         serverData3,
         0L,
         ((kotlin.jvm.functions.Function0) () -> SkyblockMacroBase.retryReconnect(this, serverData3)),
         ((kotlin.jvm.functions.Function0) () -> SkyblockMacroBase.returnAfterReconnect(this)),
         4,
         null
      );
   }

   public void onSchedulerBreakEnd() {
   }

   public boolean onDisconnect() {
      return true;
   }

   public final void swapLobby(SkyBlockProfileTracker.Stage stage, Function0 action, Function0 action2) {
      this.pause(MacroInterruptType.LOBBY_SWAP);
      CooldownTimer cooldownTimer = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));
      TickSchedulerUtils.waitUntil(
         TickScheduler.COMPANION.getPreTickScheduler(),
         ((kotlin.jvm.functions.Function0) () -> SkyblockMacroBase.pollLobbyWarpReached(cooldownTimer, stage)),
         DurationKt.toDuration(20, DurationUnit.SECONDS),
         ((kotlin.jvm.functions.Function0) () -> SkyblockMacroBase.onLobbySwapFailed(this, action)),
         ((kotlin.jvm.functions.Function0) () -> SkyblockMacroBase.onLobbySwapSucceeded(this, action2))
      );
   }

   public static final Unit returnAfterReconnect(SkyblockMacroBase skyblockMacroBase) {
      MacroBase.returnBackAndContinueWithDefaults(skyblockMacroBase, null, null, null, 7, null);
      return Unit.INSTANCE;
   }

   public abstract void onSchedulerBreakStart();



   public static final Unit onLobbySwapSucceeded(SkyblockMacroBase skyblockMacroBase, Function0 action) {
      MacroBase.returnBackAndContinueWithDefaults(skyblockMacroBase, null, null, null, 7, null);
      action.invoke();
      return Unit.INSTANCE;
   }

   public SkyblockMacroBase(String str, ModuleBase moduleBase, String str2, long longVal, DefaultConstructorMarker defaultMarker) {
      this(str, moduleBase, str2, longVal);
   }

   public SkyblockMacroBase(String str, ModuleBase moduleBase, String str2, long longVal, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         str2 = "";
      }

      if ((idx & 8) != 0) {
         longVal = DurationKt.toDuration(5, DurationUnit.MINUTES);
      }

      this(str, moduleBase, str2, longVal, null);
   }

   public SkyblockMacroBase(String str, ModuleBase moduleBase, String str2, long longVal) {
      super(str, moduleBase, str2, longVal, null);
   }


   public boolean onDeath() {
      return true;
   }

   public final class RecoveryEventListener {
      public final SkyblockMacroBase this$0;

      @Subscribe
      public final void onPlayerDeathFailsafeEvent(PlayerDeathFailsafeEvent playerDeathFailsafeEvent) {
         if (this.handleRecoveryEvent(playerDeathFailsafeEvent, this.this$0.onDeath(), "death")) {
            MacroBase.returnBackAndContinueWithDefaults(this.this$0, null, null, null, 7, null);
         }
      }

      @Subscribe
      public final void onWarpOutFailsafeEvent(WarpOutFailsafeEvent warpOutFailsafeEvent) {
         if (this.handleRecoveryEvent(warpOutFailsafeEvent, this.this$0.onWarp(), "warp")) {
            MacroBase.returnBackAndContinueWithDefaults(this.this$0, null, null, null, 7, null);
         }
      }

      private boolean handleRecoveryEvent(CancellableEvent cancellableEvent, boolean flag, String str) {
         if (!cancellableEvent.isCancelled() && flag) {
            String effectiveNoReturnReason = this.this$0.getEffectiveNoReturnReason();
            if (effectiveNoReturnReason != null) {
               SkyblockMacroBase this0 = this.this$0;
               NebulaChatLogger.processTextSecondary(this0.getMacroName(), "Can't return after the " + str + ". " + effectiveNoReturnReason);
               return false;
            } else {
               cancellableEvent.cancel();
               return true;
            }
         } else {
            return false;
         }
      }

      @Subscribe
      public final void onBreakStarted(SchedulerBreakEvent.BreakStarted breakStarted) {
         this.this$0.onSchedulerBreakStart();
      }

      @Subscribe
      public final void onBreakEnded(SchedulerBreakEvent.BreakEnded breakEnded) {
         this.this$0.onSchedulerBreakEnd();
         if (SchedulerFeature.INSTANCE.getActionDuringBreak() != 0) {
            SkyblockMacroBase.continueAfterBreakWithDefaults(this.this$0, "scheduler break", SchedulerFeature.INSTANCE.getActionDuringBreak() == 1, null, 4, null);
         }
      }

      @Subscribe
      public final void onFailsafeDisconnectEvent(FailsafeDisconnectEvent failsafeDisconnectEvent) {
         if (this.handleRecoveryEvent(failsafeDisconnectEvent, this.this$0.onDisconnect(), "disconnect")) {
            this.this$0.abortTravelSilently();
            SkyblockMacroBase.reconnectAndContinueWithDefaults(this.this$0, null, 1, null);
         }
      }

      public RecoveryEventListener(SkyblockMacroBase this0) {
         this.this$0 = this0;
      }
   }
}
