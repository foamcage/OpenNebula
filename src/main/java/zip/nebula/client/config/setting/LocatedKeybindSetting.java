package zip.nebula.client.config.setting;
import java.util.Objects;
import zip.nebula.client.module.ModuleBase;
public final class LocatedKeybindSetting {
   public final KeybindSetting setting;
   public final String ownerName;
   public final String categoryName;
   public final String macroName;
   public final boolean isAccessible;
   public final ModuleBase module;
   public static final int STABILITY_FLAGS = ModuleBase.STABILITY_FLAGS | KeybindSetting.STABILITY_FLAGS;

   public final boolean isMacroKeybind() {
      return this.macroName != null;
   }

   public final KeybindSetting getSetting() {
      return this.setting;
   }

   public final ModuleBase getModule() {
      return this.module;
   }

   public final String getCategoryName() {
      return this.categoryName;
   }

   public final String getDisplayName() {
      String macroName2 = this.macroName;
      if (this.macroName == null) {
         macroName2 = this.setting.getName();
      }

      return macroName2;
   }

   public LocatedKeybindSetting(KeybindSetting setting2, String ownerName2, String categoryName2, String macroName2, boolean isAccessible2, ModuleBase module2) {
      this.setting = setting2;
      this.ownerName = ownerName2;
      this.categoryName = categoryName2;
      this.macroName = macroName2;
      this.isAccessible = isAccessible2;
      this.module = module2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof LocatedKeybindSetting)) {
         return false;
      } else {
         LocatedKeybindSetting locatedKeybindSetting = (LocatedKeybindSetting)other;
         if (!Objects.equals(this.setting, locatedKeybindSetting.setting)) {
            return false;
         } else if (!Objects.equals(this.ownerName, locatedKeybindSetting.ownerName)) {
            return false;
         } else if (!Objects.equals(this.categoryName, locatedKeybindSetting.categoryName)) {
            return false;
         } else if (!Objects.equals(this.macroName, locatedKeybindSetting.macroName)) {
            return false;
         } else {
            return !(this.isAccessible != locatedKeybindSetting.isAccessible) && (Objects.equals(this.module, locatedKeybindSetting.module));
         }
      }
   }

   @Override
   public String toString() {
      ModuleBase module2 = this.module;
      boolean isAccessible2 = this.isAccessible;
      String macroName2 = this.macroName;
      String categoryName2 = this.categoryName;
      String ownerName2 = this.ownerName;
      KeybindSetting setting2 = this.setting;
      return "LocatedKeybindSetting(setting="
         + setting2
         + ", ownerName="
         + ownerName2
         + ", categoryName="
         + categoryName2
         + ", macroName="
         + macroName2
         + ", isAccessible="
         + isAccessible2
         + ", module="
         + module2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.setting.hashCode();
      idx = idx * 31 + this.ownerName.hashCode();
      idx = idx * 31 + this.categoryName.hashCode();
      idx = idx * 31 + (this.macroName == null ? 0 : this.macroName.hashCode());
      idx = idx * 31 + Boolean.hashCode(this.isAccessible);
      return idx * 31 + (this.module == null ? 0 : this.module.hashCode());
   }

   public final String getOwnerName() {
      return this.ownerName;
   }

   public final boolean isAccessible() {
      return this.isAccessible;
   }
}
