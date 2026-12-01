package zip.nebula.client.util.inventory;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.LinkedList;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.random.Random;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class HotbarSwapManager {

    public static final HotbarSwapManager INSTANCE = new HotbarSwapManager();

    public static final LinkedList taskQueue = new LinkedList();

    public static HotbarSwapManager.SwapRequest nestedState;

    public static HotbarSwapManager.Mode primaryNestedState = HotbarSwapManager.Mode.Swapping;

    public static int count;

    public final int getCount() {
        Object obj = null;
        HotbarSwapManager.SwapRequest swapRequest = (HotbarSwapManager.SwapRequest) taskQueue.peekLast();
        int idx;
        if (swapRequest != null) {
            idx = swapRequest.getSlot();
        } else if (nestedState != null) {
            idx = nestedState.getSlot();
        } else {
            label24: {
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    Inventory inventory = player.getInventory();
                    if (inventory != null) {
                        obj = inventory.getSelectedSlot();
                        break label24;
                    }
                }
                obj = null;
            }
            idx = obj != null ? ((Number)(obj)).intValue() : 0;
        }
        return idx;
    }

    // $VF: Could not create synchronized statement, marking monitor enters and exits
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    private void processTarget() {
        LinkedList linkedList = taskQueue;
        // $VF: monitorenter
        synchronized (linkedList) {
        }
        try {
            if (MinecraftAccessor.getPlayer() == null) {
                if (!taskQueue.isEmpty()) {
                    taskQueue.clear();
                }
                count = 0;
                primaryNestedState = HotbarSwapManager.Mode.Swapping;
                nestedState = null;
            } else {
                int idx = count;
                count = idx + -1;
                if (idx <= 0) {
                    if (nestedState == null) {
                        HotbarSwapManager.SwapRequest swapRequest = (HotbarSwapManager.SwapRequest) taskQueue.pollFirst();
                        if (swapRequest == null) {
                            return;
                        }
                        nestedState = swapRequest;
                        primaryNestedState = HotbarSwapManager.Mode.Swapping;
                    }
                    switch(primaryNestedState) {
                        case Swapping:
                            if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == nestedState.getSlot()) {
                                Function0 callback = nestedState.getCallback();
                                if (callback != null) {
                                    callback.invoke();
                                }
                                nestedState = null;
                                return;
                            }
                            MinecraftAccessor.getPlayer().getInventory().setSelectedSlot(nestedState.getSlot());
                            if (nestedState.getCallback() != null) {
                                primaryNestedState = HotbarSwapManager.Mode.Callback;
                            } else {
                                nestedState = null;
                            }
                            INSTANCE.processTargetPrimary();
                            break;
                        case Callback:
                            nestedState.getCallback().invoke();
                            nestedState = null;
                            INSTANCE.processTargetPrimary();
                            break;
                        default:
                            throw new NoWhenBranchMatchedException();
                    }
                }
            }
        } finally {
            // $VF: monitorexit
        }
    }

    public static void invokeWithDefaults(HotbarSwapManager hotbarSwapManager, int idx, boolean flag, Function0 action, int index, Object obj) {
        if ((index & 2) != 0) {
            flag = false;
        }
        if ((index & 4) != 0) {
            action = null;
        }
        hotbarSwapManager.processCount(idx, flag, action);
    }

    public final boolean isState() {
        return nestedState != null || !taskQueue.isEmpty();
    }

    public final boolean hasState() {
        return nestedState != null;
    }

    @Subscribe(priority = Integer.MIN_VALUE)
    public final void onPre(MinecraftTickEvent.Pre pre) {
        if (MinecraftAccessor.getInstance().gui.screen() == null || MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen || this.isStatePrimary()) {
            this.processTarget();
        }
    }

    // $VF: Extended synchronized range to monitorexit
    private boolean isStatePrimary() {
        LinkedList linkedList = taskQueue;
        synchronized (linkedList) {
            if (!(nestedState != null) || (!nestedState.isAllowInGui())) {
                if (nestedState == null) {
                    HotbarSwapManager.SwapRequest swapRequest = (HotbarSwapManager.SwapRequest) taskQueue.peekFirst();
                    if ((swapRequest != null) && (swapRequest.isAllowInGui())) {
                        return true;
                    }
                }
                return false;
            } else {
                return true;
            }
        }
    }

    // $VF: Extended synchronized range to monitorexit
    public final void processTargetPrimary() {
        LinkedList linkedList = taskQueue;
        synchronized (linkedList) {
            count = 2 + Random.Default.nextInt(0, 1);
        }
    }

    // $VF: Could not create synchronized statement, marking monitor enters and exits
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public final void processCount(int idx, boolean flag, Function0 action) {
        LinkedList linkedList = taskQueue;
        // $VF: monitorenter
        synchronized (linkedList) {
        }
        try {
            if ((0 <= idx) && (idx < 9)) {
                HotbarSwapManager.SwapRequest swapRequest = (HotbarSwapManager.SwapRequest) taskQueue.peekLast();
                if (((swapRequest != null) && (swapRequest.getSlot() == idx)) && swapRequest.isAllowInGui() == flag) {
                    if (action == null) {
                        return;
                    }
                    if (swapRequest.getCallback() == null) {
                        taskQueue.removeLast();
                    }
                }
                taskQueue.add(new HotbarSwapManager.SwapRequest(idx, action, flag));
            }
        } finally {
            // $VF: monitorexit
        }
    }

    public static final class SwapRequest {

        public final int slot;

        public final Function0 callback;

        public final boolean allowInGui;

        public SwapRequest(int slot2, Function0 callback2, boolean allowInGui2) {
            this.slot = slot2;
            this.callback = callback2;
            this.allowInGui = allowInGui2;
        }

        public final int getSlot() {
            return this.slot;
        }

        public final Function0 getCallback() {
            return this.callback;
        }

        public final boolean isAllowInGui() {
            return this.allowInGui;
        }

        @Override
        public String toString() {
            boolean allowInGui2 = this.allowInGui;
            Function0 callback2 = this.callback;
            int slot2 = this.slot;
            return "SwapRequest(slot=" + slot2 + ", callback=" + callback2 + ", allowInGui=" + allowInGui2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = Integer.hashCode(this.slot);
            idx = idx * 31 + (this.callback == null ? 0 : this.callback.hashCode());
            return idx * 31 + Boolean.hashCode(this.allowInGui);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof HotbarSwapManager.SwapRequest)) {
                return false;
            } else {
                HotbarSwapManager.SwapRequest swapRequest = (HotbarSwapManager.SwapRequest) other;
                if (this.slot != swapRequest.slot) {
                    return false;
                } else {
                    return (Objects.equals(this.callback, swapRequest.callback)) && (this.allowInGui == swapRequest.allowInGui);
                }
            }
        }
    }

    public static enum Mode {

        Swapping, Callback;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    
}
