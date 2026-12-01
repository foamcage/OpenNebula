package zip.nebula.client.feature.dungeonsolvers.puzzle;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCheckmark;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.qol.DungeonSwapQueue;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
public final class IcePathSolverFeature implements FeatureBase {

    public static final IcePathSolverFeature INSTANCE = new IcePathSolverFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory icePathSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonSolversModule.INSTANCE.getConfigManager(), "Ice Path Solver", null, 2, null);

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Ice Path Solver", null, null, ((kotlin.jvm.functions.Function1) boolVal -> IcePathSolverFeature.handlePathSolverNow(((java.lang.Boolean) boolVal).booleanValue())), 12, null);

    public static final ToggleSetting autoSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Ice Path", null, ((kotlin.jvm.functions.Function0) IcePathSolverFeature::shouldPathSolver), ((kotlin.jvm.functions.Function1) boolVal -> IcePathSolverFeature.handlePathSolverSafe(((java.lang.Boolean) boolVal).booleanValue())), 4, null);

    public static final ColorSetting firstSegmentColorSetting = FeatureBase.colorSettingWithDefaults(INSTANCE, Color.GREEN, "Next Segment Color", null, ((kotlin.jvm.functions.Function0) IcePathSolverFeature::shouldPathSolverNow), null, 20, null);

    public static final ColorSetting remainingPathColorSetting = FeatureBase.colorSettingWithDefaults(INSTANCE, Color.RED, "Remaining Path Color", null, ((kotlin.jvm.functions.Function0) IcePathSolverFeature::shouldPathSolverSafe), null, 20, null);

    public static final SliderSetting lineWidthSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 3.0, "Line Width", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) IcePathSolverFeature::shouldPathSolverFast), null, 324, null);

    public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Render Through Walls", null, ((kotlin.jvm.functions.Function0) IcePathSolverFeature::shouldPathSolverDirect), null, 20, null);

    public static DungeonRoom aimState;

    public static RoomTransform roomTransform;

    public static IcePathSolverFeature.Board board;

    public static Silverfish silverfish;

    public static BlockPos targetPos;

    public static List items = CollectionsKt.emptyList();

    public static IcePathSolverFeature.SilverfishSlideRunner silverfishSlideRunner;

    public static boolean active;

    public static Silverfish activeSilverfish;

    private void updatePathSolver() {
        active = false;
        aimState = null;
        roomTransform = null;
        board = null;
        this.updatePathSolverNow();
    }

    public static final boolean shouldPathSolver() {
        return !INSTANCE.getEnabled();
    }

    public static final boolean shouldPathSolverNow() {
        return !INSTANCE.getEnabled();
    }

    public static final boolean shouldPathSolverSafe() {
        return !INSTANCE.getEnabled();
    }

    private void handlePathSolver(boolean flag) {
        if (silverfishSlideRunner != null) {
            IcePathSolverFeature.SilverfishSlideRunner silverfishSlideRunner2 = silverfishSlideRunner;
            silverfishSlideRunner = null;
            silverfishSlideRunner2.setSlideRunner(flag);
        }
    }

    private IcePathSolverFeature.Board resolveBoard(RoomTransform roomTransform2) {
        HashSet set = new HashSet();
        for (int i = 7; i < 26; i++) {
            for (int j = 7; j < 26; j++) {
                BlockPos pos = roomTransform2.localToWorldPos(new BlockPos(i, 67, j));
                if (WorldUtils.getLoadedBlockState(pos).isAir()) {
                    set.add(pos);
                }
            }
        }
        BlockPos pos2 = roomTransform2.localToWorldPos(new BlockPos(14, 67, 25));
        return !set.contains(pos2) ? null : new IcePathSolverFeature.Board(set, pos2);
    }

    private void handleBoard(IcePathSolverFeature.Board board2, Silverfish silverfish2) {
        if (this.getAuto() && activeSilverfish != silverfish2) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                if (active) {
                    if (player2.position().distanceToSqr(silverfish2.position()) <= 25.0) {
                        return;
                    }
                    active = false;
                }
                if (MinecraftAccessor.getInstance().gui.screen() == null && MinecraftAccessor.getInstance().gui.overlay() == null) {
                    if (silverfishSlideRunner == null) {
                        if (player2.getAbilities().flying || player2.isPassenger() || player2.isInWater() || player2.isInLava() || player2.isUsingItem() || items.size() < 2 || player2.position().distanceToSqr(silverfish2.position()) > 25.0) {
                            return;
                        }
                        BlockPos pos = new BlockPos(silverfish2.getBlockX(), 66, silverfish2.getBlockZ());
                        Vec3 vec = player2.position().add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(player2, null, 1, null), 0.0);
                        if (!this.isSilverfish(silverfish2) && Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, vec, false, 0.0, 0.0F, 28, null) == null) {
                            return;
                        }
                        silverfishSlideRunner = new IcePathSolverFeature.SilverfishSlideRunner(silverfish2);
                    }
                    if (silverfishSlideRunner != null) {
                        silverfishSlideRunner.setBoard(board2);
                    }
                } else {
                    if (silverfishSlideRunner != null) {
                        this.handleText("A screen was opened");
                    }
                }
            }
        }
    }

    public static void handleIcePathSolverFeature(IcePathSolverFeature icePathSolverFeature, boolean flag, int idx, Object obj) {
        if ((idx & 1) != 0) {
            flag = true;
        }
        icePathSolverFeature.handlePathSolver(flag);
    }


    public static final boolean shouldPathSolverDirect() {
        return !INSTANCE.getEnabled();
    }




    private void handleText(String str) {
        handleIcePathSolverFeature(this, false, 1, null);
        active = true;
        NebulaChatLogger.processTextSecondary("Auto Ice Path", str + ". Move more than five blocks from the silverfish and come back to restart.");
    }

    @Subscribe
    private void onPre(HandleKeybindsEvent.Pre pre) {
        if (this.getAuto() && MinecraftAccessor.getInstance().gui.screen() == null && MinecraftAccessor.getInstance().gui.overlay() == null) {
            DungeonRoom dungeonRoom = this.resolveAimState();
            if (dungeonRoom != null) {
                DungeonRoom dungeonRoom2 = dungeonRoom;
                if (dungeonRoom2 == aimState) {
                    DungeonRoomNameUtil unknown = dungeonRoom2.getUnknown();
                    if (Objects.equals(unknown != null ? unknown.getRoomTransform() : null, roomTransform) && this.canDungeonRoom(dungeonRoom2)) {
                        if (silverfishSlideRunner != null) {
                            silverfishSlideRunner.updateSlideRunnerDirect();
                        }
                        return;
                    }
                }
            }
        }
    }

    public static final Unit handlePathSolverNow(boolean flag) {
        if (!flag) {
            INSTANCE.updatePathSolver();
        }
        return Unit.INSTANCE;
    }

    private Number getLineWidth() {
        return (Number) lineWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public static final void setActiveSilverfish(Silverfish silverfish2) {
        activeSilverfish = silverfish2;
    }

    private void handleBoardNow(IcePathSolverFeature.Board board2, Silverfish silverfish2) {
        BlockPos pos = new BlockPos(silverfish2.getBlockX(), 67, silverfish2.getBlockZ());
        if (!board2.getOpenCells().contains(pos)) {
            items = CollectionsKt.emptyList();
            targetPos = null;
        } else {
            if (items.size() >= 2) {
                Vec3 vec = WorldUtils.centerOf((BlockPos) items.get(0));
                Vec3 vec2 = WorldUtils.centerOf((BlockPos) items.get(1));
                if (Math.abs(silverfish2.getX() - vec2.x) + Math.abs(silverfish2.getZ() - vec2.z) <= 0.8) {
                    items = CollectionsKt.drop(items, 1);
                    targetPos = null;
                    return;
                }
                double value = Math.min(vec.x, vec2.x) - 0.8;
                double value2 = Math.max(vec.x, vec2.x) + 0.8;
                double x = silverfish2.getX();
                if ((value <= x) && (x <= value2)) {
                    value = Math.min(vec.z, vec2.z) - 0.8;
                    value2 = Math.max(vec.z, vec2.z) + 0.8;
                    x = silverfish2.getZ();
                    if ((value <= x) && (x <= value2)) {
                        return;
                    }
                }
            }
            if (!Objects.equals(pos, targetPos)) {
                targetPos = pos;
                items = this.filterItems(board2.getOpenCells(), pos, board2.getGoal());
            }
        }
    }


    @Subscribe
    private void onRender3DEvent(Render3DEvent render3DEvent) {
        if (aimState != null) {
            DungeonRoom dungeonRoom = aimState;
            if (this.resolveAimState() == dungeonRoom) {
                DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
                if (Objects.equals(unknown != null ? unknown.getRoomTransform() : null, roomTransform)) {
                    if (silverfish == null) {
                        return;
                    }
                    Silverfish silverfish2 = silverfish;
                    if (silverfish2.isAlive() && !silverfish2.isRemoved()) {
                        Iterable iterable = CollectionsKt.zipWithNext(items);
                        int idx = 0;
                        for (Object item : iterable) {
                            int index = idx++;
                            if (index < 0) {
                                CollectionsKt.throwIndexOverflow();
                            }
                            Pair pair = (Pair) item;
                            BlockPos pos = (BlockPos) pair.component1();
                            BlockPos pos2 = (BlockPos) pair.component2();
                            WorldRender3D.INSTANCE.handleRenderDEventExtra(render3DEvent, WorldUtils.centerOf(pos), WorldUtils.centerOf(pos2), index == 0 ? INSTANCE.getFirstSegmentColor() : INSTANCE.getRemainingPathColor(), INSTANCE.getLineWidth().doubleValue(), !INSTANCE.getThroughWalls());
                        }
                        return;
                    }
                    return;
                }
            }
        }
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private DungeonRoom resolveAimState() {
        if (this.getEnabled() && DungeonBossPhaseTracker.INSTANCE.isActive() && !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive() && MinecraftAccessor.getLevel() != null && MinecraftAccessor.getPlayer() != null) {
            if (Objects.equals(DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().get(DungeonPuzzleType.ICE_PATH), true)) {
                return null;
            } else {
                DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(MinecraftAccessor.getPlayer().blockPosition());
                if (dungeonRoom == null) {
                    return null;
                } else {
                    DungeonRoom dungeonRoom2 = dungeonRoom;
                    if (!Objects.equals(dungeonRoom2.getData().getName(), DungeonPuzzleType.ICE_PATH.getLabel())) {
                        return null;
                    } else {
                        return dungeonRoom2.getCheckmark() != DungeonRoomCheckmark.GREEN && dungeonRoom2.getCheckmark() != DungeonRoomCheckmark.CLEARED && dungeonRoom2.getCheckmark() != DungeonRoomCheckmark.FAILED ? dungeonRoom2 : null;
                    }
                }
            }
        } else {
            return null;
        }
    }

    @Override
    public SettingCategory getSettingCategory() {
        return icePathSolverCategory;
    }


    public static final boolean shouldPathSolverFast() {
        return !INSTANCE.getEnabled();
    }




    private Color getFirstSegmentColor() {
        return (Color) firstSegmentColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }







    public static final boolean canIcePathSolverFeature(IcePathSolverFeature icePathSolverFeature, Silverfish silverfish2) {
        return icePathSolverFeature.isSilverfish(silverfish2);
    }

    public static final Unit handlePathSolverSafe(boolean flag) {
        handleIcePathSolverFeature(INSTANCE, false, 1, null);
        active = false;
        activeSilverfish = null;
        return Unit.INSTANCE;
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(IcePathSolverFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(IcePathSolverFeature.class, "auto", "getAuto()Z", 0), new PropertyReference1Impl(IcePathSolverFeature.class, "firstSegmentColor", "getFirstSegmentColor()Ljava/awt/Color;", 0), new PropertyReference1Impl(IcePathSolverFeature.class, "remainingPathColor", "getRemainingPathColor()Ljava/awt/Color;", 0), new PropertyReference1Impl(IcePathSolverFeature.class, "lineWidth", "getLineWidth()Ljava/lang/Number;", 0), new PropertyReference1Impl(IcePathSolverFeature.class, "throughWalls", "getThroughWalls()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        Object silverfish2 = null;
        Object dungeonRoom = this.resolveAimState();
        if (dungeonRoom == null) {
            this.updatePathSolver();
        } else {
            DungeonRoom dungeonRoom2 = ((DungeonRoom) dungeonRoom);
            DungeonRoomNameUtil unknown = dungeonRoom2.getUnknown();
            if (unknown != null) {
                RoomTransform roomTransform2 = unknown.getRoomTransform();
                if (roomTransform2 != null) {
                    RoomTransform roomTransform3 = roomTransform2;
                    if (aimState != dungeonRoom2 || !Objects.equals(roomTransform, roomTransform3)) {
                        this.updatePathSolver();
                        aimState = dungeonRoom2;
                        roomTransform = roomTransform3;
                    }
                    if (!this.canDungeonRoom(dungeonRoom2)) {
                        board = null;
                        this.updatePathSolverNow();
                        return;
                    }
                    IcePathSolverFeature.Board board2 = board;
                    if (board == null) {
                        IcePathSolverFeature.Board board3 = this.resolveBoard(roomTransform3);
                        if (board3 != null) {
                            IcePathSolverFeature.Board board4 = board3;
                            board = board4;
                            board2 = board4;
                        } else {
                            board2 = null;
                        }
                        if (board2 == null) {
                            return;
                        }
                    }
                    IcePathSolverFeature.Board board5;
                    label121: {
                        board5 = board2;
                        AABB bounds = new AABB((double) dungeonRoom2.getGridX() - 11.0, 67.0, (double) dungeonRoom2.getGridZ() - 11.0, (double) dungeonRoom2.getGridX() + 12.0, 68.0, (double) dungeonRoom2.getGridZ() + 12.0);
                        if (silverfish != null) {
                            Silverfish silverfish3 = silverfish;
                            silverfish2 = silverfish3.isAlive() && !silverfish3.isRemoved() && bounds.intersects(silverfish3.getBoundingBox()) ? silverfish3 : null;
                            if (silverfish2 != null) {
                                break label121;
                            }
                        }
                        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                        Sequence sequence2 = SequencesKt.filter(sequence, IcePathSolverFeature.SilverfishFilter.INSTANCE);
                        Iterator it = sequence2.iterator();
                        dungeonRoom = null;
                        while (it.hasNext()) {
                            Object obj = it.next();
                            Silverfish silverfish4 = (Silverfish) obj;
                            if (silverfish4.isAlive() && !silverfish4.isRemoved()) {
                                dungeonRoom = obj;
                                break;
                            }
                        }
                        silverfish2 = (dungeonRoom);
                    }
                    Silverfish silverfish5 = ((Silverfish) silverfish2);
                    if (silverfish5 == null) {
                        this.updatePathSolverNow();
                        return;
                    }
                    if (silverfish != silverfish5) {
                        this.updatePathSolverNow();
                        silverfish = silverfish5;
                    }
                    this.handleBoardNow(board5, silverfish5);
                    this.handleBoard(board5, silverfish5);
                    return;
                }
            }
            this.updatePathSolver();
        }
    }

    private boolean getThroughWalls() {
        return (Boolean) throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    private boolean canDungeonRoom(DungeonRoom dungeonRoom) {
        return DungeonRoomCatalog.INSTANCE.canHandleCount(dungeonRoom.getGridX() - 10, dungeonRoom.getGridZ() - 10) && DungeonRoomCatalog.INSTANCE.canHandleCount(dungeonRoom.getGridX() - 10, dungeonRoom.getGridZ() + 10) && DungeonRoomCatalog.INSTANCE.canHandleCount(dungeonRoom.getGridX() + 10, dungeonRoom.getGridZ() - 10) && DungeonRoomCatalog.INSTANCE.canHandleCount(dungeonRoom.getGridX() + 10, dungeonRoom.getGridZ() + 10);
    }

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.handlePathSolver(false);
        this.updatePathSolver();
    }

    @Subscribe
    private void onPost(PacketProcessEvent.Post post) {
        if (post.getPacket() instanceof ClientboundPlayerPositionPacket) {
            if (silverfishSlideRunner != null) {
                silverfishSlideRunner.updateSlideRunnerSafe();
            }
        }
    }

    public static final void handleIcePathSolverFeature(IcePathSolverFeature icePathSolverFeature, String str) {
        icePathSolverFeature.handleText(str);
    }

    private boolean isSilverfish(Silverfish silverfish2) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return false;
        } else {
            LocalPlayer player2 = player;
            AABB boundingBox = silverfish2.getBoundingBox();
            return player2.getX() >= boundingBox.minX && player2.getX() < boundingBox.maxX && player2.getZ() >= boundingBox.minZ && player2.getZ() < boundingBox.maxZ && Math.abs(player2.getY() - silverfish2.getY()) < 0.25;
        }
    }

    private Color getRemainingPathColor() {
        return (Color) remainingPathColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private boolean getAuto() {
        return (Boolean) autoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }


    public static final IcePathSolverFeature.Board getBoard() {
        return board;
    }

    private void updatePathSolverNow() {
        handleIcePathSolverFeature(this, false, 1, null);
        activeSilverfish = null;
        silverfish = null;
        targetPos = null;
        items = CollectionsKt.emptyList();
    }

    private List filterItems(Set set, BlockPos pos, BlockPos pos2) {
        if (set.contains(pos) && set.contains(pos2)) {
            ArrayDeque arrayDeque = new ArrayDeque();
            HashMap map = new HashMap();
            arrayDeque.addLast(pos);
            map.put(pos, pos);
            while (!arrayDeque.isEmpty()) {
                BlockPos pos3 = (BlockPos) arrayDeque.removeFirst();
                if (Objects.equals(pos3, pos2)) {
                    ArrayDeque arrayDeque2 = new ArrayDeque();
                    for (BlockPos pos4 = pos2; !Objects.equals(pos4, pos); pos4 = (BlockPos) MapsKt.getValue(map, pos4)) {
                        arrayDeque2.addFirst(pos4);
                    }
                    arrayDeque2.addFirst(pos);
                    return CollectionsKt.toList(arrayDeque2);
                }
                for (Direction direction : Plane.HORIZONTAL) {
                    BlockPos pos5 = pos3;
                    while (set.contains(pos5.relative(direction))) {
                        pos5 = pos5.relative(direction);
                    }
                    if (!map.containsKey(pos5)) {
                        map.put(pos5, pos3);
                        arrayDeque.addLast(pos5);
                    }
                }
            }
            return CollectionsKt.emptyList();
        } else {
            return CollectionsKt.emptyList();
        }
    }

    public static final List collectItems(IcePathSolverFeature icePathSolverFeature, Set set, BlockPos pos, BlockPos pos2) {
        return icePathSolverFeature.filterItems(set, pos, pos2);
    }

    public static final class SilverfishSlideRunner {

        public final Silverfish silverfish;

        public boolean active;

        public BlockPos targetPos;

        public long lastTimestamp;

        public Integer count;

        public final long activeLastTimestamp;

        public Vec3 targetPosition;

        public BlockPos activeTargetPos;

        public Vec3 activeTargetPosition;

        public long currentLastTimestamp;

        public boolean currentActive;

        public Rotation rotation;

        public Rotation activeRotation;

        public Rotation currentRotation;

        public boolean primaryActive;

        public Rotation primaryRotation;

        public boolean secondaryActive;

        public boolean cachedActive;

        public long primaryLastTimestamp;

        public double threshold;

        public Vec3 currentTargetPosition;

        public SilverfishSlideRunner(Silverfish silverfish2) {
            this.silverfish = silverfish2;
            this.active = !IcePathSolverFeature.canIcePathSolverFeature(IcePathSolverFeature.INSTANCE, this.silverfish);
            this.activeLastTimestamp = System.nanoTime();
            this.targetPosition = this.silverfish.position();
            this.primaryLastTimestamp = System.nanoTime();
            this.threshold = Double.POSITIVE_INFINITY;
        }

        public final void setBoard(IcePathSolverFeature.Board board2) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            this.rotation = null;
            if (!player.getAbilities().flying && !player.isPassenger() && !player.isInWater() && !player.isInLava() && !player.isUsingItem() && (this.active || !(Math.abs(player.getY() - this.silverfish.getY()) > 1.0))) {
                BlockPos pos = new BlockPos(this.silverfish.getBlockX(), 67, this.silverfish.getBlockZ());
                if (!board2.getOpenCells().contains(pos)) {
                    IcePathSolverFeature.handleIcePathSolverFeature(IcePathSolverFeature.INSTANCE, "The silverfish left the ice board");
                } else if (this.active) {
                    this.updateSlideRunner();
                } else {
                    long nowNanos = System.nanoTime();
                    Vec3 vec = this.silverfish.position();
                    boolean flag = vec.subtract(this.targetPosition).horizontalDistance() > 0.01;
                    this.targetPosition = vec;
                    boolean matched = this.activeTargetPosition != null && Objects.equals(pos, this.activeTargetPos) && !flag;
                    if (this.currentTargetPosition != null) {
                        Vec3 currentTargetPosition2 = this.currentTargetPosition;
                        if (vec.subtract(currentTargetPosition2).horizontalDistance() <= 0.1 && !matched) {
                            return;
                        }
                        this.currentTargetPosition = null;
                        this.primaryLastTimestamp = nowNanos;
                        this.threshold = Double.POSITIVE_INFINITY;
                    }
                    MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
                    if (flag && this.activeTargetPosition == null) {
                        this.activeTargetPos = null;
                    }
                    Vec3 activeTargetPosition2 = this.activeTargetPosition;
                    if (activeTargetPosition2 != null) {
                        if (vec.subtract(activeTargetPosition2).horizontalDistance() > 0.1) {
                            this.currentActive = true;
                        }
                        if (flag) {
                            this.primaryLastTimestamp = nowNanos;
                        }
                        if (matched) {
                            this.activeTargetPosition = null;
                            this.activeTargetPos = null;
                            this.threshold = Double.POSITIVE_INFINITY;
                            this.primaryLastTimestamp = nowNanos;
                        } else if (!this.currentActive && nowNanos - this.currentLastTimestamp > 2000000000L) {
                            this.handleText("The silverfish did not move after the hit");
                            return;
                        }
                        if (this.primaryActive) {
                            player.setSprinting(false);
                            if (this.currentActive) {
                                IcePathSolverFeature.setActiveSilverfish(this.silverfish);
                                IcePathSolverFeature.handleIcePathSolverFeature(IcePathSolverFeature.INSTANCE, false, 1, null);
                            }
                            return;
                        }
                    }
                    if (this.activeTargetPosition == null && !flag) {
                        if (Objects.equals(pos, board2.getGoal())) {
                            IcePathSolverFeature.handleIcePathSolverFeature(IcePathSolverFeature.INSTANCE, false, 1, null);
                            return;
                        }
                        if (this.activeTargetPos == null) {
                            List list = IcePathSolverFeature.collectItems(IcePathSolverFeature.INSTANCE, board2.getOpenCells(), pos, board2.getGoal());
                            BlockPos orNull = (BlockPos) CollectionsKt.getOrNull(list, 1);
                            if (orNull == null) {
                                IcePathSolverFeature.handleIcePathSolverFeature(IcePathSolverFeature.INSTANCE, "No remaining Ice Path route");
                                return;
                            }
                            this.activeTargetPos = orNull;
                            IcePathSolverFeature.SilverfishSlideRunner silverfishSlideRunner2 = this;
                            orNull = (BlockPos) CollectionsKt.getOrNull(list, 2);
                            Rotation rotation2;
                            if (orNull != null) {
                                BlockPos pos2 = orNull;
                                rotation2 = this.resolveRotation(this.activeTargetPos, pos2);
                                silverfishSlideRunner2 = this;
                            } else {
                                rotation2 = null;
                            }
                            silverfishSlideRunner2.currentRotation = rotation2;
                        }
                        this.rotation = this.resolveRotation(pos, this.activeTargetPos);
                    }
                    double horizDist = vec.subtract(player.position()).horizontalDistance();
                    if (horizDist + 0.05 < this.threshold) {
                        this.threshold = horizDist;
                        this.primaryLastTimestamp = nowNanos;
                    }
                    if (nowNanos - this.primaryLastTimestamp <= 5000000000L) {
                        BlockPos activeTargetPos2 = this.activeTargetPos;
                        Rotation currentRotation2 = this.currentRotation;
                        if (this.activeTargetPosition != null && activeTargetPos2 != null && currentRotation2 != null && player.getBlockX() == activeTargetPos2.getX() && player.getBlockZ() == activeTargetPos2.getZ()) {
                            player.setSprinting(false);
                            this.handleRotation(currentRotation2);
                        } else {
                            Rotation rotation3 = this.rotation;
                            if (rotation3 != null && player.getBlockX() == this.silverfish.getBlockX() && player.getBlockZ() == this.silverfish.getBlockZ()) {
                                player.setSprinting(false);
                                this.handleRotation(rotation3);
                                if (!this.canRotation(rotation3)) {
                                    this.rotation = null;
                                }
                            } else {
                                this.rotation = null;
                                if (this.activeRotation == null) {
                                    player.setSprinting(false);
                                } else {
                                    Rotation activeRotation2 = this.activeRotation;
                                    this.handleRotation(activeRotation2);
                                    boolean matched2 = this.canRotation(activeRotation2);
                                    boolean matched3 = matched2 && horizDist > 2.0;
                                    if (!matched3) {
                                        player.setSprinting(false);
                                    }
                                    MovementController.OverrideClientInput.setExclusiveInputsDefault(MovementController.OverrideClientInput.INSTANCE, matched2, false, false, false, false, false, matched3, 62, null);
                                }
                            }
                        }
                    } else if (this.activeTargetPosition != null) {
                        this.handleText("The silverfish slide stalled");
                    } else {
                        IcePathSolverFeature.handleIcePathSolverFeature(IcePathSolverFeature.INSTANCE, "Could not make progress");
                    }
                }
            } else {
                IcePathSolverFeature.handleIcePathSolverFeature(IcePathSolverFeature.INSTANCE, "Your movement was interrupted");
            }
        }

        private Rotation resolveRotation(BlockPos pos, BlockPos pos2) {
            return new Rotation(Rotation.COMPANION.resolveRotationSecondary(WorldUtils.centerOf(pos2), WorldUtils.centerOf(pos)).getYaw(), 90.0F);
        }

        private void updateSlideRunner() {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            this.rotation = null;
            player.setSprinting(false);
            MovementController.OverrideClientInput.setExclusiveInputsDefault(MovementController.OverrideClientInput.INSTANCE, false, false, false, false, false, true, false, 95, null);
            long nowNanos = System.nanoTime();
            if (this.targetPos != null) {
                if (nowNanos - this.lastTimestamp > 2000000000L) {
                    IcePathSolverFeature.handleIcePathSolverFeature(IcePathSolverFeature.INSTANCE, "No etherwarp confirmation within two seconds");
                }
            } else if (nowNanos - this.activeLastTimestamp > 5000000000L) {
                IcePathSolverFeature.handleIcePathSolverFeature(IcePathSolverFeature.INSTANCE, "Could not etherwarp onto the silverfish's block");
            } else if (!DungeonSwapQueue.INSTANCE.isEntry() && !HotbarSwapManager.INSTANCE.isState()) {
                if (!this.canItemStack(player.getInventory().getSelectedItem())) {
                    Iterable intRange = new IntRange(0, 8);
                    Iterator it = intRange.iterator();
                    Object obj;
                    obj = null;
                    while (it.hasNext()) {
                            Object item = it.next();
                            int idx = ((Number) item).intValue();
                            if (!this.canItemStack(player.getInventory().getItem(idx))) {
                                continue;
                            }
                            obj = (Integer) item;
                            break;
                        }
                    if (obj != null) {
                        int index = ((Number)(obj)).intValue();
                        if (this.count == null) {
                            this.count = player.getInventory().getSelectedSlot();
                        }
                        DungeonSwapQueue.invokeWithDefaults(DungeonSwapQueue.INSTANCE, index, null, 2, null);
                    } else {
                        IcePathSolverFeature.handleIcePathSolverFeature(IcePathSolverFeature.INSTANCE, "No etherwarp AOTV or AOTE in your hotbar");
                    }
                } else if (MovementController.INSTANCE.isMovementLocked() && player.isShiftKeyDown()) {
                    Rotation rotation2;
                    label72: {
                        BlockPos pos = new BlockPos(this.silverfish.getBlockX(), 66, this.silverfish.getBlockZ());
                        Vec3 vec = player.position().add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(player, null, 1, null), 0.0);
                        if (this.primaryRotation != null) {
                            Rotation primaryRotation2 = this.primaryRotation;
                            rotation2 = RaycastUtil.canEtherwarpToBlockDefault(RaycastUtil.INSTANCE, primaryRotation2, pos, vec, 0.0F, 8, null) ? primaryRotation2 : null;
                            if (rotation2 != null) {
                                break label72;
                            }
                        }
                        rotation2 = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, vec, false, 0.0, 0.0F, 28, null);
                        if (rotation2 == null) {
                            IcePathSolverFeature.handleIcePathSolverFeature(IcePathSolverFeature.INSTANCE, "The block under the silverfish is no longer visible");
                            return;
                        }
                    }
                    Rotation rotation3 = rotation2;
                    this.handleRotation(rotation3);
                }
            }
        }

        private boolean canItemStack(ItemStack stack) {
            if (!stack.isEmpty() && (Objects.equals(SkyBlockItemUtils.resolveText(stack), "ASPECT_OF_THE_VOID") || Objects.equals(SkyBlockItemUtils.resolveText(stack), "ASPECT_OF_THE_END"))) {
                CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(stack);
                if ((compoundTag != null) && (compoundTag.getIntOr("ethermerge", 0) == 1)) {
                    return true;
                }
            }
            return false;
        }

        private void updateSlideRunnerNow() {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                if (this.primaryRotation != null) {
                    Rotation primaryRotation2 = this.primaryRotation;
                    if (this.silverfish.isAlive() && !this.silverfish.isRemoved()) {
                        if (this.targetPos == null && !DungeonSwapQueue.INSTANCE.isEntry() && !HotbarSwapManager.INSTANCE.isState() && !MinecraftAccessor.getInstance().gameMode.isDestroying() && !player2.isHandsBusy() && !player2.isUsingItem() && this.canItemStack(player2.getInventory().getSelectedItem()) && MovementController.INSTANCE.isMovementLocked() && player2.isShiftKeyDown()) {
                            if (this.canRotation(primaryRotation2)) {
                                BlockPos pos = new BlockPos(this.silverfish.getBlockX(), 66, this.silverfish.getBlockZ());
                                if (RaycastUtil.canEtherwarpToBlockDefault(RaycastUtil.INSTANCE, Rotation.COMPANION.getRotationSecondary(), pos, null, 0.0F, 12, null)) {
                                    this.targetPos = pos;
                                    this.lastTimestamp = System.nanoTime();
                                    MinecraftAccessor.getInstance().gameMode.useItem(player2, InteractionHand.MAIN_HAND);
                                }
                            }
                        }
                    }
                }
            }
        }

        public final void updateSlideRunnerSafe() {
            if (this.targetPos != null) {
                BlockPos targetPos2 = this.targetPos;
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    LocalPlayer player2 = player;
                    Vec3 vec = WorldUtils.bottomCenterOf(targetPos2.above());
                    if (!(player2.position().subtract(vec).horizontalDistance() > 0.15) && !(Math.abs(player2.getY() - vec.y) > 0.25) && this.silverfish.getBlockX() == targetPos2.getX() && this.silverfish.getBlockZ() == targetPos2.getZ()) {
                        this.targetPos = null;
                        this.active = false;
                        this.targetPosition = this.silverfish.position();
                        this.primaryLastTimestamp = System.nanoTime();
                        this.setSlideRunner(false);
                    } else {
                        IcePathSolverFeature.handleIcePathSolverFeature(IcePathSolverFeature.INSTANCE, "Etherwarp missed the center of the silverfish's block");
                    }
                }
            }
        }

        private void handlePlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, BlockPos pos) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            MovementController.OverrideClientInput.setExclusiveInputsDefault(MovementController.OverrideClientInput.INSTANCE, false, false, false, false, false, true, false, 95, null);
            if (player.isCrouching()) {
                double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;
                int idx = 0;
                int index = 0;
                Integer[] intVals = new Integer[] { 0, 1, -1 };
                Iterator it = CollectionsKt.listOf(intVals).iterator();
                while (it.hasNext()) {
                    int index2 = ((Number) it.next()).intValue();
                    Integer[] intVals2 = new Integer[] { 0, 1, -1 };
                    Iterator it2 = CollectionsKt.listOf(intVals2).iterator();
                    while (it2.hasNext()) {
                        int index3 = ((Number) it2.next()).intValue();
                        Vec3 vec2 = index2 == 0 && index3 == 0 ? vec : this.resolvePosition(playerPhysicsSimulator, index2, index3);
                        if (vec2 != null) {
                            Vec3 vec3 = vec2;
                            double value = vec3.subtract(this.silverfish.position()).horizontalDistanceSqr() + (this.isPosition(vec3, pos) ? 0.0 : 1.0);
                            if (value < POSITIVE_INFINITY) {
                                POSITIVE_INFINITY = value;
                                idx = index2;
                                index = index3;
                            }
                        }
                    }
                }
                MovementController.OverrideClientInput.setExclusiveInputsDefault(MovementController.OverrideClientInput.INSTANCE, idx > 0, idx < 0, index > 0, index < 0, false, true, false, 80, null);
            }
        }

        private Vec3 resolvePosition(PlayerPhysicsSimulator playerPhysicsSimulator, int idx, int index) {
            BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
            PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator.getPositionPrimary();
            for (int i = 0; i < 60; i++) {
                positionPrimary.setSecondaryFactor(i == 0 ? (float) idx : 0.0F);
                positionPrimary.setAlternateFactor(i == 0 ? (float) index : 0.0F);
                positionPrimary.setDirectEnabled(i == 0 && (idx != 0 || index != 0));
                positionPrimary.setInternalEnabled(false);
                positionPrimary.setExtendedEnabled(false);
                positionPrimary.processTargetExtended();
                if (!Objects.equals(BlockPos.containing(positionPrimary.getPosition()), pos)) {
                    return null;
                }
                if (positionPrimary.getSecondaryPosition().horizontalDistance() < 0.003) {
                    break;
                }
            }
            return positionPrimary.getPosition();
        }

        private boolean isPosition(Vec3 vec, BlockPos pos) {
            double value = pos.getX() == this.silverfish.getBlockX() ? vec.x - ((double) this.silverfish.getBlockX() + 0.5) : vec.z - ((double) this.silverfish.getBlockZ() + 0.5);
            return Math.abs(value) <= 0.15;
        }

        private void handleRotation(Rotation rotation2) {
            if (!Objects.equals(this.primaryRotation, rotation2) || !RotationController.INSTANCE.isRunning() && !this.secondaryActive) {
                if (!RotationController.INSTANCE.isRunning() || this.cachedActive) {
                    this.cachedActive = true;
                    this.primaryRotation = rotation2;
                    this.secondaryActive = false;
                    RotationController.invokeWithDefaults(RotationController.INSTANCE, new ExactAim(rotation2), new AimSettings(0.2, true, false, null, null, ((Runnable) () -> IcePathSolverFeature.SilverfishSlideRunner.handleSilverfishSlideRunner(this, rotation2)), 24, null), false, 4, null);
                }
            }
        }

        private boolean canRotation(Rotation rotation2) {
            return this.secondaryActive && Objects.equals(this.primaryRotation, rotation2);
        }

        private void handleText(String str) {
            Vec3 vec = this.silverfish.position();
            Vec3 activeTargetPosition2 = this.activeTargetPosition;
            BlockPos activeTargetPos2 = this.activeTargetPos;
            Vec3 vec2 = vec;
            NebulaChatLogger.logText("Auto Ice Path", str + ": fish=" + vec2 + ", endpoint=" + activeTargetPos2 + ", hitFrom=" + activeTargetPosition2);
            this.currentTargetPosition = this.silverfish.position();
            this.rotation = null;
            this.setSlideRunner(false);
            NebulaChatLogger.processText("Auto Ice Path: " + str + ". Waiting for the silverfish to move.");
        }

        public final void updateSlideRunnerDirect() {
            if (this.active) {
                this.updateSlideRunnerNow();
            } else if (this.rotation != null) {
                Rotation rotation2 = this.rotation;
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    LocalPlayer player2 = player;
                    if (this.activeTargetPosition == null && this.silverfish.isAlive() && !this.silverfish.isRemoved() && player2.onGround()) {
                        if (!(this.silverfish.position().subtract(this.targetPosition).horizontalDistance() > 0.01)) {
                            if (!DungeonSwapQueue.INSTANCE.isEntry() && !HotbarSwapManager.INSTANCE.isState() && !MinecraftAccessor.getInstance().gameMode.isDestroying() && !player2.isHandsBusy() && !player2.isUsingItem()) {
                                if (this.canRotation(rotation2)) {
                                    if (this.activeTargetPos != null) {
                                        BlockPos activeTargetPos2 = this.activeTargetPos;
                                        PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(MinecraftAccessor.getLevel(), player2);
                                        playerPhysicsSimulator.applyPlayer(player2);
                                        Vec3 vec = this.resolvePosition(playerPhysicsSimulator, 0, 0);
                                        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                                        if ((hitResult instanceof EntityHitResult ? (hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null).getEntity() : null) == this.silverfish && vec != null && this.isPosition(vec, activeTargetPos2)) {
                                            MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
                                            InputController.INSTANCE.leftClick();
                                            this.activeRotation = rotation2;
                                            BlockPos activeTargetPos3 = this.activeTargetPos;
                                            IcePathSolverFeature.Board board2 = IcePathSolverFeature.getBoard();
                                            this.primaryActive = Objects.equals(activeTargetPos3, board2 != null ? board2.getGoal() : null);
                                            this.activeTargetPosition = this.silverfish.position();
                                            this.currentLastTimestamp = System.nanoTime();
                                            this.primaryLastTimestamp = this.currentLastTimestamp;
                                            this.currentActive = false;
                                            this.threshold = Double.POSITIVE_INFINITY;
                                            this.rotation = null;
                                        } else {
                                            this.handlePlayerPhysicsSimulator(playerPhysicsSimulator, vec, activeTargetPos2);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        public final void setSlideRunner(boolean flag) {
            if (this.cachedActive) {
                RotationController.INSTANCE.stopTask();
            }
            this.cachedActive = false;
            this.primaryRotation = null;
            this.secondaryActive = false;
            MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
            if (flag) {
                Integer count2 = this.count;
                this.count = null;
                if (count2 != null && MinecraftAccessor.getPlayer() != null && (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != count2 || DungeonSwapQueue.INSTANCE.isEntry())) {
                    DungeonSwapQueue.invokeWithDefaults(DungeonSwapQueue.INSTANCE, count2, null, 2, null);
                }
            }
        }

        public static final void handleSilverfishSlideRunner(IcePathSolverFeature.SilverfishSlideRunner silverfishSlideRunner2, Rotation rotation2) {
            if (Objects.equals(silverfishSlideRunner2.primaryRotation, rotation2)) {
                silverfishSlideRunner2.secondaryActive = true;
            }
        }
    }

    public static final class Board {

        public final Set openCells;

        public final BlockPos goal;

        public final Set getOpenCells() {
            return this.openCells;
        }

        public Board(Set openCells2, BlockPos goal2) {
            this.openCells = openCells2;
            this.goal = goal2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof IcePathSolverFeature.Board)) {
                return false;
            } else {
                IcePathSolverFeature.Board board2 = (IcePathSolverFeature.Board) other;
                return (Objects.equals(this.openCells, board2.openCells)) && (Objects.equals(this.goal, board2.goal));
            }
        }

        @Override
        public String toString() {
            return "Board(openCells=" + this.openCells + ", goal=" + this.goal + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.openCells.hashCode();
            return idx * 31 + this.goal.hashCode();
        }

        public final BlockPos getGoal() {
            return this.goal;
        }
    }

    public static final class SilverfishFilter implements Function1 {

        public static final IcePathSolverFeature.SilverfishFilter INSTANCE = new IcePathSolverFeature.SilverfishFilter();

        public final Boolean canSilverfishFilter(Object obj) {
            return obj instanceof Silverfish;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canSilverfishFilter(obj);
        }
    }
}
