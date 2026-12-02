package zip.nebula.client.feature.foraging;

import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.painter.Painter;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.random.Random;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.CharsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.block.ConfigurableBlockSelector;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.misc.general.JerryHandlerFeature;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.feature.routes.engine.ForagingRoute;
import zip.nebula.client.feature.routes.engine.MultiRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.engine.RouteRenderingFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.ForagingModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class ForagingMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final ForagingMacroFeature INSTANCE = new ForagingMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] { new PropertyReference1Impl(ForagingMacroFeature.class, "showHud", "getShowHud()Z", 0), new PropertyReference1Impl(ForagingMacroFeature.class, "showSweepOverlay", "getShowSweepOverlay()Z", 0), new PropertyReference1Impl(ForagingMacroFeature.class, "treeSelector", "getTreeSelector()I", 0), new PropertyReference1Impl(ForagingMacroFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0), new PropertyReference1Impl(ForagingMacroFeature.class, "instaMineBlocks", "getInstaMineBlocks()Z", 0), new MutablePropertyReference1Impl(ForagingMacroFeature.class, "useEtherwarpToTopBranches", "getUseEtherwarpToTopBranches()Z", 0), new PropertyReference1Impl(ForagingMacroFeature.class, "etherwarpRotationDurationMultiplier", "getEtherwarpRotationDurationMultiplier()Ljava/lang/Number;", 0), new PropertyReference1Impl(ForagingMacroFeature.class, "maxFigTreeSize", "getMaxFigTreeSize()I", 0), new PropertyReference1Impl(ForagingMacroFeature.class, "maxHelixTreeSize", "getMaxHelixTreeSize()I", 0), new PropertyReference1Impl(ForagingMacroFeature.class, "figAxeThrowThreshold", "getFigAxeThrowThreshold()Ljava/lang/Number;", 0), new PropertyReference1Impl(ForagingMacroFeature.class, "figTreeTimeout", "getFigTreeTimeout()Ljava/lang/Number;", 0), new PropertyReference1Impl(ForagingMacroFeature.class, "mangroveTreeTimeout", "getMangroveTreeTimeout()Ljava/lang/Number;", 0), new PropertyReference1Impl(ForagingMacroFeature.class, "helixTreeTimeout", "getHelixTreeTimeout()Ljava/lang/Number;", 0), new PropertyReference1Impl(ForagingMacroFeature.class, "approachingTreeTimeout", "getApproachingTreeTimeout()Ljava/lang/Number;", 0), new PropertyReference1Impl(ForagingMacroFeature.class, "routeMode", "getRouteMode()Z", 0), new PropertyReference1Impl(ForagingMacroFeature.class, "configuredRoute", "getConfiguredRoute()Lzip/nebula/client/config/setting/NamedSettingOption;", 0), new PropertyReference1Impl(ForagingMacroFeature.class, "skipWaypointsWithoutTreeCenter", "getSkipWaypointsWithoutTreeCenter()Z", 0), new PropertyReference1Impl(ForagingMacroFeature.class, "jungleWarpUnlocked", "getJungleWarpUnlocked()Z", 0), new PropertyReference1Impl(ForagingMacroFeature.class, "configuredReturnBackRoute", "getConfiguredReturnBackRoute()Lzip/nebula/client/config/setting/NamedSettingOption;", 0) };

    public static final SettingCategory generalCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "General", null, 2, null);

    public static final SettingCategory treeSelectionCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Tree Selection", null, 2, null);

    public static final SettingCategory miningCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Mining", null, 2, null);

    public static final SettingCategory movementCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Movement", null, 2, null);

    public static final SettingCategory figTreesCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Fig Trees", null, 2, null);

    public static final SettingCategory helixTreesCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Helix Trees", null, 2, null);

    public static final SettingCategory timeoutsCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Timeouts", null, 2, null);

    public static final SettingCategory routesCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Routes", null, 2, null);

    public static final SettingCategory returningCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Returning", null, 2, null);

    public static final MacroStatsTracker.NamedEntry treesChopped = INSTANCE.getSessionStats().getText("Trees Chopped");

    public static final MacroStatsTracker.NamedEntry whispers = INSTANCE.getSessionStats().getText("Whispers");

    public static final MacroStatsTracker.NamedEntry hOTFXP = INSTANCE.getSessionStats().getText("HOTF XP");

    public static final KeybindSetting toggleForagingMacroSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Foraging Macro", "Press this key to start or stop the foraging macro.", ((kotlin.jvm.functions.Function1) boolVal -> ForagingMacroFeature.onEnabled(((java.lang.Boolean) boolVal).booleanValue())), null, null, 48, null);

    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", "Shows trees chopped, rates, and foraging progress while the macro is running.", null, null, 24, null);

    public static final List foragingStats = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Foraging Stats", null, ((kotlin.jvm.functions.Function0) ForagingMacroFeature::isReadyExtra), null, ForagingMacroFeature.ForagingHudComposables.INSTANCE.getFunction(), 10, null));

    public static final ToggleSetting showSweepOverlaySetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Show Sweep Overlay", "Highlights the logs that your axe sweep can break from the block you are looking at.", null, null, 24, null);

    public static final DropdownSetting treeSelectorDelegate;

    public static final SliderSetting rotationDurationMultiplierSetting = SettingCategory.invokeWithDefaults(miningCategory, 0.7, "Rotation Duration Multiplier", "Controls how quickly the macro turns toward blocks. Lower is faster; higher is smoother and slower.", 0.1, 2.0, 1, null, null, null, 448, null);

    public static final ToggleSetting instaMineBlocksSetting = SettingCategory.invokeWithDefaults(miningCategory, false, "Insta Mine", "Starts the next block sooner instead of waiting to confirm that the last block broke. Only enable this if blocks are breaking reliably.", ((kotlin.jvm.functions.Function0) ForagingMacroFeature::isReadyAlt), null, 16, null);

    public static final MacroTravelSettings travel = new MacroTravelSettings(INSTANCE, ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Travel", null, 2, null));

    public static final SettingCategory beaconSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Beacon Solver", null, 2, null);

    public static final SettingCategory signalEnhancerSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Signal Enhancer Solver", null, 2, null);

    public static final ToggleSetting useEtherwarpToTopBranchesSetting = SettingCategory.invokeWithDefaults(movementCategory, true, "Etherwarp to Top Branches", "Uses AOTV etherwarp to reach upper branches on Galatea trees.", ((kotlin.jvm.functions.Function0) ForagingMacroFeature::isInactiveAux), null, 16, null);

    public static final SliderSetting etherwarpRotationDurationMultiplierSetting = SettingCategory.invokeWithDefaults(movementCategory, 0.7, "Etherwarp Rotation Duration Multiplier", "Controls how quickly the macro aims before etherwarping. Lower is faster; higher is smoother and slower.", 0.0, 2.0, 1, null, ((kotlin.jvm.functions.Function0) ForagingMacroFeature::isInactivePrimary), null, 320, null);

    public static final DropdownSetting maxFigTreeSizeDelegate;

    public static final DropdownSetting maxHelixTreeSizeDelegate;

    public static final SliderSetting figAxeThrowThresholdSetting = SettingCategory.invokeWithDefaults(figTreesCategory, 70, "Use Axe Throw After", "Use axe throw after this percent of a fig tree has been chopped. Set to 100 to disable it.", 10, 100, 0, null, ((kotlin.jvm.functions.Function0) ForagingMacroFeature::isReadyInitial), null, 352, null);

    public static final SliderSetting figTreeTimeoutSetting = SettingCategory.invokeWithDefaults(timeoutsCategory, 30, "Fig Tree Timeout", "Skip a fig tree if chopping it takes longer than this.", 20, 90, 0, DurationUnit.SECONDS, ((kotlin.jvm.functions.Function0) ForagingMacroFeature::isReadyCurrent), null, 288, null);

    public static final SliderSetting mangroveTreeTimeoutSetting = SettingCategory.invokeWithDefaults(timeoutsCategory, 50, "Mangrove Tree Timeout", "Skip a mangrove tree if chopping it takes longer than this.", 20, 90, 0, DurationUnit.SECONDS, ((kotlin.jvm.functions.Function0) ForagingMacroFeature::isReadyPending), null, 288, null);

    public static final SliderSetting helixTreeTimeoutSetting = SettingCategory.invokeWithDefaults(timeoutsCategory, 50, "Helix Tree Timeout", "Skip a helix tree if chopping it takes longer than this.", 20, 90, 0, DurationUnit.SECONDS, ((kotlin.jvm.functions.Function0) ForagingMacroFeature::isReadyPrimary), null, 288, null);

    public static final SliderSetting approachingTreeTimeoutSetting = SettingCategory.invokeWithDefaults(timeoutsCategory, 60, "Approach Timeout", "Skip a tree if the macro cannot get close to it within this time.", 20, 120, 0, DurationUnit.SECONDS, ((kotlin.jvm.functions.Function0) ForagingMacroFeature::isInactiveFallback), null, 288, null);

    public static final ToggleSetting routeModeSetting = SettingCategory.invokeWithDefaults(routesCategory, false, "Use Custom Route", "Follow a route between trees instead of picking the nearest tree.", ((kotlin.jvm.functions.Function0) ForagingMacroFeature::isInactiveExtra), null, 16, null);

    public static final RouteOptionSetting configuredRouteSetting = SettingCategory.invokeWithDefaultsExtra(routesCategory, null, "Route Name", "Route to follow.", Reflection.getOrCreateKotlinClass(ForagingRoute.class), true, ((kotlin.jvm.functions.Function0) ForagingMacroFeature::isInactive), null, 64, null);

    public static final ToggleSetting skipWaypointsWithoutTreeCenterSetting = SettingCategory.invokeWithDefaults(routesCategory, false, "Skip Route Stops Without Trees", "Ignore route stops that are not linked to a tree.", ((kotlin.jvm.functions.Function0) ForagingMacroFeature::isInactiveSecondary), null, 16, null);

    public static final ToggleSetting jungleWarpUnlockedSetting = SettingCategory.invokeWithDefaults(returningCategory, false, "Use Jungle Warp", "Warp directly to Jungle Island when returning there. Turn this off if the warp is not unlocked.", ((kotlin.jvm.functions.Function0) ForagingMacroFeature::isJungleIsland), null, 16, null);

    public static final RouteOptionSetting configuredReturnBackRouteSetting = SettingCategory.invokeWithDefaultsSecondary(returningCategory, null, "Custom Return Route", "Optional route to use when returning. Leave empty to use the built-in route.", Reflection.getOrCreateKotlinClass(NamedSettingOption.class), null, null, 48, null);

    public static final String LABEL = "There's no built-in route to this area, select a Custom Return Route in the " + INSTANCE.getMacroName() + " settings.";

    public static ForagingMacroFeature.Phase currentPhase = ForagingMacroFeature.Phase.IDLE;

    public static ForagingTreeStrategy foragingTreeStrategy;

    public static ConfigurableBlockSelector context;

    public static boolean enabled;

    public static boolean ENABLED;

    public static NamedSettingOption contextPrimary;

    public static RouteBase contextSecondary;

    public static List items = CollectionsKt.emptyList();

    public static final Cache cache = Caffeine.newBuilder().expireAfterWrite(30L, TimeUnit.SECONDS).build();

    public static final Cache cachePrimary = Caffeine.newBuilder().expireAfterWrite(1L, TimeUnit.SECONDS).build();

    public static final Cache cacheSecondary = Caffeine.newBuilder().expireAfterWrite(3L, TimeUnit.SECONDS).build();

    public static boolean enabledPrimary;

    public static List itemsPrimary;

    @Subscribe
    public final void onReceive(PacketEvent.Receive receive) {
        Packet packet = receive.getPacket();
        if (packet instanceof ClientboundSoundPacket) {
            ClientboundSoundPacket clientboundSoundPacket = (packet instanceof ClientboundSoundPacket ? (ClientboundSoundPacket) packet : null);
            if (Objects.equals(((SoundEvent) clientboundSoundPacket.getSound().value()).location().toString(), "minecraft:entity.player.attack.sweep")) {
                double x = clientboundSoundPacket.getX();
                double y = clientboundSoundPacket.getY();
                double z = clientboundSoundPacket.getZ();
                NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> ForagingMacroFeature.processDistance(x, y, z)));
            }
        }
    }

    public static final Unit onEnabled(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final boolean isJungleIsland() {
        return !Objects.equals(INSTANCE.resolveForest(), "Jungle Island");
    }

    public final boolean isReady() {
        int treeSelector = this.getTreeSelector();
        return ((7 <= treeSelector) && (treeSelector < 9)) || this.getTreeSelector() == 6 && this.getUseEtherwarpToTopBranches() && !this.isReadyFinal();
    }

    public final void applyIterable(Iterable iterable) {
        for (Object item : iterable) {
            BlockPos pos = (BlockPos) item;
            cachePrimary.put(pos, Unit.INSTANCE);
        }
    }

    private void updateState() {
        enabled = true;
        if (RouteExecutor.INSTANCE.isRunning() || MinecraftAccessor.getPlayer().onGround()) {
            if (contextPrimary == null) {
                NebulaChatLogger.processTextSecondary(this.getMacroName(), "No route configured!");
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            } else {
                NamedSettingOption namedSettingOption = contextPrimary;
                RouteExecutor.INSTANCE.processTargetPrimary(namedSettingOption, new RouteExecutor.RouteExecutorSettings(true, true, true, true, true, new PathfindingEngine.Settings(null, null, null, 0.0, null, null, 0.0, false, 0L, new WalkSettings(new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, false, 127, null), false, null, false, false, false, null, null, false, 0.0, null, 2046, null), null, null, null, null, null, null, false, 130559, null), new EtherwarpExecutorTask.EtherwarpSettings(new RotationSettings(this.getEtherwarpRotationDurationMultiplier().doubleValue(), false, false, null, null, null, null, 126, null), false, false, false, false, null, false, null, null, null, null, null, null, null, null, 32766, null), ((Runnable) ForagingMacroFeature::updateStatePrimary), ((Runnable) ForagingMacroFeature::updateStateSecondary)));
            }
        }
    }

    public final int getCount() {
        return switch(this.getMaxHelixTreeSize()) {
            case 0 ->
                80;
            case 1 ->
                180;
            default ->
                250;
        };
    }

    private NamedSettingOption getConfiguredRoute() {
        return (NamedSettingOption) configuredRouteSetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        if (foragingTreeStrategy != null) {
            foragingTreeStrategy.renderTreeOverlay(render3DEvent);
        }
    }

    public final boolean canHandleBlockPos(BlockPos pos, BlockState blockState) {
        if (cache.getIfPresent(pos) != null) {
            return false;
        } else {
            if (!this.getForagingBlock().getSecondaryItems().isEmpty()) {
                Iterable secondaryItems = this.getForagingBlock().getSecondaryItems();
                boolean flag;
                if (secondaryItems instanceof Collection && ((Collection) secondaryItems).isEmpty()) {
                    flag = true;
                } else {
                    Iterator it = secondaryItems.iterator();
                    flag = true;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        AABB bounds = (AABB) obj;
                        if (bounds.intersects(pos)) {
                            flag = false;
                            break;
                        }
                    }
                }
                if (flag) {
                    return false;
                }
            }
            Iterable primaryItems = this.getForagingBlock().getPrimaryItems();
            boolean matched;
            if (primaryItems instanceof Collection && ((Collection) primaryItems).isEmpty()) {
                matched = true;
            } else {
                Iterator it2 = primaryItems.iterator();
                matched = true;
                while (it2.hasNext()) {
                    Object item = it2.next();
                    AABB bounds2 = (AABB) item;
                    if (bounds2.intersects(pos)) {
                        matched = false;
                        break;
                    }
                }
            }
            return matched;
        }
    }

    public static final Iterable resolveIterableForBlockPos(BlockPos pos) {
        Iterable iterable = BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1));
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            BlockPos pos2 = (BlockPos) item;
            list.add(pos2.immutable());
        }
        return (List) list;
    }

    public static final boolean isReadyPrimary() {
        return INSTANCE.getTreeSelector() != 8;
    }

    private NamedSettingOption getConfiguredReturnBackRoute() {
        return (NamedSettingOption) configuredReturnBackRouteSetting.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
    }

    private String resolveForest() {
        return switch(this.getTreeSelector()) {
            case 0 ->
                "Forest";
            case 1 ->
                "Birch Park";
            case 2 ->
                "Spruce Woods";
            case 3 ->
                "Dark Thicket";
            case 4 ->
                "Savanna Woodland";
            case 5 ->
                "Jungle Island";
            case 6, 7, 8 ->
                null;
            default ->
                throw new IllegalArgumentException("Invalid tree selector: " + this.getTreeSelector());
        };
    }

    public static final double computeDistance(ForagingMacroFeature foragingMacroFeature, BlockPos pos, BlockPos pos2, BlockState blockState) {
        return foragingMacroFeature.resolveDistanceForBlockPos(pos, pos2, blockState);
    }

    public static final boolean isInactive() {
        return !INSTANCE.getRouteMode() || !INSTANCE.isReadyActive();
    }

    public static final boolean isInactivePrimary() {
        return !INSTANCE.isReadyActive();
    }

    public final Pair getPair() {
        this.updateStateAux();
        if (context != null) {
            BlockPos pos = context.selectBestTarget();
            if (pos != null) {
                BlockPos pos2 = pos;
                List list = TreeLogClusterScanner.computeItems(TreeLogClusterScanner.INSTANCE, pos2, this.getForagingBlock(), false, false, null, 16, null);
                return new Pair(pos2, CollectionsKt.toMutableSet(list));
            }
        }
        return null;
    }

    public final SettingCategory getBeaconSolverCategory() {
        return beaconSolverCategory;
    }

    public final BlockPos getBlockPos() {
        NamedSettingOption namedSettingOption = contextPrimary;
        if (!(namedSettingOption instanceof ForagingRoute)) {
            return null;
        } else {
            ForagingRoute foragingRoute = (namedSettingOption instanceof ForagingRoute ? (ForagingRoute) namedSettingOption : null);
            return foragingRoute.resolveBlockPos(RouteExecutor.INSTANCE.getPrimaryCount());
        }
    }

    @Override
    public void onFullPause() {
        this.resetTransientState();
    }

    @Override
    public void resetTransientState() {
        currentPhase = ForagingMacroFeature.Phase.IDLE;
        RouteExecutor.INSTANCE.processTarget();
        if (foragingTreeStrategy != null) {
            foragingTreeStrategy.stopTreeStrategy();
        }
        cache.invalidateAll();
        cachePrimary.invalidateAll();
        cacheSecondary.invalidateAll();
        enabled = false;
        ENABLED = false;
    }

    @Override
    public MacroTravelTask createReturnRoute() {
        return this.getTargetLocation() != null ? new ForagingMacroFeature.FailedNavigateEntry() : null;
    }

    public static final boolean isReadySecondary() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == INSTANCE.getConsumerCallback() && ((Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Foraging Camp") && Objects.equals(INSTANCE.resolveForest(), "Forest")) || (((Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Viking Longhouse") && Objects.equals(INSTANCE.resolveForest(), "Spruce Woods")) || ((Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Trials of Fire") && Objects.equals(INSTANCE.resolveForest(), "Dark Thicket") ? true : (Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Melody's Plateau") && Objects.equals(INSTANCE.resolveForest(), "Savanna Woodland") ? true : INSTANCE.resolveForest() == null || Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), INSTANCE.resolveForest())))))));
    }

    @Override
    public AreaRequirement getOverlayHud() {
        AreaRequirement areaRequirement = null;
        String str = this.resolveForest();
        if (str == null) {
            str = this.getConsumerCallback().getSecondaryText();
        }
        areaRequirement = new AreaRequirement(str, ((kotlin.jvm.functions.Function0) ForagingMacroFeature::isReadySecondary));
        return areaRequirement;
    }

    public final MacroStatsTracker.NamedEntry getWhispers() {
        return whispers;
    }

    public final boolean getShowSweepOverlay() {
        return (Boolean) showSweepOverlaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public final long getTimestamp() {
        return DurationKt.toDuration(this.getApproachingTreeTimeout().longValue(), DurationUnit.SECONDS);
    }

    public final double resolveDistanceForBlockPos(BlockPos pos) {
        return this.resolveDistanceForBlockPosAlt(pos, WorldUtils.getBlockStateOrCached(pos));
    }

    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        Packet packet = pre.getPacket();
        if (packet instanceof ClientboundBlockUpdatePacket) {
            ClientboundBlockUpdatePacket clientboundBlockUpdatePacket = (packet instanceof ClientboundBlockUpdatePacket ? (ClientboundBlockUpdatePacket) packet : null);
            if (foragingTreeStrategy != null) {
                ForagingTreeStrategy foragingTreeStrategy2 = foragingTreeStrategy;
                ForagingTreeCluster activeTreeTarget = foragingTreeStrategy2.getActiveTreeTarget();
                if (activeTreeTarget != null) {
                    ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
                    if (foragingTreeCluster.getItemSet().contains(clientboundBlockUpdatePacket.getPos())) {
                        if (!this.getForagingBlock().matchesState(clientboundBlockUpdatePacket.getBlockState()) && this.getForagingBlock().matchesState(WorldUtils.getLoadedBlockState(clientboundBlockUpdatePacket.getPos()))) {
                            if (Objects.equals(clientboundBlockUpdatePacket.getPos(), foragingTreeCluster.getBlockPos())) {
                                this.applyForagingTreeStrategy(foragingTreeStrategy2, foragingTreeCluster, clientboundBlockUpdatePacket.getPos());
                                return;
                            }
                            List list = (List) foragingTreeCluster.getLookupMap().remove(clientboundBlockUpdatePacket.getPos());
                            if (list != null) {
                                cache.put(clientboundBlockUpdatePacket.getPos(), Unit.INSTANCE);
                                INSTANCE.applyCollection(list);
                                return;
                            }
                        }
                        if (WorldUtils.getLoadedBlockState(clientboundBlockUpdatePacket.getPos()).isAir() && this.getForagingBlock().matchesState(clientboundBlockUpdatePacket.getBlockState())) {
                            NebulaChatLogger.processTextPrimary(this.getMacroName(), "Skipping this tree because the server keeps restoring its logs.");
                            foragingTreeStrategy2.tickTreeChopping();
                        }
                    }
                }
            }
        }
    }


    public final boolean getJungleWarpUnlocked() {
        return (Boolean) jungleWarpUnlockedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
    }

    public static final boolean isReadyFallback() {
        return INSTANCE.getTreeSelector() != 8;
    }

    public final boolean canHandleBlockPos(BlockPos pos) {
        return cache.getIfPresent(pos) == null && cachePrimary.getIfPresent(pos) == null && cacheSecondary.getIfPresent(pos) == null && this.getForagingBlock().matchesState(WorldUtils.getBlockStateOrCached(pos));
    }


    @Override
    public void onDisable() {
        RouteRenderingFeature.INSTANCE.setRouteData(contextSecondary);
        contextSecondary = null;
        contextPrimary = null;
        this.resetTransientState();
        foragingTreeStrategy = null;
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        ForagingTreeScanner.INSTANCE.invalidateTreeScanCache();
    }



    @Override
    public String getNoReturnReason() {
        return LABEL;
    }

    public final int getMaxHelixTreeSize() {
        return ((Number) maxHelixTreeSizeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8])).intValue();
    }

    public static final void processDistance(double doubleVal, double doubleVal2, double doubleVal3) {
        if (foragingTreeStrategy != null) {
            ForagingTreeStrategy foragingTreeStrategy2 = foragingTreeStrategy;
            ForagingTreeCluster activeTreeTarget = foragingTreeStrategy2.getActiveTreeTarget();
            if (activeTreeTarget != null) {
                ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
                BlockPos blockPos = foragingTreeCluster.getBlockPos();
                if (blockPos != null) {
                    BlockPos pos = foragingTreeCluster.getItemSet().contains(blockPos) && (WorldUtils.centerOf(blockPos).distanceToSqr(doubleVal, doubleVal2, doubleVal3) <= 64.0 || foragingTreeStrategy2 instanceof AbstractTreeChopper && ((AbstractTreeChopper) foragingTreeStrategy2).getBlacklistCache().getIfPresent(blockPos) != null && MinecraftAccessor.getPlayer().position().distanceToSqr(doubleVal, doubleVal2, doubleVal3) <= 4.0) ? blockPos : null;
                    if (pos != null) {
                        if (BlockMiningController.INSTANCE.isRunning() && Objects.equals(BlockMiningController.INSTANCE.getBlockPos(), pos) && INSTANCE.getForagingBlock().matchesState(WorldUtils.getLoadedBlockState(pos))) {
                            return;
                        }
                        INSTANCE.applyForagingTreeStrategy(foragingTreeStrategy2, foragingTreeCluster, pos);
                        foragingTreeStrategy2.resetTreeState();
                        return;
                    }
                }
            }
        }
    }

    public static final boolean isInactiveSecondary() {
        return !INSTANCE.getRouteMode() || !INSTANCE.isReadyActive();
    }

    public final Cache getCachePrimary() {
        return cachePrimary;
    }

    public static final void processDistancePrimary(double doubleVal, double doubleVal2, double doubleVal3) {
        boolean flag = false;
        if (foragingTreeStrategy != null) {
            ForagingTreeStrategy foragingTreeStrategy2 = foragingTreeStrategy;
            ForagingTreeCluster activeTreeTarget = foragingTreeStrategy2.getActiveTreeTarget();
            if (activeTreeTarget != null) {
                ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
                Iterable itemSet = foragingTreeCluster.getItemSet();
                boolean matched;
                if (itemSet instanceof Collection && ((Collection) itemSet).isEmpty()) {
                    matched = false;
                } else {
                    label107: {
                        for (Object item : itemSet) {
                            BlockPos pos = (BlockPos) item;
                            if (WorldUtils.centerOf(pos).distanceToSqr(doubleVal, doubleVal2, doubleVal3) <= 25.0) {
                                matched = true;
                                break label107;
                            }
                        }
                        matched = false;
                    }
                }
                boolean matched2;
                matched2 = matched;
                label79: if (foragingTreeStrategy2 instanceof AbstractTreeChopper) {
                    ForagingTreeScanner.MappedTree targetCluster = ((AbstractTreeChopper) foragingTreeStrategy2).getTargetCluster();
                    if (targetCluster != null) {
                        List blocks = targetCluster.getBlocks();
                        if (blocks != null) {
                            Iterable iterable = blocks;
                            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                                flag = false;
                            } else {
                                for (Object item2 : iterable) {
                                    BlockPos pos2 = (BlockPos) item2;
                                    if (WorldUtils.centerOf(pos2).distanceToSqr(doubleVal, doubleVal2, doubleVal3) <= 25.0) {
                                        flag = true;
                                        break label79;
                                    }
                                }
                                flag = false;
                            }
                            break label79;
                        }
                    }
                    flag = false;
                } else {
                    flag = false;
                }
                boolean matched3 = flag;
                if (matched2 || matched3) {
                    BlockPos pos3 = BlockPos.containing(doubleVal, doubleVal2, doubleVal3);
                    NebulaChatLogger.logText("Scrape particles near tree at " + pos3 + ", regenerating");
                    NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), "Skipping this tree because it is still regenerating.");
                    foragingTreeStrategy2.tickTreeChopping();
                }
            }
        }
    }

    public static final boolean isInactiveFallback() {
        return !INSTANCE.isReadyActive();
    }

    public static final boolean isInactiveExtra() {
        return !INSTANCE.isReadyActive();
    }

    @Override
    public boolean shouldReturnBack() {
        return enabled || (!(foragingTreeStrategy != null) || (foragingTreeStrategy.needsNewTreeTarget()));
    }

    private Number getFigTreeTimeout() {
        return (Number) figTreeTimeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    public final long getTimestampPrimary() {
        return switch(this.getTreeSelector()) {
            case 6 ->
                DurationKt.toDuration(this.getFigTreeTimeout().longValue(), DurationUnit.SECONDS);
            case 7 ->
                DurationKt.toDuration(this.getMangroveTreeTimeout().longValue(), DurationUnit.SECONDS);
            case 8 ->
                DurationKt.toDuration(this.getHelixTreeTimeout().longValue(), DurationUnit.SECONDS);
            default ->
                DurationKt.toDuration(30, DurationUnit.SECONDS);
        };
    }

    public static final boolean matchesSeenSet(HashSet set, BlockPos pos) {
        return !set.contains(pos) && INSTANCE.getForagingBlock().matchesState(WorldUtils.getLoadedBlockState(pos));
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleForagingMacroSetting;
    }

    public static final boolean isReadyExtra() {
        return INSTANCE.getShowHud();
    }

    public final ForagingBlock getForagingBlock() {
        return switch(this.getTreeSelector()) {
            case 0 ->
                ForagingTreeRegistry.HubTrees.INSTANCE.getOAK();
            case 1 ->
                ForagingTreeRegistry.ParkTrees.INSTANCE.getBIRCH();
            case 2 ->
                ForagingTreeRegistry.ParkTrees.INSTANCE.getSPRUCE();
            case 3 ->
                ForagingTreeRegistry.ParkTrees.INSTANCE.getDARK_OAK();
            case 4 ->
                ForagingTreeRegistry.ParkTrees.INSTANCE.getACACIA();
            case 5 ->
                ForagingTreeRegistry.ParkTrees.INSTANCE.getJUNGLE();
            case 6 ->
                ForagingTreeRegistry.GalateaTrees.INSTANCE.getFIG();
            case 7 ->
                ForagingTreeRegistry.GalateaTrees.INSTANCE.getMANGROVE();
            case 8 ->
                ForagingTreeRegistry.GalateaTrees.INSTANCE.getHELIX();
            default ->
                throw new IllegalArgumentException("Invalid tree selector: " + this.getTreeSelector());
        };
    }

    @Override
    public boolean onEnable() {
        RouteBase selectedRoute = null;
        if (this.isReadyCached()) {
            NamedSettingOption configured = this.getConfiguredRoute();
            if (configured == null) {
                NebulaChatLogger.processTextSecondary(this.getMacroName(), "No route configured!");
                return false;
            } else if (configured instanceof RouteBase routeBase) {
                selectedRoute = routeBase;
            } else if (configured instanceof MultiRoute multiRoute) {
                RouteBase picked = (RouteBase) CollectionsKt.randomOrNull(multiRoute.getRoutes(), Random.Default);
                if (picked == null) {
                    NebulaChatLogger.processTextSecondary(this.getMacroName(), "The configured route does not contain any routes!");
                    return false;
                }
                selectedRoute = picked;
            } else {
                throw new NoWhenBranchMatchedException();
            }
        }

        if (ForagingAxeManager.INSTANCE.getIndex() == null) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "Unable to find any axe in the hotbar!");
            return false;
        }

        if (this.isReadyActive() && this.isReady()) {
            String[] teleportIds = new String[] { "ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END" };
            if (SkyBlockMenuHelper.INSTANCE.resolveCount(teleportIds) == null) {
                int selector = this.getTreeSelector();
                if (selector == 7) {
                    NebulaChatLogger.processTextSecondary(this.getMacroName(), "Unable to find AOTV/AOTE in the hotbar!");
                    return false;
                }
                if (selector == 8) {
                    NebulaChatLogger.processTextSecondary(this.getMacroName(), "Helix foraging requires an AOTV/AOTE with Etherwarp in the hotbar!");
                    return false;
                }
                NebulaChatLogger.processTextSecondary(
                    this.getMacroName(),
                    "Unable to find AOTV/AOTE in the hotbar! Disabling Etherwarp to Top Branches feature..."
                );
                this.setUseEtherwarpToTopBranches(false);
            }
        }

        context = this.getContext();
        foragingTreeStrategy = switch (this.getTreeSelector()) {
            case 6 -> new FigTreeHarvester();
            case 7 -> new MangroveTreeHarvester();
            case 8 -> new HelixTreeHarvester();
            default -> new HubParkForagingStrategy();
        };

        if (selectedRoute != null) {
            contextPrimary = selectedRoute;
            contextSecondary = RouteRenderingFeature.INSTANCE.getRouteData();
            RouteRenderingFeature.INSTANCE.setRouteData(selectedRoute);
        }

        ForagingAxeManager.INSTANCE.hasState();
        currentPhase = ForagingMacroFeature.Phase.FETCHING_SWEEP;
        enabledPrimary = true;
        if (this.isReadyActive()) {
            ForagingTreeScanner.INSTANCE.scanTreesForBlockType(this.getForagingBlock());
        }
        return true;
    }

    public static final void updateStatePrimary() {
        ForagingTreeStrategy foragingTreeStrategy2 = foragingTreeStrategy;
        AbstractTreeChopper abstractTreeChopper = foragingTreeStrategy2 instanceof AbstractTreeChopper ? (AbstractTreeChopper) foragingTreeStrategy2 : null;
        NamedSettingOption namedSettingOption = contextPrimary;
        ForagingRoute foragingRoute = namedSettingOption instanceof ForagingRoute ? (ForagingRoute) namedSettingOption : null;
        int primaryCount = RouteExecutor.INSTANCE.getPrimaryCount();
        boolean flag = foragingRoute != null && INSTANCE.getSkipWaypointsWithoutTreeCenter() && !foragingRoute.canHandleCount(primaryCount);
        if (!flag && abstractTreeChopper != null && abstractTreeChopper.hasAlternativeTree()) {
            enabled = false;
        }
        ENABLED = false;
    }

    public final Number getEtherwarpRotationDurationMultiplier() {
        return (Number) etherwarpRotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    private void applyForagingTreeStrategy(ForagingTreeStrategy foragingTreeStrategy2, ForagingTreeCluster foragingTreeCluster, BlockPos pos) {
        cache.put(pos, Unit.INSTANCE);
        if (foragingTreeStrategy2 instanceof HubParkForagingStrategy) {
            this.applyIterablePrimary(foragingTreeCluster.getPrimaryItemSet());
        } else {
            this.applyCollection(foragingTreeCluster.getPrimaryItemSet());
        }
    }

    public static final boolean isReadyAux() {
        return INSTANCE.getTreeSelector() != 6;
    }

    public static final void updateStateSecondary() {
        if (ENABLED) {
            INSTANCE.updateStateNext();
        } else {
            NebulaChatLogger.logText(INSTANCE.getMacroName(), "Route failure, retrying");
            cachePrimary.invalidateAll();
            ENABLED = true;
            enabled = false;
        }
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        NamedSettingOption configuredReturnBackRoute = this.getConfiguredReturnBackRoute();
        if (configuredReturnBackRoute == null) {
            configuredReturnBackRoute = ForagingAxeManager.INSTANCE.resolveTarget(this.getConsumerCallback(), this.resolveForest());
        }
        return configuredReturnBackRoute;
    }

    public static final boolean matchesPlayer(Player player) {
        return !Objects.equals(player, MinecraftAccessor.getPlayer());
    }


    public final boolean isReadyNext() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if ((player != null) && (player.isPassenger())) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            return false;
        } else if (SkyBlockProfileTracker.INSTANCE.getEntry() != this.getConsumerCallback() || SkyBlockProfileTracker.INSTANCE.isAltActive() && SkyBlockProfileTracker.INSTANCE.isFallbackActive() && PathfindingMapCache.INSTANCE.isActive()) {
            if ((Boolean) this.getOverlayHud().getPredicate().invoke()) {
                if (currentPhase == ForagingMacroFeature.Phase.IDLE) {
                    currentPhase = ForagingMacroFeature.Phase.FORAGING;
                }
                return true;
            } else {
                this.returnOrStop("Left the foraging area.");
                return false;
            }
        } else {
            return false;
        }
    }

    private Number getMangroveTreeTimeout() {
        return (Number) mangroveTreeTimeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    public final void applyLabel(String str) {
        if (NebulaClient.INSTANCE.hasRole(Role.Alpha)) {
            NebulaChatLogger.logText(this.getMacroName(), str);
        }
    }

    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
    }

    public static final Unit onItems(List list, Set set) {
        Iterable iterable = list;
        int idx;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            idx = 0;
        } else {
            int index = 0;
            for (Object item : iterable) {
                BlockPos pos = (BlockPos) item;
                if (!INSTANCE.getForagingBlock().matchesState(WorldUtils.getLoadedBlockState(pos))) {
                    if (++index < 0) {
                        CollectionsKt.throwCountOverflow();
                    }
                }
            }
            idx = index;
        }
        int index2 = idx;
        Iterable iterable2 = set;
        if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
            idx = 0;
        } else {
            int index3 = 0;
            for (Object item2 : iterable2) {
                BlockPos pos2 = (BlockPos) item2;
                if (!INSTANCE.getForagingBlock().matchesState(WorldUtils.getLoadedBlockState(pos2))) {
                    if (++index3 < 0) {
                        CollectionsKt.throwCountOverflow();
                    }
                }
            }
            idx = index3;
        }
        int index4 = idx;
        double distance = ForagingStatsFetcher.INSTANCE.getDistance();
        int count = list.size();
        int count2 = set.size();
        int index5 = count;
        double value = distance;
        INSTANCE.applyLabel("Sweep check (Sweep " + value + "): " + index2 + "/" + index5 + " predicted logs broke, " + index4 + "/" + count2 + " next to them broke too");
        return Unit.INSTANCE;
    }

    public final BlockMiningController.MiningSettings computeConsumerCallback(Runnable task, Runnable task2) {
        BlockMiningController.MiningSettings miningSettings;
        boolean flag;
        label20: {
            if (this.getInstaMineBlocks()) {
                int treeSelector = this.getTreeSelector();
                if (!(7 <= treeSelector) || (treeSelector >= 9)) {
                    flag = true;
                    break label20;
                }
            }
            flag = false;
        }
        miningSettings = new BlockMiningController.MiningSettings(flag, 4.2, this.getRotationDurationMultiplier().doubleValue(), task, task2);
        return miningSettings;
    }

    public final int getMaxFigTreeSize() {
        return ((Number) maxFigTreeSizeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7])).intValue();
    }

    private void setUseEtherwarpToTopBranches(boolean flag) {
        useEtherwarpToTopBranchesSetting.setValueDelegate(this, DELEGATED_PROPERTIES[5], Boolean.valueOf(flag));
    }

    public static final double computeDistance(ForagingMacroFeature foragingMacroFeature, BlockPos pos, BlockState blockState) {
        return foragingMacroFeature.resolveDistanceForBlockPosAlt(pos, blockState);
    }

    private int getTreeSelector() {
        return ((Number) treeSelectorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
    }

    public final SettingCategory getSignalEnhancerSolverCategory() {
        return signalEnhancerSolverCategory;
    }

    public final List getItems() {
        return items;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return generalCategory;
    }

    private double resolveDistanceForBlockPos(BlockPos pos, BlockPos pos2, BlockState blockState) {
        double distance2 = MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.centerOf(pos2));
        Rotation rotation = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos2), null, 2, null);
        float amount = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos), null, 2, null).computeDistance(rotation);
        double value = distance2 + this.resolveDistanceForBlockPos(pos2, amount);
        Iterable iterable = items;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            label42: {
                for (Object item : iterable) {
                    Player player = (Player) item;
                    if (player.position().distanceToSqr(WorldUtils.centerOf(pos2)) < 100.0) {
                        flag = true;
                        break label42;
                    }
                }
                flag = false;
            }
        }
        if (flag) {
            value += 1000.0;
        }
        return value;
    }


    private ConfigurableBlockSelector getContext() {
        double value = this.isReadyActive() ? 60.0 : 50.0;
        return new ConfigurableBlockSelector(value, SetsKt.setOf(this.getForagingBlock()), ((kotlin.jvm.functions.Function2) (_a0, _a1) -> ((ForagingMacroFeature) (this)).canHandleBlockPos(((BlockPos) _a0), ((BlockState) _a1))), ((kotlin.jvm.functions.Function2) (_a0, _a1) -> ForagingMacroFeature.computeDistance((ForagingMacroFeature) (this), ((BlockPos) _a0), ((BlockState) _a1))), ((kotlin.jvm.functions.Function3) (_a0, _a1, _a2) -> ForagingMacroFeature.computeDistance((ForagingMacroFeature) (this), ((BlockPos) _a0), ((BlockPos) _a1), ((BlockState) _a2))));
    }










    @Override
    public List getFeatureSettings() {
        return foragingStats;
    }

    public static final boolean isReadyAlt() {
        int treeSelector = INSTANCE.getTreeSelector();
        return (7 <= treeSelector) && (treeSelector < 9);
    }

    public final double resolveDistanceForBlockPos(BlockPos pos, float floatVal) {
        double value = 0.0;
        BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(pos.above());
        BlockState blockStateOrCached2 = WorldUtils.getBlockStateOrCached(pos.below());
        if (this.getForagingBlock().matchesState(blockStateOrCached2)) {
            BlockState blockStateOrCached3 = WorldUtils.getBlockStateOrCached(pos.below(2));
            value += this.getForagingBlock().matchesState(blockStateOrCached3) ? 30.0 : (!blockStateOrCached3.isAir() && !(blockStateOrCached2.getBlock() instanceof LeavesBlock) ? -15.0 : 10.0);
        } else if (!this.getForagingBlock().matchesState(blockStateOrCached) && !blockStateOrCached2.isAir() && !(blockStateOrCached2.getBlock() instanceof LeavesBlock)) {
            value -= 15.0;
        }
        value += (double) floatVal / 3.0;
        value += WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), WorldUtils.centerOf(pos)) * (double) 2;
        return value + Math.abs(MinecraftAccessor.getPlayer().position().y - (double) pos.getY()) * 1.3;
    }

    private boolean isReadyActive() {
        return this.getTreeSelector() >= 6;
    }

    public ForagingMacroFeature() {
        super("Foraging Macro", ForagingModule.INSTANCE, null, 0L, 12, null);
    }

    static {
SettingCategory settingCategory = treeSelectionCategory;
        String[] strs = new String[] { "Hub (Oak)", "The Park (Birch)", "The Park (Spruce)", "The Park (Dark Oak)", "The Park (Acacia)", "The Park (Jungle)", "Galatea (Fig)", "Galatea (Mangrove)", "Torrhus Canyon (Helix)" };
        treeSelectorDelegate = SettingCategory.invokeWithDefaultsExtra(settingCategory, 0, "Tree Type", "Choose which island and wood type the macro should farm.", strs, null, null, 48, null);
        settingCategory = figTreesCategory;
        String[] strs2 = new String[] { "Small Only", "Medium & Small", "All (Not recommended)" };
        maxFigTreeSizeDelegate = SettingCategory.invokeWithDefaultsExtra(settingCategory, 1, "Allowed Fig Tree Size", "Skip fig trees larger than this.", strs2, ((kotlin.jvm.functions.Function0) ForagingMacroFeature::isReadyAux), null, 32, null);
        settingCategory = helixTreesCategory;
        String[] strs3 = new String[] { "Small Only", "Medium & Small", "All (Not recommended)" };
        maxHelixTreeSizeDelegate = SettingCategory.invokeWithDefaultsExtra(settingCategory, 1, "Allowed Helix Tree Size", "Skip helix trees larger than this.", strs3, ((kotlin.jvm.functions.Function0) ForagingMacroFeature::isReadyFallback), null, 32, null);
    }

    public static final CharSequence resolveTextForLabel(String str) {
        String text;
        if (str.length() > 0) {
            StringBuilder sb = new StringBuilder();
            char ch = str.charAt(0);
            StringBuilder stringBuilder = sb;
            byte sizeDp = 0;
            StringBuilder stringBuilder2 = stringBuilder.append(CharsKt.titlecase(ch));
            sizeDp = 1;
            text = stringBuilder2.append(str.substring(sizeDp)).toString();
        } else {
            text = str;
        }
        return text;
    }

    @Subscribe
    public final void onReceiveAlt(PacketEvent.Receive receive) {
        Packet packet = receive.getPacket();
        if (packet instanceof ClientboundLevelParticlesPacket) {
            ClientboundLevelParticlesPacket clientboundLevelParticlesPacket = (packet instanceof ClientboundLevelParticlesPacket ? (ClientboundLevelParticlesPacket) packet : null);
            if (Objects.equals(clientboundLevelParticlesPacket.getParticle().getType(), ParticleTypes.SCRAPE.getType())) {
                double x = clientboundLevelParticlesPacket.getX();
                double y = clientboundLevelParticlesPacket.getY();
                double z = clientboundLevelParticlesPacket.getZ();
                NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> ForagingMacroFeature.processDistancePrimary(x, y, z)));
            }
        }
    }

@Subscribe
    public final void onReceiveExtra(ChatEvent.Receive receive) {
        String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (str.toLowerCase(Locale.ROOT).startsWith("not enough soulflow")) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "Not enough Soulflow! Disabling the macro...");
            DesktopNotificationService.INSTANCE.processText(this.getMacroName(), "Not enough Soulflow! Disabling the macro...");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
        } else {
            if (foragingTreeStrategy != null) {
                ForagingTreeCluster activeTreeTarget = foragingTreeStrategy.getActiveTreeTarget();
                if (activeTreeTarget != null) {
                    ForagingTreeCluster foragingTreeCluster = activeTreeTarget;
                    if (!str.startsWith("PETALFALL! You felled the entire") && !str.startsWith("WOODPECKER! You felled the entire") && !str.startsWith("TIMBER! You felled the entire")) {
                        if (foragingTreeCluster.getBlockPos() == null) {
                            return;
                        }
                        if (!str.startsWith("You cannot damage a tree while it is regenerating!") && !str.startsWith("You tried to cut the protected Tree")) {
                            return;
                        }
                        NebulaChatLogger.logText(this.getMacroName(), "Tree is protected or regenerating, ignoring...");
                        if (foragingTreeStrategy != null) {
                            foragingTreeStrategy.tickTreeChopping();
                        }
                        return;
                    }
                    NebulaChatLogger.logText(this.getMacroName(), "Tree fully felled, moving on...");
                    treesChopped.applyDistance(1.0);
                    if (foragingTreeStrategy != null) {
                        foragingTreeStrategy.tickTreeChopping();
                    }
                    return;
                }
            }
        }
    }

    private boolean getSkipWaypointsWithoutTreeCenter() {
        return (Boolean) skipWaypointsWithoutTreeCenterSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return travel;
    }

    public static final void updateStateFallback() {
        currentPhase = ForagingMacroFeature.Phase.FORAGING;
    }

    public final Cache getCacheSecondary() {
        return cacheSecondary;
    }

    public final MacroStatsTracker.NamedEntry getHOTFXP() {
        return hOTFXP;
    }

    public final Number getRotationDurationMultiplier() {
        return (Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public final boolean isReadyCached() {
        return this.getRouteMode() && this.isReadyActive();
    }

    public final ConfigurableBlockSelector getContextAlt() {
        return context;
    }

    public final Number getFigAxeThrowThreshold() {
        return (Number) figAxeThrowThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    public final String getLabel() {
        String text = BeaconSolverFeature.INSTANCE.resolveTuningThe();
        if (text == null) {
            CharSequence text2 = currentPhase.name().toLowerCase(Locale.ROOT);
            String[] strs = new String[] { "_" };
            text = KotlinStringUtils.joinToString(KotlinStdlib.splitStrings(text2, strs, false, 0, 6), " ", ((kotlin.jvm.functions.Function1) str -> ForagingMacroFeature.resolveTextForLabel((java.lang.String) str)));
        }
        return text;
    }

    public final MacroStatsTracker.NamedEntry getTreesChopped() {
        return treesChopped;
    }

    private SkyBlockProfileTracker.Stage getConsumerCallback() {
        int treeSelector = this.getTreeSelector();
        SkyBlockProfileTracker.Stage stage;
        if ((0 <= treeSelector) && (treeSelector < 1)) {
            stage = SkyBlockProfileTracker.Stage.HUB;
        } else if ((1 <= treeSelector) && (treeSelector < 6)) {
            stage = SkyBlockProfileTracker.Stage.THE_PARK;
        } else if ((6 <= treeSelector) && (treeSelector < 8)) {
            stage = SkyBlockProfileTracker.Stage.GALATEA;
        } else {
            if (treeSelector != 8) {
                throw new IllegalArgumentException("Invalid tree selector: " + this.getTreeSelector());
            }
            stage = SkyBlockProfileTracker.Stage.TORRHUS_CANYON;
        }
        return stage;
    }

    private boolean getRouteMode() {
        return (Boolean) routeModeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
    }

    public final boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public final void applyCollection(Collection collection) {
        Iterable iterable = collection;
        for (Object item : iterable) {
            BlockPos pos = (BlockPos) item;
            cacheSecondary.put(pos, Unit.INSTANCE);
        }
        this.applyItems(CollectionsKt.toList(collection));
    }

    public final void applyIterablePrimary(Iterable iterable) {
        for (Object item : iterable) {
            BlockPos pos = (BlockPos) item;
            cache.put(pos, Unit.INSTANCE);
        }
    }

    private void updateStateExtra() {
        ForagingTreeScanner.INSTANCE.scanTreesWithFilter(this.getForagingBlock(), ((kotlin.jvm.functions.Function1) str -> ForagingMacroFeature.onLabel((java.lang.String) str)));
    }

    private void applyItems(List list) {
        if (NebulaClient.INSTANCE.hasRole(Role.Alpha) && !list.isEmpty() && !Objects.equals(list, itemsPrimary)) {
            itemsPrimary = list;
            HashSet set = CollectionsKt.toHashSet(list);
            Set set2 = SequencesKt.toSet(SequencesKt.filter(SequencesKt.flatMapIterable(CollectionsKt.asSequence(list), ((kotlin.jvm.functions.Function1) pos -> ForagingMacroFeature.resolveIterableForBlockPos((BlockPos) pos))), ((kotlin.jvm.functions.Function1) pos -> ForagingMacroFeature.matchesSeenSet(set, (BlockPos) pos))));
            TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(40, ((kotlin.jvm.functions.Function0) () -> ForagingMacroFeature.onItems(list, set2)));
        }
    }

    public final void updateStateAux() {
        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
        double value = 100.0;
        AABB bounds = new AABB(eyePosition.x - value - (double) 1, eyePosition.y - value - (double) 1, eyePosition.z - value - (double) 1, eyePosition.x + value + (double) 1, eyePosition.y + value + (double) 1, eyePosition.z + value + (double) 1);
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        items = SequencesKt.toList(SequencesKt.filter(SequencesKt.filter(SequencesKt.filter(sequence, ForagingMacroFeature.ConsumerCallbackPrimary.INSTANCE), new ForagingMacroFeature.ConsumerCallback(eyePosition, value)), ((kotlin.jvm.functions.Function1) player -> ForagingMacroFeature.matchesPlayer((Player) player))));
    }

    public static final Unit onLabel(String str) {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), str);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    public static final boolean isReadyPending() {
        return INSTANCE.getTreeSelector() != 7;
    }

    public static final boolean isReadyCurrent() {
        return INSTANCE.getTreeSelector() != 6;
    }

    public static final boolean isReadyInitial() {
        return INSTANCE.getTreeSelector() != 6;
    }

    private void updateStateNext() {
        String str = "Failed to execute route! Disabling the macro...";
        NebulaChatLogger.processTextSecondary(this.getMacroName(), str);
        DesktopNotificationService.INSTANCE.processText(this.getMacroName(), str);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
    }

    public static final SkyBlockProfileTracker.Stage computeConsumerCallback(ForagingMacroFeature foragingMacroFeature) {
        return foragingMacroFeature.getConsumerCallback();
    }

    private boolean getUseEtherwarpToTopBranches() {
        return (Boolean) useEtherwarpToTopBranchesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public final Cache getCache() {
        return cache;
    }

    public final ForagingTreeStrategy getForagingTreeStrategy() {
        return foragingTreeStrategy;
    }

    private boolean isReadyFinal() {
        return this.getTreeSelector() == 6 && this.getMaxFigTreeSize() == 0;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (enabledPrimary) {
            if (SkyBlockProfileTracker.INSTANCE.isAltActive()) {
                if (this.isReadyActive() && ForagingTreeScanner.INSTANCE.getItems().isEmpty()) {
                    this.updateStateExtra();
                } else {
                    enabledPrimary = false;
                    currentPhase = ForagingMacroFeature.Phase.FETCHING_SWEEP;
                    ForagingStatsFetcher.INSTANCE.applyTask(((Runnable) ForagingMacroFeature::updateStateFallback));
                }
            }
        } else if (currentPhase != ForagingMacroFeature.Phase.FETCHING_SWEEP && this.isReadyNext()) {
            if (currentPhase == ForagingMacroFeature.Phase.FORAGING) {
                if (PrimalFearHandlerFeature.INSTANCE.shouldFearHandlerNow()) {
                    PrimalFearHandlerFeature.INSTANCE.updateFearHandlerDirect();
                } else if (JerryHandlerFeature.INSTANCE.shouldJerryHandlerNow()) {
                    JerryHandlerFeature.INSTANCE.updateJerryHandlerNow();
                } else {
                    if (this.isReadyCached()) {
                        ForagingTreeStrategy foragingTreeStrategy2 = foragingTreeStrategy;
                        AbstractTreeChopper abstractTreeChopper = foragingTreeStrategy2 instanceof AbstractTreeChopper ? (AbstractTreeChopper) foragingTreeStrategy2 : null;
                        if (!enabled && (abstractTreeChopper != null ? abstractTreeChopper.getActiveTreeTarget() : null) != null) {
                            abstractTreeChopper.tickTreeMovement();
                        } else {
                            this.updateState();
                        }
                    } else if (foragingTreeStrategy != null) {
                        foragingTreeStrategy.tickTreeMovement();
                    }
                }
            }
        }
    }


    public final boolean isForaging() {
        return currentPhase == ForagingMacroFeature.Phase.FORAGING;
    }

    private double resolveDistanceForBlockPosAlt(BlockPos pos, BlockState blockState) {
        double distance2 = MinecraftAccessor.getPlayer().position().distanceTo(WorldUtils.centerOf(pos));
        Rotation rotation = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(pos), null, 2, null);
        float amount = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, MinecraftAccessor.getPlayer().getEyePosition(), null, 2, null).computeDistance(rotation);
        double value = distance2 + this.resolveDistanceForBlockPos(pos, amount);
        value += Random.Default.nextDouble(15.0);
        Vec3 vec = WorldUtils.centerOf(pos);
        Iterable iterable = items;
        int idx;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            idx = 0;
        } else {
            int index = 0;
            for (Object item : iterable) {
                Player player = (Player) item;
                if (player.position().distanceToSqr(vec) < 36.0) {
                    if (++index < 0) {
                        CollectionsKt.throwCountOverflow();
                    }
                }
            }
            idx = index;
        }
        int index2 = idx;
        value += (double) (index2 * 10);
        iterable = items;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            idx = 0;
        } else {
            int index3 = 0;
            for (Object item2 : iterable) {
                Player player2 = (Player) item2;
                if (player2.position().distanceToSqr(vec) < 196.0) {
                    if (++index3 < 0) {
                        CollectionsKt.throwCountOverflow();
                    }
                }
            }
            idx = index3;
        }
        index2 = idx;
        return value + (double) (index2 * 4);
    }

    public final boolean getInstaMineBlocks() {
        return (Boolean) instaMineBlocksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public static final boolean isInactiveAux() {
        return !INSTANCE.isReadyActive() || INSTANCE.getTreeSelector() == 8;
    }

    private Number getApproachingTreeTimeout() {
        return (Number) approachingTreeTimeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
    }

    public final int getCountPrimary() {
        return switch(this.getMaxFigTreeSize()) {
            case 0 ->
                120;
            case 1 ->
                210;
            default ->
                400;
        };
    }

    private Number getHelixTreeTimeout() {
        return (Number) helixTreeTimeoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
    }

    public static final class ConsumerCallback implements Function1 {

        public final Vec3 vec;

        public final double distance;

        public ConsumerCallback(Vec3 vec2, double distance2) {
            this.vec = vec2;
            this.distance = distance2;
        }

        public final Boolean resolveFlagForEntity(Entity entity) {
            return entity.position().distanceTo(this.vec) < this.distance;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlagForEntity((Entity) obj);
        }
    }


    public static final class FailedNavigateEntry implements MacroTravelTask {

        public boolean enabled;

        public Function0 function;

        @Override
        public void start(Function0 action, Function1 callback) {
            if (!this.enabled) {
                if (this.function == null) {
                    ClientEventBus.processPayloadPrimary(this);
                }
                this.function = action;
                this.applyFunction(action, callback);
            }
        }

        private void applyFunction(Function0 action, Function1 callback) {
            NamedSettingOption targetLocation2 = ForagingMacroFeature.INSTANCE.getTargetLocation();
            if (targetLocation2 == null) {
                this.updateState();
                callback.invoke(ForagingMacroFeature.INSTANCE.getNoReturnReason());
            } else {
                NamedSettingOption namedSettingOption = targetLocation2;
                RouteExecutor.INSTANCE.processTarget(namedSettingOption, new RouteExecutor.RouteExecutorSettings(false, false, true, false, ForagingMacroFeature.INSTANCE.getJungleWarpUnlocked() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_PARK || SkyBlockProfileTracker.INSTANCE.getEntry() != ForagingMacroFeature.computeConsumerCallback(ForagingMacroFeature.INSTANCE), ((Runnable) () -> ForagingMacroFeature.FailedNavigateEntry.processFailedNavigateEntry(this, action)), ((Runnable) () -> ForagingMacroFeature.FailedNavigateEntry.processFailedNavigateEntry(this, callback, action))));
            }
        }

        @Override
        public void cancel() {
            this.enabled = true;
            this.updateState();
            RouteExecutor.INSTANCE.stopTask();
        }

        private void updateState() {
            this.function = null;
            ClientEventBus.processPayload(this);
        }

        @Subscribe
        public final void onStart(ClientTickEvent.Start start) {
            if (this.function != null) {
                Function0 function2 = this.function;
                if (SkyBlockProfileTracker.INSTANCE.isAltActive() && SkyBlockProfileTracker.INSTANCE.isFallbackActive() && PathfindingMapCache.INSTANCE.isActive() && (Boolean) ForagingMacroFeature.INSTANCE.getOverlayHud().getPredicate().invoke()) {
                    this.cancel();
                    PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                    function2.invoke();
                }
            }
        }

        public static final void processFailedNavigateEntry(ForagingMacroFeature.FailedNavigateEntry failedNavigateEntry, Function0 action) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            failedNavigateEntry.updateState();
            action.invoke();
        }

        public static final Unit onFailedNavigateEntry(ForagingMacroFeature.FailedNavigateEntry failedNavigateEntry, Function0 action, Function1 callback) {
            failedNavigateEntry.start(action, callback);
            return Unit.INSTANCE;
        }

        public static final void processFailedNavigateEntry(ForagingMacroFeature.FailedNavigateEntry failedNavigateEntry, Function1 callback, Function0 action) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (!(player != null) || (!player.isPassenger())) {
                player = MinecraftAccessor.getPlayer();
                if ((player != null) && (player.onGround())) {
                    failedNavigateEntry.updateState();
                    callback.invoke("Failed to navigate to area!");
                    return;
                }
            }
            TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(1, ((kotlin.jvm.functions.Function0) () -> ForagingMacroFeature.FailedNavigateEntry.onFailedNavigateEntry(failedNavigateEntry, action, callback)));
        }
    }

    public static enum Phase {

        IDLE, FETCHING_SWEEP, FORAGING;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }


    public static final class ConsumerCallbackPrimary implements Function1 {

        public static final ForagingMacroFeature.ConsumerCallbackPrimary INSTANCE = new ForagingMacroFeature.ConsumerCallbackPrimary();

        public final Boolean resolveFlagForPayload(Object obj) {
            return obj instanceof Player;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlagForPayload(obj);
        }
    }


   public final static class ForagingHudComposables {
      public static final ForagingMacroFeature.ForagingHudComposables INSTANCE = new ForagingMacroFeature.ForagingHudComposables();
      public static Function2 function = ComposableLambdaKt.composableLambdaInstance(1864902409, false, ((kotlin.jvm.functions.Function2) (composer, number) -> ForagingMacroFeature.ForagingHudComposables.composeContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit composeContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            ForagingMacroFeature.ForagingHudComposables.ForagingMacroHudView.renderSection(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getFunction() {
         return function;
      }

      public final static class ForagingMacroHudView {
         @Composable
         @ComposableTarget(
            applier = "androidx.compose.ui.UiComposable"
         )
         public static final void renderSection(Composer composer2, int idx) {
            composer2 = composer2.startRestartGroup(1672199521);
            if (composer2.shouldExecute(idx != 0, idx & 1)) {
               HudLayoutRegistry.INSTANCE.getTimestamp();
               String str = "Foraging Macro";
               String text = "stone_axe.png";
               Object obj = null;
               String fightingPrimal = PrimalFearHandlerFeature.INSTANCE.getFightingPrimal();
               if (fightingPrimal == null) {
                  fightingPrimal = JerryHandlerFeature.INSTANCE.getKillingJerry();
                  if (fightingPrimal == null) {
                     ForagingTreeStrategy foragingTreeStrategy2 = ForagingMacroFeature.INSTANCE.getForagingTreeStrategy();
                     fightingPrimal = foragingTreeStrategy2 != null ? foragingTreeStrategy2.getStrategyStatusText() : null;
                     if (fightingPrimal == null) {
                        fightingPrimal = ForagingMacroFeature.INSTANCE.getLabel();
                     }
                  }
               }

               long val = 0L;
               Object cachedValue = composer2.rememberedValue();
               Object item;
               if (cachedValue == Composer.Companion.getEmpty()) {
                  long val2 = 0L;
                  String text2 = fightingPrimal;
                  Object item2 = null;
                  String text3 = "stone_axe.png";
                  String text4 = "Foraging Macro";
                  Function0 action = ForagingMacroFeature.ForagingHudComposables.ForagingMacroHudView::getRatio;
                  str = text4;
                  text = text3;
                  obj = item2;
                  fightingPrimal = text2;
                  val = val2;
                  composer2.updateRememberedValue(action);
                  item = action;
               } else {
                  item = cachedValue;
               }

               MacroHudComponents.renderSection(
                  str,
                  text,
                  (Painter)obj,
                  fightingPrimal,
                  val,
                  (Function0)item,
                  null,
                  0.0F,
                  true,
                  false,
                  ForagingMacroFeature.ForagingHudComposables.ForagingMacroHudView.ForagingStatsSection.INSTANCE.getFunction(),
                  composer2,
                  100859958,
                  6,
                  724
               );
            } else {
               composer2.skipToGroupEnd();
            }

            ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
            if (scopeUpdateScope != null) {
               scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ForagingMacroFeature.ForagingHudComposables.ForagingMacroHudView.composeContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
            }
         }

         public static final float getRatio() {
            return MacroHudComponents.getFactor(SkillXpTracker.CombatOption.Foraging);
         }

         public static final Unit composeContent(int idx, Composer composer, int changed) {
            renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
            return Unit.INSTANCE;
         }

         public final static class ForagingStatsSection {
            public static final ForagingMacroFeature.ForagingHudComposables.ForagingMacroHudView.ForagingStatsSection INSTANCE = new ForagingMacroFeature.ForagingHudComposables.ForagingMacroHudView.ForagingStatsSection();
            public static Function3 function = ComposableLambdaKt.composableLambdaInstance(-962183360, false, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> ForagingMacroFeature.ForagingHudComposables.ForagingMacroHudView.ForagingStatsSection.composeContent((androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

            public final Function3 getFunction() {
               return function;
            }

            @Composable
            @ComposableTarget(
               applier = "androidx.compose.ui.UiComposable"
            )
            public static final Unit composeContent(ColumnScope columnScope, Composer composer, int idx) {
               if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
                  String str = "%,.0f";
                  Object[] objs = new Object[]{ForagingMacroFeature.INSTANCE.getTreesChopped().getDistancePrimary()};
                  MacroHudComponents.renderSection("Trees / HR", String.format(str, objs), 0L, composer, 6, 4);
                  HudStat[] hudStats = new HudStat[4];
                  String text = "%,d";
                  Object[] objs2 = new Object[]{(int)ForagingMacroFeature.INSTANCE.getTreesChopped().getDistance()};
                  hudStats[0] = new HudStat("Trees Chopped", String.format(text, objs2));
                  hudStats[1] = ForagingMacroFeature.INSTANCE.getHOTFXP().getDistance() > 0.0
                     ? MacroHudComponents.resolveText("HOTF XP", ForagingMacroFeature.INSTANCE.getHOTFXP())
                     : new HudStat("HOTF XP", "N/A");
                  hudStats[2] = MacroHudComponents.resolveText("Whispers", ForagingMacroFeature.INSTANCE.getWhispers());
                  hudStats[3] = MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Foraging);
                  List list = CollectionsKt.listOf(hudStats);
                  HudStat[] hudStats2 = new HudStat[]{
                     MacroHudComponents.createSessionTime(ForagingMacroFeature.INSTANCE.getSessionStats()), MacroHudComponents.resolveTarget(), null, null
                  };
                  HudStat hudStat = null;
                  String text2;
                  if (ForagingMacroFeature.ForagingHudComposables.ForagingMacroHudView.ForagingStatsSection.HotfSessionTracker.INSTANCE.getUiState() > 0L) {
                     String text3 = "%,d";
                     objs2 = new Object[]{ForagingMacroFeature.ForagingHudComposables.ForagingMacroHudView.ForagingStatsSection.HotfSessionTracker.INSTANCE.getUiState()};
                     text2 = String.format(text3, objs2);
                  } else {
                     text2 = "N/A";
                  }

                  hudStat = new HudStat("Whispers (Total)", text2);
                  hudStats2[2] = hudStat;
                  hudStats2[3] = MacroHudComponents.getState(SkillXpTracker.CombatOption.Foraging);
                  MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOfNotNull(hudStats2), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
               } else {
                  composer.skipToGroupEnd();
               }

               return Unit.INSTANCE;
            }

            public final static class HotfSessionTracker {
               public static final ForagingMacroFeature.ForagingHudComposables.ForagingMacroHudView.ForagingStatsSection.HotfSessionTracker INSTANCE = new ForagingMacroFeature.ForagingHudComposables.ForagingMacroHudView.ForagingStatsSection.HotfSessionTracker();
               public static final Regex MATCH_PATTERN = new Regex("(?:Forest|Desert) Whispers: ([\\d,.]+[kKmM]?)");
               public static final MutableState uiState = ComposeStateUtils.mutableStateOf(0L);
               public static boolean enabled;

               private boolean isReady() {
                  SkyBlockProfileTracker.Stage entry = SkyBlockProfileTracker.INSTANCE.getEntry();
                  SkyBlockProfileTracker.Stage[] stages = new SkyBlockProfileTracker.Stage[]{SkyBlockProfileTracker.Stage.GALATEA, SkyBlockProfileTracker.Stage.TORRHUS_CANYON};
                  return NebulaRuntime.isPayloadAlt(entry, stages);
               }

               private void parseText(String str) {
                  MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, str);
                  if (match != null) {
                     MatchResult match2 = match;
                     long val = INSTANCE.resolveTimestampForLabel((String)match2.getGroupValues().get(1));
                     if (val > 0L) {
                        INSTANCE.setUiState(val);
                     }
                  }
               }

               @Subscribe
               public final void onReceive(ChatEvent.Receive receive) {
                  String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
                  if (str.contains("rewards gained!")) {
                     MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
                     MacroStatsTracker.NamedEntry namedEntry;
                     if (Objects.equals(activeMacro, ForagingMacroFeature.INSTANCE) && ForagingMacroFeature.INSTANCE.getSessionStats().isState()) {
                        namedEntry = ForagingMacroFeature.INSTANCE.getWhispers();
                     } else {
                        if (!Objects.equals(activeMacro, LushlilacFeature.INSTANCE) || !LushlilacFeature.INSTANCE.getSessionStats().isState()) {
                           return;
                        }

                        namedEntry = LushlilacFeature.INSTANCE.getWhispers();
                     }

                     MacroStatsTracker.NamedEntry namedEntry2 = namedEntry;
                     Iterable siblings = receive.getMessage().getSiblings();
                     Collection list = new ArrayList();

                     for (Object item : siblings) {
                        Component component = (Component)item;
                        HoverEvent hoverEvent = component.getStyle().getHoverEvent();
                        if (hoverEvent != null) {
                           HoverEvent hoverEvent2 = hoverEvent;
                           list.add(hoverEvent2);
                        }
                     }

                     siblings = (List)list;
                     list = new ArrayList();

                     for (Object item2 : siblings) {
                        if (item2 instanceof ShowText) {
                           list.add(item2);
                        }
                     }

                     siblings = (List)list;

                     for (Object item3 : siblings) {
                        ShowText showText = (ShowText)item3;
                        String text = showText.value().getString();
                        CharSequence text2 = text;
                        String[] strs = new String[]{"\n", "\\n"};

                        for (String text3 : ((Iterable<java.lang.String>)(KotlinStdlib.splitStrings(text2, strs, false, 0, 6)))) {
                           String text4 = StringsKt.trim(NebulaRuntime.parseTextSecondary(text3)).toString();
                           int idx = KotlinReflectBridge.StringsKt_lastIndexOf$default(text4, " x", 0, false, 6, null);
                           if (idx >= 0) {
                              String text5 = text4.substring(0, idx);
                              String text6 = text4.substring(idx + 2);
                              Long parsedLong = StringsKt.toLongOrNull(text6.replace(",", ""));
                              if (parsedLong != null) {
                                 long val = parsedLong;
                                 switch (text5.hashCode()) {
                                    case 892066012:
                                       if (!text5.equals("Desert Whispers")) {
                                          continue;
                                       }
                                       break;
                                    case 1643002324:
                                       if (!text5.equals("Forest Whispers")) {
                                          continue;
                                       }
                                       break;
                                    case 1694958161:
                                       if (text5.equals("HOTF Experience") && Objects.equals(activeMacro, ForagingMacroFeature.INSTANCE)) {
                                          ForagingMacroFeature.INSTANCE.getHOTFXP().applyDistance((double)val);
                                       }
                                    default:
                                       continue;
                                 }

                                 namedEntry2.applyDistance((double)val);
                              }
                           }
                        }
                     }
                  }
               }

               private void setUiState(long longVal) {
                  MutableState state = uiState;
                  Long val = longVal;
                  state.setValue(val);
               }

               private long resolveTimestampForLabel(String str) {
                  String text = str.replace(",", "");
                  double value = StringsKt.endsWith(text, "m", true) ? 1000000.0 : (StringsKt.endsWith(text, "k", true) ? 1000.0 : 1.0);
                  char[] chs = new char[]{'k', 'K', 'm', 'M'};
                  Double parsedDouble = StringsKt.toDoubleOrNull(StringsKt.trimEnd(text, chs));
                  if (parsedDouble != null) {
                     double value2 = parsedDouble;
                     return (long)(value2 * value);
                  } else {
                     return 0L;
                  }
               }

               @Subscribe
               public final void onStart(ClientTickEvent.Start start) {
                  if (!this.isReady()) {
                     enabled = false;
                  } else if (!enabled) {
                     enabled = true;
                     Iterable strippedLines = TabListManager.INSTANCE.getStrippedLines();

                     for (Object item : strippedLines) {
                        String str = (String)item;
                        this.parseText(str);
                     }
                  }
               }

               @Subscribe
               public final void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
                  if (this.isReady()) {
                     Iterable items2 = tabListUpdateEvent.getItems();

                     for (Object item : items2) {
                        Component component = (Component)item;
                        INSTANCE.parseText(component.getString());
                     }
                  }
               }

               public final long getUiState() {
                  androidx.compose.runtime.State state = uiState;
                  return ((Number)state.getValue()).longValue();
               }
            }
         }
      }
   }
}
