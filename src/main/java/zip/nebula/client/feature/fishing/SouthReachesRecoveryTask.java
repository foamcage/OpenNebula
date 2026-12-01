package zip.nebula.client.feature.fishing;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.Iterator;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
public final class SouthReachesRecoveryTask extends SubTaskBase {

    public static final SouthReachesRecoveryTask INSTANCE = new SouthReachesRecoveryTask();

    public static final BlockPos ANCHOR_POS = new BlockPos(-690, 121, 82);

    public static final BlockPos ACTIVE_ANCHOR_POS = new BlockPos(-695, 121, 82);

    public static int counter;

    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(15, DurationUnit.SECONDS));

    public static RotationHandle rotationHandle;

    private void updateReachesRecovery() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
    }

    @Override
    public void stopTask() {
        if (this.isRunning()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            this.updateReachesRecovery();
            InputController.INSTANCE.releaseAllInputs();
            MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
        }
        this.setRunning(false);
        counter = 0;
        super.stopTask();
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfda070} ({@code Java_zip_nebula_client_llllIIlIlllIlllllllIIllllIlIIlllllIIIIIllllllllIlIllIIlIllIllllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/llllIIlIlllIlllllllIIllllIlIIlllllIIIIIllllllllIlIllIIlIllIllllI}
     * @jniSymbol {@code IllIlIlIllllIIllllllIIllIIIIIlIIIlIlIIlIlllllllllllIIlIIIlIlIlII}
    */
    @Override
    public native void startTask(Object obj, Object obj2);

    public static final void updateReachesRecoveryNow() {
        MovementController.OverrideClientInput.setExclusiveInputsDefault(MovementController.OverrideClientInput.INSTANCE, false, false, false, false, false, true, false, 95, null);
        counter = 1;
        timeoutTimer.reset();
    }

    private void updateReachesRecoverySafe() {
        NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "Returning to South Reaches failed at stage " + (counter + 1) + "!");
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(FishingMacroFeature.INSTANCE, MacroLifecycleManager.Mode.ERROR);
    }

    public void handleResult(Unit unit, Unit unit2) {
        if (!this.isRunning() && FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER) && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GALATEA && Objects.equals(FishingMacroFeature.INSTANCE.getTargetPos(), ANCHOR_POS)) {
            this.executeReachesRecoveryNative(unit, unit2);
        }
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        boolean flag = false;
        if (MacroLifecycleManager.INSTANCE.hasState() && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE) && !FishingMacroFeature.INSTANCE.isPaused()) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                if (MinecraftAccessor.getLevel() != null && SkyBlockProfileTracker.INSTANCE.isAltActive()) {
                    if (FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.STRIDERSURFER) && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GALATEA && Objects.equals(FishingMacroFeature.INSTANCE.getTargetPos(), ANCHOR_POS)) {
                        if (player2.position().distanceTo(WorldUtils.centerOf(ANCHOR_POS)) > 5.0) {
                            Vec3 vec = WorldUtils.centerOf(ANCHOR_POS);
                            double value = 5.0;
                            AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
                            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                            Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, SouthReachesRecoveryTask.RemotePlayerFilter.INSTANCE), new SouthReachesRecoveryTask.ConditionPredicate(vec, value));
                            Iterator it = sequence2.iterator();
                            flag = false;
                            while (it.hasNext()) {
                                Object obj = it.next();
                                RemotePlayer remotePlayer = (RemotePlayer) obj;
                                if (!Objects.equals(remotePlayer.getUUID(), player2.getUUID()) && MobHeadTextureUtil.matchesPlayerPrimary(remotePlayer)) {
                                    flag = true;
                                    break;
                                }
                            }
                            if (flag) {
                                NebulaChatLogger.processText(FishingMacroFeature.INSTANCE.getMacroName(), "Stridersurfer spot occupied, swapping lobby...");
                                SkyblockMacroBase.swapLobbyWithDefaults(FishingMacroFeature.INSTANCE, SkyBlockProfileTracker.Stage.HUB, null, null, 6, null);
                                return;
                            }
                        }
                        if (this.isRunning()) {
                            if (FishingMacroFeature.INSTANCE.getMacroState() != FishingMacroFeature.MacroState.RETURNING_TO_SOUTH_REACHES_SPOT) {
                                this.stopTask();
                            } else if (MinecraftAccessor.getInstance().gui.screen() != null) {
                                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                                this.updateReachesRecovery();
                                MovementController.OverrideClientInput.setExclusiveInputsDefault(MovementController.OverrideClientInput.INSTANCE, false, false, false, false, false, counter > 0, false, 95, null);
                                timeoutTimer.reset();
                            } else if (counter > 0 && CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                                this.updateReachesRecoverySafe();
                            } else if (counter == 0) {
                                SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(new BlockPos(-691, 120, 80));
                                Vec3 vec2 = new Vec3(-694.5, 122.5, 82.5);
                                WalkSettings walkSettings = new WalkSettings(true, true);
                                Runnable task = SouthReachesRecoveryTask::updateReachesRecoveryNow;
                                PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, null, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> SouthReachesRecoveryTask.handleText((java.lang.String) str)), 0.3, vec2, walkSettings), null, 10, null);
                            } else {
                                rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new PositionAim(new Vec3(-694.5, 122.5, 82.5)), null, false, 6, null);
                                Vec3 vec3 = counter == 1 ? new Vec3(-689.3, 121.5, 81.0) : new Vec3(-689.5, 121.5, 82.5);
                                if (player2.position().distanceTo(vec3) <= 0.3) {
                                    MovementController.OverrideClientInput.setExclusiveInputsDefault(MovementController.OverrideClientInput.INSTANCE, false, false, false, false, false, counter == 1, false, 95, null);
                                    if (counter == 1) {
                                        counter = 2;
                                        timeoutTimer.reset();
                                    } else {
                                        this.updateReachesRecovery();
                                        FishingMacroFeature.INSTANCE.executeFishingMacroNativeAlt(FishingMacroFeature.MacroState.POSITION_CENTER, 250L);
                                    }
                                } else {
                                    MovementController.moveAlongYawDefault(MovementController.INSTANCE, Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec3, null, 2, null).getYaw(), player2.getYRot(), false, true, false, 4, null);
                                }
                            }
                        }
                    } else {
                        if (this.isRunning()) {
                            this.updateReachesRecoverySafe();
                        }
                    }
                }
            }
        } else {
            this.stopIfRunning();
        }
    }

    public final BlockPos getANCHOR_POS() {
        return ANCHOR_POS;
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xfda070}
     * JNI Export: {@code Java_zip_nebula_client_llllIIlIlllIlllllllIIllllIlIIlllllIIIIIllllllllIlIllIIlIllIllllI__00024obliqa}
     * Original Class: {@code zip/nebula/client/llllIIlIlllIlllllllIIllllIlIIlllllIIIIIllllllllIlIllIIlIllIllllI}
     */
    private static native void $obliqa();

    public final BlockPos getACTIVE_ANCHOR_POS() {
        return ACTIVE_ANCHOR_POS;
    }

    public static final Unit handleText(String str) {
        INSTANCE.updateReachesRecoverySafe();
        return Unit.INSTANCE;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xfda070} ({@code Java_zip_nebula_client_llllIIlIlllIlllllllIIllllIlIIlllllIIIIIllllllllIlIllIIlIllIllllI__00024obliqa})
     * Original Class: {@code zip/nebula/client/llllIIlIlllIlllllllIIllllIlIIlllllIIIIIllllllllIlIllIIlIllIllllI}
     * @jniSymbol {@code IIIllIlIlllIIIlllIIIlIIlllIlllllllllllIlIIIlIllIIIIlIIlllllllIIl}
    */
    public native void executeReachesRecoveryNative(Unit unit, Unit unit2);

    public static final class RemotePlayerFilter implements Function1 {

        public static final SouthReachesRecoveryTask.RemotePlayerFilter INSTANCE = new SouthReachesRecoveryTask.RemotePlayerFilter();

        public final Boolean canPlayerFilter(Object obj) {
            return obj instanceof RemotePlayer;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canPlayerFilter(obj);
        }
    }

    public static final class ConditionPredicate implements Function1 {

        public final Vec3 targetPosition;

        public final double threshold;

        public ConditionPredicate(Vec3 targetPosition2, double threshold2) {
            this.targetPosition = targetPosition2;
            this.threshold = threshold2;
        }

        public final Boolean computeEntity(Entity entity) {
            return entity.position().distanceTo(this.targetPosition) < this.threshold;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeEntity((Entity) obj);
        }
    }
}
