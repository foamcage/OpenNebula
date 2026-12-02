package zip.nebula.client.ui.screen.dashboard;

import androidx.compose.foundation.gestures.ScrollableState;
import androidx.compose.foundation.lazy.LazyListItemInfo;
import androidx.compose.foundation.lazy.LazyListLayoutInfo;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.runtime.MonotonicFrameClockKt;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class MacroDashboardAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
    public int count;
    public int secondaryCount;
    public int altCount;
    public int fallbackCount;
    public int extraCount;
    public int auxCount;
    public int extendedCount;
    public int deferredCount;
    public Object state;
    public Object secondaryState;
    public Object altState;
    public Object fallbackState;
    public int label;
    public final Integer pendingCount;
    public final List items;
    public final boolean enabled;
    public final int cachedCount;
    public final LazyListState lazyListState;

    public MacroDashboardAsyncTask(
        Integer pendingCount2,
        List items2,
        boolean enabled2,
        int cachedCount2,
        LazyListState lazyListState2,
        Continuation continuation
    ) {
        super(2, continuation);
        this.pendingCount = pendingCount2;
        this.items = items2;
        this.enabled = enabled2;
        this.cachedCount = cachedCount2;
        this.lazyListState = lazyListState2;
    }

    private static LazyListItemInfo findVisibleItem(List visibleItemsInfo, int targetIndex) {
        for (Object rawItem : visibleItemsInfo) {
            LazyListItemInfo info = (LazyListItemInfo) rawItem;
            if (info.getIndex() == targetIndex) {
                return info;
            }
        }
        return null;
    }

    private static int computeScrollDelta(
        LazyListLayoutInfo layoutInfo,
        List visibleItemsInfo,
        LazyListItemInfo matchedItem,
        int targetIndex,
        int viewportStart,
        int viewportEnd
    ) {
        if (matchedItem != null) {
            if (matchedItem.getOffset() < viewportStart) {
                return matchedItem.getOffset() - viewportStart;
            }
            int itemEnd = matchedItem.getOffset() + matchedItem.getSize();
            if (itemEnd > viewportEnd) {
                return itemEnd - viewportEnd;
            }
            return 0;
        }
        LazyListItemInfo firstItem = (LazyListItemInfo) CollectionsKt.first(visibleItemsInfo);
        if (targetIndex < firstItem.getIndex()) {
            int distance = firstItem.getIndex() - targetIndex;
            int step = firstItem.getSize() + layoutInfo.getMainAxisItemSpacing();
            return firstItem.getOffset() - distance * step - viewportStart;
        }
        LazyListItemInfo lastItem = (LazyListItemInfo) CollectionsKt.last(visibleItemsInfo);
        int distance = targetIndex - lastItem.getIndex();
        int step = lastItem.getSize() + layoutInfo.getMainAxisItemSpacing();
        return lastItem.getOffset() + lastItem.getSize() + distance * step - viewportEnd;
    }

    private void saveSpilledScrollState(
        LazyListState listState,
        LazyListLayoutInfo layoutInfo,
        List visibleItems,
        LazyListItemInfo matchedItem,
        int idx,
        int targetIndex,
        int maxAttempts,
        int attempt,
        int viewportStart,
        int viewportEnd,
        int scrollDelta,
        int nextLabel
    ) {
        this.state = listState;
        this.secondaryState = SpillingKt.nullOutSpilledVariable(layoutInfo);
        this.altState = SpillingKt.nullOutSpilledVariable(visibleItems);
        this.fallbackState = SpillingKt.nullOutSpilledVariable(matchedItem);
        this.count = idx;
        this.secondaryCount = targetIndex;
        this.altCount = maxAttempts;
        this.fallbackCount = attempt;
        this.extraCount = attempt;
        this.auxCount = viewportStart;
        this.extendedCount = viewportEnd;
        this.deferredCount = scrollDelta;
        this.label = nextLabel;
    }

    @Override
    public final Object invokeSuspend(Object obj) {
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int idx;
        int targetIndex;
        int maxAttempts;
        LazyListState listState;
        int attempt;
        switch (this.label) {
            case 0:
                ResultKt.throwOnFailure(obj);
                if (this.pendingCount == null) {
                    return Unit.INSTANCE;
                }
                int candidate = this.pendingCount.intValue();
                if (candidate < 0 || candidate >= this.items.size()) {
                    return Unit.INSTANCE;
                }
                idx = candidate;
                targetIndex = MacroDashboardPanel.resolveCountSecondary(this.enabled, this.cachedCount, idx);
                maxAttempts = 3;
                listState = this.lazyListState;
                attempt = 0;
                break;
            case 1:
                attempt = this.fallbackCount;
                maxAttempts = this.altCount;
                targetIndex = this.secondaryCount;
                idx = this.count;
                listState = (LazyListState) this.state;
                ResultKt.throwOnFailure(obj);
                if (++attempt >= maxAttempts) {
                    return Unit.INSTANCE;
                }
                break;
            case 2:
                int savedDelta = this.deferredCount;
                int savedEnd = this.extendedCount;
                int savedStart = this.auxCount;
                attempt = this.fallbackCount;
                maxAttempts = this.altCount;
                targetIndex = this.secondaryCount;
                idx = this.count;
                LazyListItemInfo savedMatched = (LazyListItemInfo) this.fallbackState;
                List savedVisible = (List) this.altState;
                LazyListLayoutInfo savedLayout = (LazyListLayoutInfo) this.secondaryState;
                listState = (LazyListState) this.state;
                ResultKt.throwOnFailure(obj);
                Function1 frameCallback = number -> resolveTimestampSecondary(KotlinReflectBridge.unboxLong(number));
                this.saveSpilledScrollState(
                    listState, savedLayout, savedVisible, savedMatched,
                    idx, targetIndex, maxAttempts, attempt, savedStart, savedEnd, savedDelta, 3
                );
                if (MonotonicFrameClockKt.withFrameNanos(frameCallback, this) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                if (++attempt >= maxAttempts) {
                    return Unit.INSTANCE;
                }
                break;
            case 3:
                attempt = this.fallbackCount;
                maxAttempts = this.altCount;
                targetIndex = this.secondaryCount;
                idx = this.count;
                listState = (LazyListState) this.state;
                ResultKt.throwOnFailure(obj);
                if (++attempt >= maxAttempts) {
                    return Unit.INSTANCE;
                }
                break;
            default:
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }

        while (true) {
            LazyListLayoutInfo layoutInfo = listState.getLayoutInfo();
            List visibleItemsInfo = layoutInfo.getVisibleItemsInfo();
            if (visibleItemsInfo.isEmpty()) {
                ComposeUiReflectBridge.LazyListState_requestScrollToItem$default(listState, targetIndex, 0, 2, null);
                Function1 emptyFrameCb = number -> resolveTimestamp(KotlinReflectBridge.unboxLong(number));
                this.state = listState;
                this.secondaryState = SpillingKt.nullOutSpilledVariable(layoutInfo);
                this.altState = SpillingKt.nullOutSpilledVariable(visibleItemsInfo);
                this.fallbackState = null;
                this.count = idx;
                this.secondaryCount = targetIndex;
                this.altCount = maxAttempts;
                this.fallbackCount = attempt;
                this.extraCount = attempt;
                this.label = 1;
                if (MonotonicFrameClockKt.withFrameNanos(emptyFrameCb, this) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                if (++attempt >= maxAttempts) {
                    return Unit.INSTANCE;
                }
                continue;
            }
            int viewportStart = layoutInfo.getViewportStartOffset() + layoutInfo.getBeforeContentPadding();
            int viewportEnd = layoutInfo.getViewportEndOffset() - layoutInfo.getAfterContentPadding();
            LazyListItemInfo matchedItem = findVisibleItem(visibleItemsInfo, targetIndex);
            int scrollDelta = computeScrollDelta(layoutInfo, visibleItemsInfo, matchedItem, targetIndex, viewportStart, viewportEnd);
            if (scrollDelta == 0) {
                return Unit.INSTANCE;
            }
            this.saveSpilledScrollState(
                listState, layoutInfo, visibleItemsInfo, matchedItem,
                idx, targetIndex, maxAttempts, attempt, viewportStart, viewportEnd, scrollDelta, 2
            );
            if (ComposeUiReflectBridge.ScrollExtensionsKt_animateScrollBy$default(
                (ScrollableState) listState, (float) scrollDelta, null, this, 2, null
            ) == coroutineSuspended) {
                return coroutineSuspended;
            }
            Function1 postScrollCb = number -> resolveTimestampSecondary(KotlinReflectBridge.unboxLong(number));
            this.saveSpilledScrollState(
                listState, layoutInfo, visibleItemsInfo, matchedItem,
                idx, targetIndex, maxAttempts, attempt, viewportStart, viewportEnd, scrollDelta, 3
            );
            if (MonotonicFrameClockKt.withFrameNanos(postScrollCb, this) == coroutineSuspended) {
                return coroutineSuspended;
            }
            if (++attempt >= maxAttempts) {
                return Unit.INSTANCE;
            }
        }
    }

    @Override
    public final Continuation create(Object obj, Continuation continuation) {
        return new MacroDashboardAsyncTask(this.pendingCount, this.items, this.enabled, this.cachedCount, this.lazyListState, continuation);
    }

    public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
        return ((MacroDashboardAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    public static final Unit resolveTimestamp(long longVal) {
        return Unit.INSTANCE;
    }

    public static final Unit resolveTimestampSecondary(long longVal) {
        return Unit.INSTANCE;
    }

    @Override
    public Object invoke(Object obj, Object obj2) {
        return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
    }
}
