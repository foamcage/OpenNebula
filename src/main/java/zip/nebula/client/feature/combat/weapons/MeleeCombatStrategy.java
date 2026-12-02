package zip.nebula.client.feature.combat.weapons;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.melee.MeleeHitTracker;
import zip.nebula.client.feature.combat.weapons.melee.MeleeSpotEvaluator;
import zip.nebula.client.feature.combat.weapons.melee.MeleeStateHelper;
import zip.nebula.client.feature.hunting.MobMotionTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.math.JitterRandomizer;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;

public final class MeleeCombatStrategy extends CombatStrategy {

    public static final MeleeCombatStrategy.Companion COMPANION;
    public static final int COUNT = 8;
    public static final IntRange INDEX_RANGE = new IntRange(40, 60);
    public static final IntRange PRIMARY_INDEX_RANGE = new IntRange(8, 12);
    public static final IntRange SECONDARY_INDEX_RANGE = new IntRange(8, 20);
    public static final IntRange ALTERNATE_INDEX_RANGE = new IntRange(4, 9);
    public static final IntRange FALLBACK_INDEX_RANGE = new IntRange(4, 7);
    public static final Set<Class<?>> itemSet;
    public static boolean extendedEnabled;
    public static int boundedCount;

    static {
        if (getBoundedCount() != 0) {
            setBoundedCount(42);
        }
        COMPANION = new MeleeCombatStrategy.Companion(null);
        Class<?>[] airborneClasses = new Class<?>[] {
            Bat.class, Bee.class, Blaze.class, Ghast.class, Phantom.class,
            Vex.class, Allay.class, Breeze.class, WitherBoss.class, RemotePlayer.class
        };
        itemSet = SetsKt.setOf(airborneClasses);
    }

    public final MeleeCombatStrategy.MeleeWeaponSettings nestedState;
    public final InputController.CpsClicker primaryNestedState;
    public final CooldownTimer cooldownTimer;
    public LivingEntity targetEntity;
    public MobMotionTracker clientClass;
    public final MeleeHitTracker primaryClientClass;
    public final JitterRandomizer secondaryClientClass;
    public final MeleeBandEvaluator oOnQ;
    public final Function1 transformCallback;
    public final Function1 primaryTransformCallback;
    public final Function1 secondaryTransformCallback;
    public final MeleeMovementPlanner alternateClientClass;
    public final MeleeJumpAttackPlanner meleeCombat;
    public MeleeCombatStrategy.Mode secondaryNestedState;
    public int count;
    public MeleeCombatStrategy.Mode alternateNestedState;
    public boolean enabled;
    public WalkPathExecutor.Controls stateValue;
    public long timestamp;
    public boolean primaryEnabled;
    public int primaryCount;
    public int secondaryCount;
    public MeleeBandEvaluator.PositionEntry fallbackNestedState;
    public int alternateCount;
    public int fallbackCount;
    public Vec3 position;
    public int extendedCount;
    public boolean secondaryEnabled;
    public boolean alternateEnabled;
    public MobMotionTracker.MotionState extendedNestedState;
    public int internalCount;
    public int directCount;
    public int cachedCount;
    public int resolvedCount;
    public int checkedCount;
    public String text;
    public EntityAim fallbackClientClass;
    public boolean fallbackEnabled;
    public int filteredCount;
    public List items;
    public int normalizedCount;

    public MeleeCombatStrategy() {
        this(null, 1, null);
    }

    public MeleeCombatStrategy(MeleeCombatStrategy.MeleeWeaponSettings meleeWeaponSettings, int idx, DefaultConstructorMarker defaultMarker) {
        this((idx & 1) != 0
            ? new MeleeCombatStrategy.MeleeWeaponSettings(false, 0.0, null, null, null, false, false, null, false, 511, null)
            : meleeWeaponSettings
        );
    }

    public MeleeCombatStrategy(MeleeCombatStrategy.MeleeWeaponSettings nestedState2) {
        this.nestedState = nestedState2;
        this.primaryNestedState = new InputController.CpsClicker(7, 10);
        this.cooldownTimer = new CooldownTimer(DurationKt.toDuration(120, DurationUnit.SECONDS));
        this.primaryClientClass = new MeleeHitTracker();
        this.secondaryClientClass = new JitterRandomizer();
        this.oOnQ = new MeleeBandEvaluator();
        this.transformCallback = entity -> MeleeCombatStrategy.isMeleeStrategyPrimary(this, (Entity) entity);
        this.primaryTransformCallback = entity -> MeleeCombatStrategy.isMeleeStrategyAlt(this, (Entity) entity);
        this.secondaryTransformCallback = vec -> MeleeCombatStrategy.hasMeleeStrategy(this, (Vec3) vec);
        this.alternateClientClass = new MeleeMovementPlanner(this.secondaryTransformCallback, () -> MeleeCombatStrategy.resolveCount(this));
        this.meleeCombat = new MeleeJumpAttackPlanner(this.transformCallback, this.secondaryTransformCallback);
        this.timestamp = -4611686018427387904L;
        this.secondaryCount = this.secondaryClientClass.nextIntInRange(PRIMARY_INDEX_RANGE);
        this.directCount = RangesKt.random(INDEX_RANGE, Random.Default);
        this.checkedCount = this.secondaryClientClass.nextIntInRange(FALLBACK_INDEX_RANGE);
        this.text = "";
        this.items = CollectionsKt.emptyList();
    }

    public static final void setExtendedEnabled(boolean flag) {
        extendedEnabled = flag;
    }

    public static final boolean isExtendedEnabled() {
        return extendedEnabled;
    }

    public static void setBoundedCount(int idx) {
        boundedCount = idx;
    }

    public static int getBoundedCount() {
        return boundedCount;
    }

    public static final boolean isTargetEntity(LivingEntity livingEntity, Vec3 vec) {
        return WorldUtils.horizontalDistance(vec, livingEntity.position()) >= 0.75;
    }

    public static final boolean hasMeleeStrategy(MeleeCombatStrategy strategy, Vec3 vec) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return !strategy.isPosition(vec, player != null ? player.position() : null);
    }

    public static final boolean isMeleeStrategy(MeleeCombatStrategy strategy, Vec3 vec) {
        return !strategy.isPositionBlacklisted(vec) && (Boolean) strategy.secondaryTransformCallback.invoke(vec);
    }

    public static final boolean isState(MeleeSpotEvaluator.StandPositionContext context, Vec3 vec) {
        return context.isPositionPrimary(vec);
    }

    public static final boolean isStatePrimary(MeleeSpotEvaluator.StandPositionContext context, Vec3 vec) {
        return context.isPosition(vec);
    }

    public static boolean invokeWithDefaults(MeleeCombatStrategy strategy, LivingEntity entity, double reach, Vec3 baseVec, int mask, Object marker) {
        return strategy.isTargetEntity(entity, reach, (mask & 2) != 0 ? strategy.resolvePositionAlt(entity) : baseVec);
    }

    public static boolean invokeWithDefaults(MeleeCombatStrategy strategy, Vec3 candidate, Vec3 playerPos, int mask, Object marker) {
        return strategy.isPosition(candidate, (mask & 2) != 0 ? null : playerPos);
    }

    public static List invokeWithDefaults(
        MeleeCombatStrategy strategy, LivingEntity entity, CombatTarget target, Vec3 anchor,
        MeleeMovementPlanner.DistanceBand band, double reach, double eyeOffset, int mask, Object marker
    ) {
        return strategy.resolveItems(entity, target, anchor, band, reach, (mask & 32) != 0 ? 0.0 : eyeOffset);
    }

    public static MeleeMovementPlanner.DistanceBand invokeWithDefaults(
        MeleeCombatStrategy strategy, LivingEntity entity, double reach, boolean tanky, boolean fleeing, double eyeOffset, int mask, Object marker
    ) {
        return strategy.resolveTargetEntity(entity, reach, tanky, fleeing, (mask & 16) != 0 ? 0.0 : eyeOffset);
    }

    public static boolean valueWithDefaults(
        MeleeCombatStrategy strategy, CombatTarget target, Vec3 standPos, double reach, double eyeHeight, int mask, Object marker
    ) {
        return strategy.isCombatTarget(target, standPos, reach, (mask & 4) != 0 ? MinecraftAccessor.getPlayer().getEyeHeight() : eyeHeight);
    }

    public static final boolean isMeleeStrategyAlt(MeleeCombatStrategy strategy, Entity entity) {
        return (Boolean) strategy.nestedState.getHitsInTheWay().invoke(entity) || strategy.isEntity(entity);
    }

    public static final boolean isMeleeStrategyPrimary(MeleeCombatStrategy strategy, Entity entity) {
        return strategy.isEntity(entity);
    }

    public static final boolean isMeleeStrategy(MeleeCombatStrategy strategy, CombatTarget combatTarget, LivingEntity entity) {
        return strategy.isEntity(entity) && !combatTarget.matchesEntity(entity);
    }

    public static final boolean isMeleeStrategy(MeleeCombatStrategy strategy, CombatTarget combatTarget, Vec3 standPos, double reach) {
        return strategy.isCombatTargetPrimary(combatTarget, standPos, reach);
    }

    public static final boolean isMeleeStrategyAlt(MeleeCombatStrategy strategy, LivingEntity target, double reach, Vec3 basePos) {
        return strategy.isTargetEntity(target, reach, basePos);
    }

    public static final void processEnabled(
        boolean inExtendedReach, boolean elevated, MeleeBandEvaluator.PositionEntry entry,
        MeleeCombatStrategy strategy, Vec3 goalPos, FireVeilController.CombatSettings settings, double horizDist
    ) {
        MeleeStateHelper.handleArrival(inExtendedReach, elevated, entry, strategy, goalPos, settings, horizDist);
    }

    public static final Unit resolveMeleeStrategy(
        MeleeCombatStrategy strategy, Vec3 goalPos, CombatTarget target, double reach,
        double horizDist, FireVeilController.CombatSettings settings, String reason
    ) {
        MeleeStateHelper.handlePathFailure(strategy, goalPos, target, reach, horizDist, settings, reason);
        return Unit.INSTANCE;
    }

    public static final Vec3 resolvePositionAlt(MeleeCombatStrategy strategy, Vec3 vec) {
        return strategy.resolveStandPosition(vec);
    }

    public static final Vec3 resolvePositionExtra(MeleeSpotEvaluator.StandPositionContext context, Vec3 vec) {
        return context.resolvePosition(vec);
    }

    public static final Vec3 resolvePositionSecondary(MeleeCombatStrategy strategy, LivingEntity livingEntity) {
        return strategy.resolvePositionAlt(livingEntity);
    }

    public static final Vec3 resolvePositionSecondary(LivingEntity livingEntity) {
        return livingEntity.position();
    }

    public static final Vec3 createPosition(double stepAngle, double phase, LivingEntity entity, double radius, Vec3 baseVec, int sector) {
        double angle = stepAngle * (double) sector + phase;
        return new Vec3(entity.position().x + radius * Math.cos(angle), baseVec.y, entity.position().z + radius * Math.sin(angle));
    }

    public static final int resolveCount(MeleeCombatStrategy strategy) {
        return strategy.secondaryClientClass.nextIntInRange(SECONDARY_INDEX_RANGE);
    }

    public static final boolean isTargetEntity(LivingEntity current, CombatTarget target, LocalPlayer player, LivingEntity candidate) {
        return candidate != current
            && Objects.equals(candidate.getClass(), current.getClass())
            && !target.matchesEntity(candidate)
            && candidate.isAlive()
            && !candidate.isInvisible()
            && candidate.tickCount >= 10
            && (!(candidate instanceof RemotePlayer) || !MobHeadTextureUtil.matchesPlayerPrimary((Player) candidate))
            && Math.abs(candidate.getY() - player.getY()) < 4.0;
    }

    public final MeleeCombatStrategy.MeleeWeaponSettings getNestedState() {
        return this.nestedState;
    }

    public final List resolveItems(LivingEntity livingEntity) {
        return MeleeSpotEvaluator.buildBandDebugLines(this, livingEntity);
    }

    public final Vec3 resolvePosition(LivingEntity livingEntity, double desiredDist, double reach, CombatTarget combatTarget) {
        return MeleeSpotEvaluator.findBestOrbitStandPosition(this, livingEntity, desiredDist, reach, combatTarget);
    }

    @Override
    public void renderDebugOverlay(Render3DEvent render3DEvent) {
        MeleeStateHelper.renderDebugOverlay(this, render3DEvent);
    }

    @Override
    public void beginEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
        MeleeCombatStrategyTasks.beginEngagement(this, combatTarget, combatSettings);
    }

    @Override
    public boolean tickEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
        return MeleeCombatStrategyTasks.tickEngagement(this, combatTarget, combatSettings);
    }

    @Override
    public void resetStrategy() {
        this.primaryNestedState.reset();
        this.items = CollectionsKt.emptyList();
        this.processTarget();
        this.targetEntity = null;
    }

    public final MeleeMovementPlanner.DistanceBand resolveDistanceBand(
        LivingEntity target, double reach, boolean tanky, boolean fleeing, double eyeOffset
    ) {
        return resolveTargetEntity(target, reach, tanky, fleeing, eyeOffset);
    }

    public final Vec3 resolveDropStandPosition(Vec3 probe) {
        return resolvePosition(probe);
    }

    public final boolean canHitFromHeight(CombatTarget combatTarget, Vec3 standPos, double reach, double eyeHeight) {
        return isCombatTarget(combatTarget, standPos, reach, eyeHeight);
    }

    public final boolean canHitAtJumpPeak(CombatTarget combatTarget, Vec3 standPos, double reach) {
        return isCombatTargetPrimary(combatTarget, standPos, reach);
    }

    boolean isCombatTarget(CombatTarget combatTarget, Vec3 standPos, double reach) {
        return MeleeStateHelper.canReachTarget(this, combatTarget, standPos, reach);
    }

    boolean isCombatTargetPrimary(CombatTarget combatTarget, Vec3 standPos, double reach) {
        double peakJumpOffset = MobHeadTextureUtil.resolveDistanceForPlayer(MinecraftAccessor.getPlayer()) + 1.0;
        return isCombatTarget(combatTarget, standPos.add(0.0, peakJumpOffset, 0.0), reach, 1.62);
    }

    boolean isCombatTarget(CombatTarget combatTarget, Vec3 standPos, double reach, double eyeHeight) {
        return MeleeStateHelper.canHitFromEyeHeight(this, combatTarget, standPos, reach, eyeHeight);
    }

    boolean isState(WalkPathExecutor.Controls controls, Vec3 goalPos, boolean allowDeepDrop) {
        return MeleeSpotEvaluator.isControlsPathSafe(this, controls, goalPos, allowDeepDrop);
    }

    void processTarget() {
        MeleeStateHelper.resetEngagementState(this);
    }

    void processTargetPrimary() {
        this.alternateClientClass.reset();
        this.secondaryNestedState = null;
        this.count = 0;
        this.primaryCount = 0;
        this.primaryEnabled = false;
    }

    void processTargetSecondary() {
        MeleeStateHelper.releaseMovementOverrides(this);
    }

    void processTargetAlt(WalkPathExecutor.Controls controls) {
        controls.processTarget();
        this.enabled = true;
        this.stateValue = controls;
    }

    void processTarget(WalkPathExecutor.Controls controls, LivingEntity target, FireVeilController.CombatSettings settings) {
        MeleeStateHelper.applyJumpControls(this, controls, target, settings);
    }

    void processTargetAlt(MeleeCombatStrategy.Mode nextMode, String reason, double horizDist) {
        MeleeStateHelper.transitionMode(this, nextMode, reason, horizDist);
    }

    void processNone(MeleeCombatStrategy.Mode mode, double horizDist) {
        MeleeStateHelper.logModeIfChanged(this, mode, horizDist);
    }

    void processTarget(MobMotionTracker tracker) {
        MeleeStateHelper.logMotionStateChange(this, tracker);
    }

    boolean isTargetEntityAlt(LivingEntity target, boolean allowShallowLiquid) {
        return MeleeStateHelper.isSubmergedBelowTarget(target, allowShallowLiquid);
    }

    List resolveItems(Vec3 center, CombatTarget combatTarget) {
        return MeleeSpotEvaluator.collectNearbyMobPositions(this, center, combatTarget);
    }

    WalkPathExecutor.Controls resolveTargetEntity(LivingEntity target, MobMotionTracker tracker) {
        return MeleeStateHelper.computeChargeControls(this, target, tracker);
    }

    WalkPathExecutor.Controls resolveTargetEntity(LivingEntity current, CombatTarget target, double reach, Function0 nextSupplier) {
        return MeleeSpotEvaluator.computeNextTargetControls(this, current, target, reach, nextSupplier);
    }

    LivingEntity resolveTargetEntityAlt(LivingEntity currentTarget, CombatTarget combatTarget) {
        return MeleeSpotEvaluator.findNearestChainTarget(this, currentTarget, combatTarget);
    }

    boolean isPosition(Vec3 candidate, Vec3 playerPos) {
        return MeleeSpotEvaluator.isPointInRestrictedRegion(this.items, candidate, playerPos);
    }

    boolean isStateAlt(SpatialRegion region, Vec3 pos) {
        return MeleeSpotEvaluator.regionTouchesFootprint(region, pos);
    }

    boolean isTargetEntity(LivingEntity target) {
        return MeleeStateHelper.isAirborneTypeOrRemotePlayer(target);
    }

    boolean isTargetEntity(LivingEntity target, double reach, Vec3 groundBase) {
        return (isTargetEntity(target) || this.normalizedCount >= 15) && target.getY() - (groundBase.y + 1.62) > reach;
    }

    boolean isEntity(Entity entity) {
        return MeleeStateHelper.isAttackableMob(entity);
    }

    boolean isEntity(Entity entity, CombatTarget combatTarget, Vec3 eyePos, double reach, Rotation rotation) {
        return MeleeStateHelper.isBlockingEntityInLine(this, entity, combatTarget, eyePos, reach, rotation);
    }

    Vec3 resolvePosition(Vec3 probe) {
        Vec3 belowGround = MobHeadTextureUtil.transformVec(probe);
        double drop = probe.y - belowGround.y;
        return drop >= 2.0 && drop <= 5.0 ? resolveStandPosition(belowGround) : null;
    }

    Vec3 resolvePositionAlt(LivingEntity target) {
        return isTargetEntity(target) && !target.isInLiquid()
            ? MobHeadTextureUtil.transformVec(target.position())
            : MobHeadTextureUtil.resolveVecForEntity(target);
    }

    Vec3 resolvePositionPrimary(LivingEntity target) {
        return target.position().add(0.0, (double) target.getBbHeight() / 2.0, 0.0);
    }

    MeleeMovementPlanner.DistanceBand resolveTargetEntity(
        LivingEntity target, double reach, boolean tanky, boolean fleeing, double eyeOffset
    ) {
        return MeleeStateHelper.resolveDistanceBandForTarget(this, target, reach, tanky, fleeing, eyeOffset);
    }

    MeleeMovementPlanner.DistanceBand computeTargetEntity(
        LivingEntity target, double reach, boolean tanky, boolean fleeing, boolean backUp, double eyeY
    ) {
        return MeleeSpotEvaluator.computeDistanceBand(this, target, reach, tanky, fleeing, backUp, eyeY);
    }

    MeleeBandEvaluator.PositionEntry resolveTargetEntity(
        LivingEntity target, CombatTarget combatTarget, MobMotionTracker tracker, double reach, boolean tanky, boolean fleeing, double eyeOffset
    ) {
        return MeleeSpotEvaluator.selectBestBandSpot(this, target, combatTarget, tracker, reach, tanky, fleeing, eyeOffset);
    }

    List resolveItems(
        LivingEntity target, CombatTarget combatTarget, Vec3 anchor, MeleeMovementPlanner.DistanceBand band, double reach, double eyeOffset
    ) {
        return MeleeSpotEvaluator.generateRingCandidates(this, target, combatTarget, anchor, band, reach, eyeOffset);
    }

    public enum Mode {
        TRAVEL,
        FOOTWORK,
        JUMP,
        SWIM,
        WAIT;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class Companion {

        public Companion() {
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public final void applyEnabled(boolean flag) {
            MeleeCombatStrategy.setExtendedEnabled(flag);
        }

        public final boolean isState() {
            return MeleeCombatStrategy.isExtendedEnabled();
        }
    }

    public static final class MeleeWeaponSettings {

        public final boolean useGemstoneGauntletAbility;
        public final double optimalRange;
        public final Function0 backUp;
        public final Function0 sneakNear;
        public final Function0 usePredictedLookVec;
        public final boolean useRightClick;
        public final boolean useLeftClick;
        public final Function1 hitsInTheWay;
        public final boolean farEnd;

        public MeleeWeaponSettings() {
            this(false, 0.0, null, null, null, false, false, null, false, 511, null);
        }

        public MeleeWeaponSettings(
            boolean useGemstoneGauntletAbility, double optimalRange, Function0 backUp, Function0 sneakNear,
            Function0 usePredictedLookVec, boolean useRightClick, boolean useLeftClick, Function1 hitsInTheWay, boolean farEnd
        ) {
            super();
            this.useGemstoneGauntletAbility = useGemstoneGauntletAbility;
            this.optimalRange = optimalRange;
            this.backUp = backUp;
            this.sneakNear = sneakNear;
            this.usePredictedLookVec = usePredictedLookVec;
            this.useRightClick = useRightClick;
            this.useLeftClick = useLeftClick;
            this.hitsInTheWay = hitsInTheWay;
            this.farEnd = farEnd;
        }

        public MeleeWeaponSettings(
            boolean gauntletFlag, double optimalRangeVal, Function0 backUpFn, Function0 sneakNearFn,
            Function0 predictedLookFn, boolean rightClickFlag, boolean leftClickFlag, Function1 hitsFilter,
            boolean farEndFlag, int mask, DefaultConstructorMarker defaultMarker
        ) {
            this(
                (mask & 1) == 0 && gauntletFlag,
                resolveRange(mask, optimalRangeVal),
                resolveFn0(mask, 4, backUpFn, MeleeWeaponSettings::isStateSecondary),
                resolveFn0(mask, 8, sneakNearFn, MeleeWeaponSettings::isState),
                resolveFn0(mask, 16, predictedLookFn, MeleeWeaponSettings::isStatePrimary),
                (mask & 32) == 0 && rightClickFlag,
                (mask & 64) != 0 || leftClickFlag,
                resolveHitsFilter(mask, hitsFilter),
                (mask & 256) == 0 && farEndFlag
            );
        }

        public MeleeWeaponSettings(double optimalRangeVal, Function0 backUpFn, Function0 sneakNearFn, Function1 hitsFilter) {
            this(false, optimalRangeVal, backUpFn, sneakNearFn, null, false, false, hitsFilter, false, 369, null);
        }

        public MeleeWeaponSettings(double optimalRangeVal) {
            this(false, optimalRangeVal, null, null, null, false, false, null, false, 509, null);
        }

        public MeleeWeaponSettings(boolean rightClickFlag, boolean leftClickFlag) {
            this(false, 0.0, null, null, null, rightClickFlag, leftClickFlag, null, false, 415, null);
        }

        public MeleeWeaponSettings(Function0 backUpFn, Function0 sneakNearFn, boolean leftClickFlag) {
            this(false, 0.0, backUpFn, sneakNearFn, null, false, leftClickFlag, null, false, 435, null);
        }

        public MeleeWeaponSettings(Function0 backUpFn, Function1 hitsFilter, boolean farEndFlag) {
            this(false, 0.0, backUpFn, null, null, false, false, hitsFilter, farEndFlag, 123, null);
        }

        public MeleeWeaponSettings(double optimalRangeVal, Function0 sneakNearFn, Function0 predictedLookFn) {
            this(false, optimalRangeVal, null, sneakNearFn, predictedLookFn, false, false, null, false, 485, null);
        }

        public MeleeWeaponSettings(double optimalRangeVal, Function0 sneakNearFn) {
            this(false, optimalRangeVal, null, sneakNearFn, null, false, false, null, false, 501, null);
        }

        private static double resolveRange(int mask, double given) {
            return (mask & 2) != 0 ? 2.0 : given;
        }

        private static Function0 resolveFn0(int mask, int bit, Function0 given, Function0 fallback) {
            return (mask & bit) != 0 ? fallback : given;
        }

        private static Function1 resolveHitsFilter(int mask, Function1 given) {
            return (mask & 128) != 0 ? entity -> MeleeWeaponSettings.isEntity((Entity) entity) : given;
        }

        public static final boolean isState() {
            return true;
        }

        public static final boolean isStatePrimary() {
            return true;
        }

        public static final boolean isStateSecondary() {
            return true;
        }

        public static final boolean isEntity(Entity entity) {
            return false;
        }

        public final boolean isUseGemstoneGauntletAbility() {
            return this.useGemstoneGauntletAbility;
        }

        public final double getOptimalRange() {
            return this.optimalRange;
        }

        public final Function0 getBackUp() {
            return this.backUp;
        }

        public final Function0 getSneakNear() {
            return this.sneakNear;
        }

        public final Function0 getUsePredictedLookVec() {
            return this.usePredictedLookVec;
        }

        public final boolean isUseRightClick() {
            return this.useRightClick;
        }

        public final boolean isUseLeftClick() {
            return this.useLeftClick;
        }

        public final Function1 getHitsInTheWay() {
            return this.hitsInTheWay;
        }

        public final boolean isFarEnd() {
            return this.farEnd;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof MeleeCombatStrategy.MeleeWeaponSettings that)) {
                return false;
            }
            return this.useGemstoneGauntletAbility == that.useGemstoneGauntletAbility
                && Double.compare(this.optimalRange, that.optimalRange) == 0
                && Objects.equals(this.backUp, that.backUp)
                && Objects.equals(this.sneakNear, that.sneakNear)
                && Objects.equals(this.usePredictedLookVec, that.usePredictedLookVec)
                && this.useRightClick == that.useRightClick
                && this.useLeftClick == that.useLeftClick
                && Objects.equals(this.hitsInTheWay, that.hitsInTheWay)
                && this.farEnd == that.farEnd;
        }

        @Override
        public int hashCode() {
            int hash = Boolean.hashCode(this.useGemstoneGauntletAbility);
            hash = hash * 31 + Double.hashCode(this.optimalRange);
            hash = hash * 31 + this.backUp.hashCode();
            hash = hash * 31 + this.sneakNear.hashCode();
            hash = hash * 31 + this.usePredictedLookVec.hashCode();
            hash = hash * 31 + Boolean.hashCode(this.useRightClick);
            hash = hash * 31 + Boolean.hashCode(this.useLeftClick);
            hash = hash * 31 + this.hitsInTheWay.hashCode();
            return hash * 31 + Boolean.hashCode(this.farEnd);
        }

        @Override
        public String toString() {
            return "MeleeWeaponSettings(useGemstoneGauntletAbility=" + this.useGemstoneGauntletAbility
                + ", optimalRange=" + this.optimalRange
                + ", backUp=" + this.backUp
                + ", sneakNear=" + this.sneakNear
                + ", usePredictedLookVec=" + this.usePredictedLookVec
                + ", useRightClick=" + this.useRightClick
                + ", useLeftClick=" + this.useLeftClick
                + ", hitsInTheWay=" + this.hitsInTheWay
                + ", farEnd=" + this.farEnd + ")";
        }
    }
}
