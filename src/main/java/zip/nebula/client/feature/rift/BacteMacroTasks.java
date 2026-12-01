package zip.nebula.client.feature.rift;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import kotlin.time.TimeSource.Monotonic.ValueTimeMark;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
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
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeTriggerEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.failsafes.detector.FailsafeWarpDetector;
import zip.nebula.client.feature.failsafes.detector.VelocityFailsafeFeature;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.bacte.BacteArenaGeometry;
import zip.nebula.client.feature.rift.bacte.BacteArenaOrbitController;
import zip.nebula.client.feature.rift.bacte.BacteArenaOverlayFeature;
import zip.nebula.client.feature.rift.bacte.BacteBlasterTracker;
import zip.nebula.client.feature.rift.bacte.BacteFightTracker;
import zip.nebula.client.feature.rift.bacte.BacteFloorClearanceCache;
import zip.nebula.client.feature.rift.bacte.BacteGlobowlStriker;
import zip.nebula.client.feature.rift.bacte.BacteHazardEvaluator;
import zip.nebula.client.feature.rift.bacte.BacteMacroHudOverlay;
import zip.nebula.client.feature.rift.bacte.BacteMoveCandidate;
import zip.nebula.client.feature.rift.bacte.BacteMovementPlanner;
import zip.nebula.client.feature.rift.bacte.BacteSafetyScorer;
import zip.nebula.client.feature.rift.bacte.BacteSlimeAvoidance;
import zip.nebula.client.feature.rift.bacte.BacteSlimecopterEvader;
import zip.nebula.client.feature.rift.bacte.BacteSlimecopterTracker;
import zip.nebula.client.feature.rift.bacte.BacteTelegraphTracker;
import zip.nebula.client.feature.rift.bacte.BacteTickClock;
import zip.nebula.client.feature.rift.bacte.BacteTuningConfig;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.feature.rift.navigation.RiftZone;

/** Extracted helper routines for {@link BacteMacroFeature}. */
final class BacteMacroTasks {
    private BacteMacroTasks() {}

    static void handleBacteMacroDirect(BacteMacroFeature self, long longVal) {
        long val;
        if (BacteMacroFeature.nextTimestamp != null) {
            val = BacteMacroFeature.nextTimestamp;
        } else {
            BacteMacroFeature.nextTimestamp = longVal;
            val = longVal;
        }
        long val2 = val;
        boolean flag = BacteFootworkDriver.INSTANCE.shouldFootworkDriver();
        if (flag && BacteMacroFeature.cachedTimestamp == null) {
            BacteMacroFeature.cachedTimestamp = longVal;
            BacteMacroFeature.latestActive = false;
            BacteMacroFeature.previousActive = false;
        }
        if (flag && BacteSlimecopterEvader.INSTANCE.hasSlimecopterEvader()) {
            BacteMacroFeature.latestActive = true;
            BacteMacroFeature.primaryLastTimestamp = longVal;
        }
        if (!flag && BacteMacroFeature.cachedTimestamp != null) {
            BacteMacroFeature.cachedTimestamp = null;
            if (!BacteMacroFeature.previousActive) {
                BacteTuningConfig.INSTANCE.applySlimecopterPassed(BacteMacroFeature.latestActive);
            }
        }
        BacteTelegraphTracker.SafeSliceSector safeSliceSector = BacteTelegraphTracker.INSTANCE.getSafeSliceSector();
        if (safeSliceSector != null) {
            Long val3 = BacteMacroFeature.pendingTimestamp;
            long lastTimestamp2 = safeSliceSector.getLastTimestamp();
            if ((val3 == null || val3 != lastTimestamp2) && safeSliceSector.getLastTimestamp() >= val2) {
                BacteMacroFeature.pendingTimestamp = safeSliceSector.getLastTimestamp();
                BacteMacroFeature.initialActive = false;
            }
        }
        if (safeSliceSector == null && BacteMacroFeature.pendingTimestamp != null) {
            if (!BacteMacroFeature.initialActive) {
                BacteTuningConfig.INSTANCE.processSliceEnded();
            }
            BacteMacroFeature.pendingTimestamp = null;
        }
        AABB boundingBox = MinecraftAccessor.getPlayer().getBoundingBox();
        for (BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid : ((Iterable<BacteTelegraphTracker.SpikeSquareGrid>)(BacteTelegraphTracker.INSTANCE.getItems()))) {
            boolean matched = longVal - spikeSquareGrid.getLastTimestamp() >= 41L && longVal - spikeSquareGrid.getLastTimestamp() <= 80L;
            boolean matched2 = BacteArenaGeometry.INSTANCE.resolveBounds(boundingBox, (double) spikeSquareGrid.getCounter(), (double) spikeSquareGrid.getActiveCounter(), (double) spikeSquareGrid.getCurrentCounter() + 1.0, (double) spikeSquareGrid.getPrimaryCounter() + 1.0) < 4.0;
            if (matched && matched2 && spikeSquareGrid.getLastTimestamp() + (long) 41 >= val2) {
                BacteMacroFeature.cacheMap.putIfAbsent(spikeSquareGrid.getLastTimestamp(), true);
            }
        }
        Iterator it = BacteMacroFeature.cacheMap.entrySet().iterator();
        while (it.hasNext()) {
            Entry entry = (Entry) it.next();
            Long key = (Long) entry.getKey();
            Boolean value = (Boolean) entry.getValue();
            Iterable items2 = BacteTelegraphTracker.INSTANCE.getItems();
            boolean matched3;
            if (items2 instanceof Collection && ((Collection) items2).isEmpty()) {
                matched3 = false;
            } else {
                Iterator it2 = items2.iterator();
                matched3 = false;
                while (it2.hasNext()) {
                    Object obj = it2.next();
                    BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid2 = (BacteTelegraphTracker.SpikeSquareGrid) obj;
                    if (key != null && spikeSquareGrid2.getLastTimestamp() == key) {
                        matched3 = true;
                        break;
                    }
                }
            }
            if (!matched3) {
                it.remove();
                if (value) {
                    BacteTuningConfig.INSTANCE.processTargetSecondary();
                }
            }
        }
        Long growthEndTick = BacteFightTracker.INSTANCE.getGrowthEndTick();
        if (growthEndTick != null && growthEndTick >= val2 && (BacteMacroFeature.primaryTimestamp == null || growthEndTick != BacteMacroFeature.primaryTimestamp) && (BacteMacroFeature.secondaryTimestamp == null || growthEndTick != BacteMacroFeature.secondaryTimestamp)) {
            BacteMacroFeature.primaryTimestamp = growthEndTick;
            BacteMacroFeature.targetActive = false;
        }
        Long val4 = BacteMacroFeature.primaryTimestamp;
        if (val4 != null && longVal > val4 + 40L) {
            if (!BacteMacroFeature.targetActive) {
                BacteTuningConfig.INSTANCE.processPushLeft();
            }
            BacteMacroFeature.secondaryTimestamp = val4;
            BacteMacroFeature.primaryTimestamp = null;
        }
    }

    static Slime resolveSlime(BacteMacroFeature self, LivingEntity livingEntity2) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 eyePosition = player.getEyePosition();
        double value = player.entityInteractionRange() - 0.3;
        if (livingEntity2.getBoundingBox().distanceToSqr(eyePosition) <= value * value) {
            return null;
        } else {
            double value2 = livingEntity2.getX() - player.getX();
            double value3 = livingEntity2.getZ() - player.getZ();
            double value4 = Math.hypot(value2, value3);
            Iterable minionSlimes = BacteFightTracker.INSTANCE.getMinionSlimes();
            Collection list = new ArrayList();
            for (Object item : minionSlimes) {
                BacteFightTracker.MinionSlime minionSlime = (BacteFightTracker.MinionSlime) item;
                if (!minionSlime.isLaunched() && minionSlime.getEntity().getBoundingBox().distanceToSqr(eyePosition) <= value * value) {
                    list.add(item);
                }
            }
            minionSlimes = (List) list;
            list = new ArrayList();
            for (Object item2 : minionSlimes) {
                BacteFightTracker.MinionSlime minionSlime2 = (BacteFightTracker.MinionSlime) item2;
                double value5 = ((minionSlime2.getEntity().getX() - player.getX()) * value2 + (minionSlime2.getEntity().getZ() - player.getZ()) * value3) / value4;
                double value6 = Math.abs((minionSlime2.getEntity().getX() - player.getX()) * value3 - (minionSlime2.getEntity().getZ() - player.getZ()) * value2) / value4;
                if (value5 > 0.0 && value5 < value4 && value6 < BacteHazardEvaluator.INSTANCE.getMinionAvoidanceRadius(minionSlime2.getEntity()) + 0.6) {
                    list.add(item2);
                }
            }
            minionSlimes = (List) list;
            list = new ArrayList(CollectionsKt.collectionSizeOrDefault(minionSlimes, 10));
            for (Object item3 : minionSlimes) {
                BacteFightTracker.MinionSlime minionSlime3 = (BacteFightTracker.MinionSlime) item3;
                list.add(minionSlime3.getEntity());
            }
            List list2 = (List) list;
            if (BacteMacroFeature.activeSlime != null) {
                Slime slime2 = BacteMacroFeature.activeSlime;
                Slime slime3 = list2.contains(slime2) ? slime2 : null;
                if (slime3 != null) {
                    return slime3;
                }
            }
            Iterable iterable = list2;
            Iterator it = iterable.iterator();
            Object obj;
            if (!it.hasNext()) {
                obj = null;
            } else {
                Object item4 = it.next();
                if (!it.hasNext()) {
                    obj = item4;
                } else {
                    Slime slime4 = (Slime) item4;
                    double distSq = slime4.getBoundingBox().distanceToSqr(eyePosition);
                    do {
                        Object item5 = it.next();
                        Slime slime5 = (Slime) item5;
                        double distSq2 = slime5.getBoundingBox().distanceToSqr(eyePosition);
                        if (Double.compare(distSq, distSq2) > 0) {
                            item4 = item5;
                            distSq = distSq2;
                        }
                    } while (it.hasNext());
                    obj = item4;
                }
            }
            return (Slime) obj;
        }
    }

    static void onStart(BacteMacroFeature self, ClientTickEvent.Start start) {
        if (BacteMacroFeature.currentTargetPosition != null) {
            Vec3 vec = BacteMacroFeature.currentTargetPosition;
            String macroName2 = BacteMacroFeature.INSTANCE.getMacroName();
            String str = BacteMacroFeature.INSTANCE.formatText(vec.x);
            String text = BacteMacroFeature.INSTANCE.formatText(vec.y);
            String text2 = BacteMacroFeature.INSTANCE.formatText(vec.z);
            String text3 = text;
            String text4 = str;
            NebulaChatLogger.logText(macroName2, "Let Bacte's knockback (" + text4 + ", " + text3 + ", " + text2 + ") through the velocity failsafe");
            BacteMacroFeature.currentTargetPosition = null;
        }
        if (self.shouldBacteMacroInternal()) {
            self.updateBacteMacroDetail();
        } else if (!self.isBacteMacro()) {
            self.returnOrStop("Not in the Rift.");
        } else if (!SkyBlockProfileTracker.INSTANCE.isAltActive()) {
            self.updateBacteMacroFast();
        } else if (RiftModule.INSTANCE.getRiftZone() == RiftZone.Oubliette) {
            self.handleText("Sent to the Oubliette, leaving the Rift to get out.");
        } else if (!BacteArenaOverlayFeature.INSTANCE.isShowOverlay()) {
            self.updateBacteMacroHelper();
        } else {
            BacteMacroFeature.lastMarkedAt = null;
            long lastTimestamp2 = BacteArenaOverlayFeature.INSTANCE.getLastTimestamp();
            if (self.shouldBacteMacroDirect()) {
                self.updateBacteMacroPass();
            } else {
                self.handleBacteMacroDirect(lastTimestamp2);
                if (self.shouldBacteMacroCached()) {
                    self.updateWalkingInto();
                } else {
                    if (BacteMacroFeature.nextActive) {
                        BacteMacroFeature.nextActive = false;
                        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                    }
                    BacteHazardEvaluator.INSTANCE.setIgnoreSlimecopterAndMinions(false);
                    BacteArenaOrbitController.INSTANCE.setActive(false);
                    if (BacteMacroFeature.activeTargetPosition != null) {
                        BacteMacroFeature.starting = "Lining up the Aspect of the Leech";
                        self.updateBacteMacroLocal();
                        BacteFootworkDriver.INSTANCE.setComponent(new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null));
                    } else {
                        BacteMacroFeature.slime = null;
                        BacteMacroFeature.livingEntity = null;
                        BacteArenaOrbitController.INSTANCE.setTargetPosition(null);
                        switch(BacteFightTracker.INSTANCE.getFightState()) {
                            case GONE:
                            case KILLED:
                                self.handleBacteMacro(lastTimestamp2);
                                break;
                            case FEEDING:
                                self.handleBacteMacroFast(lastTimestamp2);
                                break;
                            case FIGHTING:
                                self.handleBacteMacroActive(lastTimestamp2);
                                break;
                            default:
                                throw new NoWhenBranchMatchedException();
                        }
                        if (BacteMacroFeature.slime == null) {
                            self.updateBacteMacroSafe();
                        }
                    }
                }
            }
        }
    }

    static void onReceive(BacteMacroFeature self, ChatEvent.Receive receive) {
        String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        long lastTimestamp2 = BacteArenaOverlayFeature.INSTANCE.getLastTimestamp();
        MatchResult match = BacteMacroFeature.DURATION_SECONDS_REGEX.matchEntire(str);
        if (match != null) {
            String text = (String) match.getGroupValues().get(1);
            switch(text.hashCode()) {
                case -299282235:
                    if (text.equals("Slimecopter")) {
                        BacteMacroFeature.previousActive = true;
                        if (lastTimestamp2 - BacteMacroFeature.primaryLastTimestamp >= 30L) {
                            NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), "Slimecopter hit without a hop, not learned from");
                        } else if (!BacteSlimecopterEvader.INSTANCE.isPrimaryActive()) {
                            NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), "Slimecopter hit through a hop with no clean window, not learned from");
                        } else {
                            LocalPlayer player = MinecraftAccessor.getPlayer();
                            BacteTuningConfig.INSTANCE.applyHitBy(((player != null) && (!player.onGround())));
                        }
                    }
                    break;
                case 79973746:
                    if (text.equals("Slice")) {
                        BacteMacroFeature.initialActive = true;
                        BacteTelegraphTracker.SafeSliceSector safeSliceSector = BacteTelegraphTracker.INSTANCE.getSafeSliceSector();
                        LocalPlayer player2 = MinecraftAccessor.getPlayer();
                        if (safeSliceSector != null && player2 != null) {
                            if (!BacteTelegraphTracker.SafeSliceSector.canSafeSliceSector(safeSliceSector, player2.getX(), player2.getZ(), 0.0, 4, null)) {
                                NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), "Slice hit outside the safe square, not learned from");
                            } else {
                                BacteTuningConfig.INSTANCE.processHitByPrimary();
                            }
                        } else {
                            NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), "Slice hit with no safe square known, not learned from");
                        }
                    }
                    break;
                case 80093158:
                    if (text.equals("Spike")) {
                        final kotlin.jvm.functions.Function2 captured1 = (longVal, boolVal) -> BacteMacroFeature.canTimestamp((java.lang.Long) longVal, (java.lang.Boolean) boolVal);
                        BacteMacroFeature.cacheMap.replaceAll(((java.util.function.BiFunction) (arg, obj) -> BacteMacroFeature.dispatchComposeContent(captured1, arg, obj)));
                        if (lastTimestamp2 - BacteMacroFeature.previousLastTimestamp < 60L) {
                            NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), "Spike hit after a knockback, not learned from");
                        } else {
                            BacteTuningConfig.INSTANCE.processHitBy();
                        }
                    }
            }
        } else {
            if (str.startsWith("\u26a0 Get back in the arena or you will DIE")) {
                self.handleBacteMacroCached(lastTimestamp2);
            } else if (Objects.equals(str, "BACTE DOWN!")) {
                self.updateBacteMacroNow();
            } else if (str.startsWith("[Important] This server will restart soon")) {
                self.handleText("The server is restarting, moving to another one.");
            } else if (str.startsWith("You haven't unlocked this fast travel destination!") && BacteMacroFeature.activeCounter > 0) {
                self.handleTextSafe("Can't leave the Rift, /warp wizard isn't unlocked.");
            } else {
                MatchResult match2 = KotlinStringUtils.regexFind(BacteMacroFeature.NUMERIC_REGEX, str);
                if (match2 != null) {
                    MatchResult match3 = match2;
                    BacteMacroFeature.fragmentsStat.applyDistance(Double.parseDouble((String) match3.getGroupValues().get(1)));
                }
            }
        }
    }

    static void handleBacteMacroActive(BacteMacroFeature self, long longVal) {
        String str = null;
        BacteMacroFeature.secondaryActive = false;
        self.updateBacteMacroInternal();
        self.updateBacteMacroActive();
        if (BacteFightTracker.INSTANCE.getBossPhase() == BacteFightTracker.BossPhase.BACTE) {
            self.handleBacteMacroNow(longVal);
        } else {
            Slime bossEntity = BacteFightTracker.INSTANCE.getBossEntity();
            if (bossEntity != null) {
                Slime slime2 = bossEntity;
                bossEntity = (BacteFightTracker.INSTANCE.isBossVulnerable() || BacteFightTracker.INSTANCE.isBossShrinking()) && BacteMacroFeature.INSTANCE.isLivingEntity(slime2) && BacteMacroFeature.INSTANCE.hasLivingEntity(slime2) ? slime2 : null;
            } else {
                bossEntity = null;
            }
            Slime slime3 = bossEntity;
            boolean hasArenaOrbit = BacteArenaOrbitController.INSTANCE.hasArenaOrbit(longVal);
            LivingEntity livingEntity2 = slime3 == null && !hasArenaOrbit ? self.resolveLivingEntity() : null;
            List list;
            if (slime3 == null && !hasArenaOrbit && livingEntity2 == null) {
                Iterable tentacles = BacteFightTracker.INSTANCE.getTentacles();
                Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(tentacles, 10));
                for (Object item : tentacles) {
                    BacteFightTracker.Tentacle tentacle = (BacteFightTracker.Tentacle) item;
                    list2.add(new BacteGlobowlStriker.TentacleTarget(tentacle.getBaseSegment(), "a tentacle (" + tentacle.getHitCount() + " hits)"));
                }
                list = (List) list2;
            } else {
                list = CollectionsKt.emptyList();
            }
            List list3 = list;
            if (!self.canBacteMacro(longVal, !list3.isEmpty()) && !self.isItems(BacteGlobowlStriker.INSTANCE.hasGlobowlStriker(), list3, longVal)) {
                label102: {
                    BacteFightTracker.BossPhase bossPhase = BacteFightTracker.INSTANCE.getBossPhase();
                    if (bossPhase != null) {
                        str = bossPhase.getDisplayName();
                        if (str != null) {
                            break label102;
                        }
                    }
                    str = "Bacte";
                }
                String text = str;
                if (hasArenaOrbit) {
                    BacteMacroFeature.starting = "Close to Bacte for its push";
                    self.handleBacteMacroSafe(longVal);
                } else if (slime3 != null && BacteFightTracker.INSTANCE.isBossVulnerable()) {
                    self.handleLivingEntity(slime3, "Hitting the vulnerable " + text);
                } else if (slime3 != null) {
                    self.handleLivingEntity(slime3, "Closing in on the shrinking " + text);
                } else if (livingEntity2 != null) {
                    self.handleLivingEntity(livingEntity2, "Fighting a Blobbercyst");
                } else if (!list3.isEmpty() && self.canItems(list3, longVal)) {
                    BacteMacroFeature.starting = "Knocking a Globowl into " + BacteGlobowlStriker.INSTANCE.getText();
                } else {
                    self.handleWaiting(longVal);
                }
                self.updateBacteMacroFallback();
            }
        }
    }

    static boolean isSafeSliceSector(BacteMacroFeature self, BacteTelegraphTracker.SafeSliceSector safeSliceSector, Vec3 vec, double doubleVal, boolean flag, long longVal) {
        Long val = BacteMacroFeature.timestamp;
        long lastTimestamp2 = safeSliceSector.getLastTimestamp();
        if (val == null || val != lastTimestamp2 || doubleVal < BacteMacroFeature.activeThreshold - 1.0) {
            BacteMacroFeature.timestamp = safeSliceSector.getLastTimestamp();
            BacteMacroFeature.activeThreshold = doubleVal;
            BacteMacroFeature.currentLastTimestamp = longVal;
        }
        boolean matched = longVal - BacteMacroFeature.currentLastTimestamp >= 15L;
        if ((matched || flag) && !(doubleVal < 2.0)) {
            if (BacteMacroFeature.activeTargetPosition != null) {
                return true;
            } else if (!self.getUseLeech() || BacteFootworkDriver.INSTANCE.shouldFootworkDriver() || !CooldownTimer.hasElapsedWithDefaults(BacteMacroFeature.activeCooldownTimer, false, 1, null)) {
                return false;
            } else if (ActionBarStatsParser.INSTANCE.getFallbackCount() < 80) {
                return false;
            } else {
                String[] strs = new String[] { "ASPECT_OF_THE_LEECH" };
                Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
                if (intVal != null) {
                    int idx = intVal;
                    LocalPlayer player = MinecraftAccessor.getPlayer();
                    Vec3 vec2 = new Vec3(vec.x - player.getX(), 0.0, vec.z - player.getZ()).normalize();
                    Vec3 vec3 = BacteSlimecopterEvader.INSTANCE.resolvePosition(player.position(), vec2, 5.0);
                    if (vec3 == null) {
                        return false;
                    } else {
                        Vec3 vec4 = vec3;
                        boolean matched2 = Math.hypot(vec.x - vec4.x, vec.z - vec4.z) <= doubleVal - 1.0;
                        if (matched2 && BacteArenaOverlayFeature.INSTANCE.canPosition(vec4, BacteHazardEvaluator.INSTANCE.getArenaEdgeMargin()) && BacteArenaOrbitController.INSTANCE.isPosition(vec4) && !BacteArenaOrbitController.INSTANCE.canPositionNow(vec4)) {
                            String str = matched ? "no headway for " + (longVal - BacteMacroFeature.currentLastTimestamp) + "t" : "the cut in " + (safeSliceSector.getActiveLastTimestamp() - longVal) + "t";
                            NebulaChatLogger.logText(self.getMacroName(), "Leeching into the slice's safe area, " + str);
                            BacteMacroFeature.currentLastTimestamp = longVal;
                            BacteMacroFeature.activeTargetPosition = vec2;
                            BacteMacroFeature.targetLastTimestamp = longVal;
                            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "bacte-leech", null, 4, null);
                            return true;
                        } else {
                            self.handleTextDirect("No headway into the slice's safe area, and the leech can't land anywhere better");
                            return false;
                        }
                    }
                } else {
                    return false;
                }
            }
        } else {
            return false;
        }
    }
}
