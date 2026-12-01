package zip.nebula.client.feature.mining.mineshaft.corpse;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.presets.StorageCacheStore;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.miningqol.core.FrozenCorpseTier;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.StorageSnapshotState;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
public final class CorpseKeyStorageScanner {
   public static final CorpseKeyStorageScanner INSTANCE = new CorpseKeyStorageScanner();
   public static StorageSnapshotState storageSnapshot;
   public static String text = "";

   public final MineshaftStorageKeyPlan getState() {
      if (!StoragePresetsFeature.INSTANCE.isReadyExtra()) {
         return null;
      } else {
         StorageSnapshotState storageSnapshot2 = this.getStorageSnapshot();
         if (storageSnapshot2 == null) {
            return null;
         } else {
            StorageSnapshotState storageSnapshotState = storageSnapshot2;
            ArrayList list = new ArrayList();

            for (StoragePageKey storagePageKey : ((Iterable<StoragePageKey>)(storageSnapshotState.getObservableList()))) {
               List list2 = (List)storageSnapshotState.getObservableMap().get(storagePageKey);
               if (list2 != null) {
                  for (ItemStack stack : ((Iterable<ItemStack>)(list2))) {
                     FrozenCorpseTier frozenCorpseTier = stack.isEmpty() ? null : MineshaftCorpseKeySelector.INSTANCE.computeFrozenCorpseTier(SkyBlockItemUtils.resolveText(stack));
                     if (frozenCorpseTier != null) {
                        list.add(new MineshaftKeySlotRef(storagePageKey, frozenCorpseTier, stack.getCount()));
                     }
                  }
               }
            }

            List list3 = list;
            Iterable observableList = storageSnapshotState.getObservableList();
            List list4 = list3;
            int idx;
            if (observableList instanceof Collection && ((Collection)observableList).isEmpty()) {
               idx = 0;
            } else {
               int index = 0;

               for (Object item : observableList) {
                  StoragePageKey storagePageKey2 = (StoragePageKey)item;
                  if (storageSnapshotState.getObservableMap().containsKey(storagePageKey2)) {
                     if (++index < 0) {
                        CollectionsKt.throwCountOverflow();
                     }
                  }
               }

               idx = index;
            }

            int index2 = idx;
            int count = storageSnapshotState.getObservableList().size();
            boolean isState = storageSnapshotState.isState();
            int index3 = count;
            return new MineshaftStorageKeyPlan(list4, index2, index3, isState);
         }
      }
   }

   public final boolean isState() {
      if (StoragePresetsFeature.INSTANCE.isReadyExtra()) {
         MineshaftStorageKeyPlan state = this.getState();
         if (!(state != null) || (!state.isEnabled())) {
            return false;
         }
      }

      return true;
   }

   public final StorageSnapshotState getStorageSnapshot() {
      if (!StoragePresetsFeature.INSTANCE.getUiState().getObservableList().isEmpty()) {
         return StoragePresetsFeature.INSTANCE.getUiState();
      } else {
         String extended_text = SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT();
         if (extended_text.length() == 0) {
            return null;
         } else {
            if (!Objects.equals(extended_text, text)) {
               storageSnapshot = StorageCacheStore.INSTANCE.resolveStorageCache(extended_text);
               text = extended_text;
            }

            return storageSnapshot;
         }
      }
   }
}
