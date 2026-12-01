package zip.nebula.client.feature.mining.commissions;

import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;

import net.minecraft.core.BlockPos;
public final class DwarvenMineLocations {
   public static final Map AREA_WAYPOINTS;

   public static final Map getAREA_WAYPOINTS() {
      return AREA_WAYPOINTS;
   }

   static {
      Pair[] pairs = new Pair[5];
      BlockPos[] posArr = new BlockPos[]{
         new BlockPos(-59, 146, -18), new BlockPos(-86, 152, -18), new BlockPos(-53, 166, -64)
      };
      pairs[0] = TuplesKt.to("Rampart's Quarry", CollectionsKt.listOf(posArr));
      posArr = new BlockPos[]{new BlockPos(-146, 207, -26), new BlockPos(-111, 166, -73)};
      pairs[1] = TuplesKt.to("Upper Mines", CollectionsKt.listOf(posArr));
      posArr = new BlockPos[]{new BlockPos(54, 197, -23), new BlockPos(42, 197, -18)};
      pairs[2] = TuplesKt.to("Lava Springs", CollectionsKt.listOf(posArr));
      posArr = new BlockPos[]{
         new BlockPos(92, 144, 51), new BlockPos(52, 143, 3), new BlockPos(-14, 126, 36)
      };
      pairs[3] = TuplesKt.to("Cliffside Veins", CollectionsKt.listOf(posArr));
      posArr = new BlockPos[]{new BlockPos(116, 152, 83), new BlockPos(119, 152, 44)};
      pairs[4] = TuplesKt.to("Royal Mines", CollectionsKt.listOf(posArr));
      AREA_WAYPOINTS = MapsKt.mapOf(pairs);
   }
}
