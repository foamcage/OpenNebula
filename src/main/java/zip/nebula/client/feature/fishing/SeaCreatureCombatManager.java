package zip.nebula.client.feature.fishing;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.ranges.RangesKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fish.TropicalFish;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.fishing.mechanics.SeaCreatureCombatHelper;
import zip.nebula.client.feature.fishing.mechanics.SeaCreatureNameParser;
import zip.nebula.client.feature.fishing.mechanics.SeaCreatureTargetFilter;
import zip.nebula.client.feature.fishing.tasks.BlackHoleTracker;
import zip.nebula.client.feature.fishing.tasks.FishingEntityHelper;
import zip.nebula.client.feature.fishing.tasks.FishingTrashDropTask;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.world.WorldUtils;

public final class SeaCreatureCombatManager {

    public static final SeaCreatureCombatManager INSTANCE;
    public static final CopyOnWriteArrayList<LivingEntity> entries;
    public static final ConcurrentHashMap<Integer, CombatTargetSnapshot> concurrentMap;
    public static long lastTimestamp;
    public static final MutableState<Integer> mutableState;
    public static final List<Instant> ITEMS;
    public static final CooldownTimer cooldownTimer;
    public static final List<String> GRINCH;
    public static final Set<String> TRACKED_SET;
    public static int counter;

    static {
        if (getCounter() != 0) {
            setCounter(122);
        }
        INSTANCE = new SeaCreatureCombatManager();
        entries = new CopyOnWriteArrayList<>();
        concurrentMap = new ConcurrentHashMap<>();
        mutableState = ComposeStateUtils.mutableStateOf(0);
        ITEMS = new ArrayList<>();
        cooldownTimer = new CooldownTimer(DurationKt.toDuration(7, DurationUnit.SECONDS));
        GRINCH = SeaCreatureTargetFilter.GRINCH_NAMES;
        TRACKED_SET = SeaCreatureTargetFilter.IGNORED_STAND_PREFIXES;
    }

    public static int getCounter() {
        return counter;
    }

    public static void setCounter(int idx) {
        counter = idx;
    }

    public final CooldownTimer getCooldownTimer() {
        return cooldownTimer;
    }

    public final int getCreatureCombat() {
        State<Integer> state = mutableState;
        return ((Number) state.getValue()).intValue();
    }

    private void handleCreatureCombat(int count) {
        mutableState.setValue(count);
    }

    public final List<LivingEntity> getItems() {
        return CollectionsKt.toList(entries);
    }

    public final boolean shouldCreatureCombatFast() {
        return !entries.isEmpty();
    }

    public final void setTrackedSet(Set<Integer> removedIds) {
        IntRef killsRef = new IntRef();
        List<LivingEntity> nextSegments = new ArrayList<>();
        entries.removeIf(entity -> matchesTrackedSet(removedIds, killsRef, nextSegments, entity));
        for (LivingEntity next : nextSegments) {
            canSeaCreatureCombatManagerAlt(INSTANCE, next, "next segment", null, 4, null);
        }
        if (killsRef.element > 0) {
            FishingMacroFeature.INSTANCE.setFishingMacroNow(killsRef.element);
        }
        this.updateCreatureCombat();
        this.handleCreatureCombat(entries.size());
    }

    public static final boolean matchesTrackedSet(
        Set<Integer> removedIds,
        IntRef killsRef,
        List<LivingEntity> nextSegments,
        LivingEntity entity
    ) {
        if (!removedIds.contains(entity.getId())) {
            return false;
        }
        CombatTargetSnapshot snapshot = concurrentMap.get(entity.getId());
        Vec3 lastPos = snapshot != null && snapshot.getTargetPosition() != null ? snapshot.getTargetPosition() : entity.position();
        if (WorldUtils.horizontalDistance(lastPos, MinecraftAccessor.getPlayer().position()) > 50.0) {
            return false;
        }
        LivingEntity nextSegment = INSTANCE.resolveLivingEntityNow(entity);
        if (nextSegment != null) {
            nextSegments.add(nextSegment);
        }
        if (!entity.isPassenger() && nextSegment == null) {
            killsRef.element++;
        }
        concurrentMap.remove(entity.getId());
        return true;
    }

    public static final boolean matchesTrackedSet(Set<Integer> activeIds, Integer id) {
        return !activeIds.contains(id);
    }

    public static final boolean matchesLivingEntity(LivingEntity prevEntity, int ageTicks, String label, LivingEntity candidate) {
        return !Objects.equals(candidate, prevEntity)
            && !entries.contains(candidate)
            && Math.abs(candidate.tickCount - ageTicks) <= 20
            && Objects.equals(SeaCreatureNameParser.matchesText(candidate), label)
            && canSeaCreatureCombatManager(INSTANCE, candidate, label, false, 4, null);
    }

    public final boolean shouldCreatureCombat() {
        handleSeaCreatureCombatManager(this, false, true, 1, null);
        if (!this.shouldCreatureCombatNow()) {
            return false;
        }
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        return macro.getMacroState() == FishingMacroFeature.MacroState.ATTACKING
            || this.canCreatureCombat(macro.getBarnFishingAttackConditions(), macro.getBarnFishingScThreshold().intValue());
    }

    public final boolean shouldCreatureCombatSafe() {
        handleSeaCreatureCombatManager(this, false, false, 3, null);
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        return this.shouldCreatureCombatNow()
            && this.canCreatureCombat(macro.getStridersurferFishingAttackConditions(), macro.getStridersurferFishingScThreshold().intValue());
    }

    public final boolean shouldCreatureCombatDirect() {
        handleSeaCreatureCombatManager(this, false, true, 1, null);
        if (!this.shouldCreatureCombatNow()) {
            return false;
        }
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        int threshold = macro.getWormFishingScThreshold().intValue();
        if (macro.getLootShareMode() <= 0) {
            return this.canCreatureCombat(macro.getWormFishingAttackConditions(), threshold);
        }
        return SeaCreatureCombatHelper.evaluateWormLootShareAttack(threshold);
    }

    private boolean canCreatureCombat(int conditionMode, int countThreshold) {
        boolean nearDespawn = false;
        for (LivingEntity entity : entries) {
            if (this.resolveLivingEntity(entity) > SeaCreatureTargetFilter.DESPAWN_WARNING_TICKS) {
                nearDespawn = true;
                break;
            }
        }
        boolean thresholdReached = entries.size() >= countThreshold;
        return switch (conditionMode) {
            case 0 -> nearDespawn;
            case 1 -> thresholdReached;
            case 2 -> nearDespawn || thresholdReached;
            case 3 -> nearDespawn && thresholdReached;
            default -> false;
        };
    }

    public final boolean shouldCreatureCombatNow() {
        for (LivingEntity entity : entries) {
            if (this.canLivingEntitySafe(entity)) {
                return true;
            }
        }
        return false;
    }

    public final boolean shouldCreatureCombatCached() {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        for (LivingEntity entity : entries) {
            if (!MobHeadTextureUtil.matchesEntityPrimaryAlt(entity)
                && MobHeadTextureUtil.resolveDistanceForEntityPrimary(entity) > 3.0E7
                && entity.position().distanceTo(playerPos) < 20.0) {
                return true;
            }
        }
        return false;
    }

    public final void setLivingEntity(LivingEntity entity) {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        if (macro.isFishingMode(FishingMacroFeature.FishingMode.WORM) && macro.getLootShareMode() == 2) {
            SeaCreatureCombatHelper.handleLootShareShareHit(this);
            return;
        }
        this.updateCreatureCombat();
        CombatTargetSnapshot snapshot = concurrentMap.get(entity.getId());
        if (snapshot != null && (snapshot.getActiveCounter() > 0 || snapshot.getLastTriggeredAt() != null)) {
            handleSeaCreatureCombatManager(this, entity, null, 0, null, false, 2, null);
            macro.setText("Removed failures for target " + entity + " due to successful hit");
        }
        if (this.canLivingEntityDirect(entity)) {
            FireVeilController.INSTANCE.stopTask();
            FishingMacroFeature.handleFishingMacroFeature(macro, FishingMacroFeature.MacroState.USING_FLAY_WITH_AXE, null, 2, null);
        }
    }

    public final void setLivingEntityNow(LivingEntity entity) {
        this.updateCreatureCombat();
        if (concurrentMap.get(entity.getId()) == null) {
            handleSeaCreatureCombatManager(this, entity, null, null, null, false, 30, null);
        }
        String label = this.formatText(entity);
        if (label != null && label.endsWith(" Jerry")) {
            FishingMacroFeature.INSTANCE.setText("Dropping unreachable Jerry " + entity);
            this.removeLivingEntity(entity);
            return;
        }
        CombatTargetSnapshot current = MapsKt.getValue(concurrentMap, entity.getId());
        int failures = current.getActiveCounter() + 1;
        if (failures >= 3) {
            Instant ignoreUntil = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(3, DurationUnit.SECONDS));
            handleSeaCreatureCombatManager(this, entity, null, 0, ignoreUntil, false, 2, null);
            FishingMacroFeature.INSTANCE.setText("Ignoring target " + entity + " temporarily due to too many failures (" + failures + ")");
        } else {
            handleSeaCreatureCombatManager(this, entity, null, failures, null, false, 2, null);
            FishingMacroFeature.INSTANCE.setText("Added failure for target " + entity + " (" + failures + ")");
        }
    }

    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        if (!Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), macro)) {
            return;
        }
        if (macro.isPaused() && !macro.isTravelling()) {
            return;
        }
        Packet<?> packet = pre.getPacket();
        if (!(packet instanceof ClientboundHurtAnimationPacket hurtPacket)) {
            return;
        }
        if (MacroLifecycleManager.INSTANCE.hasState() && hurtPacket.id() == MinecraftAccessor.getPlayer().getId()) {
            SeaCreatureCombatHelper.handleIncomingPlayerHurt(this, ITEMS);
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.resetCreatureCombat(true);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        lastTimestamp++;
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        if (!MacroLifecycleManager.INSTANCE.hasState() || !Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), macro)) {
            return;
        }
        this.updateCreatureCombatSafe();
        if ((macro.isPaused() && !macro.isTravelling())
            || macro.getMacroState() == FishingMacroFeature.MacroState.DODGING_THUNDER
            || macro.getMacroState() == FishingMacroFeature.MacroState.CHANGING_ARMOR
            || !SeaCreatureSpotCache.INSTANCE.isSpotCache()) {
            return;
        }
        macro.completeTravel();
        if (MinecraftAccessor.getPlayer().fishing != null) {
            macro.executeFishingMacroNativeSafe();
        }
        AutoBaitTask.INSTANCE.stopTask();
        FishingTrashDropTask.INSTANCE.stopTask();
        RotationController.INSTANCE.stopTask();
        FishingMacroFeature.handleFishingMacroFeature(macro, FishingMacroFeature.MacroState.DODGING_THUNDER, null, 2, null);
        FireVeilController.INSTANCE.stopTask();
    }

    private void updateCreatureCombat() {
        Set<Integer> trackedIds = new LinkedHashSet<>();
        for (LivingEntity entity : entries) {
            trackedIds.add(entity.getId());
        }
        Instant now = System.INSTANCE.now();
        concurrentMap.keySet().removeIf(id -> matchesTrackedSet(trackedIds, id));
        concurrentMap.replaceAll((id, snapshot) -> {
            Instant trigger = snapshot.getLastTriggeredAt();
            return trigger != null && now.compareTo(trigger) >= 0 ? snapshot.withResetFailures() : snapshot;
        });
    }

    public final String formatText(LivingEntity entity) {
        CombatTargetSnapshot snapshot = concurrentMap.get(entity.getId());
        if (snapshot != null && snapshot.getLabel() != null) {
            return snapshot.getLabel();
        }
        return SeaCreatureNameParser.matchesText(entity);
    }

    public final boolean isCreatureCombat() {
        LivingEntity target = this.getLivingEntity();
        if (target == null) {
            return false;
        }
        String name = this.formatText(target);
        if (Objects.equals(name, "Lord Jawbus") || Objects.equals(name, "Jawbus Follower")) {
            return true;
        }
        return target instanceof IronGolem && MobHeadTextureUtil.resolveDistanceForEntityPrimary(target) > 5.0E7;
    }

    public static final CombatTargetSnapshot resolveCombatTargetSnapshot(
        LivingEntity entity,
        String label,
        boolean refreshPosAndAge,
        Integer activeCounter,
        Instant lastTriggeredAt,
        Integer keyId,
        CombatTargetSnapshot existing
    ) {
        Vec3 pos = existing == null || refreshPosAndAge ? entity.position() : existing.getTargetPosition();
        int ticks = existing == null || refreshPosAndAge ? entity.tickCount : existing.getCounter();
        long ts = existing == null || refreshPosAndAge ? lastTimestamp : existing.getLastTimestamp();
        String resolvedLabel = resolveSnapshotLabel(entity, label, refreshPosAndAge, existing);
        int failures = 0;
        if (activeCounter != null) {
            failures = activeCounter;
        } else if (existing != null) {
            failures = existing.getActiveCounter();
        }
        return new CombatTargetSnapshot(pos, ticks, ts, resolvedLabel, failures, lastTriggeredAt);
    }

    private static String resolveSnapshotLabel(
        LivingEntity entity,
        String label,
        boolean refreshPosAndAge,
        CombatTargetSnapshot existing
    ) {
        if (existing == null) {
            return label != null ? label : SeaCreatureNameParser.matchesText(entity);
        }
        if (!refreshPosAndAge) {
            return existing.getLabel();
        }
        if (label != null) {
            return label;
        }
        return existing.getLabel() != null ? existing.getLabel() : SeaCreatureNameParser.matchesText(entity);
    }

    private void handleLivingEntity(LivingEntity entity, String label, Integer activeCounter, Instant until, boolean refresh) {
        concurrentMap.compute(
            entity.getId(),
            (key, existing) -> resolveCombatTargetSnapshot(entity, label, refresh, activeCounter, until, key, existing)
        );
    }

    public static void handleSeaCreatureCombatManager(
        SeaCreatureCombatManager manager,
        LivingEntity entity,
        String label,
        Integer activeCounter,
        Instant until,
        boolean refresh,
        int mask,
        Object marker
    ) {
        String resolvedLabel = (mask & 2) != 0 ? null : label;
        Integer resolvedCounter = (mask & 4) != 0 ? null : activeCounter;
        Instant resolvedUntil = until;
        if ((mask & 8) != 0) {
            CombatTargetSnapshot snapshot = concurrentMap.get(entity.getId());
            resolvedUntil = snapshot != null ? snapshot.getLastTriggeredAt() : null;
        }
        boolean resolvedRefresh = (mask & 16) != 0 || refresh;
        manager.handleLivingEntity(entity, resolvedLabel, resolvedCounter, resolvedUntil, resolvedRefresh);
    }

    public static void handleSeaCreatureCombatManager(SeaCreatureCombatManager manager, boolean fullReset, int mask, Object marker) {
        manager.resetCreatureCombat((mask & 1) == 0 && fullReset);
    }

    public static void handleSeaCreatureCombatManager(
        SeaCreatureCombatManager manager,
        boolean requireFacing,
        boolean sortOnly,
        int mask,
        Object marker
    ) {
        boolean resolvedFacing = (mask & 1) == 0 && requireFacing;
        boolean resolvedSortOnly = (mask & 2) == 0 && sortOnly;
        manager.handleCreatureCombat(resolvedFacing, resolvedSortOnly);
    }

    public final void resetCreatureCombat(boolean fullClear) {
        if (fullClear) {
            entries.clear();
            concurrentMap.clear();
            FishingSpawnTracker.INSTANCE.resetFishingSpawn();
            ITEMS.clear();
        } else {
            this.updateCreatureCombatSafe();
        }
        this.handleCreatureCombat(entries.size());
    }

    public final void updateCreatureCombatNow() {
        handleSeaCreatureCombatManager(this, false, true, 1, null);
        FireVeilController.INSTANCE.stopTask();
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        macro.setActive(false);
        if (this.shouldCreatureCombatNow()) {
            return;
        }
        if (macro.isFishingMode(FishingMacroFeature.FishingMode.BARN)) {
            macro.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.COME_BACK, 250L);
        } else {
            macro.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.POSITION_CENTER, 50L);
        }
        if (macro.isFishingMode(FishingMacroFeature.FishingMode.WORM) && macro.getLootShareMode() == 1) {
            macro.getTrackedSet().clear();
        }
    }

    public final void recordLivingEntity(LivingEntity entity) {
        entries.remove(entity);
        entries.add(0, entity);
        handleSeaCreatureCombatManager(this, entity, null, null, null, false, 30, null);
    }

    public final void removeLivingEntity(LivingEntity entity) {
        entries.remove(entity);
        concurrentMap.remove(entity.getId());
        this.handleCreatureCombat(entries.size());
    }

    public final void handleLivingEntity(LivingEntity entity, long duration) {
        Instant until = KotlinStdlib.instantPlus(System.INSTANCE.now(), duration);
        handleSeaCreatureCombatManager(this, entity, null, 0, until, false, 2, null);
        FishingMacroFeature.INSTANCE.setText("Ignoring target " + entity + " for " + KotlinStdlib.durationToString(duration));
    }

    public final LivingEntity getLivingEntity() {
        return SeaCreatureCombatHelper.selectBestCombatTarget(this);
    }

    public final void handleCreatureCombat(boolean requireFacing, boolean sortOnly) {
        this.updateCreatureCombatSafe();
        if (sortOnly) {
            SeaCreatureCombatHelper.sortEntriesByPlayerDistance(entries);
            return;
        }
        SeaCreatureCombatHelper.scanAndTrackNearbyTargets(this, requireFacing);
        SeaCreatureCombatHelper.sortEntriesByPlayerDistance(entries);
        this.handleCreatureCombat(entries.size());
    }

    public final boolean canPosition(Vec3 center, boolean closeCheck) {
        return SeaCreatureCombatHelper.scanPositionForTargets(this, center, closeCheck);
    }

    public final boolean isCreatureCombatNow() {
        handleSeaCreatureCombatManager(this, false, true, 1, null);
        if (this.getLivingEntity() == null) {
            return false;
        }
        FishingMacroFeature macro = FishingMacroFeature.INSTANCE;
        if (macro.isFishingMode(FishingMacroFeature.FishingMode.BARN)) {
            macro.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.FALL_DOWN, 250L);
            return true;
        }
        if (macro.isFishingMode(FishingMacroFeature.FishingMode.WORM)) {
            macro.setActive(true);
            if (macro.getLootShareMode() == 1 && !this.shouldCreatureCombatDirect()) {
                return false;
            }
        }
        FishingMacroFeature.handleFishingMacroFeature(macro, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
        return true;
    }

    public final boolean isLivingEntity(LivingEntity entity, String reason, String explicitLabel) {
        String resolvedLabel = explicitLabel != null ? explicitLabel : SeaCreatureNameParser.matchesText(entity);
        LivingEntity existing = findTrackedEntity(entity);
        if (existing == null) {
            entries.add(entity);
            handleSeaCreatureCombatManager(this, entity, resolvedLabel, null, null, false, 28, null);
            this.handleCreatureCombat(entries.size());
            FishingMacroFeature.INSTANCE.setText("Added target (" + reason + "): " + entity);
            return true;
        }
        if (!MobHeadTextureUtil.matchesEntityAlt(existing) && MobHeadTextureUtil.matchesEntityAlt(entity)) {
            CombatTargetSnapshot prev = concurrentMap.remove(existing.getId());
            entries.remove(existing);
            entries.add(entity);
            Integer prevFailures = prev != null ? prev.getActiveCounter() : null;
            Instant prevUntil = prev != null ? prev.getLastTriggeredAt() : null;
            handleSeaCreatureCombatManager(INSTANCE, entity, resolvedLabel, prevFailures, prevUntil, false, 16, null);
            this.handleCreatureCombat(entries.size());
            FishingMacroFeature.INSTANCE.setText("Updated target reference (" + reason + "): " + entity);
            return true;
        }
        handleSeaCreatureCombatManager(INSTANCE, existing, resolvedLabel, null, null, false, 28, null);
        return false;
    }

    private static LivingEntity findTrackedEntity(LivingEntity target) {
        for (LivingEntity item : entries) {
            if (Objects.equals(item, target)) {
                return item;
            }
        }
        return null;
    }

    public static final boolean canIntRef(IntRef killsRef, List<LivingEntity> nextSegments, LivingEntity entity) {
        int age = INSTANCE.resolveLivingEntity(entity);
        LivingEntity nextCandidate = INSTANCE.resolveLivingEntityNow(entity);
        return SeaCreatureCombatHelper.evaluatePurgeCandidate(INSTANCE, killsRef, nextSegments, entity, age, nextCandidate);
    }

    private void updateCreatureCombatSafe() {
        IntRef killsRef = new IntRef();
        List<LivingEntity> nextSegments = new ArrayList<>();
        entries.removeIf(entity -> canIntRef(killsRef, nextSegments, entity));
        for (LivingEntity next : nextSegments) {
            canSeaCreatureCombatManagerAlt(INSTANCE, next, "next segment", null, 4, null);
        }
        if (killsRef.element > 0) {
            FishingMacroFeature.INSTANCE.setFishingMacroNow(killsRef.element);
        }
        this.updateCreatureCombat();
        this.handleCreatureCombat(entries.size());
    }

    private LivingEntity resolveLivingEntityNow(LivingEntity entity) {
        CombatTargetSnapshot snapshot = concurrentMap.get(entity.getId());
        return SeaCreatureCombatHelper.findNextSplitSegment(entity, snapshot, this.resolveLivingEntity(entity));
    }

    private int resolveLivingEntity(LivingEntity entity) {
        if (!MobHeadTextureUtil.matchesEntityPrimaryAlt(entity)) {
            return entity.tickCount;
        }
        CombatTargetSnapshot snapshot = concurrentMap.get(entity.getId());
        if (snapshot == null) {
            return entity.tickCount;
        }
        return snapshot.getCounter() + (int) RangesKt.coerceAtMost(lastTimestamp - snapshot.getLastTimestamp(), Integer.MAX_VALUE);
    }

    private boolean hasTemporaryIgnore(LivingEntity entity) {
        CombatTargetSnapshot snapshot = concurrentMap.get(entity.getId());
        Instant until = snapshot != null ? snapshot.getLastTriggeredAt() : null;
        return until != null && System.INSTANCE.now().compareTo(until) < 0;
    }

    public final boolean isLivingEntity(LivingEntity entity) {
        return SeaCreatureTargetFilter.isInvisibleUnresolvedMob(entity, this.formatText(entity));
    }

    public final boolean isLivingEntitySafe(LivingEntity entity) {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.LOTUS_ATOLL && entity instanceof TropicalFish;
    }

    public final boolean isLivingEntityFast(LivingEntity entity) {
        return SeaCreatureTargetFilter.isBlackHoleOrGalateaWeakenTarget(entity, this.formatText(entity));
    }

    public final boolean canLivingEntityNow(LivingEntity entity) {
        return SeaCreatureTargetFilter.canWitherImpactTarget(entity, this.formatText(entity));
    }

    public final boolean canCreatureCombat(float pitch) {
        return SeaCreatureTargetFilter.isLiquidBelowAtPitch(pitch);
    }

    public final boolean canLivingEntity(LivingEntity entity, String label) {
        return SeaCreatureTargetFilter.isSquidVariant(entity, label);
    }

    public final boolean canLivingEntity(LivingEntity entity, String label, boolean allowZeroRotRemotePlayer) {
        return SeaCreatureTargetFilter.canTargetEntity(entity, label, allowZeroRotRemotePlayer);
    }

    public final boolean canLivingEntitySafe(LivingEntity entity) {
        if (MobHeadTextureUtil.matchesEntityPrimaryAlt(entity)
            || this.isLivingEntity(entity)
            || this.hasTemporaryIgnore(entity)) {
            return false;
        }
        CombatTargetSnapshot snapshot = concurrentMap.get(entity.getId());
        String label = snapshot != null ? snapshot.getLabel() : null;
        return !BlackHoleTracker.INSTANCE.isReadyToCaptureInActiveBlackHole(entity, label);
    }

    public final boolean canLivingEntityDirect(LivingEntity entity) {
        return SeaCreatureTargetFilter.canUseFlayFromDistance(entity, this.formatText(entity));
    }

    public static final boolean matchesStrider(Strider strider) {
        return !MobHeadTextureUtil.matchesEntityPrimaryAlt(strider)
            && !entries.contains(strider)
            && (strider.tickCount < 10
                || FishingEntityHelper.isSuffocatingInBlocksDefault(FishingEntityHelper.INSTANCE, strider, 0.0, 2, null));
    }

    public static final boolean computeLivingEntity(boolean requireFacing, LivingEntity entity) {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        if (entity.position().distanceTo(playerPos) >= 8.0) {
            return false;
        }
        if (!canSeaCreatureCombatManager(INSTANCE, entity, null, false, 6, null)
            || SeaCreatureTargetFilter.isNearOtherPlayerHook(entity)) {
            return false;
        }
        return (requireFacing && SeaCreatureTargetFilter.isFacingPlayerWithin45Deg(entity))
            || canSeaCreatureCombatManagerAlt(INSTANCE, playerPos, false, 2, null);
    }

    public static final boolean canLivingEntityAlt(int minTicks, LivingEntity entity) {
        return !canSeaCreatureCombatManager(INSTANCE, entity, null, 2, null)
            && entity.tickCount >= minTicks
            && canSeaCreatureCombatManager(INSTANCE, entity, null, false, 6, null)
            && !SeaCreatureTargetFilter.isNearOtherPlayerHook(entity);
    }

    public static boolean canSeaCreatureCombatManager(
        SeaCreatureCombatManager manager,
        LivingEntity entity,
        String label,
        int mask,
        Object marker
    ) {
        return manager.canLivingEntity(entity, (mask & 2) != 0 ? null : label);
    }

    public static boolean canSeaCreatureCombatManager(
        SeaCreatureCombatManager manager,
        LivingEntity entity,
        String label,
        boolean allowZeroRot,
        int mask,
        Object marker
    ) {
        String resolvedLabel = (mask & 2) != 0 ? null : label;
        boolean resolvedAllowZeroRot = (mask & 4) == 0 && allowZeroRot;
        return manager.canLivingEntity(entity, resolvedLabel, resolvedAllowZeroRot);
    }

    public static boolean canSeaCreatureCombatManagerAlt(
        SeaCreatureCombatManager manager,
        Vec3 center,
        boolean closeCheck,
        int mask,
        Object marker
    ) {
        return manager.canPosition(center, (mask & 2) == 0 && closeCheck);
    }

    public static boolean canSeaCreatureCombatManagerAlt(
        SeaCreatureCombatManager manager,
        LivingEntity entity,
        String reason,
        String explicitLabel,
        int mask,
        Object marker
    ) {
        return manager.isLivingEntity(entity, reason, (mask & 4) != 0 ? null : explicitLabel);
    }

    public record CombatTargetSnapshot(
        Vec3 targetPosition,
        int counter,
        long lastTimestamp,
        String label,
        int activeCounter,
        Instant lastTriggeredAt
    ) {
        public CombatTargetSnapshot(
            Vec3 vec,
            int ticks,
            long ts,
            String label,
            int failures,
            Instant until,
            int mask,
            DefaultConstructorMarker marker
        ) {
            this(vec, ticks, ts, label, (mask & 16) != 0 ? 0 : failures, (mask & 32) != 0 ? null : until);
        }

        public CombatTargetSnapshot(Vec3 vec, int ticks, long ts, String label) {
            this(vec, ticks, ts, label, 0, null);
        }

        public Vec3 getTargetPosition() {
            return this.targetPosition;
        }

        public int getCounter() {
            return this.counter;
        }

        public long getLastTimestamp() {
            return this.lastTimestamp;
        }

        public String getLabel() {
            return this.label;
        }

        public int getActiveCounter() {
            return this.activeCounter;
        }

        public Instant getLastTriggeredAt() {
            return this.lastTriggeredAt;
        }

        public CombatTargetSnapshot withResetFailures() {
            return new CombatTargetSnapshot(this.targetPosition, this.counter, this.lastTimestamp, this.label, 0, null);
        }
    }
}
