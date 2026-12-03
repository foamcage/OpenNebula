package zip.nebula.client.feature.glacialcave;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.feature.glacialcave.FrozenTreasureMacroFeature.MacroState;
import zip.nebula.client.feature.glacialcave.FrozenTreasureScanner.FrozenTreasureTarget;
import zip.nebula.client.feature.glacialcave.FrozenTreasureScanner.OcclusionResult;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.world.WorldUtils;

final class FrozenTreasureStateRunner {
    private static final long COOLDOWN_AFTER_MINE_MS = 1_200L;
    private static final long COOLDOWN_ON_SKIP_MS = 5_000L;
    private static final long COOLDOWN_ON_WRONG_BLOCK_MS = 15_000L;
    private static final long COOLDOWN_ON_UNREACHABLE_MS = 8_000L;
    private static final long COOLDOWN_NO_STAND_MS = 2_000L;
    private static final long COOLDOWN_MIN_REST_BEFORE_RECYCLE_MS = 1_200L;
    private static final int ENTITY_MAX_FAILURES = 2;
    private static final long ENTITY_BLACKLIST_MS = 60_000L;
    private static final long POST_BREAK_VERIFY_DELAY_MS = 750L;
    private static final double EXPOSED_DETOUR_PREFER_DIST = 5.5;
    private static final long PATH_STALL_TIMEOUT_MS = 3_000L;
    private static final long PATH_NO_APPROACH_TIMEOUT_MS = 9_000L;
    private static final double PATH_PROGRESS_MIN_DIST_SQ = 0.49;
    private static final double PATH_PROGRESS_APPROACH_DELTA = 0.35;
    private static final double PATH_ARRIVAL_THRESHOLD = 0.28;
    private static final long PICKAXE_ABILITY_THROTTLE_MS = 2_500L;
    private static final long ROGUE_SWORD_REFRESH_MS = 29_500L;
    private static final int ROGUE_SWORD_MIN_MANA = 50;
    private static final long ROGUE_SWORD_MANA_FRESH_MS = 3_000L;
    private static final int ROGUE_SWORD_RETURN_DELAY_TICKS = 2;
    private static final int ROGUE_SWORD_SWAP_TIMEOUT_TICKS = 30;
    private static final long MINING_NO_SWING_RECOVER_MS = 1_000L;
    private static final long MINING_NO_SWING_ABORT_MS = 2_400L;
    private static final double MINING_FACE_INSET = 0.20;
    private static final double MINING_SLIVER_FACE_INSET = 0.08;
    private static final int MULTI_HIT_MAX_REBREAKS = 8;
    private static final int STANDARD_MAX_REBREAKS = 2;
    private static final int MULTI_HIT_WAIT_TICKS = 8;
    private static final long IDLE_ROAM_DELAY_MS = 2_500L;
    private static final double CAVE_ANCHOR_MIN_SPACING_SQ = 14.0 * 14.0;
    private static final double CAVE_ROAM_MIN_DIST_SQ = 16.0 * 16.0;
    private static final int MAX_CAVE_ANCHORS = 14;
    private static final long RECOVERY_WATCHDOG_MS = 3_000L;

    private record InReachSelection(FrozenTreasureTarget target, BlockPos blockToMine) {
    }

    private record PathSelection(FrozenTreasureTarget target, BlockPos standPos) {
    }

    private record CooldownEntry(long startedMs, long expiresMs) {
    }

    private record PendingBreakCheck(FrozenTreasureTarget target, long verifyAtMs) {
    }

    private final FrozenTreasureMacroFeature owner;
    private final ConcurrentHashMap<BlockPos, CooldownEntry> blockCooldowns = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<BlockPos, Long> standSpotCooldowns = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Integer, Integer> entityFailureCounts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Integer, Long> blacklistedEntities = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Integer, PendingBreakCheck> pendingBreakChecks = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<BlockPos, Long> caveAnchorSpots = new ConcurrentHashMap<>();

    private volatile List<FrozenTreasureTarget> cachedTargets = Collections.emptyList();
    private volatile long lastScanMs = 0L;
    private volatile MacroState state = MacroState.IDLE;
    private volatile FrozenTreasureTarget activeTarget = null;
    private volatile BlockPos activeBlockToMine = null;
    private volatile BlockPos activeStandPos = null;
    private volatile BlockPos roamingStandPos = null;
    private volatile long lastActivityMs = 0L;
    private volatile long stateEnteredMs = 0L;
    private volatile int recoveryTicksRemaining = 0;
    private volatile int tickCounter = 0;
    private volatile boolean pathingArrived = false;
    private volatile boolean pathingFailed = false;
    private volatile boolean miningSucceeded = false;
    private volatile boolean miningFailed = false;
    private volatile long lastAbilityClickMs = 0L;
    private volatile long nextRogueSwordCastMs = 0L;
    private volatile int rogueSwordReturnSlot = -1;
    private volatile int rogueSwordSwapTicks = 0;
    private volatile Vec3 lastPathProgressPos = null;
    private volatile long lastPathProgressMs = 0L;
    private volatile long lastPathApproachMs = 0L;
    private volatile double bestPathDistToStand = Double.MAX_VALUE;
    private volatile long lastMiningActivityMs = 0L;
    private volatile boolean retriedMiningAim = false;
    private volatile boolean lastScanNoReachable = false;
    private volatile BlockState activeBlockInitialState = null;
    private volatile int sameBlockRebreakCount = 0;
    private volatile long miningSessionStartedMs = 0L;
    private volatile long lastTreasureFoundMs = 0L;
    private volatile FrozenTreasureTarget rebreakWaitTarget = null;
    private volatile int rebreakWaitTicks = 0;

    FrozenTreasureStateRunner(FrozenTreasureMacroFeature owner) {
        this.owner = owner;
    }

    void onEnable() {
        this.blockCooldowns.clear();
        this.standSpotCooldowns.clear();
        this.entityFailureCounts.clear();
        this.blacklistedEntities.clear();
        this.pendingBreakChecks.clear();
        this.caveAnchorSpots.clear();
        this.roamingStandPos = null;
        this.lastScanNoReachable = false;
        this.rebreakWaitTarget = null;
        this.rebreakWaitTicks = 0;
        this.sameBlockRebreakCount = 0;
        this.activeBlockInitialState = null;
        this.cachedTargets = Collections.emptyList();
        this.lastScanMs = 0L;
        this.clearActiveTargetAndControls();
        this.tickCounter = 0;
        this.nextRogueSwordCastMs = 0L;
        this.rogueSwordReturnSlot = -1;
        this.rogueSwordSwapTicks = 0;
        long now = System.currentTimeMillis();
        this.lastActivityMs = now;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            this.recordCaveAnchor(player.blockPosition(), now);
        }
        this.transitionState(MacroState.SCANNING);
    }

    void onDisable() {
        this.pendingBreakChecks.clear();
        this.roamingStandPos = null;
        this.lastScanNoReachable = false;
        this.rebreakWaitTarget = null;
        this.rebreakWaitTicks = 0;
        this.clearActiveTargetAndControls();
        this.rogueSwordReturnSlot = -1;
        this.rogueSwordSwapTicks = 0;
        this.transitionState(MacroState.IDLE);
    }

    void onTreasureFoundChat(String dropName) {
        this.lastTreasureFoundMs = System.currentTimeMillis();
    }

    void onMountJerryCrack() {
        this.blockCooldowns.clear();
        this.standSpotCooldowns.clear();
        this.entityFailureCounts.clear();
        this.blacklistedEntities.clear();
        this.pendingBreakChecks.clear();
        this.lastScanNoReachable = false;
        this.lastScanMs = 0L;
        if (this.state == MacroState.COOLDOWN_RECOVERY) {
            this.recoveryTicksRemaining = 0;
            this.transitionState(MacroState.SCANNING);
        }
    }

    void onWorldChange() {
        this.blockCooldowns.clear();
        this.standSpotCooldowns.clear();
        this.entityFailureCounts.clear();
        this.blacklistedEntities.clear();
        this.pendingBreakChecks.clear();
        this.caveAnchorSpots.clear();
        this.roamingStandPos = null;
        this.lastScanNoReachable = false;
        this.rebreakWaitTarget = null;
        this.rebreakWaitTicks = 0;
        this.sameBlockRebreakCount = 0;
        this.activeBlockInitialState = null;
        this.cachedTargets = Collections.emptyList();
        this.lastScanMs = 0L;
        this.clearActiveTargetAndControls();
        this.nextRogueSwordCastMs = 0L;
        this.rogueSwordReturnSlot = -1;
        this.rogueSwordSwapTicks = 0;
        if (this.state != MacroState.IDLE) {
            this.transitionState(MacroState.SCANNING);
        }
    }

    MacroState getActiveState() {
        return this.state;
    }

    FrozenTreasureTarget getActiveTarget() {
        return this.activeTarget;
    }

    BlockPos getActiveBlockToMine() {
        return this.activeBlockToMine;
    }

    List<FrozenTreasureTarget> getCachedTargets() {
        return this.cachedTargets;
    }

    long getLastScanMs() {
        return this.lastScanMs;
    }

    int getAllowedTargetCount() {
        long now = System.currentTimeMillis();
        int count = 0;
        for (FrozenTreasureTarget target : this.cachedTargets) {
            if (this.owner.isTreasureAllowed(target) && !this.isEntityBlacklisted(target.entityId(), now)) {
                count++;
            }
        }
        return count;
    }

    String getHudStatusText() {
        FrozenTreasureTarget target = this.activeTarget;
        double liveDist = target != null ? this.resolveLiveTargetDistance(target) : 0.0;
        return switch (this.state) {
            case MINING -> target != null
                ? String.format(Locale.ROOT, "Mining %s (%.1fm)", target.itemHint(), liveDist)
                : "Mining Frozen Treasure";
            case AIMING -> target != null
                ? String.format(Locale.ROOT, "Aiming at %s (%.1fm)", target.itemHint(), liveDist)
                : "Aiming at treasure";
            case PATHFINDING -> {
                if (this.roamingStandPos != null && target == null) {
                    yield "Patrolling Glacial Cave...";
                }
                yield target != null
                    ? String.format(Locale.ROOT, "Walking to treasure (%.1fm)", liveDist)
                    : "Pathfinding to treasure";
            }
            case COOLDOWN_RECOVERY -> "Acquiring next treasure";
            case SCANNING -> {
                if (this.cachedTargets.isEmpty()) {
                    yield "Scanning Glacial Cave...";
                }
                if (this.getAllowedTargetCount() <= 0) {
                    yield "Waiting for selected treasures...";
                }
                yield this.lastScanNoReachable
                    ? "Waiting for reachable treasures..."
                    : "Selecting next treasure";
            }
            default -> "Idle";
        };
    }

    private double resolveLiveTargetDistance(FrozenTreasureTarget target) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return target.getDistance();
        }
        return player.getEyePosition().distanceTo(Vec3.atCenterOf(target.blockPos()));
    }

    void onClientTick() {
        if (this.state == MacroState.IDLE) {
            return;
        }
        Minecraft mc = MinecraftAccessor.getInstance();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ClientLevel level = MinecraftAccessor.getLevel();
        if (mc == null || player == null || level == null) {
            this.clearActiveTargetAndControls();
            return;
        }
        if (mc.gui.screen() != null) {
            this.stopMiningController(true);
            return;
        }
        if (this.owner.isOnlyInGlacialCave() && !FrozenTreasureScanner.isInGlacialCave()) {
            this.clearActiveTargetAndControls();
            this.cachedTargets = Collections.emptyList();
            this.transitionState(MacroState.SCANNING);
            return;
        }

        this.tickCounter++;
        long now = System.currentTimeMillis();
        this.pruneExpiredCooldowns(now);
        this.processPendingBreakChecks(level, now);
        this.refreshTargetScanIfNeeded(now);
        this.tickRogueSwordBuff(player, now);

        if (this.owner.isAutoSelectPickaxe() && this.state != MacroState.PATHFINDING && this.rogueSwordReturnSlot < 0) {
            this.ensurePickaxeEquipped(player);
        }

        try {
            switch (this.state) {
                case SCANNING -> this.tickScanning(level, player, now);
                case PATHFINDING -> this.tickPathfinding(level, player, now);
                case MINING, AIMING -> this.tickMining(level, player, now);
                case COOLDOWN_RECOVERY -> this.tickRecovery(level, now);
                default -> {
                }
            }
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().warn("[FrozenTreasure] Recovering from state tick error", ex);
            this.clearActiveTargetAndControls();
            this.transitionState(MacroState.SCANNING);
        }
    }

    private void refreshTargetScanIfNeeded(long now) {
        if (this.state == MacroState.SCANNING || this.tickCounter % 4 == 0 || now - this.lastScanMs >= 250L) {
            this.cachedTargets = FrozenTreasureScanner.scan(this.owner.getSearchRadius());
            this.lastScanMs = now;
        }
    }

    private void tickScanning(ClientLevel level, LocalPlayer player, long now) {
        this.recordCaveAnchor(player.blockPosition(), now);
        double mineReach = this.owner.getMineReach();
        boolean breakBlocking = this.owner.isBreakBlockingIce();
        InReachSelection inReach = this.selectInReachTarget(level, player, mineReach, breakBlocking, now);
        if (inReach != null) {
            this.lastScanNoReachable = false;
            this.lastActivityMs = now;
            this.startMiningBlock(inReach.target(), inReach.blockToMine());
            return;
        }
        this.stopMiningController(true);
        if (!this.owner.isPathfindToTreasures()) {
            this.lastScanNoReachable = true;
            return;
        }

        PathSelection pathChoice = this.selectBestPathTarget(level, player, mineReach, breakBlocking, now, false);
        if (pathChoice == null
            && !this.cachedTargets.isEmpty()
            && (!this.blockCooldowns.isEmpty() || !this.standSpotCooldowns.isEmpty())) {
            // Never sit idle in Scanning for 10+ seconds when valid treasures exist only on cooldown.
            pathChoice = this.selectBestPathTarget(level, player, mineReach, breakBlocking, now, true);
            if (pathChoice != null) {
                this.blockCooldowns.remove(pathChoice.target().blockPos());
                this.standSpotCooldowns.remove(pathChoice.standPos());
            }
        }
        if (pathChoice != null) {
            this.lastScanNoReachable = false;
            this.lastActivityMs = now;
            this.roamingStandPos = null;
            this.activeTarget = pathChoice.target();
            this.activeBlockToMine = pathChoice.target().blockPos();
            this.activeStandPos = pathChoice.standPos();
            this.pathingArrived = false;
            this.pathingFailed = false;
            this.lastPathProgressPos = player.position();
            this.lastPathProgressMs = now;
            this.lastPathApproachMs = now;
            this.bestPathDistToStand = player.position().distanceTo(Vec3.atBottomCenterOf(pathChoice.standPos()));
            this.startPathfindingTo(pathChoice.standPos(), pathChoice.target().blockPos());
            this.transitionState(MacroState.PATHFINDING);
            return;
        }
        this.lastScanNoReachable = true;
        if (now - this.lastActivityMs >= IDLE_ROAM_DELAY_MS) {
            BlockPos roamPos = this.selectCavePatrolAnchor(player.position(), now);
            if (roamPos != null) {
                this.lastActivityMs = now;
                this.roamingStandPos = roamPos;
                this.activeTarget = null;
                this.activeBlockToMine = null;
                this.activeStandPos = roamPos;
                this.pathingArrived = false;
                this.pathingFailed = false;
                this.lastPathProgressPos = player.position();
                this.lastPathProgressMs = now;
                this.lastPathApproachMs = now;
                this.bestPathDistToStand = player.position().distanceTo(Vec3.atBottomCenterOf(roamPos));
                this.startPathfindingTo(roamPos, null);
                this.transitionState(MacroState.PATHFINDING);
            }
        }
    }

    private InReachSelection selectInReachTarget(
        ClientLevel level,
        LocalPlayer player,
        double mineReach,
        boolean breakBlocking,
        long now
    ) {
        Vec3 eyePos = player.getEyePosition();
        FrozenTreasureTarget bestTarget = null;
        BlockPos bestBlock = null;
        double bestScore = Double.MAX_VALUE;

        for (FrozenTreasureTarget candidate : this.cachedTargets) {
            if (!this.owner.isTreasureAllowed(candidate)
                || this.isEntityBlacklisted(candidate.entityId(), now)
                || this.isOnCooldown(candidate.blockPos(), now)
                || !FrozenTreasureScanner.isTargetStillValid(level, candidate)) {
                continue;
            }
            BlockPos blockToMine = this.resolveMineableBlockInReach(level, player, eyePos, candidate, mineReach, breakBlocking);
            if (blockToMine == null) {
                continue;
            }
            // If this treasure is blocked from our current angle but has a nearby exposed stand spot,
            // prefer walking around the corner rather than mining the blocking ice block in front.
            if (!blockToMine.equals(candidate.blockPos())) {
                BlockPos exposedStand = FrozenTreasureScanner.findStandPosition(level, player, candidate.blockPos(), mineReach, false);
                if (exposedStand != null
                    && player.position().distanceToSqr(Vec3.atBottomCenterOf(exposedStand))
                        <= EXPOSED_DETOUR_PREFER_DIST * EXPOSED_DETOUR_PREFER_DIST) {
                    continue;
                }
            }
            double tunnelPenalty = blockToMine.equals(candidate.blockPos()) ? 0.0 : 4.0;
            double score = eyePos.distanceToSqr(Vec3.atCenterOf(blockToMine)) + tunnelPenalty;
            if (score < bestScore) {
                bestScore = score;
                bestTarget = candidate;
                bestBlock = blockToMine;
            }
        }
        return bestTarget != null ? new InReachSelection(bestTarget, bestBlock) : null;
    }

    private PathSelection selectBestPathTarget(
        ClientLevel level,
        LocalPlayer player,
        double mineReach,
        boolean breakBlocking,
        long now,
        boolean ignoreCooldowns
    ) {
        Vec3 playerPos = player.position();
        FrozenTreasureTarget bestTarget = null;
        BlockPos bestStand = null;
        double bestScore = Double.MAX_VALUE;

        for (FrozenTreasureTarget candidate : this.cachedTargets) {
            if (!this.owner.isTreasureAllowed(candidate)
                || this.isEntityBlacklisted(candidate.entityId(), now)
                || !FrozenTreasureScanner.isTargetStillValid(level, candidate)) {
                continue;
            }
            if (!ignoreCooldowns && this.isOnCooldown(candidate.blockPos(), now)) {
                continue;
            }
            if (ignoreCooldowns) {
                CooldownEntry entry = this.blockCooldowns.get(candidate.blockPos());
                // Only recycle cooled-down targets after a real rest period, and never recycle repeated failures.
                if (entry != null && now - entry.startedMs() < COOLDOWN_MIN_REST_BEFORE_RECYCLE_MS) {
                    continue;
                }
                if (this.entityFailureCounts.getOrDefault(candidate.entityId(), 0) >= ENTITY_MAX_FAILURES) {
                    continue;
                }
            }
            Set<BlockPos> excludedStands = ignoreCooldowns ? null : this.standSpotCooldowns.keySet();
            BlockPos standPos = FrozenTreasureScanner.findStandPosition(
                level,
                player,
                candidate.blockPos(),
                mineReach,
                breakBlocking,
                excludedStands
            );
            if (standPos == null) {
                if (!ignoreCooldowns) {
                    this.putOnCooldown(candidate.blockPos(), COOLDOWN_NO_STAND_MS, now);
                }
                continue;
            }
            if (!ignoreCooldowns && this.isStandSpotOnCooldown(standPos, now)) {
                continue;
            }
            double dx = standPos.getX() + 0.5 - playerPos.x;
            double dz = standPos.getZ() + 0.5 - playerPos.z;
            double dy = Math.abs(standPos.getY() - playerPos.y);
            double buriedPenalty = candidate.exposed() ? 0.0 : 3.0;
            double score = Math.hypot(dx, dz) + dy * 2.5 + buriedPenalty;
            if (score < bestScore) {
                bestScore = score;
                bestTarget = candidate;
                bestStand = standPos;
            }
        }
        return bestTarget != null ? new PathSelection(bestTarget, bestStand) : null;
    }

    private void tickPathfinding(ClientLevel level, LocalPlayer player, long now) {
        if (this.roamingStandPos != null && this.activeTarget == null) {
            this.tickCavePatrol(level, player, now);
            return;
        }
        FrozenTreasureTarget target = this.activeTarget;
        if (target == null
            || !this.owner.isTreasureAllowed(target)
            || this.isEntityBlacklisted(target.entityId(), now)
            || !FrozenTreasureScanner.isTargetStillValid(level, target)) {
            this.stopPathfinding();
            this.resetActiveSelection();
            this.transitionState(MacroState.SCANNING);
            return;
        }

        double mineReach = this.owner.getMineReach();
        boolean breakBlocking = this.owner.isBreakBlockingIce();
        Vec3 eyePos = player.getEyePosition();

        // Only interrupt pathfinding early if the actual treasure block itself is directly exposed in reach.
        // Never abort walking to an exposed stand spot just to mine a blocking block passed along the way.
        BlockPos directMineable = this.resolveMineableBlockInReach(level, player, eyePos, target, mineReach - 0.1, false);
        if (directMineable != null) {
            this.stopPathfinding();
            this.startMiningBlock(target, directMineable);
            return;
        }
        if (this.pathingArrived) {
            this.handlePathArrived(level, player, eyePos, target, mineReach, breakBlocking, now);
            return;
        }
        this.updatePathProgress(player, now);
        if (this.hasPathfindingStalledOrTimedOut(now)) {
            this.abortUnreachablePathTarget(target, now);
        }
    }

    private void tickCavePatrol(ClientLevel level, LocalPlayer player, long now) {
        double mineReach = this.owner.getMineReach();
        boolean breakBlocking = this.owner.isBreakBlockingIce();
        if (this.tickCounter % 4 == 0) {
            InReachSelection inReach = this.selectInReachTarget(level, player, mineReach, breakBlocking, now);
            if (inReach != null) {
                this.stopPathfinding();
                this.roamingStandPos = null;
                this.activeStandPos = null;
                this.lastActivityMs = now;
                this.startMiningBlock(inReach.target(), inReach.blockToMine());
                return;
            }
            PathSelection found = this.selectBestPathTarget(level, player, mineReach, breakBlocking, now, false);
            if (found != null) {
                this.stopPathfinding();
                this.roamingStandPos = null;
                this.resetActiveSelection();
                this.lastActivityMs = now;
                this.transitionState(MacroState.SCANNING);
                this.tickScanning(level, player, now);
                return;
            }
        }
        if (this.pathingArrived) {
            BlockPos reached = this.roamingStandPos;
            this.stopPathfinding();
            if (reached != null) {
                this.caveAnchorSpots.put(reached, now);
            }
            this.roamingStandPos = null;
            this.resetActiveSelection();
            this.lastActivityMs = now;
            this.transitionState(MacroState.SCANNING);
            return;
        }
        this.updatePathProgress(player, now);
        if (this.hasPathfindingStalledOrTimedOut(now)) {
            BlockPos failedAnchor = this.roamingStandPos;
            this.stopPathfinding();
            if (failedAnchor != null) {
                this.standSpotCooldowns.put(failedAnchor.immutable(), now + COOLDOWN_ON_UNREACHABLE_MS * 2L);
                this.caveAnchorSpots.put(failedAnchor, now);
            }
            this.roamingStandPos = null;
            this.resetActiveSelection();
            this.lastActivityMs = now;
            this.transitionState(MacroState.SCANNING);
        }
    }

    private void recordCaveAnchor(BlockPos feetPos, long now) {
        if (feetPos == null) {
            return;
        }
        BlockPos immutable = feetPos.immutable();
        for (BlockPos existing : this.caveAnchorSpots.keySet()) {
            if (existing.distSqr(immutable) < CAVE_ANCHOR_MIN_SPACING_SQ) {
                this.caveAnchorSpots.put(existing, now);
                return;
            }
        }
        if (this.caveAnchorSpots.size() >= MAX_CAVE_ANCHORS) {
            BlockPos oldest = null;
            long oldestMs = Long.MAX_VALUE;
            for (Map.Entry<BlockPos, Long> entry : this.caveAnchorSpots.entrySet()) {
                if (entry.getValue() < oldestMs) {
                    oldestMs = entry.getValue();
                    oldest = entry.getKey();
                }
            }
            if (oldest != null) {
                this.caveAnchorSpots.remove(oldest);
            }
        }
        this.caveAnchorSpots.put(immutable, now);
    }

    private BlockPos selectCavePatrolAnchor(Vec3 playerPos, long now) {
        BlockPos best = null;
        long oldestVisit = Long.MAX_VALUE;
        for (Map.Entry<BlockPos, Long> entry : this.caveAnchorSpots.entrySet()) {
            BlockPos pos = entry.getKey();
            if (this.isStandSpotOnCooldown(pos, now)) {
                continue;
            }
            double distSq = playerPos.distanceToSqr(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            if (distSq < CAVE_ROAM_MIN_DIST_SQ) {
                continue;
            }
            if (entry.getValue() < oldestVisit) {
                oldestVisit = entry.getValue();
                best = pos;
            }
        }
        return best;
    }

    private void updatePathProgress(LocalPlayer player, long now) {
        Vec3 currentPos = player.position();
        Vec3 anchor = this.lastPathProgressPos;
        if (anchor == null || currentPos.distanceToSqr(anchor) >= PATH_PROGRESS_MIN_DIST_SQ) {
            this.lastPathProgressPos = currentPos;
            this.lastPathProgressMs = now;
        }
        BlockPos stand = this.activeStandPos;
        if (stand != null) {
            double distToStand = currentPos.distanceTo(Vec3.atBottomCenterOf(stand));
            if (distToStand + PATH_PROGRESS_APPROACH_DELTA < this.bestPathDistToStand) {
                this.bestPathDistToStand = distToStand;
                this.lastPathApproachMs = now;
            }
        }
    }

    private void handlePathArrived(
        ClientLevel level,
        LocalPlayer player,
        Vec3 eyePos,
        FrozenTreasureTarget target,
        double mineReach,
        boolean breakBlocking,
        long now
    ) {
        this.stopPathfinding();
        if (!FrozenTreasureScanner.isTargetStillValid(level, target)) {
            this.resetActiveSelection();
            this.transitionState(MacroState.SCANNING);
            this.lastScanMs = 0L;
            this.refreshTargetScanIfNeeded(now);
            this.tickScanning(level, player, now);
            return;
        }
        BlockPos refreshedBlock = this.resolveMineableBlockInReach(level, player, eyePos, target, mineReach, breakBlocking);
        if (refreshedBlock == null) {
            double arrivalGraceReach = Math.min(4.4, mineReach + 0.15);
            refreshedBlock = this.resolveMineableBlockInReach(level, player, eyePos, target, arrivalGraceReach, breakBlocking);
        }
        if (refreshedBlock != null) {
            this.startMiningBlock(target, refreshedBlock);
            return;
        }
        this.abortUnreachablePathTarget(target, now);
    }

    private boolean hasPathfindingStalledOrTimedOut(long now) {
        long elapsed = now - this.stateEnteredMs;
        if (this.pathingFailed || elapsed > this.owner.getWalkTimeoutMs()) {
            return true;
        }
        if (this.lastPathProgressMs > 0L && now - this.lastPathProgressMs >= PATH_STALL_TIMEOUT_MS) {
            return true;
        }
        if (this.lastPathApproachMs > 0L && now - this.lastPathApproachMs >= PATH_NO_APPROACH_TIMEOUT_MS) {
            return true;
        }
        boolean engineIdle = !PathfindingEngine.INSTANCE.hasPathfindingEngine()
            && !PathfindingEngine.INSTANCE.shouldPathfindingEngineDirect()
            && !PathfindingEngine.INSTANCE.shouldPathfindingEngineFast();
        return elapsed > 1_250L && engineIdle;
    }

    private void abortUnreachablePathTarget(FrozenTreasureTarget target, long now) {
        this.stopPathfinding();
        this.recordEntityFailure(MinecraftAccessor.getLevel(), target, "path_unreachable", COOLDOWN_ON_UNREACHABLE_MS, now);
        if (this.activeStandPos != null) {
            this.standSpotCooldowns.put(this.activeStandPos.immutable(), now + COOLDOWN_ON_UNREACHABLE_MS);
        }
        this.resetActiveSelection();
        this.transitionState(MacroState.SCANNING);
    }

    private void startMiningBlock(FrozenTreasureTarget target, BlockPos blockToMine) {
        this.startMiningBlock(target, blockToMine, false);
    }

    private void startMiningBlock(FrozenTreasureTarget target, BlockPos blockToMine, boolean keepMultiHitProgress) {
        ClientLevel level = MinecraftAccessor.getLevel();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (level != null && !FrozenTreasureScanner.isTargetStillValid(level, target)) {
            this.stopMiningController(true);
            this.resetActiveSelection();
            this.transitionState(MacroState.SCANNING);
            return;
        }
        long now = System.currentTimeMillis();
        this.activeTarget = target;
        this.activeBlockToMine = blockToMine.immutable();
        this.activeStandPos = null;
        this.rebreakWaitTarget = null;
        this.rebreakWaitTicks = 0;
        this.miningSucceeded = false;
        this.miningFailed = false;
        this.lastMiningActivityMs = now;
        this.retriedMiningAim = false;
        this.activeBlockInitialState = level != null ? level.getBlockState(this.activeBlockToMine) : null;
        if (!keepMultiHitProgress) {
            this.sameBlockRebreakCount = 0;
            this.miningSessionStartedMs = now;
        }

        double reach = this.owner.getMineReach();
        double speedMod = Math.clamp(this.owner.getRotationSpeedMultiplier(), 0.3, 2.5);
        Vec3 facePoint = (level != null && player != null)
            ? FrozenTreasureScanner.findBestVisibleFacePoint(level, player, player.getEyePosition(), this.activeBlockToMine, reach)
            : null;
        double effectiveInset = isEdgeSliverPoint(this.activeBlockToMine, facePoint)
            ? MINING_SLIVER_FACE_INSET
            : MINING_FACE_INSET;
        BlockMiningController.MiningSettings settings = new BlockMiningController.MiningSettings(
            false,
            reach,
            false,
            false,
            false,
            10.0F,
            false,
            false,
            speedMod,
            () -> this.miningSucceeded = true,
            () -> this.miningFailed = true,
            false,
            facePoint,
            effectiveInset
        );
        BlockMiningController.INSTANCE.executeNativeBlockPos(this.activeBlockToMine, settings);
        this.transitionState(MacroState.MINING);
    }

    private static boolean isEdgeSliverPoint(BlockPos pos, Vec3 point) {
        if (pos == null || point == null) {
            return false;
        }
        double lx = point.x - pos.getX();
        double ly = point.y - pos.getY();
        double lz = point.z - pos.getZ();
        int nearEdgeAxes = 0;
        if (lx > 0.05 && lx < 0.95 && (lx < 0.22 || lx > 0.78)) {
            nearEdgeAxes++;
        }
        if (ly > 0.05 && ly < 0.95 && (ly < 0.22 || ly > 0.78)) {
            nearEdgeAxes++;
        }
        if (lz > 0.05 && lz < 0.95 && (lz < 0.22 || lz > 0.78)) {
            nearEdgeAxes++;
        }
        return nearEdgeAxes > 0;
    }

    private static boolean isMultiHitTreasure(FrozenTreasureTarget target) {
        if (target == null) {
            return false;
        }
        int idx = FrozenTreasureScanner.classifyTreasureFilterIndex(target.itemHint());
        return idx == 7 || idx == 8 || idx == 9;
    }

    private void tickMining(ClientLevel level, LocalPlayer player, long now) {
        FrozenTreasureTarget target = this.activeTarget;
        BlockPos mineBlock = this.activeBlockToMine;
        if (target == null || mineBlock == null) {
            this.stopMiningController(true);
            this.transitionState(MacroState.SCANNING);
            return;
        }
        if (!this.owner.isTreasureAllowed(target) || this.isEntityBlacklisted(target.entityId(), now)) {
            this.finishMinedOrTimedOutTarget(target.blockPos(), COOLDOWN_AFTER_MINE_MS, now);
            return;
        }
        boolean foundViaChat = this.lastTreasureFoundMs >= this.miningSessionStartedMs;
        if (foundViaChat && mineBlock.equals(target.blockPos()) && !FrozenTreasureScanner.isStandStillAlive(level, target.entityId())) {
            this.entityFailureCounts.remove(target.entityId());
            this.finishTargetImmediately(level, player, target.blockPos(), COOLDOWN_AFTER_MINE_MS, now);
            return;
        }
        if (!FrozenTreasureScanner.isTargetStillValid(level, target)) {
            if (!foundViaChat
                && isMultiHitTreasure(target)
                && mineBlock.equals(target.blockPos())
                && FrozenTreasureScanner.isStandStillAlive(level, target.entityId())
                && this.sameBlockRebreakCount < MULTI_HIT_MAX_REBREAKS) {
                // Multi-hit Glacial Fragment: wait briefly for Hypixel to replace the ice block for the next hit.
                this.stopMiningController(true);
                this.rebreakWaitTarget = target;
                this.rebreakWaitTicks = MULTI_HIT_WAIT_TICKS;
                this.recoveryTicksRemaining = MULTI_HIT_WAIT_TICKS;
                this.transitionState(MacroState.COOLDOWN_RECOVERY);
                return;
            }
            if (!foundViaChat && FrozenTreasureScanner.isStandStillAlive(level, target.entityId())) {
                // Verify asynchronously in the background while immediately moving on to the next treasure.
                this.pendingBreakChecks.put(target.entityId(), new PendingBreakCheck(target, now + POST_BREAK_VERIFY_DELAY_MS));
            } else {
                this.entityFailureCounts.remove(target.entityId());
            }
            this.finishTargetImmediately(level, player, target.blockPos(), COOLDOWN_AFTER_MINE_MS, now);
            return;
        }
        BlockState currentMineState = level.getBlockState(mineBlock);
        boolean iceStageChanged = this.activeBlockInitialState != null && !currentMineState.equals(this.activeBlockInitialState);
        if (this.miningSucceeded || !FrozenTreasureScanner.isTreasureIce(currentMineState) || iceStageChanged) {
            if (mineBlock.equals(target.blockPos())) {
                if (foundViaChat) {
                    this.entityFailureCounts.remove(target.entityId());
                    this.finishTargetImmediately(level, player, target.blockPos(), COOLDOWN_AFTER_MINE_MS, now);
                    return;
                }
                if (FrozenTreasureScanner.isTreasureIce(currentMineState)) {
                    int maxRebreaks = isMultiHitTreasure(target) ? MULTI_HIT_MAX_REBREAKS : STANDARD_MAX_REBREAKS;
                    if (iceStageChanged || this.sameBlockRebreakCount < maxRebreaks) {
                        // Glacial Fragments and multi-layer ice downgrade/reset multiple times until FROZEN TREASURE! triggers.
                        this.sameBlockRebreakCount++;
                        this.stopMiningController(false);
                        this.startMiningBlock(target, mineBlock, true);
                        return;
                    }
                    this.recordEntityFailure(level, target, "mine_block_persisted", COOLDOWN_ON_WRONG_BLOCK_MS, now);
                    this.finishMinedOrTimedOutTarget(target.blockPos(), COOLDOWN_ON_WRONG_BLOCK_MS, now);
                    return;
                }
                if (isMultiHitTreasure(target)
                    && FrozenTreasureScanner.isStandStillAlive(level, target.entityId())
                    && this.sameBlockRebreakCount < MULTI_HIT_MAX_REBREAKS) {
                    this.stopMiningController(true);
                    this.rebreakWaitTarget = target;
                    this.rebreakWaitTicks = MULTI_HIT_WAIT_TICKS;
                    this.recoveryTicksRemaining = MULTI_HIT_WAIT_TICKS;
                    this.transitionState(MacroState.COOLDOWN_RECOVERY);
                    return;
                }
                this.pendingBreakChecks.put(target.entityId(), new PendingBreakCheck(target, now + POST_BREAK_VERIFY_DELAY_MS));
                this.finishTargetImmediately(level, player, target.blockPos(), COOLDOWN_AFTER_MINE_MS, now);
                return;
            }
            this.handleBrokenBlockingLayer(level, player, target);
            return;
        }
        if (this.miningFailed) {
            this.recordEntityFailure(level, target, "mine_failed", COOLDOWN_ON_SKIP_MS, now);
            this.finishMinedOrTimedOutTarget(target.blockPos(), COOLDOWN_ON_SKIP_MS, now);
            return;
        }

        double maxReach = this.owner.getMineReach() + 0.25;
        if (FrozenTreasureScanner.distanceSqToBlockBounds(player.getEyePosition(), mineBlock) > maxReach * maxReach) {
            this.stopMiningController(true);
            this.resetActiveSelection();
            this.transitionState(MacroState.SCANNING);
            return;
        }
        if (now - this.stateEnteredMs > this.owner.getMineTimeoutMs()) {
            this.recordEntityFailure(level, target, "mine_timeout", COOLDOWN_ON_SKIP_MS, now);
            this.finishMinedOrTimedOutTarget(target.blockPos(), COOLDOWN_ON_SKIP_MS, now);
            return;
        }

        if (!BlockMiningController.INSTANCE.isRunning()) {
            this.startMiningBlock(target, mineBlock);
            return;
        }

        Minecraft mc = MinecraftAccessor.getInstance();
        boolean activelyDestroying = BlockMiningController.tickCounter > 0
            || (mc != null && mc.gameMode != null && mc.gameMode.isDestroying());
        if (activelyDestroying) {
            this.lastMiningActivityMs = now;
        } else if (this.handleMiningNoSwingStall(mc, level, player, target, mineBlock, now)) {
            return;
        }

        this.triggerPickaxeAbilityIfReady(now);
    }

    private boolean handleMiningNoSwingStall(
        Minecraft mc,
        ClientLevel level,
        LocalPlayer player,
        FrozenTreasureTarget target,
        BlockPos mineBlock,
        long now
    ) {
        long idleMs = now - this.lastMiningActivityMs;
        if (idleMs < MINING_NO_SWING_RECOVER_MS) {
            return false;
        }
        if (idleMs >= MINING_NO_SWING_ABORT_MS) {
            this.recordEntityFailure(level, target, "no_swing_abort", COOLDOWN_ON_SKIP_MS, now);
            this.finishMinedOrTimedOutTarget(target.blockPos(), COOLDOWN_ON_SKIP_MS, now);
            return true;
        }
        if (this.retriedMiningAim) {
            return false;
        }
        this.retriedMiningAim = true;
        if (mc != null
            && this.owner.isBreakBlockingIce()
            && mc.hitResult instanceof BlockHitResult hit
            && hit.getType() == HitResult.Type.BLOCK
            && !mineBlock.equals(hit.getBlockPos())
            && hit.getBlockPos().distSqr(target.blockPos()) <= 4.0
            && FrozenTreasureScanner.isTreasureIce(level.getBlockState(hit.getBlockPos()))
            && FrozenTreasureScanner.hasVisiblePointInReach(
                level,
                player,
                player.getEyePosition(),
                hit.getBlockPos(),
                this.owner.getMineReach()
            )) {
            this.stopMiningController(true);
            this.startMiningBlock(target, hit.getBlockPos());
            return true;
        }
        BlockMiningController.vec = null;
        BlockMiningController.enabledPrimary = false;
        if (mc != null) {
            InputController.INSTANCE.resetKey(mc.options.keyAttack);
        }
        return false;
    }

    private void finishTargetImmediately(
        ClientLevel level,
        LocalPlayer player,
        BlockPos targetPos,
        long cooldownMs,
        long now
    ) {
        this.stopMiningController(true);
        this.putOnCooldown(targetPos, cooldownMs, now);
        this.resetActiveSelection();
        this.transitionState(MacroState.SCANNING);
        this.lastScanMs = 0L;
        this.refreshTargetScanIfNeeded(now);
        this.tickScanning(level, player, now);
    }

    private void finishMinedOrTimedOutTarget(BlockPos targetPos, long cooldownMs, long now) {
        this.stopMiningController(true);
        this.putOnCooldown(targetPos, cooldownMs, now);
        this.resetActiveSelection();
        this.recoveryTicksRemaining = 1;
        this.transitionState(MacroState.COOLDOWN_RECOVERY);
    }

    private void processPendingBreakChecks(ClientLevel level, long now) {
        if (this.pendingBreakChecks.isEmpty()) {
            return;
        }
        this.pendingBreakChecks.entrySet().removeIf(entry -> {
            PendingBreakCheck check = entry.getValue();
            if (now < check.verifyAtMs()) {
                return false;
            }
            if (FrozenTreasureScanner.isStandStillAlive(level, check.target().entityId())) {
                this.recordEntityFailure(
                    level,
                    check.target(),
                    "stand_survived_block_break",
                    COOLDOWN_ON_WRONG_BLOCK_MS,
                    now
                );
            } else {
                this.entityFailureCounts.remove(check.target().entityId());
            }
            return true;
        });
    }

    private void handleBrokenBlockingLayer(
        ClientLevel level,
        LocalPlayer player,
        FrozenTreasureTarget target
    ) {
        this.stopMiningController(true);
        BlockPos nextBlock = this.resolveMineableBlockInReach(
            level,
            player,
            player.getEyePosition(),
            target,
            this.owner.getMineReach(),
            this.owner.isBreakBlockingIce()
        );
        if (nextBlock != null) {
            this.startMiningBlock(target, nextBlock);
            return;
        }
        this.resetActiveSelection();
        this.transitionState(MacroState.SCANNING);
    }

    private void triggerPickaxeAbilityIfReady(long now) {
        if (!this.owner.isUsePickaxeAbility() || BlockMiningController.tickCounter < 3) {
            return;
        }
        if (now - this.lastAbilityClickMs < PICKAXE_ABILITY_THROTTLE_MS) {
            return;
        }
        if (!PickaxeAbilityManager.INSTANCE.isStateSecondary()
            && PickaxeAbilityManager.invokeWithDefaults(PickaxeAbilityManager.INSTANCE, 0, 0.9, 4.5, null, 31, null)) {
            this.lastAbilityClickMs = now;
            InputController.INSTANCE.rightClick();
        }
    }

    private void tickRecovery(ClientLevel level, long now) {
        FrozenTreasureTarget waitTarget = this.rebreakWaitTarget;
        if (waitTarget != null) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (this.lastTreasureFoundMs >= this.miningSessionStartedMs
                || !FrozenTreasureScanner.isStandStillAlive(level, waitTarget.entityId())) {
                this.rebreakWaitTarget = null;
                this.rebreakWaitTicks = 0;
                this.entityFailureCounts.remove(waitTarget.entityId());
                if (player != null) {
                    this.finishTargetImmediately(level, player, waitTarget.blockPos(), COOLDOWN_AFTER_MINE_MS, now);
                } else {
                    this.resetActiveSelection();
                    this.transitionState(MacroState.SCANNING);
                }
                return;
            }
            if (FrozenTreasureScanner.isTargetStillValid(level, waitTarget)) {
                this.rebreakWaitTarget = null;
                this.rebreakWaitTicks = 0;
                this.sameBlockRebreakCount++;
                this.startMiningBlock(waitTarget, waitTarget.blockPos(), true);
                return;
            }
            if (this.rebreakWaitTicks > 0) {
                this.rebreakWaitTicks--;
                return;
            }
            this.rebreakWaitTarget = null;
            this.pendingBreakChecks.put(waitTarget.entityId(), new PendingBreakCheck(waitTarget, now + POST_BREAK_VERIFY_DELAY_MS));
            if (player != null) {
                this.finishTargetImmediately(level, player, waitTarget.blockPos(), COOLDOWN_AFTER_MINE_MS, now);
            } else {
                this.resetActiveSelection();
                this.transitionState(MacroState.SCANNING);
            }
            return;
        }
        if (this.recoveryTicksRemaining > 0) {
            this.recoveryTicksRemaining--;
            if (now - this.stateEnteredMs < RECOVERY_WATCHDOG_MS) {
                return;
            }
        }
        this.transitionState(MacroState.SCANNING);
    }

    private BlockPos resolveMineableBlockInReach(
        ClientLevel level,
        LocalPlayer player,
        Vec3 eyePos,
        FrozenTreasureTarget target,
        double mineReach,
        boolean breakBlockingIce
    ) {
        double reachSq = mineReach * mineReach;
        if (FrozenTreasureScanner.distanceSqToBlockBounds(eyePos, target.blockPos()) > reachSq) {
            return null;
        }
        OcclusionResult occ = FrozenTreasureScanner.inspectOcclusion(level, player, eyePos, target.blockPos());
        if (occ.exposed()) {
            return FrozenTreasureScanner.hasVisiblePointInReach(level, player, eyePos, target.blockPos(), mineReach)
                ? target.blockPos()
                : null;
        }
        if (!breakBlockingIce || occ.firstBlockingIce() == null || occ.blockingLayers() > 2) {
            return null;
        }
        BlockPos blocking = occ.firstBlockingIce();
        if (!FrozenTreasureScanner.isTreasureIce(level.getBlockState(blocking))
            || blocking.distSqr(target.blockPos()) > 4.0) {
            return null;
        }
        return FrozenTreasureScanner.hasVisiblePointInReach(level, player, eyePos, blocking, mineReach)
            ? blocking
            : null;
    }

    private void startPathfindingTo(BlockPos standPos, BlockPos treasurePos) {
        this.stopMiningController(true);
        this.stopPathfinding();
        try {
            Vec3 targetCenter = treasurePos != null ? WorldUtils.centerOf(treasurePos) : null;
            Runnable onArrive = () -> this.pathingArrived = true;
            Function1 onFail = reason -> {
                this.pathingFailed = true;
                return Unit.INSTANCE;
            };
            PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
                onArrive,
                onFail,
                treasurePos != null ? PATH_ARRIVAL_THRESHOLD : 1.0,
                targetCenter
            );
            PathfindingEngine.INSTANCE.handlePathOptions(
                SpatialTargetFactory.fromBlockPos(standPos),
                this.owner.getTravelConfig(),
                settings
            );
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to start Frozen Treasure pathfinding", ex);
            this.pathingFailed = true;
        }
    }

    private void stopPathfinding() {
        try {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to stop Frozen Treasure pathfinding", ex);
        }
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
    }

    private void stopMiningController(boolean releaseInputs) {
        try {
            if (releaseInputs) {
                BlockMiningController.INSTANCE.updateState();
                BlockMiningController.INSTANCE.stopIfRunning();
                BlockMiningController.INSTANCE.applyEnabled(true);
                Minecraft mc = MinecraftAccessor.getInstance();
                if (mc != null) {
                    InputController.INSTANCE.resetKey(mc.options.keyAttack);
                }
                MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
            } else {
                BlockMiningController.INSTANCE.stopIfRunning();
            }
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to stop BlockMiningController for Frozen Treasure", ex);
        }
    }

    void clearActiveTargetAndControls() {
        this.stopMiningController(true);
        this.stopPathfinding();
        try {
            RotationController.INSTANCE.stopIfRunning();
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to stop RotationController for Frozen Treasure", ex);
        }
        InputController.INSTANCE.releaseAllInputs();
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
        this.resetActiveSelection();
        this.roamingStandPos = null;
        this.rebreakWaitTarget = null;
        this.rebreakWaitTicks = 0;
        this.recoveryTicksRemaining = 0;
        this.pathingArrived = false;
        this.pathingFailed = false;
        this.miningSucceeded = false;
        this.miningFailed = false;
        this.rogueSwordReturnSlot = -1;
        this.rogueSwordSwapTicks = 0;
        if (this.state != MacroState.IDLE) {
            this.transitionState(MacroState.SCANNING);
        }
    }

    private void resetActiveSelection() {
        this.activeTarget = null;
        this.activeBlockToMine = null;
        this.activeStandPos = null;
    }

    private void transitionState(MacroState nextState) {
        this.state = nextState;
        this.stateEnteredMs = System.currentTimeMillis();
    }

    private boolean isOnCooldown(BlockPos pos, long now) {
        CooldownEntry entry = this.blockCooldowns.get(pos);
        return entry != null && entry.expiresMs() > now;
    }

    private void putOnCooldown(BlockPos pos, long durationMs, long now) {
        if (pos != null) {
            this.blockCooldowns.put(pos.immutable(), new CooldownEntry(now, now + durationMs));
        }
    }

    private boolean isEntityBlacklisted(int entityId, long now) {
        Long expiresAt = this.blacklistedEntities.get(entityId);
        return expiresAt != null && expiresAt > now;
    }

    private void recordEntityFailure(
        ClientLevel level,
        FrozenTreasureTarget target,
        String reason,
        long blockCooldownMs,
        long now
    ) {
        if (target == null) {
            return;
        }
        this.putOnCooldown(target.blockPos(), blockCooldownMs, now);
        int strikes = this.entityFailureCounts.merge(target.entityId(), 1, Integer::sum);
        if (strikes >= ENTITY_MAX_FAILURES) {
            this.blacklistedEntities.put(target.entityId(), now + ENTITY_BLACKLIST_MS);
        }
        NebulaClient.INSTANCE.getLOGGER().info(
            "[FrozenTreasure] Target failure ({}, strike {}/{}): {}",
            reason,
            strikes,
            ENTITY_MAX_FAILURES,
            FrozenTreasureScanner.describeTargetEntity(level, target)
        );
    }

    private boolean isStandSpotOnCooldown(BlockPos pos, long now) {
        Long expiresAt = this.standSpotCooldowns.get(pos);
        return expiresAt != null && expiresAt > now;
    }

    private void pruneExpiredCooldowns(long now) {
        if (!this.blockCooldowns.isEmpty()) {
            this.blockCooldowns.entrySet().removeIf(entry -> entry.getValue().expiresMs() <= now);
        }
        if (!this.standSpotCooldowns.isEmpty()) {
            this.standSpotCooldowns.entrySet().removeIf(entry -> entry.getValue() <= now);
        }
        if (!this.blacklistedEntities.isEmpty()) {
            this.blacklistedEntities.entrySet().removeIf(entry -> {
                if (entry.getValue() <= now) {
                    this.entityFailureCounts.remove(entry.getKey());
                    return true;
                }
                return false;
            });
        }
    }

    private void tickRogueSwordBuff(LocalPlayer player, long now) {
        if (this.rogueSwordReturnSlot >= 0) {
            this.rogueSwordSwapTicks++;
            if (this.rogueSwordSwapTicks > ROGUE_SWORD_SWAP_TIMEOUT_TICKS) {
                this.rogueSwordReturnSlot = -1;
                this.rogueSwordSwapTicks = 0;
                return;
            }
            if (HotbarSwapManager.INSTANCE.isState() || this.rogueSwordSwapTicks < ROGUE_SWORD_RETURN_DELAY_TICKS) {
                return;
            }
            int returnSlot = this.rogueSwordReturnSlot;
            this.rogueSwordReturnSlot = -1;
            this.rogueSwordSwapTicks = 0;
            if (returnSlot <= 8 && player.getInventory().getSelectedSlot() != returnSlot) {
                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, returnSlot, false, null, 6, null);
            }
            return;
        }
        if (!this.owner.isUseRogueSword() || now < this.nextRogueSwordCastMs) {
            return;
        }
        if (HotbarSwapManager.INSTANCE.isState() || BlockMiningController.INSTANCE.isRunning()) {
            return;
        }
        int mana = ActionBarStatsParser.INSTANCE.getFallbackCount();
        long manaUpdatedAt = ActionBarStatsParser.INSTANCE.getPrimaryTimestamp();
        if (mana >= 0 && now - manaUpdatedAt <= ROGUE_SWORD_MANA_FRESH_MS && mana < ROGUE_SWORD_MIN_MANA) {
            this.nextRogueSwordCastMs = now + 500L;
            return;
        }
        int rogueSlot = findRogueSwordSlot(player);
        if (rogueSlot < 0) {
            this.nextRogueSwordCastMs = now + 1_000L;
            return;
        }
        int currentSlot = player.getInventory().getSelectedSlot();
        this.nextRogueSwordCastMs = now + ROGUE_SWORD_REFRESH_MS;
        if (currentSlot == rogueSlot) {
            InputController.INSTANCE.rightClick();
            return;
        }
        int pickaxeSlot = FrozenTreasureMacroFeature.findBestPickaxeSlot(player);
        this.rogueSwordReturnSlot = pickaxeSlot >= 0 ? pickaxeSlot : currentSlot;
        this.rogueSwordSwapTicks = 0;
        HotbarSwapManager.invokeWithDefaults(
            HotbarSwapManager.INSTANCE,
            rogueSlot,
            false,
            ((Function0) FrozenTreasureStateRunner::triggerRogueSwordRightClick),
            2,
            null
        );
    }

    private static Unit triggerRogueSwordRightClick() {
        InputController.INSTANCE.rightClick();
        return Unit.INSTANCE;
    }

    private static int findRogueSwordSlot(LocalPlayer player) {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            if ("ROGUE_SWORD".equalsIgnoreCase(SkyBlockItemUtils.resolveText(stack))) {
                return slot;
            }
            String cleanName = FrozenTreasureScanner.stripFormatting(stack.getHoverName().getString()).toLowerCase(Locale.ROOT);
            if (cleanName.contains("rogue sword")) {
                return slot;
            }
        }
        return -1;
    }

    void onRogueSwordExpiredChat() {
        this.nextRogueSwordCastMs = 0L;
    }

    void onRogueSwordLowManaChat() {
        this.nextRogueSwordCastMs = Math.max(this.nextRogueSwordCastMs, System.currentTimeMillis() + 2_500L);
    }

    private void ensurePickaxeEquipped(LocalPlayer player) {
        int bestSlot = FrozenTreasureMacroFeature.findBestPickaxeSlot(player);
        if (bestSlot >= 0 && player.getInventory().getSelectedSlot() != bestSlot) {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, bestSlot, false, null, 6, null);
        }
    }
}
