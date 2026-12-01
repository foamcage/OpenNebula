package zip.nebula.client.feature.dungeonutils.qol;

import com.github.benmanes.caffeine.cache.CacheLoader;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Triple;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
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
import zip.nebula.client.network.http.HypixelApiClient;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.ChatComponentBuilder;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.network.chat.HoverEvent;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.dungeonutils.map.DungeonGridCell;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonPlayer;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCategory;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCheckmark;
import zip.nebula.client.feature.dungeonutils.room.RoomData;
public final class DungeonTeamSummaryFormatter {

    public static final DungeonTeamSummaryFormatter INSTANCE = new DungeonTeamSummaryFormatter();

    public static final Map entriesMap = new LinkedHashMap();

    public static final LoadingCache entryCache = Caffeine.newBuilder().expireAfterWrite(Duration.ofMinutes(1L)).build(DungeonTeamSummaryFormatter.Helper.INSTANCE);

    public static final Integer resolveCount(DungeonTeamSummaryFormatter dungeonTeamSummaryFormatter, String str) {
        return dungeonTeamSummaryFormatter.resolveCount(str);
    }

    public static final LoadingCache getEntryCache() {
        return entryCache;
    }

    public static final CharSequence resolveText(Entry entry) {
        String key = (String) entry.getKey();
        List value = (List) entry.getValue();
        Iterable iterable = value;
        long val = 0L;
        for (Object item : iterable) {
            Pair pair = (Pair) item;
            long val2 = ((Number) pair.getFirst()).longValue();
            val += val2;
        }
        return "\u00a7f" + key + " \u00a7a- \u00a79" + KotlinStdlib.durationToString(DurationKt.toDuration(val, DurationUnit.MILLISECONDS));
    }

    private void updateText(String str, DungeonPlayer dungeonPlayer, Integer intVal) {
        MutableComponent mutableComponent = NebulaChatLogger.resolveLabelComponent("\u00a79" + (intVal != null && dungeonPlayer.getSecondaryCount() != null ? intVal - dungeonPlayer.getSecondaryCount() : "Unknown") + " \u00a7fsecrets");
        Map map = entriesMap;
        int idx = 0;
        Map map2 = new LinkedHashMap();
        for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            if (((Set) entry2.getValue()).contains(str)) {
                map2.put(entry2.getKey(), entry2.getValue());
            }
        }
        int index = 0;
        Map map3 = new LinkedHashMap();
        for (Entry entry3 : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
            if (((Set) entry3.getValue()).size() == 1) {
                map3.put(entry3.getKey(), entry3.getValue());
            }
        }
        idx = map2.size();
        index = map3.size();
        ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
        chatComponentBuilder.setText("\u00a79" + (map3.size() != map2.size() ? index + "-" + idx : idx) + " \u00a7frooms");
        Iterable entries = entriesMap.entrySet();
        Collection list = new ArrayList();
        for (Object item : entries) {
            Entry entry4 = (Entry) item;
            DungeonRoomCategory type = ((RoomData) entry4.getKey()).getType();
            DungeonRoomCategory[] dungeonRoomCategorys = new DungeonRoomCategory[] { DungeonRoomCategory.BLOOD, DungeonRoomCategory.ENTRANCE, DungeonRoomCategory.FAIRY };
            if (!NebulaRuntime.isPayloadAlt(type, dungeonRoomCategorys) && ((Set) entry4.getValue()).contains(str)) {
                list.add(item);
            }
        }
        Component component = NebulaChatLogger.resolveLabelComponent(KotlinStdlib.joinToString((List) list, "\n", str + "'s \u00a7eRooms Cleared:\n", null, 0, null, ((kotlin.jvm.functions.Function1) entry -> DungeonTeamSummaryFormatter.resolveText(str, (java.util.Map.Entry) entry)), 28));
        chatComponentBuilder.setHoverEvent(new ShowText(component));
        MutableComponent mutableComponent2 = ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null);
        ChatComponentBuilder chatComponentBuilder2 = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
        chatComponentBuilder2.setText("\u00a7fRoom Times");
        Iterable items = dungeonPlayer.getItems();
        Map map4 = new LinkedHashMap();
        for (Object item2 : items) {
            Pair pair = (Pair) item2;
            String second = (String) pair.getSecond();
            Object obj = map4.get(second);
            Object item3;
            if (obj == null) {
                List list2 = new ArrayList();
                map4.put(second, list2);
                item3 = list2;
            } else {
                item3 = obj;
            }
            List list3 = (List) item3;
            list3.add(item2);
        }
        Component component2 = NebulaChatLogger.resolveLabelComponent(KotlinStdlib.joinToString(map4.entrySet(), "\n", str + "'s \u00a7eRoom Times:\n", null, 0, null, ((kotlin.jvm.functions.Function1) entry -> DungeonTeamSummaryFormatter.resolveText((java.util.Map.Entry) entry)), 28));
        chatComponentBuilder2.setHoverEvent(new ShowText(component2));
        MutableComponent mutableComponent3 = ChatComponentBuilder.buildDefault(chatComponentBuilder2, null, 1, null);
        MutableComponent mutableComponent4 = NebulaChatLogger.resolveLabelComponent("\u00a79" + dungeonPlayer.getCount() + " \u00a7fdeaths");
        NebulaChatLogger.processDisplayComponent(NebulaChatLogger.resolveLabelComponent("\u00a7d" + str + " \u00a7fcleared ").append(mutableComponent2).append(" \u00a7d| ").append(mutableComponent3).append(" \u00a7d| ").append(mutableComponent).append(" \u00a7d| ").append(mutableComponent4));
    }

    public final Map getEntriesMap() {
        return entriesMap;
    }

    public static final void updateDungeonTeam(DungeonTeamSummaryFormatter dungeonTeamSummaryFormatter, String str, DungeonPlayer dungeonPlayer, Integer intVal) {
        dungeonTeamSummaryFormatter.updateText(str, dungeonPlayer, intVal);
    }

    private Integer resolveCount(String str) {
        Object obj = null;
        JsonObject jsonObj;
        boolean flag;
        label74: {
            String text = HypixelApiClient.INSTANCE.resolveText("https://api.hypixel.net/v2/skyblock/profiles?uuid=" + str);
            Json json = NebulaRuntime.getJSON();
            json.getSerializersModule();
            jsonObj = (JsonObject) json.decodeFromString(JsonObject.Companion.serializer(), text);
            JsonElement jsonElem = (JsonElement) KotlinStdlib.jsonObjectGet(jsonObj, "success");
            if (jsonElem != null) {
                JsonPrimitive jsonPrimitive = JsonElementKt.getJsonPrimitive(jsonElem);
                if (jsonPrimitive != null) {
                    flag = Objects.equals(JsonElementKt.getBooleanOrNull(jsonPrimitive), true);
                    break label74;
                }
            }
            flag = false;
        }
        if (!flag) {
            return null;
        } else {
            JsonElement jsonElem2 = (JsonElement) KotlinStdlib.jsonObjectGet(jsonObj, "profiles");
            if (jsonElem2 != null) {
                JsonArray jsonArray = JsonElementKt.getJsonArray(jsonElem2);
                if (jsonArray != null) {
                    Iterable iterable = jsonArray;
                    Iterator it = iterable.iterator();
                    obj = null;
                    while (it.hasNext()) {
                        Object item;
                        label61: {
                            item = it.next();
                            JsonElement jsonElem3 = (JsonElement) item;
                            JsonElement jsonElem4 = (JsonElement) KotlinStdlib.jsonObjectGet(JsonElementKt.getJsonObject(jsonElem3), "selected");
                            if (jsonElem4 != null) {
                                JsonPrimitive jsonPrimitive2 = JsonElementKt.getJsonPrimitive(jsonElem4);
                                if (jsonPrimitive2 != null) {
                                    flag = Objects.equals(JsonElementKt.getBooleanOrNull(jsonPrimitive2), true);
                                    break label61;
                                }
                            }
                            flag = false;
                        }
                        if (flag) {
                            obj = item;
                            break;
                        }
                    }
                    JsonElement jsonElem5 = (JsonElement) obj;
                    if ((JsonElement) obj != null) {
                        JsonElement jsonElem6 = jsonElem5;
                        JsonElement jsonElem7 = (JsonElement) KotlinStdlib.jsonObjectGet(JsonElementKt.getJsonObject((JsonElement) KotlinStdlib.jsonObjectGet(JsonElementKt.getJsonObject((JsonElement) KotlinStdlib.jsonObjectGet(JsonElementKt.getJsonObject(jsonElem6), "members")), str.replace("-", ""))), "dungeons");
                        if (jsonElem7 != null) {
                            JsonObject jsonObject = JsonElementKt.getJsonObject(jsonElem7);
                            if (jsonObject != null) {
                                JsonElement jsonElem8 = (JsonElement) KotlinStdlib.jsonObjectGet(jsonObject, "secrets");
                                if (jsonElem8 != null) {
                                    JsonPrimitive jsonPrimitive3 = JsonElementKt.getJsonPrimitive(jsonElem8);
                                    if (jsonPrimitive3 != null) {
                                        Integer intOrNull = JsonElementKt.getIntOrNull(jsonPrimitive3);
                                        if (intOrNull != null) {
                                            return intOrNull;
                                        }
                                    }
                                }
                            }
                        }
                        return 0;
                    }
                }
            }
            return null;
        }
    }

    public final void updateEntry(DungeonGridCell dungeonGridCell, DungeonRoomCheckmark dungeonRoomCheckmark, DungeonRoomCheckmark dungeonRoomCheckmark2) {
        if (dungeonGridCell instanceof DungeonRoom) {
            DungeonRoomCheckmark[] dungeonRoomCheckmarks = new DungeonRoomCheckmark[] { DungeonRoomCheckmark.CLEARED, DungeonRoomCheckmark.GREEN };
            if (NebulaRuntime.isPayloadAlt(dungeonRoomCheckmark2, dungeonRoomCheckmarks) && dungeonRoomCheckmark != DungeonRoomCheckmark.CLEARED) {
                Map entriesMap2 = DungeonScannerFeature.INSTANCE.getEntriesMap();
                Collection list = new ArrayList(entriesMap2.size());
                for (Entry entry : ((Iterable<java.util.Map.Entry>)(entriesMap2.entrySet()))) {
                    list.add(new Pair(((DungeonPlayer) entry.getValue()).getSymbol(), ((DungeonPlayer) entry.getValue()).getDead()));
                }
                List list2 = (List) list;
                entriesMap2 = entriesMap;
                RoomData data = ((DungeonRoom) dungeonGridCell).getData();
                Iterable iterable = list2;
                Collection list3 = new ArrayList();
                for (Object item : iterable) {
                    Pair pair = (Pair) item;
                    if (!Objects.equals(pair.getFirst(), "") && Objects.equals(pair.getSecond(), ((DungeonRoom) dungeonGridCell).getData().getName())) {
                        list3.add(item);
                    }
                }
                iterable = (List) list3;
                list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item2 : iterable) {
                    Pair pair2 = (Pair) item2;
                    list3.add((String) pair2.getFirst());
                }
                Set set = CollectionsKt.toSet((List) list3);
                entriesMap2.put(data, set);
            }
        }
    }

    public final Integer resolveEntryCache(String str) {
        return (Integer) entryCache.get(str);
    }

    public final void updateSummaryFormatter() {
        long val = System.currentTimeMillis() - DungeonScannerFeature.CannotRenameState.INSTANCE.getSecondaryTimestamp();
        Map entriesMap2 = DungeonScannerFeature.INSTANCE.getEntriesMap();
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(entriesMap2.entrySet()))) {
            ((DungeonPlayer) entry.getValue()).getItems().add(new Pair(val - ((DungeonPlayer) entry.getValue()).getTimestamp(), ((DungeonPlayer) entry.getValue()).getFallbackText()));
        }
        CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new DungeonTeamSummaryFormatter.FailedGetTask(null));
    }

    public static final CharSequence resolveText(String str, Entry entry) {
        RoomData key = (RoomData) entry.getKey();
        Set value = (Set) entry.getValue();
        CharSequence text;
        if (value.size() == 1) {
            text = "\u00a7f" + key.getName();
        } else {
            String name = key.getName();
            Iterable iterable = value;
            String text2 = name;
            Collection list = new ArrayList();
            for (Object item : iterable) {
                String text3 = (String) item;
                if (!Objects.equals(text3, str)) {
                    list.add(item);
                }
            }
            text = "\u00a7f" + text2 + " \u00a77with " + KotlinStringUtils.joinToString((List) list, "\u00a7r, ");
        }
        return text;
    }

    public static final class Helper implements CacheLoader {

        public static final DungeonTeamSummaryFormatter.Helper INSTANCE = new DungeonTeamSummaryFormatter.Helper();

        public final Integer resolveCount(String str) {
            return DungeonTeamSummaryFormatter.resolveCount(DungeonTeamSummaryFormatter.INSTANCE, str);
        }

        @Override
        public Object load(Object obj) {
            return this.resolveCount((String) obj);
        }
    }

    public static final class FailedGetTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public FailedGetTask(Continuation continuation) {
            super(2, continuation);
        }

        // $VF: Handled exception range with multiple entry points by splitting it
        // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
        @Override
        public final Object invokeSuspend(Object obj) {
            Exception ex;
            label33: {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        try {
                            DungeonTeamSummaryFormatter.getEntryCache().cleanUp();
                            long val = DurationKt.toDuration(5, DurationUnit.SECONDS);
                            Function2 asyncTask = new DungeonTeamSummaryFormatter.FailedGetTask.AsyncTask(null);
                            Continuation continuation = this;
                            this.label = 1;
                            ex = (Exception) KotlinReflectBridge.TimeoutKt_withTimeout_KLykuaI(val, asyncTask, continuation);
                        } catch (Exception ex2) {
                            ex = ex2;
                            break label33;
                        }
                        if (ex == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        try {
                            ResultKt.throwOnFailure(obj);
                            break;
                        } catch (Exception ex3) {
                            ex = ex3;
                            break label33;
                        }
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                try {
                    return Unit.INSTANCE;
                } catch (Exception ex4) {
                    ex = ex4;
                }
            }
            Exception ex5 = ex;
            NebulaRuntime.resetText("Failed to get players run stats!", ex5);
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new DungeonTeamSummaryFormatter.FailedGetTask(continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((DungeonTeamSummaryFormatter.FailedGetTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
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

            // $VF: Irreducible bytecode was duplicated to produce valid code
            @Override
            public final Object invokeSuspend(Object obj) {
                CoroutineScope receiver2 = (CoroutineScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Iterable iterable;
                Iterator it;
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        Map entriesMap2 = DungeonScannerFeature.INSTANCE.getEntriesMap();
                        boolean flag = false;
                        Collection list = new ArrayList(entriesMap2.size());
                        boolean matched = false;
                        for (Entry entry : ((Iterable<java.util.Map.Entry>)(entriesMap2.entrySet()))) {
                            DungeonPlayer value = (DungeonPlayer) entry.getValue();
                            list.add(CoroutineUtils.async(receiver2, new DungeonTeamSummaryFormatter.FailedGetTask.AsyncTask.SecondaryAsyncTask(value, null)));
                        }
                        iterable = (List) list;
                        flag = false;
                        it = iterable.iterator();
                        break;
                    case 1:
                        boolean matched2 = false;
                        boolean matched3 = false;
                        Deferred fallbackState2 = (Deferred) this.fallbackState;
                        Object altState2 = this.altState;
                        it = (Iterator) this.secondaryState;
                        iterable = (Iterable) this.state;
                        ResultKt.throwOnFailure(obj);
                        Triple triple = (Triple) obj;
                        String str = (String) triple.component1();
                        DungeonPlayer dungeonPlayer = (DungeonPlayer) triple.component2();
                        Integer intVal = (Integer) triple.component3();
                        DungeonTeamSummaryFormatter.updateDungeonTeam(DungeonTeamSummaryFormatter.INSTANCE, str, dungeonPlayer, intVal);
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                while (it.hasNext()) {
                    Object item = it.next();
                    Deferred deferred = (Deferred) item;
                    this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                    this.state = SpillingKt.nullOutSpilledVariable(iterable);
                    this.secondaryState = it;
                    this.altState = SpillingKt.nullOutSpilledVariable(item);
                    this.fallbackState = SpillingKt.nullOutSpilledVariable(deferred);
                    this.label = 1;
                    Object item2 = deferred.await(this);
                    if (item2 == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    Triple triple2 = (Triple) item2;
                    String text = (String) triple2.component1();
                    DungeonPlayer dungeonPlayer2 = (DungeonPlayer) triple2.component2();
                    Integer intVal2 = (Integer) triple2.component3();
                    DungeonTeamSummaryFormatter.updateDungeonTeam(DungeonTeamSummaryFormatter.INSTANCE, text, dungeonPlayer2, intVal2);
                }
                return Unit.INSTANCE;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                DungeonTeamSummaryFormatter.FailedGetTask.AsyncTask asyncTask = new DungeonTeamSummaryFormatter.FailedGetTask.AsyncTask(continuation);
                asyncTask.receiver = obj;
                return asyncTask;
            }

            public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((DungeonTeamSummaryFormatter.FailedGetTask.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
            }

            public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

                public int label;

                public final DungeonPlayer dungeonPlayer;

                public SecondaryAsyncTask(DungeonPlayer dungeonPlayer2, Continuation continuation) {
                    super(2, continuation);
                    this.dungeonPlayer = dungeonPlayer2;
                }

                @Override
                public final Object invokeSuspend(Object obj) {
                    switch(this.label) {
                        case 0:
                            ResultKt.throwOnFailure(obj);
                            return new Triple(this.dungeonPlayer.getSymbol(), this.dungeonPlayer, DungeonTeamSummaryFormatter.INSTANCE.resolveEntryCache(this.dungeonPlayer.getAltText()));
                        default:
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                }

                @Override
                public final Continuation create(Object obj, Continuation continuation) {
                    return new DungeonTeamSummaryFormatter.FailedGetTask.AsyncTask.SecondaryAsyncTask(this.dungeonPlayer, continuation);
                }

                public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
                    return ((DungeonTeamSummaryFormatter.FailedGetTask.AsyncTask.SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
                }

                @Override
                public Object invoke(Object obj, Object obj2) {
                    return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
                }
            }
        }
    }
}
