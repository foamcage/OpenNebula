package zip.nebula.client.ui.theme;

import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShape;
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
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;

public final class ThemeEditorView {
    public static final RoundedCornerShape CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F));
    public static final List items = ThemeEditorPaletteFields.buildPaletteFields();

    private ThemeEditorView() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(Function0 onBack, Composer composer, int changed) {
        composer = composer.startRestartGroup(-1217601271);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changedInstance(onBack) ? 4 : 2);
        }
        if (composer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            Object rememberedTheme = composer.rememberedValue();
            if (rememberedTheme == Composer.Companion.getEmpty()) {
                CustomTheme initial = CustomThemeRepository.INSTANCE.getState();
                if (initial == null) {
                    initial = (CustomTheme) CollectionsKt.firstOrNull(CustomThemeRepository.INSTANCE.getItems());
                }
                if (initial == null) {
                    initial = CustomTheme.Companion.invokeWithDefaults(CustomTheme.COMPANION, null, 1, null);
                }
                composer.updateRememberedValue(initial);
                rememberedTheme = initial;
            }
            CustomTheme seedTheme = (CustomTheme) rememberedTheme;
            MutableState themeState = (MutableState) ComposeStateUtils.remember(
                    composer,
                    () -> ComposeStateUtils.mutableStateOf(seedTheme)
            );
            MutableState darkModeState = (MutableState) ComposeStateUtils.remember(
                    composer,
                    () -> ComposeStateUtils.mutableStateOf(true)
            );
            MutableState statusMessageState = (MutableState) ComposeStateUtils.remember(
                    composer,
                    () -> ComposeStateUtils.mutableStateOf(null)
            );
            MutableState statusErrorState = (MutableState) ComposeStateUtils.remember(
                    composer,
                    () -> ComposeStateUtils.mutableStateOf(false)
            );
            NebulaTheme.provideTheme(
                    null,
                    null,
                    null,
                    ComposableLambdaKt.rememberComposableLambda(
                            -1449927027,
                            true,
                            (Function2) (innerComposer, innerChanged) -> composeEditorScreen(
                                    onBack,
                                    themeState,
                                    statusMessageState,
                                    statusErrorState,
                                    darkModeState,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    3072,
                    7
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderSection(onBack, (Composer) c, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeEditorScreen(
            Function0 onBack,
            MutableState themeState,
            MutableState statusMessageState,
            MutableState statusErrorState,
            MutableState darkModeState,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            MeasurePolicy rootBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(
                    composer,
                    rootBoxPolicy,
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1)
            );
            Modifier shellMod = ComposeLayout.sizeWH(
                    ComposeLayout.paddingAll(Modifier.Companion, ComposeUnits.dp(24.0F)),
                    ComposeUnits.dp(1500.0F),
                    ComposeUnits.dp(820.0F)
            );
            MeasurePolicy shellPolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)),
                    Alignment.Companion.getStart(),
                    composer,
                    6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, shellPolicy, shellMod);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            renderHeaderCard(onBack, themeState, statusMessageState, statusErrorState, composer);
            Modifier bodyRowMod = ComposeLayout.fillMaxWidth(
                    ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2),
                    0.0F,
                    1
            );
            MeasurePolicy bodyRowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)),
                    Alignment.Companion.getTop(),
                    composer,
                    6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, bodyRowPolicy, bodyRowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            CustomTheme currentTheme = (CustomTheme) themeState.getValue();
            boolean isDark = Boolean.TRUE.equals(darkModeState.getValue());
            Function1 onModeSelected = (Function1) ComposeStateUtils.remember(
                    composer,
                    () -> (Function1) (flag -> {
                        darkModeState.setValue((Boolean) flag);
                        return Unit.INSTANCE;
                    })
            );
            Function2 onFieldEdited = (Function2) ComposeStateUtils.remember(
                    composer,
                    () -> (Function2) ((field, number) -> {
                        applyPaletteFieldEdit(
                                darkModeState,
                                themeState,
                                (PaletteField) field,
                                KotlinReflectBridge.unboxLong(number)
                        );
                        return Unit.INSTANCE;
                    })
            );
            ThemeEditorPalettePanel.renderPaletteEditor(
                    currentTheme,
                    isDark,
                    onModeSelected,
                    onFieldEdited,
                    ComposeLayout.fillMaxHeight(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(510.0F)), 0.0F, 1),
                    composer,
                    28032 | CustomTheme.COMPOSE_STABILITY,
                    0
            );
            NebulaTheme.provideTheme(
                    isDark,
                    SeasonalThemePreset.Custom,
                    (CustomTheme) themeState.getValue(),
                    ComposableLambdaKt.rememberComposableLambda(
                            395325161,
                            true,
                            (Function2) (innerComposer, innerChanged) -> ThemeEditorPreviewPanel.composePreviewSlot(
                                    rowScope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    3120 | CustomTheme.COMPOSE_STABILITY << 6,
                    0
            );
            composer.endNode();
            composer.endNode();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderHeaderCard(
            Function0 onBack,
            MutableState themeState,
            MutableState statusMessageState,
            MutableState statusErrorState,
            Composer composer
    ) {
        Modifier headerCardMod = ComposeLayout.paddingHV(
                ComposeGraphics.border(
                        ComposeGraphics.background(
                                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                                ThemeColors.INSTANCE.background(composer, 6),
                                CORNER_SHAPE
                        ),
                        ComposeUnits.dp(1.0F),
                        ThemeColors.INSTANCE.divider(composer, 6),
                        CORNER_SHAPE
                ),
                ComposeUnits.dp(24.0F),
                ComposeUnits.dp(20.0F)
        );
        MeasurePolicy headerCardPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(16.0F)),
                Alignment.Companion.getStart(),
                composer,
                6
        );
        ComposeLayoutHelpers.beginLayoutNode(composer, headerCardPolicy, headerCardMod);
        CustomTheme currentTheme = (CustomTheme) themeState.getValue();
        Object onRenameTheme = composer.rememberedValue();
        if (onRenameTheme == Composer.Companion.getEmpty()) {
            Function1 cb = theme -> {
                themeState.setValue(theme);
                statusMessageState.setValue(null);
                return Unit.INSTANCE;
            };
            composer.updateRememberedValue(cb);
            onRenameTheme = cb;
        }
        Object onNewTheme = composer.rememberedValue();
        if (onNewTheme == Composer.Companion.getEmpty()) {
            Function0 action = () -> {
                themeState.setValue(CustomTheme.Companion.invokeWithDefaults(CustomTheme.COMPANION, null, 1, null));
                statusMessageState.setValue(null);
                return Unit.INSTANCE;
            };
            composer.updateRememberedValue(action);
            onNewTheme = action;
        }
        Object onLoadTheme = composer.rememberedValue();
        if (onLoadTheme == Composer.Companion.getEmpty()) {
            Function1 cb = theme -> {
                themeState.setValue(theme);
                statusMessageState.setValue(null);
                return Unit.INSTANCE;
            };
            composer.updateRememberedValue(cb);
            onLoadTheme = cb;
        }
        Function0 onSaveTheme = (Function0) ComposeStateUtils.remember(
                composer,
                () -> (Function0) (() -> {
                    saveCurrentTheme(themeState, statusMessageState, statusErrorState);
                    return Unit.INSTANCE;
                })
        );
        ThemeEditorHeaderUi.renderHeaderSection(
                currentTheme,
                (Function1) onRenameTheme,
                (Function0) onNewTheme,
                (Function1) onLoadTheme,
                onSaveTheme,
                onBack,
                (String) statusMessageState.getValue(),
                Boolean.TRUE.equals(statusErrorState.getValue()),
                composer,
                28080 | CustomTheme.COMPOSE_STABILITY
        );
        composer.endNode();
    }

    private static void saveCurrentTheme(
            MutableState themeState,
            MutableState statusMessageState,
            MutableState statusErrorState
    ) {
        Object result = CustomThemeRepository.INSTANCE.resolveTarget((CustomTheme) themeState.getValue());
        if (KotlinStdlib.resultIsSuccess(result)) {
            CustomTheme saved = (CustomTheme) result;
            themeState.setValue(saved);
            ClientGeneralSettings.INSTANCE.applyLabel(saved.getName());
            statusMessageState.setValue("Saved " + saved.getName() + ".json to Nebula/themes");
            statusErrorState.setValue(false);
        }
        Throwable failure = KotlinResultUtils.exceptionOrNull(result);
        if (failure != null) {
            String message = failure.getMessage();
            statusMessageState.setValue(message != null ? message : "Could not save theme");
            statusErrorState.setValue(true);
        }
    }

    private static void applyPaletteFieldEdit(
            MutableState darkModeState,
            MutableState themeState,
            PaletteField field,
            long colorValue
    ) {
        CustomTheme current = (CustomTheme) themeState.getValue();
        boolean isDark = Boolean.TRUE.equals(darkModeState.getValue());
        ThemePalette basePalette = isDark ? current.getDark() : current.getLight();
        ThemePalette updatedPalette = (ThemePalette) field.getWrite().invoke(basePalette, colorValue);
        CustomTheme updatedTheme = isDark
                ? CustomTheme.copyWithDefaults(current, null, updatedPalette, null, 0, 13, null)
                : CustomTheme.copyWithDefaults(current, null, null, updatedPalette, 0, 11, null);
        themeState.setValue(updatedTheme);
    }

    public record PaletteField(String group, String name, Function1 read, Function2 write) {
        public String getGroup() {
            return this.group;
        }

        public String getName() {
            return this.name;
        }

        public Function1 getRead() {
            return this.read;
        }

        public Function2 getWrite() {
            return this.write;
        }
    }

    public static final class EmptyThemePlaceholder {
        public static final EmptyThemePlaceholder INSTANCE = new EmptyThemePlaceholder();
        public static Function3 composableLambda = (Function3) ComposableLambdaKt.composableLambdaInstance(
                -2031862716,
                false,
                (Function3) (rowScope, composer, changed) -> renderContent(
                        (RowScope) rowScope,
                        (Composer) composer,
                        ((Number) changed).intValue()
                )
        );

        public final Function3 getComposableLambda() {
            return composableLambda;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit renderContent(RowScope rowScope, Composer composer, int changed) {
            if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        "None",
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
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
