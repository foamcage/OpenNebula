package zip.nebula.client.ui.widget.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import zip.nebula.client.feature.misc.duel.DuelMatchState;
import zip.nebula.client.network.irc.IrcMinigameType;
public final class BoardGameAnimator {
   public static final BoardGameAnimator.Companion COMPANION = new BoardGameAnimator.Companion(null);
   public DuelMatchState currentState;
   public final Map cellAnimations;
   public final Map edgeAnimations;
   public List winningCells;
   public Long winAnimationStartMs;

   public BoardGameAnimator(DuelMatchState currentState2) {
      this.currentState = currentState2;
      this.cellAnimations = new LinkedHashMap();
      this.edgeAnimations = new LinkedHashMap();
      this.winningCells = BoardGameAnimator.WinningLineDetector.INSTANCE.findWinningCells(currentState2);
   }

   public final DuelMatchState getCurrentState() {
      return this.currentState;
   }

   public final List getWinningCells() {
      return this.winningCells;
   }

   public final BoardGameAnimator.CellChange getCellAnimation(int idx) {
      return (BoardGameAnimator.CellChange)this.cellAnimations.get(idx);
   }

   public final BoardGameAnimator.CellChange getEdgeAnimation(int idx) {
      return (BoardGameAnimator.CellChange)this.edgeAnimations.get(idx);
   }

   public final float getWinAnimationProgress(long longVal) {
      float amount;
      if (this.winAnimationStartMs != null) {
         long val = this.winAnimationStartMs.longValue();
         amount = RangesKt.coerceIn((float)(longVal - val) / 450.0F, 0.0F, 1.0F);
      } else {
         amount = 1.0F;
      }

      return amount;
   }

   public final boolean hasActiveAnimations(long longVal) {
      Iterable values = this.cellAnimations.values();
      boolean matched;
      if (values instanceof Collection && ((Collection)values).isEmpty()) {
         matched = false;
      } else {
         label89: {
            for (Object item : values) {
               BoardGameAnimator.CellChange cellChange = (BoardGameAnimator.CellChange)item;
               if (longVal < cellChange.getEndTimeMs()) {
                  matched = true;
                  break label89;
               }
            }

            matched = false;
         }
      }

      if (!matched) {
         values = this.edgeAnimations.values();
         if (values instanceof Collection && ((Collection)values).isEmpty()) {
            matched = false;
         } else {
            label90: {
               for (Object item2 : values) {
                  BoardGameAnimator.CellChange cellChange2 = (BoardGameAnimator.CellChange)item2;
                  if (longVal < cellChange2.getEndTimeMs()) {
                     matched = true;
                     break label90;
                  }
               }

               matched = false;
            }
         }

         if (!matched) {
            if (this.winAnimationStartMs != null) {
               long val = this.winAnimationStartMs.longValue();
               matched = longVal < val + (long)450;
            } else {
               matched = false;
            }

            if (!matched) {
               return false;
            }
         }
      }

      return true;
   }

   public final void updateState(DuelMatchState duelMatchState, boolean flag, long longVal) {
      if (!Objects.equals(duelMatchState.getItems(), this.currentState.getItems())) {
         boolean matched = duelMatchState.getCount() == this.currentState.getCount() + 1
            && Objects.equals(CollectionsKt.dropLast(duelMatchState.getItems(), 1), this.currentState.getItems());
         if (flag && matched) {
            final kotlin.jvm.functions.Function1 captured1 = entry -> BoardGameAnimator.isCellAnimationExpired(longVal, (java.util.Map.Entry) entry);
            this.cellAnimations.entrySet().removeIf(((java.util.function.Predicate) arg -> BoardGameAnimator.evaluateCellExpiryPredicate(captured1, arg)));
            final kotlin.jvm.functions.Function1 captured2 = entry -> BoardGameAnimator.isEdgeAnimationExpired(longVal, (java.util.Map.Entry) entry);
            this.edgeAnimations.entrySet().removeIf(((java.util.function.Predicate) arg -> BoardGameAnimator.evaluateEdgeExpiryPredicate(captured2, arg)));
            IrcMinigameType tictactoe = duelMatchState.getTICTACTOE();
            int idx = ((Number)CollectionsKt.last(duelMatchState.getItems())).intValue();
            long val = longVal;
            int index = 0;

            for (int i = tictactoe.getCountPrimary(); index < i; index++) {
               int index2 = 0;

               for (int j = tictactoe.getCount(); index2 < j; index2++) {
                  int index3 = this.currentState.resolveCount(index, index2);
                  int index4 = duelMatchState.resolveCount(index, index2);
                  if (index3 != index4) {
                     long val2 = tictactoe == IrcMinigameType.DOTS_AND_BOXES
                        ? 160L
                        : (
                           tictactoe == IrcMinigameType.REVERSI && index3 != 0
                              ? (long)Math.max(Math.abs(index - idx / tictactoe.getCount()), Math.abs(index2 - idx % tictactoe.getCount())) * 35L
                              : 0L
                        );

                     long val3 = switch (tictactoe) {
                        case CONNECT_FOUR -> 220L + (long)(index + 1) * 30L;
                        case TIC_TAC_TOE -> 260L;
                        case REVERSI -> 260L;
                        default -> 220L;
                     };
                     BoardGameAnimator.CellChange cellChange = new BoardGameAnimator.CellChange(index3, index4, longVal + val2, val3);
                     this.cellAnimations.put(index * tictactoe.getCount() + index2, cellChange);
                     val = Math.max(val, cellChange.getEndTimeMs());
                  }
               }
            }

            if (tictactoe == IrcMinigameType.DOTS_AND_BOXES) {
               this.edgeAnimations.put(idx, new BoardGameAnimator.CellChange(0, duelMatchState.resolveCountPrimary(idx), longVal, 180L));
            }

            this.winningCells = BoardGameAnimator.WinningLineDetector.INSTANCE.findWinningCells(duelMatchState);
            this.winAnimationStartMs = !this.winningCells.isEmpty() ? val : null;
            this.currentState = duelMatchState;
         } else {
            this.cellAnimations.clear();
            this.edgeAnimations.clear();
            this.winningCells = BoardGameAnimator.WinningLineDetector.INSTANCE.findWinningCells(duelMatchState);
            this.winAnimationStartMs = null;
            this.currentState = duelMatchState;
         }
      }
   }

   public static final boolean isCellAnimationExpired(long longVal, Entry entry) {
      return longVal >= ((BoardGameAnimator.CellChange)entry.getValue()).getEndTimeMs();
   }

   public static final boolean evaluateCellExpiryPredicate(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final boolean isEdgeAnimationExpired(long longVal, Entry entry) {
      return longVal >= ((BoardGameAnimator.CellChange)entry.getValue()).getEndTimeMs();
   }

   public static final boolean evaluateEdgeExpiryPredicate(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final class Companion {
      public Companion() {
      }

      public final float easeOutBack(float floatVal) {
         float amount = RangesKt.coerceIn(floatVal, 0.0F, 1.0F);
         return 1.0F - (1.0F - amount) * (1.0F - amount) + (float)Math.sin((double)amount * Math.PI) * 0.15F;
      }

      public final float easeDropBounce(float floatVal) {
         float amount = RangesKt.coerceIn(floatVal, 0.0F, 1.0F);
         return amount < 0.8F ? amount / 0.8F * (amount / 0.8F) : 1.0F - (float)Math.sin((double)((amount - 0.8F) / 0.2F) * Math.PI) * 0.035F;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   

   public static final class CellChange {
      public final int fromValue;
      public final int toValue;
      public final long startTimeMs;
      public final long durationMs;

      public CellChange(int fromValue2, int toValue2, long startTimeMs2, long durationMs2) {
         this.fromValue = fromValue2;
         this.toValue = toValue2;
         this.startTimeMs = startTimeMs2;
         this.durationMs = durationMs2;
      }

      public final int getFromValue() {
         return this.fromValue;
      }

      public final int getToValue() {
         return this.toValue;
      }

      public final float getProgress(long longVal) {
         return RangesKt.coerceIn((float)(longVal - this.startTimeMs) / (float)this.durationMs, 0.0F, 1.0F);
      }

      public final long getEndTimeMs() {
         return this.startTimeMs + this.durationMs;
      }

      @Override
      public String toString() {
         long durationMs2 = this.durationMs;
         long startTimeMs2 = this.startTimeMs;
         int toValue2 = this.toValue;
         int fromValue2 = this.fromValue;
         return "Change(from=" + fromValue2 + ", to=" + toValue2 + ", start=" + startTimeMs2 + ", duration=" + durationMs2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.fromValue);
         idx = idx * 31 + Integer.hashCode(this.toValue);
         idx = idx * 31 + Long.hashCode(this.startTimeMs);
         return idx * 31 + Long.hashCode(this.durationMs);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof BoardGameAnimator.CellChange)) {
            return false;
         } else {
            BoardGameAnimator.CellChange cellChange = (BoardGameAnimator.CellChange)other;
            if (this.fromValue != cellChange.fromValue) {
               return false;
            } else if (this.toValue != cellChange.toValue) {
               return false;
            } else {
               return !(this.startTimeMs != cellChange.startTimeMs) && (this.durationMs == cellChange.durationMs);
            }
         }
      }
   }

   public final static class WinningLineDetector {
      public static final BoardGameAnimator.WinningLineDetector INSTANCE = new BoardGameAnimator.WinningLineDetector();

      public final List findWinningCells(DuelMatchState duelMatchState) {
         if (duelMatchState.getCountSecondary() == 0) {
            return CollectionsKt.emptyList();
         } else {
            return duelMatchState.getTICTACTOE() == IrcMinigameType.HEX
               ? this.findHexWinningPath(duelMatchState)
               : (duelMatchState.getTICTACTOE().getCountSecondary() > 0 ? this.findGridWinningLine(duelMatchState) : CollectionsKt.emptyList());
         }
      }

      private List findGridWinningLine(DuelMatchState duelMatchState) {
         IrcMinigameType tictactoe = duelMatchState.getTICTACTOE();
         int idx = 0;

         for (int i = tictactoe.getCountPrimary(); idx < i; idx++) {
            int index = 0;

            for (int j = tictactoe.getCount(); index < j; index++) {
               if (duelMatchState.resolveCount(idx, index) == duelMatchState.getCountSecondary()) {
                  Pair[] pairs = new Pair[]{TuplesKt.to(1, 0), TuplesKt.to(0, 1), TuplesKt.to(1, 1), TuplesKt.to(1, -1)};

                  for (Pair pair : CollectionsKt.listOf(pairs)) {
                     int index2 = ((Number)pair.component1()).intValue();
                     int index3 = ((Number)pair.component2()).intValue();
                     List list = new ArrayList();
                     int index4 = idx;

                     for (int k = index;
                        ((0 <= index4) && (index4 < tictactoe.getCountPrimary()))
                           && ((0 <= k) && (k < tictactoe.getCount()))
                           && duelMatchState.resolveCount(index4, k) == duelMatchState.getCountSecondary();
                        k += index3
                     ) {
                        list.add(index4 * tictactoe.getCount() + k);
                        index4 += index2;
                     }

                     if (list.size() >= tictactoe.getCountSecondary()) {
                        return list;
                     }
                  }
               }
            }
         }

         return CollectionsKt.emptyList();
      }

      private List findHexWinningPath(DuelMatchState duelMatchState) {
         IrcMinigameType tictactoe = duelMatchState.getTICTACTOE();
         int idx = 0;
         int countAlt = tictactoe.getCountAlt();

         int[] idxs;
         for (idxs = new int[countAlt]; idx < countAlt; idx++) {
            idxs[idx] = -2;
         }

         int[] idxs2 = idxs;
         ArrayDeque arrayDeque = new ArrayDeque();
         countAlt = 0;

         for (int i = idxs.length; countAlt < i; countAlt++) {
            boolean flag = duelMatchState.getCountSecondary() == 1 ? countAlt / tictactoe.getCount() == 0 : countAlt % tictactoe.getCount() == 0;
            if (flag && duelMatchState.resolveCount(countAlt / tictactoe.getCount(), countAlt % tictactoe.getCount()) == duelMatchState.getCountSecondary()) {
               idxs2[countAlt] = -1;
               arrayDeque.add(countAlt);
            }
         }

         Pair[] pairs = new Pair[]{TuplesKt.to(-1, 0), TuplesKt.to(-1, 1), TuplesKt.to(0, -1), TuplesKt.to(0, 1), TuplesKt.to(1, -1), TuplesKt.to(1, 0)};
         List list = CollectionsKt.listOf(pairs);

         while (!arrayDeque.isEmpty()) {
            int index = ((Number)arrayDeque.removeFirst()).intValue();
            int index2 = index / tictactoe.getCount();
            int index3 = index % tictactoe.getCount();
            boolean matched = duelMatchState.getCountSecondary() == 1 ? index2 == tictactoe.getCountPrimary() - 1 : index3 == tictactoe.getCount() - 1;
            if (matched) {
               List list2 = new ArrayList();

               for (int j = index; j != -1; j = idxs2[j]) {
                  list2.add(j);
               }

               return CollectionsKt.reversed(list2);
            }

            for (Pair pair : ((Iterable<kotlin.Pair>)(list))) {
               int index4 = ((Number)pair.component1()).intValue();
               int index5 = ((Number)pair.component2()).intValue();
               int index6 = index2 + index4;
               int index7 = index3 + index5;
               if (((0 <= index6) && (index6 < tictactoe.getCountPrimary())) && ((0 <= index7) && (index7 < tictactoe.getCount()))) {
                  int index8 = index6 * tictactoe.getCount() + index7;
                  if (idxs2[index8] == -2 && duelMatchState.resolveCount(index6, index7) == duelMatchState.getCountSecondary()) {
                     idxs2[index8] = index;
                     arrayDeque.add(index8);
                  }
               }
            }
         }

         return CollectionsKt.emptyList();
      }
   }
}
