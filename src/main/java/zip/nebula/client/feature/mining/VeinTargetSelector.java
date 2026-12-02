package zip.nebula.client.feature.mining;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequenceScope;
import kotlin.sequences.SequencesKt;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.mining.block.MiningBlock;
import zip.nebula.client.util.kotlin.KotlinResultUtils;

public final class VeinTargetSelector {
    public final Function0 actionCallback;
    public final Function0 primaryActionCallback;
    public final ConcurrentHashMap concurrentMap;
    public long timestamp;
    public List items;

    public VeinTargetSelector(Function0 actionCallback, Function0 primaryActionCallback) {
        this.actionCallback = actionCallback;
        this.primaryActionCallback = primaryActionCallback;
        this.concurrentMap = new ConcurrentHashMap();
        this.timestamp = Long.MIN_VALUE;
        this.items = CollectionsKt.emptyList();
    }

    public final boolean isState() {
        return (Boolean) this.actionCallback.invoke() && ((Number) this.primaryActionCallback.invoke()).intValue() > 0;
    }

    public final VeinTargetSelector.Evaluation resolveBlockPos(BlockPos pos, MiningBlock miningBlock, Function1 callback) {
        Sequence sequence = this.resolveSequence(pos);
        int matchingNeighbors = 0;
        for (Object item : KotlinResultUtils.iterable(sequence)) {
            BlockPos neighborPos = (BlockPos) item;
            if (!this.isBlockPos(neighborPos, callback) && Objects.equals(callback.invoke(neighborPos), miningBlock)) {
                if (++matchingNeighbors < 0) {
                    CollectionsKt.throwCountOverflow();
                }
            }
        }
        return this.evaluateSpread(((Number) this.primaryActionCallback.invoke()).intValue(), matchingNeighbors);
    }

    public final boolean isBlockPos(BlockPos pos, Function1 callback) {
        VeinTargetSelector.Pending pending = (VeinTargetSelector.Pending) this.concurrentMap.get(pos);
        if (pending == null) {
            return false;
        }
        if (System.currentTimeMillis() < pending.getExpiresAt() && Objects.equals(callback.invoke(pos), pending.getBlockType())) {
            return true;
        }
        this.concurrentMap.remove(pos);
        return false;
    }

    public final void populateVeinCandidates(
        BlockPos pos,
        MiningBlock miningBlock,
        Function1 callback,
        List excludedPositions
    ) {
        if (!this.isState()) {
            return;
        }
        int spread = RangesKt.coerceAtLeast(((Number) this.primaryActionCallback.invoke()).intValue(), 0);
        int guaranteedBlocks = spread / 100;
        if (guaranteedBlocks <= 0) {
            return;
        }
        List matchingNeighbors = SequencesKt.toList(
            SequencesKt.filter(
                this.resolveSequence(pos),
                neighbor -> isAvailableMatchingNeighbor(callback, miningBlock, this, (BlockPos) neighbor)
            )
        );
        if (matchingNeighbors.isEmpty()) {
            return;
        }
        List selected = matchingNeighbors.size() <= guaranteedBlocks
            ? matchingNeighbors
            : CollectionsKt.take(CollectionsKt.minus(matchingNeighbors, (Iterable) excludedPositions), guaranteedBlocks);
        long expiresAt = System.currentTimeMillis() + 450L;
        for (Object item : selected) {
            BlockPos neighborPos = ((BlockPos) item).immutable();
            this.concurrentMap.put(neighborPos, new VeinTargetSelector.Pending(miningBlock, expiresAt));
        }
        this.timestamp = Long.MIN_VALUE;
    }

    public final List resolveItems(boolean enabled, Function0 candidatesSupplier, Function1 callback) {
        if (!enabled || !this.isState()) {
            this.items = CollectionsKt.emptyList();
            return this.items;
        }
        long nowMs = System.currentTimeMillis();
        if (this.timestamp != Long.MIN_VALUE && nowMs - this.timestamp < 250L) {
            return this.items;
        }
        this.timestamp = nowMs;
        Iterable<?> candidates = (Iterable<?>) candidatesSupplier.invoke();
        List<Pair<BlockPos, VeinTargetSelector.Evaluation>> evaluated = new ArrayList<>(
            CollectionsKt.collectionSizeOrDefault(candidates, 10)
        );
        for (Object item : candidates) {
            Pair pair = (Pair) item;
            BlockPos pos = (BlockPos) pair.component1();
            MiningBlock miningBlock = (MiningBlock) pair.component2();
            evaluated.add(TuplesKt.to(pos, this.resolveBlockPos(pos, miningBlock, callback)));
        }
        this.items = evaluated;
        return this.items;
    }

    public final Set resolveItemSet(Function1 callback) {
        if (!this.isState()) {
            return SetsKt.emptySet();
        }
        for (Object item : CollectionsKt.toList(this.concurrentMap.keySet())) {
            this.isBlockPos((BlockPos) item, callback);
        }
        return CollectionsKt.toSet(this.concurrentMap.keySet());
    }

    public final void resetState() {
        this.concurrentMap.clear();
        this.timestamp = Long.MIN_VALUE;
        this.items = CollectionsKt.emptyList();
    }

    private VeinTargetSelector.Evaluation evaluateSpread(int rawSpread, int rawNeighborCount) {
        int spread = RangesKt.coerceAtLeast(rawSpread, 0);
        int neighborCount = RangesKt.coerceAtLeast(rawNeighborCount, 0);
        int guaranteedExtras = spread / 100;
        double fractionalChance = (double) (spread % 100) / 100.0;
        int maxPossibleExtras = guaranteedExtras + (fractionalChance > 0.0 ? 1 : 0);
        double expectedExtras = (double) Math.min(neighborCount, guaranteedExtras)
            + (neighborCount > guaranteedExtras ? fractionalChance : 0.0);
        return new VeinTargetSelector.Evaluation(neighborCount, expectedExtras, neighborCount >= maxPossibleExtras);
    }

    private Sequence resolveSequence(BlockPos pos) {
        return SequencesKt.sequence(new VeinTargetSelector.CoroutineTask(pos, null));
    }

    private static boolean isAvailableMatchingNeighbor(
        Function1 callback,
        MiningBlock miningBlock,
        VeinTargetSelector selector,
        BlockPos pos
    ) {
        return Objects.equals(callback.invoke(pos), miningBlock) && !selector.isBlockPos(pos, callback);
    }

    public static final class Evaluation {
        public final int neighborCount;
        public final double expectedExtraBlocks;
        public final boolean fullyUtilized;

        public Evaluation(int neighborCount, double expectedExtraBlocks, boolean fullyUtilized) {
            this.neighborCount = neighborCount;
            this.expectedExtraBlocks = expectedExtraBlocks;
            this.fullyUtilized = fullyUtilized;
        }

        public final int getNeighborCount() {
            return this.neighborCount;
        }

        public final double getExpectedExtraBlocks() {
            return this.expectedExtraBlocks;
        }

        public final boolean isFullyUtilized() {
            return this.fullyUtilized;
        }

        @Override
        public String toString() {
            return "Evaluation(neighborCount="
                + this.neighborCount
                + ", expectedExtraBlocks="
                + this.expectedExtraBlocks
                + ", fullyUtilized="
                + this.fullyUtilized
                + ")";
        }

        @Override
        public int hashCode() {
            int result = Integer.hashCode(this.neighborCount);
            result = result * 31 + Double.hashCode(this.expectedExtraBlocks);
            return result * 31 + Boolean.hashCode(this.fullyUtilized);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof VeinTargetSelector.Evaluation that)) {
                return false;
            }
            return this.neighborCount == that.neighborCount
                && Double.compare(this.expectedExtraBlocks, that.expectedExtraBlocks) == 0
                && this.fullyUtilized == that.fullyUtilized;
        }
    }

    public static final class Pending {
        public final MiningBlock blockType;
        public final long expiresAt;

        public Pending(MiningBlock blockType, long expiresAt) {
            this.blockType = blockType;
            this.expiresAt = expiresAt;
        }

        public final MiningBlock getBlockType() {
            return this.blockType;
        }

        public final long getExpiresAt() {
            return this.expiresAt;
        }

        @Override
        public String toString() {
            return "Pending(blockType=" + this.blockType + ", expiresAt=" + this.expiresAt + ")";
        }

        @Override
        public int hashCode() {
            return this.blockType.hashCode() * 31 + Long.hashCode(this.expiresAt);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof VeinTargetSelector.Pending that)) {
                return false;
            }
            return Objects.equals(this.blockType, that.blockType) && this.expiresAt == that.expiresAt;
        }
    }

    public static final class CoroutineTask extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {
        public int count;
        public int primaryCount;
        public int secondaryCount;
        public int alternateCount;
        public Object receiver;
        public final BlockPos blockPos;

        public CoroutineTask(BlockPos blockPos, Continuation continuation) {
            super(2, continuation);
            this.blockPos = blockPos;
        }

        @Override
        public final Object invokeSuspend(Object param1) {
            SequenceScope scope = (SequenceScope) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int flatIndex;
            switch (this.alternateCount) {
                case 0 -> {
                    ResultKt.throwOnFailure(param1);
                    flatIndex = 0;
                }
                case 1 -> {
                    ResultKt.throwOnFailure(param1);
                    flatIndex = (this.count + 1) * 9 + (this.primaryCount + 1) * 3 + (this.secondaryCount + 1) + 1;
                }
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            for (; flatIndex < 27; flatIndex++) {
                if (flatIndex == 13) {
                    continue;
                }
                int dx = flatIndex / 9 - 1;
                int dy = (flatIndex / 3) % 3 - 1;
                int dz = flatIndex % 3 - 1;
                this.receiver = scope;
                this.count = dx;
                this.primaryCount = dy;
                this.secondaryCount = dz;
                this.alternateCount = 1;
                Object yielded = scope.yield(this.blockPos.offset(dx, dy, dz), this);
                if (yielded == coroutineSuspended) {
                    return coroutineSuspended;
                }
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            VeinTargetSelector.CoroutineTask coroutineTask = new VeinTargetSelector.CoroutineTask(this.blockPos, continuation);
            coroutineTask.receiver = obj;
            return coroutineTask;
        }

        public final Object invokeSuspendBody(SequenceScope sequenceScope, Continuation continuation) {
            return ((VeinTargetSelector.CoroutineTask) this.create(sequenceScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((SequenceScope) obj, (Continuation) obj2);
        }
    }
}
