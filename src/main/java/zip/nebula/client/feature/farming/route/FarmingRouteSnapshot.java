package zip.nebula.client.feature.farming.route;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
public final class FarmingRouteSnapshot {
   public final FarmSetup setup;
   public final List lanes;
   public final List errors;

   public FarmingRouteSnapshot(FarmSetup setup2, List lanes2, List errors2) {
      this.setup = setup2;
      this.lanes = lanes2;
      this.errors = errors2;
   }

   public final FarmSetup getSetup() {
      return this.setup;
   }

   public final List getLanes() {
      return this.lanes;
   }

   public final List getErrors() {
      return this.errors;
   }

   public final boolean isState() {
      return this.errors.isEmpty();
   }

   @Override
   public String toString() {
      List errors2 = this.errors;
      List lanes2 = this.lanes;
      FarmSetup setup2 = this.setup;
      return "FarmingRouteSnapshot(setup=" + setup2 + ", lanes=" + lanes2 + ", errors=" + errors2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.setup.hashCode();
      idx = idx * 31 + this.lanes.hashCode();
      return idx * 31 + this.errors.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FarmingRouteSnapshot)) {
         return false;
      } else {
         FarmingRouteSnapshot farmingRouteSnapshot = (FarmingRouteSnapshot)other;
         if (!Objects.equals(this.setup, farmingRouteSnapshot.setup)) {
            return false;
         } else {
            return (Objects.equals(this.lanes, farmingRouteSnapshot.lanes)) && (Objects.equals(this.errors, farmingRouteSnapshot.errors));
         }
      }
   }
}
