package zip.nebula.client.feature.pelthunter;

import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import net.minecraft.core.BlockPos;

public enum TrapperRegion {
    MUSHROOM_DESERT(
        "Mushroom Desert",
        CollectionsKt.listOf(new BlockPos[]{new BlockPos(316, 101, -461), new BlockPos(331, 81, -379)})
    ),
    MUSHROOM_GORGE(
        "Mushroom Gorge",
        CollectionsKt.listOf(new BlockPos[]{new BlockPos(295, 52, -468), new BlockPos(250, 64, -554)})
    ),
    OVERGROWN_MUSHROOM_CAVE(
        "Overgrown Mushroom Cave",
        CollectionsKt.listOf(new BlockPos(270, 54, -434))
    ),
    GLOWING_MUSHROOM_CAVE(
        "Glowing Mushroom Cave",
        CollectionsKt.listOf(new BlockPos[]{
            new BlockPos(192, 41, -503),
            new BlockPos(225, 40, -561),
            new BlockPos(260, 54, -379)
        })
    ),
    SHEPHERDS_KEEP(
        "Shepherd's Keep",
        CollectionsKt.listOf(new BlockPos(362, 82, -390))
    ),
    OASIS(
        "Oasis",
        CollectionsKt.listOf(new BlockPos[]{new BlockPos(145, 78, -451), new BlockPos(176, 92, -542)})
    ),
    DESERT_SETTLEMENT(
        "Desert Settlement",
        CollectionsKt.listOf(new BlockPos(162, 76, -371))
    ),
    DESERT_MOUNTAIN(
        "Desert Mountain",
        CollectionsKt.listOf(new BlockPos[]{new BlockPos(252, 116, -471), new BlockPos(251, 126, -436)})
    ),
    TRAPPERS_DEN(
        "Trapper's Den",
        CollectionsKt.listOf(new BlockPos(281, 103, -546))
    ),
    JAKES_HOUSE(
        "Jake's House",
        CollectionsKt.listOf(new BlockPos(254, 181, -565))
    );

    public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    private final String label;
    private final List<BlockPos> items;

    TrapperRegion(String label, List<BlockPos> items) {
        this.label = label;
        this.items = items;
    }

    public final String getLabel() {
        return this.label;
    }

    public final List<BlockPos> getItems() {
        return this.items;
    }

    public final BlockPos getBlockPos() {
        return this.items.get(0);
    }

    public final BlockPos resolveBlockPos(int index) {
        return CollectionsKt.getOrNull(this.items, index);
    }

    public static EnumEntries getEntries() {
        return ENTRIES;
    }

    public static TrapperRegion findInText(String text) {
        for (TrapperRegion region : values()) {
            if (text.contains(region.label)) {
                return region;
            }
        }
        return null;
    }
}
