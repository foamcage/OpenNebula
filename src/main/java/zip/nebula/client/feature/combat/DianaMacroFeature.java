package zip.nebula.client.feature.combat;

import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.serialization.json.JsonElementBuildersKt;
import kotlinx.serialization.json.JsonObjectBuilder;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.assets.IconSource;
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
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.SkyBlockEvents.HypixelMobSpawnEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.FailsafeEvents.PlayerDeathFailsafeEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.misc.general.JerryHandlerFeature;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.visuals.hud.LagDetectorFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.combat.DianaModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.skyblock.wardrobe.WardrobeSwapperTask;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.HypixelMobTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.ClientCoroutineScope;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.search.PathPlanner;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.human.IdleLookHandle;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.core.MinosHunterCaptureHandler;
import zip.nebula.client.feature.combat.core.StrafeCombatStrategy;
import zip.nebula.client.feature.combat.core.WitherImpactController;
import zip.nebula.client.feature.combat.diana.DianaFlareManager;
import zip.nebula.client.feature.combat.diana.DianaIronBlockDodger;
import zip.nebula.client.feature.combat.diana.DianaMacroHudOverlay;
import zip.nebula.client.feature.combat.diana.DianaPowerOrbManager;
import zip.nebula.client.feature.combat.diana.DianaUtilityItemManager;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.combat.healing.HealingSettings;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.combat.weapons.StraightLineWeaponHandler;
public final class DianaMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final DianaMacroFeature INSTANCE = new DianaMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] { new PropertyReference1Impl(DianaMacroFeature.class, "showHud", "getShowHud()Z", 0), new PropertyReference1Impl(DianaMacroFeature.class, "followBurrowChain", "getFollowBurrowChain()Z", 0), new MutablePropertyReference1Impl(DianaMacroFeature.class, "weaponType", "getWeaponType()I", 0), new PropertyReference1Impl(DianaMacroFeature.class, "weaponSlot", "getWeaponSlot()Ljava/lang/Number;", 0), new PropertyReference1Impl(DianaMacroFeature.class, "secondaryWeaponType", "getSecondaryWeaponType()I", 0), new PropertyReference1Impl(DianaMacroFeature.class, "secondaryWeaponSlot", "getSecondaryWeaponSlot()Ljava/lang/Number;", 0), new PropertyReference1Impl(DianaMacroFeature.class, "secondaryWeaponMobs", "getSecondaryWeaponMobs()[I", 0), new PropertyReference1Impl(DianaMacroFeature.class, "kingMinosSecondaryMode", "getKingMinosSecondaryMode()I", 0), new PropertyReference1Impl(DianaMacroFeature.class, "prefire", "getPrefire()I", 0), new PropertyReference1Impl(DianaMacroFeature.class, "blackHoleOnMinos", "getBlackHoleOnMinos()Z", 0), new PropertyReference1Impl(DianaMacroFeature.class, "dodgeIronBlocks", "getDodgeIronBlocks()Z", 0), new PropertyReference1Impl(DianaMacroFeature.class, "aotvToAirborneMobs", "getAotvToAirborneMobs()Z", 0), new PropertyReference1Impl(DianaMacroFeature.class, "notifyOnMobSpawn", "getNotifyOnMobSpawn()[I", 0), new PropertyReference1Impl(DianaMacroFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0), new PropertyReference1Impl(DianaMacroFeature.class, "loadoutSwaps", "getLoadoutSwaps()[I", 0), new PropertyReference1Impl(DianaMacroFeature.class, "attackWardrobeSlot", "getAttackWardrobeSlot()Ljava/lang/Number;", 0), new PropertyReference1Impl(DianaMacroFeature.class, "restoreWardrobeSlot", "getRestoreWardrobeSlot()Ljava/lang/Number;", 0), new PropertyReference1Impl(DianaMacroFeature.class, "swapWardrobeDuringFight", "getSwapWardrobeDuringFight()Z", 0), new PropertyReference1Impl(DianaMacroFeature.class, "wardrobeSwapMobs", "getWardrobeSwapMobs()[I", 0), new MutablePropertyReference1Impl(DianaMacroFeature.class, "unlockedWarps", "getUnlockedWarps()[I", 0) };

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);

    public static final SettingCategory combatCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Combat", null, 2, null);

    public static final SettingCategory healingCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Healing", null, 2, null);

    public static final SettingCategory travelCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Travel", null, 2, null);

    public static final SettingCategory setupSwapperCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Setup Swapper", null, 2, null);

    public static final SettingCategory warpsCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Warps", null, 2, null);

    public static final MacroStatsTracker.NamedEntry burrowsStat = INSTANCE.getSessionStats().getText("Burrows");

    public static final MacroStatsTracker.NamedEntry killedMobsStat = INSTANCE.getSessionStats().getText("Killed Mobs");

    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);

    public static final List DIANA_STATS = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Diana Stats", null, ((kotlin.jvm.functions.Function0) DianaMacroFeature::shouldDianaMacroDirect), null, DianaMacroFeature.DianaHudSingletons.INSTANCE.getComposableContent(), 10, null));

    public static final ToggleSetting followBurrowChainSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Follow Burrow Chain", "Only dig burrows predicted by the current chain.", null, null, 24, null);

    public static final MutableState mutableState = ComposeStateUtils.mutableStateOf(0.0F);

    public static final NamedSettingOption targetDefault = new IslandRoute("Default", SkyBlockProfileTracker.Stage.HUB, CollectionsKt.emptyList());

    public static final AreaRequirement component = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.HUB);

    public static final KeybindSetting toggle = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle " + INSTANCE.getMacroName(), null, ((kotlin.jvm.functions.Function1) boolVal -> DianaMacroFeature.handleDianaMacroAlt(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null);

    public static final String[] TEXT_ARRAY;

    public static final DropdownSetting weaponTypeDelegate;

    public static final SliderSetting weaponSlotSetting = SettingCategory.invokeWithDefaults(combatCategory, 1, "Main Weapon Slot", null, 1, 8, 0, null, null, null, 484, null);

    public static final DropdownSetting secondaryWeaponTypeDelegate;

    public static final SliderSetting secondaryWeaponSlotSetting = SettingCategory.invokeWithDefaults(combatCategory, 1, "Secondary Weapon Slot", null, 1, 8, 0, null, ((kotlin.jvm.functions.Function0) DianaMacroFeature::isDianaMacroNow), null, 356, null);

    public static final OrderableMultiSelectSetting secondaryWeaponMobsDelegate;

    public static final DropdownSetting kingMinosSecondaryModeDelegate;

    public static final DropdownSetting prefireDelegate;

    public static final ToggleSetting blackHoleOnMinosSetting = SettingCategory.invokeWithDefaults(combatCategory, false, "Use Black Hole on Minos", null, null, null, 28, null);

    public static final ToggleSetting dodgeIronBlocksSetting = SettingCategory.invokeWithDefaults(combatCategory, true, "Dodge Iron Blocks", null, null, null, 28, null);

    public static final ToggleSetting aotvToAirborneMobsSetting = SettingCategory.invokeWithDefaults(combatCategory, true, "AOTV to Mobs in the Air", "With a melee weapon, teleports up to a mob out of reach in the air (a Harpy) instead of waiting for it to come down.", null, null, 24, null);

    public static final HealingSettings healingSettings = new HealingSettings(healingCategory, true, ((kotlin.jvm.functions.Function0) DianaMacroFeature::shouldDianaMacroCached));

    public static final OrderableMultiSelectSetting notifyOnMobSpawnDelegate;

    public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 0.7, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null);

    public static final MacroTravelSettings travelController = new MacroTravelSettings(INSTANCE, travelCategory);

    public static final OrderableMultiSelectSetting loadoutSwapsDelegate;

    public static final SliderSetting attackWardrobeSlotSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, 0, "Attack Wardrobe Slot", "Wardrobe or loadout slot to equip for mobs. 0 disables swapping.", 0, 27, 0, null, null, null, 480, null);

    public static final SliderSetting restoreWardrobeSlotSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, 0, "Restore Wardrobe Slot", "Wardrobe or loadout slot to restore after combat. 0 disables swapping.", 0, 27, 0, null, null, null, 480, null);

    public static final ToggleSetting swapWardrobeDuringFightSetting = SettingCategory.invokeWithDefaults(setupSwapperCategory, false, "Swap Wardrobe During Fight", "Swap after selected Diana mobs spawn instead of before digging mob burrows.", null, null, 24, null);

    public static final OrderableMultiSelectSetting wardrobeSwapMobsDelegate;

    public static final List ITEMS;

    public static final OrderableMultiSelectSetting unlockedWarpsDelegate;

    public static final Set TRACKED_SET;

    public static final List ACTIVE_ITEMS;

    public static DianaMacroFeature.MacroState macroState;

    public static final MeleeCombatStrategy combatHelper;

    public static final BowWeaponHandler activeComponent;

    public static final StraightLineWeaponHandler activeCombatHelper;

    public static final StrafeCombatStrategy strafeCombatStrategy;

    public static final WitherImpactController witherImpactController;

    public static BlockPos targetPos;

    public static BlockPos activeTargetPos;

    public static BlockPos currentTargetPos;

    public static RotationHandle rotationHandle;

    public static IdleLookHandle currentComponent;

    public static BlockPos primaryTargetPos;

    public static boolean active;

    public static Instant lastTriggeredAt;

    public static LivingEntity livingEntity;

    public static final CopyOnWriteArrayList entries;

    public static boolean currentActive;

    public static final Cache lookupCache;

    public static final Cache activeLookupCache;

    public static final Cache currentLookupCache;

    public static final Cache primaryLookupCache;

    public static final Cache secondaryLookupCache;

    public static int counter;

    public static final CooldownTimer cooldownTimer;

    public static final CooldownTimer activeCooldownTimer;

    public static final CooldownTimer currentCooldownTimer;

    public static long lastTimestamp;

    public static Instant activeLastTriggeredAt;

    public static Instant currentLastTriggeredAt;

    public static Instant primaryLastTriggeredAt;

    public static DianaMacroFeature.Warp warp;

    public static boolean primaryActive;

    public final void updateDianaMacro() {
        if (livingEntity != null) {
            LivingEntity livingEntity2 = livingEntity;
            NebulaChatLogger.logText(this.getMacroName(), "Removed " + livingEntity2 + " from dug mobs list");
            FireVeilController.INSTANCE.stopIfRunning();
            livingEntity = null;
            DianaMacroFeature.CretanBullWaitHandler.INSTANCE.updateBullWait();
            final kotlin.jvm.functions.Function1 captured1 = livingEntity -> DianaMacroFeature.isLivingEntity(livingEntity2, (LivingEntity) livingEntity);
            entries.removeIf(((java.util.function.Predicate) arg -> DianaMacroFeature.dispatchHandlerCallbackNow(captured1, arg)));
        }
    }

    public final void setDianaMacro(float floatVal) {
        MutableState state = mutableState;
        Float amount = floatVal;
        state.setValue(amount);
    }

    public static final void updateDianaMacroNow() {
        counter = 0;
        INSTANCE.setMacroState(DianaMacroFeature.MacroState.DIG_BURROW);
    }

    Number getRotationDurationMultiplier() {
        return (Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
    }

    void handleClientboundLevelParticlesPacket(ClientboundLevelParticlesPacket clientboundLevelParticlesPacket) {
        DianaMacroTasks.handleClientboundLevelParticlesPacket(this, clientboundLevelParticlesPacket);
    }

    boolean getBlackHoleOnMinos() {
        return (Boolean) blackHoleOnMinosSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    static final boolean canHypixelMobSpawnEvent(HypixelMobSpawnEvent hypixelMobSpawnEvent, BlockPos pos) {
        return WorldUtils.distanceToBlockCenter(hypixelMobSpawnEvent.getSpawnPosition(), pos) <= 2.0;
    }

    public static final boolean isDianaMacro() {
        return INSTANCE.getSecondaryWeaponType() == 0;
    }

    boolean shouldDianaMacro() {
        return DianaMacroTasks.shouldDianaMacro(this);
    }

    public final void updateDianaMacroSafe() {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        BlockPos pos = activeTargetPos;
        if (activeTargetPos == null) {
            pos = targetPos;
            if (targetPos == null) {
                return;
            }
        }
        BlockPos pos2 = pos;
        activeLookupCache.put(pos2, Unit.INSTANCE);
        lookupCache.invalidate(pos2);
        activeTargetPos = null;
        targetPos = null;
        currentTargetPos = null;
        primaryTargetPos = null;
        currentLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
    }

    public static final Unit updateDianaMacroDirect() {
        if (INSTANCE.getRestoreWardrobeSlot().intValue() != 0) {
            currentActive = true;
        }
        return Unit.INSTANCE;
    }

    BlockPos resolveBlockPos(ClientboundLevelParticlesPacket clientboundLevelParticlesPacket) {
        return BlockPos.containing(clientboundLevelParticlesPacket.getX(), clientboundLevelParticlesPacket.getY() - 1.0, clientboundLevelParticlesPacket.getZ());
    }

    @Override
    public void onFullPause() {
        this.clearRuntimeState();
    }

    public static final void setLivingEntity(LivingEntity livingEntity2) {
        livingEntity = livingEntity2;
    }

    @Override
    public void resetTransientState() {
        DianaMacroTasks.resetTransientState(this);
    }

    public final boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return component;
    }

    @Override
    public boolean isBusy() {
        int[] slots = new int[] { this.getAttackWardrobeSlot().intValue(), this.getRestoreWardrobeSlot().intValue() };
        int[] swaps = this.getLoadoutSwaps();
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] > 0 && !ArraysKt.contains(swaps, i)) {
                return false;
            }
        }
        return true;
    }

    boolean isLivingEntity(LivingEntity livingEntity2) {
        return DianaMacroTasks.isLivingEntity(this, livingEntity2);
    }

    public final CopyOnWriteArrayList getEntries() {
        return entries;
    }

    public final void updateDianaMacroFast() {
        if (macroState == DianaMacroFeature.MacroState.DIG_BURROW) {
            this.updateDianaMacroStep();
            cooldownTimer.rewindByDuration(KotlinStdlib.durationZero());
        }
    }

    int[] getUnlockedWarps() {
        return (int[]) unlockedWarpsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
    }

    void handleBlockPos(BlockPos pos) {
        if (this.shouldDianaMacroNow()) {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, this.getWeaponSlot().intValue() - 1, false, null, 6, null);
        }
        Vec3 vec = WorldUtils.centerOf(pos).add(0.0, this.getPrefire() == 2 ? 1.0 : 0.0, 0.0);
        rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new ExactAim(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null)), new AimSettings(this.getRotationDurationMultiplier().doubleValue()), false, 4, null);
        cooldownTimer.rewindByDuration(DurationKt.toDuration(1, DurationUnit.SECONDS));
        NebulaChatLogger.logText(this.getMacroName(), "Prefiring at mob burrow " + pos);
    }


    public static final Unit updateDianaMacroCached() {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to change setup.");
        return Unit.INSTANCE;
    }

    void handleDianaMacro(int idx) {
        if (livingEntity == null) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (((player != null) && (idx == player.getId())) && macroState != DianaMacroFeature.MacroState.COMBAT) {
                CoroutineUtils.launch(ClientCoroutineScope.getCLIENT_SCOPE(), new DianaMacroFeature.ActiveAsyncFetchCoroutine(null));
            }
        }
    }

    public static final boolean dispatchHandlerCallback(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final void handleDianaMacroFeature(DianaMacroFeature dianaMacroFeature, BlockPos pos) {
        dianaMacroFeature.handleBlockPos(pos);
    }

    public static final void handlePacket(Packet packet) {
        if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), INSTANCE) && !INSTANCE.isPaused() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.HUB) {
            INSTANCE.handleClientboundLevelParticlesPacket((ClientboundLevelParticlesPacket) packet);
        }
    }

    boolean canLivingEntity(LivingEntity livingEntity2) {
        return livingEntity2.getId() != MinecraftAccessor.getPlayer().getId() && livingEntity2.isAlive() && MobHeadTextureUtil.matchesEntityAlt(livingEntity2) && !livingEntity2.isInvisible() && Math.max(livingEntity2.getHealth(), livingEntity2.getMaxHealth()) >= 1000.0F && CollectionsKt.contains(TRACKED_SET, livingEntity2.getType()) && (!(livingEntity2 instanceof RemotePlayer) || !MobHeadTextureUtil.matchesPlayerPrimary((Player) livingEntity2));
    }

    public static final String formatText(ArmorStand armorStand) {
        Component customName = armorStand.getCustomName();
        return customName != null ? customName.getString() : null;
    }

    public static final void handleDianaMacroFeature(DianaMacroFeature dianaMacroFeature) {
        dianaMacroFeature.updateDianaMacroStep();
    }

    final void executeDianaMacroNative(BlockPos pos) {
        currentLookupCache.put(pos, Unit.INSTANCE);
        DianaBurrowParticleTracker.INSTANCE.resetBlockPos(pos);
        if (this.getPrefire() != 0) {
            this.handleBlockPos(pos);
        }
    }

    public final boolean shouldDianaMacroNow() {
        return !WardrobeSwapperTask.INSTANCE.isRunning() && !LoadoutSwapperTask.INSTANCE.isRunning() && !ActionLockRegistry.INSTANCE.isAnyLockActive() && !HotbarSwapManager.INSTANCE.isState() && HotbarSlotStack.INSTANCE.getPrimaryTaskQueue().isEmpty() && HotbarSlotStack.INSTANCE.getTaskQueue().isEmpty();
    }

    public final float getDianaMacro() {
        State state = mutableState;
        return ((Number) state.getValue()).floatValue();
    }


    @Override
    public void onDisable() {
        this.clearRuntimeState();
        MinosHunterCaptureHandler.INSTANCE.resetHunterCapture();
    }



    @Override
    public void clearRuntimeState() {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        this.updateDianaMacroStep();
        this.updateDianaMacroPrimary();
        RotationController.INSTANCE.stopTask();
        FireVeilController.INSTANCE.stopTask();
        DianaMacroFeature.CretanBullWaitHandler.INSTANCE.updateBullWait();
        DianaAirborneAotvHelper.INSTANCE.updateAirborneAotv();
        HotbarSlotStack.INSTANCE.resetState();
    }

    void setUnlockedWarps(int[] idxs) {
        unlockedWarpsDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[19], idxs);
    }

    int getSecondaryWeaponType() {
        return ((Number) secondaryWeaponTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4])).intValue();
    }

    public static final CharSequence formatCharSequence(HypixelMobTracker.MobCategory mobCategory) {
        return mobCategory.name();
    }

    @Override
    public boolean shouldReturnBack() {
        DianaMacroFeature.MacroState[] macroStates = new DianaMacroFeature.MacroState[] { DianaMacroFeature.MacroState.START_PREDICTION, DianaMacroFeature.MacroState.WAIT_PREDICTION };
        return SetsKt.setOf(macroStates).contains(macroState);
    }

    int[] getWardrobeSwapMobs() {
        return (int[]) wardrobeSwapMobsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
    }

    @Override
    public void onReturned() {
        HotbarSlotStack.INSTANCE.resetState();
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggle;
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        activeTargetPos = null;
        targetPos = null;
        DianaBurrowParticleTracker.INSTANCE.resetBurrowParticle();
        MinosHunterCaptureHandler.INSTANCE.resetHunterCapture();
        lookupCache.invalidateAll();
        activeLookupCache.invalidateAll();
        currentLookupCache.invalidateAll();
        primaryLookupCache.invalidateAll();
    }

    @Override
    public boolean onEnable() {
        if (!this.shouldDianaMacro()) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "You don't have Ancestral Spade in the hotbar!");
            return false;
        }
        if (this.getBlackHoleOnMinos() && !MinosHunterCaptureHandler.INSTANCE.isHunterCapture()) {
            return false;
        }
        float avgTps = ServerTickTracker.INSTANCE.getAverageTps();
        if (avgTps < 18.0F) {
            NebulaChatLogger.processText("This server has low TPS (" + NebulaRuntime.formatText(avgTps) + ") and may cause issues with detecting burrow particles");
        }
        return true;
    }

    public static final Unit updateDianaMacroActive() {
        if (INSTANCE.getRestoreWardrobeSlot().intValue() != 0) {
            currentActive = true;
        }
        return Unit.INSTANCE;
    }

    @Subscribe
    public final void onReceive(PacketEvent.Receive receive) {
        if (MacroLifecycleManager.INSTANCE.hasState()) {
            Packet packet = receive.getPacket();
            switch ((Object) (packet)) {
               case ClientboundLevelParticlesPacket _ -> {
      NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> DianaMacroFeature.handlePacket(packet)));
               }
               case ClientboundHurtAnimationPacket _ -> {
      int idx = ((ClientboundHurtAnimationPacket) packet).id();
      NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> DianaMacroFeature.handleDianaMacroNow(idx)));
               }
               case null, default -> {}
            }
        }
    }

    Number getRestoreWardrobeSlot() {
        return (Number) restoreWardrobeSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
    }

    public final DianaMacroFeature.MacroState getMacroState() {
        return macroState;
    }

    void updateDianaMacroNext() {
        DianaMacroTasks.updateDianaMacroNext(this);
    }

    void updateDianaMacroFallback() {
        InputController.INSTANCE.releaseAllInputs();
        if (currentActive) {
            if (this.getRestoreWardrobeSlot().intValue() == 0) {
                currentActive = false;
            } else {
                this.handleActionCallback(this.getRestoreWardrobeSlot().intValue(), 1, ((kotlin.jvm.functions.Function0) DianaMacroFeature::updateDianaMacroCore), ((kotlin.jvm.functions.Function0) DianaMacroFeature::updateDianaMacroSecondary));
            }
        }
    }

    Number getSecondaryWeaponSlot() {
        return (Number) secondaryWeaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    int getKingMinosSecondaryMode() {
        return ((Number) kingMinosSecondaryModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7])).intValue();
    }

    int[] getLoadoutSwaps() {
        return (int[]) loadoutSwapsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return targetDefault;
    }

    void updateDianaMacroInternal() {
        DianaMacroTasks.updateDianaMacroInternal(this);
    }


    public final long getDianaMacroNow() {
        return activeCooldownTimer.getBaseDuration();
    }

    public static final Unit updateDianaMacroLocal() {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to change setup.");
        return Unit.INSTANCE;
    }

    BlockPos collectBlockPos(BlockPos pos2) {
        return DianaMacroTasks.collectBlockPos(this, pos2);
    }

    @Override
    public void onSchedulerBreakStart() {
        this.clearRuntimeState();
        MinosHunterCaptureHandler.INSTANCE.resetHunterCapture();
    }

    @Subscribe
    public final void onHypixelMobSpawnEvent(HypixelMobSpawnEvent hypixelMobSpawnEvent) {
        BlockPos matchedBurrow = null;
        for (Object posObj : currentLookupCache.asMap().keySet()) {
            BlockPos pos = (BlockPos) posObj;
            if (canHypixelMobSpawnEvent(hypixelMobSpawnEvent, pos)) {
                matchedBurrow = pos;
                break;
            }
        }
        if (matchedBurrow == null) {
            return;
        }
        String mobName = hypixelMobSpawnEvent.getMobName();
        int mobIdx = -1;
        if (mobName.contains("Bagheera") || mobName.contains("Azrael")) {
            mobIdx = ArraysKt.indexOf(TEXT_ARRAY, "Siamese Lynxes");
        } else {
            for (int i = 0; i < TEXT_ARRAY.length; i++) {
                String label = TEXT_ARRAY[i];
                if (mobName.contains(label) || label.contains(mobName)) {
                    mobIdx = i;
                    break;
                }
            }
        }
        LivingEntity entity = hypixelMobSpawnEvent.getEntity();
        if (!this.canLivingEntity(entity) || entries.contains(entity)) {
            return;
        }
        targetPos = matchedBurrow;
        primaryLookupCache.put(matchedBurrow, Unit.INSTANCE);
        livingEntity = entity;
        entries.add(entity);
        if (mobIdx == ArraysKt.indexOf(TEXT_ARRAY, "Siamese Lynxes")) {
            Vec3 center = WorldUtils.centerOf(matchedBurrow);
            AABB searchBox = new AABB(center.x - 3.0, center.y - 3.0, center.z - 3.0, center.x + 3.0, center.y + 3.0, center.z + 3.0);
            BlockPos finalBurrow = matchedBurrow;
            Sequence pairedCats = SequencesKt.filter(
                SequencesKt.filter(
                    SequencesKt.filter(MobHeadTextureUtil.resolveSequenceForBounds(searchBox), DianaMacroFeature.CatFilter.INSTANCE),
                    new DianaMacroFeature.ConditionPredicate(center, 2.0)
                ),
                cat -> computeBlockPos(finalBurrow, (net.minecraft.world.entity.animal.feline.Cat) cat)
            );
            Iterator it = pairedCats.iterator();
            while (it.hasNext()) {
                Object catObj = it.next();
                if (entries.addIfAbsent(catObj)) {
                    NebulaChatLogger.logText(INSTANCE.getMacroName(), "Added paired " + catObj + " to dug mobs list");
                }
            }
        }
        if (!active) {
            active = true;
            primaryTargetPos = matchedBurrow;
        }
        this.matchesHypixelMobSpawnEvent(mobIdx, hypixelMobSpawnEvent);
        NebulaChatLogger.logText(this.getMacroName(), "Added " + entity + " to dug mobs list");
        InputController.INSTANCE.releaseAllInputs();
        if (this.getBlackHoleOnMinos() && mobIdx == ArraysKt.indexOf(TEXT_ARRAY, "Minos Hunter")) {
            MinosHunterCaptureHandler.INSTANCE.setLivingEntity(entity);
        }
        DianaUtilityItemManager.INSTANCE.handleLivingEntity(entity, mobIdx);
        this.updateDianaMacroStep();
        this.setMacroState(DianaMacroFeature.MacroState.COMBAT);
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        cooldownTimer.rewindByDuration(KotlinStdlib.durationZero());
    }

    public final void updateDianaMacroHelper() {
        BlockPos pos = activeTargetPos;
        if (activeTargetPos == null) {
            pos = targetPos;
        }
        targetPos = pos;
    }

    void matchesHypixelMobSpawnEvent(int idx, HypixelMobSpawnEvent hypixelMobSpawnEvent) {
        if (idx != -1 && ArraysKt.contains(this.getNotifyOnMobSpawn(), idx)) {
            DesktopNotificationService.INSTANCE.processText(this.getMacroName(), TEXT_ARRAY[idx] + " spawned!");
            JsonObjectBuilder jsonObjectBuilder = new JsonObjectBuilder();
            String str = "DIANA_MOB_SPAWN";
            JsonElementBuildersKt.put(jsonObjectBuilder, "selectedMob", TEXT_ARRAY[idx]);
            JsonElementBuildersKt.put(jsonObjectBuilder, "mobName", hypixelMobSpawnEvent.getMobName());
            JsonElementBuildersKt.put(jsonObjectBuilder, "level", hypixelMobSpawnEvent.getLevel());
            JsonElementBuildersKt.put(jsonObjectBuilder, "maxHealth", hypixelMobSpawnEvent.getMaxHealth());
            JsonElementBuildersKt.put(jsonObjectBuilder, "mobTypes", KotlinStringUtils.joinToString(hypixelMobSpawnEvent.getMobTypes(), ",", ((kotlin.jvm.functions.Function1) mobCategory -> DianaMacroFeature.formatCharSequence((HypixelMobTracker.MobCategory) mobCategory))));
            JsonElementBuildersKt.put(jsonObjectBuilder, "entityId", hypixelMobSpawnEvent.getEntity().getId());
            JsonElementBuildersKt.put(jsonObjectBuilder, "entityType", hypixelMobSpawnEvent.getEntity().getType().toString());
            JsonElementBuildersKt.put(jsonObjectBuilder, "position", NebulaRuntime.resolveTextEntry(hypixelMobSpawnEvent.getSpawnPosition()));
            NebulaTelemetryClient.INSTANCE.sendTelemetryPayload(str, jsonObjectBuilder.build());
        }
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }


    public static final boolean shouldDianaMacroSafe() {
        return !INSTANCE.getSwapWardrobeDuringFight();
    }


    public final String getText() {
        return DianaMacroTasks.getText(this);
    }







    public static final boolean shouldDianaMacroDirect() {
        return INSTANCE.getShowHud();
    }



    void updateDianaMacroStep() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
    }

    @Override
    public boolean isInCriticalAction() {
        return macroState == DianaMacroFeature.MacroState.DIG_BURROW;
    }

    @Override
    public List getFeatureSettings() {
        return DIANA_STATS;
    }

    public static final boolean canLivingEntityNow(LivingEntity livingEntity2) {
        return livingEntity2.isDeadOrDying();
    }

    BlockPos resolveBlockPosNow(ClientboundLevelParticlesPacket clientboundLevelParticlesPacket) {
        return Objects.equals(clientboundLevelParticlesPacket.getParticle().getType(), ParticleTypes.LARGE_SMOKE.getType()) && clientboundLevelParticlesPacket.getCount() == 1 && clientboundLevelParticlesPacket.getMaxSpeed() == 0.01F && clientboundLevelParticlesPacket.getXDist() == 0.0F && clientboundLevelParticlesPacket.getYDist() == 0.0F && clientboundLevelParticlesPacket.getZDist() == 0.0F ? this.resolveBlockPos(clientboundLevelParticlesPacket) : null;
    }

    public final String[] getTEXT_ARRAY() {
        return TEXT_ARRAY;
    }

    Number getWeaponSlot() {
        return (Number) weaponSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public DianaMacroFeature() {
        super("Diana Macro", DianaModule.INSTANCE, null, 0L, 12, null);
    }

    static {
String[] strs = new String[] { "Minos Hunter", "Siamese Lynxes", "Stranded Nymph", "Cretan Bull", "Harpy", "Gaia Construct", "Minotaur", "Minos Champion", "Sphinx", "Minos Inquisitor", "Manticore", "King Minos" };
        TEXT_ARRAY = strs;
        SettingCategory settingCategory = combatCategory;
        String[] strs2 = new String[] { "Melee", "Bow", "Ability", "Flay", "Wither Impact" };
        weaponTypeDelegate = SettingCategory.invokeWithDefaultsExtra(settingCategory, 0, "Main Weapon Type", null, strs2, null, null, 52, null);
        settingCategory = combatCategory;
        String[] strs3 = new String[] { "Disabled", "Melee", "Bow", "Ability", "Flay", "Wither Impact" };
        secondaryWeaponTypeDelegate = SettingCategory.invokeWithDefaultsExtra(settingCategory, 0, "Secondary Weapon Type", null, strs3, null, null, 52, null);
        secondaryWeaponMobsDelegate = SettingCategory.invokeWithDefaultsAlt(combatCategory, new int[0], "Secondary Weapon Mobs", null, TEXT_ARRAY, CollectionsKt.listOf(new IconSource("diana")), ((kotlin.jvm.functions.Function0) DianaMacroFeature::isDianaMacro), null, 68, null);
        settingCategory = combatCategory;
        String[] strs4 = new String[] { "Hit Phase", "Always" };
        kingMinosSecondaryModeDelegate = SettingCategory.invokeWithDefaultsExtra(settingCategory, 0, "King Minos Secondary Mode", null, strs4, ((kotlin.jvm.functions.Function0) DianaMacroFeature::shouldDianaMacroFast), null, 36, null);
        settingCategory = combatCategory;
        String[] strs5 = new String[] { "Disabled", "Look at Burrow", "Look Above Burrow" };
        prefireDelegate = SettingCategory.invokeWithDefaultsExtra(settingCategory, 0, "Prefire", "After digging a mob burrow, holds the main weapon and looks at the burrow before the mob spawns.", strs5, null, null, 48, null);
        notifyOnMobSpawnDelegate = FeatureBase.multiSelectorSettingWithDefaults(INSTANCE, new int[0], "Notify on Mob Spawn", null, TEXT_ARRAY, CollectionsKt.listOf(new IconSource("diana")), null, null, 100, null);
        settingCategory = setupSwapperCategory;
        int[] idxs = new int[0];
        String[] strs6 = new String[] { "Attack", "Restore" };
        loadoutSwapsDelegate = SettingCategory.invokeWithDefaultsAlt(settingCategory, idxs, "Use Loadout For", "Select which actions should swap loadout instead of wardrobe.", strs6, null, null, null, 112, null);
        wardrobeSwapMobsDelegate = SettingCategory.invokeWithDefaultsAlt(setupSwapperCategory, new int[0], "Wardrobe Swap Mobs", null, TEXT_ARRAY, CollectionsKt.listOf(new IconSource("diana")), ((kotlin.jvm.functions.Function0) DianaMacroFeature::shouldDianaMacroSafe), null, 68, null);
        DianaMacroFeature.Warp[] warps = new DianaMacroFeature.Warp[] { new DianaMacroFeature.Warp("Hub", "hub", new BlockPos(0, 77, 0)), new DianaMacroFeature.Warp("Crypt", "crypt", new BlockPos(-160, 62, -106)), new DianaMacroFeature.Warp("Castle", "castle", new BlockPos(-250, 130, 45)), new DianaMacroFeature.Warp("Museum", "museum", new BlockPos(29, 72, 1)), new DianaMacroFeature.Warp("Wizard", "wizard", new BlockPos(44, 119, 93)), new DianaMacroFeature.Warp("Stonks", "stonks", new BlockPos(-36, 70, -81)), new DianaMacroFeature.Warp("Dark Auction", "da", new BlockPos(91, 75, 173)), new DianaMacroFeature.Warp("Taylor", "taylor", new BlockPos(29, 73, -42)) };
        ITEMS = CollectionsKt.listOf(warps);
        settingCategory = warpsCategory;
        idxs = CollectionsKt.toIntArray(CollectionsKt.toList(CollectionsKt.getIndices(ITEMS)));
        Iterable iterable = ITEMS;
        String str = "Uses these warps to speed up travelling.";
        String str2 = "Warps";
        int[] idxs2 = idxs;
        SettingCategory settingCategory2 = settingCategory;
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            DianaMacroFeature.Warp warp2 = (DianaMacroFeature.Warp) item;
            list.add(warp2.getName());
        }
        List list2 = (List) list;
        Collection collection = list2;
        unlockedWarpsDelegate = SettingCategory.invokeWithDefaultsAlt(settingCategory2, idxs2, str2, str, (String[]) collection.toArray(new String[0]), null, null, null, 112, null);
        EntityType[] entityTypes = new EntityType[] { EntityTypes.ZOMBIE, EntityTypes.CAT, EntityTypes.IRON_GOLEM, EntityTypes.COW, EntityTypes.PLAYER };
        TRACKED_SET = SetsKt.setOf(entityTypes);
        String[] strs7 = new String[] { "ARCHAIC_SPADE", "DEIFIC_SPADE", "ANCESTRAL_SPADE" };
        ACTIVE_ITEMS = CollectionsKt.listOf(strs7);
        macroState = DianaMacroFeature.MacroState.START_PREDICTION;
        combatHelper = new MeleeCombatStrategy(null, 1, null);
        activeComponent = new BowWeaponHandler(null, 1, null);
        activeCombatHelper = new StraightLineWeaponHandler(null, 1, null);
        strafeCombatStrategy = new StrafeCombatStrategy(null, 1, null);
        witherImpactController = new WitherImpactController(null, 0, 3, null);
        lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
        entries = new CopyOnWriteArrayList();
        lookupCache = Caffeine.newBuilder().expireAfterWrite(2500L, TimeUnit.MILLISECONDS).build();
        activeLookupCache = Caffeine.newBuilder().expireAfterWrite(15L, TimeUnit.SECONDS).build();
        currentLookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
        primaryLookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.MINUTES).build();
        secondaryLookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
        cooldownTimer = new CooldownTimer(DurationKt.toDuration(250, DurationUnit.MILLISECONDS));
        activeCooldownTimer = new CooldownTimer(DurationKt.toDuration(3100, DurationUnit.MILLISECONDS));
        currentCooldownTimer = new CooldownTimer(DurationKt.toDuration(200, DurationUnit.MILLISECONDS), DurationKt.toDuration(150, DurationUnit.MILLISECONDS));
        activeLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
        currentLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
        primaryLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
    }

    public final void updateDianaMacroPass() {
        if (warp != null) {
            DianaMacroFeature.Warp warp2 = warp;
            INSTANCE.setUnlockedWarps(CollectionsKt.toIntArray(CollectionsKt.minus(ArraysKt.toList(INSTANCE.getUnlockedWarps()), Integer.valueOf(ITEMS.indexOf(warp2)))));
        }
        this.setMacroState(DianaMacroFeature.MacroState.WALK_TO_BURROW);
    }

@Override
    public MacroTravelSettings getTravelConfig() {
        return travelController;
    }

    @Override
    public HealingPolicy getActiveRoute() {
        HealingPolicy healingPolicy = healingSettings.getHealingPolicy();
        DianaMacroFeature.MacroState[] macroStates = new DianaMacroFeature.MacroState[] { DianaMacroFeature.MacroState.PLACING_POWER_ORB, DianaMacroFeature.MacroState.PLACING_FLARE, DianaMacroFeature.MacroState.PLACING_BLACK_HOLE, DianaMacroFeature.MacroState.USING_STUN_ITEMS };
        return !SetsKt.setOf(macroStates).contains(macroState) ? healingPolicy : null;
    }

    void handleActionCallback(int idx, int index, Function0 action, Function0 action2) {
        if (!WardrobeSwapperTask.INSTANCE.isRunning() && !LoadoutSwapperTask.INSTANCE.isRunning()) {
            if (((1 <= idx) && (idx < 28)) && (ArraysKt.contains(this.getLoadoutSwaps(), index) || idx <= 18)) {
                if (ArraysKt.contains(this.getLoadoutSwaps(), index)) {
                    LoadoutSwapperTask.INSTANCE.applyCount(idx, new LoadoutSwapperTask.LoadoutSettings(action, action2));
                } else {
                    WardrobeSwapperTask.INSTANCE.applyCountPrimary(idx, new WardrobeSwapperTask.WardrobeSettings(action, action2));
                }
            } else {
                action2.invoke();
            }
        }
    }

    public final boolean canBlockPos(BlockPos pos) {
        Iterable keys = activeLookupCache.asMap().keySet();
        boolean flag;
        if (keys instanceof Collection && ((Collection) keys).isEmpty()) {
            flag = false;
        } else {
            for (Object item : keys) {
                BlockPos pos2 = (BlockPos) item;
                if (pos2.distSqr(pos) <= 9.0) {
                    return true;
                }
            }
            flag = false;
        }
        return flag;
    }

    int getPrefire() {
        return ((Number) prefireDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8])).intValue();
    }

    static final boolean computeBlockPos(BlockPos pos, Cat cat) {
        return cat.tickCount <= 10 && cat.position().distanceTo(WorldUtils.centerOf(pos)) <= 2.0 && INSTANCE.canLivingEntity(cat) && HypixelMobTracker.isTrackableMobDefault(HypixelMobTracker.INSTANCE, cat, null, 1, null);
    }

    @Subscribe(priority = 100)
    public final void onPlayerDeathFailsafeEvent(PlayerDeathFailsafeEvent playerDeathFailsafeEvent) {
        playerDeathFailsafeEvent.cancel();
        this.updateDianaMacroFallback();
        this.resetTransientState();
    }

    public final List getItems() {
        return DianaMacroTasks.getItems(this);
    }

    public final List getACTIVE_ITEMS() {
        return ACTIVE_ITEMS;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        DianaMacroTasks.onStart(this, start);
    }

    public final CooldownTimer getCooldownTimer() {
        return cooldownTimer;
    }

    void updateDianaMacroDetail() {
        this.resetTransientState();
        SkyblockMacroBase.swapLobbyWithDefaults(this, null, null, null, 7, null);
    }

    public static final void handleBlockPosNow(BlockPos pos) {
        if (macroState == DianaMacroFeature.MacroState.DIG_BURROW) {
            NebulaChatLogger.logText(INSTANCE.getMacroName(), "Can't aim at burrow " + pos + ", moving to another spot");
            secondaryLookupCache.put(MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer()), Unit.INSTANCE);
            rotationHandle = null;
            INSTANCE.setMacroState(DianaMacroFeature.MacroState.WALK_TO_BURROW);
        }
    }

    public static final Unit updateDianaMacroCore() {
        currentActive = false;
        return Unit.INSTANCE;
    }

    public static final void updateDianaMacroMain() {
        DianaMacroTasks.updateDianaMacroMain();
    }

    public static final boolean canPosition(Vec3 vec, BlockPos pos, BlockPos pos2) {
        if (WorldUtils.getBlockStateOrCached(pos2).isRedstoneConductor(MinecraftAccessor.getLevel(), pos2) && WorldUtils.getBlockStateOrCached(pos2.above()).getCollisionShape(MinecraftAccessor.getLevel(), pos2.above()).isEmpty() && WorldUtils.getBlockStateOrCached(pos2.above(2)).getCollisionShape(MinecraftAccessor.getLevel(), pos2.above(2)).isEmpty() && secondaryLookupCache.getIfPresent(pos2) == null) {
            Vec3 vec2 = WorldUtils.topCenterOf(pos2).add(0.0, 1.62, 0.0);
            if (Objects.equals(RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, vec2, Rotation.COMPANION.resolveRotationSecondary(vec, vec2), 3.0, false, false, false, false, null, 240, null).getBlockPos(), pos)) {
                return true;
            }
        }
        return false;
    }

    public final void setMacroState(DianaMacroFeature.MacroState macroState2) {
        NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + macroState2);
        HotbarSlotStack.INSTANCE.resetState();
        if (macroState2 == DianaMacroFeature.MacroState.START_PREDICTION) {
            lastTimestamp = 0L;
        } else if (macroState2 == DianaMacroFeature.MacroState.DIG_BURROW && lastTimestamp == 0L) {
            lastTimestamp = java.lang.System.currentTimeMillis();
        }
        macroState = macroState2;
    }

    public static final Unit handleBlockPos(BlockPos pos, String str) {
        if (!MinecraftAccessor.getPlayer().onGround() && !MinecraftAccessor.getPlayer().isInLiquid()) {
            return Unit.INSTANCE;
        } else {
            secondaryLookupCache.put(currentTargetPos, Unit.INSTANCE);
            int idx = counter++;
            String macroName2 = INSTANCE.getMacroName();
            int index = counter;
            BlockPos pos2 = currentTargetPos;
            NebulaChatLogger.logText(macroName2, "Pathfinding to " + pos2 + " for burrow " + pos + " failed (" + index + "/5)");
            if (counter >= 5) {
                counter = 0;
                NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), "Pathfinding failed too many times, swapping lobby...");
                INSTANCE.updateDianaMacroDetail();
            } else {
                INSTANCE.setMacroState(DianaMacroFeature.MacroState.START_PREDICTION);
            }
            return Unit.INSTANCE;
        }
    }

    int[] getNotifyOnMobSpawn() {
        return (int[]) notifyOnMobSpawnDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
    }

    boolean getSwapWardrobeDuringFight() {
        return (Boolean) swapWardrobeDuringFightSetting.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
    }

    public static final boolean canCat(Cat cat) {
        return INSTANCE.canLivingEntity(cat);
    }

    DianaMacroFeature.BurrowType resolveBurrowType(ClientboundLevelParticlesPacket clientboundLevelParticlesPacket) {
        return Objects.equals(clientboundLevelParticlesPacket.getParticle().getType(), ParticleTypes.ENCHANTED_HIT.getType()) && clientboundLevelParticlesPacket.getCount() == 4 && clientboundLevelParticlesPacket.getMaxSpeed() == 0.01F && clientboundLevelParticlesPacket.getXDist() == 0.5F && clientboundLevelParticlesPacket.getYDist() == 0.1F && clientboundLevelParticlesPacket.getZDist() == 0.5F ? DianaMacroFeature.BurrowType.START : (Objects.equals(clientboundLevelParticlesPacket.getParticle().getType(), ParticleTypes.CRIT.getType()) && clientboundLevelParticlesPacket.getCount() == 3 && clientboundLevelParticlesPacket.getMaxSpeed() == 0.01F && clientboundLevelParticlesPacket.getXDist() == 0.5F && clientboundLevelParticlesPacket.getYDist() == 0.1F && clientboundLevelParticlesPacket.getZDist() == 0.5F ? DianaMacroFeature.BurrowType.MOB : (Objects.equals(clientboundLevelParticlesPacket.getParticle().getType(), ParticleTypes.DRIPPING_LAVA.getType()) && clientboundLevelParticlesPacket.getCount() == 2 && clientboundLevelParticlesPacket.getMaxSpeed() == 0.01F && clientboundLevelParticlesPacket.getXDist() == 0.35F && clientboundLevelParticlesPacket.getYDist() == 0.1F && clientboundLevelParticlesPacket.getZDist() == 0.35F ? DianaMacroFeature.BurrowType.TREASURE : null));
    }

    public static final boolean shouldDianaMacroFast() {
        int secondaryWeaponType = INSTANCE.getSecondaryWeaponType();
        return (!(2 <= secondaryWeaponType) || (secondaryWeaponType >= 4)) || !ArraysKt.contains(INSTANCE.getSecondaryWeaponMobs(), ArraysKt.indexOf(TEXT_ARRAY, "King Minos"));
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        if (targetPos != null) {
            BlockPos pos = targetPos;
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos), new Color(0, 170, 255, 160), new Color(0, 120, 220), 0.0, false, false, 56, null);
        }
        if (activeTargetPos != null) {
            BlockPos pos2 = activeTargetPos;
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos2), new Color(50, 255, 50, 160), new Color(0, 200, 0), 0.0, false, false, 56, null);
        }
        Iterable iterable = entries;
        for (Object item : iterable) {
            LivingEntity livingEntity2 = (LivingEntity) item;
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, MobHeadTextureUtil.resolveBoundsForEntity(livingEntity2, render3DEvent.getTickDelta()).inflate(0.1), new Color(255, 100, 100, 160), Color.RED, 0.0, false, false, 56, null);
        }
        Vec3 target_position = DianaIronBlockDodger.INSTANCE.getTARGET_POSITION();
        if (target_position != null) {
            Vec3 vec = target_position;
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, WorldUtils.cubeAround(vec, 0.25), new Color(200, 200, 200, 160), Color.GRAY, 0.0, false, false, 56, null);
        }
    }

    int[] getSecondaryWeaponMobs() {
        return (int[]) secondaryWeaponMobsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public static final boolean dispatchHandlerCallbackNow(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final void handleDianaMacroNow(int idx) {
        if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), INSTANCE) && !INSTANCE.isPaused() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.HUB) {
            INSTANCE.handleDianaMacro(idx);
        }
    }

    void updateDianaMacroPrimary() {
        if (currentComponent != null) {
            currentComponent.stop();
        }
        currentComponent = null;
    }

    public final void setTargetPos(BlockPos pos) {
        targetPos = pos;
    }

    boolean getFollowBurrowChain() {
        return (Boolean) followBurrowChainSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    boolean getDodgeIronBlocks() {
        return (Boolean) dodgeIronBlocksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    public static final Unit updateDianaMacroSecondary() {
        currentActive = false;
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to restore setup.");
        return Unit.INSTANCE;
    }

    public final MacroStatsTracker.NamedEntry getBurrowsStat() {
        return burrowsStat;
    }

    public static final boolean shouldDianaMacroCached() {
        return INSTANCE.hasRequiredRole();
    }

    public static final Unit handleDianaMacroAlt(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    void updateDianaMacroAlt() {
        if (CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
            if (warp == null || !(WorldUtils.distanceToBlockCorner(MinecraftAccessor.getPlayer().position(), warp.getPos()) > 5.0) && MinecraftAccessor.getLevel().isLoaded(warp.getPos())) {
                if (MinecraftAccessor.getPlayer().onGround()) {
                    if (this.resolveBlockPosNow() != null) {
                        this.setMacroState(DianaMacroFeature.MacroState.WALK_TO_BURROW);
                        NebulaChatLogger.logText(this.getMacroName(), "Using existing burrow position after warp");
                    } else {
                        this.setMacroState(DianaMacroFeature.MacroState.START_PREDICTION);
                        NebulaChatLogger.logText(this.getMacroName(), "Starting prediction after warp");
                    }
                }
            } else {
                if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), primaryLastTriggeredAt), DurationKt.toDuration(3, DurationUnit.SECONDS)) >= 0) {
                    NebulaChatLogger.logText(this.getMacroName(), "Warp was not confirmed, retrying...");
                    primaryLastTriggeredAt = System.INSTANCE.now();
                    NebulaChatLogger.valueWithDefaults("/warp " + warp.getCommand(), false, 2, null);
                }
            }
        }
    }

    public static final boolean isDianaMacroNow() {
        return INSTANCE.getSecondaryWeaponType() == 0;
    }

    public static final void updateDianaMacroCustom() {
        INSTANCE.updateDianaMacro();
    }

    int getWeaponType() {
        return ((Number) weaponTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
    }

    void updateDianaMacroStrict() {
        DianaMacroTasks.updateDianaMacroStrict(this);
    }

    BlockPos resolveBlockPos() {
        return DianaMacroTasks.resolveBlockPos(this);
    }

    public static final boolean canPosition(Vec3 vec, LivingEntity livingEntity2) {
        return WorldUtils.horizontalDistance(livingEntity2.position(), vec) < 10.0 && INSTANCE.canLivingEntity(livingEntity2) && HypixelMobTracker.isTrackableMobDefault(HypixelMobTracker.INSTANCE, livingEntity2, null, 1, null) && !MinosHunterCaptureHandler.INSTANCE.matchesLivingEntity(livingEntity2) && (!(livingEntity2 instanceof RemotePlayer) || entries.contains(livingEntity2) || livingEntity2.tickCount <= 100 || livingEntity2.walkAnimation.position() > 0.0F || livingEntity2.hurtTime > 0);
    }

    void updateDianaMacroRelaxed() {
        if (DianaBurrowParticleTracker.INSTANCE.hasBurrowParticle()) {
            RotationController.INSTANCE.stopTask();
            this.setMacroState(DianaMacroFeature.MacroState.WALK_TO_BURROW);
        } else if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), activeLastTriggeredAt), DurationKt.toDuration(3, DurationUnit.SECONDS)) > 0) {
            NebulaChatLogger.logText(this.getMacroName(), "Prediction timed out with " + DianaEchoPredictor.INSTANCE.getITEMS().size() + " trail particles accepted");
            this.resetTransientState();
            activeCooldownTimer.reset();
        } else if (activeTargetPos == null && (this.getFollowBurrowChain() || this.resolveBlockPos() == null)) {
            if (targetPos == null) {
                if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), DianaEchoPredictor.INSTANCE.getActiveLastTriggeredAt()), DurationKt.toDuration(500, DurationUnit.MILLISECONDS)) > 0 && this.shouldDianaMacroNow() && activeCooldownTimer.hasElapsed(true)) {
                    NebulaChatLogger.logText(this.getMacroName(), "Particle trail ended without a burrow guess (" + DianaEchoPredictor.INSTANCE.getITEMS().size() + " trail particles accepted), using spade again...");
                    DianaEchoPredictor.INSTANCE.resetEchoPredictor();
                    InputController.INSTANCE.rightClick();
                    cooldownTimer.reset();
                }
            } else {
                if (DianaEchoPredictor.INSTANCE.getITEMS().size() >= 4 || KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), DianaEchoPredictor.INSTANCE.getActiveLastTriggeredAt()), DurationKt.toDuration(700, DurationUnit.MILLISECONDS)) > 0) {
                    RotationController.INSTANCE.stopTask();
                    this.setMacroState(DianaMacroFeature.MacroState.WALK_TO_BURROW);
                }
            }
        } else {
            RotationController.INSTANCE.stopTask();
            this.setMacroState(DianaMacroFeature.MacroState.WALK_TO_BURROW);
        }
    }

    boolean canBlockPosNow(BlockPos pos) {
        return DianaMacroTasks.canBlockPosNow(this, pos);
    }

    public static final boolean isLivingEntity(LivingEntity livingEntity2, LivingEntity livingEntity3) {
        return livingEntity3.isDeadOrDying() || livingEntity3.getId() == livingEntity2.getId() || !INSTANCE.canLivingEntity(livingEntity3);
    }

    BlockPos resolveBlockPosNow() {
        return DianaMacroTasks.resolveBlockPosNow(this);
    }


    Number getAttackWardrobeSlot() {
        return (Number) attackWardrobeSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
    }

    boolean getAotvToAirborneMobs() {
        return (Boolean) aotvToAirborneMobsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    void updateDianaMacroFull() {
        currentTargetPos = null;
        boolean flag;
        if (activeTargetPos != null) {
            BlockPos pos = activeTargetPos;
            flag = activeLookupCache.getIfPresent(pos) != null;
        } else {
            flag = false;
        }
        if (flag) {
            BlockPos blockPos = DianaBurrowParticleTracker.INSTANCE.getBlockPos();
            if (blockPos != null) {
                activeTargetPos = blockPos;
                targetPos = blockPos;
                lastTimestamp = 0L;
                INSTANCE.updateDianaMacroStep();
                INSTANCE.setMacroState(DianaMacroFeature.MacroState.WALK_TO_BURROW);
                return;
            }
        }
        BlockPos pos2 = this.resolveBlockPosNow();
        if (pos2 == null) {
            this.updateDianaMacroStep();
            activeTargetPos = null;
            targetPos = null;
            this.setMacroState(DianaMacroFeature.MacroState.START_PREDICTION);
        } else {
            BlockPos pos3 = pos2;
            if (java.lang.System.currentTimeMillis() - lastTimestamp > 10000L) {
                NebulaChatLogger.processTextPrimary(this.getMacroName(), "Digging timed out, swapping lobby...");
                this.updateDianaMacroDetail();
            } else if (lookupCache.getIfPresent(pos3) == null && java.lang.System.currentTimeMillis() - lastTimestamp > 3500L) {
                NebulaChatLogger.logText(this.getMacroName(), "Predicted burrow was not confirmed, predicting again...");
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                this.updateDianaMacroStep();
                activeTargetPos = null;
                targetPos = null;
                primaryTargetPos = null;
                DianaBurrowParticleTracker.INSTANCE.resetBurrowParticle();
                this.setMacroState(DianaMacroFeature.MacroState.START_PREDICTION);
                cooldownTimer.reset();
            } else if (this.getSwapWardrobeDuringFight() || lookupCache.getIfPresent(pos3) != DianaMacroFeature.BurrowType.MOB || Objects.equals(primaryTargetPos, pos3) || this.getAttackWardrobeSlot().intValue() == 0) {
                Integer intVal = SkyBlockMenuHelper.INSTANCE.findCount(ACTIVE_ITEMS);
                if (intVal != null) {
                    int idx = intVal;
                    if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != idx && this.shouldDianaMacroNow()) {
                        HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, null, 6, null);
                    }
                    if (!WorldUtils.getBlockStateOrCached(pos3).isAir() || KotlinStdlib.durationCompare(currentCooldownTimer.getElapsedDuration(), DurationKt.toDuration(1, DurationUnit.SECONDS)) >= 0) {
                        Rotation rotation = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos3, 3.0, null, false, false, false, false, false, true, false, null, 1772, null);
                        if (rotation == null) {
                            NebulaChatLogger.logText(this.getMacroName(), "Burrow " + pos3 + " is out of reach, walking closer");
                            secondaryLookupCache.put(MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer()), Unit.INSTANCE);
                            this.updateDianaMacroStep();
                            this.setMacroState(DianaMacroFeature.MacroState.WALK_TO_BURROW);
                        } else {
                            Rotation rotation2 = rotation;
                            HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                            if ((hitResult instanceof EntityHitResult ? (hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null).getEntity() : null) instanceof Zombie && Objects.equals(RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), Rotation.COMPANION.getRotationSecondary(), 3.0, false, false, false, false, null, 248, null).getBlockPos(), pos3)) {
                                if (MinecraftAccessor.getInstance().missTime == 0 && currentCooldownTimer.hasElapsed(true)) {
                                    InputController.INSTANCE.leftClick();
                                }
                            } else if (Rotation.COMPANION.getRotationSecondary().computeDistance(rotation2) < 3.0F && MinecraftAccessor.getInstance().hitResult instanceof EntityHitResult) {
                                NebulaChatLogger.logText(this.getMacroName(), "An entity is blocking burrow " + pos3 + ", moving to another spot");
                                secondaryLookupCache.put(MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer()), Unit.INSTANCE);
                                this.updateDianaMacroStep();
                                this.setMacroState(DianaMacroFeature.MacroState.WALK_TO_BURROW);
                            } else {
                                hitResult = MinecraftAccessor.getInstance().hitResult;
                                if (Objects.equals(hitResult instanceof BlockHitResult ? (hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null).getBlockPos() : null, pos3)) {
                                    if (MinecraftAccessor.getInstance().missTime > 0 || MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != idx || !CooldownTimer.hasElapsedWithDefaults(currentCooldownTimer, false, 1, null)) {
                                        return;
                                    }
                                    if (currentLookupCache.getIfPresent(pos3) == null) {
                                        lastTriggeredAt = KotlinReflectBridge.Instant_minus_LRDsOJo(System.INSTANCE.now(), currentCooldownTimer.getElapsedDuration());
                                    }
                                    currentCooldownTimer.reset();
                                    InputController.INSTANCE.leftClick();
                                    this.executeDianaMacroNative(pos3);
                                } else {
                                    InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                                    rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new BlockAim(pos3, 3.0), new AimSettings(0.7, ((Runnable) () -> DianaMacroFeature.handleBlockPosNow(pos3))), false, 4, null);
                                }
                            }
                        }
                    }
                }
            } else if (this.shouldDianaMacroNow()) {
                primaryTargetPos = pos3;
                InputController.INSTANCE.releaseAllInputs();
                this.handleActionCallback(this.getAttackWardrobeSlot().intValue(), 0, ((kotlin.jvm.functions.Function0) DianaMacroFeature::updateDianaMacroActive), ((kotlin.jvm.functions.Function0) DianaMacroFeature::updateDianaMacroLocal));
            }
        }
    }

    public static final class Warp {

        public final String name;

        public final String command;

        public final BlockPos pos;

        public final String getName() {
            return this.name;
        }

        public final BlockPos getPos() {
            return this.pos;
        }

        public final String getCommand() {
            return this.command;
        }

        public Warp(String name2, String command2, BlockPos pos2) {
            this.name = name2;
            this.command = command2;
            this.pos = pos2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof DianaMacroFeature.Warp)) {
                return false;
            } else {
                DianaMacroFeature.Warp warp2 = (DianaMacroFeature.Warp) other;
                if (!Objects.equals(this.name, warp2.name)) {
                    return false;
                } else {
                    return (Objects.equals(this.command, warp2.command)) && (Objects.equals(this.pos, warp2.pos));
                }
            }
        }

        @Override
        public String toString() {
            BlockPos pos2 = this.pos;
            String command2 = this.command;
            String name2 = this.name;
            return "Warp(name=" + name2 + ", command=" + command2 + ", pos=" + pos2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.name.hashCode();
            idx = idx * 31 + this.command.hashCode();
            return idx * 31 + this.pos.hashCode();
        }
    }

    public static final class LivingEntityFilter implements Function1 {

        public static final DianaMacroFeature.LivingEntityFilter INSTANCE = new DianaMacroFeature.LivingEntityFilter();

        public final Boolean canEntityFilter(Object obj) {
            return obj instanceof LivingEntity;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canEntityFilter(obj);
        }
    }

    public static enum BurrowType {

        START, MOB, TREASURE;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static final class CatFilter implements Function1 {

        public static final DianaMacroFeature.CatFilter INSTANCE = new DianaMacroFeature.CatFilter();

        public final Boolean canCatFilter(Object obj) {
            return obj instanceof Cat;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canCatFilter(obj);
        }
    }

    public static final class ActiveCatFilter implements Function1 {

        public final Vec3 targetPosition;

        public final double threshold;

        public ActiveCatFilter(Vec3 targetPosition2, double threshold2) {
            this.targetPosition = targetPosition2;
            this.threshold = threshold2;
        }

        public final Boolean computeEntity(Entity entity) {
            return entity.position().distanceTo(this.targetPosition) < this.threshold;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeEntity((Entity) obj);
        }
    }

    public static final class CurrentCatFilter implements Function1 {

        public static final DianaMacroFeature.CurrentCatFilter INSTANCE = new DianaMacroFeature.CurrentCatFilter();

        public final Boolean canCatFilter(Object obj) {
            return obj instanceof Cat;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canCatFilter(obj);
        }
    }

    public static enum MacroState {

        START_PREDICTION,
        WAIT_PREDICTION,
        WARPING,
        WALK_TO_BURROW,
        DIG_BURROW,
        PLACING_POWER_ORB,
        PLACING_FLARE,
        PLACING_BLACK_HOLE,
        USING_STUN_ITEMS,
        COMBAT;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());





}

    public static final class ConditionPredicate implements Function1 {

        public final Vec3 targetPosition;

        public final double threshold;

        public ConditionPredicate(Vec3 targetPosition2, double threshold2) {
            this.targetPosition = targetPosition2;
            this.threshold = threshold2;
        }

        public final Boolean computeEntity(Entity entity) {
            return entity.position().distanceTo(this.targetPosition) < this.threshold;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeEntity((Entity) obj);
        }
    }

    

    public static final class AsyncFetchCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final BlockPos targetPos;

        public AsyncFetchCoroutine(BlockPos targetPos2, Continuation continuation) {
            super(2, continuation);
            this.targetPos = targetPos2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (MacroLifecycleManager.INSTANCE.getActiveMacro() == DianaMacroFeature.INSTANCE && DianaMacroFeature.INSTANCE.getMacroState() == DianaMacroFeature.MacroState.DIG_BURROW) {
                        DianaMacroFeature.handleDianaMacroFeature(DianaMacroFeature.INSTANCE, this.targetPos);
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new DianaMacroFeature.AsyncFetchCoroutine(this.targetPos, continuation);
        }

        public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
            return ((DianaMacroFeature.AsyncFetchCoroutine) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.resolveCoroutineScope((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class ActiveAsyncFetchCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public ActiveAsyncFetchCoroutine(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (MacroLifecycleManager.INSTANCE.getActiveMacro() == DianaMacroFeature.INSTANCE && !DianaMacroFeature.INSTANCE.isPaused() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.HUB) {
                        LivingEntity livingEntity2 = (LivingEntity) CollectionsKt.firstOrNull(DianaMacroFeature.INSTANCE.getItems());
                        if (livingEntity2 != null) {
                            LivingEntity livingEntity3 = livingEntity2;
                            DianaMacroFeature.setLivingEntity(livingEntity3);
                            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                            DianaMacroFeature.handleDianaMacroFeature(DianaMacroFeature.INSTANCE);
                            DianaMacroFeature.INSTANCE.setMacroState(DianaMacroFeature.MacroState.COMBAT);
                            InputController.INSTANCE.releaseAllInputs();
                        }
                        return Unit.INSTANCE;
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new DianaMacroFeature.ActiveAsyncFetchCoroutine(continuation);
        }

        public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
            return ((DianaMacroFeature.ActiveAsyncFetchCoroutine) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.resolveCoroutineScope((CoroutineScope) obj, (Continuation) obj2);
        }
    }



   public final static class CretanBullWaitHandler {
      public static final DianaMacroFeature.CretanBullWaitHandler INSTANCE = new DianaMacroFeature.CretanBullWaitHandler();
      public static int selectedIndex = -1;
      public static Vec3 targetPosition;
      public static int counter;
      public static boolean active;

      public final boolean isActive() {
         return active;
      }

      public final boolean isLivingEntity(LivingEntity livingEntity2) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            return false;
         } else {
            LocalPlayer player2 = player;
            if (!(livingEntity2 instanceof Cow)) {
               this.updateBullWait();
               return false;
            } else {
               if (active && selectedIndex != ((Cow)livingEntity2).getId()) {
                  this.updateBullWait();
               }

               if (active || !((double)player2.distanceTo(livingEntity2) <= 3.0) && !(((Cow)livingEntity2).getDeltaMovement().horizontalDistanceSqr() <= 0.15)) {
                  if (!active) {
                     NebulaChatLogger.logText("Cretan Bull is running around, going to his spot and waiting for him");
                     FireVeilController.INSTANCE.stopIfRunning();
                     selectedIndex = ((Cow)livingEntity2).getId();
                     targetPosition = null;
                     counter = 0;
                     active = true;
                     SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(livingEntity2.position());
                     WalkSettings walkSettings = new WalkSettings(new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.5, 0.0, false, 111, null));
                     Vec3 vec = livingEntity2.position().add(0.0, 1.0, 0.0);
                     PathfindingEngine.handlePathfindingEngineAlt(
                        PathfindingEngine.INSTANCE,
                        spatialTarget,
                        null,
                        new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> DianaMacroFeature.CretanBullWaitHandler.handleText((java.lang.String) str)), 0.5, vec, walkSettings),
                        null,
                        10,
                        null
                     );
                  }

                  if (!LagDetectorFeature.INSTANCE.isUiState()) {
                     if (targetPosition != null) {
                        Vec3 vec2 = targetPosition;
                        if (WorldUtils.horizontalDistance(vec2, livingEntity2.position()) <= 0.05) {
                           int idx = counter++;
                        } else {
                           targetPosition = livingEntity2.position();
                           counter = 0;
                        }
                     } else {
                        targetPosition = livingEntity2.position();
                     }
                  }

                  if (counter >= 8) {
                     this.updateBullWait();
                     return false;
                  } else {
                     return PathfindingEngine.INSTANCE.hasPathfindingEngine();
                  }
               } else {
                  return false;
               }
            }
         }
      }

      public final void updateBullWait() {
         if (active) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         }

         selectedIndex = -1;
         targetPosition = null;
         counter = 0;
         active = false;
      }

      public static final Unit handleText(String str) {
         counter = 8;
         return Unit.INSTANCE;
      }
   }

   public final static class DianaHudSingletons {
      public static final DianaMacroFeature.DianaHudSingletons INSTANCE = new DianaMacroFeature.DianaHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(-925705099, false, ((kotlin.jvm.functions.Function2) (composer, number) -> DianaMacroFeature.DianaHudSingletons.renderDianaHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderDianaHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            DianaMacroHudOverlay.renderDianaMacro(composer, 0);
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
