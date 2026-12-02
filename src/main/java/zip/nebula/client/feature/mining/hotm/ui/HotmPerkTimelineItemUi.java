package zip.nebula.client.feature.mining.hotm.ui;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.List;
import java.util.ListIterator;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.ranges.IntRange;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.feature.mining.hotm.HotmPerkDetailPanel.TimelineEntry;
import zip.nebula.client.feature.mining.hotm.HotmPerkDetailPanel;
import zip.nebula.client.feature.mining.hotm.HotmPerkId;
import zip.nebula.client.feature.mining.hotm.HotmPlan;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;
import zip.nebula.client.feature.mining.hotm.HotmSummaryCategory;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class HotmPerkTimelineItemUi {
    private HotmPerkTimelineItemUi() {
    }

    public static Unit populateLazyTimeline(
        List entries,
        HotmSummaryCategory category,
        long accentColor,
        List perkLabels,
        Function1 onPlanChanged,
        HotmPlan plan,
        LazyListState listState,
        LazyListScope scope
    ) {
        Function2 keySelector = (indexObj, entryObj) ->
            HotmPerkDetailPanel.resolveCount(KotlinReflectBridge.unboxInt(indexObj), (TimelineEntry) entryObj);
        Function1 keyProvider = new KeyProvider(keySelector, entries);
        Function1 contentTypeProvider = new ContentTypeProvider(entries);
        Function4 itemContent = (Function4) ComposableLambdaKt.composableLambdaInstance(
            2039820996,
            true,
            new TimelineItemComposable(entries, category, entries, accentColor, perkLabels, onPlanChanged, plan, listState)
        );
        scope.items(entries.size(), keyProvider, contentTypeProvider, itemContent);
        return Unit.INSTANCE;
    }

    static int resolvePreviousTarget(List allEntries, int currentIndex, HotmPerkId perk, IntRange powderRange) {
        List prefix = CollectionsKt.take(allEntries, currentIndex);
        ListIterator iterator = prefix.listIterator(prefix.size());
        while (iterator.hasPrevious()) {
            TimelineEntry candidate = (TimelineEntry) iterator.previous();
            if (candidate.getPerk() == perk && candidate.getTarget() != null) {
                return candidate.getTarget();
            }
        }
        int rangeFirst = powderRange != null ? powderRange.getFirst() : 1;
        return rangeFirst - 1;
    }

    static int resolveMaxAllowedTarget(List allEntries, int currentIndex, HotmPerkId perk, IntRange powderRange) {
        int rangeMax = powderRange != null ? powderRange.getLast() : 0;
        Integer nextTarget = findNextMilestoneTarget(allEntries, currentIndex, perk);
        int nextCeiling;
        if (nextTarget != null) {
            nextCeiling = nextTarget;
        } else {
            Integer maxPerkLevel = perk.getIndex();
            nextCeiling = (maxPerkLevel != null ? maxPerkLevel : 0) + 1;
        }
        return Math.min(rangeMax, nextCeiling - 1);
    }

    private static Integer findNextMilestoneTarget(List allEntries, int currentIndex, HotmPerkId perk) {
        for (Object item : CollectionsKt.drop(allEntries, currentIndex + 1)) {
            TimelineEntry candidate = (TimelineEntry) item;
            if (candidate.getPerk() == perk) {
                return candidate.getTarget();
            }
        }
        return null;
    }

    public static final class SyncTargetTextTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final TimelineEntry entry;
        public final MutableState focusedState;
        public final MutableState textState;

        public SyncTargetTextTask(
            TimelineEntry entry,
            MutableState focusedState,
            MutableState textState,
            Continuation continuation
        ) {
            super(2, continuation);
            this.entry = entry;
            this.focusedState = focusedState;
            this.textState = textState;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (!HotmPerkDetailPanel.isUiStatePrimary(this.focusedState)) {
                        Integer target = this.entry.getTarget();
                        String formatted = target != null ? String.valueOf(target.intValue()) : "";
                        HotmPerkDetailPanel.processUiState(this.textState, formatted);
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new SyncTargetTextTask(this.entry, this.focusedState, this.textState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((SyncTargetTextTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class TimelineItemComposable implements Function4 {
        public final List items;
        public final HotmSummaryCategory category;
        public final List allItems;
        public final long accentColor;
        public final List perkLabels;
        public final Function1 onPlanChanged;
        public final HotmPlan plan;
        public final LazyListState listState;

        public TimelineItemComposable(
            List items,
            HotmSummaryCategory category,
            List allItems,
            long accentColor,
            List perkLabels,
            Function1 onPlanChanged,
            HotmPlan plan,
            LazyListState listState
        ) {
            this.items = items;
            this.category = category;
            this.allItems = allItems;
            this.accentColor = accentColor;
            this.perkLabels = perkLabels;
            this.onPlanChanged = onPlanChanged;
            this.plan = plan;
            this.listState = listState;
        }

        @Composable
        public final void renderSection(LazyItemScope itemScope, int idx, Composer composer, int changed) {
            int dirty = changed;
            if ((changed & 6) == 0) {
                dirty |= composer.changed(itemScope) ? 4 : 2;
            }
            if ((changed & 48) == 0) {
                dirty |= composer.changed(idx) ? 32 : 16;
            }
            if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(2039820996, dirty, -1, "androidx.compose.foundation.lazy.itemsIndexed.<anonymous> (LazyDsl.kt:215)");
                }
                TimelineEntry entry = (TimelineEntry) this.items.get(idx);
                int slotFlags = (14 & dirty) | (112 & dirty);
                composer.startReplaceGroup(888422497);
                HotmPowderType powderType = this.category.getHotmPowderType();
                IntRange powderRange = powderType != null ? entry.getPerk().computeIntRange(powderType) : null;
                int prevTarget = resolvePreviousTarget(this.allItems, idx, entry.getPerk(), powderRange);
                int minLevel = prevTarget + 1;
                int maxLevel = resolveMaxAllowedTarget(this.allItems, idx, entry.getPerk(), powderRange);

                MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(),
                    Alignment.Companion.getStart(),
                    composer,
                    0
                );
                ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, Modifier.Companion);
                if (idx > 0) {
                    composer.startReplaceGroup(309559670);
                    NebulaUiPrimitives.renderSectionAlt(ComposeUnits.dp(16.0F), ComposeUnits.dp(16.0F), composer, 54, 0);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(1006462269);
                    composer.endReplaceGroup();
                }

                Integer targetLevel = entry.getTarget();
                String costText = targetLevel != null
                    ? HotmPerkDetailPanel.resolveText(entry.getPerk(), prevTarget, targetLevel)
                    : null;
                boolean canMoveUp = HotmPerkDetailPanel.isItemsPrimary(this.perkLabels, idx, idx - 1);
                boolean canMoveDown = HotmPerkDetailPanel.isItemsPrimary(this.perkLabels, idx, idx + 1);
                boolean idxChanged = ((slotFlags & 112 ^ 48) > 32 && composer.changed(idx)) || (slotFlags & 48) == 32;
                boolean baseChanged = composer.changed(this.onPlanChanged)
                    | composer.changedInstance(this.plan)
                    | composer.changed(this.category.ordinal())
                    | idxChanged;

                Object rememberedLevelCb = composer.rememberedValue();
                if (baseChanged || rememberedLevelCb == Composer.Companion.getEmpty()) {
                    rememberedLevelCb = (Function1) (newLevel -> {
                        int level = ((Number) newLevel).intValue();
                        this.onPlanChanged.invoke(HotmPerkDetailPanel.resolveUnknownSecondary(this.plan, this.category, idx, level));
                        return Unit.INSTANCE;
                    });
                    composer.updateRememberedValue(rememberedLevelCb);
                }

                boolean moveChanged = composer.changed(this.listState) | baseChanged;
                Function0 moveUpCb = (Function0) ComposeStateUtils.remember(
                    composer,
                    moveChanged,
                    () -> (Function0) (() -> {
                        HotmPerkDetailPanel.processLazyListStatePrimary(this.listState, this.onPlanChanged, this.plan, this.category, idx, idx - 1);
                        return Unit.INSTANCE;
                    })
                );
                Function0 moveDownCb = (Function0) ComposeStateUtils.remember(
                    composer,
                    moveChanged,
                    () -> (Function0) (() -> {
                        HotmPerkDetailPanel.processLazyListStatePrimary(this.listState, this.onPlanChanged, this.plan, this.category, idx, idx + 1);
                        return Unit.INSTANCE;
                    })
                );
                Function0 deleteCb = (Function0) ComposeStateUtils.remember(
                    composer,
                    baseChanged,
                    () -> (Function0) (() -> {
                        this.onPlanChanged.invoke(HotmPerkDetailPanel.resolveUnknownPrimary(this.plan, this.category, idx));
                        return Unit.INSTANCE;
                    })
                );

                HotmPerkDetailPanel.renderSectionPrimary(
                    entry,
                    idx + 1,
                    costText,
                    minLevel,
                    maxLevel,
                    this.accentColor,
                    canMoveUp,
                    canMoveDown,
                    (Function1) rememberedLevelCb,
                    moveUpCb,
                    moveDownCb,
                    deleteCb,
                    composer,
                    14 & (slotFlags >> 6),
                    0
                );
                composer.endNode();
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
    }

    static final class ContentTypeProvider implements Function1 {
        private final List items;

        ContentTypeProvider(List items) {
            this.items = items;
        }

        @Override
        public Object invoke(Object obj) {
            this.items.get(((Number) obj).intValue());
            return null;
        }
    }

    static final class KeyProvider implements Function1 {
        private final Function2 keySelector;
        private final List items;

        KeyProvider(Function2 keySelector, List items) {
            this.keySelector = keySelector;
            this.items = items;
        }

        @Override
        public Object invoke(Object obj) {
            int index = ((Number) obj).intValue();
            return this.keySelector.invoke(index, this.items.get(index));
        }
    }
}
