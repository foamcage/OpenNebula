package zip.nebula.client.ui.screen.settings;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.ExitTransition;
import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.SpringSpec;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.gestures.ScrollExtensionsKt;
import androidx.compose.foundation.gestures.ScrollableState;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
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
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Brush.Companion;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.LayoutCoordinatesKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Intrinsics.Kotlin;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KFunction;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.flow.Flow;
import kotlinx.coroutines.flow.FlowCollector;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.ui.compose.runtime.SuspendEditGuard;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.MarqueeTextWidget;
import zip.nebula.client.ui.widget.core.SettingChangeTracker;
import zip.nebula.client.ui.widget.surface.SettingPanelRenderer;
import zip.nebula.client.ui.widget.surface.SettingSectionModel;
import zip.nebula.client.ui.widget.core.SettingWidgetFactory;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class ModuleSettingsListUi {

    public static final float FACTOR;

    public static final float PRIMARY_FACTOR;

    public static final Object resolveLazyListState(LazyListState lazyListState) {
        return resolveLazyListStatePrimary(lazyListState);
    }

    static final SettingSearchIndex getStateHolder(androidx.compose.runtime.State state) {
        return (SettingSearchIndex) state.getValue();
    }

    static final Object resolveLazyListStatePrimary(LazyListState lazyListState) {
        return TuplesKt.to(lazyListState.getFirstVisibleItemIndex(), lazyListState.getFirstVisibleItemScrollOffset());
    }

    static final Setting resolveSetting(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Setting) state2.getValue();
    }

    static final boolean matchesSetting(Setting setting, String str) {
        if (setting instanceof BannerSetting) {
            return false;
        } else {
            if (!StringsKt.contains(setting.getName(), str, true)) {
                String description = setting.getDescription();
                if (!(description != null) || (!StringsKt.contains(description, str, true))) {
                    return false;
                }
            }
            return true;
        }
    }

    public static final Setting resolveSettingPrimary(MutableState state) {
        return resolveSettingSecondary(state);
    }

    public static final Unit renderContent(Function0 action, int idx, Composer composer, int changed) {
        renderSection(action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final void processUiState(MutableState state, Setting setting) {
        resetUiStateSecondary(state, setting);
    }

    static final void renderSection(Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(102742512);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(action) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            byte sizeDp = 0;
            Object remembered = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) remembered;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long val;
            if (isStateHolderPrimary(state)) {
                composer2.startReplaceGroup(-48686243);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(-48685251);
                long color2 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            long val2 = resolveTimestamp(state2);
            Modifier Companion = Modifier.Companion;
            sizeDp = 6;
            Companion = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ClipKt.clip(Companion, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            sizeDp = 6;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 4;
            GlobalSettingsSearchUi.renderSection(val2, ComposeLayout.paddingHV(Companion, dpSize, ComposeUnits.dp((float) sizeDp)), composer2, 0, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsListUi.renderContent(action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveTimestamp(long longVal, ContentDrawScope contentDrawScope) {
        contentDrawScope.drawContent();
        byte sizeDp = 1;
        float amount = ComposeGraphicsReflectBridge.ContentDrawScope_toPx_0680j_4(contentDrawScope, ComposeUnits.dp((float) sizeDp));
        DrawScope drawScope = contentDrawScope;
        long val = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
        int idx = (int) (val >> 32);
        int index = 0;
        float amount2 = Float.intBitsToFloat(idx) - amount;
        float amount3 = 0.0F;
        long val2 = (long) Float.floatToRawIntBits(amount2);
        long val3 = (long) Float.floatToRawIntBits(amount3);
        long val4 = ComposeUnits.offset(val2 << 32 | val3 & 4294967295L);
        long val5 = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
        index = (int) (val5 & 4294967295L);
        float amount4 = Float.intBitsToFloat(index);
        long val6 = (long) Float.floatToRawIntBits(amount);
        val3 = (long) Float.floatToRawIntBits(amount4);
        ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(drawScope, longVal, val4, ComposeUnits.sizeRaw(val6 << 32 | val3 & 4294967295L), 0.0F, null, null, 0, 120, null);
        return Unit.INSTANCE;
    }

    static final void processCoroutineScope(CoroutineScope scope, MutableState state, MutableState state2, MutableState state3, androidx.compose.runtime.State state4, SuspendEditGuard suspendEditGuard, LazyListState lazyListState, String str) {
        resetUiStateExtra(state, str);
        Job job = resolveActiveJob(state2);
        if (job != null) {
            KotlinStdlib.cancelJob(job, null, 1);
        }
        resetUiStateAlt(state2, CoroutineUtils.launch(scope, new PrimaryAsyncTask(str, state3, state4, suspendEditGuard, lazyListState, null)));
    }

    public static final void renderSection(ConfigManager configManager, String str2, Function0 action, String str3, String str4, String str5, Modifier modifier, String str6, Setting setting, Function1 callback, Composer composer2, int idx, int defaultFlags) {
        MutableState state = null;
        composer2 = composer2.startRestartGroup(-1033103022);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(configManager) : composer2.changedInstance(configManager)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(str3) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(str4) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changed(str5) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((idx & 1572864) == 0) {
            index |= composer2.changed(modifier) ? 1048576 : 524288;
        }
        if ((defaultFlags & 128) != 0) {
            index |= 12582912;
        } else if ((idx & 12582912) == 0) {
            index |= composer2.changed(str6) ? 8388608 : 4194304;
        }
        if ((defaultFlags & 256) != 0) {
            index |= 100663296;
        } else if ((idx & 100663296) == 0) {
            index |= ((idx & 134217728) == 0 ? composer2.changed(setting) : composer2.changedInstance(setting)) ? 67108864 : 33554432;
        }
        if ((defaultFlags & 512) != 0) {
            index |= 805306368;
        } else if ((idx & 805306368) == 0) {
            index |= composer2.changedInstance(callback) ? 536870912 : 268435456;
        }
        if (composer2.shouldExecute((index & 306783379) != 306783378, index & 1)) {
            if ((defaultFlags & 64) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 128) != 0) {
                str6 = null;
            }
            if ((defaultFlags & 256) != 0) {
                setting = null;
            }
            if ((defaultFlags & 512) != 0) {
                Object remembered = ComposeStateUtils.remember(composer2, () -> (Function1) (str -> ModuleSettingsListUi.resolveTextAlt((java.lang.String) str)));
                callback = (Function1) remembered;
            }
            CompositionLocal localFocusManager = CompositionLocalsKt.getLocalFocusManager();
            Object item2 = composer2.consume(localFocusManager);
            FocusManager focusManager = (FocusManager) item2;
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Object item3 = composer2.consume(localDensity);
            Density density = (Density) item3;
            boolean matched = false;
            Object cachedValue = composer2.rememberedValue();
            Object item4;
            if (cachedValue == Composer.Companion.getEmpty()) {
                CoroutineScope scope = EffectsKt.createCompositionCoroutineScope(EmptyCoroutineContext.INSTANCE, composer2);
                composer2.updateRememberedValue(scope);
                item4 = scope;
            } else {
                item4 = cachedValue;
            }
            CoroutineScope scope2 = (CoroutineScope) item4;
            SettingChangeTracker settingChangeTracker = SettingWidgetFactory.rememberModuleSettingsState(configManager, composer2, ConfigManager.STABILITY_FLAGS | 14 & index);
            List trackedSettings = settingChangeTracker.getTrackedSettings();
            int index2 = settingChangeTracker.observeRevision(composer2, SettingChangeTracker.STABILITY_FLAGS);
            item3 = StringsKt.trim(str2).toString();
            matched = composer2.changed(settingChangeTracker) | composer2.changed(index2) | composer2.changed(item3);
            cachedValue = composer2.rememberedValue();
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item4 = cachedValue;
            } else {
                SettingSearchIndex settingSearchIndex = SettingSearchIndex.COMPANION.buildFromQuery(trackedSettings, (String) item3);
                composer2.updateRememberedValue(settingSearchIndex);
                item4 = settingSearchIndex;
            }
            SettingSearchIndex settingSearchIndex2 = (SettingSearchIndex) item4;
            List groupNames = settingSearchIndex2.getGroupNames();
            androidx.compose.runtime.State state2 = SnapshotStateKt.rememberUpdatedState(settingSearchIndex2, composer2, 0);
            androidx.compose.runtime.State state3 = SnapshotStateKt.rememberUpdatedState(callback, composer2, 14 & index >> 27);
            int index3 = 0;
            Object cachedFlatIdx = composer2.rememberedValue();
            int index4 = 0;
            if (cachedFlatIdx == Composer.Companion.getEmpty()) {
                if (setting != null) {
                    item4 = settingSearchIndex2.findSettingFlatIndex(setting);
                } else {
                    item4 = null;
                }
                Integer intVal = (Integer) item4;
                composer2.updateRememberedValue(intVal);
                item4 = intVal;
            } else {
                item4 = cachedFlatIdx;
            }
            cachedValue = (Integer) item4;
            index3 = 0;
            Object cachedValue2 = composer2.rememberedValue();
            if (cachedValue2 != Composer.Companion.getEmpty()) {
                item4 = cachedValue2;
            } else {
                label355: {
                    if (cachedValue != null) {
                        List groupByFlatIndex = settingSearchIndex2.getGroupByFlatIndex();
                        int index5 = ((Number) cachedValue).intValue();
                        item4 = (String) groupByFlatIndex.get(index5);
                        if (item4 != null) {
                            break label355;
                        }
                    }
                    item4 = str6;
                }
                String text2 = (String) item4;
                composer2.updateRememberedValue(text2);
                item4 = text2;
            }
            String text3 = (String) item4;
            int index6;
            if (cachedValue != null) {
                index4 = ((Number) cachedValue).intValue();
                index3 = index4 - 1;
                index6 = index3;
            } else {
                Integer intVal2 = (Integer) settingSearchIndex2.getGroupStartIndices().get(text3);
                index6 = intVal2 != null ? intVal2 : 0;
            }
            LazyListState lazyListState = LazyListStateKt.rememberLazyListState(index6, 0, composer2, 0, 2);
            Object cachedValue3 = composer2.rememberedValue();
            if (cachedValue3 == Composer.Companion.getEmpty()) {
                SuspendEditGuard suspendEditGuard = new SuspendEditGuard();
                composer2.updateRememberedValue(suspendEditGuard);
                item4 = suspendEditGuard;
            } else {
                item4 = cachedValue3;
            }
            SuspendEditGuard suspendEditGuard2 = (SuspendEditGuard) item4;
            byte sizeDp = 32;
            float pxValue = ComposeUnits.densityToPx(density, ComposeUnits.dp((float) sizeDp));
            Object cachedValue4 = composer2.rememberedValue();
            if (cachedValue4 == Composer.Companion.getEmpty()) {
                MutableState state4 = ComposeStateUtils.mutableStateOf(text3);
                composer2.updateRememberedValue(state4);
                item4 = state4;
            } else {
                item4 = cachedValue4;
            }
            label347: {
                state = (MutableState) item4;
                cachedValue3 = resolveText(state);
                if (cachedValue3 != null) {
                    String text4 = (String) (groupNames.contains(cachedValue3) ? cachedValue3 : null);
                    item4 = text4;
                    if (text4 != null) {
                        break label347;
                    }
                }
                item4 = (String) CollectionsKt.firstOrNull(groupNames);
            }
            String text5 = (String) item4;
            Object cachedValue5 = composer2.rememberedValue();
            boolean matched2 = false;
            if (cachedValue5 == Composer.Companion.getEmpty()) {
                MutableState state5 = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(state5);
                item4 = state5;
            } else {
                item4 = cachedValue5;
            }
            cachedValue3 = (MutableState) item4;
            Object cachedValue6 = composer2.rememberedValue();
            boolean matched3 = false;
            if (cachedValue6 == Composer.Companion.getEmpty()) {
                MutableState state6 = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(state6);
                item4 = state6;
            } else {
                item4 = cachedValue6;
            }
            MutableState state7 = (MutableState) item4;
            matched2 = false;
            Object cachedValue7 = composer2.rememberedValue();
            if (cachedValue7 == Composer.Companion.getEmpty()) {
                MutableState state8 = ComposeStateUtils.mutableStateOf(cachedValue != null ? setting : null);
                composer2.updateRememberedValue(state8);
                item4 = state8;
            } else {
                item4 = cachedValue7;
            }
            cachedValue4 = (MutableState) item4;
            matched2 = false;
            matched3 = false;
            item4 = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(null));
            MutableState state10 = (MutableState) item4;
            item4 = resolveSetting((MutableState) cachedValue4);
            matched2 = false;
            matched3 = false;
            Object cachedValue8 = composer2.rememberedValue();
            Object item5;
            if (cachedValue8 == Composer.Companion.getEmpty()) {
                Setting setting2 = (Setting) item4;
                Function2 fallbackAsyncTask = new ModuleSettingsListUi.FallbackAsyncTask((MutableState) cachedValue4, null);
                item4 = setting2;
                composer2.updateRememberedValue(fallbackAsyncTask);
                item5 = fallbackAsyncTask;
            } else {
                item5 = cachedValue8;
            }
            EffectsKt.LaunchedEffect(item4, (Function2) item5, composer2, 0);
            item4 = text5;
            matched2 = composer2.changed(text5) | composer2.changed(state3);
            matched3 = false;
            Object cachedValue9 = composer2.rememberedValue();
            if (!matched2 && cachedValue9 != Composer.Companion.getEmpty()) {
                item5 = cachedValue9;
            } else {
                Function2 secondaryAsyncTask = new ModuleSettingsListUi.SecondaryAsyncTask(text5, state3, null);
                item4 = text5;
                composer2.updateRememberedValue(secondaryAsyncTask);
                item5 = secondaryAsyncTask;
            }
            EffectsKt.LaunchedEffect(item4, (Function2) item5, composer2, 0);
            item4 = lazyListState;
            matched2 = composer2.changed(lazyListState) | composer2.changed(pxValue) | composer2.changed(state2) | composer2.changedInstance(suspendEditGuard2);
            matched3 = false;
            Object cachedValue10 = composer2.rememberedValue();
            if (!matched2 && cachedValue10 != Composer.Companion.getEmpty()) {
                item5 = cachedValue10;
            } else {
                Function2 asyncTask = new ModuleSettingsListUi.AsyncTask(lazyListState, pxValue, state2, suspendEditGuard2, state, null);
                item4 = lazyListState;
                composer2.updateRememberedValue(asyncTask);
                item5 = asyncTask;
            }
            EffectsKt.LaunchedEffect(item4, (Function2) item5, composer2, 0);
            matched3 = false;
            Object cachedValue11 = composer2.rememberedValue();
            byte sizeDp2 = 0;
            if (cachedValue11 == Composer.Companion.getEmpty()) {
                MutableState state11 = ComposeStateUtils.mutableStateOf(item3);
                composer2.updateRememberedValue(state11);
                item4 = state11;
            } else {
                item4 = cachedValue11;
            }
            cachedValue5 = (MutableState) item4;
            item4 = item3;
            matched3 = composer2.changed(item3) | composer2.changed(state2) | composer2.changed(lazyListState);
            Object cachedValue12 = composer2.rememberedValue();
            sizeDp2 = 0;
            if (!matched3 && cachedValue12 != Composer.Companion.getEmpty()) {
                item5 = cachedValue12;
            } else {
                Function2 alternateAsyncTask = new ModuleSettingsListUi.AlternateAsyncTask((String) item3, lazyListState, (MutableState) cachedValue5, state10, state2, state, (MutableState) cachedValue4, null);
                item4 = item3;
                composer2.updateRememberedValue(alternateAsyncTask);
                item5 = alternateAsyncTask;
            }
            EffectsKt.LaunchedEffect(item4, (Function2) item5, composer2, 0);
            Modifier modifier2 = ComposeLayout.fillMaxSize(modifier, 0.0F, 1);
            sizeDp2 = 0;
            Horizontal start = Arrangement.INSTANCE.getStart();
            Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, top, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            item4 = str3;
            item5 = str4;
            boolean changed = composer2.changed(trackedSettings);
            boolean matched4 = false;
            Object cachedValue13 = composer2.rememberedValue();
            byte sizeDp3 = 0;
            Object item6;
            if (!changed && cachedValue13 != Composer.Companion.getEmpty()) {
                item6 = cachedValue13;
            } else {
                Iterable iterable = trackedSettings;
                Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item : iterable) {
                    SettingSectionModel settingSectionModel = (SettingSectionModel) item;
                    list.add(settingSectionModel.getText());
                }
                List list2 = (List) list;
                item4 = str3;
                item5 = str4;
                composer2.updateRememberedValue(list2);
                item6 = list2;
            }
            item6 = (List) item6;
            changed = composer2.changed(settingSearchIndex2);
            matched4 = false;
            cachedValue13 = composer2.rememberedValue();
            sizeDp3 = 0;
            Object item7;
            if (!changed && cachedValue13 != Composer.Companion.getEmpty()) {
                item7 = cachedValue13;
            } else {
                List list3 = (List) item6;
                String text6 = (String) item5;
                String text7 = (String) item4;
                Set set = CollectionsKt.toSet(groupNames);
                item4 = text7;
                item5 = text6;
                item6 = list3;
                composer2.updateRememberedValue(set);
                item7 = set;
            }
            item7 = (Set) item7;
            Object text8 = text5;
            changed = composer2.changedInstance(scope2) | composer2.changed(state2) | composer2.changedInstance(suspendEditGuard2) | composer2.changed(lazyListState);
            matched4 = false;
            cachedValue13 = composer2.rememberedValue();
            sizeDp3 = 0;
            Object item8;
            if (!changed && cachedValue13 != Composer.Companion.getEmpty()) {
                item8 = cachedValue13;
            } else {
                Set set2 = (Set) item7;
                List list4 = (List) item6;
                String text9 = (String) item5;
                String text10 = (String) item4;
                KFunction jumpToRef = new ModuleSettingsListUi.JumpToRef(scope2, state, state7, (MutableState) cachedValue3, state2, suspendEditGuard2, lazyListState);
                item4 = text10;
                item5 = text9;
                item6 = list4;
                item7 = set2;
                text8 = text5;
                composer2.updateRememberedValue(jumpToRef);
                item8 = jumpToRef;
            }
            item8 = (Function1) item8;
            Object Companion = Modifier.Companion;
            short mask = 232;
            changed = false;
            renderSection((String) item4, (String) item5, (List) item6, (Set) item7, ((String) text8), (Function1) item8, ComposeLayout.fillMaxHeight(ComposeLayout.width(((Modifier) Companion), ComposeUnits.dp((float) mask)), 0.0F, 1), composer2, 1572864 | 14 & index >> 9 | 112 & index >> 9, 0);
            item4 = ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
            item5 = Unit.INSTANCE;
            changed = composer2.changedInstance(focusManager);
            matched4 = false;
            cachedValue13 = composer2.rememberedValue();
            sizeDp3 = 0;
            if (!changed && cachedValue13 != Composer.Companion.getEmpty()) {
                item6 = cachedValue13;
            } else {
                Unit unit = (Unit) item5;
                Modifier modifier4 = (Modifier) item4;
                PointerInputEventHandler pointerInputHandler = new ModuleSettingsListUi.PointerInputHandler(focusManager);
                item4 = modifier4;
                item5 = unit;
                composer2.updateRememberedValue(pointerInputHandler);
                item6 = pointerInputHandler;
            }
            Modifier modifier5 = SuspendingPointerInputFilterKt.pointerInput((Modifier) item4, item5, (PointerInputEventHandler) item6);
            sizeDp3 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched4 = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched4);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            int index7 = 6 | 112 & sizeDp3 >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            if (groupNames.isEmpty()) {
                composer2.startReplaceGroup(-485060966);
                if (((CharSequence) item3).length() > 0) {
                    composer2.startReplaceGroup(-485028292);
                    renderSection("search", "No settings match \"" + item3 + "\"", "Try another keyword, or clear the search to see every setting.", composer2, 390);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-484740426);
                    renderSection("setting", "No settings available", str5, composer2, 54 | 896 & index >> 9);
                    composer2.endReplaceGroup();
                }
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-484457055);
                Modifier modifier7 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                byte sizeDp4 = 32;
                byte sizeDp5 = 0;
                float dpSize = ComposeUnits.dp((float) sizeDp4);
                sizeDp5 = 32;
                float dpSize2 = ComposeUnits.dp((float) sizeDp5);
                float amount = FACTOR;
                byte sizeDp6 = 16;
                float dpSize3 = ComposeUnits.dp((float) sizeDp6);
                PaddingValues paddingValues = ComposeUiReflectBridge.PaddingKt_PaddingValues_a9UjIt4(dpSize, amount, dpSize2, dpSize3);
                item4 = modifier7;
                item5 = lazyListState;
                item6 = paddingValues;
                boolean matched5 = false;
                text8 = null;
                item8 = null;
                Companion = null;
                boolean matched6 = false;
                Object item9 = null;
                Object item10 = null;
                boolean matched7 = composer2.changedInstance(settingSearchIndex2) | composer2.changed(item3) | (index & 896) == 256;
                Object cachedValue14 = composer2.rememberedValue();
                Object item11;
                if (!matched7 && cachedValue14 != Composer.Companion.getEmpty()) {
                    item11 = cachedValue14;
                } else {
                    Object item12 = null;
                    Object item13 = null;
                    boolean matched8 = false;
                    Object item14 = null;
                    Object item15 = null;
                    Object item16 = null;
                    boolean matched9 = false;
                    final java.lang.String captured1 = (String) item3;
                    final androidx.compose.runtime.MutableState captured2 = (MutableState) cachedValue3;
                    final androidx.compose.runtime.MutableState captured3 = (MutableState) cachedValue4;
                    Function1 callback3 = lazyListScope -> ModuleSettingsListUi.resolveTarget(settingSearchIndex2, captured1, captured2, action, state10, captured3, (androidx.compose.foundation.lazy.LazyListScope) lazyListScope);
                    item4 = modifier7;
                    item5 = lazyListState;
                    item6 = paddingValues;
                    matched5 = matched9;
                    text8 = item16;
                    item8 = item15;
                    Companion = item14;
                    matched6 = matched8;
                    item9 = item13;
                    item10 = item12;
                    composer2.updateRememberedValue(callback3);
                    item11 = callback3;
                }
                LazyDslKt.LazyColumn((Modifier) item4, (LazyListState) item5, (PaddingValues) item6, matched5, ((androidx.compose.foundation.layout.Arrangement.Vertical)(text8)), (androidx.compose.ui.Alignment.Horizontal) item8, ((androidx.compose.foundation.gestures.FlingBehavior)(Companion)), matched6, (OverscrollEffect) item9, (LazyLayoutCacheWindow) item10, (Function1) item11, composer2, 6, 0, 1016);
                ThemedScrollbars.renderAutoVerticalLazyListScrollbar(boxScope, lazyListState, composer2, 14 & index7);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured4 = modifier;
            final java.lang.String captured5 = str6;
            final Setting captured6 = setting;
            final kotlin.jvm.functions.Function1 captured7 = callback;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsListUi.renderContent(configManager, str2, action, str3, str4, str5, captured4, captured5, captured6, captured7, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContent(String str, String str2, String str3, int idx, Composer composer, int changed) {
        renderSection(str, str2, str3, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final void renderSection(String str, String str2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1478961109);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Companion Companion = androidx.compose.ui.graphics.Brush.Companion;
            Color[] colors = new Color[] { ComposeGraphics.colorBox(ComposeGraphics.colorWithAlpha(color, 0.07F)), ComposeGraphics.colorBox(ComposeGraphics.colorTransparent()) };
            Modifier modifier2 = ComposeUiReflectBridge.BackgroundKt_background$default(modifier, ComposeGraphicsReflectBridge.Brush$Companion_verticalGradient_8A_3gB4$default(Companion, CollectionsKt.listOf(colors), 0.0F, 0.0F, 0, 14, null), null, 0.0F, 6, null);
            float amount = PRIMARY_FACTOR;
            byte sizeDp = 20;
            byte sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp2 = 22;
            byte sizeDp3 = 0;
            float dpSize2 = ComposeUnits.dp((float) sizeDp2);
            sizeDp3 = 18;
            float dpSize3 = ComposeUnits.dp((float) sizeDp3);
            modifier2 = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(modifier2, amount, dpSize2, dpSize, dpSize3);
            byte sizeDp4 = 8;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
            sizeDp2 = 48;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            TextStyle title_style = NebulaTypography.INSTANCE.getTITLE_STYLE();
            long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(19);
            long sp2 = TextUnitKt.getSp(24);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color2, null, sp, null, null, null, 0L, null, null, sp2, index2, false, 2, 0, null, title_style, composer2, 24576 | 14 & index, 25008, 108522);
            title_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            sp = TextUnitKt.getSp(12);
            sp2 = TextUnitKt.getSp(17);
            index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, null, color2, null, sp, null, null, null, 0L, null, null, sp2, index2, false, 4, 0, null, title_style, composer2, 24576 | 14 & index >> 3, 25008, 108522);
            composer2.endNode();
            modifier = Modifier.Companion;
            byte sizeDp5 = 20;
            modifier = ComposeLayout.fillMaxWidth(ComposeLayout.paddingHVDefault(modifier, ComposeUnits.dp((float) sizeDp5), 0.0F, 2), 0.0F, 1);
            byte sizeDp6 = 1;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp6)), ThemeColors.INSTANCE.divider(composer2, 6), null, 2), composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsListUi.renderContent(str, str2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final String resolveText(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    public static final SettingSearchIndex resolveStateHolder(androidx.compose.runtime.State state) {
        return getStateHolder(state);
    }

    public static final void processUiStateAlt(MutableState state, String str) {
        resetUiStateSecondaryAlt(state, str);
    }

    public static final void processCoroutineScopePrimary(CoroutineScope scope, MutableState state, MutableState state2, MutableState state3, androidx.compose.runtime.State state4, SuspendEditGuard suspendEditGuard, LazyListState lazyListState, String str) {
        processCoroutineScope(scope, state, state2, state3, state4, suspendEditGuard, lazyListState, str);
    }

    public static final Unit resolveTextAlt(String str) {
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(String str, String str2, int idx, Composer composer, int changed) {
        renderSection(str, str2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final void renderSection(String str, String str2, String str3, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1789505408);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(str3) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 24;
            Modifier modifier2 = ComposeLayout.paddingAll(modifier, ComposeUnits.dp((float) sizeDp));
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp2 = 54;
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            androidx.compose.ui.Alignment.Horizontal centerHorizontally = Alignment.Companion.getCenterHorizontally();
            byte sizeDp3 = 12;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, centerHorizontally, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, Companion);
            Painter painter = ComposeImageResources.rememberIconPainter(str, composer2, 14 & index);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.4F);
            modifier = Modifier.Companion;
            byte sizeDp4 = 40;
            Modifier modifier5 = ComposeLayout.size(modifier, ComposeUnits.dp((float) sizeDp4));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier5, color, composer2, 432 | Painter.$stable, 0);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(15);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24576 | 14 & index >> 3, 0, 131050);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str3, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24576 | 14 & index >> 6, 0, 131050);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsListUi.renderContent(str, str2, str3, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveTimestamp(long longVal, Set set, String str, long longVal2, Animatable animatable, Animatable animatable2, MutableState state, DrawScope drawScope) {
        byte sizeDp = 1;
        byte sizeDp2 = 0;
        float pxValue = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp));
        long val = ComposeGraphics.drawScopeSize(drawScope);
        int idx = (int) (val & 4294967295L);
        float amount = Float.intBitsToFloat(idx);
        long val2 = (long) Float.floatToRawIntBits(pxValue);
        long val3 = (long) Float.floatToRawIntBits(amount);
        ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(drawScope, longVal, 0L, ComposeUnits.sizeRaw(val2 << 32 | val3 & 4294967295L), 0.0F, null, null, 0, 122, null);
        if (isUiState(state) && CollectionsKt.contains(set, str)) {
            sizeDp2 = 2;
            float pxValue2 = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp2));
            float amount2 = (pxValue - pxValue2) / 2.0F;
            float amount3 = KotlinReflectBridge.unboxFloat(animatable.getValue());
            long val4 = (long) Float.floatToRawIntBits(amount2);
            long val5 = (long) Float.floatToRawIntBits(amount3);
            long val6 = ComposeUnits.offset(val4 << 32 | val5 & 4294967295L);
            float amount4 = KotlinReflectBridge.unboxFloat(animatable2.getValue());
            long val7 = (long) Float.floatToRawIntBits(pxValue2);
            val5 = (long) Float.floatToRawIntBits(amount4);
            ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(drawScope, longVal2, val6, ComposeUnits.sizeRaw(val7 << 32 | val5 & 4294967295L), 0.0F, null, null, 0, 120, null);
        }
        return Unit.INSTANCE;
    }

    static final void resetUiState(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    static final void resetUiStateAlt(MutableState state, Job job) {
        state.setValue(job);
    }

    public static final void processUiStatePrimary(MutableState state, String str) {
        resetUiStateExtra(state, str);
    }

    static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final void renderSection(String str, String str2, List list, Set set, String str3, Function1 callback, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1648548249);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= ((idx & 512) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= ((idx & 4096) == 0 ? composer2.changed(set) : composer2.changedInstance(set)) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(str3) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(callback) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((idx & 1572864) == 0) {
            index |= composer2.changed(modifier) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
            if ((defaultFlags & 64) != 0) {
                modifier = Modifier.Companion;
            }
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
            long color = ThemeColors.INSTANCE.divider(composer2, 6);
            Modifier modifier2 = ComposeGraphics.backgroundDefault(modifier, ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), 0.35F), null, 2);
            boolean flag = composer2.changed(color);
            Object obj = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Modifier modifier3 = modifier2;
                item = ((kotlin.jvm.functions.Function1) contentDrawScope -> ModuleSettingsListUi.resolveTimestamp(color, (androidx.compose.ui.graphics.drawscope.ContentDrawScope) contentDrawScope));
                modifier2 = modifier3;
                Function1 callback2 = (Function1) item;
                composer2.updateRememberedValue(callback2);
                item = callback2;
            }
            Modifier modifier4 = DrawModifierKt.drawWithContent(modifier2, (Function1) item);
            sizeDp = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier4);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            renderSection(str, str2, composer2, 14 & index | 112 & index);
            long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
            long sp = TextUnitKt.getSp(11);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            FontWeight bold = FontWeight.Companion.getBold();
            long sp2 = TextUnitKt.getSp(1);
            modifier2 = Modifier.Companion;
            float amount = PRIMARY_FACTOR;
            byte sizeDp2 = 14;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            sizeDp2 = 6;
            Modifier modifier6 = ComposeLayout.paddingLTRB(modifier2, amount, dpSize, 0.0F, ComposeUnits.dp((float) sizeDp2), 4);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("CATEGORIES", modifier6, color2, null, sp, null, bold, null, sp2, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 102260790, 0, 130728);
            Modifier modifier7 = ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
            byte sizeDp3 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier7);
            int index2 = 6 | 112 & sizeDp3 >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            Modifier modifier9 = ComposeLayout.verticalScroll(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), scrollState, false, null, false, 14);
            float amount2 = PRIMARY_FACTOR;
            byte sizeDp4 = 12;
            byte sizeDp5 = 0;
            float dpSize2 = ComposeUnits.dp((float) sizeDp4);
            sizeDp5 = 4;
            byte sizeDp6 = 0;
            float dpSize3 = ComposeUnits.dp((float) sizeDp5);
            sizeDp6 = 16;
            float dpSize4 = ComposeUnits.dp((float) sizeDp6);
            renderSection(list, set, str3, callback, scrollState, ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(modifier9, amount2, dpSize3, dpSize2, dpSize4), composer2, 14 & index >> 6 | 112 & index >> 6 | 896 & index >> 6 | 7168 & index >> 6, 0);
            byte sizeDp7 = 2;
            ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, ComposeUnits.dp((float) sizeDp7), composer2, 196608 | 14 & index2, 14);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured8 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsListUi.renderContent(str, str2, list, set, str3, callback, captured8, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final void processUiStateSecondary(MutableState state, String str) {
        resetUiStatePrimary(state, str);
    }

    static final boolean isStateHolderPrimary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final void resetUiStateExtra(MutableState state, String str) {
        state.setValue(str);
    }

    static final String resolveTextPrimary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    public static final Unit resolveTransformCallback(Function1 callback, String str) {
        callback.invoke(str);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(ConfigManager configManager, String str, Function0 action, String str2, String str3, String str4, Modifier modifier, String str5, Setting setting, Function1 callback, int idx, int index, Composer composer, int changed) {
        renderSection(configManager, str, action, str2, str3, str4, modifier, str5, setting, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final void processUiStateExtra(MutableState state, boolean flag) {
        resetUiState(state, flag);
    }

    static {
        byte byteVal = 24;
        FACTOR = ComposeUnits.dp((float) byteVal);
        byteVal = 24;
        PRIMARY_FACTOR = ComposeUnits.dp((float) byteVal);
    }

    static final String resolveTextSecondary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    public static final Unit renderContentAlt(String str, boolean flag, Function0 action, int idx, Composer composer, int changed) {
        renderSectionAlt(str, flag, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final Setting resolveSettingSecondary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Setting) state2.getValue();
    }

    public static final Unit resolveObservableMap(SnapshotStateMap snapshotStateMap, String str, LayoutCoordinates layoutCoordinates) {
        long val = LayoutCoordinatesKt.positionInParent(layoutCoordinates);
        int idx = (int) (val & 4294967295L);
        Float amount = Float.intBitsToFloat(idx);
        val = ComposeUiReflectBridge.LayoutCoordinates_getSize_YbymL2g(layoutCoordinates);
        Pair pair = TuplesKt.to(amount, (float) ((int) (val & 4294967295L)));
        if (!Objects.equals(snapshotStateMap.get(str), pair)) {
            snapshotStateMap.put(str, pair);
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(List list, Set set, String str, Function1 callback, ScrollState scrollState, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(list, set, str, callback, scrollState, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Function1 resolveTransformCallback(androidx.compose.runtime.State state) {
        return getTransformCallback(state);
    }

    static final void renderSectionAlt(String str, boolean flag, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1467422426);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            byte sizeDp = 0;
            Object obj = composer2.rememberedValue();
            boolean matched = false;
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
                composer2.startReplaceGroup(1443688487);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else if (isStateHolder(state)) {
                composer2.startReplaceGroup(1443690117);
                long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(1443691527);
                long color3 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val = color3;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp = 32;
            item = ComposeInteraction.clickable(ComposeInteraction.pointerHoverIcon(ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp)), PointerIcon.Companion.getHand(), false, 2), mutableInteractionSource2, null, false, null, null, action, 28);
            sizeDp = 14;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 4;
            Modifier modifier = ComposeLayout.paddingLTRB((Modifier) item, dpSize, 0.0F, ComposeUnits.dp((float) sizeDp), 0.0F, 10);
            obj = Alignment.Companion.getCenterStart();
            byte sizeDp2 = 48;
            matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy((Alignment) obj, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            boolean isStateHolder = isStateHolder(state);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long val2 = resolveTimestampPrimary(state2);
            long sp = TextUnitKt.getSp(13);
            FontWeight fontWeight = flag ? FontWeight.Companion.getMedium() : FontWeight.Companion.getNormal();
            Modifier modifier3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            MarqueeTextWidget.renderSection(str, isStateHolder, modifier3, body_style, val2, sp, fontWeight, 0.0F, 0.0F, composer2, 196992 | 14 & index, 384);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsListUi.renderContentAlt(str, flag, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final boolean isUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    static final Function1 getTransformCallback(androidx.compose.runtime.State state) {
        return (Function1) state.getValue();
    }

    public static final boolean isSetting(Setting setting, String str) {
        return matchesSetting(setting, str);
    }

    static final void resetUiStatePrimary(MutableState state, String str) {
        state.setValue(str);
    }

    public static final String resolveTextAlternate(MutableState state) {
        return resolveTextPrimary(state);
    }

    static final void resetUiStateSecondary(MutableState state, Setting setting) {
        state.setValue(setting);
    }

    public static final Unit renderContent(FilteredModuleSettingsSection filteredModuleSettingsSection, String str, MutableState state, Function0 action, MutableState state2, LazyItemScope lazyItemScope, Composer composer2, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(lazyItemScope) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            String title = filteredModuleSettingsSection.getTitle();
            boolean flag = Objects.equals(resolveTextSecondary(state), filteredModuleSettingsSection.getTitle());
            Modifier modifier = ComposeUiReflectBridge.LazyItemScope_animateItem$default(lazyItemScope, Modifier.Companion, null, null, null, 7, null);
            byte sizeDp = 14;
            modifier = ComposeLayout.paddingLTRB(modifier, 0.0F, 0.0F, 0.0F, ComposeUnits.dp((float) sizeDp), 7);
            Function2 block;
            if (str.length() == 0) {
                composer2.startReplaceGroup(31380711);
                composer2.endReplaceGroup();
                block = null;
            } else {
                composer2.startReplaceGroup(31394383);
                Function2 block2 = ComposableLambdaKt.rememberComposableLambda(-1715112811, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsListUi.renderContentAlt(action, filteredModuleSettingsSection, state2, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54);
                composer2.endReplaceGroup();
                block = block2;
            }
            ModuleSettingsView.renderSection(title, flag, modifier, block, composer2, 0, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(String str, String str2, Function1 callback, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String text2 = str;
            boolean flag = Objects.equals(str, str2);
            boolean matched = composer.changed(callback) | composer.changed(str);
            Object obj = composer.rememberedValue();
            Object item;
            if (!matched && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                boolean matched2 = flag;
                Function0 action = () -> ModuleSettingsListUi.resolveTransformCallback(callback, str);
                text2 = str;
                flag = matched2;
                composer.updateRememberedValue(action);
                item = action;
            }
            renderSectionAlt(text2, flag, (Function0) item, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final long resolveTimestampPrimary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit resolveTarget(SettingSearchIndex settingSearchIndex, String str, MutableState state, Function0 action, MutableState state2, MutableState state3, LazyListScope lazyListScope) {
        Iterable groups = settingSearchIndex.getGroups();
        for (Object item : groups) {
            FilteredModuleSettingsSection filteredModuleSettingsSection = (FilteredModuleSettingsSection) item;
            lazyListScope.item("category/" + filteredModuleSettingsSection.getTitle(), "category", (((kotlin.jvm.functions.Function3) ComposableLambdaKt.composableLambdaInstance(-1384318922, true, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> ModuleSettingsListUi.renderContent(filteredModuleSettingsSection, str, state, action, state2, (androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))))));
            String title = filteredModuleSettingsSection.getTitle();
            List entries = filteredModuleSettingsSection.getEntries();
            byte sizeDp = 28;
            SettingPanelRenderer.appendSettingItems(lazyListScope, title, entries, ComposeUnits.dp((float) sizeDp), resolveSetting(state3));
        }
        return Unit.INSTANCE;
    }

    public static final Setting resolveSettingAlternate(MutableState state) {
        return resolveSetting(state);
    }

    static final void resetUiStatePrimaryAlt(MutableState state, Setting setting) {
        state.setValue(setting);
    }

    public static final boolean isUiStatePrimary(MutableState state) {
        return isUiState(state);
    }

    static final void processActionCallback(Function0 action, MutableState state, FilteredModuleSettingsSection filteredModuleSettingsSection) {
        resetUiStateSecondary(state, ((SettingUiState) CollectionsKt.first(filteredModuleSettingsSection.getEntries())).getSetting());
        action.invoke();
    }

    public static final Unit renderContentAlt(Function0 action, FilteredModuleSettingsSection filteredModuleSettingsSection, MutableState state, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean flag = composer.changed(action) | composer.changedInstance(filteredModuleSettingsSection);
            Object remembered = ComposeStateUtils.remember(composer, flag, () -> (Function0) (() -> ModuleSettingsListUi.resolveTarget(filteredModuleSettingsSection, action, state)));
            renderSection((Function0) remembered, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final void processUiStatePrimaryAlt(MutableState state, Setting setting) {
        resetUiStatePrimaryAlt(state, setting);
    }

    public static final Unit renderContent(String str, String str2, List list, Set set, String str3, Function1 callback, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(str, str2, list, set, str3, callback, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    static final Job resolveActiveJob(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Job) state2.getValue();
    }

    static final void resetUiStateSecondaryAlt(MutableState state, String str) {
        state.setValue(str);
    }

    static final void renderSection(List list, Set set, String str, Function1 callback, ScrollState scrollState, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1917614338);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(set) : composer2.changedInstance(set)) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(str) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(scrollState) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((idx & 196608) == 0) {
            index |= composer2.changed(modifier) ? 131072 : 65536;
        }
        if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
            if ((defaultFlags & 32) != 0) {
                modifier = Modifier.Companion;
            }
            long color = ThemeColors.INSTANCE.divider(composer2, 6);
            long color2 = ThemeColors.INSTANCE.primary(composer2, 6);
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Object obj = composer2.consume(localDensity);
            Density density = (Density) obj;
            obj = composer2.rememberedValue();
            Object item2;
            if (obj == Composer.Companion.getEmpty()) {
                SnapshotStateMap snapshotStateMap = SnapshotStateKt.mutableStateMapOf();
                composer2.updateRememberedValue(snapshotStateMap);
                item2 = snapshotStateMap;
            } else {
                item2 = obj;
            }
            SnapshotStateMap snapshotStateMap2 = (SnapshotStateMap) item2;
            if (str != null) {
                item2 = (Pair) snapshotStateMap2.get(str);
            } else {
                item2 = null;
            }
            Pair pair = (Pair) item2;
            Object cachedValue = composer2.rememberedValue();
            if (cachedValue == Composer.Companion.getEmpty()) {
                Animatable animatable = ComposeInteraction.animatable(0.0F, 0.0F, 2);
                composer2.updateRememberedValue(animatable);
                item2 = animatable;
            } else {
                item2 = cachedValue;
            }
            Animatable animatable2 = (Animatable) item2;
            item2 = ComposeStateUtils.remember(composer2, () -> ComposeInteraction.animatable(0.0F, 0.0F, 2));
            Animatable animatable4 = (Animatable) item2;
            Object cachedValue2 = composer2.rememberedValue();
            byte sizeDp = 0;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state);
                item2 = state;
            } else {
                item2 = cachedValue2;
            }
            obj = (MutableState) item2;
            item2 = pair;
            boolean matched = composer2.changed(pair) | composer2.changedInstance(animatable2) | composer2.changedInstance(animatable4) | composer2.changed(density) | (index & 57344) == 16384;
            Object cachedValue3 = composer2.rememberedValue();
            sizeDp = 0;
            Object item3;
            if (!matched && cachedValue3 != Composer.Companion.getEmpty()) {
                item3 = cachedValue3;
            } else {
                item3 = new ExtendedAsyncTask(pair, animatable2, animatable4, density, scrollState, (MutableState) obj, null);
                item2 = pair;
                Function2 block = (Function2) item3;
                composer2.updateRememberedValue(block);
                item3 = block;
            }
            EffectsKt.LaunchedEffect(item2, (Function2) item3, composer2, 0);
            item2 = modifier;
            boolean matched2 = composer2.changed(color) | ((index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(set)) | (index & 896) == 256 | composer2.changed(color2) | composer2.changedInstance(animatable2) | composer2.changedInstance(animatable4);
            Object cachedValue4 = composer2.rememberedValue();
            sizeDp = 0;
            if (!matched2 && cachedValue4 != Composer.Companion.getEmpty()) {
                item3 = cachedValue4;
            } else {
                final androidx.compose.runtime.MutableState captured9 = (MutableState) obj;
                item3 = ((kotlin.jvm.functions.Function1) drawScope -> ModuleSettingsListUi.resolveTimestamp(color, set, str, color2, animatable2, animatable4, captured9, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope));
                item2 = modifier;
                Function1 callback2 = (Function1) item3;
                composer2.updateRememberedValue(callback2);
                item3 = callback2;
            }
            Modifier modifier2 = DrawModifierKt.drawBehind((Modifier) item2, (Function1) item3);
            sizeDp = 0;
            cachedValue = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy((androidx.compose.foundation.layout.Arrangement.Vertical) cachedValue, start, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            int index2 = 6 | 112 & sizeDp >> 6;
            Composer composer4 = composer2;
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            composer2.startReplaceGroup(24724593);
            Iterable iterable = list;
            for (Object item : iterable) {
                String text2 = (String) item;
                composer4.startMovableGroup(954206905, text2);
                boolean matched3 = set.contains(text2);
                EnterTransition enterTransition = ComposeUiReflectBridge.EnterExitTransitionKt_expandVertically$default(null, null, false, null, 15, null).plus(ComposeInteraction.fadeIn(null, 0.0F, 3));
                ExitTransition exitTransition = ComposeUiReflectBridge.EnterExitTransitionKt_shrinkVertically$default(null, null, false, null, 15, null).plus(ComposeInteraction.fadeOut(null, 0.0F, 3));
                item2 = Modifier.Companion;
                boolean changed = composer4.changed(text2);
                item3 = ComposeStateUtils.remember(composer4, changed, () -> ((kotlin.jvm.functions.Function1) layoutCoordinates -> ModuleSettingsListUi.resolveObservableMap(snapshotStateMap2, text2, (androidx.compose.ui.layout.LayoutCoordinates) layoutCoordinates)));
                Modifier modifier5 = OnGloballyPositionedModifierKt.onGloballyPositioned((Modifier) item2, (Function1) item3);
                AnimatedVisibilityKt.AnimatedVisibility(columnScope, matched3, modifier5, enterTransition, exitTransition, null, ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-1092610217, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> ModuleSettingsListUi.renderContentExtra(text2, str, callback, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer4, 54))), composer4, 1600512 | 14 & index2, 16);
                composer4.endMovableGroup();
            }
            composer4.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured10 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ModuleSettingsListUi.renderContent(list, set, str, callback, scrollState, captured10, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveTarget(FilteredModuleSettingsSection filteredModuleSettingsSection, Function0 action, MutableState state) {
        processActionCallback(action, state, filteredModuleSettingsSection);
        return Unit.INSTANCE;
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final LazyListState lazyListState;

        public final float factor;

        public final androidx.compose.runtime.State stateHolder;

        public final SuspendEditGuard clientClass;

        public final MutableState uiState;

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Flow flow = SnapshotStateKt.snapshotFlow(((kotlin.jvm.functions.Function0) () -> ModuleSettingsListUi.AsyncTask.resolvePair(this.lazyListState, this.factor, this.stateHolder)));
                    FlowCollector stateData = new ModuleSettingsListUi.AsyncTask.StateData(this.clientClass, this.uiState);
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

        public static final Pair resolvePair(LazyListState lazyListState2, float floatVal, androidx.compose.runtime.State state) {
            Iterable visibleItemsInfo = lazyListState2.getLayoutInfo().getVisibleItemsInfo();
            Iterator it = visibleItemsInfo.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                    Object item = it.next();
                    LazyListItemInfo lazyListItemInfo = (LazyListItemInfo) item;
                    if (!((float) (lazyListItemInfo.getOffset() + lazyListItemInfo.getSize()) > floatVal)) {
                        continue;
                    }
                    obj = item;
                    break;
                }
            LazyListItemInfo lazyListItemInfo2 = (LazyListItemInfo) obj;
            obj = ModuleSettingsListUi.resolveLazyListState(lazyListState2);
            String str;
            if (lazyListItemInfo2 != null) {
                Object item2 = obj;
                str = (String) CollectionsKt.getOrNull(ModuleSettingsListUi.resolveStateHolder(state).getGroupByFlatIndex(), lazyListItemInfo2.getIndex());
                obj = item2;
            } else {
                str = null;
            }
            return TuplesKt.to(obj, str);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public AsyncTask(LazyListState lazyListState2, float factor2, androidx.compose.runtime.State stateHolder2, SuspendEditGuard clientClass2, MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.lazyListState = lazyListState2;
            this.factor = factor2;
            this.stateHolder = stateHolder2;
            this.clientClass = clientClass2;
            this.uiState = uiState2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ModuleSettingsListUi.AsyncTask(this.lazyListState, this.factor, this.stateHolder, this.clientClass, this.uiState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ModuleSettingsListUi.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final class StateData implements FlowCollector {

            public final SuspendEditGuard clientClass;

            public final MutableState uiState;

            public final Object resolvePair(Pair pair, Continuation continuation) {
                Object obj = pair.component1();
                String str = (String) pair.component2();
                if (str != null && this.clientClass.consumeExternalChange(obj)) {
                    ModuleSettingsListUi.processUiStatePrimary(this.uiState, str);
                    return Unit.INSTANCE;
                } else {
                    return Unit.INSTANCE;
                }
            }

            public StateData(SuspendEditGuard clientClass2, MutableState uiState2) {
                this.clientClass = clientClass2;
                this.uiState = uiState2;
            }

            @Override
            public Object emit(Object obj, Continuation continuation) {
                return this.resolvePair((Pair) obj, continuation);
            }
        }
    }


    public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final String text;

        public final androidx.compose.runtime.State stateHolder;

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (this.text != null) {
                        String text2 = this.text;
                        androidx.compose.runtime.State stateHolder2 = this.stateHolder;
                        ModuleSettingsListUi.resolveTransformCallback(stateHolder2).invoke(text2);
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ModuleSettingsListUi.SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public SecondaryAsyncTask(String text2, androidx.compose.runtime.State stateHolder2, Continuation continuation) {
            super(2, continuation);
            this.text = text2;
            this.stateHolder = stateHolder2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ModuleSettingsListUi.SecondaryAsyncTask(this.text, this.stateHolder, continuation);
        }
    }

    public static final class PointerInputHandler implements PointerInputEventHandler {

        public final FocusManager focusManager;

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeInteraction.detectTapGestures(pointerInputScope, null, null, null, ((kotlin.jvm.functions.Function1) offset -> ModuleSettingsListUi.PointerInputHandler.resolveFocusManager(this.focusManager, (androidx.compose.ui.geometry.Offset) offset)), 7, continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public PointerInputHandler(FocusManager focusManager2) {
            this.focusManager = focusManager2;
        }

        public static final Unit resolveFocusManager(FocusManager focusManager2, Offset offset) {
            ComposeUiReflectBridge.FocusManager_clearFocus$default(focusManager2, false, 1, null);
            return Unit.INSTANCE;
        }
    }

    public static final class AlternateAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final String text;

        public final LazyListState lazyListState;

        public final MutableState uiState;

        public final MutableState primaryUiState;

        public final androidx.compose.runtime.State stateHolder;

        public final MutableState secondaryUiState;

        public final MutableState alternateUiState;

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (Objects.equals(this.text, ModuleSettingsListUi.resolveTextAlternate(this.uiState))) {
                        return Unit.INSTANCE;
                    }
                    ModuleSettingsListUi.processUiStateAlt(this.uiState, this.text);
                    Setting setting = ModuleSettingsListUi.resolveSettingPrimary(this.primaryUiState);
                    ModuleSettingsListUi.processUiState(this.primaryUiState, null);
                    Integer intVal;
                    if (setting != null) {
                        SettingSearchIndex settingSearchIndex = ModuleSettingsListUi.resolveStateHolder(this.stateHolder);
                        intVal = settingSearchIndex.findSettingFlatIndex(setting);
                    } else {
                        intVal = null;
                    }
                    Integer intVal2 = intVal;
                    if (intVal2 != null) {
                        ModuleSettingsListUi.processUiStatePrimary(this.secondaryUiState, (String) ModuleSettingsListUi.resolveStateHolder(this.stateHolder).getGroupByFlatIndex().get(intVal2));
                        ModuleSettingsListUi.processUiStatePrimaryAlt(this.alternateUiState, setting);
                    }
                    LazyListState lazyListState2 = this.lazyListState;
                    int idx;
                    if (intVal2 != null) {
                        int index = intVal2.intValue();
                        LazyListState lazyListState3 = lazyListState2;
                        int index2 = index - 1;
                        lazyListState2 = lazyListState3;
                        idx = index2;
                    } else {
                        idx = 0;
                    }
                    ComposeUiReflectBridge.LazyListState_requestScrollToItem$default(lazyListState2, idx, 0, 2, null);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public AlternateAsyncTask(String text2, LazyListState lazyListState2, MutableState uiState2, MutableState primaryUiState2, androidx.compose.runtime.State stateHolder2, MutableState secondaryUiState2, MutableState alternateUiState2, Continuation continuation) {
            super(2, continuation);
            this.text = text2;
            this.lazyListState = lazyListState2;
            this.uiState = uiState2;
            this.primaryUiState = primaryUiState2;
            this.stateHolder = stateHolder2;
            this.secondaryUiState = secondaryUiState2;
            this.alternateUiState = alternateUiState2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ModuleSettingsListUi.AlternateAsyncTask(this.text, this.lazyListState, this.uiState, this.primaryUiState, this.stateHolder, this.secondaryUiState, this.alternateUiState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ModuleSettingsListUi.AlternateAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }
    }

    public static final class FallbackAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final MutableState uiState;

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (ModuleSettingsListUi.resolveSettingAlternate(this.uiState) == null) {
                        return Unit.INSTANCE;
                    }
                    long val = DurationKt.toDuration(1.5, DurationUnit.SECONDS);
                    Continuation continuation = this;
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ModuleSettingsListUi.processUiStatePrimaryAlt(this.uiState, null);
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public FallbackAsyncTask(MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.uiState = uiState2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ModuleSettingsListUi.FallbackAsyncTask(this.uiState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ModuleSettingsListUi.FallbackAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }
    }


    public static final class JumpToRef extends FunctionReferenceImpl implements Function1 {

        public final CoroutineScope coroutineScope;

        public final MutableState uiState;

        public final MutableState primaryUiState;

        public final MutableState secondaryUiState;

        public final androidx.compose.runtime.State stateHolder;

        public final SuspendEditGuard clientClass;

        public final LazyListState lazyListState;

        @Override
        public Object invoke(Object obj) {
            this.applyText((String) obj);
            return Unit.INSTANCE;
        }

        public JumpToRef(CoroutineScope coroutineScope2, MutableState uiState2, MutableState primaryUiState2, MutableState secondaryUiState2, androidx.compose.runtime.State stateHolder2, SuspendEditGuard clientClass2, LazyListState lazyListState2) {
            super(1, Kotlin.class, "jumpTo", "SettingsBrowser$jumpTo(Lkotlinx/coroutines/CoroutineScope;Landroidx/compose/runtime/MutableState;Landroidx/compose/runtime/MutableState;Landroidx/compose/runtime/MutableState;Landroidx/compose/runtime/State;Lzip/nebula/client/ui/compose/SuspendEditGuard;Landroidx/compose/foundation/lazy/LazyListState;Ljava/lang/String;)V", 0);
            this.coroutineScope = coroutineScope2;
            this.uiState = uiState2;
            this.primaryUiState = primaryUiState2;
            this.secondaryUiState = secondaryUiState2;
            this.stateHolder = stateHolder2;
            this.clientClass = clientClass2;
            this.lazyListState = lazyListState2;
        }

        public final void applyText(String str) {
            ModuleSettingsListUi.processCoroutineScopePrimary(this.coroutineScope, this.uiState, this.primaryUiState, this.secondaryUiState, this.stateHolder, this.clientClass, this.lazyListState, str);
        }
    }

}
