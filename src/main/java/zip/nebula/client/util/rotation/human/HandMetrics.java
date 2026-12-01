package zip.nebula.client.util.rotation.human;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.JvmField;
import zip.nebula.client.util.rotation.core.FittsLawModel;
public final class HandMetrics {
   public final int movements;
   public final FittsLawModel fitts;
   public final List strokeTimes;
   public final double single;
   public final double overshoots;
   public final double overshoot;
   public final double corrected;
   public final int targetLong;
   public final double bow;
   public final double detour;
   public final double detourError;
   public final double side;
   public final double sideError;
   public final int sided;

   public HandMetrics(
      int movements2,
      FittsLawModel fitts2,
      List strokeTimes2,
      double single2,
      double overshoots2,
      double overshoot2,
      double corrected2,
      int targetLong2,
      double bow2,
      double detour2,
      double detourError2,
      double side2,
      double sideError2,
      int sided2
   ) {
      this.movements = movements2;
      this.fitts = fitts2;
      this.strokeTimes = strokeTimes2;
      this.single = single2;
      this.overshoots = overshoots2;
      this.overshoot = overshoot2;
      this.corrected = corrected2;
      this.targetLong = targetLong2;
      this.bow = bow2;
      this.detour = detour2;
      this.detourError = detourError2;
      this.side = side2;
      this.sideError = sideError2;
      this.sided = sided2;
   }

   public final int getMovements() {
      return this.movements;
   }

   public final FittsLawModel getFitts() {
      return this.fitts;
   }

   public final List getStrokeTimes() {
      return this.strokeTimes;
   }

   public final double getSingle() {
      return this.single;
   }

   public final double getOvershoots() {
      return this.overshoots;
   }

   public final double getCorrected() {
      return this.corrected;
   }

   public final int getTargetLong() {
      return this.targetLong;
   }

   public final double getBow() {
      return this.bow;
   }

   public final double getDetour() {
      return this.detour;
   }

   public final double getDetourError() {
      return this.detourError;
   }

   public final double getSide() {
      return this.side;
   }

   public final double getSideError() {
      return this.sideError;
   }

   @Override
   public String toString() {
      int sided2 = this.sided;
      double sideError2 = this.sideError;
      double side2 = this.side;
      double detourError2 = this.detourError;
      double detour2 = this.detour;
      double bow2 = this.bow;
      int targetLong2 = this.targetLong;
      double corrected2 = this.corrected;
      double overshoot2 = this.overshoot;
      double overshoots2 = this.overshoots;
      double single2 = this.single;
      List strokeTimes2 = this.strokeTimes;
      FittsLawModel fitts2 = this.fitts;
      int movements2 = this.movements;
      return "HandMetrics(movements="
         + movements2
         + ", fitts="
         + fitts2
         + ", strokeTimes="
         + strokeTimes2
         + ", single="
         + single2
         + ", overshoots="
         + overshoots2
         + ", overshoot="
         + overshoot2
         + ", corrected="
         + corrected2
         + ", long="
         + targetLong2
         + ", bow="
         + bow2
         + ", detour="
         + detour2
         + ", detourError="
         + detourError2
         + ", side="
         + side2
         + ", sideError="
         + sideError2
         + ", sided="
         + sided2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.movements);
      idx = idx * 31 + (this.fitts == null ? 0 : this.fitts.hashCode());
      idx = idx * 31 + this.strokeTimes.hashCode();
      idx = idx * 31 + Double.hashCode(this.single);
      idx = idx * 31 + Double.hashCode(this.overshoots);
      idx = idx * 31 + Double.hashCode(this.overshoot);
      idx = idx * 31 + Double.hashCode(this.corrected);
      idx = idx * 31 + Integer.hashCode(this.targetLong);
      idx = idx * 31 + Double.hashCode(this.bow);
      idx = idx * 31 + Double.hashCode(this.detour);
      idx = idx * 31 + Double.hashCode(this.detourError);
      idx = idx * 31 + Double.hashCode(this.side);
      idx = idx * 31 + Double.hashCode(this.sideError);
      return idx * 31 + Integer.hashCode(this.sided);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HandMetrics)) {
         return false;
      } else {
         HandMetrics handMetrics = (HandMetrics)other;
         if (this.movements != handMetrics.movements) {
            return false;
         } else if (!Objects.equals(this.fitts, handMetrics.fitts)) {
            return false;
         } else if (!Objects.equals(this.strokeTimes, handMetrics.strokeTimes)) {
            return false;
         } else if (Double.compare(this.single, handMetrics.single) != 0) {
            return false;
         } else if (Double.compare(this.overshoots, handMetrics.overshoots) != 0) {
            return false;
         } else if (Double.compare(this.overshoot, handMetrics.overshoot) != 0) {
            return false;
         } else if (Double.compare(this.corrected, handMetrics.corrected) != 0) {
            return false;
         } else if (this.targetLong != handMetrics.targetLong) {
            return false;
         } else if (Double.compare(this.bow, handMetrics.bow) != 0) {
            return false;
         } else if (Double.compare(this.detour, handMetrics.detour) != 0) {
            return false;
         } else if (Double.compare(this.detourError, handMetrics.detourError) != 0) {
            return false;
         } else if (Double.compare(this.side, handMetrics.side) != 0) {
            return false;
         } else {
            return !(Double.compare(this.sideError, handMetrics.sideError) != 0) && (this.sided == handMetrics.sided);
         }
      }
   }
}
