package zip.nebula.client.feature.miningqol.core;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.io.BufferedReader;
import java.io.Closeable;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.io.CloseableKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.SkyBlockEvents.MineshaftEnteredEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.mining.mineshaft.corpse.CorpseKeyStorageScanner;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCode;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftCorpseKeySelector;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCrystalType;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftEntityMatcher;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftGeometryHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftHostBridgeFeature;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobType;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftStorageKeyPlan;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
import zip.nebula.client.feature.mining.core.MiningPositionHelper;
import zip.nebula.client.feature.mining.mineshaft.corpse.SeenCorpse;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.mineshaft.corpse.TabCorpse;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.entity.HypixelMobTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.wolf.Wolf;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class MineshaftCorpseDetector {

    public static final MineshaftCorpseDetector INSTANCE = new MineshaftCorpseDetector();

    public static final Map lookupMap = MineshaftCorpseKeySelector.INSTANCE.getLookupMap();

    public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) MineshaftCorpseDetector::getContextSecondaryAlt));

    public static MineshaftCode context;

    public static final ArrayList entries = new ArrayList();

    public static final List items = entries;

    public static List itemsPrimary = CollectionsKt.emptyList();

    public static Map lookupMapPrimary = MapsKt.emptyMap();

    public static int count;

    public static ShaftFacts shaftFacts = new ShaftFacts(false, 0L, null, 0L, 0, 0, 0, 0.0, 0.0, false, null, null, null, null, null, null, null, 0, 0, null, 0, 0, null, null, false, 0, false, null, 0L, null, 1073741823, null);

    public static boolean enabled;

    public static Long elapsedMs;

    public static ArmorStand armorStand;

    public static long timestamp;

    public static boolean enabledPrimary;

    public static boolean enabledSecondary;

    public static int countPrimary = -1;

    public static long timestampPrimary;

    public static long timestampSecondary;

    public static boolean enabledFallback;

    public static int countSecondary;

    public static int tickCounter;

    public static int countFallback;

    public static CorpseShareState currentCorpseShareState = CorpseShareState.NONE;

    public static long timestampFallback;

    public static Map lookupMapSecondary = MapsKt.emptyMap();

    public static Map lookupMapFallback = MapsKt.emptyMap();

    public static final HashMap cacheMap = new HashMap();

    public static FrozenCorpseTier frozenCorpseTier;

    public static int countExtra;

    public static int countAux;

    public static final MineshaftCorpseDetector.CorpseEntityTracker contextPrimary = new MineshaftCorpseDetector.CorpseEntityTracker();

    public static final HashSet seenSet = new HashSet();

    public static List itemsSecondary = CollectionsKt.emptyList();

    public static final LinkedHashMap orderedMap = new LinkedHashMap();

    public static int tickCounterPrimary;

    public static int tickCounterSecondary;

    public static Long elapsedMsPrimary;

    public static Integer index;

    public static ShaftPoint contextSecondary = new ShaftPoint(0.0, 0.0, 0.0);

    public static Long elapsedMsSecondary;

    public static Long elapsedMsFallback;

    public static Long elapsedMsExtra;

    public final MineshaftEntityMatcher resolveContextForCount(int idx) {
        return (MineshaftEntityMatcher) orderedMap.get(idx);
    }

    @Subscribe
    public final void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
        if (this.isReady() && this.isReadySecondary() && tabListUpdateEvent.isState()) {
            Iterable strippedLines = TabListManager.INSTANCE.getStrippedLines();
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(strippedLines, 10));
            for (Object item : strippedLines) {
                String str = (String) item;
                list.add(StringsKt.trim(str).toString());
            }
            List list2 = (List) list;
            if (!enabledFallback) {
                strippedLines = list2;
                boolean matched;
                if (strippedLines instanceof Collection && ((Collection) strippedLines).isEmpty()) {
                    matched = false;
                } else {
                    Iterator it = strippedLines.iterator();
                    matched = false;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        String text = (String) obj;
                        if (Objects.equals(text, "Frozen Corpses:")) {
                            matched = true;
                            break;
                        }
                    }
                }
                if (matched) {
                    enabledFallback = true;
                }
            }
            strippedLines = list2;
            int idx = 0;
            Collection list3 = new ArrayList();
            for (Object item2 : strippedLines) {
                String text2 = (String) item2;
                TabCorpse tabCorpse = MineshaftStateTracker.INSTANCE.parseTextActive(text2);
                if (tabCorpse != null) {
                    TabCorpse tabCorpse2 = tabCorpse;
                    list3.add(tabCorpse2);
                }
            }
            itemsPrimary = (List) list3;
            strippedLines = list2;
            idx = 0;
            Collection list4 = new ArrayList();
            for (Object item3 : strippedLines) {
                String text3 = (String) item3;
                Pair pair = MineshaftStateTracker.INSTANCE.parseTextFallback(text3);
                if (pair != null) {
                    Pair pair2 = pair;
                    list4.add(pair2);
                }
            }
            lookupMapPrimary = MapsKt.toMap((List) list4);
            Iterator it2 = list2.iterator();
            Integer intVal;
            intVal = null;
            while (it2.hasNext()) {
                    String text4 = (String) it2.next();
                    Integer intVal2 = MineshaftStateTracker.INSTANCE.resolveIndexForLabel(text4, "Cold Resistance: ");
                    if (intVal2 == null) {
                        continue;
                    }
                    intVal = intVal2;
                    break;
                }
            if (intVal != null) {
                idx = intVal.intValue();
                count = idx;
            }
        }
    }

    public static final boolean matchesArmorStand(ArmorStand armorStand2) {
        return !armorStand2.hasCustomName();
    }

    private double getDistance() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return (double) player.getHealth() / (double) player.getMaxHealth();
    }

    private ShaftFacts getShaftFacts() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        boolean isReady = this.isReady();
        MineshaftCode mineshaftCode = context;
        long val = timestamp;
        long val2 = isReady ? timestamp - timestampSecondary : 0L;
        int idx = countSecondary;
        int index2 = count;
        int index3 = tickCounter;
        double attributeValue = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
        double distance = this.getDistance();
        Iterable iterable = entries;
        List list = itemsPrimary;
        boolean flag = enabledFallback;
        double value = distance;
        double value2 = attributeValue;
        int index4 = index3;
        int index5 = index2;
        int index6 = idx;
        long val3 = val2;
        long val4 = val;
        Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            CorpseEntry corpseEntry = (CorpseEntry) item;
            list2.add(new SeenCorpse(corpseEntry.getCorpseType(), corpseEntry.getGridCell(), corpseEntry.isLooted()));
        }
        List list3 = (List) list2;
        List list4 = isReady ? itemsSecondary : CollectionsKt.emptyList();
        Boolean boolVal;
        if ((mineshaftCode != null) && (mineshaftCode.isCrystalVariant())) {
            Map map = lookupMapPrimary;
            MineshaftCrystalType shaftType = mineshaftCode.getShaftType();
            boolVal = (Boolean) map.get(shaftType != null ? shaftType.getLabelPrimary() : null);
        } else {
            boolVal = null;
        }
        Map map2 = lookupMapSecondary;
        Map map3 = lookupMapFallback;
        Map map4 = new HashMap(cacheMap);
        int index7 = countExtra;
        int index8 = countAux;
        iterable = orderedMap.values();
        int index9 = index8;
        int index10 = index7;
        Map map5 = map4;
        Map map6 = map3;
        Map map7 = map2;
        Boolean boolVal2 = boolVal;
        List list5 = list4;
        list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item2 : iterable) {
            MineshaftEntityMatcher mineshaftEntityMatcher = (MineshaftEntityMatcher) item2;
            list2.add(mineshaftEntityMatcher.getCountAlt());
        }
        List list6 = (List) list2;
        int index11 = tickCounterPrimary;
        int index12 = tickCounterSecondary;
        Long val5 = elapsedMsPrimary;
        Integer intVal = index;
        boolean matched = enabledSecondary;
        int index13 = countFallback;
        boolean matched2 = enabled;
        CorpseShareState corpseShareState = currentCorpseShareState;
        long val6 = timestampFallback;
        ShaftPoint shaftPoint = MineshaftVectorUtil.toPointDto(player.position());
        long val7 = val6;
        CorpseShareState corpseShareState2 = corpseShareState;
        boolean matched3 = matched2;
        int index14 = index13;
        boolean matched4 = matched;
        Integer intVal2 = intVal;
        Long val8 = val5;
        int index15 = index12;
        int index16 = index11;
        return new ShaftFacts(isReady, val4, mineshaftCode, val3, index6, index5, index4, value2, value, flag, list, list3, list5, boolVal2, map7, map6, map5, index10, index9, list6, index16, index15, val8, intVal2, matched4, index14, matched3, corpseShareState2, val7, shaftPoint);
    }

    public static final boolean matchesCount(int idx) {
        Entity entity = MinecraftAccessor.getLevel().getEntity(idx);
        return (entity != null) && (!entity.isRemoved());
    }

    private void updateState() {
        String str = (String) CollectionsKt.firstOrNull(TabListStateTracker.INSTANCE.getSecondaryItems());
        if (str != null) {
            str = NebulaRuntime.parseTextPrimary(str);
            if (str != null) {
                String text = str;
                MineshaftCode mineshaftCode = MineshaftStateTracker.INSTANCE.parseTextAux(text);
                if (mineshaftCode != null) {
                    MineshaftCode mineshaftCode2 = mineshaftCode;
                    context = mineshaftCode2;
                    return;
                }
            }
        }
    }

    public final List getItems() {
        return items;
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        if (worldChangeEvent.getWorld() != null) {
            elapsedMsFallback = System.currentTimeMillis() + 4500L;
        }
        elapsedMs = null;
        armorStand = null;
        if (enabledPrimary) {
            context = null;
            entries.clear();
            itemsPrimary = CollectionsKt.emptyList();
            lookupMapPrimary = MapsKt.emptyMap();
            count = 0;
            enabledPrimary = false;
            countPrimary = -1;
            enabledFallback = false;
            countSecondary = 0;
            tickCounter = 0;
            contextPrimary.clear();
            seenSet.clear();
            itemsSecondary = CollectionsKt.emptyList();
            orderedMap.clear();
            tickCounterPrimary = 0;
            tickCounterSecondary = 0;
            elapsedMsPrimary = null;
            index = null;
            lookupMapFallback = MapsKt.emptyMap();
            cacheMap.clear();
            frozenCorpseTier = null;
        }
    }

    private String resolveLabelForContext(CorpseEntry corpseEntry) {
        return corpseEntry.getCorpseType().getLabel() + " corpse at " + BlockPos.containing(corpseEntry.getPosition()).toShortString();
    }

    public final boolean isEnabled() {
        return enabled;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        long val = timestamp;
        timestamp = val + 1L;
        boolean isSecondaryActive = SkyBlockProfileTracker.INSTANCE.isSecondaryActive();
        boolean flag = this.isReadySecondary() && (this.isReady() || shaftFacts.isInShaft() || MineshaftHostBridgeFeature.INSTANCE.isEntry());
        if (flag && isSecondaryActive && timestamp % (long) 10 == 0L) {
            this.updateStateActive();
        }
        Long val2 = elapsedMs;
        if (this.isReadySecondary() && armorStand == null && val2 != null && timestamp - val2 <= 100L) {
            this.updateStateCached();
        }
        if (this.isReady()) {
            if (!enabledPrimary) {
                this.updateStatePrimary();
            }
            if (flag && context == null) {
                this.updateState();
            }
            if (flag) {
                this.updateStateAux();
            }
            if (timestamp % (long) 10 == 0L) {
                this.updateStateNext();
            }
            if (flag && timestamp % (long) 10 == 0L) {
                Map map;
                if (EnterMineshaftsFeature.INSTANCE.getLootKeyCorpses()) {
                    label120: {
                        MineshaftStorageKeyPlan state = CorpseKeyStorageScanner.INSTANCE.getState();
                        if (state != null) {
                            MineshaftStorageKeyPlan mineshaftStorageKeyPlan = state;
                            MineshaftStorageKeyPlan mineshaftStorageKeyPlan2 = mineshaftStorageKeyPlan.isEnabled() ? mineshaftStorageKeyPlan : null;
                            if (mineshaftStorageKeyPlan2 != null) {
                                map = mineshaftStorageKeyPlan2.getEntries();
                                break label120;
                            }
                        }
                        map = null;
                    }
                    if (map == null) {
                        map = MapsKt.emptyMap();
                    }
                } else {
                    map = MapsKt.emptyMap();
                }
                lookupMapFallback = map;
            }
            if (flag && timestamp % (long) 10 == 0L) {
                this.updateStateSecondary();
            }
            if (flag) {
                this.updateStateExtra();
            }
        }
        if (flag && (isSecondaryActive || shaftFacts.isInShaft())) {
            shaftFacts = this.getShaftFacts();
        }
    }

    private void updateStatePrimary() {
        enabledPrimary = true;
        timestampSecondary = timestamp;
        enabledSecondary = false;
        countFallback = 0;
        enabled = false;
        countSecondary = 0;
        currentCorpseShareState = CorpseShareState.NONE;
        timestampFallback = 0L;
    }

    private boolean canHandleContext(MineshaftEntityMatcher mineshaftEntityMatcher, long longVal) {
        Long timestamp2 = mineshaftEntityMatcher.getTimestamp();
        boolean flag;
        if (timestamp2 != null) {
            long val = timestamp2.longValue();
            flag = timestamp - val <= longVal;
        } else {
            flag = false;
        }
        return flag;
    }

    private void updateStateSecondary() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Sequence sequence = MobHeadTextureUtil.getSequence();
        sequence = SequencesKt.filter(SequencesKt.filter(sequence, MineshaftCorpseDetector.ConsumerCallback.INSTANCE), ((kotlin.jvm.functions.Function1) livingEntity -> MineshaftCorpseDetector.matchesPlayer(player, (LivingEntity) livingEntity)));
        for (Object item : KotlinResultUtils.iterable(sequence)) {
            LivingEntity livingEntity2 = (LivingEntity) item;
            String str;
            switch ((Object) (livingEntity2)) {
               case Wolf _ -> {
      str = "wolf";
               }
               case Player _ -> {
      str = "player";
               }
               case null, default -> {
      continue;
               }
            }
            String text = str;
            MineshaftEntityMatcher mineshaftEntityMatcher = (MineshaftEntityMatcher) orderedMap.get(livingEntity2.getId());
            if (mineshaftEntityMatcher == null || !mineshaftEntityMatcher.isSecondaryEnabled() && !mineshaftEntityMatcher.isAuxEnabled()) {
                String mobName = HypixelMobTracker.INSTANCE.getMobName(livingEntity2);
                MineshaftMobType mineshaftMobType = MineshaftCorpseDetector.CorpseEquipmentClassifier.INSTANCE.resolveWolf(text, INSTANCE.resolveLabelForItemStack(livingEntity2.getItemBySlot(EquipmentSlot.MAINHAND)), INSTANCE.resolveLabelForItemStack(livingEntity2.getItemBySlot(EquipmentSlot.HEAD)), mobName);
                if (mineshaftEntityMatcher == null) {
                    if (mineshaftMobType != null) {
                        INSTANCE.applyEntity(livingEntity2, mineshaftMobType, mobName);
                    }
                } else {
                    if (mineshaftMobType == null) {
                        MineshaftMobType mineshaftMobType2;
                        if (mobName != null) {
                            mineshaftMobType2 = MineshaftCorpseDetector.CorpseEquipmentClassifier.INSTANCE.computeMineshaftMobType(mobName);
                        } else {
                            mineshaftMobType2 = null;
                        }
                        if (mineshaftMobType2 == null) {
                            orderedMap.remove(Integer.valueOf(livingEntity2.getId()));
                            continue;
                        }
                    }
                    if (mineshaftMobType != null) {
                        mineshaftEntityMatcher.setBowman(mineshaftMobType);
                        mineshaftEntityMatcher.setAuxEnabled(INSTANCE.canHandleMineshaftMobType(mineshaftMobType, mobName));
                    }
                }
            }
        }
    }

    public final void updateStateFallback() {
        if (MinecraftAccessor.getPlayer() != null) {
            this.updateStateActive();
        }
    }

    private void applyClientboundAddEntityPacket(ClientboundAddEntityPacket clientboundAddEntityPacket) {
        if (clientboundAddEntityPacket.getData() != MinecraftAccessor.getPlayer().getId()) {
            MineshaftEntityMatcher mineshaftEntityMatcher = (MineshaftEntityMatcher) orderedMap.get(clientboundAddEntityPacket.getData());
            if (mineshaftEntityMatcher != null) {
                mineshaftEntityMatcher.setTimestamp(timestamp);
            }
        }
    }

    public final boolean isReady() {
        return SkyBlockProfileTracker.INSTANCE.isAltActive() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GLACITE_MINESHAFT;
    }

    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        if (this.isReady() && this.isReadySecondary()) {
            Packet packet = pre.getPacket();
            if (packet instanceof ClientboundBundlePacket) {
                Iterable iterable = ((ClientboundBundlePacket) packet).subPackets();
                for (Object item : iterable) {
                    Packet packet2 = (Packet) item;
                    this.applyPacket(packet2);
                }
            } else {
                this.applyPacket(packet);
            }
        }
    }

    private void updateStateExtra() {
        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
        Iterable values = orderedMap.values();
        for (Object item : values) {
            MineshaftEntityMatcher mineshaftEntityMatcher = (MineshaftEntityMatcher) item;
            LivingEntity livingEntity = INSTANCE.resolveEntityForCount(mineshaftEntityMatcher.getCount());
            if (livingEntity == null) {
                mineshaftEntityMatcher.setEnabled(false);
                mineshaftEntityMatcher.setAmount(Double.MAX_VALUE);
                mineshaftEntityMatcher.setExtraEnabled(false);
            } else {
                mineshaftEntityMatcher.setEnabled(true);
                AABB boundingBox = livingEntity.getBoundingBox();
                mineshaftEntityMatcher.setEntry(MineshaftVectorUtil.toPointDto(livingEntity.position()));
                mineshaftEntityMatcher.setAmount(MiningPositionHelper.distanceToBox(boundingBox, eyePosition));
                if (!mineshaftEntityMatcher.isSecondaryEnabled() && livingEntity.getHealth() <= 0.0F) {
                    mineshaftEntityMatcher.setSecondaryEnabled(true);
                    double value = NebulaRuntime.computeDistance(mineshaftEntityMatcher.getAmount(), 1);
                    String bowmanAlt = mineshaftEntityMatcher.getBowmanAlt();
                    NebulaChatLogger.logText("Mineshaft", "Mob killed: " + bowmanAlt + " at " + value);
                }
                mineshaftEntityMatcher.setAltEnabled(!mineshaftEntityMatcher.isSecondaryEnabled() && mineshaftEntityMatcher.getBowman() != MineshaftMobType.LITTLEFOOT && livingEntity.getHealth() > livingEntity.getMaxHealth());
                double value2 = mineshaftEntityMatcher.getBowman() == MineshaftMobType.MAGE ? 10.0 : 3.0;
                mineshaftEntityMatcher.setExtraEnabled(!mineshaftEntityMatcher.isSecondaryEnabled() && mineshaftEntityMatcher.getAmount() <= value2 && AimPointSampler.findBestVisiblePointDefault(boundingBox, eyePosition, value2, boundingBox.getCenter().subtract(eyePosition).normalize(), null, null, 48, null) != null);
            }
        }
    }

    public static final boolean matchesLabel(String str, ArmorStand armorStand2) {
        return armorStand2.isInvisible() && armorStand2.hasCustomName() && MineshaftStateTracker.INSTANCE.canHandleLabel(NebulaRuntime.parseTextSecondary(armorStand2.getCustomName().getString()), str);
    }

    private List getItemsAlt() {
        if (context == null) {
            return CollectionsKt.emptyList();
        } else {
            MineshaftCode mineshaftCode = context;
            MineshaftCorpseDetector.CorpseLocationCatalog.Companion COMPANION = MineshaftCorpseDetector.CorpseLocationCatalog.COMPANION;
            List locationsForShaft = this.getContext().getLocationsForShaft(mineshaftCode);
            Iterable iterable = entries;
            List list = locationsForShaft;
            MineshaftCorpseDetector.CorpseLocationCatalog.Companion companion = COMPANION;
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                CorpseEntry corpseEntry = (CorpseEntry) item;
                list2.add(corpseEntry.getGridCell());
            }
            List list3 = (List) list2;
            return companion.filterUnvisitedLocations(list, list3, SetsKt.plus(contextPrimary.getConfirmedPositions(), seenSet));
        }
    }

    private MineshaftCorpseDetector.CorpseLocationCatalog getContext() {
        Lazy lazy = lazyValue;
        return (MineshaftCorpseDetector.CorpseLocationCatalog) lazy.getValue();
    }

    private void applyFrozenCorpseTier(FrozenCorpseTier frozenCorpseTier2) {
        if (lookupMap.containsKey(frozenCorpseTier2)) {
            frozenCorpseTier = frozenCorpseTier2;
            this.updateStateActive();
        }
        CorpseEntry corpseEntry;
        label91: {
            corpseEntry = this.getContextPrimary();
            if (corpseEntry != null) {
                CorpseEntry corpseEntry2 = corpseEntry;
                corpseEntry = corpseEntry2.getCorpseType() == frozenCorpseTier2 ? corpseEntry2 : null;
                if (corpseEntry != null) {
                    break label91;
                }
            }
            Iterable iterable = entries;
            Collection list = new ArrayList();
            for (Object item : iterable) {
                CorpseEntry corpseEntry3 = (CorpseEntry) item;
                if (corpseEntry3.getCorpseType() == frozenCorpseTier2 && !corpseEntry3.isLooted() && corpseEntry3.getPosition().distanceTo(MinecraftAccessor.getPlayer().position()) <= 6.0) {
                    list.add(item);
                }
            }
            iterable = (List) list;
            Iterator it = iterable.iterator();
            if (!it.hasNext()) {
                corpseEntry = null;
            } else {
                Object obj = it.next();
                if (!it.hasNext()) {
                    corpseEntry = (CorpseEntry) obj;
                } else {
                    CorpseEntry corpseEntry4 = (CorpseEntry) obj;
                    double distance2 = corpseEntry4.getPosition().distanceTo(MinecraftAccessor.getPlayer().position());
                    do {
                        Object item2 = it.next();
                        CorpseEntry corpseEntry5 = (CorpseEntry) item2;
                        double distance3 = corpseEntry5.getPosition().distanceTo(MinecraftAccessor.getPlayer().position());
                        if (Double.compare(distance2, distance3) > 0) {
                            obj = item2;
                            distance2 = distance3;
                        }
                    } while (it.hasNext());
                    corpseEntry = (CorpseEntry) obj;
                }
            }
            if (corpseEntry == null) {
                return;
            }
        }
        CorpseEntry corpseEntry6 = corpseEntry;
        this.handleMineshaftAlt(corpseEntry6, "loot");
    }

    private void applyPacket(Packet packet) {
        switch ((Object) (packet)) {
           case ClientboundAddEntityPacket _ -> {
      if (Objects.equals(((ClientboundAddEntityPacket) packet).getType(), EntityTypes.ARROW) || Objects.equals(((ClientboundAddEntityPacket) packet).getType(), EntityTypes.WITHER_SKULL)) {
                    this.applyClientboundAddEntityPacket((ClientboundAddEntityPacket) packet);
                }
           }
           case ClientboundHurtAnimationPacket _ -> {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if ((player != null) && (((ClientboundHurtAnimationPacket) packet).id() == player.getId())) {
                    this.updateStateAlt();
                }
           }
           case ClientboundSetEntityMotionPacket _ -> {
      LocalPlayer player2 = MinecraftAccessor.getPlayer();
      if (((player2 != null) && (((ClientboundSetEntityMotionPacket) packet).id() == player2.getId())) && MineshaftGeometryHelper.INSTANCE.isDistance(((ClientboundSetEntityMotionPacket) packet).movement().x, ((ClientboundSetEntityMotionPacket) packet).movement().z)) {
                    contextSecondary = new ShaftPoint(((ClientboundSetEntityMotionPacket) packet).movement().x, ((ClientboundSetEntityMotionPacket) packet).movement().y, ((ClientboundSetEntityMotionPacket) packet).movement().z);
                    elapsedMsSecondary = timestamp;
                }
           }
           case null, default -> {}
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String str = null;
        String text = null;
        FrozenCorpseTier frozenCorpseTier2 = null;
        String text2 = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (MineshaftStateTracker.INSTANCE.canHandleLabelAlt(text2)) {
            elapsedMs = timestamp;
            armorStand = null;
            new MineshaftEnteredEvent.Entry().postEvent();
        } else {
            Object corpseShareState = MineshaftStateTracker.INSTANCE.computeCorpseShareState(text2);
            if (corpseShareState != null) {
                CorpseShareState corpseShareState2 = ((CorpseShareState) corpseShareState);
                currentCorpseShareState = corpseShareState2;
                timestampFallback = timestamp;
            }
            if (Objects.equals(text2, "You may only use this command after 4s on the server!")) {
                long val = elapsedMsFallback != null ? elapsedMsFallback : 0L;
                long val2 = System.currentTimeMillis() + 1000L;
                elapsedMsFallback = Math.max(val, val2);
                NebulaChatLogger.logText("Mineshaft", "The server refused a command, it takes them 4 s after joining");
            }
            if (this.isReady()) {
                Integer intVal = MineshaftStateTracker.INSTANCE.parseTextSecondary(text2);
                if (intVal != null) {
                    enabledSecondary = true;
                    countFallback = intVal;
                } else if (MineshaftStateTracker.INSTANCE.canHandleLabelNext(text2)) {
                    int idx = tickCounter++;
                } else if (MineshaftStateTracker.INSTANCE.canHandleLabelExtra(text2)) {
                    enabled = true;
                } else if (this.isReadySecondary() && MineshaftStateTracker.INSTANCE.canHandleLabelFallback(text2)) {
                    Iterable values = orderedMap.values();
                    Collection list = new ArrayList();
                    for (Object item : values) {
                        MineshaftEntityMatcher mineshaftEntityMatcher = (MineshaftEntityMatcher) item;
                        if (mineshaftEntityMatcher.getBowman() == MineshaftMobType.LITTLEFOOT && mineshaftEntityMatcher.isEnabled() && !mineshaftEntityMatcher.isSecondaryEnabled()) {
                            list.add(item);
                        }
                    }
                    values = (List) list;
                    Iterator it = values.iterator();
                    if (!it.hasNext()) {
                        corpseShareState = null;
                    } else {
                        Object obj = it.next();
                        if (!it.hasNext()) {
                            corpseShareState = obj;
                        } else {
                            MineshaftEntityMatcher mineshaftEntityMatcher2 = (MineshaftEntityMatcher) obj;
                            double amount = mineshaftEntityMatcher2.getAmount();
                            do {
                                Object item2 = it.next();
                                MineshaftEntityMatcher mineshaftEntityMatcher3 = (MineshaftEntityMatcher) item2;
                                double amount2 = mineshaftEntityMatcher3.getAmount();
                                if (Double.compare(amount, amount2) > 0) {
                                    obj = item2;
                                    amount = amount2;
                                }
                            } while (it.hasNext());
                            corpseShareState = obj;
                        }
                    }
                    Object mineshaftEntityMatcher4 = (corpseShareState);
                    if ((MineshaftEntityMatcher)(corpseShareState) != null) {
                        ((MineshaftEntityMatcher) mineshaftEntityMatcher4).setFallbackEnabled(true);
                    }
                } else if (MineshaftStateTracker.INSTANCE.canHandleLabelPrimary(text2)) {
                    elapsedMsExtra = timestamp;
                } else if (MineshaftStateTracker.INSTANCE.canHandleLabel(text2)) {
                    CorpseEntry contextPrimary2 = this.getContextPrimary();
                    if (contextPrimary2 != null) {
                        CorpseEntry corpseEntry = contextPrimary2;
                        INSTANCE.handleMineshaftAlt(corpseEntry, "already looted");
                    }
                } else if (MineshaftStateTracker.INSTANCE.canHandleLabelActive(text2)) {
                    CorpseEntry contextPrimary3 = this.getContextPrimary();
                    if (contextPrimary3 != null) {
                        contextPrimary3.setKeyRefused(true);
                    }
                    label182: {
                        if (contextPrimary3 != null) {
                            FrozenCorpseTier corpseType = contextPrimary3.getCorpseType();
                            if (corpseType != null) {
                                FrozenCorpseTier frozenCorpseTier3 = corpseType;
                                FrozenCorpseTier frozenCorpseTier4 = lookupMap.containsKey(frozenCorpseTier3) ? frozenCorpseTier3 : null;
                                if (frozenCorpseTier4 != null) {
                                    FrozenCorpseTier frozenCorpseTier5 = frozenCorpseTier4;
                                    corpseShareState = MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary().get(frozenCorpseTier5);
                                    Integer intVal2 = (Integer) lookupMapSecondary.get(frozenCorpseTier5);
                                    str = ", " + corpseShareState + "s in the inventory: " + (intVal2 != null ? intVal2 : 0);
                                    if (str != null) {
                                        break label182;
                                    }
                                }
                            }
                        }
                        str = "";
                    }
                    String text3;
                    String text4;
                    label173: {
                        text3 = str;
                        text = "Mineshaft";
                        if (contextPrimary3 != null) {
                            String text5 = "Mineshaft";
                            text4 = INSTANCE.resolveLabelForContext(contextPrimary3);
                            text = text5;
                            if (text4 != null) {
                                break label173;
                            }
                        }
                        text4 = "a corpse";
                    }
                    String text6 = text4;
                    NebulaChatLogger.logText(text, "Missing key for " + text6 + ": " + text2 + text3);
                } else if (MineshaftStateTracker.INSTANCE.saveData(text2)) {
                    label167: {
                        CorpseEntry contextPrimary4 = this.getContextPrimary();
                        if (contextPrimary4 != null) {
                            FrozenCorpseTier corpseType2 = contextPrimary4.getCorpseType();
                            if (corpseType2 != null) {
                                FrozenCorpseTier frozenCorpseTier6 = corpseType2;
                                frozenCorpseTier2 = lookupMap.containsKey(frozenCorpseTier6) ? frozenCorpseTier6 : null;
                                if (frozenCorpseTier2 != null) {
                                    break label167;
                                }
                            }
                        }
                        frozenCorpseTier2 = frozenCorpseTier;
                    }
                    FrozenCorpseTier frozenCorpseTier7 = frozenCorpseTier2;
                    if (frozenCorpseTier7 != null) {
                        Integer intVal3 = (Integer) cacheMap.merge(frozenCorpseTier7, 1, ((java.util.function.BiFunction) (arg, obj3) -> MineshaftCorpseDetector.resolveIndexForFunction(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj3)));
                    }
                } else {
                    FrozenCorpseTier frozenCorpseTier8 = MineshaftStateTracker.INSTANCE.parseText(text2);
                    if (frozenCorpseTier8 != null) {
                        FrozenCorpseTier frozenCorpseTier9 = frozenCorpseTier8;
                        this.applyFrozenCorpseTier(frozenCorpseTier9);
                    }
                }
            }
        }
    }

    public final void handleMineshaft(ShaftPoint shaftPoint, String str) {
        if (seenSet.add(shaftPoint)) {
            NebulaChatLogger.logText("Mineshaft", "Ruled out the corpse spot at " + shaftPoint + ", " + str);
            itemsSecondary = this.getItemsAlt();
        }
    }

    private void updateStateAux() {
        Iterator it = TabListStateTracker.INSTANCE.getSecondaryItems().iterator();
        Integer intVal;
        intVal = null;
        while (it.hasNext()) {
                String str = (String) it.next();
                Integer intVal2 = MineshaftStateTracker.INSTANCE.parseTextAlt(NebulaRuntime.parseTextPrimary(str));
                if (intVal2 == null) {
                    continue;
                }
                intVal = intVal2;
                break;
            }
        if (intVal != null) {
            int idx = intVal;
            if (idx > countSecondary) {
                countSecondary = idx;
            }
        }
    }

    public final long getTimestamp() {
        return timestamp;
    }

    @Subscribe
    public final void onSend(PacketEvent.Send send) {
        Packet packet = send.getPacket();
        if (packet instanceof ServerboundInteractPacket) {
            ServerboundInteractPacket serverboundInteractPacket = (packet instanceof ServerboundInteractPacket ? (ServerboundInteractPacket) packet : null);
            if (this.isReady()) {
                countPrimary = serverboundInteractPacket.entityId();
                timestampPrimary = timestamp;
            }
        }
    }

    public final Long getElapsedMs() {
        return elapsedMs;
    }

    public final ShaftPoint getContextSecondary() {
        return contextSecondary;
    }

    private CorpseEntry getContextPrimary() {
        Object obj = null;
        CorpseEntry corpseEntry;
        if (timestamp - timestampPrimary > 20L) {
            corpseEntry = null;
        } else {
            Iterable iterable = entries;
            label29: {
                for (Object item : iterable) {
                    CorpseEntry corpseEntry2 = (CorpseEntry) item;
                    ArmorStand armorStand2 = corpseEntry2.getArmorStand();
                    if ((armorStand2 != null) && (armorStand2.getId() == countPrimary)) {
                        obj = item;
                        break label29;
                    }
                }
                obj = null;
            }
            corpseEntry = (CorpseEntry) obj;
        }
        return corpseEntry;
    }

    public final boolean isReadyPrimary() {
        boolean flag;
        if (elapsedMsFallback != null) {
            long val = elapsedMsFallback.longValue();
            flag = System.currentTimeMillis() < val;
        } else {
            flag = false;
        }
        return !flag;
    }

    private void handleMineshaftAlt(CorpseEntry corpseEntry, String str) {
        corpseEntry.setLooted(true);
        NebulaChatLogger.logText("Mineshaft", "Looted " + this.resolveLabelForContext(corpseEntry) + " (" + str + ")");
    }

    private void updateStateNext() {
        Iterable iterable = entries;
        Collection list = new ArrayList();
        for (Object item : iterable) {
            CorpseEntry corpseEntry = (CorpseEntry) item;
            ArmorStand armorStand2 = corpseEntry.getArmorStand();
            if ((armorStand2 != null) && (armorStand2.isRemoved())) {
                list.add(item);
            }
        }
        iterable = (List) list;
        for (Object item2 : iterable) {
            CorpseEntry corpseEntry2 = (CorpseEntry) item2;
            corpseEntry2.setArmorStand(null);
        }
        Sequence sequence = MobHeadTextureUtil.getSequence();
        List list2 = SequencesKt.toList(SequencesKt.filter(SequencesKt.filter(sequence, MineshaftCorpseDetector.ConsumerCallbackFallback.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> MineshaftCorpseDetector.matchesArmorStand((ArmorStand) armorStand))));
        Iterable iterable2 = list2;
        Collection list3 = new ArrayList();
        for (Object item3 : iterable2) {
            ArmorStand armorStand3 = (ArmorStand) item3;
            if (!armorStand3.isInvisible()) {
                list3.add(item3);
            }
        }
        Iterable iterable3 = (List) list3;
        for (Object item4 : iterable3) {
            ArmorStand armorStand4 = (ArmorStand) item4;
            contextPrimary.recordObservation(armorStand4.getId(), MineshaftVectorUtil.toPointDto(armorStand4.position()), !armorStand4.getItemBySlot(EquipmentSlot.HEAD).isEmpty(), armorStand4.tickCount);
        }
        contextPrimary.pruneMissingEntities(((kotlin.jvm.functions.Function1) number -> MineshaftCorpseDetector.matchesCount(KotlinReflectBridge.unboxInt(number))));
        Iterable iterable4 = list2;
        Collection list4 = new ArrayList();
        for (Object item5 : iterable4) {
            ArmorStand armorStand5 = (ArmorStand) item5;
            Iterable iterable5 = entries;
            boolean matched;
            if (iterable5 instanceof Collection && ((Collection) iterable5).isEmpty()) {
                matched = true;
            } else {
                label167: {
                    for (Object item6 : iterable5) {
                        CorpseEntry corpseEntry3 = (CorpseEntry) item6;
                        if (corpseEntry3.getArmorStand() == armorStand5) {
                            matched = false;
                            break label167;
                        }
                    }
                    matched = true;
                }
            }
            if (matched) {
                list4.add(item5);
            }
        }
        Iterable iterable6 = (List) list4;
        for (Object item7 : iterable6) {
            ArmorStand armorStand6 = (ArmorStand) item7;
            Object frozenCorpseTier2 = FrozenCorpseTier.Companion.computeFrozenCorpseTierPrimary(SkyBlockItemUtils.resolveText(armorStand6.getItemBySlot(EquipmentSlot.HEAD)));
            if (frozenCorpseTier2 != null) {
                FrozenCorpseTier frozenCorpseTier3 = ((FrozenCorpseTier) frozenCorpseTier2);
                Iterable iterable7 = entries;
                Iterator it = iterable7.iterator();
                while (true) {
                    if (it.hasNext()) {
                        Object obj = it.next();
                        CorpseEntry corpseEntry4 = (CorpseEntry) obj;
                        if (corpseEntry4.getCorpseType() != frozenCorpseTier3 || !(corpseEntry4.getPosition().distanceTo(armorStand6.position()) < 1.0)) {
                            continue;
                        }
                        frozenCorpseTier2 = obj;
                    } else {
                        frozenCorpseTier2 = null;
                    }
                    Object corpseEntry5 = (frozenCorpseTier2);
                    if (corpseEntry5 != null) {
                        ((CorpseEntry) corpseEntry5).setArmorStand(armorStand6);
                    } else {
                        Collection collection = entries;
                        collection.add(new CorpseEntry(frozenCorpseTier3, armorStand6.position(), armorStand6));
                    }
                    break;
                }
            }
        }
        itemsSecondary = this.getItemsAlt();
    }

    public final ShaftFacts getShaftFactsAlt() {
        return shaftFacts;
    }

    private boolean isReadySecondary() {
        return !EnterMineshaftsFeature.INSTANCE.hasRequiredRole();
    }

    public final Long getElapsedMsSecondary() {
        return elapsedMsSecondary;
    }

    private void updateStateAlt() {
        int idx = tickCounterPrimary++;
        Iterable values = orderedMap.values();
        int index2 = 0;
        Collection list = new ArrayList();
        for (Object item : values) {
            MineshaftEntityMatcher mineshaftEntityMatcher = (MineshaftEntityMatcher) item;
            if (mineshaftEntityMatcher.isEnabled() && !mineshaftEntityMatcher.isSecondaryEnabled() && mineshaftEntityMatcher.getAmount() <= 4.0) {
                list.add(item);
            }
        }
        values = (List) list;
        index2 = 0;
        Iterator it = values.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item3 = it.next();
            if (!it.hasNext()) {
                obj = item3;
            } else {
                MineshaftEntityMatcher mineshaftEntityMatcher2 = (MineshaftEntityMatcher) item3;
                double amount = mineshaftEntityMatcher2.getAmount();
                do {
                    Object item4 = it.next();
                    MineshaftEntityMatcher mineshaftEntityMatcher3 = (MineshaftEntityMatcher) item4;
                    double amount2 = mineshaftEntityMatcher3.getAmount();
                    if (Double.compare(amount, amount2) > 0) {
                        item3 = item4;
                        amount = amount2;
                    }
                } while (it.hasNext());
                obj = item3;
            }
        }
        MineshaftEntityMatcher mineshaftEntityMatcher4 = (MineshaftEntityMatcher) obj;
        obj = mineshaftEntityMatcher4;
        if (mineshaftEntityMatcher4 == null) {
            Iterable values2 = orderedMap.values();
            Collection list2 = new ArrayList();
            for (Object item2 : values2) {
                MineshaftEntityMatcher mineshaftEntityMatcher5 = (MineshaftEntityMatcher) item2;
                if (INSTANCE.canHandleContext(mineshaftEntityMatcher5, 40L)) {
                    list2.add(item2);
                }
            }
            Iterable iterable = (List) list2;
            Iterator it2 = iterable.iterator();
            if (!it2.hasNext()) {
                obj = null;
            } else {
                Object item5 = it2.next();
                if (!it2.hasNext()) {
                    obj = item5;
                } else {
                    MineshaftEntityMatcher mineshaftEntityMatcher6 = (MineshaftEntityMatcher) item5;
                    long timestamp2 = mineshaftEntityMatcher6.getTimestamp();
                    do {
                        Object item6 = it2.next();
                        MineshaftEntityMatcher mineshaftEntityMatcher7 = (MineshaftEntityMatcher) item6;
                        long timestamp3 = mineshaftEntityMatcher7.getTimestamp();
                        if (timestamp2 < timestamp3) {
                            item5 = item6;
                            timestamp2 = timestamp3;
                        }
                    } while (it2.hasNext());
                    obj = item5;
                }
            }
            obj = (MineshaftEntityMatcher) obj;
            if ((MineshaftEntityMatcher) obj == null) {
                return;
            }
        }
        MineshaftEntityMatcher mineshaftEntityMatcher8 = (MineshaftEntityMatcher) obj;
        index2 = tickCounterSecondary++;
        elapsedMsPrimary = timestamp;
        index = mineshaftEntityMatcher8.getCount();
    }

    public static final Integer resolveIndexForFunction(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    private String resolveLabelForItemStack(ItemStack stack) {
        String str;
        if (stack.isEmpty()) {
            str = "";
        } else {
            CharSequence text = SkyBlockItemUtils.resolveText(stack);
            Object obj;
            if (text.length() == 0) {
                obj = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
            } else {
                obj = text;
            }
            str = (String) obj;
        }
        return str;
    }

    public static final boolean matchesPlayer(LocalPlayer player, LivingEntity livingEntity) {
        return !(livingEntity instanceof ArmorStand) && livingEntity != player && (!(livingEntity instanceof Player) || !MobHeadTextureUtil.matchesPlayerPrimary((Player) livingEntity)) && (double) livingEntity.distanceTo(player) <= 64.0;
    }

    private void updateStateActive() {
        Map map = lookupMap;
        Map map2 = new LinkedHashMap(MapsKt.mapCapacity(map.size()));
        Iterable entries2 = map.entrySet();
        Map map3 = map2;
        for (Object item : entries2) {
            Entry entry = (Entry) item;
            Object key = entry.getKey();
            Entry entry2 = (Entry) item;
            Object obj = key;
            Integer intVal = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, (String) entry2.getValue(), false, 2, null);
            map3.put(obj, intVal);
        }
        lookupMapSecondary = map3;
        List itemsSecondary2 = SkyBlockMenuHelper.INSTANCE.getItemsSecondary();
        Iterable iterable = itemsSecondary2;
        int idx = 0;
        Collection list = new ArrayList();
        for (Object item2 : iterable) {
            ItemStack stack = (ItemStack) item2;
            if (Objects.equals(SkyBlockItemUtils.resolveText(stack), "ASCENSION_ROPE")) {
                list.add(item2);
            }
        }
        Iterable iterable2 = (List) list;
        idx = 0;
        for (Object item3 : iterable2) {
            ItemStack stack2 = (ItemStack) item3;
            int count2 = stack2.getCount();
            idx += count2;
        }
        countExtra = idx;
        countAux = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "ASCENSION_ROPE", false, 2, null) - countExtra;
    }

    private void updateStateCached() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        String text = player.getName().getString();
        Vec3 vec = player.position();
        double value = 16.0;
        AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(SequencesKt.filter(sequence, MineshaftCorpseDetector.ConsumerCallbackPrimary.INSTANCE), new MineshaftCorpseDetector.ConsumerCallbackSecondary(vec, value)), ((kotlin.jvm.functions.Function1) armorStand -> MineshaftCorpseDetector.matchesLabel(text, (ArmorStand) armorStand)));
        Iterator it = sequence2.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item = it.next();
            if (!it.hasNext()) {
                obj = item;
            } else {
                ArmorStand armorStand2 = (ArmorStand) item;
                float distance2 = armorStand2.distanceTo(player);
                do {
                    Object item2 = it.next();
                    ArmorStand armorStand3 = (ArmorStand) item2;
                    float distance3 = armorStand3.distanceTo(player);
                    if (Float.compare(distance2, distance3) > 0) {
                        item = item2;
                        distance2 = distance3;
                    }
                } while (it.hasNext());
                obj = item;
            }
        }
        obj = (ArmorStand) obj;
        if ((ArmorStand) obj != null) {
            armorStand = (ArmorStand) obj;
        }
    }

    private boolean canHandleMineshaftMobType(MineshaftMobType mineshaftMobType, String str) {
        return mineshaftMobType != MineshaftMobType.UNKNOWN && (mineshaftMobType != MineshaftMobType.LITTLEFOOT || str != null);
    }

    public static final MineshaftCorpseDetector.CorpseLocationCatalog getContextSecondaryAlt() {
        Object obj = null;
        Object item;
        try {
            InputStream inputStream = ((Resource) MinecraftAccessor.getInstance().getResourceManager().getResource(NebulaRuntime.resolveNebula("mineshaft/corpse_spawns.json")).get()).open();
            Charset UTF_8 = Charsets.UTF_8;
            Reader inputStreamReader = new InputStreamReader(inputStream, UTF_8);
            short mask = 8192;
            Closeable closeable = inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, mask);
            Throwable ex = null;
            try {
                BufferedReader bufferedReader = (BufferedReader) closeable;
                obj = TextStreamsKt.readText(bufferedReader);
            } catch (Throwable throwable) {
                ex = throwable;
                throw throwable;
            } finally {
                CloseableKt.closeFinally(closeable, ex);
            }
            MineshaftCorpseDetector.CorpseLocationCatalog.Companion COMPANION = MineshaftCorpseDetector.CorpseLocationCatalog.COMPANION;
            Json json = NebulaRuntime.getJSON();
            json.getSerializersModule();
            item = KotlinResultUtils.of(COMPANION.parseCatalog((Map) json.decodeFromString(new LinkedHashMapSerializer(StringSerializer.INSTANCE, new LinkedHashMapSerializer(StringSerializer.INSTANCE, new ArrayListSerializer(StringSerializer.INSTANCE))), ((java.lang.String)(obj)))));
        } catch (Throwable throwable2) {
            item = KotlinResultUtils.of(ResultKt.createFailure(throwable2));
        }
        Object ex2 = KotlinResultUtils.exceptionOrNull(item);
        if (ex2 != null) {
            item = ex2;
            NebulaClient.INSTANCE.getLOGGER().error("Failed to load the mineshaft corpse spots", (Throwable) item);
        }
        if (KotlinResultUtils.exceptionOrNull(item) == null) {
            ex2 = item;
        } else {
            ex2 = ((new MineshaftCorpseDetector.CorpseLocationCatalog(MapsKt.emptyMap())));
        }
        return (MineshaftCorpseDetector.CorpseLocationCatalog)(ex2);
    }

    public final ArmorStand getArmorStand() {
        ArmorStand armorStand2;
        if (armorStand != null) {
            ArmorStand armorStand3 = armorStand;
            armorStand2 = !armorStand3.isRemoved() ? armorStand3 : null;
        } else {
            armorStand2 = null;
        }
        return armorStand2;
    }

    public final Long getElapsedMsExtra() {
        return elapsedMsExtra;
    }

    private void applyEntity(LivingEntity livingEntity, MineshaftMobType mineshaftMobType, String str) {
        MineshaftEntityMatcher mineshaftEntityMatcher = new MineshaftEntityMatcher(livingEntity.getId(), mineshaftMobType, MineshaftVectorUtil.toPointDto(livingEntity.position()));
        mineshaftEntityMatcher.setAuxEnabled(this.canHandleMineshaftMobType(mineshaftMobType, str));
        orderedMap.put(livingEntity.getId(), mineshaftEntityMatcher);
    }

    public final LivingEntity resolveEntityForCount(int idx) {
        ClientLevel level = MinecraftAccessor.getLevel();
        Entity entity = level != null ? level.getEntity(idx) : null;
        LivingEntity livingEntity = entity instanceof LivingEntity ? (LivingEntity) entity : null;
        LivingEntity livingEntity2;
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity3 = livingEntity;
            livingEntity2 = !livingEntity3.isRemoved() ? livingEntity3 : null;
        } else {
            livingEntity2 = null;
        }
        return livingEntity2;
    }

    public static final class ConsumerCallback implements Function1 {

        public static final MineshaftCorpseDetector.ConsumerCallback INSTANCE = new MineshaftCorpseDetector.ConsumerCallback();

        public final Boolean resolveFlagForPayload(Object obj) {
            return obj instanceof LivingEntity;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlagForPayload(obj);
        }
    }


    public static final class ConsumerCallbackPrimary implements Function1 {

        public static final MineshaftCorpseDetector.ConsumerCallbackPrimary INSTANCE = new MineshaftCorpseDetector.ConsumerCallbackPrimary();

        public final Boolean resolveFlagForPayload(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlagForPayload(obj);
        }
    }

    public static final class ConsumerCallbackSecondary implements Function1 {

        public final Vec3 vec;

        public final double distance;

        public ConsumerCallbackSecondary(Vec3 vec2, double distance2) {
            this.vec = vec2;
            this.distance = distance2;
        }

        public final Boolean resolveFlagForEntity(Entity entity) {
            return entity.position().distanceTo(this.vec) < this.distance;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlagForEntity((Entity) obj);
        }
    }

    public static final class ConsumerCallbackFallback implements Function1 {

        public static final MineshaftCorpseDetector.ConsumerCallbackFallback INSTANCE = new MineshaftCorpseDetector.ConsumerCallbackFallback();

        public final Boolean resolveFlagForPayload(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlagForPayload(obj);
        }
    }

   public final static class CorpseEntityTracker {
      public final HashMap pendingByEntityId = new HashMap();
      public final HashSet confirmedPositionsMutable = new HashSet();
      public final Set confirmedPositions = this.confirmedPositionsMutable;

      public final void pruneMissingEntities(Function1 callback) {
         Iterable keys = this.pendingByEntityId.keySet();
         Collection list = new ArrayList();
         int idx = 0;

         for (Object item : keys) {
            Integer intVal = (Integer)item;
            if (!(Boolean)callback.invoke(intVal)) {
               list.add(item);
            }
         }

         keys = (List)list;

         for (Object item2 : keys) {
            idx = ((Number)item2).intValue();
            this.confirmEntityRemoved(idx);
         }
      }

      public final Set getConfirmedPositions() {
         return this.confirmedPositions;
      }

      public final void recordObservation(int idx, ShaftPoint shaftPoint, boolean flag, int offset) {
         if (flag) {
            this.pendingByEntityId.remove(idx);
         } else if (offset < 40) {
            this.pendingByEntityId.put(idx, shaftPoint);
         } else {
            this.pendingByEntityId.remove(idx);
            this.confirmedPositionsMutable.add(shaftPoint);
         }
      }

      public final void confirmEntityRemoved(int idx) {
         ShaftPoint shaftPoint = (ShaftPoint)this.pendingByEntityId.remove(idx);
         if (shaftPoint != null) {
            ShaftPoint shaftPoint2 = shaftPoint;
            this.confirmedPositionsMutable.add(shaftPoint2);
         }
      }

      public final void clear() {
         this.pendingByEntityId.clear();
         this.confirmedPositionsMutable.clear();
      }

   }

   public final static class CorpseLocationCatalog {
      public static final MineshaftCorpseDetector.CorpseLocationCatalog.Companion COMPANION = new MineshaftCorpseDetector.CorpseLocationCatalog.Companion(null);
      public final Map locationsByShaft;

      public final List getLocationsForShaft(MineshaftCode mineshaftCode) {
         Pair pair;
         switch (mineshaftCode.getVariantChar()) {
            case '1':
               pair = TuplesKt.to(mineshaftCode.getTypeCode(), "ONE");
               break;
            case '2':
               pair = TuplesKt.to(mineshaftCode.getTypeCode(), "TWO");
               break;
            case 'C':
               pair = TuplesKt.to("PERI", "CRYSTAL");
               break;
            case 'L':
               pair = TuplesKt.to("LITT", "ONE");
               break;
            default:
               return CollectionsKt.emptyList();
         }

         Pair pair2 = pair;
         String str = (String)pair2.component1();
         String text = (String)pair2.component2();
         Map map = (Map)this.locationsByShaft.get(str);
         List list = map != null ? (List)map.get(text) : null;
         if (list == null) {
            list = CollectionsKt.emptyList();
         }

         return list;
      }

      public CorpseLocationCatalog(Map locationsByShaft2) {
         this.locationsByShaft = locationsByShaft2;
      }

      public static final class Companion {
         public Companion() {
         }

         public final MineshaftCorpseDetector.CorpseLocationCatalog parseCatalog(Map map) {
            Map map2 = new LinkedHashMap(MapsKt.mapCapacity(map.size()));
            Iterable entries2 = map.entrySet();
            Map map3 = map2;

            for (Object item : entries2) {
               Entry entry = (Entry)item;
               Object key = entry.getKey();
               Entry entry2 = (Entry)item;
               Object obj = key;
               Map value = (Map)entry2.getValue();
               Map map4 = new LinkedHashMap(MapsKt.mapCapacity(value.size()));
               Iterable entries3 = value.entrySet();
               Map map5 = map4;

               for (Object item2 : entries3) {
                  Entry entry3 = (Entry)item2;
                  key = entry3.getKey();
                  Entry entry4 = (Entry)item2;
                  Object item5 = key;
                  List value2 = (List)entry4.getValue();
                  Iterable iterable = value2;
                  Collection list = new ArrayList();

                  for (Object item3 : iterable) {
                     String str = (String)item3;
                     CharSequence text = str;
                     String[] strs = new String[]{","};
                     Iterable iterable2 = KotlinStdlib.splitStrings(text, strs, false, 0, 6);
                     Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

                     for (Object item4 : iterable2) {
                        String text2 = (String)item4;
                        list2.add(StringsKt.toIntOrNull(StringsKt.trim(text2).toString()));
                     }

                     List list3 = (List)list2;
                     Integer orNull = (Integer)CollectionsKt.getOrNull(list3, 0);
                     Integer orNull2 = (Integer)CollectionsKt.getOrNull(list3, 1);
                     Integer orNull3 = (Integer)CollectionsKt.getOrNull(list3, 2);
                     ShaftPoint shaftPoint = list3.size() == 3 && orNull != null && orNull2 != null && orNull3 != null
                        ? new ShaftPoint((double)orNull.intValue() + 0.5, (double)orNull2.intValue(), (double)orNull3.intValue() + 0.5)
                        : null;
                     if (shaftPoint != null) {
                        ShaftPoint shaftPoint2 = shaftPoint;
                        list.add(shaftPoint2);
                     }
                  }

                  List list4 = (List)list;
                  map5.put(item5, list4);
               }

               map3.put(obj, map5);
            }

            return new MineshaftCorpseDetector.CorpseLocationCatalog(map3);
         }

         public final boolean containsNearby(Collection collection, ShaftPoint shaftPoint) {
            Iterable iterable = collection;
            boolean flag;
            if (((Collection)iterable).isEmpty()) {
               flag = false;
            } else {
               for (Object item : iterable) {
                  ShaftPoint shaftPoint2 = (ShaftPoint)item;
                  if (shaftPoint2.distanceTo(shaftPoint) <= 1.5) {
                     return true;
                  }
               }

               flag = false;
            }

            return flag;
         }

         public final List filterUnvisitedLocations(List list, Collection collection, Collection collection2) {
            Iterable iterable = list;
            Collection list2 = new ArrayList();

            for (Object item : iterable) {
               ShaftPoint shaftPoint = (ShaftPoint)item;
               if (!MineshaftCorpseDetector.CorpseLocationCatalog.COMPANION.containsNearby(collection, shaftPoint) && !MineshaftCorpseDetector.CorpseLocationCatalog.COMPANION.containsNearby(collection2, shaftPoint)) {
                  list2.add(item);
               }
            }

            return (List)list2;
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }

   public final static class CorpseEquipmentClassifier {
      public static final MineshaftCorpseDetector.CorpseEquipmentClassifier INSTANCE = new MineshaftCorpseDetector.CorpseEquipmentClassifier();
      public static final Set itemSet;

      public final MineshaftMobType resolveWolf(String str, String str2, String str3, String str4) {
         if (Objects.equals(str, "wolf")) {
            return MineshaftMobType.MUTT;
         } else if (Objects.equals(str, "player") && StringsKt.equals(str3, "GLACITE_HELMET", true)) {
            String text = str2.toLowerCase(Locale.ROOT);
            return Objects.equals(text, "bow")
               ? MineshaftMobType.BOWMAN
               : (Objects.equals(text, "diamond_pickaxe") ? MineshaftMobType.CAVER : (itemSet.contains(text) ? MineshaftMobType.MAGE : MineshaftMobType.UNKNOWN));
         } else if (Objects.equals(str, "player") && str2.length() == 0 && str3.length() == 0) {
            return str4 != null && this.computeMineshaftMobType(str4) != MineshaftMobType.LITTLEFOOT ? null : MineshaftMobType.LITTLEFOOT;
         } else {
            MineshaftMobType mineshaftMobType;
            if (str4 != null) {
               mineshaftMobType = this.computeMineshaftMobType(str4);
            } else {
               mineshaftMobType = null;
            }

            return mineshaftMobType;
         }
      }

      public final MineshaftMobType computeMineshaftMobType(String str) {
         Iterable entries2 = MineshaftMobType.getEntries();
         Iterator it = entries2.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {

            Object item = it.next();
            MineshaftMobType mineshaftMobType = (MineshaftMobType)item;
            if (mineshaftMobType != MineshaftMobType.UNKNOWN && StringsKt.equals(mineshaftMobType.getLabel(), StringsKt.trim(str).toString(), true)) {
               obj = item;
               break;
            }
         }

         return (MineshaftMobType)obj;
      }

      static {
         String[] strs = new String[]{"stick", "fire_charge"};
         itemSet = SetsKt.setOf(strs);
      }
   }
}
