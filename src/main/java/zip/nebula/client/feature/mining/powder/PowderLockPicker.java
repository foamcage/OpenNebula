package zip.nebula.client.feature.mining.powder;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.IntRange;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.KeyMovementController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.core.LockPickSettings;
public final class PowderLockPicker extends SubTaskBase {

    public static final PowderLockPicker INSTANCE;

    public static final long PARTICLE_MAX_AGE;

    public static final long FIRST_PARTICLE_TIMEOUT;

    public static final long SUBSEQUENT_PARTICLE_TIMEOUT;

    public static final List SPOT_SEARCH_OFFSETS;

    public static BlockPos targetChestPos;

    public static BlockPos blockingPos;

    public static LockPickSettings activeSettings;

    public static final List liveParticles;

    public static final Set failedSpots;

    public static long lastParticleTimeMs;

    public static Vec3 currentWalkSpot;

    public static Vec3 lastWalkProgressPos;

    public static final CooldownTimer walkStallTimer;

    public static final KeyMovementController sneakKeyController;

    public static RotationHandle activeRotation;

    public static Vec3 aimedLockPos;

    public static Vec3 lastSeenLockPos;

    public static boolean inLockpickPosition;

    public static boolean sawAnyLockParticle;


    private void aimAtLockPoint(Vec3 vec, boolean flag) {
        aimedLockPos = vec;
        ExactAim exactAim = new ExactAim(Rotation.COMPANION.resolveRotation(vec, MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer())));
        AimSettings aimSettings = new AimSettings(activeSettings != null ? activeSettings.getRotationDurationModifier() : 1.0);
        RotationHandle rotationHandle = activeRotation;
        if (rotationHandle != null && rotationHandle.isStateSecondary()) {
            rotationHandle.processTarget(exactAim, aimSettings, flag);
        } else {
            activeRotation = RotationController.invokeWithDefaults(RotationController.INSTANCE, exactAim, aimSettings, false, 4, null);
        }
    }

    public static final boolean isParticleExpired(long longVal, Pair pair) {
        return longVal - ((Number) pair.getSecond()).longValue() > KotlinStdlib.durationInWholeMillis(PARTICLE_MAX_AGE);
    }

    private void moveToViewingSpot(BlockPos pos, Direction direction) {
        PowderLockPicker powderLockPicker;
        BlockPos pos2;
        List list;
        label65: {
            powderLockPicker = this;
            pos2 = pos;
            if (direction != null) {
                List list2 = CollectionsKt.listOf(direction);
                powderLockPicker = this;
                pos2 = pos;
                list = list2;
                if (list2 != null) {
                    break label65;
                }
            }
            list = CollectionsKt.toList(Plane.HORIZONTAL);
        }
        Vec3 vec = powderLockPicker.findBestViewingSpot(pos2, list);
        if (vec == null) {
            this.finishAndInvokeCallback("No reachable spot to see the locks on " + pos + " from, giving up", ((kotlin.jvm.functions.Function1) lockPickSettings -> PowderLockPicker.selectUnreachableOnNoSpot((LockPickSettings) lockPickSettings)));
        } else {
            Vec3 vec2 = MinecraftAccessor.getPlayer().position();
            if (Objects.equals(vec, currentWalkSpot)) {
                Vec3 vec3 = lastWalkProgressPos;
                if (vec3 != null && !(vec2.distanceTo(vec3) > 0.3)) {
                    if (CooldownTimer.hasElapsedWithDefaults(walkStallTimer, false, 1, null)) {
                        String text = KotlinStdlib.durationToString(walkStallTimer.getBaseDuration());
                        NebulaChatLogger.logText("Powder Lock Picker", "Walk to " + vec + " for the chest at " + pos + " went nowhere in " + text + ", trying another spot");
                        failedSpots.add(vec);
                        currentWalkSpot = null;
                        return;
                    }
                } else {
                    lastWalkProgressPos = vec2;
                    walkStallTimer.reset();
                }
                if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                    return;
                }
            } else {
                Double value = PowderChestGeometry.INSTANCE.estimateWalkDistance(vec);
                if (value == null) {
                    NebulaChatLogger.logText("Powder Lock Picker", "No short walk found to " + vec + " for the chest at " + pos + ", trying another spot");
                    failedSpots.add(vec);
                    return;
                }
                if (PowderChestGeometry.INSTANCE.isWalkTooDetoured(value, vec)) {
                    String text2 = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, value, 0, 1, null);
                    this.finishAndInvokeCallback("Seeing the locks on " + pos + " takes a " + text2 + "-block walk round the wall to " + vec + ", giving it up", ((kotlin.jvm.functions.Function1) lockPickSettings -> PowderLockPicker.selectUnreachableOnDetour((LockPickSettings) lockPickSettings)));
                    return;
                }
                currentWalkSpot = vec;
                lastWalkProgressPos = vec2;
                walkStallTimer.reset();
            }
            PowderMacroLogger.INSTANCE.registerText("pickerSpot", vec, ((kotlin.jvm.functions.Function0) () -> PowderLockPicker.formatWalkSpotLog(vec, direction, pos)));
            KeyMovementController.applyKeyStatesDefault(sneakKeyController, null, null, null, null, null, ((activeSettings != null) && (activeSettings.isSneak())), null, 95, null);
            SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(vec);
            PathTravelModes pathTravelModes = new PathTravelModes(false, false, false, false, false, false, 63, null);
            Vec3 vec4 = WorldUtils.centerOf(pos);
            WalkSettings walkSettings = new WalkSettings(PathfindingEngine.SneakPolicy.ALWAYS);
            PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, pathTravelModes, new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> PowderLockPicker.onWalkSpotUnreachable(vec, pos, (java.lang.String) str)), vec4, walkSettings), null, 8, null);
        }
    }


    @Override
    public void stopTask() {
        if (this.isRunning()) {
            NebulaChatLogger.logText("Powder Lock Picker", "Resetting (was picking " + (targetChestPos != null ? targetChestPos : "nothing") + ")");
            this.setRunning(false);
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            this.cancelActiveRotation();
            targetChestPos = null;
            activeSettings = null;
            blockingPos = null;
            liveParticles.clear();
            aimedLockPos = null;
            inLockpickPosition = false;
            super.stopTask();
        }
    }

    public static final Unit onWalkSpotUnreachable(Vec3 vec, BlockPos pos, String str) {
        NebulaChatLogger.logText("Powder Lock Picker", "Can't reach " + vec + " for the chest at " + pos + ", trying another spot");
        failedSpots.add(vec);
        return Unit.INSTANCE;
    }

    @Override
    public void startTask(Object obj, Object obj2) {
        this.startLockpicking((BlockPos) obj, (LockPickSettings) obj2);
    }

    public static final void handleLockParticleOnMainThread(Vec3 vec, String str) {
        if (targetChestPos != null) {
            BlockPos pos = targetChestPos;
            Double value = INSTANCE.distanceToChestSideSurface(vec, pos);
            if (value == null) {
                double distance = vec.distanceTo(WorldUtils.centerOf(pos));
                if (distance <= 2.5) {
                    PowderMacroLogger.INSTANCE.registerText("strayParticle", str, ((kotlin.jvm.functions.Function0) () -> PowderLockPicker.formatStrayParticleLog(str, vec, distance)));
                }
            } else if (INSTANCE.isCloserToNeighborChest(vec, pos, value)) {
                PowderMacroLogger.INSTANCE.registerText("otherChestParticle", str, ((kotlin.jvm.functions.Function0) () -> PowderLockPicker.formatOtherChestParticleLog(str, vec)));
            } else {
                PowderMacroLogger.INSTANCE.registerText("lockParticle", str, ((kotlin.jvm.functions.Function0) () -> PowderLockPicker.formatLockParticleTypeLog(str)));
                long nowMs = System.currentTimeMillis();
                INSTANCE.pruneExpiredParticles(nowMs);
                boolean flag;
                if (aimedLockPos != null) {
                    Vec3 vec2 = aimedLockPos;
                    flag = !(vec2.distanceTo(vec) > 0.2);
                } else {
                    flag = false;
                }
                boolean matched = !flag;
                if (matched) {
                    liveParticles.clear();
                }
                liveParticles.add(TuplesKt.to(vec, nowMs));
                lastSeenLockPos = vec;
                lastParticleTimeMs = nowMs;
                sawAnyLockParticle = true;
                if (matched && inLockpickPosition) {
                    if (PowderMacroLogger.INSTANCE.isENABLED()) {
                        String text = "Powder Macro";
                        NebulaChatLogger.logText(text, "Picker: next lock at " + PowderMacroLogger.INSTANCE.resolveText(vec) + ", turning to it");
                    }
                    INSTANCE.aimAtLockPoint(vec, true);
                }
            }
        }
    }

    public static final String formatPickerSituationLog(Vec3 vec, boolean flag, Direction direction) {
        String str;
        label43: {
            if (vec != null) {
                String text;
                label40: {
                    str = PowderMacroLogger.INSTANCE.resolveText(vec);
                    if (direction != null) {
                        text = direction.name();
                        if (text != null) {
                            text = text.toLowerCase(Locale.ROOT);
                            break label40;
                        }
                    }
                    text = null;
                }
                str = "at " + str + " on the " + text + " face";
                if ("at " + str + " on the " + text + " face" != null) {
                    break label43;
                }
            }
            str = "not showing";
        }
        String text2;
        String text3;
        String text4;
        label32: {
            text2 = flag ? "in position" : "not in position";
            text3 = PowderMacroLogger.INSTANCE.resolveText(MinecraftAccessor.getPlayer().position());
            if (blockingPos != null) {
                BlockPos pos = blockingPos;
                String text5 = text3;
                String text6 = text2;
                String text7 = str;
                String text8 = ", " + PowderMacroLogger.INSTANCE.resolveTextEntry(pos) + " in the way";
                str = text7;
                text2 = text6;
                text3 = text5;
                text4 = text8;
                if (text8 != null) {
                    break label32;
                }
            }
            text4 = "";
        }
        String text9 = text4;
        String text10 = text3;
        String text11 = text2;
        String text12 = str;
        return "Picker: lock " + text12 + ", " + text11 + " at " + text10 + text9;
    }

    private void stopWalkingAndApplySneak() {
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        KeyMovementController.applyKeyStatesDefault(sneakKeyController, null, null, null, null, null, ((activeSettings != null) && (activeSettings.isSneak())), null, 95, null);
    }

    public static final String formatStrayParticleLog(String str, Vec3 vec, double doubleVal) {
        String text = PowderMacroLogger.INSTANCE.resolveText(vec);
        String text2 = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, doubleVal, 0, 1, null);
        String text3 = text;
        return "Picker: ignoring " + str + " at " + text3 + ", " + text2 + " blocks from the chest's middle";
    }

    private Vec3 computeAverageLockPosition() {
        List list = liveParticles;
        List list2 = !list.isEmpty() ? list : null;
        if (list2 != null) {
            Iterable iterable = list2;
            Vec3 ZERO = Vec3.ZERO;
            Vec3 vec = ZERO;
            for (Object item : iterable) {
                Pair pair = (Pair) item;
                Vec3 vec2 = (Vec3) pair.component1();
                vec = vec.add(vec2);
            }
            if (vec != null) {
                return vec.scale(1.0 / (double) liveParticles.size());
            }
        }
        return null;
    }

    public static final Runnable selectUnreachableOnNoSpot(LockPickSettings lockPickSettings) {
        return lockPickSettings.getUnreachableCallback();
    }

    public final String getStatusSummary() {
        if (!this.isRunning()) {
            return "idle";
        } else {
            String str;
            String text;
            label18: {
                str = targetChestPos != null ? PowderMacroLogger.INSTANCE.resolveVarGetY(targetChestPos) : null;
                if (blockingPos != null) {
                    text = PowderMacroLogger.INSTANCE.resolveVarGetY(blockingPos);
                    if (text != null) {
                        break label18;
                    }
                }
                text = "none";
            }
            int count = liveParticles.size();
            boolean flag = sawAnyLockParticle;
            long val = System.currentTimeMillis() - lastParticleTimeMs;
            int count2 = failedSpots.size();
            long val2 = val;
            boolean matched = flag;
            int idx = count;
            String text2 = text;
            String text3 = str;
            return "chest " + text3 + ", blocker " + text2 + ", " + idx + " live particles, saw any " + matched + ", last " + val2 + "ms ago, " + count2 + " failed spots";
        }
    }

    public static final String formatWalkSpotLog(Vec3 vec, Direction direction, BlockPos pos) {
        String str;
        String text;
        label18: {
            text = PowderMacroLogger.INSTANCE.resolveText(vec);
            if (direction != null) {
                str = direction.name();
                if (str != null) {
                    str = str.toLowerCase(Locale.ROOT);
                    if (str != null) {
                        break label18;
                    }
                }
            }
            str = "(no lock yet)";
        }
        String text2 = PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
        String text3 = str;
        String text4 = text;
        return "Picker: walking to " + text4 + " to see the " + text3 + " face of the chest at " + text2;
    }


    public static final boolean evaluateRemoveIfPredicate(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final Runnable selectFailCallback(LockPickSettings lockPickSettings) {
        return lockPickSettings.getFailCallback();
    }

    public final BlockPos getTargetChestPos() {
        return targetChestPos;
    }

    public void startOrUpdateSettings(BlockPos pos, LockPickSettings lockPickSettings) {
        if (!this.isRunning()) {
            this.startLockpicking(pos, lockPickSettings);
        } else {
            activeSettings = lockPickSettings;
        }
    }

    public final void onChestOpenedConfirmation() {
        if (this.isRunning() && sawAnyLockParticle) {
            this.completeLockpicking("Server confirmed the chest opened");
        }
    }

    private void pruneExpiredParticles(long longVal) {
        final kotlin.jvm.functions.Function1 captured1 = pair -> PowderLockPicker.isParticleExpired(longVal, (kotlin.Pair) pair);
        liveParticles.removeIf(((java.util.function.Predicate) arg -> PowderLockPicker.evaluateRemoveIfPredicate(captured1, arg)));
    }

    private boolean hasClearSightToLock(BlockPos pos, Vec3 vec) {
        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
        BlockHitResult blockHitResult = RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, eyePosition, vec, false, false, false, false, null, 124, null);
        if (blockHitResult.getType() == HitResult.Type.BLOCK && !(blockHitResult.getLocation().distanceTo(eyePosition) >= eyePosition.distanceTo(vec) - 0.05)) {
            if (PowderTunnelScanner.INSTANCE.isMineableBlock(WorldUtils.getBlockStateOrCached(blockHitResult.getBlockPos())) && WorldUtils.centerOf(blockHitResult.getBlockPos()).distanceTo(WorldUtils.centerOf(pos)) <= 2.0 && eyePosition.distanceTo(WorldUtils.centerOf(blockHitResult.getBlockPos())) <= MinecraftAccessor.getPlayer().blockInteractionRange()) {
                blockingPos = blockHitResult.getBlockPos();
            }
            return false;
        } else {
            return true;
        }
    }

    public static final String formatOtherChestParticleLog(String str, Vec3 vec) {
        return "Picker: ignoring " + str + " at " + PowderMacroLogger.INSTANCE.resolveText(vec) + ", a lock of the chest beside it";
    }

    private Double distanceToChestSideSurface(Vec3 vec, BlockPos pos) {
        AABB bounds = new AABB(pos);
        if (vec.x > bounds.minX && vec.x < bounds.maxX && vec.z > bounds.minZ && vec.z < bounds.maxZ) {
            return null;
        } else {
            double value = Math.max(bounds.minX - vec.x, Math.max(0.0, vec.x - bounds.maxX));
            double value2 = Math.max(bounds.minY - vec.y, Math.max(0.0, vec.y - bounds.maxY));
            double value3 = Math.max(bounds.minZ - vec.z, Math.max(0.0, vec.z - bounds.maxZ));
            Double value4 = Math.sqrt(value * value + value2 * value2 + value3 * value3);
            double value5 = value4.doubleValue();
            return value5 <= 0.3 ? value4 : null;
        }
    }

    static {
        INSTANCE = new PowderLockPicker();
        PARTICLE_MAX_AGE = DurationKt.toDuration(250, DurationUnit.MILLISECONDS);
        FIRST_PARTICLE_TIMEOUT = DurationKt.toDuration(2, DurationUnit.SECONDS);
        SUBSEQUENT_PARTICLE_TIMEOUT = DurationKt.toDuration(2500, DurationUnit.MILLISECONDS);
        Iterable intRange = new IntRange(1, 2);
        Collection list = new ArrayList();
        Iterator it = intRange.iterator();
        while (it.hasNext()) {
            int idx = ((IntIterator) it).nextInt();
            int index = idx;
            Iterable intRange2 = new IntRange(-3, 0);
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange2, 10));
            Iterator it2 = intRange2.iterator();
            while (it2.hasNext()) {
                int offset = ((IntIterator) it2).nextInt();
                list2.add(TuplesKt.to(index, offset));
            }
            Iterable iterable = (List) list2;
            CollectionsKt.addAll(list, iterable);
        }
        SPOT_SEARCH_OFFSETS = (List) list;
        liveParticles = new ArrayList();
        failedSpots = new LinkedHashSet();
        walkStallTimer = new CooldownTimer(DurationKt.toDuration(1500, DurationUnit.MILLISECONDS));
        sneakKeyController = new KeyMovementController();
    }

    public void startLockpicking(BlockPos pos, LockPickSettings lockPickSettings) {
        NebulaChatLogger.logText("Powder Lock Picker", "Starting: chest at " + pos);
        this.stopIfRunning();
        targetChestPos = pos;
        activeSettings = lockPickSettings;
        blockingPos = null;
        liveParticles.clear();
        failedSpots.clear();
        lastParticleTimeMs = System.currentTimeMillis();
        sawAnyLockParticle = false;
        aimedLockPos = null;
        lastSeenLockPos = null;
        inLockpickPosition = false;
        currentWalkSpot = null;
        this.setRunning(true);
    }

    private void finishAndInvokeCallback(String str, Function1 callback) {
        NebulaChatLogger.logText("Powder Lock Picker", str);
        Runnable task = activeSettings != null ? (Runnable) callback.invoke(activeSettings) : null;
        this.stopTask();
        if (task != null) {
            task.run();
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        Object direction = null;
        if (this.isRunning()) {
            if (targetChestPos != null) {
                BlockPos pos = targetChestPos;
                if (!(WorldUtils.getBlockStateOrCached(pos).getBlock() instanceof ChestBlock)) {
                    this.completeLockpicking("Chest at " + pos + " is gone");
                } else {
                    long nowMs = System.currentTimeMillis();
                    this.pruneExpiredParticles(nowMs);
                    Vec3 vec = this.computeAverageLockPosition();
                    inLockpickPosition = false;
                    Object vec2 = vec;
                    if (vec == null) {
                        if (lastSeenLockPos != null) {
                            Vec3 vec3 = lastSeenLockPos;
                            vec2 = nowMs - lastParticleTimeMs <= KotlinStdlib.durationInWholeMillis(SUBSEQUENT_PARTICLE_TIMEOUT) ? vec3 : null;
                        } else {
                            vec2 = null;
                        }
                    }
                    Vec3 vec4;
                    label169: {
                        vec4 = ((Vec3) vec2);
                        if (vec4 != null) {
                            vec2 = vec4.subtract(WorldUtils.centerOf(pos));
                            if (vec2 != null) {
                                Vec3 vec5 = ((Vec3) vec2);
                                Iterable HORIZONTAL = Plane.HORIZONTAL;
                                Iterator it = HORIZONTAL.iterator();
                                if (!it.hasNext()) {
                                    throw new NoSuchElementException();
                                }
                                Object obj = it.next();
                                if (!it.hasNext()) {
                                    vec2 = obj;
                                } else {
                                    Direction direction2 = (Direction) obj;
                                    double value = vec5.x * (double) direction2.getUnitVec3i().getX() + vec5.z * (double) direction2.getUnitVec3i().getZ();
                                    do {
                                        Object item = it.next();
                                        Direction direction3 = (Direction) item;
                                        double value2 = vec5.x * (double) direction3.getUnitVec3i().getX() + vec5.z * (double) direction3.getUnitVec3i().getZ();
                                        if (Double.compare(value, value2) < 0) {
                                            obj = item;
                                            value = value2;
                                        }
                                    } while (it.hasNext());
                                    vec2 = obj;
                                }
                                direction = (vec2);
                                break label169;
                            }
                        }
                        direction = null;
                    }
                    Direction direction4 = ((Direction) direction);
                    blockingPos = null;
                    boolean flag = direction4 != null && WorldUtils.getBlockStateOrCached(pos.relative(direction4)).getBlock() instanceof ChestBlock;
                    boolean matched = vec4 == null || flag || this.hasClearSightToLock(pos, vec4);
                    boolean matched2 = matched && PowderChestGeometry.isWithinChestSightRangeDefault(PowderChestGeometry.INSTANCE, pos, null, 2, null);
                    final Vec3 captured2 = vec4;
                    PowderMacroLogger.INSTANCE.registerText("pickerSituation", direction4 + " " + matched2 + " " + blockingPos, ((kotlin.jvm.functions.Function0) () -> PowderLockPicker.formatPickerSituationLog(captured2, matched2, direction4)));
                    if (blockingPos != null) {
                        this.cancelActiveRotation();
                        this.stopWalkingAndApplySneak();
                    } else if (!matched2) {
                        this.cancelActiveRotation();
                        if (vec4 == null) {
                            lastParticleTimeMs = nowMs;
                        }
                        PowderLockPicker powderLockPicker = this;
                        BlockPos pos2 = pos;
                        Direction direction5;
                        if (direction4 != null) {
                            powderLockPicker = this;
                            pos2 = pos;
                            direction5 = !flag ? direction4 : null;
                        } else {
                            direction5 = null;
                        }
                        powderLockPicker.moveToViewingSpot(pos2, direction5);
                    } else {
                        this.stopWalkingAndApplySneak();
                        inLockpickPosition = true;
                        if (vec == null) {
                            long val = sawAnyLockParticle ? SUBSEQUENT_PARTICLE_TIMEOUT : FIRST_PARTICLE_TIMEOUT;
                            if (nowMs - lastParticleTimeMs > KotlinStdlib.durationInWholeMillis(val)) {
                                String str = sawAnyLockParticle ? "Lock particles stopped but the chest is still locked" : "No lock particles ever arrived, click likely didn't register";
                                this.finishAndInvokeCallback(str, ((kotlin.jvm.functions.Function1) lockPickSettings -> PowderLockPicker.selectFailCallback((LockPickSettings) lockPickSettings)));
                            }
                        } else {
                            PowderLockPicker powderLockPicker2 = this;
                            Vec3 vec6 = vec;
                            boolean matched3;
                            if (aimedLockPos != null) {
                                Vec3 vec7 = aimedLockPos;
                                boolean matched4 = vec7.distanceTo(vec) > 0.2;
                                powderLockPicker2 = this;
                                vec6 = vec;
                                matched3 = !matched4;
                            } else {
                                matched3 = false;
                            }
                            powderLockPicker2.aimAtLockPoint(vec6, !matched3);
                        }
                    }
                }
            }
        }
    }

    private Vec3 findBestViewingSpot(BlockPos pos, List list) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        double value = player.getEyePosition().y - player.getY();
        Iterable iterable = list;
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            Direction direction = (Direction) item;
            Vec3 chestFaceCenter = INSTANCE.getChestFaceCenter(pos, direction);
            Iterable iterable2 = SPOT_SEARCH_OFFSETS;
            Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
            for (Object item2 : iterable2) {
                Pair pair = (Pair) item2;
                int idx = ((Number) pair.component1()).intValue();
                int index = ((Number) pair.component2()).intValue();
                list3.add(pos.relative(direction, idx).offset(0, index, 0));
            }
            iterable2 = (List) list3;
            Collection list4 = new ArrayList();
            for (Object item3 : iterable2) {
                BlockPos pos2 = (BlockPos) item3;
                if (PowderChestGeometry.INSTANCE.isStandableSpot(pos2)) {
                    list4.add(item3);
                }
            }
            iterable2 = (List) list4;
            list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
            for (Object item4 : iterable2) {
                BlockPos pos3 = (BlockPos) item4;
                list3.add(WorldUtils.bottomCenterOf(pos3));
            }
            iterable2 = (List) list3;
            list3 = new ArrayList();
            for (Object item5 : iterable2) {
                Vec3 vec = (Vec3) item5;
                Vec3 vec2 = vec.add(0.0, value, 0.0);
                if (!failedSpots.contains(vec) && PowderChestGeometry.INSTANCE.isWithinChestSightRange(pos, vec2) && vec2.distanceTo(chestFaceCenter) <= player.blockInteractionRange()) {
                    list3.add(item5);
                }
            }
            Iterable iterable3 = (List) list3;
            CollectionsKt.addAll(list2, iterable3);
        }
        iterable = (List) list2;
        Iterator it = iterable.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            list2 = (Collection) it.next();
            if (!it.hasNext()) {
                obj = list2;
            } else {
                Vec3 vec3 = (Vec3) list2;
                double distance = vec3.distanceTo(player.position());
                do {
                    Object item6 = it.next();
                    Vec3 vec4 = (Vec3) item6;
                    double distance2 = vec4.distanceTo(player.position());
                    if (Double.compare(distance, distance2) > 0) {
                        list2 = (Collection) item6;
                        distance = distance2;
                    }
                } while (it.hasNext());
                obj = list2;
            }
        }
        return (Vec3) obj;
    }

    public static final Runnable selectUnreachableOnDetour(LockPickSettings lockPickSettings) {
        return lockPickSettings.getUnreachableCallback();
    }

    public final BlockPos getBlockingPos() {
        return blockingPos;
    }

    public static final String formatLockParticleTypeLog(String str) {
        return "Picker: lock particles are " + str;
    }

    private void cancelActiveRotation() {
        if (activeRotation != null) {
            activeRotation.processTarget();
        }
        activeRotation = null;
    }

    private void completeLockpicking(String str) {
        this.finishAndInvokeCallback("Completing: " + str, ((kotlin.jvm.functions.Function1) lockPickSettings -> PowderLockPicker.selectSuccessCallback((LockPickSettings) lockPickSettings)));
    }

    @Subscribe
    public final void onReceive(PacketEvent.Receive receive) {
        Packet packet = receive.getPacket();
        if (packet instanceof ClientboundLevelParticlesPacket) {
            ClientboundLevelParticlesPacket clientboundLevelParticlesPacket = (packet instanceof ClientboundLevelParticlesPacket ? (ClientboundLevelParticlesPacket) packet : null);
            Vec3 vec = new Vec3(clientboundLevelParticlesPacket.getX(), clientboundLevelParticlesPacket.getY(), clientboundLevelParticlesPacket.getZ());
            Identifier key = BuiltInRegistries.PARTICLE_TYPE.getKey(clientboundLevelParticlesPacket.getParticle().getType());
            String str = (key != null ? key.getPath() : null) + " x" + clientboundLevelParticlesPacket.getCount() + " speed " + clientboundLevelParticlesPacket.getMaxSpeed();
            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> PowderLockPicker.handleLockParticleOnMainThread(vec, str)));
        }
    }

    private Vec3 getChestFaceCenter(BlockPos pos, Direction direction) {
        return WorldUtils.centerOf(pos).add(Vec3.atLowerCornerOf(direction.getUnitVec3i()).scale(0.4));
    }

    private boolean isCloserToNeighborChest(Vec3 vec, BlockPos pos, double doubleVal) {
        BlockPos pos2 = BlockPos.containing(vec);
        Iterable iterable = BlockPos.betweenClosed(pos2.offset(-1, -1, -1), pos2.offset(1, 1, 1));
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            Iterator it = iterable.iterator();
            while (true) {
                if (!it.hasNext()) {
                    flag = false;
                    break;
                }
                label37: {
                    Object obj = it.next();
                    BlockPos pos3 = (BlockPos) obj;
                    if (!Objects.equals(pos3, pos) && WorldUtils.getBlockStateOrCached(pos3).getBlock() instanceof ChestBlock) {
                        Double value = INSTANCE.distanceToChestSideSurface(vec, pos3);
                        if ((value != null ? value : Double.MAX_VALUE) < doubleVal) {
                            flag = true;
                            break label37;
                        }
                    }
                    flag = false;
                }
                if (flag) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    public static final Runnable selectSuccessCallback(LockPickSettings lockPickSettings) {
        return lockPickSettings.getCallback();
    }
}
