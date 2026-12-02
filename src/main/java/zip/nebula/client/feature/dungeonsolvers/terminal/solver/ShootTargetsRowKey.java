package zip.nebula.client.feature.dungeonsolvers.terminal.solver;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;

public record ShootTargetsRowKey(
    Vec3i eye,
    ShootTargetsWallDirection gap,
    int row,
    List<BlockPos> open
) {
}
