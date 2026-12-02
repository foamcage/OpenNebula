package zip.nebula.client.ui.screen.settings;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.animation.ContentTransform;
import androidx.compose.animation.EnterExitTransitionKt;
import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.AnimationSpecKt;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.gestures.ScrollExtensionsKt;
import androidx.compose.foundation.gestures.ScrollableState;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.BoxWithConstraintsKt;
import androidx.compose.foundation.layout.BoxWithConstraintsScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListItemInfo;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.Snapshot;
import androidx.compose.runtime.snapshots.Snapshot.Companion;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.Dp;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.flow.Flow;
import kotlinx.coroutines.flow.FlowCollector;
import kotlinx.coroutines.flow.FlowKt;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.ui.compose.runtime.GuiNavigationLocals;
import zip.nebula.client.ui.compose.input.ScrollHostCompositionLocal;
import zip.nebula.client.ui.compose.runtime.SuspendEditGuard;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ScrollFadeModifiers;
import zip.nebula.client.ui.widget.surface.SettingHeaderTag;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class ModuleSettingsBodyUi {

    public static final RoundedCornerShape CORNER_SHAPE;

    public static final float FACTOR;

    public static final float PRIMARY_FACTOR;

    public static final float SECONDARY_FACTOR;

    public static final Unit renderContent(ModuleBase moduleBase, Map map, ModuleNavigationState moduleNavigationState, LinkedHashMap map2, List list, Function1 callback, BoxWithConstraintsScope boxWithConstraintsScope, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(boxWithConstraintsScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            float amount = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(boxWithConstraintsScope);
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                float amount2 = FACTOR;
                float dpSize = ComposeUnits.dp(amount - amount2 + 0.0F);
                byte sizeDp = 2;
                dpSize = ComposeUnits.dp(dpSize / (float) sizeDp + 0.0F);
                amount2 = FACTOR;
                float amount3 = SECONDARY_FACTOR;
                amount2 = ComposeUnits.dp(amount2 + amount3 + 0.0F);
                int index2 = (int) (dpSize / amount2);
                item = (Integer) map.get(moduleBase.getModuleName());
                Integer intVal = RangesKt.coerceAtLeast(((Number)((item != null ? item : 0))).intValue() - index2, 0);
                composer.updateRememberedValue(intVal);
                item = intVal;
            } else {
                item = obj;
            }
            LazyListState lazyListState = LazyListStateKt.rememberLazyListState(((Number) item).intValue(), 0, composer, 6, 2);
            item = ComposeStateUtils.remember(composer, () -> new SuspendEditGuard());
            SuspendEditGuard suspendEditGuard2 = (SuspendEditGuard) item;
            boolean changed = composer.changed(lazyListState);
            Object cachedValue = composer.rememberedValue();
            byte sizeDp2 = 0;
            if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                Function0 action = () -> ModuleSettingsBodyUi.resolvePair(lazyListState);
                composer.updateRememberedValue(action);
                item = action;
            }
            Function0 action2 = (Function0) item;
            Object cachedValue2 = composer.rememberedValue();
            byte sizeDp3 = 0;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(null);
                composer.updateRememberedValue(state);
                item = state;
            } else {
                item = cachedValue2;
            }
            MutableState state2 = (MutableState) item;
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            sizeDp2 = 0;
            sizeDp3 = 0;
            Object item2 = composer.consume(localDensity);
            Density density = (Density) item2;
            sizeDp2 = 0;
            sizeDp3 = 56;
            float pxValue = ComposeUnits.densityToPx(density, ComposeUnits.dp((float) sizeDp3));
            sizeDp2 = 0;
            byte sizeDp4 = 0;
            item2 = composer.rememberedValue();
            if (item2 == Composer.Companion.getEmpty()) {
                MutableState state3 = ComposeStateUtils.mutableStateOf(true);
                composer.updateRememberedValue(state3);
                item = state3;
            } else {
                item = item2;
            }
            MutableState state4 = (MutableState) item;
            item = moduleBase;
            sizeDp2 = ((composer.changedInstance(map) | composer.changedInstance(moduleBase) | composer.changedInstance(suspendEditGuard2) | composer.changed(action2) | composer.changed(lazyListState) | composer.changed(pxValue)) ? (byte) 1 : (byte) 0);
            sizeDp4 = 0;
            item2 = composer.rememberedValue();
            Object item3;
            if (((sizeDp2) == 0) && item2 != Composer.Companion.getEmpty()) {
                item3 = item2;
            } else {
                item3 = new ModuleSettingsBodyUi.AsyncTask(map, moduleBase, state4, suspendEditGuard2, action2, lazyListState, pxValue, null);
                item = moduleBase;
                Function2 block = (Function2) item3;
                composer.updateRememberedValue(block);
                item3 = block;
            }
            EffectsKt.LaunchedEffect(item, (Function2) item3, composer, ModuleBase.STABILITY_FLAGS);
            sizeDp4 = 0;
            item = ComposeStateUtils.remember(composer, () -> moduleNavigationState.getCategoryScrollRequest());
            SettingHeaderTag settingHeaderTag = (SettingHeaderTag) item;
            item = moduleNavigationState.getCategoryScrollRequest();
            sizeDp4 = ((composer.changedInstance(moduleNavigationState) | composer.changedInstance(settingHeaderTag) | composer.changedInstance(map2) | composer.changedInstance(suspendEditGuard2) | composer.changed(action2) | composer.changed(lazyListState)) ? (byte) 1 : (byte) 0);
            Object cachedValue3 = composer.rememberedValue();
            if (((sizeDp4) == 0) && cachedValue3 != Composer.Companion.getEmpty()) {
                item3 = cachedValue3;
            } else {
                SettingHeaderTag settingHeaderTag2 = (SettingHeaderTag) item;
                item3 = new ModuleSettingsBodyUi.AlternateAsyncTask(moduleNavigationState, settingHeaderTag, map2, suspendEditGuard2, action2, state2, lazyListState, null);
                item = settingHeaderTag2;
                Function2 block2 = (Function2) item3;
                composer.updateRememberedValue(block2);
                item3 = block2;
            }
            EffectsKt.LaunchedEffect(item, (Function2) item3, composer, SettingHeaderTag.STABILITY_FLAGS);
            item = lazyListState;
            sizeDp4 = ((composer.changed(action2) | composer.changedInstance(suspendEditGuard2) | composer.changed(lazyListState) | composer.changedInstance(list) | composer.changedInstance(moduleNavigationState)) ? (byte) 1 : (byte) 0);
            Object cachedValue4 = composer.rememberedValue();
            if (((sizeDp4) == 0) && cachedValue4 != Composer.Companion.getEmpty()) {
                item3 = cachedValue4;
            } else {
                item3 = new ModuleSettingsBodyUi.PrimaryAsyncTask(action2, suspendEditGuard2, lazyListState, list, moduleNavigationState, null);
                item = lazyListState;
                Function2 block3 = (Function2) item3;
                composer.updateRememberedValue(block3);
                item3 = block3;
            }
            EffectsKt.LaunchedEffect(item, (Function2) item3, composer, 0);
            item = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            sizeDp4 = 40;
            Modifier modifier = ScrollFadeModifiers.applySmoothWheelScroll(ScrollFadeModifiers.applyEdgeScrollFade((Modifier) item, lazyListState, ComposeUnits.dp((float) sizeDp4), composer, 390), lazyListState, composer, 0);
            byte sizeDp5 = 14;
            PaddingValues paddingValues = ComposeUiReflectBridge.PaddingKt_PaddingValues_YgX7TsA$default(ComposeUnits.dp((float) sizeDp5), 0.0F, 2, null);
            item2 = ComposeLayout.spacedBy(SECONDARY_FACTOR);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            item = modifier;
            item3 = lazyListState;
            PaddingValues paddingValues2 = paddingValues;
            boolean matched = false;
            Horizontal horizontal = (Horizontal) item2;
            Vertical vertical = centerVertically;
            Object item4 = null;
            boolean matched2 = false;
            Object item5 = null;
            Object item6 = null;
            boolean matched3 = composer.changedInstance(list) | composer.changedInstance(moduleBase) | composer.changed(callback);
            Object cachedValue5 = composer.rememberedValue();
            Object item7;
            if (!matched3 && cachedValue5 != Composer.Companion.getEmpty()) {
                item7 = cachedValue5;
            } else {
                Object item8 = null;
                Object item9 = null;
                boolean matched4 = false;
                Object item10 = null;
                Horizontal horizontal2 = horizontal;
                boolean matched5 = false;
                Function1 callback2 = lazyListScope -> ModuleSettingsBodyUi.resolveItems(list, moduleBase, callback, state2, (androidx.compose.foundation.lazy.LazyListScope) lazyListScope);
                item = modifier;
                item3 = lazyListState;
                paddingValues2 = paddingValues;
                matched = matched5;
                horizontal = horizontal2;
                vertical = centerVertically;
                item4 = item10;
                matched2 = matched4;
                item5 = item9;
                item6 = item8;
                composer.updateRememberedValue(callback2);
                item7 = callback2;
            }
            LazyDslKt.LazyRow((Modifier) item, (LazyListState) item3, paddingValues2, matched, horizontal, vertical, (FlingBehavior) item4, matched2, (OverscrollEffect) item5, (LazyLayoutCacheWindow) item6, (Function1) item7, composer, 221568, 0, 968);
            item = boxWithConstraintsScope;
            sizeDp2 = 14;
            ThemedScrollbars.renderHorizontalLazyListScrollbar((BoxScope) item, lazyListState, null, null, 0.0F, ComposeUnits.dp((float) sizeDp2), 0.0F, composer, 196608 | 14 & index, 46);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final float getFactor(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    private static final boolean isUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    public static final Unit renderContent(ModuleBase moduleBase, boolean flag, boolean flag2, Function0 action, int idx, Composer composer, int changed) {
        renderSectionAlt(moduleBase, flag, flag2, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit renderContent(ModuleBase moduleBase, List list, Function1 callback, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(moduleBase, list, callback, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final void renderSection(ModuleBase moduleBase2, List list, Function1 callback, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(751930716);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(moduleBase2) : composer2.changedInstance(moduleBase2)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            CompositionLocal local_search_query = GuiNavigationLocals.getLOCAL_SEARCH_QUERY();
            Object obj = composer2.consume(local_search_query);
            String str = (String) obj;
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 6;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            renderSectionPrimary(moduleBase2, list, callback, action, composer2, ModuleBase.STABILITY_FLAGS | 14 & index | 112 & index | 896 & index | 7168 & index);
            Modifier modifier3 = ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
            ModuleBase moduleBase3 = moduleBase2;
            Modifier modifier4 = modifier3;
            boolean flag = (index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(list);
            Object cachedValue = composer2.rememberedValue();
            Object item;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                Function1 callback2 = animatedContentTransitionScope -> ModuleSettingsBodyUi.resolveContentTransform(list, (androidx.compose.animation.AnimatedContentTransitionScope) animatedContentTransitionScope);
                moduleBase3 = moduleBase2;
                modifier4 = modifier3;
                composer2.updateRememberedValue(callback2);
                item = callback2;
            }
            AnimatedContentKt.AnimatedContent(moduleBase3, modifier4, (Function1) item, null, "ModuleSettingsBody", null, ((kotlin.jvm.functions.Function4)(ComposableLambdaKt.rememberComposableLambda(-8584703, true, ((kotlin.jvm.functions.Function4) (animatedContentScope, moduleBase, composer, number) -> ModuleSettingsBodyUi.renderContentAlt(str, (androidx.compose.animation.AnimatedContentScope) animatedContentScope, (ModuleBase) moduleBase, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 1597440 | ModuleBase.STABILITY_FLAGS | 14 & index, 40);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsBodyUi.renderContentPrimary(moduleBase2, list, callback, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final void resetUiState(MutableState state, String str) {
        state.setValue(str);
    }

    private static final float resolveFactor(androidx.compose.runtime.State state) {
        return ComposeUnits.dpUnbox((Dp) state.getValue());
    }

    private static final long resolveTimestampPrimary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit renderContentAlt(ModuleBase moduleBase, List list, Function1 callback, Function0 action, int idx, Composer composer, int changed) {
        renderSectionPrimary(moduleBase, list, callback, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Object resolveLazyListState(LazyListState lazyListState, int idx, float floatVal, Continuation continuation) {
        return resolveLazyListStatePrimary(lazyListState, idx, floatVal, continuation);
    }

    public static final Unit resolveAnimatable(Animatable animatable, GraphicsLayerScope graphicsLayerScope) {
        byte sizeDp = 56;
        graphicsLayerScope.setTranslationX(ComposeGraphicsReflectBridge.GraphicsLayerScope_toPx_0680j_4(graphicsLayerScope, ComposeUnits.dp((float) sizeDp)) * (1.0F - KotlinReflectBridge.unboxFloat(animatable.getValue())));
        graphicsLayerScope.setAlpha(KotlinReflectBridge.unboxFloat(animatable.getValue()));
        return Unit.INSTANCE;
    }

    private static final void renderSection(Function0 action, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(456349070);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(action) ? 4 : 2);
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
            Object obj = composer2.rememberedValue();
            byte sizeDp = 0;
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
            if (isStateHolderPrimary(state)) {
                composer2.startReplaceGroup(464802113);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(464803097);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            long val2;
            if (isStateHolderPrimary(state)) {
                composer2.startReplaceGroup(464806139);
                long color2 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color2;
            } else {
                composer2.startReplaceGroup(464807131);
                long color3 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, null, null, null, composer2, 0, 14);
            obj = AnimateAsStateKt.animateFloatAsState(isStateHolderPrimary(state) ? 1.0F : 0.0F, ComposeUiReflectBridge.AnimationSpecKt_spring$default(0.0F, 400.0F, null, 5, null), 0.0F, null, null, composer2, 48, 28);
            sizeDp = 36;
            item = ComposeLayout.size(modifier, ComposeUnits.dp((float) sizeDp));
            sizeDp = 8;
            Modifier modifier2 = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.backgroundDefault(ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), resolveTimestampFallback(state2), null, 2), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp2 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            Painter painter = ComposeImageResources.rememberIconPainter("layout-grid", composer2, 6);
            long val3 = resolveTimestampPrimary(state3);
            item = Modifier.Companion;
            byte sizeDp3 = 16;
            boolean matched2 = false;
            item = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp3));
            matched2 = composer2.changed(obj);
            Object cachedValue = composer2.rememberedValue();
            Object item2;
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Modifier modifier4 = (Modifier) item;
                final androidx.compose.runtime.State captured1 = (androidx.compose.runtime.State) obj;
                item2 = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> ModuleSettingsBodyUi.resolveStateHolderPrimary(captured1, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
                item = modifier4;
                Function1 callback = (Function1) item2;
                composer2.updateRememberedValue(callback);
                item2 = callback;
            }
            Modifier modifier5 = GraphicsLayerModifierKt.graphicsLayer((Modifier) item, (Function1) item2);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier5, val3, composer2, 48 | Painter.$stable, 0);
            painter = ComposeImageResources.rememberIconPainter("chevron-left", composer2, 6);
            val3 = resolveTimestampPrimary(state3);
            item = Modifier.Companion;
            sizeDp3 = 16;
            matched2 = false;
            item = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp3));
            matched2 = composer2.changed(obj);
            cachedValue = composer2.rememberedValue();
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Modifier modifier6 = (Modifier) item;
                final androidx.compose.runtime.State captured2 = (androidx.compose.runtime.State) obj;
                item2 = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> ModuleSettingsBodyUi.resolveStateHolder(captured2, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
                item = modifier6;
                Function1 callback2 = (Function1) item2;
                composer2.updateRememberedValue(callback2);
                item2 = callback2;
            }
            modifier5 = GraphicsLayerModifierKt.graphicsLayer((Modifier) item, (Function1) item2);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Back to all modules", modifier5, val3, composer2, 48 | Painter.$stable, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured3 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsBodyUi.renderContent(action, captured3, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContent(ModuleBase moduleBase, String str, int idx, Composer composer, int changed) {
        renderSection(moduleBase, str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final int resolveCount(int idx, int index) {
        return -idx * index / 14;
    }

    private static final long resolveTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final String resolveText(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    public static final Unit renderContent(Function0 action, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(action, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    private static final long resolveTimestampAlternate(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final boolean isUiStatePrimary(MutableState state) {
        return isUiState(state);
    }

    private static final float getFactorPrimary(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    private static final void renderSection(ModuleBase moduleBase, List list, Function1 callback, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1530556154);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(moduleBase) : composer2.changedInstance(moduleBase)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(modifier) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 8) != 0) {
                modifier = Modifier.Companion;
            }
            CompositionLocal local_scroll_host = ScrollHostCompositionLocal.getLOCAL_SCROLL_HOST();
            boolean flag = false;
            boolean matched = false;
            Object obj = composer2.consume(local_scroll_host);
            ModuleNavigationState moduleNavigationState = (ModuleNavigationState) obj;
            flag = (index & 112) == 32 || (index & 64) != 0 && composer2.changed(list);
            matched = false;
            obj = composer2.rememberedValue();
            boolean matched2 = false;
            Object item5;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item5 = obj;
            } else {
                List listBuilder = CollectionsKt.createListBuilder();
                List list2 = listBuilder;
                String str = null;
                Iterable iterable = list;
                for (Object item : iterable) {
                    ModuleBase moduleBase2 = (ModuleBase) item;
                    if (str != null && !Objects.equals(moduleBase2.getCategoryName(), str)) {
                        list2.add(new ModuleFilterChipItem.CategorySeparator(moduleBase2.getCategoryName()));
                    }
                    str = moduleBase2.getCategoryName();
                    list2.add(new ModuleFilterChipItem.ModuleChip(moduleBase2));
                }
                List list3 = CollectionsKt.build(listBuilder);
                composer2.updateRememberedValue(list3);
                item5 = list3;
            }
            List list4 = (List) item5;
            matched = composer2.changed(list4);
            Object cachedValue = composer2.rememberedValue();
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item5 = cachedValue;
            } else {
                Iterable iterable2 = CollectionsKt.withIndex(list4);
                Collection list5 = new ArrayList();
                for (Object item2 : iterable2) {
                    IndexedValue indexed = (IndexedValue) item2;
                    if (indexed.getValue() instanceof ModuleFilterChipItem.ModuleChip) {
                        list5.add(item2);
                    }
                }
                iterable2 = (List) list5;
                int index2 = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable2, 10)), 16);
                Map map = new LinkedHashMap(index2);
                for (Object item3 : iterable2) {
                    IndexedValue indexed2 = (IndexedValue) item3;
                    int index3 = indexed2.component1();
                    ModuleFilterChipItem moduleFilterChipItem = (ModuleFilterChipItem) indexed2.component2();
                    Pair pair = TuplesKt.to(((ModuleFilterChipItem.ModuleChip) moduleFilterChipItem).getModule().getModuleName(), index3);
                    map.put(pair.getFirst(), pair.getSecond());
                }
                composer2.updateRememberedValue(map);
                item5 = map;
            }
            Map map2 = (Map) item5;
            boolean changed = composer2.changed(list4);
            matched2 = false;
            Object cachedValue2 = composer2.rememberedValue();
            if (!changed && cachedValue2 != Composer.Companion.getEmpty()) {
                item5 = cachedValue2;
            } else {
                LinkedHashMap map3 = new LinkedHashMap();
                Iterable iterable3 = list4;
                int index4 = 0;
                for (Object item4 : iterable3) {
                    int index5 = index4++;
                    if (index5 < 0) {
                        CollectionsKt.throwIndexOverflow();
                    }
                    ModuleFilterChipItem moduleFilterChipItem2 = (ModuleFilterChipItem) item4;
                    map3.putIfAbsent(moduleFilterChipItem2.getLabel(), Integer.valueOf(index5));
                }
                composer2.updateRememberedValue(map3);
                item5 = map3;
            }
            LinkedHashMap map4 = (LinkedHashMap) item5;
            matched2 = false;
            item5 = ComposeStateUtils.remember(composer2, () -> ComposeInteraction.animatable(0.0F, 0.0F, 2));
            Animatable animatable2 = (Animatable) item5;
            item5 = Unit.INSTANCE;
            matched2 = composer2.changedInstance(animatable2);
            Object remembered = ComposeStateUtils.remember(composer2, matched2, () -> new ModuleSettingsBodyUi.SecondaryAsyncTask(animatable2, null));
            EffectsKt.LaunchedEffect(item5, (Function2) remembered, composer2, 6);
            item5 = modifier;
            matched2 = composer2.changedInstance(animatable2);
            Object cachedValue3 = composer2.rememberedValue();
            if (!matched2 && cachedValue3 != Composer.Companion.getEmpty()) {
                remembered = cachedValue3;
            } else {
                remembered = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> ModuleSettingsBodyUi.resolveAnimatable(animatable2, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
                item5 = modifier;
                Function1 callback2 = (Function1) remembered;
                composer2.updateRememberedValue(callback2);
                remembered = callback2;
            }
            BoxWithConstraintsKt.BoxWithConstraints(GraphicsLayerModifierKt.graphicsLayer((Modifier) item5, (Function1) remembered), null, false, (((kotlin.jvm.functions.Function3) ComposableLambdaKt.rememberComposableLambda(-946909968, true, ((kotlin.jvm.functions.Function3) (boxWithConstraintsScope, composer, number) -> ModuleSettingsBodyUi.renderContent(moduleBase, map2, moduleNavigationState, map4, list4, callback, (androidx.compose.foundation.layout.BoxWithConstraintsScope) boxWithConstraintsScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 3072, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured4 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsBodyUi.renderContent(moduleBase, list, callback, captured4, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final long resolveTimestampFallback(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final int resolveCountPrimary(int idx, int index) {
        return idx * index / 10;
    }

    private static final void renderSection(ModuleBase moduleBase, String str2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1904968916);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(moduleBase) : composer2.changedInstance(moduleBase)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            CompositionLocal local_scroll_host = ScrollHostCompositionLocal.getLOCAL_SCROLL_HOST();
            Object obj = composer2.consume(local_scroll_host);
            ModuleNavigationState moduleNavigationState = (ModuleNavigationState) obj;
            ConfigManager configManager = moduleBase.getConfigManager();
            String text = str2;
            local_scroll_host = GuiNavigationLocals.getLOCAL_CLOSE_CALLBACK();
            obj = composer2.consume(local_scroll_host);
            Function0 action = (Function0) obj;
            String moduleName = moduleBase.getModuleName();
            CharSequence description = moduleBase.getDescription();
            Object item;
            if (description.length() == 0) {
                String text2 = moduleName;
                Function0 action2 = action;
                ConfigManager configManager2 = configManager;
                String text3 = "No description provided.";
                configManager = configManager2;
                text = str2;
                action = action2;
                moduleName = text2;
                item = text3;
            } else {
                item = description;
            }
            item = (String) item;
            String text4 = moduleBase.getModuleName() + " has nothing to configure.";
            Object item2 = null;
            boolean matched = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(moduleBase);
            Object cachedValue = composer2.rememberedValue();
            Object item3;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item3 = cachedValue;
            } else {
                Object item4 = null;
                String text5 = text4;
                String text6 = (String) item;
                String text7 = moduleName;
                Function0 action3 = action;
                String text8 = text;
                ConfigManager configManager3 = configManager;
                Companion Companion = Snapshot.Companion;
                Snapshot currentThreadSnapshot = Companion.getCurrentThreadSnapshot();
                Function1 callback = currentThreadSnapshot != null ? currentThreadSnapshot.getReadObserver() : null;
                Snapshot snapshot = Companion.makeCurrentNonObservable(currentThreadSnapshot);
                String text9;
                try {
                    text9 = moduleNavigationState.getActiveGroup(moduleBase);
                } finally {
                    Companion.restoreNonObservable(currentThreadSnapshot, snapshot, callback);
                }
                configManager = configManager3;
                text = text8;
                action = action3;
                moduleName = text7;
                item = text6;
                text4 = text5;
                item2 = item4;
                composer2.updateRememberedValue(text9);
                item3 = text9;
            }
            item3 = (String) item3;
            matched = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(moduleBase);
            Object remembered = ComposeStateUtils.remember(composer2, matched, () -> moduleNavigationState.consumePendingFocusSetting());
            remembered = (Setting) remembered;
            matched = composer2.changedInstance(moduleNavigationState) | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(moduleBase));
            Object remembered2 = ComposeStateUtils.remember(composer2, matched, () -> (Function1) (str -> ModuleSettingsBodyUi.resolveTarget(moduleNavigationState, moduleBase, (java.lang.String) str)));
            ModuleSettingsListUi.renderSection(configManager, text, action, moduleName, (String) item, text4, (Modifier) item2, (String) item3, (Setting) remembered, (Function1) remembered2, composer2, ConfigManager.STABILITY_FLAGS | 112 & index, 64);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsBodyUi.renderContent(moduleBase, str2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final void renderSection(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1045793299);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 8;
            Companion = ComposeLayout.paddingHVDefault(Companion, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            sizeDp = 2;
            Companion = ComposeLayout.width(Companion, ComposeUnits.dp((float) sizeDp));
            sizeDp = 36;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(Companion, ComposeUnits.dp((float) sizeDp)), RoundedCornerShapeKt.getCircleShape()), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.35F), null, 2), composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsBodyUi.renderContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final void processUiState(MutableState state, boolean flag) {
        resetUiStateAlt(state, flag);
    }

    private static final void renderSectionPrimary(ModuleBase moduleBase, List list, Function1 callback, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1584107093);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(moduleBase) : composer2.changedInstance(moduleBase)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 6;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            Modifier modifier3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 80;
            Modifier modifier4 = ComposeGraphics.backgroundDefault(ComposeLayout.height(modifier3, ComposeUnits.dp((float) sizeDp2)), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), 0.35F), null, 2);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 384;
            Horizontal start2 = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(start2, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier Companion = Modifier.Companion;
            byte sizeDp3 = 16;
            renderSection(action, ComposeLayout.paddingLTRB(Companion, ComposeUnits.dp((float) sizeDp3), 0.0F, 0.0F, 0.0F, 14), composer2, 48 | 14 & index >> 9, 0);
            modifier3 = Modifier.Companion;
            sizeDp3 = 12;
            modifier3 = ComposeLayout.paddingLTRB(modifier3, ComposeUnits.dp((float) sizeDp3), 0.0F, 0.0F, 0.0F, 14);
            sizeDp3 = 1;
            modifier3 = ComposeLayout.width(modifier3, ComposeUnits.dp((float) sizeDp3));
            sizeDp3 = 32;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height(modifier3, ComposeUnits.dp((float) sizeDp3)), ThemeColors.INSTANCE.divider(composer2, 6), null, 2), composer2, 0);
            renderSection(moduleBase, list, callback, ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1), composer2, ModuleBase.STABILITY_FLAGS | 14 & index | 112 & index | 896 & index, 0);
            composer2.endNode();
            modifier3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp2 = 1;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height(modifier3, ComposeUnits.dp((float) sizeDp2)), ThemeColors.INSTANCE.divider(composer2, 6), null, 2), composer2, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsBodyUi.renderContentAlt(moduleBase, list, callback, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final long resolveTimestampExtended(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit resolveStateHolder(androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(getFactorPrimary(state));
        byte sizeDp = 4;
        graphicsLayerScope.setTranslationX(ComposeGraphicsReflectBridge.GraphicsLayerScope_toPx_0680j_4(graphicsLayerScope, ComposeUnits.dp((float) sizeDp)) * (1.0F - getFactorPrimary(state)));
        return Unit.INSTANCE;
    }

    static {
        short shortVal = 12;
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) shortVal));
        shortVal = 212;
        FACTOR = ComposeUnits.dp((float) shortVal);
        byte byteVal = 52;
        PRIMARY_FACTOR = ComposeUnits.dp((float) byteVal);
        byteVal = 8;
        SECONDARY_FACTOR = ComposeUnits.dp((float) byteVal);
    }

    public static final Unit resolveStateHolderPrimary(androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(1.0F - getFactorPrimary(state));
        graphicsLayerScope.setScaleX(1.0F - 0.3F * getFactorPrimary(state));
        graphicsLayerScope.setScaleY(1.0F - 0.3F * getFactorPrimary(state));
        return Unit.INSTANCE;
    }

    public static final Unit resolveItems(List list, ModuleBase moduleBase, Function1 callback, MutableState state, LazyListScope lazyListScope) {
        Function1 callback2 = moduleFilterChipItem -> ModuleSettingsBodyUi.resolveTarget((ModuleFilterChipItem) moduleFilterChipItem);
        Function1 callback3 = ModuleSettingsBodyUi.Holder.INSTANCE;
        lazyListScope.items(list.size(), callback2 != null ? new ModuleSettingsBodyUi.PrimaryActionEntry(callback2, list) : null, new ModuleSettingsBodyUi.ActionEntry(callback3, list), (((kotlin.jvm.functions.Function4) ComposableLambdaKt.composableLambdaInstance(802480018, true, new ModuleSettingsBodyUi.AndroidxCompose(list, moduleBase, callback, state)))));
        return Unit.INSTANCE;
    }

    private static final boolean isStateHolderPrimary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit renderContentAlt(String str, AnimatedContentScope animatedContentScope, ModuleBase moduleBase, Composer composer, int idx) {
        int index = idx;
        if ((idx & 48) == 0) {
            index = idx | (((idx & 64) == 0 ? composer.changed(moduleBase) : composer.changedInstance(moduleBase)) ? 32 : 16);
        }
        if (composer.shouldExecute((index & 145) != 144, index & 1)) {
            renderSection(moduleBase, str, composer, ModuleBase.STABILITY_FLAGS | 14 & index >> 3);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final ContentTransform resolveContentTransform(List list, AnimatedContentTransitionScope animatedContentTransitionScope) {
        int idx = list.indexOf(animatedContentTransitionScope.getTargetState()) >= list.indexOf(animatedContentTransitionScope.getInitialState()) ? 1 : -1;
        return AnimatedContentKt.togetherWith(EnterExitTransitionKt.slideInHorizontally(ComposeInteraction.tween(380, 0, ModuleSettingsView.getEASING_CURVE(), 2), ((kotlin.jvm.functions.Function1) number -> ModuleSettingsBodyUi.resolveCountPrimary(idx, KotlinReflectBridge.unboxInt(number)))).plus(ComposeInteraction.fadeIn(ComposeInteraction.tween(260, 60, null, 4), 0.0F, 2)), EnterExitTransitionKt.slideOutHorizontally(ComposeInteraction.tween(260, 0, ModuleSettingsView.getEASING_CURVE(), 2), ((kotlin.jvm.functions.Function1) number -> ModuleSettingsBodyUi.resolveCount(idx, KotlinReflectBridge.unboxInt(number)))).plus(ComposeInteraction.fadeOut(ComposeInteraction.tween(160, 0, null, 6), 0.0F, 2)));
    }

    public static final Unit renderContentPrimary(ModuleBase moduleBase, List list, Function1 callback, Function0 action, int idx, Composer composer, int changed) {
        renderSection(moduleBase, list, callback, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private static final void resetUiStateAlt(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    private static final Object resolveLazyListStatePrimary(LazyListState lazyListState, int idx, float floatVal, Continuation continuation) {
        ModuleSettingsBodyUi.SuspendContinuation suspendContinuation;
        label67: {
            if (continuation instanceof ModuleSettingsBodyUi.SuspendContinuation) {
                suspendContinuation = (ModuleSettingsBodyUi.SuspendContinuation) continuation;
                if ((suspendContinuation.secondaryCount & -2147483648) != 0) {
                    suspendContinuation.secondaryCount -= Integer.MIN_VALUE;
                    break label67;
                }
            }
            suspendContinuation = new ModuleSettingsBodyUi.SuspendContinuation(continuation);
        }
        Object result = suspendContinuation.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        switch(suspendContinuation.secondaryCount) {
            case 0:
                ResultKt.throwOnFailure(result);
                Iterable visibleItemsInfo = lazyListState.getLayoutInfo().getVisibleItemsInfo();
                boolean flag = false;
                Object obj;
                label58: {
                    for (Object item : visibleItemsInfo) {
                        LazyListItemInfo lazyListItemInfo = (LazyListItemInfo) item;
                        if (lazyListItemInfo.getIndex() == idx) {
                            obj = item;
                            break label58;
                        }
                    }
                    obj = null;
                }
                LazyListItemInfo lazyListItemInfo2 = (LazyListItemInfo) obj;
                if (lazyListItemInfo2 == null) {
                    int index = RangesKt.coerceAtLeast(idx - 1, 0);
                    suspendContinuation.payload = SpillingKt.nullOutSpilledVariable(lazyListState);
                    suspendContinuation.primaryPayload = SpillingKt.nullOutSpilledVariable(lazyListItemInfo2);
                    suspendContinuation.count = idx;
                    suspendContinuation.factor = floatVal;
                    suspendContinuation.secondaryCount = 1;
                    if (ComposeUiReflectBridge.LazyListState_animateScrollToItem$default(lazyListState, index, 0, suspendContinuation, 2, null) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    return Unit.INSTANCE;
                }
                long val = ComposeUiReflectBridge.LazyListLayoutInfo_getViewportSize_YbymL2g(lazyListState.getLayoutInfo());
                boolean matched = false;
                boolean matched2 = false;
                int index2 = (int) (val >> 32);
                float amount = (float) lazyListItemInfo2.getOffset() < floatVal ? (float) lazyListItemInfo2.getOffset() - floatVal : ((float) (lazyListItemInfo2.getOffset() + lazyListItemInfo2.getSize()) > (float) index2 - floatVal ? (float) (lazyListItemInfo2.getOffset() + lazyListItemInfo2.getSize() - index2) + floatVal : 0.0F);
                if (amount == 0.0F) {
                    return Unit.INSTANCE;
                }
                obj = lazyListState;
                AnimationSpec animationSpec = ComposeInteraction.tween(320, 0, ModuleSettingsView.getEASING_CURVE(), 2);
                suspendContinuation.payload = SpillingKt.nullOutSpilledVariable(lazyListState);
                suspendContinuation.primaryPayload = SpillingKt.nullOutSpilledVariable(lazyListItemInfo2);
                suspendContinuation.count = idx;
                suspendContinuation.factor = floatVal;
                suspendContinuation.primaryCount = index2;
                suspendContinuation.primaryFactor = amount;
                suspendContinuation.secondaryCount = 2;
                if (ScrollExtensionsKt.animateScrollBy((ScrollableState) obj, amount, animationSpec, suspendContinuation) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                break;
            case 1:
                floatVal = suspendContinuation.factor;
                idx = suspendContinuation.count;
                LazyListItemInfo primaryPayload = (LazyListItemInfo) suspendContinuation.primaryPayload;
                lazyListState = (LazyListState) suspendContinuation.payload;
                ResultKt.throwOnFailure(result);
                return Unit.INSTANCE;
            case 2:
                float primaryFactor = suspendContinuation.primaryFactor;
                int primaryCount = suspendContinuation.primaryCount;
                floatVal = suspendContinuation.factor;
                idx = suspendContinuation.count;
                LazyListItemInfo primaryPayload2 = (LazyListItemInfo) suspendContinuation.primaryPayload;
                lazyListState = (LazyListState) suspendContinuation.payload;
                ResultKt.throwOnFailure(result);
                break;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
        return Unit.INSTANCE;
    }

    public static final Pair resolvePair(LazyListState lazyListState) {
        return TuplesKt.to(lazyListState.getFirstVisibleItemIndex(), lazyListState.getFirstVisibleItemScrollOffset());
    }

    private static final void renderSectionAlt(ModuleBase moduleBase, boolean flag, boolean flag2, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(581825622);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(moduleBase) : composer2.changedInstance(moduleBase)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            boolean matched = false;
            Object remembered = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) remembered;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            matched = !moduleBase.getConfigManager().getCategories().isEmpty();
            long val = ModuleSettingsView.resolveTimestampForModuleBase(moduleBase, composer2, ModuleBase.STABILITY_FLAGS | 14 & index);
            long val2;
            if (flag || flag2) {
                composer2.startReplaceGroup(788691336);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorWithAlpha(val, 0.6F);
            } else if (isStateHolder(state)) {
                composer2.startReplaceGroup(788692968);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorWithAlpha(val, 0.4F);
            } else {
                composer2.startReplaceGroup(788694589);
                long color = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, ComposeInteraction.tween(300, 0, null, 6), null, null, composer2, 48, 12);
            long val3;
            if (flag || flag2) {
                composer2.startReplaceGroup(788701001);
                composer2.endReplaceGroup();
                val3 = ComposeGraphics.colorWithAlpha(val, 0.08F);
            } else if (isStateHolder(state)) {
                composer2.startReplaceGroup(788703081);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.02F);
                composer2.endReplaceGroup();
                val3 = color2;
            } else {
                composer2.startReplaceGroup(788704545);
                composer2.endReplaceGroup();
                val3 = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val3, ComposeInteraction.tween(300, 0, null, 6), null, null, composer2, 48, 12);
            androidx.compose.runtime.State state4 = AnimateAsStateKt.animateFloatAsState(isStateHolder(state) && !flag ? 1.0F : 0.0F, ComposeUiReflectBridge.AnimationSpecKt_spring$default(0.0F, 400.0F, null, 5, null), 0.0F, null, null, composer2, 48, 28);
            float amount;
            if (flag) {
                byte sizeDp = 22;
                amount = ComposeUnits.dp((float) sizeDp);
            } else {
                byte sizeDp2 = 0;
                amount = ComposeUnits.dp((float) sizeDp2);
            }
            androidx.compose.runtime.State state5 = ComposeUiReflectBridge.AnimateAsStateKt_animateDpAsState_AjpBEmI(amount, ComposeUiReflectBridge.AnimationSpecKt_spring$default(0.7F, 400.0F, null, 4, null), null, null, composer2, 48, 12);
            long val4;
            if (flag) {
                composer2.startReplaceGroup(788721084);
                composer2.endReplaceGroup();
                val4 = val;
            } else {
                composer2.startReplaceGroup(788722313);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.35F);
                composer2.endReplaceGroup();
                val4 = color3;
            }
            androidx.compose.runtime.State state6 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val4, null, null, null, composer2, 0, 14);
            long val5;
            if (flag) {
                composer2.startReplaceGroup(788725545);
                composer2.endReplaceGroup();
                val5 = ComposeGraphics.colorWithAlpha(val, 0.85F);
            } else {
                composer2.startReplaceGroup(788727176);
                long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
                composer2.endReplaceGroup();
                val5 = color4;
            }
            androidx.compose.runtime.State state7 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val5, null, null, null, composer2, 0, 14);
            remembered = Modifier.Companion;
            boolean changed = composer2.changed(state4);
            boolean matched2 = false;
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp3 = 0;
            Object item;
            if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                Modifier modifier = (Modifier) remembered;
                item = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> ModuleSettingsBodyUi.resolveStateHolderSecondary(state4, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
                remembered = modifier;
                Function1 callback = (Function1) item;
                composer2.updateRememberedValue(callback);
                item = callback;
            }
            remembered = ComposeGraphics.backgroundDefault(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.sizeWH(GraphicsLayerModifierKt.graphicsLayer((Modifier) remembered, (Function1) item), FACTOR, PRIMARY_FACTOR), CORNER_SHAPE), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), 0.5F), null, 2), resolveTimestampSecondary(state3), null, 2);
            byte sizeDp4 = 1;
            changed = false;
            Modifier modifier2 = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.border((Modifier) remembered, ComposeUnits.dp((float) sizeDp4), resolveTimestampExtended(state2), CORNER_SHAPE), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            sizeDp3 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched2 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            remembered = boxScope.align(Modifier.Companion, Alignment.Companion.getCenterStart());
            byte sizeDp5 = 5;
            byte sizeDp6 = 0;
            remembered = ComposeLayout.paddingLTRB((Modifier) remembered, ComposeUnits.dp((float) sizeDp5), 0.0F, 0.0F, 0.0F, 14);
            sizeDp5 = 3;
            sizeDp6 = 0;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(ComposeLayout.width((Modifier) remembered, ComposeUnits.dp((float) sizeDp5)), resolveFactor(state5)), RoundedCornerShapeKt.getCircleShape()), val, null, 2), composer2, 0);
            remembered = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            sizeDp6 = 14;
            float dpSize = ComposeUnits.dp((float) sizeDp6);
            sizeDp6 = 12;
            Modifier modifier4 = ComposeLayout.paddingLTRB((Modifier) remembered, dpSize, 0.0F, ComposeUnits.dp((float) sizeDp6), 0.0F, 10);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp7 = 10;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp7));
            Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            item = Modifier.Companion;
            byte sizeDp8 = 18;
            ModuleSettingsView.renderSection(moduleBase, ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp8)), val, composer2, 48 | ModuleBase.STABILITY_FLAGS | 14 & index, 0);
            Modifier modifier6 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp9 = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp9 >> 3 | 112 & sizeDp9 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier6);
            Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
            short mask2 = 384;
            Modifier Companion = Modifier.Companion;
            Horizontal start2 = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy4 = RowKt.rowMeasurePolicy(start2, centerVertically2, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            int index2 = 112 & mask2 << 3;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, Companion);
            RowScope rowScope2 = RowScopeInstance.INSTANCE;
            String moduleName = moduleBase.getModuleName();
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color5 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(13);
            long sp2 = TextUnitKt.getSp(18);
            int index3 = ComposeGraphics.textOverflowEllipsis();
            Modifier modifier9 = ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(moduleName, modifier9, color5, null, sp, null, null, null, 0L, null, null, sp2, index3, false, 1, 0, null, body_medium_style, composer2, 24576, 25008, 108520);
            if (matched) {
                composer2.startReplaceGroup(-198576854);
                Painter painter = ComposeImageResources.rememberIconPainter("setting", composer2, 6);
                long val6 = resolveTimestamp(state6);
                remembered = Modifier.Companion;
                byte sizeDp10 = 6;
                remembered = ComposeLayout.paddingLTRB((Modifier) remembered, ComposeUnits.dp((float) sizeDp10), 0.0F, 0.0F, 0.0F, 14);
                sizeDp10 = 11;
                Modifier modifier10 = ComposeLayout.size((Modifier) remembered, ComposeUnits.dp((float) sizeDp10));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier10, val6, composer2, 432 | Painter.$stable, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-198218680);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            String str = moduleBase.getCategoryName().toUpperCase(Locale.ROOT);
            TextStyle body_medium_style2 = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long val7 = resolveTimestampAlternate(state7);
            long sp3 = TextUnitKt.getSp(9);
            long sp4 = TextUnitKt.getSp(12);
            long sp5 = TextUnitKt.getSp(0.8);
            index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val7, null, sp3, null, null, null, sp5, null, null, sp4, index2, false, 1, 0, null, body_medium_style2, composer2, 100687872, 25008, 108266);
            composer2.endNode();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsBodyUi.renderContent(moduleBase, flag, flag2, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveStateHolderSecondary(androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        byte sizeDp = 2;
        graphicsLayerScope.setTranslationY(-ComposeGraphicsReflectBridge.GraphicsLayerScope_toPx_0680j_4(graphicsLayerScope, ComposeUnits.dp((float) sizeDp)) * getFactor(state));
        return Unit.INSTANCE;
    }

    public static final void renderSectionPrimary(Composer composer, int idx) {
        renderSection(composer, idx);
    }

    public static final Object resolveTarget(ModuleFilterChipItem moduleFilterChipItem) {
        return moduleFilterChipItem.getDetail();
    }

    public static final void processUiStateAlt(MutableState state, String str) {
        resetUiState(state, str);
    }

    public static final Unit renderContent(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final void renderSectionPrimaryAlt(ModuleBase moduleBase, boolean flag, boolean flag2, Function0 action, Composer composer, int idx) {
        renderSectionAlt(moduleBase, flag, flag2, action, composer, idx);
    }

    public static final Unit resolveTarget(ModuleNavigationState moduleNavigationState, ModuleBase moduleBase, String str) {
        moduleNavigationState.setActiveGroup(moduleBase, str);
        return Unit.INSTANCE;
    }

    public static final String resolveTextPrimary(MutableState state) {
        return resolveText(state);
    }

    public static final class ActionEntry implements Function1 {

        public final Function1 transformCallback;

        public final List items;

        @Override
        public Object invoke(Object obj) {
            return this.getCount(((Number) obj).intValue());
        }

        public ActionEntry(Function1 transformCallback2, List items2) {
            this.transformCallback = transformCallback2;
            this.items = items2;
        }

        public final Object getCount(int idx) {
            return this.transformCallback.invoke(this.items.get(idx));
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int count;

        public int label;

        public final Map lookupMap;

        public final ModuleBase moduleBase;

        public final MutableState uiState;

        public final SuspendEditGuard clientClass;

        public final Function0 actionCallback;

        public final LazyListState lazyListState;

        public final float factor;

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (ModuleSettingsBodyUi.isUiStatePrimary(this.uiState)) {
                        ModuleSettingsBodyUi.processUiState(this.uiState, false);
                        return Unit.INSTANCE;
                    }
                    Integer intVal = (Integer) this.lookupMap.get(this.moduleBase.getModuleName());
                    if (intVal != null) {
                        Integer intVal2 = intVal;
                        SuspendEditGuard clientClass2 = this.clientClass;
                        Function0 actionCallback2 = this.actionCallback;
                        LazyListState lazyListState2 = this.lazyListState;
                        float factor2 = this.factor;
                        int idx = intVal2.intValue();
                        Function1 coroutineTask = new ModuleSettingsBodyUi.AsyncTask.CoroutineTask(lazyListState2, idx, factor2, null);
                        this.count = idx;
                        this.label = 1;
                        if (clientClass2.runGuarded(actionCallback2, coroutineTask, this) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                    break;
                case 1:
                    boolean flag = false;
                    int count2 = this.count;
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ModuleSettingsBodyUi.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public AsyncTask(Map lookupMap2, ModuleBase moduleBase2, MutableState uiState2, SuspendEditGuard clientClass2, Function0 actionCallback2, LazyListState lazyListState2, float factor2, Continuation continuation) {
            super(2, continuation);
            this.lookupMap = lookupMap2;
            this.moduleBase = moduleBase2;
            this.uiState = uiState2;
            this.clientClass = clientClass2;
            this.actionCallback = actionCallback2;
            this.lazyListState = lazyListState2;
            this.factor = factor2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ModuleSettingsBodyUi.AsyncTask(this.lookupMap, this.moduleBase, this.uiState, this.clientClass, this.actionCallback, this.lazyListState, this.factor, continuation);
        }

        public static final class CoroutineTask extends SuspendLambda implements Function1<Object, Object> {

            public int label;

            public final LazyListState lazyListState;

            public final int count;

            public final float factor;

            @Override
            public final Object invokeSuspend(Object obj) {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        LazyListState lazyListState2 = this.lazyListState;
                        int count2 = this.count;
                        float factor2 = this.factor;
                        Continuation continuation = this;
                        this.label = 1;
                        if (ModuleSettingsBodyUi.resolveLazyListState(lazyListState2, count2, factor2, continuation) == coroutineSuspended) {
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

            public final Object invokeSuspendBody(Continuation continuation) {
                return ((ModuleSettingsBodyUi.AsyncTask.CoroutineTask) this.create(continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj) {
                return this.invokeSuspendBody((Continuation) obj);
            }

            public CoroutineTask(LazyListState lazyListState2, int count2, float factor2, Continuation continuation) {
                super(1, continuation);
                this.lazyListState = lazyListState2;
                this.count = count2;
                this.factor = factor2;
            }

            @Override
            public final Continuation create(Continuation continuation) {
                return new ModuleSettingsBodyUi.AsyncTask.CoroutineTask(this.lazyListState, this.count, this.factor, continuation);
            }
        }
    }

    public static final class PrimaryActionEntry implements Function1 {

        public final Function1 transformCallback;

        public final List items;

        public final Object getCount(int idx) {
            return this.transformCallback.invoke(this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.getCount(((Number) obj).intValue());
        }

        public PrimaryActionEntry(Function1 transformCallback2, List items2) {
            this.transformCallback = transformCallback2;
            this.items = items2;
        }
    }

    public static final class AndroidxCompose implements Function4 {

        public final List items;

        public final ModuleBase moduleBase;

        public final Function1 transformCallback;

        public final MutableState uiState;

        public final void renderSection(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
            int index = changed;
            if ((changed & 6) == 0) {
                index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
            }
            if ((changed & 48) == 0) {
                index |= composer.changed(idx) ? 32 : 16;
            }
            if (composer.shouldExecute((index & 147) != 146, index & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(802480018, index, -1, "androidx.compose.foundation.lazy.items.<anonymous> (LazyDsl.kt:179)");
                }
                Object obj = this.items.get(idx);
                int index2 = 14 & index;
                ModuleFilterChipItem moduleFilterChipItem = (ModuleFilterChipItem) obj;
                composer.startReplaceGroup(-1114493301);
                switch ((Object) (moduleFilterChipItem)) {
                   case zip.nebula.client.ui.screen.settings.ModuleFilterChipItem.ModuleChip _ -> {
      composer.startReplaceGroup(933881548);
      ModuleBase module = ((ModuleFilterChipItem.ModuleChip) moduleFilterChipItem).getModule();
      boolean flag = ((ModuleFilterChipItem.ModuleChip) moduleFilterChipItem).getModule() == this.moduleBase;
      boolean matched = Objects.equals(ModuleSettingsBodyUi.resolveTextPrimary(this.uiState), ((ModuleFilterChipItem.ModuleChip) moduleFilterChipItem).getLabel());
      boolean matched2 = composer.changed(this.transformCallback) | ((index2 & 112 ^ 48) > 32 && composer.changedInstance(moduleFilterChipItem) || (index2 & 48) == 32);
      Object remembered = ComposeStateUtils.remember(composer, matched2, () -> new ModuleSettingsBodyUi.SecondaryActionEntry(this.transformCallback, moduleFilterChipItem));
      ModuleSettingsBodyUi.renderSectionPrimaryAlt(module, flag, matched, (Function0) remembered, composer, ModuleBase.STABILITY_FLAGS);
      composer.endReplaceGroup();
                   }
                   case zip.nebula.client.ui.screen.settings.ModuleFilterChipItem.CategorySeparator _ -> {
      composer.startReplaceGroup(933891845);
      ModuleSettingsBodyUi.renderSectionPrimary(composer, 0);
      composer.endReplaceGroup();
                   }
                   case null, default -> {
      composer.startReplaceGroup(933879928);
      composer.endReplaceGroup();
      throw new NoWhenBranchMatchedException();
                   }
                }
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
            this.renderSection((LazyItemScope) obj, ((Number) obj2).intValue(), (Composer) obj3, ((Number) obj4).intValue());
            return Unit.INSTANCE;
        }

        public AndroidxCompose(List items2, ModuleBase moduleBase2, Function1 transformCallback2, MutableState uiState2) {
            this.items = items2;
            this.moduleBase = moduleBase2;
            this.transformCallback = transformCallback2;
            this.uiState = uiState2;
        }
    }

    public static final class PrimaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final Function0 actionCallback;

        public final SuspendEditGuard clientClass;

        public final LazyListState lazyListState;

        public final List items;

        public final ModuleNavigationState primaryClientClass;

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Flow flow = FlowKt.drop(SnapshotStateKt.snapshotFlow(this.actionCallback), 1);
                    FlowCollector stateData = new ModuleSettingsBodyUi.PrimaryAsyncTask.StateData(this.clientClass, this.lazyListState, this.items, this.primaryClientClass);
                    Continuation continuation = this;
                    this.label = 1;
                    if (flow.collect(stateData, continuation) == coroutineSuspended) {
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

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ModuleSettingsBodyUi.PrimaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public PrimaryAsyncTask(Function0 actionCallback2, SuspendEditGuard clientClass2, LazyListState lazyListState2, List items2, ModuleNavigationState primaryClientClass2, Continuation continuation) {
            super(2, continuation);
            this.actionCallback = actionCallback2;
            this.clientClass = clientClass2;
            this.lazyListState = lazyListState2;
            this.items = items2;
            this.primaryClientClass = primaryClientClass2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ModuleSettingsBodyUi.PrimaryAsyncTask(this.actionCallback, this.clientClass, this.lazyListState, this.items, this.primaryClientClass, continuation);
        }

        public static final class StateData implements FlowCollector {

            public final SuspendEditGuard clientClass;

            public final LazyListState lazyListState;

            public final List items;

            public final ModuleNavigationState primaryClientClass;

            public StateData(SuspendEditGuard clientClass2, LazyListState lazyListState2, List items2, ModuleNavigationState primaryClientClass2) {
                this.clientClass = clientClass2;
                this.lazyListState = lazyListState2;
                this.items = items2;
                this.primaryClientClass = primaryClientClass2;
            }

            @Override
            public Object emit(Object obj, Continuation continuation) {
                return this.resolvePair((Pair) obj, continuation);
            }

            public final Object resolvePair(Pair pair, Continuation continuation) {
                if (!this.clientClass.consumeExternalChange(pair)) {
                    return Unit.INSTANCE;
                } else {
                    Iterable visibleItemsInfo = this.lazyListState.getLayoutInfo().getVisibleItemsInfo();
                    Iterator it = visibleItemsInfo.iterator();
                    Object obj;
                    obj = null;
                    while (it.hasNext()) {
                            Object item = it.next();
                            LazyListItemInfo lazyListItemInfo = (LazyListItemInfo) item;
                            if (lazyListItemInfo.getOffset() + lazyListItemInfo.getSize() / 2 < 0) {
                                continue;
                            }
                            obj = item;
                            break;
                        }
                    obj = (LazyListItemInfo) obj;
                    if ((LazyListItemInfo) obj == null) {
                        return Unit.INSTANCE;
                    } else {
                        LazyListItemInfo lazyListItemInfo2 = (LazyListItemInfo) obj;
                        obj = (ModuleFilterChipItem) CollectionsKt.getOrNull(this.items, lazyListItemInfo2.getIndex());
                        if (obj != null) {
                            ModuleFilterChipItem moduleFilterChipItem = (ModuleFilterChipItem) obj;
                            ModuleNavigationState primaryClientClass2 = this.primaryClientClass;
                            primaryClientClass2.setSelectedCategory(moduleFilterChipItem.getLabel());
                        }
                        return Unit.INSTANCE;
                    }
                }
            }
        }
    }

    public static final class Holder implements Function1 {

        public static final ModuleSettingsBodyUi.Holder INSTANCE = new ModuleSettingsBodyUi.Holder();

        public final Void resolveVoid(Object obj) {
            return null;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveVoid(obj);
        }
    }

    public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final Animatable animatable;

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ModuleSettingsBodyUi.SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Animatable animatable2 = this.animatable;
                    Float amount = Float.valueOf(1.0F);
                    AnimationSpec animationSpec = AnimationSpecKt.tween(520, 40, ModuleSettingsView.getEASING_CURVE());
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
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public SecondaryAsyncTask(Animatable animatable2, Continuation continuation) {
            super(2, continuation);
            this.animatable = animatable2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ModuleSettingsBodyUi.SecondaryAsyncTask(this.animatable, continuation);
        }
    }

    public static final class SecondaryActionEntry implements Function0 {

        public final Function1 transformCallback;

        public final ModuleFilterChipItem clientInterface;

        @Override
        public Object invoke() {
            this.processTarget();
            return Unit.INSTANCE;
        }

        public SecondaryActionEntry(Function1 transformCallback2, ModuleFilterChipItem clientInterface2) {
            this.transformCallback = transformCallback2;
            this.clientInterface = clientInterface2;
        }

        public final void processTarget() {
            this.transformCallback.invoke(((ModuleFilterChipItem.ModuleChip) this.clientInterface).getModule());
        }
    }

    public static final class AlternateAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object payload;

        public int count;

        public int label;

        public final ModuleNavigationState clientClass;

        public final SettingHeaderTag primaryClientClass;

        public final LinkedHashMap orderedMap;

        public final SuspendEditGuard secondaryClientClass;

        public final Function0 actionCallback;

        public final MutableState uiState;

        public final LazyListState lazyListState;

        @Override
        public final Object invokeSuspend(Object obj) {
            label30: {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                SettingHeaderTag settingHeaderTag;
                int idx;
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        SettingHeaderTag categoryScrollRequest = this.clientClass.getCategoryScrollRequest();
                        if (categoryScrollRequest == null) {
                            return Unit.INSTANCE;
                        }
                        settingHeaderTag = categoryScrollRequest;
                        if (settingHeaderTag == this.primaryClientClass) {
                            return Unit.INSTANCE;
                        }
                        Integer intVal = (Integer) this.orderedMap.get(settingHeaderTag.getText());
                        if (intVal == null) {
                            return Unit.INSTANCE;
                        }
                        idx = intVal;
                        ModuleSettingsBodyUi.processUiStateAlt(this.uiState, settingHeaderTag.getText());
                        SuspendEditGuard secondaryClientClass2 = this.secondaryClientClass;
                        Function0 actionCallback2 = this.actionCallback;
                        Function1 coroutineTask = new ModuleSettingsBodyUi.AlternateAsyncTask.CoroutineTask(this.lazyListState, idx, null);
                        Continuation continuation = this;
                        this.payload = SpillingKt.nullOutSpilledVariable(settingHeaderTag);
                        this.count = idx;
                        this.label = 1;
                        if (secondaryClientClass2.runGuarded(actionCallback2, coroutineTask, continuation) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        idx = this.count;
                        settingHeaderTag = (SettingHeaderTag) this.payload;
                        ResultKt.throwOnFailure(obj);
                        break;
                    case 2:
                        idx = this.count;
                        settingHeaderTag = (SettingHeaderTag) this.payload;
                        ResultKt.throwOnFailure(obj);
                        break label30;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                long val = DurationKt.toDuration(1, DurationUnit.SECONDS);
                Continuation continuation2 = this;
                this.payload = SpillingKt.nullOutSpilledVariable(settingHeaderTag);
                this.count = idx;
                this.label = 2;
                if (KotlinStdlib.delayDuration(val, continuation2) == coroutineSuspended) {
                    return coroutineSuspended;
                }
            }
            ModuleSettingsBodyUi.processUiStateAlt(this.uiState, null);
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public AlternateAsyncTask(ModuleNavigationState clientClass2, SettingHeaderTag primaryClientClass2, LinkedHashMap orderedMap2, SuspendEditGuard secondaryClientClass2, Function0 actionCallback2, MutableState uiState2, LazyListState lazyListState2, Continuation continuation) {
            super(2, continuation);
            this.clientClass = clientClass2;
            this.primaryClientClass = primaryClientClass2;
            this.orderedMap = orderedMap2;
            this.secondaryClientClass = secondaryClientClass2;
            this.actionCallback = actionCallback2;
            this.uiState = uiState2;
            this.lazyListState = lazyListState2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ModuleSettingsBodyUi.AlternateAsyncTask(this.clientClass, this.primaryClientClass, this.orderedMap, this.secondaryClientClass, this.actionCallback, this.uiState, this.lazyListState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ModuleSettingsBodyUi.AlternateAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final class CoroutineTask extends SuspendLambda implements Function1<Object, Object> {

            public int label;

            public final LazyListState lazyListState;

            public final int count;

            public CoroutineTask(LazyListState lazyListState2, int count2, Continuation continuation) {
                super(1, continuation);
                this.lazyListState = lazyListState2;
                this.count = count2;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        LazyListState lazyListState2 = this.lazyListState;
                        int count2 = this.count;
                        Continuation continuation = this;
                        this.label = 1;
                        if (ComposeUiReflectBridge.LazyListState_animateScrollToItem$default(lazyListState2, count2, 0, continuation, 2, null) == coroutineSuspended) {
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
            public final Continuation create(Continuation continuation) {
                return new ModuleSettingsBodyUi.AlternateAsyncTask.CoroutineTask(this.lazyListState, this.count, continuation);
            }

            public final Object invokeSuspendBody(Continuation continuation) {
                return ((ModuleSettingsBodyUi.AlternateAsyncTask.CoroutineTask) this.create(continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj) {
                return this.invokeSuspendBody((Continuation) obj);
            }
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

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.secondaryCount |= Integer.MIN_VALUE;
            return ModuleSettingsBodyUi.resolveLazyListState(null, 0, 0.0F, this);
        }

        public SuspendContinuation(Continuation continuation) {
            super(continuation);
        }
    }
}
