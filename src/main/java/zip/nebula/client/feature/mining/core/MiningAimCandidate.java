package zip.nebula.client.feature.mining.core;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import net.minecraft.world.phys.Vec3;

public final class MiningAimCandidate {
   public final Vec3 hitPoint;
   public final boolean isFallback;
   public final double score;

   public MiningAimCandidate(Vec3 hitPoint2, boolean isFallback2, double score2) {
      this.hitPoint = hitPoint2;
      this.isFallback = isFallback2;
      this.score = score2;
   }

   public final Vec3 getHitPoint() {
      return this.hitPoint;
   }

   public final boolean isFallback() {
      return this.isFallback;
   }

   public final double getScore() {
      return this.score;
   }
}
