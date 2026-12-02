package zip.nebula.client.feature.inventoryqol.presets.ui;

import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.ProvidedValue;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.DensityKt;
import androidx.compose.ui.unit.Dp;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.presets.ui.inventory.PresetPagesFooterSections;
import zip.nebula.client.feature.inventoryqol.presets.ui.inventory.PresetPagesOverlayHandlers;
import zip.nebula.client.feature.inventoryqol.wardrobe.WardrobeCacheModel;
import zip.nebula.client.skyblock.wardrobe.WardrobeSlot;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class PresetPagesOverlayView {

    public static final RoundedCornerShape CORNER_SHAPE;

    public static final RoundedCornerShape CORNER_SHAPE_PRIMARY;

    public static final TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
            NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), 0L, TextUnitKt.getSp(8), null, null, null, null, null, 0L,
            null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(10), null, null, null, 0, 0, null, 16646141, null
    );

    public static final TextStyle textStylePrimary = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
            NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), 0L, TextUnitKt.getSp(7), null, null, null, null, null, 0L,
            null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(9), null, null, null, 0, 0, null, 16646141, null
    );

    public static final TextStyle textStyleSecondary = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
            NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, TextUnitKt.getSp(6), null, null, null, null, null, 0L,
            null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(8), null, null, null, 0, 0, null, 16646141, null
    );

    public static final TextStyle textStyleFallback = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
            NebulaTypography.INSTANCE.getMONO_STYLE(), 0L, TextUnitKt.getSp(5.5), null, null, null, null, null, 0L,
            null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(7), null, null, null, 0, 0, null, 16646141, null
    );

    private static int dirtyBit(Composer composer, Object target, int changed, int stabilityMask, int changedBit, int unchangedBit) {
        boolean isChanged = (changed & stabilityMask) == 0 ? composer.changed(target) : composer.changedInstance(target);
        return isChanged ? changedBit : unchangedBit;
    }

    @Composable
    @ComposableInferredTarget(scheme = "[0[0]]")
    public static final void renderSection(Function2 block, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(2106979316);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (primaryComposer.changedInstance(block) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Density density = (Density) primaryComposer.consume(localDensity);
            CompositionLocalKt.CompositionLocalProvider(
                    CompositionLocalsKt.getLocalDensity().provides(DensityKt.Density(density.getDensity() * 0.5F, density.getFontScale())),
                    block,
                    primaryComposer,
                    ProvidedValue.$stable | (112 & (dirty << 3))
            );
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> composeContent(block, changed, (Composer) composer, ((Number) number).intValue()));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionAlt(AbstractPresetOverlayFeature abstractPresetOverlayFeature, Composer composer, int changed) {
        PresetPagesOverlayViewSections.renderSectionAlt(abstractPresetOverlayFeature, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(
            AbstractPresetOverlayFeature abstractPresetOverlayFeature,
            List list,
            List primaryList,
            Composer primaryComposer,
            int changed
    ) {
        primaryComposer = primaryComposer.startRestartGroup(-1557726808);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | dirtyBit(primaryComposer, abstractPresetOverlayFeature, changed, 8, 4, 2);
        }
        if ((changed & 48) == 0) {
            dirty |= dirtyBit(primaryComposer, list, changed, 64, 32, 16);
        }
        if ((changed & 384) == 0) {
            dirty |= dirtyBit(primaryComposer, primaryList, changed, 512, 256, 128);
        }
        if (primaryComposer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, primaryComposer, 0, 3);
            final Composer scopeComposer = primaryComposer;
            CoroutineScope scope = (CoroutineScope) ComposeStateUtils.remember(
                    primaryComposer, () -> EffectsKt.createCompositionCoroutineScope(EmptyCoroutineContext.INSTANCE, scopeComposer)
            );
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Density density = (Density) primaryComposer.consume(localDensity);

            List<Integer> itemIds = buildCombinedSlotIdList(list, primaryList);
            Map<Integer, WardrobeSlot> slotLookup = buildSlotLookupMap(list, primaryList);

            boolean scrollEffectChanged = primaryComposer.changedInstance(itemIds)
                    | primaryComposer.changedInstance(slotLookup)
                    | primaryComposer.changed(lazyListState);
            Function2 scrollEffect = (Function2) ComposeStateUtils.remember(
                    primaryComposer,
                    scrollEffectChanged,
                    () -> new PresetPagesOverlayHandlers.ScrollToEquippedSlotTask(itemIds, lazyListState, slotLookup, null)
            );
            EffectsKt.LaunchedEffect(abstractPresetOverlayFeature.getVisiblePageCount(), scrollEffect, primaryComposer, 0);

            Modifier rowContainerMod = ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(88.0F)
            );
            boolean pointerChanged = primaryComposer.changed(density)
                    | primaryComposer.changedInstance(scope)
                    | primaryComposer.changed(lazyListState);
            PointerInputEventHandler scrollHandler = (PointerInputEventHandler) ComposeStateUtils.remember(
                    primaryComposer, pointerChanged, () -> new DensityHolder(density, scope, lazyListState)
            );
            Modifier inputMod = SuspendingPointerInputFilterKt.pointerInput(rowContainerMod, Unit.INSTANCE, scrollHandler);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, boxPolicy, inputMod);

            PaddingValues contentPadding = ComposeUiReflectBridge.PaddingKt_PaddingValues_a9UjIt4$default(
                    0.0F, ComposeUnits.dp(1.0F), 0.0F, 0.0F, 13, null
            );
            boolean featureChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && primaryComposer.changedInstance(abstractPresetOverlayFeature));
            boolean rowContentChanged = primaryComposer.changedInstance(itemIds)
                    | primaryComposer.changedInstance(slotLookup)
                    | featureChanged;
            Function1 rowContent = (Function1) ComposeStateUtils.remember(
                    primaryComposer,
                    rowContentChanged,
                    () -> (Function1) lazyListScope -> PresetPagesOverlayHandlers.populateLazyRowItems(
                            itemIds, slotLookup, abstractPresetOverlayFeature, (LazyListScope) lazyListScope
                    )
            );
            LazyDslKt.LazyRow(
                    null, lazyListState, contentPadding, false, ComposeLayout.spacedBy(ComposeUnits.dp(3.0F)),
                    null, null, false, null, null, rowContent, primaryComposer, 12607872, 0, 873
            );
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> {
                renderSection(abstractPresetOverlayFeature, list, primaryList, (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                return Unit.INSTANCE;
            });
        }
    }

    private static List<Integer> buildCombinedSlotIdList(List pinnedSlots, List unpinnedSlots) {
        List<Integer> ids = new ArrayList<>(pinnedSlots.size() + unpinnedSlots.size() + 1);
        for (Object item : pinnedSlots) {
            ids.add(((WardrobeSlot) item).getSlotNumber());
        }
        if (!pinnedSlots.isEmpty() && !unpinnedSlots.isEmpty()) {
            ids.add(-1);
        }
        for (Object item : unpinnedSlots) {
            ids.add(((WardrobeSlot) item).getSlotNumber());
        }
        return ids;
    }

    private static Map<Integer, WardrobeSlot> buildSlotLookupMap(List pinnedSlots, List unpinnedSlots) {
        List combined = CollectionsKt.plus(pinnedSlots, unpinnedSlots);
        int capacity = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(combined, 10)), 16);
        Map<Integer, WardrobeSlot> map = new LinkedHashMap<>(capacity);
        for (Object item : combined) {
            WardrobeSlot slot = (WardrobeSlot) item;
            map.put(slot.getSlotNumber(), slot);
        }
        return map;
    }

    static final boolean matchesAbstractPresetOverlayFeature(
            AbstractPresetOverlayFeature abstractPresetOverlayFeature,
            WardrobeSlot wardrobeSlot,
            String label
    ) {
        if (StringsKt.isBlank(label)) {
            return true;
        }
        String query = StringsKt.trim(label).toString();
        if (StringsKt.contains(abstractPresetOverlayFeature.resolveSlotDisplayName(wardrobeSlot), query, true)) {
            return true;
        }
        Iterable armorItems = wardrobeSlot.getArmorItems();
        if (armorItems instanceof Collection && ((Collection) armorItems).isEmpty()) {
            return false;
        }
        for (Object entry : armorItems) {
            ItemStack stack = (ItemStack) entry;
            if (!stack.isEmpty() && StringsKt.contains(stack.getHoverName().getString(), query, true)) {
                return true;
            }
        }
        return false;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(
            AbstractPresetOverlayFeature abstractPresetOverlayFeature,
            int changed,
            Composer primaryComposer,
            int primaryChanged
    ) {
        primaryComposer = primaryComposer.startRestartGroup(475929536);
        int dirty = primaryChanged;
        if ((primaryChanged & 6) == 0) {
            dirty = primaryChanged | dirtyBit(primaryComposer, abstractPresetOverlayFeature, primaryChanged, 8, 4, 2);
        }
        if ((primaryChanged & 48) == 0) {
            dirty |= primaryComposer.changed(changed) ? 32 : 16;
        }
        if (primaryComposer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            boolean isEditModeActive = abstractPresetOverlayFeature.isEditModeActive();
            WardrobeCacheModel cachedPages = abstractPresetOverlayFeature.getCachedPages();
            Modifier rowMod = ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(16.0F)
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), primaryComposer, 48
            );
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            String backTooltip = abstractPresetOverlayFeature.getSearchQuery();
            if (backTooltip == null) {
                primaryComposer.startReplaceGroup(-501225463);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-501225462);
                renderSection(
                        ComposableLambdaKt.rememberComposableLambda(
                                -2059127455,
                                true,
                                (Function2) (composer, number) -> PresetPagesOverlayHandlers.composeHeaderBackButton(
                                        backTooltip, abstractPresetOverlayFeature, (Composer) composer, ((Number) number).intValue()
                                ),
                                primaryComposer,
                                54
                        ),
                        primaryComposer,
                        6
                );
                SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(3.0F)), primaryComposer, 6);
                primaryComposer.endReplaceGroup();
            }

            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    abstractPresetOverlayFeature.getOverlayTitle(),
                    null,
                    ThemeColors.INSTANCE.onBackground(primaryComposer, 6),
                    null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                    textStyle, primaryComposer, 0, 12607488, 114682
            );
            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(5.0F)), primaryComposer, 6);

            String statusLabel = resolveHeaderStatusText(abstractPresetOverlayFeature, cachedPages, isEditModeActive, changed);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    statusLabel,
                    null,
                    ThemeColors.INSTANCE.onSurface(primaryComposer, 6),
                    null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                    textStyleSecondary, primaryComposer, 0, 12610560, 106490
            );
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), primaryComposer, 0);

            int childFlags = AbstractPresetOverlayFeature.COUNT | (14 & dirty);
            if (isEditModeActive) {
                primaryComposer.startReplaceGroup(-708881398);
                renderSectionSecondary(abstractPresetOverlayFeature, primaryComposer, childFlags);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-708880499);
                renderSectionPrimary(abstractPresetOverlayFeature, primaryComposer, childFlags);
                primaryComposer.endReplaceGroup();
            }

            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(4.0F)), primaryComposer, 6);
            if (!isEditModeActive) {
                primaryComposer.startReplaceGroup(-500381952);
                renderSection(
                        ComposableLambdaKt.rememberComposableLambda(
                                1961232931,
                                true,
                                (Function2) (composer, number) -> PresetPagesOverlayHandlers.composeHeaderRecacheButton(
                                        abstractPresetOverlayFeature, (Composer) composer, ((Number) number).intValue()
                                ),
                                primaryComposer,
                                54
                        ),
                        primaryComposer,
                        6
                );
                SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(3.0F)), primaryComposer, 6);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-500253178);
                primaryComposer.endReplaceGroup();
            }

            renderSection(
                    ComposableLambdaKt.rememberComposableLambda(
                            1869082037,
                            true,
                            (Function2) (composer, number) -> PresetPagesOverlayHandlers.composeHeaderEditToggleButton(
                                    isEditModeActive, abstractPresetOverlayFeature, (Composer) composer, ((Number) number).intValue()
                            ),
                            primaryComposer,
                            54
                    ),
                    primaryComposer,
                    6
            );
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> {
                renderSection(abstractPresetOverlayFeature, changed, (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(primaryChanged | 1));
                return Unit.INSTANCE;
            });
        }
    }

    private static String resolveHeaderStatusText(
            AbstractPresetOverlayFeature feature,
            WardrobeCacheModel cachedPages,
            boolean isEditModeActive,
            int matchingCount
    ) {
        if (isEditModeActive) {
            return "Page " + feature.getActiveSlotIndex() + " of " + cachedPages.getCountState();
        }
        if (feature.isScanningPages() && cachedPages.getCountState() > 0) {
            return "Reading pages " + cachedPages.getStateList().size() + "/" + cachedPages.getCountState();
        }
        return matchingCount == 1 ? "1 set" : matchingCount + " sets";
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionPrimary(AbstractPresetOverlayFeature abstractPresetOverlayFeature, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-96407386);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | dirtyBit(primaryComposer, abstractPresetOverlayFeature, changed, 8, 4, 2);
        }
        if (primaryComposer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            FocusRequester focusRequester = (FocusRequester) ComposeStateUtils.remember(primaryComposer, FocusRequester::new);
            boolean featureChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && primaryComposer.changedInstance(abstractPresetOverlayFeature));
            Function2 focusTask = (Function2) ComposeStateUtils.remember(
                    primaryComposer,
                    featureChanged,
                    () -> new PresetPagesOverlayHandlers.SearchFocusTask(abstractPresetOverlayFeature, focusRequester, null)
            );
            EffectsKt.LaunchedEffect(abstractPresetOverlayFeature.getTotalSlotCount(), focusTask, primaryComposer, 0);
            renderSection(
                    ComposableLambdaKt.rememberComposableLambda(
                            -342193107,
                            true,
                            (Function2) (composer, number) -> PresetPagesOverlayHandlers.composeSearchSetsField(
                                    abstractPresetOverlayFeature, focusRequester, (Composer) composer, ((Number) number).intValue()
                            ),
                            primaryComposer,
                            54
                    ),
                    primaryComposer,
                    6
            );
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> {
                renderSectionPrimary(abstractPresetOverlayFeature, (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionSecondary(AbstractPresetOverlayFeature abstractPresetOverlayFeature, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(1282427709);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | dirtyBit(primaryComposer, abstractPresetOverlayFeature, changed, 8, 4, 2);
        }
        if (primaryComposer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            int pageCount = abstractPresetOverlayFeature.getCachedPages().getCountState();
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)), Alignment.Companion.getTop(), primaryComposer, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, rowPolicy, Modifier.Companion);
            primaryComposer.startReplaceGroup(679629860);
            boolean featureChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && primaryComposer.changedInstance(abstractPresetOverlayFeature));
            for (int pageNum = 1; pageNum <= pageCount; pageNum++) {
                boolean active = pageNum == abstractPresetOverlayFeature.getActiveSlotIndex();
                boolean clickable = !active && !abstractPresetOverlayFeature.isBindingKeyActive();
                MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                        primaryComposer, InteractionSourceKt::MutableInteractionSource
                );
                State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, primaryComposer, 6);
                long chipBgTarget;
                if (active) {
                    primaryComposer.startReplaceGroup(679641067);
                    chipBgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(primaryComposer, 6), 0.2F);
                    primaryComposer.endReplaceGroup();
                } else if (matchesSnakeMessage(hoveredState) && clickable) {
                    primaryComposer.startReplaceGroup(679643659);
                    chipBgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(primaryComposer, 6), 0.1F);
                    primaryComposer.endReplaceGroup();
                } else {
                    primaryComposer.startReplaceGroup(679645804);
                    chipBgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(primaryComposer, 6), 0.05F);
                    primaryComposer.endReplaceGroup();
                }
                State animatedBg = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                        chipBgTarget, ComposeInteraction.tween(120, 0, null, 6), null, null, primaryComposer, 48, 12
                );
                Modifier chipMod = ComposeGraphics.backgroundDefault(
                        ClipKt.clip(ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(14.0F)), CORNER_SHAPE_PRIMARY),
                        computeTimestamp(animatedBg),
                        null,
                        2
                );
                long borderColor;
                if (active) {
                    primaryComposer.startReplaceGroup(679653062);
                    borderColor = ThemeColors.INSTANCE.primary(primaryComposer, 6);
                    primaryComposer.endReplaceGroup();
                } else {
                    primaryComposer.startReplaceGroup(679654048);
                    borderColor = ThemeColors.INSTANCE.divider(primaryComposer, 6);
                    primaryComposer.endReplaceGroup();
                }
                chipMod = ComposeGraphics.border(chipMod, ComposeUnits.dp(0.5F), borderColor, CORNER_SHAPE_PRIMARY);

                final int capturedPage = pageNum;
                Function0 onPageClick = (Function0) ComposeStateUtils.remember(
                        primaryComposer,
                        featureChanged | primaryComposer.changed(pageNum),
                        () -> (Function0) () -> {
                            abstractPresetOverlayFeature.beginKeybindCapture(capturedPage);
                            return Unit.INSTANCE;
                        }
                );
                chipMod = ComposeInteraction.pointerHoverIcon(
                        ComposeInteraction.clickable(chipMod, interactionSource, null, clickable, null, null, onPageClick, 24),
                        clickable ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(),
                        false,
                        2
                );
                MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
                ComposeLayoutHelpers.beginLayoutNode(primaryComposer, boxPolicy, chipMod);
                long textColor;
                if (active) {
                    primaryComposer.startReplaceGroup(-1338690210);
                    textColor = ThemeColors.INSTANCE.primary(primaryComposer, 6);
                    primaryComposer.endReplaceGroup();
                } else {
                    primaryComposer.startReplaceGroup(-1338689218);
                    textColor = ThemeColors.INSTANCE.onSurface(primaryComposer, 6);
                    primaryComposer.endReplaceGroup();
                }
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        String.valueOf(pageNum), null, textColor, null, 0L, null, null, null, 0L, null, null, 0L,
                        0, false, 1, 0, null,
                        textStyleSecondary, primaryComposer, 0, 12607488, 114682
                );
                primaryComposer.endNode();
            }
            primaryComposer.endReplaceGroup();
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> {
                renderSectionSecondary(abstractPresetOverlayFeature, (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionFallback(AbstractPresetOverlayFeature abstractPresetOverlayFeature, Composer primaryComposer, int changed) {
        PresetPagesFooterSections.renderEmptyPagesPlaceholder(abstractPresetOverlayFeature, primaryComposer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionAlt(AbstractPresetOverlayFeature abstractPresetOverlayFeature, WardrobeSlot wardrobeSlot, Composer composer, int changed) {
        PresetPagesOverlayViewSections.renderSectionAlt(abstractPresetOverlayFeature, wardrobeSlot, composer, changed);
    }

    static final Modifier transformModifier(Modifier modifier, float dimension, long colorValue) {
        return DrawModifierKt.drawBehind(
                modifier,
                drawScope -> PresetPagesOverlayHandlers.drawCardBorderStroke(dimension, colorValue, (DrawScope) drawScope)
        );
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(
            AbstractPresetOverlayFeature abstractPresetOverlayFeature,
            WardrobeSlot wardrobeSlot,
            int changed,
            boolean enabled,
            Composer composer,
            int primaryChanged
    ) {
        PresetPagesOverlayViewSections.renderSection(abstractPresetOverlayFeature, wardrobeSlot, changed, enabled, composer, primaryChanged);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionAlt(
            AbstractPresetOverlayFeature abstractPresetOverlayFeature,
            WardrobeSlot wardrobeSlot,
            boolean enabled,
            boolean primaryEnabled,
            Composer primaryComposer,
            int changed
    ) {
        PresetPagesFooterSections.renderSlotLabelPill(
                abstractPresetOverlayFeature, wardrobeSlot, enabled, primaryEnabled, primaryComposer, changed
        );
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionExtra(AbstractPresetOverlayFeature abstractPresetOverlayFeature, Composer primaryComposer, int changed) {
        PresetPagesFooterSections.renderBrowseFooter(abstractPresetOverlayFeature, primaryComposer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionAux(AbstractPresetOverlayFeature abstractPresetOverlayFeature, Composer primaryComposer, int changed) {
        PresetPagesFooterSections.renderEditContextFooter(abstractPresetOverlayFeature, primaryComposer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionNext(AbstractPresetOverlayFeature abstractPresetOverlayFeature, Composer primaryComposer, int changed) {
        PresetPagesFooterSections.renderRecachingBannerPill(abstractPresetOverlayFeature, primaryComposer, changed);
    }

    static final boolean matchesSnakeMessage(State state) {
        return (Boolean) state.getValue();
    }

    static final long computeTimestamp(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final boolean matchesSnakeMessagePrimary(State state) {
        return (Boolean) state.getValue();
    }

    static final long computeTimestampPrimary(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final long computeTimestampSecondary(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final float resolveRatioForSnakeMessage(State state) {
        return ComposeUnits.dpUnbox((Dp) state.getValue());
    }

    static final boolean matchesSnakeMessageSecondary(State state) {
        return (Boolean) state.getValue();
    }

    static final long computeTimestampFallback(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit composeContent(Function2 block, int changed, Composer composer, int primaryChanged) {
        renderSection(block, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(AbstractPresetOverlayFeature abstractPresetOverlayFeature, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(abstractPresetOverlayFeature, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimary(AbstractPresetOverlayFeature abstractPresetOverlayFeature, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(abstractPresetOverlayFeature, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onAbstractPresetOverlayFeatureExtra(AbstractPresetOverlayFeature abstractPresetOverlayFeature, WardrobeSlot wardrobeSlot) {
        abstractPresetOverlayFeature.triggerSlotSwap(wardrobeSlot.getSlotNumber());
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(
            AbstractPresetOverlayFeature abstractPresetOverlayFeature,
            WardrobeSlot wardrobeSlot,
            int changed,
            Composer composer,
            int primaryChanged
    ) {
        renderSectionAlt(abstractPresetOverlayFeature, wardrobeSlot, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onAbstractPresetOverlayFeature(AbstractPresetOverlayFeature abstractPresetOverlayFeature, WardrobeSlot wardrobeSlot, int changed) {
        abstractPresetOverlayFeature.openSlotActionMenu(wardrobeSlot, changed);
        return Unit.INSTANCE;
    }

    public static final Unit onResourceId(Identifier identifier, GuiGraphicsExtractor graphics, float dimension, float primaryDimension) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, identifier, 0, 0, 16, 16, 0.4F);
        return Unit.INSTANCE;
    }

    public static final ItemStack transformItemStack(ItemStack stack) {
        return stack;
    }

    public static final Unit composeContent(
            AbstractPresetOverlayFeature abstractPresetOverlayFeature,
            WardrobeSlot wardrobeSlot,
            int changed,
            boolean enabled,
            int primaryChanged,
            Composer composer,
            int secondaryChanged
    ) {
        renderSection(
                abstractPresetOverlayFeature, wardrobeSlot, changed, enabled, composer,
                RecomposeScopeImplKt.updateChangedFlags(primaryChanged | 1)
        );
        return Unit.INSTANCE;
    }

    public static final boolean matchesSnakeMessageFallback(State state) {
        return matchesSnakeMessagePrimary(state);
    }

    @Composable
    public static final void processAbstractPresetOverlayFeature(
            AbstractPresetOverlayFeature abstractPresetOverlayFeature,
            WardrobeSlot wardrobeSlot,
            Composer composer,
            int changed
    ) {
        renderSectionAlt(abstractPresetOverlayFeature, wardrobeSlot, composer, changed);
    }

    static {
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(4.0F));
        CORNER_SHAPE_PRIMARY = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(3.0F));
    }
}
