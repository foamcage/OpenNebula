package zip.nebula.client.ui.hud.layout;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.ProvidableCompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.IntrinsicMeasureScope;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.ui.compose.adapter.MeasurePolicyAdapter;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
public final class HudResizeLayout {
   public static final ProvidableCompositionLocal LOCAL_HUD_RESIZE_STATE = CompositionLocalKt.staticCompositionLocalOf(((kotlin.jvm.functions.Function0) HudResizeLayout::defaultHudResizeState));

   public static final void hudResizeContainer(Modifier modifier, Alignment alignment, Function3 content, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(1236217373);
      int index = idx;
      if ((defaultFlags & 1) != 0) {
         index = idx | 6;
      } else if ((idx & 6) == 0) {
         index = idx | (composer2.changed(modifier) ? 4 : 2);
      }

      if ((defaultFlags & 2) != 0) {
         index |= 48;
      } else if ((idx & 48) == 0) {
         index |= composer2.changed(alignment) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= composer2.changedInstance(content) ? 256 : 128;
      }

      if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
         if ((defaultFlags & 1) != 0) {
            modifier = Modifier.Companion;
         }

         if ((defaultFlags & 2) != 0) {
            alignment = Alignment.Companion.getTopStart();
         }

         Object remembered = ComposeStateUtils.remember(composer2, () -> HudResizeLayout.WrapMaxMeasurePolicy.INSTANCE);

         MeasurePolicy measurePolicy2 = (MeasurePolicy)remembered;
         int index2 = 384 | 112 & index << 3;
         int index3 = 896 & index2 << 6;
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier);
         Modifier modifier3 = ComposeUiReflectBridge.SizeKt_wrapContentSize$default(Modifier.Companion, null, true, 1, null);
         int index4 = 6 | 112 & index | 7168 & index << 3;
         boolean matched = false;
         MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(alignment, matched);
         int index5 = 112 & index4 << 3;
         int index6 = 896 & index5 << 6;
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier3);
         content.invoke(BoxScopeInstance.INSTANCE, composer2, 6 | 112 & index4 >> 6);
         composer2.endNode();
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured1 = modifier;
         final androidx.compose.ui.Alignment captured2 = alignment;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HudResizeLayout.recomposeHudResizeContainer(captured1, captured2, content, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final ProvidableCompositionLocal getLOCAL_HUD_RESIZE_STATE() {
      return LOCAL_HUD_RESIZE_STATE;
   }

   public static final Unit recomposeHudResizeContainer(Modifier modifier, Alignment alignment, Function3 content, int idx, int index, Composer composer, int changed) {
      hudResizeContainer(modifier, alignment, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final HudResizeState defaultHudResizeState() {
      return HudResizeState.COMPANION.getDefault();
   }

   public static final class WrapMaxMeasurePolicy extends MeasurePolicyAdapter {
      public static final HudResizeLayout.WrapMaxMeasurePolicy INSTANCE = new HudResizeLayout.WrapMaxMeasurePolicy();

      @Override
      public int minIntrinsicWidth(IntrinsicMeasureScope intrinsicMeasureScope, List list, int idx) {
         return super.minIntrinsicWidth(intrinsicMeasureScope, list, idx);
      }

      @Override
      public int minIntrinsicHeight(IntrinsicMeasureScope intrinsicMeasureScope, List list, int idx) {
         return super.minIntrinsicHeight(intrinsicMeasureScope, list, idx);
      }

      @Override
      public int maxIntrinsicWidth(IntrinsicMeasureScope intrinsicMeasureScope, List list, int idx) {
         return super.maxIntrinsicWidth(intrinsicMeasureScope, list, idx);
      }

      @Override
      public int maxIntrinsicHeight(IntrinsicMeasureScope intrinsicMeasureScope, List list, int idx) {
         return super.maxIntrinsicHeight(intrinsicMeasureScope, list, idx);
      }

      public final MeasureResult measure_3p2s80s(MeasureScope measureScope, List list, long longVal) {
         Iterable iterable = list;
         int idx = 0;
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            Measurable measurable = (Measurable)item;
            list2.add(ComposeLayout.measure(measurable, ComposeTextUnitReflectBridge.Constraints_copy_Zbe2FdA$default(longVal, 0, 0, 0, 0, 10, null)));
         }

         List list3 = (List)list2;
         Iterator it = list3.iterator();
         Comparable comparable;
         if (!it.hasNext()) {
            comparable = null;
         } else {
            Placeable placeable = (Placeable)it.next();
            Comparable width = placeable.getWidth();

            while (it.hasNext()) {
               Placeable placeable2 = (Placeable)it.next();
               Comparable width2 = placeable2.getWidth();
               if (width.compareTo(width2) < 0) {
                  width = width2;
               }
            }

            comparable = width;
         }

         int index = (Integer)comparable != null ? (Integer)comparable : 0;
         Iterator it2 = list3.iterator();
         if (!it2.hasNext()) {
            comparable = null;
         } else {
            Placeable placeable3 = (Placeable)it2.next();
            Comparable height = placeable3.getHeight();

            while (it2.hasNext()) {
               Placeable placeable4 = (Placeable)it2.next();
               Comparable height2 = placeable4.getHeight();
               if (height.compareTo(height2) < 0) {
                  height = height2;
               }
            }

            comparable = height;
         }

         idx = (Integer)comparable != null ? (Integer)comparable : 0;
         return ComposeLayout.layout(measureScope, index, idx, null, ((kotlin.jvm.functions.Function1) placementScope -> HudResizeLayout.WrapMaxMeasurePolicy.placeChildrenAtOrigin(list3, (androidx.compose.ui.layout.Placeable.PlacementScope) placementScope)), 4);
      }

      public static final Unit placeChildrenAtOrigin(List list, PlacementScope placementScope) {
         Iterable iterable = list;

         for (Object item : iterable) {
            Placeable placeable = (Placeable)item;
            ComposeLayout.place(placementScope, placeable, 0, 0, 0.0F, 4);
         }

         return Unit.INSTANCE;
      }
   }
}
