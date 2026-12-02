package zip.nebula.client.feature.inventoryqol.presets.ui;

import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.layout.LayoutModifierKt;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.unit.Constraints;
import java.util.ArrayList;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import zip.nebula.client.feature.inventoryqol.pets.PetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.InventoryPreset;
import zip.nebula.client.feature.inventoryqol.presets.PresetCategory;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.ui.inventory.InventoryPresetEditorLambdas;
import zip.nebula.client.feature.inventoryqol.presets.ui.inventory.InventoryPresetsCallbacks;
import zip.nebula.client.skyblock.menu.StoragePresetStore;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class InventoryPresetsView {

    public static final int COUNT;

    public static final int COUNT_PRIMARY;

    public static final List items = CollectionsKt.toList(RangesKt.until(9, 36));

    public static final List itemsPrimary = CollectionsKt.toList(RangesKt.until(0, 9));

    public static final int getCount() {
        int petRows = (PetsFeature.INSTANCE.getItems().size() + 8) / 9;
        int petSectionHeight = 25 + Math.max(1, petRows) * 20;
        return 97 + COUNT_PRIMARY + 3 + petSectionHeight;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(Composer composer2, int idx) {
        InventoryPresetsViewComponents.renderSection(composer2, idx);
    }

    static final List resolveItemsForLabel(String categoryId) {
        StoragePresetStore store = StoragePresetsFeature.INSTANCE.getUiStatePrimary();
        if (categoryId != null) {
            List presets = store.resolveItems(categoryId);
            List<PresetGroupHeader> result = new ArrayList<>(presets.size());
            for (Object item : presets) {
                result.add(new PresetGroupHeader.PresetHolder((InventoryPreset) item));
            }
            return result;
        }
        List<PresetGroupHeader> result = new ArrayList<>();
        for (Object item : store.getSecondaryObservableList()) {
            result.add(new PresetGroupHeader.PresetCategoryHolder((PresetCategory) item));
        }
        for (Object item : store.resolveItems(null)) {
            result.add(new PresetGroupHeader.PresetHolder((InventoryPreset) item));
        }
        return result;
    }

    @Composable
    @ComposableInferredTarget(scheme = "[0[0]]")
    public static final void renderSection(String str2, Modifier modifier, Function3 content, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1868942278);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer2.changed(str2) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            dirty |= composer2.changed(modifier) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            dirty |= composer2.changedInstance(content) ? 256 : 128;
        }
        if (composer2.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            Modifier clippedMod = ClipKt.clipToBounds(ComposeLayout.fillMaxWidth(modifier, 0.0F, 1));
            Object cachedTransition = composer2.rememberedValue();
            if (cachedTransition == Composer.Companion.getEmpty()) {
                cachedTransition = (Function1) scope -> InventoryPresetsCallbacks.buildSlideTransform(
                        (AnimatedContentTransitionScope) scope
                );
                composer2.updateRememberedValue(cachedTransition);
            }
            AnimatedContentKt.AnimatedContent(
                    str2,
                    clippedMod,
                    (Function1) cachedTransition,
                    Alignment.Companion.getTopStart(),
                    null,
                    null,
                    (Function4) ComposableLambdaKt.rememberComposableLambda(
                            -427390896,
                            true,
                            (Function4) (scope, str, composer, number) -> InventoryPresetEditorLambdas.composeAnimatedCategoryContent(
                                    content, (AnimatedContentScope) scope, (String) str, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    composer2,
                    1576320 | (14 & dirty),
                    48
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposeAnimatedCategoryHost(
                    str2, modifier, content, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(List list, Modifier modifier, Composer composer2, int idx) {
        InventoryPresetsViewSections.renderSection(list, modifier, composer2, idx);
    }

    static final int transformCount(int idx, float floatVal, float floatVal2, int index) {
        return RangesKt.coerceIn(idx + MathKt.roundToInt(floatVal / floatVal2), 0, index - 1);
    }

    static final void processPresetGroupHeader(PresetGroupHeader presetGroupHeader) {
        switch ((Object) presetGroupHeader) {
            case PresetGroupHeader.PresetCategoryHolder _ ->
                    StoragePresetsFeature.INSTANCE.applyLabelPrimary(presetGroupHeader.getPresetFilterLabel());
            case PresetGroupHeader.PresetHolder _ ->
                    StoragePresetsFeature.INSTANCE.applyLabelFallback(presetGroupHeader.getPresetFilterLabel());
            case null, default -> throw new NoWhenBranchMatchedException();
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(
            PresetGroupHeader presetGroupHeader,
            boolean flag,
            float floatVal,
            boolean flag2,
            boolean flag3,
            Composer composer2,
            int idx,
            int defaultFlags
    ) {
        InventoryPresetsViewSections.renderSection(presetGroupHeader, flag, floatVal, flag2, flag3, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(RowScope rowScope, PresetCategory presetCategory, boolean flag, boolean flag2, Composer composer2, int idx) {
        InventoryPresetsViewSections.renderSection(rowScope, presetCategory, flag, flag2, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(
            RowScope rowScope,
            InventoryPreset inventoryPreset,
            boolean flag,
            long longVal,
            boolean flag2,
            Composer composer2,
            int idx
    ) {
        InventoryPresetsViewComponents.renderSection(rowScope, inventoryPreset, flag, longVal, flag2, composer2, idx);
    }

    @Composable
    public static final void renderSectionAlt(String str, String str2, Object obj, Function0 action, Composer composer2, int idx) {
        InventoryPresetsViewComponents.renderSectionAlt(str, str2, obj, action, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(String str, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-812135468);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer2.changed(str) ? 4 : 2);
        }
        if (composer2.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            RoundedCornerShape badgeShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(2.0F));
            Modifier badgeMod = ComposeGraphics.backgroundDefault(
                    ClipKt.clip(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(8.0F)), badgeShape),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.06F),
                    null,
                    2
            );
            badgeMod = ComposeGraphics.border(badgeMod, ComposeUnits.dp(0.5F), ThemeColors.INSTANCE.divider(composer2, 6), badgeShape);
            badgeMod = ComposeLayout.paddingHVDefault(badgeMod, ComposeUnits.dp(2.0F), 0.0F, 2);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, badgeMod);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    str, null, ThemeColors.INSTANCE.onSurface(composer2, 6),
                    null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                    StorageOverlayView.getTextStyleSecondary(), composer2, 14 & dirty, 27648, 106490
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposeKeybindBadge(
                    str, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    public static final void renderSectionAlt(
            long longVal,
            long longVal2,
            float floatVal,
            Function0 action,
            Function3 content,
            Composer composer2,
            int idx
    ) {
        InventoryPresetsViewSections.renderSectionAlt(longVal, longVal2, floatVal, action, content, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionAlt(InventoryPreset inventoryPreset, Composer composer2, int idx) {
        InventoryPresetsViewSections.renderSectionAlt(inventoryPreset, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionPrimary(InventoryPreset inventoryPreset, Composer composer2, int idx) {
        InventoryPresetsViewComponents.renderSectionPrimary(inventoryPreset, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionAlt(InventoryPreset inventoryPreset, String str, Composer composer2, int idx) {
        InventoryPresetsViewComponents.renderSectionAlt(inventoryPreset, str, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionSecondary(InventoryPreset inventoryPreset, Composer composer2, int idx) {
        InventoryPresetsViewComponents.renderSectionSecondary(inventoryPreset, composer2, idx);
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    public static final void renderSectionExtra(String str, Function2 block, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(776255460);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            dirty |= composer2.changedInstance(block) ? 32 : 16;
        }
        if (composer2.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            Modifier rowMod = ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp((float) COUNT)
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer2, 48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    str,
                    ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(34.0F)),
                    ThemeColors.INSTANCE.onSurface(composer2, 6),
                    null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                    StorageOverlayView.getTextStyleSecondary(), composer2, 48 | (14 & dirty), 24576, 114680
            );
            Modifier contentBoxMod = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, contentBoxMod);
            StorageOverlayView.renderSection(block, composer2, 14 & (dirty >> 3));
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposeLabeledFieldRow(
                    str, block, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionSecondary(long longVal, long longVal2, Composer composer2, int idx) {
        InventoryPresetsViewComponents.renderSectionSecondary(longVal, longVal2, composer2, idx);
    }

    static final Modifier transformModifier(Modifier modifier, int idx) {
        return LayoutModifierKt.layout(
                GraphicsLayerModifierKt.graphicsLayer(
                        modifier,
                        layerScope -> InventoryPresetsCallbacks.applyEditorPanelClipLayer((GraphicsLayerScope) layerScope)
                ),
                (measureScope, measurable, constraints) -> InventoryPresetsCallbacks.measureAnimatedEditorWidth(
                        idx, (MeasureScope) measureScope, (Measurable) measurable, (Constraints) constraints
                )
        );
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionPrimary(InventoryPreset inventoryPreset, String str, Composer composer2, int idx) {
        InventoryPresetsViewSections.renderSectionPrimary(inventoryPreset, str, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionEntry(StoragePresetsFeature.TimestampHolder timestampHolder, long longVal, Composer composer2, int idx) {
        InventoryPresetsViewComponents.renderSectionEntry(timestampHolder, longVal, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionItem(String str2, String str3, Composer composer2, int idx) {
        InventoryPresetsViewSections.renderSectionItem(str2, str3, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionPrimary(Composer composer2, int idx) {
        InventoryPresetsViewSections.renderSectionPrimary(composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionPrimaryAlt(String str, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1216909186);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer2.changed(str) ? 4 : 2);
        }
        if (composer2.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            PresetCategory category = StoragePresetsFeature.INSTANCE.getUiStatePrimary().resolveText(str);
            if (category == null) {
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposeCategorySettingsDialogHost(
                            str, idx, (Composer) composer, ((Number) number).intValue()
                    ));
                }
                return;
            }
            int presetCount = StoragePresetsFeature.INSTANCE.getUiStatePrimary().resolveItems(str).size();
            StorageOverlayView.renderSection(
                    ComposableLambdaKt.rememberComposableLambda(
                            1960322907,
                            true,
                            (Function2) (composer, number) -> InventoryPresetEditorLambdas.composeCategorySettingsDialog(
                                    category, StoragePresetsFeature.INSTANCE, presetCount, str,
                                    (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    composer2,
                    6
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope((composer, number) -> InventoryPresetsCallbacks.recomposeCategorySettingsDialogHost(
                    str, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionPrimaryAlt(String str2, String str3, Composer composer2, int idx) {
        InventoryPresetsViewSections.renderSectionPrimaryAlt(str2, str3, composer2, idx);
    }

    static final boolean matchesSnakeMessage(State state) {
        return (Boolean) state.getValue();
    }

    static final boolean matchesSnakeMessagePrimary(State state) {
        return (Boolean) state.getValue();
    }

    public static final List resolveItemsForLabelPrimary(String str) {
        return resolveItemsForLabel(str);
    }

    @Composable
    public static final void processItems(List list, Modifier modifier, Composer composer, int idx) {
        renderSection(list, modifier, composer, idx);
    }

    public static final void processPresetGroupHeaderPrimary(PresetGroupHeader presetGroupHeader) {
        processPresetGroupHeader(presetGroupHeader);
    }

    public static final int transformCountPrimary(int idx, float floatVal, float floatVal2, int index) {
        return transformCount(idx, floatVal, floatVal2, index);
    }

    static {
        COUNT = MathKt.roundToInt(ComposeUnits.dp(NebulaUiPrimitives.getFACTOR() * 0.5F));
        COUNT_PRIMARY = 10 + 6 * COUNT + 15;
    }

    public static final class PresetScrollMetrics {

        public final int count;
        public final float ratio;
        public final Integer index;

        public PresetScrollMetrics(int count, float ratio, Integer index) {
            this.count = count;
            this.ratio = ratio;
            this.index = index;
        }

        public final int getCount() {
            return this.count;
        }

        public final float getRatio() {
            return this.ratio;
        }

        public final Integer getIndex() {
            return this.index;
        }
    }

    public abstract static class PresetGroupHeader {

        public final String label;

        public PresetGroupHeader(String label) {
            this.label = label;
        }

        public PresetGroupHeader(String label, DefaultConstructorMarker defaultMarker) {
            this(label);
        }

        public final String getPresetFilterLabel() {
            return this.label;
        }

        public static final class PresetHolder extends PresetGroupHeader {

            public final InventoryPreset preset;
            @JvmField
            public static final int COUNT = InventoryPreset.COMPOSE_STABILITY;

            public PresetHolder(InventoryPreset preset) {
                super(preset.getId(), null);
                this.preset = preset;
            }

            public final InventoryPreset getPreset() {
                return this.preset;
            }
        }

        public static final class PresetCategoryHolder extends PresetGroupHeader {

            public final PresetCategory presetCategory;
            @JvmField
            public static final int COUNT = PresetCategory.COMPOSE_STABILITY;

            public PresetCategoryHolder(PresetCategory presetCategory) {
                super(presetCategory.getId(), null);
                this.presetCategory = presetCategory;
            }

            public final PresetCategory getPresetCategory() {
                return this.presetCategory;
            }
        }
    }

    public static final class PresetEmptyPrompt {

        public static final PresetEmptyPrompt INSTANCE = new PresetEmptyPrompt();
        public static Function3 function = ComposableLambdaKt.composableLambdaInstance(
                535437682,
                false,
                (Function3) (str, composer, number) -> composeContent((String) str, (Composer) composer, ((Number) number).intValue())
        );

        public final Function3 getFunction() {
            return function;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit composeContent(String str, Composer composer, int idx) {
            int dirty = idx;
            if ((idx & 6) == 0) {
                dirty = idx | (composer.changed(str) ? 4 : 2);
            }
            if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
                List list = InventoryPresetsView.resolveItemsForLabelPrimary(str);
                if (list.isEmpty()) {
                    composer.startReplaceGroup(-284461182);
                    String emptyText = str == null
                            ? "New captures your inventory as a preset."
                            : "New captures your inventory into this category.";
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                            emptyText,
                            ComposeLayout.paddingHVDefault(Modifier.Companion, ComposeUnits.dp(2.0F), 0.0F, 2),
                            ThemeColors.INSTANCE.onSurface(composer, 6),
                            null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                            StorageOverlayView.getTextStyleSecondary(), composer, 48, 0, 131064
                    );
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-840450564);
                    InventoryPresetsView.processItems(list, ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), composer, 48);
                    composer.endReplaceGroup();
                }
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
