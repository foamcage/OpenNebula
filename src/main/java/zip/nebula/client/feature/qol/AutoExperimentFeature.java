package zip.nebula.client.feature.qol;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MinMaxValue;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.qol.AutoExperimentSequencerSolver.ExperimentMinigameType;
import zip.nebula.client.feature.qol.automation.ExperimentDifficulty;
import zip.nebula.client.feature.qol.automation.ExperimentItemValuer;
import zip.nebula.client.feature.qol.automation.ExperimentTableSolver;
import zip.nebula.client.feature.qol.automation.ExperimentTileReward;
import zip.nebula.client.feature.qol.misc.TileKey;
import zip.nebula.client.module.skills.EnchantingModule;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.pet.PetSwapperTask;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class AutoExperimentFeature extends MacroBase implements FeatureBase {
    private static final int MAX_OPEN_ATTEMPTS = 3;
    private static final int TABLE_OPEN_TIMEOUT_SEC = 3;
    private static final int CONTAINER_CLOSE_DELAY_MS = 1500;
    private static final int MENU_TRANSITION_TIMEOUT_SEC = 2;
    private static final int SUPERPAIRS_RETRY_COOLDOWN_MS = 1500;
    private static final int CHEST_INVENTORY_SIZE = 54;
    private static final double TABLE_REACH_BLOCKS = 3.0;

    public static final AutoExperimentFeature INSTANCE = new AutoExperimentFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(AutoExperimentFeature.class, "addonGoal", "getAddonGoal()I", 0),
        new PropertyReference1Impl(AutoExperimentFeature.class, "maxTier", "getMaxTier()I", 0),
        new PropertyReference1Impl(AutoExperimentFeature.class, "bonusCharges", "getBonusCharges()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(AutoExperimentFeature.class, "superpairsFocus", "getSuperpairsFocus()I", 0),
        new PropertyReference1Impl(AutoExperimentFeature.class, "valuablePrice", "getValuablePrice()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(AutoExperimentFeature.class, "clickDelay", "getClickDelay()Lzip/nebula/client/config/setting/MinMaxValue;", 0),
        new PropertyReference1Impl(AutoExperimentFeature.class, "equipGuardian", "getEquipGuardian()Z", 0),
        new PropertyReference1Impl(AutoExperimentFeature.class, "showHud", "getShowHud()Z", 0)
    };
    public static final SettingCategory autoExperimentsCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(), "Auto Experiments", null, 2, null
    );

    public static final DropdownSetting addonGoalDelegate;
    public static final DropdownSetting maxTierDelegate;
    public static final SliderSetting bonusChargesDelegate;
    public static final DropdownSetting superpairsFocusDelegate;
    public static final SliderSetting valuablePriceDelegate;
    public static final RangeSliderSetting clickDelayDelegate;
    public static final ToggleSetting equipGuardianDelegate;
    public static final KeybindSetting autoExperimentationSetting;
    public static final ToggleSetting showHudDelegate;
    public static final List items;
    public static final AreaRequirement entry;
    public static final String text;
    public static final boolean enabled = false;

    public static ExperimentTableSolver rlfc;
    public static AutoExperimentSequencerSolver sequencerSolver;
    public static final Map<ExperimentMinigameType, Integer> entries;
    public static int count;
    public static Integer secondaryCount;
    public static Integer altCount;
    public static final CooldownTimer cooldownTimer;
    public static final CooldownTimer secondaryCooldownTimer;
    public static Integer fallbackCount;
    public static Integer extraCount;
    public static final CooldownTimer altCooldownTimer;
    public static int auxCount;

    static {
        addonGoalDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE, 0, "Add-on Goal",
            "Max Clicks closes each add-on once it gives the most Superpairs clicks. Max XP keeps playing for Enchanting Exp.",
            new String[] {"Max Clicks", "Max XP"}, null, null, 48, null
        );
        List<String> tierNames = new ArrayList<>();
        for (Object difficultyObj : ExperimentDifficulty.getEntries()) {
            tierNames.add(((ExperimentDifficulty) difficultyObj).name());
        }
        maxTierDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE, ExperimentDifficulty.Metaphysical.ordinal(), "Max Superpairs Tier",
            "The highest stakes to play. Missing XP levels are bought as Experience Bottles.",
            tierNames.toArray(new String[0]), null, null, 48, null
        );
        bonusChargesDelegate = FeatureBase.numberSettingWithDefaults(
            INSTANCE, 0, "Bonus Charges",
            "Bonus charges to buy each day once the free ones are used. Each one costs XP levels and bits.",
            0, 3, 0, null, null, null, 448, null
        );
        superpairsFocusDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE, 0, "Superpairs Focus",
            "Enchanting Exp pairs up Enchanting Exp. Books ignores Enchanting Exp and spends every click looking for valuable items.",
            new String[] {"Enchanting Exp", "Books"}, null, null, 48, null
        );
        valuablePriceDelegate = FeatureBase.numberSettingWithDefaults(
            INSTANCE, 1_000_000, "Valuable Item Price",
            "Books and items worth at least this many coins on the Bazaar are paired before anything else.",
            0, 50_000_000, 0, null, null, null, 448, null
        );
        clickDelayDelegate = FeatureBase.minMaxSettingWithDefaults(
            INSTANCE, 250, 400, "Click Delay", null, 100, 1000, 0, null, null, 456, null
        );
        equipGuardianDelegate = FeatureBase.booleanSettingWithDefaults(
            INSTANCE, false, "Auto Equip Guardian Pet", "Equips your Guardian pet before playing.", null, null, 24, null
        );
        autoExperimentationSetting = FeatureBase.keybindSettingWithDefaults(
            INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Auto Experimentation",
            "Keybind to toggle full automatic solving.",
            (Function1) boolVal -> AutoExperimentFeature.resolveEnabled((Boolean) boolVal), null, null, 48, null
        );
        showHudDelegate = FeatureBase.booleanSettingWithDefaults(
            INSTANCE, true, "Show Stats HUD", null, null, null, 28, null
        );
        items = CollectionsKt.listOf(
            HudComposeLocals.createFeatureHudElementDefault(
                INSTANCE, "Enchanting Stats", null,
                (Function0) AutoExperimentFeature::shouldExperimentReadySecondary,
                null, AutoExperimentHudRenderer.HUD_COMPOSABLE_CONTENT, 10, null
            )
        );
        entry = new AreaRequirement("reach of your Experimentation Table", (Function0) AutoExperimentFeature::shouldExperimentReady);
        text = "The macro doesn't walk to the table.";
        entries = new LinkedHashMap<>();
        cooldownTimer = new CooldownTimer(DurationKt.toDuration(MENU_TRANSITION_TIMEOUT_SEC, DurationUnit.SECONDS));
        secondaryCooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());
        altCooldownTimer = new CooldownTimer(DurationKt.toDuration(SUPERPAIRS_RETRY_COOLDOWN_MS, DurationUnit.MILLISECONDS));
    }

    public AutoExperimentFeature() {
        super("Auto Experiment", EnchantingModule.INSTANCE, null, 0L, 12, null);
    }

    public static final Unit resolveEnabled(boolean pressed) {
        if (pressed) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    private void attemptOpenTable() {
        if (auxCount >= MAX_OPEN_ATTEMPTS) {
            this.failAndStop("The Experimentation Table doesn't open.");
            return;
        }
        ArmorStand tableStand = this.findExperimentationTableStand();
        if (tableStand == null) {
            this.failAndStop("Can't find your Experimentation Table within reach.");
            return;
        }
        auxCount++;
        RotationTarget target = tableStand.getBbHeight() > 0.0F
            ? new EntityAim(tableStand, RangesKt.coerceAtMost(1.0 / (double) tableStand.getBbHeight(), 1.0))
            : new PositionAim(tableStand.position().add(0.0, 1.0, 0.0));
        AimSettings aimSettings = new AimSettings(
            0.0, false, false, null, null, AutoExperimentFeature::updateAutoExperiment, 27, null
        );
        RotationController.invokeWithDefaults(RotationController.INSTANCE, target, aimSettings, false, 4, null);
        this.resetActionCooldown(DurationKt.toDuration(TABLE_OPEN_TIMEOUT_SEC, DurationUnit.SECONDS));
    }

    private void tickSuperpairsMenu(String menuTitle, int containerId, List<ItemStack> slots) {
        ExperimentDifficulty difficulty = ExperimentDifficulty.Companion.resolveExperimentDifficulty(menuTitle);
        if (difficulty == null) {
            return;
        }
        ExperimentTableSolver solver = this.getOrCreateSuperpairsSolver(containerId, difficulty);
        solver.applyItems(slots);
        if (solver.getFirstOption() == ExperimentTableSolver.FirstOption.UNSTABLE) {
            return;
        }
        boolean shouldCloseMenu = solver.getCountFallback() == 0
            || solver.getFirstOption() == ExperimentTableSolver.FirstOption.PROCEED;
        if (!shouldCloseMenu && solver.getFirstOption() == ExperimentTableSolver.FirstOption.MISMATCH) {
            return;
        }
        if (extraCount != null
            && solver.getCountSecondary() == extraCount
            && !CooldownTimer.hasElapsedWithDefaults(altCooldownTimer, false, 1, null)) {
            return;
        }
        if (fallbackCount == null || solver.getCountSecondary() != fallbackCount) {
            fallbackCount = solver.getCountSecondary();
            this.resetActionCooldown(this.nextRandomClickDelay());
        }
        if (!CooldownTimer.hasElapsedWithDefaults(secondaryCooldownTimer, false, 1, null)) {
            return;
        }
        if (shouldCloseMenu) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            return;
        }
        ExperimentTableSolver.LabelHolder clickDecision = solver.resolveLabelHolderForItems(slots);
        if (clickDecision == null) {
            return;
        }
        NebulaChatLogger.logText(
            this.getMacroName(),
            solver.getFirstOption() + " with " + solver.getCountFallback()
                + " clicks: slot " + clickDecision.getCount() + " (" + clickDecision.getLabel() + ")"
        );
        SkyBlockMenuHelper.INSTANCE.updateCountAlt(clickDecision.getCount(), ClickAction.PRIMARY, ContainerInput.PICKUP);
        extraCount = solver.getCountSecondary();
        altCooldownTimer.reset();
    }

    private ExperimentTableSolver getOrCreateSuperpairsSolver(int containerId, ExperimentDifficulty difficulty) {
        if (rlfc != null && rlfc.getCount() == containerId) {
            return rlfc;
        }
        ExperimentTableSolver created = new ExperimentTableSolver(
            containerId, difficulty, tileKey -> AutoExperimentFeature.resolveExperimentTile((TileKey) tileKey)
        );
        rlfc = created;
        fallbackCount = null;
        extraCount = null;
        ExperimentItemValuer.INSTANCE.updateItemValuer();
        return created;
    }

    private long nextRandomClickDelay() {
        long minMs = (long) this.getClickDelay().getMin();
        long maxMs = RangesKt.coerceAtLeast((long) this.getClickDelay().getMax(), minMs);
        return DurationKt.toDuration(Random.Default.nextLong(minMs, maxMs + 1L), DurationUnit.MILLISECONDS);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (PetSwapperTask.INSTANCE.isRunning()) {
            return;
        }
        String menuTitle = resolveOpenMenuTitle();
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ChestMenu chestMenu = player != null && player.containerMenu instanceof ChestMenu cm && menuTitle != null
            ? cm
            : null;
        Integer containerId = chestMenu != null ? chestMenu.containerId : null;
        if (!Objects.equals(containerId, secondaryCount)) {
            secondaryCount = containerId;
            long delay = containerId == null
                ? DurationKt.toDuration(CONTAINER_CLOSE_DELAY_MS, DurationUnit.MILLISECONDS)
                : this.nextRandomClickDelay();
            this.resetActionCooldown(delay);
            if (containerId != null) {
                auxCount = 0;
            }
        }
        if (altCount != null
            && Objects.equals(altCount, containerId)
            && !CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
            return;
        }
        altCount = null;
        if (chestMenu == null || menuTitle == null) {
            if (MinecraftAccessor.getInstance().gui.screen() == null
                && CooldownTimer.hasElapsedWithDefaults(secondaryCooldownTimer, false, 1, null)) {
                this.attemptOpenTable();
            }
            return;
        }
        if (!(chestMenu.getContainer() instanceof SimpleContainer simpleContainer) || simpleContainer.items == null) {
            return;
        }
        this.dispatchContainerMenuTick(menuTitle, chestMenu.containerId, simpleContainer.items);
    }

    private static String resolveOpenMenuTitle() {
        String rawTitle = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        if (rawTitle == null) {
            return null;
        }
        String parsed = NebulaRuntime.parseTextSecondary(rawTitle);
        return parsed != null ? StringsKt.trim(parsed).toString() : null;
    }

    private void dispatchContainerMenuTick(String menuTitle, int containerId, NonNullList<ItemStack> slots) {
        if (!menuTitle.startsWith("Superpairs (")) {
            rlfc = null;
        }
        if (menuTitle.startsWith("Superpairs (")) {
            this.tickSuperpairsMenu(menuTitle, containerId, slots);
            return;
        }
        if (ExperimentMinigameType.resolveFromMenuTitle(menuTitle) != null) {
            this.tickSequencerMenu(menuTitle, containerId, slots);
            return;
        }
        if (!CooldownTimer.hasElapsedWithDefaults(secondaryCooldownTimer, false, 1, null)) {
            return;
        }
        if (Objects.equals(menuTitle, "Experimentation Table")) {
            AutoExperimentMenuController.tickMainExperimentTableMenu(this, slots, this.getBonusCharges().intValue());
        } else if (menuTitle.endsWith("Stakes")) {
            AutoExperimentMenuController.tickStakesSelectionMenu(
                this, menuTitle, slots, this.getMaxTier(), this.getAddonGoal(), entries
            );
        } else if (Objects.equals(menuTitle, "Bottles of Enchanting")) {
            AutoExperimentMenuController.tickBottleShopMenu(this, slots);
        } else if (Objects.equals(menuTitle, "Experiment Over") || Objects.equals(menuTitle, "Superpairs Rewards")) {
            AutoExperimentMenuController.tickClaimRewardsMenu(this, slots);
        } else {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        }
    }

    private void tickSequencerMenu(String menuTitle, int containerId, List<ItemStack> slots) {
        AutoExperimentSequencerSolver solver = sequencerSolver != null && sequencerSolver.getContainerId() == containerId
            ? sequencerSolver
            : this.createSequencerSolver(containerId, menuTitle);
        if (solver == null) {
            return;
        }
        if (!solver.isPlaybackPhase() || CooldownTimer.hasElapsedWithDefaults(secondaryCooldownTimer, false, 1, null)) {
            Integer nextSlot = solver.pollNextClickSlot(slots);
            if (nextSlot != null) {
                this.clickSlot(nextSlot, false);
            }
        }
    }

    void completeAndStop(String message) {
        NebulaChatLogger.processTextAlternate(this.getMacroName(), message);
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.AUTOMATION);
    }

    void failAndStop(String message) {
        NebulaChatLogger.processTextSecondary(this.getMacroName(), message);
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
    }

    private void clickSlot(int slotIndex, boolean trackMenuTransition) {
        SkyBlockMenuHelper.INSTANCE.updateCountAlt(slotIndex, ClickAction.PRIMARY, ContainerInput.PICKUP);
        if (trackMenuTransition) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            altCount = player != null && player.containerMenu != null ? player.containerMenu.containerId : null;
            cooldownTimer.reset();
        }
        this.resetActionCooldown(this.nextRandomClickDelay());
    }

    public static void invokeWithDefaults(
        AutoExperimentFeature feature, int slotIndex, boolean trackTransition, int mask, Object superCallMarker
    ) {
        boolean resolvedTrack = (mask & 2) != 0 || trackTransition;
        feature.clickSlot(slotIndex, resolvedTrack);
    }

    public static final ExperimentTileReward resolveExperimentTile(TileKey tileKey) {
        return ExperimentItemValuer.INSTANCE.resolveEntriesMap(
            tileKey, INSTANCE.getSuperpairsFocus() == 0, INSTANCE.getValuablePrice().doubleValue()
        );
    }

    @Override public AreaRequirement getOverlayHud() { return entry; }
    @Override public void onDisable() { this.clearState(); }
    @Override public String getNoReturnReason() { return text; }
    @Override public boolean shouldReturnBack() { return enabled; }
    @Override public KeybindSetting getToggleKeybind() { return autoExperimentationSetting; }
    @Override public SettingCategory getSettingCategory() { return autoExperimentsCategory; }
    @Override public List getFeatureSettings() { return items; }

    @Override
    public boolean onEnable() {
        this.clearState();
        ExperimentItemValuer.INSTANCE.updateItemValuer();
        if (this.getEquipGuardian()) {
            String activePet = SkyBlockProfileTracker.INSTANCE.getText();
            if (activePet == null || !StringsKt.contains(activePet, "guardian", true)) {
                PetSwapperTask.INSTANCE.processText(
                    "Guardian",
                    new PetSwapperTask.PetSettings(null, (Function0) AutoExperimentFeature::resolveGuardianPet, 1, null)
                );
            }
        }
        return true;
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String cleanMsg = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (cleanMsg.startsWith("\u2615 You bought a bonus charge")) {
            NebulaChatLogger.processText(this.getMacroName(), "Bought a bonus charge.");
        } else if (cleanMsg.contains("You cannot afford this!")) {
            this.failAndStop("Not enough coins for Experience Bottles.");
        }
    }

    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        Packet<?> packet = pre.getPacket();
        if (packet instanceof ClientboundOpenScreenPacket openPacket) {
            this.createSequencerSolver(
                openPacket.getContainerId(),
                NebulaRuntime.parseTextSecondary(openPacket.getTitle().getString())
            );
        } else if (packet instanceof ClientboundContainerSetSlotPacket slotPacket) {
            this.handleSequencerSlotPacket(slotPacket);
        }
    }

    private void handleSequencerSlotPacket(ClientboundContainerSetSlotPacket slotPacket) {
        AutoExperimentSequencerSolver solver = sequencerSolver;
        if (solver == null
            || solver.getContainerId() != slotPacket.getContainerId()
            || slotPacket.getSlot() >= CHEST_INVENTORY_SIZE) {
            return;
        }
        boolean wasPlayback = solver.isPlaybackPhase();
        boolean reachedTarget = solver.onSlotPacket(slotPacket.getSlot(), slotPacket.getItem());
        if (!wasPlayback && solver.isPlaybackPhase()) {
            this.resetActionCooldown(this.nextRandomClickDelay());
        }
        if (reachedTarget) {
            NebulaChatLogger.logText(
                this.getMacroName(), solver.getMinigameType().name() + " reached its target, closing"
            );
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        }
    }

    private static Unit resolveGuardianPet() {
        INSTANCE.failAndStop("Guardian pet not found.");
        return Unit.INSTANCE;
    }

    private ArmorStand findExperimentationTableStand() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        }
        Sequence sequence = MobHeadTextureUtil.getSequence();
        Iterator iterator = sequence.iterator();
        while (iterator.hasNext()) {
            Object entityObj = iterator.next();
            if (entityObj instanceof ArmorStand stand
                && isExperimentationTableLabel(stand)
                && stand.blockPosition().closerThan(player.blockPosition(), TABLE_REACH_BLOCKS)) {
                return stand;
            }
        }
        return null;
    }

    private static boolean isExperimentationTableLabel(ArmorStand stand) {
        Component customName = stand.getCustomName();
        if (customName == null) {
            return false;
        }
        String parsed = NebulaRuntime.parseTextSecondary(customName.getString());
        return parsed != null && StringsKt.trim(parsed).toString().startsWith("EXPERIMENTATION TABLE");
    }

    private AutoExperimentSequencerSolver createSequencerSolver(int containerId, String menuTitle) {
        ExperimentMinigameType minigameType = ExperimentMinigameType.resolveFromMenuTitle(menuTitle);
        if (minigameType == null) {
            return null;
        }
        Integer configuredTarget = entries.get(minigameType);
        int targetLength = configuredTarget != null ? configuredTarget : minigameType.getMaxXpTargetLength();
        AutoExperimentSequencerSolver created = new AutoExperimentSequencerSolver(containerId, minigameType, targetLength);
        sequencerSolver = created;
        return created;
    }

    private void clearState() {
        rlfc = null;
        sequencerSolver = null;
        entries.clear();
        count = 0;
        secondaryCount = null;
        altCount = null;
        fallbackCount = null;
        extraCount = null;
        auxCount = 0;
        this.resetActionCooldown(KotlinStdlib.durationZero());
    }

    private void resetActionCooldown(long duration) {
        secondaryCooldownTimer.setBaseDuration(duration);
        secondaryCooldownTimer.reset();
    }

    public static final void updateAutoExperiment() { InputController.INSTANCE.rightClick(); }
    public static final boolean shouldExperimentReady() { return INSTANCE.findExperimentationTableStand() != null; }
    public static final boolean shouldExperimentReadySecondary() { return INSTANCE.getShowHud(); }

    public final String getSequencerSolver() {
        if (rlfc != null) {
            return "Playing Superpairs";
        }
        if (sequencerSolver != null && sequencerSolver.getMinigameType() != null) {
            return "Playing " + sequencerSolver.getMinigameType().name();
        }
        return count > 0 ? "Buying XP levels" : "Opening the table";
    }

    private int getAddonGoal() { return ((Number) addonGoalDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue(); }
    private int getMaxTier() { return ((Number) maxTierDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue(); }
    private Number getBonusCharges() { return (Number) bonusChargesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]); }
    private int getSuperpairsFocus() { return ((Number) superpairsFocusDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue(); }
    private Number getValuablePrice() { return (Number) valuablePriceDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]); }
    private MinMaxValue getClickDelay() { return (MinMaxValue) clickDelayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]); }
    private boolean getEquipGuardian() { return (Boolean) equipGuardianDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]); }
    private boolean getShowHud() { return (Boolean) showHudDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7]); }
}
