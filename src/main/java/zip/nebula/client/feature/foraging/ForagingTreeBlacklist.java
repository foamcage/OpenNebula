package zip.nebula.client.feature.foraging;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.StringCompanionObject;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.module.skills.ForagingModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.io.BlockPosSerializer;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.BlockCentroidUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
@Command(name = "nebula foraging blacklist")
public final class ForagingTreeBlacklist {

    public static final ForagingTreeBlacklist INSTANCE = new ForagingTreeBlacklist();

    public static final KSerializer kSerializer = BuiltinSerializersKt.MapSerializer(BuiltinSerializersKt.serializer(StringCompanionObject.INSTANCE), BuiltinSerializersKt.ListSerializer(BlockPosSerializer.INSTANCE));

    public static final Map lookupMap = new LinkedHashMap();

    public static boolean enabled;

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "render")
    public final void executeRender() {
        this.applyEnabled(!enabled);
        if (enabled) {
            NebulaChatLogger.processTextInternal("Showing blacklisted trees until you change worlds.");
        } else {
            NebulaChatLogger.processTextInternal("Hiding blacklisted trees.");
        }
    }

    public static final boolean matchesFunction(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    private List resolveItemsForFigOption(ForagingTreeBlacklist.FigOption figOption) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != figOption.getFigOption()) {
            NebulaChatLogger.processTextPrimary(figOption.name() + " trees only grow on " + figOption.getFigOption().getSecondaryText() + "!");
            return null;
        } else {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                BlockPos pos = player.blockPosition();
                if (pos != null) {
                    BlockPos pos2 = pos;
                    Iterable iterable = BlockPos.betweenClosed(pos2.offset(-5, -5, -5), pos2.offset(5, 5, 5));
                    Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                    for (Object item : iterable) {
                        BlockPos pos3 = (BlockPos) item;
                        list.add(pos3.immutable());
                    }
                    iterable = (List) list;
                    list = new ArrayList();
                    for (Object item2 : iterable) {
                        BlockPos pos4 = (BlockPos) item2;
                        if (pos4.distSqr(pos2) <= 25.0 && figOption.getForagingBlock().matchesState(WorldUtils.getBlockStateOrCached(pos4))) {
                            list.add(item2);
                        }
                    }
                    iterable = (List) list;
                    Iterator it = iterable.iterator();
                    Object obj;
                    if (!it.hasNext()) {
                        obj = null;
                    } else {
                        Object item3 = it.next();
                        if (!it.hasNext()) {
                            obj = item3;
                        } else {
                            BlockPos pos5 = (BlockPos) item3;
                            double distSq = pos5.distSqr(pos2);
                            do {
                                Object item4 = it.next();
                                BlockPos pos6 = (BlockPos) item4;
                                double distSq2 = pos6.distSqr(pos2);
                                if (Double.compare(distSq, distSq2) > 0) {
                                    item3 = item4;
                                    distSq = distSq2;
                                }
                            } while (it.hasNext());
                            obj = item3;
                        }
                    }
                    BlockPos pos7 = (BlockPos) obj;
                    if (pos7 == null) {
                        NebulaChatLogger.processTextPrimary("Stand next to a " + figOption.name() + " tree first!");
                        return null;
                    }
                    return TreeLogClusterScanner.INSTANCE.resolveItemsForBlockPos(pos7, figOption.getForagingBlock(), false, false, 500);
                }
            }
            return null;
        }
    }

    public static final boolean matchesItems(List list, BlockPos pos) {
        Iterable iterable = list;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            for (Object item : iterable) {
                BlockPos pos2 = (BlockPos) item;
                if (pos2.distSqr(pos) <= 25.0) {
                    return true;
                }
            }
            flag = false;
        }
        return flag;
    }

    private void updateState() {
        File parentFile = this.getFile().getParentFile();
        if (parentFile != null) {
            parentFile.mkdirs();
        }
        Object obj;
        try {
            obj = this;
            KotlinStdlib.writeText(((ForagingTreeBlacklist) obj).getFile(), NebulaRuntime.getJSON().encodeToString(kSerializer, lookupMap), null, 2);
            obj = KotlinResultUtils.of(Unit.INSTANCE);
        } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
        Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
        if (ex != null) {
            obj = ex;
            NebulaChatLogger.processTextPrimary("Couldn't save the tree blacklist: " + ((Throwable) obj).getMessage());
        }
    }

    private void applyEnabled(boolean flag) {
        if (flag != enabled) {
            enabled = flag;
            if (flag) {
                ClientEventBus.processPayloadPrimary(this);
            } else {
                ClientEventBus.processPayload(this);
            }
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "add")
    public final void executeAdd(@Arg("type") ForagingTreeBlacklist.FigOption figOption) {
        List list = this.resolveItemsForFigOption(figOption);
        if (list != null) {
            List list2 = list;
            if (this.canHandleForagingBlock(figOption.getForagingBlock(), list2)) {
                NebulaChatLogger.processTextPrimary("This " + figOption.name() + " tree is already blacklisted!");
            } else {
                Vec3 vec = BlockCentroidUtil.resolveVecForCollection(list2);
                Iterator it = list2.iterator();
                if (!it.hasNext()) {
                    throw new NoSuchElementException();
                } else {
                    BlockPos pos = (BlockPos) it.next();
                    int idx = 0;
                    int y = pos.getY();
                    while (it.hasNext()) {
                        BlockPos pos2 = (BlockPos) it.next();
                        idx = pos2.getY();
                        if (y > idx) {
                            y = idx;
                        }
                    }
                    double value2 = (double) y;
                    Iterable iterable = list2;
                    double value3 = value2;
                    Iterator it2 = iterable.iterator();
                    if (!it2.hasNext()) {
                        throw new NoSuchElementException();
                    } else {
                        BlockPos pos3 = (BlockPos) it2.next();
                        int index = 0;
                        int y2 = pos3.getY();
                        while (it2.hasNext()) {
                            BlockPos pos4 = (BlockPos) it2.next();
                            index = pos4.getY();
                            if (y2 < index) {
                                y2 = index;
                            }
                        }
                        double value4 = value3 + (double) (y2 - y) * 0.3;
                        Map map = lookupMap;
                        String text = figOption.getForagingBlock().getText();
                        Object obj = map.get(text);
                        if (obj == null) {
                            List list3 = new ArrayList();
                            map.put(text, list3);
                            list = list3;
                        } else {
                            list = (List) obj;
                        }
                        list.add(BlockPos.containing(vec.x, value4, vec.z));
                        this.updateState();
                        this.applyEnabled(true);
                        NebulaChatLogger.processTextInternal("Blacklisted this " + figOption.name() + " tree. The Foraging Macro will skip it.");
                    }
                }
            }
        }
    }

    static {
        Object obj;
        try {
            obj = KotlinResultUtils.of((Map) NebulaRuntime.getJSON().decodeFromString(kSerializer, KotlinStdlib.readText(INSTANCE.getFile(), null, 1)));
        } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
        Map map = (Map) (KotlinResultUtils.isFailure(obj) ? null : obj);
        if (map != null) {
            for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                String key = (String) entry.getKey();
                List value = (List) entry.getValue();
                lookupMap.put(key, CollectionsKt.toMutableList(value));
            }
        }
    }

    private File getFile() {
        return FilesKt.resolve(ForagingModule.INSTANCE.getConfigManager().getBaseDir(), "tree_blacklist.json");
    }

    public final boolean canHandleForagingBlock(ForagingBlock foragingBlock, List list) {
        List list2 = (List) lookupMap.get(foragingBlock.getText());
        if (list2 == null) {
            list2 = CollectionsKt.emptyList();
        }
        Iterable iterable = list2;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            Iterator it = iterable.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                BlockPos pos = (BlockPos) obj;
                Iterable iterable2 = list;
                boolean matched;
                if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                    matched = false;
                } else {
                    label66: {
                        for (Object item : iterable2) {
                            BlockPos pos2 = (BlockPos) item;
                            if (pos2.distSqr(pos) <= 25.0) {
                                matched = true;
                                break label66;
                            }
                        }
                        matched = false;
                    }
                }
                if (matched) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        for (ForagingTreeBlacklist.FigOption figOption : ((Iterable<ForagingTreeBlacklist.FigOption>)(ForagingTreeBlacklist.FigOption.getEntries()))) {
            if (figOption.getFigOption() == SkyBlockProfileTracker.INSTANCE.getEntry()) {
                List list = (List) lookupMap.get(figOption.getForagingBlock().getText());
                if (list == null) {
                    list = CollectionsKt.emptyList();
                }
                for (BlockPos pos : ((Iterable<BlockPos>)(list))) {
                    WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, WorldUtils.centerOf(pos), NebulaChatLogger.resolveLabelComponent("Blacklisted " + figOption.name() + " Tree"), null, false, 0.0, false, 0.0F, null, 244, null);
                }
            }
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "remove")
    public final void executeRemove(@Arg("type") ForagingTreeBlacklist.FigOption figOption) {
        boolean flag = false;
        List list = this.resolveItemsForFigOption(figOption);
        if (list != null) {
            List list2 = list;
            list = (List) lookupMap.get(figOption.getForagingBlock().getText());
            boolean matched = (list != null) && (list.removeIf(((java.util.function.Predicate) arg -> ForagingTreeBlacklist.matchesFunction(((kotlin.jvm.functions.Function1) pos -> ForagingTreeBlacklist.matchesItems(list2, (BlockPos) pos)), arg))));
            if (!matched) {
                NebulaChatLogger.processTextPrimary("This " + figOption.name() + " tree isn't blacklisted!");
            } else {
                this.updateState();
                Iterable entries = ForagingTreeBlacklist.FigOption.getEntries();
                boolean matched2;
                if (entries instanceof Collection && ((Collection) entries).isEmpty()) {
                    matched2 = false;
                } else {
                    Iterator it = entries.iterator();
                    matched2 = false;
                    while (it.hasNext()) {
                        label58: {
                            Object obj = it.next();
                            ForagingTreeBlacklist.FigOption figOption2 = (ForagingTreeBlacklist.FigOption) obj;
                            if (figOption2.getFigOption() == SkyBlockProfileTracker.INSTANCE.getEntry()) {
                                Collection collection = (Collection) lookupMap.get(figOption2.getForagingBlock().getText());
                                if (collection != null && !collection.isEmpty()) {
                                    flag = true;
                                    break label58;
                                }
                            }
                            flag = false;
                        }
                        if (flag) {
                            matched2 = true;
                            break;
                        }
                    }
                }
                boolean matched3 = matched2;
                this.applyEnabled(matched3);
                NebulaChatLogger.processTextInternal("Removed this " + figOption.name() + " tree from the blacklist.");
            }
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.applyEnabled(false);
    }

    public static enum FigOption {

        Fig(ForagingTreeRegistry.GalateaTrees.INSTANCE.getFIG(), SkyBlockProfileTracker.Stage.GALATEA), Mangrove(ForagingTreeRegistry.GalateaTrees.INSTANCE.getMANGROVE(), SkyBlockProfileTracker.Stage.GALATEA), Helix(ForagingTreeRegistry.GalateaTrees.INSTANCE.getHELIX(), SkyBlockProfileTracker.Stage.TORRHUS_CANYON);

        public final ForagingBlock foragingBlock;

        public final SkyBlockProfileTracker.Stage figOption;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        public final ForagingBlock getForagingBlock() {
            return this.foragingBlock;
        }


        public final SkyBlockProfileTracker.Stage getFigOption() {
            return this.figOption;
        }

        public static EnumEntries getEntries() {
            return ENTRIES;
        }

        private FigOption(ForagingBlock foragingBlock2, SkyBlockProfileTracker.Stage figOption2) {
            this.foragingBlock = foragingBlock2;
            this.figOption = figOption2;
        }
    }
}
