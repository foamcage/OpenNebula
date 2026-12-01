package zip.nebula.client.util.pathfinding.engine;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.internal.DefaultConstructorMarker;

public final class PathTimingProfile {
   public final float walkSpeed;
   public final float flySpeed;
   public final float takeoff;
   public final float landing;
   public final float etherwarp;
   public final float aotv;
   public final float perDegree;
   public final float aim;
   public final float ewAim;
   public final float ewPerDegree;

   public PathTimingProfile(float walkSpeed2, float flySpeed2, float takeoff2, float landing2, float etherwarp2, float aotv2, float perDegree2, float aim2, float ewAim2, float ewPerDegree2) {
      this.walkSpeed = walkSpeed2;
      this.flySpeed = flySpeed2;
      this.takeoff = takeoff2;
      this.landing = landing2;
      this.etherwarp = etherwarp2;
      this.aotv = aotv2;
      this.perDegree = perDegree2;
      this.aim = aim2;
      this.ewAim = ewAim2;
      this.ewPerDegree = ewPerDegree2;
   }

   public PathTimingProfile(
      float floatVal,
      float floatVal2,
      float floatVal3,
      float floatVal4,
      float floatVal5,
      float floatVal6,
      float floatVal7,
      float floatVal8,
      float floatVal9,
      float floatVal10,
      int idx,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 1) != 0) {
         floatVal = 0.28F;
      }

      if ((idx & 2) != 0) {
         floatVal2 = 1.09F;
      }

      if ((idx & 4) != 0) {
         floatVal3 = 14.0F;
      }

      if ((idx & 8) != 0) {
         floatVal4 = 12.0F;
      }

      if ((idx & 16) != 0) {
         floatVal5 = 10.0F;
      }

      if ((idx & 32) != 0) {
         floatVal6 = 4.0F;
      }

      if ((idx & 64) != 0) {
         floatVal7 = 0.02F;
      }

      if ((idx & 128) != 0) {
         floatVal8 = 6.0F;
      }

      if ((idx & 256) != 0) {
         floatVal9 = 6.0F;
      }

      if ((idx & 512) != 0) {
         floatVal10 = 0.02F;
      }

      this(floatVal, floatVal2, floatVal3, floatVal4, floatVal5, floatVal6, floatVal7, floatVal8, floatVal9, floatVal10);
   }

   public final float getWalkSpeed() {
      return this.walkSpeed;
   }

   public final float getFlySpeed() {
      return this.flySpeed;
   }

   public final float getTakeoff() {
      return this.takeoff;
   }

   public final float getLanding() {
      return this.landing;
   }

   public final float getEtherwarp() {
      return this.etherwarp;
   }

   public final float getAotv() {
      return this.aotv;
   }

   public final float getPerDegree() {
      return this.perDegree;
   }

   public final float getAim() {
      return this.aim;
   }

   public final float getEwAim() {
      return this.ewAim;
   }

   public final float getEwPerDegree() {
      return this.ewPerDegree;
   }

   @Override
   public String toString() {
      float ewPerDegree2 = this.ewPerDegree;
      float ewAim2 = this.ewAim;
      float aim2 = this.aim;
      float perDegree2 = this.perDegree;
      float aotv2 = this.aotv;
      float etherwarp2 = this.etherwarp;
      float landing2 = this.landing;
      float takeoff2 = this.takeoff;
      float flySpeed2 = this.flySpeed;
      float walkSpeed2 = this.walkSpeed;
      return "Timing(walkSpeed="
         + walkSpeed2
         + ", flySpeed="
         + flySpeed2
         + ", takeoff="
         + takeoff2
         + ", landing="
         + landing2
         + ", etherwarp="
         + etherwarp2
         + ", aotv="
         + aotv2
         + ", perDegree="
         + perDegree2
         + ", aim="
         + aim2
         + ", ewAim="
         + ewAim2
         + ", ewPerDegree="
         + ewPerDegree2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Float.hashCode(this.walkSpeed);
      idx = idx * 31 + Float.hashCode(this.flySpeed);
      idx = idx * 31 + Float.hashCode(this.takeoff);
      idx = idx * 31 + Float.hashCode(this.landing);
      idx = idx * 31 + Float.hashCode(this.etherwarp);
      idx = idx * 31 + Float.hashCode(this.aotv);
      idx = idx * 31 + Float.hashCode(this.perDegree);
      idx = idx * 31 + Float.hashCode(this.aim);
      idx = idx * 31 + Float.hashCode(this.ewAim);
      return idx * 31 + Float.hashCode(this.ewPerDegree);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PathTimingProfile)) {
         return false;
      } else {
         PathTimingProfile pathTimingProfile = (PathTimingProfile)other;
         if (Float.compare(this.walkSpeed, pathTimingProfile.walkSpeed) != 0) {
            return false;
         } else if (Float.compare(this.flySpeed, pathTimingProfile.flySpeed) != 0) {
            return false;
         } else if (Float.compare(this.takeoff, pathTimingProfile.takeoff) != 0) {
            return false;
         } else if (Float.compare(this.landing, pathTimingProfile.landing) != 0) {
            return false;
         } else if (Float.compare(this.etherwarp, pathTimingProfile.etherwarp) != 0) {
            return false;
         } else if (Float.compare(this.aotv, pathTimingProfile.aotv) != 0) {
            return false;
         } else if (Float.compare(this.perDegree, pathTimingProfile.perDegree) != 0) {
            return false;
         } else if (Float.compare(this.aim, pathTimingProfile.aim) != 0) {
            return false;
         } else {
            return !(Float.compare(this.ewAim, pathTimingProfile.ewAim) != 0) && (Float.compare(this.ewPerDegree, pathTimingProfile.ewPerDegree) == 0);
         }
      }
   }

   public PathTimingProfile() {
      this(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1023, null);
   }

   public PathTimingProfile(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, float floatVal7, float floatVal8) {
      this(floatVal, floatVal2, 0.0F, 0.0F, floatVal3, floatVal4, floatVal5, floatVal6, floatVal7, floatVal8, 12, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
