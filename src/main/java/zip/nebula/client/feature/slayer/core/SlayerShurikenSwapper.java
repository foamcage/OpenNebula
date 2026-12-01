package zip.nebula.client.feature.slayer.core;

import java.util.Iterator;
import kotlin.Unit;
import kotlin.ranges.IntRange;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.player.Inventory;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.combat.core.ShurikenThrowTask;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class SlayerShurikenSwapper extends SlayerConsumableRestocker {

    public static final SlayerShurikenSwapper INSTANCE = new SlayerShurikenSwapper();

    public static Integer index;

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (MinecraftAccessor.getPlayer() != null && !this.isRunning()) {
            Integer shurikenThrow = ShurikenThrowTask.INSTANCE.getShurikenThrow();
            if (shurikenThrow != null) {
                int idx = shurikenThrow.intValue();
                index = idx;
            }
        }
    }

    public static final Unit onEnabled(boolean flag) {
        if (!INSTANCE.isRunning()) {
            return Unit.INSTANCE;
        } else {
            if (flag) {
                INSTANCE.finishRestockAndResume();
            } else {
                INSTANCE.scheduleRetryWithReason("Couldn't move the shurikens to the hotbar");
            }
            return Unit.INSTANCE;
        }
    }

    public SlayerShurikenSwapper() {
        super("Shuriken", "FAKE_SHURIKEN", "Extremely Real Shuriken", "shurikens", "shurikens", MacroInterruptType.SHURIKEN);
    }

    public final boolean canHandleEnabled(boolean flag) {
        return this.canAttemptRestock() && ShurikenThrowTask.INSTANCE.getShurikenThrow() == null && (flag || this.countInventoryStock() > 0);
    }

    @Override
    public void onRestockMenuReady() {
        Object obj = null;
        if (this.countInventoryStock() == 0) {
            this.scheduleRetryWithReason("No shurikens in the inventory after buying them");
        } else {
            Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
            int idx;
            if (index != null) {
                idx = index;
            } else {
                Integer shurikenThrow = ShurikenThrowTask.INSTANCE.getShurikenThrow();
                if (shurikenThrow != null) {
                    idx = shurikenThrow;
                } else {
                    Iterable intRange = new IntRange(0, 7);
                    Iterator it = intRange.iterator();
                    obj = null;
                    while (it.hasNext()) {
                        Object item = it.next();
                        int index2 = ((Number) item).intValue();
                        if (inventory.getItem(index2).isEmpty()) {
                            obj = item;
                            break;
                        }
                    }
                    shurikenThrow = (Integer) obj;
                    if ((Integer) obj == null) {
                        this.disableRestockWithReason("No free hotbar slot for the shurikens");
                        return;
                    }
                    idx = shurikenThrow;
                }
            }
            int index3 = idx;
            String[] strs = new String[] { "FAKE_SHURIKEN" };
            InventoryTaskManager.invokeWithDefaults(InventoryTaskManager.INSTANCE, new InventoryTaskManager.Contract.ById(strs), index3, 0, false, ((kotlin.jvm.functions.Function1) boolVal -> SlayerShurikenSwapper.onEnabled(((java.lang.Boolean) boolVal).booleanValue())), 12, null);
        }
    }

    @Override
    public void executeRestockFlow() {
        if (this.countInventoryStock() == 0) {
            this.openBazaarPurchase();
        } else {
            NebulaChatLogger.logText(this.getLogTag(), "No shurikens in the hotbar, moving them from the inventory");
            this.onRestockMenuReady();
        }
    }
}
