package zip.nebula.client.module.mining;

import androidx.compose.ui.graphics.Color;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftCoordinatorFeature;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftHostBridgeFeature;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftMacroFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class MineshaftModule extends FeatureModule {
   public static final MineshaftModule INSTANCE = new MineshaftModule();
   public static final String SNOWFLAKE_LABEL = "snowflake";
   public static final Role requiredRole = Role.Beta;

   @Override
   public Role getRequiredRole() {
      return requiredRole;
   }

   @Override
   public String getIconName() {
      return SNOWFLAKE_LABEL;
   }

   @Override
   public List getEventListeners() {
      FeatureBase[] featureBases = new FeatureBase[]{EnterMineshaftsFeature.INSTANCE, MineshaftCoordinatorFeature.INSTANCE, MineshaftHostBridgeFeature.INSTANCE};
      return CollectionsKt.listOf(featureBases);
   }

   @Override
   public Color getAccentColor() {
      return ComposeGraphics.colorBox(this.getTimestamp());
   }

   @Override
   public List getMacros() {
      return CollectionsKt.listOf(MineshaftMacroFeature.INSTANCE);
   }

   public MineshaftModule() {
      super("Mining", "Mineshaft", "Runs Glacite Mineshafts: loots corpses, fights mobs, mines gemstones and leaves before the Cold gets too high.");
   }

   public long getTimestamp() {
      return MiningModule.INSTANCE.getTINT_COLOR();
   }
}
