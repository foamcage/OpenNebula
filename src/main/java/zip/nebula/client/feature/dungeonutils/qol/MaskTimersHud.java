package zip.nebula.client.feature.dungeonutils.qol;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.math.MathKt;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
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
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import zip.nebula.client.ui.compose.runtime.ComposeFrameClock;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class MaskTimersHud {
   public static final float factor;
   public static final long timestamp = ColorKt.Color(4283826005L);
   public static final long secondaryTimestamp = ColorKt.Color(4294923605L);
   public static final long altTimestamp = ColorKt.Color(4294945280L);

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderContent(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(421837601);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
         boolean flag = false;
         Object obj = composer2.consume(local_hud_edit_mode);
         boolean matched = (Boolean)obj;
         boolean matched2 = false;
         flag = composer2.changed(matched);
         obj = composer2.rememberedValue();
         Object item;
         if (!flag && obj != Composer.Companion.getEmpty()) {
            item = obj;
         } else {
            boolean matched3 = false;
            Function0 action = () -> MaskTimersHud.resolveFactor(matched);
            matched2 = matched3;
            composer2.updateRememberedValue(action);
            item = action;
         }

         MaskTimersHud.TimersDisplay timersDisplay = (MaskTimersHud.TimersDisplay)ComposeFrameClock.rememberFrameSampledValue(matched2, (Function0)item, composer2, 0, 1);
         HudResizeLayout.hudResizeContainer(
            null, null, ComposableLambdaKt.rememberComposableLambda(-727016311, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> MaskTimersHud.renderContent(timersDisplay, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384, 3
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MaskTimersHud.renderPanelSecondary(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   private static final void renderPanel(String str, TimerDisplay timerDisplay, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-1638492914);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(str) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(timerDisplay) ? 32 : 16;
      }

      if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
         long val = timerDisplay.isReady() ? timestamp : secondaryTimestamp;
         renderPanel(
            str, timerDisplay.isReady() ? "Ready" : timerDisplay.getTenths() / (long)10 + "." + timerDisplay.getTenths() % (long)10 + "s", val, composer2, 14 & index
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MaskTimersHud.renderPanelAlt(str, timerDisplay, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   private static final void renderPanel(int idx, Composer composer2, int changed) {
      composer2 = composer2.startRestartGroup(-1379161513);
      int index = changed;
      if ((changed & 6) == 0) {
         index = changed | (composer2.changed(idx) ? 4 : 2);
      }

      if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
         boolean flag = idx > 0;
         renderPanel("Invincibility", flag ? idx + " ticks" : "None", flag ? timestamp : altTimestamp, composer2, 6);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MaskTimersHud.renderPanelAlt(idx, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   private static final void renderPanel(String str, String str2, long longVal, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-126715699);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(str) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(str2) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= composer2.changed(longVal) ? 256 : 128;
      }

      if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
         Modifier modifier = ComposeLayout.width(Modifier.Companion, factor);
         Vertical centerVertically = Alignment.Companion.getCenterVertically();
         short mask = 390;
         Horizontal start = Arrangement.INSTANCE.getStart();
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
         RowScope rowScope = RowScopeInstance.INSTANCE;
         Modifier Companion = Modifier.Companion;
         byte sizeDp = 5;
         BoxKt.Box(
            ComposeGraphics.background(ComposeLayout.size(Companion, ComposeUnits.dp((float)sizeDp)), longVal, RoundedCornerShapeKt.getCircleShape()),
            composer2,
            0
         );
         Companion = Modifier.Companion;
         sizeDp = 5;
         SpacerKt.Spacer(ComposeLayout.width(Companion, ComposeUnits.dp((float)sizeDp)), composer2, 6);
         TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
         long sp = TextUnitKt.getSp(10);
         long sp2 = TextUnitKt.getSp(12);
         long color = ThemeColors.INSTANCE.hudTextSecondary(composer2, 6);
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            str, null, color, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_style, composer2, 24576 | 14 & index, 48, 129002
         );
         SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 0);
         TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
         sp = TextUnitKt.getSp(10);
         sp2 = TextUnitKt.getSp(12);
         FontWeight semiBold = FontWeight.Companion.getSemiBold();
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            str2,
            null,
            longVal,
            null,
            sp,
            null,
            semiBold,
            null,
            0L,
            null,
            null,
            sp2,
            0,
            false,
            0,
            0,
            null,
            body_medium_style,
            composer2,
            1597440 | 14 & index >> 3 | 896 & index,
            48,
            128938
         );
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MaskTimersHud.renderPanel(str, str2, longVal, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final MaskTimersHud.TimersDisplay resolveFactor(boolean flag) {
      return flag
         ? new MaskTimersHud.TimersDisplay(
            TimerDisplay.COMPANION.resolveTimerDisplay(142.3),
            TimerDisplay.COMPANION.resolveTimerDisplay(0.0),
            TimerDisplay.COMPANION.resolveTimerDisplay(18.4),
            42
         )
         : new MaskTimersHud.TimersDisplay(
            TimerDisplay.COMPANION.resolveTimerDisplay(ItemTimersFeature.INSTANCE.getAltTimeout().getRemainingSeconds()),
            TimerDisplay.COMPANION.resolveTimerDisplay(ItemTimersFeature.INSTANCE.getSecondaryTimeout().getRemainingSeconds()),
            TimerDisplay.COMPANION.resolveTimerDisplay(ItemTimersFeature.INSTANCE.getTimeoutDuration().getRemainingSeconds()),
            ItemTimersFeature.INSTANCE.getCount()
         );
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContent(MaskTimersHud.TimersDisplay timersDisplay, BoxScope boxScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         byte sizeDp = 1;
         androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp));
         byte sizeDp2 = 48;
         Modifier Companion = Modifier.Companion;
         androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
         renderPanel("Bonzo's Mask", timersDisplay.getBonzo(), composer, 6);
         renderPanel("Spirit Mask", timersDisplay.getSpirit(), composer, 6);
         renderPanel("Phoenix", timersDisplay.getPhoenix(), composer, 6);
         renderPanel(timersDisplay.getInvincibilityTicks(), composer, 0);
         composer.endNode();
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderPanelSecondary(int idx, Composer composer, int changed) {
      renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit renderPanelAlt(String str, TimerDisplay timerDisplay, int idx, Composer composer, int changed) {
      renderPanel(str, timerDisplay, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit renderPanelAlt(int idx, int index, Composer composer, int changed) {
      renderPanel(idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
      return Unit.INSTANCE;
   }

   public static final Unit renderPanel(String str, String str2, long longVal, int idx, Composer composer, int changed) {
      renderPanel(str, str2, longVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   static {
      short shortVal = 132;
      factor = ComposeUnits.dp((float)shortVal);
   }

   public final static class TimersDisplay {
      public final TimerDisplay bonzo;
      public final TimerDisplay spirit;
      public final TimerDisplay phoenix;
      public final int invincibilityTicks;

      public TimersDisplay(TimerDisplay bonzo2, TimerDisplay spirit2, TimerDisplay phoenix2, int invincibilityTicks2) {
         this.bonzo = bonzo2;
         this.spirit = spirit2;
         this.phoenix = phoenix2;
         this.invincibilityTicks = invincibilityTicks2;
      }

      public final TimerDisplay getBonzo() {
         return this.bonzo;
      }

      public final TimerDisplay getSpirit() {
         return this.spirit;
      }

      public final TimerDisplay getPhoenix() {
         return this.phoenix;
      }

      public final int getInvincibilityTicks() {
         return this.invincibilityTicks;
      }

      @Override
      public String toString() {
         int invincibilityTicks2 = this.invincibilityTicks;
         TimerDisplay phoenix2 = this.phoenix;
         TimerDisplay spirit2 = this.spirit;
         TimerDisplay bonzo2 = this.bonzo;
         return "TimersDisplay(bonzo=" + bonzo2 + ", spirit=" + spirit2 + ", phoenix=" + phoenix2 + ", invincibilityTicks=" + invincibilityTicks2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.bonzo.hashCode();
         idx = idx * 31 + this.spirit.hashCode();
         idx = idx * 31 + this.phoenix.hashCode();
         return idx * 31 + Integer.hashCode(this.invincibilityTicks);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MaskTimersHud.TimersDisplay)) {
            return false;
         } else {
            MaskTimersHud.TimersDisplay timersDisplay = (MaskTimersHud.TimersDisplay)other;
            if (!Objects.equals(this.bonzo, timersDisplay.bonzo)) {
               return false;
            } else if (!Objects.equals(this.spirit, timersDisplay.spirit)) {
               return false;
            } else {
               return (Objects.equals(this.phoenix, timersDisplay.phoenix)) && (this.invincibilityTicks == timersDisplay.invincibilityTicks);
            }
         }
      }
   }

    public static final class TimerDisplay {
       public static final TimerDisplay.Companion COMPANION = new TimerDisplay.Companion(null);
       public final boolean ready;
       public final long tenths;

       public TimerDisplay(boolean ready2, long tenths2) {
          this.ready = ready2;
          this.tenths = tenths2;
       }

       public final boolean isReady() {
          return this.ready;
       }

       public final long getTenths() {
          return this.tenths;
       }

       @Override
       public String toString() {
          long tenths2 = this.tenths;
          boolean ready2 = this.ready;
          return "TimerDisplay(ready=" + ready2 + ", tenths=" + tenths2 + ")";
       }

       @Override
       public int hashCode() {
          int idx = Boolean.hashCode(this.ready);
          return idx * 31 + Long.hashCode(this.tenths);
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof TimerDisplay)) {
             return false;
          } else {
             TimerDisplay timerDisplay = (TimerDisplay)other;
             return !(this.ready != timerDisplay.ready) && (this.tenths == timerDisplay.tenths);
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final TimerDisplay resolveTimerDisplay(double doubleVal) {
             return new TimerDisplay(doubleVal <= 0.0, MathKt.roundToLong(doubleVal * 10.0));
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }
}
