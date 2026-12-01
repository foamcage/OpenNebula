package zip.nebula.client.feature.mining.mineshaft.nav;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftObjectiveKind;
public final class MineshaftTourStop {
   public final String id;
   public final ShaftPoint spot;
   public final MineshaftObjectiveKind kind;

   public MineshaftTourStop(String id2, ShaftPoint spot2, MineshaftObjectiveKind kind2) {
      this.id = id2;
      this.spot = spot2;
      this.kind = kind2;
   }

   public final String getId() {
      return this.id;
   }

   public final ShaftPoint getSpot() {
      return this.spot;
   }

   public final MineshaftObjectiveKind getKind() {
      return this.kind;
   }

   @Override
   public String toString() {
      MineshaftObjectiveKind kind2 = this.kind;
      ShaftPoint spot2 = this.spot;
      String id2 = this.id;
      return "TourStop(id=" + id2 + ", spot=" + spot2 + ", kind=" + kind2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.id.hashCode();
      idx = idx * 31 + this.spot.hashCode();
      return idx * 31 + this.kind.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MineshaftTourStop)) {
         return false;
      } else {
         MineshaftTourStop mineshaftTourStop = (MineshaftTourStop)other;
         if (!Objects.equals(this.id, mineshaftTourStop.id)) {
            return false;
         } else {
            return (Objects.equals(this.spot, mineshaftTourStop.spot)) && (this.kind == mineshaftTourStop.kind);
         }
      }
   }
}
