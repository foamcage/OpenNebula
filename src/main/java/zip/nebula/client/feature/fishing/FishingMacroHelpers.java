package zip.nebula.client.feature.fishing;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.CharsKt;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import kotlinx.serialization.json.JsonElementBuildersKt;
import kotlinx.serialization.json.JsonObjectBuilder;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.assets.IconSource;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MinMaxValue;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeAlertEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.FailsafeEvents.PlayerDeathFailsafeEvent;
import zip.nebula.client.event.ChatEvents.ReceiveMessageEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.CombatWeaponHelper;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.combat.healing.HealingSettings;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.combat.core.StrafeCombatStrategy;
import zip.nebula.client.feature.combat.weapons.StraightLineWeaponHandler;
import zip.nebula.client.feature.economy.tracker.LootValueTracker;
import zip.nebula.client.feature.failsafes.detector.FailedRodCastFailsafe;
import zip.nebula.client.feature.failsafes.detector.LavaReplacedFailsafe;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.mining.HeatManagementTask;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.feature.slayer.core.MoodyGrappleshotController;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.FishingModule;
import zip.nebula.client.nativebridge.WindowFocusBridge;
import zip.nebula.client.network.packet.IrcAndChatPackets.DirectSendMessagePacket;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.pet.PetSwapperTask;
import zip.nebula.client.skyblock.party.SkyBlockPartyTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.skyblock.wardrobe.WardrobeSwapperTask;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.human.IdleLookHandle;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.fishing.mechanics.FishingCastSimulator;
import zip.nebula.client.feature.fishing.mechanics.FishingSpotFinder;
import zip.nebula.client.feature.fishing.mechanics.FishingWaterChunkScanner;
import zip.nebula.client.feature.fishing.mechanics.WaterSubmergeRecoveryTask;
import zip.nebula.client.feature.fishing.tasks.AutoRainTask;
import zip.nebula.client.feature.fishing.tasks.BlackHoleTracker;
import zip.nebula.client.feature.fishing.tasks.FishingCatchParser;
import zip.nebula.client.feature.fishing.tasks.FishingEntityHelper;
import zip.nebula.client.feature.fishing.tasks.FishingFlarePlacerTask;
import zip.nebula.client.feature.fishing.tasks.FishingMacroHudOverlay;
import zip.nebula.client.feature.fishing.tasks.FishingTrashDropTask;
import zip.nebula.client.feature.fishing.tasks.FishingTrashManager;

/** Extracted helper routines for {@link FishingMacroFeature}. */
final class FishingMacroHelpers {
    private FishingMacroHelpers() {}

    static void updateFishingMacroAgain(FishingMacroFeature self) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            FishingMacroFeature.FishingRodCastGuard.INSTANCE.updateCastGuard();
            FishingMacroFeature.counter = self.getSneakWhileFishing() ? 15 : 0;
            if (FishingMacroFeature.rotationHandle != null && (!self.getCatchGoldenFish() || !FishingEntityHelper.INSTANCE.isBobberOnGoldenFish())) { self.updateFishingMacroFull(); }
            if (CooldownTimer.hasElapsedWithDefaults(FishingMacroFeature.timeoutTimer, false, 1, null)) {
                if (player2.fishing == null && !RotationController.INSTANCE.isRunning() && player2.onGround()) {
                    if (!CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.ROD, true)) {
                        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                    } else if (FailedRodCastFailsafe.INSTANCE.shouldCastFailsafe()) {
                        FishingMacroFeature.nextActive = false;
                        FishingMacroFeature.activeLastTriggeredAt = System.INSTANCE.now();
                        self.setText("Casting");
                        if (self.shouldFishingMacroMain()) {
                            FailedRodCastFailsafe.INSTANCE.updateCastFailsafe();
                        }
                        self.setFishingMacroAlt(250L);
                        FishingMacroFeature.timeoutTimer.reset();
                    }
                } else if (!StringsKt.isBlank(self.getPetOnReel()) && !FishingMacroFeature.nextActive && !StringsKt.equals(SkyBlockProfileTracker.INSTANCE.getText(), self.getPetOnReel(), true) && ((player2.fishing != null) && (player2.fishing.isInLiquid()))) {
                    FishingMacroFeature.nextActive = true;
                    PetSwapperTask.INSTANCE.processTextPrimary(self.getPetOnReel(), new PetSwapperTask.PetSettings(((kotlin.jvm.functions.Function0) FishingMacroFeature::updateFishingMacroOnce)));
                } else if (FishingTargetScanner.INSTANCE.isStateFallback()) {
                    FishingMacroFeature.primaryCounter = 0;
                    if (self.isFishingMode(FishingMacroFeature.FishingMode.TROPHY) && self.getTrophyJumpOnReel()) { self.executeFishingMacroNativeNow(); } else {
                        self.executeFishingMacroNativeSafe();
                        self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.POSITION_CENTER, self.getRecastDelay().longValue());
                    }
                } else if (FishingTargetScanner.INSTANCE.hasState() && !FishingTargetScanner.INSTANCE.isStateSecondary()) {
                    FishingMacroFeature.primaryCounter++;
                    if (FishingMacroFeature.primaryCounter >= 5) {
                        String str = "Disabling after 5 anti-stuck recast attempts in a row.";
                        NebulaChatLogger.processTextSecondary(self.getMacroName(), str);
                        DesktopNotificationService.INSTANCE.processText(self.getMacroName(), str);
                        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                    } else {
                        self.setText("Bobber stuck, recasting");
                        InputController.INSTANCE.rightClick();
                        FishingMacroFeature.timeoutTimer.reset();
                        self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.POSITION_CENTER, self.getRecastDelay().longValue());
                    }
                } else {
                    if (self.getCatchGoldenFish()) {
                        ArmorStand armorStand = FishingEntityHelper.INSTANCE.findNearestGoldenFishStand();
                        if (armorStand != null) {
                            if (FishingEntityHelper.INSTANCE.isBobberOnGoldenFish()) {
                                Vec3 vec = FishingEntityHelper.INSTANCE.predictGoldenFishAimPoint(armorStand);
                                FishingMacroFeature.rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new PositionAim(vec, 0.4), new AimSettings(0.4), false, 4, null);
                                return;
                            }
                            if (FishingMacroFeature.GoldenFishTracker.INSTANCE.getRotation() != null) {
                                if (player2.fishing == null) {
                                    self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.STARTING, self.getRecastDelay().longValue());
                                    return;
                                }
                                double value = !player2.fishing.isInWater() && !player2.fishing.isInLava() ? 0.2 : 0.5;
                                if (!FishingEntityHelper.INSTANCE.isMovingFasterThan(player2.fishing, value)) {
                                    InputController.INSTANCE.rightClick();
                                    self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.STARTING, 250L);
                                }
                                return;
                            }
                        }
                    }
                    if (AutoBaitTask.INSTANCE.shouldAutoBait()) {
                        AutoBaitTask.INSTANCE.handleResult(Unit.INSTANCE, Unit.INSTANCE);
                    } else {
                        if (self.getAntiAfk() && FishingMacroFeature.primaryLastTriggeredAt.compareTo(System.INSTANCE.now()) < 0 && (!(FishingMacroFeature.component != null) || (!FishingMacroFeature.component.isActive())) && !RotationController.INSTANCE.isRunning()) {
                            FishingMacroFeature.component = RotationController.invokeWithDefaults(RotationController.INSTANCE, 5.0F, 0.0, 0.0, null, 0.0, 30, null);
                        }
                    }
                }
            }
        }
    }

    static void updateFishingMacroQuick(FishingMacroFeature self) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            if (!CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.ROD, true)) {
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
            } else {
                FishingMacroFeature.counter = self.getSneakWhileFishing() ? 15 : 0;
                if (!RotationController.INSTANCE.isRunning() && (player2.onGround() || FishingCastSimulator.INSTANCE.intersectsAnyFluid(player2.getBoundingBox()))) {
                    boolean flag = self.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE) && self.getHotspotChangerTarget() == 1;
                    if (self.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)) {
                        self.updateFishingMacroStrict();
                        if (!flag && (PredictedHotspotOverlay.INSTANCE.getPairValue() == null || PredictedHotspotOverlay.INSTANCE.shouldPredictedHotspotSafe())) {
                            FishingMacroFeature.canFishingMacroFeature(self, null, false, 3, null);
                            return;
                        }
                    }
                    if (flag) {
                        Pair pairValue = PredictedHotspotOverlay.INSTANCE.getPairValue();
                        if (pairValue == null || self.isFishingMacro() && !PredictedHotspotOverlay.INSTANCE.hasPredictedHotspot() || !self.isFishingMacro() && (WorldUtils.getBlockStateOrCached(FishingMacroFeature.activeTargetPos).getFluidState().isEmpty() || WorldUtils.horizontalDistance((Vec3) pairValue.getFirst(), WorldUtils.centerOf(FishingMacroFeature.activeTargetPos)) > 8.0)) {
                            self.executeFishingMacroNative();
                            return;
                        }
                    }
                    Rotation rotation2 = FishingMacroFeature.GoldenFishTracker.INSTANCE.computeRotationNative();
                    if (rotation2 == null) {
                        NebulaChatLogger.processTextSecondary(self.getMacroName(), "Unable to find rotation to pond!");
                        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                    } else {
                        Rotation rotation3 = rotation2;
                        if (self.getAntiAfk() && FishingMacroFeature.primaryLastTriggeredAt.compareTo(System.INSTANCE.now()) < 0) {
                            FishingMacroFeature.primaryLastTriggeredAt = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(Random.Default.nextLong(2137L, 13337L), DurationUnit.MILLISECONDS));
                        }
                        if (!self.shouldFishingMacroSafe() && self.getTrashRemoval() && FishingTrashManager.INSTANCE.shouldFishingTrash()) {
                            Pair pairValue2 = FishingTrashManager.INSTANCE.getPairValue();
                            if (pairValue2 != null) {
                                FishingTrashDropTask.INSTANCE.handlePairValueNow(pairValue2, Unit.INSTANCE);
                                return;
                            }
                        }
                        FishingFlarePlacerTask.DeployableKind deployableKind = FishingFlarePlacerTask.INSTANCE.resolveDeployableKind(flag);
                        if (deployableKind != null) {
                            FishingFlarePlacerTask.INSTANCE.handleDeployableKind(deployableKind, FishingMacroFeature.MacroState.STARTING);
                        } else {
                            RotationTarget exactAim = new ExactAim(rotation3);
                            Runnable task = FishingMacroFeature::updateFishingMacroFast;
                            Runnable task2 = FishingMacroFeature::updateFishingMacroNow;
                            RotationController.invokeWithDefaults(RotationController.INSTANCE, exactAim, new AimSettings(0.8, false, task2, task), false, 4, null);
                        }
                    }
                }
            }
        }
    }

    static void updateFishingMacroPass(FishingMacroFeature self) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            if (player2.fishing != null && CombatWeaponHelper.INSTANCE.isWeaponReady()) { self.shouldFishingMacroMain(); } else {
                int idx = self.getHotspotChangerTarget() == 1 ? 10 : 5;
                if (FishingMacroFeature.currentCounter >= idx) {
                    NebulaChatLogger.processTextSecondary(self.getMacroName(), "Failed to find or reach a new " + self.getWormhole() + " after " + idx + " attempts.");
                    DesktopNotificationService.INSTANCE.processText(self.getMacroName(), "Failed to find " + self.getWormhole() + " after " + idx + " attempts.");
                    MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                } else {
                    PredictedHotspotOverlay.RadarSignalPacket radarSignalPacket = PredictedHotspotOverlay.INSTANCE.getRadarSignalPacket();
                    if (radarSignalPacket == null) {
                        if (self.getHotspotChangerTarget() == 1) {
                            int index = FishingMacroFeature.currentCounter++;
                            self.setFishingMacroAlt(1337L);
                            return;
                        }
                        if (!CombatWeaponHelper.INSTANCE.matchesText("HOTSPOT_RADAR")) {
                            CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.RADAR, true);
                            self.setFishingMacroAlt(250L);
                        } else {
                            self.shouldFishingMacroMain();
                            int index2 = FishingMacroFeature.currentCounter++;
                            self.setFishingMacroAlt(1337L);
                        }
                    } else { self.executeFishingMacroNative(radarSignalPacket); }
                }
            }
        }
    }

    static Unit handleText(String str) {
        if (FishingMacroFeature.INSTANCE.getMacroState() != FishingMacroFeature.MacroState.COME_BACK) {
            return Unit.INSTANCE;
        } else if (Objects.equals(str, "Not enough mana")) {
            NebulaChatLogger.processText(FishingMacroFeature.INSTANCE.getMacroName(), "Not enough mana, waiting " + FishingMacroFeature.INSTANCE.getNotEnoughManaRetryDelay().intValue() + "s...");
            FishingMacroFeature.INSTANCE.setFishingMacroAlt(FishingMacroFeature.INSTANCE.getNotEnoughManaRetryDelay().longValue() * (long) 1000);
            return Unit.INSTANCE;
        } else {
            NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "Unable to pathfind back to fishing spot.");
            FishingMacroFeature.INSTANCE.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.POSITION_CENTER, 250L);
            return Unit.INSTANCE;
        }
    }

    static Unit updateFishingMacroPrimary() {
        FishingMacroFeature.cachedActive = false;
        if (MacroLifecycleManager.INSTANCE.hasState() && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE) && !FishingMacroFeature.INSTANCE.isPaused() && FishingMacroFeature.INSTANCE.getMacroState() == FishingMacroFeature.MacroState.AWAITING) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if ((player != null ? player.fishing : null) != null) {
                FishingMacroFeature.INSTANCE.executeFishingMacroNativeSafe();
                PathfindingEngine.INSTANCE.setPathfindingEngineSafe(DurationKt.toDuration(1300, DurationUnit.MILLISECONDS));
                FishingMacroFeature.INSTANCE.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.POSITION_CENTER, FishingMacroFeature.INSTANCE.getRecastDelay().longValue());
                return Unit.INSTANCE;
            }
        }
        return Unit.INSTANCE;
    }

    static boolean shouldFishingMacroMain(FishingMacroFeature self) {
        if (!MacroLifecycleManager.INSTANCE.hasState() || !Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), self) || self.isPaused()) {
            return false;
        } else if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), FishingMacroFeature.secondaryLastTriggeredAt), DurationKt.toDuration(200, DurationUnit.MILLISECONDS)) < 0) {
            return false;
        } else {
            FishingMacroFeature.secondaryLastTriggeredAt = System.INSTANCE.now();
            InputController.INSTANCE.rightClick();
            self.setText("Right-clicking");
            return true;
        }
    }

    static WarpRoute resolveWarpRoute(FishingMacroFeature self) {
        String altText = FishingMacroFeature.conditionPredicate.getAltText();
        String str = altText.length() > 0 ? altText : null;
        WarpRoute warpRoute;
        if (str != null) {
            String text = str;
            warpRoute = new WarpRoute("Fishing Macro Return Back", text, FishingMacroFeature.conditionPredicate, CollectionsKt.emptyList());
        } else {
            warpRoute = null;
        }
        return warpRoute;
    }

    static void updateFishingMacroSafe(FishingMacroFeature self) {
        if (!WardrobeSwapperTask.INSTANCE.isRunning() && !LoadoutSwapperTask.INSTANCE.isRunning()) {
            if (FishingMacroFeature.currentActive) {
                if (FishingFlarePlacerTask.INSTANCE.shouldFlarePlacerNow()) {
                    FishingFlarePlacerTask.INSTANCE.handleDeployableKind(FishingFlarePlacerTask.DeployableKind.POWER_ORB, FishingMacroFeature.MacroState.ATTACKING);
                    return;
                }
                FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
            } else { self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.POSITION_CENTER, 250L); }
        }
    }

    static void onReceiveAlt(FishingMacroFeature self, PacketEvent.Receive receive) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE && self.isFishingMode(FishingMacroFeature.FishingMode.TROPHY)) {
            Packet packet = receive.getPacket();
            if (packet instanceof ClientboundLevelParticlesPacket) {
                ClientboundLevelParticlesPacket clientboundLevelParticlesPacket = (packet instanceof ClientboundLevelParticlesPacket ? (ClientboundLevelParticlesPacket) packet : null);
                if (Objects.equals(clientboundLevelParticlesPacket.getParticle().getType(), ParticleTypes.CLOUD) && clientboundLevelParticlesPacket.getCount() == 15 && clientboundLevelParticlesPacket.getMaxSpeed() == 0.05F) { NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> FishingMacroFeature.handleClientboundLevelParticlesPacket(clientboundLevelParticlesPacket))); }
            }
        }
    }

    static boolean shouldFishingMacro() {
        if (FishingMacroFeature.INSTANCE.getWardrobeSlotFishing().intValue() != 0) {
            int fishingType = FishingMacroFeature.INSTANCE.getFishingType();
            if (((0 <= fishingType) && (fishingType < 3)) || FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)) {
                return false;
            }
        }
        return true;
    }

    static boolean shouldFishingMacroNow() {
        if (FishingMacroFeature.INSTANCE.getWardrobeSlotFishing().intValue() != 0) {
            int fishingType = FishingMacroFeature.INSTANCE.getFishingType();
            if (((0 <= fishingType) && (fishingType < 3)) || FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)) {
                return false;
            }
        }
        return true;
    }

    static boolean shouldFishingMacroCached() {
        if (FishingMacroFeature.INSTANCE.getWardrobeSlotFishing().intValue() != 0) {
            int fishingType = FishingMacroFeature.INSTANCE.getFishingType();
            if (((0 <= fishingType) && (fishingType < 3)) || FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)) {
                return false;
            }
        }
        return true;
    }

    static boolean shouldFishingMacroHelper() {
        if (FishingMacroFeature.INSTANCE.getCatchGoldenFish()) {
            int fishingType = FishingMacroFeature.INSTANCE.getFishingType();
            if ((((0 <= fishingType) && (fishingType < 3)) || FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)) && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE) {
                return false;
            }
        }
        return true;
    }

    static boolean shouldFishingMacroPass() {
        if (FishingMacroFeature.INSTANCE.getWardrobeSlotFishing().intValue() != 0) {
            int fishingType = FishingMacroFeature.INSTANCE.getFishingType();
            if (((0 <= fishingType) && (fishingType < 3)) || FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)) {
                return false;
            }
        }
        return true;
    }

    static void handleArrivedAt(boolean flag) {
        FishingMacroFeature.INSTANCE.setText("Arrived at fishing spot");
        InputController.INSTANCE.releaseAllInputs();
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
        RotationController.INSTANCE.stopTask();
        if (flag && !PredictedHotspotOverlay.INSTANCE.hasPredictedHotspot()) { FishingMacroFeature.INSTANCE.executeFishingMacroNative(); } else {
            FishingMacroFeature.handleFishingMacroFeature(FishingMacroFeature.INSTANCE, FishingMacroFeature.MacroState.STARTING, null, 2, null);
        }
    }

    static boolean shouldFishingMacroRelaxed() {
        if (FishingMacroFeature.INSTANCE.getWardrobeSlotFishing().intValue() != 0) {
            int fishingType = FishingMacroFeature.INSTANCE.getFishingType();
            if (((0 <= fishingType) && (fishingType < 3)) || FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)) {
                return false;
            }
        }
        return true;
    }

    static boolean shouldFishingMacroNinth() {
        if (FishingMacroFeature.INSTANCE.getWardrobeSlotFishing().intValue() != 0) {
            int fishingType = FishingMacroFeature.INSTANCE.getFishingType();
            if (((0 <= fishingType) && (fishingType < 3)) || FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)) {
                return false;
            }
        }
        return true;
    }

    static boolean shouldFishingMacroDelta() {
        if (FishingMacroFeature.INSTANCE.getWardrobeSlotFishing().intValue() != 0) {
            int fishingType = FishingMacroFeature.INSTANCE.getFishingType();
            if (((0 <= fishingType) && (fishingType < 3)) || FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)) {
                return false;
            }
        }
        return true;
    }

    static boolean canFishingMacroFeature(FishingMacroFeature fishingMacroFeature, Vec3 vec, boolean flag, int idx, Object obj) {
        if ((idx & 1) != 0) {
            vec = null;
        }
        if ((idx & 2) != 0) {
            flag = true;
        }
        return fishingMacroFeature.checkFishingMacroNative(vec, flag);
    }

    static boolean isLivingEntity(FishingMacroFeature self, LivingEntity livingEntity, CombatStrategy combatStrategy) {
        if (self.getWeaponType() == 1 && SeaCreatureCombatManager.INSTANCE.canLivingEntityNow(livingEntity)) {
            return true;
        } else {
            double value = combatStrategy instanceof MeleeCombatStrategy ? SkyBlockItemUtils.resolveEntries(MinecraftAccessor.getPlayer().getInventory().getSelectedItem()) : 10.0;
            HitResult hitResult = RaycastUtil.raycastCombinedByRotationDefault(RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity.getEyePosition(), null, 2, null), value, value, null, false, false, null, 240, null);
            return MobHeadTextureUtil.matchesEntityAlt(livingEntity, hitResult instanceof EntityHitResult ? (hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null).getEntity() : null);
        }
    }

    static void handleRotation(Rotation rotation2, BlockPos pos) {
        if (FishingMacroFeature.INSTANCE.getMacroState() == FishingMacroFeature.MacroState.DODGING_THUNDER) {
            if (rotation2 == null || RaycastUtil.canEtherwarpToBlockDefault(RaycastUtil.INSTANCE, Rotation.COMPANION.getRotationSecondary(), pos, null, 0.0F, 12, null)) {
                FishingMacroFeature.INSTANCE.shouldFishingMacroMain();
                FishingMacroFeature.INSTANCE.setFishingMacroAlt(250L);
            }
        }
    }

    static void updateFishingMacroStrict(FishingMacroFeature self) {
        if (FishingMacroFeature.activeTargetPos != null) {
            BlockPos pos = FishingMacroFeature.activeTargetPos;
            if (!Objects.equals(pos, FishingMacroFeature.targetPos) && WorldUtils.getBlockStateOrCached(pos).isAir() && !WorldUtils.getBlockStateOrCached(pos.below()).getFluidState().isEmpty()) {
                FishingMacroFeature.activeTargetPos = pos.below();
            }
        }
    }

    static void handleLivingEntity(LivingEntity livingEntity) {
        if (MobHeadTextureUtil.matchesEntity(livingEntity)) {
            SeaCreatureCombatManager.INSTANCE.handleLivingEntity(livingEntity, DurationKt.toDuration(30, DurationUnit.SECONDS));
        } else {
            SeaCreatureCombatManager.INSTANCE.removeLivingEntity(livingEntity);
        }
    }

    static Unit handleTextNow(String str) {
        if (FishingMacroFeature.INSTANCE.getMacroState() == FishingMacroFeature.MacroState.POSITION_CENTER) {
            NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "Unable to reach the fishing spot: " + str);
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(FishingMacroFeature.INSTANCE, MacroLifecycleManager.Mode.AUTOMATION);
        }
        return Unit.INSTANCE;
    }

    static Unit updateProfit() {
        FishingMacroFeature.INSTANCE.getSessionStats().getText("Profit").processTarget();
        LootValueTracker.INSTANCE.resetState();
        FishingCatchParser.INSTANCE.updateCatchParser();
        NebulaChatLogger.processText(FishingMacroFeature.INSTANCE.getMacroName(), "Profit calculator reset!");
        return Unit.INSTANCE;
    }

    static void updateFishingMacroAlt() {
        if (CooldownTimer.hasElapsedWithDefaults(FishingMacroFeature.cooldownTimer, false, 1, null)) {
            FishingMacroFeature.timeoutTimer.reset();
            FishingMacroFeature.INSTANCE.shouldFishingMacroMain();
            FishingMacroFeature.INSTANCE.setText("Tapping target");
        }
    }

    static void onFailsafeAlertEvent(FishingMacroFeature self, FailsafeAlertEvent failsafeAlertEvent) {
        if (!failsafeAlertEvent.isCancelled() && failsafeAlertEvent.getSeverity() != FailsafeAlertEvent.Severity.Griefing) {
            NebulaChatLogger.logText("Failsafe triggered, going back to the fishing spot soon...");
            FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.POSITION_CENTER, null, 2, null);
        }
    }

    static void updateFishingMacroFast() {
        if (FishingMacroFeature.INSTANCE.getMacroState() == FishingMacroFeature.MacroState.STARTING) {
            FishingMacroFeature.currentCounter = 0;
            FishingMacroFeature.handleFishingMacroFeature(FishingMacroFeature.INSTANCE, FishingMacroFeature.MacroState.AWAITING, null, 2, null);
        }
    }

    static void handleFishingMacroFeature(FishingMacroFeature fishingMacroFeature, FishingMacroFeature.MacroState macroState, Long longVal, int idx, Object obj) {
        if ((idx & 2) != 0) {
            longVal = null;
        }
        fishingMacroFeature.executeFishingMacroNativeAlt(macroState, longVal);
    }

    static String getTextNow(FishingMacroFeature self) {
        String text = self.getMacroState().name();
        CharSequence text2 = text.toLowerCase(Locale.getDefault());
        String[] strs = new String[] { "_" };
        return KotlinStringUtils.joinToString(KotlinStdlib.splitStrings(text2, strs, false, 0, 6), " ", ((kotlin.jvm.functions.Function1) str -> FishingMacroFeature.formatCharSequence((java.lang.String) str)));
    }

    static void handleLivingEntity(boolean flag, boolean flag2, boolean flag3, LivingEntity livingEntity) {
        if (!SeaCreatureCombatManager.INSTANCE.shouldCreatureCombatCached() && (!flag || !flag2) && !flag3) {
            SeaCreatureCombatManager.INSTANCE.updateCreatureCombatNow();
            SeaCreatureCombatManager.INSTANCE.setLivingEntityNow(livingEntity);
        }
    }

    static boolean onFailsafeResume(FishingMacroFeature self) {
        if (self.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)) {
            FishingMacroFeature.activeTargetPos = null;
            FishingMacroFeature.targetPos = null;
        }
        return true;
    }

    static void onDisable(FishingMacroFeature self) {
        self.resetTransientState();
        PredictedHotspotOverlay.INSTANCE.updatePredictedHotspot();
    }

    static void onReturned(FishingMacroFeature self) {
        SouthReachesRecoveryTask.INSTANCE.handleResult(Unit.INSTANCE, Unit.INSTANCE);
        if (SouthReachesRecoveryTask.INSTANCE.isRunning()) {
            return;
        }
        if (self.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)) {
            FishingMacroFeature.activeTargetPos = null;
            FishingMacroFeature.targetPos = null;
            FrogglesHotspotTracker.INSTANCE.updateFrogglesHotspot();
            self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.FINDING_HOTSPOT, 500L);
        } else if (self.getMacroState() != FishingMacroFeature.MacroState.ATTACKING) {
            self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.POSITION_CENTER, 500L);
        } else {
            SeaCreatureCombatManager.handleSeaCreatureCombatManager(SeaCreatureCombatManager.INSTANCE, false, false, 3, null);
        }
    }

    static void resetTransientState(FishingMacroFeature self) {
        if (self.getMacroState() == FishingMacroFeature.MacroState.RETURNING_TO_SOUTH_REACHES_SPOT) {
            FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.POSITION_CENTER, null, 2, null);
        }
        FireVeilController.INSTANCE.stopTask();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        EtherwarpExecutorTask.INSTANCE.stopIfRunning();
        HotbarSlotStack.INSTANCE.resetState();
        RotationController.INSTANCE.stopTask();
        self.updateFishingMacroCore();
        self.updateFishingMacroFull();
        LavaReplacedFailsafe.INSTANCE.resetDetector();
        FailedRodCastFailsafe.INSTANCE.resetDetector();
        AutoRainTask.INSTANCE.stopTask();
        AutoBaitTask.INSTANCE.stopTask();
        AutoLotusEaterTask.INSTANCE.stopTask();
        HeatManagementTask.INSTANCE.stopTask();
        FishingPoolEscapeTask.INSTANCE.stopTask();
        WaterSubmergeRecoveryTask.INSTANCE.stopTask();
        FishingFlarePlacerTask.INSTANCE.stopTask();
        FishingTrashDropTask.INSTANCE.stopTask();
        PetSwapperTask.INSTANCE.stopTask();
        WardrobeSwapperTask.INSTANCE.stopIfRunning();
        LoadoutSwapperTask.INSTANCE.stopIfRunning();
        FishingMacroFeature.FishingRodCastGuard.INSTANCE.updateCastGuardNow();
        FishingMacroFeature.fishingGrappleshot.resetStatePrimary();
        FrogglesHotspotTracker.INSTANCE.updateFrogglesHotspot();
        FishingTargetScanner.INSTANCE.setActive(null);
        FishingMacroFeature.counter = 0;
        FishingMacroFeature.activeCounter = 0;
        FishingMacroFeature.primaryLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
        FishingMacroFeature.secondaryLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
        FishingMacroFeature.activeLastTriggeredAt = System.INSTANCE.now();
        FishingMacroFeature.lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
        FishingMacroFeature.currentLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
        FishingMacroFeature.currentCounter = 0;
        FishingMacroFeature.active = false;
        FishingMacroFeature.trackedSet.clear();
        FishingMacroFeature.primaryActive = false;
        FishingMacroFeature.secondaryActive = false;
        FishingMacroFeature.cachedActive = false;
        FishingMacroFeature.nextActive = false;
        FishingMacroFeature.primaryCounter = 0;
        FishingMacroFeature.cooldownTimer.reset();
    }

    static boolean isBusy(FishingMacroFeature self) {
        if (MinecraftAccessor.getPlayer() == null || MinecraftAccessor.getLevel() == null) {
            return false;
        }
        if (Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "South Reaches")) {
            self.setFishingType(FishingMacroFeature.FishingMode.STRIDERSURFER.ordinal());
        }
        if (self.getWardrobeSlotFishing().intValue() != 0) {
            int[] slots = new int[] {
                self.getWardrobeSlotFishing().intValue(),
                self.getWardrobeSlotThunder().intValue(),
                self.getWardrobeSlotVanquisher().intValue(),
                self.getWardrobeSlotLordJawbus().intValue(),
                self.getWardrobeSlotTitanoboa().intValue(),
                self.getWardrobeSlotWikiTiki().intValue(),
                self.getWardrobeSlotReindrake().intValue(),
                self.getWardrobeSlotNessie().intValue(),
                self.getSetupSlotWormAttack().intValue()
            };
            int[] loadoutSwaps = self.getLoadoutSwaps();
            for (int i = 0; i < slots.length; i++) {
                if (slots[i] > 18 && !ArraysKt.contains(loadoutSwaps, i)) {
                    NebulaChatLogger.processTextSecondary(
                        self.getMacroName(),
                        "Wardrobe slots must be between 1 and 18. Select entries under Use Loadout For to use slots 19-27."
                    );
                    return false;
                }
            }
        }
        if (self.isFishingMode(FishingMacroFeature.FishingMode.BARN) && self.getBlockPos() == null) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "Set the fall down position close to the player for barn fishing!");
            return false;
        }
        if (self.isFishingMode(FishingMacroFeature.FishingMode.WORM)) {
            int lsm = self.getLootShareMode();
            if (lsm != 0 && SkyBlockPartyTracker.INSTANCE.getEntriesList() == 0) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "You must be in a party to use loot share mode for worm fishing!");
                return false;
            }
            if (lsm == 1 && !SkyBlockPartyTracker.INSTANCE.isEntry()) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "You must be the party leader to use Killer role for party worm fishing!");
                return false;
            }
            if (lsm == 2 && SkyBlockPartyTracker.INSTANCE.isEntry()) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "You cannot be the party leader to use Share role for party worm fishing!");
                return false;
            }
        }
        if (self.getUseBlackHole() && !self.isFishingMode(FishingMacroFeature.FishingMode.NORMAL)) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "Black Hole can only be used with Normal Fishing! Disabling this feature...");
            self.setUseBlackHole(false);
            return false;
        }
        return true;
    }

    static boolean onEnable(FishingMacroFeature self) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        }
        if (!SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "You must be on Skyblock!");
            return false;
        }
        FishingTargetScanner.INSTANCE.setActive(null);
        if (!self.isFishingMode(FishingMacroFeature.FishingMode.TROPHY)
            && !self.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)
            && FishingTargetScanner.INSTANCE.isStateInternal()) {
            NebulaChatLogger.processTextPrimary(
                self.getMacroName(),
                "Trophy Armor can only be used with Trophy and Hotspot/Wormhole fishing modes! Changing to Trophy Fishing Type."
            );
            self.setFishingType(FishingMacroFeature.FishingMode.TROPHY.ordinal());
            return false;
        }
        if (self.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE) && self.getHotspotChangerTarget() == 1) {
            String headId = SkyBlockItemUtils.resolveText(player.getItemBySlot(EquipmentSlot.HEAD));
            if (!Objects.equals(headId, "FROGGLES_DIAMOND") && !Objects.equals(headId, "FROGGLES_GOLD")) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "Wormhole changer needs Diamond or Gold Froggles.");
                return false;
            }
        }
        if (!player.onGround() && !self.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "You must be on the ground!");
            return false;
        }
        if (self.isFishingMode(FishingMacroFeature.FishingMode.BARN)) {
            BlockPos fallPos = self.getBlockPos();
            if (fallPos == null || WorldUtils.horizontalDistance(player.position(), WorldUtils.centerOf(fallPos)) > 15.0) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "Set the fall down position close to the player for barn fishing!");
                return false;
            }
        }
        if (self.getUseBlackHole()) {
            if (!CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.BLACK_HOLE, false)
                || !CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.AXE, false)) {
                return false;
            }
        }
        if (!CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.ROD, false)) {
            return false;
        }
        if (self.isFishingMode(FishingMacroFeature.FishingMode.BARN)
            && !CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.AOTVE, false)) {
            return false;
        }
        if (!self.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER)
            && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GALATEA
            && !CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.AXE, false)) {
            return false;
        }
        if (self.getForceFlayOnMobsHPAbove().doubleValue() > 0.0
            && !CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.FLAY, false)) {
            return false;
        }
        if (self.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER)) {
            if (!CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.FLAY, false)
                || !CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.AXE, false)) {
                return false;
            }
            if (self.getWeaponType() != 0 && self.getWeaponType() != 4) {
                self.setWeaponType(0);
            }
        } else {
            int wt = self.getWeaponType();
            FishingMacroFeature.FishingGearSlot reqSlot = wt == 1
                ? FishingMacroFeature.FishingGearSlot.AOTVE
                : (wt == 4 ? FishingMacroFeature.FishingGearSlot.FLAY : FishingMacroFeature.FishingGearSlot.WEAPON);
            if (!CombatWeaponHelper.INSTANCE.canHandleEntry(reqSlot, false)) {
                return false;
            }
        }
        if (!FishingMacroFeature.AbiphoneHeatGuard.INSTANCE.shouldHeatGuard()) {
            return false;
        }
        FishingMacroFeature.FishingRodCastGuard.INSTANCE.updateCastGuardNow();
        FishingMacroFeature.conditionPredicate = SkyBlockProfileTracker.INSTANCE.getEntry();
        FishingMacroFeature.rotation = null;
        FishingMacroFeature.targetPosition = null;
        FishingMacroFeature.activeTargetPos = null;
        FishingWaterChunkScanner.INSTANCE.resetChunkScanner();
        SeaCreatureCombatManager.handleSeaCreatureCombatManager(SeaCreatureCombatManager.INSTANCE, false, 1, null);
        FishingFlarePlacerTask.INSTANCE.updateFlarePlacerSafe();
        FishingMacroFeature.activeTargetPosition = null;
        if (self.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)) {
            if (self.getPondSelection() != 0) {
                NebulaChatLogger.processTextPrimary(
                    self.getMacroName(),
                    "Warning! Hotspot changer requires automatic pond selection. This setting has been overridden."
                );
                self.setPondSelection(0);
            }
            if (self.getHotspotChangerTarget() == 0 && SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "HOTSPOT_RADAR" }) == null) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "You need a Hotspot Radar for hotspot changer. Disabling.");
                return false;
            }
            FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.FINDING_HOTSPOT, null, 2, null);
            return true;
        }
        if (!self.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER) && self.getPondSelection() == 0) {
            BlockPos pondPos = FishingSpotFinder.INSTANCE.getBlockPos();
            if (pondPos == null) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "Unable to find any pond nearby!");
                return false;
            }
            FishingMacroFeature.activeTargetPos = pondPos;
        }
        FishingMacroFeature.targetPos = self.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER)
            ? SouthReachesRecoveryTask.INSTANCE.getANCHOR_POS()
            : MobHeadTextureUtil.resolveBlockPosForEntity(player);
        if (self.isFishingMode(FishingMacroFeature.FishingMode.BARN) && self.getTravelConfig().isState()) {
            NebulaChatLogger.processTextPrimary(
                self.getMacroName(),
                "Warning! You have Etherwarp in Travel Modes, make sure you are standing at the edge so it can actually etherwarp back from fall down position."
            );
        }
        if (self.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER)) {
            self.setPondSelection(0);
            FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.POSITION_CENTER, null, 2, null);
            SouthReachesRecoveryTask.INSTANCE.handleResult(Unit.INSTANCE, Unit.INSTANCE);
        } else {
            FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.STARTING, null, 2, null);
        }
        return true;
    }

    static void executeFishingMacroNative(FishingMacroFeature self, PredictedHotspotOverlay.RadarSignalPacket radarSignalPacket) {
        FishingHotspotPredictor.PredictionResult res = FishingHotspotPredictor.INSTANCE.computePredictionResultNative(radarSignalPacket);
        if (Intrinsics.areEqual(res, FishingHotspotPredictor.PredictionResult.Pending.INSTANCE)) {
            return;
        }
        if (Intrinsics.areEqual(res, FishingHotspotPredictor.PredictionResult.Unavailable.INSTANCE)) {
            self.setFishingMacroAlt(1000L);
        } else if (Intrinsics.areEqual(res, FishingHotspotPredictor.PredictionResult.RateLimited.INSTANCE)) {
            self.setFishingMacroAlt(30000L);
        } else if (Intrinsics.areEqual(res, FishingHotspotPredictor.PredictionResult.NotFound.INSTANCE)) {
            NebulaChatLogger.logText(self.getMacroName(), "Unable to find " + self.getWormhole() + " near " + radarSignalPacket.getTargetPosition());
            PredictedHotspotOverlay.INSTANCE.updatePredictedHotspot();
            if (radarSignalPacket.getByteVal() != 2) {
                FishingMacroFeature.currentCounter++;
                self.setFishingMacroAlt(60000L);
            } else {
                self.setFishingMacroAlt(1337L);
            }
        } else if (res instanceof FishingHotspotPredictor.PredictionResult.Found) {
            self.executeFishingMacroNative((FishingHotspotPredictor.PredictionResult.Found) res, radarSignalPacket);
        } else {
            throw new NoWhenBranchMatchedException();
        }
    }

    static void executeFishingMacroNative(
        FishingMacroFeature self,
        FishingHotspotPredictor.PredictionResult.Found found,
        PredictedHotspotOverlay.RadarSignalPacket radarSignalPacket
    ) {
        BlockPos pos = found.getTargetPos();
        if (pos == null) {
            FishingMacroFeature.currentCounter++;
            self.setFishingMacroAlt(1337L);
            return;
        }
        PredictedHotspotOverlay.INSTANCE.handlePosition(
            found.getTargetPosition(),
            found.getThreshold(),
            radarSignalPacket.getByteVal() == 1
        );
        FishingMacroFeature.targetPos = pos;
        FishingMacroFeature.activeTargetPos = found.isActive() ? pos : WorldUtils.toBlockPos(found.getTargetPosition());
        self.updateFishingMacroStrict();
        NebulaChatLogger.logText(
            self.getMacroName(),
            "Found new hotspot: "
                + found.isActive()
                + " | source "
                + Byte.valueOf(radarSignalPacket.getByteVal())
                + " | asked "
                + radarSignalPacket.getTargetPosition()
                + " | match "
                + found.getTargetPosition()
                + " | "
                + FishingMacroFeature.targetPos
                + " | "
                + FishingMacroFeature.activeTargetPos
        );
        LocalPlayer player = MinecraftAccessor.getPlayer();
        long delay = player != null && player.position().distanceTo(WorldUtils.centerOf(pos)) > 20.0 ? 1000L : 0L;
        self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.POSITION_CENTER, delay);
    }

    static void executeFishingMacroNative(FishingMacroFeature self) {
        FishingMacroFeature.currentCounter++;
        if (self.getHotspotChangerTarget() == 1) {
            FishingMacroFeature.canFishingMacroFeature(self, null, false, 3, null);
            NebulaChatLogger.logText(self.getMacroName(), "Approaching the wormhole again");
            return;
        }
        NebulaChatLogger.processText(self.getMacroName(), "Predicted hotspot doesn't seem to match the actual hotspot, finding a new one...");
        PredictedHotspotOverlay.INSTANCE.updatePredictedHotspot();
        FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.FINDING_HOTSPOT, null, 2, null);
    }

    static void onReceiveMessageEvent(FishingMacroFeature self, ReceiveMessageEvent event) {
        DirectSendMessagePacket msg = event.getMessage();
        if (!Objects.equals(msg.getName(), "FishingMacro")) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (!Objects.equals(msg.getTo(), player != null ? player.getUUID() : null) || AutoBaitTask.INSTANCE.isRunning()) {
            return;
        }
        ClientPacketListener conn = MinecraftAccessor.getInstance().getConnection();
        if (conn == null) {
            return;
        }
        Collection<PlayerInfo> online = conn.getOnlinePlayers();
        if (online == null) {
            return;
        }
        PlayerInfo matched = null;
        for (PlayerInfo info : online) {
            if (Objects.equals(info.getProfile().id(), msg.getFrom())) {
                matched = info;
                break;
            }
        }
        if (matched == null) {
            return;
        }
        String senderName = matched.getProfile().name();
        String content = msg.getMessage();
        if (Objects.equals(content, "ATTACKED_LOOT_SHARE") && self.getLootShareMode() == 1) {
            FishingMacroFeature.trackedSet.add(senderName);
            self.setText(senderName + " has attacked the loot share!");
            if (SeaCreatureCombatManager.INSTANCE.shouldCreatureCombatDirect() && self.getMacroState() != FishingMacroFeature.MacroState.ATTACKING) {
                self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.ATTACKING, 500L);
            }
        } else if (Objects.equals(content, "FORCE_ATTACK")) {
            self.setText(senderName + " requested to attack in loot share mode.");
            FishingMacroFeature.active = true;
            if (self.getLootShareMode() == 2 && self.getMacroState() != FishingMacroFeature.MacroState.ATTACKING) {
                FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
            }
        }
    }

    static void onPlayerDeathFailsafeEvent(FishingMacroFeature self, PlayerDeathFailsafeEvent event) {
        event.cancel();
        if (self.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)) {
            FishingMacroFeature.activeTargetPos = null;
            FishingMacroFeature.targetPos = null;
            FrogglesHotspotTracker.INSTANCE.updateFrogglesHotspot();
            self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.FINDING_HOTSPOT, 500L);
            return;
        }
        if (!SeaCreatureCombatManager.INSTANCE.shouldCreatureCombatNow()
            && FishingMacroFeature.canFishingMacroFeature(self, null, false, 3, null)) {
            return;
        }
        self.resetTransientState();
        self.setText("Going back to the fishing spot...");
        self.handleMacroState(
            SeaCreatureCombatManager.INSTANCE.shouldCreatureCombatNow()
                ? FishingMacroFeature.MacroState.ATTACKING
                : FishingMacroFeature.MacroState.POSITION_CENTER
        );
        if (self.canReturnBack()) {
            MacroBase.returnBackAndContinueWithDefaults(self, null, null, null, 7, null);
        }
    }

    static void executeFishingMacroNativeAlt(FishingMacroFeature self, FishingMacroFeature.MacroState newState, Long delayMs) {
        FishingMacroFeature.MacroState prevState = self.getMacroState();
        self.setText("State: " + prevState + " -> " + newState);
        if (newState == FishingMacroFeature.MacroState.FINDING_HOTSPOT && prevState != newState) {
            PredictedHotspotOverlay.INSTANCE.updatePredictedHotspot();
        }
        if (prevState != newState && (prevState == FishingMacroFeature.MacroState.ATTACKING || newState == FishingMacroFeature.MacroState.ATTACKING)) {
            List items = SeaCreatureCombatManager.INSTANCE.getItems();
            String joined = KotlinStringUtils.joinToString(items, ", ", (Function1)(it -> FishingMacroFeature.formatCharSequenceAlt((LivingEntity)it)));
            self.setText("Targets (" + items.size() + "): " + joined);
        }
        if (prevState == FishingMacroFeature.MacroState.AWAITING && newState != FishingMacroFeature.MacroState.AWAITING) {
            FishingMacroFeature.FishingRodCastGuard.INSTANCE.updateCastGuardNow();
            self.updateFishingMacroCore();
            self.updateFishingMacroFull();
        }
        if (prevState != newState) {
            if (prevState == FishingMacroFeature.MacroState.RETURNING_TO_SOUTH_REACHES_SPOT) {
                SouthReachesRecoveryTask.INSTANCE.stopTask();
            }
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            EtherwarpExecutorTask.INSTANCE.stopIfRunning();
            HotbarSlotStack.INSTANCE.resetState();
            FishingMacroFeature.fishingGrappleshot.resetStatePrimary();
        }
        self.handleMacroState(newState);
        if (delayMs != null) {
            self.setFishingMacroAlt(delayMs.longValue());
        }
        if (newState != FishingMacroFeature.MacroState.POSITION_CENTER
            && newState != FishingMacroFeature.MacroState.STARTING
            && newState != FishingMacroFeature.MacroState.AWAITING
            && newState != FishingMacroFeature.MacroState.WAITING_FOR_ENTITY) {
            FishingMacroFeature.activeCounter = 0;
        }
        if (RotationController.INSTANCE.isRunning()) {
            RotationController.INSTANCE.stopTask();
        }
        if (newState == FishingMacroFeature.MacroState.ATTACKING && !self.isFishingMode(FishingMacroFeature.FishingMode.WORM)) {
            FishingMacroFeature.counter = 0;
        }
    }

    static void executeFishingMacroNativeNow(FishingMacroFeature self) {
        if (FishingMacroFeature.cachedActive) {
            return;
        }
        FishingMacroFeature.cachedActive = true;
        self.setText("Jumping before trophy reel");
        InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyJump);
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(1, (Function0) FishingMacroFeature::updateFishingMacroLocal);
        self.setFishingMacroAlt(300L);
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(5, (Function0) FishingMacroFeature::updateFishingMacroPrimary);
    }

    static void executeFishingMacroNativeSafe(FishingMacroFeature self) {
        if (!MacroLifecycleManager.INSTANCE.hasState()
            || !Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), self)
            || self.isPaused()) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        FishingHook hook = player != null ? player.fishing : null;
        if (hook == null) {
            return;
        }
        FishingMacroFeature.activeTargetPosition = hook.position();
        FishingSpawnTracker.INSTANCE.setFishingSpawn(hook.getId());
        Instant now = System.INSTANCE.now();
        FishingMacroFeature.currentLastTriggeredAt = now;
        FishingMacroFeature.secondaryLastTriggeredAt = now;
        self.setText("Reeling");
        InputController.INSTANCE.rightClick();
    }

    static boolean checkFishingMacroNative(FishingMacroFeature self, Vec3 vec, boolean resetFroggles) {
        if (!MacroLifecycleManager.INSTANCE.hasState()
            || !Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), self)
            || self.isPaused()
            || AutoLotusEaterTask.INSTANCE.isRunning()
            || AutoBaitTask.INSTANCE.isRunning()
            || !self.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)) {
            return false;
        }
        BlockPos activePos = FishingMacroFeature.activeTargetPos;
        if (vec != null && activePos != null && WorldUtils.horizontalDistance(vec, WorldUtils.centerOf(activePos)) > 8.0) {
            return false;
        }
        FishingMacroFeature.activeTargetPos = null;
        FishingMacroFeature.targetPos = null;
        PredictedHotspotOverlay.INSTANCE.updatePredictedHotspot();
        if (resetFroggles) {
            FrogglesHotspotTracker.INSTANCE.updateFrogglesHotspot();
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null && player.fishing != null && !FishingTargetScanner.INSTANCE.isStateFallback()) {
            self.shouldFishingMacroMain();
        }
        InputController.INSTANCE.releaseAllInputs();
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        MinMaxValue delayRange = self.getHotspotChangeDelay();
        double minSec = delayRange.getMin();
        double maxSec = delayRange.getMax();
        double chosenSec = minSec + Random.Default.nextDouble() * RangesKt.coerceAtLeast(maxSec - minSec, 0.0);
        long delayMs = RangesKt.coerceAtLeast((long) (chosenSec * 1000.0), 500L);
        self.setText("Finding a new hotspot in " + delayMs + "ms...");
        self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.FINDING_HOTSPOT, delayMs);
        return true;
    }

    static Rotation computeGoldenFishRotation(FishingMacroFeature.GoldenFishTracker self) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        }
        Rotation currentRot = Rotation.COMPANION.getRotationSecondary();
        Rotation goldenRot = self.getRotation();
        if (goldenRot != null) {
            FishingMacroFeature.INSTANCE.setText("Rotating to golden fish: " + goldenRot);
            return goldenRot;
        }
        int pondSel = FishingMacroFeature.INSTANCE.getPondSelection();
        if (pondSel == 1) {
            Rotation staticRot = FishingMacroFeature.INSTANCE.getRotation();
            if (staticRot == null) {
                FishingMacroFeature.INSTANCE.setRotation(currentRot);
                FishingMacroFeature.INSTANCE.setText("Static rotation set to " + currentRot);
                return currentRot;
            }
            return self.shouldGoldenFish() ? self.resolveRotation(staticRot) : currentRot;
        }
        if (pondSel == 2) {
            Vec3 lookPos = FishingMacroFeature.INSTANCE.getTargetPosition();
            if (lookPos == null) {
                BlockHitResult hit = RaycastUtil.raycastBlockByRotationDefault(
                    RaycastUtil.INSTANCE,
                    player.getEyePosition(),
                    Rotation.COMPANION.getRotationSecondary(),
                    30,
                    false,
                    true,
                    false,
                    false,
                    null,
                    232,
                    null
                );
                if (hit.getType() != Type.BLOCK) {
                    return null;
                }
                BlockPos hitPos = hit.getBlockPos();
                if (WorldUtils.getBlockStateOrCached(hitPos).getFluidState().isEmpty()) {
                    return null;
                }
                Vec3 loc = hit.getLocation();
                FishingMacroFeature.INSTANCE.setTargetPosition(loc);
                return Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, loc, null, 2, null);
            }
            if (self.shouldGoldenFish()) {
                Rotation base = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, lookPos, null, 2, null);
                return self.resolveRotation(base);
            }
            return currentRot;
        }
        if (FishingMacroFeature.INSTANCE.isFishingMacro()
            && FishingCastSimulator.INSTANCE.intersectsAnyFluid(player.getBoundingBox())
            && PredictedHotspotOverlay.INSTANCE.hasPredictedHotspot()) {
            Rotation playerRot = new Rotation(Rotation.COMPANION.resolveFactorAlt(player.getYRot()), player.getXRot());
            if (FishingMacroFeature.INSTANCE.getRandomizeAim()) {
                FishingMacroFeature.INSTANCE.setText("Using randomized player rotation");
                return self.resolveRotation(playerRot);
            }
            FishingMacroFeature.INSTANCE.setText("Using current player rotation");
            return playerRot;
        }
        if (FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)
            && !FishingMacroFeature.INSTANCE.isFishingMacro()) {
            Pair pair = PredictedHotspotOverlay.INSTANCE.getPairValue();
            if (pair != null) {
                Vec3 hsVec = (Vec3) pair.getFirst();
                float hsRadius = ((Number) pair.getSecond()).floatValue();
                Rotation hsRot = FishingCastSimulator.INSTANCE.findRotationToHotspot(hsVec, hsRadius);
                if (hsRot != null) {
                    FishingMacroFeature.INSTANCE.setText("Using hotspot rotation");
                    return hsRot;
                }
            }
        }
        if (FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.WORM)) {
            for (Object item : FishingMacroFeature.GoldenFishTracker.ITEMS) {
                BlockPos checkPos = player.blockPosition().offset((BlockPos) item);
                FluidState fs = WorldUtils.getBlockStateOrCached(checkPos).getFluidState();
                if (!fs.isEmpty() && fs.is(FluidTags.LAVA)) {
                    Rotation lavaRot = Rotation.Companion.invokeWithDefaultsSecondary(
                        Rotation.COMPANION,
                        WorldUtils.centerOf(checkPos),
                        null,
                        2,
                        null
                    );
                    FishingMacroFeature.INSTANCE.setActiveTargetPos(checkPos);
                    FishingMacroFeature.INSTANCE.setText("Lava detected at " + checkPos + ", rotating to " + lavaRot);
                    return self.shouldGoldenFish() ? self.resolveRotation(lavaRot) : lavaRot;
                }
            }
        }
        BlockPos pondPos = FishingMacroFeature.INSTANCE.getActiveTargetPos();
        if (pondPos == null || WorldUtils.getBlockStateOrCached(pondPos).getFluidState().isEmpty()) {
            BlockPos foundPond = FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER)
                ? SouthReachesRecoveryTask.INSTANCE.getACTIVE_ANCHOR_POS()
                : FishingSpotFinder.INSTANCE.getBlockPos();
            FishingMacroFeature.INSTANCE.setActiveTargetPos(foundPond);
            pondPos = FishingMacroFeature.INSTANCE.getActiveTargetPos();
        }
        if (pondPos == null) {
            return null;
        }
        Rotation calcRot = FishingCastSimulator.INSTANCE.findRotationToPond(pondPos);
        if (calcRot == null) {
            return null;
        }
        if (calcRot.computeDistance(currentRot) <= FishingMacroFeature.INSTANCE.getMaximumRotationDistanceAllowed().floatValue()) {
            if (self.shouldGoldenFish()) {
                Rotation randRot = self.resolveRotation(currentRot);
                if (!FishingCastSimulator.INSTANCE.isCastBlockedBeforeFluid(randRot)) {
                    return randRot;
                }
            } else if (!FishingCastSimulator.INSTANCE.isCastBlockedBeforeFluid(currentRot)) {
                return currentRot;
            }
        }
        FishingMacroFeature.INSTANCE.setText("Using calculated rotation");
        return calcRot;
    }
}
