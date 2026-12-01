package zip.nebula.client.feature.dungeonutils.map;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.Shadow;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.AnnotatedString;
import androidx.compose.ui.text.AnnotatedString.Builder;
import androidx.compose.ui.text.SpanStyle;
import androidx.compose.ui.text.TextStyle;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.dungeonutils.qol.TickTimersFeature;
public final class DungeonCountdownHud {
   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderContent(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(309111885);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
         Object obj = composer2.consume(local_hud_edit_mode);
         List list;
         if ((Boolean)obj) {
            TickTimersFeature.DungeonTimerLine[] dungeonTimerLines = new TickTimersFeature.DungeonTimerLine[]{
               new TickTimersFeature.DungeonTimerLine(TickTimersFeature.Stage.STORM_START, 80),
               new TickTimersFeature.DungeonTimerLine(TickTimersFeature.Stage.PY, 35),
               new TickTimersFeature.DungeonTimerLine(TickTimersFeature.Stage.PAD, 5)
            };
            list = CollectionsKt.listOf(dungeonTimerLines);
         } else {
            list = TickTimersFeature.INSTANCE.getUiState();
         }

         List list2 = list;
         HudResizeLayout.hudResizeContainer(
            null, null, ComposableLambdaKt.rememberComposableLambda(448264117, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> DungeonCountdownHud.renderContent(list2, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384, 3
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonCountdownHud.renderPanel(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContent(List list, BoxScope boxScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         byte sizeDp = 2;
         Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp));
         byte sizeDp2 = 48;
         Modifier Companion = Modifier.Companion;
         Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
         int index = 112 & sizeDp2 << 3;
         int index2 = 896 & index << 6;
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
         Composer composer3 = composer;
         composer.startReplaceGroup(755841963);
         Iterable iterable = list;

         for (Object item : iterable) {
            TickTimersFeature.DungeonTimerLine dungeonTimerLine = (TickTimersFeature.DungeonTimerLine)item;
            String str = TickTimersFeature.INSTANCE.getInTicks()
               ? String.valueOf(dungeonTimerLine.getRemaining())
               : NebulaRuntime.formatText((double)dungeonTimerLine.getRemaining() / 20.0);
            String text = !TickTimersFeature.INSTANCE.getSuffix() ? "" : (TickTimersFeature.INSTANCE.getInTicks() ? "t" : "s");
            long val = (double)dungeonTimerLine.getRemaining() >= (double)dungeonTimerLine.getTimer().getSecondaryCount() * 0.66
               ? ColorKt.Color(4283826005L)
               : ((double)dungeonTimerLine.getRemaining() >= (double)dungeonTimerLine.getTimer().getSecondaryCount() * 0.33 ? ColorKt.Color(4294945280L) : ColorKt.Color(4294923605L));

            long val2 = switch (dungeonTimerLine.getTimer()) {
               case GOLDOR -> ColorKt.Color(4289374890L);
               case PY -> ColorKt.Color(4289331370L);
               case PAD -> ColorKt.Color(4283826175L);
               default -> ColorKt.Color(4283826005L);
            };
            Builder builder = KotlinReflectBridge.newSynthetic(Builder.class, "(IILkotlin/jvm/internal/DefaultConstructorMarker;)V", 0, 1, null);
            if (TickTimersFeature.INSTANCE.getPrefix()) {
               Builder builder2 = builder;
               SpanStyle spanStyle = KotlinReflectBridge.newSynthetic(SpanStyle.class, "(Landroidx/compose/ui/text/style/TextForegroundStyle;JLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/text/PlatformSpanStyle;Landroidx/compose/ui/graphics/drawscope/DrawStyle;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", val2, 0L, null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, null, 65534, null);
               int index3 = builder.pushStyle(spanStyle);

               try {
                  builder2.append(dungeonTimerLine.getTimer().getText() + ": ");
               } finally {
                  builder.pop(index3);
               }
            }

            builder.append(str + text);
            AnnotatedString annotatedString = builder.toAnnotatedString();
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color = ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), 0.8F);
            float amount = 1.0F;
            float amount2 = 1.0F;
            long val3 = (long)Float.floatToRawIntBits(amount);
            long val4 = (long)Float.floatToRawIntBits(amount2);
            TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
               body_medium_style,
               0L,
               0L,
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
               KotlinReflectBridge.newSynthetic(Shadow.class, "(JJFLkotlin/jvm/internal/DefaultConstructorMarker;)V", color, ComposeUnits.offset(val3 << 32 | val4 & 4294967295L), 2.0F, null),
               null,
               0,
               0,
               0L,
               null,
               null,
               null,
               0,
               0,
               null,
               16769023,
               null
            );
            ComposeUiReflectBridge.TextKt_Text_Z58ophY(
               annotatedString, null, val, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, null, textStyle, composer3, 0, 24576, 245754
            );
         }

         composer3.endReplaceGroup();
         composer.endNode();
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderPanel(int idx, Composer composer, int changed) {
      renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   
}
