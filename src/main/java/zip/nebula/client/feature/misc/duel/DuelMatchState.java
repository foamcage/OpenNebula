package zip.nebula.client.feature.misc.duel;

import androidx.compose.runtime.internal.StabilityInferred;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.text.Charsets;
import zip.nebula.client.network.irc.BoardGame;
import zip.nebula.client.network.irc.IrcMinigameType;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
public final class DuelMatchState {
   public final IrcMinigameType tICTACTOE;
   public final BoardGame clientClass;
   public final List items;
   public String text;
   @JvmField
   public static final int COUNT = 8;

   public DuelMatchState(IrcMinigameType tICTACTOE2, List list) {
      this.tICTACTOE = tICTACTOE2;

      this.clientClass = switch (this.tICTACTOE) {
         case DOTS_AND_BOXES -> (BoardGame)(new DuelMatchState.DotsAndBoxesBoard(this.tICTACTOE));
         case REVERSI -> (BoardGame)(new DuelMatchState.ReversiBoard(this.tICTACTOE));
         case HEX -> (BoardGame)(new DuelMatchState.HexBoard(this.tICTACTOE));
         default -> (BoardGame)(new DuelMatchState.ConnectFourBoard(this.tICTACTOE));
      };
      this.items = new ArrayList();
      Iterable iterable = list;

      for (Object item : iterable) {
         int idx = ((Number)item).intValue();
         if (!this.isCountPrimary(idx)) {
            String str = "Invalid move history";
            throw new IllegalArgumentException(str.toString());
         }
      }
   }

   public DuelMatchState(IrcMinigameType ircMinigameType, List list, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         list = CollectionsKt.emptyList();
      }

      this(ircMinigameType, list);
   }

   public final IrcMinigameType getTICTACTOE() {
      return this.tICTACTOE;
   }

   public final List getItems() {
      return CollectionsKt.toList(this.items);
   }

   public final int getCount() {
      return this.items.size();
   }

   public final int getCountPrimary() {
      return this.clientClass.getCurrentPlayer();
   }

   public final int getCountSecondary() {
      return this.clientClass.getWinner();
   }

   public final boolean isState() {
      return this.clientClass.isGameOver();
   }

   public final int resolveCount(int idx, int index) {
      return this.clientClass.getCellAt(idx, index);
   }

   public final boolean isCount(int idx) {
      return this.clientClass.isValidMove(idx);
   }

   public final int resolveCount(int idx) {
      return this.clientClass.countPieces(idx);
   }

   public final int resolveCountPrimary(int idx) {
      BoardGame clientClass2 = this.clientClass;
      return clientClass2 instanceof DuelMatchState.DotsAndBoxesBoard
         ? (clientClass2 instanceof DuelMatchState.DotsAndBoxesBoard ? (DuelMatchState.DotsAndBoxesBoard)clientClass2 : null).getEdgeOwner(idx)
         : 0;
   }

   public final boolean isCountPrimary(int idx) {
      if (!this.clientClass.applyMove(idx)) {
         return false;
      } else {
         this.items.add(idx);
         this.text = null;
         return true;
      }
   }

   public final String getText() {
      try {
      if (this.text != null) {
         String text2 = this.text;
         return text2;
      } else {
         String str = KotlinReflectBridge.ArraysKt_joinToString$default(
            MessageDigest.getInstance("SHA-256")
               .digest(
                  (this.tICTACTOE.getLabelAlt()
                        + ":1:"
                        + KotlinStringUtils.joinToString(this.items, ","))
                     .getBytes(Charsets.UTF_8)
               ),
            "",
            null,
            null,
            0,
            null,
            ((kotlin.jvm.functions.Function1) number -> DuelMatchState.formatCharSequence(((java.lang.Number) number).byteValue())),
            30,
            null
         );
         this.text = str;
         return str;
      }
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public static final CharSequence formatCharSequence(byte byteVal) {
      String str = "%02x";
      Object[] objs = new Object[]{byteVal};
      return String.format(str, objs);
   }

   

   public final static class HexBoard extends BoardGame {
      public static final List HEX_NEIGHBOR_OFFSETS;

      public HexBoard(IrcMinigameType ircMinigameType) {
         super(ircMinigameType);
      }

      @Override
      public boolean isValidMove(int idx) {
         return !this.isGameOver() && ((0 <= idx) && (idx < this.getCells().length)) && this.getCells()[idx] == 0;
      }

      @Override
      public boolean applyMove(int idx) {
         if (!this.isValidMove(idx)) {
            return false;
         } else {
            this.getCells()[idx] = this.getCurrentPlayer();
            if (this.hasConnectedSides(this.getCurrentPlayer())) {
               this.setWinner(this.getCurrentPlayer());
               this.setGameOver(true);
            }

            this.setCurrentPlayer(3 - this.getCurrentPlayer());
            return true;
         }
      }

      private boolean hasConnectedSides(int idx) {
         boolean[] flags = new boolean[this.getCells().length];
         ArrayDeque arrayDeque = new ArrayDeque();
         int index = 0;

         for (int i = this.getCells().length; index < i; index++) {
            boolean flag = idx == 1 ? index / this.getGameType().getCount() == 0 : index % this.getGameType().getCount() == 0;
            if (flag && this.getCells()[index] == idx) {
               arrayDeque.add(index);
               flags[index] = true;
            }
         }

         while (!arrayDeque.isEmpty()) {
            index = ((Number)arrayDeque.removeFirst()).intValue();
            int index2 = index / this.getGameType().getCount();
            int index3 = index % this.getGameType().getCount();
            if (idx == 1 && index2 == this.getGameType().getCountPrimary() - 1 || idx == 2 && index3 == this.getGameType().getCount() - 1) {
               return true;
            }

            for (Pair pair : ((Iterable<kotlin.Pair>)(HEX_NEIGHBOR_OFFSETS))) {
               int index4 = ((Number)pair.component1()).intValue();
               int index5 = ((Number)pair.component2()).intValue();
               int index6 = index2 + index4;
               int index7 = index3 + index5;
               if (this.isInBounds(index6, index7)) {
                  int index8 = index6 * this.getGameType().getCount() + index7;
                  if (!flags[index8] && this.getCells()[index8] == idx) {
                     flags[index8] = true;
                     arrayDeque.add(index8);
                  }
               }
            }
         }

         return false;
      }

      static {
         Pair[] pairs = new Pair[]{TuplesKt.to(-1, 0), TuplesKt.to(-1, 1), TuplesKt.to(0, -1), TuplesKt.to(0, 1), TuplesKt.to(1, -1), TuplesKt.to(1, 0)};
         HEX_NEIGHBOR_OFFSETS = CollectionsKt.listOf(pairs);
      }

   }

   public final static class DotsAndBoxesBoard extends BoardGame {
      public final int[] edges;
      public final int verticalEdgeOffset;

      public DotsAndBoxesBoard(IrcMinigameType ircMinigameType) {
         super(ircMinigameType);
         this.edges = new int[ircMinigameType.getCountAlt()];
         this.verticalEdgeOffset = ircMinigameType.getCount() * (ircMinigameType.getCountPrimary() + 1);
      }

      public final int getEdgeOwner(int idx) {
         int[] edges2 = this.edges;
         int index;
         if ((0 <= idx) && (idx < edges2.length)) {
            index = edges2[idx];
         } else {
            index = 0;
         }

         return index;
      }

      @Override
      public boolean isValidMove(int idx) {
         return !this.isGameOver() && ((0 <= idx) && (idx < this.edges.length)) && this.edges[idx] == 0;
      }

      @Override
      public boolean applyMove(int idx) {
         if (!this.isValidMove(idx)) {
            return false;
         } else {
            this.edges[idx] = this.getCurrentPlayer();
            boolean flag = false;
            int index = 0;

            for (int i = this.getGameType().getCountPrimary(); index < i; index++) {
               int index2 = 0;

               for (int j = this.getGameType().getCount(); index2 < j; index2++) {
                  int index3 = index * this.getGameType().getCount() + index2;
                  if (this.getCells()[index3] == 0) {
                     int index4 = index * this.getGameType().getCount() + index2;
                     int index5 = index4 + this.getGameType().getCount();
                     int index6 = this.verticalEdgeOffset + index * (this.getGameType().getCount() + 1) + index2;
                     int index7 = index6 + 1;
                     if (this.edges[index4] != 0 && this.edges[index5] != 0 && this.edges[index6] != 0 && this.edges[index7] != 0) {
                        this.getCells()[index3] = this.getCurrentPlayer();
                        flag = true;
                     }
                  }
               }
            }

            int[] cells2 = this.getCells();
            int index8 = 0;
            int length = cells2.length;

            boolean matched;
            matched = true;
            for (; index8 < length; index8++) {

               int index9 = cells2[index8];
               if (index9 == 0) {
                  matched = false;
                  break;
               }

               }

            if (matched) {
               this.determineWinnerByCount();
            }

            if (!flag) {
               this.setCurrentPlayer(3 - this.getCurrentPlayer());
            }

            return true;
         }
      }
   }

   public final static class ReversiBoard extends BoardGame {

      public ReversiBoard(IrcMinigameType ircMinigameType) {
         super(ircMinigameType);
         this.getCells()[3 * ircMinigameType.getCount() + 3] = 2;
         this.getCells()[4 * ircMinigameType.getCount() + 4] = 2;
         this.getCells()[3 * ircMinigameType.getCount() + 4] = 1;
         this.getCells()[4 * ircMinigameType.getCount() + 3] = 1;
      }

      @Override
      public boolean isValidMove(int idx) {
         return !this.isGameOver() && !this.collectFlippableIndices(idx, this.getCurrentPlayer()).isEmpty();
      }

      @Override
      public boolean applyMove(int idx) {
         if (this.isGameOver()) {
            return false;
         } else {
            List list = this.collectFlippableIndices(idx, this.getCurrentPlayer());
            if (list.isEmpty()) {
               return false;
            } else {
               this.getCells()[idx] = this.getCurrentPlayer();
               Iterable iterable = list;

               for (Object item : iterable) {
                  int index = ((Number)item).intValue();
                  this.getCells()[index] = this.getCurrentPlayer();
               }

               int index2 = 3 - this.getCurrentPlayer();
               Iterable indices = ArraysKt.getIndices(this.getCells());
               boolean matched;
               if (indices instanceof Collection && ((Collection)indices).isEmpty()) {
                  matched = false;
               } else {
                  label89: {
                     Iterator it = indices.iterator();

                     while (it.hasNext()) {
                        int index3 = ((IntIterator)it).nextInt();
                        if (!this.collectFlippableIndices(index3, index2).isEmpty()) {
                           matched = true;
                           break label89;
                        }
                     }

                     matched = false;
                  }
               }

               if (matched) {
                  this.setCurrentPlayer(index2);
               } else {
                  Iterable indices2 = ArraysKt.getIndices(this.getCells());
                  if (indices2 instanceof Collection && ((Collection)indices2).isEmpty()) {
                     matched = true;
                  } else {
                     label90: {
                        Iterator it2 = indices2.iterator();

                        while (it2.hasNext()) {
                           int index4 = ((IntIterator)it2).nextInt();
                           if (!this.collectFlippableIndices(index4, this.getCurrentPlayer()).isEmpty()) {
                              matched = false;
                              break label90;
                           }
                        }

                        matched = true;
                     }
                  }

                  if (matched) {
                     this.determineWinnerByCount();
                  }
               }

               return true;
            }
         }
      }

      private List collectFlippableIndices(int idx, int offset) {
         if (((0 <= idx) && (idx < this.getCells().length)) && this.getCells()[idx] == 0) {
            List list = new ArrayList();
            int index = idx / this.getGameType().getCount();
            int index2 = idx % this.getGameType().getCount();

            for (int i = -1; i < 2; i++) {
               for (int j = -1; j < 2; j++) {
                  if (i != 0 || j != 0) {
                     int index3 = index + i;
                     int index4 = index2 + j;

                     List list2;
                     for (list2 = new ArrayList(); this.isInBounds(index3, index4) && this.getCellAt(index3, index4) == 3 - offset; index4 += j) {
                        list2.add(index3 * this.getGameType().getCount() + index4);
                        index3 += i;
                     }

                     if (this.isInBounds(index3, index4) && this.getCellAt(index3, index4) == offset) {
                        list.addAll(list2);
                     }
                  }
               }
            }

            return list;
         } else {
            return CollectionsKt.emptyList();
         }
      }
   }

   public final static class ConnectFourBoard extends BoardGame {


       public ConnectFourBoard(IrcMinigameType ircMinigameType) {
           super(ircMinigameType);
       }

       @Override
       public boolean isValidMove(int idx) {
           if (this.isGameOver()) {
               return false;
           } else {
               return this.getGameType() == IrcMinigameType.CONNECT_FOUR ? ((0 <= idx) && (idx < this.getGameType().getCount())) && this.getCellAt(0, idx) == 0 : ((0 <= idx) && (idx < this.getCells().length)) && this.getCells()[idx] == 0;
           }
       }

       @Override
       public boolean applyMove(int idx) {
           Object obj = null;
           Object item2 = null;
           boolean flag = false;
           if (!this.isValidMove(idx)) {
               return false;
           } else {
               int index;
               if (this.getGameType() == IrcMinigameType.CONNECT_FOUR) {
                   Iterable iterable = RangesKt.downTo(this.getGameType().getCountPrimary() - 1, 0);
                   label73: {
                       for (Object item : iterable) {
                           int index2 = ((Number) item).intValue();
                           if (this.getCellAt(index2, idx) == 0) {
                               obj = item;
                               break label73;
                           }
                       }
                       obj = null;
                   }
                   Integer intVal = (Integer) obj;
                   if ((Integer) obj == null) {
                       return false;
                   }
                   int index3 = intVal;
                   index = index3 * this.getGameType().getCount() + idx;
               } else {
                   index = idx;
               }
               int index4 = index;
               int currentPlayer2 = this.getCurrentPlayer();
               this.getCells()[index4] = currentPlayer2;
               int index5 = index4 / this.getGameType().getCount();
               int index6 = index4 % this.getGameType().getCount();
               Pair[] pairs = new Pair[] { TuplesKt.to(1, 0), TuplesKt.to(0, 1), TuplesKt.to(1, 1), TuplesKt.to(1, -1) };
               for (Pair pair : CollectionsKt.listOf(pairs)) {
                   int index7 = ((Number) pair.component1()).intValue();
                   int index8 = ((Number) pair.component2()).intValue();
                   if (1 + resolveCount(index5, index7, index6, index8, this, currentPlayer2, 1) + resolveCount(index5, index7, index6, index8, this, currentPlayer2, -1) >= this.getGameType().getCountSecondary()) {
                       this.setWinner(currentPlayer2);
                   }
               }
               boolean matched;
               label58: {
                   this.setCurrentPlayer(3 - this.getCurrentPlayer());
                   item2 = this;
                   if (this.getWinner() == 0) {
                       int[] cells2 = this.getCells();
                       int index9 = 0;
                       label54: {
                           for (int i = cells2.length; index9 < i; index9++) {
                               int index10 = cells2[index9];
                               if (index10 == 0) {
                                   flag = false;
                                   break label54;
                               }
                           }
                           flag = true;
                       }
                       boolean matched2 = flag;
                       item2 = this;
                       if (!matched2) {
                           matched = false;
                           break label58;
                       }
                   }
                   matched = true;
               }
               ((BoardGame)(item2)).setGameOver(matched);
               return true;
           }
       }

       private static final int resolveCount(int idx, int offset, int step, int cursor, DuelMatchState.ConnectFourBoard connectFourBoard, int count, int limit) {
           int index = idx + offset * limit;
           int index2 = step + cursor * limit;
           int index3;
           for (index3 = 0; ((0 <= index) && (index < connectFourBoard.getGameType().getCountPrimary())) && ((0 <= index2) && (index2 < connectFourBoard.getGameType().getCount())) && connectFourBoard.getCellAt(index, index2) == count; index2 += cursor * limit) {
               index3++;
               index += offset * limit;
           }
           return index3;
       }
   }

   public DuelMatchState(IrcMinigameType ircMinigameType) {
      this(ircMinigameType, (java.util.List) null, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
