package zip.nebula.client.feature.dojo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.core.BackpackSlotResolver;
import zip.nebula.client.feature.combat.core.StashedItem;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionMenuTask;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionProgressStore;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.wardrobe.StashedKit;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class DojoBackpackStashStep extends CrimsonFactionMenuTask {
    public final Integer count;
    public int counter;
    public final HashMap cacheMap;
    public int activeCounter;
    public StashedItem stashedItem;
    public final HashMap activeCacheMap;

    public DojoBackpackStashStep(Integer count2) {
        super("/bp " + (count2 != null ? count2 : 1));
        this.count = count2;
        this.counter = this.count != null ? this.count : 1;
        this.cacheMap = new HashMap();
        this.activeCounter = -1;
        this.activeCacheMap = new HashMap();
    }

    @Override
    public boolean hasPendingFollowUp() {
        return this.activeCounter >= 0;
    }

    @Override
    public TaskStepResult consumePendingFollowUp() {
        this.activeCounter = -1;
        this.stashedItem = null;
        return null;
    }

    @Override
    public TaskStepResult onMenuOpenFailed() {
        return this.resolveStepResult();
    }

    @Override
    public TaskStepResult processMenuContents(String str, List list) {
        if (!str.endsWith("(Slot #" + this.counter + ")")) {
            return this.resolveStepResult();
        }
        Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
        if (this.stashedItem != null) {
            StashedItem pending = this.stashedItem;
            this.stashedItem = null;
            ItemStack slotStack = (ItemStack) CollectionsKt.getOrNull(list, pending.getBackpackSlot());
            if (slotStack == null || slotStack.isEmpty()) {
                return this.resolveStepResultAlt(pending);
            }
        }
        if (this.activeCounter >= 0) {
            return this.resolveStepResult(list);
        }
        List<Integer> stashableSlots = this.collectStashableSlots(inventory);
        if (stashableSlots.isEmpty()) {
            return this.finishStashing();
        }
        return this.stashNextItem(inventory, list, stashableSlots);
    }

    private List<Integer> collectStashableSlots(Inventory inventory) {
        List<Integer> slots = new ArrayList<>();
        for (int idx = 0; idx <= 35; idx++) {
            if (idx != 8 && !this.activeCacheMap.containsKey(idx) && !inventory.getItem(idx).isEmpty()) {
                slots.add(idx);
            }
        }
        return slots;
    }

    private TaskStepResult finishStashing() {
        if (!this.activeCacheMap.isEmpty()) {
            String refused = KotlinStdlib.joinToString(this.activeCacheMap.values(), null, null, null, 0, null, null, 63);
            return new TaskStepResult.Failed("Backpacks won't take " + refused + ", take it out before the Dojo");
        }
        NebulaChatLogger.logText("Faction Dojo Kit", "Everything is in backpack " + this.counter);
        return this.finishMenuTask();
    }

    private TaskStepResult stashNextItem(Inventory inventory, List list, List<Integer> pendingSlots) {
        int freeSlots = countEmptyMenuSlots(list);
        this.getActionLogger().log(
            "Backpack " + this.counter + " has " + freeSlots + " free slots for the "
                + pendingSlots.size() + " items left, refused " + this.activeCacheMap
        );
        if (freeSlots < pendingSlots.size()) {
            return this.handleInsufficientSpace();
        }
        this.activeCounter = pendingSlots.get(0);
        Object merged = this.cacheMap.merge(
            this.activeCounter,
            1,
            (arg, obj) -> dispatchComposeContent(
                (objVal, obj2) -> KotlinReflectBridge.unboxInt(objVal) + KotlinReflectBridge.unboxInt(obj2),
                arg,
                obj
            )
        );
        if (KotlinReflectBridge.unboxInt(merged) > 2) {
            String itemName = NebulaRuntime.parseTextSecondary(inventory.getItem(this.activeCounter).getHoverName().getString());
            this.activeCacheMap.put(this.activeCounter, itemName);
            this.activeCounter = -1;
            return TaskStepResult.Running.INSTANCE;
        }
        Integer menuSlot = BackpackSlotResolver.resolveSlotResolverNow(this.activeCounter);
        if (menuSlot == null) {
            return new TaskStepResult.Failed("No menu slot for inventory slot " + this.activeCounter);
        }
        CrimsonFactionMenuTask.processCrimsonFactionMenuTask(this, menuSlot, false, 2, null);
        return TaskStepResult.Running.INSTANCE;
    }

    private TaskStepResult handleInsufficientSpace() {
        if (this.count != null) {
            return new TaskStepResult.Failed("Backpack " + this.count + " holds part of the kit and has no room for the rest");
        }
        StashedKit statePrimary = CrimsonFactionProgressStore.INSTANCE.getStatePrimary();
        Collection collection = statePrimary != null ? statePrimary.getItems() : null;
        if (collection == null || collection.isEmpty()) {
            return this.resolveStepResult();
        }
        return new TaskStepResult.Failed("Backpack " + this.counter + " filled up");
    }

    private static int countEmptyMenuSlots(List list) {
        int emptyCount = 0;
        for (int idx = 9; idx < list.size(); idx++) {
            if (((ItemStack) list.get(idx)).isEmpty()) {
                emptyCount++;
            }
        }
        return emptyCount;
    }

    private static int findFirstEmptyMenuSlot(List list) {
        for (int idx = 9; idx < list.size(); idx++) {
            if (((ItemStack) list.get(idx)).isEmpty()) {
                return idx;
            }
        }
        return -1;
    }

    private TaskStepResult resolveStepResult(List list) {
        ItemStack carried = MinecraftAccessor.getPlayer().containerMenu.getCarried();
        int sourceSlot = this.activeCounter;
        this.activeCounter = -1;
        if (carried.isEmpty()) {
            return TaskStepResult.Running.INSTANCE;
        }
        int targetSlot = findFirstEmptyMenuSlot(list);
        if (targetSlot < 0) {
            return new TaskStepResult.Failed("Backpack " + this.counter + " filled up");
        }
        String parsedName = NebulaRuntime.parseTextSecondary(carried.getHoverName().getString());
        StashedItem stashedItem2 = new StashedItem(sourceSlot, targetSlot, parsedName);
        CrimsonFactionProgressStore.INSTANCE.applyTransformCallback(
            (Function1) stashedKit -> resolveBackpackState(this, stashedItem2, (StashedKit) stashedKit)
        );
        this.stashedItem = stashedItem2;
        CrimsonFactionMenuTask.processCrimsonFactionMenuTask(this, targetSlot, false, 2, null);
        return TaskStepResult.Running.INSTANCE;
    }

    private TaskStepResult resolveStepResultAlt(StashedItem stashedItem2) {
        CrimsonFactionProgressStore.INSTANCE.applyTransformCallback(
            (Function1) stashedKit -> resolveBackpackState(stashedItem2, (StashedKit) stashedKit)
        );
        this.activeCacheMap.put(stashedItem2.getSlot(), stashedItem2.getName());
        NebulaChatLogger.logText("Faction Dojo Kit", "Backpack " + this.counter + " wouldn't take the " + stashedItem2.getName());
        if (!MinecraftAccessor.getPlayer().containerMenu.getCarried().isEmpty()) {
            Integer menuSlot = BackpackSlotResolver.resolveSlotResolverNow(stashedItem2.getSlot());
            if (menuSlot == null) {
                return new TaskStepResult.Failed("The " + stashedItem2.getName() + " is stuck on the cursor");
            }
            CrimsonFactionMenuTask.processCrimsonFactionMenuTask(this, menuSlot, false, 2, null);
        }
        return TaskStepResult.Running.INSTANCE;
    }

    private TaskStepResult resolveStepResult() {
        String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        NebulaChatLogger.logText(
            "Faction Dojo Kit",
            "Backpack " + this.counter + " won't do, the menu up is '" + textAlt + "', resumed " + this.count
        );
        if (this.count != null) {
            return new TaskStepResult.Failed("Backpack " + this.count + " holds part of the kit and didn't open");
        }
        this.counter++;
        if (this.counter > 18) {
            return new TaskStepResult.Failed("No backpack has an empty slot for each item");
        }
        this.openMenuByName("/bp " + this.counter);
        return TaskStepResult.Running.INSTANCE;
    }

    public static final Integer dispatchComposeContent(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final StashedKit resolveBackpackState(
        DojoBackpackStashStep dojoBackpackStashStep,
        StashedItem stashedItem2,
        StashedKit stashedKit
    ) {
        return StashedKit.copyWithDefaults(
            stashedKit,
            null,
            null,
            null,
            null,
            dojoBackpackStashStep.counter,
            CollectionsKt.plus(stashedKit.getItems(), stashedItem2),
            15,
            null
        );
    }

    public static final StashedKit resolveBackpackState(StashedItem stashedItem2, StashedKit stashedKit) {
        return StashedKit.copyWithDefaults(
            stashedKit,
            null,
            null,
            null,
            null,
            null,
            CollectionsKt.minus(stashedKit.getItems(), stashedItem2),
            31,
            null
        );
    }
}
