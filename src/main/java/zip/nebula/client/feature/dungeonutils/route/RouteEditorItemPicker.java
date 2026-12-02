package zip.nebula.client.feature.dungeonutils.route;

import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MonotonicFrameClockKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.feature.dungeonutils.route.ui.RouteEditorPickerEntryRows;
import zip.nebula.client.feature.dungeonutils.route.ui.RouteEditorPickerPrimitives;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.StringListSettingState;
import zip.nebula.client.ui.widget.input.RouteDropdownMenu;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

public final class RouteEditorItemPicker {
    public static final float factor = RouteEditorPickerPrimitives.ROW_HEIGHT_DP;
    public static final float secondaryFactor = RouteEditorPickerPrimitives.INDEX_WIDTH_DP;
    public static final float altFactor = RouteEditorPickerPrimitives.DIVIDER_START_PADDING_DP;
    public static final float fallbackFactor = RouteEditorPickerPrimitives.LIST_MAX_HEIGHT_DP;

    private RouteEditorItemPicker() {
    }

    public static final void renderPanelAlt(
        StringListSettingState stringListSettingState,
        Modifier modifier,
        Composer composer,
        int changedFlags,
        int defaultFlags
    ) {
        composer = composer.startRestartGroup(-310779181);
        int dirty = changedFlags;
        if ((changedFlags & 6) == 0) {
            dirty |= RouteEditorPickerPrimitives.computeObjDirtyBit(composer, stringListSettingState, changedFlags, 8, 4, 2);
        }
        if ((defaultFlags & 2) != 0) {
            dirty |= 48;
        } else if ((changedFlags & 48) == 0) {
            dirty |= composer.changed(modifier) ? 32 : 16;
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            State observedState = stringListSettingState.observeAsState(
                composer, StringListSettingState.STABILITY_FLAGS | (14 & dirty)
            );
            MutableState expandedState = (MutableState) ComposeStateUtils.remember(
                composer, () -> ComposeStateUtils.mutableStateOf(false)
            );
            boolean stateChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && composer.changed(stringListSettingState));
            Function1 listUpdater = (Function1) ComposeStateUtils.remember(
                composer,
                stateChanged,
                () -> (Function1) transform -> {
                    stringListSettingState.updateValue(
                        ((Function1) transform).invoke(stringListSettingState.getSetting().getValue())
                    );
                    return Unit.INSTANCE;
                }
            );
            RouteDropdownMenu.renderPanel(
                stringListSettingState.getSetting().getName(),
                stringListSettingState.getSetting().getDescription(),
                isExpanded(expandedState),
                ComposableLambdaKt.rememberComposableLambda(
                    -2121080012,
                    true,
                    (Function2) (innerComposer, flags) -> renderTriggerSummary(
                        observedState, expandedState, (Composer) innerComposer, ((Number) flags).intValue()
                    ),
                    composer,
                    54
                ),
                ComposableLambdaKt.rememberComposableLambda(
                    1828971539,
                    true,
                    (Function2) (innerComposer, flags) -> renderDropdownSlot(
                        stringListSettingState, listUpdater, observedState, (Composer) innerComposer, ((Number) flags).intValue()
                    ),
                    composer,
                    54
                ),
                modifier,
                composer,
                27648 | (458752 & (dirty << 12)),
                0
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope(
                (recomposeComposer, flags) -> renderPanelSecondary(
                    stringListSettingState,
                    capturedMod,
                    changedFlags,
                    defaultFlags,
                    (Composer) recomposeComposer,
                    ((Number) flags).intValue()
                )
            );
        }
    }

    public static final Unit renderPanelSecondary(
        StringListSettingState stringListSettingState,
        Modifier modifier,
        int changedFlags,
        int defaultFlags,
        Composer composer,
        int recomposeFlags
    ) {
        renderPanelAlt(
            stringListSettingState,
            modifier,
            composer,
            RecomposeScopeImplKt.updateChangedFlags(changedFlags | 1),
            defaultFlags
        );
        return Unit.INSTANCE;
    }

    private static Unit renderTriggerSummary(
        State observedItemsState,
        MutableState expandedState,
        Composer composer,
        int changedFlags
    ) {
        if (composer.shouldExecute((changedFlags & 3) != 2, changedFlags & 1)) {
            List<?> items = getObservedItems(observedItemsState);
            String badgeCount = String.valueOf(items.size());
            boolean hasItems = !items.isEmpty();
            String joined = KotlinStringUtils.joinToString(items, ", ");
            String previewText = joined.isEmpty() ? "Empty" : joined;
            Function0 toggleExpanded = (Function0) ComposeStateUtils.remember(
                composer,
                () -> (Function0) () -> {
                    expandedState.setValue(!isExpanded(expandedState));
                    return Unit.INSTANCE;
                }
            );
            RouteDropdownMenu.renderPanelAlt(
                badgeCount,
                hasItems,
                previewText,
                items.isEmpty(),
                isExpanded(expandedState),
                toggleExpanded,
                0.0F,
                composer,
                196608,
                64
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static Unit renderDropdownSlot(
        StringListSettingState settingState,
        Function1 listUpdater,
        State observedItemsState,
        Composer composer,
        int changedFlags
    ) {
        if (composer.shouldExecute((changedFlags & 3) != 2, changedFlags & 1)) {
            renderDropdownBody(
                getObservedItems(observedItemsState),
                settingState.getMinEntries(),
                settingState.getMaxEntries(),
                listUpdater,
                composer,
                0
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static void renderDropdownBody(
        List<String> items,
        int maxEntries,
        int maxEntryLength,
        Function1 listUpdater,
        Composer composer,
        int changedFlags
    ) {
        composer = composer.startRestartGroup(-508660210);
        int dirty = changedFlags;
        if ((changedFlags & 6) == 0) {
            dirty |= RouteEditorPickerPrimitives.computeObjDirtyBit(composer, items, changedFlags, 8, 4, 2);
        }
        if ((changedFlags & 48) == 0) {
            dirty |= composer.changed(maxEntries) ? 32 : 16;
        }
        if ((changedFlags & 384) == 0) {
            dirty |= composer.changed(maxEntryLength) ? 256 : 128;
        }
        if ((changedFlags & 3072) == 0) {
            dirty |= composer.changedInstance(listUpdater) ? 2048 : 1024;
        }
        if (composer.shouldExecute((dirty & 1171) != 1170, dirty & 1)) {
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer, 0, 1);
            FocusManager focusManager = (FocusManager) composer.consume(CompositionLocalsKt.getLocalFocusManager());
            MutableState prevSizeState = (MutableState) ComposeStateUtils.remember(
                composer, () -> ComposeStateUtils.mutableStateOf(items.size())
            );
            boolean scrollTaskChanged = (((dirty & 14) == 4) || ((dirty & 8) != 0 && composer.changedInstance(items)))
                | composer.changed(scrollState);
            Function2 scrollTask = (Function2) ComposeStateUtils.remember(
                composer, scrollTaskChanged, () -> new AltAsyncTask(items, scrollState, prevSizeState, null)
            );
            EffectsKt.LaunchedEffect(items.size(), scrollTask, composer, 0);

            RouteDropdownMenu.renderPanel(
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    1837499272,
                    true,
                    (Function3) (colScope, innerComposer, flags) -> renderDropdownColumnContent(
                        maxEntries,
                        items,
                        focusManager,
                        listUpdater,
                        maxEntryLength,
                        scrollState,
                        (ColumnScope) colScope,
                        (Composer) innerComposer,
                        ((Number) flags).intValue()
                    ),
                    composer,
                    54
                ),
                composer,
                48,
                1
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (recomposeComposer, flags) -> recomposeDropdownBody(
                    items, maxEntries, maxEntryLength, listUpdater, changedFlags, (Composer) recomposeComposer, ((Number) flags).intValue()
                )
            );
        }
    }

    private static Unit recomposeDropdownBody(
        List<String> items,
        int maxEntries,
        int maxEntryLength,
        Function1 listUpdater,
        int changedFlags,
        Composer composer,
        int flags
    ) {
        renderDropdownBody(
            items, maxEntries, maxEntryLength, listUpdater, composer, RecomposeScopeImplKt.updateChangedFlags(changedFlags | 1)
        );
        return Unit.INSTANCE;
    }

    private static Unit renderDropdownColumnContent(
        int maxEntries,
        List<String> items,
        FocusManager focusManager,
        Function1 listUpdater,
        int maxEntryLength,
        ScrollState scrollState,
        ColumnScope columnScope,
        Composer composer,
        int changedFlags
    ) {
        if (!composer.shouldExecute((changedFlags & 17) != 16, changedFlags & 1)) {
            composer.skipToGroupEnd();
            return Unit.INSTANCE;
        }
        MeasurePolicy headerRowPolicy = RowKt.rowMeasurePolicy(
            ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
            Alignment.Companion.getCenterVertically(),
            composer,
            54
        );
        ComposeLayoutHelpers.beginLayoutNode(
            composer, headerRowPolicy, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1)
        );
        RowScope rowScope = RowScopeInstance.INSTANCE;
        String countText = maxEntries == Integer.MAX_VALUE
            ? (items.size() + " items")
            : (items.size() + " / " + maxEntries + " items");
        ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            countText,
            ComposeLayout.paddingLTRB(Modifier.Companion, ComposeUnits.dp(4.0F), 0.0F, 0.0F, 0.0F, 14),
            ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.7F),
            null,
            TextUnitKt.getSp(12),
            null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
            NebulaTypography.INSTANCE.getBODY_STYLE(),
            composer,
            24624,
            0,
            131048
        );
        SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer, 0);

        boolean clearInvalid = composer.changedInstance(focusManager) | composer.changed(listUpdater);
        Function0 clearAllAction = (Function0) ComposeStateUtils.remember(
            composer,
            clearInvalid,
            () -> (Function0) () -> {
                ComposeUiReflectBridge.FocusManager_clearFocus$default(focusManager, false, 1, null);
                listUpdater.invoke((Function1) cur -> CollectionsKt.emptyList());
                return Unit.INSTANCE;
            }
        );
        RouteEditorPickerPrimitives.renderClearAllButton(!items.isEmpty(), clearAllAction, composer, 0);
        composer.endNode();

        Modifier cardMod = ComposeGraphics.border(
            ComposeGraphics.backgroundDefault(
                ClipKt.clip(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
                ),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.02F),
                null,
                2
            ),
            ComposeUnits.dp(1.0F),
            ThemeColors.INSTANCE.divider(composer, 6),
            ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
        );
        MeasurePolicy cardColPolicy = ColumnKt.columnMeasurePolicy(
            Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer, 0
        );
        ComposeLayoutHelpers.beginLayoutNode(composer, cardColPolicy, cardMod);
        if (!items.isEmpty()) {
            composer.startReplaceGroup(-1956706299);
            RouteEditorPickerEntryRows.renderScrollableEntryList(items, maxEntryLength, scrollState, listUpdater, composer, 0);
            RouteEditorPickerPrimitives.renderDivider(false, composer, 6);
            composer.endReplaceGroup();
        } else {
            composer.startReplaceGroup(-1956449712);
            composer.endReplaceGroup();
        }

        boolean addInvalid = composer.changed(listUpdater) | composer.changed(maxEntries);
        Object rememberedAdd = composer.rememberedValue();
        if (addInvalid || rememberedAdd == Composer.Companion.getEmpty()) {
            Function1 onAdd = candidate -> {
                listUpdater.invoke((Function1) cur -> RouteEditorPickerPrimitives.appendUniqueEntry(
                    maxEntries, (String) candidate, (List<String>) cur
                ));
                return Unit.INSTANCE;
            };
            composer.updateRememberedValue(onAdd);
            rememberedAdd = onAdd;
        }
        RouteEditorPickerEntryRows.renderAddItemFooterRow(
            items, maxEntries, maxEntryLength, items.isEmpty(), (Function1) rememberedAdd, composer, 0
        );
        composer.endNode();
        return Unit.INSTANCE;
    }

    @SuppressWarnings("unchecked")
    private static List<String> getObservedItems(State state) {
        return (List<String>) state.getValue();
    }

    private static boolean isExpanded(MutableState state) {
        return (Boolean) state.getValue();
    }

    public static final class AltAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int count;
        public int label;
        public final List items;
        public final ScrollState scrollState;
        public final MutableState uiState;

        public AltAsyncTask(List items, ScrollState scrollState, MutableState uiState, Continuation continuation) {
            super(2, continuation);
            this.items = items;
            this.scrollState = scrollState;
            this.uiState = uiState;
        }

        @Override
        public final Object invokeSuspend(Object resultObj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int grew;
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(resultObj);
                    int previousSize = ((Number) this.uiState.getValue()).intValue();
                    grew = this.items.size() > previousSize ? 1 : 0;
                    this.uiState.setValue(this.items.size());
                    if (grew == 0) {
                        return Unit.INSTANCE;
                    }
                    Function1 onFrame = nanos -> {
                        KotlinReflectBridge.unboxLong(nanos);
                        return Unit.INSTANCE;
                    };
                    this.count = grew;
                    this.label = 1;
                    if (MonotonicFrameClockKt.withFrameNanos(onFrame, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                case 1 -> {
                    grew = this.count;
                    ResultKt.throwOnFailure(resultObj);
                }
                case 2 -> {
                    grew = this.count;
                    ResultKt.throwOnFailure(resultObj);
                    return Unit.INSTANCE;
                }
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            this.count = grew;
            this.label = 2;
            Object scrollResult = ComposeUiReflectBridge.ScrollState_animateScrollTo$default(
                this.scrollState, this.scrollState.getMaxValue(), null, this, 2, null
            );
            return scrollResult == coroutineSuspended ? coroutineSuspended : Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object receiver, Continuation continuation) {
            return new AltAsyncTask(this.items, this.scrollState, this.uiState, continuation);
        }

        @Override
        public Object invoke(Object scope, Object continuation) {
            return ((AltAsyncTask) this.create(scope, (Continuation) continuation)).invokeSuspend(Unit.INSTANCE);
        }
    }
}
