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
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.hotm.HotmPlannerScreen;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerView;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.HotmPlanSettingState;
import zip.nebula.client.ui.screen.ClientGuiScreen;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class HotmPlannerOverlayContent {
    public static final HotmPlannerOverlayContent INSTANCE = new HotmPlannerOverlayContent();
    public static Function2 overlayContentLambda = ComposableLambdaKt.composableLambdaInstance(
            1880101287,
            false,
            (Function2) (composer, changed) -> renderOverlayRoot((Composer) composer, ((Number) changed).intValue())
    );

    public final Function2 getOverlayContentLambda() {
        return overlayContentLambda;
    }

    private static MutableTransitionState readTransitionState(State state) {
        return (MutableTransitionState) state.getValue();
    }

    private static HotmPlannerConfig readCustomPlan(State state) {
        return (HotmPlannerConfig) state.getValue();
    }

    public static final int computeSlideOffset(int fullHeight) {
        return fullHeight / 12;
    }

    public static final Unit returnToClientGui() {
        MinecraftAccessor.getInstance().gui.setScreen(ClientGuiScreen.INSTANCE);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderAnimatedPlanEditor(
            HotmPlanSettingState settingState,
            State planState,
            AnimatedVisibilityScope visibilityScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            composer.startMovableGroup(1096267364, HotmPlannerScreen.getCounterState().getIntValue());
            HotmPlannerConfig planConfig = readCustomPlan(planState);
            boolean settingChanged = composer.changedInstance(settingState);
            Object onUpdate = composer.rememberedValue();
            if (settingChanged || onUpdate == Composer.Companion.getEmpty()) {
                Function1 cb = updated -> {
                    settingState.updateValue((HotmPlannerConfig) updated);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cb);
                onUpdate = cb;
            }
            boolean saveChanged = composer.changedInstance(settingState);
            Object onSave = ComposeStateUtils.remember(
                    composer,
                    saveChanged,
                    () -> (Function1) (updated -> {
                        settingState.updateValue((HotmPlannerConfig) updated);
                        return Unit.INSTANCE;
                    })
            );
            Object onClose = ComposeStateUtils.remember(
                    composer,
                    () -> (Function0) HotmPlannerOverlayContent::returnToClientGui
            );
            HotmTreePlannerView.renderSectionEntry(
                    planConfig,
                    (Function1) onUpdate,
                    (Function1) onSave,
                    (Function0) onClose,
                    composer,
                    3072 | HotmPlannerConfig.COMPOSE_STABILITY
            );
            composer.endMovableGroup();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderOverlayRoot(Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            State transitionState = HotmPlannerScreen.INSTANCE.getTransitionState();
            HotmPlanSettingState settingState = (HotmPlanSettingState) HotmPlannerScreen.getUiState().getValue();
            if (settingState == null) {
                return Unit.INSTANCE;
            }
            State planState = settingState.observeAsState(composer, HotmPlanSettingState.COMPOSE_STABILITY);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(
                    composer,
                    boxPolicy,
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1)
            );
            EnterTransition fadeIn = ComposeInteraction.fadeIn(ComposeInteraction.tween(220, 90, null, 4), 0.0F, 2);
            FiniteAnimationSpec slideSpec = ComposeInteraction.tween(220, 90, null, 4);
            Object slideOffsetFn = ComposeStateUtils.remember(
                    composer,
                    () -> (Function1) (height -> computeSlideOffset(KotlinReflectBridge.unboxInt(height)))
            );
            EnterTransition enter = fadeIn.plus(
                    EnterExitTransitionKt.slideInVertically(slideSpec, (Function1) slideOffsetFn)
            );
            AnimatedVisibilityKt.AnimatedVisibility(
                    readTransitionState(transitionState),
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                    enter,
                    ExitTransition.Companion.getNone(),
                    null,
                    (Function3) ComposableLambdaKt.rememberComposableLambda(
                            -910590075,
                            true,
                            (Function3) (scope, innerComposer, innerChanged) -> renderAnimatedPlanEditor(
                                    settingState,
                                    planState,
                                    (AnimatedVisibilityScope) scope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    196656 | MutableTransitionState.$stable,
                    16
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
