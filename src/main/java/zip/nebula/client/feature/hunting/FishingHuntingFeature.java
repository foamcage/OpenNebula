package zip.nebula.client.feature.hunting;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.ColorKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.List;
import java.util.concurrent.TimeUnit;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.StraightLineWeaponHandler;
import zip.nebula.client.feature.hunting.hud.ShardCaptureTracker;
import zip.nebula.client.feature.hunting.hud.ShardMacroHudCard;
import zip.nebula.client.feature.hunting.shard.FishingHuntingController;
import zip.nebula.client.feature.hunting.shard.FishingHuntingTaskHelper;
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.human.RotationHandle;

public final class FishingHuntingFeature extends SkyblockMacroBase implements FeatureBase {

    public static final FishingHuntingFeature INSTANCE = new FishingHuntingFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(FishingHuntingFeature.class, "targets", "getTargets()[I", 0),
        new PropertyReference1Impl(FishingHuntingFeature.class, "minY", "getMinY()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(
            FishingHuntingFeature.class,
            "surfaceAtBubbles",
            "getSurfaceAtBubbles()Ljava/lang/Number;",
            0
        ),
        new PropertyReference1Impl(FishingHuntingFeature.class, "aotvToSurface", "getAotvToSurface()Z", 0),
        new PropertyReference1Impl(
            FishingHuntingFeature.class,
            "rotationDurationMultiplier",
            "getRotationDurationMultiplier()Ljava/lang/Number;",
            0
        ),
        new PropertyReference1Impl(FishingHuntingFeature.class, "showHud", "getShowHud()Z", 0),
        new PropertyReference1Impl(FishingHuntingFeature.class, "warpTo", "getWarpTo()I", 0),
        new PropertyReference1Impl(
            FishingHuntingFeature.class,
            "configuredReturnBackRoute",
            "getConfiguredReturnBackRoute()Lzip/nebula/client/config/setting/NamedSettingOption;",
            0
        )
    };
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );
    public static final KeybindSetting toggle = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle " + INSTANCE.getMacroName(),
        null,
        (Function1) boolVal -> handleFishingHunting(((Boolean) boolVal).booleanValue()),
        null,
        null,
        52,
        null
    );
    public static final String[] TEXT_ARRAY;
    public static final OrderableMultiSelectSetting targetsDelegate;
    public static final SliderSetting minYSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        70,
        "Minimum Y",
        "Fish deeper than this Y level are left alone.",
        52,
        86,
        0,
        null,
        null,
        null,
        480,
        null
    );
    public static final SliderSetting surfaceAtBubblesSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        1.5,
        "Surface At Bubbles",
        "Swims up for air once this many bubbles are left",
        0.5,
        9.0,
        1,
        null,
        null,
        null,
        448,
        null
    );
    public static final ToggleSetting aotvToSurfaceSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "AOTV To Surface",
        "Teleports up with an Aspect of the Void when nothing is overhead, instead of only swimming up",
        null,
        null,
        24,
        null
    );
    public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        0.5,
        "Rotation Duration Multiplier",
        null,
        0.0,
        3.0,
        1,
        null,
        null,
        null,
        452,
        null
    );
    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Show Stats HUD",
        null,
        null,
        null,
        28,
        null
    );
    public static final List FISHING_HUNTING_STATS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE,
            "Fishing Hunting Stats",
            null,
            (Function0) FishingHuntingFeature::shouldFishingHuntingDirect,
            null,
            FishingHuntingHudSingletons.INSTANCE.getComposableContent(),
            10,
            null
        )
    );
    public static final MacroStatsTracker.NamedEntry shardsStat = INSTANCE.getSessionStats().getText("Shards");
    public static final DropdownSetting warpToDelegate;
    public static final RouteOptionSetting configuredReturnBackRouteSetting = FeatureBase.routeSettingWithDefaults(
        INSTANCE,
        null,
        "Custom Return Route",
        "Route to follow when returning back. Leave empty to use the built-in route.",
        Reflection.getOrCreateKotlinClass(NamedSettingOption.class),
        null,
        null,
        48,
        null
    );
    public static boolean active;
    public static final AreaRequirement component = AreaRequirement.COMPANION.ofIsland(
        SkyBlockProfileTracker.Stage.GALATEA
    );
    public static final List<BlockPos> ITEMS;
    public static final AABB REGION_BOUNDS = AABB.encapsulatingFullBlocks(
        new BlockPos(-681, 52, -26),
        new BlockPos(-616, 88, 42)
    );
    public static final List<SpatialRegion> ACTIVE_ITEMS;
    public static final Regex NUMERIC_REGEX = FishingHuntingController.PERCENT_REGEX;
    public static final Regex DURATION_SECONDS_REGEX = ShardCaptureTracker.ANY_SHARD_REGEX;
    public static final Cache<Integer, Unit> lookupCache = Caffeine.newBuilder()
        .expireAfterWrite(30L, TimeUnit.SECONDS)
        .build();
    public static double threshold = 8.0;
    public static double activeThreshold = 26.0;
    public static final CooldownTimer timeoutTimer = new CooldownTimer(
        DurationKt.toDuration(500, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(50, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
        null
    );
    public static Double factor;
    public static boolean currentActive;
    public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(
        DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(250, DurationUnit.MILLISECONDS),
        null
    );
    public static RotationHandle rotationHandle;
    public static boolean primaryActive;
    public static int counter;
    public static Vec3 targetPosition;
    public static final CooldownTimer currentTimeoutTimer = new CooldownTimer(
        DurationKt.toDuration(15, DurationUnit.SECONDS)
    );

    private static final long HUD_ACCENT_COLOR = ColorKt.Color(0xFF39B0D7L);

    static {
        TEXT_ARRAY = new String[] { "Azure", "Verdant", "Cod", "Salmon", "Shellwise", "Spike" };
        targetsDelegate = FeatureBase.multiSelectorSettingWithDefaults(
            INSTANCE,
            new int[] { 0, 1, 2, 3 },
            "Targets",
            "Spikes need a Turbo or Gigantic Fishing Net",
            TEXT_ARRAY,
            null,
            null,
            null,
            112,
            null
        );
        warpToDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            0,
            "Warp To",
            "Galatea warps to the island's spawn and walks to the lake. Murkwater warps right next to it but has to be unlocked.",
            new String[] { "Galatea", "Murkwater" },
            null,
            null,
            48,
            null
        );
        ITEMS = CollectionsKt.listOf(new BlockPos[] { new BlockPos(-627, 87, 5), new BlockPos(-654, 87, -1) });
        ACTIVE_ITEMS = CollectionsKt.listOf(
            new SpatialRegion[] {
                SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-681, 52, -26), new BlockPos(-671, 88, -17)),
                SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-679, 52, -26), new BlockPos(-668, 83, -12)),
                SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-681, 52, -26), new BlockPos(-650, 86, -25)),
                SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-646, 52, -26), new BlockPos(-616, 88, -25)),
                SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-681, 52, -8), new BlockPos(-679, 88, 9)),
                SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-681, 52, 6), new BlockPos(-677, 88, 8)),
                SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-681, 52, 28), new BlockPos(-674, 88, 42)),
                SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-644, 52, 40), new BlockPos(-643, 88, 42)),
                SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-617, 52, 7), new BlockPos(-616, 83, 42)),
                SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-621, 52, 25), new BlockPos(-616, 88, 42))
            }
        );
    }

    public FishingHuntingFeature() {
        super("Fishing Hunting", HuntingModule.INSTANCE, null, 0L, 12, null);
    }

    public static final Unit handleFishingHunting(boolean enabled) {
        if (enabled) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final Unit handleText(String reason) {
        HuntingAntiStuck.INSTANCE.updateState();
        return Unit.INSTANCE;
    }

    public static final Unit handleBlockPos(BlockPos pos, String reason) {
        NebulaRuntime.processCompletionCallbackSecondary(() -> handleBlockPos(pos));
        return Unit.INSTANCE;
    }

    public static final void handleBlockPos(BlockPos pos) {
        HuntingAntiStuck.INSTANCE.applyLabel("couldn't swim to the opening at " + pos);
    }

    public static LivingEntity resolveLivingEntity(
        FishingHuntingFeature feature,
        boolean immediateOnly,
        int mask,
        Object obj
    ) {
        boolean flag = (mask & 1) == 0 && immediateOnly;
        return feature.findTarget(flag);
    }

    public static final boolean canFishingHuntingFeature(
        FishingHuntingFeature feature,
        LivingEntity entity
    ) {
        return FishingHuntingController.canThrowAnotherNet(entity, factor, activeThreshold, timeoutTimer);
    }

    public static final Double resolveFishingHuntingFeature(
        FishingHuntingFeature feature,
        LivingEntity entity
    ) {
        return FishingHuntingController.readCodCapturePercent(entity);
    }

    public static void handleFishingHuntingFeature(
        FishingHuntingFeature feature,
        LivingEntity entity,
        boolean surfacing,
        int mask,
        Object obj
    ) {
        boolean flag = (mask & 2) == 0 && surfacing;
        feature.engageTarget(entity, flag);
    }

    public static final void recordLivingEntity(LivingEntity entity) {
        lookupCache.put(entity.getId(), Unit.INSTANCE);
        INSTANCE.clearRuntimeState();
    }

    public static final Pair<ArmorStand, Double> parsePairValue(ArmorStand armorStand) {
        return FishingHuntingController.parsePercentStand(armorStand);
    }

    public static final CooldownTimer getTimeoutTimer() {
        return timeoutTimer;
    }

    public static final void setTargetPosition(Vec3 pos) {
        targetPosition = pos;
    }

    public static final void setFactor(Double value) {
        factor = value;
    }

    public static final boolean shouldFishingHuntingDirect() {
        return INSTANCE.getShowHud();
    }

    private LivingEntity findTarget(boolean requireImmediateRange) {
        return FishingHuntingController.findBestFishTarget(
            TEXT_ARRAY,
            this.getTargets(),
            this.getMinY().doubleValue(),
            threshold,
            REGION_BOUNDS,
            ACTIVE_ITEMS,
            lookupCache,
            requireImmediateRange
        );
    }

    private void engageTarget(LivingEntity entity, boolean isSurfacing) {
        FishingHuntingTaskHelper.engageTarget(
            this,
            entity,
            isSurfacing,
            this.getRotationDurationMultiplier().doubleValue()
        );
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        FishingHuntingTaskHelper.tickClientStart(
            this,
            this.getSurfaceAtBubbles().doubleValue(),
            this.getAotvToSurface(),
            this.getRotationDurationMultiplier().doubleValue(),
            this.getMinY().intValue()
        );
    }

    public final void releaseRotationHandle() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
            rotationHandle = null;
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        FishingHuntingTaskHelper.handleChatReceive(
            this,
            receive,
            this.getConfiguredReturnBackRoute(),
            this.getWarpTo()
        );
    }

    @Override
    public boolean onEnable() {
        FishingHuntingController.NetSpecs specs = FishingHuntingController.validateAndReadNet(
            this.getMacroName(),
            TEXT_ARRAY,
            this.getTargets()
        );
        if (specs == null) {
            return false;
        }
        threshold = specs.rangeThreshold();
        activeThreshold = specs.pullStrength();
        return true;
    }

    @Override
    public void resetTransientState() {
        HuntingAntiStuck.INSTANCE.resetState();
        FireVeilController.INSTANCE.stopTask();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        timeoutTimer.rewindByDuration(DurationKt.toDuration(0, DurationUnit.SECONDS));
        factor = null;
        if (currentActive) {
            MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
        }
        currentActive = false;
        primaryActive = false;
        this.releaseRotationHandle();
        counter = 0;
        targetPosition = null;
        lookupCache.invalidateAll();
        HotbarSlotStack.INSTANCE.applyText(this.getMacroName());
    }

    @Override
    public void clearRuntimeState() {
        FireVeilController.INSTANCE.stopTask();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return FishingHuntingTaskHelper.resolveReturnLocation(
            this.getConfiguredReturnBackRoute(),
            this.getWarpTo()
        );
    }

    public final String getSurfacing() {
        return FishingHuntingController.resolveHudStatus(currentActive);
    }

    public final MacroStatsTracker.NamedEntry getShardsStat() {
        return shardsStat;
    }

    private int[] getTargets() {
        return (int[]) targetsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private Number getMinY() {
        return (Number) minYSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private Number getSurfaceAtBubbles() {
        return (Number) surfaceAtBubblesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private boolean getAotvToSurface() {
        return (Boolean) aotvToSurfaceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private Number getRotationDurationMultiplier() {
        return (Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    private int getWarpTo() {
        return ((Number) warpToDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6])).intValue();
    }

    private NamedSettingOption getConfiguredReturnBackRoute() {
        return (NamedSettingOption) configuredReturnBackRouteSetting.getValueDelegate(
            this,
            DELEGATED_PROPERTIES[7]
        );
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return component;
    }

    @Override
    public boolean onWarp() {
        this.resetTransientState();
        return true;
    }

    @Override
    public void onDisable() {
        this.resetTransientState();
    }

    @Override
    public boolean onDisconnect() {
        this.resetTransientState();
        return true;
    }

    @Override
    public void onReturned() {
        this.resetTransientState();
    }

    @Override
    public boolean onDeath() {
        this.resetTransientState();
        return true;
    }

    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggle;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public List getFeatureSettings() {
        return FISHING_HUNTING_STATS;
    }

    public static final class FishingNetWeaponHandler extends StraightLineWeaponHandler {

        private final ObjectRef<Vec3> velocityRef;
        private final boolean surfacing;

        public FishingNetWeaponHandler(
            ObjectRef<Vec3> velocityRef,
            boolean surfacing,
            StraightLineWeaponHandler.StraightLineWeaponSettings settings
        ) {
            super(settings);
            this.velocityRef = velocityRef;
            this.surfacing = surfacing;
        }

        @Override
        public void beginEngagement(CombatTarget target, FireVeilController.CombatSettings settings) {
            LivingEntity entity = target.getTargetEntity();
            this.velocityRef.element = this.velocityRef.element
                .scale(0.75)
                .add(entity.position().subtract(entity.xo, entity.yo, entity.zo).scale(0.25));
            super.beginEngagement(target, settings);
            if (this.surfacing) {
                MovementController.OverrideClientInput.setExclusiveInputsDefault(
                    MovementController.OverrideClientInput.INSTANCE,
                    false,
                    false,
                    false,
                    false,
                    true,
                    false,
                    false,
                    111,
                    null
                );
            }
        }

        @Override
        public boolean tickEngagement(CombatTarget target, FireVeilController.CombatSettings settings) {
            if (!CooldownTimer.hasElapsedWithDefaults(getTimeoutTimer(), false, 1, null)
                || !canFishingHuntingFeature(INSTANCE, target.getTargetEntity())) {
                return false;
            }
            if (!super.tickEngagement(target, settings)) {
                return false;
            }
            getTimeoutTimer().reset();
            setTargetPosition(null);
            setFactor(resolveFishingHuntingFeature(INSTANCE, target.getTargetEntity()));
            return true;
        }
    }

    public static final class LivingEntityFilter implements Function1 {

        public static final LivingEntityFilter INSTANCE = new LivingEntityFilter();

        public final Boolean canEntityFilter(Object obj) {
            return obj instanceof LivingEntity;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canEntityFilter(obj);
        }
    }

    public static final class RemotePlayerFilter implements Function1 {

        public static final RemotePlayerFilter INSTANCE = new RemotePlayerFilter();

        public final Boolean canPlayerFilter(Object obj) {
            return obj instanceof RemotePlayer;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canPlayerFilter(obj);
        }
    }

    public static final class FishingHuntingHudSingletons {

        public static final FishingHuntingHudSingletons INSTANCE = new FishingHuntingHudSingletons();
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
            1404783582,
            false,
            (Function2) (composer, number) -> renderHuntingHud(
                (Composer) composer,
                ((Number) number).intValue()
            )
        );

        public static final Unit renderHuntingHud(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                FishingHuntingFeature feature = FishingHuntingFeature.INSTANCE;
                ShardMacroHudCard.renderShardCard(
                    "Fishing Hunting Macro",
                    "moonglade_marsh/cod.png",
                    feature.getSurfacing(),
                    HUD_ACCENT_COLOR,
                    "BETA",
                    true,
                    feature.getShardsStat(),
                    feature.getSessionStats(),
                    composer,
                    0
                );
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public final Function2 getComposableContent() {
            return composableContent;
        }
    }
}
