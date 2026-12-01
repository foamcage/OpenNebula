package zip.nebula.client.feature.mining.mineshaft.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.Vec3;
public interface MineshaftMovementCommand {
   public static final class Done implements MineshaftMovementCommand {
      public static final MineshaftMovementCommand.Done INSTANCE = new MineshaftMovementCommand.Done();

      @Override
      public String toString() {
         return "Done";
      }

      @Override
      public int hashCode() {
         return -264881365;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof MineshaftMovementCommand.Done);
      }
   }

   public static final class Failed implements MineshaftMovementCommand {
      public final String why;
      public final boolean blocked;

      public Failed(String why2, boolean blocked2) {
         this.why = why2;
         this.blocked = blocked2;
      }

      public Failed(String str, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 2) != 0) {
            flag = false;
         }

         this(str, flag);
      }

      public final String getWhy() {
         return this.why;
      }

      public final boolean isBlocked() {
         return this.blocked;
      }

      @Override
      public String toString() {
         return "Failed(why=" + this.why + ", blocked=" + this.blocked + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.why.hashCode();
         return idx * 31 + Boolean.hashCode(this.blocked);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MineshaftMovementCommand.Failed)) {
            return false;
         } else {
            MineshaftMovementCommand.Failed failed = (MineshaftMovementCommand.Failed)other;
            return (Objects.equals(this.why, failed.why)) && (this.blocked == failed.blocked);
         }
      }
   
      public Failed(String str) {
         this(str, false, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class Walk implements MineshaftMovementCommand {
      public final Vec3 feet;
      public final Vec3 look;

      public Walk(Vec3 feet2, Vec3 look2) {
         this.feet = feet2;
         this.look = look2;
      }

      public final Vec3 getFeet() {
         return this.feet;
      }

      public final Vec3 getLook() {
         return this.look;
      }

      @Override
      public String toString() {
         return "Walk(feet=" + this.feet + ", look=" + this.look + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.feet.hashCode();
         return idx * 31 + this.look.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MineshaftMovementCommand.Walk)) {
            return false;
         } else {
            MineshaftMovementCommand.Walk walk = (MineshaftMovementCommand.Walk)other;
            return (Objects.equals(this.feet, walk.feet)) && (Objects.equals(this.look, walk.look));
         }
      }
   }

   public static final class Off implements MineshaftMovementCommand {
      public static final MineshaftMovementCommand.Off INSTANCE = new MineshaftMovementCommand.Off();

      @Override
      public String toString() {
         return "Off";
      }

      @Override
      public int hashCode() {
         return 1515486374;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof MineshaftMovementCommand.Off);
      }
   }

   public static final class Hold implements MineshaftMovementCommand {
      public static final MineshaftMovementCommand.Hold INSTANCE = new MineshaftMovementCommand.Hold();

      @Override
      public String toString() {
         return "Hold";
      }

      @Override
      public int hashCode() {
         return -264762264;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof MineshaftMovementCommand.Hold);
      }
   }
}
