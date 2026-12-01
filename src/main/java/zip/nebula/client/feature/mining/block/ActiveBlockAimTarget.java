package zip.nebula.client.feature.mining.block;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import kotlin.jvm.JvmField;
import net.minecraft.world.phys.Vec3;

import net.minecraft.core.BlockPos;
public final class ActiveBlockAimTarget {
   public final BlockPos blockPos;
   public final Vec3 aimPoint;
   public final Vec3 faceNormal;
   public final List samplePoints;
   public final double distanceSq;
   public final double angleDelta;

   public ActiveBlockAimTarget(BlockPos blockPos2, Vec3 aimPoint2, Vec3 faceNormal2, List samplePoints2, double distanceSq2, double angleDelta2) {
      this.blockPos = blockPos2;
      this.aimPoint = aimPoint2;
      this.faceNormal = faceNormal2;
      this.samplePoints = samplePoints2;
      this.distanceSq = distanceSq2;
      this.angleDelta = angleDelta2;
   }

   public final BlockPos getBlockPos() {
      return this.blockPos;
   }

   public final Vec3 getAimPoint() {
      return this.aimPoint;
   }

   public final Vec3 getFaceNormal() {
      return this.faceNormal;
   }

   public final List getSamplePoints() {
      return this.samplePoints;
   }

   public final double getDistanceSq() {
      return this.distanceSq;
   }

   public final double getAngleDelta() {
      return this.angleDelta;
   }
}
