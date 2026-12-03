package zip.nebula.client.feature.glacialcave;

import java.util.List;
import java.util.Locale;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.module.mining.GlacialCaveModule;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class FrozenTreasureMacroFeature extends SkyblockMacroBase implements FeatureBase {
    public static final FrozenTreasureMacroFeature INSTANCE = new FrozenTreasureMacroFeature();

    public enum MacroState {
        IDLE("Idle"),
        SCANNING("Scanning"),
        PATHFINDING("Pathfinding"),
        AIMING("Aiming"),
        MINING("Mining"),
        COOLDOWN_RECOVERY("Recovering");

        public final String displayName;

        MacroState(String displayName) {
            this.displayName = displayName;
        }
    }

    public static final SettingCategory MAIN_CATEGORY = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );

    public static final KeybindSetting TOGGLE_KEYBIND = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle Frozen Treasure Macro",
        "Assign a keybind to toggle the Glacial Cave Frozen Treasure Macro.",
        ((Function1) pressed -> FrozenTreasureMacroFeature.handleToggleKey(((Boolean) pressed).booleanValue())),
        null,
        null,
        48,
        null
    );

    public static final ToggleSetting SHOW_HUD_SETTING = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Show Stats HUD",
        "Display the Frozen Treasure Stats HUD panel while the macro is active.",
        null,
        null,
        24,
        null
    );

    public static final ToggleSetting AUTO_SELECT_PICKAXE_SETTING = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Auto Select Pickaxe",
        "Automatically equip the best drill, gauntlet, or pickaxe from your hotbar.",
        null,
        null,
        24,
        null
    );

    public static final MultiSelectSetting TREASURES_TO_MINE_SETTING = FeatureBase.prioritySettingWithDefaults(
        INSTANCE,
        FrozenTreasureScanner.DEFAULT_TREASURE_FILTER_INDICES,
        "Treasures To Mine",
        "Select which Frozen Treasure item types the macro is allowed to mine.",
        FrozenTreasureScanner.TREASURE_FILTER_OPTIONS,
        null,
        null,
        null,
        112,
        null
    );

    public static final SliderSetting SEARCH_RADIUS_SETTING = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        48,
        "Search Radius",
        "Maximum distance (in blocks) to scan for Frozen Treasures.",
        12,
        80,
        0,
        null,
        null,
        null,
        448,
        null
    );

    public static final SliderSetting MINE_REACH_SETTING = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        2.9,
        "Mine Reach",
        "Maximum reach distance to mine a Frozen Treasure ice block.",
        2.0,
        4.5,
        1,
        null,
        null,
        null,
        448,
        null
    );

    public static final SliderSetting ROTATION_SPEED_SETTING = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        1.0,
        "Rotation Speed Multiplier",
        "Duration multiplier for smooth humanized aim (lower is faster).",
        0.3,
        2.5,
        1,
        null,
        null,
        null,
        448,
        null
    );

    public static final ToggleSetting BREAK_BLOCKING_ICE_SETTING = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Break Blocking Ice",
        "Automatically tunnel through 1-2 blocking ice layers when treasure is buried inside ice.",
        null,
        null,
        24,
        null
    );

    public static final ToggleSetting PATHFIND_TO_TREASURES_SETTING = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Pathfind To Treasures",
        "Automatically walk to nearby Frozen Treasures when none are within mine reach.",
        null,
        null,
        24,
        null
    );

    public static final ToggleSetting USE_PICKAXE_ABILITY_SETTING = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Use Pickaxe Ability",
        "Right-click when your pickaxe ability is available while mining.",
        null,
        null,
        24,
        null
    );

    public static final ToggleSetting ONLY_IN_GLACIAL_CAVE_SETTING = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Only in Glacial Cave",
        "Only scan and mine while in Jerry's Workshop / Glacial Cave.",
        null,
        null,
        24,
        null
    );

    public static final SliderSetting MINE_TIMEOUT_SETTING = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        4.5,
        "Mine Timeout (s)",
        "Maximum seconds spent mining a single ice block before moving on.",
        2.0,
        10.0,
        1,
        null,
        null,
        null,
        448,
        null
    );

    public static final SliderSetting WALK_TIMEOUT_SETTING = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        10.0,
        "Walk Timeout (s)",
        "Maximum seconds spent pathfinding to a treasure before skipping it.",
        4.0,
        20.0,
        1,
        null,
        null,
        null,
        448,
        null
    );

    public static final MacroTravelSettings TRAVEL_SETTINGS = new MacroTravelSettings(INSTANCE);

    public static final List HUD_ELEMENTS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE,
            "Frozen Treasure Stats",
            null,
            ((Function0) FrozenTreasureMacroFeature::isShowHudEnabledStatic),
            null,
            FrozenTreasureHud.INSTANCE.getComposableLambda(),
            10,
            null
        )
    );

    private final FrozenTreasureStateRunner runner = new FrozenTreasureStateRunner(this);

    public FrozenTreasureMacroFeature() {
        super(
            "Frozen Treasure Macro",
            GlacialCaveModule.INSTANCE,
            "Detects and mines Frozen Treasure ice blocks in the Glacial Cave.",
            0L,
            8,
            null
        );
    }

    public static Unit handleToggleKey(boolean pressed) {
        if (pressed) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static boolean isShowHudEnabledStatic() {
        return INSTANCE.isShowHudEnabled();
    }

    public boolean isShowHudEnabled() {
        return Boolean.TRUE.equals(SHOW_HUD_SETTING.getValue());
    }

    public boolean isAutoSelectPickaxe() {
        return Boolean.TRUE.equals(AUTO_SELECT_PICKAXE_SETTING.getValue());
    }

    public double getSearchRadius() {
        return ((Number) SEARCH_RADIUS_SETTING.getValue()).doubleValue();
    }

    public double getMineReach() {
        return ((Number) MINE_REACH_SETTING.getValue()).doubleValue();
    }

    public double getRotationSpeedMultiplier() {
        return ((Number) ROTATION_SPEED_SETTING.getValue()).doubleValue();
    }

    public boolean isBreakBlockingIce() {
        return Boolean.TRUE.equals(BREAK_BLOCKING_ICE_SETTING.getValue());
    }

    public boolean isPathfindToTreasures() {
        return Boolean.TRUE.equals(PATHFIND_TO_TREASURES_SETTING.getValue());
    }

    public boolean isUsePickaxeAbility() {
        return Boolean.TRUE.equals(USE_PICKAXE_ABILITY_SETTING.getValue());
    }

    public boolean isOnlyInGlacialCave() {
        return Boolean.TRUE.equals(ONLY_IN_GLACIAL_CAVE_SETTING.getValue());
    }

    public long getMineTimeoutMs() {
        return (long) (((Number) MINE_TIMEOUT_SETTING.getValue()).doubleValue() * 1000.0);
    }

    public long getWalkTimeoutMs() {
        return (long) (((Number) WALK_TIMEOUT_SETTING.getValue()).doubleValue() * 1000.0);
    }

    public boolean isTreasureAllowed(FrozenTreasureScanner.FrozenTreasureTarget target) {
        if (target == null) {
            return false;
        }
        int[] selected = (int[]) TREASURES_TO_MINE_SETTING.getValue();
        if (selected == null || selected.length == 0) {
            return false;
        }
        int category = FrozenTreasureScanner.classifyTreasureFilterIndex(target.itemHint());
        for (int idx : selected) {
            if (idx == category) {
                return true;
            }
        }
        return false;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return MAIN_CATEGORY;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return TOGGLE_KEYBIND;
    }

    @Override
    public List getFeatureSettings() {
        return HUD_ELEMENTS;
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return TRAVEL_SETTINGS;
    }

    @Override
    public boolean onEnable() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ClientLevel level = MinecraftAccessor.getLevel();
        if (player == null || level == null) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "Cannot enable: join a world first.");
            return false;
        }
        if (this.isOnlyInGlacialCave() && !FrozenTreasureScanner.isInGlacialCave()) {
            NebulaChatLogger.processTextSecondary(
                this.getMacroName(),
                "Not in Glacial Cave (disable 'Only in Glacial Cave' to override)."
            );
            return false;
        }
        this.runner.onEnable();
        FrozenTreasureLootTracker.INSTANCE.markSessionActive();
        return true;
    }

    @Override
    public void onDisable() {
        this.runner.onDisable();
    }

    @Override
    public void onFullPause() {
        this.runner.clearActiveTargetAndControls();
        super.onFullPause();
    }

    @Override
    public void onSchedulerBreakStart() {
        this.runner.clearActiveTargetAndControls();
    }

    public void onMountJerryCrack() {
        this.runner.onMountJerryCrack();
    }

    public MacroState getActiveState() {
        return this.runner.getActiveState();
    }

    public String getActiveStateLabel() {
        return this.runner.getActiveState().displayName;
    }

    public FrozenTreasureScanner.FrozenTreasureTarget getActiveTarget() {
        return this.runner.getActiveTarget();
    }

    public BlockPos getActiveBlockToMine() {
        return this.runner.getActiveBlockToMine();
    }

    public List<FrozenTreasureScanner.FrozenTreasureTarget> getCachedTargets() {
        return this.runner.getCachedTargets();
    }

    public long getLastScanMs() {
        return this.runner.getLastScanMs();
    }

    public int getDetectedNearbyCount() {
        return this.runner.getCachedTargets().size();
    }

    public String getHudStatusText() {
        return this.runner.getHudStatusText();
    }

    @Subscribe
    public final void onWorldChange(WorldChangeEvent event) {
        this.runner.onWorldChange();
    }

    @Subscribe
    public final void onClientTick(ClientTickEvent.Start event) {
        if (this.isPausedOrTravelling()) {
            return;
        }
        this.runner.onClientTick();
    }

    public static int findBestPickaxeSlot(LocalPlayer player) {
        if (player == null) {
            return -1;
        }
        int bestSlot = -1;
        int bestPriority = -1;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            int priority = scoreMiningTool(stack);
            if (priority > bestPriority) {
                bestPriority = priority;
                bestSlot = slot;
            }
        }
        return bestSlot;
    }

    private static int scoreMiningTool(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return -1;
        }
        String name = FrozenTreasureScanner.stripFormatting(stack.getHoverName().getString()).toLowerCase(Locale.ROOT);
        if (name.contains("divan's drill") || name.contains("divan")) {
            return 100;
        }
        if (name.contains("drill")) {
            return 90;
        }
        if (name.contains("gemstone gauntlet") || name.contains("gauntlet")) {
            return 80;
        }
        if (name.contains("pickonimbus") || name.contains("titanium pickaxe") || name.contains("mithril pickaxe")) {
            return 70;
        }
        if (name.contains("pickaxe") || name.contains("stonk")) {
            return 60;
        }
        return stack.is(ItemTags.PICKAXES) ? 50 : -1;
    }
}
