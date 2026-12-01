package zip.nebula.client.feature.autonucleus.setup;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
public final class NucleusLeg {
   public final NucleusTravelMode start;
   public final NucleusRouteSource travel;

   public NucleusLeg(NucleusTravelMode start2, NucleusRouteSource travel2) {
      this.start = start2;
      this.travel = travel2;
   }

   public NucleusLeg(NucleusTravelMode nucleusTravelMode, NucleusRouteSource nucleusRouteSource, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         nucleusTravelMode = NucleusTravelMode.NUCLEUS;
      }

      if ((idx & 2) != 0) {
         nucleusRouteSource = NucleusRouteSource.Auto.INSTANCE;
      }

      this(nucleusTravelMode, nucleusRouteSource);
   }

   public final NucleusTravelMode getStart() {
      return this.start;
   }

   public final NucleusRouteSource getTravel() {
      return this.travel;
   }

   public final String getText() {
      return this.start + " " + NucleusRouteLabelHelper.resolveText(this.travel);
   }

   public final NucleusLeg copy(NucleusTravelMode nucleusTravelMode, NucleusRouteSource nucleusRouteSource) {
      return new NucleusLeg(nucleusTravelMode, nucleusRouteSource);
   }

   public static NucleusLeg copyWithDefaults(NucleusLeg nucleusLeg, NucleusTravelMode nucleusTravelMode, NucleusRouteSource nucleusRouteSource, int idx, Object obj) {
      if ((idx & 1) != 0) {
         nucleusTravelMode = nucleusLeg.start;
      }

      if ((idx & 2) != 0) {
         nucleusRouteSource = nucleusLeg.travel;
      }

      return nucleusLeg.copy(nucleusTravelMode, nucleusRouteSource);
   }

   @Override
   public String toString() {
      return "Leg(start=" + this.start + ", travel=" + this.travel + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.start.hashCode();
      return idx * 31 + this.travel.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof NucleusLeg)) {
         return false;
      } else {
         NucleusLeg nucleusLeg = (NucleusLeg)other;
         return !(this.start != nucleusLeg.start) && (Objects.equals(this.travel, nucleusLeg.travel));
      }
   }

   public NucleusLeg() {
      this(null, null, 3, null);
   }
}
