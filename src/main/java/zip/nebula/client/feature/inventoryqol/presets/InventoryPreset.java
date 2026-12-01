package zip.nebula.client.feature.inventoryqol.presets;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.ranges.RangesKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.skyblock.menu.StorageFilterCodec;
public final class InventoryPreset {
   public static final InventoryPreset.Companion COMPANION = new InventoryPreset.Companion(null);
   public final String id;
   public final String name;
   public final List slots;
   public final Keybind key;
   public final String pet;
   public final boolean pinned;
   public final String category;
   public final boolean hotbarOnly;
   public static final int COMPOSE_STABILITY = Keybind.STABILITY_FLAGS;

   public final String getName() {
      return this.name;
   }

   public final boolean isPinned() {
      return this.pinned;
   }

   public final String getCategory() {
      return this.category;
   }

   public final Keybind getKey() {
      return this.key;
   }

   public final InventoryPreset withSlot(int idx, PresetSlot presetSlot) {
      if (((0 <= idx) && (idx < 36)) && idx != 8) {
         List list = CollectionsKt.toMutableList(this.slots);
         Object obj = null;
         Object item = null;
         list.set(idx, presetSlot);
         return copyWithDefaults(this, (String)item, (String)obj, list, null, null, false, null, 123, null);
      } else {
         return this;
      }
   }

   public final String getPet() {
      return this.pet;
   }

   public final String getId() {
      return this.id;
   }

   public InventoryPreset(String id2, String name2, List slots2, Keybind key2, String pet2, boolean pinned2, String category2) {
      Object obj = null;
      this.id = id2;
      this.name = name2;
      this.slots = slots2;
      this.key = key2;
      this.pet = pet2;
      this.pinned = pinned2;
      this.category = category2;
      Iterable iterable = RangesKt.until(9, 36);
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = true;
      } else {
         Iterator it = iterable.iterator();

         flag = true;
         while (it.hasNext()) {

            label33: {
               int idx = ((IntIterator)it).nextInt();
               PresetSlot orNull = (PresetSlot)CollectionsKt.getOrNull(this.slots, idx);
               if (orNull != null) {
                  obj = orNull.getRule();
                  if (obj != null) {
                     break label33;
                  }
               }

               obj = PresetSlotMatchMode.ANY;
            }

            if (obj != PresetSlotMatchMode.ANY) {
               flag = false;
               break;
            }
         }
      }

      boolean matched = flag;
      this.hotbarOnly = matched;
   }

   public InventoryPreset(
      String str, String str2, List list, Keybind keybind, String str3, boolean flag, String str4, int idx, DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 8) != 0) {
         keybind = null;
      }

      if ((idx & 16) != 0) {
         str3 = null;
      }

      if ((idx & 32) != 0) {
         flag = false;
      }

      if ((idx & 64) != 0) {
         str4 = null;
      }

      this(str, str2, list, keybind, str3, flag, str4);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof InventoryPreset)) {
         return false;
      } else {
         InventoryPreset inventoryPreset = (InventoryPreset)other;
         if (!Objects.equals(this.id, inventoryPreset.id)) {
            return false;
         } else if (!Objects.equals(this.name, inventoryPreset.name)) {
            return false;
         } else if (!Objects.equals(this.slots, inventoryPreset.slots)) {
            return false;
         } else if (!Objects.equals(this.key, inventoryPreset.key)) {
            return false;
         } else if (!Objects.equals(this.pet, inventoryPreset.pet)) {
            return false;
         } else {
            return !(this.pinned != inventoryPreset.pinned) && (Objects.equals(this.category, inventoryPreset.category));
         }
      }
   }

   @Override
   public String toString() {
      String category2 = this.category;
      boolean pinned2 = this.pinned;
      String pet2 = this.pet;
      Keybind key2 = this.key;
      List slots2 = this.slots;
      String name2 = this.name;
      String id2 = this.id;
      return "Preset(id=" + id2 + ", name=" + name2 + ", slots=" + slots2 + ", key=" + key2 + ", pet=" + pet2 + ", pinned=" + pinned2 + ", category=" + category2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.id.hashCode();
      idx = idx * 31 + this.name.hashCode();
      idx = idx * 31 + this.slots.hashCode();
      idx = idx * 31 + (this.key == null ? 0 : this.key.hashCode());
      idx = idx * 31 + (this.pet == null ? 0 : this.pet.hashCode());
      idx = idx * 31 + Boolean.hashCode(this.pinned);
      return idx * 31 + (this.category == null ? 0 : this.category.hashCode());
   }

   public static InventoryPreset copyWithDefaults(
      InventoryPreset inventoryPreset, String str, String str2, List list, Keybind keybind, String str3, boolean flag, String str4, int idx, Object obj
   ) {
      if ((idx & 1) != 0) {
         str = inventoryPreset.id;
      }

      if ((idx & 2) != 0) {
         str2 = inventoryPreset.name;
      }

      if ((idx & 4) != 0) {
         list = inventoryPreset.slots;
      }

      if ((idx & 8) != 0) {
         keybind = inventoryPreset.key;
      }

      if ((idx & 16) != 0) {
         str3 = inventoryPreset.pet;
      }

      if ((idx & 32) != 0) {
         flag = inventoryPreset.pinned;
      }

      if ((idx & 64) != 0) {
         str4 = inventoryPreset.category;
      }

      return inventoryPreset.copy(str, str2, list, keybind, str3, flag, str4);
   }

   public final List getSlots() {
      return this.slots;
   }

   public final InventoryPreset copy(String str, String str2, List list, Keybind keybind, String str3, boolean flag, String str4) {
      return new InventoryPreset(str, str2, list, keybind, str3, flag, str4);
   }

   public final boolean isHotbarOnly() {
      return this.hotbarOnly;
   }

   public final PresetSlot getSlotOrAny(int idx) {
      PresetSlot orNull = (PresetSlot)CollectionsKt.getOrNull(this.slots, idx);
      if (orNull == null) {
         orNull = PresetSlot.COMPANION.getPresetSlot();
      }

      return orNull;
   }

   public static final class Companion {
      public Companion() {
      }

      public final InventoryPreset captureFromInventory(List list, boolean flag, String str) {
         byte sizeDp = 36;
         ArrayList list2 = new ArrayList(sizeDp);

         for (int i = 0; i < sizeDp; i++) {
            ItemStack orNull = (ItemStack)CollectionsKt.getOrNull(list, i);
            if (orNull == null) {
               orNull = ItemStack.EMPTY;
            }

            ItemStack stack = orNull;
            PresetSlot presetSlot;
            if (i != 8 && (!flag || i < 9)) {
               if (stack.isEmpty()) {
                  presetSlot = PresetSlot.COMPANION.getPresetSlotPrimary();
               } else {
                  PresetItemMatcher presetItemMatcher = PresetItemMatcher.COMPANION.fromBestKey(stack);
                  if (presetItemMatcher != null) {
                     PresetItemMatcher presetItemMatcher2 = presetItemMatcher;
                     presetSlot = new PresetSlot(PresetSlotMatchMode.ITEM, presetItemMatcher2);
                  } else {
                     presetSlot = PresetSlot.COMPANION.getPresetSlot();
                  }
               }
            } else {
               presetSlot = PresetSlot.COMPANION.getPresetSlot();
            }

            list2.add(presetSlot);
         }

         List list3 = list2;
         return new InventoryPreset(java.util.UUID.randomUUID().toString(), str, list3);
      }

      public final CompoundTag toNbt(InventoryPreset inventoryPreset) {
         CompoundTag compoundTag = new CompoundTag();
         compoundTag.putString("id", inventoryPreset.getId());
         compoundTag.putString("name", inventoryPreset.getName());
         compoundTag.putBoolean("pinned", inventoryPreset.isPinned());
         String pet2 = inventoryPreset.getPet();
         if (pet2 != null) {
            String str = pet2;
            compoundTag.putString("pet", str);
         }

         pet2 = inventoryPreset.getCategory();
         if (pet2 != null) {
            String text = pet2;
            compoundTag.putString("category", text);
         }

         Keybind key2 = inventoryPreset.getKey();
         if (key2 != null) {
            Keybind keybind = key2;
            compoundTag.put("key", StorageFilterCodec.resolveType(keybind));
         }

         ListTag listTag = new ListTag();

         for (PresetSlot presetSlot : ((Iterable<PresetSlot>)(inventoryPreset.getSlots()))) {
            CompoundTag compoundTag2 = new CompoundTag();
            compoundTag2.putString("rule", presetSlot.getRule().name());
            PresetItemMatcher itemStack = presetSlot.getItem();
            if (itemStack != null) {
               PresetItemMatcher presetItemMatcher = itemStack;
               compoundTag2.put("item", StorageFilterCodec.resolveMode(presetItemMatcher));
            }

            listTag.add(compoundTag2);
         }

         compoundTag.put("slots", listTag);
         return compoundTag;
      }

      public final InventoryPreset fromNbt(CompoundTag compoundTag) {
      Object presetSlotMatchMode = null;
         Object orNull = OptionalsKt.getOrNull(compoundTag.getString("id"));
         if (orNull == null) {
            return null;
         } else {
            String str = ((String) orNull);
            Iterable listOrEmpty = compoundTag.getListOrEmpty("slots");
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(listOrEmpty, 10));

            for (Object item : listOrEmpty) {
               Tag tag = (Tag)item;
               CompoundTag compoundTag2 = tag instanceof CompoundTag ? (CompoundTag)tag : null;
               PresetSlot presetSlot;
               if (!(tag instanceof CompoundTag)) {
                  presetSlot = PresetSlot.COMPANION.getPresetSlot();
               } else {
                  CompoundTag compoundTag3;
                  label75: {
                     compoundTag3 = compoundTag2;
                     orNull = OptionalsKt.getOrNull(compoundTag3.getString("rule"));
                     if (orNull != null) {
                        String text = ((String) orNull);
                        Iterable entries = PresetSlotMatchMode.getEntries();
                        Iterator it = entries.iterator();

                        orNull = null;
                        while (it.hasNext()) {

                           Object obj = it.next();
                           PresetSlotMatchMode presetSlotMatchMode2 = (PresetSlotMatchMode)obj;
                           if (Objects.equals(presetSlotMatchMode2.name(), text)) {
                              orNull = obj;
                              break;
                           }
                        }

                        presetSlotMatchMode = (orNull);
                        if ((PresetSlotMatchMode)(orNull) != null) {
                           break label75;
                        }
                     }

                     presetSlotMatchMode = PresetSlotMatchMode.ANY;
                  }

                  PresetSlotMatchMode presetSlotMatchMode3 = ((PresetSlotMatchMode) presetSlotMatchMode);
                  CompoundTag orNull2 = (CompoundTag)OptionalsKt.getOrNull(compoundTag3.getCompound("item"));
                  PresetItemMatcher presetItemMatcher;
                  if (orNull2 != null) {
                     CompoundTag compoundTag4 = orNull2;
                     presetItemMatcher = StorageFilterCodec.resolveModeAlt(compoundTag4);
                  } else {
                     presetItemMatcher = null;
                  }

                  PresetItemMatcher presetItemMatcher2 = presetItemMatcher;
                  presetSlot = presetSlotMatchMode3 == PresetSlotMatchMode.ITEM && presetItemMatcher2 == null ? PresetSlot.COMPANION.getPresetSlot() : new PresetSlot(presetSlotMatchMode3, presetItemMatcher2);
               }

               list.add(presetSlot);
            }

            List list2 = (List)list;
            Collection collection = list2;
            int idx = RangesKt.coerceAtLeast(36 - list2.size(), 0);
            Collection collection2 = collection;
            ArrayList list3 = new ArrayList(idx);

            for (int i = 0; i < idx; i++) {
               list3.add(PresetSlot.COMPANION.getPresetSlot());
            }

            List list4 = CollectionsKt.take(CollectionsKt.plus(collection2, list3), 36);
            CompoundTag orNull3 = (CompoundTag)OptionalsKt.getOrNull(compoundTag.getCompound("key"));
            Keybind keybind;
            if (orNull3 != null) {
               CompoundTag compoundTag5 = orNull3;
               keybind = StorageFilterCodec.resolveTypeAlt(compoundTag5);
            } else {
               keybind = null;
            }

            Keybind keybind2 = keybind;
            return new InventoryPreset(
               str,
               compoundTag.getStringOr("name", "Preset"),
               list4,
               keybind2,
               (String)OptionalsKt.getOrNull(compoundTag.getString("pet")),
               compoundTag.getBooleanOr("pinned", false),
               (String)OptionalsKt.getOrNull(compoundTag.getString("category"))
            );
         }
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public InventoryPreset(String str, String str2, java.util.List list) {
      this(str, str2, list, (Keybind) null, (String) null, false, (String) null, 120, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
