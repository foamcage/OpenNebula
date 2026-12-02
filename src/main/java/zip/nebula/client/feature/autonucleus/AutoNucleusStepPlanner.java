package zip.nebula.client.feature.autonucleus;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.IntRange;
import kotlin.text.StringsKt;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.autonucleus.crystal.CrystalAcquisitionState;
import zip.nebula.client.feature.autonucleus.crystal.CrystalPlacementTracker;
import zip.nebula.client.feature.autonucleus.crystal.CrystalZoneState;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStage;
import zip.nebula.client.feature.autonucleus.setup.NucleusAcquireItemStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusInteractionHelper;
import zip.nebula.client.feature.autonucleus.setup.NucleusItemHelper;
import zip.nebula.client.feature.autonucleus.setup.NucleusLeg;
import zip.nebula.client.feature.autonucleus.setup.NucleusPathWalkStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusRouteSource;
import zip.nebula.client.feature.autonucleus.setup.NucleusRouteValidator;
import zip.nebula.client.feature.autonucleus.setup.NucleusRunSettings;
import zip.nebula.client.feature.autonucleus.setup.NucleusSlotQueue;
import zip.nebula.client.feature.autonucleus.setup.NucleusTargetWalkStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusTaskStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusTravelMode;
import zip.nebula.client.feature.autonucleus.setup.NucleusWaypointRole;
import zip.nebula.client.feature.autonucleus.setup.ZoneSpot;
import zip.nebula.client.feature.autonucleus.temple.JungleTempleController;
import zip.nebula.client.feature.autonucleus.temple.TempleSkipController;
import zip.nebula.client.skyblock.item.ArrowQuiverRefillTask;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class AutoNucleusStepPlanner {

    private AutoNucleusStepPlanner() {
    }

    static String validateRunReadiness(AutoNucleusFeature feature, NucleusRouteValidator validator) {
        if (!CrystalPlacementTracker.INSTANCE.isSecondaryActive()) {
            return "Show the Crystals widget in your tab list (/widgets), it tells which crystals are done.";
        }
        List<CrystalZoneState> missingZones = collectMissingCrystalZones(validator);
        List<NucleusCrystalStage> missingStages = extractStages(missingZones);
        List missingSupplies = NucleusItemHelper.INSTANCE.resolveItems(
            missingStages,
            feature.isBuySuppliesEnabled(),
            feature.isHuntForToolsEnabled(),
            feature.isSuppliesFromStorageEnabled()
        );
        if (!missingSupplies.isEmpty()) {
            return "Missing " + KotlinStdlib.joinToString(missingSupplies, null, null, null, 0, null, null, 63) + ".";
        }
        if (feature.isWitherCloakEnabled()
            && missingStages.contains(NucleusCrystalStage.KHAZAD_DUM)
            && SkyBlockMenuHelper.INSTANCE.resolveCount("WITHER_CLOAK", true) == 0) {
            return "Use Wither Cloak is on, but there's no Wither Cloak Sword in your inventory.";
        }
        if (feature.getTempleSkip() && missingStages.contains(NucleusCrystalStage.JUNGLE_TEMPLE)) {
            String missingSkipTool = TempleSkipController.INSTANCE.getText();
            if (missingSkipTool != null) {
                return "Temple Skip is on, but there's no " + missingSkipTool + " in your inventory.";
            }
        }
        return validateFreeInventorySlots(feature, missingStages);
    }

    private static String validateFreeInventorySlots(AutoNucleusFeature feature, List<NucleusCrystalStage> missingStages) {
        int supplySlotsNeeded = feature.isBuySuppliesEnabled() ? countMissingSupplyKinds(missingStages) : 0;
        int keeperToolSlotsNeeded = missingStages.contains(NucleusCrystalStage.MINES_OF_DIVAN)
            ? NucleusItemHelper.INSTANCE.getItems().size()
            : 0;
        int totalNeeded = supplySlotsNeeded + keeperToolSlotsNeeded;
        int freeSlots = SkyBlockMenuHelper.INSTANCE.getCountSecondary();
        if (freeSlots < totalNeeded) {
            return "Only " + freeSlots + " free inventory slots, the run needs " + totalNeeded
                + ": " + supplySlotsNeeded + " for supplies, " + keeperToolSlotsNeeded + " for the keepers' tools.";
        }
        return null;
    }

    private static int countMissingSupplyKinds(List<NucleusCrystalStage> missingStages) {
        Iterable requiredKinds = NucleusItemHelper.INSTANCE.resolveItems(missingStages);
        if (requiredKinds instanceof Collection && ((Collection) requiredKinds).isEmpty()) {
            return 0;
        }
        int missing = 0;
        for (Object item : requiredKinds) {
            NucleusItemHelper.EggKind eggKind = (NucleusItemHelper.EggKind) item;
            if (SkyBlockMenuHelper.INSTANCE.resolveCount(eggKind.getText(), true) == 0 && ++missing < 0) {
                CollectionsKt.throwCountOverflow();
            }
        }
        return missing;
    }

    static List<CrystalZoneState> collectMissingCrystalZones(NucleusRouteValidator validator) {
        List<CrystalZoneState> missing = new ArrayList<>();
        for (Object item : validator.getStateList()) {
            CrystalZoneState zoneState = (CrystalZoneState) item;
            CrystalAcquisitionState state = CrystalPlacementTracker.INSTANCE.computeSecondaryEntries(
                zoneState.getZone().getLabelPrimary()
            );
            if (state == CrystalAcquisitionState.NOT_FOUND) {
                missing.add(zoneState);
            }
        }
        return missing;
    }

    private static List<NucleusCrystalStage> extractStages(List<CrystalZoneState> zones) {
        List<NucleusCrystalStage> stages = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(zones, 10));
        for (CrystalZoneState zone : zones) {
            stages.add(zone.getZone());
        }
        return stages;
    }

    static void startRun(AutoNucleusFeature feature, NucleusRouteValidator validator) {
        String validationError = validateRunReadiness(feature, validator);
        if (validationError != null) {
            feature.abortRunWithReason(validationError);
            return;
        }
        AutoNucleusFeature.fallbackEntry = AutoNucleusFeature.Stage.RUN;
        AutoNucleusFeature.active = false;
        AutoNucleusFeature.secondaryActive = false;
        NucleusInteractionHelper.setIsInteractionActive(false);
        boolean restartingFromNucleus = AutoNucleusFeature.altActive;
        AutoNucleusFeature.altActive = false;
        if (AutoNucleusFeature.fallbackTimestamp == 0L) {
            AutoNucleusFeature.fallbackTimestamp = System.currentTimeMillis();
        }

        NucleusRunSettings runSettings = buildRunSettings(feature);
        List<CrystalZoneState> missingZones = collectMissingCrystalZones(validator);
        logRunHeader(feature, missingZones, runSettings);
        NucleusSlotQueue.INSTANCE.setAutoNucleus("Run start");

        List<NucleusTaskStep> plannedSteps = buildPlannedSteps(
            feature,
            validator,
            missingZones,
            runSettings,
            restartingFromNucleus
        );
        enqueuePlannedSteps(feature, plannedSteps);
    }

    private static void enqueuePlannedSteps(AutoNucleusFeature feature, List<NucleusTaskStep> plannedSteps) {
        NebulaChatLogger.logText(
            feature.getMacroName(),
            "Steps: " + KotlinStdlib.joinToString(
                plannedSteps,
                null,
                null,
                null,
                0,
                null,
                (Function1) step -> AutoNucleusFeature.resolveTextExtra((NucleusTaskStep) step),
                31
            )
        );
        AutoNucleusFeature.idle.processItems(
            plannedSteps,
            (Function0) () -> completePlannedRun(feature),
            (Function1) reason -> failPlannedRun(feature, (String) reason)
        );
    }

    private static kotlin.Unit completePlannedRun(AutoNucleusFeature feature) {
        AutoNucleusFeature.updateAutoNucleus(feature);
        return kotlin.Unit.INSTANCE;
    }

    private static kotlin.Unit failPlannedRun(AutoNucleusFeature feature, String reason) {
        AutoNucleusFeature.updateAutoNucleus(feature, reason);
        return kotlin.Unit.INSTANCE;
    }

    private static NucleusRunSettings buildRunSettings(AutoNucleusFeature feature) {
        Double maxSupplyPrice = feature.isBuySuppliesEnabled()
            ? feature.getMaxSupplyPriceValue() * 1000000.0
            : null;
        ArrowQuiverRefillTask.Settings quiverSettings = feature.isAutoRefillArrowsEnabled()
            ? new ArrowQuiverRefillTask.Settings(
                ArrowQuiverRefillTask.INSTANCE.resolveFlintOptionForCount(feature.getArrowTypeValue()),
                feature.isArrowMaterialsFromSacksEnabled()
            )
            : null;
        return new NucleusRunSettings(
            feature.getBowSlotValue() - 1,
            feature.getBalLoadoutValue(),
            feature.getMainLoadoutValue(),
            feature.getPlacingLoadoutValue(),
            maxSupplyPrice,
            feature.getSupplyAmountValue(),
            feature.isHuntForToolsEnabled(),
            feature.isWitherCloakEnabled(),
            quiverSettings,
            feature.getTempleSkip()
        );
    }

    private static void logRunHeader(
        AutoNucleusFeature feature,
        List<CrystalZoneState> missingZones,
        NucleusRunSettings runSettings
    ) {
        CharSequence zonesSummary = KotlinStdlib.joinToString(
            missingZones,
            null,
            null,
            null,
            0,
            null,
            (Function1) zone -> AutoNucleusFeature.resolveTextAlt((CrystalZoneState) zone),
            31
        );
        CharSequence zonesDescription = zonesSummary.length() == 0 ? "placing only" : zonesSummary;
        String travelText = NucleusSlotQueue.INSTANCE.resolveWalk(feature.getTravelConfig());
        NebulaChatLogger.logText(
            feature.getMacroName(),
            "Run: " + zonesDescription
                + ", settings bow slot " + feature.getBowSlotValue()
                + ", Bal loadout " + runSettings.getBalLoadout()
                + ", main loadout " + runSettings.getMainLoadout()
                + ", placing loadout " + runSettings.getPlacingLoadout()
                + ", travel " + travelText
        );
    }

    private static List<NucleusTaskStep> buildPlannedSteps(
        AutoNucleusFeature feature,
        NucleusRouteValidator validator,
        List<CrystalZoneState> missingZones,
        NucleusRunSettings runSettings,
        boolean restartingFromNucleus
    ) {
        CrystalZoneState immediateMinesZone = restartingFromNucleus ? null : findImmediateMinesOfDivan(missingZones);
        Function1 shouldVisitZone = zone -> AutoNucleusFeature.matchesItems(
            missingZones,
            immediateMinesZone,
            (CrystalZoneState) zone
        );
        List<Integer> scheduledZoneIndices = collectScheduledZoneIndices(validator, shouldVisitZone);
        Integer khazadResumeAfterIndex = findKhazadDumResumeIndex(validator, scheduledZoneIndices);

        ObjectRef khazadRetryBuilderRef = new ObjectRef();
        List stepBuilder = CollectionsKt.createListBuilder();
        appendPreparationSteps(stepBuilder, feature, validator, missingZones, runSettings, immediateMinesZone, restartingFromNucleus);
        appendScheduledZoneSteps(
            stepBuilder,
            feature,
            validator,
            runSettings,
            shouldVisitZone,
            khazadResumeAfterIndex,
            khazadRetryBuilderRef
        );
        appendReturnToNucleusSteps(stepBuilder, feature, validator, shouldVisitZone, scheduledZoneIndices, khazadResumeAfterIndex);
        stepBuilder.add(new NucleusTargetWalkStep(
            "Placing the crystals",
            (Function0) () -> AutoNucleusFeature.resolveItemsAlt(runSettings)
        ));
        return CollectionsKt.build(stepBuilder);
    }

    private static CrystalZoneState findImmediateMinesOfDivan(List<CrystalZoneState> missingZones) {
        for (CrystalZoneState zoneState : missingZones) {
            if (zoneState.getZone() == NucleusCrystalStage.MINES_OF_DIVAN
                && StringsKt.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), zoneState.getZone().getLabel(), true)) {
                return zoneState;
            }
        }
        return null;
    }

    private static List<Integer> collectScheduledZoneIndices(NucleusRouteValidator validator, Function1 shouldVisitZone) {
        List<Integer> scheduledIndices = new ArrayList<>();
        for (Object indexObj : CollectionsKt.getIndices(validator.getStateList())) {
            int zoneIndex = ((Number) indexObj).intValue();
            if ((Boolean) shouldVisitZone.invoke(validator.getStateList().get(zoneIndex))) {
                scheduledIndices.add(zoneIndex);
            }
        }
        return scheduledIndices;
    }

    private static Integer findKhazadDumResumeIndex(NucleusRouteValidator validator, List<Integer> scheduledIndices) {
        int khazadPosition = -1;
        for (int pos = 0; pos < scheduledIndices.size(); pos++) {
            int zoneIndex = scheduledIndices.get(pos);
            CrystalZoneState zoneState = (CrystalZoneState) validator.getStateList().get(zoneIndex);
            if (zoneState.getZone() == NucleusCrystalStage.KHAZAD_DUM) {
                khazadPosition = pos;
                break;
            }
        }
        int lastScheduledPos = CollectionsKt.getLastIndex(scheduledIndices);
        if (khazadPosition < 0 || khazadPosition == lastScheduledPos) {
            return null;
        }
        Iterator rangeIterator = new IntRange(khazadPosition + 1, lastScheduledPos).iterator();
        int chosenPos;
        do {
            if (!rangeIterator.hasNext()) {
                throw new NoSuchElementException("Collection contains no element matching the predicate.");
            }
            chosenPos = ((IntIterator) rangeIterator).nextInt();
        } while (chosenPos != lastScheduledPos
            && validator.resolveLegForCount(scheduledIndices.get(chosenPos + 1)).getStart() != NucleusTravelMode.NUCLEUS);
        return scheduledIndices.get(chosenPos);
    }

    private static void appendPreparationSteps(
        List stepBuilder,
        AutoNucleusFeature feature,
        NucleusRouteValidator validator,
        List<CrystalZoneState> missingZones,
        NucleusRunSettings runSettings,
        CrystalZoneState immediateMinesZone,
        boolean restartingFromNucleus
    ) {
        if (restartingFromNucleus) {
            stepBuilder.add(new AutoNucleusSteps.WarpToNucleusStep());
        }
        if (feature.isSuppliesFromStorageEnabled()) {
            List<NucleusCrystalStage> missingStages = extractStages(missingZones);
            List storageRequests = NucleusItemHelper.INSTANCE.resolveItems(missingStages, feature.isHuntForToolsEnabled());
            stepBuilder.add(new AutoNucleusSteps.NucleusStorageRestockStep(storageRequests));
        }
        Double maxSupplyPrice = runSettings.getMaxSupplyPrice();
        if (maxSupplyPrice != null) {
            double priceCap = maxSupplyPrice.doubleValue();
            List<NucleusCrystalStage> missingStages = extractStages(missingZones);
            for (Object item : NucleusItemHelper.INSTANCE.resolveItems(missingStages)) {
                NucleusItemHelper.EggKind eggKind = (NucleusItemHelper.EggKind) item;
                stepBuilder.add(new NucleusAcquireItemStep(eggKind, priceCap, runSettings.getSupplyAmount()));
            }
        }
        if (immediateMinesZone != null) {
            stepBuilder.addAll(JungleTempleController.invokeWithDefaults(
                JungleTempleController.INSTANCE,
                validator,
                immediateMinesZone,
                runSettings,
                false,
                8,
                null
            ));
        }
    }

    private static void appendScheduledZoneSteps(
        List stepBuilder,
        AutoNucleusFeature feature,
        NucleusRouteValidator validator,
        NucleusRunSettings runSettings,
        Function1 shouldVisitZone,
        Integer khazadResumeAfterIndex,
        ObjectRef khazadRetryBuilderRef
    ) {
        int counter = 0;
        for (Object item : validator.getStateList()) {
            int zoneIndex = counter++;
            if (zoneIndex < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            CrystalZoneState zoneState = (CrystalZoneState) item;
            if (!(Boolean) shouldVisitZone.invoke(zoneState)) {
                continue;
            }
            boolean previousSkipped = zoneIndex > 0 && !(Boolean) shouldVisitZone.invoke(validator.getStateList().get(zoneIndex - 1));
            Function0 radiusProvider = () -> AutoNucleusFeature.resolveAmount(zoneState);
            Function0 approachOverride = zoneState.getZone() == NucleusCrystalStage.JUNGLE_TEMPLE
                ? (Function0) () -> AutoNucleusFeature.resolveBlockPos(zoneState)
                : null;
            Function0 alreadyThereCheck = () -> AutoNucleusFeature.canHandleAutoNucleus(zoneState);
            CrystalZoneState previousZone = (CrystalZoneState) CollectionsKt.getOrNull(validator.getStateList(), zoneIndex - 1);
            CrystalZoneState directOriginZone = previousZone != null && !previousSkipped ? previousZone : null;

            stepBuilder.addAll(buildLegSteps(
                feature,
                validator.resolveLegForCount(zoneIndex),
                zoneState.getZone().getLabel(),
                (Function0) () -> AutoNucleusFeature.resolveBlockPosAlt(zoneState),
                radiusProvider,
                previousSkipped,
                approachOverride,
                alreadyThereCheck,
                directOriginZone
            ));
            appendZoneActionSteps(
                stepBuilder,
                validator,
                zoneState,
                zoneIndex,
                radiusProvider,
                runSettings,
                khazadResumeAfterIndex,
                khazadRetryBuilderRef
            );
        }
    }

    private static void appendZoneActionSteps(
        List stepBuilder,
        NucleusRouteValidator validator,
        CrystalZoneState zoneState,
        int zoneIndex,
        Function0 radiusProvider,
        NucleusRunSettings runSettings,
        Integer khazadResumeAfterIndex,
        ObjectRef khazadRetryBuilderRef
    ) {
        if (khazadResumeAfterIndex != null && zoneState.getZone() == NucleusCrystalStage.KHAZAD_DUM) {
            Function0 balTargets = () -> AutoNucleusFeature.resolveItems(validator, zoneState, runSettings);
            stepBuilder.add(new AutoNucleusSteps.BalIsnState(
                validator,
                khazadResumeAfterIndex,
                zoneState.getZone().getLabel(),
                balTargets
            ));
            NucleusLeg configuredLeg = validator.resolveLegForCount(zoneIndex);
            NucleusLeg retryLeg = configuredLeg.getStart() == NucleusTravelMode.NUCLEUS
                ? configuredLeg
                : new NucleusLeg(null, null, 3, null);
            khazadRetryBuilderRef.element = (Function0) () -> AutoNucleusFeature.resolveItems(
                retryLeg,
                zoneState,
                radiusProvider,
                validator,
                runSettings
            );
        } else {
            stepBuilder.addAll(JungleTempleController.invokeWithDefaults(
                JungleTempleController.INSTANCE,
                validator,
                zoneState,
                runSettings,
                false,
                8,
                null
            ));
        }
        if (khazadResumeAfterIndex != null && zoneIndex == khazadResumeAfterIndex.intValue()) {
            stepBuilder.add(new NucleusTargetWalkStep(
                "Back to Khazad-d\u00fbm",
                (Function0) () -> AutoNucleusFeature.resolveSecondaryActive(khazadRetryBuilderRef)
            ));
        }
    }

    private static void appendReturnToNucleusSteps(
        List stepBuilder,
        AutoNucleusFeature feature,
        NucleusRouteValidator validator,
        Function1 shouldVisitZone,
        List<Integer> scheduledZoneIndices,
        Integer khazadResumeAfterIndex
    ) {
        CrystalZoneState lastZone = (CrystalZoneState) CollectionsKt.lastOrNull(validator.getStateList());
        boolean lastZoneSkipped = lastZone != null && !(Boolean) shouldVisitZone.invoke(lastZone);
        if (khazadResumeAfterIndex != null) {
            int lastScheduledZoneIndex = ((Number) CollectionsKt.last(scheduledZoneIndices)).intValue();
            if (khazadResumeAfterIndex.intValue() == lastScheduledZoneIndex) {
                stepBuilder.add(new NucleusTargetWalkStep(
                    "Back to the Nucleus",
                    (Function0) () -> AutoNucleusFeature.resolveNucleus(validator, lastZoneSkipped)
                ));
                return;
            }
        }
        CrystalZoneState originZone = lastZone != null && !lastZoneSkipped ? lastZone : null;
        stepBuilder.addAll(AutoNucleusFeature.applyWithDefaults(
            feature,
            validator.getUiState(),
            "the Nucleus",
            AutoNucleusFeature::resolveBlockPosSecondary,
            AutoNucleusFeature::resolveAmountSecondary,
            lastZoneSkipped,
            null,
            null,
            originZone,
            96,
            null
        ));
    }

    static List buildLegSteps(
        AutoNucleusFeature feature,
        NucleusLeg leg,
        String destinationLabel,
        Function0 destinationPos,
        Function0 stopRadius,
        boolean previousSkipped,
        Function0 approachPos,
        Function0 alreadyAtDestination,
        CrystalZoneState previousZone
    ) {
        NucleusRouteSource travel = leg.getTravel();
        if (travel instanceof NucleusRouteSource.Recorded recorded
            && (leg.getStart() == NucleusTravelMode.NUCLEUS || !previousSkipped)) {
            return CollectionsKt.listOf(new AutoNucleusSteps.FollowRouteStep(recorded.getRoute(), alreadyAtDestination));
        }
        Function0 enteredTempleCheck = () -> AutoNucleusFeature.shouldActive(approachPos);
        Function0 originProvider = resolveLegOriginProvider(leg, previousZone);
        NucleusTaskStep warpStep = leg.getStart() == NucleusTravelMode.NUCLEUS
            ? new AutoNucleusSteps.WarpToNucleusStep()
            : null;
        NucleusTaskStep approachStep = approachPos != null
            ? new NucleusTargetWalkStep(
                "On the way to " + destinationLabel,
                (Function0) () -> AutoNucleusFeature.resolveItemsAlt(
                    approachPos,
                    destinationLabel,
                    enteredTempleCheck,
                    destinationPos,
                    stopRadius
                )
            )
            : null;
        NucleusTaskStep mainWalkStep = new NucleusPathWalkStep(
            destinationLabel,
            destinationPos,
            stopRadius,
            feature.getTravelConfig(),
            enteredTempleCheck,
            alreadyAtDestination,
            (Function0) () -> AutoNucleusFeature.resolvePosition(approachPos, originProvider)
        );
        return CollectionsKt.listOfNotNull(new NucleusTaskStep[] { warpStep, approachStep, mainWalkStep });
    }

    private static Function0 resolveLegOriginProvider(NucleusLeg leg, CrystalZoneState previousZone) {
        if (leg.getStart() == NucleusTravelMode.NUCLEUS) {
            return AutoNucleusFeature::getPosition;
        }
        if (previousZone != null) {
            return () -> AutoNucleusFeature.resolvePosition(previousZone);
        }
        return AutoNucleusFeature::resolvePosition;
    }

    static double resolveZoneStopDistance(CrystalZoneState zoneState) {
        ZoneSpot targetSpot = JungleTempleController.INSTANCE.resolveEntry(zoneState);
        if (targetSpot == null) {
            return 4.0;
        }
        if (!targetSpot.isVerified()) {
            return 12.0;
        }
        if (Objects.equals(targetSpot, zoneState.getSpots().get(NucleusWaypointRole.CRYSTAL))) {
            return 12.0;
        }
        return 4.0;
    }

    static BlockPos resolveTempleApproachPos(CrystalZoneState zoneState) {
        ZoneSpot npcSpot = (ZoneSpot) zoneState.getSpots().get(NucleusWaypointRole.NPC);
        if (npcSpot == null || npcSpot.isVerified() || AutoNucleusFeature.active) {
            return null;
        }
        BlockPos pos = npcSpot.getPos();
        return pos != null ? pos.offset(0, 0, -50) : null;
    }
}
