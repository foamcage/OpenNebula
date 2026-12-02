package zip.nebula.client.feature.slayer;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.IntRange;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeTriggerEvent;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.event.FailsafeEvents.WarpOutFailsafeEvent;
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
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.slayer.core.MaddoxSettings;
import zip.nebula.client.feature.slayer.core.MaddoxTarget;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.core.SlayerQuestStage;
import zip.nebula.client.feature.slayer.core.SlayerTierFormatter;
public final class SlayerMaddoxNavigator extends SubTaskBase {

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

    public static final CooldownTimer ALT_TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(400, DurationUnit.MILLISECONDS), DurationKt.toDuration(100, DurationUnit.MILLISECONDS), DurationKt.toDuration(200, DurationUnit.MILLISECONDS), null);

    public static boolean enabled = true;

    public static SlayerMaddoxNavigator.NoneKind secondaryEntry = SlayerMaddoxNavigator.NoneKind.None;

    public static String TEXT = "";

    public static int secondaryCount = -1;

    public static ItemStack itemStack;

    public static Boolean flag;

    public static Function0 callback;

    public static final CooldownTimer SECONDARY_TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));

    private void updateText(String str) {
        TEXT = str;
        secondaryEntry = SlayerMaddoxNavigator.NoneKind.Move;
        SECONDARY_TIMEOUT_DURATION.reset();
    }

    @Subscribe
    public final void onFailsafeTriggerEvent(FailsafeTriggerEvent failsafeTriggerEvent) {
        if (active && StringsKt.equals(failsafeTriggerEvent.getDetector().getFailsafeName(), "Teleport", true)) {
            failsafeTriggerEvent.cancel();
        }
    }

    public static final Unit resolvePathfindMaddox(String str) {
        INSTANCE.setMaddox("Could not pathfind to Maddox: " + str);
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
        secondaryEntry = SlayerMaddoxNavigator.NoneKind.None;
        TEXT = "";
        secondaryCount = -1;
        itemStack = null;
        flag = null;
        callback = null;
        super.stopTask();
    }

    private void updateItemStack(Function0 action) {
        if (itemStack == null) {
            action.invoke();
        } else {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            altActive = false;
            active = false;
            secondaryActive = false;
            callback = action;
            secondaryEntry = SlayerMaddoxNavigator.NoneKind.Restore;
            SECONDARY_TIMEOUT_DURATION.reset();
        }
    }

    @Override
    public void startTask(Object obj, Object obj2) {
        this.startMaddoxNavigation((MaddoxTarget) obj, (MaddoxSettings) obj2);
    }

    @Override
    public List getActiveListeners() {
        return super.getActiveListeners();
    }

    private void updateEntry() {
        entry = SkyBlockProfileTracker.INSTANCE.getEntry();
        active = true;
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.HUB) {
            NebulaChatLogger.valueWithDefaults("/hub", false, 2, null);
        }
        altActive = false;
        NebulaChatLogger.processText("Maddox", "Pathfinding to Maddox.");
    }

    public final void setMaddox(String str) {
        NebulaChatLogger.processTextSecondary("Maddox", str);
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        this.updateItemStack(((kotlin.jvm.functions.Function0) () -> SlayerMaddoxNavigator.resolveMaddoxSettings(str)));
    }

    public static boolean applyWithDefaults(SlayerMaddoxNavigator slayerMaddoxNavigator, SlayerBossType slayerBossType, int idx, Object obj) {
        if ((idx & 1) != 0) {
            SlayerBossType slayerBossType2;
            label16: {
                if (maddoxTarget != null) {
                    slayerBossType2 = maddoxTarget.getSlayerType();
                    if (slayerBossType2 != null) {
                        break label16;
                    }
                }
                slayerBossType2 = SlayerQuestTracker.INSTANCE.getRevenantHorror();
            }
            slayerBossType = slayerBossType2;
        }
        return slayerMaddoxNavigator.shouldAatroxBadphone(slayerBossType);
    }

    public final MaddoxTarget getMaddoxTarget() {
        return maddoxTarget;
    }

    public final boolean shouldAatroxBadphone(SlayerBossType slayerBossType) {
        return slayerBossType == SlayerBossType.RiftstalkerBloodfiend ? !this.matchesText("AATROX_BADPHONE") : !this.matchesText("Batphone") && !this.matchesText("Abiphone");
    }

    public static final Unit resolveMaddoxTarget(MaddoxTarget maddoxTarget2, SlayerMaddoxNavigator.NoneKind noneKind, boolean flag2) {
        if (maddoxTarget == maddoxTarget2 && secondaryEntry == noneKind) {
            flag = flag2;
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveMaddoxTarget(MaddoxTarget maddoxTarget2) {
        if (INSTANCE.isRunning() && maddoxTarget == maddoxTarget2) {
            InputController.INSTANCE.rightClick();
        }
        return Unit.INSTANCE;
    }

    private void updateMaddoxNavigator() {
        Object obj = null;
        if (MinecraftAccessor.getInstance().gui.screen() == null || CooldownTimer.hasElapsedWithDefaults(SECONDARY_TIMEOUT_DURATION, false, 1, null)) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                Inventory inventory = player.getInventory();
                if (inventory != null) {
                    Inventory inventory2 = inventory;
                    Integer selectedSlot = inventory2.getSelectedSlot();
                    int idx = selectedSlot.intValue();
                    Integer intVal = idx != 8 ? selectedSlot : null;
                    int index;
                    if ((idx != 8 ? selectedSlot : null) != null) {
                        index = intVal;
                    } else {
                        Iterable intRange = new IntRange(0, 7);
                        Iterator it = intRange.iterator();
                        obj = null;
                        while (it.hasNext()) {
                            Object item = it.next();
                            int index2 = ((Number) item).intValue();
                            if (inventory2.getItem(index2).isEmpty()) {
                                obj = item;
                                break;
                            }
                        }
                        index = (Integer) obj != null ? (Integer) obj : 0;
                    }
                    secondaryCount = index;
                    ItemStack itemStack2 = inventory2.getItem(secondaryCount);
                    ItemStack stack = !itemStack2.isEmpty() ? itemStack2 : null;
                    itemStack = stack != null ? stack.copy() : null;
                    String[] strs = new String[] { TEXT };
                    this.updateMaddoxTargetAlt(new InventoryTaskManager.Contract.ById(strs), SlayerMaddoxNavigator.NoneKind.Moving);
                    return;
                }
            }
        }
    }

    private void updateMaddoxTarget(int idx) {
        MaddoxTarget maddoxTarget2 = maddoxTarget;
        HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, ((kotlin.jvm.functions.Function0) () -> SlayerMaddoxNavigator.resolveMaddoxTarget(maddoxTarget2)), 2, null);
    }

    private void updateMaddoxTarget() {
        int idx = 0;
        if ((maddoxTarget != null ? maddoxTarget.getSlayerType() : null) == SlayerBossType.RiftstalkerBloodfiend) {
            this.setMaddox("Unexpected Abiphone menu while starting Vampire Slayer.");
        } else {
            List items = SkyBlockMenuHelper.INSTANCE.getItems();
            if (items != null) {
                List list = items;
                int index = 0;
                Iterator it = list.iterator();
                idx = -1;
                while (it.hasNext()) {
                    Object obj = it.next();
                    ItemStack stack = (ItemStack) obj;
                    if (NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()).contains("Maddox")) {
                        idx = index;
                        break;
                    }
                    index++;
                }
                int index2 = idx;
                if (index2 == -1) {
                    this.updateEntry();
                } else {
                    SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, index2, ClickAction.PRIMARY, null, 4, null);
                    ALT_TIMEOUT_DURATION.reset();
                    altActive = true;
                    TIMEOUT_DURATION.reset();
                }
            }
        }
    }

    private void updateSecondaryEntry(boolean flag2) {
        secondaryEntry = SlayerMaddoxNavigator.NoneKind.None;
        if (flag2) {
            this.updateAltActive(secondaryCount);
        } else {
            if ((maddoxTarget != null ? maddoxTarget.getSlayerType() : null) == SlayerBossType.RiftstalkerBloodfiend) {
                this.updateMaddox();
            } else {
                this.updateEntry();
            }
        }
    }

    public static final Unit resolveMaddoxSettings() {
        if (maddoxSettings != null) {
            Runnable callback2 = maddoxSettings.getCallback();
            if (callback2 != null) {
                callback2.run();
            }
        }
        INSTANCE.stopTask();
        return Unit.INSTANCE;
    }

    public static final Unit resolveMaddoxTarget() {
        if ((maddoxTarget != null ? maddoxTarget.getSlayerType() : null) != SlayerBossType.RiftstalkerBloodfiend && entry != SkyBlockProfileTracker.INSTANCE.getEntry() && entry != SkyBlockProfileTracker.Stage.UNKNOWN) {
            NebulaChatLogger.valueWithDefaults("/warp " + entry.getAltText(), false, 2, null);
        }
        if (maddoxSettings != null) {
            Runnable callback2 = maddoxSettings.getCallback();
            if (callback2 != null) {
                callback2.run();
            }
        }
        INSTANCE.stopTask();
        return Unit.INSTANCE;
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (this.isRunning() && secondaryEntry == SlayerMaddoxNavigator.NoneKind.None) {
            if (NebulaRuntime.parseTextSecondary(receive.getMessage().getString()).contains("You have not added this Contact to your Abiphone!")) {
                if ((maddoxTarget != null ? maddoxTarget.getSlayerType() : null) == SlayerBossType.RiftstalkerBloodfiend) {
                    this.setMaddox("Unexpected Abiphone response while starting Vampire Slayer.");
                    return;
                }
                this.updateEntry();
            }
            if (StringsKt.contains(StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString(), "SLAYER QUEST COMPLETE!", true)) {
                secondaryActive = true;
            }
        }
    }

    public void updateMaddoxTarget(MaddoxTarget maddoxTarget2, MaddoxSettings maddoxSettings2) {
        if (!this.isRunning()) {
            this.startMaddoxNavigation(maddoxTarget2, maddoxSettings2);
        } else {
            maddoxSettings = maddoxSettings2;
        }
    }

    public void startMaddoxNavigation(MaddoxTarget maddoxTarget2, MaddoxSettings maddoxSettings2) {
        this.stopTask();
        SlayerQuestTracker.INSTANCE.updateAltInstant();
        maddoxSettings = maddoxSettings2;
        maddoxTarget = maddoxTarget2;
        this.setRunning(true);
        NebulaChatLogger.processText("Maddox", "Starting " + maddoxTarget2.getSlayerType().getLabel() + " " + maddoxTarget2.getTier());
        if (maddoxTarget2.getSlayerType() == SlayerBossType.RiftstalkerBloodfiend) {
            if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT) {
                this.setMaddox("Vampire Slayer quests must be started in the Rift.");
                return;
            }
            Integer badphoneSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "AATROX_BADPHONE" });
            if (maddoxSettings2.isForceManual() || applyWithDefaults(this, null, 1, null)) {
                this.updateMaddox();
            } else if (badphoneSlot != null) {
                this.updateAltActive(badphoneSlot.intValue());
            } else {
                this.updateText("AATROX_BADPHONE");
            }
            return;
        }
        if (maddoxSettings2.isForceManual() || applyWithDefaults(this, null, 1, null)) {
            this.updateEntry();
            return;
        }
        Integer batphoneSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "Batphone" });
        Integer abiphoneSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "Abiphone" });
        if (batphoneSlot != null) {
            fallbackActive = true;
            this.updateAltActive(batphoneSlot.intValue());
        } else if (SkyBlockProfileTracker.INSTANCE.isExtendedActive() && this.matchesText("Abiphone")) {
            NebulaChatLogger.valueWithDefaults("/call maddox", false, 2, null);
            altActive = true;
            TIMEOUT_DURATION.reset();
        } else if (abiphoneSlot != null) {
            this.updateAltActive(abiphoneSlot.intValue());
        } else if (this.matchesText("Batphone")) {
            fallbackActive = true;
            this.updateText("Batphone");
        } else {
            this.updateText("Abiphone");
        }
    }

    private void updateMaddoxTargetSecondary() {
        if (maddoxTarget != null) {
            SlayerBossType slayerType = maddoxTarget.getSlayerType();
            if (slayerType != null) {
                SlayerBossType slayerBossType = slayerType;
                String[] strs = new String[] { slayerBossType.getLabel() + " " + (maddoxTarget != null ? SlayerTierFormatter.resolveCaseYield(maddoxTarget.getTier()) : null) };
                Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
                if (intVal != null) {
                    int idx = intVal;
                    SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, idx, ClickAction.PRIMARY, null, 4, null);
                    ALT_TIMEOUT_DURATION.reset();
                    return;
                }
                this.setMaddox("Could not find " + slayerBossType.getLabel() + " " + (maddoxTarget != null ? maddoxTarget.getTier() : null) + " in the tier selection menu!");
                return;
            }
        }
        this.setMaddox("Target is null.");
    }

    @Subscribe
    public final void onExtendedVariant(PlayerInteractionEvent.ExtendedVariant extendedVariant) {
        if (this.isRunning() && secondaryEntry == SlayerMaddoxNavigator.NoneKind.None) {
            SlayerQuestTracker.INSTANCE.updateAltInstant();
            this.updateItemStack(((kotlin.jvm.functions.Function0) SlayerMaddoxNavigator::resolveMaddoxTarget));
        }
    }

    private boolean matchesText(String str) {
        Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
        boolean matched;
        if (itemsFallback instanceof Collection && ((Collection) itemsFallback).isEmpty()) {
            matched = false;
        } else {
            Iterator it = itemsFallback.iterator();
            matched = false;
            while (it.hasNext()) {
                Object obj = it.next();
                ItemStack stack = (ItemStack) obj;
                if (StringsKt.contains(SkyBlockItemUtils.resolveText(stack), str, true)) {
                    matched = true;
                    break;
                }
            }
        }
        return matched;
    }

    private void updateAltActive(int idx) {
        this.updateMaddoxTarget(idx);
        altActive = true;
        TIMEOUT_DURATION.reset();
    }

    @Subscribe(priority = 100)
    public final void onWarpOutFailsafeEvent(WarpOutFailsafeEvent warpOutFailsafeEvent) {
        if (active) {
            warpOutFailsafeEvent.cancel();
        }
    }

private void updateMaddox() {
        active = true;
        altActive = false;
        NebulaChatLogger.processText("Maddox", "Pathfinding to Maddox.");
    }

    public static final Unit resolveMaddoxSettings(String str) {
        if (maddoxSettings != null) {
            Function1 failCallback = maddoxSettings.getFailCallback();
            if (failCallback != null) {
                failCallback.invoke(str);
            }
        }
        INSTANCE.stopTask();
        return Unit.INSTANCE;
    }

    private void updateMaddoxTargetAlt(InventoryTaskManager.Contract contract, SlayerMaddoxNavigator.NoneKind noneKind) {
        MaddoxTarget maddoxTarget2 = maddoxTarget;
        flag = null;
        secondaryEntry = noneKind;
        InventoryTaskManager.invokeWithDefaults(InventoryTaskManager.INSTANCE, contract, secondaryCount, 0, false, ((kotlin.jvm.functions.Function1) boolVal -> SlayerMaddoxNavigator.resolveMaddoxTarget(maddoxTarget2, noneKind, ((java.lang.Boolean) boolVal).booleanValue())), 12, null);
    }

    private void updateAltActive() {
        int idx = 0;
        int index = 0;
        altActive = false;
        if (maddoxTarget != null) {
            SlayerBossType slayerType = maddoxTarget.getSlayerType();
            if (slayerType != null) {
                SlayerBossType slayerBossType = slayerType;
                List items = SkyBlockMenuHelper.INSTANCE.getItems();
                if (items == null) {
                    return;
                }
                List list = items;
                int index2 = 0;
                int index3 = 0;
                Iterator it = list.iterator();
                idx = -1;
                while (it.hasNext()) {
                    Object obj = it.next();
                    ItemStack stack = (ItemStack) obj;
                    if (NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()).contains("Slayer Quest Complete!")) {
                        idx = index3;
                        break;
                    }
                    index3++;
                }
                int index4 = idx;
                if (index4 != -1) {
                    SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, index4, ClickAction.PRIMARY, null, 4, null);
                    ALT_TIMEOUT_DURATION.reset();
                    return;
                }
                ItemStack orNull = (ItemStack) CollectionsKt.getOrNull(list, 34);
                if (orNull != null && NebulaRuntime.parseTextSecondary(orNull.getHoverName().getString()).contains("Ongoing Slayer Quest")) {
                    String str = slayerBossType.getLabel() + " " + (maddoxTarget != null ? SlayerTierFormatter.resolveCaseYield(maddoxTarget.getTier()) : null);
                    Iterable iterable = SkyBlockItemUtils.resolveItems(orNull);
                    boolean matched;
                    if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                        matched = false;
                    } else {
                        Iterator it2 = iterable.iterator();
                        matched = false;
                        while (it2.hasNext()) {
                            Object item = it2.next();
                            String text = (String) item;
                            if (NebulaRuntime.parseTextSecondary(text).contains(str)) {
                                matched = true;
                                break;
                            }
                        }
                    }
                    if (matched) {
                        NebulaChatLogger.processText("Maddox", "Active " + str + " quest detected, skipping.");
                        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                        SlayerQuestTracker.INSTANCE.updateAltInstant();
                        if (SlayerQuestTracker.INSTANCE.getUiState() == SlayerQuestStage.None) {
                            SlayerQuestTracker.INSTANCE.matchesSlayerQuestLine(SlayerQuestStage.Started, "maddox menu");
                        }
                        this.updateItemStack(((kotlin.jvm.functions.Function0) SlayerMaddoxNavigator::resolveMaddoxSettings));
                        return;
                    }
                }
                int index5 = 0;
                Iterator it3 = list.iterator();
                index = -1;
                while (it3.hasNext()) {
                    Object item2 = it3.next();
                    ItemStack stack2 = (ItemStack) item2;
                    if (NebulaRuntime.parseTextSecondary(stack2.getHoverName().getString()).contains(slayerBossType.getLabel()) || StringsKt.equals(NebulaRuntime.parseTextSecondary(stack2.getHoverName().getString()), "Slayer Quest Complete!", true)) {
                        index = index5;
                        break;
                    }
                    index5++;
                }
                index2 = index;
                if (index2 == -1) {
                    this.setMaddox("Could not find " + slayerBossType.getLabel() + " in the Slayer menu!");
                    return;
                }
                SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, index2, ClickAction.PRIMARY, null, 4, null);
                ALT_TIMEOUT_DURATION.reset();
                return;
            }
        }
        this.setMaddox("Target is null.");
    }

    public static final boolean matchesText(String str, ItemStack stack, ItemStack stack2) {
        return str.length() > 0 ? Objects.equals(SkyBlockItemUtils.resolveTextSecondary(stack2), str) : ItemStack.isSameItemSameComponents(stack2, stack);
    }

    private void updateMaddoxNavigatorSecondary() {
        if (MinecraftAccessor.getInstance().gui.screen() == null || CooldownTimer.hasElapsedWithDefaults(SECONDARY_TIMEOUT_DURATION, false, 1, null)) {
            ItemStack stack2 = itemStack;
            String str = SkyBlockItemUtils.resolveTextSecondary(stack2);
            InventoryTaskManager.Contract.ActionEntry actionEntry = new InventoryTaskManager.Contract.ActionEntry(((kotlin.jvm.functions.Function1) stack -> SlayerMaddoxNavigator.matchesText(str, stack2, (ItemStack) stack)));
            this.updateMaddoxTargetAlt(actionEntry, SlayerMaddoxNavigator.NoneKind.Restoring);
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (this.isRunning()) {
            switch(secondaryEntry) {
                case None:
                    if (altActive && CooldownTimer.hasElapsedWithDefaults(TIMEOUT_DURATION, false, 1, null)) {
                        if (extraActive && count < 1) {
                            int idx = count++;
                            NebulaChatLogger.processTextPrimary("Maddox", "Timed out waiting for Maddox GUI, walking to Maddox again.");
                            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                            altActive = false;
                            active = true;
                            return;
                        } else if (fallbackActive && count < 1) {
                            String[] strs = new String[] { "Batphone" };
                            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
                            if (intVal != null) {
                                int index = intVal;
                                int index2 = count++;
                                NebulaChatLogger.processTextPrimary("Maddox", "Timed out waiting for Maddox GUI, retrying Batphone again.");
                                SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                                this.updateAltActive(index);
                                return;
                            } else {
                                this.setMaddox("Timed out waiting for Maddox GUI and could not retry Batphone.");
                                return;
                            }
                        } else {
                            this.setMaddox("Timed out waiting for Maddox GUI.");
                            return;
                        }
                    } else if (!CooldownTimer.hasElapsedWithDefaults(ALT_TIMEOUT_DURATION, false, 1, null)) {
                        return;
                    } else if (secondaryActive) {
                        InputController.INSTANCE.leftClick();
                        ALT_TIMEOUT_DURATION.reset();
                        secondaryActive = false;
                        return;
                    } else if (active) {
                        boolean matched = (maddoxTarget != null ? maddoxTarget.getSlayerType() : null) == SlayerBossType.RiftstalkerBloodfiend;
                        SkyBlockProfileTracker.Stage stage = matched ? SkyBlockProfileTracker.Stage.THE_RIFT : SkyBlockProfileTracker.Stage.HUB;
                        if (SkyBlockProfileTracker.INSTANCE.getEntry() != stage) {
                            if (matched) {
                                this.setMaddox("Vampire Slayer quests must be started in the Rift.");
                            }
                            return;
                        } else if (!PathfindingMapCache.INSTANCE.isActive()) {
                            return;
                        } else {
                            BlockPos pos = matched ? new BlockPos(204, 77, 45) : new BlockPos(-84, 67, -131);
                            SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos);
                            Vec3 vec = matched ? new Vec3(204.5, 78.5, 45.0) : new Vec3(-83.5, 69.5, -129.5);
                            double value = matched ? 2.0 : 1.5;
                            WalkSettings walkSettings = new WalkSettings(null, false, null, false, false, false, null, null, false, 0.0, null, 2031, null);
                            Runnable task = SlayerMaddoxNavigator::updateAltTimeout;
                            Function1 callback2 = matched ? ((kotlin.jvm.functions.Function1) str -> SlayerMaddoxNavigator.resolvePathfindMaddox((java.lang.String) str)) : null;
                            PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, null, new PathfindingEngine.Settings(task, callback2, value, vec, walkSettings), null, 10, null);
                            return;
                        }
                    } else {
                        String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
                        if (textAlt != null) {
                            textAlt = NebulaRuntime.parseTextSecondary(textAlt);
                            if (textAlt != null) {
                                String text = textAlt;
                                if (enabled) {
                                    ALT_TIMEOUT_DURATION.reset();
                                    enabled = false;
                                    return;
                                }
                                if (text.contains("Abiphone")) {
                                    this.updateMaddoxTarget();
                                } else if (Objects.equals(text, "Slayer")) {
                                    this.updateAltActive();
                                } else {
                                    String text2;
                                    label153: {
                                        if (maddoxTarget != null) {
                                            SlayerBossType slayerType = maddoxTarget.getSlayerType();
                                            if (slayerType != null) {
                                                text2 = slayerType.getLabel();
                                                break label153;
                                            }
                                        }
                                        text2 = null;
                                    }
                                    if (Objects.equals(text, text2)) {
                                        this.updateMaddoxTargetSecondary();
                                    } else if (Objects.equals(text, "Confirm")) {
                                        SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, 11, ClickAction.PRIMARY, null, 4, null);
                                        ALT_TIMEOUT_DURATION.reset();
                                    }
                                }
                                return;
                            }
                        }
                        return;
                    }
                case Move:
                    this.updateMaddoxNavigator();
                    return;
                case Moving:
                    if (flag != null) {
                        this.updateSecondaryEntry(flag);
                        return;
                    }
                    return;
                case Restore:
                    this.updateMaddoxNavigatorSecondary();
                    return;
                case Restoring:
                    if (flag != null) {
                        this.updateMaddox(flag);
                        return;
                    }
                    return;
                default:
                    throw new NoWhenBranchMatchedException();
            }
        }
    }

    private void updateMaddox(boolean flag2) {
        if (!flag2) {
            NebulaChatLogger.processTextPrimary("Maddox", "Couldn't put the " + NebulaRuntime.parseTextSecondary(itemStack.getHoverName().getString()) + " back in hotbar slot " + (secondaryCount + 1) + ".");
        }
        if (callback != null) {
            callback.invoke();
        }
    }

    public static enum NoneKind {

        None, Move, Moving, Restore, Restoring;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    
}
