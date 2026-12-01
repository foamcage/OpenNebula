package zip.nebula.client.util.rotation.human;

import kotlin.jvm.internal.DefaultConstructorMarker;

public final class HandProfile {
   public static final HandProfile.Companion COMPANION = new HandProfile.Companion(null);
   public final double fittsA;
   public final double fittsB;
   public final double sigmaMin;
   public final double sigmaMax;
   public final double overshootChance;
   public final double overshootReach;
   public final double endpointSpread;
   public final double directionError;
   public final double acceptFraction;
   public final double visibleCorrection;
   public final double reactionTime;
   public final double correctionLatency;
   public final double motorNoise;
   public final double lateralNoise;
   public final double twitchChance;
   public final double curvature;
   public final double handedness;
   public final double followFrequency;
   public final double holdRate;
   public static final HandProfile INSTANCE = HandTraits.resolveMotorProfile(HandTraits.COMPANION.getHandTraits(), null, 1, null);

   public final double getCorrectionLatency() {
      return this.correctionLatency;
   }

   public final double getTwitchChance() {
      return this.twitchChance;
   }

   public final double getHandedness() {
      return this.handedness;
   }

   public final double getOvershootChance() {
      return this.overshootChance;
   }

   public final double getSigmaMin() {
      return this.sigmaMin;
   }

   public final double getFittsB() {
      return this.fittsB;
   }

   public final double getDirectionError() {
      return this.directionError;
   }

   public HandProfile(
      double fittsA2,
      double fittsB2,
      double sigmaMin2,
      double sigmaMax2,
      double overshootChance2,
      double overshootReach2,
      double endpointSpread2,
      double directionError2,
      double acceptFraction2,
      double visibleCorrection2,
      double reactionTime2,
      double correctionLatency2,
      double motorNoise2,
      double lateralNoise2,
      double twitchChance2,
      double curvature2,
      double handedness2,
      double followFrequency2,
      double holdRate2
   ) {
      this.fittsA = fittsA2;
      this.fittsB = fittsB2;
      this.sigmaMin = sigmaMin2;
      this.sigmaMax = sigmaMax2;
      this.overshootChance = overshootChance2;
      this.overshootReach = overshootReach2;
      this.endpointSpread = endpointSpread2;
      this.directionError = directionError2;
      this.acceptFraction = acceptFraction2;
      this.visibleCorrection = visibleCorrection2;
      this.reactionTime = reactionTime2;
      this.correctionLatency = correctionLatency2;
      this.motorNoise = motorNoise2;
      this.lateralNoise = lateralNoise2;
      this.twitchChance = twitchChance2;
      this.curvature = curvature2;
      this.handedness = handedness2;
      this.followFrequency = followFrequency2;
      this.holdRate = holdRate2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HandProfile)) {
         return false;
      } else {
         HandProfile handProfile = (HandProfile)other;
         if (Double.compare(this.fittsA, handProfile.fittsA) != 0) {
            return false;
         } else if (Double.compare(this.fittsB, handProfile.fittsB) != 0) {
            return false;
         } else if (Double.compare(this.sigmaMin, handProfile.sigmaMin) != 0) {
            return false;
         } else if (Double.compare(this.sigmaMax, handProfile.sigmaMax) != 0) {
            return false;
         } else if (Double.compare(this.overshootChance, handProfile.overshootChance) != 0) {
            return false;
         } else if (Double.compare(this.overshootReach, handProfile.overshootReach) != 0) {
            return false;
         } else if (Double.compare(this.endpointSpread, handProfile.endpointSpread) != 0) {
            return false;
         } else if (Double.compare(this.directionError, handProfile.directionError) != 0) {
            return false;
         } else if (Double.compare(this.acceptFraction, handProfile.acceptFraction) != 0) {
            return false;
         } else if (Double.compare(this.visibleCorrection, handProfile.visibleCorrection) != 0) {
            return false;
         } else if (Double.compare(this.reactionTime, handProfile.reactionTime) != 0) {
            return false;
         } else if (Double.compare(this.correctionLatency, handProfile.correctionLatency) != 0) {
            return false;
         } else if (Double.compare(this.motorNoise, handProfile.motorNoise) != 0) {
            return false;
         } else if (Double.compare(this.lateralNoise, handProfile.lateralNoise) != 0) {
            return false;
         } else if (Double.compare(this.twitchChance, handProfile.twitchChance) != 0) {
            return false;
         } else if (Double.compare(this.curvature, handProfile.curvature) != 0) {
            return false;
         } else if (Double.compare(this.handedness, handProfile.handedness) != 0) {
            return false;
         } else {
            return !(Double.compare(this.followFrequency, handProfile.followFrequency) != 0) && (Double.compare(this.holdRate, handProfile.holdRate) == 0);
         }
      }
   }

   @Override
   public String toString() {
      double holdRate2 = this.holdRate;
      double followFrequency2 = this.followFrequency;
      double handedness2 = this.handedness;
      double curvature2 = this.curvature;
      double twitchChance2 = this.twitchChance;
      double lateralNoise2 = this.lateralNoise;
      double motorNoise2 = this.motorNoise;
      double correctionLatency2 = this.correctionLatency;
      double reactionTime2 = this.reactionTime;
      double visibleCorrection2 = this.visibleCorrection;
      double acceptFraction2 = this.acceptFraction;
      double directionError2 = this.directionError;
      double endpointSpread2 = this.endpointSpread;
      double overshootReach2 = this.overshootReach;
      double overshootChance2 = this.overshootChance;
      double sigmaMax2 = this.sigmaMax;
      double sigmaMin2 = this.sigmaMin;
      double fittsB2 = this.fittsB;
      double fittsA2 = this.fittsA;
      return "HandProfile(fittsA="
         + fittsA2
         + ", fittsB="
         + fittsB2
         + ", sigmaMin="
         + sigmaMin2
         + ", sigmaMax="
         + sigmaMax2
         + ", overshootChance="
         + overshootChance2
         + ", overshootReach="
         + overshootReach2
         + ", endpointSpread="
         + endpointSpread2
         + ", directionError="
         + directionError2
         + ", acceptFraction="
         + acceptFraction2
         + ", visibleCorrection="
         + visibleCorrection2
         + ", reactionTime="
         + reactionTime2
         + ", correctionLatency="
         + correctionLatency2
         + ", motorNoise="
         + motorNoise2
         + ", lateralNoise="
         + lateralNoise2
         + ", twitchChance="
         + twitchChance2
         + ", curvature="
         + curvature2
         + ", handedness="
         + handedness2
         + ", followFrequency="
         + followFrequency2
         + ", holdRate="
         + holdRate2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.fittsA);
      idx = idx * 31 + Double.hashCode(this.fittsB);
      idx = idx * 31 + Double.hashCode(this.sigmaMin);
      idx = idx * 31 + Double.hashCode(this.sigmaMax);
      idx = idx * 31 + Double.hashCode(this.overshootChance);
      idx = idx * 31 + Double.hashCode(this.overshootReach);
      idx = idx * 31 + Double.hashCode(this.endpointSpread);
      idx = idx * 31 + Double.hashCode(this.directionError);
      idx = idx * 31 + Double.hashCode(this.acceptFraction);
      idx = idx * 31 + Double.hashCode(this.visibleCorrection);
      idx = idx * 31 + Double.hashCode(this.reactionTime);
      idx = idx * 31 + Double.hashCode(this.correctionLatency);
      idx = idx * 31 + Double.hashCode(this.motorNoise);
      idx = idx * 31 + Double.hashCode(this.lateralNoise);
      idx = idx * 31 + Double.hashCode(this.twitchChance);
      idx = idx * 31 + Double.hashCode(this.curvature);
      idx = idx * 31 + Double.hashCode(this.handedness);
      idx = idx * 31 + Double.hashCode(this.followFrequency);
      return idx * 31 + Double.hashCode(this.holdRate);
   }

   public final double getFollowFrequency() {
      return this.followFrequency;
   }

   public static final HandProfile getINSTANCE() {
      return INSTANCE;
   }

   public final double getAcceptFraction() {
      return this.acceptFraction;
   }

   public final double getMotorNoise() {
      return this.motorNoise;
   }

   public final double getVisibleCorrection() {
      return this.visibleCorrection;
   }

   public final double getOvershootReach() {
      return this.overshootReach;
   }

   public final double getEndpointSpread() {
      return this.endpointSpread;
   }

   public final double getLateralNoise() {
      return this.lateralNoise;
   }

   public final double getCurvature() {
      return this.curvature;
   }

   public final double getReactionTime() {
      return this.reactionTime;
   }

   public final double getSigmaMax() {
      return this.sigmaMax;
   }

   public final double getHoldRate() {
      return this.holdRate;
   }

   public final double getFittsA() {
      return this.fittsA;
   }

   public static final class Companion {
      public final HandProfile getDefaultProfile() {
         return HandProfile.getINSTANCE();
      }

      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
