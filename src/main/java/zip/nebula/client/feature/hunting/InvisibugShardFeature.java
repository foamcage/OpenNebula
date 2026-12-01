package zip.nebula.client.feature.hunting;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.painter.Painter;
import java.util.Arrays;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.world.BlockQueryUtil;
import net.minecraft.world.phys.HitResult;
public final class InvisibugShardFeature extends SkyblockMacroBase implements FeatureBase {

    public static final InvisibugShardFeature INSTANCE = new InvisibugShardFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);

    public static final Role role = Role.Premium;

    public static final KeybindSetting toggle = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle " + INSTANCE.getMacroName(), null, ((kotlin.jvm.functions.Function1) boolVal -> InvisibugShardFeature.handleInvisibugShard(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null);

    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);

    public static final List INVISIBUG_STATS = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Invisibug Stats", null, ((kotlin.jvm.functions.Function0) InvisibugShardFeature::shouldInvisibugShardNow), null, InvisibugShardFeature.InvisibugHudSingletons.INSTANCE.getComposableContent(), 10, null));

    public static final MacroTravelSettings travelController;

    public static final ToggleSetting swapLobbyOnOutOfManaSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Swap Lobby When Out of Mana", null, null, null, 28, null);

    public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 0.5, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null);

    public static final MacroStatsTracker.NamedEntry shardsStat = INSTANCE.getSessionStats().getText("Shards");

    public static final NamedSettingOption targetDefault = new IslandRoute("Default", SkyBlockProfileTracker.Stage.GALATEA, CollectionsKt.listOf(new WaitForPositionWaypoint(new BlockPos(-548, 108, -23), 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS))));

    public static final AreaRequirement component = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.GALATEA);

    public static InvisibugShardFeature.MacroState approaching = InvisibugShardFeature.MacroState.SEARCHING;

    public static Integer count;

    public static Vec3 targetPosition;

    public static final ArrayDeque queue = new ArrayDeque();

    public static Integer activeCount;

    public static RotationHandle rotationHandle;

    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(8, DurationUnit.SECONDS));

    public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(DurationKt.toDuration(8, DurationUnit.SECONDS));

    public static final CooldownTimer currentTimeoutTimer = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));

    public static final Cache lookupCache = Caffeine.newBuilder().expireAfterWrite(2L, TimeUnit.MINUTES).build();

    public static final Cache activeLookupCache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();

    public static final Regex DURATION_SECONDS_REGEX = new Regex("You caught (?:an|x(\\d+)) Invisibug Shards?!");

    public static final List ITEMS;

    public static int selectedIndex = -1;

    public static int counter;

    public static boolean active;

    public static final void dispatchActionCallback(Function0 action) {
        action.invoke();
    }

    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (!HuntingAntiStuck.INSTANCE.canHandleLabel(str, this)) {
            MatchResult match = KotlinStringUtils.regexFind(DURATION_SECONDS_REGEX, str);
            if (match != null) {
                MatchResult match2 = match;
                Integer parsedInt = StringsKt.toIntOrNull((String) match2.getGroupValues().get(1));
                int idx = parsedInt != null ? parsedInt : 1;
                shardsStat.applyDistance((double) idx);
                Integer intVal = activeCount;
                activeCount = null;
                if (intVal != null) {
                    int index = intVal.intValue();
                    lookupCache.put(index, true);
                }
                if (intVal != null) {
                    Integer intVal2 = count;
                    int index2 = intVal;
                    if (intVal2 != null && intVal2 == index2) {
                        this.clearRuntimeState();
                    }
                }
            }
        }
    }

    public static final Unit handleInvisibugShardFeature(InvisibugShardFeature invisibugShardFeature) {
        handleInvisibugShardFeature(invisibugShardFeature, false, 1, null);
        return Unit.INSTANCE;
    }

    @Override
    public void resetTransientState() {
        HuntingAntiStuck.INSTANCE.resetState();
        active = false;
        approaching = InvisibugShardFeature.MacroState.SEARCHING;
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
        this.updateInvisibugShardDirect();
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return component;
    }

    private Number getRotationDurationMultiplier() {
        return (Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfbd6e0} ({@code Java_zip_nebula_client_lIlIIllIIllllIIlIlIllllIlIIlIIIIlIIllllllllllIIllIIIIIlIIIlIIIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIlIIllIIllllIIlIlIllllIlIIlIIIIlIIllllllllllIIllIIIIIlIIIlIIIII}
     * @jniSymbol {@code lIIIIIlllIIlIIlIlIlIlllIIllllIlIIlIIlIIIIlIIIIlIIlIIllllIlIIlIlI}
    */
    @Override
    public native boolean onWarp();

    private void handleArmorStand(ArmorStand armorStand, Player player) {
        selectedIndex = -1;
        counter = 0;
        count = armorStand.getId();
        targetPosition = armorStand.position();
        BlockPos pos = armorStand.blockPosition();
        double value = MobHeadTextureUtil.resolveDistanceForPlayerPrimary(player);
        queue.clear();
        ArrayDeque arrayDeque = queue;
        Set set = SetsKt.createSetBuilder();
        Set set2 = set;
        ArrayDeque arrayDeque2 = arrayDeque;
        for (int i = -6; i < 7; i++) {
            for (int j = -6; j < 7; j++) {
                double value2 = Math.hypot((double) i, (double) j);
                if ((1.5 <= value2) && (value2 <= 6.0)) {
                    for (int k = 1; -12 < k; k--) {
                        BlockPos pos2 = pos.offset(i, k, j);
                        if (RaycastUtil.INSTANCE.isValidEtherwarpTarget(pos2) && INSTANCE.computePosition(WorldUtils.topCenterOf(pos2).add(0.0, value, 0.0), armorStand)) {
                            set2.add(pos2);
                            break;
                        }
                    }
                }
            }
        }
        Iterable iterable = SetsKt.build(set);
        Comparator distanceComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            BlockPos cmpPos = (BlockPos) _cmpA1;
            Comparable cmpComparable = WorldUtils.topCenterOf(cmpPos).distanceTo((armorStand).position());
            cmpPos = (BlockPos) _cmpB1;
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(cmpComparable2, WorldUtils.topCenterOf(cmpPos).distanceTo((armorStand).position()));
        });
        arrayDeque2.addAll(CollectionsKt.take(CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
            int cmpIdx = (distanceComparator).compare(_cmpA2, _cmpB2);
            int cmpIdx2;
            if (cmpIdx != 0) {
                cmpIdx2 = cmpIdx;
            } else {
                BlockPos cmpPos2 = (BlockPos) _cmpA2;
                Comparable cmpComparable3 = cmpPos2.distToCenterSqr((player).position());
                cmpPos2 = (BlockPos) _cmpB2;
                Comparable cmpComparable22 = cmpComparable3;
                cmpIdx2 = ComparisonsKt.compareValues(cmpComparable22, cmpPos2.distToCenterSqr((player).position()));
            }
            return cmpIdx2;
        })), 3));
        if (queue.isEmpty()) {
            lookupCache.put(armorStand.getId(), true);
        } else {
            timeoutTimer.setBaseDuration(this.getTravelConfig().isState() ? DurationKt.toDuration(8, DurationUnit.SECONDS) : DurationKt.toDuration(30, DurationUnit.SECONDS));
            timeoutTimer.reset();
            approaching = InvisibugShardFeature.MacroState.APPROACHING;
            this.handleArmorStand(armorStand);
        }
    }

    private boolean shouldInvisibugShard() {
        if (SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getSelectedItem()).endsWith("_LASSO")) {
            return true;
        } else {
            String[] strs = new String[] { "_LASSO" };
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
            if (intVal != null) {
                int idx = intVal;
                if (SkyBlockItemUtils.resolveItems(MinecraftAccessor.getPlayer().getInventory().getItem(idx)).contains("Part of a Toolkit")) {
                    NebulaChatLogger.processTextSecondary(this.getMacroName(), "You must disable Shift + Right-Click ability from your lasso by removing it from the Hunting Toolkit! Skyblock Menu -> Storage -> Toolkits");
                    return false;
                } else {
                    HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "invisibugshard-lasso", null, 4, null);
                    return true;
                }
            } else {
                NebulaChatLogger.processTextSecondary(this.getMacroName(), "You don't have lasso in your hotbar!");
                return false;
            }
        }
    }

    public static final void handleText(String str, BlockPos pos, Function0 action) {
        if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), INSTANCE) && !INSTANCE.isPaused() && MinecraftAccessor.getPlayer() != null) {
            if (!INSTANCE.getSwapLobbyOnOutOfMana() || !HuntingAntiStuck.INSTANCE.isNotEnough(str, INSTANCE)) {
                activeLookupCache.put(pos, Unit.INSTANCE);
                action.invoke();
            }
        }
    }

    private boolean getSwapLobbyOnOutOfMana() {
        return (Boolean) swapLobbyOnOutOfManaSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }


    private boolean canInvisibugShard(int idx) {
        return Objects.equals(lookupCache.getIfPresent(idx), true);
    }

    private void handleArmorStand(ArmorStand armorStand) {
        if (this.computeArmorStand(armorStand)) {
            this.updateInvisibugShard();
        } else {
            BlockPos pos2 = MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer());
            if (CollectionsKt.removeAll(queue, ((kotlin.jvm.functions.Function1) pos -> InvisibugShardFeature.canBlockPos(pos2, (BlockPos) pos))) && queue.isEmpty()) {
                lookupCache.put(armorStand.getId(), true);
                this.clearRuntimeState();
            } else if (queue.isEmpty()) {
                lookupCache.put(armorStand.getId(), true);
                this.clearRuntimeState();
            } else {
                Iterable iterable = queue;
                Collection list = new ArrayList();
                for (Object item : iterable) {
                    BlockPos pos3 = (BlockPos) item;
                    if (!activeLookupCache.asMap().keySet().contains(pos3) && RaycastUtil.INSTANCE.isValidEtherwarpTarget(pos3)) {
                        list.add(item);
                    }
                }
                List list2 = (List) list;
                if (list2.isEmpty()) {
                    lookupCache.put(armorStand.getId(), true);
                    this.clearRuntimeState();
                } else {
                    this.handleItems(list2, ((kotlin.jvm.functions.Function0) () -> InvisibugShardFeature.handleArmorStandNow(armorStand)), ((kotlin.jvm.functions.Function0) InvisibugShardFeature::updateInvisibugShardSafe));
                }
            }
        }
    }


    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfbd6e0} ({@code Java_zip_nebula_client_lIlIIllIIllllIIlIlIllllIlIIlIIIIlIIllllllllllIIllIIIIIlIIIlIIIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIlIIllIIllllIIlIlIllllIlIIlIIIIlIIllllllllllIIllIIIIIlIIIlIIIII}
     * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
    @Override
    public native void onDisable();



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
        this.updateInvisibugShardDirect();
        approaching = InvisibugShardFeature.MacroState.SEARCHING;
    }

    private void updateInvisibugShard() {
        if (!this.shouldInvisibugShard()) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "You don't have lasso in your hotbar!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
        } else {
            activeTimeoutTimer.reset();
            approaching = InvisibugShardFeature.MacroState.CATCHING;
        }
    }

    public final MacroStatsTracker.NamedEntry getShardsStat() {
        return shardsStat;
    }

    @Subscribe(priority = -25)
    private void onStart(ClientTickEvent.Start start) {
        ArmorStand armorStand = null;
        if (SkyBlockMenuHelper.INSTANCE.getTextAlt() != null) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        } else if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GALATEA && SkyBlockProfileTracker.INSTANCE.isFallbackActive() && !this.isPaused()) {
            Object player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = ((LocalPlayer) player);
                List list = SequencesKt.toList(MobHeadTextureUtil.getSequence());
                Iterable iterable = list;
                int idx = 0;
                Collection list2 = new ArrayList();
                int index = 0;
                for (Object item : iterable) {
                    if (item instanceof ArmorStand) {
                        list2.add(item);
                    }
                }
                iterable = (List) list2;
                idx = 0;
                boolean flag;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    flag = false;
                } else {
                    Iterator it = iterable.iterator();
                    flag = false;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        ArmorStand armorStand2 = (ArmorStand) obj;
                        if (player2.distanceToSqr(armorStand2) <= 400.0 && Objects.equals(StringsKt.trim(NebulaRuntime.parseTextSecondary(armorStand2.getName().getString())).toString(), "REEL")) {
                            flag = true;
                            break;
                        }
                    }
                }
                if (flag) {
                    SkyblockMacroBase.swapLobbyWithDefaults(this, SkyBlockProfileTracker.Stage.HUB, null, null, 6, null);
                } else if (!HuntingAntiStuck.INSTANCE.isReady()) {
                    if (active && !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                        active = false;
                        idx = player2.getBlockX() - 3;
                        int index2 = player2.getBlockX() + 3;
                        int index3 = player2.getBlockY() - 4;
                        index = player2.getBlockY() + 2;
                        int index4 = player2.getBlockZ() - 3;
                        int index5 = player2.getBlockZ() + 3;
                        List list3 = new ArrayList();
                        int index6 = idx;
                        int index7 = index3;
                        int index8 = index4;
                        int index9 = index2;
                        int index10 = index;
                        int index11 = index5;
                        CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
                        BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index6, index7, index8, index9, index10, index11, mutableBlockEntry -> {
                            BlockState blockState = mutableBlockEntry.state;
                            BlockPos pos = mutableBlockEntry.pos;
                            double distSq = WorldUtils.topCenterOf(pos).distanceToSqr(player2.position());
                            if (((1.0 <= distSq) && (distSq <= 9.0)) && blockState.isCollisionShapeFullBlock(MinecraftAccessor.getLevel(), pos) && WorldUtils.getBlockStateOrCached(pos.above()).isAir() && WorldUtils.getBlockStateOrCached(pos.above(2)).isAir()) {
                                list3.add(mutableBlockEntry.toImmutablePos());
                            }
                        });
                        BlockPos pos2 = (BlockPos) CollectionsKt.randomOrNull(list3, Random.Default);
                        if (pos2 != null) {
                            PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(pos2), null, new PathfindingEngine.Settings(((Runnable) InvisibugShardFeature::updateInvisibugShardNow), ((kotlin.jvm.functions.Function1) str -> InvisibugShardFeature.handleText((java.lang.String) str))), null, 10, null);
                        } else {
                            HuntingAntiStuck.INSTANCE.updateState();
                        }
                    } else {
                        label684: {
                            Integer intVal = count;
                            if (intVal != null) {
                                index = intVal.intValue();
                                Iterable iterable2 = list;
                                Collection list4 = new ArrayList();
                                for (Object item2 : iterable2) {
                                    if (item2 instanceof ArmorStand) {
                                        list4.add(item2);
                                    }
                                }
                                iterable2 = (List) list4;
                                Iterator it2 = iterable2.iterator();
                                player = null;
                                while (it2.hasNext()) {
                                    Object item9 = it2.next();
                                    ArmorStand armorStand3 = (ArmorStand) item9;
                                    if (armorStand3.getId() == index && INSTANCE.canArmorStand(armorStand3)) {
                                        player = item9;
                                        break;
                                    }
                                }
                                Object armorStand4 = (player);
                                if (armorStand4 != null) {
                                    targetPosition = ((ArmorStand) armorStand4).position();
                                    armorStand = ((ArmorStand) armorStand4);
                                    break label684;
                                }
                            }
                            armorStand = null;
                        }
                        ArmorStand armorStand5 = armorStand;
                        if (approaching == InvisibugShardFeature.MacroState.CATCHING && armorStand5 == null) {
                            if (!this.hasInvisibugShard()) {
                                if (count != null) {
                                    int index12 = count.intValue();
                                    lookupCache.put(index12, true);
                                    if (activeCount != null && activeCount == index12) {
                                        activeCount = null;
                                    }
                                } else {
                                    player = null;
                                }
                                this.clearRuntimeState();
                            }
                        } else if (approaching != InvisibugShardFeature.MacroState.SEARCHING && armorStand5 == null) {
                            if (!this.hasInvisibugShard()) {
                                this.clearRuntimeState();
                            }
                        } else if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                            if (approaching == InvisibugShardFeature.MacroState.SEARCHING) {
                                Iterable iterable3 = list;
                                Collection list5 = new ArrayList();
                                for (Object item3 : iterable3) {
                                    if (item3 instanceof ArmorStand) {
                                        list5.add(item3);
                                    }
                                }
                                iterable3 = (List) list5;
                                list5 = new ArrayList();
                                for (Object item4 : iterable3) {
                                    ArmorStand armorStand6 = (ArmorStand) item4;
                                    if (INSTANCE.canArmorStand(armorStand6) && !INSTANCE.canInvisibugShard(armorStand6.getId())) {
                                        list5.add(item4);
                                    }
                                }
                                iterable3 = (List) list5;
                                Iterator it3 = iterable3.iterator();
                                if (!it3.hasNext()) {
                                    player = null;
                                } else {
                                    Object item10 = it3.next();
                                    if (!it3.hasNext()) {
                                        player = item10;
                                    } else {
                                        ArmorStand armorStand7 = (ArmorStand) item10;
                                        double distSq2 = player2.distanceToSqr(armorStand7);
                                        do {
                                            Object item11 = it3.next();
                                            ArmorStand armorStand8 = (ArmorStand) item11;
                                            double distSq3 = player2.distanceToSqr(armorStand8);
                                            if (Double.compare(distSq2, distSq3) > 0) {
                                                item10 = item11;
                                                distSq2 = distSq3;
                                            }
                                        } while (it3.hasNext());
                                        player = item10;
                                    }
                                }
                                Object armorStand9 = (player);
                                if (armorStand9 != null) {
                                    PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                                    this.handleArmorStand(((ArmorStand) armorStand9), player2);
                                    return;
                                }
                                BlockPos pos3 = (BlockPos) queue.firstOrNull();
                                if (pos3 == null) {
                                    pos3 = (BlockPos) CollectionsKt.getOrNull(ITEMS, selectedIndex);
                                }
                                if ((pos3 != null ? pos3.distToCenterSqr(player2.position()) : Double.MAX_VALUE) < 100.0) {
                                    PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                                    handleInvisibugShardFeature(this, false, 1, null);
                                    return;
                                }
                            }
                            if (armorStand5 != null && this.computeArmorStand(armorStand5)) {
                                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                                this.shouldInvisibugShard();
                                this.updateInvisibugShard();
                            }
                        } else {
                            switch(approaching) {
                                case SEARCHING:
                                    Iterable iterable4 = list;
                                    boolean matched = false;
                                    Collection list6 = new ArrayList();
                                    boolean matched2 = false;
                                    for (Object item5 : iterable4) {
                                        if (item5 instanceof ArmorStand) {
                                            list6.add(item5);
                                        }
                                    }
                                    Iterable iterable5 = (List) list6;
                                    matched = false;
                                    list6 = new ArrayList();
                                    matched2 = false;
                                    for (Object item6 : iterable5) {
                                        ArmorStand armorStand10 = (ArmorStand) item6;
                                        if (INSTANCE.canArmorStand(armorStand10)) {
                                            list6.add(item6);
                                        }
                                    }
                                    List list7 = (List) list6;
                                    Iterable iterable6 = list7;
                                    boolean matched3 = false;
                                    Collection list8 = new ArrayList();
                                    int index13 = 0;
                                    for (Object item7 : iterable6) {
                                        ArmorStand armorStand11 = (ArmorStand) item7;
                                        if (!INSTANCE.canInvisibugShard(armorStand11.getId())) {
                                            list8.add(item7);
                                        }
                                    }
                                    iterable6 = (List) list8;
                                    boolean matched4 = false;
                                    Iterator it4 = iterable6.iterator();
                                    if (!it4.hasNext()) {
                                        player = null;
                                    } else {
                                        Object item12 = it4.next();
                                        if (!it4.hasNext()) {
                                            player = item12;
                                        } else {
                                            ArmorStand armorStand12 = (ArmorStand) item12;
                                            Comparable comparable = player2.distanceToSqr(armorStand12);
                                            do {
                                                Object item13 = it4.next();
                                                ArmorStand armorStand13 = (ArmorStand) item13;
                                                Comparable comparable2 = player2.distanceToSqr(armorStand13);
                                                if (comparable.compareTo(comparable2) > 0) {
                                                    item12 = item13;
                                                    comparable = comparable2;
                                                }
                                            } while (it4.hasNext());
                                            player = item12;
                                        }
                                    }
                                    Object armorStand14 = (player);
                                    if ((ArmorStand)(player) == null) {
                                        matched2 = false;
                                        if (selectedIndex == -1) {
                                            Iterable indices = CollectionsKt.getIndices(ITEMS);
                                            index13 = 0;
                                            Iterator it5 = indices.iterator();
                                            if (!it5.hasNext()) {
                                                player = null;
                                            } else {
                                                Object item14 = it5.next();
                                                if (!it5.hasNext()) {
                                                    player = item14;
                                                } else {
                                                    int index14 = ((Number) item14).intValue();
                                                    double value = ((BlockPos) ITEMS.get(index14)).distToCenterSqr(MinecraftAccessor.getPlayer().position());
                                                    do {
                                                        Object item15 = it5.next();
                                                        int index15 = ((Number) item15).intValue();
                                                        double value2 = ((BlockPos) ITEMS.get(index15)).distToCenterSqr(MinecraftAccessor.getPlayer().position());
                                                        if (Double.compare(value, value2) > 0) {
                                                            item14 = item15;
                                                            value = value2;
                                                        }
                                                    } while (it5.hasNext());
                                                    player = item14;
                                                }
                                            }
                                            selectedIndex = (java.lang.Integer)(player) != null ? (java.lang.Integer)(player) : 0;
                                        }
                                        if (queue.isEmpty()) {
                                            int index16 = ((BlockPos) ITEMS.get(selectedIndex)).getX() - 10;
                                            index13 = ((BlockPos) ITEMS.get(selectedIndex)).getX() + 10;
                                            int index17 = ((BlockPos) ITEMS.get(selectedIndex)).getY() - 3;
                                            int index18 = ((BlockPos) ITEMS.get(selectedIndex)).getY() + 5;
                                            int index19 = ((BlockPos) ITEMS.get(selectedIndex)).getZ() - 10;
                                            int index20 = ((BlockPos) ITEMS.get(selectedIndex)).getZ() + 10;
                                            List list9 = new ArrayList();
                                            int index21 = index16;
                                            int index22 = index17;
                                            int index23 = index19;
                                            int index24 = index13;
                                            int index25 = index18;
                                            int index26 = index20;
                                            CachedBlockAccessor cachedBlockAccessor2 = new CachedBlockAccessor(MinecraftAccessor.getLevel());
                                            BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor2, index21, index22, index23, index24, index25, index26, mutableBlockEntry2 -> {
                                                BlockState blockState2 = mutableBlockEntry2.state;
                                                BlockPos pos4 = mutableBlockEntry2.pos;
                                                if (blockState2.isRedstoneConductor(MinecraftAccessor.getLevel(), pos4) && blockState2.isCollisionShapeFullBlock(MinecraftAccessor.getLevel(), pos4) && !blockState2.is(BlockTags.LEAVES) && !blockState2.is(BlockTags.LOGS) && WorldUtils.getBlockStateOrCached(pos4.above()).isAir() && WorldUtils.getBlockStateOrCached(pos4.above(2)).isAir() && RaycastUtil.INSTANCE.isValidEtherwarpTarget(pos4)) {
                                                    list9.add(mutableBlockEntry2.toImmutablePos());
                                                }
                                            });
                                            BlockPos pos5 = (BlockPos) CollectionsKt.randomOrNull(list9, Random.Default);
                                            if (pos5 == null) {
                                                this.resetInvisibugShard(false);
                                                return;
                                            }
                                            queue.add(pos5);
                                        }
                                        if (((BlockPos) queue.first()).distToCenterSqr(player2.position()) < 100.0) {
                                            handleInvisibugShardFeature(this, false, 1, null);
                                        } else {
                                            this.handleItems(CollectionsKt.toList(queue), ((kotlin.jvm.functions.Function0) () -> InvisibugShardFeature.handleInvisibugShardFeature(this)), ((kotlin.jvm.functions.Function0) () -> InvisibugShardFeature.handleInvisibugShardFeatureNow(this)));
                                        }
                                        return;
                                    }
                                    ArmorStand armorStand15 = ((ArmorStand) armorStand14);
                                    this.handleArmorStand(armorStand15, player2);
                                    break;
                                case APPROACHING:
                                    if (armorStand5 == null) {
                                        return;
                                    }
                                    if (this.computeArmorStand(armorStand5)) {
                                        this.updateInvisibugShard();
                                        return;
                                    }
                                    if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                                        lookupCache.put(armorStand5.getId(), true);
                                        this.clearRuntimeState();
                                        return;
                                    }
                                    this.handleArmorStand(armorStand5);
                                    break;
                                case CATCHING:
                                    if (armorStand5 == null) {
                                        return;
                                    }
                                    if (CooldownTimer.hasElapsedWithDefaults(activeTimeoutTimer, false, 1, null)) {
                                        this.updateInvisibugShardDirect();
                                        if (!queue.isEmpty()) {
                                            queue.removeFirst();
                                        }
                                        if (queue.isEmpty()) {
                                            lookupCache.put(armorStand5.getId(), true);
                                            Integer intVal2 = activeCount;
                                            index = armorStand5.getId();
                                            if (intVal2 != null && intVal2 == index) {
                                                activeCount = null;
                                            }
                                            this.clearRuntimeState();
                                        } else {
                                            timeoutTimer.reset();
                                            approaching = InvisibugShardFeature.MacroState.APPROACHING;
                                            this.handleArmorStand(armorStand5);
                                        }
                                        return;
                                    }
                                    rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new ExactAim(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, armorStand5.position(), null, 2, null)), new AimSettings(this.getRotationDurationMultiplier().doubleValue()), false, 4, null);
                                    if (!this.shouldInvisibugShard()) {
                                        NebulaChatLogger.processTextSecondary(this.getMacroName(), "You don't have lasso in your hotbar!");
                                        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
                                        return;
                                    }
                                    if (!SkyBlockItemUtils.resolveText(player2.getInventory().getSelectedItem()).endsWith("_LASSO") || !CooldownTimer.hasElapsedWithDefaults(currentTimeoutTimer, false, 1, null)) {
                                        return;
                                    }
                                    Iterable iterable7 = list;
                                    boolean matched5 = false;
                                    Collection list10 = new ArrayList();
                                    boolean matched6 = false;
                                    for (Object item8 : iterable7) {
                                        if (item8 instanceof ArmorStand) {
                                            list10.add(item8);
                                        }
                                    }
                                    iterable7 = (List) list10;
                                    AutoLassoFeature autoLassoFeature = AutoLassoFeature.INSTANCE;
                                    boolean matched7 = false;
                                    Iterator it6 = iterable7.iterator();
                                    player = null;
                                    while (it6.hasNext()) {
                                        Object item16 = it6.next();
                                        ArmorStand armorStand16 = (ArmorStand) item16;
                                        if (autoLassoFeature.canArmorStand(armorStand16)) {
                                            player = item16;
                                            break;
                                        }
                                    }
                                    Object armorStand17 = (player);
                                    if (armorStand17 != null) {
                                        Vec3 vec = armorStand5.position().subtract(player2.getEyePosition());
                                        double count2 = vec.length();
                                        Vec3 vec2 = vec.normalize();
                                        Vec3 vec3 = ((ArmorStand) armorStand17).getEyePosition().subtract(player2.getEyePosition());
                                        double value3 = vec3.dot(vec2);
                                        double count3 = vec3.subtract(vec2.scale(value3)).length();
                                        if (value3 > count2 && count3 < 2.0) {
                                            InputController.INSTANCE.rightClick();
                                            activeCount = armorStand5.getId();
                                            currentTimeoutTimer.reset();
                                        }
                                    } else if (MobHeadTextureUtil.matchesEntity(player2, armorStand5, 0.3, 10.0, Rotation.COMPANION.getRotationAlt())) {
                                        InputController.INSTANCE.rightClick();
                                        activeCount = armorStand5.getId();
                                        currentTimeoutTimer.reset();
                                    }
                                    break;
                                default:
                                    throw new NoWhenBranchMatchedException();
                            }
                        }
                    }
                }
            }
        }
    }

    public static void handleInvisibugShardFeature(InvisibugShardFeature invisibugShardFeature, boolean flag, int idx, Object obj) {
        if ((idx & 1) != 0) {
            flag = true;
        }
        invisibugShardFeature.resetInvisibugShard(flag);
    }

    public static final boolean canBlockPos(BlockPos pos, BlockPos pos2) {
        return Objects.equals(pos2, pos);
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfbd6e0} ({@code Java_zip_nebula_client_lIlIIllIIllllIIlIlIllllIlIIlIIIIlIIllllllllllIIllIIIIIlIIIlIIIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIlIIllIIllllIIlIlIllllIlIIlIIIIlIIllllllllllIIllIIIIIlIIIlIIIII}
     * @jniSymbol {@code lIIlIIIIIIllIlIlIllIllIlIIlllIllllIlllIIIlIIllIIIIIIlIlIIlllllIl}
    */
    @Override
    public native boolean onDisconnect();

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.resetTransientState();
    }

    @Override
    public void onReturned() {
        this.resetTransientState();
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggle;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfbd6e0} ({@code Java_zip_nebula_client_lIlIIllIIllllIIlIlIllllIlIIlIIIIlIIllllllllllIIllIIIIIlIIIlIIIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIlIIllIIllllIIlIlIllllIlIIlIIIIlIIllllllllllIIllIIIIIlIIIlIIIII}
     * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
    @Override
    public native boolean onEnable();

    public static final Unit handleInvisibugShard(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final Unit handleArmorStandNow(ArmorStand armorStand) {
        Integer intVal = count;
        int id = armorStand.getId();
        if (intVal != null && intVal == id && armorStand.isAlive() && !armorStand.isRemoved() && INSTANCE.computeArmorStand(armorStand)) {
            INSTANCE.updateInvisibugShard();
        } else if (MinecraftAccessor.getPlayer() != null && INSTANCE.hasInvisibugShard()) {
            INSTANCE.clearRuntimeState();
        }
        return Unit.INSTANCE;
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return targetDefault;
    }


    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfbd6e0} ({@code Java_zip_nebula_client_lIlIIllIIllllIIlIlIllllIlIIlIIIIlIIllllllllllIIllIIIIIlIIIlIIIII__00024obliqa})
     * Original Class: {@code zip/nebula/client/lIlIIllIIllllIIlIlIllllIlIIlIIIIlIIllllllllllIIllIIIIIlIIIlIIIII}
     * @jniSymbol {@code lIIIlIIIIIIIIllIIlIlllIlIlIlIlIlIIIllIlIlIllIIlIIIllIIIllIllIlII}
    */
    @Override
    public native void onSchedulerBreakStart();

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }





    @Override
    public Role getRequiredRole() {
        return role;
    }




    public static final Unit handleBlockPos(BlockPos pos, Function0 action, String str) {
        NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> InvisibugShardFeature.handleText(str, pos, action)));
        return Unit.INSTANCE;
    }



    @Override
    public List getFeatureSettings() {
        return INVISIBUG_STATS;
    }

    private boolean hasInvisibugShard() {
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            boolean flag;
            if (targetPosition != null) {
                Vec3 vec = targetPosition;
                flag = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), vec) > 50.0;
            } else {
                flag = false;
            }
            if (flag) {
                return true;
            }
        }
        return false;
    }

    public static final boolean shouldInvisibugShardNow() {
        return INSTANCE.getShowHud();
    }

    public InvisibugShardFeature() {
        super("Invisibug Shard", HuntingModule.INSTANCE, null, 0L, 12, null);
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(InvisibugShardFeature.class, "showHud", "getShowHud()Z", 0), new PropertyReference1Impl(InvisibugShardFeature.class, "swapLobbyOnOutOfMana", "getSwapLobbyOnOutOfMana()Z", 0), new PropertyReference1Impl(InvisibugShardFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        FeatureBase featureBase = INSTANCE;
        SettingCategory settingCategory = INSTANCE.getSettingCategory();
        MacroTravelSettings.Mode[] modes = new MacroTravelSettings.Mode[] { MacroTravelSettings.Mode.AOTV, MacroTravelSettings.Mode.ETHERWARP };
        Set set = SetsKt.setOf(modes);
        MacroTravelSettings.Mode[] modes2 = new MacroTravelSettings.Mode[] { MacroTravelSettings.Mode.WALK, MacroTravelSettings.Mode.FLY };
        travelController = new MacroTravelSettings(featureBase, settingCategory, set, SetsKt.setOf(modes2));
        BlockPos[] posArr = new BlockPos[] { new BlockPos(-579, 112, 36), new BlockPos(-696, 119, 69), new BlockPos(-706, 119, -11), new BlockPos(-672, 116, -56) };
        ITEMS = CollectionsKt.listOf(posArr);
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xfbd6e0}
     * JNI Export: {@code Java_zip_nebula_client_lIlIIllIIllllIIlIlIllllIlIIlIIIIlIIllllllllllIIllIIIIIlIIIlIIIII__00024obliqa}
     * Original Class: {@code zip/nebula/client/lIlIIllIIllllIIlIlIllllIlIIlIIIIlIIllllllllllIIllIIIIIlIIIlIIIII}
     */
    private static native void $obliqa();

    @Override
    public MacroTravelSettings getTravelConfig() {
        return travelController;
    }

    private void resetInvisibugShard(boolean flag) {
        queue.clear();
        if (flag) {
            counter++;
            if (counter >= ITEMS.size()) {
                SkyblockMacroBase.swapLobbyWithDefaults(this, SkyBlockProfileTracker.Stage.HUB, null, null, 6, null);
                return;
            }
        }
        selectedIndex = (selectedIndex + 1) % ITEMS.size();
    }

    public static final Unit handleInvisibugShardFeatureNow(InvisibugShardFeature invisibugShardFeature) {
        invisibugShardFeature.resetInvisibugShard(false);
        HuntingAntiStuck.INSTANCE.updateState();
        active = true;
        return Unit.INSTANCE;
    }

    public static final void updateInvisibugShardNow() {
        timeoutTimer.reset();
    }

    @Override
    public boolean onDeath() {
        this.resetTransientState();
        return true;
    }

    @Subscribe
    private void onRender3DEvent(Render3DEvent render3DEvent) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GALATEA) {
            List list = SequencesKt.toList(MobHeadTextureUtil.getSequence());
            Iterable iterable = list;
            Collection list2 = new ArrayList();
            for (Object item : iterable) {
                if (item instanceof ArmorStand) {
                    list2.add(item);
                }
            }
            iterable = (List) list2;
            list2 = new ArrayList();
            for (Object item2 : iterable) {
                ArmorStand armorStand = (ArmorStand) item2;
                if (INSTANCE.canArmorStand(armorStand) && !INSTANCE.canInvisibugShard(armorStand.getId())) {
                    list2.add(item2);
                }
            }
            iterable = (List) list2;
            for (Object item3 : iterable) {
                ArmorStand armorStand2 = (ArmorStand) item3;
                Color color = count != null && armorStand2.getId() == count ? Color.CYAN : Color.RED;
                Vec3 vec = MobHeadTextureUtil.resolveVecForEntity(armorStand2, render3DEvent.getTickDelta());
                AABB bounds = new AABB(vec, vec).inflate(0.25);
                Color color2 = ColorUtil.withAlpha(color, 50);
                Color color3 = ColorUtil.withAlpha(color, 120);
                WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds, color2, color3, 0.0, false, false, 8, null);
            }
        }
    }

    public static final Unit handleText(String str) {
        HuntingAntiStuck.INSTANCE.updateState();
        return Unit.INSTANCE;
    }

    private boolean computePosition(Vec3 vec, ArmorStand armorStand) {
        double distance = vec.distanceTo(armorStand.position());
        BlockHitResult blockHitResult = RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, vec, armorStand.position(), false, false, false, false, ((kotlin.jvm.functions.Function2) (pos, blockState) -> InvisibugShardFeature.canBlockPosAlt((BlockPos) pos, (BlockState) blockState)), 60, null);
        return blockHitResult.getType() == Type.MISS || blockHitResult.getLocation().distanceTo(vec) >= distance - 0.25;
    }

    public final String getApproaching() {
        return approaching == InvisibugShardFeature.MacroState.APPROACHING ? "Approaching" : (approaching == InvisibugShardFeature.MacroState.CATCHING ? "Catching" : "Searching");
    }

    private boolean computeArmorStand(ArmorStand armorStand) {
        return (double) MinecraftAccessor.getPlayer().distanceTo(armorStand) < 7.0 && this.computePosition(MinecraftAccessor.getPlayer().getEyePosition(), armorStand);
    }

    private void handleItems(List list, Function0 action, Function0 action2) {
        Iterable iterable = list;
        Iterator it = iterable.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        } else {
            Object obj = it.next();
            Object item;
            if (!it.hasNext()) {
                item = obj;
            } else {
                BlockPos pos = (BlockPos) obj;
                double value = pos.distToCenterSqr(MinecraftAccessor.getPlayer().position());
                do {
                    Object item2 = it.next();
                    BlockPos pos2 = (BlockPos) item2;
                    double value2 = pos2.distToCenterSqr(MinecraftAccessor.getPlayer().position());
                    if (Double.compare(value, value2) > 0) {
                        obj = item2;
                        value = value2;
                    }
                } while (it.hasNext());
                item = obj;
            }
            BlockPos pos3 = (BlockPos) item;
            item = PathfindingEngine.INSTANCE;
            SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos3);
            MacroTravelSettings travelConfig2 = this.getTravelConfig();
            PathfindingEngine.FallbackAction fallbackAction = HuntingAntiStuck.INSTANCE.resolveContextForEnabled(this.getSwapLobbyOnOutOfMana());
            Runnable task = () -> InvisibugShardFeature.dispatchActionCallback(action);
            PathfindingEngine.handlePathfindingEngineExtra((PathfindingEngine) item, spatialTarget, travelConfig2, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> InvisibugShardFeature.handleBlockPos(pos3, action2, (java.lang.String) str)), fallbackAction), null, 8, null);
        }
    }

    public static final Unit updateInvisibugShardSafe() {
        INSTANCE.shouldInvisibugShard();
        HuntingAntiStuck.INSTANCE.updateState();
        active = true;
        return Unit.INSTANCE;
    }

    private boolean canArmorStand(ArmorStand armorStand) {
        if (!MoongladeMarshTracersFeature.INSTANCE.canArmorStand(armorStand)) {
            return false;
        } else {
            if (!Objects.equals(lookupCache.getIfPresent(armorStand.getId()), true)) {
                lookupCache.put(armorStand.getId(), false);
            }
            return true;
        }
    }


    private void updateInvisibugShardDirect() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public static final boolean canBlockPosAlt(BlockPos pos, BlockState blockState) {
        return true;
    }


    

    public static enum MacroState {

        SEARCHING, APPROACHING, CATCHING;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }


   public final static class InvisibugHudSingletons {
      public static final InvisibugShardFeature.InvisibugHudSingletons INSTANCE = new InvisibugShardFeature.InvisibugHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(1944065534, false, ((kotlin.jvm.functions.Function2) (composer, number) -> InvisibugShardFeature.InvisibugHudSingletons.renderInvisibugHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderInvisibugHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            InvisibugShardHudOverlay.renderInvisibugShard(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getComposableContent() {
         return composableContent;
      }
   }

    public static final class InvisibugShardHudOverlay {
       public static final long LAST_TIMESTAMP = ColorKt.Color(4284471039L);

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final void renderInvisibugShard(Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(1510362639);
          if (composer2.shouldExecute(idx != 0, idx & 1)) {
             String str = "Invisibug Shard Macro";
             String text = "invisibug.png";
             Object obj = null;
             String approaching = InvisibugShardFeature.INSTANCE.getApproaching();
             long val = LAST_TIMESTAMP;
             Object cachedValue = composer2.rememberedValue();
             Object item;
             if (cachedValue == Composer.Companion.getEmpty()) {
                long val2 = val;
                String text2 = approaching;
                Object item2 = null;
                String text3 = "invisibug.png";
                String text4 = "Invisibug Shard Macro";
                Function0 action = InvisibugShardHudOverlay::resolveShardHud;
                str = text4;
                text = text3;
                obj = item2;
                approaching = text2;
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
                approaching,
                val,
                (Function0)item,
                null,
                0.0F,
                true,
                false,
                InvisibugShardHudOverlay.InvisibugShardRateRow.INSTANCE.getComposableContent(),
                composer2,
                100884534,
                6,
                708
             );
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InvisibugShardHudOverlay.renderInvisibugShard(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }

       public static final float resolveShardHud() {
          return MacroHudComponents.getFactor(SkillXpTracker.CombatOption.Hunting);
       }

       public static final Unit renderInvisibugShard(int idx, Composer composer, int changed) {
          renderInvisibugShard(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }

       public final static class InvisibugShardRateRow {
          public static final InvisibugShardHudOverlay.InvisibugShardRateRow INSTANCE = new InvisibugShardHudOverlay.InvisibugShardRateRow();
          public static Function3 composableContent = ComposableLambdaKt.composableLambdaInstance(-395848658, false, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> InvisibugShardHudOverlay.InvisibugShardRateRow.renderRateRow((androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

          public final Function3 getComposableContent() {
             return composableContent;
          }

          @Composable
          @ComposableTarget(
             applier = "androidx.compose.ui.UiComposable"
          )
          public static final Unit renderRateRow(ColumnScope columnScope, Composer composer, int idx) {
             if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
                String str = "%,.0f";
                Object[] objs = new Object[]{InvisibugShardFeature.INSTANCE.getShardsStat().getDistancePrimary()};
                MacroHudComponents.renderSection("Shards / HR", String.format(str, objs), 0L, composer, 6, 4);
                HudStat[] hudStats = new HudStat[3];
                String text = "%,d";
                Object[] objs2 = new Object[]{(int)InvisibugShardFeature.INSTANCE.getShardsStat().getDistance()};
                hudStats[0] = new HudStat("Shards", String.format(text, objs2));
                hudStats[1] = MacroHudComponents.rememberUiValuePrimary(InvisibugShardFeature.INSTANCE.getSessionStats(), composer, MacroStatsTracker.COUNT);
                hudStats[2] = MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Hunting);
                List list = CollectionsKt.listOf(hudStats);
                HudStat[] hudStats2 = new HudStat[]{
                   MacroHudComponents.createSessionTime(InvisibugShardFeature.INSTANCE.getSessionStats()),
                   MacroHudComponents.resolveTarget(),
                   MacroHudComponents.getState(SkillXpTracker.CombatOption.Hunting)
                };
                MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOfNotNull(hudStats2), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
             } else {
                composer.skipToGroupEnd();
             }

             return Unit.INSTANCE;
          }
       }
    }
}
