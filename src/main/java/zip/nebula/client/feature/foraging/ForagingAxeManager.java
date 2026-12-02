package zip.nebula.client.feature.foraging;

import com.github.benmanes.caffeine.cache.Cache;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.feature.foraging.harvester.ForagingAxeTrajectoryHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;

public final class ForagingAxeManager {
    public static final ForagingAxeManager INSTANCE = new ForagingAxeManager();
    public static final Comparator ENTRY_COMPARATOR;
    public static boolean ENABLED;

    static {
        setENABLED(true);
        Comparator visibleTicksDesc = (a, b) -> ComparisonsKt.compareValues(
            ((HitPlan) b).getVisibleTicks(),
            ((HitPlan) a).getVisibleTicks()
        );
        ENTRY_COMPARATOR = new PrimaryEntryComparator(new EntryComparator(visibleTicksDesc));
    }

    public static void setENABLED(boolean flag) {
        ENABLED = flag;
    }

    public static final boolean matchesItemSet(Set set, BlockPos pos, BlockState blockState) {
        return !set.contains(pos);
    }

    public static final double resolveDistanceAlt(BlockPos pos) {
        return 0.0;
    }

    public final Comparator getENTRY_COMPARATOR() {
        return ENTRY_COMPARATOR;
    }

    public final Integer getIndex() {
        return ForagingAxeTrajectoryHelper.findBestAxeHotbarSlot();
    }

    public final boolean hasState() {
        Integer slot = this.getIndex();
        if (slot == null) {
            return false;
        }
        int idx = slot;
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "foraging-axe", null, 4, null);
        double sweep = ForagingAxeTrajectoryHelper.parseSweepStat(
            MinecraftAccessor.getPlayer().getInventory().getItem(idx)
        );
        ForagingMacroFeature.INSTANCE.applyLabel("Selected axe with Sweep: " + sweep);
        return true;
    }

    public final BlockPos resolveBlockPos(BlockPos targetPos, double reach, Set excluded, Set passthrough, Function1 extraCost) {
        return ForagingAxeTrajectoryHelper.findBestStandBlock(targetPos, reach, excluded, passthrough, extraCost);
    }

    public static BlockPos invokeWithDefaults(
        ForagingAxeManager manager,
        BlockPos targetPos,
        double reach,
        Set excluded,
        Set passthrough,
        Function1 extraCost,
        int mask,
        Object marker
    ) {
        if ((mask & 16) != 0) {
            extraCost = pos -> ForagingAxeManager.resolveDistanceAlt((BlockPos) pos);
        }
        return manager.resolveBlockPos(targetPos, reach, excluded, passthrough, extraCost);
    }

    public final List resolveItems(Vec3 startPos, boolean jumpFromGround) {
        return ForagingAxeTrajectoryHelper.simulateJumpTrajectory(startPos, jumpFromGround);
    }

    public static List valueWithDefaults(ForagingAxeManager manager, Vec3 startPos, boolean jumpFromGround, int mask, Object marker) {
        if ((mask & 1) != 0) {
            startPos = MinecraftAccessor.getPlayer().position();
        }
        if ((mask & 2) != 0) {
            jumpFromGround = true;
        }
        return manager.resolveItems(startPos, jumpFromGround);
    }

    public final List resolveItems(List trajectory, List targetBlocks, double reach) {
        return ForagingAxeTrajectoryHelper.computeAirborneHitPlans(trajectory, targetBlocks, reach);
    }

    public final HitPlan resolveItemsPrimary(List trajectory, List targetBlocks, double reach) {
        return (HitPlan) CollectionsKt.minWithOrNull(this.resolveItems(trajectory, targetBlocks, reach), ENTRY_COMPARATOR);
    }

    public static HitPlan invokeWithDefaults(
        ForagingAxeManager manager,
        List trajectory,
        List targetBlocks,
        double reach,
        int mask,
        Object marker
    ) {
        if ((mask & 4) != 0) {
            reach = 4.4;
        }
        return manager.resolveItemsPrimary(trajectory, targetBlocks, reach);
    }

    public final Vec3 resolvePosition(BlockPos pos, Vec3 eyePos, double reach, Vec3 preferredPoint) {
        return ForagingAxeTrajectoryHelper.resolveAimPointOnBlock(pos, eyePos, reach, preferredPoint);
    }

    public static Vec3 invokeWithDefaults(
        ForagingAxeManager manager,
        BlockPos pos,
        Vec3 eyePos,
        double reach,
        Vec3 preferredPoint,
        int mask,
        Object marker
    ) {
        if ((mask & 8) != 0) {
            preferredPoint = null;
        }
        return manager.resolvePosition(pos, eyePos, reach, preferredPoint);
    }

    public final Vec3 resolvePosition(BlockPos pos) {
        Vec3 center = WorldUtils.centerOf(pos);
        double horizDist = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().getEyePosition(), center);
        double dropCompensation = (double) 0.005F * Math.pow(horizDist, 2.0) / 2.0;
        return center.add(0.0, dropCompensation, 0.0);
    }

    public final NamedSettingOption resolveTarget(SkyBlockProfileTracker.Stage stage, String subArea) {
        return ForagingAxeTrajectoryHelper.resolveTravelRoute(stage, subArea);
    }

    public final Mode resolveBlockPosAlt(
        BlockPos targetPos,
        CooldownTimer cooldownTimer,
        Cache attemptCache,
        int maxAttempts,
        boolean clickWhenObstructed
    ) {
        return ForagingAxeTrajectoryHelper.executeRightClickThrow(
            this, targetPos, cooldownTimer, attemptCache, maxAttempts, clickWhenObstructed
        );
    }

    public static Mode invokeWithDefaultsAlt(
        ForagingAxeManager manager,
        BlockPos targetPos,
        CooldownTimer cooldownTimer,
        Cache attemptCache,
        int maxAttempts,
        boolean clickWhenObstructed,
        int mask,
        Object marker
    ) {
        if ((mask & 8) != 0) {
            maxAttempts = 3;
        }
        if ((mask & 16) != 0) {
            clickWhenObstructed = true;
        }
        return manager.resolveBlockPosAlt(targetPos, cooldownTimer, attemptCache, maxAttempts, clickWhenObstructed);
    }

    public record HitPlan(BlockPos block, Vec3 point, int visibleTicks, int firstTick) {
        public HitPlan(BlockPos pos, Vec3 vec, int visibleTicks, int firstTick, int mask, DefaultConstructorMarker defaultMarker) {
            this(pos, vec, (mask & 4) != 0 ? 0 : visibleTicks, (mask & 8) != 0 ? 0 : firstTick);
        }

        public HitPlan(BlockPos pos, Vec3 vec) {
            this(pos, vec, 0, 0, 12, null);
        }

        public BlockPos getBlock() { return this.block; }
        public Vec3 getPoint() { return this.point; }
        public int getVisibleTicks() { return this.visibleTicks; }
        public int getFirstTick() { return this.firstTick; }
    }

    public static final class EntryComparator implements Comparator {
        public final Comparator entryComparator;

        public EntryComparator(Comparator entryComparator) {
            this.entryComparator = entryComparator;
        }

        @Override
        public final int compare(Object a, Object b) {
            int primary = this.entryComparator.compare(a, b);
            if (primary != 0) {
                return primary;
            }
            return ComparisonsKt.compareValues(((HitPlan) a).getFirstTick(), ((HitPlan) b).getFirstTick());
        }
    }

    public static final class PrimaryEntryComparator implements Comparator {
        public final Comparator entryComparator;

        public PrimaryEntryComparator(Comparator entryComparator) {
            this.entryComparator = entryComparator;
        }

        @Override
        public final int compare(Object a, Object b) {
            int primary = this.entryComparator.compare(a, b);
            if (primary != 0) {
                return primary;
            }
            return ComparisonsKt.compareValues(((HitPlan) a).getBlock().getY(), ((HitPlan) b).getBlock().getY());
        }
    }

    public record TrajectoryPoint(int tick, Vec3 feetPos, Vec3 eyePos, boolean onGround) {
        public int getTick() { return this.tick; }
        public Vec3 getFeetPos() { return this.feetPos; }
        public Vec3 getEyePos() { return this.eyePos; }
        public boolean isOnGround() { return this.onGround; }
    }

    public enum Mode {
        ROTATING,
        WAITING,
        OBSTRUCTED,
        CLICKED,
        MAX_ATTEMPTS;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public record ForagingIslandData(
        BlockPos forwardPad,
        BlockPos backwardPad,
        BlockPos forwardDestination,
        BlockPos backwardDestination
    ) {
        public BlockPos getForwardPad() { return this.forwardPad; }
        public BlockPos getBackwardPad() { return this.backwardPad; }
        public BlockPos getForwardDestination() { return this.forwardDestination; }
        public BlockPos getBackwardDestination() { return this.backwardDestination; }
    }
}
