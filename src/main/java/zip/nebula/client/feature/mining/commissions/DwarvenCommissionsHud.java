package zip.nebula.client.feature.mining.commissions;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.animation.ContentTransform;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Arrays;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.theme.ThemeColors;

import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.feature.mining.DwarvenCommissionsMacroFeature;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;
public final class DwarvenCommissionsHud {
   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderSection(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-1279510718);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         String str = "Commissions Macro";
         String text = "pigeon.png";
         Object obj = null;
         String textPrimary = DwarvenCommissionsMacroFeature.INSTANCE.getTextPrimary();
         long val = 0L;
         Object cachedValue = composer2.rememberedValue();
         Object item;
         if (cachedValue == Composer.Companion.getEmpty()) {
            long val2 = 0L;
            String text2 = textPrimary;
            Object item2 = null;
            String text3 = "pigeon.png";
            String text4 = "Commissions Macro";
            Function0 action = DwarvenCommissionsHud::resolveFactor;
            str = text4;
            text = text3;
            obj = item2;
            textPrimary = text2;
            val = val2;
            composer2.updateRememberedValue(action);
            item = action;
         } else {
            item = cachedValue;
         }

         MacroHudComponents.renderSection(
            str,
            text,
            (Painter)obj,
            textPrimary,
            val,
            (Function0)item,
            null,
            0.0F,
            false,
            false,
            DwarvenCommissionsHud.HudContent.INSTANCE.getPrimaryComposableLambda(),
            composer2,
            196662,
            6,
            980
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DwarvenCommissionsHud.renderContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderSection(String str, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(1571759640);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(str) ? 4 : 2);
      }

      if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
         String text = str;
         Object obj = null;
         Object cachedValue = composer2.rememberedValue();
         Object item;
         if (cachedValue == Composer.Companion.getEmpty()) {
            Object item2 = null;
            Function1 callback = animatedContentTransitionScope -> DwarvenCommissionsHud.resolveContentTransform((androidx.compose.animation.AnimatedContentTransitionScope) animatedContentTransitionScope);
            text = str;
            obj = item2;
            composer2.updateRememberedValue(callback);
            item = callback;
         } else {
            item = cachedValue;
         }

         AnimatedContentKt.AnimatedContent(
            text,
            (Modifier)obj,
            (Function1)item,
            null,
            "CommissionText",
            null,
            DwarvenCommissionsHud.HudContent.INSTANCE.getSecondaryComposableLambda(),
            composer2,
            1597824 | 14 & index,
            42
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DwarvenCommissionsHud.renderContent(str, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final float resolveFactor() {
      return DwarvenCommissionsMacroFeature.INSTANCE.getFactor();
   }

   public static final Unit renderContent(int idx, Composer composer, int changed) {
      renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final int resolveCount(int idx) {
      return idx;
   }

   public static final int resolveCountPrimary(int idx) {
      return -idx;
   }

   public static final ContentTransform resolveContentTransform(AnimatedContentTransitionScope animatedContentTransitionScope) {
      return AnimatedContentKt.togetherWith(
         ComposeUiReflectBridge.EnterExitTransitionKt_slideInVertically$default(null, ((kotlin.jvm.functions.Function1) number -> DwarvenCommissionsHud.resolveCount(KotlinReflectBridge.unboxInt(number))), 1, null)
            .plus(ComposeInteraction.fadeIn(null, 0.0F, 3)),
         ComposeUiReflectBridge.EnterExitTransitionKt_slideOutVertically$default(null, ((kotlin.jvm.functions.Function1) number -> DwarvenCommissionsHud.resolveCountPrimary(KotlinReflectBridge.unboxInt(number))), 1, null)
            .plus(ComposeInteraction.fadeOut(null, 0.0F, 3))
      );
   }

   public static final Unit renderContent(String str, int idx, Composer composer, int changed) {
      renderSection(str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public final static class HudContent {
      public static final DwarvenCommissionsHud.HudContent INSTANCE = new DwarvenCommissionsHud.HudContent();
      public static Function3 composableLambda = ComposableLambdaKt.composableLambdaInstance(192756225, false, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> DwarvenCommissionsHud.HudContent.renderContent((androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function3 primaryComposableLambda = ComposableLambdaKt.composableLambdaInstance(-103942205, false, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> DwarvenCommissionsHud.HudContent.renderContentPrimary((androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function4 secondaryComposableLambda = ComposableLambdaKt.composableLambdaInstance(-1434346834, false, ((kotlin.jvm.functions.Function4) (animatedContentScope, str, composer, number) -> DwarvenCommissionsHud.HudContent.renderContent((androidx.compose.animation.AnimatedContentScope) animatedContentScope, (java.lang.String) str, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function3 getPrimaryComposableLambda() {
         return primaryComposableLambda;
      }

      public final Function4 getSecondaryComposableLambda() {
         return secondaryComposableLambda;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderContent(ColumnScope columnScope, Composer composer, int idx) {
         if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            DwarvenCommissionsHud.renderSection(DwarvenCommissionsMacroFeature.INSTANCE.getText(), composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderContentPrimary(ColumnScope columnScope, Composer composer, int idx) {
         if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String str = "%,.0f";
            Object[] objs = new Object[]{DwarvenCommissionsMacroFeature.INSTANCE.getSecondaryNestedState().getDistancePrimary()};
            MacroHudComponents.renderSection("HOTM XP / HR", String.format(str, objs), 0L, composer, 6, 4);
            MacroHudComponents.renderSectionSecondary("Current Commission", composableLambda, composer, 54);
            HudStat[] hudStats = new HudStat[4];
            String text = "%,d";
            Object[] objs2 = new Object[]{(int)DwarvenCommissionsMacroFeature.INSTANCE.getSecondaryNestedState().getDistance()};
            hudStats[0] = new HudStat("Total XP", String.format(text, objs2));
            hudStats[1] = new HudStat("Done", String.valueOf((int)DwarvenCommissionsMacroFeature.INSTANCE.getPrimaryNestedState().getDistance()));
            hudStats[2] = MacroHudComponents.rememberUiValue(
               DwarvenCommissionsMacroFeature.INSTANCE.getSessionStats(), HotmPowderType.MITHRIL, composer, 48 | MacroStatsTracker.COUNT, 0
            );
            hudStats[3] = MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Mining);
            List list = CollectionsKt.listOf(hudStats);
            HudStat[] hudStats2 = new HudStat[]{
               MacroHudComponents.createSessionTime(DwarvenCommissionsMacroFeature.INSTANCE.getSessionStats()),
               MacroHudComponents.resolveTarget(),
               MacroHudComponents.rememberUiValuePrimary(
                  DwarvenCommissionsMacroFeature.INSTANCE.getSessionStats(), HotmPowderType.MITHRIL, composer, 48 | MacroStatsTracker.COUNT, 0
               ),
               MacroHudComponents.getState(SkillXpTracker.CombatOption.Mining)
            };
            MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOf(hudStats2), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderContent(AnimatedContentScope animatedContentScope, String str, Composer composer, int idx) {
         int index = idx;
         if ((idx & 48) == 0) {
            index = idx | (composer.changed(str) ? 32 : 16);
         }

         if (composer.shouldExecute((index & 145) != 144, index & 1)) {
            CharSequence text = str;
            Object obj;
            if (text.length() == 0) {
               obj = "None";
            } else {
               obj = text;
            }

            String text2 = (String)obj;
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp = TextUnitKt.getSp(12);
            long color = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               text2, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer, 24576, 0, 131050
            );
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
