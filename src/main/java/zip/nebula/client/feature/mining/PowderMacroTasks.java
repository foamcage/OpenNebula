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
final class PowderMacroTasks {
    private PowderMacroTasks() {}

    static void tickTunnelMining(PowderMacroFeature self) {
        String str = null;
        int idx = 0;
        String text = null;
        int index = 0;
        String text2 = null;
        String text3 = null;
        if (PowderMacroLogger.INSTANCE.isENABLED()) {
            String text4 = "Powder Macro";
            LocalPlayer player = MinecraftAccessor.getPlayer();
            Vec3 vec = player.position();
            List list = new ArrayList();
            Collection collection = list;
            PowderMacroFeature.PowderMacroState currentState = PowderMacroFeature.INSTANCE.getCurrentState();
            String text5 = PowderLockPicker.INSTANCE.isRunning() ? " (picking locks)" : "";
            PowderMacroFeature.PowderMacroState powderMacroState = currentState;
            collection.add("state " + powderMacroState + text5);
            collection = list;
            String text6 = PowderMacroLogger.INSTANCE.resolveText(vec);
            String text7 = PowderMacroLogger.INSTANCE.resolveTextExtra(player.getXRot());
            String text8 = PowderMacroLogger.INSTANCE.resolveTextExtra(player.getYRot());
            String text9 = text6;
            collection.add("pos " + text9 + " yaw " + text8 + " pitch " + text7);
            Collection collection2 = list;
            Object obj = PowderMacroFeature.currentBiomeArea;
            if (PowderMacroFeature.currentBiomeArea == null) {
                obj = "none";
            }
            boolean isPointInBiomeWithDefaults = PowderMacroFeature.isPointInBiomeWithDefaults(PowderMacroFeature.INSTANCE, vec, 0.0, 2, null);
            String deferred_text = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
            boolean flag = isPointInBiomeWithDefaults;
            Object item = obj;
            collection2.add("area " + item + " inside " + flag + " scoreboard \"" + deferred_text + "\"");
            collection2 = list;
            obj = RotationController.INSTANCE.isStateSecondary() ? "locked by server" : (RotationController.INSTANCE.isRunning() ? "running" : "idle");
            String text10;
            if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                Vec3 position = PathfindingEngine.INSTANCE.getPosition();
                text10 = "to " + (position != null ? PowderMacroLogger.INSTANCE.resolveText(position) : null);
            } else {
                text10 = "idle";
            }
            String text11 = HotbarSwapManager.INSTANCE.isState() ? "pending" : "idle";
            int index2 = player.getInventory().getSelectedSlot() + 1;
            String text12 = text11;
            String text13 = text10;
            String text14 = (String) obj;
            collection2.add("rotation " + text14 + ", path " + text13 + ", swap " + text12 + ", slot " + index2);
            collection2 = list;
            obj = PowderMacroFeature.INSTANCE.formatPressedKeys();
            boolean isCrouching = player.isCrouching();
            text11 = MinecraftAccessor.getInstance().options.keyAttack.isDown() ? "held" : "released";
            MultiPlayerGameMode gameMode = MinecraftAccessor.getInstance().gameMode;
            Boolean boolVal = gameMode != null ? gameMode.isDestroying() : null;
            String crosshairBlockLabel = PowderMacroFeature.INSTANCE.getCrosshairBlockLabel();
            Boolean boolVal2 = boolVal;
            String text15 = text11;
            boolean matched = isCrouching;
            String text16 = (String) obj;
            collection2.add("keys " + text16 + " (crouching " + matched + "), attack " + text15 + ", destroying " + boolVal2 + ", crosshair " + crosshairBlockLabel);
            collection2 = list;
            String text17 = PowderMacroFeature.lastDebugSummary;
            if (PowderMacroFeature.lastDebugSummary == null) {
                text17 = "none";
            }
            collection2.add("broke " + PowderMacroFeature.stalledTicksCount + " blocks (last " + text17 + ")");
            collection2 = list;
            collection2.add(switch(PowderMacroFeature.INSTANCE.getCurrentState()) {
                case NONE ->
                    "decision delay " + KotlinStdlib.durationToString(PowderMacroFeature.TICK_JITTER_COOLDOWN.getRemainingDuration());
                case MINING ->
                    {
                        String text18;
                        String text19;
                        boolean matched2;
                        String text20;
                        String text21;
                        label232: {
                            obj = PowderMacroLogger.INSTANCE.resolveTextAlt(PowderMacroFeature.tunnelHeadingYaw);
                            str = PowderMacroLogger.INSTANCE.resolveTextAlt(PowderMacroFeature.lookAheadHeadingYaw);
                            idx = PowderMacroFeature.EXPLORED_SECTOR_KEYS.size();
                            text = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, PowderMacroFeature.currentLookYaw, 0, 1, null);
                            text18 = PowderMacroLogger.INSTANCE.resolveText(PowderMacroFeature.computeLateralOffsetWithDefaults(PowderMacroFeature.INSTANCE, 0.0F, 1, null), 2);
                            text19 = PowderMacroFeature.isStrafingRight ? " swaying" : "";
                            matched2 = PowderMacroFeature.INSTANCE.hasExcessActionCooldown();
                            text20 = PowderMacroFeature.isCrouchingForTunnel ? "walking" : "standing";
                            if (PowderMacroFeature.measuredMiningReach != null) {
                                double value = PowderMacroFeature.measuredMiningReach.doubleValue();
                                String text22 = text20;
                                boolean matched3 = matched2;
                                String text23 = text19;
                                String text24 = text18;
                                String text25 = text;
                                int index3 = idx;
                                String text26 = str;
                                String text27 = (String) obj;
                                String text28 = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, value, 0, 1, null) + " blocks out";
                                obj = text27;
                                str = text26;
                                idx = index3;
                                text = text25;
                                text18 = text24;
                                text19 = text23;
                                matched2 = matched3;
                                text20 = text22;
                                text21 = text28;
                                if (text28 != null) {
                                    break label232;
                                }
                            }
                            text21 = "nothing in reach";
                        }
                        String text29;
                        String text30;
                        label227: {
                            text29 = KotlinStdlib.durationToString(PowderMacroFeature.ACTION_STEP_COOLDOWN.getRemainingDuration());
                            Double value2 = PowderMacroFeature.INSTANCE.distanceFromHeadingAnchor();
                            if (value2 != null) {
                                double value3 = value2.doubleValue();
                                String text31 = text29;
                                String text32 = text21;
                                String text33 = text20;
                                boolean matched4 = matched2;
                                String text34 = text19;
                                String text35 = text18;
                                String text36 = text;
                                int index4 = idx;
                                String text37 = str;
                                String text38 = (String) obj;
                                String text39 = "moved " + PowderMacroLogger.INSTANCE.resolveText(value3, 2) + ", timer " + KotlinStdlib.durationToString(PowderMacroFeature.HEADING_ANCHOR_COOLDOWN.getRemainingDuration());
                                obj = text38;
                                str = text37;
                                idx = index4;
                                text = text36;
                                text18 = text35;
                                text19 = text34;
                                matched2 = matched4;
                                text20 = text33;
                                text21 = text32;
                                text29 = text31;
                                text30 = text39;
                                if (text39 != null) {
                                    break label227;
                                }
                            }
                            text30 = "no anchor";
                        }
                        int index5;
                        String text40;
                        String text41;
                        label221: {
                            index5 = PowderMacroFeature.consecutiveObstructions;
                            text40 = PowderMacroFeature.needsWallTurn ? ", edge transit" : "";
                            if (PowderMacroFeature.anchorBaseY != null) {
                                double value4 = PowderMacroFeature.anchorBaseY.doubleValue();
                                String text42 = text40;
                                int index6 = index5;
                                String text43 = text30;
                                String text44 = text29;
                                String text45 = text21;
                                String text46 = text20;
                                boolean matched5 = matched2;
                                String text47 = text19;
                                String text48 = text18;
                                String text49 = text;
                                int index7 = idx;
                                String text50 = str;
                                String text51 = (String) obj;
                                String text52 = ", steering to " + PowderMacroLogger.INSTANCE.resolveTextAlt(value4);
                                obj = text51;
                                str = text50;
                                idx = index7;
                                text = text49;
                                text18 = text48;
                                text19 = text47;
                                matched2 = matched5;
                                text20 = text46;
                                text21 = text45;
                                text29 = text44;
                                text30 = text43;
                                index5 = index6;
                                text40 = text42;
                                text41 = text52;
                                if (text52 != null) {
                                    break label221;
                                }
                            }
                            text41 = "";
                        }
                        String text53 = text41;
                        String text54 = text40;
                        int index8 = index5;
                        String text55 = text30;
                        String text56 = text29;
                        String text57 = text21;
                        String text58 = text20;
                        boolean matched6 = matched2;
                        String text59 = text19;
                        String text60 = text18;
                        String text61 = text;
                        int index9 = idx;
                        String text62 = str;
                        String text63 = (String) obj;
                        yield "sweep " + text63 + " travelling " + text62 + " (" + index9 + " mined columns) aiming " + text61 + " blocks each side, body " + text60 + " off the line" + text59 + ", transit " + matched6 + ", " + text58 + ", face " + text57 + ", progress grace " + text56 + ", stuck " + text55 + ", retries " + index8 + text54 + text53;
                    }
                case DIGGING ->
                    {
                        obj = PowderMacroFeature.lastStepY != null ? PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, PowderMacroFeature.lastStepY, 0, 1, null) : null;
                        String text64;
                        if (PowderMacroFeature.lastStepY != null) {
                            double value5 = PowderMacroFeature.lastStepY.doubleValue();
                            String text65 = (String) obj;
                            text64 = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, value5 - (double) 5, 0, 1, null);
                            obj = text65;
                        } else {
                            text64 = null;
                        }
                        String text66 = KotlinStdlib.durationToString(PowderMacroFeature.ELEVATION_DRIFT_COOLDOWN.getRemainingDuration());
                        String text67 = text64;
                        String text68 = (String) obj;
                        yield "dig from y " + text68 + " to " + text67 + ", timeout " + text66;
                    }
                case ESCAPING ->
                    {
                        label216: {
                            if (PowderMacroFeature.activeEscapeSpot != null) {
                                PowderTunnelScanner.MiningSpot miningSpot = PowderMacroFeature.activeEscapeSpot;
                                obj = "walking to " + PowderMacroLogger.INSTANCE.resolveVarGetY(miningSpot.getFeet());
                                if (obj != null) {
                                    break label216;
                                }
                            }
                            obj = "without a spot";
                        }
                        label211: {
                            index = PowderMacroFeature.escapeAttemptCount;
                            if (PowderMacroFeature.pendingTurnFallbackAngle != null) {
                                text11 = PowderMacroLogger.INSTANCE.resolveTextAlt(PowderMacroFeature.pendingTurnFallbackAngle);
                                if (text11 != null) {
                                    break label211;
                                }
                            }
                            text11 = "none";
                        }
                        String text69 = KotlinStdlib.durationToString(PowderMacroFeature.HOTM_UPGRADE_COOLDOWN.getRemainingDuration());
                        String text70 = text11;
                        int index10 = index;
                        String text71 = (String) obj;
                        yield "escape " + text71 + ", spot tries " + index10 + ", back " + text70 + ", timeout " + text69;
                    }
                case OPENING ->
                    {
                        CharSequence formatted = KotlinStdlib.joinToString(PowderMacroFeature.DISCOVERED_CHESTS_CACHE.asMap().keySet(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) pos -> PowderMacroFeature.formatChestPosShort((BlockPos) pos)), 31);
                        if (formatted.length() == 0) {
                            obj = "none";
                        } else {
                            obj = formatted;
                        }
                        label205: {
                            if (PowderMacroFeature.activeChestPos != null) {
                                text2 = PowderMacroLogger.INSTANCE.resolveVarGetY(PowderMacroFeature.activeChestPos);
                                if (text2 != null) {
                                    break label205;
                                }
                            }
                            text2 = "none";
                        }
                        label200: {
                            if (PowderMacroFeature.lastOpenedChestPos != null) {
                                text11 = PowderMacroLogger.INSTANCE.resolveVarGetY(PowderMacroFeature.lastOpenedChestPos);
                                if (text11 != null) {
                                    break label200;
                                }
                            }
                            text11 = "none";
                        }
                        String text72;
                        String text73;
                        label194: {
                            text3 = KotlinStdlib.durationToString(PowderMacroFeature.CHEST_APPROACH_COOLDOWN.getRemainingDuration());
                            text73 = PowderMacroFeature.hasActiveLockParticle ? "running" : "stopped";
                            if (PowderMacroFeature.activeLockParticlePos != null) {
                                Vec3 second = (Vec3) PowderMacroFeature.activeLockParticlePos.getSecond();
                                if (second != null) {
                                    text72 = PowderMacroLogger.INSTANCE.resolveText(second);
                                    if (text72 != null) {
                                        break label194;
                                    }
                                }
                            }
                            text72 = "none";
                        }
                        formatted = KotlinStdlib.joinToString(PowderMacroFeature.CHEST_DISCOVERY_TIMES.keySet(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) pos -> PowderMacroFeature.formatObstaclePosShort((BlockPos) pos)), 31);
                        Object item2;
                        if (formatted.length() == 0) {
                            String text74 = text72;
                            String text75 = text73;
                            String text76 = text3;
                            String text77 = text11;
                            String text78 = text2;
                            Object item3 = obj;
                            String text79 = "none";
                            obj = item3;
                            text2 = text78;
                            text11 = text77;
                            text3 = text76;
                            text73 = text75;
                            text72 = text74;
                            item2 = text79;
                        } else {
                            item2 = formatted;
                        }
                        String text80;
                        label187: {
                            if (PowderMacroFeature.pendingLockpickChestPos != null) {
                                text80 = PowderMacroLogger.INSTANCE.resolveVarGetY(PowderMacroFeature.pendingLockpickChestPos);
                                if (text80 != null) {
                                    break label187;
                                }
                            }
                            text80 = "none";
                        }
                        String text81 = KotlinStdlib.durationToString(PowderMacroFeature.CHEST_CLICK_COOLDOWN.getRemainingDuration());
                        String statusSummary = PowderLockPicker.INSTANCE.getStatusSummary();
                        String text82 = KotlinStdlib.durationToString(PowderMacroFeature.LOCKPICK_TIMEOUT_COOLDOWN.getRemainingDuration());
                        String text83 = statusSummary;
                        String text84 = text81;
                        String text85 = text80;
                        Object item4 = item2;
                        String text86 = text72;
                        String text87 = text73;
                        String text88 = text3;
                        String text89 = text11;
                        String text90 = text2;
                        Object item5 = obj;
                        yield "chests " + item5 + ", target " + text90 + ", obstruction " + text89 + ", open timeout " + text88 + ", sweep " + text87 + ", lean " + text86 + ", pending " + item4 + ", last clicked " + text85 + ", click retry " + text84 + ", picker " + text83 + ", pick timeout " + text82;
                    }
                case KILLING ->
                    {
                        label182: {
                            if (PowderMacroFeature.activeMobTarget != null) {
                                obj = PowderMacroFeature.activeMobTarget.getTargetEntity();
                                if (obj != null) {
                                    LivingEntity livingEntity = (LivingEntity) obj;
                                    obj = livingEntity.getName().getString() + " " + PowderMacroLogger.invokeWithDefaultsAlt(PowderMacroLogger.INSTANCE, livingEntity.distanceTo(player), 0, 1, null) + " blocks away";
                                    if (obj != null) {
                                        break label182;
                                    }
                                }
                            }
                            obj = "none";
                        }
                        yield "attacker " + obj + ", timeout " + KotlinStdlib.durationToString(PowderMacroFeature.COMBAT_TIMEOUT_COOLDOWN.getRemainingDuration());
                    }
                case RETURNING ->
                    "nucleus exit attempts " + PowderMacroFeature.warpRetryCount + ", route " + RouteExecutor.INSTANCE.isRunning();
                case REFUELING ->
                    "auto refuel running " + AutoDrillRefuelTask.INSTANCE.isRunning();
                case UPGRADING_HOTM ->
                    "auto HOTM upgrader running " + AutoHotmUpgrader.INSTANCE.isRunning();
                default ->
                    throw new NoWhenBranchMatchedException();
            });
            NebulaChatLogger.logText(text4, "snapshot | " + KotlinStringUtils.joinToString(list, " | "));
        }
    }

    static void processCandidateBlocks(PowderMacroFeature self, List list, List list2, boolean flag, Vec3 vec, long longVal) {
        Object obj = null;
        boolean matched;
        BlockPos pos;
        boolean matched2;
        label282: {
            ClosedFloatingPointRange closedFloatingPointRange = RangesKt.rangeTo(self.getUpperPitch().doubleValue() - 5.0, self.getLowerPitch().doubleValue() + 5.0);
            matched = self.hasActiveRotationDelta() && PowderMacroFeature.lastMinedBlockPos == null && !closedFloatingPointRange.contains((double) MinecraftAccessor.getPlayer().getXRot());
            pos = self.getCrosshairBlockPos();
            if (pos != null) {
                Iterable iterable = list;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    matched2 = false;
                } else {
                    Iterator it = iterable.iterator();
                    matched2 = false;
                    while (it.hasNext()) {
                        Object item = it.next();
                        PowderTunnelScanner.FaceBlock faceBlock = (PowderTunnelScanner.FaceBlock) item;
                        if (Objects.equals(faceBlock.getPos(), pos)) {
                            matched2 = true;
                            break;
                        }
                    }
                }
                if (matched2) {
                    matched2 = true;
                    break label282;
                }
            }
            matched2 = false;
        }
        boolean matched3 = matched2;
        boolean matched4 = pos != null && (PowderMacroFeature.VISITED_TUNNEL_CELLS.containsKey(pos) || PowderTunnelScanner.INSTANCE.isRefusedBlock(pos) || !PowderTunnelScanner.INSTANCE.isMineableBlock(WorldUtils.getBlockStateOrCached(pos)) || pos.getY() < MinecraftAccessor.getPlayer().blockPosition().getY());
        self.setAttackKeyHeld(!flag && !matched && !matched4);
        if (!flag && matched3) {
            MultiPlayerGameMode gameMode = MinecraftAccessor.getInstance().gameMode;
            if ((gameMode != null) && (gameMode.isDestroying())) {
                PowderMacroFeature.ACTION_STEP_COOLDOWN.shiftMarkForward(DurationKt.toDuration(50, DurationUnit.MILLISECONDS));
            }
        }
        if (!flag && !PowderMacroFeature.isCrouchingForTunnel && !list.isEmpty()) {
            if (matched3) {
                PowderMacroFeature.DIRECTION_SWITCH_COOLDOWN.reset();
            }
            label239: {
                if (!list2.isEmpty()) {
                    if (pos == null) {
                        break label239;
                    }
                    Iterable iterable2 = list2;
                    if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                        matched2 = false;
                    } else {
                        Iterator it2 = iterable2.iterator();
                        matched2 = false;
                        while (it2.hasNext()) {
                            Object item2 = it2.next();
                            PowderTunnelScanner.FaceBlock faceBlock2 = (PowderTunnelScanner.FaceBlock) item2;
                            if (Objects.equals(faceBlock2.getPos(), pos)) {
                                matched2 = true;
                                break;
                            }
                        }
                    }
                    if (!matched2) {
                        break label239;
                    }
                }
                PowderMacroFeature.STRAFE_RECHECK_COOLDOWN.reset();
            }
            label222: {
                BlockPos pos2 = PowderMacroFeature.lastMinedBlockPos;
                if (pos2 != null) {
                    Iterable iterable3 = list;
                    if (iterable3 instanceof Collection && ((Collection) iterable3).isEmpty()) {
                        matched2 = true;
                    } else {
                        Iterator it3 = iterable3.iterator();
                        matched2 = true;
                        while (it3.hasNext()) {
                            Object item3 = it3.next();
                            PowderTunnelScanner.FaceBlock faceBlock3 = (PowderTunnelScanner.FaceBlock) item3;
                            if (Objects.equals(faceBlock3.getPos(), pos2)) {
                                matched2 = false;
                                break;
                            }
                        }
                    }
                    if (matched2) {
                        PowderMacroFeature.lastMinedBlockPos = null;
                        break label222;
                    }
                }
                if (pos2 != null && CooldownTimer.hasElapsedWithDefaults(PowderMacroFeature.BLOCK_PROGRESS_COOLDOWN, false, 1, null)) {
                    NebulaChatLogger.logText(self.getMacroName(), PowderMacroLogger.INSTANCE.resolveTextEntry(pos2) + " didn't break in " + KotlinStdlib.durationToString(PowderMacroFeature.BLOCK_PROGRESS_COOLDOWN.getBaseDuration()) + " of focus, leaving it alone");
                    PowderMacroFeature.VISITED_TUNNEL_CELLS.put(pos2, longVal + 15000L);
                    PowderMacroFeature.lastMinedBlockPos = null;
                }
            }
            List list3 = PowderMacroFeature.lastMinedBlockPos != null ? null : (CooldownTimer.hasElapsedWithDefaults(PowderMacroFeature.DIRECTION_SWITCH_COOLDOWN, false, 1, null) ? list : (!list2.isEmpty() && CooldownTimer.hasElapsedWithDefaults(PowderMacroFeature.STRAFE_RECHECK_COOLDOWN, false, 1, null) ? list2 : null));
            if (list3 != null) {
                double value = MinecraftAccessor.getPlayer().blockInteractionRange();
                Iterable iterable4 = list3;
                Iterator it4 = iterable4.iterator();
                obj = null;
                while (it4.hasNext()) {
                    Object item4;
                    label192: {
                        item4 = it4.next();
                        PowderTunnelScanner.FaceBlock faceBlock4 = (PowderTunnelScanner.FaceBlock) item4;
                        Vec3 vec2 = WorldUtils.centerOf(faceBlock4.getPos());
                        if (vec.distanceTo(vec2) <= value) {
                            BlockHitResult blockHitResult = RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, vec, vec2, false, false, false, false, null, 124, null);
                            if (blockHitResult.getType() == Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), faceBlock4.getPos())) {
                                matched2 = true;
                                break label192;
                            }
                        }
                        matched2 = false;
                    }
                    if (matched2) {
                        obj = item4;
                        break;
                    }
                }
                PowderTunnelScanner.FaceBlock faceBlock5 = (PowderTunnelScanner.FaceBlock) obj;
                PowderMacroFeature.lastMinedBlockPos = faceBlock5 != null ? faceBlock5.getPos() : null;
                if (PowderMacroFeature.lastMinedBlockPos != null) {
                    BlockPos pos3 = PowderMacroFeature.lastMinedBlockPos;
                    PowderMacroFeature.BLOCK_PROGRESS_COOLDOWN.reset();
                    if (PowderMacroLogger.INSTANCE.isENABLED()) {
                        String str = "Powder Macro";
                        NebulaChatLogger.logText(str, "The lap keeps missing " + PowderMacroLogger.INSTANCE.resolveTextEntry(pos3) + ", focusing on it");
                    }
                }
            }
        } else {
            PowderMacroFeature.DIRECTION_SWITCH_COOLDOWN.reset();
            PowderMacroFeature.STRAFE_RECHECK_COOLDOWN.reset();
            PowderMacroFeature.lastMinedBlockPos = null;
        }
    }

    static void tickChestSearch(PowderMacroFeature self) {
        if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            self.resetMovementController();
        }
        BlockPos pos = self.selectNextChestToOpen();
        if (pos == null) {
            if (!self.isChestOpenTimedOut()) {
                NebulaChatLogger.logText(self.getMacroName(), "No treasure chests found, resuming");
                PowderMacroFeature.resetTunnelStateWithDefaults(self, false, 1, null);
            }
        } else {
            if (!Objects.equals(PowderMacroFeature.activeChestPos, pos)) {
                if (PowderMacroLogger.INSTANCE.isENABLED()) {
                    String str = "Powder Macro";
                    String text = PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
                    String text2 = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, WorldUtils.distanceFromCorner(pos, MinecraftAccessor.getPlayer().position()), 0, 1, null);
                    long val = PowderMacroFeature.DISCOVERED_CHESTS_CACHE.estimatedSize();
                    String text3 = text2;
                    String text4 = text;
                    NebulaChatLogger.logText(str, "Opening chest at " + text4 + ", " + text3 + " blocks away, " + val + " cached");
                }
                PowderMacroFeature.activeChestPos = pos;
                PowderMacroFeature.CHEST_APPROACH_COOLDOWN.reset();
                PowderMacroFeature.CHEST_CLICK_COOLDOWN.rewindByDuration(KotlinStdlib.durationZero());
                self.cancelActiveRotation();
            } else if (CooldownTimer.hasElapsedWithDefaults(PowderMacroFeature.CHEST_APPROACH_COOLDOWN, false, 1, null)) {
                String text5;
                String text6;
                String text7;
                String text8;
                label182: {
                    text5 = self.getMacroName();
                    text6 = KotlinStdlib.durationToString(PowderMacroFeature.CHEST_APPROACH_COOLDOWN.getBaseDuration());
                    text7 = self.getCrosshairBlockLabel();
                    if (PowderMacroFeature.pendingLockpickChestPos != null) {
                        text8 = PowderMacroLogger.INSTANCE.resolveVarGetY(PowderMacroFeature.pendingLockpickChestPos);
                        if (text8 != null) {
                            break label182;
                        }
                    }
                    text8 = "never";
                }
                String text9 = text8;
                String text10 = text7;
                String text11 = text6;
                NebulaChatLogger.logText(text5, "Chest at " + pos + " couldn't be opened in " + text11 + " (crosshair " + text10 + ", last clicked " + text9 + "), abandoning it");
                self.onChestInteractionStarted(pos);
                return;
            }
            if (PowderMacroFeature.lastOpenedChestPos != null) {
                BlockPos pos2 = PowderMacroFeature.lastOpenedChestPos;
                if (PowderMacroFeature.INSTANCE.checkBlockStillMinable(pos2)) {
                    return;
                }
                if (PowderMacroLogger.INSTANCE.isENABLED()) {
                    String text12 = "Powder Macro";
                    NebulaChatLogger.logText(text12, "Obstruction at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos2) + " is gone (now " + PowderMacroLogger.INSTANCE.resolveTextSecondary(WorldUtils.getBlockStateOrCached(pos2)) + "), sighting the chest again");
                }
                PowderMacroFeature.lastOpenedChestPos = null;
                PowderMacroFeature.TICK_JITTER_COOLDOWN.reset();
            }
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            if (self.getChestRotation()) {
                self.selectCombatWeaponSlot();
            }
            if (((PowderMacroFeature.activeRotationHandle != null) && (PowderMacroFeature.activeRotationHandle.isStateSecondary())) && RotationController.INSTANCE.isRunning() && !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                if (PowderMacroFeature.currentChestAimPoint == null) {
                    return;
                }
                Vec3 vec = PowderMacroFeature.currentChestAimPoint;
                if (((List) PowderChestGeometry.INSTANCE.findVisiblePointsAndBlocker(pos).getFirst()).contains(vec)) {
                    return;
                }
                if (PowderMacroLogger.INSTANCE.isENABLED()) {
                    String text13 = "Powder Macro";
                    NebulaChatLogger.logText(text13, "The aimed point " + PowderMacroLogger.INSTANCE.resolveText(vec) + " on the chest at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + " went out of sight, sighting the chest again");
                }
            }
            Pair pair = PowderChestGeometry.INSTANCE.findVisiblePointsAndBlocker(pos);
            List list = (List) pair.component1();
            BlockPos pos3 = (BlockPos) pair.component2();
            boolean isChestBlockEligible = self.isChestBlockEligible(pos);
            if (!self.getChestRotation()) {
                Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
                double value = MinecraftAccessor.getPlayer().blockInteractionRange();
                Iterable iterable = list;
                Collection list2 = new ArrayList();
                for (Object item : iterable) {
                    Vec3 vec2 = (Vec3) item;
                    if (eyePosition.distanceTo(vec2) <= value) {
                        list2.add(item);
                    }
                }
                Vec3 vec3 = PowderChestGeometry.INSTANCE.pickWeightedAimPoint((List) list2);
                if (vec3 != null && isChestBlockEligible) {
                    if (self.getMaxedGreatExplorer() && !CooldownTimer.hasElapsedWithDefaults(PowderMacroFeature.CHEST_CLICK_COOLDOWN, false, 1, null)) {
                        return;
                    }
                    if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                    }
                    self.resetMovementController();
                    self.clearChestObstruction(pos, vec3);
                    return;
                }
            } else if (!list.isEmpty() && isChestBlockEligible) {
                if (self.getMaxedGreatExplorer() && !CooldownTimer.hasElapsedWithDefaults(PowderMacroFeature.CHEST_CLICK_COOLDOWN, false, 1, null)) {
                    return;
                }
                if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                    PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                }
                self.resetMovementController();
                if (self.shouldAimAtLockParticle(pos, list)) {
                    return;
                }
                Vec3 vec4 = PowderChestGeometry.INSTANCE.pickWeightedAimPoint(list);
                if (PowderMacroLogger.INSTANCE.isENABLED()) {
                    String text14 = "Powder Macro";
                    String text15 = PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
                    String text16 = PowderMacroLogger.INSTANCE.resolveText(vec4);
                    String text17 = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition().distanceTo(vec4), 0, 1, null);
                    String text18 = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, MinecraftAccessor.getPlayer().blockInteractionRange(), 0, 1, null);
                    String text19 = text17;
                    String text20 = text16;
                    String text21 = text15;
                    NebulaChatLogger.logText(text14, "Chest at " + text21 + " visible at " + text20 + ", aiming (eye " + text19 + " blocks away, reach " + text18 + ")");
                }
                self.aimAtChestPoint(pos, vec4);
                return;
            }
            PowderMacroFeature.hasActiveLockParticle = false;
            PowderMacroFeature.activeLockParticlePos = null;
            boolean flag = MinecraftAccessor.getPlayer().getEyePosition().distanceTo(WorldUtils.centerOf(pos)) <= MinecraftAccessor.getPlayer().blockInteractionRange();
            if (list.isEmpty() && pos3 != null && isChestBlockEligible && flag) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                self.resetMovementController();
                NebulaChatLogger.logText(self.getMacroName(), "Chest at " + pos + " in reach but obstructed by " + pos3 + ", mining it out....");
                PowderMacroFeature.lastOpenedChestPos = pos3;
                self.checkBlockStillMinable(pos3);
            } else {
                self.tickWalkToChest(pos);
            }
        }
    }

    static Rotation sampleTunnelRotation(PowderMacroFeature self, float floatVal) {
        if (MinecraftAccessor.getPlayer() == null) {
            return null;
        } else {
            boolean flag = self.getCurrentState() == PowderMacroFeature.PowderMacroState.OPENING;
            if ((self.getCurrentState() == PowderMacroFeature.PowderMacroState.MINING || flag && PowderMacroFeature.hasActiveLockParticle) && MinecraftAccessor.getInstance().gui.screen() == null) {
                if (!PowderMacroFeature.isBreakingObstruction && !RotationController.INSTANCE.isStateSecondary()) {
                    if (PowderMacroFeature.lastSampledRotation != null) {
                        Rotation rotation = PowderMacroFeature.lastSampledRotation;
                        if ((double) Rotation.COMPANION.getRotationSecondary().computeDistance(rotation) > MouseGcdGrid.COMPANION.getDegreesPerStep() * 2.0) {
                            PowderMacroFeature.isBreakingObstruction = true;
                            PowderMacroFeature.lastSampledRotation = null;
                            return null;
                        }
                    }
                    long nowNanos = System.nanoTime();
                    double value = PowderMacroFeature.lastNoiseUpdateMs == 0L ? 0.0 : RangesKt.coerceIn((double) (nowNanos - PowderMacroFeature.lastNoiseUpdateMs) / 1.0E9, 0.0, 0.1);
                    PowderMacroFeature.lastNoiseUpdateMs = nowNanos;
                    double value2 = self.computeLateralLaneOffset(floatVal);
                    long val = (long) Math.floor(PowderMacroFeature.swayPhaseRadians / (Math.PI * 2));
                    if (val != PowderMacroFeature.lastRotationUpdateNs) {
                        PowderMacroFeature.lastRotationUpdateNs = val;
                        PowderMacroFeature.swayTargetYawOffset = Random.Default.nextDouble(0.01, 0.1) * (double) (Random.Default.nextBoolean() ? 1 : -1);
                        PowderMacroFeature.rotationGainScale = Random.Default.nextDouble();
                    }
                    PowderMacroFeature.strafeSpeedScale = self.exponentialLerp(PowderMacroFeature.strafeSpeedScale, PowderMacroFeature.rotationGainScale, 0.25, value);
                    PowderMacroFeature.forwardSpeedScale = self.exponentialLerp(PowderMacroFeature.forwardSpeedScale, PowderMacroFeature.strafeSpeedScale, 0.25, value);
                    Vec3 vec = flag ? (PowderMacroFeature.activeLockParticlePos != null ? (Vec3) PowderMacroFeature.activeLockParticlePos.getSecond() : null) : (PowderMacroFeature.lastMinedBlockPos != null ? WorldUtils.centerOf(PowderMacroFeature.lastMinedBlockPos) : null);
                    if (!Objects.equals(vec, PowderMacroFeature.lastSampledPlayerPos)) {
                        PowderMacroFeature.lastSampledPlayerPos = vec;
                        PowderMacroFeature.lastPositionSampleMs = nowNanos;
                    }
                    double value3 = (double) (nowNanos - PowderMacroFeature.lastPositionSampleMs) / 1.0E9;
                    double value4 = vec == null ? 0.0 : 1.0 + RangesKt.coerceIn((value3 - 0.3) / 0.6, 0.0, 1.0);
                    PowderMacroFeature.desiredPitchVelocity = self.exponentialLerp(PowderMacroFeature.desiredPitchVelocity, value4, 0.12, value);
                    PowderMacroFeature.desiredYawVelocity = self.exponentialLerp(PowderMacroFeature.desiredYawVelocity, PowderMacroFeature.desiredPitchVelocity, 0.12, value);
                    double value5 = (Math.PI * 2) / RangesKt.coerceAtLeast(self.getSweepTime().doubleValue() + PowderMacroFeature.swayTargetYawOffset, 0.1);
                    PowderMacroFeature.activeSwayOmega = PowderMacroFeature.activeSwayOmega == 0.0 ? value5 : self.exponentialLerp(PowderMacroFeature.activeSwayOmega, value5, 0.15, value);
                    PowderMacroFeature.swaySpeedFactor = self.exponentialLerp(PowderMacroFeature.swaySpeedFactor, self.shouldReverseStrafe(value2, nowNanos) ? 0.0 : 1.0, 0.08, value);
                    PowderMacroFeature.swayPhaseRadians = PowderMacroFeature.swayPhaseRadians + PowderMacroFeature.activeSwayOmega * PowderMacroFeature.swaySpeedFactor * value;
                    PowderMacroFeature.pitchSwayAmplitude = PowderMacroFeature.pitchSwayAmplitude + PowderMacroFeature.activeSwayOmega * value;
                    if (PowderMacroFeature.anchorBaseY != null) {
                        double value6 = PowderMacroFeature.anchorBaseY.doubleValue();
                        double value7 = (double) Rotation.COMPANION.resolveFactorAlt((float) (value6 - PowderMacroFeature.tunnelHeadingYaw));
                        double value8 = 45.0 * value;
                        if (Math.abs(value7) <= value8) {
                            PowderMacroFeature.tunnelHeadingYaw = value6;
                            PowderMacroFeature.anchorBaseY = null;
                        } else {
                            PowderMacroFeature.tunnelHeadingYaw = Mth.wrapDegrees(PowderMacroFeature.tunnelHeadingYaw + Math.signum(value7) * value8);
                        }
                    }
                    boolean matched;
                    label211: {
                        double value9 = self.hasExcessActionCooldown() ? 0.0 : self.computeHalfTunnelOffset();
                        PowderMacroFeature.currentLookPitch = self.exponentialLerp(PowderMacroFeature.currentLookPitch, value9, 0.3, value);
                        PowderMacroFeature.currentLookYaw = self.exponentialLerp(PowderMacroFeature.currentLookYaw, PowderMacroFeature.currentLookPitch, 0.3, value);
                        double value10 = RangesKt.coerceAtLeast(PowderMacroFeature.measuredMiningReach != null ? PowderMacroFeature.measuredMiningReach : 4.5, 1.0);
                        PowderMacroFeature.tunnelFloorPitch = self.exponentialLerp(PowderMacroFeature.tunnelFloorPitch, value10, 0.3, value);
                        PowderMacroFeature.tunnelCeilingPitch = self.exponentialLerp(PowderMacroFeature.tunnelCeilingPitch, PowderMacroFeature.tunnelFloorPitch, 0.3, value);
                        if (PowderMacroFeature.measuredMiningReach == null && !self.hasActiveRotationDelta()) {
                            MultiPlayerGameMode gameMode = MinecraftAccessor.getInstance().gameMode;
                            if (!(gameMode != null) || (!gameMode.isDestroying())) {
                                matched = false;
                                break label211;
                            }
                        }
                        matched = true;
                    }
                    boolean matched2 = matched;
                    PowderMacroFeature.pitchNoiseOffset = self.exponentialLerp(PowderMacroFeature.pitchNoiseOffset, matched2 ? 0.0 : 1.0, 0.25, value);
                    PowderMacroFeature.yawNoiseOffset = self.exponentialLerp(PowderMacroFeature.yawNoiseOffset, PowderMacroFeature.pitchNoiseOffset, 0.25, value);
                    Rotation rotation2 = PowderMacroFeature.computeTunnelAnglesWithDefaults(self, value2, 0.0, 2, null);
                    Rotation rotation3;
                    if (vec != null) {
                        Rotation rotation4 = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null);
                        double value11 = PowderMacroFeature.tunnelHeadingYaw + Math.toDegrees(Math.atan2(-value2, PowderMacroFeature.tunnelCeilingPitch));
                        rotation3 = new Rotation(Rotation.COMPANION.resolveFactorAlt((float) ((double) rotation4.getYaw() - value11)), (float) ((double) rotation4.getPitch() - PowderMacroFeature.INSTANCE.computeMidPitchAngle()));
                    } else {
                        rotation3 = new Rotation(0.0F, 0.0F);
                    }
                    Rotation rotation5 = rotation3;
                    Pair pair = self.computeSwayOscillation();
                    double value12 = ((Number) pair.component1()).doubleValue();
                    double value13 = ((Number) pair.component2()).doubleValue();
                    double value14 = (double) Rotation.COMPANION.resolveFactorAlt(rotation5.getYaw() - PowderMacroFeature.smoothedRotationDelta.getYaw());
                    double value15 = (double) (rotation5.getPitch() - PowderMacroFeature.smoothedRotationDelta.getPitch());
                    double value16 = Math.hypot(value14, value15);
                    double value17 = Math.min(value12, Math.sqrt(2.0 * value13 * value16));
                    double value18 = (value16 > 0.0 ? value14 / value16 * value17 : 0.0) - (double) PowderMacroFeature.targetRotationDelta.getYaw();
                    double value19 = (value16 > 0.0 ? value15 / value16 * value17 : 0.0) - (double) PowderMacroFeature.targetRotationDelta.getPitch();
                    double value20 = Math.hypot(value18, value19);
                    double value21 = value20 > value13 * value ? value13 * value / value20 : 1.0;
                    double value22 = (double) PowderMacroFeature.targetRotationDelta.getYaw() + value18 * value21;
                    double value23 = (double) PowderMacroFeature.targetRotationDelta.getPitch() + value19 * value21;
                    double value24 = Math.hypot(value22, value23);
                    double value25 = value16 > 0.0 ? (value22 * value14 + value23 * value15) / value16 : 0.0;
                    if (value25 * value >= value16 && (value16 > 0.0 || value24 <= value13 * value)) {
                        double value26 = value24 > 0.0 ? RangesKt.coerceAtLeast(1.0 - value13 * value / value24, 0.0) : 0.0;
                        PowderMacroFeature.smoothedRotationDelta = rotation5;
                        PowderMacroFeature.targetRotationDelta = new Rotation((float) (value22 * value26), (float) (value23 * value26));
                    } else {
                        PowderMacroFeature.targetRotationDelta = new Rotation((float) value22, (float) value23);
                        PowderMacroFeature.smoothedRotationDelta = new Rotation(Rotation.COMPANION.resolveFactorAlt((float) ((double) PowderMacroFeature.smoothedRotationDelta.getYaw() + value22 * value)), (float) ((double) PowderMacroFeature.smoothedRotationDelta.getPitch() + value23 * value));
                    }
                    if (vec == null && Math.hypot((double) PowderMacroFeature.smoothedRotationDelta.getYaw(), (double) PowderMacroFeature.smoothedRotationDelta.getPitch()) < 0.3 && Math.hypot((double) PowderMacroFeature.targetRotationDelta.getYaw(), (double) PowderMacroFeature.targetRotationDelta.getPitch()) <= value13 * value) {
                        PowderMacroFeature.smoothedRotationDelta = new Rotation(0.0F, 0.0F);
                        PowderMacroFeature.targetRotationDelta = new Rotation(0.0F, 0.0F);
                    }
                    Rotation rotation6 = rotation2.resolveRotation(PowderMacroFeature.smoothedRotationDelta);
                    Rotation rotation7 = new Rotation(rotation6.getYaw(), RangesKt.coerceIn(rotation6.getPitch(), -90.0F, 90.0F));
                    PowderMacroFeature.lastSampledRotation = rotation7;
                    return rotation7;
                } else {
                    return null;
                }
            } else {
                return null;
            }
        }
    }

    static void updateTunnelMovement(PowderMacroFeature self) {
        Vec3 vec = MinecraftAccessor.getPlayer().position();
        Double value = self.distanceFromHeadingAnchor();
        boolean flag = PowderMacroFeature.plannedTurnTargetPos != null && !CooldownTimer.hasElapsedWithDefaults(PowderMacroFeature.TURN_CHECK_COOLDOWN, false, 1, null);
        if (value != null && !RotationController.INSTANCE.isRunning() && !self.isRotationDeltaLarge() && PowderMacroFeature.isCrouchingForTunnel && !flag && !(value >= 0.5)) {
            if (CooldownTimer.hasElapsedWithDefaults(PowderMacroFeature.HEADING_ANCHOR_COOLDOWN, false, 1, null)) {
                Object str = PowderMacroLogger.INSTANCE.resolveText(value, 2);
                String text = PowderMacroLogger.INSTANCE.resolveTextAlt(PowderMacroFeature.tunnelHeadingYaw);
                String text2 = KotlinStdlib.durationToString(PowderMacroFeature.HEADING_ANCHOR_COOLDOWN.getElapsedDuration());
                String text3 = PowderMacroLogger.INSTANCE.resolveText(vec);
                String text4 = self.formatPressedKeys();
                String text5 = text3;
                String text6 = text2;
                String text7 = text;
                String text8 = ((String) str);
                String text9 = "moved " + text8 + " of 0.5 blocks along " + text7 + " in " + text6 + ", at " + text5 + ", keys " + text4;
                List list = PowderTunnelScanner.INSTANCE.findIntersectingBodyObstacles(PowderTunnelScanner.INSTANCE.yawToHorizontalDirection(PowderMacroFeature.tunnelHeadingYaw));
                Iterable iterable = list;
                int idx = 0;
                Iterator it = iterable.iterator();
                str = null;
                while (it.hasNext()) {
                        Object obj = it.next();
                        BlockPos pos = (BlockPos) obj;
                        if (!(WorldUtils.getBlockStateOrCached(pos).getBlock() instanceof ChestBlock)) {
                            continue;
                        }
                        str = obj;
                        break;
                    }
                Object pos2 = (str);
                Iterable iterable2 = list;
                Iterator it2 = iterable2.iterator();
                str = null;
                while (it2.hasNext()) {
                    Object item = it2.next();
                    BlockPos pos3 = (BlockPos) item;
                    if (!PowderMacroFeature.VISITED_TUNNEL_CELLS.containsKey(pos3) && !PowderTunnelScanner.INSTANCE.isRefusedBlock(pos3) && PowderTunnelScanner.INSTANCE.isMineableBlock(WorldUtils.getBlockStateOrCached(pos3))) {
                        str = item;
                        break;
                    }
                }
                Object pos4 = (str);
                if (pos2 != null && Objects.equals(pos2, PowderMacroFeature.plannedTurnTargetPos) && pos4 == null) {
                    NebulaChatLogger.logText(self.getMacroName(), "Couldn't step round the chest at " + PowderMacroLogger.INSTANCE.resolveVarGetY(((BlockPos) pos2)) + " (" + text9 + ")");
                    PowderMacroFeature.currentStandingBlock = ((BlockPos) pos2);
                    self.clearPlannedTurn();
                }
                if (pos2 != null && PowderMacroFeature.CHEST_DISCOVERY_TIMES.containsKey(pos2)) {
                    if (PowderMacroLogger.INSTANCE.isENABLED()) {
                        String text10 = "Powder Macro";
                        NebulaChatLogger.logText(text10, "Walk blocked by the chest at " + PowderMacroLogger.INSTANCE.resolveVarGetY(((BlockPos) pos2)) + " (" + text9 + "), walking on into it until it vanishes");
                    }
                } else if (pos4 != null) {
                    NebulaChatLogger.logText(self.getMacroName(), "Walk blocked by " + PowderMacroLogger.INSTANCE.resolveTextEntry(((BlockPos) pos4)) + " (" + text9 + "), mining it out");
                    PowderMacroFeature.lastObstacleBlockPos = ((BlockPos) pos4);
                } else if (!list.isEmpty()) {
                    NebulaChatLogger.logText(self.getMacroName(), "Walk blocked by " + PowderMacroLogger.INSTANCE.resolveTextEntry((BlockPos) CollectionsKt.first(list)) + " that can't be mined (" + text9 + "), going round it");
                    PowderMacroFeature.recordTurnHeadingWithDefaults(self, PowderMacroFeature.tunnelHeadingYaw, System.currentTimeMillis(), 0L, 4, null);
                    PowderMacroFeature.stopTunnelMiningWithDefaults(self, false, 1, null);
                } else if (PowderTunnelScanner.detectHazardAheadDefault(PowderTunnelScanner.INSTANCE, PowderTunnelScanner.INSTANCE.yawToHorizontalDirection(PowderMacroFeature.tunnelHeadingYaw), false, false, 4, null) == PowderTunnelScanner.ForwardHazard.DROP) {
                    NebulaChatLogger.logText(self.getMacroName(), "Held on a ledge over a drop deeper than safe (" + text9 + "), turning away");
                    PowderMacroFeature.recordTurnHeadingWithDefaults(self, PowderMacroFeature.tunnelHeadingYaw, System.currentTimeMillis(), 0L, 4, null);
                    PowderMacroFeature.stopTunnelMiningWithDefaults(self, false, 1, null);
                } else {
                    idx = PowderMacroFeature.consecutiveObstructions++;
                    if (idx == 0) {
                        NebulaChatLogger.logText(self.getMacroName(), "Player seems to be stuck with nothing in the way (" + text9 + "), hopping forward");
                        self.resetAttackPauseCooldown();
                    } else {
                        NebulaChatLogger.logText(self.getMacroName(), "Player still stuck after hopping (" + text9 + "), looking for stone to turn into");
                        PowderMacroFeature.stopTunnelMiningWithDefaults(self, false, 1, null);
                    }
                }
                self.updateHeadingAnchor(vec);
            }
        } else {
            if (value != null) {
                PowderMacroFeature.consecutiveObstructions = 0;
            }
            self.updateHeadingAnchor(vec);
        }
    }

    static void recordChestOpened(PowderMacroFeature self) {
        PowderMacroFeature.CHESTS_STAT_COUNTER.applyDistance(1.0);
        if (PowderMacroLogger.INSTANCE.isENABLED()) {
            String str;
            PowderMacroFeature.PowderMacroState powderMacroState;
            boolean flag;
            String text;
            label78: {
                str = "Powder Macro";
                powderMacroState = PowderMacroFeature.INSTANCE.getCurrentState();
                flag = PowderLockPicker.INSTANCE.isRunning();
                if (PowderMacroFeature.pendingLockpickChestPos != null) {
                    text = PowderMacroLogger.INSTANCE.resolveVarGetY(PowderMacroFeature.pendingLockpickChestPos);
                    if (text != null) {
                        break label78;
                    }
                }
                text = "none";
            }
            String text2;
            label73: {
                if (PowderMacroFeature.activeChestPos != null) {
                    text2 = PowderMacroLogger.INSTANCE.resolveVarGetY(PowderMacroFeature.activeChestPos);
                    if (text2 != null) {
                        break label73;
                    }
                }
                text2 = "none";
            }
            String text3 = text2;
            String text4 = text;
            boolean matched = flag;
            PowderMacroFeature.PowderMacroState powderMacroState2 = powderMacroState;
            NebulaChatLogger.logText(str, "CHEST LOCKPICKED while " + powderMacroState2 + ": picking " + matched + ", last clicked " + text4 + ", target " + text3);
        }
        boolean isRunning = PowderLockPicker.INSTANCE.isRunning();
        PowderLockPicker.INSTANCE.onChestOpenedConfirmation();
        if (!isRunning && !PowderMacroFeature.CHEST_DISCOVERY_TIMES.isEmpty()) {
            Iterable entries = PowderMacroFeature.CHEST_DISCOVERY_TIMES.entrySet();
            Iterator it = entries.iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            } else {
                Object obj = it.next();
                Object item;
                if (!it.hasNext()) {
                    item = obj;
                } else {
                    Entry entry = (Entry) obj;
                    long val = ((Number) entry.getValue()).longValue();
                    do {
                        Object item2 = it.next();
                        Entry entry2 = (Entry) item2;
                        long val2 = ((Number) entry2.getValue()).longValue();
                        if (val > val2) {
                            obj = item2;
                            val = val2;
                        }
                    } while (it.hasNext());
                    item = obj;
                }
                BlockPos key = (BlockPos) ((Entry) item).getKey();
                PowderMacroFeature.CHEST_DISCOVERY_TIMES.put(key, System.currentTimeMillis() + 1500L);
                if (Objects.equals(PowderMacroFeature.pendingLockpickChestPos, key)) {
                    PowderMacroFeature.pendingLockpickChestPos = null;
                }
            }
        } else {
            BlockPos pos = PowderMacroFeature.pendingLockpickChestPos;
            if (!isRunning && pos != null && self.getCurrentState() == PowderMacroFeature.PowderMacroState.OPENING) {
                self.onChestInteractionStarted(pos);
            }
        }
    }

    static BlockHitResult raycastTargetedBlock(PowderMacroFeature self) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 eyePosition = player.getEyePosition();
        long nowMs = System.currentTimeMillis();
        final kotlin.jvm.functions.Function1 captured2 = longVal -> PowderMacroFeature.isAbandonedChestExpired(nowMs, (java.lang.Long) longVal);
        PowderMacroFeature.PENDING_BREAK_BLOCKS.values().removeIf(((java.util.function.Predicate) arg -> PowderMacroFeature.testEscapePredicate(captured2, arg)));
        final kotlin.jvm.functions.Function1 captured3 = longVal -> PowderMacroFeature.isPendingBreakExpired(nowMs, (java.lang.Long) longVal);
        PowderMacroFeature.RECENT_PARTICLE_HITS.values().removeIf(((java.util.function.Predicate) arg -> PowderMacroFeature.testHistoryPredicate(captured3, arg)));
        if (PowderMacroFeature.lastEvaluatedBlock != null) {
            BlockPos pos2 = PowderMacroFeature.lastEvaluatedBlock;
            if (!PowderMacroFeature.PENDING_BREAK_BLOCKS.containsKey(pos2) && !PowderMacroFeature.VISITED_TUNNEL_CELLS.containsKey(pos2) && PowderTunnelScanner.INSTANCE.isHardstoneOrOre(WorldUtils.getBlockStateOrCached(pos2)) && PowderMacroFeature.INSTANCE.isChestReachableFromEye(pos2, eyePosition)) {
                BlockHitResult blockHitResult = PowderMacroFeature.INSTANCE.raycastChestBlock(pos2, eyePosition, true);
                if (blockHitResult != null) {
                    BlockHitResult blockHitResult2 = blockHitResult;
                    return blockHitResult2;
                }
            }
        }
        if (self.getCurrentState() == PowderMacroFeature.PowderMacroState.DIGGING) {
            return null;
        } else {
            BlockPos pos3 = player.blockPosition();
            Vec3 vec = PowderTunnelScanner.INSTANCE.yawToHorizontalDirection(PowderMacroFeature.tunnelHeadingYaw);
            int idx = (int) Math.ceil(4.5);
            ArrayList list = new ArrayList();
            for (BlockPos pos4 : BlockPos.betweenClosed(pos3.offset(-idx, 0, -idx), pos3.offset(idx, self.getNukerHeight().intValue() - 1, idx))) {
                if (PowderTunnelScanner.INSTANCE.isHardstoneOrOre(WorldUtils.getBlockStateOrCached(pos4)) && !PowderMacroFeature.PENDING_BREAK_BLOCKS.containsKey(pos4) && !PowderMacroFeature.VISITED_TUNNEL_CELLS.containsKey(pos4) && !PowderTunnelScanner.INSTANCE.isRefusedBlock(pos4)) {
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
                            if (PowderBlockClassifier.isOpenOrWater(WorldUtils.getBlockStateOrCached(pos4.relative(direction)))) {
                                flag = false;
                                break;
                            }
                        }
                    }
                    if (!flag && self.isBlockWithinMiningBand(pos4, eyePosition)) {
                        list.add(pos4.immutable());
                    }
                }
            }
            if (list.isEmpty()) {
                return null;
            } else {
                List list2 = list;
                Function1[] callbacks = new Function1[] { ((kotlin.jvm.functions.Function1) pos -> PowderMacroFeature.chestSightPriorityKey(vec, (BlockPos) pos)), ((kotlin.jvm.functions.Function1) pos -> PowderMacroFeature.distanceSqToBlockCenterKey(eyePosition, (BlockPos) pos)) };
                CollectionsKt.sortWith(list2, ComparisonsKt.compareBy(callbacks));
                for (BlockPos pos5 : ((Iterable<BlockPos>)(list))) {
                    BlockHitResult blockHitResult3 = self.raycastChestBlock(pos5, eyePosition, false);
                    if (blockHitResult3 != null) {
                        return blockHitResult3;
                    }
                }
                for (BlockPos pos6 : ((Iterable<BlockPos>)(CollectionsKt.take(list, 6)))) {
                    BlockHitResult blockHitResult4 = self.raycastChestBlock(pos6, eyePosition, true);
                    if (blockHitResult4 != null) {
                        return blockHitResult4;
                    }
                }
                return null;
            }
        }
    }

    static void tickWalkToChest(PowderMacroFeature self, BlockPos pos) {
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine() && Objects.equals(PowderMacroFeature.walkingToChestPos, pos)) {
            Vec3 vec = MinecraftAccessor.getPlayer().position();
            Vec3 vec2 = PowderMacroFeature.obstructionAimPoint;
            if (vec2 != null && !(vec.distanceTo(vec2) > 0.3)) {
                if (CooldownTimer.hasElapsedWithDefaults(PowderMacroFeature.OBSTRUCTION_CLEAR_COOLDOWN, false, 1, null)) {
                    String macroName2 = self.getMacroName();
                    String text = PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
                    String text2 = KotlinStdlib.durationToString(PowderMacroFeature.OBSTRUCTION_CLEAR_COOLDOWN.getBaseDuration());
                    String text3 = PowderMacroLogger.INSTANCE.resolveText(vec);
                    Vec3 position = PathfindingEngine.INSTANCE.getPosition();
                    String text4 = position != null ? PowderMacroLogger.INSTANCE.resolveText(position) : null;
                    String text5 = text3;
                    String text6 = text2;
                    String text7 = text;
                    NebulaChatLogger.logText(macroName2, "Walk to the chest at " + text7 + " hasn't moved in " + text6 + " (at " + text5 + ", path to " + text4 + "), giving it up");
                    PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                    PowderMacroFeature.obstructionAimPoint = null;
                    self.onChestInteractionStarted(pos);
                    return;
                }
            } else {
                PowderMacroFeature.obstructionAimPoint = vec;
                PowderMacroFeature.OBSTRUCTION_CLEAR_COOLDOWN.reset();
            }
        } else {
            BlockPos pos2;
            label70: {
                if (PowderMacroFeature.obstructionBlockPos != null) {
                    BlockPos pos3 = PowderMacroFeature.obstructionBlockPos;
                    pos2 = Objects.equals(PowderMacroFeature.walkingToChestPos, pos) ? pos3 : null;
                    if (pos2 != null) {
                        break label70;
                    }
                }
                pos2 = self.findNearestReachableStand(pos);
                if (pos2 == null) {
                    self.abandonTreasureChest("only a long way round the wall gets to it, and no spot on this side can mine through to it", pos);
                    return;
                }
            }
            BlockPos pos4 = pos2;
            PowderMacroFeature.walkingToChestPos = pos;
            PowderMacroFeature.obstructionBlockPos = pos4;
            PowderMacroFeature.obstructionAimPoint = MinecraftAccessor.getPlayer().position();
            PowderMacroFeature.OBSTRUCTION_CLEAR_COOLDOWN.reset();
            if (PowderMacroLogger.INSTANCE.isENABLED()) {
                String text8 = "Powder Macro";
                String text9 = PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
                String text10 = PowderMacroFeature.INSTANCE.isChestBlockEligible(pos) ? "not visible" : "too far to pick its locks";
                String text11 = PowderMacroLogger.INSTANCE.resolveText(MinecraftAccessor.getPlayer().position());
                String text12 = PowderMacroLogger.INSTANCE.resolveVarGetY(pos4);
                boolean isStandableSpot = PowderChestGeometry.INSTANCE.isStandableSpot(pos4);
                String text13 = text12;
                String text14 = text11;
                String text15 = text10;
                String text16 = text9;
                NebulaChatLogger.logText(text8, "Chest at " + text16 + " " + text15 + " from " + text14 + ", walking to " + text13 + " (standable " + isStandableSpot + ")");
            }
            Vec3 vec3 = WorldUtils.bottomCenterOf(pos4);
            Vec3 vec4 = self.getChestRotation() ? WorldUtils.centerOf(pos) : null;
            Runnable task = () -> PowderMacroFeature.onWalkToChestReached(pos);
            self.startWalkToPoint(vec3, 3.0, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> PowderMacroFeature.onWalkToChestFailed(pos, (java.lang.String) str)), vec4));
        }
    }

    static Double evaluateChestApproachHeading(PowderMacroFeature self, BlockPos pos2, Vec3 vec, double doubleVal) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        int y = player.blockPosition().getY();
        double value = doubleVal + (double) player.getBbWidth() / 2.0 + 0.15;
        Vec3 vec2 = WorldUtils.centerOf(pos2);
        double value2 = self.computeLateralDistanceFromLane(vec2.x, vec2.z, vec);
        double value3 = PowderMacroFeature.computeLateralOffsetWithDefaults(self, 0.0F, 1, null);
        Function1 callback = pos -> PowderMacroFeature.isBlockWithinTunnelLane(vec, (BlockPos) pos);
        Double[] doubleVals = new Double[] { 1.0, null };
        doubleVals[1] = -1.0;
        Iterable iterable = CollectionsKt.listOf(doubleVals);
        Iterable iterable2 = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            double cmpDoubleVal = ((Number) _cmpA1).doubleValue();
            Comparable cmpComparable = Math.abs((value2) + cmpDoubleVal * (value) - (value3));
            cmpDoubleVal = ((Number) _cmpB1).doubleValue();
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(cmpComparable2, Math.abs((value2) + cmpDoubleVal * (value) - (value3)));
        }));
        Iterator it = iterable2.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
            Object item = it.next();
            double value4 = ((Number) item).doubleValue();
            Iterable intRange = new IntRange(-1, 1);
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
            Iterator it2 = intRange.iterator();
            while (it2.hasNext()) {
                int idx = ((IntIterator) it2).nextInt();
                double value5 = vec2.x + -vec.z * value4 * value + vec.x * (double) idx * 0.5;
                double value6 = vec2.z + vec.x * value4 * value + vec.z * (double) idx * 0.5;
                list.add(TuplesKt.to((int) Math.floor(value5), (int) Math.floor(value6)));
            }
            intRange = CollectionsKt.distinct((List) list);
            boolean matched;
            if (intRange instanceof Collection && ((Collection) intRange).isEmpty()) {
                matched = true;
            } else {
                Iterator it3 = intRange.iterator();
                matched = true;
                while (it3.hasNext()) {
                    Object item2 = it3.next();
                    Pair pair = (Pair) item2;
                    int index = ((Number) pair.component1()).intValue();
                    int index2 = ((Number) pair.component2()).intValue();
                    if (!PowderTunnelScanner.INSTANCE.isColumnTraversable(index, y, index2, callback)) {
                        matched = false;
                        break;
                    }
                }
            }
            if (matched) {
                obj = item;
                break;
            }
        }
        return (Double) obj;
    }

    static Double findFallbackHeadingYaw(PowderMacroFeature self) {
        double value = self.getBoundaryMargin().doubleValue();
        Vec3 vec = MinecraftAccessor.getPlayer().position();
        Vec3 vec2 = PowderTunnelScanner.INSTANCE.yawToHorizontalDirection(PowderMacroFeature.tunnelHeadingYaw);
        if (CrystalHollowsRegion.Companion.canHandleVec(vec, value)) {
            double value2 = vec.x - 513.0;
            double value3 = vec.z - 513.0;
            if (vec2.x * value2 + vec2.z * value3 < 0.0) {
                double value4 = PowderTunnelScanner.INSTANCE.directionToYaw(value2, value3);
                if (PowderMacroLogger.INSTANCE.isENABLED()) {
                    String str = "Powder Macro";
                    String text = PowderMacroLogger.INSTANCE.resolveText(vec);
                    String text2 = PowderMacroLogger.INSTANCE.resolveTextAlt(PowderMacroFeature.tunnelHeadingYaw);
                    String text3 = PowderMacroLogger.INSTANCE.resolveTextAlt(value4);
                    String text4 = text2;
                    String text5 = text;
                    NebulaChatLogger.logText(str, "In the Nucleus margin at " + text5 + " with " + text4 + " pointing in, turning away from it to " + text3);
                }
                return value4;
            }
        }
        if (PowderMacroFeature.currentBiomeArea != null) {
            AreaBounds areaBounds = PowderMacroFeature.currentBiomeArea.getAreaBounds();
            if (areaBounds != null) {
                AreaBounds areaBounds2 = areaBounds;
                if (areaBounds2.contains(vec, value)) {
                    return null;
                }
                boolean flag = vec.x < (double) areaBounds2.getMinX() + value && vec2.x < 0.0 || vec.x > (double) areaBounds2.getMaxX() - value && vec2.x > 0.0;
                boolean matched = vec.z < (double) areaBounds2.getMinZ() + value && vec2.z < 0.0 || vec.z > (double) areaBounds2.getMaxZ() - value && vec2.z > 0.0;
                if (!flag && !matched) {
                    return null;
                }
                double value5 = PowderTunnelScanner.INSTANCE.directionToYaw(flag ? -vec2.x : vec2.x, matched ? -vec2.z : vec2.z);
                if (PowderMacroLogger.INSTANCE.isENABLED()) {
                    String text6 = "Powder Macro";
                    CrystalHollowsRegion crystalHollowsRegion = PowderMacroFeature.currentBiomeArea;
                    int minX = areaBounds2.getMinX();
                    int maxX = areaBounds2.getMaxX();
                    int minZ = areaBounds2.getMinZ();
                    int maxZ = areaBounds2.getMaxZ();
                    String text7 = PowderMacroLogger.INSTANCE.resolveText(vec);
                    String text8 = PowderMacroLogger.INSTANCE.resolveTextAlt(PowderMacroFeature.tunnelHeadingYaw);
                    String text9 = PowderMacroLogger.INSTANCE.resolveTextAlt(value5);
                    String text10 = text8;
                    String text11 = text7;
                    int idx = maxZ;
                    int index = minZ;
                    int index2 = maxX;
                    int index3 = minX;
                    CrystalHollowsRegion crystalHollowsRegion2 = crystalHollowsRegion;
                    NebulaChatLogger.logText(text6, "In the edge strip of " + crystalHollowsRegion2 + " (x " + index3 + ".." + index2 + ", z " + index + ".." + idx + ", margin " + value + ") at " + text11 + ", " + text10 + " points out (flip x " + flag + ", z " + matched + "), back inside is " + text9);
                }
                return value5;
            }
        }
        return null;
    }

    static boolean shouldAimAtLockParticle(PowderMacroFeature self, BlockPos pos, List list) {
        if (self.getMaxedGreatExplorer() && PowderMacroFeature.hasActiveLockParticle && !self.getNuker()) {
            Pair pair = PowderMacroFeature.activeLockParticlePos;
            if (pair != null && Objects.equals(pair.getFirst(), pos)) {
                if (CooldownTimer.hasElapsedWithDefaults(PowderMacroFeature.LOCK_AIM_COOLDOWN, false, 1, null)) {
                    if (PowderMacroLogger.INSTANCE.isENABLED()) {
                        String str = "Powder Macro";
                        NebulaChatLogger.logText(str, "The lap didn't cross the chest at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + " in " + KotlinStdlib.durationToString(PowderMacroFeature.LOCK_AIM_COOLDOWN.getBaseDuration()) + ", turning to it");
                    }
                    PowderMacroFeature.hasActiveLockParticle = false;
                    PowderMacroFeature.activeLockParticlePos = null;
                    return false;
                }
                if (list.contains(pair.getSecond())) {
                    return true;
                }
            } else {
                PowderMacroFeature.LOCK_AIM_COOLDOWN.reset();
            }
            Vec3 vec = PowderChestGeometry.INSTANCE.pickWeightedAimPoint(list);
            if (vec == null) {
                return false;
            } else {
                Vec3 vec2 = vec;
                Rotation rotation = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec2, null, 2, null);
                double value = Math.abs((double) Rotation.COMPANION.resolveFactorAlt((float) ((double) rotation.getYaw() - PowderMacroFeature.tunnelHeadingYaw)));
                ClosedFloatingPointRange closedFloatingPointRange = RangesKt.rangeTo(self.getUpperPitch().doubleValue() - 25.0, self.getLowerPitch().doubleValue() + 25.0);
                if (!(value > 40.0) && closedFloatingPointRange.contains((double) rotation.getPitch())) {
                    if (!Objects.equals(pair != null ? (BlockPos) pair.getFirst() : null, pos)) {
                        if (PowderMacroLogger.INSTANCE.isENABLED()) {
                            String text = "Powder Macro";
                            NebulaChatLogger.logText(text, "Leaning the lap onto the chest at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + ", aiming for " + PowderMacroLogger.INSTANCE.resolveText(vec2));
                        }
                    }
                    PowderMacroFeature.activeLockParticlePos = TuplesKt.to(pos, vec2);
                    return true;
                } else {
                    if (PowderMacroLogger.INSTANCE.isENABLED()) {
                        String text2 = "Powder Macro";
                        String text3 = PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
                        String text4 = PowderMacroLogger.INSTANCE.resolveTextAlt(value);
                        String text5 = PowderMacroLogger.INSTANCE.resolveTextExtra(rotation.getPitch());
                        String text6 = text4;
                        String text7 = text3;
                        NebulaChatLogger.logText(text2, "Chest at " + text7 + " is " + text6 + " off the lap at pitch " + text5 + ", too far to lean onto, turning to it");
                    }
                    PowderMacroFeature.hasActiveLockParticle = false;
                    PowderMacroFeature.activeLockParticlePos = null;
                    return false;
                }
            }
        } else {
            return false;
        }
    }

    static Double findTurnAngleAroundObstacle(PowderMacroFeature self, Vec3 vec) {
        if (self.getOpenChests()) {
            self.clearPlannedTurn();
            return null;
        } else {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            double value = 0.5 * (Math.abs(vec.x) + Math.abs(vec.z));
            if (PowderMacroFeature.plannedTurnTargetPos != null) {
                BlockPos pos = PowderMacroFeature.plannedTurnTargetPos;
                double value2 = ((double) pos.getX() + 0.5 - player.getX()) * vec.x + ((double) pos.getZ() + 0.5 - player.getZ()) * vec.z;
                if (WorldUtils.getBlockStateOrCached(pos).getBlock() instanceof ChestBlock && value2 > -(value + (double) player.getBbWidth() / 2.0)) {
                    if (!PowderMacroFeature.isCrouchingForTunnel) {
                        PowderMacroFeature.TURN_CHECK_COOLDOWN.reset();
                    }
                    return PowderMacroFeature.INSTANCE.computeLateralDistanceFromLane((double) pos.getX() + 0.5, (double) pos.getZ() + 0.5, vec) + PowderMacroFeature.plannedTurnYaw * (value + (double) player.getBbWidth() / 2.0 + 0.15);
                }
                if (PowderMacroLogger.INSTANCE.isENABLED()) {
                    String str = "Powder Macro";
                    String text = PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
                    String text2 = PowderMacroFeature.INSTANCE.isStrafeMiningActive() ? "" : ", back onto the line";
                    String text3 = text;
                    NebulaChatLogger.logText(str, "Past the chest at " + text3 + text2);
                }
                PowderMacroFeature.plannedTurnTargetPos = null;
                PowderMacroFeature.hasQueuedTurn = !PowderMacroFeature.INSTANCE.isStrafeMiningActive();
            }
            BlockPos pos2 = PowderTunnelScanner.INSTANCE.findNearestChestAhead(vec, 2.0);
            if (pos2 != null) {
                BlockPos pos3 = pos2;
                pos2 = !Objects.equals(pos3, PowderMacroFeature.currentStandingBlock) ? pos3 : null;
            } else {
                pos2 = null;
            }
            BlockPos pos4 = pos2;
            if (pos4 != null) {
                Double value3 = self.evaluateChestApproachHeading(pos4, vec, value);
                if (value3 != null) {
                    NebulaChatLogger.logText(self.getMacroName(), "Chest at " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos4) + " in the walk, stepping round it on the " + (value3 > 0.0 ? "right" : "left"));
                    PowderMacroFeature.plannedTurnTargetPos = pos4;
                    PowderMacroFeature.plannedTurnYaw = value3;
                    PowderMacroFeature.hasQueuedTurn = false;
                    PowderMacroFeature.TURN_CHECK_COOLDOWN.reset();
                    return self.computeLateralDistanceFromLane((double) pos4.getX() + 0.5, (double) pos4.getZ() + 0.5, vec) + value3 * (value + (double) player.getBbWidth() / 2.0 + 0.15);
                }
                PowderMacroLogger.INSTANCE.registerText("chestDodge", pos4, ((kotlin.jvm.functions.Function0) () -> PowderMacroFeature.formatBlockedWalkChestLog(pos4)));
            }
            if (PowderMacroFeature.hasQueuedTurn && Math.abs(PowderMacroFeature.computeLateralOffsetWithDefaults(self, 0.0F, 1, null)) > 0.15) {
                return 0.0;
            } else {
                PowderMacroFeature.hasQueuedTurn = false;
                return null;
            }
        }
    }

    static void setMacroState(PowderMacroFeature self, PowderMacroFeature.PowderMacroState powderMacroState) {
        PowderMacroFeature.PowderMacroState powderMacroState2;
        String str;
        String text;
        label77: {
            powderMacroState2 = self.readStateHolder();
            text = self.getMacroName();
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                Vec3 vec = player.position();
                if (vec != null) {
                    str = PowderMacroLogger.INSTANCE.resolveText(vec);
                    if (str != null) {
                        break label77;
                    }
                }
            }
            str = "?";
        }
        NebulaChatLogger.logText(text, powderMacroState2 + " ->" + powderMacroState + " at " + str);
        if (powderMacroState2 == PowderMacroFeature.PowderMacroState.DIGGING && powderMacroState != PowderMacroFeature.PowderMacroState.DIGGING) {
            PowderMacroFeature.lastStepY = null;
        }
        if (powderMacroState2 == PowderMacroFeature.PowderMacroState.ESCAPING && powderMacroState != PowderMacroFeature.PowderMacroState.ESCAPING) {
            PowderMacroFeature.lastAbilityTriggerMs = System.currentTimeMillis();
        }
        if (powderMacroState2 != PowderMacroFeature.PowderMacroState.OPENING && powderMacroState == PowderMacroFeature.PowderMacroState.OPENING) {
            PowderMacroFeature.CHEST_RETARGET_COOLDOWN.reset();
            PowderMacroFeature.hasActiveLockParticle = powderMacroState2 == PowderMacroFeature.PowderMacroState.MINING;
            PowderMacroFeature.activeLockParticlePos = null;
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            self.resetMovementController();
        }
        if (powderMacroState2 == PowderMacroFeature.PowderMacroState.OPENING && powderMacroState != PowderMacroFeature.PowderMacroState.OPENING) {
            PowderMacroFeature.activeLockParticlePos = null;
        }
        if (powderMacroState != PowderMacroFeature.PowderMacroState.OPENING && powderMacroState != PowderMacroFeature.PowderMacroState.MINING) {
            PowderMacroFeature.hasActiveLockParticle = false;
        }
        if (powderMacroState != PowderMacroFeature.PowderMacroState.MINING) {
            PowderMacroFeature.isStrafingRight = false;
        }
        if (powderMacroState == PowderMacroFeature.PowderMacroState.MINING) {
            PowderMacroFeature.ACTION_STEP_COOLDOWN.reset();
            PowderMacroFeature.DIRECTION_SWITCH_COOLDOWN.reset();
            PowderMacroFeature.STRAFE_RECHECK_COOLDOWN.reset();
            PowderMacroFeature.headingAnchorPos = null;
            PowderMacroFeature.consecutiveObstructions = 0;
        }
        self.updateStateHolder(powderMacroState);
    }

    static String getStatusSubtitle(PowderMacroFeature self) {
        String fightingPrimal = PrimalFearHandlerFeature.INSTANCE.getFightingPrimal();
        if (fightingPrimal == null) {
            fightingPrimal = JerryHandlerFeature.INSTANCE.getKillingJerry();
            if (fightingPrimal == null) {
                if (!Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), self)) {
                    fightingPrimal = "Idle";
                } else if (PowderLockPicker.INSTANCE.isRunning()) {
                    fightingPrimal = "Picking Locks";
                } else if (AutoDrillRefuelTask.INSTANCE.isRunning()) {
                    fightingPrimal = "Refueling";
                } else if (AutoHotmUpgrader.INSTANCE.isRunning()) {
                    fightingPrimal = "Upgrading HOTM";
                } else {
                    switch(self.getCurrentState()) {
                        case NONE:
                            fightingPrimal = "Starting";
                            break;
                        case MINING:
                            fightingPrimal = "Mining";
                            break;
                        case DIGGING:
                            fightingPrimal = "Digging Down";
                            break;
                        case ESCAPING:
                            fightingPrimal = "Finding Stone";
                            break;
                        case OPENING:
                            fightingPrimal = "Opening Chest";
                            break;
                        case KILLING:
                            fightingPrimal = "Killing Attacker";
                            break;
                        case RETURNING:
                            fightingPrimal = "Returning";
                            break;
                        case REFUELING:
                            fightingPrimal = "Refueling";
                            break;
                        case UPGRADING_HOTM:
                            fightingPrimal = "Upgrading HOTM";
                            break;
                        default:
                            throw new NoWhenBranchMatchedException();
                    }
                }
            }
        }
        return fightingPrimal;
    }

    static BlockPos findNearestReachableStand(PowderMacroFeature self, BlockPos pos) {
        BlockPos pos2 = PowderChestGeometry.INSTANCE.findNearestStandSpot(pos, MinecraftAccessor.getPlayer().position());
        Double value = PowderChestGeometry.INSTANCE.estimateWalkDistance(WorldUtils.bottomCenterOf(pos2));
        if (value != null && !PowderChestGeometry.INSTANCE.isWalkTooDetoured(value, WorldUtils.bottomCenterOf(pos2))) {
            return pos2;
        } else {
            List list;
            String str;
            label41: {
                double value2 = MinecraftAccessor.getPlayer().blockInteractionRange();
                double value3 = self.getMaxedGreatExplorer() ? value2 : Math.min(3.0, value2);
                list = PowderChestGeometry.INSTANCE.findRankedClearableSpots(pos, MinecraftAccessor.getPlayer().position(), value3);
                if (value != null) {
                    double value4 = value.doubleValue();
                    str = "a " + PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, value4, 0, 1, null) + "-block walk round the wall away";
                    if (str != null) {
                        break label41;
                    }
                }
                str = "out of a short walk's reach";
            }
            String text = str;
            for (Pair pair : ((Iterable<kotlin.Pair>)(CollectionsKt.take(list, 4)))) {
                BlockPos pos3 = (BlockPos) pair.component1();
                int idx = ((Number) pair.component2()).intValue();
                Double value5 = PowderChestGeometry.INSTANCE.estimateWalkDistance(WorldUtils.bottomCenterOf(pos3));
                if (value5 != null) {
                    double value6 = value5;
                    if (!PowderChestGeometry.INSTANCE.isWalkTooDetoured(value6, WorldUtils.bottomCenterOf(pos3))) {
                        str = self.getMacroName();
                        String text2 = PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
                        String text3 = PowderMacroLogger.INSTANCE.resolveVarGetY(pos3);
                        String text4 = text2;
                        NebulaChatLogger.logText(str, "Chest at " + text4 + " is " + text + ", mining through " + idx + " blocks to it from " + text3 + " instead");
                        return pos3;
                    }
                }
            }
            if (PowderMacroLogger.INSTANCE.isENABLED()) {
                String text5 = "Powder Macro";
                str = PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
                int count = list.size();
                String text6 = str;
                NebulaChatLogger.logText(text5, "Chest at " + text6 + " is " + text + ", none of " + count + " spots to mine through to it from is a short walk away");
            }
            return null;
        }
    }

    static void beginEscapeToOpenStone(PowderMacroFeature self) {
        self.resetMovementController();
        BlockPos pos = PowderTunnelScanner.INSTANCE.findDigDownFloorBlock(PowderMacroFeature.lastStepY);
        if (pos == null) {
            NebulaChatLogger.logText(self.getMacroName(), "No floor left to dig, turning around");
            self.releaseMiningControls(true);
        } else {
            Double value = PowderMacroFeature.lastStepY;
            boolean flag = value == null || MinecraftAccessor.getPlayer().getY() <= value - (double) 5;
            if (!flag && !CooldownTimer.hasElapsedWithDefaults(PowderMacroFeature.ELEVATION_DRIFT_COOLDOWN, false, 1, null)) {
                PowderMacroLogger.INSTANCE.registerText("digBlock", pos, ((kotlin.jvm.functions.Function0) () -> PowderMacroFeature.formatChestDistanceLog(pos, value)));
                if (self.getNuker()) {
                    Long val = (Long) PowderMacroFeature.VISITED_TUNNEL_CELLS.get(pos);
                    if ((val != null ? val : 0L) > System.currentTimeMillis()) {
                        NebulaChatLogger.logText(self.getMacroName(), "The server put back the floor " + PowderMacroLogger.INSTANCE.resolveTextEntry(pos) + " the Nuker broke, mining on at this level");
                        self.releaseMiningControls(true);
                    } else {
                        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                        PowderMacroFeature.lastEvaluatedBlock = pos;
                    }
                } else {
                    PowderMacroFeature.rotateToBlockWithDefaults(self, pos, 0.0, ((Runnable) () -> PowderMacroFeature.onDigObstructionAimReached(pos)), 2, null);
                    self.setAttackKeyHeld(self.isCrosshairOnSolidBlock());
                }
            } else {
                if (!flag) {
                    String macroName2 = self.getMacroName();
                    String str = KotlinStdlib.durationToString(PowderMacroFeature.ELEVATION_DRIFT_COOLDOWN.getBaseDuration());
                    String text = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, MinecraftAccessor.getPlayer().getY(), 0, 1, null);
                    double value2 = value;
                    String text2 = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, value2, 0, 1, null);
                    String crosshairBlockLabel = self.getCrosshairBlockLabel();
                    String text3 = text2;
                    String text4 = text;
                    String text5 = str;
                    NebulaChatLogger.logText(macroName2, "Digging down got nowhere in " + text5 + " (y " + text4 + ", started at " + text3 + ", crosshair " + crosshairBlockLabel + "), walking away");
                } else {
                    if (PowderMacroLogger.INSTANCE.isENABLED()) {
                        String text6 = "Powder Macro";
                        NebulaChatLogger.logText(text6, "Dug down to y " + PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, MinecraftAccessor.getPlayer().getY(), 0, 1, null) + " from " + (value != null ? PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, value, 0, 1, null) : null) + ", back to the sweep");
                    }
                }
                self.releaseMiningControls(!flag);
            }
        }
    }

    static void applyPendingTurnAngle(PowderMacroFeature self) {
        if (PowderMacroFeature.pendingTurnAngle != null) {
            double value = PowderMacroFeature.pendingTurnAngle;
            Double value2 = PowderMacroFeature.pendingTurnFallbackAngle;
            PowderMacroFeature.pendingTurnAngle = null;
            PowderMacroFeature.activeEscapeSpot = null;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            BlockPos pos = PowderMacroFeature.needsInitialHeading ? PowderTunnelScanner.INSTANCE.findDigDownFloorBlock(null) : null;
            BlockPos pos2;
            if (pos != null) {
                pos2 = new BlockPos(pos.getX(), MinecraftAccessor.getPlayer().blockPosition().getY() - 5, pos.getZ());
            } else {
                pos2 = null;
            }
            BlockPos pos3 = pos2;
            if (pos3 != null && PowderMacroFeature.findBestTurnWithDefaults(self, pos3, null, 2, null) != null) {
                NebulaChatLogger.logText(self.getMacroName(), "No spot with stone around a walk reaches, digging down 5 blocks");
                self.resetElevationBaseline();
            } else {
                double value3;
                if (value2 != null) {
                    double value4 = value2.doubleValue();
                    value3 = value4 + Random.Default.nextDouble(-45.0, 45.0);
                } else {
                    value3 = value;
                }
                double value5 = value3;
                NebulaChatLogger.logText(self.getMacroName(), "No spot with stone around a walk reaches, mining on at " + PowderMacroLogger.INSTANCE.resolveTextAlt(value5) + " " + (value2 != null ? "back the way it came" : "toward the middle of " + PowderMacroFeature.currentBiomeArea));
                self.setMacroState(PowderMacroFeature.PowderMacroState.MINING);
                PowderMacroFeature.startTunnelHeadingWithDefaults(self, value5, 8, false, false, 12, null);
                self.selectMiningToolSlot();
            }
        }
    }
}
