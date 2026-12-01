package zip.nebula.client.feature.rift;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.FailsafeEvents.WarpOutFailsafeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.failsafes.detector.FailsafeWarpDetector;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.feature.rift.navigation.RiftZone;
import zip.nebula.client.feature.rift.sungecko.SunGeckoCombatController;
import zip.nebula.client.feature.rift.sungecko.SunGeckoHelperFeature;
public final class SunGeckoMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final SunGeckoMacroFeature INSTANCE = new SunGeckoMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);

    public static final KeybindSetting toggleSunGeckoMacroSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Sun Gecko Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> SunGeckoMacroFeature.handleGeckoMacroNow(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null);

    public static final SliderSetting rotationSpeedSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.1, 3.0, 1, null, null, null, 452, null);

    public static final ToggleSetting useHolyIceSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Use Holy Ice", "Swaps to Holy Ice for its ability when a hazard or trap can't be avoided, then back to the item you started the macro with.", null, null, 24, null);

    public static final SliderSetting minRiftTimeSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 300, "Minimum Rift Time", "Rift Time needed to start a fight. Below it the macro leaves the Rift and comes back with a full timer.", 120, 900, 0, DurationUnit.SECONDS, null, null, 416, null);

    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);

    public static final List SUN_GECKO_STATS = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Sun Gecko Stats", null, ((kotlin.jvm.functions.Function0) SunGeckoMacroFeature::shouldGeckoMacro), null, SunGeckoHelperFeature.SunGeckoHudSingletons.INSTANCE.getComposableContent(), 10, null));

    public static final MacroStatsTracker.NamedEntry killsStat = INSTANCE.getSessionStats().getText("Kills");

    public static final MacroStatsTracker.NamedEntry failsStat = INSTANCE.getSessionStats().getText("Fails");

    public static final MacroStatsTracker.NamedEntry essenceStat = INSTANCE.getSessionStats().getText("Essence");

    public static final MacroStatsTracker.NamedEntry killTimeStat = INSTANCE.getSessionStats().getText("Kill Time");

    public static final AreaRequirement theMountaintop = new AreaRequirement("The Mountaintop", ((kotlin.jvm.functions.Function0) () -> SunGeckoMacroFeature.canSunGeckoMacroFeatureNow((SunGeckoMacroFeature) (INSTANCE))));

    public static final MacroTravelTask areaReturnHandler = new SunGeckoMacroFeature.VillagePlazaTravelHandler();

    public static int counter;

    public static final Set TRACKED_SET;

    public static final Set ACTIVE_TRACKED_SET;

    public static final Vec3 TARGET_POSITION = new Vec3(38.5, 89.0, 18.5);

    public static final Vec3 ACTIVE_TARGET_POSITION = new Vec3(38.5, 89.0, 16.5);

    public static final Regex DURATION_SECONDS_REGEX = new Regex("Motes: ([\\d,]+)");

    public static final Regex ACTIVE_DURATION_SECONDS_REGEX = new Regex("\\+(\\d+) Sun Gecko Essence");

    public static final List ITEMS;

    public static final List ACTIVE_ITEMS;

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);

    public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(30, DurationUnit.SECONDS);

    public static final long CURRENT_TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);

    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(400, DurationUnit.MILLISECONDS), DurationKt.toDuration(0, DurationUnit.MILLISECONDS), DurationKt.toDuration(300, DurationUnit.MILLISECONDS), null);

    public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(DurationKt.toDuration(1500, DurationUnit.MILLISECONDS), DurationKt.toDuration(0, DurationUnit.MILLISECONDS), DurationKt.toDuration(500, DurationUnit.MILLISECONDS), null);

    public static final CooldownTimer cooldownTimer = new CooldownTimer(CURRENT_TIMEOUT_DURATION);

    public static final CooldownTimer currentTimeoutTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));

    public static int activeCounter;

    public static Instant lastTriggeredAt;

    public static boolean active;

    public static int currentCounter;

    public static Vec3 targetPosition;

    public static double threshold;

    public static int primaryCounter;

    public static Instant activeLastTriggeredAt = Instant.Companion.getDISTANT_PAST();

    public static boolean currentActive;

    public static boolean primaryActive;

    public static SunGeckoMacroFeature.KillTimestampEntry killTimestampEntry;

    public static final ArrayDeque queue = new ArrayDeque();

    private Vec3 resolvePosition(ArmorStand armorStand) {
        Vec3 vec = MinecraftAccessor.getPlayer().position();
        Iterable iterable = ITEMS;
        Collection list = new ArrayList();
        for (Object item : iterable) {
            double value = ((Number) item).doubleValue();
            Iterable iterable2 = RangesKt.until(0, 16);
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
            Iterator it = iterable2.iterator();
            while (it.hasNext()) {
                int idx = ((IntIterator) it).nextInt();
                double value2 = (Math.PI * 2) * (double) idx / (double) 16;
                list2.add(TARGET_POSITION.add(Math.cos(value2) * value, 0.0, Math.sin(value2) * value));
            }
            Iterable iterable3 = (List) list2;
            CollectionsKt.addAll(list, iterable3);
        }
        List list3 = (List) list;
        iterable = list3;
        list = new ArrayList();
        for (Object item2 : iterable) {
            Vec3 vec2 = (Vec3) item2;
            if (WorldUtils.horizontalDistance(vec2, vec) > 0.6 && INSTANCE.canPosition(vec2) && INSTANCE.resolvePosition(INSTANCE.collectPosition(vec2), armorStand) != null) {
                list.add(item2);
            }
        }
        iterable = (List) list;
        Iterator it2 = iterable.iterator();
        Object obj;
        if (!it2.hasNext()) {
            obj = null;
        } else {
            list = (Collection) it2.next();
            if (!it2.hasNext()) {
                obj = list;
            } else {
                Vec3 vec3 = (Vec3) list;
                double horizDist = WorldUtils.horizontalDistance(vec3, vec);
                do {
                    Object item3 = it2.next();
                    Vec3 vec4 = (Vec3) item3;
                    double horizDist2 = WorldUtils.horizontalDistance(vec4, vec);
                    if (Double.compare(horizDist, horizDist2) > 0) {
                        list = (Collection) item3;
                        horizDist = horizDist2;
                    }
                } while (it2.hasNext());
                obj = list;
            }
        }
        return (Vec3) obj;
    }

    private void sendCommandGeckoMacro() {
        int idx = activeCounter++;
        cooldownTimer.reset();
        NebulaChatLogger.valueWithDefaults("/warp wizard", false, 2, null);
    }

    public final MacroStatsTracker.NamedEntry getEssenceStat() {
        return essenceStat;
    }

    @Override
    public void onFullPause() {
        this.clearRuntimeState();
    }

    @Override
    public boolean onFailsafeResume() {
        this.clearRuntimeState();
        activeCounter = 0;
        return true;
    }

    @Override
    public void resetTransientState() {
        this.clearRuntimeState();
        primaryCounter = 0;
        activeLastTriggeredAt = Instant.Companion.getDISTANT_PAST();
        currentActive = false;
        killTimestampEntry = null;
        activeCounter = 0;
    }

    @Override
    public MacroTravelTask createReturnRoute() {
        return areaReturnHandler;
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private Number getMinRiftTime() {
        return (Number) minRiftTimeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return theMountaintop;
    }

    public final AimSettings getRotationOptions() {
        return new AimSettings(this.getRotationSpeed().doubleValue());
    }

    public final int getCounter() {
        return counter;
    }


    @Subscribe(priority = 169)
    private void onWarpOutFailsafeEvent(WarpOutFailsafeEvent warpOutFailsafeEvent) {
        if (activeCounter > 0) {
            warpOutFailsafeEvent.cancel();
        }
    }

    private void updateGeckoMacro() {
        SunGeckoCombatController.INSTANCE.updateGeckoCombatSafe();
        if (SunGeckoHelperFeature.INSTANCE.isActive()) {
            this.handleGeckoMacro(true);
        }
    }

    private void handleTheTime(String str) {
        if (!Objects.equals(str, "The Time Chamber")) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        } else {
            if (!active) {
                active = true;
                currentCounter = 0;
                targetPosition = null;
                timeoutTimer.reset();
            }
            if (lastTriggeredAt != null) {
                if (!this.hasGeckoMacro()) {
                    lastTriggeredAt = null;
                    SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                }
            } else if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                String[] strs = new String[] { "Enter..." };
                Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
                if (intVal != null) {
                    int idx = intVal;
                    SkyBlockMenuHelper.INSTANCE.updateCount(idx, 0, ContainerInput.PICKUP);
                    FailsafeWarpDetector.applyWithDefaults(FailsafeWarpDetector.INSTANCE, 0L, 1, null);
                    lastTriggeredAt = System.INSTANCE.now();
                }
            }
        }
    }

    private boolean isGeckoMacro() {
        return activeCounter > 0 && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT;
    }

    public static final boolean shouldGeckoMacro() {
        return INSTANCE.getShowHud();
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        if (primaryActive && !this.shouldGeckoMacroNow()) {
            this.updateGeckoMacro();
        }
        primaryActive = this.shouldGeckoMacroNow();
        boolean flag = SunGeckoHelperFeature.INSTANCE.isGeckoMacro() || this.matchesGeckoMacro();
        if (flag) {
            currentTimeoutTimer.reset();
        }
        Iterable active_tracked_set = SunGeckoHelperFeature.INSTANCE.getACTIVE_TRACKED_SET();
        boolean matched;
        if (active_tracked_set instanceof Collection && ((Collection) active_tracked_set).isEmpty()) {
            matched = false;
        } else {
            Iterator it = active_tracked_set.iterator();
            matched = false;
            while (it.hasNext()) {
                Object obj = it.next();
                SunGeckoHelperFeature.GeckoModifier geckoModifier = (SunGeckoHelperFeature.GeckoModifier) obj;
                if (ACTIVE_TRACKED_SET.contains(geckoModifier)) {
                    matched = true;
                    break;
                }
            }
        }
        if (matched) {
            this.handleTextNow("Revival and Brand New Dance aren't supported yet, turn them off in Oruo's Time Chamber Modifiers menu.");
        } else if (this.isGeckoMacro()) {
            this.updateGeckoMacroFast();
        } else if (this.shouldGeckoMacroNow()) {
            SunGeckoCombatController.INSTANCE.updateGeckoCombat();
        } else if (flag) {
            this.updateGeckoMacroDirect();
        } else if (SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT().length() > 0 && CooldownTimer.hasElapsedWithDefaults(currentTimeoutTimer, false, 1, null)) {
            this.returnOrStop("Not at the Mountaintop.");
        }
    }


    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb12c0} ({@code Java_zip_nebula_client_IlllllllllIlllIIIIlIIllIlIIIIlIIllIIllIllIllIIIIIlIIllIlIIlllllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/IlllllllllIlllIIIIlIIllIlIIIIlIIllIIllIllIllIIIIIlIIllIlIIlllllI}
     * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
    @Override
    public native void onDisable();



    public final String getLeavingThe() {
        return this.isGeckoMacro() ? "Leaving the Rift" : (this.isTravelling() ? "Travelling" : (SunGeckoHelperFeature.INSTANCE.isGeckoMacro() ? (SunGeckoHelperFeature.INSTANCE.isActive() ? "Leaving the chamber" : "Fighting") : (lastTriggeredAt != null ? "Entering" : "At Oruo")));
    }

    @Override
    public void clearRuntimeState() {
        SunGeckoCombatController.INSTANCE.updateGeckoCombatSafe();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopIfRunning();
        lastTriggeredAt = null;
        active = false;
        currentCounter = 0;
        targetPosition = null;
        primaryActive = false;
    }

    private boolean shouldGeckoMacroNow() {
        return SunGeckoHelperFeature.INSTANCE.isGeckoMacro() && !SunGeckoHelperFeature.INSTANCE.isActive();
    }

    private boolean isGeckoMacroNow() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT && RiftModule.INSTANCE.getRiftZone() == RiftZone.VillagePlaza;
    }

    private boolean hasHitResult(HitResult hitResult) {
        Entity entity = hitResult instanceof EntityHitResult ? (hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null).getEntity() : null;
        return entity instanceof ArmorStand && WorldUtils.horizontalDistance(((ArmorStand) entity).position(), TARGET_POSITION) < 0.5;
    }

    public static final Vec3 getACTIVE_TARGET_POSITION() {
        return ACTIVE_TARGET_POSITION;
    }

    @Override
    public boolean shouldReturnBack() {
        return !SunGeckoHelperFeature.INSTANCE.isGeckoMacro();
    }

    private boolean canPosition(Vec3 vec) {
        BlockPos pos = BlockPos.containing(vec).below();
        if (!WorldUtils.getBlockStateOrCached(pos).getCollisionShape(MinecraftAccessor.getLevel(), pos).isEmpty() && PathGeometryHelper.INSTANCE.hasStandingClearance(vec)) {
            double value = 0.6;
            AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, SunGeckoMacroFeature.PlayerFilter.INSTANCE), new SunGeckoMacroFeature.ConditionPredicate(vec, value));
            boolean matched;
            label31: {
                for (Object item : KotlinResultUtils.iterable(sequence2)) {
                    Player player = (Player) item;
                    if (player != MinecraftAccessor.getPlayer()) {
                        matched = false;
                        break label31;
                    }
                }
                matched = true;
            }
            if (matched) {
                return true;
            }
        }
        return false;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleSunGeckoMacroSetting;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb12c0} ({@code Java_zip_nebula_client_IlllllllllIlllIIIIlIIllIlIIIIlIIllIIllIllIllIIIIIlIIllIlIIlllllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/IlllllllllIlllIIIIlIIllIlIIIIlIIllIIllIllIllIIIIIlIIllIlIIlllllI}
     * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
    @Override
    public native boolean onEnable();

    private Double resolvePosition(Vec3 vec, ArmorStand armorStand) {
        Iterable iterable = CollectionsKt.plus(CollectionsKt.listOf(Double.valueOf(threshold)), ACTIVE_ITEMS);
        Iterator it = iterable.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                double value = ((Number) item).doubleValue();
                Vec3 vec2 = armorStand.position().add(0.0, (double) armorStand.getBbHeight() * value, 0.0);
                if (!INSTANCE.hasHitResult(RaycastUtil.raycastCombinedDefault(RaycastUtil.INSTANCE, vec, vec2, 0.0, MinecraftAccessor.getPlayer().entityInteractionRange() - 0.5, null, false, false, null, 244, null))) {
                    continue;
                }
                obj = item;
                break;
            }
        return (Double) obj;
    }

    @Subscribe
    private void onPre(HandleKeybindsEvent.Pre pre) {
        if (this.shouldGeckoMacroNow()) {
            SunGeckoCombatController.INSTANCE.updateGeckoCombatNow();
        }
    }


    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfb12c0} ({@code Java_zip_nebula_client_IlllllllllIlllIIIIlIIllIlIIIIlIIllIIllIllIllIIIIIlIIllIlIIlllllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/IlllllllllIlllIIIIlIIllIlIIIIlIIllIIllIllIllIIIIIlIIllIlIIlllllI}
     * @jniSymbol {@code lIIIlIIIIIIIIllIIlIlllIlIlIlIlIlIIIllIlIlIllIIlIIIllIIIllIllIlII}
    */
    @Override
    public native void onSchedulerBreakStart();

    public static final boolean canSunGeckoMacroFeature(SunGeckoMacroFeature sunGeckoMacroFeature) {
        return sunGeckoMacroFeature.isGeckoMacroNow();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }











    @Override
    public List getFeatureSettings() {
        return SUN_GECKO_STATS;
    }

    public SunGeckoMacroFeature() {
        super("Sun Gecko Macro", RiftModule.INSTANCE, null, 0L, 12, null);
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(SunGeckoMacroFeature.class, "rotationSpeed", "getRotationSpeed()Ljava/lang/Number;", 0), new PropertyReference1Impl(SunGeckoMacroFeature.class, "useHolyIce", "getUseHolyIce()Z", 0), new PropertyReference1Impl(SunGeckoMacroFeature.class, "minRiftTime", "getMinRiftTime()Ljava/lang/Number;", 0), new PropertyReference1Impl(SunGeckoMacroFeature.class, "showHud", "getShowHud()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        RiftZone[] riftZones = new RiftZone[] { RiftZone.Mountaintop, RiftZone.Otherside, RiftZone.Continuum, RiftZone.TimeChamber };
        TRACKED_SET = SetsKt.setOf(riftZones);
        SunGeckoHelperFeature.GeckoModifier[] geckoModifiers = new SunGeckoHelperFeature.GeckoModifier[] { SunGeckoHelperFeature.GeckoModifier.REVIVAL, SunGeckoHelperFeature.GeckoModifier.BRAND_NEW_DANCE };
        ACTIVE_TRACKED_SET = SetsKt.setOf(geckoModifiers);
        Double[] doubleVals = new Double[] { 1.5, 2.2 };
        ITEMS = CollectionsKt.listOf(doubleVals);
        Double[] doubleVals2 = new Double[] { 0.5, 0.8, 0.2 };
        ACTIVE_ITEMS = CollectionsKt.listOf(doubleVals2);
        threshold = ((Number) CollectionsKt.first(ACTIVE_ITEMS)).doubleValue();
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xfb12c0}
     * JNI Export: {@code Java_zip_nebula_client_IlllllllllIlllIIIIlIIllIlIIIIlIIllIIllIllIllIIIIIlIIllIlIIlllllI__00024obliqa}
     * Original Class: {@code zip/nebula/client/IlllllllllIlllIIIIlIIllIlIIIIlIIllIIllIllIllIIIIIlIIllIlIIlllllI}
     */
    private static native void $obliqa();

    private boolean matchesGeckoMacro() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT && TRACKED_SET.contains(RiftModule.INSTANCE.getRiftZone());
    }

    private boolean hasGeckoMacro() {
        boolean flag;
        if (lastTriggeredAt != null) {
            Instant instant = lastTriggeredAt;
            flag = KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), instant), TIMEOUT_DURATION) < 0;
        } else {
            flag = false;
        }
        return flag;
    }

    @Override
    public boolean onDeath() {
        this.handleGeckoMacro(false);
        return true;
    }

    private int resolveGeckoMacro() {
        int idx = this.getMinRiftTime().intValue();
        Object intVal = (CollectionsKt.maxOrNull(((Iterable<Comparable>)(queue))));
        int index = (int) ((double) (intVal != null ? intVal : 0) * 1.3);
        short mask = 150;
        return Math.max(idx, Math.max(index, mask));
    }

    private void updateGeckoMacroNow() {
        killTimestampEntry = new SunGeckoMacroFeature.KillTimestampEntry(System.INSTANCE.now(), MinecraftAccessor.getPlayer().experienceLevel);
        currentActive = false;
    }

    public final boolean getUseHolyIce() {
        return (Boolean) useHolyIceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private void handleGeckoMacro(boolean flag) {
        if (killTimestampEntry != null) {
            SunGeckoMacroFeature.KillTimestampEntry killTimestampEntry2 = killTimestampEntry;
            killTimestampEntry = null;
            queue.addLast(killTimestampEntry2.getCounter() - MinecraftAccessor.getPlayer().experienceLevel);
            if (queue.size() > 5) {
                queue.removeFirst();
            }
            if (flag) {
                killsStat.applyDistance(1.0);
                killTimeStat.applyDistance((double) KotlinStdlib.durationInWholeSeconds(KotlinStdlib.instantMinus(System.INSTANCE.now(), killTimestampEntry2.getLastTriggeredAt())));
            } else {
                failsStat.applyDistance(1.0);
            }
        }
    }

    public static final boolean canSunGeckoMacroFeatureNow(SunGeckoMacroFeature sunGeckoMacroFeature) {
        return sunGeckoMacroFeature.matchesGeckoMacro();
    }

    private Number getRotationSpeed() {
        return (Number) rotationSpeedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private void updateGeckoMacroSafe() {
        if (currentActive) {
            this.handleTextNow("Rift Time is too low to fight the Sun Gecko even after refilling it.");
        } else {
            currentActive = true;
            this.handleText("Rift Time is low, leaving the Rift to refill it.");
        }
    }

    private void updateGeckoMacroDirect() {
        Object obj = null;
        Object item = null;
        Object textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        String str = textAlt != null ? NebulaRuntime.parseTextSecondary(((String) textAlt)) : null;
        if (str != null) {
            this.handleTheTime(str);
        } else {
            active = false;
            if (!this.hasGeckoMacro() && System.INSTANCE.now().compareTo(activeLastTriggeredAt) >= 0) {
                lastTriggeredAt = null;
                if (MinecraftAccessor.getPlayer().experienceLevel < this.resolveGeckoMacro()) {
                    this.updateGeckoMacroSafe();
                } else {
                    Integer intVal = this.resolveGeckoMacroNow();
                    if ((intVal != null ? intVal : 5000) < 5000) {
                        this.handleTextNow("Not enough Motes to enter the Time Chamber.");
                    } else {
                        Vec3 vec = TARGET_POSITION;
                        double value = 2.0;
                        AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
                        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                        Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, SunGeckoMacroFeature.ActiveArmorStandFilter.INSTANCE), new SunGeckoMacroFeature.ArmorStandFilter(vec, value));
                        Iterator it = sequence2.iterator();
                        while (true) {
                            if (!it.hasNext()) {
                                textAlt = null;
                                break;
                            }
                            label118: {
                                obj = it.next();
                                ArmorStand armorStand = (ArmorStand) obj;
                                Component customName = armorStand.getCustomName();
                                if (customName != null) {
                                    textAlt = customName.getString();
                                    if (textAlt != null) {
                                        textAlt = NebulaRuntime.parseTextSecondary(((String) textAlt));
                                        break label118;
                                    }
                                }
                                textAlt = null;
                            }
                            if (Objects.equals(textAlt, "Oruo The Almighty")) {
                                textAlt = obj;
                                break;
                            }
                        }
                        Object armorStand2 = (textAlt);
                        if ((ArmorStand)(textAlt) == null) {
                            this.handlePosition(ACTIVE_TARGET_POSITION);
                        } else {
                            ArmorStand armorStand3 = ((ArmorStand) armorStand2);
                            Double value2 = this.resolvePosition(MinecraftAccessor.getPlayer().getEyePosition(), armorStand3);
                            if (value2 != null) {
                                if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                                    PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                                }
                                threshold = value2;
                                RotationHandle rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new EntityAim(armorStand3, value2, MinecraftAccessor.getPlayer().entityInteractionRange()), this.getRotationOptions(), false, 4, null);
                                if (rotationHandle.isStatePrimary() && activeTimeoutTimer.hasElapsed(true)) {
                                    currentCounter++;
                                    if (currentCounter > 4) {
                                        this.handleTextNow("Oruo The Almighty doesn't respond.");
                                    } else {
                                        if (this.hasHitResult(MinecraftAccessor.getInstance().hitResult)) {
                                            InputController.INSTANCE.rightClick();
                                        }
                                    }
                                }
                            } else {
                                label106: {
                                    if (targetPosition != null) {
                                        Vec3 vec2 = targetPosition;
                                        item = WorldUtils.horizontalDistance(vec2, MinecraftAccessor.getPlayer().position()) > 0.6 && INSTANCE.resolvePosition(INSTANCE.collectPosition(vec2), armorStand3) != null ? vec2 : null;
                                        if (item != null) {
                                            break label106;
                                        }
                                    }
                                    item = this.resolvePosition(armorStand3);
                                }
                                targetPosition = ((Vec3)(item));
                                Vec3 vec3 = targetPosition;
                                if (targetPosition == null) {
                                    vec3 = ACTIVE_TARGET_POSITION;
                                }
                                this.handlePosition(vec3);
                            }
                        }
                    }
                }
            }
        }
    }

    private void updateGeckoMacroFast() {
        if (CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
            if (activeCounter >= 4) {
                this.handleTextNow("Couldn't leave the Rift with /warp wizard.");
            } else {
                this.sendCommandGeckoMacro();
            }
        }
    }

    public static final Unit handleGeckoMacroNow(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    private void handleText(String str) {
        NebulaChatLogger.processText(this.getMacroName(), str);
        this.clearRuntimeState();
        this.sendCommandGeckoMacro();
    }

    private Integer resolveGeckoMacroNow() {
        Iterator it = TabListStateTracker.INSTANCE.getSecondaryItems().iterator();
        Integer intVal;
        while (true) {
            if (!it.hasNext()) {
                intVal = null;
                break;
            }
            label31: {
                String str = (String) it.next();
                MatchResult match = KotlinStringUtils.regexFind(DURATION_SECONDS_REGEX, str);
                if (match != null) {
                    List groups = match.getGroupValues();
                    if (groups != null) {
                        String text = (String) groups.get(1);
                        if (text != null) {
                            String text2 = text.replace(",", "");
                            if (text2 != null) {
                                intVal = StringsKt.toIntOrNull(text2);
                                break label31;
                            }
                        }
                    }
                }
                intVal = null;
            }
            Integer intVal2 = intVal;
            if (intVal2 != null) {
                intVal = intVal2;
                break;
            }
        }
        return intVal;
    }

    private void handlePosition(Vec3 vec) {
        PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromVec3(vec), null, new PathfindingEngine.Settings(0.5, TARGET_POSITION.add(0.0, 1.0, 0.0)), null, 10, null);
    }

    private void handleTextNow(String str) {
        NebulaChatLogger.processTextSecondary(this.getMacroName(), str);
        DesktopNotificationService.INSTANCE.processText(this.getMacroName(), str);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
    }

    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (str.contains("Your motes purse is not as strong as your will")) {
            this.handleTextNow("Not enough Motes to enter the Time Chamber.");
        } else if (str.contains("your risk outweighs the reward")) {
            this.updateGeckoMacroSafe();
        } else if (str.contains("you must be closer to its entrance")) {
            lastTriggeredAt = null;
        } else if (str.contains("The Time Chamber is not currently available")) {
            this.updateGeckoMacroCached();
        } else if (str.startsWith("[Important] This server will restart soon")) {
            this.handleText("The server is restarting, moving to another one.");
        } else if (str.startsWith("You haven't unlocked this fast travel destination!") && activeCounter > 0) {
            this.handleTextNow("Can't leave the Rift, /warp wizard isn't unlocked.");
        } else if (str.startsWith("[NPC] Sun Gecko: Let us train together")) {
            this.updateGeckoMacroNow();
        } else {
            MatchResult match = KotlinStringUtils.regexFind(ACTIVE_DURATION_SECONDS_REGEX, str);
            if (match != null) {
                MatchResult match2 = match;
                essenceStat.applyDistance(Double.parseDouble((String) match2.getGroupValues().get(1)));
            }
        }
    }

    public final MacroStatsTracker.NamedEntry getFailsStat() {
        return failsStat;
    }

    public final String getText() {
        return killsStat.getDistance() > 0.0 ? (int) (killTimeStat.getDistance() / killsStat.getDistance()) + "s" : "-";
    }


    private void updateGeckoMacroCached() {
        lastTriggeredAt = null;
        primaryCounter++;
        if (primaryCounter > 3) {
            this.handleTextNow("The Time Chamber is not available.");
        } else {
            activeLastTriggeredAt = KotlinStdlib.instantPlus(System.INSTANCE.now(), ACTIVE_TIMEOUT_DURATION);
        }
    }

    public final MacroStatsTracker.NamedEntry getKillsStat() {
        return killsStat;
    }

    private Vec3 collectPosition(Vec3 vec) {
        return vec.add(0.0, (double) MinecraftAccessor.getPlayer().getEyeHeight(), 0.0);
    }

    public static final class ArmorStandFilter implements Function1 {

        public final Vec3 targetPosition;

        public final double threshold;

        public ArmorStandFilter(Vec3 targetPosition2, double threshold2) {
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

    public static final class ActiveArmorStandFilter implements Function1 {

        public static final SunGeckoMacroFeature.ActiveArmorStandFilter INSTANCE = new SunGeckoMacroFeature.ActiveArmorStandFilter();

        public final Boolean canStandFilter(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canStandFilter(obj);
        }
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


    public static final class KillTimestampEntry {

        public final Instant lastTriggeredAt;

        public final int counter;

        public KillTimestampEntry(Instant lastTriggeredAt2, int counter2) {
            this.lastTriggeredAt = lastTriggeredAt2;
            this.counter = counter2;
        }

        public final Instant getLastTriggeredAt() {
            return this.lastTriggeredAt;
        }

        public final int getCounter() {
            return this.counter;
        }
    }

    public static final class PlayerFilter implements Function1 {

        public static final SunGeckoMacroFeature.PlayerFilter INSTANCE = new SunGeckoMacroFeature.PlayerFilter();

        public final Boolean canPlayerFilter(Object obj) {
            return obj instanceof Player;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canPlayerFilter(obj);
        }
    }

    public static final class VillagePlazaTravelHandler implements MacroTravelTask {

        public final RiftReturnAction theVillagePlaza = new RiftReturnAction(RiftWarpDestination.THE_BANKSTER, "the Village Plaza", ((kotlin.jvm.functions.Function0) SunGeckoMacroFeature.VillagePlazaTravelHandler::shouldPlazaTravel));

        @Override
        public void start(Function0 action, Function1 callback) {
            this.theVillagePlaza.start(((kotlin.jvm.functions.Function0) () -> SunGeckoMacroFeature.VillagePlazaTravelHandler.handleVillagePlazaTravelHandler(this, action, callback)), callback);
        }

        public static final boolean shouldPlazaTravel() {
            return SunGeckoMacroFeature.canSunGeckoMacroFeatureNow(SunGeckoMacroFeature.INSTANCE) || SunGeckoMacroFeature.canSunGeckoMacroFeature(SunGeckoMacroFeature.INSTANCE);
        }

        public static final Unit handleVillagePlazaTravelHandler(SunGeckoMacroFeature.VillagePlazaTravelHandler villagePlazaTravelHandler, Function0 action, Function1 callback) {
            villagePlazaTravelHandler.dispatchActionCallbackNow(action, callback);
            return Unit.INSTANCE;
        }

        public static final void dispatchActionCallback(Function0 action, Function1 callback) {
            if (SunGeckoMacroFeature.canSunGeckoMacroFeatureNow(SunGeckoMacroFeature.INSTANCE)) {
                action.invoke();
            } else {
                callback.invoke("The walk up from the Village Plaza ended outside The Mountaintop.");
            }
        }

        private void dispatchActionCallbackNow(Function0 action, Function1 callback) {
            if (SunGeckoMacroFeature.canSunGeckoMacroFeatureNow(SunGeckoMacroFeature.INSTANCE)) {
                action.invoke();
            } else {
                SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(SunGeckoMacroFeature.getACTIVE_TARGET_POSITION());
                WalkSettings walkSettings = new WalkSettings(null, false, null, false, false, false, null, null, false, 0.0, null, 2047, null);
                Runnable task = () -> SunGeckoMacroFeature.VillagePlazaTravelHandler.dispatchActionCallback(action, callback);
                PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, null, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> SunGeckoMacroFeature.VillagePlazaTravelHandler.dispatchHandlerCallback(callback, (java.lang.String) str)), walkSettings), null, 10, null);
            }
        }

        @Override
        public void cancel() {
            this.theVillagePlaza.cancel();
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }

        public static final Unit dispatchHandlerCallback(Function1 callback, String str) {
            callback.invoke("Couldn't walk from the Village Plaza to Oruo: " + str);
            return Unit.INSTANCE;
        }
    }
}
