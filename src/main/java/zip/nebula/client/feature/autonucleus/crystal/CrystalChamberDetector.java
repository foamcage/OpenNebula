package zip.nebula.client.feature.autonucleus.crystal;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.util.player.MinecraftAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
public final class CrystalChamberDetector {

    public static final CrystalChamberDetector INSTANCE = new CrystalChamberDetector();

    public final CrystalChamberDetector.ChamberBox findNearestChamber(BlockPos pos, int idx) {
        Set set = null;
        Set set2 = null;
        boolean flag = false;
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return null;
        } else {
            ClientLevel level2 = level;
            BlockPos pos2 = pos.offset(-idx, -idx, -idx);
            BlockPos pos3 = pos.offset(idx, idx, idx);
            HashSet set3 = new HashSet();
            int index = pos2.getX() >> 4;
            int index2 = pos3.getX() >> 4;
            for (; index <= index2; index++) {
                    int index3 = pos2.getZ() >> 4;
                    int index4 = pos3.getZ() >> 4;
                    for (; index3 <= index4; index3++) {
                            if (level2.hasChunk(index, index3)) {
                                LevelChunk chunk = level2.getChunk(index, index3);
                                LevelChunkSection[] sections = chunk.getSections();
                                int index5 = 0;
                                for (int i = sections.length; index5 < i; index5++) {
                                    LevelChunkSection levelChunkSection = sections[index5];
                                    LevelChunkSection levelChunkSection2 = levelChunkSection;
                                    int index6 = chunk.getMinY() + index5 * 16;
                                    if (index6 <= pos3.getY() && index6 + 15 >= pos2.getY() && !levelChunkSection.hasOnlyAir() && levelChunkSection.maybeHas(((java.util.function.Predicate) blockState -> CrystalChamberDetector.isBarrierBlockState((BlockState) blockState)))) {
                                        int index7 = Math.max(pos2.getX(), index << 4);
                                        int index8 = Math.min(pos3.getX(), (index << 4) + 15);
                                        for (; index7 <= index8; index7++) {
                                                int index9 = Math.max(pos2.getY(), index6);
                                                int index10 = Math.min(pos3.getY(), index6 + 15);
                                                for (; index9 <= index10; index9++) {
                                                        int index11 = Math.max(pos2.getZ(), index3 << 4);
                                                        int index12 = Math.min(pos3.getZ(), (index3 << 4) + 15);
                                                        for (; index11 <= index12; index11++) {
                                                                if (levelChunkSection2.getBlockState(index7 & 15, index9 & 15, index11 & 15).is(Blocks.BARRIER)) {
                                                                    set3.add(new BlockPos(index7, index9, index11));
                                                                }
                                                                                                                        }
                                                                                                        }
                                        }
                                    }
                                }
                            }
                    }
            }
            Iterable iterable = this.groupConnectedBarriers(set3);
            int index13 = 0;
            Collection list = new ArrayList();
            for (Object item : iterable) {
                Set set4 = (Set) item;
                if (INSTANCE.hasMinimumFootprint(set4)) {
                    list.add(item);
                }
            }
            iterable = (List) list;
            index13 = 0;
            Iterator it = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            Set cmpSet = (Set) _cmpA1;
            Iterator cmpIt = cmpSet.iterator();
            if (!cmpIt.hasNext()) {
                throw new NoSuchElementException();
            } else {
                BlockPos cmpPos = (BlockPos) cmpIt.next();
                double cmpDoubleVal = cmpPos.distSqr((pos));
                while (cmpIt.hasNext()) {
                    BlockPos cmpPos2 = (BlockPos) cmpIt.next();
                    double cmpDoubleVal2 = cmpPos2.distSqr((pos));
                    cmpDoubleVal = Math.min(cmpDoubleVal, cmpDoubleVal2);
                }
                Comparable cmpComparable = cmpDoubleVal;
                cmpSet = (Set) _cmpB1;
                Comparable cmpComparable2 = cmpComparable;
                cmpIt = cmpSet.iterator();
                if (!cmpIt.hasNext()) {
                    throw new NoSuchElementException();
                } else {
                    cmpPos = (BlockPos) cmpIt.next();
                    cmpDoubleVal = cmpPos.distSqr((pos));
                    while (cmpIt.hasNext()) {
                        BlockPos cmpPos3 = (BlockPos) cmpIt.next();
                        double cmpDoubleVal3 = cmpPos3.distSqr((pos));
                        cmpDoubleVal = Math.min(cmpDoubleVal, cmpDoubleVal3);
                    }
                    return ComparisonsKt.compareValues(cmpComparable2, cmpDoubleVal);
                }
            }
        })).iterator();
            set = null;
            while (it.hasNext()) {
                label199: {
                    Set set5 = (Set) it.next();
                    set2 = INSTANCE.expandBarrierCluster(set5);
                    if (set2.size() >= 1000) {
                        Iterable iterable2 = set2;
                        Iterator it2 = iterable2.iterator();
                        if (!it2.hasNext()) {
                            throw new NoSuchElementException();
                        }
                        BlockPos pos4 = (BlockPos) it2.next();
                        int index14 = 0;
                        Comparable x = pos4.getX();
                        while (it2.hasNext()) {
                            BlockPos pos5 = (BlockPos) it2.next();
                            Comparable x2 = pos5.getX();
                            if (x.compareTo(x2) > 0) {
                                x = x2;
                            }
                        }
                        int index15 = ((Number) x).intValue() - 1;
                        iterable2 = set2;
                        int index16 = index15;
                        it2 = iterable2.iterator();
                        if (!it2.hasNext()) {
                            throw new NoSuchElementException();
                        }
                        pos4 = (BlockPos) it2.next();
                        index14 = 0;
                        int z = pos4.getZ();
                        while (it2.hasNext()) {
                            BlockPos pos6 = (BlockPos) it2.next();
                            index14 = pos6.getZ();
                            if (z > index14) {
                                z = index14;
                            }
                        }
                        int index17 = z - 1;
                        iterable2 = set2;
                        int index18 = index17;
                        it2 = iterable2.iterator();
                        if (!it2.hasNext()) {
                            throw new NoSuchElementException();
                        }
                        pos4 = (BlockPos) it2.next();
                        int index19 = 0;
                        int x3 = pos4.getX();
                        while (it2.hasNext()) {
                            BlockPos pos7 = (BlockPos) it2.next();
                            index19 = pos7.getX();
                            if (x3 < index19) {
                                x3 = index19;
                            }
                        }
                        int index20 = x3 + 1;
                        iterable2 = set2;
                        int index21 = index20;
                        it2 = iterable2.iterator();
                        if (!it2.hasNext()) {
                            throw new NoSuchElementException();
                        }
                        pos4 = (BlockPos) it2.next();
                        int index22 = 0;
                        int z2 = pos4.getZ();
                        while (it2.hasNext()) {
                            BlockPos pos8 = (BlockPos) it2.next();
                            index22 = pos8.getZ();
                            if (z2 < index22) {
                                z2 = index22;
                            }
                        }
                        if (level2.hasChunksAt(index16, index18, index21, z2 + 1)) {
                            flag = true;
                            break label199;
                        }
                    }
                    flag = false;
                }
                Set set6 = flag ? ((set2)) : null;
                if (set6 != null) {
                    set = set6;
                    break;
                }
            }
            if (set == null) {
                return null;
            } else {
                Set set7 = set;
                iterable = set7;
                index13 = 0;
                for (Object item2 : iterable) {
                    BlockPos pos9 = (BlockPos) item2;
                    int x4 = pos9.getX();
                    index13 += x4;
                }
                int index23 = index13 / set7.size();
                iterable = set7;
                int index24 = index23;
                index13 = 0;
                for (Object item3 : iterable) {
                    BlockPos pos10 = (BlockPos) item3;
                    int y = pos10.getY();
                    index13 += y;
                }
                int index25 = index13 / set7.size();
                iterable = set7;
                int index26 = index25;
                index13 = 0;
                for (Object item4 : iterable) {
                    BlockPos pos11 = (BlockPos) item4;
                    int z3 = pos11.getZ();
                    index13 += z3;
                }
                int index27 = index13 / set7.size();
                BlockPos pos12 = new BlockPos(index24, index26, index27);
                iterable = set7;
                Iterator it3 = iterable.iterator();
                if (!it3.hasNext()) {
                    throw new NoSuchElementException();
                } else {
                    BlockPos pos13 = (BlockPos) it3.next();
                    int y2 = pos13.getY();
                    while (it3.hasNext()) {
                        BlockPos pos14 = (BlockPos) it3.next();
                        int y3 = pos14.getY();
                        if (y2 < y3) {
                            y2 = y3;
                        }
                    }
                    return new CrystalChamberDetector.ChamberBox(pos12, y2, set7);
                }
            }
        }
    }

    private Set expandBarrierCluster(Set set) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return set;
        } else {
            ClientLevel level2 = level;
            return this.floodFillBarriers(set, 3000, ((kotlin.jvm.functions.Function1) pos -> CrystalChamberDetector.isBarrierAt(level2, (BlockPos) pos)));
        }
    }

    private List groupConnectedBarriers(Set set) {
        Set set2 = CollectionsKt.toMutableSet(set);
        ArrayList list = new ArrayList();
        while (!set2.isEmpty()) {
            Set set3 = this.floodFillBarriers(SetsKt.setOf(CollectionsKt.first(set2)), Integer.MAX_VALUE, ((kotlin.jvm.functions.Function1) pos -> CrystalChamberDetector.containsPosition(set2, (BlockPos) pos)));
            set2.removeAll(set3);
            list.add(set3);
        }
        return list;
    }

    private Set floodFillBarriers(Set set, int idx, Function1 callback) {
        HashSet set2 = CollectionsKt.toHashSet(set);
        ArrayDeque arrayDeque = new ArrayDeque(set);
        while (!arrayDeque.isEmpty() && set2.size() < idx) {
            BlockPos pos = (BlockPos) arrayDeque.removeFirst();
            Iterable iterable = BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1));
            for (Object item : iterable) {
                BlockPos pos2 = (BlockPos) item;
                if (!set2.contains(pos2) && (Boolean) callback.invoke(pos2)) {
                    BlockPos pos3 = pos2.immutable();
                    set2.add(pos3);
                    arrayDeque.add(pos3);
                }
            }
        }
        return set2;
    }

    private boolean hasMinimumFootprint(Set set) {
        Iterator it = set.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        } else {
            BlockPos pos = (BlockPos) it.next();
            int idx = 0;
            int x = pos.getX();
            while (it.hasNext()) {
                BlockPos pos2 = (BlockPos) it.next();
                idx = pos2.getX();
                if (x < idx) {
                    x = idx;
                }
            }
            Iterable iterable = set;
            it = iterable.iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            } else {
                pos = (BlockPos) it.next();
                int index = 0;
                int x2 = pos.getX();
                while (it.hasNext()) {
                    BlockPos pos3 = (BlockPos) it.next();
                    index = pos3.getX();
                    if (x2 > index) {
                        x2 = index;
                    }
                }
                if (x - x2 >= 2) {
                    it = set.iterator();
                    if (!it.hasNext()) {
                        throw new NoSuchElementException();
                    }
                    pos = (BlockPos) it.next();
                    int index2 = 0;
                    int z = pos.getZ();
                    while (it.hasNext()) {
                        BlockPos pos4 = (BlockPos) it.next();
                        index2 = pos4.getZ();
                        if (z < index2) {
                            z = index2;
                        }
                    }
                    iterable = set;
                    it = iterable.iterator();
                    if (!it.hasNext()) {
                        throw new NoSuchElementException();
                    }
                    pos = (BlockPos) it.next();
                    int index3 = 0;
                    int z2 = pos.getZ();
                    while (it.hasNext()) {
                        BlockPos pos5 = (BlockPos) it.next();
                        index3 = pos5.getZ();
                        if (z2 > index3) {
                            z2 = index3;
                        }
                    }
                    if (z - z2 >= 2) {
                        return true;
                    }
                }
                return false;
            }
        }
    }

    public static final boolean isBarrierBlockState(BlockState blockState) {
        return blockState.is(Blocks.BARRIER);
    }

    public static final boolean isBarrierAt(ClientLevel level, BlockPos pos) {
        return level.getBlockState(pos).is(Blocks.BARRIER);
    }

    public static final boolean containsPosition(Set set, BlockPos pos) {
        return set.contains(pos);
    }


    public static final class ChamberBox {

        public final BlockPos crystal;

        public final int top;

        public final Set barriers;

        public final BlockPos roofCenter;

        public final AABB bounds;


        public ChamberBox(BlockPos crystal2, int top2, Set barriers2) {
            this.crystal = crystal2;
            this.top = top2;
            this.barriers = barriers2;
            this.roofCenter = new BlockPos(this.crystal.getX(), this.top + 1, this.crystal.getZ());
            Iterable barriers3 = this.barriers;
            Iterator it = barriers3.iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            } else {
                BlockPos pos = (BlockPos) it.next();
                int idx = 0;
                int x = pos.getX();
                while (it.hasNext()) {
                    BlockPos pos2 = (BlockPos) it.next();
                    idx = pos2.getX();
                    if (x > idx) {
                        x = idx;
                    }
                }
                double value = (double) x;
                barriers3 = this.barriers;
                double value2 = value;
                it = barriers3.iterator();
                if (!it.hasNext()) {
                    throw new NoSuchElementException();
                } else {
                    pos = (BlockPos) it.next();
                    int index = 0;
                    int y = pos.getY();
                    while (it.hasNext()) {
                        BlockPos pos3 = (BlockPos) it.next();
                        index = pos3.getY();
                        if (y > index) {
                            y = index;
                        }
                    }
                    double value3 = (double) y;
                    barriers3 = this.barriers;
                    double value4 = value3;
                    it = barriers3.iterator();
                    if (!it.hasNext()) {
                        throw new NoSuchElementException();
                    } else {
                        pos = (BlockPos) it.next();
                        int index2 = 0;
                        int z = pos.getZ();
                        while (it.hasNext()) {
                            BlockPos pos4 = (BlockPos) it.next();
                            index2 = pos4.getZ();
                            if (z > index2) {
                                z = index2;
                            }
                        }
                        double value5 = (double) z;
                        barriers3 = this.barriers;
                        double value6 = value5;
                        it = barriers3.iterator();
                        if (!it.hasNext()) {
                            throw new NoSuchElementException();
                        } else {
                            pos = (BlockPos) it.next();
                            int index3 = 0;
                            int x2 = pos.getX();
                            while (it.hasNext()) {
                                BlockPos pos5 = (BlockPos) it.next();
                                index3 = pos5.getX();
                                if (x2 < index3) {
                                    x2 = index3;
                                }
                            }
                            double value7 = (double) x2 + 1.0;
                            barriers3 = this.barriers;
                            double value8 = value7;
                            it = barriers3.iterator();
                            if (!it.hasNext()) {
                                throw new NoSuchElementException();
                            } else {
                                pos = (BlockPos) it.next();
                                int index4 = 0;
                                int y2 = pos.getY();
                                while (it.hasNext()) {
                                    BlockPos pos6 = (BlockPos) it.next();
                                    index4 = pos6.getY();
                                    if (y2 < index4) {
                                        y2 = index4;
                                    }
                                }
                                double value9 = (double) y2 + 1.0;
                                barriers3 = this.barriers;
                                double value10 = value9;
                                it = barriers3.iterator();
                                if (!it.hasNext()) {
                                    throw new NoSuchElementException();
                                } else {
                                    pos = (BlockPos) it.next();
                                    int index5 = 0;
                                    int z2 = pos.getZ();
                                    while (it.hasNext()) {
                                        BlockPos pos7 = (BlockPos) it.next();
                                        index5 = pos7.getZ();
                                        if (z2 < index5) {
                                            z2 = index5;
                                        }
                                    }
                                    double value11 = (double) z2 + 1.0;
                                    this.bounds = new AABB(value2, value4, value6, value8, value10, value11);
                                }
                            }
                        }
                    }
                }
            }
        }

        public final BlockPos getCrystal() {
            return this.crystal;
        }

        public final int getTop() {
            return this.top;
        }

        public final Set getBarriers() {
            return this.barriers;
        }

        public final BlockPos getRoofCenter() {
            return this.roofCenter;
        }

        public final AABB getBounds() {
            return this.bounds;
        }

        @Override
        public String toString() {
            Set barriers2 = this.barriers;
            int top2 = this.top;
            BlockPos crystal2 = this.crystal;
            return "Box(crystal=" + crystal2 + ", top=" + top2 + ", barriers=" + barriers2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.crystal.hashCode();
            idx = idx * 31 + Integer.hashCode(this.top);
            return idx * 31 + this.barriers.hashCode();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof CrystalChamberDetector.ChamberBox)) {
                return false;
            } else {
                CrystalChamberDetector.ChamberBox chamberBox = (CrystalChamberDetector.ChamberBox) other;
                if (!Objects.equals(this.crystal, chamberBox.crystal)) {
                    return false;
                } else {
                    return !(this.top != chamberBox.top) && (Objects.equals(this.barriers, chamberBox.barriers));
                }
            }
        }
    }
}
