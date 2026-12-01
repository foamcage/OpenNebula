package zip.nebula.client.feature.rift.bacte;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.painter.Painter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import kotlin.ranges.RangesKt;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.feature.rift.BacteMacroFeature;
public final class BacteMacroHudOverlay {
   public static final long LAST_TIMESTAMP = ColorKt.Color(4286306411L);

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderBacteMacro(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-829846035);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         HudLayoutRegistry.INSTANCE.getTimestamp();
         CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
         boolean flag = false;
         Object obj = composer2.consume(local_hud_edit_mode);
         boolean matched = (Boolean)obj;
         BacteFightTracker.BossPhase bossPhase = matched ? BacteFightTracker.BossPhase.BAC : BacteFightTracker.INSTANCE.getBossPhase();
         int index = matched ? 540 : BacteFightTracker.INSTANCE.getBossHp();
         flag = matched || BacteFightTracker.INSTANCE.getFightState() == BacteFightTracker.FightState.FIGHTING;
         MacroStatsTracker.NamedEntry killsStat = BacteMacroFeature.INSTANCE.getKillsStat();
         String macroName = BacteMacroFeature.INSTANCE.getMacroName();
         String str = "vanilla_mobs/slime.png";
         Object item = null;
         String text = matched ? "Knocking Globowls into tentacles" : BacteMacroFeature.INSTANCE.getLeavingThe();
         long val = LAST_TIMESTAMP;
         Function0 action;
         if (flag && bossPhase != null) {
            composer2.startReplaceGroup(-110824418);
            boolean matched2 = composer2.changed(index) | composer2.changed(bossPhase.ordinal());
            Object cachedValue = composer2.rememberedValue();
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
               action = (Function0)cachedValue;
            } else {
               long val2 = val;
               String text2 = text;
               Object item2 = null;
               String text3 = "vanilla_mobs/slime.png";
               String text4 = macroName;
               Function0 action2 = () -> BacteMacroHudOverlay.resolveBacteFightState(index, bossPhase);
               macroName = text4;
               str = text3;
               item = item2;
               text = text2;
               val = val2;
               composer2.updateRememberedValue(action2);
               action = action2;
            }

            obj = action;
            composer2.endReplaceGroup();
            action = (Function0)obj;
         } else {
            composer2.startReplaceGroup(-110703984);
            composer2.endReplaceGroup();
            action = null;
         }

         final boolean captured1 = flag;
         MacroHudComponents.renderSection(
            macroName,
            str,
            (Painter)item,
            text,
            val,
            action,
            null,
            0.0F,
            false,
            false,
            ComposableLambdaKt.rememberComposableLambda(411476748, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> BacteMacroHudOverlay.renderBacteMacro(killsStat, matched, captured1, bossPhase, index, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
            composer2,
            24624,
            6,
            964
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> BacteMacroHudOverlay.renderBacteMacro(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final String formatText(int idx) {
      String str = "%d:%02d";
      Object[] objs = new Object[]{idx / 60, idx % 60};
      return String.format(str, objs);
   }

   public static final float resolveBacteFightState(int idx, BacteFightTracker.BossPhase bossPhase) {
      return (float)RangesKt.coerceIn(idx - (1000 - (bossPhase.ordinal() + 1) * 200), 0, 200) / (float)200;
   }

   public static final CharSequence formatCharSequence(Entry entry) {
      return entry.getKey() + " " + entry.getValue() + "s";
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderPhase(BacteFightTracker.BossPhase bossPhase, int idx, boolean flag, ColumnScope columnScope, Composer composer, int changed) {
      if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
         MacroHudComponents.renderSectionPrimary("Phase", bossPhase.getDisplayName() + " (" + (bossPhase.ordinal() + 1) + "/5)", 0L, composer, 6, 4);
         String str = "%,d";
         Object[] objs = new Object[]{idx};
         MacroHudComponents.renderSectionPrimary("HP", String.format(str, objs), 0L, composer, 6, 4);
         Map map = flag ? MapsKt.mapOf(TuplesKt.to("Slimecopter", 20)) : BacteFightTracker.INSTANCE.getDAMAGE_TAKEN_BY_SOURCE();
         if (!map.isEmpty()) {
            composer.startReplaceGroup(-1400694930);
            String text = "Rift Time lost";
            Iterable entries = map.entrySet();
            CharSequence text2 = ", ";
            Object cachedValue = composer.rememberedValue();
            Object item;
            if (cachedValue == Composer.Companion.getEmpty()) {
               Object item2 = null;
               byte sizeDp = 0;
               Object item3 = null;
               Object item4 = null;
               CharSequence text3 = text2;
               Iterable iterable = entries;
               String text4 = "Rift Time lost";
               Function1 callback = entry -> BacteMacroHudOverlay.formatCharSequence((java.util.Map.Entry) entry);
               text = text4;
               entries = iterable;
               text2 = text3;
               composer.updateRememberedValue(callback);
               item = callback;
            } else {
               item = cachedValue;
            }

            MacroHudComponents.renderSectionPrimary(
               text,
               KotlinStringUtils.joinToString(entries, text2, (Function1)item),
               0L,
               composer,
               6,
               4
            );
            composer.endReplaceGroup();
         } else {
            composer.startReplaceGroup(-471782417);
            composer.endReplaceGroup();
         }
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderIn(Long longVal, ColumnScope columnScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         MacroHudComponents.renderSectionPrimary("B in", longVal + "s", 0L, composer, 6, 4);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderBacteMacro(
      MacroStatsTracker.NamedEntry namedEntry, boolean flag, boolean flag2, BacteFightTracker.BossPhase bossPhase, int idx, ColumnScope columnScope2, Composer composer2, int changed
   ) {
      if (composer2.shouldExecute((changed & 17) != 16, changed & 1)) {
         String str = "%,.1f";
         Object[] objs = new Object[]{namedEntry.getDistancePrimary()};
         MacroHudComponents.renderSection("Kills / HR", String.format(str, objs), 0L, composer2, 6, 4);
         HudStat[] hudStats = new HudStat[3];
         String text = "%,d";
         Object[] objs2 = new Object[]{(int)namedEntry.getDistance()};
         hudStats[0] = new HudStat("Kills", String.format(text, objs2));
         String text2 = "%,d";
         objs2 = new Object[]{(int)BacteMacroFeature.INSTANCE.getFragmentsStat().getDistance()};
         hudStats[1] = new HudStat("Fragments", String.format(text2, objs2));
         String text3 = "%,d";
         objs2 = new Object[]{(int)BacteMacroFeature.INSTANCE.getFailsStat().getDistance()};
         hudStats[2] = new HudStat("Fails", String.format(text3, objs2));
         List list = CollectionsKt.listOf(hudStats);
         HudStat[] hudStats2 = new HudStat[]{
            MacroHudComponents.createSessionTime(BacteMacroFeature.INSTANCE.getSessionStats()),
            new HudStat("Rift Time", formatText(flag ? 1754 : BacteMacroFeature.INSTANCE.getBacteMacro())),
            MacroHudComponents.resolveTarget()
         };
         MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOfNotNull(hudStats2), composer2, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
         if (flag2 && bossPhase != null) {
            composer2.startReplaceGroup(467800658);
            MacroHudComponents.renderSectionSecondary(
               "Fight", ComposableLambdaKt.rememberComposableLambda(-765702509, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> BacteMacroHudOverlay.renderPhase(bossPhase, idx, flag, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54
            );
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(468215252);
            Long bacteMacroNow = BacteMacroFeature.INSTANCE.getBacteMacroNow();
            if (bacteMacroNow != null) {
               composer2.startReplaceGroup(292201069);
               MacroHudComponents.renderSectionSecondary(
                  "Respawn", ComposableLambdaKt.rememberComposableLambda(-329413265, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> BacteMacroHudOverlay.renderIn(bacteMacroNow, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54
               );
               composer2.endReplaceGroup();
            } else {
               composer2.startReplaceGroup(468361014);
               composer2.endReplaceGroup();
            }

            composer2.endReplaceGroup();
         }

         MacroHudComponents.renderSectionSecondary("Learned", BacteMacroHudOverlay.CopterMarginRow.INSTANCE.getComposableContent(), composer2, 54);
      } else {
         composer2.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderBacteMacro(int idx, Composer composer, int changed) {
      renderBacteMacro(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public final static class CopterMarginRow {
      public static final BacteMacroHudOverlay.CopterMarginRow INSTANCE = new BacteMacroHudOverlay.CopterMarginRow();
      public static Function3 composableContent = ComposableLambdaKt.composableLambdaInstance(-784073330, false, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> BacteMacroHudOverlay.CopterMarginRow.renderMarginRow((androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function3 getComposableContent() {
         return composableContent;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderMarginRow(ColumnScope columnScope, Composer composer, int idx) {
         if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String str = "%.2f";
            Object[] objs = new Object[]{BacteTuningConfig.INSTANCE.getNestedState().getAlternateDistance()};
            MacroHudComponents.renderSectionPrimary("Copter margin", String.format(str, objs), 0L, composer, 6, 4);
            str = "%.1f";
            objs = new Object[]{BacteTuningConfig.INSTANCE.getExtendedNestedState().getAlternateDistance()};
            MacroHudComponents.renderSectionPrimary("Push radius", String.format(str, objs), 0L, composer, 6, 4);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
