package zip.nebula.client.util.pathfinding.engine;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
public final class PathPoint {
   public static final PathPoint.Companion COMPANION = new PathPoint.Companion(null);
   public final BlockPos block;
   public final Vec3 feet;
   public final int flags;
   public final int arrive;
   public final int features;

   public PathPoint(BlockPos block2, Vec3 feet2, int flags2, int arrive2, int features2) {
      this.block = block2;
      this.feet = feet2;
      this.flags = flags2;
      this.arrive = arrive2;
      this.features = features2;
   }

   public final BlockPos getBlock() {
      return this.block;
   }

   public final Vec3 getFeet() {
      return this.feet;
   }

   public final boolean isState() {
      return (this.flags & 2) != 0;
   }

   public final boolean isStatePrimary() {
      return (this.flags & 1) != 0;
   }

   public final boolean isStateSecondary() {
      return (this.flags & 32) != 0;
   }

   public final boolean isStateAlternate() {
      return (this.flags & 512) != 0;
   }

   public final boolean isStateFallback() {
      return (this.features & 1) != 0;
   }

   @Override
   public String toString() {
      int features2 = this.features;
      int arrive2 = this.arrive;
      int flags2 = this.flags;
      Vec3 feet2 = this.feet;
      BlockPos block2 = this.block;
      return "PathPoint(block=" + block2 + ", feet=" + feet2 + ", flags=" + flags2 + ", arrive=" + arrive2 + ", features=" + features2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.block.hashCode();
      idx = idx * 31 + this.feet.hashCode();
      idx = idx * 31 + Integer.hashCode(this.flags);
      idx = idx * 31 + Integer.hashCode(this.arrive);
      return idx * 31 + Integer.hashCode(this.features);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PathPoint)) {
         return false;
      } else {
         PathPoint pathPoint = (PathPoint)other;
         if (!Objects.equals(this.block, pathPoint.block)) {
            return false;
         } else if (!Objects.equals(this.feet, pathPoint.feet)) {
            return false;
         } else if (this.flags != pathPoint.flags) {
            return false;
         } else {
            return !(this.arrive != pathPoint.arrive) && (this.features == pathPoint.features);
         }
      }
   }

   public static final class Companion {
      public Companion() {
      }

      public final PathPoint createTarget(PathBinaryReader pathBinaryReader) {
         return new PathPoint(pathBinaryReader.getBlockPos(), pathBinaryReader.getPosition(), pathBinaryReader.getBinaryReaderFast(), pathBinaryReader.getBinaryReaderSafe(), pathBinaryReader.getBinaryReaderSafe());
      }

      public final List resolveItems(PathBinaryReader pathBinaryReader) {
         int binaryReaderNow = pathBinaryReader.getBinaryReaderNow();
         ArrayList list = new ArrayList(binaryReaderNow);

         for (int i = 0; i < binaryReaderNow; i++) {
            list.add(PathPoint.COMPANION.createTarget(pathBinaryReader));
         }

         return list;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
