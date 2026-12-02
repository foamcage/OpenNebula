package zip.nebula.client.feature.routes.editor.ui;

import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Map;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function5;
import kotlin.jvm.internal.Ref.LongRef;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KFunction;
import kotlin.text.StringsKt;
import zip.nebula.client.feature.routes.editor.RouteDraft;
import zip.nebula.client.feature.routes.editor.RouteEditorFeature;
import zip.nebula.client.feature.routes.editor.RouteEditorOverlayUi;
import zip.nebula.client.feature.routes.engine.RouteBuilderCommand;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class RouteEditorHeaderUi {

    private RouteEditorHeaderUi() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderHeaderToolbar(RouteDraft routeDraft, boolean isDirty, Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(-1018024201);
        int dirty = computeHeaderDirtyFlags(composer2, routeDraft, isDirty, idx);
        if (composer2.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            Object rememberedConfirmDiscard = composer2.rememberedValue();
            if (rememberedConfirmDiscard == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state);
                rememberedConfirmDiscard = state;
            }
            MutableState confirmDiscardState = (MutableState) rememberedConfirmDiscard;

            Object rememberedTypePicker = composer2.rememberedValue();
            if (rememberedTypePicker == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state);
                rememberedTypePicker = state;
            }
            MutableState typePickerOpenState = (MutableState) rememberedTypePicker;

            MeasurePolicy columnPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getStart(), composer2, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, columnPolicy, Modifier.Companion);

            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, Modifier.Companion);

            renderEditableRouteTitle(
                routeDraft.getName(),
                ComposeLayout.rowWeight(RowScopeInstance.INSTANCE, Modifier.Companion, 1.0F, false, 2),
                composer2,
                0
            );

            boolean isTypePickerOpen = Boolean.TRUE.equals(typePickerOpenState.getValue());
            long typeColor = ThemeColors.INSTANCE.hudTextSecondary(composer2, 6);
            Object rememberedToggleType = composer2.rememberedValue();
            if (rememberedToggleType == Composer.Companion.getEmpty()) {
                Function0 toggleType = () -> {
                    typePickerOpenState.setValue(!Boolean.TRUE.equals(typePickerOpenState.getValue()));
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(toggleType);
                rememberedToggleType = toggleType;
            }
            RouteEditorOverlayUi.renderSectionAlt(
                routeDraft.getType().name(),
                isTypePickerOpen,
                TextUnitKt.getSp(10.5),
                typeColor,
                (Function0) rememberedToggleType,
                composer2,
                24960
            );

            MeasurePolicy actionRowPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer2, 48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, actionRowPolicy, Modifier.Companion);

            String undoTooltip = resolveUndoTooltip();
            boolean canUndo = RouteEditorFeature.INSTANCE.getText() != null;
            Object rememberedUndoRef = composer2.rememberedValue();
            if (rememberedUndoRef == Composer.Companion.getEmpty()) {
                KFunction undoRef = new RouteEditorOverlayUi.UndoRef(RouteEditorFeature.INSTANCE);
                composer2.updateRememberedValue(undoRef);
                rememberedUndoRef = undoRef;
            }
            RouteEditorOverlayUi.renderSection(
                "rotate-ccw", undoTooltip, null, canUndo, false, false, (Function0) rememberedUndoRef, composer2, 6, 52
            );

            boolean shortcutsVisible = RouteEditorFeature.INSTANCE.getShowShortcuts();
            String shortcutsTooltip = shortcutsVisible ? "Hide the shortcuts" : "Show the shortcuts";
            Object rememberedShortcutsToggle = composer2.rememberedValue();
            if (rememberedShortcutsToggle == Composer.Companion.getEmpty()) {
                Function0 toggleShortcuts = RouteEditorHeaderUi::toggleShortcutsVisibility;
                composer2.updateRememberedValue(toggleShortcuts);
                rememberedShortcutsToggle = toggleShortcuts;
            }
            RouteEditorOverlayUi.renderSection(
                "keyboard", shortcutsTooltip, null, false, false, shortcutsVisible,
                (Function0) rememberedShortcutsToggle, composer2, 1572870, 28
            );

            if (Boolean.TRUE.equals(confirmDiscardState.getValue()) && isDirty) {
                composer2.startReplaceGroup(-1203515964);
                Modifier discardModifier = ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(24.0F));
                Object rememberedDiscard = composer2.rememberedValue();
                if (rememberedDiscard == Composer.Companion.getEmpty()) {
                    Function0 confirmDiscard = () -> {
                        confirmDiscardState.setValue(false);
                        RouteEditorFeature.INSTANCE.openTarget();
                        return Unit.INSTANCE;
                    };
                    composer2.updateRememberedValue(confirmDiscard);
                    rememberedDiscard = confirmDiscard;
                }
                RouteEditorControlsUi.renderActionButton(
                    "Discard?", discardModifier, null, false, true, false,
                    (Function0) rememberedDiscard, composer2, 1597494, 44
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1203509646);
                String closeTooltip = isDirty ? "Close without saving" : "Close the editor";
                boolean dirtyFlagChanged = (dirty & 112) == 32;
                Object rememberedClose = composer2.rememberedValue();
                if (dirtyFlagChanged || rememberedClose == Composer.Companion.getEmpty()) {
                    Function0 onCloseClick = () -> handleCloseEditorClick(isDirty, confirmDiscardState);
                    composer2.updateRememberedValue(onCloseClick);
                    rememberedClose = onCloseClick;
                }
                RouteEditorOverlayUi.renderSection(
                    "x", closeTooltip, null, false, false, false, (Function0) rememberedClose, composer2, 6, 60
                );
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();

            if (Boolean.TRUE.equals(typePickerOpenState.getValue())) {
                composer2.startReplaceGroup(2135137276);
                RouteEditorOverlayUi.renderSectionSecondary(
                    RouteBuilderCommand.PrimaryMode.getEntries(),
                    3,
                    ComposableLambdaKt.rememberComposableLambda(
                        908074865,
                        true,
                        (Function5) (rowScope, primaryMode, modifier, itemComposer, number) -> RouteEditorOverlayUi.renderContent(
                            routeDraft,
                            typePickerOpenState,
                            (RowScope) rowScope,
                            (RouteBuilderCommand.PrimaryMode) primaryMode,
                            (Modifier) modifier,
                            (Composer) itemComposer,
                            ((Number) number).intValue()
                        ),
                        composer2,
                        54
                    ),
                    composer2,
                    432
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1764975797);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (recomposer, changed) -> {
                    renderHeaderToolbar(
                        routeDraft, isDirty, (Composer) recomposer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
                    );
                    return Unit.INSTANCE;
                }
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderEditableRouteTitle(String routeName, Modifier modifier, Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(897925098);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer2.changed(routeName) ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            dirty |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            Object rememberedEditing = composer2.rememberedValue();
            if (rememberedEditing == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state);
                rememberedEditing = state;
            }
            MutableState editingState = (MutableState) rememberedEditing;

            if (Boolean.TRUE.equals(editingState.getValue())) {
                composer2.startReplaceGroup(1030403713);
                FocusRequester focusRequester = (FocusRequester) ComposeStateUtils.remember(
                    composer2, FocusRequester::new
                );
                TextStyle titleEditStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    0L, TextUnitKt.getSp(13), null, null, null, null, null, 0L, null, null, null, 0L,
                    null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777213, null
                );
                Object rememberedStopEdit = composer2.rememberedValue();
                if (rememberedStopEdit == Composer.Companion.getEmpty()) {
                    Function0 stopEditing = () -> {
                        editingState.setValue(false);
                        return Unit.INSTANCE;
                    };
                    composer2.updateRememberedValue(stopEditing);
                    rememberedStopEdit = stopEditing;
                }
                Function1 renameRef = (Function1) ComposeStateUtils.remember(
                    composer2, () -> new RouteEditorOverlayUi.RenameRef(RouteEditorFeature.INSTANCE)
                );
                RouteEditorTextFieldUi.renderInlineTextField(
                    routeName, modifier, null, false, null, titleEditStyle, focusRequester, null,
                    (Function0) rememberedStopEdit, renameRef, composer2, 102236160 | (14 & dirty) | (112 & dirty), 156
                );

                Object rememberedFocusEffect = composer2.rememberedValue();
                if (rememberedFocusEffect == Composer.Companion.getEmpty()) {
                    Function2 asyncTask = new RouteEditorOverlayUi.AsyncTask(focusRequester, null);
                    composer2.updateRememberedValue(asyncTask);
                    rememberedFocusEffect = asyncTask;
                }
                EffectsKt.LaunchedEffect(Unit.INSTANCE, (Function2) rememberedFocusEffect, composer2, 6);
                composer2.endReplaceGroup();
                ScopeUpdateScope earlyScope = composer2.endRestartGroup();
                if (earlyScope != null) {
                    earlyScope.updateScope(
                        (Function2) (recomposer, changed) -> {
                            renderEditableRouteTitle(
                                routeName, modifier, (Composer) recomposer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
                            );
                            return Unit.INSTANCE;
                        }
                    );
                }
                return;
            }

            composer2.startReplaceGroup(1030794840);
            composer2.endReplaceGroup();
            Modifier dragModifier = applyHeaderDragPointerInput(
                ComposeLayout.height(modifier, RouteEditorOverlayUi.ALTERNATE_FACTOR)
            );
            Object rememberedInteraction = composer2.rememberedValue();
            if (rememberedInteraction == Composer.Companion.getEmpty()) {
                MutableInteractionSource source = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(source);
                rememberedInteraction = source;
            }
            Object rememberedStartEdit = composer2.rememberedValue();
            if (rememberedStartEdit == Composer.Companion.getEmpty()) {
                Function0 startEditing = () -> {
                    editingState.setValue(true);
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(startEditing);
                rememberedStartEdit = startEditing;
            }
            Modifier clickableModifier = ComposeInteraction.clickable(
                dragModifier, (MutableInteractionSource) rememberedInteraction, null, false, null, null,
                (Function0) rememberedStartEdit, 28
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenterStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, clickableModifier);
            long accentColor = ComposeGraphics.colorUnbox(
                (Color) composer2.consume(MacroHudComponents.getCOMPOSITION_LOCAL())
            );
            RouteEditorOverlayUi.renderSection(
                routeName, TextUnitKt.getSp(13), accentColor, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                null, composer2, 48 | (14 & dirty), 16
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (recomposer, changed) -> {
                    renderEditableRouteTitle(
                        routeName, modifier, (Composer) recomposer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
                    );
                    return Unit.INSTANCE;
                }
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderIslandFieldContent(RouteDraft routeDraft, RowScope rowScope, Composer composer, int idx) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changed(rowScope) ? 4 : 2;
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            String islandLabel = resolveIslandDisplayText(routeDraft);
            long textColor;
            if (routeDraft.getType() == RouteBuilderCommand.PrimaryMode.Island && routeDraft.getIsland() == null) {
                composer.startReplaceGroup(-350279551);
                composer.endReplaceGroup();
                textColor = RouteEditorOverlayUi.TIMESTAMP;
            } else {
                composer.startReplaceGroup(-350278744);
                textColor = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
                composer.endReplaceGroup();
            }
            RouteEditorOverlayUi.renderSection(
                islandLabel,
                TextUnitKt.getSp(11),
                textColor,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                composer,
                48,
                0
            );

            Object rememberedUseCurrent = composer.rememberedValue();
            if (rememberedUseCurrent == Composer.Companion.getEmpty()) {
                Function0 useCurrent = RouteEditorHeaderUi::useCurrentIsland;
                composer.updateRememberedValue(useCurrent);
                rememberedUseCurrent = useCurrent;
            }
            RouteEditorOverlayUi.renderSection(
                "earth", "Use the island you're on", null, false, false, false,
                (Function0) rememberedUseCurrent, composer, 1572918, 60
            );

            if (routeDraft.getType() == RouteBuilderCommand.PrimaryMode.Warp && routeDraft.getIsland() != null) {
                composer.startReplaceGroup(-350268907);
                Object rememberedClear = composer.rememberedValue();
                if (rememberedClear == Composer.Companion.getEmpty()) {
                    Function0 clearIsland = RouteEditorHeaderUi::clearIsland;
                    composer.updateRememberedValue(clearIsland);
                    rememberedClear = clearIsland;
                }
                RouteEditorOverlayUi.renderSection(
                    "x", "No island", null, false, false, false, (Function0) rememberedClear, composer, 1572918, 60
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(2026622472);
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderModeToolbar(
        RouteDraft routeDraft,
        RouteEditorFeature.Mode selectedMode,
        Composer composer,
        int idx
    ) {
        Composer composer2 = composer.startRestartGroup(-582822201);
        int dirty = computeModeToolbarDirtyFlags(composer2, routeDraft, selectedMode, idx);
        if (composer2.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            RouteEditorOverlayUi.renderSectionSecondary(
                RouteEditorFeature.INSTANCE.resolveItems(routeDraft.getType()),
                4,
                ComposableLambdaKt.rememberComposableLambda(
                    731450219,
                    true,
                    (Function5) (rowScope, mode, modifier, itemComposer, number) -> RouteEditorOverlayUi.renderContentAlt(
                        selectedMode,
                        (RowScope) rowScope,
                        (RouteEditorFeature.Mode) mode,
                        (Modifier) modifier,
                        (Composer) itemComposer,
                        ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                432
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (recomposer, changed) -> {
                    renderModeToolbar(
                        routeDraft, selectedMode, (Composer) recomposer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
                    );
                    return Unit.INSTANCE;
                }
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderPanelFrameContent(
        boolean compact,
        RouteDraft routeDraft,
        Map map,
        boolean isDirty,
        RouteEditorFeature.Mode mode,
        int idx,
        BoxScope boxScope,
        Composer composer,
        int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            Modifier widthModifier = compact
                ? ComposeLayout.widthIn(Modifier.Companion, 0.0F, RouteEditorOverlayUi.PRIMARY_FACTOR, 1)
                : ComposeLayout.width(Modifier.Companion, RouteEditorOverlayUi.FACTOR);
            MacroHudComponents.renderSection(
                widthModifier,
                0.0F,
                0.0F,
                ComposableLambdaKt.rememberComposableLambda(
                    -366060253,
                    true,
                    (Function3) (innerScope, innerComposer, number) -> RouteEditorOverlayUi.renderContent(
                        compact, routeDraft, map, isDirty, mode, idx,
                        (BoxScope) innerScope, (Composer) innerComposer, ((Number) number).intValue()
                    ),
                    composer,
                    54
                ),
                composer,
                3072,
                6
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Modifier applyHeaderDragPointerInput(Modifier modifier) {
        return SuspendingPointerInputFilterKt.pointerInput(
            ComposeInteraction.pointerHoverIcon(modifier, PointerIcon.Companion.getHand(), false, 2),
            Unit.INSTANCE,
            HeaderDragPointerHandler.INSTANCE
        );
    }

    public static Unit selectRouteType(RouteBuilderCommand.PrimaryMode primaryMode, MutableState pickerState) {
        RouteEditorFeature.INSTANCE.applyTargetExtra(primaryMode);
        pickerState.setValue(false);
        return Unit.INSTANCE;
    }

    public static boolean commitWarpCommand(String rawCommand) {
        RouteEditorFeature.INSTANCE.applyText(StringsKt.trim(rawCommand).toString());
        return true;
    }

    public static Unit useCurrentIsland() {
        RouteEditorFeature.INSTANCE.applyTargetAlt(SkyBlockProfileTracker.INSTANCE.getEntry());
        return Unit.INSTANCE;
    }

    public static Unit clearIsland() {
        RouteEditorFeature.INSTANCE.applyTargetAlt(null);
        return Unit.INSTANCE;
    }

    public static Unit selectEditorMode(RouteEditorFeature.Mode mode) {
        RouteEditorFeature.INSTANCE.applyTarget(mode);
        return Unit.INSTANCE;
    }

    public static Unit togglePreviewFromStart() {
        RouteEditorFeature.invokeWithDefaults(RouteEditorFeature.INSTANCE, 0, 1, null);
        return Unit.INSTANCE;
    }

    public static Unit startPreviewFromIndex(int idx) {
        RouteEditorFeature.INSTANCE.applyCountFallback(RangesKt.coerceAtLeast(idx, 0));
        return Unit.INSTANCE;
    }

    private static Unit toggleShortcutsVisibility() {
        RouteEditorFeature.INSTANCE.setShowShortcuts(!RouteEditorFeature.INSTANCE.getShowShortcuts());
        return Unit.INSTANCE;
    }

    private static Unit handleCloseEditorClick(boolean isDirty, MutableState confirmDiscardState) {
        if (isDirty) {
            confirmDiscardState.setValue(true);
        } else {
            RouteEditorFeature.INSTANCE.openTarget();
        }
        return Unit.INSTANCE;
    }

    private static String resolveUndoTooltip() {
        String label = RouteEditorFeature.INSTANCE.getText();
        return label != null ? "Undo: " + label + " (Ctrl+Z)" : "Nothing to undo";
    }

    private static String resolveIslandDisplayText(RouteDraft routeDraft) {
        SkyBlockProfileTracker.Stage island = routeDraft.getIsland();
        if (island != null) {
            String secondaryText = island.getSecondaryText();
            if (secondaryText != null) {
                return secondaryText;
            }
        }
        return "Not set";
    }

    private static int computeHeaderDirtyFlags(Composer composer, RouteDraft routeDraft, boolean isDirty, int idx) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            boolean changedDraft;
            if ((idx & 8) == 0) {
                changedDraft = composer.changed(routeDraft);
            } else {
                changedDraft = composer.changedInstance(routeDraft);
            }
            dirty |= changedDraft ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            dirty |= composer.changed(isDirty) ? 32 : 16;
        }
        return dirty;
    }

    private static int computeModeToolbarDirtyFlags(
        Composer composer,
        RouteDraft routeDraft,
        RouteEditorFeature.Mode selectedMode,
        int idx
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            boolean changedDraft;
            if ((idx & 8) == 0) {
                changedDraft = composer.changed(routeDraft);
            } else {
                changedDraft = composer.changedInstance(routeDraft);
            }
            dirty |= changedDraft ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            dirty |= composer.changed(selectedMode.ordinal()) ? 32 : 16;
        }
        return dirty;
    }

    private static final class HeaderDragPointerHandler implements PointerInputEventHandler {
        static final HeaderDragPointerHandler INSTANCE = new HeaderDragPointerHandler();

        @Override
        public Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            LongRef startTopLeft = new LongRef();
            startTopLeft.element = ComposeUnits.offsetZero();
            LongRef dragDelta = new LongRef();
            dragDelta.element = ComposeUnits.offsetZero();
            Object result = ComposeUiReflectBridge.DragGestureDetectorKt_detectDragGestures$default(
                pointerInputScope,
                (Function1) offset -> onDragStart(startTopLeft, dragDelta),
                (Function0) HeaderDragPointerHandler::onDragEnd,
                null,
                (Function2) (change, offset) -> onDragDelta(
                    dragDelta, startTopLeft, (PointerInputChange) change, (Offset) offset
                ),
                continuation,
                4,
                null
            );
            return result == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? result : Unit.INSTANCE;
        }

        private static Unit onDragStart(LongRef startTopLeft, LongRef dragDelta) {
            Rect rect = HudLayoutRegistry.INSTANCE.resolveBoundsRect(RouteEditorFeature.INSTANCE.getHudPanel());
            startTopLeft.element = rect != null
                ? ComposeTextUnitReflectBridge.Rect_getTopLeft_F1C5BW0(rect)
                : ComposeUnits.offsetZero();
            dragDelta.element = ComposeUnits.offsetZero();
            return Unit.INSTANCE;
        }

        private static Unit onDragEnd() {
            HudLayoutRegistry.INSTANCE.processTarget();
            return Unit.INSTANCE;
        }

        private static Unit onDragDelta(
            LongRef dragDelta,
            LongRef startTopLeft,
            PointerInputChange change,
            Offset offset
        ) {
            change.consume();
            dragDelta.element = ComposeUnits.offsetPlus(dragDelta.element, ComposeUnits.offsetUnbox(offset));
            RouteEditorFeature.INSTANCE.applyTimestamp(ComposeUnits.offsetPlus(startTopLeft.element, dragDelta.element));
            return Unit.INSTANCE;
        }
    }
}
