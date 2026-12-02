package zip.nebula.client.feature.inventoryqol.presets.ui.storage;

import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableLongState;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import java.util.Collection;
import java.util.List;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;
import zip.nebula.client.feature.inventoryqol.custom.PanelLayout;
import zip.nebula.client.feature.inventoryqol.presets.InventoryPreset;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.ui.InventoryPresetsView;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayView;
import zip.nebula.client.feature.inventoryqol.wardrobe.InventorySkinOverlayView;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class StorageSlotGridCanvas {

    private StorageSlotGridCanvas() {
    }

    public static Unit drawGridForegroundOverlays(
            int cellSizeDp,
            List dimmedFlags,
            long dimColor,
            List items,
            long primaryColor,
            Float highlightPulse,
            int highlightedSlot,
            int selectedSlot,
            List ghostStacks,
            List blockedFlags,
            List crossFlags,
            MutableLongState pulseClockState,
            List pulsePairs,
            long ghostDimColor,
            long crossLineColor,
            ContentDrawScope contentDrawScope
    ) {
        contentDrawScope.drawContent();
        float cellPx = ComposeGraphicsReflectBridge.ContentDrawScope_toPx_0680j_4(contentDrawScope, ComposeUnits.dp((float) cellSizeDp));
        long cellSize = squareSizeRaw(cellPx);

        drawSearchDimOverlays(contentDrawScope, dimmedFlags, items, cellPx, cellSize, dimColor, primaryColor);
        if (highlightPulse != null && highlightedSlot >= 0 && highlightedSlot < items.size()) {
            StorageOverlayView.processDrawScope(
                    contentDrawScope,
                    ComposeGraphics.colorWithAlpha(primaryColor, highlightPulse.floatValue()),
                    StorageOverlayView.resolveTimestampForCount(highlightedSlot, cellPx),
                    cellSize
            );
        }
        if (selectedSlot >= 0 && selectedSlot < items.size()) {
            StorageOverlayView.processDrawScope(
                    contentDrawScope,
                    primaryColor,
                    StorageOverlayView.resolveTimestampForCount(selectedSlot, cellPx),
                    cellSize
            );
        }
        drawGhostAndBlockedShades(contentDrawScope, items, ghostStacks, blockedFlags, cellPx, cellSize, ghostDimColor);
        drawCrossMarkers(contentDrawScope, crossFlags, cellPx, crossLineColor);
        drawPulseAnimations(contentDrawScope, items.size(), pulsePairs, pulseClockState.getLongValue(), cellPx, cellSize, primaryColor);
        return Unit.INSTANCE;
    }

    private static long squareSizeRaw(float sidePx) {
        long bits = (long) Float.floatToRawIntBits(sidePx);
        return ComposeUnits.sizeRaw((bits << 32) | (bits & 4294967295L));
    }

    private static void drawSearchDimOverlays(
            DrawScope drawScope,
            List dimmedFlags,
            List items,
            float cellPx,
            long cellSize,
            long dimColor,
            long matchBorderColor
    ) {
        if (dimmedFlags == null) {
            return;
        }
        for (int idx = 0; idx < dimmedFlags.size(); idx++) {
            boolean isDimmed = (Boolean) dimmedFlags.get(idx);
            long topLeft = StorageOverlayView.resolveTimestampForCount(idx, cellPx);
            if (isDimmed) {
                ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(
                        drawScope, dimColor, topLeft, cellSize, 0.0F, null, null, 0, 120, null
                );
            } else if (!((ItemStack) items.get(idx)).isEmpty()) {
                StorageOverlayView.processDrawScope(drawScope, matchBorderColor, topLeft, cellSize);
            }
        }
    }

    private static void drawGhostAndBlockedShades(
            DrawScope drawScope,
            List items,
            List ghostStacks,
            List blockedFlags,
            float cellPx,
            long cellSize,
            long shadeColor
    ) {
        if (ghostStacks != null) {
            for (int idx = 0; idx < ghostStacks.size(); idx++) {
                ItemStack ghost = (ItemStack) ghostStacks.get(idx);
                ItemStack actual = (ItemStack) CollectionsKt.getOrNull(items, idx);
                if (ghost != null && actual != null && actual.isEmpty()) {
                    ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(
                            drawScope, shadeColor, StorageOverlayView.resolveTimestampForCount(idx, cellPx),
                            cellSize, 0.0F, null, null, 0, 120, null
                    );
                }
            }
        }
        if (blockedFlags != null) {
            for (int idx = 0; idx < blockedFlags.size(); idx++) {
                if ((Boolean) blockedFlags.get(idx)) {
                    ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(
                            drawScope, shadeColor, StorageOverlayView.resolveTimestampForCount(idx, cellPx),
                            cellSize, 0.0F, null, null, 0, 120, null
                    );
                }
            }
        }
    }

    private static void drawCrossMarkers(ContentDrawScope drawScope, List crossFlags, float cellPx, long crossLineColor) {
        if (crossFlags == null) {
            return;
        }
        float strokeWidth = ComposeGraphicsReflectBridge.ContentDrawScope_toPx_0680j_4(drawScope, ComposeUnits.dp(1.0F));
        float pad = cellPx * 0.3F;
        float far = cellPx - pad;
        for (int idx = 0; idx < crossFlags.size(); idx++) {
            if (!(Boolean) crossFlags.get(idx)) {
                continue;
            }
            long topLeft = StorageOverlayView.resolveTimestampForCount(idx, cellPx);
            ComposeGraphics.drawLine(
                    drawScope, crossLineColor,
                    offsetPlusXY(topLeft, pad, pad), offsetPlusXY(topLeft, far, far),
                    strokeWidth, 0, null, 0.0F, null, 0, 496
            );
            ComposeGraphics.drawLine(
                    drawScope, crossLineColor,
                    offsetPlusXY(topLeft, far, pad), offsetPlusXY(topLeft, pad, far),
                    strokeWidth, 0, null, 0.0F, null, 0, 496
            );
        }
    }

    private static long offsetPlusXY(long origin, float dx, float dy) {
        long xBits = (long) Float.floatToRawIntBits(dx);
        long yBits = (long) Float.floatToRawIntBits(dy);
        return ComposeUnits.offsetPlus(origin, ComposeUnits.offset((xBits << 32) | (yBits & 4294967295L)));
    }

    private static void drawPulseAnimations(
            DrawScope drawScope,
            int itemCount,
            List pulsePairs,
            long nowNanos,
            float cellPx,
            long cellSize,
            long primaryColor
    ) {
        for (Pair pair : (Iterable<Pair>) pulsePairs) {
            int slotIdx = ((Number) pair.component1()).intValue();
            long startedNanos = ((Number) pair.component2()).longValue();
            float progress = (float) (nowNanos - startedNanos) / 300000000.0F;
            if (progress >= 0.0F && progress <= 1.0F && slotIdx >= 0 && slotIdx < itemCount) {
                InventorySkinOverlayView.INSTANCE.applyDrawScope(
                        drawScope, progress, StorageOverlayView.resolveTimestampForCount(slotIdx, cellPx), cellSize, primaryColor
                );
            }
        }
    }

    public static Unit drawGridBackgroundHighlights(
            int cellSizeDp,
            List itemTints,
            float tintCornerDp,
            MutableIntState hoveredSlotState,
            List items,
            long hoverFillColor,
            Collection draggedSlots,
            long dragFillColor,
            DrawScope drawScope
    ) {
        float cellPx = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) cellSizeDp));
        float padPx = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(1.0F));
        long innerSize = squareSizeRaw(cellPx - padPx * 2.0F);
        float tintCornerPx = ComposeGraphics.drawScopeToPx(drawScope, tintCornerDp);
        long tintCornerBits = (long) Float.floatToRawIntBits(tintCornerPx);
        long tintRadius = ComposeUnits.cornerRadius((tintCornerBits << 32) | (tintCornerBits & 4294967295L));

        for (int idx = 0; idx < itemTints.size(); idx++) {
            int tint = ((Number) itemTints.get(idx)).intValue();
            if (tint != 0) {
                long color = CustomInventoryFeature.INSTANCE.resolveTimestampForCount(tint);
                long topLeft = offsetPlusXY(StorageOverlayView.resolveTimestampForCount(idx, cellPx), padPx, padPx);
                ComposeGraphics.drawRoundRect(drawScope, color, topLeft, innerSize, tintRadius, null, 0.0F, null, 0, 240);
            }
        }

        long fullSize = squareSizeRaw(cellPx);
        float cellCornerPx = ComposeUiReflectBridge.CornerSize_toPx_TmRCtEA(
                StorageOverlayView.CORNER_SHAPE_SECONDARY.getTopStart(), ComposeGraphics.drawScopeSize(drawScope), drawScope
        );
        long cellCornerBits = (long) Float.floatToRawIntBits(cellCornerPx);
        long cellRadius = ComposeUnits.cornerRadius((cellCornerBits << 32) | (cellCornerBits & 4294967295L));

        int hoveredIdx = hoveredSlotState.getIntValue();
        if (hoveredIdx >= 0 && hoveredIdx < items.size()) {
            ComposeGraphics.drawRoundRect(
                    drawScope, hoverFillColor, StorageOverlayView.resolveTimestampForCount(hoveredIdx, cellPx),
                    fullSize, cellRadius, null, 0.0F, null, 0, 240
            );
        }
        for (Object slotObj : draggedSlots) {
            int dragIdx = ((Number) slotObj).intValue();
            if (dragIdx >= 0 && dragIdx < items.size()) {
                ComposeGraphics.drawRoundRect(
                        drawScope, dragFillColor, StorageOverlayView.resolveTimestampForCount(dragIdx, cellPx),
                        fullSize, cellRadius, null, 0.0F, null, 0, 240
                );
            }
        }
        return Unit.INSTANCE;
    }

    public static Unit drawGridItemsAndTooltip(
            List items,
            int cellSizeDp,
            int itemPadding,
            List ghostStacks,
            List badgeLabels,
            MutableIntState hoveredSlotState,
            Function1 ghostTooltipResolver,
            GuiGraphicsExtractor graphics,
            float width,
            float height
    ) {
        for (int idx = 0; idx < items.size(); idx++) {
            ItemStack stack = (ItemStack) items.get(idx);
            int x = (idx % 9) * cellSizeDp + itemPadding;
            int y = (idx / 9) * cellSizeDp + itemPadding;
            if (stack.isEmpty()) {
                ItemStack ghost = ghostStacks != null ? (ItemStack) CollectionsKt.getOrNull(ghostStacks, idx) : null;
                if (ghost != null) {
                    graphics.item(ghost, x, y);
                }
            } else {
                graphics.item(stack, x, y);
                graphics.itemDecorations(MinecraftAccessor.getInstance().font, stack, x, y);
            }
        }
        if (badgeLabels != null) {
            drawCellBadgeLabels(graphics, badgeLabels, cellSizeDp);
        }
        if (hoveredSlotState.getIntValue() >= 0 && !isPlayerCarryingItem()) {
            renderHoveredCellTooltip(graphics, items, ghostStacks, cellSizeDp, ghostTooltipResolver);
        }
        return Unit.INSTANCE;
    }

    private static void drawCellBadgeLabels(GuiGraphicsExtractor graphics, List badgeLabels, int cellSizeDp) {
        for (int idx = 0; idx < badgeLabels.size(); idx++) {
            String badge = (String) badgeLabels.get(idx);
            if (badge != null) {
                Matrix3x2fStack pose = graphics.pose();
                pose.pushMatrix();
                pose.translate((float) ((idx % 9) * cellSizeDp + cellSizeDp - 4), (float) ((idx / 9) * cellSizeDp + cellSizeDp - 5));
                pose.scale(0.5F, 0.5F);
                graphics.text(MinecraftAccessor.getInstance().font, badge, 0, 0, -171, true);
                pose.popMatrix();
            }
        }
    }

    private static boolean isPlayerCarryingItem() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || player.containerMenu == null) {
            return false;
        }
        ItemStack carried = player.containerMenu.getCarried();
        return carried != null && !carried.isEmpty();
    }

    private static void renderHoveredCellTooltip(
            GuiGraphicsExtractor graphics,
            List items,
            List ghostStacks,
            int cellSizeDp,
            Function1 ghostTooltipResolver
    ) {
        Matrix3x2fStack pose = graphics.pose();
        double mouseX = MinecraftAccessor.getInstance().mouseHandler.getScaledXPos(MinecraftAccessor.getInstance().getWindow());
        double mouseY = MinecraftAccessor.getInstance().mouseHandler.getScaledYPos(MinecraftAccessor.getInstance().getWindow());
        int col = (int) ((mouseX - (double) pose.m20()) / (double) ((float) cellSizeDp * pose.m00()));
        int row = (int) ((mouseY - (double) pose.m21()) / (double) ((float) cellSizeDp * pose.m11()));
        int slotIdx = row * 9 + col;
        boolean inBounds = mouseX >= (double) pose.m20()
                && mouseY >= (double) pose.m21()
                && col < 9
                && slotIdx >= 0
                && slotIdx < items.size()
                && graphics.containsPointInScissor((int) mouseX, (int) mouseY);
        if (!inBounds) {
            return;
        }
        ItemStack actualStack = (ItemStack) items.get(slotIdx);
        if (!actualStack.isEmpty()) {
            graphics.setTooltipForNextFrame(MinecraftAccessor.getInstance().font, actualStack, (int) mouseX, (int) mouseY);
            return;
        }
        ItemStack ghostStack = ghostStacks != null ? (ItemStack) CollectionsKt.getOrNull(ghostStacks, slotIdx) : null;
        if (ghostStack != null) {
            List<Component> tooltipLines = CollectionsKt.toMutableList(
                    Screen.getTooltipFromItem(MinecraftAccessor.getInstance(), ghostStack)
            );
            String extraHint = (String) ghostTooltipResolver.invoke(slotIdx);
            if (extraHint != null) {
                tooltipLines.add(Component.literal(extraHint).withStyle(ChatFormatting.GRAY));
            }
            graphics.setComponentTooltipForNextFrame(MinecraftAccessor.getInstance().font, tooltipLines, (int) mouseX, (int) mouseY);
        }
    }

    public static PanelLayout computePanelLayout(long containerSize, PanelLayout previousLayout) {
        List pages = StoragePresetsFeature.INSTANCE.getUiState().getObservableList().toList();
        String editingPresetId = StoragePresetsFeature.INSTANCE.getUiStateInitial();
        InventoryPreset editingPreset = editingPresetId != null
                ? StoragePresetsFeature.INSTANCE.getUiStatePrimary().resolveTextPrimary(editingPresetId)
                : null;
        boolean hasEditorPane = editingPreset != null;
        int availableWidth = (int) (containerSize >> 32) - 22;
        int editorWidth = hasEditorPane ? 199 : 0;
        int maxCols = RangesKt.coerceIn((availableWidth - editorWidth + 4) / 172, 1, 6);
        int headerPadding = 29;
        int minBodyHeight = hasEditorPane ? InventoryPresetsView.getCount() : 36;
        int cols = Math.min(maxCols, Math.min(4, Math.max(pages.size(), hasEditorPane ? 1 : 2)));
        int maxAllowedHeight = (int) (containerSize & 4294967295L);

        int computedHeight = StorageOverlayView.transformCount(headerPadding, minBodyHeight, pages, cols);
        while (cols < Math.min(maxCols, pages.size()) && computedHeight > maxAllowedHeight) {
            cols++;
            computedHeight = StorageOverlayView.transformCount(headerPadding, minBodyHeight, pages, cols);
        }

        int panelWidth = editorWidth + cols * 168 + (cols - 1) * 4 + 10;
        int prevHeightIfSameWidth = previousLayout.getWidth() == panelWidth ? previousLayout.getHeight() : 0;
        int clampedHeight = Math.min(maxAllowedHeight, Math.max(computedHeight, prevHeightIfSameWidth));
        return new PanelLayout(cols, panelWidth, Math.max(headerPadding + 36, clampedHeight), hasEditorPane);
    }
}
