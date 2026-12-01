package zip.nebula.client.feature.mining.vein.solver;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import kotlin.jvm.JvmField;
import net.minecraft.world.phys.Vec3;

import zip.nebula.client.feature.mining.vein.route.VeinPlanStopReason;
public final class VeinTargetPlan {
   public final List items;
   public final VeinPlanStopReason veinPlanStopReason;
   public final List itemsPrimary;
   public final List itemsSecondary;
   public final Vec3 vec;
   public final int count;
   public final int countPrimary;
   public final int countSecondary;
   public final long timestamp;

   public VeinTargetPlan(List items2, VeinPlanStopReason veinPlanStopReason2, List itemsPrimary2, List itemsSecondary2, Vec3 vec2, int count2, int countPrimary2, int countSecondary2, long timestamp2) {
      this.items = items2;
      this.veinPlanStopReason = veinPlanStopReason2;
      this.itemsPrimary = itemsPrimary2;
      this.itemsSecondary = itemsSecondary2;
      this.vec = vec2;
      this.count = count2;
      this.countPrimary = countPrimary2;
      this.countSecondary = countSecondary2;
      this.timestamp = timestamp2;
   }

   public final List getItems() {
      return this.items;
   }

   public final VeinPlanStopReason getVeinPlanStopReason() {
      return this.veinPlanStopReason;
   }

   public final List getItemsPrimary() {
      return this.itemsPrimary;
   }

   public final Vec3 getVec() {
      return this.vec;
   }

   public final int getCount() {
      return this.count;
   }

   public final int getCountSecondary() {
      return this.countSecondary;
   }

   public final long getTimestamp() {
      return this.timestamp;
   }
}
