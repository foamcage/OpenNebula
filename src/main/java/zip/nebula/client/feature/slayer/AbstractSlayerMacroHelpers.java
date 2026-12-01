package zip.nebula.client.feature.slayer;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.MutableState;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.serialization.json.JsonElementBuildersKt;
import kotlinx.serialization.json.JsonObjectBuilder;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team.Visibility;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.healing.AutoHealPolicy;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.healing.HealingItemParser;
import zip.nebula.client.feature.combat.healing.HealingItemType;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.combat.core.WitherImpactController;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.misc.general.AutoSellFeature;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.combat.SlayerModule;
import zip.nebula.client.network.http.HypixelElectionService;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.area.SkyblockRealm;
import zip.nebula.client.skyblock.item.ArrowQuiverRefillTask;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.skyblock.wardrobe.WardrobeSwapperTask;
import zip.nebula.client.ui.hud.overlay.ToastNotificationManager;
import zip.nebula.client.util.entity.HypixelMobTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.KeyMovementController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.scores.Team;
import zip.nebula.client.feature.slayer.core.HotbarHeal;
import zip.nebula.client.feature.slayer.core.MaddoxSettings;
import zip.nebula.client.feature.slayer.core.MaddoxTarget;
import zip.nebula.client.feature.slayer.core.SlayerBossMatcher;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.core.SlayerCleaveHelper;
import zip.nebula.client.feature.slayer.core.SlayerConsumableRestocker;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.core.SlayerQuestStage;
import zip.nebula.client.feature.slayer.core.SlayerShurikenHandler;
import zip.nebula.client.feature.slayer.core.SlayerShurikenSwapper;
import zip.nebula.client.feature.slayer.core.SlayerTapHandler;
import zip.nebula.client.feature.slayer.core.TwilightArrowPoisonManager;
import zip.nebula.client.feature.slayer.hud.PowerOrbAreaTracker;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.feature.slayer.hud.SlayerMinibossTracker;
import zip.nebula.client.feature.slayer.inferno.InfernoVanquisherWatcher;

/** Extracted helper routines for {@link AbstractSlayerMacro}. */
final class AbstractSlayerMacroHelpers {
    private AbstractSlayerMacroHelpers() {}

    static LivingEntity getEntity(AbstractSlayerMacro self) {
        Vec3 vec2 = MinecraftAccessor.getPlayer().position();
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level != null) {
            LevelEntityGetter levelEntityGetter = MobHeadTextureUtil.computeLevelEntityGetter(level);
            if (levelEntityGetter != null) {
                Iterable all = levelEntityGetter.getAll();
                if (all != null) {
                    Collection list = new ArrayList();
                    for (Object item : all) {
                        Entity entity2 = (Entity) item;
                        if (self.classValue.isInstance(entity2) && !(entity2 instanceof ArmorStand) && !(entity2 instanceof Player)) {
                            list.add(item);
                        }
                    }
                    Iterable iterable = (List) list;
                    Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                    for (Object item2 : iterable) {
                        Entity entity3 = (Entity) item2;
                        list2.add((LivingEntity) self.classValue.cast(entity3));
                    }
                    Iterable iterable2 = (List) list2;
                    Collection list3 = new ArrayList();
                    for (Object item3 : iterable2) {
                        boolean flag;
                        label127: {
                            LivingEntity livingEntity = (LivingEntity) item3;
                            if (!MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity) && !livingEntity.isInvisible() && WorldUtils.horizontalDistance(livingEntity.position(), vec2) > 20.0 && self.cache.getIfPresent(livingEntity) == null) {
                                Iterable primarySpawnPoints = self.getPrimarySpawnPoints();
                                if (primarySpawnPoints instanceof Collection && ((Collection) primarySpawnPoints).isEmpty()) {
                                    flag = true;
                                } else {
                                    Iterator it = primarySpawnPoints.iterator();
                                    flag = true;
                                    while (it.hasNext()) {
                                        Object obj = it.next();
                                        SpatialRegion spatialRegion = (SpatialRegion) obj;
                                        if (spatialRegion.containsPoint(livingEntity.position())) {
                                            flag = false;
                                            break;
                                        }
                                    }
                                }
                                if (flag) {
                                    SlayerBossMatcher entry = SlayerQuestTracker.INSTANCE.getEntry();
                                    if ((!(entry != null) || (!entry.isBossEntity(livingEntity))) && !self.canHandleEntity(livingEntity) && HypixelMobTracker.INSTANCE.getMobName(livingEntity) == null && self.canTargetSlayerEntity(livingEntity)) {
                                        flag = true;
                                        break label127;
                                    }
                                }
                            }
                            flag = false;
                        }
                        if (flag) {
                            list3.add(item3);
                        }
                    }
                    Iterable iterable3 = (List) list3;
                    Iterator it2 = iterable3.iterator();
                    Object item4;
                    if (!it2.hasNext()) {
                        item4 = null;
                    } else {
                        Object item5 = it2.next();
                        if (!it2.hasNext()) {
                            item4 = item5;
                        } else {
                            LivingEntity livingEntity2 = (LivingEntity) item5;
                            double horizDist = WorldUtils.horizontalDistance(livingEntity2.position(), vec2);
                            do {
                                Object item6 = it2.next();
                                LivingEntity livingEntity3 = (LivingEntity) item6;
                                double horizDist2 = WorldUtils.horizontalDistance(livingEntity3.position(), vec2);
                                if (Double.compare(horizDist, horizDist2) > 0) {
                                    item5 = item6;
                                    horizDist = horizDist2;
                                }
                            } while (it2.hasNext());
                            item4 = item5;
                        }
                    }
                    return (LivingEntity) item4;
                }
            }
        }
        return null;
    }

    static void resetState(AbstractSlayerMacro self) {
        if (self.mode != AbstractSlayerMacro.Mode.UseItems) {
            self.lookupMap.clear();
            self.enabledPrimary = false;
        }
        Integer intVal;
        Vec3 vec2;
        label89: {
            intVal = self.getIndex();
            if (intVal != null) {
                int idx = intVal.intValue();
                Integer intVal2 = self.items.contains(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(idx))) ? intVal : null;
                if (intVal2 != null) {
                    idx = intVal2.intValue();
                    vec2 = self.getVec();
                    break label89;
                }
            }
            vec2 = null;
        }
        Vec3 vec3 = vec2;
        AbstractSlayerMacro.processAbstractSlayerMacro(self, null, false, vec3, 3, null);
        switch(self.mode) {
            case None:
                return;
            case UseItems:
                if (self.tickCounter > 0) {
                    return;
                } else if (intVal != null) {
                    if (vec3 != null && self.contextExtra != null && !new PositionAim(vec3).isAimWithinTolerance(MinecraftAccessor.getPlayer().getEyePosition(), Rotation.COMPANION.getRotationSecondary())) {
                        return;
                    } else {
                        if (HotbarSlotStack.INSTANCE.isText("slayer-orb")) {
                            return;
                        }
                        self.applyCount(intVal);
                        return;
                    }
                } else {
                    if (!self.isReadyExtra() && !self.isReadyFallback()) {
                        self.applyMode(AbstractSlayerMacro.Mode.WardrobeChange);
                        return;
                    }
                    return;
                }
            case WardrobeChange:
                if (self.getContext().isAllowStrafe() && SlayerMainFeature.INSTANCE.getChangeSetup() != 0 && !self.enabledNext) {
                    if (self.tickCounter > 0) {
                        return;
                    }
                    switch(SlayerMainFeature.INSTANCE.getChangeSetup()) {
                        case 1:
                            WardrobeSwapperTask.INSTANCE.applyCountPrimary(SlayerMainFeature.INSTANCE.getSetupSlotForKillingBoss().intValue(), new WardrobeSwapperTask.WardrobeSettings(((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.onAbstractSlayerMacroPrimary(self)), ((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.onAbstractSlayerMacroPending(self))));
                            break;
                        case 2:
                            LoadoutSwapperTask.INSTANCE.applyCount(SlayerMainFeature.INSTANCE.getSetupSlotForKillingBoss().intValue(), new LoadoutSwapperTask.LoadoutSettings(((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.onAbstractSlayerMacroSecondary(self)), ((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.onAbstractSlayerMacroFinal(self))));
                    }
                    return;
                }
                if (self.enabledNext) {
                    NebulaChatLogger.logText(self.getMacroName(), "Returning from cocoon, skipping wardrobe swap (killing armor already equipped).");
                    self.enabledNext = false;
                }
                self.applyMode(AbstractSlayerMacro.Mode.None);
                self.transitionSlayerPhase(AbstractSlayerMacro.Phase.FightBoss);
                AbstractSlayerMacro.SlayerMacroHelpers.getMOVEMENT_CONTROLLER().releaseMovementKeys(true);
                InputController.INSTANCE.releaseMovementKeys();
                return;
            default:
                throw new NoWhenBranchMatchedException();
        }
    }

    static void moveAwayFromPosition(AbstractSlayerMacro self, Vec3 vec2, boolean flag, Vec3 vec3) {
        if (vec2 != null && (!flag || SlayerBossEntityTracker.INSTANCE.getLivingEntity() == null)) {
            double horizDist = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), vec2);
            if (horizDist > 16.0) {
                self.updateStateAux();
                self.vecPrimary = null;
                if (!Objects.equals(vec2, self.vec)) {
                    PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromVec3(vec2), null, new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> AbstractSlayerMacro.onAbstractSlayerMacroPrimary(self, vec2, (java.lang.String) str))), null, 10, null);
                }
            } else {
                double bossEngagementDistance = self.getBossEngagementDistance();
                double bossRetreatDistance = self.getBossRetreatDistance();
                if (!(horizDist > bossRetreatDistance) || Objects.equals(vec2, self.vec) || !Objects.equals(vec2, self.vecPrimary) && JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec2, null, 2, null).getYaw(), 0.0, false, 0, 0.0, 0, null, 126, null)) {
                    self.vecPrimary = null;
                    PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                    Float amount = null;
                    if (horizDist > bossRetreatDistance) {
                        NebulaChatLogger.logText(self.getMacroName(), "Boss is spawning, moving to spawn location.");
                        amount = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec2, null, 2, null).getYaw();
                    } else if (horizDist <= bossEngagementDistance) {
                        NebulaChatLogger.logText(self.getMacroName(), "Too close to boss spawn location.");
                        amount = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec2, null, 2, null).copy(180.0F, 0.0F).getYaw();
                    } else {
                        NebulaChatLogger.logText(self.getMacroName(), "Optimal distance from boss spawn position");
                    }
                    if (amount != null && JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, amount, 0.0, false, 0, 0.0, 0, null, 126, null)) {
                        KeyMovementController.moveAlongYawDefault(AbstractSlayerMacro.SlayerMacroHelpers.getMOVEMENT_CONTROLLER(), amount, MinecraftAccessor.getPlayer().getYRot(), false, self.count > 0, false, 20, null);
                    } else {
                        if (amount != null) {
                            NebulaChatLogger.logText(self.getMacroName(), "No safe walk that way, standing still");
                        }
                        KeyMovementController.applyKeyStatesDefault(AbstractSlayerMacro.SlayerMacroHelpers.getMOVEMENT_CONTROLLER(), null, null, null, null, null, self.count > 0, null, 95, null);
                        InputController.INSTANCE.releaseMovementKeys();
                    }
                    Vec3 vec4 = MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer());
                    double value = RangesKt.coerceIn(0.5 + (vec4.distanceTo(vec2) - bossEngagementDistance) / bossRetreatDistance * 0.5, 0.5, 1.0);
                    PositionAim positionAim = null;
                    Vec3 vec5 = vec3;
                    if (vec3 == null) {
                        vec5 = vec2;
                    }
                    positionAim = new PositionAim(vec5);
                    self.contextExtra = RotationController.invokeWithDefaults(RotationController.INSTANCE, positionAim, new AimSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue() * value), false, 4, null);
                } else {
                    if (!Objects.equals(vec2, self.vecPrimary)) {
                        NebulaChatLogger.logText(self.getMacroName(), "No straight walk to the spawn location, pathfinding to it");
                    }
                    self.vecPrimary = vec2;
                    self.updateStateAux();
                    InputController.INSTANCE.releaseMovementKeys();
                    AbstractSlayerMacro.SlayerMacroHelpers.getMOVEMENT_CONTROLLER().releaseMovementKeys(self.count == 0);
                    PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromVec3(vec2), null, new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> AbstractSlayerMacro.onAbstractSlayerMacro(self, vec2, (java.lang.String) str))), null, 10, null);
                }
            }
        } else {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            self.updateStateAux();
            self.vecPrimary = null;
        }
    }

    static boolean canHandleVillager(AbstractSlayerMacro self, Villager villager2) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        } else {
            LocalPlayer player2 = player;
            ArmorStand armorStand = MobHeadTextureUtil.resolveArmorStandForEntity(villager2);
            if (armorStand != null) {
                Component customName = armorStand.getCustomName();
                if (customName != null) {
                    String text = customName.getString();
                    if (text != null) {
                        String str = text;
                        Vec3 vec2 = villager2.position();
                        if (StringsKt.contains(str, "Jerry", true) && MobHeadTextureUtil.matchesPlayer(player2, str) && !MobHeadTextureUtil.matchesEntityPrimaryAlt(villager2) && !villager2.isInvisible() && vec2.distanceTo(player2.position()) <= 256.0 && self.cache.getIfPresent(villager2) == null) {
                            Iterable primarySpawnPoints = self.getPrimarySpawnPoints();
                            boolean flag;
                            if (primarySpawnPoints instanceof Collection && ((Collection) primarySpawnPoints).isEmpty()) {
                                flag = true;
                            } else {
                                Iterator it = primarySpawnPoints.iterator();
                                flag = true;
                                while (it.hasNext()) {
                                    Object obj = it.next();
                                    SpatialRegion spatialRegion = (SpatialRegion) obj;
                                    if (spatialRegion.containsPoint(vec2)) {
                                        flag = false;
                                        break;
                                    }
                                }
                            }
                            if (flag && !self.canHandleEntity(villager2)) {
                                return true;
                            }
                        }
                        return false;
                    }
                }
            }
            return false;
        }
    }

    static Villager getVillager(AbstractSlayerMacro self) {
        Villager villager2 = self.villager;
        if (villager2 != null) {
            Villager villager3 = self.canHandleVillager(villager2) ? villager2 : null;
            if (villager3 != null) {
                return villager3;
            }
        }
        self.villager = null;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        } else {
            LocalPlayer player2 = player;
            Vec3 vec2 = player2.position();
            Villager villager4 = null;
            double MAX_VALUE = Double.MAX_VALUE;
            ClientLevel level = MinecraftAccessor.getLevel();
            if (level != null) {
                LevelEntityGetter levelEntityGetter = MobHeadTextureUtil.computeLevelEntityGetter(level);
                if (levelEntityGetter != null) {
                    LevelEntityGetter levelEntityGetter2 = levelEntityGetter;
                    for (Entity entity2 : ((Iterable<Entity>)(levelEntityGetter2.getAll()))) {
                        Villager villager5 = entity2 instanceof Villager ? (Villager) entity2 : null;
                        if (entity2 instanceof Villager) {
                            Villager villager6 = villager5;
                            if (self.canHandleVillager(villager6)) {
                                double distance = villager6.position().distanceTo(vec2);
                                if (distance < MAX_VALUE) {
                                    villager4 = villager6;
                                    MAX_VALUE = distance;
                                }
                            }
                        }
                    }
                    return villager4;
                }
            }
            return null;
        }
    }

    static void processAbstractSlayerMacroSecondary(AbstractSlayerMacro abstractSlayerMacro) {
        int selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
        boolean flag;
        if (abstractSlayerMacro.entity != null) {
            LivingEntity entity2 = abstractSlayerMacro.entity;
            flag = abstractSlayerMacro.shouldUseSupportItem(entity2);
        } else {
            flag = false;
        }
        label41: {
            if (flag && selectedSlot != abstractSlayerMacro.getSlayerHealSlot(abstractSlayerMacro.entity)) {
                Integer intVal = abstractSlayerMacro.resolveIndexForEntity(abstractSlayerMacro.entity);
                if (intVal == null) {
                    break label41;
                }
                if (selectedSlot != intVal) {
                    break label41;
                }
            }
            if (abstractSlayerMacro.entity != null) {
                LivingEntity entity3 = abstractSlayerMacro.entity;
                abstractSlayerMacro.cacheSecondary.put(entity3.position(), Unit.INSTANCE);
                abstractSlayerMacro.cache.put(entity3, Unit.INSTANCE);
                NebulaChatLogger.logText("Killed, delaying aotv usage");
                FireVeilController.INSTANCE.getCooldownTimer().shiftMarkForward(DurationKt.toDuration(1.5, DurationUnit.SECONDS));
            }
            abstractSlayerMacro.clearRuntimeState();
            return;
        }
        NebulaChatLogger.logText("One tapped with wrong weapon, hitting until killed");
    }

    static boolean isReadySecondary(AbstractSlayerMacro self) {
        Villager villager2 = self.getVillager();
        if (villager2 == null) {
            return false;
        } else {
            Villager villager3 = villager2;
            self.entity = null;
            self.villager = villager3;
            int idx = SlayerMainFeature.INSTANCE.getKillingMobsWeaponSlot().intValue() - 1;
            if (!ActionLockRegistry.INSTANCE.isAnyLockActive() && !HotbarSlotStack.INSTANCE.isCount(idx, "slayer-killingmobsweapon")) {
                HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "slayer-killingmobsweapon", null, 4, null);
            }
            CombatTarget combatTarget = CombatTargetExtensions.asCombatTarget(villager3);
            MeleeCombatStrategy jump2 = self.jump;
            boolean useAotvAbility = SlayerMainFeature.INSTANCE.getUseAotvAbility();
            RotationSettings rotationSettings = new RotationSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue(), true);
            List secondarySpawnPoints = self.getSecondarySpawnPoints();
            PathfindingEngine.Settings settings = new PathfindingEngine.Settings(new WalkSettings(null, false, null, false, true, false, null, null, false, 0.0, null, 2031, null));
            Runnable task = () -> AbstractSlayerMacro.processVillager(villager3);
            Runnable task2 = () -> AbstractSlayerMacro.processAbstractSlayerMacroAlt(self, idx, villager3);
            Runnable task3 = () -> AbstractSlayerMacro.processVillager(villager3, self);
            Runnable task4 = () -> AbstractSlayerMacro.processAbstractSlayerMacro(self, villager3);
            FireVeilController.INSTANCE.updateFB(combatTarget, new FireVeilController.CombatSettings(jump2, false, useAotvAbility, rotationSettings, settings, secondarySpawnPoints, task, task2, task3, task4));
            return true;
        }
    }

    static void performSlayerAttack(AbstractSlayerMacro self) {
        if (!self.isReadySecondary()) {
            if (self.refreshSlayerTargets()) {
                int slayerHealSlot = self.getSlayerHealSlot(self.entity);
                if (!ActionLockRegistry.INSTANCE.isAnyLockActive() && self.resolveIndexForEntity(self.entity) == null && !HotbarSlotStack.INSTANCE.isCount(slayerHealSlot, "slayer-killingmobsweapon")) {
                    HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, slayerHealSlot, "slayer-killingmobsweapon", null, 4, null);
                }
                CombatTarget combatTarget = CombatTargetExtensions.asCombatTarget(self.entity);
                CombatStrategy combatStrategy = self.selectCombatStance(self.entity);
                boolean flag = self.shouldUseSupportItem(self.entity);
                boolean useAotvAbility = SlayerMainFeature.INSTANCE.getUseAotvAbility();
                boolean fireVeilUsage = SlayerMainFeature.INSTANCE.getFireVeilUsage();
                boolean fireVeilNearMobs = SlayerMainFeature.INSTANCE.getFireVeilNearMobs();
                boolean isReadyForBossSwap = self.isReadyForBossSwap();
                RotationSettings rotationSettings = new RotationSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue(), true);
                List secondarySpawnPoints = self.getSecondarySpawnPoints();
                PathfindingEngine.Settings settings = new PathfindingEngine.Settings(new WalkSettings(null, false, null, false, true, false, null, null, false, 0.0, null, 2031, null));
                Runnable task = () -> AbstractSlayerMacro.processAbstractSlayerMacro(self);
                Runnable task2 = () -> AbstractSlayerMacro.processAbstractSlayerMacroSecondary(self);
                Runnable task3 = () -> AbstractSlayerMacro.processAbstractSlayerMacroActive(self);
                Runnable task4 = () -> AbstractSlayerMacro.processAbstractSlayerMacroCached(self);
                FireVeilController.INSTANCE.updateFB(combatTarget, new FireVeilController.CombatSettings(combatStrategy, flag, useAotvAbility, fireVeilUsage, fireVeilNearMobs, isReadyForBossSwap, rotationSettings, settings, secondarySpawnPoints, task, task2, task3, task4, ((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.computeEntity(self)), ((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.computeItems(self))));
            }
        }
    }

    static boolean canEngageSlayerCombat(AbstractSlayerMacro self) {
        if (!self.getContext().isAllowStrafe()) {
            return false;
        } else if (WardrobeSwapperTask.INSTANCE.isRunning() || LoadoutSwapperTask.INSTANCE.isRunning()) {
            return true;
        } else if (SlayerMainFeature.INSTANCE.getChangeSetup() != 0 && SlayerMainFeature.INSTANCE.getSwapSetupIfHealthUnder().intValue() != 0 && self.phase == AbstractSlayerMacro.Phase.FightBoss && !MobHeadTextureUtil.matchesEntityPrimaryAlt(SlayerBossEntityTracker.INSTANCE.getLivingEntity())) {
            if (!(SlayerBossEntityTracker.INSTANCE.getLivingEntityAlt() >= (double) SlayerMainFeature.INSTANCE.getSwapSetupIfHealthUnder().intValue()) && !self.enabledFallback) {
                NebulaChatLogger.logText(self.getMacroName(), "Boss health is under " + SlayerMainFeature.INSTANCE.getSwapSetupIfHealthUnder().intValue() + "%, swapping setup.");
                switch(SlayerMainFeature.INSTANCE.getChangeSetup()) {
                    case 1:
                        WardrobeSwapperTask.INSTANCE.applyCountPrimary(SlayerMainFeature.INSTANCE.getSetupSlotIfHealthUnder().intValue(), new WardrobeSwapperTask.WardrobeSettings(((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.onAbstractSlayerMacroFallback(self)), ((kotlin.jvm.functions.Function0) AbstractSlayerMacro::runCallbackPrimary)));
                        break;
                    case 2:
                        LoadoutSwapperTask.INSTANCE.applyCount(SlayerMainFeature.INSTANCE.getSetupSlotIfHealthUnder().intValue(), new LoadoutSwapperTask.LoadoutSettings(((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.onAbstractSlayerMacroExtra(self)), ((kotlin.jvm.functions.Function0) AbstractSlayerMacro::runCallback)));
                }
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    static void updateStateAlt(AbstractSlayerMacro self) {
        Vec3 position = InfernoVanquisherWatcher.INSTANCE.getPosition();
        if (position != null) {
            Vec3 vec2 = position;
            self.entity = null;
            self.entityPrimary = null;
            FireVeilController.INSTANCE.stopIfRunning();
            double horizDist = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), vec2);
            if (horizDist > 4.0) {
                if (!self.enabledSecondary || !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                    self.enabledSecondary = true;
                    NebulaChatLogger.logText(self.getMacroName(), "Walking to the Vanquisher's spot " + NebulaRuntime.computeDistance(horizDist, 1) + " away");
                    PathfindingEngine.handlePathfindingEngineExtra(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromVec3(vec2), self.getTravelConfig(), new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> AbstractSlayerMacro.onLabel((java.lang.String) str)), 2.0), null, 8, null);
                }
            } else {
                self.updateStateFallback();
                if (InfernoVanquisherWatcher.INSTANCE.checkTimestamp()) {
                    InfernoVanquisherWatcher.INSTANCE.setPosition("nothing at its spot");
                }
            }
        }
    }

    static Unit onLabel(String str, AbstractSlayerMacro abstractSlayerMacro, int idx) {
        InputController.INSTANCE.rightClick();
        PowerOrbAreaTracker.INSTANCE.applyText(str);
        abstractSlayerMacro.lookupMap.put(str, idx);
        Integer index = abstractSlayerMacro.getIndex();
        if (index != null) {
            Integer intVal = index;
            int index2 = intVal.intValue();
            index = !abstractSlayerMacro.items.contains(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(index2))) ? intVal : null;
        } else {
            index = null;
        }
        Integer intVal2 = index;
        if (intVal2 == null) {
            HotbarSlotStack.INSTANCE.processCount(idx, "slayer-orb");
        } else {
            abstractSlayerMacro.applyCount(intVal2);
        }
        return Unit.INSTANCE;
    }

    static void updateStateExtra(AbstractSlayerMacro self) {
        NebulaChatLogger.logText("Auto slayer: " + SlayerQuestTracker.INSTANCE.isSecondaryActive() + ", received message: " + SlayerQuestTracker.INSTANCE.isActive());
        if (self.enabledAux) {
            self.updateStateActive();
        } else if (SlayerQuestTracker.INSTANCE.isAltActive() || SlayerQuestTracker.INSTANCE.isActive()) {
            if (SlayerQuestTracker.INSTANCE.isSecondaryActive()) {
                self.applyNoneOption(AbstractSlayerMacro.NoneOption.WardrobeChange);
            } else {
                NebulaChatLogger.logText("Calling for " + SlayerQuestTracker.INSTANCE.getRevenantHorror() + " " + SlayerQuestTracker.INSTANCE.getCount());
                MaddoxTarget maddoxTarget = null;
                SlayerBossType revenantHorror = SlayerQuestTracker.INSTANCE.getRevenantHorror();
                if (revenantHorror != null) {
                    maddoxTarget = new MaddoxTarget(revenantHorror, SlayerQuestTracker.INSTANCE.getCount());
                    SlayerMaddoxNavigator.INSTANCE.updateMaddoxTarget(maddoxTarget, new MaddoxSettings(((Runnable) () -> AbstractSlayerMacro.processAbstractSlayerMacroFallback(self)), ((kotlin.jvm.functions.Function1) str -> AbstractSlayerMacro.onAbstractSlayerMacroExtra(self, (java.lang.String) str))));
                }
            }
        }
    }

    static void updateStateInitial(AbstractSlayerMacro self) {
        if (self.noneOption == AbstractSlayerMacro.NoneOption.None || !self.isReadyPrimary()) {
            switch(self.noneOption) {
                case None:
                    return;
                case Maddox:
                    self.updateStateExtra();
                    break;
                case WardrobeChange:
                    self.updateState();
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }
        }
    }

    static boolean shouldDeployPowerOrb(AbstractSlayerMacro self) {
        if (!self.getContext().isAllowJumpAttack()) {
            return false;
        } else if (SlayerMainFeature.INSTANCE.getMagicFindWeaponSlot().intValue() == 0) {
            return false;
        } else if (!HotbarSlotStack.INSTANCE.isText("slayer-magicfindweapon")) {
            return false;
        } else if (SlayerBossEntityTracker.INSTANCE.getLivingEntityAlt() < (double) SlayerMainFeature.INSTANCE.getMagicFindHealthThreshold().intValue()) {
            return false;
        } else {
            NebulaChatLogger.logText(self.getMacroName(), "Swapping back from magic find weapon at health " + SlayerBossEntityTracker.INSTANCE.getLivingEntityAlt() + "%.");
            HotbarSlotStack.INSTANCE.processCount(SlayerMainFeature.INSTANCE.getMagicFindWeaponSlot().intValue() - 1, "slayer-magicfindweapon");
            return true;
        }
    }

    static void updateState(AbstractSlayerMacro self) {
        if (self.getContext().isAllowStrafe() && SlayerMainFeature.INSTANCE.getChangeSetup() != 0) {
            switch(SlayerMainFeature.INSTANCE.getChangeSetup()) {
                case 1:
                    WardrobeSwapperTask.INSTANCE.applyCountPrimary(SlayerMainFeature.INSTANCE.getSetupSlotForSpawning().intValue(), new WardrobeSwapperTask.WardrobeSettings(((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.onAbstractSlayerMacroInitial(self)), ((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.onAbstractSlayerMacroActive(self))));
                    break;
                case 2:
                    LoadoutSwapperTask.INSTANCE.applyCount(SlayerMainFeature.INSTANCE.getSetupSlotForSpawning().intValue(), new LoadoutSwapperTask.LoadoutSettings(((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.onAbstractSlayerMacroCached(self)), ((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.onAbstractSlayerMacro(self))));
            }
        } else {
            self.updateStatePrimary();
        }
    }

    static Vec3 getVec(AbstractSlayerMacro self) {
        Vec3 position = SlayerBossEntityTracker.INSTANCE.getPosition();
        if (position == null) {
            return null;
        } else {
            Vec3 vec2 = position;
            Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
            float yaw = Rotation.COMPANION.resolveRotationSecondary(vec2, eyePosition).getYaw();
            float amount = yaw + (Rotation.COMPANION.resolveFactorAlt(MinecraftAccessor.getPlayer().getYRot() - yaw) >= 0.0F ? 90.0F : -90.0F);
            return eyePosition.add(new Rotation(amount, 0.0F).getPosition().scale(eyePosition.distanceTo(vec2)));
        }
    }

    static AreaRequirement getOverlayHud(AbstractSlayerMacro self) {
        CombatPreset configuredReturnRoute = self.getConfiguredReturnRoute();
        AreaRequirement areaRequirement;
        if (configuredReturnRoute != null) {
            CombatPreset combatPreset = configuredReturnRoute;
            areaRequirement = new AreaRequirement(combatPreset.getName(), ((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.matchesCombatPreset(combatPreset)));
        } else {
            areaRequirement = null;
        }
        return areaRequirement;
    }

    static void updateStateActive(AbstractSlayerMacro self) {
        if (self.enabledAux) {
            self.enabledAux = false;
            self.enabledNext = true;
            self.applyNoneOption(AbstractSlayerMacro.NoneOption.None);
            self.applyMode(AbstractSlayerMacro.Mode.UseItems);
            self.transitionSlayerPhase(AbstractSlayerMacro.Phase.PreKill);
        } else {
            self.transitionSlayerPhase(AbstractSlayerMacro.Phase.LookingForMobs);
            self.applyNoneOption(AbstractSlayerMacro.NoneOption.None);
        }
    }

    static void processAbstractSlayerMacroPrimary(AbstractSlayerMacro abstractSlayerMacro) {
        abstractSlayerMacro.transitionSlayerPhase(AbstractSlayerMacro.Phase.None);
        CombatPreset combatPreset = abstractSlayerMacro.resolveActiveSlayerRoute();
        if (combatPreset != null && !(Boolean) combatPreset.getIsAtLocation().invoke()) {
            NebulaChatLogger.logText("Player is not at preset location (" + combatPreset.getName() + "), returning back");
            MacroBase.returnBackAndContinueWithDefaults(abstractSlayerMacro, null, null, null, 7, null);
            abstractSlayerMacro.transitionSlayerPhase(AbstractSlayerMacro.Phase.LookingForMobs);
        } else {
            TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, ((kotlin.jvm.functions.Function0) () -> AbstractSlayerMacro.onAbstractSlayerMacroCurrent(abstractSlayerMacro)));
        }
    }

    static boolean allowsEarlyAbilityUse(AbstractSlayerMacro self) {
        if (!self.getContext().isAllowJumpAttack()) {
            return false;
        } else if (SlayerMainFeature.INSTANCE.getMagicFindWeaponSlot().intValue() != 0 && !ActionLockRegistry.INSTANCE.isAnyLockActive() && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != SlayerMainFeature.INSTANCE.getMagicFindWeaponSlot().intValue() - 1 && !(SlayerBossEntityTracker.INSTANCE.getLivingEntityAlt() >= (double) SlayerMainFeature.INSTANCE.getMagicFindHealthThreshold().intValue()) && !HotbarSlotStack.INSTANCE.isCount(SlayerMainFeature.INSTANCE.getMagicFindWeaponSlot().intValue() - 1, "slayer-magicfindweapon")) {
            NebulaChatLogger.logText(self.getMacroName(), "Swapping to magic find weapon at health " + SlayerBossEntityTracker.INSTANCE.getLivingEntityAlt() + "%.");
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, SlayerMainFeature.INSTANCE.getMagicFindWeaponSlot().intValue() - 1, "slayer-magicfindweapon", null, 4, null);
            return true;
        } else {
            return false;
        }
    }

    static HealingPolicy getActiveRoute(AbstractSlayerMacro self) {
        HealingPolicy healingPolicy = SlayerMainFeature.INSTANCE.getHealingSettings().getHealingPolicy();
        if (healingPolicy != null) {
            HealingPolicy healingPolicy2 = self.getContext().isAllowAbilityUse() ? healingPolicy : null;
            if (healingPolicy2 != null) {
                return self.phase == AbstractSlayerMacro.Phase.FightBoss ? healingPolicy2 : HealingPolicy.copyWithDefaults(healingPolicy2, 0.0, 0.0, 0, AutoHealPolicy.OFF, 7, null);
            }
        }
        return null;
    }

    static boolean canHandleEntity(AbstractSlayerMacro self, LivingEntity livingEntity) {
        BooleanRef booleanRef = new BooleanRef();
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level != null) {
            LevelEntityGetter levelEntityGetter = MobHeadTextureUtil.computeLevelEntityGetter(level);
            if (levelEntityGetter != null) {
                levelEntityGetter.get(livingEntity.getBoundingBox().inflate(0.25, 2.0, 0.25), ((java.util.function.Consumer) entity -> AbstractSlayerMacro.processBooleanRef(booleanRef, livingEntity, (Entity) entity)));
            }
        }
        return booleanRef.element;
    }

    static void processAbstractSlayerMacroAlt(AbstractSlayerMacro abstractSlayerMacro, int idx, Villager villager2) {
        if (abstractSlayerMacro.getContext().isAllowWeaponSwap() && SlayerMainFeature.INSTANCE.getOneTapMode() && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != idx) {
            NebulaChatLogger.logText("One tapped Jerry with wrong weapon, hitting until killed");
        } else {
            abstractSlayerMacro.cacheSecondary.put(villager2.position(), Unit.INSTANCE);
            abstractSlayerMacro.cache.put(villager2, Unit.INSTANCE);
            NebulaChatLogger.logText("Killed Jerry, delaying aotv usage");
            FireVeilController.INSTANCE.getCooldownTimer().shiftMarkForward(DurationKt.toDuration(1.5, DurationUnit.SECONDS));
            abstractSlayerMacro.clearRuntimeState();
        }
    }

    static Unit onAbstractSlayerMacroPrimary(AbstractSlayerMacro abstractSlayerMacro, String str) {
        abstractSlayerMacro.cacheSecondary.invalidate(abstractSlayerMacro.vecSecondary);
        if (abstractSlayerMacro.entitySecondary != null) {
            LivingEntity entitySecondary2 = abstractSlayerMacro.entitySecondary;
            abstractSlayerMacro.cache.put(entitySecondary2, Unit.INSTANCE);
        }
        abstractSlayerMacro.vecSecondary = null;
        abstractSlayerMacro.entitySecondary = null;
        return Unit.INSTANCE;
    }

    static void updateStatePrimary(AbstractSlayerMacro self) {
        self.enabledExtra = false;
        if (self.phase == AbstractSlayerMacro.Phase.None) {
            self.onReturned();
        } else {
            if (self.phase == AbstractSlayerMacro.Phase.PostKill) {
                self.updateStateActive();
            }
        }
    }

    static void processAbstractSlayerMacro(AbstractSlayerMacro abstractSlayerMacro, AbstractSlayerMacro.Phase phase2, AbstractSlayerMacro.Phase phase3) {
        FireVeilController.INSTANCE.stopIfRunning();
        abstractSlayerMacro.updateStateAux();
        if (phase2 == AbstractSlayerMacro.Phase.FightBoss && phase3 != AbstractSlayerMacro.Phase.FightBoss) {
            SlayerShurikenHandler.INSTANCE.updateStatePrimary();
            SlayerTapHandler.INSTANCE.updateStateSecondary();
        }
        NebulaChatLogger.logText(abstractSlayerMacro.getMacroName(), "Switching state from " + abstractSlayerMacro.phase.name() + " -> " + phase3.name());
        abstractSlayerMacro.phase = phase3;
    }

    static SlayerCombatProfile getContext(AbstractSlayerMacro self) {
        SlayerBossType slayerBossType = SlayerQuestTracker.INSTANCE.resolveSnapshotStateSecondary(self.getSlayerDimension());
        if (slayerBossType != null) {
            SlayerCombatProfile context2 = slayerBossType.getContext();
            if (context2 != null) {
                return context2;
            }
        }
        return SlayerCombatProfile.COMPANION.getDefaultProfile();
    }

    static LivingEntity computeEntity(AbstractSlayerMacro abstractSlayerMacro) {
        LivingEntity livingEntity;
        if (abstractSlayerMacro.entityFallback != null) {
            LivingEntity entityFallback2 = abstractSlayerMacro.entityFallback;
            livingEntity = !Objects.equals(entityFallback2, abstractSlayerMacro.entity) && !MobHeadTextureUtil.matchesEntityPrimaryAlt(entityFallback2) ? entityFallback2 : null;
        } else {
            livingEntity = null;
        }
        return livingEntity;
    }

    static Unit onAbstractSlayerMacro(AbstractSlayerMacro abstractSlayerMacro) {
        NebulaChatLogger.processTextPrimary("Failed to change setup.");
        if (abstractSlayerMacro.enabledExtra) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(abstractSlayerMacro, MacroLifecycleManager.Mode.ERROR);
        } else {
            abstractSlayerMacro.updateStatePrimary();
        }
        return Unit.INSTANCE;
    }

    static void updateStateSecondary(AbstractSlayerMacro self) {
        InputController.INSTANCE.releaseMovementKeys();
        self.enabledSecondary = false;
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        FireVeilController.INSTANCE.stopTask();
        RotationController.INSTANCE.stopTask();
        SlayerShurikenHandler.INSTANCE.updateStatePrimary();
        SlayerTapHandler.INSTANCE.updateStateSecondary();
    }

    static Unit onAbstractSlayerMacroActive(AbstractSlayerMacro abstractSlayerMacro) {
        NebulaChatLogger.processTextPrimary("Failed to change wardrobe.");
        if (abstractSlayerMacro.enabledExtra) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(abstractSlayerMacro, MacroLifecycleManager.Mode.ERROR);
        } else {
            abstractSlayerMacro.updateStatePrimary();
        }
        return Unit.INSTANCE;
    }

    static boolean shouldUseSupportItem(AbstractSlayerMacro self, LivingEntity livingEntity) {
        if (self.getContext().isAllowWeaponSwap() && SlayerMainFeature.INSTANCE.getOneTapMode()) {
            SlayerBossMatcher entry = SlayerQuestTracker.INSTANCE.getEntry();
            if ((!(entry != null) || (!entry.isMinibossEntity(livingEntity))) && !InfernoVanquisherWatcher.INSTANCE.shouldVanquisher(livingEntity)) {
                return true;
            }
        }
        return false;
    }

    static void applyTimestamp(AbstractSlayerMacro self, long longVal) {
        long lastTimestampMs2 = self.lastTimestampMs;
        if (lastTimestampMs2 != 0L) {
            self.timestampPrimary += (longVal - lastTimestampMs2) / 1000000L;
            int idx = ((int)(self.timestampSecondary++));
            self.setUiState(self.timestampPrimary / self.timestampSecondary);
        }
    }

    static void clearRuntimeState(AbstractSlayerMacro self) {
        self.resetSlayerBossState();
        self.entity = null;
        self.entityPrimary = null;
        self.villager = null;
        FireVeilController.INSTANCE.stopTask();
    }

    static void applyTimestampPrimary(AbstractSlayerMacro self, long longVal) {
        long timestamp2 = self.timestamp;
        if (timestamp2 != 0L) {
            self.timestampFallback += (longVal - timestamp2) / 1000000L;
            int idx = ((int)(self.timestampExtra++));
            self.setUiStatePrimary(self.timestampFallback / self.timestampExtra);
        }
    }

    static boolean isTargetBossEntity(AbstractSlayerMacro self, LivingEntity livingEntity) {
        if (livingEntity == null) {
            return false;
        } else {
            SlayerBossMatcher entry = SlayerQuestTracker.INSTANCE.getEntry();
            return (entry != null) && (entry.isMinibossEntity(livingEntity));
        }
    }

    static Unit onAbstractSlayerMacroPending(AbstractSlayerMacro abstractSlayerMacro) {
        NebulaChatLogger.processTextSecondary(SlayerModule.INSTANCE.getModuleName(), "Failed to change wardrobe.");
        abstractSlayerMacro.applyMode(AbstractSlayerMacro.Mode.None);
        abstractSlayerMacro.transitionSlayerPhase(AbstractSlayerMacro.Phase.FightBoss);
        AbstractSlayerMacro.SlayerMacroHelpers.getMOVEMENT_CONTROLLER().releaseMovementKeys(true);
        InputController.INSTANCE.releaseMovementKeys();
        return Unit.INSTANCE;
    }

    static Unit onAbstractSlayerMacroFinal(AbstractSlayerMacro abstractSlayerMacro) {
        NebulaChatLogger.processTextSecondary(SlayerModule.INSTANCE.getModuleName(), "Failed to change setup.");
        abstractSlayerMacro.applyMode(AbstractSlayerMacro.Mode.None);
        abstractSlayerMacro.transitionSlayerPhase(AbstractSlayerMacro.Phase.FightBoss);
        AbstractSlayerMacro.SlayerMacroHelpers.getMOVEMENT_CONTROLLER().releaseMovementKeys(true);
        InputController.INSTANCE.releaseMovementKeys();
        return Unit.INSTANCE;
    }

    static Unit onAbstractSlayerMacroPrimary(AbstractSlayerMacro abstractSlayerMacro) {
        abstractSlayerMacro.applyMode(AbstractSlayerMacro.Mode.None);
        abstractSlayerMacro.transitionSlayerPhase(AbstractSlayerMacro.Phase.FightBoss);
        AbstractSlayerMacro.SlayerMacroHelpers.getMOVEMENT_CONTROLLER().releaseMovementKeys(true);
        InputController.INSTANCE.releaseMovementKeys();
        return Unit.INSTANCE;
    }

    static Unit onAbstractSlayerMacroSecondary(AbstractSlayerMacro abstractSlayerMacro) {
        abstractSlayerMacro.applyMode(AbstractSlayerMacro.Mode.None);
        abstractSlayerMacro.transitionSlayerPhase(AbstractSlayerMacro.Phase.FightBoss);
        AbstractSlayerMacro.SlayerMacroHelpers.getMOVEMENT_CONTROLLER().releaseMovementKeys(true);
        InputController.INSTANCE.releaseMovementKeys();
        return Unit.INSTANCE;
    }

    static void onFallbackVariant(AbstractSlayerMacro self, PlayerInteractionEvent.FallbackVariant fallbackVariant) {
        if (self.phase == AbstractSlayerMacro.Phase.WaitForMiniBossSpawn) {
            self.clearRuntimeState();
            self.transitionSlayerPhase(AbstractSlayerMacro.Phase.SpawnBoss);
        }
    }

    static void onPauseChanged(AbstractSlayerMacro self, MacroLifecycleEvent.PauseChanged pauseChanged) {
        if (pauseChanged.getMacro() == self && pauseChanged.getPreviousReason() == MacroInterruptType.ARROW_REFILL) {
            ArrowQuiverRefillTask.INSTANCE.stopTask();
            AutoSellFeature.INSTANCE.updateAutoSellNow();
        }
    }

    static CombatPreset resolveActiveSlayerRoute(AbstractSlayerMacro self) {
        CombatPreset configuredReturnRoute = self.getConfiguredReturnRoute();
        if (configuredReturnRoute == null) {
            configuredReturnRoute = self.getDefaultSlayerRoute();
        }
        return configuredReturnRoute;
    }

    static void applyNoneOption(AbstractSlayerMacro self, AbstractSlayerMacro.NoneOption noneOption2) {
        if (self.noneOption != noneOption2) {
            NebulaChatLogger.logText(self.getMacroName(), "PostKillState: " + self.noneOption.name() + " -> " + noneOption2.name());
        }
        self.noneOption = noneOption2;
    }

    static void updateStateFallback(AbstractSlayerMacro self) {
        if (self.enabledSecondary) {
            self.enabledSecondary = false;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
    }

    static Unit onAbstractSlayerMacroExtra(AbstractSlayerMacro abstractSlayerMacro, Entry entry, boolean flag) {
        if (flag) {
            abstractSlayerMacro.lookupMapPrimary.put(entry.getValue(), entry.getKey());
        }
        return Unit.INSTANCE;
    }

    static void updateStateAux(AbstractSlayerMacro self) {
        if (self.contextExtra != null) {
            self.contextExtra.processTarget();
        }
        self.contextExtra = null;
    }

    static Unit onAbstractSlayerMacroExtra(AbstractSlayerMacro abstractSlayerMacro, String str) {
        NebulaChatLogger.processTextPrimary("Failed to call Maddox. Disabling macro.");
        ToastNotificationManager.showToastWithDefaults(ToastNotificationManager.INSTANCE, abstractSlayerMacro.getMacroName(), "Failed to call Maddox. Disabling macro.", null, 0L, null, 28, null);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(abstractSlayerMacro, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    static void onExtendedVariant(AbstractSlayerMacro self, PlayerInteractionEvent.ExtendedVariant extendedVariant) {
        self.enabledFallback = false;
        self.updateStateNext();
        self.lastTimestampMs = System.nanoTime();
    }

    static void applyMode(AbstractSlayerMacro self, AbstractSlayerMacro.Mode mode2) {
        if (self.mode != mode2) {
            NebulaChatLogger.logText(self.getMacroName(), "PreKillState: " + self.mode.name() + " -> " + mode2.name());
        }
        self.mode = mode2;
    }

    static Unit onAbstractSlayerMacroEntry(AbstractSlayerMacro abstractSlayerMacro, String str, boolean flag) {
        if (!flag) {
            abstractSlayerMacro.lookupMap.put(str, -1);
        }
        return Unit.INSTANCE;
    }
}
