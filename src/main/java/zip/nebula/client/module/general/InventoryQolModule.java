package zip.nebula.client.module.general;

import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;
import zip.nebula.client.feature.inventoryqol.wardrobe.EquipmentSetsFeature;
import zip.nebula.client.feature.inventoryqol.search.InventorySearchFeature;
import zip.nebula.client.feature.inventoryqol.search.ItemPricesFeature;
import zip.nebula.client.feature.inventoryqol.pets.PetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.wardrobe.WardrobeFeature;
import zip.nebula.client.feature.inventoryqol.wardrobe.WornEquipmentTracker;
import zip.nebula.client.module.FeatureModule;

public final class InventoryQolModule extends FeatureModule {
   public static final InventoryQolModule INSTANCE = new InventoryQolModule();
   public static final String BACKPACK = "backpack";
   public static List items;
   @Override
   public String getIconName() {
      return BACKPACK;
   }

   @Override
   public List getEventListeners() {
      ensureListsInitialized();
      return items;
   }

   public InventoryQolModule() {
      super("General", "Inventory QoL", "UIs and helpers for items in your inventory and menus.");
   }



   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         Object[] objs = new Object[]{
            ItemPricesFeature.INSTANCE,
            CustomInventoryFeature.INSTANCE,
            WornEquipmentTracker.INSTANCE,
            WardrobeFeature.INSTANCE,
            EquipmentSetsFeature.INSTANCE,
            PetsFeature.INSTANCE,
            StoragePresetsFeature.INSTANCE,
            InventorySearchFeature.INSTANCE
         };
         items = CollectionsKt.listOf(objs);
      listsInitialized = true;
   }
}
