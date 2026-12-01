package zip.nebula.client.feature.rift.bacte;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.phys.Vec3;

public final class BacteEntityPositionUtil {
   public static final Vec3 resolvePosition(Entity entity) {
      InterpolationHandler interpolation = entity.getInterpolation();
      if (interpolation != null) {
         Vec3 vec = interpolation.position();
         if (vec != null) {
            return vec;
         }
      }

      return entity.position();
   }
}
