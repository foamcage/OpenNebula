package zip.nebula.client.feature.dungeonsolvers.puzzle;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.collections.GroupingKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.HitResult;
public final class TicTacToeSolverFeature implements FeatureBase {

    public static final TicTacToeSolverFeature INSTANCE = new TicTacToeSolverFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory ticTacToeSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonSolversModule.INSTANCE.getConfigManager(), "Tic Tac Toe Solver", null, 2, null);

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Tic Tac Toe Solver", null, null, ((kotlin.jvm.functions.Function1) boolVal -> TicTacToeSolverFeature.handleToeSolver(((java.lang.Boolean) boolVal).booleanValue())), 12, null);

    public static final ToggleSetting autoSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Tic Tac Toe", null, ((kotlin.jvm.functions.Function0) TicTacToeSolverFeature::shouldToeSolver), null, 20, null);

    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(300, DurationUnit.MILLISECONDS));

    public static String label;

    public static BlockPos targetPos;

    public static final int[] COUNT_ARRAY;

    public static final int[][] countArray;

    @Subscribe
    private void onRender3DEvent(Render3DEvent render3DEvent) {
        if (this.getEnabled() && DungeonBossPhaseTracker.INSTANCE.isActive() && this.resolveAimState() != null) {
            if (targetPos != null) {
                BlockPos pos = targetPos;
                BlockState loadedBlockState = WorldUtils.getLoadedBlockState(pos);
                if (Objects.equals(loadedBlockState.getBlock(), Blocks.STONE_BUTTON)) {
                    VoxelShape shape = loadedBlockState.getShape(MinecraftAccessor.getLevel(), pos, CollisionContext.of(MinecraftAccessor.getPlayer()));
                    AABB bounds = shape.isEmpty() ? new AABB(pos) : shape.bounds().move(pos);
                    WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds, ColorUtil.withAlpha(Color.GREEN, 80), Color.GREEN, 0.0, false, false, 8, null);
                }
            }
        }
    }

    private void updateToeSolver() {
        this.updateToeSolverNow();
        timeoutTimer.reset();
    }

    public static final Unit handleToeSolver(boolean flag) {
        if (!flag) {
            INSTANCE.updateToeSolver();
        }
        return Unit.INSTANCE;
    }

    private boolean canCharValArray(char[] chs, char ch) {
        Object[] objs = (Object[]) countArray;
        int idx = 0;
        int length = objs.length;
        boolean flag = false;
        for (; idx < length; idx++) {
            Object obj = objs[idx];
            int[] idxs = (int[]) obj;
            int[] idxs2 = idxs;
            int index = 0;
            int length2 = idxs.length;
            boolean lineMatched = true;
            for (; index < length2; index++) {
                int index2 = idxs2[index];
                if (chs[index2] != ch) {
                    lineMatched = false;
                    break;
                }
            }
            if (lineMatched) {
                flag = true;
                break;
            }
        }
        return flag;
    }

    @Subscribe
    private void onPre(HandleKeybindsEvent.Pre pre) {
        if (this.getEnabled() && this.getAuto() && DungeonBossPhaseTracker.INSTANCE.isActive() && CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
            if (this.resolveAimState() != null) {
                if (targetPos != null) {
                    BlockPos pos = targetPos;
                    if (Objects.equals(WorldUtils.getLoadedBlockState(pos).getBlock(), Blocks.STONE_BUTTON)) {
                        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
                        Rotation rotation = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, 4.5, null, true, false, false, false, false, false, false, null, 2036, null);
                        if (rotation != null) {
                            Rotation rotation2 = rotation;
                            BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, eyePosition, rotation2, 4.5, false, false, false, false, null, 248, null);
                            if (blockHitResult.getType() == Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), pos) && !(eyePosition.distanceTo(blockHitResult.getLocation()) > 4.5)) {
                                if (PlayerInteractionUtil.interactBlockDefault(blockHitResult, null, 2, null) instanceof Success) {
                                    timeoutTimer.reset();
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private TicTacToeSolverFeature.BoardSnapshot resolveBoardSnapshot(DungeonRoom dungeonRoom) {
        char[] chs = null;
        AABB bounds = new AABB((double) dungeonRoom.getGridX() - 9.0, 70.0, (double) dungeonRoom.getGridZ() - 9.0, (double) dungeonRoom.getGridX() + 9.0, 73.0, (double) dungeonRoom.getGridZ() + 9.0);
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        List list = SequencesKt.toList(SequencesKt.mapNotNull(SequencesKt.filter(sequence, TicTacToeSolverFeature.ItemFrameFilter.INSTANCE), ((kotlin.jvm.functions.Function1) (_a0) -> TicTacToeSolverFeature.resolveFrameCell((TicTacToeSolverFeature) (this), ((ItemFrame) _a0)))));
        if (list.isEmpty()) {
            return null;
        } else {
            Iterable iterable = list;
            Iterable entries = GroupingKt.eachCount(new TicTacToeSolverFeature.BoardCellGrouping(iterable)).entrySet();
            Iterator it = entries.iterator();
            Object obj;
            if (!it.hasNext()) {
                obj = null;
            } else {
                Object item5 = it.next();
                if (!it.hasNext()) {
                    obj = (Entry) item5;
                } else {
                    Entry entry = (Entry) item5;
                    int idx = ((Number) entry.getValue()).intValue();
                    do {
                        Object item6 = it.next();
                        Entry entry2 = (Entry) item6;
                        int index = ((Number) entry2.getValue()).intValue();
                        if (idx < index) {
                            item5 = item6;
                            idx = index;
                        }
                    } while (it.hasNext());
                    obj = (Entry) item5;
                }
            }
            if (obj != null) {
                Direction key = (Direction) ((java.util.Map.Entry)(obj)).getKey();
                if (key != null) {
                    Direction direction = key;
                    Iterable iterable2 = list;
                    Collection list2 = new ArrayList();
                    int index2 = 0;
                    for (Object item : iterable2) {
                        TicTacToeSolverFeature.FrameCell frameCell = (TicTacToeSolverFeature.FrameCell) item;
                        if (frameCell.getDirection() == direction) {
                            list2.add(item);
                        }
                    }
                    List list3 = (List) list2;
                    if (list3.size() % 2 != 0 && list3.size() < 8) {
                        int index3 = direction.getAxis() == Axis.X ? ((TicTacToeSolverFeature.FrameCell) CollectionsKt.first(list3)).getPos().getX() : ((TicTacToeSolverFeature.FrameCell) CollectionsKt.first(list3)).getPos().getZ();
                        Iterable iterable3 = list3;
                        boolean matched;
                        if (iterable3 instanceof Collection && ((Collection) iterable3).isEmpty()) {
                            matched = false;
                        } else {
                            label221: {
                                for (Object item2 : iterable3) {
                                    TicTacToeSolverFeature.FrameCell frameCell2 = (TicTacToeSolverFeature.FrameCell) item2;
                                    if ((direction.getAxis() == Axis.X ? frameCell2.getPos().getX() : frameCell2.getPos().getZ()) != index3) {
                                        matched = true;
                                        break label221;
                                    }
                                }
                                matched = false;
                            }
                        }
                        if (matched) {
                            return null;
                        }
                        Iterable iterable4 = list3;
                        index2 = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable4, 10)), 16);
                        Map map = new LinkedHashMap(index2);
                        int index4 = 0;
                        for (Object item3 : iterable4) {
                            TicTacToeSolverFeature.FrameCell frameCell3 = (TicTacToeSolverFeature.FrameCell) item3;
                            map.put(frameCell3.getPos(), item3);
                        }
                        Map map2 = map;
                        if (map.size() != list3.size()) {
                            return null;
                        }
                        Set set = this.collectTrackedSet(dungeonRoom, direction, index3);
                        List list4 = this.collectItems(map.keySet(), set, direction);
                        if (list4 == null) {
                            return null;
                        }
                        List list5 = list4;
                        int index5 = 0;
                        for (chs = new char[9]; index5 < 9; index5++) {
                            chs[index5] = 0;
                        }
                        char[] chs2 = chs;
                        Iterable iterable5 = list5;
                        index4 = 0;
                        for (Object item4 : iterable5) {
                            int index6 = index4++;
                            if (index6 < 0) {
                                CollectionsKt.throwIndexOverflow();
                            }
                            BlockPos pos = (BlockPos) item4;
                            TicTacToeSolverFeature.FrameCell frameCell4 = (TicTacToeSolverFeature.FrameCell) map2.get(pos);
                            chs2[index6] = frameCell4 != null ? frameCell4.getMark() : 0;
                        }
                        char[] chs3 = chs2;
                        int index7 = 0;
                        int index8 = 0;
                        for (int i = chs2.length; index8 < i; index8++) {
                            char ch = chs3[index8];
                            if (ch == 'X') {
                                index7++;
                            }
                        }
                        char[] chs4 = chs2;
                        index8 = 0;
                        int index9 = 0;
                        for (int j = chs2.length; index9 < j; index9++) {
                            char ch2 = chs4[index9];
                            if (ch2 == 'O') {
                                index8++;
                            }
                        }
                        if (index7 == index8 + 1 && !this.canCharValArray(chs2, 'X') && !this.canCharValArray(chs2, 'O')) {
                            return new TicTacToeSolverFeature.BoardSnapshot(chs2, list5);
                        }
                        return null;
                    }
                    return null;
                }
            }
            return null;
        }
    }


    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        if (this.getEnabled() && DungeonBossPhaseTracker.INSTANCE.isActive()) {
            DungeonRoom dungeonRoom = this.resolveAimState();
            if (dungeonRoom == null) {
                this.updateToeSolverNow();
            } else {
                DungeonRoom dungeonRoom2 = dungeonRoom;
                if (Objects.equals(DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().get(DungeonPuzzleType.TIC_TAC_TOE), true)) {
                    this.updateToeSolverNow();
                } else {
                    TicTacToeSolverFeature.BoardSnapshot boardSnapshot = this.resolveBoardSnapshot(dungeonRoom2);
                    if (boardSnapshot == null) {
                        this.updateToeSolverNow();
                    } else {
                        TicTacToeSolverFeature.BoardSnapshot boardSnapshot2 = boardSnapshot;
                        String str = new String(boardSnapshot2.getCells());
                        if (!Objects.equals(str, label)) {
                            label = str;
                            Integer intVal = this.resolveCharValArray(boardSnapshot2.getCells());
                            int idx = intVal.intValue();
                            int index = 0;
                            Integer intVal2 = idx >= 0 ? intVal : null;
                            BlockPos pos;
                            if (intVal2 != null) {
                                List positions = boardSnapshot2.getPositions();
                                index = intVal2.intValue();
                                pos = (BlockPos) positions.get(index);
                            } else {
                                pos = null;
                            }
                            targetPos = pos;
                        }
                    }
                }
            }
        } else {
            this.updateToeSolverNow();
        }
    }

    private boolean getAuto() {
        return (Boolean) autoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }




    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private int resolveCharValArray(char[] chs, int idx, boolean flag, int offset, int step) {
        if (this.canCharValArray(chs, 'O')) {
            return 10 - idx;
        } else if (this.canCharValArray(chs, 'X')) {
            return idx - 10;
        } else {
            char[] chs2 = chs;
            int index = 0;
            int index2 = 0;
            int length = chs.length;
            boolean matched;
            matched = true;
            for (; index2 < length; index2++) {
                char ch = chs2[index2];
                if (ch == 0) {
                    matched = false;
                    break;
                }
                }
            if (matched) {
                return 0;
            } else {
                int index3 = offset;
                index = step;
                if (flag) {
                    index2 = Integer.MIN_VALUE;
                    int[] idxs = COUNT_ARRAY;
                    int index4 = 0;
                    for (int i = idxs.length; index4 < i; index4++) {
                        int index5 = idxs[index4];
                        if (chs[index5] == 0) {
                            chs[index5] = 'O';
                            index2 = Math.max(index2, this.resolveCharValArray(chs, idx + 1, false, index3, index));
                            chs[index5] = 0;
                            index3 = Math.max(index3, index2);
                            if (index <= index3) {
                                break;
                            }
                        }
                    }
                    return index2;
                } else {
                    index2 = Integer.MAX_VALUE;
                    int[] idxs2 = COUNT_ARRAY;
                    int index6 = 0;
                    for (int j = idxs2.length; index6 < j; index6++) {
                        int index7 = idxs2[index6];
                        if (chs[index7] == 0) {
                            chs[index7] = 'X';
                            index2 = Math.min(index2, this.resolveCharValArray(chs, idx + 1, true, index3, index));
                            chs[index7] = 0;
                            index = Math.min(index, index2);
                            if (index <= index3) {
                                break;
                            }
                        }
                    }
                    return index2;
                }
            }
        }
    }


    public static final boolean shouldToeSolver() {
        return !INSTANCE.getEnabled();
    }

    private TicTacToeSolverFeature.FrameCell resolveFrameCell(ItemFrame itemFrame) {
        BlockPos pos = itemFrame.blockPosition();
        int y = pos.getY();
        if (((70 <= y) && (y < 73)) && itemFrame.getItem().getItem() instanceof MapItem) {
            MapId mapId = (MapId) itemFrame.getItem().get(DataComponents.MAP_ID);
            if (mapId == null) {
                return null;
            } else {
                MapId mapId2 = mapId;
                MapItemSavedData mapData = MinecraftAccessor.getLevel().getMapData(mapId2);
                if (mapData == null) {
                    return null;
                } else {
                    MapItemSavedData mapItemSavedData = mapData;
                    Byte orNull = ArraysKt.getOrNull(mapItemSavedData.colors, 8256);
                    Integer intVal = orNull != null ? orNull & 255 : null;
                    byte sizeDp = 114;
                    byte sizeDp2;
                    if (intVal != null && intVal == sizeDp) {
                        sizeDp2 = 88;
                    } else {
                        sizeDp = 33;
                        if (intVal == null) {
                            return null;
                        }
                        if (intVal != sizeDp) {
                            return null;
                        }
                        sizeDp2 = 79;
                    }
                    char ch = (char) sizeDp2;
                    return new TicTacToeSolverFeature.FrameCell(pos, ch, itemFrame.getDirection());
                }
            }
        } else {
            return null;
        }
    }

    public static final TicTacToeSolverFeature.FrameCell resolveFrameCell(TicTacToeSolverFeature ticTacToeSolverFeature, ItemFrame itemFrame) {
        return ticTacToeSolverFeature.resolveFrameCell(itemFrame);
    }

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateToeSolver();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return ticTacToeSolverCategory;
    }











    private Set collectTrackedSet(DungeonRoom dungeonRoom, Direction direction, int idx) {
        HashSet set = new HashSet();
        for (int i = 70; i < 73; i++) {
            for (int j = -9; j < 10; j++) {
                BlockPos pos = direction.getAxis() == Axis.X ? new BlockPos(idx, i, dungeonRoom.getGridZ() + j) : new BlockPos(dungeonRoom.getGridX() + j, i, idx);
                if (Objects.equals(WorldUtils.getLoadedBlockState(pos).getBlock(), Blocks.STONE_BUTTON)) {
                    set.add(pos);
                }
            }
        }
        return set;
    }

    private void updateToeSolverNow() {
        label = null;
        targetPos = null;
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(TicTacToeSolverFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(TicTacToeSolverFeature.class, "auto", "getAuto()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        int[] idxs = new int[] { 4, 0, 2, 6, 8, 1, 3, 5, 7 };
        COUNT_ARRAY = idxs;
        int[][] idxsArr = new int[8][];
        int[] idxs2 = new int[] { 0, 1, 2 };
        idxsArr[0] = idxs2;
        idxs2 = new int[] { 3, 4, 5 };
        idxsArr[1] = idxs2;
        idxs2 = new int[] { 6, 7, 8 };
        idxsArr[2] = idxs2;
        idxs2 = new int[] { 0, 3, 6 };
        idxsArr[3] = idxs2;
        idxs2 = new int[] { 1, 4, 7 };
        idxsArr[4] = idxs2;
        idxs2 = new int[] { 2, 5, 8 };
        idxsArr[5] = idxs2;
        idxs2 = new int[] { 0, 4, 8 };
        idxsArr[6] = idxs2;
        idxs2 = new int[] { 2, 4, 6 };
        idxsArr[7] = idxs2;
        countArray = idxsArr;
    }

    private DungeonRoom resolveAimState() {
        DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(MinecraftAccessor.getPlayer().blockPosition());
        DungeonRoom dungeonRoom2;
        if (dungeonRoom != null) {
            dungeonRoom2 = Objects.equals(dungeonRoom.getData().getName(), DungeonPuzzleType.TIC_TAC_TOE.getLabel()) ? dungeonRoom : null;
        } else {
            dungeonRoom2 = null;
        }
        return dungeonRoom2;
    }

    private int resolveCharValArray(char[] chs) {
        int MIN_VALUE = Integer.MIN_VALUE;
        int idx = -1;
        int[] idxs = COUNT_ARRAY;
        int index = 0;
        for (int i = idxs.length; index < i; index++) {
            int index2 = idxs[index];
            if (chs[index2] == 0) {
                chs[index2] = 'O';
                int index3 = this.resolveCharValArray(chs, 0, false, Integer.MIN_VALUE, Integer.MAX_VALUE);
                chs[index2] = 0;
                if (index3 > MIN_VALUE) {
                    MIN_VALUE = index3;
                    idx = index2;
                }
            }
        }
        return idx;
    }

    private List collectItems(Set set, Set set2, Direction direction) {
        Set set3 = SetsKt.plus(set, set2);
        Iterable iterable = set3;
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            BlockPos pos = (BlockPos) item;
            list.add(direction.getAxis() == Axis.X ? pos.getZ() : pos.getX());
        }
        List list2 = CollectionsKt.distinct((List) list);
        Iterable iterable2 = list2;
        Collection list3 = new ArrayList();
        for (Object item2 : iterable2) {
            int idx = ((Number) item2).intValue();
            Integer[] intVals = new Integer[] { idx - 2, idx - 1, idx };
            Iterable iterable3 = CollectionsKt.listOf(intVals);
            CollectionsKt.addAll(list3, iterable3);
        }
        Iterable iterable4 = CollectionsKt.distinct((List) list3);
        Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable4, 10));
        for (Object item3 : iterable4) {
            int index = ((Number) item3).intValue();
            Integer[] intVals2 = new Integer[] { index, index + 1, index + 2 };
            list4.add(CollectionsKt.listOf(intVals2));
        }
        List list5 = (List) list4;
        Iterable iterable5 = list5;
        Collection list6 = new ArrayList();
        for (Object item4 : iterable5) {
            List list7 = (List) item4;
            Iterable iterable6 = set;
            boolean matched;
            if (iterable6 instanceof Collection && ((Collection) iterable6).isEmpty()) {
                matched = true;
            } else {
                label263: {
                    for (Object item5 : iterable6) {
                        BlockPos pos2 = (BlockPos) item5;
                        if (!list7.contains(direction.getAxis() == Axis.X ? pos2.getZ() : pos2.getX())) {
                            matched = false;
                            break label263;
                        }
                    }
                    matched = true;
                }
            }
            if (matched) {
                list6.add(item4);
            }
        }
        Iterable iterable7 = (List) list6;
        Iterator it = iterable7.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item9 = it.next();
            if (!it.hasNext()) {
                obj = item9;
            } else {
                List list8 = (List) item9;
                Iterable iterable8 = list8;
                int index2 = 0;
                for (Object item6 : iterable8) {
                    int index3 = ((Number) item6).intValue();
                    Iterable intRange = new IntRange(70, 72);
                    int index4;
                    if (intRange instanceof Collection && ((Collection) intRange).isEmpty()) {
                        index4 = 0;
                    } else {
                        int index5 = 0;
                        Iterator it2 = intRange.iterator();
                        while (it2.hasNext()) {
                            int index6 = ((IntIterator) it2).nextInt();
                            BlockPos pos3 = direction.getAxis() == Axis.X ? new BlockPos(((BlockPos) CollectionsKt.first(set)).getX(), index6, index3) : new BlockPos(index3, index6, ((BlockPos) CollectionsKt.first(set)).getZ());
                            if (set3.contains(pos3)) {
                                if (++index5 < 0) {
                                    CollectionsKt.throwCountOverflow();
                                }
                            }
                        }
                        index4 = index5;
                    }
                    int index7 = index4;
                    index2 += index7;
                }
                int index8 = index2;
                do {
                    Object item10 = it.next();
                    List list9 = (List) item10;
                    Iterable iterable9 = list9;
                    int index9 = 0;
                    for (Object item7 : iterable9) {
                        int index10 = ((Number) item7).intValue();
                        Iterable intRange2 = new IntRange(70, 72);
                        int index11;
                        if (intRange2 instanceof Collection && ((Collection) intRange2).isEmpty()) {
                            index11 = 0;
                        } else {
                            int index12 = 0;
                            Iterator it3 = intRange2.iterator();
                            while (it3.hasNext()) {
                                int index13 = ((IntIterator) it3).nextInt();
                                BlockPos pos4 = direction.getAxis() == Axis.X ? new BlockPos(((BlockPos) CollectionsKt.first(set)).getX(), index13, index10) : new BlockPos(index10, index13, ((BlockPos) CollectionsKt.first(set)).getZ());
                                if (set3.contains(pos4)) {
                                    if (++index12 < 0) {
                                        CollectionsKt.throwCountOverflow();
                                    }
                                }
                            }
                            index11 = index12;
                        }
                        int index14 = index11;
                        index9 += index14;
                    }
                    if (index8 < index9) {
                        item9 = item10;
                        index8 = index9;
                    }
                } while (it.hasNext());
                obj = item9;
            }
        }
        obj = (List) obj;
        if ((List) obj == null) {
            return null;
        } else {
            List list10 = (List) obj;
            List listBuilder = CollectionsKt.createListBuilder(9);
            List list11 = listBuilder;
            for (int i = 72; 69 < i; i--) {
                Iterator it4 = list10.iterator();
                while (it4.hasNext()) {
                    int index15 = ((Number) it4.next()).intValue();
                    list11.add(direction.getAxis() == Axis.X ? new BlockPos(((BlockPos) CollectionsKt.first(set)).getX(), i, index15) : new BlockPos(index15, i, ((BlockPos) CollectionsKt.first(set)).getZ()));
                }
            }
            List list12 = CollectionsKt.build(listBuilder);
            Iterable iterable10 = list12;
            boolean matched2;
            if (iterable10 instanceof Collection && ((Collection) iterable10).isEmpty()) {
                matched2 = false;
            } else {
                for (Object item8 : iterable10) {
                    BlockPos pos5 = (BlockPos) item8;
                    if (!set3.contains(pos5)) {
                        return true ? null : list12;
                    }
                }
                matched2 = false;
            }
            return matched2 ? null : list12;
        }
    }


    public static final class BoardCellGrouping implements Grouping {

        public final Iterable iterable;

        public BoardCellGrouping(Iterable iterable2) {
            this.iterable = iterable2;
        }

        @Override
        public Iterator sourceIterator() {
            return this.iterable.iterator();
        }

        @Override
        public Object keyOf(Object obj) {
            TicTacToeSolverFeature.FrameCell frameCell = (TicTacToeSolverFeature.FrameCell) obj;
            return frameCell.getDirection();
        }
    }

    public static final class ItemFrameFilter implements Function1 {

        public static final TicTacToeSolverFeature.ItemFrameFilter INSTANCE = new TicTacToeSolverFeature.ItemFrameFilter();

        public final Boolean canFrameFilter(Object obj) {
            return obj instanceof ItemFrame;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canFrameFilter(obj);
        }
    }

    public static final class FrameCell {

        public final BlockPos pos;

        public final char mark;

        public final Direction direction;

        public final Direction getDirection() {
            return this.direction;
        }

        public final BlockPos getPos() {
            return this.pos;
        }

        public final char getMark() {
            return this.mark;
        }

        public FrameCell(BlockPos pos2, char mark2, Direction direction2) {
            this.pos = pos2;
            this.mark = mark2;
            this.direction = direction2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof TicTacToeSolverFeature.FrameCell)) {
                return false;
            } else {
                TicTacToeSolverFeature.FrameCell frameCell = (TicTacToeSolverFeature.FrameCell) other;
                if (!Objects.equals(this.pos, frameCell.pos)) {
                    return false;
                } else {
                    return !(this.mark != frameCell.mark) && (this.direction == frameCell.direction);
                }
            }
        }

        @Override
        public String toString() {
            Direction direction2 = this.direction;
            char mark2 = this.mark;
            BlockPos pos2 = this.pos;
            return "FrameCell(pos=" + pos2 + ", mark=" + mark2 + ", direction=" + direction2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.pos.hashCode();
            idx = idx * 31 + Character.hashCode(this.mark);
            return idx * 31 + this.direction.hashCode();
        }
    }

    public static final class BoardSnapshot {

        public final char[] cells;

        public final List positions;

        public final List getPositions() {
            return this.positions;
        }

        public final char[] getCells() {
            return this.cells;
        }

        public BoardSnapshot(char[] cells2, List positions2) {
            this.cells = cells2;
            this.positions = positions2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof TicTacToeSolverFeature.BoardSnapshot)) {
                return false;
            } else {
                TicTacToeSolverFeature.BoardSnapshot boardSnapshot = (TicTacToeSolverFeature.BoardSnapshot) other;
                return (Objects.equals(this.cells, boardSnapshot.cells)) && (Objects.equals(this.positions, boardSnapshot.positions));
            }
        }

        @Override
        public String toString() {
            return "BoardSnapshot(cells=" + Arrays.toString(this.cells) + ", positions=" + this.positions + ")";
        }

        @Override
        public int hashCode() {
            int idx = Arrays.hashCode(this.cells);
            return idx * 31 + this.positions.hashCode();
        }
    }

}
