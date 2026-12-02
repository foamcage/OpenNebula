package zip.nebula.client.ui.screen.core;

import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.animation.ContentTransform;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.ExitTransition;
import androidx.compose.animation.core.AnimationSpecKt;
import androidx.compose.animation.core.CubicBezierEasing;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.ProvidedValue;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.GuiNavigationLocals;
import zip.nebula.client.ui.compose.runtime.NavController;
import zip.nebula.client.ui.compose.runtime.NavGraph;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class NavigationTransitionHost {
    public static final CubicBezierEasing TRANSITION_EASING = new CubicBezierEasing(0.4F, 0.0F, 0.2F, 1.0F);

    private NavigationTransitionHost() {
    }

    private static int dirtyControllerBit(Composer composer, NavController controller, int changed) {
        boolean isChanged = (changed & 8) == 0 ? composer.changed(controller) : composer.changedInstance(controller);
        return isChanged ? 4 : 2;
    }

    private static EnterTransition createDefaultEnterTransition() {
        return ComposeInteraction.fadeIn(AnimationSpecKt.tween(400, 100, TRANSITION_EASING), 0.0F, 2)
                .plus(
                        ComposeUiReflectBridge.EnterExitTransitionKt_scaleIn_L8ZKh_E$default(
                                AnimationSpecKt.tween(400, 100, TRANSITION_EASING),
                                0.95F,
                                0L,
                                4,
                                null
                        )
                );
    }

    private static ExitTransition createDefaultExitTransition() {
        return ComposeInteraction.fadeOut(ComposeInteraction.tween(250, 0, TRANSITION_EASING, 2), 0.0F, 2)
                .plus(
                        ComposeUiReflectBridge.EnterExitTransitionKt_scaleOut_L8ZKh_E$default(
                                ComposeInteraction.tween(250, 0, TRANSITION_EASING, 2),
                                0.98F,
                                0L,
                                4,
                                null
                        )
                );
    }

    public static final String resolveText() {
        return "";
    }

    public static final ContentTransform resolveContentTransform(
            EnterTransition sameRouteEnter,
            ExitTransition sameRouteExit,
            EnterTransition changeRouteEnter,
            ExitTransition changeRouteExit,
            AnimatedContentTransitionScope transitionScope
    ) {
        if (Objects.equals(transitionScope.getTargetState(), transitionScope.getInitialState())) {
            return AnimatedContentKt.togetherWith(sameRouteEnter, sameRouteExit);
        }
        return AnimatedContentKt.togetherWith(changeRouteEnter, changeRouteExit);
    }

    public static final void renderSection(
            NavController navController,
            Modifier modifier,
            Function0 searchQueryProvider,
            EnterTransition enterTransition,
            ExitTransition exitTransition,
            EnterTransition popEnterTransition,
            ExitTransition popExitTransition,
            Function1 routeBuilderCallback,
            Composer composer,
            int changed,
            int defaultFlags
    ) {
        composer = composer.startRestartGroup(-298001125);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | dirtyControllerBit(composer, navController, changed);
        }
        if ((defaultFlags & 2) != 0) {
            dirty |= 48;
        } else if ((changed & 48) == 0) {
            dirty |= composer.changed(modifier) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            dirty |= 384;
        } else if ((changed & 384) == 0) {
            dirty |= composer.changedInstance(searchQueryProvider) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            dirty |= (defaultFlags & 8) == 0 && composer.changed(enterTransition) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            dirty |= (defaultFlags & 16) == 0 && composer.changed(exitTransition) ? 16384 : 8192;
        }
        if ((changed & 196608) == 0) {
            dirty |= (defaultFlags & 32) == 0 && composer.changed(popEnterTransition) ? 131072 : 65536;
        }
        if ((changed & 1572864) == 0) {
            dirty |= (defaultFlags & 64) == 0 && composer.changed(popExitTransition) ? 1048576 : 524288;
        }
        if ((changed & 12582912) == 0) {
            dirty |= composer.changedInstance(routeBuilderCallback) ? 8388608 : 4194304;
        }
        if (composer.shouldExecute((dirty & 4793491) != 4793490, dirty & 1)) {
            composer.startDefaults();
            if ((changed & 1) != 0 && !composer.getDefaultsInvalid()) {
                composer.skipToGroupEnd();
                if ((defaultFlags & 8) != 0) {
                    dirty &= -7169;
                }
                if ((defaultFlags & 16) != 0) {
                    dirty &= -57345;
                }
                if ((defaultFlags & 32) != 0) {
                    dirty &= -458753;
                }
                if ((defaultFlags & 64) != 0) {
                    dirty &= -3670017;
                }
            } else {
                if ((defaultFlags & 2) != 0) {
                    modifier = Modifier.Companion;
                }
                if ((defaultFlags & 4) != 0) {
                    searchQueryProvider = (Function0) ComposeStateUtils.remember(
                            composer,
                            () -> (Function0) NavigationTransitionHost::resolveText
                    );
                }
                if ((defaultFlags & 8) != 0) {
                    enterTransition = createDefaultEnterTransition();
                    dirty &= -7169;
                }
                if ((defaultFlags & 16) != 0) {
                    exitTransition = createDefaultExitTransition();
                    dirty &= -57345;
                }
                if ((defaultFlags & 32) != 0) {
                    popEnterTransition = createDefaultEnterTransition();
                    dirty &= -458753;
                }
                if ((defaultFlags & 64) != 0) {
                    popExitTransition = createDefaultExitTransition();
                    dirty &= -3670017;
                }
            }
            composer.endDefaults();
            Object rememberedGraph = composer.rememberedValue();
            if (rememberedGraph == Composer.Companion.getEmpty()) {
                NavigationRouteBuilder builder = new NavigationRouteBuilder();
                routeBuilderCallback.invoke(builder);
                NavGraph built = builder.buildGraph();
                composer.updateRememberedValue(built);
                rememberedGraph = built;
            }
            NavGraph navGraph = (NavGraph) rememberedGraph;
            State currentRoute = navController.getCurrentRoute();
            ProvidedValue[] locals = new ProvidedValue[]{
                    LocalNavController.getCOMPOSITION_LOCAL().provides(navController),
                    GuiNavigationLocals.getLOCAL_SEARCH_QUERY().provides(searchQueryProvider.invoke())
            };
            Modifier capturedMod = modifier;
            EnterTransition capturedPopEnter = popEnterTransition;
            ExitTransition capturedPopExit = popExitTransition;
            EnterTransition capturedEnter = enterTransition;
            ExitTransition capturedExit = exitTransition;
            CompositionLocalKt.CompositionLocalProvider(
                    locals,
                    (Function2) ComposableLambdaKt.rememberComposableLambda(
                            705998939,
                            true,
                            (Function2) (innerComposer, innerChanged) -> renderContent(
                                    capturedMod,
                                    capturedPopEnter,
                                    capturedPopExit,
                                    capturedEnter,
                                    capturedExit,
                                    currentRoute,
                                    navGraph,
                                    (Composer) innerComposer,
                                    KotlinReflectBridge.unboxInt(innerChanged)
                            ),
                            composer,
                            54
                    ),
                    composer,
                    48
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            Modifier finalModifier = modifier;
            Function0 finalQueryProvider = searchQueryProvider;
            EnterTransition finalEnter = enterTransition;
            ExitTransition finalExit = exitTransition;
            EnterTransition finalPopEnter = popEnterTransition;
            ExitTransition finalPopExit = popExitTransition;
            scope.updateScope(
                    (Function2) (c, n) -> renderContent(
                            navController,
                            finalModifier,
                            finalQueryProvider,
                            finalEnter,
                            finalExit,
                            finalPopEnter,
                            finalPopExit,
                            routeBuilderCallback,
                            changed,
                            defaultFlags,
                            (Composer) c,
                            ((Number) n).intValue()
                    )
            );
        }
    }

    public static final Unit renderContent(
            NavController navController,
            Modifier modifier,
            Function0 searchQueryProvider,
            EnterTransition enterTransition,
            ExitTransition exitTransition,
            EnterTransition popEnterTransition,
            ExitTransition popExitTransition,
            Function1 routeBuilderCallback,
            int idx,
            int defaultFlags,
            Composer composer,
            int changed
    ) {
        renderSection(
                navController,
                modifier,
                searchQueryProvider,
                enterTransition,
                exitTransition,
                popEnterTransition,
                popExitTransition,
                routeBuilderCallback,
                composer,
                RecomposeScopeImplKt.updateChangedFlags(idx | 1),
                defaultFlags
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
            Modifier modifier,
            EnterTransition sameEnter,
            ExitTransition sameExit,
            EnterTransition changeEnter,
            ExitTransition changeExit,
            State routeState,
            NavGraph navGraph,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, modifier);
            String currentRoute = (String) routeState.getValue();
            boolean transformChanged = composer.changed(sameEnter)
                    | composer.changed(sameExit)
                    | composer.changed(changeEnter)
                    | composer.changed(changeExit);
            Object rememberedTransform = composer.rememberedValue();
            if (transformChanged || rememberedTransform == Composer.Companion.getEmpty()) {
                Function1 cb = scope -> resolveContentTransform(
                        sameEnter,
                        sameExit,
                        changeEnter,
                        changeExit,
                        (AnimatedContentTransitionScope) scope
                );
                composer.updateRememberedValue(cb);
                rememberedTransform = cb;
            }
            AnimatedContentKt.AnimatedContent(
                    currentRoute,
                    null,
                    (Function1) rememberedTransform,
                    null,
                    "navigation_animation",
                    null,
                    (Function4) ComposableLambdaKt.rememberComposableLambda(
                            -1517478485,
                            true,
                            (Function4) (contentScope, route, innerComposer, innerChanged) -> renderContent(
                                    navGraph,
                                    (AnimatedContentScope) contentScope,
                                    (String) route,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    1597440,
                    42
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
            NavGraph navGraph,
            AnimatedContentScope contentScope,
            String route,
            Composer composer,
            int changed
    ) {
        int dirty = changed;
        if ((changed & 48) == 0) {
            dirty = changed | (composer.changed(route) ? 32 : 16);
        }
        if (composer.shouldExecute((dirty & 145) != 144, dirty & 1)) {
            Function2 destination = navGraph.getDestination(route);
            if (destination == null) {
                composer.startReplaceGroup(1624261902);
                composer.endReplaceGroup();
                composer.startReplaceGroup(1992058577);
                MeasurePolicy emptyBox = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
                ComposeLayoutHelpers.beginLayoutNode(composer, emptyBox, Modifier.Companion);
                composer.endNode();
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1992058195);
                destination.invoke(composer, 0);
                composer.endReplaceGroup();
                composer.startReplaceGroup(1992057461);
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
