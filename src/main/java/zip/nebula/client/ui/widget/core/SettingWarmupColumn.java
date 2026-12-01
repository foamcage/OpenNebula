package zip.nebula.client.ui.widget.core;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.module.ModuleRegistry;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.widget.surface.SettingPanelRenderer;
public final class SettingWarmupColumn {
   public static final KClass getSettingClass(Setting setting) {
      return Reflection.getOrCreateKotlinClass(setting.getClass());
   }

   public static final boolean isVisibleModule(ModuleBase moduleBase) {
      return moduleBase.isAccessible();
   }

   public static final Sequence flattenModuleSettings(ModuleBase moduleBase) {
      return SequencesKt.flatMapIterable(CollectionsKt.asSequence(moduleBase.getConfigManager().getCategories()), ((kotlin.jvm.functions.Function1) settingCategory -> SettingWarmupColumn.extractGroupSettings((SettingCategory) settingCategory)));
   }

   private static final void renderWarmupColumn(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-2083848770);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         Object obj = composer2.rememberedValue();
         byte sizeDp = 0;
         Object item2;
         if (obj == Composer.Companion.getEmpty()) {
            List list = SequencesKt.toList(
               SequencesKt.map(
                  SequencesKt.distinctBy(
                     SequencesKt.flatMap(
                        SequencesKt.filter(CollectionsKt.asSequence(ModuleRegistry.INSTANCE.getREGISTERED_MODULES()), ((kotlin.jvm.functions.Function1) moduleBase -> SettingWarmupColumn.isVisibleModule((ModuleBase) moduleBase))),
                        ((kotlin.jvm.functions.Function1) moduleBase -> SettingWarmupColumn.flattenModuleSettings((ModuleBase) moduleBase))
                     ),
                     ((kotlin.jvm.functions.Function1) setting -> SettingWarmupColumn.getSettingClass((Setting) setting))
                  ),
                  ((kotlin.jvm.functions.Function1) setting -> SettingWarmupColumn.wrapSettingState((Setting) setting))
               )
            );
            composer2.updateRememberedValue(list);
            item2 = list;
         } else {
            item2 = obj;
         }

         List list2 = (List)item2;
         item2 = Modifier.Companion;
         short mask = 900;
         Modifier modifier = ComposeLayout.width((Modifier)item2, ComposeUnits.dp((float)mask));
         sizeDp = 6;
         Vertical top = Arrangement.INSTANCE.getTop();
         Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
         Composer composer4 = composer2;
         composer2.startReplaceGroup(66064966);
         Iterable iterable = list2;

         for (Object item : iterable) {
            SettingUiState settingUiState = (SettingUiState)item;
            SettingPanelRenderer.renderSettingWidget(settingUiState, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), composer4, 48, 0);
         }

         composer4.endReplaceGroup();
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SettingWarmupColumn.recomposeWarmupColumn(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Iterable extractGroupSettings(SettingCategory settingCategory) {
      return settingCategory.getSettings();
   }

   public static final Unit recomposeWarmupColumn(int idx, Composer composer, int changed) {
      renderWarmupColumn(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final void renderWarmupColumnBridge(Composer composer, int idx) {
      renderWarmupColumn(composer, idx);
   }

   public static final SettingUiState wrapSettingState(Setting setting) {
      return SettingWidgetFactory.createWidgetModel(setting);
   }
}
