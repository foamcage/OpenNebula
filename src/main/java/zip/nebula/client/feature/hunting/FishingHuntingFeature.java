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
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.TimeUnit;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.jvm.internal.Reflection;
import kotlin.math.MathKt;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fish.Cod;
import net.minecraft.world.entity.animal.fish.Pufferfish;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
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
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.StraightLineWeaponHandler;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.fishing.mechanics.WaterSubmergeRecoveryTask;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.engine.WarpRoute;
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
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class FishingHuntingFeature extends SkyblockMacroBase implements FeatureBase {

    public static final FishingHuntingFeature INSTANCE = new FishingHuntingFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] { new PropertyReference1Impl(FishingHuntingFeature.class, "targets", "getTargets()[I", 0), new PropertyReference1Impl(FishingHuntingFeature.class, "minY", "getMinY()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingHuntingFeature.class, "surfaceAtBubbles", "getSurfaceAtBubbles()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingHuntingFeature.class, "aotvToSurface", "getAotvToSurface()Z", 0), new PropertyReference1Impl(FishingHuntingFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0), new PropertyReference1Impl(FishingHuntingFeature.class, "showHud", "getShowHud()Z", 0), new PropertyReference1Impl(FishingHuntingFeature.class, "warpTo", "getWarpTo()I", 0), new PropertyReference1Impl(FishingHuntingFeature.class, "configuredReturnBackRoute", "getConfiguredReturnBackRoute()Lzip/nebula/client/config/setting/NamedSettingOption;", 0) };

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);

    public static final KeybindSetting toggle = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle " + INSTANCE.getMacroName(), null, ((kotlin.jvm.functions.Function1) boolVal -> FishingHuntingFeature.handleFishingHunting(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null);

    public static final String[] TEXT_ARRAY;

    public static final OrderableMultiSelectSetting targetsDelegate;

    public static final SliderSetting minYSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 70, "Minimum Y", "Fish deeper than this Y level are left alone.", 52, 86, 0, null, null, null, 480, null);

    public static final SliderSetting surfaceAtBubblesSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.5, "Surface At Bubbles", "Swims up for air once this many bubbles are left", 0.5, 9.0, 1, null, null, null, 448, null);

    public static final ToggleSetting aotvToSurfaceSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "AOTV To Surface", "Teleports up with an Aspect of the Void when nothing is overhead, instead of only swimming up", null, null, 24, null);

    public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 0.5, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null);

    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);

    public static final List FISHING_HUNTING_STATS = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Fishing Hunting Stats", null, ((kotlin.jvm.functions.Function0) FishingHuntingFeature::shouldFishingHuntingDirect), null, FishingHuntingFeature.FishingHuntingHudSingletons.INSTANCE.getComposableContent(), 10, null));

    public static final MacroStatsTracker.NamedEntry shardsStat = INSTANCE.getSessionStats().getText("Shards");

    public static final DropdownSetting warpToDelegate;

    public static final RouteOptionSetting configuredReturnBackRouteSetting = FeatureBase.routeSettingWithDefaults(INSTANCE, null, "Custom Return Route", "Route to follow when returning back. Leave empty to use the built-in route.", Reflection.getOrCreateKotlinClass(NamedSettingOption.class), null, null, 48, null);

    public static boolean active;

    public static final AreaRequirement component = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.GALATEA);

    public static final List ITEMS;

    public static final AABB REGION_BOUNDS = AABB.encapsulatingFullBlocks(new BlockPos(-681, 52, -26), new BlockPos(-616, 88, 42));

    public static final List ACTIVE_ITEMS;

    public static final Regex NUMERIC_REGEX = new Regex("^(\\d+(?:\\.\\d+)?)%$");

    public static final Regex DURATION_SECONDS_REGEX = new Regex("You caught (?:an?|x(\\d+)) .+ Shards?!");

    public static final Cache lookupCache = Caffeine.newBuilder().expireAfterWrite(30L, TimeUnit.SECONDS).build();

    public static double threshold = 8.0;

    public static double activeThreshold = 26.0;

    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS), DurationKt.toDuration(50, DurationUnit.MILLISECONDS), DurationKt.toDuration(200, DurationUnit.MILLISECONDS), null);

    public static Double factor;

    public static boolean currentActive;

    public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(DurationKt.toDuration(200, DurationUnit.MILLISECONDS), DurationKt.toDuration(0, DurationUnit.MILLISECONDS), DurationKt.toDuration(250, DurationUnit.MILLISECONDS), null);

    public static RotationHandle rotationHandle;

    public static boolean primaryActive;

    public static int counter;

    public static Vec3 targetPosition;

    public static final CooldownTimer currentTimeoutTimer = new CooldownTimer(DurationKt.toDuration(15, DurationUnit.SECONDS));

    private boolean matchesPosition(Vec3 vec) {
        if (REGION_BOUNDS.contains(vec)) {
            Iterable iterable = ACTIVE_ITEMS;
            boolean flag;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                flag = true;
            } else {
                Iterator it = iterable.iterator();
                flag = true;
                while (it.hasNext()) {
                    Object obj = it.next();
                    SpatialRegion spatialRegion = (SpatialRegion) obj;
                    if (spatialRegion.containsPoint(vec)) {
                        flag = false;
                        break;
                    }
                }
            }
            if (flag) {
                return true;
            }
        }
        return false;
    }

    private static final boolean matchesVisitedSet(HashSet set, List list, boolean flag, LivingEntity livingEntity) {
        if (set.contains(MoongladeMarshTracersFeature.INSTANCE.formatText(livingEntity)) && livingEntity.getY() >= INSTANCE.getMinY().doubleValue() && INSTANCE.matchesPosition(livingEntity.position()) && lookupCache.getIfPresent(livingEntity.getId()) == null) {
            Iterable iterable = list;
            boolean matched;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                matched = true;
            } else {
                label81: {
                    for (Object item : iterable) {
                        RemotePlayer remotePlayer = (RemotePlayer) item;
                        if (remotePlayer.distanceToSqr(livingEntity) < 25.0) {
                            matched = false;
                            break label81;
                        }
                    }
                    matched = true;
                }
            }
            if (matched && (!flag || INSTANCE.canLivingEntity(livingEntity))) {
                return true;
            }
        }
        return false;
    }

    public static final Unit handleFishingHunting(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    private static final boolean canRemotePlayer(RemotePlayer remotePlayer) {
        return MobHeadTextureUtil.matchesPlayerPrimary(remotePlayer);
    }

    public static final Unit handleText(String str) {
        HuntingAntiStuck.INSTANCE.updateState();
        return Unit.INSTANCE;
    }

    private void updateFishingHunting() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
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
        this.updateFishingHunting();
        counter = 0;
        targetPosition = null;
        lookupCache.invalidateAll();
        HotbarSlotStack.INSTANCE.applyText(this.getMacroName());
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

    private boolean hasLivingEntity(LivingEntity livingEntity) {
        Double value = this.resolveLivingEntity(livingEntity);
        if (value != null) {
            double value2 = value;
            Double value3 = factor;
            return !(value3 != null && value2 < value3 + activeThreshold / (double) 2 && KotlinStdlib.durationCompare(timeoutTimer.getElapsedDuration(), DurationKt.toDuration(1, DurationUnit.SECONDS)) < 0) && (value2 + activeThreshold < 100.0);
        } else {
            return true;
        }
    }

    public static final Unit handleBlockPos(BlockPos pos, String str) {
        NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> FishingHuntingFeature.handleBlockPos(pos)));
        return Unit.INSTANCE;
    }


    private static final void updateFishingHuntingNow() {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
    }

    public static LivingEntity resolveLivingEntity(FishingHuntingFeature fishingHuntingFeature, boolean flag, int idx, Object obj) {
        if ((idx & 1) != 0) {
            flag = false;
        }
        return fishingHuntingFeature.computeLivingEntityNative(flag);
    }

    private static final BlockPos resolveBlockPos() {
        return new BlockPos(RangesKt.random(new IntRange((int) REGION_BOUNDS.minX, (int) REGION_BOUNDS.maxX), Random.Default), RangesKt.random(new IntRange(INSTANCE.getMinY().intValue(), 86), Random.Default), RangesKt.random(new IntRange((int) REGION_BOUNDS.minZ, (int) REGION_BOUNDS.maxZ), Random.Default));
    }

    private final void executeFishingHuntingNative(LivingEntity livingEntity, boolean flag) {
        Integer netSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "FISHING_NET" });
        if (netSlot == null) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "You don't have a Fishing Net in your hotbar!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, netSlot.intValue(), INSTANCE.getMacroName(), null, 4, null);
        NebulaChatLogger.logText(this.getMacroName(), "Catching " + MoongladeMarshTracersFeature.INSTANCE.formatText(livingEntity) + " at " + livingEntity.blockPosition());
        factor = null;
        ObjectRef velocityRef = new ObjectRef();
        velocityRef.element = livingEntity.position().subtract(livingEntity.xo, livingEntity.yo, livingEntity.zo);
        StraightLineWeaponHandler.StraightLineWeaponSettings weaponSettings = new StraightLineWeaponHandler.StraightLineWeaponSettings(
            threshold - 1.0,
            livingEntity instanceof Pufferfish ? 12.5 : 0.0,
            false,
            false,
            null,
            false,
            0.0,
            ((kotlin.jvm.functions.Function1) entity -> FishingHuntingFeature.computePosition(velocityRef, (LivingEntity) entity)),
            true,
            124,
            null
        );
        FishingNetWeaponHandler weaponHandler = new FishingNetWeaponHandler(velocityRef, flag, weaponSettings);
        CombatTarget combatTarget = CombatTargetExtensions.asCombatTarget(livingEntity);
        RotationSettings rotationSettings = new RotationSettings(this.getRotationDurationMultiplier().doubleValue(), true, false, null, null, null, null, 124, null);
        Runnable skipCallback = () -> FishingHuntingFeature.handleLivingEntity(livingEntity);
        FireVeilController.CombatSettings combatSettings = new FireVeilController.CombatSettings(
            weaponHandler,
            false,
            false,
            false,
            false,
            flag,
            false,
            rotationSettings,
            null,
            ACTIVE_ITEMS,
            null,
            ((Runnable) FishingHuntingFeature::updateFishingHuntingNow),
            skipCallback,
            skipCallback,
            livingEntity instanceof Cod ? null : skipCallback,
            null,
            null,
            99678,
            null
        );
        FireVeilController.INSTANCE.executeFireVeilCycle(combatTarget, combatSettings);
    }

    private boolean canLivingEntity(LivingEntity livingEntity) {
        double distance = MinecraftAccessor.getPlayer().position().distanceTo(livingEntity.position());
        return distance <= threshold - 1.0 && (!(livingEntity instanceof Pufferfish) || distance >= 12.5) && this.canLivingEntityNow(livingEntity);
    }


    @Override
    public void onDisable() {
        this.resetTransientState();
    }



    @Override
    public void clearRuntimeState() {
        FireVeilController.INSTANCE.stopTask();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
    }

    private Number getRotationDurationMultiplier() {
        return (Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    private boolean getAotvToSurface() {
        return (Boolean) aotvToSurfaceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private Number getMinY() {
        return (Number) minYSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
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
    public KeybindSetting getToggleKeybind() {
        return toggle;
    }

    @Override
    public boolean onEnable() {
        Integer netSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "FISHING_NET" });
        if (netSlot == null) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "You don't have a Fishing Net in your hotbar!");
            return false;
        }
        ItemStack netItem = MinecraftAccessor.getPlayer().getInventory().getItem(netSlot.intValue());
        List<String> loreLines = SkyBlockItemUtils.resolveItems(netItem);
        if (loreLines.contains("Part of a Toolkit")) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "You must take your Fishing Net out of the Hunting Toolkit! Skyblock Menu -> Storage -> Toolkits");
            return false;
        }
        String netName = NebulaRuntime.parseTextSecondary(netItem.getHoverName().getString());
        boolean isGigantic = StringsKt.contains(netName, "Gigantic", false);
        boolean isTurbo = !isGigantic && StringsKt.contains(netName, "Turbo", false);
        boolean isMedium = !isGigantic && !isTurbo && StringsKt.contains(netName, "Medium", false);
        int spikeIndex = ArraysKt.indexOf(TEXT_ARRAY, "Spike");
        if (ArraysKt.contains(this.getTargets(), spikeIndex) && !isGigantic && !isTurbo) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "Catching Spikes needs a Turbo or Gigantic Fishing Net!");
            return false;
        }
        if (isGigantic) {
            threshold = 20.0;
        } else if (isTurbo) {
            threshold = 16.0;
        } else if (isMedium) {
            threshold = 12.0;
        } else {
            threshold = 8.0;
        }
        Regex pullRegex = new Regex("Pull: \\+(\\d+)");
        Double pullValue = null;
        for (String line : loreLines) {
            MatchResult match = KotlinStringUtils.regexFind(pullRegex, NebulaRuntime.parseTextSecondary(line));
            if (match != null) {
                pullValue = Double.parseDouble((String) match.getGroupValues().get(1));
                break;
            }
        }
        activeThreshold = pullValue != null ? pullValue.doubleValue() : 26.0;
        return true;
    }

    private NamedSettingOption getConfiguredReturnBackRoute() {
        return (NamedSettingOption) configuredReturnBackRouteSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    private int getWarpTo() {
        return ((Number) warpToDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6])).intValue();
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        NamedSettingOption configuredReturnBackRoute = this.getConfiguredReturnBackRoute();
        if (configuredReturnBackRoute == null) {
            configuredReturnBackRoute = this.getWarpTo() == 1 && !active ? new WarpRoute("Murkwater", "murkwater", SkyBlockProfileTracker.Stage.GALATEA, CollectionsKt.listOf(new WaitForPositionWaypoint(new BlockPos(-645, 90, 2), 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS)))) : new IslandRoute("Default", SkyBlockProfileTracker.Stage.GALATEA, CollectionsKt.listOf(new WaitForPositionWaypoint(new BlockPos(-548, 108, -23), 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS))));
        }
        return configuredReturnBackRoute;
    }


    private int[] getTargets() {
        return (int[]) targetsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private static final Unit handleTextNow(String str) {
        HuntingAntiStuck.INSTANCE.updateState();
        return Unit.INSTANCE;
    }

    private final LivingEntity computeLivingEntityNative(boolean flag) {
        int[] targets = this.getTargets();
        HashSet<String> targetSet = new HashSet<>();
        for (int targetIdx : targets) {
            targetSet.add(TEXT_ARRAY[targetIdx]);
        }
        List remotePlayers = SequencesKt.toList(
            SequencesKt.filter(
                SequencesKt.filter(MobHeadTextureUtil.getSequence(), RemotePlayerFilter.INSTANCE),
                ((kotlin.jvm.functions.Function1) entity -> FishingHuntingFeature.canRemotePlayer((RemotePlayer) entity))
            )
        );
        Sequence candidates = SequencesKt.filter(
            SequencesKt.filter(MobHeadTextureUtil.getSequence(), LivingEntityFilter.INSTANCE),
            ((kotlin.jvm.functions.Function1) entity -> FishingHuntingFeature.matchesVisitedSet(targetSet, remotePlayers, flag, (LivingEntity) entity))
        );
        Iterator it = candidates.iterator();
        if (!it.hasNext()) {
            return null;
        }
        LivingEntity best = (LivingEntity) it.next();
        if (!it.hasNext()) {
            return best;
        }
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        double bestScore = (INSTANCE.canLivingEntityNow(best) ? 0.0 : 15.0)
            + eyePos.distanceTo(best.getEyePosition())
            + Math.abs(88.0 - best.getY()) * 0.5;
        do {
            LivingEntity candidate = (LivingEntity) it.next();
            double candidateScore = (INSTANCE.canLivingEntityNow(candidate) ? 0.0 : 15.0)
                + MinecraftAccessor.getPlayer().getEyePosition().distanceTo(candidate.getEyePosition())
                + Math.abs(88.0 - candidate.getY()) * 0.5;
            if (Double.compare(bestScore, candidateScore) > 0) {
                best = candidate;
                bestScore = candidateScore;
            }
        } while (it.hasNext());
        return best;
    }

    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
    }

    public static final boolean canFishingHuntingFeature(FishingHuntingFeature fishingHuntingFeature, LivingEntity livingEntity) {
        return fishingHuntingFeature.hasLivingEntity(livingEntity);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (SkyBlockMenuHelper.INSTANCE.getTextAlt() != null) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        } else if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GALATEA && !this.isPaused()) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                if (!HuntingAntiStuck.INSTANCE.isReady()) {
                    if (this.shouldFishingHunting()) {
                        HuntingAntiStuck.INSTANCE.applyLabel("no throw and no swimming off from " + player2.blockPosition() + " for 15 seconds");
                    } else {
                        if (!currentActive && player2.isEyeInFluid(FluidTags.WATER) && (double) player2.getAirSupply() * 10.0 / (double) player2.getMaxAirSupply() <= this.getSurfaceAtBubbles().doubleValue()) {
                            NebulaChatLogger.logText(this.getMacroName(), "Low on air, surfacing");
                            this.clearRuntimeState();
                            currentActive = true;
                        }
                        if (currentActive) {
                            this.updateFishingHuntingSafe();
                        } else if (!player2.isInWater() || !this.matchesPosition(player2.position())) {
                            this.updateFishingHuntingDirect();
                        } else if (!FireVeilController.INSTANCE.isRunning()) {
                            LivingEntity livingEntity = resolveLivingEntity(this, false, 1, null);
                            if (livingEntity == null) {
                                this.executeFishingHuntingNative();
                            } else {
                                LivingEntity livingEntity2 = livingEntity;
                                counter = 0;
                                handleFishingHuntingFeature(this, livingEntity2, false, 2, null);
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }











    public static final void handleBlockPos(BlockPos pos) {
        HuntingAntiStuck.INSTANCE.applyLabel("couldn't swim to the opening at " + pos);
    }

    @Override
    public List getFeatureSettings() {
        return FISHING_HUNTING_STATS;
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (currentActive && str.startsWith("The water prevents you from teleporting!")) {
            NebulaChatLogger.logText(this.getMacroName(), "Too deep to teleport up, swimming up instead");
            primaryActive = true;
        } else if (this.getConfiguredReturnBackRoute() == null && this.getWarpTo() == 1 && !active && str.startsWith("You haven't unlocked this fast travel destination!")) {
            NebulaChatLogger.processTextPrimary(this.getMacroName(), "You haven't unlocked the Murkwater warp, warping to Galatea instead.");
            active = true;
            HuntingAntiStuck.INSTANCE.resetState();
            HuntingAntiStuck.INSTANCE.applyLabel("Murkwater isn't unlocked");
        } else if (!HuntingAntiStuck.INSTANCE.canHandleLabel(str, this)) {
            if (!str.startsWith("Your net is too small!")) {
                MatchResult match = KotlinStringUtils.regexFind(DURATION_SECONDS_REGEX, str);
                if (match != null) {
                    MatchResult match2 = match;
                    MacroStatsTracker.NamedEntry namedEntry = shardsStat;
                    Integer parsedInt = StringsKt.toIntOrNull((String) match2.getGroupValues().get(1));
                    namedEntry.applyDistance((double) (parsedInt != null ? parsedInt : 1));
                }
            } else {
                CombatTarget fb = FireVeilController.INSTANCE.getFB();
                if (fb != null) {
                    LivingEntity targetEntity = fb.getTargetEntity();
                    if (targetEntity != null) {
                        LivingEntity livingEntity = targetEntity;
                        NebulaChatLogger.logText(INSTANCE.getMacroName(), "Net too small for " + MoongladeMarshTracersFeature.INSTANCE.formatText(livingEntity) + ", skipping it");
                        lookupCache.put(livingEntity.getId(), Unit.INSTANCE);
                    }
                }
                this.clearRuntimeState();
            }
        }
    }

    public static final void setTargetPosition(Vec3 vec) {
        targetPosition = vec;
    }

    private void updateFishingHuntingSafe() {
        if (!MinecraftAccessor.getPlayer().isEyeInFluid(FluidTags.WATER)) {
            this.updateFishingHunting();
            if (MinecraftAccessor.getPlayer().getAirSupply() < MinecraftAccessor.getPlayer().getMaxAirSupply()) {
                MovementController.OverrideClientInput.setExclusiveInputsDefault(MovementController.OverrideClientInput.INSTANCE, false, false, false, false, true, false, false, 111, null);
                this.updateFishingHuntingFast();
            } else {
                currentActive = false;
                primaryActive = false;
                FireVeilController.INSTANCE.stopTask();
                MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
            }
        } else if (this.shouldFishingHuntingNow()) {
            if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            }
            MovementController.OverrideClientInput.setExclusiveInputsDefault(MovementController.OverrideClientInput.INSTANCE, false, false, false, false, true, false, false, 111, null);
            if (this.getAotvToSurface() && this.shouldFishingHuntingSafe()) {
                FireVeilController.INSTANCE.stopTask();
            } else {
                this.updateFishingHuntingFast();
            }
        } else {
            this.updateFishingHunting();
            FireVeilController.INSTANCE.stopTask();
            if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
                Iterable iterable = BlockPos.betweenClosed((int) REGION_BOUNDS.minX, 87, (int) REGION_BOUNDS.minZ, (int) REGION_BOUNDS.maxX - 1, 87, (int) REGION_BOUNDS.maxZ - 1);
                Collection list = new ArrayList();
                for (Object item : iterable) {
                    BlockPos pos = (BlockPos) item;
                    if (INSTANCE.matchesPosition(Vec3.atCenterOf(pos)) && WorldUtils.getLoadedBlockState(pos).getFluidState().is(FluidTags.WATER) && WaterSubmergeRecoveryTask.INSTANCE.isBlockPos(pos)) {
                        list.add(item);
                    }
                }
                iterable = (List) list;
                Iterator it = iterable.iterator();
                Object obj;
                if (!it.hasNext()) {
                    obj = null;
                } else {
                    Object item2 = it.next();
                    if (!it.hasNext()) {
                        obj = item2;
                    } else {
                        BlockPos pos2 = (BlockPos) item2;
                        double value = pos2.distToCenterSqr(MinecraftAccessor.getPlayer().position());
                        do {
                            Object item3 = it.next();
                            BlockPos pos3 = (BlockPos) item3;
                            double value2 = pos3.distToCenterSqr(MinecraftAccessor.getPlayer().position());
                            if (Double.compare(value, value2) > 0) {
                                item2 = item3;
                                value = value2;
                            }
                        } while (it.hasNext());
                        obj = item2;
                    }
                }
                BlockPos pos4 = (BlockPos) obj;
                if (pos4 != null) {
                    BlockPos pos5 = pos4.immutable();
                    if (pos5 != null) {
                        NebulaChatLogger.logText(this.getMacroName(), "Swimming to an opening at " + pos5);
                        obj = PathfindingEngine.INSTANCE;
                        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos5);
                        List list2 = ACTIVE_ITEMS;
                        PathfindingEngine.handlePathfindingEngineAlt((PathfindingEngine) obj, spatialTarget, null, new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> FishingHuntingFeature.handleBlockPos(pos5, (java.lang.String) str)), list2), null, 10, null);
                        return;
                    }
                }
                HuntingAntiStuck.INSTANCE.applyLabel("no opening in the lake to surface through");
            }
        }
    }

    public FishingHuntingFeature() {
        super("Fishing Hunting", HuntingModule.INSTANCE, null, 0L, 12, null);
    }

    static {
String[] strs = new String[] { "Azure", "Verdant", "Cod", "Salmon", "Shellwise", "Spike" };
        TEXT_ARRAY = strs;
        FeatureBase featureBase = INSTANCE;
        int[] idxs = new int[] { 0, 1, 2, 3 };
        targetsDelegate = FeatureBase.multiSelectorSettingWithDefaults(featureBase, idxs, "Targets", "Spikes need a Turbo or Gigantic Fishing Net", TEXT_ARRAY, null, null, null, 112, null);
        featureBase = INSTANCE;
        String[] strs2 = new String[] { "Galatea", "Murkwater" };
        warpToDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Warp To", "Galatea warps to the island's spawn and walks to the lake. Murkwater warps right next to it but has to be unlocked.", strs2, null, null, 48, null);
        BlockPos[] posArr = new BlockPos[] { new BlockPos(-627, 87, 5), new BlockPos(-654, 87, -1) };
        ITEMS = CollectionsKt.listOf(posArr);
        SpatialRegion[] spatialRegions = new SpatialRegion[] { SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-681, 52, -26), new BlockPos(-671, 88, -17)), SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-679, 52, -26), new BlockPos(-668, 83, -12)), SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-681, 52, -26), new BlockPos(-650, 86, -25)), SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-646, 52, -26), new BlockPos(-616, 88, -25)), SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-681, 52, -8), new BlockPos(-679, 88, 9)), SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-681, 52, 6), new BlockPos(-677, 88, 8)), SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-681, 52, 28), new BlockPos(-674, 88, 42)), SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-644, 52, 40), new BlockPos(-643, 88, 42)), SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-617, 52, 7), new BlockPos(-616, 83, 42)), SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-621, 52, 25), new BlockPos(-616, 88, 42)) };
        ACTIVE_ITEMS = CollectionsKt.listOf(spatialRegions);
    }

    private boolean shouldFishingHunting() {
        Object obj = null;
        Vec3 vec = MinecraftAccessor.getPlayer().position();
        boolean flag;
        if (currentActive) {
            flag = !MinecraftAccessor.getPlayer().isEyeInFluid(FluidTags.WATER);
        } else {
            label57: {
                if (FireVeilController.INSTANCE.isRunning() || PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                    label44: {
                        CombatTarget fb = FireVeilController.INSTANCE.getFB();
                        if (fb != null) {
                            LivingEntity targetEntity = fb.getTargetEntity();
                            if (targetEntity != null) {
                                LivingEntity livingEntity = targetEntity;
                                obj = this.resolveLivingEntity(livingEntity);
                                break label44;
                            }
                        }
                        obj = null;
                    }
                    if (obj == null) {
                        flag = false;
                        break label57;
                    }
                }
                flag = true;
            }
        }
        boolean matched = flag;
        Vec3 vec2 = targetPosition;
        if (!matched && vec2 != null && !(vec2.distanceToSqr(vec) > 4.0)) {
            return CooldownTimer.hasElapsedWithDefaults(currentTimeoutTimer, false, 1, null);
        } else {
            targetPosition = vec;
            currentTimeoutTimer.reset();
            return false;
        }
    }

private boolean shouldFishingHuntingNow() {
        AABB boundingBox = MinecraftAccessor.getPlayer().getBoundingBox();
        int y = BlockPos.containing(MinecraftAccessor.getPlayer().getEyePosition()).getY();
        Iterable iterable = BlockPos.betweenClosed(Mth.floor(boundingBox.minX), y, Mth.floor(boundingBox.minZ), Mth.floor(boundingBox.maxX), y, Mth.floor(boundingBox.maxZ));
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = true;
        } else {
            Iterator it = iterable.iterator();
            flag = true;
            while (it.hasNext()) {
                Object obj = it.next();
                BlockPos pos = (BlockPos) obj;
                if (!WaterSubmergeRecoveryTask.INSTANCE.isBlockPos(pos)) {
                    flag = false;
                    break;
                }
            }
        }
        return flag;
    }

    public static final CooldownTimer getTimeoutTimer() {
        return timeoutTimer;
    }

    private boolean shouldFishingHuntingSafe() {
        if (!primaryActive && !(MinecraftAccessor.getPlayer().getEyeY() > 84.0)) {
            String[] strs = new String[] { "ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END" };
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
            if (intVal != null) {
                int idx = intVal;
                HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, this.getMacroName(), null, 4, null);
                rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new ExactAim(new Rotation(MinecraftAccessor.getPlayer().getYRot(), -90.0F)), new AimSettings(this.getRotationDurationMultiplier().doubleValue()), false, 4, null);
                if (HotbarSlotStack.INSTANCE.isState() && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == idx && Rotation.COMPANION.getRotationAlt().getPitch() < -80.0F && activeTimeoutTimer.hasElapsed(true)) {
                    InputController.INSTANCE.rightClick();
                }
                return true;
            } else {
                return false;
            }
        } else {
            this.updateFishingHunting();
            return false;
        }
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    @Override
    public boolean onDeath() {
        this.resetTransientState();
        return true;
    }

    private boolean canLivingEntityNow(LivingEntity livingEntity) {
        return RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), livingEntity.getEyePosition(), true, false, false, false, null, 120, null).getType() == Type.MISS;
    }

    public final MacroStatsTracker.NamedEntry getShardsStat() {
        return shardsStat;
    }

    public static final Double resolveFishingHuntingFeature(FishingHuntingFeature fishingHuntingFeature, LivingEntity livingEntity) {
        return fishingHuntingFeature.resolveLivingEntity(livingEntity);
    }

    private void updateFishingHuntingDirect() {
        if (FireVeilController.INSTANCE.isRunning()) {
            this.clearRuntimeState();
        }
        if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            Iterable iterable = ITEMS;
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
                PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(pos3), null, new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> FishingHuntingFeature.handleText((java.lang.String) str))), null, 10, null);
            }
        }
    }

    public static final void setFactor(Double doubleVal) {
        factor = doubleVal;
    }

    private Number getSurfaceAtBubbles() {
        return (Number) surfaceAtBubblesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public static void handleFishingHuntingFeature(FishingHuntingFeature fishingHuntingFeature, LivingEntity livingEntity, boolean flag, int idx, Object obj) {
        if ((idx & 2) != 0) {
            flag = false;
        }
        fishingHuntingFeature.executeFishingHuntingNative(livingEntity, flag);
    }

    private Double resolveLivingEntity(LivingEntity livingEntity) {
        if (!(livingEntity instanceof Cod)) {
            return null;
        } else {
            Sequence sequence = SequencesKt.mapNotNull(MobHeadTextureUtil.resolveSequenceForEntity(livingEntity), ((kotlin.jvm.functions.Function1) armorStand -> FishingHuntingFeature.parsePairValue((ArmorStand) armorStand)));
            Iterator it = sequence.iterator();
            Object obj;
            if (!it.hasNext()) {
                obj = null;
            } else {
                Object item = it.next();
                if (!it.hasNext()) {
                    obj = item;
                } else {
                    Pair pair = (Pair) item;
                    ArmorStand armorStand2 = (ArmorStand) pair.component1();
                    double distSq = armorStand2.distanceToSqr(livingEntity);
                    do {
                        Object item2 = it.next();
                        Pair pair2 = (Pair) item2;
                        ArmorStand armorStand3 = (ArmorStand) pair2.component1();
                        double distSq2 = armorStand3.distanceToSqr(livingEntity);
                        if (Double.compare(distSq, distSq2) > 0) {
                            item = item2;
                            distSq = distSq2;
                        }
                    } while (it.hasNext());
                    obj = item;
                }
            }
            Pair pair3 = (Pair) obj;
            return pair3 != null ? (Double) pair3.getSecond() : null;
        }
    }

    public static final boolean shouldFishingHuntingDirect() {
        return INSTANCE.getShowHud();
    }

    private final void executeFishingHuntingNative() {
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            return;
        }
        counter++;
        if (counter > 5) {
            NebulaChatLogger.logText(this.getMacroName(), "No fish found, swapping lobby");
            counter = 0;
            SkyblockMacroBase.swapLobbyWithDefaults(this, SkyBlockProfileTracker.Stage.HUB, null, null, 6, null);
            return;
        }
        Sequence randomPositions = SequencesKt.take(SequencesKt.generateSequence(((kotlin.jvm.functions.Function0) FishingHuntingFeature::resolveBlockPos)), 50);
        Iterator it = randomPositions.iterator();
        BlockPos chosenPos = null;
        while (it.hasNext()) {
            BlockPos candidate = (BlockPos) it.next();
            if (this.matchesPosition(Vec3.atCenterOf(candidate))
                && candidate.distToCenterSqr(MinecraftAccessor.getPlayer().position()) > 100.0
                && WorldUtils.getLoadedBlockState(candidate).getFluidState().is(FluidTags.WATER)
                && WorldUtils.getLoadedBlockState(candidate.above()).getFluidState().is(FluidTags.WATER)) {
                chosenPos = candidate;
                break;
            }
        }
        if (chosenPos != null) {
            NebulaChatLogger.logText(this.getMacroName(), "No fish in sight, swimming to " + chosenPos);
            PathfindingEngine.handlePathfindingEngineAlt(
                PathfindingEngine.INSTANCE,
                SpatialTargetFactory.fromBlockPos(chosenPos),
                null,
                new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> FishingHuntingFeature.handleTextNow((String) str)), ACTIVE_ITEMS),
                null,
                10,
                null
            );
        }
    }

    private static final void handleLivingEntity(LivingEntity livingEntity) {
        NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> FishingHuntingFeature.recordLivingEntity(livingEntity)));
    }

    public static final void recordLivingEntity(LivingEntity livingEntity) {
        lookupCache.put(livingEntity.getId(), Unit.INSTANCE);
        INSTANCE.clearRuntimeState();
    }


    private void updateFishingHuntingFast() {
        CombatTarget fb = FireVeilController.INSTANCE.getFB();
        LivingEntity livingEntity = fb != null ? fb.getTargetEntity() : null;
        if (!FireVeilController.INSTANCE.isRunning() || livingEntity == null || !this.canLivingEntity(livingEntity)) {
            FireVeilController.INSTANCE.stopTask();
            LivingEntity livingEntity2 = this.computeLivingEntityNative(true);
            if (livingEntity2 != null) {
                LivingEntity livingEntity3 = livingEntity2;
                INSTANCE.executeFishingHuntingNative(livingEntity3, true);
            }
        }
    }

    public final String getSurfacing() {
        String str;
        if (currentActive) {
            str = "Surfacing";
        } else if (FireVeilController.INSTANCE.isRunning()) {
            CombatTarget fb = FireVeilController.INSTANCE.getFB();
            if (fb != null) {
                LivingEntity targetEntity = fb.getTargetEntity();
                if (targetEntity != null) {
                    LivingEntity livingEntity = targetEntity;
                    Entity entity = livingEntity;
                    str = MoongladeMarshTracersFeature.INSTANCE.formatText(entity);
                    if (str != null) {
                        String text = str;
                        str = "Catching " + text;
                        if ("Catching " + text != null) {
                            return str;
                        }
                    }
                }
            }
            str = "Catching";
        } else {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            str = (!(player != null) || (!player.isInWater())) ? "Entering Lake" : "Searching";
        }
        return str;
    }

    private static final Vec3 computePosition(ObjectRef objectRef, LivingEntity livingEntity) {
        int idx = 5 + MathKt.roundToInt(MinecraftAccessor.getPlayer().getEyePosition().distanceTo(livingEntity.getEyePosition()) * 0.25) + (livingEntity instanceof Turtle ? 3 : 0);
        return ((Vec3) objectRef.element).scale((double) idx);
    }

    public static final Pair parsePairValue(ArmorStand armorStand) {
        MatchResult match = KotlinStringUtils.regexFind(NUMERIC_REGEX, NebulaRuntime.parseTextSecondary(armorStand.getName().getString()));
        Pair pair;
        if (match != null) {
            MatchResult match2 = match;
            pair = TuplesKt.to(armorStand, Double.parseDouble((String) match2.getGroupValues().get(1)));
        } else {
            pair = null;
        }
        return pair;
    }

    public static final class FishingNetWeaponHandler extends StraightLineWeaponHandler {
        private final ObjectRef velocityRef;
        private final boolean surfacing;

        public FishingNetWeaponHandler(ObjectRef velocityRef, boolean surfacing, StraightLineWeaponHandler.StraightLineWeaponSettings settings) {
            super(settings);
            this.velocityRef = velocityRef;
            this.surfacing = surfacing;
        }

        @Override
        public void beginEngagement(CombatTarget target, FireVeilController.CombatSettings settings) {
            LivingEntity entity = target.getTargetEntity();
            this.velocityRef.element = ((Vec3) this.velocityRef.element).scale(0.75)
                .add(entity.position().subtract(entity.xo, entity.yo, entity.zo).scale(0.25));
            super.beginEngagement(target, settings);
            if (this.surfacing) {
                MovementController.OverrideClientInput.setExclusiveInputsDefault(
                    MovementController.OverrideClientInput.INSTANCE, false, false, false, false, true, false, false, 111, null
                );
            }
        }

        @Override
        public boolean tickEngagement(CombatTarget target, FireVeilController.CombatSettings settings) {
            if (!CooldownTimer.hasElapsedWithDefaults(FishingHuntingFeature.getTimeoutTimer(), false, 1, null)
                || !FishingHuntingFeature.canFishingHuntingFeature(FishingHuntingFeature.INSTANCE, target.getTargetEntity())) {
                return false;
            }
            if (!super.tickEngagement(target, settings)) {
                return false;
            }
            FishingHuntingFeature.getTimeoutTimer().reset();
            FishingHuntingFeature.setTargetPosition(null);
            FishingHuntingFeature.setFactor(FishingHuntingFeature.resolveFishingHuntingFeature(FishingHuntingFeature.INSTANCE, target.getTargetEntity()));
            return true;
        }
    }

    public static final class LivingEntityFilter implements Function1 {

        public static final FishingHuntingFeature.LivingEntityFilter INSTANCE = new FishingHuntingFeature.LivingEntityFilter();

        public final Boolean canEntityFilter(Object obj) {
            return obj instanceof LivingEntity;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canEntityFilter(obj);
        }
    }

    public static final class RemotePlayerFilter implements Function1 {

        public static final FishingHuntingFeature.RemotePlayerFilter INSTANCE = new FishingHuntingFeature.RemotePlayerFilter();

        public final Boolean canPlayerFilter(Object obj) {
            return obj instanceof RemotePlayer;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canPlayerFilter(obj);
        }
    }

   public final static class FishingHuntingHudSingletons {
      public static final FishingHuntingFeature.FishingHuntingHudSingletons INSTANCE = new FishingHuntingFeature.FishingHuntingHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(1404783582, false, ((kotlin.jvm.functions.Function2) (composer, number) -> FishingHuntingFeature.FishingHuntingHudSingletons.renderHuntingHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderHuntingHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            FishingHuntingHudOverlay.renderFishingHunting(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getComposableContent() {
         return composableContent;
      }
   }

    public static final class FishingHuntingHudOverlay {
       public static final long LAST_TIMESTAMP = ColorKt.Color(4281970903L);

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final void renderFishingHunting(Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(-963535711);
          if (composer2.shouldExecute(idx != 0, idx & 1)) {
             HudLayoutRegistry.INSTANCE.getTimestamp();
             String surfacing = FishingHuntingFeature.INSTANCE.getSurfacing();
             long val = LAST_TIMESTAMP;
             String str = "Fishing Hunting Macro";
             String text = "moonglade_marsh/cod.png";
             Object obj = null;
             String text2 = surfacing;
             long val2 = val;
             Object cachedValue = composer2.rememberedValue();
             Object item;
             if (cachedValue == Composer.Companion.getEmpty()) {
                Object item2 = null;
                String text3 = "moonglade_marsh/cod.png";
                String text4 = "Fishing Hunting Macro";
                Function0 action = FishingHuntingHudOverlay::resolveHuntingHud;
                str = text4;
                text = text3;
                obj = item2;
                text2 = surfacing;
                val2 = val;
                composer2.updateRememberedValue(action);
                item = action;
             } else {
                item = cachedValue;
             }

             MacroHudComponents.renderSection(
                str,
                text,
                (Painter)obj,
                text2,
                val2,
                (Function0)item,
                "BETA",
                0.0F,
                true,
                false,
                FishingHuntingHudOverlay.FishingHuntingShardRateRow.INSTANCE.getComposableContent(),
                composer2,
                102457398,
                6,
                644
             );
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FishingHuntingHudOverlay.renderFishingHunting(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }

       public static final float resolveHuntingHud() {
          return MacroHudComponents.getFactor(SkillXpTracker.CombatOption.Hunting);
       }

       public static final Unit renderFishingHunting(int idx, Composer composer, int changed) {
          renderFishingHunting(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }

       public final static class FishingHuntingShardRateRow {
          public static final FishingHuntingHudOverlay.FishingHuntingShardRateRow INSTANCE = new FishingHuntingHudOverlay.FishingHuntingShardRateRow();
          public static Function3 composableContent = ComposableLambdaKt.composableLambdaInstance(1291143168, false, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> FishingHuntingHudOverlay.FishingHuntingShardRateRow.renderRateRow((androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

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
                Object[] objs = new Object[]{FishingHuntingFeature.INSTANCE.getShardsStat().getDistancePrimary()};
                MacroHudComponents.renderSection("Shards / HR", String.format(str, objs), 0L, composer, 6, 4);
                HudStat[] hudStats = new HudStat[3];
                String text = "%,d";
                Object[] objs2 = new Object[]{(int)FishingHuntingFeature.INSTANCE.getShardsStat().getDistance()};
                hudStats[0] = new HudStat("Shards", String.format(text, objs2));
                hudStats[1] = MacroHudComponents.rememberUiValuePrimary(FishingHuntingFeature.INSTANCE.getSessionStats(), composer, MacroStatsTracker.COUNT);
                hudStats[2] = MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Hunting);
                List list = CollectionsKt.listOf(hudStats);
                HudStat[] hudStats2 = new HudStat[]{
                   MacroHudComponents.createSessionTime(FishingHuntingFeature.INSTANCE.getSessionStats()),
                   MacroHudComponents.resolveTarget(),
                   MacroHudComponents.getState(SkillXpTracker.CombatOption.Hunting)
                };
                MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOf(hudStats2), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
             } else {
                composer.skipToGroupEnd();
             }

             return Unit.INSTANCE;
          }
       }
    }
}
