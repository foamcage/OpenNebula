package zip.nebula.client.feature.hunting;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.ColorKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.hunting.hud.ShardCaptureTracker;
import zip.nebula.client.feature.hunting.hud.ShardMacroHudCard;
import zip.nebula.client.feature.hunting.shard.MudwormShardHelper;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class MudwormShardFeature extends SkyblockMacroBase implements FeatureBase {

    public static final MudwormShardFeature INSTANCE = new MudwormShardFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(MudwormShardFeature.class, "shardType", "getShardType()I", 0),
        new PropertyReference1Impl(MudwormShardFeature.class, "showHud", "getShowHud()Z", 0),
        new PropertyReference1Impl(MudwormShardFeature.class, "noMudwormsAction", "getNoMudwormsAction()I", 0),
        new PropertyReference1Impl(
            MudwormShardFeature.class,
            "swapLobbyOnOutOfMana",
            "getSwapLobbyOnOutOfMana()Z",
            0
        ),
        new PropertyReference1Impl(
            MudwormShardFeature.class,
            "rotationDurationMultiplier",
            "getRotationDurationMultiplier()Ljava/lang/Number;",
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
    public static final KeybindSetting component = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle " + INSTANCE.getMacroName(),
        null,
        (Function1) boolVal -> handleMudwormShard(((Boolean) boolVal).booleanValue()),
        null,
        null,
        52,
        null
    );
    public static final DropdownSetting shardTypeDelegate;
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
    public static final List ITEMS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE,
            "Mudworm Stats",
            null,
            (Function0) MudwormShardFeature::shouldMudwormShard,
            null,
            MudwormHudSingletons.INSTANCE.getComposableContent(),
            10,
            null
        )
    );
    public static final DropdownSetting noMudwormsActionDelegate;
    public static final MacroTravelSettings travelController = new MacroTravelSettings(
        INSTANCE,
        INSTANCE.getSettingCategory()
    );
    public static final ToggleSetting swapLobbyOnOutOfManaSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Swap Lobby When Out of Mana",
        null,
        null,
        null,
        28,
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
    public static final MacroStatsTracker.NamedEntry shardsStat = INSTANCE.getSessionStats().getText("Shards");
    public static BlockPos targetPos;
    public static RotationHandle rotationHandle;
    public static final CooldownTimer timeoutTimer = new CooldownTimer(
        DurationKt.toDuration(8, DurationUnit.SECONDS)
    );
    public static final InputController.CpsClicker livingEntityFilter = new InputController.CpsClicker(5, 7);
    public static final Cache<BlockPos, Unit> lookupCache = Caffeine.newBuilder()
        .expireAfterWrite(5L, TimeUnit.SECONDS)
        .build();
    public static final Cache<BlockPos, Unit> activeLookupCache = Caffeine.newBuilder()
        .expireAfterWrite(5L, TimeUnit.MINUTES)
        .build();
    public static final List<BlockPos> ACTIVE_ITEMS;
    public static final List<BlockPos> CURRENT_ITEMS;
    public static int selectedIndex = -1;
    public static int counter;

    private static final long HUD_ACCENT_COLOR = ColorKt.Color(0xFFFF8400L);

    static {
        shardTypeDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            0,
            "Shard Type",
            null,
            new String[] { "Mudworm (Galatea)", "Dung Beetle (Torrhus Canyon)" },
            null,
            null,
            52,
            null
        );
        noMudwormsActionDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            0,
            "No Mudworms Action",
            null,
            new String[] { "Swap Lobby", "Circle Around Again" },
            null,
            null,
            52,
            null
        );
        ACTIVE_ITEMS = CollectionsKt.listOf(
            new BlockPos[] {
                new BlockPos(-579, 112, 37),
                new BlockPos(-696, 119, 71),
                new BlockPos(-703, 119, -11),
                new BlockPos(-667, 115, -50)
            }
        );
        CURRENT_ITEMS = CollectionsKt.listOf(
            new BlockPos[] {
                new BlockPos(-664, 92, 208),
                new BlockPos(-539, 109, 255),
                new BlockPos(-638, 94, 238),
                new BlockPos(-705, 88, 256)
            }
        );
    }

    public MudwormShardFeature() {
        super("Mudworm Shard", HuntingModule.INSTANCE, null, 0L, 12, null);
    }

    public static final Unit handleBlockPos(BlockPos pos, String reason) {
        if (HuntingAntiStuck.INSTANCE.isNotEnough(reason, INSTANCE)) {
            return Unit.INSTANCE;
        }
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "Failed to path to target: " + pos + " (" + reason + ")");
        lookupCache.put(pos, Unit.INSTANCE);
        targetPos = null;
        HuntingAntiStuck.INSTANCE.updateState();
        return Unit.INSTANCE;
    }

    public static final boolean canEntity(Entity entity) {
        return entity instanceof LivingEntity && !Objects.equals(entity, MinecraftAccessor.getPlayer());
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (SkyBlockMenuHelper.INSTANCE.getTextAlt() != null) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            return;
        }
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != this.resolveLivingEntityFilter()) {
            return;
        }
        if (HuntingAntiStuck.INSTANCE.isReady()) {
            return;
        }
        Set<BlockPos> validTargets = MudwormShardHelper.collectValidTargets(
            this.resolveLivingEntityFilter(),
            lookupCache,
            activeLookupCache
        );
        if (validTargets.isEmpty()) {
            this.updateMudwormShard();
            this.updateMudwormShardSafe();
            return;
        }
        selectedIndex = -1;
        counter = 0;
        if (!this.ensureActiveTarget(validTargets)) {
            return;
        }
        this.tickActiveTarget();
    }

    private boolean ensureActiveTarget(Set<BlockPos> validTargets) {
        if (targetPos != null && validTargets.contains(targetPos)) {
            return true;
        }
        BlockPos closest = MudwormShardHelper.findClosestTarget(
            validTargets,
            MinecraftAccessor.getPlayer().position()
        );
        if (closest == null) {
            return false;
        }
        targetPos = closest;
        int seconds = this.getTravelConfig().isState() ? 8 : 30;
        timeoutTimer.setBaseDuration(DurationKt.toDuration(seconds, DurationUnit.SECONDS));
        timeoutTimer.reset();
        NebulaChatLogger.logText(this.getMacroName(), "Selected new target: " + targetPos);
        return true;
    }

    private void tickActiveTarget() {
        BlockPos currentTarget = targetPos;
        Rotation rotation = this.resolveRotation(currentTarget);
        if (rotation == null) {
            this.approachTarget(currentTarget);
            return;
        }
        timeoutTimer.reset();
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        BlockPos hitPos = hitResult instanceof BlockHitResult blockHit ? blockHit.getBlockPos() : null;
        if (hitPos != null && Objects.equals(hitPos, currentTarget)) {
            livingEntityFilter.tickLeftClick();
            return;
        }
        rotationHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new BlockAim(currentTarget, 4.0),
            new AimSettings(
                this.getRotationDurationMultiplier().doubleValue(),
                () -> recordBlockPos(currentTarget)
            ),
            false,
            4,
            null
        );
    }

    private void approachTarget(BlockPos currentTarget) {
        this.updateMudwormShard();
        if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
            lookupCache.put(currentTarget, Unit.INSTANCE);
            targetPos = null;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            return;
        }
        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(currentTarget);
        Vec3 lookTarget = WorldUtils.topCenterOf(currentTarget);
        PathfindingEngine.FallbackAction fallback = HuntingAntiStuck.INSTANCE.resolveContextForEnabled(
            this.getSwapLobbyOnOutOfMana()
        );
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            () -> handleBlockPos(currentTarget),
            (Function1) reason -> handleBlockPos(currentTarget, (String) reason),
            lookTarget,
            fallback
        );
        PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            this.getTravelConfig(),
            settings,
            null,
            8,
            null
        );
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String message = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        ShardCaptureTracker.handleNamedCaptureChat(message, this, this.getMudworm(), shardsStat);
    }

    public static final Unit handleText(String reason) {
        if (HuntingAntiStuck.INSTANCE.isNotEnough(reason, INSTANCE)) {
            return Unit.INSTANCE;
        }
        selectedIndex = (selectedIndex + 1) % INSTANCE.collectItems().size();
        HuntingAntiStuck.INSTANCE.updateState();
        return Unit.INSTANCE;
    }

    private Rotation resolveRotation(BlockPos pos) {
        Rotation rotation = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION,
            pos,
            4.0,
            null,
            false,
            false,
            false,
            false,
            false,
            false,
            false,
            null,
            2044,
            null
        );
        if (rotation == null) {
            return null;
        }
        EntityHitResult hit = RaycastUtil.INSTANCE.raycastEntityByRotation(
            MinecraftAccessor.getPlayer().getEyePosition(),
            rotation,
            4.0,
            (Predicate) entity -> canEntity((Entity) entity)
        );
        Entity blocking = hit != null ? hit.getEntity() : null;
        return blocking != null ? null : rotation;
    }

    private void updateMudwormShard() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
    }

    private void updateMudwormShardSafe() {
        List<BlockPos> waypoints = this.collectItems();
        if (selectedIndex == -1) {
            selectedIndex = MudwormShardHelper.findClosestWaypointIndex(
                waypoints,
                MinecraftAccessor.getPlayer().position()
            );
            NebulaChatLogger.logText(this.getMacroName(), "Still looking for " + this.getMudworm());
        }
        BlockPos waypoint = waypoints.get(selectedIndex);
        PathfindingEngine.FallbackAction fallback = HuntingAntiStuck.INSTANCE.resolveContextForEnabled(
            this.getSwapLobbyOnOutOfMana()
        );
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            MudwormShardFeature::updateMudwormShardNow,
            (Function1) reason -> handleText((String) reason),
            fallback
        );
        PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromBlockPos(waypoint),
            this.getTravelConfig(),
            settings,
            null,
            8,
            null
        );
    }

    public static final void handleBlockPos(BlockPos pos) {
        if (Objects.equals(targetPos, pos) && INSTANCE.resolveRotation(pos) == null) {
            NebulaChatLogger.logText(INSTANCE.getMacroName(), "Reached target but can't see it: " + pos);
            lookupCache.put(pos, Unit.INSTANCE);
            targetPos = null;
        }
    }

    public static final void recordBlockPos(BlockPos pos) {
        if (Objects.equals(targetPos, pos)) {
            lookupCache.put(pos, Unit.INSTANCE);
            targetPos = null;
        }
    }

    public static final void updateMudwormShardNow() {
        counter++;
        if (counter >= 3 && INSTANCE.getNoMudwormsAction() == 0) {
            SkyblockMacroBase.swapLobbyWithDefaults(INSTANCE, SkyBlockProfileTracker.Stage.HUB, null, null, 6, null);
        } else {
            selectedIndex = (selectedIndex + 1) % INSTANCE.collectItems().size();
        }
    }

    public static final Unit handleMudwormShard(boolean enabled) {
        if (enabled) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final boolean shouldMudwormShard() {
        return INSTANCE.getShowHud();
    }

    public final String getMudworm() {
        return this.getShardType() == 0 ? "Mudworm" : "Dung Beetle";
    }

    public final String getCollecting() {
        return targetPos != null ? "Collecting" : "Searching";
    }

    public final MacroStatsTracker.NamedEntry getShardsStat() {
        return shardsStat;
    }

    private SkyBlockProfileTracker.Stage resolveLivingEntityFilter() {
        return this.getShardType() == 0
            ? SkyBlockProfileTracker.Stage.GALATEA
            : SkyBlockProfileTracker.Stage.TORRHUS_CANYON;
    }

    private List<BlockPos> collectItems() {
        return this.getShardType() == 0 ? ACTIVE_ITEMS : CURRENT_ITEMS;
    }

    private int getShardType() {
        return ((Number) shardTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private int getNoMudwormsAction() {
        return ((Number) noMudwormsActionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
    }

    private boolean getSwapLobbyOnOutOfMana() {
        return (Boolean) swapLobbyOnOutOfManaSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private Number getRotationDurationMultiplier() {
        return (Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    @Override
    public void resetTransientState() {
        HuntingAntiStuck.INSTANCE.resetState();
        MudwormEspFeature.INSTANCE.updateMudwormEsp();
        targetPos = null;
        this.updateMudwormShard();
        selectedIndex = -1;
        counter = 0;
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return AreaRequirement.COMPANION.ofIsland(this.resolveLivingEntityFilter());
    }

    @Override
    public void onDisable() {
        this.resetTransientState();
    }

    @Override
    public void clearRuntimeState() {
    }

    @Override
    public void onReturned() {
        this.resetTransientState();
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return component;
    }

    @Override
    public boolean onEnable() {
        return true;
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        BlockPos waitPos = this.getShardType() == 0
            ? new BlockPos(-548, 108, -23)
            : new BlockPos(-720, 93, 141);
        WaitForPositionWaypoint waypoint = new WaitForPositionWaypoint(
            waitPos,
            2.0,
            DurationKt.toDuration(10, DurationUnit.SECONDS)
        );
        return new IslandRoute("Default", this.resolveLivingEntityFilter(), CollectionsKt.listOf(waypoint));
    }

    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public List getFeatureSettings() {
        return ITEMS;
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return travelController;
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

    public static final class MudwormHudSingletons {

        public static final MudwormHudSingletons INSTANCE = new MudwormHudSingletons();
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
            -897984290,
            false,
            (Function2) (composer, number) -> renderMudwormHud(
                (Composer) composer,
                ((Number) number).intValue()
            )
        );

        public static final Unit renderMudwormHud(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                MudwormShardFeature feature = MudwormShardFeature.INSTANCE;
                ShardMacroHudCard.renderShardCard(
                    feature.getMudworm() + " Shard Macro",
                    "string.png",
                    feature.getCollecting(),
                    HUD_ACCENT_COLOR,
                    null,
                    false,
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
