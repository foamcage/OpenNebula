package zip.nebula.client.module.mining;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.mining.powder.PowderLockPicker;
import zip.nebula.client.feature.mining.PowderMacroFeature;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class PowderModule extends FeatureModule {
   public static final PowderModule INSTANCE = new PowderModule();
   public static final String ICON_NAME = "gem";
   public static final long ACCENT_COLOR = ColorKt.Color(4294923775L);
   public static List FEATURES;
   public static List MACROS;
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
      ensureListsInitialized();
      return MACROS;
   }

   public long getACCENT_COLOR() {
      return ACCENT_COLOR;
   }

   public PowderModule() {
      super("Mining", "Powder Module", "Crystal Hollows powder grinding macro with treasure chest looting.");
   }



   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         MACROS = CollectionsKt.listOf(PowderMacroFeature.INSTANCE);
         Object[] objs = new Object[]{PowderLockPicker.INSTANCE, PowderMacroFeature.WorldChangeResetListener.INSTANCE};
         FEATURES = CollectionsKt.listOf(objs);
      listsInitialized = true;
   }
}
