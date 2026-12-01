package zip.nebula.client.feature.dungeonsolvers.terminal;

import java.util.Objects;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
public enum FloorSevenTerminalType {
   PANES("Panes"),
   NUMBERS("Numbers"),
   STARTS_WITH("Starts With"),
   COLORS("Colors"),
   RUBIX("Rubix"),
   MELODY("Melody");

   public static final FloorSevenTerminalType.CompanionHandler Companion = new FloorSevenTerminalType.CompanionHandler(null);
   public final String label;
   public static final Regex WHAT_STARTS_PATTERN = new Regex("What starts with: ['\"][A-Za-z]['\"]\\?");
   public static final Regex SELECT_ALL_PATTERN = new Regex("Select all the [A-Z ]+ items!", RegexOption.IGNORE_CASE);
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public final String getLabel() {
      return this.label;
   }



   public static EnumEntries getEntries() {
      return ENTRIES;
   }


   private FloorSevenTerminalType(String label2) {
      this.label = label2;
   }

   static {
   }

   public static final Regex getSELECT_ALL_PATTERN() {
      return SELECT_ALL_PATTERN;
   }

   public static final Regex getWHAT_STARTS_PATTERN() {
      return WHAT_STARTS_PATTERN;
   }


   public static final class CompanionHandler {
      public CompanionHandler() {
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public final FloorSevenTerminalType computeFloorSevenTerminalType(String str) {
         return Objects.equals(str, "Correct all the panes!")
            ? FloorSevenTerminalType.PANES
            : (
               Objects.equals(str, "Click in order!")
                  ? FloorSevenTerminalType.NUMBERS
                  : (
                     FloorSevenTerminalType.getWHAT_STARTS_PATTERN().matches(str)
                        ? FloorSevenTerminalType.STARTS_WITH
                        : (
                           FloorSevenTerminalType.getSELECT_ALL_PATTERN().matches(str)
                              ? FloorSevenTerminalType.COLORS
                              : (
                                 Objects.equals(str, "Change all to same color!")
                                    ? FloorSevenTerminalType.RUBIX
                                    : (Objects.equals(str, "Click the button on time!") ? FloorSevenTerminalType.MELODY : null)
                              )
                        )
                  )
            );
      }
   }
}
