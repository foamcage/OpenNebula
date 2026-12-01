package zip.nebula.client.feature.mining.vein.route;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import kotlin.jvm.JvmField;
import net.minecraft.world.phys.Vec3;

public final class MiningRoutePlan {
   public final List steps;
   public final Vec3 fallbackAnchor;

   public MiningRoutePlan(List steps2, Vec3 fallbackAnchor2) {
      this.steps = steps2;
      this.fallbackAnchor = fallbackAnchor2;
   }

   public final List getSteps() {
      return this.steps;
   }

   public final Vec3 getFallbackAnchor() {
      return this.fallbackAnchor;
   }
}
