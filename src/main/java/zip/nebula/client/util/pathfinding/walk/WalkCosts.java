package zip.nebula.client.util.pathfinding.walk;

import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.io.LittleEndianByteWriter;

public final class WalkCosts {
   public final float leap;
   public final float liquidStep;
   public final float liquidTransition;
   public final float jumpHeight;
   public final float jumpVelocity;
   public final float sprintSpeed;
   public final float jumpStrength;
   public final float gravity;
   public final float stepHeight;
   public final boolean parkour;

   public final float getSprintSpeed() {
      return this.sprintSpeed;
   }

   public final boolean isParkour() {
      return this.parkour;
   }

   public final float getLiquidTransition() {
      return this.liquidTransition;
   }

   public final float getLiquidStep() {
      return this.liquidStep;
   }

   public final float getLeap() {
      return this.leap;
   }

   public final WalkCosts copy(
      float floatVal, float liquidStep, float liquidTransition, float jumpHeight, float jumpVelocity, float sprintSpeed, float jumpStrength, float gravity, float stepHeight, boolean flag
   ) {
      return new WalkCosts(floatVal, liquidStep, liquidTransition, jumpHeight, jumpVelocity, sprintSpeed, jumpStrength, gravity, stepHeight, flag);
   }

   public final float getJumpHeight() {
      return this.jumpHeight;
   }

   public WalkCosts() {
      this(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, false, 1023, null);
   }

   public WalkCosts(
      float floatVal,
      float liquidStep,
      float liquidTransition,
      float jumpHeight,
      float jumpVelocity,
      float sprintSpeed,
      float jumpStrength,
      float gravity,
      float stepHeight,
      boolean flag,
      int idx,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 1) != 0) {
         floatVal = 0.0F;
      }

      if ((idx & 2) != 0) {
         liquidStep = 0.5F;
      }

      if ((idx & 4) != 0) {
         liquidTransition = 2.0F;
      }

      if ((idx & 8) != 0) {
         jumpHeight = 1.25F;
      }

      if ((idx & 16) != 0) {
         jumpVelocity = 0.42F;
      }

      if ((idx & 32) != 0) {
         sprintSpeed = 0.0F;
      }

      if ((idx & 64) != 0) {
         jumpStrength = 0.42F;
      }

      if ((idx & 128) != 0) {
         gravity = 0.08F;
      }

      if ((idx & 256) != 0) {
         stepHeight = 0.6F;
      }

      if ((idx & 512) != 0) {
         flag = false;
      }

      this(floatVal, liquidStep, liquidTransition, jumpHeight, jumpVelocity, sprintSpeed, jumpStrength, gravity, stepHeight, flag);
   }

   public WalkCosts(float leap2, float liquidStep2, float liquidTransition2, float jumpHeight2, float jumpVelocity2, float sprintSpeed2, float jumpStrength2, float gravity2, float stepHeight2, boolean parkour2) {
      super();
      this.leap = leap2;
      this.liquidStep = liquidStep2;
      this.liquidTransition = liquidTransition2;
      this.jumpHeight = jumpHeight2;
      this.jumpVelocity = jumpVelocity2;
      this.sprintSpeed = sprintSpeed2;
      this.jumpStrength = jumpStrength2;
      this.gravity = gravity2;
      this.stepHeight = stepHeight2;
      this.parkour = parkour2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof WalkCosts)) {
         return false;
      } else {
         WalkCosts walkCosts = (WalkCosts)other;
         if (Float.compare(this.leap, walkCosts.leap) != 0) {
            return false;
         } else if (Float.compare(this.liquidStep, walkCosts.liquidStep) != 0) {
            return false;
         } else if (Float.compare(this.liquidTransition, walkCosts.liquidTransition) != 0) {
            return false;
         } else if (Float.compare(this.jumpHeight, walkCosts.jumpHeight) != 0) {
            return false;
         } else if (Float.compare(this.jumpVelocity, walkCosts.jumpVelocity) != 0) {
            return false;
         } else if (Float.compare(this.sprintSpeed, walkCosts.sprintSpeed) != 0) {
            return false;
         } else if (Float.compare(this.jumpStrength, walkCosts.jumpStrength) != 0) {
            return false;
         } else if (Float.compare(this.gravity, walkCosts.gravity) != 0) {
            return false;
         } else {
            return !(Float.compare(this.stepHeight, walkCosts.stepHeight) != 0) && (this.parkour == walkCosts.parkour);
         }
      }
   }

   @Override
   public String toString() {
      boolean parkour2 = this.parkour;
      float stepHeight2 = this.stepHeight;
      float gravity2 = this.gravity;
      float jumpStrength2 = this.jumpStrength;
      float sprintSpeed2 = this.sprintSpeed;
      float jumpVelocity2 = this.jumpVelocity;
      float jumpHeight2 = this.jumpHeight;
      float liquidTransition2 = this.liquidTransition;
      float liquidStep2 = this.liquidStep;
      float leap2 = this.leap;
      return "WalkCosts(leap="
         + leap2
         + ", liquidStep="
         + liquidStep2
         + ", liquidTransition="
         + liquidTransition2
         + ", jumpHeight="
         + jumpHeight2
         + ", jumpVelocity="
         + jumpVelocity2
         + ", sprintSpeed="
         + sprintSpeed2
         + ", jumpStrength="
         + jumpStrength2
         + ", gravity="
         + gravity2
         + ", stepHeight="
         + stepHeight2
         + ", parkour="
         + parkour2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Float.hashCode(this.leap);
      idx = idx * 31 + Float.hashCode(this.liquidStep);
      idx = idx * 31 + Float.hashCode(this.liquidTransition);
      idx = idx * 31 + Float.hashCode(this.jumpHeight);
      idx = idx * 31 + Float.hashCode(this.jumpVelocity);
      idx = idx * 31 + Float.hashCode(this.sprintSpeed);
      idx = idx * 31 + Float.hashCode(this.jumpStrength);
      idx = idx * 31 + Float.hashCode(this.gravity);
      idx = idx * 31 + Float.hashCode(this.stepHeight);
      return idx * 31 + Boolean.hashCode(this.parkour);
   }

   public final void writeCostsToBuffer(LittleEndianByteWriter littleEndianByteWriter) {
      littleEndianByteWriter.resolveFactor(this.leap)
         .resolveFactor(this.liquidStep)
         .resolveFactor(this.liquidTransition)
         .resolveFactor(this.jumpHeight)
         .resolveFactor(this.jumpVelocity)
         .resolveFactor(this.sprintSpeed);
      littleEndianByteWriter.resolveFactor(this.jumpStrength).resolveFactor(this.gravity).resolveFactor(this.stepHeight);
      littleEndianByteWriter.resolveEnabled(this.parkour);
   }

   public final float getJumpVelocity() {
      return this.jumpVelocity;
   }

   public static WalkCosts copyWithDefaults(
      WalkCosts walkCosts,
      float floatVal,
      float liquidStep,
      float liquidTransition,
      float jumpHeight,
      float jumpVelocity,
      float sprintSpeed,
      float jumpStrength,
      float gravity,
      float stepHeight,
      boolean flag,
      int idx,
      Object obj
   ) {
      if ((idx & 1) != 0) {
         floatVal = walkCosts.leap;
      }

      if ((idx & 2) != 0) {
         liquidStep = walkCosts.liquidStep;
      }

      if ((idx & 4) != 0) {
         liquidTransition = walkCosts.liquidTransition;
      }

      if ((idx & 8) != 0) {
         jumpHeight = walkCosts.jumpHeight;
      }

      if ((idx & 16) != 0) {
         jumpVelocity = walkCosts.jumpVelocity;
      }

      if ((idx & 32) != 0) {
         sprintSpeed = walkCosts.sprintSpeed;
      }

      if ((idx & 64) != 0) {
         jumpStrength = walkCosts.jumpStrength;
      }

      if ((idx & 128) != 0) {
         gravity = walkCosts.gravity;
      }

      if ((idx & 256) != 0) {
         stepHeight = walkCosts.stepHeight;
      }

      if ((idx & 512) != 0) {
         flag = walkCosts.parkour;
      }

      return walkCosts.copy(floatVal, liquidStep, liquidTransition, jumpHeight, jumpVelocity, sprintSpeed, jumpStrength, gravity, stepHeight, flag);
   }
}
