package zip.nebula.client.feature.rift.snake;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Intrinsics.Kotlin;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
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
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.feature.rift.navigation.RiftZone;
public final class LivingCaveSnakesFeature implements FeatureBase {

    public static final LivingCaveSnakesFeature INSTANCE = new LivingCaveSnakesFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory livingCaveSnakesCategory = ConfigManager.getOrCreateCategoryWithDefaults(RiftModule.INSTANCE.getConfigManager(), "Living Cave Snakes", null, 2, null);

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Living Cave Snake Scanner", null, null, null, 28, null);

    public static final List ITEMS = new ArrayList();

    public static int counter;

    public static final Map ENTRIES_BY_KEY = new LinkedHashMap();

    public static final Set TRACKED_SET = new LinkedHashSet();

    public static final Set ACTIVE_TRACKED_SET = new LinkedHashSet();

    public static BlockPos targetPos;

    public static boolean active;

    public static final Color HIGHLIGHT_COLOR = new Color(9133302);

    public static final Color ACTIVE_HIGHLIGHT_COLOR = new Color(13172557);

    public static final Color CURRENT_HIGHLIGHT_COLOR = new Color(16727383);

    public static final Color PRIMARY_HIGHLIGHT_COLOR = new Color(3073702);

    public static final AABB REGION_BOUNDS = new AABB(-33.0, 43.0, -225.0, 61.0, 80.0, -146.0);

    public static final boolean canComponent(LivingMetalSnake livingMetalSnake) {
        return livingMetalSnake.isExpiredOrBroken() || livingMetalSnake.isHeadStale();
    }

    private LivingMetalSnake findBestComponent(List list) {
        if (list.size() <= 1) {
            return (LivingMetalSnake) CollectionsKt.firstOrNull(list);
        } else {
            Iterable iterable = list;
            Iterator it = iterable.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                    Object item = it.next();
                    LivingMetalSnake livingMetalSnake = (LivingMetalSnake) item;
                    if (livingMetalSnake.getState() == LivingMetalSnake.State.CALM) {
                        continue;
                    }
                    obj = (LivingMetalSnake) item;
                    break;
                }
            if (obj == null) {
                obj = (LivingMetalSnake) CollectionsKt.first(list);
            }
            return ((LivingMetalSnake)(obj));
        }
    }

    public static final Comparable resolveComparable(BlockPos pos, LivingMetalSnake livingMetalSnake) {
        return INSTANCE.resolveBlockPos(INSTANCE.resolveBlockPos(livingMetalSnake), pos);
    }


    public final boolean shouldCaveSnakes() {
        return this.shouldCaveSnakesNow();
    }

    public final List collectItems(LivingMetalSnake livingMetalSnake) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return CollectionsKt.emptyList();
        } else {
            ClientLevel level2 = level;
            Iterable iterable = ITEMS;
            Collection set = new HashSet();
            for (Object item : iterable) {
                LivingMetalSnake livingMetalSnake2 = (LivingMetalSnake) item;
                Iterable blocks = livingMetalSnake2.getBlocks();
                CollectionsKt.addAll(set, blocks);
            }
            HashSet set2 = (HashSet) set;
            List list = new ArrayList();
            while (livingMetalSnake.getLength() < 64) {
                BlockPos tail = livingMetalSnake.getTail();
                if (tail == null) {
                    break;
                }
                BlockPos pos = tail;
                Iterable iterable2 = this.collectItemsAlt(pos);
                Collection list2 = new ArrayList();
                for (Object item2 : iterable2) {
                    BlockPos pos2 = (BlockPos) item2;
                    if (!set2.contains(pos2) && !ACTIVE_TRACKED_SET.contains(pos2) && INSTANCE.canBlock(level2.getBlockState(pos2).getBlock())) {
                        list2.add(item2);
                    }
                }
                List list3 = (List) list2;
                if (list3.size() != 1) {
                    break;
                }
                BlockPos pos3 = (BlockPos) CollectionsKt.single(list3);
                livingMetalSnake.appendTailBlock(pos3);
                set2.add(pos3);
                if (!ENTRIES_BY_KEY.containsKey(pos3)) {
                    TRACKED_SET.add(pos3);
                }
                list.add(pos3);
            }
            return list;
        }
    }

    public final void resetCaveSnakes() {
        ITEMS.clear();
        ENTRIES_BY_KEY.clear();
        TRACKED_SET.clear();
        ACTIVE_TRACKED_SET.clear();
        counter = 0;
        targetPos = null;
    }


    public final void recordComponent(LivingMetalSnake livingMetalSnake, BlockPos pos) {
        livingMetalSnake.trimSegment(pos);
        TRACKED_SET.remove(pos);
        ACTIVE_TRACKED_SET.add(pos.immutable());
    }

    private BlockPos resolveBlockPos(LivingMetalSnake livingMetalSnake) {
        BlockPos head = livingMetalSnake.getHead();
        if (head == null) {
            head = livingMetalSnake.getLastRemovedBlock();
        }
        return head;
    }

    public static final Comparable resolveComparable(LivingMetalSnake livingMetalSnake) {
        return livingMetalSnake.getHead() == null;
    }



    @Subscribe
    private void onChanged(BlockUpdateEvent.Changed changed) {
        if (this.shouldCaveSnakes()) {
            BlockPos pos = changed.getPos().immutable();
            Block block = changed.getOldState().getBlock();
            Block block2 = changed.getNewState().getBlock();
            if (Objects.equals(block2, Blocks.LAPIS_BLOCK)) {
                ENTRIES_BY_KEY.putIfAbsent(pos, block);
                this.handleBlockPos(pos);
            } else {
                Block block3 = (Block) ENTRIES_BY_KEY.get(pos);
                if (Objects.equals(block3, block2) || block3 == null && TRACKED_SET.contains(pos) && !this.canBlock(block2)) {
                    ENTRIES_BY_KEY.remove(pos);
                    TRACKED_SET.remove(pos);
                    this.handleBlockPosNow(pos);
                }
            }
        }
    }

    public static final boolean hasBlockPos(BlockPos pos, LivingMetalSnake livingMetalSnake) {
        BlockPos pos2 = INSTANCE.resolveBlockPos(livingMetalSnake);
        boolean flag;
        if (pos2 != null) {
            BlockPos pos3 = pos2;
            flag = INSTANCE.resolveBlockPos(pos3, pos) <= 3;
        } else {
            flag = false;
        }
        return flag;
    }

    private static final Block resolveBlock(ClientLevel level, BlockPos pos) {
        return level.getBlockState(pos).getBlock();
    }

    public static final boolean dispatchHandlerCallback(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }


    private void updateCaveSnakes() {
        if (MinecraftAccessor.getInstance().options.keyUse.isDown()) {
            Object str;
            label51: {
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    ItemStack mainHandItem = player.getMainHandItem();
                    if (mainHandItem != null) {
                        str = SkyBlockItemUtils.resolveText(mainHandItem);
                        break label51;
                    }
                }
                str = null;
            }
            if (Objects.equals(str, "FROZEN_WATER_PUNGI")) {
                HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null;
                if (hitResult instanceof BlockHitResult) {
                    BlockPos blockPos = blockHitResult.getBlockPos();
                    if (blockPos != null) {
                        BlockPos pos = blockPos;
                        Iterable iterable = ITEMS;
                        Iterator it = iterable.iterator();
                        str = null;
                        while (it.hasNext()) {
                                Object obj = it.next();
                                LivingMetalSnake livingMetalSnake = (LivingMetalSnake) obj;
                                if (!livingMetalSnake.getBlocks().contains(pos)) {
                                    continue;
                                }
                                str = obj;
                                break;
                            }
                        Object livingMetalSnake2 = (str);
                        if ((LivingMetalSnake)(str) == null) {
                            return;
                        }
                        LivingMetalSnake livingMetalSnake3 = ((LivingMetalSnake) livingMetalSnake2);
                        livingMetalSnake3.setLastInteractionTime(System.INSTANCE.now());
                        return;
                    }
                }
            }
        }
    }

    public final void removeComponent(LivingMetalSnake livingMetalSnake) {
        ITEMS.remove(livingMetalSnake);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return livingCaveSnakesCategory;
    }









    public final boolean canBlock(Block block) {
        return Objects.equals(block, Blocks.LAPIS_BLOCK) || Objects.equals(block, Blocks.STAINED_GLASS.blue()) || Objects.equals(block, Blocks.STAINED_GLASS.lightBlue());
    }



    public static final Block resolveBlockNow(ClientLevel level, BlockPos pos) {
        return resolveBlock(level, pos);
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        boolean flag = this.shouldCaveSnakesNow();
        if (flag && MinecraftAccessor.getLevel() != null) {
            active = true;
            ClientLevel level = MinecraftAccessor.getLevel();
            if (level != null) {
                ClientLevel level2 = level;
                final kotlin.jvm.functions.Function1 captured1 = livingMetalSnake -> LivingCaveSnakesFeature.canComponent((LivingMetalSnake) livingMetalSnake);
                ITEMS.removeIf(((java.util.function.Predicate) arg -> LivingCaveSnakesFeature.dispatchHandlerCallback(captured1, arg)));
                this.updateCaveSnakes();
                Iterable iterable = ITEMS;
                for (Object item : iterable) {
                    LivingMetalSnake livingMetalSnake2 = (LivingMetalSnake) item;
                    livingMetalSnake2.updateState(new LivingCaveSnakesFeature.BlockAtRef(level2));
                }
            }
        } else {
            if (active || !ITEMS.isEmpty()) {
                this.resetCaveSnakes();
            }
            active = flag;
        }
    }

    @Subscribe
    private void onSend(PacketEvent.Send send) {
        Packet packet = send.getPacket();
        switch ((Object) (packet)) {
           case ServerboundPlayerActionPacket _ -> {
      if (((ServerboundPlayerActionPacket) packet).getAction() == Action.START_DESTROY_BLOCK) {
                    targetPos = ((ServerboundPlayerActionPacket) packet).getPos().immutable();
                }
           }
           case ServerboundUseItemOnPacket _ -> {
      targetPos = ((ServerboundUseItemOnPacket) packet).getHitResult().getBlockPos().immutable();
           }
           case null, default -> {}
        }
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(LivingCaveSnakesFeature.class, "enabled", "getEnabled()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
    }

    @Subscribe
    private void onRender3DEvent(Render3DEvent render3DEvent) {
        if (this.shouldCaveSnakes() && this.getEnabled()) {
            Iterable iterable = ITEMS;
            for (Object item : iterable) {
                LivingMetalSnake livingMetalSnake = (LivingMetalSnake) item;
                Color color = INSTANCE.resolveColor(livingMetalSnake.getState());
                List blocks = livingMetalSnake.getBlocks();
                if (blocks.size() > 1) {
                    Iterable iterable2 = blocks;
                    Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
                    for (Object item2 : iterable2) {
                        BlockPos pos = (BlockPos) item2;
                        list.add(WorldUtils.centerOf(pos));
                    }
                    List list2 = (List) list;
                    WorldRender3D.INSTANCE.handleRenderDEventAlt(render3DEvent, list2, ColorUtil.withAlpha(color, 220), 3.0, false);
                }
                Iterable iterable3 = blocks;
                for (Object item3 : iterable3) {
                    BlockPos pos2 = (BlockPos) item3;
                    WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, new AABB(pos2), ColorUtil.withAlpha(color, 20), ColorUtil.withAlpha(color, 90), 1.0, false, false);
                }
            }
        }
    }

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.resetCaveSnakes();
    }

    public final List getITEMS() {
        return ITEMS;
    }

    private void handleBlockPos(BlockPos pos) {
        LivingMetalSnake livingMetalSnake = this.findBestComponent(this.filterItems(pos));
        if (livingMetalSnake == null) {
            List list = ITEMS;
            int idx = counter++;
            list.add(new LivingMetalSnake(idx, pos));
        } else {
            livingMetalSnake.prependHeadBlock(pos);
        }
    }

    private List collectItemsAlt(BlockPos pos) {
        List list = new ArrayList();
        for (int i = -1; i < 2; i++) {
            for (int j = -1; j < 2; j++) {
                for (int k = -1; k < 2; k++) {
                    if (i != 0 || j != 0 || k != 0) {
                        list.add(pos.offset(i, j, k));
                    }
                }
            }
        }
        return list;
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private boolean shouldCaveSnakesNow() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT) {
            return false;
        } else {
            if (RiftModule.INSTANCE.getRiftZone() != RiftZone.LivingCave && RiftModule.INSTANCE.getRiftZone() != RiftZone.LivingStillness && !Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Living Cave") && !Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Living Stillness")) {
                boolean flag;
                label36: {
                    LocalPlayer player = MinecraftAccessor.getPlayer();
                    if (player != null) {
                        Vec3 vec = player.position();
                        if (vec != null) {
                            Vec3 vec2 = vec;
                            flag = REGION_BOUNDS.contains(vec2);
                            break label36;
                        }
                    }
                    flag = false;
                }
                if (!flag) {
                    return false;
                }
            }
            return true;
        }
    }

    private Color resolveColor(LivingMetalSnake.State state) {
        return switch(state) {
            case SPAWNING ->
                HIGHLIGHT_COLOR;
            case ACTIVE ->
                ACTIVE_HIGHLIGHT_COLOR;
            case NOT_TOUCHING_AIR ->
                CURRENT_HIGHLIGHT_COLOR;
            case CALM ->
                PRIMARY_HIGHLIGHT_COLOR;
            default ->
                throw new NoWhenBranchMatchedException();
        };
    }

    public final LivingMetalSnake resolveComponent(List list) {
        if (!list.isEmpty() && this.shouldCaveSnakes()) {
            Iterable iterable = ITEMS;
            int idx = 0;
            Iterator it = iterable.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                Object item4 = it.next();
                LivingMetalSnake livingMetalSnake = (LivingMetalSnake) item4;
                Iterable iterable2 = list;
                boolean flag;
                if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                    flag = false;
                } else {
                    Iterator it2 = iterable2.iterator();
                    flag = false;
                    while (it2.hasNext()) {
                        Object item5 = it2.next();
                        BlockPos pos = (BlockPos) item5;
                        if (livingMetalSnake.getBlocks().contains(pos)) {
                            flag = true;
                            break;
                        }
                    }
                }
                if (flag) {
                    obj = item4;
                    break;
                }
            }
            LivingMetalSnake livingMetalSnake2 = (LivingMetalSnake) obj;
            if (livingMetalSnake2 != null) {
                return livingMetalSnake2;
            } else {
                obj = MinecraftAccessor.getLevel();
                if (obj == null) {
                    return null;
                } else {
                    ClientLevel level = (ClientLevel) obj;
                    iterable = list;
                    idx = 0;
                    boolean matched;
                    if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                        matched = false;
                    } else {
                        label117: {
                            for (Object item : iterable) {
                                BlockPos pos2 = (BlockPos) item;
                                if (!INSTANCE.canBlock(level.getBlockState(pos2).getBlock())) {
                                    matched = true;
                                    break label117;
                                }
                            }
                            matched = false;
                        }
                    }
                    if (matched) {
                        return null;
                    } else {
                        idx = counter++;
                        LivingMetalSnake livingMetalSnake3 = new LivingMetalSnake(idx, (BlockPos) CollectionsKt.last(list));
                        Iterable iterable3 = CollectionsKt.asReversed(CollectionsKt.dropLast(list, 1));
                        for (Object item2 : iterable3) {
                            BlockPos pos3 = (BlockPos) item2;
                            livingMetalSnake3.prependHeadBlock(pos3);
                        }
                        Iterable iterable4 = list;
                        for (Object item3 : iterable4) {
                            BlockPos pos4 = (BlockPos) item3;
                            if (!ENTRIES_BY_KEY.containsKey(pos4)) {
                                TRACKED_SET.add(pos4.immutable());
                            }
                        }
                        ITEMS.add(livingMetalSnake3);
                        return livingMetalSnake3;
                    }
                }
            }
        } else {
            return null;
        }
    }

    private List filterItems(BlockPos pos) {
        Sequence sequence = SequencesKt.filter(CollectionsKt.asSequence(ITEMS), ((kotlin.jvm.functions.Function1) livingMetalSnake -> LivingCaveSnakesFeature.hasBlockPos(pos, (LivingMetalSnake) livingMetalSnake)));
        Function1[] callbacks = new Function1[] { ((kotlin.jvm.functions.Function1) livingMetalSnake -> LivingCaveSnakesFeature.resolveComparable((LivingMetalSnake) livingMetalSnake)), ((kotlin.jvm.functions.Function1) livingMetalSnake -> LivingCaveSnakesFeature.resolveComparable(pos, (LivingMetalSnake) livingMetalSnake)) };
        return SequencesKt.toList(SequencesKt.sortedWith(sequence, ComparisonsKt.compareBy(callbacks)));
    }

    private int resolveBlockPos(BlockPos pos, BlockPos pos2) {
        int idx = pos.getX() - pos2.getX();
        int index = pos.getY() - pos2.getY();
        int index2 = pos.getZ() - pos2.getZ();
        return idx * idx + index * index + index2 * index2;
    }

    private void handleBlockPosNow(BlockPos pos) {
        Iterable iterable = ITEMS;
        Collection list = new ArrayList();
        for (Object item : iterable) {
            LivingMetalSnake livingMetalSnake = (LivingMetalSnake) item;
            if (livingMetalSnake.getBlocks().contains(pos)) {
                list.add(item);
            }
        }
        iterable = (List) list;
        for (Object item2 : iterable) {
            LivingMetalSnake livingMetalSnake2 = (LivingMetalSnake) item2;
            livingMetalSnake2.removeSegment(pos, targetPos);
        }
    }


    

    public static final class BlockAtRef extends FunctionReferenceImpl implements Function1 {

        public final ClientLevel clientLevel;

        public BlockAtRef(ClientLevel clientLevel2) {
            super(1, Kotlin.class, "blockAt", "onTick$blockAt(Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/Block;", 0);
            this.clientLevel = clientLevel2;
        }

        public final Block resolveBlock(BlockPos pos) {
            return LivingCaveSnakesFeature.resolveBlockNow(this.clientLevel, pos);
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveBlock((BlockPos) obj);
        }
    }
}
