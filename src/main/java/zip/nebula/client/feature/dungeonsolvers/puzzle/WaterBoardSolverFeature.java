package zip.nebula.client.feature.dungeonsolvers.puzzle;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.io.BufferedReader;
import java.io.Closeable;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.io.CloseableKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.math.MathKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.Charsets;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.NebulaClient;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.WorldEvents.ChunkEvent;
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
import zip.nebula.client.mixins.world.MixinMultiPlayerGameMode;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockPredictionHelper;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import net.minecraft.world.InteractionResult;
public final class WaterBoardSolverFeature implements FeatureBase {

    public static final WaterBoardSolverFeature INSTANCE = new WaterBoardSolverFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] { new PropertyReference1Impl(WaterBoardSolverFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(WaterBoardSolverFeature.class, "solutionDataset", "getSolutionDataset()I", 0), new PropertyReference1Impl(WaterBoardSolverFeature.class, "auto", "getAuto()Z", 0), new PropertyReference1Impl(WaterBoardSolverFeature.class, "autoMode", "getAutoMode()I", 0), new PropertyReference1Impl(WaterBoardSolverFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0), new PropertyReference1Impl(WaterBoardSolverFeature.class, "nextColor", "getNextColor()Ljava/awt/Color;", 0), new PropertyReference1Impl(WaterBoardSolverFeature.class, "remainingColor", "getRemainingColor()Ljava/awt/Color;", 0), new PropertyReference1Impl(WaterBoardSolverFeature.class, "showLines", "getShowLines()Z", 0), new PropertyReference1Impl(WaterBoardSolverFeature.class, "lineWidth", "getLineWidth()Ljava/lang/Number;", 0), new PropertyReference1Impl(WaterBoardSolverFeature.class, "throughWalls", "getThroughWalls()Z", 0) };

    public static final SettingCategory waterBoardSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonSolversModule.INSTANCE.getConfigManager(), "Water Board Solver", null, 2, null);

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Water Board Solver", null, null, ((kotlin.jvm.functions.Function1) boolVal -> WaterBoardSolverFeature.handleBoardSolver(((java.lang.Boolean) boolVal).booleanValue())), 12, null);

    public static final DropdownSetting solutionDatasetDelegate;

    public static final ToggleSetting autoSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Water", null, ((kotlin.jvm.functions.Function0) WaterBoardSolverFeature::shouldBoardSolverFast), ((kotlin.jvm.functions.Function1) boolVal -> WaterBoardSolverFeature.handleBoardSolverSafe(((java.lang.Boolean) boolVal).booleanValue())), 4, null);

    public static final DropdownSetting autoModeDelegate;

    public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, ((kotlin.jvm.functions.Function0) WaterBoardSolverFeature::shouldBoardSolverFallback), null, 324, null);

    public static final ColorSetting nextColorSetting = FeatureBase.colorSettingWithDefaults(INSTANCE, Color.GREEN, "Next Lever Color", null, ((kotlin.jvm.functions.Function0) WaterBoardSolverFeature::shouldBoardSolverNow), null, 20, null);

    public static final ColorSetting remainingColorSetting = FeatureBase.colorSettingWithDefaults(INSTANCE, Color.ORANGE, "Remaining Levers Color", null, ((kotlin.jvm.functions.Function0) WaterBoardSolverFeature::shouldBoardSolverSafe), null, 20, null);

    public static final ToggleSetting showLinesSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Connecting Lines", null, ((kotlin.jvm.functions.Function0) WaterBoardSolverFeature::shouldBoardSolverCached), null, 20, null);

    public static final SliderSetting lineWidthSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 2.0, "Line Width", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) WaterBoardSolverFeature::shouldBoardSolverActive), null, 324, null);

    public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Render Through Walls", null, ((kotlin.jvm.functions.Function0) WaterBoardSolverFeature::shouldBoardSolverNext), null, 20, null);

    public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) WaterBoardSolverFeature::buildMapEntriesByKeyNow));

    public static final Lazy activeLazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) WaterBoardSolverFeature::buildMapEntriesByKeyDirect));

    public static final WaterBoardSolverFeature.WaterBoardRunner waterBoardRunner = new WaterBoardSolverFeature.WaterBoardRunner();

    public static DungeonRoom aimState;

    public static RoomTransform roomTransform;

    public static WaterBoardSolverFeature.WaterBoardPlan waterBoardPlan;

    public static Map entriesByKey = MapsKt.emptyMap();

    public static final Map ENTRIES_BY_KEY = new LinkedHashMap();

    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));

    public static WaterBoardSolverFeature.Action action;

    public static BlockPos targetPos;

    public static Integer count;

    public static boolean active;

    public static Integer activeCount;

    public static BlockPos activeTargetPos;

    public static boolean currentActive;

    public static boolean primaryActive;

    public static boolean secondaryActive;

    public static int counter;

    public static String label;

    @Subscribe
    public final void onPre(HandleKeybindsEvent.Pre pre) {
        if (this.isBoardSolverNow() && MinecraftAccessor.getInstance().gui.screen() == null && MinecraftAccessor.getInstance().gui.overlay() == null) {
            if (action == null && targetPos == null && !DungeonSwapQueue.INSTANCE.isEntry() && !HotbarSwapManager.INSTANCE.isState()) {
                if (!MinecraftAccessor.getInstance().gameMode.isDestroying() && !MinecraftAccessor.getPlayer().isHandsBusy()) {
                    if (roomTransform != null) {
                        RoomTransform roomTransform2 = roomTransform;
                        if (this.canRoomTransform(roomTransform2)) {
                            if (waterBoardPlan != null) {
                                WaterBoardSolverFeature.WaterBoardPlan waterBoardPlan2 = waterBoardPlan;
                                WaterBoardSolverFeature.Action action2 = (WaterBoardSolverFeature.Action) CollectionsKt.firstOrNull(waterBoardPlan2.getItems());
                                if (action2 != null) {
                                    WaterBoardSolverFeature.Action action3 = action2;
                                    BlockPos pos = roomTransform2.localToWorldPos(action3.getLever().getTargetPos());
                                    if (!active) {
                                        if (!this.isBoardSolver()) {
                                            activeCount = null;
                                            return;
                                        }
                                        if (activeCount == null) {
                                            return;
                                        }
                                        int idx = activeCount;
                                        if (MinecraftAccessor.getPlayer().tickCount - idx < 3) {
                                            return;
                                        }
                                        active = true;
                                        count = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
                                    }
                                    MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
                                    Vec3 vec = MinecraftAccessor.getPlayer().position().add(0.0, 1.62, 0.0);
                                    if (this.resolveBlockHitResult(pos, vec) == null) {
                                        this.handleAction(action3, (WaterBoardSolverFeature.Action) CollectionsKt.getOrNull(waterBoardPlan2.getItems(), 1), roomTransform2);
                                    } else if (!MovementController.INSTANCE.isMovementLocked() && !MinecraftAccessor.getPlayer().isShiftKeyDown()) {
                                        BlockHitResult blockHitResult = this.resolveBlockHitResult(pos, MinecraftAccessor.getPlayer().getEyePosition());
                                        if (blockHitResult != null) {
                                            BlockHitResult blockHitResult2 = blockHitResult;
                                            if (this.getAutoMode() == 0) {
                                                if (!this.canBlockPos(pos, false, new BlockAim(pos, 4.5))) {
                                                    return;
                                                }
                                                HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                                                BlockHitResult blockHitResult3 = hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null;
                                                if ((blockHitResult3 != null ? blockHitResult3.getType() : null) != Type.BLOCK || !Objects.equals(blockHitResult3.getBlockPos(), pos)) {
                                                    this.updateBoardSolverSafe();
                                                    return;
                                                }
                                            }
                                            if (waterBoardPlan2.resolveAction(action3, ServerTickTracker.INSTANCE.getTotalServerTicks()) <= 0L) {
                                                action = action3;
                                                timeoutTimer.reset();
                                                if (this.getAutoMode() == 0) {
                                                    InputController.INSTANCE.rightClick();
                                                } else if (!(PlayerInteractionUtil.interactBlockDefault(blockHitResult2, null, 2, null) instanceof Success)) {
                                                    this.handleText("Could not interact with the next lever");
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private Map buildMapEntriesByKey() {
        Lazy lazy = lazyValue;
        return (Map) lazy.getValue();
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private Number getLineWidth() {
        return (Number) lineWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    public static final Packet resolvePacket(Rotation rotation, int idx) {
        return new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, idx, rotation.getYaw(), rotation.getPitch());
    }

    private int getAutoMode() {
        return ((Number) autoModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue();
    }

    private void updateBoardSolver() {
        waterBoardRunner.handleWaterBoardPlan(waterBoardPlan, action != null);
        handleWaterBoardSolverFeature(this, false, 1, null);
        action = null;
        targetPos = null;
        if (!waterBoardRunner.isActive()) {
            label = null;
        }
        aimState = null;
        roomTransform = null;
        waterBoardPlan = null;
        entriesByKey = MapsKt.emptyMap();
        ENTRIES_BY_KEY.clear();
    }

    private BlockHitResult resolveBlockHitResult(BlockPos pos, Vec3 vec) {
        if (!Objects.equals(WorldUtils.getLoadedBlockState(pos).getBlock(), Blocks.LEVER)) {
            return null;
        } else {
            Rotation rotation = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos, 4.5, vec, true, false, false, false, false, false, false, null, 2032, null);
            if (rotation == null) {
                return null;
            } else {
                Rotation rotation2 = rotation;
                BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, vec, rotation2, 4.5, false, false, false, false, null, 248, null);
                return blockHitResult.getType() == Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), pos) && vec.distanceTo(blockHitResult.getLocation()) <= 4.5 ? blockHitResult : null;
            }
        }
    }

    public static final void handleWaterBoardSolverFeature(WaterBoardSolverFeature waterBoardSolverFeature, BlockPos pos, BlockState blockState) {
        waterBoardSolverFeature.handleBlockPos(pos, blockState);
    }

    public static final boolean shouldBoardSolver() {
        return !INSTANCE.getEnabled();
    }


    public static final Unit handleBoardSolver(boolean flag) {
        if (!flag) {
            INSTANCE.updateBoardSolver();
        }
        return Unit.INSTANCE;
    }

    private void handleBoardSolverNow(boolean flag) {
        activeCount = null;
        try {
            this.updateBoardSolverSafe();
        } finally {
            if (active) {
                MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
                active = false;
            }
        }
        Integer intVal = count;
        count = null;
        if (flag && intVal != null && MinecraftAccessor.getPlayer() != null && (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != intVal || DungeonSwapQueue.INSTANCE.isEntry())) {
            DungeonSwapQueue.invokeWithDefaults(DungeonSwapQueue.INSTANCE, intVal, null, 2, null);
        }
    }




    public static final boolean shouldBoardSolverNow() {
        return !INSTANCE.getEnabled();
    }

    private void handleText(String str) {
        waterBoardRunner.handleWaterBoardPlan(waterBoardPlan, action != null);
        String text = waterBoardRunner.isActive() ? str + ". The board is out of sync and can't be retried this dungeon." : str + ". Toggle Auto Water to retry.";
        if (label == null) {
            NebulaChatLogger.processTextSecondary("Auto Water", text);
        }
        label = text;
        action = null;
        targetPos = null;
        handleWaterBoardSolverFeature(this, false, 1, null);
    }

    private int getSolutionDataset() {
        return ((Number) solutionDatasetDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
    }

    private void handleBlockPos(BlockPos pos, BlockState blockState) {
        WaterBoardSolverFeature.LeverColor leverColor = (WaterBoardSolverFeature.LeverColor) entriesByKey.get(pos);
        if (leverColor != null) {
            WaterBoardSolverFeature.LeverColor leverColor2 = leverColor;
            if (waterBoardPlan != null) {
                WaterBoardSolverFeature.WaterBoardPlan waterBoardPlan2 = waterBoardPlan;
                if (!Objects.equals(blockState.getBlock(), Blocks.LEVER)) {
                    waterBoardPlan2.updateBoardPlan();
                    handleWaterBoardSolverFeature(this, false, 1, null);
                } else {
                    boolean value = (Boolean) blockState.getValue(LeverBlock.POWERED);
                    Boolean boolVal = (Boolean) ENTRIES_BY_KEY.put(leverColor2, value);
                    if (boolVal != null) {
                        boolean flag = boolVal;
                        if (flag != value) {
                            waterBoardPlan2.handleLeverColor(leverColor2, ServerTickTracker.INSTANCE.getTotalServerTicks());
                            if ((action != null ? action.getLever() : null) == leverColor2) {
                                action = null;
                                this.updateBoardSolverSafe();
                            }
                            if (waterBoardPlan2.isActive() || waterBoardPlan2.getItems().isEmpty()) {
                                handleWaterBoardSolverFeature(this, false, 1, null);
                            }
                        }
                    }
                }
            }
        }
    }

    public static final Map buildMapEntriesByKeyNow() {
        return INSTANCE.buildMapEntriesByKey("water-board-solutions.json");
    }

    private Map buildMapEntriesByKey(String str) {
        Map map = null;
        Object obj;
        try {
            obj = this;
            InputStream inputStream = ((Resource) MinecraftAccessor.getInstance().getResourceManager().getResource(NebulaRuntime.resolveNebula("dungeons/" + str)).get()).open();
            Charset UTF_8 = Charsets.UTF_8;
            Reader inputStreamReader = new InputStreamReader(inputStream, UTF_8);
            short mask = 8192;
            Closeable closeable = inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, mask);
            Throwable ex = null;
            try {
                BufferedReader bufferedReader = (BufferedReader) closeable;
                Json json = NebulaRuntime.getJSON();
                String text = TextStreamsKt.readText(bufferedReader);
                json.getSerializersModule();
                map = (Map) json.decodeFromString(new LinkedHashMapSerializer(StringSerializer.INSTANCE, new LinkedHashMapSerializer(StringSerializer.INSTANCE, new LinkedHashMapSerializer(StringSerializer.INSTANCE, new ArrayListSerializer(DoubleSerializer.INSTANCE)))), text);
            } catch (Throwable throwable) {
                ex = throwable;
                throw throwable;
            } finally {
                CloseableKt.closeFinally(closeable, ex);
            }
            Map map2 = new LinkedHashMap(MapsKt.mapCapacity(map.size()));
            Iterable entries = map.entrySet();
            Map map3 = map2;
            for (Object item : entries) {
                Entry entry = (Entry) item;
                Object key = entry.getKey();
                Entry entry2 = (Entry) item;
                Object item4 = key;
                Map value = (Map) entry2.getValue();
                Map map4 = new LinkedHashMap(MapsKt.mapCapacity(value.size()));
                Iterable entries2 = value.entrySet();
                Map map5 = map4;
                for (Object item2 : entries2) {
                    Entry entry3 = (Entry) item2;
                    key = entry3.getKey();
                    Entry entry4 = (Entry) item2;
                    Object item5 = key;
                    Map value2 = (Map) entry4.getValue();
                    Collection list = new ArrayList();
                    label127: for (Entry entry5 : ((Iterable<java.util.Map.Entry>)(value2.entrySet()))) {
                        String key2 = (String) entry5.getKey();
                        List value3 = (List) entry5.getValue();
                        Iterable entries3 = WaterBoardSolverFeature.LeverColor.getEntries();
                        for (Object collection : ((Iterable<java.util.Collection>)(entries3))) {
                            Object leverColor = (collection);
                            if (Objects.equals(((WaterBoardSolverFeature.LeverColor) leverColor).getLabel(), key2)) {
                                Object leverColor2 = (collection);
                                entries3 = value3;
                                collection = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries3, 10));
                                for (Object item3 : entries3) {
                                    double value4 = ((Number) item3).doubleValue();
                                    ((Collection) collection).add(new WaterBoardSolverFeature.Action(((WaterBoardSolverFeature.LeverColor) leverColor2), MathKt.roundToInt(value4 * (double) 20)));
                                }
                                Iterable iterable = (List) collection;
                                CollectionsKt.addAll(list, iterable);
                                continue label127;
                            }
                        }
                        throw new NoSuchElementException("Collection contains no element matching the predicate.");
                    }
                    Iterable iterable2 = (List) list;
                    Comparator leverOrderComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         WaterBoardSolverFeature.Action cmpAction2 = (WaterBoardSolverFeature.Action)_cmpA1;
         Comparable cmpTick = cmpAction2.getTick();
         cmpAction2 = (WaterBoardSolverFeature.Action)_cmpB1;
         Comparable cmpComparable = cmpTick;
         return ComparisonsKt.compareValues(cmpComparable, cmpAction2.getTick());
      });
                    List list2 = CollectionsKt.sortedWith(iterable2, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
            int cmpIdx = (leverOrderComparator).compare(_cmpA2, _cmpB2);
            int cmpIdx2;
            if (cmpIdx != 0) {
                cmpIdx2 = cmpIdx;
            } else {
                WaterBoardSolverFeature.Action cmpAction22 = (WaterBoardSolverFeature.Action) _cmpA2;
                Comparable cmpComparable2 = cmpAction22.getLever().ordinal();
                cmpAction22 = (WaterBoardSolverFeature.Action) _cmpB2;
                Comparable cmpComparable22 = cmpComparable2;
                cmpIdx2 = ComparisonsKt.compareValues(cmpComparable22, cmpAction22.getLever().ordinal());
            }
            return cmpIdx2;
        }));
                    map5.put(item5, list2);
                }
                map3.put(item4, map5);
            }
            obj = KotlinResultUtils.of(map3);
        } catch (Throwable throwable2) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable2));
        }
        Throwable ex2 = KotlinResultUtils.exceptionOrNull(obj);
        Object resultVal;
        if (ex2 == null) {
            resultVal = obj;
        } else {
            obj = ex2;
            NebulaClient.INSTANCE.getLOGGER().error("Error loading Water Board solutions from " + str + ".", (Throwable) obj);
            resultVal = MapsKt.emptyMap();
        }
        return (Map) resultVal;
    }

    public static final Unit handleBoardSolverSafe(boolean flag) {
        INSTANCE.updateBoardSolverNow();
        return Unit.INSTANCE;
    }

    @Subscribe
    public final void onUnload(ChunkEvent.Unload unload) {
        Iterable keys = entriesByKey.keySet();
        boolean flag;
        if (keys instanceof Collection && ((Collection) keys).isEmpty()) {
            flag = false;
        } else {
            Iterator it = keys.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                BlockPos pos = (BlockPos) obj;
                if (pos.getX() >> 4 == unload.getChunk().getPos().x() && pos.getZ() >> 4 == unload.getChunk().getPos().z()) {
                    flag = true;
                    break;
                }
            }
        }
        if (flag) {
            if (waterBoardPlan != null) {
                waterBoardPlan.updateBoardPlan();
            }
        }
    }

    @Subscribe
    public final void onLoad(ChunkEvent.Load load) {
        Iterable keys = entriesByKey.keySet();
        boolean flag;
        if (keys instanceof Collection && ((Collection) keys).isEmpty()) {
            flag = false;
        } else {
            Iterator it = keys.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                BlockPos pos = (BlockPos) obj;
                if (pos.getX() >> 4 == load.getChunk().getPos().x() && pos.getZ() >> 4 == load.getChunk().getPos().z()) {
                    flag = true;
                    break;
                }
            }
        }
        if (flag) {
            if (waterBoardPlan != null) {
                waterBoardPlan.updateBoardPlan();
            }
        }
    }

    public static final void handleBoardSolverAlt(int idx) {
        if (idx == counter) {
            secondaryActive = false;
            INSTANCE.updateBoardSolverSafe();
        }
    }

    public static final boolean shouldBoardSolverSafe() {
        return !INSTANCE.getEnabled();
    }

    private boolean isBoardSolver() {
        if (roomTransform == null) {
            return false;
        } else {
            RoomTransform roomTransform2 = roomTransform;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return false;
            } else {
                LocalPlayer player2 = player;
                int y = roomTransform2.localToWorldPos(WaterBoardSolverFeature.WaterFlowGate.WATER.getTargetPos()).above().getY();
                if (player2.onGround() && player2.blockPosition().getY() == y && this.canRoomTransform(roomTransform2)) {
                    Vec3 vec = player2.position().add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(player2, null, 1, null), 0.0);
                    Iterable entries = WaterBoardSolverFeature.WaterFlowGate.getEntries();
                    boolean flag;
                    if (entries instanceof Collection && ((Collection) entries).isEmpty()) {
                        flag = true;
                    } else {
                        for (Object item : entries) {
                            WaterBoardSolverFeature.WaterFlowGate waterFlowGate = (WaterBoardSolverFeature.WaterFlowGate) item;
                            if (Rotation.Companion.applyWithDefaults(Rotation.COMPANION, roomTransform2.localToWorldPos(waterFlowGate.getTargetPos()), vec, false, 0.0, 0.0F, 28, null) == null) {
                                return false;
                            }
                        }
                        flag = true;
                    }
                    return flag;
                } else {
                    return false;
                }
            }
        }
    }

    private void handleRoomTransform(RoomTransform roomTransform2) {
        if (waterBoardRunner.isActive()) {
            WaterBoardSolverFeature.WaterBoardPlan waterBoardPlan2 = new WaterBoardSolverFeature.WaterBoardPlan(CollectionsKt.emptyList());
            waterBoardPlan2.updateBoardPlan();
            waterBoardPlan = waterBoardPlan2;
        } else {
            Iterable entries = WaterBoardSolverFeature.LeverColor.getEntries();
            int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(entries, 10)), 16);
            Map map = new LinkedHashMap(idx);
            for (Object item : entries) {
                WaterBoardSolverFeature.LeverColor leverColor = (WaterBoardSolverFeature.LeverColor) item;
                map.put(roomTransform2.localToWorldPos(leverColor.getTargetPos()), item);
            }
            Map map2 = new LinkedHashMap(MapsKt.mapCapacity(map.size()));
            Iterable entries2 = map.entrySet();
            Map map3 = map2;
            for (Object item2 : entries2) {
                Entry entry = (Entry) item2;
                Object key = entry.getKey();
                Entry entry2 = (Entry) item2;
                Object obj = key;
                BlockPos key2 = (BlockPos) entry2.getKey();
                BlockState loadedBlockState = WorldUtils.getLoadedBlockState(key2);
                map3.put(obj, loadedBlockState);
            }
            Map map4 = map3;
            Iterable values = map3.values();
            boolean matched;
            if (values instanceof Collection && ((Collection) values).isEmpty()) {
                matched = false;
            } else {
                label154: {
                    for (Object item3 : values) {
                        BlockState blockState = (BlockState) item3;
                        if (!Objects.equals(blockState.getBlock(), Blocks.LEVER)) {
                            matched = true;
                            break label154;
                        }
                    }
                    matched = false;
                }
            }
            if (!matched) {
                if ((Boolean) ((BlockState) MapsKt.getValue(map3, roomTransform2.localToWorldPos(WaterBoardSolverFeature.LeverColor.WATER.getTargetPos()))).getValue(LeverBlock.POWERED)) {
                    WaterBoardSolverFeature.WaterBoardPlan waterBoardPlan3 = new WaterBoardSolverFeature.WaterBoardPlan(CollectionsKt.emptyList());
                    waterBoardPlan3.updateBoardPlan();
                    waterBoardPlan = waterBoardPlan3;
                } else {
                    String str;
                    if (Objects.equals(resolveBlockStateSerializer(roomTransform2, 14, 77, 27).getBlock(), Blocks.TERRACOTTA)) {
                        str = "0";
                    } else if (Objects.equals(resolveBlockStateSerializer(roomTransform2, 16, 78, 27).getBlock(), Blocks.EMERALD_BLOCK)) {
                        str = "1";
                    } else if (Objects.equals(resolveBlockStateSerializer(roomTransform2, 14, 78, 27).getBlock(), Blocks.DIAMOND_BLOCK)) {
                        str = "2";
                    } else {
                        if (!Objects.equals(resolveBlockStateSerializer(roomTransform2, 14, 78, 27).getBlock(), Blocks.QUARTZ_BLOCK)) {
                            return;
                        }
                        str = "3";
                    }
                    String text = str;
                    Iterable intRange = new IntRange(0, 4);
                    Collection list = new ArrayList();
                    for (Object item4 : intRange) {
                        int index = ((Number) item4).intValue();
                        if (resolveBlockStateSerializer(roomTransform2, 15, 56, 19 - index).is(BlockTags.WOOL)) {
                            list.add(item4);
                        }
                    }
                    String formatted = KotlinStringUtils.joinToString((List) list, "");
                    if (formatted.length() == 3) {
                        Map map5 = this.getSolutionDataset() == 1 ? this.buildMapEntriesByKeySafe() : this.buildMapEntriesByKey();
                        Map map6 = (Map) map5.get(text);
                        if (map6 != null) {
                            List list2 = (List) map6.get(formatted);
                            if (list2 != null) {
                                List list3 = list2;
                                WaterBoardSolverFeature.WaterBoardPlan waterBoardPlan4 = new WaterBoardSolverFeature.WaterBoardPlan(list3);
                                entriesByKey = map;
                                ENTRIES_BY_KEY.clear();
                                for (Entry entry3 : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                                    BlockPos key3 = (BlockPos) entry3.getKey();
                                    WaterBoardSolverFeature.LeverColor value = (WaterBoardSolverFeature.LeverColor) entry3.getValue();
                                    ENTRIES_BY_KEY.put(value, ((BlockState) MapsKt.getValue(map4, key3)).getValue(LeverBlock.POWERED));
                                }
                                Map map7 = ENTRIES_BY_KEY;
                                LinkedHashMap map8 = new LinkedHashMap();
                                for (Entry entry4 : ((Iterable<java.util.Map.Entry>)(map7.entrySet()))) {
                                    boolean value2 = (Boolean) entry4.getValue();
                                    if (value2) {
                                        map8.put(entry4.getKey(), entry4.getValue());
                                    }
                                }
                                entries2 = map8.keySet();
                                for (Object item5 : entries2) {
                                    WaterBoardSolverFeature.LeverColor leverColor2 = (WaterBoardSolverFeature.LeverColor) item5;
                                    waterBoardPlan4.handleLeverColor(leverColor2, ServerTickTracker.INSTANCE.getTotalServerTicks());
                                }
                                waterBoardPlan = waterBoardPlan4;
                                return;
                            }
                        }
                    }
                }
            }
        }
    }

    public static final boolean shouldBoardSolverDirect() {
        return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
    }

    public static final void handleBoardSolverNowAlt(int idx) {
        if (idx == counter) {
            primaryActive = true;
            secondaryActive = false;
        }
    }

    private static final BlockState resolveBlockStateSerializer(RoomTransform roomTransform2, int idx, int index, int offset) {
        return WorldUtils.getLoadedBlockState(roomTransform2.localToWorldPos(new BlockPos(idx, index, offset)));
    }

    private boolean canRoomTransform(RoomTransform roomTransform2) {
        BlockPos[] posArr = new BlockPos[] { new BlockPos(10, 0, 5), new BlockPos(20, 0, 5), new BlockPos(10, 0, 27), new BlockPos(20, 0, 27) };
        Iterable iterable = CollectionsKt.listOf(posArr);
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = true;
        } else {
            Iterator it = iterable.iterator();
            flag = true;
            while (it.hasNext()) {
                Object obj = it.next();
                BlockPos pos = (BlockPos) obj;
                BlockPos pos2 = roomTransform2.localToWorldPos(pos);
                if (!DungeonRoomCatalog.INSTANCE.canHandleCount(pos2.getX(), pos2.getZ())) {
                    flag = false;
                    break;
                }
            }
        }
        return flag;
    }


    public static final boolean shouldBoardSolverFast() {
        return !INSTANCE.getEnabled();
    }

    private Map buildMapEntriesByKeySafe() {
        Lazy lazy = activeLazyValue;
        return (Map) lazy.getValue();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return waterBoardSolverCategory;
    }











    static {
FeatureBase featureBase = INSTANCE;
        String[] strs = new String[] { "Desco1", "Efficient" };
        solutionDatasetDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Solution Dataset", null, strs, ((kotlin.jvm.functions.Function0) WaterBoardSolverFeature::shouldBoardSolver), null, 36, null);
        featureBase = INSTANCE;
        String[] strs2 = new String[] { "Legit", "Silent" };
        autoModeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Auto Mode", null, strs2, ((kotlin.jvm.functions.Function0) WaterBoardSolverFeature::shouldBoardSolverDirect), ((kotlin.jvm.functions.Function1) number -> WaterBoardSolverFeature.handleBoardSolverSafeAlt(KotlinReflectBridge.unboxInt(number))), 4, null);
    }

    private boolean getThroughWalls() {
        return (Boolean) throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    private boolean isDungeonRoom(DungeonRoom dungeonRoom) {
        return dungeonRoom.getCheckmark() == DungeonRoomCheckmark.GREEN || dungeonRoom.getCheckmark() == DungeonRoomCheckmark.CLEARED || dungeonRoom.getCheckmark() == DungeonRoomCheckmark.FAILED;
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        if (aimState != null) {
            DungeonRoom dungeonRoom = aimState;
            if (roomTransform != null) {
                RoomTransform roomTransform2 = roomTransform;
                if (this.resolveAimState() == dungeonRoom) {
                    DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
                    if (Objects.equals(unknown != null ? unknown.getRoomTransform() : null, roomTransform2) && this.canRoomTransform(roomTransform2)) {
                        if (waterBoardPlan == null) {
                            return;
                        }
                        WaterBoardSolverFeature.WaterBoardPlan waterBoardPlan2 = waterBoardPlan;
                        if (this.getAuto() && label != null) {
                            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, WorldUtils.centerOf(roomTransform2.localToWorldPos(WaterBoardSolverFeature.LeverColor.WATER.getTargetPos())).add(0.0, 2.0, 0.0), NebulaChatLogger.resolveLabelComponent("\u00a7cAuto Water: " + label), null, !this.getThroughWalls(), 1.0, false, 0.0F, null, 228, null);
                        }
                        if (waterBoardPlan2.isActive()) {
                            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, WorldUtils.centerOf(roomTransform2.localToWorldPos(WaterBoardSolverFeature.LeverColor.WATER.getTargetPos())).add(0.0, 1.5, 0.0), NebulaChatLogger.resolveLabelComponent("\u00a7cWater Board out of sync"), null, !this.getThroughWalls(), 1.0, false, 0.0F, null, 228, null);
                            return;
                        }
                        Map map = new LinkedHashMap();
                        long totalServerTicks = ServerTickTracker.INSTANCE.getTotalServerTicks();
                        Iterable items = waterBoardPlan2.getItems();
                        int idx = 0;
                        for (Object item : items) {
                            int index = idx++;
                            if (index < 0) {
                                CollectionsKt.throwIndexOverflow();
                            }
                            WaterBoardSolverFeature.Action action2 = (WaterBoardSolverFeature.Action) item;
                            BlockPos pos = roomTransform2.localToWorldPos(action2.getLever().getTargetPos());
                            BlockState loadedBlockState = WorldUtils.getLoadedBlockState(pos);
                            if (Objects.equals(loadedBlockState.getBlock(), Blocks.LEVER)) {
                                int index2 = ((Number) map.getOrDefault(action2.getLever(), 0)).intValue();
                                map.put(action2.getLever(), index2 + 1);
                                Color color = index == 0 ? INSTANCE.getNextColor() : INSTANCE.getRemainingColor();
                                if (index2 == 0) {
                                    VoxelShape shape = loadedBlockState.getShape(MinecraftAccessor.getLevel(), pos, CollisionContext.of(MinecraftAccessor.getPlayer()));
                                    WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, shape.isEmpty() ? new AABB(pos) : shape.bounds().move(pos), ColorUtil.withAlpha(color, color.getAlpha() / 4), color, INSTANCE.getLineWidth().doubleValue(), !INSTANCE.getThroughWalls(), !INSTANCE.getThroughWalls());
                                }
                                long val = waterBoardPlan2.resolveAction(action2, totalServerTicks);
                                String str = val > 0L ? "\u00a7e" + NebulaRuntime.formatText((double) val / 20.0) + "s" : (index == 0 ? "\u00a7aCLICK" : "\u00a7eNEXT");
                                WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, WorldUtils.centerOf(pos).add(0.0, 0.8 + (double) index2 * 0.5, 0.0), NebulaChatLogger.resolveLabelComponent(str), null, !INSTANCE.getThroughWalls(), 1.0, false, 0.0F, null, 228, null);
                            }
                        }
                        if (this.getShowLines()) {
                            items = CollectionsKt.zipWithNext(CollectionsKt.take(waterBoardPlan2.getItems(), 3));
                            idx = 0;
                            for (Object item2 : items) {
                                int index3 = idx++;
                                if (index3 < 0) {
                                    CollectionsKt.throwIndexOverflow();
                                }
                                Pair pair = (Pair) item2;
                                WaterBoardSolverFeature.Action action3 = (WaterBoardSolverFeature.Action) pair.component1();
                                WaterBoardSolverFeature.Action action4 = (WaterBoardSolverFeature.Action) pair.component2();
                                if (action3.getLever() != action4.getLever()) {
                                    WorldRender3D.INSTANCE.handleRenderDEventExtra(render3DEvent, WorldUtils.centerOf(roomTransform2.localToWorldPos(action3.getLever().getTargetPos())), WorldUtils.centerOf(roomTransform2.localToWorldPos(action4.getLever().getTargetPos())), index3 == 0 ? INSTANCE.getNextColor() : INSTANCE.getRemainingColor(), INSTANCE.getLineWidth().doubleValue(), !INSTANCE.getThroughWalls());
                                }
                            }
                        }
                        return;
                    }
                }
            }
        }
    }

    private boolean isBoardSolverNow() {
        if (this.getAuto() && !waterBoardRunner.isActive() && label == null && aimState != null && this.resolveAimState() == aimState) {
            RoomTransform roomTransform2;
            label62: {
                if (aimState != null) {
                    DungeonRoomNameUtil unknown = aimState.getUnknown();
                    if (unknown != null) {
                        roomTransform2 = unknown.getRoomTransform();
                        break label62;
                    }
                }
                roomTransform2 = null;
            }
            if (Objects.equals(roomTransform2, roomTransform)) {
                boolean flag;
                if (waterBoardPlan == null) {
                    flag = false;
                } else {
                    WaterBoardSolverFeature.WaterBoardPlan waterBoardPlan2 = waterBoardPlan;
                    flag = !waterBoardPlan2.isActive() && !waterBoardPlan2.getItems().isEmpty();
                }
                if (flag) {
                    return true;
                }
            }
        }
        return false;
    }

    private DungeonRoom resolveAimState() {
        if (!this.hasBoardSolver()) {
            return null;
        } else {
            DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(MinecraftAccessor.getPlayer().blockPosition());
            if (dungeonRoom == null) {
                return null;
            } else {
                DungeonRoom dungeonRoom2 = dungeonRoom;
                return Objects.equals(dungeonRoom2.getData().getName(), DungeonPuzzleType.WATER_BOARD.getLabel()) && !INSTANCE.isDungeonRoom(dungeonRoom2) ? dungeonRoom2 : null;
            }
        }
    }

    public static final boolean shouldBoardSolverCached() {
        return !INSTANCE.getEnabled();
    }

    public static final BlockHitResult resolveBlockHitResult(WaterBoardSolverFeature waterBoardSolverFeature, BlockPos pos, Vec3 vec) {
        return waterBoardSolverFeature.resolveBlockHitResult(pos, vec);
    }

    private void updateBoardSolverNow() {
        waterBoardRunner.handleWaterBoardPlan(waterBoardPlan, action != null);
        handleWaterBoardSolverFeature(this, false, 1, null);
        if (!waterBoardRunner.isActive()) {
            label = null;
        }
    }

    public static final boolean shouldBoardSolverActive() {
        return !INSTANCE.getEnabled();
    }

    private boolean hasBoardSolver() {
        return this.getEnabled() && MinecraftAccessor.getLevel() != null && MinecraftAccessor.getPlayer() != null && DungeonBossPhaseTracker.INSTANCE.isActive() && !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive() && !Objects.equals(DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().get(DungeonPuzzleType.WATER_BOARD), true);
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.handleBoardSolverNow(false);
        this.updateBoardSolver();
        waterBoardRunner.updateBoardRunner();
        label = null;
    }

    public static final boolean shouldBoardSolverNext() {
        return !INSTANCE.getEnabled();
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if ((action != null || targetPos != null) && CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
            this.handleText("No server confirmation within two seconds");
        }
        if (!this.isBoardSolverNow() || MinecraftAccessor.getInstance().gui.screen() != null || MinecraftAccessor.getInstance().gui.overlay() != null) {
            handleWaterBoardSolverFeature(this, false, 1, null);
        } else if (!active) {
            activeCount = this.isBoardSolver() ? activeCount != null ? activeCount : MinecraftAccessor.getPlayer().tickCount : null;
        }
    }

    public static void handleWaterBoardSolverFeature(WaterBoardSolverFeature waterBoardSolverFeature, boolean flag, int idx, Object obj) {
        if ((idx & 1) != 0) {
            flag = true;
        }
        waterBoardSolverFeature.handleBoardSolverNow(flag);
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

    private Number getRotationDurationMultiplier() {
        return (Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    private boolean canBlockPos(BlockPos pos, boolean flag, RotationTarget rotationTarget) {
        if (!Objects.equals(activeTargetPos, pos) || currentActive != flag) {
            this.updateBoardSolverSafe();
            activeTargetPos = pos;
            currentActive = flag;
        }
        if (primaryActive) {
            return true;
        } else if (RotationController.INSTANCE.isRunning()) {
            return false;
        } else {
            int idx = counter;
            secondaryActive = true;
            RotationController.invokeWithDefaults(RotationController.INSTANCE, rotationTarget, new AimSettings(this.getRotationDurationMultiplier().doubleValue() * 0.3, false, ((Runnable) () -> WaterBoardSolverFeature.handleBoardSolverAlt(idx)), ((Runnable) () -> WaterBoardSolverFeature.handleBoardSolverNowAlt(idx))), false, 4, null);
            return false;
        }
    }

    private void updateBoardSolverSafe() {
        if (secondaryActive) {
            RotationController.INSTANCE.stopTask();
        }
        secondaryActive = false;
        activeTargetPos = null;
        primaryActive = false;
        int idx = counter++;
    }

    private boolean getAuto() {
        return (Boolean) autoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        if (post.getPacket() instanceof ClientboundPlayerPositionPacket && !active) {
            activeCount = null;
        }
        if (post.getPacket() instanceof ClientboundPlayerPositionPacket && targetPos != null) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (Objects.equals(player != null ? player.blockPosition() : null, targetPos.above())) {
                targetPos = null;
                this.updateBoardSolverSafe();
            } else {
                this.handleText("Etherwarp landed at an unexpected position");
            }
        }
        if (this.hasBoardSolver() && ((aimState != null) && (!this.isDungeonRoom(aimState))) && waterBoardPlan != null) {
            Packet packet = post.getPacket();
            switch ((Object) (packet)) {
               case ClientboundBlockUpdatePacket _ -> {
      this.handleBlockPos(((ClientboundBlockUpdatePacket) packet).getPos(), ((ClientboundBlockUpdatePacket) packet).getBlockState());
               }
               case ClientboundSectionBlocksUpdatePacket _ -> {
      ((ClientboundSectionBlocksUpdatePacket) packet).runUpdates(((java.util.function.BiConsumer) (pos, blockState) -> WaterBoardSolverFeature.handleWaterBoardSolverFeature(this, (BlockPos) pos, (BlockState) blockState)));
               }
               case null, default -> {}
            }
        }
    }

    public static final Unit handleBoardSolverSafeAlt(int idx) {
        INSTANCE.updateBoardSolverNow();
        return Unit.INSTANCE;
    }

    private boolean getShowLines() {
        return (Boolean) showLinesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    private void handleAction(WaterBoardSolverFeature.Action action2, WaterBoardSolverFeature.Action action3, RoomTransform roomTransform2) {
        Pair pair = null;
        ItemStack selectedItem = MinecraftAccessor.getPlayer().getInventory().getSelectedItem();
        if (!this.canItemStack(selectedItem)) {
            Iterable intRange = new IntRange(0, 8);
            Iterator it = intRange.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                    Object item4 = it.next();
                    int idx = ((Number) item4).intValue();
                    if (!INSTANCE.canItemStack(MinecraftAccessor.getPlayer().getInventory().getItem(idx))) {
                        continue;
                    }
                    obj = (Integer) item4;
                    break;
                }
            if (obj != null) {
                int index = ((Number)(obj)).intValue();
                DungeonSwapQueue.invokeWithDefaults(DungeonSwapQueue.INSTANCE, index, null, 2, null);
            } else {
                this.handleText("No etherwarp AOTV or AOTE in your hotbar");
            }
        } else {
            MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, true, null, 95, null);
            if (MovementController.INSTANCE.isMovementLocked() && MinecraftAccessor.getPlayer().isShiftKeyDown()) {
                Vec3 vec = MinecraftAccessor.getPlayer().position().add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(MinecraftAccessor.getPlayer(), null, 1, null), 0.0);
                BlockPos pos = roomTransform2.localToWorldPos(action2.getLever().getTargetPos());
                Iterable entries = WaterBoardSolverFeature.WaterFlowGate.getEntries();
                Collection list = new ArrayList();
                for (Object item : entries) {
                    WaterBoardSolverFeature.WaterFlowGate waterFlowGate = (WaterBoardSolverFeature.WaterFlowGate) item;
                    if (ArraysKt.contains(waterFlowGate.getLeverColorArray(), action2.getLever())) {
                        list.add(item);
                    }
                }
                entries = (List) list;
                list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));
                for (Object item2 : entries) {
                    WaterBoardSolverFeature.WaterFlowGate waterFlowGate2 = (WaterBoardSolverFeature.WaterFlowGate) item2;
                    list.add(TuplesKt.to(waterFlowGate2, roomTransform2.localToWorldPos(waterFlowGate2.getTargetPos())));
                }
                entries = (List) list;
                list = new ArrayList();
                for (Object item3 : entries) {
                    Pair pair2 = (Pair) item3;
                    BlockPos pos2 = (BlockPos) pair2.component2();
                    if (INSTANCE.resolveBlockHitResult(pos, WorldUtils.offsetFromCorner(pos2, 0.5, 2.67, 0.5)) != null) {
                        list.add(item3);
                    }
                }
                Iterable iterable = (List) list;
                Comparator entryComparator = ((java.util.Comparator) (_cmpA3, _cmpB3) -> {
            Pair cmpPair = (Pair) _cmpB3;
            WaterBoardSolverFeature.WaterFlowGate cmpWaterFlowGate = (WaterBoardSolverFeature.WaterFlowGate) cmpPair.component1();
            BlockPos cmpPos = (BlockPos) cmpPair.component2();
            Comparable cmpComparable = (action3) != null && ArraysKt.contains(cmpWaterFlowGate.getLeverColorArray(), (action3).getLever()) && WaterBoardSolverFeature.resolveBlockHitResult(WaterBoardSolverFeature.INSTANCE, (roomTransform2).localToWorldPos((action3).getLever().getTargetPos()), WorldUtils.offsetFromCorner(cmpPos, 0.5, 2.67, 0.5)) != null;
            cmpPair = (Pair) _cmpA3;
            Comparable cmpComparable2 = cmpComparable;
            cmpWaterFlowGate = (WaterBoardSolverFeature.WaterFlowGate) cmpPair.component1();
            cmpPos = (BlockPos) cmpPair.component2();
            return ComparisonsKt.compareValues(cmpComparable2, (action3) != null && ArraysKt.contains(cmpWaterFlowGate.getLeverColorArray(), (action3).getLever()) && WaterBoardSolverFeature.resolveBlockHitResult(WaterBoardSolverFeature.INSTANCE, (roomTransform2).localToWorldPos((action3).getLever().getTargetPos()), WorldUtils.offsetFromCorner(cmpPos, 0.5, 2.67, 0.5)) != null);
        });
                List list2 = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA4, _cmpB4) -> {
            int cmpIdx = (entryComparator).compare(_cmpA4, _cmpB4);
            int cmpIdx2;
            if (cmpIdx != 0) {
                cmpIdx2 = cmpIdx;
            } else {
                Pair cmpPair2 = (Pair) _cmpA4;
                BlockPos cmpPos2 = (BlockPos) cmpPair2.component2();
                Comparable cmpComparable3 = MinecraftAccessor.getPlayer().position().distanceToSqr(WorldUtils.centerOf(cmpPos2));
                cmpPair2 = (Pair) _cmpB4;
                Comparable cmpComparable22 = cmpComparable3;
                cmpPos2 = (BlockPos) cmpPair2.component2();
                cmpIdx2 = ComparisonsKt.compareValues(cmpComparable22, MinecraftAccessor.getPlayer().position().distanceToSqr(WorldUtils.centerOf(cmpPos2)));
            }
            return cmpIdx2;
        }));
                Iterator it2 = list2.iterator();
                pair = null;
                while (it2.hasNext()) {
                        Pair pair3 = (Pair) it2.next();
                        BlockPos pos3 = (BlockPos) pair3.component2();
                        Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(WorldUtils.topCenterOf(pos3), vec);
                        Pair pair4 = TuplesKt.to(pos3, rotation);
                        if (pair4 == null) {
                            continue;
                        }
                        pair = pair4;
                        break;
                    }
                if (pair == null) {
                    this.handleText("Cannot etherwarp to an access block for the next lever");
                } else {
                    Pair pair5 = pair;
                    BlockPos pos4 = (BlockPos) pair5.component1();
                    Rotation rotation2 = (Rotation) pair5.component2();
                    if (this.getAutoMode() == 0) {
                        if (!this.canBlockPos(pos4, true, new ExactAim(rotation2))) {
                            return;
                        }
                        if (!RaycastUtil.canEtherwarpToBlockDefault(RaycastUtil.INSTANCE, Rotation.COMPANION.getRotationSecondary(), pos4, vec, 0.0F, 8, null)) {
                            this.updateBoardSolverSafe();
                            return;
                        }
                        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                        BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null;
                        if (blockHitResult != null && blockHitResult.getType() == Type.BLOCK && (WorldUtils.getLoadedBlockState(blockHitResult.getBlockPos()).getBlock() instanceof LeverBlock || Objects.equals(WorldUtils.getLoadedBlockState(blockHitResult.getBlockPos()).getBlock(), Blocks.CHEST))) {
                            this.handleText("An interactable block is in the way of the etherwarp");
                            return;
                        }
                    }
                    targetPos = pos4;
                    timeoutTimer.reset();
                    if (this.getAutoMode() == 0) {
                        InputController.INSTANCE.rightClick();
                    } else {
                        ((MixinMultiPlayerGameMode) MinecraftAccessor.getInstance().gameMode).invokeEnsureHasSentCarriedItem();
                        BlockPredictionHelper.sendPredictedAction(MinecraftAccessor.getLevel(), ((PredictiveAction) arg -> WaterBoardSolverFeature.resolvePacket(rotation2, arg)));
                    }
                }
            }
        }
    }

    public static final boolean shouldBoardSolverFallback() {
        return !INSTANCE.getEnabled() || !INSTANCE.getAuto() || INSTANCE.getAutoMode() != 0;
    }

    public static final Map buildMapEntriesByKeyDirect() {
        return INSTANCE.buildMapEntriesByKey("water-board-efficient-solutions.json");
    }

    @Subscribe
    public final void onStartAlt(ClientTickEvent.Start start) {
        if (this.hasBoardSolver() && (!(aimState != null) || (!this.isDungeonRoom(aimState)))) {
            DungeonRoom dungeonRoom = this.resolveAimState();
            if (dungeonRoom == null) {
                dungeonRoom = aimState;
                if (aimState == null) {
                    return;
                }
            }
            DungeonRoom dungeonRoom2 = dungeonRoom;
            DungeonRoomNameUtil unknown = dungeonRoom2.getUnknown();
            if (unknown != null) {
                RoomTransform roomTransform2 = unknown.getRoomTransform();
                if (roomTransform2 != null) {
                    RoomTransform roomTransform3 = roomTransform2;
                    if (aimState != dungeonRoom2 || !Objects.equals(roomTransform, roomTransform3)) {
                        this.updateBoardSolver();
                        aimState = dungeonRoom2;
                        roomTransform = roomTransform3;
                    }
                    if (waterBoardPlan == null && this.canRoomTransform(roomTransform3)) {
                        this.handleRoomTransform(roomTransform3);
                        return;
                    }
                    return;
                }
            }
        } else {
            this.updateBoardSolver();
        }
    }


    private Color getNextColor() {
        return (Color) nextColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    private Color getRemainingColor() {
        return (Color) remainingColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public static enum LeverColor {

        QUARTZ("quartz_block", new BlockPos(20, 61, 20)),
        GOLD("gold_block", new BlockPos(20, 61, 15)),
        COAL("coal_block", new BlockPos(20, 61, 10)),
        DIAMOND("diamond_block", new BlockPos(10, 61, 20)),
        EMERALD("emerald_block", new BlockPos(10, 61, 15)),
        CLAY("hardened_clay", new BlockPos(10, 61, 10)),
        WATER("water", new BlockPos(15, 60, 5));

        public final String label;

        public final BlockPos targetPos;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        private LeverColor(String label2, BlockPos targetPos2) {
            this.label = label2;
            this.targetPos = targetPos2;
        }

        public final String getLabel() {
            return this.label;
        }

        public final BlockPos getTargetPos() {
            return this.targetPos;
        }

        public static EnumEntries getEntries() {
            return ENTRIES;
        }

    }

    public static enum WaterFlowGate {

        WATER(new BlockPos(15, 58, 8), WaterBoardSolverFeature.LeverColor.WATER),
        CLAY_EMERALD(new BlockPos(12, 58, 12), WaterBoardSolverFeature.LeverColor.CLAY, WaterBoardSolverFeature.LeverColor.EMERALD),
        EMERALD_DIAMOND(new BlockPos(12, 58, 17), WaterBoardSolverFeature.LeverColor.EMERALD, WaterBoardSolverFeature.LeverColor.DIAMOND),
        COAL_GOLD(new BlockPos(18, 58, 12), WaterBoardSolverFeature.LeverColor.COAL, WaterBoardSolverFeature.LeverColor.GOLD),
        GOLD_QUARTZ(new BlockPos(18, 58, 17), WaterBoardSolverFeature.LeverColor.GOLD, WaterBoardSolverFeature.LeverColor.QUARTZ);

        public final BlockPos targetPos;

        public final WaterBoardSolverFeature.LeverColor[] leverColorArray;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        private WaterFlowGate(BlockPos targetPos2, WaterBoardSolverFeature.LeverColor... leverColorArray2) {
            this.targetPos = targetPos2;
            this.leverColorArray = leverColorArray2;
        }

        public final BlockPos getTargetPos() {
            return this.targetPos;
        }

        public final WaterBoardSolverFeature.LeverColor[] getLeverColorArray() {
            return this.leverColorArray;
        }

        public static EnumEntries getEntries() {
            return ENTRIES;
        }


    }

    public static final class WaterBoardPlan {

        public final List items;

        public Long timestamp;

        public boolean active;

        public final List getItems() {
            return this.items;
        }

        public final void updateBoardPlan() {
            this.active = true;
        }

        public final void handleLeverColor(WaterBoardSolverFeature.LeverColor leverColor, long longVal) {
            if (!this.active) {
                List items2 = this.items;
                int idx = 0;
                Iterator it = items2.iterator();
                int index;
                index = -1;
                while (it.hasNext()) {
                    Object obj = it.next();
                    WaterBoardSolverFeature.Action action2 = (WaterBoardSolverFeature.Action) obj;
                    if (action2.getLever() == leverColor) {
                        index = idx;
                        break;
                    }
                    idx++;
                }
                int index2 = index;
                WaterBoardSolverFeature.Action orNull = (WaterBoardSolverFeature.Action) CollectionsKt.getOrNull(this.items, index2);
                WaterBoardSolverFeature.Action action3 = (WaterBoardSolverFeature.Action) CollectionsKt.firstOrNull(this.items);
                label75: if (orNull != null && action3 != null && orNull.getTick() == action3.getTick()) {
                    if (this.timestamp == null) {
                        if (orNull.getTick() != 0) {
                            break label75;
                        }
                        if (leverColor == WaterBoardSolverFeature.LeverColor.WATER) {
                            Iterable items3 = this.items;
                            boolean flag;
                            if (items3 instanceof Collection && ((Collection) items3).isEmpty()) {
                                flag = false;
                            } else {
                                Iterator it2 = items3.iterator();
                                flag = false;
                                while (it2.hasNext()) {
                                    Object item = it2.next();
                                    WaterBoardSolverFeature.Action action4 = (WaterBoardSolverFeature.Action) item;
                                    if (action4.getTick() == 0 && action4.getLever() != WaterBoardSolverFeature.LeverColor.WATER) {
                                        flag = true;
                                        break;
                                    }
                                }
                            }
                            if (flag) {
                                break label75;
                            }
                        }
                    }
                    if (orNull.getTick() <= 0 || this.resolveAction(orNull, longVal) < 20L) {
                        if (leverColor == WaterBoardSolverFeature.LeverColor.WATER && this.timestamp == null) {
                            this.timestamp = longVal;
                        }
                        this.items.remove(index2);
                        return;
                    }
                }
                this.updateBoardPlan();
            }
        }

        public WaterBoardPlan(List list) {
            this.items = CollectionsKt.toMutableList(list);
        }

        public final Long getTimestamp() {
            return this.timestamp;
        }

        public final boolean isActive() {
            return this.active;
        }

        public final long resolveAction(WaterBoardSolverFeature.Action action2, long longVal) {
            long tick = (long) action2.getTick();
            long val;
            if (this.timestamp != null) {
                long val2 = this.timestamp.longValue();
                long val3 = tick;
                long val4 = longVal - val2;
                tick = val3;
                val = val4;
            } else {
                val = 0L;
            }
            return tick - val;
        }
    }




    public static final class Action {

        public final WaterBoardSolverFeature.LeverColor lever;

        public final int tick;

        public final int getTick() {
            return this.tick;
        }

        public Action(WaterBoardSolverFeature.LeverColor lever2, int tick2) {
            this.lever = lever2;
            this.tick = tick2;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof WaterBoardSolverFeature.Action)) {
                return false;
            } else {
                WaterBoardSolverFeature.Action action2 = (WaterBoardSolverFeature.Action) other;
                return !(this.lever != action2.lever) && (this.tick == action2.tick);
            }
        }

        @Override
        public String toString() {
            return "Action(lever=" + this.lever + ", tick=" + this.tick + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.lever.hashCode();
            return idx * 31 + Integer.hashCode(this.tick);
        }

        public final WaterBoardSolverFeature.LeverColor getLever() {
            return this.lever;
        }
    }

    public static final class WaterBoardRunner {

        public boolean active;

        public final void handleWaterBoardPlan(WaterBoardSolverFeature.WaterBoardPlan waterBoardPlan2, boolean flag) {
            if (flag || (waterBoardPlan2 != null ? waterBoardPlan2.getTimestamp() : null) != null || ((waterBoardPlan2 != null) && (waterBoardPlan2.isActive()))) {
                this.active = true;
            }
            if (this.active) {
                if (waterBoardPlan2 != null) {
                    waterBoardPlan2.updateBoardPlan();
                }
            }
        }

        public final void updateBoardRunner() {
            this.active = false;
        }

        public final boolean isActive() {
            return this.active;
        }
    }

}
