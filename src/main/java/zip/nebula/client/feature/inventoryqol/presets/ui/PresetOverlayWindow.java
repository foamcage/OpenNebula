package zip.nebula.client.feature.inventoryqol.presets.ui;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import java.util.Collection;
import java.util.Iterator;
import kotlin.Unit;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import zip.nebula.client.ui.compose.runtime.ContainerComposeOverlay;

import zip.nebula.client.feature.inventoryqol.presets.InventoryPreset;
import zip.nebula.client.feature.inventoryqol.presets.PresetCategory;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
public final class PresetOverlayWindow extends ContainerComposeOverlay {
   public static final PresetOverlayWindow INSTANCE = new PresetOverlayWindow();

   @Override
   public boolean shouldInterceptSlotClicks(AbstractContainerScreen abstractContainerScreen) {
      return false;
   }

   @Override
   public void renderContent(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(244459461);
      if (!composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PresetOverlayWindow.composeContent(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Override
   public void renderTopBar(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(575030012);
      if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
         InventoryPresetsView.renderSectionPrimary(composer2, 0);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PresetOverlayWindow.composeContentPrimary(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Override
   public boolean isVisibleForScreen(AbstractContainerScreen abstractContainerScreen) {
      if (abstractContainerScreen instanceof InventoryScreen && StoragePresetsFeature.INSTANCE.isReadyExtra()) {
         Iterable items = StoragePresetsFeature.INSTANCE.getItems();
         boolean matched;
         if (items instanceof Collection && ((Collection)items).isEmpty()) {
            matched = false;
         } else {
            Iterator it = items.iterator();

            matched = false;
            while (it.hasNext()) {

               Object obj = it.next();
               InventoryPreset inventoryPreset = (InventoryPreset)obj;
               if (inventoryPreset.isPinned()) {
                  matched = true;
                  break;
               }
            }
         }

         if (matched) {
            return true;
         }

         items = StoragePresetsFeature.INSTANCE.getUiStatePrimary().getSecondaryObservableList();
         if (items instanceof Collection && ((Collection)items).isEmpty()) {
            matched = false;
         } else {
            Iterator it2 = items.iterator();

            matched = false;
            while (it2.hasNext()) {

               Object item = it2.next();
               PresetCategory presetCategory = (PresetCategory)item;
               if (presetCategory.isPinned()) {
                  matched = true;
                  break;
               }
            }
         }

         if (matched) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean shouldRenderForScreen(AbstractContainerScreen abstractContainerScreen) {
      return this.isVisibleForScreen(abstractContainerScreen);
   }

   public static final Unit composeContent(PresetOverlayWindow presetOverlayWindow, int idx, Composer composer, int changed) {
      presetOverlayWindow.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit composeContentPrimary(PresetOverlayWindow presetOverlayWindow, int idx, Composer composer, int changed) {
      presetOverlayWindow.renderTopBar(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }
}
