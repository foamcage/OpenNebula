package zip.nebula.client.util.world;

import net.minecraft.core.BlockPos;

public interface BlockTargetSelector {
   BlockPos selectBestTarget();

   BlockPos selectNextTarget(BlockPos pos);
}
