package zip.nebula.client.feature.dungeonsolvers.puzzle.solver;

import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import net.minecraft.core.BlockPos;

public final class WaterBoardModels {
    private WaterBoardModels() {
    }

    public enum LeverColor {
        QUARTZ("quartz_block", new BlockPos(20, 61, 20)),
        GOLD("gold_block", new BlockPos(20, 61, 15)),
        COAL("coal_block", new BlockPos(20, 61, 10)),
        DIAMOND("diamond_block", new BlockPos(10, 61, 20)),
        EMERALD("emerald_block", new BlockPos(10, 61, 15)),
        CLAY("hardened_clay", new BlockPos(10, 61, 10)),
        WATER("water", new BlockPos(15, 60, 5));

        public static final EnumEntries<LeverColor> ENTRIES = EnumEntriesKt.enumEntries(values());

        private final String label;
        private final BlockPos targetPos;

        LeverColor(String label, BlockPos targetPos) {
            this.label = label;
            this.targetPos = targetPos;
        }

        public String getLabel() {
            return this.label;
        }

        public BlockPos getTargetPos() {
            return this.targetPos;
        }

        public static EnumEntries<LeverColor> getEntries() {
            return ENTRIES;
        }
    }

    public enum WaterFlowGate {
        WATER(new BlockPos(15, 58, 8), LeverColor.WATER),
        CLAY_EMERALD(new BlockPos(12, 58, 12), LeverColor.CLAY, LeverColor.EMERALD),
        EMERALD_DIAMOND(new BlockPos(12, 58, 17), LeverColor.EMERALD, LeverColor.DIAMOND),
        COAL_GOLD(new BlockPos(18, 58, 12), LeverColor.COAL, LeverColor.GOLD),
        GOLD_QUARTZ(new BlockPos(18, 58, 17), LeverColor.GOLD, LeverColor.QUARTZ);

        public static final EnumEntries<WaterFlowGate> ENTRIES = EnumEntriesKt.enumEntries(values());

        private final BlockPos targetPos;
        private final LeverColor[] leverColorArray;

        WaterFlowGate(BlockPos targetPos, LeverColor... leverColorArray) {
            this.targetPos = targetPos;
            this.leverColorArray = leverColorArray;
        }

        public BlockPos getTargetPos() {
            return this.targetPos;
        }

        public LeverColor[] getLeverColorArray() {
            return this.leverColorArray;
        }

        public static EnumEntries<WaterFlowGate> getEntries() {
            return ENTRIES;
        }
    }

    public record Action(LeverColor lever, int tick) {
        public LeverColor getLever() {
            return this.lever;
        }

        public int getTick() {
            return this.tick;
        }
    }

    public static final class WaterBoardPlan {
        private final List<Action> items;
        private Long timestamp;
        private boolean active;

        public WaterBoardPlan(List<Action> actions) {
            this.items = CollectionsKt.toMutableList(actions);
        }

        public List<Action> getItems() {
            return this.items;
        }

        public Long getTimestamp() {
            return this.timestamp;
        }

        public boolean isActive() {
            return this.active;
        }

        public void markOutOfSync() {
            this.active = true;
        }

        public void handleLeverColor(LeverColor leverColor, long serverTicks) {
            if (this.active) {
                return;
            }
            int matchIndex = this.findFirstActionIndex(leverColor);
            Action matchedAction = CollectionsKt.getOrNull(this.items, matchIndex);
            Action headAction = CollectionsKt.firstOrNull(this.items);
            if (!this.canExecuteActionNow(leverColor, matchedAction, headAction, serverTicks)) {
                this.markOutOfSync();
                return;
            }
            if (leverColor == LeverColor.WATER && this.timestamp == null) {
                this.timestamp = serverTicks;
            }
            this.items.remove(matchIndex);
        }

        private int findFirstActionIndex(LeverColor leverColor) {
            for (int i = 0; i < this.items.size(); i++) {
                if (this.items.get(i).getLever() == leverColor) {
                    return i;
                }
            }
            return -1;
        }

        private boolean canExecuteActionNow(LeverColor leverColor, Action matched, Action head, long serverTicks) {
            if (matched == null || head == null || matched.getTick() != head.getTick()) {
                return false;
            }
            if (this.timestamp == null) {
                if (matched.getTick() != 0) {
                    return false;
                }
                if (leverColor == LeverColor.WATER && this.hasPendingZeroTickSetupLever()) {
                    return false;
                }
            }
            return matched.getTick() <= 0 || this.resolveRemainingTicks(matched, serverTicks) < 20L;
        }

        private boolean hasPendingZeroTickSetupLever() {
            for (Action action : this.items) {
                if (action.getTick() == 0 && action.getLever() != LeverColor.WATER) {
                    return true;
                }
            }
            return false;
        }

        public long resolveRemainingTicks(Action action, long serverTicks) {
            long elapsed = this.timestamp != null ? serverTicks - this.timestamp : 0L;
            return (long) action.getTick() - elapsed;
        }
    }

    public static final class WaterBoardRunner {
        private boolean active;

        public void handleWaterBoardPlan(WaterBoardPlan plan, boolean hadPendingAction) {
            if (hadPendingAction || (plan != null && (plan.getTimestamp() != null || plan.isActive()))) {
                this.active = true;
            }
            if (this.active && plan != null) {
                plan.markOutOfSync();
            }
        }

        public void reset() {
            this.active = false;
        }

        public boolean isActive() {
            return this.active;
        }
    }
}
