package zip.nebula.client.ui.hud.layout;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.geometry.Rect;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.ui.widget.core.AlignmentAnchor;

import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class HudSnapSolver {
   public static final HudSnapSolver INSTANCE = new HudSnapSolver();

   public final SnapResult computeSnap(Rect rect, List list, long longVal, float floatVal, float floatVal2, Set set, Set set2) {
      float left = rect.getLeft();
      float right = rect.getRight();
      int idx = (int)(longVal >> 32);
      int index = 0;
      float amount = Float.intBitsToFloat(idx);
      Iterable iterable = list;
      float amount2 = amount;
      float amount3 = right;
      float amount4 = left;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         Rect rect2 = (Rect)item;
         list2.add(
            new HudSnapSolver.AxisBounds(
               rect2.getLeft(), rect2.getRight(), INSTANCE.rangesOverlapWithMargin(rect.getTop(), rect.getBottom(), rect2.getTop(), rect2.getBottom(), floatVal)
            )
         );
      }

      List list3 = (List)list2;
      Pair pair = this.solveAxisSnap(amount4, amount3, amount2, set, list3, floatVal, floatVal2);
      left = rect.getTop();
      right = rect.getBottom();
      index = (int)(longVal & 4294967295L);
      amount = Float.intBitsToFloat(index);
      Iterable iterable2 = list;
      amount2 = amount;
      amount3 = right;
      amount4 = left;
      Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

      for (Object item2 : iterable2) {
         Rect rect3 = (Rect)item2;
         list4.add(
            new HudSnapSolver.AxisBounds(
               rect3.getTop(), rect3.getBottom(), INSTANCE.rangesOverlapWithMargin(rect.getLeft(), rect.getRight(), rect3.getLeft(), rect3.getRight(), floatVal)
            )
         );
      }

      list3 = (List)list4;
      Pair pair2 = this.solveAxisSnap(amount4, amount3, amount2, set2, list3, floatVal, floatVal2);
      float amount5 = KotlinReflectBridge.unboxFloat(pair.getFirst());
      float amount6 = KotlinReflectBridge.unboxFloat(pair2.getFirst());
      long val = (long)Float.floatToRawIntBits(amount5);
      long val2 = (long)Float.floatToRawIntBits(amount6);
      return new SnapResult(
         ComposeUnits.offset(val << 32 | val2 & 4294967295L), (List)pair.getSecond(), (List)pair2.getSecond(), null
      );
   }

   private Pair solveAxisSnap(float floatVal, float floatVal2, float floatVal3, Set set, List list, float floatVal4, float floatVal5) {
      float amount = (floatVal + floatVal2) / 2.0F;
      Object collection = CollectionsKt.listOf(Float.valueOf(floatVal3 / 2.0F));
      Iterable iterable = list;
      Collection collection2 = ((Collection) collection);
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         HudSnapSolver.AxisBounds axisBounds = (HudSnapSolver.AxisBounds)item;
         list2.add(axisBounds.getCenter());
      }

      List list3 = CollectionsKt.plus(collection2, (List)list2);
      List listBuilder = CollectionsKt.createListBuilder();
      List list4 = listBuilder;
      if (set.contains(AlignmentAnchor.Start)) {
         listBuilder.add(new HudSnapSolver.SnapCandidate(floatVal, 0.0F));
         Iterable iterable2 = list3;

         for (Object item2 : iterable2) {
            float amount2 = KotlinReflectBridge.unboxFloat(item2);
            list4.add(new HudSnapSolver.SnapCandidate(floatVal, amount2));
         }

         Iterable iterable3 = list;

         for (Object item3 : iterable3) {
            HudSnapSolver.AxisBounds axisBounds2 = (HudSnapSolver.AxisBounds)item3;
            list4.add(new HudSnapSolver.SnapCandidate(floatVal, axisBounds2.getStart()));
            if (axisBounds2.isOverlapping()) {
               list4.add(new HudSnapSolver.SnapCandidate(floatVal, axisBounds2.getEnd() + floatVal5));
            }
         }
      }

      if (set.contains(AlignmentAnchor.End)) {
         list4.add(new HudSnapSolver.SnapCandidate(floatVal2, floatVal3));
         Iterable iterable4 = list3;

         for (Object item4 : iterable4) {
            float amount3 = KotlinReflectBridge.unboxFloat(item4);
            list4.add(new HudSnapSolver.SnapCandidate(floatVal2, amount3));
         }

         Iterable iterable5 = list;

         for (Object item5 : iterable5) {
            HudSnapSolver.AxisBounds axisBounds3 = (HudSnapSolver.AxisBounds)item5;
            list4.add(new HudSnapSolver.SnapCandidate(floatVal2, axisBounds3.getEnd()));
            if (axisBounds3.isOverlapping()) {
               list4.add(new HudSnapSolver.SnapCandidate(floatVal2, axisBounds3.getStart() - floatVal5));
            }
         }
      }

      if (set.contains(AlignmentAnchor.Center)) {
         list4.add(new HudSnapSolver.SnapCandidate(amount, floatVal3 / 2.0F));
         Iterable iterable6 = list;

         for (Object item6 : iterable6) {
            HudSnapSolver.AxisBounds axisBounds4 = (HudSnapSolver.AxisBounds)item6;
            list4.add(new HudSnapSolver.SnapCandidate(amount, axisBounds4.getCenter()));
         }
      }

      List list5 = CollectionsKt.build(listBuilder);
      Iterable iterable7 = list5;
      Iterator it = iterable7.iterator();
      if (!it.hasNext()) {
         collection = null;
      } else {
         Object obj = it.next();
         if (!it.hasNext()) {
            collection = obj;
         } else {
            HudSnapSolver.SnapCandidate snapCandidate = (HudSnapSolver.SnapCandidate)obj;
            float amount4 = Math.abs(snapCandidate.getTarget() - snapCandidate.getEdge());

            do {
               Object item9 = it.next();
               HudSnapSolver.SnapCandidate snapCandidate2 = (HudSnapSolver.SnapCandidate)item9;
               float amount5 = Math.abs(snapCandidate2.getTarget() - snapCandidate2.getEdge());
               if (Float.compare(amount4, amount5) > 0) {
                  obj = item9;
                  amount4 = amount5;
               }
            } while (it.hasNext());

            collection = obj;
         }
      }

      Object snapCandidate3 = (collection);
      if (snapCandidate3 != null) {
         HudSnapSolver.SnapCandidate snapCandidate4 = Math.abs(((HudSnapSolver.SnapCandidate) snapCandidate3).getTarget() - ((HudSnapSolver.SnapCandidate) snapCandidate3).getEdge()) <= floatVal4 ? ((HudSnapSolver.SnapCandidate) snapCandidate3) : null;
         if (snapCandidate4 != null) {
            float amount6 = snapCandidate4.getTarget() - snapCandidate4.getEdge();
            Iterable iterable8 = list5;
            Collection list6 = new ArrayList();

            for (Object item7 : iterable8) {
               HudSnapSolver.SnapCandidate snapCandidate5 = (HudSnapSolver.SnapCandidate)item7;
               if (Math.abs(snapCandidate5.getTarget() - (snapCandidate5.getEdge() + amount6)) < 0.5F) {
                  list6.add(item7);
               }
            }

            Iterable iterable9 = (List)list6;
            list6 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable9, 10));

            for (Object item8 : iterable9) {
               HudSnapSolver.SnapCandidate snapCandidate6 = (HudSnapSolver.SnapCandidate)item8;
               list6.add(snapCandidate6.getTarget());
            }

            List list7 = CollectionsKt.distinct((List)list6);
            return TuplesKt.to(amount6, list7);
         }
      }

      return TuplesKt.to(0.0F, CollectionsKt.emptyList());
   }

   private boolean rangesOverlapWithMargin(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5) {
      return floatVal < floatVal4 + floatVal5 && floatVal3 < floatVal2 + floatVal5;
   }

   public static final class SnapCandidate {
      public final float edge;
      public final float target;

      public SnapCandidate(float edge2, float target2) {
         this.edge = edge2;
         this.target = target2;
      }

      public final float getEdge() {
         return this.edge;
      }

      public final float getTarget() {
         return this.target;
      }
   }

   public static final class AxisBounds {
      public final float start;
      public final float end;
      public final boolean overlapping;

      public AxisBounds(float start2, float end2, boolean overlapping2) {
         this.start = start2;
         this.end = end2;
         this.overlapping = overlapping2;
      }

      public final float getStart() {
         return this.start;
      }

      public final float getEnd() {
         return this.end;
      }

      public final boolean isOverlapping() {
         return this.overlapping;
      }

      public final float getCenter() {
         return (this.start + this.end) / 2.0F;
      }
   }
}
