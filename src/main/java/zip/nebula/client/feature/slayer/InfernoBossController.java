package zip.nebula.client.feature.slayer;

import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.slayer.core.HellionShieldManager;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.feature.slayer.inferno.BlazeDemonTracker;
import zip.nebula.client.feature.slayer.inferno.InfernoDodgeController;
public final class InfernoBossController {

    public static final InfernoBossController INSTANCE = new InfernoBossController();

    public static final List ITEMS = CollectionsKt.listOf(Double.valueOf(0.5));

    public static final List items;

    public static final ClosedFloatingPointRange closedFloatingPoint = RangesKt.rangeTo(-0.5, 4.5);

    public static final EnumMap enumMap = new EnumMap(InfernoBossController.QuaziiKind.class);

    public static final EnumSet enumSet = EnumSet.noneOf(InfernoBossController.QuaziiKind.class);

    public static final ArrayDeque pendingQueue = new ArrayDeque();

    public static InfernoBossController.NoneKind entry = InfernoBossController.NoneKind.NONE;

    public static HellionShieldManager.Tag secondaryEntry;

    public static LivingEntity livingEntity;

    public static LivingEntity secondaryLivingEntity;

    public static final Map entries = enumMap;

    public static Map secondaryEntries = MapsKt.emptyMap();

    public static Vec3 position;

    public static Set altEntries = SetsKt.emptySet();

    public static long timestamp;

    public static HellionShieldManager.Tag altEntry;

    public static long TIMESTAMP = -1L;

    public static long ALT_TIMESTAMP = -1L;

    public static float factor;

    public static int count = -1;

    public static int secondaryCount = -1;

    public static long SECONDARY_TIMESTAMP = -1L;

    public static float secondaryFactor;

    public static boolean active;

    public static double amount;

    public static double AMOUNT = Double.NaN;

    public static double ALT_AMOUNT = Double.NaN;

    public static Vec3 secondaryPosition;

    public static long FALLBACK_TIMESTAMP = -1L;

    public static double SECONDARY_AMOUNT = -1.0;

    public static long secondaryTimestamp;

    public final boolean canHandleLivingEntity(LivingEntity livingEntity2) {
        return !MinecraftAccessor.getLevel().noCollision(livingEntity2, livingEntity2.getBoundingBox().deflate(0.05));
    }

    public final InfernoBossController.QuaziiKind getSecondaryCount() {
        return secondaryCount <= 1 ? InfernoBossController.QuaziiKind.QUAZII : InfernoBossController.QuaziiKind.TYPHOEUS;
    }

    public final Vec3 getPosition() {
        return position;
    }

    public final Set getAltEntries() {
        return altEntries;
    }

    public static final boolean checkLivingEntity(LivingEntity livingEntity2) {
        return (livingEntity2 instanceof WitherSkeleton || livingEntity2 instanceof ZombifiedPiglin) && livingEntity2.tickCount <= 10 && !MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity2);
    }

    public final LivingEntity getSecondaryLivingEntity() {
        return secondaryLivingEntity;
    }

    public final boolean isEntry() {
        return entry == InfernoBossController.NoneKind.SPLIT || entry == InfernoBossController.NoneKind.DEMONS;
    }

    public final HellionShieldManager.Tag getSecondaryEntry() {
        return secondaryEntry;
    }

    private final void updateBossPrediction(LivingEntity livingEntity2) {
        SECONDARY_TIMESTAMP = timestamp;
        secondaryFactor = livingEntity2.getHealth();
        active = false;
        amount = livingEntity2.getY();
        secondaryPosition = new Vec3(livingEntity2.getX(), Double.isNaN(ALT_AMOUNT) ? livingEntity2.getY() : ALT_AMOUNT, livingEntity2.getZ());
        FALLBACK_TIMESTAMP = -1L;
        enumSet.clear();
        altEntries = SetsKt.emptySet();
        Pair found = null;
        ListIterator it = pendingQueue.listIterator(pendingQueue.size());
        while (it.hasPrevious()) {
            Pair p = (Pair) it.previous();
            if (((Number) p.getFirst()).longValue() <= SECONDARY_TIMESTAMP - 5L) {
                found = p;
                break;
            }
        }
        Vec3 refPos;
        if (found != null) {
            refPos = (Vec3) found.getSecond();
        } else if (!pendingQueue.isEmpty()) {
            refPos = (Vec3) ((Pair) pendingQueue.first()).getSecond();
        } else {
            refPos = MinecraftAccessor.getPlayer().position();
        }
        double dx = livingEntity2.getX() - refPos.x;
        double dz = livingEntity2.getZ() - refPos.z;
        double dist = Math.hypot(dx, dz);
        Vec3 perp = dist > 1.0E-6 ? new Vec3(-dz / dist * 3.1, 0.0, dx / dist * 3.1) : new Vec3(3.1, 0.0, 0.0);
        Vec3 base = new Vec3(livingEntity2.getX(), MinecraftAccessor.getPlayer().getY(), livingEntity2.getZ());
        secondaryEntries = MapsKt.mapOf(new Pair[]{
            TuplesKt.to(InfernoBossController.QuaziiKind.QUAZII, base.add(perp)),
            TuplesKt.to(InfernoBossController.QuaziiKind.TYPHOEUS, base.subtract(perp))
        });
        InfernoBossController.QuaziiKind targetKind = this.getSecondaryCount();
        Vec3 pred = (Vec3) secondaryEntries.get(targetKind);
        String coordStr = pred != null
            ? NebulaRuntime.computeDistance(pred.x, 1) + ", " + NebulaRuntime.computeDistance(pred.z, 1)
            : "unknown";
        NebulaChatLogger.logText("Inferno Boss", "Split " + secondaryCount + ": " + targetKind + " spawns near " + coordStr);
    }

    public final long getTimestamp() {
        return timestamp;
    }

    private double resolveSecondaryAmount() {
        return SECONDARY_AMOUNT - (double) (timestamp - secondaryTimestamp) / 20.0;
    }

    private void updateSecondaryPosition(LivingEntity livingEntity2) {
        if (secondaryPosition != null) {
            Vec3 vec = secondaryPosition;
            Vec3 vec2 = Math.abs(livingEntity2.getY() - vec.y) < 4.0 ? livingEntity2.position() : vec;
            Vec3 vec3 = vec2;
            long val = timestamp - SECONDARY_TIMESTAMP;
            if (((15L <= val) && (val < 101L)) && enumSet.size() != InfernoBossController.QuaziiKind.getEntries().size()) {
                Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(MinecraftAccessor.getPlayer().getBoundingBox().inflate(24.0));
                Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, InfernoBossController.ActionCallback.INSTANCE), ((kotlin.jvm.functions.Function1) livingEntity -> InfernoBossController.checkLivingEntity((LivingEntity) livingEntity)));
                for (Object item : KotlinResultUtils.iterable(sequence2)) {
                    LivingEntity livingEntity3 = (LivingEntity) item;
                    Object str = BlazeDemonTracker.INSTANCE.resolveTextAlt(livingEntity3);
                    if (str != null) {
                        String text2 = ((String) str);
                        Iterable entries2 = InfernoBossController.QuaziiKind.getEntries();
                        Iterator it = entries2.iterator();
                        str = null;
                        while (it.hasNext()) {
                            Object obj = it.next();
                            InfernoBossController.QuaziiKind quaziiKind = (InfernoBossController.QuaziiKind) obj;
                            if (text2.contains(quaziiKind.getText())) {
                                str = obj;
                                break;
                            }
                        }
                        Object quaziiKind2 = (str);
                        if ((InfernoBossController.QuaziiKind)(str) != null) {
                            InfernoBossController.QuaziiKind quaziiKind3 = ((InfernoBossController.QuaziiKind) quaziiKind2);
                            if (!enumSet.contains(quaziiKind3)) {
                                HellionShieldManager.Tag tag = HellionShieldManager.INSTANCE.resolveEntity(livingEntity3);
                                if (tag != null) {
                                    int secondsLeft = tag.getSecondsLeft();
                                    double value3 = Math.hypot(livingEntity3.getX() - vec3.x, livingEntity3.getZ() - vec3.z);
                                    if (!(Math.abs(value3 - 3.1) > 0.4) && closedFloatingPoint.contains(livingEntity3.getY() - vec.y) && !(Math.abs((double) secondsLeft - INSTANCE.resolveSecondaryAmount()) > 1.5)) {
                                        enumMap.put(quaziiKind3, livingEntity3);
                                        enumSet.add(quaziiKind3);
                                        if (FALLBACK_TIMESTAMP < 0L) {
                                            FALLBACK_TIMESTAMP = timestamp;
                                        }
                                        label143: {
                                            Vec3 vec4 = (Vec3) secondaryEntries.get(quaziiKind3);
                                            if (vec4 != null) {
                                                Vec3 vec5 = vec4;
                                                str = " " + NebulaRuntime.computeDistance(Math.hypot(livingEntity3.getX() - vec5.x, livingEntity3.getZ() - vec5.z), 2) + " from the prediction";
                                                if (str != null) {
                                                    break label143;
                                                }
                                            }
                                            str = "";
                                        }
                                        text2 = ((String) str);
                                        int id = livingEntity3.getId();
                                        boolean matched = livingEntity3.getVehicle() != null;
                                        long val2 = timestamp - SECONDARY_TIMESTAMP;
                                        boolean matched2 = matched;
                                        int idx = id;
                                        NebulaChatLogger.logText("Inferno Boss", "Found our " + quaziiKind3 + " #" + idx + " riding=" + matched2 + ", " + val2 + "t after the split," + text2);
                                    }
                                }
                            }
                        }
                    }
                }
                if (enumSet.size() == InfernoBossController.QuaziiKind.getEntries().size() && !secondaryEntries.isEmpty()) {
                    Map map = enumMap;
                    LinkedHashMap map2 = new LinkedHashMap();
                    for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                        LivingEntity value = (LivingEntity) entry2.getValue();
                        if (this.canHandleLivingEntity(value)) {
                            map2.put(entry2.getKey(), entry2.getValue());
                        }
                    }
                    altEntries = CollectionsKt.toSet(map2.keySet());
                    Map map3 = enumMap;
                    Map map4 = new LinkedHashMap(MapsKt.mapCapacity(map3.size()));
                    Iterable entries3 = map3.entrySet();
                    Map map5 = map4;
                    for (Object item2 : entries3) {
                        Entry entry3 = (Entry) item2;
                        Object key = entry3.getKey();
                        Entry entry4 = (Entry) item2;
                        Object item3 = key;
                        InfernoBossController.QuaziiKind key2 = (InfernoBossController.QuaziiKind) entry4.getKey();
                        LivingEntity value2 = (LivingEntity) entry4.getValue();
                        Vec3 vec6 = altEntries.contains(key2) ? new Vec3(vec.x, MinecraftAccessor.getPlayer().getY(), vec.z) : new Vec3(value2.getX(), MinecraftAccessor.getPlayer().getY(), value2.getZ());
                        map5.put(item3, vec6);
                    }
                    secondaryEntries = map5;
                    if (!altEntries.isEmpty()) {
                        Set set = altEntries;
                        double value4 = NebulaRuntime.computeDistance(vec.x, 1);
                        double value5 = NebulaRuntime.computeDistance(vec.z, 1);
                        double value6 = value4;
                        NebulaChatLogger.logText("Inferno Boss", set + " riding inside a wall, expecting them at the split spot " + value6 + ", " + value5);
                    }
                }
            }
        }
    }

    private boolean shouldSecondaryAmount(int idx) {
        if (SECONDARY_AMOUNT >= 0.0 && Math.abs((double) idx - this.resolveSecondaryAmount()) > 2.0) {
            return false;
        } else {
            SECONDARY_AMOUNT = (double) idx;
            secondaryTimestamp = timestamp;
            return true;
        }
    }

    public final boolean shouldSecondaryLiving(LivingEntity livingEntity2) {
        if (livingEntity2 == secondaryLivingEntity && livingEntity2.getVehicle() != null && FALLBACK_TIMESTAMP >= 0L && timestamp >= FALLBACK_TIMESTAMP + (long) 37) {
            Map map = enumMap;
            boolean flag;
            if (map.isEmpty()) {
                flag = true;
            } else {
                Iterator it = map.entrySet().iterator();
                flag = true;
                while (it.hasNext()) {
                    Entry entry2 = (Entry) it.next();
                    if (entry2.getValue() == livingEntity2 && altEntries.contains(entry2.getKey())) {
                        flag = false;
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

    public final Vec3 getSecondaryPosition() {
        return secondaryPosition;
    }

    public final long getTimestampAlt() {
        return timestamp - SECONDARY_TIMESTAMP;
    }

    public final Map getEntries() {
        return entries;
    }

    public final long getSECONDARY_TIMESTAMP() {
        return SECONDARY_TIMESTAMP;
    }

    public final void updateCount() {
        count = -1;
        entry = InfernoBossController.NoneKind.NONE;
        secondaryEntry = null;
        altEntry = null;
        TIMESTAMP = -1L;
        ALT_TIMESTAMP = -1L;
        factor = 0.0F;
        livingEntity = null;
        secondaryLivingEntity = null;
        enumMap.clear();
        enumSet.clear();
        pendingQueue.clear();
        secondaryEntries = MapsKt.emptyMap();
        altEntries = SetsKt.emptySet();
        position = null;
        secondaryCount = -1;
        SECONDARY_TIMESTAMP = -1L;
        secondaryFactor = 0.0F;
        active = false;
        AMOUNT = Double.NaN;
        ALT_AMOUNT = Double.NaN;
        secondaryPosition = null;
        FALLBACK_TIMESTAMP = -1L;
        SECONDARY_AMOUNT = -1.0;
    }

    public final Map getSecondaryEntries() {
        return secondaryEntries;
    }

    private Integer resolveCount(LivingEntity livingEntity2) {
        double value = MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity2);
        if (livingEntity2.getHealth() != 1024.0F && value != 1024.0) {
            int count2 = SlayerQuestTracker.INSTANCE.getCount();
            List list = ((1 <= count2) && (count2 < 3)) ? ITEMS : items;
            Iterable iterable = list;
            int idx;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                idx = 0;
            } else {
                int index = 0;
                for (Object item : iterable) {
                    double value2 = ((Number) item).doubleValue();
                    if ((double) livingEntity2.getHealth() < value2 * value) {
                        if (++index < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                idx = index;
            }
            return idx;
        } else {
            return null;
        }
    }

    static {
        Double[] doubleVals = new Double[] { 0.6666666666666666, 0.3333333333333333 };
        items = CollectionsKt.listOf(doubleVals);
    }

    public final HellionShieldManager.PrimaryMode getEntry() {
        if (entry == InfernoBossController.NoneKind.BOSS || position == null) {
            return null;
        } else if (altEntry == null) {
            return null;
        } else {
            HellionShieldManager.Tag tag = altEntry;
            HellionShieldManager.PrimaryMode attunement = tag.getAttunement();
            if (attunement == null) {
                return null;
            } else {
                HellionShieldManager.PrimaryMode primaryMode = attunement;
                Integer hits = tag.getHits();
                byte sizeDp = 1;
                return hits != null && hits == sizeDp && ALT_TIMESTAMP > TIMESTAMP ? primaryMode.getStatePrimary() : primaryMode;
            }
        }
    }

@Subscribe(priority = 1)
    public final void onStart(ClientTickEvent.Start start) {
        boolean flag = false;
        String str = null;
        int idx = ((int)(timestamp++));
        LivingEntity livingEntity2 = SlayerBossEntityTracker.INSTANCE.getLivingEntity();
        if (SlayerQuestTracker.INSTANCE.getRevenantHorror() == SlayerBossType.InfernoDemonlord && livingEntity2 != null && MinecraftAccessor.getPlayer() != null) {
            if (livingEntity2.getId() != count) {
                this.updateCount();
                count = livingEntity2.getId();
            }
            pendingQueue.addLast(TuplesKt.to(timestamp, MinecraftAccessor.getPlayer().position()));
            if (pendingQueue.size() > 6) {
                pendingQueue.removeFirst();
            }
            Object tag = HellionShieldManager.INSTANCE.resolveEntity(livingEntity2);
            if (tag != null) {
                HellionShieldManager.Tag tag2 = ((HellionShieldManager.Tag) tag);
                tag = INSTANCE.shouldSecondaryAmount(tag2.getSecondsLeft()) ? tag2 : null;
            } else {
                tag = null;
            }
            HellionShieldManager.Tag tag3 = ((HellionShieldManager.Tag) tag);
            secondaryEntry = tag3;
            if (livingEntity2.getHealth() < factor - 1000000.0F) {
                ALT_TIMESTAMP = timestamp;
            }
            factor = livingEntity2.getHealth();
            if (tag3 != null) {
                if (tag3.getAttunement() != (altEntry != null ? altEntry.getAttunement() : null) || !Objects.equals(tag3.getHits(), altEntry != null ? altEntry.getHits() : null)) {
                    TIMESTAMP = timestamp;
                }
                altEntry = tag3;
            }
            Map map = enumMap;
            LinkedHashMap map2 = new LinkedHashMap();
            for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                LivingEntity value = (LivingEntity) entry2.getValue();
                if (MobHeadTextureUtil.matchesEntityPrimaryAlt(value)) {
                    map2.put(entry2.getKey(), entry2.getValue());
                }
            }
            map = map2;
            for (Entry entry3 : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                InfernoBossController.QuaziiKind key = (InfernoBossController.QuaziiKind) entry3.getKey();
                LivingEntity value2 = (LivingEntity) entry3.getValue();
                enumMap.remove(key);
                NebulaChatLogger.logText("Inferno Boss", "Lost our " + key + " #" + value2.getId());
                if (enumMap.isEmpty()) {
                    position = value2.position();
                }
            }
            Iterable values = enumMap.values();
            for (Object item : values) {
                LivingEntity livingEntity3 = (LivingEntity) item;
                tag = HellionShieldManager.INSTANCE.resolveEntity(livingEntity3);
                if (tag != null) {
                    HellionShieldManager.Tag tag4 = ((HellionShieldManager.Tag) tag);
                    INSTANCE.shouldSecondaryAmount(tag4.getSecondsLeft());
                }
            }
            if (entry == InfernoBossController.NoneKind.SPLIT || entry == InfernoBossController.NoneKind.DEMONS) {
                this.updateSecondaryPosition(livingEntity2);
            }
            Iterable values2 = enumMap.values();
            boolean matched;
            if (((Collection) values2).isEmpty()) {
                matched = false;
            } else {
                label300: {
                    for (Object item2 : values2) {
                        LivingEntity livingEntity4 = (LivingEntity) item2;
                        if (livingEntity4.getVehicle() == null) {
                            matched = true;
                            break label300;
                        }
                    }
                    matched = false;
                }
            }
            if (matched) {
                secondaryEntries = MapsKt.emptyMap();
            }
            Map map3 = enumMap;
            Map map4 = new LinkedHashMap(MapsKt.mapCapacity(map3.size()));
            Iterable entries2 = map3.entrySet();
            Map map5 = map4;
            for (Object item3 : entries2) {
                Entry entry4 = (Entry) item3;
                Object key2 = entry4.getKey();
                Entry entry5 = (Entry) item3;
                Object obj = key2;
                HellionShieldManager.Tag tag5 = HellionShieldManager.INSTANCE.resolveEntityPrimary((Entity) entry5.getValue());
                map5.put(obj, tag5);
            }
            map = map5;
            InfernoBossController.NoneKind noneKind = this.resolveEntry(livingEntity2);
            AMOUNT = livingEntity2.getY();
            if (noneKind != entry) {
                InfernoBossController.NoneKind noneKind2 = entry;
                int id = livingEntity2.getId();
                float health = livingEntity2.getHealth();
                double value4 = NebulaRuntime.computeDistance(livingEntity2.getY(), 1);
                HellionShieldManager.Tag tag6 = secondaryEntry;
                double value5 = value4;
                float amount2 = health;
                int index = id;
                InfernoBossController.NoneKind noneKind3 = noneKind2;
                NebulaChatLogger.logText("Inferno Boss", "Phase " + noneKind3 + " -> " + noneKind + " (boss #" + index + " hp=" + amount2 + " y=" + value5 + " tag=" + tag6 + ")");
                if (entry == InfernoBossController.NoneKind.BOSS && noneKind == InfernoBossController.NoneKind.SPLIT) {
                    this.updateBossPrediction(livingEntity2);
                }
                if (noneKind == InfernoBossController.NoneKind.BOSS) {
                    secondaryEntries = MapsKt.emptyMap();
                    position = null;
                }
                entry = noneKind;
            }
            if (entry == InfernoBossController.NoneKind.BOSS && !livingEntity2.isInvisible()) {
                ALT_AMOUNT = livingEntity2.getY();
            }
            LivingEntity livingEntity5 = switch(entry) {
                case BOSS ->
                    livingEntity2;
                case DEMONS ->
                    {
                        entries2 = enumMap.entrySet();
                        Iterator it = entries2.iterator();
                        while (true) {
                            if (!it.hasNext()) {
                                tag = null;
                                break;
                            }
                            Object item5;
                            label229: {
                                item5 = it.next();
                                Entry entry6 = (Entry) item5;
                                InfernoBossController.QuaziiKind key3 = (InfernoBossController.QuaziiKind) entry6.getKey();
                                LivingEntity value3 = (LivingEntity) entry6.getValue();
                                if (value3.getVehicle() == null) {
                                    tag = map.get(key3);
                                    if ((tag != null) && (!((HellionShieldManager.Tag) tag).isImmune())) {
                                        flag = true;
                                        break label229;
                                    }
                                }
                                flag = false;
                            }
                            if (flag) {
                                tag = item5;
                                break;
                            }
                        }
                        yield (java.util.Map.Entry)(tag) != null ? (LivingEntity) ((java.util.Map.Entry)(tag)).getValue() : null;
                    }
                default ->
                    null;
            };
            if (!Objects.equals(livingEntity5, livingEntity)) {
                String text2;
                label217: {
                    str = "Inferno Boss";
                    if (livingEntity5 != null) {
                        String text3 = "Inferno Boss";
                        int id2 = livingEntity5.getId();
                        text2 = EntityType.getKey(livingEntity5.getType()).getPath();
                        HellionShieldManager.Tag tag7 = HellionShieldManager.INSTANCE.resolveEntity(livingEntity5);
                        String text4 = text2;
                        int index2 = id2;
                        text2 = "#" + index2 + " " + text4 + " tag=" + tag7;
                        str = text3;
                        if (text2 != null) {
                            break label217;
                        }
                    }
                    text2 = "none";
                }
                NebulaChatLogger.logText(str, "Target " + text2);
                livingEntity = livingEntity5;
            }
            LivingEntity livingEntity6 = livingEntity5;
            if (livingEntity5 == null) {
                Iterable entries3 = enumMap.entrySet();
                label209: {
                    for (Object item4 : entries3) {
                        Entry entry7 = (Entry) item4;
                        InfernoBossController.QuaziiKind key4 = (InfernoBossController.QuaziiKind) entry7.getKey();
                        tag = map.get(key4);
                        if ((tag != null) && (!((HellionShieldManager.Tag) tag).isImmune())) {
                            tag = item4;
                            break label209;
                        }
                    }
                    tag = null;
                }
                livingEntity6 = (java.util.Map.Entry)(tag) != null ? (LivingEntity) ((java.util.Map.Entry)(tag)).getValue() : null;
            }
            LivingEntity livingEntity7 = livingEntity6;
            if (!Objects.equals(livingEntity7, secondaryLivingEntity) && !Objects.equals(livingEntity7, livingEntity5)) {
                NebulaChatLogger.logText("Inferno Boss", "Focus #" + (livingEntity7 != null ? livingEntity7.getId() : "none") + " until it can be hit");
            }
            secondaryLivingEntity = livingEntity7;
            InfernoDodgeController.INSTANCE.updateInfernoDodgeSecondary();
        } else {
            if (entry != InfernoBossController.NoneKind.NONE) {
                this.updateCount();
            }
        }
    }

    public final LivingEntity getLivingEntity() {
        return livingEntity;
    }

    public final InfernoBossController.NoneKind getEntryAlt() {
        return entry;
    }

    private InfernoBossController.NoneKind resolveEntry(LivingEntity livingEntity2) {
        Integer intVal = this.resolveCount(livingEntity2);
        if (intVal == null) {
            return entry == InfernoBossController.NoneKind.NONE ? InfernoBossController.NoneKind.BOSS : entry;
        } else {
            int idx = intVal;
            if (secondaryCount < 0) {
                secondaryCount = idx;
                if (!livingEntity2.isInvisible()) {
                    return InfernoBossController.NoneKind.BOSS;
                } else {
                    secondaryFactor = livingEntity2.getHealth();
                    active = true;
                    amount = livingEntity2.getY();
                    return InfernoBossController.NoneKind.SPLIT;
                }
            } else if (idx > secondaryCount) {
                secondaryCount = idx;
                return InfernoBossController.NoneKind.SPLIT;
            } else if (!this.isEntry()) {
                return InfernoBossController.NoneKind.BOSS;
            } else {
                if (livingEntity2.isInvisible()) {
                    active = true;
                }
                amount = Math.max(amount, livingEntity2.getY());
                boolean flag = livingEntity2.getY() <= amount - 10.0 || amount < ALT_AMOUNT + 10.0;
                if (active && !livingEntity2.isInvisible() && flag && Math.abs(livingEntity2.getY() - AMOUNT) < 1.0) {
                    return InfernoBossController.NoneKind.BOSS;
                } else if (!active && livingEntity2.getHealth() < secondaryFactor) {
                    return InfernoBossController.NoneKind.BOSS;
                } else {
                    return !enumMap.isEmpty() ? InfernoBossController.NoneKind.DEMONS : InfernoBossController.NoneKind.SPLIT;
                }
            }
        }
    }

    public static enum QuaziiKind {

        QUAZII("\u24c6\u24ca\u24b6\u24cf\u24be\u24be"), TYPHOEUS("\u24c9\u24ce\u24c5\u24bd\u24c4\u24ba\u24ca\u24c8");

        public final String text;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        private QuaziiKind(String text2) {
            this.text = text2;
        }

        public final String getText() {
            return this.text;
        }

        public static EnumEntries getEntries() {
            return ENTRIES;
        }

    }

    

    public static enum NoneKind {

        NONE, BOSS, SPLIT, DEMONS;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static final class ActionCallback implements Function1 {

        public static final InfernoBossController.ActionCallback INSTANCE = new InfernoBossController.ActionCallback();

        public final Boolean resolveFlag(Object obj) {
            return obj instanceof LivingEntity;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(obj);
        }
    }
}
