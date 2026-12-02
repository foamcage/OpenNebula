package zip.nebula.client.feature.slayer.voidgloom;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.feature.slayer.VoidgloomBossTracker;
import zip.nebula.client.feature.slayer.VoidgloomSlayerMacroFeature;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class VoidgloomBossTelemetryHelper {
    private static final double SUMMON_SCAN_RADIUS = 32.0;

    private VoidgloomBossTelemetryHelper() {
    }

    public static Integer parseHitShieldCount(Regex hitsPattern) {
        ArmorStand shieldStand = SlayerBossEntityTracker.INSTANCE.getSecondaryArmorStand();
        if (shieldStand == null) {
            return null;
        }
        Component customName = shieldStand.getCustomName();
        if (customName == null) {
            return null;
        }
        String text = customName.getString();
        if (text == null) {
            return null;
        }
        MatchResult match = KotlinStringUtils.regexFind(hitsPattern, text);
        if (match == null || match.getGroupValues().size() < 2) {
            return null;
        }
        String digits = match.getGroupValues().get(1);
        return digits != null ? Integer.parseInt(digits) : null;
    }

    @SuppressWarnings("unchecked")
    public static List<Guardian> scanActiveBeamGuardians(EnderMan boss) {
        AABB bounds = boss.getBoundingBox().inflate(1.0);
        Sequence<Entity> sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        List<Guardian> activeGuardians = new ArrayList<>();
        java.util.Iterator<Entity> iterator = sequence.iterator();
        while (iterator.hasNext()) {
            Entity entity = iterator.next();
            if (entity instanceof Guardian guardian && guardian.getActiveAttackTarget() != null) {
                activeGuardians.add(guardian);
            }
        }
        return activeGuardians;
    }

    public static Vec3 resolveInterpolatedPosition(LivingEntity living) {
        InterpolationHandler interpolation = living.getInterpolation();
        if (interpolation.hasActiveInterpolation()) {
            Vec3 interpPos = interpolation.position();
            if (interpPos != null) {
                return interpPos;
            }
        }
        return living.position();
    }

    public static Vec3 computeSmoothedVelocity(ArrayDeque<VoidgloomBossTracker.TimestampHolder> history, Vec3 currentVelocity) {
        if (history.size() < 2) {
            return currentVelocity;
        }
        List<Double> vxSamples = new ArrayList<>(history.size() - 1);
        List<Double> vzSamples = new ArrayList<>(history.size() - 1);
        VoidgloomBossTracker.TimestampHolder prev = null;
        for (VoidgloomBossTracker.TimestampHolder cur : history) {
            if (prev != null) {
                double dt = (double) RangesKt.coerceAtLeast(cur.getTimestamp() - prev.getTimestamp(), 1L);
                Vec3 delta = cur.getVec().subtract(prev.getVec()).scale(1.0 / dt);
                vxSamples.add(delta.x);
                vzSamples.add(delta.z);
            }
            prev = cur;
        }
        Vec3 medianVel = new Vec3(median(vxSamples), 0.0, median(vzSamples));
        return currentVelocity.add(medianVel.subtract(currentVelocity).scale(0.3));
    }

    private static double median(List<Double> values) {
        List<Double> sorted = CollectionsKt.sorted(values);
        return sorted.get(sorted.size() / 2);
    }

    @SuppressWarnings("unchecked")
    public static Vec3 scanPlayerSummonCentroid() {
        Iterable<String> ownerNames = MobHeadTextureUtil.resolveItemsForPlayer(MinecraftAccessor.getPlayer());
        List<String> prefixes = new ArrayList<>();
        for (String name : ownerNames) {
            prefixes.add(name + "'s ");
        }
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        double boxRadius = SUMMON_SCAN_RADIUS + 1.0;
        AABB bounds = new AABB(
            playerPos.x - boxRadius,
            playerPos.y - boxRadius,
            playerPos.z - boxRadius,
            playerPos.x + boxRadius,
            playerPos.y + boxRadius,
            playerPos.z + boxRadius
        );
        Sequence<Entity> entities = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        List<ArmorStand> matchingStands = SequencesKt.toList(
            SequencesKt.filter(
                entities,
                entity -> entity instanceof ArmorStand stand
                    && stand.position().distanceTo(playerPos) < SUMMON_SCAN_RADIUS
                    && matchesSummonArmorStand(prefixes, stand)
            )
        ).stream().map(e -> (ArmorStand) e).toList();

        if (matchingStands.isEmpty()) {
            return null;
        }
        Vec3 sum = Vec3.ZERO;
        for (ArmorStand stand : matchingStands) {
            sum = sum.add(stand.position());
        }
        return sum.scale(1.0 / (double) matchingStands.size());
    }

    public static boolean matchesSummonArmorStand(List<String> prefixes, ArmorStand armorStand) {
        if (SlayerBossEntityTracker.INSTANCE.canHandleEntitySecondary(armorStand)) {
            return false;
        }
        Component customName = armorStand.getCustomName();
        if (customName == null) {
            return false;
        }
        String text = customName.getString();
        if (text == null || (prefixes instanceof Collection<?> col && col.isEmpty())) {
            return false;
        }
        for (String prefix : prefixes) {
            if (text.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isGlyphGone(long currentTick, VoidgloomBossTracker.BlockPosHolder glyph) {
        if (Objects.equals(MinecraftAccessor.getLevel().getBlockState(glyph.getBlockPos()).getBlock(), Blocks.BEACON)) {
            return false;
        }
        long ageTicks = currentTick - glyph.getTimestamp();
        long serverTicks = ServerTickTracker.INSTANCE.getTotalServerTicks() - glyph.getTimestampPrimary();
        String outcome = serverTicks < 96L ? "broken" : "exploded";
        NebulaChatLogger.logText(
            VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
            "Glyph " + outcome + " after " + ageTicks + "t (server " + serverTicks + "t)"
        );
        return true;
    }
}
