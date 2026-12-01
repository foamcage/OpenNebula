package zip.nebula.client.feature.pelthunter;

import androidx.compose.runtime.internal.StabilityInferred;
import dev.obliqa.ObliqaBootstrapGuard;
import kotlin.Unit;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class PeltWarpController {
   public static final PeltWarpController INSTANCE = new PeltWarpController();
   public static boolean active;

   public final boolean isActive() {
      return active;
   }

   public final void updatePeltWarp() {
      active = false;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfa1790} ({@code Java_zip_nebula_client_IllIIIIllIIIIIIIllIlllllllIIIIIlIlIlIIIIIlIlIIlIlllllIlIIlllIIll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IllIIIIllIIIIIIIllIlllllllIIIIIlIlIlIIIIIlIlIIlIlllllIlIIlllIIll}
    * @jniSymbol {@code lllIIllIIllIlIlIIlllllIIlIIllIlIIlIllIlIllIIIIlllllIIllIIlIllllI}
    */
   public final native void executePeltWarpNative();

   private void sendCommandPeltWarp(int idx) {
      if (active) {
         String str;
         if (PeltHunterFeature.INSTANCE.getTrapperWarpUnlocked()) {
            str = "/warp trapper";
         } else if (PeltHunterFeature.INSTANCE.getGlowingMushroomCaveWarpUnlocked()) {
            str = "/warp glowing";
         } else {
            if (!PeltHunterFeature.INSTANCE.getDesertWarpUnlocked()) {
               this.handleText("No warp unlocked to return, disabling macro.");
               return;
            }

            str = "/warp desert";
         }

         String text = str;
         TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(idx == 0 ? 80 : 60, ((kotlin.jvm.functions.Function0) () -> PeltWarpController.handleText(text, idx)));
      }
   }

   public static void handlePeltWarpController(PeltWarpController peltWarpController, int idx, int index, Object obj) {
      if ((index & 1) != 0) {
         idx = 0;
      }

      peltWarpController.sendCommandPeltWarp(idx);
   }

   private void updatePeltWarpNow() {
      TickSchedulerUtils.waitUntil(
         TickScheduler.COMPANION.getPreTickScheduler(),
         ((kotlin.jvm.functions.Function0) PeltWarpController::shouldPeltWarp),
         DurationKt.toDuration(15, DurationUnit.SECONDS),
         ((kotlin.jvm.functions.Function0) PeltWarpController::updatePeltWarpFallback),
         ((kotlin.jvm.functions.Function0) PeltWarpController::updatePeltWarpInternal)
      );
   }

   private void handleText(String str) {
      PeltHunterFeature.INSTANCE.setPrimaryActive(false);
      active = false;
      NebulaChatLogger.processTextSecondary(PeltHunterFeature.INSTANCE.getMacroName(), str);
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(PeltHunterFeature.INSTANCE, MacroLifecycleManager.Mode.ERROR);
   }

   private static final boolean isPeltWarp() {
      return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.PRIVATE_ISLAND;
   }

   public static final boolean isPeltWarpNow() {
      return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.PRIVATE_ISLAND;
   }

   public static final Unit updatePeltWarpSafe() {
      INSTANCE.handleText("Failed to swap lobby, disabling macro.");
      return Unit.INSTANCE;
   }

   public static final Unit updatePeltWarpDirect() {
      handlePeltWarpController(INSTANCE, 0, 1, null);
      return Unit.INSTANCE;
   }

   public static final Unit updatePeltWarpFast() {
      if (!active) {
         return Unit.INSTANCE;
      } else {
         NebulaChatLogger.valueWithDefaults("/is", false, 2, null);
         TickSchedulerUtils.waitUntil(
            TickScheduler.COMPANION.getPreTickScheduler(),
            ((kotlin.jvm.functions.Function0) PeltWarpController::isPeltWarpNow),
            DurationKt.toDuration(10, DurationUnit.SECONDS),
            ((kotlin.jvm.functions.Function0) PeltWarpController::updatePeltWarpSafe),
            ((kotlin.jvm.functions.Function0) PeltWarpController::updatePeltWarpDirect)
         );
         return Unit.INSTANCE;
      }
   }

   private static final Unit updatePeltWarpCached() {
      if (!active) {
         return Unit.INSTANCE;
      } else {
         TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(40, ((kotlin.jvm.functions.Function0) PeltWarpController::updatePeltWarpFast));
         return Unit.INSTANCE;
      }
   }

   private static final Unit updatePeltWarpActive() {
      handlePeltWarpController(INSTANCE, 0, 1, null);
      return Unit.INSTANCE;
   }

   public static final boolean isPeltWarpSafe() {
      return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND;
   }

   public static final Unit handlePeltWarp(int idx) {
      if (idx < 4) {
         NebulaChatLogger.processTextPrimary(PeltHunterFeature.INSTANCE.getMacroName(), "Warp back failed or is on cooldown, retrying...");
         INSTANCE.sendCommandPeltWarp(idx + 1);
      } else {
         INSTANCE.handleText("Failed to warp back to Farming Island, disabling macro.");
      }

      return Unit.INSTANCE;
   }

   public static final Unit updatePeltWarpNext() {
      INSTANCE.updatePeltWarpNow();
      return Unit.INSTANCE;
   }

   public static final Unit handleText(String str, int idx) {
      if (!active) {
         return Unit.INSTANCE;
      } else if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND) {
         INSTANCE.updatePeltWarpNow();
         return Unit.INSTANCE;
      } else {
         NebulaChatLogger.processTextAlt(str, true);
         TickSchedulerUtils.waitUntil(
            TickScheduler.COMPANION.getPreTickScheduler(),
            ((kotlin.jvm.functions.Function0) PeltWarpController::isPeltWarpSafe),
            DurationKt.toDuration(8, DurationUnit.SECONDS),
            ((kotlin.jvm.functions.Function0) () -> PeltWarpController.handlePeltWarp(idx)),
            ((kotlin.jvm.functions.Function0) PeltWarpController::updatePeltWarpNext)
         );
         return Unit.INSTANCE;
      }
   }

   public static final boolean shouldPeltWarp() {
      return !active || PathfindingMapCache.INSTANCE.isActive();
   }

   public static final Unit updatePeltWarpFallback() {
      INSTANCE.handleText("The Farming Island map never loaded, disabling macro.");
      return Unit.INSTANCE;
   }

   public static final Unit updatePeltWarpInternal() {
      if (!active) {
         return Unit.INSTANCE;
      } else {
         PeltHunterFeature.INSTANCE.setPrimaryActive(false);
         active = false;
         PeltHunterFeature.INSTANCE.setLastTimestamp(0L);
         PeltHunterFeature.INSTANCE.unpause(MacroInterruptType.LOBBY_SWAP);
         return Unit.INSTANCE;
      }
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfa1790}
    * JNI Export: {@code Java_zip_nebula_client_IllIIIIllIIIIIIIllIlllllllIIIIIlIlIlIIIIIlIlIIlIlllllIlIIlllIIll__00024obliqa}
    * Original Class: {@code zip/nebula/client/IllIIIIllIIIIIIIllIlllllllIIIIIlIlIlIIIIIlIlIIlIlllllIlIIlllIIll}
    */
   private static native void $obliqa();
}
