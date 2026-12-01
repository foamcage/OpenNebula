package zip.nebula.client.util.pathfinding.walk;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.engine.PathBinaryReader;
public final class ParkourJump {
   public static final ParkourJump.Companion COMPANION = new ParkourJump.Companion(null);
   public final int landing;
   public final Vec3 takeoff;
   public final Vec3 landingFeet;
   public final float yaw;
   public final float runway;
   public final float speed;
   public final int hold;
   public final int lift;
   public final int airTicks;
   public final float margin;
   public final boolean tight;
   public final boolean narrow;
   public final boolean stops;
   public final boolean lava;
   public final float drop;
   public final int turnAt;
   public final float turn;
   public final int hops;
   @JvmField
   public static final int STABLE_MASK = 8;

   public ParkourJump(
      int landing2,
      Vec3 takeoff2,
      Vec3 landingFeet2,
      float yaw2,
      float runway2,
      float speed2,
      int hold2,
      int lift2,
      int airTicks2,
      float margin2,
      boolean tight2,
      boolean narrow2,
      boolean stops2,
      boolean lava2,
      float drop2,
      int turnAt2,
      float turn2,
      int hops2
   ) {
      this.landing = landing2;
      this.takeoff = takeoff2;
      this.landingFeet = landingFeet2;
      this.yaw = yaw2;
      this.runway = runway2;
      this.speed = speed2;
      this.hold = hold2;
      this.lift = lift2;
      this.airTicks = airTicks2;
      this.margin = margin2;
      this.tight = tight2;
      this.narrow = narrow2;
      this.stops = stops2;
      this.lava = lava2;
      this.drop = drop2;
      this.turnAt = turnAt2;
      this.turn = turn2;
      this.hops = hops2;
   }

   public final int getLanding() {
      return this.landing;
   }

   public final Vec3 getTakeoff() {
      return this.takeoff;
   }

   public final Vec3 getLandingFeet() {
      return this.landingFeet;
   }

   public final float getYaw() {
      return this.yaw;
   }

   public final float getRunway() {
      return this.runway;
   }

   public final float getSpeed() {
      return this.speed;
   }

   public final int getHold() {
      return this.hold;
   }

   public final int getLift() {
      return this.lift;
   }

   public final int getAirTicks() {
      return this.airTicks;
   }

   public final float getMargin() {
      return this.margin;
   }

   public final boolean isTight() {
      return this.tight;
   }

   public final boolean isNarrow() {
      return this.narrow;
   }

   public final boolean isStops() {
      return this.stops;
   }

   public final int getTurnAt() {
      return this.turnAt;
   }

   public final float getTurn() {
      return this.turn;
   }

   public final int getHops() {
      return this.hops;
   }

   @Override
   public String toString() {
      int hops2 = this.hops;
      float turn2 = this.turn;
      int turnAt2 = this.turnAt;
      float drop2 = this.drop;
      boolean lava2 = this.lava;
      boolean stops2 = this.stops;
      boolean narrow2 = this.narrow;
      boolean tight2 = this.tight;
      float margin2 = this.margin;
      int airTicks2 = this.airTicks;
      int lift2 = this.lift;
      int hold2 = this.hold;
      float speed2 = this.speed;
      float runway2 = this.runway;
      float yaw2 = this.yaw;
      Vec3 landingFeet2 = this.landingFeet;
      Vec3 takeoff2 = this.takeoff;
      int landing2 = this.landing;
      return "ParkourJump(landing="
         + landing2
         + ", takeoff="
         + takeoff2
         + ", landingFeet="
         + landingFeet2
         + ", yaw="
         + yaw2
         + ", runway="
         + runway2
         + ", speed="
         + speed2
         + ", hold="
         + hold2
         + ", lift="
         + lift2
         + ", airTicks="
         + airTicks2
         + ", margin="
         + margin2
         + ", tight="
         + tight2
         + ", narrow="
         + narrow2
         + ", stops="
         + stops2
         + ", lava="
         + lava2
         + ", drop="
         + drop2
         + ", turnAt="
         + turnAt2
         + ", turn="
         + turn2
         + ", hops="
         + hops2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.landing);
      idx = idx * 31 + this.takeoff.hashCode();
      idx = idx * 31 + this.landingFeet.hashCode();
      idx = idx * 31 + Float.hashCode(this.yaw);
      idx = idx * 31 + Float.hashCode(this.runway);
      idx = idx * 31 + Float.hashCode(this.speed);
      idx = idx * 31 + Integer.hashCode(this.hold);
      idx = idx * 31 + Integer.hashCode(this.lift);
      idx = idx * 31 + Integer.hashCode(this.airTicks);
      idx = idx * 31 + Float.hashCode(this.margin);
      idx = idx * 31 + Boolean.hashCode(this.tight);
      idx = idx * 31 + Boolean.hashCode(this.narrow);
      idx = idx * 31 + Boolean.hashCode(this.stops);
      idx = idx * 31 + Boolean.hashCode(this.lava);
      idx = idx * 31 + Float.hashCode(this.drop);
      idx = idx * 31 + Integer.hashCode(this.turnAt);
      idx = idx * 31 + Float.hashCode(this.turn);
      return idx * 31 + Integer.hashCode(this.hops);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ParkourJump)) {
         return false;
      } else {
         ParkourJump parkourJump = (ParkourJump)other;
         if (this.landing != parkourJump.landing) {
            return false;
         } else if (!Objects.equals(this.takeoff, parkourJump.takeoff)) {
            return false;
         } else if (!Objects.equals(this.landingFeet, parkourJump.landingFeet)) {
            return false;
         } else if (Float.compare(this.yaw, parkourJump.yaw) != 0) {
            return false;
         } else if (Float.compare(this.runway, parkourJump.runway) != 0) {
            return false;
         } else if (Float.compare(this.speed, parkourJump.speed) != 0) {
            return false;
         } else if (this.hold != parkourJump.hold) {
            return false;
         } else if (this.lift != parkourJump.lift) {
            return false;
         } else if (this.airTicks != parkourJump.airTicks) {
            return false;
         } else if (Float.compare(this.margin, parkourJump.margin) != 0) {
            return false;
         } else if (this.tight != parkourJump.tight) {
            return false;
         } else if (this.narrow != parkourJump.narrow) {
            return false;
         } else if (this.stops != parkourJump.stops) {
            return false;
         } else if (this.lava != parkourJump.lava) {
            return false;
         } else if (Float.compare(this.drop, parkourJump.drop) != 0) {
            return false;
         } else if (this.turnAt != parkourJump.turnAt) {
            return false;
         } else {
            return !(Float.compare(this.turn, parkourJump.turn) != 0) && (this.hops == parkourJump.hops);
         }
      }
   }

   public static final class Companion {
      public Companion() {
      }

      public final List readList(PathBinaryReader pathBinaryReader) {
         int binaryReaderFast = pathBinaryReader.getBinaryReaderFast();
         ArrayList list = new ArrayList(binaryReaderFast);

         for (int i = 0; i < binaryReaderFast; i++) {
            int binaryReaderNow = pathBinaryReader.getBinaryReaderNow();
            Vec3 position = pathBinaryReader.getPosition();
            Vec3 position2 = pathBinaryReader.getPosition();
            float binaryReader = pathBinaryReader.getBinaryReader();
            float binaryReader2 = pathBinaryReader.getBinaryReader();
            float binaryReader3 = pathBinaryReader.getBinaryReader();
            int binaryReaderFast2 = pathBinaryReader.getBinaryReaderFast();
            int idx = binaryReaderFast2 == 65535 ? Integer.MAX_VALUE : binaryReaderFast2;
            int binaryReaderFast3 = pathBinaryReader.getBinaryReaderFast();
            binaryReaderFast2 = pathBinaryReader.getBinaryReaderFast();
            float binaryReader4 = pathBinaryReader.getBinaryReader();
            int binaryReaderSafe = pathBinaryReader.getBinaryReaderSafe();
            float binaryReader5 = pathBinaryReader.getBinaryReader();
            int index = 0;
            float amount = binaryReader5 < 0.0F ? Float.POSITIVE_INFINITY : binaryReader5;
            index = pathBinaryReader.getBinaryReaderFast();
            int index2 = index == 65535 ? -1 : index;
            binaryReader5 = pathBinaryReader.getBinaryReader();
            index = pathBinaryReader.getBinaryReaderSafe();
            list.add(
               new ParkourJump(
                  binaryReaderNow,
                  position,
                  position2,
                  binaryReader,
                  binaryReader2,
                  binaryReader3,
                  idx,
                  binaryReaderFast3,
                  binaryReaderFast2,
                  binaryReader4,
                  (binaryReaderSafe & 1) != 0,
                  (binaryReaderSafe & 8) != 0,
                  (binaryReaderSafe & 2) != 0,
                  (binaryReaderSafe & 4) != 0,
                  amount,
                  index2,
                  binaryReader5,
                  index
               )
            );
         }

         return list;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
