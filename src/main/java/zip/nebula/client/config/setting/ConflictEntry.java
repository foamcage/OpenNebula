package zip.nebula.client.config.setting;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
public final class ConflictEntry {
   public final String settingName;
   public final String moduleName;
   public final boolean isMacro;

   public ConflictEntry(String settingName2, String moduleName2, boolean isMacro2) {
      this.settingName = settingName2;
      this.moduleName = moduleName2;
      this.isMacro = isMacro2;
   }

   public final String getSettingName() {
      return this.settingName;
   }

   public final String getModuleName() {
      return this.moduleName;
   }

   public final boolean isMacro() {
      return this.isMacro;
   }

   @Override
   public String toString() {
      boolean isMacro2 = this.isMacro;
      String moduleName2 = this.moduleName;
      String settingName2 = this.settingName;
      return "ConflictEntry(settingName=" + settingName2 + ", moduleName=" + moduleName2 + ", isMacro=" + isMacro2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.settingName.hashCode();
      idx = idx * 31 + this.moduleName.hashCode();
      return idx * 31 + Boolean.hashCode(this.isMacro);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ConflictEntry)) {
         return false;
      } else {
         ConflictEntry conflictEntry = (ConflictEntry)other;
         if (!Objects.equals(this.settingName, conflictEntry.settingName)) {
            return false;
         } else {
            return (Objects.equals(this.moduleName, conflictEntry.moduleName)) && (this.isMacro == conflictEntry.isMacro);
         }
      }
   }
}
