package zip.nebula.client.util.pathfinding.aotv;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.miningqol.core.StructureScannerFeature;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;

import net.minecraft.core.BlockPos;
public final class NoTeleportZoneRegistry {
   public static final NoTeleportZoneRegistry INSTANCE = new NoTeleportZoneRegistry();
   public static final Map ENTRIES_BY_KEY;

   private AABB resolveBounds() {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS) {
         return null;
      } else {
         BlockPos blockPos = StructureScannerFeature.INSTANCE.getBlockPos();
         if (blockPos == null) {
            return null;
         } else {
            BlockPos pos = blockPos;
            return new AABB(
               (double)pos.getX() - 60.0,
               (double)pos.getY() - 20.0,
               (double)pos.getZ() - 85.0,
               (double)pos.getX() + 60.0,
               190.0,
               (double)pos.getZ() + 35.0
            );
         }
      }
   }

   public final List getItems() {
      List list = (List)ENTRIES_BY_KEY.get(SkyBlockProfileTracker.INSTANCE.getEntry());
      if (list == null) {
         list = CollectionsKt.emptyList();
      }

      return CollectionsKt.plus(list, CollectionsKt.listOfNotNull(this.resolveBounds()));
   }

   public final boolean canPosition(Vec3 vec) {
      Iterable items = this.getItems();
      boolean flag;
      if (items instanceof Collection && ((Collection)items).isEmpty()) {
         flag = false;
      } else {
         Iterator it = items.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            AABB bounds = (AABB)obj;
            if (bounds.contains(vec)) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   static {
      Pair[] pairs = new Pair[]{TuplesKt.to(SkyBlockProfileTracker.Stage.TORRHUS_CANYON, CollectionsKt.listOf(new AABB(-656.0, 30.0, 177.0, -632.0, 141.0, 198.0))), null, null};
      SkyBlockProfileTracker.Stage CRIMSON_ISLE = SkyBlockProfileTracker.Stage.CRIMSON_ISLE;
      AABB[] boundsArr = new AABB[]{new AABB(-365.0, 77.0, -458.0, -356.0, 81.0, -420.0), new AABB(-270.0, 85.0, -642.0, -168.0, 152.0, -553.0)};
      pairs[1] = TuplesKt.to(CRIMSON_ISLE, CollectionsKt.listOf(boundsArr));
      pairs[2] = TuplesKt.to(SkyBlockProfileTracker.Stage.GALATEA, CollectionsKt.listOf(new AABB(-771.0, 143.0, -14.0, -770.0, 145.0, -13.0)));
      ENTRIES_BY_KEY = MapsKt.mapOf(pairs);
   }
}
