package zip.nebula.client.feature.slayer;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.collections.GroupingKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.math.MathKt;
import kotlin.random.Random;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.IntRange;
import kotlin.ranges.LongRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.feature.slayer.hud.PowerOrbAreaTracker;
import zip.nebula.client.feature.slayer.inferno.InfernoDodgeController;
import zip.nebula.client.feature.slayer.inferno.InfernoHazardPathfinder;
import zip.nebula.client.feature.slayer.inferno.InfernoMovementSimulator;
import zip.nebula.client.feature.slayer.inferno.InfernoWaitController;
public final class InfernoMover {
   public static final InfernoMover INSTANCE;
   public static final IntRange REACH_TAP_TICKS;
   public static final IntRange DODGE_TAP_TICKS;
   public static final LongRange SETTLE_COOLDOWN_TICKS;
   public static final ClosedFloatingPointRange DEMON_RING_RANGE;
   public static final ClosedFloatingPointRange FORWARD_BAND_RANGE;
   public static final LongRange DEMON_REACTION_TICKS;
   public static final LongRange PIT_REACTION_TICKS;
   public static final List PIT_CARDINAL_RADII;
   public static final List PIT_DIAGONAL_OFFSETS;
   public static final List BURN_ESCAPE_RADII;
   public static final Map DEMON_HITBOX_SIZES;
   public static final WalkPathExecutor.Controls INPUT_BACK;
   public static final WalkPathExecutor.Controls INPUT_LEFT;
   public static final WalkPathExecutor.Controls INPUT_RIGHT;
   public static final WalkPathExecutor.Controls INPUT_FORWARD_LEFT;
   public static final WalkPathExecutor.Controls INPUT_FORWARD_RIGHT;
   public static final List LATERAL_AND_BACK_INPUTS;
   public static final List RETREAT_INPUTS;
   public static final List SNEAK_APPROACH_INPUTS;
   public static final WalkPathExecutor.Controls INPUT_JUMP;
   public static InfernoMover.MovePlan activePlan;
   public static WalkPathExecutor.Controls lastOutputInput;
   public static final HashMap modeCooldowns;
   public static final HashMap lastFailureLogs;
   public static int trackedFocusEntityId;
   public static long focusChangedTick;
   public static long firstFacedFocusTick;
   public static int outOfReachTicks;
   public static int softReachTicks;
   public static int airborneTargetTicks;
   public static double targetHoverOffset;
   public static double targetHeightAboveFloor;
   public static int tooCloseTicks;
   public static long nextJumpAttackTick;
   public static double lastGroundedY;
   public static BlockPos currentPitBlock;
   public static long pitEvadeAtTick;
   public static Map lastDemonPositions;
   public static long spotReadyTick;
   public static long cachedSpotGoalTick;
   public static InfernoMover.SpotGoal cachedSpotGoal;
   public static long reachStalledSinceTick;
   public static final ArrayDeque recentFocusDistances;
   public static boolean tankingCurrentBeam;
   public static float prevPlayerYaw;
   public static float prevPlayerPitch;
   public static double cameraTurnSpeed;

   public final boolean isReachStalled() {
      return activePlan == null && reachStalledSinceTick >= 0L && InfernoBossController.INSTANCE.getTimestamp() - reachStalledSinceTick >= 30L && !this.isFocusApproaching();
   }

   public static final boolean matchesReachPredicate(Function1 callback, InfernoMover.TapCandidate tapCandidate) {
      return (Boolean)callback.invoke(tapCandidate.getEndPosition());
   }

   boolean planReachMove() {
        return InfernoMoverTasks.planReachMove(this);
    }

   public static final boolean improvesSpotGoal(InfernoMover.SpotGoal spotGoal, double doubleVal, InfernoMover.TapCandidate tapCandidate) {
      return (Boolean)spotGoal.getSafetyPredicate().invoke(tapCandidate.getEndPosition()) && ((Number)spotGoal.getErrorDistance().invoke(tapCandidate.getEndPosition())).doubleValue() < doubleVal - 0.3;
   }

   public static final Sequence expandGridRow(LivingEntity livingEntity, int idx) {
      return SequencesKt.map(CollectionsKt.asSequence(new IntRange(-4, 4)), ((kotlin.jvm.functions.Function1) number -> InfernoMover.offsetBlockCenter(livingEntity, idx, KotlinReflectBridge.unboxInt(number))));
   }

   boolean planWalkToBestSpot(InfernoMover.MovePriority movePriority, List list) {
        return InfernoMoverTasks.planWalkToBestSpot(this, movePriority, list);
    }

   boolean commitTapPlan(InfernoMover.MovePriority movePriority, InfernoMover.TapCandidate tapCandidate, String str, InfernoMover.TapGuard tapGuard) {
      if (tapCandidate.isCrossedBeam()) {
         this.markTankingBeam();
      }

      InfernoMover.MovePlan movePlan = new InfernoMover.MovePlan(movePriority, tapCandidate.getTimedInput(), tapGuard);
      String text = tapCandidate.isCrossedBeam() ? ", through the beam" : "";
      return this.activatePlan(movePlan, tapCandidate.getEndPosition(), tapCandidate.getTimedInput() + ", " + str + text);
   }

   List sortEscapeSpots(List list, Function1 callback) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      Vec3 primaryReferencePosition = this.getPrimaryReferencePosition();
      LivingEntity secondaryLivingEntity = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
      double value;
      if (secondaryLivingEntity != null) {
         LivingEntity livingEntity = secondaryLivingEntity;
         value = (double)livingEntity.getBbWidth() / 2.0;
      } else {
         value = 0.3;
      }

      double value2 = value + 2.4;
      Function1 callback2 = vec -> InfernoMover.distanceFromPlayer(player, (Vec3) vec);
      Iterable iterable = list;
      Comparator targetRangeComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Vec3 cmpVec = (Vec3)_cmpA1;
         Comparable cmpComparable = WorldUtils.horizontalDistance(cmpVec, (primaryReferencePosition)) <= (value2) ? 0 : 1;
         cmpVec = (Vec3)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, WorldUtils.horizontalDistance(cmpVec, (primaryReferencePosition)) <= (value2) ? 0 : 1);
      });
      targetRangeComparator = new InfernoMover.EscapeTierComparator(targetRangeComparator, callback);
      targetRangeComparator = new InfernoMover.HalfBlockDistanceComparator(targetRangeComparator, callback2);
      targetRangeComparator = new InfernoMover.OrbDistanceComparator(targetRangeComparator);
      return CollectionsKt.sortedWith(iterable, new InfernoMover.ExactDistanceComparator(targetRangeComparator, callback2));
   }

   InfernoMover.TapCandidate planAroundObstacle(Function1 callback, Function1 callback2, Function0 action) {
      Vec3 vec = InfernoHazardPathfinder.INSTANCE.resolvePosition(this.getReferenceGroundY(), callback);
      if (vec == null) {
         return null;
      } else {
         Vec3 vec2 = vec;
         double horizDist = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), vec2);
         return selectBestCandidateDefault(
            this, (InfernoMover.TapBatch)action.invoke(), ((kotlin.jvm.functions.Function1) tapCandidate -> InfernoMover.stepsCloserToWaypoint(callback2, vec2, horizDist, (InfernoMover.TapCandidate) tapCandidate)), null, ((kotlin.jvm.functions.Function1) tapCandidate -> InfernoMover.distanceToWaypoint(vec2, (InfernoMover.TapCandidate) tapCandidate)), 2, null
         );
      }
   }

   boolean isTargetInReachFromPlayer(LivingEntity livingEntity) {
      return this.isInReachWithSight(livingEntity, MinecraftAccessor.getPlayer().position());
   }

   public static final double scoreSneakCandidate(Function1 callback, InfernoMover.TapCandidate tapCandidate) {
      return ((Number)callback.invoke(tapCandidate.getEndPosition())).doubleValue();
   }

   WalkPathExecutor.Controls createForwardInput() {
      return new WalkPathExecutor.Controls(1, this.shouldSprint());
   }

   String formatTargetTelemetry(LivingEntity livingEntity) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      double value = NebulaRuntime.computeDistance(targetHeightAboveFloor, 1);
      double value2 = NebulaRuntime.computeDistance(livingEntity.getY() - player.getY(), 1);
      double value3 = NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(player.position(), livingEntity.position()), 1);
      double value4 = NebulaRuntime.computeDistance(Math.hypot(player.getDeltaMovement().x, player.getDeltaMovement().z), 2);
      double value5 = value3;
      double value6 = value2;
      double value7 = value;
      return "up " + value7 + ", dy " + value6 + ", flat " + value5 + ", v " + value4;
   }

   boolean hasLineOfSightToEntity(Vec3 vec, LivingEntity livingEntity) {
      return this.hasMeleeSightToBox(vec, livingEntity.getBoundingBox());
   }

   public final WalkPathExecutor.Controls tickAndComputeInput() {
        return InfernoMoverTasks.tickAndComputeInput(this);
    }

   AABB buildDemonHitbox(Vec3 vec, double doubleVal, InfernoBossController.QuaziiKind quaziiKind) {
      Pair value = (Pair)MapsKt.getValue(DEMON_HITBOX_SIZES, quaziiKind);
      double value2 = ((Number)value.component1()).doubleValue();
      double value3 = ((Number)value.component2()).doubleValue();
      return new AABB(vec.x - value2 / (double)2, doubleVal, vec.z - value2 / (double)2, vec.x + value2 / (double)2, doubleVal + value3, vec.z + value2 / (double)2);
   }

   boolean isDiagonalBlockAlignment(Vec3 vec, Vec3 vec2) {
      return Math.abs(vec.x - vec2.x) < 1.2 && vec.x < vec2.x == vec.z < vec2.z;
   }

   public static final InfernoMover.TapGuard createReachGuard(Function1 callback, Function1 callback2, LivingEntity livingEntity, InfernoMover.TapCandidate tapCandidate) {
      return new InfernoMover.TapGuard(callback, callback2, ((kotlin.jvm.functions.Function0) () -> InfernoMover.canContinueForwardTap(tapCandidate, livingEntity)));
   }

   static final double distanceOutsideForwardBand(Vec3 vec, Vec3 vec2, Vec3 vec3) {
      double value = (vec3.x - vec.x) * vec2.x + (vec3.z - vec.z) * vec2.z;
      double value2 = (vec3.z - vec.z) * vec2.x - (vec3.x - vec.x) * vec2.z;
      return Math.hypot(
         RangesKt.coerceAtLeast(
            Math.max(((Number)FORWARD_BAND_RANGE.getStart()).doubleValue() - value, value - ((Number)FORWARD_BAND_RANGE.getEndInclusive()).doubleValue()), 0.0
         ),
         RangesKt.coerceAtLeast(Math.abs(value2) - 1.2, 0.0)
      );
   }

   public static InfernoMover.TapCandidate selectBestCandidateDefault(InfernoMover infernoMover, InfernoMover.TapBatch tapBatch, Function1 callback, Function1 callback2, Function1 callback3, int idx, Object obj) {
      if ((idx & 2) != 0) {
         callback2 = ((kotlin.jvm.functions.Function1) tapCandidate -> InfernoMover.zeroPrimaryScore((InfernoMover.TapCandidate) tapCandidate));
      }

      if ((idx & 4) != 0) {
         callback3 = ((kotlin.jvm.functions.Function1) tapCandidate -> InfernoMover.zeroSecondaryScore((InfernoMover.TapCandidate) tapCandidate));
      }

      return infernoMover.selectBestCandidate(tapBatch, callback, callback2, callback3);
   }

   public final boolean isWithinMeleeRange(Vec3 vec) {
      LivingEntity secondaryLivingEntity = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
      boolean flag;
      if (secondaryLivingEntity != null) {
         LivingEntity livingEntity = secondaryLivingEntity;
         flag = INSTANCE.distanceToEntityBox(livingEntity, vec.add(0.0, 1.62, 0.0)) <= 3.0;
      } else {
         flag = true;
      }

      return flag;
   }

   boolean isModeOffCooldown(InfernoMover.MovePriority movePriority) {
      Long val = (Long)modeCooldowns.get(movePriority);
      return (val != null ? val : 0L) <= InfernoBossController.INSTANCE.getTimestamp();
   }

   boolean isTargetAirborneLong() {
      return airborneTargetTicks > 15;
   }

   public final boolean isFocusStagnant() {
      return !this.isFocusApproaching() && InfernoBossController.INSTANCE.getTimestamp() - focusChangedTick >= 20L;
   }

   public final boolean canHitInIdealRange(LivingEntity livingEntity) {
      return distanceToEntityBoxDefault(this, livingEntity, null, 2, null) <= 3.0 && this.hasLineOfSightToEntity(MinecraftAccessor.getPlayer().getEyePosition(), livingEntity);
   }

   public final void reset() {
      activePlan = null;
      lastOutputInput = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
      modeCooldowns.clear();
      lastFailureLogs.clear();
      trackedFocusEntityId = -1;
      focusChangedTick = 0L;
      firstFacedFocusTick = -1L;
      outOfReachTicks = 0;
      softReachTicks = 0;
      airborneTargetTicks = 0;
      tooCloseTicks = 0;
      targetHoverOffset = 0.0;
      nextJumpAttackTick = 0L;
      currentPitBlock = null;
      pitEvadeAtTick = 0L;
      lastDemonPositions = null;
      spotReadyTick = -1L;
      cachedSpotGoalTick = -1L;
      cachedSpotGoal = null;
      reachStalledSinceTick = -1L;
      recentFocusDistances.clear();
      tankingCurrentBeam = false;
      prevPlayerYaw = Float.NaN;
      cameraTurnSpeed = 0.0;
      InfernoWaitController.INSTANCE.updateSecondaryEntry();
   }

   public static final CharSequence formatWalkFailureCount(Entry entry) {
      return entry.getKey() + " " + entry.getValue();
   }

   boolean shouldSprint() {
      LivingEntity secondaryLivingEntity = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
      boolean flag;
      if (secondaryLivingEntity != null) {
         LivingEntity livingEntity = secondaryLivingEntity;
         flag = distanceToEntityBoxDefault(INSTANCE, livingEntity, null, 2, null) > 6.0;
      } else {
         flag = true;
      }

      return flag;
   }

   String checkTapInterruption(InfernoMover.MovePlan movePlan, InfernoMover.TimedInput timedInput) {
        return InfernoMoverTasks.checkTapInterruption(this, movePlan, timedInput);
    }

   public static final InfernoMover.TapBatch returnExistingBatch(InfernoMover.TapBatch tapBatch) {
      return tapBatch;
   }


   public final Vec3 findSafeMeleeStandSpot(LivingEntity livingEntity) {
        return InfernoMoverTasks.findSafeMeleeStandSpot(this, livingEntity);
    }

   WalkPathExecutor.Controls stepHopPlan(InfernoMover.MovePlan movePlan) {
      boolean isSecondaryEntry = InfernoWaitController.INSTANCE.isSecondaryEntry();
      WalkPathExecutor.Controls controls = InfernoWaitController.INSTANCE.resolveSecondaryEntry(this.getLookAnchorPosition());
      if (controls == null) {
         if (isSecondaryEntry) {
            modeCooldowns.put(InfernoMover.MovePriority.HOP, InfernoBossController.INSTANCE.getTimestamp() + 10L);
            modeCooldowns.put(InfernoMover.MovePriority.BEAM, InfernoBossController.INSTANCE.getTimestamp() + 10L);
            this.endPlan(movePlan, "landed");
         } else {
            this.dropPlanWithCooldown(movePlan, "no hop");
         }

         return this.computeIdleInput();
      } else if (Objects.equals(controls, InfernoWaitController.INSTANCE.getEntry())) {
         return this.computeIdleInput();
      } else {
         lastOutputInput = controls;
         return controls;
      }
   }

   List getForwardTapInputs() {
      WalkPathExecutor.Controls[] controlsArr = new WalkPathExecutor.Controls[]{this.createForwardInput(), INPUT_FORWARD_LEFT, INPUT_FORWARD_RIGHT};
      return CollectionsKt.listOf(controlsArr);
   }

   boolean planBackoffMove() {
        return InfernoMoverTasks.planBackoffMove(this);
    }

   boolean allowsBeamTanking(InfernoMover.MovePriority movePriority) {
      return movePriority == InfernoMover.MovePriority.REACH || !InfernoSlayerFeature.INSTANCE.getDodgeBeam();
   }

   List buildTimedInputs(List list, IntRange intRange, boolean flag) {
        return InfernoMoverTasks.buildTimedInputs(this, list, intRange, flag);
    }

   public static final double horizontalDistanceToEntity(LivingEntity livingEntity, Vec3 vec) {
      return WorldUtils.horizontalDistance(vec, livingEntity.position());
   }

   WalkPathExecutor.Controls stepTapPlan(InfernoMover.MovePlan movePlan, InfernoMover.TimedInput timedInput) {
        return InfernoMoverTasks.stepTapPlan(this, movePlan, timedInput);
    }

   static final boolean isSafeDemonPosition(AABB bounds, Vec3 vec, Vec3 vec2) {
      return INSTANCE.checkDemonSpotSafety(vec2, bounds, vec);
   }

   List collectBurnEscapeSpots() {
      double value = MinecraftAccessor.getPlayer().isInLava() ? 1.0 : 0.0;
      Iterable iterable = BURN_ESCAPE_RADII;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         double value2 = ((Number)item).doubleValue();
         Iterable iterable2 = INSTANCE.sampleRingSpots(MinecraftAccessor.getPlayer().position(), value2, value);
         CollectionsKt.addAll(list, iterable2);
      }

      return (List)list;
   }

   List collectPitEscapeSpots() {
      BlockPos pos = InfernoHazardTracker.INSTANCE.resolveBlockPos(MinecraftAccessor.getPlayer().getBoundingBox());
      if (pos == null) {
         return CollectionsKt.emptyList();
      } else {
         BlockPos pos2 = pos;
         pos = InfernoHazardTracker.INSTANCE.resolveBlockPos(pos2.getX(), pos2.getZ());
         if (pos == null) {
            pos = pos2;
         }

         BlockPos pos3 = pos;
         double value = (double)pos3.getX() + 0.5;
         double value2 = (double)pos3.getZ() + 0.5;
         Iterable iterable = PIT_CARDINAL_RADII;
         Collection list = new ArrayList();

         for (Object item : iterable) {
            double value3 = ((Number)item).doubleValue();
            Pair[] pairs = new Pair[]{TuplesKt.to(value3, 0.0), TuplesKt.to(-value3, 0.0), TuplesKt.to(0.0, value3), TuplesKt.to(0.0, -value3)};
            Iterable iterable2 = CollectionsKt.listOf(pairs);
            CollectionsKt.addAll(list, iterable2);
         }

         List list2 = CollectionsKt.plus((List)list, PIT_DIAGONAL_OFFSETS);
         Iterable iterable3 = list2;
         Collection list3 = new ArrayList();

         for (Object item2 : iterable3) {
            Pair pair = (Pair)item2;
            double value4 = ((Number)pair.component1()).doubleValue();
            double value5 = ((Number)pair.component2()).doubleValue();
            Vec3 vec2 = resolveSpotAtDefault(INSTANCE, value + value4, value2 + value5, 0.0, 4, null);
            if (vec2 != null) {
               Vec3 vec3 = vec2;
               list3.add(vec3);
            }
         }

         List list4 = (List)list3;
         InfernoMover.SpotGoal spotGoal = this.computeNativeSpotGoal(false);
         return this.sortEscapeSpots(list4, ((kotlin.jvm.functions.Function1) vec -> InfernoMover.scorePitEscapeTier(spotGoal, value, value2, (Vec3) vec)));
      }
   }

   public static final double zeroPrimaryScore(InfernoMover.TapCandidate tapCandidate) {
      return 0.0;
   }

   public static Vec3 resolveSpotAtDefault(InfernoMover infernoMover, double doubleVal, double doubleVal2, double doubleVal3, int idx, Object obj) {
      if ((idx & 4) != 0) {
         doubleVal3 = 0.0;
      }

      return infernoMover.resolveSpotAt(doubleVal, doubleVal2, doubleVal3);
   }

   public static final boolean canContinueForwardTap(InfernoMover.TapCandidate tapCandidate, LivingEntity livingEntity) {
      return tapCandidate.getTimedInput().getInput().getStrafe() == 0 && INSTANCE.isFacingEntity(livingEntity);
   }

   public static final double scoreFallbackReachCandidate(Function1 callback, InfernoMover.TapCandidate tapCandidate) {
      return ((Number)callback.invoke(tapCandidate.getEndPosition())).doubleValue();
   }

   boolean planHopOverBeam() {
      InfernoWaitController.MarginState marginState = InfernoWaitController.INSTANCE.resolveTimestamp(this.getLookAnchorPosition());
      if (marginState != null) {
         InfernoWaitController.MarginState marginState2 = marginState;
         marginState = marginState2.isSecondaryEnabled() ? marginState2 : null;
      } else {
         marginState = null;
      }

      InfernoWaitController.MarginState marginState3 = marginState;
      if (marginState3 == null) {
         modeCooldowns.put(InfernoMover.MovePriority.HOP, InfernoBossController.INSTANCE.getTimestamp() + this.getModeCooldownTicks(InfernoMover.MovePriority.HOP));
         return false;
      } else {
         return this.activatePlan(new InfernoMover.MovePlan(InfernoMover.MovePriority.HOP), marginState3.getPosition(), marginState3.getText());
      }
   }

   boolean isFacingEntity(LivingEntity livingEntity) {
      return Math.abs(
            Mth.wrapDegrees(
               Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity.getBoundingBox().getCenter(), null, 2, null).getYaw()
                  - MinecraftAccessor.getPlayer().getYRot()
            )
         )
         <= 25.0F;
   }

   void updateTickTelemetry() {
        InfernoMoverTasks.updateTickTelemetry(this);
    }

   boolean isStandingInFireOrLava() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      return InfernoHazardTracker.INSTANCE.isBoundingBox(player.getBoundingBox())
         || player.isInLava()
         || MinecraftAccessor.getLevel().getBlockState(BlockPos.containing(player.position())).getBlock() instanceof BaseFireBlock;
   }

   InfernoMover.TapCandidate selectBestCandidate(InfernoMover.TapBatch tapBatch, Function1 callback, Function1 callback2, Function1 callback3) {
        return InfernoMoverTasks.selectBestCandidate(this, tapBatch, callback, callback2, callback3);
    }

   double keepsTarget(InfernoMover.TapCandidate tapCandidate) {
      LivingEntity secondaryLivingEntity = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
      boolean flag;
      if (secondaryLivingEntity != null) {
         LivingEntity livingEntity = secondaryLivingEntity;
         flag = INSTANCE.isInReachWithSight(livingEntity, tapCandidate.getEndPosition());
      } else {
         flag = false;
      }

      return flag ? 0.0 : 1.0;
   }

   boolean isInReachWithSight(LivingEntity livingEntity, Vec3 vec) {
      Vec3 vec2 = vec.add(0.0, 1.62, 0.0);
      return INSTANCE.distanceToEntityBox(livingEntity, vec2) <= 4.5 && INSTANCE.hasLineOfSightToEntity(vec2, livingEntity);
   }

   public static int ticksUntilBeamHitDefault(InfernoMover infernoMover, AABB bounds, int idx, boolean flag, int index, Object obj) {
      if ((index & 4) != 0) {
         flag = true;
      }

      return infernoMover.ticksUntilBeamHit(bounds, idx, flag);
   }

   InfernoMover.SpotGoal computeSkipGrappleGoal() {
      Function1 callback = vec -> InfernoMover.isSafeFromRedZone((Vec3) vec);
      Vec3 vecPrimary = BlazeSlayerInfernoSkipper.INSTANCE.getVecPrimary();
      if (vecPrimary != null) {
         Vec3 vec2 = vecPrimary;
         return new InfernoMover.SpotGoal(((kotlin.jvm.functions.Function1) vec -> InfernoMover.distanceFromSkipSpot(vec2, (Vec3) vec)), callback, "demon skip spot");
      } else {
         LivingEntity entity = BlazeSlayerInfernoSkipper.INSTANCE.getEntity();
         if (entity == null) {
            return null;
         } else {
            LivingEntity livingEntity = entity;
            Function1 callback2 = vec -> InfernoMover.hasDirectSightToFrozenBlaze(livingEntity, (Vec3) vec);
            return new InfernoMover.SpotGoal(
               ((kotlin.jvm.functions.Function1) vec -> InfernoMover.excessReachDistance(livingEntity, (Vec3) vec)), ((kotlin.jvm.functions.Function1) vec -> InfernoMover.combineSpotPredicates(callback, callback2, (Vec3) vec)), "in reach and in sight of the frozen blaze"
            );
         }
      }
   }

   boolean planSpotPositioning() {
        return InfernoMoverTasks.planSpotPositioning(this);
    }

   public static final AABB getAdjustedTargetBox(LivingEntity livingEntity) {
      return livingEntity.getBoundingBox().move(0.0, -targetHoverOffset, 0.0);
   }

   boolean canTankOutcome(InfernoMover.MovePriority movePriority, InfernoMovementSimulator.SimulationOutcome simulationOutcome) {
      return switch (movePriority) {
         case PIT -> simulationOutcome.isAvoidableHazard();
         case BURN -> Objects.equals(simulationOutcome.getFailureReason(), "beam");
         default -> false;
      };
   }

   public static final Vec3 projectGridPointToFloor(LivingEntity livingEntity, Pair pair) {
      double value = ((Number)pair.component1()).doubleValue();
      double value2 = ((Number)pair.component2()).doubleValue();
      Double value3 = InfernoMovementSimulator.INSTANCE.findStandableFloorY(value, value2, livingEntity.getY() + 1.0, 2.5);
      Vec3 vec;
      if (value3 != null) {
         double value4 = value3.doubleValue();
         vec = new Vec3(value, value4, value2);
      } else {
         vec = null;
      }

      return vec;
   }

   Vec3 getLookAnchorPosition() {
      Vec3 vec = BlazeSlayerInfernoSkipper.INSTANCE.getVec();
      if (vec == null) {
         label21: {
            LivingEntity secondaryLivingEntity = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
            if (secondaryLivingEntity != null) {
               AABB boundingBox = secondaryLivingEntity.getBoundingBox();
               if (boundingBox != null) {
                  vec = boundingBox.getCenter();
                  break label21;
               }
            }

            vec = null;
         }

         if (vec == null) {
            vec = InfernoDodgeController.INSTANCE.getPosition();
         }
      }

      return vec;
   }

   void dropPlanWithCooldown(InfernoMover.MovePlan movePlan, String str) {
      modeCooldowns.put(movePlan.getPriority(), InfernoBossController.INSTANCE.getTimestamp() + this.getModeCooldownTicks(movePlan.getPriority()));
      this.endPlan(movePlan, "dropped (" + str + ")");
   }

   boolean recordTapFailure(InfernoMover.MovePriority movePriority, InfernoMover.TapBatch tapBatch) {
      modeCooldowns.put(movePriority, InfernoBossController.INSTANCE.getTimestamp() + this.getModeCooldownTicks(movePriority));
      if (movePriority == InfernoMover.MovePriority.REACH && reachStalledSinceTick < 0L) {
         reachStalledSinceTick = InfernoBossController.INSTANCE.getTimestamp();
      }

      Collection failures = tapBatch.getFailures();
      int count = tapBatch.getCandidates().size();
      Collection collection = failures;
      ArrayList list = new ArrayList(count);

      for (int i = 0; i < count; i++) {
         list.add("goal");
      }

      List list2 = CollectionsKt.plus(collection, list);
      Iterable iterable = list2;
      this.logUniqueFailure(
         movePriority,
         "tap",
         KotlinStdlib.joinToString(GroupingKt.eachCount(new InfernoMover.FailureReasonGrouping(iterable)).entrySet(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) entry -> InfernoMover.formatTapFailureCount((java.util.Map.Entry) entry)), 31)
      );
      return false;
   }

   public static final double distanceFromSkipSpot(Vec3 vec, Vec3 vec2) {
      return RangesKt.coerceAtLeast(WorldUtils.horizontalDistance(vec2, vec) - 0.5, 0.0);
   }

   public static final double distanceFromBackoffEntity(LivingEntity livingEntity, Vec3 vec) {
      return WorldUtils.horizontalDistance(vec, livingEntity.position());
   }

   Double findDemonFloorY(InfernoBossController.QuaziiKind quaziiKind, Vec3 vec) {
      LivingEntity livingEntity = (LivingEntity)InfernoBossController.INSTANCE.getEntries().get(quaziiKind);
      double value = livingEntity != null ? livingEntity.getY() : vec.y + 3.0;
      return InfernoMovementSimulator.INSTANCE.findStandableFloorY(vec.x, vec.z, value, 7.0);
   }

   public static final boolean isIdealReachSpot(Function1 callback, Function1 callback2, double doubleVal, Function0 action, Vec3 vec) {
      return (Boolean)callback.invoke(vec)
         && ((Number)callback2.invoke(vec)).doubleValue() <= doubleVal
         && INSTANCE.hasMeleeSightToBox(vec.add(0.0, 1.62, 0.0), (AABB)action.invoke());
   }

   Vec3 resolveSpotAt(double doubleVal, double doubleVal2, double doubleVal3) {
        return InfernoMoverTasks.resolveSpotAt(this, doubleVal, doubleVal2, doubleVal3);
    }

   int ticksUntilBeamHit(AABB bounds, int idx, boolean flag) {
      Iterable intRange = new IntRange(1, idx);
      Iterator it = intRange.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            int index = ((Number)item).intValue();
            if (!InfernoHazardTracker.INSTANCE.isBoundingBox(bounds, bounds, index, flag)) {
               continue;
            }

            obj = item;
            break;
         }

      return (Integer)obj != null ? (Integer)obj : idx + 1;
   }

   boolean planBeamDodge() {
      InfernoMover.MovePriority BEAM = InfernoMover.MovePriority.BEAM;
      WalkPathExecutor.Controls[] controlsArr = new WalkPathExecutor.Controls[]{INPUT_LEFT, INPUT_RIGHT, INPUT_BACK, this.createForwardInput()};
      InfernoMover.TapBatch tapBatch = this.evaluateTapBatch(BEAM, this.buildTimedInputs(CollectionsKt.listOf(controlsArr), DODGE_TAP_TICKS, true));
      InfernoMover.TapCandidate tapCandidate2 = this.selectBestCandidate(tapBatch, ((kotlin.jvm.functions.Function1) tapCandidate -> InfernoMover.acceptAnyCandidate((InfernoMover.TapCandidate) tapCandidate)), ((kotlin.jvm.functions.Function1) (_a0) -> InfernoMover.keepsTargetBridge((InfernoMover)(this), ((zip.nebula.client.feature.slayer.InfernoMover.TapCandidate) _a0))), ((kotlin.jvm.functions.Function1) (_a0) -> InfernoMover.outsideBridge((InfernoMover)(this), ((zip.nebula.client.feature.slayer.InfernoMover.TapCandidate) _a0))));
      if (tapCandidate2 == null) {
         return this.recordTapFailure(InfernoMover.MovePriority.BEAM, tapBatch);
      } else {
         InfernoMover.TapCandidate tapCandidate3 = tapCandidate2;
         return commitTapPlanDefault(this, InfernoMover.MovePriority.BEAM, tapCandidate3, "clear of the beam", null, 8, null);
      }
   }

   public static boolean commitTapPlanDefault(InfernoMover infernoMover, InfernoMover.MovePriority movePriority, InfernoMover.TapCandidate tapCandidate, String str, InfernoMover.TapGuard tapGuard, int idx, Object obj) {
      if ((idx & 8) != 0) {
         tapGuard = null;
      }

      return infernoMover.commitTapPlan(movePriority, tapCandidate, str, tapGuard);
   }

   public final void updatePitTracking() {
      BlockPos pos = InfernoHazardTracker.INSTANCE.resolveBlockPos(MinecraftAccessor.getPlayer().getBoundingBox());
      if (!Objects.equals(pos, currentPitBlock)) {
         currentPitBlock = pos;
         pitEvadeAtTick = InfernoBossController.INSTANCE.getTimestamp() + RangesKt.random(PIT_REACTION_TICKS, Random.Default);
      }
   }

   List sampleRingSpots(Vec3 vec, double doubleVal, double doubleVal2) {
      Iterable iterable = RangesKt.until(0, 8);
      Collection list = new ArrayList();
      Iterator it = iterable.iterator();

      while (it.hasNext()) {
         int idx = ((IntIterator)it).nextInt();
         double value = Math.toRadians((double)idx * 45.0);
         Vec3 vec2 = INSTANCE.resolveSpotAt(vec.x + Math.cos(value) * doubleVal, vec.z + Math.sin(value) * doubleVal, doubleVal2);
         if (vec2 != null) {
            Vec3 vec3 = vec2;
            list.add(vec3);
         }
      }

      return (List)list;
   }

   InfernoMover.SpotGoal getCachedSpotGoal() {
      if (cachedSpotGoalTick >= 0L && InfernoBossController.INSTANCE.getTimestamp() - cachedSpotGoalTick < 5L) {
         return cachedSpotGoal;
      } else {
         cachedSpotGoalTick = InfernoBossController.INSTANCE.getTimestamp();
         cachedSpotGoal = this.computeNativeSpotGoal(true);
         return cachedSpotGoal;
      }
   }

   void endPlan(InfernoMover.MovePlan movePlan, String str) {
      if (activePlan == movePlan) {
         activePlan = null;
         NebulaChatLogger.logText("Inferno Mover", movePlan.getPriority() + " ended: " + str);
         if (movePlan.getPriority() == InfernoMover.MovePriority.HOP) {
            InfernoWaitController.INSTANCE.updateSecondaryEntry();
         }
      }
   }

   public static final String formatReachLog(Function1 callback, LivingEntity livingEntity, InfernoMover.TapCandidate tapCandidate) {
      double value = NebulaRuntime.computeDistance(((Number)callback.invoke(tapCandidate.getEndPosition())).doubleValue(), 1);
      int id = livingEntity.getId();
      String str = targetHoverOffset > 0.0 ? ", met " + NebulaRuntime.computeDistance(targetHoverOffset, 1) + " lower" : "";
      String text = INSTANCE.formatTargetTelemetry(livingEntity);
      String text2 = str;
      int idx = id;
      return value + " from #" + idx + text2 + ", " + text;
   }

   boolean shouldJumpAttackAirborne() {
        return InfernoMoverTasks.shouldJumpAttackAirborne(this);
    }

   public static final Pair offsetBlockCenter(LivingEntity livingEntity, int idx, int index) {
      return TuplesKt.to((double)(livingEntity.getBlockX() + idx) + 0.5, (double)(livingEntity.getBlockZ() + index) + 0.5);
   }

   public static final double scoreSpotCandidate(InfernoMover.SpotGoal spotGoal, InfernoMover.TapCandidate tapCandidate) {
      return ((Number)spotGoal.getErrorDistance().invoke(tapCandidate.getEndPosition())).doubleValue();
   }

   public static final boolean candidateSatisfiesSpot(InfernoMover.SpotGoal spotGoal, InfernoMover.TapCandidate tapCandidate) {
      return spotGoal.holds(tapCandidate.getEndPosition());
   }

   public static final boolean combineSpotPredicates(Function1 callback, Function1 callback2, Vec3 vec) {
      return (Boolean)callback.invoke(vec) && (Boolean)callback2.invoke(vec);
   }

   public static final boolean candidateMatchesReachGoal(Function1 callback, InfernoMover.TapCandidate tapCandidate) {
      return (Boolean)callback.invoke(tapCandidate.getEndPosition());
   }

   boolean hasExtendedSightToBox(Vec3 vec, AABB bounds) {
      Vec3[] vecs = new Vec3[]{
         bounds.getCenter(), new Vec3(bounds.getCenter().x, bounds.maxY - 0.2, bounds.getCenter().z), new Vec3(bounds.getCenter().x, bounds.minY + 0.2, bounds.getCenter().z)
      };
      Iterable iterable = CollectionsKt.listOf(vecs);
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            Vec3 vec2 = (Vec3)obj;
            if (AimPointSampler.canReachAimPointDefault(vec, bounds, vec2, 8.0, null, null, null, 112, null)) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   boolean isRecentlyFacedFocus() {
      return firstFacedFocusTick < 0L || InfernoBossController.INSTANCE.getTimestamp() - firstFacedFocusTick < 10L;
   }

   final InfernoMover.SpotGoal computeNativeSpotGoal(boolean flag) {
      if (BlazeSlayerInfernoSkipper.INSTANCE.hasVecHolder()) {
         return this.computeSkipGrappleGoal();
      } else {
         Map preds = InfernoBossController.INSTANCE.getSecondaryEntries();
         InfernoBossController.QuaziiKind targetKind = InfernoBossController.INSTANCE.getSecondaryCount();
         Vec3 targetPos = (Vec3) preds.get(targetKind);
         if (targetPos == null) {
            return null;
         } else {
            Vec3 quaziiPos = (Vec3) preds.get(InfernoBossController.QuaziiKind.QUAZII);
            if (quaziiPos == null) {
               return null;
            } else {
               Vec3 typhoeusPos = (Vec3) preds.get(InfernoBossController.QuaziiKind.TYPHOEUS);
               if (typhoeusPos == null) {
                  return null;
               } else if (flag && (spotReadyTick < 0L || InfernoBossController.INSTANCE.getTimestamp() < spotReadyTick)) {
                  return null;
               } else {
                  Double floorY = this.findDemonFloorY(targetKind, targetPos);
                  if (floorY == null) {
                     return null;
                  } else {
                     AABB hitbox = this.buildDemonHitbox(targetPos, floorY.doubleValue(), targetKind);
                     if (targetKind != InfernoBossController.QuaziiKind.QUAZII && !InfernoBossController.INSTANCE.getAltEntries().contains(targetKind)) {
                        Vec3 splitSpot = InfernoBossController.INSTANCE.getSecondaryPosition();
                        if (splitSpot == null) {
                           return null;
                        } else {
                           Vec3 dir = new Vec3(typhoeusPos.x - splitSpot.x, 0.0, typhoeusPos.z - splitSpot.z).normalize();
                           return new InfernoMover.SpotGoal(
                              ((Function1) vec -> InfernoMover.distanceOutsideForwardBand(splitSpot, dir, (Vec3) vec)),
                              ((Function1) vec -> InfernoMover.isSafeDemonPosition(hitbox, quaziiPos, (Vec3) vec)),
                              "split 2 axis"
                           );
                        }
                     } else {
                        String label = InfernoBossController.INSTANCE.getAltEntries().contains(targetKind)
                           ? "around the split spot, " + targetKind + " in a wall"
                           : "split 1";
                        return new InfernoMover.SpotGoal(
                           ((Function1) vec -> InfernoMover.distanceOutsideDemonRing(targetPos, (Vec3) vec)),
                           ((Function1) vec -> InfernoMover.isSafeDemonPosition(hitbox, quaziiPos, (Vec3) vec)),
                           label
                        );
                     }
                  }
               }
            }
         }
      }
   }

   public static final boolean isCloserReachCandidate(Function1 callback, Function1 callback2, double doubleVal, InfernoMover.TapCandidate tapCandidate) {
      return (Boolean)callback.invoke(tapCandidate.getEndPosition()) && ((Number)callback2.invoke(tapCandidate.getEndPosition())).doubleValue() < doubleVal - 0.5;
   }

   public static final double distanceFromPlayer(LocalPlayer player, Vec3 vec) {
      return WorldUtils.horizontalDistance(vec, player.position());
   }

   public static final double zeroSecondaryScore(InfernoMover.TapCandidate tapCandidate) {
      return 0.0;
   }

   public static final boolean isStraightCloserCandidate(Function1 callback, InfernoMover.TapCandidate tapCandidate) {
      return tapCandidate.getTimedInput().getInput().getStrafe() == 0 && (Boolean)callback.invoke(tapCandidate);
   }

   public static final boolean isSafeFromRedZone(Vec3 vec) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      AABB bounds = player.getBoundingBox().move(vec.subtract(player.position()));
      double timestamp = (double)InfernoBossController.INSTANCE.getTimestamp();
      return !InfernoHazardTracker.invokeWithDefaults(InfernoHazardTracker.INSTANCE, bounds, bounds, timestamp, timestamp + (double)60, null, 16, null);
   }

   static {
      INSTANCE = new InfernoMover();
      REACH_TAP_TICKS = new IntRange(1, 4);
      DODGE_TAP_TICKS = new IntRange(1, 3);
      SETTLE_COOLDOWN_TICKS = new LongRange(3L, 6L);
      DEMON_RING_RANGE = RangesKt.rangeTo(2.0, 4.0);
      FORWARD_BAND_RANGE = RangesKt.rangeTo(1.0, 2.1);
      DEMON_REACTION_TICKS = new LongRange(5L, 20L);
      PIT_REACTION_TICKS = new LongRange(4L, 8L);
      Double[] doubleVals = new Double[]{3.0, 2.6};
      PIT_CARDINAL_RADII = CollectionsKt.listOf(doubleVals);
      Pair[] pairs = new Pair[]{TuplesKt.to(1.4, 1.4), TuplesKt.to(-1.4, 1.4), TuplesKt.to(-1.4, -1.4), TuplesKt.to(1.4, -1.4)};
      PIT_DIAGONAL_OFFSETS = CollectionsKt.listOf(pairs);
      doubleVals = new Double[]{1.5, 2.5};
      BURN_ESCAPE_RADII = CollectionsKt.listOf(doubleVals);
      Pair[] pairs2 = new Pair[]{
         TuplesKt.to(InfernoBossController.QuaziiKind.QUAZII, TuplesKt.to(0.7, 2.4)), TuplesKt.to(InfernoBossController.QuaziiKind.TYPHOEUS, TuplesKt.to(0.6, 1.95))
      };
      DEMON_HITBOX_SIZES = MapsKt.mapOf(pairs2);
      INPUT_BACK = new WalkPathExecutor.Controls(-1);
      INPUT_LEFT = new WalkPathExecutor.Controls(0, 1, false, false, false, false, 61, null);
      INPUT_RIGHT = new WalkPathExecutor.Controls(0, -1, false, false, false, false, 61, null);
      INPUT_FORWARD_LEFT = new WalkPathExecutor.Controls(1, 1);
      INPUT_FORWARD_RIGHT = new WalkPathExecutor.Controls(1, -1);
      WalkPathExecutor.Controls[] controlsArr = new WalkPathExecutor.Controls[]{INPUT_LEFT, INPUT_RIGHT, INPUT_BACK};
      LATERAL_AND_BACK_INPUTS = CollectionsKt.listOf(controlsArr);
      WalkPathExecutor.Controls[] controlsArr2 = new WalkPathExecutor.Controls[]{
         INPUT_BACK,
         new WalkPathExecutor.Controls(-1, 1),
         new WalkPathExecutor.Controls(-1, -1),
         INPUT_LEFT,
         INPUT_RIGHT
      };
      RETREAT_INPUTS = CollectionsKt.listOf(controlsArr2);
      WalkPathExecutor.Controls[] controlsArr3 = new WalkPathExecutor.Controls[]{new WalkPathExecutor.Controls(1), INPUT_FORWARD_LEFT, INPUT_FORWARD_RIGHT};
      Iterable iterable = CollectionsKt.plus(CollectionsKt.listOf(controlsArr3), LATERAL_AND_BACK_INPUTS);
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         WalkPathExecutor.Controls controls = (WalkPathExecutor.Controls)item;
         list.add(WalkPathExecutor.Controls.copyWithDefaults(controls, 0, 0, false, true, false, false, 55, null));
      }

      SNEAK_APPROACH_INPUTS = (List)list;
      INPUT_JUMP = new WalkPathExecutor.Controls(0, 0, true, false, false, false, 59, null);
      lastOutputInput = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
      modeCooldowns = new HashMap();
      lastFailureLogs = new HashMap();
      trackedFocusEntityId = -1;
      firstFacedFocusTick = -1L;
      lastGroundedY = Double.NaN;
      spotReadyTick = -1L;
      cachedSpotGoalTick = -1L;
      reachStalledSinceTick = -1L;
      recentFocusDistances = new ArrayDeque();
      prevPlayerYaw = Float.NaN;
   }

   void markTankingBeam() {
      if (!tankingCurrentBeam) {
         tankingCurrentBeam = true;
         NebulaChatLogger.logText("Inferno Mover", "BEAM: tanking the rest of this sweep");
      }
   }

   static final double distanceOutsideDemonRing(Vec3 vec, Vec3 vec2) {
      double horizDist = WorldUtils.horizontalDistance(vec2, vec);
      return RangesKt.coerceAtLeast(
         Math.max(((Number)DEMON_RING_RANGE.getStart()).doubleValue() - horizDist, horizDist - ((Number)DEMON_RING_RANGE.getEndInclusive()).doubleValue()), 0.0
      );
   }

boolean planSneakUnderAirborne(LivingEntity livingEntity, double doubleVal) {
        return InfernoMoverTasks.planSneakUnderAirborne(this, livingEntity, doubleVal);
    }

   long getModeCooldownTicks(InfernoMover.MovePriority movePriority) {
      return movePriority != InfernoMover.MovePriority.BEAM && movePriority != InfernoMover.MovePriority.HOP ? 4L : 2L;
   }

   boolean checkDemonSpotSafety(Vec3 vec, AABB bounds, Vec3 vec2) {
        return InfernoMoverTasks.checkDemonSpotSafety(this, vec, bounds, vec2);
    }

   boolean hasMeleeSightToBox(Vec3 vec, AABB bounds) {
      return AimPointSampler.findBestVisiblePointDefault(bounds, vec, 4.5, bounds.getCenter().subtract(vec).normalize(), null, null, 48, null) != null;
   }

   WalkPathExecutor.Controls computeIdleInput() {
      lastOutputInput = lastOutputInput.getForward() > 0
         ? new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null).resolvePlayerPhysicsSimulator(SlayerFootworkController.COMPANION.getPosition())
         : new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
      return lastOutputInput;
   }

   boolean activatePlan(InfernoMover.MovePlan movePlan, Vec3 vec, String str) {
      if (activePlan != null) {
         InfernoMover.MovePlan movePlan2 = activePlan;
         INSTANCE.endPlan(movePlan2, "preempted by " + movePlan.getPriority());
      }

      activePlan = movePlan;
      lastFailureLogs.remove(movePlan.getPriority());
      if (movePlan.getPriority() == InfernoMover.MovePriority.REACH) {
         reachStalledSinceTick = -1L;
      }

      InfernoMover.MovePriority priority = movePlan.getPriority();
      double value = NebulaRuntime.computeDistance(vec.x, 1);
      double value2 = NebulaRuntime.computeDistance(vec.z, 1);
      String text = PowerOrbAreaTracker.INSTANCE.formatText(vec);
      double value3 = value2;
      double value4 = value;
      NebulaChatLogger.logText("Inferno Mover", priority + " to " + value4 + ", " + value3 + " (" + str + text + ")");
      return true;
   }

   InfernoMover.TapBatch evaluateTapBatch(InfernoMover.MovePriority movePriority, List list) {
      ArrayList list2 = new ArrayList();
      ArrayList list3 = new ArrayList();

      for (InfernoMover.TimedInput timedInput : ((Iterable<InfernoMover.TimedInput>)(list))) {
         InfernoMovementSimulator.TapSimulationResult tapSimulationResult = InfernoMovementSimulator.INSTANCE.simulateInputTap(timedInput.getInput(), timedInput.getTicks(), movePriority.isAllowEdge(), this.allowsBeamTanking(movePriority));
         String failureReason = tapSimulationResult.getOutcome().getFailureReason();
         if (failureReason == null) {
            list2.add(new InfernoMover.TapCandidate(timedInput, tapSimulationResult.getEndPosition(), tapSimulationResult.getOutcome().isCrossedBeam()));
         } else {
            list3.add(failureReason);
         }
      }

      return new InfernoMover.TapBatch(list2, list3);
   }

   public static final CharSequence formatTapFailureCount(Entry entry) {
      return entry.getKey() + " " + entry.getValue();
   }

   public static final boolean meetsPrimaryBackoffDistance(Function1 callback, double doubleVal, InfernoMover.TapCandidate tapCandidate) {
      return ((Number)callback.invoke(tapCandidate.getEndPosition())).doubleValue() >= doubleVal;
   }


   public static final boolean stepsCloserToWaypoint(Function1 callback, Vec3 vec, double doubleVal, InfernoMover.TapCandidate tapCandidate) {
      return (Boolean)callback.invoke(tapCandidate.getEndPosition()) && WorldUtils.horizontalDistance(tapCandidate.getEndPosition(), vec) < doubleVal - 0.5;
   }

   public static final boolean alwaysFalseHold() {
      return false;
   }

   public static final boolean alwaysTrueSpacing(Vec3 vec) {
      return true;
   }

   public static final boolean hasDirectSightToFrozenBlaze(LivingEntity livingEntity, Vec3 vec) {
      Vec3 vec2 = vec.add(0.0, 1.62, 0.0);
      AABB boundingBox = livingEntity.getBoundingBox();
      return AimPointSampler.findBestVisiblePointDefault(boundingBox, vec2, 4.5, boundingBox.getCenter().subtract(vec2).normalize(), livingEntity, null, 32, null) != null;
   }

   public static final double outsideBridge(InfernoMover infernoMover, InfernoMover.TapCandidate tapCandidate) {
      return infernoMover.outside(tapCandidate);
   }

   LivingEntity findTooCloseEntity() {
        return InfernoMoverTasks.findTooCloseEntity(this);
    }

   WalkPathExecutor.Controls stepActivePlan() {
        return InfernoMoverTasks.stepActivePlan(this);
    }

   public static final boolean meetsMinimumSpacing(LivingEntity livingEntity, double doubleVal, Vec3 vec) {
      return WorldUtils.horizontalDistance(vec, livingEntity.getRootVehicle().position()) >= doubleVal;
   }

   public static final boolean meetsFallbackBackoffDistance(Function1 callback, double doubleVal, InfernoMover.TapCandidate tapCandidate) {
      return ((Number)callback.invoke(tapCandidate.getEndPosition())).doubleValue() >= doubleVal;
   }

   public static double distanceToEntityBoxDefault(InfernoMover infernoMover, LivingEntity livingEntity, Vec3 vec, int idx, Object obj) {
      if ((idx & 2) != 0) {
         vec = MinecraftAccessor.getPlayer().getEyePosition();
      }

      return infernoMover.distanceToEntityBox(livingEntity, vec);
   }

   public static final double excessReachDistance(LivingEntity livingEntity, Vec3 vec) {
      return RangesKt.coerceAtLeast(INSTANCE.distanceToEntityBox(livingEntity, vec.add(0.0, 1.62, 0.0)) - 3.0, 0.0);
   }

   public static final int scorePitEscapeTier(InfernoMover.SpotGoal spotGoal, double doubleVal, double doubleVal2, Vec3 vec) {
      return (((spotGoal != null) && (spotGoal.holds(vec))) ? 0 : 2)
         + (Math.hypot(vec.x - doubleVal, vec.z - doubleVal2) < ((Number)CollectionsKt.first(PIT_CARDINAL_RADII)).doubleValue() ? 1 : 0);
   }

   boolean isBeamIncomingSoon(boolean flag) {
      return InfernoSlayerFeature.INSTANCE.getDodgeBeam()
         && MinecraftAccessor.getPlayer().onGround()
         && this.ticksUntilBeamHit(MinecraftAccessor.getPlayer().getBoundingBox(), 6, flag) <= 6;
   }

   public final boolean isAirborneOutsideLiquid() {
      return !MinecraftAccessor.getPlayer().onGround() && !MinecraftAccessor.getPlayer().isInLiquid();
   }

   public static final double negatedBackoffDistance(Function1 callback, InfernoMover.TapCandidate tapCandidate) {
      return -((Number)callback.invoke(tapCandidate.getEndPosition())).doubleValue();
   }

   public static final double eyeDistanceToBox(Function0 action, Vec3 vec) {
      return Math.sqrt(((AABB)action.invoke()).distanceToSqr(vec.add(0.0, 1.62, 0.0)));
   }

   public final boolean hasUrgentHazard() {
      Iterable entries = InfernoMover.MovePriority.getEntries();
      boolean flag;
      if (entries instanceof Collection && ((Collection)entries).isEmpty()) {
         flag = false;
      } else {
         Iterator it = entries.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            InfernoMover.MovePriority movePriority = (InfernoMover.MovePriority)obj;
            if (movePriority.isUrgent() && INSTANCE.shouldTriggerPriority(movePriority)) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   Vec3 getPrimaryReferencePosition() {
      LivingEntity secondaryLivingEntity = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
      if (secondaryLivingEntity != null) {
         Entity rootVehicle = secondaryLivingEntity.getRootVehicle();
         if (rootVehicle != null) {
            Vec3 vec = rootVehicle.position();
            if (vec != null) {
               return vec;
            }
         }
      }

      Vec3 vec2 = (Vec3)InfernoBossController.INSTANCE.getSecondaryEntries().get(InfernoBossController.INSTANCE.getSecondaryCount());
      if (vec2 == null) {
         vec2 = InfernoBossController.INSTANCE.getPosition();
         if (vec2 == null) {
            vec2 = MinecraftAccessor.getPlayer().position();
         }
      }

      return vec2;
   }

   double getReferenceGroundY() {
      Double value = lastGroundedY;
      double value2 = value.doubleValue();
      Double value3 = !Double.isNaN(value2) ? value : null;
      return value3 != null ? value3 : MinecraftAccessor.getPlayer().getY();
   }

   void logUniqueFailure(InfernoMover.MovePriority movePriority, String str, String str2) {
      if (!Objects.equals(lastFailureLogs.get(movePriority), str2)) {
         lastFailureLogs.put(movePriority, str2);
         NebulaChatLogger.logText("Inferno Mover", movePriority + ": no " + str + " (" + str2 + ")");
      }
   }

   public static final boolean improvesSneakReach(Function1 callback, double doubleVal, InfernoMover.TapCandidate tapCandidate) {
      return ((Number)callback.invoke(tapCandidate.getEndPosition())).doubleValue() < doubleVal - 0.15;
   }

   boolean isPitImminent() {
      AABB boundingBox = MinecraftAccessor.getPlayer().getBoundingBox();
      double timestamp = (double)InfernoBossController.INSTANCE.getTimestamp();
      return InfernoHazardTracker.invokeWithDefaults(InfernoHazardTracker.INSTANCE, boundingBox, boundingBox, timestamp, timestamp + (double)1, null, false, 48, null);
   }

   public static final boolean isWithinReachAndSight(LivingEntity livingEntity, double doubleVal, Vec3 vec) {
      Vec3 vec2 = vec.add(0.0, 1.62, 0.0);
      return INSTANCE.distanceToEntityBox(livingEntity, vec2) <= doubleVal && INSTANCE.hasLineOfSightToEntity(vec2, livingEntity);
   }

   public static final double keepsTargetBridge(InfernoMover infernoMover, InfernoMover.TapCandidate tapCandidate) {
      return infernoMover.keepsTarget(tapCandidate);
   }

   public final boolean isEntityInHazard(LivingEntity livingEntity) {
      return livingEntity.isInLava() || InfernoHazardTracker.INSTANCE.resolveBlockPos(livingEntity.getBoundingBox()) != null;
   }

   boolean executePriorityPlanner(InfernoMover.MovePriority movePriority) {
      return switch (movePriority) {
         case PIT -> this.planWalkToBestSpot(movePriority, this.collectPitEscapeSpots());
         case BURN -> this.planWalkToBestSpot(movePriority, this.sortEscapeSpots(this.collectBurnEscapeSpots(), ((kotlin.jvm.functions.Function1) vec -> InfernoMover.zeroBurnEscapeTier((Vec3) vec))));
         case BEAM -> this.planBeamDodge();
         case HOP -> this.planHopOverBeam();
         case BACK -> this.planBackoffMove();
         case SPOT -> this.planSpotPositioning();
         case REACH -> this.planReachMove();
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   double distanceToEntityBox(LivingEntity livingEntity, Vec3 vec) {
      return Math.sqrt(livingEntity.getBoundingBox().distanceToSqr(vec));
   }

   boolean shouldTriggerPriority(InfernoMover.MovePriority movePriority) {
      if (!movePriority.isUrgent() && InfernoSlayerFeature.INSTANCE.getEntry() != null) {
         return false;
      } else {
         return switch (movePriority) {
            case PIT -> currentPitBlock != null && (InfernoBossController.INSTANCE.getTimestamp() >= pitEvadeAtTick || this.isPitImminent());
            case BURN -> this.isStandingInFireOrLava();
            case BEAM -> !tankingCurrentBeam && !BlazeSlayerInfernoSkipper.INSTANCE.isEnabledPrimary() && isBeamIncomingSoonDefault(this, false, 1, null);
            case HOP -> !BlazeSlayerInfernoSkipper.INSTANCE.isEnabledPrimary() && this.isBeamIncomingSoon(false) && !InfernoHazardTracker.INSTANCE.isState();
            case BACK -> this.findTooCloseEntity() != null;
            case SPOT -> {
               InfernoMover.SpotGoal cachedSpotGoal2 = this.getCachedSpotGoal();
               yield (cachedSpotGoal2 != null) && (!cachedSpotGoal2.holds(MinecraftAccessor.getPlayer().position()));
            }
            case REACH -> !BlazeSlayerInfernoSkipper.INSTANCE.hasVecHolder()
            && InfernoBossController.INSTANCE.getSecondaryEntries().isEmpty()
            && (outOfReachTicks >= 2 && (this.isRecentlyFacedFocus() || this.isFocusStationaryOrReceding() || outOfReachTicks >= 30) || softReachTicks >= 8);
            default -> throw new NoWhenBranchMatchedException();
         };
      }
   }

   public static final double scoreStraightReachCandidate(Function1 callback, InfernoMover.TapCandidate tapCandidate) {
      return ((Number)callback.invoke(tapCandidate.getEndPosition())).doubleValue();
   }

   boolean isFocusApproaching() {
      return recentFocusDistances.size() == 6
         && (((Number)recentFocusDistances.first()).doubleValue() - ((Number)recentFocusDistances.last()).doubleValue()) / (double)5 > 0.05;
   }

   InfernoMover.TapBatch mergeTapBatches(InfernoMover.TapBatch tapBatch, InfernoMover.TapBatch tapBatch2) {
      return new InfernoMover.TapBatch(CollectionsKt.plus(tapBatch.getCandidates(), tapBatch2.getCandidates()), CollectionsKt.plus(tapBatch.getFailures(), tapBatch2.getFailures()));
   }

   public static final int zeroBurnEscapeTier(Vec3 vec) {
      return 0;
   }

   double outside(InfernoMover.TapCandidate tapCandidate) {
      return PowerOrbAreaTracker.INSTANCE.resolveDistance(tapCandidate.getEndPosition());
   }

   public static final InfernoMover.TapBatch appendLateralReachBatch(InfernoMover.TapBatch tapBatch) {
      return INSTANCE.mergeTapBatches(
         tapBatch, INSTANCE.evaluateTapBatch(InfernoMover.MovePriority.REACH, buildTimedInputsDefault(INSTANCE, LATERAL_AND_BACK_INPUTS, REACH_TAP_TICKS, false, 4, null))
      );
   }

   public static List buildTimedInputsDefault(InfernoMover infernoMover, List list, IntRange intRange, boolean flag, int idx, Object obj) {
      if ((idx & 4) != 0) {
         flag = false;
      }

      return infernoMover.buildTimedInputs(list, intRange, flag);
   }

   public static boolean isBeamIncomingSoonDefault(InfernoMover infernoMover, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = true;
      }

      return infernoMover.isBeamIncomingSoon(flag);
   }

   boolean isFocusStationaryOrReceding() {
      return recentFocusDistances.size() == 6 && !this.isFocusApproaching();
   }

   public static final boolean acceptAnyCandidate(InfernoMover.TapCandidate tapCandidate) {
      return true;
   }

   public static final double distanceToWaypoint(Vec3 vec, InfernoMover.TapCandidate tapCandidate) {
      return WorldUtils.horizontalDistance(tapCandidate.getEndPosition(), vec);
   }

   public static final class EscapeTierComparator implements Comparator {
      public final Comparator previous;
      public final Function1 tierSelector;

      public EscapeTierComparator(Comparator previous2, Function1 tierSelector2) {
         this.previous = previous2;
         this.tierSelector = tierSelector2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.previous.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            Function1 tierSelector2 = this.tierSelector;
            index = ComparisonsKt.compareValues((Comparable)tierSelector2.invoke(obj), (Comparable)tierSelector2.invoke(obj2));
         }

         return index;
      }
   }

   public static final class MovePlan {
      public final InfernoMover.MovePriority priority;
      public final Vec3 walkTarget;
      public final InfernoMover.TimedInput timedInput;
      public final InfernoMover.TapGuard guard;
      public int elapsedTicks;
      public long releasedAtTick;

      public MovePlan(InfernoMover.MovePriority priority2, Vec3 walkTarget2, InfernoMover.TimedInput timedInput2, InfernoMover.TapGuard guard2) {
         this.priority = priority2;
         this.walkTarget = walkTarget2;
         this.timedInput = timedInput2;
         this.guard = guard2;
         this.releasedAtTick = -1L;
      }

      public MovePlan(InfernoMover.MovePriority movePriority, Vec3 vec, InfernoMover.TimedInput timedInput2, InfernoMover.TapGuard tapGuard, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 2) != 0) {
            vec = null;
         }

         if ((idx & 4) != 0) {
            timedInput2 = null;
         }

         if ((idx & 8) != 0) {
            tapGuard = null;
         }

         this(movePriority, vec, timedInput2, tapGuard);
      }

      public final InfernoMover.MovePriority getPriority() {
         return this.priority;
      }

      public final Vec3 getWalkTarget() {
         return this.walkTarget;
      }

      public final InfernoMover.TimedInput getTimedInput() {
         return this.timedInput;
      }

      public final InfernoMover.TapGuard getGuard() {
         return this.guard;
      }

      public final int getElapsedTicks() {
         return this.elapsedTicks;
      }

      public final void setElapsedTicks(int elapsedTicks2) {
         this.elapsedTicks = elapsedTicks2;
      }

      public final long getReleasedAtTick() {
         return this.releasedAtTick;
      }

      public final void setReleasedAtTick(long releasedAtTick2) {
         this.releasedAtTick = releasedAtTick2;
      }
   
      public MovePlan(InfernoMover.MovePriority movePriority, Vec3 vec) {
         this(movePriority, vec, (InfernoMover.TimedInput) null, (InfernoMover.TapGuard) null, 12, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public MovePlan(InfernoMover.MovePriority movePriority, InfernoMover.TimedInput timedInput2, InfernoMover.TapGuard tapGuard) {
         this(movePriority, (Vec3) null, timedInput2, tapGuard, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public MovePlan(InfernoMover.MovePriority movePriority) {
         this(movePriority, (Vec3) null, (InfernoMover.TimedInput) null, (InfernoMover.TapGuard) null, 14, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class ExactDistanceComparator implements Comparator {
      public final Comparator previous;
      public final Function1 distanceSelector;

      public ExactDistanceComparator(Comparator previous2, Function1 distanceSelector2) {
         this.previous = previous2;
         this.distanceSelector = distanceSelector2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.previous.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            Function1 distanceSelector2 = this.distanceSelector;
            index = ComparisonsKt.compareValues((Comparable)distanceSelector2.invoke(obj), (Comparable)distanceSelector2.invoke(obj2));
         }

         return index;
      }
   }

   public static final class TapBatch {
      public final List candidates;
      public final List failures;

      public TapBatch(List candidates2, List failures2) {
         this.candidates = candidates2;
         this.failures = failures2;
      }

      public final List getCandidates() {
         return this.candidates;
      }

      public final List getFailures() {
         return this.failures;
      }
   }



   public static enum MovePriority {
      PIT(false, true, 1, null),
      BURN(true, true),
      BEAM(false, true, 1, null),
      HOP(false, true, 1, null),
      BACK(false, false, 3, null),
      SPOT(false, false, 3, null),
      REACH(false, false, 3, null);

      public final boolean allowEdge;
      public final boolean urgent;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      private MovePriority(boolean allowEdge2, boolean urgent2) {
         this.allowEdge = allowEdge2;
         this.urgent = urgent2;
      }

      MovePriority(boolean flag, boolean flag2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            flag = false;
         }

         if ((idx & 2) != 0) {
            flag2 = false;
         }

         this(flag, flag2);
      }

      public final boolean isAllowEdge() {
         return this.allowEdge;
      }

      public final boolean isUrgent() {
         return this.urgent;
      }

      public static EnumEntries getEntries() {
         return ENTRIES;
      }

   }

   public static final class OrbDistanceComparator implements Comparator {
      public final Comparator previous;

      public OrbDistanceComparator(Comparator previous2) {
         this.previous = previous2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.previous.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            Vec3 vec = (Vec3)obj;
            Comparable comparable = PowerOrbAreaTracker.INSTANCE.resolveDistance(vec);
            vec = (Vec3)obj2;
            Comparable comparable2 = comparable;
            index = ComparisonsKt.compareValues(comparable2, PowerOrbAreaTracker.INSTANCE.resolveDistance(vec));
         }

         return index;
      }
   }





   public static final class WalkOutcomeGrouping implements Grouping {
      public final Iterable source;

      public WalkOutcomeGrouping(Iterable source2) {
         this.source = source2;
      }

      @Override
      public Iterator sourceIterator() {
         return this.source.iterator();
      }

      @Override
      public Object keyOf(Object obj) {
         Pair pair = (Pair)obj;
         return ((InfernoMovementSimulator.SimulationOutcome)pair.getSecond()).getFailureReason();
      }
   }

   public static final class HalfBlockDistanceComparator implements Comparator {
      public final Comparator previous;
      public final Function1 distanceSelector;

      public HalfBlockDistanceComparator(Comparator previous2, Function1 distanceSelector2) {
         this.previous = previous2;
         this.distanceSelector = distanceSelector2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.previous.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            Vec3 vec = (Vec3)obj;
            Comparable comparable = MathKt.roundToInt(((Number)this.distanceSelector.invoke(vec)).doubleValue() / 0.5);
            vec = (Vec3)obj2;
            Comparable comparable2 = comparable;
            index = ComparisonsKt.compareValues(comparable2, MathKt.roundToInt(((Number)this.distanceSelector.invoke(vec)).doubleValue() / 0.5));
         }

         return index;
      }
   }

   public static final class TimedInput {
      public final WalkPathExecutor.Controls input;
      public final int ticks;

      public TimedInput(WalkPathExecutor.Controls input2, int ticks2) {
         this.input = input2;
         this.ticks = ticks2;
      }

      public final WalkPathExecutor.Controls getInput() {
         return this.input;
      }

      public final int getTicks() {
         return this.ticks;
      }

      @Override
      public String toString() {
         String[] strs = new String[5];
         String str = "W";
         byte sizeDp = 0;
         boolean matched = this.input.getForward() > 0;
         strs[sizeDp] = matched ? str : null;
         str = "S";
         sizeDp = 1;
         matched = this.input.getForward() < 0;
         strs[sizeDp] = matched ? str : null;
         str = "A";
         sizeDp = 2;
         matched = this.input.getStrafe() > 0;
         strs[sizeDp] = matched ? str : null;
         str = "D";
         sizeDp = 3;
         matched = this.input.getStrafe() < 0;
         strs[sizeDp] = matched ? str : null;
         str = "sneak";
         sizeDp = 4;
         matched = this.input.isSneak();
         strs[sizeDp] = matched ? str : null;
         return KotlinStringUtils.joinToString(CollectionsKt.listOfNotNull(strs), " ")
            + " "
            + this.ticks
            + "t";
      }
   }



   public static final class SpotGoal {
      public final Function1 errorDistance;
      public final Function1 safetyPredicate;
      public final String label;

      public SpotGoal(Function1 errorDistance2, Function1 safetyPredicate2, String label2) {
         this.errorDistance = errorDistance2;
         this.safetyPredicate = safetyPredicate2;
         this.label = label2;
      }

      public final Function1 getErrorDistance() {
         return this.errorDistance;
      }

      public final Function1 getSafetyPredicate() {
         return this.safetyPredicate;
      }

      public final String getLabel() {
         return this.label;
      }

      public final boolean holds(Vec3 vec) {
         return ((Number)this.errorDistance.invoke(vec)).doubleValue() <= 0.0 && (Boolean)this.safetyPredicate.invoke(vec);
      }
   }

   public static final class FailureReasonGrouping implements Grouping {
      public final Iterable source;

      public FailureReasonGrouping(Iterable source2) {
         this.source = source2;
      }

      @Override
      public Iterator sourceIterator() {
         return this.source.iterator();
      }

      @Override
      public Object keyOf(Object obj) {
         String str = (String)obj;
         return str;
      }
   }


   public static final class TapCandidate {
      public final InfernoMover.TimedInput timedInput;
      public final Vec3 endPosition;
      public final boolean crossedBeam;

      public TapCandidate(InfernoMover.TimedInput timedInput2, Vec3 endPosition2, boolean crossedBeam2) {
         this.timedInput = timedInput2;
         this.endPosition = endPosition2;
         this.crossedBeam = crossedBeam2;
      }

      public final InfernoMover.TimedInput getTimedInput() {
         return this.timedInput;
      }

      public final Vec3 getEndPosition() {
         return this.endPosition;
      }

      public final boolean isCrossedBeam() {
         return this.crossedBeam;
      }
   }

   public static final class TapGuard {
      public final Function1 arrivedPredicate;
      public final Function1 safetyPredicate;
      public final Function0 shouldHoldSupplier;

      public TapGuard(Function1 arrivedPredicate2, Function1 safetyPredicate2, Function0 shouldHoldSupplier2) {
         this.arrivedPredicate = arrivedPredicate2;
         this.safetyPredicate = safetyPredicate2;
         this.shouldHoldSupplier = shouldHoldSupplier2;
      }

      public final Function1 getArrivedPredicate() {
         return this.arrivedPredicate;
      }

      public final Function1 getSafetyPredicate() {
         return this.safetyPredicate;
      }

      public final Function0 getShouldHoldSupplier() {
         return this.shouldHoldSupplier;
      }
   }


   

}
