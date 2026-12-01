package zip.nebula.client.feature.visuals.hud;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.theme.ThemeColors;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.visuals.MusicHudFeature;
public final class MusicLyricScrollView {
   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderSection(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-2027157683);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         HudResizeLayout.hudResizeContainer(null, null, MusicHudCardView.INSTANCE.getFunction(), composer2, 384, 3);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MusicLyricScrollView.composeContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final int resolveCountForItems(List list, long longVal) {
      int idx = 0;
      int index = 0;
      int count = list.size();

      while (index < count && ((MusicHudFeature.LyricLine)list.get(index)).getAtMs() <= longVal) {
         idx = index++;
      }

      return idx;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   private static final void renderSection(List list, long longVal, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(1598769140);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(longVal) ? 32 : 16;
      }

      if ((defaultFlags & 4) != 0) {
         index |= 384;
      } else if ((idx & 384) == 0) {
         index |= composer2.changed(modifier) ? 256 : 128;
      }

      if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
         if ((defaultFlags & 4) != 0) {
            modifier = Modifier.Companion;
         }

         boolean flag = ((index & 14) == 4 || (index & 8) != 0 && composer2.changed(list)) | (index & 112) == 32;
         byte sizeDp = 0;
         Object obj = composer2.rememberedValue();
         Object item;
         if (!flag && obj != Composer.Companion.getEmpty()) {
            item = obj;
         } else {
            Integer intVal = resolveCountForItems(list, longVal);
            composer2.updateRememberedValue(intVal);
            item = intVal;
         }

         int index2 = ((Number)item).intValue();
         androidx.compose.runtime.State state = AnimateAsStateKt.animateFloatAsState(
            (float)index2,
            ComposeInteraction.tween(300, 0, EasingKt.getFastOutSlowInEasing(), 2),
            0.0F,
            "lyricScroll",
            null,
            composer2,
            3072,
            20
         );
         sizeDp = 18;
         float dpSize = ComposeUnits.dp((float)sizeDp);
         obj = CompositionLocalsKt.getLocalDensity();
         boolean matched = false;
         Object item2 = composer2.consume((CompositionLocal)obj);
         Density density = (Density)item2;
         matched = false;
         float pxValue = ComposeUnits.densityToPx(density, dpSize);
         item = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
         byte sizeDp2 = 54;
         obj = ClipKt.clipToBounds(ComposeLayout.height((Modifier)item, ComposeUnits.dp((float)sizeDp2)));
         Alignment center = Alignment.Companion.getCenter();
         byte sizeDp3 = 48;
         matched = false;
         MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier)obj);
         Composer composer4 = composer2;
         int index3 = RangesKt.coerceAtLeast(index2 - 2, 0);
         int index4 = RangesKt.coerceAtMost(index2 + 2, CollectionsKt.getLastIndex(list));
         composer2.startReplaceGroup(835017062);
         for (int index5 = index3; index5 <= index4; index5++) {
               float amount = (float)index5 - resolveRatioForSnakeMessage(state);
               float amount2 = RangesKt.coerceIn(1.0F - Math.abs(amount), 0.0F, 1.0F);
               String text = ((MusicHudFeature.LyricLine)list.get(index5)).getText();
               TextStyle textStyle = amount2 > 0.5F ? NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE() : NebulaTypography.INSTANCE.getBODY_STYLE();
               long sp = TextUnitKt.getSp(9.0F + 2.0F * amount2);
               long color = ComposeGraphicsReflectBridge.ColorKt_lerp_jxsXWHM(
                  ThemeColors.INSTANCE.hudTextSecondary(composer4, 6), ThemeColors.INSTANCE.primary(composer4, 6), amount2
               );
               int index6 = ComposeGraphics.textAlignCenter();
               int index7 = ComposeGraphics.textOverflowEllipsis();
               item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
               boolean matched2 = composer4.changed(amount) | composer4.changed(pxValue) | composer4.changed(amount2);
               Object remembered = ComposeStateUtils.remember(composer4, matched2, () -> ((kotlin.jvm.functions.Function1) graphicsLayerScope -> MusicLyricScrollView.onRatio(amount, pxValue, amount2, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope)));

               Modifier modifier4 = GraphicsLayerModifierKt.graphicsLayer((Modifier)item, (Function1)remembered);
               ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                  text,
                  modifier4,
                  color,
                  null,
                  sp,
                  null,
                  null,
                  null,
                  0L,
                  null,
                  ComposeGraphics.textAlignBox(index6),
                  0L,
                  index7,
                  false,
                  1,
                  0,
                  null,
                  textStyle,
                  composer4,
                  0,
                  24960,
                  109544
               );
         }

         composer4.endReplaceGroup();
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured1 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MusicLyricScrollView.composeContent(list, longVal, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final float resolveRatioForSnakeMessage(androidx.compose.runtime.State state) {
      return ((Number)state.getValue()).floatValue();
   }

   public static final Unit composeContent(int idx, Composer composer, int changed) {
      renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit onRatio(float floatVal, float floatVal2, float floatVal3, GraphicsLayerScope graphicsLayerScope) {
      graphicsLayerScope.setTranslationY(floatVal * floatVal2);
      graphicsLayerScope.setAlpha(0.15F + 0.85F * floatVal3);
      return Unit.INSTANCE;
   }

   public static final Unit composeContent(List list, long longVal, Modifier modifier, int idx, int index, Composer composer, int changed) {
      renderSection(list, longVal, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final void processItems(List list, long longVal, Modifier modifier, Composer composer, int idx, int defaultFlags) {
      renderSection(list, longVal, modifier, composer, idx, defaultFlags);
   }
}
