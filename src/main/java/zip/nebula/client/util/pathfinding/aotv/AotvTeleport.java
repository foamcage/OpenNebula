package zip.nebula.client.util.pathfinding.aotv;
import java.util.Objects;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.rotation.core.Rotation;
public final class AotvTeleport {
   public final Rotation rotation;
   public final Vec3 feet;

   public final Rotation getRotation() {
      return this.rotation;
   }

   public AotvTeleport(Rotation rotation2, Vec3 feet2) {
      this.rotation = rotation2;
      this.feet = feet2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AotvTeleport)) {
         return false;
      } else {
         AotvTeleport aotvTeleport = (AotvTeleport)other;
         return (Objects.equals(this.rotation, aotvTeleport.rotation)) && (Objects.equals(this.feet, aotvTeleport.feet));
      }
   }

   @Override
   public String toString() {
      return "AotvTeleport(rotation=" + this.rotation + ", feet=" + this.feet + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.rotation.hashCode();
      return idx * 31 + this.feet.hashCode();
   }

   public final Vec3 getFeet() {
      return this.feet;
   }
}
