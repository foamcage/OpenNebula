package zip.nebula.client.feature.rift.bacte;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.internal.DefaultConstructorMarker;

public final class BacteClearance {
   public static final BacteClearance.Companion COMPANION = new BacteClearance.Companion(null);
   public final double value;
   public final BacteHazardEvaluator.HazardType kind;
   public static final BacteClearance INSTANCE = new BacteClearance(Double.POSITIVE_INFINITY, null);

   public BacteClearance(double value2, BacteHazardEvaluator.HazardType kind2) {
      this.value = value2;
      this.kind = kind2;
   }

   public final double getValue() {
      return this.value;
   }

   public final BacteHazardEvaluator.HazardType getKind() {
      return this.kind;
   }

   public final BacteClearance resolveBacteClearance(BacteClearance bacteClearance) {
      return bacteClearance.value < this.value ? bacteClearance : this;
   }

   @Override
   public String toString() {
      BacteHazardEvaluator.HazardType kind2 = this.kind;
      double value2 = this.value;
      return "Clearance(value=" + value2 + ", kind=" + kind2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.value);
      return idx * 31 + (this.kind == null ? 0 : this.kind.hashCode());
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof BacteClearance)) {
         return false;
      } else {
         BacteClearance bacteClearance = (BacteClearance)other;
         return !(Double.compare(this.value, bacteClearance.value) != 0) && (this.kind == bacteClearance.kind);
      }
   }

   public static final BacteClearance getINSTANCE() {
      return INSTANCE;
   }

   public static final class Companion {
      public Companion() {
      }

      public final BacteClearance getBacteClearance() {
         return BacteClearance.getINSTANCE();
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
