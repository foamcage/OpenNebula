package zip.nebula.client.ui.screen.core;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.animation.core.EasingFunctionsKt;
import androidx.compose.animation.core.FiniteAnimationSpec;
import androidx.compose.animation.core.InfiniteRepeatableSpec;
import androidx.compose.animation.core.InfiniteTransition;
import androidx.compose.animation.core.InfiniteTransitionKt;
import androidx.compose.animation.core.RepeatMode;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.FlowLayoutKt;
import androidx.compose.foundation.layout.FlowRowScope;
import androidx.compose.foundation.layout.IntrinsicKt;
import androidx.compose.foundation.layout.IntrinsicSize;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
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
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.DelayKt;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.routes.waypoint.AotvWaypoint;
import zip.nebula.client.feature.routes.waypoint.EtherwarpWaypoint;
import zip.nebula.client.feature.routes.engine.ForagingRoute;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint;
import zip.nebula.client.feature.routes.engine.MiningRoute;
import zip.nebula.client.feature.routes.engine.MultiRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteBuilderCommand;
import zip.nebula.client.feature.routes.editor.RouteEditorFeature;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.RouteRegistry;
import zip.nebula.client.feature.routes.engine.RouteRenderingFeature;
import zip.nebula.client.feature.routes.RouteSharingCodec;
import zip.nebula.client.feature.routes.editor.RouteSharingScreen;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.engine.SimpleRoute;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.waypoint.WaitTimeWaypoint;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.runtime.GuiNavigationLocals;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.input.ChipItem;
import zip.nebula.client.ui.widget.core.CustomScrollbarContainer;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;

/** Extracted helper routines for {@link RoutesBrowserScreen}. */
final class RoutesBrowserScreenSections {
    private RoutesBrowserScreenSections() {}

    static void renderSection(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(521175693);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            RoutesScreenState routesScreenState = RoutesBrowserScreen.rememberUiValue(composer2, 0);
            CompositionLocal local_search_query = GuiNavigationLocals.getLOCAL_SEARCH_QUERY();
            Object obj = composer2.consume(local_search_query);
            String text = (String) obj;
            obj = composer2.rememberedValue();
            Object item2;
            if (obj == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf("all");
                composer2.updateRememberedValue(state);
                item2 = state;
            } else {
                item2 = obj;
            }
            MutableState state2 = (MutableState) item2;
            Object cachedValue = composer2.rememberedValue();
            boolean matched = false;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableState state3 = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state3);
                item2 = state3;
            } else {
                item2 = cachedValue;
            }
            MutableState state4 = (MutableState) item2;
            List routes = routesScreenState.getRoutes();
            obj = RoutesBrowserScreen.resolveTextSecondary(state2);
            matched = composer2.changed(routes) | composer2.changed(text) | composer2.changed(obj);
            Object cachedValue2 = composer2.rememberedValue();
            if (!matched && cachedValue2 != Composer.Companion.getEmpty()) {
                item2 = cachedValue2;
            } else {
                Iterable iterable = routes;
                Collection list = new ArrayList();
                for (Object item : iterable) {
                    NamedSettingOption namedSettingOption = (NamedSettingOption) item;
                    boolean matched2 = text.length() == 0 || StringsKt.contains(namedSettingOption.getDisplayName(), text, true);
                    boolean hasIsland = RoutesBrowserScreen.hasIsland(namedSettingOption, RoutesBrowserScreen.resolveTextSecondary(state2));
                    if (matched2 && hasIsland) {
                        list.add(item);
                    }
                }
                List list2 = (List) list;
                composer2.updateRememberedValue(list2);
                item2 = list2;
            }
            List list3 = (List) item2;
            obj = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ThemeColors.INSTANCE.surface(composer2, 6), null, 2);
            byte sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            if (routes.isEmpty()) {
                composer2.startReplaceGroup(1387109549);
                boolean changed = composer2.changed(routesScreenState);
                item2 = ComposeStateUtils.remember(composer2, changed, () -> (Function0) (() -> RoutesBrowserScreen.resolveTargetSecondary(routesScreenState)));
                item2 = (Function0) item2;
                changed = false;
                Object remembered = ComposeStateUtils.remember(composer2, () -> ((kotlin.jvm.functions.Function0) () -> RoutesBrowserScreen.resolveUiStatePrimary(state4)));
                RoutesBrowserScreen.renderSection((Function0) item2, (Function0) remembered, composer2, 48);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1387407056);
                Modifier modifier2 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                byte sizeDp2 = 6;
                Horizontal start = Arrangement.INSTANCE.getStart();
                Vertical top = Alignment.Companion.getTop();
                MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(start, top, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier2);
                int index = 6 | 112 & sizeDp2 >> 6;
                RowScope rowScope = RowScopeInstance.INSTANCE;
                Modifier modifier4 = ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
                byte sizeDp3 = 0;
                Alignment topStart2 = Alignment.Companion.getTopStart();
                boolean matched3 = false;
                MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(topStart2, matched3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier4);
                LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
                Modifier modifier6 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                byte sizeDp4 = 6;
                androidx.compose.foundation.layout.Arrangement.Vertical top2 = Arrangement.INSTANCE.getTop();
                androidx.compose.ui.Alignment.Horizontal start2 = Alignment.Companion.getStart();
                MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(top2, start2, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier6);
                ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
                int count = list3.size();
                String text2 = RoutesBrowserScreen.resolveTextSecondary(state2);
                boolean matched4 = false;
                boolean matched5 = false;
                Object cachedValue3 = composer2.rememberedValue();
                byte sizeDp5 = 0;
                Object item3;
                if (cachedValue3 == Composer.Companion.getEmpty()) {
                    String text3 = text2;
                    int index2 = count;
                    Function1 callback = str -> RoutesBrowserScreen.resolveUiStateAlt(state2, (java.lang.String) str);
                    count = index2;
                    text2 = text3;
                    composer2.updateRememberedValue(callback);
                    item3 = callback;
                } else {
                    item3 = cachedValue3;
                }
                item3 = (Function1) item3;
                matched4 = composer2.changed(routesScreenState);
                matched5 = false;
                cachedValue3 = composer2.rememberedValue();
                sizeDp5 = 0;
                Object item4;
                if (!matched4 && cachedValue3 != Composer.Companion.getEmpty()) {
                    item4 = cachedValue3;
                } else {
                    Function1 callback2 = (Function1) item3;
                    String text4 = text2;
                    int index3 = count;
                    Function0 action4 = () -> RoutesBrowserScreen.resolveTargetAlternate(routesScreenState);
                    count = index3;
                    text2 = text4;
                    item3 = callback2;
                    composer2.updateRememberedValue(action4);
                    item4 = action4;
                }
                item4 = (Function0) item4;
                matched4 = false;
                matched5 = false;
                cachedValue3 = composer2.rememberedValue();
                sizeDp5 = 0;
                Object item5;
                if (cachedValue3 == Composer.Companion.getEmpty()) {
                    Function0 action5 = (Function0) item4;
                    Function1 callback3 = (Function1) item3;
                    String text5 = text2;
                    int index4 = count;
                    Function0 action6 = () -> RoutesBrowserScreen.resolveUiState(state4);
                    count = index4;
                    text2 = text5;
                    item3 = callback3;
                    item4 = action5;
                    composer2.updateRememberedValue(action6);
                    item5 = action6;
                } else {
                    item5 = cachedValue3;
                }
                item5 = (Function0) item5;
                matched4 = false;
                matched5 = false;
                cachedValue3 = composer2.rememberedValue();
                sizeDp5 = 0;
                Object item6;
                if (cachedValue3 == Composer.Companion.getEmpty()) {
                    Function0 action7 = (Function0) item5;
                    Function0 action8 = (Function0) item4;
                    Function1 callback4 = (Function1) item3;
                    String text6 = text2;
                    int index5 = count;
                    Function0 action9 = RoutesBrowserScreen::resolveTargetPrimary;
                    count = index5;
                    text2 = text6;
                    item3 = callback4;
                    item4 = action8;
                    item5 = action7;
                    composer2.updateRememberedValue(action9);
                    item6 = action9;
                } else {
                    item6 = cachedValue3;
                }
                item6 = (Function0) item6;
                matched4 = false;
                matched5 = false;
                cachedValue3 = composer2.rememberedValue();
                sizeDp5 = 0;
                Object item7;
                if (cachedValue3 == Composer.Companion.getEmpty()) {
                    Function0 action10 = (Function0) item6;
                    Function0 action11 = (Function0) item5;
                    Function0 action12 = (Function0) item4;
                    Function1 callback5 = (Function1) item3;
                    String text7 = text2;
                    int index6 = count;
                    Function0 action13 = RoutesBrowserScreen::resolveTarget;
                    count = index6;
                    text2 = text7;
                    item3 = callback5;
                    item4 = action12;
                    item5 = action11;
                    item6 = action10;
                    composer2.updateRememberedValue(action13);
                    item7 = action13;
                } else {
                    item7 = cachedValue3;
                }
                RoutesBrowserScreen.renderSection(count, text2, (Function1) item3, (Function0) item4, (Function0) item5, (Function0) item6, (Function0) item7, composer2, 1794432);
                Modifier modifier8 = ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
                sizeDp5 = 0;
                Alignment topStart3 = Alignment.Companion.getTopStart();
                matched5 = false;
                MeasurePolicy measurePolicy5 = BoxKt.maybeCachedBoxMeasurePolicy(topStart3, matched5);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy5, modifier8);
                int index7 = 6 | 112 & sizeDp5 >> 6;
                BoxScope boxScope = BoxScopeInstance.INSTANCE;
                if (list3.isEmpty()) {
                    composer2.startReplaceGroup(293769492);
                    NebulaUiPrimitives.renderSectionAlt("search", "No routes match your filters", "Try another name, or pick a different type.", null, null, composer2, 438, 24);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(294166726);
                    Modifier modifier10 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                    byte sizeDp6 = 24;
                    byte sizeDp7 = 0;
                    float dpSize = ComposeUnits.dp((float) sizeDp6);
                    sizeDp6 = 16;
                    sizeDp7 = 0;
                    PaddingValues paddingValues = ComposeUiReflectBridge.PaddingKt_PaddingValues_YgX7TsA(dpSize, ComposeUnits.dp((float) sizeDp6));
                    sizeDp7 = 8;
                    boolean matched6 = false;
                    HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp7));
                    item2 = modifier10;
                    LazyListState lazyListState2 = lazyListState;
                    item3 = paddingValues;
                    boolean matched7 = false;
                    item5 = horizontalOrVertical;
                    item6 = null;
                    item7 = null;
                    boolean matched8 = false;
                    Object item8 = null;
                    Object item9 = null;
                    matched6 = composer2.changedInstance(list3) | composer2.changed(routesScreenState);
                    Object cachedValue4 = composer2.rememberedValue();
                    Object item10;
                    if (!matched6 && cachedValue4 != Composer.Companion.getEmpty()) {
                        item10 = cachedValue4;
                    } else {
                        Object item11 = null;
                        Object item12 = null;
                        boolean matched9 = false;
                        Object item13 = null;
                        Object item14 = null;
                        androidx.compose.foundation.layout.Arrangement.Vertical vertical = (androidx.compose.foundation.layout.Arrangement.Vertical) item5;
                        boolean matched10 = false;
                        Function1 callback6 = lazyListScope -> RoutesBrowserScreen.resolveItems(list3, routesScreenState, (androidx.compose.foundation.lazy.LazyListScope) lazyListScope);
                        item2 = modifier10;
                        lazyListState2 = lazyListState;
                        item3 = paddingValues;
                        matched7 = matched10;
                        item5 = vertical;
                        item6 = item14;
                        item7 = item13;
                        matched8 = matched9;
                        item8 = item12;
                        item9 = item11;
                        composer2.updateRememberedValue(callback6);
                        item10 = callback6;
                    }
                    LazyDslKt.LazyColumn((Modifier) item2, lazyListState2, (PaddingValues) item3, matched7, (androidx.compose.foundation.layout.Arrangement.Vertical) item5, (androidx.compose.ui.Alignment.Horizontal) item6, (FlingBehavior) item7, matched8, (OverscrollEffect) item8, (LazyLayoutCacheWindow) item9, (Function1) item10, composer2, 24966, 0, 1000);
                    composer2.endReplaceGroup();
                }
                ThemedScrollbars.renderVerticalLazyListScrollbar(boxScope, lazyListState, null, null, 0.0F, 0.0F, null, composer2, 14 & index7, 62);
                composer2.endNode();
                composer2.endNode();
                composer2.endNode();
                item2 = rowScope;
                boolean matched11 = routesScreenState.getSelectedRoute() != null;
                item3 = null;
                item4 = null;
                matched3 = false;
                Object cachedValue5 = composer2.rememberedValue();
                if (cachedValue5 == Composer.Companion.getEmpty()) {
                    Object item15 = null;
                    Object item16 = null;
                    boolean matched12 = matched11;
                    Function1 callback7 = number -> RoutesBrowserScreen.resolveCountPrimary(KotlinReflectBridge.unboxInt(number));
                    item2 = rowScope;
                    matched11 = matched12;
                    item3 = item16;
                    item4 = item15;
                    composer2.updateRememberedValue(callback7);
                    item5 = callback7;
                } else {
                    item5 = cachedValue5;
                }
                item4 = ComposeUiReflectBridge.EnterExitTransitionKt_slideInHorizontally$default((FiniteAnimationSpec) item4, (Function1) item5, 1, null).plus(ComposeInteraction.fadeIn(null, 0.0F, 3));
                item5 = null;
                matched3 = false;
                cachedValue5 = composer2.rememberedValue();
                if (cachedValue5 == Composer.Companion.getEmpty()) {
                    Object item17 = null;
                    EnterTransition enterTransition = (EnterTransition) item4;
                    Object item18 = item3;
                    boolean matched13 = matched11;
                    RowScope rowScope2 = (RowScope) item2;
                    Function1 callback8 = number -> RoutesBrowserScreen.resolveCount(KotlinReflectBridge.unboxInt(number));
                    item2 = rowScope2;
                    matched11 = matched13;
                    item3 = item18;
                    item4 = enterTransition;
                    item5 = item17;
                    composer2.updateRememberedValue(callback8);
                    item6 = callback8;
                } else {
                    item6 = cachedValue5;
                }
                AnimatedVisibilityKt.AnimatedVisibility((RowScope) item2, matched11, (Modifier) item3, (EnterTransition) item4, ComposeUiReflectBridge.EnterExitTransitionKt_slideOutHorizontally$default((FiniteAnimationSpec) item5, (Function1) item6, 1, null).plus(ComposeInteraction.fadeOut(null, 0.0F, 3)), null, ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(75388915, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> RoutesBrowserScreen.renderContentExtra(routesScreenState, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 1600512 | 14 & index, 18);
                composer2.endNode();
                composer2.endReplaceGroup();
            }
            if (RoutesBrowserScreen.isUiStateSecondary(state4)) {
                composer2.startReplaceGroup(1391700246);
                item2 = routesScreenState;
                Object cachedValue6 = composer2.rememberedValue();
                Object item19;
                if (cachedValue6 == Composer.Companion.getEmpty()) {
                    item19 = ((kotlin.jvm.functions.Function0) () -> RoutesBrowserScreen.resolveUiStateExtended(state4));
                    item2 = routesScreenState;
                    Function0 action14 = (Function0) item19;
                    composer2.updateRememberedValue(action14);
                    item19 = action14;
                } else {
                    item19 = cachedValue6;
                }
                item19 = (Function0) item19;
                Object remembered2 = ComposeStateUtils.remember(composer2, () -> (Function2) ((primaryMode, str) -> RoutesBrowserScreen.resolveUiStateAlt(state4, (RouteBuilderCommand.PrimaryMode) primaryMode, (java.lang.String) str)));
                RoutesBrowserScreen.renderSectionEntry((RoutesScreenState) item2, (Function0) item19, (Function2) remembered2, composer2, 432);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1392031791);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentAlt(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(NamedSettingOption namedSettingOption, boolean flag, boolean flag2, boolean flag3, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1737208309);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(namedSettingOption) : composer2.changedInstance(namedSettingOption)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(flag3) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(action) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            Object obj = composer2.rememberedValue();
            Object item3;
            if (obj == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item3 = mutableInteractionSource;
            } else {
                item3 = obj;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item3;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long val = RoutesBrowserScreen.resolveTimestampEntry(namedSettingOption);
            long val2;
            if (flag) {
                composer2.startReplaceGroup(1285109277);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.6F);
                composer2.endReplaceGroup();
                val2 = color;
            } else if (RoutesBrowserScreen.isStateHolder(state)) {
                composer2.startReplaceGroup(1285111517);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
                val2 = color2;
            } else {
                composer2.startReplaceGroup(1285113138);
                long color3 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            }
            obj = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, ComposeInteraction.tween(300, 0, null, 6), null, null, composer2, 48, 12);
            long val3;
            if (flag) {
                composer2.startReplaceGroup(1285119230);
                long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.08F);
                composer2.endReplaceGroup();
                val3 = color4;
            } else if (RoutesBrowserScreen.isStateHolder(state)) {
                composer2.startReplaceGroup(1285121310);
                long color5 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.02F);
                composer2.endReplaceGroup();
                val3 = color5;
            } else {
                composer2.startReplaceGroup(1285122774);
                composer2.endReplaceGroup();
                val3 = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val3, ComposeInteraction.tween(300, 0, null, 6), null, null, composer2, 48, 12);
            int index2;
            if (namedSettingOption instanceof RouteBase rb) {
                index2 = rb.getWaypoints().size();
            } else if (namedSettingOption instanceof MultiRoute mr) {
                int index3 = 0;
                for (Object item : mr.getRoutes()) {
                    index3 += ((RouteBase) item).getWaypoints().size();
                }
                index2 = index3;
            } else {
                throw new NoWhenBranchMatchedException();
            }
            item3 = ComposeGraphics.backgroundDefault(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), 0.5F), null, 2), RoutesBrowserScreen.resolveTimestampExtended(state2), null, 2);
            byte sizeDp = 1;
            Modifier modifier = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.border((Modifier) item3, ComposeUnits.dp((float) sizeDp), RoutesBrowserScreen.resolveTimestampInternal((androidx.compose.runtime.State) obj), NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            byte sizeDp2 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            Modifier modifier3 = IntrinsicKt.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), IntrinsicSize.Min);
            byte sizeDp3 = 6;
            Horizontal start = Arrangement.INSTANCE.getStart();
            Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(start, top, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            item3 = Modifier.Companion;
            byte sizeDp4 = 4;
            byte sizeDp5 = 0;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxHeight(ComposeLayout.width((Modifier) item3, ComposeUnits.dp((float) sizeDp4)), 0.0F, 1), val, null, 2), composer2, 0);
            item3 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            sizeDp4 = 16;
            sizeDp5 = 0;
            Modifier modifier5 = ComposeLayout.paddingAll((Modifier) item3, ComposeUnits.dp((float) sizeDp4));
            sizeDp5 = 6;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp5));
            byte sizeDp6 = 48;
            androidx.compose.ui.Alignment.Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(vertical, start2, composer2, 14 & sizeDp6 >> 3 | 112 & sizeDp6 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier5);
            Modifier modifier7 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp7 = 8;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp7));
            Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy4 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier7);
            RowScope rowScope2 = RowScopeInstance.INSTANCE;
            String str = KotlinStringUtils.substringAfterLast(namedSettingOption.getDisplayName(), "/");
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color6 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(14);
            int index4 = ComposeGraphics.textOverflowEllipsis();
            Modifier modifier9 = ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier9, color6, null, sp, null, null, null, 0L, null, null, 0L, index4, false, 1, 0, null, body_medium_style, composer2, 24576, 24960, 110568);
            if (namedSettingOption instanceof MultiRoute) {
                composer2.startReplaceGroup(1207235589);
                NebulaUiPrimitives.renderSection("Multi \u00b7 " + ((MultiRoute) namedSettingOption).getRoutes().size(), ColorKt.Color(4293673082L), null, composer2, 48, 4);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1207341299);
                composer2.endReplaceGroup();
            }
            NebulaUiPrimitives.renderSection(RoutesBrowserScreen.resolveMulti(namedSettingOption), val, null, composer2, 0, 4);
            composer2.endNode();
            Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
            byte sizeDp8 = 12;
            Horizontal horizontal2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp8));
            short mask2 = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy5 = RowKt.rowMeasurePolicy(horizontal2, centerVertically2, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            int index5 = 112 & mask2 << 3;
            int index6 = 896 & index5 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy5, Companion);
            RowScope rowScope3 = RowScopeInstance.INSTANCE;
            RoutesBrowserScreen.renderSectionExtra("milestone", index2 + " waypoints", composer2, 6);
            switch ((Object) (namedSettingOption)) {
               case zip.nebula.client.feature.routes.engine.WarpRoute _ -> {
      composer2.startReplaceGroup(190689688);
      RoutesBrowserScreen.renderSectionExtra("earth", ((WarpRoute) namedSettingOption).getWarpCommand(), composer2, 6);
      composer2.endReplaceGroup();
               }
               case zip.nebula.client.feature.routes.engine.IslandRoute _ -> {
      composer2.startReplaceGroup(190692664);
      RoutesBrowserScreen.renderSectionExtra("earth", ((IslandRoute) namedSettingOption).getIsland().name(), composer2, 6);
      composer2.endReplaceGroup();
               }
               case zip.nebula.client.feature.routes.engine.MiningRoute _ -> {
      composer2.startReplaceGroup(1616603374);
      String warpCommand = ((MiningRoute) namedSettingOption).getWarpCommand();
      if (warpCommand == null) {
                        composer2.startReplaceGroup(1616645936);
                        composer2.endReplaceGroup();
                        item3 = null;
                    } else {
                        composer2.startReplaceGroup(1616645937);
                        RoutesBrowserScreen.renderSectionExtra("earth", warpCommand, composer2, 6);
                        composer2.endReplaceGroup();
                    }
      Iterable values = ((MiningRoute) namedSettingOption).getWaypointAnchors().values();
      String text = "cube";
      int index7 = 0;
      for (Object item2 : values) {
                        List list = (List) item2;
                        int count2 = list.size();
                        index7 += count2;
                    }
      RoutesBrowserScreen.renderSectionExtra(text, index7 + " anchors", composer2, 6);
      composer2.endReplaceGroup();
               }
               case zip.nebula.client.feature.routes.engine.ForagingRoute _ -> {
      composer2.startReplaceGroup(1616883521);
      String warpCommand2 = ((ForagingRoute) namedSettingOption).getWarpCommand();
      if (warpCommand2 == null) {
                        composer2.startReplaceGroup(1616926672);
                        composer2.endReplaceGroup();
                        item3 = null;
                    } else {
                        composer2.startReplaceGroup(1616926673);
                        RoutesBrowserScreen.renderSectionExtra("earth", warpCommand2, composer2, 6);
                        composer2.endReplaceGroup();
                    }
      RoutesBrowserScreen.renderSectionExtra("tree", ((ForagingRoute) namedSettingOption).getTreeCenters().size() + " tree centers", composer2, 6);
      composer2.endReplaceGroup();
               }
               case null, default -> {
      composer2.startReplaceGroup(1617126778);
      composer2.endReplaceGroup();
               }
            }
            composer2.endNode();
            if (!flag2 && !flag3) {
                composer2.startReplaceGroup(-544245673);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-544795923);
                Vertical centerVertically3 = Alignment.Companion.getCenterVertically();
                byte sizeDp9 = 12;
                Horizontal horizontal3 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp9));
                mask2 = 432;
                Modifier Companion2 = Modifier.Companion;
                MeasurePolicy measurePolicy6 = RowKt.rowMeasurePolicy(horizontal3, centerVertically3, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
                index5 = 112 & mask2 << 3;
                index6 = 896 & index5 << 6;
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy6, Companion2);
                rowScope3 = RowScopeInstance.INSTANCE;
                if (flag2) {
                    composer2.startReplaceGroup(-448767640);
                    RoutesBrowserScreen.renderSection("Rendering", ThemeColors.INSTANCE.primary(composer2, 6), false, composer2, 390);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-448629256);
                    composer2.endReplaceGroup();
                }
                if (flag3) {
                    composer2.startReplaceGroup(-448583624);
                    RoutesBrowserScreen.renderSection("Running", RoutesBrowserScreen.TIMESTAMP, true, composer2, 438);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-448460616);
                    composer2.endReplaceGroup();
                }
                composer2.endNode();
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentAlt(namedSettingOption, flag, flag2, flag3, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionItem(NamedSettingOption namedSettingOption, RoutesScreenState routesScreenState, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1194653907);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(namedSettingOption) : composer2.changedInstance(namedSettingOption)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(routesScreenState) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Object obj = composer2.rememberedValue();
            boolean matched = false;
            Object item2;
            if (obj == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state);
                item2 = state;
            } else {
                item2 = obj;
            }
            MutableState state2 = (MutableState) item2;
            item2 = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(false));
            MutableState state4 = (MutableState) item2;
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
            Modifier modifier = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxHeight(ComposeLayout.width(Modifier.Companion, RoutesBrowserScreen.FACTOR), 0.0F, 1), ThemeColors.INSTANCE.background(composer2, 6), null, 2);
            byte sizeDp = 0;
            obj = Alignment.Companion.getTopStart();
            matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy((Alignment) obj, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            Modifier modifier3 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 6;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            RoutesBrowserScreen.renderSectionAlt(KotlinStringUtils.substringAfterLast(namedSettingOption.getDisplayName(), "/"), RoutesBrowserScreen.resolveMulti(namedSettingOption), RoutesBrowserScreen.resolveTimestampEntry(namedSettingOption), action, composer2, 7168 & index << 3);
            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
            item2 = namedSettingOption;
            Object routesScreenState2 = routesScreenState;
            boolean matched2 = false;
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp3 = 0;
            Object item3;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Function0 action2 = () -> RoutesBrowserScreen.resolveUiStateDirect(state2);
                item2 = namedSettingOption;
                routesScreenState2 = routesScreenState;
                composer2.updateRememberedValue(action2);
                item3 = action2;
            } else {
                item3 = cachedValue;
            }
            item3 = (Function0) item3;
            matched2 = false;
            cachedValue = composer2.rememberedValue();
            sizeDp3 = 0;
            Object item4;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Function0 action3 = (Function0) item3;
                RoutesScreenState routesScreenState3 = ((RoutesScreenState) routesScreenState2);
                NamedSettingOption namedSettingOption2 = (NamedSettingOption) item2;
                Function0 action4 = () -> RoutesBrowserScreen.resolveUiStateSecondary(state4);
                item2 = namedSettingOption2;
                routesScreenState2 = routesScreenState3;
                item3 = action3;
                composer2.updateRememberedValue(action4);
                item4 = action4;
            } else {
                item4 = cachedValue;
            }
            RoutesBrowserScreen.renderSectionExtra((NamedSettingOption) item2, ((RoutesScreenState) routesScreenState2), (Function0) item3, (Function0) item4, composer2, 3456 | 14 & index | 112 & index);
            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
            Modifier modifier5 = ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
            sizeDp3 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched2 = false;
            MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier5);
            int index2 = 6 | 112 & sizeDp3 >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            item2 = ComposeLayout.verticalScroll(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), scrollState, false, null, false, 14);
            byte sizeDp4 = 20;
            byte sizeDp5 = 0;
            Modifier modifier7 = ComposeLayout.paddingAll((Modifier) item2, ComposeUnits.dp((float) sizeDp4));
            sizeDp5 = 20;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp5));
            byte sizeDp6 = 48;
            androidx.compose.ui.Alignment.Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(vertical, start2, composer2, 14 & sizeDp6 >> 3 | 112 & sizeDp6 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier7);
            switch ((Object) (namedSettingOption)) {
               case zip.nebula.client.feature.routes.engine.WarpRoute _ -> {
      composer2.startReplaceGroup(2040261584);
      List listBuilder = CollectionsKt.createListBuilder();
      listBuilder.add(TuplesKt.to("Warp Command", ((WarpRoute) namedSettingOption).getWarpCommand()));
      item2 = ((WarpRoute) namedSettingOption).getIsland();
      if (item2 != null) {
                        SkyBlockProfileTracker.Stage stage = (SkyBlockProfileTracker.Stage) item2;
                        listBuilder.add(TuplesKt.to("Island", stage.name()));
                    } else {
                        item2 = null;
                    }
      RoutesBrowserScreen.renderSection(CollectionsKt.build(listBuilder), composer2, 0);
      composer2.endReplaceGroup();
               }
               case zip.nebula.client.feature.routes.engine.IslandRoute _ -> {
      composer2.startReplaceGroup(2040637366);
      RoutesBrowserScreen.renderSection(CollectionsKt.listOf(TuplesKt.to("Island", ((IslandRoute) namedSettingOption).getIsland().name())), composer2, 0);
      composer2.endReplaceGroup();
               }
               case zip.nebula.client.feature.routes.engine.MiningRoute _ -> {
      composer2.startReplaceGroup(2040798225);
      List listBuilder2 = CollectionsKt.createListBuilder();
      item2 = ((MiningRoute) namedSettingOption).getWarpCommand();
      if (item2 != null) {
                        String str = (String) item2;
                        Boolean.valueOf(listBuilder2.add(TuplesKt.to("Warp Command", str)));
                    } else {
                        item2 = null;
                    }
      Iterable values = ((MiningRoute) namedSettingOption).getWaypointAnchors().values();
      String text = "Anchor Blocks";
      int index3 = 0;
      for (Object item : values) {
                        List list = (List) item;
                        int count = list.size();
                        index3 += count;
                    }
      listBuilder2.add(TuplesKt.to(text, String.valueOf(index3)));
      RoutesBrowserScreen.renderSection(CollectionsKt.build(listBuilder2), composer2, 0);
      composer2.endReplaceGroup();
               }
               case zip.nebula.client.feature.routes.engine.ForagingRoute _ -> {
      composer2.startReplaceGroup(2041149610);
      List listBuilder3 = CollectionsKt.createListBuilder();
      item2 = ((ForagingRoute) namedSettingOption).getWarpCommand();
      if (item2 != null) {
                        String text2 = (String) item2;
                        Boolean.valueOf(listBuilder3.add(TuplesKt.to("Warp Command", text2)));
                    } else {
                        item2 = null;
                    }
      listBuilder3.add(TuplesKt.to("Tree Centers", String.valueOf(((ForagingRoute) namedSettingOption).getTreeCenters().size())));
      RoutesBrowserScreen.renderSection(CollectionsKt.build(listBuilder3), composer2, 0);
      composer2.endReplaceGroup();
               }
               case zip.nebula.client.feature.routes.engine.MultiRoute _ -> {
      composer2.startReplaceGroup(2041474645);
      RoutesBrowserScreen.renderSectionData((MultiRoute) namedSettingOption, routesScreenState.getRunningRoute(), routesScreenState.getActiveNodeIndex(), composer2, MultiRoute.COMPOSE_STABILITY | 14 & index | RouteBase.count << 3);
      composer2.endReplaceGroup();
               }
               case null, default -> {
      composer2.startReplaceGroup(2041801509);
      composer2.endReplaceGroup();
               }
            }
            if (!(namedSettingOption instanceof RouteBase)) {
                composer2.startReplaceGroup(2042259751);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(2041940699);
                RoutesBrowserScreen.renderSectionState(((RouteBase) namedSettingOption).getWaypoints(), routesScreenState.isExecuting() && Objects.equals(routesScreenState.getRunningRoute(), namedSettingOption), routesScreenState.getActiveNodeIndex(), composer2, 0);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, 0.0F, composer2, 14 & index2, 30);
            composer2.endNode();
            composer2.endNode();
            if (RoutesBrowserScreen.isUiStatePrimary(state2)) {
                composer2.startReplaceGroup(822205196);
                item2 = namedSettingOption;
                Object cachedValue2 = composer2.rememberedValue();
                if (cachedValue2 == Composer.Companion.getEmpty()) {
                    Function0 action5 = () -> RoutesBrowserScreen.resolveUiStateFallback(state2);
                    item2 = namedSettingOption;
                    Object action6 = action5;
                    composer2.updateRememberedValue(action6);
                    routesScreenState2 = ((action6));
                } else {
                    routesScreenState2 = cachedValue2;
                }
                Object action7 = (routesScreenState2);
                boolean matched3 = (index & 112) == 32 | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(namedSettingOption));
                item3 = ComposeStateUtils.remember(composer2, matched3, () -> (Function1) (routeExecutorSettings -> RoutesBrowserScreen.resolveTarget(routesScreenState, namedSettingOption, state2, (RouteExecutor.RouteExecutorSettings) routeExecutorSettings)));
                RoutesBrowserScreen.renderSectionHelper((NamedSettingOption) item2, ((Function0) action7), (Function1) item3, composer2, 48 | 14 & index);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(822490613);
                composer2.endReplaceGroup();
            }
            if (RoutesBrowserScreen.isUiStateFallback(state4)) {
                composer2.startReplaceGroup(822532215);
                item2 = KotlinStringUtils.substringAfterLast(namedSettingOption.getDisplayName(), "/");
                Object cachedValue3 = composer2.rememberedValue();
                if (cachedValue3 == Composer.Companion.getEmpty()) {
                    String text3 = (String) item2;
                    Function0 action9 = () -> RoutesBrowserScreen.resolveUiStateAlternate(state4);
                    item2 = text3;
                    Object action10 = action9;
                    composer2.updateRememberedValue(action10);
                    routesScreenState2 = ((action10));
                } else {
                    routesScreenState2 = cachedValue3;
                }
                Object action11 = (routesScreenState2);
                boolean matched4 = (index & 112) == 32 | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(namedSettingOption));
                item3 = ComposeStateUtils.remember(composer2, matched4, () -> (Function0) (() -> RoutesBrowserScreen.resolveTarget(routesScreenState, namedSettingOption, state4)));
                RoutesBrowserScreen.renderSectionVariant((String) item2, ((Function0) action11), (Function0) item3, composer2, 48);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(822837813);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentImpl(namedSettingOption, routesScreenState, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionExtra(RouteBase routeBase, boolean flag, int idx, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(-759918541);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? composer2.changed(routeBase) : composer2.changedInstance(routeBase)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(idx) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state);
                item = state;
            } else {
                item = obj;
            }
            MutableState state2 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state3 = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long val;
            if (flag) {
                composer2.startReplaceGroup(-137264986);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.06F);
                composer2.endReplaceGroup();
                val = color;
            } else if (RoutesBrowserScreen.isStateHolderAlternate(state3)) {
                composer2.startReplaceGroup(-137262906);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.04F);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(-137261442);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state4 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            obj = AnimateAsStateKt.animateFloatAsState(RoutesBrowserScreen.isUiStateInternal(state2) ? 90.0F : 0.0F, null, 0.0F, null, null, composer2, 0, 30);
            Modifier modifier = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), RoutesBrowserScreen.resolveTimestamp(state4), null, 2);
            byte sizeDp = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            int index2 = 6 | 112 & sizeDp >> 6;
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Object mutableInteractionSource3 = mutableInteractionSource2;
            Object item2 = null;
            boolean matched = false;
            Object item3 = null;
            Object item4 = null;
            byte sizeDp2 = 0;
            Object cachedValue = composer2.rememberedValue();
            Object item5;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Object item6 = null;
                Object item7 = null;
                boolean matched2 = false;
                Object item8 = null;
                Modifier modifier3 = (Modifier) item;
                Function0 action = () -> RoutesBrowserScreen.resolveUiStateCached(state2);
                item = modifier3;
                mutableInteractionSource3 = mutableInteractionSource2;
                item2 = item8;
                matched = matched2;
                item3 = item7;
                item4 = item6;
                composer2.updateRememberedValue(action);
                item5 = action;
            } else {
                item5 = cachedValue;
            }
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable((Modifier) item, ((MutableInteractionSource) mutableInteractionSource3), (Indication) item2, matched, (String) item3, (Role) item4, (Function0) item5, 28), PointerIcon.Companion.getHand(), false, 2);
            byte sizeDp3 = 16;
            float dpSize = ComposeUnits.dp((float) sizeDp3);
            sizeDp3 = 12;
            Modifier modifier4 = ComposeLayout.paddingHV((Modifier) item, dpSize, ComposeUnits.dp((float) sizeDp3));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            sizeDp2 = 8;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            cachedValue = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy((Horizontal) cachedValue, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            item = Modifier.Companion;
            byte sizeDp4 = 8;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp4)), RoundedCornerShapeKt.getCircleShape()), RoutesBrowserScreen.resolveTimestampEntry(routeBase), null, 2), composer2, 0);
            String str = KotlinStringUtils.substringAfterLast(routeBase.getDisplayName(), "/");
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color3 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(13);
            Modifier modifier6 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            int index3 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier6, color3, null, sp, null, null, null, 0L, null, null, 0L, index3, false, 1, 0, null, body_medium_style, composer2, 24576, 24960, 110568);
            String text = routeBase.getWaypoints().size() + " wp";
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            color3 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            sp = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color3, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24576, 0, 131050);
            if (flag) {
                composer2.startReplaceGroup(-810887007);
                RoutesBrowserScreen.renderSection("Running", RoutesBrowserScreen.TIMESTAMP, true, composer2, 438);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-810787063);
                composer2.endReplaceGroup();
            }
            Painter painter = ComposeImageResources.rememberIconPainter("chevron-right", composer2, 6);
            long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F);
            item = Modifier.Companion;
            byte sizeDp5 = 12;
            boolean matched3 = false;
            item = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp5));
            matched3 = composer2.changed(obj);
            Object cachedValue2 = composer2.rememberedValue();
            if (!matched3 && cachedValue2 != Composer.Companion.getEmpty()) {
                mutableInteractionSource3 = cachedValue2;
            } else {
                Modifier modifier7 = (Modifier) item;
                final androidx.compose.runtime.State captured2 = (androidx.compose.runtime.State) obj;
                Function1 callback = graphicsLayerScope -> RoutesBrowserScreen.resolveStateHolder(captured2, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope);
                item = modifier7;
                Object callback2 = callback;
                composer2.updateRememberedValue(callback2);
                mutableInteractionSource3 = ((callback2));
            }
            Modifier modifier8 = GraphicsLayerModifierKt.graphicsLayer((Modifier) item, (Function1) mutableInteractionSource3);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier8, color4, composer2, 48 | Painter.$stable, 0);
            composer2.endNode();
            AnimatedVisibilityKt.AnimatedVisibility(columnScope, RoutesBrowserScreen.isUiStateInternal(state2), null, ComposeUiReflectBridge.EnterExitTransitionKt_expandVertically$default(null, null, false, null, 15, null).plus(ComposeInteraction.fadeIn(null, 0.0F, 3)), ComposeUiReflectBridge.EnterExitTransitionKt_shrinkVertically$default(null, null, false, null, 15, null).plus(ComposeInteraction.fadeOut(null, 0.0F, 3)), null, ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(948795173, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> RoutesBrowserScreen.renderContentAlt(routeBase, flag, idx, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 1600512 | 14 & index2, 18);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentExtraA(routeBase, flag, idx, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionExtra(NamedSettingOption namedSettingOption, RoutesScreenState routesScreenState, Function0 action, Function0 action2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1257491114);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(namedSettingOption) : composer2.changedInstance(namedSettingOption)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(routesScreenState) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action2) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            boolean flag = routesScreenState.isExecuting() && (namedSettingOption instanceof RouteBase && Objects.equals(routesScreenState.getRunningRoute(), namedSettingOption) || namedSettingOption instanceof MultiRoute && CollectionsKt.contains(((MultiRoute) namedSettingOption).getRoutes(), routesScreenState.getRunningRoute()));
            boolean matched = namedSettingOption instanceof RouteBase && Objects.equals(routesScreenState.getPreviewRoute(), namedSettingOption);
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 20;
            byte sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 12;
            sizeDp2 = 0;
            Modifier modifier2 = ComposeLayout.paddingHV(modifier, dpSize, ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 8;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            byte sizeDp3 = 54;
            Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, top, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            if (flag) {
                composer2.startReplaceGroup(856664091);
                ButtonStyleVariant Danger = ButtonStyleVariant.Danger;
                String str = "Stop";
                boolean matched2 = (index & 112) == 32;
                Object obj = composer2.rememberedValue();
                Object item;
                if (!matched2 && obj != Composer.Companion.getEmpty()) {
                    item = obj;
                } else {
                    String text = "Stop";
                    Function0 action3 = () -> RoutesBrowserScreen.resolveTarget(routesScreenState);
                    str = text;
                    Function0 action4 = action3;
                    composer2.updateRememberedValue(action4);
                    item = action4;
                }
                NebulaUiPrimitives.renderSection(str, (Function0) item, null, "power", Danger, false, composer2, 27654, 36);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(856801731);
                ButtonStyleVariant Primary = ButtonStyleVariant.Primary;
                NebulaUiPrimitives.renderSection("Test", action, null, "power", Primary, false, composer2, 27654 | 112 & index >> 3, 36);
                composer2.endReplaceGroup();
            }
            if (namedSettingOption instanceof RouteBase) {
                composer2.startReplaceGroup(857004161);
                String text2 = matched ? "Hide" : "Render";
                boolean matched3 = (index & 112) == 32 | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(namedSettingOption));
                Object cachedValue = composer2.rememberedValue();
                Object item2;
                if (!matched3 && cachedValue != Composer.Companion.getEmpty()) {
                    item2 = cachedValue;
                } else {
                    String text3 = text2;
                    Function0 action5 = () -> RoutesBrowserScreen.resolveTargetPrimary(routesScreenState, namedSettingOption);
                    text2 = text3;
                    Function0 action6 = action5;
                    composer2.updateRememberedValue(action6);
                    item2 = action6;
                }
                NebulaUiPrimitives.renderSection(text2, (Function0) item2, null, "square-dashed-top-solid", null, false, composer2, 3072, 52);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(857205320);
                composer2.endReplaceGroup();
            }
            if (!(namedSettingOption instanceof RouteBase)) {
                composer2.startReplaceGroup(857447368);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(857277271);
                String text4 = "Edit";
                boolean matched4 = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(namedSettingOption);
                Object cachedValue2 = composer2.rememberedValue();
                Object item3;
                if (!matched4 && cachedValue2 != Composer.Companion.getEmpty()) {
                    item3 = cachedValue2;
                } else {
                    String text5 = "Edit";
                    Function0 action7 = () -> RoutesBrowserScreen.resolveTargetPrimaryAlt(namedSettingOption);
                    text4 = text5;
                    Function0 action8 = action7;
                    composer2.updateRememberedValue(action8);
                    item3 = action8;
                }
                NebulaUiPrimitives.renderSection(text4, (Function0) item3, null, "grid-edit", null, false, composer2, 3078, 52);
                composer2.endReplaceGroup();
            }
            String text6 = "Clone";
            boolean matched5 = (index & 112) == 32 | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(namedSettingOption));
            Object cachedValue3 = composer2.rememberedValue();
            Object item4;
            if (!matched5 && cachedValue3 != Composer.Companion.getEmpty()) {
                item4 = cachedValue3;
            } else {
                String text7 = "Clone";
                Function0 action9 = () -> RoutesBrowserScreen.resolveTarget(routesScreenState, namedSettingOption);
                text6 = text7;
                Function0 action10 = action9;
                composer2.updateRememberedValue(action10);
                item4 = action10;
            }
            NebulaUiPrimitives.renderSection(text6, (Function0) item4, null, "copy", null, false, composer2, 3078, 52);
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 0);
            NebulaUiPrimitives.renderSectionAlt("delete", "Delete route", action2, null, false, true, false, 0.0F, 0.0F, composer2, 196662 | 896 & index >> 3, 472);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContent(namedSettingOption, routesScreenState, action, action2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit renderLoop(boolean flag, MutableState state, MutableState state2, MutableState state3, MutableState state4, MutableState state5, MutableState state6, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String str = "Loop";
            boolean isUiState = RoutesBrowserScreen.isUiState(state);
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                boolean matched = isUiState;
                String text = "Loop";
                Function1 callback = boolVal -> RoutesBrowserScreen.resolveUiStatePrimary(state, ((java.lang.Boolean) boolVal).booleanValue());
                str = text;
                isUiState = matched;
                composer.updateRememberedValue(callback);
                item = callback;
            } else {
                item = obj;
            }
            RoutesBrowserScreen.renderSectionImpl(str, isUiState, (Function1) item, composer, 390);
            byte sizeDp = 16;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 16;
            NebulaUiPrimitives.renderSectionAlt(dpSize, ComposeUnits.dp((float) sizeDp), composer, 54, 0);
            str = "One Waypoint";
            isUiState = RoutesBrowserScreen.isUiStateResolved(state2);
            obj = composer.rememberedValue();
            if (obj == Composer.Companion.getEmpty()) {
                boolean matched2 = isUiState;
                String text2 = "One Waypoint";
                Function1 callback2 = boolVal -> RoutesBrowserScreen.resolveUiStateExtended(state2, ((java.lang.Boolean) boolVal).booleanValue());
                str = text2;
                isUiState = matched2;
                composer.updateRememberedValue(callback2);
                item = callback2;
            } else {
                item = obj;
            }
            RoutesBrowserScreen.renderSectionImpl(str, isUiState, (Function1) item, composer, 390);
            sizeDp = 16;
            float dpSize2 = ComposeUnits.dp((float) sizeDp);
            sizeDp = 16;
            NebulaUiPrimitives.renderSectionAlt(dpSize2, ComposeUnits.dp((float) sizeDp), composer, 54, 0);
            str = "Detect Index";
            isUiState = RoutesBrowserScreen.isUiStateExtended(state3);
            obj = composer.rememberedValue();
            if (obj == Composer.Companion.getEmpty()) {
                boolean matched3 = isUiState;
                String text3 = "Detect Index";
                Function1 callback3 = boolVal -> RoutesBrowserScreen.resolveUiStateFallback(state3, ((java.lang.Boolean) boolVal).booleanValue());
                str = text3;
                isUiState = matched3;
                composer.updateRememberedValue(callback3);
                item = callback3;
            } else {
                item = obj;
            }
            RoutesBrowserScreen.renderSectionImpl(str, isUiState, (Function1) item, composer, 390);
            sizeDp = 16;
            float dpSize3 = ComposeUnits.dp((float) sizeDp);
            sizeDp = 16;
            NebulaUiPrimitives.renderSectionAlt(dpSize3, ComposeUnits.dp((float) sizeDp), composer, 54, 0);
            str = "Try Any Visible";
            isUiState = RoutesBrowserScreen.isUiStateDirect(state4);
            obj = composer.rememberedValue();
            if (obj == Composer.Companion.getEmpty()) {
                boolean matched4 = isUiState;
                String text4 = "Try Any Visible";
                Function1 callback4 = boolVal -> RoutesBrowserScreen.resolveUiStateSecondary(state4, ((java.lang.Boolean) boolVal).booleanValue());
                str = text4;
                isUiState = matched4;
                composer.updateRememberedValue(callback4);
                item = callback4;
            } else {
                item = obj;
            }
            RoutesBrowserScreen.renderSectionImpl(str, isUiState, (Function1) item, composer, 390);
            sizeDp = 16;
            float dpSize4 = ComposeUnits.dp((float) sizeDp);
            sizeDp = 16;
            NebulaUiPrimitives.renderSectionAlt(dpSize4, ComposeUnits.dp((float) sizeDp), composer, 54, 0);
            str = "Try To Last Point";
            isUiState = RoutesBrowserScreen.isUiStateAlternate(state5);
            obj = composer.rememberedValue();
            if (obj == Composer.Companion.getEmpty()) {
                boolean matched5 = isUiState;
                String text5 = "Try To Last Point";
                Function1 callback5 = boolVal -> RoutesBrowserScreen.resolveUiState(state5, ((java.lang.Boolean) boolVal).booleanValue());
                str = text5;
                isUiState = matched5;
                composer.updateRememberedValue(callback5);
                item = callback5;
            } else {
                item = obj;
            }
            RoutesBrowserScreen.renderSectionImpl(str, isUiState, (Function1) item, composer, 390);
            if (flag) {
                composer.startReplaceGroup(-1928618634);
                sizeDp = 16;
                float dpSize5 = ComposeUnits.dp((float) sizeDp);
                sizeDp = 16;
                NebulaUiPrimitives.renderSectionAlt(dpSize5, ComposeUnits.dp((float) sizeDp), composer, 54, 0);
                str = "Should Warp";
                isUiState = RoutesBrowserScreen.isUiStateCached(state6);
                obj = composer.rememberedValue();
                if (obj == Composer.Companion.getEmpty()) {
                    boolean matched6 = isUiState;
                    String text6 = "Should Warp";
                    Function1 callback6 = boolVal -> RoutesBrowserScreen.resolveUiStateAlternate(state6, ((java.lang.Boolean) boolVal).booleanValue());
                    str = text6;
                    isUiState = matched6;
                    composer.updateRememberedValue(callback6);
                    item = callback6;
                } else {
                    item = obj;
                }
                RoutesBrowserScreen.renderSectionImpl(str, isUiState, (Function1) item, composer, 390);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1928470640);
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderSectionHelper(NamedSettingOption namedSettingOption, Function0 action, Function1 callback, Composer composer2, int idx) {
        MutableState state = null;
        boolean flag = false;
        composer2 = composer2.startRestartGroup(96486244);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(namedSettingOption) : composer2.changedInstance(namedSettingOption)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableState state2 = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state2);
                item = state2;
            } else {
                item = obj;
            }
            MutableState state3 = (MutableState) item;
            Object cachedValue = composer2.rememberedValue();
            boolean matched = false;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableState state4 = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state4);
                item = state4;
            } else {
                item = cachedValue;
            }
            MutableState state5 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(true));
            MutableState state7 = (MutableState) item;
            matched = false;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(false));
            MutableState state9 = (MutableState) item;
            matched = false;
            Object cachedValue2 = composer2.rememberedValue();
            short mask = 0;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                MutableState state10 = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state10);
                item = state10;
            } else {
                item = cachedValue2;
            }
            obj = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(false));
            label144: {
                state = (MutableState) item;
                label95: if (!(namedSettingOption instanceof WarpRoute) && !(namedSettingOption instanceof IslandRoute)) {
                    if (namedSettingOption instanceof MultiRoute) {
                        Iterable routes = ((MultiRoute) namedSettingOption).getRoutes();
                        boolean matched2;
                        if (routes instanceof Collection && ((Collection) routes).isEmpty()) {
                            matched2 = false;
                        } else {
                            Iterator it = routes.iterator();
                            matched2 = false;
                            while (it.hasNext()) {
                                Object item2 = it.next();
                                RouteBase routeBase = (RouteBase) item2;
                                if (routeBase instanceof WarpRoute || routeBase instanceof IslandRoute) {
                                    matched2 = true;
                                    break;
                                }
                            }
                        }
                        if (matched2) {
                            break label95;
                        }
                    }
                    flag = false;
                    break label144;
                }
                flag = true;
            }
            matched = flag;
            String str = KotlinStringUtils.substringAfterLast(namedSettingOption.getDisplayName(), "/");
            mask = 400;
            float dpSize = ComposeUnits.dp((float) mask);
            final androidx.compose.runtime.MutableState captured4 = (MutableState) obj;
            final androidx.compose.runtime.MutableState captured5 = state;
            final boolean captured6 = matched;
            final androidx.compose.runtime.MutableState captured7 = (MutableState) obj;
            final androidx.compose.runtime.MutableState captured8 = state;
            NebulaUiPrimitives.renderSection("Test Route", action, null, str, dpSize, false, ComposableLambdaKt.rememberComposableLambda(-242166782, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> RoutesBrowserScreen.renderContent(action, callback, state3, state5, state7, state9, captured4, captured5, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), ComposableLambdaKt.rememberComposableLambda(1347645241, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> RoutesBrowserScreen.renderContentAlt(captured6, state3, state5, state7, state9, captured7, captured8, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 14180358 | 112 & index, 36);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentValue(namedSettingOption, action, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionAlt(RouteWaypoint routeWaypoint, boolean flag, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-2045442597);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(routeWaypoint) : composer2.changedInstance(routeWaypoint)) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                flag = false;
            }
            if (routeWaypoint instanceof zip.nebula.client.feature.routes.waypoint.WalkWaypoint || routeWaypoint instanceof zip.nebula.client.feature.routes.waypoint.AotvWaypoint || routeWaypoint instanceof zip.nebula.client.feature.routes.waypoint.EtherwarpWaypoint) {
      composer2.startReplaceGroup(1215773586);
      Boolean sneak = routeWaypoint.getSneak();
      if (sneak == null) {
                        composer2.startReplaceGroup(1215782854);
                        composer2.endReplaceGroup();
                    } else {
                        composer2.startReplaceGroup(1215782855);
                        boolean matched = sneak;
                        RoutesBrowserScreen.renderSectionAlt("sneak", matched, composer2, 6);
                        composer2.endReplaceGroup();
                    }
      sneak = routeWaypoint.getAllowMovement();
      if (sneak == null) {
                        composer2.startReplaceGroup(1215851271);
                        composer2.endReplaceGroup();
                    } else {
                        composer2.startReplaceGroup(1215851272);
                        boolean matched2 = sneak;
                        RoutesBrowserScreen.renderSectionAlt("move", matched2, composer2, 6);
                        composer2.endReplaceGroup();
                    }
      Double value = routeWaypoint instanceof WalkWaypoint ? (routeWaypoint instanceof WalkWaypoint ? (WalkWaypoint) routeWaypoint : null).getReachDistance() : (routeWaypoint instanceof AotvWaypoint ? (routeWaypoint instanceof AotvWaypoint ? (AotvWaypoint) routeWaypoint : null).getReachDistance() : null);
      if (value != null && !Intrinsics.areEqual(value, 0.5)) {
                        composer2.startReplaceGroup(1216097784);
                        RoutesBrowserScreen.renderSectionSecondary("reach:" + value, ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.7F), composer2, 0, 0);
                        composer2.endReplaceGroup();
                    } else {
                        composer2.startReplaceGroup(1216204455);
                        composer2.endReplaceGroup();
                    }
      Boolean boolVal;
      label143: {
                        if (routeWaypoint instanceof WalkWaypoint) {
                            boolVal = (routeWaypoint instanceof WalkWaypoint ? (WalkWaypoint) routeWaypoint : null).isJumpAtEnd();
                            if (boolVal != null) {
                                break label143;
                            }
                        }
                        boolVal = routeWaypoint instanceof AotvWaypoint ? (routeWaypoint instanceof AotvWaypoint ? (AotvWaypoint) routeWaypoint : null).isJumpAtEnd() : null;
                        if (boolVal == null) {
                            boolVal = routeWaypoint instanceof EtherwarpWaypoint ? (routeWaypoint instanceof EtherwarpWaypoint ? (EtherwarpWaypoint) routeWaypoint : null).isJumpAtEnd() : null;
                        }
                    }
      Boolean boolVal2 = boolVal;
      if (boolVal2 == null) {
                        composer2.startReplaceGroup(1216399847);
                        composer2.endReplaceGroup();
                        boolVal = null;
                    } else {
                        composer2.startReplaceGroup(1216399848);
                        boolean matched3 = boolVal2;
                        RoutesBrowserScreen.renderSectionAlt("jump", matched3, composer2, 6);
                        composer2.endReplaceGroup();
                    }
      composer2.endReplaceGroup();
            } else if (routeWaypoint instanceof zip.nebula.client.feature.routes.waypoint.WaitTimeWaypoint) {
      composer2.startReplaceGroup(1424714367);
      RoutesBrowserScreen.renderSectionSecondary(KotlinStdlib.durationToString(((WaitTimeWaypoint) routeWaypoint).getDelay()), 0L, composer2, 0, 2);
      composer2.endReplaceGroup();
            } else if (routeWaypoint instanceof zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint) {
      composer2.startReplaceGroup(1424716788);
      String str = KotlinStdlib.durationToString(((WaitForPositionWaypoint) routeWaypoint).getTimeout());
      double distance = ((WaitForPositionWaypoint) routeWaypoint).getDistance();
      RoutesBrowserScreen.renderSectionSecondary("d:" + distance + " t:" + str, 0L, composer2, 0, 2);
      composer2.endReplaceGroup();
            } else if (routeWaypoint instanceof zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint) {
      composer2.startReplaceGroup(1424719767);
      RoutesBrowserScreen.renderSectionSecondary(flag && KotlinStdlib.durationCompare(((ItemPlaceWaypoint) routeWaypoint).getCooldown(), KotlinStdlib.durationZero()) > 0 ? ((ItemPlaceWaypoint) routeWaypoint).getItemId() + " (" + KotlinStdlib.durationToString(((ItemPlaceWaypoint) routeWaypoint).getCooldown()) + ")" : ((ItemPlaceWaypoint) routeWaypoint).getItemId(), 0L, composer2, 0, 2);
      composer2.endReplaceGroup();
            } else {
      composer2.startReplaceGroup(1424689579);
      composer2.endReplaceGroup();
      throw new NoWhenBranchMatchedException();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final boolean captured1 = flag;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentItem(routeWaypoint, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionImpl(String str, boolean flag, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1230261875);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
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
            if (RoutesBrowserScreen.isStateHolderPrimary(state)) {
                composer2.startReplaceGroup(1165665606);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.04F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(1165666590);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 44;
            matched = false;
            item = ComposeGraphics.backgroundDefault(ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp)), RoutesBrowserScreen.resolveTimestampAlternate(state2), null, 2);
            MutableInteractionSource mutableInteractionSource3 = mutableInteractionSource2;
            Object item2 = null;
            boolean matched2 = false;
            Object item3 = null;
            Object item4 = null;
            matched = (index & 896) == 256 | (index & 112) == 32;
            Object cachedValue = composer2.rememberedValue();
            Object item5;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item5 = cachedValue;
            } else {
                Object item6 = null;
                Object item7 = null;
                boolean matched3 = false;
                Object item8 = null;
                Modifier modifier = (Modifier) item;
                Function0 action = () -> RoutesBrowserScreen.resolveTransformCallback(callback, flag);
                item = modifier;
                mutableInteractionSource3 = mutableInteractionSource2;
                item2 = item8;
                matched2 = matched3;
                item3 = item7;
                item4 = item6;
                composer2.updateRememberedValue(action);
                item5 = action;
            }
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable((Modifier) item, mutableInteractionSource3, (Indication) item2, matched2, (String) item3, (Role) item4, (Function0) item5, 28), PointerIcon.Companion.getHand(), false, 2);
            byte sizeDp2 = 16;
            matched = false;
            Modifier modifier2 = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp2), 0.0F, 2);
            obj = Alignment.Companion.getCenterVertically();
            HorizontalOrVertical spaceBetween = Arrangement.INSTANCE.getSpaceBetween();
            cachedValue = spaceBetween;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy((Horizontal) cachedValue, (Vertical) obj, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color2, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24576 | 14 & index, 0, 131050);
            NebulaUiPrimitives.renderSection(flag, callback, null, false, composer2, 14 & index >> 3 | 112 & index >> 3, 12);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentSecondary(str, flag, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionValue(String str, Function2 block, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(325126237);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changedInstance(block) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                block = null;
            }
            Modifier modifier = ComposeLayout.heightIn(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), NebulaUiPrimitives.getFACTOR(), 0.0F, 2);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 384;
            Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier modifier3 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp = 4;
            NebulaUiPrimitives.renderSection(str, ComposeLayout.paddingLTRB(modifier3, ComposeUnits.dp((float) sizeDp), 0.0F, 0.0F, 0.0F, 14), composer2, 14 & index, 0);
            if (block == null) {
                composer2.startReplaceGroup(-1504889952);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1988207487);
                block.invoke(composer2, 14 & index >> 3);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final kotlin.jvm.functions.Function2 captured9 = block;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RoutesBrowserScreen.renderContentEntry(str, captured9, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }
}
