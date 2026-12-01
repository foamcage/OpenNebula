package zip.nebula.client.feature.mining.mineshaft.nav;

import androidx.compose.runtime.internal.StabilityInferred;
import zip.nebula.client.util.world.BlockArea;

public final class MineshaftBounds {
   public static final MineshaftBounds INSTANCE = new MineshaftBounds();
   public static final BlockArea INNER_AREA = new BlockArea(-200, 0, -200, -100, 44, -150);
   public static final BlockArea PADDED_AREA = new BlockArea(-204, -4, -204, -96, 50, -146);

   public final BlockArea getINNER_AREA() {
      return INNER_AREA;
   }

   public final BlockArea getPADDED_AREA() {
      return PADDED_AREA;
   }
}
