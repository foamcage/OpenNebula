package zip.nebula.client.feature.inventoryqol.presets;

import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.optionals.OptionalsKt;
import net.minecraft.nbt.CompoundTag;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.skyblock.menu.StorageFilterCodec;
public final class PresetCategory {
   public static final PresetCategory.Companion COMPANION = new PresetCategory.Companion(null);
   public final String id;
   public final String name;
   public final Keybind key;
   public final boolean pinned;
   public static final int COMPOSE_STABILITY = Keybind.STABILITY_FLAGS;

   public final PresetCategory copy(String str, String str2, Keybind keybind, boolean flag) {
      return new PresetCategory(str, str2, keybind, flag);
   }

   public static PresetCategory copyWithDefaults(PresetCategory presetCategory, String str, String str2, Keybind keybind, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = presetCategory.id;
      }

      if ((idx & 2) != 0) {
         str2 = presetCategory.name;
      }

      if ((idx & 4) != 0) {
         keybind = presetCategory.key;
      }

      if ((idx & 8) != 0) {
         flag = presetCategory.pinned;
      }

      return presetCategory.copy(str, str2, keybind, flag);
   }

   public PresetCategory(String id2, String name2, Keybind key2, boolean pinned2) {
      this.id = id2;
      this.name = name2;
      this.key = key2;
      this.pinned = pinned2;
   }

   public PresetCategory(String str, String str2, Keybind keybind, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         keybind = null;
      }

      if ((idx & 8) != 0) {
         flag = false;
      }

      this(str, str2, keybind, flag);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PresetCategory)) {
         return false;
      } else {
         PresetCategory presetCategory = (PresetCategory)other;
         if (!Objects.equals(this.id, presetCategory.id)) {
            return false;
         } else if (!Objects.equals(this.name, presetCategory.name)) {
            return false;
         } else {
            return (Objects.equals(this.key, presetCategory.key)) && (this.pinned == presetCategory.pinned);
         }
      }
   }

   @Override
   public String toString() {
      boolean pinned2 = this.pinned;
      Keybind key2 = this.key;
      String name2 = this.name;
      String id2 = this.id;
      return "PresetCategory(id=" + id2 + ", name=" + name2 + ", key=" + key2 + ", pinned=" + pinned2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.id.hashCode();
      idx = idx * 31 + this.name.hashCode();
      idx = idx * 31 + (this.key == null ? 0 : this.key.hashCode());
      return idx * 31 + Boolean.hashCode(this.pinned);
   }

   public final boolean isPinned() {
      return this.pinned;
   }

   public final String getName() {
      return this.name;
   }

   public final Keybind getKey() {
      return this.key;
   }

   public final String getId() {
      return this.id;
   }

   public static final class Companion {
      public Companion() {
      }

      public final PresetCategory create(String str) {
         return new PresetCategory(java.util.UUID.randomUUID().toString(), str);
      }

      public final CompoundTag toNbt(PresetCategory presetCategory) {
         CompoundTag compoundTag = new CompoundTag();
         compoundTag.putString("id", presetCategory.getId());
         compoundTag.putString("name", presetCategory.getName());
         compoundTag.putBoolean("pinned", presetCategory.isPinned());
         Keybind key2 = presetCategory.getKey();
         if (key2 != null) {
            Keybind keybind = key2;
            compoundTag.put("key", StorageFilterCodec.resolveType(keybind));
         }

         return compoundTag;
      }

      public final PresetCategory fromNbt(CompoundTag compoundTag) {
         String orNull = (String)OptionalsKt.getOrNull(compoundTag.getString("id"));
         if (orNull == null) {
            return null;
         } else {
            String str = orNull;
            orNull = str;
            String stringOr = compoundTag.getStringOr("name", "Category");
            CompoundTag orNull2 = (CompoundTag)OptionalsKt.getOrNull(compoundTag.getCompound("key"));
            Keybind keybind;
            if (orNull2 != null) {
               CompoundTag compoundTag2 = orNull2;
               String text = stringOr;
               Keybind keybind2 = StorageFilterCodec.resolveTypeAlt(compoundTag2);
               orNull = str;
               stringOr = text;
               keybind = keybind2;
            } else {
               keybind = null;
            }

            boolean booleanOr = compoundTag.getBooleanOr("pinned", false);
            Keybind keybind3 = keybind;
            String text2 = stringOr;
            String text3 = orNull;
            return new PresetCategory(text3, text2, keybind3, booleanOr);
         }
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public PresetCategory(String str, String str2) {
      this(str, str2, (Keybind) null, false, 12, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
