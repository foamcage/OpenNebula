package zip.nebula.client.util.pathfinding.etherwarp;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.rotation.core.Rotation;
import net.minecraft.core.BlockPos;
import zip.nebula.client.util.pathfinding.engine.PathBinaryReader;
public final class EtherwarpTeleport {
   public static final EtherwarpTeleport.Companion COMPANION = new EtherwarpTeleport.Companion(null);
   public final BlockPos target;
   public final Rotation rotation;
   public final float margin;
   public final Vec3 feet;
   public final Vec3 eye;

   public final Rotation getRotation() {
      return this.rotation;
   }

   public final BlockPos getTarget() {
      return this.target;
   }

   public EtherwarpTeleport(BlockPos target2, Rotation rotation2, float margin2, Vec3 feet2, Vec3 eye2) {
      this.target = target2;
      this.rotation = rotation2;
      this.margin = margin2;
      this.feet = feet2;
      this.eye = eye2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof EtherwarpTeleport)) {
         return false;
      } else {
         EtherwarpTeleport etherwarpTeleport = (EtherwarpTeleport)other;
         if (!Objects.equals(this.target, etherwarpTeleport.target)) {
            return false;
         } else if (!Objects.equals(this.rotation, etherwarpTeleport.rotation)) {
            return false;
         } else if (Float.compare(this.margin, etherwarpTeleport.margin) != 0) {
            return false;
         } else {
            return (Objects.equals(this.feet, etherwarpTeleport.feet)) && (Objects.equals(this.eye, etherwarpTeleport.eye));
         }
      }
   }

   @Override
   public String toString() {
      Vec3 eye2 = this.eye;
      Vec3 feet2 = this.feet;
      float margin2 = this.margin;
      Rotation rotation2 = this.rotation;
      BlockPos target2 = this.target;
      return "EtherwarpTeleport(target=" + target2 + ", rotation=" + rotation2 + ", margin=" + margin2 + ", feet=" + feet2 + ", eye=" + eye2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.target.hashCode();
      idx = idx * 31 + this.rotation.hashCode();
      idx = idx * 31 + Float.hashCode(this.margin);
      idx = idx * 31 + this.feet.hashCode();
      return idx * 31 + this.eye.hashCode();
   }

   public final Vec3 getFeet() {
      return this.feet;
   }

   public final Vec3 getEye() {
      return this.eye;
   }

   public static final class Companion {
      public Companion() {
      }

      public final EtherwarpTeleport resolveEtherwarpTeleport(PathBinaryReader pathBinaryReader) {
         return new EtherwarpTeleport(pathBinaryReader.getBlockPos(), pathBinaryReader.getRotation(), pathBinaryReader.getBinaryReader(), pathBinaryReader.getPosition(), pathBinaryReader.getPosition());
      }

      public final List collectItems(PathBinaryReader pathBinaryReader) {
         int binaryReaderFast = pathBinaryReader.getBinaryReaderFast();
         ArrayList list = new ArrayList(binaryReaderFast);

         for (int i = 0; i < binaryReaderFast; i++) {
            list.add(EtherwarpTeleport.COMPANION.resolveEtherwarpTeleport(pathBinaryReader));
         }

         return list;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
