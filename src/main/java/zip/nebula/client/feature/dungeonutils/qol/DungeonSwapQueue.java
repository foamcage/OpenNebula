package zip.nebula.client.feature.dungeonutils.qol;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.LinkedList;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.mixins.world.MixinMultiPlayerGameMode;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class DungeonSwapQueue {

    public static final DungeonSwapQueue INSTANCE = new DungeonSwapQueue();

    public static final LinkedList pendingQueue = new LinkedList();

    public static DungeonSwapQueue.SwapRequest entry;

    public static boolean active;

    public static boolean secondaryActive;

    public static boolean altActive;

    @Subscribe(priority = 2147483646)
    public final void onPre(MinecraftTickEvent.Pre pre) {
        secondaryActive = active;
        altActive = false;
    }

    public static void invokeWithDefaults(DungeonSwapQueue dungeonSwapQueue, int idx, Function0 action, int index, Object obj) {
        if ((index & 2) != 0) {
            action = null;
        }
        dungeonSwapQueue.updatePendingQueue(idx, action);
    }

    public final boolean isEntry() {
        return entry != null || !pendingQueue.isEmpty();
    }

    // $VF: Could not create synchronized statement, marking monitor enters and exits
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    private void updatePendingQueue() {
        LinkedList linkedList = pendingQueue;
        // $VF: monitorenter
        synchronized (linkedList) {
        }
        try {
            if (MinecraftAccessor.getPlayer() == null) {
                if (!pendingQueue.isEmpty()) {
                    pendingQueue.clear();
                }
                entry = null;
            } else if (active) {
                active = false;
            } else if (!altActive && !HotbarSwapManager.INSTANCE.hasState()) {
                if (entry == null) {
                    DungeonSwapQueue.SwapRequest swapRequest = (DungeonSwapQueue.SwapRequest) pendingQueue.pollFirst();
                    if (swapRequest == null) {
                        return;
                    }
                    entry = swapRequest;
                }
                HotbarSwapManager.INSTANCE.processTargetPrimary();
                if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == entry.getSlot()) {
                    Function0 callback = entry.getCallback();
                    if (callback != null) {
                        callback.invoke();
                    }
                    entry = null;
                } else {
                    MinecraftAccessor.getPlayer().getInventory().setSelectedSlot(entry.getSlot());
                    altActive = true;
                    Function0 callback2 = entry.getCallback();
                    if (callback2 != null) {
                        callback2.invoke();
                    }
                    entry = null;
                }
            }
        } finally {
            // $VF: monitorexit
        }
    }

    // $VF: Could not create synchronized statement, marking monitor enters and exits
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public final void updatePendingQueue(int idx, Function0 action) {
        LinkedList linkedList = pendingQueue;
        // $VF: monitorenter
        synchronized (linkedList) {
        }
        try {
            if ((0 <= idx) && (idx < 9)) {
                DungeonSwapQueue.SwapRequest swapRequest = (DungeonSwapQueue.SwapRequest) pendingQueue.peekLast();
                if ((swapRequest != null) && (swapRequest.getSlot() == idx)) {
                    if (action == null) {
                        return;
                    }
                    if (swapRequest.getCallback() == null) {
                        pendingQueue.removeLast();
                    }
                }
                pendingQueue.add(new DungeonSwapQueue.SwapRequest(idx, action));
            }
        } finally {
            // $VF: monitorexit
        }
    }

    @Subscribe(priority = -2147483638)
    public final void onPreAlt(MinecraftTickEvent.Pre pre) {
        if (MinecraftAccessor.getInstance().gui.screen() == null || MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen) {
            this.updatePendingQueue();
        }
    }

    public final int getPendingQueue() {
        Object obj = null;
        DungeonSwapQueue.SwapRequest swapRequest = (DungeonSwapQueue.SwapRequest) pendingQueue.peekLast();
        int idx;
        if (swapRequest != null) {
            idx = swapRequest.getSlot();
        } else if (entry != null) {
            idx = entry.getSlot();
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
    public final boolean shouldPendingQueue(int idx) {
        LinkedList linkedList = pendingQueue;
        // $VF: monitorenter
        synchronized (linkedList) {
        }
        boolean flag;
        try {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return false;
            }
            LocalPlayer player2 = player;
            if ((!(0 <= idx) || (idx >= 9)) || MinecraftAccessor.getInstance().gameMode == null) {
                return false;
            }
            if (MinecraftAccessor.getInstance().gui.screen() == null || MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen) {
                if (!active && !secondaryActive && !altActive && !INSTANCE.isEntry() && !HotbarSwapManager.INSTANCE.isState()) {
                    player2.getInventory().setSelectedSlot(idx);
                    ((MixinMultiPlayerGameMode) MinecraftAccessor.getInstance().gameMode).invokeEnsureHasSentCarriedItem();
                    HotbarSwapManager.INSTANCE.processTargetPrimary();
                    altActive = true;
                    return true;
                }
                return false;
            }
            flag = false;
        } finally {
            // $VF: monitorexit
        }
        return flag;
    }

    public static final class SwapRequest {

        public final int slot;

        public final Function0 callback;

        public SwapRequest(int slot2, Function0 callback2) {
            this.slot = slot2;
            this.callback = callback2;
        }

        public final int getSlot() {
            return this.slot;
        }

        public final Function0 getCallback() {
            return this.callback;
        }

        @Override
        public String toString() {
            return "SwapRequest(slot=" + this.slot + ", callback=" + this.callback + ")";
        }

        @Override
        public int hashCode() {
            int idx = Integer.hashCode(this.slot);
            return idx * 31 + (this.callback == null ? 0 : this.callback.hashCode());
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof DungeonSwapQueue.SwapRequest)) {
                return false;
            } else {
                DungeonSwapQueue.SwapRequest swapRequest = (DungeonSwapQueue.SwapRequest) other;
                return !(this.slot != swapRequest.slot) && (Objects.equals(this.callback, swapRequest.callback));
            }
        }
    }
}
