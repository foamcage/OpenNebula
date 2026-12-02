package zip.nebula.client.feature.misc;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.economy.bazaar.NpcSellSettings;
import zip.nebula.client.feature.economy.bazaar.NpcSellTarget;
import zip.nebula.client.feature.misc.AlchemyBrewingCycleExecutor.BrewingStand;
import zip.nebula.client.module.skills.AlchemyModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.item.ItemRarity;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.menu.TradeFailureReason;
import zip.nebula.client.skyblock.menu.TradesMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class AlchemyMacroFeature extends MacroBase implements FeatureBase {
    private static final int INITIAL_STAND_CHECK_RADIUS = 5;
    private static final long DEFAULT_INTERACT_COOLDOWN_MS = 500L;
    private static final long RETRY_AIM_COOLDOWN_MS = 200L;
    private static final double PATHFIND_ARRIVAL_RADIUS = 0.3;
    private static final double STAND_AIM_SPEED = 0.8;

    public static final AlchemyMacroFeature INSTANCE = new AlchemyMacroFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(AlchemyMacroFeature.class, "showHud", "getShowHud()Z", 0),
        new PropertyReference1Impl(AlchemyMacroFeature.class, "setupInfo", "getSetupInfo()Lkotlin/Unit;", 0),
        new PropertyReference1Impl(AlchemyMacroFeature.class, "upgradeIngredient", "getUpgradeIngredient()I", 0),
        new PropertyReference1Impl(AlchemyMacroFeature.class, "autoPickUpFinishedPotions", "getAutoPickUpFinishedPotions()Z", 0),
        new PropertyReference1Impl(AlchemyMacroFeature.class, "autoPutWaterBottles", "getAutoPutWaterBottles()Z", 0),
        new PropertyReference1Impl(AlchemyMacroFeature.class, "autoPutIngredients", "getAutoPutIngredients()Z", 0)
    };
    public static boolean active;
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );
    public static final MacroTravelSettings travelController = new MacroTravelSettings(INSTANCE);
    public static final MacroStatsTracker.NamedEntry brewsStartedStat = INSTANCE.getSessionStats().getText("Brews Started");
    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Show Stats HUD",
        null,
        null,
        null,
        28,
        null
    );
    public static final List ITEMS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE,
            "Alchemy Stats",
            null,
            (Function0) AlchemyMacroFeature::shouldAlchemyMacroSafe,
            null,
            AlchemyBrewingCycleExecutor.HUD_COMPOSABLE_CONTENT,
            10,
            null
        )
    );
    public static final String[] TEXT_ARRAY = new String[] {
        "None",
        "Enchanted Redstone Lamp",
        "Enchanted Glowstone",
        "Enchanted Glowstone Dust"
    };
    public static final KeybindSetting toggleAlchemyMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle Alchemy Macro",
        "Assign a key to toggle the Alchemy Macro",
        (Function1) boolVal -> AlchemyMacroFeature.handleAlchemyMacro((Boolean) boolVal),
        null,
        null,
        48,
        null
    );
    public static final BannerSetting component = FeatureBase.decoratorSettingWithDefaults(
        INSTANCE,
        "How to setup",
        "1. Build the alchemy machine using our guide in the documentation\n2. Buy empty bottles at the Wizard NPC, stand in the water at the top of the machine and use Bottle Filler macro to fill the chests\n3. Buy a few stacks of nether warts, potion ingredients and optionally upgrade ingredients",
        null,
        null,
        null,
        null,
        60,
        null
    );
    public static final DropdownSetting upgradeIngredientDelegate = FeatureBase.selectorSettingWithDefaults(
        INSTANCE,
        0,
        "Upgrade Ingredient",
        "Ingredient used to upgrade potions beyond base level",
        TEXT_ARRAY,
        null,
        null,
        48,
        null
    );
    public static final ToggleSetting autoPickUpFinishedPotionsSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Auto Pick Up Finished Potions",
        "Automatically collect finished potions from brewing stands",
        null,
        null,
        24,
        null
    );
    public static final ToggleSetting autoPutWaterBottlesSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Auto Put Water Bottles",
        "Automatically place water bottles into brewing stands",
        null,
        null,
        24,
        null
    );
    public static final ToggleSetting autoPutIngredientsSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Auto Put Ingredients",
        "Automatically place ingredients into brewing stands",
        null,
        null,
        24,
        null
    );

    public static final CooldownTimer timeoutTimer = new CooldownTimer(
        DurationKt.toDuration(DEFAULT_INTERACT_COOLDOWN_MS, DurationUnit.MILLISECONDS)
    );
    public static MacroState macroState = MacroState.Idle;
    public static final List<BrewingStand> ACTIVE_ITEMS = new ArrayList<>();
    public static BrewingStand brewingStand;
    public static boolean currentActive;
    public static RotationHandle rotationHandle;
    public static Vec3 targetPosition;

    public AlchemyMacroFeature() {
        super("Alchemy Macro", AlchemyModule.INSTANCE, null, 0L, 12, null);
    }

    private void cancelStandRotation() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
        targetPosition = null;
    }

    private void startSellingFinishedPotions() {
        List<String> sellSuffixes = AlchemyBrewingCycleExecutor.finishedPotionSuffixes(this.getUpgradeIngredient());
        TradesMenuHelper.INSTANCE.applyNPCSellTarget(
            new NpcSellTarget(sellSuffixes),
            new NpcSellSettings(
                ItemRarity.LEGENDARY,
                AlchemyMacroFeature::updateAlchemyMacroActive,
                reason -> AlchemyMacroFeature.handleTradeFailureReason((TradeFailureReason) reason)
            )
        );
    }

    public static final Unit handleText(String reason) {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        return Unit.INSTANCE;
    }

    public void setActive(boolean flag) {
        active = flag;
    }

    public static final Unit handleAlchemyMacro(boolean pressed) {
        if (pressed) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    @Subscribe
    public final void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) {
        if (macroState != MacroState.Working) {
            return;
        }
        if (screenOpenEvent.getScreen() == null) {
            brewingStand = null;
            currentActive = false;
        }
        timeoutTimer.setBaseDuration(AlchemyBrewingCycleExecutor.randomScreenDelayDuration());
        timeoutTimer.reset();
    }

    private void transitionMacroState(MacroState nextState) {
        NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + nextState);
        macroState = nextState;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (this.isPaused()
            || macroState != MacroState.Working
            || brewingStand == null
            || !currentActive
            || !(MinecraftAccessor.getInstance().gui.screen() instanceof ContainerScreen)) {
            return;
        }
        String menuTitle = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        if (menuTitle == null || !menuTitle.contains("Brewing Stand")) {
            return;
        }
        if (SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary()
            && AlchemyBrewingCycleExecutor.hasAnyPotionInInventory()) {
            this.transitionMacroState(MacroState.Selling);
            brewingStand = null;
            currentActive = false;
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            this.startSellingFinishedPotions();
            return;
        }
        AlchemyBrewingCycleExecutor.refreshStandPotionLabel(brewingStand, this.getUpgradeIngredient());
        if (!CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
            return;
        }
        if (AlchemyBrewingCycleExecutor.tryCollectOrInsertBottles(
            this,
            timeoutTimer,
            this.getAutoPickUpFinishedPotions(),
            this.getAutoPutWaterBottles(),
            this.getUpgradeIngredient()
        )) {
            return;
        }
        if (AlchemyBrewingCycleExecutor.tryInsertIngredient(
            this,
            brewingStand,
            timeoutTimer,
            this.getAutoPutIngredients(),
            this.getUpgradeIngredient(),
            TEXT_ARRAY
        )) {
            return;
        }
        this.tryFinalizeBrewStart();
    }

    private boolean tryFinalizeBrewStart() {
        if (brewingStand == null || brewingStand.getPotionName() == null) {
            return false;
        }
        String potionLabel = brewingStand.getPotionName();
        if (Objects.equals(potionLabel, "\u00a77Empty")
            || Objects.equals(potionLabel, "\u00a7cNo Ingredient")
            || Objects.equals(potionLabel, "\u00a7cMixed")) {
            this.closeCurrentStandMenu();
            return true;
        }
        if (!AlchemyBrewingCycleExecutor.areAllBrewSlotsPopulated()) {
            return false;
        }
        ItemStack ingredientStack = SkyBlockMenuHelper.INSTANCE.resolveItemStack(
            AlchemyBrewingCycleExecutor.INGREDIENT_SLOT
        );
        Component hoverName = ingredientStack != null ? ingredientStack.getHoverName() : null;
        String ingredientName = hoverName != null && hoverName.getString() != null ? hoverName.getString() : "";
        brewingStand.setIngredientName(ingredientName);
        brewingStand.scheduleBrewDuration(AlchemyBrewingCycleExecutor.resolveWitchBrewDuration());
        brewsStartedStat.applyDistance(1.0);
        NebulaChatLogger.logText(this.getMacroName(), "All slots filled, brew started!");
        this.closeCurrentStandMenu();
        return true;
    }

    private void closeCurrentStandMenu() {
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        brewingStand = null;
        timeoutTimer.setBaseDuration(AlchemyBrewingCycleExecutor.randomScreenDelayDuration());
        timeoutTimer.reset();
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        AlchemyStandWorldScanner.renderTrackedBrewingStands(render3DEvent, ACTIVE_ITEMS);
    }

    private void tickWorkingWorldLoop() {
        this.setActive(false);
        if (!CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)
            || MinecraftAccessor.getInstance().gui.screen() != null) {
            return;
        }
        if (brewingStand != null && !currentActive) {
            this.aimAndOpenSelectedStand(brewingStand);
            return;
        }
        if (brewingStand != null) {
            return;
        }
        if (SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary()
            && AlchemyBrewingCycleExecutor.hasAnyPotionInInventory()) {
            this.transitionMacroState(MacroState.Selling);
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            this.cancelStandRotation();
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            this.startSellingFinishedPotions();
            return;
        }
        List<BrewingStand> floorStands = AlchemyStandWorldScanner.syncNearbyStandsAtPlayerY(ACTIVE_ITEMS);
        BrewingStand nextStand = AlchemyStandWorldScanner.selectClosestActionableStand(
            floorStands,
            AlchemyBrewingCycleExecutor.hasAtLeastThreeBaseBottles()
        );
        if (nextStand == null) {
            this.handleNoActionableStandAvailable();
            return;
        }
        this.navigateAndAimAtStand(nextStand);
    }

    private void handleNoActionableStandAvailable() {
        if (AlchemyStandWorldScanner.areAllTrackedStandsUnusableAndIdle(ACTIVE_ITEMS)) {
            NebulaChatLogger.processTextSecondary(
                this.getMacroName(),
                "All brewing stands are empty or mixed. Disabling macro."
            );
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
        }
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        this.cancelStandRotation();
        this.setActive(true);
    }

    private void navigateAndAimAtStand(BrewingStand candidateStand) {
        BlockPos supportBlock = AlchemyStandWorldScanner.findClosestAdjacentSupportBlock(candidateStand.getPos());
        if (supportBlock == null) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            return;
        }
        if (this.isCrosshairOnBrewingStandTop(candidateStand.getPos())) {
            timeoutTimer.setBaseDuration(
                DurationKt.toDuration(DEFAULT_INTERACT_COOLDOWN_MS, DurationUnit.MILLISECONDS)
            );
            timeoutTimer.reset();
            if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            }
            InputController.INSTANCE.rightClick();
            this.cancelStandRotation();
            brewingStand = candidateStand;
            return;
        }

        NebulaChatLogger.logText(this.getMacroName(), supportBlock.toString());
        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(supportBlock);
        PathfindingEngine.Settings pathSettings = new PathfindingEngine.Settings(
            AlchemyMacroFeature::updateAlchemyMacroFast,
            str -> AlchemyMacroFeature.handleText((String) str),
            PATHFIND_ARRIVAL_RADIUS,
            new WalkSettings(true)
        );
        PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            this.getTravelConfig(),
            pathSettings,
            null,
            8,
            null
        );

        Vec3 aimPoint = this.resolveOrRefreshStandAimPoint(candidateStand.getPos());
        if (aimPoint == null) {
            if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                timeoutTimer.setBaseDuration(DurationKt.toDuration(RETRY_AIM_COOLDOWN_MS, DurationUnit.MILLISECONDS));
                timeoutTimer.reset();
            }
            return;
        }
        targetPosition = aimPoint;
        rotationHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new BlockAim(candidateStand.getPos(), aimPoint),
            new AimSettings(STAND_AIM_SPEED),
            false,
            4,
            null
        );
    }

    private boolean isCrosshairOnBrewingStandTop(BlockPos standPos) {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if (!(hitResult instanceof BlockHitResult blockHit)) {
            return false;
        }
        return Objects.equals(blockHit.getBlockPos(), standPos)
            && blockHit.getDirection() == Direction.UP
            && WorldUtils.getBlockStateOrCached(standPos).getBlock() instanceof BrewingStandBlock;
    }

    private Vec3 resolveOrRefreshStandAimPoint(BlockPos standPos) {
        if (targetPosition != null && rotationHandle != null) {
            RotationTarget activeTarget = rotationHandle.getClientInterface();
            if (activeTarget instanceof BlockAim blockAim
                && Objects.equals(blockAim.getPos(), standPos)
                && canAlchemyMacroFeature(INSTANCE, standPos, targetPosition, null, 4, null)) {
                return targetPosition;
            }
        }
        return AlchemyStandWorldScanner.findVisibleStandAimPoint(standPos);
    }

    private void aimAndOpenSelectedStand(BrewingStand selectedStand) {
        if (RotationController.INSTANCE.isRunning()) {
            return;
        }
        Vec3 visibleAim = AlchemyStandWorldScanner.findVisibleStandAimPoint(selectedStand.getPos());
        if (visibleAim == null) {
            this.abortSelectedStandAttempt();
            return;
        }
        RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new BlockAim(selectedStand.getPos(), visibleAim),
            new AimSettings(
                false,
                () -> AlchemyMacroFeature.handleBrewingStand(selectedStand),
                AlchemyMacroFeature::updateAlchemyMacroSafe
            ),
            false,
            4,
            null
        );
    }

    private void abortSelectedStandAttempt() {
        brewingStand = null;
        currentActive = false;
        timeoutTimer.setBaseDuration(DurationKt.toDuration(RETRY_AIM_COOLDOWN_MS, DurationUnit.MILLISECONDS));
        timeoutTimer.reset();
    }

    public static final void handleBrewingStand(BrewingStand expectedStand) {
        if (brewingStand == expectedStand) {
            INSTANCE.abortSelectedStandAttempt();
        }
    }

    public static final void updateAlchemyMacroSafe() {
        timeoutTimer.setBaseDuration(DurationKt.toDuration(DEFAULT_INTERACT_COOLDOWN_MS, DurationUnit.MILLISECONDS));
        timeoutTimer.reset();
        InputController.INSTANCE.rightClick();
    }

    public static boolean canAlchemyMacroFeature(
        AlchemyMacroFeature feature,
        BlockPos standPos,
        Vec3 hitPoint,
        Vec3 eyePos,
        int mask,
        Object superCallMarker
    ) {
        Vec3 resolvedEye = (mask & 4) != 0 ? MinecraftAccessor.getPlayer().getEyePosition() : eyePos;
        return AlchemyStandWorldScanner.canHitStandFromEye(standPos, hitPoint, resolvedEye);
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        if (brewingStand == null) {
            return;
        }
        if (!inventoryOpened.getInventory().getText().contains("Brewing Stand")) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            brewingStand = null;
            currentActive = false;
        } else {
            currentActive = true;
        }
        timeoutTimer.setBaseDuration(AlchemyBrewingCycleExecutor.randomScreenDelayDuration());
        timeoutTimer.reset();
    }

    @Subscribe
    public final void onStartAlt(ClientTickEvent.Start start) {
        if (this.isPaused()) {
            return;
        }
        switch (macroState) {
            case Idle -> this.transitionMacroState(MacroState.Working);
            case Working -> this.tickWorkingWorldLoop();
            case Selling -> {
            }
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String cleanMsg = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (cleanMsg.startsWith("SKILL LEVEL UP Alchemy 49")) {
            NebulaChatLogger.processTextAlternate(this.getMacroName(), "Maxed out Alchemy skill! Disabling the macro.");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
        }
    }

    @Subscribe
    public final void onInventoryUpdated(InventoryEvent.InventoryUpdated inventoryUpdated) {
        if (brewingStand == null || MinecraftAccessor.getInstance().gui.screen() == null) {
            return;
        }
        String menuTitle = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        if (menuTitle == null || !menuTitle.contains("Brewing Stand")) {
            return;
        }
        ItemStack timerStack = SkyBlockMenuHelper.INSTANCE.resolveItemStack(AlchemyBrewingCycleExecutor.TIMER_SLOT);
        if (timerStack == null) {
            return;
        }
        if (timerStack.isEmpty()) {
            brewingStand.clearBrewTimer();
            return;
        }
        try {
            float secondsRemaining = Float.parseFloat(
                NebulaRuntime.parseTextSecondary(timerStack.getHoverName().getString()).replace("s", "")
            );
            long duration = DurationKt.toDuration((long) (secondsRemaining * 1000.0F), DurationUnit.MILLISECONDS);
            if (brewingStand.getBrewEndTime().compareTo(Instant.Companion.getDISTANT_PAST()) <= 0
                || !brewingStand.isBrewingActive()) {
                brewingStand.scheduleBrewDuration(duration);
            }
            if (brewingStand.isBrewingActive()) {
                this.closeCurrentStandMenu();
            }
        } catch (NumberFormatException ex) {
            if (brewingStand != null) {
                brewingStand.clearBrewTimer();
            }
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        if (worldChangeEvent.getWorld() == null) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
        }
    }

    @Override
    public boolean onEnable() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.PRIVATE_ISLAND) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "You must be on your Private Island!");
            return false;
        }
        if (!hasNearbyBrewingStand()) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "No brewing stands found nearby!");
            return false;
        }
        return true;
    }

    private static boolean hasNearbyBrewingStand() {
        BlockPos center = BlockPos.containing(MinecraftAccessor.getPlayer().position());
        for (int dx = -INITIAL_STAND_CHECK_RADIUS; dx <= INITIAL_STAND_CHECK_RADIUS; dx++) {
            for (int dy = -INITIAL_STAND_CHECK_RADIUS; dy <= INITIAL_STAND_CHECK_RADIUS; dy++) {
                for (int dz = -INITIAL_STAND_CHECK_RADIUS; dz <= INITIAL_STAND_CHECK_RADIUS; dz++) {
                    if (MinecraftAccessor.getLevel().getBlockState(center.offset(dx, dy, dz)).is(Blocks.BREWING_STAND)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public void onFullPause() {
        this.clearRuntimeState();
    }

    @Override
    public void resetTransientState() {
        this.clearRuntimeState();
        this.transitionMacroState(MacroState.Idle);
        ACTIVE_ITEMS.clear();
    }

    @Override
    public void onDisable() {
        this.clearRuntimeState();
    }

    @Override
    public void clearRuntimeState() {
        brewingStand = null;
        currentActive = false;
        this.cancelStandRotation();
        RotationController.INSTANCE.stopTask();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
    }

    public final MacroStatsTracker.NamedEntry getBrewsStartedStat() {
        return brewsStartedStat;
    }

    public static final BrewingStand getBrewingStand() {
        return brewingStand;
    }

    public final String getText() {
        return switch (macroState) {
            case Idle -> "Idle";
            case Working -> brewingStand != null ? "Brewing" : "Searching";
            case Selling -> "Selling";
            default -> throw new NoWhenBranchMatchedException();
        };
    }

    public final boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private int getUpgradeIngredient() {
        return ((Number) upgradeIngredientDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
    }

    private boolean getAutoPickUpFinishedPotions() {
        return (Boolean) autoPickUpFinishedPotionsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private boolean getAutoPutWaterBottles() {
        return (Boolean) autoPutWaterBottlesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    private boolean getAutoPutIngredients() {
        return (Boolean) autoPutIngredientsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    @Override
    public boolean shouldReturnBack() {
        return active;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleAlchemyMacroSetting;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public List getFeatureSettings() {
        return ITEMS;
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return travelController;
    }

    public static final boolean shouldAlchemyMacroSafe() {
        return INSTANCE.getShowHud();
    }

    public static final void updateAlchemyMacroFast() {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
    }

    public static final void updateAlchemyMacroActive() {
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "Sold all potions!");
        INSTANCE.transitionMacroState(MacroState.Idle);
    }

    public static final Unit handleTradeFailureReason(TradeFailureReason tradeFailureReason) {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to sell potions!");
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    public enum MacroState {
        Idle,
        Working,
        Selling;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
