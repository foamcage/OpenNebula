package zip.nebula.client.module.combat;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.pelthunter.PeltEspFeature;
import zip.nebula.client.feature.pelthunter.PeltHunterFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class PeltHunterModule extends FeatureModule {
   public static final PeltHunterModule INSTANCE = new PeltHunterModule();
   public static final String PAW_PRINT = "paw-print";
   public static final long LAST_TIMESTAMP = ColorKt.Color(4290281551L);
   public static final Role role = Role.Premium;
   public static List ITEMS;
   @Override
   public Role getRequiredRole() {
      return role;
   }

   @Override
   public String getIconName() {
      return PAW_PRINT;
   }

   @Override
   public List getEventListeners() {
      ensureListsInitialized();
      return ITEMS;
   }

   @Override
   public Color getAccentColor() {
      return ComposeGraphics.colorBox(this.getLAST_TIMESTAMP());
   }

   @Override
   public List getMacros() {
      return CollectionsKt.listOf(PeltHunterFeature.INSTANCE);
   }

   public PeltHunterModule() {
      super("Combat", "Pelt Hunter", "Pelt macro for every animal rarity, with pelt ESP.");
   }

   public long getLAST_TIMESTAMP() {
      return LAST_TIMESTAMP;
   }

   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         ITEMS = CollectionsKt.listOf(PeltEspFeature.INSTANCE);
      listsInitialized = true;
   }
}
