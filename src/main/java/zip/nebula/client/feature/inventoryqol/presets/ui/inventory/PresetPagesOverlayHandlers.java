package zip.nebula.client.feature.inventoryqol.presets.ui.inventory;

import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import java.util.List;
import java.util.Map;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.feature.inventoryqol.custom.RecacheButtonWidget;
import zip.nebula.client.feature.inventoryqol.presets.ui.AbstractPresetOverlayFeature;
import zip.nebula.client.feature.inventoryqol.presets.ui.PresetPagesOverlayView;
import zip.nebula.client.feature.inventoryqol.wardrobe.WardrobeSlotStatus;
import zip.nebula.client.skyblock.wardrobe.WardrobeSlot;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class PresetPagesOverlayHandlers {

    private PresetPagesOverlayHandlers() {
    }

    public static Unit populateLazyRowItems(
            List itemIds,
            Map slotMap,
            AbstractPresetOverlayFeature feature,
            LazyListScope lazyListScope
    ) {
        Function1 keyFn = indexObj -> itemIds.get(((Number) indexObj).intValue());
        Function1 contentTypeFn = indexObj -> null;
        lazyListScope.items(
                itemIds.size(),
                keyFn,
                contentTypeFn,
                (Function4) ComposableLambdaKt.composableLambdaInstance(
                        802480018,
                        true,
                        new SlotRowItemAdapter(itemIds, slotMap, feature)
                )
        );
        return Unit.INSTANCE;
    }

    public static Unit drawCardBorderStroke(float strokeDp, long strokeColor, DrawScope drawScope) {
        float pxValue = ComposeGraphics.drawScopeToPx(drawScope, strokeDp);
        long scopeSize = ComposeGraphics.drawScopeSize(drawScope);
        float cornerPx = ComposeUiReflectBridge.CornerSize_toPx_TmRCtEA(
                PresetPagesOverlayView.CORNER_SHAPE.getTopStart(), scopeSize, drawScope
        );
        float halfStroke = pxValue / 2.0F;
        long halfBits = (long) Float.floatToRawIntBits(halfStroke);
        long topLeft = ComposeUnits.offset((halfBits << 32) | (halfBits & 4294967295L));
        float innerWidth = Float.intBitsToFloat((int) (scopeSize >> 32)) - pxValue;
        float innerHeight = Float.intBitsToFloat((int) (scopeSize & 4294967295L)) - pxValue;
        long wBits = (long) Float.floatToRawIntBits(innerWidth);
        long hBits = (long) Float.floatToRawIntBits(innerHeight);
        long innerSize = ComposeUnits.sizeRaw((wBits << 32) | (hBits & 4294967295L));
        float adjustedCorner = cornerPx - halfStroke;
        long cBits = (long) Float.floatToRawIntBits(adjustedCorner);
        Stroke stroke = KotlinReflectBridge.newSynthetic(
                Stroke.class,
                "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                pxValue, 0.0F, 0, 0, null, 30, null
        );
        ComposeGraphics.drawRoundRect(
                drawScope,
                strokeColor,
                topLeft,
                innerSize,
                ComposeUnits.cornerRadius((cBits << 32) | (cBits & 4294967295L)),
                stroke,
                0.0F,
                null,
                0,
                224
        );
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeHeaderBackButton(String backTooltip, AbstractPresetOverlayFeature feature, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            String tooltip = backTooltip.isEmpty() ? "Go Back" : backTooltip;
            boolean featureChanged = composer.changedInstance(feature);
            Function0 onBack = (Function0) ComposeStateUtils.remember(
                    composer,
                    featureChanged,
                    () -> (Function0) () -> {
                        feature.refreshOverlayPages();
                        return Unit.INSTANCE;
                    }
            );
            NebulaUiPrimitives.renderSectionAlt(
                    "chevron-left", tooltip, onBack, null, false, false, false, 0.0F, ComposeUnits.dp(15.0F),
                    composer, 100663302, 248
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeHeaderRecacheButton(AbstractPresetOverlayFeature feature, Composer composer, int primaryChanged) {
        if (composer.shouldExecute((primaryChanged & 3) != 2, primaryChanged & 1)) {
            boolean canRefresh = feature.canRefreshPages();
            boolean isScanning = feature.isScanningPages();
            boolean featureChanged = composer.changedInstance(feature);
            Function0 onRecache = (Function0) ComposeStateUtils.remember(
                    composer,
                    featureChanged,
                    () -> (Function0) () -> {
                        feature.requestBackgroundScan();
                        return Unit.INSTANCE;
                    }
            );
            RecacheButtonWidget.renderSection(canRefresh, isScanning, onRecache, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeHeaderEditToggleButton(boolean editMode, AbstractPresetOverlayFeature feature, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            Function0 onToggleEdit = (Function0) ComposeStateUtils.remember(
                    composer,
                    composer.changedInstance(feature),
                    () -> (Function0) () -> {
                        feature.toggleEditMode();
                        return Unit.INSTANCE;
                    }
            );
            NebulaUiPrimitives.renderSection(
                    editMode ? "Done" : "Edit",
                    onToggleEdit,
                    null,
                    editMode ? "check" : "pencil",
                    editMode ? ButtonStyleVariant.Primary : ButtonStyleVariant.Secondary,
                    false,
                    composer,
                    0,
                    36
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeSearchSetsField(
            AbstractPresetOverlayFeature feature,
            FocusRequester focusRequester,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            String draft = feature.getSlotNameDraft();
            boolean featureChanged = composer.changedInstance(feature);
            Function1 onDraftChange = (Function1) ComposeStateUtils.remember(
                    composer,
                    featureChanged,
                    () -> (Function1) entry -> {
                        feature.setSlotNameDraft((String) entry);
                        return Unit.INSTANCE;
                    }
            );
            Modifier modifier = feature.trackFocusModifier(
                    ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(150.0F)), "search"
            );
            NebulaUiPrimitives.renderSection(
                    draft, onDraftChange, modifier, "Search sets", "search",
                    false, false, null, 0, null, null, focusRequester, null, null,
                    composer, 27648, 48, 14304
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeSlotRenameField(
            AbstractPresetOverlayFeature feature,
            int slotNumber,
            WardrobeSlot wardrobeSlot,
            Composer composer,
            int primaryChanged
    ) {
        if (composer.shouldExecute((primaryChanged & 3) != 2, primaryChanged & 1)) {
            String customName = feature.getCustomSlotName(slotNumber);
            if (customName == null) {
                customName = "";
            }
            boolean keyChanged = composer.changedInstance(feature) | composer.changed(slotNumber);
            Function1 onRename = (Function1) ComposeStateUtils.remember(
                    composer,
                    keyChanged,
                    () -> (Function1) entry -> {
                        feature.renameCustomSlot(slotNumber, (String) entry);
                        return Unit.INSTANCE;
                    }
            );
            Modifier modifier = feature.trackFocusModifier(
                    ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(150.0F)), "name"
            );
            NebulaUiPrimitives.renderSection(
                    customName, onRename, modifier, feature.formatPresetSlotTitle(wardrobeSlot),
                    null, false, false, null, 0, null, null, null, null, null,
                    composer, 0, 0, 16368
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeSlotPinButton(AbstractPresetOverlayFeature feature, int slotNumber, Composer composer, int primaryChanged) {
        if (composer.shouldExecute((primaryChanged & 3) != 2, primaryChanged & 1)) {
            boolean isPinned = feature.isSlotPinned(slotNumber);
            String tooltip = isPinned ? "Unpin" : "Pin";
            boolean keyChanged = composer.changedInstance(feature) | composer.changed(slotNumber);
            Function0 onTogglePin = (Function0) ComposeStateUtils.remember(
                    composer,
                    keyChanged,
                    () -> (Function0) () -> {
                        feature.toggleSlotPin(slotNumber);
                        return Unit.INSTANCE;
                    }
            );
            NebulaUiPrimitives.renderSectionAlt(
                    "pin", tooltip, onTogglePin, null, false, false, isPinned, 0.0F, ComposeUnits.dp(13.0F),
                    composer, 100663302, 184
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeSlotKeybindButton(
            boolean capturingKey,
            AbstractPresetOverlayFeature feature,
            int slotNumber,
            Composer composer,
            int primaryChanged
    ) {
        if (composer.shouldExecute((primaryChanged & 3) != 2, primaryChanged & 1)) {
            String label;
            if (capturingKey) {
                label = "Press a key, Esc clears";
            } else {
                String subtitle = feature.findSlotSubtitle(slotNumber);
                label = "Key: " + (subtitle != null ? subtitle : "None");
            }
            boolean keyChanged = composer.changedInstance(feature) | composer.changed(slotNumber);
            Function0 onClick = (Function0) ComposeStateUtils.remember(
                    composer,
                    keyChanged,
                    () -> (Function0) () -> {
                        feature.toggleSlotExpanded(slotNumber);
                        return Unit.INSTANCE;
                    }
            );
            NebulaUiPrimitives.renderSection(
                    label,
                    onClick,
                    null,
                    "keyboard",
                    capturingKey ? ButtonStyleVariant.Primary : ButtonStyleVariant.Secondary,
                    false,
                    composer,
                    3072,
                    36
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final class SlotRowItemAdapter implements Function4 {

        private final List items;
        private final Map lookupMap;
        private final AbstractPresetOverlayFeature feature;

        public SlotRowItemAdapter(List items, Map lookupMap, AbstractPresetOverlayFeature feature) {
            this.items = items;
            this.lookupMap = lookupMap;
            this.feature = feature;
        }

        @Composable
        public final void applyLazyItemScope(LazyItemScope lazyItemScope, int itemIndex, Composer composer, int changed) {
            int dirty = changed;
            if ((changed & 6) == 0) {
                dirty = changed | (composer.changed(lazyItemScope) ? 4 : 2);
            }
            if ((changed & 48) == 0) {
                dirty |= composer.changed(itemIndex) ? 32 : 16;
            }
            if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(802480018, dirty, -1, "androidx.compose.foundation.lazy.items.<anonymous> (LazyDsl.kt:179)");
                }
                int slotId = ((Number) this.items.get(itemIndex)).intValue();
                composer.startReplaceGroup(1850075989);
                WardrobeSlot wardrobeSlot = (WardrobeSlot) this.lookupMap.get(slotId);
                if (wardrobeSlot == null) {
                    composer.startReplaceGroup(-494507824);
                    Modifier dividerMod = ComposeLayout.height(
                            ComposeLayout.width(
                                    ComposeLayout.paddingHVDefault(Modifier.Companion, 0.0F, ComposeUnits.dp(8.0F), 1),
                                    ComposeUnits.dp(1.0F)
                            ),
                            ComposeUnits.dp(71.0F)
                    );
                    BoxKt.Box(ComposeGraphics.backgroundDefault(dividerMod, ThemeColors.INSTANCE.divider(composer, 6), null, 2), composer, 0);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-494503630);
                    PresetPagesOverlayView.processAbstractPresetOverlayFeature(
                            this.feature,
                            wardrobeSlot,
                            composer,
                            AbstractPresetOverlayFeature.COUNT | (WardrobeSlot.COMPOSE_STABILITY << 3)
                    );
                    composer.endReplaceGroup();
                }
                composer.endReplaceGroup();
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventEnd();
                }
            } else {
                composer.skipToGroupEnd();
            }
        }

        @Override
        public Object invoke(Object scope, Object index, Object composer, Object changed) {
            this.applyLazyItemScope((LazyItemScope) scope, ((Number) index).intValue(), (Composer) composer, ((Number) changed).intValue());
            return Unit.INSTANCE;
        }
    }

    public static final class SearchFocusTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final AbstractPresetOverlayFeature feature;
        public final FocusRequester focusRequester;

        public SearchFocusTask(AbstractPresetOverlayFeature feature, FocusRequester focusRequester, Continuation continuation) {
            super(2, continuation);
            this.feature = feature;
            this.focusRequester = focusRequester;
        }

        @Override
        public final Object invokeSuspend(Object entry) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(entry);
            if (this.feature.getTotalSlotCount() > 0) {
                ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(this.focusRequester, 0, 1, null);
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object entry, Continuation continuation) {
            return new SearchFocusTask(this.feature, this.focusRequester, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((SearchFocusTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object entry, Object primaryEntry) {
            return this.launchCoroutine((CoroutineScope) entry, (Continuation) primaryEntry);
        }
    }

    public static final class SlotHoverSyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final AbstractPresetOverlayFeature feature;
        public final WardrobeSlot slot;
        public final State hoveredState;

        public SlotHoverSyncTask(AbstractPresetOverlayFeature feature, WardrobeSlot slot, State hoveredState, Continuation continuation) {
            super(2, continuation);
            this.feature = feature;
            this.slot = slot;
            this.hoveredState = hoveredState;
        }

        @Override
        public final Object invokeSuspend(Object entry) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(entry);
            if (PresetPagesOverlayView.matchesSnakeMessageFallback(this.hoveredState)) {
                this.feature.setSelectedSlotIndex(Integer.valueOf(this.slot.getSlotNumber()));
            } else {
                Integer selected = this.feature.getSelectedSlotIndex();
                if (selected != null && selected == this.slot.getSlotNumber()) {
                    this.feature.setSelectedSlotIndex(null);
                }
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object entry, Continuation continuation) {
            return new SlotHoverSyncTask(this.feature, this.slot, this.hoveredState, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((SlotHoverSyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object entry, Object primaryEntry) {
            return this.launchCoroutine((CoroutineScope) entry, (Continuation) primaryEntry);
        }
    }

    public static final class ScrollToEquippedSlotTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final List items;
        public final LazyListState lazyListState;
        public final Map lookupMap;

        public ScrollToEquippedSlotTask(List items, LazyListState lazyListState, Map lookupMap, Continuation continuation) {
            super(2, continuation);
            this.items = items;
            this.lazyListState = lazyListState;
            this.lookupMap = lookupMap;
        }

        @Override
        public final Object invokeSuspend(Object entry) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(entry);
            int equippedPos = -1;
            for (int pos = 0; pos < this.items.size(); pos++) {
                int slotNum = ((Number) this.items.get(pos)).intValue();
                WardrobeSlot slot = (WardrobeSlot) this.lookupMap.get(slotNum);
                if (slot != null && slot.getStatus() == WardrobeSlotStatus.EQUIPPED) {
                    equippedPos = pos;
                    break;
                }
            }
            ComposeUiReflectBridge.LazyListState_requestScrollToItem$default(this.lazyListState, Math.max(0, equippedPos - 2), 0, 2, null);
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object entry, Continuation continuation) {
            return new ScrollToEquippedSlotTask(this.items, this.lazyListState, this.lookupMap, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ScrollToEquippedSlotTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object entry, Object primaryEntry) {
            return this.launchCoroutine((CoroutineScope) entry, (Continuation) primaryEntry);
        }
    }

    public static final class BackgroundFocusTapHandler implements PointerInputEventHandler {

        private final AbstractPresetOverlayFeature feature;

        public BackgroundFocusTapHandler(AbstractPresetOverlayFeature feature) {
            this.feature = feature;
        }

        @Override
        public final Object invoke(PointerInputScope scope, Continuation continuation) {
            Object result = ComposeInteraction.detectTapGestures(
                    scope,
                    null,
                    null,
                    null,
                    (Offset offset) -> {
                        this.feature.requestFocusRefresh();
                        return Unit.INSTANCE;
                    },
                    7,
                    continuation
            );
            return result == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? result : Unit.INSTANCE;
        }
    }
}
