package zip.nebula.client.module.combat;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.combat.DianaEchoPredictor;
import zip.nebula.client.feature.combat.diana.DianaEventListener;
import zip.nebula.client.feature.combat.diana.DianaFlareManager;
import zip.nebula.client.feature.combat.DianaMacroFeature;
import zip.nebula.client.feature.combat.diana.DianaPowerOrbManager;
import zip.nebula.client.feature.combat.diana.DianaUtilityItemManager;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class DianaModule extends FeatureModule {
   public static final DianaModule INSTANCE = new DianaModule();
   public static final String SHOVEL = "shovel";
   public static final long LAST_TIMESTAMP = ColorKt.Color(4293444935L);
   public static final Role role = Role.Premium;
   public static List ITEMS;
   @Override
   public Role getRequiredRole() {
      return role;
   }

   public long getLAST_TIMESTAMP() {
      return LAST_TIMESTAMP;
   }

   @Override
   public String getIconName() {
      return SHOVEL;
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
      return CollectionsKt.listOf(DianaMacroFeature.INSTANCE);
   }

   public DianaModule() {
      super("Combat", "Diana", "Mythological Ritual macro with burrow prediction, setup swapping, and mob-specific combat mechanics support.");
   }



   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         Object[] objs = new Object[]{DianaEchoPredictor.INSTANCE, DianaEventListener.INSTANCE, DianaPowerOrbManager.INSTANCE, DianaFlareManager.INSTANCE, DianaUtilityItemManager.INSTANCE};
         ITEMS = CollectionsKt.listOf(objs);
      listsInitialized = true;
   }
}
