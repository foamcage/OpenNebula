package zip.nebula.client.ui.screen.settings;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntOffset;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlin.math.MathKt;
import zip.nebula.client.config.setting.ConflictEntry;
import zip.nebula.client.config.setting.ConflictInfo;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindEntry;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.NavController;
import zip.nebula.client.ui.screen.settings.keybinds.KeybindsItemComponents;
import zip.nebula.client.ui.screen.settings.keybinds.KeybindsTasksAndAdapters;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.input.KeybindFilterMode;
import zip.nebula.client.ui.widget.input.KeyboardLayoutStandard;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class KeybindsManagerScreen {

    private KeybindsManagerScreen() {
    }

    @Composable
    public static final void renderSection(Composer composer2, int idx) {
        KeybindsScreenSections.renderSection(composer2, idx);
    }

    public static final void processUiState(MutableState state, Key key) {
        state.setValue(key);
    }

    public static final void processUiStateAlt(MutableState state, ConflictInfo conflictInfo) {
        state.setValue(conflictInfo);
    }

    public static final void processUiStateExtra(MutableState state, KeybindValidationError error) {
        state.setValue(error);
    }

    public static final void processCounterState(MutableIntState intState, int idx) {
        intState.setIntValue(idx);
    }

    public static final Unit resolveItems(
            List list, MutableState dragState, KeybindEditorState editorState,
            MutableState activeIdState, MutableState flashState, MutableState errorState, MutableState keyState
    ) {
        BindDrag drag = (BindDrag) dragState.getValue();
        dragState.setValue(null);
        Key targetKey = drag != null ? drag.getTarget() : null;
        String entryId = drag != null ? drag.getEntryId() : null;
        KeybindEntry matchedEntry = null;
        for (Object item : list) {
            KeybindEntry candidate = (KeybindEntry) item;
            if (Objects.equals(candidate.getEntryId(), entryId)) {
                matchedEntry = candidate;
                break;
            }
        }
        if (targetKey != null && matchedEntry != null) {
            KeybindsItemComponents.assignEntryKeybind(
                    editorState, activeIdState, flashState, errorState, keyState, matchedEntry, targetKey
            );
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state) {
        state.setValue(null);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, LayoutCoordinates layoutCoordinates) {
        state.setValue(layoutCoordinates);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStatePrimaryAlt(MutableState state, LayoutCoordinates layoutCoordinates) {
        state.setValue(layoutCoordinates);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStatePrimary(MutableState state, String str) {
        state.setValue(str);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateAlt(MutableState state, String str) {
        state.setValue(KeybindFilterMode.valueOf(str));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateExtra(MutableState state, ConflictInfo conflictInfo) {
        state.setValue(conflictInfo);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateExtended(MutableState state) {
        state.setValue(null);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(
            MutableState dragPosState, MutableState activeIdState, MutableState errorState,
            Map boundsMap, MutableState dragState, KeybindEntry entry, Offset offset
    ) {
        activeIdState.setValue(null);
        errorState.setValue(null);
        dragPosState.setValue(offset);
        Key hitKey = KeybindsItemComponents.findSmallestHitKey(boundsMap, ComposeUnits.offsetUnbox(offset));
        dragState.setValue(new BindDrag(entry.getEntryId(), entry.getDisplayName(), hitKey));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateAlt(
            MutableState dragPosState, Map boundsMap, MutableState dragState, Offset offset
    ) {
        dragPosState.setValue(offset);
        Key hitKey = KeybindsItemComponents.findSmallestHitKey(boundsMap, ComposeUnits.offsetUnbox(offset));
        BindDrag current = (BindDrag) dragState.getValue();
        if (!Objects.equals(hitKey, current != null ? current.getTarget() : null)) {
            dragState.setValue(current != null ? BindDrag.copyWithDefaults(current, null, null, hitKey, 3, null) : null);
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(
            MutableState errorState, MutableState activeIdState, MutableState keyState, KeybindEntry entry
    ) {
        errorState.setValue(null);
        boolean wasActive = Objects.equals(activeIdState.getValue(), entry.getEntryId());
        activeIdState.setValue(wasActive ? null : entry.getEntryId());
        if (!entry.getBoundKey().isState()) {
            keyState.setValue(entry.getBoundKey().getKey());
        }
        return Unit.INSTANCE;
    }

    public static final Function0 resolveActionCallback(State state) {
        return (Function0) state.getValue();
    }

    public static final Function0 resolveActionCallbackPrimary(State state) {
        return (Function0) state.getValue();
    }

    public static final Function1 resolveTransformCallback(State state) {
        return (Function1) state.getValue();
    }

    public static final Function1 resolveTransformCallbackPrimary(State state) {
        return (Function1) state.getValue();
    }

    public static final Unit resolveTransformCallback(Function1 callback, List list) {
        callback.invoke(list);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTransformCallbackAlt(Function1 callback, KeybindEntry entry) {
        callback.invoke(entry);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTransformCallbackPrimary(Function1 callback, KeybindEntry entry) {
        callback.invoke(entry);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTransformCallbackExtra(Function1 callback, Keybind keybind) {
        callback.invoke(keybind);
        return Unit.INSTANCE;
    }

    public static final ConflictInfo resolveComposableContent(Function2 block, KeybindEntry entry, Keybind keybind) {
        return (ConflictInfo) block.invoke(entry, keybind);
    }

    public static final Comparable getComparable(Key key) {
        return key.getValue();
    }

    public static final Comparable resolveComparable(Key key) {
        return key.getType().ordinal();
    }

    public static final KeybindValidationError resolveUiStateSecondary(MutableState state) {
        return (KeybindValidationError) state.getValue();
    }

    public static final Key resolveKeySecondary(MutableState state) {
        return (Key) state.getValue();
    }

    public static final Object resolveTarget(KeybindEntry entry) {
        return entry.getEntryId();
    }

    public static final Unit resolveTarget(KeybindEditorState editorState, List list) {
        for (Object item : list) {
            editorState.clearKeybind((KeybindEntry) item);
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget(
            KeybindEntry entry, KeybindEditorState editorState, MutableState activeIdState,
            MutableState flashState, MutableState errorState, MutableState keyState, Key key
    ) {
        if (entry != null) {
            KeybindsItemComponents.assignEntryKeybind(
                    editorState, activeIdState, flashState, errorState, keyState, entry, key
            );
        } else {
            errorState.setValue(null);
            keyState.setValue(key);
        }
        return Unit.INSTANCE;
    }

    public static final void processTarget(
            NavController navController, ModuleNavigationState moduleNavigationState, KeybindEntry entry
    ) {
        KeybindsItemComponents.navigateToEntrySettings(navController, moduleNavigationState, entry);
    }

    public static final Unit resolveDropdownSetting(DropdownSetting dropdownSetting, String str) {
        dropdownSetting.setValue(Integer.valueOf(KeyboardLayoutStandard.valueOf(str).ordinal()));
        return Unit.INSTANCE;
    }

    public static final DisposableEffectResult createDisposableEffectResult(
            KeybindEditorState editorState, DisposableEffectScope disposableEffectScope
    ) {
        editorState.attachListeners();
        return new Holder(editorState);
    }

    public static final Unit resolveEnabled(boolean flag, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(flag ? 0.4F : 1.0F);
        return Unit.INSTANCE;
    }

    public static final Offset resolveOffset(MutableState dragPosState, MutableState rootCoordsState) {
        LayoutCoordinates coords = (LayoutCoordinates) rootCoordsState.getValue();
        long rawOffset = ComposeUnits.offsetUnbox((Offset) dragPosState.getValue());
        long localOffset = coords != null
                ? ComposeUiReflectBridge.LayoutCoordinates_windowToLocal_MK_Hz9U(coords, rawOffset)
                : rawOffset;
        return ComposeUnits.offsetBox(localOffset);
    }

    public static final IntOffset resolveIntOffset(Function0 action, Density density) {
        long raw = ComposeUnits.offsetUnbox((Offset) action.invoke());
        int x = MathKt.roundToInt(Float.intBitsToFloat((int) (raw >> 32))) + 14;
        int y = MathKt.roundToInt(Float.intBitsToFloat((int) (raw & 0xFFFFFFFFL))) + 10;
        return ComposeUnits.intOffsetBox(ComposeUnits.intOffset(((long) x << 32) | ((long) y & 0xFFFFFFFFL)));
    }

    public static final CharSequence resolveCharSequence(ConflictEntry conflictEntry) {
        return conflictEntry.getSettingName() + " (" + conflictEntry.getModuleName() + ")";
    }

    @Composable
    public static final int rememberUiValue(boolean flag, Composer composer, int idx) {
        MutableIntState counterState = (MutableIntState) ComposeStateUtils.remember(
                composer, () -> SnapshotIntStateKt.mutableIntStateOf(0)
        );
        boolean changed = ((idx & 14 ^ 6) > 4 && composer.changed(flag)) || (idx & 6) == 4;
        Function2 task = (Function2) ComposeStateUtils.remember(
                composer, changed, () -> new KeybindsTasksAndAdapters.ModifierPollTask(flag, counterState, null)
        );
        EffectsKt.LaunchedEffect(Boolean.valueOf(flag), task, composer, 14 & idx);
        return counterState.getIntValue();
    }

    public static final Unit resolveBinds(
            List list, Function2 block, Function1 callback, Function1 callback2, LazyListScope lazyListScope
    ) {
        Function3 itemSlot = ComposableLambdaKt.composableLambdaInstance(
                1203454593, true,
                (Function3) (scope, c, num) -> renderContentExtra(
                        list, block, callback, callback2,
                        (LazyItemScope) scope, (Composer) c, ((Number) num).intValue()
                )
        );
        ComposeUiReflectBridge.LazyListScope_item$default(lazyListScope, "binds", null, itemSlot, 2, null);
        return Unit.INSTANCE;
    }

    public static final Unit resolveOrderedMap(
            LinkedHashMap map, String str, String str2, Function1 callback, Function2 block,
            Function1 callback2, Function0 action, Function0 action2, LazyListScope lazyListScope
    ) {
        for (Map.Entry entry : (Iterable<Map.Entry>) map.entrySet()) {
            String key = (String) entry.getKey();
            List value = (List) entry.getValue();
            Function3 headerSlot = ComposableLambdaKt.composableLambdaInstance(
                    1389947070, true,
                    (Function3) (scope, c, num) -> renderContent(
                            key, (LazyItemScope) scope, (Composer) c, ((Number) num).intValue()
                    )
            );
            ComposeUiReflectBridge.LazyListScope_item$default(lazyListScope, "owner:" + key, null, headerSlot, 2, null);
            Function1 keyMapper = item -> resolveTarget((KeybindEntry) item);
            Function4 rowSlot = (Function4) ComposableLambdaKt.composableLambdaInstance(
                    802480018, true,
                    new KeybindsTasksAndAdapters.LazyEntryItemSlot(
                            value, str, str2, callback, block, callback2, action, action2
                    )
            );
            lazyListScope.items(
                    value.size(),
                    new KeybindsTasksAndAdapters.ItemKeyMapper(keyMapper, value),
                    new KeybindsTasksAndAdapters.ItemContentTypeMapper(
                            KeybindsTasksAndAdapters.NullContentType.INSTANCE, value
                    ),
                    rowSlot
            );
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static final void renderSectionPrimary(
            KeybindEntry entry, boolean flag, boolean flag2, Function0 action, Function1 callback,
            Function1 callback2, Function0 action2, Function0 action3, Composer composer, int idx
    ) {
        KeybindsScreenSections.renderSection(
                entry, flag, flag2, action, callback, callback2, action2, action3, composer, idx
        );
    }

    @Composable
    public static final Unit renderContent(String str, LazyItemScope lazyItemScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier pad = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(
                    Modifier.Companion, ComposeUnits.dp(16.0F), ComposeUnits.dp(16.0F),
                    ComposeUnits.dp(16.0F), ComposeUnits.dp(6.0F)
            );
            NebulaUiPrimitives.renderSection(str, pad, composer, 0, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static final Unit renderContent(
            KeyboardLayoutStandard std, DropdownSetting setting, RowScope rowScope, Composer composer, int idx
    ) {
        return KeybindsItemComponents.renderLayoutSelectorSlot(std, setting, rowScope, composer, idx);
    }

    @Composable
    public static final Unit renderContentAlt(Map map, RowScope rowScope, Composer composer, int idx) {
        return KeybindsItemComponents.renderHeaderStatsSlot(map, rowScope, composer, idx);
    }

    @Composable
    public static final Unit renderContentAlt(
            KeybindEntry entry, Function1 cb, ConflictInfo conflict, Function0 act1,
            Function0 act2, MutableState state, Composer composer, int idx
    ) {
        return KeybindsItemComponents.renderBoundEntryControls(entry, cb, conflict, act1, act2, state, composer, idx);
    }

    @Composable
    public static final Unit renderContentAlt(
            List list, Function2 block, Function1 cb1, Function1 cb2,
            ColumnScope columnScope, Composer composer, int idx
    ) {
        return KeybindsItemComponents.renderBoundEntriesColumn(list, block, cb1, cb2, columnScope, composer, idx);
    }

    @Composable
    public static final Unit renderContentExtra(
            List list, Function2 block, Function1 cb1, Function1 cb2,
            LazyItemScope lazyItemScope, Composer composer2, int idx
    ) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            Function3 cardSlot = ComposableLambdaKt.rememberComposableLambda(
                    -1928758936, true,
                    (Function3) (colScope, c, num) -> renderContentAlt(
                            list, block, cb1, cb2, (ColumnScope) colScope, (Composer) c, ((Number) num).intValue()
                    ),
                    composer2, 54
            );
            NebulaUiPrimitives.renderSectionExtra(null, cardSlot, composer2, 48, 1);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
            KeybindEntry entry, Function1 cb, Function0 act1, Function0 act2, int idx, Composer c, int ch
    ) {
        KeybindsItemComponents.renderBoundEntryRow(
                entry, cb, act1, act2, c, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
            KeybindEntry entry, boolean f1, boolean f2, Function0 act1, Function1 cb1,
            Function1 cb2, Function0 act2, Function0 act3, int idx, Composer c, int ch
    ) {
        KeybindsScreenSections.renderSection(
                entry, f1, f2, act1, cb1, cb2, act2, act3, c, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
            String str, String str2, int idx, KeybindValidationError err, Function0 act, int index, Composer c, int ch
    ) {
        KeybindsScreenSections.renderSection(
                str, str2, idx, err, act, c, RecomposeScopeImplKt.updateChangedFlags(index | 1)
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(String str, Color color, long val, int idx, Composer c, int ch) {
        KeybindsItemComponents.renderLegendBadge(str, color, val, c, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(int idx, Composer c, int ch) {
        renderSection(c, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
            List l, String s1, Function1 cb1, String s2, String s3, Function1 cb2, Function2 blk,
            Function1 cb3, Function0 act1, Function0 act2, Modifier mod, int idx, int index, int offset,
            Composer c, int ch
    ) {
        KeybindsScreenSections.renderSection(
                l, s1, cb1, s2, s3, cb2, blk, cb3, act1, act2, mod, c,
                RecomposeScopeImplKt.updateChangedFlags(idx | 1), RecomposeScopeImplKt.updateChangedFlags(index), offset
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(
            Key key, List l, Function2 blk, Function1 cb1, Function1 cb2, Function1 cb3,
            Modifier mod, int idx, int index, Composer c, int ch
    ) {
        KeybindsScreenSections.renderSectionAlt(
                key, l, blk, cb1, cb2, cb3, mod, c, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContentPrimary(int idx, Composer c, int ch) {
        KeybindsItemComponents.renderLegendStrip(c, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(BindDrag drag, int idx, Function0 act, int index, Composer c, int ch) {
        KeybindsItemComponents.renderDragOverlayChip(
                drag, idx, act, c, RecomposeScopeImplKt.updateChangedFlags(index | 1)
        );
        return Unit.INSTANCE;
    }

    public static final class Holder implements DisposableEffectResult {
        public final KeybindEditorState clientClass;

        public Holder(KeybindEditorState clientClass2) {
            this.clientClass = clientClass2;
        }

        @Override
        public void dispose() {
            this.clientClass.detachListeners();
        }
    }

    public static final class KeybindValidationError {
        public final String entryName;
        public final ConflictInfo conflictDetail;

        public KeybindValidationError(String entryName2, ConflictInfo conflictDetail2) {
            this.entryName = entryName2;
            this.conflictDetail = conflictDetail2;
        }

        public final String getEntryName() {
            return this.entryName;
        }

        public final ConflictInfo getConflictDetail() {
            return this.conflictDetail;
        }
    }

    public static final class BindDrag {
        public final String entryId;
        public final String name;
        public final Key target;

        public BindDrag(String entryId2, String name2, Key target2) {
            this.entryId = entryId2;
            this.name = name2;
            this.target = target2;
        }

        public final String getEntryId() {
            return this.entryId;
        }

        public final String getName() {
            return this.name;
        }

        public final Key getTarget() {
            return this.target;
        }

        public final BindDrag copy(String str, String str2, Key key) {
            return new BindDrag(str, str2, key);
        }

        public static BindDrag copyWithDefaults(
                BindDrag bindDrag, String str, String str2, Key key, int idx, Object obj
        ) {
            String resolvedId = (idx & 1) != 0 ? bindDrag.entryId : str;
            String resolvedName = (idx & 2) != 0 ? bindDrag.name : str2;
            Key resolvedTarget = (idx & 4) != 0 ? bindDrag.target : key;
            return bindDrag.copy(resolvedId, resolvedName, resolvedTarget);
        }

        @Override
        public String toString() {
            return "BindDrag(entryId=" + this.entryId + ", name=" + this.name + ", target=" + this.target + ")";
        }

        @Override
        public int hashCode() {
            int result = this.entryId.hashCode();
            result = result * 31 + this.name.hashCode();
            return result * 31 + (this.target == null ? 0 : this.target.hashCode());
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof BindDrag that)) {
                return false;
            }
            return Objects.equals(this.entryId, that.entryId)
                    && Objects.equals(this.name, that.name)
                    && Objects.equals(this.target, that.target);
        }
    }
}
