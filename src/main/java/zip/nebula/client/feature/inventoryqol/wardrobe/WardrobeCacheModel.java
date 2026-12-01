package zip.nebula.client.feature.inventoryqol.wardrobe;

import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import kotlin.ResultKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.ranges.IntRange;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.skyblock.wardrobe.WardrobeSlot;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.feature.inventoryqol.presets.WardrobePageSnapshot;
public final class WardrobeCacheModel {
   public static final WardrobeCacheModel.Companion COMPANION = new WardrobeCacheModel.Companion(null);
   public final SnapshotStateMap snapshotStateMap = SnapshotStateKt.mutableStateMapOf();
   public final MutableIntState countState = SnapshotIntStateKt.mutableIntStateOf(0);
   public final SnapshotStateList stateList = SnapshotStateKt.mutableStateListOf();
   public final MutableState uiState = ComposeStateUtils.mutableStateOf(false);
   public boolean enabled;
   public static final int COUNT = 8;

   public final void applyIndex(Integer intVal) {

      for (WardrobeSlot wardrobeSlot : ((Iterable<WardrobeSlot>)(CollectionsKt.toList(this.snapshotStateMap.values())))) {
         WardrobeSlotStatus wardrobeSlotStatus;
         if (intVal != null && wardrobeSlot.getSlotNumber() == intVal) {
            wardrobeSlotStatus = WardrobeSlotStatus.EQUIPPED;
         } else {
            if (wardrobeSlot.getStatus() != WardrobeSlotStatus.EQUIPPED) {
               continue;
            }

            wardrobeSlotStatus = WardrobeSlotStatus.READY;
         }

         WardrobeSlotStatus wardrobeSlotStatus2 = wardrobeSlotStatus;
         if (wardrobeSlotStatus2 != wardrobeSlot.getStatus()) {
            this.snapshotStateMap.put(wardrobeSlot.getSlotNumber(), wardrobeSlot.withStatus(wardrobeSlotStatus2));
         }
      }

      this.enabled = true;
   }

   public final boolean isUiState() {
      androidx.compose.runtime.State uiState2 = this.uiState;
      return (Boolean)uiState2.getValue();
   }

   public final boolean isReady() {
      if (this.getCountState() > 0) {
         Iterable intRange = new IntRange(1, this.getCountState());
         boolean flag;
         if (intRange instanceof Collection && ((Collection)intRange).isEmpty()) {
            flag = true;
         } else {
            Iterator it = intRange.iterator();

            flag = true;
            while (it.hasNext()) {

               int idx = ((IntIterator)it).nextInt();
               if (!this.stateList.contains(idx)) {
                  flag = false;
                  break;
               }
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public final SnapshotStateMap getSnapshotStateMap() {
      return this.snapshotStateMap;
   }

   public final SnapshotStateList getStateList() {
      return this.stateList;
   }

   public final void setUiState(boolean flag) {
      MutableState uiState2 = this.uiState;
      Boolean boolVal = flag;
      uiState2.setValue(boolVal);
   }

   public final void setEnabled(boolean enabled2) {
      this.enabled = enabled2;
   }

   public final void setCountState(int idx) {
      MutableIntState countState2 = this.countState;
      countState2.setIntValue(idx);
   }

   public final boolean canHandleWardrobePageSnapshot(WardrobePageSnapshot wardrobePageSnapshot) {
      boolean flag = this.getCountState() != wardrobePageSnapshot.getCountPrimary() || !this.stateList.contains(wardrobePageSnapshot.getCount());
      this.setCountState(wardrobePageSnapshot.getCountPrimary());
      if (!this.stateList.contains(wardrobePageSnapshot.getCount())) {
         this.stateList.add(wardrobePageSnapshot.getCount());
      }

      for (WardrobeSlot wardrobeSlot : ((Iterable<WardrobeSlot>)(wardrobePageSnapshot.getItems()))) {
         if (!wardrobeSlot.matchesContents((WardrobeSlot)this.snapshotStateMap.get(wardrobeSlot.getSlotNumber()))) {
            this.snapshotStateMap.put(wardrobeSlot.getSlotNumber(), wardrobeSlot);
            flag = true;
         }
      }

      Iterable items = wardrobePageSnapshot.getItems();
      Iterator it = items.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item3 = it.next();
            WardrobeSlot wardrobeSlot2 = (WardrobeSlot)item3;
            if (wardrobeSlot2.getStatus() != WardrobeSlotStatus.EQUIPPED) {
               continue;
            }

            obj = item3;
            break;
         }

      WardrobeSlot wardrobeSlot3 = (WardrobeSlot)obj;
      if (wardrobeSlot3 != null) {
         for (WardrobeSlot wardrobeSlot4 : ((Iterable<WardrobeSlot>)(CollectionsKt.toList(this.snapshotStateMap.values())))) {
            if (wardrobeSlot4.getStatus() == WardrobeSlotStatus.EQUIPPED && wardrobeSlot4.getSlotNumber() != wardrobeSlot3.getSlotNumber()) {
               this.snapshotStateMap.put(wardrobeSlot4.getSlotNumber(), wardrobeSlot4.withStatus(WardrobeSlotStatus.READY));
               flag = true;
            }
         }
      }

      items = this.snapshotStateMap.keySet();
      Collection list = new ArrayList();
      int idx = 0;

      for (Object item : items) {
         int index = ((Number)item).intValue();
         if (WardrobeSlot.COMPANION.pageForSlot(index) > wardrobePageSnapshot.getCountPrimary()) {
            list.add(item);
         }
      }

      items = (List)list;

      for (Object item2 : items) {
         idx = ((Number)item2).intValue();
         this.snapshotStateMap.remove(idx);
      }

      if (!this.isUiState() && this.isReady()) {
         this.setUiState(true);
         flag = true;
      }

      if (flag) {
         this.enabled = true;
      }

      return flag;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final CompoundTag getCompoundTag() {
      RegistryOps registryOps = MinecraftAccessor.getPlayer().registryAccess().createSerializationContext(NbtOps.INSTANCE);
      CompoundTag compoundTag = new CompoundTag();
      compoundTag.putInt("pages", this.getCountState());
      compoundTag.putIntArray("seen", CollectionsKt.toIntArray(this.stateList));
      compoundTag.putBoolean("complete", this.isUiState());
      ListTag listTag = new ListTag();
      Iterable values = this.snapshotStateMap.values();

      for (WardrobeSlot wardrobeSlot : ((Iterable<WardrobeSlot>)(CollectionsKt.sortedWith(values, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         WardrobeSlot cmpWardrobeSlot = (WardrobeSlot)_cmpA1;
         Comparable cmpSlotNumber = cmpWardrobeSlot.getSlotNumber();
         cmpWardrobeSlot = (WardrobeSlot)_cmpB1;
         Comparable cmpComparable = cmpSlotNumber;
         return ComparisonsKt.compareValues(cmpComparable, cmpWardrobeSlot.getSlotNumber());
      }))))) {
         CompoundTag compoundTag2 = new CompoundTag();
         compoundTag2.putInt("slot", wardrobeSlot.getSlotNumber());
         compoundTag2.putString("state", wardrobeSlot.getStatus().name());
         ListTag listTag2 = new ListTag();

         for (ItemStack stack : ((Iterable<ItemStack>)(wardrobeSlot.getArmorItems()))) {
            Tag tag;
            if (stack.isEmpty()) {
               tag = new CompoundTag();
            } else {
               tag = (Tag)OptionalsKt.getOrNull(ItemStack.CODEC.encodeStart(registryOps, stack).result());
               if (tag == null) {
                  tag = new CompoundTag();
               }
            }

            listTag2.add(tag);
         }

         compoundTag2.put("pieces", listTag2);
         listTag.add(compoundTag2);
      }

      compoundTag.put("sets", listTag);
      return compoundTag;
   }

   public final int getCountState() {
      IntState countState2 = this.countState;
      return countState2.getIntValue();
   }

   public static final class Companion {
      public final WardrobeCacheModel computeWardrobeCacheModel(CompoundTag compoundTag) {
         RegistryOps registryOps = MinecraftAccessor.getPlayer().registryAccess().createSerializationContext(NbtOps.INSTANCE);
         WardrobeCacheModel wardrobeCacheModel = new WardrobeCacheModel();
         wardrobeCacheModel.setCountState(compoundTag.getIntOr("pages", 0));
         int[] orNull = (int[])OptionalsKt.getOrNull(compoundTag.getIntArray("seen"));
         if (orNull != null) {
            List list = ArraysKt.distinct(orNull);
            if (list != null) {
               Iterable iterable = list;

               for (Object item : iterable) {
                  int idx = ((Number)item).intValue();
                  wardrobeCacheModel.getStateList().add(idx);
               }
            }
         }

         wardrobeCacheModel.setUiState(compoundTag.getBooleanOr("complete", wardrobeCacheModel.isReady()));

         for (Tag tag : compoundTag.getListOrEmpty("sets")) {
            CompoundTag compoundTag2 = tag instanceof CompoundTag ? (CompoundTag)tag : null;
            if (tag instanceof CompoundTag) {
               CompoundTag compoundTag3 = compoundTag2;

               Object obj;
               try {
                  obj = this;
                  obj = KotlinResultUtils.of(WardrobeSlotStatus.valueOf(compoundTag3.getStringOr("state", "")));
               } catch (Throwable throwable) {
                  obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
               }

               WardrobeSlotStatus wardrobeSlotStatus = (WardrobeSlotStatus)(KotlinResultUtils.isFailure(obj) ? null : obj);
               if (wardrobeSlotStatus != null) {
                  WardrobeSlotStatus wardrobeSlotStatus2 = wardrobeSlotStatus;
                  Iterable listOrEmpty = compoundTag3.getListOrEmpty("pieces");
                  Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(listOrEmpty, 10));

                  for (Object item2 : listOrEmpty) {
                     Tag tag2 = (Tag)item2;
                     CompoundTag compoundTag4 = tag2 instanceof CompoundTag ? (CompoundTag)tag2 : null;
                     ItemStack stack;
                     if (compoundTag4 != null && !compoundTag4.isEmpty()) {
                        stack = (ItemStack)OptionalsKt.getOrNull(ItemStack.CODEC.parse(registryOps, compoundTag4).result());
                        if (stack == null) {
                           stack = ItemStack.EMPTY;
                        }
                     } else {
                        stack = ItemStack.EMPTY;
                     }

                     list2.add(stack);
                  }

                  List list3 = (List)list2;
                  if (list3.size() == 4) {
                     int intOr = compoundTag3.getIntOr("slot", 0);
                     wardrobeCacheModel.getSnapshotStateMap().put(intOr, new WardrobeSlot(intOr, wardrobeSlotStatus2, list3));
                  }
               }
            }
         }

         return wardrobeCacheModel;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }
   }

}
