package zip.nebula.client.feature.fishing;

import zip.nebula.client.util.pathfinding.settings.EtherwarpSettings;
import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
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
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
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
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.pet.PetSwapperTask;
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
final class FishingMacroTasks {
    private FishingMacroTasks() {}

    static void updateFishingMacroActive(FishingMacroFeature self) {
        boolean flag = false;
        boolean matched = false;
        boolean matched2 = false;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            if (!FishingSpawnTracker.INSTANCE.shouldFishingSpawn()) {
                if (FishingMacroFeature.targetPos == null) {
                    if (self.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)) {
                        NebulaChatLogger.processText(self.getMacroName(), "Fishing spot unknown, finding new hotspot...");
                        FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.FINDING_HOTSPOT, null, 2, null);
                        return;
                    }
                    FishingMacroFeature.targetPos = MobHeadTextureUtil.resolveBlockPosForEntity(player2);
                }
                if (self.isFishingMode(FishingMacroFeature.FishingMode.BARN)) {
                    if (SeaCreatureCombatManager.INSTANCE.shouldCreatureCombat()) {
                        self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.FALL_DOWN, 250L);
                        return;
                    }
                    if ((double) FishingMacroFeature.targetPos.getY() - player2.position().y > 5.0) {
                        self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.COME_BACK, 250L);
                        return;
                    }
                }
                if (self.isFishingMode(FishingMacroFeature.FishingMode.WORM) && SeaCreatureCombatManager.INSTANCE.shouldCreatureCombatDirect()) {
                    self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.ATTACKING, 500L);
                } else {
                    if (FishingMacroFeature.currentActive && !SeaCreatureCombatManager.INSTANCE.shouldCreatureCombatNow()) {
                        Iterable items = SeaCreatureCombatManager.INSTANCE.getItems();
                        boolean matched3;
                        if (items instanceof Collection && ((Collection) items).isEmpty()) {
                            matched3 = true;
                        } else {
                            label369: {
                                for (Object item : items) {
                                    LivingEntity livingEntity = (LivingEntity) item;
                                    if (!MobHeadTextureUtil.matchesEntityAlt(livingEntity)) {
                                        matched3 = false;
                                        break label369;
                                    }
                                }
                                matched3 = true;
                            }
                        }
                        if (matched3) {
                            self.canFishingMacro(self.getWardrobeSlotFishing().intValue(), 0);
                            FishingMacroFeature.currentActive = false;
                            self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.CHANGING_ARMOR, 250L);
                            return;
                        }
                    }
                    if (AutoLotusEaterTask.INSTANCE.shouldLotusEater()) {
                        AutoLotusEaterTask.INSTANCE.handleResult(Unit.INSTANCE, Unit.INSTANCE);
                    } else if (AutoRainTask.INSTANCE.isAutoRain()) {
                        AutoRainTask.INSTANCE.handleResultNow(Unit.INSTANCE, Unit.INSTANCE);
                    } else if (!FishingMacroFeature.AbiphoneHeatGuard.INSTANCE.shouldHeatGuardNow()) {
                        double value;
                        Vec3 vec;
                        boolean matched4;
                        label318: {
                            VoxelShape collisionShape = MinecraftAccessor.getLevel().getBlockState(FishingMacroFeature.targetPos).getCollisionShape(MinecraftAccessor.getLevel(), FishingMacroFeature.targetPos);
                            value = collisionShape.isEmpty() ? (double) FishingMacroFeature.targetPos.getY() + 1.0 : (double) FishingMacroFeature.targetPos.getY() + collisionShape.bounds().maxY;
                            vec = new Vec3((double) FishingMacroFeature.targetPos.getX() + 0.5, value, (double) FishingMacroFeature.targetPos.getZ() + 0.5);
                            matched4 = self.isFishingMacro();
                            double value2 = player2.getX() - (double) FishingMacroFeature.targetPos.getX();
                            if ((0.0 <= value2) && (value2 <= 1.0)) {
                                value2 = player2.getZ() - (double) FishingMacroFeature.targetPos.getZ();
                                if ((0.0 <= value2) && (value2 <= 1.0)) {
                                    flag = true;
                                    break label318;
                                }
                            }
                            flag = false;
                        }
                        boolean matched5;
                        label312: {
                            matched5 = flag;
                            if (player2.isInLiquid() && player2.getY() > value - (double) 1) {
                                Iterable intRange = new IntRange(FishingMacroFeature.targetPos.getY() + 1, player2.getBlockY());
                                boolean matched6;
                                if (intRange instanceof Collection && ((Collection) intRange).isEmpty()) {
                                    matched6 = true;
                                } else {
                                    label372: {
                                        Iterator it = intRange.iterator();
                                        while (it.hasNext()) {
                                            int idx = ((IntIterator) it).nextInt();
                                            if (WorldUtils.getBlockStateOrCached(new BlockPos(FishingMacroFeature.targetPos.getX(), idx, FishingMacroFeature.targetPos.getZ())).getFluidState().isEmpty()) {
                                                matched6 = false;
                                                break label372;
                                            }
                                        }
                                        matched6 = true;
                                    }
                                }
                                if (matched6) {
                                    matched = true;
                                    break label312;
                                }
                            }
                            matched = false;
                        }
                        boolean matched7 = matched;
                        boolean matched8 = matched5 && (player2.onGround() && Math.abs(player2.getY() - value) < 1.0 || matched7) || matched4 && PredictedHotspotOverlay.INSTANCE.hasPredictedHotspot();
                        boolean matched9 = Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "South Reaches") && player2.position().distanceTo(vec) > 0.3;
                        if (!matched9 && self.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER) && SeaCreatureCombatManager.INSTANCE.shouldCreatureCombatSafe()) {
                            self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.ATTACKING, 250L);
                        } else if (!matched9 && player2.position().distanceTo(vec) < 2.0 && SeaCreatureCombatManager.INSTANCE.canPosition(vec, true)) {
                            FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
                        } else if (matched4 && PredictedHotspotOverlay.INSTANCE.hasPredictedHotspot()) {
                            RotationController.INSTANCE.stopTask();
                            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                            HotbarSlotStack.INSTANCE.resetState();
                            self.setText("Arrived at hotspot");
                            FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.STARTING, null, 2, null);
                        } else if (!matched8 || matched9 || matched4 && !PredictedHotspotOverlay.INSTANCE.hasPredictedHotspot()) {
                            if (player2.position().distanceTo(vec) < 3.0 && Math.abs(player2.getY() - value) < 0.6 && player2.getDeltaMovement().horizontalDistance() > 0.15 && player2.onGround()) {
                                FishingMacroFeature.counter = 10;
                            }
                            BlockPos pos;
                            Vec3 vec2;
                            label261: {
                                pos = FishingMacroFeature.targetPos;
                                if (FishingMacroFeature.activeTargetPos != null) {
                                    vec2 = WorldUtils.centerOf(FishingMacroFeature.activeTargetPos);
                                    if (vec2 != null) {
                                        break label261;
                                    }
                                }
                                vec2 = FishingMacroFeature.targetPosition;
                                if (FishingMacroFeature.targetPosition == null) {
                                    vec2 = FishingMacroFeature.activeTargetPosition;
                                }
                            }
                            Vec3 vec3 = vec2;
                            EtherwarpSettings etherwarpSettings = new EtherwarpSettings(false, 0.0, 0L, false, false, false, 47, null);
                            double value3 = self.shouldFishingMacroSafe() ? 0.35 : 0.5;
                            WalkSettings walkSettings = new WalkSettings(new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.0, 10.0, false, 95, null), !matched4, self.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER) ? PathfindingEngine.SneakPolicy.NEAR_END : PathfindingEngine.SneakPolicy.DYNAMIC);
                            final boolean captured1 = matched4;
                            Runnable task = () -> FishingMacroFeature.handleArrivedAt(captured1);
                            self.handleBlockPos(pos, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> FishingMacroFeature.handleTextNow((java.lang.String) str)), value3, vec3, walkSettings, etherwarpSettings));
                            double value4 = 5.0;
                            AABB bounds = new AABB(vec.x - value4 - (double) 1, vec.y - value4 - (double) 1, vec.z - value4 - (double) 1, vec.x + value4 + (double) 1, vec.y + value4 + (double) 1, vec.z + value4 + (double) 1);
                            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                            Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, FishingMacroFeature.ActivePlayerFilter.INSTANCE), new FishingMacroFeature.PlayerFilter(vec, value4));
                            Iterator it2 = sequence2.iterator();
                            matched2 = true;
                            while (it2.hasNext()) {
                                    Object obj = it2.next();
                                    Player player3 = (Player) obj;
                                    if (!MobHeadTextureUtil.matchesPlayerPrimary(player3)) {
                                        continue;
                                    }
                                    matched2 = false;
                                    break;
                                }
                            if (matched2 && player2.position().distanceTo(vec) < 7.0 && SeaCreatureCombatManager.canSeaCreatureCombatManagerAlt(SeaCreatureCombatManager.INSTANCE, vec, false, 2, null)) {
                                FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
                            }
                        } else {
                            self.setText("Arrived early at fishing spot");
                            RotationController.INSTANCE.stopTask();
                            HotbarSlotStack.INSTANCE.resetState();
                            FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.STARTING, null, 2, null);
                        }
                    }
                }
            }
        }
    }

    static void updateFishingMacroHelper(FishingMacroFeature self) {
        boolean flag = false;
        boolean matched = false;
        LivingEntity livingEntity = SeaCreatureCombatManager.INSTANCE.getLivingEntity();
        if (livingEntity == null || !livingEntity.isAlive() || SeaCreatureCombatManager.INSTANCE.isLivingEntity(livingEntity)) {
            SeaCreatureCombatManager.INSTANCE.updateCreatureCombatNow();
        } else if (!self.isFishingMacroCached()) {
            if (self.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER) && SeaCreatureCombatManager.INSTANCE.getItems().size() < self.getStridersurferFishingScThreshold().intValue()) {
                HitResult hitResult = RaycastUtil.raycastCombinedByRotationDefault(RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity.position().add(0.0, 1.0, 0.0), null, 2, null), 10.0, 0.0, null, false, false, null, 248, null);
                HitResult hitResult2 = RaycastUtil.raycastCombinedByRotationDefault(RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity.position(), null, 2, null), 10.0, 0.0, null, false, false, null, 248, null);
                HitResult hitResult3 = RaycastUtil.raycastCombinedByRotationDefault(RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity.getEyePosition(), null, 2, null), 10.0, 0.0, null, false, false, null, 248, null);
                boolean matched2 = hitResult.getType() == Type.BLOCK || hitResult.getType() == Type.ENTITY && !MobHeadTextureUtil.matchesEntityAlt(livingEntity, ((EntityHitResult) hitResult).getEntity());
                boolean matched3 = hitResult2.getType() == Type.BLOCK || hitResult2.getType() == Type.ENTITY && !MobHeadTextureUtil.matchesEntityAlt(livingEntity, ((EntityHitResult) hitResult2).getEntity());
                boolean matched4 = hitResult3.getType() == Type.BLOCK || hitResult3.getType() == Type.ENTITY && !MobHeadTextureUtil.matchesEntityAlt(livingEntity, ((EntityHitResult) hitResult3).getEntity());
                if (matched2 && matched3 && matched4) {
                    Iterable items = SeaCreatureCombatManager.INSTANCE.getItems();
                    Iterator it = items.iterator();
                    Object obj;
                    obj = null;
                    while (it.hasNext()) {
                        Object item;
                        label534: {
                            label533: {
                                item = it.next();
                                LivingEntity livingEntity2 = (LivingEntity) item;
                                if (!Objects.equals(livingEntity2, livingEntity) && SeaCreatureCombatManager.INSTANCE.canLivingEntitySafe(livingEntity2)) {
                                    HitResult hitResult4 = RaycastUtil.raycastCombinedByRotationDefault(RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity2.position().add(0.0, 1.0, 0.0), null, 2, null), 10.0, 0.0, null, false, false, null, 248, null);
                                    if (MobHeadTextureUtil.matchesEntityAlt(livingEntity2, hitResult4 instanceof EntityHitResult ? (hitResult4 instanceof EntityHitResult ? (EntityHitResult) hitResult4 : null).getEntity() : null)) {
                                        break label533;
                                    }
                                    hitResult4 = RaycastUtil.raycastCombinedByRotationDefault(RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity2.position(), null, 2, null), 10.0, 0.0, null, false, false, null, 248, null);
                                    if (MobHeadTextureUtil.matchesEntityAlt(livingEntity2, hitResult4 instanceof EntityHitResult ? (hitResult4 instanceof EntityHitResult ? (EntityHitResult) hitResult4 : null).getEntity() : null)) {
                                        break label533;
                                    }
                                    hitResult4 = RaycastUtil.raycastCombinedByRotationDefault(RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity2.getEyePosition(), null, 2, null), 10.0, 0.0, null, false, false, null, 248, null);
                                    if (MobHeadTextureUtil.matchesEntityAlt(livingEntity2, hitResult4 instanceof EntityHitResult ? (hitResult4 instanceof EntityHitResult ? (EntityHitResult) hitResult4 : null).getEntity() : null)) {
                                        break label533;
                                    }
                                }
                                flag = false;
                                break label534;
                            }
                            flag = true;
                        }
                        if (flag) {
                            obj = item;
                            break;
                        }
                    }
                    LivingEntity livingEntity3 = (LivingEntity) obj;
                    if (livingEntity3 != null) {
                        NebulaChatLogger.logText(self.getMacroName(), "Switching target");
                        SeaCreatureCombatManager.INSTANCE.recordLivingEntity(livingEntity3);
                        return;
                    }
                    SeaCreatureCombatManager.INSTANCE.setLivingEntityNow(livingEntity);
                }
            }
            if (!HotbarSwapManager.INSTANCE.isState()) {
                String str = SeaCreatureCombatManager.INSTANCE.formatText(livingEntity);
                if (BlackHoleTracker.INSTANCE.shouldDeployBlackHoleForMob(livingEntity, str)) {
                    String text = str;
                    if (str == null) {
                        text = StringsKt.trim(NebulaRuntime.parseTextSecondary(livingEntity.getName().getString())).toString();
                    }
                    double value = MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity);
                    float health = livingEntity.getHealth();
                    String text2 = text;
                    self.setText("Redeploying Black Hole for " + text2 + " at " + health + "/" + value + " HP");
                    FireVeilController.INSTANCE.stopTask();
                    FishingFlarePlacerTask.INSTANCE.handleDeployableKind(FishingFlarePlacerTask.DeployableKind.BLACK_HOLE, FishingMacroFeature.MacroState.ATTACKING);
                } else if (BlackHoleTracker.INSTANCE.isMobBelowCaptureThreshold(livingEntity, str)) {
                    if (FireVeilController.INSTANCE.isRunning()) {
                        String text3 = str;
                        if (str == null) {
                            text3 = StringsKt.trim(NebulaRuntime.parseTextSecondary(livingEntity.getName().getString())).toString();
                        }
                        float health2 = livingEntity.getHealth();
                        boolean hasActiveBlackHoleNear = BlackHoleTracker.INSTANCE.hasActiveBlackHoleNear(livingEntity.position(), 5.0);
                        double value2 = MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity);
                        float amount = health2;
                        String text4 = text3;
                        self.setText("Waiting for Black Hole to absorb " + text4 + " at " + amount + "/" + value2 + " HP, nearby=" + hasActiveBlackHoleNear);
                    }
                    FireVeilController.INSTANCE.stopTask();
                } else {
                    boolean matched5 = SeaCreatureCombatManager.INSTANCE.canLivingEntityDirect(livingEntity);
                    boolean isLivingEntitySafe = SeaCreatureCombatManager.INSTANCE.isLivingEntitySafe(livingEntity);
                    boolean matched6 = SeaCreatureCombatManager.INSTANCE.isLivingEntityFast(livingEntity) && !matched5;
                    boolean matched7 = matched5 || !matched6 && self.getForceFlayOnMobsHPAbove().doubleValue() > 0.0 && MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity) > self.getForceFlayOnMobsHPAbove().doubleValue() && (double) livingEntity.getHealth() >= self.getSwitchFromFlayBelowHP().doubleValue();
                    Blaze blaze = livingEntity instanceof Blaze ? (Blaze) livingEntity : null;
                    if (livingEntity instanceof Blaze) {
                        Blaze blaze2;
                        label492: {
                            blaze2 = blaze;
                            if (FishingMacroFeature.INSTANCE.getPullBlazesWithGrappleshot()) {
                                int weaponType = FishingMacroFeature.INSTANCE.getWeaponType();
                                if (((0 <= weaponType) && (weaponType < 2)) && !matched7 && !isLivingEntitySafe && !FishingMacroFeature.INSTANCE.isLivingEntity(blaze2, FishingMacroFeature.combatHelper)) {
                                    matched = true;
                                    break label492;
                                }
                            }
                            matched = false;
                        }
                        blaze = matched ? blaze2 : null;
                    } else {
                        blaze = null;
                    }
                    Blaze blaze3 = blaze;
                    if (!FishingMacroFeature.fishingGrappleshot.hasBlaze(blaze3)) {
                        if ((!matched6 || CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.AXE, true)) && (!matched7 || CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.FLAY, true)) && (!isLivingEntitySafe || CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.FISHING_NET, true))) {
                            if (!matched6 && !matched7 && !isLivingEntitySafe) {
                                if (self.getWeaponType() == 1 && SeaCreatureCombatManager.INSTANCE.canLivingEntityNow(livingEntity)) {
                                    FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.USING_WITHER_IMPACT, null, 2, null);
                                    FireVeilController.INSTANCE.stopTask();
                                    return;
                                }
                                if (self.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER) && !CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.AXE, true) || !self.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER) && !CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.WEAPON, true)) {
                                    MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                                    return;
                                }
                            }
                            CombatStrategy combatStrategy = isLivingEntitySafe ? FishingMacroFeature.activeCombatHelper : (self.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER) ? (matched5 ? FishingMacroFeature.strafeCombatStrategy : FishingMacroFeature.combatHelper) : (matched6 ? FishingMacroFeature.combatHelper : (matched7 ? FishingMacroFeature.strafeCombatStrategy : (FishingSpotFinder.INSTANCE.isSpotFinder() || self.getWeaponType() != 2 || !self.isFishingMode(FishingMacroFeature.FishingMode.WORM) && SeaCreatureCombatManager.INSTANCE.shouldCreatureCombatCached() ? (self.getWeaponType() == 3 ? FishingMacroFeature.activeComponent : (self.getWeaponType() == 4 ? FishingMacroFeature.strafeCombatStrategy : FishingMacroFeature.combatHelper)) : FishingMacroFeature.activeCombatHelper))));
                            boolean matched8 = (combatStrategy instanceof StrafeCombatStrategy || combatStrategy instanceof BowWeaponHandler) && MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity) >= 1000000.0;
                            boolean matched9 = FishingEntityHelper.INSTANCE.isAirborneNonFlying(livingEntity) && livingEntity.tickCount <= 40;
                            if (!matched9 || matched8 || self.isLivingEntity(livingEntity, combatStrategy) && Rotation.COMPANION.getRotationSecondary().computeDistance(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity.getEyePosition(), null, 2, null)) < 60.0F) {
                                boolean matched10 = (self.isFishingMode(FishingMacroFeature.FishingMode.NORMAL) || self.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)) && (self.getWaitForReeledInTargetToLand() && FishingEntityHelper.INSTANCE.isAirborneNonFlying(livingEntity) && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), FishingMacroFeature.currentLastTriggeredAt), DurationKt.toDuration(7, DurationUnit.SECONDS)) < 0 && MinecraftAccessor.getLevel().noCollision(livingEntity, livingEntity.getBoundingBox()) || KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), FishingMacroFeature.currentLastTriggeredAt), DurationKt.toDuration(self.getDontMoveAfterReelingInFor().doubleValue(), DurationUnit.SECONDS)) < 0);
                                if (!matched10 || !(combatStrategy instanceof MeleeCombatStrategy) || FireVeilController.INSTANCE.isRunning() || self.isLivingEntity(livingEntity, combatStrategy)) {
                                    boolean matched11 = self.isFishingMode(FishingMacroFeature.FishingMode.WORM) || self.shouldFishingMacroSafe() || matched10 || matched9 && matched8 || self.getAvoidMovementWhileTargetIsReachable() && self.isLivingEntity(livingEntity, combatStrategy);
                                    FireVeilController.INSTANCE.updateFB(CombatTargetExtensions.asCombatTarget(livingEntity), new FireVeilController.CombatSettings(combatStrategy, matched11, new RotationSettings(self.getCombatRotationDurationMultiplier().doubleValue(), true, false, null, null, null, null, 124, null), new PathfindingEngine.Settings(null, null, null, 0.0, null, null, 0.0, false, 0L, new WalkSettings(null, false, self.isFishingMode(FishingMacroFeature.FishingMode.WORM) && self.getSneakWhileFishing() ? PathfindingEngine.SneakPolicy.ALWAYS : PathfindingEngine.SneakPolicy.NEVER, false, false, false, null, null, false, 0.0, null, 2043, null), null, null, null, null, null, null, false, 130559, null), SeaCreatureSpotCache.INSTANCE.getItems(), ((Runnable) () -> FishingMacroFeature.handleLivingEntityNow(livingEntity)), ((Runnable) () -> FishingMacroFeature.handleLivingEntity(matched9, matched8, matched10, livingEntity)), ((Runnable) () -> FishingMacroFeature.handleLivingEntity(livingEntity))));
                                }
                            } else {
                                int id = livingEntity.getId();
                                int tickCount = livingEntity.tickCount;
                                int idx = (int) Rotation.COMPANION.getRotationSecondary().computeDistance(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity.getEyePosition(), null, 2, null));
                                int index = tickCount;
                                int index2 = id;
                                self.setText("Holding attack until target " + index2 + " lands, age " + index + " ticks, angle " + idx);
                                if (FireVeilController.INSTANCE.isRunning()) {
                                    FireVeilController.INSTANCE.stopTask();
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    static void onStart(FishingMacroFeature self, ClientTickEvent.Start start) {
        if (MacroLifecycleManager.INSTANCE.hasState() && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), self) && !self.isPaused() && !ActionLockRegistry.INSTANCE.isAnyLockActive()) {
            self.handleFishingMacro(KotlinReflectBridge.Duration_toLong_impl(FishingMacroFeature.cooldownTimer.getRemainingDuration(), DurationUnit.MILLISECONDS));
            self.handleFishingMacroNow(KotlinReflectBridge.Duration_toLong_impl(FishingMacroFeature.timeoutTimer.getRemainingDuration(), DurationUnit.MILLISECONDS));
            if (MinecraftAccessor.getInstance().options.keyUse.isDown()) {
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
            }
            String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
            if (textAlt != null) {
                Iterable iterable = FishingMacroFeature.ITEMS;
                boolean flag;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    flag = false;
                } else {
                    Iterator it = iterable.iterator();
                    flag = false;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        String str = (String) obj;
                        if (textAlt.startsWith(str)) {
                            flag = true;
                            break;
                        }
                    }
                }
                if (flag) {
                    SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                    return;
                }
            }
            if (!SouthReachesRecoveryTask.INSTANCE.isRunning() && !WaterSubmergeRecoveryTask.INSTANCE.isRunning() && !FishingPoolEscapeTask.INSTANCE.isRunning() && !PetSwapperTask.INSTANCE.isRunning()) {
                if (MinecraftAccessor.getInstance().gui.screen() == null || AutoRainTask.INSTANCE.isRunning() || AutoBaitTask.INSTANCE.isRunning() || AutoLotusEaterTask.INSTANCE.isRunning() || FishingFlarePlacerTask.INSTANCE.isRunning()) {
                    if (CooldownTimer.hasElapsedWithDefaults(FishingMacroFeature.cooldownTimer, false, 1, null)) {
                        if (LavaReplacedFailsafe.INSTANCE.isActive() && FishingMacroFeature.TRACKED_SET.contains(self.getMacroState())) {
                            self.setText("Fishing failsafe triggered, pausing...");
                        } else {
                            boolean matched = FishingMacroFeature.counter > 0 && MinecraftAccessor.getInstance().gui.screen() == null;
                            if (FishingMacroFeature.counter > 0) {
                                int idx = FishingMacroFeature.counter;
                                FishingMacroFeature.counter = idx + -1;
                            }
                            if (matched) {
                                InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyShift);
                            } else if (FishingMacroFeature.counter == 0) {
                                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyShift);
                            }
                            if (!AutoRainTask.INSTANCE.isRunning() && !AutoBaitTask.INSTANCE.isRunning() && !AutoLotusEaterTask.INSTANCE.isRunning() && !FishingFlarePlacerTask.INSTANCE.isRunning() && !FishingTrashDropTask.INSTANCE.isRunning() && !HeatManagementTask.INSTANCE.isRunning()) {
                                if (self.shouldReturnBack() && PrimalFearHandlerFeature.INSTANCE.shouldFearHandlerNow()) {
                                    if (MinecraftAccessor.getPlayer().fishing != null) {
                                        self.executeFishingMacroNativeSafe();
                                    }
                                    PrimalFearHandlerFeature.INSTANCE.updateFearHandlerDirect();
                                    FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.POSITION_CENTER, null, 2, null);
                                } else {
                                    switch(self.getMacroState()) {
                                        case FINDING_HOTSPOT:
                                            self.updateFishingMacroPass();
                                            break;
                                        case POSITION_CENTER:
                                            self.updateFishingMacroActive();
                                            break;
                                        case STARTING:
                                            self.updateFishingMacroQuick();
                                            break;
                                        case AWAITING:
                                            self.updateFishingMacroAgain();
                                            break;
                                        case WAITING_FOR_ENTITY:
                                            self.updateFishingMacroMain();
                                            break;
                                        case TAPPING_WITH_ROD:
                                            self.updateFishingMacro();
                                            break;
                                        case USING_WITHER_IMPACT:
                                            self.updateFishingMacroDetail();
                                            break;
                                        case USING_FLAY_WITH_AXE:
                                            self.updateFishingMacroCached();
                                            break;
                                        case ATTACKING:
                                            self.updateFishingMacroHelper();
                                            break;
                                        case DODGING_THUNDER:
                                            self.updateFishingMacroSecondary();
                                            break;
                                        case CHANGING_ARMOR:
                                            self.updateFishingMacroSafe();
                                        case RETURNING_TO_SOUTH_REACHES_SPOT:
                                            break;
                                        case FALL_DOWN:
                                            self.updateFishingMacroCustom();
                                            break;
                                        case COME_BACK:
                                            self.updateFishingMacroRelaxed();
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
        }
    }

    static void updateFishingMacroMain(FishingMacroFeature self) {
        LivingEntity livingEntity = SeaCreatureCombatManager.INSTANCE.getLivingEntity();
        if (livingEntity != null && livingEntity.isAlive() && !SeaCreatureCombatManager.INSTANCE.isLivingEntity(livingEntity)) {
            if (livingEntity.position().distanceTo(MinecraftAccessor.getPlayer().position()) < 5.0 && SeaCreatureCombatManager.INSTANCE.isLivingEntityFast(livingEntity)) {
                self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.ATTACKING, self.getAttackDelay().longValue());
            } else if (!self.getUseRodForAttacking() || SeaCreatureCombatManager.canSeaCreatureCombatManager(SeaCreatureCombatManager.INSTANCE, livingEntity, null, 2, null) || !(livingEntity.position().distanceTo(MinecraftAccessor.getPlayer().position()) < 7.0) || !self.isFishingMode(FishingMacroFeature.FishingMode.NORMAL) && !self.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE) && !self.isFishingMode(FishingMacroFeature.FishingMode.BARN)) {
                if (FishingFlarePlacerTask.INSTANCE.canFlarePlacer(livingEntity.getHealth())) {
                    FishingFlarePlacerTask.INSTANCE.handleDeployableKind(FishingFlarePlacerTask.DeployableKind.POWER_ORB, FishingMacroFeature.MacroState.ATTACKING);
                } else {
                    int idx;
                    label117: {
                        if (FishingSpotFinder.INSTANCE.isSpotFinder()) {
                            int weaponType = self.getWeaponType();
                            if ((1 <= weaponType) && (weaponType < 3)) {
                                idx = 0;
                                break label117;
                            }
                        }
                        idx = self.getWeaponType();
                    }
                    switch(idx) {
                        case 0:
                            if (livingEntity.position().distanceTo(MinecraftAccessor.getPlayer().position()) < 5.0 || SeaCreatureCombatManager.canSeaCreatureCombatManager(SeaCreatureCombatManager.INSTANCE, livingEntity, null, 2, null) || livingEntity.tickCount > 40 && (!FishingEntityHelper.INSTANCE.isAboveLava(livingEntity) || self.getIgnoreTargetsInLava())) {
                                self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.ATTACKING, self.getAttackDelay().longValue());
                            }
                            break;
                        case 1:
                            if (SeaCreatureCombatManager.INSTANCE.canLivingEntityNow(livingEntity)) {
                                FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.USING_WITHER_IMPACT, null, 2, null);
                            } else if (livingEntity.position().distanceTo(MinecraftAccessor.getPlayer().position()) < 5.0) {
                                self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.ATTACKING, self.getAttackDelay().longValue());
                            }
                            break;
                        default:
                            if (livingEntity.position().distanceTo(MinecraftAccessor.getPlayer().position()) < 18.0) {
                                self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.ATTACKING, self.getAttackDelay().longValue());
                            }
                    }
                    if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), FishingMacroFeature.lastTriggeredAt), DurationKt.toDuration(3500, DurationUnit.MILLISECONDS)) > 0) {
                        LivingEntity livingEntity2 = SeaCreatureCombatManager.INSTANCE.getLivingEntity();
                        if (livingEntity2 != null) {
                            LivingEntity livingEntity3 = livingEntity2;
                            SeaCreatureCombatManager.INSTANCE.setLivingEntityNow(livingEntity3);
                        }
                        NebulaChatLogger.processText(self.getMacroName(), "No entity found, continuing...");
                    }
                }
            } else {
                FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.TAPPING_WITH_ROD, null, 2, null);
            }
        } else {
            SeaCreatureCombatManager.INSTANCE.updateCreatureCombatNow();
        }
    }

    static void onReceive(FishingMacroFeature self, ChatEvent.Receive receive) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            String trimmed = StringsKt.removePrefix(StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString(), "DOUBLE HOOK! ");
            if (trimmed.startsWith("There is not enough space for another Sea Creature! Kill some to make space for new ones!")) {
                SeaCreatureCombatManager.INSTANCE.isCreatureCombatNow();
            } else if (trimmed.startsWith("You have angered a legendary creature... Lord Jawbus has arrived.")) {
                self.matchesText("Lord Jawbus", self.getWardrobeSlotLordJawbus().intValue());
            } else if (trimmed.startsWith("You hear a massive rumble as Thunder emerges.") || Objects.equals(trimmed, "A Thunder has spawned!")) {
                self.matchesText("Thunder", self.getWardrobeSlotThunder().intValue());
            } else if (trimmed.startsWith("A massive Titanoboa surfaces.")) {
                self.matchesText("Titanoboa", self.getWardrobeSlotTitanoboa().intValue());
            } else if (trimmed.startsWith("The water bubbles and froths. A massive form emerges")) {
                self.matchesText("Wiki Tiki", self.getWardrobeSlotWikiTiki().intValue());
            } else if (trimmed.startsWith("WOAH! A Reindrake was summoned from the depths!")) {
                self.matchesText("Reindrake", self.getWardrobeSlotReindrake().intValue());
            } else if (trimmed.startsWith("You've caused a disturbance in the loch. Could it be... Nessie?")) {
                self.matchesText("Nessie", self.getWardrobeSlotNessie().intValue());
            } else if (trimmed.startsWith("A Vanquisher is spawning nearby!")) {
                SeaCreatureCombatManager.INSTANCE.getCooldownTimer().reset();
            } else if (Objects.equals(trimmed, "Your Wormhole closed up...") && self.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE) && self.getHotspotChangerTarget() == 1) {
                TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, ((kotlin.jvm.functions.Function0) FishingMacroFeature::updateFishingMacroInternal));
            } else if (trimmed.startsWith("There are no Fishing Hotspots") && self.getMacroState() == FishingMacroFeature.MacroState.FINDING_HOTSPOT) {
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
            } else if (!trimmed.startsWith("This Fishing Rod does not work in lava") && !trimmed.startsWith("You do not have the requirement to use this item!")) {
                if (trimmed.startsWith("The Golden Fish is weak!") && self.getMacroState() == FishingMacroFeature.MacroState.AWAITING && player2.fishing != null) {
                    FishingMacroFeature.currentLastTriggeredAt = System.INSTANCE.now();
                    self.setText("Reeling the golden fish");
                    InputController.INSTANCE.rightClick();
                    FishingMacroFeature.timeoutTimer.reset();
                    RotationController.INSTANCE.stopTask();
                    self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.STARTING, 250L);
                } else if (trimmed.toLowerCase(Locale.ROOT).startsWith("not enough soulflow") && self.getMacroState() == FishingMacroFeature.MacroState.DODGING_THUNDER) {
                    String str = "Not enough soulflow to dodge Thunder with AOTV!";
                    NebulaChatLogger.processTextPrimary(self.getMacroName(), str);
                    DesktopNotificationService.INSTANCE.processText(self.getMacroName(), str);
                    FishingMacroFeature.primaryActive = true;
                }
            } else {
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
            }
        }
    }

    static void updateFishingMacroDetail(FishingMacroFeature self) {
        if (!SeaCreatureCombatManager.INSTANCE.shouldCreatureCombatNow()) {
            SeaCreatureCombatManager.INSTANCE.updateCreatureCombatNow();
        } else {
            LivingEntity livingEntity = SeaCreatureCombatManager.INSTANCE.getLivingEntity();
            if (livingEntity == null || !livingEntity.isAlive() || SeaCreatureCombatManager.INSTANCE.isLivingEntity(livingEntity)) {
                SeaCreatureCombatManager.INSTANCE.updateCreatureCombatNow();
            } else if (SeaCreatureCombatManager.INSTANCE.isLivingEntityFast(livingEntity)) {
                FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
            } else {
                boolean flag = SeaCreatureCombatManager.INSTANCE.canLivingEntityNow(livingEntity);
                if (flag || livingEntity.tickCount <= 40 && !livingEntity.onGround() && !livingEntity.isInLiquid() && !(WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), livingEntity.position()) > 5.5)) {
                    if (CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.WEAPON, true)) {
                        LocalPlayer player = MinecraftAccessor.getPlayer();
                        if (player != null) {
                            LocalPlayer player2 = player;
                            float pitch = Rotation.COMPANION.resolveRotation(player2).getPitch();
                            if (pitch > 86.0F && !SeaCreatureCombatManager.INSTANCE.canCreatureCombat(pitch)) {
                                if (flag && self.shouldFishingMacroMain()) {
                                    int id = livingEntity.getId();
                                    String str = NebulaRuntime.resolveTextEntry(livingEntity.position());
                                    String text = NebulaRuntime.resolveTextEntry(livingEntity.getDeltaMovement());
                                    String text2 = NebulaRuntime.resolveTextEntry(player2.position());
                                    String text3 = NebulaRuntime.formatText(livingEntity.position().distanceTo(player2.position()));
                                    String text4 = text2;
                                    String text5 = text;
                                    String text6 = str;
                                    int idx = id;
                                    self.setText("Wither Impact used: target=" + idx + "@" + text6 + ", velocity=" + text5 + ", player=" + text4 + ", distance=" + text3);
                                    SeaCreatureCombatManager.INSTANCE.setLivingEntity(livingEntity);
                                }
                            } else if (!RotationController.INSTANCE.isRunning()) {
                                boolean matched = SeaCreatureCombatManager.INSTANCE.canCreatureCombat(87.0F);
                                RotationController.invokeWithDefaults(RotationController.INSTANCE, new ViewAim(new Rotation(player2.getYRot(), matched ? 90.0F : 88.5F), matched ? 0.2F : 1.5F), new AimSettings(0.4, false), false, 4, null);
                            }
                        }
                    }
                } else {
                    FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
                }
            }
        }
    }

    static void updateFishingMacroSecondary(FishingMacroFeature self) {
        if (!SeaCreatureSpotCache.INSTANCE.isSpotCache()) {
            if (!SeaCreatureCombatManager.INSTANCE.shouldCreatureCombatNow()) {
                SeaCreatureCombatManager.INSTANCE.handleCreatureCombat(false, false);
            }
            FishingMacroFeature.handleFishingMacroFeature(self, SeaCreatureCombatManager.INSTANCE.shouldCreatureCombatNow() ? FishingMacroFeature.MacroState.ATTACKING : FishingMacroFeature.MacroState.POSITION_CENTER, null, 2, null);
        } else {
            BlockPos blockPos = SeaCreatureSpotCache.INSTANCE.getBlockPos();
            if (blockPos == null) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "Unable to find a safe spot outside the ring...");
            } else {
                self.setText("Going to the closest block outside: " + blockPos);
                if (CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.AOTVE, false) && WorldUtils.distanceFromCorner(MinecraftAccessor.getPlayer().blockPosition(), WorldUtils.centerOf(blockPos)) > 2.0 && self.getUseEtherwarpForDodgingThunder() && !FishingMacroFeature.primaryActive && !FishingSpotFinder.INSTANCE.isSpotFinder()) {
                    CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.AOTVE, true);
                    MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
                    FishingMacroFeature.counter = 10;
                    InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                    InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
                    InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyJump);
                    InputController.INSTANCE.releaseMovementKeys();
                    if (RotationController.INSTANCE.isRunning()) {
                        return;
                    }
                    Rotation rotation2 = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, blockPos, null, false, 0.0, 0.0F, 30, null);
                    Rotation rotation3 = rotation2;
                    if (rotation2 == null) {
                        rotation3 = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.centerOf(blockPos).add(0.0, 3.0, 0.0), null, 2, null);
                    }
                    Rotation rotation4 = rotation3;
                    RotationController.invokeWithDefaults(RotationController.INSTANCE, new ExactAim(rotation4), new AimSettings(0.4, false, false, null, null, ((Runnable) () -> FishingMacroFeature.handleRotation(rotation2, blockPos)), 26, null), false, 4, null);
                } else {
                    PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromBlockPos(blockPos), null, new PathfindingEngine.Settings(DurationKt.toDuration(500, DurationUnit.MILLISECONDS)), null, 10, null);
                }
            }
        }
    }

    static void onRender3DEvent(FishingMacroFeature self, Render3DEvent render3DEvent) {
        if (FishingMacroFeature.activeTargetPos != null) {
            BlockPos pos = FishingMacroFeature.activeTargetPos;
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos), new Color(0, 255, 255, 96), Color.CYAN, 0.0, false, false, 8, null);
        }
        if (FishingMacroFeature.targetPos != null) {
            BlockPos pos2 = FishingMacroFeature.targetPos;
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos2), new Color(255, 0, 255, 96), Color.MAGENTA, 0.0, false, false, 56, null);
        }
        if (FishingMacroFeature.targetPosition != null) {
            Vec3 vec = FishingMacroFeature.targetPosition;
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, WorldUtils.cubeAround(vec, 0.1), new Color(255, 0, 255, 96), Color.MAGENTA, 0.0, false, false, 56, null);
        }
        if (self.getBlockPos() != null && self.isFishingMode(FishingMacroFeature.FishingMode.BARN)) {
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(self.getBlockPos()), new Color(255, 175, 175, 96), Color.PINK, 0.0, false, false, 56, null);
        }
        Vec3 vec2 = FishingMacroFeature.activeTargetPosition;
        if (FishingMacroFeature.activeTargetPosition == null) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            vec2 = player != null ? player.position() : null;
            if (vec2 == null) {
                return;
            }
        }
        Vec3 vec3 = vec2;
        double value = 10.0;
        AABB bounds = new AABB(vec3.x - value - (double) 1, vec3.y - value - (double) 1, vec3.z - value - (double) 1, vec3.x + value + (double) 1, vec3.y + value + (double) 1, vec3.z + value + (double) 1);
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        for (ArmorStand armorStand : ((Iterable<ArmorStand>)(KotlinResultUtils.iterable(SequencesKt.filter(SequencesKt.filter(sequence, FishingMacroFeature.ArmorStandFilter.INSTANCE), new FishingMacroFeature.ConditionPredicate(vec3, value)))))) {
            if (FishingEntityHelper.INSTANCE.isGoldenFishStand(armorStand)) {
                WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, MobHeadTextureUtil.resolveBoundsForEntity(armorStand, render3DEvent.getTickDelta()).inflate(0.05), new Color(255, 255, 0, 96), Color.YELLOW, 0.0, false, false, 8, null);
            }
        }
    }

    static void updateFishingMacro(FishingMacroFeature self) {
        LivingEntity livingEntity = SeaCreatureCombatManager.INSTANCE.getLivingEntity();
        if (livingEntity != null && SeaCreatureCombatManager.INSTANCE.isLivingEntityFast(livingEntity)) {
            FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
        } else if (livingEntity != null && livingEntity.tickCount > 15) {
            FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
        } else if (livingEntity != null && livingEntity.isAlive() && !SeaCreatureCombatManager.INSTANCE.isLivingEntity(livingEntity) && FishingMacroFeature.activeTargetPosition != null && livingEntity.position().distanceTo(FishingMacroFeature.activeTargetPosition) < FishingMacroFeature.activeTargetPosition.distanceTo(MinecraftAccessor.getPlayer().position()) + 1.0 && (FishingEntityHelper.INSTANCE.isMovingFasterThan(livingEntity, 0.1) || livingEntity.position().distanceTo(MinecraftAccessor.getPlayer().position()) < 3.0)) {
            label57: {
                Rotation rotation2 = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity.getEyePosition(), null, 2, null);
                if (FishingMacroFeature.activeTargetPos != null) {
                    Vec3 vec = MinecraftAccessor.getPlayer().position();
                    Vec3 vec2 = FishingMacroFeature.activeTargetPosition;
                    if (FishingMacroFeature.activeTargetPosition == null) {
                        vec2 = WorldUtils.centerOf(FishingMacroFeature.activeTargetPos);
                    }
                    if (vec.distanceTo(vec2) < 5.0) {
                        break label57;
                    }
                }
                if (!(Rotation.COMPANION.getRotationSecondary().computeDistance(rotation2) < 60.0F)) {
                    RotationTarget entityAim = new EntityAim(livingEntity, 30.0);
                    Runnable task = FishingMacroFeature::updateFishingMacroAlt;
                    Runnable task2 = FishingMacroFeature::updateFishingMacroNext;
                    RotationController.invokeWithDefaults(RotationController.INSTANCE, entityAim, new AimSettings(0.4, false, task2, task), false, 4, null);
                    return;
                }
            }
            self.setText("Tapping target immediately");
            self.shouldFishingMacroMain();
        } else {
            SeaCreatureCombatManager.INSTANCE.updateCreatureCombatNow();
        }
    }

    static void updateFishingMacroRelaxed(FishingMacroFeature self) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            if (player2.position().distanceTo(WorldUtils.centerOf(FishingMacroFeature.targetPos)) < 0.75) {
                self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.STARTING, 250L);
            } else if (Math.abs((double) FishingMacroFeature.targetPos.getY() - player2.position().y) < 2.0 && player2.onGround()) {
                self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.POSITION_CENTER, 250L);
            } else {
                if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                    for (int i = 0; i < 6; i++) {
                        BlockPos pos = player2.blockPosition().below(i);
                        if (!MinecraftAccessor.getLevel().getBlockState(pos).isAir() && player2.position().y > (double) FishingMacroFeature.targetPos.getY() && Math.abs(player2.blockPosition().getX() - FishingMacroFeature.targetPos.getX()) < 3 && Math.abs(player2.blockPosition().getZ() - FishingMacroFeature.targetPos.getZ()) < 3) {
                            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyShift);
                            self.setText("Close to the fishing spot, moving up");
                            self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.POSITION_CENTER, 250L);
                            RotationController.INSTANCE.stopTask();
                            return;
                        }
                    }
                }
                if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                    InputController.INSTANCE.releaseAllInputs();
                    MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
                    RotationController.INSTANCE.stopTask();
                }
                BlockPos pos2 = FishingMacroFeature.targetPos;
                PathfindingEngine.FallbackAction FAIL = PathfindingEngine.FallbackAction.FAIL;
                Runnable task = FishingMacroFeature::updateFishingMacroDirect;
                self.handleBlockPos(pos2, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> FishingMacroFeature.handleText((java.lang.String) str)), FAIL));
            }
        }
    }

    static void updateFishingMacroCustom(FishingMacroFeature self) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            if (!CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.WEAPON, true)) {
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
            } else {
                LivingEntity livingEntity = SeaCreatureCombatManager.INSTANCE.getLivingEntity();
                boolean flag = player2.position().y > (double) FishingMacroFeature.targetPos.getY();
                Vec3 vec = !flag && livingEntity != null && livingEntity.onGround() ? livingEntity.getEyePosition() : WorldUtils.centerOf(self.getBlockPos()).add(0.0, 0.5, 0.0);
                Rotation rotation2 = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null);
                if (Math.abs(Rotation.COMPANION.resolveFactorAlt(player2.getYRot() - rotation2.getYaw())) < 10.0F) {
                    if (flag && Math.abs((double) self.getBlockPos().getY() - player2.position().y) > 2.0) {
                        InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUp);
                    } else {
                        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUp);
                    }
                } else {
                    RotationController.invokeWithDefaults(RotationController.INSTANCE, new ViewAim(rotation2), new AimSettings(0.8, false), false, 4, null);
                }
                if (Math.abs((double) self.getBlockPos().getY() - player2.position().y) < 1.5 && player2.onGround()) {
                    InputController.INSTANCE.releaseAllInputs();
                    FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
                }
            }
        }
    }

    static boolean isFishingMacro(FishingMacroFeature self) {
        if (self.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE) && self.getHotspotChangerPosition() == 1) {
            boolean flag;
            label35: {
                if (FishingMacroFeature.targetPos != null) {
                    BlockPos pos = FishingMacroFeature.targetPos.above();
                    if (pos != null) {
                        BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(pos);
                        if (blockStateOrCached != null) {
                            FluidState fluidState = blockStateOrCached.getFluidState();
                            if (fluidState != null) {
                                flag = !fluidState.isEmpty();
                                break label35;
                            }
                        }
                    }
                }
                flag = false;
            }
            if (flag) {
                return true;
            }
        }
        return false;
    }

    static AreaRequirement getOverlayHud(FishingMacroFeature self) {
        AreaRequirement areaRequirement;
        if (self.isFishingMode(FishingMacroFeature.FishingMode.TROPHY)) {
            AreaRequirement.Companion COMPANION2 = AreaRequirement.COMPANION;
            SkyBlockProfileTracker.Stage[] stages = new SkyBlockProfileTracker.Stage[] { SkyBlockProfileTracker.Stage.CRIMSON_ISLE, SkyBlockProfileTracker.Stage.LOTUS_ATOLL };
            areaRequirement = COMPANION2.anyOf(stages);
        } else if (self.isFishingMode(FishingMacroFeature.FishingMode.WORM)) {
            areaRequirement = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS);
        } else if (self.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER)) {
            areaRequirement = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.GALATEA);
        } else if (self.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE) && self.getHotspotChangerTarget() == 1) {
            AreaRequirement.Companion COMPANION3 = AreaRequirement.COMPANION;
            SkyBlockProfileTracker.Stage[] stages2 = new SkyBlockProfileTracker.Stage[] { SkyBlockProfileTracker.Stage.CRIMSON_ISLE, SkyBlockProfileTracker.Stage.LOTUS_ATOLL };
            areaRequirement = COMPANION3.anyOf(stages2);
        } else if (self.getUseBlackHole()) {
            AreaRequirement.Companion COMPANION4 = AreaRequirement.COMPANION;
            SkyBlockProfileTracker.Stage[] stages3 = new SkyBlockProfileTracker.Stage[] { SkyBlockProfileTracker.Stage.GALATEA, SkyBlockProfileTracker.Stage.CRIMSON_ISLE, SkyBlockProfileTracker.Stage.TORRHUS_CANYON };
            areaRequirement = COMPANION4.anyOf(stages3);
        } else {
            areaRequirement = null;
        }
        return areaRequirement;
    }

    static void handleClientboundLevelParticlesPacket(ClientboundLevelParticlesPacket clientboundLevelParticlesPacket) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            if (FishingMacroFeature.INSTANCE.getMacroState() == FishingMacroFeature.MacroState.AWAITING && player2.fishing != null && !SeaCreatureCombatManager.INSTANCE.shouldCreatureCombatNow()) {
                Vec3 vec = new Vec3(clientboundLevelParticlesPacket.getX(), clientboundLevelParticlesPacket.getY() - (double) 1, clientboundLevelParticlesPacket.getZ());
                if (!(WorldUtils.horizontalDistance(player2.position(), vec) >= 10.0)) {
                    BlockPos pos = BlockPos.containing(vec);
                    if (FishingMacroFeature.activeTargetPos == null || !(WorldUtils.horizontalBlockDistance(FishingMacroFeature.activeTargetPos, pos) < 3.0)) {
                        FishingMacroFeature.activeTargetPos = pos;
                        FishingMacroFeature.INSTANCE.setText("New pond detected from particles, recasting");
                        FishingMacroFeature.INSTANCE.executeFishingMacroNativeSafe();
                        FishingMacroFeature.timeoutTimer.reset();
                        FishingMacroFeature.INSTANCE.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.POSITION_CENTER, FishingMacroFeature.INSTANCE.getRecastDelay().longValue());
                    }
                }
            }
        }
    }

    static Unit updateFishingMacroInternal() {
        if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE) && !FishingMacroFeature.INSTANCE.isPaused()) {
            Vec3 vec;
            label23: {
                if (FishingMacroFeature.activeTargetPos != null) {
                    vec = WorldUtils.centerOf(FishingMacroFeature.activeTargetPos);
                    if (vec != null) {
                        break label23;
                    }
                }
                vec = FishingMacroFeature.targetPos != null ? WorldUtils.centerOf(FishingMacroFeature.targetPos) : FishingMacroFeature.activeTargetPosition;
            }
            PredictedHotspotOverlay.INSTANCE.setPosition(vec);
            FishingMacroFeature.canFishingMacroFeature(FishingMacroFeature.INSTANCE, null, false, 1, null);
            return Unit.INSTANCE;
        } else {
            return Unit.INSTANCE;
        }
    }

    static NamedSettingOption getTargetLocation(FishingMacroFeature self) {
        NamedSettingOption namedSettingOption;
        if (self.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER)) {
            namedSettingOption = self.getConfiguredReturnBackRoute();
            if (namedSettingOption == null) {
                namedSettingOption = new WarpRoute("Stridersurfer Return Back", "galatea", SkyBlockProfileTracker.Stage.GALATEA, CollectionsKt.emptyList());
            }
        } else if (self.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE)) {
            WarpRoute warpRoute = self.resolveWarpRoute();
            namedSettingOption = warpRoute != null ? warpRoute : self.getConfiguredReturnBackRoute();
        } else {
            namedSettingOption = self.getConfiguredReturnBackRoute();
            if (namedSettingOption == null) {
                namedSettingOption = self.resolveWarpRoute();
            }
        }
        return namedSettingOption;
    }

    static void matchesText(FishingMacroFeature self, String str, int idx) {
        if (ArraysKt.contains(self.getNotifyOnSpawn(), ArraysKt.indexOf(FishingMacroFeature.CURRENT_TEXT_ARRAY, str))) {
            DesktopNotificationService.INSTANCE.processText("Fishing", str + " has spawned!");
            if (self.getAltTabOnNotification()) {
                WindowFocusBridge.INSTANCE.bringWindowToFront();
            }
            JsonObjectBuilder jsonObjectBuilder = new JsonObjectBuilder();
            String text = "FISHING_MOB_SPAWN";
            JsonElementBuildersKt.put(jsonObjectBuilder, "entityName", str);
            NebulaTelemetryClient.INSTANCE.sendTelemetryPayload(text, jsonObjectBuilder.build());
        }
        if (self.getWardrobeSlotFishing().intValue() != 0 && idx != 0 && self.canFishingMacro(idx, ArraysKt.indexOf(FishingMacroFeature.ACTIVE_TEXT_ARRAY, str))) {
            FishingMacroFeature.currentActive = true;
            self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.CHANGING_ARMOR, 250L);
        } else if (FishingFlarePlacerTask.INSTANCE.shouldFlarePlacerNow()) {
            FishingFlarePlacerTask.INSTANCE.handleDeployableKind(FishingFlarePlacerTask.DeployableKind.POWER_ORB, FishingMacroFeature.MacroState.ATTACKING);
        }
    }

    static boolean isFishingMacroCached(FishingMacroFeature self) {
        if (!self.isFishingMode(FishingMacroFeature.FishingMode.WORM) || self.getWardrobeSlotFishing().intValue() == 0 || self.getSetupSlotWormAttack().intValue() == 0) {
            return false;
        } else if (WardrobeSwapperTask.INSTANCE.isRunning() || LoadoutSwapperTask.INSTANCE.isRunning()) {
            return true;
        } else if (FishingMacroFeature.currentActive) {
            return false;
        } else {
            self.setText("Swapping to Worm Attack setup");
            if (!self.canFishingMacro(self.getSetupSlotWormAttack().intValue(), ArraysKt.indexOf(FishingMacroFeature.ACTIVE_TEXT_ARRAY, "Worm Attack"))) {
                return false;
            } else {
                FishingMacroFeature.currentActive = true;
                self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.CHANGING_ARMOR, 250L);
                return true;
            }
        }
    }

    static void updateFishingMacroCached(FishingMacroFeature self) {
        if (!SeaCreatureCombatManager.INSTANCE.shouldCreatureCombatNow()) {
            SeaCreatureCombatManager.INSTANCE.updateCreatureCombatNow();
        } else {
            LivingEntity livingEntity = SeaCreatureCombatManager.INSTANCE.getLivingEntity();
            if (livingEntity == null) {
                SeaCreatureCombatManager.INSTANCE.updateCreatureCombatNow();
            } else if (!SeaCreatureCombatManager.INSTANCE.canLivingEntityDirect(livingEntity)) {
                CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.AXE, true);
                FishingMacroFeature.handleFishingMacroFeature(self, FishingMacroFeature.MacroState.ATTACKING, null, 2, null);
            } else {
                CombatWeaponHelper.INSTANCE.canHandleEntry(FishingMacroFeature.FishingGearSlot.AXE, true);
                self.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.ATTACKING, 550L);
                TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(3, ((kotlin.jvm.functions.Function0) FishingMacroFeature::updateFishingMacroStep));
            }
        }
    }

    static boolean canFishingMacro(FishingMacroFeature self, int idx, int index) {
        if (!WardrobeSwapperTask.INSTANCE.isRunning() && !LoadoutSwapperTask.INSTANCE.isRunning()) {
            if (!ArraysKt.contains(self.getLoadoutSwaps(), index) && idx > 18) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "Wardrobe slot must be between 1 and 18.");
                return false;
            } else {
                if (ArraysKt.contains(self.getLoadoutSwaps(), index)) {
                    LoadoutSwapperTask.INSTANCE.applyCount(idx, new LoadoutSwapperTask.LoadoutSettings(null, null, 3, null));
                } else {
                    WardrobeSwapperTask.INSTANCE.applyCountPrimary(idx, new WardrobeSwapperTask.WardrobeSettings(null, null, 3, null));
                }
                return true;
            }
        } else {
            return true;
        }
    }

    static void onSend(FishingMacroFeature self, PacketEvent.Send send) {
        if (send.getPacket() instanceof ServerboundUseItemOnPacket) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                ItemStack mainHandItem = player.getMainHandItem();
                if (mainHandItem != null) {
                    ItemStack stack = mainHandItem;
                    if (SkyBlockItemUtils.resolveText(stack).endsWith("BAT_WAND")) {
                        self.setText("Placed Spirit Sceptre during combat, delaying next action by 500 ms.");
                        self.setFishingMacroAlt(500L);
                    }
                    return;
                }
            }
        }
    }

    static CharSequence formatCharSequence(String str) {
        String text;
        if (str.length() > 0) {
            StringBuilder sb = new StringBuilder();
            char ch = str.charAt(0);
            StringBuilder stringBuilder = sb;
            byte sizeDp = 0;
            StringBuilder stringBuilder2 = stringBuilder.append(Character.isLowerCase(ch) ? CharsKt.titlecase(ch, Locale.getDefault()) : String.valueOf(ch));
            sizeDp = 1;
            text = stringBuilder2.append(str.substring(sizeDp)).toString();
        } else {
            text = str;
        }
        return text;
    }
}
