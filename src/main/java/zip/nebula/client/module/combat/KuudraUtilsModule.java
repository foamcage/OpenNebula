package zip.nebula.client.module.combat;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.kuudrautils.AutoDirectionFeature;
import zip.nebula.client.feature.kuudrautils.AutoRendFeature;
import zip.nebula.client.feature.kuudrautils.KuudraLegoSoundFeature;
import zip.nebula.client.feature.kuudrautils.PearlSwapFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class KuudraUtilsModule extends FeatureModule {
   public static final KuudraUtilsModule INSTANCE = new KuudraUtilsModule();
   public static final String FLAME = "flame";
   public static final long LAST_TIMESTAMP = ColorKt.Color(4294943290L);
   public static final Role role = Role.Alpha;
   public static List ITEMS;
   @Override
   public Role getRequiredRole() {
      return role;
   }

   @Override
   public String getIconName() {
      return FLAME;
   }

   public long getLAST_TIMESTAMP() {
      return LAST_TIMESTAMP;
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

   public KuudraUtilsModule() {
      super("Combat", "Kuudra Utils", "Kuudra fight helpers for supplies, custom building sound effects, and the DPS phase.");
   }



   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         FeatureBase[] featureBases = new FeatureBase[]{PearlSwapFeature.INSTANCE, KuudraLegoSoundFeature.INSTANCE, AutoDirectionFeature.INSTANCE, AutoRendFeature.INSTANCE};
         ITEMS = CollectionsKt.listOf(featureBases);
      listsInitialized = true;
   }
}
