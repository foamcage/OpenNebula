package zip.nebula.client.feature.dungeonutils.m7;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.runtime.Applier;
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
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Collection;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
public final class M7DragonTimersHud {
   public static final List items;

   public static final List getItems() {
      return items;
   }

   public static final boolean canHandleFeatureBase(FeatureBase featureBase, Function0 action) {
      return !featureBase.hasRequiredRole() && (Boolean)action.invoke();
   }

   private static final void renderPanel(List list, List list2, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(237413503);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= ((idx & 64) == 0 ? composer2.changed(list2) : composer2.changedInstance(list2)) ? 32 : 16;
      }

      if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
         CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
         Object obj = composer2.consume(local_hud_edit_mode);
         List list3 = (Boolean)obj ? list2 : list;
         HudResizeLayout.hudResizeContainer(
            null, null, ComposableLambdaKt.rememberComposableLambda(1317241367, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> M7DragonTimersHud.renderContent(list3, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384, 3
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> M7DragonTimersHud.renderPanel(list, list2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final List resolveItems() {
      return M7DragonTimerFormatter.INSTANCE.getUiState();
   }

   public static final List resolveItemsSecondary() {
      return M7DragonTimerFormatter.INSTANCE.getExtraUi();
   }

   public static final List resolveItemsAlt() {
      return M7DragonTimerFormatter.INSTANCE.getSecondaryUi();
   }

   public static final boolean shouldTimersReady() {
      return M7RelicHelperFeature.INSTANCE.getEnabled() && M7RelicHelperFeature.INSTANCE.getTimer();
   }

   public static final List resolveItemsFallback() {
      return M7DragonTimerFormatter.INSTANCE.getAltUi();
   }

   public static final boolean canHandleCallback(Function0 action) {
      return !((Collection)action.invoke()).isEmpty();
   }

   public static final boolean shouldTimersReadySecondary() {
      return M7P5TimingFeature.INSTANCE.getEnabled();
   }

   public static final boolean shouldTimersReadyAlt() {
      return M7SpawnTimersFeature.INSTANCE.getEnabled() && M7SpawnTimersFeature.INSTANCE.getHud();
   }

   public static final Unit renderContent(List list, BoxScope boxScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         byte sizeDp = 0;
         Modifier Companion = Modifier.Companion;
         Vertical top = Arrangement.INSTANCE.getTop();
         Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
         int index = 112 & sizeDp << 3;
         int index2 = 896 & index << 6;
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
         Composer composer3 = composer;
         composer.startReplaceGroup(1889453612);
         Iterable iterable = list;

         for (Object item : iterable) {
            M7HudLine m7HudLine = (M7HudLine)item;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               m7HudLine.getText(),
               null,
               ColorKt.Color(0xFF000000 | m7HudLine.getColor()),
               null,
               TextUnitKt.getSp(14),
               null,
               null,
               null,
               0L,
               null,
               null,
               0L,
               0,
               false,
               0,
               0,
               null,
               null,
               composer3,
               24576,
               0,
               262122
            );
         }

         composer3.endReplaceGroup();
         composer.endNode();
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final List resolveItemsExtra() {
      return M7DragonTimerFormatter.INSTANCE.getFallbackUi();
   }

   public static final boolean shouldTimersReadyFallback() {
      return M7DragonSplitsFeature.INSTANCE.getEnabled() && M7DragonSplitsFeature.INSTANCE.getDecisionHud();
   }

   public static final Unit renderContentAlt(Function0 action, List list, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         renderPanel((List)action.invoke(), list, composer, 0);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final boolean shouldTimersReadyExtra() {
      return M7ArrowStackGuideFeature.INSTANCE.getEnabled() && M7ArrowStackGuideFeature.INSTANCE.getHud();
   }

   static {
      HudPanelEntry[] hudPanelEntrys = new HudPanelEntry[6];
      FeatureBase featureBase = M7SpawnTimersFeature.INSTANCE;
      Function0 action = M7DragonTimersHud::shouldTimersReadyAlt;
      Function0 action2 = M7DragonTimersHud::resolveItems;
      M7HudLine[] m7HudLines = new M7HudLine[]{
         new M7HudLine("\u2192 Orange HIGH: 3.50s", 16755200), new M7HudLine("Purple: 3.50s", 11141290)
      };
      hudPanelEntrys[0] = resolveOther("M7 Dragon Timers", featureBase, action, action2, CollectionsKt.listOf(m7HudLines));
      hudPanelEntrys[1] = resolveOther(
         "M7 Relic Countdown",
         M7RelicHelperFeature.INSTANCE,
         ((kotlin.jvm.functions.Function0) M7DragonTimersHud::shouldTimersReady),
         ((kotlin.jvm.functions.Function0) M7DragonTimersHud::resolveItemsAlt),
         CollectionsKt.listOf(new M7HudLine("Relics: 1.50s", 11163135))
      );
      hudPanelEntrys[2] = resolveOther(
         "M7 Split Decision",
         M7DragonSplitsFeature.INSTANCE,
         ((kotlin.jvm.functions.Function0) M7DragonTimersHud::shouldTimersReadyFallback),
         ((kotlin.jvm.functions.Function0) M7DragonTimersHud::resolveItemsFallback),
         CollectionsKt.listOf(new M7HudLine("Orange then Purple | First \u2192 Orange"))
      );
      hudPanelEntrys[3] = resolveOther(
         "M7 Stack Guide",
         M7ArrowStackGuideFeature.INSTANCE,
         ((kotlin.jvm.functions.Function0) M7DragonTimersHud::shouldTimersReadyExtra),
         ((kotlin.jvm.functions.Function0) M7DragonTimersHud::resolveItemsExtra),
         CollectionsKt.listOf(new M7HudLine("Orange: stack in 350ms", 5636095))
      );
      hudPanelEntrys[4] = resolveOther(
         "M7 Arrival Counter",
         M7ArrivalCounterFeature.INSTANCE,
         ((kotlin.jvm.functions.Function0) M7DragonTimersHud::shouldTimersReadyAuxiliary),
         ((kotlin.jvm.functions.Function0) M7DragonTimersHud::resolveItemsSecondary),
         CollectionsKt.listOf(new M7HudLine("3/4 players arrived", 5614335))
      );
      hudPanelEntrys[5] = resolveOther(
         "M7 P5 Timing",
         M7P5TimingFeature.INSTANCE,
         ((kotlin.jvm.functions.Function0) M7DragonTimersHud::shouldTimersReadySecondary),
         ((kotlin.jvm.functions.Function0) M7DragonTimersHud::resolveItemsAuxiliary),
         CollectionsKt.listOf(new M7HudLine("Wither King: 24.50s | 24.25s server | 0.25s lag"))
      );
      items = CollectionsKt.listOf(hudPanelEntrys);
   }

   public static final List resolveItemsAuxiliary() {
      return M7DragonTimerFormatter.INSTANCE.getAuxUi();
   }

   public static final boolean shouldTimersReadyAuxiliary() {
      return M7ArrivalCounterFeature.INSTANCE.getEnabled();
   }

   public static final Unit renderPanel(List list, List list2, int idx, Composer composer, int changed) {
      renderPanel(list, list2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   private static final HudPanelEntry resolveOther(String str, FeatureBase featureBase, Function0 action, Function0 action2, List list) {
      return new HudPanelEntry(str, ((kotlin.jvm.functions.Function0) () -> M7DragonTimersHud.canHandleFeatureBase(featureBase, action)), ((kotlin.jvm.functions.Function0) () -> M7DragonTimersHud.canHandleCallback(action2)), ComposableLambdaKt.composableLambdaInstance(-1256752663, true, ((kotlin.jvm.functions.Function2) (composer, number) -> M7DragonTimersHud.renderContentAlt(action2, list, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))));
   }
}
