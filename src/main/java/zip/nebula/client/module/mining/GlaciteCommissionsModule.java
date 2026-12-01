package zip.nebula.client.module.mining;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.mining.GlaciteCommissionsMacroFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class GlaciteCommissionsModule extends FeatureModule {
   public static final GlaciteCommissionsModule INSTANCE = new GlaciteCommissionsModule();
   public static final String SNOWFLAKE_LABEL = "snowflake";
   public static final long TIMESTAMP = ColorKt.Color(4288600319L);
   public static final Role REQUIRED_ROLE = Role.Premium;

   @Override
   public Role getRequiredRole() {
      return REQUIRED_ROLE;
   }

   @Override
   public String getIconName() {
      return SNOWFLAKE_LABEL;
   }

   @Override
   public Color getAccentColor() {
      return ComposeGraphics.colorBox(this.getTIMESTAMP());
   }

   @Override
   public List getMacros() {
      return CollectionsKt.listOf(GlaciteCommissionsMacroFeature.INSTANCE);
   }

   public GlaciteCommissionsModule() {
      super("Mining", "Glacite Commissions", "Glacite Tunnels commission macro for gemstone, glacite, umber and tungsten commissions.");
   }

   public long getTIMESTAMP() {
      return TIMESTAMP;
   }
}
