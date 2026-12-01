package zip.nebula.client.ui.widget.surface;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
public final class SettingRowContainer {
   private static final boolean isStateHolder(androidx.compose.runtime.State state) {
      return (Boolean)state.getValue();
   }

   public static final Unit renderRotateCcw(SettingUiState settingUiState, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         String str = "rotate-ccw";
         String text = "Reset to default";
         boolean flag = composer.changedInstance(settingUiState);
         Object obj = composer.rememberedValue();
         Object item;
         if (!flag && obj != Composer.Companion.getEmpty()) {
            item = obj;
         } else {
            String text2 = "Reset to default";
            String text3 = "rotate-ccw";
            Function0 action = () -> SettingRowContainer.resolveSettingDescriptor(settingUiState);
            str = text3;
            text = text2;
            composer.updateRememberedValue(action);
            item = action;
         }

         item = (Function0)item;
         Modifier Companion = Modifier.Companion;
         byte sizeDp = 6;
         flag = false;
         Companion = ComposeLayout.paddingLTRB(Companion, ComposeUnits.dp((float)sizeDp), 0.0F, 0.0F, 0.0F, 14);
         sizeDp = 20;
         flag = false;
         float dpSize = ComposeUnits.dp((float)sizeDp);
         sizeDp = 12;
         flag = false;
         NebulaUiPrimitives.renderSectionAlt(
            str,
            text,
            (Function0)item,
            Companion,
            false,
            false,
            false,
            dpSize,
            ComposeUnits.dp((float)sizeDp),
            composer,
            113249334,
            112
         );
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final void renderSection(String str, String str2, Modifier modifier, SettingUiState settingUiState, Function2 block, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(-455939106);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(str) ? 4 : 2);
      }

      if ((defaultFlags & 2) != 0) {
         index |= 48;
      } else if ((idx & 48) == 0) {
         index |= composer2.changed(str2) ? 32 : 16;
      }

      if ((defaultFlags & 4) != 0) {
         index |= 384;
      } else if ((idx & 384) == 0) {
         index |= composer2.changed(modifier) ? 256 : 128;
      }

      if ((defaultFlags & 8) != 0) {
         index |= 3072;
      } else if ((idx & 3072) == 0) {
         index |= ((idx & 4096) == 0 ? composer2.changed(settingUiState) : composer2.changedInstance(settingUiState)) ? 2048 : 1024;
      }

      if ((idx & 24576) == 0) {
         index |= composer2.changedInstance(block) ? 16384 : 8192;
      }

      if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
         if ((defaultFlags & 2) != 0) {
            str2 = null;
         }

         if ((defaultFlags & 4) != 0) {
            modifier = Modifier.Companion;
         }

         if ((defaultFlags & 8) != 0) {
            settingUiState = null;
         }

         byte sizeDp = 0;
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
         long val;
         if (isStateHolder(state)) {
            composer2.startReplaceGroup(-70803119);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.04F);
            composer2.endReplaceGroup();
            val = color;
         } else {
            composer2.startReplaceGroup(-70802135);
            composer2.endReplaceGroup();
            val = ComposeGraphics.colorTransparent();
         }

         androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
            val, null, "SettingItemHover", null, composer2, 384, 10
         );
         item = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxWidth(modifier, 0.0F, 1), resolveTimestamp(state2), null, 2);
         sizeDp = 20;
         float dpSize = ComposeUnits.dp((float)sizeDp);
         sizeDp = 14;
         Modifier modifier2 = ComposeLayout.paddingHV((Modifier)item, dpSize, ComposeUnits.dp((float)sizeDp));
         obj = Arrangement.INSTANCE.getSpaceBetween();
         Vertical centerVertically = Alignment.Companion.getCenterVertically();
         short mask = 432;
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy((Horizontal)obj, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
         RowScope rowScope = RowScopeInstance.INSTANCE;
         item = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
         byte sizeDp2 = 16;
         byte sizeDp3 = 0;
         Modifier modifier4 = ComposeLayout.paddingLTRB((Modifier)item, 0.0F, 0.0F, ComposeUnits.dp((float)sizeDp2), 0.0F, 11);
         sizeDp3 = 4;
         androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp3));
         byte sizeDp4 = 48;
         androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
         Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
         short mask2 = 384;
         Modifier Companion = Modifier.Companion;
         Horizontal start2 = Arrangement.INSTANCE.getStart();
         MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(start2, centerVertically2, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, Companion);
         RowScope rowScope2 = RowScopeInstance.INSTANCE;
         TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
         long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
         Modifier modifier7 = rowScope2.weight(Modifier.Companion, 1.0F, false);
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            str, modifier7, color2, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 14 & index, 0, 131064
         );
         if (settingUiState != null) {
            composer2.startReplaceGroup(-1657584454);
            renderSection(settingUiState, composer2, 14 & index >> 9);
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(-1657515262);
            composer2.endReplaceGroup();
         }

         composer2.endNode();
         if (str2 != null) {
            composer2.startReplaceGroup(446557528);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            long val2 = ComposeTextUnitReflectBridge.TextStyle_getFontSize_XSAIIZE(NebulaTypography.INSTANCE.getBODY_STYLE());
            float amount = 0.85F;
            ComposeTextUnitReflectBridge.TextUnitKt_checkArithmetic__R2X_6o(val2);
            long val3 = TextUnitKt.pack(ComposeTextUnitReflectBridge.TextUnit_getRawType_impl(val2), ComposeTextUnitReflectBridge.TextUnit_getValue_impl(val2) * amount);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               str2, null, color3, null, val3, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 14 & index >> 3, 0, 131050
            );
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(446823198);
            composer2.endReplaceGroup();
         }

         composer2.endNode();
         block.invoke(composer2, 14 & index >> 12);
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final java.lang.String captured1 = str2;
         final androidx.compose.ui.Modifier captured2 = modifier;
         final SettingUiState captured3 = settingUiState;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SettingRowContainer.renderContent(str, captured1, captured2, captured3, block, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final void renderSection(SettingUiState settingUiState, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(1944837550);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (((idx & 8) == 0 ? composer2.changed(settingUiState) : composer2.changedInstance(settingUiState)) ? 4 : 2);
      }

      if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
         settingUiState.observeAsState(composer2, 14 & index).getValue();
         boolean flag = !settingUiState.getSetting().isDefaultValue();
         AnimatedVisibilityKt.AnimatedVisibility(
            flag,
            null,
            ComposeInteraction.fadeIn(null, 0.0F, 3)
               .plus(ComposeUiReflectBridge.EnterExitTransitionKt_scaleIn_L8ZKh_E$default(null, 0.6F, 0L, 5, null)),
            ComposeInteraction.fadeOut(null, 0.0F, 3)
               .plus(ComposeUiReflectBridge.EnterExitTransitionKt_scaleOut_L8ZKh_E$default(null, 0.6F, 0L, 5, null)),
            null,
            ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-1151337514, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> SettingRowContainer.renderRotateCcw(settingUiState, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))),
            composer2,
            200064,
            18
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SettingRowContainer.renderContent(settingUiState, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final long resolveTimestamp(androidx.compose.runtime.State state) {
      return ComposeGraphics.colorUnbox((Color)state.getValue());
   }

   public static final Unit renderContent(SettingUiState settingUiState, int idx, Composer composer, int changed) {
      renderSection(settingUiState, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit resolveSettingDescriptor(SettingUiState settingUiState) {
      settingUiState.getSetting().resetToDefault();
      return Unit.INSTANCE;
   }

   public static final Unit renderContent(
      String str, String str2, Modifier modifier, SettingUiState settingUiState, Function2 block, int idx, int index, Composer composer, int changed
   ) {
      renderSection(str, str2, modifier, settingUiState, block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }
}
