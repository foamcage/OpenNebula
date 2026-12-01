package zip.nebula.client.network.irc;

import java.util.Iterator;
import java.util.Locale;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
public enum IrcMinigameType {
   TIC_TAC_TOE("tictactoe", "Tic-tac-toe", 3, 3, 3),
   CONNECT_FOUR("connect4", "Connect Four", 7, 6, 4),
   GOMOKU("gomoku", "Gomoku", 15, 15, 5),
   DOTS_AND_BOXES("dotsandboxes", "Dots and Boxes", 5, 5, 0),
   REVERSI("reversi", "Reversi", 8, 8, 0),
   HEX("hex", "Hex", 9, 9, 0);

   public static final IrcMinigameType.CompanionHandler Companion = new IrcMinigameType.CompanionHandler(null);
   public final String label;
   public final String labelPrimary;
   public final int count;
   public final int countPrimary;
   public final int countSecondary;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


   public final int getCount() {
      return this.count;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

   public final String getLabel() {
      return switch (this) {
         case CONNECT_FOUR -> "Drop a piece into a column. Connect four.";
         case DOTS_AND_BOXES -> "Click an edge. Complete a box to score and play again.";
         case TIC_TAC_TOE -> "Place three in a row.";
         case GOMOKU -> "Connect five or more stones in a row.";
         case REVERSI -> "Bracket opposing discs to flip them. No legal move: automatic pass.";
         case HEX -> "Purple connects top to bottom; gold connects left to right. No swap rule.";
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public final String getLabelPrimary() {
      return this.labelPrimary;
   }

   public final int getCountPrimary() {
      return this.countPrimary;
   }

   private IrcMinigameType(String label2, String labelPrimary2, int count2, int countPrimary2, int countSecondary2) {
      this.label = label2;
      this.labelPrimary = labelPrimary2;
      this.count = count2;
      this.countPrimary = countPrimary2;
      this.countSecondary = countSecondary2;
   }

   public final String getLabelAlt() {
      return this.label;
   }

   public final int getCountAlt() {
      return switch (this) {
         case CONNECT_FOUR -> this.count;
         case DOTS_AND_BOXES -> this.count * (this.countPrimary + 1) + (this.count + 1) * this.countPrimary;
         default -> this.count * this.countPrimary;
      };
   }

   public final int getCountSecondary() {
      return this.countSecondary;
   }

   

   public static final class CompanionHandler {
      public CompanionHandler() {
      }

      public final IrcMinigameType resolveDots(String str) {
         String text = str.toLowerCase(Locale.ROOT);
         if (Objects.equals(text, "dots")) {
            return IrcMinigameType.DOTS_AND_BOXES;
         } else if (Objects.equals(text, "othello")) {
            return IrcMinigameType.REVERSI;
         } else {
            Iterable entries = IrcMinigameType.getEntries();
            Iterator it = entries.iterator();

            Object obj;
            obj = null;
            while (it.hasNext()) {
                  Object item = it.next();
                  IrcMinigameType ircMinigameType = (IrcMinigameType)item;
                  if (!Objects.equals(ircMinigameType.getLabelAlt(), text)) {
                     continue;
                  }

                  obj = item;
                  break;
               }

            return (IrcMinigameType)obj;
         }
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
