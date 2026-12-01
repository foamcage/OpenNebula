package zip.nebula.client.feature.mining.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.FunctionReferenceImpl;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.BlockCandidateStrategy;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.mining.block.ConfigurableBlockSelector;
import zip.nebula.client.feature.mining.block.MiningBlock;
import zip.nebula.client.feature.mining.block.MiningBlockPresets;
import zip.nebula.client.feature.mining.block.MiningBlockScorer;
public final class MiningTargetProfiles {

    public static final MiningTargetProfiles INSTANCE = new MiningTargetProfiles();

    public static final Map MITHRIL_TIER_WEIGHTS;

    private MiningBlock resolveMithrilBlockType(BlockState blockState) {
        Iterable pureRedstonePreset = MiningBlockPresets.HighMithril.INSTANCE.getPureRedstonePreset();
        for (Object item : pureRedstonePreset) {
            MiningBlock miningBlock = (MiningBlock) item;
            if (miningBlock.matchesState(blockState)) {
                return (MiningBlock) item;
            }
        }
        throw new NoSuchElementException("Collection contains no element matching the predicate.");
    }

    private double breakTicks(MiningBlock miningBlock) {
        double value = MiningStatsFetcher.INSTANCE.resolveDistanceForMiningBlock(miningBlock);
        if (value <= 0.0) {
            return (double) miningBlock.getStrength() / 100.0;
        } else {
            return value > (double) (30 * miningBlock.getStrength()) ? 1.0 : Math.max(4.0, 30.0 * (double) miningBlock.getStrength() / value);
        }
    }

    private double highestTierTicks(MiningBlock miningBlock) {
        return (double) (-((Number) MapsKt.getValue(MITHRIL_TIER_WEIGHTS, miningBlock)).intValue()) * 3.0;
    }

    public final double scoreMithrilState(BlockState blockState, boolean flag, boolean flag2) {
        Iterable pureRedstonePreset = MiningBlockPresets.HighMithril.INSTANCE.getPureRedstonePreset();
        Iterator it = pureRedstonePreset.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                MiningBlock miningBlock = (MiningBlock) item;
                if (!miningBlock.matchesState(blockState)) {
                    continue;
                }
                obj = item;
                break;
            }
        obj = (MiningBlock) obj;
        if ((MiningBlock) obj == null) {
            return 0.0;
        } else {
            MiningBlock miningBlock2 = (MiningBlock) obj;
            return (flag ? this.highestTierTicks(miningBlock2) : this.breakTicks(miningBlock2)) - (flag2 && Objects.equals(miningBlock2, MiningBlockPresets.HighMithril.INSTANCE.getTitaniumPreset()) ? 40.0 : 0.0);
        }
    }

    private double rotationAnglePenalty(Rotation rotation, BlockPos pos) {
        return (double) Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos), null, 2, null).computeDistance(rotation) / 15.0;
    }

    private Function2 buildPrimaryBlockScorer(Function1 callback) {
        return ((kotlin.jvm.functions.Function2) (pos, blockState) -> MiningTargetProfiles.scorePrimaryWithWeightFn(callback, (BlockPos) pos, (BlockState) blockState));
    }

    private Function3 buildNextBlockScorer(Function1 callback) {
        return ((kotlin.jvm.functions.Function3) (pos, pos2, blockState) -> MiningTargetProfiles.scoreChainedWithWeightFn(callback, (BlockPos) pos, (BlockPos) pos2, (BlockState) blockState));
    }

    private Function2 buildTitaniumPriorityScorer(Function0 action, Function0 action2, boolean flag) {
        return ((kotlin.jvm.functions.Function2) (pos, blockState) -> MiningTargetProfiles.scoreWithTitaniumBonus(action2, flag, action, (BlockPos) pos, (BlockState) blockState));
    }

    public final ConfigurableBlockSelector createMithrilFastestProfile(double doubleVal, Function0 action, Function2 block, boolean flag, BlockCandidateStrategy blockCandidateStrategy, Function0 action2) {
        return new ConfigurableBlockSelector(doubleVal + (double) 1, MiningBlockPresets.HighMithril.INSTANCE.getPureRedstonePreset(), block, this.buildPrimaryBlockScorer(((kotlin.jvm.functions.Function1) (_a0) -> MiningTargetProfiles.accessBreakTicks((MiningTargetProfiles) (this), ((zip.nebula.client.feature.mining.block.MiningBlock) _a0)))), this.buildNextBlockScorer(((kotlin.jvm.functions.Function1) (_a0) -> MiningTargetProfiles.accessBreakTicks((MiningTargetProfiles) (this), ((zip.nebula.client.feature.mining.block.MiningBlock) _a0)))), this.buildTitaniumPriorityScorer(action2, action, flag), blockCandidateStrategy);
    }

    public static ConfigurableBlockSelector createMithrilFastestProfileDefault(MiningTargetProfiles miningTargetProfiles, double doubleVal, Function0 action, Function2 block, boolean flag, BlockCandidateStrategy blockCandidateStrategy, Function0 action2, int idx, Object obj) {
        if ((idx & 8) != 0) {
            flag = false;
        }
        if ((idx & 16) != 0) {
            blockCandidateStrategy = BlockCandidateStrategy.Neutral.INSTANCE;
        }
        if ((idx & 32) != 0) {
            action2 = ((kotlin.jvm.functions.Function0) MiningTargetProfiles::disableTitaniumBoostDefault);
        }
        return miningTargetProfiles.createMithrilFastestProfile(doubleVal, action, block, flag, blockCandidateStrategy, action2);
    }

    public final ConfigurableBlockSelector createMithrilHighestTierProfile(double doubleVal, Function0 action, Function2 block, boolean flag, BlockCandidateStrategy blockCandidateStrategy) {
        return new ConfigurableBlockSelector(doubleVal + (double) 1, MiningBlockPresets.HighMithril.INSTANCE.getPureRedstonePreset(), block, this.buildPrimaryBlockScorer(((kotlin.jvm.functions.Function1) (_a0) -> MiningTargetProfiles.accessHighestTierTicks((MiningTargetProfiles) (this), ((zip.nebula.client.feature.mining.block.MiningBlock) _a0)))), this.buildNextBlockScorer(((kotlin.jvm.functions.Function1) (_a0) -> MiningTargetProfiles.accessHighestTierTicks((MiningTargetProfiles) (this), ((zip.nebula.client.feature.mining.block.MiningBlock) _a0)))), this.buildTitaniumPriorityScorer(((kotlin.jvm.functions.Function0) MiningTargetProfiles::disableTitaniumBoostHighestTier), action, flag), blockCandidateStrategy);
    }

    public final ConfigurableBlockSelector createMithrilFastestWithTitaniumProfile(double doubleVal, Function0 action, Function2 block, boolean flag, BlockCandidateStrategy blockCandidateStrategy) {
        return new ConfigurableBlockSelector(doubleVal + (double) 1, MiningBlockPresets.HighMithril.INSTANCE.getPureRedstonePreset(), block, this.buildPrimaryBlockScorer(((kotlin.jvm.functions.Function1) (_a0) -> MiningTargetProfiles.accessBreakTicks((MiningTargetProfiles) (this), ((zip.nebula.client.feature.mining.block.MiningBlock) _a0)))), this.buildNextBlockScorer(((kotlin.jvm.functions.Function1) (_a0) -> MiningTargetProfiles.accessBreakTicks((MiningTargetProfiles) (this), ((zip.nebula.client.feature.mining.block.MiningBlock) _a0)))), this.buildTitaniumPriorityScorer(((kotlin.jvm.functions.Function0) MiningTargetProfiles::enableTitaniumBoostFastest), action, flag), blockCandidateStrategy);
    }

    public final ConfigurableBlockSelector createMithrilHighestTierWithTitaniumProfile(double doubleVal, Function0 action, Function2 block, boolean flag, BlockCandidateStrategy blockCandidateStrategy) {
        return new ConfigurableBlockSelector(doubleVal + (double) 1, MiningBlockPresets.HighMithril.INSTANCE.getPureRedstonePreset(), block, this.buildPrimaryBlockScorer(((kotlin.jvm.functions.Function1) (_a0) -> MiningTargetProfiles.accessHighestTierTicks((MiningTargetProfiles) (this), ((zip.nebula.client.feature.mining.block.MiningBlock) _a0)))), this.buildNextBlockScorer(((kotlin.jvm.functions.Function1) (_a0) -> MiningTargetProfiles.accessHighestTierTicks((MiningTargetProfiles) (this), ((zip.nebula.client.feature.mining.block.MiningBlock) _a0)))), this.buildTitaniumPriorityScorer(((kotlin.jvm.functions.Function0) MiningTargetProfiles::enableTitaniumBoostHighestTier), action, flag), blockCandidateStrategy);
    }

    public final ConfigurableBlockSelector createAngleOnlyProfile(Set set, double doubleVal, Function0 action, Function2 block, boolean flag, BlockCandidateStrategy blockCandidateStrategy) {
        return new ConfigurableBlockSelector(doubleVal + (double) 1, set, block, ((kotlin.jvm.functions.Function2) (pos, blockState) -> MiningTargetProfiles.scorePrimaryByAngle((BlockPos) pos, (BlockState) blockState)), ((kotlin.jvm.functions.Function3) (pos, pos2, blockState) -> MiningTargetProfiles.scoreChainedByAngle((BlockPos) pos, (BlockPos) pos2, (BlockState) blockState)), MiningBlockScorer.createPriorityBonusScorer(action, flag), blockCandidateStrategy);
    }

    public final ConfigurableBlockSelector createGemstoneRouteProfile(Set set, boolean flag, double doubleVal, Function0 action, Function2 block, boolean flag2) {
        return new ConfigurableBlockSelector(doubleVal + (double) 1, set, BlockQueryUtil.andPredicate(block, ((kotlin.jvm.functions.Function2) (pos, blockState) -> MiningTargetProfiles.filterGemstoneBlock(flag, set, (BlockPos) pos, (BlockState) blockState))), ((kotlin.jvm.functions.Function2) (pos, blockState) -> MiningTargetProfiles.scorePrimaryGemstoneBlock(action, flag2, set, flag, (BlockPos) pos, (BlockState) blockState)), ((kotlin.jvm.functions.Function3) (pos, pos2, blockState) -> MiningTargetProfiles.scoreChainedGemstoneBlock(action, flag2, set, flag, (BlockPos) pos, (BlockPos) pos2, (BlockState) blockState)));
    }

    public final boolean isInDwarvenBaseCampExclusion(BlockPos pos) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.DWARVEN_MINES) {
            int y = pos.getY();
            if ((125 <= y) && (y < 132)) {
                y = pos.getX();
                if ((-8 <= y) && (y < 18)) {
                    y = pos.getZ();
                    if ((375 <= y) && (y < 407)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public final ConfigurableBlockSelector createGlaciteProfile(double doubleVal, Function0 action, Function2 block, boolean flag, BlockCandidateStrategy blockCandidateStrategy) {
        return new ConfigurableBlockSelector(doubleVal + (double) 1, SetsKt.setOf(MiningBlockPresets.Glacite.INSTANCE.getLOW_MITHRIL_PRESET_SETTING()), BlockQueryUtil.andPredicate(block, ((kotlin.jvm.functions.Function2) (pos, blockState) -> MiningTargetProfiles.filterGlaciteBlock((BlockPos) pos, (BlockState) blockState))), MiningBlockScorer.createPrimaryCostScorerDefault(0.0, 0.0, null, false, 15, null), MiningBlockScorer.createTransitionCostScorerDefault(0.0, 0.0, null, false, 15, null), MiningBlockScorer.createPriorityBonusScorer(action, flag), blockCandidateStrategy);
    }

    public final ConfigurableBlockSelector createAllUmberProfile(double doubleVal, Function0 action, Function2 block, boolean flag, BlockCandidateStrategy blockCandidateStrategy) {
        double value = doubleVal + (double) 1;
        MiningBlock[] miningBlocks = new MiningBlock[] { MiningBlockPresets.Glacite.INSTANCE.getTitaniumPreset(), MiningBlockPresets.Glacite.INSTANCE.getPURE_REDSTONE_PRESET_SETTING() };
        return new ConfigurableBlockSelector(value, SetsKt.setOf(miningBlocks), BlockQueryUtil.andPredicate(block, ((kotlin.jvm.functions.Function2) (pos, blockState) -> MiningTargetProfiles.filterAllUmberBlock((BlockPos) pos, (BlockState) blockState))), MiningBlockScorer.createPrimaryCostScorerDefault(15.0, 0.0, null, false, 14, null), MiningBlockScorer.createTransitionCostScorerDefault(15.0, 0.0, null, false, 14, null), MiningBlockScorer.createPriorityBonusScorer(action, flag), blockCandidateStrategy);
    }

    public final ConfigurableBlockSelector createHighUmberProfile(double doubleVal, Function0 action, Function2 block, boolean flag, BlockCandidateStrategy blockCandidateStrategy) {
        return new ConfigurableBlockSelector(doubleVal + (double) 1, SetsKt.setOf(MiningBlockPresets.Glacite.INSTANCE.getPURE_REDSTONE_PRESET_SETTING()), BlockQueryUtil.andPredicate(block, ((kotlin.jvm.functions.Function2) (pos, blockState) -> MiningTargetProfiles.filterHighUmberBlock((BlockPos) pos, (BlockState) blockState))), MiningBlockScorer.createPrimaryCostScorerDefault(15.0, 0.0, null, false, 14, null), MiningBlockScorer.createTransitionCostScorerDefault(15.0, 0.0, null, false, 14, null), MiningBlockScorer.createPriorityBonusScorer(action, flag), blockCandidateStrategy);
    }

    public final ConfigurableBlockSelector createAllTungstenProfile(double doubleVal, Function0 action, Function2 block, boolean flag, BlockCandidateStrategy blockCandidateStrategy) {
        double value = doubleVal + (double) 1;
        MiningBlock[] miningBlocks = new MiningBlock[] { MiningBlockPresets.Glacite.INSTANCE.getMEDIUM_MITHRIL_PRESET_SETTING(), MiningBlockPresets.Glacite.INSTANCE.getHighMithrilPreset() };
        return new ConfigurableBlockSelector(value, SetsKt.setOf(miningBlocks), BlockQueryUtil.andPredicate(block, ((kotlin.jvm.functions.Function2) (pos, blockState) -> MiningTargetProfiles.filterAllTungstenBlock((BlockPos) pos, (BlockState) blockState))), MiningBlockScorer.createPrimaryCostScorerDefault(15.0, 0.0, null, false, 14, null), MiningBlockScorer.createTransitionCostScorerDefault(15.0, 0.0, null, false, 14, null), MiningBlockScorer.createPriorityBonusScorer(action, flag), blockCandidateStrategy);
    }

    public final ConfigurableBlockSelector createHighTungstenProfile(double doubleVal, Function0 action, Function2 block, boolean flag, BlockCandidateStrategy blockCandidateStrategy) {
        return new ConfigurableBlockSelector(doubleVal + (double) 1, SetsKt.setOf(MiningBlockPresets.Glacite.INSTANCE.getHighMithrilPreset()), BlockQueryUtil.andPredicate(block, ((kotlin.jvm.functions.Function2) (pos, blockState) -> MiningTargetProfiles.filterHighTungstenBlock((BlockPos) pos, (BlockState) blockState))), MiningBlockScorer.createPrimaryCostScorerDefault(15.0, 0.0, null, false, 14, null), MiningBlockScorer.createTransitionCostScorerDefault(15.0, 0.0, null, false, 14, null), MiningBlockScorer.createPriorityBonusScorer(action, flag), blockCandidateStrategy);
    }

    public final ConfigurableBlockSelector createAllUmberAndTungstenProfile(double doubleVal, Function0 action, Function2 block, boolean flag, BlockCandidateStrategy blockCandidateStrategy) {
        double value = doubleVal + (double) 1;
        MiningBlock[] miningBlocks = new MiningBlock[] { MiningBlockPresets.Glacite.INSTANCE.getTitaniumPreset(), MiningBlockPresets.Glacite.INSTANCE.getPURE_REDSTONE_PRESET_SETTING(), MiningBlockPresets.Glacite.INSTANCE.getMEDIUM_MITHRIL_PRESET_SETTING(), MiningBlockPresets.Glacite.INSTANCE.getHighMithrilPreset() };
        return new ConfigurableBlockSelector(value, SetsKt.setOf(miningBlocks), BlockQueryUtil.andPredicate(block, ((kotlin.jvm.functions.Function2) (pos, blockState) -> MiningTargetProfiles.filterAllUmberTungstenBlock((BlockPos) pos, (BlockState) blockState))), MiningBlockScorer.createPrimaryCostScorerDefault(15.0, 0.0, null, false, 14, null), MiningBlockScorer.createTransitionCostScorerDefault(15.0, 0.0, null, false, 14, null), MiningBlockScorer.createPriorityBonusScorer(action, flag), blockCandidateStrategy);
    }

    public final ConfigurableBlockSelector createHighUmberAndTungstenProfile(double doubleVal, Function0 action, Function2 block, boolean flag, BlockCandidateStrategy blockCandidateStrategy) {
        double value = doubleVal + (double) 1;
        MiningBlock[] miningBlocks = new MiningBlock[] { MiningBlockPresets.Glacite.INSTANCE.getPURE_REDSTONE_PRESET_SETTING(), MiningBlockPresets.Glacite.INSTANCE.getHighMithrilPreset() };
        return new ConfigurableBlockSelector(value, SetsKt.setOf(miningBlocks), BlockQueryUtil.andPredicate(block, ((kotlin.jvm.functions.Function2) (pos, blockState) -> MiningTargetProfiles.filterHighUmberTungstenBlock((BlockPos) pos, (BlockState) blockState))), MiningBlockScorer.createPrimaryCostScorerDefault(15.0, 0.0, null, false, 14, null), MiningBlockScorer.createTransitionCostScorerDefault(15.0, 0.0, null, false, 14, null), MiningBlockScorer.createPriorityBonusScorer(action, flag), blockCandidateStrategy);
    }

    public static final double scorePrimaryWithWeightFn(Function1 callback, BlockPos pos, BlockState blockState) {
        return ((Number) callback.invoke(INSTANCE.resolveMithrilBlockType(blockState))).doubleValue() + INSTANCE.rotationAnglePenalty(Rotation.COMPANION.getRotationSecondary(), pos);
    }

    public static final double scoreChainedWithWeightFn(Function1 callback, BlockPos pos, BlockPos pos2, BlockState blockState) {
        return ((Number) callback.invoke(INSTANCE.resolveMithrilBlockType(blockState))).doubleValue() + INSTANCE.rotationAnglePenalty(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos), null, 2, null), pos2);
    }

    public static final double scoreWithTitaniumBonus(Function0 action, boolean flag, Function0 action2, BlockPos pos, BlockState blockState) {
        return ((Number) MiningBlockScorer.createPriorityBonusScorer(action, flag).invoke(pos, blockState)).doubleValue() - (((Boolean)(action2.invoke())).booleanValue() && MiningBlockPresets.HighMithril.INSTANCE.getTitaniumPreset().matchesState(blockState) ? 1000.0 : 0.0);
    }

    public static final boolean disableTitaniumBoostDefault() {
        return false;
    }

    public static final boolean disableTitaniumBoostHighestTier() {
        return false;
    }

    public static final boolean enableTitaniumBoostFastest() {
        return true;
    }

    public static final boolean enableTitaniumBoostHighestTier() {
        return true;
    }

    public static final double scorePrimaryByAngle(BlockPos pos, BlockState blockState) {
        double value = 0.0;
        return value + (double) Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos), null, 2, null).computeDistance(Rotation.COMPANION.getRotationSecondary());
    }

    public static final double scoreChainedByAngle(BlockPos pos, BlockPos pos2, BlockState blockState) {
        double value = 0.0;
        return value + (double) Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos2), null, 2, null).computeDistance(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos), null, 2, null));
    }

    public static final boolean filterGemstoneBlock(boolean flag, Set set, BlockPos pos, BlockState blockState) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.DWARVEN_MINES || pos.getZ() > 250 || pos.getX() < -32) {
            if (!flag || MiningStatsFetcher.INSTANCE.isEnabledAux()) {
                return true;
            }
            Iterable iterable = set;
            Iterator it = iterable.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                    Object item = it.next();
                    MiningBlock miningBlock = (MiningBlock) item;
                    if (!miningBlock.matchesState(blockState)) {
                        continue;
                    }
                    obj = item;
                    break;
                }
            if (!Objects.equals(obj, MiningBlockPresets.Ruby.INSTANCE.getPureEmeraldPreset())) {
                return true;
            }
        }
        return false;
    }

    public static final double scorePrimaryGemstoneBlock(Function0 action, boolean flag, Set set, boolean flag2, BlockPos pos, BlockState blockState) {
        Object obj = null;
        double value = 0.0;
        List list = action != null ? (List) action.invoke() : null;
        if (list != null) {
            int idx = list.indexOf(pos);
            if (idx >= 0) {
                double value2 = 1000.0 - (double) idx * 50.0;
                value += flag ? value2 : -value2;
            }
        }
        Vec3 vec = WorldUtils.centerOf(pos);
        value += MinecraftAccessor.getPlayer().getEyePosition().distanceTo(vec) * 10.0;
        value += (double) Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null).computeDistance(Rotation.COMPANION.getRotationSecondary());
        RouteWaypoint waypointNodePrimary = RouteExecutor.INSTANCE.getWaypointNodePrimary();
        if (waypointNodePrimary != null) {
            BlockPos pos2 = waypointNodePrimary.getPos();
            if (pos2 != null) {
                Vec3 vec2 = WorldUtils.centerOf(pos2);
                if (vec2 != null) {
                    Vec3 vec3 = vec2;
                    value -= (double) Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null).computeDistance(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec3, null, 2, null));
                }
            }
        }
        Iterable iterable = set;
        Iterator it = iterable.iterator();
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                MiningBlock miningBlock = (MiningBlock) item;
                if (!miningBlock.matchesState(blockState)) {
                    continue;
                }
                obj = item;
                break;
            }
        MiningBlock miningBlock2 = (MiningBlock) obj;
        value += (double) (miningBlock2.getStrength() / 100);
        if (flag2 && Objects.equals(miningBlock2, MiningBlockPresets.Ruby.INSTANCE.getPureEmeraldPreset())) {
            if (MiningStatsFetcher.INSTANCE.isEnabledAux()) {
                value -= (double) 30;
            } else {
                value += (double) 100;
            }
        }
        return value;
    }

    public static final double scoreChainedGemstoneBlock(Function0 action, boolean flag, Set set, boolean flag2, BlockPos pos, BlockPos pos2, BlockState blockState) {
        Object obj = null;
        double value = 0.0;
        List list = action != null ? (List) action.invoke() : null;
        if (list != null) {
            int idx = list.indexOf(pos2);
            if (idx >= 0) {
                double value2 = 1000.0 - (double) idx * 50.0;
                value += flag ? value2 : -value2;
            }
        }
        Vec3 vec = WorldUtils.centerOf(pos2);
        value += MinecraftAccessor.getPlayer().getEyePosition().distanceTo(vec) * 10.0;
        value += (double) Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null).computeDistance(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos), null, 2, null));
        RouteWaypoint waypointNodePrimary = RouteExecutor.INSTANCE.getWaypointNodePrimary();
        if (waypointNodePrimary != null) {
            BlockPos pos3 = waypointNodePrimary.getPos();
            if (pos3 != null) {
                Vec3 vec2 = WorldUtils.centerOf(pos3);
                if (vec2 != null) {
                    Vec3 vec3 = vec2;
                    value -= (double) Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null).computeDistance(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec3, null, 2, null));
                }
            }
        }
        Iterable iterable = set;
        Iterator it = iterable.iterator();
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                MiningBlock miningBlock = (MiningBlock) item;
                if (!miningBlock.matchesState(blockState)) {
                    continue;
                }
                obj = item;
                break;
            }
        MiningBlock miningBlock2 = (MiningBlock) obj;
        value += (double) (miningBlock2.getStrength() / 100);
        if (flag2 && MiningStatsFetcher.INSTANCE.isEnabledAux() && Objects.equals(miningBlock2, MiningBlockPresets.Ruby.INSTANCE.getPureEmeraldPreset())) {
            value -= (double) 100;
        }
        return value;
    }

    public static final boolean filterGlaciteBlock(BlockPos pos, BlockState blockState) {
        return (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.DWARVEN_MINES || pos.getZ() > 250 || pos.getX() < -32) && !INSTANCE.isInDwarvenBaseCampExclusion(pos);
    }

    public static final boolean filterAllUmberBlock(BlockPos pos, BlockState blockState) {
        return SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.DWARVEN_MINES || pos.getZ() > 250 || pos.getX() < -32;
    }

    public static final boolean filterHighUmberBlock(BlockPos pos, BlockState blockState) {
        return SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.DWARVEN_MINES || pos.getZ() > 250 || pos.getX() < -32;
    }

    public static final boolean filterAllTungstenBlock(BlockPos pos, BlockState blockState) {
        return SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.DWARVEN_MINES || pos.getZ() > 250 || pos.getX() < -32;
    }

    public static final boolean filterHighTungstenBlock(BlockPos pos, BlockState blockState) {
        return SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.DWARVEN_MINES || pos.getZ() > 250 || pos.getX() < -32;
    }

    public static final boolean filterAllUmberTungstenBlock(BlockPos pos, BlockState blockState) {
        return SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.DWARVEN_MINES || pos.getZ() > 250 || pos.getX() < -32;
    }

    public static final boolean filterHighUmberTungstenBlock(BlockPos pos, BlockState blockState) {
        return SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.DWARVEN_MINES || pos.getZ() > 250 || pos.getX() < -32;
    }

    public static final double accessBreakTicks(MiningTargetProfiles miningTargetProfiles, MiningBlock miningBlock) {
        return miningTargetProfiles.breakTicks(miningBlock);
    }

    public static final double accessHighestTierTicks(MiningTargetProfiles miningTargetProfiles, MiningBlock miningBlock) {
        return miningTargetProfiles.highestTierTicks(miningBlock);
    }

    static {
        Pair[] pairs = new Pair[] { TuplesKt.to(MiningBlockPresets.HighMithril.INSTANCE.getLOW_MITHRIL_PRESET_SETTING(), 0), TuplesKt.to(MiningBlockPresets.HighMithril.INSTANCE.getMEDIUM_MITHRIL_PRESET_SETTING(), 1), TuplesKt.to(MiningBlockPresets.HighMithril.INSTANCE.getHighMithrilPreset(), 2), TuplesKt.to(MiningBlockPresets.HighMithril.INSTANCE.getTitaniumPreset(), 4) };
        MITHRIL_TIER_WEIGHTS = MapsKt.mapOf(pairs);
    }








}
