package zip.nebula.client.ui.widget.input;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.interaction.PressInteractionKt;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.ScaleKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.jvm.functions.Function0;
import zip.nebula.client.config.setting.GridIntArraySetting;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.widget.core.GridSettingDescriptor;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
public final class GridSelectorWidget {
   public static final float FACTOR;
   public static final long TIMESTAMP = ColorKt.Color(4280468830L);

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderSection(GridSettingDescriptor gridSettingDescriptor, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(-1526300787);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (((idx & 8) == 0 ? composer2.changed(gridSettingDescriptor) : composer2.changedInstance(gridSettingDescriptor)) ? 4 : 2);
      }

      if ((defaultFlags & 2) != 0) {
         index |= 48;
      } else if ((idx & 48) == 0) {
         index |= composer2.changed(modifier) ? 32 : 16;
      }

      if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
         if ((defaultFlags & 2) != 0) {
            modifier = Modifier.Companion;
         }

         androidx.compose.runtime.State state = gridSettingDescriptor.observeAsState(composer2, GridSettingDescriptor.STABILITY_FLAGS | 14 & index);
         byte sizeDp = 6;
         Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp));
         int index2 = 48 | 14 & index >> 3;
         Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & index2 >> 3 | 112 & index2 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
         Composer composer4 = composer2;
         composer2.startReplaceGroup(901780369);
         int index3 = 0;

         for (int i = gridSettingDescriptor.getPrimaryCount(); index3 < i; index3++) {
            byte sizeDp2 = 6;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp2));
            byte sizeDp3 = 48;
            Modifier Companion = Modifier.Companion;
            androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, top, composer4, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer4, measurePolicy2, Companion);
            Composer composer6 = composer4;
            composer4.startReplaceGroup(-1340274693);
            int index4 = 0;

            for (int j = gridSettingDescriptor.getCount(); index4 < j; index4++) {
               composer6.startReplaceGroup(1401193997);
               int index5 = index3 * gridSettingDescriptor.getCount() + index4;
               if (gridSettingDescriptor.getItemSet().contains(index5)) {
                  composer6.startReplaceGroup(1401295677);
                  SpacerKt.Spacer(ComposeLayout.size(Modifier.Companion, FACTOR), composer6, 6);
                  composer6.endReplaceGroup();
                  composer6.endReplaceGroup();
               } else {
                  composer6.startReplaceGroup(1401407153);
                  composer6.endReplaceGroup();
                  String orNull = (String)ArraysKt.getOrNull(gridSettingDescriptor.getTextArray(), index5);
                  if (orNull == null) {
                     orNull = "?";
                  }

                  Integer orNull2 = ArraysKt.getOrNull(getCount(state), index5);
                  int index6 = orNull2 != null ? orNull2 : 0;
                  boolean flag = ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(gridSettingDescriptor)) | composer2.changed(index5);
                  Object remembered = ComposeStateUtils.remember(composer6, flag, () -> (Function0) (() -> GridSelectorWidget.resolveGridSettingDescriptor(gridSettingDescriptor, index5)));

                  renderSectionAlt(orNull, index6, (Function0)remembered, composer6, 0);
                  composer6.endReplaceGroup();
               }
            }

            composer6.endReplaceGroup();
            composer4.endNode();
         }

         composer4.endReplaceGroup();
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured1 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> GridSelectorWidget.renderContent(gridSettingDescriptor, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   private static final void renderSectionAlt(String str, int idx, Function0 action, Composer composer2, int changed) {
      composer2 = composer2.startRestartGroup(570455050);
      int index = changed;
      if ((changed & 6) == 0) {
         index = changed | (composer2.changed(str) ? 4 : 2);
      }

      if ((changed & 48) == 0) {
         index |= composer2.changed(idx) ? 32 : 16;
      }

      if ((changed & 384) == 0) {
         index |= composer2.changedInstance(action) ? 256 : 128;
      }

      if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
         Object obj = composer2.rememberedValue();
         Object item;
         if (obj == Composer.Companion.getEmpty()) {
            MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
            composer2.updateRememberedValue(mutableInteractionSource);
            item = mutableInteractionSource;
         } else {
            item = obj;
         }

         MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource)item;
         androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
         androidx.compose.runtime.State state2 = PressInteractionKt.collectIsPressedAsState(mutableInteractionSource2, composer2, 6);

         Color color = switch (idx) {
            case 1 -> {
               composer2.startReplaceGroup(-1548501804);
               composer2.endReplaceGroup();
               yield ComposeGraphics.colorBox(TIMESTAMP);
            }
            case 2 -> {
               composer2.startReplaceGroup(-1548500656);
               long color3 = ThemeColors.INSTANCE.error(composer2, 6);
               composer2.endReplaceGroup();
               yield ComposeGraphics.colorBox(color3);
            }
            default -> {
               composer2.startReplaceGroup(-758857325);
               composer2.endReplaceGroup();
               yield null;
            }
         };
         obj = AnimateAsStateKt.animateFloatAsState(
            isStateHolderPrimary(state2) ? 0.97F : (isStateHolder(state) ? 1.03F : 1.0F),
            ComposeInteraction.tween(90, 0, null, 6),
            0.0F,
            "GridCellScale",
            null,
            composer2,
            3120,
            20
         );
         Color color2 = color != null
            ? ComposeGraphics.colorBox(ComposeGraphics.colorWithAlpha(ComposeGraphics.colorUnbox(color), isStateHolder(state) ? 0.24F : 0.16F))
            : null;
         long val;
         if (color2 == null) {
            composer2.startReplaceGroup(-1548487275);
            long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), isStateHolder(state) ? 0.08F : 0.05F);
            composer2.endReplaceGroup();
            val = color4;
         } else {
            composer2.startReplaceGroup(-1548489910);
            composer2.endReplaceGroup();
            val = ComposeGraphics.colorUnbox(color2);
         }

         androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
            val, ComposeInteraction.tween(150, 0, null, 6), "GridCellBg", null, composer2, 432, 8
         );
         long val2;
         if (color == null) {
            if (!isStateHolder(state) && !isStateHolderPrimary(state2)) {
               composer2.startReplaceGroup(-1548475119);
               long color5 = ThemeColors.INSTANCE.divider(composer2, 6);
               composer2.endReplaceGroup();
               val2 = color5;
            } else {
               composer2.startReplaceGroup(-1548476740);
               long color6 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
               composer2.endReplaceGroup();
               val2 = color6;
            }
         } else {
            composer2.startReplaceGroup(-1548480322);
            composer2.endReplaceGroup();
            val2 = ComposeGraphics.colorWithAlpha(ComposeGraphics.colorUnbox(color), !isStateHolder(state) && !isStateHolderPrimary(state2) ? 0.6F : 0.9F);
         }

         androidx.compose.runtime.State state4 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
            val2, ComposeInteraction.tween(150, 0, null, 6), "GridCellBorder", null, composer2, 432, 8
         );
         item = ComposeGraphics.backgroundDefault(ClipKt.clip(
               ScaleKt.scale(
                  ComposeLayout.size(Modifier.Companion, FACTOR), getFactor((androidx.compose.runtime.State)obj)
               ),
               NebulaUiPrimitives.getCORNER_SHAPE()
            ), resolveTimestamp(state3), null, 2);
         byte sizeDp = 1;
         Modifier modifier = ComposeInteraction.clickable(ComposeInteraction.pointerHoverIcon(ComposeGraphics.border((Modifier)item, ComposeUnits.dp((float)sizeDp), resolveTimestampPrimary(state4), NebulaUiPrimitives.getCORNER_SHAPE()), PointerIcon.Companion.getHand(), false, 2), mutableInteractionSource2, null, false, null, null, action, 28);
         Alignment center = Alignment.Companion.getCenter();
         byte sizeDp2 = 48;
         boolean flag = false;
         MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, flag);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
         TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
         long val3;
         if (color != null) {
            composer2.startReplaceGroup(-1059968613);
            long color7 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            composer2.endReplaceGroup();
            val3 = color7;
         } else {
            composer2.startReplaceGroup(-1059967683);
            long color8 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            composer2.endReplaceGroup();
            val3 = color8;
         }

         long val4 = val3;
         long sp = TextUnitKt.getSp(11);
         long sp2 = TextUnitKt.getSp(14);
         int index2 = ComposeGraphics.textAlignCenter();
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            str,
            null,
            val4,
            null,
            sp,
            null,
            null,
            null,
            0L,
            null,
            ComposeGraphics.textAlignBox(index2),
            sp2,
            0,
            false,
            0,
            0,
            null,
            body_medium_style,
            composer2,
            24576 | 14 & index,
            48,
            127978
         );
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> GridSelectorWidget.renderContentAlt(str, idx, action, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final int[] getCount(androidx.compose.runtime.State state) {
      return (int[])state.getValue();
   }

   private static final boolean isStateHolder(androidx.compose.runtime.State state) {
      return (Boolean)state.getValue();
   }

   private static final boolean isStateHolderPrimary(androidx.compose.runtime.State state) {
      return (Boolean)state.getValue();
   }

   private static final float getFactor(androidx.compose.runtime.State state) {
      return KotlinReflectBridge.unboxFloat(state.getValue());
   }

   private static final long resolveTimestamp(androidx.compose.runtime.State state) {
      return ComposeGraphics.colorUnbox((Color)state.getValue());
   }

   private static final long resolveTimestampPrimary(androidx.compose.runtime.State state) {
      return ComposeGraphics.colorUnbox((Color)state.getValue());
   }

   public static final Unit resolveGridSettingDescriptor(GridSettingDescriptor gridSettingDescriptor, int idx) {
      ((GridIntArraySetting)gridSettingDescriptor.getSetting()).cycleCellState(idx);
      return Unit.INSTANCE;
   }

   public static final Unit renderContent(GridSettingDescriptor gridSettingDescriptor, Modifier modifier, int idx, int index, Composer composer, int changed) {
      renderSection(gridSettingDescriptor, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final Unit renderContentAlt(String str, int idx, Function0 action, int index, Composer composer, int changed) {
      renderSectionAlt(str, idx, action, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
      return Unit.INSTANCE;
   }

   static {
      byte byteVal = 48;
      FACTOR = ComposeUnits.dp((float)byteVal);
   }
}
