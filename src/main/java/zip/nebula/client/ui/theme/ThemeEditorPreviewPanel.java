package zip.nebula.client.ui.theme;

import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.BooleanSettingState;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.InfoSettingState;
import zip.nebula.client.ui.compose.runtime.MultiSelectSettingState;
import zip.nebula.client.ui.compose.runtime.SelectorSettingState;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.settings.ModuleSettingsView;
import zip.nebula.client.ui.widget.core.CustomScrollbarContainer;
import zip.nebula.client.ui.widget.core.DurationSettingDescriptor;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.NumberRangeSettingDescriptor;
import zip.nebula.client.ui.widget.core.SettingWidgetFactory;
import zip.nebula.client.ui.widget.core.StringListSettingState;
import zip.nebula.client.ui.widget.core.StringSettingState;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.ui.widget.input.ChipItem;
import zip.nebula.client.ui.widget.input.ColorSettingDescriptor;
import zip.nebula.client.ui.widget.input.SearchInputField;
import zip.nebula.client.ui.widget.surface.BannerSettingState;
import zip.nebula.client.ui.widget.surface.SettingPanelRenderer;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

final class ThemeEditorPreviewPanel {
    private ThemeEditorPreviewPanel() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static Unit composePreviewSlot(RowScope rowScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            Modifier weighted = ComposeLayout.fillMaxHeight(
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    0.0F,
                    1
            );
            renderPreviewPanel(weighted, composer, 0, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderPreviewPanel(Modifier modifier, Composer composer, int changed, int defaultFlags) {
        composer = composer.startRestartGroup(354330555);
        int dirty = changed;
        if ((defaultFlags & 1) != 0) {
            dirty = changed | 6;
        } else if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(modifier) ? 4 : 2);
        }
        if (composer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            Object rememberedPreview = composer.rememberedValue();
            if (rememberedPreview == Composer.Companion.getEmpty()) {
                rememberedPreview = resolveThemePreview();
                composer.updateRememberedValue(rememberedPreview);
            }
            List<?> previewItems = (List<?>) rememberedPreview;
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer, 0, 1);
            Object rememberedSearch = composer.rememberedValue();
            if (rememberedSearch == Composer.Companion.getEmpty()) {
                rememberedSearch = ComposeStateUtils.mutableStateOf("");
                composer.updateRememberedValue(rememberedSearch);
            }
            MutableState searchState = (MutableState) rememberedSearch;
            MutableState categoryState = (MutableState) ComposeStateUtils.remember(
                    composer,
                    () -> ComposeStateUtils.mutableStateOf("all")
            );
            String query = (String) searchState.getValue();
            String category = (String) categoryState.getValue();
            List<SettingUiState> filtered = filterPreviewSettings(previewItems, category, query);
            Modifier containerMod = ComposeGraphics.border(
                    ComposeGraphics.background(modifier, ThemeColors.INSTANCE.background(composer, 6), ThemeEditorView.CORNER_SHAPE),
                    ComposeUnits.dp(1.0F),
                    ThemeColors.INSTANCE.divider(composer, 6),
                    ThemeEditorView.CORNER_SHAPE
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, containerMod);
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
                    ComposeUnits.dp(24.0F)
            );
            Arrangement.Vertical spacing16 = ComposeLayout.spacedBy(ComposeUnits.dp(16.0F));
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(spacing16, Alignment.Companion.getStart(), composer, 6);
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, scrollMod);
            ModuleSettingsView.renderSection("Preview", false, null, null, composer, 54, 12);
            Object onSearchChange = composer.rememberedValue();
            if (onSearchChange == Composer.Companion.getEmpty()) {
                Function1 cb = str -> {
                    searchState.setValue((String) str);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cb);
                onSearchChange = cb;
            }
            SearchInputField.renderSection(
                    query,
                    (Function1) onSearchChange,
                    "Search preview settings...",
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    composer,
                    3504,
                    0
            );
            List<ChipItem> chips = CollectionsKt.listOf(new ChipItem[]{
                    new ChipItem("all", "All"),
                    new ChipItem("inputs", "Inputs"),
                    new ChipItem("selection", "Selection"),
                    new ChipItem("feedback", "Feedback")
            });
            Object onCategoryChange = composer.rememberedValue();
            if (onCategoryChange == Composer.Companion.getEmpty()) {
                Function1 cb = str -> {
                    categoryState.setValue((String) str);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cb);
                onCategoryChange = cb;
            }
            CustomScrollbarContainer.renderSection(
                    chips,
                    category,
                    (Function1) onCategoryChange,
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    composer,
                    3456 | ChipItem.STABILITY_FLAGS,
                    0
            );
            if (filtered.isEmpty()) {
                composer.startReplaceGroup(-1586785661);
                NebulaUiPrimitives.renderSectionAlt(
                        "search",
                        "No preview settings match",
                        "Try another keyword or group.",
                        null,
                        null,
                        composer,
                        438,
                        24
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1586560942);
                SettingPanelRenderer.renderSettingColumn(
                        filtered,
                        ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                        composer,
                        48,
                        0
                );
                composer.endReplaceGroup();
            }
            renderHudPreviewCard(composer);
            composer.endNode();
            ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, 0.0F, composer, 6, 30);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            Modifier capturedModifier = modifier;
            scope.updateScope((Function2) (c, n) -> {
                renderPreviewPanel(
                        capturedModifier,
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
    private static void renderHudPreviewCard(Composer composer) {
        Arrangement.Vertical spacing8 = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
        MeasurePolicy outerPolicy = ColumnKt.columnMeasurePolicy(spacing8, Alignment.Companion.getStart(), composer, 6);
        ComposeLayoutHelpers.beginLayoutNode(composer, outerPolicy, Modifier.Companion);
        NebulaUiPrimitives.renderSection(
                "HUD styling",
                ComposeLayout.paddingLTRB(Modifier.Companion, ComposeUnits.dp(4.0F), ComposeUnits.dp(8.0F), 0.0F, 0.0F, 12),
                composer,
                54,
                0
        );
        Modifier cardMod = ComposeLayout.paddingAll(
                ComposeGraphics.border(
                        ComposeGraphics.background(
                                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                                ThemeColors.INSTANCE.hudBackground(composer, 6),
                                NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()
                        ),
                        ComposeUnits.dp(1.0F),
                        ThemeColors.INSTANCE.hudBorder(composer, 6),
                        NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()
                ),
                ComposeUnits.dp(16.0F)
        );
        Arrangement.Vertical spacing3 = ComposeLayout.spacedBy(ComposeUnits.dp(3.0F));
        MeasurePolicy cardPolicy = ColumnKt.columnMeasurePolicy(spacing3, Alignment.Companion.getStart(), composer, 6);
        ComposeLayoutHelpers.beginLayoutNode(composer, cardPolicy, cardMod);
        TextStyle mediumStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
        ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "HUD Preview",
                null,
                ThemeColors.INSTANCE.hudTextPrimary(composer, 6),
                null,
                TextUnitKt.getSp(14),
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
                mediumStyle,
                composer,
                24582,
                0,
                131050
        );
        TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
        ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Goal: Customize the client",
                null,
                ThemeColors.INSTANCE.hudTextSecondary(composer, 6),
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
                24582,
                0,
                131050
        );
        ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Muted status text \u00b7 62%",
                null,
                ThemeColors.INSTANCE.hudTextMuted(composer, 6),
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
                bodyStyle,
                composer,
                24582,
                0,
                131050
        );
        composer.endNode();
        composer.endNode();
    }

    private static List<SettingUiState> filterPreviewSettings(List<?> items, String category, String query) {
        List<SettingUiState> filtered = new ArrayList<>();
        for (Object item : items) {
            SettingUiState state = (SettingUiState) item;
            if (matchesCategoryFilter(state, category) && matchesSearchQuery(state, query)) {
                filtered.add(state);
            }
        }
        return filtered;
    }

    private static boolean matchesCategoryFilter(SettingUiState state, String category) {
        return switch (category) {
            case "selection" -> state instanceof BooleanSettingState
                    || state instanceof SelectorSettingState
                    || state instanceof MultiSelectSettingState
                    || state instanceof StringListSettingState;
            case "inputs" -> state instanceof StringSettingState
                    || state instanceof DurationSettingDescriptor
                    || state instanceof NumberRangeSettingDescriptor
                    || state instanceof ColorSettingDescriptor;
            case "feedback" -> state instanceof InfoSettingState || state instanceof BannerSettingState;
            default -> true;
        };
    }

    private static boolean matchesSearchQuery(SettingUiState state, String query) {
        if (StringsKt.isBlank(query)) {
            return true;
        }
        if (StringsKt.contains(state.getSetting().getName(), query, true)) {
            return true;
        }
        String description = state.getSetting().getDescription();
        return description != null && StringsKt.contains(description, query, true);
    }

    private static List<SettingUiState> resolveThemePreview() {
        SettingCategory category = ConfigManager.getOrCreateCategoryWithDefaults(
                new ConfigManager("Theme Preview"),
                "Components",
                null,
                2,
                null
        );
        SettingCategory.invokeWithDefaultsEntry(
                category,
                "Client notification",
                "Information!!! Warning!!! Error!!!",
                null,
                null,
                null,
                null,
                60,
                null
        );
        SettingCategory.invokeWithDefaults(category, true, "Toggle", "Called a \"Boolean\" in coding", null, null, 24, null);
        SettingCategory.invokeWithDefaults(
                category,
                62,
                "Slider",
                "All non-ranges use this format",
                0,
                100,
                0,
                null,
                null,
                null,
                480,
                null
        );
        SettingCategory.invokeWithDefaultsAlt(category, 25, 75, "Range", "min <= x <= max", 0, 100, 0, null, null, 448, null);
        SettingCategory.invokeWithDefaults(
                category,
                "Nebula theme",
                "Text Setting",
                "Sometimes called a \"String\"",
                0,
                null,
                null,
                56,
                null
        );
        SettingCategory.invokeWithDefaultsExtra(
                category,
                1,
                "Selector",
                "A wonderful dropdown menu",
                new String[]{"Default", "Selected", "Alternative"},
                null,
                null,
                48,
                null
        );
        SettingCategory.invokeWithDefaultsAlt(
                category,
                new int[]{0, 2},
                "Multi-Selector",
                "For when you need to select a lot of things",
                new String[]{"Alpha", "Beta", "Gamma", "Delta"},
                null,
                null,
                null,
                112,
                null
        );
        SettingCategory.invokeWithDefaults(
                category,
                CollectionsKt.listOf(new String[]{"One", "Two"}),
                "List Setting",
                "Why have one option when you can have many?",
                0,
                0,
                null,
                null,
                120,
                null
        );
        SettingCategory.invokeWithDefaultsExtra(
                category,
                new Color(187, 134, 252),
                "Color Setting",
                "Supports hex codes too!",
                null,
                null,
                24,
                null
        );
        SettingCategory.invokeWithDefaultsAlt(
                category,
                (Function0) () -> Unit.INSTANCE,
                "Button Setting",
                "Try it out",
                (Function0) () -> "Click Me!",
                null,
                null,
                48,
                null
        );
        Iterable<?> settings = category.getSettings();
        List<SettingUiState> models = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(settings, 10));
        for (Object item : settings) {
            models.add(SettingWidgetFactory.createWidgetModel((Setting) item));
        }
        return models;
    }
}
