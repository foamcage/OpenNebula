package zip.nebula.client.ui.screen.settings;

import java.util.List;

public final class FilteredModuleSettingsSection {
   public final String title;
   public final List entries;

   public final List getEntries() {
      return this.entries;
   }

   public FilteredModuleSettingsSection(String title2, List entries2) {
      this.title = title2;
      this.entries = entries2;
   }

   public final String getTitle() {
      return this.title;
   }
}
