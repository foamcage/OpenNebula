package zip.nebula.client.feature.dungeonutils.qol;

import com.github.benmanes.caffeine.cache.CacheLoader;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Triple;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Deferred;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonArray;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonPrimitive;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.network.chat.MutableComponent;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.dungeonutils.map.DungeonGridCell;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonPlayer;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCategory;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCheckmark;
import zip.nebula.client.feature.dungeonutils.room.RoomData;
import zip.nebula.client.network.http.HypixelApiClient;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.ChatComponentBuilder;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class DungeonTeamSummaryFormatter {
    public static final DungeonTeamSummaryFormatter INSTANCE = new DungeonTeamSummaryFormatter();
    public static final Map<RoomData, Set<String>> entriesMap = new LinkedHashMap<>();
    public static final LoadingCache<String, Integer> entryCache = Caffeine.newBuilder()
        .expireAfterWrite(Duration.ofMinutes(1L))
        .build(Helper.INSTANCE);

    private static final DungeonRoomCategory[] EXCLUDED_ROOM_CATEGORIES = new DungeonRoomCategory[]{
        DungeonRoomCategory.BLOOD,
        DungeonRoomCategory.ENTRANCE,
        DungeonRoomCategory.FAIRY
    };

    private static final DungeonRoomCheckmark[] CLEARED_CHECKMARKS = new DungeonRoomCheckmark[]{
        DungeonRoomCheckmark.CLEARED,
        DungeonRoomCheckmark.GREEN
    };

    private DungeonTeamSummaryFormatter() {
    }

    public static final Integer resolveCount(DungeonTeamSummaryFormatter formatter, String uuid) {
        return formatter.fetchSecretsFromHypixel(uuid);
    }

    public static final LoadingCache<String, Integer> getEntryCache() {
        return entryCache;
    }

    public final Map<RoomData, Set<String>> getEntriesMap() {
        return entriesMap;
    }

    public final Integer resolveEntryCache(String uuid) {
        return entryCache.get(uuid);
    }

    public static final void updateDungeonTeam(
        DungeonTeamSummaryFormatter formatter,
        String playerName,
        DungeonPlayer player,
        Integer currentSecrets
    ) {
        formatter.printPlayerSummary(playerName, player, currentSecrets);
    }

    private void printPlayerSummary(String playerName, DungeonPlayer player, Integer currentSecrets) {
        Object secretDiff = (currentSecrets != null && player.getSecondaryCount() != null)
            ? (currentSecrets - player.getSecondaryCount())
            : "Unknown";
        MutableComponent secretsPart = NebulaChatLogger.resolveLabelComponent("\u00a79" + secretDiff + " \u00a7fsecrets");
        MutableComponent roomsPart = this.buildRoomsClearedComponent(playerName);
        MutableComponent roomTimesPart = this.buildRoomTimesComponent(playerName, player);
        MutableComponent deathsPart = NebulaChatLogger.resolveLabelComponent("\u00a79" + player.getCount() + " \u00a7fdeaths");

        NebulaChatLogger.processDisplayComponent(
            NebulaChatLogger.resolveLabelComponent("\u00a7d" + playerName + " \u00a7fcleared ")
                .append(roomsPart)
                .append(" \u00a7d| ")
                .append(roomTimesPart)
                .append(" \u00a7d| ")
                .append(secretsPart)
                .append(" \u00a7d| ")
                .append(deathsPart)
        );
    }

    private MutableComponent buildRoomsClearedComponent(String playerName) {
        int totalCleared = 0;
        int soloCleared = 0;
        List<Entry<RoomData, Set<String>>> hoverEntries = new ArrayList<>();
        for (Entry<RoomData, Set<String>> entry : entriesMap.entrySet()) {
            Set<String> participants = entry.getValue();
            if (!participants.contains(playerName)) {
                continue;
            }
            totalCleared++;
            if (participants.size() == 1) {
                soloCleared++;
            }
            if (!NebulaRuntime.isPayloadAlt(entry.getKey().getType(), (Object[]) EXCLUDED_ROOM_CATEGORIES)) {
                hoverEntries.add(entry);
            }
        }
        String countText = soloCleared != totalCleared ? (soloCleared + "-" + totalCleared) : String.valueOf(totalCleared);
        ChatComponentBuilder builder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
        builder.setText("\u00a79" + countText + " \u00a7frooms");
        String hoverStr = KotlinStdlib.joinToString(
            hoverEntries,
            "\n",
            playerName + "'s \u00a7eRooms Cleared:\n",
            null,
            0,
            null,
            entry -> resolveText(playerName, (Entry) entry),
            28
        );
        builder.setHoverEvent(new ShowText(NebulaChatLogger.resolveLabelComponent(hoverStr)));
        return ChatComponentBuilder.buildDefault(builder, null, 1, null);
    }

    private MutableComponent buildRoomTimesComponent(String playerName, DungeonPlayer player) {
        Map<String, List<Pair<Long, String>>> groupedByRoom = new LinkedHashMap<>();
        for (Object item : player.getItems()) {
            @SuppressWarnings("unchecked")
            Pair<Long, String> recordEntry = (Pair<Long, String>) item;
            groupedByRoom.computeIfAbsent(recordEntry.getSecond(), k -> new ArrayList<>()).add(recordEntry);
        }
        ChatComponentBuilder builder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
        builder.setText("\u00a7fRoom Times");
        String hoverStr = KotlinStdlib.joinToString(
            groupedByRoom.entrySet(),
            "\n",
            playerName + "'s \u00a7eRoom Times:\n",
            null,
            0,
            null,
            entry -> resolveText((Entry) entry),
            28
        );
        builder.setHoverEvent(new ShowText(NebulaChatLogger.resolveLabelComponent(hoverStr)));
        return ChatComponentBuilder.buildDefault(builder, null, 1, null);
    }

    public static final CharSequence resolveText(Entry entry) {
        String roomName = (String) entry.getKey();
        List<?> samples = (List<?>) entry.getValue();
        long totalMs = 0L;
        for (Object item : samples) {
            Pair<?, ?> sample = (Pair<?, ?>) item;
            totalMs += ((Number) sample.getFirst()).longValue();
        }
        return "\u00a7f" + roomName + " \u00a7a- \u00a79" + KotlinStdlib.durationToString(DurationKt.toDuration(totalMs, DurationUnit.MILLISECONDS));
    }

    public static final CharSequence resolveText(String playerName, Entry entry) {
        RoomData roomData = (RoomData) entry.getKey();
        Set<?> participants = (Set<?>) entry.getValue();
        if (participants.size() == 1) {
            return "\u00a7f" + roomData.getName();
        }
        List<String> teammates = new ArrayList<>();
        for (Object memberObj : participants) {
            String member = (String) memberObj;
            if (!Objects.equals(member, playerName)) {
                teammates.add(member);
            }
        }
        return "\u00a7f" + roomData.getName() + " \u00a77with " + KotlinStringUtils.joinToString(teammates, "\u00a7r, ");
    }

    private Integer fetchSecretsFromHypixel(String uuid) {
        String responseBody = HypixelApiClient.INSTANCE.resolveText("https://api.hypixel.net/v2/skyblock/profiles?uuid=" + uuid);
        Json json = NebulaRuntime.getJSON();
        json.getSerializersModule();
        JsonObject root = (JsonObject) json.decodeFromString(JsonObject.Companion.serializer(), responseBody);
        if (!getBooleanProperty(root, "success")) {
            return null;
        }
        JsonObject selectedProfile = findSelectedProfile(root);
        if (selectedProfile == null) {
            return null;
        }
        return extractMemberDungeonSecrets(selectedProfile, uuid.replace("-", ""));
    }

    private static boolean getBooleanProperty(JsonObject object, String key) {
        JsonElement elem = (JsonElement) KotlinStdlib.jsonObjectGet(object, key);
        if (elem == null) {
            return false;
        }
        JsonPrimitive primitive = JsonElementKt.getJsonPrimitive(elem);
        return primitive != null && Objects.equals(JsonElementKt.getBooleanOrNull(primitive), true);
    }

    private static JsonObject findSelectedProfile(JsonObject root) {
        JsonElement profilesElem = (JsonElement) KotlinStdlib.jsonObjectGet(root, "profiles");
        JsonArray profiles = profilesElem != null ? JsonElementKt.getJsonArray(profilesElem) : null;
        if (profiles == null) {
            return null;
        }
        for (JsonElement element : profiles) {
            JsonObject profileObj = JsonElementKt.getJsonObject(element);
            if (getBooleanProperty(profileObj, "selected")) {
                return profileObj;
            }
        }
        return null;
    }

    private static Integer extractMemberDungeonSecrets(JsonObject selectedProfile, String compactUuid) {
        JsonObject members = getNestedObject(selectedProfile, "members");
        JsonObject member = members != null ? getNestedObject(members, compactUuid) : null;
        JsonObject dungeons = member != null ? getNestedObject(member, "dungeons") : null;
        if (dungeons == null) {
            return 0;
        }
        JsonElement secretsElem = (JsonElement) KotlinStdlib.jsonObjectGet(dungeons, "secrets");
        JsonPrimitive primitive = secretsElem != null ? JsonElementKt.getJsonPrimitive(secretsElem) : null;
        Integer secrets = primitive != null ? JsonElementKt.getIntOrNull(primitive) : null;
        return secrets != null ? secrets : 0;
    }

    private static JsonObject getNestedObject(JsonObject parent, String key) {
        JsonElement elem = (JsonElement) KotlinStdlib.jsonObjectGet(parent, key);
        return elem != null ? JsonElementKt.getJsonObject(elem) : null;
    }

    public final void updateEntry(DungeonGridCell cell, DungeonRoomCheckmark previous, DungeonRoomCheckmark updated) {
        if (!(cell instanceof DungeonRoom dungeonRoom)) {
            return;
        }
        if (!NebulaRuntime.isPayloadAlt(updated, (Object[]) CLEARED_CHECKMARKS) || previous == DungeonRoomCheckmark.CLEARED) {
            return;
        }
        String roomName = dungeonRoom.getData().getName();
        Set<String> presentPlayers = new LinkedHashSet<>();
        for (Entry<?, ?> entry : ((Map<?, ?>) DungeonScannerFeature.INSTANCE.getEntriesMap()).entrySet()) {
            DungeonPlayer player = (DungeonPlayer) entry.getValue();
            if (!Objects.equals(player.getSymbol(), "") && Objects.equals(player.getDead(), roomName)) {
                presentPlayers.add(player.getSymbol());
            }
        }
        entriesMap.put(dungeonRoom.getData(), presentPlayers);
    }

    public final void updateSummaryFormatter() {
        long elapsedMs = System.currentTimeMillis() - DungeonScannerFeature.CannotRenameState.INSTANCE.getSecondaryTimestamp();
        for (Entry<?, ?> entry : ((Map<?, ?>) DungeonScannerFeature.INSTANCE.getEntriesMap()).entrySet()) {
            DungeonPlayer player = (DungeonPlayer) entry.getValue();
            player.getItems().add(new Pair<>(elapsedMs - player.getTimestamp(), player.getFallbackText()));
        }
        CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new FailedGetTask(null));
    }

    public static final class Helper implements CacheLoader<String, Integer> {
        public static final Helper INSTANCE = new Helper();

        private Helper() {
        }

        public final Integer resolveCount(String uuid) {
            return DungeonTeamSummaryFormatter.resolveCount(DungeonTeamSummaryFormatter.INSTANCE, uuid);
        }

        @Override
        public Integer load(String key) {
            return this.resolveCount(key);
        }
    }

    public static final class FailedGetTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;

        public FailedGetTask(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object resultObj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            try {
                switch (this.label) {
                    case 0 -> {
                        ResultKt.throwOnFailure(resultObj);
                        getEntryCache().cleanUp();
                        long timeout = DurationKt.toDuration(5, DurationUnit.SECONDS);
                        Function2 asyncTask = new AsyncTask(null);
                        this.label = 1;
                        Object outcome = KotlinReflectBridge.TimeoutKt_withTimeout_KLykuaI(timeout, asyncTask, this);
                        if (outcome == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                    case 1 -> ResultKt.throwOnFailure(resultObj);
                    default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
            } catch (Exception ex) {
                NebulaRuntime.resetText("Failed to get players run stats!", ex);
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object receiver, Continuation continuation) {
            return new FailedGetTask(continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((FailedGetTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object scope, Object continuation) {
            return this.invokeCoroutine((CoroutineScope) scope, (Continuation) continuation);
        }

        public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
            public Object state;
            public Object secondaryState;
            public Object altState;
            public Object fallbackState;
            public int label;
            public Object receiver;

            public AsyncTask(Continuation continuation) {
                super(2, continuation);
            }

            @Override
            public final Object invokeSuspend(Object resultObj) {
                CoroutineScope scope = (CoroutineScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Iterable<?> deferredList;
                Iterator<?> iterator;
                switch (this.label) {
                    case 0 -> {
                        ResultKt.throwOnFailure(resultObj);
                        Map<?, ?> scannerPlayers = DungeonScannerFeature.INSTANCE.getEntriesMap();
                        List<Deferred<?>> tasks = new ArrayList<>(scannerPlayers.size());
                        for (Entry<?, ?> entry : scannerPlayers.entrySet()) {
                            DungeonPlayer player = (DungeonPlayer) entry.getValue();
                            tasks.add(CoroutineUtils.async(scope, new SecondaryAsyncTask(player, null)));
                        }
                        deferredList = tasks;
                        iterator = deferredList.iterator();
                    }
                    case 1 -> {
                        iterator = (Iterator<?>) this.secondaryState;
                        deferredList = (Iterable<?>) this.state;
                        ResultKt.throwOnFailure(resultObj);
                        Triple<?, ?, ?> awaited = (Triple<?, ?, ?>) resultObj;
                        updateDungeonTeam(
                            DungeonTeamSummaryFormatter.INSTANCE,
                            (String) awaited.component1(),
                            (DungeonPlayer) awaited.component2(),
                            (Integer) awaited.component3()
                        );
                    }
                    default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                while (iterator.hasNext()) {
                    Object rawDeferred = iterator.next();
                    Deferred<?> deferred = (Deferred<?>) rawDeferred;
                    this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                    this.state = SpillingKt.nullOutSpilledVariable(deferredList);
                    this.secondaryState = iterator;
                    this.altState = SpillingKt.nullOutSpilledVariable(rawDeferred);
                    this.fallbackState = SpillingKt.nullOutSpilledVariable(deferred);
                    this.label = 1;
                    Object awaitedObj = deferred.await(this);
                    if (awaitedObj == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    Triple<?, ?, ?> triple = (Triple<?, ?, ?>) awaitedObj;
                    updateDungeonTeam(
                        DungeonTeamSummaryFormatter.INSTANCE,
                        (String) triple.component1(),
                        (DungeonPlayer) triple.component2(),
                        (Integer) triple.component3()
                    );
                }
                return Unit.INSTANCE;
            }

            @Override
            public final Continuation create(Object receiverObj, Continuation continuation) {
                AsyncTask task = new AsyncTask(continuation);
                task.receiver = receiverObj;
                return task;
            }

            public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object scope, Object continuation) {
                return this.invokeCoroutine((CoroutineScope) scope, (Continuation) continuation);
            }

            public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
                public int label;
                public final DungeonPlayer dungeonPlayer;

                public SecondaryAsyncTask(DungeonPlayer dungeonPlayer, Continuation continuation) {
                    super(2, continuation);
                    this.dungeonPlayer = dungeonPlayer;
                }

                @Override
                public final Object invokeSuspend(Object resultObj) {
                    if (this.label != 0) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    ResultKt.throwOnFailure(resultObj);
                    return new Triple<>(
                        this.dungeonPlayer.getSymbol(),
                        this.dungeonPlayer,
                        DungeonTeamSummaryFormatter.INSTANCE.resolveEntryCache(this.dungeonPlayer.getAltText())
                    );
                }

                @Override
                public final Continuation create(Object receiverObj, Continuation continuation) {
                    return new SecondaryAsyncTask(this.dungeonPlayer, continuation);
                }

                public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
                    return ((SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
                }

                @Override
                public Object invoke(Object scope, Object continuation) {
                    return this.invokeCoroutine((CoroutineScope) scope, (Continuation) continuation);
                }
            }
        }
    }
}
