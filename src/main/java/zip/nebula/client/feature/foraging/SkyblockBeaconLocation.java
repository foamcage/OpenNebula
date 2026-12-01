package zip.nebula.client.feature.foraging;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.util.world.WorldUtils;
public enum SkyblockBeaconLocation {

    MOONGLADE("Moonglade Beacon", SkyBlockProfileTracker.Stage.GALATEA, new BlockPos(-688, 128, 65)), TORRHUS("Torrhus Beacon", SkyBlockProfileTracker.Stage.TORRHUS_CANYON, new BlockPos(-595, 124, 205));

    public static final SkyblockBeaconLocation.CompanionHandler Companion = new SkyblockBeaconLocation.CompanionHandler(null);

    public final String label;

    public final SkyBlockProfileTracker.Stage context;

    public final BlockPos blockPos;

    public static final String READY = "AVAILABLE";

    public static final Regex COOLDOWN_PATTERN = new Regex("Cooldown: (.+)");

    public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    public final String getLabel() {
        return this.label;
    }

    public static final boolean matchesBlockPos(BlockPos pos) {
        return Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.BEACON);
    }

    public final BlockPos getBlockPos() {
        Sequence sequence = SequencesKt.map(SequencesKt.filter(CollectionsKt.asSequence(BlockPos.betweenClosed(this.blockPos.offset(-8, -8, -8), this.blockPos.offset(8, 8, 8))), ((kotlin.jvm.functions.Function1) pos -> SkyblockBeaconLocation.matchesBlockPos((BlockPos) pos))), ((kotlin.jvm.functions.Function1) objVal -> ((BlockPos) objVal).immutable()));
        Iterator it = sequence.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item = it.next();
            if (!it.hasNext()) {
                obj = item;
            } else {
                BlockPos pos2 = (BlockPos) item;
                double distSq = pos2.distSqr(this.blockPos);
                do {
                    Object item2 = it.next();
                    BlockPos pos3 = (BlockPos) item2;
                    double distSq2 = pos3.distSqr(this.blockPos);
                    if (Double.compare(distSq, distSq2) > 0) {
                        item = item2;
                        distSq = distSq2;
                    }
                } while (it.hasNext());
                obj = item;
            }
        }
        return (BlockPos) obj;
    }


    private SkyblockBeaconLocation(String label2, SkyBlockProfileTracker.Stage context2, BlockPos blockPos2) {
        this.label = label2;
        this.context = context2;
        this.blockPos = blockPos2;
    }

    public final String getLabelAlt() {
        String str = null;
        List items = this.getItems();
        String text;
        if (items != null) {
            Iterator it = items.iterator();
            text = null;
            while (it.hasNext()) {
                label32: {
                    String text2 = (String) it.next();
                    MatchResult match = COOLDOWN_PATTERN.matchEntire(StringsKt.trim(text2).toString());
                    if (match != null) {
                        items = match.getGroupValues();
                        if (items != null) {
                            String text3 = (String) items.get(1);
                            if (text3 != null) {
                                str = StringsKt.trim(text3).toString();
                                break label32;
                            }
                        }
                    }
                    str = null;
                }
                String text4 = str;
                if (text4 != null) {
                    text = text4;
                    break;
                }
            }
        } else {
            text = null;
        }
        return text;
    }

    public static EnumEntries getEntries() {
        return ENTRIES;
    }

    public final SkyBlockProfileTracker.Stage getContext() {
        return this.context;
    }

    public final BlockPos getBlockPosAlt() {
        return this.blockPos;
    }

    public final List getItems() {
        List strippedLines = TabListManager.INSTANCE.getStrippedLines();
        int idx = 0;
        Iterator it = strippedLines.iterator();
        int index;
        index = -1;
        while (it.hasNext()) {
            Object obj = it.next();
            String str = (String) obj;
            if (StringsKt.trim(str).toString().startsWith(this.label + ":")) {
                index = idx;
                break;
            }
            idx++;
        }
        int index2 = index;
        if (index2 == -1) {
            return null;
        } else {
            Iterable iterable = CollectionsKt.drop(strippedLines, index2 + 1);
            ArrayList list = new ArrayList();
            for (Object item : iterable) {
                String text = (String) item;
                if (StringsKt.isBlank(text) || !text.startsWith(" ")) {
                    break;
                }
                list.add(item);
            }
            return list;
        }
    }


    public static final class CompanionHandler {

        public final SkyblockBeaconLocation getSkyblockBeaconLocation() {
            Iterable entries = SkyblockBeaconLocation.getEntries();
            Iterator it = entries.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                    Object item = it.next();
                    SkyblockBeaconLocation skyblockBeaconLocation = (SkyblockBeaconLocation) item;
                    if (skyblockBeaconLocation.getContext() != SkyBlockProfileTracker.INSTANCE.getEntry()) {
                        continue;
                    }
                    obj = item;
                    break;
                }
            return (SkyblockBeaconLocation) obj;
        }

        public CompanionHandler(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public CompanionHandler() {
        }
    }
}
