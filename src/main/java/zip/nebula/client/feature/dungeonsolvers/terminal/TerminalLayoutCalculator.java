package zip.nebula.client.feature.dungeonsolvers.terminal;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.ranges.RangesKt;
import net.minecraft.client.gui.screens.Screen;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class TerminalLayoutCalculator {
   public static final TerminalLayoutCalculator INSTANCE = new TerminalLayoutCalculator();

   public final TerminalLayoutCalculator.Layout resolveLayout(TerminalStateTracker terminalStateTracker, TerminalSolution terminalSolution) {
      List boardSlots = terminalSolution.getBoardSlots();
      Iterator it = boardSlots.iterator();
      Comparable comparable;
      if (!it.hasNext()) {
         comparable = null;
      } else {
         int idx = ((Number)it.next()).intValue();
         int index = 0;
         Comparable comparable2 = idx % 9;

         while (it.hasNext()) {
            index = ((Number)it.next()).intValue();
            Comparable comparable3 = index % 9;
            if (comparable2.compareTo(comparable3) > 0) {
               comparable2 = comparable3;
            }
         }

         comparable = comparable2;
      }

      int index2 = (Integer)comparable != null ? (Integer)comparable : 0;
      Iterator it2 = boardSlots.iterator();
      if (!it2.hasNext()) {
         comparable = null;
      } else {
         int index3 = ((Number)it2.next()).intValue();
         int index4 = 0;
         Comparable comparable4 = index3 / 9;

         while (it2.hasNext()) {
            index4 = ((Number)it2.next()).intValue();
            Comparable comparable5 = index4 / 9;
            if (comparable4.compareTo(comparable5) > 0) {
               comparable4 = comparable5;
            }
         }

         comparable = comparable4;
      }

      int index5 = (Integer)comparable != null ? (Integer)comparable : 0;
      Iterator it3 = boardSlots.iterator();
      if (!it3.hasNext()) {
         comparable = null;
      } else {
         int index6 = ((Number)it3.next()).intValue();
         int index7 = 0;
         Comparable comparable6 = index6 % 9;

         while (it3.hasNext()) {
            index7 = ((Number)it3.next()).intValue();
            Comparable comparable7 = index7 % 9;
            if (comparable6.compareTo(comparable7) < 0) {
               comparable6 = comparable7;
            }
         }

         comparable = comparable6;
      }

      int index8 = (Integer)comparable != null ? (Integer)comparable : 0;
      Iterator it4 = boardSlots.iterator();
      if (!it4.hasNext()) {
         comparable = null;
      } else {
         int index9 = ((Number)it4.next()).intValue();
         int index10 = 0;
         Comparable comparable8 = index9 / 9;

         while (it4.hasNext()) {
            index10 = ((Number)it4.next()).intValue();
            Comparable comparable9 = index10 / 9;
            if (comparable8.compareTo(comparable9) < 0) {
               comparable8 = comparable9;
            }
         }

         comparable = comparable8;
      }

      int index11 = (Integer)comparable != null ? (Integer)comparable : 0;
      int index12 = 24 + TerminalSolverFeature.INSTANCE.getGap().intValue();
      int index13 = (index8 - index2 + 1) * index12 - TerminalSolverFeature.INSTANCE.getGap().intValue() + 20;
      int index14 = (index11 - index5 + 1) * index12 - TerminalSolverFeature.INSTANCE.getGap().intValue() + 36;
      Screen screen = MinecraftAccessor.getInstance().gui.screen();
      float amount = RangesKt.coerceAtLeast(
         Math.min(
            TerminalRenderHelper.INSTANCE.resolveTerminalSession(terminalStateTracker), Math.min(((float)screen.width - 12.0F) / (float)index13, ((float)screen.height - 12.0F) / (float)index14)
         ),
         0.1F
      );
      TerminalTransform terminalTransform = new TerminalTransform(
         ((float)screen.width - (float)index13 * amount) / (float)2, ((float)screen.height - (float)index14 * amount) / (float)2, amount
      );
      Iterable iterable = boardSlots;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         int index15 = ((Number)item).intValue();
         list.add(new TerminalRect(index15, 10 + (index15 % 9 - index2) * index12, 26 + (index15 / 9 - index5) * index12, 24));
      }

      List list2 = (List)list;
      return new TerminalLayoutCalculator.Layout(terminalTransform, list2, index13, index14);
   }

   public static final class Layout {
      public final TerminalTransform transform;
      public final List cells;
      public final int width;
      public final int height;
      @JvmField
      public static final int COMPOSE_STABILITY = 8;

      public Layout(TerminalTransform transform2, List cells2, int width2, int height2) {
         this.transform = transform2;
         this.cells = cells2;
         this.width = width2;
         this.height = height2;
      }

      public final TerminalTransform getTransform() {
         return this.transform;
      }

      public final List getCells() {
         return this.cells;
      }

      public final int getWidth() {
         return this.width;
      }

      public final int getHeight() {
         return this.height;
      }

      @Override
      public String toString() {
         int height2 = this.height;
         int width2 = this.width;
         List cells2 = this.cells;
         TerminalTransform transform2 = this.transform;
         return "Layout(transform=" + transform2 + ", cells=" + cells2 + ", width=" + width2 + ", height=" + height2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.transform.hashCode();
         idx = idx * 31 + this.cells.hashCode();
         idx = idx * 31 + Integer.hashCode(this.width);
         return idx * 31 + Integer.hashCode(this.height);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof TerminalLayoutCalculator.Layout)) {
            return false;
         } else {
            TerminalLayoutCalculator.Layout layout = (TerminalLayoutCalculator.Layout)other;
            if (!Objects.equals(this.transform, layout.transform)) {
               return false;
            } else if (!Objects.equals(this.cells, layout.cells)) {
               return false;
            } else {
               return !(this.width != layout.width) && (this.height == layout.height);
            }
         }
      }
   }
}
