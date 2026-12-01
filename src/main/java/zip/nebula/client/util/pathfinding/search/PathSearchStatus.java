package zip.nebula.client.util.pathfinding.search;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.core.NebulaRuntime;

public enum PathSearchStatus {
   FOUND("found", false, 2, null),
   EXHAUSTED("unreachable", false, 2, null),
   BUDGET("out of time", false, 2, null),
   CANCELLED("cancelled", false, 2, null),
   UNPROVEN("gave up without proof", false, 2, null),
   NOT_READY("the pathfinder has no world yet", true),
   UNKNOWN("an answer this client can't read", true);

   public static final PathSearchStatus.CompanionHandler Companion = new PathSearchStatus.CompanionHandler(null);
   public final String label;
   public final boolean enabled;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private PathSearchStatus(String label2, boolean enabled2) {
      this.label = label2;
      this.enabled = enabled2;
   }

   PathSearchStatus(String str, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      this(str, flag);
   }

   public final String getLabel() {
      return this.label;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }


   public static final class CompanionHandler {
      public CompanionHandler() {
      }

      public final PathSearchStatus computePathSearchStatus(int idx) {
         return switch (idx) {
            case 0 -> PathSearchStatus.FOUND;
            case 1 -> PathSearchStatus.EXHAUSTED;
            case 2 -> PathSearchStatus.BUDGET;
            case 3 -> PathSearchStatus.CANCELLED;
            case 4 -> PathSearchStatus.UNPROVEN;
            default -> {
               NebulaRuntime.resetText("Hyperlane answered the unknown stop code " + idx, null);
               yield PathSearchStatus.UNKNOWN;
            }
         };
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
