package zip.nebula.client.feature.dungeonsolvers.terminal.solver;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.IntRange;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix3x2fStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InventoryEvents.ContainerKeyEvent;
import zip.nebula.client.event.InventoryEvents.ContainerSlotRenderEvent;
import zip.nebula.client.event.RenderEvents.RenderScreenEvent;
import zip.nebula.client.event.RenderEvents.ScreenRenderPreEvent;
import zip.nebula.client.feature.dungeonsolvers.terminal.FloorSevenTerminalType;
import zip.nebula.client.feature.dungeonsolvers.terminal.TerminalBoard;
import zip.nebula.client.feature.dungeonsolvers.terminal.TerminalCell;
import zip.nebula.client.feature.dungeonsolvers.terminal.TerminalPuzzleSolver;
import zip.nebula.client.feature.dungeonsolvers.terminal.TerminalRenderHelper;
import zip.nebula.client.feature.dungeonsolvers.terminal.TerminalSolution;
import zip.nebula.client.feature.dungeonsolvers.terminal.TerminalStateTracker;
import zip.nebula.client.feature.dungeonsolvers.terminal.TerminalTransform;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class TerminalGuiSlotHelper {
    private TerminalGuiSlotHelper() {
    }

    public record PendingBoardSnapshot(int containerId, TerminalBoard board, List<ItemStack> items) {
    }

    public static String[] buildTerminalTypeLabels() {
        Iterable entries = FloorSevenTerminalType.getEntries();
        List<String> labels = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(entries, 10));
        for (Object item : entries) {
            labels.add(((FloorSevenTerminalType) item).getLabel());
        }
        return labels.toArray(new String[0]);
    }

    public static int[] buildDefaultIndices(int count) {
        int[] indices = new int[count];
        for (int i = 0; i < count; i++) {
            indices[i] = i;
        }
        return indices;
    }

    public static PendingBoardSnapshot parseInventoryUpdate(ScreenSyncTracker.NamedEntry inventory, int[] enabledTypes) {
        FloorSevenTerminalType type = FloorSevenTerminalType.Companion.computeFloorSevenTerminalType(inventory.getText());
        if (type == null || !ArraysKt.contains(enabledTypes, type.ordinal())) {
            return null;
        }

        int slotCount = inventory.getPrimaryCount();
        for (int i = 0; i < slotCount; i++) {
            if (!inventory.getLookupMap().containsKey(i)) {
                return null;
            }
        }

        List<ItemStack> copiedItems = new ArrayList<>(slotCount);
        List<TerminalCell> cells = new ArrayList<>(slotCount);
        for (int i = 0; i < slotCount; i++) {
            ItemStack stack = ((ItemStack) MapsKt.getValue(inventory.getLookupMap(), i)).copy();
            copiedItems.add(stack);
            cells.add(toTerminalCell(stack, type));
        }

        TerminalBoard board = new TerminalBoard(inventory.getText(), cells);
        return new PendingBoardSnapshot(inventory.getCount(), board, copiedItems);
    }

    private static TerminalCell toTerminalCell(ItemStack stack, FloorSevenTerminalType terminalType) {
        String itemPath = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        String hoverName = NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
        boolean naturalGlint = terminalType == FloorSevenTerminalType.STARTS_WITH
            && (stack.getItem().components().has(DataComponents.ENCHANTMENT_GLINT_OVERRIDE) || stack.is(Items.GOLDEN_APPLE));
        boolean hasGlintOverride = Objects.equals(stack.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE), true);
        return new TerminalCell(
            itemPath,
            hoverName,
            stack.getCount(),
            hasGlintOverride && !naturalGlint,
            naturalGlint,
            hasGlintOverride
        );
    }

    public static Integer extractSetSlotIndex(Packet<?> packet, int expectedContainerId) {
        if (packet instanceof ClientboundContainerSetSlotPacket setSlot && setSlot.getContainerId() == expectedContainerId) {
            return setSlot.getSlot();
        }
        return null;
    }

    public static String formatMelodyRowSummary(TerminalBoard board) {
        IntRange rows = new IntRange(1, board.getCells().size() / 9 - 2);
        return KotlinStdlib.joinToString(
            rows,
            null,
            null,
            null,
            0,
            null,
            (Function1) rowObj -> {
                int row = KotlinReflectBridge.unboxInt(rowObj);
                return ((TerminalCell) board.getCells().get(row * 9 + 7)).getItem();
            },
            31
        );
    }

    public static Integer resolveKeyboardSlot(ContainerKeyEvent event, TerminalStateTracker tracker) {
        int keyCode = event.getInput().key();
        int numberKey = keyCode - 48;
        if (tracker.getTerminalType() == FloorSevenTerminalType.MELODY
            && numberKey >= 1
            && numberKey <= TerminalPuzzleSolver.INSTANCE.resolveTerminalBoard(tracker.getServerBoard())) {
            return numberKey * 9 + 7;
        }

        boolean dropMatched = MinecraftAccessor.getInstance().options.keyDrop.matches(event.getInput());
        boolean digitMatched = keyCode >= 49 && keyCode < 58;
        if (!dropMatched && !digitMatched) {
            return null;
        }
        var window = MinecraftAccessor.getInstance().getWindow();
        double mouseX = MinecraftAccessor.getInstance().mouseHandler.getScaledXPos(window);
        double mouseY = MinecraftAccessor.getInstance().mouseHandler.getScaledYPos(window);
        return TerminalRenderHelper.INSTANCE.resolveTerminalSession(tracker, mouseX, mouseY);
    }

    public static void renderScaledScreen(ScreenRenderPreEvent event, TerminalTransform transform) {
        Matrix3x2fStack pose = event.getGraphics().pose();
        pose.pushMatrix();
        try {
            pose.translate(transform.getX(), transform.getY()).scale(transform.getScale());
            event.getScreen().extractRenderStateWithTooltipAndSubtitles(
                event.getGraphics(),
                (int) transform.toLocalX(event.getMouseX()),
                (int) transform.toLocalY(event.getMouseY()),
                event.getDelta()
            );
        } finally {
            pose.popMatrix();
        }
    }

    public static void renderVanillaOverlaySlots(
        TerminalStateTracker tracker,
        TerminalSolution solution,
        RenderScreenEvent event
    ) {
        if (!solution.isValid() || !(event.getScreen() instanceof AbstractContainerScreen<?> containerScreen)) {
            return;
        }
        GuiGraphicsExtractor drawContext = event.getDrawContext();
        for (Object item : solution.getBoardSlots()) {
            int slotIdx = ((Number) item).intValue();
            Slot slot = (Slot) CollectionsKt.getOrNull(containerScreen.getMenu().slots, slotIdx);
            if (slot == null) {
                continue;
            }
            int x = event.getLeftPos() + slot.x;
            int y = event.getTopPos() + slot.y;
            Integer fillColor = TerminalRenderHelper.INSTANCE.resolveTerminalSessionAlt(tracker, solution, slotIdx);
            if (fillColor != null) {
                drawContext.fill(x, y, x + 16, y + 16, fillColor);
            }
            String label = TerminalRenderHelper.INSTANCE.formatText(tracker, solution, slotIdx);
            if (label != null) {
                drawContext.text(MinecraftAccessor.getInstance().font, label, x + 1, y + 4, -1);
            }
        }
    }

    public static boolean shouldCancelSlotRender(
        ContainerSlotRenderEvent event,
        TerminalStateTracker tracker,
        TerminalSolution solution,
        boolean hideItems,
        boolean hideCompleted
    ) {
        int slotIndex = event.getSlot().index;
        if (!solution.getBoardSlots().contains(slotIndex) || tracker.getTerminalType() == FloorSevenTerminalType.MELODY) {
            return false;
        }
        return hideItems || (hideCompleted && !solution.getClicks().containsKey(slotIndex));
    }
}
