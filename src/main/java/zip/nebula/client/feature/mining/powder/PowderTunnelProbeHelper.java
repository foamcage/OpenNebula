package zip.nebula.client.feature.mining.powder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequenceScope;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.CachedBlockAccessor;

public final class PowderTunnelProbeHelper {

    private PowderTunnelProbeHelper() {
    }

    public static Sequence yawOffsetSequence() {
        return SequencesKt.sequence(new YawOffsetSequenceBuilder(null));
    }

    public static CharSequence formatCrossSectionCell(
        double centerX,
        double rightX,
        double centerZ,
        double rightZ,
        CachedBlockAccessor accessor,
        int baseY,
        int yOffset,
        int edgeStep,
        int cursor
    ) {
        int bx = (int) Math.floor(centerX + rightX * (double) cursor);
        int bz = (int) Math.floor(centerZ + rightZ * (double) cursor);
        BlockState state = accessor.getBlockState(bx, baseY + yOffset, bz);
        int symbolCode = classifyCrossSectionChar(state);
        if (Math.abs(cursor) == edgeStep) {
            return "[" + symbolCode + "]";
        }
        return String.valueOf((char) symbolCode);
    }

    private static int classifyCrossSectionChar(BlockState state) {
        if (PowderBlockClassifier.isOpenOrWater(state)) {
            return '.';
        }
        if (PowderBlockClassifier.isLava(state)) {
            return 'L';
        }
        if (state.getBlock() instanceof ChestBlock) {
            return 'C';
        }
        if (PowderTunnelScanner.INSTANCE.isMineableBlock(state)) {
            return 'S';
        }
        return 'X';
    }

    public static List<String> renderTunnelAsciiPreview(Vec3 forwardDir, double tunnelWidth, Vec3 laneOrigin) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        CachedBlockAccessor accessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        Vec3 playerPos = player.position();
        int baseY = player.blockPosition().getY();
        double rightX = -forwardDir.z;
        double rightZ = forwardDir.x;
        int edgeStep = (int) (tunnelWidth / 2.0) + 1;
        double alongFromOrigin = (playerPos.x - laneOrigin.x) * forwardDir.x + (playerPos.z - laneOrigin.z) * forwardDir.z;
        ArrayList<String> lines = new ArrayList<>();

        for (int stepOut = 1; stepOut < 6; stepOut++) {
            double sliceX = laneOrigin.x + forwardDir.x * (alongFromOrigin + (double) stepOut);
            double sliceZ = laneOrigin.z + forwardDir.z * (alongFromOrigin + (double) stepOut);
            List<String> rows = new ArrayList<>(3);
            Iterator it = RangesKt.downTo(2, 0).iterator();
            while (it.hasNext()) {
                int yOffset = ((IntIterator) it).nextInt();
                rows.add(KotlinStringUtils.joinToString(
                    new IntRange(-edgeStep, edgeStep),
                    "",
                    (Function1) col -> formatCrossSectionCell(
                        sliceX, rightX, sliceZ, rightZ, accessor, baseY, yOffset, edgeStep, KotlinReflectBridge.unboxInt(col)
                    )
                ));
            }
            lines.add("  " + stepOut + " out: " + KotlinStringUtils.joinToString(rows, " / "));
        }
        return lines;
    }

    public static PowderTunnelScanner.TunnelProbe probeTunnelAhead(
        PowderTunnelScanner scanner,
        double headingYaw,
        Function1 inBiomeCheck
    ) {
        CachedBlockAccessor accessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        Vec3 forwardDir = scanner.yawToHorizontalDirection(headingYaw);
        Vec3 rightDir = new Vec3(-forwardDir.z, 0.0, forwardDir.x);
        int gap = -1;
        int stoneDepth = 0;
        int[] blockingCountOut = new int[1];

        for (int step = 1; step < 15; step++) {
            StringBuilder reasonOut = new StringBuilder();
            PowderTunnelScanner.SliceKind kind = PowderTunnelScanner.classifyTunnelSliceDefault(
                scanner, accessor, forwardDir, rightDir, playerPos, step, inBiomeCheck, reasonOut, blockingCountOut, false, 256, null
            );
            if (kind == PowderTunnelScanner.SliceKind.STONE) {
                if (gap < 0) {
                    gap = step - 1;
                }
                stoneDepth++;
            } else if (gap >= 0 || kind != PowderTunnelScanner.SliceKind.OPEN || step > 8) {
                return buildStoppedProbe(
                    scanner, accessor, forwardDir, rightDir, playerPos, headingYaw, gap, stoneDepth, step, kind, reasonOut, blockingCountOut[0], inBiomeCheck
                );
            }
        }
        return new PowderTunnelScanner.TunnelProbe(headingYaw, RangesKt.coerceAtLeast(gap, 0), stoneDepth, null);
    }

    private static PowderTunnelScanner.TunnelProbe buildStoppedProbe(
        PowderTunnelScanner scanner,
        CachedBlockAccessor accessor,
        Vec3 forwardDir,
        Vec3 rightDir,
        Vec3 playerPos,
        double headingYaw,
        int gap,
        int stoneDepth,
        int stopStep,
        PowderTunnelScanner.SliceKind kind,
        StringBuilder reasonOut,
        int blockingCount,
        Function1 inBiomeCheck
    ) {
        String label = switch (kind) {
            case OPEN -> "open space";
            case VOID -> "void (" + reasonOut + ")";
            default -> "blocked (" + reasonOut + ")";
        };
        boolean hitStructure = kind == PowderTunnelScanner.SliceKind.BLOCKED
            && KotlinReflectBridge.StringsKt_startsWith$default_3(reasonOut, "structure", false, 2, null);
        int openRun = kind.isOpenOrVoid()
            ? countOpenRunAhead(scanner, accessor, forwardDir, rightDir, playerPos, stopStep, inBiomeCheck)
            : 0;
        return new PowderTunnelScanner.TunnelProbe(
            headingYaw,
            gap < 0 ? stopStep - 1 : gap,
            stoneDepth,
            label + " " + stopStep + " blocks ahead",
            hitStructure,
            stopStep,
            blockingCount,
            openRun,
            kind == PowderTunnelScanner.SliceKind.VOID
        );
    }

    private static int countOpenRunAhead(
        PowderTunnelScanner scanner,
        CachedBlockAccessor accessor,
        Vec3 forwardDir,
        Vec3 rightDir,
        Vec3 playerPos,
        int startStep,
        Function1 inBiomeCheck
    ) {
        int count = 0;
        for (int step = startStep; step < startStep + 14; step++) {
            PowderTunnelScanner.SliceKind nextKind = PowderTunnelScanner.classifyTunnelSliceDefault(
                scanner, accessor, forwardDir, rightDir, playerPos, step, inBiomeCheck, null, null, false, 448, null
            );
            if (!nextKind.isOpenOrVoid()) {
                break;
            }
            count++;
        }
        return count;
    }

    public static PowderTunnelScanner.TunnelCandidate scanBestTunnelHeading(
        PowderTunnelScanner scanner,
        double baseYaw,
        List recentHeadings,
        Function1 penaltyLookup,
        Function1 inBiomeCheck
    ) {
        CachedBlockAccessor accessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        PowderTunnelScanner.TunnelCandidate bestCandidate = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        ArrayList<String> debugEntries = PowderMacroLogger.INSTANCE.isENABLED() ? new ArrayList<>() : null;
        Iterator offsets = scanner.yawOffsetSequence().iterator();

        while (offsets.hasNext()) {
            double offset = ((Number) offsets.next()).doubleValue();
            double candidateYaw = baseYaw + offset;
            if (isNearRecentHeading(candidateYaw, recentHeadings)) {
                continue;
            }
            StringBuilder sliceTrace = debugEntries != null ? new StringBuilder() : null;
            PowderTunnelScanner.TunnelCandidate candidate = scanner.measureTunnelHeading(
                accessor, candidateYaw, playerPos, inBiomeCheck, sliceTrace
            );
            double penalty = candidate != null ? ((Number) penaltyLookup.invoke(candidate.getYaw())).doubleValue() : 0.0;
            if (debugEntries != null) {
                debugEntries.add(formatProbeDebugEntry(offset, sliceTrace, candidate, penalty));
            }
            if (candidate == null) {
                continue;
            }
            if (candidate.getDepth() >= 15 && candidate.getGap() == 0 && penalty == 0.0) {
                logTunnelScanResults(playerPos, baseYaw, debugEntries, candidate, "unbeatable, scan ended early");
                return candidate;
            }
            double score = (double) candidate.getDepth() - penalty;
            if (bestCandidate == null || score > bestScore || (score == bestScore && candidate.getGap() < bestCandidate.getGap())) {
                bestCandidate = candidate;
                bestScore = score;
            }
        }
        logTunnelScanResults(playerPos, baseYaw, debugEntries, bestCandidate, null);
        return bestCandidate;
    }

    private static boolean isNearRecentHeading(double candidateYaw, Collection recentHeadings) {
        if (recentHeadings.isEmpty()) {
            return false;
        }
        for (Object item : recentHeadings) {
            double recentYaw = ((Number) item).doubleValue();
            if (Math.abs(Rotation.COMPANION.resolveFactorAlt((float) (candidateYaw - recentYaw))) < 30.0F) {
                return true;
            }
        }
        return false;
    }

    private static String formatProbeDebugEntry(
        double offset,
        StringBuilder sliceTrace,
        PowderTunnelScanner.TunnelCandidate candidate,
        double penalty
    ) {
        String sign = offset >= 0.0 ? "+" : "";
        String summary;
        if (candidate != null) {
            String penaltySuffix = penalty > 0.0 ? " mined -" + (int) penalty : "";
            summary = candidate.getGap() + "/" + candidate.getDepth() + penaltySuffix;
        } else {
            summary = "-";
        }
        return sign + (int) offset + ":" + sliceTrace + "=" + summary;
    }

    public static void logTunnelScanResults(
        Vec3 origin,
        double baseYaw,
        List debugEntries,
        PowderTunnelScanner.TunnelCandidate bestCandidate,
        String note
    ) {
        if (debugEntries == null) {
            return;
        }
        if (PowderMacroLogger.INSTANCE.isENABLED()) {
            String originText = PowderMacroLogger.INSTANCE.resolveText(origin);
            String yawText = PowderMacroLogger.INSTANCE.resolveTextAlt(baseYaw);
            Object bestDisplay = bestCandidate != null ? bestCandidate : "none";
            String noteSuffix = note != null ? ", " + note : "";
            NebulaChatLogger.logText(
                "Powder Macro",
                "Tunnel scan from " + originText + " around " + yawText + ": "
                    + debugEntries.size() + " headings probed, best " + bestDisplay + noteSuffix
            );
        }
        for (List chunk : (Iterable<List>) CollectionsKt.chunked(debugEntries, 6)) {
            if (PowderMacroLogger.INSTANCE.isENABLED()) {
                NebulaChatLogger.logText("Powder Macro", "  " + KotlinStringUtils.joinToString(chunk, "  "));
            }
        }
    }

    public static PowderTunnelScanner.TunnelCandidate measureTunnelHeading(
        PowderTunnelScanner scanner,
        CachedBlockAccessor accessor,
        double headingYaw,
        Vec3 origin,
        Function1 inBiomeCheck,
        StringBuilder traceOut
    ) {
        Vec3 forwardDir = scanner.yawToHorizontalDirection(headingYaw);
        Vec3 rightDir = new Vec3(-forwardDir.z, 0.0, forwardDir.x);
        int gap = -1;
        int stoneDepth = 0;

        for (int step = 1; step < 24; step++) {
            StringBuilder reasonOut = traceOut != null ? new StringBuilder() : null;
            PowderTunnelScanner.SliceKind kind = PowderTunnelScanner.classifyTunnelSliceDefault(
                scanner, accessor, forwardDir, rightDir, origin, step, inBiomeCheck, reasonOut, null, true, 128, null
            );
            appendSliceTrace(traceOut, kind, reasonOut);
            if (kind == PowderTunnelScanner.SliceKind.STONE) {
                if (gap < 0) {
                    gap = step - 1;
                }
                if (++stoneDepth >= 15) {
                    break;
                }
            } else if (gap >= 0 || kind != PowderTunnelScanner.SliceKind.OPEN || step > 8) {
                break;
            }
        }
        return stoneDepth >= 6 ? new PowderTunnelScanner.TunnelCandidate(headingYaw, gap, stoneDepth) : null;
    }

    private static void appendSliceTrace(
        StringBuilder traceOut,
        PowderTunnelScanner.SliceKind kind,
        StringBuilder reasonOut
    ) {
        if (traceOut == null) {
            return;
        }
        traceOut.append(kind.getSymbol());
        if (kind == PowderTunnelScanner.SliceKind.BLOCKED || kind == PowderTunnelScanner.SliceKind.VOID) {
            traceOut.append('(').append(reasonOut).append(')');
        }
    }

    public static final class YawOffsetSequenceBuilder extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {

        public double currentOffset;
        public int label;
        public Object receiver;

        public YawOffsetSequenceBuilder(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            SequenceScope scope = (SequenceScope) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            double offset;
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    this.receiver = scope;
                    this.label = 1;
                    if (scope.yield(Double.valueOf(0.0), this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    offset = 5.0;
                }
                case 1 -> { ResultKt.throwOnFailure(obj); offset = 5.0; }
                case 2 -> {
                    offset = this.currentOffset;
                    ResultKt.throwOnFailure(obj);
                    this.receiver = scope;
                    this.currentOffset = offset;
                    this.label = 3;
                    if (scope.yield(Double.valueOf(-offset), this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    offset += 5.0;
                }
                case 3 -> { offset = this.currentOffset; ResultKt.throwOnFailure(obj); offset += 5.0; }
                case 4 -> { ResultKt.throwOnFailure(obj); return Unit.INSTANCE; }
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            while (offset < 180.0) {
                this.receiver = scope;
                this.currentOffset = offset;
                this.label = 2;
                if (scope.yield(Double.valueOf(offset), this) == coroutineSuspended) { return coroutineSuspended; }
                this.receiver = scope;
                this.currentOffset = offset;
                this.label = 3;
                if (scope.yield(Double.valueOf(-offset), this) == coroutineSuspended) { return coroutineSuspended; }
                offset += 5.0;
            }
            this.receiver = SpillingKt.nullOutSpilledVariable(scope);
            this.currentOffset = offset;
            this.label = 4;
            return scope.yield(Double.valueOf(180.0), this) == coroutineSuspended ? coroutineSuspended : Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            YawOffsetSequenceBuilder builder = new YawOffsetSequenceBuilder(continuation);
            builder.receiver = obj;
            return builder;
        }

        public final Object emitYawOffsets(SequenceScope sequenceScope, Continuation continuation) {
            return ((YawOffsetSequenceBuilder) this.create(sequenceScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.emitYawOffsets((SequenceScope) obj, (Continuation) obj2);
        }
    }
}
