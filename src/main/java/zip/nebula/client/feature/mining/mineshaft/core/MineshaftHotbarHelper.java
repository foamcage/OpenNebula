package zip.nebula.client.feature.mining.mineshaft.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.ranges.IntRange;
import net.minecraft.world.entity.player.Inventory;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftCorpseKeySelector;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftCoordinatorFeature;
public final class MineshaftHotbarHelper {

    public static final int resolveCount() {
        Object obj = null;
        Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
        Integer[] intVals = new Integer[] { inventory.getSelectedSlot(), null };
        intVals[1] = MineshaftCoordinatorFeature.INSTANCE.getSecondaryEntry().getMineshaftTracker().getPreferredMineSlot();
        Set set = SetsKt.setOfNotNull(intVals);
        Iterable intRange = new IntRange(0, 7);
        Collection list = new ArrayList();
        for (Object item : intRange) {
            int idx = ((Number) item).intValue();
            if (!set.contains(idx)) {
                list.add(item);
            }
        }
        List list2 = (List) list;
        Iterable iterable = list2;
        Iterator it = iterable.iterator();
        Object item2;
        item2 = null;
        while (it.hasNext()) {
                Object item3 = it.next();
                int index = ((Number) item3).intValue();
                if (!inventory.getItem(index).isEmpty()) {
                    continue;
                }
                item2 = (Integer) item3;
                break;
            }
        int index2;
        if (item2 != null) {
            index2 = ((Number)(item2)).intValue();
        } else {
            ListIterator listIterator = list2.listIterator(list2.size());
            label46: {
                while (listIterator.hasPrevious()) {
                    Object item4 = listIterator.previous();
                    int index3 = ((Number) item4).intValue();
                    if (MineshaftCorpseKeySelector.INSTANCE.computeFrozenCorpseTier(SkyBlockItemUtils.resolveText(inventory.getItem(index3))) == null) {
                        obj = item4;
                        break label46;
                    }
                }
                obj = null;
            }
            index2 = (Integer) obj != null ? (Integer) obj : ((Number) CollectionsKt.last(list2)).intValue();
        }
        return index2;
    }
}
