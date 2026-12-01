package zip.nebula.client.ui.screen.settings;

import zip.nebula.client.module.ModuleBase;

public interface ModuleFilterChipItem {
   String getLabel();

   String getDetail();

   public static final class ModuleChip implements ModuleFilterChipItem {
      public final ModuleBase module;
      public final String label;
      public final String itemKey;

      public final ModuleBase getModule() {
         return this.module;
      }

      public ModuleChip(ModuleBase module2) {
         this.module = module2;
         this.label = "chip-" + this.module.getModuleName();
         this.itemKey = this.module.getCategoryName();
      }

      @Override
      public String getLabel() {
         return this.itemKey;
      }

      @Override
      public String getDetail() {
         return this.label;
      }
   }

   public static final class CategorySeparator implements ModuleFilterChipItem {
      public final String itemKey;
      public final String label;

      public CategorySeparator(String itemKey2) {
         this.itemKey = itemKey2;
         this.label = "separator-" + this.getLabel();
      }

      @Override
      public String getLabel() {
         return this.itemKey;
      }

      @Override
      public String getDetail() {
         return this.label;
      }
   }
}
