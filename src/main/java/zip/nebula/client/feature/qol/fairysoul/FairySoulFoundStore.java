package zip.nebula.client.feature.qol.fairysoul;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlinx.serialization.internal.HashMapSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.LinkedHashSetSerializer;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import net.minecraft.world.entity.decoration.ArmorStand;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class FairySoulFoundStore {
    private static final int HUD_LAMBDA_KEY = 1468325973;
    private static final double SOUL_STAND_MAX_DIST = 3.0;
    public static final String FAIRY_SOUL_SKULL_TEXTURE =
        "eyJ0aW1lc3RhbXAiOjE1ODY2NjcxNjgzNzksInByb2ZpbGVJZCI6ImJlY2RkYjI4YTJjODQ5YjRhOWIwOTIyYTU4MDUxNDIwIiwicHJvZmlsZU5hbWUiOiJTdFR2Iiwic2lnbmF0dXJlUmVxdWlyZWQiOnRydWUsInRleHR1cmVzIjp7IlNLSU4iOnsidXJsIjoiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS8yOTllYTEyMGJkODNkMGM4MWEzYzQ2MjdmNWJjZTFiMTJmYjAzYmNiNTc3NzljNjNkY2M3N2UzZjRhZThhNzkzIn19fQ==";

    public static final Map<String, String> GUIDE_MENU_CHAIN = Map.of(
        "SkyBlock Menu", "Quests & Chapters",
        "Quests & Chapters", "Quest Log",
        "Quest Log", "Find all Fairy Souls"
    );

    public static final Map<String, String> GUIDE_ISLAND_IDS = Map.ofEntries(
        Map.entry("The Farming Islands", "farming_1"),
        Map.entry("Deep Caverns", "mining_2"),
        Map.entry("Safari", "safari"),
        Map.entry("Backwater Bayou", "fishing_1"),
        Map.entry("The End", "combat_3"),
        Map.entry("Gold Mine", "mining_1"),
        Map.entry("Spider's Den", "combat_1"),
        Map.entry("Dungeon Hub", "dungeon_hub"),
        Map.entry("Hub", "hub"),
        Map.entry("Jerry's Workshop", "winter"),
        Map.entry("The Park", "foraging_1"),
        Map.entry("Dwarven Mines", "mining_3"),
        Map.entry("Lotus Atoll", "lotus_atoll"),
        Map.entry("Moonglade Marsh", "foraging_2"),
        Map.entry("Crimson Isle", "crimson_isle"),
        Map.entry("Torrhus Canyon", "foraging_3")
    );

    public static final Function2 HUD_COMPOSABLE_CONTENT = ComposableLambdaKt.composableLambdaInstance(
        HUD_LAMBDA_KEY,
        false,
        (Function2) (composer, number) -> renderHudContent((Composer) composer, ((Number) number).intValue())
    );

    public static final FairySoulFoundStore INSTANCE = new FairySoulFoundStore();
    private static final Lazy FOUND_FILE_LAZY = LazyKt.lazy((Function0) FairySoulFoundStore::resolveFoundJsonFile);
    private static final Lazy STORE_MAP_LAZY = LazyKt.lazy((Function0) () -> INSTANCE.loadFromDisk());

    private FairySoulFoundStore() {
    }

    public static Unit renderHudContent(Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            FairySoulHudRenderer.renderContent(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private File getFoundFile() {
        return (File) FOUND_FILE_LAZY.getValue();
    }

    @SuppressWarnings("unchecked")
    private HashMap<String, Map<String, Set<Integer>>> getProfileStoreMap() {
        return (HashMap<String, Map<String, Set<Integer>>>) STORE_MAP_LAZY.getValue();
    }

    public boolean isStoreReady() {
        return !SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT().isEmpty();
    }

    public Map<String, Set<Integer>> getEntries() {
        if (!this.isStoreReady()) {
            return MapsKt.emptyMap();
        }
        Map<String, Set<Integer>> profileMap = this.getProfileStoreMap().get(this.currentProfileKey());
        return profileMap != null ? profileMap : MapsKt.emptyMap();
    }

    public int countTotalFound() {
        int total = 0;
        for (Set<Integer> islandSet : this.getEntries().values()) {
            total += islandSet.size();
        }
        return total;
    }

    public void recordFoundSouls(String islandId, Collection<Integer> soulIds) {
        if (!this.isStoreReady()) {
            return;
        }
        Map<String, Set<Integer>> profileEntries = this.getEntries();
        Set<Integer> existing = profileEntries.get(islandId);
        if (existing == null) {
            existing = SetsKt.emptySet();
        }
        if (!existing.containsAll(soulIds)) {
            Map<String, Set<Integer>> updated = MapsKt.plus(
                profileEntries,
                TuplesKt.to(islandId, SetsKt.plus(existing, soulIds))
            );
            this.getProfileStoreMap().put(this.currentProfileKey(), updated);
            this.saveToDisk();
        }
    }

    private String currentProfileKey() {
        return MinecraftAccessor.getInstance().getUser().getProfileId()
            + "/"
            + SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT();
    }

    private static HashMapSerializer<String, Map<String, Set<Integer>>> createStoreSerializer() {
        return new HashMapSerializer(
            StringSerializer.INSTANCE,
            new LinkedHashMapSerializer(StringSerializer.INSTANCE, new LinkedHashSetSerializer(IntSerializer.INSTANCE))
        );
    }

    @SuppressWarnings("unchecked")
    private HashMap<String, Map<String, Set<Integer>>> loadFromDisk() {
        try {
            File file = this.getFoundFile();
            if (!file.exists()) {
                return new HashMap<>();
            }
            Json json = NebulaRuntime.getJSON();
            String content = KotlinStdlib.readText(file, null, 1);
            json.getSerializersModule();
            return (HashMap<String, Map<String, Set<Integer>>>) json.decodeFromString(createStoreSerializer(), content);
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().error("Failed to load fairysouls/found.json, starting empty", ex);
            return new HashMap<>();
        }
    }

    private void saveToDisk() {
        try {
            File file = this.getFoundFile();
            File parent = file.getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            Json json = NebulaRuntime.getJSON();
            json.getSerializersModule();
            String encoded = json.encodeToString(createStoreSerializer(), this.getProfileStoreMap());
            KotlinStdlib.writeText(file, encoded, null, 2);
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().error("Failed to save fairysouls/found.json", ex);
        }
    }

    public static File resolveFoundJsonFile() {
        return FilesKt.resolve(NebulaClient.INSTANCE.getConfigDir(), "fairysouls/found.json");
    }

    public static boolean isMatchingFairySoulStand(FairySoulWaypoint waypoint, ArmorStand stand) {
        return Objects.equals(
            MobHeadTextureUtil.resolveLabelForEntity(stand, null, 1, null),
            FAIRY_SOUL_SKULL_TEXTURE
        ) && stand.position().distanceTo(waypoint.getPosition()) < SOUL_STAND_MAX_DIST;
    }

    public static ArmorStand findClosestSoulArmorStand(FairySoulWaypoint waypoint) {
        Iterator iterator = MobHeadTextureUtil.getSequence().iterator();
        ArmorStand closest = null;
        double closestDistSq = Double.MAX_VALUE;
        while (iterator.hasNext()) {
            Object entityObj = iterator.next();
            if (entityObj instanceof ArmorStand stand && isMatchingFairySoulStand(waypoint, stand)) {
                double distSq = stand.position().distanceToSqr(waypoint.getPosition());
                if (closest == null || Double.compare(distSq, closestDistSq) < 0) {
                    closest = stand;
                    closestDistSq = distSq;
                }
            }
        }
        return closest;
    }

    public static String formatPhaseStatus(
        boolean travelling,
        SkyBlockProfileTracker.Stage targetIsland,
        Phase phase,
        FairySoulWaypoint currentWaypoint
    ) {
        if (travelling) {
            String destination = targetIsland != null && targetIsland.getSecondaryText() != null
                ? targetIsland.getSecondaryText()
                : "the next island";
            return "Warping to " + destination;
        }
        if (phase == Phase.GUIDE) {
            return "Reading the Fairy Souls Guide";
        }
        if (phase == Phase.REQUEST || phase == Phase.WAITING || phase == Phase.LIMITED) {
            return "Planning the route";
        }
        if (phase == Phase.MANA) {
            return "Waiting for mana";
        }
        if (currentWaypoint == null) {
            return "Picking the next soul";
        }
        if (phase == Phase.STAGE) {
            return "Getting to soul #" + currentWaypoint.getId();
        }
        if (phase == Phase.CLICK || phase == Phase.CONFIRM) {
            return "Clicking soul #" + currentWaypoint.getId();
        }
        return "Travelling to soul #" + currentWaypoint.getId();
    }

    public static String formatCompletionSummary(
        FairySoulDataset dataset,
        Map<SoulKey, FairySoulSkipReason> runtimeSkipped,
        int foundThisRun,
        int totalFound,
        int totalSouls
    ) {
        List unreachableList = dataset != null ? dataset.getUnreachable() : CollectionsKt.emptyList();
        int initialCap = RangesKt.coerceAtLeast(MapsKt.mapCapacity(unreachableList.size()), 16);
        Map<SoulKey, FairySoulSkipReason> unreachableMap = new LinkedHashMap<>(initialCap);
        for (Object item : unreachableList) {
            FairySoulDataset.IslandSoulGroup group = (FairySoulDataset.IslandSoulGroup) item;
            SoulKey key = new SoulKey(group.getIsland(), group.getId());
            unreachableMap.put(key, resolveSkipReasonByName(group.getReason()));
        }
        Map<SoulKey, FairySoulSkipReason> combined = MapsKt.plus(unreachableMap, runtimeSkipped);
        String summary = "Found "
            + foundThisRun
            + " fairy souls this run, "
            + totalFound
            + " of "
            + totalSouls
            + " in all.";
        if (combined.isEmpty()) {
            return summary;
        }
        Map<FairySoulSkipReason, List<SoulKey>> groupedByReason = new LinkedHashMap<>();
        for (Entry<SoulKey, FairySoulSkipReason> entry : combined.entrySet()) {
            groupedByReason.computeIfAbsent(entry.getValue(), ignored -> new ArrayList<>()).add(entry.getKey());
        }
        String skippedBreakdown = CollectionsKt.joinToString(
            groupedByReason.entrySet(),
            ", ",
            "",
            "",
            -1,
            "...",
            (Function1) entryObj -> formatReasonGroup((Entry<FairySoulSkipReason, List<SoulKey>>) entryObj, runtimeSkipped)
        );
        return summary + " Skipped " + combined.size() + ": " + skippedBreakdown + ".";
    }

    private static FairySoulSkipReason resolveSkipReasonByName(String reasonName) {
        for (Object entryObj : FairySoulSkipReason.getEntries()) {
            FairySoulSkipReason reason = (FairySoulSkipReason) entryObj;
            if (Objects.equals(reason.name(), reasonName)) {
                return reason;
            }
        }
        return FairySoulSkipReason.UNREACHABLE;
    }

    private static CharSequence formatReasonGroup(
        Entry<FairySoulSkipReason, List<SoulKey>> group,
        Map<SoulKey, FairySoulSkipReason> runtimeSkipped
    ) {
        List<SoulKey> explicitRuntimeKeys = new ArrayList<>();
        for (SoulKey key : group.getValue()) {
            if (runtimeSkipped.containsKey(key)) {
                explicitRuntimeKeys.add(key);
            }
        }
        String details = KotlinStdlib.joinToString(
            explicitRuntimeKeys,
            null,
            null,
            null,
            0,
            null,
            (Function1) keyObj -> formatSoulKey((SoulKey) keyObj),
            31
        );
        String suffix = details.isEmpty() ? "" : " (" + details + ")";
        return group.getValue().size() + " " + group.getKey().getLabel() + suffix;
    }

    public static CharSequence formatSoulKey(SoulKey soulKey) {
        SkyBlockProfileTracker.Stage stage = SkyBlockProfileTracker.Stage.Companion.findEntry(soulKey.island());
        String label = stage != null ? stage.getSecondaryText() : soulKey.island();
        return label + " #" + soulKey.id();
    }

    public record SoulKey(String island, int id) {
        public String getIsland() {
            return this.island;
        }

        public int getId() {
            return this.id;
        }
    }

    public enum ApproachKind {
        APPROACH,
        SPOT,
        SOUL;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public enum Phase {
        GUIDE,
        REQUEST,
        WAITING,
        LIMITED,
        NEXT,
        GO,
        TRAVEL,
        ARRIVED,
        STAGE,
        CLICK,
        CONFIRM,
        SPAWN,
        MANA;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
