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
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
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
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.hunting.hud.ShardCaptureTracker;
import zip.nebula.client.feature.hunting.hud.ShardMacroHudCard;
import zip.nebula.client.feature.hunting.shard.InvisibugShardController;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class InvisibugShardFeature extends SkyblockMacroBase implements FeatureBase {

    public static final InvisibugShardFeature INSTANCE = new InvisibugShardFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(InvisibugShardFeature.class, "showHud", "getShowHud()Z", 0),
        new PropertyReference1Impl(
            InvisibugShardFeature.class,
            "swapLobbyOnOutOfMana",
            "getSwapLobbyOnOutOfMana()Z",
            0
        ),
        new PropertyReference1Impl(
            InvisibugShardFeature.class,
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
    public static final Role role = Role.Premium;
    public static final KeybindSetting toggle = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle " + INSTANCE.getMacroName(),
        null,
        (Function1) boolVal -> handleInvisibugShard(((Boolean) boolVal).booleanValue()),
        null,
        null,
        52,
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
    public static final List INVISIBUG_STATS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE,
            "Invisibug Stats",
            null,
            (Function0) InvisibugShardFeature::shouldInvisibugShardNow,
            null,
            InvisibugHudSingletons.INSTANCE.getComposableContent(),
            10,
            null
        )
    );
    public static final MacroTravelSettings travelController;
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
    public static final NamedSettingOption targetDefault = new IslandRoute(
        "Default",
        SkyBlockProfileTracker.Stage.GALATEA,
        CollectionsKt.listOf(
            new WaitForPositionWaypoint(
                new BlockPos(-548, 108, -23),
                2.0,
                DurationKt.toDuration(10, DurationUnit.SECONDS)
            )
        )
    );
    public static final AreaRequirement component = AreaRequirement.COMPANION.ofIsland(
        SkyBlockProfileTracker.Stage.GALATEA
    );
    public static MacroState approaching = MacroState.SEARCHING;
    public static Integer count;
    public static Vec3 targetPosition;
    public static final ArrayDeque<BlockPos> queue = new ArrayDeque<>();
    public static Integer activeCount;
    public static RotationHandle rotationHandle;
    public static final CooldownTimer timeoutTimer = new CooldownTimer(
        DurationKt.toDuration(8, DurationUnit.SECONDS)
    );
    public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(
        DurationKt.toDuration(8, DurationUnit.SECONDS)
    );
    public static final CooldownTimer currentTimeoutTimer = new CooldownTimer(
        DurationKt.toDuration(2, DurationUnit.SECONDS)
    );
    public static final Cache<Integer, Boolean> lookupCache = Caffeine.newBuilder()
        .expireAfterWrite(2L, TimeUnit.MINUTES)
        .build();
    public static final Cache<BlockPos, Unit> activeLookupCache = Caffeine.newBuilder()
        .expireAfterWrite(10L, TimeUnit.SECONDS)
        .build();
    public static final Regex DURATION_SECONDS_REGEX = ShardCaptureTracker.namedShardRegex("Invisibug");
    public static final List<BlockPos> ITEMS;
    public static int selectedIndex = -1;
    public static int counter;
    public static boolean active;

    private static final long HUD_ACCENT_COLOR = ColorKt.Color(0xFF5FD6FFL);

    static {
        Set<MacroTravelSettings.Mode> enabledModes = SetsKt.setOf(
            new MacroTravelSettings.Mode[] { MacroTravelSettings.Mode.AOTV, MacroTravelSettings.Mode.ETHERWARP }
        );
        Set<MacroTravelSettings.Mode> fallbackModes = SetsKt.setOf(
            new MacroTravelSettings.Mode[] { MacroTravelSettings.Mode.WALK, MacroTravelSettings.Mode.FLY }
        );
        travelController = new MacroTravelSettings(
            INSTANCE,
            INSTANCE.getSettingCategory(),
            enabledModes,
            fallbackModes
        );
        ITEMS = CollectionsKt.listOf(
            new BlockPos[] {
                new BlockPos(-579, 112, 36),
                new BlockPos(-696, 119, 69),
                new BlockPos(-706, 119, -11),
                new BlockPos(-672, 116, -56)
            }
        );
    }

    public InvisibugShardFeature() {
        super("Invisibug Shard", HuntingModule.INSTANCE, null, 0L, 12, null);
    }

    public static final void dispatchActionCallback(Function0 action) {
        action.invoke();
    }

    public static final Unit handleInvisibugShardFeature(InvisibugShardFeature feature) {
        handleInvisibugShardFeature(feature, false, 1, null);
        return Unit.INSTANCE;
    }

    public static void handleInvisibugShardFeature(
        InvisibugShardFeature feature,
        boolean countCycle,
        int mask,
        Object obj
    ) {
        boolean flag = (mask & 1) != 0 || countCycle;
        feature.advanceSearchWaypoint(flag);
    }

    public static final Unit handleInvisibugShardFeatureNow(InvisibugShardFeature feature) {
        feature.advanceSearchWaypoint(false);
        HuntingAntiStuck.INSTANCE.updateState();
        active = true;
        return Unit.INSTANCE;
    }

    public static final void handleText(String reason, BlockPos pos, Function0 fallbackAction) {
        if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), INSTANCE)
            && !INSTANCE.isPaused()
            && MinecraftAccessor.getPlayer() != null) {
            if (!INSTANCE.getSwapLobbyOnOutOfMana() || !HuntingAntiStuck.INSTANCE.isNotEnough(reason, INSTANCE)) {
                activeLookupCache.put(pos, Unit.INSTANCE);
                fallbackAction.invoke();
            }
        }
    }

    public static final Unit handleBlockPos(BlockPos pos, Function0 fallbackAction, String reason) {
        NebulaRuntime.processCompletionCallbackSecondary(() -> handleText(reason, pos, fallbackAction));
        return Unit.INSTANCE;
    }

    public static final boolean canBlockPos(BlockPos target, BlockPos candidate) {
        return Objects.equals(candidate, target);
    }

    public static final boolean canBlockPosAlt(BlockPos pos, BlockState state) {
        return true;
    }

    public static final Unit handleInvisibugShard(boolean enabled) {
        if (enabled) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final Unit handleArmorStandNow(ArmorStand stand) {
        Integer trackedId = count;
        if (trackedId != null
            && trackedId.intValue() == stand.getId()
            && stand.isAlive()
            && !stand.isRemoved()
            && InvisibugShardController.isWithinCatchRange(stand)) {
            INSTANCE.enterCatchingState();
        } else if (MinecraftAccessor.getPlayer() != null && INSTANCE.isFarFromTargetWhilePathing()) {
            INSTANCE.clearRuntimeState();
        }
        return Unit.INSTANCE;
    }

    public static final void updateInvisibugShardNow() {
        timeoutTimer.reset();
    }

    public static final Unit handleText(String reason) {
        HuntingAntiStuck.INSTANCE.updateState();
        return Unit.INSTANCE;
    }

    public static final Unit updateInvisibugShardSafe() {
        InvisibugShardController.ensureLassoEquipped(INSTANCE);
        HuntingAntiStuck.INSTANCE.updateState();
        active = true;
        return Unit.INSTANCE;
    }

    public static final boolean shouldInvisibugShardNow() {
        return INSTANCE.getShowHud();
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String message = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (!ShardCaptureTracker.handleNamedCaptureChat(message, this, "Invisibug", shardsStat)) {
            return;
        }
        Integer capturedStandId = activeCount;
        activeCount = null;
        if (capturedStandId != null) {
            lookupCache.put(capturedStandId, Boolean.TRUE);
            if (Objects.equals(count, capturedStandId)) {
                this.clearRuntimeState();
            }
        }
    }

    @Subscribe(priority = -25)
    public final void onStart(ClientTickEvent.Start start) {
        if (SkyBlockMenuHelper.INSTANCE.getTextAlt() != null) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            return;
        }
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GALATEA
            || !SkyBlockProfileTracker.INSTANCE.isFallbackActive()
            || this.isPaused()) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        List<ArmorStand> worldStands = InvisibugShardController.collectWorldArmorStands();
        if (InvisibugShardController.hasNearbyReelStand(worldStands, player)) {
            SkyblockMacroBase.swapLobbyWithDefaults(this, SkyBlockProfileTracker.Stage.HUB, null, null, 6, null);
            return;
        }
        if (HuntingAntiStuck.INSTANCE.isReady()) {
            return;
        }
        if (active && !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            InvisibugShardController.performUnstuckStep(player);
            return;
        }
        InvisibugShardController.tickBugHuntState(
            this,
            worldStands,
            player,
            this.getSwapLobbyOnOutOfMana(),
            this.getRotationDurationMultiplier().doubleValue()
        );
    }

    public final void enterCatchingState() {
        if (!InvisibugShardController.ensureLassoEquipped(this)) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "You don't have lasso in your hotbar!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        activeTimeoutTimer.reset();
        approaching = MacroState.CATCHING;
    }

    public final boolean isFarFromTargetWhilePathing() {
        return PathfindingEngine.INSTANCE.hasPathfindingEngine()
            && targetPosition != null
            && WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), targetPosition) > 50.0;
    }

    public final void advanceSearchWaypoint(boolean countFullCycle) {
        queue.clear();
        if (countFullCycle) {
            counter++;
            if (counter >= ITEMS.size()) {
                SkyblockMacroBase.swapLobbyWithDefaults(
                    this,
                    SkyBlockProfileTracker.Stage.HUB,
                    null,
                    null,
                    6,
                    null
                );
                return;
            }
        }
        selectedIndex = (selectedIndex + 1) % ITEMS.size();
    }

    public final void releaseRotationHandle() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
            rotationHandle = null;
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.resetTransientState();
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GALATEA) {
            InvisibugShardController.renderTrackedBugs(render3DEvent, count, lookupCache);
        }
    }

    public final String getApproaching() {
        return switch (approaching) {
            case APPROACHING -> "Approaching";
            case CATCHING -> "Catching";
            case SEARCHING -> "Searching";
            default -> throw new NoWhenBranchMatchedException();
        };
    }

    public final MacroStatsTracker.NamedEntry getShardsStat() {
        return shardsStat;
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private boolean getSwapLobbyOnOutOfMana() {
        return (Boolean) swapLobbyOnOutOfManaSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private Number getRotationDurationMultiplier() {
        return (Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    @Override
    public void resetTransientState() {
        HuntingAntiStuck.INSTANCE.resetState();
        active = false;
        approaching = MacroState.SEARCHING;
        count = null;
        targetPosition = null;
        queue.clear();
        activeCount = null;
        timeoutTimer.reset();
        currentTimeoutTimer.rewindByDuration(DurationKt.toDuration(0, DurationUnit.SECONDS));
        selectedIndex = -1;
        counter = 0;
        lookupCache.invalidateAll();
        activeLookupCache.invalidateAll();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopIfRunning();
        this.releaseRotationHandle();
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
    }

    @Override
    public void clearRuntimeState() {
        count = null;
        targetPosition = null;
        queue.clear();
        activeLookupCache.invalidateAll();
        timeoutTimer.reset();
        currentTimeoutTimer.rewindByDuration(DurationKt.toDuration(0, DurationUnit.SECONDS));
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopIfRunning();
        this.releaseRotationHandle();
        approaching = MacroState.SEARCHING;
    }

    @Override
    public boolean onEnable() {
        if (!InvisibugShardController.ensureLassoEquipped(this)) {
            return false;
        }
        currentTimeoutTimer.rewindByDuration(DurationKt.toDuration(0, DurationUnit.SECONDS));
        approaching = MacroState.SEARCHING;
        return true;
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
    public NamedSettingOption getTargetLocation() {
        return targetDefault;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public Role getRequiredRole() {
        return role;
    }

    @Override
    public List getFeatureSettings() {
        return INVISIBUG_STATS;
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return travelController;
    }

    public enum MacroState {
        SEARCHING,
        APPROACHING,
        CATCHING;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class InvisibugHudSingletons {

        public static final InvisibugHudSingletons INSTANCE = new InvisibugHudSingletons();
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
            1944065534,
            false,
            (Function2) (composer, number) -> renderInvisibugHud(
                (Composer) composer,
                ((Number) number).intValue()
            )
        );

        public static final Unit renderInvisibugHud(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                InvisibugShardFeature feature = InvisibugShardFeature.INSTANCE;
                ShardMacroHudCard.renderShardCard(
                    "Invisibug Shard Macro",
                    "invisibug.png",
                    feature.getApproaching(),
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
