package zip.nebula.client.feature.fishing.tasks;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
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
import zip.nebula.client.feature.fishing.AutoBaitTask;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
public final class AutoRainTask extends SubTaskBase {

    public static final AutoRainTask INSTANCE = new AutoRainTask();

    public static AutoRainTask.RainState rainState = AutoRainTask.RainState.IDLE;

    public static int counter;

    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(250, DurationUnit.MILLISECONDS));

    public static final Vec3 TARGET_POSITION = new Vec3(-304.5, 76.0, -77.5);

    public static final Vec3 ACTIVE_TARGET_POSITION = new Vec3(-304.5, 77.55, -79.5);

    public static final AABB REGION_BOUNDS = new AABB(-285.0, 70.0, -87.0, -327.0, 103.0, -30.0);

    @Override
    public void stopTask() {
        if (this.isRunning()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            RotationController.INSTANCE.stopTask();
        }
        this.setRunning(false);
        rainState = AutoRainTask.RainState.IDLE;
        counter = 0;
        super.stopTask();
    }

    @Override
    public void startTask(Object obj, Object obj2) {
        this.handleResult((Unit) obj, (Unit) obj2);
    }

    public static final void handleRemotePlayer(RemotePlayer remotePlayer) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            if (remotePlayer != null || RaycastUtil.raycastEntityByRotationDefault(RaycastUtil.INSTANCE, player2.getEyePosition(), Rotation.COMPANION.getRotationSecondary(), 3.8, null, 8, null) != null) {
                InputController.INSTANCE.leftClick();
            }
            timeoutTimer.setBaseDuration(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
            timeoutTimer.reset();
        }
    }

    private RemotePlayer resolveRemotePlayer() {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level != null) {
            List list = level.players();
            if (list != null) {
                Iterable iterable = list;
                Collection list2 = new ArrayList();
                for (Object item : iterable) {
                    if (item instanceof RemotePlayer) {
                        list2.add(item);
                    }
                }
                Iterable iterable2 = (List) list2;
                Collection list3 = new ArrayList();
                for (Object item2 : iterable2) {
                    RemotePlayer remotePlayer = (RemotePlayer) item2;
                    if (MobHeadTextureUtil.matchesPlayerSecondary(remotePlayer) && remotePlayer.getEyePosition().distanceTo(ACTIVE_TARGET_POSITION) < 1.0) {
                        list3.add(item2);
                    }
                }
                Iterable iterable3 = (List) list3;
                Iterator it = iterable3.iterator();
                Object obj;
                if (!it.hasNext()) {
                    obj = null;
                } else {
                    Object item3 = it.next();
                    if (!it.hasNext()) {
                        obj = item3;
                    } else {
                        RemotePlayer remotePlayer2 = (RemotePlayer) item3;
                        double distance = remotePlayer2.getEyePosition().distanceTo(ACTIVE_TARGET_POSITION);
                        do {
                            Object item4 = it.next();
                            RemotePlayer remotePlayer3 = (RemotePlayer) item4;
                            double distance2 = remotePlayer3.getEyePosition().distanceTo(ACTIVE_TARGET_POSITION);
                            if (Double.compare(distance, distance2) > 0) {
                                item3 = item4;
                                distance = distance2;
                            }
                        } while (it.hasNext());
                        obj = item3;
                    }
                }
                return (RemotePlayer) obj;
            }
        }
        return null;
    }

    public void handleResult(Unit unit, Unit unit2) {
        this.setRunning(true);
        rainState = AutoRainTask.RainState.GOING_TO_VANESSA;
    }

    public final boolean isAutoRain() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        } else {
            LocalPlayer player2 = player;
            if (!this.isRunning()) {
                if (FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.NORMAL) && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_PARK && FishingMacroFeature.INSTANCE.getAutoRain()) {
                    ClientLevel level = MinecraftAccessor.getLevel();
                    if ((level != null ? level.rainLevel : 1.0F) <= 0.2F && REGION_BOUNDS.contains(player2.position()) && SkyBlockProfileTracker.INSTANCE.getAmount() > 5000.0) {
                        return true;
                    }
                }
                return false;
            } else {
                return true;
            }
        }
    }

    private void handleAutoRain(String str) {
        NebulaChatLogger.processTextSecondary("Auto Rain", str);
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopTask();
        this.stopTask();
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        int idx = 0;
        if (this.isRunning()) {
            if (!MacroLifecycleManager.INSTANCE.hasState() || !Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE) || FishingMacroFeature.INSTANCE.isPaused()) {
                this.handleAutoRain("Fishing macro is not running");
            } else if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                if (AutoBaitTask.INSTANCE.isRunning()) {
                    this.handleAutoRain("AutoBait is running");
                } else {
                    switch(rainState) {
                        case IDLE:
                            this.handleResult(Unit.INSTANCE, Unit.INSTANCE);
                            break;
                        case GOING_TO_VANESSA:
                            double distance = MinecraftAccessor.getPlayer().position().distanceTo(ACTIVE_TARGET_POSITION);
                            if (distance < 3.8) {
                                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                                rainState = AutoRainTask.RainState.BUYING_RAIN;
                                timeoutTimer.setBaseDuration(DurationKt.toDuration(250, DurationUnit.MILLISECONDS));
                                timeoutTimer.reset();
                            } else if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                                PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromVec3(TARGET_POSITION), null, new PathfindingEngine.Settings(((Runnable) AutoRainTask::updateAutoRain), ((kotlin.jvm.functions.Function1) str -> AutoRainTask.handleAutoRainNow((java.lang.String) str))), null, 10, null);
                            }
                            break;
                        case BUYING_RAIN:
                            if (counter >= FishingMacroFeature.INSTANCE.getRainPurchaseAmount().intValue()) {
                                rainState = AutoRainTask.RainState.FINISHING;
                                return;
                            }
                            if (MinecraftAccessor.getPlayer().position().distanceTo(ACTIVE_TARGET_POSITION) >= 3.8) {
                                NebulaChatLogger.processTextSecondary("Auto Rain", "Lost reach to Vanessa!");
                                rainState = AutoRainTask.RainState.GOING_TO_VANESSA;
                                return;
                            }
                            if (RotationController.INSTANCE.isRunning()) {
                                return;
                            }
                            if (MinecraftAccessor.getInstance().gui.screen() == null) {
                                RemotePlayer remotePlayer = this.resolveRemotePlayer();
                                RotationTarget rotationTarget;
                                if (remotePlayer != null) {
                                    rotationTarget = new EntityAim(remotePlayer, 0.85, 3.8);
                                } else {
                                    rotationTarget = new PositionAim(ACTIVE_TARGET_POSITION);
                                }
                                RotationTarget rotationTarget2 = rotationTarget;
                                RotationController.invokeWithDefaults(RotationController.INSTANCE, rotationTarget2, new AimSettings(0.0, true, false, null, null, ((Runnable) () -> AutoRainTask.handleRemotePlayer(remotePlayer)), 25, null), false, 4, null);
                            } else {
                                String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
                                if (textAlt == null) {
                                    return;
                                }
                                String text = textAlt;
                                if (text.startsWith("Vanessa")) {
                                    List items = SkyBlockMenuHelper.INSTANCE.getItems();
                                    if (items == null) {
                                        return;
                                    }
                                    List list = items;
                                    int index = 0;
                                    int index2 = 0;
                                    Iterator it = list.iterator();
                                    idx = -1;
                                    while (it.hasNext()) {
                                        Object obj = it.next();
                                        ItemStack stack = (ItemStack) obj;
                                        if (NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()).contains("The Rainmaker")) {
                                            idx = index2;
                                            break;
                                        }
                                        index2++;
                                    }
                                    int index3 = idx;
                                    if (index3 < 0) {
                                        return;
                                    }
                                    String text2 = NebulaRuntime.parseTextSecondary(KotlinStringUtils.joinToString(SkyBlockItemUtils.resolveItems((ItemStack) list.get(index3)), " "));
                                    if (text2.contains("Can't afford rain!")) {
                                        rainState = AutoRainTask.RainState.FINISHING;
                                    } else if (text2.contains("Click to make rain!")) {
                                        SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, index3, 0, null, 4, null);
                                        index = counter++;
                                        timeoutTimer.setBaseDuration(DurationKt.toDuration(750, DurationUnit.MILLISECONDS));
                                        timeoutTimer.reset();
                                    } else {
                                        NebulaChatLogger.processTextSecondary("Auto Rain", "Failed to buy rain!");
                                        rainState = AutoRainTask.RainState.FINISHING;
                                    }
                                } else {
                                    SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                                    timeoutTimer.setBaseDuration(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
                                    timeoutTimer.reset();
                                }
                            }
                            break;
                        case FINISHING:
                            if (counter == 0) {
                                NebulaChatLogger.processTextSecondary("Auto Rain", "Can't afford rain!");
                            } else {
                                NebulaChatLogger.processTextAlternate("Auto Rain", "Bought rain for " + counter + " minutes, spent " + counter * 5000 + " coins.");
                            }
                            if (MinecraftAccessor.getInstance().gui.screen() != null) {
                                SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                            }
                            rainState = AutoRainTask.RainState.GOING_BACK;
                            timeoutTimer.setBaseDuration(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
                            timeoutTimer.reset();
                            break;
                        case GOING_BACK:
                            FishingMacroFeature.handleFishingMacroFeature(FishingMacroFeature.INSTANCE, FishingMacroFeature.MacroState.POSITION_CENTER, null, 2, null);
                            this.stopTask();
                            break;
                        default:
                            throw new NoWhenBranchMatchedException();
                    }
                }
            }
        }
    }

    public void handleResultNow(Unit unit, Unit unit2) {
        if (!this.isRunning()) {
            this.handleResult(unit, unit2);
        }
    }

    public static final Unit handleAutoRainNow(String str) {
        NebulaChatLogger.processTextSecondary("Auto Rain", "Failed to pathfind to Vanessa!");
        rainState = AutoRainTask.RainState.GOING_BACK;
        return Unit.INSTANCE;
    }

    public static final void updateAutoRain() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            if (player2.position().distanceTo(ACTIVE_TARGET_POSITION) < 3.8) {
                rainState = AutoRainTask.RainState.BUYING_RAIN;
            } else {
                NebulaChatLogger.processTextSecondary("Auto Rain", "Failed to reach Vanessa!");
                rainState = AutoRainTask.RainState.GOING_BACK;
            }
            timeoutTimer.setBaseDuration(DurationKt.toDuration(250, DurationUnit.MILLISECONDS));
            timeoutTimer.reset();
        }
    }

    

    public static enum RainState {

        IDLE, GOING_TO_VANESSA, BUYING_RAIN, FINISHING, GOING_BACK;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }
}
