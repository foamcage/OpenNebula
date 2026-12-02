package zip.nebula.client.feature.economy;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.assets.IconSource;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.economy.auction.AuctionBuyerTask;
import zip.nebula.client.feature.economy.auction.AuctionListingSummary;
import zip.nebula.client.feature.economy.auction.AuctionSettings;
import zip.nebula.client.feature.economy.auction.AuctionValidatorTask;
import zip.nebula.client.feature.economy.tracker.MuseumDonationEntry;
import zip.nebula.client.feature.economy.tracker.MuseumProgressSnapshot;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.module.general.MuseumModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class MuseumMacroFeature extends SkyblockMacroBase implements FeatureBase {
    private static final int MAX_LOBBY_SWAP_RETRIES = 3;
    private static final double ELEANOR_REACH_DISTANCE = 3.0;
    private static final Vec3 ELEANOR_LOOK_POS = new Vec3(34.0, 73.0, 11.0);

    public static final MuseumMacroFeature INSTANCE = new MuseumMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(MuseumMacroFeature.class, "donateMax", "getDonateMax()Z", 0),
        new PropertyReference1Impl(MuseumMacroFeature.class, "maxPrice", "getMaxPrice()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(MuseumMacroFeature.class, "overpayAmount", "getOverpayAmount()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(MuseumMacroFeature.class, "maxSpend", "getMaxSpend()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(MuseumMacroFeature.class, "showHud", "getShowHud()Z", 0),
        new PropertyReference1Impl(MuseumMacroFeature.class, "selectedCategories", "getSelectedCategories()[I", 0)
    };

    public static final SettingCategory museumMacroCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(), "Museum Macro", null, 2, null
    );
    public static final MacroTravelSettings macroTravel = new MacroTravelSettings(INSTANCE);
    public static final NamedSettingOption defaultValue = new IslandRoute("Default", SkyBlockProfileTracker.Stage.HUB, CollectionsKt.emptyList());
    public static final AreaRequirement context = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.HUB);

    public static final KeybindSetting toggleMuseumMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Museum Macro", null,
        (Function1) boolVal -> MuseumMacroFeature.onEnabled((Boolean) boolVal), null, null, 52, null
    );
    public static final ToggleSetting donateMaxSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Donate Highest Tier", "Only donate the highest tier item.", null, null, 24, null
    );
    public static final SliderSetting maxPriceSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 10_000_000, "Max Price", "The maximum price to buy items.", 1_000_000, 1_000_000_000, -6, null, null, null, 448, null
    );
    public static final SliderSetting overpayAmountSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 1_000_000, "Overpay Amount", "The amount that can be overpaid compared to lbin.", 0, 100_000_000, -6, null, null, null, 448, null
    );
    public static final SliderSetting maxSpendSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 100_000_000, "Max Total Spend", "Stops once this much has been spent on items this session.", 1_000_000, 2_000_000_000, -6, null, null, null, 448, null
    );
    public static final ToggleSetting showHudSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(), true, "Show Stats HUD", null, null, null, 28, null
    );
    public static final List museumStats = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE, "Museum Stats", null, (Function0) MuseumMacroFeature::isReady, null, MuseumMacroHudView.COMPOSABLE_CONTENT, 10, null
        )
    );

    public static final Regex MUSEUM_PATTERN = new Regex("^(?:\\((\\d+)/(\\d+)\\) )?Museum \u279c ");
    public static final Regex MATCH_PATTERN = new Regex("^You purchased .+? for ([0-9,]+) coins!?$");
    public static final Regex MATCH_PATTERN_PRIMARY = new Regex("^You donated .+ Museum! \\+([0-9,]+) SkyBlock XP");
    public static final Regex SKYBLOCK_PATTERN = new Regex("^- (.+) \\+[0-9,]+ SkyBlock XP$");

    public static final MacroStatsTracker.NamedEntry coinsSpent = INSTANCE.getSessionStats().getText("Coins Spent");
    public static final MacroStatsTracker.NamedEntry xPGained = INSTANCE.getSessionStats().getText("XP Gained");
    public static final MacroStatsTracker.NamedEntry itemsDonated = INSTANCE.getSessionStats().getText("Items Donated");

    public static final Vec3 VEC = new Vec3(32.0, 72.0, 11.0);
    public static final Vec3 VEC_PRIMARY = new Vec3(34.5, 74.0, 11.5);
    public static CooldownTimer contextPrimary = new CooldownTimer(DurationKt.toDuration(723, DurationUnit.MILLISECONDS));
    public static OpeningMuseumOption currentOpeningMuseumOption = OpeningMuseumOption.OPENING_MUSEUM;
    public static final String[] labelArray;
    public static final OrderableMultiSelectSetting selectedCategoriesDelegate;
    public static int tickCounter = -1;
    public static final Set itemSet = new LinkedHashSet();
    public static final List items = new ArrayList();
    public static MuseumDonationEntry museumDonationEntry;
    public static int tickCounterPrimary = -1;
    public static String label;
    public static final Set itemSetPrimary = new LinkedHashSet();
    public static boolean enabled;
    public static int tickCounterSecondary;

    static {
        labelArray = new String[]{"Combat", "Farming", "Mining", "Fishing", "Foraging", "Dungeoneering", "Hunting"};
        selectedCategoriesDelegate = FeatureBase.multiSelectorSettingWithDefaults(
            INSTANCE,
            new int[]{0, 1, 2, 3, 4, 5, 6},
            "Categories",
            "Select which museum categories to sweep",
            labelArray,
            CollectionsKt.listOf(new IconSource("skills")),
            null,
            null,
            96,
            null
        );
    }

    public MuseumMacroFeature() {
        super("Museum Macro", MuseumModule.INSTANCE, null, 0L, 12, null);
    }

    public final void updateState() {
        String title = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        if (title == null) {
            NebulaChatLogger.processTextPrimary("Not in a container?");
            return;
        }
        if (StringsKt.equals(title, "Your Museum", true)) {
            this.updateStateExtra();
        } else if (MUSEUM_PATTERN.containsMatchIn(title)) {
            this.updateStateFallback();
        }
    }

    private void updateStatePrimary() {
        if (WorldUtils.distanceFromCorner(MinecraftAccessor.getPlayer().blockPosition(), VEC) > ELEANOR_REACH_DISTANCE) {
            if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                NebulaChatLogger.logText(this.getMacroName(), "Moving to Eleanor NPC");
                PathfindingEngine.handlePathfindingEngineExtra(
                    PathfindingEngine.INSTANCE, SpatialTargetFactory.fromVec3(VEC), this.getTravelConfig(),
                    new PathfindingEngine.Settings(ELEANOR_LOOK_POS), null, 8, null
                );
            }
            return;
        }

        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        if (!RotationController.INSTANCE.isRunning()) {
            RemotePlayer eleanorNpc = MuseumMacroHudView.findNearestEleanorNpc(VEC_PRIMARY);
            RotationTarget aimTarget = eleanorNpc != null ? new EntityAim(eleanorNpc, 0.85) : new PositionAim(VEC_PRIMARY);
            AimSettings aimSettings = new AimSettings(
                0.0, true, false, null, null, () -> MuseumMacroFeature.processRemotePlayer(eleanorNpc), 25, null
            );
            RotationController.invokeWithDefaults(RotationController.INSTANCE, aimTarget, aimSettings, false, 4, null);
            contextPrimary.reset();
        }
    }

    public final int getCount() {
        return itemSet.size();
    }

    private Number getMaxPrice() {
        return (Number) maxPriceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public static final AuctionSettings computeAuctionSettings(Function1 callback) {
        return new AuctionSettings(
            INSTANCE.getMaxPrice().doubleValue(),
            0L,
            callback,
            (Function1) str -> MuseumMacroFeature.resolveServerRestart((String) str)
        );
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return context;
    }

    public final MacroStatsTracker.NamedEntry getItemsDonated() {
        return itemsDonated;
    }

    public final int getCountPrimary() {
        return items.size() + (museumDonationEntry != null ? 1 : 0);
    }

    public final String getLabel() {
        return switch (currentOpeningMuseumOption) {
            case OPENING_MUSEUM -> "Opening Museum";
            case SWEEPING -> {
                if (tickCounter < 0) {
                    yield "Sweeping";
                }
                String category = (String) ArraysKt.getOrNull(labelArray, tickCounter);
                yield "Sweeping " + (category != null ? category : "...");
            }
            case CALCULATING -> "Calculating Prices";
            case BUYING -> museumDonationEntry != null ? "Buying " + museumDonationEntry.getLabel() : "Buying";
            case DONATING -> "Donating";
        };
    }

    @SuppressWarnings("unchecked")
    public static final Unit onMuseumProgressSnapshot(MuseumProgressSnapshot snapshot) {
        if (currentOpeningMuseumOption != OpeningMuseumOption.CALCULATING || INSTANCE.isPaused()) {
            return Unit.INSTANCE;
        }
        if (snapshot == null) {
            NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to load museum data! Restart the client and try again.");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
            return Unit.INSTANCE;
        }
        if (snapshot.getItems().isEmpty()) {
            NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), "Nothing left to donate within your limits.");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
            return Unit.INSTANCE;
        }

        MuseumMacroHudView.logDonationPlanSummary(
            INSTANCE.getMacroName(), snapshot, entry -> MuseumMacroFeature.resolveTextForEntry(entry)
        );
        items.clear();
        items.addAll(snapshot.getItems());
        contextPrimary.reset();
        INSTANCE.applyOpeningMuseumOption(OpeningMuseumOption.BUYING);
        INSTANCE.runNativeAction();
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        return Unit.INSTANCE;
    }

    @Override
    public void onDisable() {
        this.resetState();
    }

    public final void applyOpeningMuseumOption(OpeningMuseumOption nextState) {
        NebulaChatLogger.logText(this.getMacroName(), currentOpeningMuseumOption + " -> " + nextState);
        currentOpeningMuseumOption = nextState;
    }

    private boolean getDonateMax() {
        return (Boolean) donateMaxSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public final MacroStatsTracker.NamedEntry getCoinsSpent() {
        return coinsSpent;
    }

    @SuppressWarnings("unchecked")
    public static final Unit onLabel(String purchasedLabel) {
        tickCounterPrimary++;
        if (!purchasedLabel.isEmpty()) {
            label = purchasedLabel;
        }
        String buyerItemUuid = AuctionBuyerTask.INSTANCE.getLabel();
        if (!buyerItemUuid.isEmpty()) {
            itemSetPrimary.add(buyerItemUuid);
        }
        return Unit.INSTANCE;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleMuseumMacroSetting;
    }

    @Override
    public boolean onEnable() {
        if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
            NebulaChatLogger.processTextPrimary("Booster Cookie is required!");
            return false;
        }
        NebulaChatLogger.processTextPrimary(this.getMacroName(), "Museum Macro is experimental and may not work as expected.");
        return true;
    }

    public final int getTickCounterPrimary() {
        return tickCounterPrimary;
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return defaultValue;
    }

    private Number getOverpayAmount() {
        return (Number) overpayAmountSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    @Override
    public void onSchedulerBreakStart() {
        NebulaChatLogger.processTextSecondary("Why do you need a break from museum macro?!");
    }

    public final void updateStateSecondary() {
        if (MinecraftAccessor.getInstance().gui.screen() != null) {
            String title = SkyBlockMenuHelper.INSTANCE.getTextAlt();
            String cleanTitle = title != null ? NebulaRuntime.parseTextSecondary(title) : null;
            if (KotlinReflectBridge.StringsKt_equals$default(cleanTitle, "Your Museum", false, 2, null)) {
                NebulaChatLogger.logText("Moving to sweep.");
                this.applyOpeningMuseumOption(OpeningMuseumOption.SWEEPING);
                return;
            }
        }
        this.updateStatePrimary();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return museumMacroCategory;
    }

    public static final boolean matchesLabel(String candidate, MuseumDonationEntry entry) {
        return StringsKt.equals(entry.getLabel(), candidate, true);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!CooldownTimer.hasElapsedWithDefaults(contextPrimary, false, 1, null)) {
            return;
        }
        switch (currentOpeningMuseumOption) {
            case OPENING_MUSEUM -> this.updateStateSecondary();
            case SWEEPING -> this.updateState();
            case CALCULATING -> this.updateStateAlt();
            case BUYING -> this.updateStateActive();
            case DONATING -> this.updateStateNext();
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    @Override
    public List getFeatureSettings() {
        return museumStats;
    }

    @SuppressWarnings("unchecked")
    public final void updateStateFallback() {
        List menuItems = SkyBlockMenuHelper.INSTANCE.getItems();
        if (menuItems == null) {
            return;
        }
        itemSet.addAll(MuseumMacroHudView.collectLockedItemNames(menuItems, INSTANCE.getDonateMax()));

        Integer nextPageSlot = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(new String[]{"Next Page"});
        if (nextPageSlot != null) {
            SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, nextPageSlot, 0, null, 4, null);
            contextPrimary.reset();
            return;
        }

        Integer goBackSlot = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(new String[]{"Go Back"});
        if (goBackSlot == null) {
            NebulaChatLogger.processTextPrimary("Can't find Go Back?");
            return;
        }
        SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, goBackSlot, 0, null, 4, null);
        contextPrimary.reset();
    }

    private Number getMaxSpend() {
        return (Number) maxSpendSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public final void resetState() {
        this.applyOpeningMuseumOption(OpeningMuseumOption.OPENING_MUSEUM);
        tickCounter = -1;
        itemSet.clear();
        items.clear();
        museumDonationEntry = null;
        tickCounterPrimary = -1;
        label = null;
        itemSetPrimary.clear();
        enabled = false;
        tickCounterSecondary = 0;
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return macroTravel;
    }

    public static final Unit onLabelPrimary(String ignored) {
        NebulaChatLogger.logText("Validated items are purchasable, starting purchase.");
        enabled = false;
        contextPrimary.reset();
        return Unit.INSTANCE;
    }

    public final MuseumDonationEntry getMuseumDonationEntry() {
        return museumDonationEntry;
    }

    private int[] getSelectedCategories() {
        return (int[]) selectedCategoriesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public static final void processRemotePlayer(RemotePlayer remotePlayer) {
        Object hit = RaycastUtil.raycastEntityByRotationDefault(
            RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), Rotation.COMPANION.getRotationSecondary(), 4.0, null, 8, null
        );
        if (remotePlayer != null || hit != null) {
            InputController.INSTANCE.rightClick();
            NebulaChatLogger.logText("Opened inventory via rotations");
        }
    }

    public final void updateStateExtra() {
        List<String> categories = MuseumMacroHudView.collectSelectedCategoryNames(labelArray, INSTANCE.getSelectedCategories());
        if (tickCounter == categories.size() - 1) {
            tickCounter = -1;
            this.applyOpeningMuseumOption(OpeningMuseumOption.CALCULATING);
            NebulaChatLogger.processTextAlternate(this.getMacroName(), "Finished sweeping, calculating prices.");
            NebulaChatLogger.logText("Found " + itemSet.size() + " items: " + itemSet);
            contextPrimary.reset();
            return;
        }

        tickCounter++;
        String categoryName = categories.get(tickCounter);
        Integer categorySlot = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(new String[]{categoryName});
        if (categorySlot != null) {
            SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, categorySlot, 0, null, 4, null);
        }
        NebulaChatLogger.processTextAlternate(this.getMacroName(), "Now sweeping " + categoryName);
        contextPrimary.reset();
    }

    public final void runNativeAction() {
        MuseumDonationEntry nextEntry = (MuseumDonationEntry) CollectionsKt.firstOrNull(items);
        if (nextEntry == null) {
            museumDonationEntry = null;
            tickCounterPrimary = -1;
            NebulaChatLogger.processTextAlternate(this.getMacroName(), "No donation items left to process.");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            return;
        }

        enabled = true;
        museumDonationEntry = nextEntry;
        tickCounterPrimary = -1;
        label = null;
        itemSetPrimary.clear();
        tickCounterSecondary = 0;
        items.remove(nextEntry);
        NebulaChatLogger.processTextAlternate(
            this.getMacroName(),
            "Best item to donate: " + nextEntry.getLabel() + " for " + nextEntry.getTimestamp() + " coins."
        );
        this.validateNextDonationBudgetAndSpace(nextEntry);
    }

    private void validateNextDonationBudgetAndSpace(MuseumDonationEntry entry) {
        double purse = SkyBlockProfileTracker.INSTANCE.getAmount();
        long entryCost = entry.getTimestamp();
        if (purse < (double) entryCost) {
            NebulaChatLogger.logText("Purse: " + purse + ", item price: " + entryCost);
            NebulaChatLogger.processTextPrimary(this.getMacroName(), "Not enough coins to buy cheapest item.");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            return;
        }

        long totalListingCost = 0L;
        for (Object item : entry.getItems()) {
            totalListingCost += ((AuctionListingSummary) item).getTimestamp();
        }
        if ((double) totalListingCost + coinsSpent.getDistance() > this.getMaxSpend().doubleValue()) {
            NebulaChatLogger.processTextPrimary(this.getMacroName(), "Reached the Max Total Spend.");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            return;
        }

        if (SkyBlockMenuHelper.INSTANCE.getCountSecondary() < entry.getItems().size()) {
            NebulaChatLogger.processTextPrimary(this.getMacroName(), "Not enough inventory space for " + entry.getLabel() + ".");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
        }
    }

    private void updateStateAux() {
        if (this.getPauseReason() == MacroInterruptType.LOBBY_SWAP) {
            return;
        }
        AuctionBuyerTask.INSTANCE.stopIfRunning();
        AuctionValidatorTask.INSTANCE.stopIfRunning();
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        tickCounterSecondary++;
        if (tickCounterSecondary > MAX_LOBBY_SWAP_RETRIES) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "The Auction House can't be used right now.");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
        } else {
            SkyblockMacroBase.swapLobbyWithDefaults(this, null, null, null, 7, null);
        }
    }

    @SuppressWarnings("unchecked")
    public final void updateStateNext() {
        if (museumDonationEntry == null) {
            return;
        }
        if (MinecraftAccessor.getInstance().gui.screen() == null) {
            NebulaChatLogger.logText("Opening museum for donation");
            this.updateStatePrimary();
            return;
        }

        String menuTitle = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        if (menuTitle == null) {
            return;
        }
        if (StringsKt.equals(menuTitle, "Your Museum", true)) {
            this.clickPurchasedItemInMuseumMenu();
        } else {
            this.confirmMuseumDonationScreen(menuTitle);
        }
    }

    @SuppressWarnings("unchecked")
    private void clickPurchasedItemInMuseumMenu() {
        IndexedValue<?> targetSlot = MuseumMacroHudView.findPurchasedInventorySlot(
            SkyBlockMenuHelper.INSTANCE.getItemsAlt(), itemSetPrimary, label
        );
        if (targetSlot == null) {
            NebulaChatLogger.processTextPrimary("Couldn't find purchased item in inventory.");
            return;
        }
        SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, targetSlot.getIndex(), 0, null, 4, null);
        contextPrimary.reset();
    }

    private void confirmMuseumDonationScreen(String menuTitle) {
        if (!StringsKt.equals(menuTitle, "Confirm Donation", true)) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            contextPrimary.reset();
            return;
        }
        Integer confirmSlot = SkyBlockMenuHelper.INSTANCE.resolveCountAuxiliary(new String[]{"Confirm Donation"});
        if (confirmSlot == null) {
            return;
        }
        SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, confirmSlot, 0, null, 4, null);
        NebulaChatLogger.processTextAlternate(this.getMacroName(), "Successfully donated " + label + ", moving onto next item!");
        this.applyOpeningMuseumOption(OpeningMuseumOption.BUYING);
        this.runNativeAction();
        contextPrimary.reset();
    }

    public final void updateStateAlt() {
        if (MuseumAuctionCatalog.INSTANCE.isENABLED()) {
            return;
        }
        if (itemSet.isEmpty()) {
            NebulaChatLogger.processTextPrimary(this.getMacroName(), "No locked museum items found.");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        MuseumAuctionCatalog.INSTANCE.executeNativeItemSet(
            itemSet,
            this.getMaxPrice().longValue(),
            this.getOverpayAmount().longValue(),
            this.getMaxSpend().longValue(),
            (Function1) snapshot -> MuseumMacroFeature.onMuseumProgressSnapshot((MuseumProgressSnapshot) snapshot)
        );
        contextPrimary.reset();
    }

    public static final Unit onEnabled(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveServerRestart(String reason) {
        if (Objects.equals(reason, "Server restart")) {
            INSTANCE.updateStateAux();
        } else {
            NebulaChatLogger.processTextPrimary("Error: " + reason + ", aborting item and moving to next item.");
            INSTANCE.runNativeAction();
            contextPrimary.reset();
        }
        return Unit.INSTANCE;
    }

    public static final boolean isReady() {
        return INSTANCE.getShowHud();
    }

    public final void updateStateActive() {
        if (museumDonationEntry == null) {
            NebulaChatLogger.logText("Current item is null");
            return;
        }
        MuseumDonationEntry entry = museumDonationEntry;
        if (tickCounterPrimary == -1) {
            tickCounterPrimary++;
        }
        if (tickCounterPrimary > entry.getItems().size() - 1) {
            NebulaChatLogger.logText("Purchased all items for donation, donating now");
            tickCounterPrimary = -1;
            this.applyOpeningMuseumOption(OpeningMuseumOption.DONATING);
            contextPrimary.reset();
            return;
        }

        if (enabled) {
            List<MuseumAuctionCatalog.SkyblockItem> skyblockItems = new ArrayList<>(
                CollectionsKt.collectionSizeOrDefault(entry.getItems(), 10)
            );
            for (Object item : entry.getItems()) {
                skyblockItems.add(MuseumAuctionCatalog.INSTANCE.computeSkyblockItem((AuctionListingSummary) item));
            }
            AuctionSettings settings = computeAuctionSettings((Function1) str -> MuseumMacroFeature.onLabelPrimary((String) str));
            AuctionValidatorTask.INSTANCE.applyItems(skyblockItems, settings);
        } else {
            AuctionListingSummary summary = (AuctionListingSummary) entry.getItems().get(tickCounterPrimary);
            AuctionSettings settings = computeAuctionSettings((Function1) str -> MuseumMacroFeature.onLabel((String) str));
            AuctionBuyerTask.INSTANCE.applyNoneOption(MuseumAuctionCatalog.INSTANCE.computeSkyblockItem(summary), settings);
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String message = NebulaRuntime.parseTextSecondary(StringsKt.trim(receive.getMessage().getString()).toString());
        if (StringsKt.startsWith(message, "You have already donated that item.", true)) {
            NebulaChatLogger.logText("Not sure how I got here?");
            this.applyOpeningMuseumOption(OpeningMuseumOption.BUYING);
            this.runNativeAction();
            contextPrimary.reset();
        } else if (StringsKt.startsWith(message, "This server is too laggy to use the Auction House, sorry!", true)) {
            NebulaChatLogger.logText("Server is too laggy");
            this.updateStateAux();
        }

        MatchResult purchaseMatch = KotlinStringUtils.regexFind(MATCH_PATTERN, message);
        if (purchaseMatch != null) {
            coinsSpent.applyDistance(Double.parseDouble(purchaseMatch.getGroupValues().get(1).replace(",", "")));
        }

        MatchResult donateMatch = KotlinStringUtils.regexFind(MATCH_PATTERN_PRIMARY, message);
        if (donateMatch != null) {
            xPGained.applyDistance(Double.parseDouble(donateMatch.getGroupValues().get(1).replace(",", "")));
            itemsDonated.applyDistance(1.0);
        }

        MatchResult creditMatch = KotlinStringUtils.regexFind(SKYBLOCK_PATTERN, message);
        if (creditMatch != null) {
            this.handleCreditedItemChat(StringsKt.trim(creditMatch.getGroupValues().get(1)).toString());
        }
    }

    @SuppressWarnings("unchecked")
    private void handleCreditedItemChat(String creditedLabel) {
        boolean removed = CollectionsKt.removeAll(
            items, (Function1) entry -> MuseumMacroFeature.matchesLabel(creditedLabel, (MuseumDonationEntry) entry)
        );
        if (removed) {
            NebulaChatLogger.logText(INSTANCE.getMacroName(), creditedLabel + " is already credited, no longer buying it");
        }
        String currentLabel = museumDonationEntry != null ? museumDonationEntry.getLabel() : null;
        if (enabled && StringsKt.equals(currentLabel, creditedLabel, true)) {
            AuctionValidatorTask.INSTANCE.stopIfRunning();
            INSTANCE.runNativeAction();
        }
    }

    public final MacroStatsTracker.NamedEntry getXPGained() {
        return xPGained;
    }

    public static final CharSequence resolveTextForEntry(Entry entry) {
        return entry.getValue() + " " + entry.getKey();
    }

    public enum OpeningMuseumOption {
        OPENING_MUSEUM,
        SWEEPING,
        CALCULATING,
        BUYING,
        DONATING;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
