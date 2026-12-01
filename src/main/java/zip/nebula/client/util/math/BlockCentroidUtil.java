package zip.nebula.client.util.math;

import java.util.Collection;
import net.minecraft.world.phys.Vec3;

import net.minecraft.core.BlockPos;
public final class BlockCentroidUtil {
   public static final Vec3 resolveVecForCollection(Collection collection) {
      if (collection.isEmpty()) {
         String str = "Cannot calculate the center of an empty block collection";
         throw new IllegalArgumentException(str.toString());
      } else {
         double value = 0.0;
         double value2 = 0.0;
         double value3 = 0.0;
         Iterable iterable = collection;

         for (Object item : iterable) {
            BlockPos pos = (BlockPos)item;
            value += (double)pos.getX() + 0.5;
            value2 += (double)pos.getY() + 0.5;
            value3 += (double)pos.getZ() + 0.5;
         }

         return new Vec3(value / (double)collection.size(), value2 / (double)collection.size(), value3 / (double)collection.size());
      }
   }
}
