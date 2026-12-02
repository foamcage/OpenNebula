package zip.nebula.client.feature.inventoryqol.presets.ui.inventory;

import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import zip.nebula.client.feature.inventoryqol.presets.ui.AbstractPresetOverlayFeature;
import zip.nebula.client.feature.inventoryqol.presets.ui.PresetPagesOverlayView;
import zip.nebula.client.feature.inventoryqol.wardrobe.WardrobeCacheModel;
import zip.nebula.client.feature.inventoryqol.wardrobe.WardrobeSlotStatus;
import zip.nebula.client.skyblock.wardrobe.WardrobeSlot;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class PresetPagesFooterSections {

    private PresetPagesFooterSections() {
    }

    private static int dirtyBit(Composer composer, Object target, int changed, int stabilityMask, int changedBit, int unchangedBit) {
        boolean isChanged = (changed & stabilityMask) == 0 ? composer.changed(target) : composer.changedInstance(target);
        return isChanged ? changedBit : unchangedBit;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderEmptyPagesPlaceholder(AbstractPresetOverlayFeature feature, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-917376940);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | dirtyBit(primaryComposer, feature, changed, 8, 4, 2);
        }
        if (primaryComposer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            String message;
            if (!StringsKt.isBlank(feature.getSlotNameDraft())) {
                message = "No sets match \"" + StringsKt.trim(feature.getSlotNameDraft()).toString() + "\".";
            } else if (feature.isScanningPages()) {
                message = "Reading your sets...";
            } else {
                message = feature.getEmptyOverlayMessage();
            }
            Modifier boxMod = ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(87.0F)
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, boxPolicy, boxMod);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    message, null, ThemeColors.INSTANCE.onSurface(primaryComposer, 6),
                    null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 2, 0, null,
                    PresetPagesOverlayView.textStyleSecondary, primaryComposer, 0, 12607488, 114682
            );
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> {
                PresetPagesOverlayView.renderSectionFallback(feature, (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSlotLabelPill(
            AbstractPresetOverlayFeature feature,
            WardrobeSlot wardrobeSlot,
            boolean editMode,
            boolean hasContextMenu,
            Composer primaryComposer,
            int changed
    ) {
        primaryComposer = primaryComposer.startRestartGroup(563757642);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | dirtyBit(primaryComposer, feature, changed, 8, 4, 2);
        }
        if ((changed & 48) == 0) {
            dirty |= dirtyBit(primaryComposer, wardrobeSlot, changed, 64, 32, 16);
        }
        if ((changed & 384) == 0) {
            dirty |= primaryComposer.changed(editMode) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            dirty |= primaryComposer.changed(hasContextMenu) ? 2048 : 1024;
        }
        if (primaryComposer.shouldExecute((dirty & 1171) != 1170, dirty & 1)) {
            String customLabel = feature.findSlotDisplayLabel(wardrobeSlot.getSlotNumber());
            Modifier pillMod = ClipKt.clip(
                    ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(10.0F)),
                    PresetPagesOverlayView.CORNER_SHAPE_PRIMARY
            );
            long bgColor;
            if (hasContextMenu) {
                primaryComposer.startReplaceGroup(605223004);
                bgColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(primaryComposer, 6), 0.2F);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(605224152);
                bgColor = ThemeColors.INSTANCE.background(primaryComposer, 6);
                primaryComposer.endReplaceGroup();
            }
            pillMod = ComposeGraphics.backgroundDefault(pillMod, bgColor, null, 2);

            if (!editMode) {
                primaryComposer.startReplaceGroup(605228242);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(605226988);
                boolean featureChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && primaryComposer.changedInstance(feature));
                boolean slotChanged = (dirty & 112) == 32 || ((dirty & 64) != 0 && primaryComposer.changedInstance(wardrobeSlot));
                Function0 onClick = (Function0) ComposeStateUtils.remember(
                        primaryComposer,
                        featureChanged | slotChanged,
                        () -> (Function0) () -> {
                            feature.toggleSlotContextMenu(wardrobeSlot.getSlotNumber());
                            return Unit.INSTANCE;
                        }
                );
                pillMod = ComposeInteraction.pointerHoverIcon(
                        ComposeUiReflectBridge.ClickableKt_clickable_oSLSa3U$default(pillMod, false, null, null, null, onClick, 15, null),
                        PointerIcon.Companion.getHand(),
                        false,
                        2
                );
                primaryComposer.endReplaceGroup();
            }

            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, boxPolicy, pillMod);
            String displayText = customLabel != null ? customLabel : String.valueOf(wardrobeSlot.getSlotNumber());
            long textColor;
            if (customLabel != null) {
                primaryComposer.startReplaceGroup(-843148689);
                textColor = ThemeColors.INSTANCE.onBackground(primaryComposer, 6);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-843147305);
                textColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(primaryComposer, 6), 0.55F);
                primaryComposer.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    displayText, null, textColor, null, 0L, null, null, null, 0L, null, null, 0L,
                    ComposeGraphics.textOverflowClip(), false, 1, 0, null,
                    PresetPagesOverlayView.textStyleFallback, primaryComposer, 0, 12610944, 102394
            );
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> {
                PresetPagesOverlayView.renderSectionAlt(
                        feature, wardrobeSlot, editMode, hasContextMenu,
                        (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderBrowseFooter(AbstractPresetOverlayFeature feature, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-2002017282);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | dirtyBit(primaryComposer, feature, changed, 8, 4, 2);
        }
        if (primaryComposer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            WardrobeSlot targetSlot = resolveHoveredOrEquippedSlot(feature);
            Modifier outerRowMod = ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(14.0F)
            );
            HorizontalOrVertical spacing = ComposeLayout.spacedBy(ComposeUnits.dp(4.0F));
            MeasurePolicy outerRowPolicy = RowKt.rowMeasurePolicy(
                    spacing, Alignment.Companion.getCenterVertically(), primaryComposer, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, outerRowPolicy, outerRowMod);
            RowScope outerRowScope = RowScopeInstance.INSTANCE;

            Modifier leftRowMod = ComposeLayout.rowWeight(outerRowScope, Modifier.Companion, 1.0F, false, 2);
            MeasurePolicy leftRowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)), Alignment.Companion.getCenterVertically(), primaryComposer, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, leftRowPolicy, leftRowMod);
            RowScope leftRowScope = RowScopeInstance.INSTANCE;

            if (targetSlot != null) {
                primaryComposer.startReplaceGroup(-368373831);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        feature.resolveSlotDisplayName(targetSlot),
                        leftRowScope.weight(Modifier.Companion, 1.0F, false),
                        ThemeColors.INSTANCE.onBackground(primaryComposer, 6),
                        null, 0L, null, null, null, 0L, null, null, 0L,
                        ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                        PresetPagesOverlayView.textStylePrimary, primaryComposer, 0, 12607872, 110584
                );
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        "Slot " + targetSlot.getSlotNumber(),
                        null,
                        ThemeColors.INSTANCE.onSurface(primaryComposer, 6),
                        null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                        PresetPagesOverlayView.textStyleSecondary, primaryComposer, 0, 12610560, 106490
                );
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-368063428);
                primaryComposer.endReplaceGroup();
            }
            primaryComposer.endNode();

            if (feature.isPresetCacheReady()) {
                primaryComposer.startReplaceGroup(-696026904);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        feature.getActivePresetName() + " Hypixel's menu",
                        null,
                        ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(primaryComposer, 6), 0.6F),
                        null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                        PresetPagesOverlayView.textStyleSecondary, primaryComposer, 0, 12610560, 106490
                );
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-695880832);
                primaryComposer.endReplaceGroup();
            }
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> {
                PresetPagesOverlayView.renderSectionExtra(feature, (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                return Unit.INSTANCE;
            });
        }
    }

    private static WardrobeSlot resolveHoveredOrEquippedSlot(AbstractPresetOverlayFeature feature) {
        WardrobeCacheModel cachedPages = feature.getCachedPages();
        Integer selectedSlotIndex = feature.getSelectedSlotIndex();
        WardrobeSlot slot = selectedSlotIndex != null
                ? (WardrobeSlot) cachedPages.getSnapshotStateMap().get(selectedSlotIndex.intValue())
                : null;
        if (slot != null) {
            return slot;
        }
        for (Object entry : cachedPages.getSnapshotStateMap().values()) {
            WardrobeSlot candidate = (WardrobeSlot) entry;
            if (candidate.getStatus() == WardrobeSlotStatus.EQUIPPED) {
                return candidate;
            }
        }
        return null;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderEditContextFooter(AbstractPresetOverlayFeature feature, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-1869847518);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | dirtyBit(primaryComposer, feature, changed, 8, 4, 2);
        }
        if (primaryComposer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            Integer contextSlotIdx = feature.getContextMenuSlotIndex();
            WardrobeSlot contextSlot = contextSlotIdx != null
                    ? (WardrobeSlot) feature.getCachedPages().getSnapshotStateMap().get(contextSlotIdx.intValue())
                    : null;
            Modifier rowMod = ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(14.0F)
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)), Alignment.Companion.getCenterVertically(), primaryComposer, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, rowPolicy, rowMod);
            primaryComposer.startReplaceGroup(-1712092647);
            if (contextSlot == null) {
                primaryComposer.endReplaceGroup();
            } else {
                int slotNumber = contextSlot.getSlotNumber();
                Integer expandedSlot = feature.getExpandedSlotIndex();
                boolean capturingKey = expandedSlot != null && expandedSlot == slotNumber;
                PresetPagesOverlayView.renderSection(
                        ComposableLambdaKt.rememberComposableLambda(
                                -2102001779,
                                true,
                                (Function2) (composer, number) -> PresetPagesOverlayHandlers.composeSlotRenameField(
                                        feature, slotNumber, contextSlot, (Composer) composer, ((Number) number).intValue()
                                ),
                                primaryComposer,
                                54
                        ),
                        primaryComposer,
                        6
                );
                PresetPagesOverlayView.renderSection(
                        ComposableLambdaKt.rememberComposableLambda(
                                2121195716,
                                true,
                                (Function2) (composer, number) -> PresetPagesOverlayHandlers.composeSlotPinButton(
                                        feature, slotNumber, (Composer) composer, ((Number) number).intValue()
                                ),
                                primaryComposer,
                                54
                        ),
                        primaryComposer,
                        6
                );
                PresetPagesOverlayView.renderSection(
                        ComposableLambdaKt.rememberComposableLambda(
                                -2001357499,
                                true,
                                (Function2) (composer, number) -> PresetPagesOverlayHandlers.composeSlotKeybindButton(
                                        capturingKey, feature, slotNumber, (Composer) composer, ((Number) number).intValue()
                                ),
                                primaryComposer,
                                54
                        ),
                        primaryComposer,
                        6
                );
                primaryComposer.endReplaceGroup();
            }
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> {
                PresetPagesOverlayView.renderSectionAux(feature, (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderRecachingBannerPill(AbstractPresetOverlayFeature feature, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-1210003749);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | dirtyBit(primaryComposer, feature, changed, 8, 4, 2);
        }
        if (primaryComposer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            Modifier fullMod = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, boxPolicy, fullMod);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;

            RoundedCornerShape pillShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(4.0F));
            int topOffsetDp = Math.max(2, feature.getSelectedPageIndex() - 14);
            Modifier pillMod = boxScope.align(Modifier.Companion, Alignment.Companion.getTopCenter());
            pillMod = ComposeGraphics.backgroundDefault(
                    ClipKt.clip(
                            ComposeUiReflectBridge.OffsetKt_offset_VpY3zN4$default(pillMod, 0.0F, ComposeUnits.dp((float) topOffsetDp), 1, null),
                            pillShape
                    ),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(primaryComposer, 6), 0.92F),
                    null,
                    2
            );
            pillMod = ComposeGraphics.border(pillMod, ComposeUnits.dp(0.5F), ThemeColors.INSTANCE.divider(primaryComposer, 6), pillShape);
            pillMod = ComposeLayout.paddingHV(pillMod, ComposeUnits.dp(5.0F), ComposeUnits.dp(2.0F));

            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(3.0F)), Alignment.Companion.getTop(), primaryComposer, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, rowPolicy, pillMod);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Hypixel's " + feature.getOverlayStorageKey(),
                    null,
                    ThemeColors.INSTANCE.onSurface(primaryComposer, 6),
                    null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                    PresetPagesOverlayView.textStyleSecondary, primaryComposer, 0, 12607488, 114682
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    feature.getActivePresetName() + " for Nebula's",
                    null,
                    ThemeColors.INSTANCE.primary(primaryComposer, 6),
                    null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                    PresetPagesOverlayView.textStyleSecondary, primaryComposer, 0, 12607488, 114682
            );
            primaryComposer.endNode();
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> {
                PresetPagesOverlayView.renderSectionNext(feature, (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                return Unit.INSTANCE;
            });
        }
    }
}
