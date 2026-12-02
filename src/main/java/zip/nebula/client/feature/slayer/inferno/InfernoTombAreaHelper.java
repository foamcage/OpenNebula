package zip.nebula.client.feature.slayer.inferno;

import java.util.ArrayList;
import java.util.List;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.feature.slayer.SlayerQuestTracker;
import zip.nebula.client.feature.slayer.core.HellionShieldManager;
import zip.nebula.client.feature.slayer.core.MoodyGrappleshotController;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class InfernoTombAreaHelper {

    public static final List<SpawnAreaPreset> SPAWN_AREAS = CollectionsKt.listOf(
        new SpawnAreaPreset(
            "Upper Hall",
            CollectionsKt.listOf(new BlockPos(-289, 97, -1001)),
            new AreaVolume(new IntRange(-306, -255), new IntRange(-1020, -982), RangesKt.rangeTo(96.0, 98.1))
        ),
        new SpawnAreaPreset(
            "Lower East Room",
            CollectionsKt.listOf(new BlockPos(-255, 77, -965)),
            new AreaVolume(new IntRange(-284, -225), new IntRange(-986, -927), RangesKt.rangeTo(72.0, 83.6))
        ),
        new SpawnAreaPreset(
            "Lower West Rooms",
            CollectionsKt.listOf(new BlockPos(-305, 73, -965), new BlockPos(-298, 76, -980)),
            new AreaVolume(new IntRange(-320, -285), new IntRange(-986, -940), RangesKt.rangeTo(72.0, 83.6)),
            new AreaVolume(new IntRange(-320, -275), new IntRange(-1028, -987), RangesKt.rangeTo(72.0, 83.6))
        ),
        new SpawnAreaPreset(
            "North-West Cave",
            CollectionsKt.listOf(new BlockPos(-375, 84, -1012)),
            new AreaVolume(new IntRange(-390, -330), new IntRange(-1048, -992), RangesKt.rangeTo(83.0, 90.1))
        )
    );

    public static final List<BlockPos> ALL_TOMB_WAYPOINTS = CollectionsKt.listOf(
        new BlockPos(-301, 118, -1015),
        new BlockPos(-291, 113, -1036),
        new BlockPos(-277, 102, -1022),
        new BlockPos(-270, 97, -1002),
        new BlockPos(-255, 77, -965),
        new BlockPos(-305, 73, -965),
        new BlockPos(-291, 97, -993)
    );

    private InfernoTombAreaHelper() {
    }

    public record AreaVolume(
        IntRange intRange,
        IntRange secondaryIntRange,
        ClosedFloatingPointRange<Double> closedFloatingPoint
    ) {

        public IntRange getIntRange() {
            return this.intRange;
        }

        public IntRange getSecondaryIntRange() {
            return this.secondaryIntRange;
        }

        public ClosedFloatingPointRange<Double> getClosedFloatingPoint() {
            return this.closedFloatingPoint;
        }

        public boolean contains(int blockX, int blockZ, double y, double extraMaxY) {
            if (blockX < this.intRange.getFirst() || blockX > this.intRange.getLast()) {
                return false;
            }
            if (blockZ < this.secondaryIntRange.getFirst() || blockZ > this.secondaryIntRange.getLast()) {
                return false;
            }
            double minY = this.closedFloatingPoint.getStart();
            double maxY = this.closedFloatingPoint.getEndInclusive() + extraMaxY;
            return y >= minY && y <= maxY;
        }
    }

    public record SpawnAreaPreset(String text, List<BlockPos> items, AreaVolume... innerArray) {

        public String getText() {
            return this.text;
        }

        public List<BlockPos> getItems() {
            return this.items;
        }

        public AreaVolume[] getInnerArray() {
            return this.innerArray;
        }
    }

    public static String[] getSpawnAreaNames() {
        String[] names = new String[SPAWN_AREAS.size()];
        for (int i = 0; i < SPAWN_AREAS.size(); i++) {
            names[i] = SPAWN_AREAS.get(i).getText();
        }
        return names;
    }

    public static Vec3 findFloorBelowEntity(LivingEntity entity, MutableBlockPos scratchPos) {
        ClientLevel level = MinecraftAccessor.getLevel();
        int topY = (int) Math.floor(entity.getY());
        for (int y = topY; y >= topY - 4; y--) {
            scratchPos.set(entity.getBlockX(), y, entity.getBlockZ());
            VoxelShape shape = level.getBlockState(scratchPos).getCollisionShape(level, scratchPos);
            if (!shape.isEmpty()) {
                return new Vec3(entity.getX(), (double) y + shape.max(Axis.Y), entity.getZ());
            }
        }
        return null;
    }

    public static List<BlockPos> resolveHazardAvoidanceZones(boolean atTombLocation, int[] selectedAreas) {
        if (!atTombLocation) {
            return CollectionsKt.emptyList();
        }
        if (selectedAreas.length == 0) {
            return ALL_TOMB_WAYPOINTS;
        }
        List<BlockPos> zones = new ArrayList<>();
        for (int i = 0; i < SPAWN_AREAS.size(); i++) {
            if (ArraysKt.contains(selectedAreas, i)) {
                zones.addAll(SPAWN_AREAS.get(i).getItems());
            }
        }
        return zones;
    }

    public static boolean isEntityOutsideSelectedAreas(
        LivingEntity entity,
        boolean atTombLocation,
        int[] selectedAreas,
        MutableBlockPos scratchPos
    ) {
        if (selectedAreas.length == 0 || !atTombLocation) {
            return false;
        }
        Vec3 floorPos = findFloorBelowEntity(entity, scratchPos);
        double y = floorPos != null ? floorPos.y : entity.getY();
        double extraMaxY = floorPos == null ? 6.0 : 0.0;
        int blockX = entity.getBlockX();
        int blockZ = entity.getBlockZ();

        for (int areaIdx : selectedAreas) {
            for (AreaVolume volume : SPAWN_AREAS.get(areaIdx).getInnerArray()) {
                if (volume.contains(blockX, blockZ, y, extraMaxY)) {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean verifyCombatEquipment(
        String macroName,
        boolean useRagnarock,
        boolean demonSkip,
        MoodyGrappleshotController grappleshot
    ) {
        if (useRagnarock && InfernoRagnarockHandler.INSTANCE.getRagnarockAxe() == null) {
            NebulaChatLogger.processTextPrimary(
                macroName, "Use Ragnarock is on, but there's no Ragnarock Axe in your hotbar. Fighting without it."
            );
        }
        if (demonSkip && SkyBlockMenuHelper.INSTANCE.resolveCount(new String[]{"ICE_SPRAY_WAND"}) == null) {
            NebulaChatLogger.processTextPrimary(
                macroName, "Demon Skip is on, but there's no Ice Spray Wand in your hotbar. Fighting without it."
            );
        }
        if (demonSkip && grappleshot.getMOODYGRAPPLESHOT() == null) {
            NebulaChatLogger.processTextPrimary(
                macroName, "Demon Skip is on, but there's no Moody Grappleshot in your inventory. Fighting without it."
            );
        }
        if (SlayerQuestTracker.INSTANCE.getCount() >= 2
            && (HellionShieldManager.INSTANCE.resolveIndex(HellionShieldManager.Mode.FIRE) == null
                || HellionShieldManager.INSTANCE.resolveIndex(HellionShieldManager.Mode.DARK) == null)) {
            NebulaChatLogger.processTextSecondary(
                macroName,
                "Tier 2 and up needs a fire dagger (Firedust, Kindlebane or Pyrochaos) and a dark dagger (Twilight, Mawdredge or Deathripper) in your hotbar."
            );
            return false;
        }
        return true;
    }
}
