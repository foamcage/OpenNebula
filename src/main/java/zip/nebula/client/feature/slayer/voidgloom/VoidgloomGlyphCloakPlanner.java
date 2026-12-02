package zip.nebula.client.feature.slayer.voidgloom;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.slayer.VoidgloomBossTracker;
import zip.nebula.client.feature.slayer.VoidgloomSlayerMacroFeature;
import zip.nebula.client.feature.slayer.VoidgloomSummonController;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.ModeWeights;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.VecPathTarget;
import zip.nebula.client.util.pathfinding.grid.BlockPathTarget;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.player.MovementInputTracker;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.ServerTickClock;
import zip.nebula.client.util.world.WorldUtils;

public final class VoidgloomGlyphCloakPlanner {
    public static final VoidgloomGlyphCloakPlanner INSTANCE = new VoidgloomGlyphCloakPlanner();
    public static final PathTravelModes entry = new PathTravelModes(false, true);
    public static final PathTravelModes secondaryEntry = new PathTravelModes(false, false, false, false, false, false, 63, null);
    public static final WalkPathExecutor.Controls altEntry = new WalkPathExecutor.Controls(1, true);
    public static final WalkPathExecutor.Controls fallbackEntry = new WalkPathExecutor.Controls(true);
    public static VoidgloomBossTracker.BlockPosHolder extraEntry;
    public static List<SpatialTarget> entriesList = CollectionsKt.emptyList();
    public static int count;
    public static PathTravelModes auxEntry = new PathTravelModes(false, false, false, false, false, false, 63, null);
    public static Long timestamp;
    public static Long secondaryTimestamp;
    public static Pair<VoidgloomBossTracker.BlockPosHolder, String> pair;
    public static VoidgloomBossTracker.BlockPosHolder extendedEntry;
    public static VoidgloomBossTracker.BlockPosHolder deferredEntry;

    public boolean isPlannerReady() {
        Iterable<?> glyphs = VoidgloomBossTracker.INSTANCE.getItemsSecondary();
        if (glyphs instanceof Collection<?> col && col.isEmpty()) {
            return false;
        }
        for (Object item : glyphs) {
            if (item == extendedEntry) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    public VoidgloomBossTracker.BlockPosHolder getEntry() {
        VoidgloomBossTracker.BlockPosHolder oldest = findOldestGlyph(VoidgloomBossTracker.INSTANCE.getItemsSecondary());
        if (oldest == null) {
            return null;
        }
        if (this.shouldLeaveForCloak(oldest)) {
            if (extendedEntry != oldest) {
                extendedEntry = oldest;
                NebulaChatLogger.logText(
                    VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
                    "Glyph left for the cloak (Creeper Veil at age " + NebulaRuntime.computeDistance(this.computeCloakTriggerAge(), 0) + "t)"
                );
            }
            return null;
        }
        Entry travelPlan = this.planGlyphApproach(oldest);
        if (this.shouldDeferApproach(oldest, travelPlan)) {
            return null;
        }
        if (oldest != extraEntry || !Objects.equals(travelPlan.getEntry(), auxEntry)) {
            this.beginGlyphTrip(oldest, travelPlan.getEntry());
        }
        return oldest;
    }

    private static VoidgloomBossTracker.BlockPosHolder findOldestGlyph(List<VoidgloomBossTracker.BlockPosHolder> glyphs) {
        VoidgloomBossTracker.BlockPosHolder oldest = null;
        for (VoidgloomBossTracker.BlockPosHolder candidate : glyphs) {
            if (oldest == null || candidate.getTimestamp() < oldest.getTimestamp()) {
                oldest = candidate;
            }
        }
        return oldest;
    }

    @SuppressWarnings("unchecked")
    public void updateCloakPlanner() {
        if (VoidgloomSlayerMacroFeature.INSTANCE.getBeaconMode() != 1) {
            return;
        }
        List<VoidgloomBossTracker.BlockPosHolder> glyphs = VoidgloomBossTracker.INSTANCE.getItemsSecondary();
        if (glyphs.isEmpty()) {
            if (VoidgloomSummonController.INSTANCE.isSecondaryActive()) {
                VoidgloomSummonController.INSTANCE.updateVoidgloomSummon();
            }
            return;
        }
        if (VoidgloomSummonController.INSTANCE.isSecondaryActive()) {
            return;
        }
        if (this.hasGlyphAtCloakAge(glyphs) && VoidgloomSummonController.INSTANCE.shouldAuxTimestamp(ServerTickClock.INSTANCE.getTimestampAlt())) {
            VoidgloomSummonController.INSTANCE.updateVoidgloomSummon();
        }
    }

    private boolean hasGlyphAtCloakAge(List<VoidgloomBossTracker.BlockPosHolder> glyphs) {
        double triggerAge = this.computeCloakTriggerAge();
        for (VoidgloomBossTracker.BlockPosHolder glyph : glyphs) {
            if (this.computeGlyphServerAge(glyph) >= triggerAge) {
                return true;
            }
        }
        return false;
    }

    public void setEntry(VoidgloomBossTracker.BlockPosHolder blockPosHolder) {
        this.executeGlyphMovementTick(blockPosHolder);
    }

    public void updateExtraEntry() {
        if (extraEntry != null) {
            extraEntry = null;
            entriesList = CollectionsKt.emptyList();
            count = 0;
            timestamp = null;
            secondaryTimestamp = null;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
        }
    }

    public void updatePair() {
        this.updateExtraEntry();
        pair = null;
        extendedEntry = null;
        deferredEntry = null;
    }

    @SuppressWarnings("unchecked")
    public void processEntry(Render3DEvent render3DEvent) {
        for (VoidgloomBossTracker.BlockPosHolder glyph : (Iterable<VoidgloomBossTracker.BlockPosHolder>) VoidgloomBossTracker.INSTANCE.getItemsSecondary()) {
            Color color = glyph == extendedEntry ? Color.MAGENTA : Color.CYAN;
            WorldRender3D.INSTANCE.handleRenderDEvent(
                render3DEvent,
                new AABB(glyph.getBlockPos()),
                ColorUtil.withAlpha(color, 60),
                ColorUtil.withAlpha(color, 200),
                1.5,
                false,
                false
            );
        }
        SpatialTarget currentSpot = CollectionsKt.getOrNull(entriesList, count);
        if (currentSpot != null) {
            WorldRender3D.INSTANCE.handleRenderDEvent(
                render3DEvent,
                WorldUtils.cubeAround(currentSpot.getTargetPosition(), 0.2),
                ColorUtil.withAlpha(Color.YELLOW, 80),
                ColorUtil.withAlpha(Color.YELLOW, 200),
                1.5,
                false,
                false
            );
        }
    }

    private boolean shouldLeaveForCloak(VoidgloomBossTracker.BlockPosHolder glyph) {
        if (VoidgloomSlayerMacroFeature.INSTANCE.getBeaconMode() != 1 || this.isPlayerAlreadyAdjacent(glyph)) {
            return false;
        }
        if (VoidgloomSummonController.INSTANCE.isSecondaryActive() || VoidgloomSummonController.INSTANCE.isExtraTimestamp()) {
            return true;
        }
        long ticksUntilCloak = (long) RangesKt.coerceAtLeast(this.computeCloakTriggerAge() - this.computeGlyphServerAge(glyph), 0.0);
        if (!VoidgloomSummonController.INSTANCE.shouldAuxTimestamp(ServerTickClock.INSTANCE.getTimestampAlt() + ticksUntilCloak)) {
            return false;
        }
        if (extendedEntry != glyph) {
            Integer mana = ActionBarStatsParser.INSTANCE.getIndex();
            return (mana != null ? mana : 0) >= 50;
        }
        return true;
    }

    private boolean isPlayerAlreadyAdjacent(VoidgloomBossTracker.BlockPosHolder glyph) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return WorldUtils.horizontalDistance(player.position(), WorldUtils.centerOf(glyph.getBlockPos())) <= 2.5
            && Math.abs(player.getY() - (double) glyph.getBlockPos().getY()) < 1.0;
    }

    private double computeGlyphServerAge(VoidgloomBossTracker.BlockPosHolder glyph) {
        return (double) (ServerTickTracker.INSTANCE.getTotalServerTicks() - glyph.getTimestampPrimary());
    }

    private double computeCloakTriggerAge() {
        return 96.0 - ServerTickClock.INSTANCE.getDistance() - 10.0;
    }

    private Entry planGlyphApproach(VoidgloomBossTracker.BlockPosHolder glyph) {
        boolean farFromGlyph = MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.centerOf(glyph.getBlockPos())) > 6.0;
        boolean allowTeleport = glyph != deferredEntry;
        if (VoidgloomLaserTracker.INSTANCE.getItems().isEmpty()) {
            boolean hasTeleportItem = PathfindingEngine.INSTANCE.hasPathfindingEngineDirect() || PathfindingEngine.INSTANCE.shouldPathfindingEngineNow();
            PathTravelModes modes = farFromGlyph && allowTeleport && hasTeleportItem
                ? new PathTravelModes(false, PathfindingEngine.INSTANCE.hasPathfindingEngineDirect(), PathfindingEngine.INSTANCE.shouldPathfindingEngineNow(), true)
                : this.buildWalkOrEtherwarpModes();
            return new Entry(modes, true);
        }
        boolean canEtherwarp = allowTeleport && PathfindingEngine.INSTANCE.hasPathfindingEngineDirect();
        if (canEtherwarp && (farFromGlyph || (glyph == extraEntry && Objects.equals(auxEntry, entry)))) {
            return new Entry(entry, this.isTopLandingClearOfLasers(glyph));
        }
        boolean walkClear = this.isWalkPathClearOfLasers(glyph);
        if (canEtherwarp && !walkClear) {
            return new Entry(entry, this.isTopLandingClearOfLasers(glyph));
        }
        return new Entry(secondaryEntry, walkClear);
    }

    @SuppressWarnings("unchecked")
    private boolean isWalkPathClearOfLasers(VoidgloomBossTracker.BlockPosHolder glyph) {
        AABB bounds = new AABB(glyph.getBlockPos()).inflate(0.4);
        VoidgloomLandingPlanner.StateSnapshot snapshot = VoidgloomLandingPlanner.INSTANCE.resolveEntry(
            VoidgloomLandingPlanner.INSTANCE.getPosition(),
            WorldUtils.centerOf(glyph.getBlockPos()),
            20,
            number -> resolveAltEntry(KotlinReflectBridge.unboxInt(number)),
            phys -> matchesBounds(bounds, (PlayerPhysicsSimulator) phys)
        );
        return snapshot.getText() == null
            && bounds.contains(snapshot.getPosition().getPosition())
            && this.isTrajectoryAndDwellSafe(snapshot.getItems(), snapshot.getPosition().getPosition());
    }

    @SuppressWarnings("unchecked")
    private boolean isTopLandingClearOfLasers(VoidgloomBossTracker.BlockPosHolder glyph) {
        VoidgloomLandingPlanner.StateSnapshot snapshot = VoidgloomLandingPlanner.invokeWithDefaults(
            VoidgloomLandingPlanner.INSTANCE,
            VoidgloomLandingPlanner.INSTANCE.getPosition(),
            WorldUtils.centerOf(glyph.getBlockPos()),
            10,
            number -> resolveFallbackEntry(KotlinReflectBridge.unboxInt(number)),
            null,
            16,
            null
        );
        return this.isTrajectoryAndDwellSafe(snapshot.getItems(), Vec3.atBottomCenterOf(glyph.getBlockPos().above()));
    }

    @SuppressWarnings("unchecked")
    private boolean isTrajectoryAndDwellSafe(List<Vec3> path, Vec3 dwellPos) {
        List<VoidgloomLaserTracker.PrimaryStateData> lasers = VoidgloomLaserTracker.INSTANCE.getItems();
        long baseTick = ServerTickClock.INSTANCE.getTimestampAlt();
        for (int i = 0; i < path.size(); i++) {
            if (VoidgloomLaserHopEvaluator.isAnyLaserTouching(lasers, path.get(i), baseTick + (long) i + 1L)) {
                return false;
            }
        }
        long arrivalTick = baseTick + (long) path.size();
        for (long dt = 0L; dt <= 10L; dt++) {
            if (VoidgloomLaserHopEvaluator.isAnyLaserTouching(lasers, dwellPos, arrivalTick + dt)) {
                return false;
            }
        }
        return true;
    }

    private boolean shouldDeferApproach(VoidgloomBossTracker.BlockPosHolder glyph, Entry travelPlan) {
        String waitReason = this.resolveWaitReason(travelPlan);
        if (waitReason == null) {
            return false;
        }
        long ageTicks = ServerTickClock.INSTANCE.getTimestampAlt() - glyph.getTimestamp();
        double estimatedTravelTicks = travelPlan.getEntry().isWalk()
            ? MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.centerOf(glyph.getBlockPos())) / MovementInputTracker.INSTANCE.getDistance()
            : 10.0;
        double spareTicks = (double) (96L - ageTicks) - estimatedTravelTicks - 35.0;
        if (spareTicks <= 0.0) {
            return false;
        }
        Pair<VoidgloomBossTracker.BlockPosHolder, String> logKey = TuplesKt.to(glyph, waitReason);
        if (!Objects.equals(pair, logKey)) {
            pair = logKey;
            NebulaChatLogger.logText(
                VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
                "Glyph waits for the " + waitReason + ", " + (int) spareTicks + "t to spare"
            );
        }
        return true;
    }

    private String resolveWaitReason(Entry travelPlan) {
        VoidgloomBossTracker.UnknownOption bossPhase = VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption();
        if (bossPhase == VoidgloomBossTracker.UnknownOption.WINDOW && !VoidgloomSlayerMacroFeature.INSTANCE.getPrioritizeBeaconOverPhaseSkip()) {
            return "phase skip";
        }
        boolean damageOrWindow = bossPhase == VoidgloomBossTracker.UnknownOption.DAMAGE || bossPhase == VoidgloomBossTracker.UnknownOption.WINDOW;
        if (damageOrWindow && SlayerBossEntityTracker.INSTANCE.getLivingEntityAlt() < VoidgloomSlayerMacroFeature.INSTANCE.getLowHealthBeaconSkipPercent().doubleValue()) {
            return "low health finish";
        }
        if (VoidgloomSummonController.INSTANCE.isSlayerVoidgloomSecondary()) {
            return "Ragnarock";
        }
        if (!travelPlan.isEnabled()) {
            return "lasers";
        }
        return null;
    }

    private void beginGlyphTrip(VoidgloomBossTracker.BlockPosHolder glyph, PathTravelModes travelModes) {
        extraEntry = glyph;
        auxEntry = travelModes;
        entriesList = this.buildCandidateTargets(glyph.getBlockPos(), !travelModes.isWalk());
        count = 0;
        timestamp = null;
        secondaryTimestamp = null;

        double dist = NebulaRuntime.computeDistance(
            MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.centerOf(glyph.getBlockPos())),
            1
        );
        String modeDesc = describeTravelModes(travelModes);
        long ageTicks = ServerTickClock.INSTANCE.getTimestampAlt() - glyph.getTimestamp();
        NebulaChatLogger.logText(
            VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
            "Glyph trip (" + modeDesc + "), " + dist + " away, age " + ageTicks + "t, " + entriesList.size() + " spot(s)"
        );
    }

    private static String describeTravelModes(PathTravelModes modes) {
        if (Objects.equals(modes, entry)) {
            return "etherwarp, lasers";
        }
        if (Objects.equals(modes, secondaryEntry)) {
            return "walk, lasers clear";
        }
        if (!modes.isWalk()) {
            return "teleport";
        }
        if (modes.isEtherwarp()) {
            return "walk or etherwarp";
        }
        return "walk";
    }

    private PathTravelModes buildWalkOrEtherwarpModes() {
        return new PathTravelModes(false, false, PathfindingEngine.INSTANCE.hasPathfindingEngineDirect(), false, false, false, 59, null);
    }

    @SuppressWarnings("unchecked")
    private List<SpatialTarget> buildCandidateTargets(BlockPos pos, boolean preferTopFirst) {
        Vec3 center = WorldUtils.centerOf(pos);
        BlockPathTarget blockTarget = new BlockPathTarget(pos);
        List<Vec3> sideSpots = new ArrayList<>(4);
        for (Direction dir : Plane.HORIZONTAL) {
            Vec3 probe = new Vec3(center.x + (double) dir.getStepX() * 0.85, center.y, center.z + (double) dir.getStepZ() * 0.85);
            Vec3 ground = PathGeometryHelper.INSTANCE.findGroundBelow(probe, 1);
            if (ground != null && Math.abs(ground.y - (double) pos.getY()) < 0.5) {
                sideSpots.add(ground);
            }
        }
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        List<Vec3> sortedSides = CollectionsKt.sortedWith(
            sideSpots,
            (Comparator<Vec3>) (a, b) -> ComparisonsKt.compareValues(a.distanceTo(playerPos), b.distanceTo(playerPos))
        );
        List<SpatialTarget> sideTargets = new ArrayList<>(sortedSides.size());
        for (Vec3 spot : sortedSides) {
            sideTargets.add(new VecPathTarget(spot));
        }
        if (!sideTargets.isEmpty() && PathGeometryHelper.INSTANCE.findGroundBelow(center, 0) == null) {
            return sideTargets;
        }
        if (preferTopFirst) {
            return CollectionsKt.plus(CollectionsKt.listOf(blockTarget), sideTargets);
        }
        return CollectionsKt.plus((Collection) sideTargets, blockTarget);
    }

    private void executeGlyphMovementTick(VoidgloomBossTracker.BlockPosHolder glyph) {
        long nowTick = ServerTickClock.INSTANCE.getTimestampAlt();
        if (timestamp != null) {
            if (nowTick - timestamp < 10L) {
                this.nudgeIntoGlyph(glyph);
                return;
            }
            timestamp = null;
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Glyph still there 10t after arriving, going again");
        }
        if (secondaryTimestamp != null && nowTick < secondaryTimestamp) {
            MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
            return;
        }
        SpatialTarget spot = entriesList.get(count);
        boolean topTarget = spot instanceof BlockPathTarget;
        MacroTravelSettings travelMode = SlayerMainFeature.INSTANCE.getTravelMode();
        double tolerance = topTarget ? 0.5 : 0.3;
        Vec3 lookCenter = WorldUtils.centerOf(glyph.getBlockPos());
        WalkSettings walkSettings = new WalkSettings(null, false, null, false, true, false, null, null, false, 0.0, null, 2031, null);
        PathfindingEngine.FallbackAction fallbackAction = auxEntry.isWalk()
            ? PathfindingEngine.FallbackAction.WALK
            : PathfindingEngine.FallbackAction.FAIL;

        PathfindingEngine.Settings baseSettings = travelMode.resolveTarget(
            new PathfindingEngine.Settings(
                () -> updateTimestamp(topTarget),
                reason -> resolveAuxEntry(glyph, (String) reason),
                tolerance,
                lookCenter,
                false,
                walkSettings,
                fallbackAction
            )
        );
        PathfindingEngine.Settings mergedSettings = PathfindingEngine.Settings.copyWithDefaults(
            baseSettings,
            null, null, null, 0.0, null, null, 0.0, false, 0L, null, null, null, null,
            ModeWeights.COMPANION.getDefault(),
            null, null, false, 122879, null
        );
        PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spot, auxEntry, mergedSettings, null, 8, null);
    }

    private void nudgeIntoGlyph(VoidgloomBossTracker.BlockPosHolder glyph) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player.getY() >= (double) glyph.getBlockPos().getY() + 0.5) {
            MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
        } else {
            float yaw = Rotation.COMPANION.resolveRotationSecondary(WorldUtils.centerOf(glyph.getBlockPos()), player.position()).getYaw();
            MovementController.moveAlongYawDefault(MovementController.INSTANCE, yaw, player.getYRot(), false, false, false, 12, null);
        }
    }

    public static WalkPathExecutor.Controls resolveAltEntry(int idx) {
        return altEntry;
    }

    public static boolean matchesBounds(AABB bounds, PlayerPhysicsSimulator sim) {
        return bounds.contains(sim.getPosition());
    }

    public static WalkPathExecutor.Controls resolveFallbackEntry(int idx) {
        return fallbackEntry;
    }

    public static void updateTimestamp(boolean topTarget) {
        timestamp = ServerTickClock.INSTANCE.getTimestampAlt();
        NebulaChatLogger.logText(
            VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
            "Glyph reached (" + (topTarget ? "on top" : "beside it") + "), waiting for it to break"
        );
    }

    public static Unit resolveAuxEntry(VoidgloomBossTracker.BlockPosHolder glyph, String reason) {
        if (!auxEntry.isWalk()) {
            deferredEntry = glyph;
        }
        count = (count + 1) % entriesList.size();
        secondaryTimestamp = ServerTickClock.INSTANCE.getTimestampAlt() + 5L;
        String actionDesc = !auxEntry.isWalk()
            ? "walking from now on"
            : "trying spot " + (count + 1) + "/" + entriesList.size();
        NebulaChatLogger.logText(
            VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
            "Glyph trip failed: " + reason + ", " + actionDesc
        );
        return Unit.INSTANCE;
    }

    public record Entry(PathTravelModes entry, boolean enabled) {
        public PathTravelModes getEntry() { return this.entry; }
        public boolean isEnabled() { return this.enabled; }
    }
}
