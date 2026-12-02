package zip.nebula.client.feature.rift.bacte;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.collections.GroupingKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.ServerPositionTracker;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.rift.BacteMacroFeature;
public final class BacteGlobowlStriker {

    public static final BacteGlobowlStriker INSTANCE = new BacteGlobowlStriker();

    public static final Color CYAN_COLOR = ColorUtil.withAlpha(Color.CYAN, 220);

    public static final Color YELLOW_COLOR = ColorUtil.withAlpha(Color.YELLOW, 220);

    public static final List ITEMS;

    public static BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment;

    public static RotationHandle rotationHandle;

    public static BacteGlobowlStriker.GlobowlStrikeRecord globowlStrikeRecord;

    public static long lastTimestamp = -100L;

    public static int selectedIndex = -1;

    public static String label;

    public static long activeLastTimestamp = -100L;

    public static Double factor;

    public static long currentLastTimestamp;

    public static long primaryLastTimestamp;

    public static Long timestamp;

    public static long secondaryLastTimestamp;

    public static final HashMap cacheMap = new HashMap();

    public static Vec3 targetPosition;

    public static final Function1 handlerCallback = entity -> BacteGlobowlStriker.canEntityNow((Entity) entity);

    public static Integer count;

    public final boolean hasGlobowlStriker() {
        return activeStrikeAssignment != null;
    }

    public final Slime getSlime() {
        return activeStrikeAssignment != null ? activeStrikeAssignment.getSlime() : null;
    }

    public final String getText() {
        if (activeStrikeAssignment != null) {
            BacteGlobowlStriker.TentacleTarget tentacleTarget = activeStrikeAssignment.getTentacleTarget();
            if (tentacleTarget != null) {
                return tentacleTarget.getLabel();
            }
        }
        return null;
    }

    public final Vec3 getPosition() {
        if (activeStrikeAssignment != null) {
            BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment2 = activeStrikeAssignment;
            BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment3 = INSTANCE.canActiveStrikeAssignment(activeStrikeAssignment2) ? activeStrikeAssignment2 : null;
            if (activeStrikeAssignment3 != null) {
                BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment4 = activeStrikeAssignment3;
                return INSTANCE.resolvePositionExtra(activeStrikeAssignment4.getSlime(), activeStrikeAssignment4.getTentacleTarget());
            }
        }
        return null;
    }

    public final Vec3 resolvePosition(List list, long longVal2) {
        boolean flag = false;
        Object obj = null;
        Object item2 = null;
        Object item3 = null;
        this.handleGlobowlStriker(longVal2);
        long val = longVal2 - secondaryLastTimestamp - 1L;
        secondaryLastTimestamp = longVal2;
        if (val > 0L) {
            primaryLastTimestamp += val;
            timestamp = null;
        }
        BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment2 = activeStrikeAssignment;
        BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment3;
        if (activeStrikeAssignment2 != null) {
            label229: {
                BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment4 = activeStrikeAssignment2;
                if (INSTANCE.canActiveStrikeAssignment(activeStrikeAssignment2)) {
                    Iterable iterable = list;
                    boolean matched;
                    if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                        matched = false;
                    } else {
                        label245: {
                            for (Object item : iterable) {
                                BacteGlobowlStriker.TentacleTarget tentacleTarget = (BacteGlobowlStriker.TentacleTarget) item;
                                if (tentacleTarget.getEntity() == activeStrikeAssignment4.getTentacleTarget().getEntity()) {
                                    matched = true;
                                    break label245;
                                }
                            }
                            matched = false;
                        }
                    }
                    if (matched) {
                        flag = true;
                        break label229;
                    }
                }
                flag = false;
            }
            activeStrikeAssignment3 = flag ? activeStrikeAssignment2 : null;
        } else {
            activeStrikeAssignment3 = null;
        }
        BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment5 = activeStrikeAssignment3;
        Double value;
        if (activeStrikeAssignment5 != null) {
            value = INSTANCE.resolveSlime(activeStrikeAssignment5.getSlime(), activeStrikeAssignment5.getTentacleTarget());
        } else {
            value = null;
        }
        Double value2 = value;
        if (value2 != null) {
            currentLastTimestamp = longVal2;
        }
        label210: {
            if (activeStrikeAssignment5 != null) {
                BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment6 = value2 != null ? new BacteGlobowlStriker.ActiveStrikeAssignment(activeStrikeAssignment5.getSlime(), activeStrikeAssignment5.getTentacleTarget(), value2 < activeStrikeAssignment5.getThreshold() ? value2 : activeStrikeAssignment5.getThreshold() + (value2 - activeStrikeAssignment5.getThreshold()) * 0.1, activeStrikeAssignment5.getLastTimestamp()) : (longVal2 - currentLastTimestamp <= 20L ? activeStrikeAssignment5 : null);
                if (activeStrikeAssignment6 != null) {
                    activeStrikeAssignment3 = !INSTANCE.isActiveStrikeAssignment(activeStrikeAssignment6, longVal2) ? activeStrikeAssignment6 : null;
                    break label210;
                }
            }
            activeStrikeAssignment3 = null;
        }
        BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment7 = activeStrikeAssignment3;
        CollectionsKt.removeAll(cacheMap.values(), ((kotlin.jvm.functions.Function1) longVal -> BacteGlobowlStriker.canTimestamp(longVal2, (java.lang.Long) longVal)));
        Sequence sequence = SequencesKt.flatMap(SequencesKt.filter(CollectionsKt.asSequence(BacteFightTracker.INSTANCE.getMinionSlimes()), ((kotlin.jvm.functions.Function1) minionSlime -> BacteGlobowlStriker.canBacteFightState((BacteFightTracker.MinionSlime) minionSlime))), ((kotlin.jvm.functions.Function1) minionSlime -> BacteGlobowlStriker.collectSequence(list, longVal2, (BacteFightTracker.MinionSlime) minionSlime)));
        Iterator it = sequence.iterator();
        if (!it.hasNext()) {
            activeStrikeAssignment3 = null;
        } else {
            Object item4 = it.next();
            if (!it.hasNext()) {
                activeStrikeAssignment3 = (BacteGlobowlStriker.ActiveStrikeAssignment) item4;
            } else {
                BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment8 = (BacteGlobowlStriker.ActiveStrikeAssignment) item4;
                double threshold = activeStrikeAssignment8.getThreshold();
                do {
                    Object item5 = it.next();
                    BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment9 = (BacteGlobowlStriker.ActiveStrikeAssignment) item5;
                    double threshold2 = activeStrikeAssignment9.getThreshold();
                    if (Double.compare(threshold, threshold2) > 0) {
                        item4 = item5;
                        threshold = threshold2;
                    }
                } while (it.hasNext());
                activeStrikeAssignment3 = (BacteGlobowlStriker.ActiveStrikeAssignment) item4;
            }
        }
        label175: {
            BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment10 = activeStrikeAssignment3;
            boolean matched2 = activeStrikeAssignment7 != null && (longVal2 - activeStrikeAssignment7.getLastTimestamp() < 20L || this.canSlime(activeStrikeAssignment7.getSlime()));
            obj = activeStrikeAssignment7 == null || !matched2 && activeStrikeAssignment10 != null && !(activeStrikeAssignment10.getThreshold() > activeStrikeAssignment7.getThreshold() * 0.5) ? activeStrikeAssignment10 : activeStrikeAssignment7;
            if (obj != null) {
                Slime slime = ((BacteGlobowlStriker.ActiveStrikeAssignment)(obj)).getSlime();
                if (slime != null) {
                    item2 = slime.getId();
                    break label175;
                }
            }
            item2 = null;
        }
        Integer intVal;
        label170: {
            if (activeStrikeAssignment != null) {
                Slime slime2 = activeStrikeAssignment.getSlime();
                if (slime2 != null) {
                    intVal = slime2.getId();
                    break label170;
                }
            }
            intVal = null;
        }
        label239: {
            if (Objects.equals(item2, intVal)) {
                label162: {
                    if (obj != null) {
                        BacteGlobowlStriker.TentacleTarget tentacleTarget2 = ((BacteGlobowlStriker.ActiveStrikeAssignment)(obj)).getTentacleTarget();
                        if (tentacleTarget2 != null) {
                            Entity entity = tentacleTarget2.getEntity();
                            if (entity != null) {
                                item3 = entity.getId();
                                break label162;
                            }
                        }
                    }
                    item3 = null;
                }
                label156: {
                    if (activeStrikeAssignment != null) {
                        BacteGlobowlStriker.TentacleTarget tentacleTarget3 = activeStrikeAssignment.getTentacleTarget();
                        if (tentacleTarget3 != null) {
                            Entity entity2 = tentacleTarget3.getEntity();
                            if (entity2 != null) {
                                intVal = entity2.getId();
                                break label156;
                            }
                        }
                    }
                    intVal = null;
                }
                if (Objects.equals(item3, intVal)) {
                    break label239;
                }
            }
            targetPosition = null;
            factor = null;
            currentLastTimestamp = longVal2;
            primaryLastTimestamp = longVal2;
            timestamp = null;
            if (activeStrikeAssignment2 != null) {
                NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), "Dropped Globowl #" + activeStrikeAssignment2.getSlime().getId() + ": " + this.formatText(activeStrikeAssignment2, activeStrikeAssignment5, value2, activeStrikeAssignment7, ((BacteGlobowlStriker.ActiveStrikeAssignment)(obj))));
            }
            if (obj != null) {
                String macroName = BacteMacroFeature.INSTANCE.getMacroName();
                int id = ((BacteGlobowlStriker.ActiveStrikeAssignment)(obj)).getSlime().getId();
                String label2 = ((BacteGlobowlStriker.ActiveStrikeAssignment)(obj)).getTentacleTarget().getLabel();
                double value3 = NebulaRuntime.computeDistance(((BacteGlobowlStriker.ActiveStrikeAssignment)(obj)).getThreshold(), 1);
                String str = label2;
                int idx = id;
                NebulaChatLogger.logText(macroName, "Striking Globowl #" + idx + " into " + str + " (cost " + value3 + ")");
            }
        }
        if (obj == null) {
            this.handleItems(list, longVal2);
        }
        activeStrikeAssignment = ((BacteGlobowlStriker.ActiveStrikeAssignment)(obj));
        Vec3 vec;
        if (obj != null) {
            vec = INSTANCE.resolvePositionExtra(((BacteGlobowlStriker.ActiveStrikeAssignment)(obj)).getSlime(), ((BacteGlobowlStriker.ActiveStrikeAssignment)(obj)).getTentacleTarget());
        } else {
            vec = null;
        }
        return vec;
    }

    public final Vec3 resolvePositionAlt(Vec3 vec, Vec3 vec2) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        } else {
            LocalPlayer player2 = player;
            if (activeStrikeAssignment != null) {
                Slime slime = activeStrikeAssignment.getSlime();
                if (slime != null) {
                    Slime slime2 = slime;
                    double value = Math.hypot(vec.x - player2.getX(), vec.z - player2.getZ());
                    double value2 = vec2.x - player2.getX();
                    double value3 = vec2.z - player2.getZ();
                    double value4 = Math.hypot(value2, value3);
                    if (!(value <= (targetPosition != null ? 3.0 : 4.0)) && !(value4 < 0.001)) {
                        double value5 = Math.max(value4, 4.0) / value4;
                        Vec3 vec3 = new Vec3(player2.getX() + value2 * value5, player2.getEyeY(), player2.getZ() + value3 * value5);
                        targetPosition = vec3;
                        return vec3;
                    }
                    targetPosition = null;
                    return slime2.getBoundingBox().getCenter();
                }
            }
            return null;
        }
    }

    public final boolean isGlobowlStriker(long longVal) {
        if (activeStrikeAssignment == null) {
            return false;
        } else {
            BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment2 = activeStrikeAssignment;
            Object player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return false;
            } else {
                LocalPlayer player2 = ((LocalPlayer) player);
                Slime slime = activeStrikeAssignment2.getSlime();
                Iterable minionSlimes = BacteFightTracker.INSTANCE.getMinionSlimes();
                Iterator it = minionSlimes.iterator();
                player = null;
                while (it.hasNext()) {
                        Object obj = it.next();
                        BacteFightTracker.MinionSlime minionSlime = (BacteFightTracker.MinionSlime) obj;
                        if (minionSlime.getEntity() != slime) {
                            continue;
                        }
                        player = obj;
                        break;
                    }
                Object minionSlime2 = (player);
                if ((BacteFightTracker.MinionSlime)(player) == null) {
                    return false;
                } else {
                    BacteFightTracker.MinionSlime minionSlime3 = ((BacteFightTracker.MinionSlime) minionSlime2);
                    if (!minionSlime3.isLaunched() && this.hasGlobowlStriker(minionSlime3.getHealth()) && longVal - lastTimestamp >= 9L) {
                        Vec3 eyePosition = player2.getEyePosition();
                        Vec3 center = slime.getBoundingBox().getCenter();
                        Vec3 vec = this.resolvePositionNow(slime, activeStrikeAssignment2.getTentacleTarget());
                        if (vec == null) {
                            return false;
                        } else {
                            Vec3 vec2 = vec;
                            float yaw = Rotation.COMPANION.resolveRotationSecondary(center.add(vec2), center).getYaw();
                            float pitch = Rotation.COMPANION.resolveRotationSecondary(center, eyePosition).getPitch();
                            Float amount = this.resolvePosition(eyePosition, yaw, pitch, this.resolveSlimeNow(slime, activeStrikeAssignment2.getTentacleTarget()), slime.getBoundingBox(), this.resolveGlobowlStriker(), slime);
                            if (amount != null) {
                                float amount2 = amount;
                                return Math.abs(Rotation.COMPANION.resolveFactorAlt(player2.getYRot() - amount2)) <= 15.0F;
                            } else {
                                return false;
                            }
                        }
                    } else {
                        return false;
                    }
                }
            }
        }
    }

    public final void handleAimSettings(long longVal, AimSettings aimSettings) {
        if (activeStrikeAssignment != null) {
            BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment2 = activeStrikeAssignment;
            Object player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = ((LocalPlayer) player);
                Slime slime = activeStrikeAssignment2.getSlime();
                Iterable minionSlimes = BacteFightTracker.INSTANCE.getMinionSlimes();
                Iterator it = minionSlimes.iterator();
                player = null;
                while (it.hasNext()) {
                        Object obj = it.next();
                        BacteFightTracker.MinionSlime minionSlime = (BacteFightTracker.MinionSlime) obj;
                        if (minionSlime.getEntity() != slime) {
                            continue;
                        }
                        player = obj;
                        break;
                    }
                Object minionSlime2 = (player);
                if ((BacteFightTracker.MinionSlime)(player) != null) {
                    BacteFightTracker.MinionSlime minionSlime3 = ((BacteFightTracker.MinionSlime) minionSlime2);
                    if (!minionSlime3.isLaunched()) {
                        Vec3 eyePosition = player2.getEyePosition();
                        Vec3 center = slime.getBoundingBox().getCenter();
                        Vec3 vec = this.resolvePositionNow(slime, activeStrikeAssignment2.getTentacleTarget());
                        if (vec != null) {
                            Vec3 vec2 = vec;
                            float yaw = Rotation.COMPANION.resolveRotationSecondary(center.add(vec2), center).getYaw();
                            float pitch = Rotation.COMPANION.resolveRotationSecondary(center, eyePosition).getPitch();
                            double value = this.resolveGlobowlStriker();
                            AABB boundingBox = slime.getBoundingBox();
                            float amount = this.resolveSlimeNow(slime, activeStrikeAssignment2.getTentacleTarget());
                            boolean flag = this.hasGlobowlStriker(minionSlime3.getHealth()) || this.canEntity(player2);
                            Float amount2 = flag ? this.resolvePosition(eyePosition, yaw, pitch, amount, boundingBox, value, slime) : null;
                            boolean matched = !flag && boundingBox.distanceToSqr(eyePosition) <= value * value && Math.abs(Rotation.COMPANION.resolveFactorAlt(Rotation.COMPANION.resolveRotationSecondary(center, eyePosition).getYaw() - yaw)) <= 35.0F;
                            Vec3 vec3 = targetPosition;
                            rotationHandle = amount2 != null ? RotationController.invokeWithDefaults(RotationController.INSTANCE, new ViewAim(new Rotation(amount2, pitch), Math.min(amount, 1.0F), 3.0F), aimSettings, false, 4, null) : (matched ? RotationController.invokeWithDefaults(RotationController.INSTANCE, new EntityAim(slime, value, handlerCallback), aimSettings, false, 4, null) : (vec3 != null ? RotationController.invokeWithDefaults(RotationController.INSTANCE, new PositionAim(vec3, 0.5), aimSettings, false, 4, null) : RotationController.invokeWithDefaults(RotationController.INSTANCE, new PositionAim(center, 0.3), aimSettings, false, 4, null)));
                            boolean matched2 = amount2 != null ? this.canLocalPlayer(player2, slime, boundingBox, value, ((kotlin.jvm.functions.Function1) number -> BacteGlobowlStriker.canScale(yaw, amount, amount2, KotlinReflectBridge.unboxFloat(number)))) : ((matched) && (this.canLocalPlayer(player2, slime, boundingBox, value, ((kotlin.jvm.functions.Function1) number -> BacteGlobowlStriker.canGlobowlStriker(yaw, KotlinReflectBridge.unboxFloat(number))))));
                            if (matched2) {
                                Long lastHitTick = BacteFightTracker.INSTANCE.getLastHitTick(slime.getId());
                                Long val;
                                if (lastHitTick != null) {
                                    Long val2 = lastHitTick;
                                    long val3 = val2.longValue();
                                    val = slime.getId() != selectedIndex || val3 < lastTimestamp ? val2 : null;
                                } else {
                                    val = null;
                                }
                                Long val4 = val;
                                if (longVal - lastTimestamp >= 11L) {
                                    boolean matched3;
                                    if (val4 != null) {
                                        long val5 = val4.longValue();
                                        matched3 = longVal - val5 < 11L;
                                    } else {
                                        matched3 = false;
                                    }
                                    if (!matched3) {
                                        lastTimestamp = longVal;
                                        selectedIndex = slime.getId();
                                        globowlStrikeRecord = new BacteGlobowlStriker.GlobowlStrikeRecord(slime.getId(), minionSlime3.getHealth(), longVal, flag, activeStrikeAssignment2.getTentacleTarget().getLabel(), BacteEntityPositionUtil.resolvePosition(slime));
                                        InputController.INSTANCE.leftClick();
                                        return;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public final void handleRenderDEvent(Render3DEvent render3DEvent, Vec3 vec, List list) {
        if (activeStrikeAssignment != null) {
            BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment2 = activeStrikeAssignment;
            BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment3 = INSTANCE.canActiveStrikeAssignment(activeStrikeAssignment2) ? activeStrikeAssignment2 : null;
            if (activeStrikeAssignment3 != null) {
                BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment4 = activeStrikeAssignment3;
                if (list.size() >= 2) {
                    Iterable iterable = list;
                    Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                    for (Object item : iterable) {
                        Vec3 vec2 = (Vec3) item;
                        list2.add(vec2.add(0.0, 0.1, 0.0));
                    }
                    List list3 = (List) list2;
                    WorldRender3D.INSTANCE.handleRenderDEventAlt(render3DEvent, list3, CYAN_COLOR, 2.0, false);
                }
                WorldRender3D.INSTANCE.handleRenderDEventAlt(render3DEvent, vec, 0.3, 0.05, CYAN_COLOR, false, 24);
                Vec3 vec3 = activeStrikeAssignment4.getSlime().getPosition(render3DEvent.getTickDelta()).add(0.0, (double) activeStrikeAssignment4.getSlime().getBbHeight() / 2.0, 0.0);
                Vec3 position = activeStrikeAssignment4.getTentacleTarget().getPosition();
                WorldRender3D.INSTANCE.handleRenderDEventExtra(render3DEvent, vec3, new Vec3(position.x, vec3.y, position.z), YELLOW_COLOR, 2.0, false);
                return;
            }
        }
    }

    public final void updateGlobowlStriker() {
        this.updateGlobowlStrikerNow();
        activeStrikeAssignment = null;
        globowlStrikeRecord = null;
        targetPosition = null;
        factor = null;
        timestamp = null;
        cacheMap.clear();
    }

    public final void updateGlobowlStrikerNow() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
    }

    private boolean canLocalPlayer(LocalPlayer player, Slime slime, AABB bounds, double doubleVal, Function1 callback) {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if ((hitResult instanceof EntityHitResult ? (hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null).getEntity() : null) != slime) {
            return false;
        } else {
            Rotation rotation = Rotation.COMPANION.resolveRotation(player);
            return (Boolean) callback.invoke(rotation.getYaw()) && canBacteGlobowlStriker(this, ServerPositionTracker.INSTANCE.getEffectivePosition(player).add(0.0, (double) player.getEyeHeight(), 0.0), rotation, bounds, doubleVal, null, 16, null);
        }
    }

    private boolean canEntity(Entity entity) {
        Iterable minionSlimes = BacteFightTracker.INSTANCE.getMinionSlimes();
        int idx;
        if (minionSlimes instanceof Collection && ((Collection) minionSlimes).isEmpty()) {
            idx = 0;
        } else {
            int index = 0;
            for (Object item : minionSlimes) {
                BacteFightTracker.MinionSlime minionSlime = (BacteFightTracker.MinionSlime) item;
                if (!minionSlime.isLaunched() && (double) minionSlime.getEntity().distanceTo(entity) < 6.0) {
                    if (++index < 0) {
                        CollectionsKt.throwCountOverflow();
                    }
                }
            }
            idx = index;
        }
        return idx <= 2;
    }

    private boolean hasGlobowlStriker(int idx) {
        boolean flag;
        if (count != null) {
            int index = count.intValue();
            flag = idx <= index;
        } else {
            flag = true;
        }
        return flag;
    }

    private boolean canSlime(Slime slime) {
        Iterable minionSlimes = BacteFightTracker.INSTANCE.getMinionSlimes();
        boolean flag;
        if (minionSlimes instanceof Collection && ((Collection) minionSlimes).isEmpty()) {
            flag = false;
        } else {
            Iterator it = minionSlimes.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                BacteFightTracker.MinionSlime minionSlime = (BacteFightTracker.MinionSlime) obj;
                if (minionSlime.getEntity() == slime && minionSlime.isDamaged()) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    private void handleGlobowlStriker(long longVal) {
        boolean flag = false;
        if (globowlStrikeRecord != null) {
            BacteGlobowlStriker.GlobowlStrikeRecord globowlStrikeRecord2 = globowlStrikeRecord;
            Iterable minionSlimes = BacteFightTracker.INSTANCE.getMinionSlimes();
            Iterator it = minionSlimes.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                    Object item = it.next();
                    BacteFightTracker.MinionSlime minionSlime = (BacteFightTracker.MinionSlime) item;
                    if (minionSlime.getEntity().getId() != globowlStrikeRecord2.getCounter()) {
                        continue;
                    }
                    obj = item;
                    break;
                }
            BacteFightTracker.MinionSlime minionSlime2 = (BacteFightTracker.MinionSlime) obj;
            double value;
            if (minionSlime2 != null) {
                value = BacteEntityPositionUtil.resolvePosition(minionSlime2.getEntity()).distanceTo(globowlStrikeRecord2.getTargetPosition());
            } else {
                value = 0.0;
            }
            double value2 = value;
            if (minionSlime2 != null && MobHeadTextureUtil.matchesEntityAlt(minionSlime2.getEntity()) && !minionSlime2.isLaunched() && !(value2 > 4.0)) {
                Long lastHitTick = BacteFightTracker.INSTANCE.getLastHitTick(globowlStrikeRecord2.getCounter());
                if (lastHitTick != null && lastHitTick >= globowlStrikeRecord2.getLastTimestamp() && minionSlime2.getHealth() < globowlStrikeRecord2.getActiveCounter()) {
                    label82: {
                        globowlStrikeRecord = null;
                        BacteTuningConfig.INSTANCE.processGlobowlStrikePrimary();
                        BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment2 = activeStrikeAssignment;
                        if (activeStrikeAssignment2 != null) {
                            Slime slime = activeStrikeAssignment2.getSlime();
                            if (slime != null) {
                                flag = globowlStrikeRecord2.getCounter() == slime.getId();
                                break label82;
                            }
                        }
                        flag = false;
                    }
                    if (flag) {
                        primaryLastTimestamp = longVal;
                        timestamp = null;
                    }
                    int idx = globowlStrikeRecord2.getActiveCounter() - minionSlime2.getHealth();
                    if (count == null || count != idx) {
                        NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), "A hit deals " + idx + " to a Globowl");
                    }
                    count = idx;
                } else if (longVal - globowlStrikeRecord2.getLastTimestamp() >= 12L) {
                    globowlStrikeRecord = null;
                    BacteTuningConfig.INSTANCE.processGlobowlStrike();
                    NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), "Strike on #" + globowlStrikeRecord2.getCounter() + " didn't land");
                }
            } else {
                globowlStrikeRecord = null;
                BacteTuningConfig.INSTANCE.processGlobowlStrikePrimary();
                obj = BacteMacroFeature.INSTANCE.getMacroName();
                int counter = globowlStrikeRecord2.getCounter();
                String str = globowlStrikeRecord2.isActive() ? "" : ", from a hit that wasn't lined up";
                String label2 = globowlStrikeRecord2.getLabel();
                int index = counter;
                NebulaChatLogger.logText((String) obj, "Globowl #" + index + " launched toward " + label2 + str);
            }
        }
    }

    private String formatText(BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment2, BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment3, Double doubleVal, BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment4, BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment5) {
        Iterable minionSlimes = BacteFightTracker.INSTANCE.getMinionSlimes();
        Iterator it = minionSlimes.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                BacteFightTracker.MinionSlime minionSlime = (BacteFightTracker.MinionSlime) item;
                if (minionSlime.getEntity() != activeStrikeAssignment2.getSlime()) {
                    continue;
                }
                obj = (String) item;
                break;
            }
        BacteFightTracker.MinionSlime minionSlime2 = (BacteFightTracker.MinionSlime) obj;
        if (minionSlime2 == null || !activeStrikeAssignment2.getSlime().isAlive()) {
            obj = "gone";
        } else if (minionSlime2.isLaunched()) {
            obj = "flying";
        } else if (cacheMap.containsKey(activeStrikeAssignment2.getSlime().getId())) {
            obj = "given up on";
        } else if (activeStrikeAssignment3 == null) {
            obj = activeStrikeAssignment2.getTentacleTarget().getLabel() + " gone";
        } else if (doubleVal == null) {
            obj = this.formatNoPlayer(activeStrikeAssignment2.getSlime(), activeStrikeAssignment2.getTentacleTarget()) + " for 20 ticks";
        } else if (activeStrikeAssignment5 != null && activeStrikeAssignment4 != null) {
            int id = activeStrikeAssignment5.getSlime().getId();
            double value = NebulaRuntime.computeDistance(activeStrikeAssignment5.getThreshold(), 1);
            double value2 = NebulaRuntime.computeDistance(activeStrikeAssignment4.getThreshold(), 1);
            double value3 = value;
            int idx = id;
            obj = "#" + idx + " costs " + value3 + ", it " + value2;
        } else {
            obj = "no longer worth it";
        }
        return ((java.lang.String)(obj));
    }

    private boolean isActiveStrikeAssignment(BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment2, long longVal) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        } else {
            LocalPlayer player2 = player;
            double value = this.resolveGlobowlStriker() + 1.0;
            boolean flag = activeStrikeAssignment2.getSlime().getBoundingBox().distanceToSqr(player2.getEyePosition()) <= value * value;
            if (!flag) {
                timestamp = null;
            } else if (timestamp == null) {
                timestamp = longVal;
            }
            long val;
            if (timestamp != null) {
                long val2 = timestamp.longValue();
                val = longVal - val2;
            } else {
                val = 0L;
            }
            long val3 = val;
            long val4 = longVal - primaryLastTimestamp;
            if (val3 < 40L && val4 < 160L) {
                return false;
            } else {
                cacheMap.put(activeStrikeAssignment2.getSlime().getId(), longVal + 100L);
                String str = val3 >= 40L ? "no hit landed in " + val3 + "t within reach" : "no hit in " + val4 + "t since it was picked";
                NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), "Giving up on Globowl #" + activeStrikeAssignment2.getSlime().getId() + ": " + str + ", picking another");
                return true;
            }
        }
    }

    private boolean canActiveStrikeAssignment(BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment2) {
        if (activeStrikeAssignment2.getSlime().isAlive() && activeStrikeAssignment2.getTentacleTarget().getEntity().isAlive()) {
            Iterable minionSlimes = BacteFightTracker.INSTANCE.getMinionSlimes();
            boolean flag;
            if (minionSlimes instanceof Collection && ((Collection) minionSlimes).isEmpty()) {
                flag = false;
            } else {
                Iterator it = minionSlimes.iterator();
                flag = false;
                while (it.hasNext()) {
                    Object obj = it.next();
                    BacteFightTracker.MinionSlime minionSlime = (BacteFightTracker.MinionSlime) obj;
                    if (minionSlime.getEntity() == activeStrikeAssignment2.getSlime() && !minionSlime.isLaunched()) {
                        flag = true;
                        break;
                    }
                }
            }
            if (flag) {
                return true;
            }
        }
        return false;
    }

    private Double resolveSlime(Slime slime, BacteGlobowlStriker.TentacleTarget tentacleTarget) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        } else {
            LocalPlayer player2 = player;
            Vec3 vec = BacteEntityPositionUtil.resolvePosition(slime);
            Vec3 position = tentacleTarget.getPosition();
            double value = Math.hypot(position.x - vec.x, position.z - vec.z);
            if (!(value < 1.5) && !(value > 32.0)) {
                Vec3 vec2 = this.resolvePositionExtra(slime, tentacleTarget);
                if (vec2 == null) {
                    return null;
                } else {
                    Vec3 vec3 = vec2;
                    if (!BacteArenaOrbitController.INSTANCE.canPosition(vec3)) {
                        return null;
                    } else {
                        double value2 = Math.hypot(player2.getX() - vec.x, player2.getZ() - vec.z);
                        Iterable nearbyPlayers = BacteFightTracker.INSTANCE.getNearbyPlayers();
                        boolean flag;
                        if (nearbyPlayers instanceof Collection && ((Collection) nearbyPlayers).isEmpty()) {
                            flag = false;
                        } else {
                            label71: {
                                for (Object item : nearbyPlayers) {
                                    RemotePlayer remotePlayer = (RemotePlayer) item;
                                    if (Math.hypot(remotePlayer.getX() - vec.x, remotePlayer.getZ() - vec.z) < value2 - 1.5) {
                                        flag = true;
                                        break label71;
                                    }
                                }
                                flag = false;
                            }
                        }
                        if (flag) {
                            return null;
                        } else {
                            double value3 = BacteSlimeAvoidance.INSTANCE.resolvePositionNow(vec3);
                            double value4 = value3 + 0.3 * value + this.resolveSlimeAlt(slime, vec3);
                            return this.canSlime(slime) ? value4 * 0.6 : value4;
                        }
                    }
                }
            } else {
                return null;
            }
        }
    }

    private double resolveSlimeAlt(Slime slime, Vec3 vec) {
        Iterable minionSlimes = BacteFightTracker.INSTANCE.getMinionSlimes();
        int idx;
        if (minionSlimes instanceof Collection && ((Collection) minionSlimes).isEmpty()) {
            idx = 0;
        } else {
            int index = 0;
            for (Object item : minionSlimes) {
                BacteFightTracker.MinionSlime minionSlime = (BacteFightTracker.MinionSlime) item;
                if (minionSlime.getEntity() != slime && !minionSlime.isLaunched() && Math.hypot(minionSlime.getEntity().getX() - vec.x, minionSlime.getEntity().getZ() - vec.z) < BacteHazardEvaluator.INSTANCE.getMinionAvoidanceRadius(minionSlime.getEntity())) {
                    if (++index < 0) {
                        CollectionsKt.throwCountOverflow();
                    }
                }
            }
            idx = index;
        }
        return (double) idx * 1.0;
    }

    private void handleItems(List list, long longVal) {
        if (longVal - activeLastTimestamp >= 40L) {
            Iterable minionSlimes = BacteFightTracker.INSTANCE.getMinionSlimes();
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(minionSlimes, 10));
            for (Object item : minionSlimes) {
                BacteFightTracker.MinionSlime minionSlime = (BacteFightTracker.MinionSlime) item;
                String str;
                if (minionSlime.isLaunched()) {
                    str = "flying";
                } else if (cacheMap.containsKey(minionSlime.getEntity().getId())) {
                    str = "given up on";
                } else {
                    Iterable iterable = list;
                    Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                    int idx = 0;
                    for (Object item2 : iterable) {
                        BacteGlobowlStriker.TentacleTarget tentacleTarget = (BacteGlobowlStriker.TentacleTarget) item2;
                        list3.add(INSTANCE.formatNoPlayer(minionSlime.getEntity(), tentacleTarget));
                    }
                    iterable = (List) list3;
                    Iterator it = iterable.iterator();
                    if (!it.hasNext()) {
                        throw new NoSuchElementException();
                    }
                    Object obj = it.next();
                    if (!it.hasNext()) {
                        str = (String) obj;
                    } else {
                        String text = (String) obj;
                        idx = text.length();
                        do {
                            Object item3 = it.next();
                            String text2 = (String) item3;
                            int count2 = text2.length();
                            if (idx > count2) {
                                obj = item3;
                                idx = count2;
                            }
                        } while (it.hasNext());
                        str = (String) obj;
                    }
                }
                list2.add(str);
            }
            List list4 = (List) list2;
            String text3;
            if (list4.isEmpty()) {
                text3 = "no Globowls";
            } else {
                Iterable iterable2 = list4;
                text3 = KotlinStringUtils.joinToString(GroupingKt.eachCount(new BacteGlobowlStriker.GlobowlClusterGrouping(iterable2)).entrySet(), ", ", ((kotlin.jvm.functions.Function1) entry -> BacteGlobowlStriker.formatCharSequence((java.util.Map.Entry) entry)));
            }
            String text4 = text3;
            if (!Objects.equals(text4, label)) {
                label = text4;
                activeLastTimestamp = longVal;
                NebulaChatLogger.logText(BacteMacroFeature.INSTANCE.getMacroName(), "No Globowl to strike: " + text4);
            }
        }
    }

    private String formatNoPlayer(Slime slime, BacteGlobowlStriker.TentacleTarget tentacleTarget) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return "no player";
        } else {
            LocalPlayer player2 = player;
            Vec3 vec = BacteEntityPositionUtil.resolvePosition(slime);
            Vec3 position = tentacleTarget.getPosition();
            double value = Math.hypot(position.x - vec.x, position.z - vec.z);
            if (value < 1.5) {
                return "too close to " + tentacleTarget.getLabel();
            } else if (value > 32.0) {
                return "too far from " + tentacleTarget.getLabel();
            } else {
                Vec3 vec2 = this.resolvePositionExtra(slime, tentacleTarget);
                if (vec2 == null) {
                    return "no line";
                } else {
                    Vec3 vec3 = vec2;
                    if (!BacteArenaOrbitController.INSTANCE.canPosition(vec3)) {
                        return "cue not allowed";
                    } else {
                        double value2 = Math.hypot(player2.getX() - vec.x, player2.getZ() - vec.z);
                        Iterable nearbyPlayers = BacteFightTracker.INSTANCE.getNearbyPlayers();
                        boolean flag;
                        if (nearbyPlayers instanceof Collection && ((Collection) nearbyPlayers).isEmpty()) {
                            flag = false;
                        } else {
                            for (Object item : nearbyPlayers) {
                                RemotePlayer remotePlayer = (RemotePlayer) item;
                                if (Math.hypot(remotePlayer.getX() - vec.x, remotePlayer.getZ() - vec.z) < value2 - 1.5) {
                                    return true ? "another player's" : "costs too much";
                                }
                            }
                            flag = false;
                        }
                        return flag ? "another player's" : "costs too much";
                    }
                }
            }
        }
    }

    private Vec3 resolvePositionExtra(Slime slime, BacteGlobowlStriker.TentacleTarget tentacleTarget) {
        Vec3 vec = this.resolvePositionNow(slime, tentacleTarget);
        if (vec == null) {
            return null;
        } else {
            Vec3 vec2 = vec;
            Vec3 vec3 = BacteEntityPositionUtil.resolvePosition(slime);
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return null;
            } else {
                LocalPlayer player2 = player;
                double value = BacteHazardEvaluator.INSTANCE.getMinionAvoidanceRadius(slime) + 0.5;
                double value2 = Math.max(value, Math.min(value + 0.6, (double) slime.getBbWidth() / 2.0 + this.resolveGlobowlStriker() - 0.2));
                double value3 = RangesKt.coerceIn((vec3.x - player2.getX()) * vec2.x + (vec3.z - player2.getZ()) * vec2.z, value, value2);
                Vec3 vec4 = new Vec3(vec3.x - vec2.x * value3, 68.0, vec3.z - vec2.z * value3);
                double value4 = Math.atan2(-vec2.z, -vec2.x);
                double value5 = (double) this.resolveSlimeNow(slime, tentacleTarget) + 12.0;
                Double value6 = slime == (activeStrikeAssignment != null ? activeStrikeAssignment.getSlime() : null) ? factor : null;
                Vec3 vec5 = null;
                double value7 = 0.0;
                double MAX_VALUE = Double.MAX_VALUE;
                Iterator it = CollectionsKt.plus(CollectionsKt.listOf(Double.valueOf(0.0)), ITEMS).iterator();
                while (it.hasNext()) {
                    double value8 = ((Number) it.next()).doubleValue();
                    if (!(Math.abs(value8) > value5)) {
                        if (value8 == 0.0) {
                            vec = vec4;
                        } else {
                            double value9 = value4 + Math.toRadians(value8);
                            vec = new Vec3(vec3.x + Math.cos(value9) * value, 68.0, vec3.z + Math.sin(value9) * value);
                        }
                        Vec3 vec6 = vec;
                        if (BacteArenaOrbitController.INSTANCE.canPosition(vec6)) {
                            double value10 = BacteSlimeAvoidance.INSTANCE.resolvePositionNow(vec6);
                            double value11 = value10 + Math.abs(value8) * 0.1 - (Intrinsics.areEqual(value8, value6) ? 0.5 : 0.0);
                            if (value11 < MAX_VALUE) {
                                vec5 = vec6;
                                value7 = value8;
                                MAX_VALUE = value11;
                            }
                        }
                    }
                }
                if (slime == (activeStrikeAssignment != null ? activeStrikeAssignment.getSlime() : null) && vec5 != null) {
                    factor = value7;
                }
                vec = vec5;
                if (vec5 == null) {
                    vec = vec4;
                }
                return vec;
            }
        }
    }

    private Vec3 resolvePositionNow(Slime slime, BacteGlobowlStriker.TentacleTarget tentacleTarget) {
        Vec3 vec = BacteEntityPositionUtil.resolvePosition(slime);
        Vec3 position = tentacleTarget.getPosition();
        Vec3 vec2 = new Vec3(position.x - vec.x, 0.0, position.z - vec.z);
        Vec3 vec3 = vec2.lengthSqr() > 1.0E-6 ? vec2 : null;
        return vec3 != null ? vec3.normalize() : null;
    }

    private double resolveGlobowlStriker() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return (player != null ? player.entityInteractionRange() : 3.0) - BacteTuningConfig.INSTANCE.getInternalNestedState().getAlternateDistance();
    }

    private float resolveSlimeNow(Slime slime, BacteGlobowlStriker.TentacleTarget tentacleTarget) {
        Vec3 vec = BacteEntityPositionUtil.resolvePosition(slime);
        Vec3 position = tentacleTarget.getPosition();
        double value = Math.hypot(position.x - vec.x, position.z - vec.z);
        double value2 = tentacleTarget.getTentacleTarget() + (double) slime.getBbWidth() / 2.0;
        double value3 = (tentacleTarget.getEntity() == BacteFightTracker.INSTANCE.getBossEntity() ? Math.min(value2, 2.0) : value2) * 0.7;
        return RangesKt.coerceIn((float) Math.toDegrees(Math.atan(value3 / value)), 1.0F, 6.0F);
    }

    private Float resolvePosition(Vec3 vec, float floatVal, float floatVal2, float floatVal3, AABB bounds, double doubleVal, Slime slime) {
        Function1 callback = number -> BacteGlobowlStriker.canPosition(floatVal, floatVal3, vec, floatVal2, bounds, doubleVal, slime, KotlinReflectBridge.unboxFloat(number));
        Float amount = null;
        for (float amount2 = 0.0F; amount2 <= floatVal3; amount2 += 0.25F) {
            List list;
            if (amount2 == 0.0F) {
                list = CollectionsKt.listOf(Float.valueOf(floatVal));
            } else {
                Float[] floatVals = new Float[] { floatVal + amount2, floatVal - amount2 };
                list = CollectionsKt.listOf(floatVals);
            }
            Iterator it = list.iterator();
            while (it.hasNext()) {
                float amount3 = ((Number) it.next()).floatValue();
                if ((Boolean) callback.invoke(amount3)) {
                    if ((Boolean) callback.invoke(amount3 - 1.0F) && (Boolean) callback.invoke(amount3 + 1.0F)) {
                        return amount3;
                    }
                    if (amount == null) {
                        amount = amount3;
                    }
                }
            }
        }
        return amount;
    }

    private boolean collectPosition(Vec3 vec, Rotation rotation, AABB bounds, double doubleVal, Entity entity) {
        Vec3 vec2 = (Vec3) bounds.clip(vec, vec.add(rotation.getPosition().scale(doubleVal))).orElse(null);
        if (vec2 == null) {
            return false;
        } else {
            Vec3 vec3 = vec2;
            return entity == null || AimPointSampler.findObstructingEntityDefault(vec, vec3, entity, null, 8, null) == null;
        }
    }

    public static boolean canBacteGlobowlStriker(BacteGlobowlStriker bacteGlobowlStriker, Vec3 vec, Rotation rotation, AABB bounds, double doubleVal, Entity entity, int idx, Object obj) {
        if ((idx & 16) != 0) {
            entity = null;
        }
        return bacteGlobowlStriker.collectPosition(vec, rotation, bounds, doubleVal, entity);
    }

    public static final boolean canEntityNow(Entity entity) {
        return false;
    }

    public static final boolean canTimestamp(long longVal, Long longVal2) {
        return longVal2 <= longVal;
    }

    public static final boolean canBacteFightState(BacteFightTracker.MinionSlime minionSlime) {
        return !minionSlime.isLaunched() && !cacheMap.containsKey(minionSlime.getEntity().getId());
    }

    public static final BacteGlobowlStriker.ActiveStrikeAssignment resolveActiveStrikeAssignment(BacteFightTracker.MinionSlime minionSlime, long longVal, BacteGlobowlStriker.TentacleTarget tentacleTarget) {
        Double value = INSTANCE.resolveSlime(minionSlime.getEntity(), tentacleTarget);
        BacteGlobowlStriker.ActiveStrikeAssignment activeStrikeAssignment2;
        if (value != null) {
            double value2 = value.doubleValue();
            activeStrikeAssignment2 = new BacteGlobowlStriker.ActiveStrikeAssignment(minionSlime.getEntity(), tentacleTarget, value2, longVal);
        } else {
            activeStrikeAssignment2 = null;
        }
        return activeStrikeAssignment2;
    }

    public static final Sequence collectSequence(List list, long longVal, BacteFightTracker.MinionSlime minionSlime) {
        return SequencesKt.mapNotNull(CollectionsKt.asSequence(list), ((kotlin.jvm.functions.Function1) tentacleTarget -> BacteGlobowlStriker.resolveActiveStrikeAssignment(minionSlime, longVal, (BacteGlobowlStriker.TentacleTarget) tentacleTarget)));
    }

    public static final boolean canScale(float floatVal, float floatVal2, Float floatVal3, float floatVal4) {
        return Math.abs(Rotation.COMPANION.resolveFactorAlt(floatVal4 - floatVal)) <= floatVal2 && Math.abs(Rotation.COMPANION.resolveFactorAlt(floatVal4 - floatVal3)) <= 2.0F;
    }

    public static final boolean canGlobowlStriker(float floatVal, float floatVal2) {
        return Math.abs(Rotation.COMPANION.resolveFactorAlt(floatVal2 - floatVal)) <= 35.0F;
    }

    public static final CharSequence formatCharSequence(Entry entry) {
        return entry.getValue() + " " + entry.getKey();
    }

    public static final boolean canPosition(float floatVal, float floatVal2, Vec3 vec, float floatVal3, AABB bounds, double doubleVal, Slime slime, float floatVal4) {
        return Math.abs(floatVal4 - floatVal) <= floatVal2 && INSTANCE.collectPosition(vec, new Rotation(floatVal4, floatVal3), bounds, doubleVal, slime);
    }

    static {
        Double[] doubleVals = new Double[] { 10.0, -10.0, 20.0, -20.0, 30.0, -30.0 };
        ITEMS = CollectionsKt.listOf(doubleVals);
    }

    public static final class GlobowlStrikeRecord {

        public final int counter;

        public final int activeCounter;

        public final long lastTimestamp;

        public final boolean active;

        public final String label;

        public final Vec3 targetPosition;

        public GlobowlStrikeRecord(int counter2, int activeCounter2, long lastTimestamp2, boolean active2, String label2, Vec3 targetPosition2) {
            this.counter = counter2;
            this.activeCounter = activeCounter2;
            this.lastTimestamp = lastTimestamp2;
            this.active = active2;
            this.label = label2;
            this.targetPosition = targetPosition2;
        }

        public final int getCounter() {
            return this.counter;
        }

        public final int getActiveCounter() {
            return this.activeCounter;
        }

        public final long getLastTimestamp() {
            return this.lastTimestamp;
        }

        public final boolean isActive() {
            return this.active;
        }

        public final String getLabel() {
            return this.label;
        }

        public final Vec3 getTargetPosition() {
            return this.targetPosition;
        }
    }

    public static final class GlobowlClusterGrouping implements Grouping {

        public final Iterable iterable;

        public GlobowlClusterGrouping(Iterable iterable2) {
            this.iterable = iterable2;
        }

        @Override
        public Iterator sourceIterator() {
            return this.iterable.iterator();
        }

        @Override
        public Object keyOf(Object obj) {
            String str = (String) obj;
            return str;
        }
    }

    public static final class TentacleTarget {

        public final Entity entity;

        public final String label;


        public TentacleTarget(Entity entity2, String label2) {
            this.entity = entity2;
            this.label = label2;
        }

        public final Entity getEntity() {
            return this.entity;
        }

        public final String getLabel() {
            return this.label;
        }

        public final Vec3 getPosition() {
            return BacteEntityPositionUtil.resolvePosition(this.entity);
        }

        public final double getTentacleTarget() {
            return (double) this.entity.getBbWidth() / 2.0;
        }
    }

    public static final class ActiveStrikeAssignment {

        public final Slime slime;

        public final BacteGlobowlStriker.TentacleTarget tentacleTarget;

        public final double threshold;

        public final long lastTimestamp;

        public ActiveStrikeAssignment(Slime slime2, BacteGlobowlStriker.TentacleTarget tentacleTarget2, double threshold2, long lastTimestamp2) {
            this.slime = slime2;
            this.tentacleTarget = tentacleTarget2;
            this.threshold = threshold2;
            this.lastTimestamp = lastTimestamp2;
        }

        public final Slime getSlime() {
            return this.slime;
        }

        public final BacteGlobowlStriker.TentacleTarget getTentacleTarget() {
            return this.tentacleTarget;
        }

        public final double getThreshold() {
            return this.threshold;
        }

        public final long getLastTimestamp() {
            return this.lastTimestamp;
        }
    }
}
