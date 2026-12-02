package zip.nebula.client.ui.screen.dashboard;

import androidx.compose.animation.core.Animatable;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.text.TextMeasurer;
import androidx.compose.ui.text.TextStyle;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.identity.UserProfile;
import zip.nebula.client.network.dto.feature.ProfileChangelog;
import zip.nebula.client.network.dto.telemetry.ProfileDashboardData;
import zip.nebula.client.network.dto.telemetry.ProfileLeaderboardSummary;
import zip.nebula.client.network.dto.telemetry.Statistics;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

final class DashboardCalendarPanelSections {
    private DashboardCalendarPanelSections() {
    }

    private static int dirtyBit(Composer composer, int idx, int unstableMask, Object value, int trueBit, int falseBit) {
        boolean changed = (idx & unstableMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    static void renderPanelAlt(List list, long longVal, String str, Function1 callback, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        DashboardCalendarChartsUi.renderDonutChart(list, longVal, str, callback, modifier, composer2, idx, defaultFlags);
    }

    static void renderPanelSecondary(List list, Function1 callback, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        DashboardCalendarChartsUi.renderActivityLineChart(list, callback, modifier, composer2, idx, defaultFlags);
    }

    static Unit renderRoundedCorner(
        List list,
        long longVal,
        TextMeasurer textMeasurer,
        double doubleVal,
        TextStyle textStyle,
        Animatable animatable,
        Integer intVal,
        long longVal2,
        long longVal3,
        DrawScope drawScope
    ) {
        return DashboardCalendarChartsUi.drawActivityLineCanvas(
            list, longVal, textMeasurer, doubleVal, textStyle, animatable, intVal, longVal2, longVal3, drawScope
        );
    }

    static void renderPanelAlt(DashboardCalendarPanel.DailyActivity dailyActivity, Function1 callback, Composer composer2, int idx) {
        DashboardCalendarMixUi.renderDayTooltipCard(dailyActivity, callback, composer2, idx);
    }

    static void renderPanelExtra(DashboardCalendarPanel.MacroSlice macroSlice, double doubleVal, Function1 callback, Composer composer2, int idx) {
        DashboardCalendarCardsUi.renderMacroLegendRow(macroSlice, doubleVal, callback, composer2, idx);
    }

    static Unit renderContent(ProfileChangelog profileChangelog, List list, MutableState state, BoxScope boxScope, Composer composer, int idx) {
        return DashboardCalendarCardsUi.renderChangelogsCardBody(profileChangelog, list, state, boxScope, composer, idx);
    }

    static void renderContent(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(383479929);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Object cachedDataState = composer2.rememberedValue();
            MutableState dashboardDataState;
            if (cachedDataState == Composer.Companion.getEmpty()) {
                dashboardDataState = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(dashboardDataState);
            } else {
                dashboardDataState = (MutableState) cachedDataState;
            }

            Object cachedRefreshCount = composer2.rememberedValue();
            MutableIntState refreshCounter;
            if (cachedRefreshCount == Composer.Companion.getEmpty()) {
                refreshCounter = SnapshotIntStateKt.mutableIntStateOf(0);
                composer2.updateRememberedValue(refreshCounter);
            } else {
                refreshCounter = (MutableIntState) cachedRefreshCount;
            }

            MutableState loadingState = (MutableState) ComposeStateUtils.remember(
                composer2, () -> ComposeStateUtils.mutableStateOf(Boolean.TRUE)
            );
            Integer refreshKey = Integer.valueOf(DashboardCalendarPanel.resolveCountSecondary(refreshCounter));
            Function2 fetchTask = (Function2) ComposeStateUtils.remember(
                composer2, () -> new DashboardCalendarTasks.DashboardFetchTask(loadingState, refreshCounter, dashboardDataState, null)
            );
            EffectsKt.LaunchedEffect(refreshKey, fetchTask, composer2, 0);

            ProfileDashboardData dashboardData = DashboardCalendarPanel.resolveEntry(dashboardDataState);
            Statistics statistics = dashboardData != null ? dashboardData.getStatistics() : null;
            boolean statsChanged = composer2.changed(statistics);
            Object cachedDaily = composer2.rememberedValue();
            List dailyActivities;
            if (!statsChanged && cachedDaily != Composer.Companion.getEmpty()) {
                dailyActivities = (List) cachedDaily;
            } else {
                List resolved = statistics != null ? DashboardCalendarPanel.resolveItems(statistics) : null;
                dailyActivities = resolved != null ? resolved : CollectionsKt.emptyList();
                composer2.updateRememberedValue(dailyActivities);
            }

            LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
            Modifier bgMod = ComposeGraphics.backgroundDefault(
                ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                ThemeColors.INSTANCE.surface(composer2, 6),
                null,
                2
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false),
                bgMod
            );
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            PaddingValues contentPadding = ComposeUiReflectBridge.PaddingKt_PaddingValues_0680j_4(ComposeUnits.dp(24.0F));
            boolean listBlockChanged = composer2.changedInstance(statistics) | composer2.changedInstance(dailyActivities);
            Object cachedListBlock = composer2.rememberedValue();
            Function1 listContentBlock;
            if (!listBlockChanged && cachedListBlock != Composer.Companion.getEmpty()) {
                listContentBlock = (Function1) cachedListBlock;
            } else {
                final List capturedDaily = dailyActivities;
                listContentBlock = lazyListScope -> DashboardCalendarPanel.resolveStatistics(
                    statistics, loadingState, refreshCounter, dashboardDataState, capturedDaily, (LazyListScope) lazyListScope
                );
                composer2.updateRememberedValue(listContentBlock);
            }
            LazyDslKt.LazyColumn(
                ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                lazyListState,
                contentPadding,
                false,
                ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)),
                null, null, false, null, null,
                listContentBlock,
                composer2,
                24966,
                0,
                1000
            );
            ThemedScrollbars.renderVerticalLazyListScrollbar(
                boxScope, lazyListState, null, null, 0.0F, 0.0F, null, composer2, 6, 62
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelEntry(
                    idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    static void renderPanelVariant(long longVal, String str, int idx, Composer composer2, int changed) {
        DashboardCalendarCardsUi.renderLeaderboardFooterBar(longVal, str, idx, composer2, changed);
    }

    static Unit renderContentExtra(ProfileLeaderboardSummary profileLeaderboardSummary, BoxScope boxScope, Composer composer, int idx) {
        return DashboardCalendarCardsUi.renderLeaderboardCardBody(profileLeaderboardSummary, boxScope, composer, idx);
    }

    static Unit renderContentExtra(List list, long longVal, MutableState state, BoxScope boxScope, Composer composer, int idx) {
        return DashboardCalendarMixUi.renderMacroMixCardBody(list, longVal, state, boxScope, composer, idx);
    }

    private static long findOtherSliceColor(List slices) {
        for (Object item : slices) {
            DashboardCalendarPanel.MacroSlice macroSlice = (DashboardCalendarPanel.MacroSlice) item;
            if (Objects.equals(macroSlice.getText(), "Other")) {
                return macroSlice.getColor();
            }
        }
        return ComposeGraphics.colorUnbox((Color) CollectionsKt.last(DashboardCalendarPanel.items));
    }

    static void renderPanelData(Statistics statistics, List list, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(192749604);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(statistics) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= dirtyBit(composer2, idx, 64, list, 32, 16);
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            boolean macrosChanged = composer2.changed(statistics.getTimeMacroed());
            Object cachedSlices = composer2.rememberedValue();
            List slices;
            if (!macrosChanged && cachedSlices != Composer.Companion.getEmpty()) {
                slices = (List) cachedSlices;
            } else {
                slices = DashboardCalendarPanel.collectItems(statistics.getTimeMacroed());
                composer2.updateRememberedValue(slices);
            }

            long fallbackColor = findOtherSliceColor(slices);
            boolean slicesChanged = composer2.changed(slices);
            Object cachedCallback = composer2.rememberedValue();
            Function1 colorLookup;
            if (!slicesChanged && cachedCallback != Composer.Companion.getEmpty()) {
                colorLookup = (Function1) cachedCallback;
            } else {
                colorLookup = new DashboardCalendarPanel.ActionCallback(slices, fallbackColor);
                composer2.updateRememberedValue(colorLookup);
            }

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)), Alignment.Companion.getTop(), composer2, 6),
                ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(260.0F))
            );
            RowScope rowScope = RowScopeInstance.INSTANCE;
            DashboardCalendarPanel.renderPanelSecondaryAlt(
                list,
                colorLookup,
                ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 3.0F, false, 2), 0.0F, 1),
                composer2,
                14 & (index >> 3),
                0
            );
            DashboardCalendarPanel.renderPanelImpl(
                slices,
                ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 2.0F, false, 2), 0.0F, 1),
                composer2,
                0,
                0
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelValue(
                    statistics, list, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    private static String resolveCurrentUsername() {
        try {
            String name = MinecraftAccessor.getInstance().getUser().getName();
            if (name != null) {
                return name;
            }
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to read current Minecraft username for dashboard", ex);
        }
        return "Minecraft account";
    }

    private static String buildDiscordAvatarUrl(UserProfile userProfile) {
        String primaryLabel = userProfile.getPrimaryLabel();
        if (primaryLabel == null) {
            return null;
        }
        String currentLabel = userProfile.getCurrentLabel();
        if (currentLabel == null) {
            return null;
        }
        return "https://cdn.discordapp.com/avatars/" + currentLabel + "/" + primaryLabel + ".png?size=128";
    }

    static void renderPanelState(Statistics statistics, boolean flag, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(316693813);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(statistics) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            UserProfile userProfile = NebulaClient.INSTANCE.getUserProfile();
            Map todayEntries = statistics != null ? DashboardCalendarPanel.resolveEntries(statistics) : null;
            if (todayEntries == null) {
                todayEntries = MapsKt.emptyMap();
            }
            long todayTime = CollectionsKt.sumOfLong(todayEntries.values());

            Object cachedMcName = composer2.rememberedValue();
            String mcUsername;
            if (cachedMcName == Composer.Companion.getEmpty()) {
                mcUsername = resolveCurrentUsername();
                composer2.updateRememberedValue(mcUsername);
            } else {
                mcUsername = (String) cachedMcName;
            }

            Painter discordPainter = DashboardCalendarPanel.renderPanelAlt(buildDiscordAvatarUrl(userProfile), composer2, 0);
            Painter mcHelmPainter = DashboardCalendarPanel.renderPanelAlt("https://minotar.net/helm/" + mcUsername + "/96", composer2, 0);
            DashboardCalendarPanel.renderPanelEntry(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                ComposableLambdaKt.rememberComposableLambda(
                    1745246070,
                    true,
                    (Function3) (boxScope, composer, number) -> DashboardCalendarPanel.renderContent(
                        discordPainter, userProfile, mcUsername, mcHelmPainter, todayTime, flag, action,
                        (BoxScope) boxScope, (Composer) composer, ((Number) number).intValue()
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
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelImpl(
                    statistics, flag, action, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    static void renderPanel(ProfileLeaderboardSummary profileLeaderboardSummary, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        DashboardCalendarCardsUi.renderLeaderboardCard(profileLeaderboardSummary, modifier, composer2, idx, defaultFlags);
    }
}
