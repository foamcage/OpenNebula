package zip.nebula.client.ui.screen.core;
import java.util.Objects;
import kotlin.text.StringsKt;
import zip.nebula.client.config.setting.KeybindSetting;
public final class SpotlightEntry {
   public final String uniqueId;
   public final String name;
   public final String description;
   public final String keyText;
   public final boolean isUnboundKey;
   public final String moduleName;
   public final String categoryName;
   public final boolean isMacro;
   public final boolean isCurrentMacro;
   public final Integer recentOrder;
   public final KeybindSetting keybindSetting;

   public SpotlightEntry(
      String uniqueId2,
      String name2,
      String description2,
      String keyText2,
      boolean isUnboundKey2,
      String moduleName2,
      String categoryName2,
      boolean isMacro2,
      boolean isCurrentMacro2,
      Integer recentOrder2,
      KeybindSetting keybindSetting2
   ) {
      this.uniqueId = uniqueId2;
      this.name = name2;
      this.description = description2;
      this.keyText = keyText2;
      this.isUnboundKey = isUnboundKey2;
      this.moduleName = moduleName2;
      this.categoryName = categoryName2;
      this.isMacro = isMacro2;
      this.isCurrentMacro = isCurrentMacro2;
      this.recentOrder = recentOrder2;
      this.keybindSetting = keybindSetting2;
   }

   public final String getUniqueId() {
      return this.uniqueId;
   }

   public final String getName() {
      return this.name;
   }

   public final String getDescription() {
      return this.description;
   }

   public final String getKeyText() {
      return this.keyText;
   }

   public final boolean isUnboundKey() {
      return this.isUnboundKey;
   }

   public final String getModuleName() {
      return this.moduleName;
   }

   public final String getCategoryName() {
      return this.categoryName;
   }

   public final boolean isMacro() {
      return this.isMacro;
   }

   public final boolean isCurrentMacro() {
      return this.isCurrentMacro;
   }

   public final Integer getRecentOrder() {
      return this.recentOrder;
   }

   public final KeybindSetting getKeybind() {
      return this.keybindSetting;
   }

   public final boolean hasState() {
      return this.keybindSetting.getOnTriggerCallback() != null;
   }

   public final boolean isText(String str) {
      return (str.length() == 0) || (StringsKt.contains(this.name, str, true)
            || StringsKt.contains(this.description, str, true)
            || StringsKt.contains(this.keyText, str, true)
            || StringsKt.contains(this.moduleName, str, true)
            || StringsKt.contains(this.categoryName, str, true));
   }

   @Override
   public String toString() {
      KeybindSetting keybindSetting2 = this.keybindSetting;
      Integer recentOrder2 = this.recentOrder;
      boolean isCurrentMacro2 = this.isCurrentMacro;
      boolean isMacro2 = this.isMacro;
      String categoryName2 = this.categoryName;
      String moduleName2 = this.moduleName;
      boolean isUnboundKey2 = this.isUnboundKey;
      String keyText2 = this.keyText;
      String description2 = this.description;
      String name2 = this.name;
      String uniqueId2 = this.uniqueId;
      return "SpotlightEntry(uniqueId="
         + uniqueId2
         + ", name="
         + name2
         + ", description="
         + description2
         + ", keyText="
         + keyText2
         + ", isUnboundKey="
         + isUnboundKey2
         + ", moduleName="
         + moduleName2
         + ", categoryName="
         + categoryName2
         + ", isMacro="
         + isMacro2
         + ", isCurrentMacro="
         + isCurrentMacro2
         + ", recentOrder="
         + recentOrder2
         + ", keybindSetting="
         + keybindSetting2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.uniqueId.hashCode();
      idx = idx * 31 + this.name.hashCode();
      idx = idx * 31 + this.description.hashCode();
      idx = idx * 31 + this.keyText.hashCode();
      idx = idx * 31 + Boolean.hashCode(this.isUnboundKey);
      idx = idx * 31 + this.moduleName.hashCode();
      idx = idx * 31 + this.categoryName.hashCode();
      idx = idx * 31 + Boolean.hashCode(this.isMacro);
      idx = idx * 31 + Boolean.hashCode(this.isCurrentMacro);
      idx = idx * 31 + (this.recentOrder == null ? 0 : this.recentOrder.hashCode());
      return idx * 31 + this.keybindSetting.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SpotlightEntry)) {
         return false;
      } else {
         SpotlightEntry spotlightEntry = (SpotlightEntry)other;
         if (!Objects.equals(this.uniqueId, spotlightEntry.uniqueId)) {
            return false;
         } else if (!Objects.equals(this.name, spotlightEntry.name)) {
            return false;
         } else if (!Objects.equals(this.description, spotlightEntry.description)) {
            return false;
         } else if (!Objects.equals(this.keyText, spotlightEntry.keyText)) {
            return false;
         } else if (this.isUnboundKey != spotlightEntry.isUnboundKey) {
            return false;
         } else if (!Objects.equals(this.moduleName, spotlightEntry.moduleName)) {
            return false;
         } else if (!Objects.equals(this.categoryName, spotlightEntry.categoryName)) {
            return false;
         } else if (this.isMacro != spotlightEntry.isMacro) {
            return false;
         } else if (this.isCurrentMacro != spotlightEntry.isCurrentMacro) {
            return false;
         } else {
            return (Objects.equals(this.recentOrder, spotlightEntry.recentOrder)) && (Objects.equals(this.keybindSetting, spotlightEntry.keybindSetting));
         }
      }
   }
}
