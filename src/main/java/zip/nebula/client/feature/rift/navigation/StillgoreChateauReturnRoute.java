package zip.nebula.client.feature.rift.navigation;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
public final class StillgoreChateauReturnRoute implements RiftZoneRoute {

    public boolean active;

    public final String label = "Timed out waiting to exit the Prince portal platform";

    public final String activeLabel;

    public final BlockPos targetPos;

    public final BlockPos activeTargetPos;


    public StillgoreChateauReturnRoute() {
        this.activeLabel = "Timed out waiting to reach the Prince return position";
        this.targetPos = new BlockPos(166, 75, 84);
        this.activeTargetPos = new BlockPos(165, 77, 92);
    }

    @Override
    public String getEntryWaypointName() {
        return this.label;
    }

    @Override
    public String getExitWaypointName() {
        return this.activeLabel;
    }

    @Override
    public boolean needsPortalTransition() {
        return this.hasReturnRouteNow();
    }

    @Override
    public boolean isInTargetZone() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT && (Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Stillgore Ch\u00e2teau") || Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Stillgore Chteau"));
    }

    @Override
    public boolean isReadyToOperate() {
        return this.isInTargetZone();
    }

    @Override
    public RiftZoneRoute.TransitionStatus tickTransition(boolean flag, boolean flag2) {
        if (!flag2) {
            return !this.isInTargetZone() ? new RiftZoneRoute.TransitionStatus.Failed("Left Stillgore Ch\u00e2teau during Prince platform exit") : this.resolveComponent(flag);
        } else if (flag) {
            this.resetTransition();
            return RiftZoneRoute.TransitionStatus.Running.INSTANCE;
        } else if (this.hasReturnRouteNow()) {
            return RiftZoneRoute.TransitionStatus.Running.INSTANCE;
        } else {
            return this.hasReturnRoute() ? RiftZoneRoute.TransitionStatus.Complete.INSTANCE : RiftZoneRoute.TransitionStatus.Running.INSTANCE;
        }
    }

    @Override
    public void resetTransition() {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        this.active = false;
    }

    private RiftZoneRoute.TransitionStatus resolveComponent(boolean flag) {
        if (MinecraftAccessor.getPlayer() == null) {
            return new RiftZoneRoute.TransitionStatus.Failed("Player is null");
        } else if (this.active) {
            return new RiftZoneRoute.TransitionStatus.Failed("Could not navigate across the Prince portal gap");
        } else if (!flag && MinecraftAccessor.getInstance().gui.screen() == null && MinecraftAccessor.getInstance().gui.overlay() == null) {
            if (this.hasReturnRoute()) {
                return RiftZoneRoute.TransitionStatus.Complete.INSTANCE;
            } else {
                SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(this.activeTargetPos);
                WalkSettings walkSettings = new WalkSettings(PathfindingEngine.SneakPolicy.NEVER, true);
                PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, null, new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> StillgoreChateauReturnRoute.handleStillgoreChateauReturnRoute(this, (java.lang.String) str)), 0.15, walkSettings), null, 10, null);
                return RiftZoneRoute.TransitionStatus.Running.INSTANCE;
            }
        } else if (PathfindingEngine.INSTANCE.shouldPathfindingEngineSafe()) {
            return new RiftZoneRoute.TransitionStatus.Failed("Prince platform exit was interrupted during the jump");
        } else {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            return RiftZoneRoute.TransitionStatus.Running.INSTANCE;
        }
    }

    private boolean hasReturnRoute() {
        boolean flag = false;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if ((player != null) && (player.onGround())) {
            label40: {
                player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    Vec3 vec = player.position();
                    if (vec != null) {
                        Vec3 vec2 = vec;
                        flag = this.activeTargetPos.distSqr(WorldUtils.toBlockPos(vec2)) <= 2.0;
                        break label40;
                    }
                }
                flag = false;
            }
            if (flag) {
                return true;
            }
        }
        return false;
    }

    private boolean hasReturnRouteNow() {
        boolean flag = false;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if ((player != null) && (player.onGround())) {
            label40: {
                player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    Vec3 vec = player.position();
                    if (vec != null) {
                        Vec3 vec2 = vec;
                        flag = this.targetPos.distSqr(WorldUtils.toBlockPos(vec2)) <= 2.0;
                        break label40;
                    }
                }
                flag = false;
            }
            if (flag) {
                return true;
            }
        }
        return false;
    }

    public static final Unit handleStillgoreChateauReturnRoute(StillgoreChateauReturnRoute stillgoreChateauReturnRoute, String str) {
        stillgoreChateauReturnRoute.active = true;
        return Unit.INSTANCE;
    }
}
