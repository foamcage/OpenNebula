package zip.nebula.client.feature.inventoryqol.presets.ui;

import androidx.compose.animation.core.InfiniteRepeatableSpec;
import androidx.compose.animation.core.InfiniteTransition;
import androidx.compose.animation.core.InfiniteTransitionKt;
import androidx.compose.animation.core.RepeatMode;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.ArrayList;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;
import zip.nebula.client.feature.inventoryqol.presets.ui.inventory.PresetPagesOverlayHandlers;
import zip.nebula.client.feature.inventoryqol.wardrobe.WardrobeSlotStatus;
import zip.nebula.client.skyblock.wardrobe.WardrobeSlot;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.InventoryPanelModifiers;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

/** Extracted helper routines for {@link PresetPagesOverlayView}. */
final class PresetPagesOverlayViewSections {

    private PresetPagesOverlayViewSections() {
    }

    private static int dirtyBit(Composer composer, Object target, int changed, int stabilityMask, int changedBit, int unchangedBit) {
        boolean isChanged = (changed & stabilityMask) == 0 ? composer.changed(target) : composer.changedInstance(target);
        return isChanged ? changedBit : unchangedBit;
    }

    private static boolean isContextMenuOpenForSlot(AbstractPresetOverlayFeature feature, WardrobeSlot slot, boolean editMode) {
        if (!editMode) {
            return false;
        }
        Integer contextSlot = feature.getContextMenuSlotIndex();
        return contextSlot != null && contextSlot == slot.getSlotNumber();
    }

    static void renderSectionAlt(AbstractPresetOverlayFeature feature, WardrobeSlot wardrobeSlot, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1831793341);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | dirtyBit(composer2, feature, idx, 8, 4, 2);
        }
        if ((idx & 48) == 0) {
            dirty |= dirtyBit(composer2, wardrobeSlot, idx, 64, 32, 16);
        }
        if (composer2.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            boolean editMode = feature.isEditModeActive();
            boolean isEquipped = wardrobeSlot.getStatus() == WardrobeSlotStatus.EQUIPPED;
            Integer renamingSlot = feature.getRenamingSlotIndex();
            boolean isRenaming = renamingSlot != null && renamingSlot == wardrobeSlot.getSlotNumber();
            boolean hasContextMenu = isContextMenuOpenForSlot(feature, wardrobeSlot, editMode);

            MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                    composer2, InteractionSourceKt::MutableInteractionSource
            );
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            Boolean isHoveredBoxed = PresetPagesOverlayView.matchesSnakeMessagePrimary(hoveredState);
            boolean featureChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && composer2.changedInstance(feature));
            boolean slotChanged = (dirty & 112) == 32 || ((dirty & 64) != 0 && composer2.changedInstance(wardrobeSlot));
            boolean taskKeyChanged = composer2.changed(hoveredState) | featureChanged | slotChanged;
            Function2 hoverTask = (Function2) ComposeStateUtils.remember(
                    composer2,
                    taskKeyChanged,
                    () -> new PresetPagesOverlayHandlers.SlotHoverSyncTask(feature, wardrobeSlot, hoveredState, null)
            );
            EffectsKt.LaunchedEffect(isHoveredBoxed, hoverTask, composer2, 0);

            long primaryColor = ThemeColors.INSTANCE.primary(composer2, 6);
            boolean interactiveHover = PresetPagesOverlayView.matchesSnakeMessagePrimary(hoveredState) && !editMode;
            long borderColorTarget;
            if (isEquipped || hasContextMenu) {
                composer2.startReplaceGroup(-583169117);
                composer2.endReplaceGroup();
                borderColorTarget = primaryColor;
            } else if (interactiveHover) {
                composer2.startReplaceGroup(-583167952);
                composer2.endReplaceGroup();
                borderColorTarget = ComposeGraphics.colorWithAlpha(primaryColor, 0.45F);
            } else {
                composer2.startReplaceGroup(-583166300);
                borderColorTarget = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
            }
            State borderState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    borderColorTarget, ComposeInteraction.tween(120, 0, null, 6), null, null, composer2, 48, 12
            );
            long fillColorTarget;
            if (isEquipped) {
                composer2.startReplaceGroup(-583162192);
                composer2.endReplaceGroup();
                fillColorTarget = ComposeGraphics.colorWithAlpha(primaryColor, 0.14F);
            } else if (interactiveHover) {
                composer2.startReplaceGroup(-583160208);
                fillColorTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.06F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-583158744);
                composer2.endReplaceGroup();
                fillColorTarget = ComposeGraphics.colorTransparent();
            }
            State fillState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    fillColorTarget, ComposeInteraction.tween(120, 0, null, 6), null, null, composer2, 48, 12
            );
            float liftDpTarget = ComposeUnits.dp(interactiveHover ? 1.0F : 0.0F);
            State liftState = ComposeUiReflectBridge.AnimateAsStateKt_animateDpAsState_AjpBEmI(
                    liftDpTarget, ComposeInteraction.tween(120, 0, null, 6), null, null, composer2, 48, 12
            );
            Float pulseAlpha;
            if (isRenaming) {
                composer2.startReplaceGroup(-897817053);
                InfiniteTransition infiniteTransition = InfiniteTransitionKt.rememberInfiniteTransition(null, composer2, 0, 1);
                float animatedAlpha = ((Number) InfiniteTransitionKt.animateFloat(
                        infiniteTransition,
                        0.25F,
                        1.0F,
                        ComposeUiReflectBridge.AnimationSpecKt_infiniteRepeatable_9IiC70o$default(
                                ComposeInteraction.tween(450, 0, null, 6), RepeatMode.Reverse, 0L, 4, null
                        ),
                        null,
                        composer2,
                        432 | InfiniteTransition.$stable | (InfiniteRepeatableSpec.$stable << 9),
                        8
                ).getValue()).floatValue();
                composer2.endReplaceGroup();
                pulseAlpha = animatedAlpha;
            } else {
                composer2.startReplaceGroup(-897655296);
                composer2.endReplaceGroup();
                pulseAlpha = null;
            }

            float liftAmount = PresetPagesOverlayView.resolveRatioForSnakeMessage(liftState);
            Modifier cardMod = ComposeUiReflectBridge.OffsetKt_offset_VpY3zN4$default(
                    Modifier.Companion, 0.0F, ComposeUnits.dp(-liftAmount), 1, null
            );
            cardMod = ClipKt.clip(ComposeLayout.sizeWH(cardMod, ComposeUnits.dp(22.0F), ComposeUnits.dp(87.0F)), PresetPagesOverlayView.CORNER_SHAPE);
            cardMod = ComposeGraphics.backgroundDefault(cardMod, ThemeColors.INSTANCE.surfaceVariant(composer2, 6), null, 2);
            cardMod = ComposeGraphics.backgroundDefault(cardMod, PresetPagesOverlayView.computeTimestampSecondary(fillState), null, 2);

            float strokeDp = ComposeUnits.dp(!isEquipped && !hasContextMenu && !isRenaming ? 0.5F : 1.0F);
            long strokeColor = pulseAlpha != null
                    ? ComposeGraphics.colorWithAlpha(primaryColor, pulseAlpha.floatValue())
                    : PresetPagesOverlayView.computeTimestampPrimary(borderState);
            Modifier hoverableCard = ComposeInteraction.hoverable(
                    PresetPagesOverlayView.transformModifier(cardMod, strokeDp, strokeColor), interactionSource, false, 2
            );

            Modifier clickMod;
            if (editMode) {
                composer2.startReplaceGroup(-583133307);
                composer2.endReplaceGroup();
                clickMod = Modifier.Companion;
            } else {
                composer2.startReplaceGroup(-583130817);
                boolean clickChanged = featureChanged | slotChanged;
                Object cachedClick = composer2.rememberedValue();
                if (clickChanged || cachedClick == Composer.Companion.getEmpty()) {
                    cachedClick = (Function0) () -> PresetPagesOverlayView.onAbstractPresetOverlayFeatureExtra(feature, wardrobeSlot);
                    composer2.updateRememberedValue(cachedClick);
                }
                clickMod = ComposeInteraction.pointerHoverIcon(
                        ComposeInteraction.clickable(Modifier.Companion, interactionSource, null, false, null, null, (Function0) cachedClick, 28),
                        PointerIcon.Companion.getHand(),
                        false,
                        2
                );
                composer2.endReplaceGroup();
            }

            Modifier outerColumnMod = ComposeLayout.paddingAll(hoverableCard.then(clickMod), ComposeUnits.dp(2.0F));
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy outerPolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 0);
            ComposeLayoutHelpers.beginLayoutNode(composer2, outerPolicy, outerColumnMod);

            Modifier innerColumnMod = ComposeGraphics.background(
                    Modifier.Companion,
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F),
                    PresetPagesOverlayView.CORNER_SHAPE_PRIMARY
            );
            MeasurePolicy innerPolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 0);
            ComposeLayoutHelpers.beginLayoutNode(composer2, innerPolicy, innerColumnMod);
            composer2.startReplaceGroup(-962083988);
            int childFlags = AbstractPresetOverlayFeature.COUNT | (14 & dirty) | (WardrobeSlot.COMPOSE_STABILITY << 3) | (112 & dirty);
            for (int armorIdx = 0; armorIdx < 4; armorIdx++) {
                PresetPagesOverlayView.renderSection(feature, wardrobeSlot, armorIdx, editMode, composer2, childFlags);
            }
            composer2.endReplaceGroup();
            composer2.endNode();

            SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(1.0F)), composer2, 6);
            PresetPagesOverlayView.renderSectionAlt(feature, wardrobeSlot, editMode, hasContextMenu, composer2, childFlags);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> PresetPagesOverlayView.composeContentAlt(
                    feature, wardrobeSlot, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    static void renderSectionAlt(AbstractPresetOverlayFeature feature, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-2074424525);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | dirtyBit(composer2, feature, idx, 8, 4, 2);
        }
        if (composer2.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            if (feature.isRecachingPages()) {
                composer2.startReplaceGroup(1103458259);
                PresetPagesOverlayView.renderSectionNext(feature, composer2, AbstractPresetOverlayFeature.COUNT | (14 & dirty));
                composer2.endReplaceGroup();
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope((composer, number) -> PresetPagesOverlayView.composeContentAlt(
                            feature, idx, (Composer) composer, ((Number) number).intValue()
                    ));
                }
                return;
            }
            composer2.startReplaceGroup(1103485167);
            composer2.endReplaceGroup();

            boolean isEditModeActive = feature.isEditModeActive();
            List<WardrobeSlot> sortedSlots = sortSlotsByNumber(feature);
            List<WardrobeSlot> matchingSlots = filterSlotsForMode(feature, sortedSlots, isEditModeActive);
            List<WardrobeSlot> pinnedSlots = filterPinnedSlots(feature, matchingSlots, isEditModeActive);
            List<WardrobeSlot> unpinnedSlots = filterUnpinnedSlots(matchingSlots, pinnedSlots);
            List<WardrobeSlot> combinedSlots = CollectionsKt.plus(pinnedSlots, unpinnedSlots);

            long containerSize = feature.getContainerSize();
            int panelWidth = Math.min(232, (int) (containerSize >> 32) - 8);
            boolean showFooter = isEditModeActive || 133 <= (int) (containerSize & 4294967295L);

            RoundedCornerShape cornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F));
            Modifier panelMod = ComposeLayout.width(Modifier.Companion, ComposeUnits.dp((float) panelWidth));
            panelMod = InventoryPanelModifiers.inventoryPanelBackground(panelMod, ComposeUnits.dp(6.0F), composer2, 48);
            panelMod = ComposeGraphics.border(panelMod, ComposeUnits.dp(0.5F), ThemeColors.INSTANCE.divider(composer2, 6), cornerShape);

            boolean featureChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && composer2.changedInstance(feature));
            Object rememberedHandler = composer2.rememberedValue();
            if (featureChanged || rememberedHandler == Composer.Companion.getEmpty()) {
                rememberedHandler = new PresetPagesOverlayHandlers.BackgroundFocusTapHandler(feature);
                composer2.updateRememberedValue(rememberedHandler);
            }
            Modifier inputMod = SuspendingPointerInputFilterKt.pointerInput(panelMod, Unit.INSTANCE, (PointerInputEventHandler) rememberedHandler);
            Modifier paddedMod = ComposeLayout.paddingAll(inputMod, ComposeUnits.dp(5.0F));

            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, paddedMod);
            int featureFlags = AbstractPresetOverlayFeature.COUNT | (14 & dirty);
            PresetPagesOverlayView.renderSection(feature, matchingSlots.size(), composer2, featureFlags);
            SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(3.0F)), composer2, 6);
            if (combinedSlots.isEmpty()) {
                composer2.startReplaceGroup(1848622701);
                PresetPagesOverlayView.renderSectionFallback(feature, composer2, featureFlags);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1848623415);
                PresetPagesOverlayView.renderSection(feature, pinnedSlots, unpinnedSlots, composer2, featureFlags);
                composer2.endReplaceGroup();
            }
            if (showFooter) {
                composer2.startReplaceGroup(1472799317);
                SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(2.0F)), composer2, 6);
                if (isEditModeActive) {
                    composer2.startReplaceGroup(1848626988);
                    PresetPagesOverlayView.renderSectionAux(feature, composer2, featureFlags);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(1848627660);
                    PresetPagesOverlayView.renderSectionExtra(feature, composer2, featureFlags);
                    composer2.endReplaceGroup();
                }
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1472906949);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> PresetPagesOverlayView.composeContentPrimary(
                    feature, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    private static List<WardrobeSlot> sortSlotsByNumber(AbstractPresetOverlayFeature feature) {
        return CollectionsKt.sortedWith(
                feature.getCachedPages().getSnapshotStateMap().values(),
                (first, second) -> ComparisonsKt.compareValues(
                        ((WardrobeSlot) first).getSlotNumber(),
                        ((WardrobeSlot) second).getSlotNumber()
                )
        );
    }

    private static List<WardrobeSlot> filterSlotsForMode(
            AbstractPresetOverlayFeature feature,
            List<WardrobeSlot> sortedSlots,
            boolean isEditModeActive
    ) {
        List<WardrobeSlot> filtered = new ArrayList<>();
        for (WardrobeSlot slot : sortedSlots) {
            if (isEditModeActive) {
                if (slot.getPage() == feature.getActiveSlotIndex() && slot.getStatus() != WardrobeSlotStatus.LOCKED) {
                    filtered.add(slot);
                }
            } else if (slot.getStatus() != WardrobeSlotStatus.LOCKED
                    && slot.getStatus() != WardrobeSlotStatus.EMPTY
                    && PresetPagesOverlayView.matchesAbstractPresetOverlayFeature(feature, slot, feature.getSlotNameDraft())) {
                filtered.add(slot);
            }
        }
        return filtered;
    }

    private static List<WardrobeSlot> filterPinnedSlots(
            AbstractPresetOverlayFeature feature,
            List<WardrobeSlot> matchingSlots,
            boolean isEditModeActive
    ) {
        if (isEditModeActive) {
            return CollectionsKt.emptyList();
        }
        List<WardrobeSlot> pinned = new ArrayList<>();
        for (WardrobeSlot slot : matchingSlots) {
            if (feature.isSlotPinned(slot.getSlotNumber())) {
                pinned.add(slot);
            }
        }
        return pinned;
    }

    private static List<WardrobeSlot> filterUnpinnedSlots(List<WardrobeSlot> matchingSlots, List<WardrobeSlot> pinnedSlots) {
        if (pinnedSlots.isEmpty()) {
            return matchingSlots;
        }
        List<WardrobeSlot> unpinned = new ArrayList<>();
        for (WardrobeSlot slot : matchingSlots) {
            if (!pinnedSlots.contains(slot)) {
                unpinned.add(slot);
            }
        }
        return unpinned;
    }

    static void renderSection(
            AbstractPresetOverlayFeature feature,
            WardrobeSlot wardrobeSlot,
            int armorIdx,
            boolean editMode,
            Composer composer2,
            int changed
    ) {
        composer2 = composer2.startRestartGroup(863567514);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | dirtyBit(composer2, feature, changed, 8, 4, 2);
        }
        if ((changed & 48) == 0) {
            dirty |= dirtyBit(composer2, wardrobeSlot, changed, 64, 32, 16);
        }
        if ((changed & 384) == 0) {
            dirty |= composer2.changed(armorIdx) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            dirty |= composer2.changed(editMode) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((dirty & 1171) != 1170, dirty & 1)) {
            ItemStack stack = (ItemStack) wardrobeSlot.getArmorItems().get(armorIdx);
            Object rememberedSource = composer2.rememberedValue();
            if (rememberedSource == Composer.Companion.getEmpty()) {
                rememberedSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(rememberedSource);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedSource;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            int itemTint = CustomInventoryFeature.INSTANCE.resolveCountForItemStackPrimary(stack);

            long highlightTarget;
            if (!PresetPagesOverlayView.matchesSnakeMessageSecondary(hoveredState) || (!editMode && stack.isEmpty())) {
                composer2.startReplaceGroup(959709674);
                highlightTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.0F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(959708045);
                highlightTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.16F);
                composer2.endReplaceGroup();
            }
            State highlightState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    highlightTarget, ComposeInteraction.tween(120, 0, null, 6), null, null, composer2, 48, 12
            );

            Modifier slotMod = ComposeInteraction.hoverable(
                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(18.0F)), interactionSource, false, 2
            );
            Modifier clickMod;
            if (!editMode) {
                composer2.startReplaceGroup(959716994);
                composer2.endReplaceGroup();
                clickMod = Modifier.Companion;
            } else {
                composer2.startReplaceGroup(959714996);
                boolean featureChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && composer2.changedInstance(feature));
                boolean slotChanged = (dirty & 112) == 32 || ((dirty & 64) != 0 && composer2.changedInstance(wardrobeSlot));
                boolean clickKeyChanged = featureChanged | slotChanged | ((dirty & 896) == 256);
                Object cachedClick = composer2.rememberedValue();
                if (clickKeyChanged || cachedClick == Composer.Companion.getEmpty()) {
                    cachedClick = (Function0) () -> PresetPagesOverlayView.onAbstractPresetOverlayFeature(feature, wardrobeSlot, armorIdx);
                    composer2.updateRememberedValue(cachedClick);
                }
                clickMod = ComposeInteraction.clickable(Modifier.Companion, interactionSource, null, false, null, null, (Function0) cachedClick, 28);
                composer2.endReplaceGroup();
            }

            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, slotMod.then(clickMod));
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            if (itemTint != 0) {
                composer2.startReplaceGroup(-2001823436);
                BoxKt.Box(
                        ComposeGraphics.background(
                                ComposeLayout.paddingAll(boxScope.matchParentSize(Modifier.Companion), ComposeUnits.dp(1.0F)),
                                CustomInventoryFeature.INSTANCE.resolveTimestampForCount(itemTint),
                                CustomInventoryFeature.INSTANCE.getShape()
                        ),
                        composer2,
                        0
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1926872894);
                composer2.endReplaceGroup();
            }
            BoxKt.Box(
                    ComposeGraphics.background(
                            boxScope.matchParentSize(Modifier.Companion),
                            PresetPagesOverlayView.computeTimestampFallback(highlightState),
                            PresetPagesOverlayView.CORNER_SHAPE_PRIMARY
                    ),
                    composer2,
                    0
            );

            Identifier placeholderIcon = feature.getSlotPlaceholderIcon(armorIdx);
            if (stack.isEmpty()) {
                composer2.startReplaceGroup(-1926724435);
                if (placeholderIcon == null) {
                    composer2.startReplaceGroup(-1926724436);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-1926724435);
                    Modifier iconSizeMod = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(16.0F));
                    boolean iconChanged = composer2.changedInstance(placeholderIcon);
                    Object cachedDraw = composer2.rememberedValue();
                    if (iconChanged || cachedDraw == Composer.Companion.getEmpty()) {
                        cachedDraw = (Function3) (graphics, widthObj, heightObj) -> PresetPagesOverlayView.onResourceId(
                                placeholderIcon,
                                (GuiGraphicsExtractor) graphics,
                                KotlinReflectBridge.unboxFloat(widthObj),
                                KotlinReflectBridge.unboxFloat(heightObj)
                        );
                        composer2.updateRememberedValue(cachedDraw);
                    }
                    ComposeGuiBridge.renderSection(iconSizeMod, (Function3) cachedDraw, composer2, 6, 0);
                    composer2.endReplaceGroup();
                }
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-2001810913);
                Modifier stackSizeMod = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(16.0F));
                boolean stackChanged = composer2.changedInstance(stack);
                Object cachedProvider = composer2.rememberedValue();
                if (stackChanged || cachedProvider == Composer.Companion.getEmpty()) {
                    cachedProvider = (Function0) () -> PresetPagesOverlayView.transformItemStack(stack);
                    composer2.updateRememberedValue(cachedProvider);
                }
                BoxKt.Box(
                        ComposeGuiBridge.invokeWithDefaultsAlt(stackSizeMod, false, true, null, (Function0) cachedProvider, 5, null),
                        composer2,
                        0
                );
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> PresetPagesOverlayView.composeContent(
                    feature, wardrobeSlot, armorIdx, editMode, changed, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }
}
