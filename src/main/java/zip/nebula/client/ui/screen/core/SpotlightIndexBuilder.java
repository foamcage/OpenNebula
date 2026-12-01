package zip.nebula.client.ui.screen.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.module.ModuleRegistry;
public final class SpotlightIndexBuilder {
   public static final SpotlightIndexBuilder INSTANCE = new SpotlightIndexBuilder();

   public final List resolveItems(boolean flag) {
      Iterable iterable = CollectionsKt.withIndex(MacroLifecycleManager.INSTANCE.getItems());
      int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16);
      Map map = new LinkedHashMap(idx);

      for (Object item : iterable) {
         IndexedValue indexed = (IndexedValue)item;
         int index = indexed.component1();
         MacroBase macroBase = (MacroBase)indexed.component2();
         Pair pair = TuplesKt.to(macroBase, index);
         map.put(pair.getFirst(), pair.getSecond());
      }

      Iterable registeredMacros = MacroBase.COMPANION.getRegisteredMacros();
      Collection list = new ArrayList();

      for (Object item2 : registeredMacros) {
         MacroBase macroBase2 = (MacroBase)item2;
         if (macroBase2.getParentModule().isAccessible()) {
            list.add(item2);
         }
      }

      Iterable iterable2 = (List)list;
      Collection list2 = new ArrayList();

      for (Object item3 : iterable2) {
         MacroBase macroBase3 = (MacroBase)item3;
         KeybindSetting toggleKeybind = macroBase3.getToggleKeybind();
         Pair pair2;
         if (toggleKeybind != null) {
            KeybindSetting keybindSetting2 = toggleKeybind;
            pair2 = TuplesKt.to(keybindSetting2, macroBase3);
         } else {
            pair2 = null;
         }

         if (pair2 != null) {
            Pair pair3 = pair2;
            list2.add(pair3);
         }
      }

      Map map2 = MapsKt.toMap((List)list2);
      LinkedHashSet set = new LinkedHashSet();
      HashMap map3 = new HashMap();
      Iterable registered_modules = ModuleRegistry.INSTANCE.getREGISTERED_MODULES();
      Collection list3 = new ArrayList();

      for (Object item4 : registered_modules) {
         ModuleBase moduleBase = (ModuleBase)item4;
         if (moduleBase.isAccessible()) {
            list3.add(item4);
         }
      }

      registered_modules = (List)list3;

      for (Object item5 : registered_modules) {
         ModuleBase moduleBase2 = (ModuleBase)item5;
         processOrderedSet(set, map3, moduleBase2.getModuleName(), moduleBase2.getConfigManager().getCategories());
      }

      CollectionsKt.addAll(set, map2.keySet());
      Sequence sequence = SequencesKt.map(
         SequencesKt.filter(
            SequencesKt.filter(CollectionsKt.asSequence(set), ((kotlin.jvm.functions.Function1) keybindSetting -> SpotlightIndexBuilder.isState((KeybindSetting) keybindSetting))), ((kotlin.jvm.functions.Function1) keybindSetting -> SpotlightIndexBuilder.matchesEnabled(flag, map2, (KeybindSetting) keybindSetting))
         ),
         ((kotlin.jvm.functions.Function1) keybindSetting -> SpotlightIndexBuilder.resolveLookupMap(map2, map3, map, (KeybindSetting) keybindSetting))
      );
      Comparator spotlightMatchComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         SpotlightEntry cmpSpotlightEntry = (SpotlightEntry)_cmpB1;
         Comparable cmpIsCurrentMacro = cmpSpotlightEntry.isCurrentMacro();
         cmpSpotlightEntry = (SpotlightEntry)_cmpA1;
         Comparable cmpComparable = cmpIsCurrentMacro;
         return ComparisonsKt.compareValues(cmpComparable, cmpSpotlightEntry.isCurrentMacro());
      });
      Comparator alternateEntryComparator = ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         int cmpIdx = (spotlightMatchComparator).compare(_cmpA2, _cmpB2);
         int cmpIdx2;
         if (cmpIdx != 0) {
            cmpIdx2 = cmpIdx;
         } else {
            SpotlightEntry cmpSpotlightEntry2 = (SpotlightEntry)_cmpB2;
            Comparable cmpIsMacro = cmpSpotlightEntry2.isMacro();
            cmpSpotlightEntry2 = (SpotlightEntry)_cmpA2;
            Comparable cmpComparable2 = cmpIsMacro;
            cmpIdx2 = ComparisonsKt.compareValues(cmpComparable2, cmpSpotlightEntry2.isMacro());
         }

         return cmpIdx2;
      });
      Comparator secondaryEntryComparator = ((java.util.Comparator) (_cmpA3, _cmpB3) -> {
         int cmpIdx3 = (alternateEntryComparator).compare(_cmpA3, _cmpB3);
         int cmpIdx22;
         if (cmpIdx3 != 0) {
            cmpIdx22 = cmpIdx3;
         } else {
            SpotlightEntry cmpSpotlightEntry3 = (SpotlightEntry)_cmpA3;
            Comparable cmpComparable3 = cmpSpotlightEntry3.getName().toLowerCase(Locale.ROOT);
            cmpSpotlightEntry3 = (SpotlightEntry)_cmpB3;
            Comparable cmpComparable22 = cmpComparable3;
            cmpIdx22 = ComparisonsKt.compareValues(cmpComparable22, cmpSpotlightEntry3.getName().toLowerCase(Locale.ROOT));
         }

         return cmpIdx22;
      });
      Comparator primaryEntryComparator = ((java.util.Comparator) (_cmpA4, _cmpB4) -> {
         int cmpIdx4 = (secondaryEntryComparator).compare(_cmpA4, _cmpB4);
         int cmpIdx23;
         if (cmpIdx4 != 0) {
            cmpIdx23 = cmpIdx4;
         } else {
            SpotlightEntry cmpSpotlightEntry4 = (SpotlightEntry)_cmpA4;
            Comparable cmpComparable4 = cmpSpotlightEntry4.getModuleName().toLowerCase(Locale.ROOT);
            cmpSpotlightEntry4 = (SpotlightEntry)_cmpB4;
            Comparable cmpComparable23 = cmpComparable4;
            cmpIdx23 = ComparisonsKt.compareValues(cmpComparable23, cmpSpotlightEntry4.getModuleName().toLowerCase(Locale.ROOT));
         }

         return cmpIdx23;
      });
      return SequencesKt.toList(SequencesKt.sortedWith(sequence, ((java.util.Comparator) (_cmpA5, _cmpB5) -> {
         int cmpIdx5 = (primaryEntryComparator).compare(_cmpA5, _cmpB5);
         int cmpIdx24;
         if (cmpIdx5 != 0) {
            cmpIdx24 = cmpIdx5;
         } else {
            SpotlightEntry cmpSpotlightEntry5 = (SpotlightEntry)_cmpA5;
            Comparable cmpComparable5 = cmpSpotlightEntry5.getCategoryName().toLowerCase(Locale.ROOT);
            cmpSpotlightEntry5 = (SpotlightEntry)_cmpB5;
            Comparable cmpComparable24 = cmpComparable5;
            cmpIdx24 = ComparisonsKt.compareValues(cmpComparable24, cmpSpotlightEntry5.getCategoryName().toLowerCase(Locale.ROOT));
         }

         return cmpIdx24;
      })));
   }

   private static final void processOrderedSet(LinkedHashSet set, HashMap map, String str, Set set2) {
      Iterable iterable = set2;

      for (Object item : iterable) {
         SettingCategory settingCategory = (SettingCategory)item;
         Iterable settings = settingCategory.getSettings();
         Collection list = new ArrayList();

         for (Object item2 : settings) {
            if (item2 instanceof KeybindSetting) {
               list.add(item2);
            }
         }

         settings = (List)list;

         for (Object item3 : settings) {
            KeybindSetting keybindSetting = (KeybindSetting)item3;
            set.add(keybindSetting);
            map.putIfAbsent(keybindSetting, new SpotlightIndexBuilder.NonMacroKeybindLocation(str, settingCategory.getCategoryName()));
         }
      }
   }

   public static final boolean isState(KeybindSetting keybindSetting) {
      return !keybindSetting.isHidden();
   }

   public static final boolean matchesEnabled(boolean flag, Map map, KeybindSetting keybindSetting) {
      return flag || map.containsKey(keybindSetting);
   }

   public static final SpotlightEntry resolveLookupMap(Map map, HashMap map2, Map map3, KeybindSetting keybindSetting) {
      MacroBase macroBase;
      String str;
      String text;
      String text2;
      label87: {
         macroBase = (MacroBase)map.get(keybindSetting);
         str = ((Keybind)keybindSetting.getValue()).isState() ? "None" : ((Keybind)keybindSetting.getValue()).getText();
         text = keybindSetting.hashCode() + ":" + keybindSetting.getName();
         if (macroBase != null) {
            text2 = macroBase.getMacroName();
            if (text2 != null) {
               break label87;
            }
         }

         text2 = keybindSetting.getName();
      }

      String text3;
      label82: {
         if (macroBase != null) {
            text3 = macroBase.getDescription();
            if (text3 != null) {
               String text4 = text3;
               String text5 = text2;
               String text6 = text;
               boolean flag = !StringsKt.isBlank(text4);
               text = text6;
               text2 = text5;
               text3 = flag ? text4 : null;
               if ((flag ? text4 : null) != null) {
                  break label82;
               }
            }
         }

         text3 = keybindSetting.getDescription();
         if (text3 == null) {
            text3 = "No description";
         }
      }

      String text7;
      String text8;
      boolean matched;
      label92: {
         text8 = str;
         matched = ((Keybind)keybindSetting.getValue()).isState();
         if (macroBase != null) {
            ModuleBase parentModule = macroBase.getParentModule();
            if (parentModule != null) {
               text7 = parentModule.getModuleName();
               if (text7 != null) {
                  break label92;
               }
            }
         }

         SpotlightIndexBuilder.NonMacroKeybindLocation nonMacroKeybindLocation = (SpotlightIndexBuilder.NonMacroKeybindLocation)map2.get(keybindSetting);
         if (nonMacroKeybindLocation != null) {
            text7 = nonMacroKeybindLocation.getModuleName();
            if (text7 != null) {
               break label92;
            }
         }

         text7 = "Unknown";
      }

      String text9;
      label93: {
         SpotlightIndexBuilder.NonMacroKeybindLocation nonMacroKeybindLocation2 = (SpotlightIndexBuilder.NonMacroKeybindLocation)map2.get(keybindSetting);
         if (nonMacroKeybindLocation2 != null) {
            text9 = nonMacroKeybindLocation2.getCategoryName();
            if (text9 != null) {
               break label93;
            }
         }

         if (macroBase != null) {
            ModuleBase parentModule2 = macroBase.getParentModule();
            if (parentModule2 != null) {
               text9 = parentModule2.getCategoryName();
               break label93;
            }
         }

         text9 = "General";
      }

      boolean matched2 = macroBase != null;
      boolean matched3 = macroBase != null && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), macroBase);
      Integer intVal;
      if (macroBase != null) {
         boolean matched4 = matched3;
         boolean matched5 = matched2;
         String text10 = text9;
         String text11 = text7;
         boolean matched6 = matched;
         String text12 = text3;
         String text13 = text2;
         String text14 = text;
         Integer intVal2 = (Integer)map3.get(macroBase);
         text = text14;
         text2 = text13;
         text3 = text12;
         text8 = str;
         matched = matched6;
         text7 = text11;
         text9 = text10;
         matched2 = matched5;
         matched3 = matched4;
         intVal = intVal2;
      } else {
         intVal = null;
      }

      Integer intVal3 = intVal;
      boolean matched7 = matched3;
      boolean matched8 = matched2;
      String text15 = text9;
      String text16 = text7;
      boolean matched9 = matched;
      String text17 = text8;
      String text18 = text3;
      String text19 = text2;
      String text20 = text;
      return new SpotlightEntry(text20, text19, text18, text17, matched9, text16, text15, matched8, matched7, intVal3, keybindSetting);
   }



   public static final class NonMacroKeybindLocation {
      public final String moduleName;
      public final String categoryName;

      public NonMacroKeybindLocation(String moduleName2, String categoryName2) {
         this.moduleName = moduleName2;
         this.categoryName = categoryName2;
      }

      public final String getModuleName() {
         return this.moduleName;
      }

      public final String getCategoryName() {
         return this.categoryName;
      }

      @Override
      public String toString() {
         return "NonMacroKeybindLocation(moduleName=" + this.moduleName + ", categoryName=" + this.categoryName + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.moduleName.hashCode();
         return idx * 31 + this.categoryName.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SpotlightIndexBuilder.NonMacroKeybindLocation)) {
            return false;
         } else {
            SpotlightIndexBuilder.NonMacroKeybindLocation nonMacroKeybindLocation = (SpotlightIndexBuilder.NonMacroKeybindLocation)other;
            return (Objects.equals(this.moduleName, nonMacroKeybindLocation.moduleName)) && (Objects.equals(this.categoryName, nonMacroKeybindLocation.categoryName));
         }
      }
   }



}
