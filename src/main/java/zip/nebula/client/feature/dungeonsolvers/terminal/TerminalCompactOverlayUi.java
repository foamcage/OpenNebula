package zip.nebula.client.feature.dungeonsolvers.terminal;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.BoxWithConstraintsKt;
import androidx.compose.foundation.layout.BoxWithConstraintsScope;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.ComposablesKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.RectangleShapeKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function4;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class TerminalCompactOverlayUi {
   @Composable
   @ComposableInferredTarget(
      scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]"
   )
   public static final void renderCompactOverlay(TerminalCompactView terminalCompactView, Function4 function4, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(667180283);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (((idx & 8) == 0 ? composer2.changed(terminalCompactView) : composer2.changedInstance(terminalCompactView)) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changedInstance(function4) ? 32 : 16;
      }

      if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
         TerminalLayoutCalculator.Layout layout = terminalCompactView.getLayout();
         RoundedCornerShape primary_corner_shape = NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE();
         BoxWithConstraintsKt.BoxWithConstraints(
            ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer2, 6), 0.38F), null, 2),
            null,
            false,
            (((kotlin.jvm.functions.Function3) ComposableLambdaKt.rememberComposableLambda(-1237184559, true, ((kotlin.jvm.functions.Function3) (boxWithConstraintsScope, composer, number) -> TerminalCompactOverlayUi.renderCompactOverlay(layout, primary_corner_shape, terminalCompactView, function4, (androidx.compose.foundation.layout.BoxWithConstraintsScope) boxWithConstraintsScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))),
            composer2,
            3072,
            6
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> TerminalCompactOverlayUi.renderCompactOverlay(terminalCompactView, function4, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderCompactOverlay(
      TerminalLayoutCalculator.Layout layout, RoundedCornerShape roundedCornerShape, TerminalCompactView terminalCompactView, Function4 function4, BoxWithConstraintsScope boxWithConstraintsScope, Composer composer, int idx
   ) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         Modifier Companion = Modifier.Companion;
         float amount = layout.getTransform().getX() / layout.getTransform().getScale();
         float dpSize = ComposeUnits.dp(amount + 0.0F);
         amount = layout.getTransform().getY() / layout.getTransform().getScale();
         Companion = ComposeLayout.absoluteOffsetDp(Companion, dpSize, ComposeUnits.dp(amount + 0.0F));
         int width = layout.getWidth();
         dpSize = ComposeUnits.dp((float)width);
         int height = layout.getHeight();
         Companion = ComposeUiReflectBridge.SizeKt_requiredSize_VpY3zN4(Companion, dpSize, ComposeUnits.dp((float)height));
         byte sizeDp = 10;
         Companion = ComposeGraphics.background(ComposeUiReflectBridge.ShadowKt_shadow_s4CzXII$default(Companion, ComposeUnits.dp((float)sizeDp), roundedCornerShape, false, 0L, 0L, 28, null), ThemeColors.INSTANCE.background(composer, 6), roundedCornerShape);
         double value = 0.75;
         boolean matched = false;
         Modifier modifier = ComposeGraphics.border(Companion, ComposeUnits.dp((float)value + 0.0F), ThemeColors.INSTANCE.divider(composer, 6), roundedCornerShape);
         byte sizeDp2 = 0;
         Alignment topStart = Alignment.Companion.getTopStart();
         matched = false;
         MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
         Composer composer3 = composer;
         Companion = Modifier.Companion;
         int index = 10;
         dpSize = ComposeUnits.dp((float)index);
         index = (byte)5;
         Companion = ComposeLayout.absoluteOffsetDp(Companion, dpSize, ComposeUnits.dp((float)index));
         index = layout.getWidth() - 20;
         dpSize = ComposeUnits.dp((float)index);
         int index2 = 16;
         Modifier modifier3 = ComposeLayout.sizeWH(Companion, dpSize, ComposeUnits.dp((float)index2));
         Alignment centerStart = Alignment.Companion.getCenterStart();
         byte sizeDp3 = 48;
         boolean matched2 = false;
         MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(centerStart, matched2);
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, modifier3);
         String title = terminalCompactView.getTitle();
         long color = ThemeColors.INSTANCE.onBackground(composer, 6);
         TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
            NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
            0L,
            TextUnitKt.getSp(10),
            null,
            null,
            null,
            null,
            null,
            0L,
            null,
            null,
            null,
            0L,
            null,
            null,
            null,
            0,
            0,
            TextUnitKt.getSp(12),
            null,
            null,
            null,
            0,
            0,
            null,
            16646141,
            null
         );
         int index3 = ComposeGraphics.textOverflowEllipsis();
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            title, null, color, null, 0L, null, null, null, 0L, null, null, 0L, index3, false, 1, 0, null, textStyle, composer, 0, 24960, 110586
         );
         composer.endNode();
         Companion = Modifier.Companion;
         index2 = (byte)10;
         dpSize = ComposeUnits.dp((float)index2);
         index2 = (byte)22;
         Companion = ComposeLayout.absoluteOffsetDp(Companion, dpSize, ComposeUnits.dp((float)index2));
         index2 = layout.getWidth() - 20;
         dpSize = ComposeUnits.dp((float)index2);
         double value2 = 0.5;
         matched2 = false;
         BoxKt.Box(
            ComposeGraphics.backgroundDefault(ComposeLayout.sizeWH(Companion, dpSize, ComposeUnits.dp((float)value2 + 0.0F)), ThemeColors.INSTANCE.divider(composer, 6), null, 2),
            composer,
            0
         );
         composer.startReplaceGroup(117693198);
         Iterable cells = terminalCompactView.getCells();

         for (Object item : cells) {
            TerminalCompactCell terminalCompactCell = (TerminalCompactCell)item;
            TerminalRect rect = terminalCompactCell.getRect();
            int slot = rect.getSlot();
            Integer hoveredSlot = terminalCompactView.getHoveredSlot();
            boolean matched3 = hoveredSlot != null && slot == hoveredSlot;
            long val;
            if (matched3) {
               composer3.startReplaceGroup(706939067);
               long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer3, 6), 0.8F);
               composer3.endReplaceGroup();
               val = color2;
            } else {
               composer3.startReplaceGroup(706940208);
               long color3 = ThemeColors.INSTANCE.divider(composer3, 6);
               composer3.endReplaceGroup();
               val = color3;
            }

            long val2 = val;
            Companion = Modifier.Companion;
            int posX = rect.getX();
            dpSize = ComposeUnits.dp((float)posX);
            posX = rect.getY();
            Companion = ComposeLayout.absoluteOffsetDp(Companion, dpSize, ComposeUnits.dp((float)posX));
            posX = rect.getSize();
            Companion = ComposeGraphics.backgroundDefault(ComposeLayout.size(Companion, ComposeUnits.dp((float)posX)), ThemeColors.INSTANCE.surfaceVariant(composer3, 6), null, 2)
               .then(
                  terminalCompactCell.getColor() != null
                     ? ComposeGraphics.backgroundDefault(Modifier.Companion, ColorKt.Color(terminalCompactCell.getColor()), null, 2)
                     : Modifier.Companion
               );
            Modifier modifier5;
            if (matched3) {
               composer3.startReplaceGroup(706951036);
               Modifier modifier6 = ComposeGraphics.backgroundDefault(Modifier.Companion, ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer3, 6), 0.08F), null, 2);
               composer3.endReplaceGroup();
               modifier5 = modifier6;
            } else {
               composer3.startReplaceGroup(706952817);
               composer3.endReplaceGroup();
               modifier5 = Modifier.Companion;
            }

            Companion = Companion.then(modifier5);
            double value3 = 0.5;
            Modifier modifier7 = ComposeGraphics.border(Companion, ComposeUnits.dp((float)value3 + 0.0F), val2, RectangleShapeKt.getRectangleShape());
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp4 = 48;
            boolean matched4 = false;
            MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(center, matched4);
            ComposeLayoutHelpers.beginLayoutNode(composer3, measurePolicy3, modifier7);
            if (terminalCompactCell.isShowItem()) {
               composer3.startReplaceGroup(-1232729452);
               Integer slot2 = rect.getSlot();
               Modifier Companion2 = Modifier.Companion;
               byte sizeDp5 = 16;
               function4.invoke(slot2, ComposeLayout.size(Companion2, ComposeUnits.dp((float)sizeDp5)), composer3, 48);
               composer3.endReplaceGroup();
            } else {
               composer3.startReplaceGroup(440128211);
               composer3.endReplaceGroup();
            }

            String label = terminalCompactCell.getLabel();
            if (label == null) {
               composer3.startReplaceGroup(440171269);
               composer3.endReplaceGroup();
               Companion = null;
            } else {
               composer3.startReplaceGroup(440171270);
               long color4 = ThemeColors.INSTANCE.onBackground(composer3, 6);
               TextStyle mono_style = NebulaTypography.INSTANCE.getMONO_STYLE();
               long sp = TextUnitKt.getSp(10);
               long sp2 = TextUnitKt.getSp(12);
               FontWeight bold = FontWeight.Companion.getBold();
               TextStyle textStyle2 = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                  mono_style,
                  0L,
                  sp,
                  bold,
                  null,
                  null,
                  null,
                  null,
                  0L,
                  null,
                  null,
                  null,
                  0L,
                  null,
                  null,
                  null,
                  0,
                  0,
                  sp2,
                  null,
                  null,
                  null,
                  0,
                  0,
                  null,
                  16646137,
                  null
               );
               ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                  label, null, color4, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle2, composer3, 0, 24576, 114682
               );
               composer3.endReplaceGroup();
            }

            composer3.endNode();
         }

         composer3.endReplaceGroup();
         composer.endNode();
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderCompactOverlay(TerminalCompactView terminalCompactView, Function4 function4, int idx, Composer composer, int changed) {
      renderCompactOverlay(terminalCompactView, function4, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }
}
