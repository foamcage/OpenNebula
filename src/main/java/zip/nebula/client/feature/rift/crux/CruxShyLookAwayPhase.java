package zip.nebula.client.feature.rift.crux;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.CruxMacroFeature;
public final class CruxShyLookAwayPhase implements CruxMobBehavior {

    public static final CruxShyLookAwayPhase INSTANCE = new CruxShyLookAwayPhase();

    public static final Set itemSet;

    public static boolean enabled;

    public static int count;

    public static Float factor;

    public static RotationHandle rotationHandle;


    @Override
    public String getStatusLabel() {
        return enabled ? "Looking away" : null;
    }

    @Override
    public boolean tickBehavior(CruxBehaviorContext cruxBehaviorContext) {
        float amount = 0.0F;
        List list = this.resolveItems();
        if (!list.isEmpty()) {
            count = 0;
        } else if (enabled) {
            int idx = count++;
        }
        if (!list.isEmpty() || enabled && count < 10) {
            if (!enabled) {
                NebulaChatLogger.logText(CruxMacroFeature.INSTANCE.getMacroName(), "Shy warned: " + KotlinStdlib.joinToString(list, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) entity -> CruxShyLookAwayPhase.resolveCharSequence((Entity) entity)), 31));
            }
            enabled = true;
            Iterable iterable = list;
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                Entity entity2 = (Entity) item;
                list2.add(entity2.position());
            }
            Collection collection = (List) list2;
            iterable = CruxMobScanner.INSTANCE.findCandidatesOfType(RiftCruxMobType.SHY, 16.0);
            Collection collection2 = collection;
            list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item2 : iterable) {
                CruxMobCandidate cruxMobCandidate = (CruxMobCandidate) item2;
                list2.add(cruxMobCandidate.getEntity().position());
            }
            label64: {
                List list3 = CollectionsKt.plus(CollectionsKt.plus(collection2, (List) list2), cruxBehaviorContext.getLastKnownPos());
                if (factor != null) {
                    Float amount2 = factor;
                    float amount3 = amount2.floatValue();
                    Float amount4 = INSTANCE.resolveFactor(amount3, list3) >= 120.0F ? amount2 : null;
                    if (amount4 != null) {
                        amount = amount4;
                        break label64;
                    }
                }
                float amount5 = this.resolveFactor(list3);
                factor = amount5;
                amount = amount5;
            }
            float amount6 = amount;
            rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new ViewAim(new Rotation(amount6, 40.0F), 8.0F), CruxMacroFeature.INSTANCE.resolveRotationOptions(0.5), false, 4, null);
            return true;
        } else {
            if (enabled) {
                this.logTarget();
            }
            return false;
        }
    }

    private List resolveItems() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return CollectionsKt.emptyList();
        } else {
            LocalPlayer player2 = player;
            Vec3 vec = player2.position();
            double value = 10.0;
            AABB bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
            return SequencesKt.toList(SequencesKt.filter(SequencesKt.filter(SequencesKt.filter(sequence, CruxShyLookAwayPhase.Holder.INSTANCE), new CruxShyLookAwayPhase.PositionEntry(vec, value)), ((kotlin.jvm.functions.Function1) entity -> CruxShyLookAwayPhase.matchesEntity((Entity) entity))));
        }
    }

    private float resolveFactor(List list) {
        float yaw = Rotation.COMPANION.getRotationSecondary().getYaw();
        Iterable iterable = RangesKt.step(RangesKt.until(0, 360), 10);
        Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        Iterator it = iterable.iterator();
        while (it.hasNext()) {
            int idx = ((IntIterator) it).nextInt();
            list2.add((float) idx - 180.0F);
        }
        Iterable iterable2 = (List) list2;
        Comparator entryComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            float cmpFloatVal = ((Number) _cmpA1).floatValue();
            Comparable cmpComparable = CruxShyLookAwayPhase.resolveFactor(CruxShyLookAwayPhase.INSTANCE, cmpFloatVal, (list));
            cmpFloatVal = ((Number) _cmpB1).floatValue();
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(cmpComparable2, CruxShyLookAwayPhase.resolveFactor(CruxShyLookAwayPhase.INSTANCE, cmpFloatVal, (list)));
        });
        Float amount = (Float) CollectionsKt.maxWithOrNull(iterable2, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
            int cmpIdx = (entryComparator).compare(_cmpA2, _cmpB2);
            int cmpIdx2;
            if (cmpIdx != 0) {
                cmpIdx2 = cmpIdx;
            } else {
                float cmpFloatVal2 = ((Number) _cmpB2).floatValue();
                Comparable cmpComparable3 = Math.abs(Rotation.COMPANION.resolveFactorAlt(cmpFloatVal2 - (yaw)));
                cmpFloatVal2 = ((Number) _cmpA2).floatValue();
                Comparable cmpComparable22 = cmpComparable3;
                cmpIdx2 = ComparisonsKt.compareValues(cmpComparable22, Math.abs(Rotation.COMPANION.resolveFactorAlt(cmpFloatVal2 - (yaw))));
            }
            return cmpIdx2;
        }));
        return amount != null ? amount : Rotation.COMPANION.resolveFactorAlt(yaw + 180.0F);
    }

    private float resolveFactor(float floatVal, List list) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return 180.0F;
        } else {
            LocalPlayer player2 = player;
            Iterator it = list.iterator();
            Float amount;
            if (!it.hasNext()) {
                amount = null;
            } else {
                Vec3 vec = (Vec3) it.next();
                float amount2 = Math.abs(Rotation.COMPANION.resolveFactorAlt(floatVal - Rotation.COMPANION.resolveRotationSecondary(vec, player2.getEyePosition()).getYaw()));
                while (it.hasNext()) {
                    Vec3 vec2 = (Vec3) it.next();
                    float amount3 = Math.abs(Rotation.COMPANION.resolveFactorAlt(floatVal - Rotation.COMPANION.resolveRotationSecondary(vec2, player2.getEyePosition()).getYaw()));
                    amount2 = Math.min(amount2, amount3);
                }
                amount = amount2;
            }
            return amount != null ? amount : 180.0F;
        }
    }

    private void logTarget() {
        NebulaChatLogger.logText(CruxMacroFeature.INSTANCE.getMacroName(), "Shy calmed down");
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
        factor = null;
        enabled = false;
        count = 0;
    }

    @Override
    public void resetBehavior() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
        factor = null;
        enabled = false;
        count = 0;
    }













    public static final CharSequence resolveCharSequence(Entity entity) {
        return NebulaRuntime.parseTextSecondary(entity.getName().getString());
    }

    public static final boolean matchesEntity(Entity entity) {
        return itemSet.contains(StringsKt.trim(NebulaRuntime.parseTextSecondary(entity.getName().getString())).toString());
    }

    public static final float resolveFactor(CruxShyLookAwayPhase cruxShyLookAwayPhase, float floatVal, List list) {
        return cruxShyLookAwayPhase.resolveFactor(floatVal, list);
    }

    static {
        String[] strs = new String[] { "Don't look at me!", "Look away!", "Eek!", "I'm ugly! :(" };
        itemSet = SetsKt.setOf(strs);
    }



    public static final class Holder implements Function1 {

        public static final CruxShyLookAwayPhase.Holder INSTANCE = new CruxShyLookAwayPhase.Holder();

        public final Boolean resolveActive(Object obj) {
            return obj instanceof Entity;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(obj);
        }
    }



    public static final class PositionEntry implements Function1 {

        public final Vec3 position;

        public final double distance;

        public PositionEntry(Vec3 position2, double distance2) {
            this.position = position2;
            this.distance = distance2;
        }

        public final Boolean resolveActive(Entity entity) {
            return entity.position().distanceTo(this.position) < this.distance;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive((Entity) obj);
        }
    }
}
