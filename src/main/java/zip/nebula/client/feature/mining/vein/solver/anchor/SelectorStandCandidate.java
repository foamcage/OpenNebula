package zip.nebula.client.feature.mining.vein.solver.anchor;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public record SelectorStandCandidate(
    long cellKey,
    Vec3 feetPos,
    Vec3 eyePos,
    List<BlockPos> reachableBlocks,
    double wallPenalty
) {
    public long getTimestamp() {
        return this.cellKey;
    }

    public Vec3 getVec() {
        return this.feetPos;
    }

    public Vec3 getVecPrimary() {
        return this.eyePos;
    }

    public List<BlockPos> getItems() {
        return this.reachableBlocks;
    }

    public double getDistance() {
        return this.wallPenalty;
    }
}
