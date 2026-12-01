package zip.nebula.client.module.farming;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.farming.pest.AutoPestRepellentFeature;
import zip.nebula.client.feature.farming.pest.AutoPestTrapsFeature;
import zip.nebula.client.feature.farming.pest.AutoSprayonatorFeature;
import zip.nebula.client.feature.farming.macro.BlocksPerSecondTracker;
import zip.nebula.client.feature.farming.macro.CropFeverTracker;
import zip.nebula.client.feature.farming.route.FarmEditorFeature;
import zip.nebula.client.feature.farming.macro.FarmingCommandHandler;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
import zip.nebula.client.feature.farming.FarmingRouteStore;
import zip.nebula.client.feature.farming.macro.JacobSContestFeature;
import zip.nebula.client.feature.farming.pest.PestExchangeTask;
import zip.nebula.client.feature.farming.pest.PestSwapSettings;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class FarmingModule extends FeatureModule {
   public static final FarmingModule INSTANCE = new FarmingModule();
   public static final String WHEAT = "wheat";
   public static final long TINT_COLOR = ColorKt.Color(4285517658L);
   public static final Role role = Role.Beta;
   public static List items;
   public static List itemsPrimary;
   public long getTINT_COLOR() {
      return TINT_COLOR;
   }

   @Override
   public Role getRequiredRole() {
      return role;
   }

   @Override
   public String getIconName() {
      return WHEAT;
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
      return CollectionsKt.listOf(FarmingMacroFeature.INSTANCE);
   }

   @Override
   public List getFeatures() {
      ensureListsInitialized();
      return itemsPrimary;
   }

   public FarmingModule() {
      super("Farming", "Farming", "Farming macro for every crop and any farm design, with pest cleaning and visitor serving.");
   }



   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         itemsPrimary = CollectionsKt.listOf(FarmingCommandHandler.INSTANCE);
         Object[] objs = new Object[]{
            FarmingRouteStore.INSTANCE,
            BlocksPerSecondTracker.INSTANCE,
            PestSwapSettings.INSTANCE,
            PestExchangeTask.INSTANCE,
            AutoSprayonatorFeature.INSTANCE,
            AutoPestRepellentFeature.INSTANCE,
            JacobSContestFeature.INSTANCE,
            CropFeverTracker.INSTANCE,
            AutoPestTrapsFeature.INSTANCE,
            FarmEditorFeature.INSTANCE
         };
         items = CollectionsKt.listOf(objs);
      listsInitialized = true;
   }
}
