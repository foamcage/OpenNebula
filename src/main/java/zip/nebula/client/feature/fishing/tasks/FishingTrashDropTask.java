package zip.nebula.client.feature.fishing.tasks;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.random.Random;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
public final class FishingTrashDropTask extends SubTaskBase {

    public static final FishingTrashDropTask INSTANCE = new FishingTrashDropTask();

    public static FishingTrashDropTask.DropState dropState = FishingTrashDropTask.DropState.GOING_TO_SPOT;

    public static Pair pairValue;

    public static final List ITEMS = new ArrayList();

    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(0, DurationUnit.MILLISECONDS));

    public void handlePairValue(Pair pair, Unit unit) {
        this.setRunning(true);
        dropState = FishingTrashDropTask.DropState.GOING_TO_SPOT;
        pairValue = pair;
        ITEMS.clear();
        timeoutTimer.setBaseDuration(DurationKt.toDuration(0, DurationUnit.MILLISECONDS));
        timeoutTimer.reset();
    }

    @Override
    public void stopTask() {
        if (this.isRunning()) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            RotationController.INSTANCE.stopTask();
        }
        this.setRunning(false);
        dropState = FishingTrashDropTask.DropState.GOING_TO_SPOT;
        pairValue = null;
        ITEMS.clear();
        timeoutTimer.setBaseDuration(DurationKt.toDuration(0, DurationUnit.MILLISECONDS));
        timeoutTimer.reset();
        super.stopTask();
    }

    @Override
    public void startTask(Object obj, Object obj2) {
        this.handlePairValue((Pair) obj, (Unit) obj2);
    }

    public static final void handlePairValue(Pair pair) {
        InputController.INSTANCE.releaseAllInputs();
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
        ITEMS.clear();
        ITEMS.addAll(FishingTrashManager.INSTANCE.getItems());
        RotationController.invokeWithDefaults(RotationController.INSTANCE, new ExactAim((Rotation) pair.getSecond()), new AimSettings(0.8, false), false, 4, null);
        dropState = FishingTrashDropTask.DropState.REMOVING_TRASH;
    }

    public void handlePairValueNow(Pair pair, Unit unit) {
        if (!this.isRunning()) {
            this.handlePairValue(pair, unit);
        }
    }

    public static final Unit handleText(String str) {
        InputController.INSTANCE.releaseAllInputs();
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
        FishingMacroFeature.INSTANCE.setText("Failed to walk to trash spot");
        FishingMacroFeature.handleFishingMacroFeature(FishingMacroFeature.INSTANCE, FishingMacroFeature.MacroState.STARTING, null, 2, null);
        INSTANCE.stopTask();
        return Unit.INSTANCE;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        ItemStack stack = null;
        if (this.isRunning() && CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
            if (!MacroLifecycleManager.INSTANCE.hasState() || !Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE) || FishingMacroFeature.INSTANCE.isPaused()) {
                this.stopTask();
            } else if (pairValue == null) {
                FishingMacroFeature.handleFishingMacroFeature(FishingMacroFeature.INSTANCE, FishingMacroFeature.MacroState.STARTING, null, 2, null);
                this.stopTask();
            } else {
                Pair pair = pairValue;
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    LocalPlayer player2 = player;
                    if (dropState == FishingTrashDropTask.DropState.GOING_TO_SPOT) {
                        if (MinecraftAccessor.getInstance().gui.screen() == null) {
                            if (player2.position().distanceTo(WorldUtils.centerOf((BlockPos) pair.getFirst())) > 1.0) {
                                SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos((BlockPos) pair.getFirst());
                                WalkSettings walkSettings = new WalkSettings(PathfindingEngine.SneakPolicy.NEAR_END);
                                Runnable task = () -> FishingTrashDropTask.handlePairValue(pair);
                                PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, null, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> FishingTrashDropTask.handleText((java.lang.String) str)), walkSettings), null, 10, null);
                            } else {
                                ITEMS.clear();
                                ITEMS.addAll(FishingTrashManager.INSTANCE.getItems());
                                RotationController.invokeWithDefaults(RotationController.INSTANCE, new ExactAim((Rotation) pair.getSecond()), new AimSettings(0.8, false), false, 4, null);
                                dropState = FishingTrashDropTask.DropState.REMOVING_TRASH;
                            }
                        }
                    } else if (!RotationController.INSTANCE.isRunning()) {
                        if (ITEMS.isEmpty()) {
                            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                            FishingMacroFeature.handleFishingMacroFeature(FishingMacroFeature.INSTANCE, FishingMacroFeature.MacroState.POSITION_CENTER, null, 2, null);
                            this.stopTask();
                        } else if (Objects.equals(MobHeadTextureUtil.resolveBlockPosForEntity(player2), pair.getFirst()) && (MinecraftAccessor.getInstance().gui.screen() == null || MinecraftAccessor.getInstance().gui.screen() instanceof InventoryScreen)) {
                            if (MinecraftAccessor.getInstance().gui.screen() == null) {
                                RotationController.INSTANCE.stopTask();
                                InputController.INSTANCE.clickKey(MinecraftAccessor.getInstance().options.keyInventory);
                                timeoutTimer.setBaseDuration(DurationKt.toDuration(Random.Default.nextLong(200L, 300L), DurationUnit.MILLISECONDS));
                                timeoutTimer.reset();
                            } else {
                                int idx;
                                label74: {
                                    idx = ((Number) ITEMS.removeFirst()).intValue();
                                    player = MinecraftAccessor.getPlayer();
                                    if (player != null) {
                                        Inventory inventory = player.getInventory();
                                        if (inventory != null) {
                                            stack = inventory.getItem(idx);
                                            break label74;
                                        }
                                    }
                                    stack = null;
                                }
                                ItemStack stack2 = stack;
                                if (stack2 != null && FishingTrashManager.INSTANCE.hasItemStack(stack2)) {
                                    FishingMacroFeature.INSTANCE.setText("Removing trash from slot " + idx);
                                    SkyBlockMenuHelper.INSTANCE.updateCount(idx, 1, ContainerInput.THROW);
                                    timeoutTimer.setBaseDuration(DurationKt.toDuration(Random.Default.nextLong(250L, 350L), DurationUnit.MILLISECONDS));
                                    timeoutTimer.reset();
                                }
                            }
                        } else {
                            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                            dropState = FishingTrashDropTask.DropState.GOING_TO_SPOT;
                            timeoutTimer.setBaseDuration(DurationKt.toDuration(100, DurationUnit.MILLISECONDS));
                            timeoutTimer.reset();
                        }
                    }
                }
            }
        }
    }

    public static enum DropState {

        GOING_TO_SPOT, REMOVING_TRASH;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }
}
