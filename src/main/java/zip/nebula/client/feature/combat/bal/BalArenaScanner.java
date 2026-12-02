package zip.nebula.client.feature.combat.bal;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.random.Random;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.autonucleus.crystal.CrystalChamberDetector;
import zip.nebula.client.feature.autonucleus.crystal.CrystalHollowsConstants;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.mining.HeatManagementTask;
import zip.nebula.client.feature.miningqol.core.StructureScannerFeature;
import zip.nebula.client.skyblock.item.ArrowQuiverRefillTask;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class BalArenaScanner {
    private static final Function1 IS_MAGMA_CUBE = obj -> obj instanceof MagmaCube;
    private static final Function1 IS_ALIVE_CUBE = obj -> ((MagmaCube) obj).isAlive();
    private static final Function1 IS_ARMOR_STAND = obj -> obj instanceof ArmorStand;

    private BalArenaScanner() {
    }

    public static boolean isStandingOnPedestal(CrystalChamberDetector.ChamberBox chamberBox) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double minY = (double) chamberBox.getTop() + 0.5;
        return player.getY() >= minY
            && chamberBox.getBounds().inflate(0.3, 0.0, 0.3).contains(player.getX(), minY, player.getZ());
    }

    public static boolean isKnockedOffPedestal() {
        CrystalChamberDetector.ChamberBox chamberBox = BalBossFightTask.activeMagmaCubeFilter;
        return chamberBox != null && !isStandingOnPedestal(chamberBox);
    }

    public static boolean hasClearLineOfSight(CrystalChamberDetector.ChamberBox chamberBox, Vec3 fromFeet, double extraEyeHeight, Vec3 targetPoint) {
        return chamberBox.getBounds().clip(fromFeet.add(0.0, 1.27 + extraEyeHeight, 0.0), targetPoint).isEmpty();
    }

    public static Vec3 resolveBalAimCenter(CrystalChamberDetector.ChamberBox chamberBox) {
        Vec3 tracked = BalBossFightTask.targetPosition;
        return tracked != null ? tracked : Vec3.atCenterOf(chamberBox.getCrystal().south(16));
    }

    public static boolean isSpotOccupiedByOtherPlayer(BlockPos pos) {
        LocalPlayer self = MinecraftAccessor.getPlayer();
        Vec3 spotBottom = Vec3.atBottomCenterOf(pos);
        for (AbstractClientPlayer other : MinecraftAccessor.getLevel().players()) {
            if (other != self
                && other.isAlive()
                && !other.isSpectator()
                && Math.abs(other.getY() - spotBottom.y) < 1.5
                && WorldUtils.horizontalDistance(other.position(), spotBottom) < 0.8) {
                return true;
            }
        }
        return false;
    }

    public static BlockPos selectPedestalShootSpot(CrystalChamberDetector.ChamberBox chamberBox) {
        List<BlockPos> topSpots = new ArrayList<>();
        for (Object barrierObj : chamberBox.getBarriers()) {
            BlockPos barrier = (BlockPos) barrierObj;
            if (barrier.getY() == chamberBox.getTop()) {
                topSpots.add(barrier.above());
            }
        }
        List<BlockPos> freeSpots = new ArrayList<>();
        for (BlockPos candidate : topSpots) {
            if (!isSpotOccupiedByOtherPlayer(candidate)) {
                freeSpots.add(candidate);
            }
        }
        List<BlockPos> freshSpots = new ArrayList<>();
        for (BlockPos candidate : freeSpots) {
            if (!Objects.equals(candidate, BalBossFightTask.activeTargetPos)) {
                freshSpots.add(candidate);
            }
        }
        BlockPos chosen = CollectionsKt.randomOrNull(freshSpots, Random.Default);
        if (chosen == null) {
            chosen = CollectionsKt.randomOrNull(freeSpots, Random.Default);
            if (chosen == null) {
                return null;
            }
        }
        BalBossFightTask.active = !hasClearLineOfSight(
            chamberBox, Vec3.atBottomCenterOf(chosen), 0.0, resolveBalAimCenter(chamberBox)
        );
        String jumpSuffix = BalBossFightTask.active ? ", jumping" : "";
        String prevSpot = BalBossFightTask.activeTargetPos != null ? BalBossFightTask.activeTargetPos.toShortString() : null;
        NebulaChatLogger.logText(
            "Bal",
            "Shooting from " + chosen.toShortString() + jumpSuffix + ", "
                + freeSpots.size() + " of " + topSpots.size() + " blocks free, last fight from " + prevSpot
        );
        BalBossFightTask.targetPos = chosen;
        BalBossFightTask.activeTargetPos = chosen;
        return chosen;
    }

    public static void searchOrWalkToPedestal(BalBossFightTask task) {
        if (BalBossFightTask.counter % 20 != 1) {
            return;
        }
        LivingEntity bal = findActiveBalTarget(task);
        BlockPos balPos = bal != null ? bal.blockPosition() : null;
        BlockPos khazadPos = StructureScannerFeature.INSTANCE.resolveBlockPos("Khazad-d\u00fbm");
        List<BlockPos> anchors = CollectionsKt.listOfNotNull(MinecraftAccessor.getPlayer().blockPosition(), balPos, khazadPos);
        for (BlockPos anchor : anchors) {
            CrystalChamberDetector.ChamberBox found = CrystalChamberDetector.INSTANCE.findNearestChamber(anchor, 16);
            if (found != null) {
                BalBossFightTask.activeMagmaCubeFilter = found;
                NebulaChatLogger.logText(
                    "Bal",
                    "Topaz pedestal at " + found.getCrystal().toShortString() + " (searched around " + anchor.toShortString() + ")"
                );
                return;
            }
        }
        BlockPos fallback;
        if (balPos != null) {
            fallback = balPos;
        } else if (khazadPos != null) {
            fallback = khazadPos;
        } else {
            fallback = BalBossFightTask.currentTargetPos;
        }
        BalBossFightTask.currentTargetPos = fallback;
        if (fallback == null) {
            task.failWithReason("Khazad-d\u00fbm's position isn't known. Turn on the Structure Scanner or get close to Bal.");
        } else if (MinecraftAccessor.getPlayer().blockPosition().closerThan(fallback, 4.0)) {
            task.failWithReason("No Topaz pedestal near Khazad-d\u00fbm.");
        } else {
            task.walkToPos(fallback, 3.0);
        }
    }

    public static int findLargestAliveCubeSize() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return 0;
        }
        AABB bounds = WorldUtils.cubeAround(player.position(), 48.0);
        Sequence<?> cubes = SequencesKt.filter(
            SequencesKt.filter(MobHeadTextureUtil.resolveSequenceForBounds(bounds), IS_MAGMA_CUBE),
            IS_ALIVE_CUBE
        );
        int maxSize = 0;
        Iterator<?> it = cubes.iterator();
        while (it.hasNext()) {
            MagmaCube cube = (MagmaCube) it.next();
            if (cube.getSize() > maxSize) {
                maxSize = cube.getSize();
            }
        }
        return maxSize;
    }

    public static LivingEntity findActiveBalTarget(BalBossFightTask task) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        }
        AABB bounds = WorldUtils.cubeAround(player.position(), 48.0);
        MagmaCube largest = findLargestMagmaCubeInBounds(bounds);
        if (largest == null || largest.getSize() < 10) {
            BalBossFightTask.secondaryCounter = 0;
            if (BalBossFightTask.rotationHandle == null) {
                updateTargetPositionFromBalStand(bounds);
            }
            return null;
        }
        BalBossFightTask.targetPosition = largest.position();
        long nowMs = System.currentTimeMillis();
        int prevSize = BalBossFightTask.secondaryCounter;
        if (largest.getSize() > prevSize && (prevSize > 0 || task.getBossFightNow() != null)) {
            BalBossFightTask.pendingLastTimestamp = nowMs;
        }
        if (largest.getSize() < prevSize && BalBossFightTask.cachedLastTimestamp <= BalBossFightTask.nextLastTimestamp) {
            NebulaChatLogger.logText(
                "Bal",
                "Bal shrinks (size " + prevSize + " to " + largest.getSize() + ") with no defeat told, it's sinking"
            );
            BalBossFightTask.cachedLastTimestamp = nowMs;
        }
        BalBossFightTask.secondaryCounter = largest.getSize();
        if (nowMs - BalBossFightTask.pendingLastTimestamp < 1500L) {
            return null;
        }
        if (BalBossFightTask.cachedLastTimestamp > BalBossFightTask.nextLastTimestamp
            && nowMs - BalBossFightTask.cachedLastTimestamp < 90000L) {
            return null;
        }
        return largest;
    }

    private static MagmaCube findLargestMagmaCubeInBounds(AABB bounds) {
        Sequence<?> cubes = SequencesKt.filter(
            SequencesKt.filter(MobHeadTextureUtil.resolveSequenceForBounds(bounds), IS_MAGMA_CUBE),
            IS_ALIVE_CUBE
        );
        Iterator<?> it = cubes.iterator();
        MagmaCube best = null;
        int bestSize = Integer.MIN_VALUE;
        while (it.hasNext()) {
            MagmaCube candidate = (MagmaCube) it.next();
            if (candidate.getSize() > bestSize) {
                best = candidate;
                bestSize = candidate.getSize();
            }
        }
        return best;
    }

    private static void updateTargetPositionFromBalStand(AABB bounds) {
        Sequence<?> stands = SequencesKt.filter(MobHeadTextureUtil.resolveSequenceForBounds(bounds), IS_ARMOR_STAND);
        Iterator<?> it = stands.iterator();
        while (it.hasNext()) {
            ArmorStand stand = (ArmorStand) it.next();
            if (matchesBalArmorStand(stand)) {
                BalBossFightTask.targetPosition = stand.position().subtract(0.0, 15.0, 0.0);
                return;
            }
        }
    }

    public static boolean matchesBalArmorStand(ArmorStand armorStand) {
        Regex balRegex = CrystalHollowsConstants.getBAL_NAME_REGEX();
        String parsed = parseArmorStandName(armorStand);
        return balRegex.containsMatchIn(parsed != null ? parsed : "");
    }

    public static String parseArmorStandName(ArmorStand armorStand) {
        Component customName = armorStand.getCustomName();
        if (customName == null) {
            return null;
        }
        String raw = customName.getString();
        if (raw == null) {
            return null;
        }
        String parsed = NebulaRuntime.parseTextSecondary(raw);
        return parsed != null ? StringsKt.trim(parsed).toString() : null;
    }

    public static String formatDiagnostics(BalBossFightTask task) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return task.getFightPhase().name();
        }
        String boxSummary = formatBoxSummary(player);
        String targetSummary = formatTargetEntitySummary();
        AABB bounds = WorldUtils.cubeAround(player.position(), 48.0);
        String tagsSummary = formatNearbyBalTags(bounds);
        String cubesSummary = formatBiggestCubes(bounds);
        String damageShown = formatRecentDamageTags();
        long nowMs = System.currentTimeMillis();
        return task.getFightPhase()
            + ", " + boxSummary
            + ", tags " + tagsSummary
            + ", biggest cubes " + cubesSummary
            + ", fought " + targetSummary
            + ", hit " + BalBossFightTask.cachedActive
            + ", hurt " + formatRelativeSeconds(nowMs, BalBossFightTask.primaryLastTimestamp)
            + ", damage shown [" + damageShown + "]"
            + ", defeated " + formatRelativeSeconds(nowMs, BalBossFightTask.cachedLastTimestamp)
            + ", spawned " + formatRelativeSeconds(nowMs, BalBossFightTask.nextLastTimestamp)
            + ", waiting " + formatRelativeSeconds(nowMs, BalBossFightTask.currentLastTimestamp)
            + ", knocked off " + BalBossFightTask.pendingActive
            + ", recovered " + BalBossFightTask.targetActive
            + ", walking " + BalBossFightTask.primaryActive
            + ", combat " + FireVeilController.INSTANCE.isRunning()
            + ", arrows refill " + ArrowQuiverRefillTask.INSTANCE.isRunning()
            + ", heat " + HeatManagementTask.INSTANCE.isRunning();
    }

    private static String formatBoxSummary(LocalPlayer player) {
        CrystalChamberDetector.ChamberBox chamberBox = BalBossFightTask.activeMagmaCubeFilter;
        if (chamberBox == null) {
            String anchor = BalBossFightTask.currentTargetPos != null ? BalBossFightTask.currentTargetPos.toShortString() : null;
            return "no box (anchor " + anchor + ")";
        }
        BlockPos spot = BalBossFightTask.targetPos;
        Float horizDist = spot != null ? (float) WorldUtils.horizontalDistance(player.position(), Vec3.atBottomCenterOf(spot)) : null;
        String spotText = spot != null ? spot.toShortString() : null;
        return "box " + chamberBox.getCrystal().toShortString()
            + " top y " + chamberBox.getTop()
            + ", " + horizDist + " sideways from the spot " + spotText
            + ", feet " + (float) player.getY();
    }

    private static String formatTargetEntitySummary() {
        LivingEntity entity = BalBossFightTask.livingEntity;
        if (entity == null) {
            return "none";
        }
        return "#" + entity.getId()
            + " at " + entity.blockPosition().toShortString()
            + " " + entity.getHealth() + "hp alive " + entity.isAlive();
    }

    private static String formatNearbyBalTags(AABB bounds) {
        Sequence<?> stands = SequencesKt.filter(
            SequencesKt.filter(MobHeadTextureUtil.resolveSequenceForBounds(bounds), IS_ARMOR_STAND),
            obj -> matchesBalArmorStand((ArmorStand) obj)
        );
        String joined = KotlinReflectBridge.SequencesKt_joinToString$default(
            stands, null, null, null, 0, null,
            (Function1) obj -> formatStandTag((ArmorStand) obj), 31, null
        );
        return joined.isEmpty() ? "none" : joined;
    }

    private static String formatBiggestCubes(AABB bounds) {
        Comparator<Object> bySizeDesc = (left, right) -> ComparisonsKt.compareValues(
            ((MagmaCube) right).getSize(), ((MagmaCube) left).getSize()
        );
        Sequence<?> topCubes = SequencesKt.take(
            SequencesKt.sortedWith(
                SequencesKt.filter(MobHeadTextureUtil.resolveSequenceForBounds(bounds), IS_MAGMA_CUBE),
                bySizeDesc
            ),
            3
        );
        String joined = KotlinReflectBridge.SequencesKt_joinToString$default(
            topCubes, null, null, null, 0, null,
            (Function1) obj -> formatCubeSummary((MagmaCube) obj), 31, null
        );
        return joined.isEmpty() ? "none" : joined;
    }

    private static String formatRecentDamageTags() {
        LivingEntity entity = BalBossFightTask.livingEntity;
        if (entity == null) {
            return null;
        }
        Sequence<?> damageTexts = SequencesKt.take(
            SequencesKt.filter(
                SequencesKt.mapNotNull(
                    SequencesKt.filter(MobHeadTextureUtil.resolveSequenceForBounds(entity.getBoundingBox().inflate(4.0)), IS_ARMOR_STAND),
                    (Function1) obj -> parseArmorStandName((ArmorStand) obj)
                ),
                (Function1) obj -> startsWithDigit((String) obj)
            ),
            3
        );
        return KotlinReflectBridge.SequencesKt_joinToString$default(damageTexts, null, null, null, 0, null, null, 63, null);
    }

    public static CharSequence formatStandTag(ArmorStand stand) {
        String parsed = parseArmorStandName(stand);
        return stand.blockPosition().toShortString() + " \"" + parsed + "\"";
    }

    public static CharSequence formatCubeSummary(MagmaCube cube) {
        return "#" + cube.getId() + " size " + cube.getSize()
            + " at " + cube.blockPosition().toShortString() + " alive " + cube.isAlive();
    }

    public static boolean startsWithDigit(String text) {
        Character ch = StringsKt.firstOrNull(text);
        return ch != null && Character.isDigit(ch);
    }

    public static String formatRelativeSeconds(long nowMs, long ts) {
        return ts == 0L ? "never" : ((nowMs - ts) / 1000L) + "s ago";
    }
}
