package zip.nebula.client.config;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.command.CommandKeybind;
import zip.nebula.client.command.CommandKeybindManager;
import zip.nebula.client.config.setting.ConflictEntry;
import zip.nebula.client.config.setting.ConflictInfo;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.LocatedKeybindSetting;
import zip.nebula.client.feature.mining.hotm.HotmValidationSeverity;

public final class CommandBindsManager {

    public static final CommandBindsManager INSTANCE = new CommandBindsManager();

    public static ConflictInfo invokeWithDefaults(CommandBindsManager commandBindsManager, Keybind keybind, KeybindSetting keybindSetting, Integer intVal, int idx, Object obj) {
        if ((idx & 2) != 0) {
            keybindSetting = null;
        }
        if ((idx & 4) != 0) {
            intVal = null;
        }
        return commandBindsManager.resolveKeybind(keybind, keybindSetting, intVal);
    }

    public final ConflictInfo resolveCount(int idx, Keybind keybind) {
        return invokeWithDefaults(this, keybind, null, idx, 2, null);
    }

    private ConflictInfo resolveKeybind(Keybind keybind, KeybindSetting keybindSetting, Integer intVal) {
        Object obj = null;
        HotmValidationSeverity hotmValidationSeverity = null;
        if (keybind.isState()) {
            return null;
        } else {
            List list;
            boolean flag;
            label142: {
                list = KeybindCatalog.INSTANCE.getItems();
                if (keybindSetting != null) {
                    Iterable iterable = list;
                    label138: {
                        for (Object item : iterable) {
                            LocatedKeybindSetting locatedKeybindSetting = (LocatedKeybindSetting) item;
                            if (locatedKeybindSetting.getSetting() == keybindSetting) {
                                obj = item;
                                break label138;
                            }
                        }
                        obj = null;
                    }
                    if (((LocatedKeybindSetting) obj != null) && (((LocatedKeybindSetting) obj).isMacroKeybind())) {
                        flag = true;
                        break label142;
                    }
                }
                flag = false;
            }
            boolean matched = flag;
            Iterable iterable2 = list;
            Collection list2 = new ArrayList();
            for (Object item2 : iterable2) {
                LocatedKeybindSetting locatedKeybindSetting2 = (LocatedKeybindSetting) item2;
                if (locatedKeybindSetting2.getSetting() != keybindSetting && locatedKeybindSetting2.isAccessible() && ((Keybind) locatedKeybindSetting2.getSetting().getValue()).isKeybind(keybind)) {
                    list2.add(item2);
                }
            }
            iterable2 = (List) list2;
            list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
            for (Object item3 : iterable2) {
                LocatedKeybindSetting locatedKeybindSetting3 = (LocatedKeybindSetting) item3;
                list2.add(new ConflictEntry(locatedKeybindSetting3.getDisplayName(), locatedKeybindSetting3.getOwnerName(), locatedKeybindSetting3.isMacroKeybind()));
            }
            List list3 = (List) list2;
            Iterable keybinds = CommandKeybindManager.INSTANCE.getKeybinds();
            Collection list4 = new ArrayList();
            int idx = 0;
            for (Object item4 : keybinds) {
                int index = idx++;
                if (index < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                CommandKeybind commandKeybind = (CommandKeybind) item4;
                if ((intVal == null || index != intVal) && commandKeybind.getEntry().isKeybind(keybind)) {
                    list4.add(item4);
                }
            }
            Iterable iterable3 = (List) list4;
            Collection list5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable3, 10));
            for (Object item5 : iterable3) {
                CommandKeybind commandKeybind2 = (CommandKeybind) item5;
                list5.add(new ConflictEntry(commandKeybind2.getText(), "Command Binds", false));
            }
            List list6 = (List) list5;
            List list7 = CollectionsKt.plus(list3, list6);
            if (list7.isEmpty()) {
                return null;
            } else {
                label87: {
                    if (matched) {
                        Iterable iterable4 = list7;
                        if (iterable4 instanceof Collection && ((Collection) iterable4).isEmpty()) {
                            flag = false;
                        } else {
                            Iterator it = iterable4.iterator();
                            flag = false;
                            while (it.hasNext()) {
                                Object item6 = it.next();
                                ConflictEntry conflictEntry = (ConflictEntry) item6;
                                if (conflictEntry.isMacro()) {
                                    flag = true;
                                    break;
                                }
                            }
                        }
                        if (flag) {
                            hotmValidationSeverity = HotmValidationSeverity.BLOCKED;
                            break label87;
                        }
                    }
                    hotmValidationSeverity = HotmValidationSeverity.WARNING;
                }
                HotmValidationSeverity hotmValidationSeverity2 = hotmValidationSeverity;
                return new ConflictInfo(hotmValidationSeverity2, list7);
            }
        }
    }

    public final ConflictInfo resolveTarget(KeybindSetting keybindSetting) {
        return invokeWithDefaults(this, (Keybind) keybindSetting.getValue(), keybindSetting, null, 4, null);
    }

    public final ConflictInfo resolveTarget(KeybindSetting keybindSetting, Keybind keybind) {
        return invokeWithDefaults(this, keybind, keybindSetting, null, 4, null);
    }
}
