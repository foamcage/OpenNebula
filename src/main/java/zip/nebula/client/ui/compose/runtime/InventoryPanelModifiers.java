package zip.nebula.client.ui.compose.runtime;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.ui.Modifier;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.BlurContainers;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class InventoryPanelModifiers {
   @Composable
   public static final Modifier inventoryPanelBackground(Modifier modifier, float floatVal, Composer composer, int idx) {
      composer.startReplaceGroup(-1830025863);
      RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(floatVal);
      if (!CustomInventoryFeature.INSTANCE.isReadyPrimary()) {
         composer.startReplaceGroup(2014500993);
         byte sizeDp = 8;
         Modifier modifier2 = ComposeGraphics.background(ComposeUiReflectBridge.ShadowKt_shadow_s4CzXII$default(modifier, ComposeUnits.dp((float)sizeDp), roundedCornerShape, false, 0L, 0L, 28, null), ThemeColors.INSTANCE.background(composer, 6), roundedCornerShape);
         composer.endReplaceGroup();
         composer.endReplaceGroup();
         return modifier2;
      } else {
         composer.startReplaceGroup(2014570185);
         composer.endReplaceGroup();
         Modifier modifier3 = ComposeGraphics.background(BlurContainers.backdropBlur(modifier, floatVal, 20.0F), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer, 6), CustomInventoryFeature.INSTANCE.getRatio()), roundedCornerShape);
         composer.endReplaceGroup();
         return modifier3;
      }
   }
}
