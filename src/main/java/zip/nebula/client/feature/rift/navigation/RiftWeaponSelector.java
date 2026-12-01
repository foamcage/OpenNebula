package zip.nebula.client.feature.rift.navigation;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class RiftWeaponSelector {

    public static final Set TRACKED_SET;

    public static final Map ENTRIES_BY_KEY;

    public static final boolean matchesItemStack(ItemStack stack) {
        return !stack.isEmpty() && TRACKED_SET.contains(SkyBlockItemUtils.resolveText(stack));
    }

    public static final Map getENTRIES_BY_KEY() {
        return ENTRIES_BY_KEY;
    }

    public static final Integer resolveItemStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        } else {
            RiftWeaponSelector.RiftWeaponSpec riftWeaponSpec = (RiftWeaponSelector.RiftWeaponSpec) ENTRIES_BY_KEY.get(SkyBlockItemUtils.resolveText(stack));
            return riftWeaponSpec != null ? riftWeaponSpec.getCounter() : null;
        }
    }

    public static final Integer resolveWeaponSelector() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            Inventory inventory = player.getInventory();
            if (inventory != null) {
                Inventory inventory2 = inventory;
                Iterable iterable = RangesKt.until(0, 36);
                Collection list = new ArrayList();
                for (Object item : iterable) {
                    int idx = ((Number) item).intValue();
                    if (resolveItemStack(inventory2.getItem(idx)) != null) {
                        list.add(item);
                    }
                }
                Iterable iterable2 = (List) list;
                Comparator entryComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            int cmpIdx = ((Number) _cmpA1).intValue();
            Comparable cmpComparable = RiftWeaponSelector.resolveItemStack((inventory2).getItem(cmpIdx));
            cmpIdx = ((Number) _cmpB1).intValue();
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(cmpComparable2, RiftWeaponSelector.resolveItemStack((inventory2).getItem(cmpIdx)));
        });
                Comparator activeEntryComparator = ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
            int cmpIdx2 = (entryComparator).compare(_cmpA2, _cmpB2);
            int cmpIdx22;
            if (cmpIdx2 != 0) {
                cmpIdx22 = cmpIdx2;
            } else {
                int cmpIdx3 = ((Number) _cmpA2).intValue();
                RiftWeaponSelector.RiftWeaponSpec cmpRiftWeaponSpec = (RiftWeaponSelector.RiftWeaponSpec) RiftWeaponSelector.getENTRIES_BY_KEY().get(SkyBlockItemUtils.resolveText((inventory2).getItem(cmpIdx3)));
                Comparable cmpComparable3 = cmpRiftWeaponSpec != null ? cmpRiftWeaponSpec.getActiveCounter() : 0;
                cmpIdx3 = ((Number) _cmpB2).intValue();
                Comparable cmpComparable22 = cmpComparable3;
                RiftWeaponSelector.RiftWeaponSpec cmpRiftWeaponSpec2 = (RiftWeaponSelector.RiftWeaponSpec) RiftWeaponSelector.getENTRIES_BY_KEY().get(SkyBlockItemUtils.resolveText((inventory2).getItem(cmpIdx3)));
                cmpIdx22 = ComparisonsKt.compareValues(cmpComparable22, cmpRiftWeaponSpec2 != null ? cmpRiftWeaponSpec2.getActiveCounter() : 0);
            }
            return cmpIdx22;
        });
                return (Integer) CollectionsKt.maxWithOrNull(iterable2, ((java.util.Comparator) (_cmpA3, _cmpB3) -> {
            int cmpIdx4 = (activeEntryComparator).compare(_cmpA3, _cmpB3);
            int cmpIdx23;
            if (cmpIdx4 != 0) {
                cmpIdx23 = cmpIdx4;
            } else {
                int cmpIdx32 = ((Number) _cmpA3).intValue();
                Comparable cmpComparable4 = cmpIdx32 < 9 ? 1 : 0;
                cmpIdx32 = ((Number) _cmpB3).intValue();
                Comparable cmpComparable23 = cmpComparable4;
                cmpIdx23 = ComparisonsKt.compareValues(cmpComparable23, cmpIdx32 < 9 ? 1 : 0);
            }
            return cmpIdx23;
        }));
            }
        }
        return null;
    }

    public static final int resolveCollection(Collection collection) {
        Object obj = null;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Iterable iterable = RangesKt.until(0, 8);
        Collection list = new ArrayList();
        int idx = 0;
        for (Object item : iterable) {
            int index = ((Number) item).intValue();
            if (!collection.contains(index)) {
                list.add(item);
            }
        }
        List list2 = (List) list;
        Iterable iterable2 = list2;
        Iterator it = iterable2.iterator();
        Object item2;
        item2 = null;
        while (it.hasNext()) {
                Object item3 = it.next();
                int index2 = ((Number) item3).intValue();
                if (resolveItemStack(player.getInventory().getItem(index2)) == null) {
                    continue;
                }
                item2 = (Integer) item3;
                break;
            }
        int index3;
        if (item2 != null) {
            index3 = ((Number)(item2)).intValue();
        } else {
            Iterable iterable3 = list2;
            Iterator it2 = iterable3.iterator();
            obj = null;
            while (it2.hasNext()) {
                Object item4 = it2.next();
                int index4 = ((Number) item4).intValue();
                if (player.getInventory().getItem(index4).isEmpty()) {
                    obj = item4;
                    break;
                }
            }
            Integer intVal = (Integer) obj;
            if ((Integer) obj != null) {
                index3 = intVal;
            } else {
                Integer selectedSlot = player.getInventory().getSelectedSlot();
                idx = selectedSlot.intValue();
                intVal = list2.contains(idx) ? selectedSlot : null;
                index3 = intVal != null ? intVal : ((Number) CollectionsKt.first(list2)).intValue();
            }
        }
        return index3;
    }

    public static final int resolveText(String str, Integer intVal, int idx, Collection collection) {
        if (intVal == null) {
            NebulaChatLogger.processTextPrimary(str, "No Rift weapon in the inventory, fighting with the held item.");
            return idx;
        } else {
            ItemStack itemStack = MinecraftAccessor.getPlayer().getInventory().getItem(intVal);
            String text = NebulaRuntime.parseTextSecondary(itemStack.getHoverName().getString());
            NebulaChatLogger.processText(str, "Fighting with the " + text + " (+" + resolveItemStack(itemStack) + " Rift Damage)");
            if (intVal < 9) {
                return intVal;
            } else {
                String text2 = SkyBlockItemUtils.resolveText(itemStack);
                int index = resolveCollection(collection);
                InventoryTaskManager.invokeWithDefaults(InventoryTaskManager.INSTANCE, new InventoryTaskManager.Contract.ActionEntry(((kotlin.jvm.functions.Function1) stack -> RiftWeaponSelector.canText(text2, (ItemStack) stack))), index, 0, false, ((kotlin.jvm.functions.Function1) boolVal -> RiftWeaponSelector.handleText(str, text, ((java.lang.Boolean) boolVal).booleanValue())), 12, null);
                return index;
            }
        }
    }

    public static final boolean canText(String str, ItemStack stack) {
        return Objects.equals(SkyBlockItemUtils.resolveText(stack), str);
    }

    public static final Unit handleText(String str, String str2, boolean flag) {
        if (!flag) {
            NebulaChatLogger.processTextPrimary(str, "Couldn't move the " + str2 + " to the hotbar.");
        }
        return Unit.INSTANCE;
    }

    static {
        String[] strs = new String[] { "ANTI_SENTIENT_PICKAXE", "SELF_RECURSIVE_PICKAXE", "CHRONO_PICKAXE", "EON_PICKAXE" };
        TRACKED_SET = SetsKt.setOf(strs);
        RiftWeaponSelector.RiftWeaponSpec[] riftWeaponSpecs = new RiftWeaponSelector.RiftWeaponSpec[] { new RiftWeaponSelector.RiftWeaponSpec("WYLD_SWORD", 2), new RiftWeaponSelector.RiftWeaponSpec("LEECH_SWORD", 3), new RiftWeaponSelector.RiftWeaponSpec("TACTICIAN_MURDER_WEAPON", 4), new RiftWeaponSelector.RiftWeaponSpec("SELF_RECURSIVE_PICKAXE", 5), new RiftWeaponSelector.RiftWeaponSpec("ANTI_SENTIENT_PICKAXE", 5), new RiftWeaponSelector.RiftWeaponSpec("EON_PICKAXE", 5), new RiftWeaponSelector.RiftWeaponSpec("CHRONO_PICKAXE", 5), new RiftWeaponSelector.RiftWeaponSpec("SILVER_LACED_KARAMBIT", 5, 3), new RiftWeaponSelector.RiftWeaponSpec("SILVERTWIST_KARAMBIT", 6, 5) };
        Iterable iterable = CollectionsKt.listOf(riftWeaponSpecs);
        int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16);
        Map map = new LinkedHashMap(idx);
        for (Object item : iterable) {
            RiftWeaponSelector.RiftWeaponSpec riftWeaponSpec = (RiftWeaponSelector.RiftWeaponSpec) item;
            map.put(riftWeaponSpec.getLabel(), item);
        }
        ENTRIES_BY_KEY = map;
    }




   public final static class RiftWeaponSpec {
      public final String label;
      public final int counter;
      public final int activeCounter;

      public RiftWeaponSpec(String label2, int counter2, int activeCounter2) {
         this.label = label2;
         this.counter = counter2;
         this.activeCounter = activeCounter2;
      }

      public RiftWeaponSpec(String str, int idx, int index, int offset, DefaultConstructorMarker defaultMarker) {
         if ((offset & 4) != 0) {
            index = 0;
         }

         this(str, idx, index);
      }

      public final String getLabel() {
         return this.label;
      }

      public final int getCounter() {
         return this.counter;
      }

      public final int getActiveCounter() {
         return this.activeCounter;
      }
   
      public RiftWeaponSpec(String str, int idx) {
         this(str, idx, 0, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
