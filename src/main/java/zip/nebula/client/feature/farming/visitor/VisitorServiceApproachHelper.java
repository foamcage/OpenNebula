package zip.nebula.client.feature.farming.visitor;

import java.util.Iterator;
import java.util.Objects;
import java.util.function.Predicate;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.farming.VisitorServiceTask;
import zip.nebula.client.feature.farming.VisitorsMacroFeature;
import zip.nebula.client.feature.farming.macro.FarmingToolCatalog;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.InteractionSpotFinder;
import zip.nebula.client.util.world.RaycastUtil;

public final class VisitorServiceApproachHelper {
    private VisitorServiceApproachHelper() {
    }

    public static boolean ensureContainerOrApproach(VisitorServiceTask self) {
        Screen currentScreen = MinecraftAccessor.getInstance().gui.screen();
        if (currentScreen instanceof ContainerScreen containerScreen) {
            return verifyExpectedVisitorScreen(containerScreen);
        }
        if (MinecraftAccessor.getPlayer().getAbilities().flying) {
            MinecraftAccessor.getPlayer().getAbilities().flying = false;
            MinecraftAccessor.getPlayer().onUpdateAbilities();
        }
        FarmingToolCatalog.INSTANCE.isFarmingTool();
        LivingEntity visitorEntity = VisitorServiceTask.visitorRewardModel.getEntity();
        if (visitorEntity == null) {
            return false;
        }
        EntityHitResult raycastHit = RaycastUtil.INSTANCE.raycastEntityByRotation(
            MinecraftAccessor.getPlayer().getEyePosition(),
            Rotation.COMPANION.getRotationSecondary(),
            4.0,
            (Predicate) entity -> VisitorServiceTask.matchesEntity(visitorEntity, (Entity) entity)
        );
        double eyeDistance = MinecraftAccessor.getPlayer().getEyePosition().distanceTo(visitorEntity.getEyePosition());
        if (eyeDistance > 3.0) {
            walkTowardVisitor(visitorEntity, eyeDistance);
            return false;
        }
        handleInRangeVisitor(self, visitorEntity, raycastHit, eyeDistance);
        return false;
    }

    private static boolean verifyExpectedVisitorScreen(ContainerScreen containerScreen) {
        String actualTitle = NebulaRuntime.parseTextSecondary(containerScreen.getTitle().getString());
        String expectedTitle = NebulaRuntime.parseTextSecondary(VisitorServiceTask.visitorRewardModel.getName());
        if (Objects.equals(actualTitle, expectedTitle)) {
            return true;
        }
        NebulaChatLogger.logText(
            VisitorsMacroFeature.INSTANCE.getMacroName(),
            "Closing unexpected container while opening " + VisitorServiceTask.visitorRewardModel.getName() + ": " + actualTitle
        );
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        return false;
    }

    private static void walkTowardVisitor(LivingEntity visitorEntity, double eyeDistance) {
        if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            String centerDist = NebulaRuntime.formatTextAlt(MinecraftAccessor.getPlayer().distanceTo(visitorEntity));
            String eyeDist = NebulaRuntime.formatText(eyeDistance);
            String playerPos = NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().position());
            String targetPos = NebulaRuntime.resolveTextEntry(visitorEntity.position());
            NebulaChatLogger.logText(
                VisitorsMacroFeature.INSTANCE.getMacroName(),
                "Walking to " + VisitorServiceTask.visitorRewardModel.getName()
                    + ": centerDistance=" + centerDist
                    + ", eyeDistance=" + eyeDist
                    + ", player=" + playerPos
                    + ", target=" + targetPos
            );
        }
        if (!startEntityPath(visitorEntity)) {
            NebulaChatLogger.logText(
                VisitorsMacroFeature.INSTANCE.getMacroName(),
                "Path executor failed to start for " + VisitorServiceTask.visitorRewardModel.getName()
            );
        }
    }

    public static boolean startEntityPath(LivingEntity livingEntity) {
        SpatialTarget spatialTarget = SpatialTargetFactory.fromEntity(livingEntity);
        MacroTravelSettings travelConfig = VisitorsMacroFeature.INSTANCE.getTravelConfig();
        PathfindingEngine.Settings pathSettings = new PathfindingEngine.Settings(2.5, livingEntity.getEyePosition());
        PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            travelConfig,
            pathSettings,
            null,
            8,
            null
        );
        return PathfindingEngine.INSTANCE.hasPathfindingEngine();
    }

    private static void handleInRangeVisitor(
        VisitorServiceTask self,
        LivingEntity visitorEntity,
        EntityHitResult raycastHit,
        double eyeDistance
    ) {
        boolean tooClose = (double) MinecraftAccessor.getPlayer().distanceTo(visitorEntity) < 1.3;
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine() && !tooClose) {
            String centerDist = NebulaRuntime.formatTextAlt(MinecraftAccessor.getPlayer().distanceTo(visitorEntity));
            String eyeDist = NebulaRuntime.formatText(eyeDistance);
            NebulaChatLogger.logText(
                VisitorsMacroFeature.INSTANCE.getMacroName(),
                "Visitor is within reach, stopping path: visitor=" + VisitorServiceTask.visitorRewardModel.getName()
                    + ", centerDistance=" + centerDist
                    + ", eyeDistance=" + eyeDist
            );
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        if (tooClose && (PathfindingEngine.INSTANCE.hasPathfindingEngine() || retreatFromCloseVisitor(visitorEntity))) {
            return;
        }
        aimOrInteractWithVisitor(self, visitorEntity, raycastHit, eyeDistance);
    }

    private static void aimOrInteractWithVisitor(
        VisitorServiceTask self,
        LivingEntity visitorEntity,
        EntityHitResult raycastHit,
        double eyeDistance
    ) {
        if (RotationController.INSTANCE.isRunning()) {
            return;
        }
        Rotation desiredRot = Rotation.Companion.invokeWithDefaultsSecondary(
            Rotation.COMPANION,
            visitorEntity.getEyePosition(),
            null,
            2,
            null
        );
        float angleError = Rotation.COMPANION.getRotationSecondary().computeDistance(desiredRot);
        Entity hitEntity = raycastHit != null ? raycastHit.getEntity() : null;
        if (!(angleError > 10.0F) && Objects.equals(hitEntity, visitorEntity)) {
            attackVisitorEntity(self, visitorEntity);
            return;
        }
        Integer raytraceId = extractHitEntityId(raycastHit);
        Integer clientTargetId = extractClientCrosshairEntityId();
        NebulaChatLogger.logText(
            VisitorsMacroFeature.INSTANCE.getMacroName(),
            "Rotating to " + VisitorServiceTask.visitorRewardModel.getName()
                + ": rotationError=" + NebulaRuntime.formatTextAlt(angleError)
                + ", raytraceTarget=" + raytraceId
                + ", clientTarget=" + clientTargetId
                + ", eyeDistance=" + NebulaRuntime.formatText(eyeDistance)
        );
        AimSettings aimSettings = new AimSettings(
            0.5,
            true,
            false,
            null,
            null,
            () -> VisitorServiceTask.processEntity(visitorEntity),
            24,
            null
        );
        RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new EntityAim(visitorEntity, 0.85, 4.0),
            aimSettings,
            false,
            4,
            null
        );
    }

    public static boolean retreatFromCloseVisitor(LivingEntity livingEntity) {
        Sequence spots = SequencesKt.shuffled(
            InteractionSpotFinder.findCandidateSpotsDefault(
                InteractionSpotFinder.INSTANCE,
                livingEntity.position(),
                livingEntity.getEyePosition(),
                0.0F,
                4,
                null
            )
        );
        Vec3 chosenSpot = findReachableInteractionSpot(spots, livingEntity);
        if (chosenSpot == null) {
            return false;
        }
        String centerDist = NebulaRuntime.formatTextAlt(MinecraftAccessor.getPlayer().distanceTo(livingEntity));
        NebulaChatLogger.logText(
            VisitorsMacroFeature.INSTANCE.getMacroName(),
            "Too close to " + VisitorServiceTask.visitorRewardModel.getName()
                + " (centerDistance=" + centerDist + "), walking to " + NebulaRuntime.resolveTextEntry(chosenSpot)
        );
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromVec3(chosenSpot),
            null,
            new PathfindingEngine.Settings(livingEntity.getEyePosition(), false),
            null,
            10,
            null
        );
        return true;
    }

    private static Vec3 findReachableInteractionSpot(Sequence spots, LivingEntity livingEntity) {
        double eyeHeight = MinecraftAccessor.getPlayer().getEyeHeight();
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        Iterator it = spots.iterator();
        while (it.hasNext()) {
            Vec3 candidate = (Vec3) it.next();
            boolean inEyeRange = candidate.add(0.0, eyeHeight, 0.0).distanceTo(livingEntity.getEyePosition()) < 3.0;
            if (inEyeRange && PathfindingEngine.canPathfindingEngine(
                PathfindingEngine.INSTANCE,
                playerPos,
                candidate,
                2000,
                0.0F,
                false,
                24,
                null
            )) {
                return candidate;
            }
        }
        return null;
    }

    public static void attackVisitorEntity(VisitorServiceTask self, LivingEntity livingEntity) {
        if (!self.isRunning()) {
            return;
        }
        LivingEntity expectedEntity = VisitorServiceTask.visitorRewardModel != null
            ? VisitorServiceTask.visitorRewardModel.getEntity()
            : null;
        if (expectedEntity != livingEntity || MinecraftAccessor.getInstance().gui.screen() != null) {
            return;
        }
        if (!CooldownTimer.hasElapsedWithDefaults(VisitorServiceTask.contextSecondary, false, 1, null)) {
            return;
        }
        if (!HotbarSlotStack.INSTANCE.isState()) {
            return;
        }
        Integer clientTargetId = extractClientCrosshairEntityId();
        String eyeDist = NebulaRuntime.formatText(
            MinecraftAccessor.getPlayer().getEyePosition().distanceTo(livingEntity.getEyePosition())
        );
        String heldItem = SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getMainHandItem());
        NebulaChatLogger.logText(
            VisitorsMacroFeature.INSTANCE.getMacroName(),
            "Left-clicking " + VisitorServiceTask.visitorRewardModel.getName()
                + ": clientTarget=" + clientTargetId
                + ", eyeDistance=" + eyeDist
                + ", heldItem=" + heldItem
        );
        InputController.INSTANCE.leftClick();
        VisitorServiceTask.contextSecondary.reset();
    }

    private static Integer extractHitEntityId(EntityHitResult hitResult) {
        if (hitResult == null) {
            return null;
        }
        Entity entity = hitResult.getEntity();
        return entity != null ? entity.getId() : null;
    }

    private static Integer extractClientCrosshairEntityId() {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if (hitResult instanceof EntityHitResult entityHit) {
            Entity entity = entityHit.getEntity();
            return entity != null ? entity.getId() : null;
        }
        return null;
    }
}
