package zip.nebula.client.feature.fishing;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.random.Random;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.fishing.tasks.AutoRainTask;
public final class AutoLotusEaterTask extends SubTaskBase {

    public static final AutoLotusEaterTask INSTANCE = new AutoLotusEaterTask();

    public static final Vec3 TARGET_POSITION = new Vec3(76.5, 71.0, -2.5);

    public static final AABB REGION_BOUNDS = AABB.encapsulatingFullBlocks(new BlockPos(76, 65, 2), new BlockPos(88, 66, -12));

    public static final BlockPos ANCHOR_POS = new BlockPos(77, 70, 0);

    public static final List ITEMS;

    public static AutoLotusEaterTask.EaterState eaterState = AutoLotusEaterTask.EaterState.IDLE;

    public static final CooldownTimer cooldownTimer;

    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(250, DurationUnit.MILLISECONDS));

    public static BlockPos targetPos;

    public static int counter;

    public static boolean active;

    public static final Unit handleText(String str) {
        handleAutoLotusEaterTaskNow(INSTANCE, "Failed to pathfind to the Lotus Eater cave.", false, 2, null);
        return Unit.INSTANCE;
    }

    private void updateLotusEater() {
        if (MinecraftAccessor.getInstance().gui.screen() != null) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            handleAutoLotusEaterTask(this, 0L, 1, null);
        } else {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (Objects.equals(player != null ? MobHeadTextureUtil.resolveBlockPosForEntityPrimary(player) : null, ANCHOR_POS)) {
                EtherwarpExecutorTask.INSTANCE.stopIfRunning();
                this.handleEaterState(AutoLotusEaterTask.EaterState.GOING_TO_EATERS_CAVE, "escaped pond");
                handleAutoLotusEaterTask(this, 0L, 1, null);
            } else if (!EtherwarpExecutorTask.INSTANCE.isRunning()) {
                this.handleAutoEater("Etherwarping out of pond to " + ANCHOR_POS);
                EtherwarpExecutorTask.INSTANCE.handleBlockPosNow(ANCHOR_POS, new EtherwarpExecutorTask.EtherwarpSettings(new RotationSettings(0.6, false, false, null, null, null, null, 126, null), true, ((Runnable) AutoLotusEaterTask::updateLotusEaterInternal), ((Runnable) AutoLotusEaterTask::updateLotusEaterSafe)));
            }
        }
    }

    private void handleText(String str, boolean flag) {
        this.handleAutoEater("Failed: " + str);
        NebulaChatLogger.processTextSecondary("Auto Eater", str);
        if (flag) {
            cooldownTimer.reset();
        }
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        this.stopTask();
    }

    @Override
    public void stopTask() {
        if (this.isRunning()) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            EtherwarpExecutorTask.INSTANCE.stopTask();
            RotationController.INSTANCE.stopTask();
            InputController.INSTANCE.releaseAllInputs();
            MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
        }
        this.setRunning(false);
        eaterState = AutoLotusEaterTask.EaterState.IDLE;
        targetPos = null;
        counter = 0;
        active = false;
        super.stopTask();
    }

    @Override
    public void startTask(Object obj, Object obj2) {
        this.handleResultNow((Unit) obj, (Unit) obj2);
    }

    private void updateLotusEaterNow() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            if (!this.hasLotusEater()) {
                this.handleText("Frogcoin not found.", false);
            } else if (MinecraftAccessor.getInstance().gui.screen() != null) {
                SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                handleAutoLotusEaterTask(this, 0L, 1, null);
            } else {
                if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                    BlockPos pos = MobHeadTextureUtil.resolveBlockPosForEntity(player2);
                    Vec3 vec = TARGET_POSITION;
                    double distance = player2.position().distanceTo(TARGET_POSITION);
                    Vec3 vec2 = vec;
                    BlockPos pos2 = pos;
                    this.handleAutoEater("Walking to eater cave from " + pos2 + " to " + vec2 + ", distance=" + distance);
                }
                SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(TARGET_POSITION);
                WalkSettings walkSettings = new WalkSettings(true, PathfindingEngine.SneakPolicy.NEAR_END);
                Runnable task = AutoLotusEaterTask::updateLotusEaterDirect;
                PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, null, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> AutoLotusEaterTask.handleText((java.lang.String) str)), 0.5, walkSettings), null, 10, null);
            }
        }
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfcbed0} ({@code Java_zip_nebula_client_llIlIIllIIIlIlIllIIIlIIlIlllIllIIlIllllIIIlIlIIIllIlIIlIIllIIIlI__00024obliqa})
     * Original Class: {@code zip/nebula/client/llIlIIllIIIlIlIllIIIlIIlIlllIllIIlIllllIIIlIlIIIllIlIIlIIllIIIlI}
     * @jniSymbol {@code lIllIlllllIIIllllIIllllIIIIIIlllllIIlIlIIlllIlIIlIllllIIlIIIlIII}
    */
    private final native void executeLotusEaterNative();

    private boolean isLotusEater() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        } else {
            LocalPlayer player2 = player;
            AutoLotusEaterTask.EaterState[] eaterStates = new AutoLotusEaterTask.EaterState[] { AutoLotusEaterTask.EaterState.GOING_TO_EATERS_CAVE, AutoLotusEaterTask.EaterState.ROTATING_TO_EATER, AutoLotusEaterTask.EaterState.OPEN_INVENTORY, AutoLotusEaterTask.EaterState.DROP_FROGCOIN };
            return SetsKt.setOf(eaterStates).contains(eaterState) && REGION_BOUNDS.contains(player2.position());
        }
    }

    public static void handleAutoLotusEaterTask(AutoLotusEaterTask autoLotusEaterTask, long longVal, int idx, Object obj) {
        if ((idx & 1) != 0) {
            longVal = 250L;
        }
        autoLotusEaterTask.handleLotusEater(longVal);
    }

    public void handleResult(Unit unit, Unit unit2) {
        if (!this.isRunning()) {
            this.handleResultNow(unit, unit2);
        }
    }

    public static final void updateLotusEaterSafe() {
        INSTANCE.handleAutoEater("Failed to etherwarp out of pond, retrying eater cave path");
        EtherwarpExecutorTask.INSTANCE.stopTask();
        INSTANCE.handleEaterState(AutoLotusEaterTask.EaterState.GOING_TO_EATERS_CAVE, "pond escape failed");
        INSTANCE.handleLotusEater(500L);
    }

    private void handleAutoEater(String str, boolean flag) {
        if (flag) {
            NebulaChatLogger.processTextAlternate("Auto Eater", str);
        } else {
            NebulaChatLogger.processTextPrimary("Auto Eater", str);
        }
        cooldownTimer.reset();
        this.handleEaterState(AutoLotusEaterTask.EaterState.CLOSE_INVENTORY, "finished dropping");
        handleAutoLotusEaterTask(this, 0L, 1, null);
    }

    public static final void updateLotusEaterDirect() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            if (player2.position().distanceTo(TARGET_POSITION) > 1.0) {
                INSTANCE.handleEaterState(AutoLotusEaterTask.EaterState.GOING_TO_EATERS_CAVE, "path callback too far, distance=" + player2.position().distanceTo(TARGET_POSITION));
                handleAutoLotusEaterTask(INSTANCE, 0L, 1, null);
            } else {
                INSTANCE.updateLotusEaterLocal();
            }
        }
    }

    public static final void updateLotusEaterFast() {
        INSTANCE.updateLotusEaterActive();
    }

    public void handleResultNow(Unit unit, Unit unit2) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            BlockPos targetPos2 = FishingMacroFeature.INSTANCE.getTargetPos();
            if (targetPos2 == null) {
                targetPos2 = MobHeadTextureUtil.resolveBlockPosForEntity(player2);
            }
            targetPos = targetPos2;
            this.setRunning(true);
            this.handleEaterState(AutoLotusEaterTask.EaterState.GOING_TO_EATERS_CAVE, "starting from " + MobHeadTextureUtil.resolveBlockPosForEntity(player2) + " returning to " + targetPos);
            counter = 0;
            active = false;
            if (player2.fishing != null) {
                FishingMacroFeature.INSTANCE.executeFishingMacroNativeSafe();
            }
            timeoutTimer.setBaseDuration(DurationKt.toDuration(250, DurationUnit.MILLISECONDS));
            timeoutTimer.reset();
        }
    }

    private void handleLotusEater(long longVal) {
        timeoutTimer.setBaseDuration(DurationKt.toDuration(longVal, DurationUnit.MILLISECONDS));
        timeoutTimer.reset();
    }

    private void updateLotusEaterCached() {
        if (!RotationController.INSTANCE.isRunning()) {
            if (MinecraftAccessor.getInstance().gui.screen() != null && !(MinecraftAccessor.getInstance().gui.screen() instanceof InventoryScreen)) {
                SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                handleAutoLotusEaterTask(this, 0L, 1, null);
            } else if (MinecraftAccessor.getInstance().gui.screen() == null) {
                InputController.INSTANCE.clickKey(MinecraftAccessor.getInstance().options.keyInventory);
                this.handleLotusEater(Random.Default.nextLong(250L, 400L));
            } else {
                this.handleEaterState(AutoLotusEaterTask.EaterState.DROP_FROGCOIN, "inventory open");
                handleAutoLotusEaterTask(this, 0L, 1, null);
            }
        }
    }

    private void handleEaterState(AutoLotusEaterTask.EaterState eaterState2, String str) {
        if (eaterState != eaterState2) {
            String text;
            label20: {
                if (str != null) {
                    text = " (" + str + ")";
                    if (" (" + str + ")" != null) {
                        break label20;
                    }
                }
                text = "";
            }
            String text2 = text;
            AutoLotusEaterTask.EaterState eaterState3 = eaterState;
            this.handleAutoEater("State: " + eaterState3 + " -> " + eaterState2 + text2);
        } else if (str != null) {
            this.handleAutoEater("State: " + eaterState + " (" + str + ")");
        }
        eaterState = eaterState2;
    }

    public static void handleAutoLotusEaterTask(AutoLotusEaterTask autoLotusEaterTask, String str, boolean flag, int idx, Object obj) {
        if ((idx & 2) != 0) {
            flag = false;
        }
        autoLotusEaterTask.handleAutoEater(str, flag);
    }

    private Integer resolveLotusEater() {
        Object obj = null;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null && player.containerMenu != null) {
            AbstractContainerMenu containerMenu = player.containerMenu;
            Iterable slots = containerMenu.slots;
            Iterator it = slots.iterator();
            obj = null;
            while (it.hasNext()) {
                Object item = it.next();
                Slot slot = (Slot) item;
                if (slot.container instanceof Inventory && !slot.getItem().isEmpty() && Objects.equals(SkyBlockItemUtils.resolveText(slot.getItem()), "FROGCOIN")) {
                    obj = item;
                    break;
                }
            }
            Slot slot2 = (Slot) obj;
            return slot2 != null ? slot2.index : null;
        } else {
            return null;
        }
    }

    private void updateResponseReceived() {
        if (active) {
            this.handleEaterState(AutoLotusEaterTask.EaterState.CLOSE_INVENTORY, "response received");
            handleAutoLotusEaterTask(this, 0L, 1, null);
        } else if (!(MinecraftAccessor.getInstance().gui.screen() instanceof InventoryScreen)) {
            this.handleEaterState(AutoLotusEaterTask.EaterState.OPEN_INVENTORY, "inventory closed before drop");
            handleAutoLotusEaterTask(this, 0L, 1, null);
        } else if (counter >= 5) {
            handleAutoLotusEaterTask(this, "Dropped " + counter + " Frogcoins without Lotus Eater confirmation.", false, 2, null);
        } else {
            Integer intVal = this.resolveLotusEater();
            if (intVal == null) {
                if (counter == 0) {
                    this.handleText("Frogcoin not found.", false);
                } else {
                    handleAutoLotusEaterTask(this, "No Frogcoins left after " + counter + " drops.", false, 2, null);
                }
            } else {
                this.handleAutoEater("Dropping Frogcoin " + (counter + 1) + "/5 from slot " + intVal);
                SkyBlockMenuHelper.INSTANCE.updateCountAlt(intVal, ClickAction.PRIMARY, ContainerInput.THROW);
                int idx = counter++;
                this.handleLotusEater(Random.Default.nextLong(650L, 900L));
            }
        }
    }

    private boolean hasLotusEater() {
        return MinecraftAccessor.getPlayer() != null && SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "FROGCOIN", false, 2, null) > 0;
    }

    private void updateLotusEaterActive() {
        InputController.INSTANCE.releaseAllInputs();
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
        FishingMacroFeature.INSTANCE.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.POSITION_CENTER, 250L);
        this.stopTask();
    }

    private void updateLotusEaterNext() {
        if (MinecraftAccessor.getInstance().gui.screen() != null) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            handleAutoLotusEaterTask(this, 0L, 1, null);
        } else {
            this.handleEaterState(AutoLotusEaterTask.EaterState.COME_BACK, "inventory closed");
            handleAutoLotusEaterTask(this, 0L, 1, null);
        }
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
        String[] strs = new String[] { "The Lotus Eater beckons you from his cave...", "The waters have denied your Frogcoin, offering nothing in return! But The Lotus Eater awaits in his cave..." };
        ITEMS = CollectionsKt.listOf(strs);
        CooldownTimer cooldownTimer2 = new CooldownTimer(DurationKt.toDuration(30, DurationUnit.MINUTES));
        cooldownTimer2.rewindByDuration(KotlinStdlib.durationZero());
        cooldownTimer = cooldownTimer2;
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        if (this.isRunning()) {
            if (!MacroLifecycleManager.INSTANCE.hasState() || !Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE) || FishingMacroFeature.INSTANCE.isPaused()) {
                this.handleText("Fishing macro is not running.", false);
            } else if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                if (AutoRainTask.INSTANCE.isRunning() || AutoBaitTask.INSTANCE.isRunning()) {
                    this.handleText("Another fishing helper is already running.", false);
                } else if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.LOTUS_ATOLL) {
                    handleAutoLotusEaterTaskNow(this, "Player is no longer in Lotus Atoll.", false, 2, null);
                } else if (this.isLotusEater()) {
                    this.executeLotusEaterNative();
                } else if (SeaCreatureCombatManager.INSTANCE.shouldCreatureCombatFast() && eaterState != AutoLotusEaterTask.EaterState.COME_BACK) {
                    this.handleAutoEater("Target detected during " + eaterState + ", returning early");
                    NebulaChatLogger.processTextPrimary("Auto Eater", "Sea creature detected, returning to fishing spot.");
                    this.handleEaterState(AutoLotusEaterTask.EaterState.COME_BACK, "target detected");
                    handleAutoLotusEaterTask(this, 0L, 1, null);
                } else {
                    switch(eaterState) {
                        case IDLE:
                            this.handleResultNow(Unit.INSTANCE, Unit.INSTANCE);
                            break;
                        case GOING_TO_EATERS_CAVE:
                            this.updateLotusEaterNow();
                            break;
                        case ETHERWARP_OUT_OF_POND:
                            this.updateLotusEater();
                            break;
                        case ROTATING_TO_EATER:
                            this.updateLotusEaterHelper();
                            break;
                        case OPEN_INVENTORY:
                            this.updateLotusEaterCached();
                            break;
                        case DROP_FROGCOIN:
                            this.updateResponseReceived();
                            break;
                        case CLOSE_INVENTORY:
                            this.updateLotusEaterNext();
                            break;
                        case COME_BACK:
                            this.updateLotusEaterFallback();
                            break;
                        default:
                            throw new NoWhenBranchMatchedException();
                    }
                }
            }
        }
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xfcbed0}
     * JNI Export: {@code Java_zip_nebula_client_llIlIIllIIIlIlIllIIIlIIlIlllIllIIlIllllIIIlIlIIIllIlIIlIIllIIIlI__00024obliqa}
     * Original Class: {@code zip/nebula/client/llIlIIllIIIlIlIllIIIlIIlIlllIllIIlIllllIIIlIlIIIllIlIIlIIllIIIlI}
     */
    private static native void $obliqa();

    public final boolean shouldLotusEater() {
        if (this.isRunning()) {
            return true;
        } else if (FishingMacroFeature.INSTANCE.getAutoEater() && MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getInstance().gui.screen() == null) {
            if (!MacroLifecycleManager.INSTANCE.hasState() || !Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE) || FishingMacroFeature.INSTANCE.isPaused()) {
                return false;
            } else {
                return !(SeaCreatureCombatManager.INSTANCE.shouldCreatureCombatFast()) && (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.LOTUS_ATOLL && CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null) && this.hasLotusEater());
            }
        } else {
            return false;
        }
    }

    private void updateLotusEaterFallback() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            BlockPos pos = targetPos;
            if (pos == null) {
                FishingMacroFeature.INSTANCE.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.POSITION_CENTER, 250L);
                this.stopTask();
            } else if (MinecraftAccessor.getInstance().gui.screen() != null) {
                SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                handleAutoLotusEaterTask(this, 0L, 1, null);
            } else if (player2.position().distanceTo(WorldUtils.centerOf(pos)) <= 0.75) {
                this.updateLotusEaterActive();
            } else {
                if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                    BlockPos pos2 = MobHeadTextureUtil.resolveBlockPosForEntity(player2);
                    double distance = player2.position().distanceTo(WorldUtils.centerOf(pos));
                    BlockPos pos3 = pos2;
                    this.handleAutoEater("Walking back to fishing spot " + pos + " from " + pos3 + ", distance=" + distance);
                }
                SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos);
                WalkSettings walkSettings = new WalkSettings(true, PathfindingEngine.SneakPolicy.NEAR_END);
                Runnable task = AutoLotusEaterTask::updateLotusEaterFast;
                PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, null, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> AutoLotusEaterTask.handleTextNow((java.lang.String) str)), 0.5, walkSettings), null, 10, null);
            }
        }
    }

    public static final void updateLotusEaterInternal() {
        INSTANCE.handleAutoEater("Escaped pond with etherwarp, retrying eater cave");
        EtherwarpExecutorTask.INSTANCE.stopTask();
        INSTANCE.handleEaterState(AutoLotusEaterTask.EaterState.GOING_TO_EATERS_CAVE, "escaped pond");
        INSTANCE.handleLotusEater(350L);
    }

    private void updateLotusEaterLocal() {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        InputController.INSTANCE.releaseAllInputs();
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
        this.handleEaterState(AutoLotusEaterTask.EaterState.ROTATING_TO_EATER, "reached cave");
        RotationController.invokeWithDefaults(RotationController.INSTANCE, new ViewAim(new Rotation(-90.0F, 30.0F), 5.0F), new AimSettings(0.8, false), false, 4, null);
        handleAutoLotusEaterTask(this, 0L, 1, null);
    }

    public static final Unit handleTextNow(String str) {
        INSTANCE.handleAutoEater("Return path failed, handing control back to FishingMacro");
        NebulaChatLogger.processTextSecondary("Auto Eater", "Failed to pathfind back to fishing spot.");
        INSTANCE.updateLotusEaterActive();
        return Unit.INSTANCE;
    }

    private void updateLotusEaterHelper() {
        if (!RotationController.INSTANCE.isRunning()) {
            this.handleEaterState(AutoLotusEaterTask.EaterState.OPEN_INVENTORY, "rotation finished");
            handleAutoLotusEaterTask(this, 0L, 1, null);
        }
    }

    private void handleAutoEater(String str) {
        NebulaChatLogger.logText("Auto Eater", str);
    }

    public static void handleAutoLotusEaterTaskNow(AutoLotusEaterTask autoLotusEaterTask, String str, boolean flag, int idx, Object obj) {
        if ((idx & 2) != 0) {
            flag = true;
        }
        autoLotusEaterTask.handleText(str, flag);
    }

    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        if (this.isRunning() && !active && eaterState == AutoLotusEaterTask.EaterState.DROP_FROGCOIN) {
            String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
            Iterable iterable = ITEMS;
            boolean flag;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                flag = true;
            } else {
                Iterator it = iterable.iterator();
                flag = true;
                while (it.hasNext()) {
                    Object obj = it.next();
                    String text = (String) obj;
                    if (str.startsWith(text)) {
                        flag = false;
                        break;
                    }
                }
            }
            if (!flag) {
                active = true;
                this.handleAutoEater("Received Lotus Eater response");
                this.handleAutoEater("Lotus Eater responded, returning.", true);
            }
        }
    }

    

    public static enum EaterState {

        IDLE,
        GOING_TO_EATERS_CAVE,
        ETHERWARP_OUT_OF_POND,
        ROTATING_TO_EATER,
        OPEN_INVENTORY,
        DROP_FROGCOIN,
        CLOSE_INVENTORY,
        COME_BACK;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }
}
