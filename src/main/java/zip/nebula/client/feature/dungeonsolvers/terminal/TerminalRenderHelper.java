package zip.nebula.client.feature.dungeonsolvers.terminal;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Iterator;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import zip.nebula.client.feature.misc.duel.MelodyState;
import zip.nebula.client.mixins.accessor.AbstractContainerScreenAccessor;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class TerminalRenderHelper {
   public static final TerminalRenderHelper INSTANCE = new TerminalRenderHelper();

   public final float resolveTerminalSession(TerminalStateTracker terminalStateTracker) {
      return (terminalStateTracker.getTerminalType() == FloorSevenTerminalType.MELODY ? TerminalSolverFeature.INSTANCE.getMelodyScale() : TerminalSolverFeature.INSTANCE.getScale()).floatValue();
   }

   public final TerminalTransform resolveScreenTransform(TerminalStateTracker terminalStateTracker) {
      Screen screen = MinecraftAccessor.getInstance().gui.screen();
      if (screen == null) {
         return new TerminalTransform(0.0F, 0.0F, 1.0F);
      } else {
         Screen screen2 = screen;
         AbstractContainerScreenAccessor abstractContainerScreenAccessor = screen2 instanceof AbstractContainerScreenAccessor ? (AbstractContainerScreenAccessor)screen2 : null;
         float amount = abstractContainerScreenAccessor == null
            ? this.resolveTerminalSession(terminalStateTracker)
            : RangesKt.coerceAtLeast(
               Math.min(
                  this.resolveTerminalSession(terminalStateTracker),
                  Math.min(
                     ((float)screen2.width - 12.0F) / (float)abstractContainerScreenAccessor.nebulaClient$getImageWidth(),
                     ((float)screen2.height - 12.0F) / (float)abstractContainerScreenAccessor.nebulaClient$getImageHeight()
                  )
               ),
               0.1F
            );
         return new TerminalTransform((float)screen2.width * ((float)1 - amount) / (float)2, (float)screen2.height * ((float)1 - amount) / (float)2, amount);
      }
   }

   public final Integer resolveTerminalSession(TerminalStateTracker terminalStateTracker, double doubleVal, double doubleVal2) {
      TerminalSolution terminalSolution = TerminalSolverFeature.INSTANCE.resolveTerminalSolution(terminalStateTracker);
      if (!terminalSolution.isValid()) {
         return null;
      } else if (TerminalSolverFeature.INSTANCE.getDisplay() == 1) {
         TerminalLayoutCalculator.Layout layout = TerminalLayoutCalculator.INSTANCE.resolveLayout(terminalStateTracker, terminalSolution);
         Iterable cells = layout.getCells();
         Iterator it = cells.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               TerminalRect terminalRect = (TerminalRect)item;
               if (!terminalRect.isDistance(layout.getTransform().toLocalX(doubleVal), layout.getTransform().toLocalY(doubleVal2))) {
                  continue;
               }

               obj = item;
               break;
            }

         return (TerminalRect)obj != null ? ((TerminalRect)obj).getSlot() : null;
      } else {
         Screen screen = MinecraftAccessor.getInstance().gui.screen();
         Object abstractContainerScreen = screen instanceof AbstractContainerScreen ? screen : null;
         if (!(screen instanceof AbstractContainerScreen)) {
            return null;
         } else {
            AbstractContainerScreen abstractContainerScreen2 = ((AbstractContainerScreen) abstractContainerScreen);
            AbstractContainerScreenAccessor abstractContainerScreenAccessor = (AbstractContainerScreenAccessor)abstractContainerScreen2;
            TerminalTransform terminalTransform = this.resolveScreenTransform(terminalStateTracker);
            double value = terminalTransform.toLocalX(doubleVal) - (double)abstractContainerScreenAccessor.nebulaClient$getLeftPos();
            double value2 = terminalTransform.toLocalY(doubleVal2) - (double)abstractContainerScreenAccessor.nebulaClient$getTopPos();
            Iterable iterable = CollectionsKt.take(abstractContainerScreen2.getMenu().slots, terminalStateTracker.getServerBoard().getCells().size());
            Iterator it2 = iterable.iterator();

            abstractContainerScreen = null;
            while (it2.hasNext()) {
                  Object item2 = it2.next();
                  Slot slot = (Slot)item2;
                  if (!new TerminalRect(slot.index, slot.x, slot.y, 16).isDistance(value, value2)) {
                     continue;
                  }

                  abstractContainerScreen = item2;
                  break;
               }

            Object slot2 = (abstractContainerScreen);
            return slot2 != null ? ((Slot) slot2).index : null;
         }
      }
   }

   public final Integer resolveTerminalSessionAlt(TerminalStateTracker terminalStateTracker, TerminalSolution terminalSolution, int idx) {
      MelodyState melody = terminalSolution.getMelody();
      if (melody != null) {
         MelodyState melodyState = melody;
         if (idx == melodyState.getRow() * 9 + melodyState.getPointer()) {
            return TerminalSolverFeature.INSTANCE.getPointerColor().getRGB();
         }

         if (idx % 9 == melodyState.getTarget()) {
            int index = idx % 9;
            if ((1 <= index) && (index < 6)) {
               return TerminalSolverFeature.INSTANCE.getTargetColor().getRGB();
            }
         }
      }

      Integer intVal = (Integer)terminalSolution.getClicks().get(idx);
      if (intVal != null) {
         int index2 = intVal;
         if (terminalStateTracker.getTerminalType() == FloorSevenTerminalType.RUBIX && index2 < 0) {
            return TerminalSolverFeature.INSTANCE.getReverseColor().getRGB();
         } else if (terminalStateTracker.getTerminalType() == FloorSevenTerminalType.NUMBERS) {
            return switch (CollectionsKt.indexOf(terminalSolution.getClicks().keySet(), Integer.valueOf(idx))) {
               case 0 -> TerminalSolverFeature.INSTANCE.getSolutionColor().getRGB();
               case 1 -> TerminalSolverFeature.INSTANCE.getNextColor().getRGB();
               case 2 -> TerminalSolverFeature.INSTANCE.getThirdColor().getRGB();
               default -> null;
            };
         } else {
            return TerminalSolverFeature.INSTANCE.getSolutionColor().getRGB();
         }
      } else {
         return null;
      }
   }

   public final String formatText(TerminalStateTracker terminalStateTracker, TerminalSolution terminalSolution, int idx) {
      if (!TerminalSolverFeature.INSTANCE.getLabels()) {
         return null;
      } else {
         return switch (terminalStateTracker.getTerminalType()) {
            case NUMBERS -> {
               String str = String.valueOf(((TerminalCell)terminalStateTracker.getServerBoard().getCells().get(idx)).getCount());
               yield terminalSolution.getClicks().containsKey(idx) ? str : null;
            }
            case RUBIX -> {
               Integer intVal = (Integer)terminalSolution.getClicks().get(idx);
               if (intVal != null) {
                  int index = intVal.intValue();
                  yield index > 0 ? "+" + index : String.valueOf(index);
               } else {
                  yield null;
               }
            }
            case MELODY -> {
               String text;
               boolean flag;
               label51: {
                  text = String.valueOf(idx / 9);
                  if (idx % 9 == 7) {
                     int index2 = TerminalPuzzleSolver.INSTANCE.resolveTerminalBoard(terminalStateTracker.getServerBoard());
                     int index3 = idx / 9;
                     if ((1 <= index3) && (index3 <= index2)) {
                        flag = true;
                        break label51;
                     }
                  }

                  flag = false;
               }

               yield flag ? text : null;
            }
            default -> null;
         };
      }
   }

   
}
