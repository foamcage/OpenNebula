package zip.nebula.client.util.pathfinding.walk;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.engine.PathfindingSettingsFeature;
import zip.nebula.client.feature.routes.waypoint.RouteJump;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import net.minecraft.core.BlockPos;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.physics.MovementInputDriver;
import zip.nebula.client.util.pathfinding.physics.PathLookController;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.search.PredictiveRoute;
public final class WalkPathExecutor {
   public final WalkSessionContext walkConfig;
   public MovementInputDriver movementDriver;
   public boolean enabled;
   public MovementInputDriver.Intent nestedState;
   public int count;
   public int primaryCount;
   public int secondaryCount;
   public int alternateCount;
   public String text;
   public long timestamp;
   public double distance;
   public boolean primaryEnabled;
   public boolean secondaryEnabled;
   public Pair pair;
   public WalkPathExecutor.Controls stateValue;
   public Vec3 position;
   public String primaryText;
   public PathResult clientClass;
   public SpatialTarget clientInterface;
   public boolean alternateEnabled;
   public PredictiveGoal primaryClientClass;
   public PredictiveRoute secondaryClientClass;
   public PathLookController alternateClientClass;
   public WalkPathModels.PlanKey primaryNestedState;
   public Vec3 primaryPosition;
   public WalkPathParkour secondaryNestedState;
   public boolean fallbackEnabled;
   public final ArrayDeque pendingQueue;
   public PathLookController.Flight alternateNestedState;
   public final ArrayList entries;
   public final HashMap entryMap;
   public final HashMap primaryEntryMap;
   public List items;
   public WalkPathModels.Route fallbackNestedState;
   public List primaryItems;
   public WalkPathModels.PrimaryStateData primaryStateValue;
   public double primaryDistance;
   public double secondaryDistance;
   public double alternateDistance;
   public double fallbackDistance;
   public long primaryTimestamp;
   public double extendedDistance;
   public int fallbackCount;
   public int extendedCount;
   public int internalCount;
   public int directCount;
   public boolean extendedEnabled;
   public Double value;
   public Double primaryValue;
   public Double secondaryValue;
   public boolean internalEnabled;
   public boolean directEnabled;
   public Vec3 secondaryPosition;
   public long secondaryTimestamp;
   public long alternateTimestamp;
   public int cachedCount;
   public int resolvedCount;
   public int checkedCount;
   public int filteredCount;
   public final ArrayDeque primaryPendingQueue;
   public Triple triple;
   public boolean cachedEnabled;
   public int normalizedCount;
   public int boundedCount;
   public int compactCount;
   public int detailedCount;
   public long fallbackTimestamp;
   public WalkPathModels.PrimaryPositionEntry secondaryStateValue;
   public int activeCount;
   public int pendingCount;
   public int currentCount;
   public int nextCount;
   public int previousCount;
   public final boolean resolvedEnabled;
   public PrimaryNamedEntry extendedNestedState;
   public volatile double internalDistance;
   public volatile boolean checkedEnabled;
   public boolean filteredEnabled;
   public Map lookupMap;
   public WalkPathModels.NamedEntry internalNestedState;
   public int initialCount;
   public WalkPathCandidate alternateStateValue;
   public List secondaryItems;
   public PathLookController.Flight directNestedState;
   public long extendedTimestamp;
   public int finalCount;
   public long internalTimestamp;
   public boolean normalizedEnabled;
   public boolean boundedEnabled;
   public int targetCount;
   public static final int COUNT;
   public static final int[] COUNT_ARRAY;
   public static final int[] PRIMARY_COUNT_ARRAY;
   public static final int[] SECONDARY_COUNT_ARRAY;
   public static final float[] FACTOR_ARRAY;
   public static final float[] PRIMARY_FACTOR_ARRAY;
   public static final float[] SECONDARY_FACTOR_ARRAY;
   public static final int[] ALTERNATE_COUNT_ARRAY;
   public static final int[] FALLBACK_COUNT_ARRAY;
   public static final int[] EXTENDED_COUNT_ARRAY;
   public static final int[] INTERNAL_COUNT_ARRAY;
   public static final int[] DIRECT_COUNT_ARRAY;

   public final Pair getPair() {
      return this.pair;
   }

   boolean isPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, ParkourJump parkourJump) { return WalkPathExecutorActions.isPlayerPhysicsSimulator(this, playerPhysicsSimulator, parkourJump); }
   public static final double resolveDistance(WalkPathExecutor walkPathExecutor, int idx) { return walkPathExecutor.resolveDistance(idx); }
   public final boolean isState() { return this.isStateInternal() || this.detailedCount > 0 && (this.secondaryNestedState.isResolvedEnabled() || this.secondaryNestedState.getFallbackCount() >= 0); }
   List resolveItems(PlayerPhysicsSimulator playerPhysicsSimulator, ParkourJump parkourJump) { return WalkPathExecutorSolver.resolveItems(this, playerPhysicsSimulator, parkourJump); }
   public final Vec3 getPosition() {
      return this.position;
   }

   public final MovementInputDriver getMovementDriver() {
      return this.movementDriver;
   }

   boolean isPlayerPhysicsSimulatorAlt(PlayerPhysicsSimulator playerPhysicsSimulator, int idx) { return WalkPathExecutorActions.isPlayerPhysicsSimulatorAlt(this, playerPhysicsSimulator, idx); }
   WalkPathExecutor.Controls resolvePlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, int idx, WalkPathParkour parkour, int index, WalkPathExecutor.Controls controls, Double doubleVal) { return WalkPathExecutorTasks.resolvePlayerPhysicsSimulator(this, playerPhysicsSimulator, idx, parkour, index, controls, doubleVal); }
   boolean isStatePrimary() { return WalkPathExecutorHelpers.isStatePrimary(this); }
   WalkPathModels.Contract createTarget(ParkourJump parkourJump) {
      return new WalkPathModels.JumpView(
         BlockPos.containing(parkourJump.getTakeoff()).asLong(), BlockPos.containing(parkourJump.getLandingFeet()).asLong()
      );
   }

   boolean isStateSecondary() {
      boolean flag = this.count >= (int)((double)384 * this.internalDistance) - 2 || System.nanoTime() >= this.alternateTimestamp || this.checkedEnabled;
      this.primaryEnabled = this.primaryEnabled || flag;
      return flag;
   }

   boolean isCount(int idx, int index, String str) { return WalkPathExecutorSolver.isCount(this, idx, index, str); }
   void processTarget() { WalkPathExecutorHelpers.processTarget(this); }
   void processWalkPathExecutor(WalkPathExecutor walkPathExecutor) { WalkPathExecutorActions.processWalkPathExecutor(this, walkPathExecutor); }
   void processTarget(WalkPathPlanStep planStep) { WalkPathExecutorHelpers.processTarget(this, planStep); }
   public final String getText() {
      return this.text;
   }

   int resolveCount(int idx) { return WalkPathExecutorActions.resolveCount(this, idx); }
   public final boolean isPrimaryEnabled() {
      return this.primaryEnabled;
   }

   boolean isPlayerPhysicsSimulatorPrimary(PlayerPhysicsSimulator playerPhysicsSimulator, ParkourJump parkourJump) { return WalkPathExecutorActions.isPlayerPhysicsSimulatorPrimary(this, playerPhysicsSimulator, parkourJump); }
   WalkPathCandidate resolveTarget(AlternatePositionEntry alternatePositionEntry) {
      alternatePositionEntry.setResolvedEnabled(false);
      alternatePositionEntry.setCachedEnabled(true);
      return null;
   }

   void processTimestamp(long longVal, long longVal2, int idx, long longVal3) { WalkPathExecutorActions.processTimestamp(this, longVal, longVal2, idx, longVal3); }
   public final boolean isEnabled() {
      return this.enabled;
   }

   boolean isPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, ParkourJump parkourJump, double doubleVal) { return WalkPathExecutorActions.isPlayerPhysicsSimulator(this, playerPhysicsSimulator, parkourJump, doubleVal); }
   boolean hasPosition(Vec3 vec, Vec3 vec2) { return WalkPathExecutorSolver.hasPosition(this, vec, vec2); }
   public static MovementInputDriver.TickRotation invokeWithDefaults(
      WalkPathExecutor walkPathExecutor,
      MovementInputDriver movementInputDriver,
      PlayerPhysicsSimulator playerPhysicsSimulator,
      int idx,
      PathLookController pathLookController,
      boolean flag,
      Float floatVal,
      boolean enabled,
      Vec3 vec,
      Float factor,
      int index,
      Vec3 vec2,
      int nextIndex,
      Object obj
   ) { return WalkPathExecutorActions.invokeWithDefaults(walkPathExecutor, movementInputDriver, playerPhysicsSimulator, idx, pathLookController, flag, floatVal, enabled, vec, factor, index, vec2, nextIndex, obj); }
   Vec3 resolvePosition(PlayerPhysicsSimulator playerPhysicsSimulator, float floatVal, WalkPathExecutor.Controls controls) { return WalkPathExecutorSteps.resolvePosition(this, playerPhysicsSimulator, floatVal, controls); }
   String resolveLine(int idx) { return WalkPathExecutorActions.resolveLine(this, idx); }
   public final int getSecondaryCount() {
      return this.secondaryCount;
   }

   boolean isPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, boolean flag, boolean enabled) { return WalkPathExecutorSolver.isPlayerPhysicsSimulator(this, playerPhysicsSimulator, vec, flag, enabled); }
   boolean isPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator) {
      return !playerPhysicsSimulator.isEnabled() && !playerPhysicsSimulator.isStatePrimary() && this.secondaryClientClass.requiresWaterAscent(playerPhysicsSimulator, this.walkConfig.getWalkProgress().getPathIndex());
   }

   int resolveCount(PlayerPhysicsSimulator playerPhysicsSimulator, int idx) { return WalkPathExecutorActions.resolveCount(this, playerPhysicsSimulator, idx); }
   boolean isState(RouteJump routeJump) { return WalkPathExecutorActions.isState(this, routeJump); }
   WalkPathModels.Contract createKeyNode(KeyNode keyNode) {
      return new WalkPathModels.StretchView(BlockPos.containing(keyNode.createPosition()).asLong());
   }

   public static final int resolveCountAlt(WalkPathExecutor walkPathExecutor, RouteJump routeJump) { return walkPathExecutor.getCount(routeJump); }
   boolean isPlayerPhysicsSimulatorAlt(PlayerPhysicsSimulator playerPhysicsSimulator, int idx, float floatVal) { return WalkPathExecutorActions.isPlayerPhysicsSimulatorAlt(this, playerPhysicsSimulator, idx, floatVal); }
   public static final WalkPathModels.Contract resolveWalkPathExecutor(WalkPathExecutor walkPathExecutor, KeyNode keyNode) { return walkPathExecutor.createKeyNode(keyNode); }
   void processEnabled(boolean flag, PlayerPhysicsSimulator playerPhysicsSimulator) { WalkPathExecutorSolver.processEnabled(this, flag, playerPhysicsSimulator); }
   Vec3 resolvePosition(PlayerPhysicsSimulator playerPhysicsSimulator, int idx) { return WalkPathExecutorSteps.resolvePosition(this, playerPhysicsSimulator, idx); }
   public static final boolean isPosition(Vec3 vec, WalkPathExecutor walkPathExecutor, ObjectRef objectRef, int idx, Vec3 vec2) { return WalkPathExecutorSteps.isPosition(vec, walkPathExecutor, objectRef, idx, vec2); }
   boolean isStateAlt(ParkourJump parkourJump) {
      return !parkourJump.isTight() && !parkourJump.isNarrow() && parkourJump.getTurn() == 0.0F && parkourJump.getHops() == 0 && parkourJump.getMargin() >= 0.3F;
   }

   public static final Double resolveValue(double doubleVal) {
      return doubleVal - 0.1;
   }

   ParkourJump resolveCountPrimary(int idx) { return WalkPathExecutorSolver.resolveCountPrimary(this, idx); }
   public static void invokeWithDefaults(WalkPathExecutor walkPathExecutor, long longVal, long longVal2, int idx, long longVal3, int index, Object obj) { WalkPathExecutorSteps.invokeWithDefaults(walkPathExecutor, longVal, longVal2, idx, longVal3, index, obj); }

   static final String resolveText(WalkPathCandidate candidate, AlternatePositionEntry alternatePositionEntry, Vec3 vec, Integer intVal, AlternatePositionEntry alternatePositionEntry2) { return WalkPathExecutorSolver.resolveText(candidate, alternatePositionEntry, vec, intVal, alternatePositionEntry2); }

   static final boolean isItems(List list, int idx) {
      return ((1 <= idx) && (idx <= CollectionsKt.getLastIndex(list)))
         && (((KeyNode)list.get(idx - 1)).isSneak() || ((KeyNode)list.get(idx)).isSneak());
   }

   WalkPathExecutor.Controls resolvePlayerPhysicsSimulatorAlt(PlayerPhysicsSimulator playerPhysicsSimulator, int idx, WalkPathParkour parkour, Vec3 vec, WalkPathExecutor.Controls controls, float floatVal) { return WalkPathExecutorSolver.resolvePlayerPhysicsSimulatorAlt(this, playerPhysicsSimulator, idx, parkour, vec, controls, floatVal); }
   public final boolean hasPosition(Vec3 vec) {
      return this.resolvePositionAlt(vec) != null;
   }

   public static final Unit resolveWalkPathExecutor(WalkPathExecutor walkPathExecutor, PrimaryNamedEntry primaryNamedEntry, WalkSessionContext walkSessionContext) {
      walkPathExecutor.processTarget(primaryNamedEntry, walkSessionContext);
      return Unit.INSTANCE;
   }

   WalkPathModels.StateData resolveWalkConfig(WalkSessionContext walkSessionContext) { return WalkPathExecutorSolver.resolveWalkConfig(this, walkSessionContext); }

   static final boolean isState(
      AlternatePositionEntry alternatePositionEntry, int idx, WalkPathExecutor walkPathExecutor, int index, boolean flag, WalkPathCandidate candidate, WalkPathCandidate candidate2
   ) { return WalkPathExecutorSolver.isState(alternatePositionEntry, idx, walkPathExecutor, index, flag, candidate, candidate2); }
   boolean isPlayerPhysicsSimulatorPrimaryAlt(PlayerPhysicsSimulator playerPhysicsSimulator, int idx) {
      return !playerPhysicsSimulator.isEnabled() && !playerPhysicsSimulator.isStatePrimary() && playerPhysicsSimulator.isStateAlternate() && !this.secondaryClientClass.requiresWaterAscent(playerPhysicsSimulator, idx);
   }

   public final void resetEnabled(boolean enabled2) { WalkPathExecutorActions.resetEnabled(this, enabled2); }
   public static final void processWalkPathExecutor(WalkPathExecutor walkPathExecutor, WalkPathCandidate candidate) { walkPathExecutor.resetState(candidate); }
   void processTarget(PrimaryNamedEntry primaryNamedEntry, WalkSessionContext walkSessionContext) { WalkPathExecutorSolver.processTarget(this, primaryNamedEntry, walkSessionContext); }
   Vec3 resolvePositionAlt(PlayerPhysicsSimulator playerPhysicsSimulator, RouteJump routeJump) { return WalkPathExecutorActions.resolvePositionAlt(this, playerPhysicsSimulator, routeJump); }
   public static WalkPathCandidate invokeWithDefaults(WalkPathExecutor walkPathExecutor, AlternatePositionEntry alternatePositionEntry, Double doubleVal, int idx, Object obj) { return WalkPathExecutorActions.invokeWithDefaults(walkPathExecutor, alternatePositionEntry, doubleVal, idx, obj); }
   public static final String resolveTextPrimary(WalkPathCandidate candidate, AlternatePositionEntry alternatePositionEntry, Vec3 vec, Integer intVal, AlternatePositionEntry alternatePositionEntry2) {
      return resolveText(candidate, alternatePositionEntry, vec, intVal, alternatePositionEntry2);
   }

   static final void processObjectRef(
      ObjectRef objectRef,
      AlternatePositionEntry alternatePositionEntry,
      ObjectRef objectRef2,
      ObjectRef objectRef3,
      ObjectRef objectRef4,
      int idx,
      WalkPathExecutor walkPathExecutor,
      int index,
      boolean flag,
      Vec3 vec,
      Integer intVal,
      WalkPathCandidate candidate
   ) { WalkPathExecutorActions.processObjectRef(objectRef, alternatePositionEntry, objectRef2, objectRef3, objectRef4, idx, walkPathExecutor, index, flag, vec, intVal, candidate); }
   WalkPathModels.SecondaryPositionEntry resolvePlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, int idx, boolean flag, Double doubleVal, boolean enabled) { return WalkPathExecutorHelpers.resolvePlayerPhysicsSimulator(this, playerPhysicsSimulator, idx, flag, doubleVal, enabled); }
   public static final void assignFilteredEnabled(WalkPathExecutor walkPathExecutor, boolean flag) {
      walkPathExecutor.filteredEnabled = flag;
   }

   static final boolean hasIndex(Integer intVal, AlternatePositionEntry alternatePositionEntry, Vec3 vec, WalkPathCandidate candidate) {
      return intVal != null && !candidate.isBlocked() && candidate.getEndIndex() > intVal && hasState(alternatePositionEntry, vec, candidate);
   }

   Vec3 resolvePosition(int idx) { return WalkPathExecutorSolver.resolvePosition(this, idx); }
   public static boolean invokeWithDefaults(WalkPathExecutor walkPathExecutor, int idx, String str, Integer intVal, int index, Object obj) { return WalkPathExecutorActions.invokeWithDefaults(walkPathExecutor, idx, str, intVal, index, obj); }
   boolean hasPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator) { return WalkPathExecutorHelpers.hasPlayerPhysicsSimulator(this, playerPhysicsSimulator); }
   boolean isStateAlternate() { return WalkPathExecutorTasks.isStateAlternate(this); }
   Float resolveFactor(RouteJump routeJump, Vec3 vec) { return WalkPathExecutorActions.resolveFactor(this, routeJump, vec); }
   boolean isPlayerPhysicsSimulatorSecondary(PlayerPhysicsSimulator playerPhysicsSimulator, int idx) { return WalkPathExecutorSteps.isPlayerPhysicsSimulatorSecondary(this, playerPhysicsSimulator, idx); }
   public final void processTargetAlt(WalkPathExecutor.CameraState cameraState, boolean flag) { WalkPathExecutorSolver.processTargetAlt(this, cameraState, flag); }
   public static final WalkSessionContext resolveWalkConfig(WalkPathExecutor walkPathExecutor, WalkSessionContext walkSessionContext) { return walkPathExecutor.resolveWalkConfigPrimary(walkSessionContext); }
   Float resolveFactor(int idx, int index, int nextIndex) { return WalkPathExecutorHelpers.resolveFactor(this, idx, index, nextIndex); }
   public static final void assignLookupMap(WalkPathExecutor walkPathExecutor, Map map) {
      walkPathExecutor.lookupMap = map;
   }

   public static final void assignCheckedEnabled(WalkPathExecutor walkPathExecutor, boolean flag) {
      walkPathExecutor.checkedEnabled = flag;
   }

   public final long getExtendedTimestamp() {
      return this.extendedTimestamp;
   }

   void processTargetPrimary() { WalkPathExecutorHelpers.processTargetPrimary(this); }
   public final int getAlternateCount() {
      return this.alternateCount;
   }

   void resetState(WalkPathCandidate candidate) { WalkPathExecutorSolver.resetState(this, candidate); }
   Pair computePair(PlayerPhysicsSimulator playerPhysicsSimulator, WalkPathModels.SecondaryPositionEntry secondaryPositionEntry, boolean flag, int idx, int index) { return WalkPathExecutorSolver.computePair(this, playerPhysicsSimulator, secondaryPositionEntry, flag, idx, index); }
   BlockPos createBlockPos(KeyNode keyNode) {
      return new BlockPos(
         ((Number)keyNode.getKey().get(0)).intValue(), ((Number)keyNode.getKey().get(1)).intValue(), ((Number)keyNode.getKey().get(2)).intValue()
      );
   }

   public static final WalkSessionContext accessWalkConfig(WalkPathExecutor walkPathExecutor) {
      return walkPathExecutor.walkConfig;
   }

   public static final ArrayList accessEntries(WalkPathExecutor walkPathExecutor) {
      return walkPathExecutor.entries;
   }

   boolean isPlayerPhysicsSimulatorExtra(PlayerPhysicsSimulator playerPhysicsSimulator, WalkPathExecutor.Controls controls) { return WalkPathExecutorActions.isPlayerPhysicsSimulatorExtra(this, playerPhysicsSimulator, controls); }
   double getDistance(Vec3 vec, PlayerPhysicsSimulator playerPhysicsSimulator) { return WalkPathExecutorSolver.getDistance(this, vec, playerPhysicsSimulator); }
   WalkPathModels.SecondaryPositionEntry resolvePlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, int idx, Vec3 vec, boolean flag) { return WalkPathExecutorSolver.resolvePlayerPhysicsSimulator(this, playerPhysicsSimulator, idx, vec, flag); }
   boolean isState(WalkPathPlanStep planStep, WalkPathPlanStep planStep2) { return WalkPathExecutorSolver.isState(this, planStep, planStep2); }
   void resetTimestamp(long longVal, boolean flag) { WalkPathTickStep.evaluateTick(this, longVal, flag); }

   Vec3 resolvePosition() { return WalkPathExecutorSteps.resolvePosition(this); }
   public static Float invokeWithDefaultsAlt(WalkPathExecutor walkPathExecutor, RouteJump routeJump, Vec3 vec, int idx, int index, Object obj) { return WalkPathExecutorActions.invokeWithDefaultsAlt(walkPathExecutor, routeJump, vec, idx, index, obj); }
   Float resolveFactorAlt(RouteJump routeJump, Vec3 vec, int idx) { return WalkPathExecutorSteps.resolveFactorAlt(this, routeJump, vec, idx); }
   public static final void assignInternalDistance(WalkPathExecutor walkPathExecutor, double doubleVal) {
      walkPathExecutor.internalDistance = doubleVal;
   }

   boolean isPlayerPhysicsSimulatorAlternate(PlayerPhysicsSimulator playerPhysicsSimulator, int idx) { return WalkPathExecutorSolver.isPlayerPhysicsSimulatorAlternate(this, playerPhysicsSimulator, idx); }
   public static final Map accessLookupMap(WalkPathExecutor walkPathExecutor) {
      return walkPathExecutor.lookupMap;
   }

   double resolveDistance(int idx) {
      return 1.0 + 3.0 * RangesKt.coerceIn((double)(idx - 8) / (double)22, 0.0, 1.0);
   }

   Set resolveItemSet() { return WalkPathExecutorActions.resolveItemSet(this); }
   public static boolean invokeWithDefaults(WalkPathExecutor walkPathExecutor, boolean flag, int idx, Object obj) { return WalkPathExecutorActions.invokeWithDefaults(walkPathExecutor, flag, idx, obj); }
   boolean isPlayerPhysicsSimulatorFallback(PlayerPhysicsSimulator playerPhysicsSimulator, int idx) { return WalkPathExecutorSolver.isPlayerPhysicsSimulatorFallback(this, playerPhysicsSimulator, idx); }
   WalkPathModels.SecondaryPositionEntry resolvePlayerPhysicsSimulatorAlt(PlayerPhysicsSimulator playerPhysicsSimulator, int idx, WalkPathModels.AlternateStateData alternateStateData, boolean flag) { return WalkPathExecutorActions.resolvePlayerPhysicsSimulatorAlt(this, playerPhysicsSimulator, idx, alternateStateData, flag); }
   public static final boolean isWalkPathExecutor(WalkPathExecutor walkPathExecutor, Vec3 vec, Vec3 vec2) { return walkPathExecutor.hasPosition(vec, vec2); }
   public final boolean isDirectEnabled() {
      return this.directEnabled;
   }

   public final boolean isSecondaryEnabled() {
      return this.secondaryEnabled;
   }

   public static final WalkPathModels.StateData resolveWalkPathExecutorAlt(WalkPathExecutor walkPathExecutor, WalkSessionContext walkSessionContext) { return walkPathExecutor.resolveWalkConfig(walkSessionContext); }
   Pair computePair(PlayerPhysicsSimulator playerPhysicsSimulator, ParkourJump parkourJump) { return WalkPathExecutorActions.computePair(this, playerPhysicsSimulator, parkourJump); }
   public final boolean isEnabled(boolean flag) { return WalkPathExecutorHelpers.isEnabled(this, flag); }
   boolean isCountAlt(int idx, String str, Integer intVal) { return WalkPathExecutorSolver.isCountAlt(this, idx, str, intVal); }
   public final void applyTimestamp(long longVal) {
      long nowNanos = System.nanoTime();
      this.timestamp = nowNanos - longVal;
      this.primaryEnabled = this.secondaryTimestamp >= longVal && this.primaryEnabled || this.timestamp >= this.fallbackTimestamp;
   }

   public final WalkPathExecutor.Controls getStateValue() {
      return this.stateValue;
   }

   public static final boolean isItemsPrimary(List list, int idx) { return WalkPathExecutorSolver.isItemsPrimary(list, idx); }

   static final void processIntRef(IntRef intRef, ObjectRef objectRef, ArrayList list, WalkPathExecutor walkPathExecutor, WalkPathParkour parkour, List list2, boolean flag) { WalkPathExecutorSteps.processIntRef(intRef, objectRef, list, walkPathExecutor, parkour, list2, flag); }
   public static void invokeWithDefaultsAlt(WalkPathExecutor walkPathExecutor, PlayerPhysicsSimulator playerPhysicsSimulator, MovementInputDriver movementInputDriver, int idx, Object obj) { WalkPathExecutorActions.invokeWithDefaultsAlt(walkPathExecutor, playerPhysicsSimulator, movementInputDriver, idx, obj); }
   public final void resetIntent(MovementInputDriver.Intent nestedState2) { WalkPathExecutorActions.resetIntent(this, nestedState2); }
   boolean isPlayerPhysicsSimulatorAlt(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, int idx, boolean flag) { return WalkPathExecutorSolver.isPlayerPhysicsSimulatorAlt(this, playerPhysicsSimulator, vec, idx, flag); }
   boolean isStateFallback() { return WalkPathExecutorActions.isStateFallback(this); }
   public final WalkPathExecutor.CameraState createTarget() {
      return new WalkPathExecutor.CameraState(this.movementDriver.getMovementDriver(), PathLookController.copyWithDefaults(this.alternateClientClass, null, null, null, null, 15, null));
   }

   boolean hasCount(int idx) {
      return this.resolvePosition(idx) != null || this.nestedState != null;
   }

   public static final boolean accessDirectEnabled(WalkPathExecutor walkPathExecutor) {
      return walkPathExecutor.directEnabled;
   }

   boolean isPlayerPhysicsSimulatorExtended(PlayerPhysicsSimulator playerPhysicsSimulator, int idx) { return WalkPathExecutorActions.isPlayerPhysicsSimulatorExtended(this, playerPhysicsSimulator, idx); }
   public final String getPrimaryText() {
      return this.primaryText;
   }

   WalkPathModels.PositionEntry resolvePlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, WalkPathModels.PrimaryPositionEntry primaryPositionEntry, Vec3 vec) { return WalkPathExecutorSolver.resolvePlayerPhysicsSimulator(this, playerPhysicsSimulator, primaryPositionEntry, vec); }
   WalkPathModels.Route resolveTarget() { return WalkPathExecutorSolver.resolveTarget(this); }
   public static final Vec3 accessSecondaryPosition(WalkPathExecutor walkPathExecutor) {
      return walkPathExecutor.secondaryPosition;
   }

   public final void applyEnabled(boolean flag) { WalkPathExecutorHelpers.applyEnabled(this, flag); }
   boolean isPosition(Vec3 vec) { return WalkPathExecutorSolver.isPosition(this, vec); }
   double computeDistance(PlayerPhysicsSimulator playerPhysicsSimulator, ParkourJump parkourJump) {
      double value2 = Math.toRadians((double)parkourJump.getYaw());
      return -Math.sin(value2) * playerPhysicsSimulator.getSecondaryPosition().x + Math.cos(value2) * playerPhysicsSimulator.getSecondaryPosition().z;
   }


   MovementInputDriver.TickRotation resolveMovementDriver(
      MovementInputDriver movementInputDriver,
      PlayerPhysicsSimulator playerPhysicsSimulator,
      int idx,
      PathLookController pathLookController,
      boolean flag,
      Float floatVal,
      boolean enabled,
      Vec3 vec,
      Float factor,
      int index,
      Vec3 vec2
   ) { return WalkPathExecutorActions.resolveMovementDriver(this, movementInputDriver, playerPhysicsSimulator, idx, pathLookController, flag, floatVal, enabled, vec, factor, index, vec2); }
   RouteJump resolveCountSecondary(int idx) { return WalkPathExecutorActions.resolveCountSecondary(this, idx); }
   boolean isCount(int idx) { return WalkPathExecutorActions.isCount(this, idx); }
   int resolveCountAlt(WalkPathCandidate candidate) { return WalkPathExecutorSolver.resolveCountAlt(this, candidate); }
   public static final WalkPathModels.Contract resolveWalkPathExecutorExtra(WalkPathExecutor walkPathExecutor, ParkourJump parkourJump) { return walkPathExecutor.createTarget(parkourJump); }
   void processTimestamp(long longVal, long longVal2) {
      this.secondaryTimestamp = longVal + longVal2;
      this.alternateTimestamp = this.secondaryTimestamp - RangesKt.coerceAtMost((long)(this.fallbackDistance * (double)2), longVal2 / (long)2);
   }

   public static void invokeWithDefaultsAlt(WalkPathExecutor walkPathExecutor, String str, int idx, Object obj) { WalkPathExecutorActions.invokeWithDefaultsAlt(walkPathExecutor, str, idx, obj); }
   Float resolveFactorAlt(PlayerPhysicsSimulator playerPhysicsSimulator, RouteJump routeJump) { return WalkPathExecutorSteps.resolveFactorAlt(this, playerPhysicsSimulator, routeJump); }
   boolean hasCountPrimary(int idx) { return WalkPathExecutorSolver.hasCountPrimary(this, idx); }
   public static Float invokeWithDefaultsExtra(WalkPathExecutor walkPathExecutor, int idx, int index, int nextIndex, int altIndex, Object obj) { return WalkPathExecutorActions.invokeWithDefaultsExtra(walkPathExecutor, idx, index, nextIndex, altIndex, obj); }
   public static void invokeWithDefaultsPrimary(WalkPathExecutor walkPathExecutor, boolean flag, int idx, Object obj) { WalkPathExecutorActions.invokeWithDefaultsPrimary(walkPathExecutor, flag, idx, obj); }

   static final boolean isWalkPathExecutor(WalkPathExecutor walkPathExecutor, PlayerPhysicsSimulator playerPhysicsSimulator) {
      return walkPathExecutor.primaryClientClass.isPlayerPhysicsSimulatorPrimary(playerPhysicsSimulator, walkPathExecutor.walkConfig.getComponent().getThreshold())
         && (playerPhysicsSimulator.isStatePrimary() || playerPhysicsSimulator.isEnabled() || playerPhysicsSimulator.isStateAlternate())
         && walkPathExecutor.isPlayerPhysicsSimulatorAlt(playerPhysicsSimulator, walkPathExecutor.walkConfig.getWalkProgress().getPathIndex());
   }

   public WalkPathExecutor(WalkSessionContext walkSessionContext, WalkPathExecutor walkPathExecutor) {
      Object obj = null;
      Object item = null;
      Object item2 = null;
      PredictiveRoute predictiveRoute = null;
      PathLookController pathLookController = null;
      MovementInputDriver movementInputDriver;
      label94: {
         /* implicit super(); */
         this.walkConfig = walkSessionContext;
         this.walkConfig.getSimPlayerState().setCachedEnabled(true);
         if (walkPathExecutor != null && walkPathExecutor.movementDriver != null) {
            movementInputDriver = walkPathExecutor.movementDriver.getMovementDriver();
            if (movementInputDriver != null) {
               break label94;
            }
         }

         movementInputDriver = new MovementInputDriver(
            this.walkConfig.getSimPlayerState().getFactorAlt(), this.walkConfig.getSimPlayerState().getPrimaryFactor(), this.walkConfig.getWalkProgress().getRotationSeed()
         );
      }

      label88: {
         this.movementDriver = movementInputDriver;
         this.enabled = true;
         this.text = "none";
         this.stateValue = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
         this.primaryText = "idle";
         if (walkPathExecutor != null) {
            obj = walkPathExecutor.clientClass;
            if (walkPathExecutor.clientClass != null) {
               break label88;
            }
         }

         obj = this.walkConfig.getWalkRouteComponent();
      }

      label83: {
         this.clientClass = ((PathResult)(obj));
         if (walkPathExecutor != null) {
            item = walkPathExecutor.clientInterface;
            if (walkPathExecutor.clientInterface != null) {
               break label83;
            }
         }

         item = this.walkConfig.getPathOptions();
      }

      label77: {
         this.clientInterface = ((SpatialTarget)(item));
         this.alternateEnabled = (!(walkPathExecutor != null) || (walkPathExecutor.alternateEnabled));
         if (walkPathExecutor != null) {
            item2 = walkPathExecutor.primaryClientClass;
            if (walkPathExecutor.primaryClientClass != null) {
               break label77;
            }
         }

         item2 = PredictiveGoal.COMPANION
            .resolveTarget(
               this.walkConfig.getPathOptions(),
               ((KeyNode)CollectionsKt.last(this.walkConfig.getItems())).createPosition(),
               MinecraftAccessor.getLevel()
            );
      }

      label72: {
         this.primaryClientClass = ((PredictiveGoal)(item2));
         if (walkPathExecutor != null) {
            predictiveRoute = walkPathExecutor.secondaryClientClass;
            if (walkPathExecutor.secondaryClientClass != null) {
               break label72;
            }
         }

         predictiveRoute = new PredictiveRoute(
            this.walkConfig.getItems(), this.walkConfig.getSimPlayerState().getPosition(), this.primaryClientClass.getPosition(), this.walkConfig.getWalkRouteComponent().getPath()
         );
      }

      label67: {
         this.secondaryClientClass = predictiveRoute;
         if (walkPathExecutor != null && walkPathExecutor.alternateClientClass != null) {
            pathLookController = PathLookController.copyWithDefaults(walkPathExecutor.alternateClientClass, null, null, null, null, 15, null);
            if (pathLookController != null) {
               break label67;
            }
         }

         pathLookController = new PathLookController(this.walkConfig.getItems(), this.secondaryClientClass, this.resolveItemSet());
      }

      this.alternateClientClass = pathLookController;
      this.primaryNestedState = new WalkPathModels.PlanKey(this.walkConfig.getComponent());
      this.secondaryNestedState = new WalkPathParkour(
         null,
         0.0F,
         0,
         0,
         null,
         false,
         false,
         false,
         0,
         null,
         false,
         0,
         false,
         false,
         false,
         false,
         false,
         false,
         0,
         false,
         0,
         0,
         0.0F,
         0,
         false,
         0.0F,
         67108863,
         null
      );
      this.pendingQueue = new ArrayDeque();
      this.entries = new ArrayList();
      this.entryMap = new HashMap();
      this.primaryEntryMap = new HashMap();
      this.items = CollectionsKt.emptyList();
      this.primaryItems = CollectionsKt.emptyList();
      this.primaryDistance = 50000.0;
      this.secondaryDistance = 50000.0;
      this.alternateDistance = 1.0;
      this.fallbackDistance = 50000.0;
      this.extendedDistance = Double.POSITIVE_INFINITY;
      this.cachedCount = -1;
      this.resolvedCount = -1;
      this.checkedCount = -1;
      this.primaryPendingQueue = new ArrayDeque();
      this.boundedCount = -1;
      this.activeCount = -1;
      this.pendingCount = -1;
      this.nextCount = -1;
      this.resolvedEnabled = walkPathExecutor != null;
      this.internalDistance = 1.0;
      this.filteredEnabled = true;
      this.lookupMap = MapsKt.emptyMap();
      this.secondaryItems = CollectionsKt.emptyList();
      if (walkPathExecutor != null) {
         this.resetEnabled(walkPathExecutor.enabled);
         this.resetIntent(walkPathExecutor.nestedState);
         this.processWalkPathExecutorPrimary(walkPathExecutor);
         this.primaryPosition = this.walkConfig.getSimPlayerState().getPosition();
      }
   }

   static {

      COUNT = 8;
      int[] idxs = new int[]{2, 4};
      COUNT_ARRAY = idxs;
      idxs = new int[]{2, 4};
      PRIMARY_COUNT_ARRAY = idxs;
      idxs = new int[]{0, -2, -4, -6, -8, 2, 4};
      SECONDARY_COUNT_ARRAY = idxs;
      float[] floatVals = new float[]{0.0F, 45.0F, -45.0F, 90.0F, -90.0F};
      FACTOR_ARRAY = floatVals;
      float[] floatVals2 = new float[]{0.0F, 45.0F, -45.0F};
      PRIMARY_FACTOR_ARRAY = floatVals2;
      float[] floatVals3 = new float[]{0.0F, 0.15F, -0.15F, 0.3F, -0.3F, 0.45F, -0.45F, 0.6F, -0.6F};
      SECONDARY_FACTOR_ARRAY = floatVals3;
      idxs = new int[]{1, -1, 2, -2};
      ALTERNATE_COUNT_ARRAY = idxs;
      idxs = new int[]{0, 1, 2, 3};
      FALLBACK_COUNT_ARRAY = idxs;
      idxs = new int[]{-1, 1};
      EXTENDED_COUNT_ARRAY = idxs;
      idxs = new int[]{0, 2, 5};
      INTERNAL_COUNT_ARRAY = idxs;
      idxs = new int[]{0, 1, 3, 6};
      DIRECT_COUNT_ARRAY = idxs;
   }

   static final boolean hasState(AlternatePositionEntry alternatePositionEntry, Vec3 vec, WalkPathCandidate candidate) { return WalkPathExecutorSteps.hasState(alternatePositionEntry, vec, candidate); }
   Vec3 resolvePositionPrimary(PlayerPhysicsSimulator playerPhysicsSimulator, int idx) { return WalkPathExecutorActions.resolvePositionPrimary(this, playerPhysicsSimulator, idx); }
   public final void processTimestampAlt(long longVal, boolean flag) { WalkPathExecutorActions.processTimestampAlt(this, longVal, flag); }
   WalkPathCandidate resolveTarget(AlternatePositionEntry alternatePositionEntry, Double doubleVal) { return WalkPathExecutorTasks.resolveTarget(this, alternatePositionEntry, doubleVal); }
   public static final boolean isWalkPathExecutor(WalkPathExecutor walkPathExecutor, PlayerPhysicsSimulator playerPhysicsSimulator, WalkPathModels.AlternateStateData alternateStateData, Vec3 vec) { return walkPathExecutor.getDistance(vec, playerPhysicsSimulator) > alternateStateData.getDistance(); }
   WalkPathModels.AlternateStateData resolvePlayerPhysicsSimulatorExtra(PlayerPhysicsSimulator playerPhysicsSimulator, int idx, double doubleVal, boolean flag) { return WalkPathExecutorSolver.resolvePlayerPhysicsSimulatorExtra(this, playerPhysicsSimulator, idx, doubleVal, flag); }
   String resolveText(PrimaryNamedEntry primaryNamedEntry) { return WalkPathExecutorSteps.resolveText(this, primaryNamedEntry); }
   boolean isPlayerPhysicsSimulatorInternal(PlayerPhysicsSimulator playerPhysicsSimulator, int idx) { return WalkPathExecutorActions.isPlayerPhysicsSimulatorInternal(this, playerPhysicsSimulator, idx); }

   static final MovementInputDriver.Intent computeIntent(MovementInputDriver.Intent intent, float floatVal, int idx, float factor) {
      return MovementInputDriver.Intent.copyWithDefaults(
         intent, floatVal, 0.0F, Math.min(intent.getYawTolerance(), factor), 0.0F, 0.0F, null, 0.0F, 4294967296L + (long)idx, false, 378, null
      );
   }

   public final void applyMovementDriver(MovementInputDriver movementInputDriver) { WalkPathExecutorSteps.applyMovementDriver(this, movementInputDriver); }
   boolean isStateExtended() { return WalkPathExecutorTasks.isStateExtended(this); }
   public final boolean isStateInternal() { return WalkPathExecutorActions.isStateInternal(this); }
   void processPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, int idx) { WalkPathExecutorHelpers.processPlayerPhysicsSimulator(this, playerPhysicsSimulator, idx); }


   boolean isPosition(Vec3 vec, int idx, int index) { return WalkPathExecutorSolver.isPosition(this, vec, idx, index); }
   MovementInputDriver.Intent resolveMovementDriverPrimary(
      MovementInputDriver movementInputDriver,
      PlayerPhysicsSimulator playerPhysicsSimulator,
      int idx,
      PathLookController pathLookController,
      boolean flag,
      Float floatVal,
      boolean enabled,
      Vec3 vec,
      Float factor,
      int index,
      Vec3 vec2
   ) { return WalkPathExecutorActions.resolveMovementDriverPrimary(this, movementInputDriver, playerPhysicsSimulator, idx, pathLookController, flag, floatVal, enabled, vec, factor, index, vec2); }
   Vec3 resolvePositionPrimary(int idx) { return WalkPathExecutorHelpers.resolvePositionPrimary(this, idx); }
   WalkPathModels.Sample resolvePositionAlt(Vec3 vec) { return WalkPathExecutorSolver.resolvePositionAlt(this, vec); }
   boolean isPlayerPhysicsSimulatorDirect(PlayerPhysicsSimulator playerPhysicsSimulator, int idx) { return WalkPathExecutorSteps.isPlayerPhysicsSimulatorDirect(this, playerPhysicsSimulator, idx); }
   public final void applyValue(Double doubleVal) {
      if (this.secondaryValue == null) {
         this.secondaryValue = doubleVal;
      }
   }

   boolean isCountPrimary(int idx) { return WalkPathExecutorHelpers.isCountPrimary(this, idx); }
   public static final boolean isDistance(double doubleVal) {
      return doubleVal > 0.0;
   }

   void processPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, RouteJump routeJump, int idx) { WalkPathExecutorHelpers.processPlayerPhysicsSimulator(this, playerPhysicsSimulator, routeJump, idx); }
   public static final WalkPathModels.PrimaryPositionEntry accessSecondaryStateValue(WalkPathExecutor walkPathExecutor) {
      return walkPathExecutor.secondaryStateValue;
   }

   boolean isPlayerPhysicsSimulatorSecondaryAlt(PlayerPhysicsSimulator playerPhysicsSimulator, ParkourJump parkourJump) {
      return ((Number)this.computePair(playerPhysicsSimulator, parkourJump).getFirst()).doubleValue() >= 0.0 && this.isPlayerPhysicsSimulator(playerPhysicsSimulator, parkourJump);
   }

   public final int getFinalCount() {
      return this.finalCount;
   }

   boolean isPlayerPhysicsSimulatorExtra(PlayerPhysicsSimulator playerPhysicsSimulator, double doubleVal, int idx) { return WalkPathExecutorSteps.isPlayerPhysicsSimulatorExtra(this, playerPhysicsSimulator, doubleVal, idx); }
   int getCount(RouteJump routeJump) {
      Integer intVal = (Integer)this.lookupMap.get(this.createTarget(routeJump.getJump()));
      int idx = intVal != null ? intVal : 3;
      return idx == 3 && this.resolvePosition(routeJump.getLanding()) != null ? 3 : Math.min(this.isState(routeJump) ? 2 : 1, idx);
   }

   boolean isPlayerPhysicsSimulatorCached(PlayerPhysicsSimulator playerPhysicsSimulator, int idx) { return WalkPathExecutorSolver.isPlayerPhysicsSimulatorCached(this, playerPhysicsSimulator, idx); }
   RouteJump resolveCountAlternate(int idx) { return WalkPathExecutorActions.resolveCountAlternate(this, idx); }
   boolean isPosition(Vec3 vec, Vec3 vec2) { return WalkPathExecutorSolver.isPosition(this, vec, vec2); }
   boolean isPlayerPhysicsSimulatorResolved(PlayerPhysicsSimulator playerPhysicsSimulator, int idx) { return WalkPathExecutorSolver.isPlayerPhysicsSimulatorResolved(this, playerPhysicsSimulator, idx); }
   public final int getCount() {
      return this.count;
   }

   boolean isPlayerPhysicsSimulatorChecked(PlayerPhysicsSimulator playerPhysicsSimulator, int idx) { return WalkPathExecutorSteps.isPlayerPhysicsSimulatorChecked(this, playerPhysicsSimulator, idx); }
   WalkPathModels.Act resolveTargetAlt(WalkPathParkour parkour, int idx) { return WalkPathExecutorHelpers.resolveTargetAlt(this, parkour, idx); }
   public static final Double accessValue(WalkPathExecutor walkPathExecutor) {
      return walkPathExecutor.value;
   }

   boolean isPlayerPhysicsSimulatorFiltered(PlayerPhysicsSimulator playerPhysicsSimulator, int idx) { return WalkPathExecutorActions.isPlayerPhysicsSimulatorFiltered(this, playerPhysicsSimulator, idx); }
   public static final boolean isWalkPathExecutor(WalkPathExecutor walkPathExecutor) { return walkPathExecutor.isStateFallback(); }
   void processWalkPathExecutorPrimary(WalkPathExecutor walkPathExecutor) { WalkPathExecutorHelpers.processWalkPathExecutorPrimary(this, walkPathExecutor); }
   double getDistancePrimary(Vec3 vec, PlayerPhysicsSimulator playerPhysicsSimulator) { return WalkPathExecutorSolver.getDistancePrimary(this, vec, playerPhysicsSimulator); }
   boolean isState(WalkPathExecutor.Controls controls, float floatVal, Vec3 vec) { return WalkPathExecutorActions.isState(this, controls, floatVal, vec); }
   WalkPathModels.ExtendedStateData resolveTargetAlt(WalkPathParkour parkour) { return WalkPathExecutorSteps.resolveTargetAlt(this, parkour); }
   public static MovementInputDriver.Intent valueWithDefaults(MovementInputDriver.Intent intent, float floatVal, int idx, float factor, int index, Object obj) { return WalkPathExecutorActions.valueWithDefaults(intent, floatVal, idx, factor, index, obj); }
   public static MovementInputDriver.Intent invokeWithDefaultsPrimary(
      WalkPathExecutor walkPathExecutor,
      MovementInputDriver movementInputDriver,
      PlayerPhysicsSimulator playerPhysicsSimulator,
      int idx,
      PathLookController pathLookController,
      boolean flag,
      Float floatVal,
      boolean enabled,
      Vec3 vec,
      Float factor,
      int index,
      Vec3 vec2,
      int nextIndex,
      Object obj
   ) { return WalkPathExecutorActions.invokeWithDefaultsPrimary(walkPathExecutor, movementInputDriver, playerPhysicsSimulator, idx, pathLookController, flag, floatVal, enabled, vec, factor, index, vec2, nextIndex, obj); }

   static final WalkPathModels.PositionEntry computeFactor(float floatVal, WalkPathExecutor walkPathExecutor, PlayerPhysicsSimulator playerPhysicsSimulator, double doubleVal) { return WalkPathExecutorActions.computeFactor(floatVal, walkPathExecutor, playerPhysicsSimulator, doubleVal); }
   WalkPathModels.SecondaryPositionEntry resolvePlayerPhysicsSimulatorAlt(PlayerPhysicsSimulator playerPhysicsSimulator, int idx, WalkPathModels.AlternateStateData alternateStateData, boolean flag, boolean enabled) { return WalkPathExecutorSolver.resolvePlayerPhysicsSimulatorAlt(this, playerPhysicsSimulator, idx, alternateStateData, flag, enabled); }
   RouteJump resolveCountFallback(int idx) { return WalkPathExecutorSolver.resolveCountFallback(this, idx); }
   void resetText(String str) { WalkPathExecutorHelpers.resetText(this, str); }
   public static final PathLookController accessAlternateClientClass(WalkPathExecutor walkPathExecutor) {
      return walkPathExecutor.alternateClientClass;
   }

   public final boolean isStateDirect() { return WalkPathExecutorSolver.isStateDirect(this); }
   long resolveTimestamp() {
      return this.resolvedEnabled
         ? (long)((double)12000000L * this.internalDistance)
         : (long)(RangesKt.coerceIn(PathfindingSettingsFeature.INSTANCE.getPredictionBudget().doubleValue(), 0.5, 5.0) * (double)1000000);
   }

   void processPlayerPhysicsSimulatorAlt(PlayerPhysicsSimulator playerPhysicsSimulator, MovementInputDriver movementInputDriver) {
      playerPhysicsSimulator.setFactor(movementInputDriver.getFallbackFactor());
      playerPhysicsSimulator.setPrimaryFactor(movementInputDriver.getExtendedFactor());
   }

   boolean isPlayerPhysicsSimulatorPrimary(PlayerPhysicsSimulator playerPhysicsSimulator) {
      return this.internalEnabled && playerPhysicsSimulator.getActiveEnabledComponent() && (playerPhysicsSimulator.isPendingEnabled() || playerPhysicsSimulator.isStateInternal());
   }

   static final boolean isWalkPathExecutorAlt(WalkPathExecutor walkPathExecutor, WalkPathCandidate candidate) { return WalkPathExecutorSolver.isWalkPathExecutorAlt(walkPathExecutor, candidate); }

   static final WalkPathModels.Act resolveEntries(ArrayList list, WalkPathExecutor walkPathExecutor, WalkPathParkour parkour, int idx) {
      while (list.size() <= idx) { list.add(walkPathExecutor.resolveTargetAlt(parkour, list.size())); }

      return (WalkPathModels.Act)list.get(idx);
   }

   void processTargetSecondary() { WalkPathExecutorHelpers.processTargetSecondary(this); }
   WalkSessionContext resolveWalkConfigPrimary(WalkSessionContext walkSessionContext) { return WalkPathExecutorActions.resolveWalkConfigPrimary(this, walkSessionContext); }
   void processTargetAlternate() { WalkPathExecutorSolver.processTargetAlternate(this); }
   public static final boolean isBooleanRef(BooleanRef booleanRef, IntRef intRef, long longVal, PlayerPhysicsSimulator playerPhysicsSimulator, WalkPathExecutor walkPathExecutor, int idx, Vec3 vec) { return WalkPathExecutorSolver.isBooleanRef(booleanRef, intRef, longVal, playerPhysicsSimulator, walkPathExecutor, idx, vec); }
   boolean hasCountSecondary(int idx) { return WalkPathExecutorHelpers.hasCountSecondary(this, idx); }
   public static final WalkPathModels.ExtendedStateData resolveWalkPathExecutorSecondary(WalkPathExecutor walkPathExecutor, WalkPathParkour parkour) { return walkPathExecutor.resolveTargetAlt(parkour); }
   boolean isStatePrimary(RouteJump routeJump) {
      double value2 = Math.toRadians((double)routeJump.getJump().getYaw());
      Vec3 vec = this.secondaryClientClass.waypointAt(routeJump.getLaunch()).subtract(routeJump.getJump().getTakeoff());
      return Math.abs(vec.x * Math.cos(value2) + vec.z * Math.sin(value2)) >= 0.3;
   }

   static final WalkPathCandidate resolveTarget(
      AlternatePositionEntry alternatePositionEntry,
      boolean flag,
      Double doubleVal,
      WalkPathExecutor walkPathExecutor,
      int idx,
      int index,
      ObjectRef objectRef,
      WalkPathParkour parkour,
      BooleanRef booleanRef,
      WalkPathParkour parkour2
   ) { return WalkPathExecutorActions.resolveTarget(alternatePositionEntry, flag, doubleVal, walkPathExecutor, idx, index, objectRef, parkour, booleanRef, parkour2); }
   WalkPathExecutor.Controls resolvePlayerPhysicsSimulatorAlt(PlayerPhysicsSimulator playerPhysicsSimulator, int idx, boolean flag) { return WalkPathExecutorHelpers.resolvePlayerPhysicsSimulatorAlt(this, playerPhysicsSimulator, idx, flag); }
   boolean isPlayerPhysicsSimulatorAlternateAlt(PlayerPhysicsSimulator playerPhysicsSimulator, ParkourJump parkourJump) { return WalkPathExecutorActions.isPlayerPhysicsSimulatorAlternateAlt(this, playerPhysicsSimulator, parkourJump); }
   public static final PredictiveRoute accessSecondaryClientClass(WalkPathExecutor walkPathExecutor) {
      return walkPathExecutor.secondaryClientClass;
   }

   public static final Double accessPrimaryValue(WalkPathExecutor walkPathExecutor) {
      return walkPathExecutor.primaryValue;
   }

   boolean isStateSecondary(RouteJump routeJump) { return WalkPathExecutorSolver.isStateSecondary(this, routeJump); }
   public final int getPrimaryCount() {
      return this.primaryCount;
   }

   WalkPathModels.SecondaryMode resolveTargetPrimary() { return WalkPathExecutorHelpers.resolveTargetPrimary(this); }
   public static WalkPathExecutor.Controls valueWithDefaults(
      WalkPathExecutor walkPathExecutor, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, WalkPathParkour parkour, Vec3 vec, WalkPathExecutor.Controls controls, float floatVal, int index, Object obj
   ) { return WalkPathExecutorSolver.valueWithDefaults(walkPathExecutor, playerPhysicsSimulator, idx, parkour, vec, controls, floatVal, index, obj); }
   public final boolean isStateCached() { return WalkPathExecutorSolver.isStateCached(this); }
   boolean isStateAlt(ParkourJump parkourJump, int idx) { return WalkPathExecutorActions.isStateAlt(this, parkourJump, idx); }
   void processPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator) { WalkPathExecutorActions.processPlayerPhysicsSimulator(this, playerPhysicsSimulator); }
   void processPlayerPhysicsSimulatorPrimary(PlayerPhysicsSimulator playerPhysicsSimulator, int idx) { WalkPathExecutorActions.processPlayerPhysicsSimulatorPrimary(this, playerPhysicsSimulator, idx); }
   WalkPathExecutor.Controls createTargetPrimary() {
      return new WalkPathExecutor.Controls(this.walkConfig.getComponent().getWalk().isContinueSneakWhenDone() || this.isPlayerPhysicsSimulator(this.walkConfig.getSimPlayerState()));
   }

   public static void invokeWithDefaultsExtra(WalkPathExecutor walkPathExecutor, boolean flag, PlayerPhysicsSimulator playerPhysicsSimulator, int idx, Object obj) { WalkPathExecutorActions.invokeWithDefaultsExtra(walkPathExecutor, flag, playerPhysicsSimulator, idx, obj); }














   public static final class Controls {
      public final int forward;
      public final int strafe;
      public final boolean jump;
      public final boolean sneak;
      public final boolean sprint;
      public final boolean closeSprintWindow;

      public final boolean isJump() {
         return this.jump;
      }

      public final void processTarget() {
         MovementController.OverrideClientInput.INSTANCE
            .setOverrides(
               this.forward > 0 || this.closeSprintWindow, this.forward < 0 || this.closeSprintWindow, this.strafe > 0, this.strafe < 0, this.jump, this.sneak, this.sprint
            );
      }

      public final void applyPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator) {
         playerPhysicsSimulator.setSecondaryFactor((float)this.forward);
         playerPhysicsSimulator.setAlternateFactor((float)this.strafe);
         playerPhysicsSimulator.setFallbackEnabled(this.forward < 0 || this.closeSprintWindow);
         playerPhysicsSimulator.setExtendedEnabled(this.jump);
         playerPhysicsSimulator.setDirectEnabled(this.sneak);
         if (playerPhysicsSimulator.isCachedEnabled()) { playerPhysicsSimulator.setResolvedEnabled(this.sprint); } else { playerPhysicsSimulator.setInternalEnabled(this.sprint); }
      }

      public final int getStrafe() {
         return this.strafe;
      }

      public final boolean isSprint() {
         return this.sprint;
      }

      public Controls(int forward2, int strafe2, boolean jump2, boolean sneak2, boolean sprint2, boolean closeSprintWindow2) {
         this.forward = forward2;
         this.strafe = strafe2;
         this.jump = jump2;
         this.sneak = sneak2;
         this.sprint = sprint2;
         this.closeSprintWindow = closeSprintWindow2;
      }

      public Controls(int idx, int strafe, boolean flag, boolean sneak, boolean sprint, boolean closeSprintWindow, int defaultMask, DefaultConstructorMarker defaultMarker) {
         if ((defaultMask & 1) != 0) {
            idx = 0;
         }

         if ((defaultMask & 2) != 0) {
            strafe = 0;
         }

         if ((defaultMask & 4) != 0) {
            flag = false;
         }

         if ((defaultMask & 8) != 0) {
            sneak = false;
         }

         if ((defaultMask & 16) != 0) {
            sprint = false;
         }

         if ((defaultMask & 32) != 0) {
            closeSprintWindow = false;
         }

         this(idx, strafe, flag, sneak, sprint, closeSprintWindow);
      }

      public Controls() {
         this(0, 0, false, false, false, false, 63, null);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof WalkPathExecutor.Controls)) {
            return false;
         } else {
            WalkPathExecutor.Controls controls = (WalkPathExecutor.Controls)other;
            if (this.forward != controls.forward) {
               return false;
            } else if (this.strafe != controls.strafe) {
               return false;
            } else if (this.jump != controls.jump) {
               return false;
            } else if (this.sneak != controls.sneak) {
               return false;
            } else {
               return !(this.sprint != controls.sprint) && (this.closeSprintWindow == controls.closeSprintWindow);
            }
         }
      }

      @Override
      public String toString() {
         boolean closeSprintWindow2 = this.closeSprintWindow;
         boolean sprint2 = this.sprint;
         boolean sneak2 = this.sneak;
         boolean jump2 = this.jump;
         int strafe2 = this.strafe;
         int forward2 = this.forward;
         return "Controls(forward=" + forward2 + ", strafe=" + strafe2 + ", jump=" + jump2 + ", sneak=" + sneak2 + ", sprint=" + sprint2 + ", closeSprintWindow=" + closeSprintWindow2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.forward);
         idx = idx * 31 + Integer.hashCode(this.strafe);
         idx = idx * 31 + Boolean.hashCode(this.jump);
         idx = idx * 31 + Boolean.hashCode(this.sneak);
         idx = idx * 31 + Boolean.hashCode(this.sprint);
         return idx * 31 + Boolean.hashCode(this.closeSprintWindow);
      }

      public final boolean isSneak() {
         return this.sneak;
      }

      public final WalkPathExecutor.Controls resolvePlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator) {
         return this.forward == 0 && !this.sneak && playerPhysicsSimulator.isCachedEnabled() && !playerPhysicsSimulator.isStatePrimary() && playerPhysicsSimulator.getPrimaryCount() > 2
            ? copyWithDefaults(this, 0, 0, false, false, false, true, 31, null)
            : this;
      }

      public final WalkPathExecutor.Controls resolvePlayerPhysicsSimulatorPrimary(PlayerPhysicsSimulator playerPhysicsSimulator) {
         return this.jump && playerPhysicsSimulator.isStateFallback() ? copyWithDefaults(this, 0, 0, false, false, false, false, 59, null) : this;
      }

      public static WalkPathExecutor.Controls copyWithDefaults(
         WalkPathExecutor.Controls controls, int idx, int strafe, boolean flag, boolean sneak, boolean sprint, boolean closeSprintWindow, int defaultMask, Object obj
      ) {
         if ((defaultMask & 1) != 0) {
            idx = controls.forward;
         }

         if ((defaultMask & 2) != 0) {
            strafe = controls.strafe;
         }

         if ((defaultMask & 4) != 0) {
            flag = controls.jump;
         }

         if ((defaultMask & 8) != 0) {
            sneak = controls.sneak;
         }

         if ((defaultMask & 16) != 0) {
            sprint = controls.sprint;
         }

         if ((defaultMask & 32) != 0) {
            closeSprintWindow = controls.closeSprintWindow;
         }

         return controls.createCount(idx, strafe, flag, sneak, sprint, closeSprintWindow);
      }

      public final int getForward() {
         return this.forward;
      }

      public final WalkPathExecutor.Controls createCount(int idx, int index, boolean flag, boolean enabled, boolean nextEnabled, boolean altEnabled) {
         return new WalkPathExecutor.Controls(idx, index, flag, enabled, nextEnabled, altEnabled);
      }
   
      public Controls(int idx, int strafe) {
         this(idx, strafe, false, false, false, false, 60, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Controls(int idx, int strafe, boolean flag) {
         this(idx, strafe, false, false, flag, false, 44, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Controls(boolean flag) {
         this(0, 0, false, flag, false, false, 55, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Controls(int idx, int strafe, boolean flag, boolean sneak) {
         this(idx, strafe, flag, false, sneak, false, 40, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Controls(int idx, boolean flag) {
         this(idx, 0, false, false, flag, false, 46, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Controls(int idx) {
         this(idx, 0, false, false, false, false, 62, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Controls(int idx, int strafe, boolean flag, boolean sneak, boolean sprint) {
         this(idx, strafe, flag, sneak, sprint, false, 32, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Controls(boolean flag, boolean enabled) {
         this(0, 0, flag, enabled, false, false, 51, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Controls(int idx, boolean flag, boolean jump) {
         this(idx, 0, flag, false, jump, false, 42, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Controls(boolean flag, boolean enabled, boolean jump) {
         this(0, 0, flag, enabled, jump, false, 35, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Controls(int idx, boolean flag, boolean jump, boolean sneak) {
         this(idx, 0, flag, jump, sneak, false, 34, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}





   public static final class CameraState {
      public final MovementInputDriver rotation;
      public final PathLookController attention;
      @JvmField
      public static final int COUNT = PathLookController.COMPOSE_STABILITY | MovementInputDriver.COUNT;

      public CameraState(MovementInputDriver rotation2, PathLookController attention2) {
         this.rotation = rotation2;
         this.attention = attention2;
      }

      public final MovementInputDriver getRotation() {
         return this.rotation;
      }

      public final PathLookController getAttention() {
         return this.attention;
      }

      @Override
      public String toString() {
         return "CameraState(rotation=" + this.rotation + ", attention=" + this.attention + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.rotation.hashCode();
         return idx * 31 + this.attention.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof WalkPathExecutor.CameraState)) {
            return false;
         } else {
            WalkPathExecutor.CameraState cameraState = (WalkPathExecutor.CameraState)other;
            return (Objects.equals(this.rotation, cameraState.rotation)) && (Objects.equals(this.attention, cameraState.attention));
         }
      }
   }




   

















   public final static class WalkPlannerExecutor {
      public static final WalkPathExecutor.WalkPlannerExecutor INSTANCE = new WalkPathExecutor.WalkPlannerExecutor();
      public static final ExecutorService workerExecutor = Executors.newSingleThreadExecutor(((java.util.concurrent.ThreadFactory) WalkPathExecutor.WalkPlannerExecutor::resolveNebulaWalk));

      public final Future resolveFuture(Function0 action) { return workerExecutor.submit(((java.util.concurrent.Callable) () -> WalkPathExecutor.WalkPlannerExecutor.resolveActionCallback(action))); }
      public static final Thread resolveNebulaWalk(Runnable task) {
         Thread thread = new Thread(task, "Nebula walk planner");
         thread.setDaemon(true);
         return thread;
      }

      public static final Object resolveActionCallback(Function0 action) { return action.invoke(); }
   }
}
