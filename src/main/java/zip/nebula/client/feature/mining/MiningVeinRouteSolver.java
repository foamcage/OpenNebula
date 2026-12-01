package zip.nebula.client.feature.mining;

import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.world.BlockTargetFilter;

public final class MiningVeinRouteSolver {
   public static final List items;

   public static final List getItems() {
      return items;
   }

   public static final int computeCount(double doubleVal) {
      return (int)Math.floor(Math.min(doubleVal, 3.0) + 2.62);
   }

   public static final Object solveVeinRouteAsync(
      Vec3 vec, List list, BlockTargetFilter blockTargetFilter, Function2 block, Function2 block2, Function3 content, Continuation continuation
   ) {
      return null;
   }

   static {
      Double[] doubleVals = new Double[]{32.0, 40.0, 48.0, 64.0, 80.0, 96.0, 112.0, 128.0};
      items = CollectionsKt.listOf(doubleVals);
   }

}
