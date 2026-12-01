package zip.nebula.client.feature.carnival;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequenceScope;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.WorldEvents.EntityTrackEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class CatchAFishGame implements CarnivalMinigame {

    public static final CatchAFishGame INSTANCE = new CatchAFishGame();

    public static final String GAME_NAME = "Catch a Fish";

    public static final String NPC_NAME = "Carnival Fisherman";

    public static final Vec3 NPC_POSITION = new Vec3(-81.5, 72.0, 29.5);

    public static final String DIALOGUE_ACCEPT = "[You guessed it!]";

    public static final String ROD_ITEM_ID = "CARNIVAL_FISHING_ROD";

    public static final Map fishByStand = new LinkedHashMap();

    public static final HashMap motionTrackers = new HashMap();

    public static ArmorStand lockedTargetStand;

    public static Vec3 predictedAimPoint;

    public static final com.github.benmanes.caffeine.cache.Cache recentlyHookedStands = Caffeine.newBuilder().expireAfterWrite(1500L, TimeUnit.MILLISECONDS).build();

    public static RotationHandle activeRotation;

    public static ArmorStand lastTargetedStand;

    public static TimeMark castCooldownStart;

    public static double expectedFlightTicks = 20.0;

    public static FishingHook ignoredHook;

    public static TimeMark retractCooldownStart;

    @Override
    public void onGameStart() {
        fishByStand.clear();
        fishByStand.putAll(this.scanFishEntities());
        final kotlin.jvm.functions.Function1 captured1 = intVal -> CatchAFishGame.isEntityMissing((java.lang.Integer) intVal);
        motionTrackers.keySet().removeIf(((java.util.function.Predicate) arg -> CatchAFishGame.invokeRemovalPredicate(captured1, arg)));
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player.fishing != ignoredHook) {
            ignoredHook = null;
        }
        FishingHook fishingHook;
        if (player.fishing != null) {
            FishingHook fishing = player.fishing;
            fishingHook = fishing != ignoredHook ? fishing : null;
        } else {
            fishingHook = null;
        }
        FishingHook fishingHook2 = fishingHook;
        if (fishingHook2 == null) {
            this.tryCastAtBestFish();
        } else {
            castCooldownStart = null;
            ArmorStand armorStand = this.findHookedFishStand(fishingHook2);
            if (armorStand != null) {
                recentlyHookedStands.put(armorStand, Unit.INSTANCE);
                InputController.INSTANCE.leftClick();
                if (CarnivalMacroFeature.INSTANCE.getPreAim()) {
                    this.aimAtBestFish();
                }
            } else {
                if (CarnivalMacroFeature.INSTANCE.getPreAim()) {
                    this.aimAtBestFish();
                }
                if ((double) fishingHook2.tickCount > expectedFlightTicks + (double) 4) {
                    InputController.INSTANCE.rightClick();
                    ignoredHook = fishingHook2;
                    retractCooldownStart = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
                }
            }
        }
    }

    private void tryCastAtBestFish() {
        CatchAFishGame.FishAimSolution fishAimSolution = this.aimAtBestFish();
        TimeMark timeMark = castCooldownStart;
        if (timeMark != null) {
            if (KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark), DurationKt.toDuration(ServerPingTracker.INSTANCE.getDistancePrimary() * (double) 2 + (double) 500, DurationUnit.MILLISECONDS)) < 0) {
                return;
            }
            castCooldownStart = null;
        }
        if (fishAimSolution != null) {
            TimeMark timeMark2 = retractCooldownStart;
            if (timeMark2 == null || KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark2), DurationKt.toDuration(100, DurationUnit.MILLISECONDS)) >= 0) {
                Rotation rotationSecondary = Rotation.COMPANION.getRotationSecondary();
                double value = RangesKt.coerceIn(Math.toDegrees(Math.atan(0.15 / fishAimSolution.getHorizontalDistance())), 0.4, 1.5);
                if (!((double) Math.abs(Rotation.COMPANION.resolveFactorAlt(rotationSecondary.getYaw() - fishAimSolution.getAimRotation().getYaw())) > value) && !((double) Math.abs(rotationSecondary.getPitch() - fishAimSolution.getAimRotation().getPitch()) > 1.0)) {
                    InputController.INSTANCE.rightClick();
                    castCooldownStart = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
                    expectedFlightTicks = fishAimSolution.getFlightTicks();
                }
            }
        }
    }


    public static final boolean hasReelBarName(ArmorStand armorStand) {
        return armorStand.hasCustomName() && NebulaRuntime.parseTextSecondary(armorStand.getCustomName().getString()).contains("|||||");
    }

    private CatchAFishGame.ArcImpact simulateHookArc(double doubleVal, double doubleVal2, List list) {
        double value = Math.toRadians(doubleVal);
        double value2 = 1.5 * Math.cos(value);
        double value3 = -1.5 * Math.sin(value);
        double value4 = 0.0;
        double value5 = 0.0;
        for (int i = 0; i < 60; i++) {
            if (value4 + value2 >= doubleVal2) {
                double value6 = (doubleVal2 - value4) / value2;
                if (list != null) {
                    list.add(new Vec3(doubleVal2, value5 + value3 * value6, 0.0));
                }
                return new CatchAFishGame.ArcImpact(value5 + value3 * value6, (double) i + value6);
            }
            value4 += value2;
            value5 += value3;
            if (list != null) {
                list.add(new Vec3(value4, value5, 0.0));
            }
            value3 = (value3 - 0.04) * 0.92;
            value2 *= 0.92;
        }
        return null;
    }

    private CatchAFishGame.FishAimSolution aimAtBestFish() {
        CatchAFishGame.FishAimSolution fishAimSolution = this.selectBestFishTarget();
        if (fishAimSolution == null) {
            this.clearRotationState();
            return null;
        } else {
            CatchAFishGame.FishAimSolution fishAimSolution2 = fishAimSolution;
            activeRotation = RotationController.INSTANCE.computeRotationHandle(new ExactAim(fishAimSolution2.getAimRotation()), new AimSettings(CarnivalMacroFeature.INSTANCE.getRotationSpeed().doubleValue()), fishAimSolution2.getArmorStand() != lastTargetedStand);
            lastTargetedStand = fishAimSolution2.getArmorStand();
            lockedTargetStand = fishAimSolution2.getArmorStand();
            predictedAimPoint = fishAimSolution2.getInterceptPos();
            return fishAimSolution2;
        }
    }


    private CatchAFishGame.FishAimSolution selectBestFishTarget() {
        Iterable entries = fishByStand.entrySet();
        Collection list = new ArrayList();
        for (Object item : entries) {
            Entry entry = (Entry) item;
            if (!((ArmorStand) entry.getKey()).hasCustomName() && recentlyHookedStands.getIfPresent(entry.getKey()) == null) {
                list.add(item);
            }
        }
        entries = (List) list;
        list = new ArrayList();
        for (Object item2 : entries) {
            Entry entry2 = (Entry) item2;
            CatchAFishGame.FishAimSolution fishAimSolution = INSTANCE.evaluateFishTarget((ArmorStand) entry2.getKey(), (CatchAFishGame.FishTier) entry2.getValue());
            if (fishAimSolution != null) {
                CatchAFishGame.FishAimSolution fishAimSolution2 = fishAimSolution;
                list.add(fishAimSolution2);
            }
        }
        List list2 = (List) list;
        Iterable iterable = list2;
        Iterator it = iterable.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item3 = it.next();
            if (!it.hasNext()) {
                obj = item3;
            } else {
                CatchAFishGame.FishAimSolution fishAimSolution3 = (CatchAFishGame.FishAimSolution) item3;
                double score = fishAimSolution3.getScore();
                do {
                    Object item4 = it.next();
                    CatchAFishGame.FishAimSolution fishAimSolution4 = (CatchAFishGame.FishAimSolution) item4;
                    double score2 = fishAimSolution4.getScore();
                    if (Double.compare(score, score2) < 0) {
                        item3 = item4;
                        score = score2;
                    }
                } while (it.hasNext());
                obj = item3;
            }
        }
        obj = (CatchAFishGame.FishAimSolution) obj;
        if ((CatchAFishGame.FishAimSolution) obj == null) {
            return null;
        } else {
            CatchAFishGame.FishAimSolution fishAimSolution5 = (CatchAFishGame.FishAimSolution) obj;
            Iterable iterable2 = list2;
            Iterator it2 = iterable2.iterator();
            obj = null;
            while (it2.hasNext()) {
                    Object item5 = it2.next();
                    CatchAFishGame.FishAimSolution fishAimSolution6 = (CatchAFishGame.FishAimSolution) item5;
                    if (fishAimSolution6.getArmorStand() != lastTargetedStand) {
                        continue;
                    }
                    obj = item5;
                    break;
                }
            obj = (CatchAFishGame.FishAimSolution) obj;
            if ((CatchAFishGame.FishAimSolution) obj == null) {
                return fishAimSolution5;
            } else {
                CatchAFishGame.FishAimSolution fishAimSolution7 = (CatchAFishGame.FishAimSolution) obj;
                return fishAimSolution7.getScore() >= fishAimSolution5.getScore() * 0.85 ? fishAimSolution7 : fishAimSolution5;
            }
        }
    }

    @Override
    public String getGameName() {
        return GAME_NAME;
    }

    @Override
    public Vec3 getStartPosition() {
        return NPC_POSITION;
    }

    private Map scanFishEntities() {
        Vec3 vec = MinecraftAccessor.getPlayer().position();
        double value = 20.0;
        AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(SequencesKt.filter(sequence, CatchAFishGame.ArmorStandFilter.INSTANCE), new CatchAFishGame.WithinRadiusPredicate(vec, value)), ((kotlin.jvm.functions.Function1) armorStand -> CatchAFishGame.isValidFishStand((ArmorStand) armorStand)));
        LinkedHashMap map = new LinkedHashMap();
        Map map2 = map;
        label22: for (Object item : KotlinResultUtils.iterable(sequence2)) {
            ArmorStand armorStand2 = (ArmorStand) item;
            String str = MobHeadTextureUtil.resolveLabelForEntity(armorStand2, null, 1, null);
            Iterable entries = CatchAFishGame.FishTier.getEntries();
            for (Object item2 : entries) {
                CatchAFishGame.FishTier fishTier = (CatchAFishGame.FishTier) item2;
                if (str.startsWith(fishTier.getTexturePrefix())) {
                    CatchAFishGame.FishTier fishTier2 = (CatchAFishGame.FishTier) item2;
                    map2.put(item, fishTier2);
                    continue label22;
                }
            }
            throw new NoSuchElementException("Collection contains no element matching the predicate.");
        }
        return map2;
    }

    private void clearRotationState() {
        if (activeRotation != null) {
            activeRotation.processTarget();
        }
        activeRotation = null;
        lastTargetedStand = null;
        lockedTargetStand = null;
        predictedAimPoint = null;
    }

    public static CatchAFishGame.ArcImpact simulateHookArcDefault(CatchAFishGame catchAFishGame, double doubleVal, double doubleVal2, List list, int idx, Object obj) {
        if ((idx & 4) != 0) {
            list = null;
        }
        return catchAFishGame.simulateHookArc(doubleVal, doubleVal2, list);
    }

    public static final boolean invokeRemovalPredicate(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    @Override
    public String getNpcName() {
        return NPC_NAME;
    }

    @Override
    public String getStartChatTrigger() {
        return ROD_ITEM_ID;
    }

    public static final boolean isEntityMissing(Integer intVal) {
        return MinecraftAccessor.getLevel().getEntity(intVal) == null;
    }

    @Override
    public void onGameStop() {
        this.clearRotationState();
        fishByStand.clear();
        motionTrackers.clear();
        recentlyHookedStands.invalidateAll();
        castCooldownStart = null;
        ignoredHook = null;
        retractCooldownStart = null;
    }

    @Override
    public void onPacketReceive(PacketProcessEvent.Pre pre) {
        Packet packet = pre.getPacket();
        Object clientboundEntityPositionSyncPacket = packet instanceof ClientboundEntityPositionSyncPacket ? packet : null;
        if (packet instanceof ClientboundEntityPositionSyncPacket) {
            ClientboundEntityPositionSyncPacket clientboundEntityPositionSyncPacket2 = ((ClientboundEntityPositionSyncPacket) clientboundEntityPositionSyncPacket);
            ClientLevel level = MinecraftAccessor.getLevel();
            if ((level != null ? level.getEntity(clientboundEntityPositionSyncPacket2.id()) : null) instanceof ArmorStand) {
                Map map = motionTrackers;
                Integer intVal = clientboundEntityPositionSyncPacket2.id();
                Object obj = map.get(intVal);
                if (obj == null) {
                    Object fishMotionTracker = new CatchAFishGame.FishMotionTracker();
                    map.put(intVal, ((CatchAFishGame.FishMotionTracker) fishMotionTracker));
                    clientboundEntityPositionSyncPacket = ((fishMotionTracker));
                } else {
                    clientboundEntityPositionSyncPacket = obj;
                }
                ((CatchAFishGame.FishMotionTracker)(clientboundEntityPositionSyncPacket)).recordSample(clientboundEntityPositionSyncPacket2.values().position(), clientboundEntityPositionSyncPacket2.values().yRot());
            }
        }
    }

    private boolean hasClearArcPath(CatchAFishGame.CastTrajectory castTrajectory, Vec3 vec) {
        List list = new ArrayList();
        if (this.simulateHookArc((double) castTrajectory.getAimRotation().getPitch(), castTrajectory.getHorizontalDistance(), list) == null) {
            return false;
        } else {
            double value = (vec.x - castTrajectory.getLaunchOrigin().x) / castTrajectory.getHorizontalDistance();
            double value2 = (vec.z - castTrajectory.getLaunchOrigin().z) / castTrajectory.getHorizontalDistance();
            Vec3 launchOrigin = castTrajectory.getLaunchOrigin();
            for (Vec3 vec2 : ((Iterable<Vec3>)(list))) {
                Vec3 vec3 = new Vec3(castTrajectory.getLaunchOrigin().x + value * vec2.x, castTrajectory.getLaunchOrigin().y + vec2.y, castTrajectory.getLaunchOrigin().z + value2 * vec2.x);
                if (MinecraftAccessor.getLevel().clip(new ClipContext(launchOrigin, vec3, Block.COLLIDER, Fluid.NONE, MinecraftAccessor.getPlayer())).getType() != HitResult.Type.MISS) {
                    return false;
                }
                launchOrigin = vec3;
            }
            return true;
        }
    }

    public static final boolean isValidFishStand(ArmorStand armorStand) {
        boolean flag = false;
        if (armorStand.tickCount > 280) {
            return false;
        } else {
            String str = MobHeadTextureUtil.resolveLabelForEntity(armorStand, null, 1, null);
            if (str == null) {
                return false;
            } else {
                String text = str;
                Sequence sequence = SequencesKt.sequence(new CatchAFishGame.NearbyWaterBlockSequence(armorStand, null));
                Iterator it = sequence.iterator();
                flag = true;
                while (it.hasNext()) {
                        Object obj = it.next();
                        BlockPos pos = (BlockPos) obj;
                        if (MinecraftAccessor.getLevel().getFluidState(pos).isEmpty()) {
                            continue;
                        }
                        flag = false;
                        break;
                    }
                if (flag) {
                    return false;
                } else {
                    Iterable entries = CatchAFishGame.FishTier.getEntries();
                    boolean matched;
                    if (entries instanceof Collection && ((Collection) entries).isEmpty()) {
                        matched = false;
                    } else {
                        it = entries.iterator();
                        matched = false;
                        while (it.hasNext()) {
                            Object item = it.next();
                            CatchAFishGame.FishTier fishTier = (CatchAFishGame.FishTier) item;
                            if (text.startsWith(fishTier.getTexturePrefix())) {
                                matched = true;
                                break;
                            }
                        }
                    }
                    return matched;
                }
            }
        }
    }

    private CatchAFishGame.CastTrajectory solveCastTrajectory(Vec3 vec, Vec3 vec2) {
        float amount = 0.0F;
        amount = Rotation.COMPANION.resolveRotationSecondary(vec2, vec).getYaw();
        Vec3 vec3 = null;
        vec3 = vec;
        byte sizeDp = 2;
        for (int i = 0; i < sizeDp; i++) {
            double value = Math.toRadians((double) amount);
            vec3 = new Vec3(vec.x - Math.cos(value) * 0.16, vec.y - 0.1, vec.z - Math.sin(value) * 0.16);
            amount = Rotation.COMPANION.resolveRotationSecondary(vec2, vec3).getYaw();
        }
        double value2 = Math.hypot(vec2.x - vec3.x, vec2.z - vec3.z);
        double value3 = vec2.y - vec3.y;
        double value4 = 0.0;
        value4 = 89.0;
        double value5 = 0.0;
        value5 = -45.0;
        CatchAFishGame.ArcImpact arcImpact = simulateHookArcDefault(this, value5, value2, null, 4, null);
        if (arcImpact == null) {
            return null;
        } else if (arcImpact.getEndHeight() < value3) {
            return null;
        } else {
            byte sizeDp2 = 24;
            for (int j = 0; j < sizeDp2; j++) {
                double value6 = (value4 + value5) / (double) 2;
                CatchAFishGame.ArcImpact arcImpact2 = simulateHookArcDefault(INSTANCE, value6, value2, null, 4, null);
                if (arcImpact2 != null && !(arcImpact2.getEndHeight() < value3)) {
                    value5 = value6;
                } else {
                    value4 = value6;
                }
            }
            arcImpact = simulateHookArcDefault(this, value5, value2, null, 4, null);
            if (arcImpact == null) {
                return null;
            } else {
                CatchAFishGame.ArcImpact arcImpact3 = arcImpact;
                return new CatchAFishGame.CastTrajectory(new Rotation(amount, (float) value5), arcImpact3.getFlightTicks(), vec3, value2);
            }
        }
    }

    @Override
    public String getEndChatTrigger() {
        return DIALOGUE_ACCEPT;
    }


    @Override
    public void onRenderWorld(Render3DEvent render3DEvent) {
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(fishByStand.entrySet()))) {
            Color color;
            if (Objects.equals(entry.getKey(), lockedTargetStand)) {
                color = Color.WHITE;
            } else {
                Color color2 = switch(((CatchAFishGame.FishTier) entry.getValue())) {
                    case Red ->
                        Color.RED;
                    case Blue ->
                        Color.BLUE;
                    case Yellow ->
                        Color.YELLOW;
                    default ->
                        throw new NoWhenBranchMatchedException();
                };
                color = ColorUtil.withAlpha(color2, 120);
            }
            Color color3 = color;
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, WorldUtils.cubeAround(MobHeadTextureUtil.resolveVecForEntity((Entity) entry.getKey(), render3DEvent.getTickDelta()), 0.2), color3, color3, 0.0, false, false, 56, null);
        }
        if (predictedAimPoint != null) {
            Vec3 vec = predictedAimPoint;
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, WorldUtils.cubeAround(vec, 0.1), ColorUtil.withAlpha(Color.WHITE, 120), Color.WHITE, 0.0, false, false, 56, null);
        }
    }

    private ArmorStand findHookedFishStand(FishingHook fishingHook) {
        Entity hookedIn = fishingHook.getHookedIn();
        ArmorStand armorStand2 = hookedIn instanceof ArmorStand ? (ArmorStand) hookedIn : null;
        if (armorStand2 != null) {
            return armorStand2;
        } else {
            AABB bounds = fishingHook.getBoundingBox().inflate(0.5, 2.5, 0.5);
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, CatchAFishGame.HookedStandFilter.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> CatchAFishGame.hasReelBarName((ArmorStand) armorStand)));
            Iterator it = sequence2.iterator();
            Object obj;
            if (!it.hasNext()) {
                obj = null;
            } else {
                Object item = it.next();
                if (!it.hasNext()) {
                    obj = item;
                } else {
                    ArmorStand armorStand3 = (ArmorStand) item;
                    double horizDist = WorldUtils.horizontalDistance(armorStand3.position(), fishingHook.position());
                    do {
                        Object item2 = it.next();
                        ArmorStand armorStand4 = (ArmorStand) item2;
                        double horizDist2 = WorldUtils.horizontalDistance(armorStand4.position(), fishingHook.position());
                        if (Double.compare(horizDist, horizDist2) > 0) {
                            item = item2;
                            horizDist = horizDist2;
                        }
                    } while (it.hasNext());
                    obj = item;
                }
            }
            return (ArmorStand) obj;
        }
    }

    private CatchAFishGame.FishAimSolution evaluateFishTarget(ArmorStand armorStand, CatchAFishGame.FishTier fishTier) {
        CatchAFishGame.FishMotionTracker fishMotionTracker = (CatchAFishGame.FishMotionTracker) motionTrackers.get(armorStand.getId());
        if (fishMotionTracker != null) {
            CatchAFishGame.FishMotionTracker fishMotionTracker2 = fishMotionTracker;
            fishMotionTracker = fishMotionTracker2.hasEnoughSamples() ? fishMotionTracker2 : null;
            if (fishMotionTracker != null) {
                CatchAFishGame.FishMotionTracker fishMotionTracker3 = fishMotionTracker;
                Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
                double value = ((double) KotlinStdlib.durationInWholeMillis(KotlinStdlib.valueTimeMarkElapsedNow(fishMotionTracker3.getLastSampleMark())) + ServerPingTracker.INSTANCE.getDistancePrimary()) / 50.0;
                Object obj = null;
                obj = fishMotionTracker3.predictPosition(value).add(0.0, 1.5, 0.0);
                CatchAFishGame.CastTrajectory castTrajectory = this.solveCastTrajectory(eyePosition, (Vec3) obj);
                if (castTrajectory == null) {
                    return null;
                }
                CatchAFishGame.CastTrajectory castTrajectory2 = castTrajectory;
                byte sizeDp = 3;
                for (int i = 0; i < sizeDp; i++) {
                    obj = fishMotionTracker3.predictPosition(value + castTrajectory2.getFlightTicks()).add(0.0, 1.5, 0.0);
                    CatchAFishGame.CastTrajectory castTrajectory3 = INSTANCE.solveCastTrajectory(eyePosition, (Vec3) obj);
                    if (castTrajectory3 == null) {
                        return null;
                    }
                    castTrajectory2 = castTrajectory3;
                }
                if (MinecraftAccessor.getLevel().getFluidState(BlockPos.containing(((Vec3) obj).x, armorStand.getY(), ((Vec3) obj).z)).isEmpty()) {
                    return null;
                }
                if (!this.hasClearArcPath(castTrajectory2, (Vec3) obj)) {
                    return null;
                }
                double value2 = value + castTrajectory2.getFlightTicks();
                double value3 = RangesKt.coerceIn(1.08 - 0.02 * value2, 0.2, 0.97);
                double value4 = (value2 * (double) 50 + (double) fishTier.getReelDurationMs()) / 1000.0;
                return new CatchAFishGame.FishAimSolution(armorStand, castTrajectory2.getAimRotation(), castTrajectory2.getFlightTicks(), (Vec3) obj, castTrajectory2.getHorizontalDistance(), (double) fishTier.getPoints() * value3 / value4);
            }
        }
        return null;
    }


    

    public static enum FishTier {

        Red("ewogICJ0aW1lc3RhbXAiIDogMTcyMDA1MjU3MzY4NywKICAicHJvZmlsZUlkIiA6ICI5NTQ1NGYzOTkwNGE0MDg0OTcxMTQ0Y2Q5MmRhY2MyYSIsCiAgInByb2ZpbGVOYW1lIiA6ICJHcDA4MTAiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTJkNTk4MTdjOTI2NDE4NWU3NDM4NzQ2M2YyMjZiZWJmYmIxNTg0M2FhOTc2YWIxZmM5ODIxMTM2ZWVhMzliZiIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9", 50, 1000), Blue("ewogICJ0aW1lc3RhbXAiIDogMTcyMDA1MjU3ODI5OSwKICAicHJvZmlsZUlkIiA6ICI3MmY5MTdjNWQyNDU0OTk0YjlmYzQ1YjVhM2YyMjIzMCIsCiAgInByb2ZpbGVOYW1lIiA6ICJUaGF0X0d1eV9Jc19NZSIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9hNjJlY2IxYzNmYWZiNzY2YjIzNDU5MWFkNTk1YmExOTZhNTc4Nzg3ODQ0ZDI3YWU2YTRjMTJiYzE5MDczMjk3IiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=", 100, 1300), Yellow("ewogICJ0aW1lc3RhbXAiIDogMTcyMDA1MjU4MjAwMSwKICAicHJvZmlsZUlkIiA6ICIzM2Y4ZGExMTU1MzQ0YWQ5OWQ0Y2Q2ZjNhYjFjMjNhYSIsCiAgInByb2ZpbGVOYW1lIiA6ICJCXzFfUl9CIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzM2MGY0Zjk5Yzc4YWRkZGVhYjI3NmViZGY2YWI5YTBmY2ZmYWJkNDlmMGI1NDNlMTk4MWFjN2JkM2Q1NWIxOGEiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==", 200, 1600);

        public final String texturePrefix;

        public final int points;

        public final int reelDurationMs;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        private FishTier(String texturePrefix2, int points2, int reelDurationMs2) {
            this.texturePrefix = texturePrefix2;
            this.points = points2;
            this.reelDurationMs = reelDurationMs2;
        }

        public final String getTexturePrefix() {
            return this.texturePrefix;
        }

        public final int getPoints() {
            return this.points;
        }

        public final int getReelDurationMs() {
            return this.reelDurationMs;
        }

        public static EnumEntries getEntries() {
            return ENTRIES;
        }

    }

    public static final class WithinRadiusPredicate implements Function1 {

        public final Vec3 center;

        public final double maxDistance;

        public WithinRadiusPredicate(Vec3 center2, double maxDistance2) {
            this.center = center2;
            this.maxDistance = maxDistance2;
        }

        public final Boolean testEntity(Entity entity) {
            return entity.position().distanceTo(this.center) < this.maxDistance;
        }

        @Override
        public Object invoke(Object obj) {
            return this.testEntity((Entity) obj);
        }
    }

    public static final class ArcImpact {

        public final double endHeight;

        public final double flightTicks;

        public ArcImpact(double endHeight2, double flightTicks2) {
            this.endHeight = endHeight2;
            this.flightTicks = flightTicks2;
        }

        public final double getEndHeight() {
            return this.endHeight;
        }

        public final double getFlightTicks() {
            return this.flightTicks;
        }
    }

    public static final class ArmorStandFilter implements Function1 {

        public static final CatchAFishGame.ArmorStandFilter INSTANCE = new CatchAFishGame.ArmorStandFilter();

        public final Boolean isArmorStand(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isArmorStand(obj);
        }
    }

    public static final class NearbyWaterBlockSequence extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {

        public int offsetX;

        public int offsetZ;

        public int label;

        public Object receiver;

        public final ArmorStand armorStand;

        public NearbyWaterBlockSequence(ArmorStand armorStand2, Continuation continuation) {
            super(2, continuation);
            this.armorStand = armorStand2;
        }

        // $VF: Irreducible bytecode was duplicated to produce valid code
        @Override
        public final Object invokeSuspend(Object obj) {
            SequenceScope receiver2 = (SequenceScope) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int idx;
            int index;
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    idx = -2;
                    if (idx >= 3) {
                        return Unit.INSTANCE;
                    }
                    index = -2;
                    break;
                case 1:
                    index = this.offsetZ;
                    idx = this.offsetX;
                    ResultKt.throwOnFailure(obj);
                    index++;
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            while (true) {
                while (index >= 3) {
                    if (++idx >= 3) {
                        return Unit.INSTANCE;
                    }
                    index = -2;
                }
                BlockPos pos = this.armorStand.blockPosition().offset(idx, 0, index);
                Continuation continuation = this;
                this.receiver = receiver2;
                this.offsetX = idx;
                this.offsetZ = index;
                this.label = 1;
                if (receiver2.yield(pos, continuation) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                index++;
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            CatchAFishGame.NearbyWaterBlockSequence nearbyWaterBlockSequence = new CatchAFishGame.NearbyWaterBlockSequence(this.armorStand, continuation);
            nearbyWaterBlockSequence.receiver = obj;
            return nearbyWaterBlockSequence;
        }

        public final Object invokeSequence(SequenceScope sequenceScope, Continuation continuation) {
            return ((CatchAFishGame.NearbyWaterBlockSequence) this.create(sequenceScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSequence((SequenceScope) obj, (Continuation) obj2);
        }
    }

    public static final class FishAimSolution {

        public final ArmorStand armorStand;

        public final Rotation aimRotation;

        public final double flightTicks;

        public final Vec3 interceptPos;

        public final double horizontalDistance;

        public final double score;

        public FishAimSolution(ArmorStand armorStand2, Rotation aimRotation2, double flightTicks2, Vec3 interceptPos2, double horizontalDistance2, double score2) {
            this.armorStand = armorStand2;
            this.aimRotation = aimRotation2;
            this.flightTicks = flightTicks2;
            this.interceptPos = interceptPos2;
            this.horizontalDistance = horizontalDistance2;
            this.score = score2;
        }

        public final ArmorStand getArmorStand() {
            return this.armorStand;
        }

        public final Rotation getAimRotation() {
            return this.aimRotation;
        }

        public final double getFlightTicks() {
            return this.flightTicks;
        }

        public final Vec3 getInterceptPos() {
            return this.interceptPos;
        }

        public final double getHorizontalDistance() {
            return this.horizontalDistance;
        }

        public final double getScore() {
            return this.score;
        }
    }

    public static final class CastTrajectory {

        public final Rotation aimRotation;

        public final double flightTicks;

        public final Vec3 launchOrigin;

        public final double horizontalDistance;

        public CastTrajectory(Rotation aimRotation2, double flightTicks2, Vec3 launchOrigin2, double horizontalDistance2) {
            this.aimRotation = aimRotation2;
            this.flightTicks = flightTicks2;
            this.launchOrigin = launchOrigin2;
            this.horizontalDistance = horizontalDistance2;
        }

        public final Rotation getAimRotation() {
            return this.aimRotation;
        }

        public final double getFlightTicks() {
            return this.flightTicks;
        }

        public final Vec3 getLaunchOrigin() {
            return this.launchOrigin;
        }

        public final double getHorizontalDistance() {
            return this.horizontalDistance;
        }
    }

    public static final class HookedStandFilter implements Function1 {

        public static final CatchAFishGame.HookedStandFilter INSTANCE = new CatchAFishGame.HookedStandFilter();

        public final Boolean isArmorStand(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isArmorStand(obj);
        }
    }

    public static final class FishMotionTracker {

        public final ArrayDeque samples = new ArrayDeque();

        public long lastSampleMark = KotlinStdlib.monotonicMarkNow();

        public final long getLastSampleMark() {
            return this.lastSampleMark;
        }

        public final boolean hasEnoughSamples() {
            return this.samples.size() >= 2;
        }

        public final void recordSample(Vec3 vec, float floatVal) {
            CatchAFishGame.FishMotionTracker.PositionSample positionSample = (CatchAFishGame.FishMotionTracker.PositionSample) this.samples.lastOrNull();
            if (positionSample == null || positionSample.getX() != vec.x || positionSample.getZ() != vec.z) {
                this.samples.addLast(new CatchAFishGame.FishMotionTracker.PositionSample(vec.x, vec.y, vec.z, floatVal));
                if (this.samples.size() > 10) {
                    this.samples.removeFirst();
                }
                this.lastSampleMark = KotlinStdlib.monotonicMarkNow();
            }
        }

        public final Vec3 predictPosition(double doubleVal) {
            CatchAFishGame.FishMotionTracker.PositionSample positionSample = (CatchAFishGame.FishMotionTracker.PositionSample) this.samples.last();
            CatchAFishGame.FishMotionTracker.PositionSample positionSample2 = (CatchAFishGame.FishMotionTracker.PositionSample) this.samples.get(this.samples.size() - 2);
            double value = Math.hypot(positionSample.getX() - positionSample2.getX(), positionSample.getZ() - positionSample2.getZ());
            Iterable samples2 = this.samples;
            Iterator it = samples2.iterator();
            List list;
            if (!it.hasNext()) {
                list = CollectionsKt.emptyList();
            } else {
                List list2 = new ArrayList();
                Object obj = it.next();
                while (it.hasNext()) {
                    Object item2 = it.next();
                    CatchAFishGame.FishMotionTracker.PositionSample positionSample3 = (CatchAFishGame.FishMotionTracker.PositionSample) item2;
                    CatchAFishGame.FishMotionTracker.PositionSample positionSample4 = (CatchAFishGame.FishMotionTracker.PositionSample) obj;
                    list2.add(Rotation.COMPANION.resolveFactorAlt(positionSample3.getYaw() - positionSample4.getYaw()));
                    obj = item2;
                }
                list = list2;
            }
            samples2 = list;
            Collection list3 = new ArrayList();
            for (Object item : samples2) {
                float amount = ((Number) item).floatValue();
                if (Math.abs(amount) < 20.0F) {
                    list3.add(item);
                }
            }
            float amount2 = CollectionsKt.sumOfFloat((List) list3);
            double value2 = (double) Math.signum(amount2) * 1.25 * 20.0 * value;
            double x = positionSample.getX();
            double z = positionSample.getZ();
            double yaw = (double) positionSample.getYaw();
            for (double value3 = doubleVal; value3 > 0.0; value3--) {
                double value4 = Math.min(value3, 1.0);
                yaw += value2 * value4;
                x -= Math.sin(Math.toRadians(yaw)) * value * value4;
                z += Math.cos(Math.toRadians(yaw)) * value * value4;
            }
            return new Vec3(x, positionSample.getY(), z);
        }

        public static final class PositionSample {

            public final double x;

            public final double y;

            public final double z;

            public final float yaw;

            public PositionSample(double x2, double y2, double z2, float yaw2) {
                this.x = x2;
                this.y = y2;
                this.z = z2;
                this.yaw = yaw2;
            }

            public final double getX() {
                return this.x;
            }

            public final double getY() {
                return this.y;
            }

            public final double getZ() {
                return this.z;
            }

            public final float getYaw() {
                return this.yaw;
            }
        }
    }
}
