package zip.nebula.client.util.pathfinding.engine;

import kotlin.jvm.internal.DefaultConstructorMarker;

public final class ModeWeights {
   public static final ModeWeights.Companion COMPANION = new ModeWeights.Companion(null);
   public final float walk;
   public final float fly;
   public final float etherwarp;
   public final float aotv;
   public final float warpAtEnd;
   public static final ModeWeights INSTANCE = new ModeWeights(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 31, null);

   public final float getFly() {
      return this.fly;
   }

   public ModeWeights() {
      this(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 31, null);
   }

   public ModeWeights(float walk2, float fly2, float etherwarp2, float aotv2, float warpAtEnd2) {
      this.walk = walk2;
      this.fly = fly2;
      this.etherwarp = etherwarp2;
      this.aotv = aotv2;
      this.warpAtEnd = warpAtEnd2;
   }

   public ModeWeights(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         floatVal = 1.0F;
      }

      if ((idx & 2) != 0) {
         floatVal2 = 1.0F;
      }

      if ((idx & 4) != 0) {
         floatVal3 = 1.0F;
      }

      if ((idx & 8) != 0) {
         floatVal4 = 1.0F;
      }

      if ((idx & 16) != 0) {
         floatVal5 = 1.0F;
      }

      this(floatVal, floatVal2, floatVal3, floatVal4, floatVal5);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ModeWeights)) {
         return false;
      } else {
         ModeWeights modeWeights = (ModeWeights)other;
         if (Float.compare(this.walk, modeWeights.walk) != 0) {
            return false;
         } else if (Float.compare(this.fly, modeWeights.fly) != 0) {
            return false;
         } else if (Float.compare(this.etherwarp, modeWeights.etherwarp) != 0) {
            return false;
         } else {
            return !(Float.compare(this.aotv, modeWeights.aotv) != 0) && (Float.compare(this.warpAtEnd, modeWeights.warpAtEnd) == 0);
         }
      }
   }

   @Override
   public String toString() {
      float warpAtEnd2 = this.warpAtEnd;
      float aotv2 = this.aotv;
      float etherwarp2 = this.etherwarp;
      float fly2 = this.fly;
      float walk2 = this.walk;
      return "ModeWeights(walk=" + walk2 + ", fly=" + fly2 + ", etherwarp=" + etherwarp2 + ", aotv=" + aotv2 + ", warpAtEnd=" + warpAtEnd2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Float.hashCode(this.walk);
      idx = idx * 31 + Float.hashCode(this.fly);
      idx = idx * 31 + Float.hashCode(this.etherwarp);
      idx = idx * 31 + Float.hashCode(this.aotv);
      return idx * 31 + Float.hashCode(this.warpAtEnd);
   }

   public final float getEtherwarp() {
      return this.etherwarp;
   }

   public final float getWalk() {
      return this.walk;
   }

   public final float getAotv() {
      return this.aotv;
   }

   public final float getWarpAtEnd() {
      return this.warpAtEnd;
   }

   public static final ModeWeights getINSTANCE() {
      return INSTANCE;
   }

   public static final class Companion {
      public final ModeWeights getDefault() {
         return ModeWeights.getINSTANCE();
      }

      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
