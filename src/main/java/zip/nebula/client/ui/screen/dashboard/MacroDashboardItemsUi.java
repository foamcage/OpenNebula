package zip.nebula.client.ui.screen.dashboard;

import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.ui.input.key.KeyEventType;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeKeys;
import zip.nebula.client.ui.screen.core.SpotlightEntry;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

final class MacroDashboardItemsUi {
    private MacroDashboardItemsUi() {
    }

    private static boolean isHandledNavigationKey(long key) {
        return ComposeInteraction.keyEquals(key, ComposeKeys.DirectionDown)
            || ComposeInteraction.keyEquals(key, ComposeKeys.DirectionUp)
            || ComposeInteraction.keyEquals(key, ComposeKeys.Enter)
            || ComposeInteraction.keyEquals(key, ComposeKeys.NumPadEnter)
            || ComposeInteraction.keyEquals(key, ComposeKeys.NumPadDivide)
            || ComposeInteraction.keyEquals(key, ComposeKeys.Slash);
    }

    private static SpotlightEntry resolveSelectedOrFirstEntry(List items, MutableState selectedIndexState) {
        Integer selectedIdx = MacroDashboardPanel.resolveCountSecondary(selectedIndexState);
        if (selectedIdx != null) {
            SpotlightEntry found = (SpotlightEntry) CollectionsKt.getOrNull(items, selectedIdx.intValue());
            if (found != null) {
                return found;
            }
        }
        return (SpotlightEntry) CollectionsKt.firstOrNull(items);
    }

    static Boolean handleDashboardKeyEvent(List items, MutableState uiState, Function0 closeCallback, MutableState secondaryUiState, Object rawKeyEvent) {
        long eventKey = ComposeInteraction.keyEventKey(rawKeyEvent);
        if (ComposeInteraction.keyEquals(eventKey, ComposeKeys.Unknown)
            && ComposeUiReflectBridge.KeyEvent_desktopKt_getUtf16CodePoint_ZmokQxo(rawKeyEvent) == 47) {
            return Boolean.TRUE;
        }
        if (!isHandledNavigationKey(eventKey)) {
            return Boolean.FALSE;
        }
        int keyDownType = ComposeUiReflectBridge.KeyEventType$Companion_getKeyDown_CS__XNY(KeyEventType.Companion);
        if (!ComposeUiReflectBridge.KeyEventType_equals_impl0(ComposeUiReflectBridge.KeyEvent_desktopKt_getType_ZmokQxo(rawKeyEvent), keyDownType)) {
            return Boolean.TRUE;
        }
        if (ComposeInteraction.keyEquals(eventKey, ComposeKeys.DirectionDown)) {
            if (!items.isEmpty()) {
                Integer current = MacroDashboardPanel.resolveCountSecondary(uiState);
                int next = current == null ? 0 : (current.intValue() + 1) % items.size();
                MacroDashboardPanel.updateUiStateSecondary(uiState, Integer.valueOf(next));
            }
            return Boolean.TRUE;
        }
        if (ComposeInteraction.keyEquals(eventKey, ComposeKeys.DirectionUp)) {
            if (!items.isEmpty()) {
                Integer current = MacroDashboardPanel.resolveCountSecondary(uiState);
                int prev = current == null ? CollectionsKt.getLastIndex(items) : (current.intValue() - 1 + items.size()) % items.size();
                MacroDashboardPanel.updateUiStateSecondary(uiState, Integer.valueOf(prev));
            }
            return Boolean.TRUE;
        }
        if (ComposeInteraction.keyEquals(eventKey, ComposeKeys.Enter)
            || ComposeInteraction.keyEquals(eventKey, ComposeKeys.NumPadEnter)) {
            SpotlightEntry target = resolveSelectedOrFirstEntry(items, uiState);
            if (target != null) {
                MacroDashboardPanel.updateCallbackSecondary(closeCallback, uiState, target);
            }
            return Boolean.TRUE;
        }
        if (ComposeInteraction.keyEquals(eventKey, ComposeKeys.Slash)
            || ComposeInteraction.keyEquals(eventKey, ComposeKeys.NumPadDivide)) {
            MacroDashboardPanel.updateUiStateSecondaryAlt(secondaryUiState, !MacroDashboardPanel.canHandleUiStateSecondary(secondaryUiState));
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    static void renderIndexedSpotlightItem(
        List items,
        int baseIndexOffset,
        Integer selectedGlobalIndex,
        Function1 handler,
        int replaceGroupKey,
        int callbackVariant,
        LazyItemScope lazyItemScope,
        int idx,
        Composer composer,
        int changed
    ) {
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer.changed(idx) ? 32 : 16;
        }
        if (composer.shouldExecute((index & 147) != 146, index & 1)) {
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventStart(2039820996, index, -1, "androidx.compose.foundation.lazy.itemsIndexed.<anonymous> (LazyDsl.kt:215)");
            }
            SpotlightEntry entry = (SpotlightEntry) items.get(idx);
            int index2 = (14 & index) | (112 & index);
            composer.startReplaceGroup(replaceGroupKey);
            boolean selected = selectedGlobalIndex != null && (baseIndexOffset + idx) == selectedGlobalIndex.intValue();
            boolean entryChanged = ((index2 & 896 ^ 384) > 256 && composer.changedInstance(entry)) || (index2 & 384) == 256;
            boolean matched = composer.changed(handler) | entryChanged;
            Object cachedAction = composer.rememberedValue();
            Function0 clickAction;
            if (!matched && cachedAction != Composer.Companion.getEmpty()) {
                clickAction = (Function0) cachedAction;
            } else {
                if (callbackVariant == 1) {
                    clickAction = new MacroDashboardPanel.AuxiliaryActionCallback(handler, entry);
                } else if (callbackVariant == 2) {
                    clickAction = new MacroDashboardPanel.ExtendedActionCallback(handler, entry);
                } else {
                    clickAction = new MacroDashboardPanel.PreviousActionCallback(handler, entry);
                }
                composer.updateRememberedValue(clickAction);
            }
            MacroDashboardPanel.renderPanelSecondaryAlt(
                entry, selected, clickAction, composer, KeybindSetting.STABILITY_FLAGS | (14 & (index2 >> 6))
            );
            composer.endReplaceGroup();
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventEnd();
            }
        } else {
            composer.skipToGroupEnd();
        }
    }
}
