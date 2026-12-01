package zip.nebula.client.util.inventory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.collections.CollectionsKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;

public final class StoragePageNbtCodec {
   private static final ListTag encodePagesInternal(List list) {
      ListTag listTag = new ListTag();

      for (StoragePageKey storagePageKey : ((Iterable<StoragePageKey>)(list))) {
         listTag.add(StringTag.valueOf(storagePageKey.getShortCode()));
      }

      return listTag;
   }

   private static final List decodePagesInternal(CompoundTag compoundTag, String str) {
      Iterable listOrEmpty = compoundTag.getListOrEmpty(str);
      Collection list = new ArrayList();

      for (Object item : listOrEmpty) {
         StoragePageKey storagePageKey;
         label30: {
            Tag tag = (Tag)item;
            if (tag instanceof StringTag) {
               String text = (tag instanceof StringTag ? (StringTag)tag : null).value();
               if (text != null) {
                  String text2 = text;
                  StoragePageKey.Companion COMPANION = StoragePageKey.COMPANION;
                  storagePageKey = COMPANION.parse(text2);
                  break label30;
               }
            }

            storagePageKey = null;
         }

         if (storagePageKey != null) {
            StoragePageKey storagePageKey2 = storagePageKey;
            list.add(storagePageKey2);
         }
      }

      return CollectionsKt.distinct((List)list);
   }

   public static final ListTag encodePages(List list) {
      return encodePagesInternal(list);
   }

   public static final List decodePages(CompoundTag compoundTag, String str) {
      return decodePagesInternal(compoundTag, str);
   }
}
