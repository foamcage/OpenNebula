package zip.nebula.client.ui.hud.layout;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.ProvidableCompositionLocal;
import androidx.compose.runtime.ProvidedValue;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.ZIndexModifierKt;
import androidx.compose.ui.draw.AlphaKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.layout.LayoutModifierKt;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.OnRemeasuredModifierKt;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.unit.Constraints;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.DensityKt;
import androidx.compose.ui.unit.IntSize;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.math.MathKt;
import kotlinx.coroutines.CoroutineScope;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.core.HudElementOverlay;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
public final class HudOverlayLayout {

    private static final void renderHudElement(HudPanelEntry hudPanelEntry, boolean flag, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-252904866);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(hudPanelEntry) : composer2.changedInstance(hudPanelEntry)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            boolean matched = false;
            Object obj = composer2.consume(localDensity);
            Density density = (Density) obj;
            HudLayout state = hudPanelEntry.getState();
            Density density2 = DensityKt.Density(HudLayoutRegistry.INSTANCE.resolveFactorAlt(hudPanelEntry), density.getFontScale());
            Boolean boolVal = state == null;
            Object intSize2 = ComposeUnits.intSizeBox(hudPanelEntry.getTimestamp());
            IntSize intSize3 = ComposeUnits.intSizeBox(HudLayoutRegistry.INSTANCE.getTimestampPrimary());
            matched = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(hudPanelEntry);
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                IntSize intSize4 = intSize3;
                IntSize intSize5 = ((IntSize) intSize2);
                Boolean boolVal2 = boolVal;
                Function2 elementLaunchEffect = new HudOverlayLayout.ElementLaunchEffect(hudPanelEntry, null);
                boolVal = boolVal2;
                intSize2 = intSize5;
                intSize3 = intSize4;
                composer2.updateRememberedValue(elementLaunchEffect);
                item = elementLaunchEffect;
            }
            EffectsKt.LaunchedEffect(boolVal, intSize2, intSize3, (Function2) item, composer2, 0);
            Modifier modifier = AlphaKt.alpha(positionHudElement(ZIndexModifierKt.zIndex(Modifier.Companion, (float) hudPanelEntry.getCount()), hudPanelEntry), state == null ? 0.0F : 1.0F);
            matched = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(hudPanelEntry);
            cachedValue = composer2.rememberedValue();
            sizeDp = 0;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                intSize2 = cachedValue;
            } else {
                Modifier modifier2 = modifier;
                Function1 callback = intSize -> HudOverlayLayout.onHudElementResized(hudPanelEntry, (androidx.compose.ui.unit.IntSize) intSize);
                modifier = modifier2;
                Object callback2 = callback;
                composer2.updateRememberedValue(callback2);
                intSize2 = ((callback2));
            }
            Modifier modifier3 = OnRemeasuredModifierKt.onSizeChanged(modifier, (kotlin.jvm.functions.Function1)(intSize2));
            sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched2 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            int index2 = 6 | 112 & sizeDp >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            ProvidedValue[] providedValues = new ProvidedValue[] { CompositionLocalsKt.getLocalDensity().provides(density2), HudComposeLocals.getLOCAL_HUD_EDIT_MODE().provides(flag && !hudPanelEntry.isStateAlternate()), null, null };
            ProvidableCompositionLocal composition_local = MacroHudComponents.getCOMPOSITION_LOCAL();
            item = hudPanelEntry.getAccentColor();
            providedValues[2] = composition_local.provides(ComposeGraphics.colorBox(item != null ? ComposeGraphics.colorUnbox((Color) item) : MacroHudComponents.getTIMESTAMP()));
            ProvidableCompositionLocal local_hud_resize_state = HudResizeLayout.getLOCAL_HUD_RESIZE_STATE();
            float amount = state != null ? state.getExtraWidth() : 0.0F;
            float dpSize = ComposeUnits.dp(amount + 0.0F);
            amount = state != null ? state.getExtraHeight() : 0.0F;
            providedValues[3] = local_hud_resize_state.provides(new HudResizeState(dpSize, ComposeUnits.dp(amount + 0.0F), null));
            CompositionLocalKt.CompositionLocalProvider(providedValues, ((kotlin.jvm.functions.Function2)(ComposableLambdaKt.rememberComposableLambda(368733656, true, ((kotlin.jvm.functions.Function2) (composer, number) -> HudOverlayLayout.renderHudElementContent(flag, hudPanelEntry, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 48);
            if (flag) {
                composer2.startReplaceGroup(-152111440);
                HudElementOverlay.renderElementOverlay(boxScope, hudPanelEntry, composer2, 14 & index2 | HudPanelEntry.STABILITY_FLAGS << 3 | 112 & index << 3);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-420464278);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HudOverlayLayout.recomposeHudElement(hudPanelEntry, flag, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit recomposeHudElement(HudPanelEntry hudPanelEntry, boolean flag, int idx, Composer composer, int changed) {
        renderHudElement(hudPanelEntry, flag, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit recomposeHudOverlay(int idx, Composer composer, int changed) {
        renderHudOverlay(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderHudElementContent(boolean flag, HudPanelEntry hudPanelEntry, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Modifier modifier;
            if (flag) {
                modifier = Modifier.Companion;
                byte sizeDp = 16;
                float dpSize = ComposeUnits.dp((float) sizeDp);
                sizeDp = 16;
                modifier = ComposeUiReflectBridge.SizeKt_sizeIn_qDBjuR0$default(modifier, dpSize, ComposeUnits.dp((float) sizeDp), 0.0F, 0.0F, 12, null);
            } else {
                modifier = Modifier.Companion;
            }
            Modifier modifier2 = modifier;
            byte sizeDp2 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier2);
            hudPanelEntry.getComposableContent().invoke(composer, 0);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final MeasureResult measureHudElement(HudPanelEntry hudPanelEntry, MeasureScope measureScope, Measurable measurable, Constraints constraints) {
        Placeable placeable = ComposeLayout.measure(measurable, ComposeTextUnitReflectBridge.Constraints_copy_Zbe2FdA$default(ComposeUnits.constraintsUnbox(constraints), 0, 0, 0, 0, 10, null));
        return ComposeLayout.layout(measureScope, placeable.getWidth(), placeable.getHeight(), null, ((kotlin.jvm.functions.Function1) placementScope -> HudOverlayLayout.placeHudElement(hudPanelEntry, placeable, (androidx.compose.ui.layout.Placeable.PlacementScope) placementScope)), 4);
    }

    public static final Unit onHudElementResized(HudPanelEntry hudPanelEntry, IntSize intSize) {
        HudLayoutRegistry.INSTANCE.processHudPanel(hudPanelEntry, ComposeUnits.intSizeUnbox(intSize));
        return Unit.INSTANCE;
    }

    public static final Unit renderAllHudElements(boolean flag, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Iterable observableList = HudLayoutRegistry.INSTANCE.getObservableList();
            for (Object item : observableList) {
                HudPanelEntry hudPanelEntry = (HudPanelEntry) item;
                if (HudLayoutRegistry.INSTANCE.isHudPanel(hudPanelEntry)) {
                    composer.startReplaceGroup(-400146558);
                    composer.startMovableGroup(1649660576, hudPanelEntry.getText());
                    renderHudElement(hudPanelEntry, flag, composer, HudPanelEntry.STABILITY_FLAGS);
                    composer.endMovableGroup();
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-400065834);
                    composer.endReplaceGroup();
                }
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final Modifier positionHudElement(Modifier modifier, HudPanelEntry hudPanelEntry) {
        return LayoutModifierKt.layout(modifier, ((kotlin.jvm.functions.Function3) (measureScope, measurable, constraints) -> HudOverlayLayout.measureHudElement(hudPanelEntry, (androidx.compose.ui.layout.MeasureScope) measureScope, (androidx.compose.ui.layout.Measurable) measurable, (androidx.compose.ui.unit.Constraints) constraints)));
    }

    public static final void renderHudOverlay(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-2037567413);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            boolean isState = HudLayoutRegistry.INSTANCE.isState();
            HudEditorOverlayUi.renderSection(isState, ComposableLambdaKt.rememberComposableLambda(1639853808, true, ((kotlin.jvm.functions.Function2) (composer, number) -> HudOverlayLayout.renderAllHudElements(isState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HudOverlayLayout.recomposeHudOverlay(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit placeHudElement(HudPanelEntry hudPanelEntry, Placeable placeable, PlacementScope placementScope) {
        HudLayout state = hudPanelEntry.getState();
        long val;
        if (state != null) {
            HudLayout hudLayout = state;
            int width = placeable.getWidth();
            int height = placeable.getHeight();
            val = HudLayoutRegistry.INSTANCE.resolveTimestamp(hudLayout, ComposeUnits.intSize((long) width << 32 | (long) height & 4294967295L));
        } else {
            val = ComposeUnits.offsetZero();
        }
        long val2 = val;
        int idx = (int) (val2 >> 32);
        int index = MathKt.roundToInt(Float.intBitsToFloat(idx));
        idx = (int) (val2 & 4294967295L);
        ComposeLayout.place(placementScope, placeable, index, MathKt.roundToInt(Float.intBitsToFloat(idx)), 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static final class ElementLaunchEffect extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final HudPanelEntry hudElement;

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (this.hudElement.getState() == null) {
                        HudLayoutRegistry.INSTANCE.processHudPanel(this.hudElement, this.hudElement.getTimestamp());
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((HudOverlayLayout.ElementLaunchEffect) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        public ElementLaunchEffect(HudPanelEntry hudElement2, Continuation continuation) {
            super(2, continuation);
            this.hudElement = hudElement2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new HudOverlayLayout.ElementLaunchEffect(this.hudElement, continuation);
        }
    }
}
