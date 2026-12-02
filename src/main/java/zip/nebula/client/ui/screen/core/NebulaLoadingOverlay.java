package zip.nebula.client.ui.screen.core;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.mojang.blaze3d.platform.Window;
import java.util.Optional;
import java.util.function.Consumer;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.bridge.ComposeSceneCache;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.screen.settings.NebulaMenuBackground;
public final class NebulaLoadingOverlay extends LoadingOverlay {
   public static final NebulaLoadingOverlay.Companion COMPANION = new NebulaLoadingOverlay.Companion(null);
   public final Minecraft minecraft;
   public final ReloadInstance reload;
   public final Consumer onFinish;
   public final boolean fadeIn;
   public float smoothedProgress;
   public long fadeOutStartMs;
   public long fadeInStartMs;
   public static final MutableState PROGRESS_STATE = ComposeStateUtils.mutableStateOf(0.0F);

   public static final MutableState getPROGRESS_STATE() {
      return PROGRESS_STATE;
   }

   @Override
   public void extractRenderState(GuiGraphicsExtractor graphics, int idx, int index, float floatVal) {
      long millis = Util.getMillis();
      if (this.fadeIn && this.fadeInStartMs == -1L) {
         this.fadeInStartMs = millis;
      }

      float amount = this.fadeOutStartMs > -1L ? (float)(millis - this.fadeOutStartMs) / 1000.0F : -1.0F;
      float actualProgress = this.reload.getActualProgress();
      this.smoothedProgress = Mth.clamp(this.smoothedProgress * 0.95F + actualProgress * 0.050000012F, 0.0F, 1.0F);
      COMPANION.setProgress(this.smoothedProgress);
      NebulaMenuBackground.INSTANCE.processGuiGraphics(graphics, true);
      ComposeGuiBridge.valueWithDefaults(graphics, COMPANION, null, false, NebulaLoadingOverlay.ComposableSingletons.INSTANCE.getThemedRootLambda(), 6, null);
      if (amount >= 0.25F) {
         ComposeSceneCache.INSTANCE.releaseScene(COMPANION);
         this.minecraft.gui.setOverlay(null);
      }
   }

   @Override
   public boolean isPausing() {
      return true;
   }

   public NebulaLoadingOverlay(Minecraft minecraft2, ReloadInstance reload2, Consumer onFinish2, boolean fadeIn2) {
      super(minecraft2, reload2, onFinish2, fadeIn2);
      this.minecraft = minecraft2;
      this.reload = reload2;
      this.onFinish = onFinish2;
      this.fadeIn = fadeIn2;
      this.fadeOutStartMs = -1L;
      this.fadeInStartMs = -1L;
   }

   @Override
   public void tick() {
      if (this.fadeOutStartMs == -1L && this.reload.isDone() && this.smoothedProgress >= 0.99F) {
         try {
            this.reload.checkExceptions();
            this.onFinish.accept(Optional.empty());
         } catch (Throwable throwable) {
            this.onFinish.accept(Optional.of(throwable));
         }

         this.fadeOutStartMs = Util.getMillis();
         Screen screen = this.minecraft.gui.screen();
         if (screen != null) {
            Screen screen2 = screen;
            Window window = this.minecraft.getWindow();
            screen2.init(window.getGuiScaledWidth(), window.getGuiScaledHeight());
         }
      }
   }

   public static final class Companion {
      public final void setProgress(float floatVal) {
         MutableState progress_state = NebulaLoadingOverlay.getPROGRESS_STATE();
         Float amount = floatVal;
         progress_state.setValue(amount);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }

      public final float getProgress() {
         androidx.compose.runtime.State progress_state = NebulaLoadingOverlay.getPROGRESS_STATE();
         return KotlinReflectBridge.unboxFloat(progress_state.getValue());
      }
   }

   public final static class ComposableSingletons {
      public static final NebulaLoadingOverlay.ComposableSingletons INSTANCE = new NebulaLoadingOverlay.ComposableSingletons();
      public static Function2 screenContentLambda = ComposableLambdaKt.composableLambdaInstance(-1719024107, false, ((kotlin.jvm.functions.Function2) (composer, number) -> NebulaLoadingOverlay.ComposableSingletons.renderScreenContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function2 themedRootLambda = ComposableLambdaKt.composableLambdaInstance(631019153, false, ((kotlin.jvm.functions.Function2) (composer, number) -> NebulaLoadingOverlay.ComposableSingletons.renderThemedRoot((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getThemedRootLambda() {
         return themedRootLambda;
      }

      public static final Unit renderThemedRoot(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            NebulaTheme.provideTheme(null, null, null, screenContentLambda, composer, 3072, 7);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public static final Unit renderScreenContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            SplashLoadingOverlay.renderSplashLoadingOverlay(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }

    public static final class SplashLoadingOverlay {
       public static final boolean isLoadingInProgress() {
          return NebulaLoadingOverlay.COMPANION.getProgress() < 0.97F;
       }

       private static final boolean readVisibilityState(androidx.compose.runtime.State state) {
          return (Boolean)state.getValue();
       }

       public static final Unit recomposeSplashOverlay(int idx, Composer composer, int changed) {
          renderSplashLoadingOverlay(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }

       public static final void renderSplashLoadingOverlay(Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(355073630);
          if (composer2.shouldExecute(idx != 0, idx & 1)) {
             Object remembered = ComposeStateUtils.remember(composer2, () -> SnapshotStateKt.derivedStateOf(((kotlin.jvm.functions.Function0) SplashLoadingOverlay::isLoadingInProgress)));

             androidx.compose.runtime.State state2 = (androidx.compose.runtime.State)remembered;
             AnimatedVisibilityKt.AnimatedVisibility(
                readVisibilityState(state2),
                null,
                null,
                ComposeInteraction.fadeOut(null, 0.0F, 3),
                null,
                SplashLoadingOverlayContent.INSTANCE.getSplashOverlayLambda(),
                composer2,
                199680,
                22
             );
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SplashLoadingOverlay.recomposeSplashOverlay(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }
    }
}
