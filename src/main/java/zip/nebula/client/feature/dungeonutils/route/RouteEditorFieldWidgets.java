package zip.nebula.client.feature.dungeonutils.route;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.core.FiniteAnimationSpec;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusChangedModifierKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.VisualTransformation;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.StringSettingState;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class RouteEditorFieldWidgets {

    public static final Unit renderContent(int idx, MutableState state, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            String str = resolveTextSecondary(state).length() + "/" + idx;
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ThemeColors.INSTANCE.onSurface(composer, 6);
            long sp = TextUnitKt.getSp(12);
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 8;
            Modifier modifier = ComposeLayout.paddingLTRB(Companion, 0.0F, 0.0F, ComposeUnits.dp((float) sizeDp), 0.0F, 11);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24624, 0, 131048);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final String resolveText(MutableState state) {
        return resolveTextSecondary(state);
    }

    private static final void updateUiState(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    public static final void renderPanel(StringSettingState stringSettingState, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1096371226);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(stringSettingState) : composer2.changedInstance(stringSettingState)) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            androidx.compose.runtime.State state = stringSettingState.observeAsState(composer2, StringSettingState.COMPOSE_STABILITY | 14 & index);
            int maxLength = stringSettingState.getMaxLength();
            CompositionLocal localFocusManager = CompositionLocalsKt.getLocalFocusManager();
            boolean matched = false;
            Object obj = composer2.consume(localFocusManager);
            FocusManager focusManager = (FocusManager) obj;
            matched = false;
            obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableState state2 = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state2);
                item = state2;
            } else {
                item = obj;
            }
            MutableState state3 = (MutableState) item;
            matched = false;
            Object cachedValue = composer2.rememberedValue();
            int index2 = 0;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableState state4 = ComposeStateUtils.mutableStateOf(resolveTextSecondaryAlt(state));
                composer2.updateRememberedValue(state4);
                item = state4;
            } else {
                item = cachedValue;
            }
            MutableState state5 = (MutableState) item;
            item = resolveTextSecondaryAlt(state);
            matched = composer2.changed(state);
            Object cachedValue2 = composer2.rememberedValue();
            index2 = 0;
            Object item2;
            if (!matched && cachedValue2 != Composer.Companion.getEmpty()) {
                item2 = cachedValue2;
            } else {
                String text = (String) item;
                item2 = new RouteEditorFieldWidgets.AsyncTask(state5, state, null);
                item = text;
                Function2 block = (Function2) item2;
                composer2.updateRememberedValue(block);
                item2 = block;
            }
            EffectsKt.LaunchedEffect(item, (Function2) item2, composer2, 0);
            obj = Alignment.Companion.getCenterVertically();
            index2 = 384 | 14 & index >> 3;
            Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, (Vertical) obj, composer2, 14 & index2 >> 3 | 112 & index2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            int index3 = 6 | 112 & index2 >> 6;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier modifier3 = ClipKt.clipToBounds(Modifier.Companion);
            Alignment centerEnd = Alignment.Companion.getCenterEnd();
            byte sizeDp = 54;
            boolean matched2 = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(centerEnd, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            item = rowScope;
            boolean matched3 = canHandleUiState(state3);
            Object item3 = null;
            Object item4 = null;
            Object cachedValue3 = composer2.rememberedValue();
            Object item5;
            if (cachedValue3 == Composer.Companion.getEmpty()) {
                Object item6 = null;
                Object item7 = null;
                boolean matched4 = matched3;
                Function1 callback = number -> RouteEditorFieldWidgets.resolveCount(KotlinReflectBridge.unboxInt(number));
                item = rowScope;
                matched3 = matched4;
                item3 = item7;
                item4 = item6;
                composer2.updateRememberedValue(callback);
                item5 = callback;
            } else {
                item5 = cachedValue3;
            }
            item4 = ComposeUiReflectBridge.EnterExitTransitionKt_slideInHorizontally$default((FiniteAnimationSpec) item4, (Function1) item5, 1, null).plus(ComposeInteraction.fadeIn(null, 0.0F, 3));
            item5 = null;
            cachedValue3 = composer2.rememberedValue();
            Object item8;
            if (cachedValue3 == Composer.Companion.getEmpty()) {
                Object item9 = null;
                EnterTransition enterTransition = (EnterTransition) item4;
                Object item10 = item3;
                boolean matched5 = matched3;
                RowScope rowScope2 = (RowScope) item;
                Function1 callback2 = number -> RouteEditorFieldWidgets.resolveCountSecondary(KotlinReflectBridge.unboxInt(number));
                item = rowScope2;
                matched3 = matched5;
                item3 = item10;
                item4 = enterTransition;
                item5 = item9;
                composer2.updateRememberedValue(callback2);
                item8 = callback2;
            } else {
                item8 = cachedValue3;
            }
            AnimatedVisibilityKt.AnimatedVisibility((RowScope) item, matched3, (Modifier) item3, (EnterTransition) item4, ComposeUiReflectBridge.EnterExitTransitionKt_slideOutHorizontally$default((FiniteAnimationSpec) item5, (Function1) item8, 1, null).plus(ComposeInteraction.fadeOut(null, 0.0F, 3)), null, ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(801934820, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> RouteEditorFieldWidgets.renderContent(maxLength, state5, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 1600512 | 14 & index3, 18);
            composer2.endNode();
            item = resolveTextSecondary(state5);
            boolean matched6 = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(stringSettingState);
            matched2 = false;
            Object cachedValue4 = composer2.rememberedValue();
            if (!matched6 && cachedValue4 != Composer.Companion.getEmpty()) {
                item2 = cachedValue4;
            } else {
                String text2 = (String) item;
                item2 = ((kotlin.jvm.functions.Function1) str -> RouteEditorFieldWidgets.resolveEntry(stringSettingState, state5, (java.lang.String) str));
                item = text2;
                Function1 callback3 = (Function1) item2;
                composer2.updateRememberedValue(callback3);
                item2 = callback3;
            }
            item2 = (Function1) item2;
            item3 = Modifier.Companion;
            short mask = 180;
            item3 = ComposeLayout.width((Modifier) item3, ComposeUnits.dp((float) mask));
            matched2 = false;
            cachedValue4 = composer2.rememberedValue();
            if (cachedValue4 == Composer.Companion.getEmpty()) {
                Modifier modifier5 = (Modifier) item3;
                Function1 callback4 = (Function1) item2;
                String text3 = (String) item;
                Function1 callback5 = focusState -> RouteEditorFieldWidgets.resolveUiState(state3, (androidx.compose.ui.focus.FocusState) focusState);
                item = text3;
                item2 = callback4;
                item3 = modifier5;
                composer2.updateRememberedValue(callback5);
                item4 = callback5;
            } else {
                item4 = cachedValue4;
            }
            item3 = FocusChangedModifierKt.onFocusChanged((Modifier) item3, (Function1) item4);
            item4 = null;
            item5 = null;
            boolean matched7 = false;
            boolean matched8 = false;
            Object item11 = null;
            byte sizeDp2 = 0;
            Object item12 = null;
            Object item13 = null;
            Object item14 = null;
            Object item15 = null;
            boolean changed = composer2.changedInstance(focusManager);
            matched2 = false;
            cachedValue4 = composer2.rememberedValue();
            Object item16;
            if (!changed && cachedValue4 != Composer.Companion.getEmpty()) {
                item16 = cachedValue4;
            } else {
                Object item17 = null;
                Object item18 = null;
                Object item19 = null;
                Object item20 = null;
                byte sizeDp3 = 0;
                Object item21 = null;
                boolean matched9 = false;
                boolean matched10 = false;
                Object item22 = null;
                Object item23 = null;
                Modifier modifier6 = (Modifier) item3;
                Function1 callback6 = (Function1) item2;
                String text4 = (String) item;
                Function0 action = () -> RouteEditorFieldWidgets.resolveFocusManager(focusManager);
                item = text4;
                item2 = callback6;
                item3 = modifier6;
                item4 = item23;
                item5 = item22;
                matched7 = matched10;
                matched8 = matched9;
                item11 = item21;
                sizeDp2 = sizeDp3;
                item12 = item20;
                item13 = item19;
                item14 = item18;
                item15 = item17;
                composer2.updateRememberedValue(action);
                item16 = action;
            }
            NebulaUiPrimitives.renderSection((String) item, (Function1) item2, (Modifier) item3, (String) item4, (String) item5, matched7, matched8, (TextStyle) item11, sizeDp2, (KeyboardOptions) item12, (VisualTransformation) item13, (FocusRequester) item14, (Function2) item15, (Function0) item16, composer2, 0, 0, 8184);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured1 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorFieldWidgets.renderPanel(stringSettingState, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderPanel(StringSettingState stringSettingState, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPanel(stringSettingState, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveEntry(StringSettingState stringSettingState, MutableState state, String str) {
        String text = StringsKt.take(str, stringSettingState.getMaxLength());
        updateUiStateAlt(state, text);
        stringSettingState.updateValue(text);
        return Unit.INSTANCE;
    }

    private static final String resolveTextSecondary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    public static final int resolveCount(int idx) {
        return idx;
    }

    private static final void updateUiStateAlt(MutableState state, String str) {
        state.setValue(str);
    }

    public static final void updateUiStateSecondary(MutableState state, String str) {
        updateUiStateAlt(state, str);
    }

    public static final String resolveTextAlt(androidx.compose.runtime.State state) {
        return resolveTextSecondaryAlt(state);
    }

    public static final Unit resolveFocusManager(FocusManager focusManager) {
        ComposeUiReflectBridge.FocusManager_clearFocus$default(focusManager, false, 1, null);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, FocusState focusState) {
        updateUiState(state, focusState.getHasFocus());
        return Unit.INSTANCE;
    }

    public static final int resolveCountSecondary(int idx) {
        return idx;
    }

    private static final String resolveTextSecondaryAlt(androidx.compose.runtime.State state) {
        return (String) state.getValue();
    }

    private static final boolean canHandleUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final MutableState uiState;

        public final androidx.compose.runtime.State snakeMessage;

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (!Objects.equals(RouteEditorFieldWidgets.resolveText(this.uiState), RouteEditorFieldWidgets.resolveTextAlt(this.snakeMessage))) {
                        RouteEditorFieldWidgets.updateUiStateSecondary(this.uiState, RouteEditorFieldWidgets.resolveTextAlt(this.snakeMessage));
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((RouteEditorFieldWidgets.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        public AsyncTask(MutableState uiState2, androidx.compose.runtime.State snakeMessage2, Continuation continuation) {
            super(2, continuation);
            this.uiState = uiState2;
            this.snakeMessage = snakeMessage2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new RouteEditorFieldWidgets.AsyncTask(this.uiState, this.snakeMessage, continuation);
        }
    }
}
