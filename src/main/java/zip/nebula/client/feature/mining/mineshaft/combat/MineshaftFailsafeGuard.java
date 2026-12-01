package zip.nebula.client.feature.mining.mineshaft.combat;

import androidx.compose.runtime.internal.StabilityInferred;
import net.minecraft.client.player.LocalPlayer;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class MineshaftFailsafeGuard {
   public static final MineshaftFailsafeGuard INSTANCE = new MineshaftFailsafeGuard();
   public static boolean portalTransitionActive;
   public static boolean ascensionRopeActive;
   public static Long pendingLeapTick;

   public final void setPortalTransitionActive(boolean flag) {
      portalTransitionActive = flag;
      this.syncFailsafeSuppression();
   }

   public final void setAscensionRopeActive(boolean flag) {
      ascensionRopeActive = flag;
      this.syncFailsafeSuppression();
   }

   public final void markLeapInitiated(long longVal) {
      pendingLeapTick = longVal;
      this.syncFailsafeSuppression();
   }

   public final void clearPendingLeap() {
      pendingLeapTick = null;
      this.syncFailsafeSuppression();
   }

   public final Long findTeleportTickSince(long longVal) {
      Long elapsedMsSecondary = MineshaftCorpseDetector.INSTANCE.getElapsedMsSecondary();
      if (elapsedMsSecondary != null) {
         Long val = elapsedMsSecondary;
         long val2 = val.longValue();
         elapsedMsSecondary = val2 >= longVal ? val : null;
      } else {
         elapsedMsSecondary = null;
      }

      return elapsedMsSecondary;
   }

   public final boolean isLeapOrTeleportInProgress(long longVal) {
      if (pendingLeapTick != null) {
         return true;
      } else {
         Long elapsedMsSecondary = MineshaftCorpseDetector.INSTANCE.getElapsedMsSecondary();
         if (elapsedMsSecondary != null) {
            long val = elapsedMsSecondary;
            if (longVal - val > 100L) {
               return false;
            } else {
               if (longVal - val >= 2L) {
                  LocalPlayer player = MinecraftAccessor.getPlayer();
                  if ((player != null) && (player.onGround())) {
                     return false;
                  }
               }

               return true;
            }
         } else {
            return false;
         }
      }
   }

   public final void tickLeapTimeout(long longVal) {
      Long val = pendingLeapTick;
      if (val != null && (this.findTeleportTickSince(val) != null || longVal - val >= 20L)) {
         pendingLeapTick = null;
      }

      this.syncFailsafeSuppression();
   }

   public final void reset() {
      this.setPortalTransitionActive(false);
      this.setAscensionRopeActive(false);
      pendingLeapTick = null;
      this.syncFailsafeSuppression();
   }

   private void syncFailsafeSuppression() {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (activeMacro != null) {
         activeMacro.setExternallyPaused(portalTransitionActive || ascensionRopeActive || pendingLeapTick != null);
      }
   }
}
