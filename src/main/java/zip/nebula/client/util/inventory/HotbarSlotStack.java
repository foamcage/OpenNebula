package zip.nebula.client.util.inventory;

import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class HotbarSlotStack {

    public static final HotbarSlotStack INSTANCE = new HotbarSlotStack();

    public static boolean ENABLED;

    public static final LinkedList taskQueue = new LinkedList();

    public static final LinkedList primaryTaskQueue = new LinkedList();

    public final boolean isText(String str) {
        Iterable iterable = taskQueue;
        boolean matched;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            matched = false;
        } else {
            Iterator it = iterable.iterator();
            matched = false;
            while (it.hasNext()) {
                Object obj = it.next();
                HotbarSlotStack.SlotSwap slotSwap = (HotbarSlotStack.SlotSwap) obj;
                if (Objects.equals(slotSwap.getOwner(), str)) {
                    matched = true;
                    break;
                }
            }
        }
        if (!matched) {
            iterable = primaryTaskQueue;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                matched = false;
            } else {
                Iterator it2 = iterable.iterator();
                matched = false;
                while (it2.hasNext()) {
                    Object item = it2.next();
                    Pair pair = (Pair) item;
                    if (Objects.equals(((HotbarSlotStack.SlotSwap) pair.getFirst()).getOwner(), str)) {
                        matched = true;
                        break;
                    }
                }
            }
            if (!matched) {
                return false;
            }
        }
        return true;
    }

    public final boolean isState() {
        if (primaryTaskQueue.isEmpty() && !HotbarSwapManager.INSTANCE.isState()) {
            boolean flag;
            label39: {
                HotbarSlotStack.SlotSwap slotSwap = (HotbarSlotStack.SlotSwap) taskQueue.peekLast();
                if (slotSwap != null) {
                    label36: {
                        LocalPlayer player = MinecraftAccessor.getPlayer();
                        if (player != null) {
                            Inventory inventory = player.getInventory();
                            if (inventory != null) {
                                flag = slotSwap.getSlot() == inventory.getSelectedSlot();
                                break label36;
                            }
                        }
                        flag = false;
                    }
                    if (!flag) {
                        flag = false;
                        break label39;
                    }
                }
                flag = true;
            }
            if (flag) {
                return true;
            }
        }
        return false;
    }

    public final void setENABLED(boolean flag) {
        ENABLED = flag;
    }

    public final void processCount(int idx, String str, Function0 action) {
        if ((0 <= idx) && (idx < 9)) {
            HotbarSlotStack.SlotSwap slotSwap2 = new HotbarSlotStack.SlotSwap(idx, str);
            if (Objects.equals(taskQueue.peekLast(), slotSwap2)) {
                if (action != null) {
                    action.invoke();
                }
            } else {
                Iterable iterable = primaryTaskQueue;
                boolean flag;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    flag = false;
                } else {
                    Iterator it = iterable.iterator();
                    flag = false;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        Pair pair2 = (Pair) obj;
                        if (Objects.equals(pair2.getFirst(), slotSwap2)) {
                            flag = true;
                            break;
                        }
                    }
                }
                if (!flag) {
                    boolean matched = taskQueue.removeIf(((java.util.function.Predicate) arg -> HotbarSlotStack.isTransformCallbackSecondary(((kotlin.jvm.functions.Function1) slotSwap -> HotbarSlotStack.isTextPrimaryAlt(str, (HotbarSlotStack.SlotSwap) slotSwap)), arg))) || primaryTaskQueue.removeIf(((java.util.function.Predicate) arg -> HotbarSlotStack.isTransformCallbackFallback(((kotlin.jvm.functions.Function1) pair -> HotbarSlotStack.isTextAlt(str, (kotlin.Pair) pair)), arg)));
                    primaryTaskQueue.addLast(TuplesKt.to(slotSwap2, action));
                    LinkedList linkedList = primaryTaskQueue;
                    LinkedList linkedList2 = taskQueue;
                    NebulaChatLogger.logText("Pushed slot " + idx + " for " + str + ", removed old " + matched + ", slot stack: " + linkedList2 + ", swap queue: " + linkedList);
                }
            }
        }
    }

    public static final boolean isTransformCallback(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public final void processCount(int idx, String str) {
        HotbarSlotStack.SlotSwap slotSwap = new HotbarSlotStack.SlotSwap(idx, str);
        taskQueue.removeLastOccurrence(slotSwap);
        final kotlin.jvm.functions.Function1 captured1 = pair -> HotbarSlotStack.isState(slotSwap, (kotlin.Pair) pair);
        primaryTaskQueue.removeIf(((java.util.function.Predicate) arg -> HotbarSlotStack.isTransformCallback(captured1, arg)));
        LinkedList linkedList = primaryTaskQueue;
        LinkedList linkedList2 = taskQueue;
        NebulaChatLogger.logText("Popped slot " + idx + " for " + str + ", slot stack: " + linkedList2 + ", swap queue: " + linkedList);
    }

    public static final boolean isTransformCallbackPrimary(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public final void resetState() {
        primaryTaskQueue.clear();
        taskQueue.clear();
        ENABLED = false;
    }

    public final boolean isTextPrimary(String str) {
        Object obj = null;
        HotbarSlotStack.SlotSwap slotSwap = (HotbarSlotStack.SlotSwap) taskQueue.peekLast();
        if (!Objects.equals(slotSwap != null ? slotSwap.getOwner() : null, str)) {
            label28: {
                Pair pair = (Pair) primaryTaskQueue.peekLast();
                if (pair != null) {
                    slotSwap = (HotbarSlotStack.SlotSwap) pair.getFirst();
                    if (slotSwap != null) {
                        obj = slotSwap.getOwner();
                        break label28;
                    }
                }
                obj = null;
            }
            if (!Objects.equals(obj, str)) {
                return false;
            }
        }
        return true;
    }

    public final boolean isCount(int idx) {
        boolean flag = false;
        HotbarSlotStack.SlotSwap slotSwap = (HotbarSlotStack.SlotSwap) taskQueue.peekLast();
        if (!(slotSwap != null) || (slotSwap.getSlot() != idx)) {
            label36: {
                Pair pair = (Pair) primaryTaskQueue.peekLast();
                if (pair != null) {
                    slotSwap = (HotbarSlotStack.SlotSwap) pair.getFirst();
                    if (slotSwap != null) {
                        flag = slotSwap.getSlot() == idx;
                        break label36;
                    }
                }
                flag = false;
            }
            if (!flag) {
                return false;
            }
        }
        return true;
    }

    public static final boolean isText(String str, HotbarSlotStack.SlotSwap slotSwap) {
        return slotSwap.getOwner().startsWith(str);
    }

    public static final boolean isTransformCallbackSecondary(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public final void applyText(String str) {
        final kotlin.jvm.functions.Function1 captured2 = slotSwap -> HotbarSlotStack.isText(str, (HotbarSlotStack.SlotSwap) slotSwap);
        taskQueue.removeIf(((java.util.function.Predicate) arg -> HotbarSlotStack.isTransformCallbackPrimary(captured2, arg)));
        final kotlin.jvm.functions.Function1 captured3 = pair -> HotbarSlotStack.isTextPrimary(str, (kotlin.Pair) pair);
        primaryTaskQueue.removeIf(((java.util.function.Predicate) arg -> HotbarSlotStack.isTransformCallbackAlternate(captured3, arg)));
        LinkedList linkedList = primaryTaskQueue;
        LinkedList linkedList2 = taskQueue;
        NebulaChatLogger.logText("Popped any slot for " + str + ", slot stack: " + linkedList2 + ", swap queue: " + linkedList);
    }

    public static final boolean isTransformCallbackAlternate(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public final boolean isCount(int idx, String str) {
        HotbarSlotStack.SlotSwap slotSwap = (HotbarSlotStack.SlotSwap) taskQueue.peekLast();
        if (slotSwap == null || slotSwap.getSlot() != idx || !Objects.equals(slotSwap.getOwner(), str)) {
            Pair pair = (Pair) primaryTaskQueue.peekLast();
            if (pair == null || ((HotbarSlotStack.SlotSwap) pair.getFirst()).getSlot() != idx || !Objects.equals(((HotbarSlotStack.SlotSwap) pair.getFirst()).getOwner(), str)) {
                return false;
            }
        }
        return true;
    }

    public static final boolean isTextAlt(String str, Pair pair) {
        return Objects.equals(((HotbarSlotStack.SlotSwap) pair.getFirst()).getOwner(), str);
    }

    @Subscribe
    public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
        this.resetState();
    }

    public static final boolean isState(HotbarSlotStack.SlotSwap slotSwap, Pair pair) {
        return Objects.equals(pair.getFirst(), slotSwap);
    }

    public static final boolean isTextPrimary(String str, Pair pair) {
        return (((HotbarSlotStack.SlotSwap) pair.getFirst()).getOwner()).startsWith(str);
    }

    public final boolean isENABLED() {
        return ENABLED;
    }

    public final LinkedList getPrimaryTaskQueue() {
        return primaryTaskQueue;
    }

    public static final boolean isTextPrimaryAlt(String str, HotbarSlotStack.SlotSwap slotSwap) {
        return Objects.equals(slotSwap.getOwner(), str);
    }

    public static final boolean isTransformCallbackFallback(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public final LinkedList getTaskQueue() {
        return taskQueue;
    }

    public static void invokeWithDefaults(HotbarSlotStack hotbarSlotStack, int idx, String str, Function0 action, int index, Object obj) {
        if ((index & 4) != 0) {
            action = null;
        }
        hotbarSlotStack.processCount(idx, str, action);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!ENABLED && !HotbarSwapManager.INSTANCE.isState()) {
            Pair pair = (Pair) primaryTaskQueue.pollFirst();
            if (pair != null) {
                taskQueue.addLast(pair.getFirst());
                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, ((HotbarSlotStack.SlotSwap) pair.getFirst()).getSlot(), false, (Function0) pair.getSecond(), 2, null);
            } else {
                HotbarSlotStack.SlotSwap slotSwap = (HotbarSlotStack.SlotSwap) taskQueue.peekLast();
                if (slotSwap != null) {
                    HotbarSlotStack.SlotSwap slotSwap2 = slotSwap;
                    if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != slotSwap2.getSlot()) {
                        HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, slotSwap2.getSlot(), false, null, 6, null);
                    }
                }
            }
        }
    }

    public static final class SlotSwap {

        public int slot;

        public final String owner;


        public SlotSwap(int slot2, String owner2) {
            this.slot = slot2;
            this.owner = owner2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof HotbarSlotStack.SlotSwap)) {
                return false;
            } else {
                HotbarSlotStack.SlotSwap slotSwap = (HotbarSlotStack.SlotSwap) other;
                return !(this.slot != slotSwap.slot) && (Objects.equals(this.owner, slotSwap.owner));
            }
        }

        @Override
        public String toString() {
            return "SlotSwap(slot=" + this.slot + ", owner=" + this.owner + ")";
        }

        @Override
        public int hashCode() {
            int idx = Integer.hashCode(this.slot);
            return idx * 31 + this.owner.hashCode();
        }

        public final String getOwner() {
            return this.owner;
        }

        public final int getSlot() {
            return this.slot;
        }
    }
}
