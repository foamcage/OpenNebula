package zip.nebula.client.feature.dojo.stamina;

import java.util.Map;
import kotlin.Pair;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.ranges.IntRange;
import zip.nebula.client.feature.dojo.DataHolderFallback;

public final class StaminaModels {
    private StaminaModels() {
    }

    public enum BlockedOption {
        BLOCKED,
        TOUCHED,
        OFF_PLATFORM,
        NOT_PAST;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public record Opening(int bottom, int top) {
        public int getBottom() {
            return this.bottom;
        }

        public int getTop() {
            return this.top;
        }
    }

    public record Window(long enter, long leave) {
        public long getEnter() {
            return this.enter;
        }

        public long getLeave() {
            return this.leave;
        }
    }

    public record Hole(IntRange columns, Opening opening) {
        public IntRange getColumns() {
            return this.columns;
        }

        public Opening getOpening() {
            return this.opening;
        }

        public double getDistance() {
            return (double) (this.columns.getFirst() + this.columns.getLast() + 1) / 2.0;
        }
    }

    public record Pass(DataHolderFallback wall, Hole hole, Window window) {
        public DataHolderFallback getWall() {
            return this.wall;
        }

        public Hole getHole() {
            return this.hole;
        }

        public Window getWindow() {
            return this.window;
        }

        public double getDistance() {
            return this.hole.getDistance();
        }

        public Opening getOpening() {
            return this.hole.getOpening();
        }

        public Pass computePass(DataHolderFallback wall2, Hole hole2, Window window2) {
            return new Pass(wall2, hole2, window2);
        }

        public static Pass copyWithDefaults(Pass pass, DataHolderFallback wall2, Hole hole2, Window window2, int mask, Object marker) {
            if ((mask & 1) != 0) {
                wall2 = pass.wall;
            }
            if ((mask & 2) != 0) {
                hole2 = pass.hole;
            }
            if ((mask & 4) != 0) {
                window2 = pass.window;
            }
            return pass.computePass(wall2, hole2, window2);
        }
    }

    public record Launch(int runUp, boolean crouch, int ticks) {
        public int getRunUp() {
            return this.runUp;
        }

        public boolean isCrouch() {
            return this.crouch;
        }

        public int getTicks() {
            return this.ticks;
        }
    }

    public record Trial(int ticks, BlockedOption miss) {
        public int getTicks() {
            return this.ticks;
        }

        public BlockedOption getMiss() {
            return this.miss;
        }
    }

    public record DataHolder(Launch launch, Launch launchPrimary, int count, Map lookupMap) {
        public Launch getLaunch() {
            return this.launch;
        }

        public Launch getLaunchPrimary() {
            return this.launchPrimary;
        }

        public int getCount() {
            return this.count;
        }

        public Map getLookupMap() {
            return this.lookupMap;
        }
    }

    public record DataHolderPrimary(DataHolderFallback dataHolderFallback, int count, boolean enabled, long timestamp) {
        public DataHolderFallback getDataHolderFallback() {
            return this.dataHolderFallback;
        }

        public int getCount() {
            return this.count;
        }

        public boolean isEnabled() {
            return this.enabled;
        }

        public long getTimestamp() {
            return this.timestamp;
        }
    }

    public record DataHolderSecondary(Pass pass, Pair pair, Pass passPrimary, boolean enabled, boolean enabledPrimary) {
        public Pass getPass() {
            return this.pass;
        }

        public Pair getPair() {
            return this.pair;
        }

        public Pass getPassPrimary() {
            return this.passPrimary;
        }

        public boolean isEnabled() {
            return this.enabled;
        }

        public boolean isEnabledPrimary() {
            return this.enabledPrimary;
        }
    }

    public record TimestampHolder(long timestamp, boolean enabled) {
        public long getTimestamp() {
            return this.timestamp;
        }

        public boolean isEnabled() {
            return this.enabled;
        }
    }
}
