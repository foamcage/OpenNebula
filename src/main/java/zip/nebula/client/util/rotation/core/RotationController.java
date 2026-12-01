package zip.nebula.client.util.rotation.core;

import java.util.Collection;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.math.MathKt;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerLookAtPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerRotationPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientCameraTickEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.failsafes.FailsafeReactionEngine;
import zip.nebula.client.feature.misc.general.MouseHandFeature;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.rotation.human.HandProfile;
import zip.nebula.client.util.rotation.human.HumanizedRotationPlanner;
import zip.nebula.client.util.rotation.human.IdleLookHandle;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.human.RotationSampler;
public final class RotationController extends SubTaskBase {

    public static final RotationController INSTANCE = new RotationController();

    public static final HumanizedRotationPlanner clientClass = new HumanizedRotationPlanner(HandProfile.COMPANION.getDefaultProfile());

    public static RotationHandle rotationHandle;

    public static RotationHandle primaryRotationHandle;

    public static int count;

    public static boolean enabled;

    public static boolean primaryEnabled;

    public static boolean secondaryEnabled;

    public static int primaryCount;

    public static boolean alternateEnabled;

    public static IdleLookHandle primaryClientClass;

    public static Rotation secondaryClientClass;

    public static boolean fallbackEnabled;

    public static Angles alternateClientClass;

    public static Angles fallbackClientClass = Angles.COMPANION.getZero();

    public static boolean extendedEnabled;

    public static Rotation extendedClientClass;

    public static final ArrayDeque pendingQueue = new ArrayDeque();

    public static final ArrayDeque primaryPendingQueue = new ArrayDeque();

    public static final ArrayDeque secondaryPendingQueue = new ArrayDeque();

    public static RotationSampler clientInterface;

    public static Instant lastUpdateInstant = Instant.Companion.getDISTANT_PAST();

    public static Instant primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();

    public static double distance;

    public static Angles internalClientClass;

    public static double primaryDistance;


    private void processTarget() {
        this.resetStatePrimary();
        primaryRotationHandle = null;
        this.processTargetAlternate();
    }

    private Angles resolveCollection(Collection collection) {
        Iterable iterable = collection;
        double value = 0.0;
        for (Object item : iterable) {
            double[] doubleVals = (double[]) item;
            double value2 = doubleVals[0];
            value += value2;
        }
        double value3 = value / (double) collection.size();
        Iterable iterable2 = collection;
        double value4 = 0.0;
        for (Object item2 : iterable2) {
            double[] doubleVals2 = (double[]) item2;
            double value5 = doubleVals2[1];
            value4 += value5;
        }
        double value6 = value4 / (double) collection.size();
        Iterable iterable3 = collection;
        double value7 = 0.0;
        for (Object item3 : iterable3) {
            double[] doubleVals3 = (double[]) item3;
            double value8 = doubleVals3[2];
            value7 += value8;
        }
        double value9 = value7 / (double) collection.size();
        double value10 = 0.0;
        double value11 = 0.0;
        double value12 = 0.0;
        for (double[] doubleVals4 : ((Iterable<double[]>)(collection))) {
            double value13 = doubleVals4[0] - value3;
            value10 += value13 * value13;
            value11 += value13 * (doubleVals4[1] - value6);
            value12 += value13 * (doubleVals4[2] - value9);
        }
        return value10 <= 0.0 ? null : new Angles(value11 / value10, value12 / value10);
    }

    private void processPosition(Vec3 vec, double doubleVal) {
        double[] doubleVals = new double[] { doubleVal, vec.x, vec.y, vec.z };
        primaryPendingQueue.addLast(doubleVals);
        while (!primaryPendingQueue.isEmpty() && doubleVal - ((double[]) primaryPendingQueue.first())[0] > 0.08) {
            primaryPendingQueue.removeFirst();
        }
    }

    private void processTarget(IdleLookHandle idleLookHandle, double doubleVal) {
        if (!clientClass.shouldRotationPlanner()) {
            Angles angleDelta = clientClass.getAngleDelta();
            Angles angles = new Angles(angleDelta.getYaw() + (double) Rotation.COMPANION.resolveFactorAlt(idleLookHandle.getAnchorRotation().getYaw() - (float) angleDelta.getYaw()), (double) idleLookHandle.getAnchorRotation().getPitch());
            if (!idleLookHandle.isInitialized()) {
                idleLookHandle.setInitialized(true);
                if (angles.minus(angleDelta).getMagnitude() > 3.0) {
                    this.processTargetEntry(angles.plus(new Angles(this.resolveDistance() * 2.0, this.resolveDistance() * 1.0)).minus(angleDelta), idleLookHandle.getSpeedScale());
                    distance = doubleVal + Random.Default.nextDouble(0.1, 0.4) / idleLookHandle.getEffectiveRate(doubleVal);
                    return;
                }
            }
            Angles angles2 = internalClientClass;
            if (angles2 != null) {
                if (!(doubleVal < primaryDistance)) {
                    internalClientClass = null;
                    INSTANCE.processTargetEntry(angles2.minus(angleDelta), idleLookHandle.getSpeedScale());
                }
            } else if (!(doubleVal < distance)) {
                double effectiveRate = idleLookHandle.getEffectiveRate(doubleVal);
                double value = 1.0 - idleLookHandle.getBaseRate() / effectiveRate;
                distance = doubleVal + (0.8 * (1.0 - 0.7 * value) - Math.log(1.0 - Random.Default.nextDouble()) * 3.0) / effectiveRate;
                double value2 = Random.Default.nextDouble();
                double value3 = Math.max(16.0, (double) idleLookHandle.getMaxAngle() * 0.9 * value);
                Angles angles3;
                if (value2 < 0.5 * (1.0 - value)) {
                    angles3 = this.computeDistance(0.6).times(Random.Default.nextDouble(0.3, 1.5));
                } else if (value2 < 0.75 - 0.15 * value) {
                    if (Random.Default.nextDouble() < 0.7 * (1.0 - 0.6 * value)) {
                        internalClientClass = angleDelta.plus(new Angles(this.resolveDistance() * 1.8, this.resolveDistance() * 1.0));
                        primaryDistance = doubleVal + Random.Default.nextDouble(0.5, 2.2) * (1.0 - 0.6 * value);
                    }
                    angles3 = this.computeDistance(0.35).times(Random.Default.nextDouble(4.0, value3));
                } else {
                    angles3 = this.computeDistance(0.5).times(Random.Default.nextDouble(2.0, Math.max(7.0, value3 * 0.6)));
                }
                Angles angles4 = angles3;
                Angles angles5 = angleDelta.plus(angles4);
                if (angles5.minus(angles).getMagnitude() > (double) idleLookHandle.getMaxAngle() || Math.abs(angles5.getPitch()) > 80.0) {
                    internalClientClass = null;
                    double value4 = 2.0 + (double) idleLookHandle.getMaxAngle() * 0.3 * value;
                    angles4 = angles.plus(new Angles(Random.Default.nextDouble(-value4, value4), Random.Default.nextDouble(-value4, value4) * 0.5)).minus(angleDelta);
                }
                this.processTargetEntry(angles4, idleLookHandle.getSpeedScale());
            }
        }
    }

    private void resetState() {
        boolean flag = rotationHandle != null;
        rotationHandle = null;
        this.setRunning(false);
        primaryEnabled = false;
        enabled = false;
        secondaryEnabled = false;
        alternateEnabled = false;
        if (flag) {
            RotationDebugTracker.INSTANCE.markInactive();
        }
    }

    @Override
    public void stopTask() {
        RotationHandle rotationHandle2 = rotationHandle;
        this.resetStatePrimary();
        this.resetRotationHandle(rotationHandle2);
    }

    private Angles resolveTarget(Angles angles, double doubleVal) {
        double[] doubleVals = (double[]) pendingQueue.lastOrNull();
        double value;
        if (doubleVals != null) {
            double[] doubleVals2 = doubleVals;
            value = doubleVals2[1] + Mth.wrapDegrees(angles.getYaw() - doubleVals2[1]);
        } else {
            value = angles.getYaw();
        }
        double value2 = value;
        ArrayDeque arrayDeque = pendingQueue;
        double[] doubleVals3 = new double[] { doubleVal, value2, angles.getPitch() };
        arrayDeque.addLast(doubleVals3);
        while (pendingQueue.size() > 2 && doubleVal - ((double[]) pendingQueue.first())[0] > 0.08) {
            pendingQueue.removeFirst();
        }
        if (pendingQueue.size() >= 3 && !(doubleVal - ((double[]) pendingQueue.first())[0] < 0.04)) {
            Angles angles2 = this.resolveCollection(pendingQueue);
            if (angles2 == null) {
                return Angles.COMPANION.getZero();
            } else {
                Angles angles3 = angles2;
                double magnitude = angles3.getMagnitude();
                return magnitude < 2.0 ? Angles.COMPANION.getZero() : (magnitude > 240.0 ? angles3.times(240.0 / magnitude) : angles3);
            }
        } else {
            return Angles.COMPANION.getZero();
        }
    }

    public final boolean hasState() {
        return this.isRunning() || rotationHandle != null;
    }

    @Override
    public void startTask(Object obj, Object obj2) {
        this.processTargetPrimary((Rotation) obj, (RotationSettings) obj2);
    }

    private RotationHandle resolveRotationHandle(RotationHandle rotationHandle2, RotationTarget rotationTarget, AimSettings aimSettings) {
        primaryRotationHandle = null;
        primaryClientClass = null;
        RotationHandle rotationHandle3 = new RotationHandle(rotationHandle2.getClientInterface(), aimSettings);
        rotationHandle = rotationHandle3;
        primaryEnabled = false;
        enabled = false;
        secondaryEnabled = false;
        primaryCount = 0;
        this.setRunning(true);
        rotationHandle3.processTarget(rotationTarget, aimSettings, true);
        return rotationHandle3;
    }

    public void processTargetAlt(Rotation rotation, RotationSettings rotationSettings) {
        if (!this.isState(rotation, rotationSettings)) {
            this.processTarget();
        } else if (!this.isStateFallback()) {
            RotationSampler path = rotationSettings.getPath();
            if (path != null) {
                if (path != clientInterface) {
                    INSTANCE.processTargetPrimary(rotation, rotationSettings);
                }
            } else if (rotationHandle == null) {
                this.processTargetPrimary(rotation, rotationSettings);
            } else {
                RotationHandle rotationHandle2 = rotationHandle;
                if (rotationHandle2.getClientClass().isHold()) {
                    this.processTargetPrimary(rotation, rotationSettings);
                } else {
                    if (!this.isState()) {
                        Rotation state = rotationHandle2.getState();
                        boolean flag;
                        if (state != null) {
                            Rotation rotation2 = state;
                            flag = rotation2.computeDistance(rotation) < 0.5F;
                        } else {
                            flag = false;
                        }
                        if (!flag) {
                            this.processTargetPrimary(rotation, rotationSettings);
                            return;
                        }
                    }
                    RotationHandle.invokeWithDefaults(rotationHandle2, rotationHandle2.getClientInterface(), this.createTarget(rotationSettings), false, 4, null);
                }
            }
        }
    }

    private boolean isState() {
        return System.INSTANCE.now().compareTo(primaryLastUpdateInstant) < 0;
    }

    public static RotationHandle invokeWithDefaults(RotationController rotationController, RotationTarget rotationTarget, AimSettings aimSettings, boolean flag, int idx, Object obj) {
        if ((idx & 2) != 0) {
            aimSettings = new AimSettings(0.0, false, false, null, null, null, 63, null);
        }
        if ((idx & 4) != 0) {
            flag = false;
        }
        return rotationController.computeRotationHandle(rotationTarget, aimSettings, flag);
    }

    public final double resolveDistance(Rotation rotation, double doubleVal, double doubleVal2) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return 0.0;
        } else {
            LocalPlayer player2 = player;
            double value = this.computeDistancePrimary(doubleVal);
            if (value <= 0.0) {
                return 0.0;
            } else {
                Angles angles = this.createPlayer(player2);
                double magnitude = new Angles((double) Rotation.COMPANION.resolveFactorAlt(rotation.getYaw() - player2.getYRot()), (double) rotation.getPitch() - angles.getPitch()).getMagnitude();
                return HumanizedRotationPlanner.resolveHumanizedRotationPlanner(clientClass, magnitude, doubleVal2, value, null, 8, null);
            }
        }
    }

    private Vec3 resolvePosition() {
        if (primaryPendingQueue.size() >= 3 && !(((double[]) primaryPendingQueue.last())[0] - ((double[]) primaryPendingQueue.first())[0] < 0.04)) {
            Iterable iterable = primaryPendingQueue;
            double value = 0.0;
            for (Object item : iterable) {
                double[] doubleVals = (double[]) item;
                double value2 = doubleVals[0];
                value += value2;
            }
            double value3 = value / (double) primaryPendingQueue.size();
            int idx = 0;
            double[] doubleVals2;
            for (doubleVals2 = new double[3]; idx < 3; idx++) {
                int index = idx;
                Iterable iterable2 = primaryPendingQueue;
                double value4 = 0.0;
                for (Object item2 : iterable2) {
                    double[] doubleVals3 = (double[]) item2;
                    double value5 = doubleVals3[index + 1];
                    value4 += value5;
                }
                doubleVals2[idx] = value4 / (double) primaryPendingQueue.size();
            }
            double[] doubleVals4 = doubleVals2;
            value = 0.0;
            double[] doubleVals5 = new double[3];
            for (double[] doubleVals6 : ((Iterable<double[]>)(primaryPendingQueue))) {
                double value6 = doubleVals6[0] - value3;
                value += value6 * value6;
                for (int i = 0; i < 3; i++) {
                    doubleVals5[i] += value6 * (doubleVals6[i + 1] - doubleVals4[i]);
                }
            }
            return value <= 0.0 ? Vec3.ZERO : new Vec3(doubleVals5[0] / value, doubleVals5[1] / value, doubleVals5[2] / value);
        } else {
            return Vec3.ZERO;
        }
    }

    public final IdleLookHandle resolveFactor(float floatVal, double doubleVal, double doubleVal2, Rotation rotation, double doubleVal3) {
        IdleLookHandle idleLookHandle = new IdleLookHandle(rotation, floatVal, doubleVal, doubleVal2, this.computeDistancePrimary(doubleVal3), this.resolveDistancePrimary());
        if (!FailsafeReactionEngine.INSTANCE.isActive() && !this.isStateFallback()) {
            this.stopTask();
            primaryClientClass = idleLookHandle;
            internalClientClass = null;
            distance = idleLookHandle.getStartedAtSeconds() + Random.Default.nextDouble(0.3, 1.5) / idleLookHandle.getEffectiveRate(idleLookHandle.getStartedAtSeconds());
            return idleLookHandle;
        } else {
            return idleLookHandle;
        }
    }

    private double resolveDistance() {
        return ThreadLocalRandom.current().nextGaussian();
    }

    public static IdleLookHandle invokeWithDefaults(RotationController rotationController, float floatVal, double doubleVal, double doubleVal2, Rotation rotation, double doubleVal3, int idx, Object obj) {
        if ((idx & 1) != 0) {
            floatVal = 15.0F;
        }
        if ((idx & 2) != 0) {
            doubleVal = 1.0;
        }
        if ((idx & 4) != 0) {
            doubleVal2 = 0.0;
        }
        if ((idx & 8) != 0) {
            rotation = Rotation.COMPANION.getRotationSecondary();
        }
        if ((idx & 16) != 0) {
            doubleVal3 = 1.0;
        }
        return rotationController.resolveFactor(floatVal, doubleVal, doubleVal2, rotation, doubleVal3);
    }

    private boolean isStatePrimary() {
        return MinecraftAccessor.getInstance().gui.screen() instanceof AbstractContainerScreen;
    }

    private AimSettings createTarget(RotationSettings rotationSettings) {
        return new AimSettings(rotationSettings.getDurationModifier(), rotationSettings.isCritical(), false, rotationSettings.isEntity() ? RotationTargetKind.ENTITY : rotationSettings.getDebugTargetType(), rotationSettings.getOnFailed(), rotationSettings.getCallback());
    }

    private void resetRotationHandle(RotationHandle rotationHandle2) {
        if (rotationHandle2 == null) {
            if (primaryRotationHandle == null) {
                this.resetStateSecondary();
            }
        } else if (fallbackEnabled || secondaryClientClass == null || MinecraftAccessor.getPlayer() == null) {
            this.resetStateSecondary();
        } else if (!this.isStateFallback() && !this.isState()) {
            primaryRotationHandle = rotationHandle2;
            count = 3;
        } else {
            this.resetStateSecondary();
        }
    }

    public static double invokeWithDefaultsAlt(RotationController rotationController, double doubleVal, double doubleVal2, double doubleVal3, int idx, Object obj) {
        if ((idx & 4) != 0) {
            doubleVal3 = 3.0;
        }
        return rotationController.resolveDistanceExtra(doubleVal, doubleVal2, doubleVal3);
    }

    private void resetStatePrimary() {
        if (clientInterface != null) {
            clientInterface = null;
            if (!this.isRunning()) {
                RotationDebugTracker.INSTANCE.markInactive();
            }
        }
        secondaryPendingQueue.clear();
        primaryClientClass = null;
        this.resetState();
    }

    private Angles computeDistance(double doubleVal) {
        double value = Random.Default.nextDouble(0.0, Math.PI * 2);
        Angles angles = new Angles(Math.cos(value), Math.sin(value) * doubleVal);
        return angles.times(1.0 / angles.getMagnitude());
    }

    public final Rotation createTarget() {
        Angles angleDeltaSafe = clientClass.getAngleDeltaSafe();
        return new Rotation((float) angleDeltaSafe.getYaw(), (float) angleDeltaSafe.getPitch());
    }

    public final boolean isState(IdleLookHandle idleLookHandle) {
        return primaryClientClass == idleLookHandle;
    }

    @Override
    public void stopIfRunning() {
        if (this.isRunning() || rotationHandle != null) {
            this.stopTask();
        }
    }

    public final boolean isStateSecondary() {
        return System.INSTANCE.now().compareTo(lastUpdateInstant) < 0 || this.isState();
    }

    public final boolean isStateAlternate() {
        return clientClass.shouldRotationPlanner();
    }


    private Rotation resolveTarget(Rotation rotation) {
        MouseGcdGrid mouseGcdGrid = MouseGcdGrid.Companion.forRotationDefault(MouseGcdGrid.COMPANION, null, 1, null);
        if (mouseGcdGrid == null) {
            return rotation;
        } else {
            MouseGcdGrid mouseGcdGrid2 = mouseGcdGrid;
            Rotation rotation2 = extendedClientClass;
            double value = mouseGcdGrid2.getDegreesPerStep() * 0.5 + (double) Math.ulp(mouseGcdGrid2.getOriginRotation().getYaw()) * 2.0;
            if (rotation2 != null && Math.abs(Mth.wrapDegrees((double) rotation.getYaw() - (double) rotation2.getYaw())) <= value && Math.abs((double) rotation.getPitch() - (double) rotation2.getPitch()) <= value) {
                return rotation2;
            } else {
                Rotation rotation3 = mouseGcdGrid2.snapRotation(rotation);
                extendedClientClass = rotation3;
                return rotation3;
            }
        }
    }

    private void processTargetExtra(RotationSampler rotationSampler, float floatVal) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            this.processTarget();
        } else {
            LocalPlayer player2 = player;
            Rotation rotation = rotationSampler.sampleAngles(floatVal);
            if (rotation != null && rotation.isRotationReady()) {
                this.processPlayer(player2, (double) Rotation.COMPANION.resolveFactorAlt(rotation.getYaw() - player2.getYRot()), (double) (RangesKt.coerceIn(rotation.getPitch(), -90.0F, 90.0F) - player2.getXRot()));
            }
            double value = this.resolveDistancePrimary();
            double[] doubleVals = (double[]) secondaryPendingQueue.lastOrNull();
            double value2;
            if (doubleVals != null) {
                double[] doubleVals2 = doubleVals;
                value2 = doubleVals2[1] + Mth.wrapDegrees((double) player2.getYRot() - doubleVals2[1]);
            } else {
                value2 = (double) player2.getYRot();
            }
            double value3 = value2;
            ArrayDeque arrayDeque = secondaryPendingQueue;
            double[] doubleVals3 = new double[] { value, value3, (double) player2.getXRot() };
            arrayDeque.addLast(doubleVals3);
            while (secondaryPendingQueue.size() > 2 && value - ((double[]) secondaryPendingQueue.first())[0] > 0.05) {
                secondaryPendingQueue.removeFirst();
            }
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (FailsafeReactionEngine.INSTANCE.isActive()) {
            this.processTarget();
        } else {
            if (clientInterface != null) {
                RotationSampler rotationSampler = clientInterface;
                if (rotationHandle == null && !INSTANCE.isStatePrimary()) {
                    INSTANCE.processTargetExtra(rotationSampler, 1.0F);
                }
            }
            if (rotationHandle != null) {
                RotationHandle rotationHandle2 = rotationHandle;
                if (!this.isStatePrimary()) {
                    LocalPlayer player = MinecraftAccessor.getPlayer();
                    if (player == null) {
                        this.processTarget();
                    } else {
                        LocalPlayer player2 = player;
                        enabled = rotationHandle2.getClientInterface().isAimWithinTolerance(player2.getEyePosition(), Rotation.COMPANION.getRotationSecondary());
                        boolean flag = !clientClass.hasRotationPlanner() && (clientClass.isActive() || clientClass.getAngleDeltaSafe().getMagnitude() <= 5.0);
                        if (!enabled) {
                            primaryEnabled = false;
                            secondaryEnabled = false;
                            this.setRunning(true);
                            if (flag && clientClass.isCachedActive()) {
                                this.processRotationHandleSecondary(rotationHandle2);
                            }
                        } else if (!primaryEnabled) {
                            if (!flag) {
                                secondaryEnabled = false;
                                this.setRunning(true);
                            } else if (rotationHandle2.getClientClass().isCritical() && !secondaryEnabled) {
                                secondaryEnabled = true;
                            } else {
                                primaryEnabled = true;
                                this.setRunning(false);
                                primaryCount = 0;
                                if (!rotationHandle2.getClientClass().isHold()) {
                                    rotationHandle = null;
                                    RotationDebugTracker.INSTANCE.markInactive();
                                }
                                Runnable onSettled = rotationHandle2.getClientClass().getOnSettled();
                                if (onSettled != null) {
                                    onSettled.run();
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void resetStateSecondary() {
        primaryRotationHandle = null;
        if (!fallbackEnabled && secondaryClientClass != null && MinecraftAccessor.getPlayer() != null) {
            clientClass.updateRotationPlannerDirect();
        } else {
            this.processTargetAlternate();
        }
    }

    public final boolean isPrimaryEnabled() {
        return primaryEnabled;
    }

    public final void resetState(RotationSampler rotationSampler) {
        if (clientInterface == rotationSampler) {
            clientInterface = null;
            secondaryPendingQueue.clear();
            if (!this.isRunning()) {
                RotationDebugTracker.INSTANCE.markInactive();
            }
        }
    }

    private void processTargetSecondary(RotationSampler rotationSampler, RotationSettings rotationSettings) {
        if (!this.hasState()) {
            if (clientInterface != rotationSampler) {
                RotationDebugTracker.INSTANCE.recordRotationRequest(rotationSettings);
            }
            primaryRotationHandle = null;
            primaryClientClass = null;
            clientInterface = rotationSampler;
        }
    }

    private Angles createPlayer(LocalPlayer player) {
        return new Angles((double) player.getYRot(), (double) player.getXRot());
    }

    private double computeDistancePrimary(double doubleVal) {
        return Math.sqrt(RangesKt.coerceAtLeast(doubleVal, 0.0) / 1.0);
    }

    public final void processTargetPrimary() {
        lastUpdateInstant = Instant.Companion.getDISTANT_FUTURE();
    }

    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        if (FailsafeReactionEngine.INSTANCE.isActive()) {
            this.processTarget();
        } else if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null) {
            Packet packet = pre.getPacket();
            Rotation rotation;
            switch ((Object) (packet)) {
               case ClientboundPlayerPositionPacket _ -> {
      PositionMoveRotation positionMoveRotation = PositionMoveRotation.calculateAbsolute(PositionMoveRotation.of(MinecraftAccessor.getPlayer()), ((ClientboundPlayerPositionPacket) packet).change(), ((ClientboundPlayerPositionPacket) packet).relatives());
      boolean flag = false;
      rotation = new Rotation(positionMoveRotation.yRot(), positionMoveRotation.xRot());
               }
               case ClientboundPlayerRotationPacket _ -> {
      rotation = new Rotation(((ClientboundPlayerRotationPacket) packet).yRot() + (((ClientboundPlayerRotationPacket) packet).relativeY() ? MinecraftAccessor.getPlayer().getYRot() : 0.0F), ((ClientboundPlayerRotationPacket) packet).xRot() + (((ClientboundPlayerRotationPacket) packet).relativeX() ? MinecraftAccessor.getPlayer().getXRot() : 0.0F));
               }
               case ClientboundPlayerLookAtPacket _ -> {
      Vec3 position = ((ClientboundPlayerLookAtPacket) packet).getPosition(MinecraftAccessor.getLevel());
      if (position == null) {
                        return;
                    }
      Vec3 vec = position;
      Vec3 vec2 = ((ClientboundPlayerLookAtPacket) packet).getFromAnchor().apply(MinecraftAccessor.getPlayer());
      double value = vec.x - vec2.x;
      double value2 = vec.y - vec2.y;
      double value3 = vec.z - vec2.z;
      double value4 = Math.hypot(value, value3);
      float amount = Mth.wrapDegrees((float) (Mth.atan2(value3, value) * (double) 180.0F / (double) (float) Math.PI) - 90.0F);
      float amount2 = Mth.wrapDegrees((float) (-(Mth.atan2(value2, value4) * (double) 180.0F / (double) (float) Math.PI)));
      rotation = new Rotation(amount, amount2);
               }
               case null, default -> {
      return;
               }
            }
            Rotation rotation2 = rotation;
            this.resetStateAlt(rotation2);
        }
    }

    private boolean isStateFallback() {
        return Objects.equals(lastUpdateInstant, Instant.Companion.getDISTANT_FUTURE()) || System.INSTANCE.now().compareTo(lastUpdateInstant) < 0;
    }

    private double resolveDistanceAlt(Vec3 vec, Vec3 vec2, Vec3 vec3) {
        float yaw = Rotation.COMPANION.resolveRotationSecondary(vec2, vec).getYaw();
        float yaw2 = Rotation.COMPANION.resolveRotationSecondary(vec2.add(vec3.scale(0.02)), vec).getYaw();
        return (double) Mth.wrapDegrees(yaw2 - yaw) / 0.02;
    }

    public final double resolveDistanceExtra(double doubleVal, double doubleVal2, double doubleVal3) {
        double value = this.computeDistancePrimary(doubleVal2);
        return value <= 0.0 ? 0.0 : clientClass.resolveHandProfile(doubleVal, doubleVal3, value, MouseHandFeature.INSTANCE.getMotorProfile());
    }

    private void processRotationHandle(RotationHandle rotationHandle2) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            float gameTimeDeltaPartialTick = MinecraftAccessor.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
            ResolvedAimTarget resolvedAimTarget = rotationHandle2.getClientInterface().resolveAimPoint(player2.getEyePosition(gameTimeDeltaPartialTick), gameTimeDeltaPartialTick);
            if (resolvedAimTarget != null) {
                ResolvedAimTarget resolvedAimTarget2 = resolvedAimTarget;
                this.processPlayer(player2, (double) Rotation.COMPANION.resolveFactorAlt(resolvedAimTarget2.getTargetRotation().getYaw() - player2.getYRot()), (double) (resolvedAimTarget2.getTargetRotation().getPitch() - player2.getXRot()));
                secondaryClientClass = null;
                if (!rotationHandle2.getClientClass().isHold()) {
                    rotationHandle = null;
                    this.setRunning(false);
                    primaryEnabled = true;
                    RotationDebugTracker.INSTANCE.markInactive();
                    Runnable onSettled = rotationHandle2.getClientClass().getOnSettled();
                    if (onSettled != null) {
                        onSettled.run();
                    }
                }
            }
        }
    }

    private void resetStateAlt(Rotation rotation) {
        if (rotationHandle != null || primaryClientClass != null || clientClass.shouldRotationPlanner()) {
            if (!rotation.isRotationReady()) {
                this.processTarget();
            } else {
                Rotation rotation2 = secondaryClientClass;
                if (secondaryClientClass == null) {
                    rotation2 = Rotation.COMPANION.getRotationSecondary();
                }
                if (!(rotation2.computeDistance(rotation) < 1.0F)) {
                    if (primaryRotationHandle != null) {
                        this.resetStateSecondary();
                    }
                    clientClass.updateRotationPlannerSafe();
                    primaryLastUpdateInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(clientClass.getMotorProfile().getReactionTime() * Random.Default.nextDouble(0.9, 1.3), DurationUnit.SECONDS));
                }
            }
        }
    }

    public static final boolean hasState(RotationTarget rotationTarget, Angles angles) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        boolean flag;
        if (player != null) {
            LocalPlayer player2 = player;
            flag = rotationTarget.isAimWithinTolerance(player2.getEyePosition(), new Rotation(angles.getYaw(), angles.getPitch()));
        } else {
            flag = false;
        }
        return flag;
    }

    private void processRotationHandlePrimary(RotationHandle rotationHandle2) {
        if (rotationHandle2 == primaryRotationHandle) {
            primaryRotationHandle = null;
            clientClass.handleMotorGoalAlt(null, false);
        } else if (rotationHandle == rotationHandle2) {
            rotationHandle = null;
            this.setRunning(false);
            primaryEnabled = false;
            clientClass.handleMotorGoalAlt(null, false);
            RotationDebugTracker.INSTANCE.markInactive();
        }
    }


    private void processTargetSecondary() {
        alternateEnabled = true;
        primaryEnabled = false;
        enabled = false;
        secondaryEnabled = false;
        primaryCount = 0;
        alternateClientClass = null;
        extendedClientClass = null;
        pendingQueue.clear();
        fallbackClientClass = Angles.COMPANION.getZero();
        extendedEnabled = false;
        this.setRunning(true);
    }

    private double resolveDistancePrimary() {
        return (double) java.lang.System.nanoTime() * 1.0E-9;
    }

    private Pair resolvePair(Angles angles, Vec3 vec, Vec3 vec2, Vec3 vec3) {
        Vec3 vec4 = this.resolvePosition();
        Vec3 vec5 = vec.add(new Rotation((float) angles.getYaw(), (float) angles.getPitch()).getPosition().scale(vec.distanceTo(vec2)));
        double value = RangesKt.coerceIn(this.resolveDistanceAlt(vec, vec5, vec3.subtract(vec4)), -240.0, 240.0);
        double value2 = RangesKt.coerceIn(this.resolveDistanceAlt(vec, vec5, vec4.reverse()), -240.0, 240.0);
        return TuplesKt.to(new Angles(value, fallbackClientClass.getPitch()), new Angles(value2, 0.0));
    }

    public final void applyTarget(IdleLookHandle idleLookHandle) {
        if (primaryClientClass == idleLookHandle) {
            primaryClientClass = null;
        }
    }

    @Subscribe
    public final void onEnd(ClientTickEvent.End end) {
        if (primaryRotationHandle != null) {
            count += -1;
            if (count <= 0) {
                this.resetStateSecondary();
            }
        }
    }

    private Angles resolveDistance(double doubleVal) {
        double[] doubleVals = (double[]) secondaryPendingQueue.lastOrNull();
        if (doubleVals == null) {
            return Angles.COMPANION.getZero();
        } else {
            double[] doubleVals2 = doubleVals;
            if (secondaryPendingQueue.size() >= 2 && !(doubleVal - doubleVals2[0] > 0.1)) {
                Angles angles = this.resolveCollection(secondaryPendingQueue);
                if (angles == null) {
                    return Angles.COMPANION.getZero();
                } else {
                    Angles angles2 = angles;
                    double magnitude = angles2.getMagnitude();
                    return magnitude > 720.0 ? angles2.times(720.0 / magnitude) : angles2;
                }
            } else {
                return Angles.COMPANION.getZero();
            }
        }
    }

    public static double invokeWithDefaultsExtra(RotationController rotationController, Rotation rotation, double doubleVal, double doubleVal2, int idx, Object obj) {
        if ((idx & 4) != 0) {
            doubleVal2 = 3.0;
        }
        return rotationController.resolveDistance(rotation, doubleVal, doubleVal2);
    }

    private void processRotationHandleSecondary(RotationHandle rotationHandle2) {
        int idx = primaryCount++;
        if (primaryCount >= 3) {
            NebulaChatLogger.logText("Rotations", "Gave up aiming at " + rotationHandle2.getClientInterface() + ": the crosshair wasn't on it after " + primaryCount + " tries");
            this.resetState();
            this.resetStateSecondary();
            Runnable onFailed = rotationHandle2.getClientClass().getOnFailed();
            if (onFailed != null) {
                onFailed.run();
            }
        } else {
            if (rotationHandle2.getClientInterface().isInstantSnap()) {
                pendingQueue.clear();
                fallbackClientClass = Angles.COMPANION.getZero();
                alternateEnabled = true;
            } else {
                clientClass.updateRotationPlannerCached();
            }
        }
    }

    private void processPlayer(LocalPlayer player, double doubleVal, double doubleVal2) {
        double sensitivityFactor = MouseGcdGrid.COMPANION.getSensitivityFactor();
        if (Math.abs(sensitivityFactor) <= Double.MAX_VALUE && !(sensitivityFactor <= 0.0)) {
            double value = sensitivityFactor * 0.15;
            int idx = MathKt.roundToInt(doubleVal / value);
            int index = MathKt.roundToInt(doubleVal2 / value);
            if (idx != 0 || index != 0) {
                player.turn((double) idx * sensitivityFactor, (double) index * sensitivityFactor);
            }
        }
    }

    private RotationHandle resolveRotationHandle(RotationHandle rotationHandle2) {
        primaryRotationHandle = null;
        primaryClientClass = null;
        clientInterface = null;
        rotationHandle = rotationHandle2;
        clientClass.setMotorProfile(MouseHandFeature.INSTANCE.getMotorProfile());
        RotationDebugTracker.INSTANCE.recordRotation(rotationHandle2.getClientClass().getDurationModifier(), rotationHandle2.getBLOCKEnum());
        this.processTargetSecondary();
        if (rotationHandle2.getClientClass().getDurationModifier() <= 0.0) {
            this.processRotationHandle(rotationHandle2);
        }
        return rotationHandle2;
    }

    public final RotationSampler getClientInterface() {
        return clientInterface;
    }

    public final RotationHandle getRotationHandle() {
        return rotationHandle;
    }

    private void processTargetAlternate() {
        fallbackEnabled = false;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            clientClass.resetAngles(INSTANCE.createPlayer(player2), INSTANCE.resolveDistancePrimary());
        }
        secondaryClientClass = null;
    }

    public void processTargetPrimary(Rotation rotation, RotationSettings rotationSettings) {
        if (!this.isState(rotation, rotationSettings)) {
            this.processTarget();
        } else if (!this.isStateFallback() && !this.isState()) {
            RotationSampler path = rotationSettings.getPath();
            if (path != null) {
                INSTANCE.processTargetSecondary(path, rotationSettings);
            } else {
                RotationTarget rotationTarget = rotationSettings.isEntity() ? new ViewAim(rotation, 1.0F, 5.0F) : new ExactAim(rotation, 3.0F);
                RotationHandle rotationHandle2 = rotationHandle;
                if (rotationHandle2 != null && !rotationHandle2.getClientClass().isHold()) {
                    RotationHandle.invokeWithDefaults(rotationHandle2, rotationTarget, this.createTarget(rotationSettings), false, 4, null);
                } else {
                    this.resolveRotationHandle(new RotationHandle(rotationTarget, this.createTarget(rotationSettings)));
                }
            }
        }
    }


    private void processTargetEntry(Angles angles, double doubleVal) {
        HandProfile motorProfile = clientClass.getMotorProfile();
        double value = (motorProfile.getFittsA() + motorProfile.getFittsB() * Math.log(angles.getMagnitude() / (double) 3.0F + 1.0) / Math.log(2.0)) * Random.Default.nextDouble(0.9, 1.3);
        double value2 = angles.getMagnitude() * motorProfile.getCurvature() * Random.Default.nextDouble(-1.0, 1.0);
        HumanizedRotationPlanner.handleHumanizedRotationPlanner(clientClass, angles, value, 0.0, value2, doubleVal, 4, null);
    }

    public final void processTargetFallback() {
        lastUpdateInstant = Instant.Companion.getDISTANT_PAST();
    }

    @Subscribe
    public final void onClientCameraTickEvent(ClientCameraTickEvent clientCameraTickEvent) {
        if (FailsafeReactionEngine.INSTANCE.isActive()) {
            this.processTarget();
        } else {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                float gameTimeDeltaPartialTick = MinecraftAccessor.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
                RotationSampler rotationSampler = clientInterface;
                if (rotationSampler != null && rotationHandle == null) {
                    if (!this.isStatePrimary()) {
                        this.processTargetExtra(rotationSampler, gameTimeDeltaPartialTick);
                    }
                    secondaryClientClass = null;
                } else {
                    IdleLookHandle idleLookHandle = primaryClientClass;
                    if (rotationHandle == null && primaryRotationHandle == null && idleLookHandle == null && !clientClass.shouldRotationPlanner()) {
                        secondaryClientClass = null;
                    } else if (this.isStatePrimary()) {
                        fallbackEnabled = true;
                    } else {
                        double value = this.resolveDistancePrimary();
                        Angles angles = this.createPlayer(player2);
                        Rotation rotation = secondaryClientClass;
                        if (rotation != null && !fallbackEnabled) {
                            Angles angles2 = new Angles((double) (player2.getYRot() - rotation.getYaw()), (double) (player2.getXRot() - rotation.getPitch()));
                            if (angles2.getMagnitude() > 1.0E-4) {
                                clientClass.setAngles(angles2);
                                extendedClientClass = null;
                            }
                        } else {
                            clientClass.resetAngles(angles, value);
                            if (!fallbackEnabled) {
                                clientClass.setAnglesNow(this.resolveDistance(value));
                            }
                            secondaryPendingQueue.clear();
                            extendedClientClass = null;
                            if (rotationHandle != null) {
                                alternateEnabled = true;
                            }
                            primaryRotationHandle = null;
                            fallbackEnabled = false;
                        }
                        clientClass.setFilteredThreshold(MouseGcdGrid.COMPANION.getDegreesPerStep());
                        if (this.isStateFallback()) {
                            clientClass.updateRotationPlannerSafe();
                        }
                        RotationHandle rotationHandle2 = rotationHandle;
                        if (rotationHandle == null) {
                            rotationHandle2 = primaryRotationHandle;
                        }
                        RotationHandle rotationHandle3 = rotationHandle2;
                        if (rotationHandle3 != null) {
                            Vec3 eyePosition = player2.getEyePosition(gameTimeDeltaPartialTick);
                            ResolvedAimTarget resolvedAimTarget = rotationHandle3.getClientInterface().resolveAimPoint(eyePosition, gameTimeDeltaPartialTick);
                            if (resolvedAimTarget == null) {
                                this.processRotationHandlePrimary(rotationHandle3);
                                return;
                            }
                            this.processRotationHandle(rotationHandle3, resolvedAimTarget, angles, eyePosition, value);
                        } else {
                            clientClass.handleMotorGoalAlt(null, false);
                            if (idleLookHandle != null && !this.isStateFallback() && !this.isState()) {
                                this.processTarget(idleLookHandle, value);
                            }
                        }
                        clientClass.setRotationPlanner(value);
                        Angles angleDeltaNow = clientClass.getAngleDeltaNow();
                        if (Math.abs(angleDeltaNow.getPitch()) > 90.0) {
                            clientClass.setAngles(new Angles(0.0, RangesKt.coerceIn(angleDeltaNow.getPitch(), -90.0, 90.0) - angleDeltaNow.getPitch()));
                        }
                        Angles angleDeltaNow2 = clientClass.getAngleDeltaNow();
                        this.processPlayer(player2, angleDeltaNow2.getYaw() - (double) player2.getYRot(), angleDeltaNow2.getPitch() - (double) player2.getXRot());
                        secondaryClientClass = new Rotation(player2.getYRot(), player2.getXRot());
                    }
                }
            }
        }
    }

    public final void applyRotationHandle(RotationHandle rotationHandle2) {
        RotationHandle rotationHandle3 = rotationHandle2.isStateSecondary() ? rotationHandle2 : rotationHandle2.getRotationHandle();
        if (rotationHandle3 != null && rotationHandle == rotationHandle3) {
            this.resetState();
            this.resetRotationHandle(rotationHandle3);
        }
    }

    private void processRotationHandle(RotationHandle rotationHandle2, ResolvedAimTarget resolvedAimTarget, Angles angles2, Vec3 vec, double doubleVal) {
        MotorGoal motorGoal = null;
        Rotation rotation = resolvedAimTarget.isInstantSnap() ? this.resolveTarget(resolvedAimTarget.getTargetRotation()) : resolvedAimTarget.getTargetRotation();
        Angles angles3 = new Angles(angles2.getYaw() + (double) Rotation.COMPANION.resolveFactorAlt(rotation.getYaw() - (float) angles2.getYaw()), (double) RangesKt.coerceIn(rotation.getPitch(), -90.0F, 90.0F));
        Angles angles4 = alternateClientClass;
        if (angles4 != null && Angles.COMPANION.angularDistance(angles3, angles4) > 8.0) {
            alternateEnabled = true;
        }
        if (alternateEnabled) {
            pendingQueue.clear();
        }
        alternateClientClass = angles3;
        fallbackClientClass = this.resolveTarget(angles3, doubleVal);
        this.processPosition(vec, doubleVal);
        RotationTolerance easingProfile = resolvedAimTarget.getEasingProfile();
        if (easingProfile != null) {
            RotationTolerance rotationTolerance = easingProfile;
            easingProfile = rotationHandle2 == rotationHandle && (enabled || clientClass.isActive()) ? rotationTolerance : null;
        } else {
            easingProfile = null;
        }
        RotationTolerance rotationTolerance2;
        Angles angles5;
        double value;
        double value2;
        boolean flag;
        double value3;
        boolean matched;
        Angles angles6;
        Angles angles7;
        label78: {
            rotationTolerance2 = easingProfile;
            Vec3 aimWorldPoint = resolvedAimTarget.getAimWorldPoint();
            Vec3 eyeOrigin = resolvedAimTarget.getEyeOrigin();
            Pair pair = rotationTolerance2 != null && aimWorldPoint != null && eyeOrigin != null ? this.resolvePair(angles2, vec, aimWorldPoint, eyeOrigin) : null;
            extendedEnabled = resolvedAimTarget.getEasingProfile() == null && aimWorldPoint != null && Math.abs(this.resolveDistanceAlt(vec, aimWorldPoint, this.resolvePosition().reverse())) > (extendedEnabled ? 200.0 : 300.0);
            angles5 = fallbackClientClass;
            value = (double) resolvedAimTarget.getYawTolerance();
            value2 = resolvedAimTarget.isInstantSnap() ? MouseGcdGrid.COMPANION.getDegreesPerStep() * 0.5 : (double) resolvedAimTarget.getPitchTolerance();
            flag = resolvedAimTarget.isInstantSnap();
            value3 = this.computeDistancePrimary(rotationHandle2.getClientClass().getDurationModifier());
            matched = rotationHandle2.getClientClass().isHold() && rotationHandle2 == rotationHandle;
            angles6 = pair != null ? (Angles) pair.getFirst() : null;
            if (pair != null) {
                angles7 = (Angles) pair.getSecond();
                if (angles7 != null) {
                    break label78;
                }
            }
            angles7 = Angles.COMPANION.getZero();
        }
        motorGoal = new MotorGoal(angles3, angles5, value, value2, flag, value3, matched, rotationTolerance2, angles6, angles7, extendedEnabled);
        MotorGoal motorGoal2 = motorGoal;
        RotationTarget clientInterface2 = rotationHandle2.getClientInterface();
        clientClass.setHandlerCallback(resolvedAimTarget.isInstantSnap() ? null : ((kotlin.jvm.functions.Function1) angles -> RotationController.hasState(clientInterface2, (Angles) angles)));
        clientClass.handleMotorGoalAlt(motorGoal2, alternateEnabled);
        alternateEnabled = false;
    }

    public final void processTargetExtended() {
        if (!Objects.equals(lastUpdateInstant, Instant.Companion.getDISTANT_FUTURE())) {
            lastUpdateInstant = Instant.Companion.getDISTANT_PAST();
        }
    }

    public final void processRotationHandle(RotationHandle rotationHandle2, boolean flag, boolean flag2, boolean flag3) {
        if (rotationHandle == rotationHandle2) {
            if (flag) {
                clientClass.setMotorProfile(MouseHandFeature.INSTANCE.getMotorProfile());
                alternateEnabled = true;
                primaryCount = 0;
            }
            if (flag3) {
                pendingQueue.clear();
                fallbackClientClass = Angles.COMPANION.getZero();
                alternateEnabled = true;
            }
            RotationDebugTracker.INSTANCE.recordRotation(rotationHandle2.getClientClass().getDurationModifier(), rotationHandle2.getBLOCKEnum());
            if (flag2) {
                primaryEnabled = false;
                secondaryEnabled = false;
                this.setRunning(true);
            }
        }
    }

    public final boolean isEnabled() {
        return enabled;
    }

    public final void applyTimestamp(long longVal) {
        if (!Objects.equals(lastUpdateInstant, Instant.Companion.getDISTANT_FUTURE())) {
            lastUpdateInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), longVal);
        }
    }

    private boolean isState(Rotation rotation, RotationSettings rotationSettings) {
        return !FailsafeReactionEngine.INSTANCE.isActive() && rotation.isRotationReady() && Math.abs((float) rotationSettings.getDurationModifier()) <= Float.MAX_VALUE;
    }

    public final RotationHandle computeRotationHandle(RotationTarget rotationTarget, AimSettings aimSettings, boolean flag) {
        if (FailsafeReactionEngine.INSTANCE.isActive() || !(Math.abs((float) aimSettings.getDurationModifier()) <= Float.MAX_VALUE)) {
            this.processTarget();
            return new RotationHandle(rotationTarget, aimSettings);
        } else if (!this.isStateFallback() && !this.isState()) {
            if (rotationHandle != null) {
                RotationHandle rotationHandle2 = rotationHandle;
                if (rotationHandle2.getClientInterface().isSameTargetType(rotationTarget)) {
                    rotationHandle2.processTarget(rotationTarget, aimSettings, flag);
                    return rotationHandle2;
                }
            }
            if (primaryRotationHandle != null) {
                RotationHandle rotationHandle3 = primaryRotationHandle;
                if (rotationHandle3.getClientInterface().isSameTargetType(rotationTarget) && aimSettings.getDurationModifier() > 0.0) {
                    return INSTANCE.resolveRotationHandle(rotationHandle3, rotationTarget, aimSettings);
                }
            }
            return this.resolveRotationHandle(new RotationHandle(rotationTarget, aimSettings));
        } else {
            return new RotationHandle(rotationTarget, aimSettings, rotationHandle);
        }
    }
}
