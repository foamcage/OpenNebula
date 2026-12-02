package zip.nebula.client.feature.rift.sungecko;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.feature.failsafes.detector.FailsafeWarpDetector;
import zip.nebula.client.feature.rift.SunGeckoMacroFeature;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class SunGeckoOruoController {

    private SunGeckoOruoController() {
    }

    public static boolean hasUnsupportedModifiers() {
        Iterable activeModifiers = SunGeckoHelperFeature.INSTANCE.getACTIVE_TRACKED_SET();
        for (Object item : activeModifiers) {
            SunGeckoHelperFeature.GeckoModifier modifier = (SunGeckoHelperFeature.GeckoModifier) item;
            if (SunGeckoMacroFeature.ACTIVE_TRACKED_SET.contains(modifier)) {
                return true;
            }
        }
        return false;
    }

    public static void handleChatReceive(SunGeckoMacroFeature feature, ChatEvent.Receive receive) {
        String message = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (message.contains("Your motes purse is not as strong as your will")) {
            feature.failWithError("Not enough Motes to enter the Time Chamber.");
        } else if (message.contains("your risk outweighs the reward")) {
            feature.handleLowRiftTime();
        } else if (message.contains("you must be closer to its entrance")) {
            SunGeckoMacroFeature.lastTriggeredAt = null;
        } else if (message.contains("The Time Chamber is not currently available")) {
            handleChamberUnavailable(feature);
        } else if (message.startsWith("[Important] This server will restart soon")) {
            leaveRiftWithMessage(feature, "The server is restarting, moving to another one.");
        } else if (message.startsWith("You haven't unlocked this fast travel destination!") && SunGeckoMacroFeature.activeCounter > 0) {
            feature.failWithError("Can't leave the Rift, /warp wizard isn't unlocked.");
        } else if (message.startsWith("[NPC] Sun Gecko: Let us train together")) {
            SunGeckoMacroFeature.killTimestampEntry = new SunGeckoMacroFeature.KillTimestampEntry(
                System.INSTANCE.now(),
                MinecraftAccessor.getPlayer().experienceLevel
            );
            SunGeckoMacroFeature.currentActive = false;
        } else {
            MatchResult match = KotlinStringUtils.regexFind(SunGeckoMacroFeature.ACTIVE_DURATION_SECONDS_REGEX, message);
            if (match != null) {
                SunGeckoMacroFeature.essenceStat.applyDistance(Double.parseDouble((String) match.getGroupValues().get(1)));
            }
        }
    }

    public static void recordFightOutcome(boolean won) {
        SunGeckoMacroFeature.KillTimestampEntry entry = SunGeckoMacroFeature.killTimestampEntry;
        if (entry == null) {
            return;
        }
        SunGeckoMacroFeature.killTimestampEntry = null;
        SunGeckoMacroFeature.queue.addLast(entry.getCounter() - MinecraftAccessor.getPlayer().experienceLevel);
        if (SunGeckoMacroFeature.queue.size() > 5) {
            SunGeckoMacroFeature.queue.removeFirst();
        }
        if (won) {
            SunGeckoMacroFeature.killsStat.applyDistance(1.0);
            double elapsedSeconds = (double) KotlinStdlib.durationInWholeSeconds(
                KotlinStdlib.instantMinus(System.INSTANCE.now(), entry.getLastTriggeredAt())
            );
            SunGeckoMacroFeature.killTimeStat.applyDistance(elapsedSeconds);
        } else {
            SunGeckoMacroFeature.failsStat.applyDistance(1.0);
        }
    }

    public static void tickWarpOutAttempt(SunGeckoMacroFeature feature) {
        if (!CooldownTimer.hasElapsedWithDefaults(SunGeckoMacroFeature.cooldownTimer, false, 1, null)) {
            return;
        }
        if (SunGeckoMacroFeature.activeCounter >= 4) {
            feature.failWithError("Couldn't leave the Rift with /warp wizard.");
        } else {
            sendWarpWizardCommand();
        }
    }

    public static void leaveRiftWithMessage(SunGeckoMacroFeature feature, String message) {
        NebulaChatLogger.processText(feature.getMacroName(), message);
        feature.clearRuntimeState();
        sendWarpWizardCommand();
    }

    public static void sendWarpWizardCommand() {
        SunGeckoMacroFeature.activeCounter++;
        SunGeckoMacroFeature.cooldownTimer.reset();
        NebulaChatLogger.valueWithDefaults("/warp wizard", false, 2, null);
    }

    private static void handleChamberUnavailable(SunGeckoMacroFeature feature) {
        SunGeckoMacroFeature.lastTriggeredAt = null;
        SunGeckoMacroFeature.primaryCounter++;
        if (SunGeckoMacroFeature.primaryCounter > 3) {
            feature.failWithError("The Time Chamber is not available.");
        } else {
            SunGeckoMacroFeature.activeLastTriggeredAt = KotlinStdlib.instantPlus(
                System.INSTANCE.now(),
                SunGeckoMacroFeature.ACTIVE_TIMEOUT_DURATION
            );
        }
    }

    public static Vec3 resolveVantagePosition(ArmorStand armorStand) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        List candidates = generateRingCandidates();
        Vec3 bestPos = null;
        double bestDist = Double.MAX_VALUE;
        for (Object item : candidates) {
            Vec3 candidate = (Vec3) item;
            double dist = WorldUtils.horizontalDistance(candidate, playerPos);
            if (dist <= 0.6 || !canStandAtPosition(candidate)) {
                continue;
            }
            if (findVisibleAimHeight(eyeAt(candidate), armorStand) != null && dist < bestDist) {
                bestDist = dist;
                bestPos = candidate;
            }
        }
        return bestPos;
    }

    private static List generateRingCandidates() {
        List candidates = new ArrayList();
        for (Object item : SunGeckoMacroFeature.ITEMS) {
            double radius = ((Number) item).doubleValue();
            Iterator it = RangesKt.until(0, 16).iterator();
            while (it.hasNext()) {
                int idx = ((IntIterator) it).nextInt();
                double angle = (Math.PI * 2.0) * (double) idx / 16.0;
                candidates.add(SunGeckoMacroFeature.TARGET_POSITION.add(Math.cos(angle) * radius, 0.0, Math.sin(angle) * radius));
            }
        }
        return candidates;
    }

    public static boolean canStandAtPosition(Vec3 vec) {
        BlockPos floorPos = BlockPos.containing(vec).below();
        if (WorldUtils.getBlockStateOrCached(floorPos).getCollisionShape(MinecraftAccessor.getLevel(), floorPos).isEmpty()) {
            return false;
        }
        if (!PathGeometryHelper.INSTANCE.hasStandingClearance(vec)) {
            return false;
        }
        double radius = 0.6;
        AABB searchBounds = new AABB(
            vec.x - radius - 1.0,
            vec.y - radius - 1.0,
            vec.z - radius - 1.0,
            vec.x + radius + 1.0,
            vec.y + radius + 1.0,
            vec.z + radius + 1.0
        );
        Sequence entities = MobHeadTextureUtil.resolveSequenceForBounds(searchBounds);
        Sequence nearbyPlayers = SequencesKt.filter(
            SequencesKt.filter(entities, SunGeckoMacroFeature.PlayerFilter.INSTANCE),
            new SunGeckoMacroFeature.ConditionPredicate(vec, radius)
        );
        Player selfPlayer = MinecraftAccessor.getPlayer();
        for (Object item : KotlinResultUtils.iterable(nearbyPlayers)) {
            if ((Player) item != selfPlayer) {
                return false;
            }
        }
        return true;
    }

    public static Double findVisibleAimHeight(Vec3 eyePos, ArmorStand armorStand) {
        Iterable heights = CollectionsKt.plus(CollectionsKt.listOf(Double.valueOf(SunGeckoMacroFeature.threshold)), SunGeckoMacroFeature.ACTIVE_ITEMS);
        double maxRange = MinecraftAccessor.getPlayer().entityInteractionRange() - 0.5;
        for (Object item : heights) {
            double heightFraction = ((Number) item).doubleValue();
            Vec3 aimPoint = armorStand.position().add(0.0, (double) armorStand.getBbHeight() * heightFraction, 0.0);
            HitResult hit = RaycastUtil.raycastCombinedDefault(RaycastUtil.INSTANCE, eyePos, aimPoint, 0.0, maxRange, null, false, false, null, 244, null);
            if (isOruoHitResult(hit)) {
                return (Double) item;
            }
        }
        return null;
    }

    public static boolean isOruoHitResult(HitResult hitResult) {
        if (!(hitResult instanceof EntityHitResult entityHit)) {
            return false;
        }
        if (!(entityHit.getEntity() instanceof ArmorStand stand)) {
            return false;
        }
        return WorldUtils.horizontalDistance(stand.position(), SunGeckoMacroFeature.TARGET_POSITION) < 0.5;
    }

    public static void handleTimeChamberMenu(SunGeckoMacroFeature feature, String menuTitle) {
        if (!Objects.equals(menuTitle, "The Time Chamber")) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            return;
        }
        if (!SunGeckoMacroFeature.active) {
            SunGeckoMacroFeature.active = true;
            SunGeckoMacroFeature.currentCounter = 0;
            SunGeckoMacroFeature.targetPosition = null;
            SunGeckoMacroFeature.timeoutTimer.reset();
        }
        if (SunGeckoMacroFeature.lastTriggeredAt != null) {
            if (!feature.isEntryPending()) {
                SunGeckoMacroFeature.lastTriggeredAt = null;
                SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            }
            return;
        }
        if (!CooldownTimer.hasElapsedWithDefaults(SunGeckoMacroFeature.timeoutTimer, false, 1, null)) {
            return;
        }
        Integer enterSlot = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(new String[] { "Enter..." });
        if (enterSlot != null) {
            SkyBlockMenuHelper.INSTANCE.updateCount(enterSlot, 0, ContainerInput.PICKUP);
            FailsafeWarpDetector.applyWithDefaults(FailsafeWarpDetector.INSTANCE, 0L, 1, null);
            SunGeckoMacroFeature.lastTriggeredAt = System.INSTANCE.now();
        }
    }

    public static void tickOruoInteraction(SunGeckoMacroFeature feature) {
        Object rawTitle = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        String menuTitle = rawTitle != null ? NebulaRuntime.parseTextSecondary((String) rawTitle) : null;
        if (menuTitle != null) {
            handleTimeChamberMenu(feature, menuTitle);
            return;
        }
        SunGeckoMacroFeature.active = false;
        if (feature.isEntryPending() || System.INSTANCE.now().compareTo(SunGeckoMacroFeature.activeLastTriggeredAt) < 0) {
            return;
        }
        SunGeckoMacroFeature.lastTriggeredAt = null;
        if (MinecraftAccessor.getPlayer().experienceLevel < feature.computeRequiredRiftTime()) {
            feature.handleLowRiftTime();
            return;
        }
        Integer motes = parseMotesFromTabList();
        int availableMotes = motes != null ? motes : 5000;
        if (availableMotes < 5000) {
            feature.failWithError("Not enough Motes to enter the Time Chamber.");
            return;
        }
        interactOrWalkToOruo(feature);
    }

    private static void interactOrWalkToOruo(SunGeckoMacroFeature feature) {
        ArmorStand oruoStand = findOruoArmorStand();
        if (oruoStand == null) {
            walkTowardsOruo(SunGeckoMacroFeature.ACTIVE_TARGET_POSITION);
            return;
        }
        Double visibleHeight = findVisibleAimHeight(MinecraftAccessor.getPlayer().getEyePosition(), oruoStand);
        if (visibleHeight != null) {
            aimAndClickOruo(feature, oruoStand, visibleHeight);
            return;
        }
        Vec3 cachedTarget = SunGeckoMacroFeature.targetPosition;
        boolean cachedStillValid = cachedTarget != null
            && WorldUtils.horizontalDistance(cachedTarget, MinecraftAccessor.getPlayer().position()) > 0.6
            && findVisibleAimHeight(eyeAt(cachedTarget), oruoStand) != null;
        SunGeckoMacroFeature.targetPosition = cachedStillValid ? cachedTarget : resolveVantagePosition(oruoStand);
        Vec3 moveDest = SunGeckoMacroFeature.targetPosition != null
            ? SunGeckoMacroFeature.targetPosition
            : SunGeckoMacroFeature.ACTIVE_TARGET_POSITION;
        walkTowardsOruo(moveDest);
    }

    private static void aimAndClickOruo(SunGeckoMacroFeature feature, ArmorStand oruoStand, double aimHeight) {
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        SunGeckoMacroFeature.threshold = aimHeight;
        EntityAim entityAim = new EntityAim(oruoStand, aimHeight, MinecraftAccessor.getPlayer().entityInteractionRange());
        RotationHandle handle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            entityAim,
            feature.getRotationOptions(),
            false,
            4,
            null
        );
        if (!handle.isStatePrimary() || !SunGeckoMacroFeature.activeTimeoutTimer.hasElapsed(true)) {
            return;
        }
        SunGeckoMacroFeature.currentCounter++;
        if (SunGeckoMacroFeature.currentCounter > 4) {
            feature.failWithError("Oruo The Almighty doesn't respond.");
        } else if (isOruoHitResult(MinecraftAccessor.getInstance().hitResult)) {
            InputController.INSTANCE.rightClick();
        }
    }

    private static ArmorStand findOruoArmorStand() {
        Vec3 center = SunGeckoMacroFeature.TARGET_POSITION;
        double radius = 2.0;
        AABB bounds = new AABB(
            center.x - radius - 1.0,
            center.y - radius - 1.0,
            center.z - radius - 1.0,
            center.x + radius + 1.0,
            center.y + radius + 1.0,
            center.z + radius + 1.0
        );
        Sequence sequence = SequencesKt.filter(
            SequencesKt.filter(MobHeadTextureUtil.resolveSequenceForBounds(bounds), SunGeckoMacroFeature.ActiveArmorStandFilter.INSTANCE),
            new SunGeckoMacroFeature.ArmorStandFilter(center, radius)
        );
        Iterator it = sequence.iterator();
        while (it.hasNext()) {
            ArmorStand stand = (ArmorStand) it.next();
            Component customName = stand.getCustomName();
            String parsedName = customName != null ? NebulaRuntime.parseTextSecondary(customName.getString()) : null;
            if (Objects.equals(parsedName, "Oruo The Almighty")) {
                return stand;
            }
        }
        return null;
    }

    public static Integer parseMotesFromTabList() {
        for (Object item : TabListStateTracker.INSTANCE.getSecondaryItems()) {
            String line = (String) item;
            MatchResult match = KotlinStringUtils.regexFind(SunGeckoMacroFeature.DURATION_SECONDS_REGEX, line);
            if (match == null) {
                continue;
            }
            List groups = match.getGroupValues();
            if (groups == null || groups.size() <= 1) {
                continue;
            }
            String rawDigits = (String) groups.get(1);
            if (rawDigits == null) {
                continue;
            }
            Integer parsed = StringsKt.toIntOrNull(rawDigits.replace(",", ""));
            if (parsed != null) {
                return parsed;
            }
        }
        return null;
    }

    public static void walkTowardsOruo(Vec3 destination) {
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromVec3(destination),
            null,
            new PathfindingEngine.Settings(0.5, SunGeckoMacroFeature.TARGET_POSITION.add(0.0, 1.0, 0.0)),
            null,
            10,
            null
        );
    }

    public static Vec3 eyeAt(Vec3 feetPos) {
        return feetPos.add(0.0, (double) MinecraftAccessor.getPlayer().getEyeHeight(), 0.0);
    }
}
