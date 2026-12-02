package zip.nebula.client.feature.dungeonsolvers.terminal.solver;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.world.WorldUtils;

public final class SimonSaysButtonTracker {
    private List<BlockPos> items = CollectionsKt.emptyList();
    private final Set<BlockPos> trackedSet = new LinkedHashSet<>();
    private final List<BlockPos> activeItems = new ArrayList<>();
    private int counter;
    private int activeCounter;

    public static List<BlockPos> buildButtonGrid() {
        List<BlockPos> positions = new ArrayList<>(16);
        for (int y = 120; y <= 123; y++) {
            for (int z = 92; z <= 95; z++) {
                positions.add(new BlockPos(110, y, z));
            }
        }
        return positions;
    }

    public static List<BlockPos> collectSequenceItems(List<BlockPos> rawItems, boolean trimToRoundLength) {
        if (!trimToRoundLength) {
            return CollectionsKt.toList(rawItems);
        }
        int count = rawItems.size();
        int takeCount;
        if (count == 0) {
            takeCount = 0;
        } else if (count == 1) {
            takeCount = 1;
        } else if (count < 4) {
            takeCount = 2;
        } else if (count < 7) {
            takeCount = 3;
        } else if (count < 10) {
            takeCount = 4;
        } else {
            takeCount = 5;
        }
        return CollectionsKt.takeLast(rawItems, takeCount);
    }

    public static void renderButtons(
        Render3DEvent event,
        List<BlockPos> remainingButtons,
        int baseOffset,
        Color firstColor,
        Color secondColor,
        Color otherColor,
        boolean showNumbers,
        boolean depthTest
    ) {
        for (BlockPos pos : CollectionsKt.distinct(remainingButtons)) {
            int firstIndex = remainingButtons.indexOf(pos);
            Color color = switch (firstIndex) {
                case 0 -> firstColor;
                case 1 -> secondColor;
                default -> otherColor;
            };
            AABB bounds = new AABB(
                pos.getX() + 0.875,
                pos.getY() + 0.375,
                pos.getZ() + 0.3125,
                pos.getX() + 1.0,
                pos.getY() + 0.625,
                pos.getZ() + 0.6875
            );
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE,
                event,
                bounds,
                ColorUtil.withAlpha(color, 80),
                color,
                0.0,
                depthTest,
                depthTest,
                8,
                null
            );

            if (showNumbers) {
                List<Integer> matchingIndices = collectMatchingIndices(remainingButtons, pos);
                String label = KotlinStringUtils.joinToString(
                    matchingIndices,
                    ", ",
                    (Function1) num -> String.valueOf(baseOffset + KotlinReflectBridge.unboxInt(num) + 1)
                );
                WorldRender3D.handleWorldRender(
                    WorldRender3D.INSTANCE,
                    event,
                    WorldUtils.centerOf(pos).add(0.25, 0.3, 0.0),
                    Component.literal(label),
                    null,
                    depthTest,
                    0.0,
                    false,
                    0.0F,
                    null,
                    244,
                    null
                );
            }
        }
    }

    private static List<Integer> collectMatchingIndices(List<BlockPos> buttons, BlockPos targetPos) {
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < buttons.size(); i++) {
            if (Objects.equals(buttons.get(i), targetPos)) {
                indices.add(i);
            }
        }
        return indices;
    }

    public int getCounter() {
        return this.counter;
    }

    public int getActiveCounter() {
        return this.activeCounter;
    }

    public void recordSaysButton(BlockPos pos, boolean powered) {
        if (powered) {
            if (this.trackedSet.add(pos)) {
                this.activeItems.add(pos);
            }
        } else {
            this.trackedSet.remove(pos);
        }
        this.advanceFromObservedButtons();
    }

    public void updateSaysButton() {
        this.counter = this.activeCounter;
    }

    public boolean canSaysButton(BlockPos pos) {
        if (!Objects.equals(this.getSaysButton(), pos)) {
            return false;
        }
        this.counter++;
        return true;
    }

    public List<BlockPos> getItems() {
        return CollectionsKt.drop(this.items, this.counter);
    }

    public void resetSaysButton() {
        this.items = CollectionsKt.emptyList();
        this.trackedSet.clear();
        this.activeItems.clear();
        this.counter = 0;
        this.activeCounter = 0;
    }

    private void advanceFromObservedButtons() {
        if (this.items.isEmpty()) {
            return;
        }
        for (BlockPos pressedPos : this.activeItems) {
            int matchedIdx = findIndexFrom(this.items, pressedPos, this.activeCounter);
            if (matchedIdx >= 0) {
                this.activeCounter = matchedIdx + 1;
                this.counter = Math.max(this.counter, this.activeCounter);
            }
        }
        this.activeItems.clear();
    }

    private static int findIndexFrom(List<BlockPos> list, BlockPos target, int startIdx) {
        for (int i = startIdx; i < list.size(); i++) {
            if (Objects.equals(list.get(i), target)) {
                return i;
            }
        }
        return -1;
    }

    public BlockPos getSaysButton() {
        return (BlockPos) CollectionsKt.getOrNull(this.items, this.counter);
    }

    public void setItems(List<BlockPos> list) {
        this.items = CollectionsKt.toList(list);
        this.counter = 0;
        this.activeCounter = 0;
        this.advanceFromObservedButtons();
    }
}
