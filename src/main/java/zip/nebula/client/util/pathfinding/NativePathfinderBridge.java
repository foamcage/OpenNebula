package zip.nebula.client.util.pathfinding;

import androidx.compose.runtime.internal.StabilityInferred;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.jvm.JvmField;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.waypoint.EtherwarpTarget;
import zip.nebula.client.identity.IdentityService;
import zip.nebula.client.nativebridge.NativeBridge;
import zip.nebula.client.util.io.LittleEndianByteWriter;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;
import zip.nebula.client.util.rotation.core.Rotation;
import net.minecraft.core.BlockPos;
import zip.nebula.client.util.pathfinding.aotv.AotvLanding;
import zip.nebula.client.util.pathfinding.aotv.AotvTeleport;
import zip.nebula.client.util.pathfinding.engine.ModeWeights;
import zip.nebula.client.util.pathfinding.engine.PathBinaryReader;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.engine.PathSegment;
import zip.nebula.client.util.pathfinding.engine.PathTimingProfile;
import zip.nebula.client.util.pathfinding.engine.PlayerPostureState;
import zip.nebula.client.util.pathfinding.engine.ReplanContext;
import zip.nebula.client.util.pathfinding.engine.SmoothRules;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpStop;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpTeleport;
import zip.nebula.client.util.pathfinding.search.PathPlan;
import zip.nebula.client.util.pathfinding.search.PathSearchStatus;
import zip.nebula.client.util.pathfinding.search.PlanMix;
import zip.nebula.client.util.pathfinding.search.PlanRequest;
import zip.nebula.client.util.pathfinding.search.SearchBudget;
import zip.nebula.client.util.pathfinding.walk.ParkourJump;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
public final class NativePathfinderBridge {

    public static final NativePathfinderBridge INSTANCE = new NativePathfinderBridge();

    public static volatile boolean engineReady;

    public static final AtomicInteger nextSearchId = new AtomicInteger(1);

    public static final AtomicInteger nextPlanId = new AtomicInteger(1);

    public final void pushBlockUpdates(long[] longVals, int[] idxs, int idx) {
        byte sizeDp = 6;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        LittleEndianByteWriter littleEndianByteWriter2 = littleEndianByteWriter;
        littleEndianByteWriter.resolveCount(idx);
        for (int i = 0; i < idx; i++) {
            littleEndianByteWriter2.resolveBlockPos(BlockPos.of(longVals[i]));
            littleEndianByteWriter2.resolveCountSecondary(idxs[i]);
        }
        this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
    }

    public static final Unit writeBlockPosPair(LittleEndianByteWriter littleEndianByteWriter, Pair pair) {
        littleEndianByteWriter.resolveBlockPos((BlockPos) pair.getFirst());
        littleEndianByteWriter.resolveBlockPos((BlockPos) pair.getSecond());
        return Unit.INSTANCE;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf8d980} ({@code Java_zip_nebula_client_IIlIIIlIIlllIlllIllIlIllIIIllIIIllIlIlllIllIIIlIllIlllIIIllllllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/IIlIIIlIIlllIlllIllIlIllIIIllIIIllIlIlllIllIIIlIllIlllIIIllllllI}
     * @jniSymbol {@code llIIIlIIlIlIllIIIlIIIlIlIlllllIlIllIlIllllIlllIIIllllIlllIlIIllI}
    */
    public final native Object initializeEngine(Continuation continuation);

    public final void setActiveWorldName(String str) {
        byte sizeDp = 2;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        littleEndianByteWriter.resolveText(str);
        this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
    }

    public static final Unit writeWalkTargetBlockPos(LittleEndianByteWriter littleEndianByteWriter, BlockPos pos) {
        littleEndianByteWriter.resolveBlockPos(pos);
        return Unit.INSTANCE;
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xf8d980}
     * JNI Export: {@code Java_zip_nebula_client_IIlIIIlIIlllIlllIllIlIllIIIllIIIllIlIlllIllIIIlIllIlllIIIllllllI__00024obliqa}
     * Original Class: {@code zip/nebula/client/IIlIIIlIIlllIlllIllIlIllIIIllIIIllIlIlllIllIIIlIllIlllIIIllllllI}
     */
    private static native void $obliqa();

    private void serializePlanRequest(LittleEndianByteWriter littleEndianByteWriter2, PlanRequest planRequest) {
        littleEndianByteWriter2.resolvePosition(planRequest.getStart());
        littleEndianByteWriter2.resolveEnabled(planRequest.isStartFlying());
        littleEndianByteWriter2.resolvePosition(planRequest.getGoal());
        littleEndianByteWriter2.resolveFactor(planRequest.getRadius());
        littleEndianByteWriter2.resolveCountPrimary(planRequest.getModes().getBitmask());
        PathTimingProfile timing = planRequest.getTiming();
        littleEndianByteWriter2.resolveFactor(timing.getWalkSpeed()).resolveFactor(timing.getFlySpeed()).resolveFactor(timing.getTakeoff()).resolveFactor(timing.getLanding()).resolveFactor(timing.getEtherwarp()).resolveFactor(timing.getAotv()).resolveFactor(timing.getPerDegree()).resolveFactor(timing.getAim()).resolveFactor(timing.getEwAim()).resolveFactor(timing.getEwPerDegree());
        planRequest.getWalk().writeCostsToBuffer(littleEndianByteWriter2);
        littleEndianByteWriter2.resolveDistance(planRequest.getEtherwarpRange());
        littleEndianByteWriter2.resolveDistance(planRequest.getEtherwarpEyeHeight());
        littleEndianByteWriter2.resolveEnabled(planRequest.isZpew());
        littleEndianByteWriter2.resolveCountSecondary(planRequest.getEtherwarpSuccessors());
        littleEndianByteWriter2.resolveCountAlternate(planRequest.getAotvDistance());
        littleEndianByteWriter2.resolveDistance(planRequest.getAotvEyeHeight());
        NativePathfinderBridge.LookTargetApplier.applyLookTarget(littleEndianByteWriter2, planRequest.getGrid());
        littleEndianByteWriter2.resolveEnabled(planRequest.isSmooth());
        planRequest.getRules().writeTo(littleEndianByteWriter2);
        littleEndianByteWriter2.resolveDistance(planRequest.getFlyMargin());
        littleEndianByteWriter2.resolveCount(planRequest.getMaxAnchors());
        littleEndianByteWriter2.resolveCollection(planRequest.getAvoid(), ((kotlin.jvm.functions.Function2) (littleEndianByteWriter, pos) -> NativePathfinderBridge.writeWalkTargetBlockPos((LittleEndianByteWriter) littleEndianByteWriter, (BlockPos) pos)));
        littleEndianByteWriter2.resolveCollection(planRequest.getStages(), ((kotlin.jvm.functions.Function2) (littleEndianByteWriter, etherwarpTarget) -> NativePathfinderBridge.writeWarpNode((LittleEndianByteWriter) littleEndianByteWriter, (EtherwarpTarget) etherwarpTarget)));
        littleEndianByteWriter2.resolveCollection(planRequest.getNoTeleport(), ((kotlin.jvm.functions.Function2) (littleEndianByteWriter, bounds) -> NativePathfinderBridge.writeExclusionAabb((LittleEndianByteWriter) littleEndianByteWriter, (AABB) bounds)));
        littleEndianByteWriter2.resolveCollection(planRequest.getBlacklisted(), ((kotlin.jvm.functions.Function2) (littleEndianByteWriter, spatialRegion) -> NativePathfinderBridge.writeWalkExclusionRegion((LittleEndianByteWriter) littleEndianByteWriter, (SpatialRegion) spatialRegion)));
        littleEndianByteWriter2.resolveFactor(planRequest.getTakeoffRise());
        ModeWeights weights = planRequest.getWeights();
        littleEndianByteWriter2.resolveFactor(weights.getWalk()).resolveFactor(weights.getFly()).resolveFactor(weights.getEtherwarp()).resolveFactor(weights.getAotv()).resolveFactor(weights.getWarpAtEnd());
    }

    public final int allocateSearchId() {
        int andIncrement = nextSearchId.getAndIncrement();
        return andIncrement == 0 ? nextSearchId.getAndIncrement() : andIncrement;
    }

    private PathBinaryReader invokeOpcode(int idx, byte[] byteVals) {
        if (!engineReady) {
            IdentityService.INSTANCE.awaitSessionToken();
        }
        byte[] byteVals2 = NativeBridge.nativeExecuteBinaryRequest(idx, byteVals);
        if (byteVals2 == null) {
            byteVals2 = new byte[0];
        }
        byte[] byteVals3 = byteVals2;
        return byteVals3.length == 1 && byteVals3[0] == -1 ? new PathBinaryReader(new byte[0]) : new PathBinaryReader(byteVals3);
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf8d980} ({@code Java_zip_nebula_client_IIlIIIlIIlllIlllIllIlIllIIIllIIIllIlIlllIllIIIlIllIlllIIIllllllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/IIlIIIlIIlllIlllIllIlIllIIIllIIIllIlIlllIllIIIlIllIlllIIIllllllI}
     * @jniSymbol {@code llIllIIIIlIIIlIIlIIIlIIIIIIIlIllIIllIlIllIlIIllIIlIlllllIIlIllll}
    */
    public final native boolean loadBlockRegistryPalette(byte[] byteVals);

    public final boolean isReady() {
        if (!engineReady) {
            IdentityService.INSTANCE.awaitSessionToken();
        }
        return engineReady;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf8d980} ({@code Java_zip_nebula_client_IIlIIIlIIlllIlllIllIlIllIIIllIIIllIlIlllIllIIIlIllIlllIIIllllllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/IIlIIIlIIlllIlllIllIlIllIIIllIIIllIlIlllIllIIIlIllIlllIIIllllllI}
     * @jniSymbol {@code IlIIIlIIlIIIllIIIlIllIIIIIllllIllIlllIlIlIIIllIIIllllIIlllIIlIlI}
    */
    private final native Object awaitEngineHandshake(Continuation continuation);

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf8d980} ({@code Java_zip_nebula_client_IIlIIIlIIlllIlllIllIlIllIIIllIIIllIlIlllIllIIIlIllIlllIIIllllllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/IIlIIIlIIlllIlllIllIlIllIIIllIIIllIlIlllIllIIIlIllIlllIIIllllllI}
     * @jniSymbol {@code llllIIIllIIllllllIIlIIIIIIllIllIIIllIlIIIIllIIllIlIIIlIlllllIIlI}
    */
    public final native void setEngineDataDirectory(String str);

    public final List applyTuningParams(Map map) {
        byte sizeDp = 38;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        LittleEndianByteWriter littleEndianByteWriter2 = littleEndianByteWriter;
        littleEndianByteWriter.resolveCount(map.size());
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            String key = (String) entry.getKey();
            float amount = ((Number) entry.getValue()).floatValue();
            littleEndianByteWriter2.resolveText(key).resolveFactor(amount);
        }
        PathBinaryReader pathBinaryReader = this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
        if (pathBinaryReader.isBinaryReader()) {
            return CollectionsKt.toList(map.keySet());
        } else {
            int binaryReaderNow = pathBinaryReader.getBinaryReaderNow();
            ArrayList list = new ArrayList(binaryReaderNow);
            for (int i = 0; i < binaryReaderNow; i++) {
                list.add(pathBinaryReader.getText());
            }
            return list;
        }
    }

    public final Vec3 raycastTeleportPoint(Vec3 vec, double doubleVal, Rotation rotation, int idx) {
        AotvLanding aotvLanding = this.raycastTeleport(vec, doubleVal, rotation, idx);
        return aotvLanding != null ? aotvLanding.getFeet() : null;
    }

    public static final Unit writeGoalVec3(LittleEndianByteWriter littleEndianByteWriter, Vec3 vec) {
        littleEndianByteWriter.resolvePosition(vec);
        return Unit.INSTANCE;
    }

    public final Pair computeHybridPlan(PlanRequest planRequest) {
        int andIncrement = nextPlanId.getAndIncrement();
        byte sizeDp = 13;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        planRequest.getBudget().writeTo(littleEndianByteWriter);
        littleEndianByteWriter.resolveCount(andIncrement);
        INSTANCE.serializePlanRequest(littleEndianByteWriter, planRequest);
        PathBinaryReader pathBinaryReader = this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
        return TuplesKt.to(andIncrement, this.readPlanResult(pathBinaryReader));
    }

    public final Pair loadMapCacheFile(String str, String str2) {
        byte sizeDp = 3;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        littleEndianByteWriter.resolveText(str).resolveText(str2);
        PathBinaryReader pathBinaryReader = this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
        return pathBinaryReader.isBinaryReader() ? TuplesKt.to(false, 0) : TuplesKt.to(pathBinaryReader.shouldBinaryReader(), pathBinaryReader.getBinaryReaderNow());
    }

    private List readFloatList(PathBinaryReader pathBinaryReader) {
        int binaryReaderNow = pathBinaryReader.getBinaryReaderNow();
        ArrayList list = new ArrayList(binaryReaderNow);
        for (int i = 0; i < binaryReaderNow; i++) {
            list.add(pathBinaryReader.getBinaryReader());
        }
        return list;
    }

    public static final Unit writePlanBlockPos(LittleEndianByteWriter littleEndianByteWriter, BlockPos pos) {
        littleEndianByteWriter.resolveBlockPos(pos);
        return Unit.INSTANCE;
    }

    private PathPlan readPlanResult(PathBinaryReader pathBinaryReader) {
        if (pathBinaryReader.isBinaryReader()) {
            return new PathPlan(PathSearchStatus.NOT_READY, -1.0F, 0, CollectionsKt.emptyList());
        } else {
            PathSearchStatus pathSearchStatus = PathSearchStatus.Companion.computePathSearchStatus(pathBinaryReader.getBinaryReaderSafe());
            if (pathSearchStatus.isEnabled()) {
                return new PathPlan(pathSearchStatus, -1.0F, 0, CollectionsKt.emptyList());
            } else {
                float binaryReader = pathBinaryReader.getBinaryReader();
                int binaryReaderNow = pathBinaryReader.getBinaryReaderNow();
                int binaryReaderFast = pathBinaryReader.getBinaryReaderFast();
                ArrayList list = new ArrayList(binaryReaderFast);
                for (int i = 0; i < binaryReaderFast; i++) {
                    PathSegment pathSegment;
                    label47: {
                        int idx;
                        ArrayList list2;
                        int index;
                        switch(pathBinaryReader.getBinaryReaderSafe()) {
                            case 0:
                                pathSegment = new PathSegment.Walk(PathPoint.COMPANION.resolveItems(pathBinaryReader), PathPoint.COMPANION.resolveItems(pathBinaryReader), ParkourJump.COMPANION.readList(pathBinaryReader), INSTANCE.readFloatList(pathBinaryReader));
                                break label47;
                            case 1:
                                boolean flag = pathBinaryReader.shouldBinaryReader();
                                boolean matched = pathBinaryReader.shouldBinaryReader();
                                index = pathBinaryReader.getBinaryReaderNow();
                                ArrayList list3 = new ArrayList(index);
                                for (int j = 0; j < index; j++) {
                                    list3.add(pathBinaryReader.getPosition());
                                }
                                List list4 = list3;
                                pathSegment = new PathSegment.Fly(list4, flag, matched);
                                break label47;
                            case 2:
                                pathSegment = new PathSegment.Etherwarp(EtherwarpTeleport.COMPANION.collectItems(pathBinaryReader));
                                break label47;
                            default:
                                idx = pathBinaryReader.getBinaryReaderFast();
                                list2 = new ArrayList(idx);
                                index = 0;
                        }
                        while (index < idx) {
                            list2.add(new AotvTeleport(pathBinaryReader.getRotation(), pathBinaryReader.getPosition()));
                            index++;
                        }
                        List list5 = list2;
                        pathSegment = new PathSegment.Aotv(list5);
                    }
                    list.add(pathSegment);
                }
                List list6 = list;
                PlanMix planMix = new PlanMix(pathBinaryReader.getBinaryReader(), pathBinaryReader.getBinaryReader(), pathBinaryReader.getBinaryReader(), pathBinaryReader.getBinaryReader());
                return new PathPlan(pathSearchStatus, binaryReader, binaryReaderNow, list6, planMix);
            }
        }
    }

    public final PathPlan retargetPlanPosition(int idx, Vec3 vec, Vec3 vec2, PlayerPostureState playerPostureState, SearchBudget searchBudget) {
        byte sizeDp = 15;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        searchBudget.writeTo(littleEndianByteWriter);
        littleEndianByteWriter.resolveCount(idx);
        littleEndianByteWriter.resolvePosition(vec);
        littleEndianByteWriter.resolvePosition(vec2);
        littleEndianByteWriter.resolveCountPrimary(playerPostureState.getCount());
        return this.readPlanResult(this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte()));
    }

    public final int saveMapCacheFile(String str) {
        byte sizeDp = 4;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        littleEndianByteWriter.resolveText(str);
        PathBinaryReader pathBinaryReader = this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
        return pathBinaryReader.isBinaryReader() ? 0 : pathBinaryReader.getBinaryReaderNow();
    }

    public final Integer queryMapFileVersion(String str) {
        int idx = 43;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        littleEndianByteWriter.resolveText(str);
        PathBinaryReader pathBinaryReader = this.invokeOpcode(idx, littleEndianByteWriter.getFlagByte());
        if (pathBinaryReader.isBinaryReader()) {
            String text = "The pathfinder didn't answer a map's version";
            throw new IllegalStateException(text.toString());
        } else {
            boolean flag = pathBinaryReader.shouldBinaryReader();
            idx = pathBinaryReader.getBinaryReaderNow();
            return flag ? idx : null;
        }
    }

    public final void uploadChunkBatch(byte[] byteVals) {
        this.invokeOpcode(5, byteVals);
    }

    public static WalkPath findWalkPathDefault(NativePathfinderBridge nativePathfinderBridge, Vec3 vec, List list, WalkCosts walkCosts, float floatVal, boolean flag, SmoothRules smoothRules, SearchBudget searchBudget, List list2, int idx, Object obj) {
        if ((idx & 8) != 0) {
            floatVal = 0.0F;
        }
        if ((idx & 16) != 0) {
            flag = true;
        }
        if ((idx & 32) != 0) {
            smoothRules = new SmoothRules(false, null, 3, null);
        }
        if ((idx & 64) != 0) {
            searchBudget = new SearchBudget(0, 0, 0, 7, null);
        }
        if ((idx & 128) != 0) {
            list2 = CollectionsKt.emptyList();
        }
        return nativePathfinderBridge.findWalkPath(vec, list, walkCosts, floatVal, flag, smoothRules, searchBudget, list2);
    }

    public final AotvLanding raycastTeleport(Vec3 vec, double doubleVal, Rotation rotation, int idx) {
        byte sizeDp = 11;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        littleEndianByteWriter.resolvePosition(vec);
        littleEndianByteWriter.resolveDistance(doubleVal);
        littleEndianByteWriter.resolveTarget(rotation);
        littleEndianByteWriter.resolveCountAlternate(idx);
        PathBinaryReader pathBinaryReader = this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
        return !pathBinaryReader.isBinaryReader() && pathBinaryReader.shouldBinaryReader() ? new AotvLanding(pathBinaryReader.getPosition(), pathBinaryReader.shouldBinaryReader()) : null;
    }

    public final PathPlan retargetPlanFull(int idx, ReplanContext replanContext, SearchBudget searchBudget) {
        byte sizeDp = 14;
        LittleEndianByteWriter littleEndianByteWriter2 = new LittleEndianByteWriter(0, 1, null);
        searchBudget.writeTo(littleEndianByteWriter2);
        littleEndianByteWriter2.resolveCount(idx);
        littleEndianByteWriter2.resolvePosition(replanContext.getFrom());
        littleEndianByteWriter2.resolveCountPrimary(replanContext.getMotion().getCount());
        Integer segment = replanContext.getSegment();
        littleEndianByteWriter2.resolveCountSecondary(segment != null ? segment : '\uffff');
        littleEndianByteWriter2.resolveTarget(replanContext.getView());
        littleEndianByteWriter2.resolveCollection(replanContext.getAvoid(), ((kotlin.jvm.functions.Function2) (littleEndianByteWriter, pos) -> NativePathfinderBridge.writePlanBlockPos((LittleEndianByteWriter) littleEndianByteWriter, (BlockPos) pos)));
        littleEndianByteWriter2.resolveCollection(replanContext.getRefused(), ((kotlin.jvm.functions.Function2) (littleEndianByteWriter, pair) -> NativePathfinderBridge.writeBlockPosPair((LittleEndianByteWriter) littleEndianByteWriter, (kotlin.Pair) pair)));
        littleEndianByteWriter2.resolveEnabled(replanContext.isFresh());
        return this.readPlanResult(this.invokeOpcode(sizeDp, littleEndianByteWriter2.getFlagByte()));
    }

    private WalkPath readWalkPathResult(PathBinaryReader pathBinaryReader) {
        if (pathBinaryReader.isBinaryReader()) {
            return new WalkPath(PathSearchStatus.NOT_READY, -1.0F, 0, CollectionsKt.emptyList(), CollectionsKt.emptyList());
        } else {
            PathSearchStatus pathSearchStatus = PathSearchStatus.Companion.computePathSearchStatus(pathBinaryReader.getBinaryReaderSafe());
            return pathSearchStatus.isEnabled() ? new WalkPath(pathSearchStatus, -1.0F, 0, CollectionsKt.emptyList(), CollectionsKt.emptyList()) : new WalkPath(pathSearchStatus, pathBinaryReader.getBinaryReader(), pathBinaryReader.getBinaryReaderNow(), PathPoint.COMPANION.resolveItems(pathBinaryReader), PathPoint.COMPANION.resolveItems(pathBinaryReader), ParkourJump.COMPANION.readList(pathBinaryReader), this.readFloatList(pathBinaryReader));
        }
    }

    public static final Unit writePlanExclusionRegion(LittleEndianByteWriter littleEndianByteWriter, SpatialRegion spatialRegion) {
        littleEndianByteWriter.resolveTargetAlt(spatialRegion);
        return Unit.INSTANCE;
    }

    public final List listTuningParams() {
        PathBinaryReader pathBinaryReader = this.invokeOpcode(39, new byte[0]);
        if (pathBinaryReader.isBinaryReader()) {
            return CollectionsKt.emptyList();
        } else {
            int binaryReaderNow = pathBinaryReader.getBinaryReaderNow();
            ArrayList list = new ArrayList(binaryReaderNow);
            for (int i = 0; i < binaryReaderNow; i++) {
                list.add(new NativePathfinderBridge.TuningParam(pathBinaryReader.getText(), pathBinaryReader.getBinaryReader(), pathBinaryReader.getBinaryReader(), pathBinaryReader.shouldBinaryReader(), pathBinaryReader.getText()));
            }
            return list;
        }
    }

    public final void releasePlan(int idx) {
        byte sizeDp = 16;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        littleEndianByteWriter.resolveCount(idx);
        this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
    }

    public final void cancelSearch(int idx) {
        byte sizeDp = 17;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        littleEndianByteWriter.resolveCount(idx);
        this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
    }

    public final void clearChunkPositions(Map map) {
        byte sizeDp = 7;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        LittleEndianByteWriter littleEndianByteWriter2 = littleEndianByteWriter;
        littleEndianByteWriter.resolveCount(map.size());
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            long val = ((Number) entry.getKey()).longValue();
            Collection value = (Collection) entry.getValue();
            littleEndianByteWriter2.resolveCountAlternate(ChunkPos.getX(val));
            littleEndianByteWriter2.resolveCountAlternate(ChunkPos.getZ(val));
            littleEndianByteWriter2.resolveCountSecondary(value.size());
            Iterator it = value.iterator();
            while (it.hasNext()) {
                long val2 = ((Number) it.next()).longValue();
                littleEndianByteWriter2.resolveBlockPos(BlockPos.of(val2));
            }
        }
        this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
    }

    private void serializeWalkRequest(LittleEndianByteWriter littleEndianByteWriter2, Vec3 vec2, List list, WalkCosts walkCosts, float floatVal, boolean flag, SmoothRules smoothRules, List list2) {
        littleEndianByteWriter2.resolvePosition(vec2);
        littleEndianByteWriter2.resolveCollection(list, ((kotlin.jvm.functions.Function2) (littleEndianByteWriter, vec) -> NativePathfinderBridge.writeGoalVec3((LittleEndianByteWriter) littleEndianByteWriter, (Vec3) vec)));
        littleEndianByteWriter2.resolveFactor(floatVal);
        walkCosts.writeCostsToBuffer(littleEndianByteWriter2);
        littleEndianByteWriter2.resolveEnabled(flag);
        smoothRules.writeTo(littleEndianByteWriter2);
        littleEndianByteWriter2.resolveCollection(list2, ((kotlin.jvm.functions.Function2) (littleEndianByteWriter, spatialRegion) -> NativePathfinderBridge.writePlanExclusionRegion((LittleEndianByteWriter) littleEndianByteWriter, (SpatialRegion) spatialRegion)));
    }

    public final void resetTuningParams() {
        byte sizeDp = 38;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        littleEndianByteWriter.resolveCount(-1);
        this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
    }

    public final int getBlockStateId(BlockPos pos) {
        byte sizeDp = 8;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        littleEndianByteWriter.resolveBlockPos(pos);
        PathBinaryReader pathBinaryReader = this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
        return pathBinaryReader.isBinaryReader() ? -1 : pathBinaryReader.getBinaryReaderDirect();
    }

    public final Pair pollSearchProgress(int idx) {
        byte sizeDp = 40;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        littleEndianByteWriter.resolveCount(idx);
        PathBinaryReader pathBinaryReader = this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
        return !pathBinaryReader.isBinaryReader() && pathBinaryReader.shouldBinaryReader() ? TuplesKt.to(pathBinaryReader.getBinaryReaderNow(), pathBinaryReader.getText()) : null;
    }

    public final EtherwarpStop raycastEtherwarp(Vec3 vec, Rotation rotation, double doubleVal, float floatVal) {
        byte sizeDp = 18;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        littleEndianByteWriter.resolvePosition(vec);
        littleEndianByteWriter.resolveTarget(rotation);
        littleEndianByteWriter.resolveDistance(doubleVal);
        littleEndianByteWriter.resolveFactor(floatVal);
        PathBinaryReader pathBinaryReader = this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
        return !pathBinaryReader.isBinaryReader() && pathBinaryReader.shouldBinaryReader() ? new EtherwarpStop(pathBinaryReader.getBlockPos(), pathBinaryReader.shouldBinaryReader(), pathBinaryReader.shouldBinaryReader()) : null;
    }

    public final WalkPath findWalkPath(Vec3 vec, List list, WalkCosts walkCosts, float floatVal, boolean flag, SmoothRules smoothRules, SearchBudget searchBudget, List list2) {
        byte sizeDp = 9;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        searchBudget.writeTo(littleEndianByteWriter);
        INSTANCE.serializeWalkRequest(littleEndianByteWriter, vec, list, walkCosts, floatVal, flag, smoothRules, list2);
        return this.readWalkPathResult(this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte()));
    }

    public static final Object accessAwaitEngineHandshake(NativePathfinderBridge nativePathfinderBridge, Continuation continuation) {
        return nativePathfinderBridge.awaitEngineHandshake(continuation);
    }

    public final SurfaceInfo querySurfaceAtBlock(BlockPos pos) {
        byte sizeDp = 42;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        littleEndianByteWriter.resolveBlockPos(pos);
        PathBinaryReader pathBinaryReader = this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
        return !pathBinaryReader.isBinaryReader() && pathBinaryReader.shouldBinaryReader() ? new SurfaceInfo(pathBinaryReader.getBlockPos(), (double) pathBinaryReader.getBinaryReader(), pathBinaryReader.getBinaryReaderFast(), pathBinaryReader.getPosition()) : null;
    }

    public final short[] readChunkSectionStates(int idx, int offset, int step) {
        short[] shortVals = null;
        byte sizeDp = 22;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        littleEndianByteWriter.resolveCountAlternate(idx).resolveCountAlternate(offset).resolveCountAlternate(step);
        PathBinaryReader pathBinaryReader = this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
        if (pathBinaryReader.isBinaryReader() || !pathBinaryReader.shouldBinaryReader()) {
            return null;
        } else if (pathBinaryReader.shouldBinaryReader()) {
            return new short[] { (short) pathBinaryReader.getBinaryReaderFast() };
        } else {
            int index = 0;
            for (shortVals = new short[4096]; index < 4096; index++) {
                shortVals[index] = (short) pathBinaryReader.getBinaryReaderFast();
            }
            return shortVals;
        }
    }

    public final Double measureLineWalkCost(Vec3 vec, Vec3 vec2) {
        byte sizeDp = 25;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        littleEndianByteWriter.resolvePosition(vec).resolvePosition(vec2);
        PathBinaryReader pathBinaryReader = this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
        return !pathBinaryReader.isBinaryReader() && pathBinaryReader.shouldBinaryReader() ? pathBinaryReader.getBinaryReaderCached() : null;
    }

    public static EtherwarpStop raycastEtherwarpDefault(NativePathfinderBridge nativePathfinderBridge, Vec3 vec, Rotation rotation, double doubleVal, float floatVal, int idx, Object obj) {
        if ((idx & 8) != 0) {
            floatVal = 0.0F;
        }
        return nativePathfinderBridge.raycastEtherwarp(vec, rotation, doubleVal, floatVal);
    }

    public final NativePathfinderBridge.LineCheck checkDirectLine(Vec3 vec, Vec3 vec2) {
        byte sizeDp = 24;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        littleEndianByteWriter.resolvePosition(vec).resolvePosition(vec2);
        PathBinaryReader pathBinaryReader = this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
        return pathBinaryReader.isBinaryReader() ? new NativePathfinderBridge.LineCheck(false, true, false) : new NativePathfinderBridge.LineCheck(pathBinaryReader.shouldBinaryReader(), pathBinaryReader.shouldBinaryReader(), pathBinaryReader.shouldBinaryReader());
    }

    public final NativePathfinderBridge.WalkIndexStatus getWalkIndexStatus() {
        PathBinaryReader pathBinaryReader = this.invokeOpcode(45, new byte[0]);
        return pathBinaryReader.isBinaryReader() ? null : new NativePathfinderBridge.WalkIndexStatus(pathBinaryReader.shouldBinaryReader(), pathBinaryReader.shouldBinaryReader(), pathBinaryReader.shouldBinaryReader(), pathBinaryReader.shouldBinaryReader(), pathBinaryReader.shouldBinaryReader(), pathBinaryReader.shouldBinaryReader(), pathBinaryReader.getBinaryReaderNow(), pathBinaryReader.getBinaryReaderNow(), pathBinaryReader.getBinaryReaderNow());
    }

    public final SurfaceInfo querySurfaceAtPoint(Vec3 vec) {
        byte sizeDp = 19;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        littleEndianByteWriter.resolvePosition(vec);
        PathBinaryReader pathBinaryReader = this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
        return !pathBinaryReader.isBinaryReader() && pathBinaryReader.shouldBinaryReader() ? new SurfaceInfo(pathBinaryReader.getBlockPos(), (double) pathBinaryReader.getBinaryReader(), pathBinaryReader.getBinaryReaderFast(), pathBinaryReader.getPosition()) : null;
    }

    public static final Unit writeExclusionAabb(LittleEndianByteWriter littleEndianByteWriter, AABB bounds) {
        littleEndianByteWriter.resolveBoundingBox(bounds);
        return Unit.INSTANCE;
    }

    public static final Unit writeWalkExclusionRegion(LittleEndianByteWriter littleEndianByteWriter, SpatialRegion spatialRegion) {
        littleEndianByteWriter.resolveTargetAlt(spatialRegion);
        return Unit.INSTANCE;
    }

    public final boolean isEtherwarpLandingValid(BlockPos pos) {
        byte sizeDp = 23;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        littleEndianByteWriter.resolveBlockPos(pos);
        PathBinaryReader pathBinaryReader = this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
        return !pathBinaryReader.isBinaryReader() && pathBinaryReader.shouldBinaryReader();
    }

    public final void updateMovementProfile(WalkCosts walkCosts) {
        byte sizeDp = 44;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        walkCosts.writeCostsToBuffer(littleEndianByteWriter);
        this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
    }

    public final boolean hasDirectLineOfWalk(Vec3 vec, Vec3 vec2) {
        byte sizeDp = 26;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        littleEndianByteWriter.resolvePosition(vec).resolvePosition(vec2);
        PathBinaryReader pathBinaryReader = this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
        return !pathBinaryReader.isBinaryReader() && pathBinaryReader.shouldBinaryReader();
    }

    public static final Unit writeWarpNode(LittleEndianByteWriter littleEndianByteWriter, EtherwarpTarget etherwarpTarget) {
        etherwarpTarget.writeToBuffer(littleEndianByteWriter);
        return Unit.INSTANCE;
    }

    public final long[] listCachedChunksInRect(int idx, int offset, int step, int cursor) {
        long[] longVals = null;
        int index = 27;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        littleEndianByteWriter.resolveCountAlternate(idx).resolveCountAlternate(offset).resolveCountAlternate(step).resolveCountAlternate(cursor);
        PathBinaryReader pathBinaryReader = this.invokeOpcode(index, littleEndianByteWriter.getFlagByte());
        if (pathBinaryReader.isBinaryReader()) {
            return new long[0];
        } else {
            int index2 = 0;
            index = pathBinaryReader.getBinaryReaderNow();
            for (longVals = new long[index]; index2 < index; index2++) {
                longVals[index2] = ChunkPos.pack(pathBinaryReader.getBinaryReaderDirect(), pathBinaryReader.getBinaryReaderDirect());
            }
            return longVals;
        }
    }

    public final List getWalkGraphEdges(BlockPos pos) {
        byte sizeDp = 21;
        LittleEndianByteWriter littleEndianByteWriter = new LittleEndianByteWriter(0, 1, null);
        littleEndianByteWriter.resolveBlockPos(pos);
        PathBinaryReader pathBinaryReader = this.invokeOpcode(sizeDp, littleEndianByteWriter.getFlagByte());
        if (pathBinaryReader.isBinaryReader()) {
            return CollectionsKt.emptyList();
        } else {
            int binaryReaderFast = pathBinaryReader.getBinaryReaderFast();
            ArrayList list = new ArrayList(binaryReaderFast);
            for (int i = 0; i < binaryReaderFast; i++) {
                list.add(new NativePathfinderBridge.EdgeInfo(pathBinaryReader.getBlockPos(), pathBinaryReader.getBinaryReader(), pathBinaryReader.getBinaryReaderSafe()));
            }
            return list;
        }
    }

    public static final class InitializeEngineContinuation extends ContinuationImpl {

        public Object result;

        public final NativePathfinderBridge this$0;

        public int label;

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.label |= Integer.MIN_VALUE;
            return this.this$0.initializeEngine(this);
        }

        public InitializeEngineContinuation(NativePathfinderBridge this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }
    }

    public static final class LineCheck {

        public final boolean exists;

        public final boolean hasBigYChange;

        public final boolean hasLiquid;

        public LineCheck(boolean exists2, boolean hasBigYChange2, boolean hasLiquid2) {
            this.exists = exists2;
            this.hasBigYChange = hasBigYChange2;
            this.hasLiquid = hasLiquid2;
        }

        public final boolean isExists() {
            return this.exists;
        }

        public final boolean hasBigYChange() {
            return this.hasBigYChange;
        }

        public final boolean hasLiquid() {
            return this.hasLiquid;
        }

        @Override
        public String toString() {
            boolean hasLiquid2 = this.hasLiquid;
            boolean hasBigYChange2 = this.hasBigYChange;
            boolean exists2 = this.exists;
            return "LineCheck(exists=" + exists2 + ", hasBigYChange=" + hasBigYChange2 + ", hasLiquid=" + hasLiquid2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = Boolean.hashCode(this.exists);
            idx = idx * 31 + Boolean.hashCode(this.hasBigYChange);
            return idx * 31 + Boolean.hashCode(this.hasLiquid);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof NativePathfinderBridge.LineCheck)) {
                return false;
            } else {
                NativePathfinderBridge.LineCheck lineCheck = (NativePathfinderBridge.LineCheck) other;
                if (this.exists != lineCheck.exists) {
                    return false;
                } else {
                    return !(this.hasBigYChange != lineCheck.hasBigYChange) && (this.hasLiquid == lineCheck.hasLiquid);
                }
            }
        }
    }

    public static final class TuningParam {

        public final String name;

        public final float value;

        public final float defaultValue;

        public final boolean baked;

        public final String doc;

        public TuningParam(String name2, float value2, float defaultValue2, boolean baked2, String doc2) {
            this.name = name2;
            this.value = value2;
            this.defaultValue = defaultValue2;
            this.baked = baked2;
            this.doc = doc2;
        }

        public final String getName() {
            return this.name;
        }

        public final float getValue() {
            return this.value;
        }

        public final float getDefaultValue() {
            return this.defaultValue;
        }

        public final boolean isBaked() {
            return this.baked;
        }

        public final String getDoc() {
            return this.doc;
        }

        @Override
        public String toString() {
            String doc2 = this.doc;
            boolean baked2 = this.baked;
            float defaultValue2 = this.defaultValue;
            float value2 = this.value;
            String name2 = this.name;
            return "TuningParam(name=" + name2 + ", value=" + value2 + ", default=" + defaultValue2 + ", baked=" + baked2 + ", doc=" + doc2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.name.hashCode();
            idx = idx * 31 + Float.hashCode(this.value);
            idx = idx * 31 + Float.hashCode(this.defaultValue);
            idx = idx * 31 + Boolean.hashCode(this.baked);
            return idx * 31 + this.doc.hashCode();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof NativePathfinderBridge.TuningParam)) {
                return false;
            } else {
                NativePathfinderBridge.TuningParam tuningParam = (NativePathfinderBridge.TuningParam) other;
                if (!Objects.equals(this.name, tuningParam.name)) {
                    return false;
                } else if (Float.compare(this.value, tuningParam.value) != 0) {
                    return false;
                } else if (Float.compare(this.defaultValue, tuningParam.defaultValue) != 0) {
                    return false;
                } else {
                    return !(this.baked != tuningParam.baked) && (Objects.equals(this.doc, tuningParam.doc));
                }
            }
        }
    }

    public static final class EdgeInfo {

        public final BlockPos to;

        public final float rise;

        public final int kind;


        public EdgeInfo(BlockPos to2, float rise2, int kind2) {
            this.to = to2;
            this.rise = rise2;
            this.kind = kind2;
        }

        public final BlockPos getTo() {
            return this.to;
        }

        public final float getRise() {
            return this.rise;
        }

        public final int getKind() {
            return this.kind;
        }

        @Override
        public String toString() {
            int kind2 = this.kind;
            float rise2 = this.rise;
            BlockPos to2 = this.to;
            return "EdgeInfo(to=" + to2 + ", rise=" + rise2 + ", kind=" + kind2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.to.hashCode();
            idx = idx * 31 + Float.hashCode(this.rise);
            return idx * 31 + Integer.hashCode(this.kind);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof NativePathfinderBridge.EdgeInfo)) {
                return false;
            } else {
                NativePathfinderBridge.EdgeInfo edgeInfo = (NativePathfinderBridge.EdgeInfo) other;
                if (!Objects.equals(this.to, edgeInfo.to)) {
                    return false;
                } else {
                    return !(Float.compare(this.rise, edgeInfo.rise) != 0) && (this.kind == edgeInfo.kind);
                }
            }
        }
    }

    public static final class HandshakeContinuation extends ContinuationImpl {

        public Object spilledFirst;

        public Object spilledSecond;

        public Object spilledThird;

        public Object spilledFourth;

        public Object spilledFifth;

        public Object spilledSixth;

        public Object spilledSeventh;

        public Object result;

        public final NativePathfinderBridge this$0;

        public int label;

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.label |= Integer.MIN_VALUE;
            return NativePathfinderBridge.accessAwaitEngineHandshake(this.this$0, this);
        }

        public HandshakeContinuation(NativePathfinderBridge this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }
    }

    public static final class WalkIndexStatus {

        public final boolean playerKnown;

        public final boolean hasWalkIndex;

        public final boolean walkIndexMatchesPlayer;

        public final boolean componentsReady;

        public final boolean roadmapBuilt;

        public final boolean roadmapRequested;

        public final int roadmapRowsBuilt;

        public final int roadmapTotalRows;

        public final int chunkCount;

        public final boolean walkIndexReady;

        public final boolean isWalkIndexReady() {
            return this.walkIndexReady;
        }

        public final int getRoadmapTotalRows() {
            return this.roadmapTotalRows;
        }

        public final boolean isRoadmapRequested() {
            return this.roadmapRequested;
        }

        public final boolean hasWalkIndex() {
            return this.hasWalkIndex;
        }

        public final boolean isWalkIndexMatchesPlayer() {
            return this.walkIndexMatchesPlayer;
        }

        public WalkIndexStatus(boolean playerKnown2, boolean hasWalkIndex2, boolean walkIndexMatchesPlayer2, boolean componentsReady2, boolean roadmapBuilt2, boolean roadmapRequested2, int roadmapRowsBuilt2, int roadmapTotalRows2, int chunkCount2) {
            this.playerKnown = playerKnown2;
            this.hasWalkIndex = hasWalkIndex2;
            this.walkIndexMatchesPlayer = walkIndexMatchesPlayer2;
            this.componentsReady = componentsReady2;
            this.roadmapBuilt = roadmapBuilt2;
            this.roadmapRequested = roadmapRequested2;
            this.roadmapRowsBuilt = roadmapRowsBuilt2;
            this.roadmapTotalRows = roadmapTotalRows2;
            this.chunkCount = chunkCount2;
            this.walkIndexReady = this.walkIndexMatchesPlayer && this.componentsReady;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof NativePathfinderBridge.WalkIndexStatus)) {
                return false;
            } else {
                NativePathfinderBridge.WalkIndexStatus walkIndexStatus = (NativePathfinderBridge.WalkIndexStatus) other;
                if (this.playerKnown != walkIndexStatus.playerKnown) {
                    return false;
                } else if (this.hasWalkIndex != walkIndexStatus.hasWalkIndex) {
                    return false;
                } else if (this.walkIndexMatchesPlayer != walkIndexStatus.walkIndexMatchesPlayer) {
                    return false;
                } else if (this.componentsReady != walkIndexStatus.componentsReady) {
                    return false;
                } else if (this.roadmapBuilt != walkIndexStatus.roadmapBuilt) {
                    return false;
                } else if (this.roadmapRequested != walkIndexStatus.roadmapRequested) {
                    return false;
                } else if (this.roadmapRowsBuilt != walkIndexStatus.roadmapRowsBuilt) {
                    return false;
                } else {
                    return !(this.roadmapTotalRows != walkIndexStatus.roadmapTotalRows) && (this.chunkCount == walkIndexStatus.chunkCount);
                }
            }
        }

        @Override
        public String toString() {
            String str = !this.hasWalkIndex ? "no walk index" : (!this.walkIndexMatchesPlayer ? "a walk index not for this world or player yet" : (!this.componentsReady ? "a walk index for the player, components still being worked out" : "a walk index for the player"));
            String text = this.roadmapBuilt ? "roadmap built (" + this.roadmapRowsBuilt + " rows)" : (this.roadmapTotalRows > 0 ? "roadmap " + this.roadmapRowsBuilt + " of " + this.roadmapTotalRows + " rows" : (this.roadmapRequested ? "roadmap asked for" : "no roadmap"));
            String text2 = this.playerKnown ? "player known" : "player unknown";
            int chunkCount2 = this.chunkCount;
            return text2 + ", " + str + ", " + text + ", " + chunkCount2 + " chunks";
        }

        @Override
        public int hashCode() {
            int idx = Boolean.hashCode(this.playerKnown);
            idx = idx * 31 + Boolean.hashCode(this.hasWalkIndex);
            idx = idx * 31 + Boolean.hashCode(this.walkIndexMatchesPlayer);
            idx = idx * 31 + Boolean.hashCode(this.componentsReady);
            idx = idx * 31 + Boolean.hashCode(this.roadmapBuilt);
            idx = idx * 31 + Boolean.hashCode(this.roadmapRequested);
            idx = idx * 31 + Integer.hashCode(this.roadmapRowsBuilt);
            idx = idx * 31 + Integer.hashCode(this.roadmapTotalRows);
            return idx * 31 + Integer.hashCode(this.chunkCount);
        }

        public final boolean isRoadmapBuilt() {
            return this.roadmapBuilt;
        }

        public final boolean isComponentsReady() {
            return this.componentsReady;
        }

        public final int getRoadmapRowsBuilt() {
            return this.roadmapRowsBuilt;
        }
    }

   public final static class LookTargetApplier {
      public static final void applyLookTarget(LittleEndianByteWriter littleEndianByteWriter, MouseGcdGrid mouseGcdGrid) {
         Rotation rotation;
         label20: {
            if (mouseGcdGrid != null) {
               rotation = mouseGcdGrid.getOriginRotation();
               if (rotation != null) {
                  break label20;
               }
            }

            rotation = new Rotation(0.0F, 0.0F);
         }

         littleEndianByteWriter.resolveTarget(rotation);
         littleEndianByteWriter.resolveDistance(mouseGcdGrid != null ? mouseGcdGrid.getDegreesPerStep() : 0.0);
      }
   }
}
