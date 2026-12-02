package zip.nebula.client.feature.fishing.mechanics;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.sequences.Sequence;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
import zip.nebula.client.feature.fishing.FishingSpawnTracker;
import zip.nebula.client.feature.fishing.SeaCreatureCombatManager;
import zip.nebula.client.feature.fishing.tasks.BlackHoleTracker;
import zip.nebula.client.network.packet.IrcAndChatPackets.DirectSendMessagePacket;
import zip.nebula.client.network.ws.BackendConnectionManager;
import zip.nebula.client.skyblock.party.SkyBlockPartyTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class SeaCreatureCombatHelper {

    private SeaCreatureCombatHelper() {}

    public static UUID findOnlinePlayerUuid(String playerName) {
        ClientPacketListener connection = MinecraftAccessor.getInstance().getConnection();
        if (connection == null) {
            return null;
        }
        Collection<PlayerInfo> onlinePlayers = connection.getOnlinePlayers();
        if (onlinePlayers == null) {
            return null;
        }
        for (PlayerInfo info : onlinePlayers) {
            GameProfile profile = info.getProfile();
            if (profile != null && Objects.equals(profile.name(), playerName)) {
                return profile.id();
            }
        }
        return null;
    }

    public static void handleLootShareShareHit(SeaCreatureCombatManager manager) {
        Instant ignoreUntil = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(3, DurationUnit.SECONDS));
        for (LivingEntity entity : SeaCreatureCombatManager.entries) {
            SeaCreatureCombatManager.handleSeaCreatureCombatManager(manager, entity, null, 0, ignoreUntil, false, 2, null);
        }
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        macro.setActive(false);
        macro.setText("Temporarily ignored all targets due to Loot Share Mode");
        Object leaderObj = SkyBlockPartyTracker.INSTANCE.getEntry();
        if (leaderObj == null) {
            NebulaChatLogger.processTextSecondary(macro.getMacroName(), "Cannot use Loot Share Mode without a party leader!");
            return;
        }
        String leaderName = (String) leaderObj;
        UUID leaderUuid = findOnlinePlayerUuid(leaderName);
        if (leaderUuid == null) {
            NebulaChatLogger.processTextSecondary(macro.getMacroName(), "Cannot use Loot Share Mode because the party leader is not online!");
            return;
        }
        macro.setText("Attacking with Loot Share Mode, leader " + leaderName);
        BackendConnectionManager.INSTANCE.dispatchIncomingPacket(
            new DirectSendMessagePacket(MinecraftAccessor.getPlayer().getUUID(), leaderUuid, "ATTACKED_LOOT_SHARE", "FishingMacro")
        );
    }

    public static boolean evaluateWormLootShareAttack(int threshold) {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        String selfName = MinecraftAccessor.getPlayer().getName().getString();
        if (SeaCreatureCombatManager.entries.size() >= threshold && !macro.isActive()) {
            macro.setText("Reached SC limit, forcing attack in Loot Share Mode");
            macro.setActive(true);
            broadcastForceAttack(selfName);
        }
        int lootShareMode = macro.getLootShareMode();
        if (lootShareMode != 1) {
            return lootShareMode == 2 && macro.isActive();
        }
        Set<String> otherMembers = new HashSet<>();
        for (Object item : SkyBlockPartyTracker.INSTANCE.getEntriesListSecondary()) {
            String member = (String) item;
            if (!Objects.equals(member, selfName)) {
                otherMembers.add(member);
            }
        }
        return macro.isActive() && macro.getTrackedSet().containsAll(otherMembers);
    }

    private static void broadcastForceAttack(String selfName) {
        UUID senderUuid = MinecraftAccessor.getPlayer().getUUID();
        for (Object item : SkyBlockPartyTracker.INSTANCE.getEntriesListSecondary()) {
            String member = (String) item;
            if (Objects.equals(member, selfName)) {
                continue;
            }
            UUID targetUuid = findOnlinePlayerUuid(member);
            if (targetUuid != null) {
                BackendConnectionManager.INSTANCE.dispatchIncomingPacket(
                    new DirectSendMessagePacket(senderUuid, targetUuid, "FORCE_ATTACK", "FishingMacro")
                );
            }
        }
    }

    public static void handleIncomingPlayerHurt(SeaCreatureCombatManager manager, List<Instant> recentHits) {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        if (shouldIgnoreHurtInState(macro)) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || isWithinPostReelGracePeriod(player, macro)) {
            return;
        }
        if (macro.isFishingMacro() && macro.getMacroState() == FishingMacroFeature.MacroState.AWAITING && !recordAwaitingHitThreshold(macro, recentHits)) {
            return;
        }
        SeaCreatureCombatManager.handleSeaCreatureCombatManager(manager, true, false, 2, null);
        if (!manager.shouldCreatureCombatNow()) {
            return;
        }
        completeTravelIfNearSouthReachesSpot(player, macro);
        LivingEntity target = manager.getLivingEntity();
        if (isAirborneFreshlySpawnedTarget(target, macro)) {
            macro.setText("Ignoring damage by target " + target + " because it just spawned and is not on the ground");
            return;
        }
        macro.setText("Something attacked us");
        recentHits.clear();
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        FishingMacroFeature.handleFishingMacroFeature(macro, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
    }

    private static boolean shouldIgnoreHurtInState(FishingMacroFeature macro) {
        if (macro.getDontAttackAfterTakingDamage()) {
            return true;
        }
        FishingMacroFeature.MacroState state = macro.getMacroState();
        return state == FishingMacroFeature.MacroState.ATTACKING
            || state == FishingMacroFeature.MacroState.DODGING_THUNDER
            || state == FishingMacroFeature.MacroState.RETURNING_TO_SOUTH_REACHES_SPOT
            || state == FishingMacroFeature.MacroState.USING_WITHER_IMPACT
            || state == FishingMacroFeature.MacroState.TAPPING_WITH_ROD
            || state == FishingMacroFeature.MacroState.FINDING_HOTSPOT;
    }

    private static boolean isWithinPostReelGracePeriod(LocalPlayer player, FishingMacroFeature macro) {
        if (player.isInWater() || player.isInLava()) {
            return false;
        }
        long gracePeriod = DurationKt.toDuration(1500, DurationUnit.MILLISECONDS);
        return KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), macro.getLastTriggeredAt()), gracePeriod) < 0;
    }

    private static boolean recordAwaitingHitThreshold(FishingMacroFeature macro, List<Instant> recentHits) {
        Instant now = System.INSTANCE.now();
        long window = DurationKt.toDuration(3000, DurationUnit.MILLISECONDS);
        CollectionsKt.removeAll(recentHits, it -> KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(now, (Instant) it), window) > 0);
        recentHits.add(now);
        macro.setText("Damage received in awaiting state, recent hits: " + recentHits.size());
        return recentHits.size() > 3;
    }

    private static void completeTravelIfNearSouthReachesSpot(LocalPlayer player, FishingMacroFeature macro) {
        if (!macro.shouldFishingMacroSafe()) {
            return;
        }
        BlockPos spot = macro.getTargetPos();
        if (spot != null && WorldUtils.horizontalDistance(player.position(), WorldUtils.centerOf(spot)) <= 15.0) {
            macro.completeTravel();
        }
    }

    private static boolean isAirborneFreshlySpawnedTarget(LivingEntity target, FishingMacroFeature macro) {
        if (target == null) {
            return false;
        }
        boolean checkAirborne = target instanceof Witch || macro.isFishingMode(FishingMacroFeature.FishingMode.BARN);
        return checkAirborne && target.tickCount < 100 && target.isAlive() && target.getHealth() > 0.0F && !target.onGround();
    }

    public static LivingEntity selectBestCombatTarget(SeaCreatureCombatManager manager) {
        if (!FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.WORM)) {
            return findFirstAttackableTarget(manager);
        }
        for (LivingEntity candidate : SeaCreatureCombatManager.entries) {
            if (!manager.canLivingEntitySafe(candidate)) {
                continue;
            }
            EntityHitResult hit = RaycastUtil.raycastEntityByRotationDefault(
                RaycastUtil.INSTANCE,
                MinecraftAccessor.getPlayer().getEyePosition(),
                Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, candidate.getEyePosition(), null, 2, null),
                10.0,
                null,
                8,
                null
            );
            if (MobHeadTextureUtil.matchesEntityAlt(candidate, hit != null ? hit.getEntity() : null)) {
                return candidate;
            }
        }
        return findFirstAttackableTarget(manager);
    }

    private static LivingEntity findFirstAttackableTarget(SeaCreatureCombatManager manager) {
        for (LivingEntity candidate : SeaCreatureCombatManager.entries) {
            if (manager.canLivingEntitySafe(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    public static void sortEntriesByPlayerDistance(List<LivingEntity> list) {
        if (list.size() <= 1) {
            return;
        }
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        CollectionsKt.sortWith(
            list,
            (a, b) -> ComparisonsKt.compareValues(a.position().distanceTo(playerPos), b.position().distanceTo(playerPos))
        );
    }

    public static void scanAndTrackNearbyTargets(SeaCreatureCombatManager manager, boolean requireFacing) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        if (FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER)) {
            double radius = 10.0;
            AABB bounds = new AABB(
                playerPos.x - radius - 1.0,
                playerPos.y - radius - 1.0,
                playerPos.z - radius - 1.0,
                playerPos.x + radius + 1.0,
                playerPos.y + radius + 1.0,
                playerPos.z + radius + 1.0
            );
            Sequence<?> seq = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            for (Object item : KotlinResultUtils.iterable(seq)) {
                if (item instanceof Strider strider
                    && strider.position().distanceTo(playerPos) < radius
                    && SeaCreatureCombatManager.matchesStrider(strider)) {
                    SeaCreatureCombatManager.canSeaCreatureCombatManagerAlt(manager, strider, "nearby strider", null, 4, null);
                }
            }
            return;
        }
        LivingEntity closest = null;
        double closestDist = Double.MAX_VALUE;
        for (Object item : KotlinResultUtils.iterable(MobHeadTextureUtil.getSequence())) {
            if (item instanceof LivingEntity entity && SeaCreatureCombatManager.computeLivingEntity(requireFacing, entity)) {
                double dist = entity.position().distanceTo(playerPos);
                if (dist < closestDist) {
                    closest = entity;
                    closestDist = dist;
                }
            }
        }
        if (closest != null && SeaCreatureCombatManager.canSeaCreatureCombatManagerAlt(manager, closest, "update triggered", null, 4, null)) {
            manager.recordLivingEntity(closest);
        }
    }

    public static LivingEntity findNextSplitSegment(
        LivingEntity deadEntity,
        SeaCreatureCombatManager.CombatTargetSnapshot snapshot,
        int resolvedAgeTicks
    ) {
        if (snapshot == null || snapshot.getLabel() == null) {
            return null;
        }
        String label = snapshot.getLabel();
        Vec3 origin = snapshot.getTargetPosition();
        double radius = 8.0;
        AABB bounds = new AABB(
            origin.x - radius - 1.0,
            origin.y - radius - 1.0,
            origin.z - radius - 1.0,
            origin.x + radius + 1.0,
            origin.y + radius + 1.0,
            origin.z + radius + 1.0
        );
        LivingEntity closest = null;
        double minDistance = Double.MAX_VALUE;
        for (Object obj : KotlinResultUtils.iterable(MobHeadTextureUtil.resolveSequenceForBounds(bounds))) {
            if (!(obj instanceof LivingEntity candidate)) {
                continue;
            }
            double dist = candidate.position().distanceTo(origin);
            if (dist < radius
                && SeaCreatureCombatManager.matchesLivingEntity(deadEntity, resolvedAgeTicks, label, candidate)
                && dist < minDistance) {
                closest = candidate;
                minDistance = dist;
            }
        }
        return closest;
    }

    public static boolean scanPositionForTargets(SeaCreatureCombatManager manager, Vec3 center, boolean closeCheck) {
        boolean wormMode = FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.WORM);
        double halfY;
        double halfXZ;
        if (wormMode) {
            halfY = 0.5;
            halfXZ = 1.0;
        } else if (closeCheck) {
            halfY = 1.0;
            halfXZ = 2.0;
        } else {
            halfY = 3.0;
            halfXZ = 5.0;
        }
        int minTicks = wormMode ? 30 : 10;
        AABB bounds = WorldUtils.boxAround(center, halfXZ, halfY, halfXZ);
        Sequence<?> sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        boolean foundAttackable = false;
        for (Object obj : KotlinResultUtils.iterable(sequence)) {
            if (obj instanceof LivingEntity candidate && SeaCreatureCombatManager.canLivingEntityAlt(minTicks, candidate)) {
                SeaCreatureCombatManager.canSeaCreatureCombatManagerAlt(manager, candidate, "nearby target", null, 4, null);
                if (manager.canLivingEntitySafe(candidate)) {
                    foundAttackable = true;
                }
            }
        }
        return foundAttackable;
    }

    public static boolean evaluatePurgeCandidate(
        SeaCreatureCombatManager manager,
        IntRef killsRef,
        List<LivingEntity> nextSegments,
        LivingEntity entity,
        int resolvedAgeTicks,
        LivingEntity nextSegmentCandidate
    ) {
        boolean removedOrDead = MobHeadTextureUtil.matchesEntityPrimaryAlt(entity);
        if (!removedOrDead) {
            SeaCreatureCombatManager.handleSeaCreatureCombatManager(manager, entity, null, null, null, false, 30, null);
        }
        SeaCreatureCombatManager.CombatTargetSnapshot snapshot = SeaCreatureCombatManager.concurrentMap.get(entity.getId());
        Vec3 lastPos = snapshot != null && snapshot.getTargetPosition() != null ? snapshot.getTargetPosition() : entity.position();
        boolean deadInWorld = MobHeadTextureUtil.matchesEntityAlt(entity)
            && ((double) entity.getHealth() <= 0.0
                || manager.isLivingEntity(entity)
                || SeaCreatureTargetFilter.isCrystalHollowsOneHpMagma(entity));
        String snapshotLabel = snapshot != null ? snapshot.getLabel() : null;
        boolean blackHoleCapture = !removedOrDead
            && BlackHoleTracker.INSTANCE.isReadyToCaptureInActiveBlackHole(entity, snapshotLabel);
        boolean shouldPurge = deadInWorld
            || blackHoleCapture
            || resolvedAgeTicks > SeaCreatureTargetFilter.MAX_TARGET_AGE_TICKS
            || (removedOrDead && WorldUtils.horizontalDistance(lastPos, MinecraftAccessor.getPlayer().position()) <= 50.0);
        if (shouldPurge && ((double) entity.getHealth() <= 0.0 || entity.deathTime > 0)) {
            FishingSpawnTracker.INSTANCE.setLivingEntity(entity);
        }
        if (blackHoleCapture) {
            String display = snapshotLabel != null
                ? snapshotLabel
                : StringsKt.trim(NebulaRuntime.parseTextSecondary(entity.getName().getString())).toString();
            double maxHp = MobHeadTextureUtil.resolveDistanceForEntityPrimary(entity);
            FishingMacroFeature.INSTANCE.setText(
                "Ignoring Black Hole target " + display + " at " + entity.getHealth() + "/" + maxHp + " HP near Black Hole"
            );
        }
        LivingEntity nextSegment = shouldPurge && (deadInWorld || removedOrDead) ? nextSegmentCandidate : null;
        if (nextSegment != null) {
            nextSegments.add(nextSegment);
        }
        if (deadInWorld && !entity.isPassenger() && nextSegment == null) {
            killsRef.element++;
        }
        if (shouldPurge) {
            SeaCreatureCombatManager.concurrentMap.remove(entity.getId());
        }
        return shouldPurge;
    }

    public static List<LivingEntity> collectEmptyList() {
        return new ArrayList<>();
    }
}
