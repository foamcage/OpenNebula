package zip.nebula.client.skyblock.party;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import kotlinx.coroutines.CoroutineScope;
import me.kbrewster.eventbus.Subscribe;
import net.azureaaron.hmapi.data.party.PartyRole;
import net.azureaaron.hmapi.network.HypixelNetworking;
import net.azureaaron.hmapi.network.packet.v2.s2c.PartyInfoS2CPacket;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.HelloPacketEvent;
import zip.nebula.client.event.PacketEvents.PartyInfoPacketEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class SkyBlockPartyTracker {

    public static final SkyBlockPartyTracker INSTANCE = new SkyBlockPartyTracker();

    public static final ArrayList entriesList = new ArrayList();

    public static SkyBlockPartyTracker.EntryAlt entry;

    public static Instant instant = Instant.Companion.getDISTANT_PAST();

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);

    public static final long ALT_TIMEOUT_DURATION = DurationKt.toDuration(1, DurationUnit.SECONDS);

    public static Instant secondaryInstant;

    public static Instant altInstant = Instant.Companion.getDISTANT_PAST();

    public static final List items;

    public static final List secondaryItems;

    public static final List altItems;

    public static final List fallbackItems;

    public static final List extraItems;

    public static final Regex LL_PARTYING_PATTERN = new Regex("You'll be partying with: (.+)");

    public static final Regex PARTY_PATTERN = new Regex("Party .+: (.+)");

    public static final Regex MATCH_PATTERN = new Regex("(.+) invited .+ to the party! They have 60 seconds to accept\\.");

    public static final Regex JOINED_PARTY_PATTERN = new Regex("You have joined (.+)'s? party!");

    public static final Regex ALT_MATCH_PATTERN = new Regex("The party was transferred to (.+) because (.+) left");

    public static boolean active;

    public final Instant getInstant() {
        return instant;
    }

    @Subscribe
    public final void onHelloPacketEvent(HelloPacketEvent helloPacketEvent) {
        this.updateSecondaryInstant();
    }

    public final int getEntriesList() {
        return entriesList.size();
    }

    public final void updateBlockParty() {
        this.updateSecondaryInstant();
        this.clearState();
    }

    private String extractStringVar(String str) {
        CharSequence text2 = str;
        Regex regex = new Regex("\\[[\\w+-]+] ");
        String text3 = "";
        return StringsKt.trim(regex.replace(text2, text3)).toString();
    }

    private SkyBlockPartyTracker.EntryAlt resolveEntriesList(String str) {
        Iterable iterable = entriesList;
        Iterator it = iterable.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                SkyBlockPartyTracker.EntryAlt entryAlt = (SkyBlockPartyTracker.EntryAlt) item;
                if (!StringsKt.equals(entryAlt.getText(), str, true)) {
                    continue;
                }
                obj = item;
                break;
            }
        return (SkyBlockPartyTracker.EntryAlt) obj;
    }

    public final boolean isEntry() {
        boolean flag;
        if (entry != null) {
            label37: {
                SkyBlockPartyTracker.EntryAlt entryAlt = entry;
                java.util.UUID uuid = entryAlt.getUuid();
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (!Objects.equals(uuid, player != null ? player.getUUID() : null)) {
                    LocalPlayer player2 = MinecraftAccessor.getPlayer();
                    if (!(player2 != null) || (!MobHeadTextureUtil.matchesPlayerPrimary(player2, entryAlt.getText()))) {
                        flag = false;
                        break label37;
                    }
                }
                flag = true;
            }
        } else {
            flag = false;
        }
        return flag;
    }

    public final void setEntry(String str) {
        this.setText(str);
        entry = this.resolveEntriesList(this.extractStringVar(NebulaRuntime.parseTextSecondary(str)));
    }

    @Subscribe
    public final void onPartyInfoPacketEvent(PartyInfoPacketEvent partyInfoPacketEvent) {
        PartyInfoS2CPacket packet = partyInfoPacketEvent.getPacket();
        NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> SkyBlockPartyTracker.onPartyInfoS2CPacket(packet)));
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (SkyBlockProfileTracker.INSTANCE.isActive()) {
            String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
            MatchResult match = KotlinStringUtils.regexFind(JOINED_PARTY_PATTERN, str);
            if (match != null) {
                INSTANCE.setText((String) match.getGroupValues().get(1));
                INSTANCE.setEntry((String) match.getGroupValues().get(1));
            } else {
                for (Regex regex : ((Iterable<kotlin.text.Regex>)(items))) {
                    MatchResult match2 = KotlinStringUtils.regexFind(regex, str);
                    if (match2 != null) {
                        this.setText((String) match2.getGroupValues().get(1));
                        return;
                    }
                }
                for (Regex regex2 : ((Iterable<kotlin.text.Regex>)(secondaryItems))) {
                    MatchResult match3 = KotlinStringUtils.regexFind(regex2, str);
                    if (match3 != null) {
                        this.setTextSecondary((String) match3.getGroupValues().get(1));
                        return;
                    }
                }
                for (Regex regex3 : ((Iterable<kotlin.text.Regex>)(fallbackItems))) {
                    MatchResult match4 = KotlinStringUtils.regexFind(regex3, str);
                    if (match4 != null) {
                        this.setEntry((String) match4.getGroupValues().get(1));
                        return;
                    }
                }
                for (Regex regex4 : ((Iterable<kotlin.text.Regex>)(altItems))) {
                    MatchResult match5 = KotlinStringUtils.regexFind(regex4, str);
                    if (match5 != null) {
                        this.updateBlockParty();
                        return;
                    }
                }
            }
        }
    }

    public static final void setActive(boolean flag) {
        active = flag;
    }

    @Subscribe
    public final void onReceiveAlt(ChatEvent.Receive receive) {
        if (SkyBlockProfileTracker.INSTANCE.isActive() && active) {
            String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
            Iterable iterable = extraItems;
            boolean flag;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                flag = false;
            } else {
                Iterator it = iterable.iterator();
                flag = false;
                while (it.hasNext()) {
                    Object obj = it.next();
                    Regex regex = (Regex) obj;
                    if (regex.containsMatchIn(str)) {
                        flag = true;
                        break;
                    }
                }
            }
            if (flag) {
                receive.cancel();
            }
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateSecondaryInstant();
    }

    public final Set getEntriesListSecondary() {
        Iterable iterable = entriesList;
        Collection set = new HashSet();
        for (Object item : iterable) {
            SkyBlockPartyTracker.EntryAlt entryAlt = (SkyBlockPartyTracker.EntryAlt) item;
            String text = entryAlt.getText();
            if (text != null) {
                String str = text;
                set.add(str);
            }
        }
        return (Set) set;
    }

    private void updateActive() {
        active = true;
        CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new SkyBlockPartyTracker.AsyncTask(null));
    }

    static {
        Regex[] regexs = new Regex[] { new Regex("(.+) joined the party\\."), new Regex("(.+) invited .+ to the party! They have 60 seconds to accept\\."), new Regex("Party Finder > (.+) joined the group! \\(Combat Level \\d+\\)"), new Regex("Party Finder > (.+) joined the dungeon group! \\(.+ Level \\d+\\)") };
        items = CollectionsKt.listOf(regexs);
        regexs = new Regex[] { new Regex("(.+) has been removed from the party\\."), new Regex("(.+) has left the party\\."), new Regex("(.+) was removed from your party because they disconnected\\."), new Regex("Kicked (.+) because they were offline\\.") };
        secondaryItems = CollectionsKt.listOf(regexs);
        regexs = new Regex[] { new Regex(".+ has disbanded the party!"), new Regex("The party was disbanded because all invites expired and the party was empty"), new Regex("You left the party\\."), new Regex("Party Members \\(\\d+\\)"), new Regex("You are not currently in a party\\."), new Regex("You are not in a party\\."), new Regex("You have been kicked from the party by .+"), new Regex("The party was disbanded because the party leader disconnected\\.") };
        altItems = CollectionsKt.listOf(regexs);
        regexs = new Regex[] { new Regex("Party Leader: (.+) \u25cf"), new Regex("The party was transferred to (.+) by .+") };
        fallbackItems = CollectionsKt.listOf(regexs);
        regexs = new Regex[] { new Regex(".+ has disbanded the party!"), new Regex("(.+) invited (.+) to the party! They have 60 seconds to accept."), new Regex("-----------------------------------------------------"), new Regex("Party (Members.*|Leader:.*|Moderators:.*)") };
        extraItems = CollectionsKt.listOf(regexs);
    }

    private void processBlockParty() {
        for (SkyBlockPartyTracker.EntryAlt entryAlt : ((Iterable<SkyBlockPartyTracker.EntryAlt>)(entriesList))) {
            if (entryAlt.getText() == null) {
                SkyBlockPartyTracker.EntryAlt entryAlt2 = entryAlt;
                java.util.UUID uuid = entryAlt.getUuid();
                String str;
                if (uuid != null) {
                    java.util.UUID uuid2 = uuid;
                    str = this.resolveText(uuid2);
                    entryAlt2 = entryAlt;
                } else {
                    str = null;
                }
                entryAlt2.setText(str);
            }
        }
    }

    @Subscribe
    public final void onReceiveExtra(ChatEvent.Receive receive) {
        if (SkyBlockProfileTracker.INSTANCE.isActive()) {
            String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
            MatchResult match = KotlinStringUtils.regexFind(LL_PARTYING_PATTERN, str);
            if (match == null) {
                MatchResult match2 = KotlinStringUtils.regexFind(PARTY_PATTERN, str);
                if (match2 != null) {
                    CharSequence text2 = (CharSequence) match2.getGroupValues().get(1);
                    Regex regex = new Regex("\\s*\u25cf\\s*");
                    byte sizeDp = 0;
                    for (String text3 : regex.split(text2, sizeDp)) {
                        if (!StringsKt.isBlank(text3)) {
                            this.setText(text3);
                        }
                    }
                } else if (Objects.equals(str, "Party Finder > Your party has been queued in the dungeon finder!")) {
                    this.updateActive();
                    NebulaChatLogger.valueWithDefaults("/pl", false, 2, null);
                } else {
                    MatchResult match3 = KotlinStringUtils.regexFind(MATCH_PATTERN, str);
                    if (entriesList.size() <= 2 && match3 != null) {
                        this.setEntry((String) match3.getGroupValues().get(1));
                    }
                    if (JOINED_PARTY_PATTERN.containsMatchIn(str)) {
                        this.updateActive();
                        NebulaChatLogger.valueWithDefaults("/pl", false, 2, null);
                    } else {
                        MatchResult match4 = KotlinStringUtils.regexFind(ALT_MATCH_PATTERN, str);
                        if (match4 != null) {
                            MatchResult match5 = match4;
                            INSTANCE.setEntry((String) match5.getGroupValues().get(1));
                            INSTANCE.setTextSecondary((String) match5.getGroupValues().get(2));
                        }
                    }
                }
            } else {
                CharSequence text4 = (CharSequence) match.getGroupValues().get(1);
                String[] strs = new String[] { ", " };
                for (String text5 : ((Iterable<java.lang.String>)(KotlinStdlib.splitStrings(text4, strs, false, 0, 6)))) {
                    this.setText(text5);
                }
            }
        }
    }

    public final boolean matchesText(String str) {
        return this.resolveEntriesList(this.extractStringVar(NebulaRuntime.parseTextSecondary(str))) != null;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        this.processBlockParty();
        if (secondaryInstant != null) {
            Instant instant2 = secondaryInstant;
            Instant instant3 = System.INSTANCE.now();
            if (instant3.compareTo(instant2) >= 0 && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant3, altInstant), ALT_TIMEOUT_DURATION) >= 0 && SkyBlockProfileTracker.INSTANCE.isActive()) {
                secondaryInstant = null;
                altInstant = instant3;
                try {
                    HypixelNetworking.sendPartyInfoC2SPacket(2);
                } catch (UnsupportedOperationException ex) {
                }
            }
        }
    }

    private void updateBlockPartySecondary() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            Iterable iterable = entriesList;
            boolean flag;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                flag = false;
            } else {
                Iterator it = iterable.iterator();
                flag = false;
                while (it.hasNext()) {
                    Object obj = it.next();
                    SkyBlockPartyTracker.EntryAlt entryAlt = (SkyBlockPartyTracker.EntryAlt) obj;
                    if (Objects.equals(entryAlt.getUuid(), player2.getUUID())) {
                        flag = true;
                        break;
                    }
                }
            }
            if (!flag) {
                SkyBlockPartyTracker.EntryAlt entryAlt2 = this.resolveEntriesList(player2.getGameProfile().name());
                if (entryAlt2 != null) {
                    entryAlt2.setUuid(player2.getUUID());
                } else {
                    entriesList.add(new SkyBlockPartyTracker.EntryAlt(player2.getGameProfile().name(), player2.getUUID()));
                }
            }
        }
    }

    public final void updateSecondaryInstant() {
        if (secondaryInstant == null) {
            secondaryInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), TIMEOUT_DURATION);
        }
    }

    public final String getEntry() {
        return entry != null ? entry.getText() : null;
    }

    public final void setText(String str) {
        this.updateSecondaryInstant();
        this.updateBlockPartySecondary();
        String text2 = this.extractStringVar(NebulaRuntime.parseTextSecondary(str));
        if (this.resolveEntriesList(text2) == null) {
            Object uuid;
            label43: {
                ClientPacketListener connection = MinecraftAccessor.getInstance().getConnection();
                if (connection != null) {
                    PlayerInfo playerInfo = connection.getPlayerInfo(text2);
                    if (playerInfo != null) {
                        GameProfile profile = playerInfo.getProfile();
                        if (profile != null) {
                            uuid = profile.id();
                            break label43;
                        }
                    }
                }
                uuid = null;
            }
            java.util.UUID uuid2 = ((java.util.UUID) uuid);
            Object entryAlt;
            if (uuid2 != null) {
                java.util.UUID uuid3 = uuid2;
                Iterable iterable = entriesList;
                Iterator it = iterable.iterator();
                uuid = null;
                while (it.hasNext()) {
                    Object obj = it.next();
                    SkyBlockPartyTracker.EntryAlt entryAlt2 = (SkyBlockPartyTracker.EntryAlt) obj;
                    if (Objects.equals(entryAlt2.getUuid(), uuid3)) {
                        uuid = obj;
                        break;
                    }
                }
                entryAlt = (uuid);
            } else {
                entryAlt = null;
            }
            SkyBlockPartyTracker.EntryAlt entryAlt3 = ((SkyBlockPartyTracker.EntryAlt) entryAlt);
            if (entryAlt3 != null) {
                entryAlt3.setText(text2);
            } else {
                entriesList.add(new SkyBlockPartyTracker.EntryAlt(text2, uuid2));
            }
        }
    }

    public static final void onPartyInfoS2CPacket(PartyInfoS2CPacket partyInfoS2CPacket) {
        String str = null;
        instant = System.INSTANCE.now();
        if (!partyInfoS2CPacket.inParty()) {
            INSTANCE.clearState();
        } else {
            Object map = partyInfoS2CPacket.members();
            if (map != null) {
                Map map2 = ((Map) map);
                List list = CollectionsKt.toList(entriesList);
                entriesList.clear();
                entry = null;
                for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
                    java.util.UUID key = (java.util.UUID) entry2.getKey();
                    PartyRole value = (PartyRole) entry2.getValue();
                    Iterable iterable = list;
                    Iterator it = iterable.iterator();
                    map = null;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        SkyBlockPartyTracker.EntryAlt entryAlt = (SkyBlockPartyTracker.EntryAlt) obj;
                        if (Objects.equals(entryAlt.getUuid(), key)) {
                            map = obj;
                            break;
                        }
                    }
                    label99: {
                        Object entryAlt2 = (map);
                        if ((SkyBlockPartyTracker.EntryAlt)(map) != null) {
                            str = ((SkyBlockPartyTracker.EntryAlt) entryAlt2).getText();
                            if (str != null) {
                                break label99;
                            }
                        }
                        str = INSTANCE.resolveText(key);
                    }
                    String text2 = str;
                    SkyBlockPartyTracker.EntryAlt entryAlt3 = new SkyBlockPartyTracker.EntryAlt(text2, key);
                    entriesList.add(entryAlt3);
                    if (value == PartyRole.LEADER) {
                        entry = entryAlt3;
                    }
                }
                Iterable iterable2 = entriesList;
                Collection list2 = new ArrayList();
                for (Object item : iterable2) {
                    SkyBlockPartyTracker.EntryAlt entryAlt4 = (SkyBlockPartyTracker.EntryAlt) item;
                    if (entryAlt4.getText() == null) {
                        list2.add(item);
                    }
                }
                List list3 = (List) list2;
                Iterable iterable3 = list;
                Collection list4 = new ArrayList();
                for (Object item2 : iterable3) {
                    SkyBlockPartyTracker.EntryAlt entryAlt5 = (SkyBlockPartyTracker.EntryAlt) item2;
                    if (entryAlt5.getUuid() == null && entryAlt5.getText() != null && INSTANCE.resolveEntriesList(entryAlt5.getText()) == null) {
                        list4.add(item2);
                    }
                }
                List list5 = (List) list4;
                if (list3.size() == list5.size()) {
                    Iterable iterable4 = list3;
                    Iterable iterable5 = list5;
                    Iterator it2 = iterable4.iterator();
                    Iterator it3 = iterable5.iterator();
                    ArrayList list6 = new ArrayList(Math.min(CollectionsKt.collectionSizeOrDefault(iterable4, 10), CollectionsKt.collectionSizeOrDefault(iterable5, 10)));
                    while (it2.hasNext() && it3.hasNext()) {
                        Object item3 = it2.next();
                        SkyBlockPartyTracker.EntryAlt entryAlt6 = (SkyBlockPartyTracker.EntryAlt) it3.next();
                        SkyBlockPartyTracker.EntryAlt entryAlt7 = (SkyBlockPartyTracker.EntryAlt) item3;
                        entryAlt7.setText(entryAlt6.getText());
                        list6.add(Unit.INSTANCE);
                    }
                }
            }
        }
    }

    private void clearState() {
        entriesList.clear();
        entry = null;
    }

    public final void setTextSecondary(String str) {
        this.updateSecondaryInstant();
        SkyBlockPartyTracker.EntryAlt entryAlt = this.resolveEntriesList(this.extractStringVar(NebulaRuntime.parseTextSecondary(str)));
        if (entryAlt != null) {
            SkyBlockPartyTracker.EntryAlt entryAlt2 = entryAlt;
            entriesList.remove(entryAlt2);
            if (entry == entryAlt2) {
                entry = null;
            }
        }
    }

    private String resolveText(java.util.UUID uuid) {
        ClientPacketListener connection = MinecraftAccessor.getInstance().getConnection();
        if (connection != null) {
            PlayerInfo playerInfo = connection.getPlayerInfo(uuid);
            if (playerInfo != null) {
                GameProfile profile = playerInfo.getProfile();
                if (profile != null) {
                    return profile.name();
                }
            }
        }
        return null;
    }

    public static final class EntryAlt {

        public String text;

        public java.util.UUID uuid;

        public final java.util.UUID getUuid() {
            return this.uuid;
        }

        public final void setText(String text2) {
            this.text = text2;
        }

        public EntryAlt(String text2, java.util.UUID uuid2) {
            this.text = text2;
            this.uuid = uuid2;
        }

        public final void setUuid(java.util.UUID uuid2) {
            this.uuid = uuid2;
        }

        public final String getText() {
            return this.text;
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public AsyncTask(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    long val = DurationKt.toDuration(750, DurationUnit.MILLISECONDS);
                    Continuation continuation = this;
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            SkyBlockPartyTracker.setActive(false);
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new SkyBlockPartyTracker.AsyncTask(continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((SkyBlockPartyTracker.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
