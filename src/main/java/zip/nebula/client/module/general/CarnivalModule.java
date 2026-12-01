package zip.nebula.client.module.general;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.feature.carnival.BeachBallMacroFeature;
import zip.nebula.client.feature.carnival.CarnivalMacroFeature;
import zip.nebula.client.feature.carnival.FruitDiggingSolverFeature;
import zip.nebula.client.feature.carnival.ShinyPigMacroFeature;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class CarnivalModule extends FeatureModule {
   public static final CarnivalModule INSTANCE = new CarnivalModule();
   public static final String ICON_NAME = "ferris-wheel";
   public static final long ACCENT_COLOR = ColorKt.Color(4294934699L);
   public static List FEATURES;
   @Override
   public String getIconName() {
      return ICON_NAME;
   }

   @Override
   public List getEventListeners() {
      ensureListsInitialized();
      return FEATURES;
   }

   @Override
   public Color getAccentColor() {
      return ComposeGraphics.colorBox(this.getACCENT_COLOR());
   }

   @Override
   public List getMacros() {
      MacroBase[] macroBases = new MacroBase[3];
      macroBases[0] = CarnivalMacroFeature.INSTANCE;
      macroBases[1] = BeachBallMacroFeature.INSTANCE;
      macroBases[2] = ShinyPigMacroFeature.INSTANCE;
      return CollectionsKt.listOf(macroBases);
   }

   public CarnivalModule() {
      super("General", "Carnival", "Zombie Shootout, Catch a Fish, Fruit Digging, and Beach Ball.");
   }

   public long getACCENT_COLOR() {
      return ACCENT_COLOR;
   }

   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         FEATURES = CollectionsKt.listOf(FruitDiggingSolverFeature.INSTANCE);
      listsInitialized = true;
   }
}
