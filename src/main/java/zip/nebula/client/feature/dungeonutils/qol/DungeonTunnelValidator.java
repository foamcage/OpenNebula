package zip.nebula.client.feature.dungeonutils.qol;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.rotation.core.Rotation;

import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.dungeonutils.secret.DungeonBreakerDungeonNode;
public final class DungeonTunnelValidator {

    public final int count;

    public final int secondaryCount;

    public final List items;

    public final Vec3 position;

    public final float factor;

    public final int altCount;


    public final int getSecondaryCount() {
        return this.secondaryCount;
    }

    public final int getCount() {
        return this.count;
    }

    public final boolean canHandlePosition(Vec3 vec) {
        return this.resolvePosition(vec) <= 0.2;
    }

    public DungeonTunnelValidator(DungeonBreakerDungeonNode dungeonBreakerDungeonNode) {
        this.altCount = dungeonBreakerDungeonNode.getPos().getY();
        if (dungeonBreakerDungeonNode.getBlocks().isEmpty()) {
            String str = "Tunnel needs at least one selected block.";
            throw new IllegalArgumentException(str.toString());
        } else {
            Iterable blocks = dungeonBreakerDungeonNode.getBlocks();
            boolean flag = false;
            boolean matched;
            if (blocks instanceof Collection && ((Collection) blocks).isEmpty()) {
                matched = true;
            } else {
                Iterator it = blocks.iterator();
                matched = true;
                while (it.hasNext()) {
                    Object obj = it.next();
                    BlockPos pos = (BlockPos) obj;
                    if (pos.getY() != this.altCount && pos.getY() != this.altCount + 1) {
                        matched = false;
                        break;
                    }
                }
            }
            if (!matched) {
                flag = false;
                String text = "Tunnel blocks must be at the node's feet or head height.";
                throw new IllegalArgumentException(text.toString());
            } else {
                Iterable blocks2 = dungeonBreakerDungeonNode.getBlocks();
                if (blocks2 instanceof Collection && ((Collection) blocks2).isEmpty()) {
                    matched = true;
                } else {
                    label354: {
                        for (Object item : blocks2) {
                            BlockPos pos2 = (BlockPos) item;
                            if (pos2.getZ() != dungeonBreakerDungeonNode.getPos().getZ()) {
                                matched = false;
                                break label354;
                            }
                        }
                        matched = true;
                    }
                }
                label287: {
                    if (matched) {
                        Iterable blocks3 = dungeonBreakerDungeonNode.getBlocks();
                        if (blocks3 instanceof Collection && ((Collection) blocks3).isEmpty()) {
                            matched = false;
                        } else {
                            label355: {
                                for (Object item2 : blocks3) {
                                    BlockPos pos3 = (BlockPos) item2;
                                    if (pos3.getX() != dungeonBreakerDungeonNode.getPos().getX()) {
                                        matched = true;
                                        break label355;
                                    }
                                }
                                matched = false;
                            }
                        }
                        if (matched) {
                            matched = true;
                            break label287;
                        }
                    }
                    matched = false;
                }
                boolean matched2 = matched;
                Iterable blocks4 = dungeonBreakerDungeonNode.getBlocks();
                int idx = 0;
                if (blocks4 instanceof Collection && ((Collection) blocks4).isEmpty()) {
                    matched = true;
                } else {
                    label356: {
                        for (Object item3 : blocks4) {
                            BlockPos pos4 = (BlockPos) item3;
                            if (pos4.getX() != dungeonBreakerDungeonNode.getPos().getX()) {
                                matched = false;
                                break label356;
                            }
                        }
                        matched = true;
                    }
                }
                label255: {
                    if (matched) {
                        Iterable blocks5 = dungeonBreakerDungeonNode.getBlocks();
                        idx = 0;
                        if (blocks5 instanceof Collection && ((Collection) blocks5).isEmpty()) {
                            matched = false;
                        } else {
                            label357: {
                                for (Object item4 : blocks5) {
                                    BlockPos pos5 = (BlockPos) item4;
                                    if (pos5.getZ() != dungeonBreakerDungeonNode.getPos().getZ()) {
                                        matched = true;
                                        break label357;
                                    }
                                }
                                matched = false;
                            }
                        }
                        if (matched) {
                            matched = true;
                            break label255;
                        }
                    }
                    matched = false;
                }
                flag = matched;
                if (!matched2 && !flag) {
                    idx = 0;
                    String text2 = "Tunnel blocks must form a straight, one-block-wide line in front of the node.";
                    throw new IllegalArgumentException(text2.toString());
                } else {
                    Iterable blocks6 = dungeonBreakerDungeonNode.getBlocks();
                    Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(blocks6, 10));
                    int index = 0;
                    for (Object item5 : blocks6) {
                        BlockPos pos6 = (BlockPos) item5;
                        list.add(matched2 ? pos6.getX() - dungeonBreakerDungeonNode.getPos().getX() : pos6.getZ() - dungeonBreakerDungeonNode.getPos().getZ());
                    }
                    List list2 = (List) list;
                    Iterable iterable = list2;
                    if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                        matched = true;
                    } else {
                        label359: {
                            for (Object item6 : iterable) {
                                index = ((Number) item6).intValue();
                                if (index <= 0) {
                                    matched = false;
                                    break label359;
                                }
                            }
                            matched = true;
                        }
                    }
                    label212: {
                        if (!matched) {
                            Iterable iterable2 = list2;
                            if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                                matched = true;
                            } else {
                                label360: {
                                    for (Object item7 : iterable2) {
                                        index = ((Number) item7).intValue();
                                        if (index >= 0) {
                                            matched = false;
                                            break label360;
                                        }
                                    }
                                    matched = true;
                                }
                            }
                            if (!matched) {
                                matched = false;
                                break label212;
                            }
                        }
                        matched = true;
                    }
                    if (!matched) {
                        String text3 = "Tunnel blocks must all be on the same side of the node.";
                        throw new IllegalArgumentException(text3.toString());
                    } else {
                        idx = ((Number) CollectionsKt.first(list2)).intValue() > 0 ? 1 : -1;
                        this.count = matched2 ? idx : 0;
                        this.secondaryCount = flag ? idx : 0;
                        this.factor = this.count > 0 ? -90.0F : (this.count < 0 ? 90.0F : (this.secondaryCount < 0 ? 180.0F : 0.0F));
                        Iterable iterable3 = CollectionsKt.distinct(dungeonBreakerDungeonNode.getBlocks());
                        Comparator secondaryEntryComparator = ((java.util.Comparator) (first, second) -> DungeonTunnelValidator.compareSecondaryEntryEntries(this, first, second));
                        this.items = CollectionsKt.sortedWith(iterable3, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            int cmpIdx = (secondaryEntryComparator).compare(_cmpA1, _cmpB1);
            int cmpIdx2;
            if (cmpIdx != 0) {
                cmpIdx2 = cmpIdx;
            } else {
                BlockPos cmpPos = (BlockPos) _cmpB1;
                Comparable cmpY = cmpPos.getY();
                cmpPos = (BlockPos) _cmpA1;
                Comparable cmpComparable = cmpY;
                cmpIdx2 = ComparisonsKt.compareValues(cmpComparable, cmpPos.getY());
            }
            return cmpIdx2;
        }));
                        BlockPos pos7 = (BlockPos) CollectionsKt.last(this.items);
                        this.position = new Vec3((double) pos7.getX() + 0.5, (double) this.altCount, (double) pos7.getZ() + 0.5);
                    }
                }
            }
        }
    }

    public final List getItems() {
        return this.items;
    }

    public final double resolvePosition(Vec3 vec) {
        return (this.position.x - vec.x) * (double) this.count + (this.position.z - vec.z) * (double) this.secondaryCount;
    }

    public final Rotation resolveFactor(double doubleVal) {
        return new Rotation(this.factor, (float) Math.toDegrees(Math.atan2(doubleVal - 1.0, 1.0)));
    }


   public static int compareSecondaryEntryEntries(DungeonTunnelValidator capTarget, Object obj, Object obj2) {
      BlockPos pos = (BlockPos) obj;
            Comparable comparable = pos.getX() * capTarget.getCount() + pos.getZ() * capTarget.getSecondaryCount();
            pos = (BlockPos) obj2;
            Comparable comparable2 = comparable;
            return ComparisonsKt.compareValues(comparable2, pos.getX() * capTarget.getCount() + pos.getZ() * capTarget.getSecondaryCount());
   }
}
