package zip.nebula.client.ui.screen.settings;

import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.ui.Modifier;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.List;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.config.setting.KeybindEntry;
import zip.nebula.client.ui.screen.settings.keybinds.KeybindsInspectorPanelUi;
import zip.nebula.client.ui.screen.settings.keybinds.KeybindsRootContent;
import zip.nebula.client.ui.screen.settings.keybinds.KeybindsSidebarListUi;

/** Extracted helper routines for {@link KeybindsManagerScreen}. */
final class KeybindsScreenSections {

    private KeybindsScreenSections() {
    }

    @Composable
    static void renderSection(Composer composer2, int idx) {
        KeybindsRootContent.renderRootScreen(composer2, idx);
    }

    @Composable
    static void renderSection(
            List list, String str2, Function1 callback, String str3, String str4, Function1 callback2,
            Function2 block, Function1 callback3, Function0 action, Function0 action2, Modifier modifier,
            Composer composer2, int idx, int changed, int defaultFlags
    ) {
        KeybindsSidebarListUi.renderSidebarPanel(
                list, str2, callback, str3, str4, callback2, block, callback3,
                action, action2, modifier, composer2, idx, changed, defaultFlags
        );
    }

    @Composable
    static void renderSection(
            KeybindEntry keybindEntry, boolean flag, boolean flag2, Function0 action, Function1 callback,
            Function1 callback2, Function0 action2, Function0 action3, Composer composer2, int idx
    ) {
        KeybindsSidebarListUi.renderSidebarEntryRow(
                keybindEntry, flag, flag2, action, callback, callback2, action2, action3, composer2, idx
        );
    }

    @Composable
    static void renderSectionAlt(
            Key key, List list, Function2 block, Function1 callback, Function1 callback2,
            Function1 callback3, Modifier modifier, Composer composer2, int idx, int defaultFlags
    ) {
        KeybindsInspectorPanelUi.renderSelectedKeyInspector(
                key, list, block, callback, callback2, callback3, modifier, composer2, idx, defaultFlags
        );
    }

    @Composable
    static void renderSection(
            String str, String str2, int idx, KeybindsManagerScreen.KeybindValidationError keybindValidationError,
            Function0 action, Composer composer2, int changed
    ) {
        KeybindsInspectorPanelUi.renderStatusBanner(str, str2, idx, keybindValidationError, action, composer2, changed);
    }
}
