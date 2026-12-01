package zip.nebula.client.ui.widget.core;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.material3.MaterialTheme;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Canvas;
import androidx.compose.ui.graphics.RectangleShapeKt;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.layout.MeasurePolicy;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.ui.render.canvas.NebulaCanvasBase;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class BlurContainers {
   public static final void blurBox(Modifier modifier, float floatVal, float floatVal2, Shape shape, Function3 content, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(1902096497);
      int index = idx;
      if ((defaultFlags & 1) != 0) {
         index = idx | 6;
      } else if ((idx & 6) == 0) {
         index = idx | (composer2.changed(modifier) ? 4 : 2);
      }

      if ((defaultFlags & 2) != 0) {
         index |= 48;
      } else if ((idx & 48) == 0) {
         index |= composer2.changed(floatVal) ? 32 : 16;
      }

      if ((defaultFlags & 4) != 0) {
         index |= 384;
      } else if ((idx & 384) == 0) {
         index |= composer2.changed(floatVal2) ? 256 : 128;
      }

      if ((idx & 3072) == 0) {
         index |= (defaultFlags & 8) == 0 && composer2.changed(shape) ? 2048 : 1024;
      }

      if ((idx & 24576) == 0) {
         index |= composer2.changedInstance(content) ? 16384 : 8192;
      }

      if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
         composer2.startDefaults();
         if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
            composer2.skipToGroupEnd();
            if ((defaultFlags & 8) != 0) {
               index &= -7169;
            }
         } else {
            if ((defaultFlags & 1) != 0) {
               modifier = Modifier.Companion;
            }

            if ((defaultFlags & 2) != 0) {
               byte sizeDp = 0;
               floatVal = ComposeUnits.dp((float)sizeDp);
            }

            if ((defaultFlags & 4) != 0) {
               floatVal2 = 20.0F;
            }

            if ((defaultFlags & 8) != 0) {
               byte sizeDp2 = 0;
               shape = ComposeUnits.dpCompare(floatVal, ComposeUnits.dp((float)sizeDp2)) > 0
                  ? ComposeGraphics.roundedCornerShape(floatVal)
                  : RectangleShapeKt.getRectangleShape();
               index &= -7169;
            }
         }

         composer2.endDefaults();
         Modifier modifier2 = backdropBlur(ClipKt.clip(modifier, shape), floatVal, floatVal2);
         byte sizeDp3 = 0;
         Alignment topStart = Alignment.Companion.getTopStart();
         boolean flag = false;
         MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
         int index2 = 112 & sizeDp3 << 3;
         int index3 = 896 & index2 << 6;
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
         int index4 = 6 | 112 & sizeDp3 >> 6;
         BoxScope boxScope = BoxScopeInstance.INSTANCE;
         content.invoke(boxScope, composer2, 14 & index4 | 112 & index >> 9);
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured1 = modifier;
         final float captured2 = floatVal;
         final float captured3 = floatVal2;
         final androidx.compose.ui.graphics.Shape captured4 = shape;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> BlurContainers.recomposeBlurBox(captured1, captured2, captured3, captured4, content, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit recomposeBlurBox(Modifier modifier, float floatVal, float floatVal2, Shape shape, Function3 content, int idx, int index, Composer composer, int changed) {
      blurBox(modifier, floatVal, floatVal2, shape, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final void frostedPanel(Modifier modifier, float floatVal, long longVal, float floatVal2, Shape shape, Function3 content, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(-900045910);
      int index = idx;
      if ((defaultFlags & 1) != 0) {
         index = idx | 6;
      } else if ((idx & 6) == 0) {
         index = idx | (composer2.changed(modifier) ? 4 : 2);
      }

      if ((defaultFlags & 2) != 0) {
         index |= 48;
      } else if ((idx & 48) == 0) {
         index |= composer2.changed(floatVal) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= (defaultFlags & 4) == 0 && composer2.changed(longVal) ? 256 : 128;
      }

      if ((defaultFlags & 8) != 0) {
         index |= 3072;
      } else if ((idx & 3072) == 0) {
         index |= composer2.changed(floatVal2) ? 2048 : 1024;
      }

      if ((idx & 24576) == 0) {
         index |= (defaultFlags & 16) == 0 && composer2.changed(shape) ? 16384 : 8192;
      }

      if ((idx & 196608) == 0) {
         index |= composer2.changedInstance(content) ? 131072 : 65536;
      }

      if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
         composer2.startDefaults();
         if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
            composer2.skipToGroupEnd();
            if ((defaultFlags & 4) != 0) {
               index &= -897;
            }

            if ((defaultFlags & 16) != 0) {
               index &= -57345;
            }
         } else {
            if ((defaultFlags & 1) != 0) {
               modifier = Modifier.Companion;
            }

            if ((defaultFlags & 2) != 0) {
               byte sizeDp = 6;
               floatVal = ComposeUnits.dp((float)sizeDp);
            }

            if ((defaultFlags & 4) != 0) {
               longVal = ComposeGraphics.colorWithAlpha(ComposeUiReflectBridge.ColorScheme_getSurface_0d7_KjU(MaterialTheme.INSTANCE.getColorScheme(composer2, 6)), 0.5F);
               index &= -897;
            }

            if ((defaultFlags & 8) != 0) {
               floatVal2 = 20.0F;
            }

            if ((defaultFlags & 16) != 0) {
               shape = ComposeGraphics.roundedCornerShape(floatVal);
               index &= -57345;
            }
         }

         composer2.endDefaults();
         Modifier modifier2 = ComposeGraphics.backgroundDefault(backdropBlur(ClipKt.clip(modifier, shape), floatVal, floatVal2), longVal, null, 2);
         byte sizeDp2 = 0;
         Alignment topStart = Alignment.Companion.getTopStart();
         boolean flag = false;
         MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
         int index2 = 112 & sizeDp2 << 3;
         int index3 = 896 & index2 << 6;
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
         int index4 = 6 | 112 & sizeDp2 >> 6;
         BoxScope boxScope = BoxScopeInstance.INSTANCE;
         content.invoke(boxScope, composer2, 14 & index4 | 112 & index >> 12);
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured5 = modifier;
         final float captured6 = floatVal;
         final long captured7 = longVal;
         final float captured8 = floatVal2;
         final androidx.compose.ui.graphics.Shape captured9 = shape;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> BlurContainers.recomposeFrostedPanel(captured5, captured6, captured7, captured8, captured9, content, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit drawBackdropBlur(float floatVal, float floatVal2, DrawScope drawScope) {
      Canvas canvas = drawScope.getDrawContext().getCanvas();
      if (!(canvas instanceof NebulaCanvasBase)) {
         return Unit.INSTANCE;
      } else {
         NebulaCanvasBase nebulaCanvasBase = (canvas instanceof NebulaCanvasBase ? (NebulaCanvasBase)canvas : null);
         float pxValue = ComposeGraphics.drawScopeToPx(drawScope, floatVal);
         nebulaCanvasBase.drawBlurredRect(
            ComposeTextUnitReflectBridge.RectKt_Rect_tz77jQw(
               ComposeUnits.offsetZero(), ComposeGraphics.drawScopeSize(drawScope)
            ),
            pxValue,
            pxValue,
            floatVal2
         );
         return Unit.INSTANCE;
      }
   }

   public static final Modifier backdropBlur(Modifier modifier, float floatVal, float floatVal2) {
      return ClientGeneralSettings.INSTANCE.getEnableBlur() && Math.abs(floatVal2) <= Float.MAX_VALUE && !(floatVal2 <= 0.03F)
         ? DrawModifierKt.drawBehind(modifier, ((kotlin.jvm.functions.Function1) drawScope -> BlurContainers.drawBackdropBlur(floatVal, floatVal2, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope)))
         : modifier;
   }

   public static final Unit recomposeFrostedPanel(
      Modifier modifier, float floatVal, long longVal, float floatVal2, Shape shape, Function3 content, int idx, int index, Composer composer, int changed
   ) {
      frostedPanel(modifier, floatVal, longVal, floatVal2, shape, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }
}
