package zip.nebula.client.feature.dungeonutils.m7;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
public final class ArrowSolution {
   public final ArrowVector velocity;
   public final double flightTicks;
   public final int pathTick;

   public ArrowSolution(ArrowVector velocity2, double flightTicks2, int pathTick2) {
      this.velocity = velocity2;
      this.flightTicks = flightTicks2;
      this.pathTick = pathTick2;
   }

   public ArrowSolution(ArrowVector arrowVector, double doubleVal, int idx, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 4) != 0) {
         idx = 0;
      }

      this(arrowVector, doubleVal, idx);
   }

   public final ArrowVector getVelocity() {
      return this.velocity;
   }

   public final double getFlightTicks() {
      return this.flightTicks;
   }

   public final int getPathTick() {
      return this.pathTick;
   }

   public final ArrowSolution copy(ArrowVector arrowVector, double doubleVal, int idx) {
      return new ArrowSolution(arrowVector, doubleVal, idx);
   }

   public static ArrowSolution copyWithDefaults(ArrowSolution arrowSolution, ArrowVector arrowVector, double doubleVal, int idx, int index, Object obj) {
      if ((index & 1) != 0) {
         arrowVector = arrowSolution.velocity;
      }

      if ((index & 2) != 0) {
         doubleVal = arrowSolution.flightTicks;
      }

      if ((index & 4) != 0) {
         idx = arrowSolution.pathTick;
      }

      return arrowSolution.copy(arrowVector, doubleVal, idx);
   }

   @Override
   public String toString() {
      int pathTick2 = this.pathTick;
      double flightTicks2 = this.flightTicks;
      ArrowVector velocity2 = this.velocity;
      return "ArrowSolution(velocity=" + velocity2 + ", flightTicks=" + flightTicks2 + ", pathTick=" + pathTick2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.velocity.hashCode();
      idx = idx * 31 + Double.hashCode(this.flightTicks);
      return idx * 31 + Integer.hashCode(this.pathTick);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ArrowSolution)) {
         return false;
      } else {
         ArrowSolution arrowSolution = (ArrowSolution)other;
         if (!Objects.equals(this.velocity, arrowSolution.velocity)) {
            return false;
         } else {
            return !(Double.compare(this.flightTicks, arrowSolution.flightTicks) != 0) && (this.pathTick == arrowSolution.pathTick);
         }
      }
   }

   public ArrowSolution(ArrowVector arrowVector, double doubleVal) {
      this(arrowVector, doubleVal, 0, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
