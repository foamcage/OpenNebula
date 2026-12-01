package zip.nebula.client.feature.dungeonsolvers.terminal;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.feature.misc.duel.MelodyState;
public final class TerminalSolution {
   public final boolean valid;
   public final Map clicks;
   public final List boardSlots;
   public final String target;
   public final MelodyState melody;

   public final MelodyState getMelody() {
      return this.melody;
   }

   public final List getBoardSlots() {
      return this.boardSlots;
   }

   public final boolean isSolved() {
      return this.valid && this.melody == null && this.clicks.isEmpty();
   }

   public final Map getClicks() {
      return this.clicks;
   }

   public TerminalSolution(boolean valid2, Map clicks2, List boardSlots2, String target2, MelodyState melody2) {
      this.valid = valid2;
      this.clicks = clicks2;
      this.boardSlots = boardSlots2;
      this.target = target2;
      this.melody = melody2;
   }

   public TerminalSolution(boolean flag, Map map, List list, String str, MelodyState melodyState, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         map = MapsKt.emptyMap();
      }

      if ((idx & 4) != 0) {
         list = CollectionsKt.emptyList();
      }

      if ((idx & 8) != 0) {
         str = null;
      }

      if ((idx & 16) != 0) {
         melodyState = null;
      }

      this(flag, map, list, str, melodyState);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TerminalSolution)) {
         return false;
      } else {
         TerminalSolution terminalSolution = (TerminalSolution)other;
         if (this.valid != terminalSolution.valid) {
            return false;
         } else if (!Objects.equals(this.clicks, terminalSolution.clicks)) {
            return false;
         } else if (!Objects.equals(this.boardSlots, terminalSolution.boardSlots)) {
            return false;
         } else {
            return (Objects.equals(this.target, terminalSolution.target)) && (Objects.equals(this.melody, terminalSolution.melody));
         }
      }
   }

   @Override
   public String toString() {
      MelodyState melody2 = this.melody;
      String target2 = this.target;
      List boardSlots2 = this.boardSlots;
      Map clicks2 = this.clicks;
      boolean valid2 = this.valid;
      return "TerminalSolution(valid=" + valid2 + ", clicks=" + clicks2 + ", boardSlots=" + boardSlots2 + ", target=" + target2 + ", melody=" + melody2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Boolean.hashCode(this.valid);
      idx = idx * 31 + this.clicks.hashCode();
      idx = idx * 31 + this.boardSlots.hashCode();
      idx = idx * 31 + (this.target == null ? 0 : this.target.hashCode());
      return idx * 31 + (this.melody == null ? 0 : this.melody.hashCode());
   }

   public final String getTarget() {
      return this.target;
   }

   public final boolean isValid() {
      return this.valid;
   }

   public TerminalSolution(boolean flag) {
      this(flag, (java.util.Map) null, (java.util.List) null, (String) null, (MelodyState) null, 30, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public TerminalSolution(boolean flag, java.util.List list) {
      this(flag, (java.util.Map) null, list, (String) null, (MelodyState) null, 26, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public TerminalSolution(boolean flag, java.util.Map map, java.util.List list, MelodyState melodyState) {
      this(flag, map, list, (String) null, melodyState, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
