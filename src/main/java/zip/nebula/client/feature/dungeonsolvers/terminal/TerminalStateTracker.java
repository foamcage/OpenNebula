package zip.nebula.client.feature.dungeonsolvers.terminal;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
public final class TerminalStateTracker {

    public final long openedAtMs;

    public final int containerId;

    public final long initialDelayMs;

    public final long clickDelayMs;

    public TerminalBoard serverBoard;

    public final FloorSevenTerminalType terminalType;

    public final List pendingClicks;

    public final Map startsWithSnapshots;

    public final Map confirmedStartsWithSlots;

    public String lastStatusNote;

    public Integer lastClickedSlot;

    public Long firstClickAtMs;

    public boolean completed;

    public static final int STABILITY = 8;

    public final int getContainerId() {
        return this.containerId;
    }

    public final boolean tryMarkCompleted(TerminalSolution terminalSolution) {
        if (!this.completed && this.firstClickAtMs != null && this.pendingClicks.isEmpty() && terminalSolution.isSolved()) {
            this.completed = true;
            return true;
        } else {
            return false;
        }
    }

    public static final boolean isConfirmedSlotStale(List list, Entry entry) {
        return !Objects.equals(((TerminalCell) list.get(((Number) entry.getKey()).intValue())).getItem(), entry.getValue());
    }

    public final long getClickDelayMs() {
        return this.clickDelayMs;
    }

    public final Integer getLastClickedSlot() {
        return this.lastClickedSlot;
    }

    public final TerminalBoard getServerBoard() {
        return this.serverBoard;
    }

    public static final boolean isSnapshotSlotStale(List list, Entry entry) {
        return !Objects.equals(((TerminalCell) list.get(((Number) entry.getKey()).intValue())).getItem(), ((TerminalCell) entry.getValue()).getItem());
    }

    public final void recordClickSent(TerminalAction terminalAction, long longVal) {
        this.lastClickedSlot = terminalAction.getSlot();
        if (this.firstClickAtMs == null) {
            this.firstClickAtMs = longVal;
        }
    }

    public final TerminalBoard getPredictedBoard() {
        List list = CollectionsKt.toMutableList(this.serverBoard.getCells());
        Iterable pendingClicks2 = this.pendingClicks;
        for (Object item : pendingClicks2) {
            TerminalStateTracker.Pending pending = (TerminalStateTracker.Pending) item;
            list.set(pending.getAction().getSlot(), pending.getExpected());
        }
        return TerminalBoard.copyWithDefaults(this.serverBoard, null, list, 1, null);
    }

    public final boolean isCompleted() {
        return this.completed;
    }

    public final void setLastStatusNote(String lastStatusNote2) {
        this.lastStatusNote = lastStatusNote2;
    }

    public final String getLastStatusNote() {
        return this.lastStatusNote;
    }

    public final boolean applyServerBoard(TerminalBoard terminalBoard, Integer intVal) {
        boolean flag = false;
        if (Objects.equals(terminalBoard.getTitle(), this.serverBoard.getTitle()) && terminalBoard.getCells().size() == this.serverBoard.getCells().size()) {
            List list = CollectionsKt.toMutableList(terminalBoard.getCells());
            if (this.terminalType == FloorSevenTerminalType.STARTS_WITH) {
                CollectionsKt.removeAll(this.startsWithSnapshots.entrySet(), ((kotlin.jvm.functions.Function1) entry -> TerminalStateTracker.isSnapshotSlotStale(list, (java.util.Map.Entry) entry)));
                Map startsWithSnapshots2 = this.startsWithSnapshots;
                for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(startsWithSnapshots2.entrySet()))) {
                    int idx = ((Number) entry2.getKey()).intValue();
                    TerminalCell value = (TerminalCell) entry2.getValue();
                    TerminalCell terminalCell = (TerminalCell) list.get(idx);
                    if (intVal != null && idx == intVal || terminalCell.isServerGlint() && !value.isServerGlint()) {
                        this.confirmedStartsWithSlots.put(idx, terminalCell.getItem());
                    }
                }
                CollectionsKt.removeAll(this.confirmedStartsWithSlots.entrySet(), ((kotlin.jvm.functions.Function1) entry -> TerminalStateTracker.isConfirmedSlotStale(list, (java.util.Map.Entry) entry)));
                this.startsWithSnapshots.keySet().removeAll(this.confirmedStartsWithSlots.keySet());
                Iterable keys = this.confirmedStartsWithSlots.keySet();
                for (Object item : keys) {
                    int index = ((Number) item).intValue();
                    list.set(index, TerminalCell.copyWithDefaults((TerminalCell) list.get(index), null, null, 0, true, false, false, 55, null));
                }
            }
            Iterable pendingClicks2 = this.pendingClicks;
            int index2 = 0;
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(pendingClicks2, 10));
            for (Object item2 : pendingClicks2) {
                TerminalStateTracker.Pending pending = (TerminalStateTracker.Pending) item2;
                list2.add(pending.getAction().getSlot());
            }
            Iterator it = CollectionsKt.distinct((List) list2).iterator();
            while (it.hasNext()) {
                int index3 = ((Number) it.next()).intValue();
                List pendingClicks3 = this.pendingClicks;
                ListIterator listIterator = pendingClicks3.listIterator(pendingClicks3.size());
                int index4;
                while (true) {
                    if (!listIterator.hasPrevious()) {
                        index4 = -1;
                        break;
                    }
                    label78: {
                        TerminalStateTracker.Pending pending2 = (TerminalStateTracker.Pending) listIterator.previous();
                        if (pending2.getAction().getSlot() == index3) {
                            if (switch(this.terminalType) {
                                case STARTS_WITH, COLORS ->
                                    ((TerminalCell) list.get(index3)).isCompleted();
                                default ->
                                    Objects.equals(pending2.getExpected().getItem(), ((TerminalCell) list.get(index3)).getItem());
                            }) {
                                flag = true;
                                break label78;
                            }
                        }
                        flag = false;
                    }
                    if (flag) {
                        index4 = listIterator.nextIndex();
                        break;
                    }
                }
                index2 = index4;
                if (index2 >= 0) {
                    Iterable iterable = CollectionsKt.take(this.pendingClicks, index2 + 1);
                    Collection list3 = new ArrayList();
                    for (Object item3 : iterable) {
                        TerminalStateTracker.Pending pending3 = (TerminalStateTracker.Pending) item3;
                        if (pending3.getAction().getSlot() == index3) {
                            list3.add(item3);
                        }
                    }
                    Set set = CollectionsKt.toSet((List) list3);
                    this.pendingClicks.removeAll(set);
                }
            }
            this.serverBoard = TerminalBoard.copyWithDefaults(terminalBoard, null, list, 1, null);
            return true;
        } else {
            return false;
        }
    }

    public final void queuePendingClick(TerminalAction terminalAction, TerminalCell terminalCell, long longVal) {
        int count = this.serverBoard.getCells().size();
        int slot = terminalAction.getSlot();
        if (!(0 <= slot) || (slot >= count)) {
            String str = "Failed requirement.";
            throw new IllegalArgumentException(str.toString());
        } else {
            if (this.terminalType == FloorSevenTerminalType.STARTS_WITH && terminalCell.isSpecialGlint()) {
                this.startsWithSnapshots.putIfAbsent(terminalAction.getSlot(), this.serverBoard.getCells().get(terminalAction.getSlot()));
            }
            this.pendingClicks.add(new TerminalStateTracker.Pending(terminalAction, terminalCell, longVal));
            this.recordClickSent(terminalAction, longVal);
        }
    }

    public TerminalStateTracker(long openedAtMs2, int containerId2, TerminalBoard serverBoard2, long initialDelayMs2, long clickDelayMs2) {
        this.openedAtMs = openedAtMs2;
        this.containerId = containerId2;
        this.initialDelayMs = initialDelayMs2;
        this.clickDelayMs = clickDelayMs2;
        this.serverBoard = serverBoard2;
        FloorSevenTerminalType terminalType2 = serverBoard2.getTerminalType();
        if (terminalType2 == null) {
            String str = "Required value was null.";
            throw new IllegalArgumentException(str.toString());
        } else {
            this.terminalType = terminalType2;
            this.pendingClicks = new ArrayList();
            this.startsWithSnapshots = new LinkedHashMap();
            this.confirmedStartsWithSlots = new LinkedHashMap();
        }
    }

    public final long getOpenedAtMs() {
        return this.openedAtMs;
    }

    public final List getPendingClicksSnapshot() {
        return CollectionsKt.toList(this.pendingClicks);
    }

    public final FloorSevenTerminalType getTerminalType() {
        return this.terminalType;
    }

    public final long getInitialDelayMs() {
        return this.initialDelayMs;
    }

    public final Long getFirstClickAtMs() {
        return this.firstClickAtMs;
    }

    public final boolean expireStalePending(long longVal, long longVal2) {
        Iterable pendingClicks2 = this.pendingClicks;
        boolean flag;
        if (pendingClicks2 instanceof Collection && ((Collection) pendingClicks2).isEmpty()) {
            flag = true;
        } else {
            label42: {
                for (Object item : pendingClicks2) {
                    TerminalStateTracker.Pending pending = (TerminalStateTracker.Pending) item;
                    if (longVal - pending.getSentAt() >= longVal2) {
                        flag = false;
                        break label42;
                    }
                }
                flag = true;
            }
        }
        if (flag) {
            return false;
        } else {
            this.pendingClicks.clear();
            return true;
        }
    }

    

    public static final class Pending {

        public final TerminalAction action;

        public final TerminalCell expected;

        public final long sentAt;

        public Pending(TerminalAction action2, TerminalCell expected2, long sentAt2) {
            this.action = action2;
            this.expected = expected2;
            this.sentAt = sentAt2;
        }

        public final TerminalAction getAction() {
            return this.action;
        }

        public final TerminalCell getExpected() {
            return this.expected;
        }

        public final long getSentAt() {
            return this.sentAt;
        }

        @Override
        public String toString() {
            long sentAt2 = this.sentAt;
            TerminalCell expected2 = this.expected;
            TerminalAction action2 = this.action;
            return "Pending(action=" + action2 + ", expected=" + expected2 + ", sentAt=" + sentAt2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.action.hashCode();
            idx = idx * 31 + this.expected.hashCode();
            return idx * 31 + Long.hashCode(this.sentAt);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof TerminalStateTracker.Pending)) {
                return false;
            } else {
                TerminalStateTracker.Pending pending = (TerminalStateTracker.Pending) other;
                if (!Objects.equals(this.action, pending.action)) {
                    return false;
                } else {
                    return (Objects.equals(this.expected, pending.expected)) && (this.sentAt == pending.sentAt);
                }
            }
        }
    }
}
