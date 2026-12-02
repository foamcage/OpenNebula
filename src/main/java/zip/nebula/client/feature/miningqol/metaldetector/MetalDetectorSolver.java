package zip.nebula.client.feature.miningqol.metaldetector;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.mining.core.MetalDetectorSample;
import zip.nebula.client.feature.miningqol.MetalDetectorMacroFeature;
import zip.nebula.client.feature.miningqol.core.TriStateAnswer;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class MetalDetectorSolver {

    public static final MetalDetectorSolver INSTANCE = new MetalDetectorSolver();
    public static TriangulationEstimate triangulationEstimate = new TriangulationEstimate(EstimateConfidence.NO_DATA);
    public static Vec3 TARGET_POSITION;
    public static MetalDetectorSample detectorReading;
    public static final Regex MATCH_REGEX = new Regex("TREASURE: (\\d+(?:\\.\\d+)?)m");
    public static final Regex ACTIVE_MATCH_REGEX = new Regex("^You found .+ with your Metal Detector!$");
    public static final Color HIGHLIGHT_COLOR = new Color(60, 220, 90);
    public static final ArrayDeque<DistanceSample> queue = new ArrayDeque<>();
    public static final List<MetalDetectorSample> ITEMS = new ArrayList<>();
    public static final LinkedHashSet<BlockPos> orderedSet = new LinkedHashSet<>();
    public static BlockPos targetPos;
    public static BlockPos activeTargetPos;
    public static long lastTimestamp;
    public static long activeLastTimestamp;
    public static BlockPos currentTargetPos;

    private static final long MOVEMENT_HISTORY_WINDOW_NANOS = 5000000000L;
    private static final long POST_CLAIM_COOLDOWN_MS = 3000L;
    private static final int MAX_STORED_SAMPLES = 40;

    public final boolean isMetalDetector() {
        if (!SkyBlockProfileTracker.INSTANCE.isSecondaryActive()
            || SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS) {
            return false;
        }
        if (Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Mines of Divan")) {
            return true;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 pos = player != null ? player.position() : null;
        return pos != null && DivanChestRepository.INSTANCE.isPosition(pos);
    }

    public final Vec3 getTARGET_POSITION() {
        return TARGET_POSITION;
    }

    public final TriangulationEstimate getTriangulationEstimate() {
        return triangulationEstimate;
    }

    public final MetalDetectorSample getDetectorReading() {
        return detectorReading;
    }

    public final Vec3 resolvePosition(int x, int y, int z) {
        return MetalDetectorPositionPlanner.resolveStandableInColumn(x, y, z);
    }

    public final Vec3 resolvePosition(BlockPos pos) {
        return MetalDetectorPositionPlanner.resolveStandableAtBlock(pos);
    }

    public static final Unit handleMetalDetector(double secondsElapsed) {
        NebulaChatLogger.processTextAlternate(
            "Metal Detector",
            "\u00a7aYou found the treasure in \u00a7e" + secondsElapsed + "\u00a7a seconds."
        );
        return Unit.INSTANCE;
    }

    public static final TriStateAnswer resolveTriStateAnswer(MetalDetectorSolver solver, BlockPos pos) {
        return solver.checkBlockChestViability(pos);
    }

    @Subscribe
    public final void onEnd(ClientTickEvent.End end) {
        if (!isSolverOrMacroActive()
            || SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS) {
            return;
        }
        DivanChestRepository.INSTANCE.updateChestRepositorySafe();
        if (!Objects.equals(DivanChestRepository.INSTANCE.getTargetPos(), targetPos)) {
            targetPos = DivanChestRepository.INSTANCE.getTargetPos();
            if (!ITEMS.isEmpty()) {
                recomputeTriangulation();
            }
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        if (player.tickCount % 10 == 0) {
            verifyLoadedCandidateChests();
            TARGET_POSITION = triangulationEstimate.getEstimateConfidence() == EstimateConfidence.AMBIGUOUS
                ? MetalDetectorPositionPlanner.findBestAmbiguityProbePosition()
                : null;
        }
        if (isSolverOverlayEnabled() && MetalDetectorMacroFeature.INSTANCE.getAnnounceTreasure() && isMetalDetector()) {
            announceSolvedChestIfNew();
        }
    }

    private void verifyLoadedCandidateChests() {
        if (ITEMS.size() < 2 || triangulationEstimate.getEstimateConfidence() == EstimateConfidence.CONFIRMED) {
            return;
        }
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return;
        }
        List<BlockPos> candidatesToCheck = CollectionsKt.distinct(
            CollectionsKt.plus(triangulationEstimate.getItems(), CollectionsKt.listOfNotNull(triangulationEstimate.getTargetPos()))
        );
        List<BlockPos> matchingLoadedChests = new ArrayList<>();
        for (BlockPos pos : candidatesToCheck) {
            if (level.isLoaded(pos)
                && level.getBlockState(pos).getBlock() instanceof ChestBlock
                && MetalDetectorTriangulator.resolveMetalDetectorTriangulator(
                    MetalDetectorTriangulator.INSTANCE,
                    ITEMS,
                    pos,
                    0,
                    4,
                    null
                ) == 0) {
                matchingLoadedChests.add(pos);
            }
        }
        if (matchingLoadedChests.size() == 1 && orderedSet.add(matchingLoadedChests.getFirst())) {
            recomputeTriangulation();
        }
    }

    private void announceSolvedChestIfNew() {
        BlockPos pos = triangulationEstimate.getTargetPos();
        if (pos != null && triangulationEstimate.isTriangulationEstimate() && !Objects.equals(currentTargetPos, pos)) {
            currentTargetPos = pos;
            NebulaChatLogger.processTextAlternate("Metal Detector", "Treasure at \u00a7e" + pos.toShortString());
        }
    }

    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) {
        if (!isSolverActiveInDivan()) {
            return;
        }
        boolean nowChest = changed.getNewState().getBlock() instanceof ChestBlock;
        boolean wasChest = changed.getOldState().getBlock() instanceof ChestBlock;
        if (wasChest == nowChest) {
            return;
        }
        if (nowChest) {
            orderedSet.add(changed.getPos().immutable());
        } else {
            orderedSet.remove(changed.getPos());
        }
        recomputeTriangulation();
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        if (isSolverActiveInDivan()) {
            MetalDetectorPositionPlanner.renderTreasureHighlight(render3DEvent);
        }
    }

    @Subscribe
    public final void onActionBarTitle(OverlayTitleEvent.ActionBarTitle actionBarTitle) {
        if (!isSolverActiveInDivan()) {
            return;
        }
        String stripped = NebulaRuntime.parseTextSecondary(actionBarTitle.getText().getString());
        MatchResult match = KotlinStringUtils.regexFind(MATCH_REGEX, stripped);
        if (match == null || match.getGroupValues().size() <= 1) {
            return;
        }
        Double distance = StringsKt.toDoubleOrNull(match.getGroupValues().get(1));
        if (distance == null) {
            return;
        }
        List<Vec3> recentPositions = MetalDetectorPositionPlanner.collectRecentMovementPositions(queue);
        if (!recentPositions.isEmpty()) {
            recordDetectorReading(new MetalDetectorSample(distance, recentPositions, System.currentTimeMillis()));
        }
    }

    @Subscribe
    public final void onSend(PacketEvent.Send send) {
        if (!(send.getPacket() instanceof ServerboundMovePlayerPacket movePacket) || !movePacket.hasPosition()) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        long nowNanos = System.nanoTime();
        Vec3 packetPos = new Vec3(
            movePacket.getX(player.getX()),
            movePacket.getY(player.getY()),
            movePacket.getZ(player.getZ())
        );
        synchronized (queue) {
            queue.addLast(new DistanceSample(nowNanos, packetPos));
            while (nowNanos - queue.first().getLastTimestamp() > MOVEMENT_HISTORY_WINDOW_NANOS) {
                queue.removeFirst();
            }
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String trimmed = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (isMetalDetector() && ACTIVE_MATCH_REGEX.matches(trimmed)) {
            onTreasureFoundChat();
        }
    }

    private void onTreasureFoundChat() {
        long nowMs = System.currentTimeMillis();
        activeTargetPos = MetalDetectorPositionPlanner.resolveClaimedChestPosition();
        if (isSolverOverlayEnabled() && MetalDetectorMacroFeature.INSTANCE.getShowTimeTaken() && activeLastTimestamp != 0L) {
            double secondsElapsed = NebulaRuntime.computeDistance((double) (nowMs - activeLastTimestamp) / 1000.0, 1);
            TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(
                1,
                () -> handleMetalDetector(secondsElapsed)
            );
        }
        lastTimestamp = nowMs;
        activeLastTimestamp = nowMs;
        ITEMS.clear();
        orderedSet.clear();
        triangulationEstimate = new TriangulationEstimate(EstimateConfidence.NO_DATA);
        TARGET_POSITION = null;
        detectorReading = null;
        currentTargetPos = null;
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        ITEMS.clear();
        orderedSet.clear();
        triangulationEstimate = new TriangulationEstimate(EstimateConfidence.NO_DATA);
        TARGET_POSITION = null;
        detectorReading = null;
        targetPos = null;
        activeTargetPos = null;
        lastTimestamp = 0L;
        activeLastTimestamp = 0L;
        currentTargetPos = null;
        synchronized (queue) {
            queue.clear();
        }
        DivanChestRepository.INSTANCE.updateChestRepositoryNow();
    }

    private void recordDetectorReading(MetalDetectorSample sample) {
        if (sample.getTimestampMs() - lastTimestamp < POST_CLAIM_COOLDOWN_MS
            && activeTargetPos != null
            && sample.isConsistentWithCandidate(activeTargetPos)) {
            return;
        }
        detectorReading = sample;
        for (MetalDetectorSample existing : ITEMS) {
            if (existing.matchesSample(sample)) {
                return;
            }
        }
        if (activeLastTimestamp == 0L) {
            activeLastTimestamp = sample.getTimestampMs();
        }
        ITEMS.add(sample);
        if (ITEMS.size() > MAX_STORED_SAMPLES) {
            ITEMS.removeFirst();
        }
        recomputeTriangulation();
    }

    private void recomputeTriangulation() {
        triangulationEstimate = runTriangulationPass();
        if (triangulationEstimate.getActiveCounter() >= 2 && ITEMS.size() > 2) {
            List<MetalDetectorSample> tail = CollectionsKt.takeLast(ITEMS, 2);
            ITEMS.clear();
            ITEMS.addAll(tail);
            triangulationEstimate = runTriangulationPass();
        }
    }

    private TriangulationEstimate runTriangulationPass() {
        List<?> knownChests = DivanChestRepository.INSTANCE.getItems();
        TriangulationEstimate primary = MetalDetectorTriangulator.INSTANCE.resolveComponent(
            ITEMS,
            DivanChestRepository.INSTANCE.getChestOffsets(),
            knownChests,
            orderedSet,
            posObj -> resolveTriStateAnswer(this, (BlockPos) posObj)
        );
        if (primary != null) {
            return primary;
        }
        TriangulationEstimate fallback = MetalDetectorTriangulator.INSTANCE.resolveComponent(
            ITEMS,
            MetalDetectorTriangulator.SearchBounds.COMPANION.getSearchBounds(),
            knownChests,
            orderedSet,
            posObj -> resolveTriStateAnswer(this, (BlockPos) posObj)
        );
        return fallback != null ? fallback : new TriangulationEstimate(EstimateConfidence.NO_DATA);
    }

    private TriStateAnswer checkBlockChestViability(BlockPos pos) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null || !level.isLoaded(pos)) {
            return TriStateAnswer.UNKNOWN;
        }
        BlockState aboveState = level.getBlockState(pos.above());
        if (!aboveState.getCollisionShape(level, pos.above()).isEmpty() && !(aboveState.getBlock() instanceof ChestBlock)) {
            return TriStateAnswer.NO;
        }
        return level.getBlockState(pos).isAir() ? TriStateAnswer.UNKNOWN : TriStateAnswer.YES;
    }

    private boolean isSolverOverlayEnabled() {
        return MetalDetectorMacroFeature.INSTANCE.getSolverOverlay();
    }

    private boolean isSolverOrMacroActive() {
        return isSolverOverlayEnabled()
            || MacroLifecycleManager.INSTANCE.getActiveMacro() == MetalDetectorMacroFeature.INSTANCE
            || MetalDetectorMacroTask.INSTANCE.isRunning();
    }

    private boolean isSolverActiveInDivan() {
        return isSolverOrMacroActive() && isMetalDetector();
    }

    public record TriangulationEstimate(
        EstimateConfidence estimateConfidence,
        BlockPos targetPos,
        List<BlockPos> items,
        int counter,
        int activeCounter
    ) {

        @SuppressWarnings("unchecked")
        public TriangulationEstimate(
            EstimateConfidence estimateConfidence,
            BlockPos targetPos,
            List<?> items,
            int counter,
            int activeCounter,
            int defaultsMask,
            DefaultConstructorMarker defaultMarker
        ) {
            if ((defaultsMask & 2) != 0) {
                targetPos = null;
            }
            if ((defaultsMask & 4) != 0) {
                items = CollectionsKt.emptyList();
            }
            if ((defaultsMask & 8) != 0) {
                counter = 0;
            }
            if ((defaultsMask & 16) != 0) {
                activeCounter = 0;
            }
            this(estimateConfidence, targetPos, (List<BlockPos>) items, counter, activeCounter);
        }

        public TriangulationEstimate(EstimateConfidence estimateConfidence) {
            this(estimateConfidence, null, CollectionsKt.emptyList(), 0, 0);
        }

        @SuppressWarnings("unchecked")
        public TriangulationEstimate(EstimateConfidence estimateConfidence, BlockPos targetPos, List<?> items, int counter) {
            this(estimateConfidence, targetPos, (List<BlockPos>) items, counter, 0);
        }

        public boolean isTriangulationEstimate() {
            return this.estimateConfidence == EstimateConfidence.LIKELY
                || this.estimateConfidence == EstimateConfidence.CONFIRMED;
        }

        public EstimateConfidence getEstimateConfidence() {
            return this.estimateConfidence;
        }

        public BlockPos getTargetPos() {
            return this.targetPos;
        }

        public List<BlockPos> getItems() {
            return this.items;
        }

        public int getCounter() {
            return this.counter;
        }

        public int getActiveCounter() {
            return this.activeCounter;
        }
    }

    public enum EstimateConfidence {
        NO_DATA,
        AMBIGUOUS,
        LIKELY,
        CONFIRMED;

        public static final EnumEntries<EstimateConfidence> ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public record DistanceSample(long lastTimestamp, Vec3 targetPosition) {

        public long getLastTimestamp() {
            return this.lastTimestamp;
        }

        public Vec3 getTargetPosition() {
            return this.targetPosition;
        }
    }
}
