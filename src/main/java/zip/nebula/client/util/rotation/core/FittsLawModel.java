package zip.nebula.client.util.rotation.core;

import androidx.compose.runtime.internal.StabilityInferred;

import zip.nebula.client.util.rotation.human.MouseTrajectoryProfile;
public final class FittsLawModel {
   public final double a;
   public final double b;

   public FittsLawModel(double a2, double b2) {
      this.a = a2;
      this.b = b2;
   }

   public final double resolveLawModel(double doubleVal) {
      return this.a + this.b * MouseTrajectoryProfile.COMPANION.resolveAmount(doubleVal);
   }

   @Override
   public String toString() {
      double b2 = this.b;
      double a2 = this.a;
      return "Fitts(a=" + a2 + ", b=" + b2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.a);
      return idx * 31 + Double.hashCode(this.b);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FittsLawModel)) {
         return false;
      } else {
         FittsLawModel fittsLawModel = (FittsLawModel)other;
         return !(Double.compare(this.a, fittsLawModel.a) != 0) && (Double.compare(this.b, fittsLawModel.b) == 0);
      }
   }
}
