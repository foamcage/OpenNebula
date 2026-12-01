package zip.nebula.client.feature.mining.block;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import kotlin.jvm.JvmField;
import net.minecraft.world.phys.Vec3;

import net.minecraft.core.BlockPos;
public final class PlannedBlockBreak {
   public final BlockPos blockPos;
   public final Vec3 aimPoint;
   public final boolean requiresMovement;
   public final BlockPos standBlockPos;
   public final Vec3 standVec;
   public final Vec3 eyeOrigin;
   public final long estimatedTicks;
   public final long createdAtMs;
   public final List candidatePoints;
   public final int priorityRank;
   public final boolean preAimEligible;

   public PlannedBlockBreak(
      BlockPos blockPos2,
      Vec3 aimPoint2,
      boolean requiresMovement2,
      BlockPos standBlockPos2,
      Vec3 standVec2,
      Vec3 eyeOrigin2,
      long estimatedTicks2,
      long createdAtMs2,
      List candidatePoints2,
      int priorityRank2,
      boolean preAimEligible2
   ) {
      this.blockPos = blockPos2;
      this.aimPoint = aimPoint2;
      this.requiresMovement = requiresMovement2;
      this.standBlockPos = standBlockPos2;
      this.standVec = standVec2;
      this.eyeOrigin = eyeOrigin2;
      this.estimatedTicks = estimatedTicks2;
      this.createdAtMs = createdAtMs2;
      this.candidatePoints = candidatePoints2;
      this.priorityRank = priorityRank2;
      this.preAimEligible = preAimEligible2;
   }

   public final BlockPos getBlockPos() {
      return this.blockPos;
   }

   public final Vec3 getAimPoint() {
      return this.aimPoint;
   }

   public final boolean isRequiresMovement() {
      return this.requiresMovement;
   }

   public final BlockPos getStandBlockPos() {
      return this.standBlockPos;
   }

   public final Vec3 getStandVec() {
      return this.standVec;
   }

   public final Vec3 getEyeOrigin() {
      return this.eyeOrigin;
   }

   public final long getEstimatedTicks() {
      return this.estimatedTicks;
   }

   public final long getCreatedAtMs() {
      return this.createdAtMs;
   }

   public final List getCandidatePoints() {
      return this.candidatePoints;
   }

   public final int getPriorityRank() {
      return this.priorityRank;
   }

   public final boolean isPreAimEligible() {
      return this.preAimEligible;
   }
}
