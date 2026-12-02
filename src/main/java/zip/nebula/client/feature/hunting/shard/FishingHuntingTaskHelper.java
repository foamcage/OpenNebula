package zip.nebula.client.feature.hunting.shard;

import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fish.Cod;
import net.minecraft.world.entity.animal.fish.Pufferfish;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.StraightLineWeaponHandler;
import zip.nebula.client.feature.hunting.FishingHuntingFeature;
import zip.nebula.client.feature.hunting.HuntingAntiStuck;
import zip.nebula.client.feature.hunting.MoongladeMarshTracersFeature;
import zip.nebula.client.feature.hunting.hud.ShardCaptureTracker;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class FishingHuntingTaskHelper {
    private FishingHuntingTaskHelper() {
    }

    public static void engageTarget(
        FishingHuntingFeature self,
        LivingEntity entity,
        boolean isSurfacing,
        double rotationMultiplier
    ) {
        Integer netSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "FISHING_NET" });
        if (netSlot == null) {
            NebulaChatLogger.processTextSecondary(
                self.getMacroName(),
                "You don't have a Fishing Net in your hotbar!"
            );
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        HotbarSlotStack.invokeWithDefaults(
            HotbarSlotStack.INSTANCE,
            netSlot.intValue(),
            self.getMacroName(),
            null,
            4,
            null
        );
        NebulaChatLogger.logText(
            self.getMacroName(),
            "Catching " + MoongladeMarshTracersFeature.INSTANCE.formatText(entity)
                + " at " + entity.blockPosition()
        );
        FishingHuntingFeature.factor = null;
        ObjectRef<Vec3> velocityRef = new ObjectRef<>();
        velocityRef.element = entity.position().subtract(entity.xo, entity.yo, entity.zo);
        StraightLineWeaponHandler.StraightLineWeaponSettings weaponSettings =
            new StraightLineWeaponHandler.StraightLineWeaponSettings(
                FishingHuntingFeature.threshold - 1.0,
                entity instanceof Pufferfish ? 12.5 : 0.0,
                false,
                false,
                null,
                false,
                0.0,
                (Function1) target -> FishingHuntingController.computeLeadOffset(
                    velocityRef.element,
                    (LivingEntity) target
                ),
                true,
                124,
                null
            );
        FishingHuntingFeature.FishingNetWeaponHandler weaponHandler =
            new FishingHuntingFeature.FishingNetWeaponHandler(velocityRef, isSurfacing, weaponSettings);
        RotationSettings rotationSettings = new RotationSettings(
            rotationMultiplier,
            true,
            false,
            null,
            null,
            null,
            null,
            124,
            null
        );
        Runnable skipCallback = () -> NebulaRuntime.processCompletionCallbackSecondary(
            () -> FishingHuntingFeature.recordLivingEntity(entity)
        );
        FireVeilController.CombatSettings combatSettings = new FireVeilController.CombatSettings(
            weaponHandler,
            false,
            false,
            false,
            false,
            isSurfacing,
            false,
            rotationSettings,
            null,
            FishingHuntingFeature.ACTIVE_ITEMS,
            null,
            PathfindingEngine.INSTANCE::updatePathfindingEngineNow,
            skipCallback,
            skipCallback,
            entity instanceof Cod ? null : skipCallback,
            null,
            null,
            99678,
            null
        );
        FireVeilController.INSTANCE.executeFireVeilCycle(
            CombatTargetExtensions.asCombatTarget(entity),
            combatSettings
        );
    }

    public static void tickClientStart(
        FishingHuntingFeature self,
        double surfaceAtBubbles,
        boolean aotvToSurface,
        double rotationMultiplier,
        int minY
    ) {
        if (SkyBlockMenuHelper.INSTANCE.getTextAlt() != null) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            return;
        }
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GALATEA || self.isPaused()) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || HuntingAntiStuck.INSTANCE.isReady()) {
            return;
        }
        if (isIdleStuck(player)) {
            HuntingAntiStuck.INSTANCE.applyLabel(
                "no throw and no swimming off from " + player.blockPosition() + " for 15 seconds"
            );
            return;
        }
        checkLowAirTrigger(self, player, surfaceAtBubbles);
        if (FishingHuntingFeature.currentActive) {
            tickSurfacingState(self, player, aotvToSurface, rotationMultiplier);
        } else if (!player.isInWater()
            || !FishingHuntingController.isInsideValidLakeRegion(
                player.position(),
                FishingHuntingFeature.REGION_BOUNDS,
                FishingHuntingFeature.ACTIVE_ITEMS
            )) {
            swimIntoLake(self);
        } else if (!FireVeilController.INSTANCE.isRunning()) {
            tickHuntingInLake(self, minY, rotationMultiplier);
        }
    }

    private static void checkLowAirTrigger(
        FishingHuntingFeature self,
        LocalPlayer player,
        double surfaceAtBubbles
    ) {
        if (FishingHuntingFeature.currentActive || !player.isEyeInFluid(FluidTags.WATER)) {
            return;
        }
        double remainingBubbles = (double) player.getAirSupply() * 10.0 / (double) player.getMaxAirSupply();
        if (remainingBubbles <= surfaceAtBubbles) {
            NebulaChatLogger.logText(self.getMacroName(), "Low on air, surfacing");
            self.clearRuntimeState();
            FishingHuntingFeature.currentActive = true;
        }
    }

    private static void tickHuntingInLake(
        FishingHuntingFeature self,
        int minY,
        double rotationMultiplier
    ) {
        LivingEntity target = FishingHuntingFeature.resolveLivingEntity(self, false, 1, null);
        if (target == null) {
            swimToRandomLakeSpot(self, minY);
            return;
        }
        FishingHuntingFeature.counter = 0;
        engageTarget(self, target, false, rotationMultiplier);
    }

    private static void tickSurfacingState(
        FishingHuntingFeature self,
        LocalPlayer player,
        boolean aotvToSurface,
        double rotationMultiplier
    ) {
        if (!player.isEyeInFluid(FluidTags.WATER)) {
            self.releaseRotationHandle();
            if (player.getAirSupply() < player.getMaxAirSupply()) {
                holdJumpKey();
                tryOpportunisticCatch(self, rotationMultiplier);
            } else {
                FishingHuntingFeature.currentActive = false;
                FishingHuntingFeature.primaryActive = false;
                FireVeilController.INSTANCE.stopTask();
                MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
            }
            return;
        }
        if (FishingHuntingController.isClearOverhead()) {
            if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            }
            holdJumpKey();
            if (aotvToSurface && tryAotvUpward(self, player, rotationMultiplier)) {
                FireVeilController.INSTANCE.stopTask();
            } else {
                tryOpportunisticCatch(self, rotationMultiplier);
            }
            return;
        }
        navigateToSurfaceOpening(self);
    }

    private static void navigateToSurfaceOpening(FishingHuntingFeature self) {
        self.releaseRotationHandle();
        FireVeilController.INSTANCE.stopTask();
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            return;
        }
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
        BlockPos opening = FishingHuntingController.findClosestSurfaceOpening(
            FishingHuntingFeature.REGION_BOUNDS,
            FishingHuntingFeature.ACTIVE_ITEMS
        );
        if (opening != null) {
            NebulaChatLogger.logText(self.getMacroName(), "Swimming to an opening at " + opening);
            PathfindingEngine.handlePathfindingEngineAlt(
                PathfindingEngine.INSTANCE,
                SpatialTargetFactory.fromBlockPos(opening),
                null,
                new PathfindingEngine.Settings(
                    (Function1) reason -> FishingHuntingFeature.handleBlockPos(opening, (String) reason),
                    FishingHuntingFeature.ACTIVE_ITEMS
                ),
                null,
                10,
                null
            );
            return;
        }
        HuntingAntiStuck.INSTANCE.applyLabel("no opening in the lake to surface through");
    }

    private static boolean tryAotvUpward(
        FishingHuntingFeature self,
        LocalPlayer player,
        double rotationMultiplier
    ) {
        if (FishingHuntingFeature.primaryActive || player.getEyeY() > 84.0) {
            self.releaseRotationHandle();
            return false;
        }
        Integer tpSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(
            new String[] { "ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END" }
        );
        if (tpSlot == null) {
            return false;
        }
        int slot = tpSlot.intValue();
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, slot, self.getMacroName(), null, 4, null);
        FishingHuntingFeature.rotationHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new ExactAim(new Rotation(player.getYRot(), -90.0F)),
            new AimSettings(rotationMultiplier),
            false,
            4,
            null
        );
        if (HotbarSlotStack.INSTANCE.isState()
            && player.getInventory().getSelectedSlot() == slot
            && Rotation.COMPANION.getRotationAlt().getPitch() < -80.0F
            && FishingHuntingFeature.activeTimeoutTimer.hasElapsed(true)) {
            InputController.INSTANCE.rightClick();
        }
        return true;
    }

    private static void tryOpportunisticCatch(FishingHuntingFeature self, double rotationMultiplier) {
        CombatTarget activeCombat = FireVeilController.INSTANCE.getFB();
        LivingEntity currentEntity = activeCombat != null ? activeCombat.getTargetEntity() : null;
        if (!FireVeilController.INSTANCE.isRunning()
            || currentEntity == null
            || !FishingHuntingController.canEngageImmediately(currentEntity, FishingHuntingFeature.threshold)) {
            FireVeilController.INSTANCE.stopTask();
            LivingEntity target = FishingHuntingFeature.resolveLivingEntity(self, true, 0, null);
            if (target != null) {
                engageTarget(self, target, true, rotationMultiplier);
            }
        }
    }

    private static void swimIntoLake(FishingHuntingFeature self) {
        if (FireVeilController.INSTANCE.isRunning()) {
            self.clearRuntimeState();
        }
        if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            BlockPos entryPoint = FishingHuntingController.findClosestEntryPoint(FishingHuntingFeature.ITEMS);
            PathfindingEngine.handlePathfindingEngineAlt(
                PathfindingEngine.INSTANCE,
                SpatialTargetFactory.fromBlockPos(entryPoint),
                null,
                new PathfindingEngine.Settings((Function1) reason -> FishingHuntingFeature.handleText((String) reason)),
                null,
                10,
                null
            );
        }
    }

    private static void swimToRandomLakeSpot(FishingHuntingFeature self, int minY) {
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            return;
        }
        FishingHuntingFeature.counter++;
        if (FishingHuntingFeature.counter > 5) {
            NebulaChatLogger.logText(self.getMacroName(), "No fish found, swapping lobby");
            FishingHuntingFeature.counter = 0;
            SkyblockMacroBase.swapLobbyWithDefaults(self, SkyBlockProfileTracker.Stage.HUB, null, null, 6, null);
            return;
        }
        BlockPos swimPos = FishingHuntingController.sampleRandomSwimTarget(
            FishingHuntingFeature.REGION_BOUNDS,
            minY,
            FishingHuntingFeature.ACTIVE_ITEMS
        );
        if (swimPos != null) {
            NebulaChatLogger.logText(self.getMacroName(), "No fish in sight, swimming to " + swimPos);
            PathfindingEngine.handlePathfindingEngineAlt(
                PathfindingEngine.INSTANCE,
                SpatialTargetFactory.fromBlockPos(swimPos),
                null,
                new PathfindingEngine.Settings(
                    (Function1) reason -> FishingHuntingFeature.handleText((String) reason),
                    FishingHuntingFeature.ACTIVE_ITEMS
                ),
                null,
                10,
                null
            );
        }
    }

    private static boolean isIdleStuck(LocalPlayer player) {
        Vec3 currentPos = player.position();
        boolean exempt = FishingHuntingController.isActivityExemptFromIdleCheck(FishingHuntingFeature.currentActive);
        if (!exempt
            && FishingHuntingFeature.targetPosition != null
            && FishingHuntingFeature.targetPosition.distanceToSqr(currentPos) <= 4.0) {
            return CooldownTimer.hasElapsedWithDefaults(FishingHuntingFeature.currentTimeoutTimer, false, 1, null);
        }
        FishingHuntingFeature.targetPosition = currentPos;
        FishingHuntingFeature.currentTimeoutTimer.reset();
        return false;
    }

    private static void holdJumpKey() {
        MovementController.OverrideClientInput.setExclusiveInputsDefault(
            MovementController.OverrideClientInput.INSTANCE,
            false, false, false, false, true, false, false,
            111,
            null
        );
    }

    public static void handleChatReceive(
        FishingHuntingFeature self,
        ChatEvent.Receive receive,
        NamedSettingOption customReturnRoute,
        int warpTo
    ) {
        String message = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (FishingHuntingFeature.currentActive && message.startsWith("The water prevents you from teleporting!")) {
            NebulaChatLogger.logText(self.getMacroName(), "Too deep to teleport up, swimming up instead");
            FishingHuntingFeature.primaryActive = true;
            return;
        }
        if (customReturnRoute == null
            && warpTo == 1
            && !FishingHuntingFeature.active
            && message.startsWith("You haven't unlocked this fast travel destination!")) {
            NebulaChatLogger.processTextPrimary(
                self.getMacroName(),
                "You haven't unlocked the Murkwater warp, warping to Galatea instead."
            );
            FishingHuntingFeature.active = true;
            HuntingAntiStuck.INSTANCE.resetState();
            HuntingAntiStuck.INSTANCE.applyLabel("Murkwater isn't unlocked");
            return;
        }
        if (ShardCaptureTracker.checkAntiStuck(message, self)) {
            return;
        }
        if (message.startsWith("Your net is too small!")) {
            skipUndersizedNetTarget(self);
            return;
        }
        ShardCaptureTracker.recordAnyIfMatched(message, FishingHuntingFeature.shardsStat);
    }

    private static void skipUndersizedNetTarget(FishingHuntingFeature self) {
        CombatTarget activeCombat = FireVeilController.INSTANCE.getFB();
        LivingEntity entity = activeCombat != null ? activeCombat.getTargetEntity() : null;
        if (entity != null) {
            NebulaChatLogger.logText(
                self.getMacroName(),
                "Net too small for " + MoongladeMarshTracersFeature.INSTANCE.formatText(entity) + ", skipping it"
            );
            FishingHuntingFeature.lookupCache.put(entity.getId(), kotlin.Unit.INSTANCE);
        }
        self.clearRuntimeState();
    }

    public static NamedSettingOption resolveReturnLocation(NamedSettingOption custom, int warpTo) {
        if (custom != null) {
            return custom;
        }
        if (warpTo == 1 && !FishingHuntingFeature.active) {
            WaitForPositionWaypoint wp = new WaitForPositionWaypoint(
                new BlockPos(-645, 90, 2),
                2.0,
                DurationKt.toDuration(10, DurationUnit.SECONDS)
            );
            return new WarpRoute(
                "Murkwater",
                "murkwater",
                SkyBlockProfileTracker.Stage.GALATEA,
                CollectionsKt.listOf(wp)
            );
        }
        WaitForPositionWaypoint wp = new WaitForPositionWaypoint(
            new BlockPos(-548, 108, -23),
            2.0,
            DurationKt.toDuration(10, DurationUnit.SECONDS)
        );
        return new IslandRoute("Default", SkyBlockProfileTracker.Stage.GALATEA, CollectionsKt.listOf(wp));
    }
}
