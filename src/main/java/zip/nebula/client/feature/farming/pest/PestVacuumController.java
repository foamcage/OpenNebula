package zip.nebula.client.feature.farming.pest;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.ScoreboardUpdateEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.RenderEvents.EntityRenderStateEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.farming.PestMacroFeature;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.flight.FlightSegmentExecutor;
import zip.nebula.client.util.pathfinding.search.PathPlan;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class PestVacuumController extends SubTaskBase {
    public static final PestVacuumController INSTANCE = new PestVacuumController();
    public static final PathfindingEngine.FlySettings nestedState = new PathfindingEngine.FlySettings(true);
    public static final long TIMEOUT_DURATION = DurationKt.toDuration(2, DurationUnit.SECONDS);
    public static final List items;
    public static final List primaryItems;
    public static PestVacuumController.Settings primaryNestedState = new PestVacuumController.Settings(null, false, 0.0, 7, null);
    public static PestVacuumController.Mode secondaryNestedState = PestVacuumController.Mode.IDLE;
    public static Pair pair;
    public static ArmorStand armorStand;
    public static Vec3 position;
    public static Instant lastUpdateInstant = Instant.Companion.getDISTANT_PAST();
    public static Integer index;
    public static final List secondaryItems = new ArrayList();
    public static Vec3 primaryPosition;
    public static Instant primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
    public static Instant secondaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
    public static Instant alternateLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
    public static Instant fallbackLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
    public static Instant extendedLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
    public static final CooldownTimer cooldownTimer;
    public static Instant internalLastUpdateInstant;
    public static boolean enabled;
    public static List alternateItems;
    public static int count;
    public static int primaryCount = -1;
    public static double distance;
    public static boolean primaryEnabled;
    public static final Set itemSet = new LinkedHashSet();
    public static int secondaryCount;
    public static Vec3 secondaryPosition;
    public static Pair primaryPair;
    public static Pair secondaryPair;
    public static final Map lookupMap = new LinkedHashMap();
    public static final Regex MATCH_PATTERN = new Regex("^\\w+! (A|\\d+) .{0,3}Pests? (?:has appeared|have spawned) in ");
    public static final Regex PRIMARY_MATCH_PATTERN = new Regex("You caught (?:an?|x(\\d+)) .+ Shards?!");
    public static int alternateCount;
    public static Set primaryItemSet = SetsKt.emptySet();

    static {
        Integer[] plotOrder = new Integer[]{
            21, 13, 9, 14, 22, 15, 5, 1, 6, 16, 10, 2, 0, 3, 11, 17, 7, 4, 8, 18, 23, 19, 12, 20, 24
        };
        items = CollectionsKt.listOf(plotOrder);
        SubTaskBase[] listeners = new SubTaskBase[]{FlightSegmentExecutor.INSTANCE, RotationController.INSTANCE};
        primaryItems = CollectionsKt.listOf(listeners);
        CooldownTimer timer = new CooldownTimer(DurationKt.toDuration(30, DurationUnit.SECONDS));
        timer.rewindByDuration(KotlinStdlib.durationZero());
        cooldownTimer = timer;
    }

    @Override
    public void stopTask() {
        PestVacuumNavigationHelper.stopAndReset(this);
        super.stopTask();
    }

    @Override
    public void startTask(Object obj, Object obj2) {
        this.processUnit((Unit) obj, (PestVacuumController.Settings) obj2);
    }

    @Override
    public List getActiveListeners() {
        return primaryItems;
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        PestVacuumTrackerHelper.onRender3D(this, render3DEvent);
    }

    @Subscribe
    public final void onScoreboardUpdateEvent(ScoreboardUpdateEvent scoreboardUpdateEvent) {
        PestVacuumTrackerHelper.onScoreboardUpdate(scoreboardUpdateEvent);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        PestVacuumTasks.onStart(this, start);
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        if (this.isRunning()) {
            this.processText("World changed.");
        }
    }

    @Subscribe
    public final void onEntityRenderStateEvent(EntityRenderStateEvent entityRenderStateEvent) {
        PestVacuumTrackerHelper.onEntityRenderState(this, entityRenderStateEvent);
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        PestVacuumTrackerHelper.onChatReceive(this, receive);
    }

    @Subscribe
    public final void onReceiveAlt(PacketEvent.Receive receive) {
        PestVacuumTrackerHelper.onParticlePacket(receive);
    }

    public final List getItems() {
        return items;
    }

    public final Set getPrimaryItemSet() {
        return primaryItemSet;
    }

    public final int getAlternateCount() {
        return alternateCount;
    }

    public final int getCount() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return -1;
        }
        Vec3 pos = player.position();
        return pos != null ? this.computeCount(pos) : -1;
    }

    public final double resolveDistance(ItemStack stack) {
        return PestVacuumTrackerHelper.resolveVacuumRange(stack);
    }

    double resolveDistance() {
        return this.isState() ? 10.0 : distance;
    }

    public final Integer getINFINIVACUUM() {
        return PestVacuumTrackerHelper.findHotbarVacuumSlot();
    }

    public final boolean isCount(int idx) {
        return PestVacuumTrackerHelper.canStartCleanup(this, idx);
    }

    public final boolean isState(PestVacuumController.Settings settings) {
        return PestVacuumTrackerHelper.tryStartOpportunisticKill(this, settings);
    }

    boolean isState() {
        return PestVacuumTrackerHelper.isLassoActiveForCurrentTarget();
    }

    boolean hasState() {
        return !this.isState() && invokeWithDefaults(this, 0.0, distance, 1, null) != null;
    }

    boolean isStatePrimary() {
        return PestVacuumNavigationHelper.hasTrapdoorAbovePlayer();
    }

    boolean isStateSecondary() {
        return PestVacuumNavigationHelper.canFlyUpward(this);
    }

    boolean isPosition(Vec3 vec, Vec3 vec2) {
        return LassoPestsFeature.INSTANCE.isPosition(vec, vec2);
    }

    boolean isArmorStand(ArmorStand armorStand2, double doubleVal, double doubleVal2) {
        return PestVacuumTrackerHelper.isWithinVacuumAndFov(armorStand2, doubleVal, doubleVal2);
    }

    public static final boolean isArmorStand(ArmorStand armorStand2) {
        return armorStand2.tickCount >= 5;
    }

    public static final boolean isDistance(double doubleVal, double doubleVal2, Pair pair2) {
        ArmorStand stand = (ArmorStand) pair2.getFirst();
        Integer attempts = (Integer) lookupMap.get(stand.getId());
        int failCount = attempts != null ? attempts.intValue() : 0;
        return failCount < 2 && INSTANCE.isArmorStand(stand, doubleVal, doubleVal2);
    }

    public void processUnit(Unit unit, PestVacuumController.Settings settings) {
        PestVacuumTrackerHelper.startVacuumSession(this, settings);
    }

    void processCount(int idx) {
        PestVacuumNavigationHelper.moveToPlot(this, idx);
    }

    void processTarget() {
        PestVacuumNavigationHelper.finishWithCallback(this);
    }

    void processTargetPrimary() {
        PestVacuumNavigationHelper.teleportToBarn();
    }

    void processTargetSecondary() {
        PestVacuumTrackerHelper.syncTabListPests();
    }

    void processTarget(PathPlan pathPlan, Vec3 vec) {
        PestVacuumNavigationHelper.evaluateBarnShortcut(this, pathPlan, vec);
    }

    void processText(String str, boolean flag) {
        PestVacuumNavigationHelper.handleUnreachableTarget(this, str, flag);
    }

    void processText(String str) {
        PestVacuumNavigationHelper.abortWithError(this, str);
    }

    void resetState() {
        PestVacuumNavigationHelper.resetTrackingTarget(this);
    }

    void resetStateSecondary() {
        PestVacuumNavigationHelper.blacklistCurrentPlotIfNeeded(this);
    }

    Unit resolveTargetPrimary() {
        return PestVacuumNavigationHelper.releasePositionAim();
    }

    void processArmorStand(ArmorStand armorStand2, Vec3 vec) {
        PestVacuumNavigationHelper.aimAtArmorStand(armorStand2, vec);
    }

    public static final void processArmorStand(ArmorStand armorStand2) {
        PestVacuumNavigationHelper.recordIdleLookForTarget(armorStand2);
    }

    void registerArmorStand(ArmorStand armorStand2, PestType pestType) {
        PestVacuumTasks.registerArmorStand(this, armorStand2, pestType);
    }

    Vec3 resolvePosition(Vec3 vec) {
        return PestVacuumTasks.resolvePosition(this, vec);
    }

    Vec3 resolvePosition() {
        return PestVacuumTrackerHelper.extrapolateTrackerPosition();
    }

    Vec3 resolvePositionPrimary() {
        return (Vec3) CollectionsKt.lastOrNull(secondaryItems);
    }

    Vec3 createPosition(int idx) {
        return PestVacuumNavigationHelper.plotCenterPosition(idx);
    }

    public final int computeCount(Vec3 vec) {
        return PestVacuumNavigationHelper.computePlotAtPosition(vec);
    }

    Pair resolvePair(double doubleVal, double doubleVal2) {
        return PestVacuumTrackerHelper.findNearestPestTarget(doubleVal, doubleVal2);
    }

    public static final Pair resolvePair(ArmorStand armorStand2) {
        PestType pestType = INSTANCE.resolveBeetleEnum(armorStand2);
        return pestType != null ? TuplesKt.to(armorStand2, pestType) : null;
    }

    PestType resolveBeetleEnum(ArmorStand armorStand2) {
        return PestVacuumTrackerHelper.matchPestType(armorStand2);
    }

    Color resolveAccentColor(ArmorStand armorStand2) {
        return PestVacuumTrackerHelper.resolveAccentColor(armorStand2);
    }

    void logPestMacro(PestVacuumController.Settings settings, String str) {
        PestVacuumNavigationHelper.logStartupError(settings, str);
    }

    void logPestMacro(boolean flag) {
        PestVacuumNavigationHelper.setBarnEscapeUsed(flag);
    }

    void logPestMacroExtra(PestVacuumController.Mode mode) {
        PestVacuumNavigationHelper.setMode(mode);
    }

    public static final void logPestMacroAlt(Vec3 vec) {
        NebulaChatLogger.logText("Pest Macro", "Reached approach position " + vec);
        position = null;
        internalLastUpdateInstant = null;
        INSTANCE.logPestMacro(false);
    }

    MacroStatsTracker resolveMACROREOCCURRINGSTATS() {
        return PestMacroFeature.INSTANCE.getSessionStats();
    }

    MacroStatsTracker.NamedEntry resolveTarget() {
        return LassoPestsFeature.INSTANCE.getEnabled() ? this.resolvePestShards() : this.resolvePestsKilled();
    }

    MacroStatsTracker.NamedEntry resolvePestsKilled() {
        return this.resolveMACROREOCCURRINGSTATS().getText("Pests Killed");
    }

    MacroStatsTracker.NamedEntry resolvePestShards() {
        return this.resolveMACROREOCCURRINGSTATS().getText("Pest Shards");
    }

    public final String getPestShards() {
        return LassoPestsFeature.INSTANCE.getEnabled() ? "Pest Shards" : "Pests Killed";
    }

    public final String getText() {
        return PestVacuumNavigationHelper.formatModeText();
    }

    public final String getTextPrimary() {
        if (pair != null) {
            PestType targetType = (PestType) pair.getSecond();
            if (targetType != null && targetType.getDisplayName() != null) {
                return targetType.getDisplayName();
            }
        }
        return "Searching";
    }

    public final double getDistance() {
        return this.resolveTarget().getDistancePrimary();
    }

    public final int getCountPrimary() {
        return (int) this.resolveTarget().getDistance();
    }

    public final float getFactor() {
        return PestVacuumTrackerHelper.computeProgressFactor(this);
    }

    public final long getTimestamp() {
        return this.resolveMACROREOCCURRINGSTATS().getTimestamp();
    }

    public static final Unit resolvePosition(Vec3 vec, PathPlan pathPlan) {
        INSTANCE.processTarget(pathPlan, vec);
        return Unit.INSTANCE;
    }

    public static final Unit resolvePositionPrimary(Vec3 vec, PathPlan pathPlan) {
        INSTANCE.processTarget(pathPlan, vec);
        return Unit.INSTANCE;
    }

    public static final Unit resolveCount(int idx, PathPlan pathPlan) {
        INSTANCE.processTarget(pathPlan, INSTANCE.createPosition(idx));
        return Unit.INSTANCE;
    }

    public static final Unit resolveInfestedPlot(int idx, String str) {
        INSTANCE.resetStateSecondary();
        INSTANCE.processText("infested Plot " + idx, true);
        return Unit.INSTANCE;
    }

    public static final Unit resolvePestTracker(String str) {
        if (!INSTANCE.isStateSecondary()) {
            INSTANCE.processText("Pest Tracker", true);
        } else {
            INSTANCE.processText("Unable to follow the Pest Tracker.");
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolvePestType(PestType pestType, ArmorStand armorStand2, String str) {
        return PestVacuumNavigationHelper.handleApproachFailure(INSTANCE, pestType, armorStand2);
    }

    public static final void processPosition(Vec3 vec) {
        PestVacuumTrackerHelper.recordTrackerParticle(INSTANCE, vec);
    }

    public static final void resetStatePrimary() {
        secondaryItems.clear();
        primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
        INSTANCE.logPestMacroExtra(PestVacuumController.Mode.TRACKING);
    }

    public static final void processTargetAlternate() {
        index = null;
        INSTANCE.logPestMacroExtra(PestVacuumController.Mode.TRACKING);
        primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
        internalLastUpdateInstant = null;
    }

    public static final Integer resolveIndex(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final Comparable getComparable(Pair pair2) {
        Integer attempts = (Integer) lookupMap.get(((ArmorStand) pair2.getFirst()).getId());
        return attempts != null ? attempts : 0;
    }

    public static final Comparable resolveComparable(Pair pair2) {
        return ((ArmorStand) pair2.getFirst()).distanceToSqr(MinecraftAccessor.getPlayer());
    }

    public static Pair invokeWithDefaults(
        PestVacuumController pestVacuumController,
        double doubleVal,
        double doubleVal2,
        int idx,
        Object obj
    ) {
        if ((idx & 1) != 0) {
            doubleVal = 360.0;
        }
        if ((idx & 2) != 0) {
            doubleVal2 = Double.MAX_VALUE;
        }
        return pestVacuumController.resolvePair(doubleVal, doubleVal2);
    }

    public static boolean invokeWithDefaults(
        PestVacuumController pestVacuumController,
        ArmorStand armorStand2,
        double doubleVal,
        double doubleVal2,
        int idx,
        Object obj
    ) {
        if ((idx & 4) != 0) {
            doubleVal2 = distance;
        }
        return pestVacuumController.isArmorStand(armorStand2, doubleVal, doubleVal2);
    }

    public static void invokeWithDefaultsAlt(
        PestVacuumController pestVacuumController,
        String str,
        boolean flag,
        int idx,
        Object obj
    ) {
        if ((idx & 2) != 0) {
            flag = false;
        }
        pestVacuumController.processText(str, flag);
    }

    public static enum Mode {
        IDLE,
        WAITING_FOR_TELEPORT,
        FLYING_TO_PLOT,
        TRACKING,
        FLYING_TO_GUESS,
        KILLING;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class Holder implements Function1 {
        public static final PestVacuumController.Holder INSTANCE = new PestVacuumController.Holder();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }

    public static final class PrimaryHolder implements Function1 {
        public static final PestVacuumController.PrimaryHolder INSTANCE = new PestVacuumController.PrimaryHolder();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }

    public static final class Settings {
        public final Runnable callback;
        public final boolean pathOnly;
        public final double fov;

        public Settings() {
            this(null, false, 0.0, 7, null);
        }

        public Settings(Runnable task) {
            this(task, false, 0.0, 6, (DefaultConstructorMarker) null);
        }

        public Settings(Runnable callback2, boolean pathOnly2, double fov2) {
            this.callback = callback2;
            this.pathOnly = pathOnly2;
            this.fov = fov2;
        }

        public Settings(Runnable task, boolean flag, double doubleVal, int idx, DefaultConstructorMarker defaultMarker) {
            if ((idx & 1) != 0) {
                task = null;
            }
            if ((idx & 2) != 0) {
                flag = false;
            }
            if ((idx & 4) != 0) {
                doubleVal = 90.0;
            }
            this.callback = task;
            this.pathOnly = flag;
            this.fov = doubleVal;
        }

        public final Runnable getCallback() {
            return this.callback;
        }

        public final boolean isPathOnly() {
            return this.pathOnly;
        }

        public final double getFov() {
            return this.fov;
        }

        public final PestVacuumController.Settings createCompletionCallback(Runnable task, boolean flag, double doubleVal) {
            return new PestVacuumController.Settings(task, flag, doubleVal);
        }

        public static PestVacuumController.Settings copyWithDefaults(
            PestVacuumController.Settings settings,
            Runnable task,
            boolean flag,
            double doubleVal,
            int idx,
            Object obj
        ) {
            if ((idx & 1) != 0) {
                task = settings.callback;
            }
            if ((idx & 2) != 0) {
                flag = settings.pathOnly;
            }
            if ((idx & 4) != 0) {
                doubleVal = settings.fov;
            }
            return settings.createCompletionCallback(task, flag, doubleVal);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PestVacuumController.Settings settings)) {
                return false;
            }
            return Objects.equals(this.callback, settings.callback)
                && this.pathOnly == settings.pathOnly
                && Double.compare(this.fov, settings.fov) == 0;
        }

        @Override
        public int hashCode() {
            int hash = this.callback == null ? 0 : this.callback.hashCode();
            hash = hash * 31 + Boolean.hashCode(this.pathOnly);
            return hash * 31 + Double.hashCode(this.fov);
        }

        @Override
        public String toString() {
            return "Settings(callback=" + this.callback + ", pathOnly=" + this.pathOnly + ", fov=" + this.fov + ")";
        }
    }
}
