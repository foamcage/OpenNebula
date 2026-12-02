package zip.nebula.client.ui.hud.overlay;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterExitTransitionKt;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.core.FiniteAnimationSpec;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.material3.MaterialTheme;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.BlurContainers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class NotificationOverlayKt {

    private static int dirtyFlag(Composer composer, int flags, int stabilityMask, Object value, int trueBit, int falseBit) {
        boolean changed = (flags & stabilityMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderNotificationOverlay(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1083332027);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Modifier boxMod = ComposeLayout.paddingAll(
                ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(16.0F)
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getBottomEnd(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, boxMod);
            Modifier colMod = ComposeLayout.fillMaxHeight(Modifier.Companion, 0.0F, 1);
            Horizontal endAlign = Alignment.Companion.getEnd();
            Vertical bottomSpaced = ComposeUiReflectBridge.Arrangement_spacedBy_D5KLDUw(
                Arrangement.INSTANCE, ComposeUnits.dp(8.0F), Alignment.Companion.getBottom()
            );
            Object cachedListBuilder = composer2.rememberedValue();
            if (cachedListBuilder == Composer.Companion.getEmpty()) {
                cachedListBuilder = (Function1) scope -> populateNotificationItems((LazyListScope) scope);
                composer2.updateRememberedValue(cachedListBuilder);
            }
            LazyDslKt.LazyColumn(
                colMod,
                (LazyListState) null,
                (PaddingValues) null,
                false,
                bottomSpaced,
                endAlign,
                (FlingBehavior) null,
                false,
                (OverscrollEffect) null,
                (LazyLayoutCacheWindow) null,
                (Function1) cachedListBuilder,
                composer2,
                221190,
                6,
                974
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> recomposeNotificationOverlay(
                idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderNotificationToast(
        ToastNotification toastNotification,
        Function0 action,
        Modifier modifier,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(825361948);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyFlag(composer2, idx, 8, toastNotification, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            MutableState visibleState = (MutableState) ComposeStateUtils.remember(
                composer2, () -> ComposeStateUtils.mutableStateOf(false)
            );
            float cornerDp = ComposeUnits.dp(6.0F);
            boolean coroutineDirty = ((index & 14) == 4
                || ((index & 8) != 0 && composer2.changedInstance(toastNotification)))
                | ((index & 112) == 32);
            Function2 autoDismiss = (Function2) ComposeStateUtils.remember(
                composer2,
                coroutineDirty,
                () -> new NotificationAutoDismissCoroutine(toastNotification, action, visibleState, null)
            );
            EffectsKt.LaunchedEffect(toastNotification.getId(), autoDismiss, composer2, 0);
            boolean visible = isToastVisible(visibleState);
            FiniteAnimationSpec enterSpec = ComposeUiReflectBridge.AnimationSpecKt_spring$default(
                1.0F, 200.0F, null, 4, null
            );
            Object cachedInOffset = composer2.rememberedValue();
            if (cachedInOffset == Composer.Companion.getEmpty()) {
                cachedInOffset = (Function1) number -> slideInInitialOffset(KotlinReflectBridge.unboxInt(number));
                composer2.updateRememberedValue(cachedInOffset);
            }
            EnterTransition enterTransition = EnterExitTransitionKt.slideInHorizontally(
                enterSpec, (Function1) cachedInOffset
            );
            FiniteAnimationSpec exitSpec = ComposeInteraction.tween(200, 0, null, 6);
            Function1 exitOffset = (Function1) ComposeStateUtils.remember(
                composer2, () -> (Function1) (number -> slideOutTargetOffset(KotlinReflectBridge.unboxInt(number)))
            );
            AnimatedVisibilityKt.AnimatedVisibility(
                visible,
                modifier,
                enterTransition,
                EnterExitTransitionKt.slideOutHorizontally(exitSpec, exitOffset),
                null,
                (Function3) ComposableLambdaKt.rememberComposableLambda(
                    -666784524,
                    true,
                    (Function3) (visScope, composer, number) -> renderAnimatedToastCard(
                        cornerDp, toastNotification,
                        (AnimatedVisibilityScope) visScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                196608 | 112 & index >> 3,
                16
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier captured1 = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> recomposeNotificationToast(
                toastNotification, action, captured1, idx, defaultFlags,
                (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    private static boolean isToastVisible(MutableState state) {
        return (Boolean) state.getValue();
    }

    private static void setToastVisible(MutableState state, boolean visible) {
        state.setValue(visible);
    }

    public static final Object getNotificationIdKey(ToastNotification toastNotification) {
        return toastNotification.getId();
    }

    public static final Unit populateNotificationItems(LazyListScope lazyListScope) {
        List activeToasts = ToastNotificationManager.INSTANCE.getActiveToasts();
        Function1 keyFn = toast -> getNotificationIdKey((ToastNotification) toast);
        lazyListScope.items(
            activeToasts.size(),
            new NotificationContentTypeLambda(keyFn, activeToasts),
            new NotificationItemKeyLambda(NullContentTypeLambda.INSTANCE, activeToasts),
            (Function4) ComposableLambdaKt.composableLambdaInstance(
                802480018, true, new NotificationItemContentLambda(activeToasts)
            )
        );
        return Unit.INSTANCE;
    }

    public static final Unit recomposeNotificationOverlay(int idx, Composer composer, int changed) {
        renderNotificationOverlay(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final int slideInInitialOffset(int idx) {
        return idx;
    }

    public static final int slideOutTargetOffset(int idx) {
        return idx;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderToastBody(
        ToastNotification toastNotification, BoxScope boxScope, Composer composer, int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier rowMod = ComposeLayout.paddingAll(Modifier.Companion, ComposeUnits.dp(14.0F));
            short mask = 438;
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)),
                Alignment.Companion.getCenterVertically(),
                composer,
                14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier textColMod = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte colMask = 48;
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)),
                Alignment.Companion.getStart(),
                composer,
                14 & colMask >> 3 | 112 & colMask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, textColMod);
            long titleColor = ComposeUiReflectBridge.ColorScheme_getOnBackground_0d7_KjU(
                MaterialTheme.INSTANCE.getColorScheme(composer, 6)
            );
            ComposeUiReflectBridge.TextKt_Text__4IGK_g(
                toastNotification.getTitle(), null, titleColor, TextUnitKt.getSp(15), null,
                FontWeight.Companion.getSemiBold(), null, 0L, null, null, 0L, 0, false, 0, 0,
                null, null, composer, 199680, 0, 131026
            );
            long msgColor = ComposeGraphics.colorWithAlpha(
                ComposeUiReflectBridge.ColorScheme_getOnSurface_0d7_KjU(
                    MaterialTheme.INSTANCE.getColorScheme(composer, 6)
                ),
                0.9F
            );
            ComposeUiReflectBridge.TextKt_Text__4IGK_g(
                toastNotification.getMessage(), null, msgColor, TextUnitKt.getSp(13), null,
                FontWeight.Companion.getNormal(), null, 0L, null, null, 0L, 0, false, 0, 0,
                null, null, composer, 199680, 0, 131026
            );
            composer.endNode();
            Modifier barMod = ComposeLayout.height(
                ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(4.0F)),
                ComposeUnits.dp(48.0F)
            );
            Color tintColor = toastNotification.getType().getTintColor();
            long resolvedTint;
            if (tintColor == null) {
                composer.startReplaceGroup(-1439804215);
                resolvedTint = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1439805424);
                composer.endReplaceGroup();
                resolvedTint = ComposeGraphics.colorUnbox(tintColor);
            }
            BoxKt.Box(
                ComposeGraphics.background(
                    barMod, resolvedTint, ComposeGraphics.roundedCornerShape(ComposeUnits.dp(2.0F))
                ),
                composer,
                0
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderAnimatedToastCard(
        float cornerDp, ToastNotification toastNotification, AnimatedVisibilityScope scope, Composer composer2, int idx
    ) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier sizedShadowMod = ComposeUiReflectBridge.ShadowKt_shadow_s4CzXII$default(
                ComposeUiReflectBridge.SizeKt_widthIn_VpY3zN4(
                    Modifier.Companion, ComposeUnits.dp(200.0F), ComposeUnits.dp(350.0F)
                ),
                ComposeUnits.dp(8.0F),
                ComposeGraphics.roundedCornerShape(cornerDp),
                false, 0L, 0L, 28, null
            );
            long borderColor = ComposeGraphics.colorWithAlpha(
                ComposeUiReflectBridge.ColorScheme_getOnSurface_0d7_KjU(
                    MaterialTheme.INSTANCE.getColorScheme(composer2, 6)
                ),
                0.35F
            );
            long panelColor = ComposeGraphics.colorWithAlpha(
                ComposeUiReflectBridge.ColorScheme_getSurface_0d7_KjU(
                    MaterialTheme.INSTANCE.getColorScheme(composer2, 6)
                ),
                0.5F
            );
            BlurContainers.frostedPanel(
                ComposeGraphics.border(
                    sizedShadowMod, ComposeUnits.dp(1.0F), borderColor, ComposeGraphics.roundedCornerShape(cornerDp)
                ),
                cornerDp,
                panelColor,
                0.0F,
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    -1922454176,
                    true,
                    (Function3) (boxScope, composer, number) -> renderToastBody(
                        toastNotification, (BoxScope) boxScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                196656,
                24
            );
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit recomposeNotificationToast(
        ToastNotification toastNotification, Function0 action, Modifier modifier,
        int idx, int index, Composer composer, int changed
    ) {
        renderNotificationToast(
            toastNotification, action, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final void accessSetToastVisible(MutableState state, boolean visible) {
        setToastVisible(state, visible);
    }

    public static final void accessRenderNotificationToast(
        ToastNotification toastNotification, Function0 action, Modifier modifier,
        Composer composer, int idx, int defaultFlags
    ) {
        renderNotificationToast(toastNotification, action, modifier, composer, idx, defaultFlags);
    }

    public static final class NotificationItemKeyLambda implements Function1 {

        public final Function1 keySelector;

        public final List items;

        public NotificationItemKeyLambda(Function1 keySelector2, List items2) {
            this.keySelector = keySelector2;
            this.items = items2;
        }

        public final Object invokeKeyAt(int idx) {
            return this.keySelector.invoke(this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.invokeKeyAt(((Number) obj).intValue());
        }
    }

    public static final class NullContentTypeLambda implements Function1 {

        public static final NullContentTypeLambda INSTANCE = new NullContentTypeLambda();

        public final Void invokeNullType(Object obj) {
            return null;
        }

        @Override
        public Object invoke(Object obj) {
            return this.invokeNullType(obj);
        }
    }

    public static final class DismissNotificationCallback implements Function0 {

        public final ToastNotification notification;

        public DismissNotificationCallback(ToastNotification notification2) {
            this.notification = notification2;
        }

        public final void dismissNotification() {
            ToastNotificationManager.INSTANCE.dismissToast(this.notification.getId());
        }

        @Override
        public Object invoke() {
            this.dismissNotification();
            return Unit.INSTANCE;
        }
    }

    public static final class NotificationContentTypeLambda implements Function1 {

        public final Function1 contentTypeSelector;

        public final List items;

        public NotificationContentTypeLambda(Function1 contentTypeSelector2, List items2) {
            this.contentTypeSelector = contentTypeSelector2;
            this.items = items2;
        }

        public final Object invokeContentTypeAt(int idx) {
            return this.contentTypeSelector.invoke(this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.invokeContentTypeAt(((Number) obj).intValue());
        }
    }

    public static final class NotificationItemContentLambda implements Function4 {

        public final List items;

        public NotificationItemContentLambda(List items2) {
            this.items = items2;
        }

        @Composable
        public final void renderItemAt(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
            int index = changed;
            if ((changed & 6) == 0) {
                index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
            }
            if ((changed & 48) == 0) {
                index |= composer.changed(idx) ? 32 : 16;
            }
            if (composer.shouldExecute((index & 147) != 146, index & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(
                        802480018, index, -1,
                        "androidx.compose.foundation.lazy.items.<anonymous> (LazyDsl.kt:179)"
                    );
                }
                int index2 = 14 & index;
                ToastNotification toastNotification = (ToastNotification) this.items.get(idx);
                composer.startReplaceGroup(1600157902);
                boolean toastChanged = ((index2 & 112 ^ 48) > 32 && composer.changedInstance(toastNotification))
                    || (index2 & 48) == 32;
                Object cachedDismiss = composer.rememberedValue();
                Function0 dismissAction;
                if (!toastChanged && cachedDismiss != Composer.Companion.getEmpty()) {
                    dismissAction = (Function0) cachedDismiss;
                } else {
                    dismissAction = new DismissNotificationCallback(toastNotification);
                    composer.updateRememberedValue(dismissAction);
                }
                accessRenderNotificationToast(
                    toastNotification,
                    dismissAction,
                    ComposeUiReflectBridge.LazyItemScope_animateItem$default(
                        lazyItemScope, Modifier.Companion, null, null, null, 7, null
                    ),
                    composer,
                    ToastNotification.STABILITY_FLAGS | 14 & index2 >> 3,
                    0
                );
                composer.endReplaceGroup();
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventEnd();
                }
            } else {
                composer.skipToGroupEnd();
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2, Object obj3, Object obj4) {
            this.renderItemAt(
                (LazyItemScope) obj, ((Number) obj2).intValue(), (Composer) obj3, ((Number) obj4).intValue()
            );
            return Unit.INSTANCE;
        }
    }

    public static final class NotificationAutoDismissCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final ToastNotification notification;

        public final Function0 onDismiss;

        public final MutableState visibleState;

        public NotificationAutoDismissCoroutine(
            ToastNotification notification2, Function0 onDismiss2, MutableState visibleState2, Continuation continuation
        ) {
            super(2, continuation);
            this.notification = notification2;
            this.onDismiss = onDismiss2;
            this.visibleState = visibleState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    accessSetToastVisible(this.visibleState, true);
                    long displayDuration = DurationKt.toDuration(
                        this.notification.getDuration(), DurationUnit.MILLISECONDS
                    );
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(displayDuration, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    // fall through to hide & fade out
                case 1:
                    if (this.label == 1) {
                        ResultKt.throwOnFailure(obj);
                    }
                    accessSetToastVisible(this.visibleState, false);
                    long exitDuration = DurationKt.toDuration(300, DurationUnit.MILLISECONDS);
                    this.label = 2;
                    if (KotlinStdlib.delayDuration(exitDuration, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 2:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            this.onDismiss.invoke();
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new NotificationAutoDismissCoroutine(
                this.notification, this.onDismiss, this.visibleState, continuation
            );
        }

        public final Object launchAutoDismiss(CoroutineScope scope, Continuation continuation) {
            return ((NotificationAutoDismissCoroutine) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchAutoDismiss((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
