package zip.nebula.client.feature.mining.hotm.ui;

import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.feature.mining.hotm.HotmPlan;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.hotm.HotmPresetPlanType;
import zip.nebula.client.feature.mining.hotm.HotmSavedPlan;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerView;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerViewComponents;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerViewSections;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.HotmPlanSettingState;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.ui.widget.input.NebulaDropdownMenu;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class HotmPlanLibraryUi {
    private HotmPlanLibraryUi() {
    }

    @Composable
    public static void renderPlanLibraryList(
        HotmPlannerConfig config,
        Function1 onUsePreset,
        Function1 onEditPreset,
        Function1 onUseCustom,
        Function1 onEditCustom,
        Function0 onCreatePlan,
        Modifier modifier,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        composer = composer.startRestartGroup(-771486520);
        int dirty = computeLibraryListDirty(composer, config, onUsePreset, onEditPreset, onUseCustom, onEditCustom, onCreatePlan, modifier, idx, defaultFlags);
        if (composer.shouldExecute((dirty & 599187) != 599186, dirty & 1)) {
            if ((defaultFlags & 64) != 0) {
                modifier = Modifier.Companion;
            }
            LazyListState listState = LazyListStateKt.rememberLazyListState(0, 0, composer, 0, 3);
            Modifier containerModifier = ComposeGraphics.backgroundDefault(modifier, ThemeColors.INSTANCE.background(composer, 6), null, 2);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, containerModifier);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;

            Modifier listModifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            PaddingValues contentPadding = ComposeUiReflectBridge.PaddingKt_PaddingValues_0680j_4(ComposeUnits.dp(24.0F));
            Arrangement.HorizontalOrVertical spacing = ComposeLayout.spacedBy(ComposeUnits.dp(24.0F));
            boolean configChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && composer.changedInstance(config));
            boolean contentChanged = configChanged
                | (dirty & 112) == 32
                | (dirty & 896) == 256
                | (dirty & 7168) == 2048
                | (dirty & 57344) == 16384
                | (dirty & 458752) == 131072;
            Object rememberedContent = composer.rememberedValue();
            if (contentChanged || rememberedContent == Composer.Companion.getEmpty()) {
                rememberedContent = (Function1) (lazyListScope ->
                    HotmTreePlannerView.resolveIntro(
                        config,
                        onUsePreset,
                        onEditPreset,
                        onCreatePlan,
                        onUseCustom,
                        onEditCustom,
                        (LazyListScope) lazyListScope
                    ));
                composer.updateRememberedValue(rememberedContent);
            }
            LazyDslKt.LazyColumn(
                listModifier,
                listState,
                contentPadding,
                false,
                spacing,
                null,
                null,
                false,
                null,
                null,
                (Function1) rememberedContent,
                composer,
                24966,
                0,
                1000
            );
            ThemedScrollbars.renderVerticalLazyListScrollbar(
                boxScope,
                listState,
                null,
                null,
                ComposeUnits.dp(16.0F),
                0.0F,
                null,
                composer,
                24582,
                54
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedModifier = modifier;
            scopeUpdateScope.updateScope((Function2) (recomposer, changed) ->
                HotmTreePlannerView.composeContent(
                    config,
                    onUsePreset,
                    onEditPreset,
                    onUseCustom,
                    onEditCustom,
                    onCreatePlan,
                    capturedModifier,
                    idx,
                    defaultFlags,
                    (Composer) recomposer,
                    ((Number) changed).intValue()
                ));
        }
    }

    @Composable
    public static Unit composeCustomPlanCards(
        HotmPlannerConfig config,
        Function0 onCreatePlan,
        Function1 onUseCustom,
        Function1 onEditCustom,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            composer.startReplaceGroup(-1056823517);
            for (Object item : config.getCustomPlans()) {
                HotmSavedPlan savedPlan = (HotmSavedPlan) item;
                composer.startMovableGroup(427087027, composer.joinKey("custom", savedPlan.getId()));
                String name = savedPlan.getName();
                String description = "A custom HOTM upgrade path you can edit at any time.";
                String summary = HotmTreePlannerViewComponents.bridgeResolvePlanLabel(savedPlan.getPlan());
                boolean isInUse = isCustomPlanSelected(config, savedPlan);
                boolean hasErrors = !savedPlan.getPlan().getItems().isEmpty();

                boolean useChanged = composer.changed(onUseCustom) | composer.changedInstance(savedPlan);
                Object rememberedUse = composer.rememberedValue();
                if (useChanged || rememberedUse == Composer.Companion.getEmpty()) {
                    rememberedUse = (Function0) (() -> HotmTreePlannerView.onFunctionSecondary(onUseCustom, savedPlan));
                    composer.updateRememberedValue(rememberedUse);
                }

                boolean editChanged = composer.changed(onEditCustom) | composer.changedInstance(savedPlan);
                Object rememberedEdit = composer.rememberedValue();
                if (editChanged || rememberedEdit == Composer.Companion.getEmpty()) {
                    rememberedEdit = (Function0) (() -> HotmTreePlannerView.onFunctionPrimaryExtra(onEditCustom, savedPlan));
                    composer.updateRememberedValue(rememberedEdit);
                }

                HotmTreePlannerViewSections.renderSection(
                    name,
                    description,
                    summary,
                    isInUse,
                    false,
                    hasErrors,
                    "pencil",
                    (Function0) rememberedUse,
                    (Function0) rememberedEdit,
                    composer,
                    1572912,
                    16
                );
                composer.endMovableGroup();
            }
            composer.endReplaceGroup();
            composer.startMovableGroup(-1056795757, composer.joinKey("action", "new-plan"));
            HotmTreePlannerViewComponents.renderSection(onCreatePlan, composer, 0);
            composer.endMovableGroup();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static void renderCreatePlanCard(Function0 onCreatePlan, Composer composer, int idx) {
        composer = composer.startRestartGroup(-218794032);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changedInstance(onCreatePlan) ? 4 : 2;
        }
        if (composer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            Object rememberedSource = composer.rememberedValue();
            if (rememberedSource == Composer.Companion.getEmpty()) {
                rememberedSource = InteractionSourceKt.MutableInteractionSource();
                composer.updateRememberedValue(rememberedSource);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedSource;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 6);

            long targetBg;
            if (HotmTreePlannerViewComponents.bridgeIsHovered(hoveredState)) {
                composer.startReplaceGroup(192340515);
                targetBg = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.05F);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(192341499);
                composer.endReplaceGroup();
                targetBg = ComposeGraphics.colorTransparent();
            }
            State animatedBg = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                targetBg,
                ComposeInteraction.tween(120, 0, null, 6),
                null,
                null,
                composer,
                48,
                12
            );

            long targetBorder;
            if (HotmTreePlannerViewComponents.bridgeIsHovered(hoveredState)) {
                composer.startReplaceGroup(192346178);
                targetBorder = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer, 6), 0.4F);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(192347319);
                targetBorder = ThemeColors.INSTANCE.divider(composer, 6);
                composer.endReplaceGroup();
            }
            State animatedBorder = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                targetBorder,
                ComposeInteraction.tween(120, 0, null, 6),
                null,
                null,
                composer,
                48,
                12
            );

            Modifier cardModifier = ComposeLayout.paddingAll(
                ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.clickable(
                        ComposeGraphics.border(
                            ComposeGraphics.backgroundDefault(
                                ClipKt.clip(
                                    ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(152.0F)),
                                    NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()
                                ),
                                HotmTreePlannerViewComponents.bridgeUnboxColor(animatedBg),
                                null,
                                2
                            ),
                            ComposeUnits.dp(1.0F),
                            HotmTreePlannerViewComponents.bridgeUnboxColor(animatedBorder),
                            NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()
                        ),
                        interactionSource,
                        null,
                        false,
                        null,
                        null,
                        onCreatePlan,
                        28
                    ),
                    PointerIcon.Companion.getHand(),
                    false,
                    2
                ),
                ComposeUnits.dp(16.0F)
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getCenter(),
                Alignment.Companion.getCenterHorizontally(),
                composer,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, cardModifier);

            Modifier iconBadge = ComposeGraphics.backgroundDefault(
                ClipKt.clip(ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(32.0F)), NebulaUiPrimitives.getCORNER_SHAPE()),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer, 6), 0.12F),
                null,
                2
            );
            MeasurePolicy badgePolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, badgePolicy, iconBadge);
            Painter plusPainter = ComposeImageResources.rememberIconPainter("plus", composer, 6);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                plusPainter,
                null,
                ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(15.0F)),
                ThemeColors.INSTANCE.primary(composer, 6),
                composer,
                432 | Painter.$stable,
                0
            );
            composer.endNode();

            SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(10.0F)), composer, 6);
            HotmTreePlannerView.renderSectionAlt(
                "Create a new plan",
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                ThemeColors.INSTANCE.onBackground(composer, 6),
                TextUnitKt.getSp(14),
                null,
                null,
                0,
                composer,
                3078,
                112
            );
            HotmTreePlannerView.renderSectionAlt(
                "Start with an empty, reusable path.",
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                ThemeColors.INSTANCE.onSurface(composer, 6),
                TextUnitKt.getSp(12),
                null,
                null,
                0,
                composer,
                3078,
                112
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, changed) ->
                HotmTreePlannerView.composeContentExtra(onCreatePlan, idx, (Composer) recomposer, ((Number) changed).intValue()));
        }
    }

    @Composable
    public static Unit composePresetCards(
        HotmPlannerConfig config,
        Function1 onUsePreset,
        Function1 onEditPreset,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            for (Object item : HotmTreePlannerView.items) {
                HotmPresetPlanType preset = (HotmPresetPlanType) item;
                HotmPlan override = (HotmPlan) config.getPresetOverrides().get(preset);
                HotmPlan resolvedPlan = override != null ? override : preset.getHotmPlan();

                composer.startMovableGroup(-1074391687, composer.joinKey("preset", preset));
                String label = preset.getLabel();
                String description = resolvePresetDescription(preset);
                String summary = HotmTreePlannerViewComponents.bridgeResolvePlanLabel(resolvedPlan);
                boolean isInUse = config.getPreset() == preset;
                boolean isModified = config.getPresetOverrides().containsKey(preset);
                boolean hasErrors = !resolvedPlan.getItems().isEmpty();

                boolean useChanged = composer.changed(onUsePreset) | composer.changed(preset.ordinal());
                Object rememberedUse = composer.rememberedValue();
                if (useChanged || rememberedUse == Composer.Companion.getEmpty()) {
                    rememberedUse = (Function0) (() -> HotmTreePlannerView.onFunctionPrimaryAlt(onUsePreset, preset));
                    composer.updateRememberedValue(rememberedUse);
                }

                boolean editChanged = composer.changed(onEditPreset) | composer.changed(preset.ordinal());
                Function0 editAction = (Function0) ComposeStateUtils.remember(
                    composer,
                    editChanged,
                    () -> (Function0) (() -> HotmTreePlannerView.onFunctionExtra(onEditPreset, preset))
                );

                HotmTreePlannerViewSections.renderSection(
                    label,
                    description,
                    summary,
                    isInUse,
                    isModified,
                    hasErrors,
                    "tree",
                    (Function0) rememberedUse,
                    editAction,
                    composer,
                    1572864,
                    0
                );
                composer.endMovableGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static Unit composePlanDropdownItems(
        List choices,
        HotmPlanSettingState settingState,
        State observedConfigState,
        MutableState expandedState,
        ColumnScope columnScope,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            for (Object item : choices) {
                HotmTreePlannerView.HotmPlanChoice choice = (HotmTreePlannerView.HotmPlanChoice) item;
                boolean isSelected = isPlanChoiceSelected(
                    HotmTreePlannerViewComponents.bridgeReadObservedConfig(observedConfigState),
                    choice
                );
                boolean clickChanged = composer.changedInstance(settingState)
                    | composer.changed(observedConfigState)
                    | composer.changed(choice);
                Object rememberedClick = composer.rememberedValue();
                if (clickChanged || rememberedClick == Composer.Companion.getEmpty()) {
                    rememberedClick = (Function0) (() ->
                        HotmTreePlannerView.onContext(settingState, choice, observedConfigState, expandedState));
                    composer.updateRememberedValue(rememberedClick);
                }
                Function3 rowLambda = ComposableLambdaKt.rememberComposableLambda(
                    765162591,
                    true,
                    (Function3) (rowScope, innerComposer, innerChanged) ->
                        HotmTreePlannerView.composeContentSecondary(
                            choice,
                            isSelected,
                            (RowScope) rowScope,
                            (Composer) innerComposer,
                            ((Number) innerChanged).intValue()
                        ),
                    composer,
                    54
                );
                NebulaDropdownMenu.renderSection((Function0) rememberedClick, null, isSelected, null, rowLambda, composer, 24576, 10);
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static void renderTitledSectionGroup(String title, String subtitle, Function2 content, Composer composer, int idx) {
        composer = composer.startRestartGroup(-2054802151);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changed(title) ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            dirty |= composer.changed(subtitle) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            dirty |= composer.changedInstance(content) ? 256 : 128;
        }
        if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            MeasurePolicy outerPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)),
                Alignment.Companion.getStart(),
                composer,
                6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, outerPolicy, Modifier.Companion);

            Modifier headerModifier = ComposeLayout.paddingLTRB(Modifier.Companion, ComposeUnits.dp(4.0F), 0.0F, 0.0F, 0.0F, 14);
            MeasurePolicy headerPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)),
                Alignment.Companion.getStart(),
                composer,
                6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, headerPolicy, headerModifier);
            NebulaUiPrimitives.renderSection(title, null, composer, 14 & dirty, 2);
            HotmTreePlannerView.renderSectionAlt(
                subtitle,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                ThemeColors.INSTANCE.onSurface(composer, 6),
                TextUnitKt.getSp(12),
                null,
                null,
                0,
                composer,
                3072 | (14 & (dirty >> 3)),
                112
            );
            composer.endNode();
            content.invoke(composer, 14 & (dirty >> 6));
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, changed) ->
                HotmTreePlannerView.composeContentExtra(title, subtitle, content, idx, (Composer) recomposer, ((Number) changed).intValue()));
        }
    }

    private static boolean isCustomPlanSelected(HotmPlannerConfig config, HotmSavedPlan candidate) {
        if (config.getPreset() != HotmPresetPlanType.CUSTOM) {
            return false;
        }
        HotmSavedPlan activeSaved = config.getHotmSaved();
        String activeId = activeSaved != null ? activeSaved.getId() : null;
        return Objects.equals(activeId, candidate.getId());
    }

    private static boolean isPlanChoiceSelected(HotmPlannerConfig activeConfig, HotmTreePlannerView.HotmPlanChoice choice) {
        if (activeConfig.getPreset() != choice.getPreset()) {
            return false;
        }
        if (choice.getPreset() != HotmPresetPlanType.CUSTOM) {
            return true;
        }
        HotmSavedPlan activeSaved = activeConfig.getHotmSaved();
        String activeId = activeSaved != null ? activeSaved.getId() : null;
        return Objects.equals(activeId, choice.getCustomPlanId());
    }

    private static String resolvePresetDescription(HotmPresetPlanType preset) {
        return switch (preset) {
            case DWARVEN_COMMISSIONS -> "Recommended progression while running Dwarven commissions.";
            case MITHRIL_POWDER -> "Prioritizes the perks used for Mithril Powder grinding.";
            case GEMSTONE_POWDER -> "Prioritizes Great Explorer, Mole and Powder Buff for Gemstone Powder grinding.";
            case BALANCED -> "Spreads progression across every available powder type.";
            case CUSTOM -> "";
        };
    }

    private static int computeLibraryListDirty(
        Composer composer,
        HotmPlannerConfig config,
        Function1 onUsePreset,
        Function1 onEditPreset,
        Function1 onUseCustom,
        Function1 onEditCustom,
        Function0 onCreatePlan,
        Modifier modifier,
        int idx,
        int defaultFlags
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            boolean configChanged = (idx & 8) == 0 ? composer.changed(config) : composer.changedInstance(config);
            dirty |= configChanged ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            dirty |= composer.changedInstance(onUsePreset) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            dirty |= composer.changedInstance(onEditPreset) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            dirty |= composer.changedInstance(onUseCustom) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            dirty |= composer.changedInstance(onEditCustom) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            dirty |= composer.changedInstance(onCreatePlan) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            dirty |= 1572864;
        } else if ((idx & 1572864) == 0) {
            dirty |= composer.changed(modifier) ? 1048576 : 524288;
        }
        return dirty;
    }
}
