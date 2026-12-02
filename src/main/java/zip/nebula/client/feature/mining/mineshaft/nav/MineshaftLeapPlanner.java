package zip.nebula.client.feature.mining.mineshaft.nav;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.engine.LeapArcLeg;
import zip.nebula.client.util.pathfinding.search.LeapPlan;
import zip.nebula.client.util.pathfinding.search.LeapRoutePlanner;
import zip.nebula.client.util.pathfinding.engine.LeapSettings;
import zip.nebula.client.util.pathfinding.engine.NavDistanceField;
import zip.nebula.client.util.pathfinding.grid.PathBlockInfo;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
import zip.nebula.client.util.player.InteractionChecks;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockArea;
import zip.nebula.client.util.world.BlockPosCodec;
import zip.nebula.client.util.world.CachedBlockAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftColdEvaluator;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftCombatHelper;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftFailsafeGuard;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobFact;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCode;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftGeometryHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftLeapGeometry;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftMovementCommand;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftLootCounter;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftSessionState;
import zip.nebula.client.feature.mining.mineshaft.step.AbstractMineshaftStep;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepMetrics;
import zip.nebula.client.feature.mining.vein.route.MiningWalkabilityGraph;
public final class MineshaftLeapPlanner {
   public static final MineshaftLeapPlanner.Companion COMPANION = new MineshaftLeapPlanner.Companion(null);
   public final AbstractMineshaftStep context;
   public final String label;
   public final Function0 function;
   public final MineshaftRunState contextPrimary;
   public MineshaftLeapPlanner.Phase phase;
   public MineshaftLeapPlanner.ShortcutOption shortcutOption;
   public Vec3 vec;
   public double distance;
   public long timestamp;
   public MineshaftLeapPlanner.RouteTravelTimeTable contextSecondary;
   public NavDistanceField contextFallback;
   public LeapRoutePlanner contextExtra;
   public long timestampPrimary;
   public long timestampSecondary;
   public LeapPlan contextAux;
   public int tickCounter;
   public long timestampFallback;
   public long timestampExtra;
   public long timestampAux;
   public double distancePrimary;
   public RotationHandle contextNext;
   public List items;
   public int tickCounterPrimary;
   public Long elapsedMs;
   public ShaftPoint contextAlt;
   public MineshaftPathScore contextActive;
   public ShaftPoint contextCached;
   public long timestampNext;
   public Double score;
   public Long elapsedMsPrimary;
   public Boolean flag;
   public int tickCounterSecondary;
   public String labelPrimary;
   public boolean enabled;
   public static final List itemsPrimary;
   public static final List itemsSecondary;
   public static final Set itemSet;
   public static final Set itemSetPrimary;
   public static final Set itemSetSecondary;

   public MineshaftLeapPlanner(AbstractMineshaftStep context2, String label2, Function0 function2) {
      this.context = context2;
      this.label = label2;
      this.function = function2;
      this.contextPrimary = this.context.getMineshaftContext();
      this.phase = MineshaftLeapPlanner.Phase.IDLE;
      this.shortcutOption = MineshaftLeapPlanner.ShortcutOption.SHORTCUT;
      this.items = CollectionsKt.emptyList();
      this.labelPrimary = "";
   }

   public MineshaftLeapPlanner(AbstractMineshaftStep abstractMineshaftStep, String str, Function0 action, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         action = ((kotlin.jvm.functions.Function0) MineshaftLeapPlanner::getIndex);
      }

      this(abstractMineshaftStep, str, action);
   }

   public final void setFlag(Boolean flag2) {
      this.flag = flag2;
   }

   public final String getLabelPrimary() {
      return this.labelPrimary;
   }

   public final boolean isReady() {
      if (EnterMineshaftsFeature.INSTANCE.getUseLeaps()) {
         String[] strs = new String[]{"SILK_EDGE_SWORD"};
         if (SkyBlockMenuHelper.INSTANCE.resolveCount(strs) != null) {
            return true;
         }
      }

      return false;
   }

   public final String getLabel() {
      ShaftFacts shaftFactsAlt = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
      return this.resolveLabelForShaftFacts(shaftFactsAlt, shaftFactsAlt.getTick());
   }

   public final boolean isReadyPrimary() {
      return itemSet.contains(this.phase);
   }

   public final boolean isReadySecondary() {
      return itemSetSecondary.contains(this.phase);
   }

   public final boolean canHandleVec(Vec3 vec2) {
      boolean matched;
      if (this.vec != null) {
         Vec3 vec3 = this.vec;
         matched = vec3.distanceTo(vec2) <= 4.0;
      } else {
         matched = false;
      }

      return matched;
   }

   public final void applyVec(Vec3 vec2, double distance2, MineshaftLeapPlanner.ShortcutOption shortcutOption2, long timestamp2) {
      this.resetState();
      this.vec = vec2;
      this.distance = distance2;
      this.shortcutOption = shortcutOption2;
      this.phase = MineshaftLeapPlanner.Phase.IDLE;
      this.timestamp = timestamp2;
      this.tickCounterSecondary = 0;
      this.contextSecondary = null;
      this.score = null;
      this.labelPrimary = "";
      this.enabled = false;
   }

   public final void applyItems(List list) {
      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         PathPoint pathPoint = (PathPoint)item;
         list2.add(MineshaftVectorUtil.toPointDto(pathPoint.getFeet()));
      }

      List list3 = (List)list2;
      iterable = list;
      List list4 = list3;
      list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item2 : iterable) {
         PathPoint pathPoint2 = (PathPoint)item2;
         list2.add(pathPoint2.isStateSecondary());
      }

      List list5 = (List)list2;
      this.contextSecondary = new MineshaftLeapPlanner.RouteTravelTimeTable(list4, list5);
      this.score = null;
   }

   public final void applyTimestamp(long elapsedMsPrimary2) {
      Double value;
      label47: {
         if (this.contextSecondary != null) {
            MineshaftLeapPlanner.RouteTravelTimeTable contextSecondary2 = this.contextSecondary;
            MineshaftLeapPlanner.RouteTravelTimeTable routeTravelTimeTable = !MinecraftAccessor.getPlayer().onClimbable() ? contextSecondary2 : null;
            if (routeTravelTimeTable != null) {
               value = routeTravelTimeTable.getCumulativeWalkDistanceAt(this.getContextSecondary());
               break label47;
            }
         }

         value = null;
      }

      Double value2 = value;
      Double score2 = this.score;
      if (value2 != null && score2 != null) {
         Long elapsedMsPrimary3 = this.elapsedMsPrimary;
         if (((elapsedMsPrimary3 != null) && (elapsedMsPrimary2 == elapsedMsPrimary3 + 1L)) && Math.abs(value2 - score2) <= 3.0) {
            MineshaftRunState contextPrimary2 = this.contextPrimary;
            contextPrimary2.setAccumulatedSpeedDistance(contextPrimary2.getAccumulatedSpeedDistance() + (value2 - score2));
            MineshaftRunState contextPrimary3 = this.contextPrimary;
            long speedSampleTicks = contextPrimary3.getSpeedSampleTicks();
            contextPrimary3.setSpeedSampleTicks(speedSampleTicks + 1L);
         }
      }

      this.score = value2;
      this.elapsedMsPrimary = elapsedMsPrimary2;
   }

   public final MineshaftMovementCommand resolveContextForTimestamp(long longVal) {
      ShaftFacts shaftFactsAlt = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();

      return switch (this.phase) {
         case IDLE -> this.resolveContextForShaftFacts(shaftFactsAlt, longVal);
         case PLAN -> this.resolveContextForShaftFactsPrimary(shaftFactsAlt, longVal);
         case TO_LAUNCH -> this.resolveNoLeg(shaftFactsAlt, longVal);
         case SETTLE -> this.resolveContextForShaftFactsSecondary(shaftFactsAlt, longVal);
         case HAND -> this.resolveSilkEdge(shaftFactsAlt, longVal);
         case AIM -> this.resolveContextForShaftFactsFallback(shaftFactsAlt, longVal);
         case JUMP -> this.resolveContextForShaftFactsExtra(shaftFactsAlt, longVal);
         case PACKET -> this.resolveContextForTimestampSecondary(longVal);
         case FLIGHT -> this.resolveContextForTimestampFallback(longVal);
         case DONE -> {
            this.phase = MineshaftLeapPlanner.Phase.SPENT;
            yield MineshaftMovementCommand.Done.INSTANCE;
         }
         case SPENT -> this.shortcutOption == MineshaftLeapPlanner.ShortcutOption.ONLY
         ? (MineshaftMovementCommand)(new MineshaftMovementCommand.Failed(this.labelPrimary, this.enabled))
         : (MineshaftMovementCommand)MineshaftMovementCommand.Off.INSTANCE;
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public final void resetState() {
      this.updateState();
      this.contextExtra = null;
      this.contextFallback = null;
      this.contextAux = null;
      this.vec = null;
      this.phase = MineshaftLeapPlanner.Phase.SPENT;
   }

   private MineshaftMovementCommand resolveContextForShaftFacts(ShaftFacts shaftFacts, long longVal) {
      if (this.shortcutOption == MineshaftLeapPlanner.ShortcutOption.ONLY && longVal - this.timestamp > 200L) {
         return computeContext(this, "no plan in 10 s", false, 2, null);
      } else {
         String str = this.resolveLabelForShaftFacts(shaftFacts, longVal);
         if (str != null) {
            return this.shortcutOption == MineshaftLeapPlanner.ShortcutOption.ONLY ? this.resolveContextForLabel(str, true) : this.getContext();
         } else {
            if (this.shortcutOption == MineshaftLeapPlanner.ShortcutOption.SHORTCUT) {
               if (this.contextSecondary == null) {
                  return this.getContext();
               }

               MineshaftLeapPlanner.RouteTravelTimeTable contextSecondary2 = this.contextSecondary;
               if (contextSecondary2.estimateRemainingSeconds(this.resolveDistanceForShaftFacts(shaftFacts), this.getContextSecondary()) < 8.0) {
                  return computeContext(this, "", false, 2, null);
               }
            }

            MineshaftSessionState orBuildVoxelGrid = MineshaftLeapPlanner.MineshaftVoxelSync.INSTANCE.getOrBuildVoxelGrid(this.contextPrimary.getFossilTracker(), 3000000L);
            if (orBuildVoxelGrid != null) {
               MineshaftSessionState mineshaftSessionState = orBuildVoxelGrid;
               orBuildVoxelGrid = mineshaftSessionState.isState() ? mineshaftSessionState : null;
               if (orBuildVoxelGrid != null) {
                  MineshaftSessionState mineshaftSessionState2 = orBuildVoxelGrid;
                  MineshaftLeapPlanner.MineshaftVoxelSync.INSTANCE.syncNextLoadedChunk(this.contextPrimary.getFossilTracker());
                  long nowNanos = System.nanoTime();
                  if (mineshaftSessionState2.getMineshaftNavigator().stepBuildReverseGraph(3000000L) && System.nanoTime() - nowNanos <= 500000L) {
                     if (this.vec == null) {
                        return computeContext(this, "no goal", false, 2, null);
                     }

                     Vec3 vec2 = this.vec;
                     ShaftPoint contextSecondary3 = this.getContextSecondary();
                     NavDistanceField contextFallback2 = this.contextFallback;
                     if (contextFallback2 == null) {
                        this.contextFallback = new NavDistanceField(mineshaftSessionState2.getMineshaftNavigator(), contextSecondary3, MineshaftVectorUtil.toPointDto(vec2), this.distance);
                        return this.getContext();
                     }

                     if (this.shortcutOption == MineshaftLeapPlanner.ShortcutOption.SHORTCUT && this.contextPrimary.getSpeedSampleTicks() < 60L) {
                        return this.getContext();
                     }

                     NavDistanceField navDistanceField = contextFallback2.withStartPosition(contextSecondary3);
                     this.contextFallback = navDistanceField;
                     Double value = this.shortcutOption == MineshaftLeapPlanner.ShortcutOption.SHORTCUT
                        ? (this.contextSecondary != null ? this.contextSecondary.estimateRemainingSeconds(this.resolveDistanceForShaftFacts(shaftFacts), contextSecondary3) : null)
                        : null;
                     this.contextExtra = new LeapRoutePlanner(
                        navDistanceField,
                        new MineshaftLeapPlanner.PositionHolder(),
                        contextSecondary3,
                        MineshaftVectorUtil.toPointDto(vec2),
                        new LeapSettings(this.resolveDistanceForShaftFacts(shaftFacts), this.shortcutOption == MineshaftLeapPlanner.ShortcutOption.SHORTCUT),
                        this.resolveFunctionForShaftFacts(shaftFacts),
                        ((kotlin.jvm.functions.Function1) (_a0) -> MineshaftLeapPlanner.matchesMineshaftLeapPlanner((MineshaftLeapPlanner)(this), ((zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint) _a0))),
                        value
                     );
                     this.timestampPrimary = longVal;
                     this.timestampSecondary = 0L;
                     this.phase = MineshaftLeapPlanner.Phase.PLAN;
                     return this.getContext();
                  }

                  return this.getContext();
               }
            }

            return this.getContext();
         }
      }
   }

   private MineshaftMovementCommand resolveContextForShaftFactsPrimary(ShaftFacts shaftFacts, long longVal) {
      String str = null;
      String text = null;
      String text2 = null;
      if (this.shortcutOption == MineshaftLeapPlanner.ShortcutOption.ONLY && longVal - this.timestamp > 200L) {
         return computeContext(this, "no plan in 10 s", false, 2, null);
      } else if (this.contextExtra == null) {
         return computeContext(this, "no planner", false, 2, null);
      } else {
         LeapRoutePlanner contextExtra2 = this.contextExtra;
         long nowNanos = System.nanoTime();
         boolean matched = contextExtra2.stepBudgeted(this.shortcutOption == MineshaftLeapPlanner.ShortcutOption.ONLY ? 6000000L : 3000000L);
         this.timestampSecondary = this.timestampSecondary + (System.nanoTime() - nowNanos);
         if (!matched) {
            return this.getContext();
         } else {
            LeapPlan selectedPlan = contextExtra2.getSelectedPlan();
            int simulationCount = contextExtra2.getSimulationCount();
            int launchPointCount = contextExtra2.getLaunchPointCount();
            long val = longVal - this.timestampPrimary + 1L;
            double value = NebulaRuntime.computeDistance((double)this.timestampSecondary / 1000000.0, 1);
            long val2 = val;
            int idx = launchPointCount;
            String text3 = simulationCount + " arcs from " + idx + " launch cells in " + val2 + " ticks (" + value + " ms)";
            if (selectedPlan != null) {
               if (this.shortcutOption == MineshaftLeapPlanner.ShortcutOption.SHORTCUT && !this.canHandleContext(selectedPlan, shaftFacts)) {
                  return computeContext(this, "", false, 2, null);
               } else {
                  this.contextAux = selectedPlan;
                  this.tickCounter = 0;
                  String text4 = BlockPos.containing(this.vec).toShortString();
                  String text5 = this.resolveLabelForScore(selectedPlan.getBaselineWalkSeconds());
                  String formatted = KotlinStringUtils.joinToString(selectedPlan.getHops(), " then ", ((kotlin.jvm.functions.Function1) leapArcLeg -> MineshaftLeapPlanner.computeText(this, (LeapArcLeg) leapArcLeg)));
                  double value2 = NebulaRuntime.computeDistance(selectedPlan.getTotalSeconds(), 1);
                  String text6 = formatted;
                  String text7 = text5;
                  String text8 = text4;
                  NebulaChatLogger.logText("Mineshaft", "Leap: plan to " + text8 + ": walk " + text7 + ", " + text6 + ", " + value2 + " s, " + text3);
                  return this.resolveContextForTimestampPrimary(longVal);
               }
            } else {
               String text9;
               label45: {
                  str = "Mineshaft";
                  text = BlockPos.containing(this.vec).toShortString();
                  text2 = this.resolveLabelForScore(contextExtra2.getBaselineWalkSeconds());
                  LeapPlan fastestPlan = contextExtra2.getFastestPlan();
                  if (fastestPlan != null) {
                     LeapPlan leapPlan = fastestPlan;
                     String text10 = text2;
                     String text11 = text;
                     String text12 = "Mineshaft";
                     String text13 = ", the best " + NebulaRuntime.computeDistance(leapPlan.getTotalSeconds(), 1) + " s";
                     str = text12;
                     text = text11;
                     text2 = text10;
                     text9 = text13;
                     if (text13 != null) {
                        break label45;
                     }
                  }

                  text9 = "";
               }

               String text14 = text9;
               String text15 = text2;
               String text16 = text;
               NebulaChatLogger.logText(str, "Leap: no plan to " + text16 + ", walk " + text15 + text14 + ", " + text3);
               return computeContext(this, "no leap plan reaches it", false, 2, null);
            }
         }
      }
   }

   private boolean canHandleContext(LeapPlan leapPlan, ShaftFacts shaftFacts) {
      if (this.contextSecondary == null) {
         return false;
      } else {
         MineshaftLeapPlanner.RouteTravelTimeTable contextSecondary2 = this.contextSecondary;
         MineshaftSessionState clientClass = this.contextPrimary.getFossilTracker().getClientClass();
         if (clientClass != null) {
            MiningWalkabilityGraph mineshaftNavigator = clientClass.getMineshaftNavigator();
            if (mineshaftNavigator != null) {
               MiningWalkabilityGraph miningWalkabilityGraph = mineshaftNavigator;
               ShaftPoint contextSecondary3 = this.getContextSecondary();
               LeapArcLeg leapArcLeg = (LeapArcLeg)leapPlan.getHops().get(0);
               Long val = miningWalkabilityGraph.findNearestStandableNode(contextSecondary3.getX(), contextSecondary3.getY(), contextSecondary3.getZ());
               if (val != null) {
                  long val2 = val;
                  Long val3 = miningWalkabilityGraph.findNearestStandableNode(leapArcLeg.getLaunchPos().getX(), leapArcLeg.getLaunchPos().getY(), leapArcLeg.getLaunchPos().getZ());
                  if (val3 != null) {
                     long val4 = val3;
                     double value;
                     if (val2 == val4) {
                        value = 0.0;
                     } else {
                        Double value2 = (Double)miningWalkabilityGraph.computeForwardDistances(val2).get(val4);
                        if (value2 == null) {
                           return false;
                        }

                        value = value2;
                     }

                     double value3 = value;
                     double value4 = this.resolveDistanceForShaftFacts(shaftFacts);
                     double value5 = contextSecondary2.estimateRemainingSeconds(value4, contextSecondary3);
                     double value6 = leapPlan.getTotalSeconds() + (value3 - leapArcLeg.getWalkDistance()) / value4;
                     return value6 <= value5 - Math.max(1.5, 0.2 * value5);
                  }

                  return false;
               }

               return false;
            }
         }

         return false;
      }
   }

   private String resolveLabelForScore(Double doubleVal) {
      if (doubleVal != null) {
         double value = doubleVal.doubleValue();
         String str = NebulaRuntime.computeDistance(value, 1) + " s";
         if (str != null) {
            return str;
         }
      }

      return "none";
   }

   private boolean canHandleContext(ShaftPoint shaftPoint) {
      WalkPath walkPath = MineshaftCombatHelper.Companion.resolveWalkPathForContext(
         MineshaftCombatHelper.COMPANION,
         (Vec3)PathGeometryHelper.INSTANCE.snapToWalkableSurface(MineshaftVectorUtil.toVec3(shaftPoint)).getFirst(),
         CollectionsKt.listOf(PathGeometryHelper.INSTANCE.snapToWalkableSurface(this.vec).getFirst()),
         (float)this.distance,
         0,
         8,
         null
      );
      return (walkPath != null) && (walkPath.isEnabled());
   }

   private MineshaftMovementCommand resolveContextForTimestampPrimary(long longVal) {
      this.flag = null;
      this.contextAlt = null;
      this.contextActive = null;
      LeapArcLeg contextPrimary2 = this.getContextPrimary();
      if (contextPrimary2 == null) {
         return this.resolveContextForLabel("no leg");
      } else {
         LeapArcLeg leapArcLeg = contextPrimary2;
         this.distancePrimary = leapArcLeg.getYaw();
         if (this.tickCounter == 0 && leapArcLeg.getLaunchPos().horizontalDistanceTo(this.getContextSecondary()) > 0.6) {
            this.phase = MineshaftLeapPlanner.Phase.TO_LAUNCH;
            this.timestampAux = longVal + 60L + (long)(leapArcLeg.getLaunchPos().horizontalDistanceTo(this.getContextSecondary()) * 20.0);
            return new MineshaftMovementCommand.Walk(MineshaftVectorUtil.toVec3(leapArcLeg.getLaunchPos()), this.resolveVecForContext(leapArcLeg));
         } else {
            return this.resolveContextForPhase(MineshaftLeapPlanner.Phase.SETTLE, longVal);
         }
      }
   }

   private Vec3 resolveVecForContext(LeapArcLeg leapArcLeg) {
      return MineshaftVectorUtil.toVec3(leapArcLeg.getLaunchPos())
         .add(0.0, (double)MinecraftAccessor.getPlayer().getEyeHeight(), 0.0)
         .add(new Rotation(leapArcLeg.getYaw(), RangesKt.coerceAtLeast(leapArcLeg.getLaunchPitch(), -80.0)).getPosition().scale(100.0));
   }

   private MineshaftMovementCommand resolveNoLeg(ShaftFacts shaftFacts, long longVal) {
      LeapArcLeg contextPrimary2 = this.getContextPrimary();
      if (contextPrimary2 == null) {
         return this.resolveContextForLabel("no leg");
      } else {
         LeapArcLeg leapArcLeg = contextPrimary2;
         if (!Objects.equals(this.flag, true)
            && (
               !(leapArcLeg.getLaunchPos().horizontalDistanceTo(this.getContextSecondary()) <= 0.6)
                  || !(Math.abs(MinecraftAccessor.getPlayer().getY() - leapArcLeg.getLaunchPos().getY()) <= 0.6)
                  || !MinecraftAccessor.getPlayer().onGround()
                  || !(MinecraftAccessor.getPlayer().getDeltaMovement().horizontalDistanceSqr() < 4.0E-4)
            )) {
            return !Objects.equals(this.flag, false) && longVal < this.timestampAux
               ? new MineshaftMovementCommand.Walk(MineshaftVectorUtil.toVec3(leapArcLeg.getLaunchPos()), this.resolveVecForContext(leapArcLeg))
               : this.resolveMineshaft("the walk to the launch cell " + (Objects.equals(this.flag, false) ? "failed" : "took too long"));
         } else {
            this.resolveContextForPhase(MineshaftLeapPlanner.Phase.SETTLE, longVal);
            return this.resolveContextForShaftFactsSecondary(shaftFacts, longVal);
         }
      }
   }

   private MineshaftMovementCommand resolveContextForShaftFactsSecondary(ShaftFacts shaftFacts, long longVal) {
      Object obj = null;
      Object item2 = null;
      boolean matched = false;
      MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
      LocalPlayer player = MinecraftAccessor.getPlayer();
      boolean matched2 = player.onGround() && player.getDeltaMovement().horizontalDistanceSqr() < 9.0E-6;
      Long lastLeapStartTick = this.contextPrimary.getLastLeapStartTick();
      long val;
      if (lastLeapStartTick != null) {
         long val2 = lastLeapStartTick.longValue();
         val = val2 + 24L - longVal;
      } else {
         val = 0L;
      }

      long val3 = val;
      String str = this.resolveLabelForShaftFacts(shaftFacts, longVal);
      if (val3 <= 0L && str == null && !ActionLockRegistry.INSTANCE.isAnyLockActive()) {
         String[] strs = new String[]{"SILK_EDGE_SWORD"};
         Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
         if (intVal != null) {
            int idx = intVal.intValue();
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "MineshaftLeap", null, 4, null);
         }
      }

      if (!matched2 && longVal - this.timestampFallback < 10L) {
         return MineshaftMovementCommand.Hold.INSTANCE;
      } else if (!matched2) {
         return this.resolveMineshaft("couldn't stand still at the launch cell");
      } else if (val3 > 0L) {
         return MineshaftMovementCommand.Hold.INSTANCE;
      } else if (str != null) {
         return this.resolveMineshaft(str);
      } else {
         LeapArcLeg contextPrimary2 = this.getContextPrimary();
         if (contextPrimary2 == null) {
            return this.resolveContextForLabel("no leg");
         } else {
            LeapArcLeg leapArcLeg = contextPrimary2;
            MineshaftPathScore mineshaftPathScore = MineshaftLeapPlanner.PositionHolder.COMPANION.resolveContextForDistance(this.distancePrimary, leapArcLeg.getLaunchVerticalVelocity(), leapArcLeg.isJumpBeforeLeap(), 0);
            if (mineshaftPathScore == null || !this.canHandleContextPrimary(leapArcLeg, mineshaftPathScore)) {
               Iterable iterable = itemsSecondary;
               Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

               for (Object item : iterable) {
                  double value = ((Number)item).doubleValue();
                  list.add(this.distancePrimary + value);
               }

               iterable = (List)list;
               Iterator it = iterable.iterator();

               obj = null;
               while (it.hasNext()) {

                  label103: {
                     item2 = it.next();
                     double value2 = ((Number)item2).doubleValue();
                     if (!leapArcLeg.isJumpBeforeLeap()) {
                        MineshaftPathScore mineshaftPathScore2 = MineshaftLeapPlanner.PositionHolder.COMPANION.resolveContextForDistance(value2, leapArcLeg.getLaunchVerticalVelocity(), leapArcLeg.isJumpBeforeLeap(), 0);
                        boolean matched3;
                        if (mineshaftPathScore2 != null) {
                           MineshaftPathScore mineshaftPathScore3 = mineshaftPathScore2;
                           matched3 = this.canHandleContextPrimary(leapArcLeg, mineshaftPathScore3);
                        } else {
                           matched3 = false;
                        }

                        if (matched3) {
                           matched = true;
                           break label103;
                        }
                     }

                     matched = false;
                  }

                  if (matched) {
                     obj = item2;
                     break;
                  }
               }

               Double value3 = (Double)obj;
               if ((Double)obj == null) {
                  MineshaftLeapPlanner mineshaftLeapPlanner = this;
                  if (mineshaftPathScore != null) {
                     String text = "lands at " + mineshaftPathScore.getTargetPoint();
                     mineshaftLeapPlanner = this;
                     if (text != null) {
                        return this.resolveMineshaft("the leap from here " + text + ", not near " + leapArcLeg.getSimulatedArc().getTargetPoint());
                     }
                  }

                  return mineshaftLeapPlanner.resolveMineshaft("the leap from here " + "touches fluid or doesn't land" + ", not near " + leapArcLeg.getSimulatedArc().getTargetPoint());
               }

               this.distancePrimary = value3;
            }

            this.resolveContextForPhase(MineshaftLeapPlanner.Phase.HAND, longVal);
            return this.resolveSilkEdge(shaftFacts, longVal);
         }
      }
   }

   private boolean canHandleContextAlt(LeapArcLeg leapArcLeg, MineshaftPathScore mineshaftPathScore) {
      return mineshaftPathScore.getTargetPoint().horizontalDistanceTo(leapArcLeg.getSimulatedArc().getTargetPoint()) <= 1.0
         && Math.abs(mineshaftPathScore.getTargetPoint().getY() - leapArcLeg.getSimulatedArc().getTargetPoint().getY()) <= 0.6;
   }

   private boolean canHandleContextPrimary(LeapArcLeg leapArcLeg, MineshaftPathScore mineshaftPathScore) {
      if (mineshaftPathScore.getTotalDistance() > 16.0) {
         return false;
      } else if (this.canHandleContextAlt(leapArcLeg, mineshaftPathScore)) {
         return true;
      } else {
         if (this.contextFallback != null) {
            Double distanceTo = this.contextFallback.getDistanceTo(mineshaftPathScore.getTargetPoint());
            if (distanceTo != null) {
               double value = distanceTo;
               if (leapArcLeg.getRemainingWalkDistance() != null
                  && !(
                     (double)(mineshaftPathScore.getEffectiveTicks() - leapArcLeg.getSimulatedArc().getEffectiveTicks()) / 20.0
                           + (value - leapArcLeg.getRemainingWalkDistance()) / this.resolveDistanceForShaftFacts(MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt())
                        > 1.0
                  )) {
                  return !this.isReadyExtra() || this.canHandleContext(mineshaftPathScore.getTargetPoint());
               }

               return false;
            }
         }

         return false;
      }
   }

   private MineshaftMovementCommand resolveSilkEdge(ShaftFacts shaftFacts, long longVal) {
      String[] strs = new String[]{"SILK_EDGE_SWORD"};
      Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
      if (intVal != null) {
         int idx = intVal;
         if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == idx) {
            LeapArcLeg contextPrimary2 = this.getContextPrimary();
            this.items = contextPrimary2.getLaunchVerticalVelocity() > 0.780000001 ? CollectionsKt.listOf(Double.valueOf(contextPrimary2.getLaunchPitch())) : itemsPrimary;
            this.tickCounterPrimary = 0;
            this.resolveContextForPhase(MineshaftLeapPlanner.Phase.AIM, longVal);
            return this.resolveContextForShaftFactsFallback(shaftFacts, longVal);
         } else {
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "MineshaftLeap", null, 4, null);
            return longVal - this.timestampFallback > 20L ? this.resolveMineshaft("the sword didn't come to hand") : MineshaftMovementCommand.Hold.INSTANCE;
         }
      } else {
         return this.resolveMineshaft("no Silk-Edge Sword on the hotbar");
      }
   }

   private MineshaftMovementCommand resolveContextForShaftFactsFallback(ShaftFacts shaftFacts, long longVal) {
      LeapArcLeg leapArcLeg;
      RotationHandle rotationHandle;
      label64: {
         leapArcLeg = this.getContextPrimary();
         Rotation rotation = new Rotation((float)Mth.wrapDegrees(this.distancePrimary), (float)((Number)this.items.get(this.tickCounterPrimary)).doubleValue());
         if (this.contextNext != null) {
            RotationHandle contextNext2 = this.contextNext;
            rotationHandle = contextNext2.isStateSecondary() ? contextNext2 : null;
            if (rotationHandle != null) {
               break label64;
            }
         }

         RotationHandle rotationHandle2 = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new ViewAim(rotation, 0.5F),
            new AimSettings(MineshaftVectorUtil.getRotationSpeedModifier(), true, false, null, null, null, 60, null),
            false,
            4,
            null
         );
         this.contextNext = rotationHandle2;
         rotationHandle = rotationHandle2;
      }

      RotationHandle rotationHandle3 = rotationHandle;
      if (!rotationHandle3.isState()) {
         return longVal - this.timestampFallback > 40L ? this.resolveMineshaft("the aim didn't settle") : MineshaftMovementCommand.Hold.INSTANCE;
      } else if (!InteractionChecks.plainRightClick(MinecraftAccessor.getInstance().hitResult)) {
         if (this.contextNext != null) {
            this.contextNext.processTarget();
         }

         this.contextNext = null;
         this.tickCounterPrimary++;
         if (this.tickCounterPrimary >= this.items.size()) {
            return this.resolveMineshaft("the crosshair stays on something a right click would use");
         } else {
            this.timestampFallback = longVal;
            return MineshaftMovementCommand.Hold.INSTANCE;
         }
      } else if (!MinecraftAccessor.getPlayer().onGround()) {
         return this.resolveMineshaft("not on the ground at the launch");
      } else {
         String str = this.resolveLabelForShaftFacts(shaftFacts, longVal);
         if (str != null) {
            return this.resolveMineshaft(str);
         } else if (leapArcLeg.isJumpBeforeLeap()) {
            MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, true, null, null, 111, null);
            return this.resolveContextForPhase(MineshaftLeapPlanner.Phase.JUMP, longVal);
         } else {
            str = this.resolveLabelForContext(leapArcLeg, shaftFacts, 0);
            if (str != null) {
               return this.resolveMineshaft(str);
            } else {
               this.applyTimestampPrimary(longVal);
               return this.resolveContextForPhase(MineshaftLeapPlanner.Phase.PACKET, longVal);
            }
         }
      }
   }

   private MineshaftMovementCommand resolveContextForShaftFactsExtra(ShaftFacts shaftFacts, long longVal) {
      MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, false, null, null, 111, null);
      if (!this.isReadyFallback()) {
         return this.resolveMineshaft("the jump didn't start");
      } else {
         String str = this.resolveLabelForContext(this.getContextPrimary(), shaftFacts, 2);
         if (str != null) {
            return this.resolveMineshaft(str);
         } else {
            this.applyTimestampPrimary(longVal);
            return this.resolveContextForPhase(MineshaftLeapPlanner.Phase.PACKET, longVal);
         }
      }
   }

   private String resolveLabelForContext(LeapArcLeg leapArcLeg, ShaftFacts shaftFacts, int idx) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      MineshaftPathScore mineshaftPathScore = MineshaftLeapPlanner.PositionHolder.COMPANION
         .resolveContextForDistance((double)player.getYRot(), MineshaftGeometryHelper.INSTANCE.computeDistance((double)player.getXRot()), leapArcLeg.isJumpBeforeLeap(), idx);
      if (mineshaftPathScore == null) {
         return "the leap from the click touches fluid or doesn't land";
      } else {
         MineshaftPathScore mineshaftPathScore2 = mineshaftPathScore;
         if (!(Boolean)this.resolveFunctionForShaftFacts(shaftFacts).invoke(mineshaftPathScore2.getTargetPoint())) {
            return "a mob stands where the leap from the click lands";
         } else {
            return !this.canHandleContextPrimary(leapArcLeg, mineshaftPathScore2)
               ? "the leap from the click lands at " + mineshaftPathScore2.getTargetPoint() + ", not near " + leapArcLeg.getSimulatedArc().getTargetPoint()
               : null;
         }
      }
   }

   private boolean isReadyFallback() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      return !player.onGround() && player.getDeltaMovement().y > 0.0;
   }

   private void applyTimestampPrimary(long longVal) {
      this.elapsedMs = null;
      boolean isJumpBeforeLeap = this.getContextPrimary().isJumpBeforeLeap();
      this.context.scheduleWaitCondition(false, ((kotlin.jvm.functions.Function1) hitResult -> MineshaftLeapPlanner.matchesMineshaftLeapPlanner(this, longVal, isJumpBeforeLeap, (HitResult) hitResult)), ((kotlin.jvm.functions.Function0) () -> MineshaftLeapPlanner.resolveMineshaft(longVal, this)));
   }

   private MineshaftMovementCommand resolveContextForTimestampSecondary(long longVal) {
      if (this.elapsedMs != null) {
         long elapsedMs2 = this.elapsedMs;
         MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
         Long val = MineshaftFailsafeGuard.INSTANCE.findTeleportTickSince(elapsedMs2);
         if (val != null) {
            if (this.isReadyExtra()) {
               HotbarSlotStack.INSTANCE.applyText("MineshaftLeap");
            }

            this.contextCached = MineshaftCorpseDetector.INSTANCE.getContextSecondary();
            this.timestampNext = val;
            this.contextActive = MineshaftLeapPlanner.PositionHolder.COMPANION.resolveContextForPosition(MineshaftLeapPlanner.PositionHolder.COMPANION.getPosition());
            MineshaftLeapPlanner mineshaftLeapPlanner = this;
            ShaftPoint shaftPoint;
            if (this.contextActive != null) {
               MineshaftPathScore contextActive2 = this.contextActive;
               shaftPoint = this.isReadyAux() ? contextActive2.getNearestPoint() : contextActive2.getTargetPoint();
               mineshaftLeapPlanner = this;
            } else {
               shaftPoint = null;
            }

            mineshaftLeapPlanner.contextAlt = shaftPoint;
            return this.resolveContextForPhase(MineshaftLeapPlanner.Phase.FLIGHT, longVal);
         } else {
            Long elapsedMsExtra = MineshaftCorpseDetector.INSTANCE.getElapsedMsExtra();
            boolean matched;
            if (elapsedMsExtra != null) {
               long val2 = elapsedMsExtra.longValue();
               matched = val2 >= elapsedMs2;
            } else {
               matched = false;
            }

            if (matched) {
               MineshaftFailsafeGuard.INSTANCE.clearPendingLeap();
               this.applyContext(null, "refused for the cooldown");
               return this.resolveMineshaft("the leap was refused for its cooldown");
            } else if (longVal - elapsedMs2 < 20L) {
               return MineshaftMovementCommand.Hold.INSTANCE;
            } else {
               this.applyContext(null, "no velocity packet");
               return this.resolveMineshaft("no velocity packet in 20 ticks");
            }
         }
      } else {
         return this.resolveMineshaft("the click didn't go out");
      }
   }

   private boolean isReadyExtra() {
      int idx = this.tickCounter + 1;
      if (this.contextAux != null) {
         List hops = this.contextAux.getHops();
         if (hops != null) {
            return idx >= hops.size();
         }
      }

      return idx >= 0;
   }

   private boolean isReadyAux() {
      return this.isReadyExtra() && ((this.contextActive != null) && (this.contextActive.isReachable()));
   }

   private MineshaftMovementCommand resolveContextForTimestampFallback(long longVal) {
      MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
      LocalPlayer player = MinecraftAccessor.getPlayer();
      boolean matched = longVal - this.timestampNext >= 2L && player.onGround() && (this.isReadyAux() || player.getDeltaMovement().horizontalDistanceSqr() < 9.0E-6);
      if (!matched && longVal - this.timestampNext < 100L) {
         return MineshaftMovementCommand.Hold.INSTANCE;
      } else {
         ShaftPoint contextSecondary2 = this.getContextSecondary();
         Double value = this.contextAlt != null ? this.contextAlt.distanceTo(contextSecondary2) : null;
         LeapArcLeg contextPrimary2 = this.getContextPrimary();
         String str = "Mineshaft";
         ShaftPoint shaftPoint = contextSecondary2;
         Object contextAlt2 = this.contextAlt;
         if (this.contextAlt == null) {
            contextAlt2 = "none";
         }

         String text;
         label80: {
            if (value != null) {
               double value2 = value.doubleValue();
               Object obj = contextAlt2;
               String text2 = "Mineshaft";
               String text3 = " (off " + NebulaRuntime.computeDistance(value2, 1) + ")";
               str = text2;
               shaftPoint = contextSecondary2;
               contextAlt2 = obj;
               text = text3;
               if (text3 != null) {
                  break label80;
               }
            }

            text = "";
         }

         long val = this.timestampNext - (this.elapsedMs != null ? this.elapsedMs : this.timestampNext);
         String text4 = matched ? "" : ", no landing seen";
         long val2 = val;
         String text5 = text;
         Object item = contextAlt2;
         ShaftPoint shaftPoint2 = shaftPoint;
         NebulaChatLogger.logText(str, "Leap: landed " + shaftPoint2 + ", predicted " + item + text5 + ", packet after " + val2 + " ticks" + text4);
         this.applyContext(contextSecondary2, matched ? "landed" : "no landing seen");
         int idx = this.tickCounterSecondary++;
         if (this.tickCounter + 1 < this.contextAux.getHops().size() && matched && contextPrimary2.getSimulatedArc().getTargetPoint().horizontalDistanceTo(contextSecondary2) <= 1.0) {
            idx = this.tickCounter++;
            return this.resolveContextForTimestampPrimary(longVal);
         } else {
            return this.resolveContextForLabel(matched ? "landed" : "no landing seen");
         }
      }
   }

   private void applyContext(ShaftPoint shaftPoint, String str) {
      LeapArcLeg contextPrimary2 = this.getContextPrimary();
      if (contextPrimary2 != null) {
         LeapArcLeg leapArcLeg = contextPrimary2;
         ShaftPoint contextCached2 = this.contextCached;
         MineshaftRunState contextPrimary3 = this.contextPrimary;
         String label2 = this.label;
         ShaftPoint launchPos = leapArcLeg.getLaunchPos();
         double distancePrimary2 = this.distancePrimary;
         List items2 = this.items;
         int tickCounterPrimary2 = this.tickCounterPrimary;
         Object obj;
         if ((0 <= tickCounterPrimary2) && (tickCounterPrimary2 < items2.size())) {
            obj = items2.get(tickCounterPrimary2);
         } else {
            double distancePrimary3 = this.distancePrimary;
            ShaftPoint shaftPoint2 = launchPos;
            String text = label2;
            MineshaftRunState mineshaftRunState = contextPrimary3;
            Double launchPitch = leapArcLeg.getLaunchPitch();
            contextPrimary3 = mineshaftRunState;
            label2 = text;
            launchPos = shaftPoint2;
            distancePrimary2 = distancePrimary3;
            obj = launchPitch;
         }

         double value = ((Number)obj).doubleValue();
         boolean isJumpBeforeLeap = leapArcLeg.isJumpBeforeLeap();
         Long val = contextCached2 != null ? this.timestampNext - (this.elapsedMs != null ? this.elapsedMs : this.timestampNext) : null;
         Double value2 = contextCached2 != null ? contextCached2.getY() : null;
         Double value3 = shaftPoint != null ? (this.contextAlt != null ? this.contextAlt.distanceTo(shaftPoint) : null) : null;
         Double value4 = this.tickCounter == 0 ? (this.contextAux != null ? this.contextAux.getSecondsSaved() : null) : null;
         Double value5 = value3;
         ShaftPoint contextAlt2 = this.contextAlt;
         Double value6 = value2;
         Long val2 = val;
         boolean matched = isJumpBeforeLeap;
         double value7 = value;
         double value8 = distancePrimary2;
         ShaftPoint shaftPoint3 = launchPos;
         String text2 = label2;
         contextPrimary3.recordNavigationEvent(new MineshaftStepMetrics(text2, shaftPoint3, value8, value7, matched, val2, value6, contextAlt2, shaftPoint, value5, value4, str));
         this.contextCached = null;
      }
   }

   private MineshaftMovementCommand resolveContextForPhase(MineshaftLeapPlanner.Phase phase2, long timestampFallback2) {
      if (phase2 == MineshaftLeapPlanner.Phase.SETTLE) {
         this.timestampExtra = timestampFallback2;
      }

      this.phase = phase2;
      this.timestampFallback = timestampFallback2;
      return MineshaftMovementCommand.Hold.INSTANCE;
   }

   private MineshaftMovementCommand resolveContextForLabel(String labelPrimary2) {
      this.updateState();
      this.labelPrimary = labelPrimary2;
      this.phase = MineshaftLeapPlanner.Phase.DONE;
      return MineshaftMovementCommand.Hold.INSTANCE;
   }

   private MineshaftMovementCommand resolveMineshaft(String labelPrimary2) {
      NebulaChatLogger.logText("Mineshaft", "Leap: " + labelPrimary2 + ", walking on");
      boolean matched = this.elapsedMs != null && itemSetPrimary.contains(this.phase);
      if (!matched && this.contextAux != null) {
         this.applyContext(null, labelPrimary2);
      }

      this.updateState();
      this.labelPrimary = labelPrimary2;
      this.phase = MineshaftLeapPlanner.Phase.SPENT;
      return this.shortcutOption == MineshaftLeapPlanner.ShortcutOption.ONLY && this.tickCounterSecondary == 0
         ? new MineshaftMovementCommand.Failed(labelPrimary2)
         : MineshaftMovementCommand.Done.INSTANCE;
   }

   private MineshaftMovementCommand resolveContextForLabel(String labelPrimary2, boolean enabled2) {
      this.labelPrimary = labelPrimary2;
      this.enabled = enabled2;
      this.phase = MineshaftLeapPlanner.Phase.SPENT;
      this.contextExtra = null;
      MineshaftMovementCommand mineshaftMovementCommand;
      if (this.shortcutOption == MineshaftLeapPlanner.ShortcutOption.ONLY) {
         CharSequence str = labelPrimary2;
         Object obj;
         if (str.length() == 0) {
            obj = "no leap";
         } else {
            obj = str;
         }

         String text = (String)obj;
         mineshaftMovementCommand = new MineshaftMovementCommand.Failed(text, enabled2);
      } else {
         mineshaftMovementCommand = MineshaftMovementCommand.Off.INSTANCE;
      }

      return mineshaftMovementCommand;
   }

   public static MineshaftMovementCommand computeContext(MineshaftLeapPlanner mineshaftLeapPlanner, String str, boolean flag2, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag2 = false;
      }

      return mineshaftLeapPlanner.resolveContextForLabel(str, flag2);
   }

   private MineshaftMovementCommand getContext() {
      return this.shortcutOption == MineshaftLeapPlanner.ShortcutOption.ONLY ? MineshaftMovementCommand.Hold.INSTANCE : MineshaftMovementCommand.Off.INSTANCE;
   }

   private void updateState() {
      if (this.contextNext != null) {
         this.contextNext.processTarget();
      }

      this.contextNext = null;
      if (itemSetSecondary.contains(this.phase)) {
         MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
      }

      if (HotbarSlotStack.INSTANCE.isText("MineshaftLeap")) {
         HotbarSlotStack.INSTANCE.applyText("MineshaftLeap");
      }

      this.elapsedMs = null;
   }

   private String resolveLabelForShaftFacts(ShaftFacts shaftFacts, long longVal) {
      boolean matched = false;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      Iterable mobs = shaftFacts.getMobs();
      Iterator it = mobs.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item;
         label139: {
            item = it.next();
            MineshaftMobFact mineshaftMobFact = (MineshaftMobFact)item;
            if (mineshaftMobFact.isEnabled() && mineshaftMobFact.isTracked() && mineshaftMobFact.isHostile()) {
               int id = mineshaftMobFact.getId();
               Integer intVal = (Integer)this.function.invoke();
               if ((intVal == null || id != intVal) && mineshaftMobFact.getReach() <= 6.0) {
                  matched = true;
                  break label139;
               }
            }

            matched = false;
         }

         if (matched) {
            obj = (String)item;
            break;
         }
      }

      MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact)obj;
      if (!EnterMineshaftsFeature.INSTANCE.getUseLeaps()) {
         obj = "leaps are off";
      } else if (!shaftFacts.isInShaft()) {
         obj = "not in a shaft";
      } else {
         String[] strs = new String[]{"SILK_EDGE_SWORD"};
         if (SkyBlockMenuHelper.INSTANCE.resolveCount(strs) == null) {
            obj = "no Silk-Edge Sword on the hotbar";
         } else if (!ActionBarStatsParser.INSTANCE.isCount(50) && System.currentTimeMillis() - ActionBarStatsParser.INSTANCE.getSecondaryTimestamp() >= 5000L) {
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            if ((activeMacro != null) && (activeMacro.isPaused())) {
               obj = "paused";
            } else if (MinecraftAccessor.getInstance().gui.screen() != null) {
               obj = "a screen is open";
            } else if (!(ServerPingTracker.INSTANCE.getDistancePrimary() > 250.0)
               && !(ServerPingTracker.INSTANCE.getDistance() > 100.0)
               && !ServerTickTracker.INSTANCE.isLaggingOverMs(250L)) {
               obj = MineshaftFailsafeGuard.INSTANCE.isLeapOrTeleportInProgress(longVal)
                  ? "a leap is in the air"
                  : (
                     !this.contextPrimary.isAscensionRopeInFlight(longVal, shaftFacts)
                           && this.contextPrimary.getLeaveStartTick() == null
                           && !this.contextPrimary.isLeaveFailed()
                           && this.contextPrimary.getExitReason() == null
                        ? (
                           MineshaftColdEvaluator.INSTANCE.projectBaselineExitCold(shaftFacts) >= (double)(EnterMineshaftsFeature.INSTANCE.getCount() - 1)
                              ? "Cold is near Leave At"
                              : (
                                 mineshaftMobFact2 != null
                                    ? mineshaftMobFact2.getText() + " is " + NebulaRuntime.computeDistance(mineshaftMobFact2.getReach(), 1) + " blocks away"
                                    : (!player.onClimbable() && !player.isInWater() && !player.isInLava() ? null : "on a ladder or in fluid")
                              )
                        )
                        : "leaving"
                  );
            } else {
               if (!this.contextPrimary.isSilkEdgeSwapLogged()) {
                  this.contextPrimary.setSilkEdgeSwapLogged(true);
                  NebulaChatLogger.logText(
                     "Mineshaft",
                     "Leap: the connection lags (ping "
                        + (int)ServerPingTracker.INSTANCE.getDistancePrimary()
                        + " ms, spread "
                        + (int)ServerPingTracker.INSTANCE.getDistance()
                        + " ms), no leaps while it does"
                  );
               }

               obj = "the connection lags";
            }
         } else {
            obj = "short of mana";
         }
      }

      return ((java.lang.String)(obj));
   }

   private Function1 resolveFunctionForShaftFacts(ShaftFacts shaftFacts) {
      Iterable mobs = shaftFacts.getMobs();
      Collection list = new ArrayList();

      for (Object item : mobs) {
         int idx;
         label37: {
            label36: {
               MineshaftMobFact mineshaftMobFact = (MineshaftMobFact)item;
               if (mineshaftMobFact.isEnabled() && mineshaftMobFact.isTracked() && mineshaftMobFact.isHostile()) {
                  idx = mineshaftMobFact.getId();
                  Integer intVal = (Integer)this.function.invoke();
                  if (intVal == null) {
                     break label36;
                  }

                  if (idx != intVal) {
                     break label36;
                  }
               }

               idx = 0;
               break label37;
            }

            idx = 1;
         }

         if (((idx) != 0)) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      return ((kotlin.jvm.functions.Function1) shaftPoint -> MineshaftLeapPlanner.matchesItems(list2, (ShaftPoint) shaftPoint));
   }

   private double resolveDistanceForShaftFacts(ShaftFacts shaftFacts) {
      return this.contextPrimary.getAverageBlocksPerSecond(MineshaftLeapGeometry.INSTANCE.resolveAmount(shaftFacts.getSpeed()));
   }

   private LeapArcLeg getContextPrimary() {
      if (this.contextAux != null) {
         List hops = this.contextAux.getHops();
         if (hops != null) {
            return (LeapArcLeg)CollectionsKt.getOrNull(hops, this.tickCounter);
         }
      }

      return null;
   }

   private ShaftPoint getContextSecondary() {
      return MineshaftVectorUtil.toPointDto(MinecraftAccessor.getPlayer().position());
   }

   private String resolveLabelForContext(LeapArcLeg leapArcLeg) {
      String str;
      String text;
      ShaftPoint shaftPoint;
      double value;
      double value2;
      double value3;
      ShaftPoint shaftPoint2;
      int idx;
      label18: {
         text = leapArcLeg.isJumpBeforeLeap() ? "jump" : "standing";
         shaftPoint = leapArcLeg.getLaunchPos();
         value = NebulaRuntime.computeDistance(leapArcLeg.getWalkDistance(), 1);
         value2 = NebulaRuntime.computeDistance(leapArcLeg.getYaw(), 1);
         value3 = NebulaRuntime.computeDistance(leapArcLeg.getLaunchVerticalVelocity(), 1);
         shaftPoint2 = leapArcLeg.getSimulatedArc().getTargetPoint();
         idx = leapArcLeg.getSimulatedArc().getWalkTicks();
         Double remainingWalkDistance = leapArcLeg.getRemainingWalkDistance();
         if (remainingWalkDistance != null) {
            double value4 = remainingWalkDistance.doubleValue();
            int index = idx;
            ShaftPoint shaftPoint3 = shaftPoint2;
            double value5 = value3;
            double value6 = value2;
            double value7 = value;
            ShaftPoint shaftPoint4 = shaftPoint;
            String text2 = text;
            String text3 = NebulaRuntime.computeDistance(value4, 1) + " blocks on";
            text = text2;
            shaftPoint = shaftPoint4;
            value = value7;
            value2 = value6;
            value3 = value5;
            shaftPoint2 = shaftPoint3;
            idx = index;
            str = text3;
            if (text3 != null) {
               break label18;
            }
         }

         str = "no walk on";
      }

      String text4 = str;
      int index2 = idx;
      ShaftPoint shaftPoint5 = shaftPoint2;
      double value8 = value3;
      double value9 = value2;
      double value10 = value;
      ShaftPoint shaftPoint6 = shaftPoint;
      return text
         + " leap from "
         + shaftPoint6
         + " after "
         + value10
         + " blocks, yaw "
         + value9
         + ", up "
         + value8
         + ", lands "
         + shaftPoint5
         + " after "
         + index2
         + " ticks, "
         + text4;
   }

   public static final Integer getIndex() {
      return null;
   }

   public static final CharSequence computeText(MineshaftLeapPlanner mineshaftLeapPlanner, LeapArcLeg leapArcLeg) {
      return mineshaftLeapPlanner.resolveLabelForContext(leapArcLeg);
   }

   public static final boolean matchesMineshaftLeapPlanner(MineshaftLeapPlanner mineshaftLeapPlanner, long longVal, boolean flag2, HitResult hitResult) {
      return mineshaftLeapPlanner.phase == MineshaftLeapPlanner.Phase.PACKET
         && mineshaftLeapPlanner.timestampFallback == longVal
         && Objects.equals(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getMainHandItem()), "SILK_EDGE_SWORD")
         && MinecraftAccessor.getInstance().gui.screen() == null
         && (!flag2 || mineshaftLeapPlanner.isReadyFallback())
         && InteractionChecks.plainRightClick(hitResult);
   }

   public static final Unit resolveMineshaft(long longVal, MineshaftLeapPlanner mineshaftLeapPlanner) {
      NebulaChatLogger.logText("Mineshaft", "Leap: click " + (longVal - mineshaftLeapPlanner.timestampExtra) + " ticks after the walk ended");
      mineshaftLeapPlanner.elapsedMs = longVal;
      mineshaftLeapPlanner.contextPrimary.setLastLeapStartTick(longVal);
      MineshaftFailsafeGuard.INSTANCE.markLeapInitiated(longVal);
      return Unit.INSTANCE;
   }

   public static final boolean matchesItems(List list, ShaftPoint shaftPoint) {
      Iterable iterable = list;
      boolean matched;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         matched = true;
      } else {
         for (Object item : iterable) {
            MineshaftMobFact mineshaftMobFact = (MineshaftMobFact)item;
            if (shaftPoint.distanceTo(mineshaftMobFact.getSpot()) < 4.0) {
               return false;
            }
         }

         matched = true;
      }

      return matched;
   }

   public static final boolean matchesMineshaftLeapPlanner(MineshaftLeapPlanner mineshaftLeapPlanner, ShaftPoint shaftPoint) {
      return mineshaftLeapPlanner.canHandleContext(shaftPoint);
   }

   static {
      Double[] doubleVals = new Double[]{0.0, 30.0, 60.0, 89.0, -20.0};
      itemsPrimary = CollectionsKt.listOf(doubleVals);
      doubleVals = new Double[]{-2.5, 2.5, -5.0, 5.0};
      itemsSecondary = CollectionsKt.listOf(doubleVals);
      MineshaftLeapPlanner.Phase[] phases = new MineshaftLeapPlanner.Phase[]{
         MineshaftLeapPlanner.Phase.PLAN,
         MineshaftLeapPlanner.Phase.TO_LAUNCH,
         MineshaftLeapPlanner.Phase.SETTLE,
         MineshaftLeapPlanner.Phase.HAND,
         MineshaftLeapPlanner.Phase.AIM,
         MineshaftLeapPlanner.Phase.JUMP,
         MineshaftLeapPlanner.Phase.PACKET,
         MineshaftLeapPlanner.Phase.FLIGHT
      };
      itemSet = SetsKt.setOf(phases);
      MineshaftLeapPlanner.Phase[] phases2 = new MineshaftLeapPlanner.Phase[]{MineshaftLeapPlanner.Phase.PACKET, MineshaftLeapPlanner.Phase.FLIGHT};
      itemSetPrimary = SetsKt.setOf(phases2);
      MineshaftLeapPlanner.Phase[] phases3 = new MineshaftLeapPlanner.Phase[]{
         MineshaftLeapPlanner.Phase.SETTLE,
         MineshaftLeapPlanner.Phase.HAND,
         MineshaftLeapPlanner.Phase.AIM,
         MineshaftLeapPlanner.Phase.JUMP,
         MineshaftLeapPlanner.Phase.PACKET,
         MineshaftLeapPlanner.Phase.FLIGHT
      };
      itemSetSecondary = SetsKt.setOf(phases3);
   }


   public static enum Phase {
      IDLE,
      PLAN,
      TO_LAUNCH,
      SETTLE,
      HAND,
      AIM,
      JUMP,
      PACKET,
      FLIGHT,
      DONE,
      SPENT;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   

   public static final class Companion {
      public Companion() {
      }

      private void applyPosition(PlayerPhysicsSimulator playerPhysicsSimulator) {
         playerPhysicsSimulator.setSecondaryFactor(0.0F);
         playerPhysicsSimulator.setAlternateFactor(0.0F);
         playerPhysicsSimulator.setFallbackEnabled(false);
         playerPhysicsSimulator.setExtendedEnabled(false);
         playerPhysicsSimulator.setInternalEnabled(false);
         playerPhysicsSimulator.setDirectEnabled(false);
      }

      public static final void processContext(MineshaftLeapPlanner.Companion companion, PlayerPhysicsSimulator playerPhysicsSimulator) {
         companion.applyPosition(playerPhysicsSimulator);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public static enum ShortcutOption {
      SHORTCUT,
      ONLY;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class PositionHolder implements MineshaftPathEvaluator {
      public static final MineshaftLeapPlanner.PositionHolder.Companion COMPANION = new MineshaftLeapPlanner.PositionHolder.Companion(null);
      public final PlayerPhysicsSimulator position;

      public PositionHolder() {
         PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(MinecraftAccessor.getLevel(), MinecraftAccessor.getPlayer());
         playerPhysicsSimulator.applyPlayer(MinecraftAccessor.getPlayer());
         this.position = playerPhysicsSimulator;
      }

      @Override
      public MineshaftPathScore evaluatePath(ShaftPoint shaftPoint, double doubleVal, double doubleVal2, boolean flag2, int idx) {
         PlayerPhysicsSimulator positionPrimary = this.position.getPositionPrimary();
         MineshaftLeapPlanner.Companion.processContext(MineshaftLeapPlanner.COMPANION, positionPrimary);
         positionPrimary.applyPosition(MineshaftVectorUtil.toVec3(shaftPoint));
         positionPrimary.setSecondaryPosition(new Vec3(0.0, -0.0784, 0.0));
         positionPrimary.setEnabled(true);
         return MineshaftLeapPlanner.PositionHolder.Companion.transformContext(COMPANION, positionPrimary, doubleVal, doubleVal2, flag2, idx, 0);
      }

      public static final class Companion {
         public Companion() {
         }

         public final PlayerPhysicsSimulator getPosition() {
            PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(MinecraftAccessor.getLevel(), MinecraftAccessor.getPlayer());
            playerPhysicsSimulator.applyPlayer(MinecraftAccessor.getPlayer());
            MineshaftLeapPlanner.Companion.processContext(MineshaftLeapPlanner.COMPANION, playerPhysicsSimulator);
            return playerPhysicsSimulator;
         }

         public final MineshaftPathScore resolveContextForDistance(double doubleVal, double doubleVal2, boolean flag2, int idx) {
            return this.resolveContextForPosition(this.getPosition(), doubleVal, doubleVal2, flag2, 3, idx);
         }

         private MineshaftPathScore resolveContextForPosition(PlayerPhysicsSimulator playerPhysicsSimulator, double doubleVal, double doubleVal2, boolean flag2, int idx, int offset) {
            Iterator it = MineshaftGeometryHelper.INSTANCE.resolveItems(flag2, idx).iterator();
            int index = 0;

            while (it.hasNext()) {
               int index2 = index++;
               boolean matched = (Boolean)it.next();
               if (index2 >= offset) {
                  playerPhysicsSimulator.setExtendedEnabled(matched);
                  playerPhysicsSimulator.processTargetExtended();
                  if (this.canHandlePosition(playerPhysicsSimulator) || index2 == 0 && !playerPhysicsSimulator.isEnabled()) {
                     return null;
                  }
               }
            }

            playerPhysicsSimulator.setExtendedEnabled(false);
            ShaftPoint shaftPoint = MineshaftGeometryHelper.INSTANCE.createWaypointSpot(doubleVal, doubleVal2);
            playerPhysicsSimulator.setSecondaryPosition(MineshaftVectorUtil.toVec3(shaftPoint));
            return this.resolveContextForPosition(playerPhysicsSimulator);
         }

         public final MineshaftPathScore resolveContextForPosition(PlayerPhysicsSimulator playerPhysicsSimulator) {
            double distanceAlternate = playerPhysicsSimulator.getDistanceAlternate();
            int idx = 0;
            ShaftPoint shaftPoint = null;
            boolean matched = true;
            int index = 100;

            for (int i = 1; i < 101; i++) {
               playerPhysicsSimulator.processTargetExtended();
               distanceAlternate = Math.max(distanceAlternate, playerPhysicsSimulator.getDistanceAlternate());
               if (this.canHandlePosition(playerPhysicsSimulator)) {
                  return null;
               }

               if (shaftPoint == null && playerPhysicsSimulator.isEnabled()) {
                  idx = i;
                  shaftPoint = new ShaftPoint(playerPhysicsSimulator.getDistanceSecondary(), playerPhysicsSimulator.getDistanceAlternate(), playerPhysicsSimulator.getDistanceInternal());
               } else if (shaftPoint != null && (!playerPhysicsSimulator.isEnabled() || Math.abs(playerPhysicsSimulator.getDistanceAlternate() - shaftPoint.getY()) > 0.6)) {
                  matched = false;
               }

               if (shaftPoint != null && playerPhysicsSimulator.getSecondaryPosition().horizontalDistanceSqr() < 9.0E-6) {
                  index = i;
                  break;
               }
            }

            return shaftPoint == null
               ? null
               : new MineshaftPathScore(
                  new ShaftPoint(playerPhysicsSimulator.getDistanceSecondary(), playerPhysicsSimulator.getDistanceAlternate(), playerPhysicsSimulator.getDistanceInternal()), idx, distanceAlternate - playerPhysicsSimulator.getDistanceAlternate(), index, matched, shaftPoint
               );
         }

         private boolean canHandlePosition(PlayerPhysicsSimulator playerPhysicsSimulator) {
            return playerPhysicsSimulator.getActiveEnabledComponent()
               || playerPhysicsSimulator.isStateSecondary()
               || !MinecraftAccessor.getLevel().hasChunkAt(BlockPos.containing(playerPhysicsSimulator.getPosition()));
         }

         public static final MineshaftPathScore transformContext(
            MineshaftLeapPlanner.PositionHolder.Companion companion, PlayerPhysicsSimulator playerPhysicsSimulator, double doubleVal, double doubleVal2, boolean flag2, int idx, int index
         ) {
            return companion.resolveContextForPosition(playerPhysicsSimulator, doubleVal, doubleVal2, flag2, idx, index);
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }

   public final static class MineshaftVoxelSync {
      public static final MineshaftLeapPlanner.MineshaftVoxelSync INSTANCE = new MineshaftLeapPlanner.MineshaftVoxelSync();
      public static final MutableBlockPos scratchBlockPos = new MutableBlockPos();

      public final MineshaftSessionState getOrBuildVoxelGrid(MineshaftLootCounter mineshaftLootCounter, long longVal) {
         ClientLevel level = MinecraftAccessor.getLevel();
         MineshaftCode code = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getCode();
         if (code == null && mineshaftLootCounter.getClientClass() == null) {
            return null;
         } else {
            MineshaftSessionState clientClass = mineshaftLootCounter.getClientClass();
            if (clientClass == null) {
               MineshaftSessionState mineshaftSessionState = new MineshaftSessionState();
               mineshaftLootCounter.setClientClass(mineshaftSessionState);
               BlockArea padded_area = MineshaftBounds.INSTANCE.getPADDED_AREA();
               int idx = padded_area.getMinX() >> 4;
               int index = padded_area.getMaxX() >> 4;
               for (; idx <= index; idx++) {
                     int index2 = padded_area.getMinZ() >> 4;
                     int index3 = padded_area.getMaxZ() >> 4;
                     for (; index2 <= index3; index2++) {
                           if (!level.hasChunk(idx, index2)) {
                              mineshaftLootCounter.getSeenSet().add(BlockPosCodec.INSTANCE.resolveTimestamp(idx, 0, index2));
                           }

                     }

               }

               clientClass = mineshaftSessionState;
            }

            MineshaftSessionState mineshaftSessionState2 = clientClass;
            if (mineshaftSessionState2.isState()) {
               return mineshaftSessionState2;
            } else {
               CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(level);
               mineshaftSessionState2.isTimestamp(longVal, ((kotlin.jvm.functions.Function3) (number, number2, number3) -> MineshaftLeapPlanner.MineshaftVoxelSync.classifyBlockVoxel(mineshaftSessionState2, cachedBlockAccessor, KotlinReflectBridge.unboxInt(number), KotlinReflectBridge.unboxInt(number2), KotlinReflectBridge.unboxInt(number3))));
               return mineshaftSessionState2;
            }
         }
      }

      public final void syncNextLoadedChunk(MineshaftLootCounter mineshaftLootCounter) {
         Object clientClass = mineshaftLootCounter.getClientClass();
         if (clientClass != null) {
            MineshaftSessionState mineshaftSessionState = ((MineshaftSessionState) clientClass);
            if (!mineshaftLootCounter.getSeenSet().isEmpty()) {
               ClientLevel level = MinecraftAccessor.getLevel();
               Iterable seenSet = mineshaftLootCounter.getSeenSet();
               int idx = 0;
               Iterator it = seenSet.iterator();

               clientClass = null;
               while (it.hasNext()) {
                     Object obj = it.next();
                     long val = ((Number)obj).longValue();
                     if (!level.hasChunk(BlockPosCodec.INSTANCE.resolveCount(val), BlockPosCodec.INSTANCE.resolveCountSecondary(val))) {
                        continue;
                     }

                     clientClass = obj;
                     break;
                  }

               Object val2 = (clientClass);
               if ((java.lang.Long)(clientClass) != null) {
                  long val3 = ((Long) val2);
                  mineshaftLootCounter.getSeenSet().remove(val3);
                  BlockArea padded_area = MineshaftBounds.INSTANCE.getPADDED_AREA();
                  int index = Math.max(padded_area.getMinX(), BlockPosCodec.INSTANCE.resolveCount(val3) * 16);
                  idx = Math.min(padded_area.getMaxX(), BlockPosCodec.INSTANCE.resolveCount(val3) * 16 + 15);
                  for (; index <= idx; index++) {
                        int index2 = Math.max(padded_area.getMinZ(), BlockPosCodec.INSTANCE.resolveCountSecondary(val3) * 16);
                        int index3 = Math.min(padded_area.getMaxZ(), BlockPosCodec.INSTANCE.resolveCountSecondary(val3) * 16 + 15);
                        for (; index2 <= index3; index2++) {
                              int minY = padded_area.getMinY();
                              int maxY = padded_area.getMaxY();
                              for (; minY <= maxY; minY++) {
                                    BlockState blockState = level.getBlockState(scratchBlockPos.set(index, minY, index2));
                                    if (mineshaftSessionState.getFossilScanner().getOrParseShape(blockState) != mineshaftSessionState.getMineshaftMap().getNodeState(index, minY, index2)) {
                                       mineshaftSessionState.processCount(index, minY, index2, blockState);
                                    }

                              }

                        }

                  }
               }
            }
         }
      }

      public static final PathBlockInfo classifyBlockVoxel(MineshaftSessionState mineshaftSessionState, CachedBlockAccessor cachedBlockAccessor, int idx, int index, int offset) {
         return mineshaftSessionState.getFossilScanner().getOrParseShape(cachedBlockAccessor.getBlockState(idx, index, offset));
      }
   }

   public final static class RouteTravelTimeTable {
      public final List waypoints;
      public final double[] cumulativeWalkDistance;
      public final double[] cumulativeClimbDistance;
      public final double[] cumulativeDropDistance;

      public RouteTravelTimeTable(List waypoints2, List list) {
         this.waypoints = waypoints2;
         this.cumulativeWalkDistance = new double[this.waypoints.size()];
         this.cumulativeClimbDistance = new double[this.waypoints.size()];
         this.cumulativeDropDistance = new double[this.waypoints.size()];
         int idx = 1;

         for (int i = this.waypoints.size(); idx < i; idx++) {
            ShaftPoint shaftPoint = (ShaftPoint)this.waypoints.get(idx - 1);
            ShaftPoint shaftPoint2 = (ShaftPoint)this.waypoints.get(idx);
            double value = shaftPoint.horizontalDistanceTo(shaftPoint2);
            double value2 = shaftPoint2.getY() - shaftPoint.getY();
            boolean matched = ((Boolean)list.get(idx - 1) || (Boolean)list.get(idx)) && Math.abs(value2) > value;
            this.cumulativeWalkDistance[idx] = this.cumulativeWalkDistance[idx - 1] + (matched ? value : shaftPoint.distanceTo(shaftPoint2));
            this.cumulativeClimbDistance[idx] = this.cumulativeClimbDistance[idx - 1] + (matched && value2 > 0.0 ? value2 : 0.0);
            this.cumulativeDropDistance[idx] = this.cumulativeDropDistance[idx - 1] + (matched && value2 < 0.0 ? -value2 : 0.0);
         }
      }

      public final double estimateRemainingSeconds(double doubleVal, ShaftPoint shaftPoint) {
         if (this.waypoints.isEmpty()) {
            return 0.0;
         } else {
            int idx;
            if (shaftPoint != null) {
               idx = this.findNearestWaypointIndex(shaftPoint);
            } else {
               idx = 0;
            }

            int index = idx;
            int lastIndex = CollectionsKt.getLastIndex(this.waypoints);
            return (this.cumulativeWalkDistance[lastIndex] - this.cumulativeWalkDistance[index]) / doubleVal
               + (this.cumulativeClimbDistance[lastIndex] - this.cumulativeClimbDistance[index]) / 2.35
               + (this.cumulativeDropDistance[lastIndex] - this.cumulativeDropDistance[index]) / 3.0;
         }
      }

      public final double getCumulativeWalkDistanceAt(ShaftPoint shaftPoint) {
         return this.waypoints.isEmpty() ? 0.0 : this.cumulativeWalkDistance[this.findNearestWaypointIndex(shaftPoint)];
      }

      private int findNearestWaypointIndex(ShaftPoint shaftPoint) {
         Iterable indices = CollectionsKt.getIndices(this.waypoints);
         Iterator it = indices.iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         } else {
            int idx = ((IntIterator)it).nextInt();
            int index;
            if (!it.hasNext()) {
               index = idx;
            } else {
               int index2 = 0;
               double distance2 = ((ShaftPoint)this.waypoints.get(idx)).distanceTo(shaftPoint);

               do {
                  index2 = ((IntIterator)it).nextInt();
                  double distance3 = ((ShaftPoint)this.waypoints.get(index2)).distanceTo(shaftPoint);
                  if (Double.compare(distance2, distance3) > 0) {
                     idx = index2;
                     distance2 = distance3;
                  }
               } while (it.hasNext());

               index = idx;
            }

            return index;
         }
      }

   }

   public MineshaftLeapPlanner(AbstractMineshaftStep abstractMineshaftStep, String str) {
      this(abstractMineshaftStep, str, (kotlin.jvm.functions.Function0) null, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
