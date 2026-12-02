package zip.nebula.client.feature.dungeonutils.route.ui;

import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.interaction.FocusInteractionKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.text.BasicTextFieldKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusChangedModifierKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.focus.FocusRequesterModifierKt;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextRangeKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.TextFieldValue;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics.Kotlin;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.ui.widget.input.RouteDropdownMenu;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class RouteEditorPickerEntryRows {
    private RouteEditorPickerEntryRows() {
    }

    public static void renderScrollableEntryList(
        List<String> items,
        int maxEntryLength,
        ScrollState scrollState,
        Function1 listUpdater,
        Composer composer,
        int changedFlags
    ) {
        composer = composer.startRestartGroup(-612129711);
        int dirty = changedFlags;
        if ((changedFlags & 6) == 0) {
            dirty |= RouteEditorPickerPrimitives.computeObjDirtyBit(composer, items, changedFlags, 8, 4, 2);
        }
        if ((changedFlags & 48) == 0) {
            dirty |= composer.changed(maxEntryLength) ? 32 : 16;
        }
        if ((changedFlags & 384) == 0) {
            dirty |= composer.changed(scrollState) ? 256 : 128;
        }
        if ((changedFlags & 3072) == 0) {
            dirty |= composer.changedInstance(listUpdater) ? 2048 : 1024;
        }
        if (composer.shouldExecute((dirty & 1171) != 1170, dirty & 1)) {
            FocusManager focusManager = (FocusManager) composer.consume(CompositionLocalsKt.getLocalFocusManager());
            Modifier boxMod = ComposeLayout.heightIn(
                Modifier.Companion, 0.0F, RouteEditorPickerPrimitives.LIST_MAX_HEIGHT_DP, 1
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, boxMod);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;

            float endPadding = scrollState.getMaxValue() > 0 ? ComposeUnits.dp(10.0F) : ComposeUnits.dp(0.0F);
            Modifier scrollColMod = ComposeLayout.paddingLTRB(
                ComposeLayout.verticalScroll(
                    RouteDropdownMenu.renderPanel(Modifier.Companion, scrollState, composer, 6 | (112 & (dirty >> 3))),
                    scrollState,
                    false,
                    null,
                    false,
                    14
                ),
                0.0F,
                0.0F,
                endPadding,
                0.0F,
                11
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, scrollColMod);
            composer.startReplaceGroup(-1900114938);

            for (int rowIndex = 0; rowIndex < items.size(); rowIndex++) {
                final int idx = rowIndex;
                String itemText = items.get(idx);
                composer.startMovableGroup(856948674, idx);
                if (idx > 0) {
                    composer.startReplaceGroup(856948519);
                    RouteEditorPickerPrimitives.renderDivider(true, composer, 6);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(795623379);
                    composer.endReplaceGroup();
                }
                boolean canMoveUp = idx > 0;
                boolean canMoveDown = idx < CollectionsKt.getLastIndex(items);

                boolean commitChanged = ((dirty & 7168) == 2048) | composer.changed(idx);
                Object rememberedCommit = composer.rememberedValue();
                if (commitChanged || rememberedCommit == Composer.Companion.getEmpty()) {
                    Function1 onCommit = updated -> {
                        listUpdater.invoke((Function1) cur -> RouteEditorPickerPrimitives.updateOrRemoveEntry(idx, (String) updated, (List<String>) cur));
                        return Unit.INSTANCE;
                    };
                    composer.updateRememberedValue(onCommit);
                    rememberedCommit = onCommit;
                }

                boolean moveChanged = composer.changedInstance(focusManager) | ((dirty & 7168) == 2048) | composer.changed(idx);
                Function1 onMove = (Function1) ComposeStateUtils.remember(
                    composer,
                    moveChanged,
                    () -> (Function1) delta -> {
                        ComposeUiReflectBridge.FocusManager_clearFocus$default(focusManager, false, 1, null);
                        int step = KotlinReflectBridge.unboxInt(delta);
                        listUpdater.invoke((Function1) cur -> RouteEditorPickerPrimitives.moveEntry(idx, step, (List<String>) cur));
                        return Unit.INSTANCE;
                    }
                );
                Function0 onRemove = (Function0) ComposeStateUtils.remember(
                    composer,
                    moveChanged,
                    () -> (Function0) () -> {
                        ComposeUiReflectBridge.FocusManager_clearFocus$default(focusManager, false, 1, null);
                        listUpdater.invoke((Function1) cur -> RouteEditorPickerPrimitives.removeEntryAt(idx, (List<String>) cur));
                        return Unit.INSTANCE;
                    }
                );
                renderEditableEntryRow(
                    idx + 1,
                    itemText,
                    maxEntryLength,
                    canMoveUp,
                    canMoveDown,
                    (Function1) rememberedCommit,
                    onMove,
                    onRemove,
                    composer,
                    896 & (dirty << 3)
                );
                composer.endMovableGroup();
            }
            composer.endReplaceGroup();
            composer.endNode();
            ThemedScrollbars.renderVerticalScrollStateBar(
                boxScope,
                scrollState,
                null,
                null,
                0.0F,
                ComposeUnits.dp(2.0F),
                composer,
                196608 | 6 | (112 & (dirty >> 3)),
                14
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (recomposeComposer, flags) -> recomposeScrollableEntryList(
                    items, maxEntryLength, scrollState, listUpdater, changedFlags, (Composer) recomposeComposer, ((Number) flags).intValue()
                )
            );
        }
    }

    private static Unit recomposeScrollableEntryList(
        List<String> items,
        int maxEntryLength,
        ScrollState scrollState,
        Function1 listUpdater,
        int changedFlags,
        Composer composer,
        int flags
    ) {
        renderScrollableEntryList(
            items, maxEntryLength, scrollState, listUpdater, composer, RecomposeScopeImplKt.updateChangedFlags(changedFlags | 1)
        );
        return Unit.INSTANCE;
    }

    public static void renderEditableEntryRow(
        int displayNumber,
        String entryText,
        int maxEntryLength,
        boolean canMoveUp,
        boolean canMoveDown,
        Function1 onTextCommitted,
        Function1 onMoveDelta,
        Function0 onRemove,
        Composer composer,
        int changedFlags
    ) {
        composer = composer.startRestartGroup(1158095745);
        int dirty = computeEntryRowDirtyBits(
            composer, displayNumber, entryText, maxEntryLength, canMoveUp, canMoveDown, onTextCommitted, onMoveDelta, onRemove, changedFlags
        );
        if (composer.shouldExecute((dirty & 4793491) != 4793490, dirty & 1)) {
            FocusManager focusManager = (FocusManager) composer.consume(CompositionLocalsKt.getLocalFocusManager());

            Object rememberedFocusReq = composer.rememberedValue();
            if (rememberedFocusReq == Composer.Companion.getEmpty()) {
                rememberedFocusReq = new FocusRequester();
                composer.updateRememberedValue(rememberedFocusReq);
            }
            FocusRequester focusRequester = (FocusRequester) rememberedFocusReq;

            MutableInteractionSource fieldInteraction = (MutableInteractionSource) ComposeStateUtils.remember(
                composer, InteractionSourceKt::MutableInteractionSource
            );
            Object rememberedHover = composer.rememberedValue();
            if (rememberedHover == Composer.Companion.getEmpty()) {
                rememberedHover = InteractionSourceKt.MutableInteractionSource();
                composer.updateRememberedValue(rememberedHover);
            }
            MutableInteractionSource rowHoverInteraction = (MutableInteractionSource) rememberedHover;

            State focusedState = FocusInteractionKt.collectIsFocusedAsState(fieldInteraction, composer, 6);
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(rowHoverInteraction, composer, 6);

            boolean textParamChanged = (dirty & 112) == 32;
            Object rememberedFieldState = composer.rememberedValue();
            if (textParamChanged || rememberedFieldState == Composer.Companion.getEmpty()) {
                TextFieldValue initialVal = KotlinReflectBridge.newSynthetic(
                    TextFieldValue.class,
                    "(Landroidx/compose/ui/text/AnnotatedString;JLandroidx/compose/ui/text/TextRange;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                    entryText,
                    TextRangeKt.TextRange(entryText.length()),
                    null,
                    4,
                    null
                );
                rememberedFieldState = ComposeStateUtils.mutableStateOf(initialVal);
                composer.updateRememberedValue(rememberedFieldState);
            }
            MutableState fieldValueState = (MutableState) rememberedFieldState;
            State latestEntryText = SnapshotStateKt.rememberUpdatedState(entryText, composer, 14 & (dirty >> 3));
            State latestOnCommitted = SnapshotStateKt.rememberUpdatedState(onTextCommitted, composer, 14 & (dirty >> 15));

            boolean isFocused = (Boolean) focusedState.getValue();
            boolean isHovered = (Boolean) hoveredState.getValue();
            long rowBgTarget = resolveRowBackgroundColor(composer, isFocused, isHovered);
            State animatedRowBg = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                rowBgTarget, null, null, null, composer, 0, 14
            );
            long indexColorTarget = resolveIndexLabelColor(composer, isFocused);
            State animatedIndexColor = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                indexColorTarget, null, null, null, composer, 0, 14
            );
            boolean controlsVisible = isHovered || isFocused;
            State controlsAlpha = AnimateAsStateKt.animateFloatAsState(
                controlsVisible ? 1.0F : 0.0F, null, 0.0F, null, null, composer, 0, 30
            );

            Modifier rowMod = ComposeInteraction.hoverable(
                ComposeGraphics.backgroundDefault(
                    ComposeLayout.height(
                        ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                        RouteEditorPickerPrimitives.ROW_HEIGHT_DP
                    ),
                    ComposeGraphics.colorUnbox((Color) animatedRowBg.getValue()),
                    null,
                    2
                ),
                rowHoverInteraction,
                false,
                2
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer, 48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            renderClickableRowIndex(displayNumber, animatedIndexColor, focusRequester, fieldValueState, composer);
            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(12.0F)), composer, 6);

            renderEntryTextField(
                rowScope,
                fieldValueState,
                latestEntryText,
                latestOnCommitted,
                focusRequester,
                focusManager,
                fieldInteraction,
                maxEntryLength,
                dirty,
                composer
            );

            renderRowActionButtons(
                controlsAlpha,
                controlsVisible,
                canMoveUp,
                canMoveDown,
                onMoveDelta,
                onRemove,
                dirty,
                composer
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (recomposeComposer, flags) -> recomposeEditableEntryRow(
                    displayNumber,
                    entryText,
                    maxEntryLength,
                    canMoveUp,
                    canMoveDown,
                    onTextCommitted,
                    onMoveDelta,
                    onRemove,
                    changedFlags,
                    (Composer) recomposeComposer,
                    ((Number) flags).intValue()
                )
            );
        }
    }

    private static int computeEntryRowDirtyBits(
        Composer composer,
        int displayNumber,
        String entryText,
        int maxEntryLength,
        boolean canMoveUp,
        boolean canMoveDown,
        Function1 onTextCommitted,
        Function1 onMoveDelta,
        Function0 onRemove,
        int changedFlags
    ) {
        int dirty = changedFlags;
        if ((changedFlags & 6) == 0) {
            dirty |= composer.changed(displayNumber) ? 4 : 2;
        }
        if ((changedFlags & 48) == 0) {
            dirty |= composer.changed(entryText) ? 32 : 16;
        }
        if ((changedFlags & 384) == 0) {
            dirty |= composer.changed(maxEntryLength) ? 256 : 128;
        }
        if ((changedFlags & 3072) == 0) {
            dirty |= composer.changed(canMoveUp) ? 2048 : 1024;
        }
        if ((changedFlags & 24576) == 0) {
            dirty |= composer.changed(canMoveDown) ? 16384 : 8192;
        }
        if ((changedFlags & 196608) == 0) {
            dirty |= composer.changedInstance(onTextCommitted) ? 131072 : 65536;
        }
        if ((changedFlags & 1572864) == 0) {
            dirty |= composer.changedInstance(onMoveDelta) ? 1048576 : 524288;
        }
        if ((changedFlags & 12582912) == 0) {
            dirty |= composer.changedInstance(onRemove) ? 8388608 : 4194304;
        }
        return dirty;
    }

    private static long resolveRowBackgroundColor(Composer composer, boolean isFocused, boolean isHovered) {
        if (isFocused) {
            composer.startReplaceGroup(533509780);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer, 6), 0.06F);
            composer.endReplaceGroup();
            return color;
        }
        if (isHovered) {
            composer.startReplaceGroup(533511860);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.04F);
            composer.endReplaceGroup();
            return color;
        }
        composer.startReplaceGroup(533513324);
        composer.endReplaceGroup();
        return ComposeGraphics.colorTransparent();
    }

    private static long resolveIndexLabelColor(Composer composer, boolean isFocused) {
        if (isFocused) {
            composer.startReplaceGroup(533516750);
            long color = ThemeColors.INSTANCE.primary(composer, 6);
            composer.endReplaceGroup();
            return color;
        }
        composer.startReplaceGroup(533518195);
        long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.5F);
        composer.endReplaceGroup();
        return color;
    }

    private static void renderClickableRowIndex(
        int displayNumber,
        State animatedIndexColor,
        FocusRequester focusRequester,
        MutableState fieldValueState,
        Composer composer
    ) {
        Object rememberedClickSource = composer.rememberedValue();
        if (rememberedClickSource == Composer.Companion.getEmpty()) {
            rememberedClickSource = InteractionSourceKt.MutableInteractionSource();
            composer.updateRememberedValue(rememberedClickSource);
        }
        boolean fieldStateChanged = composer.changed(fieldValueState);
        Object rememberedFocusRef = composer.rememberedValue();
        if (fieldStateChanged || rememberedFocusRef == Composer.Companion.getEmpty()) {
            rememberedFocusRef = new FocusAtEndRef(focusRequester, fieldValueState);
            composer.updateRememberedValue(rememberedFocusRef);
        }
        Modifier indexMod = ComposeInteraction.pointerHoverIcon(
            ComposeInteraction.clickable(
                ComposeLayout.width(Modifier.Companion, RouteEditorPickerPrimitives.INDEX_WIDTH_DP),
                (MutableInteractionSource) rememberedClickSource,
                null,
                false,
                null,
                null,
                (Function0) rememberedFocusRef,
                28
            ),
            PointerIcon.Companion.getText(),
            false,
            2
        );
        ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
            String.valueOf(displayNumber),
            indexMod,
            ComposeGraphics.colorUnbox((Color) animatedIndexColor.getValue()),
            null,
            TextUnitKt.getSp(11),
            null,
            null,
            null,
            0L,
            null,
            ComposeGraphics.textAlignBox(ComposeGraphics.textAlignEnd()),
            0L,
            0,
            false,
            0,
            0,
            null,
            NebulaTypography.INSTANCE.getMONO_STYLE(),
            composer,
            24576,
            0,
            130024
        );
    }

    private static void renderEntryTextField(
        RowScope rowScope,
        MutableState fieldValueState,
        State latestEntryText,
        State latestOnCommitted,
        FocusRequester focusRequester,
        FocusManager focusManager,
        MutableInteractionSource fieldInteraction,
        int maxEntryLength,
        int dirty,
        Composer composer
    ) {
        TextFieldValue currentVal = (TextFieldValue) fieldValueState.getValue();
        TextStyle fieldStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
            NebulaTypography.INSTANCE.getBODY_STYLE(),
            ThemeColors.INSTANCE.onBackground(composer, 6),
            TextUnitKt.getSp(13),
            null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L,
            null, null, null, 0, 0, null, 16777212, null
        );
        SolidColor cursorBrush = KotlinReflectBridge.newSynthetic(
            SolidColor.class,
            "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V",
            ThemeColors.INSTANCE.primary(composer, 6),
            null
        );
        Modifier baseMod = FocusRequesterModifierKt.focusRequester(
            ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1),
            focusRequester
        );
        boolean focusCallbackInvalid = composer.changed(fieldValueState)
            | composer.changed(latestEntryText)
            | composer.changed(latestOnCommitted);
        Object rememberedOnFocus = composer.rememberedValue();
        if (focusCallbackInvalid || rememberedOnFocus == Composer.Companion.getEmpty()) {
            Function1 onFocus = focusState -> {
                FocusState fs = (FocusState) focusState;
                TextFieldValue fv = (TextFieldValue) fieldValueState.getValue();
                String original = (String) latestEntryText.getValue();
                if (!fs.isFocused() && !Objects.equals(fv.getText(), original)) {
                    ((Function1) latestOnCommitted.getValue()).invoke(fv.getText());
                }
                return Unit.INSTANCE;
            };
            composer.updateRememberedValue(onFocus);
            rememberedOnFocus = onFocus;
        }
        Modifier focusAwareMod = FocusChangedModifierKt.onFocusChanged(baseMod, (Function1) rememberedOnFocus);

        boolean focusMgrInvalid = composer.changedInstance(focusManager);
        Object rememberedClearFocus = composer.rememberedValue();
        if (focusMgrInvalid || rememberedClearFocus == Composer.Companion.getEmpty()) {
            Function0 clearFocus = () -> {
                ComposeUiReflectBridge.FocusManager_clearFocus$default(focusManager, false, 1, null);
                return Unit.INSTANCE;
            };
            composer.updateRememberedValue(clearFocus);
            rememberedClearFocus = clearFocus;
        }
        Modifier fieldMod = RouteEditorPickerPrimitives.onPreviewEnterKey(focusAwareMod, (Function0) rememberedClearFocus);

        boolean valueCallbackInvalid = ((dirty & 896) == 256) | composer.changed(fieldValueState);
        Object rememberedOnValue = composer.rememberedValue();
        if (valueCallbackInvalid || rememberedOnValue == Composer.Companion.getEmpty()) {
            Function1 onValue = updated -> {
                TextFieldValue tfv = (TextFieldValue) updated;
                if (tfv.getText().length() <= maxEntryLength) {
                    fieldValueState.setValue(tfv);
                }
                return Unit.INSTANCE;
            };
            composer.updateRememberedValue(onValue);
            rememberedOnValue = onValue;
        }
        BasicTextFieldKt.BasicTextField(
            currentVal,
            (Function1) rememberedOnValue,
            fieldMod,
            false,
            false,
            fieldStyle,
            null,
            null,
            true,
            0,
            0,
            null,
            null,
            fieldInteraction,
            cursorBrush,
            RouteEditorPickerPrimitives.AddItemDialog.INSTANCE.getComposableContent(),
            composer,
            100663296,
            199680,
            7896
        );
    }

    private static void renderRowActionButtons(
        State controlsAlpha,
        boolean controlsVisible,
        boolean canMoveUp,
        boolean canMoveDown,
        Function1 onMoveDelta,
        Function0 onRemove,
        int dirty,
        Composer composer
    ) {
        boolean alphaChanged = composer.changed(controlsAlpha);
        Object rememberedAlphaLayer = composer.rememberedValue();
        if (alphaChanged || rememberedAlphaLayer == Composer.Companion.getEmpty()) {
            Function1 layerBlock = layer -> {
                ((GraphicsLayerScope) layer).setAlpha(((Number) controlsAlpha.getValue()).floatValue());
                return Unit.INSTANCE;
            };
            composer.updateRememberedValue(layerBlock);
            rememberedAlphaLayer = layerBlock;
        }
        Modifier actionsMod = GraphicsLayerModifierKt.graphicsLayer(
            ComposeLayout.paddingHVDefault(Modifier.Companion, ComposeUnits.dp(6.0F), 0.0F, 2),
            (Function1) rememberedAlphaLayer
        );
        MeasurePolicy actionsPolicy = RowKt.rowMeasurePolicy(
            ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)),
            Alignment.Companion.getCenterVertically(),
            composer,
            54
        );
        ComposeLayoutHelpers.beginLayoutNode(composer, actionsPolicy, actionsMod);

        boolean moveInvalid = (dirty & 3670016) == 1048576;
        Object rememberedMoveUp = composer.rememberedValue();
        if (moveInvalid || rememberedMoveUp == Composer.Companion.getEmpty()) {
            Function0 moveUp = () -> {
                onMoveDelta.invoke(-1);
                return Unit.INSTANCE;
            };
            composer.updateRememberedValue(moveUp);
            rememberedMoveUp = moveUp;
        }
        RouteEditorPickerPrimitives.renderIconButton(
            "arrow-up", "Move up", controlsVisible && canMoveUp, null, false, false, (Function0) rememberedMoveUp, composer, 54, 56
        );

        Object rememberedMoveDown = composer.rememberedValue();
        if (moveInvalid || rememberedMoveDown == Composer.Companion.getEmpty()) {
            Function0 moveDown = () -> {
                onMoveDelta.invoke(1);
                return Unit.INSTANCE;
            };
            composer.updateRememberedValue(moveDown);
            rememberedMoveDown = moveDown;
        }
        RouteEditorPickerPrimitives.renderIconButton(
            "arrow-down", "Move down", controlsVisible && canMoveDown, null, false, false, (Function0) rememberedMoveDown, composer, 54, 56
        );
        RouteEditorPickerPrimitives.renderIconButton(
            "trash-2", "Remove", controlsVisible, null, true, false, onRemove, composer, 24630 | (3670016 & (dirty >> 3)), 40
        );
        composer.endNode();
    }

    private static Unit recomposeEditableEntryRow(
        int displayNumber,
        String entryText,
        int maxEntryLength,
        boolean canMoveUp,
        boolean canMoveDown,
        Function1 onTextCommitted,
        Function1 onMoveDelta,
        Function0 onRemove,
        int changedFlags,
        Composer composer,
        int flags
    ) {
        renderEditableEntryRow(
            displayNumber,
            entryText,
            maxEntryLength,
            canMoveUp,
            canMoveDown,
            onTextCommitted,
            onMoveDelta,
            onRemove,
            composer,
            RecomposeScopeImplKt.updateChangedFlags(changedFlags | 1)
        );
        return Unit.INSTANCE;
    }

    public static void renderAddItemFooterRow(
        List<String> items,
        int maxEntries,
        int maxEntryLength,
        boolean autoFocusOnEmpty,
        Function1 onAddItem,
        Composer composer,
        int changedFlags
    ) {
        RouteEditorPickerFooterRow.renderAddItemFooterRow(
            items, maxEntries, maxEntryLength, autoFocusOnEmpty, onAddItem, composer, changedFlags
        );
    }

    public static final class FocusAtEndRef extends FunctionReferenceImpl implements Function0 {
        private final FocusRequester focusRequester;
        private final MutableState fieldState;

        public FocusAtEndRef(FocusRequester focusRequester, MutableState fieldState) {
            super(
                0,
                Kotlin.class,
                "focusAtEnd",
                "EntryRow$focusAtEnd(Landroidx/compose/ui/focus/FocusRequester;Landroidx/compose/runtime/MutableState;)V",
                0
            );
            this.focusRequester = focusRequester;
            this.fieldState = fieldState;
        }

        @Override
        public Object invoke() {
            TextFieldValue current = (TextFieldValue) this.fieldState.getValue();
            this.fieldState.setValue(
                ComposeTextUnitReflectBridge.TextFieldValue_copy_3r_uNRQ$default(
                    current, null, TextRangeKt.TextRange(current.getText().length()), null, 5, null
                )
            );
            ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(this.focusRequester, 0, 1, null);
            return Unit.INSTANCE;
        }
    }
}
