package zip.nebula.client.feature.hunting;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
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
import zip.nebula.client.feature.hunting.hud.FloorDropHudView;
import zip.nebula.client.feature.hunting.shard.FloorDropHelper;
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class FloorDropFeature extends MacroBase implements FeatureBase {

    public static final FloorDropFeature INSTANCE = new FloorDropFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(FloorDropFeature.class, "showHud", "getShowHud()Z", 0)
    };
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );
    public static final KeybindSetting component = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle " + INSTANCE.getMacroName(),
        null,
        (Function1) boolVal -> handleFloorDrop(((Boolean) boolVal).booleanValue()),
        null,
        null,
        52,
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
    public static final List ITEMS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE,
            "Floor Drop Stats",
            null,
            (Function0) FloorDropFeature::shouldFloorDrop,
            null,
            FloorDropHudSingletons.INSTANCE.getComposableContent(),
            10,
            null
        )
    );
    public static final InputController.CpsClicker entryComparator = new InputController.CpsClicker(5, 7);
    public static final Set<BlockPos> TRACKED_SET = new LinkedHashSet<>();
    public static final Regex NUMERIC_REGEX = new Regex(
        "^FLOOR DROP! You found (?:\\+([\\d,]+) )?(.+?)(?: x([\\d,]+))? on the ground!$"
    );
    public static BlockPos targetPos;
    public static boolean active;
    public static RotationHandle rotationHandle;
    public static final SnapshotStateList<FloorDrop> snapshotStateList = SnapshotStateKt.mutableStateListOf();
    public static final MacroStatsTracker.NamedEntry shardsStat = INSTANCE.getSessionStats().getText("Shards");

    public FloorDropFeature() {
        super("Floor Drop", HuntingModule.INSTANCE, null, 0L, 12, null);
    }

    public static final boolean canFloorDropFeature(FloorDropFeature floorDropFeature, BlockPos pos) {
        return FloorDropHelper.isInIcyBiome(pos);
    }

    public static final boolean shouldFloorDrop() {
        return INSTANCE.getShowHud();
    }

    public static final Unit handleFloorDrop(boolean enabled) {
        if (enabled) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (active) {
            return;
        }
        Set<BlockPos> candidates = MudwormEspFeature.INSTANCE.collectTrackedSet(TRACKED_SET);
        if (targetPos == null || !candidates.contains(targetPos)) {
            targetPos = FloorDropHelper.selectBestDropTarget(candidates);
            entryComparator.reset();
        }
        if (targetPos == null) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        this.tickTargetInteraction(targetPos);
    }

    private void tickTargetInteraction(BlockPos currentTarget) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Rotation rotation = FloorDropHelper.resolveDirectRotation(currentTarget);
        boolean canInteract = rotation != null
            && player.onGround()
            && !player.onClimbable()
            && !player.isInWater();
        if (!canInteract) {
            if (rotationHandle != null) {
                rotationHandle.processTarget();
                rotationHandle = null;
            }
            PathfindingEngine.handlePathfindingEngineAlt(
                PathfindingEngine.INSTANCE,
                SpatialTargetFactory.fromBlockPos(currentTarget),
                null,
                new PathfindingEngine.Settings(WorldUtils.topCenterOf(currentTarget)),
                null,
                10,
                null
            );
            return;
        }
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        BlockPos hitPos = hitResult instanceof BlockHitResult blockHit ? blockHit.getBlockPos() : null;
        if (Objects.equals(hitPos, currentTarget) && entryComparator.tickLeftClick()) {
            active = true;
            return;
        }
        rotationHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new BlockAim(currentTarget, player.blockInteractionRange()),
            null,
            false,
            6,
            null
        );
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String message = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        MatchResult match = NUMERIC_REGEX.matchEntire(message);
        if (match == null) {
            return;
        }
        String prefixCount = match.getGroupValues().get(1);
        String rawCount = prefixCount.isEmpty() ? match.getGroupValues().get(3) : prefixCount;
        Integer parsed = StringsKt.toIntOrNull(rawCount.replace(",", ""));
        int count = parsed != null ? parsed.intValue() : 1;
        snapshotStateList.add(new FloorDrop(match.getGroupValues().get(2), count));
        if (snapshotStateList.size() > 10) {
            snapshotStateList.removeFirst();
        }
        shardsStat.applyDistance((double) count);
        if (active) {
            if (targetPos != null) {
                TRACKED_SET.add(targetPos);
            }
            this.clearRuntimeState();
        }
    }

    public final MacroStatsTracker.NamedEntry getShardsStat() {
        return shardsStat;
    }

    public final SnapshotStateList<FloorDrop> getSnapshotStateList() {
        return snapshotStateList;
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    @Override
    public void resetTransientState() {
        TRACKED_SET.clear();
        snapshotStateList.clear();
        this.clearRuntimeState();
    }

    @Override
    public void clearRuntimeState() {
        targetPos = null;
        active = false;
        entryComparator.reset();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopTask();
        rotationHandle = null;
    }

    @Override
    public void onDisable() {
        this.resetTransientState();
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return component;
    }

    @Override
    public boolean onEnable() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.SAFARI) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "You must be on Safari Island.");
            return false;
        }
        NebulaChatLogger.processTextPrimary(
            this.getMacroName(),
            "This is a very basic macro. It\u2019s not meant to do the whole job for you. Keep an eye on it, especially in the Icy Biome."
        );
        this.resetTransientState();
        return true;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public List getFeatureSettings() {
        return ITEMS;
    }

    public record FloorDrop(String name, int amount) {

        public String getName() {
            return this.name;
        }

        public int getAmount() {
            return this.amount;
        }
    }

    public static final class FloorDropHudSingletons {

        public static final FloorDropHudSingletons INSTANCE = new FloorDropHudSingletons();
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
            477323168,
            false,
            (Function2) (composer, number) -> renderDropHud(
                (Composer) composer,
                ((Number) number).intValue()
            )
        );

        public final Function2 getComposableContent() {
            return composableContent;
        }

        public static final Unit renderDropHud(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                FloorDropHudView.renderFloorDrop(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
