package zip.nebula.client.feature.visuals.hud.scoreboard;

import androidx.compose.foundation.lazy.LazyListItemInfo;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.layout.LayoutCoordinates;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.ARGB;
import zip.nebula.client.feature.visuals.hud.ChatBoundsMetrics;
import zip.nebula.client.feature.visuals.hud.ChatChannelTab;
import zip.nebula.client.feature.visuals.hud.ChatLook;
import zip.nebula.client.feature.visuals.hud.ChatMessageEntry;
import zip.nebula.client.feature.visuals.hud.ChatSuggestionsBridge;
import zip.nebula.client.feature.visuals.hud.CustomChatFeature;
import zip.nebula.client.mixins.gui.MixinGuiGraphicsExtractor;
import zip.nebula.client.mixins.hud.MixinChatComponent;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.font.FontRenderStyle;
import zip.nebula.client.ui.hud.overlay.CustomChatOverlayUi;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class CustomChatMessageHelper {
    private CustomChatMessageHelper() {
    }

    public static ChatLook createChatLook(int fontChoice, boolean blur, float bgOpacityPercent, float chatScale) {
        Options options = MinecraftAccessor.getInstance().options;
        double spacing = ((Number) options.chatLineSpacing().get()).doubleValue();
        int baseLineHeight = (int) ((double) MinecraftAccessor.getInstance().font.lineHeight * (spacing + 1.0));
        boolean useMinecraftFont = fontChoice == 1;
        FontRenderStyle fontStyle = useMinecraftFont ? FontRenderStyle.Minecraft : FontRenderStyle.Nebula;
        int lineHeight = useMinecraftFont ? baseLineHeight : baseLineHeight + 1;
        int bottomOffset = baseLineHeight - MathKt.roundToInt(8.0 * (spacing + 1.0) - 4.0 * spacing);
        float textOpacity = (float) (((Number) options.chatOpacity().get()).doubleValue() * 0.9 + 0.1);
        return new ChatLook(fontStyle, blur, bgOpacityPercent / 100.0F, textOpacity, lineHeight, bottomOffset, chatScale);
    }

    public static float computeChatPanelWidth(float chatScale, int guiWidth) {
        double rawWidth = ((Number) MinecraftAccessor.getInstance().options.chatWidth().get()).doubleValue();
        float configuredWidth = (float) ChatComponent.getWidth(rawWidth) / chatScale + 14.0F;
        float maxAvailableWidth = (float) (guiWidth - 4) / chatScale;
        return Math.min(configuredWidth, maxAvailableWidth);
    }

    public static boolean layoutChatEditBox(
        EditBox editBox, Rect filterButtonBounds, float inputBaselineY, float openFraction
    ) {
        float scale = (float) ((Number) MinecraftAccessor.getInstance().options.chatScale().get()).doubleValue();
        int guiScaledWidth = MinecraftAccessor.getInstance().getWindow().getGuiScaledWidth();
        float leftPx = 2.0F + 5.0F * scale;
        float defaultRightPx = 2.0F + (computeChatPanelWidth(scale, guiScaledWidth) - 5.0F) * scale;
        float guiScale = (float) MinecraftAccessor.getInstance().getWindow().getGuiScale();
        float rightPx = filterButtonBounds.isEmpty()
            ? defaultRightPx
            : Math.min(defaultRightPx, 2.0F + filterButtonBounds.getLeft() / guiScale - 2.0F);

        editBox.setX(MathKt.roundToInt(leftPx));
        editBox.setWidth(MathKt.roundToInt(rightPx - leftPx));
        editBox.setY(MathKt.roundToInt(inputBaselineY) - 10);
        editBox.setTextColor(ARGB.color(Math.max(openFraction, 0.015686275F), -2039584));
        return true;
    }

    public static int findFirstExpiredIndex(List<ChatMessageEntry> entries, float partialTicks) {
        int size = entries.size();
        for (int i = 0; i < size; i++) {
            if (entries.get(i).transformRatio(partialTicks) <= 0.0F) {
                return i;
            }
        }
        return size;
    }

    public static float computeMaxMessageOpacity(List<ChatMessageEntry> entries, int visibleCount, float partialTicks) {
        float maxOpacity = 0.0F;
        for (int i = 0; i < visibleCount; i++) {
            maxOpacity = Math.max(maxOpacity, entries.get(i).transformRatio(partialTicks, false));
            if (maxOpacity >= 1.0F) {
                return 1.0F;
            }
        }
        return maxOpacity;
    }

    public static float computeUnfocusedContentHeight(
        List<ChatMessageEntry> entries, int visibleCount, float partialTicks, float bgFade, float pixelScale, float maxHeight
    ) {
        if (visibleCount == 0) {
            return 0.0F;
        }
        float height = 4.0F * bgFade * pixelScale;
        for (int i = 0; i < visibleCount; i++) {
            ChatMessageEntry entry = entries.get(i);
            height += (float) entry.getCountPrimary() * entry.transformRatio(partialTicks, false);
            if (height >= maxHeight) {
                return maxHeight;
            }
        }
        return height;
    }

    public static boolean containsLineReference(List<GuiMessage.Line> trimmedLines, GuiMessage.Line target) {
        if (trimmedLines.isEmpty()) {
            return false;
        }
        for (GuiMessage.Line item : trimmedLines) {
            if (item == target) {
                return true;
            }
        }
        return false;
    }

    public static RebuildResult rebuildAllEntries(
        List<GuiMessage.Line> trimmedLines, List<ChatMessageEntry> previousItems, boolean historyCleared, ChatChannelTab activeTab
    ) {
        IdentityHashMap<GuiMessage, ChatMessageEntry> byParent = new IdentityHashMap<>();
        for (ChatMessageEntry existing : previousItems) {
            byParent.put(existing.getChatMessage(), existing);
        }
        ArrayList<ChatMessageEntry> rebuilt = new ArrayList<>();
        boolean hasNewMatchingEntry = false;
        for (GuiMessage.Line line : trimmedLines) {
            if (!line.endOfEntry()) {
                continue;
            }
            ChatMessageEntry prev = byParent.get(line.parent());
            ChatMessageEntry entry = resolveMessageEntry(line.parent(), prev, historyCleared);
            if (prev == null && !hasNewMatchingEntry) {
                hasNewMatchingEntry = activeTab.canHandleChatMessageEntry(entry);
            }
            rebuilt.add(entry);
        }
        return new RebuildResult(rebuilt, hasNewMatchingEntry);
    }

    private static ChatMessageEntry resolveMessageEntry(
        GuiMessage parent, ChatMessageEntry existing, boolean historyCleared
    ) {
        if (existing == null) {
            return new ChatMessageEntry(parent);
        }
        return historyCleared ? new ChatMessageEntry(parent, existing) : existing;
    }

    public static List<ChatMessageEntry> filterEntriesByTab(List<ChatMessageEntry> allItems, ChatChannelTab tab) {
        if (tab == ChatChannelTab.All) {
            return allItems;
        }
        Collection<ChatMessageEntry> filtered = new ArrayList<>();
        for (ChatMessageEntry entry : allItems) {
            if (tab.canHandleChatMessageEntry(entry)) {
                filtered.add(entry);
            }
        }
        return (List<ChatMessageEntry>) filtered;
    }

    public static float readAttachedLayoutHeight(LayoutCoordinates coords) {
        if (coords != null && coords.isAttached()) {
            long packedSize = ComposeUiReflectBridge.LayoutCoordinates_getSize_YbymL2g(coords);
            return (float) ((int) (packedSize & 4294967295L));
        }
        return 0.0F;
    }

    public static ChatMessageEntry createSystemMessageEntry(Component component) {
        return new ChatMessageEntry(new GuiMessage(0, component, null, GuiMessageSource.SYSTEM_CLIENT, null));
    }

    public static List<ChatMessageEntry> buildPromptEntries(
        ChatComponent.DisplayMode displayMode, ChatMessageEntry restrictedEntry, ChatMessageEntry queueEntry
    ) {
        if (displayMode.showRestrictedPrompt && queueEntry != null) {
            return CollectionsKt.listOf(new ChatMessageEntry[]{restrictedEntry, queueEntry});
        }
        if (displayMode.showRestrictedPrompt) {
            return CollectionsKt.listOf(restrictedEntry);
        }
        if (queueEntry != null) {
            return CollectionsKt.listOf(queueEntry);
        }
        return CollectionsKt.emptyList();
    }

    public static ChatBoundsMetrics computeScrollbarMetrics(
        List<ChatMessageEntry> visibleEntries, LazyListState listState, int defaultLineHeight, float pixelScale, float trackHeight
    ) {
        int measuredCount = 0;
        float measuredSum = 0.0F;
        for (ChatMessageEntry entry : visibleEntries) {
            if (entry.getCountPrimary() != 0) {
                measuredCount++;
                measuredSum += (float) entry.getCountPrimary();
            }
        }
        float avgItemHeight = measuredCount > 0 ? measuredSum / (float) measuredCount : (float) defaultLineHeight * pixelScale;
        int firstIdx = listState.getFirstVisibleItemIndex();
        float totalContentHeight = 4.0F * pixelScale;
        float scrollOffset = (float) listState.getFirstVisibleItemScrollOffset();

        int idx = 0;
        for (ChatMessageEntry entry : visibleEntries) {
            float itemH = entry.getCountPrimary() > 0 ? (float) entry.getCountPrimary() : avgItemHeight;
            totalContentHeight += itemH;
            if (idx < firstIdx) {
                scrollOffset += itemH;
            }
            idx++;
        }

        long viewportPacked = ComposeUiReflectBridge.LazyListLayoutInfo_getViewportSize_YbymL2g(listState.getLayoutInfo());
        float viewportH = (float) ((int) (viewportPacked & 4294967295L));
        float maxScroll = totalContentHeight - viewportH;
        if (viewportH <= 0.0F || maxScroll < 1.0F) {
            return null;
        }
        float margin = 3.0F * pixelScale;
        float usableTrack = trackHeight - 2.0F * margin;
        float thumbH = RangesKt.coerceIn(usableTrack * viewportH / totalContentHeight, Math.min(8.0F * pixelScale, usableTrack), usableTrack);
        float clampedScroll = RangesKt.coerceIn(scrollOffset, 0.0F, maxScroll);
        float thumbTop = margin + (usableTrack - thumbH) * (1.0F - clampedScroll / maxScroll);
        return new ChatBoundsMetrics(thumbTop, thumbH, usableTrack - thumbH, clampedScroll, maxScroll);
    }

    public static long toScaledOffset(double mouseX, double mouseY) {
        int guiScale = MinecraftAccessor.getInstance().getWindow().getGuiScale();
        float scaledX = (float) ((mouseX - 2.0) * (double) guiScale);
        float scaledY = (float) (mouseY * (double) guiScale);
        long xBits = (long) Float.floatToRawIntBits(scaledX);
        long yBits = (long) Float.floatToRawIntBits(scaledY);
        return ComposeUnits.offset((xBits << 32) | (yBits & 4294967295L));
    }

    public static float toRelativeTrackY(double mouseY, Rect bounds) {
        long offset = toScaledOffset(0.0, mouseY);
        float scaledY = Float.intBitsToFloat((int) (offset & 4294967295L));
        return scaledY - bounds.getTop();
    }

    public static boolean isPointInScrollbarStrip(Rect bounds, long scaledOffset, float pixelScale) {
        float x = Float.intBitsToFloat((int) (scaledOffset >> 32));
        float y = Float.intBitsToFloat((int) (scaledOffset & 4294967295L));
        return x >= bounds.getRight() - 8.0F * pixelScale
            && x < bounds.getRight()
            && y >= bounds.getTop()
            && y < bounds.getBottom();
    }

    public static Style findStyleAtCursor(
        CustomChatFeature feature, LayoutCoordinates chatCoords, float pixelScale, double mouseX, double mouseY
    ) {
        if (feature.canHandleDistance(mouseX, mouseY)
            || feature.canHandleDistanceSecondary(mouseX, mouseY)
            || ChatSuggestionsBridge.INSTANCE.canHandleDistance(mouseX, mouseY)) {
            return null;
        }
        long offset = toScaledOffset(mouseX, mouseY);
        boolean mcFont = feature.getUiState().getFont() == FontRenderStyle.Minecraft;
        int lineHeight = feature.getUiState().getLineHeight();

        for (ChatMessageEntry promptEntry : (Iterable<ChatMessageEntry>) feature.getUiStateAux()) {
            Style hit = promptEntry.resolveStyleForTimestamp(offset, mcFont, lineHeight, pixelScale);
            if (hit != null) {
                return hit;
            }
        }
        if (!ComposeUnits.rectContains(CustomChatOverlayUi.resolveBoundsRect(chatCoords), offset)) {
            return null;
        }
        List visibleEntries = feature.getUiStatePrimary();
        for (LazyListItemInfo info : feature.getLazyListState().getLayoutInfo().getVisibleItemsInfo()) {
            ChatMessageEntry entry = (ChatMessageEntry) CollectionsKt.getOrNull(visibleEntries, info.getIndex());
            if (entry != null) {
                Style hit = entry.resolveStyleForTimestamp(offset, mcFont, lineHeight, pixelScale);
                if (hit != null) {
                    return hit;
                }
            }
        }
        return null;
    }

    public static void applyStyleToGraphics(GuiGraphicsExtractor graphics, Style style) {
        if (style == null) {
            return;
        }
        MixinGuiGraphicsExtractor extractorAccess = (MixinGuiGraphicsExtractor) graphics;
        if (style.getHoverEvent() != null) {
            extractorAccess.nebulaClient$setHoveredTextStyle(style);
        }
        if (style.getClickEvent() != null) {
            extractorAccess.nebulaClient$setClickableTextStyle(style);
        }
    }

    public static String[] collectChannelLabels() {
        Iterable entries = ChatChannelTab.getEntries();
        List<String> labels = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(entries, 10));
        for (Object item : entries) {
            labels.add(((ChatChannelTab) item).getLabel());
        }
        return labels.toArray(new String[0]);
    }

    public record RebuildResult(List<ChatMessageEntry> entries, boolean hasNewMatchingMessage) {
    }
}
