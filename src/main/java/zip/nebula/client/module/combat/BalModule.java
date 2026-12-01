package zip.nebula.client.module.combat;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.combat.bal.BalBossFightTask;
import zip.nebula.client.feature.combat.BalMacroFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class BalModule extends FeatureModule {
   public static final BalModule INSTANCE = new BalModule();
   public static final String FLAME = "flame";
   public static final long LAST_TIMESTAMP = ColorKt.Color(4294937149L);
   public static final Role role = Role.Alpha;
   public static List ITEMS;
   public long getLAST_TIMESTAMP() {
      return LAST_TIMESTAMP;
   }

   @Override
   public Role getRequiredRole() {
      return role;
   }

   @Override
   public String getIconName() {
      return FLAME;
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
      return CollectionsKt.listOf(BalMacroFeature.INSTANCE);
   }

   public BalModule() {
      super("Combat", "Bal", "Kills Bal in Khazad-d\u00fbm on a loop from on top of the Topaz pedestal.");
   }

   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         ITEMS = CollectionsKt.listOf(BalBossFightTask.INSTANCE);
      listsInitialized = true;
   }
}
