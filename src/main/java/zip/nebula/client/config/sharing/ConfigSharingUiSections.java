package zip.nebula.client.config.sharing;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.collections.GroupingKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.module.ModuleRegistry;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.settings.ConfigShareDialog;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;

/** Extracted helper routines for {@link ConfigSharingUi}. */
final class ConfigSharingUiSections {
    private ConfigSharingUiSections() {}

    static void renderSection(ConfigPayload configPayload, Function0 action, Function0 action2, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-1676094350);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (((idx & 8) == 0 ? composer2.changed(configPayload) : composer2.changedInstance(configPayload)) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changedInstance(action) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= composer2.changedInstance(action2) ? 256 : 128;
      }

      if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
         Object obj = composer2.rememberedValue();
         boolean matched = false;
         Object item9;
         if (obj == Composer.Companion.getEmpty()) {
            MutableState state = ComposeStateUtils.mutableStateOf(false);
            composer2.updateRememberedValue(state);
            item9 = state;
         } else {
            item9 = obj;
         }

         MutableState state2 = (MutableState)item9;
         item9 = ComposeStateUtils.remember(composer2, () -> ConfigSharingUi.resolveLookupMap());

         Map map2 = (Map)item9;
         boolean matched2 = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(configPayload);
         matched = false;
         Object cachedValue = composer2.rememberedValue();
         boolean matched3 = false;
         if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
            item9 = cachedValue;
         } else {
            Map map3 = ConfigSharingUi.resolveLookupMap(configPayload, map2);
            composer2.updateRememberedValue(map3);
            item9 = map3;
         }

         Map map4 = (Map)item9;
         matched = composer2.changed(map4);
         Object cachedValue2 = composer2.rememberedValue();
         boolean matched4 = false;
         if (!matched && cachedValue2 != Composer.Companion.getEmpty()) {
            item9 = cachedValue2;
         } else {
            Iterable keys = map4.keySet();
            Map map5 = new LinkedHashMap();

            for (Object item : keys) {
               ConfigSharingUi.ImportSettingKey importSettingKey = (ConfigSharingUi.ImportSettingKey)item;
               String module = importSettingKey.getModule();
               Object item10 = map5.get(module);
               if (item10 == null) {
                  List list = new ArrayList();
                  map5.put(module, list);
                  item9 = list;
               } else {
                  item9 = item10;
               }

               List list2 = (List)item9;
               list2.add(item);
            }

            composer2.updateRememberedValue(map5);
            item9 = map5;
         }

         Map map6 = (Map)item9;
         matched = ConfigSharingUi.isUiStatePrimary(state2);
         matched3 = composer2.changed(map4) | composer2.changed(matched);
         matched4 = false;
         Object cachedValue3 = composer2.rememberedValue();
         boolean matched5 = false;
         if (!matched3 && cachedValue3 != Composer.Companion.getEmpty()) {
            item9 = cachedValue3;
         } else {
            LinkedHashMap map7 = new LinkedHashMap();

            for (Entry entry : ((Iterable<java.util.Map.Entry>)(map4.entrySet()))) {
               Setting value = (Setting)entry.getValue();
               if (ConfigSharingUi.isSetting(value, ConfigSharingUi.isUiStatePrimary(state2))) {
                  map7.put(entry.getKey(), entry.getValue());
               }
            }

            Set keys2 = map7.keySet();
            composer2.updateRememberedValue(keys2);
            item9 = keys2;
         }

         obj = (Set)item9;
         matched3 = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(configPayload);
         matched4 = false;
         cachedValue3 = composer2.rememberedValue();
         matched5 = false;
         if (!matched3 && cachedValue3 != Composer.Companion.getEmpty()) {
            item9 = cachedValue3;
         } else {
            SnapshotStateMap snapshotStateMap = SnapshotStateKt.mutableStateMapOf();
            composer2.updateRememberedValue(snapshotStateMap);
            item9 = snapshotStateMap;
         }

         SnapshotStateMap snapshotStateMap2 = (SnapshotStateMap)item9;
         matched4 = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(configPayload);
         Object cachedValue4 = composer2.rememberedValue();
         boolean matched6 = false;
         if (!matched4 && cachedValue4 != Composer.Companion.getEmpty()) {
            item9 = cachedValue4;
         } else {
            SnapshotStateMap snapshotStateMap3 = SnapshotStateKt.mutableStateMapOf();
            composer2.updateRememberedValue(snapshotStateMap3);
            item9 = snapshotStateMap3;
         }

         SnapshotStateMap snapshotStateMap4 = (SnapshotStateMap)item9;
         boolean changed = composer2.changed(obj);
         matched5 = false;
         Object cachedValue5 = composer2.rememberedValue();
         if (!changed && cachedValue5 != Composer.Companion.getEmpty()) {
            item9 = cachedValue5;
         } else {
            final java.util.Set captured1 = (Set)obj;
            androidx.compose.runtime.State state3 = SnapshotStateKt.derivedStateOf(((kotlin.jvm.functions.Function0) () -> ConfigSharingUi.resolveItemSet(captured1, snapshotStateMap2)));
            composer2.updateRememberedValue(state3);
            item9 = state3;
         }

         androidx.compose.runtime.State state4 = (androidx.compose.runtime.State)item9;
         matched5 = ((index & 14) == 4 || (index & 8) != 0 && composer2.changed(configPayload)) | composer2.changed(obj);
         matched6 = false;
         Object cachedValue6 = composer2.rememberedValue();
         if (!matched5 && cachedValue6 != Composer.Companion.getEmpty()) {
            item9 = cachedValue6;
         } else {
            Iterable keys3 = configPayload.getM().keySet();
            Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(keys3, 10));

            for (Object item2 : keys3) {
               String str = (String)item2;
               ConfigManager configManager = (ConfigManager)map2.get(str);
               Iterable registered_modules = ModuleRegistry.INSTANCE.getREGISTERED_MODULES();
               Iterator it = registered_modules.iterator();

               item9 = null;
               while (it.hasNext()) {

                  Object item11 = it.next();
                  ModuleBase moduleBase = (ModuleBase)item11;
                  if (Objects.equals(moduleBase.getConfigManager().getConfigName(), str)) {
                     item9 = item11;
                     break;
                  }
               }

               ModuleBase moduleBase2 = (ModuleBase)item9;
               registered_modules = (Iterable)obj;
               int index2;
               if (registered_modules instanceof Collection && ((Collection)registered_modules).isEmpty()) {
                  index2 = 0;
               } else {
                  int index3 = 0;

                  for (Object item3 : registered_modules) {
                     ConfigSharingUi.ImportSettingKey importSettingKey2 = (ConfigSharingUi.ImportSettingKey)item3;
                     if (Objects.equals(importSettingKey2.getModule(), str)) {
                        if (++index3 < 0) {
                           CollectionsKt.throwCountOverflow();
                        }
                     }
                  }

                  index2 = index3;
               }

               int index4 = index2;
               list3.add(new SharingEntry(str, new ConfigSharingUi.ModuleData(configManager, moduleBase2, index4), configManager != null && index4 > 0));
            }

            keys3 = (List)list3;
            List list4 = CollectionsKt.sortedWith(keys3, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         SharingEntry cmpSharingEntry = (SharingEntry)_cmpA1;
         Comparable cmpComparable = !cmpSharingEntry.isEnabled();
         cmpSharingEntry = (SharingEntry)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, !cmpSharingEntry.isEnabled());
      }));
            composer2.updateRememberedValue(list4);
            item9 = list4;
         }

         List list5 = (List)item9;
         matched6 = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(configPayload);
         Object cachedValue7 = composer2.rememberedValue();
         boolean matched7 = false;
         if (!matched6 && cachedValue7 != Composer.Companion.getEmpty()) {
            item9 = cachedValue7;
         } else {
            Iterable entries = configPayload.getM().entrySet();
            int index5 = 0;

            for (Object item4 : entries) {
               Entry entry2 = (Entry)item4;
               String key = (String)entry2.getKey();
               Map value2 = (Map)entry2.getValue();
               ConfigManager configManager2 = (ConfigManager)map2.get(key);
               int index6;
               if (configManager2 == null) {
                  index6 = 0;
               } else {
                  Iterable entries2 = value2.entrySet();
                  int index7 = 0;

                  for (Object item5 : entries2) {
                     Entry entry3 = (Entry)item5;
                     String key2 = (String)entry3.getKey();
                     Map value3 = (Map)entry3.getValue();
                     Iterable keys4 = value3.keySet();
                     int index8;
                     if (keys4 instanceof Collection && ((Collection)keys4).isEmpty()) {
                        index8 = 0;
                     } else {
                        int index9 = 0;

                        for (Object item6 : keys4) {
                           String text = (String)item6;
                           item9 = configManager2.findCategory(key2);
                           if ((item9 != null ? ((SettingCategory)item9).resolveSetting(text) : null) == null) {
                              if (++index9 < 0) {
                                 CollectionsKt.throwCountOverflow();
                              }
                           }
                        }

                        index8 = index9;
                     }

                     int index10 = index8;
                     index7 += index10;
                  }

                  index6 = index7;
               }

               int index11 = index6;
               index5 += index11;
            }

            Integer intVal = index5;
            composer2.updateRememberedValue(intVal);
            item9 = intVal;
         }

         int index12 = ((Number)item9).intValue();
         Iterable itemSet = ConfigSharingUi.getItemSet(state4);
         Collection list6 = new ArrayList(CollectionsKt.collectionSizeOrDefault(itemSet, 10));

         for (Object item7 : itemSet) {
            ConfigSharingUi.ImportSettingKey importSettingKey3 = (ConfigSharingUi.ImportSettingKey)item7;
            list6.add(importSettingKey3.getModule());
         }

         String text2 = ConfigSharingUi.valueWithDefaults(CollectionsKt.distinct((List)list6).size(), "module", null, 4, null)
            + " \u00b7 "
            + ConfigSharingUi.getItemSet(state4).size()
            + " of "
            + ConfigSharingUi.valueWithDefaults(((java.util.Collection)(obj)).size(), "setting", null, 4, null);
         matched6 = !ConfigSharingUi.getItemSet(state4).isEmpty();
         StringBuilder sb = new StringBuilder();
         sb.append("Applying overwrites only checked settings. Unchecked settings stay unchanged.");
         Iterable iterable = list5;
         boolean matched8;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            matched8 = false;
         } else {
            label454: {
               for (Object item8 : iterable) {
                  SharingEntry sharingEntry = (SharingEntry)item8;
                  if (!sharingEntry.isEnabled()) {
                     matched8 = true;
                     break label454;
                  }
               }

               matched8 = false;
            }
         }

         if (matched8) {
            sb.append(" Unavailable modules are disabled and will be skipped.");
         }

         if (index12 > 0) {
            sb.append(" " + ConfigSharingUi.valueWithDefaults(index12, "unrecognized setting", null, 4, null) + " will be skipped.");
         }

         sb.append(" Incompatible values will be skipped.");
         String text3 = sb.toString();
         item9 = "Import Config";
         String text4 = "Expand modules to choose individual settings, or use their checkboxes to select all.";
         List list7 = list5;
         Object item12 = null;
         String text5 = text2;
         String text6 = "Apply Config";
         boolean matched9 = matched6;
         String text7 = "No modules found";
         matched7 = ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(configPayload)) | composer2.changed(state4);
         Object cachedApply = composer2.rememberedValue();
         Object item13;
         if (!matched7 && cachedApply != Composer.Companion.getEmpty()) {
            item13 = cachedApply;
         } else {
            String text8 = "No modules found";
            String text9 = "Apply Config";
            Object item14 = null;
            String text10 = "Expand modules to choose individual settings, or use their checkboxes to select all.";
            String text11 = "Import Config";
            Function0 action3 = () -> ConfigSharingUi.resolveConfigPayloadAlt(configPayload, state4, state2);
            item9 = text11;
            text4 = text10;
            list7 = list5;
            item12 = item14;
            text5 = text2;
            text6 = text9;
            matched9 = matched6;
            text7 = text8;
            composer2.updateRememberedValue(action3);
            item13 = action3;
         }

         final java.util.Set captured2 = (Set)obj;
         ConfigShareDialog.renderPanel(
            (String)item9,
            text4,
            list7,
            (Map)item12,
            text5,
            text6,
            matched9,
            text7,
            (Function0)item13,
            action2,
            false,
            ComposableLambdaKt.rememberComposableLambda(-1422814255, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ConfigSharingUi.renderContent(map4, snapshotStateMap2, state2, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
            false,
            "download",
            "download",
            text3,
            null,
            "This config doesn't contain any settings.",
            null,
            ComposableLambdaKt.rememberComposableLambda(-633881295, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> ConfigSharingUi.renderContentAlt(action, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
            ComposableLambdaKt.rememberComposableLambda(
               532444911, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ConfigSharingUi.renderContentAlt(captured2, snapshotStateMap2, state4, list5, map6, snapshotStateMap4, (androidx.compose.runtime.Composer) composer, KotlinReflectBridge.unboxInt(number))), composer2, 54
            ),
            null,
            composer2,
            12779574 | 1879048192 & index << 21,
            817917360,
            6,
            2425864
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ConfigSharingUi.renderContent(configPayload, action, action2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }
}
