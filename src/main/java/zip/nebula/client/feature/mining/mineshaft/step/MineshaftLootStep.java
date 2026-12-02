package zip.nebula.client.feature.mining.mineshaft.step;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.core.MiningPositionHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftDrillHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftNavigationHelper;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftCorpseFilter;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftCorpseKeySelector;
import zip.nebula.client.feature.mining.mineshaft.corpse.SeenCorpse;
import zip.nebula.client.feature.mining.mineshaft.corpse.TabCorpse;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftLeapPlanner;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftStopWalker;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftTargetPlanner;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftTourStop;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftWalkPlanner;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftObjectiveKind;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunCounters;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
import zip.nebula.client.feature.miningqol.core.CorpseEntry;
import zip.nebula.client.feature.miningqol.core.FrozenCorpseTier;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.grid.BlockPassabilityGrid;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

@SuppressWarnings({"rawtypes", "unchecked"})
public final class MineshaftLootStep extends AbstractMineshaftStep {

    public final Set entries;
    public final boolean enabled;
    public final Function0 callback;
    public final MineshaftNavigationHelper noLeaps;
    public final MineshaftTargetPlanner mineshaftTargetPlanner;
    public ShaftPoint entry;
    public Vec3 position;
    public final HashSet trackedSet;
    public RotationHandle secondaryEntry;
    public boolean secondaryEnabled;
    public int count;
    public Long timestamp;
    public boolean altEnabled;
    public final Runnable task;
    public Long secondaryTimestamp;
    public Double amount;
    public Long altTimestamp;
    public BlockPos blockPos;
    public String text;
    public Long fallbackTimestamp;
    public final MineshaftDrillHelper noDrillOn;
    public long extraTimestamp;
    public final MineshaftWalkPlanner mineshaftWalkPlanner;
    public final MineshaftStopWalker mineshaftStopWalker;
    public boolean fallbackEnabled;
    public boolean extraEnabled;
    public Vec3 secondaryPosition;
    public Long auxTimestamp;
    public int secondaryCount;
    public final HashSet secondaryTrackedSet;
    public MineshaftFetchKeysStep mineshaftFetchKeys;
    public final BlockPassabilityGrid altEntry;
    public Pair pair;

    public MineshaftLootStep(MineshaftRunState mineshaftRunState, Set entries2, boolean enabled2, Function0 callback2) {
        super(mineshaftRunState);
        this.entries = entries2;
        this.enabled = enabled2;
        this.callback = callback2;
        this.noLeaps = new MineshaftNavigationHelper(new MineshaftLeapPlanner(this, "Loot"));
        this.mineshaftTargetPlanner = MineshaftTargetPlanner.COMPANION.resolveMineshaftTarget(mineshaftRunState);
        this.trackedSet = new HashSet();
        this.task = () -> MineshaftLootStep.updateAltEnabled(this);
        this.noDrillOn = new MineshaftDrillHelper("Loot");
        this.mineshaftWalkPlanner = new MineshaftWalkPlanner();
        this.mineshaftStopWalker = this.callback == null ? new MineshaftStopWalker(this, "Loot") : null;
        this.secondaryTrackedSet = new HashSet();
        this.altEntry = MiningPositionHelper.createBlockExclusionPredicate(
                () -> MineshaftLootStep.resolveEntryAlt(this, mineshaftRunState));
    }

    public MineshaftLootStep(
            MineshaftRunState mineshaftRunState,
            Set set,
            boolean flag,
            Function0 action,
            int idx,
            DefaultConstructorMarker defaultMarker) {
        this(mineshaftRunState, set, flag, (idx & 8) != 0 ? null : action);
    }

    public MineshaftLootStep(MineshaftRunState mineshaftRunState, Set set, boolean flag) {
        this(mineshaftRunState, set, flag, null, 8, null);
    }

    @Override
    public Boolean canClickHitResult(HitResult hitResult) {
        if (this.pair != null) {
            MineshaftDrillStep drillStep = (MineshaftDrillStep) this.pair.getSecond();
            if (drillStep != null) {
                Boolean drillClick = drillStep.canClickHitResult(hitResult);
                if (drillClick != null) {
                    return drillClick;
                }
            }
        }
        Boolean helperClick = this.noDrillOn.resolveFlagForHitResult(hitResult);
        if (helperClick != null) {
            return helperClick;
        }
        return this.mineshaftStopWalker != null ? this.mineshaftStopWalker.resolveNoDrill(hitResult) : null;
    }

    @Override
    public void resetTask() {
        this.secondaryEnabled = false;
        this.timestamp = null;
        this.altEnabled = false;
        this.fallbackTimestamp = null;
        this.altTimestamp = null;
        this.blockPos = null;
        this.text = null;
    }

    @Override
    public MineshaftStepOutcome tickTask() {
        ShaftFacts shaftFactsAlt = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
        long tick = shaftFactsAlt.getTick();
        this.updateEntry();
        if (this.mineshaftFetchKeys != null) {
            return this.resolveMineshaftFetch(this.mineshaftFetchKeys);
        }
        if (this.noDrillOn.hasBlockPos()) {
            return MineshaftLootNavigationHelper.tickActiveBlockDrill(this);
        }
        if (this.text != null) {
            return this.skipWithReason(this.text);
        }
        if (this.blockPos != null && MinecraftAccessor.getPlayer().blockPosition().distManhattan(this.blockPos) > 1) {
            this.blockPos = null;
        }
        this.processMineshaftLoot();
        this.processEntry(shaftFactsAlt);
        return this.tickTargetSelectionAndExecution(shaftFactsAlt, tick);
    }

    private MineshaftStepOutcome tickTargetSelectionAndExecution(ShaftFacts shaftFactsAlt, long tick) {
        List eligibleCorpses = MineshaftCorpseFilter.resolveItems(
                this.entries,
                this.getMineshaftContext(),
                shaftFactsAlt);
        MineshaftTourStop tourStop = this.callback == null
                ? this.resolveLoot(eligibleCorpses)
                : (MineshaftTourStop) this.callback.invoke();
        MineshaftStepOutcome stopOutcome = this.resolveMineshaftStop(eligibleCorpses, tourStop);
        if (stopOutcome != null) {
            return stopOutcome;
        }
        CorpseEntry selectedCorpse = this.resolveEntry(eligibleCorpses, tourStop);
        if (selectedCorpse == null && tourStop != null && tourStop.getKind() == MineshaftObjectiveKind.FOSSILS) {
            return this.resolvePair(tourStop);
        }
        this.updatePair();
        if (selectedCorpse != null) {
            return MineshaftLootNavigationHelper.tickApproachCorpse(this, selectedCorpse, tick);
        }
        if (!eligibleCorpses.isEmpty()) {
            return MineshaftStepOutcome.RUNNING;
        }
        ShaftPoint candidateSpot = this.resolveEntriesSecondary(shaftFactsAlt);
        if (candidateSpot != null) {
            return MineshaftLootNavigationHelper.tickExploreCandidateSpot(this, candidateSpot, tick);
        }
        MineshaftFetchKeysStep fetchStep = this.resolveEntries(shaftFactsAlt);
        return fetchStep != null ? this.resolveMineshaftFetch(fetchStep) : MineshaftStepOutcome.DONE;
    }

    @Override
    public void stopTask() {
        this.updatePair();
        if (this.mineshaftFetchKeys != null) {
            this.mineshaftFetchKeys.stopTask();
        }
        this.mineshaftFetchKeys = null;
        this.resetInteractionAndNavigation();
        this.mineshaftWalkPlanner.updateActiveJob();
        this.noDrillOn.updateState();
        if (this.mineshaftStopWalker != null) {
            this.mineshaftStopWalker.updateNoLeaps();
        }
    }

    private CorpseEntry resolveEntry(List corpses, MineshaftTourStop tourStop) {
        if (corpses.isEmpty()) {
            return null;
        }
        CorpseEntry retained = this.findRetainedCorpseEntry(corpses);
        CorpseEntry chosen = retained != null
                ? retained
                : this.mineshaftTargetPlanner.resolveEntry(corpses, tourStop);
        if (chosen == null) {
            return null;
        }
        this.updateEntry(chosen.getGridCell(), "the " + chosen.getCorpseType().getLabel() + " corpse");
        return chosen;
    }

    private CorpseEntry findRetainedCorpseEntry(List corpses) {
        boolean busyWithCurrent = this.secondaryEnabled
                || this.secondaryTimestamp != null
                || this.mineshaftWalkPlanner.isAltEntry();
        if (!busyWithCurrent) {
            return null;
        }
        for (Object item : corpses) {
            CorpseEntry corpseEntry = (CorpseEntry) item;
            if (Objects.equals(corpseEntry.getGridCell(), this.entry)) {
                return corpseEntry;
            }
        }
        return null;
    }

    private MineshaftTourStop resolveLoot(List corpses) {
        return this.mineshaftTargetPlanner.resolveSecondaryEntries(this.resolveMineshaftTarget(corpses), "Loot");
    }

    private List resolveMineshaftTarget(List corpses) {
        List corpseStops = new ArrayList(CollectionsKt.collectionSizeOrDefault(corpses, 10));
        for (Object item : corpses) {
            corpseStops.add(this.mineshaftTargetPlanner.resolveCorpse((CorpseEntry) item));
        }
        List extraStops = this.enabled ? this.mineshaftTargetPlanner.getItems() : CollectionsKt.emptyList();
        return CollectionsKt.plus(corpseStops, extraStops);
    }

    private MineshaftStepOutcome resolveMineshaftStop(List corpses, MineshaftTourStop tourStop) {
        MineshaftStopWalker walker = this.mineshaftStopWalker;
        if (walker == null) {
            return null;
        }
        if (tourStop == null || this.mineshaftTargetPlanner.isEnabled() || walker.isAltPosition()) {
            if (walker.isAltEntry()) {
                walker.updateNoLeaps();
            }
            return null;
        }
        this.updatePair();
        this.resetInteractionAndNavigation();
        List tourStops = this.resolveMineshaftTarget(corpses);
        List spots = new ArrayList(CollectionsKt.collectionSizeOrDefault(tourStops, 10));
        for (Object item : tourStops) {
            spots.add(((MineshaftTourStop) item).getSpot());
        }
        return switch (walker.resolveEntry(spots)) {
            case WORKING -> MineshaftStepOutcome.RUNNING;
            case OUT -> {
                this.mineshaftTargetPlanner.updateEntry();
                yield MineshaftStepOutcome.RUNNING;
            }
            case FAILED -> null;
        };
    }

    private MineshaftStepOutcome resolvePair(MineshaftTourStop tourStop) {
        MineshaftDrillStep drillStep = this.getOrStartFossilDrillStep(tourStop);
        if (drillStep.tickTask() == MineshaftStepOutcome.RUNNING) {
            return MineshaftStepOutcome.RUNNING;
        }
        this.updatePair();
        this.mineshaftTargetPlanner.setItems(tourStop);
        NebulaChatLogger.logText(
                "Mineshaft",
                "Loot: left " + this.mineshaftTargetPlanner.resolveFossils(tourStop)
                        + ", " + drillStep.getStatusReason());
        return MineshaftStepOutcome.RUNNING;
    }

    private MineshaftDrillStep getOrStartFossilDrillStep(MineshaftTourStop tourStop) {
        if (this.pair != null && Objects.equals(this.pair.getFirst(), tourStop.getId())) {
            MineshaftDrillStep existing = (MineshaftDrillStep) this.pair.getSecond();
            if (existing != null) {
                return existing;
            }
        }
        MineshaftDrillStep created = new MineshaftDrillStep(
                this.getMineshaftContext(),
                this.mineshaftTargetPlanner.resolveItems(tourStop));
        this.updatePair();
        this.clearCurrentTarget();
        created.resetTask();
        this.pair = TuplesKt.to(tourStop.getId(), created);
        NebulaChatLogger.logText(
                "Mineshaft",
                "Loot: mining " + this.mineshaftTargetPlanner.resolveFossils(tourStop));
        return created;
    }

    private void updatePair() {
        if (this.pair != null) {
            MineshaftDrillStep activeDrill = (MineshaftDrillStep) this.pair.getSecond();
            if (activeDrill != null) {
                activeDrill.stopTask();
            }
        }
        this.pair = null;
    }

    private void updateEntry() {
        ShaftPoint currentTarget = this.entry;
        if (currentTarget == null || this.secondaryTimestamp == null) {
            return;
        }
        CorpseEntry matched = this.findDetectedCorpseAtCell(currentTarget);
        if (matched == null || !matched.isLooted()) {
            return;
        }
        if (!MineshaftCorpseKeySelector.INSTANCE.getLookupMap().containsKey(matched.getCorpseType())) {
            return;
        }
        if (this.getMineshaftContext().getCorpseInventoryTracker().getTrackedSet().add(currentTarget)) {
            BiFunction sumFn = (arg, obj3) -> MineshaftLootStep.resolveCount(
                    (objVal, obj2) -> KotlinReflectBridge.unboxInt(objVal) + KotlinReflectBridge.unboxInt(obj2),
                    arg,
                    obj3);
            this.getMineshaftContext()
                    .getCorpseInventoryTracker()
                    .getSecondaryEntriesMap()
                    .merge(matched.getCorpseType(), 1, sumFn);
        }
    }

    private CorpseEntry findDetectedCorpseAtCell(ShaftPoint cell) {
        for (Object item : MineshaftCorpseDetector.INSTANCE.getItems()) {
            CorpseEntry corpseEntry = (CorpseEntry) item;
            if (Objects.equals(corpseEntry.getGridCell(), cell)) {
                return corpseEntry;
            }
        }
        return null;
    }

    private void processEntry(ShaftFacts shaftFacts) {
        for (FrozenCorpseTier tier : (Iterable<FrozenCorpseTier>) this.entries) {
            if (MineshaftCorpseKeySelector.INSTANCE.canHandleShaftFacts(shaftFacts, tier)
                    || shaftFacts.countCorpsesOfType(tier) == 0
                    || !this.secondaryTrackedSet.add(tier)) {
                continue;
            }
            boolean canFetchLater = MineshaftCorpseKeySelector.INSTANCE.canHandleShaftFactsPrimary(shaftFacts, tier)
                    && !this.getMineshaftContext().getCorpseInventoryTracker().getFallbackEntriesMap().containsKey(tier);
            String suffix = canFetchLater ? ", taken from storage once only key corpses are left" : "";
            Object keyName = MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary().get(tier);
            NebulaChatLogger.logText(
                    "Mineshaft",
                    "Loot: the " + tier.getLabel() + " corpses wait, no " + keyName + " in the inventory" + suffix);
        }
    }

    private MineshaftFetchKeysStep resolveEntries(ShaftFacts shaftFacts) {
        List fetchableTiers = new ArrayList();
        for (Object item : this.entries) {
            FrozenCorpseTier tier = (FrozenCorpseTier) item;
            boolean needsFetch = !MineshaftCorpseKeySelector.INSTANCE.canHandleShaftFacts(shaftFacts, tier)
                    && MineshaftCorpseKeySelector.INSTANCE.canHandleShaftFactsPrimary(shaftFacts, tier)
                    && !this.getMineshaftContext().getCorpseInventoryTracker().getFallbackEntriesMap().containsKey(tier);
            if (needsFetch) {
                fetchableTiers.add(tier);
            }
        }
        Set tierSet = CollectionsKt.toSet(fetchableTiers);
        if (tierSet.isEmpty()) {
            return null;
        }
        this.resetInteractionAndNavigation();
        MineshaftFetchKeysStep step = new MineshaftFetchKeysStep(this.getMineshaftContext(), tierSet, "Loot");
        step.resetTask();
        this.mineshaftFetchKeys = step;
        return step;
    }

    private MineshaftStepOutcome resolveMineshaftFetch(MineshaftFetchKeysStep fetchStep) {
        if (fetchStep.tickTask() == MineshaftStepOutcome.RUNNING) {
            return MineshaftStepOutcome.RUNNING;
        }
        this.mineshaftFetchKeys = null;
        this.secondaryTrackedSet.clear();
        return MineshaftStepOutcome.RUNNING;
    }

    private ShaftPoint resolveEntriesSecondary(ShaftFacts shaftFacts) {
        int unseenCorpseCount = this.countUnseenTabCorpses(shaftFacts);
        if (unseenCorpseCount <= 0) {
            return null;
        }
        ShaftPoint chosen = this.selectBestCandidateSpot(shaftFacts.getCandidateSpots(), shaftFacts.getPlayer());
        if (chosen == null) {
            return null;
        }
        this.updateEntry(chosen, "the corpse spot");
        return chosen;
    }

    private int countUnseenTabCorpses(ShaftFacts shaftFacts) {
        int totalUnseen = 0;
        for (Object item : this.entries) {
            FrozenCorpseTier tier = (FrozenCorpseTier) item;
            if (MineshaftCorpseKeySelector.INSTANCE.canHandleShaftFacts(shaftFacts, tier)) {
                int tabCount = countTabCorpsesOfTier(shaftFacts.getTabCorpses(), tier);
                int seenCount = countSeenCorpsesOfTier(shaftFacts.getCorpses(), tier);
                totalUnseen += Math.max(0, tabCount - seenCount);
            }
        }
        return totalUnseen;
    }

    private static int countTabCorpsesOfTier(Iterable tabCorpses, FrozenCorpseTier tier) {
        if (tabCorpses instanceof Collection col && col.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (Object item : tabCorpses) {
            if (((TabCorpse) item).getType() == tier && ++count < 0) {
                CollectionsKt.throwCountOverflow();
            }
        }
        return count;
    }

    private static int countSeenCorpsesOfTier(Iterable seenCorpses, FrozenCorpseTier tier) {
        if (seenCorpses instanceof Collection col && col.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (Object item : seenCorpses) {
            if (((SeenCorpse) item).getType() == tier && ++count < 0) {
                CollectionsKt.throwCountOverflow();
            }
        }
        return count;
    }

    private ShaftPoint selectBestCandidateSpot(List<ShaftPoint> candidateSpots, ShaftPoint playerSpot) {
        for (ShaftPoint spot : candidateSpots) {
            if (Objects.equals(spot, this.entry)) {
                return spot;
            }
        }
        ShaftPoint nearest = null;
        double bestDist = Double.POSITIVE_INFINITY;
        for (ShaftPoint spot : candidateSpots) {
            double dist = spot.distanceTo(playerSpot);
            if (nearest == null || Double.compare(bestDist, dist) > 0) {
                nearest = spot;
                bestDist = dist;
            }
        }
        return nearest;
    }

    private void updateEntry(ShaftPoint shaftPoint, String label) {
        if (Objects.equals(shaftPoint, this.entry)) {
            return;
        }
        this.resetInteractionAndNavigation();
        if (this.entry != null) {
            this.getMineshaftContext().getOrCreateCorpseAttempt(this.entry).setTimestamp(null);
        }
        this.entry = shaftPoint;
        this.position = null;
        this.trackedSet.clear();
        this.secondaryTimestamp = null;
        this.extraTimestamp = 0L;
        this.mineshaftWalkPlanner.updateActiveJob();
        this.extraEnabled = false;
        this.auxTimestamp = null;
        this.getMineshaftContext().getOrCreateCorpseAttempt(shaftPoint);
        NebulaChatLogger.logText("Mineshaft", "Loot: going to " + label + " at " + this.formatShaftPoint(shaftPoint));
    }

    void enterInteractionReadyState() {
        this.noLeaps.updateStatePrimary();
        this.secondaryEnabled = true;
        this.count = 0;
        this.timestamp = null;
        this.altEnabled = false;
    }

    private void processMineshaftLoot() {
        for (CorpseEntry corpse : (Iterable<CorpseEntry>) MineshaftCorpseDetector.INSTANCE.getItems()) {
            if (!this.entries.contains(corpse.getCorpseType()) || corpse.isLooted()) {
                continue;
            }
            MineshaftRunCounters counters = (MineshaftRunCounters) this.getMineshaftContext()
                    .getCorpseAttemptMap()
                    .get(corpse.getGridCell());
            if (counters == null) {
                if (!corpse.isKeyRefused()) {
                    continue;
                }
                counters = this.getMineshaftContext().getOrCreateCorpseAttempt(corpse.getGridCell());
            }
            if (!counters.isEnabled()) {
                String giveUpReason = resolveCorpseGiveUpReason(corpse, counters);
                if (giveUpReason != null) {
                    this.giveUpCorpse(corpse.getGridCell(), giveUpReason);
                }
            }
        }
    }

    private static String resolveCorpseGiveUpReason(CorpseEntry corpse, MineshaftRunCounters counters) {
        if (corpse.isKeyRefused()) {
            return "the key was refused";
        }
        if (counters.getCount() >= 3) {
            return "3 walks failed";
        }
        if (counters.getSecondaryCount() >= 8) {
            return "8 returns to its cell";
        }
        return counters.getAltCount() >= 6 ? "6 cells tried" : null;
    }

    MineshaftStepOutcome giveUpCorpse(ShaftPoint shaftPoint, String reason) {
        this.getMineshaftContext().getOrCreateCorpseAttempt(shaftPoint).setEnabled(true);
        NebulaChatLogger.logText(
                "Mineshaft",
                "Loot: gave up on the corpse at " + this.formatShaftPoint(shaftPoint) + ", " + reason);
        if (Objects.equals(shaftPoint, this.entry)) {
            this.clearCurrentTarget();
        }
        return MineshaftStepOutcome.RUNNING;
    }

    MineshaftStepOutcome dismissCandidateSpot(ShaftPoint shaftPoint, String reason) {
        MineshaftCorpseDetector.INSTANCE.handleMineshaft(shaftPoint, reason);
        this.clearCurrentTarget();
        return MineshaftStepOutcome.RUNNING;
    }

    private void clearCurrentTarget() {
        this.resetInteractionAndNavigation();
        this.entry = null;
    }

    void resetInteractionAndNavigation() {
        this.cancelWaitCondition();
        this.noLeaps.updateStatePrimary();
        if (this.secondaryEntry != null) {
            this.secondaryEntry.processTarget();
        }
        this.secondaryEntry = null;
        this.secondaryEnabled = false;
        this.secondaryTimestamp = null;
        this.timestamp = null;
        this.altEnabled = false;
        this.fallbackTimestamp = null;
    }

    AABB makeArmorStandBounds(Vec3 vec) {
        return EntityTypes.ARMOR_STAND.getDimensions().makeBoundingBox(vec);
    }

    String formatShaftPoint(ShaftPoint shaftPoint) {
        if (shaftPoint == null) {
            return "?";
        }
        String formatted = BlockPos.containing(shaftPoint.getX(), shaftPoint.getY(), shaftPoint.getZ()).toShortString();
        return formatted != null ? formatted : "?";
    }

    public static final void updateAltEnabled(MineshaftLootStep mineshaftLootStep) {
        mineshaftLootStep.altEnabled = true;
    }

    public static final Set resolveEntryAlt(MineshaftLootStep mineshaftLootStep, MineshaftRunState mineshaftRunState) {
        ShaftPoint currentEntry = mineshaftLootStep.entry;
        if (currentEntry == null) {
            return null;
        }
        MineshaftRunCounters counters = (MineshaftRunCounters) mineshaftRunState.getCorpseAttemptMap().get(currentEntry);
        return counters != null ? counters.getTrackedSet() : null;
    }

    public static final Integer resolveCount(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final boolean canHandleArmorStand(ArmorStand armorStand, HitResult hitResult) {
        return hitResult instanceof EntityHitResult entityHit && entityHit.getEntity() == armorStand;
    }

    public static final Unit resolveSecondaryTimestamp(MineshaftLootStep mineshaftLootStep, long longVal) {
        mineshaftLootStep.secondaryTimestamp = longVal;
        mineshaftLootStep.count = 0;
        return Unit.INSTANCE;
    }
}
