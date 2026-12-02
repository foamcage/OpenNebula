package zip.nebula.client.feature.slayer.voidgloom;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.LongIterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.ranges.LongRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.pathfinding.grid.BlockPathTarget;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.ModeWeights;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.VecPathTarget;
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
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.slayer.VoidgloomBossTracker;
import zip.nebula.client.feature.slayer.VoidgloomSlayerMacroFeature;
import zip.nebula.client.feature.slayer.VoidgloomSummonController;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
public final class VoidgloomGlyphCloakPlanner {
   public static final VoidgloomGlyphCloakPlanner INSTANCE = new VoidgloomGlyphCloakPlanner();
   public static final PathTravelModes entry = new PathTravelModes(false, true);
   public static final PathTravelModes secondaryEntry = new PathTravelModes(false, false, false, false, false, false, 63, null);
   public static final WalkPathExecutor.Controls altEntry = new WalkPathExecutor.Controls(1, true);
   public static final WalkPathExecutor.Controls fallbackEntry = new WalkPathExecutor.Controls(true);
   public static VoidgloomBossTracker.BlockPosHolder extraEntry;
   public static List entriesList = CollectionsKt.emptyList();
   public static int count;
   public static PathTravelModes auxEntry = new PathTravelModes(false, false, false, false, false, false, 63, null);
   public static Long timestamp;
   public static Long secondaryTimestamp;
   public static Pair pair;
   public static VoidgloomBossTracker.BlockPosHolder extendedEntry;
   public static VoidgloomBossTracker.BlockPosHolder deferredEntry;

   public final boolean isPlannerReady() {
      Iterable itemsSecondary = VoidgloomBossTracker.INSTANCE.getItemsSecondary();
      boolean flag;
      if (itemsSecondary instanceof Collection && ((Collection)itemsSecondary).isEmpty()) {
         flag = false;
      } else {
         for (Object item : itemsSecondary) {
            VoidgloomBossTracker.BlockPosHolder blockPosHolder = (VoidgloomBossTracker.BlockPosHolder)item;
            if (blockPosHolder == extendedEntry) {
               return true;
            }
         }

         flag = false;
      }

      return flag;
   }

   public final VoidgloomBossTracker.BlockPosHolder getEntry() {
      Iterable itemsSecondary = VoidgloomBossTracker.INSTANCE.getItemsSecondary();
      Iterator it = itemsSecondary.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            VoidgloomBossTracker.BlockPosHolder blockPosHolder = (VoidgloomBossTracker.BlockPosHolder)item;
            long timestamp2 = blockPosHolder.getTimestamp();

            do {
               Object item2 = it.next();
               VoidgloomBossTracker.BlockPosHolder blockPosHolder2 = (VoidgloomBossTracker.BlockPosHolder)item2;
               long timestamp3 = blockPosHolder2.getTimestamp();
               if (timestamp2 > timestamp3) {
                  item = item2;
                  timestamp2 = timestamp3;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      obj = (VoidgloomBossTracker.BlockPosHolder)obj;
      if ((VoidgloomBossTracker.BlockPosHolder)obj == null) {
         return null;
      } else {
         VoidgloomBossTracker.BlockPosHolder blockPosHolder3 = (VoidgloomBossTracker.BlockPosHolder)obj;
         if (this.canHandleEntry(blockPosHolder3)) {
            if (extendedEntry != blockPosHolder3) {
               extendedEntry = blockPosHolder3;
               NebulaChatLogger.logText(
                  VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
                  "Glyph left for the cloak (Creeper Veil at age " + NebulaRuntime.computeDistance(this.resolveAmount(), 0) + "t)"
               );
            }

            return null;
         } else {
            VoidgloomGlyphCloakPlanner.Entry entry2 = this.computeDistance(blockPosHolder3);
            if (this.canHandleEntry(blockPosHolder3, entry2)) {
               return null;
            } else {
               if (blockPosHolder3 != extraEntry || !Objects.equals(entry2.getEntry(), auxEntry)) {
                  this.updateExtraEntry(blockPosHolder3, entry2.getEntry());
               }

               return blockPosHolder3;
            }
         }
      }
   }

   public final void updateCloakPlanner() {
      if (VoidgloomSlayerMacroFeature.INSTANCE.getBeaconMode() == 1) {
         List itemsSecondary = VoidgloomBossTracker.INSTANCE.getItemsSecondary();
         if (itemsSecondary.isEmpty()) {
            if (VoidgloomSummonController.INSTANCE.isSecondaryActive()) {
               VoidgloomSummonController.INSTANCE.updateVoidgloomSummon();
            }
         } else {
            if (!VoidgloomSummonController.INSTANCE.isSecondaryActive()) {
               Iterable iterable = itemsSecondary;
               boolean flag;
               if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                  flag = false;
               } else {
                  label66: {
                     for (Object item : iterable) {
                        VoidgloomBossTracker.BlockPosHolder blockPosHolder = (VoidgloomBossTracker.BlockPosHolder)item;
                        if (INSTANCE.resolveAmount(blockPosHolder) >= INSTANCE.resolveAmount()) {
                           flag = true;
                           break label66;
                        }
                     }

                     flag = false;
                  }
               }

               if (flag && VoidgloomSummonController.INSTANCE.shouldAuxTimestamp(ServerTickClock.INSTANCE.getTimestampAlt())) {
                  VoidgloomSummonController.INSTANCE.updateVoidgloomSummon();
               }
            }
         }
      }
   }

   public final void setEntry(VoidgloomBossTracker.BlockPosHolder blockPosHolder) {
      this.updateEntry(blockPosHolder);
   }

   public final void updateExtraEntry() {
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

   public final void updatePair() {
      this.updateExtraEntry();
      pair = null;
      extendedEntry = null;
      deferredEntry = null;
   }

   public final void processEntry(Render3DEvent render3DEvent) {

      for (VoidgloomBossTracker.BlockPosHolder blockPosHolder : ((Iterable<VoidgloomBossTracker.BlockPosHolder>)(VoidgloomBossTracker.INSTANCE.getItemsSecondary()))) {
         Color color = blockPosHolder == extendedEntry ? Color.MAGENTA : Color.CYAN;
         WorldRender3D.INSTANCE
            .handleRenderDEvent(
               render3DEvent,
               new AABB(blockPosHolder.getBlockPos()),
               ColorUtil.withAlpha(color, 60),
               ColorUtil.withAlpha(color, 200),
               1.5,
               false,
               false
            );
      }

      SpatialTarget orNull = (SpatialTarget)CollectionsKt.getOrNull(entriesList, count);
      if (orNull != null) {
         SpatialTarget spatialTarget = orNull;
         WorldRender3D.INSTANCE
            .handleRenderDEvent(
               render3DEvent,
               WorldUtils.cubeAround(spatialTarget.getTargetPosition(), 0.2),
               ColorUtil.withAlpha(Color.YELLOW, 80),
               ColorUtil.withAlpha(Color.YELLOW, 200),
               1.5,
               false,
               false
            );
      }
   }

   private boolean canHandleEntry(VoidgloomBossTracker.BlockPosHolder blockPosHolder) {
      if (VoidgloomSlayerMacroFeature.INSTANCE.getBeaconMode() != 1 || this.canHandleEntrySecondary(blockPosHolder)) {
         return false;
      } else if (!VoidgloomSummonController.INSTANCE.isSecondaryActive() && !VoidgloomSummonController.INSTANCE.isExtraTimestamp()) {
         long val = (long)RangesKt.coerceAtLeast(this.resolveAmount() - this.resolveAmount(blockPosHolder), 0.0);
         if (!VoidgloomSummonController.INSTANCE.shouldAuxTimestamp(ServerTickClock.INSTANCE.getTimestampAlt() + val)) {
            return false;
         } else {
            if (extendedEntry != blockPosHolder) {
               Integer index = ActionBarStatsParser.INSTANCE.getIndex();
               if ((index != null ? index : 0) < 50) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return true;
      }
   }

   private boolean canHandleEntrySecondary(VoidgloomBossTracker.BlockPosHolder blockPosHolder) {
      return WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), WorldUtils.centerOf(blockPosHolder.getBlockPos())) <= 2.5
         && Math.abs(MinecraftAccessor.getPlayer().getY() - (double)blockPosHolder.getBlockPos().getY()) < 1.0;
   }

   private double resolveAmount(VoidgloomBossTracker.BlockPosHolder blockPosHolder) {
      return (double)(ServerTickTracker.INSTANCE.getTotalServerTicks() - blockPosHolder.getTimestampPrimary());
   }

   private double resolveAmount() {
      return (double)96L - ServerTickClock.INSTANCE.getDistance() - 10.0;
   }

   private VoidgloomGlyphCloakPlanner.Entry computeDistance(VoidgloomBossTracker.BlockPosHolder blockPosHolder) {
      boolean flag = MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.centerOf(blockPosHolder.getBlockPos())) > 6.0;
      boolean matched = blockPosHolder != deferredEntry;
      if (VoidgloomLaserTracker.INSTANCE.getItems().isEmpty()) {
         boolean matched2 = flag && matched && (PathfindingEngine.INSTANCE.hasPathfindingEngineDirect() || PathfindingEngine.INSTANCE.shouldPathfindingEngineNow());
         return new VoidgloomGlyphCloakPlanner.Entry(
            matched2
               ? new PathTravelModes(false, PathfindingEngine.INSTANCE.hasPathfindingEngineDirect(), PathfindingEngine.INSTANCE.shouldPathfindingEngineNow(), true)
               : this.resolveEntry(),
            true
         );
      } else {
         boolean matched3 = matched && PathfindingEngine.INSTANCE.hasPathfindingEngineDirect();
         if (!matched3 || !flag && (blockPosHolder != extraEntry || !Objects.equals(auxEntry, entry))) {
            boolean matched4 = this.canHandleEntryAlt(blockPosHolder);
            return matched3 && !matched4 ? new VoidgloomGlyphCloakPlanner.Entry(entry, this.canHandleEntryFallback(blockPosHolder)) : new VoidgloomGlyphCloakPlanner.Entry(secondaryEntry, matched4);
         } else {
            return new VoidgloomGlyphCloakPlanner.Entry(entry, this.canHandleEntryFallback(blockPosHolder));
         }
      }
   }

   private boolean canHandleEntryAlt(VoidgloomBossTracker.BlockPosHolder blockPosHolder) {
      AABB bounds = new AABB(blockPosHolder.getBlockPos()).inflate(0.4);
      VoidgloomLandingPlanner.StateSnapshot stateSnapshot = VoidgloomLandingPlanner.INSTANCE
         .resolveEntry(
            VoidgloomLandingPlanner.INSTANCE.getPosition(),
            WorldUtils.centerOf(blockPosHolder.getBlockPos()),
            20,
            ((kotlin.jvm.functions.Function1) number -> VoidgloomGlyphCloakPlanner.resolveAltEntry(KotlinReflectBridge.unboxInt(number))),
            ((kotlin.jvm.functions.Function1) playerPhysicsSimulator -> VoidgloomGlyphCloakPlanner.matchesBounds(bounds, (PlayerPhysicsSimulator) playerPhysicsSimulator))
         );
      return stateSnapshot.getText() == null
         && bounds.contains(stateSnapshot.getPosition().getPosition())
         && this.canHandleItems(stateSnapshot.getItems(), stateSnapshot.getPosition().getPosition());
   }

   private boolean canHandleEntryFallback(VoidgloomBossTracker.BlockPosHolder blockPosHolder) {
      VoidgloomLandingPlanner.StateSnapshot stateSnapshot = VoidgloomLandingPlanner.invokeWithDefaults(
         VoidgloomLandingPlanner.INSTANCE,
         VoidgloomLandingPlanner.INSTANCE.getPosition(),
         WorldUtils.centerOf(blockPosHolder.getBlockPos()),
         10,
         ((kotlin.jvm.functions.Function1) number -> VoidgloomGlyphCloakPlanner.resolveFallbackEntry(KotlinReflectBridge.unboxInt(number))),
         null,
         16,
         null
      );
      return this.canHandleItems(stateSnapshot.getItems(), Vec3.atBottomCenterOf(blockPosHolder.getBlockPos().above()));
   }

   private boolean canHandleItems(List list, Vec3 vec) {
      List items = VoidgloomLaserTracker.INSTANCE.getItems();
      long timestampAlt = ServerTickClock.INSTANCE.getTimestampAlt();
      Iterable indices = CollectionsKt.getIndices(list);
      boolean matched;
      if (indices instanceof Collection && ((Collection)indices).isEmpty()) {
         matched = false;
      } else {
         Iterator it = indices.iterator();

         while (true) {
            if (!it.hasNext()) {
               matched = false;
               break;
            }

            int idx = ((IntIterator)it).nextInt();
            int index = idx;
            Iterable iterable = items;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               matched = false;
            } else {
               Iterator it2 = iterable.iterator();

               matched = false;
               while (it2.hasNext()) {

                  Object obj = it2.next();
                  VoidgloomLaserTracker.PrimaryStateData primaryStateData = (VoidgloomLaserTracker.PrimaryStateData)obj;
                  if (VoidgloomLaserTracker.PrimaryStateData.invokeWithDefaults(
                     primaryStateData, ((Vec3)list.get(index)).x, ((Vec3)list.get(index)).z, ((Vec3)list.get(index)).y, timestampAlt + (long)index + 1L, 0.0, 16, null
                  )) {
                     matched = true;
                     break;
                  }
               }
            }

            if (matched) {
               matched = true;
               break;
            }
         }
      }

      if (matched) {
         return false;
      } else {
         indices = new LongRange(0L, 10L);
         if (indices instanceof Collection && ((Collection)indices).isEmpty()) {
            matched = true;
         } else {
            Iterator it3 = indices.iterator();

            while (true) {
               if (!it3.hasNext()) {
                  matched = true;
                  break;
               }

               long val = ((LongIterator)it3).nextLong();
               long val2 = val;
               Iterable iterable2 = items;
               if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
                  matched = false;
               } else {
                  Iterator it4 = iterable2.iterator();

                  matched = false;
                  while (it4.hasNext()) {

                     Object item = it4.next();
                     VoidgloomLaserTracker.PrimaryStateData primaryStateData2 = (VoidgloomLaserTracker.PrimaryStateData)item;
                     if (VoidgloomLaserTracker.PrimaryStateData.invokeWithDefaults(primaryStateData2, vec.x, vec.z, vec.y, timestampAlt + (long)list.size() + val2, 0.0, 16, null)) {
                        matched = true;
                        break;
                     }
                  }
               }

               if (matched) {
                  matched = false;
                  break;
               }
            }
         }

         return matched;
      }
   }

   private boolean canHandleEntry(VoidgloomBossTracker.BlockPosHolder blockPosHolder, VoidgloomGlyphCloakPlanner.Entry entry2) {
      String str = this.resolveText(entry2);
      if (str == null) {
         return false;
      } else {
         String text = str;
         long val = ServerTickClock.INSTANCE.getTimestampAlt() - blockPosHolder.getTimestamp();
         double value = entry2.getEntry().isWalk()
            ? MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.centerOf(blockPosHolder.getBlockPos()))
               / MovementInputTracker.INSTANCE.getDistance()
            : 10.0;
         double value2 = (double)(96L - val) - value - 35.0;
         if (value2 <= 0.0) {
            return false;
         } else {
            if (!Objects.equals(pair, TuplesKt.to(blockPosHolder, text))) {
               pair = TuplesKt.to(blockPosHolder, text);
               NebulaChatLogger.logText(
                  VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Glyph waits for the " + text + ", " + (int)value2 + "t to spare"
               );
            }

            return true;
         }
      }
   }

   private String resolveText(VoidgloomGlyphCloakPlanner.Entry entry2) {
      VoidgloomBossTracker.UnknownOption currentUnknownOption = VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption();
      return currentUnknownOption == VoidgloomBossTracker.UnknownOption.WINDOW && !VoidgloomSlayerMacroFeature.INSTANCE.getPrioritizeBeaconOverPhaseSkip()
         ? "phase skip"
         : (
            (currentUnknownOption == VoidgloomBossTracker.UnknownOption.DAMAGE || currentUnknownOption == VoidgloomBossTracker.UnknownOption.WINDOW)
                  && SlayerBossEntityTracker.INSTANCE.getLivingEntityAlt() < VoidgloomSlayerMacroFeature.INSTANCE.getLowHealthBeaconSkipPercent().doubleValue()
               ? "low health finish"
               : (VoidgloomSummonController.INSTANCE.isSlayerVoidgloomSecondary() ? "Ragnarock" : (!entry2.isEnabled() ? "lasers" : null))
         );
   }

   private void updateExtraEntry(VoidgloomBossTracker.BlockPosHolder blockPosHolder, PathTravelModes pathTravelModes) {
      extraEntry = blockPosHolder;
      auxEntry = pathTravelModes;
      entriesList = this.resolveItems(blockPosHolder.getBlockPos(), !pathTravelModes.isWalk());
      count = 0;
      timestamp = null;
      secondaryTimestamp = null;
      double distance = MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.centerOf(blockPosHolder.getBlockPos()));
      String str = Objects.equals(pathTravelModes, entry)
         ? "etherwarp, lasers"
         : (
            Objects.equals(pathTravelModes, secondaryEntry)
               ? "walk, lasers clear"
               : (!pathTravelModes.isWalk() ? "teleport" : (pathTravelModes.isEtherwarp() ? "walk or etherwarp" : "walk"))
         );
      String macroName = VoidgloomSlayerMacroFeature.INSTANCE.getMacroName();
      double value = NebulaRuntime.computeDistance(distance, 1);
      long val = ServerTickClock.INSTANCE.getTimestampAlt() - blockPosHolder.getTimestamp();
      int count2 = entriesList.size();
      long val2 = val;
      double value2 = value;
      NebulaChatLogger.logText(macroName, "Glyph trip (" + str + "), " + value2 + " away, age " + val2 + "t, " + count2 + " spot(s)");
   }

   private PathTravelModes resolveEntry() {
      return new PathTravelModes(false, false, PathfindingEngine.INSTANCE.hasPathfindingEngineDirect(), false, false, false, 59, null);
   }

   private List resolveItems(BlockPos pos, boolean flag) {
      Vec3 vec = WorldUtils.centerOf(pos);
      BlockPathTarget blockPathTarget = new BlockPathTarget(pos);
      Iterable HORIZONTAL = Plane.HORIZONTAL;
      Collection list = new ArrayList();

      for (Object item : HORIZONTAL) {
         Direction direction = (Direction)item;
         Vec3 vec2 = new Vec3(vec.x + (double)direction.getStepX() * 0.85, vec.y, vec.z + (double)direction.getStepZ() * 0.85);
         Vec3 vec3 = PathGeometryHelper.INSTANCE.findGroundBelow(vec2, 1);
         if (vec3 != null) {
            Vec3 vec4 = vec3;
            vec3 = Math.abs(vec4.y - (double)pos.getY()) < 0.5 ? vec4 : null;
         } else {
            vec3 = null;
         }

         if (vec3 != null) {
            Vec3 vec5 = vec3;
            list.add(vec5);
         }
      }

      HORIZONTAL = (List)list;
      HORIZONTAL = CollectionsKt.sortedWith(HORIZONTAL, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Vec3 cmpVec = (Vec3)_cmpA1;
         Comparable cmpComparable = cmpVec.distanceTo(MinecraftAccessor.getPlayer().position());
         cmpVec = (Vec3)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpVec.distanceTo(MinecraftAccessor.getPlayer().position()));
      }));
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(HORIZONTAL, 10));

      for (Object item2 : HORIZONTAL) {
         Vec3 vec6 = (Vec3)item2;
         list.add(new VecPathTarget(vec6));
      }

      List list2 = (List)list;
      return !list2.isEmpty() && PathGeometryHelper.INSTANCE.findGroundBelow(vec, 0) == null
         ? list2
         : (flag ? CollectionsKt.plus(CollectionsKt.listOf(blockPathTarget), list2) : CollectionsKt.plus(list2, blockPathTarget));
   }

   private void updateEntry(VoidgloomBossTracker.BlockPosHolder blockPosHolder) {
      long timestampAlt = ServerTickClock.INSTANCE.getTimestampAlt();
      Long val = timestamp;
      if (val != null) {
         if (timestampAlt - val < 10L) {
            this.updateEntrySecondary(blockPosHolder);
            return;
         }

         timestamp = null;
         NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Glyph still there 10t after arriving, going again");
      }

      Long val2 = secondaryTimestamp;
      if (val2 != null && timestampAlt < val2) {
         MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
      } else {
         SpatialTarget spatialTarget = (SpatialTarget)entriesList.get(count);
         boolean flag = spatialTarget instanceof BlockPathTarget;
         PathTravelModes pathTravelModes = auxEntry;
         MacroTravelSettings travelMode = SlayerMainFeature.INSTANCE.getTravelMode();
         double value = flag ? 0.5 : 0.3;
         Vec3 vec = WorldUtils.centerOf(blockPosHolder.getBlockPos());
         WalkSettings walkSettings = new WalkSettings(null, false, null, false, true, false, null, null, false, 0.0, null, 2031, null);
         PathfindingEngine.FallbackAction fallbackAction = auxEntry.isWalk() ? PathfindingEngine.FallbackAction.WALK : PathfindingEngine.FallbackAction.FAIL;
         Runnable task = () -> VoidgloomGlyphCloakPlanner.updateTimestamp(flag);
         PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            pathTravelModes,
            PathfindingEngine.Settings.copyWithDefaults(
               travelMode.resolveTarget(
                  new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> VoidgloomGlyphCloakPlanner.resolveAuxEntry(blockPosHolder, (java.lang.String) str)), value, vec, false, walkSettings, fallbackAction)
               ),
               null,
               null,
               null,
               0.0,
               null,
               null,
               0.0,
               false,
               0L,
               null,
               null,
               null,
               null,
               ModeWeights.COMPANION.getDefault(),
               null,
               null,
               false,
               122879,
               null
            ),
            null,
            8,
            null
         );
      }
   }

   private void updateEntrySecondary(VoidgloomBossTracker.BlockPosHolder blockPosHolder) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player.getY() >= (double)blockPosHolder.getBlockPos().getY() + 0.5) {
         MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
      } else {
         float yaw = Rotation.COMPANION.resolveRotationSecondary(WorldUtils.centerOf(blockPosHolder.getBlockPos()), player.position()).getYaw();
         MovementController.moveAlongYawDefault(MovementController.INSTANCE, yaw, player.getYRot(), false, false, false, 12, null);
      }
   }

   public static final WalkPathExecutor.Controls resolveAltEntry(int idx) {
      return altEntry;
   }

   public static final boolean matchesBounds(AABB bounds, PlayerPhysicsSimulator playerPhysicsSimulator) {
      return bounds.contains(playerPhysicsSimulator.getPosition());
   }

   public static final WalkPathExecutor.Controls resolveFallbackEntry(int idx) {
      return fallbackEntry;
   }

   public static final void updateTimestamp(boolean flag) {
      timestamp = ServerTickClock.INSTANCE.getTimestampAlt();
      NebulaChatLogger.logText(
         VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Glyph reached (" + (flag ? "on top" : "beside it") + "), waiting for it to break"
      );
   }

   public static final Unit resolveAuxEntry(VoidgloomBossTracker.BlockPosHolder blockPosHolder, String str) {
      if (!auxEntry.isWalk()) {
         deferredEntry = blockPosHolder;
      }

      count = (count + 1) % entriesList.size();
      secondaryTimestamp = ServerTickClock.INSTANCE.getTimestampAlt() + 5L;
      NebulaChatLogger.logText(
         VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
         "Glyph trip failed: "
            + str
            + ", "
            + (!auxEntry.isWalk() ? "walking from now on" : "trying spot " + (count + 1) + "/" + entriesList.size())
      );
      return Unit.INSTANCE;
   }

   public static final class Entry {
      public final PathTravelModes entry;
      public final boolean enabled;

      public Entry(PathTravelModes entry2, boolean enabled2) {
         this.entry = entry2;
         this.enabled = enabled2;
      }

      public final PathTravelModes getEntry() {
         return this.entry;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }
   }

}
