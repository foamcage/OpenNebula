package zip.nebula.client.feature.dungeonutils.leap;

import java.util.Objects;
public final class LeapPlayer {
   public final String name;
   public final String className;
   public final boolean dead;
   public final boolean self;
   public final int quadrant;
   public final int priority;

   public final int getPriority() {
      return this.priority;
   }

   public final boolean isDead() {
      return this.dead;
   }

   public final String getName() {
      return this.name;
   }

   public final String getClassName() {
      return this.className;
   }

   public LeapPlayer(String name2, String className2, boolean dead2, boolean self2, int quadrant2, int priority2) {
      this.name = name2;
      this.className = className2;
      this.dead = dead2;
      this.self = self2;
      this.quadrant = quadrant2;
      this.priority = priority2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof LeapPlayer)) {
         return false;
      } else {
         LeapPlayer leapPlayer = (LeapPlayer)other;
         if (!Objects.equals(this.name, leapPlayer.name)) {
            return false;
         } else if (!Objects.equals(this.className, leapPlayer.className)) {
            return false;
         } else if (this.dead != leapPlayer.dead) {
            return false;
         } else if (this.self != leapPlayer.self) {
            return false;
         } else {
            return !(this.quadrant != leapPlayer.quadrant) && (this.priority == leapPlayer.priority);
         }
      }
   }

   @Override
   public String toString() {
      int priority2 = this.priority;
      int quadrant2 = this.quadrant;
      boolean self2 = this.self;
      boolean dead2 = this.dead;
      String className2 = this.className;
      String name2 = this.name;
      return "LeapPlayer(name=" + name2 + ", className=" + className2 + ", dead=" + dead2 + ", self=" + self2 + ", quadrant=" + quadrant2 + ", priority=" + priority2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      idx = idx * 31 + this.className.hashCode();
      idx = idx * 31 + Boolean.hashCode(this.dead);
      idx = idx * 31 + Boolean.hashCode(this.self);
      idx = idx * 31 + Integer.hashCode(this.quadrant);
      return idx * 31 + Integer.hashCode(this.priority);
   }

   public final boolean isSelf() {
      return this.self;
   }

   public final int getQuadrant() {
      return this.quadrant;
   }
}
