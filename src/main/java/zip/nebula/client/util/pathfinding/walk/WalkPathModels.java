package zip.nebula.client.util.pathfinding.walk;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.waypoint.RouteJump;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.physics.MovementInputDriver;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.search.PredictiveRoute;

/** Internal data models and enums for {@link WalkPathExecutor}. */
public final class WalkPathModels {
    private WalkPathModels() {}

   public static final class NamedEntry {
      public final int count;
      public final Map lookupMap;
      public final String text;

      public NamedEntry(int count2, Map lookupMap2, String text2) {
         this.count = count2;
         this.lookupMap = lookupMap2;
         this.text = text2;
      }

      public final int getCount() {
         return this.count;
      }

      public final Map getLookupMap() {
         return this.lookupMap;
      }

      public final String getText() {
         return this.text;
      }
   }

   public static final class Sample {
      public final Vec3 position;
      public final int index;
      public final Object source;

      public Sample(Vec3 position2, int index2, Object source2) {
         this.position = position2;
         this.index = index2;
         this.source = source2;
      }

      public final Vec3 getPosition() {
         return this.position;
      }

      public final int getIndex() {
         return this.index;
      }

      public final Object getSource() {
         return this.source;
      }

      @Override
      public String toString() {
         Object source2 = this.source;
         int index2 = this.index;
         Vec3 position2 = this.position;
         return "Sample(position=" + position2 + ", index=" + index2 + ", source=" + source2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.position.hashCode();
         idx = idx * 31 + Integer.hashCode(this.index);
         return idx * 31 + this.source.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof Sample)) {
            return false;
         } else {
            Sample sample = (Sample)other;
            if (!Objects.equals(this.position, sample.position)) {
               return false;
            } else {
               return !(this.index != sample.index) && (Objects.equals(this.source, sample.source));
            }
         }
      }
   }

   public static final class PositionEntry {
      public final float factor;
      public final WalkPathExecutor.Controls stateValue;
      public final Vec3 position;

      public PositionEntry(float factor2, WalkPathExecutor.Controls stateValue2, Vec3 position2) {
         this.factor = factor2;
         this.stateValue = stateValue2;
         this.position = position2;
      }

      public final float getFactor() {
         return this.factor;
      }

      public final WalkPathExecutor.Controls getStateValue() {
         return this.stateValue;
      }

      public final Vec3 getPosition() {
         return this.position;
      }
   }

   public static final class PrimaryPositionEntry {
      public final RouteJump clientClass;
      public final int count;
      public final Vec3 position;
      public int primaryCount;
      public final boolean enabled;
      public double distance;
      public final boolean primaryEnabled;

      public PrimaryPositionEntry(RouteJump clientClass2, int count2, Vec3 position2, int primaryCount2, boolean enabled2, double distance2, boolean primaryEnabled2) {
         this.clientClass = clientClass2;
         this.count = count2;
         this.position = position2;
         this.primaryCount = primaryCount2;
         this.enabled = enabled2;
         this.distance = distance2;
         this.primaryEnabled = primaryEnabled2;
      }

      public PrimaryPositionEntry(
         RouteJump routeJump, int idx, Vec3 vec, int primaryCount, boolean flag, double doubleVal, boolean primaryEnabled, int defaultMask, DefaultConstructorMarker defaultMarker
      ) {
         if ((defaultMask & 8) != 0) {
            primaryCount = 0;
         }

         if ((defaultMask & 16) != 0) {
            flag = false;
         }

         if ((defaultMask & 32) != 0) {
            doubleVal = Double.NaN;
         }

         if ((defaultMask & 64) != 0) {
            primaryEnabled = false;
         }

         this(routeJump, idx, vec, primaryCount, flag, doubleVal, primaryEnabled);
      }

      public final RouteJump getClientClass() {
         return this.clientClass;
      }

      public final int getCount() {
         return this.count;
      }

      public final Vec3 getPosition() {
         return this.position;
      }

      public final int getPrimaryCount() {
         return this.primaryCount;
      }

      public final void setPrimaryCount(int primaryCount2) {
         this.primaryCount = primaryCount2;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final void setDistance(double distance2) {
         this.distance = distance2;
      }

      public final boolean isPrimaryEnabled() {
         return this.primaryEnabled;
      }
   
      public PrimaryPositionEntry(RouteJump routeJump, int idx, Vec3 vec, boolean flag) {
         this(routeJump, idx, vec, 0, flag, 0.0, false, 104, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class StateData {
      public final PlayerPhysicsSimulator position;
      public final WalkSessionContext walkConfig;
      public final List items;
      public List primaryItems;
      public WalkPathCandidate stateValue;
      public NamedEntry nestedState;
      public int count;

      public StateData(PlayerPhysicsSimulator position2, WalkSessionContext walkConfig2, List items2) {
         this.position = position2;
         this.walkConfig = walkConfig2;
         this.items = items2;
         this.primaryItems = CollectionsKt.emptyList();
      }

      public final PlayerPhysicsSimulator getPosition() {
         return this.position;
      }

      public final WalkSessionContext getWalkConfig() {
         return this.walkConfig;
      }

      public final List getItems() {
         return this.items;
      }

      public final List getPrimaryItems() {
         return this.primaryItems;
      }

      public final void setPrimaryItems(List primaryItems2) {
         this.primaryItems = primaryItems2;
      }

      public final WalkPathCandidate getStateValue() {
         return this.stateValue;
      }

      public final void setStateValue(WalkPathCandidate stateValue2) {
         this.stateValue = stateValue2;
      }

      public final NamedEntry getNestedState() {
         return this.nestedState;
      }

      public final void setNestedState(NamedEntry nestedState2) {
         this.nestedState = nestedState2;
      }

      public final int getCount() {
         return this.count;
      }

      public final void setCount(int count2) {
         this.count = count2;
      }
   }

   public static final class Act {
      public final WalkPathParkour policy;
      public final PrimaryMode pace;
      public final boolean jump;
      public final float steering;
      public final int flownAir;
      public final int tap;

      public Act(WalkPathParkour policy2, PrimaryMode pace2, boolean jump2, float steering2, int flownAir2, int tap2) {
         this.policy = policy2;
         this.pace = pace2;
         this.jump = jump2;
         this.steering = steering2;
         this.flownAir = flownAir2;
         this.tap = tap2;
      }

      @Override
      public String toString() {
         int tap2 = this.tap;
         int flownAir2 = this.flownAir;
         float steering2 = this.steering;
         boolean jump2 = this.jump;
         PrimaryMode pace2 = this.pace;
         WalkPathParkour policy2 = this.policy;
         return "Act(policy=" + policy2 + ", pace=" + pace2 + ", jump=" + jump2 + ", steering=" + steering2 + ", flownAir=" + flownAir2 + ", tap=" + tap2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.policy.hashCode();
         idx = idx * 31 + this.pace.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.jump);
         idx = idx * 31 + Float.hashCode(this.steering);
         idx = idx * 31 + Integer.hashCode(this.flownAir);
         return idx * 31 + Integer.hashCode(this.tap);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof Act)) {
            return false;
         } else {
            Act act = (Act)other;
            if (!Objects.equals(this.policy, act.policy)) {
               return false;
            } else if (this.pace != act.pace) {
               return false;
            } else if (this.jump != act.jump) {
               return false;
            } else if (Float.compare(this.steering, act.steering) != 0) {
               return false;
            } else {
               return !(this.flownAir != act.flownAir) && (this.tap == act.tap);
            }
         }
      }
   }

   public static final class PrimaryStateData {
      public CoastState stateValue;
      public final PlayerPhysicsSimulator position;
      public final ArrayDeque pendingQueue;

      public PrimaryStateData(PlayerPhysicsSimulator playerPhysicsSimulator) {
         this.stateValue = new CoastState(playerPhysicsSimulator);
         this.position = playerPhysicsSimulator.getPositionPrimary();
         this.pendingQueue = new ArrayDeque();
      }

      public final CoastState getStateValue() {
         return this.stateValue;
      }

      public final void setStateValue(CoastState stateValue2) {
         this.stateValue = stateValue2;
      }

      public final PlayerPhysicsSimulator getPosition() {
         return this.position;
      }

      public final ArrayDeque getPendingQueue() {
         return this.pendingQueue;
      }
   }

   public static interface Contract {
   }

   public static final class SecondaryStateData {
      public final WalkPathParkour nestedState;
      public final List items;
      public final AABB boundingBox;

      public SecondaryStateData(WalkPathParkour nestedState2, List items2, AABB boundingBox2) {
         this.nestedState = nestedState2;
         this.items = items2;
         this.boundingBox = boundingBox2;
      }

      public final List getItems() {
         return this.items;
      }

      public final AABB getBoundingBox() {
         return this.boundingBox;
      }
   }

   public static enum Mode {
      TRACK,
      COAST,
      BRAKE;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class StepInputs {
      public final Act act;
      public final int index;
      public final Double fallTop;
      public final boolean touchdownJumpDone;
      public final boolean swimCapture;
      public final Float heldSwimPitch;
      public final int view;

      public StepInputs(Act act2, int index2, Double fallTop2, boolean touchdownJumpDone2, boolean swimCapture2, Float heldSwimPitch2, int view2) {
         this.act = act2;
         this.index = index2;
         this.fallTop = fallTop2;
         this.touchdownJumpDone = touchdownJumpDone2;
         this.swimCapture = swimCapture2;
         this.heldSwimPitch = heldSwimPitch2;
         this.view = view2;
      }

      public final Act getAct() {
         return this.act;
      }

      public final Float getHeldSwimPitch() {
         return this.heldSwimPitch;
      }

      @Override
      public String toString() {
         int view2 = this.view;
         Float heldSwimPitch2 = this.heldSwimPitch;
         boolean swimCapture2 = this.swimCapture;
         boolean touchdownJumpDone2 = this.touchdownJumpDone;
         Double fallTop2 = this.fallTop;
         int index2 = this.index;
         Act act2 = this.act;
         return "StepInputs(act="
            + act2
            + ", index="
            + index2
            + ", fallTop="
            + fallTop2
            + ", touchdownJumpDone="
            + touchdownJumpDone2
            + ", swimCapture="
            + swimCapture2
            + ", heldSwimPitch="
            + heldSwimPitch2
            + ", view="
            + view2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.act.hashCode();
         idx = idx * 31 + Integer.hashCode(this.index);
         idx = idx * 31 + (this.fallTop == null ? 0 : this.fallTop.hashCode());
         idx = idx * 31 + Boolean.hashCode(this.touchdownJumpDone);
         idx = idx * 31 + Boolean.hashCode(this.swimCapture);
         idx = idx * 31 + (this.heldSwimPitch == null ? 0 : this.heldSwimPitch.hashCode());
         return idx * 31 + Integer.hashCode(this.view);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof StepInputs)) {
            return false;
         } else {
            StepInputs stepInputs = (StepInputs)other;
            if (!Objects.equals(this.act, stepInputs.act)) {
               return false;
            } else if (this.index != stepInputs.index) {
               return false;
            } else if (!Intrinsics.areEqual(this.fallTop, stepInputs.fallTop)) {
               return false;
            } else if (this.touchdownJumpDone != stepInputs.touchdownJumpDone) {
               return false;
            } else if (this.swimCapture != stepInputs.swimCapture) {
               return false;
            } else {
               return (Intrinsics.areEqual(this.heldSwimPitch, stepInputs.heldSwimPitch)) && (this.view == stepInputs.view);
            }
         }
      }
   }

   public static final class AlternateStateData {
      public final int count;
      public final double distance;

      public AlternateStateData(int count2, double distance2) {
         this.count = count2;
         this.distance = distance2;
      }

      public final int getCount() {
         return this.count;
      }

      public final double getDistance() {
         return this.distance;
      }
   }

   public static final class FallbackStateData {
      public final WalkSessionContext walkConfig;
      public final List items;
      public final boolean enabled;
      public final List primaryItems;
      public final Integer index;

      public FallbackStateData(WalkSessionContext walkConfig2, List items2, boolean enabled2, List primaryItems2, Integer index2) {
         this.walkConfig = walkConfig2;
         this.items = items2;
         this.enabled = enabled2;
         this.primaryItems = primaryItems2;
         this.index = index2;
      }

      public FallbackStateData(WalkSessionContext walkSessionContext, List list, boolean flag, List list2, Integer intVal, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 8) != 0) {
            list2 = CollectionsKt.emptyList();
         }

         if ((idx & 16) != 0) {
            intVal = null;
         }

         this(walkSessionContext, list, flag, list2, intVal);
      }

      public final WalkSessionContext getWalkConfig() {
         return this.walkConfig;
      }

      public final List getItems() {
         return this.items;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final List getPrimaryItems() {
         return this.primaryItems;
      }

      public final Integer getIndex() {
         return this.index;
      }
   
      public FallbackStateData(WalkSessionContext walkSessionContext, java.util.List list, boolean flag) {
         this(walkSessionContext, list, flag, (java.util.List) null, (Integer) null, 24, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static enum PrimaryMode {
      RUN,
      WALK,
      COAST,
      BRAKE,
      SWIM;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class ExtendedStateData {
      public final List items;
      public final boolean enabled;

      public ExtendedStateData(List items2, boolean enabled2) {
         this.items = items2;
         this.enabled = enabled2;
      }

      public final List getItems() {
         return this.items;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }
   }

   public static final class StretchView implements Contract {
      public final long node;

      public StretchView(long node2) {
         this.node = node2;
      }

      @Override
      public String toString() {
         return "StretchView(node=" + this.node + ")";
      }

      @Override
      public int hashCode() { return Long.hashCode(this.node); }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof StretchView)) {
            return false;
         } else {
            StretchView stretchView = (StretchView)other;
            return this.node == stretchView.node;
         }
      }
   }

   public static enum SecondaryMode {
      SAFE,
      PENDING,
      UNSAFE;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class JumpView implements Contract {
      public final long takeoff;
      public final long landing;

      public JumpView(long takeoff2, long landing2) {
         this.takeoff = takeoff2;
         this.landing = landing2;
      }

      @Override
      public String toString() {
         long landing2 = this.landing;
         long takeoff2 = this.takeoff;
         return "JumpView(takeoff=" + takeoff2 + ", landing=" + landing2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Long.hashCode(this.takeoff);
         return idx * 31 + Long.hashCode(this.landing);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof JumpView)) {
            return false;
         } else {
            JumpView jumpView = (JumpView)other;
            return !(this.takeoff != jumpView.takeoff) && (this.landing == jumpView.landing);
         }
      }
   }

   public static final class CoastState {
      public final Vec3 position;
      public final Vec3 velocity;
      public final float yaw;
      public final float pitch;
      public final Pose pose;
      public final boolean grounded;
      public final boolean sneaking;
      public final boolean sprinting;

      public CoastState(Vec3 position2, Vec3 velocity2, float yaw2, float pitch2, Pose pose2, boolean grounded2, boolean sneaking2, boolean sprinting2) {
         this.position = position2;
         this.velocity = velocity2;
         this.yaw = yaw2;
         this.pitch = pitch2;
         this.pose = pose2;
         this.grounded = grounded2;
         this.sneaking = sneaking2;
         this.sprinting = sprinting2;
      }

      public CoastState(PlayerPhysicsSimulator playerPhysicsSimulator) {
         this(
            playerPhysicsSimulator.getPosition(),
            playerPhysicsSimulator.getSecondaryPosition(),
            playerPhysicsSimulator.getFactorAlt(),
            playerPhysicsSimulator.getPrimaryFactor(),
            playerPhysicsSimulator.getPose(),
            playerPhysicsSimulator.isEnabled(),
            playerPhysicsSimulator.isDirectEnabled(),
            playerPhysicsSimulator.isInternalEnabled()
         );
      }

      public final boolean isPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator) {
         return this.position.distanceToSqr(playerPhysicsSimulator.getPosition()) < 1.0E-8
            && this.velocity.distanceToSqr(playerPhysicsSimulator.getSecondaryPosition()) < 1.0E-8
            && Math.abs(Mth.wrapDegrees(this.yaw - playerPhysicsSimulator.getFactorAlt())) < 0.01F
            && Math.abs(this.pitch - playerPhysicsSimulator.getPrimaryFactor()) < 0.01F
            && this.pose == playerPhysicsSimulator.getPose()
            && this.grounded == playerPhysicsSimulator.isEnabled()
            && this.sneaking == playerPhysicsSimulator.isDirectEnabled()
            && this.sprinting == playerPhysicsSimulator.isInternalEnabled();
      }

      @Override
      public String toString() {
         boolean sprinting2 = this.sprinting;
         boolean sneaking2 = this.sneaking;
         boolean grounded2 = this.grounded;
         Pose pose2 = this.pose;
         float pitch2 = this.pitch;
         float yaw2 = this.yaw;
         Vec3 velocity2 = this.velocity;
         Vec3 position2 = this.position;
         return "CoastState(position="
            + position2
            + ", velocity="
            + velocity2
            + ", yaw="
            + yaw2
            + ", pitch="
            + pitch2
            + ", pose="
            + pose2
            + ", grounded="
            + grounded2
            + ", sneaking="
            + sneaking2
            + ", sprinting="
            + sprinting2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.position.hashCode();
         idx = idx * 31 + this.velocity.hashCode();
         idx = idx * 31 + Float.hashCode(this.yaw);
         idx = idx * 31 + Float.hashCode(this.pitch);
         idx = idx * 31 + this.pose.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.grounded);
         idx = idx * 31 + Boolean.hashCode(this.sneaking);
         return idx * 31 + Boolean.hashCode(this.sprinting);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CoastState)) {
            return false;
         } else {
            CoastState coastState = (CoastState)other;
            if (!Objects.equals(this.position, coastState.position)) {
               return false;
            } else if (!Objects.equals(this.velocity, coastState.velocity)) {
               return false;
            } else if (Float.compare(this.yaw, coastState.yaw) != 0) {
               return false;
            } else if (Float.compare(this.pitch, coastState.pitch) != 0) {
               return false;
            } else if (this.pose != coastState.pose) {
               return false;
            } else if (this.grounded != coastState.grounded) {
               return false;
            } else {
               return !(this.sneaking != coastState.sneaking) && (this.sprinting == coastState.sprinting);
            }
         }
      }
   }

   public static final class FailedAfter {
      public final List items;
      public final Integer index;
      public final boolean enabled;
      public final double distance;
      public final boolean primaryEnabled;
      public int count;
      public int primaryCount;
      public final Lazy lazyValue;

      public FailedAfter(List items2, Integer index2, boolean enabled2, double distance2, boolean primaryEnabled2) {
         this.items = items2;
         this.index = index2;
         this.enabled = enabled2;
         this.distance = distance2;
         this.primaryEnabled = primaryEnabled2;
         this.lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) () -> FailedAfter.isFailedAfterPrimary(this)));
      }

      public final List getItems() {
         return this.items;
      }

      public final Integer getIndex() {
         return this.index;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final boolean isPrimaryEnabled() {
         return this.primaryEnabled;
      }

      public final int getCount() {
         return this.count;
      }

      public final void setCount(int count2) {
         this.count = count2;
      }

      public final int getPrimaryCount() {
         return this.primaryCount;
      }

      public final void setPrimaryCount(int primaryCount2) {
         this.primaryCount = primaryCount2;
      }

      public final boolean isState() {
         Lazy lazyValue2 = this.lazyValue;
         return (Boolean)lazyValue2.getValue();
      }

      public final boolean isFailedAfter(FailedAfter failedAfter) {
         return Math.abs(this.distance) <= Double.MAX_VALUE && this.distance + (double)1 <= failedAfter.distance;
      }

      @Override
      public String toString() {
         String str;
         if (this.enabled) {
            str = "failed after " + this.items.size() + " ticks";
         } else if (this.index != null) {
            str = "milestone in " + this.index + " ticks";
         } else {
            int count2 = this.items.size();
            String text2 = "%.1f";
            Object[] objs = new Object[]{this.distance};
            str = "short of the milestone after " + count2 + " ticks (score " + String.format(text2, objs) + ")";
         }

         return str;
      }

      public static final boolean isFailedAfterPrimary(FailedAfter failedAfter) {
         Iterable items2 = failedAfter.items;
         boolean flag;
         if (items2 instanceof Collection && ((Collection)items2).isEmpty()) {
            flag = false;
         } else {
            for (Object item : items2) {
               StateData stateData = (StateData)item;
               PrimaryPositionEntry primaryPositionEntry = WalkPathExecutor.accessSecondaryStateValue(stateData.getWalkConfig().getPathWalker());
               if ((primaryPositionEntry != null) && (!primaryPositionEntry.isEnabled())) {
                  return true;
               }
            }

            flag = false;
         }

         return flag;
      }
   }

   public static final class SecondaryPositionEntry {
      public final Vec3 position;
      public final int count;
      public final int primaryCount;
      public final boolean enabled;
      public final double distance;

      public SecondaryPositionEntry(Vec3 position2, int count2, int primaryCount2, boolean enabled2, double distance2) {
         this.position = position2;
         this.count = count2;
         this.primaryCount = primaryCount2;
         this.enabled = enabled2;
         this.distance = distance2;
      }

      public SecondaryPositionEntry(Vec3 vec, int idx, int primaryCount, boolean flag, double doubleVal, int defaultMask, DefaultConstructorMarker defaultMarker) {
         if ((defaultMask & 16) != 0) {
            doubleVal = flag ? 2.2 : 0.0;
         }

         this(vec, idx, primaryCount, flag, doubleVal);
      }

      public final Vec3 getPosition() {
         return this.position;
      }

      public final int getCount() {
         return this.count;
      }

      public final int getPrimaryCount() {
         return this.primaryCount;
      }

      public final double getDistance() {
         return this.distance;
      }
   
      public SecondaryPositionEntry(Vec3 vec, int idx, int primaryCount, boolean flag) {
         this(vec, idx, primaryCount, flag, 0.0, 16, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class Holder extends RuntimeException {
      @Override
      public Throwable fillInStackTrace() {
         return this;
      }
   }

   public static final class Route {
      public final Object payload;
      public final PredictiveRoute clientClass;
      public final int count;
      public final PredictiveGoal primaryClientClass;
      public final PlanKey nestedState;
      public final Object primaryNestedState;
      public final Vec3 position;
      public final Map lookupMap;
      public final MovementInputDriver.Intent secondaryNestedState;
      public final boolean enabled;
      public final boolean primaryEnabled;
      public final boolean secondaryEnabled;
      public final Set itemSet;
      public final long timestamp;

      public Route(
         Object payload2,
         PredictiveRoute clientClass2,
         int count2,
         PredictiveGoal primaryClientClass2,
         PlanKey nestedState2,
         Object primaryNestedState2,
         Vec3 position2,
         Map lookupMap2,
         MovementInputDriver.Intent secondaryNestedState2,
         boolean enabled2,
         boolean primaryEnabled2,
         boolean secondaryEnabled2,
         Set itemSet2,
         long timestamp2
      ) {
         this.payload = payload2;
         this.clientClass = clientClass2;
         this.count = count2;
         this.primaryClientClass = primaryClientClass2;
         this.nestedState = nestedState2;
         this.primaryNestedState = primaryNestedState2;
         this.position = position2;
         this.lookupMap = lookupMap2;
         this.secondaryNestedState = secondaryNestedState2;
         this.enabled = enabled2;
         this.primaryEnabled = primaryEnabled2;
         this.secondaryEnabled = secondaryEnabled2;
         this.itemSet = itemSet2;
         this.timestamp = timestamp2;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final String resolveText(Route route) {
         return this.payload != route.payload || this.clientClass != route.clientClass || this.count != route.count || !Objects.equals(this.primaryClientClass, route.primaryClientClass)
            ? "route"
            : (
               Objects.equals(this.nestedState, route.nestedState) && Objects.equals(this.primaryNestedState, route.primaryNestedState)
                  ? (
                     Objects.equals(this.position, route.position)
                           && Objects.equals(this.lookupMap, route.lookupMap)
                           && Objects.equals(this.secondaryNestedState, route.secondaryNestedState)
                           && this.enabled == route.enabled
                           && this.primaryEnabled == route.primaryEnabled
                        ? (this.secondaryEnabled != route.secondaryEnabled ? "sprint" : (!Objects.equals(this.itemSet, route.itemSet) ? "effects" : null))
                        : "view"
                  )
                  : "settings"
            );
      }
   }

   public static final class PlanKey {
      public final double reachDistance;
      public final PathfindingEngine.SneakPolicy sneakPolicy;
      public final double nearEndSneakDistance;
      public final boolean continueSneakWhenDone;
      public final boolean waitForPlayerToStop;
      public final boolean jumpOffEdge;
      public final boolean noRotations;
      public final boolean filtered;

      public PlanKey(double reachDistance2, PathfindingEngine.SneakPolicy sneakPolicy2, double nearEndSneakDistance2, boolean continueSneakWhenDone2, boolean waitForPlayerToStop2, boolean jumpOffEdge2, boolean noRotations2, boolean filtered2) {
         this.reachDistance = reachDistance2;
         this.sneakPolicy = sneakPolicy2;
         this.nearEndSneakDistance = nearEndSneakDistance2;
         this.continueSneakWhenDone = continueSneakWhenDone2;
         this.waitForPlayerToStop = waitForPlayerToStop2;
         this.jumpOffEdge = jumpOffEdge2;
         this.noRotations = noRotations2;
         this.filtered = filtered2;
      }

      public PlanKey(PathfindingEngine.Settings settings) {
         this(
            settings.getThreshold(),
            settings.getWalk().getSneakPolicy(),
            settings.getWalk().getNearEndSneakDistance(),
            settings.getWalk().isContinueSneakWhenDone(),
            settings.getWalk().isWaitForPlayerToStop(),
            settings.getWalk().isJumpOffEdge(),
            settings.getWalk().isNoRotations(),
            settings.hasSettingsNow()
         );
      }

      @Override
      public String toString() {
         boolean filtered2 = this.filtered;
         boolean noRotations2 = this.noRotations;
         boolean jumpOffEdge2 = this.jumpOffEdge;
         boolean waitForPlayerToStop2 = this.waitForPlayerToStop;
         boolean continueSneakWhenDone2 = this.continueSneakWhenDone;
         double nearEndSneakDistance2 = this.nearEndSneakDistance;
         PathfindingEngine.SneakPolicy sneakPolicy2 = this.sneakPolicy;
         double reachDistance2 = this.reachDistance;
         return "PlanKey(reachDistance="
            + reachDistance2
            + ", sneakPolicy="
            + sneakPolicy2
            + ", nearEndSneakDistance="
            + nearEndSneakDistance2
            + ", continueSneakWhenDone="
            + continueSneakWhenDone2
            + ", waitForPlayerToStop="
            + waitForPlayerToStop2
            + ", jumpOffEdge="
            + jumpOffEdge2
            + ", noRotations="
            + noRotations2
            + ", filtered="
            + filtered2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Double.hashCode(this.reachDistance);
         idx = idx * 31 + this.sneakPolicy.hashCode();
         idx = idx * 31 + Double.hashCode(this.nearEndSneakDistance);
         idx = idx * 31 + Boolean.hashCode(this.continueSneakWhenDone);
         idx = idx * 31 + Boolean.hashCode(this.waitForPlayerToStop);
         idx = idx * 31 + Boolean.hashCode(this.jumpOffEdge);
         idx = idx * 31 + Boolean.hashCode(this.noRotations);
         return idx * 31 + Boolean.hashCode(this.filtered);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PlanKey)) {
            return false;
         } else {
            PlanKey planKey = (PlanKey)other;
            if (Double.compare(this.reachDistance, planKey.reachDistance) != 0) {
               return false;
            } else if (this.sneakPolicy != planKey.sneakPolicy) {
               return false;
            } else if (Double.compare(this.nearEndSneakDistance, planKey.nearEndSneakDistance) != 0) {
               return false;
            } else if (this.continueSneakWhenDone != planKey.continueSneakWhenDone) {
               return false;
            } else if (this.waitForPlayerToStop != planKey.waitForPlayerToStop) {
               return false;
            } else if (this.jumpOffEdge != planKey.jumpOffEdge) {
               return false;
            } else {
               return !(this.noRotations != planKey.noRotations) && (this.filtered == planKey.filtered);
            }
         }
      }
   }
}
