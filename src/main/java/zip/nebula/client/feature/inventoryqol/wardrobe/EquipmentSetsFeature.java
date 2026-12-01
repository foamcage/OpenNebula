package zip.nebula.client.feature.inventoryqol.wardrobe;

import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.module.general.InventoryQolModule;
import zip.nebula.client.skyblock.wardrobe.WardrobeSlot;

import zip.nebula.client.feature.inventoryqol.presets.ui.AbstractPresetOverlayFeature;
public final class EquipmentSetsFeature extends AbstractPresetOverlayFeature {
   public static final EquipmentSetsFeature INSTANCE = new EquipmentSetsFeature();

   @Override
   public void equipPresetSlot(WardrobeSlot wardrobeSlot, boolean flag) {
      WornEquipmentTracker.INSTANCE.applyItems(wardrobeSlot.getArmorItems(), flag);
   }

   public EquipmentSetsFeature() {
      super(
         ConfigManager.getOrCreateCategoryWithDefaults(InventoryQolModule.INSTANCE.getConfigManager(), "Equipment", null, 2, null),
         "Equipment Sets",
         "Equipment",
         "equipment menu",
         "equipment",
         "equipment",
         false
      );
   }

   @Override
   public Boolean canEquipPresetEntry(AbstractPresetOverlayFeature.ItemsHolder itemsHolder2) {
      return true;
   }
}
