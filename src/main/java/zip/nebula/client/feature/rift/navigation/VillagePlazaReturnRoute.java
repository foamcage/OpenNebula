package zip.nebula.client.feature.rift.navigation;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import net.minecraft.client.player.LocalPlayer;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.pathfinding.grid.BlockPathTarget;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import net.minecraft.core.BlockPos;
public final class VillagePlazaReturnRoute implements RiftZoneRoute {
   public boolean active;

   @Override
   public boolean isInTargetZone() {
      return this.isReturnRoute();
   }

   @Override
   public boolean isReadyToOperate() {
      return this.isReturnRoute();
   }

   @Override
   public RiftZoneRoute.TransitionStatus tickTransition(boolean flag, boolean flag2) {
      if (this.active) {
         return new RiftZoneRoute.TransitionStatus.Failed("Failed to pathfind from Village Plaza to the return position.");
      } else if (!flag && MinecraftAccessor.getInstance().gui.screen() == null && MinecraftAccessor.getInstance().gui.overlay() == null) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            this.resetTransition();
            return RiftZoneRoute.TransitionStatus.Running.INSTANCE;
         } else {
            LocalPlayer player2 = player;
            if (!this.isReturnRoute()) {
               this.resetTransition();
               return RiftZoneRoute.TransitionStatus.Running.INSTANCE;
            } else if (player2.onGround() && VillagePlazaReturnRoute.VillagePlazaAnchor.getANCHOR_POS().distSqr(MobHeadTextureUtil.resolveBlockPosForEntityPrimary(player2)) <= 2.0) {
               PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               return RiftZoneRoute.TransitionStatus.Complete.INSTANCE;
            } else if (!PathfindingMapCache.INSTANCE.isActive()) {
               PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               return RiftZoneRoute.TransitionStatus.Running.INSTANCE;
            } else {
               SpatialTarget waypointArea = VillagePlazaReturnRoute.VillagePlazaAnchor.getWaypointArea();
               WalkSettings walkSettings = new WalkSettings(true);
               PathfindingEngine.handlePathfindingEngineAlt(
                  PathfindingEngine.INSTANCE,
                  waypointArea,
                  null,
                  new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> VillagePlazaReturnRoute.handleVillagePlazaReturnRoute(this, (java.lang.String) str)), 0.15, walkSettings),
                  null,
                  10,
                  null
               );
               return RiftZoneRoute.TransitionStatus.Running.INSTANCE;
            }
         }
      } else {
         this.resetTransition();
         return RiftZoneRoute.TransitionStatus.Running.INSTANCE;
      }
   }

   @Override
   public void resetTransition() {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      this.active = false;
   }

   private boolean isReturnRoute() {
      return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT
         && (RiftModule.INSTANCE.getRiftZone() == RiftZone.VillagePlaza || Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Village Plaza"));
   }




   public static final Unit handleVillagePlazaReturnRoute(VillagePlazaReturnRoute villagePlazaReturnRoute, String str) {
      villagePlazaReturnRoute.active = true;
      return Unit.INSTANCE;
   }

   public final static class VillagePlazaAnchor {
      public static final BlockPos ANCHOR_POS = new BlockPos(18, 69, -31);
      public static final BlockPathTarget waypointArea = SpatialTargetFactory.fromBlockPos(ANCHOR_POS);

      public static final BlockPos getANCHOR_POS() {
         return ANCHOR_POS;
      }

      public static final BlockPathTarget getWaypointArea() {
         return waypointArea;
      }
   }
}
