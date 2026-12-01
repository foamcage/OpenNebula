package zip.nebula.client.skyblock.npc;
import java.util.Objects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.BlockPos;
public final class SimpleNpcTarget implements SkyblockNpcTarget {
   public final String displayName;
   public final BlockPos location;
   public static final int COUNT;

   @Override
   public BlockPos getNpcPos() {
      return this.location;
   }

   @Override
   public String getNpcName() {
      return this.displayName;
   }




   public SimpleNpcTarget(String displayName2, BlockPos location2) {
      this.displayName = displayName2;
      this.location = location2;
   }

   static {

      COUNT = 8;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SimpleNpcTarget)) {
         return false;
      } else {
         SimpleNpcTarget simpleNpcTarget = (SimpleNpcTarget)other;
         return (Objects.equals(this.displayName, simpleNpcTarget.displayName)) && (Objects.equals(this.location, simpleNpcTarget.location));
      }
   }

   @Override
   public String toString() {
      return "SimpleNpcTarget(displayName=" + this.displayName + ", location=" + this.location + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.displayName.hashCode();
      return idx * 31 + this.location.hashCode();
   }
}
