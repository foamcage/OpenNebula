package zip.nebula.client.feature.economy.auction;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.network.http.BazaarPriceService;

public final class FetchNovaTask extends SuspendLambda implements Function2<Object, Object, Object> {
    public int label;
    public final List items;
    public final int count;
    public final Function1 handler;
    public final List secondaryItems;

    public FetchNovaTask(List items, int count, Function1 handler, List secondaryItems, Continuation continuation) {
        super(2, continuation);
        this.items = items;
        this.count = count;
        this.handler = handler;
        this.secondaryItems = secondaryItems;
    }

    @Override
    public final Object invokeSuspend(Object obj) {
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        if (this.label != 0 && this.label != 1) {
            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }

        try {
            Object fetchedResult;
            if (this.label == 0) {
                ResultKt.throwOnFailure(obj);
                this.label = 1;
                fetchedResult = BazaarPriceService.INSTANCE.executeAsync(this.items, this);
                if (fetchedResult == coroutineSuspended) {
                    return coroutineSuspended;
                }
            } else {
                ResultKt.throwOnFailure(obj);
                fetchedResult = obj;
            }

            List prices = (List) fetchedResult;
            NebulaRuntime.processCompletionCallbackSecondary(
                () -> FetchNovaTask.updateCount(this.count, this.items, prices, this.handler, this.secondaryItems)
            );
            return Unit.INSTANCE;
        } catch (CancellationException ex) {
            throw ex;
        } catch (Exception ex) {
            NebulaRuntime.processCompletionCallbackSecondary(() -> FetchNovaTask.updateCount(this.count, ex));
            return Unit.INSTANCE;
        }
    }

    @Override
    public final Continuation create(Object obj, Continuation continuation) {
        return new FetchNovaTask(this.items, this.count, this.handler, this.secondaryItems, continuation);
    }

    public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
        return ((FetchNovaTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    public static final void updateCount(int generation, List requestedItems, List fetchedSnapshots, Function1 callback, List targetItems) {
        if (!AuctionListingManager.INSTANCE.isRunning() || AuctionListingManager.getSecondaryCount() != generation) {
            return;
        }
        AuctionListingManager.setActiveJob(null);
        long nowMs = System.currentTimeMillis();
        AuctionListingManager.setSecondaryTimestamp(nowMs);

        for (Object item : CollectionsKt.zip(requestedItems, fetchedSnapshots)) {
            Pair pair = (Pair) item;
            ItemStack stack = (ItemStack) pair.component1();
            BazaarPriceService.SecondaryStateSnapshot snapshot = (BazaarPriceService.SecondaryStateSnapshot) pair.component2();
            AuctionListingManager.getAltEntriesList().add(new AuctionListingManager.ItemEntry(stack, snapshot, nowMs));
        }

        List<Object> resolvedEntries = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(targetItems, 10));
        for (Object item : targetItems) {
            ItemStack stack = (ItemStack) item;
            AuctionListingManager.ItemEntry entry = AuctionListingManager.resolveEntryAlt(AuctionListingManager.INSTANCE, stack);
            resolvedEntries.add(entry != null ? entry.getEntry() : null);
        }
        callback.invoke(resolvedEntries);
    }

    public static final void updateCount(int generation, Exception ex) {
        if (AuctionListingManager.INSTANCE.isRunning() && AuctionListingManager.getSecondaryCount() == generation) {
            AuctionListingManager.updateAuctionListing(AuctionListingManager.INSTANCE, "Could not fetch Nova prices: " + ex.getMessage());
        }
    }

    @Override
    public Object invoke(Object obj, Object obj2) {
        return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
    }
}
