package zip.nebula.client.module.general;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.feature.economy.auction.AuctionBuyerTask;
import zip.nebula.client.feature.economy.auction.AuctionValidatorTask;
import zip.nebula.client.feature.economy.MuseumMacroFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class MuseumModule extends FeatureModule {
   public static final MuseumModule INSTANCE = new MuseumModule();
   public static final String LANDMARK = "landmark";
   public static final long TINT_COLOR = ColorKt.Color(4292392554L);
   public static final Role role = Role.Premium;
   public static List items;
   @Override
   public Role getRequiredRole() {
      return role;
   }

   @Override
   public String getIconName() {
      return LANDMARK;
   }

   @Override
   public List getEventListeners() {
      ensureListsInitialized();
      return items;
   }

   @Override
   public Color getAccentColor() {
      return ComposeGraphics.colorBox(this.getTINT_COLOR());
   }

   @Override
   public List getMacros() {
      return CollectionsKt.listOf(MuseumMacroFeature.INSTANCE);
   }

   public MuseumModule() {
      super("General", "Museum Module", "Fills your museum with missing items bought from the AH, with category and price limits.");
   }


   public long getTINT_COLOR() {
      return TINT_COLOR;
   }

   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         SubTaskBase[] subTaskBases = new SubTaskBase[]{AuctionBuyerTask.INSTANCE, AuctionValidatorTask.INSTANCE};
         items = CollectionsKt.listOf(subTaskBases);
      listsInitialized = true;
   }
}
