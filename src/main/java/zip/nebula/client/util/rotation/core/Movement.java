package zip.nebula.client.util.rotation.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.JvmField;
public final class Movement {
   public final double duration;
   public final double amplitude;
   public final double efficiency;
   public final double peakSpeed;
   public final double peakAt;
   public final int submovements;
   public final boolean driven;
   public final Angles turn;
   public final double startPitch;
   public final double overshoot;
   public final double bow;
   public final List strokes;

   public Movement(
      double duration2,
      double amplitude2,
      double efficiency2,
      double peakSpeed2,
      double peakAt2,
      int submovements2,
      boolean driven2,
      Angles turn2,
      double startPitch2,
      double overshoot2,
      double bow2,
      List strokes2
   ) {
      this.duration = duration2;
      this.amplitude = amplitude2;
      this.efficiency = efficiency2;
      this.peakSpeed = peakSpeed2;
      this.peakAt = peakAt2;
      this.submovements = submovements2;
      this.driven = driven2;
      this.turn = turn2;
      this.startPitch = startPitch2;
      this.overshoot = overshoot2;
      this.bow = bow2;
      this.strokes = strokes2;
   }

   public final double getDuration() {
      return this.duration;
   }

   public final double getAmplitude() {
      return this.amplitude;
   }

   public final double getEfficiency() {
      return this.efficiency;
   }

   public final double getPeakSpeed() {
      return this.peakSpeed;
   }

   public final double getPeakAt() {
      return this.peakAt;
   }

   public final int getSubmovements() {
      return this.submovements;
   }

   public final boolean isDriven() {
      return this.driven;
   }

   public final Angles getTurn() {
      return this.turn;
   }

   public final double getStartPitch() {
      return this.startPitch;
   }

   public final double getOvershoot() {
      return this.overshoot;
   }

   public final double getBow() {
      return this.bow;
   }

   public final List getStrokes() {
      return this.strokes;
   }

   @Override
   public String toString() {
      List strokes2 = this.strokes;
      double bow2 = this.bow;
      double overshoot2 = this.overshoot;
      double startPitch2 = this.startPitch;
      Angles turn2 = this.turn;
      boolean driven2 = this.driven;
      int submovements2 = this.submovements;
      double peakAt2 = this.peakAt;
      double peakSpeed2 = this.peakSpeed;
      double efficiency2 = this.efficiency;
      double amplitude2 = this.amplitude;
      double duration2 = this.duration;
      return "Movement(duration="
         + duration2
         + ", amplitude="
         + amplitude2
         + ", efficiency="
         + efficiency2
         + ", peakSpeed="
         + peakSpeed2
         + ", peakAt="
         + peakAt2
         + ", submovements="
         + submovements2
         + ", driven="
         + driven2
         + ", turn="
         + turn2
         + ", startPitch="
         + startPitch2
         + ", overshoot="
         + overshoot2
         + ", bow="
         + bow2
         + ", strokes="
         + strokes2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.duration);
      idx = idx * 31 + Double.hashCode(this.amplitude);
      idx = idx * 31 + Double.hashCode(this.efficiency);
      idx = idx * 31 + Double.hashCode(this.peakSpeed);
      idx = idx * 31 + Double.hashCode(this.peakAt);
      idx = idx * 31 + Integer.hashCode(this.submovements);
      idx = idx * 31 + Boolean.hashCode(this.driven);
      idx = idx * 31 + this.turn.hashCode();
      idx = idx * 31 + Double.hashCode(this.startPitch);
      idx = idx * 31 + Double.hashCode(this.overshoot);
      idx = idx * 31 + Double.hashCode(this.bow);
      return idx * 31 + this.strokes.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof Movement)) {
         return false;
      } else {
         Movement movement = (Movement)other;
         if (Double.compare(this.duration, movement.duration) != 0) {
            return false;
         } else if (Double.compare(this.amplitude, movement.amplitude) != 0) {
            return false;
         } else if (Double.compare(this.efficiency, movement.efficiency) != 0) {
            return false;
         } else if (Double.compare(this.peakSpeed, movement.peakSpeed) != 0) {
            return false;
         } else if (Double.compare(this.peakAt, movement.peakAt) != 0) {
            return false;
         } else if (this.submovements != movement.submovements) {
            return false;
         } else if (this.driven != movement.driven) {
            return false;
         } else if (!Objects.equals(this.turn, movement.turn)) {
            return false;
         } else if (Double.compare(this.startPitch, movement.startPitch) != 0) {
            return false;
         } else if (Double.compare(this.overshoot, movement.overshoot) != 0) {
            return false;
         } else {
            return !(Double.compare(this.bow, movement.bow) != 0) && (Objects.equals(this.strokes, movement.strokes));
         }
      }
   }
}
