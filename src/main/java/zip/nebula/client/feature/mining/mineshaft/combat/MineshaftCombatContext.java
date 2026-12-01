package zip.nebula.client.feature.mining.mineshaft.combat;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
public interface MineshaftCombatContext {
   public static final class Failed implements MineshaftCombatContext {
      public final String reason;

      public Failed(String reason2) {
         this.reason = reason2;
      }

      public final String getReason() {
         return this.reason;
      }

      @Override
      public String toString() {
         return "Failed(reason=" + this.reason + ")";
      }

      @Override
      public int hashCode() {
         return this.reason.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MineshaftCombatContext.Failed)) {
            return false;
         } else {
            MineshaftCombatContext.Failed failed = (MineshaftCombatContext.Failed)other;
            return Objects.equals(this.reason, failed.reason);
         }
      }
   }

   public static final class AwayFail implements MineshaftCombatContext {
      public final String reason;
      public final boolean unreachable;

      public AwayFail(String reason2, boolean unreachable2) {
         this.reason = reason2;
         this.unreachable = unreachable2;
      }

      public final String getReason() {
         return this.reason;
      }

      public final boolean isUnreachable() {
         return this.unreachable;
      }

      @Override
      public String toString() {
         return "AwayFail(reason=" + this.reason + ", unreachable=" + this.unreachable + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.reason.hashCode();
         return idx * 31 + Boolean.hashCode(this.unreachable);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MineshaftCombatContext.AwayFail)) {
            return false;
         } else {
            MineshaftCombatContext.AwayFail awayFail = (MineshaftCombatContext.AwayFail)other;
            return (Objects.equals(this.reason, awayFail.reason)) && (this.unreachable == awayFail.unreachable);
         }
      }
   }

   public static final class KilledSpec implements MineshaftCombatContext {
      public static final MineshaftCombatContext.KilledSpec INSTANCE = new MineshaftCombatContext.KilledSpec();

      @Override
      public String toString() {
         return "Killed";
      }

      @Override
      public int hashCode() {
         return 1847713978;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof MineshaftCombatContext.KilledSpec);
      }
   }

   public static final class NoDrill implements MineshaftCombatContext {
      public final String why;

      public NoDrill(String why2) {
         this.why = why2;
      }

      public final String getWhy() {
         return this.why;
      }

      @Override
      public String toString() {
         return "NoDrill(why=" + this.why + ")";
      }

      @Override
      public int hashCode() {
         return this.why.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MineshaftCombatContext.NoDrill)) {
            return false;
         } else {
            MineshaftCombatContext.NoDrill noDrill = (MineshaftCombatContext.NoDrill)other;
            return Objects.equals(this.why, noDrill.why);
         }
      }
   }

   public static final class RunningSpec implements MineshaftCombatContext {
      public static final MineshaftCombatContext.RunningSpec INSTANCE = new MineshaftCombatContext.RunningSpec();

      @Override
      public String toString() {
         return "Running";
      }

      @Override
      public int hashCode() {
         return -587389662;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof MineshaftCombatContext.RunningSpec);
      }
   }

   public static final class WrongToolSpec implements MineshaftCombatContext {
      public static final MineshaftCombatContext.WrongToolSpec INSTANCE = new MineshaftCombatContext.WrongToolSpec();

      @Override
      public String toString() {
         return "WrongTool";
      }

      @Override
      public int hashCode() {
         return 1958309768;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof MineshaftCombatContext.WrongToolSpec);
      }
   }
}
