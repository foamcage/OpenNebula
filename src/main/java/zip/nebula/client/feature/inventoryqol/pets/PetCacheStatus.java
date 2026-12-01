package zip.nebula.client.feature.inventoryqol.pets;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import zip.nebula.client.skyblock.pet.SkyBlockPet;

public final class PetCacheStatus {
   public final boolean enabled;
   public final String label;
   public final SkyBlockPet context;
   @JvmField
   public static final int COMPOSE_STABILITY = 8;

   public PetCacheStatus(boolean enabled2, String label2, SkyBlockPet context2) {
      this.enabled = enabled2;
      this.label = label2;
      this.context = context2;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final String getLabel() {
      return this.label;
   }

   public final SkyBlockPet getContext() {
      return this.context;
   }
}
