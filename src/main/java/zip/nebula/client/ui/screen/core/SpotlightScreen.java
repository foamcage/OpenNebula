package zip.nebula.client.ui.screen.core;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterExitTransitionKt;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.ExitTransition;
import androidx.compose.animation.core.FiniteAnimationSpec;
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
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.screen.dashboard.MacroDashboardPanel;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class SpotlightScreen extends ComposeScreen {
    public static final SpotlightScreen INSTANCE = new SpotlightScreen();

    public SpotlightScreen() {
        super("spotlight", false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    @Override
    public void renderContent(Composer composer, int changed) {
        composer = composer.startRestartGroup(1100729699);
        if (composer.shouldExecute((changed & 1) != 0, changed & 1)) {
            NebulaTheme.provideTheme(
                    null,
                    null,
                    null,
                    SpotlightScreenContent.INSTANCE.getSpotlightScreenLambda(),
                    composer,
                    3072,
                    7
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope(
                    (Function2) (c, n) -> composeContent(this, changed, (Composer) c, ((Number) n).intValue())
            );
        }
    }

    public static final Unit composeContent(SpotlightScreen screen, int idx, Composer composer, int changed) {
        screen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final class SpotlightScreenContent {
        public static final SpotlightScreenContent INSTANCE = new SpotlightScreenContent();
        public static Function2 spotlightScreenLambda = ComposableLambdaKt.composableLambdaInstance(
                1800077799,
                false,
                (Function2) (composer, changed) -> renderSpotlightOverlay((Composer) composer, ((Number) changed).intValue())
        );

        public final Function2 getSpotlightScreenLambda() {
            return spotlightScreenLambda;
        }

        private static MutableTransitionState readTransitionState(State state) {
            return (MutableTransitionState) state.getValue();
        }

        public static final int computeSlideInOffset(int fullHeight) {
            return fullHeight / 10;
        }

        public static final Unit dismissSpotlightScreen() {
            MinecraftAccessor.getInstance().gui.setScreen(null);
            return Unit.INSTANCE;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit renderSpotlightBody(
                State transitionState,
                AnimatedVisibilityScope visibilityScope,
                Composer composer,
                int changed
        ) {
            if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
                MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
                ComposeLayoutHelpers.beginLayoutNode(
                        composer,
                        boxPolicy,
                        ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1)
                );
                composer.startMovableGroup(2056072786, readTransitionState(transitionState));
                Function0 onDismiss = (Function0) ComposeStateUtils.remember(
                        composer,
                        () -> (Function0) SpotlightScreenContent::dismissSpotlightScreen
                );
                MacroDashboardPanel.renderPanel(onDismiss, composer, 6, 0);
                composer.endMovableGroup();
                composer.endNode();
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit renderSpotlightOverlay(Composer composer, int changed) {
            if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
                State transitionState = SpotlightScreen.INSTANCE.getTransitionState();
                Modifier bgMod = ComposeGraphics.backgroundDefault(
                        ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                        ComposeGraphics.colorTransparent(),
                        null,
                        2
                );
                MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
                ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, bgMod);
                EnterTransition fadeIn = ComposeInteraction.fadeIn(ComposeInteraction.tween(220, 90, null, 4), 0.0F, 2);
                FiniteAnimationSpec slideSpec = ComposeInteraction.tween(220, 90, null, 4);
                Object slideOffsetFn = composer.rememberedValue();
                if (slideOffsetFn == Composer.Companion.getEmpty()) {
                    Function1 cb = height -> computeSlideInOffset(KotlinReflectBridge.unboxInt(height));
                    composer.updateRememberedValue(cb);
                    slideOffsetFn = cb;
                }
                AnimatedVisibilityKt.AnimatedVisibility(
                        readTransitionState(transitionState),
                        null,
                        fadeIn.plus(EnterExitTransitionKt.slideInVertically(slideSpec, (Function1) slideOffsetFn)),
                        ExitTransition.Companion.getNone(),
                        null,
                        (Function3) ComposableLambdaKt.rememberComposableLambda(
                                -752742715,
                                true,
                                (Function3) (scope, innerComposer, innerChanged) -> renderSpotlightBody(
                                        transitionState,
                                        (AnimatedVisibilityScope) scope,
                                        (Composer) innerComposer,
                                        ((Number) innerChanged).intValue()
                                ),
                                composer,
                                54
                        ),
                        composer,
                        196608 | MutableTransitionState.$stable,
                        18
                );
                composer.endNode();
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
