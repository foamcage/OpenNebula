package zip.nebula.client.module.skills;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.qol.AutoExperimentFeature;
import zip.nebula.client.module.FeatureModule;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class EnchantingModule extends FeatureModule {
   public static final EnchantingModule INSTANCE = new EnchantingModule();
   public static final String BOOK_OPEN_LABEL = "book-open";
   public static final long timestamp = ColorKt.Color(4293425657L);

   public long getTimestamp() {
      return timestamp;
   }

   @Override
   public String getIconName() {
      return BOOK_OPEN_LABEL;
   }

   @Override
   public Color getAccentColor() {
      return ComposeGraphics.colorBox(this.getTimestamp());
   }

   @Override
   public List getMacros() {
      return CollectionsKt.listOf(AutoExperimentFeature.INSTANCE);
   }

   public EnchantingModule() {
      super("Skills", "Enchanting", "Chronomatron, Ultrasequencer and Superpairs solver for the Experimentation Table.");
   }
}
