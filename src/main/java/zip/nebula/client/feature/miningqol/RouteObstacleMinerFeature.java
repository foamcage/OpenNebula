package zip.nebula.client.feature.miningqol;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.failsafes.reaction.BlocksNotBreakingFailsafeFeature;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.routes.engine.MiningRoute;
import zip.nebula.client.feature.routes.engine.ObstacleRenderingFeature;
import zip.nebula.client.feature.routes.engine.RouteRenderingFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.MiningQolModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class RouteObstacleMinerFeature extends MacroBase implements FeatureBase {

    public static final RouteObstacleMinerFeature INSTANCE = new RouteObstacleMinerFeature();

    public static final KProperty<?>[] DELEGATED_PROPERTIES = new KProperty<?>[] {
        new PropertyReference1Impl(RouteObstacleMinerFeature.class, "info", "getInfo()Lkotlin/Unit;", 0),
        new PropertyReference1Impl(RouteObstacleMinerFeature.class, "onlyCurrentSegment", "getOnlyCurrentSegment()Z", 0),
        new PropertyReference1Impl(RouteObstacleMinerFeature.class, "reach", "getReach()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(RouteObstacleMinerFeature.class, "packetMining", "getPacketMining()Z", 0)
    };

    public static final Role role = Role.Alpha;

    public static final SettingCategory routeObstacleMinerCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        MiningQolModule.INSTANCE.getConfigManager(),
        "Route Obstacle Miner",
        null,
        2,
        null
    );

    public static final KeybindSetting routeObstacleMinerSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputConstants.UNKNOWN,
        "Route Obstacle Miner",
        null,
        boolVal -> handleObstacleMiner((Boolean) boolVal),
        null,
        null,
        52,
        null
    );

    public static final BannerSetting component = FeatureBase.decoratorSettingWithDefaults(
        INSTANCE,
        "How to use",
        "Load your MiningRoute and render it (via the UI or e.g. /nebula routes render <name>), verify that route obstacles are highlighted (enable in routes module), and then toggle the miner on/off with the keybind.",
        null,
        null,
        null,
        null,
        60,
        null
    );

    public static final ToggleSetting onlyCurrentSegmentSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Only Current Segment",
        null,
        null,
        null,
        28,
        null
    );

    public static final SliderSetting reachSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        4.5,
        "Reach",
        null,
        2.0,
        6.0,
        1,
        null,
        null,
        null,
        452,
        null
    );

    public static final ToggleSetting packetMiningSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Packet Mining",
        null,
        null,
        null,
        28,
        null
    );

    public static final boolean ACTIVE = false;
    public static final boolean CURRENT_ACTIVE = false;

    public RouteObstacleMinerFeature() {
        super("Route Obstacle Miner", MiningQolModule.INSTANCE, null, 0L, 12, null);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return routeObstacleMinerCategory;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return routeObstacleMinerSetting;
    }

    @Override
    public Role getRequiredRole() {
        return role;
    }

    @Override
    public boolean shouldAllowMovementKeys() {
        return CURRENT_ACTIVE;
    }

    @Override
    public boolean shouldReturnBack() {
        return ACTIVE;
    }

    private boolean getOnlyCurrentSegment() {
        return (Boolean) onlyCurrentSegmentSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private Number getReach() {
        return (Number) reachSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private boolean getPacketMining() {
        return (Boolean) packetMiningSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public static final Unit handleObstacleMiner(boolean pressed) {
        if (pressed) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    @Override
    public boolean onEnable() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS) {
            NebulaChatLogger.processTextSecondary(getMacroName(), "You need to be in Crystal Hollows");
            return false;
        }
        if (!(RouteRenderingFeature.INSTANCE.getRouteData() instanceof MiningRoute)) {
            NebulaChatLogger.processTextSecondary(getMacroName(), "You need to render a MiningRoute first");
            return false;
        }
        BlocksNotBreakingFailsafeFeature.INSTANCE.onMacroStart();
        ClientEventBus.processPayloadPrimary(BlocksNotBreakingFailsafeFeature.INSTANCE);
        return true;
    }

    @Override
    public void onDisable() {
        ClientEventBus.processPayload(BlocksNotBreakingFailsafeFeature.INSTANCE);
        BlocksNotBreakingFailsafeFeature.INSTANCE.onMacroStop();
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.INSTANCE.stopIfRunning();
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS
            || !(RouteRenderingFeature.INSTANCE.getRouteData() instanceof MiningRoute)) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        List<?> obstaclePositions = getOnlyCurrentSegment()
            ? ObstacleRenderingFeature.INSTANCE.getPrimaryItems()
            : ObstacleRenderingFeature.INSTANCE.getItems();
        if (obstaclePositions.isEmpty()) {
            BlockMiningController.INSTANCE.stopIfRunning();
            return;
        }
        BlockPos nextTarget = findClosestReachableObstacle(obstaclePositions);
        if (nextTarget != null) {
            BlockMiningController.INSTANCE.applyBlockPos(
                nextTarget,
                new BlockMiningController.MiningSettings(getReach().doubleValue(), getPacketMining())
            );
        }
    }

    private BlockPos findClosestReachableObstacle(List<?> obstaclePositions) {
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        List<BlockPos> nonAirBlocks = new ArrayList<>();
        for (Object rawPos : obstaclePositions) {
            BlockPos pos = (BlockPos) rawPos;
            if (!WorldUtils.getBlockStateOrCached(pos).isAir()) {
                nonAirBlocks.add(pos);
            }
        }
        nonAirBlocks.sort(Comparator.comparingDouble(pos -> WorldUtils.centerOf(pos).distanceToSqr(eyePos)));
        double reach = getReach().doubleValue();
        for (BlockPos pos : nonAirBlocks) {
            Rotation aim = Rotation.Companion.applyWithDefaults(
                Rotation.COMPANION,
                pos,
                reach,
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
            if (aim != null) {
                return pos;
            }
        }
        return null;
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
    }
}
