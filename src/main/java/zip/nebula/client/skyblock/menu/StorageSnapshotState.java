package zip.nebula.client.skyblock.menu;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.optionals.OptionalsKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.presets.StorageCacheStore;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.util.inventory.StoragePageNbtCodec;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
public final class StorageSnapshotState {
   public static final StorageSnapshotState.Companion COMPANION = new StorageSnapshotState.Companion(null);
   public final SnapshotStateList observableList = SnapshotStateKt.mutableStateListOf();
   public final SnapshotStateMap observableMap = SnapshotStateKt.mutableStateMapOf();
   public final SnapshotStateMap primaryObservableMap = SnapshotStateKt.mutableStateMapOf();
   public final MutableState uiState = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());
   public final SnapshotStateList primaryObservableList = SnapshotStateKt.mutableStateListOf();
   public final MutableState primaryUiState = ComposeStateUtils.mutableStateOf(false);
   public final MutableState secondaryUiState = ComposeStateUtils.mutableStateOf(false);
   public boolean enabled;

   public final void processStoragePage(StoragePageKey storagePageKey, List list) {
      label83: {
         this.processStoragePage(storagePageKey);
         List list2 = (List)this.observableMap.get(storagePageKey);
         if (list2 != null && list2.size() == list.size()) {
            Iterable indices = CollectionsKt.getIndices(list);
            boolean flag;
            if (indices instanceof Collection && ((Collection)indices).isEmpty()) {
               flag = false;
            } else {
               label88: {
                  Iterator it = indices.iterator();

                  while (it.hasNext()) {
                     int idx = ((IntIterator)it).nextInt();
                     if (!ItemStack.matches((ItemStack)list2.get(idx), (ItemStack)list.get(idx))) {
                        flag = true;
                        break label88;
                     }
                  }

                  flag = false;
               }
            }

            if (!flag) {
               break label83;
            }
         }

         Map observableMap2 = this.observableMap;
         Iterable iterable = list;
         Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
         int index = 0;

         for (Object item : iterable) {
            int index2 = index++;
            if (index2 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            ItemStack stack = (ItemStack)item;
            list3.add(list2 != null && index2 < list2.size() && ItemStack.matches((ItemStack)list2.get(index2), stack) ? (ItemStack)list2.get(index2) : stack.copy());
         }

         List list4 = (List)list3;
         observableMap2.put(storagePageKey, list4);
         this.enabled = true;
      }

      if (!this.primaryObservableList.contains(storagePageKey)) {
         this.primaryObservableList.add(storagePageKey);
         this.enabled = true;
      }

      this.processTarget();
   }

   public final void applyEnabled(boolean flag) {
      MutableState secondaryUiState2 = this.secondaryUiState;
      Boolean boolVal = flag;
      secondaryUiState2.setValue(boolVal);
   }

   public final List getItems() {
      Iterable observableList2 = this.observableList;
      Collection list = new ArrayList();

      for (Object item : observableList2) {
         StoragePageKey storagePageKey = (StoragePageKey)item;
         if (!this.primaryObservableList.contains(storagePageKey)) {
            list.add(item);
         }
      }

      return (List)list;
   }

   public final boolean isState() {
      androidx.compose.runtime.State secondaryUiState2 = this.secondaryUiState;
      return (Boolean)secondaryUiState2.getValue();
   }

   public final boolean isStatePrimary() {
      androidx.compose.runtime.State primaryUiState2 = this.primaryUiState;
      return (Boolean)primaryUiState2.getValue();
   }

   public final void applyLookupMap(Map map) {

      for (StoragePageKey storagePageKey : ((Iterable<StoragePageKey>)(this.observableList.toList()))) {
         if (!map.containsKey(storagePageKey)) {
            this.observableList.remove(storagePageKey);
            this.observableMap.remove(storagePageKey);
            this.primaryObservableMap.remove(storagePageKey);
            this.primaryObservableList.remove(storagePageKey);
            this.enabled = true;
         }
      }

      for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
         StoragePageKey key = (StoragePageKey)entry.getKey();
         ItemStack value = (ItemStack)entry.getValue();
         this.processStoragePage(key);
         ItemStack stack = (ItemStack)this.primaryObservableMap.get(key);
         if (stack == null) {
            stack = ItemStack.EMPTY;
         }

         if (!ItemStack.matches(stack, value)) {
            this.primaryObservableMap.put(key, value);
            this.enabled = true;
         }
      }

      if (!this.isStatePrimary()) {
         this.applyEnabledPrimary(true);
         this.enabled = true;
      }

      this.processTarget();
   }

   public final void applyEnabledPrimary(boolean flag) {
      MutableState primaryUiState2 = this.primaryUiState;
      Boolean boolVal = flag;
      primaryUiState2.setValue(boolVal);
   }

   private void processTarget() {
      if (!this.isState() && this.isStatePrimary()) {
         Iterable observableList2 = this.observableList;
         boolean flag;
         if (observableList2 instanceof Collection && ((Collection)observableList2).isEmpty()) {
            flag = false;
         } else {
            label47: {
               for (Object item : observableList2) {
                  StoragePageKey storagePageKey = (StoragePageKey)item;
                  if (!this.primaryObservableList.contains(storagePageKey)) {
                     flag = true;
                     break label47;
                  }
               }

               flag = false;
            }
         }

         if (!flag) {
            this.applyEnabled(true);
            this.enabled = true;
            return;
         }
      }
   }

   public final SnapshotStateList getPrimaryObservableList() {
      return this.primaryObservableList;
   }

   public final SnapshotStateMap getPrimaryObservableMap() {
      return this.primaryObservableMap;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final CompoundTag getKnown() {
      CompoundTag compoundTag = new CompoundTag();
      compoundTag.put("known", StoragePageNbtCodec.encodePages(this.observableList));
      compoundTag.put("seen", StoragePageNbtCodec.encodePages(this.primaryObservableList));
      compoundTag.putBoolean("index", this.isStatePrimary());
      compoundTag.putBoolean("complete", this.isState());
      CompoundTag compoundTag2 = new CompoundTag();

      for (Entry entry : ((Iterable<java.util.Map.Entry>)(this.observableMap.entrySet()))) {
         StoragePageKey key = (StoragePageKey)entry.getKey();
         List value = (List)entry.getValue();
         ListTag listTag = new ListTag();

         for (ItemStack stack : ((Iterable<ItemStack>)(value))) {
            listTag.add(StorageCacheStore.INSTANCE.resolveTagForItemStack(stack));
         }

         compoundTag2.put(key.getShortCode(), listTag);
      }

      compoundTag.put("pages", compoundTag2);
      CompoundTag compoundTag3 = new CompoundTag();

      for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(this.primaryObservableMap.entrySet()))) {
         StoragePageKey key2 = (StoragePageKey)entry2.getKey();
         ItemStack value2 = (ItemStack)entry2.getValue();
         compoundTag3.put(key2.getShortCode(), StorageCacheStore.INSTANCE.resolveTagForItemStack(value2));
      }

      compoundTag.put("icons", compoundTag3);
      ListTag listTag2 = new ListTag();

      for (ItemStack stack2 : ((Iterable<ItemStack>)(this.getItemsPrimary()))) {
         listTag2.add(StorageCacheStore.INSTANCE.resolveTagForItemStack(stack2));
      }

      compoundTag.put("indexItems", listTag2);
      return compoundTag;
   }

   public final void applyItems(List list) {
      List itemsPrimary = this.getItemsPrimary();
      if (itemsPrimary.size() == list.size()) {
         Iterable indices = CollectionsKt.getIndices(list);
         boolean flag;
         if (indices instanceof Collection && ((Collection)indices).isEmpty()) {
            flag = true;
         } else {
            Iterator it = indices.iterator();

            flag = true;
            while (it.hasNext()) {

               int idx = ((IntIterator)it).nextInt();
               if (!ItemStack.matches((ItemStack)itemsPrimary.get(idx), (ItemStack)list.get(idx))) {
                  flag = false;
                  break;
               }
            }
         }

         if (flag) {
            return;
         }
      }

      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
      int index = 0;

      for (Object item : iterable) {
         int index2 = index++;
         if (index2 < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         ItemStack stack = (ItemStack)item;
         list2.add(index2 < itemsPrimary.size() && ItemStack.matches((ItemStack)itemsPrimary.get(index2), stack) ? (ItemStack)itemsPrimary.get(index2) : stack.copy());
      }

      this.updateItems((List)list2);
      this.enabled = true;
   }

   public final List getItemsPrimary() {
      androidx.compose.runtime.State uiState2 = this.uiState;
      return (List)uiState2.getValue();
   }

   public final void updateItems(List list) {
      MutableState uiState2 = this.uiState;
      uiState2.setValue(list);
   }

   public final SnapshotStateMap getObservableMap() {
      return this.observableMap;
   }

   public final SnapshotStateList getObservableList() {
      return this.observableList;
   }

   public final void resetState() {
      this.primaryObservableList.clear();
      this.applyEnabledPrimary(false);
      this.enabled = true;
   }

   public final void setEnabled(boolean enabled2) {
      this.enabled = enabled2;
   }

   private void processStoragePage(StoragePageKey storagePageKey) {
      if (!this.observableList.contains(storagePageKey)) {
         List observableList2 = this.observableList;
         int idx = 0;
         Iterator it = observableList2.iterator();

         int index;
         index = -1;
         while (it.hasNext()) {

            Object obj = it.next();
            StoragePageKey storagePageKey2 = (StoragePageKey)obj;
            if (storagePageKey2.compareToPage(storagePageKey) > 0) {
               index = idx;
               break;
            }

            idx++;
         }

         int index2 = index;
         if (index2 < 0) {
            this.observableList.add(storagePageKey);
         } else {
            this.observableList.add(index2, storagePageKey);
         }

         this.enabled = true;
      }
   }

   public static final class Companion {
      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public final StorageSnapshotState resolveStorageSnapshot(CompoundTag compoundTag) {
         StorageSnapshotState storageSnapshotState = new StorageSnapshotState();
         Iterable iterable = CollectionsKt.sorted(StoragePageNbtCodec.decodePages(compoundTag, "known"));

         for (Object item : iterable) {
            StoragePageKey storagePageKey = (StoragePageKey)item;
            storageSnapshotState.getObservableList().add(storagePageKey);
         }

         iterable = StoragePageNbtCodec.decodePages(compoundTag, "seen");

         for (Object item2 : iterable) {
            StoragePageKey storagePageKey2 = (StoragePageKey)item2;
            if (storageSnapshotState.getObservableList().contains(storagePageKey2) && !storageSnapshotState.getPrimaryObservableList().contains(storagePageKey2)) {
               storageSnapshotState.getPrimaryObservableList().add(storagePageKey2);
            }
         }

         storageSnapshotState.applyEnabledPrimary(compoundTag.getBooleanOr("index", false));
         CompoundTag orNull = (CompoundTag)OptionalsKt.getOrNull(compoundTag.getCompound("pages"));
         if (orNull != null) {
            CompoundTag compoundTag2 = orNull;

            for (String key : compoundTag2.keySet()) {
               StoragePageKey storagePageKey3 = StoragePageKey.COMPANION.parse(key);
               if (storagePageKey3 != null) {
                  StoragePageKey storagePageKey4 = storagePageKey3;
                  Map observableMap2 = storageSnapshotState.getObservableMap();
                  Iterable listOrEmpty = compoundTag2.getListOrEmpty(key);
                  Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(listOrEmpty, 10));

                  for (Object item3 : listOrEmpty) {
                     Tag tag = (Tag)item3;
                     list.add(StorageCacheStore.INSTANCE.resolveItemStackForTag(tag));
                  }

                  List list2 = (List)list;
                  observableMap2.put(storagePageKey4, list2);
               }
            }
         }

         orNull = (CompoundTag)OptionalsKt.getOrNull(compoundTag.getCompound("icons"));
         if (orNull != null) {
            CompoundTag compoundTag3 = orNull;

            for (String key2 : compoundTag3.keySet()) {
               StoragePageKey storagePageKey5 = StoragePageKey.COMPANION.parse(key2);
               if (storagePageKey5 != null) {
                  StoragePageKey storagePageKey6 = storagePageKey5;
                  storageSnapshotState.getPrimaryObservableMap().put(storagePageKey6, StorageCacheStore.INSTANCE.resolveItemStackForTag(compoundTag3.get(key2)));
               }
            }
         }

         iterable = compoundTag.getListOrEmpty("indexItems");
         Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item4 : iterable) {
            Tag tag2 = (Tag)item4;
            list3.add(StorageCacheStore.INSTANCE.resolveItemStackForTag(tag2));
         }

         storageSnapshotState.updateItems((List)list3);
         storageSnapshotState.applyEnabled(compoundTag.getBooleanOr("complete", false));
         return storageSnapshotState;
      }
   }
}
