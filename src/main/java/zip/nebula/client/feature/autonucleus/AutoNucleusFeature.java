package zip.nebula.client.feature.autonucleus;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.autonucleus.crystal.CrystalAcquisitionState;
import zip.nebula.client.feature.autonucleus.crystal.CrystalHollowsRegion;
import zip.nebula.client.feature.autonucleus.crystal.CrystalPlacementTracker;
import zip.nebula.client.feature.autonucleus.crystal.CrystalRunCoordinator;
import zip.nebula.client.feature.autonucleus.crystal.CrystalZoneState;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStage;
import zip.nebula.client.feature.autonucleus.setup.AutoNucleusHudRenderer;
import zip.nebula.client.feature.autonucleus.setup.LobbySetupFeature;
import zip.nebula.client.feature.autonucleus.setup.NucleusInteractionHelper;
import zip.nebula.client.feature.autonucleus.setup.NucleusLeg;
import zip.nebula.client.feature.autonucleus.setup.NucleusPathWalkStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusRouteValidator;
import zip.nebula.client.feature.autonucleus.setup.NucleusRunSettings;
import zip.nebula.client.feature.autonucleus.setup.NucleusSlotQueue;
import zip.nebula.client.feature.autonucleus.setup.NucleusTaskQueue;
import zip.nebula.client.feature.autonucleus.setup.NucleusTaskStep;
import zip.nebula.client.feature.autonucleus.temple.JungleTempleController;
import zip.nebula.client.feature.autonucleus.temple.TempleSkipController;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.AutoNucleusModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.ArrowQuiverRefillTask;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class AutoNucleusFeature extends SkyblockMacroBase implements FeatureBase {

    public static final AutoNucleusFeature INSTANCE = new AutoNucleusFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(AutoNucleusFeature.class, "bowSlot", "getBowSlot()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(AutoNucleusFeature.class, "balLoadout", "getBalLoadout()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(AutoNucleusFeature.class, "mainLoadout", "getMainLoadout()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(AutoNucleusFeature.class, "placingLoadout", "getPlacingLoadout()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(AutoNucleusFeature.class, "witherCloak", "getWitherCloak()Z", 0),
        new PropertyReference1Impl(AutoNucleusFeature.class, "autoRefillArrows", "getAutoRefillArrows()Z", 0),
        new PropertyReference1Impl(AutoNucleusFeature.class, "arrowType", "getArrowType()I", 0),
        new PropertyReference1Impl(AutoNucleusFeature.class, "arrowMaterialsFromSacks", "getArrowMaterialsFromSacks()Z", 0),
        new PropertyReference1Impl(AutoNucleusFeature.class, "templeSkip", "getTempleSkip()Z", 0),
        new PropertyReference1Impl(AutoNucleusFeature.class, "buySupplies", "getBuySupplies()Z", 0),
        new PropertyReference1Impl(AutoNucleusFeature.class, "maxSupplyPrice", "getMaxSupplyPrice()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(AutoNucleusFeature.class, "supplyAmount", "getSupplyAmount()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(AutoNucleusFeature.class, "suppliesFromStorage", "getSuppliesFromStorage()Z", 0),
        new PropertyReference1Impl(AutoNucleusFeature.class, "huntForTools", "getHuntForTools()Z", 0),
        new PropertyReference1Impl(AutoNucleusFeature.class, "showHud", "getShowHud()Z", 0)
    };

    public static final SettingCategory autoNucleusCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(), "Auto Nucleus", null, 2, null
    );

    public static final MacroTravelSettings travelMode = new MacroTravelSettings(INSTANCE);
    public static final Role requiredRole = Role.Alpha;
    public static final NamedSettingOption entry = new WarpRoute(
        "Nucleus", "nucleus", SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS, CollectionsKt.emptyList()
    );
    public static final AreaRequirement secondaryEntry = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS);
    public static final boolean enabled = false;

    public static final KeybindSetting toggleAutoNucleusSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Auto Nucleus", null,
        (Function1) boolVal -> AutoNucleusFeature.resolveEnabled(((Boolean) boolVal).booleanValue()), null, null, 52, null
    );
    public static final SliderSetting bowSlotSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 1.0, "Bow Slot",
        "The hotbar slot your shortbow for Bal (Terminator, Juju...) is in, or is moved into from the rest of your inventory before the fight.",
        1.0, 9.0, 0, null, null, null, 448, null
    );
    public static final SliderSetting balLoadoutSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 0, "Bal Loadout",
        "Loadout slot swapped in when Bal has to be killed for the Topaz crystal. 0 disables swapping.",
        0, 27, 0, null, null, null, 480, null
    );
    public static final SliderSetting mainLoadoutSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 0, "Main Loadout",
        "Loadout slot swapped back in after Bal and after claiming the rewards. 0 disables swapping.",
        0, 27, 0, null, null, null, 480, null
    );
    public static final SliderSetting placingLoadoutSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 0, "Placing Loadout",
        "Loadout slot swapped in before placing the crystals and claiming the rewards. 0 disables swapping.",
        0, 27, 0, null, null, null, 480, null
    );
    public static final ToggleSetting witherCloakSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Use Wither Cloak",
        "Turns on the Wither Cloak Sword's Creeper Veil when shooting at Bal starts and off again when it stops. Needs the sword in your inventory.",
        null, null, 24, null
    );
    public static final ToggleSetting autoRefillArrowsSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Auto Refill Arrows", "Automatically refill arrows via Jax when arrow count drops below 64.",
        null, null, 24, null
    );
    public static final DropdownSetting arrowTypeSetting = FeatureBase.selectorSettingWithDefaults(
        INSTANCE, 0, "Arrow Type", "Arrow type to refill via Jax.", ArrowQuiverRefillTask.INSTANCE.getLabelArray(),
        (Function0) AutoNucleusFeature::shouldNucleusReadySecondary, null, 32, null
    );
    public static final ToggleSetting arrowMaterialsFromSacksSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Use Items From Sacks",
        "Skip buying materials on the Bazaar and fill the quiver at Jax straight from your sacks.",
        (Function0) AutoNucleusFeature::shouldNucleusReadyFallback, null, 16, null
    );
    public static final ToggleSetting templeSkipSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Temple Skip",
        "Gets into the Jungle Temple's crystal room through its wall instead of running the parkour, after giving the guardian the key. The first time in a lobby it digs the way to the wall and builds the skip's spot there, which takes cobblestone in your inventory (a stack does). After that it etherwarps there, with Etherwarp among the travel modes. The lobby setup shows the two blocks it etherwarps onto, and its panel moves either one onto the block you stand on. Needs a fishing rod and a pickaxe or drill in your inventory, and Autopet rules that swap your Armadillo in and out on each rod cast.",
        null, null, 24, null
    );
    public static final ToggleSetting buySuppliesSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Buy Supplies",
        "Buys the Green Goblin Egg, Jungle Key or Precursor Apparatus a run is missing on the Bazaar. Needs a Booster Cookie.",
        null, null, 24, null
    );
    public static final SliderSetting maxSupplyPriceSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 5.0, "Max Supply Price", "The most one supply may cost, in millions of coins.",
        0.1, 100.0, 1, null, (Function0) AutoNucleusFeature::shouldNucleusReadyExtra, null, 320, null
    );
    public static final SliderSetting supplyAmountSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 1, "Supply Amount",
        "How many of a supply are bought at once when a run has none left: enough for that many runs, with no trip to the Bazaar in between.",
        1, 64, 0, null, (Function0) AutoNucleusFeature::shouldNucleusReady, null, 352, null
    );
    public static final ToggleSetting suppliesFromStorageSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Supplies From Storage",
        "Takes the Goblin Egg, Jungle Key, Precursor Apparatus, keepers' tools and Metal Detector a run is missing out of your Ender Chest and backpacks, before any of it is bought or hunted for. It knows what's in there from the Storage overlay (Inventory QoL), so open your storage once with the overlay on.",
        null, null, 24, null
    );
    public static final ToggleSetting huntForToolsSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Hunt Missing Tools",
        "Runs the Metal Detector Macro at the Mines of Divan until you have the keepers' tools, then goes on with the run. Needs a Metal Detector in your inventory.",
        null, null, 24, null
    );
    public static final ToggleSetting showHudSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(), true, "Show Stats HUD", null, null, null, 28, null
    );

    public static final List ITEMS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE, "Auto Nucleus Stats", null, (Function0) AutoNucleusFeature::shouldNucleusReadyAlt,
            null, AutoNucleusFeature.HudContentHolder.INSTANCE.getComposableContent(), 10, null
        )
    );

    public static final Vec3 position = Vec3.atBottomCenterOf(CrystalHollowsRegion.Companion.getBlockPos().above());
    public static final MacroStatsTracker.NamedEntry altEntry = INSTANCE.getSessionStats().getText("Runs");
    public static long timestamp;
    public static long secondaryTimestamp;
    public static long altTimestamp;
    public static long fallbackTimestamp;
    public static final NucleusTaskQueue idle = new NucleusTaskQueue(INSTANCE.getMacroName());
    public static AutoNucleusFeature.Stage fallbackEntry = AutoNucleusFeature.Stage.START;
    public static boolean active;
    public static boolean secondaryActive;
    public static boolean altActive;
    public static int count;
    public static int secondaryCount;

    public AutoNucleusFeature() {
        super("Auto Nucleus", AutoNucleusModule.INSTANCE, null, 0L, 12, null);
    }

    int getBowSlotValue() { return ((Number) bowSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue(); }
    int getBalLoadoutValue() { return ((Number) balLoadoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue(); }
    int getMainLoadoutValue() { return ((Number) mainLoadoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue(); }
    int getPlacingLoadoutValue() { return ((Number) placingLoadoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue(); }
    boolean isWitherCloakEnabled() { return (Boolean) witherCloakSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]); }
    boolean isAutoRefillArrowsEnabled() { return (Boolean) autoRefillArrowsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]); }
    int getArrowTypeValue() { return ((Number) arrowTypeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6])).intValue(); }
    boolean isArrowMaterialsFromSacksEnabled() { return (Boolean) arrowMaterialsFromSacksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]); }
    public final boolean getTempleSkip() { return (Boolean) templeSkipSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]); }
    boolean isBuySuppliesEnabled() { return (Boolean) buySuppliesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]); }
    double getMaxSupplyPriceValue() { return ((Number) maxSupplyPriceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10])).doubleValue(); }
    int getSupplyAmountValue() { return ((Number) supplyAmountSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11])).intValue(); }
    boolean isSuppliesFromStorageEnabled() { return (Boolean) suppliesFromStorageSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]); }
    boolean isHuntForToolsEnabled() { return (Boolean) huntForToolsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]); }
    private boolean getShowHud() { return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]); }

    public final long getFallbackTimestamp() {
        return fallbackTimestamp;
    }

    public final long getSecondaryTimestamp() {
        return secondaryTimestamp;
    }

    public final long getTimestamp() {
        return timestamp;
    }

    public final long getAltTimestamp() {
        return altTimestamp;
    }

    public final MacroStatsTracker.NamedEntry getAltEntry() {
        return altEntry;
    }

    public final String getStarting() {
        String text = idle.getText();
        return text != null ? text : "Starting";
    }

    public final String getIdle() {
        String runTimeText = fallbackTimestamp == 0L ? "-" : ((System.currentTimeMillis() - fallbackTimestamp) / 1000L) + "s";
        return idle.getIdle() + ", state " + fallbackEntry + ", run time " + runTimeText + ", runs " + (int) altEntry.getDistance();
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return secondaryEntry;
    }

    @Override
    public boolean shouldReturnBack() {
        return enabled;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleAutoNucleusSetting;
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return entry;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return autoNucleusCategory;
    }

    @Override
    public Role getRequiredRole() {
        return requiredRole;
    }

    @Override
    public List getFeatureSettings() {
        return ITEMS;
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return travelMode;
    }

    @Override
    public void onSchedulerBreakStart() {
    }

    @Override
    public boolean onEnable() {
        NucleusRouteValidator uiState = LobbySetupFeature.INSTANCE.getUiState();
        if (uiState == null || !uiState.isReadyPrimary()) {
            LobbySetupFeature.INSTANCE.updateLobbySetupAlt();
            NebulaChatLogger.processText(this.getMacroName(), "Set up this lobby first, then press Start in the setup panel.");
            return false;
        }
        String validationError = AutoNucleusStepPlanner.validateRunReadiness(this, uiState);
        if (validationError != null) {
            NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), validationError);
            return false;
        }
        fallbackEntry = AutoNucleusFeature.Stage.START;
        altActive = false;
        count = 0;
        secondaryCount = 0;
        TempleSkipController.INSTANCE.setActive(false);
        return true;
    }

    @Override
    public void onDisable() {
        NebulaChatLogger.logText(this.getMacroName(), "Disabled at " + idle.getIdle());
        idle.processTargetPrimary();
        fallbackTimestamp = 0L;
    }

    @Override
    public void onFullPause() {
        NebulaChatLogger.logText(this.getMacroName(), "Pausing at " + idle.getIdle() + ", the run starts over after");
        idle.processTargetPrimary();
        fallbackEntry = AutoNucleusFeature.Stage.START;
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String message = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (Objects.equals(message, "You are entering the jungle temple, your speed is reduced and your jump boost will not work!")) {
            active = true;
        }
        idle.applyText(message);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        NucleusRouteValidator uiState = LobbySetupFeature.INSTANCE.getUiState();
        if (!isSameLobby(uiState)) {
            this.abortRunWithReason("Lobby changed, set up the new lobby.");
            return;
        }
        switch (fallbackEntry) {
            case START -> AutoNucleusStepPlanner.startRun(this, uiState);
            case RUN -> idle.processTargetSecondary();
            case STOPPING -> {
            }
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    private static boolean isSameLobby(NucleusRouteValidator uiState) {
        if (uiState == null) {
            return false;
        }
        String currentServer = SkyBlockProfileTracker.INSTANCE.getTEXT();
        return StringsKt.isBlank(currentServer)
            || StringsKt.isBlank(uiState.getLabel())
            || Objects.equals(uiState.getLabel(), currentServer);
    }

    private void updateAltEntry() {
        altEntry.applyDistance(1.0);
        secondaryTimestamp = System.currentTimeMillis() - fallbackTimestamp;
        timestamp += secondaryTimestamp;
        if (altTimestamp == 0L || secondaryTimestamp < altTimestamp) {
            altTimestamp = secondaryTimestamp;
        }
        fallbackTimestamp = 0L;
        NebulaChatLogger.processTextAlternate(
            this.getMacroName(),
            "Run done, " + CrystalRunCoordinator.INSTANCE.getCount() + " loot stacks picked up."
        );
        fallbackEntry = AutoNucleusFeature.Stage.START;
        count = 0;
        secondaryCount = 0;
    }

    private void updateText(String reason) {
        int foundCrystals = countFoundCrystals();
        if (foundCrystals > secondaryCount) {
            count = 0;
        }
        secondaryCount = foundCrystals;
        if (!NucleusInteractionHelper.isInteractionActive() && count < 2) {
            count++;
            NucleusSlotQueue.INSTANCE.setAutoNucleus("Restarting: " + reason);
            NebulaChatLogger.processTextPrimary(
                this.getMacroName(),
                reason + " Restarting from the Nucleus, try " + count + " of 2."
            );
            altActive = true;
            fallbackEntry = AutoNucleusFeature.Stage.START;
            return;
        }
        this.abortRunWithReason(reason);
    }

    private static int countFoundCrystals() {
        Iterable crystalNames = CrystalPlacementTracker.INSTANCE.getItems();
        if (crystalNames instanceof Collection && ((Collection) crystalNames).isEmpty()) {
            return 0;
        }
        int found = 0;
        for (Object item : crystalNames) {
            if (CrystalPlacementTracker.INSTANCE.computeSecondaryEntries((String) item) != CrystalAcquisitionState.NOT_FOUND && ++found < 0) {
                CollectionsKt.throwCountOverflow();
            }
        }
        return found;
    }

    void abortRunWithReason(String reason) {
        if (fallbackEntry == AutoNucleusFeature.Stage.STOPPING) {
            return;
        }
        fallbackEntry = AutoNucleusFeature.Stage.STOPPING;
        NucleusSlotQueue.INSTANCE.setAutoNucleus("Stopping: " + reason + ", at " + idle.getIdle());
        idle.processTargetPrimary();
        NebulaChatLogger.processTextSecondary(this.getMacroName(), reason);
        NebulaRuntime.processCompletionCallbackSecondary((Runnable) AutoNucleusFeature::updateAutoNucleus);
    }

    public static final boolean shouldNucleusReady() {
        return !INSTANCE.isBuySuppliesEnabled();
    }

    public static final boolean shouldNucleusReadyExtra() {
        return !INSTANCE.isBuySuppliesEnabled();
    }

    public static final boolean shouldNucleusReadySecondary() {
        return !INSTANCE.isAutoRefillArrowsEnabled();
    }

    public static final boolean shouldNucleusReadyFallback() {
        return !INSTANCE.isAutoRefillArrowsEnabled()
            || ArrowQuiverRefillTask.INSTANCE.resolveFlintOptionForCount(INSTANCE.getArrowTypeValue()).getIngredient() == null;
    }

    public static final boolean shouldNucleusReadyAlt() {
        return INSTANCE.getShowHud();
    }

    public static final Unit resolveEnabled(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final void updateAutoNucleus() {
        if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), INSTANCE)) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.AUTOMATION);
        }
    }

    public static final void updateAutoNucleus(AutoNucleusFeature feature) {
        feature.updateAltEntry();
    }

    public static final void updateAutoNucleus(AutoNucleusFeature feature, String reason) {
        feature.updateText(reason);
    }

    public static final void setSecondaryActive(boolean flag) {
        secondaryActive = flag;
    }

    public static final Vec3 getPosition() {
        return position;
    }

    public static final Vec3 resolvePosition() {
        return null;
    }

    public static final Vec3 resolvePosition(Function0 action, Function0 action2) {
        BlockPos overridePos = action != null ? (BlockPos) action.invoke() : null;
        return overridePos == null ? (Vec3) action2.invoke() : null;
    }

    public static final Vec3 resolvePosition(CrystalZoneState crystalZoneState) {
        BlockPos pos = JungleTempleController.INSTANCE.resolveBlockPosSecondary(crystalZoneState);
        return pos != null ? Vec3.atBottomCenterOf(pos) : null;
    }

    public static final BlockPos resolveBlockPos() {
        return CrystalHollowsRegion.Companion.getBlockPos();
    }

    public static final BlockPos resolveBlockPosSecondary() {
        return CrystalHollowsRegion.Companion.getBlockPos();
    }

    public static final BlockPos resolveBlockPos(CrystalZoneState crystalZoneState) {
        return AutoNucleusStepPlanner.resolveTempleApproachPos(crystalZoneState);
    }

    public static final BlockPos resolveBlockPosSecondary(CrystalZoneState crystalZoneState) {
        return JungleTempleController.INSTANCE.resolveBlockPosSecondary(crystalZoneState);
    }

    public static final BlockPos resolveBlockPosAlt(CrystalZoneState crystalZoneState) {
        return JungleTempleController.INSTANCE.resolveBlockPosSecondary(crystalZoneState);
    }

    public static final BlockPos resolveBlockPos(Function0 action, Function0 action2) {
        BlockPos pos = (BlockPos) action.invoke();
        return pos != null ? pos : (BlockPos) action2.invoke();
    }

    public static final double resolveAmount() {
        return 4.0;
    }

    public static final double resolveAmountSecondary() {
        return 4.0;
    }

    public static final double resolveAmount(CrystalZoneState crystalZoneState) {
        return AutoNucleusStepPlanner.resolveZoneStopDistance(crystalZoneState);
    }

    public static final double resolveAmount(Function0 action, Function0 action2) {
        return action.invoke() != null ? 20.0 : ((Number) action2.invoke()).doubleValue();
    }

    public static final boolean shouldActive(Function0 action) {
        return action != null && active;
    }

    public static final boolean isDisabled() {
        return false;
    }

    public static final boolean canHandleAutoNucleus(CrystalZoneState crystalZoneState) {
        return crystalZoneState.getZone() == NucleusCrystalStage.MINES_OF_DIVAN
            && StringsKt.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), crystalZoneState.getZone().getLabel(), true);
    }

    public static final boolean matchesItems(List list, CrystalZoneState immediateMinesZone, CrystalZoneState candidate) {
        return list.contains(candidate) && candidate != immediateMinesZone;
    }

    public static final CharSequence resolveTextAlt(CrystalZoneState crystalZoneState) {
        return crystalZoneState.getZone().getLabel();
    }

    public static final CharSequence resolveTextExtra(NucleusTaskStep nucleusTaskStep) {
        return nucleusTaskStep.getStepName();
    }

    public static List applyWithDefaults(
        AutoNucleusFeature feature, NucleusLeg leg, String destinationLabel, Function0 destinationPos,
        Function0 stopRadius, boolean previousSkipped, Function0 approachPos, Function0 alreadyAtDestination,
        CrystalZoneState previousZone, int mask, Object marker
    ) {
        Function0 resolvedApproach = (mask & 32) != 0 ? null : approachPos;
        Function0 resolvedAlreadyThere = (mask & 64) != 0 ? (Function0) AutoNucleusFeature::isDisabled : alreadyAtDestination;
        CrystalZoneState resolvedPreviousZone = (mask & 128) != 0 ? null : previousZone;
        return AutoNucleusStepPlanner.buildLegSteps(
            feature, leg, destinationLabel, destinationPos, stopRadius,
            previousSkipped, resolvedApproach, resolvedAlreadyThere, resolvedPreviousZone
        );
    }

    public static final List resolveItems(
        NucleusLeg leg, CrystalZoneState zoneState, Function0 stopRadius,
        NucleusRouteValidator validator, NucleusRunSettings runSettings
    ) {
        List travelSteps = applyWithDefaults(
            INSTANCE, leg, zoneState.getZone().getLabel(),
            (Function0) () -> AutoNucleusFeature.resolveBlockPosSecondary(zoneState),
            stopRadius, true, null, null, null, 224, null
        );
        List zoneSteps = JungleTempleController.invokeWithDefaults(
            JungleTempleController.INSTANCE, validator, zoneState, runSettings, false, 8, null
        );
        return CollectionsKt.plus(travelSteps, zoneSteps);
    }

    public static final List resolveItemsAlt(
        Function0 approachPos, String label, Function0 enteredTempleCheck, Function0 fallbackPos, Function0 fallbackRadius
    ) {
        if (approachPos.invoke() == null) {
            return CollectionsKt.emptyList();
        }
        return CollectionsKt.listOf(new NucleusPathWalkStep(
            label,
            (Function0) () -> AutoNucleusFeature.resolveBlockPos(approachPos, fallbackPos),
            (Function0) () -> AutoNucleusFeature.resolveAmount(approachPos, fallbackRadius),
            INSTANCE.getTravelConfig(), enteredTempleCheck, null, null, 96, null
        ));
    }

    public static final List resolveSecondaryActive(ObjectRef retryBuilderRef) {
        CrystalAcquisitionState topazState = CrystalPlacementTracker.INSTANCE.computeSecondaryEntries(
            NucleusCrystalStage.KHAZAD_DUM.getLabelPrimary()
        );
        if (!secondaryActive || topazState != CrystalAcquisitionState.NOT_FOUND) {
            return CollectionsKt.emptyList();
        }
        Function0 builder = (Function0) retryBuilderRef.element;
        List steps = builder != null ? (List) builder.invoke() : null;
        return steps != null ? steps : CollectionsKt.emptyList();
    }

    public static final List resolveItems(
        NucleusRouteValidator validator, CrystalZoneState zoneState, NucleusRunSettings runSettings
    ) {
        return JungleTempleController.INSTANCE.resolveTimeoutDuration(validator, zoneState, runSettings, true);
    }

    public static final List resolveNucleus(NucleusRouteValidator validator, boolean lastZoneSkipped) {
        return applyWithDefaults(
            INSTANCE, validator.getUiState(), "the Nucleus",
            (Function0) AutoNucleusFeature::resolveBlockPos, (Function0) AutoNucleusFeature::resolveAmount,
            lastZoneSkipped || secondaryActive, null, null, null, 224, null
        );
    }

    public static final List resolveItemsAlt(NucleusRunSettings runSettings) {
        return CrystalRunCoordinator.INSTANCE.resolveItems(runSettings);
    }

    public enum Stage {
        START,
        RUN,
        STOPPING;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class HudContentHolder {
        public static final AutoNucleusFeature.HudContentHolder INSTANCE = new AutoNucleusFeature.HudContentHolder();
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
            -1188183473,
            false,
            (Function2) (composer, number) -> AutoNucleusFeature.HudContentHolder.renderContent(
                (Composer) composer, ((Number) number).intValue()
            )
        );

        public final Function2 getComposableContent() {
            return composableContent;
        }

        public static final Unit renderContent(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                AutoNucleusHudRenderer.renderContent(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
