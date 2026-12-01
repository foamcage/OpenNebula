package zip.nebula.client.feature.inventoryqol.presets;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import kotlin.jvm.JvmField;

public final class PresetApplyPlan {
   public final PresetDiffPlan context;
   public final List items;
   public final int count;
   public final boolean enabled;
   @JvmField
   public static final int COUNT = PresetDiffPlan.COMPOSE_STABILITY;

   public PresetApplyPlan(PresetDiffPlan context2, List items2, int count2, boolean enabled2) {
      this.context = context2;
      this.items = items2;
      this.count = count2;
      this.enabled = enabled2;
   }

   public final PresetDiffPlan getContext() {
      return this.context;
   }

   public final List getItems() {
      return this.items;
   }

   public final int getCount() {
      return this.count;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }
}
