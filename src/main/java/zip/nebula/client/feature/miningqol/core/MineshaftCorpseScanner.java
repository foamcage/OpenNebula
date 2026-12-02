package zip.nebula.client.feature.miningqol.core;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.SkyBlockEvents.MineshaftEnteredEvent;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCode;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
import zip.nebula.client.feature.mining.mineshaft.corpse.CorpseKeyStorageScanner;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftCorpseKeySelector;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftStorageKeyPlan;
import zip.nebula.client.feature.mining.mineshaft.corpse.TabCorpse;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

final class MineshaftCorpseScanner {

    private static final double ENTRANCE_SCAN_RADIUS = 16.0;
    private static final double NEARBY_LOOT_CORPSE_RADIUS = 6.0;

    private MineshaftCorpseScanner() {
    }

    static void refreshTabListSnapshot() {
        List<String> trimmedLines = new ArrayList<>();
        for (Object rawLine : TabListManager.INSTANCE.getStrippedLines()) {
            trimmedLines.add(StringsKt.trim((String) rawLine).toString());
        }
        if (!MineshaftCorpseDetector.enabledFallback && trimmedLines.contains("Frozen Corpses:")) {
            MineshaftCorpseDetector.enabledFallback = true;
        }
        List<TabCorpse> parsedCorpses = new ArrayList<>();
        List<Pair<?, ?>> crystalStates = new ArrayList<>();
        Integer coldResistance = null;
        for (String line : trimmedLines) {
            TabCorpse corpse = MineshaftStateTracker.INSTANCE.parseTextActive(line);
            if (corpse != null) {
                parsedCorpses.add(corpse);
            }
            Pair<?, ?> crystalPair = MineshaftStateTracker.INSTANCE.parseTextFallback(line);
            if (crystalPair != null) {
                crystalStates.add(crystalPair);
            }
            if (coldResistance == null) {
                coldResistance = MineshaftStateTracker.INSTANCE.resolveIndexForLabel(line, "Cold Resistance: ");
            }
        }
        MineshaftCorpseDetector.itemsPrimary = parsedCorpses;
        MineshaftCorpseDetector.lookupMapPrimary = MapsKt.toMap(crystalStates);
        if (coldResistance != null) {
            MineshaftCorpseDetector.count = coldResistance;
        }
    }

    static void updateMineshaftCodeFromScoreboard() {
        String rawLine = (String) CollectionsKt.firstOrNull(TabListStateTracker.INSTANCE.getSecondaryItems());
        if (rawLine == null) {
            return;
        }
        String stripped = NebulaRuntime.parseTextPrimary(rawLine);
        if (stripped == null) {
            return;
        }
        MineshaftCode parsedCode = MineshaftStateTracker.INSTANCE.parseTextAux(stripped);
        if (parsedCode != null) {
            MineshaftCorpseDetector.context = parsedCode;
        }
    }

    static void updateMaxColdFromScoreboard() {
        for (Object rawLine : TabListStateTracker.INSTANCE.getSecondaryItems()) {
            Integer parsedCold = MineshaftStateTracker.INSTANCE.parseTextAlt(NebulaRuntime.parseTextPrimary((String) rawLine));
            if (parsedCold != null) {
                if (parsedCold > MineshaftCorpseDetector.countSecondary) {
                    MineshaftCorpseDetector.countSecondary = parsedCold;
                }
                return;
            }
        }
    }

    static Map<?, ?> resolveStorageKeyCounts() {
        if (!EnterMineshaftsFeature.INSTANCE.getLootKeyCorpses()) {
            return MapsKt.emptyMap();
        }
        MineshaftStorageKeyPlan plan = CorpseKeyStorageScanner.INSTANCE.getState();
        if (plan != null && plan.isEnabled() && plan.getEntries() != null) {
            return plan.getEntries();
        }
        return MapsKt.emptyMap();
    }

    static void refreshInventoryKeyAndRopeCounts() {
        Map<Object, Integer> keyCounts = new LinkedHashMap<>(MapsKt.mapCapacity(MineshaftCorpseDetector.lookupMap.size()));
        for (Object rawEntry : MineshaftCorpseDetector.lookupMap.entrySet()) {
            Map.Entry<?, ?> entry = (Map.Entry<?, ?>) rawEntry;
            int count = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, (String) entry.getValue(), false, 2, null);
            keyCounts.put(entry.getKey(), count);
        }
        MineshaftCorpseDetector.lookupMapSecondary = keyCounts;
        int hotbarRopeCount = 0;
        for (Object rawStack : SkyBlockMenuHelper.INSTANCE.getItemsSecondary()) {
            ItemStack stack = (ItemStack) rawStack;
            if (Objects.equals(SkyBlockItemUtils.resolveText(stack), "ASCENSION_ROPE")) {
                hotbarRopeCount += stack.getCount();
            }
        }
        MineshaftCorpseDetector.countExtra = hotbarRopeCount;
        int totalRopeCount = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "ASCENSION_ROPE", false, 2, null);
        MineshaftCorpseDetector.countAux = totalRopeCount - hotbarRopeCount;
    }

    static void scanEntranceArmorStand() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        String playerName = player.getName().getString();
        Vec3 pos = player.position();
        double boxRadius = ENTRANCE_SCAN_RADIUS + 1.0;
        AABB bounds = new AABB(
            pos.x - boxRadius,
            pos.y - boxRadius,
            pos.z - boxRadius,
            pos.x + boxRadius,
            pos.y + boxRadius,
            pos.z + boxRadius
        );
        Sequence<?> stands = SequencesKt.filter(
            MobHeadTextureUtil.resolveSequenceForBounds(bounds),
            obj -> obj instanceof ArmorStand stand
                && stand.position().distanceTo(pos) < ENTRANCE_SCAN_RADIUS
                && isMatchingEntranceStand(playerName, stand)
        );
        ArmorStand closest = null;
        float bestDistance = Float.MAX_VALUE;
        Iterator<?> it = stands.iterator();
        while (it.hasNext()) {
            ArmorStand stand = (ArmorStand) it.next();
            float dist = stand.distanceTo(player);
            if (dist < bestDistance) {
                bestDistance = dist;
                closest = stand;
            }
        }
        if (closest != null) {
            MineshaftCorpseDetector.armorStand = closest;
        }
    }

    private static boolean isMatchingEntranceStand(String playerName, ArmorStand stand) {
        if (!stand.isInvisible() || !stand.hasCustomName() || stand.getCustomName() == null) {
            return false;
        }
        String strippedName = NebulaRuntime.parseTextSecondary(stand.getCustomName().getString());
        return MineshaftStateTracker.INSTANCE.canHandleLabel(strippedName, playerName);
    }

    static void scanCorpseArmorStands(MineshaftCorpseDetector detector) {
        for (CorpseEntry entry : MineshaftCorpseDetector.entries) {
            ArmorStand trackedStand = entry.getArmorStand();
            if (trackedStand != null && trackedStand.isRemoved()) {
                entry.setArmorStand(null);
            }
        }
        List<ArmorStand> unnamedStands = collectUnnamedArmorStands();
        for (ArmorStand stand : unnamedStands) {
            if (!stand.isInvisible()) {
                MineshaftCorpseDetector.contextPrimary.recordObservation(
                    stand.getId(),
                    MineshaftVectorUtil.toPointDto(stand.position()),
                    !stand.getItemBySlot(EquipmentSlot.HEAD).isEmpty(),
                    stand.tickCount
                );
            }
        }
        MineshaftCorpseDetector.contextPrimary.pruneMissingEntities(MineshaftCorpseScanner::isEntityLoaded);
        for (ArmorStand stand : unnamedStands) {
            if (!isAlreadyAssignedToCorpse(stand)) {
                registerOrRebindCorpseStand(stand);
            }
        }
        MineshaftCorpseDetector.itemsSecondary = detector.computeRemainingCandidateSpots();
    }

    private static List<ArmorStand> collectUnnamedArmorStands() {
        Sequence<?> filtered = SequencesKt.filter(
            MobHeadTextureUtil.getSequence(),
            obj -> obj instanceof ArmorStand stand && !stand.hasCustomName()
        );
        List<ArmorStand> result = new ArrayList<>();
        Iterator<?> it = filtered.iterator();
        while (it.hasNext()) {
            result.add((ArmorStand) it.next());
        }
        return result;
    }

    private static boolean isEntityLoaded(int entityId) {
        Entity entity = MinecraftAccessor.getLevel().getEntity(entityId);
        return entity != null && !entity.isRemoved();
    }

    private static boolean isAlreadyAssignedToCorpse(ArmorStand stand) {
        for (CorpseEntry entry : MineshaftCorpseDetector.entries) {
            if (entry.getArmorStand() == stand) {
                return true;
            }
        }
        return false;
    }

    private static void registerOrRebindCorpseStand(ArmorStand stand) {
        String helmetId = SkyBlockItemUtils.resolveText(stand.getItemBySlot(EquipmentSlot.HEAD));
        FrozenCorpseTier tier = FrozenCorpseTier.Companion.computeFrozenCorpseTierPrimary(helmetId);
        if (tier == null) {
            return;
        }
        for (CorpseEntry existing : MineshaftCorpseDetector.entries) {
            if (existing.getCorpseType() == tier && existing.getPosition().distanceTo(stand.position()) < 1.0) {
                existing.setArmorStand(stand);
                return;
            }
        }
        MineshaftCorpseDetector.entries.add(new CorpseEntry(tier, stand.position(), stand));
    }

    static void handleChatMessage(MineshaftCorpseDetector detector, String trimmedMessage) {
        if (MineshaftStateTracker.INSTANCE.canHandleLabelAlt(trimmedMessage)) {
            MineshaftCorpseDetector.elapsedMs = MineshaftCorpseDetector.timestamp;
            MineshaftCorpseDetector.armorStand = null;
            new MineshaftEnteredEvent.Entry().postEvent();
            return;
        }
        CorpseShareState shareState = MineshaftStateTracker.INSTANCE.computeCorpseShareState(trimmedMessage);
        if (shareState != null) {
            MineshaftCorpseDetector.currentCorpseShareState = shareState;
            MineshaftCorpseDetector.timestampFallback = MineshaftCorpseDetector.timestamp;
        }
        if (Objects.equals(trimmedMessage, "You may only use this command after 4s on the server!")) {
            long prevReadyMs = MineshaftCorpseDetector.elapsedMsFallback != null ? MineshaftCorpseDetector.elapsedMsFallback : 0L;
            MineshaftCorpseDetector.elapsedMsFallback = Math.max(prevReadyMs, System.currentTimeMillis() + 1000L);
            NebulaChatLogger.logText("Mineshaft", "The server refused a command, it takes them 4 s after joining");
        }
        if (detector.isReady()) {
            handleActiveShaftChatMessage(detector, trimmedMessage);
        }
    }

    private static void handleActiveShaftChatMessage(MineshaftCorpseDetector detector, String message) {
        Integer coldWarning = MineshaftStateTracker.INSTANCE.parseTextSecondary(message);
        if (coldWarning != null) {
            MineshaftCorpseDetector.enabledSecondary = true;
            MineshaftCorpseDetector.countFallback = coldWarning;
        } else if (MineshaftStateTracker.INSTANCE.canHandleLabelNext(message)) {
            MineshaftCorpseDetector.tickCounter++;
        } else if (MineshaftStateTracker.INSTANCE.canHandleLabelExtra(message)) {
            MineshaftCorpseDetector.enabled = true;
        } else if (detector.isFeatureUnlocked() && MineshaftStateTracker.INSTANCE.canHandleLabelFallback(message)) {
            CorpseEquipmentClassifier.markNearestLittlefootTriggered(MineshaftCorpseDetector.orderedMap);
        } else if (MineshaftStateTracker.INSTANCE.canHandleLabelPrimary(message)) {
            MineshaftCorpseDetector.elapsedMsExtra = MineshaftCorpseDetector.timestamp;
        } else if (MineshaftStateTracker.INSTANCE.canHandleLabel(message)) {
            CorpseEntry interacted = detector.findRecentInteractedCorpse();
            if (interacted != null) {
                markCorpseLooted(interacted, "already looted");
            }
        } else if (MineshaftStateTracker.INSTANCE.canHandleLabelActive(message)) {
            handleMissingKeyMessage(detector, message);
        } else if (MineshaftStateTracker.INSTANCE.saveData(message)) {
            recordConsumedCorpseKey(detector);
        } else {
            FrozenCorpseTier lootedTier = MineshaftStateTracker.INSTANCE.parseText(message);
            if (lootedTier != null) {
                handleLootedCorpseTier(detector, lootedTier);
            }
        }
    }

    private static void handleMissingKeyMessage(MineshaftCorpseDetector detector, String message) {
        CorpseEntry interacted = detector.findRecentInteractedCorpse();
        if (interacted != null) {
            interacted.setKeyRefused(true);
        }
        String inventorySuffix = formatInventoryKeySuffix(interacted);
        String corpseLabel = interacted != null ? formatCorpseLocation(interacted) : "a corpse";
        NebulaChatLogger.logText("Mineshaft", "Missing key for " + corpseLabel + ": " + message + inventorySuffix);
    }

    private static String formatInventoryKeySuffix(CorpseEntry interacted) {
        if (interacted == null || interacted.getCorpseType() == null) {
            return "";
        }
        FrozenCorpseTier tier = interacted.getCorpseType();
        if (!MineshaftCorpseDetector.lookupMap.containsKey(tier)) {
            return "";
        }
        Object keyDisplayName = MineshaftCorpseKeySelector.INSTANCE.getLookupMapPrimary().get(tier);
        Integer inInventory = (Integer) MineshaftCorpseDetector.lookupMapSecondary.get(tier);
        int count = inInventory != null ? inInventory : 0;
        return ", " + keyDisplayName + "s in the inventory: " + count;
    }

    private static void recordConsumedCorpseKey(MineshaftCorpseDetector detector) {
        CorpseEntry interacted = detector.findRecentInteractedCorpse();
        FrozenCorpseTier tier = null;
        if (interacted != null && interacted.getCorpseType() != null
            && MineshaftCorpseDetector.lookupMap.containsKey(interacted.getCorpseType())) {
            tier = interacted.getCorpseType();
        }
        if (tier == null) {
            tier = MineshaftCorpseDetector.frozenCorpseTier;
        }
        if (tier != null) {
            MineshaftCorpseDetector.cacheMap.merge(tier, 1, Integer::sum);
        }
    }

    private static void handleLootedCorpseTier(MineshaftCorpseDetector detector, FrozenCorpseTier tier) {
        if (MineshaftCorpseDetector.lookupMap.containsKey(tier)) {
            MineshaftCorpseDetector.frozenCorpseTier = tier;
            refreshInventoryKeyAndRopeCounts();
        }
        CorpseEntry interacted = detector.findRecentInteractedCorpse();
        CorpseEntry matched = interacted != null && interacted.getCorpseType() == tier
            ? interacted
            : findClosestUnlootedCorpseOfTier(tier);
        if (matched != null) {
            markCorpseLooted(matched, "loot");
        }
    }

    private static CorpseEntry findClosestUnlootedCorpseOfTier(FrozenCorpseTier tier) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        CorpseEntry best = null;
        double bestDist = Double.MAX_VALUE;
        for (CorpseEntry entry : MineshaftCorpseDetector.entries) {
            if (entry.getCorpseType() != tier || entry.isLooted()) {
                continue;
            }
            double dist = entry.getPosition().distanceTo(playerPos);
            if (dist <= NEARBY_LOOT_CORPSE_RADIUS && dist < bestDist) {
                bestDist = dist;
                best = entry;
            }
        }
        return best;
    }

    static void markCorpseLooted(CorpseEntry corpseEntry, String reason) {
        corpseEntry.setLooted(true);
        NebulaChatLogger.logText("Mineshaft", "Looted " + formatCorpseLocation(corpseEntry) + " (" + reason + ")");
    }

    static String formatCorpseLocation(CorpseEntry corpseEntry) {
        return corpseEntry.getCorpseType().getLabel()
            + " corpse at " + BlockPos.containing(corpseEntry.getPosition()).toShortString();
    }
}
