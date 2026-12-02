package zip.nebula.client.ui.widget.core;

import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.input.key.KeyEvent;
import androidx.compose.ui.input.key.KeyEventType;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.TextFieldValue;
import androidx.compose.ui.text.input.VisualTransformation;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function6;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeKeys;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.widget.primitive.NebulaButtonPrimitives;
import zip.nebula.client.ui.widget.primitive.NebulaCardPrimitives;
import zip.nebula.client.ui.widget.primitive.NebulaInputPrimitives;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class NebulaUiPrimitives {

    public static final RoundedCornerShape CORNER_SHAPE;

    public static final RoundedCornerShape PRIMARY_CORNER_SHAPE;

    public static final float FACTOR;

    static {
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F));
        PRIMARY_CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(12.0F));
        FACTOR = ComposeUnits.dp(32.0F);
    }

    public static final RoundedCornerShape getCORNER_SHAPE() {
        return CORNER_SHAPE;
    }

    public static final RoundedCornerShape getPRIMARY_CORNER_SHAPE() {
        return PRIMARY_CORNER_SHAPE;
    }

    public static final float getFACTOR() {
        return FACTOR;
    }

    public static final boolean isStateHolder(State state) {
        return (Boolean) state.getValue();
    }

    public static final boolean isStateHolderPrimary(State state) {
        return (Boolean) state.getValue();
    }

    public static final boolean isStateHolderSecondary(State state) {
        return (Boolean) state.getValue();
    }

    public static final boolean isStateHolderAlternate(State state) {
        return (Boolean) state.getValue();
    }

    public static final boolean isStateHolderFallback(State state) {
        return (Boolean) state.getValue();
    }

    public static final boolean isStateHolderExtended(State state) {
        return (Boolean) state.getValue();
    }

    public static final long resolveTimestamp(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final long resolveTimestampPrimary(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final long resolveTimestampSecondary(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final long resolveTimestampAlternate(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final long resolveTimestampFallback(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final long resolveTimestampExtended(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final long resolveTimestampInternal(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final long resolveTimestampDirect(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final long resolveTimestampCached(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final float getFactor(State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    public static final Unit getAnimatable(Animatable animatable, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(KotlinReflectBridge.unboxFloat(animatable.getValue()));
        return Unit.INSTANCE;
    }

    public static final Unit getAnimatablePrimary(Animatable animatable, GraphicsLayerScope graphicsLayerScope) {
        float amount = 0.96F + 0.04F * KotlinReflectBridge.unboxFloat(animatable.getValue());
        graphicsLayerScope.setScaleX(amount);
        graphicsLayerScope.setScaleY(amount);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget() {
        return Unit.INSTANCE;
    }

    public static final Unit resolveTransformCallback(Function1 callback, boolean flag) {
        callback.invoke(!flag);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTransformCallbackPrimary(Function1 callback, boolean flag) {
        callback.invoke(!flag);
        return Unit.INSTANCE;
    }

    public static final Unit resolveEnabled(boolean flag, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(flag ? 1.0F : 0.5F);
        return Unit.INSTANCE;
    }

    public static final Unit resolveEnabledPrimary(boolean flag, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(flag ? 1.0F : 0.6F);
        return Unit.INSTANCE;
    }

    public static final Unit resolveEnabledSecondary(boolean flag, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(flag ? 1.0F : 0.4F);
        return Unit.INSTANCE;
    }

    public static final Modifier resolveModifier(Modifier modifier, FocusRequester focusRequester, Function0 action) {
        return NebulaInputPrimitives.resolveModifier(modifier, focusRequester, action);
    }

    public static final void renderSection(
        boolean flag, Function1 callback, Modifier modifier, boolean flag2, boolean flag3,
        Composer composer2, int idx, int defaultFlags
    ) {
        NebulaUiPrimitivesSections.renderSection(flag, callback, modifier, flag2, flag3, composer2, idx, defaultFlags);
    }

    public static final void renderSection(
        String str, Modifier modifier, Composer composer2, int idx, int defaultFlags
    ) {
        NebulaCardPrimitives.renderSectionHeaderLabel(str, modifier, composer2, idx, defaultFlags);
    }

    public static final void renderSection(
        Modifier modifier, boolean flag, String str, String str2, boolean flag2, boolean flag3,
        TextStyle textStyle, int idx, Function2 block2, Function6 function6, Composer composer2, int changed
    ) {
        NebulaInputPrimitives.renderInputShell(
            modifier, flag, str, str2, flag2, flag3, textStyle, idx, block2, function6, composer2, changed
        );
    }

    public static final void renderSection(
        String str, Function1 callback, Modifier modifier, String str2, String str3,
        boolean flag, boolean flag2, TextStyle textStyle2, int idx, KeyboardOptions keyboardOptions,
        VisualTransformation visualTransformation, FocusRequester focusRequester, Function2 block,
        Function0 action, Composer composer2, int offset, int changed, int defaultFlags
    ) {
        NebulaInputPrimitives.renderStringTextField(
            str, callback, modifier, str2, str3, flag, flag2, textStyle2, idx, keyboardOptions,
            visualTransformation, focusRequester, block, action, composer2, offset, changed, defaultFlags
        );
    }

    public static final void renderSection(
        String str, long longVal, Modifier modifier, Composer composer2, int idx, int defaultFlags
    ) {
        NebulaCardPrimitives.renderBadge(str, longVal, modifier, composer2, idx, defaultFlags);
    }

    public static final void renderSection(
        boolean flag, Function1 callback, Modifier modifier, boolean flag2,
        Composer composer2, int idx, int defaultFlags
    ) {
        NebulaButtonPrimitives.renderToggleSwitch(flag, callback, modifier, flag2, composer2, idx, defaultFlags);
    }

    public static final void renderSection(
        Modifier modifier, Composer composer2, int idx, int defaultFlags
    ) {
        NebulaCardPrimitives.renderDivider(modifier, composer2, idx, defaultFlags);
    }

    public static final void renderSection(
        String str, Function0 action, Modifier modifier, String str2, float floatVal,
        boolean flag, Function3 content, Function3 content2, Composer composer2, int idx, int defaultFlags
    ) {
        NebulaUiPrimitivesSections.renderSection(
            str, action, modifier, str2, floatVal, flag, content, content2, composer2, idx, defaultFlags
        );
    }

    public static final void renderSection(
        String str, Function0 action, Modifier modifier, String str2,
        ButtonStyleVariant buttonStyleVariant, boolean flag, Composer composer2, int idx, int defaultFlags
    ) {
        NebulaUiPrimitivesSections.renderSection(
            str, action, modifier, str2, buttonStyleVariant, flag, composer2, idx, defaultFlags
        );
    }

    public static final void renderSectionAlt(
        String str, String str2, String str3, Modifier modifier, Function3 content,
        Composer composer2, int idx, int defaultFlags
    ) {
        NebulaCardPrimitives.renderEmptyState(str, str2, str3, modifier, content, composer2, idx, defaultFlags);
    }

    public static final void renderSectionAlt(
        int idx, String str, String str2, Composer composer2, int changed, int defaultFlags
    ) {
        NebulaCardPrimitives.renderCountLabel(idx, str, str2, composer2, changed, defaultFlags);
    }

    public static final void renderSectionAlt(
        float floatVal, float floatVal2, Composer composer2, int idx, int defaultFlags
    ) {
        NebulaCardPrimitives.renderPaddedDivider(floatVal, floatVal2, composer2, idx, defaultFlags);
    }

    public static final void renderSectionAlt(
        String str, String str2, Function0 action, Modifier modifier, boolean flag, boolean flag2,
        boolean flag3, float floatVal, float floatVal2, Composer composer2, int idx, int defaultFlags
    ) {
        NebulaButtonPrimitives.renderIconButton(
            str, str2, action, modifier, flag, flag2, flag3, floatVal, floatVal2, composer2, idx, defaultFlags
        );
    }

    public static final void renderSectionAlt(
        TextFieldValue textFieldValue, Function1 callback, Modifier modifier, String str, String str2,
        boolean flag, boolean flag2, TextStyle textStyle2, int idx, KeyboardOptions keyboardOptions,
        VisualTransformation visualTransformation, FocusRequester focusRequester, Function2 block,
        Function0 action, Composer composer2, int offset, int changed, int defaultFlags
    ) {
        NebulaInputPrimitives.renderValueTextField(
            textFieldValue, callback, modifier, str, str2, flag, flag2, textStyle2, idx, keyboardOptions,
            visualTransformation, focusRequester, block, action, composer2, offset, changed, defaultFlags
        );
    }

    public static final void renderSectionExtra(
        Modifier modifier, Function3 content, Function3 content2, Composer composer2, int idx, int defaultFlags
    ) {
        NebulaCardPrimitives.renderHeaderToolbarRow(modifier, content, content2, composer2, idx, defaultFlags);
    }

    public static final void renderSectionExtra(
        Modifier modifier, Function3 content, Composer composer2, int idx, int defaultFlags
    ) {
        NebulaCardPrimitives.renderCardContainer(modifier, content, composer2, idx, defaultFlags);
    }

    public static final Unit renderContent(
        int idx, String str, String str2, int index, int offset, Composer composer, int changed
    ) {
        renderSectionAlt(idx, str, str2, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1), offset);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
        TextFieldValue textFieldValue, Function1 callback, Modifier modifier, String str, String str2,
        boolean flag, boolean flag2, TextStyle textStyle, int idx, KeyboardOptions keyboardOptions,
        VisualTransformation visualTransformation, FocusRequester focusRequester, Function2 block,
        Function0 action, int index, int offset, int step, Composer composer, int changed
    ) {
        renderSectionAlt(
            textFieldValue, callback, modifier, str, str2, flag, flag2, textStyle, idx, keyboardOptions,
            visualTransformation, focusRequester, block, action, composer,
            RecomposeScopeImplKt.updateChangedFlags(index | 1), RecomposeScopeImplKt.updateChangedFlags(offset), step
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
        FocusRequester focusRequester, Function0 action, String str, Function1 callback, boolean flag,
        KeyboardOptions keyboardOptions, VisualTransformation visualTransformation, RowScope rowScope,
        TextStyle textStyle, MutableInteractionSource mutableInteractionSource, Function3 content,
        Composer composer, int idx
    ) {
        return NebulaInputPrimitives.renderStringBasicField(
            focusRequester, action, str, callback, flag, keyboardOptions, visualTransformation,
            rowScope, textStyle, mutableInteractionSource, content, composer, idx
        );
    }

    public static final Unit renderContent(
        String str, Function0 action, Modifier modifier, String str2, float floatVal, boolean flag,
        Function3 content, Function3 content2, int idx, int index, Composer composer, int changed
    ) {
        renderSection(
            str, action, modifier, str2, floatVal, flag, content, content2, composer,
            RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
        boolean flag, String str, TextStyle textStyle, Function2 block, Composer composer, int idx
    ) {
        return NebulaInputPrimitives.renderPlaceholderDecorator(flag, str, textStyle, block, composer, idx);
    }

    public static final Unit renderContent(
        boolean flag, Function1 callback, Modifier modifier, boolean flag2,
        int idx, int index, Composer composer, int changed
    ) {
        renderSection(flag, callback, modifier, flag2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
        Modifier modifier, int idx, int index, Composer composer, int changed
    ) {
        renderSection(modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
        boolean flag, Function1 callback, Modifier modifier, boolean flag2, boolean flag3,
        int idx, int index, Composer composer, int changed
    ) {
        renderSection(
            flag, callback, modifier, flag2, flag3, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
        String str, Function0 action, Modifier modifier, String str2,
        ButtonStyleVariant buttonStyleVariant, boolean flag, int idx, int index, Composer composer, int changed
    ) {
        renderSection(
            str, action, modifier, str2, buttonStyleVariant, flag, composer,
            RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(
        Modifier modifier, Function3 content, Function3 content2, int idx, int index, Composer composer, int changed
    ) {
        renderSectionExtra(modifier, content, content2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(
        String str, Function1 callback, Modifier modifier, String str2, String str3, boolean flag,
        boolean flag2, TextStyle textStyle, int idx, KeyboardOptions keyboardOptions,
        VisualTransformation visualTransformation, FocusRequester focusRequester, Function2 block,
        Function0 action, int index, int offset, int step, Composer composer, int changed
    ) {
        renderSection(
            str, callback, modifier, str2, str3, flag, flag2, textStyle, idx, keyboardOptions,
            visualTransformation, focusRequester, block, action, composer,
            RecomposeScopeImplKt.updateChangedFlags(index | 1), RecomposeScopeImplKt.updateChangedFlags(offset), step
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(
        Modifier modifier, Function3 content, int idx, int index, Composer composer, int changed
    ) {
        renderSectionExtra(modifier, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(
        Modifier modifier, boolean flag, String str, String str2, boolean flag2, boolean flag3,
        TextStyle textStyle, int idx, Function2 block, Function6 function6, int index, Composer composer, int changed
    ) {
        renderSection(
            modifier, flag, str, str2, flag2, flag3, textStyle, idx, block, function6, composer,
            RecomposeScopeImplKt.updateChangedFlags(index | 1)
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(
        String str, String str2, String str3, Modifier modifier, Function3 content,
        int idx, int index, Composer composer, int changed
    ) {
        renderSectionAlt(
            str, str2, str3, modifier, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondary(
        FocusRequester focusRequester, Function0 action, TextFieldValue textFieldValue, Function1 callback,
        boolean flag, KeyboardOptions keyboardOptions, VisualTransformation visualTransformation,
        RowScope rowScope, TextStyle textStyle, MutableInteractionSource mutableInteractionSource,
        Function3 content, Composer composer, int idx
    ) {
        return NebulaInputPrimitives.renderValueBasicField(
            focusRequester, action, textFieldValue, callback, flag, keyboardOptions, visualTransformation,
            rowScope, textStyle, mutableInteractionSource, content, composer, idx
        );
    }

    public static final Unit renderContentSecondary(
        String str, Modifier modifier, int idx, int index, Composer composer, int changed
    ) {
        renderSection(str, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(
        float floatVal, float floatVal2, int idx, int index, Composer composer, int changed
    ) {
        renderSectionAlt(floatVal, floatVal2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(
        String str, long longVal, Modifier modifier, int idx, int index, Composer composer, int changed
    ) {
        renderSection(str, longVal, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(
        String str, String str2, Function0 action, Modifier modifier, boolean flag, boolean flag2,
        boolean flag3, float floatVal, float floatVal2, int idx, int index, Composer composer, int changed
    ) {
        renderSectionAlt(
            str, str2, action, modifier, flag, flag2, flag3, floatVal, floatVal2, composer,
            RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final Animatable animatable;

        public AsyncTask(Animatable animatable2, Continuation continuation) {
            super(2, continuation);
            this.animatable = animatable2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Animatable animatable2 = this.animatable;
                    Float amount = Float.valueOf(1.0F);
                    AnimationSpec animationSpec = ComposeInteraction.tween(160, 0, EasingKt.getFastOutSlowInEasing(), 2);
                    Continuation continuation = this;
                    this.label = 1;
                    if (ComposeInteraction.animateTo(animatable2, amount, animationSpec, null, null, 12, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new NebulaUiPrimitives.AsyncTask(this.animatable, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((NebulaUiPrimitives.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class ActionEntry implements Function1 {

        public final Function0 actionCallback;

        public ActionEntry(Function0 actionCallback2) {
            this.actionCallback = actionCallback2;
        }

        public final Boolean resolveActive(Object obj) {
            if (this.actionCallback == null) {
                return false;
            }
            int eventType = ComposeUiReflectBridge.KeyEvent_desktopKt_getType_ZmokQxo(obj);
            int keyDown = ComposeUiReflectBridge.KeyEventType$Companion_getKeyDown_CS__XNY(KeyEventType.Companion);
            if (!ComposeUiReflectBridge.KeyEventType_equals_impl0(eventType, keyDown)) {
                return false;
            }
            long key = ComposeInteraction.keyEventKey(obj);
            boolean isEnter = ComposeInteraction.keyEquals(key, ComposeKeys.Enter)
                || ComposeInteraction.keyEquals(key, ComposeKeys.NumPadEnter);
            if (!isEnter) {
                return false;
            }
            this.actionCallback.invoke();
            return true;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(ComposeUiReflectBridge.KeyEvent_unbox_impl((KeyEvent) obj));
        }
    }

    public static final class EmptyRowContent {

        public static final NebulaUiPrimitives.EmptyRowContent INSTANCE = new NebulaUiPrimitives.EmptyRowContent();

        public static Function3 emptyRowLambda = ComposableLambdaKt.composableLambdaInstance(
            1954248052,
            false,
            (Function3) (rowScope, composer, number) -> NebulaUiPrimitives.EmptyRowContent.renderEmptyRow(
                (RowScope) rowScope, (Composer) composer, ((Number) number).intValue()
            )
        );

        public final Function3 getEmptyRowLambda() {
            return emptyRowLambda;
        }

        @Composable
        public static final Unit renderEmptyRow(RowScope rowScope, Composer composer, int idx) {
            if (!composer.shouldExecute((idx & 17) != 16, idx & 1)) {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
