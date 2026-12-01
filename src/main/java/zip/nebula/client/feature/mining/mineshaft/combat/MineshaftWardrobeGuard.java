package zip.nebula.client.feature.mining.mineshaft.combat;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.util.player.InteractionChecks;

public final class MineshaftWardrobeGuard {
   public boolean enabled;
   public boolean secondaryEnabled;
   public int count;

   public final boolean isEnabled() {
      return this.enabled && !this.secondaryEnabled;
   }

   public final boolean shouldSecondaryEnabled(int idx) {
      if (this.secondaryEnabled) {
         return true;
      } else {
         this.count++;
         if (this.count > 200) {
            this.updateSecondaryEnabled();
            return true;
         } else if (!this.enabled && MineshaftCorpseDetector.INSTANCE.isReadyPrimary() && InteractionChecks.isNoScreenOpen()) {
            this.enabled = true;
            LoadoutSwapperTask.INSTANCE
               .applyCountPrimary(idx, new LoadoutSwapperTask.LoadoutSettings(((kotlin.jvm.functions.Function0) () -> MineshaftWardrobeGuard.resolveSecondaryEnabled(this)), ((kotlin.jvm.functions.Function0) () -> MineshaftWardrobeGuard.resolveSecondaryEnabledSecondary(this))));
            return false;
         } else {
            return false;
         }
      }
   }

   public final void updateSecondaryEnabled() {
      if (this.isEnabled()) {
         LoadoutSwapperTask.INSTANCE.stopIfRunning();
      }

      this.secondaryEnabled = true;
   }

   public static final Unit resolveSecondaryEnabled(MineshaftWardrobeGuard mineshaftWardrobeGuard) {
      mineshaftWardrobeGuard.secondaryEnabled = true;
      return Unit.INSTANCE;
   }

   public static final Unit resolveSecondaryEnabledSecondary(MineshaftWardrobeGuard mineshaftWardrobeGuard) {
      mineshaftWardrobeGuard.secondaryEnabled = true;
      return Unit.INSTANCE;
   }

}
