package zip.nebula.client.ui.widget.input;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.ui.unit.IntRect;
import androidx.compose.ui.unit.LayoutDirection;
import androidx.compose.ui.window.PopupPositionProvider;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.compose.adapter.PopupPositionProviderAdapter;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.animation.core.FiniteAnimationSpec;
import androidx.compose.animation.core.MutableTransitionState;
import androidx.compose.animation.core.Transition;
import androidx.compose.animation.core.Transition.Segment;
import androidx.compose.animation.core.TransitionKt;
import androidx.compose.animation.core.TwoWayConverter;
import androidx.compose.animation.core.VectorConvertersKt;
import androidx.compose.foundation.BorderStroke;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.PaddingKt;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.Snapshot;
import androidx.compose.runtime.snapshots.Snapshot.Companion;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.TransformOriginKt;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.window.PopupProperties;
import androidx.compose.ui.window.Popup_skikoKt;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.FloatCompanionObject;
import zip.nebula.client.ui.theme.ThemeColors;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class NebulaDropdownMenu {

    public static final float FACTOR;

    public static final float PRIMARY_FACTOR;

    public static final float SECONDARY_FACTOR;

    public static final float ALTERNATE_FACTOR;

    public static final float FALLBACK_FACTOR;

    public static final float EXTENDED_FACTOR;

    public static final Unit renderContent(float floatVal, DropdownPopupPositionProvider dropdownPopupPositionProvider, androidx.compose.runtime.State state, Shape shape, Function2 block, float floatVal2, ScrollState scrollState, Function3 content, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
            Modifier modifier = ComposeLayout.width(Modifier.Companion, floatVal);
            boolean flag = composer2.changed(dropdownPopupPositionProvider) | composer2.changed(state);
            Object obj = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Modifier modifier2 = modifier;
                item = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> NebulaDropdownMenu.resolveTarget(dropdownPopupPositionProvider, state, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
                modifier = modifier2;
                Function1 callback = (Function1) item;
                composer2.updateRememberedValue(callback);
                item = callback;
            }
            Modifier modifier3 = GraphicsLayerModifierKt.graphicsLayer(modifier, (Function1) item);
            long color = ThemeColors.INSTANCE.surface(composer2, 6);
            byte sizeDp2 = 1;
            sizeDp = 0;
            BorderStroke borderStroke = ComposeUiReflectBridge.BorderStrokeKt_BorderStroke_cXLIe8U(ComposeUnits.dp((float) sizeDp2), ThemeColors.INSTANCE.divider(composer2, 6));
            sizeDp = 4;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            ComposeUiReflectBridge.SurfaceKt_Surface_T9BRK9s(modifier3, shape, color, 0L, 0.0F, dpSize, borderStroke, ComposableLambdaKt.rememberComposableLambda(-198768570, true, ((kotlin.jvm.functions.Function2) (composer, number) -> NebulaDropdownMenu.renderContent(block, floatVal2, scrollState, content, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 12779520, 24);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(Function0 action, Modifier modifier, boolean flag, PaddingValues paddingValues, Function3 content, int idx, int index, Composer composer, int changed) {
        renderSection(action, modifier, flag, paddingValues, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    private static final float getFactor(androidx.compose.runtime.State state) {
        return ((Number) state.getValue()).floatValue();
    }

    public static final Unit resolveStateHolder(androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(getFactor(state));
        return Unit.INSTANCE;
    }

    private static final float getFactorPrimary(androidx.compose.runtime.State state) {
        return ((Number) state.getValue()).floatValue();
    }

    public static final Unit renderContent(boolean flag, Function0 action, float floatVal, float floatVal2, long longVal, Shape shape, Function2 block, Function3 content, int idx, int index, Composer composer, int changed) {
        renderSection(flag, action, floatVal, floatVal2, longVal, shape, block, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget(DropdownPopupPositionProvider dropdownPopupPositionProvider, androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        boolean isActive = dropdownPopupPositionProvider.isActive();
        graphicsLayerScope.setAlpha(getFactorPrimary(state));
        graphicsLayerScope.setScaleX(0.98F + 0.02F * getFactorPrimary(state));
        graphicsLayerScope.setScaleY(0.94F + 0.06F * getFactorPrimary(state));
        graphicsLayerScope.setTranslationY((1.0F - getFactorPrimary(state)) * ComposeGraphicsReflectBridge.GraphicsLayerScope_toPx_0680j_4(graphicsLayerScope, EXTENDED_FACTOR) * (isActive ? 1.0F : -1.0F));
        ComposeGraphicsReflectBridge.GraphicsLayerScope_setTransformOrigin___ExYCQ(graphicsLayerScope, TransformOriginKt.TransformOrigin(0.5F, isActive ? 1.0F : 0.0F));
        return Unit.INSTANCE;
    }

    public static final FiniteAnimationSpec rememberUiValue(Segment segment, Composer composer, int idx) {
        composer.startReplaceGroup(-1282254027);
        FiniteAnimationSpec finiteAnimationSpec = ((Boolean)(segment.getTargetState())).booleanValue() ? ComposeInteraction.tween(110, 0, EasingKt.getFastOutSlowInEasing(), 2) : ComposeInteraction.tween(70, 0, EasingKt.getFastOutLinearInEasing(), 2);
        composer.endReplaceGroup();
        return finiteAnimationSpec;
    }

    public static final Unit renderContentPrimary(boolean flag, Function0 action, float floatVal, float floatVal2, long longVal, Shape shape, Function2 block, Function3 content, int idx, int index, Composer composer, int changed) {
        renderSection(flag, action, floatVal, floatVal2, longVal, shape, block, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(Function2 block, float floatVal, ScrollState scrollState, Function3 content, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            byte sizeDp = 0;
            Modifier Companion = Modifier.Companion;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
            if (block != null) {
                composer.startReplaceGroup(-1149235612);
                block.invoke(composer, 0);
                Modifier modifier2 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                byte sizeDp2 = 1;
                BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height(modifier2, ComposeUnits.dp((float) sizeDp2)), ThemeColors.INSTANCE.divider(composer, 6), null, 2), composer, 0);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1149099150);
                composer.endReplaceGroup();
            }
            byte sizeDp3 = 0;
            Modifier Companion2 = Modifier.Companion;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean flag = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, Companion2);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            Modifier modifier4 = ComposeLayout.verticalScroll(ComposeLayout.heightIn(Modifier.Companion, 0.0F, floatVal, 1), scrollState, false, null, false, 14);
            byte sizeDp4 = 0;
            Vertical top2 = Arrangement.INSTANCE.getTop();
            Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(top2, start2, composer, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy3, modifier4);
            content.invoke(ColumnScopeInstance.INSTANCE, composer, 6 | 112 & sizeDp4 >> 6);
            composer.endNode();
            androidx.compose.runtime.State state = AnimateAsStateKt.animateFloatAsState(scrollState.getValue() > 0 ? 1.0F : 0.0F, ComposeInteraction.tween(150, 0, null, 6), 0.0F, null, null, composer, 48, 28);
            androidx.compose.runtime.State state2 = AnimateAsStateKt.animateFloatAsState(scrollState.getValue() < scrollState.getMaxValue() ? 1.0F : 0.0F, ComposeInteraction.tween(150, 0, null, 6), 0.0F, null, null, composer, 48, 28);
            if (!(getFactorSecondary(state) > 0.0F)) {
                composer.startReplaceGroup(-392843112);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-393183306);
                Modifier modifier6 = boxScope.align(Modifier.Companion, Alignment.Companion.getTopCenter());
                boolean changed = composer.changed(state);
                Object remembered = ComposeStateUtils.remember(composer, changed, () -> ((kotlin.jvm.functions.Function1) graphicsLayerScope -> NebulaDropdownMenu.resolveStateHolderPrimary(state, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope)));
                modifier6 = GraphicsLayerModifierKt.graphicsLayer(modifier6, (Function1) remembered);
                Color[] colors = new Color[] { ComposeGraphics.colorBox(ThemeColors.INSTANCE.surface(composer, 6)), ComposeGraphics.colorBox(ComposeGraphics.colorTransparent()) };
                renderSection(modifier6, CollectionsKt.listOf(colors), composer, 0);
                composer.endReplaceGroup();
            }
            if (!(getFactor(state2) > 0.0F)) {
                composer.startReplaceGroup(-392443336);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-392789296);
                Modifier modifier8 = boxScope.align(Modifier.Companion, Alignment.Companion.getBottomCenter());
                boolean changed2 = composer.changed(state2);
                Object remembered2 = ComposeStateUtils.remember(composer, changed2, () -> ((kotlin.jvm.functions.Function1) graphicsLayerScope -> NebulaDropdownMenu.resolveStateHolder(state2, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope)));
                modifier8 = GraphicsLayerModifierKt.graphicsLayer(modifier8, (Function1) remembered2);
                Color[] colors2 = new Color[] { ComposeGraphics.colorBox(ComposeGraphics.colorTransparent()), ComposeGraphics.colorBox(ThemeColors.INSTANCE.surface(composer, 6)) };
                renderSection(modifier8, CollectionsKt.listOf(colors2), composer, 0);
                composer.endReplaceGroup();
            }
            composer.endNode();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final void renderSection(boolean flag, Function0 action, float floatVal, float floatVal2, long longVal, Shape shape, Function2 block, Function3 content, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1395478455);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(flag) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(floatVal) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(floatVal2) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(longVal) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= (defaultFlags & 32) == 0 && composer2.changed(shape) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((idx & 1572864) == 0) {
            index |= composer2.changedInstance(block) ? 1048576 : 524288;
        }
        if ((idx & 12582912) == 0) {
            index |= composer2.changedInstance(content) ? 8388608 : 4194304;
        }
        if (composer2.shouldExecute((index & 4793491) != 4793490, index & 1)) {
            composer2.startDefaults();
            if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 32) != 0) {
                    index &= -458753;
                }
            } else {
                if ((defaultFlags & 4) != 0) {
                    floatVal = FACTOR;
                }
                if ((defaultFlags & 8) != 0) {
                    floatVal2 = SECONDARY_FACTOR;
                }
                if ((defaultFlags & 16) != 0) {
                    byte sizeDp = 0;
                    byte sizeDp2 = 0;
                    float dpSize = ComposeUnits.dp((float) sizeDp);
                    sizeDp2 = 2;
                    float dpSize2 = ComposeUnits.dp((float) sizeDp2);
                    long val = (long) Float.floatToRawIntBits(dpSize);
                    long val2 = (long) Float.floatToRawIntBits(dpSize2);
                    longVal = ComposeTextUnitReflectBridge.DpOffset_constructor_impl(val << 32 | val2 & 4294967295L);
                }
                if ((defaultFlags & 32) != 0) {
                    byte sizeDp3 = 6;
                    shape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp3));
                    index &= -458753;
                }
                if ((defaultFlags & 64) != 0) {
                    block = null;
                }
            }
            composer2.endDefaults();
            boolean matched = false;
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableTransitionState mutableTransitionState = new MutableTransitionState(false);
                composer2.updateRememberedValue(mutableTransitionState);
                item = mutableTransitionState;
            } else {
                item = (ScopeUpdateScope) obj;
            }
            MutableTransitionState mutableTransitionState2 = (MutableTransitionState) item;
            matched = composer2.changedInstance(mutableTransitionState2) | (index & 14) == 4;
            obj = composer2.rememberedValue();
            if (!matched && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Function0 action2 = () -> NebulaDropdownMenu.resolveMutableTransitionState(mutableTransitionState2, flag);
                composer2.updateRememberedValue(action2);
                item = action2;
            }
            EffectsKt.SideEffect((Function0) item, composer2, 0);
            if (!flag && !(Boolean) mutableTransitionState2.getCurrentState() && mutableTransitionState2.isIdle()) {
                item = composer2.endRestartGroup();
                if (item != null) {
                    final float captured1 = floatVal;
                    final float captured2 = floatVal2;
                    final long captured3 = longVal;
                    final androidx.compose.ui.graphics.Shape captured4 = shape;
                    final kotlin.jvm.functions.Function2 captured5 = block;
                    ((androidx.compose.runtime.ScopeUpdateScope) item).updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaDropdownMenu.renderContent(flag, action, captured1, captured2, captured3, captured4, captured5, content, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            Transition transition = TransitionKt.rememberTransition(mutableTransitionState2, "NebulaDropdownMenu", composer2, 48 | MutableTransitionState.$stable, 0);
            obj = ((kotlin.jvm.functions.Function3) (segment, composer, number) -> NebulaDropdownMenu.rememberUiValue((androidx.compose.animation.core.Transition.Segment) segment, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()));
            String str = "NebulaDropdownMenuProgress";
            short mask = 384;
            Transition transition2 = transition;
            TwoWayConverter vectorConverter = VectorConvertersKt.getVectorConverter(FloatCompanionObject.INSTANCE);
            int index2 = 14 & mask | 896 & mask << 3 | 7168 & mask << 3 | 57344 & mask << 3;
            int index3 = 0;
            if (transition.isSeeking()) {
                composer2.startReplaceGroup(1666827533);
                composer2.endReplaceGroup();
                item = (ScopeUpdateScope) transition.getCurrentState();
            } else {
                composer2.startReplaceGroup(1666573488);
                boolean matched2 = (index2 & 14 ^ 6) > 4 && composer2.changed(transition) || (index2 & 6) == 4;
                Object cachedValue = composer2.rememberedValue();
                if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                    item = (ScopeUpdateScope) cachedValue;
                } else {
                    Companion Companion = Snapshot.Companion;
                    Snapshot currentThreadSnapshot = Companion.getCurrentThreadSnapshot();
                    Function1 callback = currentThreadSnapshot != null ? currentThreadSnapshot.getReadObserver() : null;
                    Snapshot snapshot = Companion.makeCurrentNonObservable(currentThreadSnapshot);
                    Object item2;
                    try {
                        item2 = transition2.getCurrentState();
                    } finally {
                        Companion.restoreNonObservable(currentThreadSnapshot, snapshot, callback);
                    }
                    composer2.updateRememberedValue(item2);
                    item = (ScopeUpdateScope) item2;
                }
                Object item3 = item;
                composer2.endReplaceGroup();
                item = (ScopeUpdateScope) item3;
            }
            Object item4 = item;
            boolean matched3 = (Boolean) item4;
            composer2.startReplaceGroup(-1084408400);
            float amount = matched3 ? 1.0F : 0.0F;
            composer2.endReplaceGroup();
            Float amount2 = amount;
            boolean matched4 = (index2 & 14 ^ 6) > 4 && composer2.changed(transition) || (index2 & 6) == 4;
            boolean matched5 = false;
            Object cachedValue2 = composer2.rememberedValue();
            if (!matched4 && cachedValue2 != Composer.Companion.getEmpty()) {
                item = (ScopeUpdateScope) cachedValue2;
            } else {
                androidx.compose.runtime.State state = SnapshotStateKt.derivedStateOf(new NebulaDropdownMenu.PrimaryHolder(transition));
                composer2.updateRememberedValue(state);
                item = state;
            }
            androidx.compose.runtime.State state2 = (androidx.compose.runtime.State) item;
            item = (ScopeUpdateScope) state2.getValue();
            matched3 = (Boolean) item;
            composer2.startReplaceGroup(-1084408400);
            amount = matched3 ? 1.0F : 0.0F;
            composer2.endReplaceGroup();
            Float amount3 = amount;
            Function3 content2 = (Function3) obj;
            matched5 = (index2 & 14 ^ 6) > 4 && composer2.changed(transition) || (index2 & 6) == 4;
            Object cachedValue3 = composer2.rememberedValue();
            Object item5;
            if (!matched5 && cachedValue3 != Composer.Companion.getEmpty()) {
                item5 = cachedValue3;
            } else {
                item5 = SnapshotStateKt.derivedStateOf(new NebulaDropdownMenu.Holder(transition));
                content2 = (Function3) obj;
                androidx.compose.runtime.State state3 = (androidx.compose.runtime.State) item5;
                composer2.updateRememberedValue(state3);
                item5 = state3;
            }
            androidx.compose.runtime.State state4 = (androidx.compose.runtime.State) item5;
            FiniteAnimationSpec finiteAnimationSpec = (FiniteAnimationSpec) content2.invoke(state4.getValue(), composer2, 112 & index2 >> 3);
            state4 = TransitionKt.createTransitionAnimation(transition, amount2, amount3, finiteAnimationSpec, vectorConverter, str, composer2, 14 & index2 | 57344 & index2 << 9 | 458752 & index2 << 6);
            obj = CompositionLocalsKt.getLocalDensity();
            boolean matched6 = false;
            Object item6 = composer2.consume((CompositionLocal) obj);
            Density density = (Density) item6;
            obj = ScrollKt.rememberScrollState(0, composer2, 0, 1);
            matched6 = composer2.changed(density) | (index & 57344) == 16384;
            Object cachedValue4 = composer2.rememberedValue();
            if (!matched6 && cachedValue4 != Composer.Companion.getEmpty()) {
                item = (ScopeUpdateScope) cachedValue4;
            } else {
                index2 = ComposeTextUnitReflectBridge.Density_roundToPx_0680j_4(density, ComposeTextUnitReflectBridge.DpOffset_getX_D9Ej5fM(longVal));
                index3 = ComposeTextUnitReflectBridge.Density_roundToPx_0680j_4(density, ComposeTextUnitReflectBridge.DpOffset_getY_D9Ej5fM(longVal));
                matched5 = false;
                cachedValue2 = new DropdownPopupPositionProvider(ComposeUnits.intOffset((long) index2 << 32 | (long) index3 & 4294967295L), ComposeTextUnitReflectBridge.Density_roundToPx_0680j_4(density, FALLBACK_FACTOR), null);
                composer2.updateRememberedValue(cachedValue2);
                item = (ScopeUpdateScope) cachedValue2;
            }
            DropdownPopupPositionProvider dropdownPopupPositionProvider = (DropdownPopupPositionProvider) item;
            final float captured6 = floatVal;
            final androidx.compose.runtime.State captured7 = state4;
            final androidx.compose.ui.graphics.Shape captured8 = shape;
            final kotlin.jvm.functions.Function2 captured9 = block;
            final float captured10 = floatVal2;
            final androidx.compose.foundation.ScrollState captured11 = (ScrollState) obj;
            Popup_skikoKt.Popup(dropdownPopupPositionProvider, action, new PopupProperties(true, false, false, false, false, ((30) != 0), ((Boolean)(null)).booleanValue()), (((kotlin.jvm.functions.Function2) ComposableLambdaKt.rememberComposableLambda(-1783992469, true, ((kotlin.jvm.functions.Function2) (composer, number) -> NebulaDropdownMenu.renderContent(captured6, dropdownPopupPositionProvider, captured7, captured8, captured9, captured10, captured11, content, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 3456 | 112 & index, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final float captured12 = floatVal;
            final float captured13 = floatVal2;
            final long captured14 = longVal;
            final androidx.compose.ui.graphics.Shape captured15 = shape;
            final kotlin.jvm.functions.Function2 captured16 = block;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaDropdownMenu.renderContentPrimary(flag, action, captured12, captured13, captured14, captured15, captured16, content, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final void renderSection(Function0 action, Modifier modifier, boolean flag, PaddingValues paddingValues, Function3 content, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-923716071);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(action) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(flag) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(paddingValues) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(content) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 4) != 0) {
                flag = false;
            }
            if ((defaultFlags & 8) != 0) {
                byte sizeDp = 12;
                float dpSize = ComposeUnits.dp((float) sizeDp);
                sizeDp = 6;
                paddingValues = ComposeUiReflectBridge.PaddingKt_PaddingValues_YgX7TsA(dpSize, ComposeUnits.dp((float) sizeDp));
            }
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = obj;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long val;
            if (flag) {
                composer2.startReplaceGroup(1367102572);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.15F);
                composer2.endReplaceGroup();
                val = color;
            } else if (isStateHolder(state)) {
                composer2.startReplaceGroup(1367104652);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(1367106116);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, ComposeInteraction.tween(90, 0, null, 6), null, null, composer2, 48, 12);
            Modifier modifier2 = PaddingKt.padding(ComposeInteraction.clickable(ComposeInteraction.pointerHoverIcon(ComposeGraphics.backgroundDefault(ComposeInteraction.hoverable(ComposeLayout.defaultMinSize(ComposeLayout.fillMaxWidth(modifier, 0.0F, 1), 0.0F, PRIMARY_FACTOR, 1), mutableInteractionSource2, false, 2), resolveTimestamp(state2), null, 2), PointerIcon.Companion.getHand(), false, 2), mutableInteractionSource2, null, false, null, null, action, 28), paddingValues);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            int index2 = 384 | 7168 & index >> 3;
            obj = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy((androidx.compose.foundation.layout.Arrangement.Horizontal) obj, centerVertically, composer2, 14 & index2 >> 3 | 112 & index2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            content.invoke(RowScopeInstance.INSTANCE, composer2, 6 | 112 & index2 >> 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured17 = modifier;
            final boolean captured18 = flag;
            final androidx.compose.foundation.layout.PaddingValues captured19 = paddingValues;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaDropdownMenu.renderContent(action, captured17, captured18, captured19, content, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static {
        short shortVal = 160;
        FACTOR = ComposeUnits.dp((float) shortVal);
        byte byteVal = 36;
        PRIMARY_FACTOR = ComposeUnits.dp((float) byteVal);
        float floatVal = PRIMARY_FACTOR;
        float floatVal2 = 8.5F;
        SECONDARY_FACTOR = ComposeUnits.dp(floatVal * floatVal2 + 0.0F);
        byteVal = 16;
        ALTERNATE_FACTOR = ComposeUnits.dp((float) byteVal);
        byteVal = 4;
        FALLBACK_FACTOR = ComposeUnits.dp((float) byteVal);
        byteVal = 4;
        EXTENDED_FACTOR = ComposeUnits.dp((float) byteVal);
    }

    public static final Unit renderContent(Modifier modifier, List list, int idx, Composer composer, int changed) {
        renderSection(modifier, list, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final void renderSection(Modifier modifier, List list, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1407708590);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            BoxKt.Box(ComposeUiReflectBridge.BackgroundKt_background$default(ComposeLayout.height(ComposeLayout.fillMaxWidth(modifier, 0.0F, 1), ALTERNATE_FACTOR), ComposeGraphicsReflectBridge.Brush$Companion_verticalGradient_8A_3gB4$default(androidx.compose.ui.graphics.Brush.Companion, list, 0.0F, 0.0F, 0, 14, null), null, 0.0F, 6, null), composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaDropdownMenu.renderContent(modifier, list, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveStateHolderPrimary(androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(getFactorSecondary(state));
        return Unit.INSTANCE;
    }

    public static final Unit resolveMutableTransitionState(MutableTransitionState mutableTransitionState, boolean flag) {
        mutableTransitionState.setTargetState(flag);
        return Unit.INSTANCE;
    }

    private static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final float getFactorSecondary(androidx.compose.runtime.State state) {
        return ((Number) state.getValue()).floatValue();
    }

    public static final class Holder implements Function0 {

        public final Transition transition;

        public Holder(Transition transition2) {
            this.transition = transition2;
        }

        public final Segment getSegment() {
            return this.transition.getSegment();
        }

        @Override
        public Object invoke() {
            return this.getSegment();
        }
    }

    public static final class PrimaryHolder implements Function0 {

        public final Transition transition;

        public PrimaryHolder(Transition transition2) {
            this.transition = transition2;
        }

        @Override
        public final Object invoke() {
            return this.transition.getTargetState();
        }
    }

    public static final class DropdownPopupPositionProvider extends PopupPositionProviderAdapter {

        public final long lastTimestamp;

        public final int counter;

        public boolean active;

        public DropdownPopupPositionProvider(long lastTimestamp2, int counter2) {
            this.lastTimestamp = lastTimestamp2;
            this.counter = counter2;
        }

        public final boolean isActive() {
            return this.active;
        }

        public long calculatePosition_llwVHH4(IntRect intRect, long longVal, LayoutDirection layoutDirection, long longVal2) {
            int idx = switch(layoutDirection) {
                case Ltr ->
                    intRect.getLeft() + ComposeTextUnitReflectBridge.IntOffset_getX_impl(this.lastTimestamp);
                case Rtl ->
                    {
                        yield intRect.getRight() - (int) (longVal2 >> 32) - ComposeTextUnitReflectBridge.IntOffset_getX_impl(this.lastTimestamp);
                    }
                default ->
                    throw new NoWhenBranchMatchedException();
            };
            int index = 0;
            int index2 = (int) (longVal >> 32) - this.counter;
            index = 0;
            int index3 = RangesKt.coerceAtLeast(index2 - (int) (longVal2 >> 32), this.counter);
            int index4 = RangesKt.coerceIn(idx, this.counter, index3);
            int index5 = intRect.getBottom() + ComposeTextUnitReflectBridge.IntOffset_getY_impl(this.lastTimestamp);
            index2 = intRect.getTop() - ComposeTextUnitReflectBridge.IntOffset_getY_impl(this.lastTimestamp);
            index = index2 - (int) (longVal2 & 4294967295L);
            index2 = (int) (longVal & 4294967295L) - this.counter;
            int index6 = RangesKt.coerceAtLeast(index2 - (int) (longVal2 & 4294967295L), this.counter);
            int index7 = index5 <= index6 ? index5 : (index >= this.counter ? index : RangesKt.coerceIn(index5, this.counter, index6));
            this.active = index7 == index && index7 != index5;
            return ComposeUnits.intOffset((long) index4 << 32 | (long) index7 & 4294967295L);
        }

        public DropdownPopupPositionProvider(long longVal, int idx, DefaultConstructorMarker defaultMarker) {
            this(longVal, idx);
        }


    }
}
