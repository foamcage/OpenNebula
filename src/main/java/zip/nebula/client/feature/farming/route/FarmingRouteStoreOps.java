package zip.nebula.client.feature.farming.route;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.feature.farming.FarmRouteValidator;
import zip.nebula.client.feature.farming.FarmingRouteStore;
import zip.nebula.client.feature.farming.macro.FarmingToolCatalog;
import zip.nebula.client.feature.farming.macro.SkyblockCropType;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class FarmingRouteStoreOps {
    private FarmingRouteStoreOps() {
    }

    public static FarmSetup createFarmSetup(FarmingRouteStore store, String rawName, SkyblockCropType cropType) {
        String slug = FarmRouteUtils.slugifyName(rawName);
        String baseName = StringsKt.isBlank(slug) ? "farm" : slug;
        String uniqueName = store.transformLabel(baseName);
        FarmSetup farmSetup = new FarmSetup(uniqueName, cropType);
        List updatedSetups = CollectionsKt.plus(store.getItems(), farmSetup);
        store.updateSetupsData(
            FarmingRouteStore.FarmingSetupsData.copyWithDefaults(
                FarmingRouteStore.farmingSetupsData, uniqueName, null, null, updatedSetups, null, 22, null
            )
        );
        return farmSetup;
    }

    public static Object selectSetupResult(FarmingRouteStore store, String name) {
        try {
            FarmSetup farmSetup = findRequiredSetup(store, name);
            store.updateSetupsData(
                FarmingRouteStore.FarmingSetupsData.copyWithDefaults(
                    FarmingRouteStore.farmingSetupsData, farmSetup.getName(), null, null, null, null, 30, null
                )
            );
            return KotlinResultUtils.of(farmSetup);
        } catch (Exception ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to select farm setup", ex);
            return KotlinResultUtils.of(ResultKt.createFailure(ex));
        }
    }

    public static FarmSetup replaceSetup(FarmingRouteStore store, FarmSetup updated) {
        Iterable items = store.getItems();
        List<FarmSetup> replaced = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(items, 10));
        for (Object item : items) {
            FarmSetup existing = (FarmSetup) item;
            replaced.add(Objects.equals(existing.getName(), updated.getName()) ? updated : existing);
        }
        store.updateSetupsData(
            FarmingRouteStore.FarmingSetupsData.copyWithDefaults(
                FarmingRouteStore.farmingSetupsData, null, null, null, replaced, null, 23, null
            )
        );
        return updated;
    }

    public static Object deleteSetupResult(FarmingRouteStore store, String name) {
        try {
            findRequiredSetup(store, name);
            List<FarmSetup> remaining = new ArrayList<>();
            for (Object item : store.getItems()) {
                FarmSetup setup = (FarmSetup) item;
                if (!Objects.equals(setup.getName(), name)) {
                    remaining.add(setup);
                }
            }
            String currentSelected = FarmingRouteStore.farmingSetupsData.getSelectedSetupName();
            String nextSelected = resolveNextSelectedAfterDelete(currentSelected, name, remaining);
            store.updateSetupsData(
                FarmingRouteStore.FarmingSetupsData.copyWithDefaults(
                    FarmingRouteStore.farmingSetupsData, nextSelected, null, null, remaining, null, 22, null
                )
            );
            return KotlinResultUtils.of(Unit.INSTANCE);
        } catch (Exception ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to delete farm setup", ex);
            return KotlinResultUtils.of(ResultKt.createFailure(ex));
        }
    }

    private static String resolveNextSelectedAfterDelete(String currentSelected, String deletedName, List<FarmSetup> remaining) {
        if (!Objects.equals(currentSelected, deletedName) && currentSelected != null) {
            return currentSelected;
        }
        FarmSetup first = (FarmSetup) CollectionsKt.firstOrNull(remaining);
        return first != null ? first.getName() : null;
    }

    public static Object renameSetupResult(FarmingRouteStore store, String oldName, String newRawName) {
        try {
            String newSlug = FarmRouteUtils.slugifyName(newRawName);
            if (StringsKt.isBlank(newSlug)) {
                throw new IllegalArgumentException("Farm names need letters or numbers!");
            }
            ensureNameAvailableForRename(store.getItems(), oldName, newSlug);
            FarmSetup renamed = FarmSetup.copyWithDefaults(findRequiredSetup(store, oldName), newSlug, null, null, null, false, 30, null);
            String currentSelected = FarmingRouteStore.farmingSetupsData.getSelectedSetupName();
            String nextSelected = Objects.equals(currentSelected, oldName) ? newSlug : currentSelected;
            List<FarmSetup> updatedList = replaceSetupByName(store.getItems(), oldName, renamed);
            store.updateSetupsData(
                FarmingRouteStore.FarmingSetupsData.copyWithDefaults(
                    FarmingRouteStore.farmingSetupsData, nextSelected, null, null, updatedList, null, 22, null
                )
            );
            return KotlinResultUtils.of(renamed);
        } catch (Exception ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to rename farm setup", ex);
            return KotlinResultUtils.of(ResultKt.createFailure(ex));
        }
    }

    private static void ensureNameAvailableForRename(Iterable items, String oldName, String newSlug) {
        for (Object item : items) {
            FarmSetup setup = (FarmSetup) item;
            if (Objects.equals(setup.getName(), newSlug) && !Objects.equals(setup.getName(), oldName)) {
                throw new IllegalArgumentException("A farm named '" + newSlug + "' already exists!");
            }
        }
    }

    private static List<FarmSetup> replaceSetupByName(Iterable items, String targetName, FarmSetup replacement) {
        List<FarmSetup> result = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(items, 10));
        for (Object item : items) {
            FarmSetup setup = (FarmSetup) item;
            result.add(Objects.equals(setup.getName(), targetName) ? replacement : setup);
        }
        return result;
    }

    public static Object mutateSelectedSetupResult(FarmingRouteStore store, Function1 callback) {
        try {
            FarmSetup selected = store.getFarmSetupPrimary();
            if (selected == null) {
                throw new IllegalStateException("No farm selected!");
            }
            FarmSetup mutated = (FarmSetup) callback.invoke(selected);
            return KotlinResultUtils.of(store.transformFarmSetup(mutated));
        } catch (Exception ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to mutate selected farm setup", ex);
            return KotlinResultUtils.of(ResultKt.createFailure(ex));
        }
    }

    public static void removePestTrap(FarmingRouteStore store, int idx) {
        if (!FarmingRouteStore.farmingSetupsData.getPestTraps().containsKey(idx)) {
            return;
        }
        store.updateSetupsData(
            FarmingRouteStore.FarmingSetupsData.copyWithDefaults(
                FarmingRouteStore.farmingSetupsData,
                null,
                null,
                null,
                null,
                MapsKt.minus(FarmingRouteStore.farmingSetupsData.getPestTraps(), Integer.valueOf(idx)),
                15,
                null
            )
        );
    }

    public static void putPestTrap(FarmingRouteStore store, int idx, FarmingPosition position) {
        if (Objects.equals(FarmingRouteStore.farmingSetupsData.getPestTraps().get(idx), position)) {
            return;
        }
        store.updateSetupsData(
            FarmingRouteStore.FarmingSetupsData.copyWithDefaults(
                FarmingRouteStore.farmingSetupsData,
                null,
                null,
                null,
                null,
                MapsKt.plus(FarmingRouteStore.farmingSetupsData.getPestTraps(), TuplesKt.to(idx, position)),
                15,
                null
            )
        );
    }

    public static FarmSetup findSpawnSetup(FarmingRouteStore store) {
        FarmingPosition gardenSpawn = FarmingRouteStore.farmingSetupsData.getGardenSpawn();
        if (gardenSpawn == null) {
            return null;
        }
        for (Object obj : store.getItems()) {
            FarmSetup setup = (FarmSetup) obj;
            if (Objects.equals(setup.getFarmingPosition(), gardenSpawn)) {
                return setup;
            }
        }
        return null;
    }

    public static FarmSetup findSelectedOrFirstSetup() {
        String selectedName = FarmingRouteStore.farmingSetupsData.getSelectedSetupName();
        List setups = FarmingRouteStore.farmingSetupsData.getSetups();
        if (selectedName != null) {
            for (Object obj : setups) {
                FarmSetup setup = (FarmSetup) obj;
                if (Objects.equals(setup.getName(), selectedName)) {
                    return setup;
                }
            }
        }
        return (FarmSetup) CollectionsKt.firstOrNull(setups);
    }

    public static FarmSetup findRequiredSetup(FarmingRouteStore store, String name) {
        for (Object item : store.getItems()) {
            FarmSetup setup = (FarmSetup) item;
            if (Objects.equals(setup.getName(), name)) {
                return setup;
            }
        }
        throw new IllegalArgumentException("Farm '" + name + "' does not exist!");
    }

    public static void requireNoValidationErrors(List errors) {
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(CollectionsKt.first(errors).toString());
        }
    }

    public static FarmSetup insertNode(FarmingNode node, Integer oneBasedIndex, FarmSetup setup) {
        requireNoValidationErrors(FarmRouteValidator.INSTANCE.resolveItemsForFarmSetup(setup, node, oneBasedIndex));
        List nodes = CollectionsKt.toMutableList(setup.getNodes());
        int insertAt = (oneBasedIndex != null ? oneBasedIndex : nodes.size() + 1) - 1;
        nodes.add(insertAt, node);
        return FarmSetup.copyWithDefaults(setup, null, null, nodes, null, false, 27, null);
    }

    public static FarmSetup updateNodeAt(int idx, FarmingNode node, FarmSetup setup) {
        requireNoValidationErrors(FarmRouteValidator.INSTANCE.resolveItemsForFarmSetupAlt(setup, idx, node));
        List nodes = CollectionsKt.toMutableList(setup.getNodes());
        nodes.set(idx, node);
        return FarmSetup.copyWithDefaults(setup, null, null, nodes, null, false, 27, null);
    }

    public static FarmSetup removeNodeAt(int idx, FarmSetup setup) {
        List<FarmingNode> remaining = new ArrayList<>();
        int index = 0;
        for (Object item : setup.getNodes()) {
            int current = index++;
            if (current < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            if (current != idx) {
                remaining.add((FarmingNode) item);
            }
        }
        return FarmSetup.copyWithDefaults(setup, null, null, remaining, null, false, 27, null);
    }

    public static FarmSetup updateRewarp(FarmingPosition position, FarmSetup setup) {
        if (position != null) {
            requireNoValidationErrors(FarmRouteValidator.INSTANCE.resolveItemsForFarmSetup(setup, position));
        }
        return FarmSetup.copyWithDefaults(setup, null, null, null, position, false, 23, null);
    }

    public static String nextAvailableName(FarmingRouteStore store, String baseSlug) {
        Sequence sequence = SequencesKt.map(
            SequencesKt.generateSequence(
                Integer.valueOf(1),
                (Function1) number -> FarmingRouteStore.resolveIndexForCount(KotlinReflectBridge.unboxInt(number))
            ),
            (Function1) number -> FarmingRouteStore.transformLabel(baseSlug, KotlinReflectBridge.unboxInt(number))
        );
        for (Object item : KotlinResultUtils.iterable(sequence)) {
            String candidate = (String) item;
            if (!containsSetupNamed(store.getItems(), candidate)) {
                return candidate;
            }
        }
        throw new NoSuchElementException("Sequence contains no element matching the predicate.");
    }

    private static boolean containsSetupNamed(Iterable items, String candidate) {
        if (items instanceof Collection && ((Collection) items).isEmpty()) {
            return false;
        }
        for (Object obj : items) {
            FarmSetup setup = (FarmSetup) obj;
            if (Objects.equals(setup.getName(), candidate)) {
                return true;
            }
        }
        return false;
    }

    public static FarmSetup resolveFarmSetupForVec(FarmingRouteStore store, Vec3 vec) {
        List<Triple> candidates = collectCandidateLanes(store, vec);
        Double minDistance = findMinLaneDistance(candidates);
        if (minDistance == null) {
            return null;
        }
        SkyblockCropType heldCrop = resolveHeldCropType();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        float playerYaw = player != null ? player.getYRot() : 0.0F;
        List<Triple> nearby = filterNearbyCandidates(candidates, minDistance + 0.5);
        Function1[] comparators = new Function1[]{
            (Function1) triple -> FarmingRouteStore.computeComparable(heldCrop, (Triple) triple),
            (Function1) triple -> FarmingRouteStore.resolveComparableForRatio(playerYaw, (Triple) triple)
        };
        Triple best = (Triple) CollectionsKt.minWithOrNull(nearby, ComparisonsKt.compareBy(comparators));
        return best != null ? (FarmSetup) best.getFirst() : null;
    }

    private static List<Triple> collectCandidateLanes(FarmingRouteStore store, Vec3 vec) {
        List<Triple> candidates = new ArrayList<>();
        for (Object item : store.getItems()) {
            FarmSetup setup = (FarmSetup) item;
            FarmingRouteSnapshot snapshot = store.computeFarmingRouteSnapshot(setup);
            if (!snapshot.isState()) {
                continue;
            }
            FarmingRouteLane lane = FarmRouteValidator.INSTANCE.computeFarmingRouteLane(snapshot, vec);
            if (lane != null) {
                candidates.add(new Triple(snapshot.getSetup(), lane, lane.resolveDistanceForVecSecondary(vec)));
            }
        }
        return candidates;
    }

    private static Double findMinLaneDistance(List<Triple> candidates) {
        if (candidates.isEmpty()) {
            return null;
        }
        double minVal = ((Number) candidates.get(0).getThird()).doubleValue();
        for (int i = 1; i < candidates.size(); i++) {
            double current = ((Number) candidates.get(i).getThird()).doubleValue();
            minVal = Math.min(minVal, current);
        }
        return minVal;
    }

    private static SkyblockCropType resolveHeldCropType() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        }
        ItemStack mainHandItem = player.getMainHandItem();
        if (mainHandItem == null) {
            return null;
        }
        return FarmingToolCatalog.INSTANCE.resolveWheat(mainHandItem);
    }

    private static List<Triple> filterNearbyCandidates(List<Triple> candidates, double threshold) {
        List<Triple> nearby = new ArrayList<>();
        for (Triple triple : candidates) {
            if (((Number) triple.getThird()).doubleValue() <= threshold) {
                nearby.add(triple);
            }
        }
        return nearby;
    }
}
