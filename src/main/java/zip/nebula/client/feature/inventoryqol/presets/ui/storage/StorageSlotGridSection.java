package zip.nebula.client.feature.inventoryqol.presets.ui.storage;

import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableLongState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.SnapshotLongStateKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.unit.Density;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.ranges.RangesKt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;
import zip.nebula.client.feature.inventoryqol.custom.OverlayActionCallbacks;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayView;
import zip.nebula.client.feature.inventoryqol.search.InventorySearchMatcher;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class StorageSlotGridSection {

    private StorageSlotGridSection() {
    }

    private static int dirtyBit(Composer composer, Object target, int changed, int stabilityMask, int changedBit, int unchangedBit) {
        boolean isChanged = (changed & stabilityMask) == 0 ? composer.changed(target) : composer.changedInstance(target);
        return isChanged ? changedBit : unchangedBit;
    }

    @Composable
    public static void renderSlotGrid(
            List items,
            int cellSizeDp,
            Object gridKey,
            int highlightedSlot,
            List dimmedFlags,
            List pulsePairs,
            List ghostStacks,
            Function1 ghostTooltipResolver,
            List badgeLabels,
            List blockedFlags,
            List crossFlags,
            int selectedSlot,
            Function2 rightClickMenuCallback,
            OverlayActionCallbacks dragCallbacks,
            Collection draggedSlots,
            Function1 middleClickCallback,
            Function2 clickCallback,
            Composer composer2,
            int cursor,
            int primaryChanged,
            int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(2105673260);
        int dirty1 = computeDirty1(
                composer2, items, cellSizeDp, gridKey, highlightedSlot,
                dimmedFlags, pulsePairs, ghostStacks, ghostTooltipResolver, badgeLabels, crossFlags,
                cursor, defaultFlags
        );
        int dirty2 = computeDirty2(
                composer2, blockedFlags, selectedSlot, rightClickMenuCallback,
                dragCallbacks, draggedSlots, middleClickCallback, clickCallback,
                primaryChanged, defaultFlags
        );
        if (composer2.shouldExecute((dirty1 & 306783379) != 306783378 || (dirty2 & 599187) != 599186, dirty1 & 1)) {
            if ((defaultFlags & 32) != 0) {
                pulsePairs = CollectionsKt.emptyList();
            }
            if ((defaultFlags & 64) != 0) {
                ghostStacks = null;
            }
            if ((defaultFlags & 128) != 0) {
                ghostTooltipResolver = (Function1) ComposeStateUtils.remember(
                        composer2,
                        () -> (Function1) (number -> StorageOverlayCallbacks.nullTooltipResolver(KotlinReflectBridge.unboxInt(number)))
                );
            }
            if ((defaultFlags & 256) != 0) {
                badgeLabels = null;
            }
            if ((defaultFlags & 512) != 0) {
                crossFlags = null;
            }
            if ((defaultFlags & 1024) != 0) {
                blockedFlags = null;
            }
            if ((defaultFlags & 2048) != 0) {
                selectedSlot = -1;
            }
            if ((defaultFlags & 4096) != 0) {
                rightClickMenuCallback = null;
            }
            if ((defaultFlags & 8192) != 0) {
                dragCallbacks = null;
            }
            if ((defaultFlags & 16384) != 0) {
                draggedSlots = CollectionsKt.emptyList();
            }
            if ((defaultFlags & 32768) != 0) {
                middleClickCallback = null;
            }

            int rowCount = (items.size() + 8) / 9;
            MutableIntState hoveredSlotState = (MutableIntState) ComposeStateUtils.remember(
                    composer2, () -> SnapshotIntStateKt.mutableIntStateOf(-1)
            );
            List<Integer> itemTints = resolveItemTintList(items);
            float itemTintCorner = CustomInventoryFeature.INSTANCE.getRatioPrimary();
            Float highlightPulse = StorageOverlayView.resolveFactorForEnabled(highlightedSlot >= 0, composer2, 0);
            long primaryColor = ThemeColors.INSTANCE.primary(composer2, 6);
            long hoverFillColor = ComposeGraphics.colorWithAlpha(
                    primaryColor, StoragePresetsFeature.INSTANCE.getUiStateResolved() != null ? 0.3F : 0.16F
            );
            long dimOverlayColor = InventorySearchMatcher.INSTANCE.resolveTimestampForComposer(composer2, 6);
            long ghostDimColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), 0.55F);
            long dragFillColor = ComposeGraphics.colorWithAlpha(primaryColor, 0.3F);
            long crossLineColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);

            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Density density = (Density) composer2.consume(localDensity);
            Offset[] gridOrigin = (Offset[]) ComposeStateUtils.remember(
                    composer2, () -> new Offset[]{ComposeUnits.offsetBox(ComposeUnits.offsetZero())}
            );
            int itemPadding = (cellSizeDp - 16) / 2;
            Object cachedClock = composer2.rememberedValue();
            if (cachedClock == Composer.Companion.getEmpty()) {
                cachedClock = SnapshotLongStateKt.mutableLongStateOf(System.nanoTime());
                composer2.updateRememberedValue(cachedClock);
            }
            MutableLongState pulseClockState = (MutableLongState) cachedClock;

            boolean pulsesChanged = (dirty1 & 458752) == 131072 || ((dirty1 & 262144) != 0 && composer2.changedInstance(pulsePairs));
            Object cachedPulseTask = composer2.rememberedValue();
            if (pulsesChanged || cachedPulseTask == Composer.Companion.getEmpty()) {
                cachedPulseTask = new StorageOverlayHandlers.ItemsTask(pulsePairs, pulseClockState, null);
                composer2.updateRememberedValue(cachedPulseTask);
            }
            EffectsKt.LaunchedEffect(pulsePairs, (Function2) cachedPulseTask, composer2, 14 & (dirty1 >> 15));

            int gridWidthDp = Math.min(9, RangesKt.coerceAtLeast(items.size(), 1)) * cellSizeDp;
            int gridHeightDp = rowCount * cellSizeDp;
            Modifier gridMod = ComposeGraphics.background(
                    ComposeLayout.sizeWH(Modifier.Companion, ComposeUnits.dp((float) gridWidthDp), ComposeUnits.dp((float) gridHeightDp)),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F),
                    StorageOverlayView.CORNER_SHAPE_SECONDARY
            );

            boolean originChanged = composer2.changedInstance(gridOrigin);
            Object cachedPositionCb = composer2.rememberedValue();
            if (originChanged || cachedPositionCb == Composer.Companion.getEmpty()) {
                cachedPositionCb = (Function1) coords -> StorageOverlayCallbacks.updateGridOrigin(gridOrigin, (LayoutCoordinates) coords);
                composer2.updateRememberedValue(cachedPositionCb);
            }
            gridMod = OnGloballyPositionedModifierKt.onGloballyPositioned(gridMod, (Function1) cachedPositionCb);

            boolean clickCbChanged = ((dirty2 & 896) == 256)
                    | composer2.changed(density)
                    | ((dirty1 & 112) == 32)
                    | composer2.changedInstance(gridOrigin)
                    | ((dirty2 & 3670016) == 1048576);
            Object cachedClickCb = composer2.rememberedValue();
            if (clickCbChanged || cachedClickCb == Composer.Companion.getEmpty()) {
                final Function2 capturedMenuCb = rightClickMenuCallback;
                cachedClickCb = (Function2) (slotObj, rightClickObj) -> StorageOverlayHandlers.dispatchCellInteraction(
                        capturedMenuCb,
                        density,
                        gridOrigin,
                        clickCallback,
                        cellSizeDp,
                        KotlinReflectBridge.unboxInt(slotObj),
                        ((Boolean) rightClickObj).booleanValue()
                );
                composer2.updateRememberedValue(cachedClickCb);
            }
            gridMod = ComposeInteraction.pointerHoverIcon(
                    StorageOverlayView.transformModifier(
                            gridMod, gridKey, items.size(), cellSizeDp, hoveredSlotState,
                            dragCallbacks, middleClickCallback, (Function2) cachedClickCb
                    ),
                    PointerIcon.Companion.getHand(),
                    false,
                    2
            );

            boolean itemsInstChanged = (dirty1 & 14) == 4 || ((dirty1 & 8) != 0 && composer2.changedInstance(items));
            boolean dragInstChanged = (dirty2 & 57344) == 16384 || ((dirty2 & 32768) != 0 && composer2.changedInstance(draggedSlots));
            boolean drawBehindChanged = ((dirty1 & 112) == 32)
                    | composer2.changedInstance(itemTints)
                    | composer2.changed(itemTintCorner)
                    | itemsInstChanged
                    | composer2.changed(hoverFillColor)
                    | dragInstChanged
                    | composer2.changed(dragFillColor);
            Object cachedDrawBehind = composer2.rememberedValue();
            if (drawBehindChanged || cachedDrawBehind == Composer.Companion.getEmpty()) {
                final Collection capturedDragged = draggedSlots;
                cachedDrawBehind = (Function1) drawScope -> StorageSlotGridCanvas.drawGridBackgroundHighlights(
                        cellSizeDp, itemTints, itemTintCorner, hoveredSlotState,
                        items, hoverFillColor, capturedDragged, dragFillColor, (DrawScope) drawScope
                );
                composer2.updateRememberedValue(cachedDrawBehind);
            }
            gridMod = DrawModifierKt.drawBehind(gridMod, (Function1) cachedDrawBehind);

            boolean ghostsInstChanged = (dirty1 & 3670016) == 1048576 || ((dirty1 & 2097152) != 0 && composer2.changedInstance(ghostStacks));
            boolean badgesInstChanged = (dirty1 & 234881024) == 67108864 || ((dirty1 & 134217728) != 0 && composer2.changedInstance(badgeLabels));
            boolean guiRenderChanged = itemsInstChanged
                    | ((dirty1 & 112) == 32)
                    | composer2.changed(itemPadding)
                    | ghostsInstChanged
                    | badgesInstChanged
                    | ((dirty1 & 29360128) == 8388608);
            Object cachedGuiRender = composer2.rememberedValue();
            if (guiRenderChanged || cachedGuiRender == Composer.Companion.getEmpty()) {
                final List capturedGhosts = ghostStacks;
                final List capturedBadges = badgeLabels;
                final Function1 capturedTooltipFn = ghostTooltipResolver;
                cachedGuiRender = (Function3) (graphics, wObj, hObj) -> StorageSlotGridCanvas.drawGridItemsAndTooltip(
                        items, cellSizeDp, itemPadding, capturedGhosts, capturedBadges,
                        hoveredSlotState, capturedTooltipFn,
                        (GuiGraphicsExtractor) graphics,
                        KotlinReflectBridge.unboxFloat(wObj),
                        KotlinReflectBridge.unboxFloat(hObj)
                );
                composer2.updateRememberedValue(cachedGuiRender);
            }
            gridMod = ComposeGuiBridge.resolveModifierAlt(gridMod, (Function3) cachedGuiRender);

            boolean dimmedInstChanged = (dirty1 & 57344) == 16384 || ((dirty1 & 32768) != 0 && composer2.changedInstance(dimmedFlags));
            boolean blockedInstChanged = (dirty2 & 14) == 4 || ((dirty2 & 8) != 0 && composer2.changedInstance(blockedFlags));
            boolean crossInstChanged = (dirty1 & 1879048192) == 536870912 || ((dirty1 & 1073741824) != 0 && composer2.changedInstance(crossFlags));
            boolean overlayDrawChanged = ((dirty1 & 112) == 32)
                    | dimmedInstChanged
                    | composer2.changed(dimOverlayColor)
                    | itemsInstChanged
                    | composer2.changed(primaryColor)
                    | composer2.changed(highlightPulse)
                    | ((dirty1 & 7168) == 2048)
                    | ((dirty2 & 112) == 32)
                    | ghostsInstChanged
                    | composer2.changed(ghostDimColor)
                    | blockedInstChanged
                    | crossInstChanged
                    | composer2.changed(crossLineColor)
                    | pulsesChanged;
            Object cachedOverlayDraw = composer2.rememberedValue();
            if (overlayDrawChanged || cachedOverlayDraw == Composer.Companion.getEmpty()) {
                final int capturedSelected = selectedSlot;
                final List capturedGhosts2 = ghostStacks;
                final List capturedBlocked = blockedFlags;
                final List capturedCross = crossFlags;
                final List capturedPulses = pulsePairs;
                cachedOverlayDraw = (Function1) contentDrawScope -> StorageSlotGridCanvas.drawGridForegroundOverlays(
                        cellSizeDp, dimmedFlags, dimOverlayColor, items, primaryColor, highlightPulse,
                        highlightedSlot, capturedSelected, capturedGhosts2, capturedBlocked, capturedCross,
                        pulseClockState, capturedPulses, ghostDimColor, crossLineColor, (ContentDrawScope) contentDrawScope
                );
                composer2.updateRememberedValue(cachedOverlayDraw);
            }
            BoxKt.Box(DrawModifierKt.drawWithContent(gridMod, (Function1) cachedOverlayDraw), composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final List fPulses = pulsePairs;
            final List fGhosts = ghostStacks;
            final Function1 fTooltip = ghostTooltipResolver;
            final List fBadges = badgeLabels;
            final List fCross = crossFlags;
            final List fBlocked = blockedFlags;
            final int fSelected = selectedSlot;
            final Function2 fMenu = rightClickMenuCallback;
            final OverlayActionCallbacks fDrag = dragCallbacks;
            final Collection fDragged = draggedSlots;
            final Function1 fMiddle = middleClickCallback;
            scopeUpdateScope.updateScope((composer, number) -> StorageOverlayCallbacks.recomposeSlotGrid(
                    items, cellSizeDp, gridKey, highlightedSlot, dimmedFlags,
                    fPulses, fGhosts, fTooltip, fBadges, fCross, fBlocked, fSelected,
                    fMenu, fDrag, fDragged, fMiddle, clickCallback,
                    cursor, primaryChanged, defaultFlags,
                    (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    private static List<Integer> resolveItemTintList(List items) {
        List<Integer> tints = new ArrayList<>(items.size());
        for (Object item : items) {
            tints.add(CustomInventoryFeature.INSTANCE.resolveCountForItemStackPrimary((ItemStack) item));
        }
        return tints;
    }

    private static int computeDirty1(
            Composer composer,
            List items,
            int cellSizeDp,
            Object gridKey,
            int highlightedSlot,
            List dimmedFlags,
            List pulsePairs,
            List ghostStacks,
            Function1 ghostTooltipResolver,
            List badgeLabels,
            List crossFlags,
            int cursor,
            int defaultFlags
    ) {
        int dirty = cursor;
        if ((cursor & 6) == 0) {
            dirty = cursor | dirtyBit(composer, items, cursor, 8, 4, 2);
        }
        if ((cursor & 48) == 0) {
            dirty |= composer.changed(cellSizeDp) ? 32 : 16;
        }
        if ((cursor & 384) == 0) {
            dirty |= composer.changedInstance(gridKey) ? 256 : 128;
        }
        if ((cursor & 3072) == 0) {
            dirty |= composer.changed(highlightedSlot) ? 2048 : 1024;
        }
        if ((cursor & 24576) == 0) {
            dirty |= dirtyBit(composer, dimmedFlags, cursor, 32768, 16384, 8192);
        }
        if ((defaultFlags & 32) != 0) {
            dirty |= 196608;
        } else if ((cursor & 196608) == 0) {
            dirty |= dirtyBit(composer, pulsePairs, cursor, 262144, 131072, 65536);
        }
        if ((defaultFlags & 64) != 0) {
            dirty |= 1572864;
        } else if ((cursor & 1572864) == 0) {
            dirty |= dirtyBit(composer, ghostStacks, cursor, 2097152, 1048576, 524288);
        }
        if ((defaultFlags & 128) != 0) {
            dirty |= 12582912;
        } else if ((cursor & 12582912) == 0) {
            dirty |= composer.changedInstance(ghostTooltipResolver) ? 8388608 : 4194304;
        }
        if ((defaultFlags & 256) != 0) {
            dirty |= 100663296;
        } else if ((cursor & 100663296) == 0) {
            dirty |= dirtyBit(composer, badgeLabels, cursor, 134217728, 67108864, 33554432);
        }
        if ((defaultFlags & 512) != 0) {
            dirty |= 805306368;
        } else if ((cursor & 805306368) == 0) {
            dirty |= dirtyBit(composer, crossFlags, cursor, 1073741824, 536870912, 268435456);
        }
        return dirty;
    }

    private static int computeDirty2(
            Composer composer,
            List blockedFlags,
            int selectedSlot,
            Function2 rightClickMenuCallback,
            OverlayActionCallbacks dragCallbacks,
            Collection draggedSlots,
            Function1 middleClickCallback,
            Function2 clickCallback,
            int primaryChanged,
            int defaultFlags
    ) {
        int dirty = primaryChanged;
        if ((defaultFlags & 1024) != 0) {
            dirty = primaryChanged | 6;
        } else if ((primaryChanged & 6) == 0) {
            dirty = primaryChanged | dirtyBit(composer, blockedFlags, primaryChanged, 8, 4, 2);
        }
        if ((defaultFlags & 2048) != 0) {
            dirty |= 48;
        } else if ((primaryChanged & 48) == 0) {
            dirty |= composer.changed(selectedSlot) ? 32 : 16;
        }
        if ((defaultFlags & 4096) != 0) {
            dirty |= 384;
        } else if ((primaryChanged & 384) == 0) {
            dirty |= composer.changedInstance(rightClickMenuCallback) ? 256 : 128;
        }
        if ((defaultFlags & 8192) != 0) {
            dirty |= 3072;
        } else if ((primaryChanged & 3072) == 0) {
            dirty |= composer.changed(dragCallbacks) ? 2048 : 1024;
        }
        if ((defaultFlags & 16384) != 0) {
            dirty |= 24576;
        } else if ((primaryChanged & 24576) == 0) {
            dirty |= dirtyBit(composer, draggedSlots, primaryChanged, 32768, 16384, 8192);
        }
        if ((defaultFlags & 32768) != 0) {
            dirty |= 196608;
        } else if ((primaryChanged & 196608) == 0) {
            dirty |= composer.changedInstance(middleClickCallback) ? 131072 : 65536;
        }
        if ((primaryChanged & 1572864) == 0) {
            dirty |= composer.changedInstance(clickCallback) ? 1048576 : 524288;
        }
        return dirty;
    }
}
