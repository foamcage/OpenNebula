package zip.nebula.client.module.skills;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.hunting.AntMacroFeature;
import zip.nebula.client.feature.hunting.AttributeMaxerFeature;
import zip.nebula.client.feature.hunting.AutoLassoFeature;
import zip.nebula.client.feature.hunting.FishingHuntingFeature;
import zip.nebula.client.feature.hunting.FloorDropFeature;
import zip.nebula.client.feature.hunting.HelpersFeature;
import zip.nebula.client.feature.hunting.HideonShardFeature;
import zip.nebula.client.feature.hunting.HuntingAntiStuck;
import zip.nebula.client.feature.hunting.InvisibugShardFeature;
import zip.nebula.client.feature.hunting.LotusAtollTracersFeature;
import zip.nebula.client.feature.hunting.MoongladeMarshTracersFeature;
import zip.nebula.client.feature.hunting.MudwormEspFeature;
import zip.nebula.client.feature.hunting.MudwormShardFeature;
import zip.nebula.client.feature.hunting.SafariTracersFeature;
import zip.nebula.client.feature.hunting.TorrhusCanyonTracersFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class HuntingModule extends FeatureModule {
   public static final HuntingModule INSTANCE = new HuntingModule();
   public static final String LASSO = "lasso";
   public static final long LAST_TIMESTAMP = ColorKt.Color(4294935552L);
   public static final Role role = Role.Premium;
   public static List ITEMS;
   @Override
   public Role getRequiredRole() {
      return role;
   }

   @Override
   public String getIconName() {
      return LASSO;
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
      MacroBase[] macroBases = new MacroBase[7];
      macroBases[0] = AntMacroFeature.INSTANCE;
      macroBases[1] = FloorDropFeature.INSTANCE;
      macroBases[2] = HideonShardFeature.INSTANCE;
      macroBases[3] = MudwormShardFeature.INSTANCE;
      macroBases[4] = InvisibugShardFeature.INSTANCE;
      macroBases[5] = AttributeMaxerFeature.INSTANCE;
      macroBases[6] = FishingHuntingFeature.INSTANCE;
      return CollectionsKt.listOf(macroBases);
   }

   public long getLAST_TIMESTAMP() {
      return LAST_TIMESTAMP;
   }

   public HuntingModule() {
      super("Skills", "Hunting", "Shard hunting macros, auto lasso, critter ESP for every hunting island and attribute maxing.");
   }



   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         FeatureBase[] featureBases = new FeatureBase[]{
            AutoLassoFeature.INSTANCE,
            HelpersFeature.INSTANCE,
            MoongladeMarshTracersFeature.INSTANCE,
            LotusAtollTracersFeature.INSTANCE,
            SafariTracersFeature.INSTANCE,
            MudwormEspFeature.INSTANCE,
            TorrhusCanyonTracersFeature.INSTANCE
         };
         ITEMS = CollectionsKt.listOf(featureBases);
      listsInitialized = true;
   }
}
