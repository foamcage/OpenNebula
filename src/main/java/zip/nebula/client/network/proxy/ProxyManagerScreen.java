package zip.nebula.client.network.proxy;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.ExitTransition;
import androidx.compose.animation.core.EasingFunctionsKt;
import androidx.compose.animation.core.MutableTransitionState;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.screen.core.ComposeScreen;
import zip.nebula.client.ui.screen.settings.NebulaMenuBackground;
import zip.nebula.client.ui.screen.settings.ProxyManagerPanel;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class ProxyManagerScreen extends ComposeScreen {
    public static final ProxyManagerScreen INSTANCE = new ProxyManagerScreen();
    public static Screen parentScreen;

    public ProxyManagerScreen() {
        super("Proxy Manager", false);
    }

    public final void openParentScreen(Screen screen) {
        parentScreen = screen;
        MinecraftAccessor.getInstance().gui.setScreen(this);
    }

    public static void invokeWithDefaults(
        ProxyManagerScreen proxyManagerScreen,
        Screen screen,
        int idx,
        Object obj
    ) {
        Screen effectiveScreen = (idx & 1) != 0 ? null : screen;
        proxyManagerScreen.openParentScreen(effectiveScreen);
    }

    @Override
    public void renderBackground(GuiGraphicsExtractor graphics) {
        NebulaMenuBackground.invokeWithDefaults(NebulaMenuBackground.INSTANCE, graphics, false, 2, null);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    @Override
    @SuppressWarnings("unchecked")
    public void renderContent(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(807688918);
        if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
            NebulaTheme.provideTheme(
                null,
                null,
                null,
                OverlayContent.INSTANCE.getRootContentLambda(),
                composer2,
                3072,
                7
            );
        } else {
            composer2.skipToGroupEnd();
        }

        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> renderContent(
                    this,
                    idx,
                    (Composer) composer,
                    ((Number) number).intValue()
                )
            );
        }
    }

    @Override
    public void onClose() {
        ProxyStore.INSTANCE.updateStateSecondary();
        Screen screen = parentScreen;
        parentScreen = null;
        if (screen != null) {
            MinecraftAccessor.getInstance().gui.setScreen(screen);
        } else {
            super.onClose();
        }
    }

    public static final Unit renderContent(
        ProxyManagerScreen proxyManagerScreen,
        int idx,
        Composer composer,
        int changed
    ) {
        proxyManagerScreen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final class OverlayContent {
        public static final OverlayContent INSTANCE = new OverlayContent();
        public static Function2 rootContentLambda = ComposableLambdaKt.composableLambdaInstance(
            -1815546278,
            false,
            (Function2) (composer, number) -> renderRootOverlay(
                (Composer) composer,
                ((Number) number).intValue()
            )
        );

        public final Function2 getRootContentLambda() {
            return rootContentLambda;
        }

        private static MutableTransitionState readVisibilityState(State state) {
            return (MutableTransitionState) state.getValue();
        }

        public static final int computeSlideInOffset(int idx) {
            return idx / 21;
        }

        public static final Unit closeProxyManager() {
            ProxyManagerScreen.INSTANCE.onClose();
            return Unit.INSTANCE;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        @SuppressWarnings("unchecked")
        public static final Unit renderAnimatedModal(
            State state,
            AnimatedVisibilityScope animatedVisibilityScope,
            Composer composer,
            int idx
        ) {
            if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
                composer.startMovableGroup(-203241082, readVisibilityState(state));
                Object remembered = ComposeStateUtils.remember(
                    composer,
                    () -> (Function0) OverlayContent::closeProxyManager
                );
                ProxyManagerPanel.renderPanelSecondary((Function0) remembered, composer, 6);
                composer.endMovableGroup();
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        @SuppressWarnings("unchecked")
        public static final Unit renderRootOverlay(Composer composer2, int idx) {
            if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
                State transitionState = ProxyManagerScreen.INSTANCE.getTransitionState();
                Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);

                MutableTransitionState visibilityState = readVisibilityState(transitionState);
                EnterTransition fadeEnter = ComposeInteraction.fadeIn(
                    ComposeInteraction.tween(250, 0, EasingFunctionsKt.getEaseOut(), 2),
                    0.0F,
                    2
                );
                Object cachedOffset = composer2.rememberedValue();
                if (cachedOffset == Composer.Companion.getEmpty()) {
                    Function1 callback = number -> computeSlideInOffset(KotlinReflectBridge.unboxInt(number));
                    composer2.updateRememberedValue(callback);
                    cachedOffset = callback;
                }

                EnterTransition combinedEnter = fadeEnter.plus(
                    ComposeUiReflectBridge.EnterExitTransitionKt_slideInVertically$default(
                        null,
                        (Function1) cachedOffset,
                        1,
                        null
                    )
                );
                Function3 modalLambda = ComposableLambdaKt.rememberComposableLambda(
                    -1439316040,
                    true,
                    (Function3) (scope, composer, number) -> renderAnimatedModal(
                        transitionState,
                        (AnimatedVisibilityScope) scope,
                        (Composer) composer,
                        ((Number) number).intValue()
                    ),
                    composer2,
                    54
                );
                AnimatedVisibilityKt.AnimatedVisibility(
                    visibilityState,
                    null,
                    combinedEnter,
                    ExitTransition.Companion.getNone(),
                    null,
                    modalLambda,
                    composer2,
                    196608 | MutableTransitionState.$stable,
                    18
                );
                composer2.endNode();
            } else {
                composer2.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
