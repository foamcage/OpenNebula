package zip.nebula.client.ui.screen.mainmenu;

import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import zip.nebula.client.command.CommandKeybind;
import zip.nebula.client.config.CommandBindsManager;
import zip.nebula.client.config.setting.ConflictInfo;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindContext;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.core.CommandBindsEditorUi;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.input.KeybindCaptureWidget;
import zip.nebula.client.ui.widget.input.KeybindConflictBanner;
import zip.nebula.client.ui.widget.input.NebulaDropdownMenu;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class CommandBindRowUi {
    private CommandBindRowUi() {
    }

    private static int dirtyObjectBit(
            Composer composer,
            Object value,
            int changed,
            int instanceMask,
            int changedBit,
            int unchangedBit
    ) {
        boolean isChanged = (changed & instanceMask) == 0
                ? composer.changed(value)
                : composer.changedInstance(value);
        return isChanged ? changedBit : unchangedBit;
    }

    private static boolean isTrue(State state) {
        return Boolean.TRUE.equals(state.getValue());
    }

    private static long unboxColor(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderCommandBindRow(
            int entryIndex,
            CommandKeybind commandKeybind,
            List allEntries,
            Function1 onKeybindChange,
            Function1 onCommandChange,
            Function1 onModeChange,
            Function0 onDelete,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(-2009577042);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(entryIndex) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= dirtyObjectBit(composer, commandKeybind, changed, 64, 32, 16);
        }
        if ((changed & 384) == 0) {
            dirty |= dirtyObjectBit(composer, allEntries, changed, 512, 256, 128);
        }
        if ((changed & 3072) == 0) {
            dirty |= composer.changedInstance(onKeybindChange) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            dirty |= composer.changedInstance(onCommandChange) ? 16384 : 8192;
        }
        if ((changed & 196608) == 0) {
            dirty |= composer.changedInstance(onModeChange) ? 131072 : 65536;
        }
        if ((changed & 1572864) == 0) {
            dirty |= composer.changedInstance(onDelete) ? 1048576 : 524288;
        }
        if (composer.shouldExecute((dirty & 599187) != 599186, dirty & 1)) {
            Object rememberedSource = composer.rememberedValue();
            if (rememberedSource == Composer.Companion.getEmpty()) {
                rememberedSource = InteractionSourceKt.MutableInteractionSource();
                composer.updateRememberedValue(rememberedSource);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedSource;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 6);
            boolean conflictInvalid = (dirty & 14) == 4
                    | ((dirty & 896) == 256 || (dirty & 512) != 0 && composer.changed(allEntries));
            Object rememberedConflict = composer.rememberedValue();
            if (conflictInvalid || rememberedConflict == Composer.Companion.getEmpty()) {
                rememberedConflict = CommandBindsManager.INSTANCE.resolveCount(entryIndex, commandKeybind.getEntry());
                composer.updateRememberedValue(rememberedConflict);
            }
            ConflictInfo conflictInfo = (ConflictInfo) rememberedConflict;
            long hoverBgTarget;
            if (isTrue(hoveredState)) {
                composer.startReplaceGroup(1531769441);
                hoverBgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.04F);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1531770425);
                composer.endReplaceGroup();
                hoverBgTarget = ComposeGraphics.colorTransparent();
            }
            State animatedBg = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    hoverBgTarget,
                    null,
                    null,
                    null,
                    composer,
                    0,
                    14
            );
            Modifier outerMod = ComposeInteraction.hoverable(
                    ComposeGraphics.backgroundDefault(
                            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                            unboxColor(animatedBg),
                            null,
                            2
                    ),
                    interactionSource,
                    false,
                    2
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(),
                    Alignment.Companion.getStart(),
                    composer,
                    0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, outerMod);
            Modifier rowMod = ComposeLayout.paddingHV(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeUnits.dp(16.0F),
                    ComposeUnits.dp(12.0F)
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                    Alignment.Companion.getCenterVertically(),
                    composer,
                    54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            KeybindCaptureWidget.renderSection(
                    commandKeybind.getEntry(),
                    onKeybindChange,
                    null,
                    conflictInfo,
                    null,
                    null,
                    composer,
                    Keybind.STABILITY_FLAGS | 112 & dirty >> 6 | ConflictInfo.COMPOSE_STABILITY << 9,
                    52
            );
            renderCommandInput(
                    commandKeybind.getCommand(),
                    onCommandChange,
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    composer,
                    112 & dirty >> 9,
                    0
            );
            renderModeDropdown(commandKeybind.getMode(), onModeChange, composer, 112 & dirty >> 12);
            NebulaUiPrimitives.renderSectionAlt(
                    "trash-2",
                    "Delete bind",
                    onDelete,
                    null,
                    false,
                    true,
                    false,
                    0.0F,
                    0.0F,
                    composer,
                    196662 | 896 & dirty >> 12,
                    472
            );
            composer.endNode();
            if (conflictInfo == null) {
                composer.startReplaceGroup(-415503197);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-415503196);
                KeybindConflictBanner.renderConflictBanner(
                        conflictInfo,
                        ComposeUnits.dp(16.0F),
                        composer,
                        48 | ConflictInfo.COMPOSE_STABILITY,
                        0
                );
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderCommandBindRow(
                        entryIndex,
                        commandKeybind,
                        allEntries,
                        onKeybindChange,
                        onCommandChange,
                        onModeChange,
                        onDelete,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderCommandInput(
            String commandText,
            Function1 onCommandChange,
            Modifier modifier,
            Composer composer,
            int changed,
            int defaultFlags
    ) {
        composer = composer.startRestartGroup(-882995209);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(commandText) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changedInstance(onCommandChange) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            dirty |= 384;
        } else if ((changed & 384) == 0) {
            dirty |= composer.changed(modifier) ? 256 : 128;
        }
        if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            boolean textChanged = (dirty & 14) == 4;
            MutableState textState = (MutableState) ComposeStateUtils.remember(
                    composer,
                    textChanged,
                    () -> ComposeStateUtils.mutableStateOf(commandText)
            );
            String currentValue = (String) textState.getValue();
            boolean cbInvalid = composer.changed(textState) | (dirty & 112) == 32;
            Object onValueChange = ComposeStateUtils.remember(
                    composer,
                    cbInvalid,
                    () -> (Function1) (str -> {
                        String clipped = StringsKt.take((String) str, 256);
                        textState.setValue(clipped);
                        onCommandChange.invoke(clipped);
                        return Unit.INSTANCE;
                    })
            );
            NebulaUiPrimitives.renderSection(
                    currentValue,
                    (Function1) onValueChange,
                    modifier,
                    "/command",
                    null,
                    false,
                    false,
                    null,
                    0,
                    null,
                    null,
                    null,
                    null,
                    null,
                    composer,
                    3072 | 896 & dirty,
                    0,
                    16368
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            Modifier capturedMod = modifier;
            scope.updateScope((Function2) (c, n) -> {
                renderCommandInput(
                        commandText,
                        onCommandChange,
                        capturedMod,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1),
                        defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderModeDropdown(
            KeybindContext selectedMode,
            Function1 onModeChange,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(-651055379);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(selectedMode.ordinal()) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changedInstance(onModeChange) ? 32 : 16;
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            Object rememberedOpen = composer.rememberedValue();
            if (rememberedOpen == Composer.Companion.getEmpty()) {
                rememberedOpen = ComposeStateUtils.mutableStateOf(false);
                composer.updateRememberedValue(rememberedOpen);
            }
            MutableState expandedState = (MutableState) rememberedOpen;
            MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                    composer,
                    InteractionSourceKt::MutableInteractionSource
            );
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 6);
            boolean expanded = isTrue(expandedState);
            long bgTarget;
            if (!expanded && !isTrue(hoveredState)) {
                composer.startReplaceGroup(1401019648);
                bgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.05F);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1401018239);
                bgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.1F);
                composer.endReplaceGroup();
            }
            State animatedBg = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    bgTarget,
                    null,
                    "ModeBg",
                    null,
                    composer,
                    384,
                    10
            );
            State chevronRotation = AnimateAsStateKt.animateFloatAsState(
                    expanded ? 180.0F : 0.0F,
                    null,
                    0.0F,
                    "ModeChevron",
                    null,
                    composer,
                    3072,
                    22
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(
                    composer,
                    boxPolicy,
                    ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(140.0F))
            );
            Object onToggle = composer.rememberedValue();
            if (onToggle == Composer.Companion.getEmpty()) {
                Function0 action = () -> {
                    expandedState.setValue(!isTrue(expandedState));
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(action);
                onToggle = action;
            }
            Modifier triggerMod = ComposeLayout.paddingHVDefault(
                    ComposeInteraction.clickable(
                            ComposeInteraction.pointerHoverIcon(
                                    ComposeGraphics.backgroundDefault(
                                            ClipKt.clip(
                                                    ComposeLayout.height(
                                                            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                                                            NebulaUiPrimitives.getFACTOR()
                                                    ),
                                                    NebulaUiPrimitives.getCORNER_SHAPE()
                                            ),
                                            unboxColor(animatedBg),
                                            null,
                                            2
                                    ),
                                    PointerIcon.Companion.getHand(),
                                    false,
                                    2
                            ),
                            interactionSource,
                            null,
                            false,
                            null,
                            null,
                            (Function0) onToggle,
                            28
                    ),
                    ComposeUnits.dp(10.0F),
                    0.0F,
                    2
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getSpaceBetween(),
                    Alignment.Companion.getCenterVertically(),
                    composer,
                    54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, triggerMod);
            Object displayObj = CommandBindsEditorUi.getLookupMap().get(selectedMode);
            String modeLabel = displayObj != null ? (String) displayObj : "Unknown";
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    modeLabel,
                    null,
                    ThemeColors.INSTANCE.onBackground(composer, 6),
                    null,
                    TextUnitKt.getSp(13),
                    null,
                    null,
                    null,
                    0L,
                    null,
                    null,
                    0L,
                    0,
                    false,
                    1,
                    0,
                    null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer,
                    24576,
                    24576,
                    114666
            );
            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(4.0F)), composer, 6);
            Painter chevron = ComposeImageResources.rememberIconPainter("chevron-down", composer, 6);
            boolean rotChanged = composer.changed(chevronRotation);
            Object rotBlock = composer.rememberedValue();
            if (rotChanged || rotBlock == Composer.Companion.getEmpty()) {
                Function1 cb = scope -> {
                    ((GraphicsLayerScope) scope).setRotationZ(KotlinReflectBridge.unboxFloat(chevronRotation.getValue()));
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cb);
                rotBlock = cb;
            }
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    chevron,
                    "Mode",
                    GraphicsLayerModifierKt.graphicsLayer(
                            ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(10.0F)),
                            (Function1) rotBlock
                    ),
                    ThemeColors.INSTANCE.onSurface(composer, 6),
                    composer,
                    48 | Painter.$stable,
                    0
            );
            composer.endNode();
            Object onDismiss = composer.rememberedValue();
            if (onDismiss == Composer.Companion.getEmpty()) {
                Function0 action = () -> {
                    expandedState.setValue(false);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(action);
                onDismiss = action;
            }
            NebulaDropdownMenu.renderSection(
                    expanded,
                    (Function0) onDismiss,
                    ComposeUnits.dp(140.0F),
                    0.0F,
                    0L,
                    null,
                    null,
                    ComposableLambdaKt.rememberComposableLambda(
                            -846365178,
                            true,
                            (Function3) (columnScope, innerComposer, innerChanged) -> composeModeMenuItems(
                                    selectedMode,
                                    onModeChange,
                                    expandedState,
                                    (ColumnScope) columnScope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    12583344,
                    120
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderModeDropdown(selectedMode, onModeChange, (Composer) c, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeModeMenuItems(
            KeybindContext selectedMode,
            Function1 onModeChange,
            MutableState expandedState,
            ColumnScope columnScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            for (Object item : KeybindContext.getEntries()) {
                KeybindContext candidate = (KeybindContext) item;
                boolean isSelected = candidate == selectedMode;
                PaddingValues itemPadding = ComposeUiReflectBridge.PaddingKt_PaddingValues_YgX7TsA(
                        ComposeUnits.dp(10.0F),
                        ComposeUnits.dp(6.0F)
                );
                boolean invalid = composer.changed(onModeChange) | composer.changed(candidate.ordinal());
                Object onSelect = ComposeStateUtils.remember(
                        composer,
                        invalid,
                        () -> (Function0) (() -> {
                            onModeChange.invoke(candidate);
                            expandedState.setValue(false);
                            return Unit.INSTANCE;
                        })
                );
                NebulaDropdownMenu.renderSection(
                        (Function0) onSelect,
                        null,
                        isSelected,
                        itemPadding,
                        ComposableLambdaKt.rememberComposableLambda(
                                -2015095703,
                                true,
                                (Function3) (rowScope, innerComposer, innerChanged) -> composeModeMenuRow(
                                        candidate,
                                        selectedMode,
                                        (RowScope) rowScope,
                                        (Composer) innerComposer,
                                        ((Number) innerChanged).intValue()
                                ),
                                composer,
                                54
                        ),
                        composer,
                        27648,
                        2
                );
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeModeMenuRow(
            KeybindContext candidate,
            KeybindContext selectedMode,
            RowScope rowScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            Object labelObj = CommandBindsEditorUi.getLookupMap().get(candidate);
            String label = labelObj != null ? (String) labelObj : candidate.name();
            long color;
            if (candidate == selectedMode) {
                composer.startReplaceGroup(523287062);
                color = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(523288052);
                color = ThemeColors.INSTANCE.onBackground(composer, 6);
                composer.endReplaceGroup();
            }
            TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    label,
                    null,
                    color,
                    null,
                    TextUnitKt.getSp(13),
                    null,
                    null,
                    null,
                    0L,
                    null,
                    null,
                    0L,
                    0,
                    false,
                    0,
                    0,
                    null,
                    bodyStyle,
                    composer,
                    24576,
                    0,
                    131050
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
