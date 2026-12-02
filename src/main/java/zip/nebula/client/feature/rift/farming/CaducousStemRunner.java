package zip.nebula.client.feature.rift.farming;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.world.entity.item.ItemEntity;
import zip.nebula.client.feature.rift.CaducousStemMacroFeature.MacroState;
import zip.nebula.client.feature.rift.CaducousStemMacroFeature.StemTarget;
import zip.nebula.client.feature.rift.CaducousStemMacroFeature;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.DropsPickerTask;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.KeyMovementController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class CaducousStemRunner {
    private CaducousStemRunner() {
    }

    public static void walkToSideStandSpot(CaducousStemMacroFeature macro, StemTarget current) {
        BlockPos levelPos = current.getLevelsTopDown().get(CaducousStemMacroFeature.counter);
        if (CaducousStemScanner.computeStemAim(levelPos, MinecraftAccessor.getPlayer().getEyePosition()) != null) {
            NebulaChatLogger.logText(macro.getMacroName(), "Cancelling walking and attacking");
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            macro.transitionToStateInternal(MacroState.AttackLevel);
            return;
        }
        BlockPos stand = CaducousStemMacroFeature.targetPos != null
            ? CaducousStemMacroFeature.targetPos
            : CaducousStemScanner.findSideWalkStandPos(current, levelPos, CaducousStemMacroFeature.TRACKED_SET);
        if (stand == null) {
            CaducousStemMacroFeature.lookupCache.put(current.getBase(), Unit.INSTANCE);
            macro.clearTargetStateInternal();
            macro.transitionToStateInternal(MacroState.FindStem);
            return;
        }
        CaducousStemMacroFeature.targetPos = stand;
        WalkSettings walkSettings = new WalkSettings(
            new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.75, 0.0, false, 111, null),
            PathfindingEngine.SneakPolicy.NEVER
        );
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            () -> CaducousStemMacroFeature.handleBlockPosNow(stand),
            (Function1<Object, Object>) reason -> CaducousStemMacroFeature.collectBlockPosAlt(stand, (String) reason),
            0.4,
            WorldUtils.centerOf(levelPos),
            walkSettings
        );
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromBlockPos(stand),
            null,
            settings,
            null,
            10,
            null
        );
    }

    public static void walkIntoTopDownColumn(CaducousStemMacroFeature macro, StemTarget current) {
        BlockPos floorPos = current.getBase().below();
        WalkSettings walkSettings = new WalkSettings(
            new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.75, 0.0, false, 111, null),
            PathfindingEngine.SneakPolicy.NEVER
        );
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            CaducousStemMacroFeature::updateStemMacroStep,
            (Function1<Object, Object>) reason -> CaducousStemMacroFeature.collectStemTarget(current, (String) reason),
            0.5,
            WorldUtils.topCenterOf(floorPos),
            walkSettings
        );
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromBlockPos(floorPos),
            null,
            settings,
            null,
            10,
            null
        );
        if (Objects.equals(MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer()), floorPos)) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            macro.transitionToStateInternal(MacroState.AttackLevel);
            CaducousStemMacroFeature.rotationHandle = RotationController.invokeWithDefaults(
                RotationController.INSTANCE,
                new BlockAim(floorPos),
                new AimSettings(0.75),
                false,
                4,
                null
            );
        }
    }

    public static void tickTopDownAttack(CaducousStemMacroFeature macro, StemTarget current) {
        BlockPos floorPos = current.getBase().below();
        if (MinecraftAccessor.getPlayer().onGround()
            && !Objects.equals(MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer()), floorPos)) {
            macro.transitionToStateInternal(MacroState.MoveToStem);
            return;
        }
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        KeyMovementController.applyKeyStatesDefault(
            CaducousStemMacroFeature.strafeTimer,
            null,
            null,
            null,
            null,
            true,
            null,
            null,
            111,
            null
        );
        Integer highestIdx = CaducousStemScanner.findHighestRemainingLevelIndex(current);
        if (highestIdx == null) {
            macro.releaseAttackIfActiveInternal();
            macro.beginWaitingForDropsInternal();
            return;
        }
        CaducousStemMacroFeature.counter = highestIdx;
        if (!CaducousStemScanner.isCrosshairOnBlock(floorPos)) {
            CaducousStemMacroFeature.rotationHandle = RotationController.invokeWithDefaults(
                RotationController.INSTANCE,
                new BlockAim(floorPos),
                new AimSettings(0.75, true, false, null, null, null, 60, null),
                false,
                4,
                null
            );
        }
        InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
        CaducousStemMacroFeature.active = true;
    }

    public static void tickSideWalkAttack(CaducousStemMacroFeature macro, StemTarget current) {
        Integer highestIdx = CaducousStemScanner.findHighestRemainingLevelIndex(current);
        if (highestIdx == null) {
            macro.releaseAttackIfActiveInternal();
            macro.beginWaitingForDropsInternal();
            return;
        }
        if (highestIdx != CaducousStemMacroFeature.counter) {
            macro.releaseAttackIfActiveInternal();
            CaducousStemMacroFeature.counter = highestIdx;
            CaducousStemMacroFeature.targetPos = null;
            macro.transitionToStateInternal(MacroState.MoveToStem);
            return;
        }
        BlockPos levelPos = current.getLevelsTopDown().get(CaducousStemMacroFeature.counter);
        if (!CaducousStemScanner.isStemBlockAt(levelPos)) {
            macro.releaseAttackIfActiveInternal();
            return;
        }
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        Rotation aim = CaducousStemScanner.computeStemAim(levelPos, MinecraftAccessor.getPlayer().getEyePosition());
        if (aim != null && CaducousStemScanner.isCrosshairOnBlock(levelPos)) {
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
            CaducousStemMacroFeature.active = true;
            return;
        }
        macro.releaseAttackIfActiveInternal();
        if (aim != null) {
            CaducousStemMacroFeature.rotationHandle = RotationController.invokeWithDefaults(
                RotationController.INSTANCE,
                new BlockAim(levelPos, 3.75),
                new AimSettings(0.75, true, false, null, CaducousStemMacroFeature::updateStemMacroNow, null, 44, null),
                false,
                4,
                null
            );
        } else {
            macro.rejectCurrentStandAndRewalkInternal();
        }
    }

    public static void tickWaitForDrops(CaducousStemMacroFeature macro) {
        macro.releaseAttackIfActiveInternal();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopTask();
        CaducousStemMacroFeature.strafeTimer.releaseMovementKeys(true);
        StemTarget current = CaducousStemMacroFeature.stemTarget;
        if (current == null) {
            macro.transitionToStateInternal(MacroState.FindStem);
            return;
        }
        CaducousStemScanner.collectNearbyStemDrops(current, CaducousStemMacroFeature.ACTIVE_ITEMS);
        if (!CaducousStemMacroFeature.ACTIVE_ITEMS.isEmpty()) {
            macro.transitionToStateInternal(MacroState.CollectDrops);
            List<ItemEntity> dropSnapshot = new ArrayList<>(CaducousStemMacroFeature.ACTIVE_ITEMS);
            DropsPickerTask.INSTANCE.processTargetPrimary(
                new DropsPickerTask.DropsPickerTarget(dropSnapshot),
                new DropsPickerTask.DropsPickerSettings(true, CaducousStemMacroFeature::resetStemMacro)
            );
            return;
        }
        if (CooldownTimer.hasElapsedWithDefaults(CaducousStemMacroFeature.timeoutTimer, false, 1, null)) {
            macro.clearTargetStateInternal();
            macro.transitionToStateInternal(MacroState.FindStem);
        }
    }

    public static void onBlockUpdate(CaducousStemMacroFeature macro, StemTarget current, ClientboundBlockUpdatePacket packet) {
        if (macro.getModeInternal() == 1) {
            onTopDownBlockUpdate(macro, current, packet);
        } else {
            onSideWalkBlockUpdate(macro, current, packet);
        }
    }

    private static void onTopDownBlockUpdate(
        CaducousStemMacroFeature macro,
        StemTarget current,
        ClientboundBlockUpdatePacket packet
    ) {
        BlockPos updatedPos = packet.getPos();
        if (!current.getLevelsTopDown().contains(updatedPos) || CaducousStemScanner.isStemBlock(packet.getBlockState())) {
            return;
        }
        NebulaChatLogger.logText(
            macro.getMacroName(),
            "Stem " + current.getBase() + ", top-down level " + updatedPos + " got block update"
        );
        current.getLevelsTopDown().remove(updatedPos);
        if (Objects.equals(updatedPos, current.getBase())) {
            macro.beginWaitingForDropsInternal();
            return;
        }
        Integer nextIdx = CaducousStemScanner.findHighestRemainingLevelIndex(current);
        if (nextIdx != null) {
            CaducousStemMacroFeature.counter = nextIdx;
        } else {
            macro.beginWaitingForDropsInternal();
        }
    }

    private static void onSideWalkBlockUpdate(
        CaducousStemMacroFeature macro,
        StemTarget current,
        ClientboundBlockUpdatePacket packet
    ) {
        BlockPos updatedPos = packet.getPos();
        BlockPos expected = CollectionsKt.getOrNull(current.getLevelsTopDown(), CaducousStemMacroFeature.counter);
        if (!Objects.equals(updatedPos, expected) || CaducousStemScanner.isStemBlock(packet.getBlockState())) {
            return;
        }
        NebulaChatLogger.logText(
            macro.getMacroName(),
            "Stem " + current.getBase() + ", level " + CaducousStemMacroFeature.counter + " got block update"
        );
        macro.releaseAttackIfActiveInternal();
        current.getLevelsTopDown().remove(updatedPos);
        Integer nextIdx = CaducousStemScanner.findHighestRemainingLevelIndex(current);
        if (nextIdx != null) {
            CaducousStemMacroFeature.counter = nextIdx;
            macro.transitionToStateInternal(MacroState.MoveToStem);
        } else {
            macro.beginWaitingForDropsInternal();
        }
    }
}
