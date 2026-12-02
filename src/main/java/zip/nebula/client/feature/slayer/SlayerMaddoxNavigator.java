package zip.nebula.client.feature.slayer;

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
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeTriggerEvent;
import zip.nebula.client.event.FailsafeEvents.WarpOutFailsafeEvent;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.feature.slayer.core.MaddoxSettings;
import zip.nebula.client.feature.slayer.core.MaddoxTarget;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.core.SlayerQuestStage;
import zip.nebula.client.feature.slayer.core.SlayerTierFormatter;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class SlayerMaddoxNavigator extends SubTaskBase {
    private static final String LOG_TAG = "Maddox";
    private static final int SKYBLOCK_MENU_HOTBAR_SLOT = 8;
    private static final int ONGOING_QUEST_SLOT = 34;
    private static final int CONFIRM_MENU_SLOT = 11;
    private static final BlockPos RIFT_MADDOX_POS = new BlockPos(204, 77, 45);
    private static final BlockPos HUB_MADDOX_POS = new BlockPos(-84, 67, -131);
    private static final Vec3 RIFT_MADDOX_LOOK = new Vec3(204.5, 78.5, 45.0);
    private static final Vec3 HUB_MADDOX_LOOK = new Vec3(-83.5, 69.5, -129.5);

    public static final SlayerMaddoxNavigator INSTANCE = new SlayerMaddoxNavigator();
    public static MaddoxTarget maddoxTarget;
    public static MaddoxSettings maddoxSettings;
    public static boolean active;
    public static boolean secondaryActive;
    public static boolean altActive;
    public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(8, DurationUnit.SECONDS));
    public static boolean fallbackActive;
    public static int count;
    public static boolean extraActive;
    public static SkyBlockProfileTracker.Stage entry = SkyBlockProfileTracker.Stage.UNKNOWN;
    public static final CooldownTimer ALT_TIMEOUT_DURATION = new CooldownTimer(
        DurationKt.toDuration(400, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(100, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
        null
    );
    public static boolean enabled = true;
    public static NoneKind secondaryEntry = NoneKind.None;
    public static String TEXT = "";
    public static int secondaryCount = -1;
    public static ItemStack itemStack;
    public static Boolean flag;
    public static Function0 callback;
    public static final CooldownTimer SECONDARY_TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));

    @Override
    public void startTask(Object target, Object settings) {
        this.startMaddoxNavigation((MaddoxTarget) target, (MaddoxSettings) settings);
    }

    @Override
    public void stopTask() {
        this.setRunning(false);
        maddoxTarget = null;
        maddoxSettings = null;
        active = false;
        secondaryActive = false;
        altActive = false;
        fallbackActive = false;
        count = 0;
        extraActive = false;
        entry = SkyBlockProfileTracker.Stage.UNKNOWN;
        enabled = true;
        secondaryEntry = NoneKind.None;
        TEXT = "";
        secondaryCount = -1;
        itemStack = null;
        flag = null;
        callback = null;
        super.stopTask();
    }

    @Override
    public List getActiveListeners() {
        return super.getActiveListeners();
    }

    public MaddoxTarget getMaddoxTarget() {
        return maddoxTarget;
    }

    public static boolean applyWithDefaults(SlayerMaddoxNavigator navigator, SlayerBossType slayerType, int mask, Object marker) {
        if ((mask & 1) != 0) {
            SlayerBossType targetType = maddoxTarget != null ? maddoxTarget.getSlayerType() : null;
            slayerType = targetType != null ? targetType : SlayerQuestTracker.INSTANCE.getRevenantHorror();
        }
        return navigator.shouldAatroxBadphone(slayerType);
    }

    public boolean shouldAatroxBadphone(SlayerBossType slayerBossType) {
        if (slayerBossType == SlayerBossType.RiftstalkerBloodfiend) {
            return !this.hasItemInInventory("AATROX_BADPHONE");
        }
        return !this.hasItemInInventory("Batphone") && !this.hasItemInInventory("Abiphone");
    }

    public void updateMaddoxTarget(MaddoxTarget target, MaddoxSettings settings) {
        if (!this.isRunning()) {
            this.startMaddoxNavigation(target, settings);
        } else {
            maddoxSettings = settings;
        }
    }

    public void startMaddoxNavigation(MaddoxTarget target, MaddoxSettings settings) {
        this.stopTask();
        SlayerQuestTracker.INSTANCE.updateAltInstant();
        maddoxSettings = settings;
        maddoxTarget = target;
        this.setRunning(true);
        NebulaChatLogger.processText(LOG_TAG, "Starting " + target.getSlayerType().getLabel() + " " + target.getTier());
        if (target.getSlayerType() == SlayerBossType.RiftstalkerBloodfiend) {
            this.startVampireMaddoxNavigation(settings);
            return;
        }
        this.startOverworldMaddoxNavigation(settings);
    }

    private void startVampireMaddoxNavigation(MaddoxSettings settings) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT) {
            this.setMaddox("Vampire Slayer quests must be started in the Rift.");
            return;
        }
        Integer badphoneSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[]{"AATROX_BADPHONE"});
        if (settings.isForceManual() || applyWithDefaults(this, null, 1, null)) {
            this.beginWalkToRiftMaddox();
        } else if (badphoneSlot != null) {
            this.equipAndUsePhoneSlot(badphoneSlot);
        } else {
            this.beginMovePhoneFromInventory("AATROX_BADPHONE");
        }
    }

    private void startOverworldMaddoxNavigation(MaddoxSettings settings) {
        if (settings.isForceManual() || applyWithDefaults(this, null, 1, null)) {
            this.beginWalkToHubMaddox();
            return;
        }
        Integer batphoneSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[]{"Batphone"});
        Integer abiphoneSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[]{"Abiphone"});
        if (batphoneSlot != null) {
            fallbackActive = true;
            this.equipAndUsePhoneSlot(batphoneSlot);
        } else if (SkyBlockProfileTracker.INSTANCE.isExtendedActive() && this.hasItemInInventory("Abiphone")) {
            NebulaChatLogger.valueWithDefaults("/call maddox", false, 2, null);
            altActive = true;
            TIMEOUT_DURATION.reset();
        } else if (abiphoneSlot != null) {
            this.equipAndUsePhoneSlot(abiphoneSlot);
        } else if (this.hasItemInInventory("Batphone")) {
            fallbackActive = true;
            this.beginMovePhoneFromInventory("Batphone");
        } else {
            this.beginMovePhoneFromInventory("Abiphone");
        }
    }

    public void setMaddox(String errorMessage) {
        NebulaChatLogger.processTextSecondary(LOG_TAG, errorMessage);
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        this.restoreItemThenRun(() -> resolveMaddoxSettings(errorMessage));
    }

    private void restoreItemThenRun(Function0 action) {
        if (itemStack == null) {
            action.invoke();
            return;
        }
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        altActive = false;
        active = false;
        secondaryActive = false;
        callback = action;
        secondaryEntry = NoneKind.Restore;
        SECONDARY_TIMEOUT_DURATION.reset();
    }

    private void beginMovePhoneFromInventory(String phoneId) {
        TEXT = phoneId;
        secondaryEntry = NoneKind.Move;
        SECONDARY_TIMEOUT_DURATION.reset();
    }

    private void beginWalkToHubMaddox() {
        entry = SkyBlockProfileTracker.INSTANCE.getEntry();
        active = true;
        if (entry != SkyBlockProfileTracker.Stage.HUB) {
            NebulaChatLogger.valueWithDefaults("/hub", false, 2, null);
        }
        altActive = false;
        NebulaChatLogger.processText(LOG_TAG, "Pathfinding to Maddox.");
    }

    private void beginWalkToRiftMaddox() {
        active = true;
        altActive = false;
        NebulaChatLogger.processText(LOG_TAG, "Pathfinding to Maddox.");
    }

    private void equipAndUsePhoneSlot(int slot) {
        MaddoxTarget capturedTarget = maddoxTarget;
        HotbarSwapManager.invokeWithDefaults(
            HotbarSwapManager.INSTANCE,
            slot,
            false,
            () -> resolveMaddoxTarget(capturedTarget),
            2,
            null
        );
        altActive = true;
        TIMEOUT_DURATION.reset();
    }

    @Subscribe
    public final void onFailsafeTriggerEvent(FailsafeTriggerEvent failsafeTriggerEvent) {
        if (active && StringsKt.equals(failsafeTriggerEvent.getDetector().getFailsafeName(), "Teleport", true)) {
            failsafeTriggerEvent.cancel();
        }
    }

    @Subscribe(priority = 100)
    public final void onWarpOutFailsafeEvent(WarpOutFailsafeEvent warpOutFailsafeEvent) {
        if (active) {
            warpOutFailsafeEvent.cancel();
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (!this.isRunning() || secondaryEntry != NoneKind.None) {
            return;
        }
        String parsed = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (parsed.contains("You have not added this Contact to your Abiphone!")) {
            if (isVampireTarget()) {
                this.setMaddox("Unexpected Abiphone response while starting Vampire Slayer.");
                return;
            }
            this.beginWalkToHubMaddox();
        }
        if (StringsKt.contains(StringsKt.trim(parsed).toString(), "SLAYER QUEST COMPLETE!", true)) {
            secondaryActive = true;
        }
    }

    @Subscribe
    public final void onExtendedVariant(PlayerInteractionEvent.ExtendedVariant extendedVariant) {
        if (this.isRunning() && secondaryEntry == NoneKind.None) {
            SlayerQuestTracker.INSTANCE.updateAltInstant();
            this.restoreItemThenRun(SlayerMaddoxNavigator::resolveMaddoxTarget);
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!this.isRunning()) {
            return;
        }
        switch (secondaryEntry) {
            case None -> this.tickMainNavigationState();
            case Move -> this.tickMovePhoneToHotbar();
            case Moving -> {
                if (flag != null) {
                    this.onPhoneMoveFinished(flag);
                }
            }
            case Restore -> this.tickRestorePreviousHotbarItem();
            case Restoring -> {
                if (flag != null) {
                    this.onHotbarRestoreFinished(flag);
                }
            }
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    private void tickMainNavigationState() {
        if (altActive && CooldownTimer.hasElapsedWithDefaults(TIMEOUT_DURATION, false, 1, null)) {
            this.handleGuiWaitTimeout();
            return;
        }
        if (!CooldownTimer.hasElapsedWithDefaults(ALT_TIMEOUT_DURATION, false, 1, null)) {
            return;
        }
        if (secondaryActive) {
            InputController.INSTANCE.leftClick();
            ALT_TIMEOUT_DURATION.reset();
            secondaryActive = false;
            return;
        }
        if (active) {
            this.tickWalkToMaddoxNpc();
            return;
        }
        this.tickOpenMenuInteraction();
    }

    private void handleGuiWaitTimeout() {
        if (extraActive && count < 1) {
            count++;
            NebulaChatLogger.processTextPrimary(LOG_TAG, "Timed out waiting for Maddox GUI, walking to Maddox again.");
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            altActive = false;
            active = true;
            return;
        }
        if (fallbackActive && count < 1) {
            Integer batphoneSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[]{"Batphone"});
            if (batphoneSlot != null) {
                count++;
                NebulaChatLogger.processTextPrimary(LOG_TAG, "Timed out waiting for Maddox GUI, retrying Batphone again.");
                SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                this.equipAndUsePhoneSlot(batphoneSlot);
                return;
            }
            this.setMaddox("Timed out waiting for Maddox GUI and could not retry Batphone.");
            return;
        }
        this.setMaddox("Timed out waiting for Maddox GUI.");
    }

    private void tickWalkToMaddoxNpc() {
        boolean vampire = isVampireTarget();
        SkyBlockProfileTracker.Stage expectedStage = vampire ? SkyBlockProfileTracker.Stage.THE_RIFT : SkyBlockProfileTracker.Stage.HUB;
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != expectedStage) {
            if (vampire) {
                this.setMaddox("Vampire Slayer quests must be started in the Rift.");
            }
            return;
        }
        if (!PathfindingMapCache.INSTANCE.isActive()) {
            return;
        }
        BlockPos goalPos = vampire ? RIFT_MADDOX_POS : HUB_MADDOX_POS;
        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(goalPos);
        Vec3 lookVec = vampire ? RIFT_MADDOX_LOOK : HUB_MADDOX_LOOK;
        double tolerance = vampire ? 2.0 : 1.5;
        WalkSettings walkSettings = new WalkSettings(null, false, null, false, false, false, null, null, false, 0.0, null, 2031, null);
        Function1 failHandler = vampire ? str -> resolvePathfindMaddox((String) str) : null;
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            null,
            new PathfindingEngine.Settings(SlayerMaddoxNavigator::updateAltTimeout, failHandler, tolerance, lookVec, walkSettings),
            null,
            10,
            null
        );
    }

    private void tickOpenMenuInteraction() {
        String rawTitle = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        if (rawTitle == null) {
            return;
        }
        String menuTitle = NebulaRuntime.parseTextSecondary(rawTitle);
        if (menuTitle == null) {
            return;
        }
        if (enabled) {
            ALT_TIMEOUT_DURATION.reset();
            enabled = false;
            return;
        }
        if (menuTitle.contains("Abiphone")) {
            this.handleAbiphoneMenu();
            return;
        }
        if (Objects.equals(menuTitle, "Slayer")) {
            this.handleSlayerMainMenu();
            return;
        }
        SlayerBossType bossType = maddoxTarget != null ? maddoxTarget.getSlayerType() : null;
        String bossLabel = bossType != null ? bossType.getLabel() : null;
        if (Objects.equals(menuTitle, bossLabel)) {
            this.handleBossTierMenu();
        } else if (Objects.equals(menuTitle, "Confirm")) {
            SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, CONFIRM_MENU_SLOT, ClickAction.PRIMARY, null, 4, null);
            ALT_TIMEOUT_DURATION.reset();
        }
    }

    private void handleAbiphoneMenu() {
        if (isVampireTarget()) {
            this.setMaddox("Unexpected Abiphone menu while starting Vampire Slayer.");
            return;
        }
        List<ItemStack> items = SkyBlockMenuHelper.INSTANCE.getItems();
        if (items == null) {
            return;
        }
        int maddoxSlot = findSlotContaining(items, "Maddox", false);
        if (maddoxSlot == -1) {
            this.beginWalkToHubMaddox();
            return;
        }
        SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, maddoxSlot, ClickAction.PRIMARY, null, 4, null);
        ALT_TIMEOUT_DURATION.reset();
        altActive = true;
        TIMEOUT_DURATION.reset();
    }

    private void handleSlayerMainMenu() {
        altActive = false;
        SlayerBossType bossType = maddoxTarget != null ? maddoxTarget.getSlayerType() : null;
        if (bossType == null) {
            this.setMaddox("Target is null.");
            return;
        }
        List<ItemStack> items = SkyBlockMenuHelper.INSTANCE.getItems();
        if (items == null) {
            return;
        }
        int completeSlot = findSlotContaining(items, "Slayer Quest Complete!", false);
        if (completeSlot != -1) {
            SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, completeSlot, ClickAction.PRIMARY, null, 4, null);
            ALT_TIMEOUT_DURATION.reset();
            return;
        }
        if (this.checkAlreadyActiveQuest(items, bossType)) {
            return;
        }
        int bossSlot = findBossOrCompleteSlot(items, bossType.getLabel());
        if (bossSlot == -1) {
            this.setMaddox("Could not find " + bossType.getLabel() + " in the Slayer menu!");
            return;
        }
        SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, bossSlot, ClickAction.PRIMARY, null, 4, null);
        ALT_TIMEOUT_DURATION.reset();
    }

    private boolean checkAlreadyActiveQuest(List<ItemStack> items, SlayerBossType bossType) {
        ItemStack ongoingStack = CollectionsKt.getOrNull(items, ONGOING_QUEST_SLOT);
        if (ongoingStack == null || !NebulaRuntime.parseTextSecondary(ongoingStack.getHoverName().getString()).contains("Ongoing Slayer Quest")) {
            return false;
        }
        String expectedQuestLabel = bossType.getLabel() + " " + SlayerTierFormatter.resolveCaseYield(maddoxTarget.getTier());
        for (Object item : SkyBlockItemUtils.resolveItems(ongoingStack)) {
            String loreLine = (String) item;
            if (NebulaRuntime.parseTextSecondary(loreLine).contains(expectedQuestLabel)) {
                NebulaChatLogger.processText(LOG_TAG, "Active " + expectedQuestLabel + " quest detected, skipping.");
                SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                SlayerQuestTracker.INSTANCE.updateAltInstant();
                if (SlayerQuestTracker.INSTANCE.getUiState() == SlayerQuestStage.None) {
                    SlayerQuestTracker.INSTANCE.matchesSlayerQuestLine(SlayerQuestStage.Started, "maddox menu");
                }
                this.restoreItemThenRun(SlayerMaddoxNavigator::resolveMaddoxSettings);
                return true;
            }
        }
        return false;
    }

    private void handleBossTierMenu() {
        SlayerBossType bossType = maddoxTarget != null ? maddoxTarget.getSlayerType() : null;
        if (bossType == null) {
            this.setMaddox("Target is null.");
            return;
        }
        String tierLabel = bossType.getLabel() + " " + SlayerTierFormatter.resolveCaseYield(maddoxTarget.getTier());
        Integer slot = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(new String[]{tierLabel});
        if (slot != null) {
            SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, slot, ClickAction.PRIMARY, null, 4, null);
            ALT_TIMEOUT_DURATION.reset();
            return;
        }
        this.setMaddox("Could not find " + bossType.getLabel() + " " + maddoxTarget.getTier() + " in the tier selection menu!");
    }

    private void tickMovePhoneToHotbar() {
        if (MinecraftAccessor.getInstance().gui.screen() != null
            && !CooldownTimer.hasElapsedWithDefaults(SECONDARY_TIMEOUT_DURATION, false, 1, null)) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || player.getInventory() == null) {
            return;
        }
        Inventory inventory = player.getInventory();
        secondaryCount = selectTemporaryHotbarSlot(inventory);
        ItemStack existing = inventory.getItem(secondaryCount);
        itemStack = existing.isEmpty() ? null : existing.copy();
        this.submitInventoryContract(new InventoryTaskManager.Contract.ById(new String[]{TEXT}), NoneKind.Moving);
    }

    private static int selectTemporaryHotbarSlot(Inventory inventory) {
        int selected = inventory.getSelectedSlot();
        if (selected != SKYBLOCK_MENU_HOTBAR_SLOT) {
            return selected;
        }
        for (int i = 0; i <= 7; i++) {
            if (inventory.getItem(i).isEmpty()) {
                return i;
            }
        }
        return 0;
    }

    private void onPhoneMoveFinished(boolean moved) {
        secondaryEntry = NoneKind.None;
        if (moved) {
            this.equipAndUsePhoneSlot(secondaryCount);
        } else if (isVampireTarget()) {
            this.beginWalkToRiftMaddox();
        } else {
            this.beginWalkToHubMaddox();
        }
    }

    private void tickRestorePreviousHotbarItem() {
        if (MinecraftAccessor.getInstance().gui.screen() != null
            && !CooldownTimer.hasElapsedWithDefaults(SECONDARY_TIMEOUT_DURATION, false, 1, null)) {
            return;
        }
        ItemStack savedStack = itemStack;
        String itemId = SkyBlockItemUtils.resolveTextSecondary(savedStack);
        InventoryTaskManager.Contract.ActionEntry matcher = new InventoryTaskManager.Contract.ActionEntry(
            stack -> matchesText(itemId, savedStack, (ItemStack) stack)
        );
        this.submitInventoryContract(matcher, NoneKind.Restoring);
    }

    private void onHotbarRestoreFinished(boolean restored) {
        if (!restored) {
            String hover = NebulaRuntime.parseTextSecondary(itemStack.getHoverName().getString());
            NebulaChatLogger.processTextPrimary(LOG_TAG, "Couldn't put the " + hover + " back in hotbar slot " + (secondaryCount + 1) + ".");
        }
        if (callback != null) {
            callback.invoke();
        }
    }

    private void submitInventoryContract(InventoryTaskManager.Contract contract, NoneKind nextState) {
        MaddoxTarget capturedTarget = maddoxTarget;
        flag = null;
        secondaryEntry = nextState;
        InventoryTaskManager.invokeWithDefaults(
            InventoryTaskManager.INSTANCE,
            contract,
            secondaryCount,
            0,
            false,
            boolVal -> resolveMaddoxTarget(capturedTarget, nextState, (Boolean) boolVal),
            12,
            null
        );
    }

    private boolean hasItemInInventory(String itemQuery) {
        Iterable<ItemStack> stacks = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
        if (stacks instanceof Collection<?> col && col.isEmpty()) {
            return false;
        }
        for (ItemStack stack : stacks) {
            if (StringsKt.contains(SkyBlockItemUtils.resolveText(stack), itemQuery, true)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isVampireTarget() {
        return (maddoxTarget != null ? maddoxTarget.getSlayerType() : null) == SlayerBossType.RiftstalkerBloodfiend;
    }

    private static int findSlotContaining(List<ItemStack> items, String substring, boolean ignoreCase) {
        for (int i = 0; i < items.size(); i++) {
            String name = NebulaRuntime.parseTextSecondary(items.get(i).getHoverName().getString());
            if (StringsKt.contains(name, substring, ignoreCase)) {
                return i;
            }
        }
        return -1;
    }

    private static int findBossOrCompleteSlot(List<ItemStack> items, String bossLabel) {
        for (int i = 0; i < items.size(); i++) {
            String name = NebulaRuntime.parseTextSecondary(items.get(i).getHoverName().getString());
            if (name.contains(bossLabel) || StringsKt.equals(name, "Slayer Quest Complete!", true)) {
                return i;
            }
        }
        return -1;
    }

    public static final Unit resolvePathfindMaddox(String reason) {
        INSTANCE.setMaddox("Could not pathfind to Maddox: " + reason);
        return Unit.INSTANCE;
    }

    public static final void updateAltTimeout() {
        InputController.INSTANCE.leftClick();
        ALT_TIMEOUT_DURATION.reset();
        active = false;
        extraActive = true;
        altActive = true;
        TIMEOUT_DURATION.reset();
    }

    public static final Unit resolveMaddoxTarget(MaddoxTarget expectedTarget, NoneKind expectedState, boolean result) {
        if (maddoxTarget == expectedTarget && secondaryEntry == expectedState) {
            flag = result;
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveMaddoxTarget(MaddoxTarget expectedTarget) {
        if (INSTANCE.isRunning() && maddoxTarget == expectedTarget) {
            InputController.INSTANCE.rightClick();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveMaddoxSettings() {
        if (maddoxSettings != null && maddoxSettings.getCallback() != null) {
            maddoxSettings.getCallback().run();
        }
        INSTANCE.stopTask();
        return Unit.INSTANCE;
    }

    public static final Unit resolveMaddoxTarget() {
        if (!isVampireTarget() && entry != SkyBlockProfileTracker.INSTANCE.getEntry() && entry != SkyBlockProfileTracker.Stage.UNKNOWN) {
            NebulaChatLogger.valueWithDefaults("/warp " + entry.getAltText(), false, 2, null);
        }
        return resolveMaddoxSettings();
    }

    public static final Unit resolveMaddoxSettings(String error) {
        if (maddoxSettings != null && maddoxSettings.getFailCallback() != null) {
            maddoxSettings.getFailCallback().invoke(error);
        }
        INSTANCE.stopTask();
        return Unit.INSTANCE;
    }

    public static final boolean matchesText(String itemId, ItemStack savedStack, ItemStack candidate) {
        if (!itemId.isEmpty()) {
            return Objects.equals(SkyBlockItemUtils.resolveTextSecondary(candidate), itemId);
        }
        return ItemStack.isSameItemSameComponents(candidate, savedStack);
    }

    public enum NoneKind {
        None,
        Move,
        Moving,
        Restore,
        Restoring;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
