package zip.nebula.client.feature.mining;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.math.MathKt;
import kotlin.random.Random;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.CustomPlanSetting;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.autonucleus.crystal.CrystalHollowsRegion;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.EntityCombatTarget;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.dungeonutils.qol.DungeonSwapQueue;
import zip.nebula.client.feature.misc.general.JerryHandlerFeature;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.engine.SimpleRoute;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.PowderModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.core.PowderMacroHudCard;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.KeyMovementController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.human.RotationSampler;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.core.AreaBounds;
import zip.nebula.client.feature.mining.core.LockPickSettings;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.powder.PowderBlockClassifier;
import zip.nebula.client.feature.mining.powder.PowderChestGeometry;
import zip.nebula.client.feature.mining.powder.PowderLockPicker;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.feature.mining.powder.PowderTunnelScanner;

/** Extracted helper routines for {@link PowderMacroFeature}. */
final class PowderMacroHelpers {
    private PowderMacroHelpers() {}

    static void resetTunnelMiningState(PowderMacroFeature self, boolean flag) {
        self.releaseAttackAndClearLock();
        if (PowderMacroLogger.INSTANCE.isENABLED()) {
            String str = "Powder Macro";
            String text;
            if (PowderMacroFeature.pendingTurnAngle == null) {
                text = "the sweep along " + PowderMacroLogger.INSTANCE.resolveTextAlt(PowderMacroFeature.tunnelHeadingYaw);
            } else {
                label52: {
                    if (PowderMacroFeature.activeEscapeSpot != null) {
                        BlockPos feet = PowderMacroFeature.activeEscapeSpot.getFeet();
                        if (feet != null) {
                            text = PowderMacroLogger.INSTANCE.resolveVarGetY(feet);
                            if (text != null) {
                                break label52;
                            }
                        }
                    }
                    text = "stone";
                }
                text = "the escape to " + text;
            }
            NebulaChatLogger.logText(str, "Resuming " + text + " at " + PowderMacroLogger.INSTANCE.resolveText(MinecraftAccessor.getPlayer().position()));
        }
        if (PowderMacroFeature.pendingTurnAngle != null) {
            self.setMacroState(PowderMacroFeature.PowderMacroState.ESCAPING);
            if (PowderMacroFeature.lastAbilityTriggerMs != null) {
                long val = PowderMacroFeature.lastAbilityTriggerMs.longValue();
                PowderMacroFeature.HOTM_UPGRADE_COOLDOWN.shiftMarkForward(DurationKt.toDuration(System.currentTimeMillis() - val, DurationUnit.MILLISECONDS));
            }
            PowderMacroFeature.lastAbilityTriggerMs = null;
        } else if (PowderMacroFeature.hasActiveLockParticle) {
            self.setMacroState(PowderMacroFeature.PowderMacroState.MINING);
            PowderMacroFeature.ACTION_STEP_COOLDOWN.rewindByDuration(PowderMacroFeature.POST_ACTION_HOLD_DURATION);
            PowderMacroFeature.STUCK_CHECK_COOLDOWN.reset();
            if (PowderMacroFeature.isCrouchingForTunnel) {
                PowderMacroFeature.lastMotionVector = MinecraftAccessor.getPlayer().position();
            }
        } else {
            self.setMacroState(PowderMacroFeature.PowderMacroState.MINING);
            PowderMacroFeature.startTunnelHeadingWithDefaults(self, PowderMacroFeature.tunnelHeadingYaw, 0, true, flag, 2, null);
        }
        if (PowderMacroFeature.lastChestLockTimeMs == null) {
            self.selectMiningToolSlot();
        }
    }

    static void updateRotationSamplerRegistration(PowderMacroFeature self) {
        boolean flag = self.getCurrentState() == PowderMacroFeature.PowderMacroState.OPENING;
        boolean matched = (self.getCurrentState() == PowderMacroFeature.PowderMacroState.MINING || flag && PowderMacroFeature.hasActiveLockParticle) && MinecraftAccessor.getInstance().gui.screen() == null;
        boolean matched2 = RotationController.INSTANCE.getClientInterface() == PowderMacroFeature.ROTATION_SAMPLER;
        if (!matched) {
            if (matched2) {
                RotationController.INSTANCE.resetState(PowderMacroFeature.ROTATION_SAMPLER);
            }
            PowderMacroFeature.isRotationSamplerActive = false;
        } else {
            if (matched2 && (PowderMacroFeature.isBreakingObstruction || RotationController.INSTANCE.isStateSecondary())) {
                RotationController.INSTANCE.resetState(PowderMacroFeature.ROTATION_SAMPLER);
                matched2 = false;
            }
            PowderMacroFeature.isBreakingObstruction = false;
            if (!matched2) {
                if (PowderMacroFeature.isRotationSamplerActive && flag) {
                    PowderMacroFeature.hasActiveLockParticle = false;
                    PowderMacroFeature.activeLockParticlePos = null;
                    PowderMacroFeature.isRotationSamplerActive = false;
                } else {
                    if (PowderMacroFeature.isRotationSamplerActive) {
                        PowderMacroFeature.isMiningTunnelActive = true;
                    }
                    PowderMacroFeature.isRotationSamplerActive = false;
                    if (!RotationController.INSTANCE.hasState() && !RotationController.INSTANCE.isStateSecondary()) {
                        if (PowderMacroFeature.isMiningTunnelActive) {
                            long remainingDuration = PowderMacroFeature.ACTION_STEP_COOLDOWN.getRemainingDuration();
                            PowderMacroFeature.startTunnelHeadingWithDefaults(self, PowderMacroFeature.tunnelHeadingYaw, 0, true, false, 10, null);
                            if (KotlinStdlib.durationCompare(remainingDuration, PowderMacroFeature.POST_ACTION_HOLD_DURATION) > 0) {
                                PowderMacroFeature.ACTION_STEP_COOLDOWN.rewindByDuration(remainingDuration);
                            }
                        }
                        PowderMacroFeature.lastNoiseUpdateMs = 0L;
                        PowderMacroFeature.lastSampledRotation = null;
                        RotationController.INSTANCE.processTargetAlt(Rotation.COMPANION.getRotationSecondary(), new RotationSettings(PowderMacroFeature.ROTATION_SAMPLER));
                        PowderMacroFeature.isRotationSamplerActive = RotationController.INSTANCE.getClientInterface() == PowderMacroFeature.ROTATION_SAMPLER;
                    }
                }
            }
        }
    }

    static void checkStalledMiningProgress(PowderMacroFeature self) {
        long nowMs = System.currentTimeMillis();
        if (PowderMacroFeature.lastChestLockTimeMs != null) {
            long val = PowderMacroFeature.lastChestLockTimeMs.longValue();
            if (nowMs >= val) {
                PowderMacroFeature.lastChestLockTimeMs = null;
                if (PowderMacroFeature.INSTANCE.getCurrentState() != PowderMacroFeature.PowderMacroState.OPENING) {
                    PowderMacroFeature.INSTANCE.selectMiningToolSlot();
                }
            }
        }
        if (!PowderMacroFeature.CHEST_DISCOVERY_TIMES.isEmpty()) {
            Map map = PowderMacroFeature.CHEST_DISCOVERY_TIMES;
            LinkedHashMap map2 = new LinkedHashMap();
            for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                long val2 = ((Number) entry.getValue()).longValue();
                if (nowMs >= val2) {
                    map2.put(entry.getKey(), entry.getValue());
                }
            }
            for (BlockPos pos : ((Iterable<BlockPos>)(map2.keySet()))) {
                PowderMacroFeature.CHEST_DISCOVERY_TIMES.remove(pos);
                if (!(WorldUtils.getBlockStateOrCached(pos).getBlock() instanceof ChestBlock)) {
                    PowderMacroFeature.CHEST_RETRY_COUNTS.remove(pos);
                } else {
                    Integer intVal = (Integer) PowderMacroFeature.CHEST_RETRY_COUNTS.get(pos);
                    int idx = intVal != null ? intVal : 0;
                    if (idx >= 3) {
                        NebulaChatLogger.logText(self.getMacroName(), "Chest at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + " still there after " + idx + " clicks, giving it up");
                        PowderMacroFeature.CHEST_RETRY_COUNTS.remove(pos);
                    } else {
                        NebulaChatLogger.logText(self.getMacroName(), "Chest at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + " still there after click " + idx + ", clicking it again");
                        PowderMacroFeature.DISCOVERED_CHESTS_CACHE.put(pos, true);
                        if (self.isMiningOrDigging()) {
                            self.setMacroState(PowderMacroFeature.PowderMacroState.OPENING);
                        }
                    }
                }
            }
        }
    }

    static void initializeTunnelDirection(PowderMacroFeature self, Double doubleVal) {
        if (PowderMacroLogger.INSTANCE.isENABLED()) {
            String str;
            String text;
            String text2;
            label22: {
                str = "Powder Macro";
                text = PowderMacroLogger.INSTANCE.resolveText(MinecraftAccessor.getPlayer().position());
                if (doubleVal != null) {
                    double value = doubleVal.doubleValue();
                    String text3 = text;
                    text2 = "mining along " + PowderMacroLogger.INSTANCE.resolveTextAlt(value);
                    text = text3;
                    if (text2 != null) {
                        break label22;
                    }
                }
                text2 = "nowhere to mine, stopping";
            }
            long val = PowderMacroFeature.DISCOVERED_CHESTS_CACHE.estimatedSize();
            String text4 = text2;
            String text5 = text;
            NebulaChatLogger.logText(str, "Return finished at " + text5 + ": " + text4 + ", " + val + " chests waiting");
        }
        PowderMacroFeature.pendingTurnAngle = null;
        PowderMacroFeature.activeEscapeSpot = null;
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        self.stopAllMovementAndMining();
        if (doubleVal == null) {
            self.setMacroState(PowderMacroFeature.PowderMacroState.NONE);
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
        } else {
            PowderMacroFeature.tunnelHeadingYaw = doubleVal;
            PowderMacroFeature.lookAheadHeadingYaw = doubleVal;
            PowderMacroFeature.resumeMiningWithDefaults(self, false, 1, null);
        }
    }

    static void onChanged(PowderMacroFeature self, BlockUpdateEvent.Changed changed) {
        self.onTrackedBlockChanged(changed);
        if (changed.getOldState().getBlock() instanceof ChestBlock && !(changed.getNewState().getBlock() instanceof ChestBlock)) {
            PowderMacroFeature.DISCOVERED_CHESTS_CACHE.invalidate(changed.getPos());
            PowderMacroFeature.COMPLETED_CHESTS_CACHE.invalidate(changed.getPos());
            PowderMacroFeature.ABANDONED_CHEST_TIMES.remove(changed.getPos());
            PowderMacroFeature.CHEST_DISCOVERY_TIMES.remove(changed.getPos());
            PowderMacroFeature.CHEST_RETRY_COUNTS.remove(changed.getPos());
        }
        if (!PowderBlockClassifier.isOpenOrWater(changed.getOldState()) && PowderBlockClassifier.isOpenOrWater(changed.getNewState())) {
            double value = WorldUtils.distanceFromCorner(changed.getPos(), MinecraftAccessor.getPlayer().position());
            if (value <= 7.0) {
                int idx = PowderMacroFeature.stalledTicksCount++;
                PowderMacroFeature.lastDebugSummary = PowderMacroLogger.INSTANCE.resolveTextSecondary(changed.getOldState()) + "@" + PowderMacroLogger.INSTANCE.resolveVarGetY(changed.getPos());
                PowderMacroFeature.STUCK_CHECK_COOLDOWN.reset();
                if (KotlinStdlib.durationCompare(PowderMacroFeature.ACTION_STEP_COOLDOWN.getRemainingDuration(), PowderMacroFeature.ACTION_BASE_DELAY) < 0) {
                    PowderMacroFeature.ACTION_STEP_COOLDOWN.reset();
                }
                PowderMacroFeature.CHEST_APPROACH_COOLDOWN.reset();
            }
            if (value <= 10.0) {
                PowderMacroFeature.RECENT_CHEST_LOCKS_CACHE.put(changed.getPos().immutable(), true);
            }
        }
        if (changed.getNewState().getBlock() instanceof ChestBlock) {
            if (PowderMacroFeature.RECENT_CHEST_LOCKS_CACHE.getIfPresent(changed.getPos()) == null) {
                NebulaChatLogger.logText(self.getMacroName(), "Ignoring chest at " + changed.getPos() + ", not in a recently broken block (structure chest)");
            } else if (!self.isPointWithinTargetBiome(WorldUtils.centerOf(changed.getPos()), 0.0)) {
                NebulaChatLogger.logText(self.getMacroName(), "Ignoring treasure chest at " + changed.getPos() + ", outside of " + PowderMacroFeature.currentBiomeArea);
            } else {
                self.registerDiscoveredChest(changed.getPos().immutable(), "appeared");
            }
        }
    }

    static void scanClearDirections(PowderMacroFeature self) {
        Iterable iterable = RangesKt.step(new IntRange(-45, 45), 15);
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        Iterator it = iterable.iterator();
        while (it.hasNext()) {
            int idx = ((IntIterator) it).nextInt();
            list.add(PowderMacroFeature.tunnelHeadingYaw + 180.0 + (double) idx + Random.Default.nextDouble(-7.0, 7.0));
        }
        iterable = (List) list;
        Iterator it2 = iterable.iterator();
        if (!it2.hasNext()) {
            throw new NoSuchElementException();
        } else {
            Object obj = it2.next();
            Object item;
            if (!it2.hasNext()) {
                item = obj;
            } else {
                double value = ((Number) obj).doubleValue();
                double value2 = (double) PowderMacroFeature.INSTANCE.evaluateDirectionClearance(value) + Random.Default.nextDouble();
                do {
                    Object item2 = it2.next();
                    double value3 = ((Number) item2).doubleValue();
                    double value4 = (double) PowderMacroFeature.INSTANCE.evaluateDirectionClearance(value3) + Random.Default.nextDouble();
                    if (Double.compare(value2, value4) > 0) {
                        obj = item2;
                        value2 = value4;
                    }
                } while (it2.hasNext());
                item = obj;
            }
            double value5 = ((Number) item).doubleValue();
            PowderMacroFeature.startTunnelHeadingWithDefaults(self, value5, 8, false, false, 12, null);
        }
    }

    static void clearChestObstruction(PowderMacroFeature self, BlockPos pos, Vec3 vec) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        int idx = self.getJasperSlot().intValue() - 1;
        if (self.getJasperSwap() && player.getInventory().getSelectedSlot() != idx && !DungeonSwapQueue.INSTANCE.shouldPendingQueue(idx)) {
            if (PowderMacroLogger.INSTANCE.isENABLED()) {
                String str = "Powder Macro";
                NebulaChatLogger.logText(str, "Chest at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + " in reach, waiting for a tick to swap to the jasper drill in");
            }
        } else {
            Direction approximateNearest = Direction.getApproximateNearest(vec.x - (double) pos.getX() - 0.5, vec.y - (double) pos.getY() - 0.5, vec.z - (double) pos.getZ() - 0.5);
            if (PowderMacroLogger.INSTANCE.isENABLED()) {
                String text = "Powder Macro";
                String text2 = PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
                String text3 = PowderMacroLogger.INSTANCE.resolveText(vec);
                String text4 = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, player.getEyePosition().distanceTo(vec), 0, 1, null);
                String text5 = text3;
                String text6 = text2;
                NebulaChatLogger.logText(text, "Right-clicking the chest at " + text6 + " at " + text5 + " without looking (eye " + text4 + " blocks away)");
            }
            MinecraftAccessor.getInstance().gameMode.useItemOn(player, InteractionHand.MAIN_HAND, new BlockHitResult(vec, approximateNearest, pos, false));
            player.swing(InteractionHand.MAIN_HAND);
            PowderMacroFeature.pendingLockpickChestPos = pos;
            if (!self.getMaxedGreatExplorer()) {
                self.beginOpeningChest(pos);
            } else {
                PowderMacroFeature.CHEST_CLICK_COOLDOWN.reset();
                if (self.getJasperSwap()) {
                    DungeonSwapQueue.invokeWithDefaults(DungeonSwapQueue.INSTANCE, self.getDrillSlot().intValue() - 1, null, 2, null);
                }
                self.incrementChestRetry(pos, false);
            }
        }
    }

    static boolean isPendingTurnReady(PowderMacroFeature self) {
        if (PowderMacroFeature.pendingTurnAngle != null) {
            double value = PowderMacroFeature.pendingTurnAngle;
            if (CooldownTimer.hasElapsedWithDefaults(PowderMacroFeature.HOTM_UPGRADE_COOLDOWN, false, 1, null)) {
                if (PowderMacroFeature.isPointInBiomeWithDefaults(self, MinecraftAccessor.getPlayer().position(), 0.0, 2, null)) {
                    NebulaChatLogger.processTextPrimary(self.getMacroName(), "Couldn't get to stone in time, mining on from here");
                    self.applyPendingTurnAngle();
                } else {
                    NebulaChatLogger.processTextSecondary(self.getMacroName(), "Couldn't get back into the mining area in time");
                    self.initializeTunnelDirection(null);
                }
                return true;
            } else if (self.isEscapeSpotAvailable(MinecraftAccessor.getPlayer().blockPosition())) {
                return false;
            } else {
                PowderTunnelScanner.TunnelCandidate tunnelCandidate = PowderMacroFeature.findBestTurnWithDefaults(self, null, value, 1, null);
                if (tunnelCandidate == null) {
                    return false;
                } else {
                    PowderTunnelScanner.TunnelCandidate tunnelCandidate2 = tunnelCandidate;
                    String macroName2 = self.getMacroName();
                    double yaw = tunnelCandidate2.getYaw();
                    int depth = tunnelCandidate2.getDepth();
                    NebulaChatLogger.logText(macroName2, "Out of the tunnel, " + depth + " blocks of stone at " + yaw);
                    self.initializeTunnelDirection(tunnelCandidate2.getYaw());
                    return true;
                }
            }
        } else {
            return false;
        }
    }

    static void pruneChestCaches(PowderMacroFeature self) {
        if (!self.getOpenChests()) {
            PowderMacroFeature.ABANDONED_CHEST_TIMES.clear();
            PowderMacroFeature.DISCOVERED_CHESTS_CACHE.invalidateAll();
        } else {
            long nowMs = System.currentTimeMillis();
            Set set;
            if (PowderMacroFeature.ABANDONED_CHEST_TIMES.isEmpty()) {
                set = SetsKt.emptySet();
            } else {
                Map map = PowderMacroFeature.ABANDONED_CHEST_TIMES;
                LinkedHashMap map2 = new LinkedHashMap();
                for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                    long val = ((Number) entry.getValue()).longValue();
                    if (nowMs >= val) {
                        map2.put(entry.getKey(), entry.getValue());
                    }
                }
                set = map2.keySet();
            }
            for (BlockPos pos : ((Iterable<BlockPos>)(set))) {
                PowderMacroFeature.ABANDONED_CHEST_TIMES.remove(pos);
                if (WorldUtils.getBlockStateOrCached(pos).getBlock() instanceof ChestBlock) {
                    NebulaChatLogger.logText(self.getMacroName(), "Found a treasure chest!");
                    PowderMacroFeature.DISCOVERED_CHESTS_CACHE.put(pos, true);
                }
            }
            if (self.isMiningOrDigging() && !PowderMacroFeature.DISCOVERED_CHESTS_CACHE.asMap().isEmpty()) {
                self.setMacroState(PowderMacroFeature.PowderMacroState.OPENING);
            }
        }
    }

    static LivingEntity findNearbyThreatMob(PowderMacroFeature self, Player player) {
        Vec3 vec = player.position();
        double value = 6.0;
        AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(SequencesKt.filter(sequence, PowderMacroFeature.BlockEntityPredicate.INSTANCE), new PowderMacroFeature.NearbyMobRadiusPredicate(vec, value)), ((kotlin.jvm.functions.Function1) livingEntity -> PowderMacroFeature.isHostileCrystalMob(player, (LivingEntity) livingEntity)));
        Iterator it = sequence2.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item = it.next();
            if (!it.hasNext()) {
                obj = item;
            } else {
                LivingEntity livingEntity2 = (LivingEntity) item;
                float distance = livingEntity2.distanceTo(player);
                do {
                    Object item2 = it.next();
                    LivingEntity livingEntity3 = (LivingEntity) item2;
                    float distance2 = livingEntity3.distanceTo(player);
                    if (Float.compare(distance, distance2) > 0) {
                        item = item2;
                        distance = distance2;
                    }
                } while (it.hasNext());
                obj = item;
            }
        }
        return (LivingEntity) obj;
    }

    static void navigateToEscapeSpot(PowderMacroFeature self, PowderTunnelScanner.MiningSpot miningSpot, Double doubleVal, boolean flag) {
        Vec3 vec = MinecraftAccessor.getPlayer().position();
        CrystalHollowsRegion crystalHollowsRegion = CrystalHollowsRegion.Companion.computeCrystalHollowsRegion(vec);
        if (crystalHollowsRegion == null) {
            self.initializeTunnelDirection(null);
        } else {
            CrystalHollowsRegion crystalHollowsRegion2 = crystalHollowsRegion;
            PowderMacroFeature.currentBiomeArea = crystalHollowsRegion2;
            PowderMacroFeature.pendingTurnAngle = PowderTunnelScanner.INSTANCE.directionToYaw(crystalHollowsRegion2.getAreaBounds().getCenterX() - vec.x, crystalHollowsRegion2.getAreaBounds().getCenterZ() - vec.z);
            PowderMacroFeature.pendingTurnFallbackAngle = doubleVal;
            PowderMacroFeature.needsInitialHeading = flag;
            PowderMacroFeature.escapeAttemptCount = 0;
            PowderMacroFeature.lastAbilityTriggerMs = null;
            PowderMacroFeature.HOTM_UPGRADE_COOLDOWN.reset();
            RotationController.INSTANCE.stopTask();
            self.setMacroState(PowderMacroFeature.PowderMacroState.ESCAPING);
            self.selectMiningToolSlot();
            PowderMacroFeature.activeEscapeSpot = miningSpot;
            if (miningSpot != null) {
                String macroName2 = self.getMacroName();
                String str = PowderMacroLogger.INSTANCE.resolveVarGetY(miningSpot.getFeet());
                String text = miningSpot.isDig() ? "dig down from there to" : "mine from there,";
                PowderTunnelScanner.TunnelCandidate tunnel = miningSpot.getTunnel();
                String text2 = text;
                String text3 = str;
                NebulaChatLogger.logText(macroName2, "Walking to " + text3 + " to " + text2 + " " + tunnel);
            } else {
                self.applyPendingTurnAngle();
            }
        }
    }

    static void checkLockpickTimeout(PowderMacroFeature self) {
        if (CooldownTimer.hasElapsedWithDefaults(PowderMacroFeature.LOCKPICK_TIMEOUT_COOLDOWN, false, 1, null)) {
            self.abandonTreasureChest("lock picking timed out", PowderLockPicker.INSTANCE.getTargetChestPos());
        } else {
            BlockPos blockingPos = PowderLockPicker.INSTANCE.getBlockingPos();
            if (blockingPos == null) {
                boolean flag;
                label48: {
                    if (PowderMacroFeature.activeRotationHandle != null) {
                        AimSettings clientClass = PowderMacroFeature.activeRotationHandle.getClientClass();
                        if (clientClass != null) {
                            flag = clientClass.isHold();
                            break label48;
                        }
                    }
                    flag = false;
                }
                if (flag) {
                    self.cancelActiveRotation();
                }
            }
            if (self.getNuker() && blockingPos == null) {
                self.selectCombatWeaponSlot();
            }
            if (blockingPos != null && self.checkBlockStillMinable(blockingPos)) {
                self.resetMovementController();
            } else {
                self.stopAllMovementAndMining();
            }
        }
    }

    static void recordExploredSector(PowderMacroFeature self) {
        BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
        byte sizeDp = 6;
        for (BlockPos pos2 : BlockPos.betweenClosed(pos.offset(-sizeDp, -sizeDp, -sizeDp), pos.offset(sizeDp, sizeDp, sizeDp))) {
            if (WorldUtils.getBlockStateOrCached(pos2).getBlock() instanceof ChestBlock && !CrystalHollowsRegion.CompanionHandler.matchesContext(CrystalHollowsRegion.Companion, WorldUtils.centerOf(pos2), 0.0, 2, null)) {
                Iterable DIRECTION_ENTRIES = java.util.Arrays.asList(Direction.values());
                boolean flag;
                if (DIRECTION_ENTRIES instanceof Collection && ((Collection) DIRECTION_ENTRIES).isEmpty()) {
                    flag = true;
                } else {
                    Iterator it = DIRECTION_ENTRIES.iterator();
                    flag = true;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        Direction direction = (Direction) obj;
                        if (PowderBlockClassifier.isOpenOrWater(WorldUtils.getBlockStateOrCached(pos2.relative(direction)))) {
                            flag = false;
                            break;
                        }
                    }
                }
                if (!flag) {
                    self.registerDiscoveredChest(pos2.immutable(), "already standing near the start");
                }
            }
        }
    }

    static boolean hasMobLevelNametag(PowderMacroFeature self, LivingEntity livingEntity) {
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForEntity(livingEntity);
        Iterator it = sequence.iterator();
        boolean flag;
        while (true) {
            if (!it.hasNext()) {
                flag = false;
                break;
            }
            label26: {
                Object obj = it.next();
                ArmorStand armorStand = (ArmorStand) obj;
                Component customName = armorStand.getCustomName();
                if (customName != null) {
                    String text = customName.getString();
                    if (text != null) {
                        String str = text;
                        flag = PowderMacroFeature.MOB_NAMETAG_REGEX.matches(str);
                        break label26;
                    }
                }
                flag = false;
            }
            if (flag) {
                flag = true;
                break;
            }
        }
        return flag;
    }

    static void handleGreatExplorerChest(PowderMacroFeature self, BlockPos pos) {
        if (self.isGreatExplorerChestMode()) {
            if (PowderMacroLogger.INSTANCE.isENABLED()) {
                String str = "Powder Macro";
                NebulaChatLogger.logText(str, "Chest at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + " under the crosshair, waiting for the jasper swap before clicking");
            }
        } else {
            if (!self.getMaxedGreatExplorer()) {
                if (PowderLockPicker.INSTANCE.isRunning() && Objects.equals(PowderLockPicker.INSTANCE.getTargetChestPos(), pos)) {
                    PowderMacroLogger.INSTANCE.registerText("pickerOwnsChest", pos, ((kotlin.jvm.functions.Function0) () -> PowderMacroFeature.formatAlreadyClickedChestLog(pos)));
                    return;
                }
                if (PowderMacroLogger.INSTANCE.isENABLED()) {
                    String text = "Powder Macro";
                    NebulaChatLogger.logText(text, "Right-clicking the chest at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + " (crosshair " + PowderMacroFeature.INSTANCE.getCrosshairBlockLabel() + "), then picking its locks");
                }
                InputController.INSTANCE.rightClick();
                PowderMacroFeature.pendingLockpickChestPos = pos;
                self.beginOpeningChest(pos);
            } else if (PowderMacroFeature.CHEST_CLICK_COOLDOWN.hasElapsed(true)) {
                if (PowderMacroLogger.INSTANCE.isENABLED()) {
                    String text2 = "Powder Macro";
                    NebulaChatLogger.logText(text2, "Right-clicking the chest at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + " (crosshair " + PowderMacroFeature.INSTANCE.getCrosshairBlockLabel() + ")");
                }
                InputController.INSTANCE.rightClick();
                PowderMacroFeature.pendingLockpickChestPos = pos;
                PowderMacroFeature.incrementChestRetryWithDefaults(self, pos, false, 2, null);
            }
        }
    }

    static void resetTransientState(PowderMacroFeature self) {
        if (self.getCurrentState() == PowderMacroFeature.PowderMacroState.RETURNING) {
            RouteExecutor.INSTANCE.stopIfRunning();
        }
        PowderMacroFeature.pendingTurnAngle = null;
        PowderMacroFeature.activeEscapeSpot = null;
        PowderMacroFeature.warpRetryCount = 0;
        PowderMacroFeature.isMiningTunnelActive = false;
        PowderMacroFeature.needsWallTurn = false;
        PowderMacroFeature.anchorBaseY = null;
        self.clearRuntimeState();
        self.setMacroState(PowderMacroFeature.PowderMacroState.NONE);
        PowderMacroFeature.DISCOVERED_CHESTS_CACHE.invalidateAll();
        PowderMacroFeature.CHEST_DISCOVERY_TIMES.clear();
        PowderMacroFeature.CHEST_RETRY_COUNTS.clear();
        PowderMacroFeature.ABANDONED_CHEST_TIMES.clear();
        PowderMacroFeature.currentStandingBlock = null;
        PowderMacroFeature.PENDING_BREAK_BLOCKS.clear();
        PowderMacroFeature.RECENT_PARTICLE_HITS.clear();
        PowderMacroFeature.lastKnownChestLine = null;
        PowderTunnelScanner.INSTANCE.setHardstoneOnlyMode(false);
        PowderMacroFeature.lastChestLockTimeMs = null;
        PowderMacroFeature.RECENT_CHEST_LOCKS_CACHE.invalidateAll();
        PowderMacroLogger.INSTANCE.resetState();
        PowderMacroFeature.isAwaitingHotmMenu = false;
        PowderMacroFeature.stalledTicksCount = 0;
        PowderMacroFeature.lastDebugSummary = null;
    }

    static void onChestInteractionStarted(PowderMacroFeature self, BlockPos pos) {
        PowderMacroFeature.chestOpenStartTimeMs = System.currentTimeMillis();
        if (pos != null) {
            Cache cache = PowderMacroFeature.DISCOVERED_CHESTS_CACHE;
            cache.invalidate(pos);
        }
        if (PowderMacroLogger.INSTANCE.isENABLED()) {
            String str;
            String text;
            label27: {
                str = "Powder Macro";
                if (pos != null) {
                    text = PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
                    if (text != null) {
                        break label27;
                    }
                }
                text = "none";
            }
            long val = PowderMacroFeature.DISCOVERED_CHESTS_CACHE.estimatedSize();
            String text2 = text;
            NebulaChatLogger.logText(str, "Done with the chest at " + text2 + ", " + val + " left");
        }
        if (Objects.equals(PowderMacroFeature.pendingLockpickChestPos, pos)) {
            PowderMacroFeature.pendingLockpickChestPos = null;
        }
        self.releaseAttackAndClearLock();
        PowderMacroFeature.resumeMiningWithDefaults(self, false, 1, null);
    }

    static void interactWithBlockHit(PowderMacroFeature self, BlockHitResult blockHitResult) {
        BlockPos pos = blockHitResult.getBlockPos().immutable();
        MultiPlayerGameMode gameMode = MinecraftAccessor.getInstance().gameMode;
        BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(pos);
        gameMode.startDestroyBlock(pos, blockHitResult.getDirection());
        if (gameMode.isDestroying()) {
            gameMode.stopDestroyBlock();
        }
        MinecraftAccessor.getPlayer().swing(InteractionHand.MAIN_HAND);
        long nowMs = System.currentTimeMillis();
        if (PowderBlockClassifier.isOpenOrWater(WorldUtils.getBlockStateOrCached(pos))) {
            PowderMacroFeature.RECENT_PARTICLE_HITS.put(pos, nowMs);
            if (PowderMacroLogger.INSTANCE.isENABLED()) {
                String str = "Powder Macro";
                NebulaChatLogger.logText(str, "Nuked " + PowderMacroLogger.INSTANCE.resolveTextSecondary(blockStateOrCached) + " at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos));
            }
        } else {
            long val = (long) (2.0 * ServerPingTracker.INSTANCE.getDistancePrimary()) + 300L;
            PowderMacroFeature.PENDING_BREAK_BLOCKS.put(pos, nowMs + RangesKt.coerceAtMost(val, 2000L));
            if (PowderMacroLogger.INSTANCE.isENABLED()) {
                String text = "Powder Macro";
                String text2 = PowderMacroLogger.INSTANCE.resolveTextSecondary(blockStateOrCached);
                String text3 = PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
                String text4 = text2;
                NebulaChatLogger.logText(text, "Started " + text4 + " at " + text3 + ", leaving it to the server for " + val + "ms");
            }
        }
    }

    static boolean checkBlockStillMinable(PowderMacroFeature self, BlockPos pos) {
        if (!PowderTunnelScanner.INSTANCE.isMineableBlock(WorldUtils.getBlockStateOrCached(pos))) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            self.cancelActiveRotation();
            if (Objects.equals(PowderMacroFeature.lastEvaluatedBlock, pos)) {
                PowderMacroFeature.lastEvaluatedBlock = null;
            }
            return false;
        } else if (self.getNuker()) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            PowderMacroFeature.lastEvaluatedBlock = pos;
            if (self.getJasperSwap() && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != self.getDrillSlot().intValue() - 1 && !HotbarSwapManager.INSTANCE.isState()) {
                self.selectMiningToolSlot();
            }
            return true;
        } else {
            BlockPos crosshairBlockPos = self.getCrosshairBlockPos();
            boolean flag = Objects.equals(PowderMacroFeature.lockedChestBlockPos, pos) && crosshairBlockPos != null && !Objects.equals(crosshairBlockPos, pos) && !(WorldUtils.getBlockStateOrCached(crosshairBlockPos).getBlock() instanceof ChestBlock) && PowderTunnelScanner.INSTANCE.isMineableBlock(WorldUtils.getBlockStateOrCached(crosshairBlockPos));
            if (flag) {
                PowderMacroLogger.INSTANCE.registerText("obstructionCover", crosshairBlockPos, ((kotlin.jvm.functions.Function0) () -> PowderMacroFeature.formatObstructionAimLog(pos, crosshairBlockPos)));
            } else {
                PowderMacroFeature.lockedChestBlockPos = null;
                self.rotateToBlock(pos, self.getChestRotationMultiplier().doubleValue(), ((Runnable) () -> PowderMacroFeature.setLockedChestBlockPos(pos)));
            }
            self.setAttackKeyHeld(Objects.equals(crosshairBlockPos, pos) || flag);
            return true;
        }
    }

    static BlockPos selectNextChestToOpen(PowderMacroFeature self) {
        Iterable keys = PowderMacroFeature.DISCOVERED_CHESTS_CACHE.asMap().keySet();
        Iterator it = keys.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item = it.next();
            if (!it.hasNext()) {
                obj = item;
            } else {
                BlockPos pos = (BlockPos) item;
                double value = WorldUtils.distanceFromCorner(pos, MinecraftAccessor.getPlayer().position());
                do {
                    Object item2 = it.next();
                    BlockPos pos2 = (BlockPos) item2;
                    double value2 = WorldUtils.distanceFromCorner(pos2, MinecraftAccessor.getPlayer().position());
                    if (Double.compare(value, value2) > 0) {
                        item = item2;
                        value = value2;
                    }
                } while (it.hasNext());
                obj = item;
            }
        }
        return (BlockPos) obj;
    }

    static boolean isChestReachableFromEye(PowderMacroFeature self, BlockPos pos, Vec3 vec) {
        if (vec.distanceTo(WorldUtils.centerOf(pos)) <= 4.5 && self.isPointWithinTargetBiome(WorldUtils.centerOf(pos), 0.0)) {
            Iterable DIRECTION_ENTRIES = java.util.Arrays.asList(Direction.values());
            boolean flag;
            if (DIRECTION_ENTRIES instanceof Collection && ((Collection) DIRECTION_ENTRIES).isEmpty()) {
                flag = true;
            } else {
                Iterator it = DIRECTION_ENTRIES.iterator();
                flag = true;
                while (it.hasNext()) {
                    Object obj = it.next();
                    Direction direction = (Direction) obj;
                    if (PowderBlockClassifier.isLava(WorldUtils.getBlockStateOrCached(pos.relative(direction)))) {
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

    static void clearRuntimeState(PowderMacroFeature self) {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        PowderMacroFeature.MOVEMENT_CONTROLLER.releaseMovementKeys(true);
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        self.cancelActiveRotation();
        RotationController.INSTANCE.stopTask();
        PowderMacroFeature.lastOpenedChestPos = null;
        PowderMacroFeature.activeChestPos = null;
        PowderMacroFeature.walkingToChestPos = null;
        PowderMacroFeature.pendingLockpickChestPos = null;
        PowderMacroFeature.lastChestStandPos = null;
        PowderMacroFeature.CHEST_CLICK_COOLDOWN.rewindByDuration(KotlinStdlib.durationZero());
        PowderMacroFeature.hasActiveLockParticle = false;
        PowderMacroFeature.activeLockParticlePos = null;
        self.clearPlannedTurn();
        PowderMacroFeature.lastEvaluatedBlock = null;
        PowderMacroFeature.lastStepY = null;
        PowderMacroFeature.activeMobTarget = null;
        FireVeilController.INSTANCE.stopIfRunning();
        PowderMacroFeature.ACTION_STEP_COOLDOWN.reset();
        PowderLockPicker.INSTANCE.stopIfRunning();
        AutoDrillRefuelTask.INSTANCE.stopTask();
        AutoHotmUpgrader.INSTANCE.stopTask();
        PowderMacroFeature.TICK_JITTER_COOLDOWN.reset();
    }

    static PowderTunnelScanner.TunnelCandidate findBestTunnelTurn(PowderMacroFeature self, BlockPos pos, Double doubleVal) {
        List list;
        if (doubleVal != null) {
            double value = doubleVal.doubleValue();
            Iterable iterable = RangesKt.step(new IntRange(-60, 60), 15);
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            Iterator it = iterable.iterator();
            while (it.hasNext()) {
                int idx = ((IntIterator) it).nextInt();
                list2.add(value + (double) idx);
            }
            list = (List) list2;
        } else {
            Iterable iterable2 = RangesKt.step(RangesKt.until(0, 360), 15);
            Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
            Iterator it2 = iterable2.iterator();
            while (it2.hasNext()) {
                int index = ((IntIterator) it2).nextInt();
                list3.add((double) index);
            }
            list = (List) list3;
        }
        List list4 = list;
        return PowderTunnelScanner.findBestTunnelFromPosDefault(PowderTunnelScanner.INSTANCE, pos, list4, false, ((kotlin.jvm.functions.Function1) vec -> PowderMacroFeature.isSpotInsideBiomeForChest((Vec3) vec)), 4, null);
    }

    static String formatPressedKeys(PowderMacroFeature self) {
        Options options = MinecraftAccessor.getInstance().options;
        Pair[] pairs = new Pair[] { TuplesKt.to("W", options.keyUp), TuplesKt.to("S", options.keyDown), TuplesKt.to("A", options.keyLeft), null, null, null, null };
        pairs[3] = TuplesKt.to("D", options.keyRight);
        pairs[4] = TuplesKt.to("jump", options.keyJump);
        pairs[5] = TuplesKt.to("sneak", options.keyShift);
        pairs[6] = TuplesKt.to("sprint", options.keySprint);
        List list = CollectionsKt.listOf(pairs);
        Iterable iterable = list;
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            Pair pair2 = (Pair) item;
            if (((KeyMapping) pair2.getSecond()).isDown()) {
                list2.add(item);
            }
        }
        CharSequence str = KotlinStringUtils.joinToString((List) list2, "+", ((kotlin.jvm.functions.Function1) pair -> PowderMacroFeature.formatKeyPairLabel((kotlin.Pair) pair)));
        Object obj;
        if (str.length() == 0) {
            obj = "none";
        } else {
            obj = str;
        }
        return (String) obj;
    }

    static int evaluateDirectionClearance(PowderMacroFeature self, double doubleVal) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 vec = PowderTunnelScanner.INSTANCE.yawToHorizontalDirection(doubleVal);
        long val = self.packSectorKey(player.blockPosition());
        Iterable iterable = RangesKt.step(new IntRange(4, 14), 4);
        int idx;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            idx = 0;
        } else {
            int index = 0;
            Iterator it = iterable.iterator();
            while (it.hasNext()) {
                int index2 = ((IntIterator) it).nextInt();
                long val2 = PowderMacroFeature.INSTANCE.packSectorKey(BlockPos.containing(player.getX() + vec.x * (double) index2, player.getY(), player.getZ() + vec.z * (double) index2));
                if (val2 != val && PowderMacroFeature.EXPLORED_SECTOR_KEYS.contains(val2)) {
                    if (++index < 0) {
                        CollectionsKt.throwCountOverflow();
                    }
                }
            }
            idx = index;
        }
        return idx;
    }

    static String getCrosshairBlockLabel(PowderMacroFeature self) {
        BlockPos crosshairBlockPos = self.getCrosshairBlockPos();
        if (crosshairBlockPos != null) {
            BlockPos pos = crosshairBlockPos;
            return PowderMacroLogger.INSTANCE.resolveTextEntry(pos) + " (" + (PowderTunnelScanner.INSTANCE.isMineableBlock(WorldUtils.getBlockStateOrCached(pos)) ? "mineable" : "not mineable") + ")";
        } else {
            HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
            if (hitResult != null) {
                Type type = hitResult.getType();
                if (type != null) {
                    String str = type.name();
                    if (str != null) {
                        String text = str.toLowerCase(Locale.ROOT);
                        if (text != null) {
                            return text;
                        }
                    }
                }
            }
            return "nothing";
        }
    }

    static void registerDiscoveredChest(PowderMacroFeature self, BlockPos pos, String str) {
        if (self.getOpenChests()) {
            if (!PowderMacroFeature.ABANDONED_CHEST_TIMES.containsKey(pos) && PowderMacroFeature.DISCOVERED_CHESTS_CACHE.getIfPresent(pos) == null) {
                if (PowderMacroFeature.COMPLETED_CHESTS_CACHE.getIfPresent(pos) != null) {
                    if (PowderMacroLogger.INSTANCE.isENABLED()) {
                        String text = "Powder Macro";
                        NebulaChatLogger.logText(text, "Treasure chest at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + " " + str + ", but it is another player's");
                    }
                } else {
                    MinMaxValue chestReactionDelay = self.getChestReactionDelay();
                    long val = Random.Default.nextLong((long) chestReactionDelay.getMin(), RangesKt.coerceAtLeast((long) chestReactionDelay.getMax(), (long) chestReactionDelay.getMin()) + 1L);
                    PowderMacroFeature.ABANDONED_CHEST_TIMES.put(pos, System.currentTimeMillis() + val);
                    if (PowderMacroLogger.INSTANCE.isENABLED()) {
                        String text2 = "Powder Macro";
                        String text3 = PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
                        NebulaChatLogger.logText(text2, "Treasure chest at " + text3 + " " + str + ", noticing it in " + val + "ms");
                    }
                }
            }
        }
    }

    static void onPre(PowderMacroFeature self, HandleKeybindsEvent.Pre pre) {
        if (PowderMacroFeature.activeChestPos != null) {
            BlockPos pos = PowderMacroFeature.activeChestPos;
            boolean flag = Objects.equals(PowderMacroFeature.activeLockParticlePos != null ? (BlockPos) PowderMacroFeature.activeLockParticlePos.getFirst() : null, pos);
            if (self.getCurrentState() == PowderMacroFeature.PowderMacroState.OPENING && (RotationController.INSTANCE.isRunning() || flag) && PowderMacroFeature.lastOpenedChestPos == null && !PathfindingEngine.INSTANCE.hasPathfindingEngine() && !PowderLockPicker.INSTANCE.isRunning() && !self.isGreatExplorerChestMode() && self.isLookingAtBlock(pos) && self.isChestBlockEligible(pos)) {
                MultiPlayerGameMode gameMode = MinecraftAccessor.getInstance().gameMode;
                if (!(gameMode != null) || (!gameMode.isDestroying())) {
                    if (PowderMacroLogger.INSTANCE.isENABLED()) {
                        String str = "Powder Macro";
                        NebulaChatLogger.logText(str, "Crosshair crossed the chest at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + " " + (flag ? "on the lap" : "mid-swing") + ", clicking now");
                    }
                    if (!flag && self.getMaxedGreatExplorer()) {
                        RotationController.INSTANCE.stopTask();
                    }
                    self.handleGreatExplorerChest(pos);
                }
            }
        }
    }

    static void tryStartPendingLockpick(PowderMacroFeature self) {
        if (PowderMacroFeature.pendingLockpickChestPos == null) {
            if (PowderMacroLogger.INSTANCE.isENABLED()) {
                String str = "Powder Macro";
                NebulaChatLogger.logText(str, "Another player's chest, but no click is waiting for an answer");
            }
        } else {
            BlockPos pos = PowderMacroFeature.pendingLockpickChestPos;
            PowderMacroFeature.COMPLETED_CHESTS_CACHE.put(pos, true);
            PowderMacroFeature.CHEST_DISCOVERY_TIMES.remove(pos);
            PowderMacroFeature.CHEST_RETRY_COUNTS.remove(pos);
            if (self.getCurrentState() != PowderMacroFeature.PowderMacroState.OPENING || !Objects.equals(PowderMacroFeature.activeChestPos, pos) && !Objects.equals(PowderLockPicker.INSTANCE.getTargetChestPos(), pos)) {
                NebulaChatLogger.logText(self.getMacroName(), "Chest at " + pos + " is another player's, ignoring it");
                PowderMacroFeature.DISCOVERED_CHESTS_CACHE.invalidate(pos);
                PowderMacroFeature.pendingLockpickChestPos = null;
            } else {
                self.abandonTreasureChest("another player's chest", pos);
            }
        }
    }

    static boolean isEscapeSpotAvailable(PowderMacroFeature self, BlockPos pos) {
        long nowMs = System.currentTimeMillis();
        final kotlin.jvm.functions.Function1 captured5 = longVal -> PowderMacroFeature.isEscapeSpotExpired(nowMs, (java.lang.Long) longVal);
        PowderMacroFeature.FAILED_ESCAPE_SPOTS.values().removeIf(((java.util.function.Predicate) arg -> PowderMacroFeature.testDiscoveryPredicate(captured5, arg)));
        Iterable keys = PowderMacroFeature.FAILED_ESCAPE_SPOTS.keySet();
        boolean flag;
        if (keys instanceof Collection && ((Collection) keys).isEmpty()) {
            flag = false;
        } else {
            for (Object item : keys) {
                BlockPos pos2 = (BlockPos) item;
                if (pos2.distManhattan(pos) <= 2) {
                    return true;
                }
            }
            flag = false;
        }
        return flag;
    }

    static void onPlayerHurtPacket(ClientboundHurtAnimationPacket clientboundHurtAnimationPacket) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            if (clientboundHurtAnimationPacket.id() == player2.getId() && !PowderMacroFeature.INSTANCE.isPaused() && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), PowderMacroFeature.INSTANCE) && PowderMacroFeature.INSTANCE.getCurrentState() != PowderMacroFeature.PowderMacroState.KILLING && PowderMacroFeature.INSTANCE.getCurrentState() != PowderMacroFeature.PowderMacroState.RETURNING && PowderMacroFeature.INSTANCE.getCurrentState() != PowderMacroFeature.PowderMacroState.NONE && PowderMacroFeature.INSTANCE.getCurrentState() != PowderMacroFeature.PowderMacroState.REFUELING && PowderMacroFeature.INSTANCE.getCurrentState() != PowderMacroFeature.PowderMacroState.UPGRADING_HOTM) {
                LivingEntity livingEntity = PowderMacroFeature.INSTANCE.findNearbyThreatMob(player2);
                if (livingEntity != null) {
                    LivingEntity livingEntity2 = livingEntity;
                    NebulaChatLogger.logText(PowderMacroFeature.INSTANCE.getMacroName(), "Attacked by " + livingEntity2.getName().getString() + ", killing it");
                    PowderMacroFeature.INSTANCE.clearRuntimeState();
                    PowderMacroFeature.activeMobTarget = CombatTargetExtensions.asCombatTarget(livingEntity2);
                    PowderMacroFeature.COMBAT_TIMEOUT_COOLDOWN.reset();
                    HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, PowderMacroFeature.INSTANCE.getWeaponSlot().intValue() - 1, false, null, 6, null);
                    PowderMacroFeature.INSTANCE.setMacroState(PowderMacroFeature.PowderMacroState.KILLING);
                }
            }
        }
    }

    static void onChestAimReached(BlockPos pos) {
        if (PowderMacroFeature.INSTANCE.getCurrentState() == PowderMacroFeature.PowderMacroState.OPENING && Objects.equals(PowderMacroFeature.activeChestPos, pos)) {
            BlockPos crosshairBlockPos = PowderMacroFeature.INSTANCE.getCrosshairBlockPos();
            if (crosshairBlockPos == null) {
                crosshairBlockPos = null;
            } else {
                BlockPos pos2 = crosshairBlockPos;
                crosshairBlockPos = !Objects.equals(pos2, pos) && PowderTunnelScanner.INSTANCE.isMineableBlock(WorldUtils.getBlockStateOrCached(pos2)) && MinecraftAccessor.getPlayer().getEyePosition().distanceTo(WorldUtils.centerOf(pos2)) < MinecraftAccessor.getPlayer().getEyePosition().distanceTo(WorldUtils.centerOf(pos)) ? pos2 : null;
            }
            BlockPos pos3 = crosshairBlockPos;
            if (pos3 != null) {
                NebulaChatLogger.logText(PowderMacroFeature.INSTANCE.getMacroName(), "The crosshair rests on " + PowderMacroLogger.INSTANCE.resolveTextEntry(pos3) + " in front of the chest at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + ", mining it out");
                PowderMacroFeature.lastOpenedChestPos = pos3;
            } else {
                PowderMacroFeature.INSTANCE.abandonTreasureChest("the crosshair can't be brought onto it", pos);
            }
        }
    }

    static void incrementChestRetry(PowderMacroFeature self, BlockPos pos, boolean flag) {
        Integer intVal = (Integer) PowderMacroFeature.CHEST_RETRY_COUNTS.get(pos);
        int idx = (intVal != null ? intVal : 0) + 1;
        PowderMacroFeature.CHEST_RETRY_COUNTS.put(pos, idx);
        long nowMs = System.currentTimeMillis();
        PowderMacroFeature.CHEST_DISCOVERY_TIMES.put(pos, nowMs + 1500L);
        if (self.getJasperSwap() && flag) {
            PowderMacroFeature.lastChestLockTimeMs = nowMs + 200L;
        }
        PowderMacroFeature.DISCOVERED_CHESTS_CACHE.invalidate(pos);
        PowderMacroFeature.chestOpenStartTimeMs = nowMs;
        if (PowderMacroLogger.INSTANCE.isENABLED()) {
            String str = "Powder Macro";
            NebulaChatLogger.logText(str, "Clicked the chest at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + " (click " + idx + "), carrying on while CHEST LOCKPICKED comes");
        }
        self.releaseAttackAndClearLock();
        self.resumeMiningOrOpenNextChest(true);
    }

    static void onPost(PowderMacroFeature self, HandleKeybindsEvent.Post post) {
        if (!self.shouldUseSimpleTunnelAim()) {
            PowderMacroFeature.lastHorizontalSpeed = 0.0;
        } else {
            PowderMacroFeature.lastHorizontalSpeed = Math.min(1.0, PowderMacroFeature.lastHorizontalSpeed + self.getNukerSpeed().doubleValue() / 20.0);
            if (!(PowderMacroFeature.lastHorizontalSpeed < 1.0)) {
                if (self.isPlayerGroundedInTunnel()) {
                    BlockHitResult blockHitResult = self.raycastTargetedBlock();
                    if (blockHitResult != null) {
                        BlockHitResult blockHitResult2 = blockHitResult;
                        PowderMacroFeature.lastHorizontalSpeed--;
                        self.interactWithBlockHit(blockHitResult2);
                    }
                }
            }
        }
    }

    static void onLockAimReached(BlockPos pos) {
        if (PowderMacroFeature.INSTANCE.getCurrentState() == PowderMacroFeature.PowderMacroState.OPENING && Objects.equals(PowderMacroFeature.activeChestPos, pos)) {
            if (PowderMacroFeature.INSTANCE.isLookingAtBlock(pos)) {
                PowderMacroFeature.INSTANCE.handleGreatExplorerChest(pos);
            } else {
                String macroName2 = PowderMacroFeature.INSTANCE.getMacroName();
                BlockPos crosshairBlockPos = PowderMacroFeature.INSTANCE.getCrosshairBlockPos();
                Comparable comparable;
                if (crosshairBlockPos != null) {
                    comparable = crosshairBlockPos;
                } else {
                    HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                    comparable = hitResult != null ? hitResult.getType() : null;
                }
                NebulaChatLogger.logText(macroName2, "Aim settled but crosshair is on " + comparable + " instead of " + pos);
            }
        }
    }

    static void onTrackedBlockChanged(PowderMacroFeature self, BlockUpdateEvent.Changed changed) {
        if (!PowderMacroFeature.PENDING_BREAK_BLOCKS.isEmpty() && !Objects.equals(changed.getNewState().getBlock(), changed.getOldState().getBlock())) {
            PowderMacroFeature.PENDING_BREAK_BLOCKS.remove(changed.getPos());
        }
        if (PowderBlockClassifier.isOpenOrWater(changed.getOldState()) && !PowderBlockClassifier.isOpenOrWater(changed.getNewState())) {
            BlockPos pos = changed.getPos().immutable();
            if (PowderMacroFeature.RECENT_PARTICLE_HITS.remove(pos) != null) {
                long nowMs = System.currentTimeMillis();
                PowderMacroFeature.VISITED_TUNNEL_CELLS.put(pos, nowMs + 60000L);
                PowderMacroFeature.lastKnownChestLine = TuplesKt.to(pos, nowMs);
                if (PowderMacroLogger.INSTANCE.isENABLED()) {
                    String str = "Powder Macro";
                    NebulaChatLogger.logText(str, "The server put back " + PowderMacroLogger.INSTANCE.resolveTextSecondary(changed.getNewState()) + " at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + " the Nuker broke, leaving it alone");
                }
            }
        }
    }

    static BlockHitResult raycastChestBlock(PowderMacroFeature self, BlockPos pos, Vec3 vec, boolean flag) {
        BlockHitResult blockHitResult = RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, vec, WorldUtils.centerOf(pos), false, false, false, false, null, 124, null);
        if (blockHitResult.getType() == Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), pos)) {
            return blockHitResult;
        } else if (!flag) {
            return null;
        } else {
            Rotation rotation = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, 4.5, null, false, false, false, false, false, false, false, null, 2044, null);
            if (rotation == null) {
                return null;
            } else {
                Rotation rotation2 = rotation;
                BlockHitResult blockHitResult2 = RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, vec, rotation2, 4.5, false, false, false, false, null, 248, null);
                return blockHitResult2.getType() == Type.BLOCK && Objects.equals(blockHitResult2.getBlockPos(), pos) ? blockHitResult2 : null;
            }
        }
    }

    static void onWalkToChestReached(BlockPos pos) {
        NebulaChatLogger.logText(PowderMacroFeature.INSTANCE.getMacroName(), "Reached treasure chest, opening...");
        Pair pair = PowderChestGeometry.INSTANCE.findVisiblePointsAndBlocker(pos);
        List list = (List) pair.component1();
        BlockPos pos2 = (BlockPos) pair.component2();
        if (!list.isEmpty()) {
            if (PowderMacroFeature.INSTANCE.getChestRotation()) {
                PowderMacroFeature.INSTANCE.aimAtChestPoint(pos, PowderChestGeometry.INSTANCE.pickWeightedAimPoint(list));
            }
        } else if (pos2 == null) {
            NebulaChatLogger.logText(PowderMacroFeature.INSTANCE.getMacroName(), "Chest at " + pos + " out of reach, repathing");
        } else {
            NebulaChatLogger.logText(PowderMacroFeature.INSTANCE.getMacroName(), "Obstructed by block at " + pos2 + ", mining it out....");
            PowderMacroFeature.lastOpenedChestPos = pos2;
            PowderMacroFeature.TICK_JITTER_COOLDOWN.reset();
        }
    }

    static boolean isBlockWithinMiningBand(PowderMacroFeature self, BlockPos pos, Vec3 vec) {
        int idx = self.getNukerHeight().intValue();
        int index = pos.getY() - MinecraftAccessor.getPlayer().blockPosition().getY();
        if (!(0 <= index) || (index >= idx)) {
            return false;
        } else if (!self.isChestReachableFromEye(pos, vec)) {
            return false;
        } else {
            double value = self.getNukerFov().doubleValue();
            if (value >= 360.0) {
                return true;
            } else {
                float yaw = Rotation.COMPANION.resolveRotationSecondary(WorldUtils.centerOf(pos), vec).getYaw();
                return (double) Math.abs(Rotation.COMPANION.resolveFactorAlt(yaw - MinecraftAccessor.getPlayer().getYRot())) <= value / 2.0;
            }
        }
    }

    static boolean isHoldingMiningTool(PowderMacroFeature self) {
        if (!self.getAutoRefuel() || MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != self.getDrillSlot().intValue() - 1) {
            return false;
        } else if (ActionBarStatsParser.INSTANCE.getExtendedTimestamp() < PowderMacroFeature.lastHotmCheckMs + 500L) {
            return false;
        } else if (!AutoDrillRefuelTask.INSTANCE.canHandleCount(self.getFuelThreshold().intValue())) {
            return false;
        } else {
            NebulaChatLogger.logText(self.getMacroName(), "Drill fuel at " + ActionBarStatsParser.INSTANCE.getFilteredCount() + "/" + ActionBarStatsParser.INSTANCE.getNormalizedCount() + ", refueling");
            self.clearRuntimeState();
            self.setMacroState(PowderMacroFeature.PowderMacroState.REFUELING);
            AutoDrillRefuelTask.INSTANCE.executeNativeUnit(Unit.INSTANCE, new AutoDrillRefuelTask.Settings(self.getFuelType() == 0 ? "" : AutoDrillRefuelTask.INSTANCE.getLabelArray()[self.getFuelType() - 1], self.getAutoBuyFuel(), self.getDrillSlot().intValue() - 1, ((Runnable) PowderMacroFeature::onRefuelFinished)));
            return true;
        }
    }

    static Unit onEscapeWalkFailed(PowderTunnelScanner.MiningSpot miningSpot, String str) {
        if (Objects.equals(PowderMacroFeature.activeEscapeSpot, miningSpot)) {
            PowderMacroFeature.FAILED_ESCAPE_SPOTS.put(miningSpot.getFeet(), System.currentTimeMillis() + 60000L);
            PowderMacroFeature.escapeAttemptCount++;
            PowderTunnelScanner.MiningSpot miningSpot2 = PowderMacroFeature.escapeAttemptCount < 3 ? PowderMacroFeature.INSTANCE.findNearestEscapeSpot() : null;
            if (miningSpot2 != null) {
                NebulaChatLogger.logText(PowderMacroFeature.INSTANCE.getMacroName(), "Couldn't walk to " + PowderMacroLogger.INSTANCE.resolveVarGetY(miningSpot.getFeet()) + ", trying " + PowderMacroLogger.INSTANCE.resolveVarGetY(miningSpot2.getFeet()) + " instead");
                PowderMacroFeature.activeEscapeSpot = miningSpot2;
            } else {
                NebulaChatLogger.logText(PowderMacroFeature.INSTANCE.getMacroName(), "Couldn't walk to " + PowderMacroLogger.INSTANCE.resolveVarGetY(miningSpot.getFeet()) + ", doing without a spot");
                PowderMacroFeature.activeEscapeSpot = null;
            }
        }
        return Unit.INSTANCE;
    }

    static BlockPos getCrosshairBlockPos(PowderMacroFeature self) {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null;
        if (hitResult instanceof BlockHitResult) {
            BlockHitResult blockHitResult2 = blockHitResult;
            blockHitResult = blockHitResult2.getType() == Type.BLOCK ? blockHitResult2 : null;
            if (blockHitResult != null) {
                BlockPos blockPos = blockHitResult.getBlockPos();
                if (blockPos != null) {
                    return blockPos.immutable();
                }
            }
        }
        return null;
    }

    static Rotation computeTunnelAngles(PowderMacroFeature self, double doubleVal, double doubleVal2) {
        if (self.getNuker()) {
            return new Rotation(PowderMacroFeature.tunnelHeadingYaw, 12.0);
        } else {
            double value = 1.0 - 0.75 * PowderMacroFeature.yawNoiseOffset;
            double value2 = RangesKt.coerceAtMost(PowderMacroFeature.desiredYawVelocity, 1.0);
            double value3 = RangesKt.coerceAtLeast(PowderMacroFeature.desiredYawVelocity - 1.0, 0.0);
            double value4 = value * (1.0 - 0.3 * value2 - 0.6 * value3);
            double value5 = value * (1.0 - 0.85 * value2 - 0.1 * value3);
            double value6 = PowderMacroFeature.currentLookYaw * value4 * Math.cos(PowderMacroFeature.swayPhaseRadians + doubleVal2);
            double value7 = RangesKt.coerceIn(Math.toDegrees(Math.atan2(value6 - doubleVal, PowderMacroFeature.tunnelCeilingPitch)), -70.0, 70.0);
            double value8 = (self.getPitchFollowsYaw() ? PowderMacroFeature.swayPhaseRadians : PowderMacroFeature.pitchSwayAmplitude) + doubleVal2;
            return new Rotation(PowderMacroFeature.tunnelHeadingYaw + value7, RangesKt.coerceIn(self.computeMidPitchAngle() - self.computeHalfPitchSpan() * PowderMacroFeature.forwardSpeedScale * value5 * Math.sin(value8), -90.0, 90.0));
        }
    }

    static boolean tryStartHotmUpgrade(PowderMacroFeature self) {
        if (self.getAutoHotmUpgrader() && MinecraftAccessor.getInstance().gui.screen() == null) {
            if (!AutoHotmUpgrader.INSTANCE.isUnknown(((HotmPlannerConfig) PowderMacroFeature.HOTM_PLAN_SETTING.getValue()).getHotmPlan(), self.getHotmMinUpgrades().intValue())) {
                return false;
            } else {
                NebulaChatLogger.logText(self.getMacroName(), "Enough powder for the HOTM plan, upgrading");
                self.clearRuntimeState();
                self.setMacroState(PowderMacroFeature.PowderMacroState.UPGRADING_HOTM);
                AutoHotmUpgrader.INSTANCE.beginHotmUpgradeSession(((HotmPlannerConfig) PowderMacroFeature.HOTM_PLAN_SETTING.getValue()).getHotmPlan(), ((kotlin.jvm.functions.Function0) PowderMacroFeature::onHotmUpgradeComplete));
                return true;
            }
        } else {
            return false;
        }
    }
}
