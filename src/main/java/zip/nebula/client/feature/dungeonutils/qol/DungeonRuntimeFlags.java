package zip.nebula.client.feature.dungeonutils.qol;

import androidx.compose.runtime.internal.StabilityInferred;

public final class DungeonRuntimeFlags {
   public static final DungeonRuntimeFlags INSTANCE = new DungeonRuntimeFlags();
   public static boolean active;

   public final void setActive(boolean flag) {
      active = flag;
   }
}
