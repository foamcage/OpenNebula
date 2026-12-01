package zip.nebula.client.ui.screen.dashboard;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.core.InfiniteRepeatableSpec;
import androidx.compose.animation.core.InfiniteTransition;
import androidx.compose.animation.core.InfiniteTransitionKt;
import androidx.compose.animation.core.RepeatMode;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.gestures.ScrollableState;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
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
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListItemInfo;
import androidx.compose.foundation.lazy.LazyListLayoutInfo;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.foundation.text.BasicTextFieldKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MonotonicFrameClockKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.ShadowKt;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.focus.FocusRequesterModifierKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.graphics.shadow.Shadow;
import androidx.compose.ui.input.key.Key;
import androidx.compose.ui.input.key.KeyEvent;
import androidx.compose.ui.input.key.KeyEventType;
import androidx.compose.ui.input.key.KeyInputModifierKt;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Intrinsics.Kotlin;
import kotlin.reflect.KFunction;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.input.ChipItem;
import zip.nebula.client.ui.widget.core.CustomScrollbarContainer;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeKeys;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.screen.core.SpotlightEntry;
import zip.nebula.client.ui.screen.core.SpotlightIndexBuilder;

/** Extracted helper routines for {@link MacroDashboardPanel}. */
final class MacroDashboardPanelSections {
    private MacroDashboardPanelSections() {}

    static void renderPanel(Function0 action, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-256442342);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(action) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                Object remembered = ComposeStateUtils.remember(composer2, () -> (Function0) (MacroDashboardPanel::resolveMacroDashboard));
                action = (Function0) remembered;
            }
            Object cachedValue = composer2.rememberedValue();
            Object item5;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(true);
                composer2.updateRememberedValue(state);
                item5 = state;
            } else {
                item5 = cachedValue;
            }
            MutableState state2 = (MutableState) item5;
            Object cachedValue2 = composer2.rememberedValue();
            int index2 = 0;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                MutableState state3 = ComposeStateUtils.mutableStateOf("");
                composer2.updateRememberedValue(state3);
                item5 = state3;
            } else {
                item5 = cachedValue2;
            }
            MutableState state4 = (MutableState) item5;
            Object cachedValue3 = composer2.rememberedValue();
            short mask = 0;
            if (cachedValue3 == Composer.Companion.getEmpty()) {
                MutableState state5 = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(state5);
                item5 = state5;
            } else {
                item5 = cachedValue3;
            }
            MutableState state6 = (MutableState) item5;
            index2 = 0;
            Object cachedValue4 = composer2.rememberedValue();
            byte sizeDp = 0;
            if (cachedValue4 == Composer.Companion.getEmpty()) {
                FocusRequester focusRequester = new FocusRequester();
                composer2.updateRememberedValue(focusRequester);
                item5 = focusRequester;
            } else {
                item5 = cachedValue4;
            }
            FocusRequester focusRequester2 = (FocusRequester) item5;
            item5 = Unit.INSTANCE;
            index2 = 0;
            Object cachedValue5 = composer2.rememberedValue();
            sizeDp = 0;
            Object item6;
            if (cachedValue5 == Composer.Companion.getEmpty()) {
                Unit unit = (Unit) item5;
                item6 = new MacroDashboardPanel.SecondaryAsyncTask(focusRequester2, null);
                item5 = unit;
                Function2 block = (Function2) item6;
                composer2.updateRememberedValue(block);
                item6 = block;
            } else {
                item6 = cachedValue5;
            }
            EffectsKt.LaunchedEffect(item5, (Function2) item6, composer2, 6);
            cachedValue = SpotlightIndexBuilder.INSTANCE.resolveItems(MacroDashboardPanel.canHandleUiState(state2));
            String text = MacroDashboardPanel.resolveText(state4);
            sizeDp = ((composer2.changed(cachedValue) | composer2.changed(text)) ? (byte) 1 : (byte) 0);
            int index3 = 0;
            Object cachedValue6 = composer2.rememberedValue();
            byte sizeDp2 = 0;
            if (((sizeDp) == 0) && cachedValue6 != Composer.Companion.getEmpty()) {
                item5 = cachedValue6;
            } else {
                Iterable iterable = (Iterable) cachedValue;
                Collection list = new ArrayList();
                for (Object item : iterable) {
                    SpotlightEntry spotlightEntry = (SpotlightEntry) item;
                    if (spotlightEntry.isText(MacroDashboardPanel.resolveText(state4))) {
                        list.add(item);
                    }
                }
                List list2 = (List) list;
                Iterable iterable2 = list2;
                Collection list3 = new ArrayList();
                for (Object item2 : iterable2) {
                    SpotlightEntry spotlightEntry2 = (SpotlightEntry) item2;
                    if (spotlightEntry2.getRecentOrder() != null) {
                        list3.add(item2);
                    }
                }
                Iterable iterable3 = (List) list3;
                List list4 = CollectionsKt.sortedWith(iterable3, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         SpotlightEntry cmpSpotlightEntry = (SpotlightEntry)_cmpA1;
         Comparable cmpRecentOrder = cmpSpotlightEntry.getRecentOrder();
         cmpSpotlightEntry = (SpotlightEntry)_cmpB1;
         Comparable cmpComparable = cmpRecentOrder;
         return ComparisonsKt.compareValues(cmpComparable, cmpSpotlightEntry.getRecentOrder());
      }));
                item5 = list4;
                Iterable iterable4 = list2;
                Collection collection = (Collection) item5;
                Collection list5 = new ArrayList();
                for (Object item3 : iterable4) {
                    SpotlightEntry spotlightEntry3 = (SpotlightEntry) item3;
                    if (spotlightEntry3.getRecentOrder() == null) {
                        list5.add(item3);
                    }
                }
                List list6 = CollectionsKt.plus(collection, (List) list5);
                composer2.updateRememberedValue(list6);
                item5 = list6;
            }
            List list7 = (List) item5;
            Iterable iterable5 = list7;
            sizeDp = 0;
            int index4;
            if (iterable5 instanceof Collection && ((Collection) iterable5).isEmpty()) {
                index4 = 0;
            } else {
                index3 = 0;
                for (Object item4 : iterable5) {
                    SpotlightEntry spotlightEntry4 = (SpotlightEntry) item4;
                    if (spotlightEntry4.getRecentOrder() != null) {
                        if (++index3 < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                index4 = index3;
            }
            index2 = index4;
            item5 = MacroDashboardPanel.canHandleUiState(state2);
            item6 = MacroDashboardPanel.resolveText(state4);
            Object count = list7.size();
            sizeDp = ((composer2.changedInstance(list7)) ? (byte) 1 : (byte) 0);
            byte sizeDp3 = 0;
            cachedValue6 = composer2.rememberedValue();
            sizeDp2 = 0;
            Object item7;
            if (((sizeDp) == 0) && cachedValue6 != Composer.Companion.getEmpty()) {
                item7 = cachedValue6;
            } else {
                Integer intVal = ((Integer) count);
                String text2 = (String) item6;
                Boolean boolVal = (Boolean) item5;
                Function2 altAsyncTask = new MacroDashboardPanel.AltAsyncTask(state6, list7, null);
                item5 = boolVal;
                item6 = text2;
                count = intVal;
                composer2.updateRememberedValue(altAsyncTask);
                item7 = altAsyncTask;
            }
            EffectsKt.LaunchedEffect(item5, item6, count, (Function2) item7, composer2, 0);
            item5 = Modifier.Companion;
            mask = 620;
            sizeDp = 0;
            item5 = ComposeLayout.width((Modifier) item5, ComposeUnits.dp((float) mask));
            mask = 620;
            sizeDp = 0;
            item5 = ComposeLayout.heightIn((Modifier) item5, 0.0F, ComposeUnits.dp((float) mask), 1);
            item6 = MacroDashboardPanel.roundedCornerShape;
            sizeDp = 23;
            sizeDp3 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp3 = 14;
            float dpSize2 = ComposeUnits.dp((float) sizeDp3);
            long color = ThemeColors.INSTANCE.scrim(composer2, 6);
            byte sizeDp4 = 0;
            byte sizeDp5 = 0;
            float dpSize3 = ComposeUnits.dp((float) sizeDp4);
            sizeDp5 = 0;
            float dpSize4 = ComposeUnits.dp((float) sizeDp5);
            long val = (long) Float.floatToRawIntBits(dpSize3);
            long val2 = (long) Float.floatToRawIntBits(dpSize4);
            long val3 = ComposeTextUnitReflectBridge.DpOffset_constructor_impl(val << 32 | val2 & 4294967295L);
            item5 = ComposeGraphics.backgroundDefault(ClipKt.clip(ShadowKt.dropShadow((Modifier) item5, (Shape) item6, KotlinReflectBridge.newSynthetic(Shadow.class, "(FLandroidx/compose/ui/graphics/Brush;FJFIILkotlin/jvm/internal/DefaultConstructorMarker;)V", dpSize, color, dpSize2, val3, 0.387F, 0, 32, null)), MacroDashboardPanel.roundedCornerShape), ThemeColors.INSTANCE.background(composer2, 6), null, 2);
            byte sizeDp6 = 1;
            boolean matched = false;
            item5 = ComposeGraphics.border((Modifier) item5, ComposeUnits.dp((float) sizeDp6), ThemeColors.INSTANCE.divider(composer2, 6), MacroDashboardPanel.roundedCornerShape);
            matched = composer2.changedInstance(list7);
            cachedValue6 = composer2.rememberedValue();
            sizeDp2 = 0;
            if (!matched && cachedValue6 != Composer.Companion.getEmpty()) {
                item6 = cachedValue6;
            } else {
                Modifier modifier = (Modifier) item5;
                item6 = new MacroDashboardPanel.AltActionCallback(list7, state6, action, state2);
                item5 = modifier;
                Function1 callback = (Function1) item6;
                composer2.updateRememberedValue(callback);
                item6 = callback;
            }
            Modifier modifier2 = KeyInputModifierKt.onPreviewKeyEvent((Modifier) item5, (Function1) item6);
            sizeDp2 = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            item5 = MacroDashboardPanel.resolveText(state4);
            boolean matched2 = false;
            Object cachedValue7 = composer2.rememberedValue();
            short mask2 = 0;
            if (cachedValue7 == Composer.Companion.getEmpty()) {
                String text3 = (String) item5;
                item6 = ((kotlin.jvm.functions.Function1) str -> MacroDashboardPanel.resolveUiState(state4, (java.lang.String) str));
                item5 = text3;
                Function1 callback2 = (Function1) item6;
                composer2.updateRememberedValue(callback2);
                item6 = callback2;
            } else {
                item6 = cachedValue7;
            }
            MacroDashboardPanel.renderPanel((String) item5, (Function1) item6, focusRequester2, composer2, 432);
            MacroDashboardPanel.renderContentSecondary(composer2, 0);
            item5 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp7 = 16;
            matched2 = false;
            float dpSize5 = ComposeUnits.dp((float) sizeDp7);
            sizeDp7 = 10;
            matched2 = false;
            Modifier modifier4 = ComposeLayout.paddingHV((Modifier) item5, dpSize5, ComposeUnits.dp((float) sizeDp7));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            mask2 = 390;
            androidx.compose.foundation.layout.Arrangement.Horizontal start2 = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(start2, centerVertically, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            ChipItem[] chipItems = new ChipItem[] { new ChipItem("all", "All keybinds"), new ChipItem("macros", "Macros only") };
            item5 = CollectionsKt.listOf(chipItems);
            item6 = MacroDashboardPanel.canHandleUiState(state2) ? "all" : "macros";
            Object cachedValue8 = composer2.rememberedValue();
            if (cachedValue8 == Composer.Companion.getEmpty()) {
                String text4 = (String) item6;
                List list8 = (List) item5;
                Object callback3 = (kotlin.jvm.functions.Function1) (str -> MacroDashboardPanel.resolveUiStateSecondary(state2, (java.lang.String) str));
                item5 = list8;
                item6 = text4;
                composer2.updateRememberedValue(callback3);
                count = ((callback3));
            } else {
                count = cachedValue8;
            }
            CustomScrollbarContainer.renderSection((List) item5, (String) item6, (kotlin.jvm.functions.Function1)(count), ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 384 | ChipItem.STABILITY_FLAGS, 0);
            List list9 = CollectionsKt.listOf("/");
            MacroDashboardPanel.renderPanel("Toggle view", list9, null, composer2, 54, 4);
            composer2.endNode();
            MacroDashboardPanel.renderContentSecondary(composer2, 0);
            item5 = columnScope.weight(Modifier.Companion, 1.0F, false);
            item6 = list7;
            int index5 = index2;
            item7 = MacroDashboardPanel.canHandleUiState(state2) ? "All keybinds" : "All macros";
            String text5 = MacroDashboardPanel.resolveText(state4);
            Integer intVal2 = MacroDashboardPanel.resolveCount(state6);
            matched2 = (index & 14) == 4;
            cachedValue7 = composer2.rememberedValue();
            Object item8;
            if (!matched2 && cachedValue7 != Composer.Companion.getEmpty()) {
                item8 = cachedValue7;
            } else {
                Integer intVal3 = intVal2;
                String text6 = text5;
                String text7 = (String) item7;
                Modifier modifier6 = (Modifier) item5;
                KFunction invokeAndCloseRef = new MacroDashboardPanel.InvokeAndCloseRef(action, state6);
                item5 = modifier6;
                item6 = list7;
                index5 = index2;
                item7 = text7;
                text5 = text6;
                intVal2 = intVal3;
                composer2.updateRememberedValue(invokeAndCloseRef);
                item8 = invokeAndCloseRef;
            }
            MacroDashboardPanel.renderPanel((Modifier) item5, (List) item6, index5, (String) item7, text5, intVal2, (Function1) item8, composer2, 0, 0);
            MacroDashboardPanel.renderContentSecondary(composer2, 0);
            MacroDashboardPanel.renderContent(composer2, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final kotlin.jvm.functions.Function0 captured1 = action;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroDashboardPanel.renderPanelSecondary(captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderPanel(Modifier modifier, List list, int idx, String str, String str2, Integer intVal, Function1 callback, Composer composer2, int changed, int defaultFlags) {
        composer2 = composer2.startRestartGroup(2072844787);
        int index = changed;
        if ((defaultFlags & 1) != 0) {
            index = changed | 6;
        } else if ((changed & 6) == 0) {
            index = changed | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= ((changed & 64) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(idx) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= composer2.changed(str) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            index |= composer2.changed(str2) ? 16384 : 8192;
        }
        if ((changed & 196608) == 0) {
            index |= composer2.changed(intVal) ? 131072 : 65536;
        }
        if ((changed & 1572864) == 0) {
            index |= composer2.changedInstance(callback) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            if (list.isEmpty()) {
                composer2.startReplaceGroup(-920438799);
                MacroDashboardPanel.renderPanelAlt(str2, modifier, composer2, 14 & index >> 12 | 112 & index << 3, 0);
                composer2.endReplaceGroup();
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    final androidx.compose.ui.Modifier captured2 = modifier;
                    scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroDashboardPanel.renderPanel(captured2, list, idx, str, str2, intVal, callback, changed, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            composer2.startReplaceGroup(-920348465);
            composer2.endReplaceGroup();
            LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
            List list2 = CollectionsKt.drop(list, idx);
            boolean flag = idx > 0;
            Integer intVal2 = intVal;
            Integer count = list.size();
            Integer intVal3 = idx;
            boolean matched = (index & 458752) == 131072 | ((index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(list)) | composer2.changed(flag) | (index & 896) == 256 | composer2.changed(lazyListState);
            boolean matched2 = false;
            Object obj = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item;
            if (!matched && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Integer intVal4 = intVal3;
                Integer intVal5 = count;
                Function2 asyncTask = new MacroDashboardAsyncTask(intVal, list, flag, idx, lazyListState, null);
                intVal2 = intVal;
                count = intVal5;
                intVal3 = intVal4;
                composer2.updateRememberedValue(asyncTask);
                item = asyncTask;
            }
            EffectsKt.LaunchedEffect(intVal2, count, intVal3, (Function2) item, composer2, 14 & index >> 15 | 896 & index);
            Modifier modifier2 = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
            sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched2 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            int index2 = 6 | 112 & sizeDp >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            Modifier modifier4 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 10;
            byte sizeDp3 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            sizeDp3 = 14;
            byte sizeDp4 = 0;
            float dpSize2 = ComposeUnits.dp((float) sizeDp3);
            sizeDp4 = 8;
            byte sizeDp5 = 0;
            float dpSize3 = ComposeUnits.dp((float) sizeDp4);
            sizeDp5 = 8;
            float dpSize4 = ComposeUnits.dp((float) sizeDp5);
            PaddingValues paddingValues = ComposeUiReflectBridge.PaddingKt_PaddingValues_a9UjIt4(dpSize, dpSize3, dpSize2, dpSize4);
            sizeDp2 = 2;
            boolean matched3 = false;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            Modifier modifier5 = modifier4;
            LazyListState lazyListState2 = lazyListState;
            PaddingValues paddingValues2 = paddingValues;
            boolean matched4 = false;
            Vertical vertical = horizontalOrVertical;
            Object item2 = null;
            Object item3 = null;
            boolean matched5 = false;
            Object item4 = null;
            Object item5 = null;
            matched3 = composer2.changed(flag) | ((index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(list)) | (index & 896) == 256 | (index & 458752) == 131072 | (index & 3670016) == 1048576 | composer2.changedInstance(list2) | (index & 7168) == 2048;
            Object cachedValue = composer2.rememberedValue();
            Object item6;
            if (!matched3 && cachedValue != Composer.Companion.getEmpty()) {
                item6 = cachedValue;
            } else {
                Object item7 = null;
                Object item8 = null;
                boolean matched6 = false;
                Object item9 = null;
                Object item10 = null;
                Vertical vertical2 = vertical;
                boolean matched7 = false;
                Function1 callback2 = lazyListScope -> MacroDashboardPanel.resolveRecentMacros(flag, list, idx, list2, intVal, callback, str, (androidx.compose.foundation.lazy.LazyListScope) lazyListScope);
                modifier5 = modifier4;
                lazyListState2 = lazyListState;
                paddingValues2 = paddingValues;
                matched4 = matched7;
                vertical = vertical2;
                item2 = item10;
                item3 = item9;
                matched5 = matched6;
                item4 = item8;
                item5 = item7;
                composer2.updateRememberedValue(callback2);
                item6 = callback2;
            }
            LazyDslKt.LazyColumn(modifier5, lazyListState2, paddingValues2, matched4, vertical, (Horizontal) item2, (FlingBehavior) item3, matched5, (OverscrollEffect) item4, (LazyLayoutCacheWindow) item5, (Function1) item6, composer2, 24582, 0, 1000);
            byte sizeDp6 = 8;
            ThemedScrollbars.renderVerticalLazyListScrollbar(boxScope, lazyListState, null, null, ComposeUnits.dp((float) sizeDp6), 0.0F, null, composer2, 24576 | 14 & index2, 54);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            final androidx.compose.ui.Modifier captured3 = modifier;
            scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MacroDashboardPanel.renderPanelSecondary(captured3, list, idx, str, str2, intVal, callback, changed, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }
}
