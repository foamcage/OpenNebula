package zip.nebula.client.feature.mining;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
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
final class PowderMacroSolver {
    private PowderMacroSolver() {}

    static void tickChestOpening(PowderMacroFeature self) {
        BlockPos pos2 = null;
        List list = null;
        String str = null;
        PowderMacroFeature.EXPLORED_SECTOR_KEYS.add(self.packSectorKey(MinecraftAccessor.getPlayer().blockPosition()));
        Double value = self.findFallbackHeadingYaw();
        if (value != null) {
            double value2 = value.doubleValue();
            NebulaChatLogger.logText(PowderMacroFeature.INSTANCE.getMacroName(), "Reached the edge of " + PowderMacroFeature.currentBiomeArea + ", turning around");
            PowderMacroFeature.INSTANCE.stopAllMovementAndMining();
            PowderMacroFeature.startTunnelHeadingWithDefaults(PowderMacroFeature.INSTANCE, value2, Math.min(PowderMacroFeature.INSTANCE.getBoundaryMargin().intValue(), 8), false, false, 12, null);
            PowderMacroFeature.needsWallTurn = true;
            PowderMacroFeature.TICK_JITTER_COOLDOWN.reset();
        } else if (PowderMacroFeature.needsWallTurn && self.isPointWithinTargetBiome(MinecraftAccessor.getPlayer().position(), self.getBoundaryMargin().doubleValue() + 2.0)) {
            PowderMacroFeature.needsWallTurn = false;
            NebulaChatLogger.logText(self.getMacroName(), "Back inside " + PowderMacroFeature.currentBiomeArea + ", looking for stone to turn into");
            PowderMacroFeature.stopTunnelMiningWithDefaults(self, false, 1, null);
        } else {
            Vec3 vec = PowderTunnelScanner.INSTANCE.yawToHorizontalDirection(PowderMacroFeature.tunnelHeadingYaw);
            boolean flag = false;
            flag = self.hasExcessActionCooldown();
            if ((double) Math.abs(Rotation.COMPANION.resolveFactorAlt((float) (PowderMacroFeature.tunnelHeadingYaw - PowderMacroFeature.lateralDriftOffset))) > 3.0) {
                double value3 = PowderMacroFeature.computeLateralOffsetWithDefaults(self, 0.0F, 1, null);
                PowderMacroFeature.tunnelOriginPos = MinecraftAccessor.getPlayer().position().add(vec.z * value3, 0.0, -vec.x * value3);
                PowderMacroFeature.lateralDriftOffset = PowderMacroFeature.tunnelHeadingYaw;
            }
            long nowMs = System.currentTimeMillis();
            final kotlin.jvm.functions.Function1 captured4 = longVal -> PowderMacroFeature.isDiscoveryTimeExpired(nowMs, (java.lang.Long) longVal);
            PowderMacroFeature.VISITED_TUNNEL_CELLS.values().removeIf(((java.util.function.Predicate) arg -> PowderMacroFeature.testAbandonedPredicate(captured4, arg)));
            Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
            ClosedFloatingPointRange closedFloatingPointRange = RangesKt.rangeTo(self.getUpperPitch().doubleValue() - 15.0, self.getLowerPitch().doubleValue() + 15.0);
            Iterable iterable = PowderTunnelScanner.INSTANCE.collectTunnelFaceBlocks(vec, self.getEffectiveTunnelWidth(), PowderMacroFeature.tunnelOriginPos);
            Collection list2 = new ArrayList();
            for (Object item : iterable) {
                PowderTunnelScanner.FaceBlock faceBlock = (PowderTunnelScanner.FaceBlock) item;
                if (!PowderMacroFeature.VISITED_TUNNEL_CELLS.containsKey(faceBlock.getPos()) && !PowderTunnelScanner.INSTANCE.isRefusedBlock(faceBlock.getPos()) && (PowderMacroFeature.INSTANCE.getNuker() ? PowderMacroFeature.INSTANCE.isBlockWithinMiningBand(faceBlock.getPos(), eyePosition) : PowderTunnelScanner.INSTANCE.isBlockInForwardCorridor(faceBlock.getPos(), vec) || RangesKt.doubleRangeContains(closedFloatingPointRange, Rotation.COMPANION.resolveRotationSecondary(WorldUtils.centerOf(faceBlock.getPos()), eyePosition).getPitch()))) { list2.add(item); }
            }
            List list3 = (List) list2;
            BlockPos pos3;
            if (PowderMacroFeature.lastObstacleBlockPos != null) {
                BlockPos pos4 = PowderMacroFeature.lastObstacleBlockPos;
                pos3 = !PowderMacroFeature.VISITED_TUNNEL_CELLS.containsKey(pos4) && PowderTunnelScanner.INSTANCE.isMineableBlock(WorldUtils.getBlockStateOrCached(pos4)) ? pos4 : null;
            } else {
                pos3 = null;
            }
            label513: {
                pos2 = pos3;
                PowderMacroFeature.lastObstacleBlockPos = pos2;
                if (pos2 != null) {
                    Iterable iterable2 = list3;
                    boolean matched;
                    if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                        matched = false;
                    } else {
                        Iterator it = iterable2.iterator();
                        matched = false;
                        while (it.hasNext()) {
                            Object obj = it.next();
                            PowderTunnelScanner.FaceBlock faceBlock2 = (PowderTunnelScanner.FaceBlock) obj;
                            if (Objects.equals(faceBlock2.getPos(), pos2)) {
                                matched = true;
                                break;
                            }
                        }
                    }
                    if (!matched) {
                        Vec3 vec2 = WorldUtils.centerOf(pos2);
                        double value4 = RangesKt.coerceAtLeast((vec2.x - MinecraftAccessor.getPlayer().getX()) * vec.x + (vec2.z - MinecraftAccessor.getPlayer().getZ()) * vec.z, 0.0);
                        Iterable iterable3 = CollectionsKt.plus(list3, new PowderTunnelScanner.FaceBlock(pos2, value4));
                        list = CollectionsKt.sortedWith(iterable3, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         PowderTunnelScanner.FaceBlock cmpFaceBlock = (PowderTunnelScanner.FaceBlock)_cmpA2;
         Comparable cmpAlong = cmpFaceBlock.getAlong();
         cmpFaceBlock = (PowderTunnelScanner.FaceBlock)_cmpB2;
         Comparable cmpComparable = cmpAlong;
         return ComparisonsKt.compareValues(cmpComparable, cmpFaceBlock.getAlong());
      }));
                        break label513;
                    }
                }
                list = list3;
            }
            List list4 = list;
            PowderTunnelScanner.FaceBlock faceBlock3 = (PowderTunnelScanner.FaceBlock) CollectionsKt.firstOrNull(list4);
            PowderMacroFeature.measuredMiningReach = faceBlock3 != null ? faceBlock3.getAlong() : null;
            Iterable iterable4 = list4;
            Collection list5 = new ArrayList();
            for (Object item2 : iterable4) {
                PowderTunnelScanner.FaceBlock faceBlock4 = (PowderTunnelScanner.FaceBlock) item2;
                if (Objects.equals(faceBlock4.getPos(), pos2) || PowderTunnelScanner.INSTANCE.isBlockInForwardCorridor(faceBlock4.getPos(), vec)) { list5.add(item2); }
            }
            List list6 = (List) list5;
            PowderTunnelScanner.FaceBlock faceBlock5 = (PowderTunnelScanner.FaceBlock) CollectionsKt.firstOrNull(list6);
            Double value5 = faceBlock5 != null ? faceBlock5.getAlong() : null;
            if (flag && value5 != null && value5 <= PowderMacroFeature.maxTunnelClearance) {
                if (PowderMacroLogger.INSTANCE.isENABLED()) {
                    String text = "Powder Macro";
                    NebulaChatLogger.logText(text, "Walk reached a face early (" + PowderMacroLogger.INSTANCE.resolveTextEntry(((PowderTunnelScanner.FaceBlock) CollectionsKt.first(list6)).getPos()) + " " + PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, value5, 0, 1, null) + " blocks out), mining from here");
                }
                self.capActionCooldown();
                flag = false;
            }
            Double value6 = PowderTunnelScanner.INSTANCE.distanceToFirstObstacleAhead(vec, ((kotlin.jvm.functions.Function1) pos -> PowderMacroFeature.isVisitedTunnelCell((BlockPos) pos)));
            if (flag || value6 == null || !(value6 <= 2.0) || value5 != null && !(value6 < value5)) {
                boolean matched2 = PowderMacroFeature.isCrouchingForTunnel && !self.isAttackPauseActive() && PowderTunnelScanner.INSTANCE.detectStepChangeAhead(vec) == PowderTunnelScanner.StepDirection.DOWN;
                if (matched2) {
                    PowderMacroLogger.INSTANCE.registerText("step", MinecraftAccessor.getPlayer().blockPosition(), ((kotlin.jvm.functions.Function0) PowderMacroFeature::formatStepDownAheadLog));
                }
                boolean matched3 = self.getShouldCrouch() && !flag && !self.isAttackPauseActive() && !matched2;
                PowderTunnelScanner.ForwardHazard forwardHazard = PowderTunnelScanner.detectHazardAheadDefault(PowderTunnelScanner.INSTANCE, vec, matched3, false, 4, null);
                boolean matched4 = forwardHazard == PowderTunnelScanner.ForwardHazard.DROP && self.getShouldCrouch();
                if (forwardHazard != null && !matched4) { self.handleHazardAhead(forwardHazard); } else {
                    if (matched4) {
                        if (PowderMacroLogger.INSTANCE.isENABLED()) {
                            String text2 = "Powder Macro";
                            NebulaChatLogger.logText(text2, "Drop ahead while " + (flag ? "walking" : "hopping") + ", crouching up to it instead");
                        }
                        self.capActionCooldown();
                        self.clearAttackPauseCooldown();
                        flag = false;
                    }
                    boolean matched5 = matched3 || matched4;
                    String text3 = flag ? "walking far (standing, no swing)" : (self.isAttackPauseActive() ? "hopping loose" : "mining");
                    PowderMacroLogger.INSTANCE.registerText("sweepMode", text3 + " " + matched5, ((kotlin.jvm.functions.Function0) () -> PowderMacroFeature.formatMovementDebugState(text3, matched5)));
                    if (flag || self.isAttackPauseActive() || RotationController.INSTANCE.isRunning() || self.hasActiveRotationDelta() || !self.shouldRefuelDrill()) {
                        if (self.getNuker()) {
                            self.setAttackKeyHeld(false);
                            PowderMacroFeature.DIRECTION_SWITCH_COOLDOWN.reset();
                            PowderMacroFeature.STRAFE_RECHECK_COOLDOWN.reset();
                            PowderMacroFeature.lastMinedBlockPos = null;
                        } else { self.processCandidateBlocks(list4, list6, flag, eyePosition, nowMs); }
                        boolean matched6 = PowderMacroFeature.isCrouchingForTunnel;
                        if (PowderMacroFeature.lastMinedBlockPos != null) {
                            PowderMacroFeature.isCrouchingForTunnel = false;
                        } else if (flag || self.isAttackPauseActive() || value5 == null || value5 > PowderMacroFeature.maxTunnelClearance) {
                            PowderMacroFeature.isCrouchingForTunnel = true;
                        } else if (value5 <= PowderMacroFeature.minTunnelClearance) {
                            PowderMacroFeature.isCrouchingForTunnel = false;
                        }
                        if (PowderMacroFeature.isCrouchingForTunnel != matched6) {
                            if (PowderMacroFeature.isCrouchingForTunnel) {
                                PowderMacroFeature.maxTunnelClearance = self.getStandDistance().getMax() + self.computeSwaySmoothing();
                                PowderMacroFeature.lastMotionVector = MinecraftAccessor.getPlayer().position();
                            } else {
                                PowderMacroFeature.minTunnelClearance = self.getStandDistance().getMin() + self.computeSwaySmoothing();
                            }
                            if (PowderMacroLogger.INSTANCE.isENABLED()) {
                                String text4;
                                label433: {
                                    text4 = "Powder Macro";
                                    if (value5 != null) {
                                        double value7 = value5.doubleValue();
                                        str = "face " + PowderMacroLogger.INSTANCE.resolveTextEntry(((PowderTunnelScanner.FaceBlock) CollectionsKt.first(list6)).getPos()) + " " + PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, value7, 0, 1, null) + " blocks out";
                                        if (str != null) {
                                            break label433;
                                        }
                                    }
                                    str = "nothing in reach";
                                }
                                String text5 = str;
                                NebulaChatLogger.logText(text4, PowderMacroFeature.isCrouchingForTunnel ? "Walking on, " + text5 + ", stopping within " + PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, PowderMacroFeature.minTunnelClearance, 0, 1, null) : "Standing at the " + text5 + ", mining it out past " + PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, PowderMacroFeature.maxTunnelClearance, 0, 1, null));
                            }
                            self.dumpBedrockDiagnostics();
                        }
                        if (PowderMacroFeature.isCrouchingForTunnel && !flag) {
                            double value8;
                            if (PowderMacroFeature.lastMotionVector != null) {
                                Vec3 vec3 = PowderMacroFeature.lastMotionVector;
                                value8 = MinecraftAccessor.getPlayer().position().distanceTo(vec3);
                            } else {
                                value8 = 0.0;
                            }
                            double value9 = value8;
                            if (value9 < PowderMacroFeature.CHEST_REACH_RADIUS && KotlinStdlib.durationCompare(PowderMacroFeature.ACTION_STEP_COOLDOWN.getRemainingDuration(), PowderMacroFeature.STEP_COOLDOWN_DURATION) < 0) { PowderMacroFeature.ACTION_STEP_COOLDOWN.rewindByDuration(PowderMacroFeature.STEP_COOLDOWN_DURATION); }
                        }
                        boolean matched7 = !CooldownTimer.hasElapsedWithDefaults(PowderMacroFeature.STUCK_CHECK_COOLDOWN, false, 1, null);
                        if (!PowderMacroFeature.isCrouchingForTunnel && !list4.isEmpty() && matched7) {
                            long val = KotlinStdlib.durationUnbox((Duration) ComparisonsKt.minOf(KotlinStdlib.durationBox(PowderMacroFeature.CHEST_OPEN_TIMEOUT), KotlinStdlib.durationBox(PowderMacroFeature.STUCK_CHECK_COOLDOWN.getRemainingDuration())));
                            if (KotlinStdlib.durationCompare(PowderMacroFeature.ACTION_STEP_COOLDOWN.getRemainingDuration(), val) < 0) { PowderMacroFeature.ACTION_STEP_COOLDOWN.rewindByDuration(val); }
                        }
                        if (CooldownTimer.hasElapsedWithDefaults(PowderMacroFeature.ACTION_STEP_COOLDOWN, false, 1, null)) {
                            if (!PowderMacroFeature.isCrouchingForTunnel && !list4.isEmpty() && !matched7) {
                                String macroName2 = self.getMacroName();
                                String text6 = KotlinStdlib.durationToString(PowderMacroFeature.STUCK_CHECK_COOLDOWN.getBaseDuration());
                                String text7 = PowderMacroLogger.INSTANCE.resolveTextEntry(((PowderTunnelScanner.FaceBlock) CollectionsKt.first(list4)).getPos());
                                String text8 = PowderMacroLogger.INSTANCE.resolveTextAlt(PowderMacroFeature.tunnelHeadingYaw);
                                String text9 = text7;
                                String text10 = text6;
                                NebulaChatLogger.logText(macroName2, "Nothing broke for " + text10 + " standing at " + text9 + ", giving up on " + text8);
                                self.dumpBedrockDiagnostics();
                                PowderMacroFeature.recordTurnHeadingWithDefaults(self, PowderMacroFeature.tunnelHeadingYaw, nowMs, 0L, 4, null);
                            }
                            PowderMacroFeature.stopTunnelMiningWithDefaults(self, false, 1, null);
                        } else if (!RotationController.INSTANCE.isRunning() && (PowderMacroFeature.lastMinedBlockPos != null || !self.isRotationDeltaLarge())) {
                            Double value10 = self.isAttackPauseActive() ? null : self.findTurnAngleAroundObstacle(vec);
                            boolean matched8 = self.isStrafeMiningActive() && matched5 && !flag && !self.isAttackPauseActive() && self.computeMaxStrafeAmplitude() > 0.0 && PowderMacroFeature.lastMinedBlockPos == null && value10 == null;
                            PowderMacroFeature.isStrafingRight = matched8;
                            boolean matched9 = matched8 || value10 != null;
                            double value11 = PowderMacroFeature.computeLateralOffsetWithDefaults(self, 0.0F, 1, null);
                            double value12 = value10 != null ? value10 : self.computeSignedStrafeEdge();
                            KeyMovementController.applyKeyStatesDefault(PowderMacroFeature.MOVEMENT_CONTROLLER, PowderMacroFeature.isCrouchingForTunnel, null, matched9 && value11 - value12 > 0.15, matched9 && value12 - value11 > 0.15, self.isAttackPauseActive(), matched5, null, 66, null);
                        } else {
                            PowderMacroFeature.isStrafingRight = false;
                            KeyMovementController.applyKeyStatesDefault(PowderMacroFeature.MOVEMENT_CONTROLLER, null, null, null, null, null, matched5, null, 95, null);
                        }
                    }
                }
            } else {
                NebulaChatLogger.logText(self.getMacroName(), "Unbreakable block " + PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, value6, 0, 1, null) + " blocks ahead along " + PowderMacroLogger.INSTANCE.resolveTextAlt(PowderMacroFeature.tunnelHeadingYaw) + ", turning away");
                self.dumpBedrockDiagnostics();
                PowderMacroFeature.recordTurnHeadingWithDefaults(self, PowderMacroFeature.tunnelHeadingYaw, nowMs, 0L, 4, null);
                PowderMacroFeature.stopTunnelMiningWithDefaults(self, false, 1, null);
            }
        }
    }

    static void onStart(PowderMacroFeature self, ClientTickEvent.Start start) {
        PowderTunnelScanner.INSTANCE.setHardstoneOnlyMode(self.getNuker());
        if (PowderMacroFeature.REFUEL_CHECK_COOLDOWN.hasElapsed(true)) {
            self.tickTunnelMining();
            PowderMacroFeature.stalledTicksCount = 0;
        }
        self.checkStalledMiningProgress();
        boolean isHandlingMenuScreen = self.isHandlingMenuScreen();
        if (isHandlingMenuScreen != PowderMacroFeature.isAwaitingHotmMenu) {
            PowderMacroFeature.isAwaitingHotmMenu = isHandlingMenuScreen;
            if (PowderMacroLogger.INSTANCE.isENABLED()) {
                String str = "Powder Macro";
                String text;
                if (!isHandlingMenuScreen) {
                    text = "Work resumed";
                } else {
                    label93: {
                        Screen screen = MinecraftAccessor.getInstance().gui.screen();
                        if (screen != null) {
                            Screen screen2 = screen;
                            text = "screen " + Reflection.getOrCreateKotlinClass(screen2.getClass()).getSimpleName();
                            if (text != null) {
                                break label93;
                            }
                        }
                        text = "server rotation holds the view";
                    }
                    text = "Work on hold: " + text;
                }
                NebulaChatLogger.logText(str, text);
            }
        }
        if (isHandlingMenuScreen) {
            self.updateRotationSamplerRegistration();
            self.shiftAllCooldowns(DurationKt.toDuration(50, DurationUnit.MILLISECONDS));
        } else if (self.shouldEscapeMagmaFields()) { self.warpOutOfMagmaFields(); } else {
            self.pruneChestCaches();
            self.updateRotationSamplerRegistration();
            if (CooldownTimer.hasElapsedWithDefaults(PowderMacroFeature.TICK_JITTER_COOLDOWN, false, 1, null)) {
                switch(self.getCurrentState()) {
                    case NONE:
                        self.tickPowderMacro();
                        break;
                    case MINING:
                        if (self.isHoldingMiningTool() || self.tryStartHotmUpgrade()) {
                            return;
                        }
                        if (PrimalFearHandlerFeature.INSTANCE.shouldFearHandlerNow()) {
                            PrimalFearHandlerFeature.INSTANCE.updateFearHandlerDirect();
                            return;
                        }
                        if (JerryHandlerFeature.INSTANCE.shouldJerryHandlerNow()) {
                            JerryHandlerFeature.INSTANCE.updateJerryHandlerNow();
                            return;
                        }
                        self.updateTunnelMovement();
                        if (self.getCurrentState() == PowderMacroFeature.PowderMacroState.MINING) { self.tickChestOpening(); }
                        break;
                    case DIGGING:
                        self.beginEscapeToOpenStone();
                        break;
                    case ESCAPING:
                        if (!self.isPendingTurnReady()) {
                            PowderTunnelScanner.MiningSpot miningSpot = PowderMacroFeature.activeEscapeSpot;
                            if (miningSpot != null) { self.walkToEscapeSpot(miningSpot); } else { self.applyPendingTurnAngle(); }
                        }
                        break;
                    case OPENING:
                        if (PowderLockPicker.INSTANCE.isRunning()) { self.checkLockpickTimeout(); } else { self.tickChestSearch(); }
                        break;
                    case KILLING:
                        self.tickCombatEngagement();
                    case RETURNING:
                    case REFUELING:
                    case UPGRADING_HOTM:
                        break;
                    default:
                        throw new NoWhenBranchMatchedException();
                }
            }
        }
    }

    static void onReceive(PowderMacroFeature self, ChatEvent.Receive receive) {
        String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (str.startsWith("You uncovered a treasure")) {
            if (!self.getOpenChests()) {
                if (PowderMacroLogger.INSTANCE.isENABLED()) {
                    String text = "Powder Macro";
                    NebulaChatLogger.logText(text, "Treasure chest uncovered, Open Chests is off");
                }
            } else if (!self.isMiningOrDigging()) {
                if (PowderMacroLogger.INSTANCE.isENABLED()) {
                    String text2 = "Powder Macro";
                    NebulaChatLogger.logText(text2, "Treasure chest uncovered while " + PowderMacroFeature.INSTANCE.getCurrentState() + ", finishing that first");
                }
            } else if (!PowderMacroFeature.DISCOVERED_CHESTS_CACHE.asMap().isEmpty()) { self.setMacroState(PowderMacroFeature.PowderMacroState.OPENING); } else {
                if (PowderMacroLogger.INSTANCE.isENABLED()) {
                    String text3 = "Powder Macro";
                    NebulaChatLogger.logText(text3, "Treasure chest uncovered, waiting for it to show up");
                }
            }
        } else {
            if (str.startsWith("A magical force surrounding this area prevents you") || Objects.equals(str, "You cannot mine this close to an entrance!")) {
                self.handleMacroError(str);
                return;
            }
            if (str.startsWith("CHEST LOCKPICKED")) { self.recordChestOpened(); } else {
                if (!self.getAutoRefuel() && AutoDrillRefuelTask.INSTANCE.canHandleLabel(str)) {
                    NebulaChatLogger.processTextSecondary(self.getMacroName(), "The drill is out of fuel. Refuel it or enable Auto Refuel.");
                    MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                    return;
                }
                if (Objects.equals(str, "You did not discover this treasure chest.")) { self.tryStartPendingLockpick(); } else if (Objects.equals(str, "You must pick the lock on this chest to open it!")) {
                    BlockPos pos = PowderMacroFeature.pendingLockpickChestPos;
                    if (PowderMacroFeature.pendingLockpickChestPos == null) {
                        pos = PowderMacroFeature.activeChestPos;
                    }
                    BlockPos pos2 = pos;
                    if (pos2 != null && PowderMacroFeature.CHEST_DISCOVERY_TIMES.remove(pos2) != null) {
                        PowderMacroFeature.DISCOVERED_CHESTS_CACHE.put(pos2, true);
                        if (self.isMiningOrDigging()) { self.setMacroState(PowderMacroFeature.PowderMacroState.OPENING); }
                    }
                    if (self.getCurrentState() == PowderMacroFeature.PowderMacroState.OPENING) {
                        if (pos2 != null) { self.beginOpeningChest(pos2); }
                    }
                }
            }
        }
    }

    static boolean shouldReverseStrafe(PowderMacroFeature self, double doubleVal, long longVal) {
        double value = Math.cos(PowderMacroFeature.swayPhaseRadians);
        if (!PowderMacroFeature.isStrafingRight || PowderMacroFeature.lastSampledPlayerPos != null || self.computeMaxStrafeAmplitude() < 0.15 || Math.abs(value) < 0.85) {
            PowderMacroFeature.lastSwayAdvanceMs = 0L;
            return false;
        } else if ((self.computeSignedStrafeEdge() - doubleVal) * Math.signum(value) <= 0.15) {
            return false;
        } else {
            if (PowderMacroFeature.lastSwayAdvanceMs == 0L) {
                PowderMacroFeature.lastSwayAdvanceMs = longVal;
            }
            return (double) (longVal - PowderMacroFeature.lastSwayAdvanceMs) / 1.0E9 < 1.0 + 2.0 * self.computeMaxStrafeAmplitude() / 0.8;
        }
    }

    static boolean shouldUseSimpleTunnelAim(PowderMacroFeature self) {
        if (!self.getNuker()) {
            return false;
        } else if (self.getCurrentState() != PowderMacroFeature.PowderMacroState.MINING && self.getCurrentState() != PowderMacroFeature.PowderMacroState.OPENING && self.getCurrentState() != PowderMacroFeature.PowderMacroState.DIGGING) {
            return false;
        } else if (self.isHandlingMenuScreen() || MinecraftAccessor.getInstance().gui.screen() != null) {
            return false;
        } else if (PrimalFearHandlerFeature.INSTANCE.getFightingPrimal() == null && JerryHandlerFeature.INSTANCE.getKillingJerry() == null) {
            return (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == self.getDrillSlot().intValue() - 1 && !HotbarSwapManager.INSTANCE.isState() && !DungeonSwapQueue.INSTANCE.isEntry()) && (!MinecraftAccessor.getInstance().options.keyAttack.isDown());
        } else {
            return false;
        }
    }

    static void selectMiningToolSlot(PowderMacroFeature self) {
        int idx = self.getDrillSlot().intValue() - 1;
        if (DungeonSwapQueue.INSTANCE.isEntry() && DungeonSwapQueue.INSTANCE.getPendingQueue() == idx) {
            PowderMacroFeature.lastHotmCheckMs = System.currentTimeMillis();
        } else {
            if (PowderMacroLogger.INSTANCE.isENABLED()) {
                String str = "Powder Macro";
                NebulaChatLogger.logText(str, "Swapping to the drill (slot " + PowderMacroFeature.INSTANCE.getDrillSlot().intValue() + ", holding slot " + (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() + 1) + ")");
            }
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, self.getDrillSlot().intValue() - 1, false, null, 6, null);
            PowderMacroFeature.lastHotmCheckMs = System.currentTimeMillis();
        }
    }

    static void startTunnelHeadingWithDefaults(PowderMacroFeature powderMacroFeature, double doubleVal, int idx, boolean flag, boolean flag2, int index, Object obj) {
        if ((index & 2) != 0) {
            idx = 0;
        }
        if ((index & 4) != 0) {
            flag = false;
        }
        if ((index & 8) != 0) {
            flag2 = false;
        }
        powderMacroFeature.startTunnelHeading(doubleVal, idx, flag, flag2);
    }

    static void onDigObstructionAimReached(BlockPos pos) {
        if (PowderMacroFeature.INSTANCE.getCurrentState() == PowderMacroFeature.PowderMacroState.DIGGING) {
            String macroName2 = PowderMacroFeature.INSTANCE.getMacroName();
            String str = PowderMacroLogger.INSTANCE.resolveTextEntry(pos);
            String text = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, MinecraftAccessor.getPlayer().getY(), 0, 1, null);
            String crosshairBlockLabel = PowderMacroFeature.INSTANCE.getCrosshairBlockLabel();
            String text2 = text;
            String text3 = str;
            NebulaChatLogger.logText(macroName2, "Can't aim at the floor " + text3 + " (y " + text2 + ", crosshair " + crosshairBlockLabel + "), walking away");
            PowderMacroFeature.INSTANCE.releaseMiningControls(true);
        }
    }

    static Unit onAreaWarpFailed(CrystalHollowsRegion crystalHollowsRegion) {
        PowderMacroFeature.warpRetryCount++;
        if (PowderMacroFeature.warpRetryCount < 3) {
            NebulaChatLogger.processTextPrimary(PowderMacroFeature.INSTANCE.getMacroName(), "Couldn't walk out of the Nucleus to " + crystalHollowsRegion + ", retrying");
            PowderMacroFeature.BIOME_RECHECK_COOLDOWN.reset();
            PowderMacroFeature.INSTANCE.setMacroState(PowderMacroFeature.PowderMacroState.NONE);
        } else {
            NebulaChatLogger.processTextSecondary(PowderMacroFeature.INSTANCE.getMacroName(), "Couldn't walk out of the Nucleus to " + crystalHollowsRegion);
            PowderMacroFeature.INSTANCE.initializeTunnelDirection(null);
        }
        return Unit.INSTANCE;
    }

    static Rotation advanceSwayRotation(PowderMacroFeature self, Rotation rotation) {
        double value = PowderMacroFeature.activeSwayOmega > 0.0 ? PowderMacroFeature.activeSwayOmega : (Math.PI * 2) / RangesKt.coerceAtLeast(self.getSweepTime().doubleValue(), 0.1);
        double value2 = 0.001;
        Rotation rotation2 = PowderMacroFeature.computeTunnelAnglesWithDefaults(self, 0.0, 0.0, 2, null);
        Rotation rotation3 = self.computeTunnelAngles(0.0, value2);
        double value3 = (double) rotation.getYaw() - (double) Rotation.COMPANION.resolveFactorAlt(rotation3.getYaw() - rotation2.getYaw()) * value / value2;
        double value4 = (double) rotation.getPitch() - (double) (rotation3.getPitch() - rotation2.getPitch()) * value / value2;
        double value5 = Math.hypot(value3, value4);
        double value6 = ((Number) self.computeSwayOscillation().getFirst()).doubleValue();
        double value7 = value5 > value6 ? value6 / value5 : 1.0;
        return new Rotation((float) (value3 * value7), (float) (value4 * value7));
    }

    static void releaseAttackAndClearLock(PowderMacroFeature self) {
        PowderMacroFeature.activeLockParticlePos = null;
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        PowderLockPicker.INSTANCE.stopIfRunning();
        self.cancelActiveRotation();
        RotationController.INSTANCE.stopIfRunning();
        PowderMacroFeature.lastOpenedChestPos = null;
        PowderMacroFeature.activeChestPos = null;
        PowderMacroFeature.walkingToChestPos = null;
    }

    static void checkWorldCacheSync(PowderMacroFeature self) {
        if (PathfindingMapCache.INSTANCE.isActive() && CooldownTimer.hasElapsedWithDefaults(PowderMacroFeature.BIOME_RECHECK_COOLDOWN, false, 1, null)) {
            CrystalHollowsRegion crystalHollowsRegion = (CrystalHollowsRegion) CrystalHollowsRegion.getEntries().get(self.getSelectedArea());
            NebulaChatLogger.processText(self.getMacroName(), "Starting in the Nucleus, walking out to " + crystalHollowsRegion);
            PowderMacroFeature.currentBiomeArea = crystalHollowsRegion;
            self.setMacroState(PowderMacroFeature.PowderMacroState.RETURNING);
            String str = "Powder Nucleus Exit (" + crystalHollowsRegion + ")";
            WalkWaypoint[] walkWaypoints = new WalkWaypoint[] { new WalkWaypoint(crystalHollowsRegion.getBlockPos()), new WalkWaypoint(crystalHollowsRegion.getBlockPosPrimary()) };
            self.runReturnRoute(new SimpleRoute(str, CollectionsKt.listOf(walkWaypoints)), false, ((kotlin.jvm.functions.Function0) () -> PowderMacroFeature.onAreaWarpFailed(crystalHollowsRegion)));
        }
    }

    static void beginOpeningChest(PowderMacroFeature self, BlockPos pos) {
        PowderMacroFeature.hasActiveLockParticle = false;
        PowderMacroFeature.activeLockParticlePos = null;
        if (!Objects.equals(PowderMacroFeature.lastChestStandPos, pos)) {
            PowderMacroFeature.lastChestStandPos = pos;
            PowderMacroFeature.LOCKPICK_TIMEOUT_COOLDOWN.reset();
        }
        self.selectCombatWeaponSlot();
        PowderLockPicker.INSTANCE.startOrUpdateSettings(pos, new LockPickSettings(self.getChestRotationMultiplier().doubleValue(), self.getShouldCrouch(), ((Runnable) () -> PowderMacroFeature.onChestClickedCallback(pos)), ((Runnable) () -> PowderMacroFeature.reclickLockedChest(pos)), ((Runnable) () -> PowderMacroFeature.onChestLocksUnreachable(pos))));
    }

    static void onEscapeSpotReached(PowderMacroFeature self, PowderTunnelScanner.MiningSpot miningSpot) {
        NebulaChatLogger.logText(self.getMacroName(), "Reached " + PowderMacroLogger.INSTANCE.resolveVarGetY(miningSpot.getFeet()) + ", digging down 5 blocks to " + miningSpot.getTunnel());
        PowderMacroFeature.pendingTurnAngle = null;
        PowderMacroFeature.activeEscapeSpot = null;
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        self.stopAllMovementAndMining();
        PowderMacroFeature.tunnelHeadingYaw = miningSpot.getTunnel().getYaw();
        PowderMacroFeature.lookAheadHeadingYaw = miningSpot.getTunnel().getYaw();
        self.resetElevationBaseline();
    }

    static String formatMovementDebugState(String str, boolean flag) {
        String text = flag ? "crouched" : "standing";
        String text2 = PowderMacroFeature.INSTANCE.isStrafeMiningActive() ? "strafing" : "straight";
        String text3 = KotlinStdlib.durationToString(PowderMacroFeature.ACTION_STEP_COOLDOWN.getRemainingDuration());
        String crosshairBlockLabel = PowderMacroFeature.INSTANCE.getCrosshairBlockLabel();
        String text4 = text3;
        String text5 = text2;
        String text6 = text;
        return "Sweep mode: " + str + ", " + text6 + ", " + text5 + ", grace " + text4 + ", crosshair " + crosshairBlockLabel;
    }

    static void dumpBedrockDiagnostics(PowderMacroFeature self) {
        if (PowderMacroLogger.INSTANCE.isENABLED()) {
            for (String str : ((Iterable<java.lang.String>)(PowderTunnelScanner.INSTANCE.renderTunnelAsciiPreview(PowderTunnelScanner.INSTANCE.yawToHorizontalDirection(PowderMacroFeature.tunnelHeadingYaw), self.getEffectiveTunnelWidth(), PowderMacroFeature.tunnelOriginPos)))) {
                if (PowderMacroLogger.INSTANCE.isENABLED()) {
                    String text = "Powder Macro";
                    NebulaChatLogger.logText(text, str);
                }
            }
        }
    }

    static double computeRotationSpeed(PowderMacroFeature self) {
        double effectiveMiningReach = self.getEffectiveMiningReach();
        double value = RotationController.invokeWithDefaultsAlt(RotationController.INSTANCE, 2.0 * effectiveMiningReach, 1.0, 0.0, 4, null);
        if (value <= 0.0) {
            return 0.6;
        } else {
            double value2 = self.getSweepTime().doubleValue() / 2.0 / value;
            return RangesKt.coerceIn(value2 * value2, 0.05, 0.6);
        }
    }

    static String formatChestDistanceLog(BlockPos pos, Double doubleVal) {
        String str = PowderMacroLogger.INSTANCE.resolveTextEntry(pos);
        String text = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, MinecraftAccessor.getPlayer().getY(), 0, 1, null);
        double value = doubleVal;
        String text2 = text;
        String text3 = str;
        String text4 = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, value - (double) 5, 0, 1, null);
        String crosshairBlockLabel = PowderMacroFeature.INSTANCE.getCrosshairBlockLabel();
        return "Digging " + text3 + " (y " + text2 + ", dig ends at " + text4 + ", crosshair " + crosshairBlockLabel + ")";
    }

    static Double distanceFromHeadingAnchor(PowderMacroFeature self) {
        if (PowderMacroFeature.headingAnchorPos == null) {
            return null;
        } else {
            Vec3 vec = PowderMacroFeature.headingAnchorPos;
            Vec3 vec2 = MinecraftAccessor.getPlayer().position();
            Vec3 vec3 = PowderTunnelScanner.INSTANCE.yawToHorizontalDirection(PowderMacroFeature.tunnelHeadingYaw);
            return (vec2.x - vec.x) * vec3.x + (vec2.z - vec.z) * vec3.z;
        }
    }

    static void selectCombatWeaponSlot(PowderMacroFeature self) {
        int idx = self.getJasperSlot().intValue() - 1;
        if (self.getJasperSwap() && HotbarSwapManager.INSTANCE.getCount() != idx) {
            if (PowderMacroLogger.INSTANCE.isENABLED()) {
                String str = "Powder Macro";
                NebulaChatLogger.logText(str, "Swapping to the jasper drill (slot " + (idx + 1) + ")");
            }
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, null, 6, null);
        }
    }

    static void startEscapeWithDefaults(PowderMacroFeature powderMacroFeature, PowderTunnelScanner.MiningSpot miningSpot, Double doubleVal, boolean flag, int idx, Object obj) {
        if ((idx & 2) != 0) {
            doubleVal = null;
        }
        if ((idx & 4) != 0) {
            flag = true;
        }
        powderMacroFeature.navigateToEscapeSpot(miningSpot, doubleVal, flag);
    }

    static boolean isCrosshairOnSolidBlock(PowderMacroFeature self) {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if (!(hitResult instanceof BlockHitResult)) {
            return false;
        } else {
            BlockHitResult blockHitResult = (hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null);
            return !(blockHitResult.getType() != Type.BLOCK) && (PowderTunnelScanner.INSTANCE.isMineableBlock(WorldUtils.getBlockStateOrCached(blockHitResult.getBlockPos())));
        }
    }

    static void tickCombatEngagement(PowderMacroFeature self) {
        EntityCombatTarget entityCombatTarget = PowderMacroFeature.activeMobTarget;
        if (entityCombatTarget == null || !entityCombatTarget.getTargetEntity().isAlive() || !MobHeadTextureUtil.matchesEntityAlt(entityCombatTarget.getTargetEntity())) { self.exitCombatAndResume(); } else if (CooldownTimer.hasElapsedWithDefaults(PowderMacroFeature.COMBAT_TIMEOUT_COOLDOWN, false, 1, null)) {
            NebulaChatLogger.logText(self.getMacroName(), "Couldn't kill " + entityCombatTarget.getTargetEntity().getName().getString() + " in time, leaving it");
            self.exitCombatAndResume();
        } else if (!HotbarSwapManager.INSTANCE.isState()) {
            FireVeilController.INSTANCE.updateFB(entityCombatTarget, new FireVeilController.CombatSettings(PowderMacroFeature.COMBAT_HANDLER, self.getShouldCrouch(), new RotationSettings(0.0, true, false, null, null, null, null, 125, null), ((Runnable) PowderMacroFeature::onCombatTargetLost), ((Runnable) PowderMacroFeature::onCombatTimedOut), ((Runnable) PowderMacroFeature::finishCombatAndResume), ((Runnable) PowderMacroFeature::onCombatMobKilled)));
        }
    }

    static void releaseMiningControls(PowderMacroFeature self, boolean flag) {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        PowderMacroFeature.lastEvaluatedBlock = null;
        self.setMacroState(PowderMacroFeature.PowderMacroState.MINING);
        if (flag) { self.stopTunnelMining(false); } else {
            PowderMacroFeature.startTunnelHeadingWithDefaults(self, PowderMacroFeature.tunnelHeadingYaw, 0, true, false, 10, null);
        }
        PowderMacroFeature.TICK_JITTER_COOLDOWN.reset();
    }

    static PowderTunnelScanner.TunnelCandidate findBestTurnWithDefaults(PowderMacroFeature powderMacroFeature, BlockPos pos, Double doubleVal, int idx, Object obj) {
        if ((idx & 1) != 0) {
            pos = MinecraftAccessor.getPlayer().blockPosition();
        }
        if ((idx & 2) != 0) {
            doubleVal = null;
        }
        return powderMacroFeature.findBestTunnelTurn(pos, doubleVal);
    }

    static void rotateToBlockWithDefaults(PowderMacroFeature powderMacroFeature, BlockPos pos, double doubleVal, Runnable task, int idx, Object obj) {
        if ((idx & 2) != 0) {
            doubleVal = powderMacroFeature.computeRotationSpeed();
        }
        if ((idx & 4) != 0) {
            task = null;
        }
        powderMacroFeature.rotateToBlock(pos, doubleVal, task);
    }

    static void resumeMiningOrOpenNextChest(PowderMacroFeature self, boolean flag) {
        if (!PowderMacroFeature.DISCOVERED_CHESTS_CACHE.asMap().isEmpty()) {
            NebulaChatLogger.logText(self.getMacroName(), "More treasure chests cached, opening the next one");
            self.setMacroState(PowderMacroFeature.PowderMacroState.OPENING);
        } else if (flag) { self.resetTunnelMiningState(true); } else if (!self.isChestOpenTimedOut()) {
            PowderMacroFeature.resetTunnelStateWithDefaults(self, false, 1, null);
        }
    }

    static void onReceiveAlt(PowderMacroFeature self, PacketEvent.Receive receive) {
        Packet packet = receive.getPacket();
        if (packet instanceof ClientboundHurtAnimationPacket) {
            ClientboundHurtAnimationPacket clientboundHurtAnimationPacket = (packet instanceof ClientboundHurtAnimationPacket ? (ClientboundHurtAnimationPacket) packet : null);
            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> PowderMacroFeature.onPlayerHurtPacket(clientboundHurtAnimationPacket)));
        }
    }

    static void onEscapeWalkCompleted(PowderTunnelScanner.MiningSpot miningSpot) {
        if (PowderMacroFeature.INSTANCE.getCurrentState() == PowderMacroFeature.PowderMacroState.ESCAPING && Objects.equals(PowderMacroFeature.activeEscapeSpot, miningSpot)) {
            if (miningSpot.isDig()) { PowderMacroFeature.INSTANCE.onEscapeSpotReached(miningSpot); } else {
                NebulaChatLogger.logText(PowderMacroFeature.INSTANCE.getMacroName(), "Reached " + PowderMacroLogger.INSTANCE.resolveVarGetY(miningSpot.getFeet()) + ", mining from here");
                PowderMacroFeature.INSTANCE.initializeTunnelDirection(miningSpot.getTunnel().getYaw());
            }
        }
    }

    static boolean isPointWithinTargetBiome(PowderMacroFeature self, Vec3 vec, double doubleVal) {
        if (PowderMacroFeature.currentBiomeArea != null) {
            AreaBounds areaBounds = PowderMacroFeature.currentBiomeArea.getAreaBounds();
            if (areaBounds != null) { return areaBounds.contains(vec, doubleVal) && !CrystalHollowsRegion.Companion.canHandleVec(vec, doubleVal); }
        }
        return true && !CrystalHollowsRegion.Companion.canHandleVec(vec, doubleVal);
    }

    static double computeLateralLaneOffset(PowderMacroFeature self, float floatVal) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 vec = PowderTunnelScanner.INSTANCE.yawToHorizontalDirection(PowderMacroFeature.tunnelHeadingYaw);
        double value = Mth.lerp((double) floatVal, player.xo, player.getX());
        double value2 = Mth.lerp((double) floatVal, player.zo, player.getZ());
        return self.computeLateralDistanceFromLane(value, value2, vec);
    }

    static void startWalkToPoint(PowderMacroFeature self, Vec3 vec, double doubleVal, PathfindingEngine.Settings settings) {
        self.stopAllMovementAndMining();
        self.cancelActiveRotation();
        boolean flag = MinecraftAccessor.getPlayer().position().distanceTo(vec) <= doubleVal;
        WalkSettings walkSettings = !self.getShouldCrouch() ? new WalkSettings(null, false, null, false, false, false, null, null, false, 0.0, null, 2047, null) : new WalkSettings(flag ? PathfindingEngine.SneakPolicy.ALWAYS : PathfindingEngine.SneakPolicy.NEAR_END, doubleVal);
        PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromVec3(vec), new PathTravelModes(false, false, false, false, false, false, 63, null), PathfindingEngine.Settings.copyWithDefaults(settings, null, null, null, 0.0, null, null, 0.0, false, 0L, walkSettings, null, null, null, null, null, null, false, 130559, null), null, 8, null);
    }

    static void setAttackKeyHeld(PowderMacroFeature self, boolean flag) {
        if (flag) {
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
        } else {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        }
    }

    static void resumeMiningWithDefaults(PowderMacroFeature powderMacroFeature, boolean flag, int idx, Object obj) {
        if ((idx & 1) != 0) {
            flag = false;
        }
        powderMacroFeature.resumeMiningOrOpenNextChest(flag);
    }

    static void recordTurnHeadingWithDefaults(PowderMacroFeature powderMacroFeature, double doubleVal, long longVal, long longVal2, int idx, Object obj) {
        if ((idx & 4) != 0) {
            longVal2 = 60000L;
        }
        powderMacroFeature.recordTurnHeading(doubleVal, longVal, longVal2);
    }

    static boolean isPointInBiomeWithDefaults(PowderMacroFeature powderMacroFeature, Vec3 vec, double doubleVal, int idx, Object obj) {
        if ((idx & 2) != 0) {
            doubleVal = powderMacroFeature.getBoundaryMargin().doubleValue();
        }
        return powderMacroFeature.isPointWithinTargetBiome(vec, doubleVal);
    }

    static void aimAtChestPoint(PowderMacroFeature self, BlockPos pos, Vec3 vec) {
        PowderMacroFeature.hasActiveLockParticle = false;
        PowderMacroFeature.activeLockParticlePos = null;
        PowderMacroFeature.currentChestAimPoint = vec;
        PowderMacroFeature.activeRotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new BlockAim(pos, vec, MinecraftAccessor.getPlayer().blockInteractionRange()), new AimSettings(self.getChestRotationMultiplier().doubleValue(), false, ((Runnable) () -> PowderMacroFeature.onChestAimReached(pos)), ((Runnable) () -> PowderMacroFeature.onLockAimReached(pos))), false, 4, null);
    }

    static WarpRoute createAreaReturnRoute(PowderMacroFeature self, CrystalHollowsRegion crystalHollowsRegion) {
        String str = "Powder Return (" + crystalHollowsRegion + ")";
        SkyBlockProfileTracker.Stage CRYSTAL_HOLLOWS = SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS;
        RouteWaypoint[] routeWaypoints = new RouteWaypoint[] { new WaitForPositionWaypoint(CrystalHollowsRegion.Companion.getBlockPos(), 3.0, DurationKt.toDuration(10, DurationUnit.SECONDS)), new WalkWaypoint(crystalHollowsRegion.getBlockPos()), new WalkWaypoint(crystalHollowsRegion.getBlockPosPrimary()) };
        return new WarpRoute(str, "nucleus", CRYSTAL_HOLLOWS, CollectionsKt.listOf(routeWaypoints));
    }

    static void runReturnRoute(PowderMacroFeature self, NamedSettingOption namedSettingOption, boolean flag, Function0 action) {
        RouteExecutor.INSTANCE.processTarget();
        Runnable task = PowderMacroFeature::resumeEscapeAfterReturn;
        Runnable task2 = () -> PowderMacroFeature.runIfReturning(action);
        RouteExecutor.INSTANCE.processTarget(namedSettingOption, new RouteExecutor.RouteExecutorSettings(false, flag, task, task2));
    }

    static void incrementChestRetryWithDefaults(PowderMacroFeature powderMacroFeature, BlockPos pos, boolean flag, int idx, Object obj) {
        if ((idx & 2) != 0) {
            flag = true;
        }
        powderMacroFeature.incrementChestRetry(pos, flag);
    }

    static void exitCombatAndResume(PowderMacroFeature self) {
        PowderMacroFeature.activeMobTarget = null;
        FireVeilController.INSTANCE.stopIfRunning();
        self.selectMiningToolSlot();
        PowderMacroFeature.resumeMiningWithDefaults(self, false, 1, null);
    }

    static void resetTunnelStateWithDefaults(PowderMacroFeature powderMacroFeature, boolean flag, int idx, Object obj) {
        if ((idx & 1) != 0) {
            flag = false;
        }
        powderMacroFeature.resetTunnelMiningState(flag);
    }

    static void resetElevationBaseline(PowderMacroFeature self) {
        PowderMacroFeature.lastStepY = MinecraftAccessor.getPlayer().getY();
        PowderMacroFeature.ELEVATION_DRIFT_COOLDOWN.reset();
        PowderMacroFeature.ACTION_STEP_COOLDOWN.reset();
        self.setMacroState(PowderMacroFeature.PowderMacroState.DIGGING);
    }

    static double computeLateralOffsetWithDefaults(PowderMacroFeature powderMacroFeature, float floatVal, int idx, Object obj) {
        if ((idx & 1) != 0) {
            floatVal = 1.0F;
        }
        return powderMacroFeature.computeLateralLaneOffset(floatVal);
    }

    static void stopTunnelMiningWithDefaults(PowderMacroFeature powderMacroFeature, boolean flag, int idx, Object obj) {
        if ((idx & 1) != 0) {
            flag = true;
        }
        powderMacroFeature.stopTunnelMining(flag);
    }

    static Rotation computeTunnelAnglesWithDefaults(PowderMacroFeature powderMacroFeature, double doubleVal, double doubleVal2, int idx, Object obj) {
        if ((idx & 2) != 0) {
            doubleVal2 = 0.0;
        }
        return powderMacroFeature.computeTunnelAngles(doubleVal, doubleVal2);
    }
}
