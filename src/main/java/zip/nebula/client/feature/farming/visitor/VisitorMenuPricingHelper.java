package zip.nebula.client.feature.farming.visitor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Map;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.Boxing;
import kotlin.coroutines.jvm.internal.DebugProbesKt;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CancellableContinuationImpl;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.feature.farming.VisitorMenuParser;
import zip.nebula.client.feature.farming.VisitorsMacroFeature;
import zip.nebula.client.network.packet.TelemetryPackets;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.network.ws.BackendRpcClient;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class VisitorMenuPricingHelper {
    private VisitorMenuPricingHelper() {
    }

    public static Object requestOfferPricingRpc(List requiredNames, List rewardLookupKeys, Continuation continuation) {
        CancellableContinuationImpl cancellable = new CancellableContinuationImpl(
            IntrinsicsKt.intercepted(continuation),
            1
        );
        cancellable.initCancellability();
        byte[] payload = new TelemetryPackets.StringListsPayload(requiredNames, rewardLookupKeys).getFlagByte();
        BackendRpcClient.INSTANCE.sendRpcRequest((short) 10, payload, new VisitorMenuParser.ComposeBlock(cancellable));
        Object result = cancellable.getResult();
        if (result == IntrinsicsKt.getCOROUTINE_SUSPENDED()) {
            DebugProbesKt.probeCoroutineSuspended(continuation);
        }
        return result;
    }

    public static boolean applyFetchedOfferRequirements(
        VisitorRewardModel model,
        List requiredItems,
        List rewardLookupKeys,
        Map lookupMapAlt,
        double copperAmount,
        VisitorOfferRequirements offerReqs
    ) {
        if (offerReqs == null) {
            return requiredItems.isEmpty();
        }
        for (Object pairObj : CollectionsKt.zip(requiredItems, offerReqs.getItems())) {
            Pair pair = (Pair) pairObj;
            VisitorRewardModel.Item item = (VisitorRewardModel.Item) pair.component1();
            VisitorOfferRequirements.VisitorRequiredItem reqItem =
                (VisitorOfferRequirements.VisitorRequiredItem) pair.component2();
            if (!reqItem.getLabel().isEmpty()) {
                item.setPrice(reqItem.getDistance());
                item.setHypixelId(reqItem.getLabel());
            }
        }
        Map rewardPrices = MapsKt.toMap(CollectionsKt.zip(rewardLookupKeys, offerReqs.getItemsPrimary()));
        model.setLookupMap(buildResolvedRewardLookup(lookupMapAlt.keySet(), rewardPrices));
        double totalReward = computeTotalRewardValue(model, lookupMapAlt, rewardPrices, copperAmount);
        model.setDistance(totalReward);
        return true;
    }

    private static Map buildResolvedRewardLookup(Set rewardKeySet, Map rewardPrices) {
        int initialCapacity = RangesKt.coerceAtLeast(
            MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(rewardKeySet, 10)),
            16
        );
        Map resolvedLookup = new LinkedHashMap(initialCapacity);
        for (Object keyObj : rewardKeySet) {
            String key = (String) keyObj;
            Double rawPrice = (Double) rewardPrices.get(key);
            double validPrice = rawPrice != null && Double.isFinite(rawPrice) && rawPrice >= 0.0
                ? rawPrice.doubleValue()
                : Double.NaN;
            resolvedLookup.put(key, Boxing.boxDouble(validPrice));
        }
        return resolvedLookup;
    }

    private static double computeTotalRewardValue(
        VisitorRewardModel model,
        Map lookupMapAlt,
        Map rewardPrices,
        double copperAmount
    ) {
        Float coins = (Float) model.getAmount().get("Coins");
        double totalReward = coins != null ? (double) coins.floatValue() : 0.0;
        for (Object entryObj : lookupMapAlt.entrySet()) {
            Entry entry = (Entry) entryObj;
            String key = (String) entry.getKey();
            float qty = ((Number) entry.getValue()).floatValue();
            double unitPrice = ((Number) MapsKt.getValue(model.getLookupMap(), key)).doubleValue();
            if (!Double.isFinite(unitPrice)) {
                return Double.NaN;
            }
            totalReward += (double) qty * unitPrice;
        }
        if (Double.isFinite(totalReward) && copperAmount > 0.0) {
            Double copperPrice = (Double) rewardPrices.get("Copper");
            if (copperPrice != null && Double.isFinite(copperPrice) && copperPrice >= 0.0) {
                totalReward += copperAmount * copperPrice.doubleValue();
            } else {
                return Double.NaN;
            }
        }
        return totalReward;
    }

    public static void onChatReceive(VisitorMenuParser parser, ChatEvent.Receive receive) {
        VisitorRewardModel model = VisitorMenuParser.visitorRewardModel;
        if (model == null) {
            return;
        }
        String plain = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (plain.startsWith("OFFER ACCEPTED with " + model.getName() + " (")) {
            beginAcceptedRewardCapture(model);
            return;
        }
        if (!VisitorMenuParser.enabledSecondary) {
            return;
        }
        if (plain.startsWith("    ") && !StringsKt.isBlank(plain)) {
            appendCapturedRewardLine(parser, model, plain);
        } else if (StringsKt.isBlank(plain) && !model.getAmount().isEmpty()) {
            finalizeCapturedRewards(model);
        }
    }

    private static void beginAcceptedRewardCapture(VisitorRewardModel model) {
        model.setAmount(MapsKt.emptyMap());
        VisitorMenuParser.enabledSecondary = true;
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro == null) {
            return;
        }
        MacroStatsTracker sessionStats = activeMacro.getSessionStats();
        if (sessionStats == null) {
            return;
        }
        MacroStatsTracker.NamedEntry servedEntry = sessionStats.getText("Visitors Served");
        if (servedEntry != null) {
            servedEntry.applyDistance(1.0);
        }
    }

    private static void appendCapturedRewardLine(VisitorMenuParser parser, VisitorRewardModel model, String plain) {
        Pair parsed = parser.parseText(plain);
        if (parsed == null) {
            return;
        }
        String rewardName = (String) parsed.component1();
        float delta = ((Number) parsed.component2()).floatValue();
        Float existing = (Float) model.getAmount().get(rewardName);
        float base = existing != null ? existing.floatValue() : 0.0F;
        model.setAmount(MapsKt.plus(model.getAmount(), TuplesKt.to(rewardName, base + delta)));
    }

    private static void finalizeCapturedRewards(VisitorRewardModel model) {
        VisitorMenuParser.visitorRewardModel = null;
        VisitorMenuParser.enabledSecondary = false;
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro == null) {
            return;
        }
        MacroStatsTracker statsTracker = activeMacro.getSessionStats();
        if (statsTracker == null) {
            return;
        }
        for (Object entryObj : model.getLookupMapAlt().entrySet()) {
            Entry entry = (Entry) entryObj;
            String key = (String) entry.getKey();
            float qty = ((Number) entry.getValue()).floatValue();
            statsTracker.getText("Visitor Item: " + key).applyDistance((double) qty);
        }
        NebulaChatLogger.logText(
            VisitorsMacroFeature.INSTANCE.getMacroName(),
            "Received rewards from " + model.getName() + ": " + model.getAmount()
        );
        CoroutineUtils.launch(
            NebulaRuntime.getCLIENT_SCOPE(),
            new VisitorMenuParser.RewardPricingTask(model, statsTracker, null)
        );
    }

    public static void recordPricedRewardStats(VisitorRewardModel model, MacroStatsTracker statsTracker) {
        for (Object entryObj : model.getLookupMapAlt().entrySet()) {
            Entry entry = (Entry) entryObj;
            String key = (String) entry.getKey();
            float qty = ((Number) entry.getValue()).floatValue();
            Double unitPrice = (Double) model.getLookupMap().get(key);
            if (unitPrice != null && Math.abs(unitPrice.doubleValue()) <= Double.MAX_VALUE) {
                statsTracker.getText("Visitor Item Value: " + key)
                    .applyDistance(unitPrice.doubleValue() * (double) qty);
            }
        }
        double rewardTotal = model.getDistance();
        double costTotal = model.getDistanceAlt();
        if (Math.abs(rewardTotal) <= Double.MAX_VALUE && Math.abs(costTotal) <= Double.MAX_VALUE) {
            statsTracker.getText("Visitor Profit").applyDistance(rewardTotal - costTotal);
        } else {
            statsTracker.getText("Unpriced Visitor Offers").applyDistance(1.0);
            NebulaChatLogger.logText(
                VisitorsMacroFeature.INSTANCE.getMacroName(),
                "Unpriced offer from " + model.getName() + ": item cost=" + costTotal + ", reward value=" + rewardTotal
            );
        }
    }
}
