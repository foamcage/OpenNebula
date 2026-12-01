package zip.nebula.client.feature.economy.tracker;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.network.telemetry.PlaytimeStatsTracker;
import zip.nebula.client.skyblock.item.SacksChatTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
public final class CollectionTracker {

    public static final CollectionTracker INSTANCE = new CollectionTracker();

    public static final Regex WHITESPACE_REGEX = new Regex("\\s+");

    public static final Regex ROUGH_GEMSTONE_REGEX = new Regex("rough (amber|amethyst|aquamarine|citrine|jade|jasper|onyx|opal|peridot|ruby|sapphire|topaz) gemstone");

    public static final Map CANONICAL_COLLECTION_NAMES;

    public static final Map COLLECTION_ALIASES;

    public static long currentTick;

    public static String activeProfileId;

    public static long syncReadyTick;

    public static Map inventorySnapshot;

    public static final List pendingGains;

    public static final List activeExclusions;

    public static final Map recentAuctionPurchases;

    public static final List recentContainerDrops;

    private String resolveCollectionName(String str) {
        String text = this.normalizeItemName(str);
        String text2 = (String) CANONICAL_COLLECTION_NAMES.get(text);
        if (text2 == null) {
            text2 = (String) COLLECTION_ALIASES.get(text);
            if (text2 == null) {
                String text3 = "Gemstone";
                text2 = ROUGH_GEMSTONE_REGEX.matches(text) ? text3 : null;
            }
        }
        return text2;
    }

    private void applyExclusionToGain(CollectionTracker.Exclusion exclusion, CollectionTracker.PendingGain pendingGain) {
        if (exclusion.getSource() == null || exclusion.getSource() == pendingGain.getSource()) {
            if (exclusion.getId() != null && pendingGain.getId().length() > 0) {
                if (!Objects.equals(exclusion.getId(), pendingGain.getId())) {
                    return;
                }
            } else if (exclusion.getName() != null && !Objects.equals(exclusion.getName(), pendingGain.getName())) {
                return;
            }
            Integer amount = exclusion.getAmount();
            int idx;
            if (amount != null) {
                int index = amount.intValue();
                idx = Math.min(index, pendingGain.getAmount());
            } else {
                idx = pendingGain.getAmount();
            }
            int index2 = idx;
            if (index2 > 0) {
                pendingGain.setAmount(pendingGain.getAmount() - index2);
                Integer amount2 = exclusion.getAmount();
                exclusion.setAmount(amount2 != null ? amount2 - index2 : null);
                this.logIgnoredGain(pendingGain.getName(), index2, pendingGain.getSource(), exclusion.getReason());
            }
        }
    }

    private void logDebug(String str) {
        if (ClientGeneralSettings.INSTANCE.getShowCollectionDebugMessages()) {
            NebulaChatLogger.logText("Statistics", str);
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (SkyBlockProfileTracker.INSTANCE.isActive()) {
            int idx = ((int)(currentTick++));
            if (activeProfileId.length() == 0) {
                this.tryInitializeProfileTracking();
            } else {
                this.diffInventorySnapshot();
            }
            this.flushMaturePendingGains();
            Iterator it = activeExclusions.iterator();
            while (it.hasNext()) {
                CollectionTracker.Exclusion exclusion = (CollectionTracker.Exclusion) it.next();
                if (exclusion.getExpiresAt() < currentTick) {
                    Object amount = exclusion.getAmount();
                    if (amount == null) {
                        amount = "any";
                    }
                    String name = exclusion.getName();
                    if (name == null) {
                        name = "any item";
                    }
                    String reason = exclusion.getReason();
                    String str = name;
                    Object obj = amount;
                    this.logDebug("collection exclusion expired: " + obj + "x " + str + " [" + reason + "]");
                    it.remove();
                }
            }
            final kotlin.jvm.functions.Function1 captured1 = entry -> CollectionTracker.isAuctionPurchaseExpired((java.util.Map.Entry) entry);
            recentAuctionPurchases.entrySet().removeIf(((java.util.function.Predicate) arg -> CollectionTracker.invokeEntryPredicate(captured1, arg)));
            CollectionsKt.removeAll(recentContainerDrops, ((kotlin.jvm.functions.Function1) containerDrop -> CollectionTracker.isContainerDropExpired((CollectionTracker.ContainerDrop) containerDrop)));
        }
    }

    public final void rememberContainerDrop(ItemStack stack) {
        if (SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
            if (!stack.isEmpty()) {
                String str = this.resolveCollectionName(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()));
                if (str != null) {
                    String text = str;
                    Collection collection = recentContainerDrops;
                    CharSequence text2 = SkyBlockItemUtils.resolveText(stack);
                    CharSequence text3;
                    if (StringsKt.isBlank(text2)) {
                        text3 = null;
                    } else {
                        text3 = text2;
                    }
                    str = (String) text3;
                    long val = currentTick + 6000L;
                    String text4 = str;
                    collection.add(new CollectionTracker.ContainerDrop(text4, text, val));
                    this.logDebug("collection container drop remembered: " + stack.getCount() + "x " + text);
                }
            }
        }
    }

    public static final CollectionTracker.InventoryItem toInventoryItem(ItemStack stack) {
        String str = SkyBlockItemUtils.resolveText(stack);
        String text = INSTANCE.resolveCollectionName(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()));
        if (text == null) {
            return null;
        } else {
            String text2 = text;
            return new CollectionTracker.InventoryItem(str, text2, stack.getCount());
        }
    }

    private void logIgnoredGain(String str, int idx, CollectionTracker.GainSource gainSource, String str2) {
        String label = gainSource.getLabel();
        this.logDebug("collection ignored: +" + idx + " " + str + " [" + label + ", " + str2 + "]");
    }

    private void queueExclusion(String str, String str2, Integer intVal, CollectionTracker.GainSource gainSource, String str3, long longVal) {
        if (intVal == null || intVal > 0) {
            String text;
            if (str2 != null) {
                text = this.resolveCollectionName(str2);
            } else {
                text = null;
            }
            String text2 = text;
            if (str2 == null || text2 != null) {
                CollectionTracker.Exclusion exclusion = new CollectionTracker.Exclusion(str, text2, intVal, gainSource, str3, currentTick + longVal);
                Object obj = intVal;
                if (intVal == null) {
                    obj = "any";
                }
                String text3 = str2;
                if (str2 == null) {
                    text3 = "any item";
                }
                String text4;
                label67: {
                    if (gainSource != null) {
                        text4 = gainSource.getLabel();
                        if (text4 != null) {
                            break label67;
                        }
                    }
                    text4 = "inventory/sack";
                }
                String text5 = text4;
                String text6 = text3;
                Object item = obj;
                this.logDebug("collection exclusion queued: " + item + "x " + text6 + " [" + text5 + ", " + str3 + "]");
                Iterator it = pendingGains.iterator();
                while (it.hasNext()) {
                    CollectionTracker.PendingGain pendingGain = (CollectionTracker.PendingGain) it.next();
                    this.applyExclusionToGain(exclusion, pendingGain);
                    if (pendingGain.getAmount() == 0) {
                        it.remove();
                    }
                    Integer amount = exclusion.getAmount();
                    if (amount != null && amount == 0) {
                        break;
                    }
                }
                Integer amount2 = exclusion.getAmount();
                if (amount2 == null || amount2 != 0) {
                    activeExclusions.add(exclusion);
                }
            }
        }
    }

    public static void recordPendingGainDefault(CollectionTracker collectionTracker, String str, String str2, int idx, CollectionTracker.GainSource gainSource, String str3, int index, Object obj) {
        if ((index & 16) != 0) {
            str3 = null;
        }
        collectionTracker.recordPendingGain(str, str2, idx, gainSource, str3);
    }

    private void diffInventorySnapshot() {
        String extended_text = SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT();
        String str = SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && extended_text.length() > 0 ? extended_text : null;
        if (str == null) {
            this.resetTrackingState();
        } else {
            String text = str;
            Map map = this.captureInventorySnapshot();
            if (!Objects.equals(text, activeProfileId)) {
                this.resetTrackingState();
                inventorySnapshot = map;
                syncReadyTick = currentTick + 10L;
            } else {
                extended_text = this.getInventoryIgnoreReason();
                for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                    String key = (String) entry.getKey();
                    CollectionTracker.InventoryItem value = (CollectionTracker.InventoryItem) entry.getValue();
                    int amount = value.getAmount();
                    CollectionTracker.InventoryItem inventoryItem = (CollectionTracker.InventoryItem) inventorySnapshot.get(key);
                    int idx = amount - (inventoryItem != null ? inventoryItem.getAmount() : 0);
                    if (idx > 0) {
                        INSTANCE.recordPendingGain(value.getId(), value.getName(), idx, CollectionTracker.GainSource.INVENTORY, extended_text);
                    }
                }
                Map map2 = inventorySnapshot;
                for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
                    String key2 = (String) entry2.getKey();
                    CollectionTracker.InventoryItem value2 = (CollectionTracker.InventoryItem) entry2.getValue();
                    int amount2 = value2.getAmount();
                    CollectionTracker.InventoryItem inventoryItem2 = (CollectionTracker.InventoryItem) map.get(key2);
                    int index = amount2 - (inventoryItem2 != null ? inventoryItem2.getAmount() : 0);
                    if (index > 0) {
                        CollectionTracker collectionTracker = INSTANCE;
                        CharSequence id = value2.getId();
                        CharSequence text2;
                        if (StringsKt.isBlank(id)) {
                            CollectionTracker collectionTracker2 = collectionTracker;
                            text2 = null;
                            collectionTracker = collectionTracker2;
                        } else {
                            text2 = id;
                        }
                        queueExclusionDefault(collectionTracker, (String) text2, value2.getName(), index, CollectionTracker.GainSource.SACK, "inventory transfer", 0L, 32, null);
                    }
                }
                inventorySnapshot = map;
            }
        }
    }

    public static final boolean isAuctionPurchaseExpired(Entry entry) {
        return ((Number) entry.getValue()).longValue() + 120L < currentTick;
    }

    public static final boolean invokeEntryPredicate(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        if (SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
            Packet packet = pre.getPacket();
            if (packet instanceof ClientboundTakeItemEntityPacket) {
                ClientboundTakeItemEntityPacket clientboundTakeItemEntityPacket = (packet instanceof ClientboundTakeItemEntityPacket ? (ClientboundTakeItemEntityPacket) packet : null);
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if ((player != null) && (clientboundTakeItemEntityPacket.getPlayerId() == player.getId())) {
                    ClientLevel level = MinecraftAccessor.getLevel();
                    Entity entity = level != null ? level.getEntity(clientboundTakeItemEntityPacket.getItemId()) : null;
                    if (entity == null || entity instanceof ItemEntity) {
                        ItemStack stack = (ItemEntity) entity != null ? ((ItemEntity) entity).getItem() : null;
                        if (stack != null && !stack.isEmpty()) {
                            CollectionTracker collectionTracker = this;
                            CharSequence str = SkyBlockItemUtils.resolveText(stack);
                            CharSequence text;
                            if (StringsKt.isBlank(str)) {
                                text = null;
                                collectionTracker = this;
                            } else {
                                text = str;
                            }
                            collectionTracker.queueShortInventoryExclusion((String) text, NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), "ground pickup");
                            this.consumeMatchingContainerDrop(stack);
                        } else if (!recentContainerDrops.isEmpty()) {
                            this.logDebug("collection unresolved pickup matched " + recentContainerDrops.size() + " recent container drop(s)");
                            Iterable iterable = recentContainerDrops;
                            for (Object item : iterable) {
                                CollectionTracker.ContainerDrop containerDrop = (CollectionTracker.ContainerDrop) item;
                                INSTANCE.queueShortInventoryExclusion(containerDrop.getId(), containerDrop.getName(), "container ground pickup");
                            }
                            recentContainerDrops.clear();
                        }
                    }
                }
            }
        }
    }

    public static final boolean isEmptyStack(ItemStack stack) {
        return stack.isEmpty();
    }

    static {
        String[] strs = new String[] { "Cactus", "Carrot", "Cocoa Beans", "Feather", "Leather", "Melon Slice", "Moonflower", "Mushroom", "Raw Mutton", "Nether Wart", "Potato", "Pumpkin", "Raw Chicken", "Raw Porkchop", "Raw Rabbit", "Seeds", "Sugar Cane", "Sunflower", "Wheat", "Wild Rose", "Coal", "Cobblestone", "Diamond", "Emerald", "End Stone", "Gemstone", "Glacite", "Glowstone Dust", "Gold Ingot", "Gravel", "Hard Stone", "Ice", "Iron Ingot", "Lapis Lazuli", "Mithril", "Mycelium", "Nether Quartz", "Netherrack", "Obsidian", "Red Sand", "Redstone Dust", "Sand", "Sulphur", "Tungsten", "Umber", "Blaze Rod", "Bone", "Chili Pepper", "Ender Pearl", "Ghast Tear", "Gunpowder", "Magma Cream", "Rotten Flesh", "Slimeball", "Spider Eye", "String", "Oak Log", "Birch Log", "Spruce Log", "Dark Oak Log", "Acacia Log", "Jungle Log", "Fig Log", "Tender Wood", "Mangrove Log", "Vinesap", "Lushlilac", "Sea Lumies", "Clay Ball", "Tropical Fish", "Ink Sac", "Lily Pad", "Lotus", "Magmafish", "Prismarine Crystals", "Prismarine Shard", "Pufferfish", "Raw Cod", "Raw Salmon", "Sponge", "Agaricus Cap", "Caducous Stem", "Half-Eaten Carrot", "Hemovibe", "Living Metal Heart", "Timite", "Wilted Berberis" };
        Iterable iterable = SetsKt.setOf(strs);
        int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16);
        Map map = new LinkedHashMap(idx);
        for (Object item : iterable) {
            String str = (String) item;
            map.put(INSTANCE.normalizeItemName(str), item);
        }
        CANONICAL_COLLECTION_NAMES = map;
        Pair[] pairs = new Pair[] { TuplesKt.to("brown mushroom", "Mushroom"), TuplesKt.to("clay", "Clay Ball"), TuplesKt.to("clownfish", "Tropical Fish"), TuplesKt.to("ink sack", "Ink Sac"), TuplesKt.to("melon", "Melon Slice"), TuplesKt.to("obsolite", "Timite"), TuplesKt.to("raw fish", "Raw Cod"), TuplesKt.to("red mushroom", "Mushroom"), TuplesKt.to("wheat seeds", "Seeds"), TuplesKt.to("youngite", "Timite") };
        COLLECTION_ALIASES = MapsKt.mapOf(pairs);
        activeProfileId = "";
        syncReadyTick = Long.MAX_VALUE;
        inventorySnapshot = MapsKt.emptyMap();
        pendingGains = new ArrayList();
        activeExclusions = new ArrayList();
        recentAuctionPurchases = new LinkedHashMap();
        recentContainerDrops = new ArrayList();
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        if (SkyBlockProfileTracker.INSTANCE.isActive()) {
            {
               Object _swTarget = post.getPacket();
               if (_swTarget instanceof ClientboundContainerSetSlotPacket || _swTarget instanceof ClientboundContainerSetContentPacket) {
      if (activeProfileId.length() == 0) {
                        inventorySnapshot = this.captureInventorySnapshot();
                        syncReadyTick = currentTick + 10L;
                    } else {
                        this.diffInventorySnapshot();
                    }
            }
            }
        }
    }

    private void applyActiveExclusions(CollectionTracker.PendingGain pendingGain) {
        Iterator it = activeExclusions.iterator();
        while (it.hasNext() && pendingGain.getAmount() > 0) {
            CollectionTracker.Exclusion exclusion = (CollectionTracker.Exclusion) it.next();
            this.applyExclusionToGain(exclusion, pendingGain);
            Integer amount = exclusion.getAmount();
            if (amount != null && amount == 0) {
                it.remove();
            }
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
            String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
            if (str.startsWith("Switching to profile")) {
                this.resetTrackingState();
            } else {
                CollectionTracker.PurchaseExclusionParser.Exclusion exclusion = CollectionTracker.PurchaseExclusionParser.INSTANCE.parseMessage(str);
                if (exclusion != null) {
                    CollectionTracker.PurchaseExclusionParser.Exclusion exclusion2 = exclusion;
                    String text = INSTANCE.resolveCollectionName(exclusion2.getName());
                    label75: if (text != null) {
                        String text2 = text;
                        if (exclusion2.getSource() == CollectionTracker.PurchaseExclusionParser.Source.AUCTION_CLAIM) {
                            Long val = (Long) recentAuctionPurchases.get(text2);
                            boolean flag;
                            if (val != null) {
                                long val2 = val.longValue();
                                flag = currentTick - val2 <= 120L;
                            } else {
                                flag = false;
                            }
                            if (flag) {
                                INSTANCE.logDebug("collection exclusion skipped: " + exclusion2.getName() + " [auction claim already covered by purchase]");
                                break label75;
                            }
                        }
                        if (exclusion2.getSource() == CollectionTracker.PurchaseExclusionParser.Source.AUCTION_PURCHASE) {
                            recentAuctionPurchases.put(text2, currentTick);
                        }
                        queueExclusionDefault(INSTANCE, null, exclusion2.getName(), exclusion2.getAmount(), null, exclusion2.getSource().getLabel(), 0L, 41, null);
                    }
                }
                if (StringsKt.contains(str, "Trade completed", true)) {
                    queueExclusionDefault(this, null, null, null, CollectionTracker.GainSource.INVENTORY, "trade", 0L, 33, null);
                }
                SacksChatTracker.Update update = SacksChatTracker.INSTANCE.resolveDisplayComponent(receive.getMessage());
                if (update != null) {
                    SacksChatTracker.Update update2 = update;
                    Iterable items = update2.getItems();
                    for (Object item : items) {
                        SacksChatTracker.ItemDelta itemDelta = (SacksChatTracker.ItemDelta) item;
                        if (itemDelta.getAmount() < 0) {
                            queueExclusionDefault(INSTANCE, null, itemDelta.getName(), -itemDelta.getAmount(), CollectionTracker.GainSource.INVENTORY, "sack withdrawal", 0L, 33, null);
                        } else {
                            recordPendingGainDefault(INSTANCE, "", itemDelta.getName(), itemDelta.getAmount(), CollectionTracker.GainSource.SACK, null, 16, null);
                        }
                    }
                }
            }
        }
    }

    public static final boolean isContainerDropExpired(CollectionTracker.ContainerDrop containerDrop) {
        return containerDrop.getExpiresAt() < currentTick;
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.resetTrackingState();
    }

    private String normalizeItemName(String str) {
        CharSequence text = StringsKt.trim(str).toString();
        Regex regex = WHITESPACE_REGEX;
        String text2 = " ";
        return regex.replace(text, text2).toLowerCase(Locale.ROOT);
    }

    private void consumeMatchingContainerDrop(ItemStack stack) {
        int idx = 0;
        String str = SkyBlockItemUtils.resolveText(stack);
        String text = this.resolveCollectionName(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()));
        if (text != null) {
            String text2 = text;
            List list = recentContainerDrops;
            int index = 0;
            Iterator it = list.iterator();
            idx = -1;
            while (it.hasNext()) {
                Object obj = it.next();
                CollectionTracker.ContainerDrop containerDrop = (CollectionTracker.ContainerDrop) obj;
                if (str.length() > 0 && containerDrop.getId() != null ? Objects.equals(str, containerDrop.getId()) : Objects.equals(containerDrop.getName(), text2)) {
                    idx = index;
                    break;
                }
                index++;
            }
            int index2 = idx;
            if (index2 >= 0) {
                recentContainerDrops.remove(index2);
            }
        }
    }

    private void flushMaturePendingGains() {
        Iterator it = pendingGains.iterator();
        while (it.hasNext()) {
            CollectionTracker.PendingGain pendingGain = (CollectionTracker.PendingGain) it.next();
            if (currentTick - pendingGain.getCreatedAt() >= 40L) {
                PlaytimeStatsTracker.INSTANCE.updateText(pendingGain.getProfileId(), pendingGain.getName(), pendingGain.getAmount(), pendingGain.getSource().getLabel());
                it.remove();
            }
        }
    }

    private Map captureInventorySnapshot() {
        Sequence sequence = SequencesKt.mapNotNull(SequencesKt.filterNot(CollectionsKt.asSequence(SkyBlockMenuHelper.INSTANCE.getItemsFallback()), ((kotlin.jvm.functions.Function1) stack -> CollectionTracker.isEmptyStack((ItemStack) stack))), ((kotlin.jvm.functions.Function1) stack -> CollectionTracker.toInventoryItem((ItemStack) stack)));
        Map map = new LinkedHashMap();
        for (Object item : KotlinResultUtils.iterable(sequence)) {
            CollectionTracker.InventoryItem inventoryItem = (CollectionTracker.InventoryItem) item;
            CharSequence id = inventoryItem.getId();
            Object obj;
            if (StringsKt.isBlank(id)) {
                obj = "name:" + INSTANCE.normalizeItemName(inventoryItem.getName());
            } else {
                obj = id;
            }
            String str = (String) obj;
            Object item4 = map.get(str);
            if (item4 == null) {
                List list = new ArrayList();
                map.put(str, list);
                obj = list;
            } else {
                obj = item4;
            }
            List list2 = (List) obj;
            list2.add(item);
        }
        Map map2 = new LinkedHashMap(MapsKt.mapCapacity(map.size()));
        Iterable entries = map.entrySet();
        Map map3 = map2;
        for (Object item2 : entries) {
            Entry entry = (Entry) item2;
            Object key = entry.getKey();
            Entry entry2 = (Entry) item2;
            Object item5 = key;
            List value = (List) entry2.getValue();
            CollectionTracker.InventoryItem inventoryItem2 = (CollectionTracker.InventoryItem) CollectionsKt.first(value);
            Iterable iterable = value;
            Object item6 = null;
            Object item7 = null;
            int idx = 0;
            for (Object item3 : iterable) {
                CollectionTracker.InventoryItem inventoryItem3 = (CollectionTracker.InventoryItem) item3;
                int amount = inventoryItem3.getAmount();
                idx += amount;
            }
            CollectionTracker.InventoryItem inventoryItem4 = CollectionTracker.InventoryItem.copyWithDefaults(inventoryItem2, (String) item7, (String) item6, idx, 3, null);
            map3.put(item5, inventoryItem4);
        }
        return map3;
    }

    private void resetTrackingState() {
        if (activeProfileId.length() > 0) {
            this.logDebug("collection tracking paused for inventory sync");
        }
        activeProfileId = "";
        syncReadyTick = Long.MAX_VALUE;
        inventorySnapshot = MapsKt.emptyMap();
        pendingGains.clear();
        activeExclusions.clear();
        recentAuctionPurchases.clear();
        recentContainerDrops.clear();
    }

    private void queueShortInventoryExclusion(String str, String str2, String str3) {
        this.queueExclusion(str, str2, null, CollectionTracker.GainSource.INVENTORY, str3, 5L);
    }

    private String getInventoryIgnoreReason() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return "no player";
        } else {
            LocalPlayer player2 = player;
            String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
            boolean flag = (textAlt != null) && (StringsKt.contains(textAlt, " Minion ", true));
            if (player2.containerMenu != player2.inventoryMenu && !flag) {
                return "container transfer";
            } else {
                return MinecraftAccessor.getInstance().gui.screen() instanceof AbstractContainerScreen && !flag ? "crafting/inventory screen" : null;
            }
        }
    }

    private void recordPendingGain(String str, String str2, int idx, CollectionTracker.GainSource gainSource, String str3) {
        String text = activeProfileId;
        String text2 = text.length() > 0 ? text : null;
        if (text2 != null) {
            String text3 = text2;
            if (idx > 0) {
                text2 = this.resolveCollectionName(str2);
                if (text2 != null) {
                    String text4 = text2;
                    if (str3 != null) {
                        this.logIgnoredGain(text4, idx, gainSource, str3);
                    } else {
                        CollectionTracker.PendingGain pendingGain = new CollectionTracker.PendingGain(text3, str, text4, idx, gainSource, currentTick);
                        String label = gainSource.getLabel();
                        this.logDebug("collection pending: +" + idx + " " + text4 + " [" + label + "]");
                        this.applyActiveExclusions(pendingGain);
                        if (pendingGain.getAmount() > 0) {
                            pendingGains.add(pendingGain);
                        }
                    }
                }
            }
        }
    }

    private void tryInitializeProfileTracking() {
        inventorySnapshot = this.captureInventorySnapshot();
        String extended_text = SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT();
        String str = SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && SkyBlockProfileTracker.INSTANCE.isAltActive() && extended_text.length() > 0 ? extended_text : null;
        if (str != null) {
            String text = str;
            if (currentTick >= syncReadyTick) {
                activeProfileId = text;
                Iterable values = inventorySnapshot.values();
                int idx = 0;
                for (Object item : values) {
                    CollectionTracker.InventoryItem inventoryItem = (CollectionTracker.InventoryItem) item;
                    int amount = inventoryItem.getAmount();
                    idx += amount;
                }
                this.logDebug("collection tracking started for profile " + text + " with " + idx + " collection items");
            }
        }
    }

    public static void queueExclusionDefault(CollectionTracker collectionTracker, String str, String str2, Integer intVal, CollectionTracker.GainSource gainSource, String str3, long longVal, int idx, Object obj) {
        if ((idx & 1) != 0) {
            str = null;
        }
        if ((idx & 8) != 0) {
            gainSource = null;
        }
        if ((idx & 32) != 0) {
            longVal = 120L;
        }
        collectionTracker.queueExclusion(str, str2, intVal, gainSource, str3, longVal);
    }

    public static final class InventoryItem {

        public final String id;

        public final String name;

        public final int amount;

        public final CollectionTracker.InventoryItem copy(String str, String str2, int idx) {
            return new CollectionTracker.InventoryItem(str, str2, idx);
        }

        public final String getId() {
            return this.id;
        }

        public final int getAmount() {
            return this.amount;
        }

        public final String getName() {
            return this.name;
        }

        public InventoryItem(String id2, String name2, int amount2) {
            this.id = id2;
            this.name = name2;
            this.amount = amount2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof CollectionTracker.InventoryItem)) {
                return false;
            } else {
                CollectionTracker.InventoryItem inventoryItem = (CollectionTracker.InventoryItem) other;
                if (!Objects.equals(this.id, inventoryItem.id)) {
                    return false;
                } else {
                    return (Objects.equals(this.name, inventoryItem.name)) && (this.amount == inventoryItem.amount);
                }
            }
        }

        @Override
        public String toString() {
            int amount2 = this.amount;
            String name2 = this.name;
            String id2 = this.id;
            return "InventoryItem(id=" + id2 + ", name=" + name2 + ", amount=" + amount2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.id.hashCode();
            idx = idx * 31 + this.name.hashCode();
            return idx * 31 + Integer.hashCode(this.amount);
        }

        public static CollectionTracker.InventoryItem copyWithDefaults(CollectionTracker.InventoryItem inventoryItem, String str, String str2, int idx, int index, Object obj) {
            if ((index & 1) != 0) {
                str = inventoryItem.id;
            }
            if ((index & 2) != 0) {
                str2 = inventoryItem.name;
            }
            if ((index & 4) != 0) {
                idx = inventoryItem.amount;
            }
            return inventoryItem.copy(str, str2, idx);
        }
    }

    public static enum GainSource {

        INVENTORY("inventory"), SACK("sack");

        public final String label;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        public final String getLabel() {
            return this.label;
        }


        private GainSource(String label2) {
            this.label = label2;
        }
    }

    public static final class Exclusion {

        public final String id;

        public final String name;

        public Integer amount;

        public final CollectionTracker.GainSource source;

        public final String reason;

        public final long expiresAt;

        public final void setAmount(Integer amount2) {
            this.amount = amount2;
        }

        public final Integer getAmount() {
            return this.amount;
        }

        public Exclusion(String id2, String name2, Integer amount2, CollectionTracker.GainSource source2, String reason2, long expiresAt2) {
            this.id = id2;
            this.name = name2;
            this.amount = amount2;
            this.source = source2;
            this.reason = reason2;
            this.expiresAt = expiresAt2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof CollectionTracker.Exclusion)) {
                return false;
            } else {
                CollectionTracker.Exclusion exclusion = (CollectionTracker.Exclusion) other;
                if (!Objects.equals(this.id, exclusion.id)) {
                    return false;
                } else if (!Objects.equals(this.name, exclusion.name)) {
                    return false;
                } else if (!Objects.equals(this.amount, exclusion.amount)) {
                    return false;
                } else if (this.source != exclusion.source) {
                    return false;
                } else {
                    return (Objects.equals(this.reason, exclusion.reason)) && (this.expiresAt == exclusion.expiresAt);
                }
            }
        }

        @Override
        public String toString() {
            long expiresAt2 = this.expiresAt;
            String reason2 = this.reason;
            CollectionTracker.GainSource source2 = this.source;
            Integer amount2 = this.amount;
            String name2 = this.name;
            String id2 = this.id;
            return "Exclusion(id=" + id2 + ", name=" + name2 + ", amount=" + amount2 + ", source=" + source2 + ", reason=" + reason2 + ", expiresAt=" + expiresAt2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.id == null ? 0 : this.id.hashCode();
            idx = idx * 31 + (this.name == null ? 0 : this.name.hashCode());
            idx = idx * 31 + (this.amount == null ? 0 : this.amount.hashCode());
            idx = idx * 31 + (this.source == null ? 0 : this.source.hashCode());
            idx = idx * 31 + this.reason.hashCode();
            return idx * 31 + Long.hashCode(this.expiresAt);
        }

        public final String getName() {
            return this.name;
        }

        public final CollectionTracker.GainSource getSource() {
            return this.source;
        }

        public final long getExpiresAt() {
            return this.expiresAt;
        }

        public final String getReason() {
            return this.reason;
        }

        public final String getId() {
            return this.id;
        }
    }

    public static final class PendingGain {

        public final String profileId;

        public final String id;

        public final String name;

        public int amount;

        public final CollectionTracker.GainSource source;

        public final long createdAt;

        public final long getCreatedAt() {
            return this.createdAt;
        }

        public final String getName() {
            return this.name;
        }

        public final int getAmount() {
            return this.amount;
        }

        public final void setAmount(int amount2) {
            this.amount = amount2;
        }

        public PendingGain(String profileId2, String id2, String name2, int amount2, CollectionTracker.GainSource source2, long createdAt2) {
            this.profileId = profileId2;
            this.id = id2;
            this.name = name2;
            this.amount = amount2;
            this.source = source2;
            this.createdAt = createdAt2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof CollectionTracker.PendingGain)) {
                return false;
            } else {
                CollectionTracker.PendingGain pendingGain = (CollectionTracker.PendingGain) other;
                if (!Objects.equals(this.profileId, pendingGain.profileId)) {
                    return false;
                } else if (!Objects.equals(this.id, pendingGain.id)) {
                    return false;
                } else if (!Objects.equals(this.name, pendingGain.name)) {
                    return false;
                } else if (this.amount != pendingGain.amount) {
                    return false;
                } else {
                    return !(this.source != pendingGain.source) && (this.createdAt == pendingGain.createdAt);
                }
            }
        }

        @Override
        public String toString() {
            long createdAt2 = this.createdAt;
            CollectionTracker.GainSource source2 = this.source;
            int amount2 = this.amount;
            String name2 = this.name;
            String id2 = this.id;
            String profileId2 = this.profileId;
            return "PendingGain(profileId=" + profileId2 + ", id=" + id2 + ", name=" + name2 + ", amount=" + amount2 + ", source=" + source2 + ", createdAt=" + createdAt2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.profileId.hashCode();
            idx = idx * 31 + this.id.hashCode();
            idx = idx * 31 + this.name.hashCode();
            idx = idx * 31 + Integer.hashCode(this.amount);
            idx = idx * 31 + this.source.hashCode();
            return idx * 31 + Long.hashCode(this.createdAt);
        }

        public final String getProfileId() {
            return this.profileId;
        }

        public final String getId() {
            return this.id;
        }

        public final CollectionTracker.GainSource getSource() {
            return this.source;
        }
    }

    public static final class ContainerDrop {

        public final String id;

        public final String name;

        public final long expiresAt;

        public final String getId() {
            return this.id;
        }

        public final long getExpiresAt() {
            return this.expiresAt;
        }

        public final String getName() {
            return this.name;
        }

        public ContainerDrop(String id2, String name2, long expiresAt2) {
            this.id = id2;
            this.name = name2;
            this.expiresAt = expiresAt2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof CollectionTracker.ContainerDrop)) {
                return false;
            } else {
                CollectionTracker.ContainerDrop containerDrop = (CollectionTracker.ContainerDrop) other;
                if (!Objects.equals(this.id, containerDrop.id)) {
                    return false;
                } else {
                    return (Objects.equals(this.name, containerDrop.name)) && (this.expiresAt == containerDrop.expiresAt);
                }
            }
        }

        @Override
        public String toString() {
            long expiresAt2 = this.expiresAt;
            String name2 = this.name;
            String id2 = this.id;
            return "ContainerDrop(id=" + id2 + ", name=" + name2 + ", expiresAt=" + expiresAt2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.id == null ? 0 : this.id.hashCode();
            idx = idx * 31 + this.name.hashCode();
            return idx * 31 + Long.hashCode(this.expiresAt);
        }
    }

   public final static class PurchaseExclusionParser {
      public static final CollectionTracker.PurchaseExclusionParser INSTANCE = new CollectionTracker.PurchaseExclusionParser();
      public static final Regex BAZAAR_REGEX = new Regex("^\\[Bazaar] (Bought|Claimed) ([\\d,]+)x (.+?)(?: for| worth) .+!$", RegexOption.IGNORE_CASE);
      public static final Regex AUCTION_PURCHASE_REGEX = new Regex("^You purchased (?:(\\d[\\d,]*)x )?(.+?) for [\\d,.]+ coins!$", RegexOption.IGNORE_CASE);
      public static final Regex AUCTION_CLAIM_REGEX = new Regex("^You claimed (.+?) from .+?'s auction!$", RegexOption.IGNORE_CASE);
      public static final Regex NPC_PURCHASE_REGEX = new Regex("^You bought (.+?)(?: x([\\d,]+))?(?: for [\\d,.]+ Coins?)?!$", RegexOption.IGNORE_CASE);
      public static final Regex STASH_WITHDRAWAL_REGEX = new Regex("^From stash: (.+)$", RegexOption.IGNORE_CASE);

      private Integer parseOptionalQuantity(MatchResult match, int idx) {
         String str = (String)match.getGroupValues().get(idx);
         return str.length() == 0 ? 1 : StringsKt.toIntOrNull(str.replace(",", ""));
      }

      public final CollectionTracker.PurchaseExclusionParser.Exclusion parseMessage(String str) {
         MatchResult match = BAZAAR_REGEX.matchEntire(str);
         if (match != null) {
            MatchResult match2 = match;
            CollectionTracker.PurchaseExclusionParser.Exclusion exclusion = null;
            String text = (String)match2.getGroupValues().get(3);
            Integer intVal = INSTANCE.parseRequiredQuantity(match2, 2);
            if (intVal != null) {
               exclusion = new CollectionTracker.PurchaseExclusionParser.Exclusion(text, intVal, CollectionTracker.PurchaseExclusionParser.Source.BAZAAR);
               return exclusion;
            } else {
               return null;
            }
         } else {
            match = AUCTION_PURCHASE_REGEX.matchEntire(str);
            if (match != null) {
               MatchResult match3 = match;
               CollectionTracker.PurchaseExclusionParser.Exclusion exclusion2 = null;
               String text2 = (String)match3.getGroupValues().get(2);
               Integer intVal2 = INSTANCE.parseOptionalQuantity(match3, 1);
               if (intVal2 != null) {
                  exclusion2 = new CollectionTracker.PurchaseExclusionParser.Exclusion(text2, intVal2, CollectionTracker.PurchaseExclusionParser.Source.AUCTION_PURCHASE);
                  return exclusion2;
               } else {
                  return null;
               }
            } else {
               match = AUCTION_CLAIM_REGEX.matchEntire(str);
               if (match != null) {
                  MatchResult match4 = match;
                  return new CollectionTracker.PurchaseExclusionParser.Exclusion((String)match4.getGroupValues().get(1), null, CollectionTracker.PurchaseExclusionParser.Source.AUCTION_CLAIM);
               } else {
                  match = NPC_PURCHASE_REGEX.matchEntire(str);
                  if (match != null) {
                     MatchResult match5 = match;
                     CollectionTracker.PurchaseExclusionParser.Exclusion exclusion3 = null;
                     String text3 = (String)match5.getGroupValues().get(1);
                     Integer intVal3 = INSTANCE.parseOptionalQuantity(match5, 2);
                     if (intVal3 != null) {
                        exclusion3 = new CollectionTracker.PurchaseExclusionParser.Exclusion(text3, intVal3, CollectionTracker.PurchaseExclusionParser.Source.NPC);
                        return exclusion3;
                     } else {
                        return null;
                     }
                  } else {
                     match = STASH_WITHDRAWAL_REGEX.matchEntire(str);
                     if (match != null) {
                        MatchResult match6 = match;
                        return new CollectionTracker.PurchaseExclusionParser.Exclusion((String)match6.getGroupValues().get(1), null, CollectionTracker.PurchaseExclusionParser.Source.STASH);
                     } else {
                        return null;
                     }
                  }
               }
            }
         }
      }

      private Integer parseRequiredQuantity(MatchResult match, int idx) {
         return StringsKt.toIntOrNull(((String)match.getGroupValues().get(idx)).replace(",", ""));
      }

      public static final class Exclusion {
         public final String name;
         public final Integer amount;
         public final CollectionTracker.PurchaseExclusionParser.Source source;

         public Exclusion(String name2, Integer amount2, CollectionTracker.PurchaseExclusionParser.Source source2) {
            this.name = name2;
            this.amount = amount2;
            this.source = source2;
         }

         public final String getName() {
            return this.name;
         }

         public final Integer getAmount() {
            return this.amount;
         }

         public final CollectionTracker.PurchaseExclusionParser.Source getSource() {
            return this.source;
         }

         @Override
         public String toString() {
            CollectionTracker.PurchaseExclusionParser.Source source2 = this.source;
            Integer amount2 = this.amount;
            String name2 = this.name;
            return "Exclusion(name=" + name2 + ", amount=" + amount2 + ", source=" + source2 + ")";
         }

         @Override
         public int hashCode() {
            int idx = this.name.hashCode();
            idx = idx * 31 + (this.amount == null ? 0 : this.amount.hashCode());
            return idx * 31 + this.source.hashCode();
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof CollectionTracker.PurchaseExclusionParser.Exclusion)) {
               return false;
            } else {
               CollectionTracker.PurchaseExclusionParser.Exclusion exclusion = (CollectionTracker.PurchaseExclusionParser.Exclusion)other;
               if (!Objects.equals(this.name, exclusion.name)) {
                  return false;
               } else {
                  return (Objects.equals(this.amount, exclusion.amount)) && (this.source == exclusion.source);
               }
            }
         }
      }

      public static enum Source {
         BAZAAR("bazaar purchase"),
         AUCTION_PURCHASE("auction purchase"),
         AUCTION_CLAIM("auction claim"),
         NPC("NPC purchase"),
         STASH("stash withdrawal");

         public final String label;
         public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

         private Source(String label2) {
            this.label = label2;
         }

         public final String getLabel() {
            return this.label;
         }

      }
   }
}
