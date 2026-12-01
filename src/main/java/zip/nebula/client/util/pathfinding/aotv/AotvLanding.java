package zip.nebula.client.util.pathfinding.aotv;
import java.util.Objects;
import net.minecraft.world.phys.Vec3;
public final class AotvLanding {
   public final Vec3 feet;
   public final boolean full;

   public AotvLanding(Vec3 feet2, boolean full2) {
      this.feet = feet2;
      this.full = full2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AotvLanding)) {
         return false;
      } else {
         AotvLanding aotvLanding = (AotvLanding)other;
         return (Objects.equals(this.feet, aotvLanding.feet)) && (this.full == aotvLanding.full);
      }
   }

   @Override
   public String toString() {
      return "AotvLanding(feet=" + this.feet + ", full=" + this.full + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.feet.hashCode();
      return idx * 31 + Boolean.hashCode(this.full);
   }

   public final Vec3 getFeet() {
      return this.feet;
   }

   public final boolean isFull() {
      return this.full;
   }
}
