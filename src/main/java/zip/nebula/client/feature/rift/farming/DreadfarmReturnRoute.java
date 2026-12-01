package zip.nebula.client.feature.rift.farming;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function2;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.pathfinding.engine.FastCancelException;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.rift.navigation.RiftZone;
import zip.nebula.client.feature.rift.navigation.RiftZoneRoute;
public final class DreadfarmReturnRoute implements RiftZoneRoute {
   public boolean active;
   public int counter;

   @Override
   public boolean isInTargetZone() {
      return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT
         && (RiftModule.INSTANCE.getRiftZone() == RiftZone.Dreadfarm || Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Dreadfarm"));
   }

   @Override
   public boolean isReadyToOperate() {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT) {
         RiftZone riftZone = RiftModule.INSTANCE.getRiftZone();
         RiftZone[] riftZones = new RiftZone[]{RiftZone.LivingCave, RiftZone.LivingStillness};
         if (NebulaRuntime.isPayloadAlt(riftZone, riftZones)) {
            return true;
         }

         String deferred_text = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
         String[] strs = new String[]{"Living Cave", "Living Stillness"};
         if (NebulaRuntime.isPayloadAlt(deferred_text, strs)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public RiftZoneRoute.TransitionStatus tickTransition(boolean flag, boolean flag2) {
      if (this.active) {
         return new RiftZoneRoute.TransitionStatus.Failed("Failed to return from Dreadfarm to Living Cave.");
      } else if (this.hasReturnRoute()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         return RiftZoneRoute.TransitionStatus.Complete.INSTANCE;
      } else if (!flag && MinecraftAccessor.getInstance().gui.screen() == null && MinecraftAccessor.getInstance().gui.overlay() == null) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            return RiftZoneRoute.TransitionStatus.Running.INSTANCE;
         } else {
            LocalPlayer player2 = player;
            if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
               Vec3 vec = player2.position();
               double value = 3.0;
               Block[] blocks = new Block[]{(Block)Blocks.DYED_TERRACOTTA.yellow(), (Block)Blocks.DYED_TERRACOTTA.red()};
               Function2 isAnyBlock = BlockQueryUtil.isAnyBlock(blocks);
               BlockPos pos = null;
               Vec3 vec2 = vec;
               int idx = (int)value + 1;
               int x = (int)vec.x;
               int y = (int)vec.y;
               int z = (int)vec.z;
               double value2 = value * value;
               int index = x - idx;
               int index2 = y - idx;
               int index3 = z - idx;
               int index4 = x + idx;
               int index5 = y + idx;
               int index6 = z + idx;
               CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
               final BlockPos[] posBox = new BlockPos[]{ pos };
               BlockQueryUtil.forEachBlockInBoxWhile(cachedBlockAccessor, index, index2, index3, index4, index5, index6, mutableBlockEntry -> {
                   BlockState blockState = mutableBlockEntry.state;
                   BlockPos pos2 = mutableBlockEntry.pos;
                   double value3 = (double)pos2.getX() + 0.5 - vec2.x;
                   double value4 = (double)pos2.getY() + 0.5 - vec2.y;
                   double value5 = (double)pos2.getZ() + 0.5 - vec2.z;
                   if (value3 * value3 + value4 * value4 + value5 * value5 <= value2 && (Boolean)isAnyBlock.invoke(pos2, blockState)) {
                      posBox[0] = mutableBlockEntry.toImmutablePos();
                      return false;
                   }
                   return true;
               });
               pos = posBox[0];

               if (pos != null) {
                  return RiftZoneRoute.TransitionStatus.Running.INSTANCE;
               }
            }

            if (!PathfindingMapCache.INSTANCE.isActive()) {
               PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               return RiftZoneRoute.TransitionStatus.Running.INSTANCE;
            } else {
               if (this.counter < CollectionsKt.getLastIndex(DreadfarmReturnRoute.DreadfarmWaypoints.getITEMS())
                  && player2.onGround()
                  && ((BlockPos)DreadfarmReturnRoute.DreadfarmWaypoints.getITEMS().get(this.counter)).distSqr(MobHeadTextureUtil.resolveBlockPosForEntityPrimary(player2)) <= 2.0) {
                  int index7 = this.counter++;
                  PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               }

               SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(
                  (BlockPos)DreadfarmReturnRoute.DreadfarmWaypoints.getITEMS().get(this.counter)
               );
               WalkSettings walkSettings = new WalkSettings(PathfindingEngine.SneakPolicy.NEVER, true);
               PathfindingEngine.handlePathfindingEngineAlt(
                  PathfindingEngine.INSTANCE,
                  spatialTarget,
                  null,
                  new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> DreadfarmReturnRoute.handleDreadfarmReturnRoute(this, (java.lang.String) str)), walkSettings),
                  null,
                  10,
                  null
               );
               return RiftZoneRoute.TransitionStatus.Running.INSTANCE;
            }
         }
      } else {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         return RiftZoneRoute.TransitionStatus.Running.INSTANCE;
      }
   }

   @Override
   public void resetTransition() {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      this.active = false;
      this.counter = 0;
   }

   private boolean hasReturnRoute() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      boolean flag;
      if (player != null) {
         LocalPlayer player2 = player;
         flag = player2.onGround() && DreadfarmReturnRoute.DreadfarmWaypoints.getANCHOR_POS().distSqr(MobHeadTextureUtil.resolveBlockPosForEntityPrimary(player2)) <= 2.0;
      } else {
         flag = false;
      }

      return flag;
   }




   public static final Unit handleDreadfarmReturnRoute(DreadfarmReturnRoute dreadfarmReturnRoute, String str) {
      dreadfarmReturnRoute.active = true;
      return Unit.INSTANCE;
   }

   public final static class DreadfarmWaypoints {
      public static final List ITEMS;
      public static final BlockPos ANCHOR_POS;

      public static final List getITEMS() {
         return ITEMS;
      }

      public static final BlockPos getANCHOR_POS() {
         return ANCHOR_POS;
      }

      static {
         BlockPos[] posArr = new BlockPos[]{
            new BlockPos(-9, 77, -160), new BlockPos(-1, 81, -153), new BlockPos(12, 70, -157)
         };
         ITEMS = CollectionsKt.listOf(posArr);
         ANCHOR_POS = (BlockPos)CollectionsKt.last(ITEMS);
      }
   }
}
