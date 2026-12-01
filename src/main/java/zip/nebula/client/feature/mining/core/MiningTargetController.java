package zip.nebula.client.feature.mining.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.util.world.BlockTargetFilter;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.VeinTargetSelector;
import zip.nebula.client.feature.mining.block.MiningBlock;
public final class MiningTargetController {

    public final BlockTargetFilter blockSelector;

    public final VeinTargetSelector respawnTracker;

    public MiningTargetController.Target currentTarget;

    public MiningTargetController.Target nextTarget;


    public final Set getTrackedBlocks() {
        Set set = this.respawnTracker != null ? this.respawnTracker.resolveItemSet(((kotlin.jvm.functions.Function1) pos -> MiningTargetController.resolveBlockTypeForPoll(this, (BlockPos) pos))) : null;
        if (set == null) {
            set = SetsKt.emptySet();
        }
        return set;
    }

    public final BlockPos getNextTargetPos() {
        return this.nextTarget != null ? this.nextTarget.getPos() : null;
    }

    public static final Iterable resolveCandidatePairs(Function0 action, MiningTargetController miningTargetController) {
        Iterable iterable = (Iterable) action.invoke();
        Collection list = new ArrayList();
        for (Object item : iterable) {
            BlockPos pos = (BlockPos) item;
            MiningBlock miningBlock = miningTargetController.blockSelector.findMatchingRule(WorldUtils.getBlockStateOrCached(pos));
            Pair pair;
            if (miningBlock != null) {
                MiningBlock miningBlock2 = miningBlock;
                pair = TuplesKt.to(pos, miningBlock2);
            } else {
                pair = null;
            }
            if (pair != null) {
                Pair pair2 = pair;
                list.add(pair2);
            }
        }
        return (List) list;
    }

    public static final MiningBlock resolveBlockTypeForTracker(MiningTargetController miningTargetController, BlockPos pos) {
        return miningTargetController.blockSelector.findMatchingRule(WorldUtils.getBlockStateOrCached(pos));
    }

    public final void resetAll() {
        this.clearTargets();
        if (this.respawnTracker != null) {
            this.respawnTracker.resetState();
        }
    }

    private MiningTargetController.Target createTarget(BlockPos pos) {
        return new MiningTargetController.Target(pos.immutable(), this.blockSelector.findMatchingRule(WorldUtils.getBlockStateOrCached(pos)));
    }

    public final MiningTargetController.Target getCurrentTarget() {
        return this.currentTarget;
    }

    public static final void handleTargetAborted(MiningTargetController.Target target, Function1 callback, MiningTargetController miningTargetController) {
        BlockPos pos = target.getPos();
        callback.invoke(pos);
        if (Objects.equals(miningTargetController.currentTarget, target)) {
            miningTargetController.currentTarget = null;
        }
    }

    public final void clearCurrentTarget() {
        this.currentTarget = null;
    }

    public final MiningTargetController.Target acquireTarget(boolean flag, List list) {
        if (this.currentTarget != null) {
            MiningTargetController.Target currentTarget2 = this.currentTarget;
            if (this.blockSelector.matchesBlockState(WorldUtils.getBlockStateOrCached(currentTarget2.getPos()))) {
                return currentTarget2;
            }
            this.currentTarget = null;
        }
        if (list != null) {
            Iterable iterable = list;
            Iterator it = iterable.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                    Object item = it.next();
                    BlockPos pos = (BlockPos) item;
                    if (!this.blockSelector.acceptsBlock(pos, WorldUtils.getBlockStateOrCached(pos))) {
                        continue;
                    }
                    obj = item;
                    break;
                }
            obj = (BlockPos) obj;
            if ((BlockPos) obj == null) {
                return null;
            } else {
                BlockPos pos2 = (BlockPos) obj;
                MiningTargetController.Target target = this.createTarget(pos2);
                this.currentTarget = target;
                return target;
            }
        } else {
            MiningTargetController.Target nextTarget2 = this.nextTarget;
            boolean matched = nextTarget2 != null && this.blockSelector.acceptsBlock(nextTarget2.getPos(), WorldUtils.getBlockStateOrCached(nextTarget2.getPos()));
            BlockPos pos3;
            if (!matched) {
                this.nextTarget = null;
                pos3 = this.blockSelector.selectBestTarget();
                if (pos3 == null) {
                    return null;
                }
            } else {
                pos3 = nextTarget2.getPos();
            }
            BlockPos pos4 = pos3;
            this.currentTarget = this.createTarget(pos4);
            MiningTargetController miningTargetController = this;
            MiningTargetController.Target target2;
            if (!flag && !matched) {
                target2 = null;
            } else {
                BlockPos pos5 = this.blockSelector.selectNextTarget(pos4);
                if (pos5 != null) {
                    BlockPos pos6 = pos5;
                    target2 = this.createTarget(pos6);
                    miningTargetController = this;
                } else {
                    target2 = null;
                }
            }
            miningTargetController.nextTarget = target2;
            return this.currentTarget;
        }
    }

    public final List pollRespawnedBlocks(boolean flag, Function0 action) {
        if (this.respawnTracker == null) {
            return CollectionsKt.emptyList();
        } else {
            VeinTargetSelector respawnTracker2 = this.respawnTracker;
            return respawnTracker2.resolveItems(flag, ((kotlin.jvm.functions.Function0) () -> MiningTargetController.resolveCandidatePairs(action, this)), ((kotlin.jvm.functions.Function1) pos -> MiningTargetController.resolveBlockTypeOnBroken(this, (BlockPos) pos)));
        }
    }

    public final BlockTargetFilter getBlockSelector() {
        return this.blockSelector;
    }

    public MiningTargetController(BlockTargetFilter blockSelector2, VeinTargetSelector respawnTracker2) {
        this.blockSelector = blockSelector2;
        this.respawnTracker = respawnTracker2;
    }

    public static final MiningBlock resolveBlockTypeForPoll(MiningTargetController miningTargetController, BlockPos pos) {
        return miningTargetController.blockSelector.findMatchingRule(WorldUtils.getBlockStateOrCached(pos));
    }

    public final BlockMiningController.MiningSettings attachTargetCallbacks(BlockMiningController.MiningSettings miningSettings, MiningTargetController.Target target, Function1 callback) {
        return BlockMiningController.MiningSettings.copyWithDefaults(miningSettings, false, 0.0, false, false, false, 0.0F, false, false, 0.0, ((Runnable) () -> MiningTargetController.handleTargetBroken(target, this)), ((Runnable) () -> MiningTargetController.handleTargetAborted(target, callback, this)), false, null, null, 14847, null);
    }

    public static MiningTargetController.Target acquireTargetDefault(MiningTargetController miningTargetController, boolean flag, List list, int idx, Object obj) {
        if ((idx & 2) != 0) {
            list = null;
        }
        return miningTargetController.acquireTarget(flag, list);
    }

    public static final MiningBlock resolveBlockTypeOnBroken(MiningTargetController miningTargetController, BlockPos pos) {
        return miningTargetController.blockSelector.findMatchingRule(WorldUtils.getBlockStateOrCached(pos));
    }

    public static final void handleTargetBroken(MiningTargetController.Target target, MiningTargetController miningTargetController) {
        boolean flag = false;
        BlockPos pos2 = target.getPos();
        MiningBlock blockType = target.getBlockType();
        if (blockType != null) {
            MiningBlock miningBlock = blockType;
            if (miningTargetController.respawnTracker != null) {
                miningTargetController.respawnTracker.populateVeinCandidates(pos2, miningBlock, ((kotlin.jvm.functions.Function1) pos -> MiningTargetController.resolveBlockTypeForTracker(miningTargetController, (BlockPos) pos)), CollectionsKt.listOfNotNull(miningTargetController.nextTarget != null ? miningTargetController.nextTarget.getPos() : null));
            }
        }
        label43: {
            if (miningTargetController.nextTarget != null) {
                BlockPos pos3 = miningTargetController.nextTarget.getPos();
                if (pos3 != null) {
                    BlockPos pos4 = pos3;
                    flag = !miningTargetController.blockSelector.getCandidateComparator().isCandidateAllowed(miningTargetController.blockSelector, pos4, WorldUtils.getBlockStateOrCached(pos4));
                    break label43;
                }
            }
            flag = false;
        }
        if (flag) {
            miningTargetController.nextTarget = null;
        }
        if (Objects.equals(miningTargetController.currentTarget, target)) {
            miningTargetController.currentTarget = null;
        }
    }

    public final BlockPos getCurrentTargetPos() {
        return this.currentTarget != null ? this.currentTarget.getPos() : null;
    }

    public final void clearTargets() {
        this.currentTarget = null;
        this.nextTarget = null;
    }

    public static final class Target {

        public final BlockPos pos;

        public final MiningBlock blockType;


        public Target(BlockPos pos2, MiningBlock blockType2) {
            this.pos = pos2;
            this.blockType = blockType2;
        }

        public final BlockPos getPos() {
            return this.pos;
        }

        public final MiningBlock getBlockType() {
            return this.blockType;
        }

        @Override
        public String toString() {
            return "Target(pos=" + this.pos + ", blockType=" + this.blockType + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.pos.hashCode();
            return idx * 31 + (this.blockType == null ? 0 : this.blockType.hashCode());
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof MiningTargetController.Target)) {
                return false;
            } else {
                MiningTargetController.Target target = (MiningTargetController.Target) other;
                return (Objects.equals(this.pos, target.pos)) && (Objects.equals(this.blockType, target.blockType));
            }
        }
    }
}
