package zip.nebula.client.feature.dungeonsolvers.terminal;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.ContainerInput;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.feature.misc.duel.MelodyState;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class TerminalAutoClicker {
   public final List generation = new ArrayList();
   public final Map slot = new LinkedHashMap();
   public final CooldownTimer tick = new CooldownTimer(DurationKt.toDuration(0, DurationUnit.MILLISECONDS));
   public boolean active;

   public final void handleTerminalSession(TerminalStateTracker terminalStateTracker, TerminalSolution terminalSolution) {
      MelodyState melody = terminalSolution.getMelody();
      if (melody != null) {
         int row = melody.getRow();
         CollectionsKt.removeAll(this.slot.keySet(), ((kotlin.jvm.functions.Function1) number -> TerminalAutoClicker.canAutoClicker(row, KotlinReflectBridge.unboxInt(number))));
      }
   }

   public final boolean isActive() {
      return this.active;
   }

   public static final boolean canEntry(long longVal, Entry entry) {
      return longVal - ((Number)entry.getValue()).longValue() >= TerminalSolverFeature.INSTANCE.getTimeout().longValue();
   }

   public final void handleTerminalSession(TerminalStateTracker terminalStateTracker, TerminalAction terminalAction, ContainerInput containerInput) {
      if (this.isTerminalSession(terminalStateTracker) && !TerminalSolverFeature.INSTANCE.matchesTerminalSession(terminalStateTracker)) {
         ContainerInput[] containerInputs = new ContainerInput[]{ContainerInput.PICKUP, ContainerInput.CLONE, ContainerInput.THROW};
         if (CollectionsKt.listOf(containerInputs).contains(containerInput)) {
            TerminalSolution terminalSolution = TerminalSolverFeature.INSTANCE.resolveTerminalSolution(terminalStateTracker);
            if (terminalSolution.isValid() && terminalSolution.getBoardSlots().contains(terminalAction.getSlot())) {
               int button = terminalAction.getButton();
               if ((0 <= button) && (button < 3)) {
                  boolean flag = TerminalPuzzleSolver.INSTANCE.canFloorSevenTerminalType(terminalStateTracker.getTerminalType(), terminalSolution, terminalAction);
                  if (flag || !TerminalSolverFeature.INSTANCE.getBlockWrong() && terminalStateTracker.getTerminalType() != FloorSevenTerminalType.RUBIX) {
                     Iterable pendingClicksSnapshot = terminalStateTracker.getPendingClicksSnapshot();
                     boolean matched;
                     if (pendingClicksSnapshot instanceof Collection && ((Collection)pendingClicksSnapshot).isEmpty()) {
                        matched = false;
                     } else {
                        label126: {
                           for (Object item : pendingClicksSnapshot) {
                              TerminalStateTracker.Pending pending = (TerminalStateTracker.Pending)item;
                              if (pending.getAction().getSlot() == terminalAction.getSlot()) {
                                 matched = true;
                                 break label126;
                              }
                           }

                           matched = false;
                        }
                     }

                     if (!matched || TerminalSolverFeature.INSTANCE.getPrediction() && flag) {
                        if (terminalStateTracker.getTerminalType() == FloorSevenTerminalType.MELODY) {
                           pendingClicksSnapshot = new IntRange(1, TerminalPuzzleSolver.INSTANCE.resolveTerminalBoard(terminalStateTracker.getServerBoard()));
                           Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(pendingClicksSnapshot, 10));
                           Iterator it = pendingClicksSnapshot.iterator();

                           while (it.hasNext()) {
                              int idx = ((IntIterator)it).nextInt();
                              list.add(idx * 9 + 7);
                           }

                           if (!((List)list).contains(terminalAction.getSlot())) {
                              return;
                           }
                        }

                        this.canTerminalSession(terminalStateTracker, terminalAction, flag);
                        return;
                     }

                     return;
                  }

                  return;
               }
            }
         }
      }
   }

   private static final int resolveAutoClicker(int idx, int index) {
      return Math.abs(index / 9 - idx / 9) + Math.abs(index % 9 - idx % 9);
   }

   public static void handleTerminalAutoClicker(TerminalAutoClicker terminalAutoClicker, TerminalStateTracker terminalStateTracker, TerminalAction terminalAction, ContainerInput containerInput, int idx, Object obj) {
      if ((idx & 4) != 0) {
         containerInput = ContainerInput.PICKUP;
      }

      terminalAutoClicker.handleTerminalSession(terminalStateTracker, terminalAction, containerInput);
   }

   public final void setTerminalSession(TerminalStateTracker terminalStateTracker) {
      long terminalSolver = TerminalSolverFeature.INSTANCE.getTerminalSolver();
      CollectionsKt.removeAll(this.slot.entrySet(), ((kotlin.jvm.functions.Function1) entry -> TerminalAutoClicker.canEntry(terminalSolver, (java.util.Map.Entry) entry)));
      if (TerminalSolverFeature.INSTANCE.matchesTerminalSession(terminalStateTracker) && this.isTerminalSession(terminalStateTracker)) {
         TerminalSolution terminalSolution = TerminalSolverFeature.INSTANCE.resolveTerminalSolution(terminalStateTracker);
         if (!terminalSolution.isValid()) {
            this.generation.clear();
         } else {
            if (!this.generation.isEmpty()) {
               Iterable generation2 = this.generation;
               Collection list = new ArrayList();

               for (Object item : generation2) {
                  TerminalAutoClicker.Skip skip = (TerminalAutoClicker.Skip)item;
                  if (skip.getTick() <= ServerTickTracker.INSTANCE.getTotalServerTicks()) {
                     list.add(item);
                  }
               }

               List list2 = (List)list;
               this.generation.removeAll(CollectionsKt.toSet(list2));
               TerminalAutoClicker.Skip skip2 = (TerminalAutoClicker.Skip)CollectionsKt.singleOrNull(list2);
               if (skip2 != null) {
                  TerminalAutoClicker.Skip skip3 = skip2.getTick() == ServerTickTracker.INSTANCE.getTotalServerTicks()
                        && skip2.getGeneration() == terminalStateTracker.getOpenedAtMs()
                     ? skip2
                     : null;
                  if (skip3 != null) {
                     this.canTerminalSession(terminalStateTracker, new TerminalAction(skip3.getSlot()), false);
                  }
               }

               if (!this.generation.isEmpty() || !list2.isEmpty()) {
                  return;
               }
            }

            if (CooldownTimer.hasElapsedWithDefaults(this.tick, false, 1, null)) {
               if (TerminalSolverFeature.INSTANCE.getPrediction() || terminalStateTracker.getPendingClicksSnapshot().isEmpty()) {
                  if (terminalStateTracker.getTerminalType() == FloorSevenTerminalType.MELODY) {
                     MelodyState melody = terminalSolution.getMelody();
                     if (melody != null) {
                        MelodyState melodyState = melody;
                        if (melodyState.isState() && !this.slot.containsKey(melodyState.getCount())) {
                           if (this.canTerminalSession(terminalStateTracker, new TerminalAction(melodyState.getCount()), false)) {
                              if (TerminalSolverFeature.INSTANCE.getMelodySkip() != 0
                                 && (melodyState.getRow() != 1 || TerminalSolverFeature.INSTANCE.getMelodySkipFirst())
                                 && ServerTickTracker.INSTANCE.hasReceivedPing()) {
                                 if (TerminalSolverFeature.INSTANCE.getMelodySkip() == 1) {
                                    Integer[] intVals = new Integer[]{1, 5};
                                    if (!CollectionsKt.listOf(intVals).contains(melodyState.getTarget())) {
                                       return;
                                    }
                                 }

                                 Iterable intRange = new IntRange(melodyState.getRow() + 1, melodyState.getRows());
                                 Iterator it = intRange.iterator();

                                 while (it.hasNext()) {
                                    int idx = ((IntIterator)it).nextInt();
                                    this.generation
                                       .add(
                                          new TerminalAutoClicker.Skip(
                                             terminalStateTracker.getOpenedAtMs(),
                                             idx * 9 + 7,
                                             ServerTickTracker.INSTANCE.getTotalServerTicks() + (long)idx - (long)melodyState.getRow()
                                          )
                                       );
                                 }
                              }
                           }
                        }
                     }
                  } else {
                     List list3 = CollectionsKt.toList(terminalSolution.getClicks().keySet());
                     Integer lastClickedSlot = terminalStateTracker.getLastClickedSlot();
                     int index;
                     if (lastClickedSlot != null) {
                        index = lastClickedSlot;
                     } else {
                        Integer intVal = (Integer)CollectionsKt.firstOrNull(list3);
                        if (intVal == null) {
                           return;
                        }

                        index = intVal;
                     }

                     int index2 = index;
                     Integer intVal2;
                     if (terminalStateTracker.getTerminalType() == FloorSevenTerminalType.NUMBERS) {
                        intVal2 = (Integer)CollectionsKt.firstOrNull(list3);
                     } else {
                        switch (TerminalSolverFeature.INSTANCE.getOrder()) {
                           case 1:
                              Iterable iterable = list3;
                              boolean matched = false;
                              Iterator it2 = iterable.iterator();
                              Object obj;
                              if (!it2.hasNext()) {
                                 obj = null;
                              } else {
                                 Object item2 = it2.next();
                                 if (!it2.hasNext()) {
                                    obj = item2;
                                 } else {
                                    int index3 = ((Number)item2).intValue();
                                    index3 = resolveAutoClicker(index2, index3);

                                    do {
                                       Object item3 = it2.next();
                                       int index4 = ((Number)item3).intValue();
                                       index4 = resolveAutoClicker(index2, index4);
                                       if (index3 > index4) {
                                          item2 = item3;
                                          index3 = index4;
                                       }
                                    } while (it2.hasNext());

                                    obj = item2;
                                 }
                              }

                              intVal2 = (Integer)obj;
                              break;
                           case 2:
                              Iterable iterable2 = list3;
                              boolean matched2 = false;
                              Iterator it3 = iterable2.iterator();
                              Object item4;
                              if (!it3.hasNext()) {
                                 item4 = null;
                              } else {
                                 Object item5 = it3.next();
                                 if (!it3.hasNext()) {
                                    item4 = item5;
                                 } else {
                                    int index5 = ((Number)item5).intValue();
                                    index5 = resolveAutoClicker(index2, index5);

                                    do {
                                       Object item6 = it3.next();
                                       int index6 = ((Number)item6).intValue();
                                       index6 = resolveAutoClicker(index2, index6);
                                       if (index5 < index6) {
                                          item5 = item6;
                                          index5 = index6;
                                       }
                                    } while (it3.hasNext());

                                    item4 = item5;
                                 }
                              }

                              intVal2 = (Integer)item4;
                              break;
                           case 3:
                              intVal2 = (Integer)CollectionsKt.randomOrNull(list3, Random.Default);
                              break;
                           default:
                              intVal2 = (Integer)CollectionsKt.firstOrNull(list3);
                        }
                     }

                     if (intVal2 != null) {
                        int index7 = intVal2;
                        this.canTerminalSession(
                           terminalStateTracker,
                           new TerminalAction(index7, ((Number)MapsKt.getValue(terminalSolution.getClicks(), Integer.valueOf(index7))).intValue() < 0 ? 1 : 0),
                           true
                        );
                     }
                  }
               }
            }
         }
      } else {
         this.generation.clear();
      }
   }

   private boolean isTerminalSession(TerminalStateTracker terminalStateTracker) {
      if (TerminalSolverFeature.INSTANCE.getTerminalSession() == terminalStateTracker && !terminalStateTracker.isCompleted()) {
         boolean flag = terminalStateTracker.getTerminalType() != FloorSevenTerminalType.MELODY || TerminalSolverFeature.INSTANCE.getMelodyFirstDelay();
         return !(flag && TerminalSolverFeature.INSTANCE.getTerminalSolver() - terminalStateTracker.getInitialDelayMs() < TerminalSolverFeature.INSTANCE.getFirstDelay().longValue()) && (!TerminalSolverFeature.INSTANCE.getTickGate()
               || ServerTickTracker.INSTANCE.hasReceivedPing()
                  && ServerTickTracker.INSTANCE.getTotalServerTicks() - terminalStateTracker.getClickDelayMs() >= TerminalSolverFeature.INSTANCE.getFirstTicks().longValue()
                  && !ServerTickTracker.INSTANCE.isLaggingOverMs(250L));
      } else {
         return false;
      }
   }

   private boolean canTerminalSession(TerminalStateTracker terminalStateTracker, TerminalAction terminalAction, boolean flag) {
      if (this.isTerminalSession(terminalStateTracker)) {
         int count = terminalStateTracker.getServerBoard().getCells().size();
         int slot2 = terminalAction.getSlot();
         if ((0 <= slot2) && (slot2 < count)) {
            long terminalSolver = TerminalSolverFeature.INSTANCE.getTerminalSolver();
            if (terminalStateTracker.getTerminalType() == FloorSevenTerminalType.MELODY && this.slot.containsKey(terminalAction.getSlot())) {
               return false;
            }

            TerminalCell terminalCell = (TerminalCell)terminalStateTracker.getPredictedBoard().getCells().get(terminalAction.getSlot());
            boolean matched = (TerminalSolverFeature.INSTANCE.matchesTerminalSession(terminalStateTracker) || TerminalSolverFeature.INSTANCE.getMiddleClicks())
               && (terminalStateTracker.getTerminalType() != FloorSevenTerminalType.RUBIX || terminalAction.getButton() != 1);
            int idx = matched ? 2 : terminalAction.getButton();
            this.active = true;

            try {
               SkyBlockMenuHelper.INSTANCE.updateCount(terminalAction.getSlot(), idx, idx == 2 ? ContainerInput.CLONE : ContainerInput.PICKUP);
            } finally {
               this.active = false;
            }

            terminalStateTracker.recordClickSent(terminalAction, terminalSolver);
            if (terminalStateTracker.getTerminalType() == FloorSevenTerminalType.MELODY) {
               this.slot.put(terminalAction.getSlot(), terminalSolver);
            } else if (flag) {
               terminalStateTracker.queuePendingClick(terminalAction, TerminalPuzzleSolver.INSTANCE.resolveTerminalCell(terminalStateTracker.getTerminalType(), terminalCell, terminalAction), terminalSolver);
            }

            if (TerminalHudFeature.INSTANCE.getClickSound()) {
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if (player != null) {
                  player.playSound((SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), 0.5F, 1.5F);
               }
            }

            long val;
            if (terminalStateTracker.getTerminalType() == FloorSevenTerminalType.MELODY) {
               val = TerminalSolverFeature.INSTANCE.getMelodyDelay().longValue();
            } else if (TerminalSolverFeature.INSTANCE.getRandomDelay()) {
               long min = (long)TerminalSolverFeature.INSTANCE.getDelayRange().getMin();
               long val2 = RangesKt.coerceAtLeast((long)TerminalSolverFeature.INSTANCE.getDelayRange().getMax(), min);
               val = Random.Default.nextLong(min, val2 + 1L);
            } else {
               val = TerminalSolverFeature.INSTANCE.getClickDelay().longValue();
            }

            long val3 = val;
            this.tick.setBaseDuration(DurationKt.toDuration(val3, DurationUnit.MILLISECONDS));
            this.tick.reset();
            return true;
         }
      }

      return false;
   }

   public static final boolean canAutoClicker(int idx, int index) {
      return index / 9 < idx;
   }

   public final void resetAutoClicker() {
      this.generation.clear();
      this.slot.clear();
      this.tick.setBaseDuration(DurationKt.toDuration(0, DurationUnit.MILLISECONDS));
      this.tick.reset();
   }

   public static final class Skip {
      public final long generation;
      public final int slot;
      public final long tick;

      public Skip(long generation2, int slot2, long tick2) {
         this.generation = generation2;
         this.slot = slot2;
         this.tick = tick2;
      }

      public final long getGeneration() {
         return this.generation;
      }

      public final int getSlot() {
         return this.slot;
      }

      public final long getTick() {
         return this.tick;
      }

      @Override
      public String toString() {
         long tick2 = this.tick;
         int slot2 = this.slot;
         long generation2 = this.generation;
         return "Skip(generation=" + generation2 + ", slot=" + slot2 + ", tick=" + tick2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Long.hashCode(this.generation);
         idx = idx * 31 + Integer.hashCode(this.slot);
         return idx * 31 + Long.hashCode(this.tick);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof TerminalAutoClicker.Skip)) {
            return false;
         } else {
            TerminalAutoClicker.Skip skip = (TerminalAutoClicker.Skip)other;
            if (this.generation != skip.generation) {
               return false;
            } else {
               return !(this.slot != skip.slot) && (this.tick == skip.tick);
            }
         }
      }
   }
}
