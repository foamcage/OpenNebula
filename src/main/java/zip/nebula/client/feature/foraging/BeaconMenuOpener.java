package zip.nebula.client.feature.foraging;

import java.util.ArrayList;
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
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class BeaconMenuOpener {

    public static final BeaconMenuOpener INSTANCE = new BeaconMenuOpener();

    public static final long TIMESTAMP = DurationKt.toDuration(3, DurationUnit.SECONDS);

    public static final long TIMESTAMP_PRIMARY = DurationKt.toDuration(4, DurationUnit.SECONDS);

    public static boolean enabled;

    public static BlockPos blockPos;

    public static String tuneFrequency = "Tune Frequency";

    public static Function0 function = BeaconMenuOpener::getDuration;

    public static Function1 functionPrimary;

    public static RotationHandle context;

    public static boolean ENABLED;

    public static boolean enabledPrimary;

    public static int tickCounter;

    public static int count = 3;

    public static final CooldownTimer contextPrimary = new CooldownTimer(KotlinStdlib.durationZero());

    public static final CooldownTimer contextSecondary = new CooldownTimer(KotlinStdlib.durationZero());

    public static BeaconMenuOpener.AimOption currentAimOption = BeaconMenuOpener.AimOption.AIM;

    private void applyLabel(String str) {
        Function1 callback = functionPrimary;
        this.updateStateExtra();
        if (callback != null) {
            callback.invoke(str);
        }
    }

    private void handleNo() {
        Integer intVal = this.resolveUpgradeSignal();
        if (intVal == null) {
            this.handleBeaconOpenerAlt("No " + tuneFrequency + " button in the beacon's menu");
        } else {
            int idx = intVal;
            ItemStack stack = SkyBlockMenuHelper.INSTANCE.resolveItemStack(idx);
            List list = stack != null ? SkyBlockItemUtils.resolveItems(stack) : null;
            if (list == null) {
                list = CollectionsKt.emptyList();
            }
            Iterable iterable = list;
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                String str = (String) item;
                list2.add(NebulaRuntime.parseTextSecondary(str));
            }
            List list3 = (List) list2;
            String text = tuneFrequency;
            String formatted = KotlinStringUtils.joinToString(list3, " | ");
            String text2 = text;
            NebulaChatLogger.logText("Beacon Opener", "Clicking slot " + idx + " for " + text2 + ": " + formatted);
            SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, idx, ClickAction.PRIMARY, null, 4, null);
            this.handleBeaconOpener(BeaconMenuOpener.AimOption.STARTING);
        }
    }

    private void updateState() {
        if (context != null) {
            context.processTarget();
        }
        context = null;
        ENABLED = false;
    }

    public final boolean canHandleBlockPos(BlockPos pos) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        } else {
            LocalPlayer player2 = player;
            return player2.getEyePosition().distanceTo(Vec3.atCenterOf(pos)) <= player2.blockInteractionRange() - 0.5;
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (enabled) {
            switch(currentAimOption) {
                case AIM:
                    this.updateStateFallback();
                    break;
                case OPENING:
                case STARTING:
                    if (KotlinStdlib.durationCompare(contextSecondary.getElapsedDuration(), TIMESTAMP) > 0) {
                        this.handleBeaconOpenerAlt("The menu didn't open");
                    }
                    break;
                case MENU:
                    if (CooldownTimer.hasElapsedWithDefaults(contextPrimary, false, 1, null)) {
                        this.handleNo();
                    }
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }
        }
    }

    private void updateStatePrimary() {
        contextPrimary.setBaseDuration(KotlinStdlib.durationUnbox((Duration) function.invoke()));
        contextPrimary.reset();
    }

    public final void applyLabel(String str2, Function0 action) {
        SkyblockBeaconLocation skyblockBeaconLocation = SkyblockBeaconLocation.Companion.getSkyblockBeaconLocation();
        if (skyblockBeaconLocation != null) {
            BlockPos blockPos2 = skyblockBeaconLocation.getBlockPos();
            if (blockPos2 != null) {
                BlockPos pos = blockPos2;
                BlockPos pos2 = this.canHandleBlockPos(pos) ? pos : null;
                if (pos2 != null) {
                    BlockPos pos3 = pos2;
                    processBeaconMenuOpener(this, pos3, str2, action, 0, ((kotlin.jvm.functions.Function1) str -> BeaconMenuOpener.resolveBeaconOpener(str2, (java.lang.String) str)), 8, null);
                    return;
                }
            }
        }
        NebulaChatLogger.processTextPrimary("Beacon Opener", "The beacon is out of reach, open " + str2 + " again yourself");
    }

    public static final Unit runCallback() {
        if (enabled) {
            enabledPrimary = true;
        }
        return Unit.INSTANCE;
    }

    public static void processBeaconMenuOpener(BeaconMenuOpener beaconMenuOpener, BlockPos pos, String str, Function0 action, int idx, Function1 callback, int index, Object obj) {
        if ((index & 8) != 0) {
            idx = 3;
        }
        beaconMenuOpener.applyBlockPos(pos, str, action, idx, callback);
    }

    private void updateStateSecondary() {
        Object obj = null;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            Inventory inventory = player.getInventory();
            if (inventory != null) {
                Inventory inventory2 = inventory;
                Iterable intRange = new IntRange(0, 7);
                Iterator it = intRange.iterator();
                obj = null;
                while (it.hasNext()) {
                        Object item = it.next();
                        int idx = ((Number) item).intValue();
                        if (!inventory2.getItem(idx).isEmpty()) {
                            continue;
                        }
                        obj = item;
                        break;
                    }
                Integer intVal = (Integer) obj;
                if (intVal == null) {
                    enabledPrimary = true;
                    return;
                }
                enabledPrimary = false;
                HotbarSlotStack.INSTANCE.processCount(intVal, "beacon-opener", ((kotlin.jvm.functions.Function0) BeaconMenuOpener::runCallback));
                return;
            }
        }
    }

    private void handleBeaconOpener(BeaconMenuOpener.AimOption aimOption) {
        if (currentAimOption != aimOption) {
            NebulaChatLogger.logText("Beacon Opener", currentAimOption + " -> " + aimOption);
        }
        currentAimOption = aimOption;
        contextSecondary.reset();
    }

    private void handleBeaconOpener() {
        NebulaChatLogger.logText("Beacon Opener", "Opened " + tuneFrequency);
        this.updateStateExtra();
    }

    private void updateStateFallback() {
        if (blockPos == null) {
            this.applyLabel("Lost the beacon block");
        } else {
            BlockPos pos = blockPos;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                if (MinecraftAccessor.getInstance().gui.screen() == null) {
                    if (!ENABLED && KotlinStdlib.durationCompare(contextSecondary.getElapsedDuration(), TIMESTAMP_PRIMARY) <= 0) {
                        RotationHandle rotationHandle = context;
                        if (context == null) {
                            RotationHandle rotationHandle2 = RotationController.invokeWithDefaults(RotationController.INSTANCE, new BlockAim(pos, player2.blockInteractionRange()), new AimSettings(true, ((Runnable) BeaconMenuOpener::updateStateAux)), false, 4, null);
                            context = rotationHandle2;
                            rotationHandle = rotationHandle2;
                        }
                        RotationHandle rotationHandle3 = rotationHandle;
                        if (enabledPrimary && CooldownTimer.hasElapsedWithDefaults(contextPrimary, false, 1, null) && (rotationHandle3.isState() || this.canHandleBlockPosPrimary(pos))) {
                            InputController.INSTANCE.rightClick();
                            this.handleBeaconOpener(BeaconMenuOpener.AimOption.OPENING);
                        }
                    } else {
                        this.handleBeaconOpenerAlt("Couldn't aim at the beacon");
                    }
                }
            }
        }
    }

    public final void updateStateExtra() {
        if (enabled) {
            enabled = false;
            functionPrimary = null;
            this.updateState();
            HotbarSlotStack.INSTANCE.applyText("beacon-opener");
        }
    }

    public static final Unit resolveBeaconOpener(String str, String str2) {
        NebulaChatLogger.processTextPrimary("Beacon Opener", "Couldn't open " + str + " again: " + str2);
        return Unit.INSTANCE;
    }

    private void handleBeaconOpenerAlt(String str) {
        NebulaChatLogger.logText("Beacon Opener", str + " (try " + (tickCounter + 1) + ")");
        this.updateState();
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        tickCounter++;
        if (tickCounter >= count) {
            this.applyLabel(str);
        } else {
            this.updateStatePrimary();
            this.handleBeaconOpener(BeaconMenuOpener.AimOption.AIM);
        }
    }

    private Integer resolveUpgradeSignal() {
        Integer intVal = null;
        String str = Objects.equals(tuneFrequency, "Upgrade Signal Strength") ? "Signal Strength" : tuneFrequency;
        List items = SkyBlockMenuHelper.INSTANCE.getItems();
        if (items == null) {
            return null;
        } else {
            List list = items;
            int idx = 0;
            int index = 0;
            Iterator it = list.iterator();
            intVal = -1;
            while (it.hasNext()) {
                Object obj = it.next();
                ItemStack stack = (ItemStack) obj;
                if (NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()).contains(str)) {
                    intVal = index;
                    break;
                }
                index++;
            }
            Integer intVal2 = intVal;
            idx = intVal2.intValue();
            return idx >= 0 ? intVal2 : null;
        }
    }

    public final void applyBlockPos(BlockPos pos, String str, Function0 action, int idx, Function1 callback) {
        this.updateStateExtra();
        count = idx;
        blockPos = pos;
        tuneFrequency = str;
        function = action;
        functionPrimary = callback;
        enabled = true;
        tickCounter = 0;
        this.updateStateSecondary();
        this.updateStatePrimary();
        this.handleBeaconOpener(BeaconMenuOpener.AimOption.AIM);
    }

    public static final Duration getDuration() {
        return KotlinStdlib.durationBox(KotlinStdlib.durationZero());
    }

    public static final void updateStateAux() {
        ENABLED = true;
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateStateExtra();
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        if (enabled) {
            if (Objects.equals(StringsKt.trim(inventoryOpened.getInventory().getText()).toString(), tuneFrequency)) {
                this.handleBeaconOpener();
            } else if (currentAimOption == BeaconMenuOpener.AimOption.OPENING) {
                this.updateState();
                this.updateStatePrimary();
                this.handleBeaconOpener(BeaconMenuOpener.AimOption.MENU);
            }
        }
    }

    private boolean canHandleBlockPosPrimary(BlockPos pos) {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if (!(hitResult instanceof BlockHitResult)) {
            return false;
        } else {
            BlockHitResult blockHitResult = (hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null);
            return blockHitResult.getType() == HitResult.Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), pos);
        }
    }

    public static enum AimOption {

        AIM, OPENING, MENU, STARTING;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    
}
