package zip.nebula.client.ui.screen.dashboard;

import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.core.Animatable;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.List;
import java.util.Map;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.identity.UserProfile;
import zip.nebula.client.network.dto.telemetry.ProfileDashboardData;
import zip.nebula.client.network.dto.telemetry.ProfileLeaderboardSummary;
import zip.nebula.client.network.dto.telemetry.Statistics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

final class DashboardCalendarPanelComponents {

    private DashboardCalendarPanelComponents() {
    }

    private static int dirtyBit(Composer composer, int idx, int unstableMask, Object value, int trueBit, int falseBit) {
        boolean changed = (idx & unstableMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    static void renderPanel(Painter painter, String str, int idx, Shape shape, Composer composer2, int changed, int defaultFlags) {
        DashboardCalendarWidgetsUi.renderAvatarBox(painter, str, idx, shape, composer2, changed, defaultFlags);
    }

    static void renderPanelRef(Color color, String str, String str2, Composer composer2, int idx) {
        DashboardCalendarWidgetsUi.renderTooltipMacroRow(color, str, str2, composer2, idx);
    }

    static void renderPanelSecondaryAlt(List list, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        DashboardCalendarWidgetsUi.renderChangelogsCard(list, modifier, composer2, idx, defaultFlags);
    }

    static void renderPanelState(String str, Painter painter, Composer composer2, int idx) {
        DashboardCalendarWidgetsUi.renderMinecraftAccountBadge(str, painter, composer2, idx);
    }

    static Unit renderContent(
        Painter painter,
        UserProfile userProfile,
        String str,
        Painter painter2,
        long longVal,
        boolean flag,
        Function0 action,
        BoxScope boxScope,
        Composer composer2,
        int idx
    ) {
        return DashboardCalendarWidgetsUi.renderProfileBannerBody(
            painter, userProfile, str, painter2, longVal, flag, action, boxScope, composer2, idx
        );
    }

    static Unit renderContentData(DashboardCalendarPanel.DashboardMetric dashboardMetric, BoxScope boxScope, Composer composer, int idx) {
        return DashboardCalendarWidgetsUi.renderMetricTileBody(dashboardMetric, boxScope, composer, idx);
    }

    static Unit renderFactor(
        float strokePx,
        float expandPx,
        List list,
        List sweepAngles,
        Animatable revealAnim,
        Map hoverAnims,
        Animatable dimAnim,
        float gapDegrees,
        DrawScope drawScope
    ) {
        return DashboardCalendarPrimitivesUi.renderDonutArcs(
            strokePx, expandPx, list, sweepAngles, revealAnim, hoverAnims, dimAnim, gapDegrees, drawScope
        );
    }

    static Unit renderContentSecondary(List list, Function1 callback, BoxScope boxScope, Composer composer, int idx) {
        return DashboardCalendarPrimitivesUi.renderActivityCardBody(list, callback, boxScope, composer, idx);
    }

    static void renderPanelImpl(List list, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        DashboardCalendarPrimitivesUi.renderMacroMixCard(list, modifier, composer2, idx, defaultFlags);
    }

    static List collectItems(Map map) {
        return DashboardCalendarLazySlotsUi.collectMacroSlices(map);
    }

    static void renderPanelItem(String str, String str2, Composer composer2, int idx) {
        DashboardCalendarPrimitivesUi.renderCardSectionHeader(str, str2, composer2, idx);
    }

    static Unit renderContentAlt(boolean flag, Function0 action, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        return DashboardCalendarPrimitivesUi.renderRefreshButton(flag, action, animatedVisibilityScope, composer, idx);
    }

    static void renderPanelData(String str, String str2, long longVal, Composer composer2, int idx) {
        DashboardCalendarPrimitivesUi.renderKeyValueRow(str, str2, longVal, composer2, idx);
    }

    static Unit renderContentSecondary(List list, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        return DashboardCalendarPrimitivesUi.renderErrorBannerBody(list, animatedVisibilityScope, composer, idx);
    }

    static void renderPanelFallback(String str, Composer composer2, int idx) {
        DashboardCalendarWidgetsUi.renderRolePill(str, composer2, idx);
    }

    static void renderPanelEntry(Modifier modifier, Function3 content, Composer composer2, int idx, int defaultFlags) {
        DashboardCalendarWidgetsUi.renderCardSurface(modifier, content, composer2, idx, defaultFlags);
    }

    static void renderPanelSecondary(Statistics statistics, Composer composer2, int idx) {
        DashboardCalendarWidgetsUi.renderMetricsRow(statistics, composer2, idx);
    }

    static void renderPanelImpl(List list, ProfileLeaderboardSummary profileLeaderboardSummary, Composer composer2, int idx) {
        DashboardCalendarWidgetsUi.renderBottomSplitRow(list, profileLeaderboardSummary, composer2, idx);
    }

    static void renderPanelHelper(BoxScope boxScope, long longVal, Function2 block, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(887108806);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(boxScope) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(longVal) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(block) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            MeasurePolicy measurePolicy = (MeasurePolicy) ComposeStateUtils.remember(
                composer2, (index & 112) == 32, () -> new DashboardCalendarPanel.LayoutMeasurePolicy(longVal)
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, boxScope.matchParentSize(Modifier.Companion));
            block.invoke(composer2, 14 & (index >> 6));
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelExtra(
                    boxScope, longVal, block, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    static Unit resolveStatistics(
        Statistics statistics,
        MutableState loadingState,
        MutableIntState refreshCounter,
        MutableState dashboardDataState,
        List dailyActivities,
        LazyListScope lazyListScope
    ) {
        ComposeUiReflectBridge.LazyListScope_item$default(
            lazyListScope,
            null,
            null,
            ComposableLambdaKt.composableLambdaInstance(
                1261590872,
                true,
                (Function3) (lazyItemScope, composer, number) -> DashboardCalendarPanel.renderContentAlt(
                    statistics, loadingState, refreshCounter, (LazyItemScope) lazyItemScope, (Composer) composer, ((Number) number).intValue()
                )
            ),
            3,
            null
        );
        ProfileDashboardData profileDashboardData = DashboardCalendarPanel.resolveEntry(dashboardDataState);
        if (profileDashboardData != null) {
            List errors = profileDashboardData.getErrors();
            if (errors != null && !errors.isEmpty()) {
                ComposeUiReflectBridge.LazyListScope_item$default(
                    lazyListScope,
                    null,
                    null,
                    ComposableLambdaKt.composableLambdaInstance(
                        -1014698101,
                        true,
                        (Function3) (lazyItemScope, composer, number) -> DashboardCalendarPanel.renderContentEntry(
                            errors, (LazyItemScope) lazyItemScope, (Composer) composer, ((Number) number).intValue()
                        )
                    ),
                    3,
                    null
                );
            }
        }
        if (DashboardCalendarPanel.canHandleUiState(loadingState) && DashboardCalendarPanel.resolveEntry(dashboardDataState) == null) {
            ComposeUiReflectBridge.LazyListScope_item$default(
                lazyListScope, null, null, DashboardCalendarPanel.EmptyDashboardSlot.INSTANCE.getPlaceholderItemSlot(), 3, null
            );
        } else {
            profileDashboardData = DashboardCalendarPanel.resolveEntry(dashboardDataState);
            if (profileDashboardData != null && !profileDashboardData.hasAnyData()) {
                ComposeUiReflectBridge.LazyListScope_item$default(
                    lazyListScope,
                    null,
                    null,
                    ComposableLambdaKt.composableLambdaInstance(
                        1586090452,
                        true,
                        (Function3) (lazyItemScope, composer, number) -> DashboardCalendarPanel.renderContentAlt(
                            refreshCounter, (LazyItemScope) lazyItemScope, (Composer) composer, ((Number) number).intValue()
                        )
                    ),
                    3,
                    null
                );
            } else {
                if (statistics != null) {
                    ComposeUiReflectBridge.LazyListScope_item$default(
                        lazyListScope,
                        null,
                        null,
                        ComposableLambdaKt.composableLambdaInstance(
                            -885877630,
                            true,
                            (Function3) (lazyItemScope, composer, number) -> DashboardCalendarPanel.renderContentItem(
                                statistics, (LazyItemScope) lazyItemScope, (Composer) composer, ((Number) number).intValue()
                            )
                        ),
                        3,
                        null
                    );
                    ComposeUiReflectBridge.LazyListScope_item$default(
                        lazyListScope,
                        null,
                        null,
                        ComposableLambdaKt.composableLambdaInstance(
                            -1907939143,
                            true,
                            (Function3) (lazyItemScope, composer, number) -> DashboardCalendarPanel.renderContentExtra(
                                statistics, dailyActivities, (LazyItemScope) lazyItemScope, (Composer) composer, ((Number) number).intValue()
                            )
                        ),
                        3,
                        null
                    );
                }
                ComposeUiReflectBridge.LazyListScope_item$default(
                    lazyListScope,
                    null,
                    null,
                    ComposableLambdaKt.composableLambdaInstance(
                        -1426968012,
                        true,
                        (Function3) (lazyItemScope, composer, number) -> DashboardCalendarPanel.renderContent(
                            dashboardDataState, (LazyItemScope) lazyItemScope, (Composer) composer, ((Number) number).intValue()
                        )
                    ),
                    3,
                    null
                );
            }
        }
        return Unit.INSTANCE;
    }

    static Path resolveFilePath(List list) {
        return DashboardCalendarPrimitivesUi.buildSmoothCurvePath(list);
    }

    static Painter renderPanelAlt(String str, Composer composer, int idx) {
        boolean strChanged = ((idx & 14 ^ 6) > 4 && composer.changed(str)) || (idx & 6) == 4;
        Object cachedState = composer.rememberedValue();
        MutableState painterState;
        if (!strChanged && cachedState != Composer.Companion.getEmpty()) {
            painterState = (MutableState) cachedState;
        } else {
            painterState = ComposeStateUtils.mutableStateOf(null);
            composer.updateRememberedValue(painterState);
        }
        boolean taskChanged = (((idx & 14 ^ 6) > 4 && composer.changed(str)) || (idx & 6) == 4) | composer.changed(painterState);
        Object cachedTask = composer.rememberedValue();
        Function2 loadTask;
        if (!taskChanged && cachedTask != Composer.Companion.getEmpty()) {
            loadTask = (Function2) cachedTask;
        } else {
            loadTask = new ExtendedAsyncTask(str, painterState, null);
            composer.updateRememberedValue(loadTask);
        }
        EffectsKt.LaunchedEffect(str, loadTask, composer, 14 & idx);
        return DashboardCalendarPanel.resolvePainter(painterState);
    }

    static void renderPanelSecondaryAlt(List list, Function1 callback, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1229022647);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyBit(composer2, idx, 8, list, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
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
            DashboardCalendarPanel.renderPanelEntry(
                modifier,
                ComposableLambdaKt.rememberComposableLambda(
                    -1179668568,
                    true,
                    (Function3) (boxScope, composer, number) -> DashboardCalendarPanel.renderContentSecondary(
                        list, callback, (BoxScope) boxScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                48 | (14 & (index >> 6)),
                0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelSecondary(
                    list, callback, capturedMod, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    static List resolveItems(Statistics statistics) {
        return DashboardCalendarLazySlotsUi.buildDailyActivities(statistics);
    }

    static Map resolveEntries(Statistics statistics) {
        return DashboardCalendarLazySlotsUi.findTodayEntries(statistics);
    }

    static Unit renderPanel(Function0 action, BoxScope boxScope, Composer composer, int idx) {
        return DashboardCalendarPrimitivesUi.renderUnavailableBody(action, boxScope, composer, idx);
    }

    static void renderPanelSecondaryAlt(String str, Composer composer2, int idx) {
        DashboardCalendarPrimitivesUi.renderMicroLabel(str, composer2, idx);
    }

    static void renderPanelAltAlt(String str, Composer composer2, int idx) {
        DashboardCalendarPrimitivesUi.renderCenteredEmptyText(str, composer2, idx);
    }

    static Unit renderContentAlt(
        Statistics statistics,
        MutableState state,
        MutableIntState intState,
        LazyItemScope lazyItemScope,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            boolean loading = DashboardCalendarPanel.canHandleUiState(state);
            Object cachedAction = composer.rememberedValue();
            Function0 onRefresh;
            if (cachedAction == Composer.Companion.getEmpty()) {
                onRefresh = () -> DashboardCalendarPanel.resolveMutableIntSecondary(intState);
                composer.updateRememberedValue(onRefresh);
            } else {
                onRefresh = (Function0) cachedAction;
            }
            DashboardCalendarPanel.renderPanelState(statistics, loading, onRefresh, composer, 384);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static String resolveText(long longVal) {
        return DashboardCalendarLazySlotsUi.formatDuration(longVal);
    }

    static Unit findItems(List list, MutableState state, String str) {
        return DashboardCalendarLazySlotsUi.selectChangelogById(list, state, str);
    }

    static void renderPanelExtra(Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-317012043);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(action) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            DashboardCalendarPanel.renderPanelEntry(
                ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(220.0F)),
                ComposableLambdaKt.rememberComposableLambda(
                    1003971574,
                    true,
                    (Function3) (boxScope, composer, number) -> DashboardCalendarPanel.renderPanel(
                        action, (BoxScope) boxScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                54,
                0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelHelper(
                    action, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }
}
