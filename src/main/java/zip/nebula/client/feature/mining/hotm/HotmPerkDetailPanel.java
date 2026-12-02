package zip.nebula.client.feature.mining.hotm;

import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.ZIndexModifierKt;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.IntRange;
import zip.nebula.client.feature.mining.hotm.ui.HotmPerkTimelineRowUi;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

public final class HotmPerkDetailPanel {
    private HotmPerkDetailPanel() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(
        HotmPlan hotmPlan,
        HotmSummaryCategory hotmSummaryCategory,
        Function1 callback,
        Modifier modifier,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        composer = composer.startRestartGroup(1044806643);
        int dirty = computeSectionDirty(composer, hotmPlan, hotmSummaryCategory, callback, modifier, idx, defaultFlags);
        if (composer.shouldExecute((dirty & 1171) != 1170, dirty & 1)) {
            if ((defaultFlags & 8) != 0) {
                modifier = Modifier.Companion;
            }
            List<TimelineEntry> entries = resolveItems(hotmPlan, hotmSummaryCategory);
            List<String> perkLabels = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(entries, 10));
            for (TimelineEntry entry : entries) {
                perkLabels.add(entry.getPerk().getLabel());
            }
            long accentColor = HotmTreePlannerView.computeTimestampAlt(hotmSummaryCategory);
            LazyListState listState = LazyListStateKt.rememberLazyListState(0, 0, composer, 0, 3);
            Modifier background = ComposeGraphics.backgroundDefault(
                ClipKt.clip(modifier, NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.03F),
                null,
                2
            );
            Modifier bordered = ComposeGraphics.border(
                background,
                ComposeUnits.dp(1.0F),
                ThemeColors.INSTANCE.divider(composer, 6),
                NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, bordered);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            Modifier listModifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            boolean planChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && composer.changedInstance(hotmPlan));
            boolean contentChanged = composer.changedInstance(entries)
                | (dirty & 112) == 32
                | composer.changed(accentColor)
                | composer.changedInstance(perkLabels)
                | (dirty & 896) == 256
                | planChanged
                | composer.changed(listState);
            Object rememberedContent = composer.rememberedValue();
            if (contentChanged || rememberedContent == Composer.Companion.getEmpty()) {
                rememberedContent = (Function1) (lazyListScope ->
                    HotmPerkDetailPanel.resolveItems(
                        entries,
                        hotmSummaryCategory,
                        accentColor,
                        perkLabels,
                        callback,
                        hotmPlan,
                        listState,
                        (LazyListScope) lazyListScope
                    ));
                composer.updateRememberedValue(rememberedContent);
            }
            LazyDslKt.LazyColumn(
                listModifier,
                listState,
                null,
                false,
                null,
                null,
                null,
                false,
                null,
                null,
                (Function1) rememberedContent,
                composer,
                6,
                0,
                1020
            );
            ThemedScrollbars.renderVerticalLazyListScrollbar(
                boxScope,
                listState,
                ZIndexModifierKt.zIndex(Modifier.Companion, 1.0F),
                null,
                ComposeUnits.dp(8.0F),
                0.0F,
                null,
                composer,
                24966,
                52
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedModifier = modifier;
            scopeUpdateScope.updateScope((Function2) (recomposer, changed) ->
                HotmPerkDetailPanel.renderContent(
                    hotmPlan,
                    hotmSummaryCategory,
                    callback,
                    capturedModifier,
                    idx,
                    defaultFlags,
                    (Composer) recomposer,
                    ((Number) changed).intValue()
                ));
        }
    }

    public static final String resolveText(HotmPerkId hotmPerkId, int fromLevel, int toLevel) {
        List<String> parts = new ArrayList<>();
        for (Object item : HotmPowderType.getEntries()) {
            HotmPowderType powderType = (HotmPowderType) item;
            String segment = formatPowderSegment(hotmPerkId, powderType, fromLevel, toLevel);
            if (segment != null) {
                parts.add(segment);
            }
        }
        String formatted = KotlinStringUtils.joinToString(parts, " + ");
        if (!formatted.isEmpty()) {
            return formatted;
        }
        if (hotmPerkId.getCountFallback() == 0) {
            return "Free unlock";
        }
        HotmPowderType defaultPowder = hotmPerkId.getHotmPowderType();
        String powderLabel = defaultPowder != null ? defaultPowder.getLabel() : null;
        return "0 " + powderLabel + " Powder";
    }

    public static final Object resolveCount(int idx, TimelineEntry timelineEntry) {
        return timelineEntry.getKey();
    }

    public static final Unit resolveItems(
        List list,
        HotmSummaryCategory hotmSummaryCategory,
        long longVal,
        List list2,
        Function1 callback,
        HotmPlan hotmPlan,
        LazyListState lazyListState,
        LazyListScope lazyListScope
    ) {
        return HotmPerkTimelineRowUi.populateLazyTimeline(
            list,
            hotmSummaryCategory,
            longVal,
            list2,
            callback,
            hotmPlan,
            lazyListState,
            lazyListScope
        );
    }

    public static final Unit renderContent(
        HotmPlan hotmPlan,
        HotmSummaryCategory hotmSummaryCategory,
        Function1 callback,
        Modifier modifier,
        int idx,
        int index,
        Composer composer,
        int changed
    ) {
        renderSection(hotmPlan, hotmSummaryCategory, callback, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveCount(
        int minLevel,
        int maxLevel,
        TimelineEntry timelineEntry,
        MutableState focusedState,
        MutableState textState,
        FocusState focusState
    ) {
        return HotmPerkTimelineRowUi.handleFocusChange(minLevel, maxLevel, timelineEntry, focusedState, textState, focusState);
    }

    public static final Unit formatCount(
        int minLevel,
        int maxLevel,
        TimelineEntry timelineEntry,
        Function1 callback,
        MutableState textState,
        String rawInput
    ) {
        return HotmPerkTimelineRowUi.handleLevelTextInput(minLevel, maxLevel, timelineEntry, callback, textState, rawInput);
    }

    public static final Unit renderContent(
        TimelineEntry timelineEntry,
        int idx,
        String str,
        int minLevel,
        int maxLevel,
        long longVal,
        boolean canMoveUp,
        boolean canMoveDown,
        Function1 callback,
        Function0 action,
        Function0 action2,
        Function0 action3,
        int primaryChanged,
        int defaultFlags,
        Composer composer,
        int changed
    ) {
        HotmPerkTimelineRowUi.renderTimelineRow(
            timelineEntry,
            idx,
            str,
            minLevel,
            maxLevel,
            longVal,
            canMoveUp,
            canMoveDown,
            callback,
            action,
            action2,
            action3,
            composer,
            RecomposeScopeImplKt.updateChangedFlags(primaryChanged | 1),
            RecomposeScopeImplKt.updateChangedFlags(defaultFlags)
        );
        return Unit.INSTANCE;
    }

    public static final boolean isUiStatePrimary(MutableState state) {
        return HotmPerkTimelineRowUi.readBooleanState(state);
    }

    public static final void processUiState(MutableState state, String value) {
        HotmPerkTimelineRowUi.writeTextState(state, value);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionPrimary(
        TimelineEntry timelineEntry,
        int idx,
        String str,
        int minLevel,
        int maxLevel,
        long longVal,
        boolean canMoveUp,
        boolean canMoveDown,
        Function1 callback,
        Function0 action,
        Function0 action2,
        Function0 action3,
        Composer composer,
        int changed,
        int defaultFlags
    ) {
        HotmPerkTimelineRowUi.renderTimelineRow(
            timelineEntry,
            idx,
            str,
            minLevel,
            maxLevel,
            longVal,
            canMoveUp,
            canMoveDown,
            callback,
            action,
            action2,
            action3,
            composer,
            changed,
            defaultFlags
        );
    }

    public static final boolean isItemsPrimary(List list, int fromIndex, int toIndex) {
        return 0 <= fromIndex
            && fromIndex < list.size()
            && 0 <= toIndex
            && toIndex < list.size()
            && Math.abs(fromIndex - toIndex) == 1
            && !Objects.equals(list.get(fromIndex), list.get(toIndex));
    }

    public static final HotmPlan resolveUnknownSecondary(HotmPlan hotmPlan, HotmSummaryCategory category, int index, int newLevel) {
        HotmPowderType powderType = category.getHotmPowderType();
        if (powderType == null) {
            return hotmPlan;
        }
        List milestones = CollectionsKt.toMutableList(hotmPlan.resolveItems(powderType));
        if (index < 0 || index >= milestones.size()) {
            return hotmPlan;
        }
        HotmMilestone updated = HotmMilestone.copyWithDefaults((HotmMilestone) milestones.get(index), null, newLevel, 1, null);
        milestones.set(index, updated);
        return hotmPlan.resolveHotmPlan(powderType, milestones);
    }

    public static final void processLazyListStatePrimary(
        LazyListState listState,
        Function1 callback,
        HotmPlan hotmPlan,
        HotmSummaryCategory category,
        int fromIndex,
        int toIndex
    ) {
        int firstVisible = listState.getFirstVisibleItemIndex();
        if (Math.min(fromIndex, toIndex) <= firstVisible && firstVisible <= Math.max(fromIndex, toIndex)) {
            listState.requestScrollToItem(firstVisible, listState.getFirstVisibleItemScrollOffset());
        }
        callback.invoke(reorderPlanEntry(hotmPlan, category, fromIndex, toIndex));
    }

    public static final HotmPlan resolveUnknownPrimary(HotmPlan hotmPlan, HotmSummaryCategory category, int removeIndex) {
        if (category == HotmSummaryCategory.UNLOCKS) {
            List remaining = removeAtIndex(hotmPlan.getUnlocks(), removeIndex);
            return HotmPlan.copyWithDefaults(hotmPlan, 0, remaining, null, null, null, null, 61, null);
        }
        HotmPowderType powderType = category.getHotmPowderType();
        List remaining = removeAtIndex(hotmPlan.resolveItems(powderType), removeIndex);
        return hotmPlan.resolveHotmPlan(powderType, remaining);
    }

    private static List<TimelineEntry> resolveItems(HotmPlan hotmPlan, HotmSummaryCategory category) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        List<TimelineEntry> result = new ArrayList<>();
        if (category == HotmSummaryCategory.UNLOCKS) {
            for (Object item : hotmPlan.getUnlocks()) {
                HotmPerkId perkId = HotmPerkId.Companion.resolveHotmPerkIdForLabelPrimary((String) item);
                if (perkId != null) {
                    result.add(createTimelineEntry(counts, category, perkId, null));
                }
            }
            return result;
        }
        for (Object item : hotmPlan.resolveItems(category.getHotmPowderType())) {
            HotmMilestone milestone = (HotmMilestone) item;
            HotmPerkId perkId = HotmPerkId.Companion.resolveHotmPerkIdForLabelPrimary(milestone.getPerkId());
            if (perkId != null) {
                result.add(createTimelineEntry(counts, category, perkId, milestone.getTargetLevel()));
            }
        }
        return result;
    }

    private static TimelineEntry createTimelineEntry(
        Map<String, Integer> counts,
        HotmSummaryCategory category,
        HotmPerkId perkId,
        Integer targetLevel
    ) {
        int occurrence = counts.getOrDefault(perkId.getLabel(), 0);
        counts.put(perkId.getLabel(), occurrence + 1);
        return new TimelineEntry(category.name() + ":" + perkId.getLabel() + ":" + occurrence, perkId, targetLevel);
    }

    private static HotmPlan reorderPlanEntry(HotmPlan hotmPlan, HotmSummaryCategory category, int fromIndex, int toIndex) {
        if (category == HotmSummaryCategory.UNLOCKS) {
            List reordered = moveListItem(hotmPlan.getUnlocks(), fromIndex, toIndex);
            return HotmPlan.copyWithDefaults(hotmPlan, 0, reordered, null, null, null, null, 61, null);
        }
        HotmPowderType powderType = category.getHotmPowderType();
        List reordered = moveListItem(hotmPlan.resolveItems(powderType), fromIndex, toIndex);
        return hotmPlan.resolveHotmPlan(powderType, reordered);
    }

    private static List moveListItem(List source, int fromIndex, int toIndex) {
        if (fromIndex < 0 || fromIndex >= source.size() || toIndex < 0 || toIndex >= source.size() || fromIndex == toIndex) {
            return source;
        }
        List mutable = CollectionsKt.toMutableList(source);
        mutable.add(toIndex, mutable.remove(fromIndex));
        return mutable;
    }

    private static List removeAtIndex(Iterable source, int indexToRemove) {
        List<Object> retained = new ArrayList<>();
        int index = 0;
        for (Object item : source) {
            if (index < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            if (index != indexToRemove) {
                retained.add(item);
            }
            index++;
        }
        return retained;
    }

    private static String formatPowderSegment(HotmPerkId perkId, HotmPowderType powderType, int fromLevel, int toLevel) {
        IntRange range = perkId.computeIntRange(powderType);
        int clampedFrom = Math.max(fromLevel, range.getFirst() - 1);
        int clampedTo = Math.min(toLevel, range.getLast());
        if (clampedFrom >= clampedTo) {
            return null;
        }
        long cost = perkId.resolveTimestampForCount(clampedFrom, clampedTo);
        if (cost == 0L) {
            return null;
        }
        return String.format(Locale.US, "%,d", cost) + " " + powderType.getLabel() + " Powder";
    }

    private static int computeSectionDirty(
        Composer composer,
        HotmPlan hotmPlan,
        HotmSummaryCategory category,
        Function1 callback,
        Modifier modifier,
        int idx,
        int defaultFlags
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            boolean planChanged = (idx & 8) == 0 ? composer.changed(hotmPlan) : composer.changedInstance(hotmPlan);
            dirty |= planChanged ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            dirty |= composer.changed(category.ordinal()) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            dirty |= composer.changedInstance(callback) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            dirty |= 3072;
        } else if ((idx & 3072) == 0) {
            dirty |= composer.changed(modifier) ? 2048 : 1024;
        }
        return dirty;
    }

    public static final class TimelineEntry {
        public final String key;
        public final HotmPerkId perk;
        public final Integer target;

        public TimelineEntry(String key, HotmPerkId perk, Integer target) {
            this.key = key;
            this.perk = perk;
            this.target = target;
        }

        public final String getKey() {
            return this.key;
        }

        public final HotmPerkId getPerk() {
            return this.perk;
        }

        public final Integer getTarget() {
            return this.target;
        }

        @Override
        public String toString() {
            return "TimelineEntry(key=" + this.key + ", perk=" + this.perk + ", target=" + this.target + ")";
        }

        @Override
        public int hashCode() {
            int result = this.key.hashCode();
            result = result * 31 + this.perk.hashCode();
            return result * 31 + (this.target == null ? 0 : this.target.hashCode());
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof TimelineEntry that)) {
                return false;
            }
            return Objects.equals(this.key, that.key)
                && this.perk == that.perk
                && Objects.equals(this.target, that.target);
        }
    }
}
