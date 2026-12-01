package zip.nebula.client.module.mining;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.mining.DwarvenCommissionsMacroFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class DwarvenCommissionsModule extends FeatureModule {
   public static final DwarvenCommissionsModule INSTANCE = new DwarvenCommissionsModule();
   public static final String CLIPBOARD_LIST_LABEL = "clipboard-list";
   public static final long TIMESTAMP = ColorKt.Color(4284407183L);
   public static final Role REQUIRED_ROLE = Role.Premium;

   @Override
   public Role getRequiredRole() {
      return REQUIRED_ROLE;
   }

   @Override
   public String getIconName() {
      return CLIPBOARD_LIST_LABEL;
   }

   @Override
   public Color getAccentColor() {
      return ComposeGraphics.colorBox(this.getTIMESTAMP());
   }

   @Override
   public List getMacros() {
      return CollectionsKt.listOf(DwarvenCommissionsMacroFeature.INSTANCE);
   }

   public DwarvenCommissionsModule() {
      super("Mining", "Dwarven Commissions", "Dwarven Mines commission macro for mithril, titanium and slayer commissions.");
   }

   public long getTIMESTAMP() {
      return TIMESTAMP;
   }
}
