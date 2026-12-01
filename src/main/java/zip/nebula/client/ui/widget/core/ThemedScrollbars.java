package zip.nebula.client.ui.widget.core;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.ScrollbarStyle;
import androidx.compose.foundation.Scrollbar_desktopKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.grid.LazyGridState;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.foundation.v2.ScrollbarAdapter;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import kotlin.Unit;
import zip.nebula.client.ui.theme.ThemeColors;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class ThemedScrollbars {
   private static final ScrollbarStyle rememberThemedScrollbarStyle(Composer composer, int idx) {
      ScrollbarStyle scrollbarStyle = Scrollbar_desktopKt.defaultScrollbarStyle();
      long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.divider(composer, 6), 0.4F);
      long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer, 6), 0.8F);
      byte sizeDp = 6;
      float dpSize = ComposeUnits.dp((float)sizeDp);
      RoundedCornerShape circleShape = RoundedCornerShapeKt.getCircleShape();
      return ComposeUiReflectBridge.ScrollbarStyle_copy_XnHIR_E$default(scrollbarStyle, 0.0F, dpSize, circleShape, 200, color, color2, 1, null);
   }

   public static final Unit recomposeHorizontalLazyListScrollbarEarly(
      BoxScope boxScope, LazyListState lazyListState, Modifier modifier, Alignment alignment, float floatVal, float floatVal2, float floatVal3, int idx, int index, Composer composer, int changed
   ) {
      renderHorizontalLazyListScrollbar(boxScope, lazyListState, modifier, alignment, floatVal, floatVal2, floatVal3, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final Unit recomposeVerticalScrollStateBarEarly(
      BoxScope boxScope, ScrollState scrollState, Modifier modifier, Alignment alignment, float floatVal, float floatVal2, int idx, int index, Composer composer, int changed
   ) {
      renderVerticalScrollStateBar(boxScope, scrollState, modifier, alignment, floatVal, floatVal2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final void renderVerticalScrollStateBar(
      BoxScope boxScope, ScrollState scrollState, Modifier modifier, Alignment alignment, float floatVal, float floatVal2, Composer composer2, int idx, int defaultFlags
   ) {
      composer2 = composer2.startRestartGroup(2061540295);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(boxScope) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(scrollState) ? 32 : 16;
      }

      if ((defaultFlags & 2) != 0) {
         index |= 384;
      } else if ((idx & 384) == 0) {
         index |= composer2.changed(modifier) ? 256 : 128;
      }

      if ((defaultFlags & 4) != 0) {
         index |= 3072;
      } else if ((idx & 3072) == 0) {
         index |= composer2.changed(alignment) ? 2048 : 1024;
      }

      if ((defaultFlags & 8) != 0) {
         index |= 24576;
      } else if ((idx & 24576) == 0) {
         index |= composer2.changed(floatVal) ? 16384 : 8192;
      }

      if ((defaultFlags & 16) != 0) {
         index |= 196608;
      } else if ((idx & 196608) == 0) {
         index |= composer2.changed(floatVal2) ? 131072 : 65536;
      }

      if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
         if ((defaultFlags & 2) != 0) {
            modifier = Modifier.Companion;
         }

         if ((defaultFlags & 4) != 0) {
            alignment = Alignment.Companion.getCenterEnd();
         }

         if ((defaultFlags & 8) != 0) {
            byte sizeDp = 4;
            floatVal = ComposeUnits.dp((float)sizeDp);
         }

         if ((defaultFlags & 16) != 0) {
            byte sizeDp2 = 4;
            floatVal2 = ComposeUnits.dp((float)sizeDp2);
         }

         if (scrollState.getMaxValue() == 0) {
            ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
            if (scopeUpdateScope != null) {
               final androidx.compose.ui.Modifier captured1 = modifier;
               final androidx.compose.ui.Alignment captured2 = alignment;
               final float captured3 = floatVal;
               final float captured4 = floatVal2;
               scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ThemedScrollbars.recomposeVerticalScrollStateBar(boxScope, scrollState, captured1, captured2, captured3, captured4, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
            }

            return;
         }

         ScrollbarAdapter scrollbarAdapter = Scrollbar_desktopKt.rememberScrollbarAdapter2(scrollState, composer2, 14 & index >> 3);
         Scrollbar_desktopKt.VerticalScrollbar(
            scrollbarAdapter,
            ComposeLayout.paddingHV(ComposeLayout.fillMaxHeight(boxScope.align(modifier, alignment), 0.0F, 1), floatVal2, floatVal),
            false,
            rememberThemedScrollbarStyle(composer2, 0),
            null,
            composer2,
            0,
            20
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
      if (scopeUpdateScope2 != null) {
         final androidx.compose.ui.Modifier captured5 = modifier;
         final androidx.compose.ui.Alignment captured6 = alignment;
         final float captured7 = floatVal;
         final float captured8 = floatVal2;
         scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ThemedScrollbars.recomposeVerticalScrollStateBarEarly(boxScope, scrollState, captured5, captured6, captured7, captured8, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit recomposeVerticalScrollStateBar(
      BoxScope boxScope, ScrollState scrollState, Modifier modifier, Alignment alignment, float floatVal, float floatVal2, int idx, int index, Composer composer, int changed
   ) {
      renderVerticalScrollStateBar(boxScope, scrollState, modifier, alignment, floatVal, floatVal2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final void renderVerticalLazyListScrollbar(
      BoxScope boxScope, LazyListState lazyListState, Modifier modifier, Alignment alignment, float floatVal, float floatVal2, ScrollbarStyle scrollbarStyle, Composer composer2, int idx, int defaultFlags
   ) {
      composer2 = composer2.startRestartGroup(-1235399529);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(boxScope) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(lazyListState) ? 32 : 16;
      }

      if ((defaultFlags & 2) != 0) {
         index |= 384;
      } else if ((idx & 384) == 0) {
         index |= composer2.changed(modifier) ? 256 : 128;
      }

      if ((defaultFlags & 4) != 0) {
         index |= 3072;
      } else if ((idx & 3072) == 0) {
         index |= composer2.changed(alignment) ? 2048 : 1024;
      }

      if ((defaultFlags & 8) != 0) {
         index |= 24576;
      } else if ((idx & 24576) == 0) {
         index |= composer2.changed(floatVal) ? 16384 : 8192;
      }

      if ((defaultFlags & 16) != 0) {
         index |= 196608;
      } else if ((idx & 196608) == 0) {
         index |= composer2.changed(floatVal2) ? 131072 : 65536;
      }

      if ((defaultFlags & 32) != 0) {
         index |= 1572864;
      } else if ((idx & 1572864) == 0) {
         index |= composer2.changed(scrollbarStyle) ? 1048576 : 524288;
      }

      if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
         if ((defaultFlags & 2) != 0) {
            modifier = Modifier.Companion;
         }

         if ((defaultFlags & 4) != 0) {
            alignment = Alignment.Companion.getCenterEnd();
         }

         if ((defaultFlags & 8) != 0) {
            byte sizeDp = 4;
            floatVal = ComposeUnits.dp((float)sizeDp);
         }

         if ((defaultFlags & 16) != 0) {
            byte sizeDp2 = 4;
            floatVal2 = ComposeUnits.dp((float)sizeDp2);
         }

         if ((defaultFlags & 32) != 0) {
            scrollbarStyle = null;
         }

         ScrollbarAdapter scrollbarAdapter = Scrollbar_desktopKt.rememberScrollbarAdapter2(lazyListState, composer2, 14 & index >> 3);
         Modifier modifier2 = ComposeLayout.paddingHV(ComposeLayout.fillMaxHeight(boxScope.align(modifier, alignment), 0.0F, 1), floatVal2, floatVal);
         ScrollbarStyle scrollbarStyle2;
         if (scrollbarStyle == null) {
            composer2.startReplaceGroup(-1807956045);
            ScrollbarStyle scrollbarStyle3 = rememberThemedScrollbarStyle(composer2, 0);
            composer2.endReplaceGroup();
            scrollbarStyle2 = scrollbarStyle3;
         } else {
            composer2.startReplaceGroup(-1807956324);
            composer2.endReplaceGroup();
            scrollbarStyle2 = scrollbarStyle;
         }

         Scrollbar_desktopKt.VerticalScrollbar(scrollbarAdapter, modifier2, false, scrollbarStyle2, null, composer2, 0, 20);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured9 = modifier;
         final androidx.compose.ui.Alignment captured10 = alignment;
         final float captured11 = floatVal;
         final float captured12 = floatVal2;
         final androidx.compose.foundation.ScrollbarStyle captured13 = scrollbarStyle;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ThemedScrollbars.recomposeVerticalLazyListScrollbar(boxScope, lazyListState, captured9, captured10, captured11, captured12, captured13, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit recomposeAutoVerticalLazyListScrollbarEarly(BoxScope boxScope, LazyListState lazyListState, int idx, Composer composer, int changed) {
      renderAutoVerticalLazyListScrollbar(boxScope, lazyListState, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final void renderHorizontalLazyListScrollbar(
      BoxScope boxScope, LazyListState lazyListState, Modifier modifier, Alignment alignment, float floatVal, float floatVal2, float floatVal3, Composer composer2, int idx, int defaultFlags
   ) {
      composer2 = composer2.startRestartGroup(-693193702);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(boxScope) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(lazyListState) ? 32 : 16;
      }

      if ((defaultFlags & 2) != 0) {
         index |= 384;
      } else if ((idx & 384) == 0) {
         index |= composer2.changed(modifier) ? 256 : 128;
      }

      if ((defaultFlags & 4) != 0) {
         index |= 3072;
      } else if ((idx & 3072) == 0) {
         index |= composer2.changed(alignment) ? 2048 : 1024;
      }

      if ((defaultFlags & 8) != 0) {
         index |= 24576;
      } else if ((idx & 24576) == 0) {
         index |= composer2.changed(floatVal) ? 16384 : 8192;
      }

      if ((defaultFlags & 16) != 0) {
         index |= 196608;
      } else if ((idx & 196608) == 0) {
         index |= composer2.changed(floatVal2) ? 131072 : 65536;
      }

      if ((defaultFlags & 32) != 0) {
         index |= 1572864;
      } else if ((idx & 1572864) == 0) {
         index |= composer2.changed(floatVal3) ? 1048576 : 524288;
      }

      if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
         if ((defaultFlags & 2) != 0) {
            modifier = Modifier.Companion;
         }

         if ((defaultFlags & 4) != 0) {
            alignment = Alignment.Companion.getBottomCenter();
         }

         if ((defaultFlags & 8) != 0) {
            byte sizeDp = 2;
            floatVal = ComposeUnits.dp((float)sizeDp);
         }

         if ((defaultFlags & 16) != 0) {
            byte sizeDp2 = 4;
            floatVal2 = ComposeUnits.dp((float)sizeDp2);
         }

         if ((defaultFlags & 32) != 0) {
            byte sizeDp3 = 4;
            floatVal3 = ComposeUnits.dp((float)sizeDp3);
         }

         if (!lazyListState.getCanScrollForward() && !lazyListState.getCanScrollBackward()) {
            ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
            if (scopeUpdateScope != null) {
               final androidx.compose.ui.Modifier captured14 = modifier;
               final androidx.compose.ui.Alignment captured15 = alignment;
               final float captured16 = floatVal;
               final float captured17 = floatVal2;
               final float captured18 = floatVal3;
               scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ThemedScrollbars.recomposeHorizontalLazyListScrollbarEarly(boxScope, lazyListState, captured14, captured15, captured16, captured17, captured18, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
            }

            return;
         }

         ScrollbarAdapter scrollbarAdapter = Scrollbar_desktopKt.rememberScrollbarAdapter2(lazyListState, composer2, 14 & index >> 3);
         Scrollbar_desktopKt.HorizontalScrollbar(
            scrollbarAdapter,
            ComposeLayout.paddingHV(ComposeLayout.fillMaxWidth(boxScope.align(modifier, alignment), 0.0F, 1), floatVal2, floatVal),
            false,
            ComposeUiReflectBridge.ScrollbarStyle_copy_XnHIR_E$default(rememberThemedScrollbarStyle(composer2, 0), 0.0F, floatVal3, null, 0, 0L, 0L, 61, null),
            null,
            composer2,
            0,
            20
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
      if (scopeUpdateScope2 != null) {
         final androidx.compose.ui.Modifier captured19 = modifier;
         final androidx.compose.ui.Alignment captured20 = alignment;
         final float captured21 = floatVal;
         final float captured22 = floatVal2;
         final float captured23 = floatVal3;
         scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ThemedScrollbars.recomposeHorizontalLazyListScrollbar(boxScope, lazyListState, captured19, captured20, captured21, captured22, captured23, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit recomposeHorizontalLazyListScrollbar(
      BoxScope boxScope, LazyListState lazyListState, Modifier modifier, Alignment alignment, float floatVal, float floatVal2, float floatVal3, int idx, int index, Composer composer, int changed
   ) {
      renderHorizontalLazyListScrollbar(boxScope, lazyListState, modifier, alignment, floatVal, floatVal2, floatVal3, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final void renderVerticalLazyGridScrollbar(
      BoxScope boxScope, LazyGridState lazyGridState, Modifier modifier, Alignment alignment, float floatVal, float floatVal2, Composer composer2, int idx, int defaultFlags
   ) {
      composer2 = composer2.startRestartGroup(-112167526);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(boxScope) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(lazyGridState) ? 32 : 16;
      }

      if ((defaultFlags & 2) != 0) {
         index |= 384;
      } else if ((idx & 384) == 0) {
         index |= composer2.changed(modifier) ? 256 : 128;
      }

      if ((defaultFlags & 4) != 0) {
         index |= 3072;
      } else if ((idx & 3072) == 0) {
         index |= composer2.changed(alignment) ? 2048 : 1024;
      }

      if ((defaultFlags & 8) != 0) {
         index |= 24576;
      } else if ((idx & 24576) == 0) {
         index |= composer2.changed(floatVal) ? 16384 : 8192;
      }

      if ((defaultFlags & 16) != 0) {
         index |= 196608;
      } else if ((idx & 196608) == 0) {
         index |= composer2.changed(floatVal2) ? 131072 : 65536;
      }

      if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
         if ((defaultFlags & 2) != 0) {
            modifier = Modifier.Companion;
         }

         if ((defaultFlags & 4) != 0) {
            alignment = Alignment.Companion.getCenterEnd();
         }

         if ((defaultFlags & 8) != 0) {
            byte sizeDp = 4;
            floatVal = ComposeUnits.dp((float)sizeDp);
         }

         if ((defaultFlags & 16) != 0) {
            byte sizeDp2 = 4;
            floatVal2 = ComposeUnits.dp((float)sizeDp2);
         }

         ScrollbarAdapter scrollbarAdapter = Scrollbar_desktopKt.rememberScrollbarAdapter2(lazyGridState, composer2, 14 & index >> 3);
         Scrollbar_desktopKt.VerticalScrollbar(
            scrollbarAdapter,
            ComposeLayout.paddingHV(ComposeLayout.fillMaxHeight(boxScope.align(modifier, alignment), 0.0F, 1), floatVal2, floatVal),
            false,
            rememberThemedScrollbarStyle(composer2, 0),
            null,
            composer2,
            0,
            20
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured24 = modifier;
         final androidx.compose.ui.Alignment captured25 = alignment;
         final float captured26 = floatVal;
         final float captured27 = floatVal2;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ThemedScrollbars.recomposeVerticalLazyGridScrollbar(boxScope, lazyGridState, captured24, captured25, captured26, captured27, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit recomposeAutoVerticalLazyListScrollbar(BoxScope boxScope, LazyListState lazyListState, int idx, Composer composer, int changed) {
      renderAutoVerticalLazyListScrollbar(boxScope, lazyListState, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit recomposeVerticalLazyListScrollbar(
      BoxScope boxScope,
      LazyListState lazyListState,
      Modifier modifier,
      Alignment alignment,
      float floatVal,
      float floatVal2,
      ScrollbarStyle scrollbarStyle,
      int idx,
      int index,
      Composer composer,
      int changed
   ) {
      renderVerticalLazyListScrollbar(boxScope, lazyListState, modifier, alignment, floatVal, floatVal2, scrollbarStyle, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final Unit recomposeVerticalLazyGridScrollbar(
      BoxScope boxScope, LazyGridState lazyGridState, Modifier modifier, Alignment alignment, float floatVal, float floatVal2, int idx, int index, Composer composer, int changed
   ) {
      renderVerticalLazyGridScrollbar(boxScope, lazyGridState, modifier, alignment, floatVal, floatVal2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final void renderAutoVerticalLazyListScrollbar(BoxScope boxScope, LazyListState lazyListState, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-719230800);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(boxScope) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(lazyListState) ? 32 : 16;
      }

      if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
         if (!lazyListState.getCanScrollForward() && !lazyListState.getCanScrollBackward()) {
            ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
            if (scopeUpdateScope != null) {
               scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ThemedScrollbars.recomposeAutoVerticalLazyListScrollbarEarly(boxScope, lazyListState, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
            }

            return;
         }

         renderVerticalLazyListScrollbar(boxScope, lazyListState, null, null, 0.0F, 0.0F, null, composer2, 14 & index | 112 & index, 62);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
      if (scopeUpdateScope2 != null) {
         scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ThemedScrollbars.recomposeAutoVerticalLazyListScrollbar(boxScope, lazyListState, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }
}
