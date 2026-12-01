package zip.nebula.client.feature.dungeonutils.qol;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.Shadow;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.ranges.RangesKt;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.ui.compose.runtime.ComposeFrameClock;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class DungeonTimerHudRenderer {
   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderContent(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-1817124083);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
         Object obj = composer2.consume(local_hud_edit_mode);
         boolean flag = (Boolean)obj;
         long mutableLong = DungeonCooldownFeature.INSTANCE.getMutableLong();
         boolean matched = mutableLong > 0L || flag;
         boolean changed = composer2.changed(flag);
         Object remembered = ComposeStateUtils.remember(composer2, changed, () -> (Function0) (() -> DungeonTimerHudRenderer.resolveTimestamp(flag)));

         long val = ((Number)ComposeFrameClock.rememberFrameSampledValue(matched, (Function0)remembered, composer2, 0, 0)).longValue();
         long val2 = val * 10L;
         float amount = RangesKt.coerceIn(1.0F - (float)val2 / 30000.0F, 0.0F, 1.0F) * 3.0F;
         long val3 = amount < 1.0F
            ? ComposeGraphicsReflectBridge.ColorKt_lerp_jxsXWHM(ColorKt.Color(4289331200L), ColorKt.Color(4294923605L), amount)
            : (
               amount < 2.0F
                  ? ComposeGraphicsReflectBridge.ColorKt_lerp_jxsXWHM(ColorKt.Color(4294923605L), ColorKt.Color(4294967125L), amount - 1.0F)
                  : ComposeGraphicsReflectBridge.ColorKt_lerp_jxsXWHM(ColorKt.Color(4294967125L), ColorKt.Color(4283826005L), amount - 2.0F)
            );
         HudResizeLayout.hudResizeContainer(
            null, null, ComposableLambdaKt.rememberComposableLambda(-352705931, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> DungeonTimerHudRenderer.renderContent(val2, val3, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384, 3
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonTimerHudRenderer.renderPanel(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final long resolveTimestamp(boolean flag) {
      long cooldownTimer = DungeonCooldownFeature.INSTANCE.getCooldownTimer();
      return (flag && cooldownTimer <= 0L ? 30000L : cooldownTimer) / 10L;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContent(long longVal, long longVal2, BoxScope boxScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         String str = NebulaRuntime.formatText((double)longVal / 1000.0) + "s";
         TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
         long color = ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), 0.8F);
         float amount = 1.0F;
         float amount2 = 1.0F;
         long val = (long)Float.floatToRawIntBits(amount);
         long val2 = (long)Float.floatToRawIntBits(amount2);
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
            KotlinReflectBridge.newSynthetic(Shadow.class, "(JJFLkotlin/jvm/internal/DefaultConstructorMarker;)V", color, ComposeUnits.offset(val << 32 | val2 & 4294967295L), 2.0F, null),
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
         long sp = TextUnitKt.getSp(16);
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            str, null, longVal2, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle, composer, 24576, 24576, 114666
         );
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
