package zip.nebula.client.config;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.LocatedKeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.module.FeatureModule;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.module.ModuleRegistry;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
public final class KeybindCatalog {

    public static final KeybindCatalog INSTANCE = new KeybindCatalog();

    public static final boolean isFeatureBase(FeatureBase featureBase) {
        return featureBase.hasRequiredRole();
    }

    private static final void processLookupMap(Map map, LinkedHashMap map2, HashSet set, ConfigManager configManager, String str, boolean flag, ModuleBase moduleBase) {
        KeybindSetting keybindSetting = null;
        Iterable categories = configManager.getCategories();
        for (Object item : categories) {
            SettingCategory settingCategory = (SettingCategory) item;
            Iterable settings = settingCategory.getSettings();
            Collection list = new ArrayList();
            for (Object item2 : settings) {
                if (item2 instanceof KeybindSetting) {
                    list.add(item2);
                }
            }
            settings = (List) list;
            for (Object item3 : settings) {
                MacroBase macroBase;
                String text;
                LocatedKeybindSetting locatedKeybindSetting;
                label66: {
                    keybindSetting = (KeybindSetting) item3;
                    macroBase = (MacroBase) map.get(keybindSetting);
                    if (macroBase != null) {
                        ModuleBase parentModule = macroBase.getParentModule();
                        if (parentModule != null) {
                            text = parentModule.getModuleName();
                            if (text != null) {
                                break label66;
                            }
                        }
                    }
                    text = str;
                }
                boolean matched;
                String text2;
                String text3;
                label59: {
                    text2 = settingCategory.getCategoryName();
                    text3 = macroBase != null ? macroBase.getMacroName() : null;
                    if (macroBase != null) {
                        ModuleBase parentModule2 = macroBase.getParentModule();
                        if (parentModule2 != null) {
                            matched = parentModule2.isAccessible();
                            break label59;
                        }
                    }
                    matched = flag;
                }
                ModuleBase moduleBase2;
                label49: {
                    matched = matched && !set.contains(keybindSetting.getCategory());
                    if (macroBase != null) {
                        moduleBase2 = macroBase.getParentModule();
                        if (moduleBase2 != null) {
                            break label49;
                        }
                    }
                    moduleBase2 = moduleBase;
                }
                locatedKeybindSetting = new LocatedKeybindSetting(keybindSetting, text, text2, text3, matched, moduleBase2);
                map2.putIfAbsent(keybindSetting, locatedKeybindSetting);
            }
        }
    }

    public final List getItems() {
        Iterable registeredMacros = MacroBase.COMPANION.getRegisteredMacros();
        Collection list = new ArrayList();
        for (Object item : registeredMacros) {
            MacroBase macroBase = (MacroBase) item;
            KeybindSetting toggleKeybind = macroBase.getToggleKeybind();
            Pair pair;
            if (toggleKeybind != null) {
                KeybindSetting keybindSetting = toggleKeybind;
                pair = TuplesKt.to(keybindSetting, macroBase);
            } else {
                pair = null;
            }
            if (pair != null) {
                Pair pair2 = pair;
                list.add(pair2);
            }
        }
        Map map = MapsKt.toMap((List) list);
        LinkedHashMap map2 = new LinkedHashMap();
        Sequence sequence = CollectionsKt.asSequence(ModuleRegistry.INSTANCE.getREGISTERED_MODULES());
        sequence = SequencesKt.flatMapIterable(SequencesKt.filter(sequence, KeybindCatalog.PrimaryHolder.INSTANCE), ((kotlin.jvm.functions.Function1) featureModule -> KeybindCatalog.resolveIterable((FeatureModule) featureModule)));
        sequence = SequencesKt.filter(SequencesKt.filter(sequence, KeybindCatalog.Holder.INSTANCE), ((kotlin.jvm.functions.Function1) featureBase -> KeybindCatalog.isFeatureBase((FeatureBase) featureBase)));
        list = new HashSet();
        for (Object item2 : KotlinResultUtils.iterable(sequence)) {
            FeatureBase featureBase2 = (FeatureBase) item2;
            list.add(featureBase2.getSettingCategory());
        }
        HashSet set = (HashSet) list;
        processLookupMap(map, map2, set, ClientGeneralSettings.INSTANCE.getClient(), "Client", true, null);
        Iterable registered_modules = ModuleRegistry.INSTANCE.getREGISTERED_MODULES();
        for (Object item3 : registered_modules) {
            ModuleBase moduleBase = (ModuleBase) item3;
            processLookupMap(map, map2, set, moduleBase.getConfigManager(), moduleBase.getModuleName(), moduleBase.isAccessible(), moduleBase);
        }
        Iterable registeredMacros2 = MacroBase.COMPANION.getRegisteredMacros();
        for (Object item4 : registeredMacros2) {
            MacroBase macroBase2 = (MacroBase) item4;
            KeybindSetting toggleKeybind2 = macroBase2.getToggleKeybind();
            if (toggleKeybind2 != null) {
                KeybindSetting keybindSetting2 = toggleKeybind2;
                map2.putIfAbsent(keybindSetting2, new LocatedKeybindSetting(keybindSetting2, macroBase2.getParentModule().getModuleName(), keybindSetting2.getCategory().getCategoryName(), macroBase2.getMacroName(), macroBase2.getParentModule().isAccessible() && !set.contains(keybindSetting2.getCategory()), macroBase2.getParentModule()));
            }
        }
        return CollectionsKt.toList(map2.values());
    }

    public static final Iterable resolveIterable(FeatureModule featureModule) {
        return CollectionsKt.plus(featureModule.getEventListeners(), featureModule.getMacros());
    }

    public static final class Holder implements Function1 {

        public static final KeybindCatalog.Holder INSTANCE = new KeybindCatalog.Holder();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof FeatureBase;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }

    public static final class PrimaryHolder implements Function1 {

        public static final KeybindCatalog.PrimaryHolder INSTANCE = new KeybindCatalog.PrimaryHolder();

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }

        public final Boolean resolveActive(Object obj) {
            return obj instanceof FeatureModule;
        }
    }
}
