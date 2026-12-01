package zip.nebula.client.module.farming;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.farming.pest.LassoPestsFeature;
import zip.nebula.client.feature.farming.PestMacroFeature;
import zip.nebula.client.feature.farming.pest.PestVacuumController;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class PestsModule extends FeatureModule {
   public static final PestsModule INSTANCE = new PestsModule();
   public static final String BUG_LABEL = "bug";
   public static final long TIMESTAMP = ColorKt.Color(4290306122L);
   public static final Role REQUIRED_ROLE = Role.Beta;
   public static List items;
   public static List primaryItems;
   @Override
   public Role getRequiredRole() {
      return REQUIRED_ROLE;
   }

   public long getTIMESTAMP() {
      return TIMESTAMP;
   }

   @Override
   public String getIconName() {
      return BUG_LABEL;
   }

   @Override
   public List getEventListeners() {
      ensureListsInitialized();
      return items;
   }

   @Override
   public Color getAccentColor() {
      return ComposeGraphics.colorBox(this.getTIMESTAMP());
   }

   @Override
   public List getMacros() {
      ensureListsInitialized();
      return primaryItems;
   }

   public PestsModule() {
      super("Farming", "Pests", "Garden pest cleaning macro using your vacuum.");
   }



   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         primaryItems = CollectionsKt.listOf(PestMacroFeature.INSTANCE);
         Object[] objs = new Object[]{PestVacuumController.INSTANCE, LassoPestsFeature.INSTANCE};
         items = CollectionsKt.listOf(objs);
      listsInitialized = true;
   }
}
