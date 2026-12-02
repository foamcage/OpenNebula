package zip.nebula.client.ui.theme;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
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
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.input.NebulaDropdownMenu;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class ThemeEditorHeaderUi {
    private ThemeEditorHeaderUi() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderHeaderSection(
            CustomTheme customTheme,
            Function1 onThemeEdited,
            Function0 onNew,
            Function1 onLoadSelected,
            Function0 onSave,
            Function0 onBack,
            String statusText,
            boolean isError,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(1237278410);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | ThemeEditorPalettePanel.dirtyThemeBit(composer, customTheme, changed);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changedInstance(onThemeEdited) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changedInstance(onNew) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            dirty |= composer.changedInstance(onLoadSelected) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            dirty |= composer.changedInstance(onSave) ? 16384 : 8192;
        }
        if ((changed & 196608) == 0) {
            dirty |= composer.changedInstance(onBack) ? 131072 : 65536;
        }
        if ((changed & 1572864) == 0) {
            dirty |= composer.changed(statusText) ? 1048576 : 524288;
        }
        if ((changed & 12582912) == 0) {
            dirty |= composer.changed(isError) ? 8388608 : 4194304;
        }
        if (composer.shouldExecute((dirty & 4793491) != 4793490, dirty & 1)) {
            renderHeaderTitleAndButtons(onNew, onLoadSelected, onSave, onBack, dirty, composer);
            renderHeaderNameAndStatus(customTheme, onThemeEdited, statusText, isError, dirty, composer);
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderHeaderSection(
                        customTheme,
                        onThemeEdited,
                        onNew,
                        onLoadSelected,
                        onSave,
                        onBack,
                        statusText,
                        isError,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderHeaderTitleAndButtons(
            Function0 onNew,
            Function1 onLoadSelected,
            Function0 onSave,
            Function0 onBack,
            int dirty,
            Composer composer
    ) {
        MeasurePolicy topRowPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getStart(),
                Alignment.Companion.getCenterVertically(),
                composer,
                48
        );
        ComposeLayoutHelpers.beginLayoutNode(
                composer,
                topRowPolicy,
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1)
        );
        RowScope rowScope = RowScopeInstance.INSTANCE;
        MeasurePolicy titleColPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)),
                Alignment.Companion.getStart(),
                composer,
                6
        );
        ComposeLayoutHelpers.beginLayoutNode(
                composer,
                titleColPolicy,
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2)
        );
        ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Theme Editor",
                null,
                ThemeColors.INSTANCE.onBackground(composer, 6),
                null,
                TextUnitKt.getSp(22),
                null,
                null,
                null,
                0L,
                null,
                null,
                TextUnitKt.getSp(28),
                0,
                false,
                0,
                0,
                null,
                NebulaTypography.INSTANCE.getTITLE_STYLE(),
                composer,
                24582,
                48,
                129002
        );
        ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Edit colors and watch the preview update",
                null,
                ThemeColors.INSTANCE.onSurface(composer, 6),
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
                24582,
                0,
                131050
        );
        composer.endNode();
        MeasurePolicy buttonsRowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                Alignment.Companion.getCenterVertically(),
                composer,
                54
        );
        ComposeLayoutHelpers.beginLayoutNode(composer, buttonsRowPolicy, Modifier.Companion);
        renderLoadThemeDropdown(onLoadSelected, composer, 14 & dirty >> 9);
        NebulaUiPrimitives.renderSection("New", onNew, null, null, null, false, composer, 6 | 112 & dirty >> 3, 60);
        NebulaUiPrimitives.renderSection(
                "Save",
                onSave,
                null,
                null,
                ButtonStyleVariant.Primary,
                false,
                composer,
                24582 | 112 & dirty >> 9,
                44
        );
        NebulaUiPrimitives.renderSection(
                "Back",
                onBack,
                null,
                null,
                ButtonStyleVariant.Ghost,
                false,
                composer,
                24582 | 112 & dirty >> 12,
                44
        );
        composer.endNode();
        composer.endNode();
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderHeaderNameAndStatus(
            CustomTheme customTheme,
            Function1 onThemeEdited,
            String statusText,
            boolean isError,
            int dirty,
            Composer composer
    ) {
        MeasurePolicy bottomRowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(16.0F)),
                Alignment.Companion.getBottom(),
                composer,
                54
        );
        ComposeLayoutHelpers.beginLayoutNode(
                composer,
                bottomRowPolicy,
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1)
        );
        MeasurePolicy nameColPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)),
                Alignment.Companion.getStart(),
                composer,
                6
        );
        ComposeLayoutHelpers.beginLayoutNode(
                composer,
                nameColPolicy,
                ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(510.0F))
        );
        ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Theme name",
                null,
                ThemeColors.INSTANCE.onSurface(composer, 6),
                null,
                TextUnitKt.getSp(12),
                null,
                null,
                null,
                0L,
                null,
                null,
                TextUnitKt.getSp(15),
                0,
                false,
                0,
                0,
                null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer,
                24582,
                48,
                129002
        );
        boolean nameInvalid = (dirty & 112) == 32
                | ((dirty & 14) == 4 || (dirty & 8) != 0 && composer.changedInstance(customTheme));
        Object onNameChange = ComposeStateUtils.remember(
                composer,
                nameInvalid,
                () -> (Function1) (str -> {
                    onThemeEdited.invoke(
                            CustomTheme.copyWithDefaults(customTheme, StringsKt.take((String) str, 48), null, null, 0, 14, null)
                    );
                    return Unit.INSTANCE;
                })
        );
        NebulaUiPrimitives.renderSection(
                customTheme.getName(),
                (Function1) onNameChange,
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                null,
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
                384,
                0,
                16376
        );
        composer.endNode();
        if (statusText != null) {
            composer.startReplaceGroup(114414351);
            long statusColor;
            if (isError) {
                composer.startReplaceGroup(1666263189);
                statusColor = ThemeColors.INSTANCE.error(composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1666263964);
                statusColor = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    statusText,
                    ComposeLayout.paddingLTRB(Modifier.Companion, 0.0F, 0.0F, 0.0F, ComposeUnits.dp(6.0F), 7),
                    statusColor,
                    null,
                    TextUnitKt.getSp(12),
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
                    24624 | 14 & dirty >> 18,
                    0,
                    131048
            );
            composer.endReplaceGroup();
        } else {
            composer.startReplaceGroup(114704883);
            composer.endReplaceGroup();
        }
        composer.endNode();
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderLoadThemeDropdown(Function1 onLoadSelected, Composer composer, int changed) {
        composer = composer.startRestartGroup(1489967091);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changedInstance(onLoadSelected) ? 4 : 2);
        }
        if (composer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            Object rememberedOpen = composer.rememberedValue();
            if (rememberedOpen == Composer.Companion.getEmpty()) {
                rememberedOpen = ComposeStateUtils.mutableStateOf(false);
                composer.updateRememberedValue(rememberedOpen);
            }
            MutableState expandedState = (MutableState) rememberedOpen;
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, Modifier.Companion);
            Object onOpenMenu = composer.rememberedValue();
            if (onOpenMenu == Composer.Companion.getEmpty()) {
                Function0 action = () -> {
                    expandedState.setValue(true);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(action);
                onOpenMenu = action;
            }
            NebulaUiPrimitives.renderSection("Load Theme", (Function0) onOpenMenu, null, null, null, false, composer, 54, 60);
            boolean expanded = Boolean.TRUE.equals(expandedState.getValue());
            long xBits = (long) Float.floatToRawIntBits(ComposeUnits.dp(0.0F));
            long yBits = (long) Float.floatToRawIntBits(ComposeUnits.dp(4.0F));
            long dpOffset = ComposeTextUnitReflectBridge.DpOffset_constructor_impl(xBits << 32 | yBits & 0xFFFFFFFFL);
            Object onDismissMenu = composer.rememberedValue();
            if (onDismissMenu == Composer.Companion.getEmpty()) {
                Function0 action = () -> {
                    expandedState.setValue(false);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(action);
                onDismissMenu = action;
            }
            NebulaDropdownMenu.renderSection(
                    expanded,
                    (Function0) onDismissMenu,
                    ComposeUnits.dp(160.0F),
                    0.0F,
                    dpOffset,
                    null,
                    null,
                    ComposableLambdaKt.rememberComposableLambda(
                            -954011718,
                            true,
                            (Function3) (columnScope, innerComposer, innerChanged) -> composeLoadDropdownItems(
                                    expandedState,
                                    onLoadSelected,
                                    (ColumnScope) columnScope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    12607920,
                    104
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderLoadThemeDropdown(onLoadSelected, (Composer) c, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeLoadDropdownItems(
            MutableState expandedState,
            Function1 onLoadSelected,
            ColumnScope columnScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            if (CustomThemeRepository.INSTANCE.getItems().isEmpty()) {
                composer.startReplaceGroup(-1164428607);
                Object onClose = ComposeStateUtils.remember(
                        composer,
                        () -> (Function0) (() -> {
                            expandedState.setValue(false);
                            return Unit.INSTANCE;
                        })
                );
                NebulaDropdownMenu.renderSection(
                        (Function0) onClose,
                        null,
                        false,
                        null,
                        ThemeEditorView.EmptyThemePlaceholder.INSTANCE.getComposableLambda(),
                        composer,
                        24582,
                        14
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1164187985);
                for (Object item : CustomThemeRepository.INSTANCE.getItems()) {
                    CustomTheme theme = (CustomTheme) item;
                    boolean invalid = composer.changed(onLoadSelected) | composer.changedInstance(theme);
                    Object onSelect = ComposeStateUtils.remember(
                            composer,
                            invalid,
                            () -> (Function0) (() -> {
                                onLoadSelected.invoke(theme);
                                expandedState.setValue(false);
                                return Unit.INSTANCE;
                            })
                    );
                    NebulaDropdownMenu.renderSection(
                            (Function0) onSelect,
                            null,
                            false,
                            null,
                            ComposableLambdaKt.rememberComposableLambda(
                                    1565782970,
                                    true,
                                    (Function3) (rowScope, innerComposer, innerChanged) -> composeThemeMenuRow(
                                            theme,
                                            (RowScope) rowScope,
                                            (Composer) innerComposer,
                                            ((Number) innerChanged).intValue()
                                    ),
                                    composer,
                                    54
                            ),
                            composer,
                            24576,
                            14
                    );
                }
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeThemeMenuRow(
            CustomTheme theme,
            RowScope rowScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    theme.getName(),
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
                    0,
                    0,
                    null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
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
