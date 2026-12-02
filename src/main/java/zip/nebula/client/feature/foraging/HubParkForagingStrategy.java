package zip.nebula.client.feature.foraging;

import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.math.BlockCentroidUtil;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;

import net.minecraft.core.BlockPos;
public final class HubParkForagingStrategy implements ForagingTreeStrategy {
   public final AABB bounds = AABB.encapsulatingFullBlocks(new BlockPos(-75, 70, 0), new BlockPos(-121, 87, 63));
   public ForagingTreeCluster context;
   public HubParkForagingStrategy.Phase currentPhase = HubParkForagingStrategy.Phase.FINDING;
   public final com.github.benmanes.caffeine.cache.Cache cache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
   public BlockMiningController.MiningSettings phase;
   public int tickCounter;
   public boolean enabled;

   @Override
   public boolean needsNewTreeTarget() {
      return this.currentPhase != HubParkForagingStrategy.Phase.BREAKING;
   }

   @Override
   public String getStrategyStatusText() {
      return NebulaRuntime.resolveTextAlt(this.currentPhase.name());
   }

   @Override
   public ForagingTreeCluster getActiveTreeTarget() {
      return this.context;
   }

   private void applyPhase(HubParkForagingStrategy.Phase phase2) {
      if (this.currentPhase != phase2) {
         ForagingMacroFeature.INSTANCE.applyLabel("Hub/Park phase: " + this.currentPhase + " -> " + phase2);
         this.currentPhase = phase2;
      }
   }

   @Override
   public void tickTreeMovement() {
      if (PathfindingEngine.INSTANCE.hasPathfindingEngine() && !MovementPathExecutor.INSTANCE.isRunning()) {
         InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
      } else {
         switch (this.currentPhase) {
            case FINDING:
               this.updateState();
               break;
            case WALKING:
               this.updateStatePrimary();
               break;
            case BREAKING:
               this.updateStateSecondary();
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   private void updateState() {
      BlockPos pos;
      label106: {
         ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
         pos = null;
         if (activeTreeTarget != null) {
            Iterable itemSet = activeTreeTarget.getItemSet();
            boolean matched;
            if (itemSet instanceof Collection && ((Collection)itemSet).isEmpty()) {
               matched = false;
            } else {
               Iterator it = itemSet.iterator();

               matched = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  BlockPos pos2 = (BlockPos)obj;
                  if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos2)) {
                     matched = true;
                     break;
                  }
               }
            }

            if (matched) {
               itemSet = activeTreeTarget.getItemSet();
               Collection list = new ArrayList();

               for (Object item : itemSet) {
                  BlockPos pos3 = (BlockPos)item;
                  if (ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos3)) {
                     list.add(item);
                  }
               }

               itemSet = (List)list;
               Iterator it2 = itemSet.iterator();
               Object item2;
               if (!it2.hasNext()) {
                  item2 = null;
               } else {
                  Object item3 = it2.next();
                  if (!it2.hasNext()) {
                     item2 = item3;
                  } else {
                     BlockPos pos4 = (BlockPos)item3;
                     double value = ForagingMacroFeature.INSTANCE.resolveDistanceForBlockPos(pos4, 0.0F);

                     do {
                        Object item4 = it2.next();
                        BlockPos pos5 = (BlockPos)item4;
                        double value2 = ForagingMacroFeature.INSTANCE.resolveDistanceForBlockPos(pos5, 0.0F);
                        if (Double.compare(value, value2) > 0) {
                           item3 = item4;
                           value = value2;
                        }
                     } while (it2.hasNext());

                     item2 = item3;
                  }
               }

               pos = (BlockPos)item2;
               activeTreeTarget.setBlockPos(pos);
               break label106;
            }
         }

         if (activeTreeTarget != null && this.enabled) {
            ForagingMacroFeature.INSTANCE.getTreesChopped().applyDistance(1.0);
            this.enabled = false;
         }

         Pair pair = ForagingMacroFeature.INSTANCE.getPair();
         if (pair == null) {
            ForagingMacroFeature.INSTANCE.applyLabel("No valid tree target found #1");
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            this.updateStateExtra();
            return;
         }

         Pair pair2 = pair;
         BlockPos pos6 = (BlockPos)pair2.component1();
         Set set = (Set)pair2.component2();
         if (this.canHandleItemSet(set)) {
            return;
         }

         this.context = new ForagingTreeCluster(pos6, set);
         this.enabled = false;
         pos = pos6;
      }

      if (pos == null) {
         ForagingMacroFeature.INSTANCE.applyLabel("No valid tree target found #2");
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         this.updateStateFallback();
         this.context = null;
         this.enabled = false;
         this.applyPhase(HubParkForagingStrategy.Phase.FINDING);
      } else if (!this.canHandleContext(this.getActiveTreeTarget())) {
         ForagingTreeCluster activeTreeTarget2 = this.getActiveTreeTarget();
         activeTreeTarget2.getPrimaryItemSet().clear();
         activeTreeTarget2.getPrimaryItemSet()
            .addAll(
               TreeLogClusterScanner.computeItems(TreeLogClusterScanner.INSTANCE, pos, ForagingMacroFeature.INSTANCE.getForagingBlock(), false, true, null, 16, null)
            );
         this.updateStateAux();
         HubParkForagingStrategy.Phase phase2;
         if (Rotation.Companion.applyWithDefaults(
               Rotation.COMPANION,
               pos,
               this.phase.getReach() - 0.5,
               null,
               false,
               false,
               false,
               false,
               false,
               false,
               false,
               null,
               2044,
               null
            )
            != null) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            phase2 = HubParkForagingStrategy.Phase.BREAKING;
         } else {
            phase2 = HubParkForagingStrategy.Phase.WALKING;
         }

         this.applyPhase(phase2);
      }
   }

   private void updateStatePrimary() {
      ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
      if (activeTreeTarget == null) {
         this.applyPhase(HubParkForagingStrategy.Phase.FINDING);
      } else {
         ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
         BlockPos blockPos = foragingTreeCluster.getBlockPos();
         if (blockPos == null) {
            this.applyPhase(HubParkForagingStrategy.Phase.FINDING);
         } else {
            BlockPos pos = blockPos;
            ForagingMacroFeature.INSTANCE.updateStateAux();
            if (!this.canHandleContext(foragingTreeCluster)) {
               if (!ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos)) {
                  ForagingMacroFeature.INSTANCE.applyLabel("Target no longer valid");
                  ForagingMacroFeature.INSTANCE.getCache().put(pos, Unit.INSTANCE);
                  PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                  this.updateStateFallback();
                  this.applyPhase(HubParkForagingStrategy.Phase.FINDING);
               } else {
                  if (foragingTreeCluster.getPrimaryBlockPos() == null) {
                     foragingTreeCluster.setPrimaryBlockPos(
                        ForagingAxeManager.invokeWithDefaults(
                           ForagingAxeManager.INSTANCE,
                           pos,
                           this.phase.getReach() - 1.0,
                           this.cache.asMap().keySet(),
                           ForagingMacroFeature.INSTANCE.getCache().asMap().keySet(),
                           null,
                           16,
                           null
                        )
                     );
                     if (foragingTreeCluster.getPrimaryBlockPos() == null) {
                        ForagingMacroFeature.INSTANCE.applyLabel("No walkable position or tree too far");
                        this.updateStateExtra();
                        return;
                     }
                  }

                  if (Rotation.Companion.applyWithDefaults(
                        Rotation.COMPANION, pos, 4.0, null, false, false, false, false, false, false, false, null, 2044, null
                     )
                     != null) {
                     PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                     this.tickCounter = 0;
                     this.applyPhase(HubParkForagingStrategy.Phase.BREAKING);
                  } else if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                     HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                     BlockPos pos2 = hitResult instanceof BlockHitResult
                        ? (hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null).getBlockPos()
                        : null;
                     if (pos2 != null && foragingTreeCluster.getItemSet().contains(pos2)) {
                        InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
                     } else {
                        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                     }

                     int idx = this.tickCounter++;
                     if (this.tickCounter >= 10) {
                        this.tickCounter = 0;
                        if (this.checkNativeContext(foragingTreeCluster, pos)) {
                           return;
                        }
                     }
                  } else {
                     this.tickCounter = 0;
                     SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(foragingTreeCluster.getPrimaryBlockPos());
                     MacroTravelSettings travelConfig = ForagingMacroFeature.INSTANCE.getTravelConfig();
                     double value = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), WorldUtils.centerOf(pos))
                           < 10.0
                        ? 50.0
                        : 8.0;
                     double value2 = ForagingMacroFeature.INSTANCE.getRotationDurationMultiplier().doubleValue() * 0.9;
                     WalkSettings walkSettings = new WalkSettings(new PathRotationSettings(0.0, 0.0, 0.0, 0.0, value2, value, true, 15, null));
                     Vec3 vec = WorldUtils.centerOf(pos);
                     Runnable task = () -> HubParkForagingStrategy.processHubParkForagingStrategy(this);
                     PathfindingEngine.handlePathfindingEngineExtra(
                        PathfindingEngine.INSTANCE,
                        spatialTarget,
                        travelConfig,
                        new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> HubParkForagingStrategy.onHubParkForagingStrategy(this, foragingTreeCluster, (java.lang.String) str)), vec, false, walkSettings),
                        null,
                        8,
                        null
                     );
                  }
               }
            }
         }
      }
   }

   private void updateStateSecondary() {
      ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
      if (activeTreeTarget == null) {
         this.applyPhase(HubParkForagingStrategy.Phase.FINDING);
      } else {
         ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
         BlockPos blockPos = foragingTreeCluster.getBlockPos();
         if (blockPos == null) {
            this.applyPhase(HubParkForagingStrategy.Phase.FINDING);
         } else {
            BlockPos pos = blockPos;
            ForagingMacroFeature.INSTANCE.updateStateAux();
            if (!this.canHandleContext(foragingTreeCluster)) {
               if (!ForagingMacroFeature.INSTANCE.canHandleBlockPos(pos)) {
                  ForagingMacroFeature.INSTANCE.applyLabel("Target no longer valid");
                  this.enabled = true;
                  ForagingMacroFeature.INSTANCE.getCache().put(pos, Unit.INSTANCE);
                  foragingTreeCluster.setBlockPos(null);
                  foragingTreeCluster.setPrimaryBlockPos(null);
                  this.applyPhase(HubParkForagingStrategy.Phase.FINDING);
               } else {
                  boolean flag = ForagingMacroFeature.INSTANCE.getContextAlt().acceptsBlock(pos, WorldUtils.getBlockStateOrCached(pos));
                  if (flag) {
                     Iterable itemSet = foragingTreeCluster.getItemSet();
                     boolean matched;
                     if (itemSet instanceof Collection && ((Collection)itemSet).isEmpty()) {
                        matched = true;
                     } else {
                        Iterator it = itemSet.iterator();

                        matched = true;
                        while (it.hasNext()) {

                           Object obj = it.next();
                           BlockPos pos2 = (BlockPos)obj;
                           if (ForagingMacroFeature.INSTANCE.getCache().getIfPresent(pos2) == null
                              && !WorldUtils.getBlockStateOrCached(pos2).isAir()
                              && ForagingMacroFeature.INSTANCE.getCachePrimary().getIfPresent(pos2) == null) {
                              matched = false;
                              break;
                           }
                        }
                     }

                     if (matched) {
                        ForagingMacroFeature.INSTANCE.applyIterablePrimary(foragingTreeCluster.getPrimaryItemSet());
                     }

                     BlockMiningController.INSTANCE.applyBlockPos(pos, this.phase);
                  }
               }
            }
         }
      }
   }

   @Override
   public void resetTreeState() {
      this.enabled = true;
      BlockMiningController.INSTANCE.stopTask();
      InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
      this.updateStateFallback();
      this.applyPhase(HubParkForagingStrategy.Phase.FINDING);
   }

   @Override
   public void tickTreeChopping() {
      ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
      if (activeTreeTarget != null) {
         ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
         ForagingMacroFeature.INSTANCE.applyIterablePrimary(foragingTreeCluster.getItemSet());
         BlockMiningController.INSTANCE.stopTask();
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
         this.context = null;
         this.enabled = false;
         this.applyPhase(HubParkForagingStrategy.Phase.FINDING);
      }
   }

   @Override
   public void stopTreeStrategy() {
      BlockMiningController.INSTANCE.stopTask();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
      this.context = null;
      this.applyPhase(HubParkForagingStrategy.Phase.FINDING);
      this.cache.invalidateAll();
      this.tickCounter = 0;
      this.enabled = false;
   }

   @Override
   public void renderTreeOverlay(Render3DEvent render3DEvent) {
      ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
      if (activeTreeTarget != null) {
         ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
         BlockPos blockPos = foragingTreeCluster.getBlockPos();
         if (blockPos != null) {
            BlockPos pos = blockPos;
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               new AABB(pos),
               ColorUtil.withAlpha(Color.BLUE, 100),
               ColorUtil.withAlpha(Color.BLUE, 160),
               0.0,
               false,
               false,
               56,
               null
            );
         }

         BlockPos primaryBlockPos = foragingTreeCluster.getPrimaryBlockPos();
         if (primaryBlockPos != null) {
            BlockPos pos2 = primaryBlockPos;
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               new AABB(pos2),
               ColorUtil.withAlpha(Color.MAGENTA, 100),
               ColorUtil.withAlpha(Color.MAGENTA, 160),
               0.0,
               false,
               false,
               56,
               null
            );
         }

         Iterable itemSet = foragingTreeCluster.getItemSet();

         for (Object item : itemSet) {
            BlockPos pos3 = (BlockPos)item;
            Color color = WorldUtils.getBlockStateOrCached(pos3).isAir()
               ? ColorUtil.withAlpha(Color.ORANGE, 20)
               : ColorUtil.withAlpha(Color.ORANGE, 80);
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               new AABB(pos3),
               color,
               ColorUtil.withAlpha(color, color.getAlpha() + 40),
               0.0,
               false,
               false,
               56,
               null
            );
         }
      }
   }

   private final boolean checkNativeContext(ForagingTreeCluster foragingTreeCluster, BlockPos pos) {
      double currentScore = ForagingMacroFeature.INSTANCE.resolveDistanceForBlockPos(pos);
      Pair pair = ForagingMacroFeature.INSTANCE.getPair();
      if (pair == null) {
         return false;
      }

      BlockPos candidatePos = (BlockPos)pair.component1();
      Set candidateSet = (Set)pair.component2();
      if (this.canHandleItemSet(candidateSet) || foragingTreeCluster.getItemSet().contains(candidatePos)) {
         return false;
      }

      double candidateScore = ForagingMacroFeature.INSTANCE.resolveDistanceForBlockPos(candidatePos);
      double candidateDist = MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.centerOf(candidatePos));
      double currentDist = MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.centerOf(pos));
      if (!(candidateScore < currentScore * 0.4) && (!(candidateDist < 8.0) || !(currentDist > 20.0))) {
         return false;
      }

      ForagingMacroFeature.INSTANCE.applyLabel(
         "Switching target: currentCost="
            + String.format("%.1f", currentScore)
            + " currentDist="
            + String.format("%.1f", currentDist)
            + ", newCost="
            + String.format("%.1f", candidateScore)
            + " newDist="
            + String.format("%.1f", candidateDist)
      );
      ForagingMacroFeature.INSTANCE.applyIterable(foragingTreeCluster.getItemSet());
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      this.context = new ForagingTreeCluster(candidatePos, candidateSet);
      this.enabled = false;
      this.tickCounter = 0;
      this.applyPhase(HubParkForagingStrategy.Phase.FINDING);
      return true;
   }

   private boolean canHandleItemSet(Set set) {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.HUB) {
         Iterable iterable = set;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = true;
         } else {
            Iterator it = iterable.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               BlockPos pos = (BlockPos)obj;
               if (this.bounds.intersects(pos)) {
                  flag = false;
                  break;
               }
            }
         }

         if (!flag) {
            ForagingMacroFeature.INSTANCE.applyIterablePrimary(set);
            return true;
         }
      }

      return false;
   }

   private void updateStateFallback() {
      ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
      if (activeTreeTarget != null) {
         ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
         foragingTreeCluster.setBlockPos(null);
         foragingTreeCluster.setPrimaryBlockPos(null);
         foragingTreeCluster.getPrimaryItemSet().clear();
         BlockMiningController.INSTANCE.stopTask();
         InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
         this.tickCounter = 0;
      }
   }

   private boolean canHandleContext(ForagingTreeCluster foragingTreeCluster) {
      if (foragingTreeCluster.getItemSet().isEmpty()) {
         return false;
      } else {
         Vec3 vec = BlockCentroidUtil.resolveVecForCollection(foragingTreeCluster.getItemSet());
         Iterable items = ForagingMacroFeature.INSTANCE.getItems();
         boolean flag;
         if (items instanceof Collection && ((Collection)items).isEmpty()) {
            flag = true;
         } else {
            label48: {
               for (Object item : items) {
                  Player player = (Player)item;
                  if (WorldUtils.horizontalDistance(player.position(), vec) < 5.0) {
                     flag = false;
                     break label48;
                  }
               }

               flag = true;
            }
         }

         if (flag) {
            return false;
         } else {
            ForagingMacroFeature.INSTANCE.applyIterablePrimary(foragingTreeCluster.getItemSet());
            this.updateStateFallback();
            this.context = null;
            this.enabled = false;
            this.applyPhase(HubParkForagingStrategy.Phase.FINDING);
            return true;
         }
      }
   }

   private void updateStateExtra() {
      ForagingTreeCluster activeTreeTarget = this.getActiveTreeTarget();
      if (activeTreeTarget != null) {
         ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
         ForagingMacroFeature.INSTANCE.applyIterablePrimary(foragingTreeCluster.getItemSet());
         this.context = null;
         this.applyPhase(HubParkForagingStrategy.Phase.FINDING);
         this.enabled = false;
      }
   }

   private void updateStateAux() {
      if (this.phase == null) {
         this.phase = ForagingMacroFeature.INSTANCE.computeConsumerCallback(((Runnable) () -> HubParkForagingStrategy.processHubParkForagingStrategyPrimary(this)), ((Runnable) () -> HubParkForagingStrategy.processHubParkForagingStrategySecondary(this)));
      }
   }

   public static final void processHubParkForagingStrategy(HubParkForagingStrategy hubParkForagingStrategy) {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      hubParkForagingStrategy.applyPhase(HubParkForagingStrategy.Phase.BREAKING);
   }

   public static final Unit onHubParkForagingStrategy(HubParkForagingStrategy hubParkForagingStrategy, ForagingTreeCluster foragingTreeCluster, String str) {
      hubParkForagingStrategy.cache.put(foragingTreeCluster.getPrimaryBlockPos(), Unit.INSTANCE);
      foragingTreeCluster.setPrimaryBlockPos(null);
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      return Unit.INSTANCE;
   }

   public static final void processHubParkForagingStrategyPrimary(HubParkForagingStrategy hubParkForagingStrategy) {
      ForagingTreeCluster activeTreeTarget = hubParkForagingStrategy.getActiveTreeTarget();
      if (activeTreeTarget != null) {
         ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
         hubParkForagingStrategy.enabled = true;
         ForagingMacroFeature.INSTANCE.applyIterablePrimary(foragingTreeCluster.getPrimaryItemSet());
         hubParkForagingStrategy.updateStateFallback();
         hubParkForagingStrategy.applyPhase(HubParkForagingStrategy.Phase.FINDING);
      }
   }

   public static final void processHubParkForagingStrategySecondary(HubParkForagingStrategy hubParkForagingStrategy) {
      ForagingTreeCluster activeTreeTarget = hubParkForagingStrategy.getActiveTreeTarget();
      if (activeTreeTarget != null) {
         ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
         BlockPos blockPos = foragingTreeCluster.getBlockPos();
         if (blockPos != null) {
            BlockPos pos = blockPos;
            ForagingMacroFeature.INSTANCE.getCache().put(pos, Unit.INSTANCE);
         }

         foragingTreeCluster.setBlockPos(null);
         ForagingMacroFeature.INSTANCE.applyLabel("Mining failed");
      }
   }

public static enum Phase {
      FINDING,
      WALKING,
      BREAKING;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   
}
