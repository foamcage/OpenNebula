package zip.nebula.client.feature.carnival;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.misc.general.ShinyOrbBuyer;
import zip.nebula.client.feature.misc.general.ShinyPigCardWidget;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.CarnivalModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
public final class ShinyPigMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final ShinyPigMacroFeature INSTANCE = new ShinyPigMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final Role REQUIRED_ROLE = Role.Beta;

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);

    public static final NamedSettingOption DEFAULT_HUB_ROUTE = new IslandRoute("Default", SkyBlockProfileTracker.Stage.HUB, CollectionsKt.emptyList());

    public static final AreaRequirement OVERLAY_HUD = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.HUB);

    public static final List EVENT_LISTENERS = CollectionsKt.plus(INSTANCE.getEventSubscribers(), ShinyOrbBuyer.INSTANCE);

    public static final MacroStatsTracker.NamedEntry PIGS_CAUGHT_COUNTER = INSTANCE.getSessionStats().getText("Pigs Caught");

    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);

    public static final List HUD_ELEMENTS = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Shiny Pig Stats", null, ((kotlin.jvm.functions.Function0) ShinyPigMacroFeature::isOrbClaimingDisabled), null, ShinyPigMacroFeature.ComposeBetaBadgeSlot.INSTANCE.getBetaBadgeContent(), 10, null));

    public static final KeybindSetting toggleShinyPigMacroSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Shiny Pig Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> ShinyPigMacroFeature.onToggleKeyPressed(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null);

    public static final ToggleSetting buyOrbsSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Buy Shiny Orbs", "Buys Shiny Orbs from the Year of the Pig shop when you run out.", null, null, 24, null);

    public static final DropdownSetting orbAmountDelegate;

    public static ShinyPigMacroFeature.PigMacroPhase currentPhase = ShinyPigMacroFeature.PigMacroPhase.SEARCHING;

    public static Pig targetPig;

    public static ArmorStand targetOrbStand;

    public static Vec3 lastPigPos;

    public static Vec3 anchorPos;

    public static Vec3 failedPigPos;

    public static Vec3 cachedApproachPos;

    public static final Set IGNORED_PIG_IDS = new LinkedHashSet();

    public static final CooldownTimer APPROACH_RECALC_COOLDOWN = new CooldownTimer(DurationKt.toDuration(300, DurationUnit.MILLISECONDS));

    public static final CooldownTimer CLAIM_TIMEOUT_COOLDOWN = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));

    public static Pair lastStuckCheck;

    public static int consecutivePathFailures;

    public static final MeleeCombatStrategy COMBAT_RUNNER = new MeleeCombatStrategy(new MeleeCombatStrategy.MeleeWeaponSettings(true, false));

    public static final AABB FOUNTAIN_EXCLUSION_BOX = AABB.encapsulatingFullBlocks(new BlockPos(-4, 68, -32), new BlockPos(4, 72, -24));

    public static final SpatialRegion.Box FOUNTAIN_EXCLUSION_REGION = new SpatialRegion.Box(FOUNTAIN_EXCLUSION_BOX);

    private boolean acquireNextPigTarget() {
        Pig pig = findNearestPigWithDefaults(this, null, 1, null);
        if (pig == null) {
            return false;
        } else {
            Pig pig2 = pig;
            ArmorStand armorStand = findNearestOrbWithDefaults(this, pig2.position(), false, 2, null);
            if (armorStand == null) {
                return false;
            } else {
                ArmorStand armorStand2 = armorStand;
                targetPig = pig2;
                targetOrbStand = armorStand2;
                lastPigPos = armorStand2.position();
                failedPigPos = null;
                this.transitionPhase(pig2.position().distanceTo(armorStand2.position()) <= 1.8 ? ShinyPigMacroFeature.PigMacroPhase.CLAIMING_SHINY_ORB : ShinyPigMacroFeature.PigMacroPhase.CATCHING_SHINY_PIG);
                return true;
            }
        }
    }

    private boolean isPigOutsideExclusion(Pig pig) {
        if (FOUNTAIN_EXCLUSION_BOX.contains(pig.position())) {
            return false;
        } else {
            BlockPos pos = pig.blockPosition();
            BlockPos[] posArr = new BlockPos[] { pos.above(), pos.above(2) };
            Iterable iterable = CollectionsKt.listOf(posArr);
            boolean flag;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                flag = false;
            } else {
                Iterator it = iterable.iterator();
                flag = false;
                while (it.hasNext()) {
                    Object obj = it.next();
                    BlockPos pos2 = (BlockPos) obj;
                    BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(pos2);
                    if (!blockStateOrCached.getCollisionShape(MinecraftAccessor.getLevel(), pos2).isEmpty() || !blockStateOrCached.getFluidState().isEmpty()) {
                        flag = true;
                        break;
                    }
                }
            }
            boolean matched = flag;
            if (matched) {
                return false;
            } else {
                for (int i = -3; i < 4; i++) {
                    for (int j = -3; j < 4; j++) {
                        for (int k = 2; -11 < k; k--) {
                            if (!WorldUtils.getBlockStateOrCached(pos.offset(i, k, j)).getFluidState().isEmpty()) {
                                return false;
                            }
                        }
                    }
                }
                return true;
            }
        }
    }

    public static final boolean isHudHidden() {
        return !INSTANCE.getBuyOrbs();
    }

    public static final void recordPathFailure() {
        INSTANCE.incrementPathFailureCount();
    }

    public final int getOrbAmount() {
        return ((Number) orbAmountDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
    }

    private void transitionPhase(ShinyPigMacroFeature.PigMacroPhase pigMacroPhase) {
        if (currentPhase != pigMacroPhase) {
            NebulaChatLogger.logText(this.getMacroName(), currentPhase + " -> " + pigMacroPhase);
        }
        currentPhase = pigMacroPhase;
    }

    private void triggerAntistuckSwap(String str) {
        NebulaChatLogger.processTextPrimary(this.getMacroName(), "Antistuck triggered: " + str + ", swapping lobby");
        consecutivePathFailures = 0;
        lastStuckCheck = null;
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        FireVeilController.INSTANCE.stopIfRunning();
        SkyblockMacroBase.swapLobbyWithDefaults(this, null, null, null, 7, null);
    }

    public static final boolean isOrbClaimingDisabled() {
        return INSTANCE.getShowHud();
    }

    public static final Unit onToggleKeyPressed(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    @Override
    public List getEventSubscribers() {
        return EVENT_LISTENERS;
    }

    @Override
    public void onFullPause() {
        ShinyOrbBuyer.INSTANCE.stop();
        this.resetTransientState();
    }

    @Override
    public void resetTransientState() {
        targetPig = null;
        targetOrbStand = null;
        lastPigPos = null;
        anchorPos = null;
        failedPigPos = null;
        cachedApproachPos = null;
        lastStuckCheck = null;
        CLAIM_TIMEOUT_COOLDOWN.reset();
        consecutivePathFailures = 0;
        this.transitionPhase(ShinyPigMacroFeature.PigMacroPhase.SEARCHING);
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        FireVeilController.INSTANCE.stopIfRunning();
        RotationController.INSTANCE.stopTask();
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return OVERLAY_HUD;
    }

    public static final String extractStandDisplayName(ArmorStand armorStand) {
        Component customName = armorStand.getCustomName();
        if (customName != null) {
            String text = customName.getString();
            if (text != null) {
                String str = NebulaRuntime.parseTextSecondary(text);
                if (str != null) {
                    return StringsKt.trim(str).toString();
                }
            }
        }
        return null;
    }

    public static final boolean isCandidatePig(Pig pig) {
        return pig.isAlive() && MobHeadTextureUtil.matchesEntityAlt(pig) && !IGNORED_PIG_IDS.contains(pig.getId()) && INSTANCE.isPlayerNearEntity(pig);
    }


    private void steerPigTowardOrb(Pig pig, Vec3 vec2) {
        Vec3 vec3 = this.computePushDirection(pig, vec2);
        Vec3 vec4 = vec3 != null ? vec3.normalize() : null;
        if (vec4 != null) {
            vec3 = INSTANCE.clampToNavigableSpot(INSTANCE.pushOutsideExclusionBox(pig.position().subtract(vec4.scale(2.4))), pig.getY(), 2.0);
        } else {
            vec3 = null;
        }
        Vec3 vec5 = vec3;
        boolean flag;
        if (failedPigPos != null) {
            Vec3 vec6 = failedPigPos;
            flag = vec6.distanceTo(pig.position()) < 0.2;
        } else {
            flag = false;
        }
        boolean matched = flag;
        if (matched) {
            vec3 = pig.position();
        } else {
            vec3 = vec5;
            if (vec5 == null) {
                vec3 = pig.position();
            }
        }
        Vec3 vec7 = vec3;
        boolean matched2 = vec7.distanceToSqr(pig.position()) < 0.01;
        Vec3 vec8 = failedPigPos;
        if (vec8 == null || !(vec8.distanceTo(vec7) <= 0.6)) {
            failedPigPos = vec7;
            SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(vec7);
            Vec3 eyePosition = pig.getEyePosition();
            WalkSettings walkSettings = new WalkSettings(((kotlin.jvm.functions.Function1) vec -> ShinyPigMacroFeature.isValidApproachPoint(matched2, vec4, pig, (Vec3) vec)));
            PathfindingEngine.handlePathfindingEngine(PathfindingEngine.INSTANCE, spatialTarget, null, new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> ShinyPigMacroFeature.onApproachFailed(pig, (java.lang.String) str)), 0.45, eyePosition, walkSettings), 2, null);
        }
    }

    private Integer findShinyOrbSlot() {
        Iterable intRange = new IntRange(0, 8);
        Iterator it = intRange.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                int idx = ((Number) item).intValue();
                if (!Objects.equals(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(idx)), "SHINY_ORB")) {
                    continue;
                }
                obj = item;
                break;
            }
        return (Integer) obj;
    }

    private boolean selectShinyOrbSlot() {
        if (Objects.equals(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getSelectedItem()), "SHINY_ORB")) {
            return true;
        } else {
            Integer intVal = this.findShinyOrbSlot();
            if (intVal != null) {
                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, intVal, false, null, 6, null);
                return false;
            } else if (ShinyOrbBuyer.INSTANCE.startRestock()) {
                return false;
            } else {
                NebulaChatLogger.processTextSecondary(this.getMacroName(), "You ran out of Shiny Orbs in your hotbar.");
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
                return false;
            }
        }
    }

    public static final void recordAnchorPos(Pig pig) {
        anchorPos = pig.position();
    }

    private boolean hasShinyPigNametag(Pig pig) {
        List list = SequencesKt.toList(SequencesKt.mapNotNull(MobHeadTextureUtil.resolveSequenceForEntity(pig), ((kotlin.jvm.functions.Function1) armorStand -> ShinyPigMacroFeature.extractStandDisplayName((ArmorStand) armorStand))));
        List list2 = MobHeadTextureUtil.resolveItemsForPlayer(MinecraftAccessor.getPlayer());
        Iterable iterable = list;
        boolean matched;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            matched = false;
        } else {
            Iterator it = iterable.iterator();
            while (true) {
                if (!it.hasNext()) {
                    matched = false;
                    break;
                }
                Object obj = it.next();
                String str = (String) obj;
                Iterable iterable2 = list2;
                if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                    matched = false;
                } else {
                    Iterator it2 = iterable2.iterator();
                    matched = false;
                    while (it2.hasNext()) {
                        Object item = it2.next();
                        String text = (String) item;
                        if (str.contains(text)) {
                            matched = true;
                            break;
                        }
                    }
                }
                if (matched) {
                    matched = true;
                    break;
                }
            }
        }
        if (matched) {
            return true;
        } else {
            Vec3 vec = pig.position();
            double value = 5.0;
            AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(SequencesKt.filter(sequence, ShinyPigMacroFeature.LootDropPredicate.INSTANCE), new ShinyPigMacroFeature.NearbyEntityRadiusPredicate(vec, value)), ((kotlin.jvm.functions.Function1) remotePlayer -> ShinyPigMacroFeature.isRealPlayer((RemotePlayer) remotePlayer)));
            Iterator it3 = sequence2.iterator();
            while (true) {
                if (!it3.hasNext()) {
                    matched = false;
                    break;
                }
                Object item2 = it3.next();
                RemotePlayer remotePlayer2 = (RemotePlayer) item2;
                Iterable iterable3 = list;
                if (iterable3 instanceof Collection && ((Collection) iterable3).isEmpty()) {
                    matched = false;
                } else {
                    Iterator it4 = iterable3.iterator();
                    matched = false;
                    while (it4.hasNext()) {
                        Object item3 = it4.next();
                        String text2 = (String) item3;
                        if (text2.contains(remotePlayer2.getName().getString())) {
                            matched = true;
                            break;
                        }
                    }
                }
                if (matched) {
                    matched = true;
                    break;
                }
            }
            if (matched) {
                IGNORED_PIG_IDS.add(pig.getId());
                this.clearRuntimeState();
                return false;
            } else {
                return true;
            }
        }
    }


    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        IGNORED_PIG_IDS.clear();
        this.resetTransientState();
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfcd160} ({@code Java_zip_nebula_client_llIlIllIIllIlIlIIIIIIlIlIllIlIIllIIIIIlIIIIIIlIlIlllIIlIIlIIlIll__00024obliqa})
     * Original Class: {@code zip/nebula/client/llIlIllIIllIlIlIIIIIIlIlIllIlIIllIIIIIlIIIIIIlIlIlllIIlIIlIIlIll}
     * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
    @Override
    public native void onDisable();



    @Override
    public void clearRuntimeState() {
        this.selectShinyOrbSlot();
        this.resetTransientState();
    }

    private Vec3 computePushDirection(Pig pig, Vec3 vec) {
        Object keyNode = null;
        if (cachedApproachPos == null || APPROACH_RECALC_COOLDOWN.hasElapsed(true)) {
            Object vec2 = this.clampToNavigableSpot(pig.position(), pig.getY(), 2.0);
            if (vec2 == null) {
                return null;
            }
            Vec3 vec3 = ((Vec3) vec2);
            vec2 = this.clampToNavigableSpot(vec, vec.y, 3.0);
            if (vec2 == null) {
                return null;
            }
            label87: {
                Vec3 vec4 = ((Vec3) vec2);
                PathResult pathResult = PathfindingEngine.resolveWalkRoute(PathfindingEngine.INSTANCE, vec3, vec4, DurationKt.toDuration(50, DurationUnit.MILLISECONDS), null, null, false, false, 120, null);
                List list = pathResult != null ? pathResult.getKeynodes() : null;
                if (list != null) {
                    List list2 = CollectionsKt.drop(list, 1);
                    if (list2 != null) {
                        Iterable iterable = list2;
                        label82: {
                            for (Object item : iterable) {
                                KeyNode keyNode2 = (KeyNode) item;
                                if (WorldUtils.horizontalDistance(keyNode2.createPosition(), pig.position()) >= 3.0) {
                                    vec2 = item;
                                    break label82;
                                }
                            }
                            vec2 = null;
                        }
                        keyNode = (vec2);
                        if ((KeyNode)(vec2) != null) {
                            break label87;
                        }
                    }
                }
                keyNode = list != null ? CollectionsKt.lastOrNull(list) : null;
            }
            label71: {
                KeyNode keyNode3 = ((KeyNode) keyNode);
                if (keyNode3 != null) {
                    vec2 = keyNode3.createPosition();
                    if (vec2 != null) {
                        vec2 = ((Vec3) vec2).subtract(pig.position());
                        if (vec2 != null) {
                            break label71;
                        }
                    }
                }
                vec2 = vec.subtract(pig.position());
            }
            Vec3 vec5 = ((Vec3) vec2);
            cachedApproachPos = new Vec3(vec5.x, 0.0, vec5.z);
        }
        Vec3 vec6;
        if (cachedApproachPos != null) {
            Vec3 vec7 = cachedApproachPos;
            vec6 = vec7.lengthSqr() > 0.01 ? vec7 : null;
        } else {
            vec6 = null;
        }
        return vec6;
    }

    private Pig findNearestShinyPig(Vec3 vec) {
        Sequence sequence = MobHeadTextureUtil.getSequence();
        sequence = SequencesKt.filter(SequencesKt.filter(sequence, ShinyPigMacroFeature.PigEntityPredicate.INSTANCE), ((kotlin.jvm.functions.Function1) pig -> ShinyPigMacroFeature.isCandidatePig((Pig) pig)));
        Iterator it = sequence.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item = it.next();
            if (!it.hasNext()) {
                obj = item;
            } else {
                Pig pig2 = (Pig) item;
                double distSq = pig2.position().distanceToSqr(vec);
                do {
                    Object item2 = it.next();
                    Pig pig3 = (Pig) item2;
                    double distSq2 = pig3.position().distanceToSqr(vec);
                    if (Double.compare(distSq, distSq2) > 0) {
                        item = item2;
                        distSq = distSq2;
                    }
                } while (it.hasNext());
                obj = item;
            }
        }
        return (Pig) obj;
    }

    private Vec3 clampToNavigableSpot(Vec3 vec, double doubleVal, double doubleVal2) {
        SurfaceInfo surfaceInfo = NativePathfinderBridge.INSTANCE.querySurfaceAtPoint(vec);
        Vec3 vec2;
        if (surfaceInfo != null) {
            Vec3 vec3 = new Vec3((double) surfaceInfo.getBlock().getX() + 0.5, surfaceInfo.getTop(), (double) surfaceInfo.getBlock().getZ() + 0.5);
            vec2 = Math.abs(vec3.y - doubleVal) <= doubleVal2 ? vec3 : null;
        } else {
            vec2 = null;
        }
        return vec2;
    }

    @Override
    public void onReturned() {
        IGNORED_PIG_IDS.clear();
        this.resetTransientState();
        APPROACH_RECALC_COOLDOWN.reset();
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleShinyPigMacroSetting;
    }

    @Subscribe(priority = -25)
    private void onStart(ClientTickEvent.Start start) {
        Pig pig2 = null;
        Object obj = null;
        this.enableMovementKeys();
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.HUB) {
            if (!RouteExecutor.INSTANCE.isRunning()) {
                MacroBase.returnBackAndContinueWithDefaults(this, null, null, null, 7, null);
            }
        } else if (ShinyOrbBuyer.INSTANCE.isRunning()) {
            if (this.acquireNextPigTarget()) {
                ShinyOrbBuyer.INSTANCE.stop();
            }
        } else if (!this.isClaimingOrbReady()) {
            if (SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && CooldownTimer.hasElapsedWithDefaults(APPROACH_RECALC_COOLDOWN, false, 1, null)) {
                label214: {
                    switch(currentPhase) {
                        case SEARCHING:
                            if (this.acquireNextPigTarget()) {
                                return;
                            }
                            Sequence sequence = MobHeadTextureUtil.getSequence();
                            boolean flag = false;
                            sequence = SequencesKt.filter(SequencesKt.filter(sequence, ShinyPigMacroFeature.TargetPigPredicate.INSTANCE), ((kotlin.jvm.functions.Function1) pig -> ShinyPigMacroFeature.isShinyPigEntity((Pig) pig)));
                            flag = false;
                            Iterator it = sequence.iterator();
                            Object item;
                            if (!it.hasNext()) {
                                item = null;
                            } else {
                                Object item2 = it.next();
                                if (!it.hasNext()) {
                                    item = item2;
                                } else {
                                    Pig pig3 = (Pig) item2;
                                    double distSq = MinecraftAccessor.getPlayer().distanceToSqr(pig3);
                                    do {
                                        Object item3 = it.next();
                                        Pig pig4 = (Pig) item3;
                                        double distSq2 = MinecraftAccessor.getPlayer().distanceToSqr(pig4);
                                        if (Double.compare(distSq, distSq2) > 0) {
                                            item2 = item3;
                                            distSq = distSq2;
                                        }
                                    } while (it.hasNext());
                                    item = item2;
                                }
                            }
                            targetPig = (Pig) item;
                            if (targetPig == null) {
                                this.triggerAntistuckSwap("no available pigs nearby");
                                return;
                            }
                            this.transitionPhase(ShinyPigMacroFeature.PigMacroPhase.CLICKING_SHINY_PIG);
                            break;
                        case CLICKING_SHINY_PIG:
                            if (targetPig == null) {
                                break label214;
                            }
                            Pig pig5 = targetPig;
                            boolean matched = false;
                            Pig pig6 = pig5.isAlive() && MobHeadTextureUtil.matchesEntityAlt(pig5) ? pig5 : null;
                            if (pig6 == null) {
                                break label214;
                            }
                            Pig pig7 = pig6;
                            if (!this.hasShinyPigNametag(pig7) || !this.selectShinyOrbSlot()) {
                                return;
                            }
                            FireVeilController.INSTANCE.updateFB(CombatTargetExtensions.asCombatTarget(pig7), new FireVeilController.CombatSettings(COMBAT_RUNNER, new RotationSettings(0.7, false, false, null, null, null, null, 126, null), CollectionsKt.listOf(FOUNTAIN_EXCLUSION_REGION), ((Runnable) () -> ShinyPigMacroFeature.recordAnchorPos(pig7)), ((Runnable) () -> ShinyPigMacroFeature.markPigIgnored(pig7))));
                            break;
                        case CATCHING_SHINY_PIG:
                            Vec3 targetOrbPosition = this.getTargetOrbPosition();
                            if (targetOrbPosition == null) {
                                return;
                            }
                            Vec3 vec;
                            label171: {
                                vec = targetOrbPosition;
                                if (targetPig != null) {
                                    Pig pig8 = targetPig;
                                    pig2 = pig8.isAlive() && MobHeadTextureUtil.matchesEntityAlt(pig8) ? pig8 : null;
                                    if (pig2 != null) {
                                        break label171;
                                    }
                                }
                                pig2 = this.findNearestShinyPig(vec);
                                if (pig2 == null) {
                                    return;
                                }
                            }
                            Pig pig9 = pig2;
                            targetPig = pig9;
                            if (WorldUtils.horizontalDistance(pig9.position(), vec) <= 0.75) {
                                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                                return;
                            }
                            this.steerPigTowardOrb(pig9, vec);
                            break;
                        case CLAIMING_SHINY_ORB:
                            ArmorStand armorStand;
                            label231: {
                                if (targetOrbStand != null) {
                                    ArmorStand armorStand2 = targetOrbStand;
                                    armorStand = MobHeadTextureUtil.matchesEntityAlt(armorStand2) && Objects.equals(MobHeadTextureUtil.resolveLabelForEntity(armorStand2, null, 1, null), "ewogICJ0aW1lc3RhbXAiIDogMTYxODYwNjA5MDE0OSwKICAicHJvZmlsZUlkIiA6ICJhYTZhNDA5NjU4YTk0MDIwYmU3OGQwN2JkMzVlNTg5MyIsCiAgInByb2ZpbGVOYW1lIiA6ICJiejE0IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzgyY2RlMDY4ZTk5YTRmOThjMzFmODdiNGNjMDZiZTE0YjIyOWFjYTRmNzI4MWE0MTZjN2UyZjU1MzIyM2RiNzQiCiAgICB9CiAgfQp9") ? armorStand2 : null;
                                    if (armorStand != null) {
                                        break label231;
                                    }
                                }
                                Vec3 vec2 = lastPigPos;
                                if (lastPigPos == null) {
                                    vec2 = MinecraftAccessor.getPlayer().position();
                                }
                                armorStand = this.findNearestOrbStand(vec2, false);
                                if (armorStand == null) {
                                    return;
                                }
                                ArmorStand armorStand3 = armorStand;
                                targetOrbStand = armorStand3;
                                armorStand = armorStand3;
                            }
                            ArmorStand armorStand4;
                            label179: {
                                armorStand4 = armorStand;
                                armorStand = MobHeadTextureUtil.resolveArmorStandForEntity(armorStand4);
                                if (armorStand != null) {
                                    Component customName = armorStand.getCustomName();
                                    if (customName != null) {
                                        String text = customName.getString();
                                        if (text != null) {
                                            String str = NebulaRuntime.parseTextSecondary(text);
                                            if (str != null) {
                                                obj = StringsKt.trim(str).toString();
                                                break label179;
                                            }
                                        }
                                    }
                                }
                                obj = null;
                            }
                            if (!Objects.equals(obj, "CLICK")) {
                                return;
                            }
                            lastPigPos = armorStand4.position();
                            FireVeilController.INSTANCE.updateFB(CombatTargetExtensions.asCombatTarget(armorStand4), new FireVeilController.CombatSettings(COMBAT_RUNNER, new RotationSettings(0.7, false, false, null, null, null, null, 126, null), CollectionsKt.listOf(FOUNTAIN_EXCLUSION_REGION), ((Runnable) ShinyPigMacroFeature::recordPathFailure)));
                            break;
                        default:
                            throw new NoWhenBranchMatchedException();
                    }
                    return;
                }
                this.clearRuntimeState();
            }
        }
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfcd160} ({@code Java_zip_nebula_client_llIlIllIIllIlIlIIIIIIlIlIllIlIIllIIIIIlIIIIIIlIlIlllIIlIIlIIlIll__00024obliqa})
     * Original Class: {@code zip/nebula/client/llIlIllIIllIlIlIIIIIIlIlIllIlIIllIIIIIlIIIIIIlIlIlllIIlIIlIIlIll}
     * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
    @Override
    public native boolean onEnable();

    @Override
    public NamedSettingOption getTargetLocation() {
        return DEFAULT_HUB_ROUTE;
    }


    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private void enableMovementKeys() {
        Boolean boolVal = true;
        Object obj = null;
        Object item = null;
        Object item2 = null;
        Object item3 = null;
        Object item4 = null;
        boolean flag = FOUNTAIN_EXCLUSION_BOX.contains(MinecraftAccessor.getPlayer().position());
        MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, (Boolean) item4, (Boolean) item3, (Boolean) item2, (Boolean) item, (Boolean) obj, flag ? boolVal : null, null, 95, null);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    public static ArmorStand findNearestOrbWithDefaults(ShinyPigMacroFeature shinyPigMacroFeature, Vec3 vec, boolean flag, int idx, Object obj) {
        if ((idx & 1) != 0) {
            vec = MinecraftAccessor.getPlayer().position();
        }
        if ((idx & 2) != 0) {
            flag = true;
        }
        return shinyPigMacroFeature.findNearestOrbStand(vec, flag);
    }





    @Override
    public Role getRequiredRole() {
        return REQUIRED_ROLE;
    }






    @Subscribe
    private void onRender3DEvent(Render3DEvent render3DEvent) {
        Pig pig = findNearestPigWithDefaults(this, null, 1, null);
        if (pig != null) {
            Pig pig2 = pig;
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, MobHeadTextureUtil.resolveBoundsForEntity(pig2, render3DEvent.getTickDelta()), ColorUtil.withAlpha(Color.PINK, 32), ColorUtil.withAlpha(Color.PINK, 64), 0.0, false, false, 56, null);
        }
        ArmorStand armorStand = findNearestOrbWithDefaults(this, null, false, 3, null);
        if (armorStand != null) {
            ArmorStand armorStand2 = armorStand;
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, MobHeadTextureUtil.resolveBoundsForEntity(armorStand2, render3DEvent.getTickDelta()).inflate(0.3), ColorUtil.withAlpha(Color.ORANGE, 32), ColorUtil.withAlpha(Color.ORANGE, 64), 0.0, false, false, 56, null);
        }
        Vec3 targetOrbPosition = this.getTargetOrbPosition();
        if (targetOrbPosition != null) {
            pig = this.findNearestShinyPig(targetOrbPosition);
            if (pig != null) {
                Pig pig3 = pig;
                WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, MobHeadTextureUtil.resolveBoundsForEntity(pig3, render3DEvent.getTickDelta()), ColorUtil.withAlpha(Color.RED, 32), ColorUtil.withAlpha(Color.RED, 64), 0.0, false, false, 56, null);
            }
        }
    }

    @Override
    public List getFeatureSettings() {
        return HUD_ELEMENTS;
    }

    public ShinyPigMacroFeature() {
        super("Shiny Pig Macro", CarnivalModule.INSTANCE, null, 0L, 12, null);
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(ShinyPigMacroFeature.class, "showHud", "getShowHud()Z", 0), new PropertyReference1Impl(ShinyPigMacroFeature.class, "buyOrbs", "getBuyOrbs()Z", 0), new PropertyReference1Impl(ShinyPigMacroFeature.class, "orbAmount", "getOrbAmount()I", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        FeatureBase featureBase = INSTANCE;
        String[] strs = new String[] { "8", "16", "32", "64" };
        orbAmountDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Orb Amount", null, strs, ((kotlin.jvm.functions.Function0) ShinyPigMacroFeature::isHudHidden), null, 36, null);
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xfcd160}
     * JNI Export: {@code Java_zip_nebula_client_llIlIllIIllIlIlIIIIIIlIlIllIlIIllIIIIIlIIIIIIlIlIlllIIlIIlIIlIll__00024obliqa}
     * Original Class: {@code zip/nebula/client/llIlIllIIllIlIlIIIIIIlIlIllIlIIllIIIIIlIIIIIIlIlIlllIIlIIlIIlIll}
     */
    private static native void $obliqa();

    private boolean isClaimingOrbReady() {
        if (currentPhase == ShinyPigMacroFeature.PigMacroPhase.CLAIMING_SHINY_ORB) {
            if (!CooldownTimer.hasElapsedWithDefaults(CLAIM_TIMEOUT_COOLDOWN, false, 1, null)) {
                return false;
            } else {
                this.triggerAntistuckSwap("orb claim timed out");
                return true;
            }
        } else {
            Pig pig;
            if (targetPig != null) {
                Pig pig2 = targetPig;
                pig = currentPhase == ShinyPigMacroFeature.PigMacroPhase.CATCHING_SHINY_PIG && pig2.isAlive() && MobHeadTextureUtil.matchesEntityAlt(pig2) ? pig2 : null;
            } else {
                pig = null;
            }
            Pig pig3 = pig;
            if (pig3 == null) {
                lastStuckCheck = null;
                CLAIM_TIMEOUT_COOLDOWN.reset();
                return false;
            } else {
                Pair pair = TuplesKt.to(MinecraftAccessor.getPlayer().position(), pig3.position());
                Pair pair2 = lastStuckCheck;
                if (pair2 == null || WorldUtils.horizontalDistance((Vec3) pair.getFirst(), (Vec3) pair2.getFirst()) > 0.3 || WorldUtils.horizontalDistance((Vec3) pair.getSecond(), (Vec3) pair2.getSecond()) > 0.3) {
                    lastStuckCheck = pair;
                    CLAIM_TIMEOUT_COOLDOWN.reset();
                    return false;
                } else if (!CooldownTimer.hasElapsedWithDefaults(CLAIM_TIMEOUT_COOLDOWN, false, 1, null)) {
                    return false;
                } else {
                    this.triggerAntistuckSwap("player and pig stayed still for 5 seconds");
                    return true;
                }
            }
        }
    }

    public static final boolean matchesShinyOrbStand(boolean flag, ArmorStand armorStand) {
        return MobHeadTextureUtil.matchesEntityAlt(armorStand) && Objects.equals(MobHeadTextureUtil.resolveLabelForEntity(armorStand, null, 1, null), "ewogICJ0aW1lc3RhbXAiIDogMTYxODYwNjA5MDE0OSwKICAicHJvZmlsZUlkIiA6ICJhYTZhNDA5NjU4YTk0MDIwYmU3OGQwN2JkMzVlNTg5MyIsCiAgInByb2ZpbGVOYW1lIiA6ICJiejE0IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzgyY2RlMDY4ZTk5YTRmOThjMzFmODdiNGNjMDZiZTE0YjIyOWFjYTRmNzI4MWE0MTZjN2UyZjU1MzIyM2RiNzQiCiAgICB9CiAgfQp9") && (!flag || INSTANCE.isPlayerNearEntity(armorStand));
    }

    public static final boolean isShinyPigEntity(Pig pig) {
        return pig.isAlive() && MobHeadTextureUtil.matchesEntityAlt(pig) && MobHeadTextureUtil.resolveDistanceForEntityPrimary(pig) > 5.0E8 && !IGNORED_PIG_IDS.contains(pig.getId()) && !INSTANCE.isPlayerNearEntity(pig) && INSTANCE.isPigOutsideExclusion(pig);
    }

    public static final Unit onApproachFailed(Pig pig, String str) {
        INSTANCE.incrementPathFailureCount();
        targetPig = null;
        failedPigPos = pig.position();
        cachedApproachPos = null;
        return Unit.INSTANCE;
    }

    private void incrementPathFailureCount() {
        consecutivePathFailures++;
        if (consecutivePathFailures >= 20) {
            this.triggerAntistuckSwap("20 path failures");
        }
    }

    private Vec3 getTargetOrbPosition() {
        ArmorStand armorStand = targetOrbStand;
        if (armorStand != null) {
            ArmorStand armorStand2 = MobHeadTextureUtil.matchesEntityAlt(armorStand) && Objects.equals(MobHeadTextureUtil.resolveLabelForEntity(armorStand, null, 1, null), "ewogICJ0aW1lc3RhbXAiIDogMTYxODYwNjA5MDE0OSwKICAicHJvZmlsZUlkIiA6ICJhYTZhNDA5NjU4YTk0MDIwYmU3OGQwN2JkMzVlNTg5MyIsCiAgInByb2ZpbGVOYW1lIiA6ICJiejE0IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzgyY2RlMDY4ZTk5YTRmOThjMzFmODdiNGNjMDZiZTE0YjIyOWFjYTRmNzI4MWE0MTZjN2UyZjU1MzIyM2RiNzQiCiAgICB9CiAgfQp9") ? armorStand : null;
            if (armorStand2 != null) {
                lastPigPos = armorStand2.position();
                return lastPigPos;
            }
        }
        Vec3 vec = lastPigPos;
        if (lastPigPos == null) {
            vec = anchorPos;
            if (anchorPos == null) {
                vec = MinecraftAccessor.getPlayer().position();
            }
        }
        Vec3 vec2;
        label42: {
            armorStand = findNearestOrbWithDefaults(this, vec, false, 2, null);
            targetOrbStand = armorStand;
            if (armorStand != null) {
                vec2 = armorStand.position();
                if (vec2 != null) {
                    break label42;
                }
            }
            vec2 = lastPigPos;
        }
        lastPigPos = vec2;
        return lastPigPos;
    }

    public static final boolean isValidApproachPoint(boolean flag, Vec3 vec, Pig pig, Vec3 vec2) {
        return !FOUNTAIN_EXCLUSION_BOX.contains(vec2) && (flag || vec != null && INSTANCE.isBehindPigTowardOrb(vec2, pig, vec));
    }

    public final MacroStatsTracker.NamedEntry getPIGS_CAUGHT_COUNTER() {
        return PIGS_CAUGHT_COUNTER;
    }

    private boolean isBehindPigTowardOrb(Vec3 vec, Pig pig, Vec3 vec2) {
        Vec3 vec3 = new Vec3(vec.x - pig.getX(), 0.0, vec.z - pig.getZ());
        return vec3.lengthSqr() > 16.0 || WorldUtils.horizontalDistance(vec, MinecraftAccessor.getPlayer().position()) < 1.0 || vec3.dot(vec2) <= -0.2;
    }

    public static final boolean isRealPlayer(RemotePlayer remotePlayer) {
        return MobHeadTextureUtil.matchesPlayerPrimary(remotePlayer);
    }

    public final String getPhaseDisplayText() {
        return switch(currentPhase) {
            case SEARCHING ->
                "Searching for a Shiny Pig";
            case CLICKING_SHINY_PIG ->
                "Clicking Shiny Pig";
            case CATCHING_SHINY_PIG ->
                "Guiding pig to orb";
            case CLAIMING_SHINY_ORB ->
                "Claiming Shiny Orb";
            default ->
                throw new NoWhenBranchMatchedException();
        };
    }

    public static Pig findNearestPigWithDefaults(ShinyPigMacroFeature shinyPigMacroFeature, Vec3 vec, int idx, Object obj) {
        if ((idx & 1) != 0) {
            vec = MinecraftAccessor.getPlayer().position();
        }
        return shinyPigMacroFeature.findNearestShinyPig(vec);
    }

    public static final void markPigIgnored(Pig pig) {
        IGNORED_PIG_IDS.add(pig.getId());
        FireVeilController.INSTANCE.stopIfRunning();
        targetPig = null;
        INSTANCE.transitionPhase(ShinyPigMacroFeature.PigMacroPhase.SEARCHING);
        APPROACH_RECALC_COOLDOWN.reset();
        INSTANCE.incrementPathFailureCount();
    }

    private boolean isPlayerNearEntity(Entity entity) {
        List list = MobHeadTextureUtil.resolveItemsForPlayer(MinecraftAccessor.getPlayer());
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForEntity(entity);
        Iterator it = sequence.iterator();
        boolean flag;
        while (true) {
            if (!it.hasNext()) {
                flag = false;
                break;
            }
            label51: {
                Object obj = it.next();
                ArmorStand armorStand = (ArmorStand) obj;
                Component customName = armorStand.getCustomName();
                if (customName != null) {
                    String text = customName.getString();
                    if (text != null) {
                        String str = NebulaRuntime.parseTextSecondary(text);
                        if (str != null) {
                            String text2 = str;
                            Iterable iterable = list;
                            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                                flag = false;
                            } else {
                                Iterator it2 = iterable.iterator();
                                flag = false;
                                while (it2.hasNext()) {
                                    Object item = it2.next();
                                    String text3 = (String) item;
                                    if (text2.contains(text3)) {
                                        flag = true;
                                        break;
                                    }
                                }
                            }
                            break label51;
                        }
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


    public final boolean getBuyOrbs() {
        return (Boolean) buyOrbsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private Vec3 pushOutsideExclusionBox(Vec3 vec) {
        if (!FOUNTAIN_EXCLUSION_BOX.contains(vec)) {
            return vec;
        } else {
            Vec3 center = FOUNTAIN_EXCLUSION_BOX.getCenter();
            Vec3 vec2 = vec.subtract(center);
            Vec3 vec3 = vec2.x * vec2.x + vec2.z * vec2.z < 0.01 ? MinecraftAccessor.getPlayer().position().subtract(center) : vec2;
            Vec3 vec4 = new Vec3(vec3.x, 0.0, vec3.z).normalize();
            return MobHeadTextureUtil.transformVec(new Vec3(center.x + vec4.x * 4.5, vec.y, center.z + vec4.z * 4.5));
        }
    }

    private ArmorStand findNearestOrbStand(Vec3 vec, boolean flag) {
        Sequence sequence = MobHeadTextureUtil.getSequence();
        sequence = SequencesKt.filter(SequencesKt.filter(sequence, ShinyPigMacroFeature.OrbStandPredicate.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> ShinyPigMacroFeature.matchesShinyOrbStand(flag, (ArmorStand) armorStand)));
        Iterator it = sequence.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item = it.next();
            if (!it.hasNext()) {
                obj = item;
            } else {
                ArmorStand armorStand2 = (ArmorStand) item;
                double distance = armorStand2.position().distanceTo(vec);
                do {
                    Object item2 = it.next();
                    ArmorStand armorStand3 = (ArmorStand) item2;
                    double distance2 = armorStand3.position().distanceTo(vec);
                    if (Double.compare(distance, distance2) > 0) {
                        item = item2;
                        distance = distance2;
                    }
                } while (it.hasNext());
                obj = item;
            }
        }
        return (ArmorStand) obj;
    }

    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (Objects.equals(str, "Oink! Bring the pig back to the Shiny Orb!")) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            FireVeilController.INSTANCE.stopIfRunning();
            if (anchorPos == null) {
                NebulaChatLogger.processTextSecondary(this.getMacroName(), "Unable to get pending orb position!");
                return;
            }
            Vec3 vec = anchorPos;
            lastPigPos = vec;
            anchorPos = null;
            failedPigPos = null;
            cachedApproachPos = null;
            APPROACH_RECALC_COOLDOWN.reset();
            this.transitionPhase(ShinyPigMacroFeature.PigMacroPhase.CATCHING_SHINY_PIG);
        } else if (Objects.equals(str, "Oink! This pig has already been clicked by someone else!")) {
            if (targetPig != null) {
                Pig pig = targetPig;
                IGNORED_PIG_IDS.add(pig.getId());
            }
            this.clearRuntimeState();
        } else if (Objects.equals(str, "You may only \"own\" up to 2 shiny pigs at once.")) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), str);
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
        } else if (Objects.equals(str, "Oink! Use a Shiny Orb from the Pig Shop to capture the shiny from this piggy!")) {
            Integer intVal = this.findShinyOrbSlot();
            if (intVal != null) {
                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, intVal, false, null, 6, null);
                return;
            }
            FireVeilController.INSTANCE.stopIfRunning();
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            targetPig = null;
            this.transitionPhase(ShinyPigMacroFeature.PigMacroPhase.SEARCHING);
            if (this.acquireNextPigTarget()) {
                return;
            }
            if (!ShinyOrbBuyer.INSTANCE.startRestock()) {
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            }
        } else if (Objects.equals(str, "SHINY! The orb is charged! Click on it for loot!")) {
            targetPig = null;
            failedPigPos = null;
            cachedApproachPos = null;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            APPROACH_RECALC_COOLDOWN.reset();
            CLAIM_TIMEOUT_COOLDOWN.reset();
            this.transitionPhase(ShinyPigMacroFeature.PigMacroPhase.CLAIMING_SHINY_ORB);
        } else if (str.startsWith("SHINY! You received a Shiny Token") || str.startsWith("SHINY! You extracted Shiny Token")) {
            PIGS_CAUGHT_COUNTER.applyDistance(1.0);
            this.clearRuntimeState();
        } else if (str.startsWith("Your Shiny Orb and associated pig expired and disappeared.")) {
            this.clearRuntimeState();
        }
    }

    

    public static final class PigEntityPredicate implements Function1 {

        public static final ShinyPigMacroFeature.PigEntityPredicate INSTANCE = new ShinyPigMacroFeature.PigEntityPredicate();

        public final Boolean isPigEntity(Object obj) {
            return obj instanceof Pig;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isPigEntity(obj);
        }
    }

    public static final class OrbStandPredicate implements Function1 {

        public static final ShinyPigMacroFeature.OrbStandPredicate INSTANCE = new ShinyPigMacroFeature.OrbStandPredicate();

        public final Boolean isArmorStand(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isArmorStand(obj);
        }
    }

    public static final class TargetPigPredicate implements Function1 {

        public static final ShinyPigMacroFeature.TargetPigPredicate INSTANCE = new ShinyPigMacroFeature.TargetPigPredicate();

        public final Boolean isPigEntity(Object obj) {
            return obj instanceof Pig;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isPigEntity(obj);
        }
    }

    public static final class NearbyEntityRadiusPredicate implements Function1 {

        public final Vec3 center;

        public final double maxDistance;

        public NearbyEntityRadiusPredicate(Vec3 center2, double maxDistance2) {
            this.center = center2;
            this.maxDistance = maxDistance2;
        }

        public final Boolean isWithinRadius(Entity entity) {
            return entity.position().distanceTo(this.center) < this.maxDistance;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isWithinRadius((Entity) obj);
        }
    }

    public static final class LootDropPredicate implements Function1 {

        public static final ShinyPigMacroFeature.LootDropPredicate INSTANCE = new ShinyPigMacroFeature.LootDropPredicate();

        public final Boolean isRemotePlayer(Object obj) {
            return obj instanceof RemotePlayer;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isRemotePlayer(obj);
        }
    }

    public static enum PigMacroPhase {

        SEARCHING, CLICKING_SHINY_PIG, CATCHING_SHINY_PIG, CLAIMING_SHINY_ORB;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

   public final static class ComposeBetaBadgeSlot {
      public static final ShinyPigMacroFeature.ComposeBetaBadgeSlot INSTANCE = new ShinyPigMacroFeature.ComposeBetaBadgeSlot();
      public static Function2 betaBadgeContent = ComposableLambdaKt.composableLambdaInstance(-881015229, false, ((kotlin.jvm.functions.Function2) (composer, number) -> ShinyPigMacroFeature.ComposeBetaBadgeSlot.renderBetaBadge((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderBetaBadge(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            ShinyPigCardWidget.render(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getBetaBadgeContent() {
         return betaBadgeContent;
      }
   }
}
