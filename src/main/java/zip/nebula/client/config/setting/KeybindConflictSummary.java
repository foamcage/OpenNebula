package zip.nebula.client.config.setting;

import java.util.Collection;
import java.util.List;
import zip.nebula.client.feature.mining.hotm.HotmValidationSeverity;

public final class KeybindConflictSummary {

    public final List entries;

    public final boolean hasUnmodifiedBind;

    public final int combinedModifierMask;

    public final HotmValidationSeverity conflictLevel;


    public final int getCombinedModifierMask() {
        return this.combinedModifierMask;
    }

    public final List getEntries() {
        return this.entries;
    }

    public final HotmValidationSeverity getConflictLevel() {
        return this.conflictLevel;
    }

    public KeybindConflictSummary(List entries2) {
        HotmValidationSeverity hotmValidationSeverity = null;
        this.entries = entries2;
        Iterable entries3 = this.entries;
        byte sizeDp = 0;
        boolean flag;
        if (entries3 instanceof Collection && ((Collection) entries3).isEmpty()) {
            flag = false;
        } else {
            label72: {
                for (Object item : entries3) {
                    KeybindEntry keybindEntry = (KeybindEntry) item;
                    if (keybindEntry.getBoundKey().getModifiers() == 0) {
                        flag = true;
                        break label72;
                    }
                }
                flag = false;
            }
        }
        boolean matched = flag;
        this.hasUnmodifiedBind = matched;
        entries3 = this.entries;
        sizeDp = 0;
        int idx = sizeDp;
        for (Object item2 : entries3) {
            KeybindEntry keybindEntry2 = (KeybindEntry) item2;
            idx |= keybindEntry2.getBoundKey().getModifiers();
        }
        this.combinedModifierMask = idx;
        HotmValidationSeverity hotmValidationSeverity2 = null;
        int index = 0;
        int count = this.entries.size();
        hotmValidationSeverity = null;
        label44: for (; index < count; index++) {
            int index2 = index + 1;
            for (int i = this.entries.size(); index2 < i; index2++) {
                KeybindEntry keybindEntry3 = (KeybindEntry) this.entries.get(index);
                KeybindEntry keybindEntry4 = (KeybindEntry) this.entries.get(index2);
                if (keybindEntry3.getBoundKey().isKeybind(keybindEntry4.getBoundKey())) {
                    if (keybindEntry3.isConflictHighlighted() && keybindEntry4.isConflictHighlighted()) {
                        hotmValidationSeverity = HotmValidationSeverity.BLOCKED;
                        break label44;
                    }
                    hotmValidationSeverity2 = HotmValidationSeverity.WARNING;
                }
            }
        }
        if (hotmValidationSeverity == null) {
            hotmValidationSeverity = hotmValidationSeverity2;
        }
        this.conflictLevel = hotmValidationSeverity;
    }

    public final boolean hasUnmodifiedBind() {
        return this.hasUnmodifiedBind;
    }
}
