package zip.nebula.client.ui.screen.core;

import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.SizeKt;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.ui.theme.ThemeColors;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class SplashLoadingOverlayContent {
   public static final SplashLoadingOverlayContent INSTANCE = new SplashLoadingOverlayContent();
   public static Function3 splashOverlayLambda = ComposableLambdaKt.composableLambdaInstance(530886454, false, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> SplashLoadingOverlayContent.renderSplashOverlay((androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

   public final Function3 getSplashOverlayLambda() {
      return splashOverlayLambda;
   }

   public static final Unit renderSplashOverlay(AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
         Alignment center = Alignment.Companion.getCenter();
         byte sizeDp = 54;
         boolean flag = false;
         MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, flag);
         int index = 112 & sizeDp << 3;
         int index2 = 896 & index << 6;
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
         Horizontal centerHorizontally = Alignment.Companion.getCenterHorizontally();
         byte sizeDp2 = 32;
         Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp2));
         short mask = 432;
         Modifier Companion = Modifier.Companion;
         MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, centerHorizontally, composer, 14 & mask >> 3 | 112 & mask >> 3);
         int index3 = 112 & mask << 3;
         int index4 = 896 & index3 << 6;
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, Companion);
         MainMenuOverlayUi.renderSection(null, composer, 0, 1);
         Modifier Companion2 = Modifier.Companion;
         short mask2 = 300;
         Companion2 = ComposeLayout.width(Companion2, ComposeUnits.dp((float)mask2));
         byte sizeDp3 = 10;
         Modifier modifier4 = ComposeGraphics.background(ComposeLayout.height(Companion2, ComposeUnits.dp((float)sizeDp3)), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.3F), RoundedCornerShapeKt.getCircleShape());
         byte sizeDp4 = 0;
         Alignment topStart = Alignment.Companion.getTopStart();
         boolean matched = false;
         MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
         int index5 = 112 & sizeDp4 << 3;
         int index6 = 896 & index5 << 6;
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy3, modifier4);
         BoxKt.Box(
            ComposeGraphics.background(SizeKt.fillMaxWidth(
                  ComposeLayout.fillMaxHeight(Modifier.Companion, 0.0F, 1), NebulaLoadingOverlay.COMPANION.getProgress()
               ), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.9F), RoundedCornerShapeKt.getCircleShape()),
            composer,
            0
         );
         composer.endNode();
         composer.endNode();
         composer.endNode();
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }
}
