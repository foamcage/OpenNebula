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
import dev.obliqa.ObliqaBootstrapGuard;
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

/** Extracted helper routines for {@link DianaMacroFeature}. */
final class DianaMacroTasks {
    private DianaMacroTasks() {}

    static void updateDianaMacroInternal(DianaMacroFeature self) {
        LivingEntity livingEntity2;
        label181: {
            if (DianaMacroFeature.livingEntity != null) {
                LivingEntity livingEntity3 = DianaMacroFeature.livingEntity;
                livingEntity2 = livingEntity3.isAlive() && MobHeadTextureUtil.matchesEntityAlt(livingEntity3) ? livingEntity3 : null;
                if (livingEntity2 != null) {
                    break label181;
                }
            }
            Iterable iterable = DianaMacroFeature.entries;
            Iterator it = iterable.iterator();
            livingEntity2 = null;
            while (it.hasNext()) {
                Object obj = it.next();
                LivingEntity livingEntity4 = (LivingEntity) obj;
                if (DianaMacroFeature.INSTANCE.canLivingEntity(livingEntity4)) {
                    livingEntity2 = (LivingEntity) obj;
                    break;
                }
            }
        }
        DianaMacroFeature.livingEntity = livingEntity2;
        if (DianaMacroFeature.livingEntity == null) {
            DianaMacroFeature.active = false;
            DianaIronBlockDodger.INSTANCE.updateBlockDodger();
            DianaMacroFeature.CretanBullWaitHandler.INSTANCE.updateBullWait();
            InputController.INSTANCE.releaseAllInputs();
            DianaMacroFeature.lastTimestamp = 0L;
            self.setMacroState(DianaMacroFeature.MacroState.WALK_TO_BURROW);
        } else if (DianaMacroFeature.active) {
            if (self.shouldDianaMacroNow()) {
                DianaMacroFeature.active = false;
                FireVeilController.INSTANCE.stopIfRunning();
                InputController.INSTANCE.releaseAllInputs();
                self.handleActionCallback(self.getAttackWardrobeSlot().intValue(), 0, ((kotlin.jvm.functions.Function0) DianaMacroFeature::updateDianaMacroDirect), ((kotlin.jvm.functions.Function0) DianaMacroFeature::updateDianaMacroCached));
            }
        } else if (DianaFlareManager.INSTANCE.shouldDianaFlare()) {
            FireVeilController.INSTANCE.stopIfRunning();
            self.setMacroState(DianaMacroFeature.MacroState.PLACING_FLARE);
        } else if (DianaPowerOrbManager.INSTANCE.shouldPowerOrbNow()) {
            FireVeilController.INSTANCE.stopIfRunning();
            self.setMacroState(DianaMacroFeature.MacroState.PLACING_POWER_ORB);
        } else if (DianaUtilityItemManager.INSTANCE.hasUtilityItem()) {
            FireVeilController.INSTANCE.stopIfRunning();
            self.setMacroState(DianaMacroFeature.MacroState.USING_STUN_ITEMS);
        } else if (MinosHunterCaptureHandler.INSTANCE.isLivingEntity(DianaMacroFeature.livingEntity)) {
            FireVeilController.INSTANCE.stopIfRunning();
            self.setMacroState(DianaMacroFeature.MacroState.PLACING_BLACK_HOLE);
        } else if (MinosHunterCaptureHandler.INSTANCE.hasLivingEntity(DianaMacroFeature.livingEntity)) {
            FireVeilController.INSTANCE.stopIfRunning();
            self.updateDianaMacroSafe();
            self.updateDianaMacro();
            self.setMacroState(DianaMacroFeature.MacroState.START_PREDICTION);
            DianaMacroFeature.cooldownTimer.reset();
        } else if (!DianaMacroFeature.CretanBullWaitHandler.INSTANCE.isLivingEntity(DianaMacroFeature.livingEntity)) {
            DianaIronBlockDodger.DodgeResult dodgeResult;
            if (self.getDodgeIronBlocks()) {
                dodgeResult = DianaIronBlockDodger.INSTANCE.resolveDodgeResult(DianaMacroFeature.livingEntity);
            } else {
                DianaIronBlockDodger.INSTANCE.updateBlockDodger();
                dodgeResult = new DianaIronBlockDodger.DodgeResult(false, CollectionsKt.emptyList());
            }
            DianaIronBlockDodger.DodgeResult dodgeResult2 = dodgeResult;
            Integer intVal = MinosHunterCaptureHandler.INSTANCE.resolveLivingEntity(DianaMacroFeature.livingEntity);
            boolean flag = intVal != null;
            boolean matched = !flag && self.isLivingEntity(DianaMacroFeature.livingEntity);
            int idx = intVal != null ? intVal : (matched ? self.getSecondaryWeaponSlot() : self.getWeaponSlot()).intValue() - 1;
            CombatStrategy combatStrategy = switch(flag ? 0 : (matched ? self.getSecondaryWeaponType() - 1 : self.getWeaponType())) {
                case 1 ->
                    (CombatStrategy) DianaMacroFeature.activeComponent;
                case 2 ->
                    (CombatStrategy) DianaMacroFeature.activeCombatHelper;
                case 3 ->
                    (CombatStrategy) DianaMacroFeature.strafeCombatStrategy;
                case 4 ->
                    (CombatStrategy) DianaMacroFeature.witherImpactController;
                default ->
                    (CombatStrategy) DianaMacroFeature.combatHelper;
            };
            if (!DianaAirborneAotvHelper.INSTANCE.canLivingEntity(DianaMacroFeature.livingEntity, self.getAotvToAirborneMobs() && combatStrategy == DianaMacroFeature.combatHelper)) {
                if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != idx) {
                    if (self.shouldDianaMacroNow()) {
                        HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, null, 6, null);
                    }
                } else {
                    CombatTarget combatTarget = CombatTargetExtensions.asCombatTarget(DianaMacroFeature.livingEntity);
                    boolean matched2 = dodgeResult2.isDodging() || DianaMacroFeature.CretanBullWaitHandler.INSTANCE.isActive();
                    List blacklistedAreas = dodgeResult2.getBlacklistedAreas();
                    RotationSettings rotationSettings = new RotationSettings(self.getRotationDurationMultiplier().doubleValue(), true);
                    Runnable task = DianaMacroFeature::updateDianaMacroMain;
                    Runnable task2 = DianaMacroFeature::updateDianaMacroCustom;
                    FireVeilController.INSTANCE.updateFB(combatTarget, new FireVeilController.CombatSettings(combatStrategy, matched2, rotationSettings, blacklistedAreas, task, task2));
                }
            }
        }
    }

    static boolean isLivingEntity(DianaMacroFeature self, LivingEntity livingEntity2) {
        Integer intVal = null;
        boolean flag = false;
        boolean matched = false;
        if (self.getSecondaryWeaponType() == 0) {
            return false;
        } else {
            String[] strs = new String[] { livingEntity2.getName().getString(), null };
            Component customName = livingEntity2.getCustomName();
            strs[1] = customName != null ? customName.getString() : null;
            Iterator it = SequencesKt.plus(SequencesKt.filterNotNull(SequencesKt.sequenceOf(strs)), SequencesKt.mapNotNull(MobHeadTextureUtil.resolveSequenceForEntity(livingEntity2), ((kotlin.jvm.functions.Function1) armorStand -> DianaMacroFeature.formatText((ArmorStand) armorStand)))).iterator();
            Integer intVal2;
            while (true) {
                if (!it.hasNext()) {
                    intVal2 = null;
                    break;
                }
                String str = (String) it.next();
                if (!str.contains("Bagheera") && !str.contains("Azrael")) {
                    String[] strs2 = DianaMacroFeature.TEXT_ARRAY;
                    int idx = 0;
                    int index = 0;
                    int length = strs2.length;
                    intVal = -1;
                    for (; index < length; index++) {
                        String text2 = strs2[index];
                        if (str.contains(text2) || text2.contains(str)) {
                            intVal = index;
                            break;
                        }
                        }
                    Integer intVal3 = intVal;
                    idx = intVal3.intValue();
                    intVal2 = idx != -1 ? intVal3 : null;
                } else {
                    intVal2 = ArraysKt.indexOf(DianaMacroFeature.TEXT_ARRAY, "Siamese Lynxes");
                }
                Integer intVal4 = intVal2;
                if (intVal4 != null) {
                    intVal2 = intVal4;
                    break;
                }
            }
            if (intVal2 == null) {
                return false;
            } else {
                int index2 = intVal2;
                if (ArraysKt.contains(self.getSecondaryWeaponMobs(), index2)) {
                    if (!Objects.equals(DianaMacroFeature.TEXT_ARRAY[index2], "King Minos") || self.getSecondaryWeaponType() == 1 || self.getKingMinosSecondaryMode() == 1) {
                        return true;
                    }
                    Sequence sequence = MobHeadTextureUtil.resolveSequenceForEntity(livingEntity2);
                    it = sequence.iterator();
                    flag = false;
                    while (it.hasNext()) {
                        label103: {
                            Object obj = it.next();
                            ArmorStand armorStand2 = (ArmorStand) obj;
                            Component customName2 = armorStand2.getCustomName();
                            if (customName2 != null) {
                                String text = customName2.getString();
                                if (text != null) {
                                    matched = text.contains(" Hits");
                                    break label103;
                                }
                            }
                            matched = false;
                        }
                        if (matched) {
                            flag = true;
                            break;
                        }
                    }
                    if (flag) {
                        return true;
                    }
                }
                return false;
            }
        }
    }

    static void handleClientboundLevelParticlesPacket(DianaMacroFeature self, ClientboundLevelParticlesPacket clientboundLevelParticlesPacket) {
        DianaBurrowParticleTracker.INSTANCE.setClientboundLevelParticlesPacket(clientboundLevelParticlesPacket);
        BlockPos pos = self.resolveBlockPosNow(clientboundLevelParticlesPacket);
        if (pos != null) {
            boolean flag = DianaMacroFeature.lookupCache.getIfPresent(pos) != null;
            DianaMacroFeature.lookupCache.invalidate(pos);
            if (flag && Objects.equals(pos, DianaMacroFeature.activeTargetPos) && DianaMacroFeature.macroState == DianaMacroFeature.MacroState.DIG_BURROW) {
                DianaMacroFeature.activeLookupCache.put(pos, Unit.INSTANCE);
                DianaMacroFeature.activeTargetPos = null;
                DianaMacroFeature.targetPos = null;
                DianaMacroFeature.currentTargetPos = null;
                DianaMacroFeature.primaryTargetPos = null;
                InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
                self.setMacroState(DianaMacroFeature.MacroState.START_PREDICTION);
                DianaMacroFeature.cooldownTimer.reset();
            }
        } else {
            DianaMacroFeature.BurrowType burrowType = self.resolveBurrowType(clientboundLevelParticlesPacket);
            if (burrowType != null) {
                BlockPos pos2 = self.resolveBlockPos(clientboundLevelParticlesPacket);
                if (DianaMacroFeature.activeLookupCache.getIfPresent(pos2) == null) {
                    DianaMacroFeature.BurrowType ifPresent = (DianaMacroFeature.BurrowType) DianaMacroFeature.lookupCache.getIfPresent(pos2);
                    DianaMacroFeature.lookupCache.put(pos2, burrowType);
                    boolean matched;
                    if (DianaMacroFeature.activeTargetPos == null) {
                        matched = false;
                    } else {
                        BlockPos pos3 = DianaMacroFeature.activeTargetPos;
                        matched = DianaMacroFeature.lookupCache.getIfPresent(pos3) == null && WorldUtils.blockDistance(pos3, pos2) <= 5.0;
                    }
                    if (matched) {
                        DianaMacroFeature.activeTargetPos = pos2;
                        DianaMacroFeature.targetPos = pos2;
                        DianaMacroFeature.currentTargetPos = null;
                        if (DianaMacroFeature.macroState != DianaMacroFeature.MacroState.WALK_TO_BURROW) {
                            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                        }
                    }
                    if (ifPresent != burrowType) {
                        NebulaChatLogger.logText(self.getMacroName(), "Found " + burrowType + " burrow at " + pos2);
                    }
                }
            } else {
                if (DianaMacroFeature.macroState == DianaMacroFeature.MacroState.COMBAT && DianaMacroFeature.livingEntity != null && DianaMacroFeature.livingEntity instanceof Cat && Objects.equals(clientboundLevelParticlesPacket.getParticle().getType(), ParticleTypes.ANGRY_VILLAGER.getType()) && clientboundLevelParticlesPacket.getXDist() == 0.2F && clientboundLevelParticlesPacket.getYDist() == 0.1F && clientboundLevelParticlesPacket.getZDist() == 0.2F && clientboundLevelParticlesPacket.getMaxSpeed() == -2.0F && clientboundLevelParticlesPacket.getCount() == 4) {
                    Sequence sequence = CollectionsKt.asSequence(DianaMacroFeature.entries);
                    sequence = SequencesKt.filter(SequencesKt.filter(sequence, DianaMacroFeature.CurrentCatFilter.INSTANCE), ((kotlin.jvm.functions.Function1) cat -> DianaMacroFeature.canCat((Cat) cat)));
                    Iterator it = sequence.iterator();
                    Object obj;
                    if (!it.hasNext()) {
                        obj = null;
                    } else {
                        Object item = it.next();
                        if (!it.hasNext()) {
                            obj = item;
                        } else {
                            Cat cat2 = (Cat) item;
                            double distance = cat2.position().distanceTo(new Vec3(clientboundLevelParticlesPacket.getX(), clientboundLevelParticlesPacket.getY(), clientboundLevelParticlesPacket.getZ()));
                            do {
                                Object item2 = it.next();
                                Cat cat3 = (Cat) item2;
                                double distance2 = cat3.position().distanceTo(new Vec3(clientboundLevelParticlesPacket.getX(), clientboundLevelParticlesPacket.getY(), clientboundLevelParticlesPacket.getZ()));
                                if (Double.compare(distance, distance2) > 0) {
                                    item = item2;
                                    distance = distance2;
                                }
                            } while (it.hasNext());
                            obj = item;
                        }
                    }
                    Cat cat4 = (Cat) obj;
                    if (cat4 != null) {
                        obj = cat4.position().distanceTo(new Vec3(clientboundLevelParticlesPacket.getX(), clientboundLevelParticlesPacket.getY(), clientboundLevelParticlesPacket.getZ())) <= 2.0 ? cat4 : null;
                    } else {
                        obj = null;
                    }
                    Cat cat5 = (Cat) obj;
                    if (cat5 != null && !Objects.equals(cat5, DianaMacroFeature.livingEntity)) {
                        DianaMacroFeature.livingEntity = cat5;
                        FireVeilController.INSTANCE.stopIfRunning();
                        NebulaChatLogger.logText(self.getMacroName(), "Switching target to another mob");
                    }
                }
            }
        }
    }

    static boolean canBlockPosNow(DianaMacroFeature self, BlockPos pos) {
        if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), DianaMacroFeature.currentLastTriggeredAt), DurationKt.toDuration(20, DurationUnit.SECONDS)) < 0) {
            return false;
        } else {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                BlockPos pos2 = player.blockPosition();
                if (pos2 != null) {
                    BlockPos pos3 = pos2;
                    if (WorldUtils.horizontalBlockDistance(pos3, pos) < 30.0) {
                        return false;
                    }
                    Iterable iterable = DianaMacroFeature.ITEMS;
                    Collection list = new ArrayList();
                    int idx = 0;
                    for (Object item : iterable) {
                        int index = idx++;
                        if (index < 0) {
                            CollectionsKt.throwIndexOverflow();
                        }
                        if (ArraysKt.contains(DianaMacroFeature.INSTANCE.getUnlockedWarps(), index)) {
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
                            DianaMacroFeature.Warp warp2 = (DianaMacroFeature.Warp) item2;
                            double value = WorldUtils.horizontalBlockDistance(pos, warp2.getPos());
                            do {
                                Object item3 = it.next();
                                DianaMacroFeature.Warp warp3 = (DianaMacroFeature.Warp) item3;
                                double value2 = WorldUtils.horizontalBlockDistance(pos, warp3.getPos());
                                if (Double.compare(value, value2) > 0) {
                                    item2 = item3;
                                    value = value2;
                                }
                            } while (it.hasNext());
                            obj = item2;
                        }
                    }
                    obj = (DianaMacroFeature.Warp) obj;
                    if ((DianaMacroFeature.Warp) obj == null) {
                        return false;
                    }
                    DianaMacroFeature.Warp warp4 = (DianaMacroFeature.Warp) obj;
                    if (WorldUtils.horizontalBlockDistance(pos3, warp4.getPos()) < 20.0) {
                        return false;
                    }
                    if (WorldUtils.horizontalBlockDistance(warp4.getPos(), pos) > WorldUtils.horizontalBlockDistance(pos3, warp4.getPos())) {
                        return false;
                    }
                    if (WorldUtils.horizontalBlockDistance(pos3, pos) < WorldUtils.horizontalBlockDistance(warp4.getPos(), pos)) {
                        return false;
                    }
                    NebulaChatLogger.processText(self.getMacroName(), "Warping to " + warp4.getName() + " to reach the target...");
                    DianaMacroFeature.currentLastTriggeredAt = System.INSTANCE.now();
                    DianaMacroFeature.warp = warp4;
                    PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                    RotationController.INSTANCE.stopTask();
                    self.setMacroState(DianaMacroFeature.MacroState.WARPING);
                    if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), DianaMacroFeature.primaryLastTriggeredAt), DurationKt.toDuration(3, DurationUnit.SECONDS)) >= 0) {
                        DianaMacroFeature.primaryLastTriggeredAt = System.INSTANCE.now();
                        NebulaChatLogger.valueWithDefaults("/warp " + warp4.getCommand(), false, 2, null);
                    }
                    return true;
                }
            }
            return false;
        }
    }

    static boolean shouldDianaMacro(DianaMacroFeature self) {
        Object obj = null;
        Double value = null;
        Integer intVal = SkyBlockMenuHelper.INSTANCE.findCount(DianaMacroFeature.ACTIVE_ITEMS);
        if (intVal == null) {
            return false;
        } else {
            int idx = intVal;
            Iterable iterable = SkyBlockItemUtils.resolveItems(MinecraftAccessor.getPlayer().getInventory().getItem(idx));
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                String str = (String) item;
                list.add(NebulaRuntime.parseTextSecondary(str));
            }
            iterable = (List) list;
            Iterator it = iterable.iterator();
            obj = null;
            while (it.hasNext()) {
                    Object item2 = it.next();
                    String text = (String) item2;
                    if (!text.contains("Cooldown:")) {
                        continue;
                    }
                    obj = item2;
                    break;
                }
            label43: {
                String text2 = (String) obj;
                if (text2 != null) {
                    String text3 = KotlinStdlib.substringAfter(text2, "Cooldown:", null, 2);
                    if (text3 != null) {
                        String text4 = StringsKt.trim(text3).toString();
                        if (text4 != null) {
                            String text5 = StringsKt.removeSuffix(text4, "s");
                            if (text5 != null) {
                                value = StringsKt.toDoubleOrNull(text5);
                                break label43;
                            }
                        }
                    }
                }
                value = null;
            }
            Double value2 = value;
            if (value2 != null) {
                NebulaChatLogger.logText(self.getMacroName(), "Found cooldown: " + value2);
                DianaMacroFeature.activeCooldownTimer.setBaseDuration(DurationKt.toDuration(value2 * (double) 1000 + (double) 100, DurationUnit.MILLISECONDS));
            }
            return true;
        }
    }

    static void onStart(DianaMacroFeature self, ClientTickEvent.Start start) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.HUB && SkyBlockProfileTracker.INSTANCE.isAltActive() && SkyBlockProfileTracker.INSTANCE.isFallbackActive() && PathfindingMapCache.INSTANCE.isActive() && !WardrobeSwapperTask.INSTANCE.isRunning() && !LoadoutSwapperTask.INSTANCE.isRunning()) {
            if (!CooldownTimer.hasElapsedWithDefaults(DianaMacroFeature.cooldownTimer, false, 1, null) || MinecraftAccessor.getInstance().gui.screen() != null) {
                SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            } else if (!DianaMacroFeature.primaryActive) {
                DianaMacroFeature.primaryActive = true;
                NebulaChatLogger.valueWithDefaults("/pq high", false, 2, null);
                DianaMacroFeature.cooldownTimer.reset();
            } else if (self.shouldReturnBack() && PrimalFearHandlerFeature.INSTANCE.shouldFearHandlerNow()) {
                PrimalFearHandlerFeature.INSTANCE.updateFearHandlerDirect();
            } else if (self.shouldReturnBack() && JerryHandlerFeature.INSTANCE.shouldJerryHandlerNow()) {
                JerryHandlerFeature.INSTANCE.updateJerryHandlerNow();
            } else {
                switch(DianaMacroFeature.macroState) {
                    case START_PREDICTION:
                        self.updateDianaMacroNext();
                        break;
                    case WAIT_PREDICTION:
                        self.updateDianaMacroRelaxed();
                        break;
                    case WARPING:
                        self.updateDianaMacroAlt();
                        break;
                    case WALK_TO_BURROW:
                        self.updateDianaMacroStrict();
                        break;
                    case DIG_BURROW:
                        self.updateDianaMacroFull();
                        break;
                    case PLACING_POWER_ORB:
                        DianaPowerOrbManager.INSTANCE.updatePowerOrbNow();
                        break;
                    case PLACING_FLARE:
                        DianaFlareManager.INSTANCE.updateDianaFlareNow();
                        break;
                    case PLACING_BLACK_HOLE:
                        MinosHunterCaptureHandler.INSTANCE.updateHunterCapture();
                        break;
                    case USING_STUN_ITEMS:
                        DianaUtilityItemManager.INSTANCE.updateUtilityItemNow();
                        break;
                    case COMBAT:
                        self.updateDianaMacroInternal();
                        break;
                    default:
                        throw new NoWhenBranchMatchedException();
                }
            }
        }
    }

    static BlockPos resolveBlockPosNow(DianaMacroFeature self) {
        if (DianaMacroFeature.activeTargetPos != null) {
            BlockPos pos = DianaMacroFeature.activeTargetPos;
            if (DianaMacroFeature.activeLookupCache.getIfPresent(pos) == null && (!DianaMacroFeature.INSTANCE.getFollowBurrowChain() || Objects.equals(pos, DianaMacroFeature.targetPos)) && (Objects.equals(pos, DianaMacroFeature.targetPos) || DianaMacroFeature.lookupCache.getIfPresent(pos) != null)) {
                return pos;
            }
            DianaMacroFeature.activeTargetPos = null;
            DianaMacroFeature.currentTargetPos = null;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        BlockPos blockPos = DianaBurrowParticleTracker.INSTANCE.getBlockPos();
        if (blockPos != null) {
            BlockPos pos2 = blockPos;
            DianaMacroFeature.targetPos = pos2;
        }
        if (DianaMacroFeature.targetPos != null) {
            BlockPos pos3 = DianaMacroFeature.targetPos;
            blockPos = !DianaMacroFeature.INSTANCE.canBlockPos(pos3) ? pos3 : null;
        } else {
            blockPos = null;
        }
        DianaMacroFeature.targetPos = blockPos;
        if (self.getFollowBurrowChain()) {
            if (DianaMacroFeature.targetPos != null) {
                BlockPos pos4 = DianaMacroFeature.targetPos;
                DianaMacroFeature.activeTargetPos = pos4;
                blockPos = pos4;
            } else {
                blockPos = null;
            }
            return blockPos;
        } else {
            BlockPos pos5 = self.resolveBlockPos();
            if (pos5 != null) {
                DianaMacroFeature.activeTargetPos = pos5;
                DianaMacroFeature.targetPos = null;
                return pos5;
            } else {
                if (DianaMacroFeature.targetPos != null) {
                    BlockPos pos6 = DianaMacroFeature.targetPos;
                    DianaMacroFeature.activeTargetPos = pos6;
                    blockPos = pos6;
                } else {
                    blockPos = null;
                }
                return blockPos;
            }
        }
    }

    static BlockPos collectBlockPos(DianaMacroFeature self, BlockPos pos2) {
        Vec3 vec = WorldUtils.topCenterOf(pos2).add(0.0, -0.01, 0.0);
        List list = SequencesKt.toList(SequencesKt.filter(BlockQueryUtil.boxPositions(pos2.offset(-2, -2, -2), pos2.offset(2, 2, 2)), ((kotlin.jvm.functions.Function1) pos -> DianaMacroFeature.canPosition(vec, pos2, (BlockPos) pos))));
        Vec3 vec2 = MinecraftAccessor.getPlayer().position();
        Iterable iterable = list;
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            BlockPos pos3 = (BlockPos) item;
            if (!Objects.equals(pos3, pos2)) {
                list2.add(item);
            }
        }
        Collection collection = (List) list2;
        Object obj;
        if (collection.isEmpty()) {
            obj = list;
        } else {
            obj = collection;
        }
        iterable = (Iterable) obj;
        Iterator it = iterable.iterator();
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item2 = it.next();
            if (!it.hasNext()) {
                obj = item2;
            } else {
                BlockPos pos4 = (BlockPos) item2;
                double value = WorldUtils.topCenterOf(pos4).distanceTo(vec2) + Math.max(0.0, (double) (pos4.getY() + 1) - vec2.y);
                do {
                    Object item3 = it.next();
                    BlockPos pos5 = (BlockPos) item3;
                    double value2 = WorldUtils.topCenterOf(pos5).distanceTo(vec2) + Math.max(0.0, (double) (pos5.getY() + 1) - vec2.y);
                    if (Double.compare(value, value2) > 0) {
                        item2 = item3;
                        value = value2;
                    }
                } while (it.hasNext());
                obj = item2;
            }
        }
        return (BlockPos) obj;
    }

    static String getText(DianaMacroFeature self) {
        String fightingPrimal = PrimalFearHandlerFeature.INSTANCE.getFightingPrimal();
        if (fightingPrimal == null) {
            fightingPrimal = JerryHandlerFeature.INSTANCE.getKillingJerry();
            if (fightingPrimal == null) {
                switch(DianaMacroFeature.macroState) {
                    case START_PREDICTION:
                        fightingPrimal = "Predicting burrow";
                        break;
                    case WAIT_PREDICTION:
                        fightingPrimal = "Waiting for prediction";
                        break;
                    case WARPING:
                        fightingPrimal = "Warping";
                        break;
                    case WALK_TO_BURROW:
                        fightingPrimal = "Travelling to burrow";
                        break;
                    case DIG_BURROW:
                        fightingPrimal = "Digging burrow";
                        break;
                    case PLACING_POWER_ORB:
                        fightingPrimal = "Placing Power Orb";
                        break;
                    case PLACING_FLARE:
                        fightingPrimal = "Placing Flare";
                        break;
                    case PLACING_BLACK_HOLE:
                        fightingPrimal = "Placing Black Hole";
                        break;
                    case USING_STUN_ITEMS:
                        fightingPrimal = "Stunning mob";
                        break;
                    case COMBAT:
                        fightingPrimal = "Fighting";
                        break;
                    default:
                        throw new NoWhenBranchMatchedException();
                }
            }
        }
        return fightingPrimal;
    }

    static BlockPos resolveBlockPos(DianaMacroFeature self) {
        Object player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        } else {
            LocalPlayer player2 = ((LocalPlayer) player);
            Iterable keys = DianaMacroFeature.lookupCache.asMap().keySet();
            Collection list = new ArrayList();
            for (Object item : keys) {
                BlockPos pos = (BlockPos) item;
                if (DianaMacroFeature.activeLookupCache.getIfPresent(pos) == null) {
                    list.add(item);
                }
            }
            keys = (List) list;
            Iterator it = keys.iterator();
            if (!it.hasNext()) {
                player = null;
            } else {
                Object obj = it.next();
                if (!it.hasNext()) {
                    player = obj;
                } else {
                    BlockPos pos2 = (BlockPos) obj;
                    double value = WorldUtils.distanceFromCorner(pos2, player2.position());
                    do {
                        Object item2 = it.next();
                        BlockPos pos3 = (BlockPos) item2;
                        double value2 = WorldUtils.distanceFromCorner(pos3, player2.position());
                        if (Double.compare(value, value2) > 0) {
                            obj = item2;
                            value = value2;
                        }
                    } while (it.hasNext());
                    player = obj;
                }
            }
            return (BlockPos)(player);
        }
    }

    static void updateDianaMacroStrict(DianaMacroFeature self) {
        BlockPos pos = self.resolveBlockPosNow();
        if (pos == null) {
            self.setMacroState(DianaMacroFeature.MacroState.START_PREDICTION);
        } else {
            BlockPos pos2 = pos;
            if (!self.canBlockPosNow(pos2)) {
                Vec3 vec = MinecraftAccessor.getPlayer().position().add(0.0, 1.62, 0.0);
                if (PathfindingEngine.INSTANCE.hasPathfindingEngine() && MinecraftAccessor.getPlayer().onGround() && Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos2, 3.0, vec, false, false, false, false, false, true, false, null, 1768, null) != null) {
                    PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                    DianaMacroFeature.counter = 0;
                    self.setMacroState(DianaMacroFeature.MacroState.DIG_BURROW);
                } else {
                    BlockPos pos3 = DianaMacroFeature.currentTargetPos;
                    if (pos3 == null || Objects.equals(pos3, pos2) || DianaMacroFeature.secondaryLookupCache.getIfPresent(pos3) != null || pos3.distChessboard(pos2) > 2) {
                        pos = self.collectBlockPos(pos2);
                        if (pos == null) {
                            pos = pos2;
                        }
                        DianaMacroFeature.currentTargetPos = pos;
                    }
                    ClientLevel level = MinecraftAccessor.getLevel();
                    if ((level != null) && (level.isLoaded(MinecraftAccessor.getPlayer().blockPosition()))) {
                        PathTravelModes pathTravelModes = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT().contains(" Muse") ? PathTravelModes.copyWithDefaults(self.getTravelConfig().createTarget(), false, false, false, false, false, false, 27, null) : self.getTravelConfig().createTarget();
                        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(DianaMacroFeature.currentTargetPos);
                        MacroTravelSettings travelConfig2 = self.getTravelConfig();
                        WalkSettings walkSettings = new WalkSettings(new PathRotationSettings(0.0, 0.0, 0.0, 0.0, self.getRotationDurationMultiplier().doubleValue(), 0.0, false, 111, null));
                        Vec3 vec2 = WorldUtils.topCenterOf(pos2);
                        Runnable task = DianaMacroFeature::updateDianaMacroNow;
                        PathfindingEngine.INSTANCE.handlePathOptionsAlt(spatialTarget, pathTravelModes, travelConfig2.resolveTarget(new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> DianaMacroFeature.handleBlockPos(pos2, (java.lang.String) str)), vec2, walkSettings)));
                    }
                }
            }
        }
    }

    static void resetTransientState(DianaMacroFeature self) {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        self.updateDianaMacroStep();
        self.updateDianaMacroPrimary();
        self.setMacroState(DianaMacroFeature.MacroState.START_PREDICTION);
        DianaMacroFeature.targetPos = null;
        DianaMacroFeature.activeTargetPos = null;
        DianaMacroFeature.currentTargetPos = null;
        DianaBurrowParticleTracker.INSTANCE.resetBurrowParticle();
        DianaMacroFeature.warp = null;
        DianaMacroFeature.livingEntity = null;
        DianaMacroFeature.entries.clear();
        DianaMacroFeature.primaryTargetPos = null;
        DianaMacroFeature.active = false;
        DianaMacroFeature.lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
        DianaMacroFeature.primaryLookupCache.invalidateAll();
        DianaPowerOrbManager.INSTANCE.updatePowerOrb();
        DianaFlareManager.INSTANCE.updateDianaFlare();
        DianaUtilityItemManager.INSTANCE.resetUtilityItem();
        MinosHunterCaptureHandler.INSTANCE.updateHunterCaptureNow();
        DianaIronBlockDodger.INSTANCE.updateBlockDodger();
        DianaMacroFeature.CretanBullWaitHandler.INSTANCE.updateBullWait();
        DianaAirborneAotvHelper.INSTANCE.updateAirborneAotv();
        DianaMacroFeature.lookupCache.invalidateAll();
        DianaMacroFeature.activeLookupCache.invalidateAll();
        DianaMacroFeature.currentLookupCache.invalidateAll();
        DianaMacroFeature.secondaryLookupCache.invalidateAll();
        DianaMacroFeature.lastTimestamp = 0L;
        DianaMacroFeature.activeLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
        DianaMacroFeature.counter = 0;
        HotbarSlotStack.INSTANCE.resetState();
    }

    static List getItems(DianaMacroFeature self) {
        Vec3 vec = null;
        BlockPos pos = DianaMacroFeature.activeTargetPos;
        if (DianaMacroFeature.activeTargetPos == null) {
            pos = DianaMacroFeature.targetPos;
        }
        label18: {
            if (pos != null) {
                vec = WorldUtils.centerOf(pos);
                if (vec != null) {
                    break label18;
                }
            }
            vec = MinecraftAccessor.getPlayer().position();
        }
        Vec3 vec2 = vec;
        Vec3 vec3 = MinecraftAccessor.getPlayer().position();
        double value = 10.0;
        AABB bounds = new AABB(vec3.x - value - (double) 1, vec3.y - value - (double) 1, vec3.z - value - (double) 1, vec3.x + value + (double) 1, vec3.y + value + (double) 1, vec3.z + value + (double) 1);
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(SequencesKt.filter(sequence, DianaMacroFeature.LivingEntityFilter.INSTANCE), new DianaMacroFeature.ActiveCatFilter(vec3, value)), ((kotlin.jvm.functions.Function1) livingEntity -> DianaMacroFeature.canPosition(vec2, (LivingEntity) livingEntity)));
        return SequencesKt.toList(SequencesKt.sortedWith(sequence2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         LivingEntity cmpLivingEntity2 = (LivingEntity)_cmpA1;
         Comparable cmpComparable = WorldUtils.horizontalDistance(cmpLivingEntity2.position(), MinecraftAccessor.getPlayer().position());
         cmpLivingEntity2 = (LivingEntity)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, WorldUtils.horizontalDistance(cmpLivingEntity2.position(), MinecraftAccessor.getPlayer().position()));
      })));
    }

    static void updateDianaMacroNext(DianaMacroFeature self) {
        if (DianaMacroFeature.currentActive) {
            self.updateDianaMacroFallback();
        } else if (self.resolveBlockPosNow() != null) {
            self.updateDianaMacroPrimary();
            RotationController.INSTANCE.stopTask();
            self.setMacroState(DianaMacroFeature.MacroState.WALK_TO_BURROW);
        } else {
            Integer intVal = SkyBlockMenuHelper.INSTANCE.findCount(DianaMacroFeature.ACTIVE_ITEMS);
            if (intVal != null) {
                int idx = intVal;
                if ((!(DianaMacroFeature.currentComponent != null) || (!DianaMacroFeature.currentComponent.isActive())) && !RotationController.INSTANCE.isRunning() && DianaMacroFeature.counter < 2) {
                    DianaMacroFeature.currentComponent = RotationController.INSTANCE.resolveFactor(30.0F, 1.5, 3.0, new Rotation(MinecraftAccessor.getPlayer().getYRot(), -15.0F), 2.0);
                } else if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != idx) {
                    if (self.shouldDianaMacroNow()) {
                        HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, null, 6, null);
                    }
                } else if (self.shouldDianaMacroNow() && !MinecraftAccessor.getInstance().options.keyLeft.isDown() && DianaMacroFeature.activeCooldownTimer.hasElapsed(true)) {
                    NebulaChatLogger.logText(self.getMacroName(), "Using spade to predict burrow...");
                    DianaEchoPredictor.INSTANCE.resetEchoPredictor();
                    InputController.INSTANCE.rightClick();
                    DianaMacroFeature.activeLastTriggeredAt = System.INSTANCE.now();
                    self.setMacroState(DianaMacroFeature.MacroState.WAIT_PREDICTION);
                }
            }
        }
    }

    static void updateDianaMacroMain() {
        Iterable iterable = DianaMacroFeature.entries;
        int idx;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            idx = 0;
        } else {
            int index = 0;
            for (Object item : iterable) {
                LivingEntity livingEntity2 = (LivingEntity) item;
                if (livingEntity2.isDeadOrDying()) {
                    if (++index < 0) {
                        CollectionsKt.throwCountOverflow();
                    }
                }
            }
            idx = index;
        }
        int index2 = idx;
        if (index2 > 0) {
            DianaMacroFeature.killedMobsStat.applyDistance((double) index2);
        }
        DianaMacroFeature.livingEntity = null;
        DianaMacroFeature.CretanBullWaitHandler.INSTANCE.updateBullWait();
        NebulaChatLogger.logText(DianaMacroFeature.INSTANCE.getMacroName(), "Removed " + index2 + " dead mobs from dug mobs list");
        final kotlin.jvm.functions.Function1 captured2 = livingEntity -> DianaMacroFeature.canLivingEntityNow((LivingEntity) livingEntity);
        DianaMacroFeature.entries.removeIf(((java.util.function.Predicate) arg -> DianaMacroFeature.dispatchHandlerCallback(captured2, arg)));
    }
}
