package zip.nebula.client.feature.rift.bacte;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Regex;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.feature.rift.BacteMacroFeature;
public final class BacteBlasterTracker {

    public static final BacteBlasterTracker INSTANCE = new BacteBlasterTracker();

    public static final Regex MATCH_REGEX = new Regex("\u00a76\\|");

    public static boolean active;

    public static Integer count;

    public static boolean currentActive;

    public static Slime slime;

    public static RotationHandle rotationHandle;

    public static long lastTimestamp = -100L;

    public static final ArrayDeque queue = new ArrayDeque();

    public static final HashMap cacheMap = new HashMap();

    public final boolean isCurrentActive() {
        return currentActive;
    }

    public final void setEnabled(String str) {
        if (str.contains("BLASTER ENABLED")) {
            active = true;
            currentActive = false;
            count = null;
        }
    }

    public final void setText(String str) {
        if (str.startsWith("\u00a7e[")) {
            count = SequencesKt.count(KotlinReflectBridge.Regex_findAll$default(MATCH_REGEX, str, 0, 2, null));
        }
    }

    public final void setTextNow(String str) {
        if (Objects.equals(str, "BACTE DOWN!")) {
            this.updateBacteBlasterNow();
        } else if (Objects.equals(str, "Your blaster ran out of juice!")) {
            currentActive = true;
            NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), "Blaster out of juice");
        }
    }

    public final boolean canAimSettings(long longVal, AimSettings aimSettings) {
        Slime slime2 = null;
        Vec3 vec = null;
        Vec3 vec2 = null;
        this.handleBacteBlaster(longVal);
        if (active && !currentActive) {
            Object player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return false;
            } else {
                LocalPlayer player2 = ((LocalPlayer) player);
                Vec3 eyePosition = player2.getEyePosition();
                Iterable tentacles = BacteFightTracker.INSTANCE.getTentacles();
                Collection list = new ArrayList();
                for (Object item : tentacles) {
                    BacteFightTracker.Tentacle tentacle = (BacteFightTracker.Tentacle) item;
                    Iterable segments = tentacle.getSegments();
                    CollectionsKt.addAll(list, segments);
                }
                tentacles = (List) list;
                list = new ArrayList();
                for (Object item2 : tentacles) {
                    Slime slime3 = (Slime) item2;
                    if (slime3.isAlive()) {
                        list.add(item2);
                    }
                }
                List list2 = (List) list;
                tentacles = list2;
                for (Object item3 : tentacles) {
                    Slime slime4 = (Slime) item3;
                    INSTANCE.handleSlime(slime4, longVal);
                }
                Slime bossEntity = BacteFightTracker.INSTANCE.getBossEntity();
                Vec3 vec3;
                if (bossEntity != null) {
                    Slime slime5 = bossEntity;
                    vec3 = new Vec3(slime5.getX(), slime5.getBoundingBox().maxY, slime5.getZ());
                } else {
                    vec3 = BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().add(0.0, 6.0, 0.0);
                }
                Vec3 vec4 = vec3;
                Iterable iterable = list2;
                Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item4 : iterable) {
                    Slime slime6 = (Slime) item4;
                    list3.add(TuplesKt.to(slime6, slime6.getBoundingBox().getCenter().distanceTo(vec4)));
                }
                iterable = (List) list3;
                iterable = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Pair cmpPair = (Pair)_cmpA1;
         Comparable cmpSecond = (Double)cmpPair.getSecond();
         cmpPair = (Pair)_cmpB1;
         Comparable cmpComparable = cmpSecond;
         return ComparisonsKt.compareValues(cmpComparable, (Double)cmpPair.getSecond());
      }));
                Iterator it = iterable.iterator();
                player = null;
                while (it.hasNext()) {
                        Object obj = it.next();
                        Pair pair = (Pair) obj;
                        if (!INSTANCE.computePosition(eyePosition, (Slime) pair.getFirst())) {
                            continue;
                        }
                        player = obj;
                        break;
                    }
                Object pair2 = (player);
                Slime slime7;
                if (slime != null) {
                    Slime slime8 = slime;
                    slime7 = list2.contains(slime8) && (slime8 == (pair2 != null ? (Slime) ((Pair) pair2).getFirst() : null) || INSTANCE.computePosition(eyePosition, slime8)) ? slime8 : null;
                } else {
                    slime7 = null;
                }
                Slime slime9 = slime7;
                slime = slime9 == null || pair2 != null && !(slime9.getBoundingBox().getCenter().distanceTo(vec4) < ((Number) ((Pair) pair2).getSecond()).doubleValue() + 2.0) ? (pair2 != null ? (Slime) ((Pair) pair2).getFirst() : null) : slime9;
                if (slime == null) {
                    return false;
                } else {
                    label93: {
                        slime2 = slime;
                        vec = slime2.getBoundingBox().getCenter();
                        double value = vec.distanceTo(eyePosition) / BacteTuningConfig.INSTANCE.getDirectNestedState().getAlternateDistance();
                        BacteBlasterTracker.BlasterShotSample blasterShotSample = (BacteBlasterTracker.BlasterShotSample) cacheMap.get(slime2.getId());
                        if (blasterShotSample != null) {
                            Vec3 activeTargetPosition = blasterShotSample.getActiveTargetPosition();
                            if (activeTargetPosition != null) {
                                vec2 = activeTargetPosition.scale(value);
                                if (vec2 != null) {
                                    break label93;
                                }
                            }
                        }
                        vec2 = Vec3.ZERO;
                    }
                    Vec3 vec5 = vec2;
                    rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new PositionAim(vec.add(vec5), (double) slime2.getBbWidth() * 0.3), aimSettings, false, 4, null);
                    return true;
                }
            }
        } else {
            return false;
        }
    }

    public final void setBacteBlaster(long longVal) {
        if (active && !currentActive && slime != null && ((rotationHandle != null) && (rotationHandle.isStatePrimary()))) {
            if ((count != null ? count : 1) > 0 && longVal - lastTimestamp >= 4L) {
                lastTimestamp = longVal;
                queue.addLast(new BacteBlasterTracker.TrackedGlobowlTarget(longVal, MinecraftAccessor.getPlayer().getEyePosition()));
                InputController.INSTANCE.leftClick();
            }
        }
    }

    public final void updateBacteBlaster() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
        slime = null;
        queue.clear();
        cacheMap.clear();
    }

    public final void updateBacteBlasterNow() {
        this.updateBacteBlaster();
        active = false;
        count = null;
        currentActive = false;
    }

    private boolean computePosition(Vec3 vec, Slime slime2) {
        Vec3 center = slime2.getBoundingBox().getCenter();
        return center.distanceTo(vec) <= 40.0 && RaycastUtil.INSTANCE.isMiss(RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, vec, center, false, false, false, false, null, 124, null));
    }

    private void handleSlime(Slime slime2, long longVal) {
        Vec3 vec = BacteEntityPositionUtil.resolvePosition(slime2);
        BacteBlasterTracker.BlasterShotSample blasterShotSample = (BacteBlasterTracker.BlasterShotSample) cacheMap.get(slime2.getId());
        if (blasterShotSample == null || !Objects.equals(blasterShotSample.getTargetPosition(), vec)) {
            Vec3 vec2 = blasterShotSample == null ? Vec3.ZERO : vec.subtract(blasterShotSample.getTargetPosition()).scale(1.0 / (double) RangesKt.coerceAtLeast(longVal - blasterShotSample.getLastTimestamp(), 1L));
            cacheMap.put(slime2.getId(), new BacteBlasterTracker.BlasterShotSample(vec, longVal, vec2));
        }
    }

    private void handleBacteBlaster(long longVal) {
        Iterator it = queue.iterator();
        while (it.hasNext()) {
            BacteBlasterTracker.TrackedGlobowlTarget trackedGlobowlTarget = (BacteBlasterTracker.TrackedGlobowlTarget) it.next();
            ArmorStand armorStand2 = trackedGlobowlTarget.getArmorStand();
            if (armorStand2 == null) {
                if (longVal - trackedGlobowlTarget.getLastTimestamp() > 3L) {
                    it.remove();
                } else {
                    AABB bounds = AABB.ofSize(trackedGlobowlTarget.getTargetPosition(), 6.0, 6.0, 6.0);
                    Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                    Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, BacteBlasterTracker.ArmorStandFilter.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> BacteBlasterTracker.canArmorStand((ArmorStand) armorStand)));
                    Iterator it2 = sequence2.iterator();
                    Object obj;
                    if (!it2.hasNext()) {
                        obj = null;
                    } else {
                        Object item = it2.next();
                        if (!it2.hasNext()) {
                            obj = item;
                        } else {
                            ArmorStand armorStand3 = (ArmorStand) item;
                            double distance = armorStand3.position().distanceTo(trackedGlobowlTarget.getTargetPosition());
                            do {
                                Object item2 = it2.next();
                                ArmorStand armorStand4 = (ArmorStand) item2;
                                double distance2 = armorStand4.position().distanceTo(trackedGlobowlTarget.getTargetPosition());
                                if (Double.compare(distance, distance2) > 0) {
                                    item = item2;
                                    distance = distance2;
                                }
                            } while (it2.hasNext());
                            obj = item;
                        }
                    }
                    trackedGlobowlTarget.setArmorStand((ArmorStand) obj);
                    ArmorStand armorStand5 = trackedGlobowlTarget.getArmorStand();
                    trackedGlobowlTarget.setActiveTargetPosition(armorStand5 != null ? armorStand5.position() : null);
                }
            } else if (MobHeadTextureUtil.matchesEntityAlt(armorStand2) && trackedGlobowlTarget.getCounter() <= 60) {
                Vec3 vec = BacteEntityPositionUtil.resolvePosition(armorStand2);
                Vec3 activeTargetPosition = trackedGlobowlTarget.getActiveTargetPosition();
                if (activeTargetPosition != null) {
                    Vec3 vec2 = activeTargetPosition;
                    trackedGlobowlTarget.setThreshold(trackedGlobowlTarget.getThreshold() + vec2.distanceTo(vec));
                }
                trackedGlobowlTarget.setActiveTargetPosition(vec);
                int counter = trackedGlobowlTarget.getCounter();
                trackedGlobowlTarget.setCounter(counter + 1);
            } else {
                it.remove();
                double value = trackedGlobowlTarget.getThreshold() / (double) RangesKt.coerceAtLeast(trackedGlobowlTarget.getCounter(), 1);
                if (trackedGlobowlTarget.getCounter() >= 4 && value >= 0.5) {
                    BacteTuningConfig.INSTANCE.applyBlasterShot(value);
                }
            }
        }
    }

    public static final boolean canArmorStand(ArmorStand armorStand) {
        if (armorStand.tickCount <= 4) {
            Iterable iterable = queue;
            boolean flag;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                flag = true;
            } else {
                label45: {
                    for (Object item : iterable) {
                        BacteBlasterTracker.TrackedGlobowlTarget trackedGlobowlTarget = (BacteBlasterTracker.TrackedGlobowlTarget) item;
                        if (trackedGlobowlTarget.getArmorStand() == armorStand) {
                            flag = false;
                            break label45;
                        }
                    }
                    flag = true;
                }
            }
            if (flag) {
                return true;
            }
        }
        return false;
    }

    public static final class ArmorStandFilter implements Function1 {

        public static final BacteBlasterTracker.ArmorStandFilter INSTANCE = new BacteBlasterTracker.ArmorStandFilter();

        public final Boolean canStandFilter(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canStandFilter(obj);
        }
    }

    public static final class BlasterShotSample {

        public final Vec3 targetPosition;

        public final long lastTimestamp;

        public final Vec3 activeTargetPosition;

        public BlasterShotSample(Vec3 targetPosition2, long lastTimestamp2, Vec3 activeTargetPosition2) {
            this.targetPosition = targetPosition2;
            this.lastTimestamp = lastTimestamp2;
            this.activeTargetPosition = activeTargetPosition2;
        }

        public final Vec3 getTargetPosition() {
            return this.targetPosition;
        }

        public final long getLastTimestamp() {
            return this.lastTimestamp;
        }

        public final Vec3 getActiveTargetPosition() {
            return this.activeTargetPosition;
        }
    }

    public static final class TrackedGlobowlTarget {

        public final long lastTimestamp;

        public final Vec3 targetPosition;

        public ArmorStand armorStand;

        public Vec3 activeTargetPosition;

        public double threshold;

        public int counter;

        public TrackedGlobowlTarget(long lastTimestamp2, Vec3 targetPosition2) {
            this.lastTimestamp = lastTimestamp2;
            this.targetPosition = targetPosition2;
        }

        public final long getLastTimestamp() {
            return this.lastTimestamp;
        }

        public final Vec3 getTargetPosition() {
            return this.targetPosition;
        }

        public final ArmorStand getArmorStand() {
            return this.armorStand;
        }

        public final void setArmorStand(ArmorStand armorStand2) {
            this.armorStand = armorStand2;
        }

        public final Vec3 getActiveTargetPosition() {
            return this.activeTargetPosition;
        }

        public final void setActiveTargetPosition(Vec3 activeTargetPosition2) {
            this.activeTargetPosition = activeTargetPosition2;
        }

        public final double getThreshold() {
            return this.threshold;
        }

        public final void setThreshold(double threshold2) {
            this.threshold = threshold2;
        }

        public final int getCounter() {
            return this.counter;
        }

        public final void setCounter(int counter2) {
            this.counter = counter2;
        }
    }

}
