package zip.nebula.client.ui.screen.settings;

import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.animation.ContentTransform;
import androidx.compose.animation.EnterExitTransitionKt;
import androidx.compose.animation.core.Animatable;
import androidx.compose.foundation.layout.BoxWithConstraintsScope;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function4;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.screen.settings.module.ModuleSettingsChipComponents;
import zip.nebula.client.ui.screen.settings.module.ModuleSettingsHeaderStripUi;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class ModuleSettingsBodyUi {

    public static final RoundedCornerShape CORNER_SHAPE =
            ComposeGraphics.roundedCornerShape(ComposeUnits.dp(12.0F));
    public static final float FACTOR = ComposeUnits.dp(212.0F);
    public static final float PRIMARY_FACTOR = ComposeUnits.dp(52.0F);
    public static final float SECONDARY_FACTOR = ComposeUnits.dp(8.0F);

    private ModuleSettingsBodyUi() {
    }

    private static int dirtyModuleSlot1Bit(Composer composer, ModuleBase moduleBase, int idx) {
        boolean changed = (idx & 64) == 0 ? composer.changed(moduleBase) : composer.changedInstance(moduleBase);
        return changed ? 32 : 16;
    }

    private static float readFloatState(State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    @Composable
    public static final void renderSection(
            ModuleBase moduleBase2, List list, Function1 callback, Function0 action, Composer composer2, int idx
    ) {
        ModuleSettingsHeaderStripUi.renderRootBody(moduleBase2, list, callback, action, composer2, idx);
    }

    @Composable
    public static final Unit renderContent(
            ModuleBase moduleBase, Map map, ModuleNavigationState moduleNavigationState, LinkedHashMap map2,
            List list, Function1 callback, BoxWithConstraintsScope boxWithConstraintsScope, Composer composer, int idx
    ) {
        return ModuleSettingsHeaderStripUi.renderChipStripBoxContent(
                moduleBase, map, moduleNavigationState, map2, list, callback, boxWithConstraintsScope, composer, idx
        );
    }

    @Composable
    public static final Unit renderContentAlt(
            String str, AnimatedContentScope animatedContentScope, ModuleBase moduleBase, Composer composer, int idx
    ) {
        int index = idx;
        if ((idx & 48) == 0) {
            index = idx | dirtyModuleSlot1Bit(composer, moduleBase, idx);
        }
        if (composer.shouldExecute((index & 145) != 144, index & 1)) {
            ModuleSettingsHeaderStripUi.renderModuleSettingsPane(
                    moduleBase, str, composer, ModuleBase.STABILITY_FLAGS | (14 & (index >> 3))
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Object resolveLazyListState(
            LazyListState lazyListState, int idx, float floatVal, Continuation continuation
    ) {
        return ModuleSettingsChipComponents.scrollChipIntoViewport(lazyListState, idx, floatVal, continuation);
    }

    public static final Pair resolvePair(LazyListState lazyListState) {
        return TuplesKt.to(lazyListState.getFirstVisibleItemIndex(), lazyListState.getFirstVisibleItemScrollOffset());
    }

    public static final int resolveCount(int idx, int index) {
        return -idx * index / 14;
    }

    public static final int resolveCountPrimary(int idx, int index) {
        return idx * index / 10;
    }

    public static final boolean isUiStatePrimary(MutableState state) {
        return (Boolean) state.getValue();
    }

    public static final void processUiState(MutableState state, boolean flag) {
        state.setValue(flag);
    }

    public static final void processUiStateAlt(MutableState state, String str) {
        state.setValue(str);
    }

    public static final String resolveTextPrimary(MutableState state) {
        return (String) state.getValue();
    }

    public static final Object resolveTarget(ModuleFilterChipItem moduleFilterChipItem) {
        return moduleFilterChipItem.getDetail();
    }

    public static final Unit resolveTarget(
            ModuleNavigationState moduleNavigationState, ModuleBase moduleBase, String str
    ) {
        moduleNavigationState.setActiveGroup(moduleBase, str);
        return Unit.INSTANCE;
    }

    public static final Unit resolveAnimatable(Animatable animatable, GraphicsLayerScope graphicsLayerScope) {
        float progress = KotlinReflectBridge.unboxFloat(animatable.getValue());
        float slidePx = ComposeGraphicsReflectBridge.GraphicsLayerScope_toPx_0680j_4(
                graphicsLayerScope, ComposeUnits.dp(56.0F)
        );
        graphicsLayerScope.setTranslationX(slidePx * (1.0F - progress));
        graphicsLayerScope.setAlpha(progress);
        return Unit.INSTANCE;
    }

    public static final Unit resolveStateHolder(State state, GraphicsLayerScope graphicsLayerScope) {
        float hover = readFloatState(state);
        graphicsLayerScope.setAlpha(hover);
        float shiftPx = ComposeGraphicsReflectBridge.GraphicsLayerScope_toPx_0680j_4(
                graphicsLayerScope, ComposeUnits.dp(4.0F)
        );
        graphicsLayerScope.setTranslationX(shiftPx * (1.0F - hover));
        return Unit.INSTANCE;
    }

    public static final Unit resolveStateHolderPrimary(State state, GraphicsLayerScope graphicsLayerScope) {
        float hover = readFloatState(state);
        graphicsLayerScope.setAlpha(1.0F - hover);
        graphicsLayerScope.setScaleX(1.0F - 0.3F * hover);
        graphicsLayerScope.setScaleY(1.0F - 0.3F * hover);
        return Unit.INSTANCE;
    }

    public static final Unit resolveStateHolderSecondary(State state, GraphicsLayerScope graphicsLayerScope) {
        float liftPx = ComposeGraphicsReflectBridge.GraphicsLayerScope_toPx_0680j_4(
                graphicsLayerScope, ComposeUnits.dp(2.0F)
        );
        graphicsLayerScope.setTranslationY(-liftPx * readFloatState(state));
        return Unit.INSTANCE;
    }

    public static final Unit resolveItems(
            List list, ModuleBase moduleBase, Function1 callback, MutableState state, LazyListScope lazyListScope
    ) {
        Function1 keyMapper = item -> resolveTarget((ModuleFilterChipItem) item);
        Function4 itemSlot = (Function4) ComposableLambdaKt.composableLambdaInstance(
                802480018, true, new AndroidxCompose(list, moduleBase, callback, state)
        );
        lazyListScope.items(
                list.size(),
                new PrimaryActionEntry(keyMapper, list),
                new ActionEntry(Holder.INSTANCE, list),
                itemSlot
        );
        return Unit.INSTANCE;
    }

    public static final ContentTransform resolveContentTransform(
            List list, AnimatedContentTransitionScope animatedContentTransitionScope
    ) {
        int dir = list.indexOf(animatedContentTransitionScope.getTargetState())
                >= list.indexOf(animatedContentTransitionScope.getInitialState()) ? 1 : -1;
        return AnimatedContentKt.togetherWith(
                EnterExitTransitionKt.slideInHorizontally(
                        ComposeInteraction.tween(380, 0, ModuleSettingsView.getEASING_CURVE(), 2),
                        number -> resolveCountPrimary(dir, KotlinReflectBridge.unboxInt(number))
                ).plus(ComposeInteraction.fadeIn(ComposeInteraction.tween(260, 60, null, 4), 0.0F, 2)),
                EnterExitTransitionKt.slideOutHorizontally(
                        ComposeInteraction.tween(260, 0, ModuleSettingsView.getEASING_CURVE(), 2),
                        number -> resolveCount(dir, KotlinReflectBridge.unboxInt(number))
                ).plus(ComposeInteraction.fadeOut(ComposeInteraction.tween(160, 0, null, 6), 0.0F, 2))
        );
    }

    @Composable
    public static final void renderSectionPrimary(Composer composer, int idx) {
        ModuleSettingsChipComponents.renderCategorySeparator(composer, idx);
    }

    @Composable
    public static final void renderSectionPrimaryAlt(
            ModuleBase moduleBase, boolean flag, boolean flag2, Function0 action, Composer composer, int idx
    ) {
        ModuleSettingsChipComponents.renderModuleChip(moduleBase, flag, flag2, action, composer, idx);
    }

    public static final Unit renderContent(
            ModuleBase m, boolean f1, boolean f2, Function0 act, int idx, Composer c, int ch
    ) {
        ModuleSettingsChipComponents.renderModuleChip(m, f1, f2, act, c, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
            ModuleBase m, List l, Function1 cb, Modifier mod, int idx, int index, Composer c, int ch
    ) {
        ModuleSettingsHeaderStripUi.renderChipStripContainer(
                m, l, cb, mod, c, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(
            ModuleBase m, List l, Function1 cb, Function0 act, int idx, Composer c, int ch
    ) {
        ModuleSettingsHeaderStripUi.renderTopBar(m, l, cb, act, c, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(ModuleBase m, String str, int idx, Composer c, int ch) {
        ModuleSettingsHeaderStripUi.renderModuleSettingsPane(m, str, c, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(Function0 act, Modifier mod, int idx, int index, Composer c, int ch) {
        ModuleSettingsChipComponents.renderBackButton(act, mod, c, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentPrimary(
            ModuleBase m, List l, Function1 cb, Function0 act, int idx, Composer c, int ch
    ) {
        renderSection(m, l, cb, act, c, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(int idx, Composer c, int ch) {
        ModuleSettingsChipComponents.renderCategorySeparator(c, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final class ActionEntry implements Function1 {

        public final Function1 transformCallback;
        public final List items;

        public ActionEntry(Function1 transformCallback2, List items2) {
            this.transformCallback = transformCallback2;
            this.items = items2;
        }

        @Override
        public Object invoke(Object obj) {
            return this.getCount(((Number) obj).intValue());
        }

        public final Object getCount(int idx) {
            return this.transformCallback.invoke(this.items.get(idx));
        }
    }

    public static final class PrimaryActionEntry implements Function1 {

        public final Function1 transformCallback;
        public final List items;

        public PrimaryActionEntry(Function1 transformCallback2, List items2) {
            this.transformCallback = transformCallback2;
            this.items = items2;
        }

        public final Object getCount(int idx) {
            return this.transformCallback.invoke(this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.getCount(((Number) obj).intValue());
        }
    }

    public static final class AndroidxCompose implements Function4 {

        public final List items;
        public final ModuleBase moduleBase;
        public final Function1 transformCallback;
        public final MutableState uiState;

        public AndroidxCompose(
                List items2, ModuleBase moduleBase2, Function1 transformCallback2, MutableState uiState2
        ) {
            this.items = items2;
            this.moduleBase = moduleBase2;
            this.transformCallback = transformCallback2;
            this.uiState = uiState2;
        }

        @Composable
        public final void renderSection(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
            ModuleSettingsChipComponents.renderLazyChipSlot(
                    this.items, this.moduleBase, this.transformCallback, this.uiState,
                    lazyItemScope, idx, composer, changed
            );
        }

        @Override
        public Object invoke(Object obj, Object obj2, Object obj3, Object obj4) {
            this.renderSection(
                    (LazyItemScope) obj, ((Number) obj2).intValue(),
                    (Composer) obj3, ((Number) obj4).intValue()
            );
            return Unit.INSTANCE;
        }
    }

    public static final class Holder implements Function1 {

        public static final Holder INSTANCE = new Holder();

        public final Void resolveVoid(Object obj) {
            return null;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveVoid(obj);
        }
    }

    public static final class SecondaryActionEntry implements Function0 {

        public final Function1 transformCallback;
        public final ModuleFilterChipItem clientInterface;

        public SecondaryActionEntry(Function1 transformCallback2, ModuleFilterChipItem clientInterface2) {
            this.transformCallback = transformCallback2;
            this.clientInterface = clientInterface2;
        }

        @Override
        public Object invoke() {
            this.processTarget();
            return Unit.INSTANCE;
        }

        public final void processTarget() {
            this.transformCallback.invoke(((ModuleFilterChipItem.ModuleChip) this.clientInterface).getModule());
        }
    }

    public static final class SuspendContinuation extends ContinuationImpl {

        public Object payload;
        public Object primaryPayload;
        public int count;
        public int primaryCount;
        public float factor;
        public float primaryFactor;
        public Object result;
        public int secondaryCount;

        public SuspendContinuation(Continuation continuation) {
            super(continuation);
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.secondaryCount |= Integer.MIN_VALUE;
            return ModuleSettingsBodyUi.resolveLazyListState(null, 0, 0.0F, this);
        }
    }
}
