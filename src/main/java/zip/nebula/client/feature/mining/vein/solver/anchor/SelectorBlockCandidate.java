package zip.nebula.client.feature.mining.vein.solver.anchor;

import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.mining.core.MiningAimCandidate;

public final class SelectorBlockCandidate {

    private final BlockPos blockPos;
    private final SelectorStandCandidate standSpot;
    private double cost;
    private final double estimatedAnglePenalty;
    private MiningAimCandidate aimCandidate;

    public SelectorBlockCandidate(
        BlockPos blockPos,
        SelectorStandCandidate standSpot,
        double cost,
        double estimatedAnglePenalty
    ) {
        this.blockPos = blockPos;
        this.standSpot = standSpot;
        this.cost = cost;
        this.estimatedAnglePenalty = estimatedAnglePenalty;
    }

    public BlockPos getBlockPos() {
        return this.blockPos;
    }

    public SelectorStandCandidate getStandSpot() {
        return this.standSpot;
    }

    public double getCost() {
        return this.cost;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }

    public double getEstimatedAnglePenalty() {
        return this.estimatedAnglePenalty;
    }

    public MiningAimCandidate getAimCandidate() {
        return this.aimCandidate;
    }

    public void setAimCandidate(MiningAimCandidate aimCandidate) {
        this.aimCandidate = aimCandidate;
    }
}
