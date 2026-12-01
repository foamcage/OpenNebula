package zip.nebula.client.util.pathfinding.walk;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.waypoint.RouteJump;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.physics.MovementInputDriver;
import zip.nebula.client.util.pathfinding.physics.PathLookController;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.search.PredictiveRoute;

/** Tick orchestration and recovery phase for {@link WalkPathExecutor}. */
final class WalkPathTickStep {
    private WalkPathTickStep() {}

    static void evaluateTick(WalkPathExecutor self, long longVal, boolean flag) {
      Object obj = null;
      boolean matched = false;
      int idx = 0;
      Integer intVal = null;
      boolean matched2 = false;
      boolean matched3 = false;
      Integer count = null;
      boolean matched4 = false;
      Integer nextCount = null;
      boolean matched5 = false;
      Vec3 vec = null;
      long val = self.resolveTimestamp();
      self.processTimestamp(longVal, val);
      self.count = 0;
      self.primaryCount = 0;
      self.secondaryCount = 0;
      self.alternateCount = 0;
      self.primaryTimestamp = 0L;
      self.entries.clear();
      self.entryMap.clear();
      self.primaryEntryMap.clear();
      self.alternateStateValue = null;
      self.secondaryItems = CollectionsKt.emptyList();
      self.primaryEnabled = false;
      self.secondaryEnabled = flag && !self.alternateEnabled;
      self.pair = null;
      self.primaryText = "no completed candidate";
      PlayerPhysicsSimulator simPlayerState = self.walkConfig.getSimPlayerState();
      PathfindingEngine.Settings component = self.walkConfig.getComponent();
      self.internalCount = !self.enabled && !component.getWalk().isNoRotations() ? self.internalCount + 1 : 0;
      WalkPathModels.PlanKey planKey = new WalkPathModels.PlanKey(component);
      if (!Objects.equals(planKey, self.primaryNestedState)) {
         self.pendingQueue.clear();
         self.primaryStateValue = null;
         self.secondaryNestedState = new WalkPathParkour(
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
         self.fallbackEnabled = false;
         self.directEnabled = false;
         self.primaryNestedState = planKey;
      }

      Vec3 primaryPosition2 = self.primaryPosition;
      if (primaryPosition2 != null) {
         self.distance = simPlayerState.getPosition().distanceTo(primaryPosition2);
         if (self.distance > 0.05) {
            self.secondaryNestedState = new WalkPathParkour(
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
            self.fallbackEnabled = false;
            self.pendingQueue.clear();
            self.primaryStateValue = null;
         }
      } else {
      }

      if (self.movementDriver.computeFactor(simPlayerState.getFactorAlt(), simPlayerState.getPrimaryFactor()) != MovementInputDriver.PrimaryMode.EXACT) {
         self.pendingQueue.clear();
         self.primaryStateValue = null;
      }

      if (!flag) { self.isEnabled(false); }

      self.initialCount = self.walkConfig.getWalkProgress().getPathIndex();
      LocalPlayer player = MinecraftAccessor.getPlayer();
      MobEffectInstance effect = player.getEffect(MobEffects.LEVITATION);
      self.extendedEnabled = effect != null && (effect.isInfiniteDuration() || effect.getDuration() > 50);
      self.internalEnabled = !player.isMobilityRestricted()
         && (player.getFoodData().hasEnoughFood() || player.getAbilities().mayfly)
         && (!player.isUsingItem() || ((UseEffects)player.getUseItem().getOrDefault(DataComponents.USE_EFFECTS, UseEffects.DEFAULT)).canSprint());
      self.processTargetAlternate();
      self.processTargetPrimary();
      int index = RangesKt.coerceAtMost(self.walkConfig.getWalkProgress().getPathIndex(), CollectionsKt.getLastIndex(self.walkConfig.getItems()));
      Vec3 vec2 = self.secondaryClientClass.waypointAt(index);
      self.walkConfig.setTargetPosition(vec2);
      boolean isPlayerPhysicsSimulatorPrimary = self.isPlayerPhysicsSimulatorPrimary(simPlayerState);
      if (!simPlayerState.getActiveEnabledComponent()) {
         self.directEnabled = false;
      }

      if (simPlayerState.getActiveEnabledComponent() && !self.directEnabled && self.isPlayerPhysicsSimulatorFiltered(simPlayerState, index)) {
         self.directEnabled = true;
         self.pendingQueue.clear();
      }

      self.secondaryClientClass.evaluateTurnCorner(index, (Function2) (fromVec, toVec) -> WalkPathExecutor.isWalkPathExecutor(self, (Vec3) fromVec, (Vec3) toVec));
      self.secondaryClientClass.evaluateTurnCorner(index + 1, ((kotlin.jvm.functions.Function2) (_a0, _a1) -> WalkPathExecutor.isWalkPathExecutor((WalkPathExecutor)(self), ((Vec3) _a0), ((Vec3) _a1))));
      self.secondaryPosition = self.resolvePositionPrimary(index);
      if (self.enabled && !component.getWalk().isNoRotations()) {
         self.alternateClientClass.configureForNode(simPlayerState, index, component);
      }

      boolean matched6 = simPlayerState.isEnabled() || simPlayerState.isStateAlternate() || simPlayerState.isStatePrimary() && simPlayerState.getSecondaryPosition().y > -0.3;
      boolean matched7 = simPlayerState.isEnabled() || simPlayerState.isStatePrimary() || simPlayerState.isStateAlternate();
      if (matched6) {
         self.value = null;
      } else if (!matched7 && self.value == null) {
         Double secondaryValue2 = self.secondaryValue;
         Double value = secondaryValue2;
         if (secondaryValue2 == null) {
            value = simPlayerState.getDistanceAlternate() + simPlayerState.getDistanceAlt();
         }

         self.value = value;
      }

      if (effect != null) {
         self.value = simPlayerState.getDistanceAlternate();
      }

      Double value2;
      if (matched7) {
         value2 = null;
      } else {
         Double primaryValue2 = self.primaryValue;
         double value3 = primaryValue2 != null ? primaryValue2 : simPlayerState.getDistanceAlternate();
         double distanceAlternate = simPlayerState.getDistanceAlternate();
         value2 = Math.max(value3, distanceAlternate);
      }

      self.primaryValue = value2;
      if (matched7) {
         self.secondaryValue = simPlayerState.getDistanceAlternate();
      }

      WalkPathExecutor walkPathExecutor = self;
      PathLookController.Flight alternateNestedState2 = self.alternateNestedState;
      PathLookController.Flight flight;
      if (alternateNestedState2 != null) {
         PathLookController.Flight flight2;
         if (!matched6) {
            flight2 = PathLookController.Flight.copyWithDefaults(alternateNestedState2, null, null, 0.0, 6, null);
         } else {
            flight2 = alternateNestedState2.getTakeoff() != null ? alternateNestedState2 : null;
         }

         PathLookController.Flight flight3 = flight2;
         walkPathExecutor = self;
         flight = flight3;
      } else {
         flight = null;
      }

      walkPathExecutor.alternateNestedState = flight;
      self.alternateClientClass.setActiveFlight(self.alternateNestedState);
      self.processTargetSecondary();
      double value4 = self.secondaryClientClass.remainingDistanceFrom(simPlayerState.getPosition(), index);
      if (value4 < self.extendedDistance - 0.025) {
         self.extendedDistance = value4;
         self.fallbackCount = 0;
      } else if (simPlayerState.isEnabled() || simPlayerState.isStatePrimary() || simPlayerState.isStateAlternate()) {
         int index2 = self.fallbackCount++;
      }

      boolean matched8 = simPlayerState.isPrimaryEnabled() && (self.stateValue.getForward() != 0 || self.stateValue.getStrafe() != 0);
      self.directCount = simPlayerState.isEnabled() && !simPlayerState.isStatePrimary() && matched8 && simPlayerState.getSecondaryPosition().horizontalDistanceSqr() < 1.0E-4 ? self.directCount + 1 : 0;
      if (self.fallbackCount >= 60 || self.directCount >= 20 && self.fallbackCount >= 20) {
         self.secondaryEnabled = true;
         self.fallbackCount = 0;
         self.directCount = 0;
      }

      boolean matched9 = self.alternateEnabled
         && index == CollectionsKt.getLastIndex(self.walkConfig.getItems())
         && self.primaryClientClass.isPlayerPhysicsSimulator(simPlayerState, component.getThreshold())
         && (simPlayerState.isEnabled() || simPlayerState.isStatePrimary() || simPlayerState.isStateAlternate());
      if (simPlayerState.getActiveEnabledComponent() || simPlayerState.isStatePrimary() || self.directEnabled) {
         Vec3 position2 = self.primaryClientClass.getPosition();
         double horizDist = WorldUtils.horizontalDistance(simPlayerState.getPosition(), position2);
         double value5 = Math.abs(simPlayerState.getDistanceAlternate() - position2.y);
         WalkSessionContext walkConfig2 = self.walkConfig;
         int lastIndex = CollectionsKt.getLastIndex(self.walkConfig.getItems());
         Vec3 position3 = simPlayerState.getPosition();
         boolean alternateEnabled2 = self.alternateEnabled;
         boolean directEnabled2 = self.directEnabled;
         boolean isStatePrimary = simPlayerState.isStatePrimary();
         boolean activeEnabledComponent = simPlayerState.getActiveEnabledComponent();
         boolean isEnabled = simPlayerState.isEnabled();
         Vec3 secondaryPosition2 = simPlayerState.getSecondaryPosition();
         BlockPos support = self.primaryClientClass.getSupport();
         BlockPos water = self.primaryClientClass.getWater();
         BlockPos blockPos = simPlayerState.getBlockPos();
         BlockPos pos = water;
         BlockPos pos2 = support;
         Vec3 vec3 = secondaryPosition2;
         boolean matched10 = isEnabled;
         boolean matched11 = activeEnabledComponent;
         boolean matched12 = isStatePrimary;
         boolean matched13 = directEnabled2;
         boolean matched14 = alternateEnabled2;
         Vec3 vec4 = position3;
         int index3 = lastIndex;
         walkConfig2.recordText(
            "SWIM_ENDPOINT index="
               + index
               + "/"
               + index3
               + " pos="
               + vec4
               + " target="
               + vec2
               + " final="
               + position2
               + " horizontal="
               + horizDist
               + " vertical="
               + value5
               + " goalValid="
               + matched14
               + " canFinish="
               + matched9
               + " capture="
               + matched13
               + " inFluid="
               + matched12
               + " touching="
               + matched11
               + " onGround="
               + matched10
               + " velocity="
               + vec3
               + " goalSupport="
               + pos2
               + " goalWater="
               + pos
               + " actualSupport="
               + blockPos
         );
      }

      WalkPathModels.SecondaryMode secondaryMode;
      if (matched9) {
         secondaryMode = self.resolveTargetPrimary();
      } else {
         self.primaryStateValue = null;
         secondaryMode = WalkPathModels.SecondaryMode.UNSAFE;
      }

      WalkPathModels.SecondaryMode secondaryMode2 = secondaryMode;
      if (matched9 && simPlayerState.getActiveEnabledComponent()) {
         int index4;
         label2839: {
            obj = self.walkConfig;
            WalkPathModels.PrimaryStateData primaryStateValue2 = self.primaryStateValue;
            if (primaryStateValue2 != null) {
               ArrayDeque pendingQueue2 = primaryStateValue2.getPendingQueue();
               if (pendingQueue2 != null) {
                  int count2 = pendingQueue2.size();
                  index4 = count2;
                  break label2839;
               }
            }

            index4 = 0;
         }

         Vec3 position4 = simPlayerState.getPosition();
         Vec3 secondaryPosition3 = simPlayerState.getSecondaryPosition();
         Vec3 position5 = self.primaryClientClass.getPosition();
         double threshold = component.getThreshold();
         Vec3 vec5 = position5;
         Vec3 vec6 = secondaryPosition3;
         Vec3 vec7 = position4;
         int index5 = index4;
         ((WalkSessionContext)(obj)).recordText(
            "SWIM_RELEASE status="
               + secondaryMode2
               + " forecastTicks="
               + index5
               + " position="
               + vec7
               + " velocity="
               + vec6
               + " goal="
               + vec5
               + " radius="
               + threshold
         );
      }

      if (secondaryMode2 == WalkPathModels.SecondaryMode.PENDING) {
         self.primaryText = "release forecast";
         self.movementDriver.resolvePlayerPhysicsSimulator(simPlayerState, self.enabled && !component.getWalk().isNoRotations());
         self.stateValue = self.createTargetPrimary();
         self.stateValue.applyPlayerPhysicsSimulator(simPlayerState);
         self.processPlayerPhysicsSimulator(simPlayerState);
         WalkPathExecutor.invokeWithDefaultsAlt(self, simPlayerState, null, 2, null);
         WalkPathModels.PrimaryStateData primaryStateValue3 = self.primaryStateValue;
         if (primaryStateValue3 != null) {
            WalkPathModels.CoastState coastState = (WalkPathModels.CoastState)primaryStateValue3.getPendingQueue().removeFirstOrNull();
            if (coastState != null && coastState.isPlayerPhysicsSimulator(simPlayerState)) { primaryStateValue3.setStateValue(coastState); } else {
               self.primaryStateValue = null;
            }
         } else {
         }

         self.primaryPosition = simPlayerState.getPosition();
         WalkPathExecutor.invokeWithDefaults(self, longVal, 0L, 0, 0L, 14, null);
      } else if (secondaryMode2 == WalkPathModels.SecondaryMode.SAFE) {
         self.primaryText = "arrival";
         self.primaryStateValue = null;
         float factorAlt = simPlayerState.getFactorAlt();
         float primaryFactor = simPlayerState.getPrimaryFactor();
         MovementInputDriver.TickRotation tickRotation = WalkPathExecutor.invokeWithDefaults(
            self, self.movementDriver, simPlayerState, index, null, false, null, false, null, null, 0, self.secondaryPosition, 1016, null
         );
         boolean matched15 = tickRotation.isLookingAtTarget()
            && Math.abs(Mth.wrapDegrees(tickRotation.getTargetYaw() - factorAlt)) < 1.0F
            && Math.abs(tickRotation.getTargetPitch() - primaryFactor) < 1.0F;
         self.stateValue = self.createTargetPrimary();
         self.stateValue.applyPlayerPhysicsSimulator(simPlayerState);
         if (!component.getWalk().isNoRotations() && component.isActive() && component.getTargetPosition() != null && !matched15) {
            self.processPlayerPhysicsSimulator(simPlayerState);
            WalkPathExecutor.invokeWithDefaultsAlt(self, simPlayerState, null, 2, null);
         } else {
            self.walkConfig.updateSessionContextNow();
         }

         self.primaryPosition = simPlayerState.getPosition();
         WalkPathExecutor.invokeWithDefaults(self, longVal, 0L, 0, 0L, 14, null);
      } else {
         self.processPlayerPhysicsSimulator(simPlayerState, index);
         if (!self.isStateExtended() && !self.isCountPrimary(index) && !self.hasCountSecondary(index)) {
            long nowNanos = System.nanoTime();
            self.fallbackTimestamp = val;
            self.processTimestamp(nowNanos, val);
            int count3 = self.count;
            int index6 = (int)(((double)val / self.primaryDistance - 2.0) / 3.0);
            int index7 = RangesKt.coerceIn(index6, simPlayerState.isStatePrimary() ? 4 : 2, simPlayerState.isStatePrimary() ? 16 : 12);
            boolean matched16 = !simPlayerState.isStatePrimary()
               && (!component.getWalk().isJumpOffEdge() || !((KeyNode)self.walkConfig.getItems().get(index)).isEdge());
            AlternatePositionEntry alternatePositionEntry = simPlayerState.isEnabled() && !simPlayerState.isStatePrimary()
               ? new AlternatePositionEntry(
                  self,
                  new WalkPathParkour(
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
                  ),
                  index,
                  index7,
                  0,
                  8,
                  null
               )
               : null;
            WalkPathCandidate candidate;
            if (alternatePositionEntry != null) {
               candidate = WalkPathExecutor.invokeWithDefaults(self, alternatePositionEntry, null, 2, null);
            } else {
               candidate = null;
            }

            WalkPathCandidate candidate2 = candidate;
            AlternatePositionEntry alternatePositionEntry2;
            if (alternatePositionEntry != null) {
               alternatePositionEntry2 = alternatePositionEntry.isResolvedEnabled() ? alternatePositionEntry : null;
            } else {
               alternatePositionEntry2 = null;
            }

            AlternatePositionEntry alternatePositionEntry3 = alternatePositionEntry2;
            Double value6;
            if (alternatePositionEntry3 != null) {
               value6 = alternatePositionEntry3.getDistance() - self.secondaryClientClass.remainingDistanceFrom(alternatePositionEntry3.getPosition().getPosition(), alternatePositionEntry3.getFallbackCount());
            } else {
               value6 = null;
            }

            Double value7 = value6;
            Vec3 vec8;
            if (alternatePositionEntry3 != null) {
               vec8 = candidate2 != null && alternatePositionEntry3.getPosition().isPrimaryEnabled()
                  ? alternatePositionEntry3.getPosition().getAlternatePosition().normalize()
                  : self.secondaryClientClass.waypointAt(alternatePositionEntry3.getFallbackCount()).subtract(alternatePositionEntry3.getPrimaryPosition()).multiply(1.0, 0.0, 1.0).normalize();
            } else {
               vec8 = null;
            }

            Vec3 vec9;
            label2807: {
               vec9 = vec8;
               if (alternatePositionEntry3 != null && alternatePositionEntry3.getPosition().isPrimaryEnabled()) {
                  Iterable intRange = (Iterable)(
                     new IntRange(alternatePositionEntry3.getFallbackCount(), Math.min(alternatePositionEntry3.getFallbackCount() + 1, CollectionsKt.getLastIndex(self.walkConfig.getItems())))
                  );
                  boolean matched17;
                  if (intRange instanceof Collection && ((Collection)intRange).isEmpty()) {
                     matched17 = false;
                  } else {
                     label3124: {
                        Iterator it = intRange.iterator();

                        while (it.hasNext()) {
                           int index8 = ((IntIterator)it).nextInt();
                           if (self.secondaryClientClass.waypointAt(index8).y > alternatePositionEntry3.getPosition().getDistanceAlternate() + 0.5) {
                              matched17 = true;
                              break label3124;
                           }
                        }

                        matched17 = false;
                     }
                  }

                  if (matched17) {
                     matched = true;
                     break label2807;
                  }
               }

               matched = false;
            }

            boolean matched18 = matched;
            Integer altCount;
            if (alternatePositionEntry3 != null) {
               label2781: {
                  AlternatePositionEntry alternatePositionEntry4 = alternatePositionEntry3;
                  Vec3 vec10 = candidate2 != null && alternatePositionEntry3.getPosition().isPrimaryEnabled() ? vec9 : null;
                  if (vec10 != null) {
                     Vec3 vec11 = vec10;
                     List entries2 = alternatePositionEntry3.getEntries();
                     int index9 = 0;
                     int index10 = 0;
                     Iterator it2 = entries2.iterator();

                     idx = -1;
                     while (it2.hasNext()) {
                        Object item = it2.next();
                        WalkPathPlanStep planStep = (WalkPathPlanStep)item;
                        if (alternatePositionEntry4.getPosition().getPosition().subtract(planStep.getEnd()).dot(vec11) <= 0.05
                           && planStep.getEnd().subtract(alternatePositionEntry4.getPosition().getPosition()).horizontalDistanceSqr() <= 4.0) {
                           idx = index10;
                           break;
                        }

                        index10++;
                     }

                     Integer prevCount = idx;
                     index9 = prevCount.intValue();
                     Integer targetCount = ((0 <= index9) && (index9 < alternatePositionEntry4.getInternalCount())) ? prevCount : null;
                     if (targetCount != null) {
                        intVal = targetCount;
                        break label2781;
                     }
                  }

                  intVal = alternatePositionEntry4.getInternalCount();
               }

               altCount = intVal;
            } else {
               altCount = null;
            }

            Integer currentCount;
            label2755: {
               currentCount = altCount;
               boolean matched19 = currentCount != null && currentCount == 0 && simPlayerState.getSecondaryPosition().horizontalDistanceSqr() < 4.0E-4;
               if (alternatePositionEntry3 != null && !matched18 && !matched19) {
                  Iterable intRange2 = (Iterable)(
                     new IntRange(index, Math.min(Math.max(alternatePositionEntry3.getFallbackCount(), index) + 2, CollectionsKt.getLastIndex(self.walkConfig.getItems())))
                  );
                  boolean matched20;
                  if (intRange2 instanceof Collection && ((Collection)intRange2).isEmpty()) {
                     matched20 = false;
                  } else {
                     label3127: {
                        Iterator it3 = intRange2.iterator();

                        while (it3.hasNext()) {
                           int index11 = ((IntIterator)it3).nextInt();
                           if (self.secondaryClientClass.waypointAt(index11).y < simPlayerState.getDistanceAlternate() - 0.5) {
                              matched20 = true;
                              break label3127;
                           }
                        }

                        matched20 = false;
                     }
                  }

                  if (matched20) {
                     matched2 = true;
                     break label2755;
                  }
               }

               matched2 = false;
            }

            boolean matched21 = matched2;
            boolean matched22 = currentCount != null && currentCount <= 4;
            Integer nextIndex = matched18 ? currentCount : null;
            boolean matched23;
            if (alternatePositionEntry != null) {
               Integer fallbackIndex = alternatePositionEntry.getFallbackIndex();
               matched23 = fallbackIndex != null && fallbackIndex == 0;
            } else {
               matched23 = false;
            }

            boolean matched24;
            label3104: {
               matched24 = matched23 && vec2.y > simPlayerState.getDistanceAlternate() + 0.5;
               label2706:
               if (alternatePositionEntry != null && !alternatePositionEntry.isCachedEnabled() && candidate2 != null) {
                  if (candidate2.getEndIndex() <= index) {
                     Vec3 end = ((WalkPathPlanStep)CollectionsKt.last(candidate2.getSteps())).getEnd();
                     if (end.subtract(vec2).horizontalDistance() <= 1.0 && end.y < vec2.y - 0.5) {
                        break label2706;
                     }
                  }

                  matched3 = false;
                  break label3104;
               }

               matched3 = true;
            }

            boolean matched25;
            boolean matched26;
            RouteJump routeJump;
            matched25 = matched3;
            matched26 = ((KeyNode)self.walkConfig.getItems().get(index)).isClimbable()
               && vec2.subtract(simPlayerState.getPosition()).horizontalDistance() < 0.5;
            routeJump = simPlayerState.isEnabled() && !simPlayerState.isStatePrimary() ? self.walkConfig.getWalkRouteComponent().findJumpEndingAt(index) : null;
            label2688:
            if (routeJump != null) {
               if (alternatePositionEntry != null) {
                  count = alternatePositionEntry.getDirectIndex();
                  if (count != null) {
                     break label2688;
                  }
               }

               count = alternatePositionEntry != null ? alternatePositionEntry.getSecondaryIndex() : null;
            } else {
               count = null;
            }

            Integer fallbackCount;
            Integer extraCount;
            boolean matched27;
            label2654: {
               fallbackCount = count;
               extraCount = !simPlayerState.isEnabled()
                  ? null
                  : (
                     fallbackCount != null
                        ? index
                        : (
                           alternatePositionEntry3 == null || nextIndex == null && (!matched22 || matched21)
                              ? (
                                 (alternatePositionEntry3 != null || !(vec2.y > simPlayerState.getDistanceAlternate() + 0.5) || !matched25 && !matched26) && !matched24
                                    ? (
                                       component.getWalk().isJumpOffEdge() && ((KeyNode)self.walkConfig.getItems().get(index)).isEdge()
                                          ? index
                                          : null
                                    )
                                    : index
                              )
                              : alternatePositionEntry3.getFallbackCount()
                        )
                  );
               matched27 = extraCount != null;
               if (matched27) {
                  if (nextIndex != null && nextIndex == 0 || matched24) {
                     matched4 = true;
                     break label2654;
                  }
               }

               matched4 = false;
            }

            boolean matched28 = matched4;
            boolean matched29 = isPlayerPhysicsSimulatorPrimary && !self.directEnabled;
            boolean matched30 = !matched27
               && alternatePositionEntry3 == null
               && !simPlayerState.isStatePrimary()
               && !simPlayerState.isStateAlternate()
               && !self.extendedEnabled
               && !matched29
               && !self.directEnabled
               && self.internalEnabled
               && self.resolvePositionPrimary(simPlayerState, index) == null
               && self.hasPlayerPhysicsSimulator(simPlayerState);
            WalkPathParkour parkour;
            if (!simPlayerState.isStatePrimary() && !matched29 && self.secondaryNestedState.getStateValue() != WalkPathModels.PrimaryMode.SWIM && !self.secondaryNestedState.isAlternateEnabled()) {
               WalkPathParkour secondaryNestedState2 = self.secondaryNestedState;
               boolean matched31 = self.secondaryNestedState.isSecondaryEnabled() && self.isPlayerPhysicsSimulatorCached(simPlayerState, index);
               boolean matched32 = self.secondaryNestedState.isExtendedEnabled()
                  && self.secondaryClientClass.findUpcomingStepTarget(simPlayerState.getPosition(), index, PredictiveRoute.COMPANION.estimateMoveSpeed(simPlayerState)) != null;
               boolean matched33 = self.secondaryNestedState.isDirectEnabled() && matched30;
               boolean matched34 = self.secondaryNestedState.isCachedEnabled() && self.secondaryClientClass.requiresWaterAscent(simPlayerState, index);
               int index12 = simPlayerState.isStateAlternate() ? self.secondaryNestedState.getFallbackCount() : -1;
               parkour = WalkPathParkour.copyWithDefaults(
                  secondaryNestedState2,
                  null,
                  0.0F,
                  2,
                  -1,
                  null,
                  false,
                  false,
                  matched31,
                  0,
                  null,
                  false,
                  0,
                  false,
                  matched32,
                  false,
                  matched33,
                  matched34,
                  false,
                  index12,
                  false,
                  0,
                  0,
                  0.0F,
                  0,
                  false,
                  0.0F,
                  66723699,
                  null
               );
            } else {
               parkour = null;
            }

            WalkPathParkour parkour2 = parkour;
            LinkedHashSet set = new LinkedHashSet();
            if (alternatePositionEntry3 != null && matched16) {
               set.add(
                  new WalkPathParkour(WalkPathModels.PrimaryMode.WALK)
               );
            }

            if (self.isPlayerPhysicsSimulatorCached(simPlayerState, index)) {
               set.add(
                  new WalkPathParkour(WalkPathModels.PrimaryMode.WALK, true)
               );
            }

            Integer outerCount = alternatePositionEntry3 != null && !matched18 ? currentCount : (alternatePositionEntry != null ? alternatePositionEntry.getSecondaryIndex() : null);
            if (matched16
               && !matched18
               && simPlayerState.isEnabled()
               && simPlayerState.getSecondaryPosition().horizontalDistanceSqr() < 4.0E-4
               && outerCount != null
               && outerCount <= ArraysKt.first(WalkPathExecutor.COUNT_ARRAY)) {
               set.add(
                  new WalkPathParkour(WalkPathModels.PrimaryMode.WALK, 1)
               );
            }

            if (!simPlayerState.isStatePrimary() && matched27) {
               if (self.secondaryNestedState.getPrimaryCount() >= 0) { set.add(self.secondaryNestedState); }

               if (fallbackCount != null) {
                  if (routeJump == null) {
                     String str = "Required value was null.";
                     throw new IllegalStateException(str.toString());
                  }

                  if (routeJump.getJump().getTurnAt() >= 0) {
                     int[] idxs = WalkPathExecutor.FALLBACK_COUNT_ARRAY;
                     int index13 = 0;

                     for (int i = idxs.length; index13 < i; index13++) {
                        int index14 = idxs[index13];
                        set.add(
                           new WalkPathParkour(RangesKt.coerceAtLeast(fallbackCount - index14, 0), true, true)
                        );
                        int[] idxs2 = WalkPathExecutor.EXTENDED_COUNT_ARRAY;
                        int index15 = 0;

                        for (int j = idxs2.length; index15 < j; index15++) {
                           int index16 = idxs2[index15];
                           set.add(
                              new WalkPathParkour(RangesKt.coerceAtLeast(fallbackCount - index14, 0), true, true, index16)
                           );
                        }
                     }
                  }

                  boolean[] flags = new boolean[]{false, true};
                  boolean[] flags2 = flags;
                  int index17 = 0;

                  for (int k = flags.length; index17 < k; index17++) {
                     boolean matched35 = flags2[index17];
                     int[] idxs3 = WalkPathExecutor.FALLBACK_COUNT_ARRAY;
                     int index18 = 0;

                     for (int m = idxs3.length; index18 < m; index18++) {
                        int index19 = idxs3[index18];
                        set.add(
                           new WalkPathParkour(RangesKt.coerceAtLeast(fallbackCount - index19, 0), true, matched35)
                        );
                     }

                     if (alternatePositionEntry != null) {
                        Integer alternateIndex = alternatePositionEntry.getAlternateIndex();
                        if (alternateIndex != null) {
                           int index20 = alternateIndex.intValue();
                           Integer innerCount = index20 < fallbackCount ? alternateIndex : null;
                           if (innerCount != null) {
                              index20 = innerCount.intValue();
                              int[] idxs4 = WalkPathExecutor.FALLBACK_COUNT_ARRAY;
                              int index21 = 0;

                              for (int n = idxs4.length; index21 < n; index21++) {
                                 int index22 = idxs4[index21];
                                 set.add(
                                    new WalkPathParkour(RangesKt.coerceAtLeast(index20 - index22, 0), true, matched35)
                                 );
                              }
                              continue;
                           }
                        }
                     }

                  }
               } else if (nextIndex != null) {
                  int[] idxs5 = WalkPathExecutor.DIRECT_COUNT_ARRAY;
                  int index23 = 0;

                  for (int i2 = idxs5.length; index23 < i2; index23++) {
                     int index24 = idxs5[index23];
                     set.add(
                        new WalkPathParkour(RangesKt.coerceAtLeast(nextIndex - 1 - index24, 0))
                     );
                  }

                  if (nextIndex <= 4) {
                     set.add(
                        new WalkPathParkour(
                           WalkPathModels.PrimaryMode.WALK,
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
                           67108854,
                           null
                        )
                     );
                  }

                  if (extraCount == null) {
                     String text = "Required value was null.";
                     throw new IllegalStateException(text.toString());
                  }

                  int index25 = extraCount.intValue();
                  index23 = nextIndex;
                  if (((2 <= index23) && (index23 < 9))
                     && self.secondaryClientClass
                           .waypointAt(index25)
                           .subtract(PredictiveRoute.sampleLookaheadPointDefault(self.secondaryClientClass, index25, false, 0.0, null, 14, null))
                           .horizontalDistance()
                        < 6.0) {
                     int[] idxs6 = WalkPathExecutor.PRIMARY_COUNT_ARRAY;
                     int index26 = 0;

                     for (int i3 = idxs6.length; index26 < i3; index26++) {
                        int index27 = idxs6[index26];
                        set.add(
                           new WalkPathParkour(nextIndex - 1, RangesKt.coerceAtLeast(nextIndex - 1 - index27, 0))
                        );
                     }
                  }
               } else {
                  set.add(
                     new WalkPathParkour(
                        WalkPathModels.PrimaryMode.WALK,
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
                        67108854,
                        null
                     )
                  );
                  int[] idxs7 = WalkPathExecutor.INTERNAL_COUNT_ARRAY;
                  int index28 = 0;

                  for (int i4 = idxs7.length; index28 < i4; index28++) {
                     int index29 = idxs7[index28];
                     set.add(
                        new WalkPathParkour(index29)
                     );
                  }
               }

               if (matched28) {
                  if (extraCount == null) {
                     String text2 = "Required value was null.";
                     throw new IllegalStateException(text2.toString());
                  }

                  double distancePrimary = self.getDistancePrimary(self.secondaryClientClass.waypointAt(extraCount.intValue()), simPlayerState);
                  if (Math.abs(distancePrimary) <= Double.MAX_VALUE) {
                     set.add(
                        new WalkPathParkour(0, true)
                     );
                  }
               }

               if (matched28) {
                  float[] floatVals = new float[]{22.5F, -22.5F};
                  float[] floatVals2 = floatVals;
                  int index30 = 0;

                  for (int i5 = floatVals.length; index30 < i5; index30++) {
                     float amount = floatVals2[index30];
                     set.add(
                        new WalkPathParkour(amount, 1, 1)
                     );
                  }
               }
            }

            if (!simPlayerState.isEnabled() && !simPlayerState.isStatePrimary() && !simPlayerState.isStateAlternate() && !self.extendedEnabled && !matched29) {
               Iterable intRange3 = (Iterable)(new IntRange(index, Math.min(index + 1, CollectionsKt.getLastIndex(self.walkConfig.getItems()))));
               boolean matched36;
               if (intRange3 instanceof Collection && ((Collection)intRange3).isEmpty()) {
                  matched36 = false;
               } else {
                  label3137: {
                     Iterator it4 = intRange3.iterator();

                     while (it4.hasNext()) {
                        int index31 = ((IntIterator)it4).nextInt();
                        if (self.secondaryClientClass.waypointAt(index31).y > simPlayerState.getDistanceAlternate() + 0.5) {
                           matched36 = true;
                           break label3137;
                        }
                     }

                     matched36 = false;
                  }
               }

               if (matched36) {
                  set.add(
                     new WalkPathParkour(true)
                  );
                  set.add(
                     new WalkPathParkour(
                        WalkPathModels.PrimaryMode.WALK,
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
                        true,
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
                        67104766,
                        null
                     )
                  );
               }
            }

            RouteJump routeJump2;
            if (simPlayerState.isStateAlternate() && !simPlayerState.isStatePrimary()) {
               RouteJump routeJump3 = self.walkConfig.getWalkRouteComponent().findJumpEndingAt(index);
               if (routeJump3 != null) {
                  routeJump2 = ((KeyNode)self.walkConfig.getItems().get(routeJump3.getLaunch())).isClimbable() ? routeJump3 : null;
               } else {
                  routeJump2 = null;
               }
            } else {
               routeJump2 = null;
            }

            RouteJump routeJump4 = routeJump2;
            if (routeJump4 != null) {
               RouteJump routeJump5 = routeJump4;
               float[] floatVals3 = WalkPathExecutor.FACTOR_ARRAY;
               int index32 = 0;

               for (int i6 = floatVals3.length; index32 < i6; index32++) {
                  float amount2 = floatVals3[index32];
                  int[] idxs8 = WalkPathExecutor.SECONDARY_COUNT_ARRAY;
                  int[] idxs9 = idxs8;
                  Collection list = new ArrayList(idxs8.length);
                  int index33 = 0;

                  for (int i7 = idxs8.length; index33 < i7; index33++) {
                     int index34 = idxs9[index33];
                     list.add(RangesKt.coerceAtLeast(routeJump5.getJump().getLift() + index34, 0));
                  }

                  Iterator it5 = CollectionsKt.distinct((List)list).iterator();

                  while (it5.hasNext()) {
                     int index35 = ((Number)it5.next()).intValue();
                     float[] floatVals4 = WalkPathExecutor.PRIMARY_FACTOR_ARRAY;
                     int index36 = 0;

                     for (int i8 = floatVals4.length; index36 < i8; index36++) {
                        float amount3 = floatVals4[index36];
                        set.add(
                           new WalkPathParkour(amount2, true, index35, amount3)
                        );
                     }
                  }
               }
            } else {
            }

            if (!simPlayerState.isEnabled() && !simPlayerState.isStateAlternate() && !simPlayerState.isStatePrimary() && self.resolveCountAlternate(index) != null) {
               float[] floatVals5 = WalkPathExecutor.PRIMARY_FACTOR_ARRAY;
               int index37 = 0;

               for (int i9 = floatVals5.length; index37 < i9; index37++) {
                  float amount4 = floatVals5[index37];
                  set.add(
                     WalkPathParkour.copyWithDefaults(
                        self.secondaryNestedState,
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
                        amount4,
                        0,
                        false,
                        0.0F,
                        62914559,
                        null
                     )
                  );
               }
            }

            WalkPathModeEvaluator.addSpecialModeCandidates(self, matched29, simPlayerState, set, vec2, index, parkour2, alternatePositionEntry, currentCount, candidate2, matched30);

            WalkPathCandidateEvaluator.evaluateAndCommit(self, matched16, matched18, outerCount, set, simPlayerState, parkour2, alternatePositionEntry, candidate2, matched28, routeJump4, matched27, fallbackCount, nextIndex, alternatePositionEntry3, value7, index, index7, vec9, extraCount, nextCount, routeJump, matched29, matched5, vec, longVal, nowNanos, count3, currentCount, matched30, matched24);
         } else {
            WalkPathExecutor.invokeWithDefaults(self, longVal, 0L, 0, 0L, 14, null);
         }
      }
   }
}
