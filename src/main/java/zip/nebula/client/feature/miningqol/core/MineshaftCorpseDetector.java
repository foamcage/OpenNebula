package zip.nebula.client.feature.miningqol.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftEntityMatcher;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobFact;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCode;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCrystalType;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftGeometryHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftHostBridgeFeature;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftCorpseKeySelector;
import zip.nebula.client.feature.mining.mineshaft.corpse.SeenCorpse;
import zip.nebula.client.feature.mining.mineshaft.corpse.TabCorpse;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class MineshaftCorpseDetector {

    public static final MineshaftCorpseDetector INSTANCE = new MineshaftCorpseDetector();

    public static final Map<?, ?> lookupMap = MineshaftCorpseKeySelector.INSTANCE.getLookupMap();
    public static final Lazy<CorpseLocationCatalog> lazyValue = LazyKt.lazy(CorpseLocationCatalog::loadFromResources);

    public static MineshaftCode context;
    public static final ArrayList<CorpseEntry> entries = new ArrayList<>();
    public static final List<CorpseEntry> items = entries;
    public static List<TabCorpse> itemsPrimary = CollectionsKt.emptyList();
    public static Map<?, ?> lookupMapPrimary = MapsKt.emptyMap();
    public static int count;
    public static ShaftFacts shaftFacts = new ShaftFacts(
        false,
        0L,
        null,
        0L,
        0,
        0,
        0,
        0.0,
        0.0,
        false,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        0,
        0,
        null,
        0,
        0,
        null,
        null,
        false,
        0,
        false,
        null,
        0L,
        null,
        1073741823,
        null
    );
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
    public static Map<?, ?> lookupMapSecondary = MapsKt.emptyMap();
    public static Map<?, ?> lookupMapFallback = MapsKt.emptyMap();
    public static final HashMap<FrozenCorpseTier, Integer> cacheMap = new HashMap<>();
    public static FrozenCorpseTier frozenCorpseTier;
    public static int countExtra;
    public static int countAux;
    public static final CorpseLocationCatalog.CorpseEntityTracker contextPrimary = new CorpseLocationCatalog.CorpseEntityTracker();
    public static final HashSet<ShaftPoint> seenSet = new HashSet<>();
    public static List<ShaftPoint> itemsSecondary = CollectionsKt.emptyList();
    public static final LinkedHashMap<Integer, MineshaftEntityMatcher> orderedMap = new LinkedHashMap<>();
    public static int tickCounterPrimary;
    public static int tickCounterSecondary;
    public static Long elapsedMsPrimary;
    public static Integer index;
    public static ShaftPoint contextSecondary = new ShaftPoint(0.0, 0.0, 0.0);
    public static Long elapsedMsSecondary;
    public static Long elapsedMsFallback;
    public static Long elapsedMsExtra;

    public final MineshaftEntityMatcher resolveContextForCount(int entityId) {
        return orderedMap.get(entityId);
    }

    public final List<CorpseEntry> getItems() {
        return items;
    }

    public final boolean isEnabled() {
        return enabled;
    }

    public final void updateStateFallback() {
        if (MinecraftAccessor.getPlayer() != null) {
            MineshaftCorpseScanner.refreshInventoryKeyAndRopeCounts();
        }
    }

    public final boolean isReady() {
        return SkyBlockProfileTracker.INSTANCE.isAltActive()
            && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GLACITE_MINESHAFT;
    }

    public final boolean isReadyPrimary() {
        return elapsedMsFallback == null || System.currentTimeMillis() >= elapsedMsFallback;
    }

    public final ShaftFacts getShaftFactsAlt() {
        return shaftFacts;
    }

    public final long getTimestamp() {
        return timestamp;
    }

    public final Long getElapsedMs() {
        return elapsedMs;
    }

    public final ShaftPoint getContextSecondary() {
        return contextSecondary;
    }

    public final Long getElapsedMsSecondary() {
        return elapsedMsSecondary;
    }

    public final Long getElapsedMsExtra() {
        return elapsedMsExtra;
    }

    public final ArmorStand getArmorStand() {
        if (armorStand != null && !armorStand.isRemoved()) {
            return armorStand;
        }
        return null;
    }

    public final LivingEntity resolveEntityForCount(int entityId) {
        ClientLevel level = MinecraftAccessor.getLevel();
        Entity entity = level != null ? level.getEntity(entityId) : null;
        if (entity instanceof LivingEntity living && !living.isRemoved()) {
            return living;
        }
        return null;
    }

    public final void handleMineshaft(ShaftPoint spot, String reason) {
        if (seenSet.add(spot)) {
            NebulaChatLogger.logText("Mineshaft", "Ruled out the corpse spot at " + spot + ", " + reason);
            itemsSecondary = computeRemainingCandidateSpots();
        }
    }

    boolean isFeatureUnlocked() {
        return !EnterMineshaftsFeature.INSTANCE.hasRequiredRole();
    }

    @Subscribe
    public final void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
        if (isReady() && isFeatureUnlocked() && tabListUpdateEvent.isState()) {
            MineshaftCorpseScanner.refreshTabListSnapshot();
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        if (worldChangeEvent.getWorld() != null) {
            elapsedMsFallback = System.currentTimeMillis() + 4500L;
        }
        elapsedMs = null;
        armorStand = null;
        if (enabledPrimary) {
            resetShaftSessionState();
        }
    }

    private void resetShaftSessionState() {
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

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        timestamp++;
        boolean skyBlockReady = SkyBlockProfileTracker.INSTANCE.isSecondaryActive();
        boolean activeMonitoring = isFeatureUnlocked()
            && (isReady() || shaftFacts.isInShaft() || MineshaftHostBridgeFeature.INSTANCE.isEntry());
        if (activeMonitoring && skyBlockReady && timestamp % 10L == 0L) {
            MineshaftCorpseScanner.refreshInventoryKeyAndRopeCounts();
        }
        if (isFeatureUnlocked() && armorStand == null && elapsedMs != null && timestamp - elapsedMs <= 100L) {
            MineshaftCorpseScanner.scanEntranceArmorStand();
        }
        if (isReady()) {
            tickInsideMineshaft(activeMonitoring);
        }
        if (activeMonitoring && (skyBlockReady || shaftFacts.isInShaft())) {
            shaftFacts = buildShaftFacts();
        }
    }

    private void tickInsideMineshaft(boolean activeMonitoring) {
        if (!enabledPrimary) {
            initializeShaftEntry();
        }
        if (activeMonitoring && context == null) {
            MineshaftCorpseScanner.updateMineshaftCodeFromScoreboard();
        }
        if (activeMonitoring) {
            MineshaftCorpseScanner.updateMaxColdFromScoreboard();
        }
        if (timestamp % 10L == 0L) {
            MineshaftCorpseScanner.scanCorpseArmorStands(this);
        }
        if (activeMonitoring && timestamp % 10L == 0L) {
            lookupMapFallback = MineshaftCorpseScanner.resolveStorageKeyCounts();
            CorpseEquipmentClassifier.scanNearbyMobs(orderedMap);
        }
        if (activeMonitoring) {
            CorpseEquipmentClassifier.refreshTrackedMobStates(this, orderedMap);
        }
    }

    private void initializeShaftEntry() {
        enabledPrimary = true;
        timestampSecondary = timestamp;
        enabledSecondary = false;
        countFallback = 0;
        enabled = false;
        countSecondary = 0;
        currentCorpseShareState = CorpseShareState.NONE;
        timestampFallback = 0L;
    }

    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        if (!isReady() || !isFeatureUnlocked()) {
            return;
        }
        Packet<?> packet = pre.getPacket();
        if (packet instanceof ClientboundBundlePacket bundlePacket) {
            for (Packet<?> subPacket : bundlePacket.subPackets()) {
                handleClientboundPacket(subPacket);
            }
        } else {
            handleClientboundPacket(packet);
        }
    }

    private void handleClientboundPacket(Packet<?> packet) {
        if (packet instanceof ClientboundAddEntityPacket addPacket) {
            if (Objects.equals(addPacket.getType(), EntityTypes.ARROW)
                || Objects.equals(addPacket.getType(), EntityTypes.WITHER_SKULL)) {
                recordProjectileSpawn(addPacket);
            }
            return;
        }
        if (packet instanceof ClientboundHurtAnimationPacket hurtPacket) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null && hurtPacket.id() == player.getId()) {
                CorpseEquipmentClassifier.recordPlayerHurtAttacker(orderedMap, timestamp);
            }
            return;
        }
        if (packet instanceof ClientboundSetEntityMotionPacket motionPacket) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null
                && motionPacket.id() == player.getId()
                && MineshaftGeometryHelper.INSTANCE.isDistance(motionPacket.movement().x, motionPacket.movement().z)) {
                contextSecondary = new ShaftPoint(motionPacket.movement().x, motionPacket.movement().y, motionPacket.movement().z);
                elapsedMsSecondary = timestamp;
            }
        }
    }

    private void recordProjectileSpawn(ClientboundAddEntityPacket packet) {
        if (packet.getData() == MinecraftAccessor.getPlayer().getId()) {
            return;
        }
        MineshaftEntityMatcher shooter = orderedMap.get(packet.getData());
        if (shooter != null) {
            shooter.setTimestamp(timestamp);
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String trimmed = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        MineshaftCorpseScanner.handleChatMessage(this, trimmed);
    }

    @Subscribe
    public final void onSend(PacketEvent.Send send) {
        if (send.getPacket() instanceof ServerboundInteractPacket interactPacket && isReady()) {
            countPrimary = interactPacket.entityId();
            timestampPrimary = timestamp;
        }
    }

    CorpseEntry findRecentInteractedCorpse() {
        if (timestamp - timestampPrimary > 20L) {
            return null;
        }
        for (CorpseEntry entry : entries) {
            ArmorStand stand = entry.getArmorStand();
            if (stand != null && stand.getId() == countPrimary) {
                return entry;
            }
        }
        return null;
    }

    List<ShaftPoint> computeRemainingCandidateSpots() {
        if (context == null) {
            return CollectionsKt.emptyList();
        }
        List<ShaftPoint> allSpots = lazyValue.getValue().getLocationsForShaft(context);
        List<ShaftPoint> seenCells = new ArrayList<>(entries.size());
        for (CorpseEntry entry : entries) {
            seenCells.add(entry.getGridCell());
        }
        return CorpseLocationCatalog.filterUnvisitedLocations(
            allSpots,
            seenCells,
            SetsKt.plus(contextPrimary.getConfirmedPositions(), seenSet)
        );
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private ShaftFacts buildShaftFacts() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        boolean inShaft = isReady();
        MineshaftCode code = context;
        long ticksInShaft = inShaft ? timestamp - timestampSecondary : 0L;
        double moveSpeed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
        double healthRatio = (double) player.getHealth() / (double) player.getMaxHealth();
        List<SeenCorpse> seenCorpses = new ArrayList<>(entries.size());
        for (CorpseEntry entry : entries) {
            seenCorpses.add(new SeenCorpse(entry.getCorpseType(), entry.getGridCell(), entry.isLooted()));
        }
        List<ShaftPoint> remainingSpots = inShaft ? itemsSecondary : CollectionsKt.emptyList();
        Boolean crystalSpawned = resolveCrystalSpawnedState(code);
        List<MineshaftMobFact> mobFacts = new ArrayList<>(orderedMap.size());
        for (MineshaftEntityMatcher matcher : orderedMap.values()) {
            mobFacts.add(matcher.getCountAlt());
        }
        return new ShaftFacts(
            inShaft,
            timestamp,
            code,
            ticksInShaft,
            countSecondary,
            count,
            tickCounter,
            moveSpeed,
            healthRatio,
            enabledFallback,
            (List) itemsPrimary,
            seenCorpses,
            remainingSpots,
            crystalSpawned,
            (Map) lookupMapSecondary,
            (Map) lookupMapFallback,
            new HashMap<>(cacheMap),
            countExtra,
            countAux,
            mobFacts,
            tickCounterPrimary,
            tickCounterSecondary,
            elapsedMsPrimary,
            index,
            enabledSecondary,
            countFallback,
            enabled,
            currentCorpseShareState,
            timestampFallback,
            MineshaftVectorUtil.toPointDto(player.position())
        );
    }

    private Boolean resolveCrystalSpawnedState(MineshaftCode code) {
        if (code == null || !code.isCrystalVariant()) {
            return null;
        }
        MineshaftCrystalType crystalType = code.getShaftType();
        String label = crystalType != null ? crystalType.getLabelPrimary() : null;
        return (Boolean) lookupMapPrimary.get(label);
    }
}
