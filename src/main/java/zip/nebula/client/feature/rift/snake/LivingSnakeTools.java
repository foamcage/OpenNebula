package zip.nebula.client.feature.rift.snake;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.ranges.IntRange;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class LivingSnakeTools {

    public static final LivingSnakeTools INSTANCE = new LivingSnakeTools();

    public static final List ITEMS;

    public final boolean canItemStack(ItemStack stack) {
        return !stack.isEmpty() && Objects.equals(SkyBlockItemUtils.resolveText(stack), "FROZEN_WATER_PUNGI");
    }

    public final boolean shouldSnakeTools() {
        Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
        boolean flag;
        if (itemsFallback instanceof Collection && ((Collection) itemsFallback).isEmpty()) {
            flag = false;
        } else {
            Iterator it = itemsFallback.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                ItemStack stack = (ItemStack) obj;
                if (this.canItemStack(stack)) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    public final String getText() {
        Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
        Collection set = new HashSet();
        for (Object item : itemsFallback) {
            ItemStack stack = (ItemStack) item;
            set.add(SkyBlockItemUtils.resolveText(stack));
        }
        HashSet set2 = (HashSet) set;
        itemsFallback = ITEMS;
        Iterator it = itemsFallback.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item2 = it.next();
                String str = (String) item2;
                if (!set2.contains(str)) {
                    continue;
                }
                obj = item2;
                break;
            }
        return (String) obj;
    }

    public final boolean hasText(String str) {
        return str != null && !Objects.equals(str, "ANTI_SENTIENT_PICKAXE");
    }

    public final Integer getSnakeTools() {
        Iterable intRange = new IntRange(0, 8);
        Iterator it = intRange.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                int idx = ((Number) item).intValue();
                if (!INSTANCE.canItemStack(MinecraftAccessor.getPlayer().getInventory().getItem(idx))) {
                    continue;
                }
                obj = item;
                break;
            }
        return (Integer) obj;
    }

    public final Integer getSnakeToolsNow() {
        Object obj = null;
        Iterator it = ITEMS.iterator();
        Integer intVal;
        intVal = null;
        while (it.hasNext()) {
            String str = (String) it.next();
            Iterable intRange = new IntRange(0, 8);
            Iterator it2 = intRange.iterator();
            obj = null;
            while (it2.hasNext()) {
                    Object item = it2.next();
                    int idx = ((Number) item).intValue();
                    if (!Objects.equals(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(idx)), str)) {
                        continue;
                    }
                    obj = item;
                    break;
                }
            Integer intVal2 = (Integer) obj;
            if (intVal2 != null) {
                intVal = intVal2;
                break;
            }
        }
        return intVal;
    }

    public final boolean canText(String str) {
        Iterable intRange = new IntRange(0, 8);
        boolean flag;
        if (intRange instanceof Collection && ((Collection) intRange).isEmpty()) {
            flag = false;
        } else {
            Iterator it = intRange.iterator();
            flag = false;
            while (it.hasNext()) {
                int idx = ((IntIterator) it).nextInt();
                if (Objects.equals(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(idx)), str)) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    public final boolean isSnakeTools(int idx) {
        if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == idx && !HotbarSwapManager.INSTANCE.isState()) {
            return true;
        } else {
            if (!HotbarSwapManager.INSTANCE.isState()) {
                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, null, 6, null);
            }
            return false;
        }
    }

    public final int getSnakeToolsSafe() {
        return SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "METAL_HEART", false, 2, null);
    }

    static {
        String[] strs = new String[] { "SELF_RECURSIVE_PICKAXE", "EON_PICKAXE", "CHRONO_PICKAXE", "ANTI_SENTIENT_PICKAXE" };
        ITEMS = CollectionsKt.listOf(strs);
    }
}
