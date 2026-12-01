package zip.nebula.client.feature.dungeonutils.room;

import androidx.compose.runtime.internal.StabilityInferred;

public final class DungeonRoomCell {
   public static final DungeonRoomCell INSTANCE = new DungeonRoomCell();
   public static float factor;

   public final float getFactor() {
      return factor;
   }

   public final void setFactor(float floatVal) {
      factor = floatVal;
   }
}
