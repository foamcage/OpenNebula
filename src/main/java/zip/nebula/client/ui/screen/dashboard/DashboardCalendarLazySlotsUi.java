package zip.nebula.client.ui.screen.dashboard;

import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import androidx.compose.ui.unit.Density;
import java.text.NumberFormat;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlinx.datetime.LocalDate;
import zip.nebula.client.network.dto.feature.ProfileChangelog;
import zip.nebula.client.network.dto.telemetry.ProfileDashboardData;
import zip.nebula.client.network.dto.telemetry.ProfileLeaderboardSummary;
import zip.nebula.client.network.dto.telemetry.Statistics;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

final class DashboardCalendarLazySlotsUi {

    private DashboardCalendarLazySlotsUi() {
    }

    static Unit renderDayTooltipItem(List list, int idx, Function1 callback, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            DashboardCalendarPanel.renderPanelAlt((DashboardCalendarPanel.DailyActivity) list.get(idx), callback, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit renderBottomSplitItem(MutableState state, LazyItemScope lazyItemScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ProfileDashboardData data = DashboardCalendarPanel.resolveEntry(state);
            List changelogs = data != null ? data.getChangelogs() : null;
            if (changelogs == null) {
                changelogs = CollectionsKt.emptyList();
            }
            ProfileDashboardData data2 = DashboardCalendarPanel.resolveEntry(state);
            DashboardCalendarPanel.renderPanelImpl(
                changelogs, data2 != null ? data2.getLeaderboard() : null, composer, ProfileLeaderboardSummary.STABILITY_FLAGS << 3
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit renderChartsRowItem(Statistics statistics, List list, LazyItemScope lazyItemScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            DashboardCalendarPanel.renderPanelData(statistics, list, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit renderUnavailableRetryItem(MutableIntState intState, LazyItemScope lazyItemScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Function0 onRetry = (Function0) ComposeStateUtils.remember(
                composer, () -> (Function0) (() -> DashboardCalendarPanel.resolveMutableIntSecondary(intState))
            );
            DashboardCalendarPanel.renderPanelExtra(onRetry, composer, 6);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit renderErrorsBannerItem(List list, LazyItemScope lazyItemScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            DashboardCalendarPanel.renderPanel(list, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit renderMetricsRowItem(Statistics statistics, LazyItemScope lazyItemScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            DashboardCalendarPanel.renderPanelSecondary(statistics, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit renderEmptyLoadingPlaceholder(LazyItemScope lazyItemScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ComposeLayoutHelpers.beginLayoutNode(
                composer,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false),
                ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(260.0F))
            );
            ComposeUiReflectBridge.ProgressIndicatorKt_CircularProgressIndicator_4lLiAd8(
                null, ThemeColors.INSTANCE.primary(composer, 6), 0.0F, 0L, 0, 0.0F, composer, 0, 61
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @SuppressWarnings("unchecked")
    static List collectMacroSlices(Map map) {
        LinkedHashMap positive = new LinkedHashMap();
        Iterable<Entry> rawEntries = (Iterable<Entry>) map.entrySet();
        for (Entry entry : rawEntries) {
            if (KotlinReflectBridge.unboxLong(entry.getValue()) > 0L) {
                positive.put(entry.getKey(), entry.getValue());
            }
        }
        Comparator byDescTime = (a, b) -> ComparisonsKt.compareValues((Long) ((Entry) b).getValue(), (Long) ((Entry) a).getValue());
        List sorted = CollectionsKt.sortedWith(positive.entrySet(), byDescTime);
        if (sorted.isEmpty()) {
            return CollectionsKt.emptyList();
        }
        Iterable topSix = CollectionsKt.take(sorted, 6);
        List slices = new ArrayList(CollectionsKt.collectionSizeOrDefault(topSix, 10));
        int idx = 0;
        for (Object item : topSix) {
            int pos = idx++;
            if (pos < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            Entry entry = (Entry) item;
            long sliceColor = ComposeGraphics.colorUnbox((Color) DashboardCalendarPanel.items.get(pos));
            slices.add(new DashboardCalendarPanel.MacroSlice((String) entry.getKey(), KotlinReflectBridge.unboxLong(entry.getValue()), sliceColor, null));
        }
        long otherTotal = 0L;
        for (Object item2 : CollectionsKt.drop(sorted, 6)) {
            otherTotal += KotlinReflectBridge.unboxLong(((Entry) item2).getValue());
        }
        if (otherTotal <= 0L) {
            return slices;
        }
        long otherColor = ComposeGraphics.colorUnbox((Color) CollectionsKt.last(DashboardCalendarPanel.items));
        return CollectionsKt.plus(slices, new DashboardCalendarPanel.MacroSlice("Other", otherTotal, otherColor, null));
    }

    static List buildDailyActivities(Statistics statistics) {
        Iterable entries = statistics.getDailyTimeMacroed().entrySet();
        int cap = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(entries, 10)), 16);
        Map byDateStr = new LinkedHashMap(cap);
        for (Object item : entries) {
            Entry entry = (Entry) item;
            Pair pair = TuplesKt.to(((LocalDate) entry.getKey()).toString(), entry.getValue());
            byDateStr.put(pair.getFirst(), pair.getSecond());
        }
        java.time.LocalDate today = java.time.LocalDate.now(ZoneId.systemDefault());
        Iterable daysBack = RangesKt.downTo(29, 0);
        Collection result = new ArrayList(CollectionsKt.collectionSizeOrDefault(daysBack, 10));
        Iterator it = daysBack.iterator();
        while (it.hasNext()) {
            int offset = ((IntIterator) it).nextInt();
            java.time.LocalDate day = today.minusDays((long) offset);
            Map dayMacros = (Map) byDateStr.get(day.toString());
            if (dayMacros == null) {
                dayMacros = MapsKt.emptyMap();
            }
            result.add(new DashboardCalendarPanel.DailyActivity(day, CollectionsKt.sumOfLong(dayMacros.values()), dayMacros));
        }
        return (List) result;
    }

    static Map findTodayEntries(Statistics statistics) {
        String todayKey = java.time.LocalDate.now(ZoneId.systemDefault()).toString();
        for (Object item : statistics.getDailyTimeMacroed().entrySet()) {
            Entry entry = (Entry) item;
            if (Objects.equals(((LocalDate) entry.getKey()).toString(), todayKey)) {
                Map matched = (Map) entry.getValue();
                return matched != null ? matched : MapsKt.emptyMap();
            }
        }
        return MapsKt.emptyMap();
    }

    static String formatDuration(long longVal) {
        if (longVal <= 0L) {
            return "0m";
        }
        long totalMinutes = longVal / 60_000L;
        long days = totalMinutes / 1440L;
        long hours = (totalMinutes / 60L) % 24L;
        long minutes = totalMinutes % 60L;
        List parts = CollectionsKt.createListBuilder();
        if (days > 0L) {
            parts.add(days + "d");
        }
        if (hours > 0L) {
            parts.add(hours + "h");
        }
        if (minutes > 0L || parts.isEmpty()) {
            parts.add(minutes + "m");
        }
        return KotlinStringUtils.joinToString(CollectionsKt.take(CollectionsKt.build(parts), 2), " ");
    }

    static Unit selectChangelogById(List list, MutableState state, String str) {
        String matchedId = null;
        for (Object item : list) {
            ProfileChangelog changelog = (ProfileChangelog) item;
            if (Objects.equals(changelog.getId().toString(), str)) {
                matchedId = changelog.getId();
                break;
            }
        }
        DashboardCalendarPanel.updateUiStateItem(state, matchedId);
        return Unit.INSTANCE;
    }

    static String formatDecimalCompact(double doubleVal) {
        if (doubleVal == (double) ((long) doubleVal)) {
            return String.valueOf((long) doubleVal);
        }
        return String.format(Locale.US, "%.1f", Double.valueOf(doubleVal));
    }

    static String formatHoursLabel(double doubleVal) {
        if (doubleVal == 0.0) {
            return "0";
        }
        if (doubleVal < 1.0) {
            return MathKt.roundToInt(doubleVal * 60.0) + "m";
        }
        return formatDecimalCompact(doubleVal) + "h";
    }

    static String formatCompactCount(double doubleVal) {
        double absVal = Math.abs(doubleVal);
        if (absVal >= 1.0E9) {
            return formatDecimalCompact(doubleVal / 1_000_000_000.0) + "B";
        }
        if (absVal >= 1_000_000.0) {
            return formatDecimalCompact(doubleVal / 1_000_000.0) + "M";
        }
        if (absVal >= 1_000.0) {
            return formatDecimalCompact(doubleVal / 1_000.0) + "K";
        }
        return NumberFormat.getIntegerInstance().format(Integer.valueOf(MathKt.roundToInt(doubleVal)));
    }

    static double snapAxisCeiling(double doubleVal) {
        if (doubleVal <= 0.5) {
            return 0.5;
        }
        if (doubleVal <= 1.0) {
            return 1.0;
        }
        if (doubleVal <= 2.0) {
            return 2.0;
        }
        return Math.ceil(doubleVal / 2.0) * 2.0;
    }

    static String humanizeMacroKey(String str) {
        Regex regex = new Regex("([a-z])([A-Z])");
        return StringsKt.trim(KotlinStdlib.replaceChar(regex.replace(str, "$1 $2"), '_', ' ', false, 4)).toString();
    }

    static MeasureResult measureTooltipLayout(MeasureScope measureScope, List list, long longVal, long timestamp) {
        Placeable placeable = ComposeLayout.measure(
            (Measurable) CollectionsKt.first(list),
            ComposeTextUnitReflectBridge.Constraints_copy_Zbe2FdA$default(longVal, 0, 0, 0, 0, 10, null)
        );
        return ComposeLayout.layout(
            measureScope,
            ComposeUnits.constraintsMaxWidth(longVal),
            ComposeUnits.constraintsMaxHeight(longVal),
            null,
            (Function1) placementScope -> placeTooltip(timestamp, placeable, longVal, (PlacementScope) placementScope),
            4
        );
    }

    static Unit placeTooltip(long longVal, Placeable placeable, long longVal2, PlacementScope placementScope) {
        int gapPx = ComposeUiReflectBridge.Placeable$PlacementScope_roundToPx_0680j_4(placementScope, ComposeUnits.dp(12.0F));
        int anchorX = MathKt.roundToInt(Float.intBitsToFloat((int) (longVal >> 32)));
        int rightX = anchorX + gapPx;
        int resolvedX = rightX + placeable.getWidth() <= ComposeUnits.constraintsMaxWidth(longVal2)
            ? rightX
            : RangesKt.coerceAtLeast(anchorX - gapPx - placeable.getWidth(), 0);
        int anchorY = MathKt.roundToInt(Float.intBitsToFloat((int) (longVal & 0xFFFFFFFFL)));
        int maxY = RangesKt.coerceAtLeast(ComposeUnits.constraintsMaxHeight(longVal2) - placeable.getHeight(), 0);
        int resolvedY = RangesKt.coerceIn(anchorY - placeable.getHeight() / 2, 0, maxY);
        ComposeLayout.place(placementScope, placeable, resolvedX, resolvedY, 0.0F, 4);
        return Unit.INSTANCE;
    }

    static float resolveChartX(Rect boundsRect, int count, int idx) {
        if (count <= 1) {
            long center = ComposeTextUnitReflectBridge.Rect_getCenter_F1C5BW0(boundsRect);
            return Float.intBitsToFloat((int) (center >> 32));
        }
        return boundsRect.getLeft() + (boundsRect.getRight() - boundsRect.getLeft()) * (float) idx / (float) (count - 1);
    }

    static int resolveChartIndex(Rect boundsRect, int count, float floatVal) {
        float width = boundsRect.getRight() - boundsRect.getLeft();
        if (count <= 1 || width <= 0.0F) {
            return 0;
        }
        int rawIdx = MathKt.roundToInt((floatVal - boundsRect.getLeft()) / width * (float) (count - 1));
        return RangesKt.coerceIn(rawIdx, 0, count - 1);
    }

    static DashboardCalendarPanel.ChartPlotBounds createChartPlotBounds(long longVal, Density density, int idx) {
        float left = ComposeUnits.densityToPx(density, ComposeUnits.dp(40.0F));
        float top = ComposeUnits.densityToPx(density, ComposeUnits.dp(8.0F));
        float right = (float) ((int) (longVal >> 32)) - ComposeUnits.densityToPx(density, ComposeUnits.dp(6.0F));
        float bottom = (float) ((int) (longVal & 0xFFFFFFFFL)) - ComposeUnits.densityToPx(density, ComposeUnits.dp(22.0F));
        return new DashboardCalendarPanel.ChartPlotBounds(new Rect(left, top, right, bottom), idx);
    }
}
