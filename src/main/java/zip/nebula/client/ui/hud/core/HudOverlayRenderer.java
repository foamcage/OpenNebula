package zip.nebula.client.ui.hud.core;

import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.scene.ComposeScene;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.bridge.ComposeSceneCache;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.layout.HudOverlayLayout;
public final class HudOverlayRenderer {
   public static final HudOverlayRenderer INSTANCE = new HudOverlayRenderer();
   public static final Function2 hudRootContent = HudOverlayRenderer.OverlayBoxComposables.INSTANCE.getPrimaryComposableLambda();
   public static long totalRenderTimeNanos;

   public final ComposeScene getOrCreateScene() {
      return ComposeSceneCache.INSTANCE.getOrCreateScene(INSTANCE, true, hudRootContent);
   }

   @JvmStatic
   public static final void renderWhenHudHidden(GuiGraphicsExtractor graphics) {
      if (MinecraftAccessor.getInstance().gui.hud.isHidden()
         && HudLayoutRegistry.INSTANCE.isState()
         && !(MinecraftAccessor.getInstance().gui.screen() instanceof LevelLoadingScreen)) {
         renderHudOverlay(graphics);
      }
   }

   public final long getTotalRenderTimeNanos() {
      return totalRenderTimeNanos;
   }

   @JvmStatic
   public static final void renderHudOverlay(GuiGraphicsExtractor graphics) {
      long nowNanos = System.nanoTime();
      HudOverlayInputHandler.INSTANCE.pollDefaultBridge();
      ComposeGuiBridge.valueWithDefaults(graphics, INSTANCE, null, true, hudRootContent, 2, null);
      totalRenderTimeNanos = totalRenderTimeNanos + (System.nanoTime() - nowNanos);
   }

   public final static class OverlayBoxComposables {
      public static final HudOverlayRenderer.OverlayBoxComposables INSTANCE = new HudOverlayRenderer.OverlayBoxComposables();
      public static Function2 composableLambda = ComposableLambdaKt.composableLambdaInstance(-794402985, false, ((kotlin.jvm.functions.Function2) (composer, number) -> HudOverlayRenderer.OverlayBoxComposables.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function2 primaryComposableLambda = ComposableLambdaKt.composableLambdaInstance(1921182163, false, ((kotlin.jvm.functions.Function2) (composer, number) -> HudOverlayRenderer.OverlayBoxComposables.renderContentPrimary((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getPrimaryComposableLambda() {
         return primaryComposableLambda;
      }

      public static final Unit renderContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 6;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            int index = 112 & sizeDp << 3;
            int index2 = 896 & index << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            HudOverlayLayout.renderHudOverlay(composer, 0);
            composer.endNode();
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public static final Unit renderContentPrimary(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            NebulaTheme.provideTheme(null, null, null, composableLambda, composer, 3072, 7);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
