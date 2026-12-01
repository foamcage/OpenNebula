package zip.nebula.client.feature.autonucleus.setup;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import net.minecraft.core.Vec3i;

import net.minecraft.core.BlockPos;
public final class NucleusWaypointSorter {
   public static final List resolveItems(List list, BlockPos pos, Function1 callback) {
      List list2 = CollectionsKt.toMutableList(list);
      Object obj = null;
      obj = pos;
      List listBuilder = CollectionsKt.createListBuilder();
      List list3 = listBuilder;

      while (!list2.isEmpty()) {
         Iterable iterable = list2;
         Iterator it = iterable.iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         }

         Object item = it.next();
         Object item2;
         if (!it.hasNext()) {
            item2 = (BlockPos)item;
         } else {
            item2 = (BlockPos)callback.invoke(item);
            double value = item2 != null ? ((BlockPos)item2).distSqr((Vec3i)obj) : Double.MAX_VALUE;

            do {
               Object item3 = it.next();
               item2 = (BlockPos)callback.invoke(item3);
               double value2 = item2 != null ? ((BlockPos)item2).distSqr((Vec3i)obj) : Double.MAX_VALUE;
               if (Double.compare(value, value2) > 0) {
                  item = item3;
                  value = value2;
               }
            } while (it.hasNext());

            item2 = (BlockPos)item;
         }

         Object item4 = item2;
         list2.remove(item4);
         list3.add(item4);
         item2 = (BlockPos)callback.invoke(item4);
         if (item2 == null) {
            item2 = (BlockPos)obj;
         }

         obj = item2;
      }

      return CollectionsKt.build(listBuilder);
   }
}
