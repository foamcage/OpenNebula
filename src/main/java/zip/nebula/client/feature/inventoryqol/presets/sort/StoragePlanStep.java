package zip.nebula.client.feature.inventoryqol.presets.sort;


import zip.nebula.client.feature.inventoryqol.presets.PresetDiffPlan;
import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;

public final class StoragePlanStep {
   public final PresetDiffPlan context;
   public final int count;
   public final boolean enabled;
   @JvmField
   public static final int COUNT = PresetDiffPlan.COMPOSE_STABILITY;

   public StoragePlanStep(PresetDiffPlan context2, int count2, boolean enabled2) {
      this.context = context2;
      this.count = count2;
      this.enabled = enabled2;
   }

   public final PresetDiffPlan getContext() {
      return this.context;
   }

   public final int getCount() {
      return this.count;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }
}
