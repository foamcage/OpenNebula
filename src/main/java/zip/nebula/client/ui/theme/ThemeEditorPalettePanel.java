package zip.nebula.client.ui.theme;

import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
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
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeEditorView.PaletteField;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.ui.widget.input.ColorPickerWidget;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

final class ThemeEditorPalettePanel {
    private ThemeEditorPalettePanel() {
    }

    static int dirtyThemeBit(Composer composer, CustomTheme theme, int changed) {
        boolean isChanged = (changed & 8) == 0 ? composer.changed(theme) : composer.changedInstance(theme);
        return isChanged ? 4 : 2;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderPaletteEditor(
            CustomTheme customTheme,
            boolean isDarkPalette,
            Function1 onModeSelected,
            Function2 onFieldEdited,
            Modifier modifier,
            Composer composer,
            int changed,
            int defaultFlags
    ) {
        composer = composer.startRestartGroup(188893803);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | dirtyThemeBit(composer, customTheme, changed);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(isDarkPalette) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changedInstance(onModeSelected) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            dirty |= composer.changedInstance(onFieldEdited) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            dirty |= 24576;
        } else if ((changed & 24576) == 0) {
            dirty |= composer.changed(modifier) ? 16384 : 8192;
        }
        if (composer.shouldExecute((dirty & 9363) != 9362, dirty & 1)) {
            if ((defaultFlags & 16) != 0) {
                modifier = Modifier.Companion;
            }
            ThemePalette palette = isDarkPalette ? customTheme.getDark() : customTheme.getLight();
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer, 0, 1);
            Modifier cardMod = ComposeGraphics.border(
                    ComposeGraphics.background(modifier, ThemeColors.INSTANCE.surface(composer, 6), ThemeEditorView.CORNER_SHAPE),
                    ComposeUnits.dp(1.0F),
                    ThemeColors.INSTANCE.divider(composer, 6),
                    ThemeEditorView.CORNER_SHAPE
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, cardMod);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            Modifier scrollMod = ComposeLayout.paddingAll(
                    ComposeLayout.verticalScroll(
                            ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                            scrollState,
                            false,
                            null,
                            false,
                            14
                    ),
                    ComposeUnits.dp(20.0F)
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                    Alignment.Companion.getStart(),
                    composer,
                    6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, scrollMod);
            renderModeSelectorRow(isDarkPalette, onModeSelected, dirty, composer);
            composer.startReplaceGroup(1386364484);
            Map<String, List<PaletteField>> grouped = groupPaletteFields(ThemeEditorView.items);
            for (Entry<String, List<PaletteField>> entry : grouped.entrySet()) {
                List<PaletteField> groupFields = entry.getValue();
                NebulaUiPrimitives.renderSection(
                        entry.getKey(),
                        ComposeLayout.paddingLTRB(
                                Modifier.Companion,
                                ComposeUnits.dp(4.0F),
                                ComposeUnits.dp(12.0F),
                                0.0F,
                                ComposeUnits.dp(2.0F),
                                4
                        ),
                        composer,
                        48,
                        0
                );
                NebulaUiPrimitives.renderSectionExtra(
                        null,
                        ComposableLambdaKt.rememberComposableLambda(
                                1321162921,
                                true,
                                (Function3) (columnScope, innerComposer, innerChanged) -> composeFieldGroup(
                                        groupFields,
                                        isDarkPalette,
                                        palette,
                                        onFieldEdited,
                                        (ColumnScope) columnScope,
                                        (Composer) innerComposer,
                                        ((Number) innerChanged).intValue()
                                ),
                                composer,
                                54
                        ),
                        composer,
                        48,
                        1
                );
            }
            composer.endReplaceGroup();
            composer.endNode();
            ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, 0.0F, composer, 6, 30);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            Modifier capturedMod = modifier;
            scope.updateScope((Function2) (c, n) -> {
                renderPaletteEditor(
                        customTheme,
                        isDarkPalette,
                        onModeSelected,
                        onFieldEdited,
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
    private static void renderModeSelectorRow(
            boolean isDarkPalette,
            Function1 onModeSelected,
            int dirty,
            Composer composer
    ) {
        MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                Alignment.Companion.getTop(),
                composer,
                6
        );
        ComposeLayoutHelpers.beginLayoutNode(
                composer,
                rowPolicy,
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1)
        );
        RowScope rowScope = RowScopeInstance.INSTANCE;
        boolean callbackChanged = (dirty & 896) == 256;
        Object darkClick = composer.rememberedValue();
        if (callbackChanged || darkClick == Composer.Companion.getEmpty()) {
            Function0 action = () -> {
                onModeSelected.invoke(true);
                return Unit.INSTANCE;
            };
            composer.updateRememberedValue(action);
            darkClick = action;
        }
        renderModeTab(
                "Dark palette",
                isDarkPalette,
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                (Function0) darkClick,
                composer,
                6 | 112 & dirty
        );
        Object lightClick = composer.rememberedValue();
        if (callbackChanged || lightClick == Composer.Companion.getEmpty()) {
            Function0 action = () -> {
                onModeSelected.invoke(false);
                return Unit.INSTANCE;
            };
            composer.updateRememberedValue(action);
            lightClick = action;
        }
        renderModeTab(
                "Light palette",
                !isDarkPalette,
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                (Function0) lightClick,
                composer,
                6
        );
        composer.endNode();
    }

    private static Map<String, List<PaletteField>> groupPaletteFields(List<?> fields) {
        Map<String, List<PaletteField>> grouped = new LinkedHashMap<>();
        for (Object item : fields) {
            PaletteField field = (PaletteField) item;
            grouped.computeIfAbsent(field.getGroup(), k -> new ArrayList<>()).add(field);
        }
        return grouped;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeFieldGroup(
            List<PaletteField> fields,
            boolean isDarkPalette,
            ThemePalette palette,
            Function2 onFieldEdited,
            ColumnScope columnScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            int index = 0;
            for (PaletteField field : fields) {
                int currentIdx = index++;
                if (currentIdx < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                composer.startMovableGroup(-2013427799, composer.joinKey(isDarkPalette, field.getName()));
                if (currentIdx > 0) {
                    composer.startReplaceGroup(-2013425854);
                    NebulaUiPrimitives.renderSectionAlt(ComposeUnits.dp(14.0F), ComposeUnits.dp(14.0F), composer, 54, 0);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(2008355057);
                    composer.endReplaceGroup();
                }
                long colorVal = KotlinReflectBridge.unboxLong(field.getRead().invoke(palette));
                boolean invalid = composer.changed(onFieldEdited) | composer.changed(field);
                Object onColorChange = ComposeStateUtils.remember(
                        composer,
                        invalid,
                        () -> (Function1) (number -> {
                            onFieldEdited.invoke(field, KotlinReflectBridge.unboxLong(number));
                            return Unit.INSTANCE;
                        })
                );
                renderColorFieldRow(field.getName(), colorVal, (Function1) onColorChange, composer, 0);
                composer.endMovableGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderModeTab(
            String title,
            boolean selected,
            Modifier modifier,
            Function0 onClick,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(-315402325);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(title) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(selected) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changed(modifier) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            dirty |= composer.changedInstance(onClick) ? 2048 : 1024;
        }
        if (composer.shouldExecute((dirty & 1171) != 1170, dirty & 1)) {
            Object rememberedSource = composer.rememberedValue();
            if (rememberedSource == Composer.Companion.getEmpty()) {
                rememberedSource = InteractionSourceKt.MutableInteractionSource();
                composer.updateRememberedValue(rememberedSource);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedSource;
            State<Boolean> hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 6);
            boolean hovered = Boolean.TRUE.equals(hoveredState.getValue());
            long targetBg = resolveTabBackgroundColor(selected, hovered, composer);
            State<?> bgState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    targetBg,
                    null,
                    null,
                    null,
                    composer,
                    0,
                    14
            );
            long targetBorder = resolveTabBorderColor(selected, composer);
            State<?> borderState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    targetBorder,
                    null,
                    null,
                    null,
                    composer,
                    0,
                    14
            );
            long targetText = resolveTabTextColor(selected, hovered, composer);
            State<?> textState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    targetText,
                    null,
                    null,
                    null,
                    composer,
                    0,
                    14
            );
            Modifier tabMod = ComposeGraphics.backgroundDefault(
                    ClipKt.clip(
                            ComposeLayout.height(modifier, NebulaUiPrimitives.getFACTOR()),
                            NebulaUiPrimitives.getCORNER_SHAPE()
                    ),
                    unboxAnimatedColor(bgState),
                    null,
                    2
            );
            Modifier interactiveMod = ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.clickable(
                            ComposeGraphics.border(
                                    tabMod,
                                    ComposeUnits.dp(1.0F),
                                    unboxAnimatedColor(borderState),
                                    NebulaUiPrimitives.getCORNER_SHAPE()
                            ),
                            interactionSource,
                            null,
                            false,
                            null,
                            null,
                            onClick,
                            28
                    ),
                    PointerIcon.Companion.getHand(),
                    false,
                    2
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, interactiveMod);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    title,
                    null,
                    unboxAnimatedColor(textState),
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
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    composer,
                    24576 | 14 & dirty,
                    0,
                    131050
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderModeTab(
                        title,
                        selected,
                        modifier,
                        onClick,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    private static long resolveTabBackgroundColor(boolean selected, boolean hovered, Composer composer) {
        if (selected) {
            composer.startReplaceGroup(1841053885);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer, 6), 0.1F);
            composer.endReplaceGroup();
            return color;
        }
        if (hovered) {
            composer.startReplaceGroup(1841055870);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.08F);
            composer.endReplaceGroup();
            return color;
        }
        composer.startReplaceGroup(1841057790);
        long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.05F);
        composer.endReplaceGroup();
        return color;
    }

    @Composable
    private static long resolveTabBorderColor(boolean selected, Composer composer) {
        if (selected) {
            composer.startReplaceGroup(1841061885);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer, 6), 0.4F);
            composer.endReplaceGroup();
            return color;
        }
        composer.startReplaceGroup(1841063026);
        long color = ThemeColors.INSTANCE.divider(composer, 6);
        composer.endReplaceGroup();
        return color;
    }

    @Composable
    private static long resolveTabTextColor(boolean selected, boolean hovered, Composer composer) {
        if (selected) {
            composer.startReplaceGroup(1841066456);
            long color = ThemeColors.INSTANCE.primary(composer, 6);
            composer.endReplaceGroup();
            return color;
        }
        if (hovered) {
            composer.startReplaceGroup(1841068022);
            long color = ThemeColors.INSTANCE.onBackground(composer, 6);
            composer.endReplaceGroup();
            return color;
        }
        composer.startReplaceGroup(1841069432);
        long color = ThemeColors.INSTANCE.onSurface(composer, 6);
        composer.endReplaceGroup();
        return color;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderColorFieldRow(
            String label,
            long colorVal,
            Function1 onColorChanged,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(633797837);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(label) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(colorVal) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changedInstance(onColorChanged) ? 256 : 128;
        }
        if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            Object rememberedOpen = composer.rememberedValue();
            if (rememberedOpen == Composer.Companion.getEmpty()) {
                rememberedOpen = ComposeStateUtils.mutableStateOf(false);
                composer.updateRememberedValue(rememberedOpen);
            }
            MutableState popupOpenState = (MutableState) rememberedOpen;
            boolean colorChanged = (dirty & 112) == 32;
            Object rememberedHex = composer.rememberedValue();
            if (colorChanged || rememberedHex == Composer.Companion.getEmpty()) {
                rememberedHex = ComposeStateUtils.mutableStateOf(ThemeEditorPaletteFields.formatColorHex(colorVal));
                composer.updateRememberedValue(rememberedHex);
            }
            MutableState hexTextState = (MutableState) rememberedHex;
            MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                    composer,
                    InteractionSourceKt::MutableInteractionSource
            );
            State<Boolean> hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 6);
            boolean popupOpen = Boolean.TRUE.equals(popupOpenState.getValue());
            long borderTarget = resolveSwatchBorderColor(popupOpen, Boolean.TRUE.equals(hoveredState.getValue()), composer);
            State<?> borderState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    borderTarget,
                    null,
                    null,
                    null,
                    composer,
                    0,
                    14
            );
            Modifier rowMod = ComposeLayout.paddingHVDefault(
                    ComposeLayout.height(
                            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                            ComposeUnits.dp(48.0F)
                    ),
                    ComposeUnits.dp(14.0F),
                    0.0F,
                    2
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                    Alignment.Companion.getCenterVertically(),
                    composer,
                    54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    label,
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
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
                    0,
                    0,
                    null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer,
                    24576 | 14 & dirty,
                    0,
                    131048
            );
            renderColorSwatchBox(colorVal, onColorChanged, popupOpenState, interactionSource, borderState, composer);
            String currentHex = (String) hexTextState.getValue();
            boolean hasInvalidHex = ThemeEditorPaletteFields.parseColorHex(currentHex) == null;
            boolean callbackDirty = composer.changed(hexTextState) | (dirty & 896) == 256;
            Object onHexInput = composer.rememberedValue();
            if (callbackDirty || onHexInput == Composer.Companion.getEmpty()) {
                Function1 cb = str -> {
                    String clipped = StringsKt.take((String) str, 9);
                    hexTextState.setValue(clipped);
                    Long parsed = ThemeEditorPaletteFields.parseColorHex(clipped);
                    if (parsed != null) {
                        onColorChanged.invoke(parsed);
                    }
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cb);
                onHexInput = cb;
            }
            NebulaUiPrimitives.renderSection(
                    currentHex,
                    (Function1) onHexInput,
                    ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(112.0F)),
                    null,
                    null,
                    false,
                    hasInvalidHex,
                    NebulaTypography.INSTANCE.getMONO_STYLE(),
                    0,
                    null,
                    null,
                    null,
                    null,
                    null,
                    composer,
                    384,
                    0,
                    16184
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderColorFieldRow(
                        label,
                        colorVal,
                        onColorChanged,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderColorSwatchBox(
            long colorVal,
            Function1 onColorChanged,
            MutableState popupOpenState,
            MutableInteractionSource interactionSource,
            State<?> borderState,
            Composer composer
    ) {
        Modifier swatchBase = ComposeGraphics.border(
                ComposeGraphics.backgroundDefault(
                        ClipKt.clip(
                                ComposeLayout.size(Modifier.Companion, NebulaUiPrimitives.getFACTOR()),
                                NebulaUiPrimitives.getCORNER_SHAPE()
                        ),
                        ThemePaletteFactory.toComposeColor(colorVal),
                        null,
                        2
                ),
                ComposeUnits.dp(1.0F),
                unboxAnimatedColor(borderState),
                NebulaUiPrimitives.getCORNER_SHAPE()
        );
        Object onTogglePopup = composer.rememberedValue();
        if (onTogglePopup == Composer.Companion.getEmpty()) {
            Function0 action = () -> {
                popupOpenState.setValue(!Boolean.TRUE.equals(popupOpenState.getValue()));
                return Unit.INSTANCE;
            };
            composer.updateRememberedValue(action);
            onTogglePopup = action;
        }
        Modifier clickableSwatch = ComposeInteraction.pointerHoverIcon(
                ComposeInteraction.clickable(swatchBase, interactionSource, null, false, null, null, (Function0) onTogglePopup, 28),
                PointerIcon.Companion.getHand(),
                false,
                2
        );
        MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
        ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, clickableSwatch);
        if (Boolean.TRUE.equals(popupOpenState.getValue())) {
            composer.startReplaceGroup(857519660);
            Object onDismiss = composer.rememberedValue();
            if (onDismiss == Composer.Companion.getEmpty()) {
                Function0 action = () -> {
                    popupOpenState.setValue(false);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(action);
                onDismiss = action;
            }
            ComposeUiReflectBridge.Popup_skikoKt_Popup_K5zGePQ(
                    Alignment.Companion.getTopEnd(),
                    0L,
                    (Function0) onDismiss,
                    null,
                    ComposableLambdaKt.rememberComposableLambda(
                            986320203,
                            true,
                            (Function2) (innerComposer, innerChanged) -> composeColorPickerPopup(
                                    colorVal,
                                    onColorChanged,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    24966,
                    10
            );
            composer.endReplaceGroup();
        } else {
            composer.startReplaceGroup(857753183);
            composer.endReplaceGroup();
        }
        composer.endNode();
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeColorPickerPopup(
            long colorVal,
            Function1 onColorChanged,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            Color awtColor = ThemeEditorPaletteFields.toAwtColor(colorVal);
            boolean callbackChanged = composer.changed(onColorChanged);
            Object rememberedCallback = ComposeStateUtils.remember(
                    composer,
                    callbackChanged,
                    () -> (Function1) (color -> {
                        onColorChanged.invoke(ThemeEditorPaletteFields.fromAwtColor((Color) color));
                        return Unit.INSTANCE;
                    })
            );
            ColorPickerWidget.renderSection(awtColor, (Function1) rememberedCallback, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    private static long resolveSwatchBorderColor(boolean popupOpen, boolean hovered, Composer composer) {
        if (popupOpen) {
            composer.startReplaceGroup(-805620582);
            long color = ThemeColors.INSTANCE.primary(composer, 6);
            composer.endReplaceGroup();
            return color;
        }
        if (hovered) {
            composer.startReplaceGroup(-805618369);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer, 6), 0.4F);
            composer.endReplaceGroup();
            return color;
        }
        composer.startReplaceGroup(-805616748);
        long color = ThemeColors.INSTANCE.divider(composer, 6);
        composer.endReplaceGroup();
        return color;
    }

    private static long unboxAnimatedColor(State<?> colorState) {
        return ComposeGraphics.colorUnbox((androidx.compose.ui.graphics.Color) colorState.getValue());
    }
}
