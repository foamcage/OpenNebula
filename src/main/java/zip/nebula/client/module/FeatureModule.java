package zip.nebula.client.module;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.command.NebulaCommandRegistry;
import zip.nebula.client.config.SettingsOwner;
import zip.nebula.client.core.EventModuleBase;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;

public abstract class FeatureModule extends EventModuleBase {

    public final List eventListeners = CollectionsKt.emptyList();

    public final List macros = CollectionsKt.emptyList();

    public final List features = CollectionsKt.emptyList();

    public final List commands = CollectionsKt.emptyList();



    @Override
    public void registerFeatures() {
        if (this.isAccessible()) {
            Iterable eventListeners2 = this.getEventListeners();
            int idx = 0;
            for (Object item : eventListeners2) {
                if (!(item instanceof FeatureBase) || !((FeatureBase) item).hasRequiredRole()) {
                    ClientEventBus.processPayloadPrimary(item);
                }
            }
            MacroBase.COMPANION.registerMacros(this.getMacros());
            eventListeners2 = this.getFeatures();
            idx = 0;
            for (Object item2 : eventListeners2) {
                NebulaCommandRegistry.INSTANCE.registerCommand(item2);
            }
            Iterable eventListeners3 = this.getEventListeners();
            Collection list = new ArrayList();
            for (Object item3 : eventListeners3) {
                if (item3 instanceof SettingsOwner) {
                    list.add(item3);
                }
            }
            Iterable iterable = CollectionsKt.plus((List) list, this.getMacros());
            list = new ArrayList();
            for (Object item4 : iterable) {
                SettingsOwner settingsOwner = (SettingsOwner) item4;
                if (!(settingsOwner instanceof FeatureBase) || !((FeatureBase) settingsOwner).hasRequiredRole()) {
                    list.add(item4);
                }
            }
            Iterable iterable2 = (List) list;
            list = new ArrayList();
            for (Object item5 : iterable2) {
                SettingsOwner settingsOwner2 = (SettingsOwner) item5;
                Iterable featureSettings = settingsOwner2.getFeatureSettings();
                CollectionsKt.addAll(list, featureSettings);
            }
            List list2 = (List) list;
            Iterable registered_modules = ModuleRegistry.INSTANCE.getREGISTERED_MODULES();
            Map map = new LinkedHashMap();
            for (Object item6 : registered_modules) {
                ModuleBase moduleBase = (ModuleBase) item6;
                String categoryName2 = moduleBase.getCategoryName();
                Object obj = map.get(categoryName2);
                Object item7;
                if (obj == null) {
                    List list3 = new ArrayList();
                    map.put(categoryName2, list3);
                    item7 = list3;
                } else {
                    item7 = obj;
                }
                List list4 = (List) item7;
                list4.add(item6);
            }
            idx = CollectionsKt.flatten(map.values()).indexOf(this);
            HudLayoutRegistry.INSTANCE.processText(this.getModuleName(), idx, CollectionsKt.distinct(CollectionsKt.plus(list2, this.getCommands())), this.getAccentColor());
        }
        super.registerFeatures();
    }


    public List getEventListeners() {
        return this.eventListeners;
    }


    @Override
    public void unregisterFeatures() {
        Iterable eventListeners2 = this.getEventListeners();
        for (Object item : eventListeners2) {
            if (!(item instanceof FeatureBase) || !((FeatureBase) item).hasRequiredRole()) {
                ClientEventBus.processPayload(item);
            }
        }
        super.unregisterFeatures();
    }

    public List getMacros() {
        return this.macros;
    }

    public List getFeatures() {
        return this.features;
    }

    public List getCommands() {
        return this.commands;
    }

    public FeatureModule(String str, String str2, String str3) {
        super(str, str2, str3);
    }

    static {
    }
}
