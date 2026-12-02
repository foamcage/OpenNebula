package zip.nebula.client.config.sharing;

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
public final class ConfigSharingUi {
   static final boolean isSetting(Setting setting, boolean flag) {
      return (flag || !(setting instanceof KeybindSetting)) && !(setting instanceof ActionSetting) && !(setting instanceof BannerSetting);
   }

   static final List resolveItems() {
      Collection collection = CollectionsKt.listOf(ClientGeneralSettings.INSTANCE.getClient());
      Iterable registered_modules = ModuleRegistry.INSTANCE.getREGISTERED_MODULES();
      Collection collection2 = collection;
      Collection list = new ArrayList();

      for (Object item : registered_modules) {
         ModuleBase moduleBase = (ModuleBase)item;
         if (moduleBase.isAccessible()) {
            list.add(item);
         }
      }

      registered_modules = (List)list;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(registered_modules, 10));

      for (Object item2 : registered_modules) {
         ModuleBase moduleBase2 = (ModuleBase)item2;
         list.add(moduleBase2.getConfigManager());
      }

      return CollectionsKt.plus(collection2, (List)list);
   }

   static final Map resolveLookupMap() {
      Iterable iterable = resolveItems();
      int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16);
      Map map = new LinkedHashMap(idx);

      for (Object item : iterable) {
         ConfigManager configManager = (ConfigManager)item;
         map.put(configManager.getConfigName(), item);
      }

      return map;
   }

   static final Map resolveLookupMap(ConfigPayload configPayload, Map map) {
      Map mapBuilder = MapsKt.createMapBuilder();
      Map map2 = mapBuilder;

      for (Entry entry : ((Iterable<java.util.Map.Entry>)(configPayload.getM().entrySet()))) {
         String key = (String)entry.getKey();
         Map value = (Map)entry.getValue();

         for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(value.entrySet()))) {
            String key2 = (String)entry2.getKey();
            Map value2 = (Map)entry2.getValue();

            for (String str : ((Iterable<java.lang.String>)(value2.keySet()))) {
               ConfigManager configManager = (ConfigManager)map.get(key);
               if (configManager != null) {
                  SettingCategory settingCategory = configManager.findCategory(key2);
                  if (settingCategory != null) {
                     Setting setting = settingCategory.resolveSetting(str);
                     if (setting != null) {
                        Setting setting2 = setting;
                        if (isSetting(setting2, true)) {
                           map2.put(new ConfigSharingUi.ImportSettingKey(key, key2, str), setting2);
                        }
                     }
                  }
               }
            }
         }
      }

      return MapsKt.build(mapBuilder);
   }

   static final void processLookupMap(Map map, Collection collection) {
      boolean flag;
      label46: {
         if (!collection.isEmpty()) {
            Iterable iterable = collection;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               flag = true;
            } else {
               Iterator it = iterable.iterator();

               flag = true;
               while (it.hasNext()) {

                  Object obj = it.next();
                  ConfigSharingUi.ImportSettingKey importSettingKey = (ConfigSharingUi.ImportSettingKey)obj;
                  if (!Objects.equals(map.get(importSettingKey), true)) {
                     flag = false;
                     break;
                  }
               }
            }

            if (flag) {
               flag = true;
               break label46;
            }
         }

         flag = false;
      }

      boolean matched = flag;
      Iterable iterable2 = collection;

      for (Object item : iterable2) {
         ConfigSharingUi.ImportSettingKey importSettingKey2 = (ConfigSharingUi.ImportSettingKey)item;
         map.put(importSettingKey2, !matched);
      }
   }

   static final ConfigPayload resolveConfigPayload(ConfigPayload configPayload, Set set, boolean flag) {
      Map map = resolveLookupMap(configPayload, resolveLookupMap());
      LinkedHashMap map2 = new LinkedHashMap();

      for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
         Setting value = (Setting)entry.getValue();
         if (isSetting(value, flag)) {
            map2.put(entry.getKey(), entry.getValue());
         }
      }

      Set keys = map2.keySet();
      map = configPayload.getM();
      Map map3 = new LinkedHashMap(MapsKt.mapCapacity(map.size()));
      Iterable entries = map.entrySet();
      Map map4 = map3;

      for (Object item : entries) {
         Entry entry2 = (Entry)item;
         Object key = entry2.getKey();
         Entry entry3 = (Entry)item;
         Object obj = key;
         String key2 = (String)entry3.getKey();
         Map value2 = (Map)entry3.getValue();
         Map map5 = new LinkedHashMap(MapsKt.mapCapacity(value2.size()));
         Iterable entries2 = value2.entrySet();
         Map map6 = map5;

         for (Object item2 : entries2) {
            Entry entry4 = (Entry)item2;
            key = entry4.getKey();
            Entry entry5 = (Entry)item2;
            Object item3 = key;
            String key3 = (String)entry5.getKey();
            Map value3 = (Map)entry5.getValue();
            LinkedHashMap map7 = new LinkedHashMap();

            for (Entry entry6 : ((Iterable<java.util.Map.Entry>)(value3.entrySet()))) {
               String key4 = (String)entry6.getKey();
               ConfigSharingUi.ImportSettingKey importSettingKey = new ConfigSharingUi.ImportSettingKey(key2, key3, key4);
               if (set.contains(importSettingKey) && keys.contains(importSettingKey)) {
                  map7.put(entry6.getKey(), entry6.getValue());
               }
            }

            Map map8 = map7;
            map6.put(item3, map8);
         }

         LinkedHashMap map9 = new LinkedHashMap();

         for (Entry entry7 : ((Iterable<java.util.Map.Entry>)(map6.entrySet()))) {
            Map value4 = (Map)entry7.getValue();
            if (!value4.isEmpty()) {
               map9.put(entry7.getKey(), entry7.getValue());
            }
         }

         Map map10 = map9;
         map4.put(obj, map10);
      }

      map2 = new LinkedHashMap();

      for (Entry entry8 : ((Iterable<java.util.Map.Entry>)(map4.entrySet()))) {
         Map value5 = (Map)entry8.getValue();
         if (!value5.isEmpty()) {
            map2.put(entry8.getKey(), entry8.getValue());
         }
      }

      Map map11 = map2;
      return new ConfigPayload(map11);
   }

   static final String resolveText(int idx, String str, String str2) {
      return idx + " " + (idx == 1 ? str : str2);
   }

   public static String valueWithDefaults(int idx, String str, String str2, int index, Object obj) {
      if ((index & 4) != 0) {
         str2 = str + "s";
      }

      return resolveText(idx, str, str2);
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   static final void renderSection(Function0 action, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(1414624877);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changedInstance(action) ? 4 : 2);
      }

      if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
         boolean flag = false;
         Object obj = composer2.rememberedValue();
         Object item6;
         if (obj == Composer.Companion.getEmpty()) {
            MutableState state = ComposeStateUtils.mutableStateOf(false);
            composer2.updateRememberedValue(state);
            item6 = state;
         } else {
            item6 = obj;
         }

         MutableState state2 = (MutableState)item6;
         flag = isUiState(state2);
         boolean changed = composer2.changed(flag);
         Object cachedValue = composer2.rememberedValue();
         if (!changed && cachedValue != Composer.Companion.getEmpty()) {
            item6 = cachedValue;
         } else {
            List listBuilder = CollectionsKt.createListBuilder();
            List list = listBuilder;
            Iterable categories = ClientGeneralSettings.INSTANCE.getClient().getCategories();
            Collection list2 = new ArrayList();

            for (Object item : categories) {
               SettingCategory settingCategory = (SettingCategory)item;
               Iterable settings = settingCategory.getSettings();
               CollectionsKt.addAll(list2, settings);
            }

            categories = (List)list2;
            int index2;
            if (categories instanceof Collection && ((Collection)categories).isEmpty()) {
               index2 = 0;
            } else {
               int index3 = 0;

               for (Object item2 : categories) {
                  Setting setting = (Setting)item2;
                  if (isSetting(setting, isUiState(state2)) && setting.encodeToBytes() != null) {
                     if (++index3 < 0) {
                        CollectionsKt.throwCountOverflow();
                     }
                  }
               }

               index2 = index3;
            }

            int index4 = index2;
            if (index4 > 0) {
               listBuilder.add(new SharingEntry("Client", new ConfigSharingUi.ModuleData(ClientGeneralSettings.INSTANCE.getClient(), null, index4)));
            }

            for (ModuleBase moduleBase : ((Iterable<ModuleBase>)(ModuleRegistry.INSTANCE.getREGISTERED_MODULES()))) {
               if (moduleBase.isAccessible()) {
                  Iterable categories2 = moduleBase.getConfigManager().getCategories();
                  Collection list3 = new ArrayList();

                  for (Object item3 : categories2) {
                     SettingCategory settingCategory2 = (SettingCategory)item3;
                     Iterable settings2 = settingCategory2.getSettings();
                     CollectionsKt.addAll(list3, settings2);
                  }

                  Iterable iterable = (List)list3;
                  int index5;
                  if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                     index5 = 0;
                  } else {
                     int index6 = 0;

                     for (Object item4 : iterable) {
                        Setting setting2 = (Setting)item4;
                        if (isSetting(setting2, isUiState(state2)) && setting2.encodeToBytes() != null) {
                           if (++index6 < 0) {
                              CollectionsKt.throwCountOverflow();
                           }
                        }
                     }

                     index5 = index6;
                  }

                  int index7 = index5;
                  if (index7 > 0) {
                     list.add(new SharingEntry(moduleBase.getModuleName(), new ConfigSharingUi.ModuleData(moduleBase.getConfigManager(), moduleBase, index7)));
                  }
               }
            }

            List list4 = CollectionsKt.build(listBuilder);
            composer2.updateRememberedValue(list4);
            item6 = list4;
         }

         List list5 = (List)item6;
         cachedValue = composer2.rememberedValue();
         if (cachedValue != Composer.Companion.getEmpty()) {
            item6 = cachedValue;
         } else {
            SnapshotStateMap snapshotStateMap = SnapshotStateKt.mutableStateMapOf();
            SnapshotStateMap snapshotStateMap2 = snapshotStateMap;
            Iterable iterable2 = list5;

            for (Object item5 : iterable2) {
               SharingEntry sharingEntry2 = (SharingEntry)item5;
               snapshotStateMap2.put(sharingEntry2.getKey(), false);
            }

            composer2.updateRememberedValue(snapshotStateMap);
            item6 = snapshotStateMap;
         }

         SnapshotStateMap snapshotStateMap3 = (SnapshotStateMap)item6;
         Object cachedValue2 = composer2.rememberedValue();
         boolean matched = false;
         if (cachedValue2 == Composer.Companion.getEmpty()) {
            androidx.compose.runtime.State state3 = SnapshotStateKt.derivedStateOf(((kotlin.jvm.functions.Function0) () -> ConfigSharingUi.resolveCount(snapshotStateMap3)));
            composer2.updateRememberedValue(state3);
            item6 = state3;
         } else {
            item6 = cachedValue2;
         }

         androidx.compose.runtime.State state4 = (androidx.compose.runtime.State)item6;
         boolean changed2 = composer2.changed(list5);
         item6 = ComposeStateUtils.remember(composer2, changed2, () -> SnapshotStateKt.derivedStateOf(((kotlin.jvm.functions.Function0) () -> ConfigSharingUi.resolveCount(list5, snapshotStateMap3))));

         obj = (androidx.compose.runtime.State)item6;
         String str = state4.getValue()
            + " of "
            + valueWithDefaults(list5.size(), "module", null, 4, null)
            + " \u00b7 "
            + valueWithDefaults(((Number)((androidx.compose.runtime.State)obj).getValue()).intValue(), "setting", null, 4, null);
         boolean matched2 = ((Number)state4.getValue()).intValue() > 0;
         item6 = "Export Config";
         String text = "Choose which modules to include. The config is copied to your clipboard as a share string.";
         List list6 = list5;
         Map map = snapshotStateMap3;
         String text2 = str;
         String text3 = "Export to Clipboard";
         boolean matched3 = matched2;
         String text4 = "No modules found";
         matched = composer2.changedInstance(list5);
         Object cachedValue3 = composer2.rememberedValue();
         Object item7;
         if (!matched && cachedValue3 != Composer.Companion.getEmpty()) {
            item7 = cachedValue3;
         } else {
            String text5 = "No modules found";
            String text6 = "Export to Clipboard";
            Map map2 = map;
            String text7 = "Choose which modules to include. The config is copied to your clipboard as a share string.";
            String text8 = "Export Config";
            Function0 action2 = () -> ConfigSharingUi.resolveItems(list5, snapshotStateMap3, state2);
            item6 = text8;
            text = text7;
            list6 = list5;
            map = map2;
            text2 = str;
            text3 = text6;
            matched3 = matched2;
            text4 = text5;
            composer2.updateRememberedValue(action2);
            item7 = action2;
         }

         item7 = (Function0)item7;
         Function0 action3 = action;
         boolean matched4 = false;
         Function2 block = ComposableLambdaKt.rememberComposableLambda(-666787124, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ConfigSharingUi.renderContent(state2, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54);
         boolean matched5 = false;
         String text9 = "upload";
         String text10 = "clipboard-copy";
         Object item8 = null;
         Object item9 = null;
         String text11 = "None of your modules have settings that can be shared.";
         matched = false;
         cachedValue3 = composer2.rememberedValue();
         Object item10;
         if (cachedValue3 == Composer.Companion.getEmpty()) {
            String text12 = "None of your modules have settings that can be shared.";
            Object item11 = null;
            Object item12 = null;
            String text13 = "clipboard-copy";
            String text14 = "upload";
            boolean matched6 = false;
            Function2 block2 = block;
            boolean matched7 = false;
            Function0 action4 = (Function0)item7;
            String text15 = text4;
            boolean matched8 = matched3;
            String text16 = text3;
            String text17 = text2;
            Map map3 = map;
            List list7 = list6;
            String text18 = text;
            String text19 = (String)item6;
            Function1 callback = sharingEntry -> ConfigSharingUi.resolveText((SharingEntry) sharingEntry);
            item6 = text19;
            text = text18;
            list6 = list7;
            map = map3;
            text2 = text17;
            text3 = text16;
            matched3 = matched8;
            text4 = text15;
            item7 = action4;
            action3 = action;
            matched4 = matched7;
            block = block2;
            matched5 = matched6;
            text9 = text14;
            text10 = text13;
            item8 = item12;
            item9 = item11;
            text11 = text12;
            composer2.updateRememberedValue(callback);
            item10 = callback;
         } else {
            item10 = cachedValue3;
         }

         ConfigShareDialog.renderPanel(
            (String)item6,
            text,
            list6,
            map,
            text2,
            text3,
            matched3,
            text4,
            (Function0)item7,
            action3,
            matched4,
            block,
            matched5,
            text9,
            text10,
            (String)item8,
            (String)item9,
            text11,
            (Function1)item10,
            null,
            null,
            ConfigSharingComposables.INSTANCE.getExportModuleRowLambda(),
            composer2,
            12782646 | 1879048192 & index << 27,
            113273904,
            48,
            1676288
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ConfigSharingUi.renderContent(action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   static final void renderSection(ConfigPayload configPayload, Function0 action, Function0 action2, Composer composer2, int idx) {
        ConfigSharingUiSections.renderSection(configPayload, action, action2, composer2, idx);
    }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   static final void renderSection(RowScope rowScope, SharingEntry sharingEntry, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-1168295288);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(rowScope) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= ((idx & 64) == 0 ? composer2.changed(sharingEntry) : composer2.changedInstance(sharingEntry)) ? 32 : 16;
      }

      if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
         float amount = sharingEntry.isEnabled() ? 1.0F : 0.5F;
         String str;
         if (((ConfigSharingUi.ModuleData)sharingEntry.getData()).getManager() == null && ((ConfigSharingUi.ModuleData)sharingEntry.getData()).getModule() == null) {
            str = "Not in your client, will be skipped";
         } else {
            ModuleBase module = ((ConfigSharingUi.ModuleData)sharingEntry.getData()).getModule();
            str = ((module != null) && (!module.isAccessible()))
               ? "Unavailable for your role, will be skipped"
               : (
                  !sharingEntry.isEnabled()
                     ? "No compatible settings with the current options"
                     : (
                        ((ConfigSharingUi.ModuleData)sharingEntry.getData()).getModule() == null
                           ? "Client-wide settings"
                           : ((ConfigSharingUi.ModuleData)sharingEntry.getData()).getModule().getDescription()
                     )
               );
         }

         String text = str;
         Modifier modifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
         byte sizeDp = 2;
         Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp));
         byte sizeDp2 = 48;
         Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
         String key = sharingEntry.getKey();
         TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
         long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onBackground(composer2, 6), amount);
         long sp = TextUnitKt.getSp(13);
         long sp2 = TextUnitKt.getSp(17);
         int index2 = ComposeGraphics.textOverflowEllipsis();
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            key, null, color, null, sp, null, null, null, 0L, null, null, sp2, index2, false, 1, 0, null, body_medium_style, composer2, 24576, 25008, 108522
         );
         if (text.length() > 0) {
            composer2.startReplaceGroup(-1482025783);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F * amount);
            long sp3 = TextUnitKt.getSp(12);
            long sp4 = TextUnitKt.getSp(15);
            int index3 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               text, null, color2, null, sp3, null, null, null, 0L, null, null, sp4, index3, false, 1, 0, null, body_style, composer2, 24576, 25008, 108522
            );
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(-1481701616);
            composer2.endReplaceGroup();
         }

         composer2.endNode();
         String text2 = valueWithDefaults(((ConfigSharingUi.ModuleData)sharingEntry.getData()).getSettingCount(), "setting", null, 4, null);
         TextStyle body_style2 = NebulaTypography.INSTANCE.getBODY_STYLE();
         long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F * amount);
         long sp5 = TextUnitKt.getSp(12);
         long sp6 = TextUnitKt.getSp(15);
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            text2, null, color3, null, sp5, null, null, null, 0L, null, null, sp6, 0, false, 0, 0, null, body_style2, composer2, 24576, 48, 129002
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ConfigSharingUi.renderContentAlt(rowScope, sharingEntry, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   static final void renderSectionAlt(boolean flag, boolean flag2, Function1 callback, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(1149349073);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(flag) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(flag2) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= composer2.changedInstance(callback) ? 256 : 128;
      }

      if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
         ConfigShareDialog.renderPanel(
            "Include keybinds",
            flag2 ? "Also share your keybind settings" : "Also apply the keybinds stored in this config",
            flag,
            callback,
            composer2,
            6 | 896 & index << 6 | 7168 & index << 3
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ConfigSharingUi.renderContentAlt(flag, flag2, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   static final void exportSelectedSettings(List list, boolean flag) {
      try {
         LinkedHashMap<String, Map<String, Map<String, byte[]>>> modulesMap = new LinkedHashMap<>();
         int count = 0;

         for (Object item : list) {
            ConfigManager cm = (ConfigManager)item;
            LinkedHashMap<String, Map<String, byte[]>> catsMap = new LinkedHashMap<>();

            for (Object catItem : cm.getCategories()) {
               SettingCategory cat = (SettingCategory)catItem;
               LinkedHashMap<String, byte[]> settingsMap = new LinkedHashMap<>();

               for (Object setItem : cat.getSettings()) {
                  Setting s = (Setting)setItem;
                  if (isSetting(s, flag)) {
                     try {
                        byte[] encoded = s.encodeToBytes();
                        if (encoded != null) {
                           settingsMap.put(s.getName(), encoded);
                           count++;
                        }
                     } catch (Throwable ignored) {
                     }
                  }
               }

               if (!settingsMap.isEmpty()) {
                  catsMap.put(cat.getCategoryName(), settingsMap);
               }
            }

            if (!catsMap.isEmpty()) {
               modulesMap.put(cm.getConfigName(), catsMap);
            }
         }

         if (count == 0) {
            NebulaChatLogger.processTextPrimary("Config", "No settings selected to export.");
            return;
         }

         byte[] cborBytes = zip.nebula.client.core.NebulaRuntime.getCBOR().encodeToByteArray(ConfigPayload.COMPANION.createSerializer(), new ConfigPayload(modulesMap));
         java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
         try (java.util.zip.GZIPOutputStream gzip = new java.util.zip.GZIPOutputStream(baos)) {
            gzip.write(cborBytes);
         }

         String shareCode = "NEBULA:" + java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(baos.toByteArray());
         zip.nebula.client.util.player.MinecraftAccessor.getInstance().keyboardHandler.setClipboard(shareCode);
         NebulaChatLogger.processTextAlternate("Config", "Exported " + count + " settings to clipboard.");
      } catch (Throwable t) {
         NebulaClient.INSTANCE.getLOGGER().error("Failed to export config", t);
         NebulaChatLogger.processTextPrimary("Config", "Failed to export config: " + t.getMessage());
      }
   }

   static final void applyImportedSettings(ConfigPayload configPayload, Set set, boolean flag) {
      processConfigPayload(configPayload, set, flag);
   }

   static final Object decodeConfigSharePayload(String str) {
      try {
         if (str == null || str.isBlank()) {
            return KotlinResultUtils.of(ResultKt.createFailure(new IllegalArgumentException("Empty config string")));
         }

         String trimmed = str.trim();
         if (trimmed.startsWith("NEBULA:")) {
            trimmed = trimmed.substring("NEBULA:".length()).trim();
         }

         byte[] raw;
         try {
            raw = java.util.Base64.getUrlDecoder().decode(trimmed);
         } catch (IllegalArgumentException e) {
            raw = java.util.Base64.getDecoder().decode(trimmed);
         }

         byte[] cborBytes;
         if (raw.length >= 2 && (raw[0] & 0xFF) == 0x1F && (raw[1] & 0xFF) == 0x8B) {
            try (java.util.zip.GZIPInputStream gzip = new java.util.zip.GZIPInputStream(new java.io.ByteArrayInputStream(raw))) {
               cborBytes = gzip.readAllBytes();
            }
         } else {
            cborBytes = raw;
         }

         ConfigPayload payload = (ConfigPayload)zip.nebula.client.core.NebulaRuntime.getCBOR()
            .decodeFromByteArray(ConfigPayload.COMPANION.createSerializer(), cborBytes);
         return KotlinResultUtils.of(payload);
      } catch (Throwable t) {
         return KotlinResultUtils.of(ResultKt.createFailure(t));
      }
   }

   static final boolean isUiState(MutableState state) {
      androidx.compose.runtime.State state2 = state;
      return (Boolean)state2.getValue();
   }

   static final void resetUiState(MutableState state, boolean flag) {
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   static final boolean isUiStatePrimary(MutableState state) {
      androidx.compose.runtime.State state2 = state;
      return (Boolean)state2.getValue();
   }

   static final void resetUiStatePrimary(MutableState state, boolean flag) {
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   static final Set getItemSet(androidx.compose.runtime.State state) {
      return (Set)state.getValue();
   }

   public static final int resolveCount(SnapshotStateMap snapshotStateMap) {
      Map map = snapshotStateMap;
      int idx;
      if (map.isEmpty()) {
         idx = 0;
      } else {
         int index = 0;

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            if ((Boolean)entry.getValue()) {
               index++;
            }
         }

         idx = index;
      }

      return idx;
   }

   public static final int resolveCount(List list, SnapshotStateMap snapshotStateMap) {
      Iterable iterable = list;
      int idx = 0;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         SharingEntry sharingEntry = (SharingEntry)item;
         if (Objects.equals(snapshotStateMap.get(sharingEntry.getKey()), true)) {
            list2.add(item);
         }
      }

      iterable = (List)list2;
      idx = 0;

      for (Object item2 : iterable) {
         SharingEntry sharingEntry2 = (SharingEntry)item2;
         int settingCount = ((ConfigSharingUi.ModuleData)sharingEntry2.getData()).getSettingCount();
         idx += settingCount;
      }

      return idx;
   }

   public static final Unit resolveItems(List list, SnapshotStateMap snapshotStateMap, MutableState state) {
      Iterable iterable = list;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         SharingEntry sharingEntry = (SharingEntry)item;
         if (Objects.equals(snapshotStateMap.get(sharingEntry.getKey()), true)) {
            list2.add(item);
         }
      }

      iterable = (List)list2;
      list2 = new ArrayList();

      for (Object item2 : iterable) {
         SharingEntry sharingEntry2 = (SharingEntry)item2;
         ConfigManager manager = ((ConfigSharingUi.ModuleData)sharingEntry2.getData()).getManager();
         if (manager != null) {
            ConfigManager configManager = manager;
            list2.add(configManager);
         }
      }

      List list3 = (List)list2;
      exportSelectedSettings(list3, isUiState(state));
      return Unit.INSTANCE;
   }

   public static final Unit resolveUiState(MutableState state, boolean flag) {
      resetUiState(state, flag);
      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContent(MutableState state, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         boolean isUiState = isUiState(state);
         boolean flag = true;
         Object obj = composer.rememberedValue();
         Object item;
         if (obj == Composer.Companion.getEmpty()) {
            boolean matched = true;
            boolean matched2 = isUiState;
            Function1 callback = boolVal -> ConfigSharingUi.resolveUiState(state, ((java.lang.Boolean) boolVal).booleanValue());
            isUiState = matched2;
            flag = matched;
            composer.updateRememberedValue(callback);
            item = callback;
         } else {
            item = obj;
         }

         renderSectionAlt(isUiState, flag, (Function1)item, composer, 432);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final String resolveText(SharingEntry sharingEntry) {
      return ((ConfigSharingUi.ModuleData)sharingEntry.getData()).getClient();
   }

   public static final Unit renderContent(Function0 action, int idx, Composer composer, int changed) {
      renderSection(action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Set resolveItemSet(Set set, SnapshotStateMap snapshotStateMap) {
      Iterable iterable = set;
      Collection set2 = new LinkedHashSet();

      for (Object item : iterable) {
         ConfigSharingUi.ImportSettingKey importSettingKey = (ConfigSharingUi.ImportSettingKey)item;
         if (Objects.equals(snapshotStateMap.get(importSettingKey), true)) {
            set2.add(item);
         }
      }

      return (Set)set2;
   }

   public static final Unit resolveConfigPayloadAlt(ConfigPayload configPayload, androidx.compose.runtime.State state, MutableState state2) {
      ConfigPayload configPayload2 = resolveConfigPayload(configPayload, getItemSet(state), isUiStatePrimary(state2));
      applyImportedSettings(configPayload2, configPayload2.getM().keySet(), isUiStatePrimary(state2));
      return Unit.INSTANCE;
   }

   public static final Unit resolveLookupMap(Map map, MutableState state, SnapshotStateMap snapshotStateMap, boolean flag) {
      resetUiStatePrimary(state, flag);
      if (!flag) {
         LinkedHashMap map2 = new LinkedHashMap();

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            Setting value = (Setting)entry.getValue();
            if (value instanceof KeybindSetting) {
               map2.put(entry.getKey(), entry.getValue());
            }
         }

         Iterable keys = map2.keySet();

         for (Object item : keys) {
            ConfigSharingUi.ImportSettingKey importSettingKey = (ConfigSharingUi.ImportSettingKey)item;
            snapshotStateMap.remove(importSettingKey);
         }
      }

      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContent(Map map, SnapshotStateMap snapshotStateMap, MutableState state, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         boolean isUiStatePrimary = isUiStatePrimary(state);
         boolean flag = false;
         boolean matched = composer.changedInstance(map) | composer.changed(snapshotStateMap);
         Object obj = composer.rememberedValue();
         Object item;
         if (!matched && obj != Composer.Companion.getEmpty()) {
            item = obj;
         } else {
            boolean matched2 = false;
            boolean matched3 = isUiStatePrimary;
            Function1 callback = boolVal -> ConfigSharingUi.resolveLookupMap(map, state, snapshotStateMap, ((java.lang.Boolean) boolVal).booleanValue());
            isUiStatePrimary = matched3;
            flag = matched2;
            composer.updateRememberedValue(callback);
            item = callback;
         }

         renderSectionAlt(isUiStatePrimary, flag, (Function1)item, composer, 48);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContentAlt(Function0 action, RowScope rowScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         ButtonStyleVariant Ghost = ButtonStyleVariant.Ghost;
         NebulaUiPrimitives.renderSection("Back", action, null, null, Ghost, false, composer, 24582, 44);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit resolveObservableMap(SnapshotStateMap snapshotStateMap, Set set) {
      processLookupMap(snapshotStateMap, set);
      return Unit.INSTANCE;
   }

   public static final Unit getObservableMap(SnapshotStateMap snapshotStateMap, SharingEntry sharingEntry) {
      snapshotStateMap.put(sharingEntry.getKey(), !Objects.equals(snapshotStateMap.get(sharingEntry.getKey()), true));
      return Unit.INSTANCE;
   }

   public static final Unit resolveObservableMap(SnapshotStateMap snapshotStateMap, List list, boolean flag) {
      processLookupMap(snapshotStateMap, list);
      return Unit.INSTANCE;
   }

   public static final Unit getObservableMapAlt(SnapshotStateMap snapshotStateMap, ConfigSharingUi.ImportSettingKey importSettingKey) {
      snapshotStateMap.put(importSettingKey, !Objects.equals(snapshotStateMap.get(importSettingKey), true));
      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContent(
      Set set, ConfigSharingUi.ImportSettingKey importSettingKey, Set set2, RowScope rowScope, SharingEntry sharingEntry, boolean flag, Composer composer, int idx
   ) {
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer.changed(rowScope) ? 4 : 2);
      }

      if (composer.shouldExecute((index & 1027) != 1026, index & 1)) {
         String str = set.contains(importSettingKey.getName()) ? importSettingKey.getCategory() + " / " + importSettingKey.getName() : importSettingKey.getName();
         Modifier modifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
         byte sizeDp = 28;
         Modifier modifier2 = ComposeLayout.paddingLTRB(modifier, ComposeUnits.dp((float)sizeDp), 0.0F, 0.0F, 0.0F, 14);
         TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
         long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onBackground(composer, 6), set2.contains(importSettingKey) ? 1.0F : 0.5F);
         long sp = TextUnitKt.getSp(13);
         long sp2 = TextUnitKt.getSp(17);
         int index2 = ComposeGraphics.textOverflowEllipsis();
         ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            str, modifier2, color, null, sp, null, null, null, 0L, null, null, sp2, index2, false, 1, 0, null, body_style, composer, 24576, 25008, 108520
         );
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContent(
      List list,
      Map map,
      SnapshotStateMap snapshotStateMap,
      Set set,
      SnapshotStateMap snapshotStateMap2,
      androidx.compose.runtime.State state,
      ColumnScope columnScope,
      Composer composer2,
      int idx
   ) {
      if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
         Iterable iterable = list;
         int index = 0;

         for (Object item : iterable) {
            int index2 = index++;
            if (index2 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            SharingEntry sharingEntry2 = (SharingEntry)item;
            composer2.startMovableGroup(-1108243637, sharingEntry2.getKey());
            if (index2 > 0) {
               composer2.startReplaceGroup(-1108246908);
               byte sizeDp = 16;
               float dpSize = ComposeUnits.dp((float)sizeDp);
               sizeDp = 16;
               NebulaUiPrimitives.renderSectionAlt(dpSize, ComposeUnits.dp((float)sizeDp), composer2, 54, 0);
               composer2.endReplaceGroup();
            } else {
               composer2.startReplaceGroup(4131311);
               composer2.endReplaceGroup();
            }

            Object list2 = map.get(sharingEntry2.getKey());
            if (list2 == null) {
               list2 = CollectionsKt.emptyList();
            }

            List list3 = ((List) list2);
            Iterable iterable2 = list3;
            Collection list4 = new ArrayList();

            for (Object item2 : iterable2) {
               ConfigSharingUi.ImportSettingKey importSettingKey = (ConfigSharingUi.ImportSettingKey)item2;
               if (set.contains(importSettingKey)) {
                  list4.add(item2);
               }
            }

            List list5 = (List)list4;
            Iterable iterable3 = list5;
            int index3;
            if (iterable3 instanceof Collection && ((Collection)iterable3).isEmpty()) {
               index3 = 0;
            } else {
               int index4 = 0;

               for (Object item3 : iterable3) {
                  ConfigSharingUi.ImportSettingKey importSettingKey2 = (ConfigSharingUi.ImportSettingKey)item3;
                  if (Objects.equals(snapshotStateMap2.get(importSettingKey2), true)) {
                     if (++index4 < 0) {
                        CollectionsKt.throwCountOverflow();
                     }
                  }
               }

               index3 = index4;
            }

            int index5 = index3;
            boolean changed = composer2.changed(list3);
            Object obj = composer2.rememberedValue();
            if (!changed && obj != Composer.Companion.getEmpty()) {
               list2 = obj;
            } else {
               Iterable iterable4 = list3;
               Map map2 = GroupingKt.eachCount(new ConfigSharingUi.Holder(iterable4));
               LinkedHashMap map3 = new LinkedHashMap();

               for (Entry entry : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
                  int index6 = ((Number)entry.getValue()).intValue();
                  if (index6 > 1) {
                     map3.put(entry.getKey(), entry.getValue());
                  }
               }

               Object keys = map3.keySet();
               composer2.updateRememberedValue(keys);
               list2 = ((keys));
            }

            Set set2 = (Set)list2;
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 16;
            float dpSize2 = ComposeUnits.dp((float)sizeDp2);
            byte sizeDp3 = 4;
            Modifier modifier2 = ComposeLayout.paddingHV(modifier, dpSize2, ComposeUnits.dp((float)sizeDp3));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp4 = 12;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp4));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope2 = RowScopeInstance.INSTANCE;
            Modifier modifier4 = ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2);
            boolean matched = !list3.isEmpty();
            Object item5 = null;
            Object item6 = null;
            Object item7 = null;
            boolean matched2 = composer2.changed(snapshotStateMap) | composer2.changedInstance(sharingEntry2);
            byte sizeDp5 = 0;
            Object cachedValue = composer2.rememberedValue();
            Object item8;
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
               item8 = cachedValue;
            } else {
               Object item9 = null;
               Object item10 = null;
               Object item11 = null;
               boolean matched3 = matched;
               Modifier modifier5 = modifier4;
               Function0 action = () -> ConfigSharingUi.getObservableMap(snapshotStateMap, sharingEntry2);
               modifier4 = modifier5;
               matched = matched3;
               item5 = item11;
               item6 = item10;
               item7 = item9;
               composer2.updateRememberedValue(action);
               item8 = action;
            }

            Modifier modifier6 = ComposeInteraction.pointerHoverIcon(ComposeUiReflectBridge.ClickableKt_clickable_oSLSa3U$default(
                  modifier4, matched, (String)item5, (Role)item6, (MutableInteractionSource)item7, (Function0)item8, 14, null
               ), !list3.isEmpty() ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(), false, 2);
            byte sizeDp6 = 7;
            matched2 = false;
            Modifier modifier7 = ComposeLayout.paddingHVDefault(modifier6, 0.0F, ComposeUnits.dp((float)sizeDp6), 1);
            androidx.compose.ui.Alignment.Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
            sizeDp5 = 8;
            HorizontalOrVertical horizontalOrVertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp5));
            cachedValue = horizontalOrVertical2;
            short mask2 = 432;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(
               (androidx.compose.foundation.layout.Arrangement.Horizontal)cachedValue, centerVertically2, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier7);
            Painter painter = ComposeImageResources.rememberIconPainter(
               Objects.equals(snapshotStateMap.get(sharingEntry2.getKey()), true) ? "chevron-down" : "chevron-right", composer2, 0
            );
            String str = Objects.equals(snapshotStateMap.get(sharingEntry2.getKey()), true) ? "Collapse " + sharingEntry2.getKey() : "Expand " + sharingEntry2.getKey();
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), !list3.isEmpty() ? 1.0F : 0.5F);
            Modifier Companion = Modifier.Companion;
            byte sizeDp7 = 14;
            Modifier modifier9 = ComposeLayout.size(Companion, ComposeUnits.dp((float)sizeDp7));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, str, modifier9, color, composer2, 384 | Painter.$stable, 0);
            String key = sharingEntry2.getKey();
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onBackground(composer2, 6), !list3.isEmpty() ? 1.0F : 0.5F);
            long sp = TextUnitKt.getSp(13);
            long sp2 = TextUnitKt.getSp(17);
            int index7 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               key, null, color, null, sp, null, null, null, 0L, null, null, sp2, index7, false, 1, 0, null, body_medium_style, composer2, 24576, 25008, 108522
            );
            composer2.endNode();
            String text = index5 + " / " + list5.size();
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color2 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            long sp3 = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               text, null, color2, null, sp3, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24576, 0, 131050
            );
            boolean matched4 = !list5.isEmpty() && index5 == list5.size();
            boolean matched5 = (1 <= index5) && (index5 < list5.size());
            matched2 = !list5.isEmpty();
            boolean matched6 = matched4;
            boolean matched7 = composer2.changed(snapshotStateMap2) | composer2.changedInstance(list5);
            Object cachedValue2 = composer2.rememberedValue();
            Object item12;
            if (!matched7 && cachedValue2 != Composer.Companion.getEmpty()) {
               item12 = cachedValue2;
            } else {
               Function1 callback = boolVal -> ConfigSharingUi.resolveObservableMap(snapshotStateMap2, list5, ((java.lang.Boolean) boolVal).booleanValue());
               matched6 = matched4;
               composer2.updateRememberedValue(callback);
               item12 = callback;
            }

            NebulaUiPrimitives.renderSection(matched6, (Function1)item12, null, matched2, matched5, composer2, 0, 4);
            composer2.endNode();
            if (!Objects.equals(snapshotStateMap.get(sharingEntry2.getKey()), true)) {
               composer2.startReplaceGroup(9195471);
               composer2.endReplaceGroup();
            } else {
               composer2.startReplaceGroup(7666520);
               Iterable iterable5 = list3;

               for (Object item4 : iterable5) {
                  ConfigSharingUi.ImportSettingKey importSettingKey3 = (ConfigSharingUi.ImportSettingKey)item4;
                  composer2.startMovableGroup(-426503794, importSettingKey3);
                  byte sizeDp8 = 44;
                  boolean matched8 = false;
                  float dpSize3 = ComposeUnits.dp((float)sizeDp8);
                  sizeDp8 = 16;
                  matched8 = false;
                  NebulaUiPrimitives.renderSectionAlt(dpSize3, ComposeUnits.dp((float)sizeDp8), composer2, 54, 0);
                  SharingEntry sharingEntry3 = new SharingEntry(importSettingKey3.getName(), importSettingKey3, set.contains(importSettingKey3));
                  boolean matched9 = getItemSet(state).contains(importSettingKey3);
                  matched8 = composer2.changed(snapshotStateMap2) | composer2.changed(importSettingKey3);
                  Object cachedMeasure = composer2.rememberedValue();
                  if (!matched8 && cachedMeasure != Composer.Companion.getEmpty()) {
                     item5 = cachedMeasure;
                  } else {
                     boolean matched10 = matched9;
                     SharingEntry sharingEntry4 = sharingEntry3;
                     Function0 action2 = () -> ConfigSharingUi.getObservableMapAlt(snapshotStateMap2, importSettingKey3);
                     sharingEntry3 = sharingEntry4;
                     matched9 = matched10;
                     composer2.updateRememberedValue(action2);
                     item5 = action2;
                  }

                  ConfigShareDialog.renderPanelEntry(
                     sharingEntry3,
                     matched9,
                     (Function0)item5,
                     ComposableLambdaKt.rememberComposableLambda(-2042479888, true, ((kotlin.jvm.functions.Function5) (rowScope, sharingEntry, boolVal, composer, number) -> ConfigSharingUi.renderContent(set2, importSettingKey3, set, (androidx.compose.foundation.layout.RowScope) rowScope, (SharingEntry) sharingEntry, ((java.lang.Boolean) boolVal).booleanValue(), (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                     composer2,
                     3072 | SharingEntry.STABLE_MASK
                  );
                  composer2.endMovableGroup();
               }

               composer2.endReplaceGroup();
            }

            composer2.endMovableGroup();
         }
      } else {
         composer2.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderContentAlt(
      Set set, SnapshotStateMap snapshotStateMap, androidx.compose.runtime.State state, List list, Map map, SnapshotStateMap snapshotStateMap2, Composer composer2, int idx
   ) {
      if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
         byte sizeDp = 8;
         Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp));
         byte sizeDp2 = 48;
         Modifier Companion = Modifier.Companion;
         Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
         Modifier modifier2 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
         androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
         short mask = 390;
         androidx.compose.foundation.layout.Arrangement.Horizontal start2 = Arrangement.INSTANCE.getStart();
         MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(start2, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier2);
         RowScope rowScope = RowScopeInstance.INSTANCE;
         Modifier modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
         int index = 4;
         int index2 = 0;
         NebulaUiPrimitives.renderSection(
            "Modules",
            ComposeLayout.paddingLTRB(modifier4, ComposeUnits.dp((float)index), 0.0F, 0.0F, 0.0F, 14),
            composer2,
            6,
            0
         );
         boolean flag = !set.isEmpty() && getItemSet(state).size() == set.size();
         index = set.size();
         index2 = getItemSet(state).size();
         boolean matched = (1 <= index2) && (index2 < index);
         boolean matched2 = !set.isEmpty();
         boolean matched3 = composer2.changed(snapshotStateMap) | composer2.changedInstance(set);
         Object remembered = ComposeStateUtils.remember(composer2, matched3, () -> (Function0) (() -> ConfigSharingUi.resolveObservableMap(snapshotStateMap, set)));

         ConfigShareDialog.renderPanelExtra(flag, matched, matched2, (Function0)remembered, composer2, 0);
         composer2.endNode();
         NebulaUiPrimitives.renderSectionExtra(
            null,
            ComposableLambdaKt.rememberComposableLambda(-579881998, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> ConfigSharingUi.renderContent(list, map, snapshotStateMap2, set, snapshotStateMap, state, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
            composer2,
            48,
            1
         );
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderContent(ConfigPayload configPayload, Function0 action, Function0 action2, int idx, Composer composer, int changed) {
      renderSection(configPayload, action, action2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit renderContentAlt(RowScope rowScope, SharingEntry sharingEntry, int idx, Composer composer, int changed) {
      renderSection(rowScope, sharingEntry, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit renderContentAlt(boolean flag, boolean flag2, Function1 callback, int idx, Composer composer, int changed) {
      renderSectionAlt(flag, flag2, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   static final void processConfigPayload(ConfigPayload configPayload, Set set, boolean flag) {
      Map map = resolveLookupMap();
      Set set2 = new LinkedHashSet();
      int idx = 0;
      int index = 0;

      for (Entry entry : ((Iterable<java.util.Map.Entry>)(configPayload.getM().entrySet()))) {
         String key = (String)entry.getKey();
         Map value = (Map)entry.getValue();
         if (set.contains(key)) {
            ConfigManager configManager = (ConfigManager)map.get(key);
            if (configManager == null) {
               Iterable values = value.values();
               int index2 = 0;

               for (Object item : values) {
                  Map map2 = (Map)item;
                  int count = map2.size();
                  index2 += count;
               }

               index += index2;
            } else {
               ConfigManager configManager2 = configManager;

               for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(value.entrySet()))) {
                  String key2 = (String)entry2.getKey();
                  Map value2 = (Map)entry2.getValue();
                  SettingCategory settingCategory = configManager2.findCategory(key2);
                  if (settingCategory == null) {
                     index += value2.size();
                  } else {
                     SettingCategory settingCategory2 = settingCategory;

                     for (Entry entry3 : ((Iterable<java.util.Map.Entry>)(value2.entrySet()))) {
                        String key3 = (String)entry3.getKey();
                        byte[] value3 = (byte[])entry3.getValue();
                        Setting setting = settingCategory2.resolveSetting(key3);
                        if (setting == null) {
                           index++;
                        } else {
                           Setting setting2 = setting;
                           if (!isSetting(setting2, flag)) {
                              index++;
                           } else {
                              Object obj;
                              try {
                                 setting2.decodeFromBytes(value3);
                                 obj = KotlinResultUtils.of(Unit.INSTANCE);
                              } catch (Throwable throwable) {
                                 obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                              }

                              if (KotlinStdlib.resultIsSuccess(obj)) {
                                 Unit unit = (Unit)obj;
                                 idx++;
                                 set2.add(configManager2);
                              }

                              Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
                              if (ex != null) {
                                 Throwable ex2 = ex;
                                 index++;
                                 NebulaClient.INSTANCE
                                    .getLOGGER()
                                    .error("Config import: failed to apply '" + key + "/" + key2 + "/" + key3 + "'", ex2);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      Iterable iterable = set2;
      int index3;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         index3 = 0;
      } else {
         int index4 = 0;

         for (Object item2 : iterable) {
            ConfigManager configManager3 = (ConfigManager)item2;
            if (!configManager3.saveConfig()) {
               if (++index4 < 0) {
                  CollectionsKt.throwCountOverflow();
               }
            }
         }

         index3 = index4;
      }

      int index5 = index3;
      if (index5 > 0) {
         String str = valueWithDefaults(index5, "module", null, 4, null);
         NebulaChatLogger.processTextPrimary(
            "Config", "Imported config: " + idx + " applied in memory, " + index + " skipped. Failed to save " + str + ". Changes may be lost on restart."
         );
      } else if (idx == 0) {
         NebulaChatLogger.processTextPrimary("Config", "No settings were applied: " + index + " skipped");
      } else if (index > 0) {
         NebulaChatLogger.processTextPrimary("Config", "Imported config: " + idx + " applied, " + index + " skipped");
      } else {
         NebulaChatLogger.processTextAlternate("Config", "Imported config: " + idx + " settings applied");
      }
   }

   public static final void renderSectionPrimary(ConfigPayload configPayload, Function0 action, Function0 action2, Composer composer, int idx) {
      renderSection(configPayload, action, action2, composer, idx);
   }

   public static final Object resolveTextAlt(String str) {
      return decodeConfigSharePayload(str);
   }

   public static final void renderSectionPrimary(Function0 action, Composer composer, int idx) {
      renderSection(action, composer, idx);
   }

   public static final void renderSectionPrimary(RowScope rowScope, SharingEntry sharingEntry, Composer composer, int idx) {
      renderSection(rowScope, sharingEntry, composer, idx);
   }

public static final class Holder implements Grouping {
      public final Iterable iterable;

      public Holder(Iterable iterable2) {
         this.iterable = iterable2;
      }

      @Override
      public Iterator sourceIterator() {
         return this.iterable.iterator();
      }

      @Override
      public Object keyOf(Object obj) {
         ConfigSharingUi.ImportSettingKey importSettingKey = (ConfigSharingUi.ImportSettingKey)obj;
         return importSettingKey.getName();
      }
   }

   public final static class ImportSettingKey {
      public final String module;
      public final String category;
      public final String name;

      public ImportSettingKey(String module2, String category2, String name2) {
         this.module = module2;
         this.category = category2;
         this.name = name2;
      }

      public final String getModule() {
         return this.module;
      }

      public final String getCategory() {
         return this.category;
      }

      public final String getName() {
         return this.name;
      }

      @Override
      public String toString() {
         String name2 = this.name;
         String category2 = this.category;
         String module2 = this.module;
         return "ImportSettingKey(module=" + module2 + ", category=" + category2 + ", name=" + name2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.module.hashCode();
         idx = idx * 31 + this.category.hashCode();
         return idx * 31 + this.name.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ConfigSharingUi.ImportSettingKey)) {
            return false;
         } else {
            ConfigSharingUi.ImportSettingKey importSettingKey = (ConfigSharingUi.ImportSettingKey)other;
            if (!Objects.equals(this.module, importSettingKey.module)) {
               return false;
            } else {
               return (Objects.equals(this.category, importSettingKey.category)) && (Objects.equals(this.name, importSettingKey.name));
            }
         }
      }
   }


   public final static class ModuleData {
      public final ConfigManager manager;
      public final ModuleBase module;
      public final int settingCount;

      public ModuleData(ConfigManager manager2, ModuleBase module2, int settingCount2) {
         this.manager = manager2;
         this.module = module2;
         this.settingCount = settingCount2;
      }

      public final ConfigManager getManager() {
         return this.manager;
      }

      public final ModuleBase getModule() {
         return this.module;
      }

      public final int getSettingCount() {
         return this.settingCount;
      }

      public final String getClient() {
         return this.module != null ? this.module.getCategoryName() : (this.manager != null ? "Client" : "Unknown modules");
      }

      @Override
      public String toString() {
         int settingCount2 = this.settingCount;
         ModuleBase module2 = this.module;
         ConfigManager manager2 = this.manager;
         return "ModuleData(manager=" + manager2 + ", module=" + module2 + ", settingCount=" + settingCount2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.manager == null ? 0 : this.manager.hashCode();
         idx = idx * 31 + (this.module == null ? 0 : this.module.hashCode());
         return idx * 31 + Integer.hashCode(this.settingCount);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ConfigSharingUi.ModuleData)) {
            return false;
         } else {
            ConfigSharingUi.ModuleData moduleData = (ConfigSharingUi.ModuleData)other;
            if (!Objects.equals(this.manager, moduleData.manager)) {
               return false;
            } else {
               return (Objects.equals(this.module, moduleData.module)) && (this.settingCount == moduleData.settingCount);
            }
         }
      }
   }
}
