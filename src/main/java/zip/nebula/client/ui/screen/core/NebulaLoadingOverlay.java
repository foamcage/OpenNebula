package zip.nebula.client.ui.screen.core;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.mojang.blaze3d.platform.Window;
import java.util.Optional;
import java.util.function.Consumer;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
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
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.screen.settings.NebulaMenuBackground;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class NebulaLoadingOverlay extends LoadingOverlay {
    public static final Companion COMPANION = new Companion(null);
    public static final MutableState PROGRESS_STATE = ComposeStateUtils.mutableStateOf(0.0F);

    public final Minecraft minecraft;
    public final ReloadInstance reload;
    public final Consumer onFinish;
    public final boolean fadeIn;
    public float smoothedProgress;
    public long fadeOutStartMs;
    public long fadeInStartMs;

    public NebulaLoadingOverlay(Minecraft minecraft, ReloadInstance reload, Consumer onFinish, boolean fadeIn) {
        super(minecraft, reload, onFinish, fadeIn);
        this.minecraft = minecraft;
        this.reload = reload;
        this.onFinish = onFinish;
        this.fadeIn = fadeIn;
        this.fadeOutStartMs = -1L;
        this.fadeInStartMs = -1L;
    }

    public static final MutableState getPROGRESS_STATE() {
        return PROGRESS_STATE;
    }

    @Override
    public boolean isPausing() {
        return true;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        long nowMs = Util.getMillis();
        if (this.fadeIn && this.fadeInStartMs == -1L) {
            this.fadeInStartMs = nowMs;
        }
        float fadeOutElapsed = this.fadeOutStartMs > -1L ? (float) (nowMs - this.fadeOutStartMs) / 1000.0F : -1.0F;
        float actualProgress = this.reload.getActualProgress();
        this.smoothedProgress = Mth.clamp(this.smoothedProgress * 0.95F + actualProgress * 0.050000012F, 0.0F, 1.0F);
        COMPANION.setProgress(this.smoothedProgress);
        NebulaMenuBackground.INSTANCE.processGuiGraphics(graphics, true);
        ComposeGuiBridge.valueWithDefaults(
                graphics,
                COMPANION,
                null,
                false,
                ComposableSingletons.INSTANCE.getThemedRootLambda(),
                6,
                null
        );
        if (fadeOutElapsed >= 0.25F) {
            ComposeSceneCache.INSTANCE.releaseScene(COMPANION);
            this.minecraft.gui.setOverlay(null);
        }
    }

    @Override
    public void tick() {
        if (this.fadeOutStartMs != -1L || !this.reload.isDone() || this.smoothedProgress < 0.99F) {
            return;
        }
        try {
            this.reload.checkExceptions();
            this.onFinish.accept(Optional.empty());
        } catch (Throwable throwable) {
            this.onFinish.accept(Optional.of(throwable));
        }
        this.fadeOutStartMs = Util.getMillis();
        Screen currentScreen = this.minecraft.gui.screen();
        if (currentScreen != null) {
            Window window = this.minecraft.getWindow();
            currentScreen.init(window.getGuiScaledWidth(), window.getGuiScaledHeight());
        }
    }

    public static final class Companion {
        public Companion() {
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public final void setProgress(float progress) {
            NebulaLoadingOverlay.getPROGRESS_STATE().setValue(progress);
        }

        public final float getProgress() {
            State state = NebulaLoadingOverlay.getPROGRESS_STATE();
            return KotlinReflectBridge.unboxFloat(state.getValue());
        }
    }

    public static final class ComposableSingletons {
        public static final ComposableSingletons INSTANCE = new ComposableSingletons();
        public static Function2 screenContentLambda = ComposableLambdaKt.composableLambdaInstance(
                -1719024107,
                false,
                (Function2) (composer, changed) -> renderScreenContent((Composer) composer, ((Number) changed).intValue())
        );
        public static Function2 themedRootLambda = ComposableLambdaKt.composableLambdaInstance(
                631019153,
                false,
                (Function2) (composer, changed) -> renderThemedRoot((Composer) composer, ((Number) changed).intValue())
        );

        public final Function2 getThemedRootLambda() {
            return themedRootLambda;
        }

        public static final Unit renderThemedRoot(Composer composer, int changed) {
            if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
                NebulaTheme.provideTheme(null, null, null, screenContentLambda, composer, 3072, 7);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public static final Unit renderScreenContent(Composer composer, int changed) {
            if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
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

        private static boolean readVisibilityState(State state) {
            return (Boolean) state.getValue();
        }

        public static final Unit recomposeSplashOverlay(int idx, Composer composer, int changed) {
            renderSplashLoadingOverlay(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
            return Unit.INSTANCE;
        }

        public static final void renderSplashLoadingOverlay(Composer composer, int changed) {
            composer = composer.startRestartGroup(355073630);
            if (composer.shouldExecute(changed != 0, changed & 1)) {
                State visibleState = (State) ComposeStateUtils.remember(
                        composer,
                        () -> SnapshotStateKt.derivedStateOf((Function0) SplashLoadingOverlay::isLoadingInProgress)
                );
                AnimatedVisibilityKt.AnimatedVisibility(
                        readVisibilityState(visibleState),
                        null,
                        null,
                        ComposeInteraction.fadeOut(null, 0.0F, 3),
                        null,
                        SplashLoadingOverlayContent.INSTANCE.getSplashOverlayLambda(),
                        composer,
                        199680,
                        22
                );
            } else {
                composer.skipToGroupEnd();
            }
            ScopeUpdateScope scope = composer.endRestartGroup();
            if (scope != null) {
                scope.updateScope(
                        (Function2) (c, n) -> recomposeSplashOverlay(changed, (Composer) c, ((Number) n).intValue())
                );
            }
        }
    }
}
