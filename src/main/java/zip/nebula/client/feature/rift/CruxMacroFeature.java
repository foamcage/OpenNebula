package zip.nebula.client.feature.rift;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.assets.IconSource;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.WarpOutFailsafeEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.rift.crux.CruxAccessoryTier;
import zip.nebula.client.feature.rift.crux.CruxAreaTravelHandler;
import zip.nebula.client.feature.rift.crux.CruxBehaviorContext;
import zip.nebula.client.feature.rift.crux.CruxMacroCombatHelper;
import zip.nebula.client.feature.rift.crux.CruxMacroHudOverlay;
import zip.nebula.client.feature.rift.crux.CruxMacroStateHelper;
import zip.nebula.client.feature.rift.crux.CruxMobBehavior;
import zip.nebula.client.feature.rift.crux.CruxMobCandidate;
import zip.nebula.client.feature.rift.crux.CruxMobScanner;
import zip.nebula.client.feature.rift.crux.CruxStrafeController;
import zip.nebula.client.feature.rift.crux.CruxTalismanState;
import zip.nebula.client.feature.rift.crux.RiftCruxMobType;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.feature.rift.navigation.RiftZone;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class CruxMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final CruxMacroFeature INSTANCE = new CruxMacroFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(CruxMacroFeature.class, "targetMode", "getTargetMode()I", 0),
        new PropertyReference1Impl(CruxMacroFeature.class, "mobSelection", "getMobSelection()[I", 0),
        new PropertyReference1Impl(CruxMacroFeature.class, "autoUpgrade", "getAutoUpgrade()Z", 0),
        new PropertyReference1Impl(CruxMacroFeature.class, "rotationSpeed", "getRotationSpeed()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(CruxMacroFeature.class, "showHud", "getShowHud()Z", 0)
    };
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null
    );
    public static final Role role = Role.Alpha;
    public static final KeybindSetting toggleCruxMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Crux Macro", null,
        (Function1) boolVal -> toggleMacro((Boolean) boolVal), null, null, 52, null
    );
    public static final DropdownSetting targetModeDelegate = FeatureBase.selectorSettingWithDefaults(
        INSTANCE, 0, "Target Mode",
        "Where to hunt. Talisman Progress reads the Crux Talisman in your Rift inventory and goes where the mob closest to its next kill milestone lives, then where the next tier's crux drops. Checked Mobs stays where a checked mob lives. Either way it kills every checked crux around, picking each one by distance, height and other players nearby.",
        new String[] { "Talisman Progress", "Checked Mobs" }, null, null, 48, null
    );
    public static final OrderableMultiSelectSetting mobSelectionDelegate = FeatureBase.multiSelectorSettingWithDefaults(
        INSTANCE, CruxMacroStateHelper.defaultMobSelectionOrdinals(), "Crux Mobs",
        "Mobs the macro may hunt, in both modes. Shadow needs the Supreme Timecharm, Scribe the mrahcemiT esrevrorriM and the Chicken N Egg Timecharm, Puff the Vampiric Timecharm and a Berberis Blowgun in the hotbar. Living Stillness drains Rift Time without full Living Metal armor, so Frozille is off by default.",
        RiftCruxMobType.Companion.getLabelArray(), CollectionsKt.listOf(new IconSource("hypixel_heads")),
        null, null, 96, null
    );
    public static final ToggleSetting autoUpgradeDelegate = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Auto Upgrade Talisman",
        "Once every mob of the talisman's tier is maxed, hunts the cruxes the next tier needs and crafts it.",
        (Function0) () -> INSTANCE.getTargetMode() != 0, null, 16, null
    );
    public static final SliderSetting rotationSpeedDelegate = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.1, 3.0, 1, null, null, null, 452, null
    );
    public static final ToggleSetting showHudDelegate = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Show Stats HUD", null, null, null, 28, null
    );
    public static final List ITEMS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE, "Crux Stats", null, (Function0) INSTANCE::getShowHud, null,
            CruxMacroFeature.CruxHudSingletons.INSTANCE.getComposableContent(), 10, null
        )
    );
    public static final MacroStatsTracker.NamedEntry kills = INSTANCE.getSessionStats().getText("Kills");
    public static final MacroStatsTracker.NamedEntry cruxes = INSTANCE.getSessionStats().getText("Cruxes");
    public static final MacroStatsTracker.NamedEntry upgrades = INSTANCE.getSessionStats().getText("Upgrades");
    public static final List ACTIVE_ITEMS = CollectionsKt.listOf(new String[] {
        "You need to secure ", "You do not have enough time", "Help out Inverted Sirius before crossing"
    });
    public static final long LAST_TIMESTAMP = DurationKt.toDuration(3, DurationUnit.SECONDS);
    public static final long ACTIVE_LAST_TIMESTAMP = DurationKt.toDuration(1500, DurationUnit.MILLISECONDS);
    public static final long CURRENT_LAST_TIMESTAMP = DurationKt.toDuration(60, DurationUnit.SECONDS);
    public static final List CURRENT_ITEMS = CruxMacroStateHelper.createDefaultAvoidanceRegions();
    public static final Set TRACKED_SET = SetsKt.setOf(new RiftZone[] {
        RiftZone.VillagePlaza, RiftZone.WestVillage, RiftZone.LivingStillness
    });
    public static final long PRIMARY_LAST_TIMESTAMP = DurationKt.toDuration(30, DurationUnit.SECONDS);
    public static final long SECONDARY_LAST_TIMESTAMP = DurationKt.toDuration(60, DurationUnit.SECONDS);
    public static final long CACHED_LAST_TIMESTAMP = DurationKt.toDuration(5, DurationUnit.MINUTES);
    public static final long NEXT_LAST_TIMESTAMP = DurationKt.toDuration(2, DurationUnit.SECONDS);
    public static final long PENDING_LAST_TIMESTAMP = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);
    public static final AreaRequirement theRift = new AreaRequirement("The Rift", (Function0) INSTANCE::isCruxMacroSafe);
    public static CruxMacroFeature.MacroState macroState = CruxMacroFeature.MacroState.SELECT;
    public static RiftCruxMobType cruxMob;
    public static CruxTalismanState cruxTalismanState;
    public static int counter;
    public static Integer count;
    public static CruxBehaviorContext component;
    public static LivingEntity livingEntity;
    public static TimeMark lastMarkedAt;
    public static int activeCounter;
    public static CruxBehaviorContext activeComponent;
    public static CruxBehaviorContext currentComponent;
    public static int currentCounter;
    public static boolean active;
    public static int primaryCounter;
    public static TimeMark activeLastMarkedAt;
    public static BlockPos targetPos;
    public static Pair pairValue;
    public static final Set ACTIVE_TRACKED_SET = new LinkedHashSet();
    public static CruxAccessoryTier cruxTalismanTier;
    public static boolean currentActive;
    public static int secondaryCounter;
    public static boolean primaryActive;
    public static int cachedCounter;
    public static final CooldownTimer cooldownTimer = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
    public static int nextCounter;
    public static int pendingCounter;
    public static TimeMark currentLastMarkedAt;
    public static RiftCruxMobType activeCruxMob;
    public static int targetCounter;
    public static final CooldownTimer activeCooldownTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
    public static final HashMap cacheMap = new HashMap();
    public static BlockPos activeTargetPos;
    public static final HashMap activeCacheMap = new HashMap();
    public static final Cache lookupCache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
    public static final Cache activeLookupCache = Caffeine.newBuilder()
        .expireAfterWrite(KotlinStdlib.durationInWholeSeconds(CACHED_LAST_TIMESTAMP), TimeUnit.SECONDS).build();
    public static final Cache currentLookupCache = Caffeine.newBuilder()
        .expireAfterWrite(KotlinStdlib.durationInWholeSeconds(SECONDARY_LAST_TIMESTAMP), TimeUnit.SECONDS).build();
    public static final Cache primaryLookupCache = Caffeine.newBuilder()
        .expireAfterWrite(KotlinStdlib.durationInWholeMillis(PENDING_LAST_TIMESTAMP), TimeUnit.MILLISECONDS).build();
    public static final Set CURRENT_TRACKED_SET = new LinkedHashSet();
    public static final CruxStrafeController cruxStrafeController = new CruxStrafeController();
    public static boolean secondaryActive;
    public static final MeleeCombatStrategy combatHelper = new MeleeCombatStrategy(
        new MeleeCombatStrategy.MeleeWeaponSettings(2.5)
    );
    public static final Runnable callback = CruxMacroCombatHelper::onFightHit;
    public static final Runnable activeCallback = CruxMacroCombatHelper::onFightTargetEnded;
    public static final Runnable currentCallback = () -> activeComponent = component;
    public static final Runnable primaryCallback = () -> currentComponent = component;
    public static final List PRIMARY_ITEMS = CollectionsKt.plus(
        INSTANCE.getBaseEventSubscribers(), CruxMacroFeature.LootDropHelper.INSTANCE
    );

    public CruxMacroFeature() {
        super("Crux Macro", RiftModule.INSTANCE, null, 0L, 12, null);
    }

    private static Unit toggleMacro(boolean enabled) {
        if (enabled) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final boolean canEntry(Entry entry) {
        return ((TimeMark) entry.getValue()).hasPassedNow();
    }

    public static final boolean dispatchHandlerCallback(Function1 callbackFn, Object obj) {
        return (Boolean) callbackFn.invoke(obj);
    }

    public static final Unit collectBlockPos(BlockPos pos, String reason) {
        long until = KotlinReflectBridge.TimeSource$Monotonic$ValueTimeMark_plus_LRDsOJo(
            KotlinStdlib.monotonicMarkNow(), CURRENT_LAST_TIMESTAMP
        );
        cacheMap.put(pos, KotlinStdlib.valueTimeMarkBox(until));
        return Unit.INSTANCE;
    }

    public static AimSettings resolveRotationOptions(
        CruxMacroFeature cruxMacroFeature, double multiplier, int mask, Object marker
    ) {
        return cruxMacroFeature.resolveRotationOptions((mask & 1) != 0 ? 1.0 : multiplier);
    }

    public int getTargetMode() {
        return ((Number) targetModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
    }

    public int[] getMobSelection() {
        return (int[]) mobSelectionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public boolean getAutoUpgrade() {
        return (Boolean) autoUpgradeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public Number getRotationSpeed() {
        return (Number) rotationSpeedDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public boolean getShowHud() {
        return (Boolean) showHudDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public final RiftCruxMobType getCruxMob() {
        return component != null && component.getCruxType() != null ? component.getCruxType() : cruxMob;
    }

    public final CruxTalismanState getCruxTalismanState() {
        return cruxTalismanState;
    }

    public final void setCruxMacro(int slot) {
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, slot, "crux-macro", null, 4, null);
    }

    public final void setCruxMacroNow(int countDelta) {
        kills.applyDistance((double) countDelta);
    }

    public final int getCruxMacro() {
        LocalPlayer player = this.isCruxMacroSafe() ? MinecraftAccessor.getPlayer() : null;
        return player != null ? player.experienceLevel : 0;
    }

    public final MacroStatsTracker.NamedEntry getKills() {
        return kills;
    }

    public final MacroStatsTracker.NamedEntry getCruxes() {
        return cruxes;
    }

    public final Integer getCount() {
        return count;
    }

    public final int getCounter() {
        return counter;
    }

    public final String getText() {
        return CruxMacroTasks.getText(this);
    }

    public final Set getTrackedSet() {
        return CruxMacroCombatHelper.resolveSelectedMobs(this);
    }

    public final AimSettings resolveRotationOptions(double multiplier) {
        return new AimSettings(this.getRotationSpeed().doubleValue() * multiplier);
    }

    @Override
    public List getEventSubscribers() {
        return PRIMARY_ITEMS;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleCruxMacroSetting;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public Role getRequiredRole() {
        return role;
    }

    @Override
    public List getFeatureSettings() {
        return ITEMS;
    }

    @Override
    public MacroTravelTask createReturnRoute() {
        if (cruxMob != null) {
            return new CruxAreaTravelHandler(cruxMob);
        }
        return new RiftReturnAction(RiftWarpDestination.THE_INTRUDER, "The Rift", (Function0) this::isCruxMacroSafe);
    }

    @Override
    public AreaRequirement getOverlayHud() {
        RiftCruxMobType mob = cruxMob;
        if (mob != null) {
            return new AreaRequirement(mob.getRiftZone().getLabel(), (Function0) mob::isReadyPrimary);
        }
        return theRift;
    }

    @Override
    public boolean isBusy() {
        if (this.getTrackedSet().isEmpty()) {
            NebulaChatLogger.processTextSecondary(
                this.getMacroName(),
                "Check at least one mob in Crux Mobs in the " + this.getMacroName() + " settings."
            );
            return false;
        }
        return true;
    }

    @Override
    public boolean shouldReturnBack() {
        return CruxMacroStateHelper.shouldReturnBack();
    }

    @Override
    public void onReturned() {
        if (primaryActive) {
            CruxMacroStateHelper.resetAfterRiftRefill(this);
        }
        this.handleMacroState(CruxMacroFeature.MacroState.SELECT);
    }

    @Override
    public boolean onEnable() {
        return CruxMacroStateHelper.handleEnable(this);
    }

    @Override
    public void onDisable() {
        this.resetTransientState();
    }

    @Override
    public void onFullPause() {
        this.clearRuntimeState();
    }

    @Override
    public boolean onFailsafeResume() {
        this.clearRuntimeState();
        cachedCounter = 0;
        return true;
    }

    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
    }

    @Override
    public void resetTransientState() {
        CruxMacroStateHelper.resetTransientState(this);
    }

    @Override
    public void clearRuntimeState() {
        CruxMacroStateHelper.clearRuntimeState(this);
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        CruxMacroCombatHelper.onPacketPost(this, post);
    }

    @Subscribe
    public final void onPre(HandleKeybindsEvent.Pre pre) {
        CruxMacroCombatHelper.onPreKeybinds();
    }

    @Subscribe(priority = 169)
    public final void onWarpOutFailsafeEvent(WarpOutFailsafeEvent warpOutFailsafeEvent) {
        if (cachedCounter > 0) {
            warpOutFailsafeEvent.cancel();
        }
    }

    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) {
        CruxMacroCombatHelper.onBlockChanged(changed);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        CruxMacroTasks.onStart(this, start);
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        CruxMacroStateHelper.handleChatReceive(this, receive);
    }

    public boolean isCruxMacroSafe() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT;
    }

    public boolean shouldCruxMacroNow() {
        return cachedCounter > 0 && this.isCruxMacroSafe();
    }

    public void handleMacroState(CruxMacroFeature.MacroState nextState) {
        if (macroState != nextState) {
            NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + nextState);
        }
        macroState = nextState;
    }

    public void updateCruxMacro() {
        CruxMacroStateHelper.requestLowTimeRefill(this);
    }

    public void updateCruxMacroCached() {
        CruxMacroStateHelper.tickWizardWarpRetry(this);
    }

    public void updateCruxMacroMain() {
        CruxMacroStateHelper.tickAreaPresence();
    }

    public void updateCruxMacroDetail() {
        CruxMacroStateHelper.updateCruxDropCount();
    }

    public void updateCruxMacroLocal() {
        CruxTalismanState parsed = CruxTalismanParser.INSTANCE.getCruxTalismanState();
        if (parsed != null) {
            cruxTalismanState = parsed;
        }
    }

    public void updateCruxMacroInternal() {
        CruxMacroStateHelper.selectNextGoal(this);
    }

    public void updateCruxMacroActive() {
        CruxMacroTasks.updateCruxMacroActive(this);
    }

    public void updateCruxMacroNext() {
        CruxMacroTasks.updateCruxMacroNext(this);
    }

    public void updateCruxMacroCore() {
        CruxMacroStateHelper.tickLootWait(this);
    }

    public void updateCruxMacroNow() {
        CruxMacroTasks.updateCruxMacroNow(this);
    }

    public boolean isCruxMacro() {
        return CruxMacroCombatHelper.tickVampireRetaliation(this);
    }

    public boolean isCruxMacroNow() {
        return CruxMacroTasks.isCruxMacroNow(this);
    }

    public boolean hasRiftCruxMobType(RiftCruxMobType mobType) {
        return CruxMacroStateHelper.needsAreaReturn(mobType);
    }

    public void handleRiftCruxMobTypeSafe(RiftCruxMobType mobType) {
        CruxMacroStateHelper.travelToMobZone(this, mobType);
    }

    public void handleRiftCruxMobType(RiftCruxMobType mobType) {
        CruxMacroCombatHelper.roamAroundMobAnchor(this, mobType);
    }

    public void handleRiftCruxMobType(RiftCruxMobType mobType, LivingEntity entity) {
        CruxMacroTasks.handleRiftCruxMobType(this, mobType, entity);
    }

    public void handleRiftCruxMobTypeNow(RiftCruxMobType mobType) {
        CruxMacroTasks.handleRiftCruxMobTypeNow(this, mobType);
    }

    public List collectItems() {
        return CruxMacroCombatHelper.collectNearbyEndermen();
    }

    public List collectItemsNow() {
        return CruxMacroTasks.collectItemsNow(this);
    }

    public List collectItemsSafe() {
        return CruxMacroCombatHelper.collectAvoidanceRegions(this);
    }

    public boolean canComponent(CruxBehaviorContext ctx) {
        return CruxMacroTasks.canComponent(this, ctx);
    }

    public boolean canComponentAlt(CruxMobCandidate candidate) {
        return CruxMacroTasks.canComponentAlt(this, candidate);
    }

    public boolean isComponent(CruxMobCandidate candidate) {
        return CruxMacroCombatHelper.isCandidateReachable(candidate);
    }

    public double resolveComponent(CruxMobCandidate candidate) {
        return CruxMobScanner.INSTANCE.scoreCandidate(candidate)
            + CruxMobBehavior.REGISTRY.forCruxType(candidate.getCruxType()).scoreTarget(candidate);
    }

    public void handleComponent(CruxMobCandidate candidate) {
        CruxMacroCombatHelper.startFight(this, candidate);
    }

    public void handleComponentAlt(CruxBehaviorContext ctx) {
        CruxMacroCombatHelper.finishFight(this, ctx);
    }

    public void handleLeavingThe(CruxBehaviorContext ctx) {
        CruxMacroCombatHelper.leaveTarget(this, ctx);
    }

    public void handleSkipping(CruxBehaviorContext ctx, String reason) {
        CruxMacroCombatHelper.skipTarget(this, ctx, reason);
    }

    public void handleTextNow(String message) {
        NebulaChatLogger.processText(this.getMacroName(), message);
        this.clearRuntimeState();
        CruxMacroStateHelper.sendWizardWarp();
    }

    public void handleTextSafe(String reason) {
        NebulaChatLogger.processTextSecondary(this.getMacroName(), reason);
        DesktopNotificationService.INSTANCE.processText(this.getMacroName(), reason);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
    }

    public enum MacroState {
        SELECT,
        HUNT,
        FIGHT,
        LOOT,
        CRAFT;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class LootDropHelper {
        public static final CruxMacroFeature.LootDropHelper INSTANCE = new CruxMacroFeature.LootDropHelper();

        @Subscribe
        public final void onReceive(ChatEvent.Receive receive) {
            CruxMacroStateHelper.handleLootGuardChat(receive);
        }
    }

    public static final class CruxHudSingletons {
        public static final CruxMacroFeature.CruxHudSingletons INSTANCE = new CruxMacroFeature.CruxHudSingletons();
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
            -1833063103,
            false,
            (Function2) (composer, number) -> CruxMacroFeature.CruxHudSingletons.renderCruxHud(
                (Composer) composer, ((Number) number).intValue()
            )
        );

        public static final Unit renderCruxHud(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                CruxMacroHudOverlay.renderCruxMacro(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public final Function2 getComposableContent() {
            return composableContent;
        }
    }
}
