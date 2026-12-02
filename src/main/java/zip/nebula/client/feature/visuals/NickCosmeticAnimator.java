package zip.nebula.client.feature.visuals;

import io.ktor.client.HttpClient;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.request.UtilsKt;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpStatement;
import io.ktor.http.HttpMethod;
import io.ktor.util.reflect.TypeInfo;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KType;
import kotlin.reflect.KTypeProjection;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.DelayKt;
import net.minecraft.client.StringSplitter;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.StringDecomposer;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.network.dto.feature.CosmeticDTO;
import zip.nebula.client.network.dto.feature.CosmeticDataDTO;
import zip.nebula.client.network.dto.feature.Nick;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.DynamicTextStyleHelper;
import zip.nebula.client.util.text.LegacyColorTextParser;
import zip.nebula.client.util.text.RichFormattedCharSequence;

public final class NickCosmeticAnimator {
    private static final String NICK_PROTECT_ID = "nick-protect";

    public static final HashMap<String, NickCosmetic> cacheMap = new HashMap<>();
    public static final HashMap<String, AnimationState> cacheMapPrimary = new HashMap<>();
    public static volatile Set<String> itemSet = SetsKt.emptySet();
    public static volatile IntOpenHashSet intOpenHashSet = new IntOpenHashSet();
    public static final ThreadLocal<IntOpenHashSetHolder> threadLocal = ThreadLocal.withInitial(IntOpenHashSetHolder::new);

    private NickCosmeticAnimator() {
    }

    public static Set<String> getItemSet() {
        return itemSet;
    }

    public static void setItemSet(Set<String> updatedSet) {
        itemSet = updatedSet;
    }

    public static boolean hasCandidateInFormattedText(FormattedText text, boolean allowWhenEnabled) {
        IntOpenHashSet hashes = intOpenHashSet;
        if (hashes.isEmpty() && !allowWhenEnabled) {
            return false;
        }
        IntOpenHashSetHolder sink = acquireSink();
        try {
            sink.applyIntOpenHashSet(hashes);
            StringDecomposer.iterateFormatted(text, Style.EMPTY, sink);
            return sink.isEnabled();
        } finally {
            sink.setEnabledAux(false);
        }
    }

    public static boolean hasCandidateInString(String str) {
        IntOpenHashSet hashes = intOpenHashSet;
        if (hashes.isEmpty()) {
            return false;
        }
        IntOpenHashSetHolder sink = acquireSink();
        try {
            sink.applyIntOpenHashSet(hashes);
            sink.canHandleLabel(str);
            return sink.isEnabled();
        } finally {
            sink.setEnabledAux(false);
        }
    }

    public static boolean hasCandidateInCharSequence(FormattedCharSequence sequence, boolean allowWhenEnabled) {
        IntOpenHashSet hashes = intOpenHashSet;
        if (hashes.isEmpty() && !allowWhenEnabled) {
            return false;
        }
        IntOpenHashSetHolder sink = acquireSink();
        try {
            sink.applyIntOpenHashSet(hashes);
            sequence.accept(sink);
            return sink.isEnabled();
        } finally {
            sink.setEnabledAux(false);
        }
    }

    private static IntOpenHashSetHolder acquireSink() {
        IntOpenHashSetHolder holder = threadLocal.get();
        IntOpenHashSetHolder effective = holder.isEnabledAux() ? new IntOpenHashSetHolder() : holder;
        effective.setEnabledAux(true);
        return effective;
    }

    public static IntOpenHashSet rebuildActiveHashes(boolean includeDevBadges) {
        IntOpenHashSet updated = new IntOpenHashSet();
        for (String name : cacheMap.keySet()) {
            updated.add(name.hashCode());
        }
        if (NebulaClient.INSTANCE.isDevUser() && includeDevBadges) {
            for (String devUser : itemSet) {
                updated.add(devUser.hashCode());
            }
        }
        intOpenHashSet = updated;
        return updated;
    }

    public static void removeCosmeticByDto(CosmeticDTO cosmeticDTO) {
        removeMatchingNonLocalEntries(cosmeticDTO.getUuid());
        cacheMapPrimary.remove(cosmeticDTO.getName());
    }

    public static void replaceAllCosmetics(List cosmetics) {
        cacheMap.entrySet().removeIf(entry -> !Objects.equals(entry.getValue().getId(), NICK_PROTECT_ID));
        cacheMapPrimary.clear();
        for (Object item : cosmetics) {
            registerCosmetic((CosmeticDTO) item);
        }
    }

    public static boolean registerCosmetic(CosmeticDTO cosmeticDTO) {
        if (!(cosmeticDTO.getData() instanceof CosmeticDataDTO.NickData nickData)) {
            return false;
        }
        NickCosmetic existing = cacheMap.get(cosmeticDTO.getName());
        if (existing != null && Objects.equals(existing.getId(), NICK_PROTECT_ID)) {
            return false;
        }
        removeMatchingNonLocalEntries(cosmeticDTO.getUuid());
        cacheMapPrimary.remove(cosmeticDTO.getName());

        List<Nick> converted = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(nickData.getNicks(), 10));
        for (Object raw : nickData.getNicks()) {
            Nick source = (Nick) raw;
            String formattedNick = source.getNick().replace("&", "\u00a7");
            String rawPrefix = source.getPrefix();
            String formattedPrefix = rawPrefix != null ? rawPrefix.replace("&", "\u00a7") : null;
            converted.add(new Nick(formattedNick, formattedPrefix, source.getDelay()));
        }
        cacheMap.put(
            cosmeticDTO.getName(),
            new NickCosmetic(cosmeticDTO.getId(), cosmeticDTO.getUuid(), cosmeticDTO.getName(), converted)
        );
        return true;
    }

    private static void removeMatchingNonLocalEntries(UUID uuid) {
        cacheMap.entrySet().removeIf(entry -> {
            NickCosmetic val = entry.getValue();
            boolean shouldRemove = !Objects.equals(val.getId(), NICK_PROTECT_ID) && Objects.equals(val.getUuid(), uuid);
            if (shouldRemove) {
                cacheMapPrimary.remove(val.getName());
            }
            return shouldRemove;
        });
    }

    public static boolean removeLocalNick(String username) {
        NickCosmetic existing = cacheMap.get(username);
        if (existing != null && Objects.equals(existing.getId(), NICK_PROTECT_ID)) {
            cacheMap.remove(username);
            return true;
        }
        return false;
    }

    public static boolean putLocalNick(String username, String replacement) {
        NickCosmetic existing = cacheMap.get(username);
        if (existing != null && Objects.equals(existing.getId(), NICK_PROTECT_ID)) {
            Nick single = (Nick) CollectionsKt.singleOrNull(existing.getNicks());
            if (single != null && Objects.equals(single.getNick(), replacement)) {
                return false;
            }
        }
        List<Nick> nicks = CollectionsKt.listOf(new Nick(replacement, null, 0));
        cacheMap.put(username, new NickCosmetic(NICK_PROTECT_ID, new UUID(0L, 0L), username, nicks));
        return true;
    }

    public static NickHolder resolveNickHolder(String username, Function1 selector) {
        NickCosmetic cosmetic = cacheMap.get(username);
        boolean hasDevBadge = NebulaClient.INSTANCE.isDevUser()
            && ClientGeneralSettings.INSTANCE.getShowNebulaBadges()
            && itemSet.contains(username);
        Nick nick = cosmetic != null ? (Nick) selector.invoke(cosmetic) : null;
        if (nick == null && !hasDevBadge) {
            return null;
        }
        return new NickHolder(nick, hasDevBadge, cosmetic != null && cosmetic.isReady());
    }

    public static Nick resolveAnimatedNick(NickCosmetic cosmetic) {
        if (cosmetic.getNicks().isEmpty()) {
            return null;
        }
        if (!cosmetic.isReady() || cosmetic.getNicks().size() == 1) {
            return (Nick) cosmetic.getNicks().get(0);
        }
        AnimationState animState = cacheMapPrimary.computeIfAbsent(
            cosmetic.getName(), key -> new AnimationState(0, System.currentTimeMillis())
        );
        Nick current = (Nick) cosmetic.getNicks().get(animState.getCurrentIndex());
        long nowMs = System.currentTimeMillis();
        if (nowMs - animState.getLastSwitchTime() >= (long) current.getDelay()) {
            animState.setCurrentIndex((animState.getCurrentIndex() + 1) % cosmetic.getNicks().size());
            animState.setLastSwitchTime(nowMs);
        }
        return (Nick) cosmetic.getNicks().get(animState.getCurrentIndex());
    }

    public static Nick resolveWidestNick(
        NickCosmetic cosmetic,
        RichFormattedCharSequence seq,
        int prefixStart,
        int prefixEnd,
        int userStart,
        RichFormattedCharSequence defaultPrefixSlice
    ) {
        if (!cosmetic.isReady()) {
            return (Nick) CollectionsKt.firstOrNull(cosmetic.getNicks());
        }
        Iterator it = cosmetic.getNicks().iterator();
        if (!it.hasNext()) {
            return null;
        }
        StringSplitter splitter = MinecraftAccessor.getInstance().font.getSplitter();
        float fallbackPrefixWidth = prefixEnd >= 0 ? splitter.stringWidth(defaultPrefixSlice) : 0.0F;
        Nick bestNick = (Nick) it.next();
        float bestWidth = measureNickWidth(splitter, bestNick, seq, prefixStart, prefixEnd, userStart, fallbackPrefixWidth);
        while (it.hasNext()) {
            Nick candidate = (Nick) it.next();
            float candidateWidth = measureNickWidth(splitter, candidate, seq, prefixStart, prefixEnd, userStart, fallbackPrefixWidth);
            if (Float.compare(bestWidth, candidateWidth) < 0) {
                bestNick = candidate;
                bestWidth = candidateWidth;
            }
        }
        return bestNick;
    }

    private static float measureNickWidth(
        StringSplitter splitter,
        Nick nick,
        RichFormattedCharSequence seq,
        int prefixStart,
        int prefixEnd,
        int userStart,
        float fallbackPrefixWidth
    ) {
        String prefix = nick.getPrefix();
        float prefixWidth = (prefix != null && prefixEnd >= 0)
            ? splitter.stringWidth(LegacyColorTextParser.INSTANCE.resolveText(prefix, seq.resolveTextStyle(prefixStart)))
            : fallbackPrefixWidth;
        float nameWidth = splitter.stringWidth(LegacyColorTextParser.INSTANCE.resolveText(nick.getNick(), seq.resolveTextStyle(userStart)));
        return prefixWidth + nameWidth;
    }

    public static final class NickHolder {
        public final Nick nick;
        public final boolean enabled;
        public final boolean enabledPrimary;

        public NickHolder(Nick nick, boolean enabled, boolean enabledPrimary) {
            this.nick = nick;
            this.enabled = enabled;
            this.enabledPrimary = enabledPrimary;
        }

        public final Nick getNick() { return this.nick; }
        public final boolean isEnabled() { return this.enabled; }
        public final boolean isEnabledPrimary() { return this.enabledPrimary; }
    }

    public static final class DataHolder {
        public final RichFormattedCharSequence context;
        public final boolean enabled;

        public DataHolder(RichFormattedCharSequence context, boolean enabled) {
            this.context = context;
            this.enabled = enabled;
        }

        public final RichFormattedCharSequence getContext() { return this.context; }
        public final boolean isEnabled() { return this.enabled; }
    }

    public static final class AnimationState {
        public int currentIndex;
        public long lastSwitchTime;

        public AnimationState(int currentIndex, long lastSwitchTime) {
            this.currentIndex = currentIndex;
            this.lastSwitchTime = lastSwitchTime;
        }

        public AnimationState(int idx, long lastSwitchTime, int mask, DefaultConstructorMarker marker) {
            this((mask & 1) != 0 ? 0 : idx, lastSwitchTime, (mask & 2) != 0);
        }

        private AnimationState(int idx, long lastSwitchTime, boolean defaultTime) {
            this(idx, defaultTime ? 0L : lastSwitchTime);
        }

        public AnimationState() {
            this(0, 0L, 3, null);
        }

        public final int getCurrentIndex() { return this.currentIndex; }
        public final void setCurrentIndex(int currentIndex) { this.currentIndex = currentIndex; }
        public final long getLastSwitchTime() { return this.lastSwitchTime; }
        public final void setLastSwitchTime(long lastSwitchTime) { this.lastSwitchTime = lastSwitchTime; }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof AnimationState that)) {
                return false;
            }
            return this.currentIndex == that.currentIndex && this.lastSwitchTime == that.lastSwitchTime;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(this.currentIndex) * 31 + Long.hashCode(this.lastSwitchTime);
        }

        @Override
        public String toString() {
            return "AnimationState(currentIndex=" + this.currentIndex + ", lastSwitchTime=" + this.lastSwitchTime + ")";
        }
    }

    public static final class NickCosmetic {
        public final String id;
        public final UUID uuid;
        public final String name;
        public final List nicks;

        public NickCosmetic(String id, UUID uuid, String name, List nicks) {
            this.id = id;
            this.uuid = uuid;
            this.name = name;
            this.nicks = nicks;
        }

        public final String getId() { return this.id; }
        public final UUID getUuid() { return this.uuid; }
        public final String getName() { return this.name; }
        public final List getNicks() { return this.nicks; }
        public final boolean isReady() { return this.nicks.size() > 1; }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof NickCosmetic that)) {
                return false;
            }
            return Objects.equals(this.id, that.id)
                && Objects.equals(this.uuid, that.uuid)
                && Objects.equals(this.name, that.name)
                && Objects.equals(this.nicks, that.nicks);
        }

        @Override
        public int hashCode() {
            int hash = this.id.hashCode();
            hash = hash * 31 + this.uuid.hashCode();
            hash = hash * 31 + this.name.hashCode();
            return hash * 31 + this.nicks.hashCode();
        }

        @Override
        public String toString() {
            return "NickCosmetic(id=" + this.id + ", uuid=" + this.uuid + ", name=" + this.name + ", nicks=" + this.nicks + ")";
        }
    }

    public static final class IntOpenHashSetHolder implements FormattedCharSink {
        public IntOpenHashSet intOpenHashSet = new IntOpenHashSet();
        public boolean enabled;
        public boolean enabledPrimary;
        public int count;
        public int tickCounter;
        public int countPrimary = -1;
        public int countSecondary;
        public int countFallback = -1;
        public boolean enabledSecondary;
        public boolean enabledFallback;
        public boolean enabledExtra;
        public int countExtra;
        public int tickCounterPrimary;
        public boolean enabledAux;

        public final boolean isEnabledAux() { return this.enabledAux; }
        public final void setEnabledAux(boolean enabledAux) { this.enabledAux = enabledAux; }

        public final boolean isEnabled() {
            this.updateWordState();
            this.updateUuidState();
            return this.enabled;
        }

        public final boolean canHandleLabel(String str) {
            for (int i = 0, len = str.length(); i < len; i++) {
                if (!this.canHandleCountPrimary(str.charAt(i))) {
                    return false;
                }
            }
            return true;
        }

        public final void applyIntOpenHashSet(IntOpenHashSet hashes) {
            this.intOpenHashSet = hashes;
            this.enabled = false;
            this.enabledPrimary = false;
            this.count = 0;
            this.tickCounter = 0;
            this.countPrimary = -1;
            this.countSecondary = 0;
            this.countFallback = -1;
            this.enabledSecondary = false;
            this.enabledFallback = false;
            this.enabledExtra = false;
            this.countExtra = 0;
            this.tickCounterPrimary = 0;
        }

        private static boolean isWordChar(int ch) {
            return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z') || (ch >= '0' && ch <= '9') || ch == '_';
        }

        private void updateUuidState() {
            if (this.tickCounterPrimary > 36 || (this.tickCounterPrimary == 36 && this.intOpenHashSet.contains(this.countExtra))) {
                this.enabled = true;
            }
            this.countExtra = 0;
            this.tickCounterPrimary = 0;
        }

        public final boolean canHandleCountPrimary(int ch) {
            boolean wasApostrophe = this.enabledFallback;
            this.enabledFallback = false;
            if (this.enabledPrimary) {
                this.enabledPrimary = false;
                this.updateWordState();
                this.updateUuidState();
                this.countFallback = isWordChar(ch) ? ch : -1;
                this.enabledSecondary = true;
            } else if (ch == 167) {
                this.updateWordState();
                this.updateUuidState();
                this.enabledPrimary = true;
            } else if (isWordChar(ch)) {
                if (this.tickCounter == 0) {
                    this.countPrimary = ch;
                    this.enabledExtra = wasApostrophe;
                } else {
                    this.countSecondary = 31 * this.countSecondary + ch;
                }
                this.count = 31 * this.count + ch;
                this.tickCounter++;
                this.countExtra = 31 * this.countExtra + ch;
                this.tickCounterPrimary++;
            } else if (ch == '-') {
                this.updateWordState();
                this.countExtra = 31 * this.countExtra + ch;
                this.tickCounterPrimary++;
            } else {
                this.updateWordState();
                this.updateUuidState();
                this.enabledFallback = ch == '\'';
            }
            return !this.enabled;
        }

        private void updateWordState() {
            if (this.tickCounter >= 3 && (this.tickCounter > 16 || this.intOpenHashSet.contains(this.count))) {
                this.enabled = true;
            }
            if (this.tickCounter == 2 && this.enabledSecondary && this.countFallback >= 0
                && this.intOpenHashSet.contains(this.countFallback * 961 + this.count)) {
                this.enabled = true;
            }
            int suffixLen = this.tickCounter - 1;
            if (this.enabledExtra && this.countPrimary == 's' && suffixLen >= 3
                && (suffixLen > 16 || this.intOpenHashSet.contains(this.countSecondary))) {
                this.enabled = true;
            }
            this.count = 0;
            this.tickCounter = 0;
            this.countPrimary = -1;
            this.countSecondary = 0;
            this.enabledSecondary = false;
            this.enabledExtra = false;
        }

        @Override
        public boolean accept(int idx, Style style, int codePoint) {
            if (DynamicTextStyleHelper.getNickMark(style) != null) {
                this.enabled = true;
                return false;
            }
            return this.canHandleCountPrimary(codePoint);
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public Object coroutineSlot;
        public Object coroutineSlotPrimary;
        public Object coroutineSlotSecondary;
        public Object coroutineSlotFallback;
        public Object coroutineSlotExtra;
        public Object coroutineSlotAux;
        public Object coroutineSlotNext;
        public Object coroutineSlotAlt;
        public Object coroutineSlotActive;
        public int coroutineLabel;
        public Object receiver;

        public AsyncTask(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object param1) {
            CoroutineScope scope = (CoroutineScope) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int resumeState = validateAndNormalizeState(this.coroutineLabel, param1);

            while (resumeState != 0 || CoroutineScopeKt.isActive(scope)) {
                try {
                    HttpResponse response = null;
                    if (resumeState == 0) {
                        this.receiver = scope;
                        this.coroutineLabel = 1;
                        Object res = buildUsernamesStatement().execute(this);
                        if (res == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        response = (HttpResponse) res;
                    } else if (resumeState == 1) {
                        resumeState = 0;
                        ResultKt.throwOnFailure(param1);
                        response = (HttpResponse) param1;
                    }

                    Object bodyObj;
                    if (resumeState == 2) {
                        resumeState = 0;
                        ResultKt.throwOnFailure(param1);
                        bodyObj = param1;
                    } else {
                        this.receiver = scope;
                        this.coroutineLabel = 2;
                        bodyObj = response.getCall().bodyNullable(createStringSetTypeInfo(), this);
                        if (bodyObj == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                    applyFetchedUsernames(bodyObj);
                } catch (Exception ex) {
                    resumeState = 0;
                    NebulaClient.INSTANCE.getLOGGER().debug("Failed to refresh Nebula nick usernames", ex);
                }

                clearSpilledSlots(scope);
                this.coroutineLabel = 3;
                if (DelayKt.delay(300_000L, this) == coroutineSuspended) {
                    return coroutineSuspended;
                }
            }
            return Unit.INSTANCE;
        }

        private static int validateAndNormalizeState(int label, Object result) {
            if (label == 0 || label == 3) {
                ResultKt.throwOnFailure(result);
                return 0;
            }
            if (label != 1 && label != 2) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return label;
        }

        private static HttpStatement buildUsernamesStatement() {
            HttpClient client = NebulaRuntime.getHTTP_CLIENT();
            HttpRequestBuilder req = new HttpRequestBuilder();
            HttpRequestKt.url(req, "https://api.nebulaclient.net/connections/usernames");
            UtilsKt.bearerAuth(req, NebulaClient.INSTANCE.getSessionStatus());
            req.setMethod(HttpMethod.Get);
            return new HttpStatement(req, client);
        }

        private static TypeInfo createStringSetTypeInfo() {
            KType setType = null;
            try {
                setType = Reflection.typeOf(Set.class, KTypeProjection.invariant(Reflection.typeOf(String.class)));
            } catch (RuntimeException ex) {
                NebulaClient.INSTANCE.getLOGGER().debug("Kotlin KType reflection unavailable for Set<String>", ex);
            }
            return new TypeInfo(Reflection.getOrCreateKotlinClass(Set.class), false, setType);
        }

        @SuppressWarnings("unchecked")
        private static void applyFetchedUsernames(Object bodyObj) {
            if (bodyObj == null) {
                throw new NullPointerException("null cannot be cast to non-null type kotlin.collections.Set<kotlin.String>");
            }
            Set<String> fetched = (Set<String>) bodyObj;
            if (!Objects.equals(fetched, NickProtectFormatter.getItemSet())) {
                NickProtectFormatter.setItemSet(fetched);
                NickProtectFormatter.processNickProtectFormatter(NickProtectFormatter.INSTANCE, false, 1, null);
            }
        }

        private void clearSpilledSlots(CoroutineScope scope) {
            this.receiver = scope;
            this.coroutineSlot = null;
            this.coroutineSlotPrimary = null;
            this.coroutineSlotSecondary = null;
            this.coroutineSlotFallback = null;
            this.coroutineSlotExtra = null;
            this.coroutineSlotAux = null;
            this.coroutineSlotNext = null;
            this.coroutineSlotAlt = null;
            this.coroutineSlotActive = null;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            AsyncTask task = new AsyncTask(continuation);
            task.receiver = obj;
            return task;
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
