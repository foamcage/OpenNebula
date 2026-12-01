package zip.nebula.client.feature.farming.route;
import java.util.Objects;
import net.minecraft.client.player.LocalPlayer;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
public final class GardenBoundsUtil {
   public static final boolean matchesBlockPos(BlockPos pos) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      return !(player == null || !Objects.equals(MobHeadTextureUtil.resolveBlockPosForEntity(player), pos) || !player.onGround() && !player.isInLiquid()) || (PlayerSpatialUtil.isStandableBlock(pos) || !WorldUtils.getBlockStateOrCached(pos).getFluidState().isEmpty());
   }
}
