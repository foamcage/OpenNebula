package zip.nebula.client.skyblock.menu;

import java.util.Iterator;
import java.util.Objects;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.optionals.OptionalsKt;
import net.minecraft.nbt.CompoundTag;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.feature.inventoryqol.presets.PresetItemMatcher;
import zip.nebula.client.feature.inventoryqol.presets.StorageCacheStore;
import zip.nebula.client.skyblock.item.ItemIdentifierType;
public final class StorageFilterCodec {
   public static final CompoundTag resolveMode(PresetItemMatcher presetItemMatcher) {
      CompoundTag compoundTag = new CompoundTag();
      compoundTag.putString("mode", presetItemMatcher.getMatchMode().name());
      compoundTag.putString("value", presetItemMatcher.getMatchValue());
      compoundTag.put("display", StorageCacheStore.INSTANCE.resolveTagForItemStack(presetItemMatcher.getPreviewStack()));
      return compoundTag;
   }

   public static final PresetItemMatcher resolveModeAlt(CompoundTag compoundTag) {
      Object orNull = OptionalsKt.getOrNull(compoundTag.getString("mode"));
      if (orNull != null) {
         String str = ((String) orNull);
         Iterable entries = ItemIdentifierType.getEntries();
         Iterator it = entries.iterator();

         orNull = null;
         while (it.hasNext()) {

            Object obj = it.next();
            ItemIdentifierType itemIdentifierType = (ItemIdentifierType)obj;
            if (Objects.equals(itemIdentifierType.name(), str)) {
               orNull = obj;
               break;
            }
         }

         Object itemIdentifierType2 = (orNull);
         if ((ItemIdentifierType)(orNull) != null) {
            ItemIdentifierType itemIdentifierType3 = ((ItemIdentifierType) itemIdentifierType2);
            orNull = OptionalsKt.getOrNull(compoundTag.getString("value"));
            if (orNull == null) {
               return null;
            }

            String text = ((String) orNull);
            return new PresetItemMatcher(itemIdentifierType3, text, StorageCacheStore.INSTANCE.resolveItemStackForTag(compoundTag.get("display")));
         }
      }

      return null;
   }

   public static final CompoundTag resolveType(Keybind keybind) {
      CompoundTag compoundTag = new CompoundTag();
      compoundTag.putString("type", keybind.getKey().getType().name());
      compoundTag.putInt("code", keybind.getKey().getValue());
      compoundTag.putInt("modifiers", keybind.getModifiers());
      return compoundTag;
   }

   public static final Keybind resolveTypeAlt(CompoundTag compoundTag) {
      Object orNull = OptionalsKt.getOrNull(compoundTag.getString("type"));
      if (orNull != null) {
         String str = ((String) orNull);
         Iterable ENTRIES = StorageFilterCodec.Holder.ENTRIES;
         Iterator it = ENTRIES.iterator();

         orNull = null;
         while (it.hasNext()) {

            Object obj = it.next();
            com.mojang.blaze3d.platform.InputConstants.Type type = (com.mojang.blaze3d.platform.InputConstants.Type)obj;
            if (Objects.equals(type.name(), str)) {
               orNull = obj;
               break;
            }
         }

         Object type2 = (orNull);
         if ((com.mojang.blaze3d.platform.InputConstants.Type)(orNull) != null) {
            com.mojang.blaze3d.platform.InputConstants.Type type3 = ((com.mojang.blaze3d.platform.InputConstants.Type) type2);
            Keybind keybind = new Keybind(type3.getOrCreate(compoundTag.getIntOr("code", -1)), compoundTag.getIntOr("modifiers", 0));
            return !keybind.isState() ? keybind : null;
         }
      }

      return null;
   }

   public static final class Holder {
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(com.mojang.blaze3d.platform.InputConstants.Type.values());
   }
}
