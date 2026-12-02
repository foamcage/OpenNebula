package zip.nebula.client.feature.slayer.inferno;

import net.minecraft.core.BlockPos;

public final class InfernoHazardModels {

    private InfernoHazardModels() {
    }

    public record BeamTimingProfile(int count, int primaryCount, int secondaryCount, int alternateCount) {

        public int getCount() {
            return this.count;
        }

        public int getPrimaryCount() {
            return this.primaryCount;
        }

        public int getSecondaryCount() {
            return this.secondaryCount;
        }

        public int getAlternateCount() {
            return this.alternateCount;
        }
    }

    public record BeamAngleSample(long timestamp, double distance) {

        public long getTimestamp() {
            return this.timestamp;
        }

        public double getDistance() {
            return this.distance;
        }
    }

    public record UnownedBeamSnapshot(
        double distance,
        double primaryDistance,
        double secondaryDistance,
        double alternateDistance,
        double fallbackDistance,
        double extendedDistance
    ) {

        public double getDistance() {
            return this.distance;
        }

        public double getPrimaryDistance() {
            return this.primaryDistance;
        }

        public double getSecondaryDistance() {
            return this.secondaryDistance;
        }

        public double getAlternateDistance() {
            return this.alternateDistance;
        }

        public double getFallbackDistance() {
            return this.fallbackDistance;
        }

        public double getExtendedDistance() {
            return this.extendedDistance;
        }
    }

    public record PitCellSnapshot(
        BlockPos blockPos,
        double distance,
        double primaryDistance,
        boolean enabled,
        boolean primaryEnabled
    ) {

        public BlockPos getBlockPos() {
            return this.blockPos;
        }

        public double getDistance() {
            return this.distance;
        }

        public double getPrimaryDistance() {
            return this.primaryDistance;
        }

        public boolean isEnabled() {
            return this.enabled;
        }

        public boolean isPrimaryEnabled() {
            return this.primaryEnabled;
        }
    }

    public record BeamSectorSnapshot(
        double distance,
        double primaryDistance,
        double secondaryDistance,
        double alternateDistance,
        double fallbackDistance,
        double extendedDistance,
        double internalDistance,
        boolean enabled
    ) {

        public double getDistance() {
            return this.distance;
        }

        public double getPrimaryDistance() {
            return this.primaryDistance;
        }

        public double getSecondaryDistance() {
            return this.secondaryDistance;
        }

        public double getAlternateDistance() {
            return this.alternateDistance;
        }

        public double getFallbackDistance() {
            return this.fallbackDistance;
        }

        public double getExtendedDistance() {
            return this.extendedDistance;
        }

        public double getInternalDistance() {
            return this.internalDistance;
        }

        public boolean isEnabled() {
            return this.enabled;
        }

        public double getDirectDistance() {
            return this.enabled ? 1.2 : 9.5;
        }
    }

    public record WaveOriginSnapshot(BlockPos blockPos, long timestamp) {

        public BlockPos getBlockPos() {
            return this.blockPos;
        }

        public long getTimestamp() {
            return this.timestamp;
        }
    }
}
