package zip.nebula.client.feature.hunting;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.farming.pest.PestVacuumController;
import zip.nebula.client.feature.hunting.hud.AntMacroHudView;
import zip.nebula.client.feature.hunting.shard.AntMacroController;
import zip.nebula.client.feature.mining.AutoDrillRefuelTask;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.misc.general.JerryHandlerFeature;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class AntMacroFeature extends MacroBase implements FeatureBase {

    public static final AntMacroFeature INSTANCE = new AntMacroFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(AntMacroFeature.class, "showHud", "getShowHud()Z", 0)
    };
    public static final Role role = Role.Premium;
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );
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
    public static final List ANT_STATS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE,
            "Ant Stats",
            null,
            (Function0) AntMacroFeature::shouldAntMacro,
            null,
            AntHudSingletons.INSTANCE.getComposableContent(),
            10,
            null
        )
    );
    public static final MacroStatsTracker.NamedEntry antsKilledStat = INSTANCE.getSessionStats().getText("Ants Killed");
    public static final MacroStatsTracker.NamedEntry queensKilledStat = INSTANCE.getSessionStats().getText("Queens Killed");
    public static final MacroStatsTracker.NamedEntry antShardsStat = INSTANCE.getSessionStats().getText("Ant Shards");
    public static final MacroStatsTracker.NamedEntry queenAntShardsStat = INSTANCE.getSessionStats().getText("Queen Ant Shards");
    public static final KeybindSetting toggleAntMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle Ant Macro",
        null,
        (Function1) boolVal -> handleAntMacro(((Boolean) boolVal).booleanValue()),
        null,
        null,
        52,
        null
    );
    public static final Regex DURATION_SECONDS_REGEX = new Regex(
        "CHARM! You charmed the (Queen Ant|Ant) and received (\\d+) \\1 Shards?!"
    );
    public static ArmorStand armorStand;
    public static ArmorStand activeArmorStand;
    public static boolean active;
    public static BlockPos targetPos;
    public static int waitingForAnts = -1;
    public static CooldownTimer cooldownTimer;
    public static final Map<ArmorStand, CooldownTimer> ENTRIES_BY_KEY = new LinkedHashMap<>();
    public static final Map<BlockPos, CooldownTimer> ACTIVE_ENTRIES_BY_KEY = new LinkedHashMap<>();
    public static final CooldownTimer timeoutTimer = new CooldownTimer(
        DurationKt.toDuration(1, DurationUnit.SECONDS)
    );

    public AntMacroFeature() {
        super("Ant Macro", HuntingModule.INSTANCE, null, 0L, 12, null);
    }

    public static final Unit handleBlockPos(BlockPos pos, String reason) {
        INSTANCE.skipOrFinishAnthill(pos, "Couldn't walk to the anthill: " + reason);
        return Unit.INSTANCE;
    }

    public static final void handleBlockPos(BlockPos pos) {
        INSTANCE.skipOrFinishAnthill(pos, "Couldn't mine the targeted anthill.");
    }

    public static final void handleBlockPosNow(BlockPos pos) {
        boolean isDripstone = Objects.equals(
            WorldUtils.getBlockStateOrCached(pos).getBlock(),
            Blocks.POINTED_DRIPSTONE
        );
        Rotation aim = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION,
            pos,
            4.5,
            null,
            false,
            false,
            false,
            false,
            false,
            false,
            false,
            null,
            2028,
            null
        );
        if (isDripstone && aim == null) {
            INSTANCE.skipOrFinishAnthill(pos, "Can't reach the anthill from the mining position.");
        }
    }

    public static final Unit handleArmorStand(ArmorStand stand, String reason) {
        INSTANCE.skipAntTemporarily(stand, "Couldn't reach the Ant: " + reason);
        return Unit.INSTANCE;
    }

    public static final Sequence collectSequence(ArmorStand stand, LocalPlayer player, double radius) {
        return SequencesKt.mapNotNull(
            CollectionsKt.asSequence(RangesKt.until(0, 24)),
            (Function1) idx -> resolvePosition(stand, radius, player, KotlinReflectBridge.unboxInt(idx))
        );
    }

    public static final Vec3 resolvePosition(ArmorStand stand, double radius, LocalPlayer player, int idx) {
        return AntMacroController.sampleVacuumRingPoint(stand, radius, player, idx);
    }

    public static final Vec3 resolvePosition(BlockPos pos) {
        return PathGeometryHelper.findGroundBelowDefault(
            PathGeometryHelper.INSTANCE,
            WorldUtils.topCenterOf(pos),
            0,
            2,
            null
        );
    }

    public static final boolean collectLocalPlayer(
        LocalPlayer player,
        ArmorStand stand,
        double radius,
        Vec3 pos
    ) {
        return AntMacroController.isValidVacuumStandPoint(player, stand, radius, pos);
    }

    public static final boolean collectBlockPos(BlockPos pos, LocalPlayer player, Vec3 standPos) {
        return AntMacroController.canSeeAnthillFrom(pos, player, standPos);
    }

    public static final boolean canArmorStand(ArmorStand stand) {
        return AntMacroController.isAntOrQueenStand(stand);
    }

    public static final boolean canEntry(Entry<?, CooldownTimer> entry) {
        return CooldownTimer.hasElapsedWithDefaults(entry.getValue(), false, 1, null);
    }

    public static final boolean canEntryNow(Entry<ArmorStand, CooldownTimer> entry) {
        return CooldownTimer.hasElapsedWithDefaults(entry.getValue(), false, 1, null)
            || !MobHeadTextureUtil.matchesEntityAlt((Entity) entry.getKey());
    }

    public static final boolean dispatchHandlerCallback(Function1 callback, Object arg) {
        return (Boolean) callback.invoke(arg);
    }

    public static final boolean dispatchHandlerCallbackNow(Function1 callback, Object arg) {
        return (Boolean) callback.invoke(arg);
    }

    public static final Unit handleAntMacro(boolean enabled) {
        if (enabled) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final boolean shouldAntMacro() {
        return INSTANCE.getShowHud();
    }

    public static final void updateAntMacroDirect() {
        INSTANCE.markAnthillMined();
    }

    public final String getText() {
        String fearStatus = PrimalFearHandlerFeature.INSTANCE.getFightingPrimal();
        if (fearStatus != null) {
            return fearStatus;
        }
        String jerryStatus = JerryHandlerFeature.INSTANCE.getKillingJerry();
        if (jerryStatus != null) {
            return jerryStatus;
        }
        if (AutoDrillRefuelTask.INSTANCE.isRunning()) {
            return "Refueling";
        }
        return AntMacroController.resolveMacroStatusText(
            this,
            cooldownTimer,
            activeArmorStand,
            armorStand,
            active,
            waitingForAnts,
            targetPos
        );
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            this.clearRuntimeState();
            return;
        }
        if (AutoDrillRefuelTask.INSTANCE.isRunning()) {
            return;
        }
        String screenTitle = AntMacroController.readCurrentScreenTitle();
        if (Objects.equals(screenTitle, "Ant")) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            this.clearRuntimeState();
            return;
        }
        if (MinecraftAccessor.getInstance().gui.screen() != null || InventoryTaskManager.INSTANCE.isRunning()) {
            this.clearRuntimeState();
            return;
        }
        AntMacroController.tickActiveAntCheck(this, player);
        ENTRIES_BY_KEY.entrySet().removeIf(AntMacroFeature::canEntryNow);
        ACTIVE_ENTRIES_BY_KEY.entrySet().removeIf(AntMacroFeature::canEntry);
        AntMacroController.validateProtectedQueen(player);
        List<ArmorStand> allAnts = AntMacroController.collectActiveAntStands();
        AntMacroController.reconcileProtectedQueenGuards(this, allAnts);
        this.tickTargetSelectionAndAction(player, allAnts);
    }

    private void tickTargetSelectionAndAction(LocalPlayer player, List<ArmorStand> allAnts) {
        List<ArmorStand> eligible = AntMacroController.filterEligibleTargets(
            allAnts,
            player,
            activeArmorStand,
            ENTRIES_BY_KEY
        );
        ArmorStand chosen = AntMacroController.findCloserVisibleOverride(eligible, player, armorStand);
        if (chosen == null) {
            chosen = armorStand != null
                ? armorStand
                : AntMacroController.selectClusteredAntTarget(eligible, allAnts, player);
        }
        if (chosen != null) {
            if (!Objects.equals(armorStand, chosen)) {
                this.stopAllControllers();
                targetPos = null;
                cooldownTimer = null;
                armorStand = chosen;
            }
            this.engageAntWithVacuum(player, chosen);
            return;
        }
        this.tickNoEligibleAntState(player, allAnts);
    }

    private void engageAntWithVacuum(LocalPlayer player, ArmorStand targetAnt) {
        Integer vacuumSlot = PestVacuumController.INSTANCE.getINFINIVACUUM();
        if (vacuumSlot == null) {
            this.failWithError("You don't have any vacuum in the hotbar!");
            return;
        }
        int slot = vacuumSlot.intValue();
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, slot, this.getMacroName(), null, 4, null);
        if (player.getInventory().getSelectedSlot() != slot || HotbarSwapManager.INSTANCE.isState()) {
            this.stopAllControllers();
            return;
        }
        AntMacroController.tickVacuumingAnt(this, player, targetAnt, slot);
    }

    private void tickNoEligibleAntState(LocalPlayer player, List<ArmorStand> allAnts) {
        if (activeArmorStand != null || AntMacroController.hasAnyAntInRange(allAnts, player)) {
            this.stopAllControllers();
            return;
        }
        if (cooldownTimer != null) {
            if (AntMacroController.isServerExperiencingLag()) {
                cooldownTimer.reset();
                return;
            }
            if (CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
                this.failWithError("No Ant spawned within 15 seconds of breaking the anthill.");
            }
            return;
        }
        if (PrimalFearHandlerFeature.INSTANCE.shouldFearHandlerNow()) {
            PrimalFearHandlerFeature.INSTANCE.updateFearHandlerDirect();
            return;
        }
        if (JerryHandlerFeature.INSTANCE.shouldJerryHandlerNow()) {
            JerryHandlerFeature.INSTANCE.updateJerryHandlerNow();
            return;
        }
        if (waitingForAnts == -1) {
            this.stopAllControllers();
            return;
        }
        this.tickAnthillMining(player);
    }

    private void tickAnthillMining(LocalPlayer player) {
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
        if (waitingForAnts < 0 || waitingForAnts >= 9 || player.getInventory().getItem(waitingForAnts).isEmpty()) {
            this.failWithError("The mining tool is no longer in the hotbar.");
            return;
        }
        if (targetPos == null && !this.selectNextAnthill(player)) {
            return;
        }
        if (targetPos != null) {
            this.mineOrApproachAnthill(player, targetPos);
        }
    }

    private boolean selectNextAnthill(LocalPlayer player) {
        if (!ACTIVE_ENTRIES_BY_KEY.isEmpty()
            && !CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
            return false;
        }
        timeoutTimer.reset();
        List<BlockPos> anthills = AntMacroController.scanNearbyAnthills(player.position(), 32.0);
        if (anthills.isEmpty()) {
            if (ACTIVE_ENTRIES_BY_KEY.isEmpty()) {
                this.failWithError("No pointed anthill found within 32 blocks.");
            }
            return false;
        }
        targetPos = AntMacroController.findClosestUnskippedAnthill(
            anthills,
            player.position(),
            ACTIVE_ENTRIES_BY_KEY
        );
        return targetPos != null;
    }

    private void mineOrApproachAnthill(LocalPlayer player, BlockPos anthillPos) {
        if (!MinecraftAccessor.getLevel().isLoaded(anthillPos)) {
            this.skipOrFinishAnthill(anthillPos, "The targeted anthill is no longer loaded.");
            return;
        }
        if (!Objects.equals(WorldUtils.getBlockStateOrCached(anthillPos).getBlock(), Blocks.POINTED_DRIPSTONE)) {
            this.markAnthillMined();
            return;
        }
        HotbarSlotStack.invokeWithDefaults(
            HotbarSlotStack.INSTANCE,
            waitingForAnts,
            this.getMacroName(),
            null,
            4,
            null
        );
        if (player.getInventory().getSelectedSlot() != waitingForAnts || HotbarSwapManager.INSTANCE.isState()) {
            this.stopAllControllers();
            return;
        }
        if (!AntMacroController.hasBreakingPowerSix(player.getInventory().getItem(waitingForAnts))) {
            this.failWithError("The mining tool is no longer in the hotbar.");
            return;
        }
        if (SkyBlockItemUtils.resolveText(player.getInventory().getSelectedItem()).contains("DRILL")
            && AutoDrillRefuelTask.INSTANCE.canHandleCount(0)) {
            this.startDrillRefuel();
            return;
        }
        if (!BlockMiningController.INSTANCE.isRunning()) {
            AntMacroController.dispatchMineOrWalk(this, player, anthillPos);
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String message = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (!this.isPaused()) {
            AntMacroController.recordCharmChat(message);
        }
        if (message.startsWith("You need a tool with a Breaking Power of")) {
            this.failWithError(message);
            return;
        }
        if (!this.isPaused()
            && message.startsWith("The Ants are protecting their Queen! You'll have to kill them first!")
            && armorStand != null
            && AntMacroController.matchesSkullTexture(armorStand, AntMacroController.QUEEN_ANT_TEXTURE_HASH)) {
            activeArmorStand = armorStand;
            this.clearRuntimeState();
        }
        if (!this.isPaused() && !AutoDrillRefuelTask.INSTANCE.isRunning()) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            boolean holdingMiningSlot = player != null
                && player.getInventory().getSelectedSlot() == waitingForAnts;
            if (holdingMiningSlot
                && SkyBlockItemUtils.resolveText(player.getInventory().getSelectedItem()).contains("DRILL")
                && AutoDrillRefuelTask.INSTANCE.canHandleLabel(message)) {
                this.startDrillRefuel();
            }
        }
    }

    public final void skipAntTemporarily(ArmorStand stand, String reason) {
        ENTRIES_BY_KEY.put(stand, new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS)));
        this.clearRuntimeState();
        NebulaChatLogger.logText(this.getMacroName(), reason + " Skipping it for 10 seconds.");
    }

    public final void skipOrFinishAnthill(BlockPos pos, String reason) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level != null
            && level.isLoaded(pos)
            && !Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.POINTED_DRIPSTONE)) {
            this.markAnthillMined();
            return;
        }
        ACTIVE_ENTRIES_BY_KEY.put(pos, new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS)));
        targetPos = null;
        this.stopAllControllers();
        HotbarSlotStack.INSTANCE.applyText(this.getMacroName());
        NebulaChatLogger.logText(this.getMacroName(), reason + " Skipping it for 10 seconds.");
    }

    private void markAnthillMined() {
        targetPos = null;
        cooldownTimer = new CooldownTimer(DurationKt.toDuration(15, DurationUnit.SECONDS));
        this.stopAllControllers();
        HotbarSlotStack.INSTANCE.applyText(this.getMacroName());
    }

    private void startDrillRefuel() {
        this.stopAllControllers();
        HotbarSlotStack.INSTANCE.applyText(this.getMacroName());
        if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
            this.failWithError("The drill is out of fuel. A Booster Cookie is required to refuel using the Bazaar.");
            return;
        }
        AutoDrillRefuelTask.INSTANCE.executeNativeUnit(
            Unit.INSTANCE,
            new AutoDrillRefuelTask.Settings("", true, waitingForAnts)
        );
    }

    public final void stopAllControllers() {
        active = false;
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
        BlockMiningController.INSTANCE.stopIfRunning();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopIfRunning();
        MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyUse);
    }

    private void failWithError(String reason) {
        NebulaChatLogger.processTextSecondary(this.getMacroName(), reason);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
    }

    @Override
    public boolean onEnable() {
        if (MinecraftAccessor.getPlayer() == null) {
            return false;
        }
        if (!Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Ant's Cave")) {
            NebulaChatLogger.processTextSecondary(
                this.getMacroName(),
                "You must be in the Ant's Cave to use this macro!"
            );
            return false;
        }
        if (PestVacuumController.INSTANCE.getINFINIVACUUM() == null) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "You don't have any vacuum in the hotbar!");
            return false;
        }
        Integer toolSlot = AntMacroController.findBreakingPowerSixSlot();
        waitingForAnts = toolSlot != null ? toolSlot.intValue() : -1;
        if (waitingForAnts == -1) {
            NebulaChatLogger.processText(
                this.getMacroName(),
                "No mining tool with Breaking Power 6 or higher in the hotbar, so the anthill won't be mined."
            );
        }
        this.clearRuntimeState();
        activeArmorStand = null;
        targetPos = null;
        cooldownTimer = null;
        ENTRIES_BY_KEY.clear();
        ACTIVE_ENTRIES_BY_KEY.clear();
        AutoDrillRefuelTask.INSTANCE.stopTask();
        return true;
    }

    @Override
    public void onFullPause() {
        this.clearRuntimeState();
    }

    @Override
    public void onDisable() {
        this.clearRuntimeState();
        activeArmorStand = null;
        targetPos = null;
        cooldownTimer = null;
        waitingForAnts = -1;
        ENTRIES_BY_KEY.clear();
        ACTIVE_ENTRIES_BY_KEY.clear();
        AutoDrillRefuelTask.INSTANCE.stopTask();
    }

    @Override
    public void clearRuntimeState() {
        armorStand = null;
        ClientLevel level = MinecraftAccessor.getLevel();
        boolean brokenAnthill = targetPos != null
            && level != null
            && level.isLoaded(targetPos)
            && !Objects.equals(WorldUtils.getBlockStateOrCached(targetPos).getBlock(), Blocks.POINTED_DRIPSTONE);
        if (brokenAnthill) {
            this.markAnthillMined();
        } else {
            this.stopAllControllers();
        }
        HotbarSlotStack.INSTANCE.applyText(this.getMacroName());
    }

    public final MacroStatsTracker.NamedEntry getAntsKilledStat() {
        return antsKilledStat;
    }

    public final MacroStatsTracker.NamedEntry getQueensKilledStat() {
        return queensKilledStat;
    }

    public final MacroStatsTracker.NamedEntry getAntShardsStat() {
        return antShardsStat;
    }

    public final MacroStatsTracker.NamedEntry getQueenAntShardsStat() {
        return queenAntShardsStat;
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleAntMacroSetting;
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
        return ANT_STATS;
    }

    public static final class ArmorStandFilter implements Function1 {

        public static final ArmorStandFilter INSTANCE = new ArmorStandFilter();

        public final Boolean canStandFilter(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canStandFilter(obj);
        }
    }

    public static final class AntHudSingletons {

        public static final AntHudSingletons INSTANCE = new AntHudSingletons();
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
            -1147062408,
            false,
            (Function2) (composer, number) -> renderAntHud(
                (Composer) composer,
                ((Number) number).intValue()
            )
        );

        public static final Unit renderAntHud(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                AntMacroHudView.renderAntMacro(composer, 0);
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
