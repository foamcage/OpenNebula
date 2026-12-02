package zip.nebula.client.feature.miningqol.core;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function1;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import net.minecraft.server.packs.resources.Resource;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCode;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class CorpseLocationCatalog {

    private static final double NEARBY_SPOT_THRESHOLD = 1.5;
    private static final int STAND_MATURITY_TICKS = 40;

    private final Map<String, Map<String, List<ShaftPoint>>> locationsByShaft;

    public CorpseLocationCatalog(Map<String, Map<String, List<ShaftPoint>>> locationsByShaft) {
        this.locationsByShaft = locationsByShaft;
    }

    public List<ShaftPoint> getLocationsForShaft(MineshaftCode mineshaftCode) {
        Pair<String, String> keyPair = switch (mineshaftCode.getVariantChar()) {
            case '1' -> TuplesKt.to(mineshaftCode.getTypeCode(), "ONE");
            case '2' -> TuplesKt.to(mineshaftCode.getTypeCode(), "TWO");
            case 'C' -> TuplesKt.to("PERI", "CRYSTAL");
            case 'L' -> TuplesKt.to("LITT", "ONE");
            default -> null;
        };
        if (keyPair == null) {
            return CollectionsKt.emptyList();
        }
        Map<String, List<ShaftPoint>> byVariant = this.locationsByShaft.get(keyPair.component1());
        List<ShaftPoint> points = byVariant != null ? byVariant.get(keyPair.component2()) : null;
        return points != null ? points : CollectionsKt.emptyList();
    }

    public static CorpseLocationCatalog loadFromResources() {
        Object result;
        try {
            Resource resource = MinecraftAccessor.getInstance()
                .getResourceManager()
                .getResource(NebulaRuntime.resolveNebula("mineshaft/corpse_spawns.json"))
                .get();
            String jsonText = readUtf8Text(resource.open());
            Json json = NebulaRuntime.getJSON();
            json.getSerializersModule();
            LinkedHashMapSerializer<?, ?> serializer = new LinkedHashMapSerializer<>(
                StringSerializer.INSTANCE,
                new LinkedHashMapSerializer<>(
                    StringSerializer.INSTANCE,
                    new ArrayListSerializer<>(StringSerializer.INSTANCE)
                )
            );
            Map<?, ?> rawCatalog = (Map<?, ?>) json.decodeFromString(serializer, jsonText);
            result = KotlinResultUtils.of(parseCatalog(rawCatalog));
        } catch (Exception ex) {
            result = KotlinResultUtils.of(ResultKt.createFailure(ex));
        }
        Throwable failure = KotlinResultUtils.exceptionOrNull(result);
        if (failure != null) {
            NebulaClient.INSTANCE.getLOGGER().error("Failed to load the mineshaft corpse spots", failure);
            return new CorpseLocationCatalog(MapsKt.emptyMap());
        }
        return (CorpseLocationCatalog) result;
    }

    private static String readUtf8Text(InputStream inputStream) throws java.io.IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, Charsets.UTF_8), 8192)) {
            return TextStreamsKt.readText(reader);
        }
    }

    public static CorpseLocationCatalog parseCatalog(Map<?, ?> rawMap) {
        Map<String, Map<String, List<ShaftPoint>>> parsed = new LinkedHashMap<>(MapsKt.mapCapacity(rawMap.size()));
        for (Map.Entry<?, ?> shaftEntry : rawMap.entrySet()) {
            String shaftKey = (String) shaftEntry.getKey();
            Map<?, ?> rawVariants = (Map<?, ?>) shaftEntry.getValue();
            Map<String, List<ShaftPoint>> parsedVariants = new LinkedHashMap<>(MapsKt.mapCapacity(rawVariants.size()));
            for (Map.Entry<?, ?> variantEntry : rawVariants.entrySet()) {
                String variantKey = (String) variantEntry.getKey();
                List<?> rawCoords = (List<?>) variantEntry.getValue();
                parsedVariants.put(variantKey, parseCoordinateList(rawCoords));
            }
            parsed.put(shaftKey, parsedVariants);
        }
        return new CorpseLocationCatalog(parsed);
    }

    private static List<ShaftPoint> parseCoordinateList(List<?> rawCoords) {
        List<ShaftPoint> points = new ArrayList<>();
        String[] commaDelimiter = new String[] { "," };
        for (Object item : rawCoords) {
            String rawCoord = (String) item;
            List<Integer> parts = new ArrayList<>(3);
            for (Object token : KotlinStdlib.splitStrings(rawCoord, commaDelimiter, false, 0, 6)) {
                parts.add(StringsKt.toIntOrNull(StringsKt.trim((String) token).toString()));
            }
            Integer x = CollectionsKt.getOrNull(parts, 0);
            Integer y = CollectionsKt.getOrNull(parts, 1);
            Integer z = CollectionsKt.getOrNull(parts, 2);
            if (parts.size() == 3 && x != null && y != null && z != null) {
                points.add(new ShaftPoint((double) x + 0.5, (double) y, (double) z + 0.5));
            }
        }
        return points;
    }

    public static boolean containsNearby(Collection<ShaftPoint> points, ShaftPoint candidate) {
        if (points.isEmpty()) {
            return false;
        }
        for (ShaftPoint existing : points) {
            if (existing.distanceTo(candidate) <= NEARBY_SPOT_THRESHOLD) {
                return true;
            }
        }
        return false;
    }

    public static List<ShaftPoint> filterUnvisitedLocations(
        List<ShaftPoint> candidateSpots,
        Collection<ShaftPoint> knownCorpseCells,
        Collection<ShaftPoint> ruledOutCells
    ) {
        List<ShaftPoint> remaining = new ArrayList<>();
        for (ShaftPoint candidate : candidateSpots) {
            if (!containsNearby(knownCorpseCells, candidate) && !containsNearby(ruledOutCells, candidate)) {
                remaining.add(candidate);
            }
        }
        return remaining;
    }

    public static final class CorpseEntityTracker {

        private final HashMap<Integer, ShaftPoint> pendingByEntityId = new HashMap<>();
        private final HashSet<ShaftPoint> confirmedPositionsMutable = new HashSet<>();

        public Set<ShaftPoint> getConfirmedPositions() {
            return this.confirmedPositionsMutable;
        }

        public void recordObservation(int entityId, ShaftPoint point, boolean hasHeadItem, int tickCount) {
            if (hasHeadItem) {
                this.pendingByEntityId.remove(entityId);
            } else if (tickCount < STAND_MATURITY_TICKS) {
                this.pendingByEntityId.put(entityId, point);
            } else {
                this.pendingByEntityId.remove(entityId);
                this.confirmedPositionsMutable.add(point);
            }
        }

        public void pruneMissingEntities(Function1<Integer, Boolean> isStillLoaded) {
            List<Integer> missingIds = new ArrayList<>();
            for (Integer entityId : this.pendingByEntityId.keySet()) {
                if (!Boolean.TRUE.equals(isStillLoaded.invoke(entityId))) {
                    missingIds.add(entityId);
                }
            }
            for (int missingId : missingIds) {
                confirmEntityRemoved(missingId);
            }
        }

        public void confirmEntityRemoved(int entityId) {
            ShaftPoint removedPoint = this.pendingByEntityId.remove(entityId);
            if (removedPoint != null) {
                this.confirmedPositionsMutable.add(removedPoint);
            }
        }

        public void clear() {
            this.pendingByEntityId.clear();
            this.confirmedPositionsMutable.clear();
        }
    }
}
