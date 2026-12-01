package zip.nebula.client.util.pathfinding.engine;
import java.util.Objects;
import net.minecraft.world.phys.Vec3;
public final class VecPathTarget implements StaticSpatialTarget {
   public final Vec3 position;

   @Override
   public Vec3 getTargetPosition() {
      return this.position;
   }

   public VecPathTarget(Vec3 position2) {
      this.position = position2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VecPathTarget)) {
         return false;
      } else {
         VecPathTarget vecPathTarget = (VecPathTarget)other;
         return Objects.equals(this.position, vecPathTarget.position);
      }
   }

   @Override
   public String toString() {
      return "VecPathTarget(position=" + this.position + ")";
   }

   @Override
   public int hashCode() {
      return this.position.hashCode();
   }
}
