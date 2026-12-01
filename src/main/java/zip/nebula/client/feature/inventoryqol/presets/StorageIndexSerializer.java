package zip.nebula.client.feature.inventoryqol.presets;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import net.minecraft.world.item.Items;
public final class StorageIndexSerializer {
   public static final StorageIndexSerializer INSTANCE = new StorageIndexSerializer();
   public static final Regex ENDER_CHEST_PATTERN = new Regex("^Ender Chest \\((\\d+)/\\d+\\)$");
   public static final Regex BACKPACK_SLOT_PATTERN = new Regex("Backpack.*\\(Slot #(\\d+)\\)$");
   public static final Regex ENDER_CHEST_PATTERN_PRIMARY = new Regex("^Ender Chest Page (\\d+)$");
   public static final Regex BACKPACK_SLOT_PATTERN_PRIMARY = new Regex("^Backpack Slot (\\d+)$");
   public static final List items = CollectionsKt.plus(new IntRange(9, 17), new IntRange(27, 44));

   public final NamedStorageEntry resolveContextForLabel(String str) {
      String text = StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString();
      if (Objects.equals(text, "Storage")) {
         return StorageIndexProvider.INSTANCE;
      } else {
         MatchResult match = KotlinStringUtils.regexFind(ENDER_CHEST_PATTERN, text);
         if (match != null) {
            return new StoragePageKey(StorageContainerKind.ENDER_CHEST, Integer.parseInt((String)match.getGroupValues().get(1)));
         } else {
            match = KotlinStringUtils.regexFind(BACKPACK_SLOT_PATTERN, text);
            if (match != null) {
               return new StoragePageKey(StorageContainerKind.BACKPACK, Integer.parseInt((String)match.getGroupValues().get(1)));
            } else {
               return null;
            }
         }
      }
   }

   public final Map resolveLookupMapForChestMenu(ChestMenu chestMenu) {
      if (chestMenu.getRowCount() == 6) {
         Iterable iterable = items;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               int idx = ((Number)obj).intValue();
               if (chestMenu.getContainer().getItem(idx).isEmpty()) {
                  flag = true;
                  break;
               }
            }
         }

         if (!flag) {
            LinkedHashMap map = new LinkedHashMap();
            Iterator it2 = items.iterator();

            while (it2.hasNext()) {
               int index = ((Number)it2.next()).intValue();
               ItemStack itemStack = chestMenu.getContainer().getItem(index);
               String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(itemStack.getHoverName().getString())).toString();
               MatchResult match = KotlinStringUtils.regexFind(ENDER_CHEST_PATTERN_PRIMARY, str);
               StoragePageKey storagePageKey;
               if (match != null) {
                  MatchResult match2 = match;
                  storagePageKey = new StoragePageKey(StorageContainerKind.ENDER_CHEST, Integer.parseInt((String)match2.getGroupValues().get(1)));
               } else {
                  MatchResult match3 = KotlinStringUtils.regexFind(BACKPACK_SLOT_PATTERN_PRIMARY, str);
                  if (match3 == null) {
                     continue;
                  }

                  MatchResult match4 = match3;
                  storagePageKey = new StoragePageKey(StorageContainerKind.BACKPACK, Integer.parseInt((String)match4.getGroupValues().get(1)));
               }

               StoragePageKey storagePageKey2 = storagePageKey;
               map.put(storagePageKey2, itemStack.copy());
            }

            return map;
         }
      }

      return null;
   }

   public final int transformCount(int idx) {
      return idx < 9 ? 9 + idx : 18 + idx;
   }

   public final List transformItems(List list) {
      Iterable iterable = RangesKt.until(45, 54);
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         int idx = ((Number)item).intValue();
         if (idx != 49 && idx < list.size() && !INSTANCE.canHandleItemStack((ItemStack)list.get(idx))) {
            list2.add(item);
         }
      }

      iterable = (List)list2;
      list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item2 : iterable) {
         int index = ((Number)item2).intValue();
         list2.add(TuplesKt.to(index, list.get(index)));
      }

      return (List)list2;
   }

   public final boolean canHandleItemStack(ItemStack stack) {
      return stack.isEmpty()
         || Objects.equals(stack.getItem(), Items.STAINED_GLASS_PANE.black())
            && StringsKt.isBlank(stack.getHoverName().getString());
   }

   public final Integer resolveNextPage(ChestMenu chestMenu, boolean flag) {
      String str = flag ? "Next Page" : "Previous Page";
      Iterable iterable = RangesKt.until(0, 9);
      Iterator it = iterable.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            int idx = ((Number)item).intValue();
            if (!NebulaRuntime.parseTextSecondary(chestMenu.getContainer().getItem(idx).getHoverName().getString()).contains(str)) {
               continue;
            }

            obj = item;
            break;
         }

      return (Integer)obj;
   }

   public final List resolveItemsForChestMenu(ChestMenu chestMenu) {
      Iterable iterable = RangesKt.until(9, chestMenu.getRowCount() * 9);
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
      Iterator it = iterable.iterator();

      while (it.hasNext()) {
         int idx = ((IntIterator)it).nextInt();
         list.add(chestMenu.getContainer().getItem(idx));
      }

      return (List)list;
   }
}
